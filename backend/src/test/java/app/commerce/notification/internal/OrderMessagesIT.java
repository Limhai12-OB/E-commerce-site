package app.commerce.notification.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import app.commerce.Browser;
import app.commerce.CatalogFixture;
import app.commerce.MailpitIntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/**
 * Order messages (FR-NOT-001, Task 16A): a registered customer is emailed when an order is placed and when staff
 * confirm it; the message is queued in the order's transaction and delivered by the worker. Guests are not messaged.
 */
class OrderMessagesIT extends MailpitIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    @Autowired
    DeliveryWorker worker;

    @Test
    void customersAreToldWhenTheirOrderIsPlacedAndConfirmed() throws Exception {
        jdbc.sql("""
                insert into inventory_location (code, name)
                select 'MAIN-STORE', 'Main store' where not exists (select 1 from inventory_location where is_active)""")
            .update();
        StaffLogin.Signed admin = StaffLogin.signedIn(mvc, accounts, "ADMINISTRATOR");
        if (jdbc.sql("select count(*) from pickup_location where is_active").query(Long.class).single() == 0) {
            admin.browser().post("/api/v1/admin/pickup-locations", """
                    {"name":{"km":"ហាង","en":"Shop"},"address":{"km":"ភ្នំពេញ","en":"Phnom Penh"},"active":true}""")
                .andExpect(status().isCreated());
        }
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
        String reference = JsonPath.read(b.perform(MockMvcRequestBuilders.post("/api/v1/store/orders")
            .header("Idempotency-Key", "o-" + UUID.randomUUID()).contentType("application/json").content("""
                    {"cartId":"%s","expectedTotal":{"amount":"12.50","currency":"USD"},
                     "contact":{"name":"Sok Dara","phone":"012345678"},"fulfillment":{"method":"PICKUP"},
                     "paymentMethod":"PAY_AT_PICKUP","locale":"en"}""".formatted(cart)))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.reference");
        UUID order = jdbc.sql("select id from customer_order where order_reference = :r")
            .param("r", reference.replace("-", "")).query(UUID.class).single();
        assertThat(jdbc.sql("select count(*) from notification where dedup_key = :k and customer_id = :c")
            .param("k", "ORDER_PLACED:" + order).param("c", customer.id()).query(Long.class).single()).isEqualTo(1);
        // The payload holds the reference and amounts only, never contact details.
        assertThat(jdbc.sql("select payload::text from notification where dedup_key = :k")
            .param("k", "ORDER_PLACED:" + order).query(String.class).single()).contains(reference)
            .doesNotContain("012345678").doesNotContain("Sok Dara");
        worker.run();
        assertThat(messagesTo(customer.email())).anySatisfy(text -> assertThat(text).contains(reference)
            .contains("12.50 USD"));

        StaffLogin.Signed manager = StaffLogin.signedIn(mvc, accounts, "ORDER_MANAGER");
        String etag = manager.browser().get("/api/v1/admin/orders/" + reference).andReturn().getResponse()
            .getHeader("ETag");
        manager.browser().postWithIfMatch("/api/v1/admin/orders/" + reference + "/confirmation", etag, null)
            .andExpect(status().isOk());
        worker.run();
        assertThat(messagesTo(customer.email())).anySatisfy(text -> assertThat(text).contains(reference)
            .contains("confirmed"));
    }
}
