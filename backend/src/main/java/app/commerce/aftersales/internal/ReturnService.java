package app.commerce.aftersales.internal;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

import app.commerce.aftersales.AfterSalesEvent;
import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.inventory.ReturnedStock;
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
 * Returns (Task 18A; SM-07, WF-14; FR-RET-007 to FR-RET-012). A return is requested against a completed order (delivered
 * or collected) for no more units of a line than were supplied and not already claimed by another return. Staff decide
 * with a reason. Task 19A: a request needs the return period setting and must fall within it, counted from completion
 * ({@link ReturnPeriod}; owner decision of 2026-12-08, the value itself stays UBD-20). Approval changes no stock and no
 * payment (AC-RET-004, FR-RET-011). Received goods are held as returned awaiting inspection and become sellable or
 * damaged only through inspection ({@link ReturnedGoodsService}).
 *
 * <p>Every write locks the order row first, so concurrent requests for the same order are checked against each other.
 * Owner decisions of 2026-12-08: the Order Manager decides (RETURN_DECIDE); guests cannot request yet (UBD-25).
 */
@Service
class ReturnService {

    /** Return states that still claim the requested units; received returns claim what was received. */
    static final Set<String> STATES = Set.of("REQUESTED", "APPROVED", "REJECTED", "GOODS_RECEIVED", "ASSESSED");

    private final JdbcClient jdbc;
    private final ApplicationEventPublisher events;
    private final OrderQuery orders;
    private final OrderLifecycle lifecycle;
    private final ReturnedStock returnedStock;
    private final IdempotencyService idempotency;
    private final JsonMapper json;
    private final AuditLog audit;
    private final Clock clock;
    private final ReturnPeriod period;

    ReturnService(JdbcClient jdbc, OrderQuery orders, OrderLifecycle lifecycle, ReturnedStock returnedStock,
            IdempotencyService idempotency, JsonMapper json, AuditLog audit, Clock clock, ReturnPeriod period, ApplicationEventPublisher events) {
        this.events = events;
        this.period = period;
        this.jdbc = jdbc;
        this.orders = orders;
        this.lifecycle = lifecycle;
        this.returnedStock = returnedStock;
        this.idempotency = idempotency;
        this.json = json;
        this.audit = audit;
        this.clock = clock;
    }

    // ---- views --------------------------------------------------------------------------------------------------

    record LineInput(UUID orderLineId, Integer quantity) {
    }

    record RequestInput(String reason, List<LineInput> lines) {
    }

    record DecisionInput(String decision, String reason) {
    }

    record ReceiptInput(List<LineInput> lines) {
    }

    record LineView(UUID id, UUID orderLineId, UUID skuId, int quantity, Integer receivedQuantity,
            UUID returnedGoodsItemId) {
    }

    record StaffView(UUID id, UUID orderId, String orderReference, String requestedByType, UUID requestedById,
            String reason, String state, UUID decidedBy, Instant decidedAt, String decisionReason, UUID receivedBy,
            Instant receivedAt, Instant assessedAt, Instant createdAt, List<LineView> lines, long version) {
    }

    record CustomerLineView(UUID orderLineId, int quantity) {
    }

    /** What the customer sees: state and lines, no staff identities or internal decision text. */
    record CustomerView(UUID id, String state, String reason, Instant createdAt, Instant decidedAt,
            List<CustomerLineView> lines) {
    }

    record Created(UUID id, boolean replayed) {
    }

    private record Row(UUID id, UUID orderId, String requestedByType, UUID requestedById, String reason,
            String state, UUID decidedBy, Instant decidedAt, String decisionReason, UUID receivedBy,
            Instant receivedAt, Instant assessedAt, Instant createdAt, long version) {
    }

    // ---- requests (EP-ORD-04, EP-RET-02) ------------------------------------------------------------------------

    /** EP-ORD-04: the signed-in customer requests a return on their own completed order. */
    @Transactional
    public Created requestByCustomer(String reference, String key, RequestInput input) {
        UUID customer = CurrentPrincipal.customer().id();
        OrderQuery.OrderSummary order = AftersalesSupport.ownOrder(orders, reference);
        Validated v = validate(input);
        IdempotencyService.Outcome outcome = idempotency.execute("RETURN_REQUEST:" + customer, key,
                canonical(order.id(), v), "RETURN_REQUEST", 201,
                () -> create(order.id(), "CUSTOMER", customer, v));
        return new Created(outcome.resourceId(), outcome.replayed());
    }

    /** EP-RET-02: support records a return on the customer's behalf. */
    @PreAuthorize("hasAuthority('SUPPORT_HANDLE')")
    @Transactional
    public Created requestOnBehalf(String reference, String key, RequestInput input) {
        UUID staff = CurrentPrincipal.staffId();
        OrderQuery.OrderSummary order = AftersalesSupport.order(orders, reference);
        Validated v = validate(input);
        IdempotencyService.Outcome outcome = idempotency.execute("RETURN_REQUEST:" + staff, key,
                canonical(order.id(), v), "RETURN_REQUEST", 201, () -> create(order.id(), "STAFF", staff, v));
        return new Created(outcome.resourceId(), outcome.replayed());
    }

    private record Validated(String reason, Map<UUID, Integer> lines) {
    }

    private static Validated validate(RequestInput input) {
        String reason = AftersalesSupport.text("reason", input == null ? null : input.reason(), 1000, true);
        Map<UUID, Integer> lines = lines(input.lines(), false);
        return new Validated(reason, lines);
    }

    /** Lines in input order; each order line once; quantities positive (or, for receipts, zero or more). */
    static Map<UUID, Integer> lines(List<LineInput> input, boolean allowZero) {
        if (input == null || input.isEmpty()) {
            throw FieldErrors.invalid("lines", "REQUIRED", "Name at least one order line.");
        }
        if (input.size() > 100) {
            throw FieldErrors.invalid("lines", "TOO_MANY", "At most 100 lines.");
        }
        Map<UUID, Integer> lines = new LinkedHashMap<>();
        for (int i = 0; i < input.size(); i++) {
            LineInput line = input.get(i);
            if (line == null || line.orderLineId() == null) {
                throw FieldErrors.invalid("lines[" + i + "].orderLineId", "REQUIRED", "The order line is required.");
            }
            if (line.quantity() == null || line.quantity() < (allowZero ? 0 : 1) || line.quantity() > 9999) {
                throw FieldErrors.invalid("lines[" + i + "].quantity", line.quantity() == null ? "REQUIRED" : "INVALID",
                        allowZero ? "Use a whole number of zero or more." : "Use a whole number of at least 1.");
            }
            if (lines.put(line.orderLineId(), line.quantity()) != null) {
                throw FieldErrors.invalid("lines[" + i + "].orderLineId", "DUPLICATE", "Each order line once.");
            }
        }
        return lines;
    }

    private String canonical(UUID orderId, Validated v) {
        Map<String, Object> canonical = new LinkedHashMap<>();
        canonical.put("order", orderId.toString());
        canonical.put("reason", v.reason());
        canonical.put("lines", v.lines().entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).toList());
        return json.writeValueAsString(canonical);
    }

    private UUID create(UUID orderId, String requesterType, UUID requesterId, Validated v) {
        OrderQuery.OrderSummary order = lifecycle.lock(orderId);
        if (!"COMPLETED".equals(order.state())) {
            throw new ProblemException(HttpStatus.CONFLICT, AftersalesCodes.RETURN_NOT_ALLOWED,
                    "A return can be requested only for a delivered or collected order.",
                    Map.of("orderState", order.state()));
        }
        period.require(order.completedAt());
        Map<UUID, OrderQuery.Line> byLine = new HashMap<>();
        order.lines().forEach(l -> byLine.put(l.orderLineId(), l));
        Map<UUID, Integer> claimed = claimed(orderId);
        int i = 0;
        for (Map.Entry<UUID, Integer> e : v.lines().entrySet()) {
            OrderQuery.Line line = byLine.get(e.getKey());
            if (line == null) {
                throw FieldErrors.invalid("lines[" + i + "].orderLineId", "NOT_IN_ORDER",
                        "This line is not part of the order.");
            }
            int returnable = line.quantity() - claimed.getOrDefault(line.orderLineId(), 0);
            if (e.getValue() > returnable) {
                throw new ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, AftersalesCodes.QUANTITY_EXCEEDS_RETURNABLE,
                        "More units than were supplied and not already returned.",
                        Map.of("orderLineId", line.orderLineId().toString(), "returnableQuantity",
                                Math.max(0, returnable)));
            }
            i++;
        }
        Timestamp now = Timestamp.from(clock.instant());
        UUID id = jdbc.sql("""
                insert into return_request (order_id, requested_by_type, requested_by_id, reason, created_at, updated_at)
                values (:o, :type, :by, :reason, :now, :now) returning id""")
            .param("o", orderId).param("type", requesterType).param("by", requesterId).param("reason", v.reason())
            .param("now", now).query(UUID.class).single();
        v.lines().forEach((line, quantity) -> jdbc.sql("""
                insert into return_line (return_request_id, order_line_id, quantity) values (:r, :l, :q)""")
            .param("r", id).param("l", line).param("q", quantity).update());
        if ("STAFF".equals(requesterType)) {
            lifecycle.recordHistory(orderId, "RETURN", null, "REQUESTED", requesterId, null);
        } else {
            lifecycle.recordCustomerHistory(orderId, "RETURN", null, "REQUESTED", requesterId, null);
        }
        audit.record(("STAFF".equals(requesterType) ? AuditEntry.staff(requesterId, "RETURN_REQUESTED")
                : AuditEntry.customer(requesterId, "RETURN_REQUESTED"))
            .resource("RETURN_REQUEST", id)
            .next(Map.of("orderId", orderId.toString(), "lines", v.lines().size(),
                    "units", v.lines().values().stream().mapToInt(Integer::intValue).sum()))
            .build());
        events.publishEvent(new AfterSalesEvent.ReturnRequested(id, orderId, order.reference(), order.customerId(),
                order.locale()));
        return id;
    }

    /** Publishes an after-sales event about an order, with the order's reference, customer, and language. */
    private void publish(UUID orderId, Function<OrderQuery.OrderSummary, AfterSalesEvent> event) {
        orders.summary(orderId).map(event).ifPresent(events::publishEvent);
    }

    /**
     * Units of each order line already claimed: requested by an open or approved return, received by a received or
     * assessed return, or received back from a failed delivery. Rejected returns claim nothing.
     */
    private Map<UUID, Integer> claimed(UUID orderId) {
        Map<UUID, Integer> claimed = new HashMap<>();
        jdbc.sql("""
                select rl.order_line_id, sum(rl.quantity) as units
                from return_line rl join return_request rr on rr.id = rl.return_request_id
                where rr.order_id = :o and rr.state in ('REQUESTED', 'APPROVED')
                group by rl.order_line_id
                union all
                select order_line_id, sum(quantity) from returned_goods_item where order_id = :o group by order_line_id""")
            .param("o", orderId)
            .query((rs, n) -> claimed.merge(rs.getObject(1, UUID.class), rs.getInt(2), Integer::sum)).list();
        return claimed;
    }

    // ---- staff (EP-RET-01, EP-RET-03, EP-RET-04) ----------------------------------------------------------------

    @PreAuthorize("hasAuthority('ORDER_VIEW')")
    @Transactional(readOnly = true)
    public PageResponse<StaffView> list(String state, String reference, Integer page, Integer size) {
        if (state != null && !STATES.contains(state)) {
            throw FieldErrors.invalid("state", "INVALID_FILTER", "Unknown state.");
        }
        UUID orderId = reference == null ? null : AftersalesSupport.order(orders, reference).id();
        int p = PageRequests.page(page);
        int s = PageRequests.size(size);
        StringBuilder where = new StringBuilder(" where true");
        Map<String, Object> params = new LinkedHashMap<>();
        if (state != null) {
            where.append(" and state = :state");
            params.put("state", state);
        }
        if (orderId != null) {
            where.append(" and order_id = :order");
            params.put("order", orderId);
        }
        var count = jdbc.sql("select count(*) from return_request" + where);
        var list = jdbc.sql("select * from return_request" + where
                + " order by created_at, id limit :limit offset :offset");
        for (Map.Entry<String, Object> e : params.entrySet()) {
            count = count.param(e.getKey(), e.getValue());
            list = list.param(e.getKey(), e.getValue());
        }
        long total = count.query(Long.class).single();
        List<Row> rows = list.param("limit", s).param("offset", (long) p * s).query(ReturnService::row).list();
        return PageResponse.of(rows.stream().map(this::view).toList(), p, s, total);
    }

    @PreAuthorize("hasAuthority('ORDER_VIEW')")
    @Transactional(readOnly = true)
    public StaffView get(UUID id) {
        return view(find(id));
    }

    /** The return just written, for the response of the mutation that wrote it (no separate read permission). */
    StaffView written(UUID id) {
        return view(find(id));
    }

    /** EP-RET-03: approve or reject with a reason. The period was checked when the return was requested. */
    @PreAuthorize("hasAuthority('RETURN_DECIDE')")
    @Transactional
    public StaffView decide(UUID id, DecisionInput input) {
        String decision = AftersalesSupport.decision(input == null ? null : input.decision());
        String reason = AftersalesSupport.text("reason", input.reason(), 500, true);
        UUID staff = CurrentPrincipal.staffId();
        Row r = lockReturn(id);
        if (!"REQUESTED".equals(r.state())) {
            throw invalid(r.state());
        }
        String to = "APPROVE".equals(decision) ? "APPROVED" : "REJECTED";
        Timestamp now = Timestamp.from(clock.instant());
        jdbc.sql("""
                update return_request set state = :to, decided_by = :staff, decided_at = :now, decision_reason = :reason,
                    updated_at = :now, version = version + 1
                where id = :id and state = 'REQUESTED'""")
            .param("to", to).param("staff", staff).param("now", now).param("reason", reason).param("id", id).update();
        lifecycle.recordHistory(r.orderId(), "RETURN", "REQUESTED", to, staff, reason);
        audit.record(AuditEntry.staff(staff, "APPROVED".equals(to) ? "RETURN_APPROVED" : "RETURN_REJECTED")
            .resource("RETURN_REQUEST", id).previous(Map.of("state", "REQUESTED")).next(Map.of("state", to))
            .reason(reason).build());
        publish(r.orderId(), o -> "APPROVED".equals(to)
                ? new AfterSalesEvent.ReturnApproved(id, o.id(), o.reference(), o.customerId(), o.locale())
                : new AfterSalesEvent.ReturnRejected(id, o.id(), o.reference(), o.customerId(), o.locale()));
        return get(id);
    }

    /**
     * EP-RET-04 (FR-RET-009): the goods of an approved return arrive. Staff count each line, from zero up to the
     * requested quantity; each counted line becomes one returned goods item held as returned awaiting inspection
     * (RETURN_RECEIVED movement). A return is received once; nothing becomes sellable here.
     */
    @PreAuthorize("hasAuthority('INVENTORY_INSPECT')")
    @Transactional
    public StaffView receive(UUID id, String key, ReceiptInput input) {
        Map<UUID, Integer> counted = lines(input == null ? null : input.lines(), true);
        if (counted.values().stream().allMatch(q -> q == 0)) {
            throw FieldErrors.invalid("lines", "NOTHING_RECEIVED", "Count at least one unit.");
        }
        UUID staff = CurrentPrincipal.staffId();
        Map<String, Object> canonical = new LinkedHashMap<>();
        canonical.put("return", id.toString());
        canonical.put("lines", counted.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).toList());
        idempotency.execute("RETURN_RECEIPT:" + id, key, json.writeValueAsString(canonical), "RETURN_REQUEST", 200,
                () -> doReceive(id, counted, staff));
        return get(id);
    }

    private UUID doReceive(UUID id, Map<UUID, Integer> counted, UUID staff) {
        Row r = lockReturn(id);
        if (!"APPROVED".equals(r.state())) {
            throw invalid(r.state());
        }
        record Requested(UUID returnLineId, UUID orderLineId, int quantity) {
        }
        Map<UUID, Requested> requested = new HashMap<>();
        jdbc.sql("select id, order_line_id, quantity from return_line where return_request_id = :r").param("r", id)
            .query((rs, n) -> requested.put(rs.getObject("order_line_id", UUID.class),
                    new Requested(rs.getObject("id", UUID.class), rs.getObject("order_line_id", UUID.class),
                            rs.getInt("quantity"))))
            .list();
        for (Map.Entry<UUID, Integer> e : counted.entrySet()) {
            Requested line = requested.get(e.getKey());
            if (line == null) {
                throw FieldErrors.invalid("lines", "NOT_IN_RETURN", "An order line is not part of this return.");
            }
            if (e.getValue() > line.quantity()) {
                throw new ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, AftersalesCodes.QUANTITY_EXCEEDS_RETURNABLE,
                        "More units than the return requested.",
                        Map.of("orderLineId", e.getKey().toString(), "requestedQuantity", line.quantity()));
            }
        }
        OrderQuery.OrderSummary order = orders.summary(r.orderId()).orElseThrow();
        Map<UUID, OrderQuery.Line> byLine = new HashMap<>();
        order.lines().forEach(l -> byLine.put(l.orderLineId(), l));
        Map<UUID, Integer> alreadyReceived = received(r.orderId());
        Timestamp now = Timestamp.from(clock.instant());
        // Ascending SKU order, the balance lock order of the inventory module.
        List<Map.Entry<UUID, Integer>> ordered = new ArrayList<>(counted.entrySet().stream()
            .filter(e -> e.getValue() > 0).toList());
        ordered.sort(Comparator.comparing(e -> byLine.get(e.getKey()).skuId().toString()));
        for (Map.Entry<UUID, Integer> e : ordered) {
            OrderQuery.Line line = byLine.get(e.getKey());
            // Never more back than was supplied, across returns and failed-delivery recovery together.
            if (alreadyReceived.getOrDefault(line.orderLineId(), 0) + e.getValue() > line.quantity()) {
                throw new ProblemException(HttpStatus.CONFLICT, AftersalesCodes.QUANTITY_EXCEEDS_RETURNABLE,
                        "More units than were supplied would have come back.",
                        Map.of("orderLineId", line.orderLineId().toString()));
            }
            UUID item = jdbc.sql("""
                    insert into returned_goods_item (source_type, return_line_id, order_id, order_line_id, sku_id,
                        quantity, received_by, received_at)
                    values ('RETURN', :rl, :o, :l, :sku, :q, :staff, :now) returning id""")
                .param("rl", requested.get(e.getKey()).returnLineId()).param("o", r.orderId())
                .param("l", line.orderLineId()).param("sku", line.skuId()).param("q", e.getValue())
                .param("staff", staff).param("now", now).query(UUID.class).single();
            returnedStock.receive(item, line.skuId(), e.getValue(), "RETURN", AftersalesSupport.staff(staff));
        }
        jdbc.sql("""
                update return_request set state = 'GOODS_RECEIVED', received_by = :staff, received_at = :now,
                    updated_at = :now, version = version + 1
                where id = :id and state = 'APPROVED'""")
            .param("staff", staff).param("now", now).param("id", id).update();
        lifecycle.recordHistory(r.orderId(), "RETURN", "APPROVED", "GOODS_RECEIVED", staff, null);
        audit.record(AuditEntry.staff(staff, "RETURN_GOODS_RECEIVED").resource("RETURN_REQUEST", id)
            .previous(Map.of("state", "APPROVED")).next(Map.of("state", "GOODS_RECEIVED", "items", ordered.size(),
                    "units", ordered.stream().mapToInt(Map.Entry::getValue).sum()))
            .build());
        publish(r.orderId(), o -> new AfterSalesEvent.ReturnReceived(id, o.id(), o.reference(), o.customerId(),
                o.locale()));
        return id;
    }

    private Map<UUID, Integer> received(UUID orderId) {
        Map<UUID, Integer> received = new HashMap<>();
        jdbc.sql("select order_line_id, sum(quantity) from returned_goods_item where order_id = :o group by 1")
            .param("o", orderId).query((rs, n) -> received.put(rs.getObject(1, UUID.class), rs.getInt(2))).list();
        return received;
    }

    /**
     * Called by inspection with the order already locked: the return becomes ASSESSED once every item it received is
     * classified.
     */
    void assessIfComplete(UUID returnId, UUID staff, Timestamp now) {
        long open = jdbc.sql("""
                select count(*) from returned_goods_item g join return_line rl on rl.id = g.return_line_id
                where rl.return_request_id = :r and g.inspected_at is null""").param("r", returnId).query(Long.class)
            .single();
        if (open > 0) {
            return;
        }
        UUID orderId = jdbc.sql("""
                update return_request set state = 'ASSESSED', assessed_at = :now, updated_at = :now,
                    version = version + 1
                where id = :id and state = 'GOODS_RECEIVED' returning order_id""")
            .param("now", now).param("id", returnId).query(UUID.class).optional().orElse(null);
        if (orderId != null) {
            lifecycle.recordHistory(orderId, "RETURN", "GOODS_RECEIVED", "ASSESSED", staff, null);
            audit.record(AuditEntry.staff(staff, "RETURN_ASSESSED").resource("RETURN_REQUEST", returnId)
                .previous(Map.of("state", "GOODS_RECEIVED")).next(Map.of("state", "ASSESSED")).build());
            publish(orderId, o -> new AfterSalesEvent.ReturnInspected(returnId, o.id(), o.reference(),
                    o.customerId(), o.locale()));
        }
    }

    // ---- reads --------------------------------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<CustomerView> forCustomer(UUID orderId) {
        return jdbc.sql("select * from return_request where order_id = :o order by created_at, id")
            .param("o", orderId).query(ReturnService::row).list().stream()
            .map(r -> new CustomerView(r.id(), r.state(), r.reason(), r.createdAt(), r.decidedAt(),
                    lineViews(r.id()).stream().map(l -> new CustomerLineView(l.orderLineId(), l.quantity())).toList()))
            .toList();
    }

    List<StaffView> forOrder(UUID orderId) {
        return jdbc.sql("select * from return_request where order_id = :o order by created_at, id")
            .param("o", orderId).query(ReturnService::row).list().stream().map(this::view).toList();
    }

    /** Locks the order (step 1) and then the return row. */
    private Row lockReturn(UUID id) {
        UUID orderId = jdbc.sql("select order_id from return_request where id = :id").param("id", id)
            .query(UUID.class).optional().orElseThrow(ReturnService::notFound);
        lifecycle.lock(orderId);
        return jdbc.sql("select * from return_request where id = :id for update").param("id", id)
            .query(ReturnService::row).single();
    }

    private Row find(UUID id) {
        return jdbc.sql("select * from return_request where id = :id").param("id", id).query(ReturnService::row)
            .optional().orElseThrow(ReturnService::notFound);
    }

    private StaffView view(Row r) {
        String reference = orders.summary(r.orderId()).map(OrderQuery.OrderSummary::reference).orElse(null);
        return new StaffView(r.id(), r.orderId(), reference, r.requestedByType(), r.requestedById(), r.reason(),
                r.state(), r.decidedBy(), r.decidedAt(), r.decisionReason(), r.receivedBy(), r.receivedAt(),
                r.assessedAt(), r.createdAt(), lineViews(r.id()), r.version());
    }

    /** Lines with their SKU from the order snapshot (through {@link OrderQuery}, never the ordering tables). */
    private List<LineView> lineViews(UUID returnId) {
        UUID orderId = jdbc.sql("select order_id from return_request where id = :r").param("r", returnId)
            .query(UUID.class).single();
        Map<UUID, UUID> skus = new HashMap<>();
        orders.summary(orderId).ifPresent(o -> o.lines().forEach(l -> skus.put(l.orderLineId(), l.skuId())));
        return jdbc.sql("""
                select rl.id, rl.order_line_id, rl.quantity, g.quantity as received, g.id as item
                from return_line rl left join returned_goods_item g on g.return_line_id = rl.id
                where rl.return_request_id = :r order by rl.id""")
            .param("r", returnId)
            .query((rs, n) -> new LineView(rs.getObject("id", UUID.class), rs.getObject("order_line_id", UUID.class),
                    skus.get(rs.getObject("order_line_id", UUID.class)), rs.getInt("quantity"),
                    (Integer) rs.getObject("received"), rs.getObject("item", UUID.class)))
            .list();
    }

    static ProblemException invalid(String current) {
        return new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                "The return is not in a state that allows this.", Map.of("currentState", current));
    }

    static ProblemException notFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, AftersalesCodes.RETURN_NOT_FOUND,
                "The return does not exist.");
    }

    private static Row row(ResultSet rs, int n) throws SQLException {
        return new Row(rs.getObject("id", UUID.class), rs.getObject("order_id", UUID.class),
                rs.getString("requested_by_type"), rs.getObject("requested_by_id", UUID.class), rs.getString("reason"),
                rs.getString("state"), rs.getObject("decided_by", UUID.class),
                AftersalesSupport.instant(rs, "decided_at"), rs.getString("decision_reason"),
                rs.getObject("received_by", UUID.class), AftersalesSupport.instant(rs, "received_at"),
                AftersalesSupport.instant(rs, "assessed_at"), AftersalesSupport.instant(rs, "created_at"),
                rs.getLong("version"));
    }
}
