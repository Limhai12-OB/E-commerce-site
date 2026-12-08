package app.commerce.ordering.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import app.commerce.Browser;
import app.commerce.CatalogFixture;
import app.commerce.PostgresIntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;
import app.commerce.inventory.InventoryReservations;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * AWS-01, FR-INV-011 (AC-INV-008, AC-INV-009): an approved reduction that would break customer reservations is not
 * applied; every order holding a reservation for the SKU becomes an order exception, once; nothing is cancelled and
 * no reservation changes; the still-approved adjustment applies once the reservations are resolved.
 */
class InventoryExceptionIT extends PostgresIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    @Autowired
    InventoryReservations reservations;

    @Autowired
    TransactionTemplate transactions;

    StaffLogin.Signed admin;
    StaffLogin.Signed stock;
    StaffLogin.Signed owner;
    StaffLogin.Signed orders;
    CatalogFixture catalog;
    String province;

    @BeforeEach
    void setUp() throws Exception {
        jdbc.sql("""
                insert into inventory_location (code, name)
                select 'MAIN-STORE', 'Main store' where not exists (select 1 from inventory_location where is_active)""")
            .update();
        admin = StaffLogin.signedIn(mvc, accounts, "ADMINISTRATOR");
        stock = StaffLogin.signedIn(mvc, accounts, "INVENTORY_MANAGER");
        owner = StaffLogin.signedIn(mvc, accounts, "BUSINESS_OWNER");
        orders = StaffLogin.signedIn(mvc, accounts, "ORDER_MANAGER");
        catalog = new CatalogFixture(admin.browser());
        province = "Province " + UUID.randomUUID().toString().substring(0, 8);
        admin.browser().post("/api/v1/admin/service-areas", """
                {"code":"AREA_%s","name":{"km":"តំបន់","en":"Area"},"definition":{"provinces":["%s"]},"active":true}"""
            .formatted(UUID.randomUUID().toString().substring(0, 8).toUpperCase(), province))
            .andExpect(status().isCreated());
    }

    // ---- fixtures ----------------------------------------------------------------------------------------------

    static String key() {
        return "inv-exc-" + UUID.randomUUID();
    }

    ResultActions withKey(Browser by, String path, String json) throws Exception {
        return by.perform(MockMvcRequestBuilders.post(path).header("Idempotency-Key", key())
            .contentType("application/json").content(json));
    }

    String product(int units) throws Exception {
        String sku = catalog.published().skuId();
        String body = withKey(stock.browser(), "/api/v1/admin/goods-receipts", """
                {"sourceDescription":"Supplier","lines":[{"skuId":"%s","statedQuantity":%d,"countedQuantity":%d,
                 "damagedQuantity":0}]}""".formatted(sku, units, units))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        stock.browser().postWithIfMatch("/api/v1/admin/goods-receipts/" + CatalogFixture.id(body) + "/confirmation",
            "\"v0\"", null).andExpect(status().isOk());
        return sku;
    }

    /** A guest delivery order for {@code quantity} units; returns its reference, or null when refused. */
    String order(String sku, int quantity) throws Exception {
        Browser guest = Browser.storefront(mvc);
        int added = guest.post("/api/v1/store/cart/items",
                "{\"skuId\":\"%s\",\"quantity\":%d}".formatted(sku, quantity)).andReturn().getResponse().getStatus();
        if (added != 200) {
            return null; // refused at the cart: not enough available stock
        }
        String cart = JsonPath.read(guest.get("/api/v1/store/cart").andReturn().getResponse().getContentAsString(),
                "$.id");
        String total = new java.math.BigDecimal("12.50").multiply(java.math.BigDecimal.valueOf(quantity)).toPlainString();
        var response = guest.perform(MockMvcRequestBuilders.post("/api/v1/store/orders").header("Idempotency-Key", key())
            .contentType("application/json").content("""
                {"cartId":"%s","expectedTotal":{"amount":"%s","currency":"USD"},
                 "contact":{"name":"Sok Dara","phone":"012 345 678"},
                 "fulfillment":{"method":"DELIVERY","address":{"recipientName":"Sok Dara","recipientPhone":"012345678",
                   "addressLine":"House 12, Street 271","district":"Tuol Kouk","province":"%s"}},
                 "paymentMethod":"CASH_ON_DELIVERY","locale":"en"}""".formatted(cart, total, province)))
            .andReturn().getResponse();
        return response.getStatus() == 201 ? JsonPath.read(response.getContentAsString(), "$.reference") : null;
    }

    UUID orderId(String reference) {
        return jdbc.sql("select id from customer_order where order_reference = :r")
            .param("r", reference.replace("-", "")).query(UUID.class).single();
    }

    String requestAdjustment(String sku, int delta) throws Exception {
        return CatalogFixture.id(withKey(stock.browser(), "/api/v1/admin/stock-adjustments", """
                {"skuId":"%s","bucket":"SELLABLE","quantityDelta":%d,"reason":"Count shortfall"}"""
            .formatted(sku, delta)).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
    }

    String approved(String sku, int delta) throws Exception {
        String adjustment = requestAdjustment(sku, delta);
        String approval = approvalOf(adjustment);
        String etag = owner.browser().get("/api/v1/admin/approvals/" + approval).andReturn().getResponse()
            .getHeader("ETag");
        owner.browser().postWithIfMatch("/api/v1/admin/approvals/" + approval + "/decision", etag,
            "{\"decision\":\"APPROVE\",\"reason\":\"Checked against the count sheet\"}").andExpect(status().isOk());
        return adjustment;
    }

    String approvalOf(String adjustment) {
        return jdbc.sql("select approval_request_id from stock_adjustment where id = :id")
            .param("id", UUID.fromString(adjustment)).query(UUID.class).single().toString();
    }

    ResultActions execute(String adjustment) throws Exception {
        String approval = approvalOf(adjustment);
        String version = "\"v" + jdbc.sql("select version from approval_request where id = :id")
            .param("id", UUID.fromString(approval)).query(Long.class).single() + "\"";
        return stock.browser().postWithIfMatch("/api/v1/admin/approvals/" + approval + "/execution", version, null);
    }

    int balance(String sku, String column) {
        return jdbc.sql("select " + column + " from inventory_balance where sku_id = :s")
            .param("s", UUID.fromString(sku)).query(Integer.class).single();
    }

    List<UUID> exceptionOrders(String adjustment) {
        return jdbc.sql("""
                select order_id from order_exception where stock_adjustment_id = :a and source = 'INVENTORY'
                order by order_id""").param("a", UUID.fromString(adjustment)).query(UUID.class).list();
    }

    long adjustmentMovements(String adjustment) {
        return jdbc.sql("select count(*) from inventory_movement where reference_id = :a")
            .param("a", UUID.fromString(adjustment)).query(Long.class).single();
    }

    void ledgerConsistent() throws Exception {
        stock.browser().get("/api/v1/admin/inventory/ledger-check").andExpect(status().isOk())
            .andExpect(jsonPath("$.consistent").value(true));
    }

    // ---- tests -------------------------------------------------------------------------------------------------

    @Test
    void aReductionWithoutReservationsAppliesAndRaisesNothing() throws Exception {
        String sku = product(5);
        String adjustment = approved(sku, -3);
        execute(adjustment).andExpect(status().isOk()).andExpect(jsonPath("$.state").value("EXECUTED"));
        assertThat(balance(sku, "sellable")).isEqualTo(2);
        assertThat(exceptionOrders(adjustment)).isEmpty();
        ledgerConsistent();
    }

    @Test
    void aReductionThatFitsBesideReservationsAppliesAndRaisesNothing() throws Exception {
        String sku = product(6);
        order(sku, 2);
        String adjustment = approved(sku, -4);
        execute(adjustment).andExpect(status().isOk());
        assertThat(balance(sku, "sellable")).isEqualTo(2);
        assertThat(balance(sku, "reserved")).isEqualTo(2);
        assertThat(exceptionOrders(adjustment)).isEmpty();
    }

    @Test
    void aBlockingReductionIsNotAppliedAndTheOneAffectedOrderBecomesAnException() throws Exception {
        String sku = product(5);
        String reference = order(sku, 4);
        UUID order = orderId(reference);
        String adjustment = approved(sku, -3);

        execute(adjustment).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("BLOCKED_BY_RESERVATIONS"))
            .andExpect(jsonPath("$.affectedOrders").value(1));

        // Nothing applied, nothing cancelled, nothing released; the approval stays approved.
        assertThat(balance(sku, "sellable")).isEqualTo(5);
        assertThat(balance(sku, "reserved")).isEqualTo(4);
        assertThat(adjustmentMovements(adjustment)).isZero();
        assertThat(jdbc.sql("select state from stock_adjustment where id = :id").param("id", UUID.fromString(adjustment))
            .query(String.class).single()).isEqualTo("APPROVED");
        assertThat(jdbc.sql("select state from approval_request where id = :id")
            .param("id", UUID.fromString(approvalOf(adjustment))).query(String.class).single()).isEqualTo("APPROVED");
        assertThat(jdbc.sql("select state from inventory_reservation where order_id = :o").param("o", order)
            .query(String.class).list()).containsOnly("ACTIVE");
        assertThat(jdbc.sql("select state from customer_order where id = :o").param("o", order).query(String.class)
            .single()).isEqualTo("PLACED");

        assertThat(exceptionOrders(adjustment)).containsExactly(order);
        orders.browser().get("/api/v1/admin/order-exceptions?state=OPEN&orderReference=" + reference)
            .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].source").value("INVENTORY"))
            .andExpect(jsonPath("$.items[0].stockAdjustmentId").value(adjustment))
            .andExpect(jsonPath("$.items[0].description").value(org.hamcrest.Matchers.containsString("sellable 5")));
        assertThat(accounts.auditActions(UUID.fromString(adjustment))).contains("STOCK_ADJUSTMENT_BLOCKED");
        UUID exception = jdbc.sql("select id from order_exception where stock_adjustment_id = :a")
            .param("a", UUID.fromString(adjustment)).query(UUID.class).single();
        assertThat(accounts.auditActions(exception)).containsExactly("ORDER_EXCEPTION_RAISED");
        // Operational alerts (Task 19A) count the open exception for staff.
        owner.browser().get("/api/v1/admin/reports/overview").andExpect(status().isOk());
        ledgerConsistent();
    }

    @Test
    void everyAffectedOrderIsRecordedOnceHoweverOftenExecutionIsRetriedAndTheReductionAppliesAfterResolution()
            throws Exception {
        String sku = product(6);
        List<String> references = List.of(order(sku, 2), order(sku, 2), order(sku, 1));
        String adjustment = approved(sku, -3);

        execute(adjustment).andExpect(status().isConflict()).andExpect(jsonPath("$.affectedOrders").value(3));
        execute(adjustment).andExpect(status().isConflict());
        execute(adjustment).andExpect(status().isConflict());
        List<UUID> expected = new ArrayList<>(references.stream().map(this::orderId).toList());
        expected.sort(null);
        assertThat(exceptionOrders(adjustment)).containsExactlyElementsOf(expected);
        assertThat(balance(sku, "sellable")).isEqualTo(6);
        assertThat(adjustmentMovements(adjustment)).isZero();

        // Staff decide: cancel one order of two units (its reservation is released by the cancellation).
        withKey(orders.browser(), "/api/v1/admin/orders/" + references.get(0) + "/cancellation",
            "{\"source\":\"STAFF_DECISION\",\"reason\":\"Stock shortfall agreed with the customer\"}")
            .andExpect(status().isCreated());
        assertThat(balance(sku, "reserved")).isEqualTo(3);
        execute(adjustment).andExpect(status().isOk()).andExpect(jsonPath("$.state").value("EXECUTED"));
        assertThat(balance(sku, "sellable")).isEqualTo(3);
        assertThat(balance(sku, "reserved")).isEqualTo(3);
        assertThat(adjustmentMovements(adjustment)).isEqualTo(1);
        assertThat(exceptionOrders(adjustment)).hasSize(3);
        ledgerConsistent();
    }

    @Test
    void onlyAuthorizedStaffAdjustAndSeeExceptions() throws Exception {
        String sku = product(3);
        withKey(orders.browser(), "/api/v1/admin/stock-adjustments", """
                {"skuId":"%s","bucket":"SELLABLE","quantityDelta":-1,"reason":"x"}""".formatted(sku))
            .andExpect(status().isForbidden());
        String adjustment = requestAdjustment(sku, -1);
        // The requester cannot approve, and nobody executes before approval.
        execute(adjustment).andExpect(status().isConflict());
        stock.browser().get("/api/v1/admin/order-exceptions").andExpect(status().isForbidden());
        assertThat(balance(sku, "sellable")).isEqualTo(3);
    }

    /** A reduction racing a checkout: either the order is refused or the reduction is blocked; never oversold. */
    @Test
    void aConcurrentCheckoutAndReductionNeverBreakTheInvariant() throws Exception {
        for (int round = 0; round < 4; round++) {
            String sku = product(5);
            order(sku, 2);
            String adjustment = approved(sku, -3);
            List<Object> results = concurrently(
                    () -> execute(adjustment).andReturn().getResponse().getStatus(),
                    () -> order(sku, 1));
            int executed = (Integer) results.get(0);
            String placed = (String) results.get(1);
            assertThat(balance(sku, "reserved")).isLessThanOrEqualTo(balance(sku, "sellable"));
            if (executed == 200) {
                assertThat(placed).as("no unit left for the second order").isNull();
                assertThat(balance(sku, "sellable")).isEqualTo(2);
                assertThat(exceptionOrders(adjustment)).isEmpty();
            } else {
                assertThat(executed).isEqualTo(409);
                assertThat(placed).isNotNull();
                assertThat(balance(sku, "sellable")).isEqualTo(5);
                assertThat(exceptionOrders(adjustment)).hasSize(2);
            }
            ledgerConsistent();
        }
    }

    /** A reduction racing a handover (the inventory consumption used by dispatch and collection). */
    @Test
    void aConcurrentHandoverAndReductionApplyOnceEach() throws Exception {
        String sku = product(5);
        UUID order = orderId(order(sku, 3));
        UUID line = jdbc.sql("select order_line_id from inventory_reservation where order_id = :o").param("o", order)
            .query(UUID.class).single();
        String adjustment = approved(sku, -3);
        List<Object> results = concurrently(
                () -> execute(adjustment).andReturn().getResponse().getStatus(),
                () -> {
                    transactions.executeWithoutResult(s -> reservations.consume(line, "DISPATCHED",
                            InventoryReservations.Actor.system()));
                    return "consumed";
                });
        int executed = (Integer) results.get(0);
        // Either order of the two refuses the reduction and applies the handover once: if the reduction runs first
        // it is blocked by the reservation (409 BLOCKED_BY_RESERVATIONS, exception recorded while the reservation is
        // still active); if the handover runs first, sellable is 2 and removing 3 is refused (409 INSUFFICIENT_STOCK).
        assertThat(executed).isEqualTo(409);
        assertThat(balance(sku, "sellable")).isEqualTo(2);
        assertThat(balance(sku, "reserved")).isZero();
        assertThat(adjustmentMovements(adjustment)).isZero();
        assertThat(exceptionOrders(adjustment)).hasSizeLessThanOrEqualTo(1);
        ledgerConsistent();
    }

    @SafeVarargs
    private static List<Object> concurrently(Callable<Object>... tasks) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(tasks.length);
        try {
            CountDownLatch start = new CountDownLatch(1);
            List<Future<Object>> futures = new ArrayList<>();
            for (Callable<Object> task : tasks) {
                futures.add(pool.submit(() -> {
                    start.await();
                    return task.call();
                }));
            }
            start.countDown();
            List<Object> results = new ArrayList<>();
            for (Future<Object> f : futures) {
                results.add(f.get());
            }
            return results;
        } finally {
            pool.shutdownNow();
        }
    }
}
