package app.commerce.inventory.internal;

import java.sql.Timestamp;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import app.commerce.inventory.InventoryCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.web.CorrelationIdFilter;

import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * The only writer of stock quantities (DATABASE_DESIGN.md Section 9, ADR-006). Every balance change writes exactly one
 * movement in the same transaction; balances are locked in ascending SKU order, so two operations on the same SKUs
 * cannot deadlock; the invariants are checked under the lock and again by the table constraints. Available stock
 * (sellable minus reserved) is derived, never stored.
 */
@Component
class StockLedger {

    /** Lock order: PostgreSQL orders uuid by bytes, which is the order of the lower-case text form. */
    static final Comparator<UUID> LOCK_ORDER = Comparator.comparing(UUID::toString);

    private final JdbcClient jdbc;
    private final Clock clock;

    StockLedger(JdbcClient jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    record Delta(int sellable, int reserved, int damaged, int returned) {

        static Delta sellable(int value) {
            return new Delta(value, 0, 0, 0);
        }

        static Delta damaged(int value) {
            return new Delta(0, 0, value, 0);
        }

        boolean zero() {
            return sellable == 0 && reserved == 0 && damaged == 0 && returned == 0;
        }
    }

    record Change(UUID skuId, String movementType, String referenceType, UUID referenceId, Delta delta) {
    }

    record Balance(UUID skuId, UUID locationId, int sellable, int reserved, int damaged, int returnedPending,
            boolean onSalesHold, long version) {

        int available() {
            return sellable - reserved;
        }
    }

    /** Creates the balance row if it is missing and locks it. */
    @Transactional(propagation = Propagation.MANDATORY)
    public Balance lock(UUID skuId, UUID locationId) {
        jdbc.sql("insert into inventory_balance (sku_id, location_id) values (:sku, :location) on conflict do nothing")
            .param("sku", skuId).param("location", locationId).update();
        return jdbc.sql("select * from inventory_balance where sku_id = :sku and location_id = :location for update")
            .param("sku", skuId).param("location", locationId).query(StockLedger::balance).single();
    }

    /**
     * Applies the changes atomically: all or none. A change that would make a quantity negative is refused with 409
     * {@code INSUFFICIENT_STOCK}; one that would leave sellable stock below reserved stock is refused with 409
     * {@code BLOCKED_BY_RESERVATIONS} (stock promised to customers cannot be removed).
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public List<Balance> apply(UUID locationId, String reason, UUID actor, List<Change> changes) {
        List<Change> ordered = new ArrayList<>(changes.stream().filter(c -> !c.delta().zero()).toList());
        ordered.sort(Comparator.comparing(Change::skuId, LOCK_ORDER));
        List<Balance> result = new ArrayList<>();
        Timestamp now = Timestamp.from(clock.instant());
        String correlation = MDC.get(CorrelationIdFilter.MDC_KEY);
        for (Change change : ordered) {
            Balance before = lock(change.skuId(), locationId);
            Delta d = change.delta();
            int sellable = before.sellable() + d.sellable();
            int reserved = before.reserved() + d.reserved();
            int damaged = before.damaged() + d.damaged();
            int returned = before.returnedPending() + d.returned();
            if (sellable < 0 || reserved < 0 || damaged < 0 || returned < 0) {
                throw insufficient(change.skuId(), before);
            }
            if (reserved > sellable) {
                if (d.sellable() < 0 && before.reserved() > 0) {
                    throw new ProblemException(HttpStatus.CONFLICT, InventoryCodes.BLOCKED_BY_RESERVATIONS,
                            "Stock reserved for customers cannot be removed.",
                            Map.of("skuId", change.skuId().toString(), "reserved", before.reserved(),
                                    "available", before.available()));
                }
                throw insufficient(change.skuId(), before);
            }
            jdbc.sql("""
                    update inventory_balance set sellable = :sellable, reserved = :reserved, damaged = :damaged,
                        returned_pending = :returned, version = version + 1, updated_at = :now
                    where sku_id = :sku and location_id = :location""")
                .param("sellable", sellable).param("reserved", reserved).param("damaged", damaged)
                .param("returned", returned).param("now", now).param("sku", change.skuId())
                .param("location", locationId).update();
            jdbc.sql("""
                    insert into inventory_movement (sku_id, location_id, movement_type, sellable_delta, reserved_delta,
                        damaged_delta, returned_delta, reference_type, reference_id, reason, actor_staff_id,
                        correlation_id, occurred_at)
                    values (:sku, :location, :type, :sellable, :reserved, :damaged, :returned, :refType, :refId,
                        :reason, :actor, :correlation, :now)""")
                .param("sku", change.skuId()).param("location", locationId).param("type", change.movementType())
                .param("sellable", d.sellable()).param("reserved", d.reserved()).param("damaged", d.damaged())
                .param("returned", d.returned()).param("refType", change.referenceType())
                .param("refId", change.referenceId()).param("reason", reason).param("actor", actor)
                .param("correlation", correlation).param("now", now).update();
            result.add(new Balance(change.skuId(), locationId, sellable, reserved, damaged, returned,
                    before.onSalesHold(), before.version() + 1));
        }
        return result;
    }

    private static ProblemException insufficient(UUID skuId, Balance before) {
        return new ProblemException(HttpStatus.CONFLICT, InventoryCodes.INSUFFICIENT_STOCK,
                "There is not enough stock for this change.",
                Map.of("skuId", skuId.toString(), "available", before.available(), "damaged", before.damaged()));
    }

    static Balance balance(java.sql.ResultSet rs, int n) throws java.sql.SQLException {
        return new Balance(rs.getObject("sku_id", UUID.class), rs.getObject("location_id", UUID.class),
                rs.getInt("sellable"), rs.getInt("reserved"), rs.getInt("damaged"), rs.getInt("returned_pending"),
                rs.getBoolean("on_sales_hold"), rs.getLong("version"));
    }
}
