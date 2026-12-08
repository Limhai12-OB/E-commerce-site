package app.commerce.aftersales.internal;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import app.commerce.aftersales.AfterSalesEvent;
import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.fulfillment.FulfillmentCancellation;
import app.commerce.fulfillment.FulfillmentStatus;
import app.commerce.inventory.InventoryReservations;
import app.commerce.ordering.OrderLifecycle;
import app.commerce.ordering.OrderQuery;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.idempotency.IdempotencyService;
import app.commerce.shared.security.CurrentPrincipal;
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
 * Cancellation (Task 18A; OP-03, OP-06, WF-10, WF-12; FR-RET-001 to FR-RET-006). A request changes nothing until staff
 * decide (FR-RET-002). Approval and staff cancellation run as one transaction under the order row lock (lock order of
 * DATABASE_DESIGN.md Section 9.3): the fulfillment ends, the order's active reservations are released exactly once
 * through the inventory module, the order and an unpaid payment change state, and the history, audit record, and
 * notification outbox row are written. Dispatch and collection take the same order lock first, so a cancellation and a
 * handover of the same order never both succeed (CI-05).
 *
 * <p>Owner decisions of 2026-12-08: guests cannot request yet (UBD-25); a paid order is refused until refunds exist
 * (UBD-21, UBD-44), so no refund is ever simulated. No maker-checker is defined for cancellation (PG-CAN is decided by
 * one person, FR-RET-004), so the approval engine is not used.
 */
@Service
class CancellationService {

    static final Set<String> OPEN_ORDER_STATES = Set.of("PLACED", "CONFIRMED", "IN_FULFILLMENT");
    static final Set<String> SOURCES = Set.of("STAFF_DECISION", "FAILED_DELIVERY", "UNCOLLECTED_PICKUP");
    static final Set<String> BEFORE_HANDOVER = Set.of("AWAITING_PREPARATION", "PREPARED", "ASSIGNED",
            "READY_FOR_PICKUP");

    private final JdbcClient jdbc;
    private final ApplicationEventPublisher events;
    private final OrderQuery orders;
    private final OrderLifecycle lifecycle;
    private final FulfillmentStatus fulfillmentStatus;
    private final FulfillmentCancellation fulfillment;
    private final InventoryReservations reservations;
    private final IdempotencyService idempotency;
    private final JsonMapper json;
    private final AuditLog audit;
    private final Clock clock;

    CancellationService(JdbcClient jdbc, OrderQuery orders, OrderLifecycle lifecycle,
            FulfillmentStatus fulfillmentStatus, FulfillmentCancellation fulfillment,
            InventoryReservations reservations, IdempotencyService idempotency, JsonMapper json, AuditLog audit,
            Clock clock, ApplicationEventPublisher events) {
        this.events = events;
        this.jdbc = jdbc;
        this.orders = orders;
        this.lifecycle = lifecycle;
        this.fulfillmentStatus = fulfillmentStatus;
        this.fulfillment = fulfillment;
        this.reservations = reservations;
        this.idempotency = idempotency;
        this.json = json;
        this.audit = audit;
        this.clock = clock;
    }

    // ---- views --------------------------------------------------------------------------------------------------

    record RequestInput(String reason) {
    }

    record DecisionInput(String decision, String reason) {
    }

    record StaffCancellationInput(String source, String reason) {
    }

    /** Whether an approval would be executed now, and what blocks it; recomputed on every read. */
    record Eligibility(boolean executable, String blockedBy, String orderState, String fulfillmentState,
            String paymentState) {
    }

    record StaffView(UUID id, UUID orderId, String orderReference, String source, String requestedByType,
            UUID requestedById, String reason, String state, String effect, UUID fulfillmentId, UUID decidedBy,
            Instant decidedAt, String decisionReason, Instant createdAt, Eligibility eligibility) {
    }

    /** What the customer sees: no staff identities and no internal decision text. */
    record CustomerView(UUID id, String state, String reason, Instant createdAt, Instant decidedAt) {
    }

    record Created(UUID id, boolean replayed) {
    }

    private record Row(UUID id, UUID orderId, String source, String requestedByType, UUID requestedById,
            String reason, String state, String effect, UUID fulfillmentId, UUID decidedBy, Instant decidedAt,
            String decisionReason, Instant createdAt) {
    }

    // ---- requests (EP-ORD-03, EP-CAN-04) ------------------------------------------------------------------------

    /** EP-ORD-03: the signed-in customer requests cancellation of their own order. */
    @Transactional
    public Created requestByCustomer(String reference, String key, RequestInput input) {
        UUID customer = CurrentPrincipal.customer().id();
        OrderQuery.OrderSummary order = AftersalesSupport.ownOrder(orders, reference);
        String reason = AftersalesSupport.text("reason", input == null ? null : input.reason(), 500, false);
        IdempotencyService.Outcome outcome = idempotency.execute("CANCELLATION_REQUEST:" + customer, key,
                json.writeValueAsString(Map.of("order", order.id().toString(), "reason", String.valueOf(reason))),
                "CANCELLATION_REQUEST", 201, () -> createRequest(order.id(), "CUSTOMER", customer, reason));
        return new Created(outcome.resourceId(), outcome.replayed());
    }

    /** EP-CAN-04: support records the request on the customer's behalf. */
    @PreAuthorize("hasAuthority('SUPPORT_HANDLE')")
    @Transactional
    public Created requestOnBehalf(String reference, String key, RequestInput input) {
        UUID staff = CurrentPrincipal.staffId();
        OrderQuery.OrderSummary order = AftersalesSupport.order(orders, reference);
        String reason = AftersalesSupport.text("reason", input == null ? null : input.reason(), 500, true);
        IdempotencyService.Outcome outcome = idempotency.execute("CANCELLATION_REQUEST:" + staff, key,
                json.writeValueAsString(Map.of("order", order.id().toString(), "reason", reason)),
                "CANCELLATION_REQUEST", 201, () -> createRequest(order.id(), "STAFF", staff, reason));
        return new Created(outcome.resourceId(), outcome.replayed());
    }

    private UUID createRequest(UUID orderId, String requesterType, UUID requesterId, String reason) {
        OrderQuery.OrderSummary order = lifecycle.lock(orderId);
        Eligibility eligibility = eligibility(order);
        if (!eligibility.executable()) {
            throw refusal(eligibility);
        }
        if (openRequest(orderId).isPresent()) {
            throw new ProblemException(HttpStatus.CONFLICT, AftersalesCodes.CANCELLATION_REQUEST_EXISTS,
                    "A cancellation request for this order is already waiting for a decision.");
        }
        UUID id = jdbc.sql("""
                insert into cancellation_request (order_id, source, requested_by_type, requested_by_id, reason,
                    created_at, updated_at)
                values (:o, 'CUSTOMER_REQUEST', :type, :by, :reason, :now, :now) returning id""")
            .param("o", orderId).param("type", requesterType).param("by", requesterId).param("reason", reason)
            .param("now", Timestamp.from(clock.instant())).query(UUID.class).single();
        // The reason is the customer's own text (personal data): not copied into the audit record.
        audit.record(("STAFF".equals(requesterType) ? AuditEntry.staff(requesterId, "CANCELLATION_REQUESTED")
                : AuditEntry.customer(requesterId, "CANCELLATION_REQUESTED"))
            .resource("CANCELLATION_REQUEST", id).next(Map.of("orderId", orderId.toString())).build());
        events.publishEvent(new AfterSalesEvent.CancellationRequested(id, orderId, order.reference(),
                order.customerId(), order.locale()));
        return id;
    }

    // ---- staff queue and decisions (EP-CAN-01, EP-CAN-02, EP-CAN-03) ---------------------------------------------

    @PreAuthorize("hasAuthority('ORDER_VIEW')")
    @Transactional(readOnly = true)
    public PageResponse<StaffView> list(String state, String reference, Integer page, Integer size) {
        String filter = state == null ? "REQUESTED" : state;
        if (!Set.of("REQUESTED", "APPROVED", "REJECTED", "ALL").contains(filter)) {
            throw FieldErrors.invalid("state", "INVALID_FILTER", "Use REQUESTED, APPROVED, REJECTED, or ALL.");
        }
        UUID orderId = reference == null ? null : AftersalesSupport.order(orders, reference).id();
        int p = PageRequests.page(page);
        int s = PageRequests.size(size);
        StringBuilder where = new StringBuilder(" where true");
        Map<String, Object> params = new LinkedHashMap<>();
        if (!"ALL".equals(filter)) {
            where.append(" and state = :state");
            params.put("state", filter);
        }
        if (orderId != null) {
            where.append(" and order_id = :order");
            params.put("order", orderId);
        }
        var count = jdbc.sql("select count(*) from cancellation_request" + where);
        var list = jdbc.sql("select * from cancellation_request" + where
                + " order by created_at, id limit :limit offset :offset");
        for (Map.Entry<String, Object> e : params.entrySet()) {
            count = count.param(e.getKey(), e.getValue());
            list = list.param(e.getKey(), e.getValue());
        }
        long total = count.query(Long.class).single();
        List<Row> rows = list.param("limit", s).param("offset", (long) p * s).query(CancellationService::row).list();
        return PageResponse.of(rows.stream().map(this::view).toList(), p, s, total);
    }

    @PreAuthorize("hasAuthority('ORDER_VIEW')")
    @Transactional(readOnly = true)
    public StaffView get(UUID id) {
        return view(find(id).orElseThrow(CancellationService::notFound));
    }

    /** The record just written, for the response of the mutation that wrote it (no separate read permission). */
    StaffView written(UUID id) {
        return view(find(id).orElseThrow(CancellationService::notFound));
    }

    /**
     * EP-CAN-02. A reason is required for both decisions (AC-CAN-005). Approval re-checks eligibility under the order
     * lock: if the goods were handed over meanwhile, or a payment was recorded, it is refused and nothing changes; the
     * request stays open for staff to reject with the return route.
     */
    @PreAuthorize("hasAuthority('CANCELLATION_DECIDE')")
    @Transactional
    public StaffView decide(UUID id, DecisionInput input) {
        String decision = AftersalesSupport.decision(input == null ? null : input.decision());
        String reason = AftersalesSupport.text("reason", input.reason(), 500, true);
        UUID staff = CurrentPrincipal.staffId();
        UUID orderId = jdbc.sql("select order_id from cancellation_request where id = :id").param("id", id)
            .query(UUID.class).optional().orElseThrow(CancellationService::notFound);
        OrderQuery.OrderSummary order = lifecycle.lock(orderId);
        Row request = jdbc.sql("select * from cancellation_request where id = :id for update").param("id", id)
            .query(CancellationService::row).single();
        if (!"REQUESTED".equals(request.state())) {
            throw new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                    "This request has already been decided.", Map.of("currentState", request.state()));
        }
        Timestamp now = Timestamp.from(clock.instant());
        if ("REJECT".equals(decision)) {
            jdbc.sql("""
                    update cancellation_request set state = 'REJECTED', decided_by = :staff, decided_at = :now,
                        decision_reason = :reason, updated_at = :now, version = version + 1
                    where id = :id and state = 'REQUESTED'""")
                .param("staff", staff).param("now", now).param("reason", reason).param("id", id).update();
            audit.record(AuditEntry.staff(staff, "CANCELLATION_REJECTED").resource("CANCELLATION_REQUEST", id)
                .previous(Map.of("state", "REQUESTED")).next(Map.of("state", "REJECTED")).reason(reason).build());
            events.publishEvent(new AfterSalesEvent.CancellationRejected(id, orderId, order.reference(),
                    order.customerId(), order.locale()));
            return get(id);
        }
        Eligibility eligibility = eligibility(order);
        if (!eligibility.executable()) {
            throw refusal(eligibility);
        }
        Execution done = execute(order, staff, reason);
        approve(id, staff, reason, done, now);
        audit.record(AuditEntry.staff(staff, "CANCELLATION_APPROVED").resource("CANCELLATION_REQUEST", id)
            .previous(Map.of("state", "REQUESTED")).next(Map.of("state", "APPROVED", "effect", done.effect()))
            .reason(reason).build());
        return get(id);
    }

    /**
     * EP-CAN-03: staff cancel on their own decision (before handover), after a failed delivery, or after the review of
     * an uncollected pickup (FR-RET-004, FR-DLV-008, FR-PUP-012). The source must match the fulfillment state. An open
     * customer request for the same order is approved by this cancellation instead of creating a second record.
     */
    @PreAuthorize("hasAuthority('CANCELLATION_DECIDE')")
    @Transactional
    public Created cancelByStaff(String reference, String key, StaffCancellationInput input) {
        String source = input == null ? null : input.source();
        if (source == null || !SOURCES.contains(source)) {
            throw FieldErrors.invalid("source", source == null ? "REQUIRED" : "INVALID",
                    "Use STAFF_DECISION, FAILED_DELIVERY, or UNCOLLECTED_PICKUP.");
        }
        String reason = AftersalesSupport.text("reason", input.reason(), 500, true);
        UUID staff = CurrentPrincipal.staffId();
        OrderQuery.OrderSummary found = AftersalesSupport.order(orders, reference);
        IdempotencyService.Outcome outcome = idempotency.execute("ORDER_CANCELLATION:" + found.id(), key,
                json.writeValueAsString(Map.of("source", source, "reason", reason)), "CANCELLATION_REQUEST", 201,
                () -> staffCancellation(found.id(), source, reason, staff));
        return new Created(outcome.resourceId(), outcome.replayed());
    }

    private UUID staffCancellation(UUID orderId, String source, String reason, UUID staff) {
        OrderQuery.OrderSummary order = lifecycle.lock(orderId);
        if (!OPEN_ORDER_STATES.contains(order.state())) {
            throw new ProblemException(HttpStatus.CONFLICT, AftersalesCodes.CANCELLATION_NOT_ALLOWED,
                    "This order cannot be cancelled.", Map.of("orderState", order.state()));
        }
        if (OrderLifecycle.MONEY_TAKEN.contains(order.paymentState())) {
            throw paid(order.paymentState());
        }
        String state = fulfillmentStatus.forOrder(orderId).map(FulfillmentStatus.Status::state).orElse(null);
        boolean matches = switch (source) {
            case "FAILED_DELIVERY" -> "FAILED".equals(state);
            case "UNCOLLECTED_PICKUP" -> "UNCOLLECTED".equals(state);
            default -> state == null || BEFORE_HANDOVER.contains(state);
        };
        if (!matches) {
            Map<String, Object> details = new LinkedHashMap<>();
            details.put("source", source);
            details.put("fulfillmentState", state == null ? "NONE" : state);
            throw new ProblemException(HttpStatus.CONFLICT, AftersalesCodes.CANCELLATION_SOURCE_MISMATCH,
                    "The cancellation source does not match the order's fulfillment state.", details);
        }
        Timestamp now = Timestamp.from(clock.instant());
        Execution done = execute(order, staff, reason);
        Optional<Row> open = openRequest(orderId);
        UUID id;
        if (open.isPresent()) {
            id = open.get().id();
            approve(id, staff, reason, done, now);
        } else {
            id = jdbc.sql("""
                    insert into cancellation_request (order_id, source, requested_by_type, requested_by_id, state,
                        effect, fulfillment_id, decided_by, decided_at, decision_reason, created_at, updated_at)
                    values (:o, :source, 'STAFF', :staff, 'APPROVED', :effect, :f, :staff, :now, :reason, :now, :now)
                    returning id""")
                .param("o", orderId).param("source", source).param("staff", staff).param("effect", done.effect())
                .param("f", done.fulfillmentId()).param("now", now).param("reason", reason).query(UUID.class)
                .single();
        }
        audit.record(AuditEntry.staff(staff, "ORDER_CANCELLED_BY_STAFF").resource("CANCELLATION_REQUEST", id)
            .next(Map.of("orderId", orderId.toString(), "source", source, "effect", done.effect())).reason(reason)
            .build());
        return id;
    }

    // ---- execution ----------------------------------------------------------------------------------------------

    private record Execution(String effect, UUID fulfillmentId) {
    }

    /**
     * OP-03 step 4 and OP-06 step 4, in the lock order: order (held), fulfillment, reservations, balances. Before
     * handover the active reservations are released once (a second release finds none, FR-INV-017); after a failed
     * delivery nothing is released, because the stock was deducted at dispatch and comes back only through receipt and
     * inspection (FR-DLV-010, OP-07).
     */
    private Execution execute(OrderQuery.OrderSummary order, UUID staff, String reason) {
        FulfillmentCancellation.Result result = fulfillment.cancel(order.id(), staff, reason);
        String effect;
        if (result.outcome() == FulfillmentCancellation.Outcome.AWAITING_GOODS_RETURN) {
            effect = "AWAITING_GOODS_RETURN";
        } else {
            String releaseReason = result.outcome() == FulfillmentCancellation.Outcome.RETURNED_TO_STOCK
                    ? "UNCOLLECTED_CANCELLED" : "CANCELLED";
            List<InventoryReservations.Reservation> released = reservations.release(order.id(), releaseReason,
                    AftersalesSupport.staff(staff));
            if (!released.isEmpty()) {
                lifecycle.recordHistory(order.id(), "RESERVATION", "ACTIVE", "RELEASED", staff, releaseReason);
            }
            effect = "RESERVATIONS_RELEASED";
        }
        lifecycle.cancel(order.id(), staff, reason);
        return new Execution(effect, result.fulfillmentId());
    }

    private void approve(UUID id, UUID staff, String reason, Execution done, Timestamp now) {
        int updated = jdbc.sql("""
                update cancellation_request set state = 'APPROVED', effect = :effect, fulfillment_id = :f,
                    decided_by = :staff, decided_at = :now, decision_reason = :reason, updated_at = :now,
                    version = version + 1
                where id = :id and state = 'REQUESTED'""")
            .param("effect", done.effect()).param("f", done.fulfillmentId()).param("staff", staff).param("now", now)
            .param("reason", reason).param("id", id).update();
        if (updated != 1) {
            throw new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                    "This request has already been decided.");
        }
    }

    /**
     * Customer requests and approvals need: an open order (placed, confirmed, in fulfillment), no stock deducted yet
     * (FR-RET-003), and no payment recorded (owner decision). An uncollected pickup still counts as before handover.
     */
    private Eligibility eligibility(OrderQuery.OrderSummary order) {
        Optional<FulfillmentStatus.Status> status = fulfillmentStatus.forOrder(order.id());
        String fulfillmentState = status.map(FulfillmentStatus.Status::state).orElse(null);
        String blockedBy = null;
        if (!OPEN_ORDER_STATES.contains(order.state())) {
            blockedBy = AftersalesCodes.CANCELLATION_NOT_ALLOWED;
        } else if (status.map(s -> s.stockDeductedAt() != null).orElse(false)) {
            blockedBy = FulfillmentCancellation.ORDER_HANDED_OVER;
        } else if (OrderLifecycle.MONEY_TAKEN.contains(order.paymentState())) {
            blockedBy = OrderLifecycle.PAYMENT_RECORDED_REFUND_REQUIRED;
        }
        return new Eligibility(blockedBy == null, blockedBy, order.state(), fulfillmentState, order.paymentState());
    }

    private static ProblemException refusal(Eligibility e) {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("orderState", e.orderState());
        details.put("fulfillmentState", e.fulfillmentState() == null ? "NONE" : e.fulfillmentState());
        return switch (e.blockedBy()) {
            case FulfillmentCancellation.ORDER_HANDED_OVER -> {
                details.put("returnRoute", true);
                yield new ProblemException(HttpStatus.CONFLICT, FulfillmentCancellation.ORDER_HANDED_OVER,
                        "The order has already been dispatched or collected. Request a return after delivery instead.",
                        details);
            }
            case OrderLifecycle.PAYMENT_RECORDED_REFUND_REQUIRED -> paid(e.paymentState());
            default -> {
                details.put("returnRoute", "COMPLETED".equals(e.orderState()));
                yield new ProblemException(HttpStatus.CONFLICT, AftersalesCodes.CANCELLATION_NOT_ALLOWED,
                        "This order can no longer be cancelled.", details);
            }
        };
    }

    private static ProblemException paid(String paymentState) {
        return new ProblemException(HttpStatus.CONFLICT, OrderLifecycle.PAYMENT_RECORDED_REFUND_REQUIRED,
                "A payment is recorded for this order. It cannot be cancelled until refunds are available.",
                Map.of("paymentState", paymentState));
    }

    // ---- reads --------------------------------------------------------------------------------------------------

    /** Customer view of the requests on their own order (EP-ORD-05). */
    @Transactional(readOnly = true)
    public List<CustomerView> forCustomer(UUID orderId) {
        return jdbc.sql("""
                select * from cancellation_request
                where order_id = :o and source = 'CUSTOMER_REQUEST' order by created_at, id""")
            .param("o", orderId).query(CancellationService::row).list().stream()
            .map(r -> new CustomerView(r.id(), r.state(), r.reason(), r.createdAt(), r.decidedAt())).toList();
    }

    /** Staff view of every cancellation record of an order (EP-ASL-01). */
    List<StaffView> forOrder(UUID orderId) {
        return jdbc.sql("select * from cancellation_request where order_id = :o order by created_at, id")
            .param("o", orderId).query(CancellationService::row).list().stream().map(this::view).toList();
    }

    private Optional<Row> openRequest(UUID orderId) {
        return jdbc.sql("select * from cancellation_request where order_id = :o and state = 'REQUESTED' for update")
            .param("o", orderId).query(CancellationService::row).optional();
    }

    private Optional<Row> find(UUID id) {
        return jdbc.sql("select * from cancellation_request where id = :id").param("id", id)
            .query(CancellationService::row).optional();
    }

    private StaffView view(Row r) {
        OrderQuery.OrderSummary order = orders.summary(r.orderId()).orElseThrow();
        Eligibility eligibility = "REQUESTED".equals(r.state()) ? eligibility(order) : null;
        return new StaffView(r.id(), r.orderId(), order.reference(), r.source(), r.requestedByType(),
                r.requestedById(), r.reason(), r.state(), r.effect(), r.fulfillmentId(), r.decidedBy(), r.decidedAt(),
                r.decisionReason(), r.createdAt(), eligibility);
    }

    static ProblemException notFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, AftersalesCodes.CANCELLATION_REQUEST_NOT_FOUND,
                "The cancellation request does not exist.");
    }

    private static Row row(ResultSet rs, int n) throws SQLException {
        return new Row(rs.getObject("id", UUID.class), rs.getObject("order_id", UUID.class), rs.getString("source"),
                rs.getString("requested_by_type"), rs.getObject("requested_by_id", UUID.class), rs.getString("reason"),
                rs.getString("state"), rs.getString("effect"), rs.getObject("fulfillment_id", UUID.class),
                rs.getObject("decided_by", UUID.class), AftersalesSupport.instant(rs, "decided_at"),
                rs.getString("decision_reason"), AftersalesSupport.instant(rs, "created_at"));
    }
}
