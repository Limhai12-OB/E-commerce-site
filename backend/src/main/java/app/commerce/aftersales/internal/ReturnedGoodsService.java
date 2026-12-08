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

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.fulfillment.FulfillmentCancellation;
import app.commerce.inventory.ReturnedStock;
import app.commerce.ordering.OrderLifecycle;
import app.commerce.ordering.OrderQuery;
import app.commerce.shared.ProblemException;
import app.commerce.shared.idempotency.IdempotencyService;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.web.FieldErrors;
import app.commerce.shared.web.PageRequests;
import app.commerce.shared.web.PageResponse;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

/**
 * Returned goods held for inspection (Task 18A; OP-07, WF-12, WF-14; FR-DLV-010, FR-RET-009, FR-RET-010, FR-INV-014).
 *
 * <p>Failed-delivery recovery: after a failed delivery is cancelled the stock stays deducted (the goods left the store).
 * The package is <em>awaiting recovery</em> until staff receive it; received units are <em>awaiting inspection</em>
 * ({@code returned_pending}); inspection classifies every unit as <em>sellable</em> (restored to sellable stock) or
 * <em>damaged</em>. Nothing is restored automatically, and a unit is classified once: the item row is updated once
 * under its lock, and the ledger's unique source key refuses a second movement for the same item. Across returns and
 * recovery, no more units of an order line come back than were supplied.
 */
@Service
class ReturnedGoodsService {

    private final JdbcClient jdbc;
    private final OrderQuery orders;
    private final OrderLifecycle lifecycle;
    private final FulfillmentCancellation fulfillment;
    private final ReturnedStock returnedStock;
    private final ReturnService returns;
    private final IdempotencyService idempotency;
    private final JsonMapper json;
    private final AuditLog audit;
    private final Clock clock;

    ReturnedGoodsService(JdbcClient jdbc, OrderQuery orders, OrderLifecycle lifecycle,
            FulfillmentCancellation fulfillment, ReturnedStock returnedStock, ReturnService returns,
            IdempotencyService idempotency, JsonMapper json, AuditLog audit, Clock clock) {
        this.jdbc = jdbc;
        this.orders = orders;
        this.lifecycle = lifecycle;
        this.fulfillment = fulfillment;
        this.returnedStock = returnedStock;
        this.returns = returns;
        this.idempotency = idempotency;
        this.json = json;
        this.audit = audit;
        this.clock = clock;
    }

    // ---- views --------------------------------------------------------------------------------------------------

    record RecoveryInput(String orderReference, List<ReturnService.LineInput> lines) {
    }

    record InspectionInput(Integer sellableQuantity, Integer damagedQuantity, String conditionNote) {
    }

    /** {@code status}: AWAITING_INSPECTION, or INSPECTED with the classification. */
    record ItemView(UUID id, String sourceType, String status, UUID returnRequestId, UUID fulfillmentId,
            UUID orderId, String orderReference, UUID orderLineId, UUID skuId, int quantity, UUID receivedBy,
            Instant receivedAt, Integer sellableQuantity, Integer damagedQuantity, String conditionNote,
            UUID inspectedBy, Instant inspectedAt) {
    }

    record ExpectedLine(UUID orderLineId, UUID skuId, int expectedQuantity, int receivedQuantity) {
    }

    /**
     * Goods the business expects back. {@code sourceType} FAILED_DELIVERY with {@code status} AWAITING_RECOVERY
     * (nothing received yet) or PARTLY_RECEIVED; or RETURN with status AWAITING_GOODS (approved, not received).
     */
    record Expected(String sourceType, String status, UUID orderId, String orderReference,
            UUID cancellationRequestId, UUID returnRequestId, UUID fulfillmentId, Instant since,
            List<ExpectedLine> lines) {
    }

    /** Failed-delivery recovery status of a cancelled order, for the order's after-sales view. */
    record Recovery(String status, int expectedUnits, int receivedUnits, int awaitingInspectionUnits,
            int sellableUnits, int damagedUnits) {
    }

    private record Item(UUID id, String sourceType, UUID returnLineId, UUID fulfillmentId, UUID orderId,
            UUID orderLineId, UUID skuId, int quantity, UUID receivedBy, Instant receivedAt, Integer sellable,
            Integer damaged, String note, UUID inspectedBy, Instant inspectedAt) {
    }

    // ---- failed-delivery recovery (EP-RET-05) -------------------------------------------------------------------

    /**
     * EP-RET-05 (FR-DLV-010): staff receive the package of a cancelled failed delivery. Each counted line becomes a
     * returned goods item awaiting inspection; the first receipt moves the delivery to RETURNED_TO_BUSINESS. A package
     * may come back in parts, never more than was dispatched.
     */
    @PreAuthorize("hasAuthority('INVENTORY_INSPECT')")
    @Transactional
    public List<ItemView> receiveRecovery(String key, RecoveryInput input) {
        String reference = AftersalesSupport.text("orderReference", input == null ? null : input.orderReference(),
                40, true);
        Map<UUID, Integer> counted = ReturnService.lines(input.lines(), false);
        UUID staff = CurrentPrincipal.staffId();
        OrderQuery.OrderSummary found = AftersalesSupport.order(orders, reference);
        Map<String, Object> canonical = new LinkedHashMap<>();
        canonical.put("order", found.id().toString());
        canonical.put("lines", counted.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).toList());
        IdempotencyService.Outcome outcome = idempotency.execute("RECOVERY_RECEIPT:" + found.id(), key,
                json.writeValueAsString(canonical), "ORDER", 201, () -> doReceiveRecovery(found.id(), counted, staff));
        return items("g.order_id = :o and g.source_type = 'FAILED_DELIVERY'", Map.of("o", outcome.resourceId()));
    }

    private UUID doReceiveRecovery(UUID orderId, Map<UUID, Integer> counted, UUID staff) {
        OrderQuery.OrderSummary order = lifecycle.lock(orderId);
        UUID fulfillmentId = jdbc.sql("""
                select fulfillment_id from cancellation_request
                where order_id = :o and state = 'APPROVED' and effect = 'AWAITING_GOODS_RETURN'""")
            .param("o", orderId).query(UUID.class).optional()
            .orElseThrow(() -> new ProblemException(HttpStatus.CONFLICT, AftersalesCodes.RECOVERY_NOT_EXPECTED,
                    "No goods are expected back for this order. Only a cancelled failed delivery is received here.",
                    Map.of("orderState", order.state())));
        Map<UUID, OrderQuery.Line> byLine = new HashMap<>();
        order.lines().forEach(l -> byLine.put(l.orderLineId(), l));
        Map<UUID, Integer> received = received(orderId);
        int i = 0;
        for (Map.Entry<UUID, Integer> e : counted.entrySet()) {
            OrderQuery.Line line = byLine.get(e.getKey());
            if (line == null) {
                throw FieldErrors.invalid("lines[" + i + "].orderLineId", "NOT_IN_ORDER",
                        "This line is not part of the order.");
            }
            int remaining = line.quantity() - received.getOrDefault(line.orderLineId(), 0);
            if (e.getValue() > remaining) {
                throw new ProblemException(HttpStatus.CONFLICT, AftersalesCodes.QUANTITY_EXCEEDS_RETURNABLE,
                        "More units than were dispatched and not already received.",
                        Map.of("orderLineId", line.orderLineId().toString(), "remainingQuantity",
                                Math.max(0, remaining)));
            }
            i++;
        }
        // The fulfillment row is locked before the balances (lock order step 2 before step 5).
        fulfillment.markGoodsReturned(orderId, staff);
        Timestamp now = Timestamp.from(clock.instant());
        List<Map.Entry<UUID, Integer>> ordered = new ArrayList<>(counted.entrySet());
        ordered.sort(Comparator.comparing(e -> byLine.get(e.getKey()).skuId().toString()));
        for (Map.Entry<UUID, Integer> e : ordered) {
            OrderQuery.Line line = byLine.get(e.getKey());
            UUID item = jdbc.sql("""
                    insert into returned_goods_item (source_type, fulfillment_id, order_id, order_line_id, sku_id,
                        quantity, received_by, received_at)
                    values ('FAILED_DELIVERY', :f, :o, :l, :sku, :q, :staff, :now) returning id""")
                .param("f", fulfillmentId).param("o", orderId).param("l", line.orderLineId())
                .param("sku", line.skuId()).param("q", e.getValue()).param("staff", staff).param("now", now)
                .query(UUID.class).single();
            returnedStock.receive(item, line.skuId(), e.getValue(), "FAILED_DELIVERY", AftersalesSupport.staff(staff));
        }
        audit.record(AuditEntry.staff(staff, "FAILED_DELIVERY_GOODS_RECEIVED").resource("ORDER", orderId)
            .next(Map.of("items", ordered.size(), "units", ordered.stream().mapToInt(Map.Entry::getValue).sum()))
            .build());
        return orderId;
    }

    // ---- inspection (EP-RET-07) ---------------------------------------------------------------------------------

    /**
     * EP-RET-07 (FR-RET-010, OP-07): every unit of the item is classified, sellable or damaged, with a condition note,
     * and moved accordingly in one transaction. A second inspection of the same item is refused (409
     * {@code ALREADY_INSPECTED}) and changes nothing.
     */
    @PreAuthorize("hasAuthority('INVENTORY_INSPECT')")
    @Transactional
    public ItemView inspect(UUID id, InspectionInput input) {
        Integer sellable = input == null ? null : input.sellableQuantity();
        Integer damaged = input == null ? null : input.damagedQuantity();
        if (sellable == null || sellable < 0) {
            throw FieldErrors.invalid("sellableQuantity", sellable == null ? "REQUIRED" : "INVALID",
                    "Use a whole number of zero or more.");
        }
        if (damaged == null || damaged < 0) {
            throw FieldErrors.invalid("damagedQuantity", damaged == null ? "REQUIRED" : "INVALID",
                    "Use a whole number of zero or more.");
        }
        String note = AftersalesSupport.text("conditionNote", input.conditionNote(), 1000, true);
        UUID staff = CurrentPrincipal.staffId();
        UUID orderId = jdbc.sql("select order_id from returned_goods_item where id = :id").param("id", id)
            .query(UUID.class).optional().orElseThrow(ReturnedGoodsService::notFound);
        lifecycle.lock(orderId);
        Item item = jdbc.sql("select * from returned_goods_item where id = :id for update").param("id", id)
            .query(ReturnedGoodsService::row).single();
        if (item.inspectedAt() != null) {
            throw new ProblemException(HttpStatus.CONFLICT, AftersalesCodes.ALREADY_INSPECTED,
                    "These goods have already been inspected.",
                    Map.of("inspectedAt", item.inspectedAt().toString(), "sellableQuantity", item.sellable(),
                            "damagedQuantity", item.damaged()));
        }
        if (sellable + damaged != item.quantity()) {
            throw FieldErrors.invalid("sellableQuantity", "UNITS_NOT_ACCOUNTED",
                    "Classify every unit received: sellable plus damaged must equal " + item.quantity() + ".");
        }
        Timestamp now = Timestamp.from(clock.instant());
        int updated = jdbc.sql("""
                update returned_goods_item set sellable_quantity = :s, damaged_quantity = :d, condition_note = :note,
                    inspected_by = :staff, inspected_at = :now
                where id = :id and inspected_at is null""")
            .param("s", sellable).param("d", damaged).param("note", note).param("staff", staff).param("now", now)
            .param("id", id).update();
        if (updated != 1) {
            throw new ProblemException(HttpStatus.CONFLICT, AftersalesCodes.ALREADY_INSPECTED,
                    "These goods have already been inspected.");
        }
        returnedStock.classify(id, item.skuId(), sellable, damaged, item.sourceType(), AftersalesSupport.staff(staff));
        audit.record(AuditEntry.staff(staff, "RETURNED_GOODS_INSPECTED").resource("RETURNED_GOODS", id)
            .next(Map.of("sellable", sellable, "damaged", damaged, "sourceType", item.sourceType())).build());
        if (item.returnLineId() != null) {
            UUID returnId = jdbc.sql("select return_request_id from return_line where id = :id")
                .param("id", item.returnLineId()).query(UUID.class).single();
            returns.assessIfComplete(returnId, staff, now);
        }
        return get(id);
    }

    // ---- reads (EP-RET-06 and additions) ------------------------------------------------------------------------

    @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
    @Transactional(readOnly = true)
    public PageResponse<ItemView> list(String status, String sourceType, Integer page, Integer size) {
        String filter = status == null ? "AWAITING_INSPECTION" : status;
        if (!Set.of("AWAITING_INSPECTION", "INSPECTED", "ALL").contains(filter)) {
            throw FieldErrors.invalid("status", "INVALID_FILTER", "Use AWAITING_INSPECTION, INSPECTED, or ALL.");
        }
        if (sourceType != null && !Set.of("RETURN", "FAILED_DELIVERY").contains(sourceType)) {
            throw FieldErrors.invalid("sourceType", "INVALID_FILTER", "Use RETURN or FAILED_DELIVERY.");
        }
        int p = PageRequests.page(page);
        int s = PageRequests.size(size);
        StringBuilder where = new StringBuilder("true");
        Map<String, Object> params = new LinkedHashMap<>();
        if ("AWAITING_INSPECTION".equals(filter)) {
            where.append(" and g.inspected_at is null");
        } else if ("INSPECTED".equals(filter)) {
            where.append(" and g.inspected_at is not null");
        }
        if (sourceType != null) {
            where.append(" and g.source_type = :source");
            params.put("source", sourceType);
        }
        var count = jdbc.sql("select count(*) from returned_goods_item g where " + where);
        for (Map.Entry<String, Object> e : params.entrySet()) {
            count = count.param(e.getKey(), e.getValue());
        }
        long total = count.query(Long.class).single();
        Map<String, Object> paged = new LinkedHashMap<>(params);
        paged.put("limit", s);
        paged.put("offset", (long) p * s);
        return PageResponse.of(items(where + " limit :limit offset :offset", paged), p, s, total);
    }

    @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
    @Transactional(readOnly = true)
    public ItemView get(UUID id) {
        List<ItemView> found = items("g.id = :id", Map.of("id", id));
        if (found.isEmpty()) {
            throw notFound();
        }
        return found.getFirst();
    }

    /** Goods expected back and not yet (fully) received: cancelled failed deliveries and approved returns. */
    @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
    @Transactional(readOnly = true)
    public List<Expected> expected() {
        record Pending(UUID id, UUID orderId, UUID fulfillmentId, Instant since) {
        }
        List<Expected> result = new ArrayList<>();
        List<Pending> cancelled = jdbc.sql("""
                select id, order_id, fulfillment_id, decided_at from cancellation_request
                where state = 'APPROVED' and effect = 'AWAITING_GOODS_RETURN' order by decided_at, id""")
            .query((rs, n) -> new Pending(rs.getObject("id", UUID.class), rs.getObject("order_id", UUID.class),
                    rs.getObject("fulfillment_id", UUID.class), AftersalesSupport.instant(rs, "decided_at")))
            .list();
        for (Pending c : cancelled) {
            OrderQuery.OrderSummary order = orders.summary(c.orderId()).orElseThrow();
            Map<UUID, Integer> received = received(c.orderId());
            List<ExpectedLine> lines = order.lines().stream().map(l -> new ExpectedLine(l.orderLineId(), l.skuId(),
                    l.quantity(), received.getOrDefault(l.orderLineId(), 0))).toList();
            int expectedUnits = lines.stream().mapToInt(ExpectedLine::expectedQuantity).sum();
            int receivedUnits = lines.stream().mapToInt(ExpectedLine::receivedQuantity).sum();
            if (receivedUnits < expectedUnits) {
                result.add(new Expected("FAILED_DELIVERY", receivedUnits == 0 ? "AWAITING_RECOVERY" : "PARTLY_RECEIVED",
                        c.orderId(), order.reference(), c.id(), null, c.fulfillmentId(), c.since(), lines));
            }
        }
        List<Pending> approved = jdbc.sql(
                "select id, order_id, decided_at from return_request where state = 'APPROVED' order by decided_at, id")
            .query((rs, n) -> new Pending(rs.getObject("id", UUID.class), rs.getObject("order_id", UUID.class), null,
                    AftersalesSupport.instant(rs, "decided_at")))
            .list();
        for (Pending r : approved) {
            OrderQuery.OrderSummary order = orders.summary(r.orderId()).orElseThrow();
            Map<UUID, UUID> skus = new HashMap<>();
            order.lines().forEach(l -> skus.put(l.orderLineId(), l.skuId()));
            List<ExpectedLine> lines = jdbc.sql(
                    "select order_line_id, quantity from return_line where return_request_id = :r order by id")
                .param("r", r.id())
                .query((rs, m) -> new ExpectedLine(rs.getObject(1, UUID.class), skus.get(rs.getObject(1, UUID.class)),
                        rs.getInt(2), 0))
                .list();
            result.add(new Expected("RETURN", "AWAITING_GOODS", r.orderId(), order.reference(), null, r.id(), null,
                    r.since(), lines));
        }
        return result;
    }

    /** The failed-delivery recovery of a cancelled order, or null when none is expected. */
    Recovery recovery(UUID orderId) {
        boolean awaiting = jdbc.sql("""
                select count(*) from cancellation_request
                where order_id = :o and state = 'APPROVED' and effect = 'AWAITING_GOODS_RETURN'""")
            .param("o", orderId).query(Long.class).single() > 0;
        if (!awaiting) {
            return null;
        }
        int expectedUnits = orders.summary(orderId).map(o -> o.lines().stream().mapToInt(OrderQuery.Line::quantity)
            .sum()).orElse(0);
        int[] totals = jdbc.sql("""
                select coalesce(sum(quantity), 0), coalesce(sum(quantity) filter (where inspected_at is null), 0),
                    coalesce(sum(sellable_quantity), 0), coalesce(sum(damaged_quantity), 0)
                from returned_goods_item where order_id = :o and source_type = 'FAILED_DELIVERY'""")
            .param("o", orderId)
            .query((rs, n) -> new int[] {rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getInt(4)}).single();
        String status;
        if (totals[0] == 0) {
            status = "AWAITING_RECOVERY";
        } else if (totals[1] > 0) {
            status = "AWAITING_INSPECTION";
        } else if (totals[0] < expectedUnits) {
            status = "PARTLY_RECEIVED";
        } else {
            status = "INSPECTED";
        }
        return new Recovery(status, expectedUnits, totals[0], totals[1], totals[2], totals[3]);
    }

    List<ItemView> forOrder(UUID orderId) {
        return items("g.order_id = :o", Map.of("o", orderId));
    }

    private Map<UUID, Integer> received(UUID orderId) {
        Map<UUID, Integer> received = new HashMap<>();
        jdbc.sql("select order_line_id, sum(quantity) from returned_goods_item where order_id = :o group by 1")
            .param("o", orderId).query((rs, n) -> received.put(rs.getObject(1, UUID.class), rs.getInt(2))).list();
        return received;
    }

    /** {@code where} uses the alias {@code g} and may end in a limit clause; items are ordered by receipt. */
    private List<ItemView> items(String where, Map<String, Object> params) {
        String clause = where;
        String limit = "";
        int at = where.indexOf(" limit ");
        if (at >= 0) {
            clause = where.substring(0, at);
            limit = where.substring(at);
        }
        var statement = jdbc.sql("""
                select g.*, rl.return_request_id from returned_goods_item g
                left join return_line rl on rl.id = g.return_line_id""" + " where " + clause
                + " order by g.received_at, g.id" + limit);
        for (Map.Entry<String, Object> e : params.entrySet()) {
            statement = statement.param(e.getKey(), e.getValue());
        }
        Map<UUID, String> references = new HashMap<>();
        return statement.query((rs, n) -> {
            Item i = row(rs, n);
            String reference = references.computeIfAbsent(i.orderId(),
                    o -> orders.summary(o).map(OrderQuery.OrderSummary::reference).orElse(null));
            return new ItemView(i.id(), i.sourceType(), i.inspectedAt() == null ? "AWAITING_INSPECTION" : "INSPECTED",
                    rs.getObject("return_request_id", UUID.class), i.fulfillmentId(), i.orderId(), reference,
                    i.orderLineId(), i.skuId(), i.quantity(), i.receivedBy(), i.receivedAt(), i.sellable(),
                    i.damaged(), i.note(), i.inspectedBy(), i.inspectedAt());
        }).list();
    }

    static ProblemException notFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, AftersalesCodes.RETURNED_GOODS_NOT_FOUND,
                "The returned goods record does not exist.");
    }

    private static Item row(ResultSet rs, int n) throws SQLException {
        return new Item(rs.getObject("id", UUID.class), rs.getString("source_type"),
                rs.getObject("return_line_id", UUID.class), rs.getObject("fulfillment_id", UUID.class),
                rs.getObject("order_id", UUID.class), rs.getObject("order_line_id", UUID.class),
                rs.getObject("sku_id", UUID.class), rs.getInt("quantity"), rs.getObject("received_by", UUID.class),
                AftersalesSupport.instant(rs, "received_at"), (Integer) rs.getObject("sellable_quantity"),
                (Integer) rs.getObject("damaged_quantity"), rs.getString("condition_note"),
                rs.getObject("inspected_by", UUID.class), AftersalesSupport.instant(rs, "inspected_at"));
    }
}
