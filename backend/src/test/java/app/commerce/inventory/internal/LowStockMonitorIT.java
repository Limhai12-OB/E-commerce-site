package app.commerce.inventory.internal;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import app.commerce.PostgresIntegrationTest;
import app.commerce.TestAccounts;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Task 19A (FR-INV-006): the low-stock monitor records each fall to or below a SKU's level once, however often it
 * runs, closes the signal when stock recovers or the level is removed, and never flags a SKU without a level.
 */
class LowStockMonitorIT extends PostgresIntegrationTest {

    @Autowired
    JdbcClient jdbc;

    @Autowired
    LowStockMonitor monitor;

    @Autowired
    TestAccounts accounts;

    UUID sku(Integer level, int sellable) {
        jdbc.sql("""
                insert into inventory_location (code, name)
                select 'MAIN-STORE', 'Main store' where not exists (select 1 from inventory_location where is_active)""")
            .update();
        UUID product = jdbc.sql("""
                insert into product (slug, state, published_at, created_by) values (:s, 'PUBLISHED', now(), :b)
                returning id""")
            .param("s", "low-" + UUID.randomUUID()).param("b", accounts.staff().id()).query(UUID.class).single();
        UUID sku = jdbc.sql("""
                insert into sku (product_id, sku_code, option_signature, price_amount, price_currency, is_active,
                    low_stock_level)
                values (:p, :c, '', 10.00, 'USD', true, :l) returning id""")
            .param("p", product).param("c", "LOW-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()).param("l", level)
            .query(UUID.class).single();
        jdbc.sql("""
                insert into inventory_balance (sku_id, location_id, sellable)
                select :s, id, 0 from inventory_location where is_active""").param("s", sku).update();
        stock(sku, sellable, 0);
        return sku;
    }

    /**
     * Changes a balance together with a ledger movement, so the shared ledger check stays consistent. Reserved stock
     * is left alone: it must equal active reservations, which this test does not create.
     */
    void stock(UUID sku, int sellable, int reserved) {
        if (sellable == 0 && reserved == 0) {
            return;
        }
        jdbc.sql("""
                update inventory_balance set sellable = sellable + :s, reserved = reserved + :r
                where sku_id = :k""").param("s", sellable).param("r", reserved).param("k", sku).update();
        jdbc.sql("""
                insert into inventory_movement (sku_id, location_id, movement_type, sellable_delta, reserved_delta,
                    damaged_delta, returned_delta, reference_type, reference_id, reason)
                select :k, id, 'ADJUSTMENT', :s, :r, 0, 0, 'TEST_FIXTURE', :ref, 'Low-stock monitor test'
                from inventory_location where is_active""")
            .param("k", sku).param("s", sellable).param("r", reserved).param("ref", UUID.randomUUID()).update();
    }

    long open(UUID sku) {
        return jdbc.sql("select count(*) from inventory_low_stock_signal where sku_id = :s and closed_at is null")
            .param("s", sku).query(Long.class).single();
    }

    @Test
    void aFallBelowTheLevelIsRecordedOnceAndClosedOnRecovery() {
        UUID low = sku(5, 3);
        UUID fine = sku(5, 9);
        UUID unset = sku(null, 0);
        monitor.run();
        monitor.run();
        assertThat(open(low)).isEqualTo(1);
        assertThat(open(fine)).isZero();
        assertThat(open(unset)).as("no level, never low").isZero();
        assertThat(jdbc.sql("select available_at_open from inventory_low_stock_signal where sku_id = :s")
            .param("s", low).query(Integer.class).single()).isEqualTo(3);
        stock(low, 5, 0);
        monitor.run();
        assertThat(open(low)).isZero();
        assertThat(jdbc.sql("select close_reason from inventory_low_stock_signal where sku_id = :s").param("s", low)
            .query(String.class).single()).isEqualTo("RECOVERED");
        stock(low, -4, 0);
        monitor.run();
        assertThat(jdbc.sql("select count(*) from inventory_low_stock_signal where sku_id = :s").param("s", low)
            .query(Long.class).single()).as("a new fall opens a new signal").isEqualTo(2);
        jdbc.sql("update sku set low_stock_level = null where id = :s").param("s", low).update();
        monitor.run();
        assertThat(open(low)).isZero();
    }
}
