package app.commerce.inventory.internal;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import app.commerce.audit.ActorType;
import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.catalog.CatalogQuery;
import app.commerce.catalog.SkuSummary;
import app.commerce.inventory.InventoryCodes;
import app.commerce.inventory.InventoryReservations;
import app.commerce.inventory.StockAvailability;
import app.commerce.shared.ProblemException;
import app.commerce.shared.web.PageRequests;
import app.commerce.shared.web.PageResponse;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reservations (SM-04). The reservation rows and the balance's {@code reserved} quantity change together, through
 * {@link StockLedger}, in the caller's transaction. Decisions are taken under the balance row locks, in ascending SKU
 * order, so the result is the same with one or many application instances (OP-02).
 */
@Service
class ReservationService implements InventoryReservations, StockAvailability {

    static final String REFERENCE_TYPE = "INVENTORY_RESERVATION";
    static final Set<String> RELEASE_REASONS = Set.of("CANCELLED", "EXPIRED", "UNCOLLECTED_CANCELLED");
    static final Set<String> CONSUME_REASONS = Set.of("DISPATCHED", "COLLECTED");

    private final JdbcClient jdbc;
    private final StockLedger ledger;
    private final InventoryLocations locations;
    private final CatalogQuery catalog;
    private final AuditLog audit;
    private final Clock clock;

    ReservationService(JdbcClient jdbc, StockLedger ledger, InventoryLocations locations, CatalogQuery catalog,
            AuditLog audit, Clock clock) {
        this.jdbc = jdbc;
        this.ledger = ledger;
        this.locations = locations;
        this.catalog = catalog;
        this.audit = audit;
        this.clock = clock;
    }

    /** Why a line cannot be reserved; shown to the customer only as "not available in that quantity". */
    record Shortage(UUID orderLineId, UUID skuId, int requested, int available, String reason) {

        Map<String, Object> asMap() {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("skuId", skuId.toString());
            map.put("requestedQuantity", requested);
            map.put("availableQuantity", available);
            map.put("reason", reason);
            return map;
        }
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public List<Reservation> reserve(UUID orderId, List<Line> lines, Actor actor) {
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("Nothing to reserve");
        }
        Set<UUID> skus = new HashSet<>();
        for (Line line : lines) {
            if (line.quantity() < 1 || !skus.add(line.skuId())) {
                throw new IllegalArgumentException("Each SKU once, with a positive quantity");
            }
        }
        UUID location = locations.active();
        List<Line> ordered = new ArrayList<>(lines);
        ordered.sort(Comparator.comparing(Line::skuId, StockLedger.LOCK_ORDER));
        Map<UUID, SkuSummary> offered = catalog.skus(skus);
        // Lock every balance first, in SKU order, then decide: all lines or none (RULE-RSV-004).
        List<Shortage> shortages = new ArrayList<>();
        for (Line line : ordered) {
            StockLedger.Balance balance = ledger.lock(line.skuId(), location);
            SkuSummary sku = offered.get(line.skuId());
            String reason = null;
            if (sku == null || !sku.offered()) {
                reason = "NOT_PURCHASABLE";
            } else if (balance.onSalesHold()) {
                reason = "UNAVAILABLE";
            } else if (balance.available() < line.quantity()) {
                reason = "INSUFFICIENT";
            }
            if (reason != null) {
                int available = balance.onSalesHold() || sku == null || !sku.offered() ? 0 : balance.available();
                shortages.add(new Shortage(line.orderLineId(), line.skuId(), line.quantity(), Math.max(0, available),
                        reason));
            }
        }
        if (!shortages.isEmpty()) {
            throw new ProblemException(HttpStatus.CONFLICT, InventoryCodes.INSUFFICIENT_STOCK,
                    "Some items are not available in the quantity requested.",
                    Map.of("lines", shortages.stream().map(Shortage::asMap).toList()));
        }
        Timestamp now = Timestamp.from(clock.instant());
        List<StockLedger.Change> changes = new ArrayList<>();
        List<Reservation> created = new ArrayList<>();
        for (Line line : ordered) {
            UUID id = jdbc.sql("""
                    insert into inventory_reservation (order_id, order_line_id, sku_id, location_id, quantity, created_at)
                    values (:order, :line, :sku, :location, :quantity, :now) returning id""")
                .param("order", orderId).param("line", line.orderLineId()).param("sku", line.skuId())
                .param("location", location).param("quantity", line.quantity()).param("now", now)
                .query(UUID.class).single();
            changes.add(new StockLedger.Change(line.skuId(), "RESERVE", REFERENCE_TYPE, id,
                    new StockLedger.Delta(0, line.quantity(), 0, 0)));
            created.add(new Reservation(id, orderId, line.orderLineId(), line.skuId(), line.quantity(), "ACTIVE",
                    now.toInstant(), null, null));
        }
        // The ledger checks again that reserved never exceeds sellable (RULE-RSV-005).
        ledger.apply(location, null, staffId(actor), changes);
        audit.record(entry(actor, "INVENTORY_RESERVED").resource("ORDER", orderId)
            .next(Map.of("lines", created.size(),
                    "units", created.stream().mapToInt(Reservation::quantity).sum()))
            .build());
        return created;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public List<Reservation> release(UUID orderId, String reason, Actor actor) {
        if (!RELEASE_REASONS.contains(reason)) {
            throw new IllegalArgumentException("Unknown release reason " + reason);
        }
        List<Reservation> active = jdbc.sql("""
                select * from inventory_reservation where order_id = :order and state = 'ACTIVE'
                order by sku_id::text for update""").param("order", orderId).query(ReservationService::row).list();
        if (active.isEmpty()) {
            return List.of();
        }
        Timestamp now = Timestamp.from(clock.instant());
        List<StockLedger.Change> changes = new ArrayList<>();
        List<Reservation> released = new ArrayList<>();
        for (Reservation r : active) {
            end(r.id(), "RELEASED", reason, now);
            changes.add(new StockLedger.Change(r.skuId(), "RELEASE", REFERENCE_TYPE, r.id(),
                    new StockLedger.Delta(0, -r.quantity(), 0, 0)));
            released.add(new Reservation(r.id(), r.orderId(), r.orderLineId(), r.skuId(), r.quantity(), "RELEASED",
                    r.createdAt(), now.toInstant(), reason));
        }
        ledger.apply(location(active.getFirst().id()), reason, staffId(actor), changes);
        audit.record(entry(actor, "INVENTORY_RESERVATION_RELEASED").resource("ORDER", orderId).reason(reason)
            .next(Map.of("lines", released.size(),
                    "units", released.stream().mapToInt(Reservation::quantity).sum()))
            .build());
        return released;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Reservation consume(UUID orderLineId, String reason, Actor actor) {
        if (!CONSUME_REASONS.contains(reason)) {
            throw new IllegalArgumentException("Unknown consumption reason " + reason);
        }
        Reservation r = jdbc.sql("select * from inventory_reservation where order_line_id = :line for update")
            .param("line", orderLineId).query(ReservationService::row).optional()
            .orElseThrow(() -> new ProblemException(HttpStatus.NOT_FOUND, app.commerce.shared.ProblemCodes.NOT_FOUND,
                    "No reservation exists for this order line."));
        if (!"ACTIVE".equals(r.state())) {
            audit.record(entry(actor, "INVENTORY_RESERVATION_END_REFUSED").resource("ORDER", r.orderId())
                .reason(reason).next(Map.of("state", r.state())).build());
            throw new ProblemException(HttpStatus.CONFLICT, InventoryCodes.RESERVATION_ENDED,
                    "This reservation has already ended.", Map.of("state", r.state()));
        }
        Timestamp now = Timestamp.from(clock.instant());
        end(r.id(), "CONSUMED", reason, now);
        // One event deducts the units from sellable stock and consumes the reservation (FR-INV-021, RULE-RSV-012).
        ledger.apply(location(r.id()), reason, staffId(actor), List.of(new StockLedger.Change(r.skuId(), "DEDUCT",
                REFERENCE_TYPE, r.id(), new StockLedger.Delta(-r.quantity(), -r.quantity(), 0, 0))));
        audit.record(entry(actor, "INVENTORY_RESERVATION_CONSUMED").resource("ORDER", r.orderId()).reason(reason)
            .next(Map.of("skuId", r.skuId().toString(), "units", r.quantity())).build());
        return new Reservation(r.id(), r.orderId(), r.orderLineId(), r.skuId(), r.quantity(), "CONSUMED",
                r.createdAt(), now.toInstant(), reason);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> forOrder(UUID orderId) {
        return jdbc.sql("select * from inventory_reservation where order_id = :order order by created_at, id")
            .param("order", orderId).query(ReservationService::row).list();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<UUID, Integer> available(Collection<UUID> skuIds) {
        Map<UUID, Integer> result = new HashMap<>();
        if (skuIds == null || skuIds.isEmpty()) {
            return result;
        }
        skuIds.forEach(id -> result.put(id, 0));
        jdbc.sql("""
                select b.sku_id, greatest(b.sellable - b.reserved, 0) as available, b.on_sales_hold
                from inventory_balance b join inventory_location l on l.id = b.location_id and l.is_active
                where b.sku_id = any(:ids)""").param("ids", skuIds.toArray(UUID[]::new))
            .query((rs, n) -> result.put(rs.getObject("sku_id", UUID.class),
                    rs.getBoolean("on_sales_hold") ? 0 : rs.getInt("available")))
            .list();
        return result;
    }

    /** Staff view of a SKU's reservations (EP-INV-08, added in Task 16A). */
    @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
    @Transactional(readOnly = true)
    public PageResponse<Reservation> forSku(UUID skuId, String state, Integer page, Integer size) {
        if (state != null && !Set.of("ACTIVE", "CONSUMED", "RELEASED").contains(state)) {
            throw app.commerce.shared.web.FieldErrors.invalid("state", "INVALID_FILTER", "Unknown state.");
        }
        int p = PageRequests.page(page);
        int s = PageRequests.size(size);
        String where = "where sku_id = :sku" + (state == null ? "" : " and state = :state");
        var count = jdbc.sql("select count(*) from inventory_reservation " + where).param("sku", skuId);
        var list = jdbc.sql("select * from inventory_reservation " + where
                + " order by created_at desc, id desc limit :limit offset :offset").param("sku", skuId)
            .param("limit", s).param("offset", (long) p * s);
        if (state != null) {
            count = count.param("state", state);
            list = list.param("state", state);
        }
        long total = count.query(Long.class).single();
        return PageResponse.of(list.query(ReservationService::row).list(), p, s, total);
    }

    private void end(UUID id, String state, String reason, Timestamp now) {
        int updated = jdbc.sql("""
                update inventory_reservation set state = :state, end_reason = :reason, ended_at = :now
                where id = :id and state = 'ACTIVE'""")
            .param("state", state).param("reason", reason).param("now", now).param("id", id).update();
        if (updated != 1) {
            throw new ProblemException(HttpStatus.CONFLICT, InventoryCodes.RESERVATION_ENDED,
                    "This reservation has already ended.");
        }
    }

    private UUID location(UUID reservationId) {
        return jdbc.sql("select location_id from inventory_reservation where id = :id").param("id", reservationId)
            .query(UUID.class).single();
    }

    private static UUID staffId(Actor actor) {
        return actor != null && actor.type() == ActorType.STAFF ? actor.id() : null;
    }

    private static AuditEntry.Builder entry(Actor actor, String action) {
        if (actor == null) {
            return AuditEntry.system(action);
        }
        return switch (actor.type()) {
            case STAFF -> AuditEntry.staff(actor.id(), action);
            case CUSTOMER -> AuditEntry.customer(actor.id(), action);
            case GUEST -> AuditEntry.guest(action);
            case SYSTEM -> AuditEntry.system(action);
        };
    }

    static Reservation row(ResultSet rs, int n) throws SQLException {
        Timestamp ended = rs.getTimestamp("ended_at");
        return new Reservation(rs.getObject("id", UUID.class), rs.getObject("order_id", UUID.class),
                rs.getObject("order_line_id", UUID.class), rs.getObject("sku_id", UUID.class), rs.getInt("quantity"),
                rs.getString("state"), rs.getTimestamp("created_at").toInstant(),
                ended == null ? null : ended.toInstant(), rs.getString("end_reason"));
    }
}
