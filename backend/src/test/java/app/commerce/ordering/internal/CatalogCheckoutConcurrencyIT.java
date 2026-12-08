package app.commerce.ordering.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import app.commerce.Browser;
import app.commerce.CatalogFixture;
import app.commerce.PostgresIntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Finding F-16A-03 (Task 17A remediation 7.3): order placement and a concurrent catalog change. Placement takes a
 * shared lock on the SKU and product rows before pricing ({@code CatalogQuery.lockForSale}), so a price change or a
 * withdrawal that has not committed yet makes placement wait, and placement then prices the committed state. Inventory
 * locks are not what protects this: the balance row is not touched by a catalog change.
 */
class CatalogCheckoutConcurrencyIT extends PostgresIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    @Autowired
    TransactionTemplate transactions;

    String province;
    CatalogFixture catalog;
    StaffLogin.Signed stock;

    @BeforeEach
    void setUp() throws Exception {
        jdbc.sql("""
                insert into inventory_location (code, name)
                select 'MAIN-STORE', 'Main store' where not exists (select 1 from inventory_location where is_active)""")
            .update();
        StaffLogin.Signed admin = StaffLogin.signedIn(mvc, accounts, "ADMINISTRATOR");
        stock = StaffLogin.signedIn(mvc, accounts, "INVENTORY_MANAGER");
        catalog = new CatalogFixture(admin.browser());
        province = "Province " + UUID.randomUUID().toString().substring(0, 8);
        admin.browser().post("/api/v1/admin/service-areas", """
                {"code":"AREA_%s","name":{"km":"តំបន់","en":"Area"},"definition":{"provinces":["%s"]},"active":true}"""
            .formatted(UUID.randomUUID().toString().substring(0, 8).toUpperCase(), province))
            .andExpect(status().isCreated());
    }

    @Test
    void placementWaitsForAnUncommittedPriceChangeAndThenRefusesTheOldTotal() throws Exception {
        String sku = product();
        Browser guest = cartWith(sku);
        String outcome = whileHolding("update sku set price_amount = 20.00, version = version + 1 where id = :id",
                UUID.fromString(sku), guest);
        assertThat(outcome).startsWith("422").contains("PRICE_CHANGED").contains("20.00");
        assertThat(orders(sku)).isZero();
        assertThat(reserved(sku)).isZero();
    }

    @Test
    void placementWaitsForAnUncommittedWithdrawalAndThenRefusesTheProduct() throws Exception {
        String sku = product();
        Browser guest = cartWith(sku);
        UUID product = jdbc.sql("select product_id from sku where id = :id").param("id", UUID.fromString(sku))
            .query(UUID.class).single();
        String outcome = whileHolding(
                "update product set state = 'WITHDRAWN', version = version + 1 where id = :id", product, guest);
        assertThat(outcome).as("refused, not placed").doesNotStartWith("201").startsWith("4");
        assertThat(orders(sku)).isZero();
        assertThat(reserved(sku)).isZero();
    }

    @Test
    void placementWaitsForAnUncommittedSkuDeactivationAndThenRefusesTheSku() throws Exception {
        String sku = product();
        Browser guest = cartWith(sku);
        String outcome = whileHolding("update sku set is_active = false, version = version + 1 where id = :id",
                UUID.fromString(sku), guest);
        assertThat(outcome).as("refused, not placed").doesNotStartWith("201").startsWith("4");
        assertThat(orders(sku)).isZero();
        assertThat(reserved(sku)).isZero();
    }

    /**
     * Sales holds and adjustments change the balance row under its row lock (inventory module); placement reserves
     * under the same lock, so the two are ordered by the balance row, not by the catalog lock. A stock operation that
     * holds the balance lock makes placement wait; placement then reserves against the committed balance.
     */
    @Test
    void placementWaitsForAStockOperationHoldingTheBalanceRow() throws Exception {
        String sku = product();
        Browser guest = cartWith(sku);
        String outcome = whileHolding("select 1 from inventory_balance where sku_id = :id for update",
                UUID.fromString(sku), guest);
        assertThat(outcome).startsWith("201");
        assertThat(reserved(sku)).isEqualTo(1);
    }

    @Test
    void aCommittedPlacementIsNotRewrittenByALaterPriceChange() throws Exception {
        String sku = product();
        Browser guest = cartWith(sku);
        place(guest).andExpect(status().isCreated());
        jdbc.sql("update sku set price_amount = 99.00 where id = :id").param("id", UUID.fromString(sku)).update();
        assertThat(jdbc.sql("select unit_price_amount::text from order_line where sku_id = :id")
            .param("id", UUID.fromString(sku)).query(String.class).single()).isEqualTo("12.50");
    }

    /**
     * Runs {@code sql} in a transaction that stays open while placement starts, proves placement is waiting on a row
     * lock, then commits it, and returns placement's status and body.
     */
    private String whileHolding(String sql, UUID id, Browser guest) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            CountDownLatch changed = new CountDownLatch(1);
            CountDownLatch release = new CountDownLatch(1);
            Future<?> holder = pool.submit(() -> transactions.executeWithoutResult(s -> {
                if (sql.startsWith("select")) {
                    jdbc.sql(sql).param("id", id).query().listOfRows();
                } else {
                    jdbc.sql(sql).param("id", id).update();
                }
                changed.countDown();
                try {
                    release.await(30, TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }));
            assertThat(changed.await(10, TimeUnit.SECONDS)).isTrue();
            Future<MockHttpServletResponse> placement = pool.submit(() -> place(guest).andReturn().getResponse());
            assertThat(waitingOnLock()).as("placement waits for the uncommitted catalog change").isTrue();
            assertThat(placement.isDone()).isFalse();
            release.countDown();
            holder.get(10, TimeUnit.SECONDS);
            MockHttpServletResponse response = placement.get(30, TimeUnit.SECONDS);
            return response.getStatus() + " " + response.getContentAsString();
        } finally {
            pool.shutdownNow();
        }
    }

    private boolean waitingOnLock() throws InterruptedException {
        for (int i = 0; i < 100; i++) {
            long waiting = jdbc.sql("""
                    select count(*) from pg_stat_activity
                    where datname = current_database() and wait_event_type = 'Lock' and pid <> pg_backend_pid()""")
                .query(Long.class).single();
            if (waiting > 0) {
                return true;
            }
            Thread.sleep(50);
        }
        return false;
    }

    private String product() throws Exception {
        String sku = catalog.published().skuId();
        String body = stock.browser().perform(MockMvcRequestBuilders.post("/api/v1/admin/goods-receipts")
            .header("Idempotency-Key", "r-" + UUID.randomUUID()).contentType("application/json").content("""
                    {"sourceDescription":"Supplier","lines":[{"skuId":"%s","statedQuantity":3,"countedQuantity":3,
                     "damagedQuantity":0}]}""".formatted(sku)))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        stock.browser().postWithIfMatch("/api/v1/admin/goods-receipts/" + CatalogFixture.id(body) + "/confirmation",
            "\"v0\"", null).andExpect(status().isOk());
        return sku;
    }

    private Browser cartWith(String sku) throws Exception {
        Browser guest = Browser.storefront(mvc);
        guest.post("/api/v1/store/cart/items", "{\"skuId\":\"%s\",\"quantity\":1}".formatted(sku))
            .andExpect(status().isOk());
        return guest;
    }

    private org.springframework.test.web.servlet.ResultActions place(Browser guest) throws Exception {
        String cart = JsonPath.read(guest.get("/api/v1/store/cart").andReturn().getResponse().getContentAsString(),
                "$.id");
        return guest.perform(MockMvcRequestBuilders.post("/api/v1/store/orders")
            .header("Idempotency-Key", "o-" + UUID.randomUUID()).contentType("application/json").content("""
                    {"cartId":"%s","expectedTotal":{"amount":"12.50","currency":"USD"},
                     "contact":{"name":"Sok Dara","phone":"012 345 678"},
                     "fulfillment":{"method":"DELIVERY","address":{"recipientName":"Sok Dara",
                       "recipientPhone":"012345678","addressLine":"House 12","province":"%s"}},
                     "paymentMethod":"CASH_ON_DELIVERY"}""".formatted(cart, province)));
    }

    private long orders(String sku) {
        return jdbc.sql("select count(*) from order_line where sku_id = :id").param("id", UUID.fromString(sku))
            .query(Long.class).single();
    }

    private int reserved(String sku) {
        return jdbc.sql("select reserved from inventory_balance where sku_id = :id").param("id", UUID.fromString(sku))
            .query(Integer.class).single();
    }
}
