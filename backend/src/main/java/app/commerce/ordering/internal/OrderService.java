package app.commerce.ordering.internal;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.ordering.OrderConfirmed;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.text.CambodianPhones;
import app.commerce.shared.web.FieldErrors;
import app.commerce.shared.web.PageRequests;
import app.commerce.shared.web.PageResponse;
import app.commerce.shared.web.Versions;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Order retrieval for customers (EP-ORD-01, EP-ORD-02) and staff (EP-ORD-05, EP-ORD-06), and staff confirmation
 * (EP-ORD-07). A customer sees only their own orders: any other reference answers 404, the same as an unknown one.
 * No endpoint edits or deletes an order (FR-ORD-009, FR-ORD-010).
 */
@Service
class OrderService {

    static final Set<String> STATES = Set.of(OrderStates.PLACED, OrderStates.CONFIRMED, OrderStates.IN_FULFILLMENT,
            OrderStates.COMPLETED, OrderStates.CANCELLED, OrderStates.EXPIRED);

    private final JdbcClient jdbc;
    private final OrderReader reader;
    private final AuditLog audit;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    OrderService(JdbcClient jdbc, OrderReader reader, AuditLog audit, ApplicationEventPublisher events, Clock clock) {
        this.jdbc = jdbc;
        this.reader = reader;
        this.audit = audit;
        this.events = events;
        this.clock = clock;
    }

    // ---- customer ----------------------------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public PageResponse<OrderReader.Summary> myOrders(String state, Integer page, Integer size) {
        UUID customer = CurrentPrincipal.customer().id();
        String filter = state(state);
        int p = PageRequests.page(page);
        int s = PageRequests.size(size);
        String where = " where o.customer_id = :c" + (filter == null ? "" : " and o.state = :state");
        var count = jdbc.sql("select count(*) from customer_order o" + where).param("c", customer);
        var list = jdbc.sql(OrderReader.SELECT + where + " order by o.placed_at desc, o.id desc limit :l offset :o")
            .param("c", customer).param("l", s).param("o", (long) p * s);
        if (filter != null) {
            count = count.param("state", filter);
            list = list.param("state", filter);
        }
        long total = count.query(Long.class).single();
        return PageResponse.of(list.query((rs, n) -> OrderReader.summary(rs)).list(), p, s, total);
    }

    @Transactional(readOnly = true)
    public OrderReader.CustomerOrderView myOrder(String reference) {
        return reader.customerView(own(reference));
    }

    @Transactional(readOnly = true)
    public List<OrderReader.HistoryEntry> myOrderHistory(String reference) {
        return reader.customerView(own(reference)).history();
    }

    private OrderReader.Row own(String reference) {
        UUID customer = CurrentPrincipal.customer().id();
        return OrderReferences.parse(reference).flatMap(reader::byReference)
            .filter(o -> customer.equals(o.customerId()))
            .orElseThrow(OrderService::notFound);
    }

    // ---- staff -------------------------------------------------------------------------------------------------

    record Filter(String reference, String state, UUID customerId, String fulfillmentMethod, String phone,
            String placedFrom, String placedTo, String sort) {
    }

    @PreAuthorize("hasAuthority('ORDER_VIEW')")
    @Transactional(readOnly = true)
    public PageResponse<OrderReader.StaffSummary> search(Filter f, Integer page, Integer size) {
        int p = PageRequests.page(page);
        int s = PageRequests.size(size);
        StringBuilder where = new StringBuilder(" where true");
        Map<String, Object> params = new java.util.HashMap<>();
        if (f.reference() != null && !f.reference().isBlank()) {
            String ref = OrderReferences.parse(f.reference())
                .orElseThrow(() -> FieldErrors.invalid("reference", "INVALID_FILTER", "Not an order reference."));
            where.append(" and o.order_reference = :ref");
            params.put("ref", ref);
        }
        String state = state(f.state());
        if (state != null) {
            where.append(" and o.state = :state");
            params.put("state", state);
        }
        if (f.customerId() != null) {
            where.append(" and o.customer_id = :customer");
            params.put("customer", f.customerId());
        }
        if (f.fulfillmentMethod() != null) {
            if (!Set.of(CheckoutRules.DELIVERY, CheckoutRules.PICKUP).contains(f.fulfillmentMethod())) {
                throw FieldErrors.invalid("fulfillmentMethod", "INVALID_FILTER", "Use DELIVERY or PICKUP.");
            }
            where.append(" and o.fulfillment_method = :method");
            params.put("method", f.fulfillmentMethod());
        }
        if (f.phone() != null && !f.phone().isBlank()) {
            where.append(" and o.contact_phone = :phone");
            params.put("phone", CambodianPhones.normalize("phone", f.phone()));
        }
        if (f.placedFrom() != null) {
            where.append(" and o.placed_at >= :from");
            params.put("from", Timestamp.from(instant("placedFrom", f.placedFrom())));
        }
        if (f.placedTo() != null) {
            where.append(" and o.placed_at < :to");
            params.put("to", Timestamp.from(instant("placedTo", f.placedTo())));
        }
        String order = switch (f.sort() == null ? "placedAt,desc" : f.sort()) {
            case "placedAt,desc" -> " order by o.placed_at desc, o.id desc";
            case "placedAt,asc" -> " order by o.placed_at asc, o.id asc";
            case "total,desc" -> " order by o.total_amount desc, o.id desc";
            default -> throw FieldErrors.invalid("sort", "UNSUPPORTED_SORT", "Unsupported sort.");
        };
        var count = jdbc.sql("select count(*) from customer_order o" + where);
        var list = jdbc.sql(OrderReader.SELECT + where + order + " limit :l offset :o").param("l", s)
            .param("o", (long) p * s);
        for (Map.Entry<String, Object> e : params.entrySet()) {
            count = count.param(e.getKey(), e.getValue());
            list = list.param(e.getKey(), e.getValue());
        }
        long total = count.query(Long.class).single();
        return PageResponse.of(list.query((rs, n) -> OrderReader.staffSummary(rs)).list(), p, s, total);
    }

    @PreAuthorize("hasAuthority('ORDER_VIEW')")
    @Transactional(readOnly = true)
    public OrderReader.StaffOrderView staffOrder(String reference) {
        return reader.staffView(byReference(reference));
    }

    @PreAuthorize("hasAuthority('ORDER_VIEW')")
    @Transactional(readOnly = true)
    public List<OrderReader.StaffHistoryEntry> staffHistory(String reference) {
        return reader.staffHistory(byReference(reference).id());
    }

    /**
     * PLACED to CONFIRMED by staff (EP-ORD-07). Owner decision of 2026-12-08 (UBD-56): cash-on-delivery and
     * pay-at-pickup orders wait for this confirmation. The order row is locked first; the version guards against a
     * decision taken on stale information.
     */
    @PreAuthorize("hasAuthority('ORDER_MANAGE')")
    @Transactional
    public OrderReader.StaffOrderView confirm(String reference, String ifMatch) {
        long expected = Versions.required(ifMatch);
        String ref = OrderReferences.parse(reference).orElseThrow(OrderService::notFound);
        UUID staff = CurrentPrincipal.staffId();
        OrderReader.Row o = jdbc.sql("select id from customer_order where order_reference = :r for update")
            .param("r", ref).query(UUID.class).optional().flatMap(reader::byId).orElseThrow(OrderService::notFound);
        Versions.check(expected, o.version());
        if (!OrderStates.allowed(o.state(), OrderStates.CONFIRMED)) {
            throw new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                    "Only a placed order can be confirmed.", Map.of("currentState", o.state()));
        }
        Timestamp now = Timestamp.from(clock.instant());
        jdbc.sql("""
                update customer_order set state = 'CONFIRMED', confirmed_at = :now, confirmed_by = :staff,
                    updated_at = :now, version = version + 1 where id = :id and state = 'PLACED'""")
            .param("now", now).param("staff", staff).param("id", o.id()).update();
        jdbc.sql("""
                insert into order_lifecycle_event (order_id, lifecycle, from_state, to_state, actor_type, actor_id,
                    occurred_at) values (:order, 'ORDER', 'PLACED', 'CONFIRMED', 'STAFF', :staff, :now)""")
            .param("order", o.id()).param("staff", staff).param("now", now).update();
        audit.record(AuditEntry.staff(staff, "ORDER_CONFIRMED").resource("ORDER", o.id())
            .previous(Map.of("state", o.state())).next(Map.of("state", OrderStates.CONFIRMED,
                    "reference", OrderReferences.display(o.reference())))
            .build());
        events.publishEvent(new OrderConfirmed(o.id(), OrderReferences.display(o.reference()), o.customerId(),
                o.locale(), o.fulfillmentMethod()));
        return reader.staffView(reader.byId(o.id()).orElseThrow());
    }

    private OrderReader.Row byReference(String reference) {
        return OrderReferences.parse(reference).flatMap(reader::byReference).orElseThrow(OrderService::notFound);
    }

    private static String state(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        if (!STATES.contains(value)) {
            throw FieldErrors.invalid("state", "INVALID_FILTER", "Unknown order state.");
        }
        return value;
    }

    private static Instant instant(String field, String value) {
        try {
            return Instant.parse(value);
        } catch (DateTimeParseException e) {
            throw FieldErrors.invalid(field, "INVALID_FILTER", "Use an ISO-8601 instant, for example 2027-03-01T00:00:00Z.");
        }
    }

    static ProblemException notFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, OrderCodes.ORDER_NOT_FOUND, "The order does not exist.");
    }
}
