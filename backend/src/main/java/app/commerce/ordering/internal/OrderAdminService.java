package app.commerce.ordering.internal;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.ordering.OrderPaymentRecorded;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.idempotency.IdempotencyService;
import app.commerce.shared.money.Money;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.security.StaffNameDirectory;
import app.commerce.shared.web.FieldErrors;
import app.commerce.shared.web.PageRequests;
import app.commerce.shared.web.PageResponse;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

/**
 * Task 17A staff operations of the ordering module: offline payment recording (EP-ORD-11, FR-PAY-011) and order
 * exceptions (EP-ORD-08 to EP-ORD-10, FR-ORD-011).
 *
 * <p>Owner decision of 2026-12-08 (UBD-19, minimal): staff holding {@code PAYMENT_RECORD} record once that the full
 * amount due was collected, and the payment becomes PAID. No partial amounts, cash handover, settlement, or refunds.
 * Cash is collected when goods are handed over, so the record is accepted only while a delivery order is out for
 * delivery or a pickup order is ready (or uncollected).
 */
@Service
class OrderAdminService {

    static final Set<String> DELIVERY_PAYABLE = Set.of("OUT_FOR_DELIVERY");
    static final Set<String> PICKUP_PAYABLE = Set.of("READY_FOR_PICKUP", "UNCOLLECTED");

    private final JdbcClient jdbc;
    private final OrderReader reader;
    private final IdempotencyService idempotency;
    private final AuditLog audit;
    private final ApplicationEventPublisher events;
    private final StaffNameDirectory staffNames;
    private final JsonMapper json;
    private final Clock clock;

    OrderAdminService(JdbcClient jdbc, OrderReader reader, IdempotencyService idempotency, AuditLog audit,
            ApplicationEventPublisher events, StaffNameDirectory staffNames, JsonMapper json, Clock clock) {
        this.jdbc = jdbc;
        this.reader = reader;
        this.idempotency = idempotency;
        this.audit = audit;
        this.events = events;
        this.staffNames = staffNames;
        this.json = json;
        this.clock = clock;
    }

    // ---- EP-ORD-11 offline payment ------------------------------------------------------------------------------

    record AmountInput(String amount, String currency) {
    }

    record PaymentInput(AmountInput amount) {
    }

    record Recorded(UUID orderId, boolean replayed) {
    }

    @PreAuthorize("hasAuthority('PAYMENT_RECORD')")
    @Transactional
    public Recorded recordPayment(String reference, String key, PaymentInput input) {
        String ref = OrderReferences.parse(reference).orElseThrow(OrderService::notFound);
        if (input == null || input.amount() == null) {
            throw FieldErrors.invalid("amount", "REQUIRED", "The amount collected is required.");
        }
        BigDecimal amount = Money.parse("amount.amount", input.amount().amount());
        if (!Money.USD.equals(input.amount().currency())) {
            throw FieldErrors.invalid("amount.currency", "UNSUPPORTED_CURRENCY", "Payments are in USD.");
        }
        IdempotencyService.Outcome outcome = idempotency.execute("OFFLINE_PAYMENT:" + ref, key,
                json.writeValueAsString(input), "ORDER", 200, () -> record(ref, amount));
        return new Recorded(outcome.resourceId(), outcome.replayed());
    }

    private UUID record(String ref, BigDecimal amount) {
        UUID staff = CurrentPrincipal.staffId();
        UUID orderId = jdbc.sql("select id from customer_order where order_reference = :r for no key update")
            .param("r", ref).query(UUID.class).optional().orElseThrow(OrderService::notFound);
        OrderReader.Row o = reader.byId(orderId).orElseThrow();
        String fulfillmentState = reader.fulfillmentState(orderId);
        Set<String> payable = CheckoutRules.DELIVERY.equals(o.fulfillmentMethod()) ? DELIVERY_PAYABLE : PICKUP_PAYABLE;
        if (!OrderStates.IN_FULFILLMENT.equals(o.state()) || !payable.contains(fulfillmentState)) {
            Map<String, Object> details = new LinkedHashMap<>();
            details.put("currentState", o.state());
            details.put("fulfillmentState", fulfillmentState);
            throw new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                    "Payment is recorded when the goods are handed over: out for delivery, or ready for pickup.",
                    details);
        }
        if (!"AWAITING_PAYMENT".equals(o.paymentState())) {
            throw new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                    "The payment for this order is already recorded.", Map.of("paymentState", o.paymentState()));
        }
        if (amount.compareTo(o.total()) != 0) {
            throw new ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, OrderCodes.AMOUNT_MISMATCH,
                    "Record the full amount due.", Map.of("amountDue", Money.usd(o.total())));
        }
        Timestamp now = Timestamp.from(clock.instant());
        int updated = jdbc.sql("""
                update order_payment set state = 'PAID', paid_amount = amount_due, paid_at = :now,
                    paid_recorded_by = :staff, updated_at = :now, version = version + 1
                where order_id = :id and state = 'AWAITING_PAYMENT'""")
            .param("now", now).param("staff", staff).param("id", orderId).update();
        if (updated != 1) {
            throw new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                    "The payment for this order is already recorded.");
        }
        jdbc.sql("update customer_order set updated_at = :now, version = version + 1 where id = :id")
            .param("now", now).param("id", orderId).update();
        jdbc.sql("""
                insert into order_lifecycle_event (order_id, lifecycle, from_state, to_state, actor_type, actor_id,
                    occurred_at) values (:o, 'PAYMENT', 'AWAITING_PAYMENT', 'PAID', 'STAFF', :staff, :now)""")
            .param("o", orderId).param("staff", staff).param("now", now).update();
        audit.record(AuditEntry.staff(staff, "PAYMENT_RECORDED").resource("ORDER", orderId)
            .previous(Map.of("paymentState", "AWAITING_PAYMENT"))
            .next(Map.of("paymentState", "PAID", "method", o.paymentMethod(), "amount", o.total().toPlainString(),
                    "currency", Money.USD))
            .build());
        events.publishEvent(new OrderPaymentRecorded(orderId, OrderReferences.display(o.reference()),
                o.customerId(), o.locale(), o.total(), Money.USD));
        return orderId;
    }

    // ---- EP-ORD-08 to EP-ORD-10 order exceptions ----------------------------------------------------------------

    record ExceptionView(UUID id, String orderReference, String source, String description, String state,
            UUID assignedTo, UUID raisedBy, Instant raisedAt, String resolution, UUID resolvedBy, Instant resolvedAt,
            UUID stockAdjustmentId) {
    }

    record RaiseInput(String orderReference, String description, UUID assignedTo) {
    }

    record ResolveInput(String resolution) {
    }

    private static final String EXCEPTION_SELECT = """
            select e.*, o.order_reference from order_exception e join customer_order o on o.id = e.order_id""";

    @PreAuthorize("hasAuthority('ORDER_VIEW')")
    @Transactional(readOnly = true)
    public PageResponse<ExceptionView> exceptions(String state, String orderReference, Integer page, Integer size) {
        int p = PageRequests.page(page);
        int s = PageRequests.size(size);
        String filterState = state == null || state.isBlank() ? "OPEN" : state;
        if (!Set.of("OPEN", "RESOLVED").contains(filterState)) {
            throw FieldErrors.invalid("state", "INVALID_FILTER", "Use OPEN or RESOLVED.");
        }
        String where = " where e.state = :state";
        String ref = null;
        if (orderReference != null && !orderReference.isBlank()) {
            ref = OrderReferences.parse(orderReference)
                .orElseThrow(() -> FieldErrors.invalid("orderReference", "INVALID_FILTER", "Not an order reference."));
            where += " and o.order_reference = :ref";
        }
        var count = jdbc.sql("select count(*) from order_exception e join customer_order o on o.id = e.order_id"
                + where).param("state", filterState);
        var list = jdbc.sql(EXCEPTION_SELECT + where + " order by e.raised_at, e.id limit :l offset :o")
            .param("state", filterState).param("l", s).param("o", (long) p * s);
        if (ref != null) {
            count = count.param("ref", ref);
            list = list.param("ref", ref);
        }
        long total = count.query(Long.class).single();
        return PageResponse.of(list.query((rs, n) -> exception(rs)).list(), p, s, total);
    }

    @PreAuthorize("hasAuthority('ORDER_MANAGE')")
    @Transactional
    public ExceptionView raise(RaiseInput input) {
        if (input == null) {
            throw FieldErrors.invalid("", "REQUIRED", "The exception details are required.");
        }
        String ref = OrderReferences.parse(input.orderReference())
            .orElseThrow(() -> FieldErrors.invalid("orderReference", "UNKNOWN", "Unknown order."));
        UUID orderId = reader.byReference(ref).map(OrderReader.Row::id)
            .orElseThrow(() -> FieldErrors.invalid("orderReference", "UNKNOWN", "Unknown order."));
        String description = text("description", input.description());
        if (input.assignedTo() != null && !staffNames.namesOf(Set.of(input.assignedTo())).containsKey(input.assignedTo())) {
            throw FieldErrors.invalid("assignedTo", "UNKNOWN", "Unknown staff member.");
        }
        UUID staff = CurrentPrincipal.staffId();
        UUID id = jdbc.sql("""
                insert into order_exception (order_id, source, description, assigned_to, raised_by, raised_at)
                values (:o, 'STAFF', :d, :a, :staff, :now) returning id""")
            .param("o", orderId).param("d", description).param("a", input.assignedTo()).param("staff", staff)
            .param("now", Timestamp.from(clock.instant())).query(UUID.class).single();
        audit.record(AuditEntry.staff(staff, "ORDER_EXCEPTION_RAISED").resource("ORDER_EXCEPTION", id)
            .next(Map.of("orderId", orderId.toString(), "source", "STAFF")).build());
        return exception(id);
    }

    @PreAuthorize("hasAuthority('ORDER_MANAGE')")
    @Transactional
    public ExceptionView resolve(UUID id, ResolveInput input) {
        String resolution = text("resolution", input == null ? null : input.resolution());
        UUID staff = CurrentPrincipal.staffId();
        String state = jdbc.sql("select state from order_exception where id = :id for update").param("id", id)
            .query(String.class).optional().orElseThrow(OrderAdminService::exceptionNotFound);
        if (!"OPEN".equals(state)) {
            throw new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                    "This exception is already resolved.");
        }
        jdbc.sql("""
                update order_exception set state = 'RESOLVED', resolution = :r, resolved_by = :staff, resolved_at = :now
                where id = :id and state = 'OPEN'""")
            .param("r", resolution).param("staff", staff).param("now", Timestamp.from(clock.instant()))
            .param("id", id).update();
        audit.record(AuditEntry.staff(staff, "ORDER_EXCEPTION_RESOLVED").resource("ORDER_EXCEPTION", id)
            .previous(Map.of("state", "OPEN")).next(Map.of("state", "RESOLVED")).build());
        return exception(id);
    }

    private ExceptionView exception(UUID id) {
        return jdbc.sql(EXCEPTION_SELECT + " where e.id = :id").param("id", id).query((rs, n) -> exception(rs))
            .single();
    }

    private static ExceptionView exception(ResultSet rs) throws SQLException {
        Timestamp resolved = rs.getTimestamp("resolved_at");
        return new ExceptionView(rs.getObject("id", UUID.class), OrderReferences.display(rs.getString("order_reference")),
                rs.getString("source"), rs.getString("description"), rs.getString("state"),
                rs.getObject("assigned_to", UUID.class), rs.getObject("raised_by", UUID.class),
                rs.getTimestamp("raised_at").toInstant(), rs.getString("resolution"),
                rs.getObject("resolved_by", UUID.class), resolved == null ? null : resolved.toInstant(),
                rs.getObject("stock_adjustment_id", UUID.class));
    }

    private static String text(String field, String value) {
        if (value == null || value.isBlank()) {
            throw FieldErrors.invalid(field, "REQUIRED", "This text is required.");
        }
        String trimmed = value.strip();
        if (trimmed.length() > 1000) {
            throw FieldErrors.invalid(field, "TOO_LONG", "At most 1000 characters.");
        }
        return trimmed;
    }

    private static ProblemException exceptionNotFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, OrderCodes.EXCEPTION_NOT_FOUND,
                "The order exception does not exist.");
    }
}
