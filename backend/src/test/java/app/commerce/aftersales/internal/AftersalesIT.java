package app.commerce.aftersales.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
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
import app.commerce.aftersales.AfterSalesEvent;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/**
 * Task 18A: cancellation, failed-delivery recovery, returns, and inspection through the real HTTP API against
 * PostgreSQL. Owner decisions of 2026-12-08: a paid order is not cancelled until refunds exist; the Order Manager
 * decides returns; no return period applies (UBD-20); guests do not request (UBD-25).
 */
@RecordApplicationEvents
class AftersalesIT extends PostgresIntegrationTest {

    static final String CART = "/api/v1/store/cart";
    static final String ORDERS = "/api/v1/store/orders";
    static final String ADMIN = "/api/v1/admin";
    static final String FULFILLMENTS = ADMIN + "/fulfillments";
    static final String PICKUPS = ADMIN + "/pickups";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    @Autowired
    ApplicationEvents events;

    @Autowired
    java.time.Clock clock;

    StaffLogin.Signed admin;
    StaffLogin.Signed stock;
    StaffLogin.Signed manager;
    StaffLogin.Signed support;
    CatalogFixture catalog;
    String province;

    @BeforeEach
    void setUp() throws Exception {
        // Task 19A: returns are refused until the owner sets a return period; these tests use 30 days.
        returnPeriod("30");
        jdbc.sql("""
                insert into inventory_location (code, name)
                select 'MAIN-STORE', 'Main store' where not exists (select 1 from inventory_location where is_active)""")
            .update();
        admin = StaffLogin.signedIn(mvc, accounts, "ADMINISTRATOR");
        stock = StaffLogin.signedIn(mvc, accounts, "INVENTORY_MANAGER");
        manager = StaffLogin.signedIn(mvc, accounts, "ORDER_MANAGER");
        support = StaffLogin.signedIn(mvc, accounts, "CUSTOMER_SUPPORT");
        catalog = new CatalogFixture(admin.browser());
        province = "Province " + UUID.randomUUID().toString().substring(0, 8);
        admin.browser().post(ADMIN + "/service-areas", """
                {"code":"AREA_%s","name":{"km":"តំបន់","en":"Area"},"definition":{"provinces":["%s"]},"active":true}"""
            .formatted(UUID.randomUUID().toString().substring(0, 8).toUpperCase(), province))
            .andExpect(status().isCreated());
        if (jdbc.sql("select count(*) from pickup_location where is_active").query(Long.class).single() == 0) {
            admin.browser().post(ADMIN + "/pickup-locations", """
                    {"name":{"km":"ហាង","en":"Shop"},"address":{"km":"ភ្នំពេញ","en":"Phnom Penh"},"active":true}""")
                .andExpect(status().isCreated());
        }
    }

    // ---- fixtures ----------------------------------------------------------------------------------------------

    /** Sets the return period setting; null leaves it unset (SQL NULL, as after installation). */
    void returnPeriod(String days) {
        jdbc.sql("update business_setting set value = cast(cast(:v as text) as jsonb) where setting_key = 'returns.period_days'")
            .param("v", days).update();
    }

    record Order(String reference, UUID orderId, UUID fulfillmentId, String sku, Browser buyer, UUID lineId) {
    }

    static String key() {
        return "key-" + UUID.randomUUID();
    }

    String product(int units) throws Exception {
        String sku = catalog.published().skuId();
        String body = stock.browser().perform(MockMvcRequestBuilders.post(ADMIN + "/goods-receipts")
            .header("Idempotency-Key", key()).contentType("application/json").content("""
                    {"sourceDescription":"Supplier","lines":[{"skuId":"%s","statedQuantity":%d,"countedQuantity":%d,
                     "damagedQuantity":0}]}""".formatted(sku, units, units)))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        stock.browser().postWithIfMatch(ADMIN + "/goods-receipts/" + CatalogFixture.id(body) + "/confirmation",
            "\"v0\"", null).andExpect(status().isOk());
        return sku;
    }

    Browser customer() throws Exception {
        TestAccounts.Customer c = accounts.customer();
        Browser b = Browser.storefront(mvc);
        b.post("/api/v1/store/auth/sessions", StaffLogin.credentials(c.email(), TestAccounts.PASSWORD))
            .andExpect(status().is2xxSuccessful());
        return b;
    }

    /** A placed order of a signed-in customer: {@code quantity} units (12.50 each) of a SKU with {@code units}. */
    Order placed(String method, int units, int quantity) throws Exception {
        String sku = product(units);
        Browser b = customer();
        b.post(CART + "/items", "{\"skuId\":\"%s\",\"quantity\":%d}".formatted(sku, quantity))
            .andExpect(status().isOk());
        String total = new BigDecimal("12.50").multiply(BigDecimal.valueOf(quantity)).toPlainString();
        String fulfillment = "PICKUP".equals(method) ? "{\"method\":\"PICKUP\"}" : """
                {"method":"DELIVERY","address":{"recipientName":"Sok Dara","recipientPhone":"012345678",
                 "addressLine":"House 12, Street 271","province":"%s"}}""".formatted(province);
        String cart = JsonPath.read(b.get(CART).andReturn().getResponse().getContentAsString(), "$.id");
        String reference = JsonPath.read(b.perform(MockMvcRequestBuilders.post(ORDERS).header("Idempotency-Key", key())
            .contentType("application/json").content("""
                    {"cartId":"%s","expectedTotal":{"amount":"%s","currency":"USD"},
                     "contact":{"name":"Sok Dara","phone":"012 345 678"},"fulfillment":%s,
                     "paymentMethod":"%s","locale":"en"}""".formatted(cart, total, fulfillment,
                    "PICKUP".equals(method) ? "PAY_AT_PICKUP" : "CASH_ON_DELIVERY")))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.reference");
        UUID orderId = jdbc.sql("select id from customer_order where order_reference = :r")
            .param("r", reference.replace("-", "")).query(UUID.class).single();
        UUID line = jdbc.sql("select id from order_line where order_id = :o").param("o", orderId).query(UUID.class)
            .single();
        return new Order(reference, orderId, null, sku, b, line);
    }

    Order confirmed(String method, int units, int quantity) throws Exception {
        Order o = placed(method, units, quantity);
        String etag = manager.browser().get(ADMIN + "/orders/" + o.reference()).andReturn().getResponse()
            .getHeader("ETag");
        manager.browser().postWithIfMatch(ADMIN + "/orders/" + o.reference() + "/confirmation", etag, null)
            .andExpect(status().isOk());
        UUID f = jdbc.sql("select id from fulfillment where order_id = :o").param("o", o.orderId()).query(UUID.class)
            .single();
        return new Order(o.reference(), o.orderId(), f, o.sku(), o.buyer(), o.lineId());
    }

    String etag(UUID f) throws Exception {
        return manager.browser().get(FULFILLMENTS + "/" + f).andExpect(status().isOk()).andReturn().getResponse()
            .getHeader("ETag");
    }

    ResultActions act(UUID f, String action, String json) throws Exception {
        return manager.browser().postWithIfMatch(FULFILLMENTS + "/" + f + "/" + action, etag(f), json);
    }

    void prepareAll(Order o) throws Exception {
        int quantity = jdbc.sql("select quantity from fulfillment_line where order_line_id = :l")
            .param("l", o.lineId()).query(Integer.class).single();
        manager.browser().put(FULFILLMENTS + "/" + o.fulfillmentId() + "/lines/" + o.lineId(), etag(o.fulfillmentId()),
            "{\"preparedQuantity\":%d}".formatted(quantity)).andExpect(status().isOk());
    }

    Order assigned(int units, int quantity) throws Exception {
        Order o = confirmed("DELIVERY", units, quantity);
        prepareAll(o);
        act(o.fulfillmentId(), "preparation", null).andExpect(status().isOk());
        String party = CatalogFixture.id(manager.browser().post(ADMIN + "/delivery-parties", """
                {"name":"Rider %s","kind":"OWN_STAFF"}""".formatted(UUID.randomUUID().toString().substring(0, 8)))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
        act(o.fulfillmentId(), "assignment", "{\"deliveryPartyId\":\"%s\"}".formatted(party))
            .andExpect(status().isOk());
        return o;
    }

    Order failed(int units, int quantity) throws Exception {
        Order o = assigned(units, quantity);
        act(o.fulfillmentId(), "dispatch", null).andExpect(status().isOk());
        act(o.fulfillmentId(), "delivery-outcome", "{\"outcome\":\"FAILED\",\"failureReason\":\"Nobody home\"}")
            .andExpect(status().isOk());
        return o;
    }

    Order delivered(int units, int quantity) throws Exception {
        Order o = assigned(units, quantity);
        act(o.fulfillmentId(), "dispatch", null).andExpect(status().isOk());
        pay(o, new BigDecimal("12.50").multiply(BigDecimal.valueOf(quantity)).toPlainString())
            .andExpect(status().isOk());
        act(o.fulfillmentId(), "delivery-outcome", "{\"outcome\":\"DELIVERED\"}").andExpect(status().isOk());
        return o;
    }

    Order ready(int units, int quantity) throws Exception {
        Order o = confirmed("PICKUP", units, quantity);
        prepareAll(o);
        act(o.fulfillmentId(), "ready", null).andExpect(status().isOk());
        return o;
    }

    ResultActions pay(Order o, String amount) throws Exception {
        return manager.browser().perform(MockMvcRequestBuilders
            .post(ADMIN + "/orders/" + o.reference() + "/offline-payments").header("Idempotency-Key", key())
            .contentType("application/json")
            .content("{\"amount\":{\"amount\":\"%s\",\"currency\":\"USD\"}}".formatted(amount)));
    }

    static ResultActions postWithKey(Browser b, String path, String key, String json) throws Exception {
        var builder = MockMvcRequestBuilders.post(path).contentType("application/json")
            .content(json == null ? "{}" : json);
        if (key != null) {
            builder.header("Idempotency-Key", key);
        }
        return b.perform(builder);
    }

    ResultActions requestCancellation(Order o, String key, String reason) throws Exception {
        return postWithKey(o.buyer(), ORDERS + "/" + o.reference() + "/cancellation-requests", key,
                reason == null ? "{}" : "{\"reason\":\"%s\"}".formatted(reason));
    }

    String pendingRequest(Order o) {
        return jdbc.sql("select id from cancellation_request where order_id = :o and state = 'REQUESTED'")
            .param("o", o.orderId()).query(UUID.class).single().toString();
    }

    ResultActions decide(StaffLogin.Signed who, String requestId, String decision, String reason) throws Exception {
        return who.browser().post(ADMIN + "/cancellation-requests/" + requestId + "/decision",
            reason == null ? "{\"decision\":\"%s\"}".formatted(decision)
                    : "{\"decision\":\"%s\",\"reason\":\"%s\"}".formatted(decision, reason));
    }

    ResultActions staffCancel(StaffLogin.Signed who, Order o, String source, String reason) throws Exception {
        return postWithKey(who.browser(), ADMIN + "/orders/" + o.reference() + "/cancellation", key(),
            "{\"source\":\"%s\",\"reason\":\"%s\"}".formatted(source, reason));
    }

    int balance(String sku, String column) {
        return jdbc.sql("select " + column + " from inventory_balance where sku_id = :s")
            .param("s", UUID.fromString(sku)).query(Integer.class).single();
    }

    List<String> reservationStates(UUID orderId) {
        return jdbc.sql("select state from inventory_reservation where order_id = :o").param("o", orderId)
            .query(String.class).list();
    }

    String orderState(UUID orderId) {
        return jdbc.sql("select state from customer_order where id = :o").param("o", orderId).query(String.class)
            .single();
    }

    String paymentState(UUID orderId) {
        return jdbc.sql("select state from order_payment where order_id = :o").param("o", orderId)
            .query(String.class).single();
    }

    String fulfillmentState(UUID f) {
        return jdbc.sql("select state from fulfillment where id = :f").param("f", f).query(String.class).single();
    }

    long movements(UUID orderId, String type) {
        return jdbc.sql("""
                select count(*) from inventory_movement m join inventory_reservation r on r.id = m.reference_id
                where r.order_id = :o and m.movement_type = :t""").param("o", orderId).param("t", type)
            .query(Long.class).single();
    }

    void ledgerConsistent() throws Exception {
        stock.browser().get(ADMIN + "/inventory/ledger-check").andExpect(status().isOk())
            .andExpect(jsonPath("$.consistent").value(true));
    }

    StaffLogin.Signed staffWith(String... permissions) throws Exception {
        TestAccounts.Staff staff = accounts.staff();
        accounts.assignRole(staff.id(), accounts.role(permissions));
        byte[] secret = accounts.enrollSecondFactor(staff.id());
        return new StaffLogin.Signed(staff, secret, StaffLogin.full(mvc, accounts, staff, secret));
    }

    // ---- 1. customer cancellation before handover ---------------------------------------------------------------

    @Test
    void aCustomerRequestChangesNothingUntilStaffApproveAndThenReleasesTheReservationOnce() throws Exception {
        Order o = confirmed("DELIVERY", 3, 2);
        assertThat(balance(o.sku(), "reserved")).isEqualTo(2);
        requestCancellation(o, null, "Changed my mind").andExpect(status().isPreconditionRequired());
        String key = key();
        String id = JsonPath.read(requestCancellation(o, key, "Changed my mind").andExpect(status().isCreated())
            .andExpect(jsonPath("$.state").value("REQUESTED")).andReturn().getResponse().getContentAsString(), "$.id");
        // A replay returns the same request; a second request is refused (one open request per order).
        requestCancellation(o, key, "Changed my mind").andExpect(status().isCreated())
            .andExpect(header().string("Idempotent-Replayed", "true")).andExpect(jsonPath("$.id").value(id));
        requestCancellation(o, key(), "Again").andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("CANCELLATION_REQUEST_EXISTS"));
        // FR-RET-002: nothing changed.
        assertThat(orderState(o.orderId())).isEqualTo("CONFIRMED");
        assertThat(reservationStates(o.orderId())).containsOnly("ACTIVE");
        assertThat(balance(o.sku(), "reserved")).isEqualTo(2);
        assertThat(paymentState(o.orderId())).isEqualTo("AWAITING_PAYMENT");
        assertThat(fulfillmentState(o.fulfillmentId())).isEqualTo("AWAITING_PREPARATION");
        // The staff queue shows it as executable.
        manager.browser().get(ADMIN + "/cancellation-requests").andExpect(status().isOk())
            .andExpect(jsonPath("$.items[?(@.id=='%s')].eligibility.executable".formatted(id)).value(true));
        // A decision needs a reason (AC-CAN-005) and a known decision.
        decide(manager, id, "APPROVE", null).andExpect(status().isBadRequest());
        decide(manager, id, "MAYBE", "x").andExpect(status().isBadRequest());
        decide(manager, id, "APPROVE", "Customer request before preparation").andExpect(status().isOk())
            .andExpect(jsonPath("$.state").value("APPROVED"))
            .andExpect(jsonPath("$.effect").value("RESERVATIONS_RELEASED"))
            .andExpect(jsonPath("$.decidedBy").value(manager.staff().id().toString()));
        assertThat(orderState(o.orderId())).isEqualTo("CANCELLED");
        assertThat(fulfillmentState(o.fulfillmentId())).isEqualTo("CANCELLED");
        assertThat(paymentState(o.orderId())).isEqualTo("NOT_REQUIRED");
        assertThat(reservationStates(o.orderId())).containsOnly("RELEASED");
        assertThat(balance(o.sku(), "reserved")).isZero();
        assertThat(balance(o.sku(), "sellable")).as("nothing was deducted, so nothing is restored").isEqualTo(3);
        assertThat(movements(o.orderId(), "RELEASE")).isEqualTo(1);
        // Decided once: a second decision is refused and changes nothing.
        decide(manager, id, "APPROVE", "again").andExpect(status().isConflict());
        assertThat(movements(o.orderId(), "RELEASE")).isEqualTo(1);
        List<String> history = jdbc.sql("""
                select lifecycle || ':' || coalesce(from_state, '') || '>' || to_state from order_lifecycle_event
                where order_id = :o and occurred_at >= (select created_at from cancellation_request where id = :r)
                order by occurred_at, id""")
            .param("o", o.orderId()).param("r", UUID.fromString(id)).query(String.class).list();
        assertThat(history).contains("FULFILLMENT:AWAITING_PREPARATION>CANCELLED", "RESERVATION:ACTIVE>RELEASED",
                "PAYMENT:AWAITING_PAYMENT>NOT_REQUIRED", "ORDER:CONFIRMED>CANCELLED");
        assertThat(accounts.auditActions(UUID.fromString(id))).contains("CANCELLATION_REQUESTED",
                "CANCELLATION_APPROVED");
        assertThat(accounts.auditActions(o.orderId())).contains("ORDER_CANCELLED", "INVENTORY_RESERVATION_RELEASED");
        // The customer sees the outcome without staff identities.
        o.buyer().get(ORDERS + "/" + o.reference() + "/after-sales").andExpect(status().isOk())
            .andExpect(jsonPath("$.cancellationRequests[0].state").value("APPROVED"))
            .andExpect(jsonPath("$.cancellationRequests[0].decidedBy").doesNotExist());
        // A cancelled order cannot be cancelled again.
        staffCancel(manager, o, "STAFF_DECISION", "again").andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("CANCELLATION_NOT_ALLOWED"));
        ledgerConsistent();
    }

    @Test
    void aRejectedRequestLeavesTheOrderAndStockUnchanged() throws Exception {
        Order o = confirmed("DELIVERY", 2, 1);
        requestCancellation(o, key(), null).andExpect(status().isCreated());
        String id = pendingRequest(o);
        decide(manager, id, "REJECT", "Already being packed").andExpect(status().isOk())
            .andExpect(jsonPath("$.state").value("REJECTED"));
        assertThat(orderState(o.orderId())).isEqualTo("CONFIRMED");
        assertThat(reservationStates(o.orderId())).containsOnly("ACTIVE");
        assertThat(movements(o.orderId(), "RELEASE")).isZero();
        // A new request is possible after a rejection.
        requestCancellation(o, key(), "Please reconsider").andExpect(status().isCreated());
    }

    // ---- 2. no cancellation after handover ----------------------------------------------------------------------

    @Test
    void aRequestAfterDispatchIsRefusedWithTheReturnRouteAndAPendingOneCannotBeApproved() throws Exception {
        Order o = assigned(3, 1);
        requestCancellation(o, key(), "Too slow").andExpect(status().isCreated());
        String id = pendingRequest(o);
        act(o.fulfillmentId(), "dispatch", null).andExpect(status().isOk());
        // The pending request is shown as blocked and its approval is refused; nothing changes.
        manager.browser().get(ADMIN + "/cancellation-requests/" + id).andExpect(status().isOk())
            .andExpect(jsonPath("$.eligibility.executable").value(false))
            .andExpect(jsonPath("$.eligibility.blockedBy").value("ORDER_HANDED_OVER"));
        decide(manager, id, "APPROVE", "Customer asked").andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("ORDER_HANDED_OVER"))
            .andExpect(jsonPath("$.returnRoute").value(true));
        assertThat(orderState(o.orderId())).isEqualTo("IN_FULFILLMENT");
        assertThat(fulfillmentState(o.fulfillmentId())).isEqualTo("OUT_FOR_DELIVERY");
        assertThat(reservationStates(o.orderId())).containsOnly("CONSUMED");
        decide(manager, id, "REJECT", "Already dispatched; return after delivery").andExpect(status().isOk());
        // A new request is refused outright (FR-RET-003).
        requestCancellation(o, key(), "Again").andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("ORDER_HANDED_OVER"));
        // Staff cannot cancel on their own decision either.
        staffCancel(manager, o, "STAFF_DECISION", "x").andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("CANCELLATION_SOURCE_MISMATCH"));
        ledgerConsistent();
    }

    // ---- 3. pickup cancellation invalidates the code ------------------------------------------------------------

    @Test
    void cancellingAReadyPickupOrderInvalidatesItsCodeAndReleasesTheReservation() throws Exception {
        Order o = ready(2, 1);
        String code = JsonPath.read(o.buyer().get(ORDERS + "/" + o.reference() + "/pickup-code")
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString(), "$.code");
        requestCancellation(o, key(), null).andExpect(status().isCreated());
        decide(manager, pendingRequest(o), "APPROVE", "Customer request").andExpect(status().isOk());
        assertThat(fulfillmentState(o.fulfillmentId())).isEqualTo("CANCELLED");
        assertThat(reservationStates(o.orderId())).containsOnly("RELEASED");
        assertThat(jdbc.sql("select invalidated_at is not null from pickup_authorization where fulfillment_id = :f")
            .param("f", o.fulfillmentId()).query(Boolean.class).single()).isTrue();
        o.buyer().get(ORDERS + "/" + o.reference() + "/pickup-code")
            .andExpect(result -> assertThat(result.getResponse().getStatus()).isNotEqualTo(200));
        manager.browser().post(PICKUPS + "/code-verifications", "{\"code\":\"%s\"}".formatted(code))
            .andExpect(result -> assertThat(result.getResponse().getStatus()).isNotEqualTo(200));
        ledgerConsistent();
    }

    // ---- 4. staff cancellation paths ----------------------------------------------------------------------------

    @Test
    void staffCancelAPlacedOrderOnTheirOwnDecision() throws Exception {
        Order o = placed("DELIVERY", 2, 1);
        staffCancel(manager, o, "BOGUS", "x").andExpect(status().isBadRequest());
        postWithKey(manager.browser(), ADMIN + "/orders/" + o.reference() + "/cancellation", key(),
            "{\"source\":\"STAFF_DECISION\"}").andExpect(status().isBadRequest());
        staffCancel(manager, o, "FAILED_DELIVERY", "x").andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("CANCELLATION_SOURCE_MISMATCH"));
        staffCancel(manager, o, "STAFF_DECISION", "Duplicate order by phone").andExpect(status().isCreated())
            .andExpect(jsonPath("$.state").value("APPROVED")).andExpect(jsonPath("$.source").value("STAFF_DECISION"))
            .andExpect(jsonPath("$.requestedByType").value("STAFF"));
        assertThat(orderState(o.orderId())).isEqualTo("CANCELLED");
        assertThat(reservationStates(o.orderId())).containsOnly("RELEASED");
        assertThat(balance(o.sku(), "reserved")).isZero();
        ledgerConsistent();
    }

    @Test
    void anUncollectedPickupIsCancelledAfterReviewAndItsOpenRequestIsApprovedByIt() throws Exception {
        Order o = ready(2, 1);
        manager.browser().postWithIfMatch(PICKUPS + "/" + o.fulfillmentId() + "/reminders", etag(o.fulfillmentId()),
            null).andExpect(status().isOk());
        requestCancellation(o, key(), "Cannot come").andExpect(status().isCreated());
        String open = pendingRequest(o);
        staffCancel(manager, o, "STAFF_DECISION", "x").andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("CANCELLATION_SOURCE_MISMATCH"));
        staffCancel(manager, o, "UNCOLLECTED_PICKUP", "Not collected after reminders").andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(open)).andExpect(jsonPath("$.state").value("APPROVED"));
        assertThat(fulfillmentState(o.fulfillmentId())).isEqualTo("RETURNED_TO_STOCK");
        assertThat(jdbc.sql("""
                select decision from pickup_follow_up where fulfillment_id = :f and kind = 'REVIEW'""")
            .param("f", o.fulfillmentId()).query(String.class).single()).isEqualTo("CANCEL_ORDER");
        assertThat(jdbc.sql("select end_reason from inventory_reservation where order_id = :o")
            .param("o", o.orderId()).query(String.class).single()).isEqualTo("UNCOLLECTED_CANCELLED");
        assertThat(jdbc.sql("select count(*) from cancellation_request where order_id = :o")
            .param("o", o.orderId()).query(Long.class).single()).as("no second record").isEqualTo(1);
        ledgerConsistent();
    }

    @Test
    void aPaidOrderIsNotCancelledUntilRefundsExist() throws Exception {
        Order o = ready(2, 1);
        pay(o, "12.50").andExpect(status().isOk());
        requestCancellation(o, key(), null).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("PAYMENT_RECORDED_REFUND_REQUIRED"));
        staffCancel(manager, o, "STAFF_DECISION", "Customer asked at the counter").andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("PAYMENT_RECORDED_REFUND_REQUIRED"));
        assertThat(orderState(o.orderId())).isEqualTo("IN_FULFILLMENT");
        assertThat(paymentState(o.orderId())).isEqualTo("PAID");
        assertThat(reservationStates(o.orderId())).containsOnly("ACTIVE");
        assertThat(jdbc.sql("select count(*) from cancellation_request where order_id = :o")
            .param("o", o.orderId()).query(Long.class).single()).isZero();
    }

    // ---- 5. failed delivery: cancellation, recovery, inspection -------------------------------------------------

    @Test
    void aCancelledFailedDeliveryIsRecoveredInPartsAndRestoredOnlyByInspection() throws Exception {
        Order o = failed(4, 2);
        assertThat(balance(o.sku(), "sellable")).isEqualTo(2);
        staffCancel(manager, o, "UNCOLLECTED_PICKUP", "x").andExpect(status().isConflict());
        staffCancel(manager, o, "FAILED_DELIVERY", "Customer refused the order").andExpect(status().isCreated())
            .andExpect(jsonPath("$.effect").value("AWAITING_GOODS_RETURN"));
        // The goods are with the delivery party: nothing is released or restored (FR-RET-005, AC-DLV-006).
        assertThat(orderState(o.orderId())).isEqualTo("CANCELLED");
        assertThat(fulfillmentState(o.fulfillmentId())).isEqualTo("FAILED");
        assertThat(reservationStates(o.orderId())).containsOnly("CONSUMED");
        assertThat(balance(o.sku(), "sellable")).isEqualTo(2);
        assertThat(jdbc.sql("select review_decision from delivery_attempt where fulfillment_id = :f")
            .param("f", o.fulfillmentId()).query(String.class).single()).isEqualTo("CANCELLED");
        act(o.fulfillmentId(), "reschedule", null).andExpect(status().isConflict());
        stock.browser().get(ADMIN + "/returned-goods/expected").andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.orderReference=='%s')].status".formatted(o.reference()))
                .value("AWAITING_RECOVERY"));
        manager.browser().get(ADMIN + "/orders/" + o.reference() + "/after-sales").andExpect(status().isOk())
            .andExpect(jsonPath("$.recovery.status").value("AWAITING_RECOVERY"));
        // Receipt: first part of the package. Not sellable yet.
        String receipt = """
                {"orderReference":"%s","lines":[{"orderLineId":"%s","quantity":%d}]}""";
        postWithKey(stock.browser(), ADMIN + "/returned-goods", key(), receipt.formatted(o.reference(), o.lineId(), 3))
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("QUANTITY_EXCEEDS_RETURNABLE"));
        String first = JsonPath.read(postWithKey(stock.browser(), ADMIN + "/returned-goods", key(),
            receipt.formatted(o.reference(), o.lineId(), 1)).andExpect(status().isCreated())
            .andExpect(jsonPath("$[0].status").value("AWAITING_INSPECTION")).andReturn().getResponse()
            .getContentAsString(), "$[0].id");
        assertThat(fulfillmentState(o.fulfillmentId())).isEqualTo("RETURNED_TO_BUSINESS");
        assertThat(balance(o.sku(), "returned_pending")).isEqualTo(1);
        assertThat(balance(o.sku(), "sellable")).isEqualTo(2);
        manager.browser().get(ADMIN + "/orders/" + o.reference() + "/after-sales")
            .andExpect(jsonPath("$.recovery.status").value("AWAITING_INSPECTION"));
        // Second part, then nothing more can come back.
        String secondJson = postWithKey(stock.browser(), ADMIN + "/returned-goods", key(),
            receipt.formatted(o.reference(), o.lineId(), 1)).andExpect(status().isCreated()).andReturn().getResponse()
            .getContentAsString();
        String second = JsonPath.<List<String>>read(secondJson, "$[*].id").stream().filter(id -> !id.equals(first))
            .findFirst().orElseThrow();
        postWithKey(stock.browser(), ADMIN + "/returned-goods", key(), receipt.formatted(o.reference(), o.lineId(), 1))
            .andExpect(status().isConflict());
        assertThat(balance(o.sku(), "returned_pending")).isEqualTo(2);
        // Inspection: every unit classified once, with a note.
        stock.browser().post(ADMIN + "/returned-goods/" + first + "/inspection",
            "{\"sellableQuantity\":1,\"damagedQuantity\":1,\"conditionNote\":\"x\"}").andExpect(status().isBadRequest());
        stock.browser().post(ADMIN + "/returned-goods/" + first + "/inspection",
            "{\"sellableQuantity\":1,\"damagedQuantity\":0}").andExpect(status().isBadRequest());
        stock.browser().post(ADMIN + "/returned-goods/" + first + "/inspection",
            "{\"sellableQuantity\":1,\"damagedQuantity\":0,\"conditionNote\":\"Box intact\"}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("INSPECTED"));
        stock.browser().post(ADMIN + "/returned-goods/" + first + "/inspection",
            "{\"sellableQuantity\":1,\"damagedQuantity\":0,\"conditionNote\":\"Again\"}")
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("ALREADY_INSPECTED"));
        stock.browser().post(ADMIN + "/returned-goods/" + second + "/inspection",
            "{\"sellableQuantity\":0,\"damagedQuantity\":1,\"conditionNote\":\"Crushed\"}").andExpect(status().isOk());
        assertThat(balance(o.sku(), "sellable")).isEqualTo(3);
        assertThat(balance(o.sku(), "damaged")).isEqualTo(1);
        assertThat(balance(o.sku(), "returned_pending")).isZero();
        manager.browser().get(ADMIN + "/orders/" + o.reference() + "/after-sales")
            .andExpect(jsonPath("$.recovery.status").value("INSPECTED"))
            .andExpect(jsonPath("$.recovery.sellableUnits").value(1))
            .andExpect(jsonPath("$.recovery.damagedUnits").value(1));
        assertThat(jdbc.sql("""
                select count(*) from inventory_movement where reference_type = 'RETURNED_GOODS'
                and reference_id in (:a, :b)""").param("a", UUID.fromString(first)).param("b", UUID.fromString(second))
            .query(Long.class).single()).as("two receipts, two classifications").isEqualTo(4);
        ledgerConsistent();
    }

    @Test
    void goodsAreReceivedOnlyForACancelledFailedDelivery() throws Exception {
        Order o = failed(2, 1);
        postWithKey(stock.browser(), ADMIN + "/returned-goods", key(), """
                {"orderReference":"%s","lines":[{"orderLineId":"%s","quantity":1}]}"""
            .formatted(o.reference(), o.lineId())).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("RECOVERY_NOT_EXPECTED"));
        assertThat(balance(o.sku(), "returned_pending")).isZero();
    }

    // ---- 6. concurrency -----------------------------------------------------------------------------------------

    @Test
    void cancellationAndDispatchOfTheSameOrderNeverBothSucceed() throws Exception {
        Order o = assigned(2, 1);
        requestCancellation(o, key(), null).andExpect(status().isCreated());
        String id = pendingRequest(o);
        StaffLogin.Signed other = StaffLogin.signedIn(mvc, accounts, "ORDER_MANAGER");
        String etag = etag(o.fulfillmentId());
        List<Integer> statuses = race(List.of(
                () -> manager.browser().postWithIfMatch(FULFILLMENTS + "/" + o.fulfillmentId() + "/dispatch", etag,
                        null).andReturn().getResponse().getStatus(),
                () -> decide(other, id, "APPROVE", "Customer request").andReturn().getResponse().getStatus()));
        // Exactly one wins. The loser is refused and changes nothing: 409 for a refused approval; 409, or 412 because
        // the cancellation changed the fulfillment version the dispatch request was based on, for a refused dispatch.
        assertThat(statuses).containsOnlyOnce(200);
        assertThat(statuses).anySatisfy(s -> assertThat(s).isIn(409, 412));
        if (orderState(o.orderId()).equals("CANCELLED")) {
            assertThat(reservationStates(o.orderId())).containsOnly("RELEASED");
            assertThat(fulfillmentState(o.fulfillmentId())).isEqualTo("CANCELLED");
            assertThat(balance(o.sku(), "sellable")).isEqualTo(2);
        } else {
            assertThat(reservationStates(o.orderId())).containsOnly("CONSUMED");
            assertThat(fulfillmentState(o.fulfillmentId())).isEqualTo("OUT_FOR_DELIVERY");
            assertThat(balance(o.sku(), "sellable")).isEqualTo(1);
        }
        assertThat(balance(o.sku(), "reserved")).isZero();
        ledgerConsistent();
    }

    @Test
    void twoApprovalsOfTheSameRequestReleaseOnce() throws Exception {
        Order o = confirmed("DELIVERY", 2, 1);
        requestCancellation(o, key(), null).andExpect(status().isCreated());
        String id = pendingRequest(o);
        StaffLogin.Signed other = StaffLogin.signedIn(mvc, accounts, "ORDER_MANAGER");
        List<Integer> statuses = race(List.of(
                () -> decide(manager, id, "APPROVE", "First").andReturn().getResponse().getStatus(),
                () -> decide(other, id, "APPROVE", "Second").andReturn().getResponse().getStatus()));
        assertThat(statuses).containsExactlyInAnyOrder(200, 409);
        assertThat(movements(o.orderId(), "RELEASE")).isEqualTo(1);
        assertThat(balance(o.sku(), "reserved")).isZero();
        assertThat(jdbc.sql("select count(*) from notification where dedup_key = :k")
            .param("k", "ORDER_CANCELLED:" + o.orderId()).query(Long.class).single()).isLessThanOrEqualTo(1);
        ledgerConsistent();
    }

    @Test
    void twoInspectionsOfTheSameItemRestoreOnce() throws Exception {
        Order o = failed(2, 1);
        staffCancel(manager, o, "FAILED_DELIVERY", "Refused").andExpect(status().isCreated());
        String item = JsonPath.read(postWithKey(stock.browser(), ADMIN + "/returned-goods", key(), """
                {"orderReference":"%s","lines":[{"orderLineId":"%s","quantity":1}]}"""
            .formatted(o.reference(), o.lineId())).andExpect(status().isCreated()).andReturn().getResponse()
            .getContentAsString(), "$[0].id");
        StaffLogin.Signed other = StaffLogin.signedIn(mvc, accounts, "INVENTORY_MANAGER");
        String body = "{\"sellableQuantity\":1,\"damagedQuantity\":0,\"conditionNote\":\"Fine\"}";
        List<Integer> statuses = race(List.of(
                () -> stock.browser().post(ADMIN + "/returned-goods/" + item + "/inspection", body).andReturn()
                    .getResponse().getStatus(),
                () -> other.browser().post(ADMIN + "/returned-goods/" + item + "/inspection", body).andReturn()
                    .getResponse().getStatus()));
        assertThat(statuses).containsExactlyInAnyOrder(200, 409);
        assertThat(balance(o.sku(), "sellable")).isEqualTo(2);
        assertThat(jdbc.sql("""
                select count(*) from inventory_movement where reference_id = :i and movement_type = 'INSPECTED_SELLABLE'""")
            .param("i", UUID.fromString(item)).query(Long.class).single()).isEqualTo(1);
        ledgerConsistent();
    }

    // ---- 7. returns ---------------------------------------------------------------------------------------------

    ResultActions requestReturn(Order o, String key, int quantity) throws Exception {
        return postWithKey(o.buyer(), ORDERS + "/" + o.reference() + "/return-requests", key, """
                {"reason":"Wrong size","lines":[{"orderLineId":"%s","quantity":%d}]}""".formatted(o.lineId(), quantity));
    }

    @Test
    void aReturnIsRequestedDecidedReceivedAndInspectedWithoutAnyRefund() throws Exception {
        Order o = delivered(4, 2);
        int sellableBefore = balance(o.sku(), "sellable");
        requestReturn(o, key(), 3).andExpect(status().isUnprocessableContent())
            .andExpect(jsonPath("$.code").value("QUANTITY_EXCEEDS_RETURNABLE"))
            .andExpect(jsonPath("$.returnableQuantity").value(2));
        postWithKey(o.buyer(), ORDERS + "/" + o.reference() + "/return-requests", key(), """
                {"lines":[{"orderLineId":"%s","quantity":1}]}""".formatted(o.lineId())).andExpect(status().isBadRequest());
        String key = key();
        String id = JsonPath.read(requestReturn(o, key, 1).andExpect(status().isCreated())
            .andExpect(jsonPath("$.state").value("REQUESTED")).andReturn().getResponse().getContentAsString(), "$.id");
        requestReturn(o, key, 1).andExpect(header().string("Idempotent-Replayed", "true"))
            .andExpect(jsonPath("$.id").value(id));
        // One unit is still returnable; a third would exceed what was supplied.
        String secondId = JsonPath.read(requestReturn(o, key(), 1).andExpect(status().isCreated()).andReturn()
            .getResponse().getContentAsString(), "$.id");
        requestReturn(o, key(), 1).andExpect(status().isUnprocessableContent());
        // Decisions: the Order Manager decides; support and inventory do not.
        support.browser().post(ADMIN + "/returns/" + id + "/decision", "{\"decision\":\"APPROVE\",\"reason\":\"ok\"}")
            .andExpect(status().isForbidden());
        stock.browser().post(ADMIN + "/returns/" + id + "/decision", "{\"decision\":\"APPROVE\",\"reason\":\"ok\"}")
            .andExpect(status().isForbidden());
        manager.browser().post(ADMIN + "/returns/" + id + "/decision", "{\"decision\":\"APPROVE\"}")
            .andExpect(status().isBadRequest());
        manager.browser().post(ADMIN + "/returns/" + id + "/decision",
            "{\"decision\":\"APPROVE\",\"reason\":\"Unworn, in box\"}").andExpect(status().isOk())
            .andExpect(jsonPath("$.state").value("APPROVED"));
        // Approval alone changes no stock and no payment (AC-RET-004, FR-RET-011).
        assertThat(balance(o.sku(), "sellable")).isEqualTo(sellableBefore);
        assertThat(paymentState(o.orderId())).isEqualTo("PAID");
        assertThat(orderState(o.orderId())).isEqualTo("COMPLETED");
        // Rejecting the second request makes its unit returnable again.
        manager.browser().post(ADMIN + "/returns/" + secondId + "/decision",
            "{\"decision\":\"REJECT\",\"reason\":\"Worn\"}").andExpect(status().isOk());
        requestReturn(o, key(), 1).andExpect(status().isCreated());
        // Receipt: only by inventory staff, at most the requested quantity, idempotent.
        String receipt = "{\"lines\":[{\"orderLineId\":\"%s\",\"quantity\":%d}]}";
        postWithKey(manager.browser(), ADMIN + "/returns/" + id + "/goods-receipt", key(),
            receipt.formatted(o.lineId(), 1)).andExpect(status().isForbidden());
        postWithKey(stock.browser(), ADMIN + "/returns/" + id + "/goods-receipt", key(),
            receipt.formatted(o.lineId(), 2)).andExpect(status().isUnprocessableContent());
        postWithKey(stock.browser(), ADMIN + "/returns/" + id + "/goods-receipt", key(),
            receipt.formatted(o.lineId(), 0)).andExpect(status().isBadRequest());
        String receiptKey = key();
        String item = JsonPath.read(postWithKey(stock.browser(), ADMIN + "/returns/" + id + "/goods-receipt",
            receiptKey, receipt.formatted(o.lineId(), 1)).andExpect(status().isOk())
            .andExpect(jsonPath("$.state").value("GOODS_RECEIVED")).andReturn().getResponse().getContentAsString(),
            "$.lines[0].returnedGoodsItemId");
        postWithKey(stock.browser(), ADMIN + "/returns/" + id + "/goods-receipt", receiptKey,
            receipt.formatted(o.lineId(), 1)).andExpect(status().isOk());
        postWithKey(stock.browser(), ADMIN + "/returns/" + id + "/goods-receipt", key(),
            receipt.formatted(o.lineId(), 1)).andExpect(status().isConflict());
        assertThat(balance(o.sku(), "returned_pending")).isEqualTo(1);
        assertThat(balance(o.sku(), "sellable")).as("never sellable before inspection").isEqualTo(sellableBefore);
        stock.browser().post(ADMIN + "/returned-goods/" + item + "/inspection",
            "{\"sellableQuantity\":1,\"damagedQuantity\":0,\"conditionNote\":\"As new\"}").andExpect(status().isOk());
        manager.browser().get(ADMIN + "/returns/" + id).andExpect(status().isOk())
            .andExpect(jsonPath("$.state").value("ASSESSED"))
            .andExpect(jsonPath("$.lines[0].receivedQuantity").value(1));
        assertThat(balance(o.sku(), "sellable")).isEqualTo(sellableBefore + 1);
        assertThat(balance(o.sku(), "returned_pending")).isZero();
        assertThat(paymentState(o.orderId())).as("a return is not a refund").isEqualTo("PAID");
        List<String> history = jdbc.sql("""
                select coalesce(from_state, '') || '>' || to_state from order_lifecycle_event
                where order_id = :o and lifecycle = 'RETURN' order by occurred_at, id""")
            .param("o", o.orderId()).query(String.class).list();
        assertThat(history).contains(">REQUESTED", "REQUESTED>APPROVED", "APPROVED>GOODS_RECEIVED",
                "GOODS_RECEIVED>ASSESSED", "REQUESTED>REJECTED");
        // The customer sees each return and its stage (FR-RET-012).
        o.buyer().get(ORDERS + "/" + o.reference() + "/after-sales").andExpect(status().isOk())
            .andExpect(jsonPath("$.returns.length()").value(3))
            .andExpect(jsonPath("$.returns[0].state").value("ASSESSED"));
        ledgerConsistent();
    }

    @Test
    void returnsAreOnlyForTheOwnersCompletedOrders() throws Exception {
        Order open = confirmed("DELIVERY", 2, 1);
        requestReturn(open, key(), 1).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("RETURN_NOT_ALLOWED"));
        Order done = delivered(2, 1);
        Browser stranger = customer();
        postWithKey(stranger, ORDERS + "/" + done.reference() + "/return-requests", key(), """
                {"reason":"x","lines":[{"orderLineId":"%s","quantity":1}]}""".formatted(done.lineId()))
            .andExpect(status().isNotFound());
        postWithKey(stranger, ORDERS + "/" + done.reference() + "/cancellation-requests", key(), "{}")
            .andExpect(status().isNotFound());
        stranger.get(ORDERS + "/" + done.reference() + "/after-sales").andExpect(status().isNotFound());
        Browser guest = Browser.storefront(mvc);
        postWithKey(guest, ORDERS + "/" + done.reference() + "/return-requests", key(), "{}")
            .andExpect(result -> assertThat(result.getResponse().getStatus()).isIn(401, 403));
        postWithKey(done.buyer(), ORDERS + "/" + done.reference() + "/return-requests", key(), """
                {"reason":"x","lines":[{"orderLineId":"%s","quantity":1}]}""".formatted(UUID.randomUUID()))
            .andExpect(status().isBadRequest());
        // Support records a return on the customer's behalf.
        postWithKey(support.browser(), ADMIN + "/orders/" + done.reference() + "/return-requests", key(), """
                {"reason":"Customer phoned","lines":[{"orderLineId":"%s","quantity":1}]}""".formatted(done.lineId()))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.requestedByType").value("STAFF"));
    }

    @Test
    void concurrentReturnRequestsCannotClaimMoreThanWasSupplied() throws Exception {
        Order o = delivered(2, 1);
        Browser second = Browser.storefront(mvc);
        o.buyer().cookies().forEach(second::setCookie);
        List<Integer> statuses = race(List.of(
                () -> requestReturn(o, key(), 1).andReturn().getResponse().getStatus(),
                () -> requestReturn(new Order(o.reference(), o.orderId(), o.fulfillmentId(), o.sku(), second,
                        o.lineId()), key(), 1).andReturn().getResponse().getStatus()));
        assertThat(statuses).containsExactlyInAnyOrder(201, 422);
        assertThat(jdbc.sql("select count(*) from return_request where order_id = :o").param("o", o.orderId())
            .query(Long.class).single()).isEqualTo(1);
    }

    // ---- 8. permissions and integrity ---------------------------------------------------------------------------

    @Test
    void afterSalesOperationsNeedTheirPermissions() throws Exception {
        Order o = confirmed("DELIVERY", 3, 1);
        // Support requests on the customer's behalf but cannot decide.
        postWithKey(support.browser(), ADMIN + "/orders/" + o.reference() + "/cancellation-requests", key(), "{}")
            .andExpect(status().isBadRequest());
        String id = JsonPath.read(postWithKey(support.browser(), ADMIN + "/orders/" + o.reference()
            + "/cancellation-requests", key(), "{\"reason\":\"Customer phoned\"}").andExpect(status().isCreated())
            .andExpect(jsonPath("$.requestedByType").value("STAFF")).andReturn().getResponse().getContentAsString(),
            "$.id");
        decide(support, id, "APPROVE", "x").andExpect(status().isForbidden());
        decide(stock, id, "APPROVE", "x").andExpect(status().isForbidden());
        // No broad grant: the Administrator reference role does not decide cancellations or returns.
        decide(admin, id, "APPROVE", "x").andExpect(status().isForbidden());
        staffCancel(support, o, "STAFF_DECISION", "x").andExpect(status().isForbidden());
        postWithKey(manager.browser(), ADMIN + "/orders/" + o.reference() + "/cancellation-requests", key(),
            "{\"reason\":\"x\"}").andExpect(status().isForbidden());
        support.browser().get(ADMIN + "/returned-goods").andExpect(status().isForbidden());
        postWithKey(manager.browser(), ADMIN + "/returned-goods", key(), "{}").andExpect(status().isForbidden());
        Browser.dashboard(mvc).get(ADMIN + "/cancellation-requests").andExpect(status().isUnauthorized());
        o.buyer().get(ADMIN + "/cancellation-requests").andExpect(status().isUnauthorized());
        // A role with only CANCELLATION_DECIDE can decide and sees the result.
        StaffLogin.Signed decider = staffWith("CANCELLATION_DECIDE");
        decide(decider, id, "APPROVE", "Customer request").andExpect(status().isOk());
        // CSRF applies.
        Order next = confirmed("DELIVERY", 2, 1);
        next.buyer().withoutCsrf();
        requestCancellation(next, key(), null).andExpect(status().isForbidden());
        assertThat(jdbc.sql("select count(*) from cancellation_request where order_id = :o")
            .param("o", next.orderId()).query(Long.class).single()).isZero();
    }

    @Test
    void afterSalesHistoryCannotBeRewrittenByTheApplication() throws Exception {
        Order o = confirmed("DELIVERY", 2, 1);
        requestCancellation(o, key(), "Sok Dara personal reason").andExpect(status().isCreated());
        String id = pendingRequest(o);
        decide(manager, id, "APPROVE", "Customer request").andExpect(status().isOk());
        assertThatThrownBy(() -> jdbc.sql("delete from cancellation_request where id = :id")
            .param("id", UUID.fromString(id)).update()).isInstanceOf(DataAccessException.class);
        // Database constraints hold even if application checks were bypassed.
        assertThatThrownBy(() -> jdbc.sql("update cancellation_request set state = 'REQUESTED' where id = :id")
            .param("id", UUID.fromString(id)).update()).isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.sql("""
                insert into cancellation_request (order_id, source, requested_by_type, requested_by_id, state, effect,
                    decided_by, decided_at, decision_reason)
                values (:o, 'STAFF_DECISION', 'STAFF', :s, 'APPROVED', 'RESERVATIONS_RELEASED', :s, now(), 'twice')""")
            .param("o", o.orderId()).param("s", manager.staff().id()).update())
            .as("one executed cancellation per order").isInstanceOf(DataAccessException.class);
        // The customer's reason is not copied into audit records.
        String audit = jdbc.sql("""
                select coalesce(string_agg(coalesce(previous_values::text, '') || coalesce(new_values::text, '')
                    || coalesce(reason, ''), ' '), '')
                from audit_record where resource_id = :r""").param("r", id).query(String.class).single();
        assertThat(audit).doesNotContain("Sok Dara");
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

    // ---- Task 19A: return period, attribution, events -------------------------------------------------------------

    @Test
    void returnsAreRefusedUntilAReturnPeriodIsSet() throws Exception {
        Order done = delivered(2, 1);
        returnPeriod(null);
        try {
            requestReturn(done, key(), 1).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("RETURN_PERIOD_NOT_CONFIGURED"));
            postWithKey(support.browser(), ADMIN + "/orders/" + done.reference() + "/return-requests", key(), """
                    {"reason":"Customer phoned","lines":[{"orderLineId":"%s","quantity":1}]}""".formatted(done.lineId()))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("RETURN_PERIOD_NOT_CONFIGURED"));
            done.buyer().get(ORDERS + "/" + done.reference() + "/after-sales").andExpect(status().isOk())
                .andExpect(jsonPath("$.returnEligibility.configured").value(false))
                .andExpect(jsonPath("$.returnEligibility.open").value(false));
            assertThat(jdbc.sql("select count(*) from return_request where order_id = :o").param("o", done.orderId())
                .query(Long.class).single()).isZero();
        } finally {
            returnPeriod("30");
        }
    }

    /** Moves the completion time back, by the application clock (tests may have advanced it). */
    void completedDaysAgo(Order o, int days) {
        jdbc.sql("update customer_order set completed_at = :t where id = :o")
            .param("t", java.sql.Timestamp.from(clock.instant().minus(java.time.Duration.ofDays(days))))
            .param("o", o.orderId()).update();
    }

    @Test
    void returnsAreRefusedOnceThePeriodFromCompletionHasEnded() throws Exception {
        Order done = delivered(2, 1);
        completedDaysAgo(done, 31);
        requestReturn(done, key(), 1).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("RETURN_PERIOD_ENDED")).andExpect(jsonPath("$.periodDays").value(30));
        done.buyer().get(ORDERS + "/" + done.reference() + "/after-sales").andExpect(status().isOk())
            .andExpect(jsonPath("$.returnEligibility.configured").value(true))
            .andExpect(jsonPath("$.returnEligibility.periodDays").value(30))
            .andExpect(jsonPath("$.returnEligibility.open").value(false));
        completedDaysAgo(done, 29);
        requestReturn(done, key(), 1).andExpect(status().isCreated());
    }

    @Test
    void aCustomersReturnRequestIsAttributedToTheCustomerAndPublishesEvents() throws Exception {
        Order done = delivered(2, 1);
        UUID customer = jdbc.sql("select customer_id from customer_order where id = :o").param("o", done.orderId())
            .query(UUID.class).single();
        events.clear();
        String id = JsonPath.read(requestReturn(done, key(), 1).andExpect(status().isCreated()).andReturn()
            .getResponse().getContentAsString(), "$.id");
        assertThat(jdbc.sql("""
                select actor_type || ':' || actor_id from order_lifecycle_event
                where order_id = :o and lifecycle = 'RETURN' and to_state = 'REQUESTED'""")
            .param("o", done.orderId()).query(String.class).single()).isEqualTo("CUSTOMER:" + customer);
        manager.browser().post(ADMIN + "/returns/" + id + "/decision",
            "{\"decision\":\"REJECT\",\"reason\":\"Internal note: worn\"}").andExpect(status().isOk());
        assertThat(events.stream(AfterSalesEvent.class).map(e -> e.getClass().getSimpleName()))
            .containsExactly("ReturnRequested", "ReturnRejected");
        assertThat(events.stream(AfterSalesEvent.class)).allSatisfy(e -> {
            assertThat(e.subjectId()).hasToString(id);
            assertThat(e.customerId()).isEqualTo(customer);
            assertThat(e.reference()).isEqualTo(done.reference());
        });
    }

    @Test
    void cancellationRequestsPublishReceivedAndRejectedEvents() throws Exception {
        Order o = confirmed("DELIVERY", 2, 1);
        events.clear();
        requestCancellation(o, key(), "Changed my mind").andExpect(status().isCreated());
        manager.browser().post(ADMIN + "/cancellation-requests/" + pendingRequest(o) + "/decision",
            "{\"decision\":\"REJECT\",\"reason\":\"Already packed\"}").andExpect(status().isOk());
        assertThat(events.stream(AfterSalesEvent.class).map(e -> e.getClass().getSimpleName()))
            .containsExactly("CancellationRequested", "CancellationRejected");
    }
}
