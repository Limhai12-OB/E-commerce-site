package app.commerce.fulfillment.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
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
import app.commerce.TestClock;
import app.commerce.audit.ActorType;
import app.commerce.inventory.InventoryReservations;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Task 17A: fulfillment, delivery, pickup, offline payment recording, and order completion through the real HTTP API
 * against PostgreSQL. Owner decisions of 2026-12-08: minimal offline payment record (UBD-19), pickup for signed-in
 * customers only (UBD-25), the first reminder makes an order uncollected (BA-A04), anyone with the code may collect
 * and staff record the collector's name (BA-A06).
 */
class FulfillmentIT extends PostgresIntegrationTest {

    static final String CART = "/api/v1/store/cart";
    static final String ORDERS = "/api/v1/store/orders";
    static final String ADMIN_ORDERS = "/api/v1/admin/orders";
    static final String FULFILLMENTS = "/api/v1/admin/fulfillments";
    static final String PICKUPS = "/api/v1/admin/pickups";
    static final String PARTIES = "/api/v1/admin/delivery-parties";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    @Autowired
    TestClock clock;

    @Autowired
    TransactionTemplate transactions;

    @Autowired
    InventoryReservations reservations;

    @Autowired
    FulfillmentService fulfillmentService;

    StaffLogin.Signed admin;
    StaffLogin.Signed stock;
    StaffLogin.Signed manager;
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
        manager = StaffLogin.signedIn(mvc, accounts, "ORDER_MANAGER");
        catalog = new CatalogFixture(admin.browser());
        province = "Province " + UUID.randomUUID().toString().substring(0, 8);
        admin.browser().post("/api/v1/admin/service-areas", """
                {"code":"AREA_%s","name":{"km":"តំបន់","en":"Area"},"definition":{"provinces":["%s"]},"active":true}"""
            .formatted(UUID.randomUUID().toString().substring(0, 8).toUpperCase(), province))
            .andExpect(status().isCreated());
        if (jdbc.sql("select count(*) from pickup_location where is_active").query(Long.class).single() == 0) {
            admin.browser().post("/api/v1/admin/pickup-locations", """
                    {"name":{"km":"ហាង","en":"Shop"},"address":{"km":"ភ្នំពេញ","en":"Phnom Penh"},"active":true}""")
                .andExpect(status().isCreated());
        }
    }

    // ---- fixtures ----------------------------------------------------------------------------------------------

    record Order(String reference, UUID orderId, UUID fulfillmentId, String sku, Browser buyer) {
    }

    static String key() {
        return "key-" + UUID.randomUUID();
    }

    <T> T tx(TransactionCallback<T> callback) {
        return transactions.execute(callback);
    }

    String product(int units) throws Exception {
        String sku = catalog.published().skuId();
        String body = stock.browser().perform(MockMvcRequestBuilders.post("/api/v1/admin/goods-receipts")
            .header("Idempotency-Key", key()).contentType("application/json").content("""
                    {"sourceDescription":"Supplier","lines":[{"skuId":"%s","statedQuantity":%d,"countedQuantity":%d,
                     "damagedQuantity":0}]}""".formatted(sku, units, units)))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        stock.browser().postWithIfMatch("/api/v1/admin/goods-receipts/" + CatalogFixture.id(body) + "/confirmation",
            "\"v0\"", null).andExpect(status().isOk());
        return sku;
    }

    static String cartId(Browser b) throws Exception {
        return JsonPath.read(b.get(CART).andReturn().getResponse().getContentAsString(), "$.id");
    }

    static ResultActions place(Browser b, String body) throws Exception {
        return b.perform(MockMvcRequestBuilders.post(ORDERS).header("Idempotency-Key", key())
            .contentType("application/json").content(body));
    }

    Browser customer() throws Exception {
        TestAccounts.Customer c = accounts.customer();
        Browser b = Browser.storefront(mvc);
        b.post("/api/v1/store/auth/sessions", StaffLogin.credentials(c.email(), TestAccounts.PASSWORD))
            .andExpect(status().is2xxSuccessful());
        return b;
    }

    /** A placed order of {@code quantity} units (12.50 each) of a new SKU with {@code units} in stock. */
    Order placed(String method, int units, int quantity) throws Exception {
        String sku = product(units);
        Browser b = "PICKUP".equals(method) ? customer() : Browser.storefront(mvc);
        b.post(CART + "/items", "{\"skuId\":\"%s\",\"quantity\":%d}".formatted(sku, quantity))
            .andExpect(status().isOk());
        String total = new java.math.BigDecimal("12.50").multiply(java.math.BigDecimal.valueOf(quantity)).toPlainString();
        String fulfillment = "PICKUP".equals(method) ? "{\"method\":\"PICKUP\"}" : """
                {"method":"DELIVERY","address":{"recipientName":"Sok Dara","recipientPhone":"012345678",
                 "addressLine":"House 12, Street 271","district":"Tuol Kouk","province":"%s"}}""".formatted(province);
        String body = """
                {"cartId":"%s","expectedTotal":{"amount":"%s","currency":"USD"},
                 "contact":{"name":"Sok Dara","phone":"012 345 678"},"fulfillment":%s,
                 "paymentMethod":"%s","locale":"en"}""".formatted(cartId(b), total, fulfillment,
                "PICKUP".equals(method) ? "PAY_AT_PICKUP" : "CASH_ON_DELIVERY");
        String reference = JsonPath.read(place(b, body).andExpect(status().isCreated()).andReturn().getResponse()
            .getContentAsString(), "$.reference");
        UUID orderId = jdbc.sql("select id from customer_order where order_reference = :r")
            .param("r", reference.replace("-", "")).query(UUID.class).single();
        return new Order(reference, orderId, null, sku, b);
    }

    Order confirmed(String method, int units, int quantity) throws Exception {
        Order o = placed(method, units, quantity);
        String etag = manager.browser().get(ADMIN_ORDERS + "/" + o.reference()).andReturn().getResponse()
            .getHeader("ETag");
        manager.browser().postWithIfMatch(ADMIN_ORDERS + "/" + o.reference() + "/confirmation", etag, null)
            .andExpect(status().isOk());
        UUID fulfillment = jdbc.sql("select id from fulfillment where order_id = :o").param("o", o.orderId())
            .query(UUID.class).single();
        return new Order(o.reference(), o.orderId(), fulfillment, o.sku(), o.buyer());
    }

    String etag(UUID fulfillmentId) throws Exception {
        return manager.browser().get(FULFILLMENTS + "/" + fulfillmentId).andExpect(status().isOk()).andReturn()
            .getResponse().getHeader("ETag");
    }

    ResultActions act(Browser b, UUID fulfillmentId, String action, String json) throws Exception {
        return b.postWithIfMatch(FULFILLMENTS + "/" + fulfillmentId + "/" + action, etag(fulfillmentId), json);
    }

    ResultActions act(UUID fulfillmentId, String action, String json) throws Exception {
        return act(manager.browser(), fulfillmentId, action, json);
    }

    void prepareAll(Order o) throws Exception {
        for (UUID line : jdbc.sql("select order_line_id from fulfillment_line where fulfillment_id = :f")
            .param("f", o.fulfillmentId()).query(UUID.class).list()) {
            int quantity = jdbc.sql("select quantity from fulfillment_line where order_line_id = :l").param("l", line)
                .query(Integer.class).single();
            manager.browser().put(FULFILLMENTS + "/" + o.fulfillmentId() + "/lines/" + line, etag(o.fulfillmentId()),
                "{\"preparedQuantity\":%d}".formatted(quantity)).andExpect(status().isOk());
        }
    }

    String party() throws Exception {
        return CatalogFixture.id(manager.browser().post(PARTIES, """
                {"name":"Rider %s","kind":"OWN_STAFF","contactPhone":"012 999 888"}"""
            .formatted(UUID.randomUUID().toString().substring(0, 8))).andExpect(status().isCreated()).andReturn()
            .getResponse().getContentAsString());
    }

    /** A delivery order prepared and assigned, ready to dispatch. */
    Order assigned(int units, int quantity) throws Exception {
        Order o = confirmed("DELIVERY", units, quantity);
        prepareAll(o);
        act(o.fulfillmentId(), "preparation", null).andExpect(status().isOk());
        act(o.fulfillmentId(), "assignment", "{\"deliveryPartyId\":\"%s\"}".formatted(party()))
            .andExpect(status().isOk());
        return o;
    }

    Order ready(int units, int quantity) throws Exception {
        Order o = confirmed("PICKUP", units, quantity);
        prepareAll(o);
        act(o.fulfillmentId(), "ready", null).andExpect(status().isOk());
        return o;
    }

    ResultActions pay(Browser b, String reference, String amount, String key) throws Exception {
        var builder = MockMvcRequestBuilders.post(ADMIN_ORDERS + "/" + reference + "/offline-payments")
            .contentType("application/json").content("{\"amount\":{\"amount\":\"%s\",\"currency\":\"USD\"}}"
                .formatted(amount));
        if (key != null) {
            builder.header("Idempotency-Key", key);
        }
        return b.perform(builder);
    }

    String code(Order o) throws Exception {
        return JsonPath.read(o.buyer().get(ORDERS + "/" + o.reference() + "/pickup-code").andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString(), "$.code");
    }

    ResultActions verify(Browser b, String code, UUID fulfillmentId) throws Exception {
        return b.post(PICKUPS + "/code-verifications", fulfillmentId == null ? "{\"code\":\"%s\"}".formatted(code)
                : "{\"code\":\"%s\",\"fulfillmentId\":\"%s\"}".formatted(code, fulfillmentId));
    }

    String token(Browser b, String code, UUID fulfillmentId) throws Exception {
        return JsonPath.read(verify(b, code, fulfillmentId).andExpect(status().isOk()).andReturn().getResponse()
            .getContentAsString(), "$.verificationToken");
    }

    ResultActions collect(Browser b, UUID fulfillmentId, String token, String collector) throws Exception {
        return b.post(PICKUPS + "/" + fulfillmentId + "/collection", collector == null
                ? "{\"verificationToken\":\"%s\"}".formatted(token)
                : "{\"verificationToken\":\"%s\",\"collectorName\":\"%s\"}".formatted(token, collector));
    }

    int balance(String sku, String column) {
        return jdbc.sql("select " + column + " from inventory_balance where sku_id = :s")
            .param("s", UUID.fromString(sku)).query(Integer.class).single();
    }

    long deductions(UUID orderId) {
        return jdbc.sql("""
                select count(*) from inventory_movement m join inventory_reservation r on r.id = m.reference_id
                where r.order_id = :o and m.movement_type = 'DEDUCT'""").param("o", orderId).query(Long.class).single();
    }

    List<String> reservationStates(UUID orderId) {
        return jdbc.sql("select state from inventory_reservation where order_id = :o").param("o", orderId)
            .query(String.class).list();
    }

    String orderState(UUID orderId) {
        return jdbc.sql("select state from customer_order where id = :o").param("o", orderId).query(String.class)
            .single();
    }

    String fulfillmentState(UUID fulfillmentId) {
        return jdbc.sql("select state from fulfillment where id = :f").param("f", fulfillmentId).query(String.class)
            .single();
    }

    void ledgerConsistent() throws Exception {
        stock.browser().get("/api/v1/admin/inventory/ledger-check").andExpect(status().isOk())
            .andExpect(jsonPath("$.consistent").value(true));
    }

    StaffLogin.Signed staffWith(String... permissions) throws Exception {
        TestAccounts.Staff staff = accounts.staff();
        accounts.assignRole(staff.id(), accounts.role(permissions));
        byte[] secret = accounts.enrollSecondFactor(staff.id());
        return new StaffLogin.Signed(staff, secret, StaffLogin.full(mvc, accounts, staff, secret));
    }

    // ---- initialization -----------------------------------------------------------------------------------------

    @Test
    void confirmationCreatesOneFulfillmentAndDuplicatesAreIgnored() throws Exception {
        Order placed = placed("DELIVERY", 3, 1);
        assertThat(jdbc.sql("select count(*) from fulfillment where order_id = :o").param("o", placed.orderId())
            .query(Long.class).single()).as("no fulfillment before confirmation").isZero();
        manager.browser().post(FULFILLMENTS, "{\"orderReference\":\"%s\"}".formatted(placed.reference()))
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("INVALID_STATE"));

        Order o = confirmed("DELIVERY", 3, 1);
        manager.browser().get(FULFILLMENTS + "/" + o.fulfillmentId()).andExpect(status().isOk())
            .andExpect(header().exists("ETag")).andExpect(header().string("Cache-Control", "no-store"))
            .andExpect(jsonPath("$.state").value("AWAITING_PREPARATION"))
            .andExpect(jsonPath("$.method").value("DELIVERY"))
            .andExpect(jsonPath("$.orderReference").value(o.reference()))
            .andExpect(jsonPath("$.order.deliveryAddress.province").value(province))
            .andExpect(jsonPath("$.lines[0].quantity").value(1))
            .andExpect(jsonPath("$.lines[0].preparedQuantity").value(0))
            .andExpect(jsonPath("$.allowedActions[0]").value("START_PREPARATION"));
        // A repeated event (or recovery request) creates nothing new.
        Boolean again = tx(s -> fulfillmentService.initialize(o.orderId(), null));
        assertThat(again).isFalse();
        manager.browser().post(FULFILLMENTS, "{\"orderReference\":\"%s\"}".formatted(o.reference()))
            .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(o.fulfillmentId().toString()));
        assertThat(jdbc.sql("select count(*) from fulfillment where order_id = :o").param("o", o.orderId())
            .query(Long.class).single()).isEqualTo(1);
        // The customer-visible state comes from the order history.
        manager.browser().get(ADMIN_ORDERS + "/" + o.reference()).andExpect(status().isOk())
            .andExpect(jsonPath("$.fulfillment.state").value("AWAITING_PREPARATION"));
        manager.browser().get(FULFILLMENTS + "?method=DELIVERY&state=AWAITING_PREPARATION&reference=" + o.reference())
            .andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(1))
            .andExpect(jsonPath("$.items[0].id").value(o.fulfillmentId().toString()));
        manager.browser().get(FULFILLMENTS + "?state=SHIPPED").andExpect(status().isBadRequest());
        manager.browser().get(FULFILLMENTS + "?sort=price").andExpect(status().isBadRequest());
        manager.browser().get(FULFILLMENTS + "/" + UUID.randomUUID()).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("FULFILLMENT_NOT_FOUND"));
    }

    // ---- delivery -----------------------------------------------------------------------------------------------

    @Test
    void aDeliveryOrderIsPreparedDispatchedDeliveredAndCompleted() throws Exception {
        Order o = confirmed("DELIVERY", 5, 2);
        UUID f = o.fulfillmentId();
        // Order of steps is enforced.
        act(f, "assignment", "{\"deliveryPartyId\":\"%s\"}".formatted(party())).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("INVALID_STATE"));
        act(f, "dispatch", null).andExpect(status().isConflict());
        act(f, "preparation", null).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("PREPARATION_INCOMPLETE"));
        act(f, "ready", null).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("FULFILLMENT_METHOD_MISMATCH"));
        UUID line = jdbc.sql("select order_line_id from fulfillment_line where fulfillment_id = :f").param("f", f)
            .query(UUID.class).single();
        manager.browser().put(FULFILLMENTS + "/" + f + "/lines/" + line, etag(f), "{\"preparedQuantity\":3}")
            .andExpect(status().isBadRequest());
        manager.browser().put(FULFILLMENTS + "/" + f + "/lines/" + UUID.randomUUID(), etag(f),
            "{\"preparedQuantity\":1}").andExpect(status().isNotFound());
        act(f, "preparation-start", null).andExpect(status().isOk());
        assertThat(orderState(o.orderId())).isEqualTo("IN_FULFILLMENT");
        act(f, "preparation-start", null).andExpect(status().isConflict());
        manager.browser().put(FULFILLMENTS + "/" + f + "/lines/" + line, etag(f), "{\"preparedQuantity\":1}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.lines[0].preparedQuantity").value(1));
        act(f, "preparation", null).andExpect(status().isConflict())
            .andExpect(jsonPath("$.lines[0].preparedQuantity").value(1));
        manager.browser().put(FULFILLMENTS + "/" + f + "/lines/" + line, etag(f), "{\"preparedQuantity\":2}")
            .andExpect(status().isOk());
        act(f, "preparation", null).andExpect(status().isOk()).andExpect(jsonPath("$.state").value("PREPARED"))
            .andExpect(jsonPath("$.preparedBy").value(manager.staff().id().toString()));
        // Payment is recorded at handover, not before.
        pay(manager.browser(), o.reference(), "25.00", key()).andExpect(status().isConflict())
            .andExpect(jsonPath("$.fulfillmentState").value("PREPARED"));
        // Assignment to an inactive or unknown party is refused; reassignment before dispatch is kept.
        String inactive = party();
        String partyEtag = manager.browser().get(PARTIES + "/" + inactive).andReturn().getResponse().getHeader("ETag");
        manager.browser().put(PARTIES + "/" + inactive, partyEtag,
            "{\"name\":\"Retired rider %s\",\"kind\":\"THIRD_PARTY\",\"active\":false}".formatted(UUID.randomUUID()))
            .andExpect(status().isOk()).andExpect(jsonPath("$.active").value(false));
        act(f, "assignment", "{\"deliveryPartyId\":\"%s\"}".formatted(inactive)).andExpect(status().isBadRequest());
        act(f, "assignment", "{\"deliveryPartyId\":\"%s\"}".formatted(UUID.randomUUID()))
            .andExpect(status().isBadRequest());
        String first = party();
        String second = party();
        act(f, "assignment", "{\"deliveryPartyId\":\"%s\"}".formatted(first)).andExpect(status().isOk())
            .andExpect(jsonPath("$.state").value("ASSIGNED"));
        act(f, "assignment", "{\"deliveryPartyId\":\"%s\"}".formatted(second)).andExpect(status().isOk())
            .andExpect(jsonPath("$.currentAssignment.deliveryPartyId").value(second));
        manager.browser().get(FULFILLMENTS + "/" + f + "/history").andExpect(status().isOk())
            .andExpect(jsonPath("$.assignments.length()").value(2));
        // A stale version is refused.
        manager.browser().postWithIfMatch(FULFILLMENTS + "/" + f + "/dispatch", "\"v0\"", null)
            .andExpect(status().isPreconditionFailed());
        manager.browser().postWithIfMatch(FULFILLMENTS + "/" + f + "/dispatch", null, null)
            .andExpect(status().isPreconditionRequired());

        assertThat(balance(o.sku(), "sellable")).isEqualTo(5);
        assertThat(balance(o.sku(), "reserved")).isEqualTo(2);
        String afterDispatch = act(f, "dispatch", null).andExpect(status().isOk())
            .andExpect(jsonPath("$.state").value("OUT_FOR_DELIVERY"))
            .andExpect(jsonPath("$.stockDeductedAt").exists())
            .andExpect(jsonPath("$.attempts[0].attemptNumber").value(1))
            .andExpect(jsonPath("$.attempts[0].deliveryPartyId").value(second))
            .andReturn().getResponse().getHeader("ETag");
        // Dispatch deducted the units and consumed the reservation once (AC-DLV-002).
        assertThat(balance(o.sku(), "sellable")).isEqualTo(3);
        assertThat(balance(o.sku(), "reserved")).isZero();
        assertThat(reservationStates(o.orderId())).containsOnly("CONSUMED");
        assertThat(deductions(o.orderId())).isEqualTo(1);
        ledgerConsistent();
        // A repeated dispatch changes nothing (AC-DLV-003).
        manager.browser().postWithIfMatch(FULFILLMENTS + "/" + f + "/dispatch", afterDispatch, null)
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("INVALID_STATE"));
        assertThat(deductions(o.orderId())).isEqualTo(1);
        // The customer sees the delivery progress (FR-DLV-006).
        o.buyer().get(ORDERS + "/" + o.reference()).andExpect(status().isUnauthorized());
        manager.browser().get(ADMIN_ORDERS + "/" + o.reference())
            .andExpect(jsonPath("$.fulfillment.state").value("OUT_FOR_DELIVERY"));

        // Delivered needs the cash recorded first (FR-DLV-007).
        act(f, "delivery-outcome", "{\"outcome\":\"DELIVERED\"}").andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("PAYMENT_NOT_RECORDED"));
        act(f, "delivery-outcome", "{\"outcome\":\"LOST\"}").andExpect(status().isBadRequest());
        pay(manager.browser(), o.reference(), "25.00", null).andExpect(status().isPreconditionRequired());
        pay(manager.browser(), o.reference(), "20.00", key()).andExpect(status().isUnprocessableContent())
            .andExpect(jsonPath("$.code").value("AMOUNT_MISMATCH"));
        String paymentKey = key();
        pay(manager.browser(), o.reference(), "25.00", paymentKey).andExpect(status().isOk())
            .andExpect(jsonPath("$.payment.state").value("PAID"))
            .andExpect(jsonPath("$.payment.paidAt").exists());
        pay(manager.browser(), o.reference(), "25.00", paymentKey).andExpect(status().isOk())
            .andExpect(header().string("Idempotent-Replayed", "true"));
        pay(manager.browser(), o.reference(), "25.00", key()).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("INVALID_STATE"));
        assertThat(orderState(o.orderId())).as("payment alone completes nothing").isEqualTo("IN_FULFILLMENT");

        String delivered = act(f, "delivery-outcome", "{\"outcome\":\"DELIVERED\",\"note\":\"Left with recipient\"}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.state").value("DELIVERED"))
            .andExpect(jsonPath("$.completedAt").exists())
            .andExpect(jsonPath("$.attempts[0].outcome").value("DELIVERED"))
            .andReturn().getResponse().getHeader("ETag");
        assertThat(orderState(o.orderId())).isEqualTo("COMPLETED");
        assertThat(balance(o.sku(), "sellable")).as("delivery deducts nothing again").isEqualTo(3);
        manager.browser().postWithIfMatch(FULFILLMENTS + "/" + f + "/delivery-outcome", delivered,
            "{\"outcome\":\"DELIVERED\"}").andExpect(status().isConflict());
        // Completed orders are not changed through fulfillment endpoints.
        manager.browser().postWithIfMatch(FULFILLMENTS + "/" + f + "/reschedule", delivered, null)
            .andExpect(status().isConflict());
        ledgerConsistent();

        // History of every lifecycle, with actors; audit without contact details.
        List<String> history = jdbc.sql("""
                select lifecycle || ':' || coalesce(from_state, '-') || '>' || to_state from order_lifecycle_event
                where order_id = :o order by occurred_at, id""").param("o", o.orderId()).query(String.class).list();
        assertThat(history).contains("ORDER:CONFIRMED>IN_FULFILLMENT", "FULFILLMENT:-" + ">AWAITING_PREPARATION",
                "FULFILLMENT:AWAITING_PREPARATION>PREPARED", "FULFILLMENT:PREPARED>ASSIGNED",
                "FULFILLMENT:ASSIGNED>OUT_FOR_DELIVERY", "RESERVATION:ACTIVE>CONSUMED", "PAYMENT:AWAITING_PAYMENT>PAID",
                "FULFILLMENT:OUT_FOR_DELIVERY>DELIVERED", "ORDER:IN_FULFILLMENT>COMPLETED");
        assertThat(accounts.auditActions(f)).contains("FULFILLMENT_INITIALIZED", "FULFILLMENT_PREPARATION_STARTED",
                "FULFILLMENT_LINE_PREPARED", "DELIVERY_PREPARED", "DELIVERY_ASSIGNED", "DELIVERY_REASSIGNED",
                "ORDER_DISPATCHED", "DELIVERY_CONFIRMED");
        assertThat(accounts.auditActions(o.orderId())).contains("PAYMENT_RECORDED", "ORDER_COMPLETED",
                "INVENTORY_RESERVATION_CONSUMED");
        String auditJson = jdbc.sql("""
                select string_agg(coalesce(previous_values::text, '') || coalesce(new_values::text, ''), ' ')
                from audit_record where resource_id in (:f, :o)""")
            .param("f", f.toString()).param("o", o.orderId().toString()).query(String.class).single();
        assertThat(auditJson).doesNotContain("Sok Dara").doesNotContain("12345678").doesNotContain("Street 271");
    }

    @Test
    void aFailedDeliveryKeepsTheDeductionAndIsRescheduledWithoutAnother() throws Exception {
        Order o = assigned(4, 1);
        UUID f = o.fulfillmentId();
        act(f, "dispatch", null).andExpect(status().isOk());
        act(f, "delivery-outcome", "{\"outcome\":\"FAILED\"}").andExpect(status().isBadRequest());
        act(f, "delivery-outcome", "{\"outcome\":\"FAILED\",\"failureReason\":\"  \"}")
            .andExpect(status().isBadRequest());
        act(f, "delivery-outcome", "{\"outcome\":\"DELIVERED\",\"failureReason\":\"x\"}")
            .andExpect(status().isBadRequest());
        act(f, "delivery-outcome", "{\"outcome\":\"FAILED\",\"failureReason\":\"Recipient not at home\"}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.state").value("FAILED"))
            .andExpect(jsonPath("$.attempts[0].failureReason").value("Recipient not at home"))
            .andExpect(jsonPath("$.allowedActions[0]").value("RESCHEDULE"));
        // The goods left the store: no stock comes back automatically (AC-DLV-006).
        assertThat(balance(o.sku(), "sellable")).isEqualTo(3);
        assertThat(reservationStates(o.orderId())).containsOnly("CONSUMED");
        manager.browser().get(FULFILLMENTS + "?state=FAILED&method=DELIVERY").andExpect(status().isOk())
            .andExpect(jsonPath("$.items[?(@.id=='%s')]".formatted(f)).exists());
        String other = party();
        act(f, "reschedule", "{\"deliveryPartyId\":\"%s\",\"note\":\"Customer asked for evening\"}".formatted(other))
            .andExpect(status().isOk()).andExpect(jsonPath("$.state").value("OUT_FOR_DELIVERY"))
            .andExpect(jsonPath("$.attempts.length()").value(2))
            .andExpect(jsonPath("$.attempts[0].reviewDecision").value("RESCHEDULED"))
            .andExpect(jsonPath("$.attempts[1].deliveryPartyId").value(other))
            .andExpect(jsonPath("$.currentAssignment.deliveryPartyId").value(other));
        // Redelivery never deducts again (FR-INV-021).
        assertThat(balance(o.sku(), "sellable")).isEqualTo(3);
        assertThat(deductions(o.orderId())).isEqualTo(1);
        act(f, "reschedule", null).andExpect(status().isConflict());
        assertThat(accounts.auditActions(f)).contains("DELIVERY_FAILED", "DELIVERY_RESCHEDULED");
        ledgerConsistent();
    }

    @Test
    void twoStaffDispatchingTheSameOrderDeductOnce() throws Exception {
        Order o = assigned(3, 2);
        StaffLogin.Signed other = StaffLogin.signedIn(mvc, accounts, "ORDER_MANAGER");
        String etag = etag(o.fulfillmentId());
        List<Integer> statuses = race(List.of(
                () -> manager.browser().postWithIfMatch(FULFILLMENTS + "/" + o.fulfillmentId() + "/dispatch", etag, null)
                    .andReturn().getResponse().getStatus(),
                () -> other.browser().postWithIfMatch(FULFILLMENTS + "/" + o.fulfillmentId() + "/dispatch", etag, null)
                    .andReturn().getResponse().getStatus()));
        assertThat(statuses).containsExactlyInAnyOrder(200, 412);
        assertThat(deductions(o.orderId())).isEqualTo(1);
        assertThat(balance(o.sku(), "sellable")).isEqualTo(1);
        assertThat(jdbc.sql("select count(*) from delivery_attempt where fulfillment_id = :f")
            .param("f", o.fulfillmentId()).query(Long.class).single()).isEqualTo(1);
        ledgerConsistent();
    }

    @Test
    void aFailureAfterConsumingOneReservationRollsBackTheWholeDispatch() throws Exception {
        // Two lines; the reservation consumed last is already ended, so dispatch fails after consuming the first.
        String second = product(3);
        Order o = placedTwoLines(second);
        UUID f = o.fulfillmentId();
        List<UUID> lines = jdbc.sql("select id from order_line where order_id = :o").param("o", o.orderId())
            .query(UUID.class).list().stream().sorted(java.util.Comparator.comparing(UUID::toString)).toList();
        tx(s -> reservations.consume(lines.get(1), "DISPATCHED", InventoryReservations.Actor.system()));
        int sellableFirst = balance(o.sku(), "sellable");
        act(f, "dispatch", null).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("RESERVATION_ENDED"));
        // Nothing of the failed dispatch remains: first reservation active, balance unchanged, still ASSIGNED.
        assertThat(jdbc.sql("select state from inventory_reservation where order_line_id = :l")
            .param("l", lines.get(0)).query(String.class).single()).isEqualTo("ACTIVE");
        assertThat(fulfillmentState(f)).isEqualTo("ASSIGNED");
        assertThat(jdbc.sql("select stock_deducted_at from fulfillment where id = :f").param("f", f)
            .query(java.sql.Timestamp.class).optional().orElse(null)).isNull();
        assertThat(balance(o.sku(), "sellable") + balance(second, "sellable")).isEqualTo(sellableFirst
                + balance(second, "sellable"));
        assertThat(jdbc.sql("select count(*) from delivery_attempt where fulfillment_id = :f").param("f", f)
            .query(Long.class).single()).isZero();
        ledgerConsistent();
    }

    /** A guest delivery order with one unit of a new SKU and one unit of {@code second}, assigned. */
    Order placedTwoLines(String second) throws Exception {
        String first = product(3);
        Browser b = Browser.storefront(mvc);
        b.post(CART + "/items", "{\"skuId\":\"%s\",\"quantity\":1}".formatted(first)).andExpect(status().isOk());
        b.post(CART + "/items", "{\"skuId\":\"%s\",\"quantity\":1}".formatted(second)).andExpect(status().isOk());
        String reference = JsonPath.read(place(b, """
                {"cartId":"%s","expectedTotal":{"amount":"25.00","currency":"USD"},
                 "contact":{"name":"Sok Dara","phone":"012 345 678"},
                 "fulfillment":{"method":"DELIVERY","address":{"recipientName":"Sok Dara","recipientPhone":"012345678",
                   "addressLine":"House 12","province":"%s"}},"paymentMethod":"CASH_ON_DELIVERY"}"""
            .formatted(cartId(b), province)).andExpect(status().isCreated()).andReturn().getResponse()
            .getContentAsString(), "$.reference");
        UUID orderId = jdbc.sql("select id from customer_order where order_reference = :r")
            .param("r", reference.replace("-", "")).query(UUID.class).single();
        String etag = manager.browser().get(ADMIN_ORDERS + "/" + reference).andReturn().getResponse().getHeader("ETag");
        manager.browser().postWithIfMatch(ADMIN_ORDERS + "/" + reference + "/confirmation", etag, null)
            .andExpect(status().isOk());
        UUID f = jdbc.sql("select id from fulfillment where order_id = :o").param("o", orderId).query(UUID.class)
            .single();
        Order o = new Order(reference, orderId, f, first, b);
        prepareAll(o);
        act(f, "preparation", null).andExpect(status().isOk());
        act(f, "assignment", "{\"deliveryPartyId\":\"%s\"}".formatted(party())).andExpect(status().isOk());
        return o;
    }

    @Test
    void releaseAndDispatchOfTheSameOrderNeverBothSucceed() throws Exception {
        Order o = assigned(2, 1);
        String etag = etag(o.fulfillmentId());
        List<Object> results = race(List.of(
                () -> manager.browser().postWithIfMatch(FULFILLMENTS + "/" + o.fulfillmentId() + "/dispatch", etag,
                        null).andReturn().getResponse().getStatus(),
                () -> tx(s -> reservations.release(o.orderId(), "CANCELLED", InventoryReservations.Actor.system()))
                    .size()));
        List<String> states = reservationStates(o.orderId());
        if (Integer.valueOf(200).equals(results.get(0))) {
            assertThat(states).containsOnly("CONSUMED");
            assertThat(results.get(1)).isEqualTo(0);
            assertThat(balance(o.sku(), "sellable")).isEqualTo(1);
        } else {
            assertThat(results.get(0)).isEqualTo(409);
            assertThat(states).containsOnly("RELEASED");
            assertThat(fulfillmentState(o.fulfillmentId())).isEqualTo("ASSIGNED");
            assertThat(balance(o.sku(), "sellable")).isEqualTo(2);
        }
        assertThat(balance(o.sku(), "reserved")).isZero();
        ledgerConsistent();
    }

    // ---- pickup -------------------------------------------------------------------------------------------------

    @Test
    void aPickupOrderIsSetAsideCollectedWithItsCodeAndCompleted() throws Exception {
        Order o = confirmed("PICKUP", 4, 1);
        UUID f = o.fulfillmentId();
        // The pickup location shown is the order's snapshot; a later edit does not rewrite it.
        o.buyer().get(ORDERS + "/" + o.reference()).andExpect(status().isOk())
            .andExpect(jsonPath("$.fulfillment.pickupLocation.source").value("ORDER_SNAPSHOT"))
            .andExpect(jsonPath("$.fulfillment.state").value("AWAITING_PREPARATION"));
        String snapshotName = JsonPath.read(o.buyer().get(ORDERS + "/" + o.reference()).andReturn().getResponse()
            .getContentAsString(), "$.fulfillment.pickupLocation.name.en");
        UUID location = jdbc.sql("select pickup_location_id from order_pickup_location where order_id = :o")
            .param("o", o.orderId()).query(UUID.class).single();
        long version = jdbc.sql("select version from pickup_location where id = :l").param("l", location)
            .query(Long.class).single();
        admin.browser().put("/api/v1/admin/pickup-locations/" + location, "\"v" + version + "\"", """
                {"name":{"km":"ហាងថ្មី","en":"Renamed shop %s"},"address":{"km":"ភ្នំពេញ","en":"Phnom Penh"},
                 "active":true}""".formatted(UUID.randomUUID())).andExpect(status().isOk());
        o.buyer().get(ORDERS + "/" + o.reference())
            .andExpect(jsonPath("$.fulfillment.pickupLocation.name.en").value(snapshotName));

        // Delivery endpoints refuse a pickup order; no code before it is ready.
        act(f, "preparation", null).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("FULFILLMENT_METHOD_MISMATCH"));
        act(f, "dispatch", null).andExpect(status().isConflict());
        o.buyer().get(ORDERS + "/" + o.reference() + "/pickup-code").andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("PICKUP_CODE_NOT_AVAILABLE"));
        act(f, "ready", null).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("PREPARATION_INCOMPLETE"));
        prepareAll(o);
        act(f, "ready", null).andExpect(status().isOk()).andExpect(jsonPath("$.state").value("READY_FOR_PICKUP"))
            .andExpect(jsonPath("$.pickupCode.issuedAt").exists())
            .andExpect(jsonPath("$.pickupCode.code").doesNotExist());
        assertThat(orderState(o.orderId())).isEqualTo("IN_FULFILLMENT");

        // Only the owner sees the code; staff, other customers, and the database never see it in clear.
        String code = code(o);
        assertThat(code).matches("[0-9]{4} [0-9]{4}");
        String digits = code.replace(" ", "");
        customer().get(ORDERS + "/" + o.reference() + "/pickup-code").andExpect(status().isNotFound());
        Browser.storefront(mvc).get(ORDERS + "/" + o.reference() + "/pickup-code").andExpect(status().isUnauthorized());
        assertThat(manager.browser().get(FULFILLMENTS + "/" + f).andReturn().getResponse().getContentAsString())
            .doesNotContain(digits);
        assertThat(jdbc.sql("select count(*) from audit_record where coalesce(new_values::text, '') like :c")
            .param("c", "%" + digits + "%").query(Long.class).single()).isZero();
        assertThat(jdbc.sql("select encode(code_ciphertext, 'escape') from pickup_authorization where fulfillment_id = :f")
            .param("f", f).query(String.class).single()).doesNotContain(digits);

        // Verification: a wrong code is refused; the right one gives a token bound to this staff member.
        StaffLogin.Signed store = staffWith("PICKUP_HANDOVER");
        verify(store.browser(), "0000 0000".equals(code) ? "1111 1111" : "0000 0000", f)
            .andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.code").value("PICKUP_CODE_INVALID"));
        verify(store.browser(), "12ab", f).andExpect(status().isUnprocessableContent());
        String token = JsonPath.read(verify(store.browser(), code, f).andExpect(status().isOk())
            .andExpect(jsonPath("$.orderReference").value(o.reference()))
            .andExpect(jsonPath("$.contactName").value("Sok Dara"))
            .andExpect(jsonPath("$.paymentState").value("AWAITING_PAYMENT"))
            .andReturn().getResponse().getContentAsString(), "$.verificationToken");
        // Payment at pickup is recorded first (FR-PUP-007).
        collect(store.browser(), f, token, "Sok Dara").andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("PAYMENT_NOT_RECORDED"));
        pay(manager.browser(), o.reference(), "12.50", key()).andExpect(status().isOk());
        // The token is bound to the person who verified, and the collector's name is required (BA-A06).
        collect(manager.browser(), f, token, "Sok Dara").andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("VERIFICATION_REQUIRED"));
        collect(store.browser(), f, "forged-token", "Sok Dara").andExpect(status().isConflict());
        collect(store.browser(), f, token, null).andExpect(status().isBadRequest());
        int sellable = balance(o.sku(), "sellable");
        collect(store.browser(), f, token, "Chan Dara (sister)").andExpect(status().isOk())
            .andExpect(jsonPath("$.state").value("COLLECTED"))
            .andExpect(jsonPath("$.collectorName").value("Chan Dara (sister)"))
            .andExpect(jsonPath("$.handoverBy").value(store.staff().id().toString()))
            .andExpect(jsonPath("$.pickupCode.consumedAt").exists());
        assertThat(balance(o.sku(), "sellable")).isEqualTo(sellable - 1);
        assertThat(reservationStates(o.orderId())).containsOnly("CONSUMED");
        assertThat(orderState(o.orderId())).isEqualTo("COMPLETED");
        // Single use: no second collection, no second deduction, the code no longer verifies (AC-PUP-002).
        collect(store.browser(), f, token, "Sok Dara").andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("PICKUP_ALREADY_COLLECTED"));
        verify(store.browser(), code, f).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("PICKUP_ALREADY_COLLECTED"));
        verify(store.browser(), code, null).andExpect(status().isUnprocessableContent());
        o.buyer().get(ORDERS + "/" + o.reference() + "/pickup-code").andExpect(status().isConflict());
        assertThat(deductions(o.orderId())).isEqualTo(1);
        assertThat(accounts.auditActions(f)).contains("PICKUP_READY", "PICKUP_CODE_VERIFIED", "PICKUP_COLLECTED")
            .doesNotContain("PICKUP_CODE_FLAGGED");
        // The collector's name is kept on the fulfillment, not in the audit record.
        assertThat(jdbc.sql("select count(*) from audit_record where coalesce(new_values::text, '') like '%Chan Dara%'")
            .query(Long.class).single()).isZero();
        ledgerConsistent();
    }

    @Test
    void wrongPickupCodesAreLimitedPerOrderAndPerStaffMember() throws Exception {
        Order o = ready(2, 1);
        UUID f = o.fulfillmentId();
        String code = code(o);
        String wrong = code.startsWith("0") ? "9999 9999" : "0000 0000";
        StaffLogin.Signed store = staffWith("PICKUP_HANDOVER");
        for (int i = 1; i < 5; i++) {
            verify(store.browser(), wrong, f).andExpect(status().isUnprocessableContent());
        }
        // The fifth failure flags the order (TGT-20); then even the right code is refused until reviewed.
        verify(store.browser(), wrong, f).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("PICKUP_CODE_LOCKED"));
        verify(store.browser(), code, f).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("PICKUP_CODE_LOCKED"));
        verify(store.browser(), code, null).andExpect(status().isConflict());
        manager.browser().get("/api/v1/admin/order-exceptions?orderReference=" + o.reference())
            .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].source").value("PICKUP_CODE"))
            .andExpect(jsonPath("$.items[0].description").value(org.hamcrest.Matchers.not(
                    org.hamcrest.Matchers.containsString(code.replace(" ", "")))));
        // Clearing the lock needs ORDER_MANAGE and a reason.
        store.browser().post(PICKUPS + "/" + f + "/code-flag-clearance", "{\"reason\":\"Checked ID\"}")
            .andExpect(status().isForbidden());
        manager.browser().post(PICKUPS + "/" + f + "/code-flag-clearance", "{}").andExpect(status().isBadRequest());
        manager.browser().post(PICKUPS + "/" + f + "/code-flag-clearance", "{\"reason\":\"Customer showed ID\"}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.pickupCode.failedAttempts").value(0));
        manager.browser().post(PICKUPS + "/" + f + "/code-flag-clearance", "{\"reason\":\"again\"}")
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("NOT_FLAGGED"));
        // The lookup path finds the order by its code alone.
        verify(store.browser(), code, null).andExpect(status().isOk())
            .andExpect(jsonPath("$.fulfillmentId").value(f.toString()));
        // Per staff member: 10 wrong codes in 10 minutes, then 429 for every verification. Five failures above
        // already count; five more reach the limit.
        for (int i = 0; i < 5; i++) {
            verify(store.browser(), "1234 " + String.format("%04d", i), null);
        }
        verify(store.browser(), code, null).andExpect(status().isTooManyRequests());
        assertThat(accounts.auditActions(f)).contains("PICKUP_CODE_FLAGGED", "PICKUP_CODE_FLAG_CLEARED");
    }

    @Test
    void concurrentWrongCodesAreAllCounted() throws Exception {
        Order o = ready(2, 1);
        String wrong = code(o).startsWith("0") ? "9999 9999" : "0000 0000";
        List<Callable<Integer>> attempts = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            StaffLogin.Signed s = staffWith("PICKUP_HANDOVER");
            attempts.add(() -> verify(s.browser(), wrong, o.fulfillmentId()).andReturn().getResponse().getStatus());
        }
        assertThat(race(attempts)).containsOnly(422, 409);
        assertThat(jdbc.sql("select failed_attempts from pickup_authorization where fulfillment_id = :f")
            .param("f", o.fulfillmentId()).query(Integer.class).single()).isEqualTo(5);
        assertThat(jdbc.sql("select flagged_at is not null from pickup_authorization where fulfillment_id = :f")
            .param("f", o.fulfillmentId()).query(Boolean.class).single()).isTrue();
    }

    @Test
    void twoCollectionsOfTheSameOrderDeductOnce() throws Exception {
        Order o = ready(3, 2);
        pay(manager.browser(), o.reference(), "25.00", key()).andExpect(status().isOk());
        String token = token(manager.browser(), code(o), o.fulfillmentId());
        List<Integer> statuses = race(List.of(
                () -> collect(manager.browser(), o.fulfillmentId(), token, "Sok Dara").andReturn().getResponse()
                    .getStatus(),
                () -> collect(manager.browser(), o.fulfillmentId(), token, "Sok Dara").andReturn().getResponse()
                    .getStatus()));
        assertThat(statuses).containsExactlyInAnyOrder(200, 409);
        assertThat(deductions(o.orderId())).isEqualTo(1);
        assertThat(balance(o.sku(), "sellable")).isEqualTo(1);
        ledgerConsistent();
    }

    @Test
    void anUncollectedOrderWaitsWithoutDeadlineAndCanStillBeCollected() throws Exception {
        Order o = ready(2, 1);
        UUID f = o.fulfillmentId();
        act(f, "reviews", "{\"decision\":\"KEEP_WAITING\"}").andExpect(status().isNotFound());
        manager.browser().postWithIfMatch(PICKUPS + "/" + f + "/reviews", etag(f), "{\"decision\":\"KEEP_WAITING\"}")
            .andExpect(status().isConflict());
        // BA-A04: the first reminder makes the order uncollected; each reminder is recorded with its sender.
        manager.browser().postWithIfMatch(PICKUPS + "/" + f + "/reminders", etag(f), "{\"note\":\"Called customer\"}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.state").value("UNCOLLECTED"))
            .andExpect(jsonPath("$.followUps[0].kind").value("REMINDER"))
            .andExpect(jsonPath("$.followUps[0].staffId").value(manager.staff().id().toString()));
        manager.browser().postWithIfMatch(PICKUPS + "/" + f + "/reminders", etag(f), null).andExpect(status().isOk())
            .andExpect(jsonPath("$.followUps.length()").value(2));
        manager.browser().postWithIfMatch(PICKUPS + "/" + f + "/reviews", etag(f), "{\"decision\":\"CANCEL\"}")
            .andExpect(status().isBadRequest());
        manager.browser().postWithIfMatch(PICKUPS + "/" + f + "/reviews", etag(f),
            "{\"decision\":\"KEEP_WAITING\",\"note\":\"Customer travelling\"}").andExpect(status().isOk())
            .andExpect(jsonPath("$.followUps[2].decision").value("KEEP_WAITING"));
        // Listed by waiting time (FR-PUP-009).
        manager.browser().get(FULFILLMENTS + "?method=PICKUP&state=READY_FOR_PICKUP,UNCOLLECTED&sort=waiting")
            .andExpect(status().isOk()).andExpect(jsonPath("$.items[?(@.id=='%s')].waitingSeconds".formatted(f))
                .exists());
        // A year later nothing has changed by itself (FR-PUP-010, FR-INV-022). Sessions expire meanwhile.
        String code = code(o);
        clock.advance(Duration.ofDays(365));
        assertThat(fulfillmentState(f)).isEqualTo("UNCOLLECTED");
        assertThat(reservationStates(o.orderId())).containsOnly("ACTIVE");
        assertThat(orderState(o.orderId())).isEqualTo("IN_FULFILLMENT");
        // Collection is still possible.
        StaffLogin.Signed later = StaffLogin.signedIn(mvc, accounts, "ORDER_MANAGER");
        pay(later.browser(), o.reference(), "12.50", key()).andExpect(status().isOk());
        collect(later.browser(), f, token(later.browser(), code, f), "Sok Dara").andExpect(status().isOk())
            .andExpect(jsonPath("$.state").value("COLLECTED"));
    }

    @Test
    void anExpiredVerificationTokenNeedsANewVerification() throws Exception {
        Order o = ready(2, 1);
        pay(manager.browser(), o.reference(), "12.50", key()).andExpect(status().isOk());
        String token = token(manager.browser(), code(o), o.fulfillmentId());
        clock.advance(Duration.ofMinutes(11));
        collect(manager.browser(), o.fulfillmentId(), token, "Sok Dara").andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("VERIFICATION_REQUIRED"));
        assertThat(fulfillmentState(o.fulfillmentId())).isEqualTo("READY_FOR_PICKUP");
    }

    // ---- authorization and integrity ----------------------------------------------------------------------------

    @Test
    void fulfillmentOperationsNeedTheirPermissions() throws Exception {
        Order o = assigned(3, 1);
        UUID f = o.fulfillmentId();
        String etag = etag(f);
        Browser.dashboard(mvc).get(FULFILLMENTS).andExpect(status().isUnauthorized());
        Browser.dashboard(mvc).postWithIfMatch(FULFILLMENTS + "/" + f + "/dispatch", etag, null)
            .andExpect(status().isUnauthorized());
        Browser shopper = customer();
        shopper.get(FULFILLMENTS).andExpect(status().isUnauthorized());
        StaffLogin.Signed support = StaffLogin.signedIn(mvc, accounts, "CUSTOMER_SUPPORT");
        support.browser().get(FULFILLMENTS + "/" + f).andExpect(status().isOk());
        support.browser().postWithIfMatch(FULFILLMENTS + "/" + f + "/dispatch", etag, null)
            .andExpect(status().isForbidden());
        pay(support.browser(), o.reference(), "12.50", key()).andExpect(status().isForbidden());
        support.browser().post(PARTIES, "{\"name\":\"X\",\"kind\":\"OWN_STAFF\"}").andExpect(status().isForbidden());
        support.browser().post("/api/v1/admin/order-exceptions",
            "{\"orderReference\":\"%s\",\"description\":\"x\"}".formatted(o.reference())).andExpect(status().isForbidden());
        StaffLogin.Signed inventory = StaffLogin.signedIn(mvc, accounts, "INVENTORY_MANAGER");
        inventory.browser().get(FULFILLMENTS).andExpect(status().isForbidden());
        StaffLogin.Signed handover = staffWith("PICKUP_HANDOVER");
        handover.browser().postWithIfMatch(FULFILLMENTS + "/" + f + "/dispatch", etag, null)
            .andExpect(status().isForbidden());
        StaffLogin.Signed preparer = staffWith("FULFILLMENT_MANAGE", "ORDER_VIEW");
        preparer.browser().post(PICKUPS + "/code-verifications", "{\"code\":\"1234 5678\"}")
            .andExpect(status().isForbidden());
        pay(preparer.browser(), o.reference(), "12.50", key()).andExpect(status().isForbidden());
        // CSRF and origin protection apply to every state-changing request.
        manager.browser().withoutCsrf().postWithIfMatch(FULFILLMENTS + "/" + f + "/dispatch", etag, null)
            .andExpect(status().isForbidden());
        manager.browser().withCsrf().origin("https://evil.example.test")
            .postWithIfMatch(FULFILLMENTS + "/" + f + "/dispatch", etag, null).andExpect(status().isForbidden());
        manager.browser().origin(ADMIN_ORIGIN);
        assertThat(fulfillmentState(f)).isEqualTo("ASSIGNED");
        assertThat(reservationStates(o.orderId())).containsOnly("ACTIVE");
    }

    @Test
    void orderExceptionsAreRaisedListedAndResolved() throws Exception {
        Order o = confirmed("DELIVERY", 2, 1);
        manager.browser().post("/api/v1/admin/order-exceptions", "{\"orderReference\":\"%s\"}".formatted(o.reference()))
            .andExpect(status().isBadRequest());
        manager.browser().post("/api/v1/admin/order-exceptions",
            "{\"orderReference\":\"0000-0000-00\",\"description\":\"x\"}").andExpect(status().isBadRequest());
        String id = CatalogFixture.id(manager.browser().post("/api/v1/admin/order-exceptions", """
                {"orderReference":"%s","description":"Address unclear, customer not answering",
                 "assignedTo":"%s"}""".formatted(o.reference(), manager.staff().id()))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.state").value("OPEN"))
            .andExpect(jsonPath("$.source").value("STAFF")).andReturn().getResponse().getContentAsString());
        StaffLogin.Signed support = StaffLogin.signedIn(mvc, accounts, "CUSTOMER_SUPPORT");
        support.browser().get("/api/v1/admin/order-exceptions").andExpect(status().isOk())
            .andExpect(jsonPath("$.items[?(@.id=='%s')]".formatted(id)).exists());
        support.browser().post("/api/v1/admin/order-exceptions/" + id + "/resolution", "{\"resolution\":\"x\"}")
            .andExpect(status().isForbidden());
        manager.browser().post("/api/v1/admin/order-exceptions/" + id + "/resolution", "{}")
            .andExpect(status().isBadRequest());
        manager.browser().post("/api/v1/admin/order-exceptions/" + id + "/resolution",
            "{\"resolution\":\"Customer called back with landmark\"}").andExpect(status().isOk())
            .andExpect(jsonPath("$.state").value("RESOLVED"))
            .andExpect(jsonPath("$.resolvedBy").value(manager.staff().id().toString()));
        manager.browser().post("/api/v1/admin/order-exceptions/" + id + "/resolution", "{\"resolution\":\"again\"}")
            .andExpect(status().isConflict());
        manager.browser().get("/api/v1/admin/order-exceptions?state=RESOLVED&orderReference=" + o.reference())
            .andExpect(jsonPath("$.items.length()").value(1));
        manager.browser().post("/api/v1/admin/order-exceptions/" + UUID.randomUUID() + "/resolution",
            "{\"resolution\":\"x\"}").andExpect(status().isNotFound());
    }

    @Test
    void deliveryPartiesAreValidatedAndNeverDeleted() throws Exception {
        manager.browser().post(PARTIES, "{\"name\":\"\",\"kind\":\"OWN_STAFF\"}").andExpect(status().isBadRequest());
        manager.browser().post(PARTIES, "{\"name\":\"A\",\"kind\":\"DRONE\"}").andExpect(status().isBadRequest());
        manager.browser().post(PARTIES, "{\"name\":\"A\",\"kind\":\"OWN_STAFF\",\"contactPhone\":\"123\"}")
            .andExpect(status().isBadRequest());
        String name = "Express " + UUID.randomUUID().toString().substring(0, 8);
        String id = CatalogFixture.id(manager.browser().post(PARTIES,
            "{\"name\":\"%s\",\"kind\":\"THIRD_PARTY\",\"contactPhone\":\"012 345 679\"}".formatted(name))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.contactPhone").value("+85512345679"))
            .andReturn().getResponse().getContentAsString());
        manager.browser().post(PARTIES, "{\"name\":\"%s\",\"kind\":\"OWN_STAFF\"}".formatted(name.toUpperCase()))
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("DELIVERY_PARTY_EXISTS"));
        manager.browser().put(PARTIES + "/" + id, "\"v9\"", "{\"name\":\"%s\",\"kind\":\"OWN_STAFF\",\"active\":true}"
            .formatted(name)).andExpect(status().isPreconditionFailed());
        manager.browser().get(PARTIES + "?active=true").andExpect(status().isOk())
            .andExpect(jsonPath("$.items[?(@.id=='%s')]".formatted(id)).exists());
        manager.browser().get(PARTIES + "/" + id + "/report").andExpect(status().isOk())
            .andExpect(jsonPath("$.attempts").value(0));
        assertThatThrownBy(() -> jdbc.sql("delete from delivery_party where id = :id").param("id", UUID.fromString(id))
            .update()).isInstanceOf(DataAccessException.class);
    }

    @Test
    void fulfillmentHistoryCannotBeRewrittenByTheApplication() throws Exception {
        Order o = ready(2, 1);
        manager.browser().postWithIfMatch(PICKUPS + "/" + o.fulfillmentId() + "/reminders", etag(o.fulfillmentId()),
            null).andExpect(status().isOk());
        assertThatThrownBy(() -> jdbc.sql("delete from fulfillment where id = :f").param("f", o.fulfillmentId())
            .update()).isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.sql("update pickup_follow_up set note = 'x' where fulfillment_id = :f")
            .param("f", o.fulfillmentId()).update()).isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.sql("delete from pickup_authorization where fulfillment_id = :f")
            .param("f", o.fulfillmentId()).update()).isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.sql("update order_pickup_location set name = '{}' where order_id = :o")
            .param("o", o.orderId()).update()).isInstanceOf(DataAccessException.class);
        // Database constraints hold even if application checks were bypassed.
        assertThatThrownBy(() -> jdbc.sql("""
                update fulfillment_line set prepared_quantity = quantity + 1 where fulfillment_id = :f""")
            .param("f", o.fulfillmentId()).update()).isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.sql("update fulfillment set state = 'COLLECTED' where id = :f")
            .param("f", o.fulfillmentId()).update()).isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.sql("update fulfillment set state = 'DELIVERED' where id = :f")
            .param("f", o.fulfillmentId()).update()).isInstanceOf(DataAccessException.class);
    }

    // ---- concurrency helper -------------------------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    <T> List<T> race(List<? extends Callable<?>> tasks) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(tasks.size());
        try {
            CountDownLatch start = new CountDownLatch(1);
            List<Future<Object>> futures = new ArrayList<>();
            for (Callable<?> task : tasks) {
                futures.add(pool.submit(() -> {
                    start.await();
                    return task.call();
                }));
            }
            start.countDown();
            List<T> results = new ArrayList<>();
            for (Future<Object> future : futures) {
                results.add((T) future.get());
            }
            return results;
        } finally {
            pool.shutdownNow();
        }
    }

    @SuppressWarnings("unused")
    private static InventoryReservations.Actor staff(UUID id) {
        return new InventoryReservations.Actor(ActorType.STAFF, id);
    }
}
