package app.commerce.inventory.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import app.commerce.Browser;
import app.commerce.CatalogFixture;
import app.commerce.PostgresIntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/**
 * Inventory (Task 15A): receiving, allocation transfers (UBD-61), adjustments through the approval engine (UBD-45),
 * counts, sales holds (BA-A05), the movement ledger, and customer availability.
 */
class InventoryIT extends PostgresIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    StaffLogin.Signed admin;
    StaffLogin.Signed manager;
    StaffLogin.Signed owner;
    CatalogFixture catalog;
    CatalogFixture.Published product;

    @BeforeEach
    void setUp() throws Exception {
        jdbc.sql("""
                insert into inventory_location (code, name)
                select 'MAIN-STORE', 'Main store' where not exists (select 1 from inventory_location where is_active)""")
            .update();
        admin = StaffLogin.signedIn(mvc, accounts, "ADMINISTRATOR");
        manager = StaffLogin.signedIn(mvc, accounts, "INVENTORY_MANAGER");
        owner = StaffLogin.signedIn(mvc, accounts, "BUSINESS_OWNER");
        catalog = new CatalogFixture(admin.browser());
        product = catalog.published();
    }

    static String key() {
        return "test-" + UUID.randomUUID();
    }

    ResultActions withKey(Browser by, String path, String key, String json) throws Exception {
        return by.perform(MockMvcRequestBuilders.post(path).header("Idempotency-Key", key)
            .contentType("application/json").content(json));
    }

    String receive(String skuId, int counted, int damaged) throws Exception {
        String body = withKey(manager.browser(), "/api/v1/admin/goods-receipts", key(), """
                {"sourceDescription":"Supplier delivery","lines":[{"skuId":"%s","statedQuantity":%d,
                 "countedQuantity":%d,"damagedQuantity":%d}]}""".formatted(skuId, counted, counted, damaged))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String id = CatalogFixture.id(body);
        manager.browser().postWithIfMatch("/api/v1/admin/goods-receipts/" + id + "/confirmation", "\"v0\"", null)
            .andExpect(status().isOk()).andExpect(jsonPath("$.state").value("CONFIRMED"));
        return id;
    }

    int quantity(String skuId, String column) {
        return jdbc.sql("select " + column + " from inventory_balance where sku_id = :id")
            .param("id", UUID.fromString(skuId)).query(Integer.class).optional().orElse(0);
    }

    // ---- location ----------------------------------------------------------------------------------------------

    @Test
    void thereIsExactlyOneActiveLocation() throws Exception {
        admin.browser().post("/api/v1/admin/inventory-locations", "{\"code\":\"SECOND\",\"name\":\"Second\"}")
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("LOCATION_ALREADY_CONFIGURED"));
        admin.browser().post("/api/v1/admin/inventory-locations", "{\"code\":\"bad code\",\"name\":\"x\"}")
            .andExpect(status().isBadRequest());
        manager.browser().post("/api/v1/admin/inventory-locations", "{\"code\":\"X\",\"name\":\"x\"}")
            .andExpect(status().isForbidden());
        String locations = manager.browser().get("/api/v1/admin/inventory-locations").andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        List<Object> active = JsonPath.read(locations, "$[?(@.active == true)]");
        assertThat(active).hasSize(1);
    }

    // ---- receiving ---------------------------------------------------------------------------------------------

    @Test
    void confirmingAReceiptAddsStockExactlyOnce() throws Exception {
        String key = key();
        String json = """
                {"sourceDescription":"PO 77","lines":[{"skuId":"%s","statedQuantity":12,"countedQuantity":10,
                 "damagedQuantity":2}]}""".formatted(product.skuId());
        String id = CatalogFixture.id(withKey(manager.browser(), "/api/v1/admin/goods-receipts", key, json)
            .andExpect(status().isCreated()).andExpect(jsonPath("$.state").value("DRAFT"))
            .andExpect(jsonPath("$.receiptNumber").value(org.hamcrest.Matchers.matchesPattern("GR-\\d{4}-\\d{6}")))
            .andExpect(jsonPath("$.lines[0].difference").value(-2))
            .andReturn().getResponse().getContentAsString());
        // The same key and body returns the same receipt; a different body with the key is refused.
        withKey(manager.browser(), "/api/v1/admin/goods-receipts", key, json).andExpect(jsonPath("$.id").value(id));
        withKey(manager.browser(), "/api/v1/admin/goods-receipts", key, json.replace("PO 77", "PO 78"))
            .andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.code").value("IDEMPOTENCY_KEY_REUSED"));
        manager.browser().post("/api/v1/admin/goods-receipts", json).andExpect(status().isPreconditionRequired());
        assertThat(quantity(product.skuId(), "sellable")).isZero();

        manager.browser().postWithIfMatch("/api/v1/admin/goods-receipts/" + id + "/confirmation", "\"v0\"", null)
            .andExpect(status().isOk()).andExpect(jsonPath("$.confirmedBy").value(manager.staff().id().toString()));
        assertThat(quantity(product.skuId(), "sellable")).isEqualTo(8);
        assertThat(quantity(product.skuId(), "damaged")).isEqualTo(2);
        manager.browser().postWithIfMatch("/api/v1/admin/goods-receipts/" + id + "/confirmation", "\"v1\"", null)
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("INVALID_STATE"));
        manager.browser().put("/api/v1/admin/goods-receipts/" + id, "\"v1\"", json).andExpect(status().isConflict());
        assertThat(quantity(product.skuId(), "sellable")).isEqualTo(8);

        manager.browser().get("/api/v1/admin/inventory/" + product.skuId() + "/movements").andExpect(status().isOk())
            .andExpect(jsonPath("$.items.length()").value(1))
            .andExpect(jsonPath("$.items[0].movementType").value("RECEIPT"))
            .andExpect(jsonPath("$.items[0].sellableDelta").value(8))
            .andExpect(jsonPath("$.items[0].damagedDelta").value(2));
        manager.browser().get("/api/v1/admin/inventory/" + product.skuId()).andExpect(status().isOk())
            .andExpect(jsonPath("$.stock.available").value(8));
        assertThat(accounts.auditActions(UUID.fromString(id))).containsExactly("GOODS_RECEIPT_CREATED",
            "GOODS_RECEIPT_CONFIRMED");
    }

    @Test
    void stockMakesTheProductAvailableWithoutRevealingQuantities() throws Exception {
        Browser visitor = Browser.storefront(mvc);
        visitor.get("/api/v1/public/availability?skuIds=" + product.skuId()).andExpect(status().isOk())
            .andExpect(jsonPath("$[0].availability").value("OUT_OF_STOCK"));
        receive(product.skuId(), 3, 0);
        String body = visitor.get("/api/v1/public/availability?skuIds=" + product.skuId() + "," + UUID.randomUUID())
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].availability").value("IN_STOCK")).andReturn().getResponse().getContentAsString();
        assertThat(body).doesNotContain("sellable").doesNotContain("quantity").doesNotContain("reserved");
        visitor.get("/api/v1/public/products/" + product.slug())
            .andExpect(jsonPath("$.availability").value("IN_STOCK"));
        StringBuilder many = new StringBuilder();
        for (int i = 0; i < 51; i++) {
            many.append(i == 0 ? "" : ",").append(UUID.randomUUID());
        }
        visitor.get("/api/v1/public/availability?skuIds=" + many).andExpect(status().isBadRequest());
    }

    @Test
    void archivedProductsCannotReceiveStock() throws Exception {
        admin.browser().postWithIfMatch("/api/v1/admin/products/" + product.productId() + "/archival",
            catalog.etag(product.productId()), null).andExpect(status().isOk());
        withKey(manager.browser(), "/api/v1/admin/goods-receipts", key(), """
                {"sourceDescription":"Late delivery","lines":[{"skuId":"%s","countedQuantity":1}]}"""
            .formatted(product.skuId())).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("SKU_ARCHIVED"));
    }

    // ---- transfers (UBD-61: no approval) -----------------------------------------------------------------------

    @Test
    void transfersMoveOnlyAvailableStock() throws Exception {
        withKey(manager.browser(), "/api/v1/admin/allocation-transfers", key(), """
                {"skuId":"%s","direction":"TO_ONLINE","quantity":5,"reason":"Weekly allocation"}"""
            .formatted(product.skuId())).andExpect(status().isCreated())
            .andExpect(jsonPath("$.state").value("COMPLETED")).andExpect(jsonPath("$.sellableAfter").value(5));
        withKey(manager.browser(), "/api/v1/admin/allocation-transfers", key(), """
                {"skuId":"%s","direction":"FROM_ONLINE","quantity":6,"reason":"Back to the shop floor"}"""
            .formatted(product.skuId())).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("INSUFFICIENT_STOCK"));
        withKey(manager.browser(), "/api/v1/admin/allocation-transfers", key(), """
                {"skuId":"%s","direction":"FROM_ONLINE","quantity":2}""".formatted(product.skuId()))
            .andExpect(status().isBadRequest());
        assertThat(quantity(product.skuId(), "sellable")).isEqualTo(5);
        Browser support = StaffLogin.signedIn(mvc, accounts, "ORDER_MANAGER").browser();
        withKey(support, "/api/v1/admin/allocation-transfers", key(), """
                {"skuId":"%s","direction":"TO_ONLINE","quantity":1,"reason":"x"}""".formatted(product.skuId()))
            .andExpect(status().isForbidden());
        manager.browser().get("/api/v1/admin/allocation-transfers?skuId=" + product.skuId())
            .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    void concurrentTransfersCannotOversell() throws Exception {
        receive(product.skuId(), 10, 0);
        List<Browser> browsers = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            browsers.add(StaffLogin.signedIn(mvc, accounts, "INVENTORY_MANAGER").browser());
        }
        ExecutorService pool = Executors.newFixedThreadPool(5);
        try {
            List<Future<Integer>> results = new ArrayList<>();
            for (Browser b : browsers) {
                Callable<Integer> task = () -> withKey(b, "/api/v1/admin/allocation-transfers", key(), """
                        {"skuId":"%s","direction":"FROM_ONLINE","quantity":3,"reason":"Race"}"""
                    .formatted(product.skuId())).andReturn().getResponse().getStatus();
                results.add(pool.submit(task));
            }
            int created = 0;
            int refused = 0;
            for (Future<Integer> r : results) {
                int s = r.get();
                if (s == 201) {
                    created++;
                } else if (s == 409) {
                    refused++;
                }
            }
            assertThat(created).isEqualTo(3);
            assertThat(refused).isEqualTo(2);
        } finally {
            pool.shutdownNow();
        }
        assertThat(quantity(product.skuId(), "sellable")).isEqualTo(1);
        manager.browser().get("/api/v1/admin/inventory/ledger-check").andExpect(status().isOk())
            .andExpect(jsonPath("$.consistent").value(true));
    }

    // ---- adjustments (UBD-45: independent approval) ------------------------------------------------------------

    String requestAdjustment(Browser by, String skuId, int delta) throws Exception {
        return CatalogFixture.id(withKey(by, "/api/v1/admin/stock-adjustments", key(), """
                {"skuId":"%s","bucket":"SELLABLE","quantityDelta":%d,"reason":"Count shortfall"}"""
            .formatted(skuId, delta)).andExpect(status().isCreated())
            .andExpect(jsonPath("$.state").value("PENDING_APPROVAL")).andReturn().getResponse().getContentAsString());
    }

    String approvalOf(String adjustmentId) {
        return jdbc.sql("select approval_request_id from stock_adjustment where id = :id")
            .param("id", UUID.fromString(adjustmentId)).query(UUID.class).single().toString();
    }

    ResultActions decide(Browser by, String approval, String decision) throws Exception {
        String etag = by.get("/api/v1/admin/approvals/" + approval).andReturn().getResponse().getHeader("ETag");
        return by.postWithIfMatch("/api/v1/admin/approvals/" + approval + "/decision", etag == null ? "\"v0\"" : etag,
            "{\"decision\":\"" + decision + "\",\"reason\":\"Checked against the count sheet\"}");
    }

    ResultActions execute(Browser by, String approval) throws Exception {
        String version = "\"v" + jdbc.sql("select version from approval_request where id = :id")
            .param("id", UUID.fromString(approval)).query(Long.class).single() + "\"";
        return by.postWithIfMatch("/api/v1/admin/approvals/" + approval + "/execution", version, null);
    }

    @Test
    void anAdjustmentChangesStockOnlyAfterIndependentApproval() throws Exception {
        receive(product.skuId(), 10, 0);
        String adjustment = requestAdjustment(manager.browser(), product.skuId(), -4);
        String approval = approvalOf(adjustment);
        assertThat(quantity(product.skuId(), "sellable")).isEqualTo(10);

        execute(manager.browser(), approval).andExpect(status().isConflict());
        decide(owner.browser(), approval, "APPROVE").andExpect(status().isOk());
        manager.browser().get("/api/v1/admin/stock-adjustments/" + adjustment)
            .andExpect(jsonPath("$.state").value("APPROVED"));
        execute(owner.browser(), approval).andExpect(status().isForbidden());
        assertThat(quantity(product.skuId(), "sellable")).isEqualTo(10);

        execute(manager.browser(), approval).andExpect(status().isOk()).andExpect(jsonPath("$.state").value("EXECUTED"))
            .andExpect(jsonPath("$.result.sellable").value(6));
        assertThat(quantity(product.skuId(), "sellable")).isEqualTo(6);
        manager.browser().get("/api/v1/admin/stock-adjustments/" + adjustment)
            .andExpect(jsonPath("$.state").value("EXECUTED"))
            .andExpect(jsonPath("$.executedBy").value(manager.staff().id().toString()));
        execute(manager.browser(), approval).andExpect(status().isConflict());
        assertThat(quantity(product.skuId(), "sellable")).isEqualTo(6);
        assertThat(accounts.auditActions(UUID.fromString(adjustment))).contains("STOCK_ADJUSTMENT_REQUESTED",
            "STOCK_ADJUSTED");
    }

    @Test
    void nobodyApprovesTheirOwnAdjustmentAndRejectionChangesNothing() throws Exception {
        receive(product.skuId(), 5, 0);
        UUID both = accounts.role("ADJUSTMENT_REQUEST", "ADJUSTMENT_APPROVE", "INVENTORY_VIEW");
        TestAccounts.Staff person = accounts.staff();
        accounts.assignRole(person.id(), both);
        Browser self = StaffLogin.full(mvc, accounts, person, accounts.enrollSecondFactor(person.id()));
        String adjustment = requestAdjustment(self, product.skuId(), 3);
        String approval = approvalOf(adjustment);
        decide(self, approval, "APPROVE").andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("SELF_APPROVAL_NOT_ALLOWED"));
        decide(owner.browser(), approval, "REJECT").andExpect(status().isOk());
        self.get("/api/v1/admin/stock-adjustments/" + adjustment).andExpect(jsonPath("$.state").value("REJECTED"));
        execute(manager.browser(), approval).andExpect(status().isConflict());
        assertThat(quantity(product.skuId(), "sellable")).isEqualTo(5);
    }

    @Test
    void reservedStockCannotBeAdjustedAwayAndTheRequestStaysApproved() throws Exception {
        receive(product.skuId(), 5, 0);
        reserve(product.skuId(), 4);
        String adjustment = requestAdjustment(manager.browser(), product.skuId(), -3);
        String approval = approvalOf(adjustment);
        decide(owner.browser(), approval, "APPROVE").andExpect(status().isOk());
        execute(manager.browser(), approval).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("BLOCKED_BY_RESERVATIONS"));
        manager.browser().get("/api/v1/admin/stock-adjustments/" + adjustment)
            .andExpect(jsonPath("$.state").value("APPROVED"));
        assertThat(quantity(product.skuId(), "sellable")).isEqualTo(5);
        // FR-CAT-009: a product whose SKUs hold reservations cannot be archived.
        admin.browser().postWithIfMatch("/api/v1/admin/products/" + product.productId() + "/archival",
            catalog.etag(product.productId()), null).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("ARCHIVAL_BLOCKED"))
            .andExpect(jsonPath("$.blockers[0]").value("ACTIVE_RESERVATIONS"));
        manager.browser().get("/api/v1/admin/inventory/ledger-check").andExpect(jsonPath("$.consistent").value(true));
    }

    /** Reservations arrive with ordering (Milestone 4); this records one the way the ledger requires. */
    private void reserve(String skuId, int quantity) {
        UUID sku = UUID.fromString(skuId);
        UUID location = jdbc.sql("select id from inventory_location where is_active").query(UUID.class).single();
        jdbc.sql("update inventory_balance set reserved = reserved + :q where sku_id = :s and location_id = :l")
            .param("q", quantity).param("s", sku).param("l", location).update();
        jdbc.sql("""
                insert into inventory_movement (sku_id, location_id, movement_type, reserved_delta, reference_type,
                    reference_id)
                values (:s, :l, 'RESERVE', :q, 'TEST_RESERVATION', :r)""")
            .param("s", sku).param("l", location).param("q", quantity).param("r", UUID.randomUUID()).update();
    }

    // ---- counts and holds --------------------------------------------------------------------------------------

    @Test
    void countsRecordDiscrepanciesWithoutChangingStock() throws Exception {
        receive(product.skuId(), 7, 0);
        String body = withKey(manager.browser(), "/api/v1/admin/stock-counts", key(), """
                {"skuId":"%s","countedQuantity":6,"note":"Shelf B"}""".formatted(product.skuId()))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.discrepancyState").value("OPEN"))
            .andExpect(jsonPath("$.recordedSellable").value(7)).andExpect(jsonPath("$.difference").value(-1))
            .andReturn().getResponse().getContentAsString();
        String id = CatalogFixture.id(body);
        assertThat(quantity(product.skuId(), "sellable")).isEqualTo(7);
        manager.browser().postWithIfMatch("/api/v1/admin/stock-counts/" + id + "/resolution", "\"v0\"", "{}")
            .andExpect(status().isBadRequest());
        manager.browser().postWithIfMatch("/api/v1/admin/stock-counts/" + id + "/resolution", "\"v0\"",
            "{\"reason\":\"Found in returns bin\"}").andExpect(status().isOk())
            .andExpect(jsonPath("$.discrepancyState").value("RESOLVED"));
        manager.browser().get("/api/v1/admin/stock-counts?discrepancyState=OPEN&skuId=" + product.skuId())
            .andExpect(jsonPath("$.page.totalElements").value(0));
    }

    @Test
    void aSalesHoldStopsSellingUntilLifted() throws Exception {
        receive(product.skuId(), 4, 0);
        Browser visitor = Browser.storefront(mvc);
        String hold = CatalogFixture.id(manager.browser().post("/api/v1/admin/sales-holds", """
                {"skuId":"%s","reason":"Possible mislabelled stock"}""".formatted(product.skuId()))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
        visitor.get("/api/v1/public/availability?skuIds=" + product.skuId())
            .andExpect(jsonPath("$[0].availability").value("OUT_OF_STOCK"));
        manager.browser().post("/api/v1/admin/sales-holds", """
                {"skuId":"%s","reason":"Again"}""".formatted(product.skuId())).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("ALREADY_ON_HOLD"));
        Browser orders = StaffLogin.signedIn(mvc, accounts, "ORDER_MANAGER").browser();
        orders.post("/api/v1/admin/sales-holds/" + hold + "/lift", "{\"reason\":\"x\"}").andExpect(status().isForbidden());
        manager.browser().post("/api/v1/admin/sales-holds/" + hold + "/lift", "{\"reason\":\"Labels checked\"}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.liftedAt").isNotEmpty());
        visitor.get("/api/v1/public/availability?skuIds=" + product.skuId())
            .andExpect(jsonPath("$[0].availability").value("IN_STOCK"));
        manager.browser().post("/api/v1/admin/sales-holds/" + hold + "/lift", "{\"reason\":\"Again\"}")
            .andExpect(status().isConflict());
        assertThat(accounts.auditActions(UUID.fromString(hold))).containsExactly("SALES_HOLD_PLACED",
            "SALES_HOLD_LIFTED");
    }

    // ---- ledger and access -------------------------------------------------------------------------------------

    @Test
    void theMovementLedgerIsAppendOnly() throws Exception {
        receive(product.skuId(), 2, 0);
        assertThatThrownBy(() -> jdbc.sql("update inventory_movement set sellable_delta = 100 where sku_id = :s")
            .param("s", UUID.fromString(product.skuId())).update()).isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.sql("delete from inventory_movement where sku_id = :s")
            .param("s", UUID.fromString(product.skuId())).update()).isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.sql("update inventory_balance set reserved = sellable + 1 where sku_id = :s")
            .param("s", UUID.fromString(product.skuId())).update()).isInstanceOf(DataAccessException.class);
    }

    @Test
    void inventoryNeedsInventoryPermissions() throws Exception {
        Browser support = StaffLogin.signedIn(mvc, accounts, "CUSTOMER_SUPPORT").browser();
        for (String path : List.of("/api/v1/admin/inventory", "/api/v1/admin/goods-receipts",
                "/api/v1/admin/stock-adjustments", "/api/v1/admin/inventory/ledger-check")) {
            support.get(path).andExpect(status().isForbidden());
            Browser.dashboard(mvc).get(path).andExpect(status().isUnauthorized());
        }
        withKey(support, "/api/v1/admin/stock-adjustments", key(), """
                {"skuId":"%s","quantityDelta":1,"reason":"x"}""".formatted(product.skuId()))
            .andExpect(status().isForbidden());
        Browser orders = StaffLogin.signedIn(mvc, accounts, "ORDER_MANAGER").browser();
        orders.get("/api/v1/admin/inventory?lowStock=true&size=5").andExpect(status().isOk());
        orders.post("/api/v1/admin/goods-receipts", "{}").andExpect(status().isForbidden());
    }

    @Test
    void movementHistoryPagesWithACursor() throws Exception {
        for (int i = 0; i < 3; i++) {
            receive(product.skuId(), 1, 0);
        }
        String first = manager.browser().get("/api/v1/admin/inventory/" + product.skuId() + "/movements?size=2")
            .andExpect(jsonPath("$.items.length()").value(2)).andReturn().getResponse().getContentAsString();
        String cursor = JsonPath.read(first, "$.nextCursor");
        manager.browser().get("/api/v1/admin/inventory/" + product.skuId() + "/movements?size=2&cursor=" + cursor)
            .andExpect(jsonPath("$.items.length()").value(1)).andExpect(jsonPath("$.nextCursor").doesNotExist());
        manager.browser().get("/api/v1/admin/inventory/" + product.skuId() + "/movements?cursor=not-a-cursor")
            .andExpect(status().isBadRequest());
    }
}
