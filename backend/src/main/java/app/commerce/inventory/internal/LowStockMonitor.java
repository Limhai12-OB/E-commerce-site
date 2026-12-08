package app.commerce.inventory.internal;

import java.sql.Timestamp;
import java.time.Clock;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Task 19A, FR-INV-006 monitoring: keeps one open {@code inventory_low_stock_signal} per active SKU whose available
 * stock (sellable minus reserved at the active location, as {@link InventoryQueryService} computes it) is at or below
 * its low-stock level. A SKU without a level is never flagged. Signals close when stock recovers above the level, the
 * level is removed, or the SKU is deactivated, so each fall below the level is recorded once however often this runs.
 * Safe on several instances: closing is idempotent and the partial unique index lets only one open signal exist.
 * It reads stock and writes only its own signal table; it never changes stock.
 */
@Component
class LowStockMonitor {

    private static final String AVAILABLE = """
            select b.sku_id, sum(b.sellable - b.reserved) as available
            from inventory_balance b join inventory_location l on l.id = b.location_id and l.is_active
            group by b.sku_id""";

    private final JdbcClient jdbc;
    private final Clock clock;

    LowStockMonitor(JdbcClient jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    record Result(int opened, int closed) {
    }

    @Transactional
    public Result run() {
        Timestamp now = Timestamp.from(clock.instant());
        int closed = jdbc.sql("""
                update inventory_low_stock_signal s set closed_at = :now,
                    close_reason = case when k.low_stock_level is null then 'LEVEL_REMOVED'
                                        when not k.is_active then 'SKU_INACTIVE' else 'RECOVERED' end
                from sku k left join (%s) a on a.sku_id = k.id
                where s.sku_id = k.id and s.closed_at is null
                  and (k.low_stock_level is null or not k.is_active or coalesce(a.available, 0) > k.low_stock_level)
                """.formatted(AVAILABLE)).param("now", now).update();
        int opened = jdbc.sql("""
                insert into inventory_low_stock_signal (sku_id, low_stock_level, available_at_open, opened_at)
                select k.id, k.low_stock_level, coalesce(a.available, 0), :now
                from sku k left join (%s) a on a.sku_id = k.id
                where k.is_active and k.low_stock_level is not null and coalesce(a.available, 0) <= k.low_stock_level
                on conflict (sku_id) where closed_at is null do nothing
                """.formatted(AVAILABLE)).param("now", now).update();
        return new Result(opened, closed);
    }
}
