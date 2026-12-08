package app.commerce.notification.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import app.commerce.Browser;
import app.commerce.CatalogFixture;
import app.commerce.MailpitIntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/**
 * Fulfillment messages (Task 17A): payment recorded (FR-NOT-002), out for delivery and delivered (FR-NOT-004), ready
 * for pickup (FR-NOT-005), and staff pickup reminders (FR-PUP-011), queued with the change and sent by the worker.
 * The pickup code is never in a message or its payload; contact details are not in the payload.
 */
class FulfillmentMessagesIT extends MailpitIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    @Autowired
    DeliveryWorker worker;

    StaffLogin.Signed admin;
    StaffLogin.Signed manager;
    String province;

    @BeforeEach
    void setUp() throws Exception {
        jdbc.sql("""
                insert into inventory_location (code, name)
                select 'MAIN-STORE', 'Main store' where not exists (select 1 from inventory_location where is_active)""")
            .update();
        admin = StaffLogin.signedIn(mvc, accounts, "ADMINISTRATOR");
        manager = StaffLogin.signedIn(mvc, accounts, "ORDER_MANAGER");
        if (jdbc.sql("select count(*) from pickup_location where is_active").query(Long.class).single() == 0) {
            admin.browser().post("/api/v1/admin/pickup-locations", """
                    {"name":{"km":"ហាង","en":"Shop"},"address":{"km":"ភ្នំពេញ","en":"Phnom Penh"},"active":true}""")
                .andExpect(status().isCreated());
        }
        province = "Province " + UUID.randomUUID().toString().substring(0, 8);
        admin.browser().post("/api/v1/admin/service-areas", """
                {"code":"AREA_%s","name":{"km":"តំបន់","en":"Area"},"definition":{"provinces":["%s"]},"active":true}"""
            .formatted(UUID.randomUUID().toString().substring(0, 8).toUpperCase(), province))
            .andExpect(status().isCreated());
    }

    record Placed(String reference, UUID orderId, UUID fulfillmentId, TestAccounts.Customer customer, Browser buyer) {
    }

    Placed confirmed(String method) throws Exception {
        String sku = new CatalogFixture(admin.browser()).published().skuId();
        StaffLogin.Signed stock = StaffLogin.signedIn(mvc, accounts, "INVENTORY_MANAGER");
        String receipt = CatalogFixture.id(stock.browser().perform(MockMvcRequestBuilders
            .post("/api/v1/admin/goods-receipts").header("Idempotency-Key", "r-" + UUID.randomUUID())
            .contentType("application/json").content("""
                    {"sourceDescription":"Supplier","lines":[{"skuId":"%s","statedQuantity":2,"countedQuantity":2,
                     "damagedQuantity":0}]}""".formatted(sku)))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
        stock.browser().postWithIfMatch("/api/v1/admin/goods-receipts/" + receipt + "/confirmation", "\"v0\"", null)
            .andExpect(status().isOk());
        TestAccounts.Customer customer = accounts.customer();
        Browser b = Browser.storefront(mvc);
        b.post("/api/v1/store/auth/sessions", StaffLogin.credentials(customer.email(), TestAccounts.PASSWORD))
            .andExpect(status().is2xxSuccessful());
        b.post("/api/v1/store/cart/items", "{\"skuId\":\"%s\",\"quantity\":1}".formatted(sku))
            .andExpect(status().isOk());
        String cart = JsonPath.read(b.get("/api/v1/store/cart").andReturn().getResponse().getContentAsString(), "$.id");
        String fulfillment = "PICKUP".equals(method) ? "{\"method\":\"PICKUP\"}" : """
                {"method":"DELIVERY","address":{"recipientName":"Sok Dara","recipientPhone":"012345678",
                 "addressLine":"House 12","province":"%s"}}""".formatted(province);
        String reference = JsonPath.read(b.perform(MockMvcRequestBuilders.post("/api/v1/store/orders")
            .header("Idempotency-Key", "o-" + UUID.randomUUID()).contentType("application/json").content("""
                    {"cartId":"%s","expectedTotal":{"amount":"12.50","currency":"USD"},
                     "contact":{"name":"Sok Dara","phone":"012345678"},"fulfillment":%s,
                     "paymentMethod":"%s","locale":"en"}""".formatted(cart, fulfillment,
                    "PICKUP".equals(method) ? "PAY_AT_PICKUP" : "CASH_ON_DELIVERY")))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.reference");
        String etag = manager.browser().get("/api/v1/admin/orders/" + reference).andReturn().getResponse()
            .getHeader("ETag");
        manager.browser().postWithIfMatch("/api/v1/admin/orders/" + reference + "/confirmation", etag, null)
            .andExpect(status().isOk());
        UUID orderId = jdbc.sql("select id from customer_order where order_reference = :r")
            .param("r", reference.replace("-", "")).query(UUID.class).single();
        UUID f = jdbc.sql("select id from fulfillment where order_id = :o").param("o", orderId).query(UUID.class)
            .single();
        for (UUID line : jdbc.sql("select order_line_id from fulfillment_line where fulfillment_id = :f")
            .param("f", f).query(UUID.class).list()) {
            manager.browser().put("/api/v1/admin/fulfillments/" + f + "/lines/" + line, etag(f),
                "{\"preparedQuantity\":1}").andExpect(status().isOk());
        }
        return new Placed(reference, orderId, f, customer, b);
    }

    String etag(UUID f) throws Exception {
        return manager.browser().get("/api/v1/admin/fulfillments/" + f).andReturn().getResponse().getHeader("ETag");
    }

    void act(UUID f, String action, String json) throws Exception {
        manager.browser().postWithIfMatch("/api/v1/admin/fulfillments/" + f + "/" + action, etag(f), json)
            .andExpect(status().isOk());
    }

    long queued(String dedupKey) {
        return jdbc.sql("select count(*) from notification where dedup_key = :k").param("k", dedupKey)
            .query(Long.class).single();
    }

    void pay(String reference) throws Exception {
        manager.browser().perform(MockMvcRequestBuilders.post("/api/v1/admin/orders/" + reference + "/offline-payments")
            .header("Idempotency-Key", "p-" + UUID.randomUUID()).contentType("application/json")
            .content("{\"amount\":{\"amount\":\"12.50\",\"currency\":\"USD\"}}")).andExpect(status().isOk());
    }

    @Test
    void aPickupCustomerIsToldWhereToCollectAndRemindedButNeverSentTheCode() throws Exception {
        Placed o = confirmed("PICKUP");
        act(o.fulfillmentId(), "ready", null);
        assertThat(queued("ORDER_READY_FOR_PICKUP:" + o.orderId())).isEqualTo(1);
        String code = JsonPath.read(o.buyer().get("/api/v1/store/orders/" + o.reference() + "/pickup-code")
            .andReturn().getResponse().getContentAsString(), "$.code");
        String digits = code.replace(" ", "");
        manager.browser().postWithIfMatch("/api/v1/admin/pickups/" + o.fulfillmentId() + "/reminders",
            etag(o.fulfillmentId()), null).andExpect(status().isOk());
        manager.browser().postWithIfMatch("/api/v1/admin/pickups/" + o.fulfillmentId() + "/reminders",
            etag(o.fulfillmentId()), null).andExpect(status().isOk());
        assertThat(jdbc.sql("select count(*) from notification where event_type = 'PICKUP_REMINDER' and customer_id = :c")
            .param("c", o.customer().id()).query(Long.class).single()).as("one message per reminder").isEqualTo(2);
        pay(o.reference());
        assertThat(queued("PAYMENT_RECORDED:" + o.orderId())).isEqualTo(1);
        List<String> payloads = jdbc.sql("select payload::text from notification where customer_id = :c")
            .param("c", o.customer().id()).query(String.class).list();
        assertThat(payloads).allSatisfy(p -> assertThat(p).doesNotContain(digits).doesNotContain("012345678")
            .doesNotContain("Sok Dara"));

        worker.run();
        List<String> mail = messagesTo(o.customer().email());
        assertThat(mail).anySatisfy(text -> assertThat(text).contains(o.reference()).contains("ready for pickup")
            .contains("show the pickup code"));
        assertThat(mail).anySatisfy(text -> assertThat(text).contains("This is a reminder"));
        assertThat(mail).anySatisfy(text -> assertThat(text).contains("12.50 USD").contains("recorded your payment"));
        assertThat(mail).allSatisfy(text -> assertThat(text).doesNotContain(digits).doesNotContain(code));
    }

    @Test
    void aDeliveryCustomerIsToldOfEachDispatchAndOfTheDelivery() throws Exception {
        Placed o = confirmed("DELIVERY");
        UUID f = o.fulfillmentId();
        act(f, "preparation", null);
        String party = CatalogFixture.id(manager.browser().post("/api/v1/admin/delivery-parties",
            "{\"name\":\"Rider %s\",\"kind\":\"OWN_STAFF\"}".formatted(UUID.randomUUID())).andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString());
        act(f, "assignment", "{\"deliveryPartyId\":\"%s\"}".formatted(party));
        act(f, "dispatch", null);
        assertThat(queued("ORDER_DISPATCHED:" + o.orderId() + ":1")).isEqualTo(1);
        act(f, "delivery-outcome", "{\"outcome\":\"FAILED\",\"failureReason\":\"No answer\"}");
        assertThat(jdbc.sql("select count(*) from notification where customer_id = :c and event_type like '%FAIL%'")
            .param("c", o.customer().id()).query(Long.class).single()).as("no approved failure message").isZero();
        act(f, "reschedule", null);
        assertThat(queued("ORDER_DISPATCHED:" + o.orderId() + ":2")).isEqualTo(1);
        pay(o.reference());
        act(f, "delivery-outcome", "{\"outcome\":\"DELIVERED\"}");
        assertThat(queued("ORDER_DELIVERED:" + o.orderId())).isEqualTo(1);

        worker.run();
        List<String> mail = messagesTo(o.customer().email());
        assertThat(mail).anySatisfy(text -> assertThat(text).contains(o.reference()).contains("on its way"));
        assertThat(mail).anySatisfy(text -> assertThat(text).contains(o.reference()).contains("was delivered"));
    }

    /** Task 18A (FR-NOT-003): one cancellation message with the staff reason; nothing for a request or a rejection. */
    @Test
    void aCustomerIsToldOnceThatTheOrderWasCancelledAndWhy() throws Exception {
        Placed o = confirmed("DELIVERY");
        o.buyer().perform(MockMvcRequestBuilders.post("/api/v1/store/orders/" + o.reference() + "/cancellation-requests")
            .header("Idempotency-Key", "c-" + UUID.randomUUID()).contentType("application/json")
            .content("{\"reason\":\"Ordered twice\"}")).andExpect(status().isCreated());
        String id = jdbc.sql("select id from cancellation_request where order_id = :o").param("o", o.orderId())
            .query(UUID.class).single().toString();
        assertThat(jdbc.sql("select count(*) from notification where customer_id = :c and event_type like 'ORDER_CANC%'")
            .param("c", o.customer().id()).query(Long.class).single()).as("a request sends nothing").isZero();
        manager.browser().post("/api/v1/admin/cancellation-requests/" + id + "/decision",
            "{\"decision\":\"APPROVE\",\"reason\":\"Duplicate order, cancelled at your request\"}")
            .andExpect(status().isOk());
        assertThat(queued("ORDER_CANCELLED:" + o.orderId())).isEqualTo(1);
        assertThat(jdbc.sql("select payload::text from notification where dedup_key = :k")
            .param("k", "ORDER_CANCELLED:" + o.orderId()).query(String.class).single())
            .contains("Duplicate order").doesNotContain("012345678").doesNotContain("Sok Dara");

        worker.run();
        assertThat(messagesTo(o.customer().email())).anySatisfy(text -> assertThat(text).contains(o.reference())
            .contains("was cancelled").contains("Duplicate order, cancelled at your request"));
    }
}
