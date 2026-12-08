package app.commerce.ordering.internal;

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
import app.commerce.inventory.InventoryReservations;
import app.commerce.shared.ProblemException;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Carts, checkout, order placement, reservations, and order management (Task 16A), through the real HTTP API against
 * PostgreSQL. Owner decisions of 2026-12-08: free delivery (UBD-14), staff confirmation (UBD-56), 30-day carts merged
 * at sign-in (UBD-58), name and phone contact.
 */
class CheckoutIT extends PostgresIntegrationTest {

    static final String CART = "/api/v1/store/cart";
    static final String ORDERS = "/api/v1/store/orders";
    static final String ADMIN_ORDERS = "/api/v1/admin/orders";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    @Autowired
    TestClock clock;

    @Autowired
    InventoryReservations reservations;

    @Autowired
    TransactionTemplate transactions;

    StaffLogin.Signed admin;
    StaffLogin.Signed stock;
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

    static String key() {
        return "order-" + UUID.randomUUID();
    }

    /** A published SKU priced 12.50 with {@code units} sellable. */
    String product(int units) throws Exception {
        String sku = catalog.published().skuId();
        if (units > 0) {
            receive(sku, units);
        }
        return sku;
    }

    void receive(String skuId, int units) throws Exception {
        String body = stock.browser().perform(MockMvcRequestBuilders.post("/api/v1/admin/goods-receipts")
            .header("Idempotency-Key", key()).contentType("application/json").content("""
                    {"sourceDescription":"Supplier","lines":[{"skuId":"%s","statedQuantity":%d,"countedQuantity":%d,
                     "damagedQuantity":0}]}""".formatted(skuId, units, units)))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        stock.browser().postWithIfMatch("/api/v1/admin/goods-receipts/" + CatalogFixture.id(body) + "/confirmation",
            "\"v0\"", null).andExpect(status().isOk());
    }

    static ResultActions add(Browser b, String sku, int quantity) throws Exception {
        return b.post(CART + "/items", "{\"skuId\":\"%s\",\"quantity\":%d}".formatted(sku, quantity));
    }

    static String cartId(Browser b) throws Exception {
        return JsonPath.read(b.get(CART).andReturn().getResponse().getContentAsString(), "$.id");
    }

    String deliveryBody(String cartId, String total) {
        return """
                {"cartId":"%s","expectedTotal":{"amount":"%s","currency":"USD"},
                 "contact":{"name":"Sok Dara","phone":"012 345 678"},
                 "fulfillment":{"method":"DELIVERY","address":{"recipientName":"Sok Dara","recipientPhone":"012345678",
                   "addressLine":"House 12, Street 271","district":"Tuol Kouk","province":"%s"}},
                 "paymentMethod":"CASH_ON_DELIVERY","locale":"en"}""".formatted(cartId, total, province);
    }

    static String pickupBody(String cartId, String total, String payment) {
        return """
                {"cartId":"%s","expectedTotal":{"amount":"%s","currency":"USD"},
                 "contact":{"name":"Sok Dara","phone":"+855 97 123 4567"},"fulfillment":{"method":"PICKUP"},
                 "paymentMethod":"%s"}""".formatted(cartId, total, payment);
    }

    static ResultActions place(Browser b, String key, String body) throws Exception {
        var builder = MockMvcRequestBuilders.post(ORDERS).contentType("application/json").content(body);
        if (key != null) {
            builder.header("Idempotency-Key", key);
        }
        return b.perform(builder);
    }

    int balance(String sku, String column) {
        return jdbc.sql("select " + column + " from inventory_balance where sku_id = :s")
            .param("s", UUID.fromString(sku)).query(Integer.class).optional().orElse(0);
    }

    long orders(String sku) {
        return jdbc.sql("select count(*) from order_line where sku_id = :s").param("s", UUID.fromString(sku))
            .query(Long.class).single();
    }

    Browser customer(TestAccounts.Customer c, Browser b) throws Exception {
        b.post("/api/v1/store/auth/sessions", StaffLogin.credentials(c.email(), TestAccounts.PASSWORD))
            .andExpect(status().is2xxSuccessful());
        return b;
    }

    void ledgerConsistent() throws Exception {
        stock.browser().get("/api/v1/admin/inventory/ledger-check").andExpect(status().isOk())
            .andExpect(jsonPath("$.consistent").value(true));
    }

    // ---- cart --------------------------------------------------------------------------------------------------

    @Test
    void aGuestCartLivesInAnHttpOnlyCookieAndShowsAvailability() throws Exception {
        String sku = product(5);
        Browser guest = Browser.storefront(mvc);
        guest.get(CART).andExpect(status().isOk()).andExpect(jsonPath("$.lines.length()").value(0))
            .andExpect(header().string("Cache-Control", "no-store"));
        String setCookie = add(guest, sku, 2).andExpect(status().isOk())
            .andExpect(jsonPath("$.lines[0].quantity").value(2))
            .andExpect(jsonPath("$.lines[0].unitPrice.amount").value("12.50"))
            .andExpect(jsonPath("$.lines[0].lineTotal.amount").value("25.00"))
            .andExpect(jsonPath("$.lines[0].availability").value("AVAILABLE"))
            .andExpect(jsonPath("$.lines[0].availableQuantity").doesNotExist())
            .andExpect(jsonPath("$.subtotal.amount").value("25.00"))
            .andExpect(jsonPath("$.checkoutReady").value(true))
            .andReturn().getResponse().getHeader("Set-Cookie");
        assertThat(setCookie).startsWith("__Host-sf_cart=").contains("HttpOnly").contains("Secure")
            .contains("SameSite=Lax").contains("Path=/").contains("Max-Age=2592000");
        // Adding the same SKU increases the line (RULE-CART-004).
        add(guest, sku, 1).andExpect(jsonPath("$.lines.length()").value(1))
            .andExpect(jsonPath("$.lines[0].quantity").value(3));
        // More than is available: refused with the available quantity (API 5.2).
        add(guest, sku, 3).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("QUANTITY_UNAVAILABLE"))
            .andExpect(jsonPath("$.availableQuantity").value(5));
        String item = JsonPath.read(guest.get(CART).andReturn().getResponse().getContentAsString(), "$.lines[0].id");
        guest.patch(CART + "/items/" + item, null, "{\"quantity\":5}").andExpect(status().isOk())
            .andExpect(jsonPath("$.lines[0].quantity").value(5));
        guest.patch(CART + "/items/" + item, null, "{\"quantity\":1000}").andExpect(status().isBadRequest());
        guest.patch(CART + "/items/" + item, null, "{\"quantity\":0}").andExpect(status().isOk())
            .andExpect(jsonPath("$.lines.length()").value(0));
        add(guest, sku, 1).andExpect(status().isOk());
        guest.delete(CART).andExpect(status().isNoContent());
        guest.get(CART).andExpect(jsonPath("$.lines.length()").value(0));
    }

    @Test
    void cartInputIsValidated() throws Exception {
        String sku = product(2);
        Browser guest = Browser.storefront(mvc);
        add(guest, sku, 0).andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors[0].code").value("OUT_OF_RANGE"));
        add(guest, sku, 1000).andExpect(status().isBadRequest());
        add(guest, UUID.randomUUID().toString(), 1).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("SKU_NOT_PURCHASABLE"));
        guest.post(CART + "/items", "{\"skuId\":\"%s\",\"quantity\":1,\"price\":\"0.01\"}".formatted(sku))
            .andExpect(status().isBadRequest());
        // A SKU of an unpublished product is not offered (FR-CHK-002).
        String draft = catalog.product(CatalogFixture.unique("draft"), catalog.category());
        String unpublished = catalog.sku(draft, CatalogFixture.unique("DRAFT").toUpperCase(), "9.00");
        add(guest, unpublished, 1).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("SKU_NOT_PURCHASABLE"));
        // Lines of another cart cannot be changed or removed (object-level access).
        Browser other = Browser.storefront(mvc);
        add(other, sku, 1).andExpect(status().isOk());
        String foreign = JsonPath.read(other.get(CART).andReturn().getResponse().getContentAsString(), "$.lines[0].id");
        add(guest, sku, 1).andExpect(status().isOk());
        guest.patch(CART + "/items/" + foreign, null, "{\"quantity\":2}").andExpect(status().isNotFound());
        guest.delete(CART + "/items/" + foreign).andExpect(status().isNotFound());
        other.get(CART).andExpect(jsonPath("$.lines[0].quantity").value(1));
    }

    @Test
    void cartChangesNeedCsrfAndATrustedOrigin() throws Exception {
        String sku = product(1);
        add(Browser.storefront(mvc).withoutCsrf(), sku, 1).andExpect(status().isForbidden());
        add(Browser.storefront(mvc).origin("https://evil.example.test"), sku, 1).andExpect(status().isForbidden());
    }

    @Test
    void aForgedOrUnknownCartCookieGetsAFreshCart() throws Exception {
        String sku = product(2);
        Browser guest = Browser.storefront(mvc);
        guest.setCookie("__Host-sf_cart", "A".repeat(43));
        guest.get(CART).andExpect(jsonPath("$.lines.length()").value(0));
        add(guest, sku, 1).andExpect(status().isOk());
        assertThat(guest.cookie("__Host-sf_cart")).isNotEqualTo("A".repeat(43)).hasSize(43);
        guest.get(CART).andExpect(jsonPath("$.lines.length()").value(1));
    }

    @Test
    void aGuestCartIsMergedIntoTheAccountCartAtSignIn() throws Exception {
        String shared = product(10);
        String guestOnly = product(10);
        TestAccounts.Customer c = accounts.customer();
        Browser before = customer(c, Browser.storefront(mvc));
        add(before, shared, 2).andExpect(status().isOk());

        Browser b = Browser.storefront(mvc);
        add(b, shared, 3).andExpect(status().isOk());
        add(b, guestOnly, 1).andExpect(status().isOk());
        String guestCart = cartId(b);
        customer(c, b);
        b.get(CART).andExpect(status().isOk()).andExpect(jsonPath("$.lines.length()").value(2))
            .andExpect(jsonPath("$.lines[?(@.skuId=='%s')].quantity".formatted(shared)).value(5))
            .andExpect(jsonPath("$.lines[?(@.skuId=='%s')].quantity".formatted(guestOnly)).value(1));
        assertThat(b.cookie("__Host-sf_cart")).isNull();
        assertThat(jdbc.sql("select count(*) from cart where id = :id").param("id", UUID.fromString(guestCart))
            .query(Long.class).single()).isZero();
    }

    @Test
    void cartsUnchangedForThirtyDaysArePurged() throws Exception {
        String sku = product(1);
        Browser guest = Browser.storefront(mvc);
        add(guest, sku, 1).andExpect(status().isOk());
        UUID id = UUID.fromString(cartId(guest));
        jdbc.sql("update cart set last_activity_at = :t where id = :id")
            .param("t", java.sql.Timestamp.from(clock.instant().minus(Duration.ofDays(31)))).param("id", id).update();
        purge();
        assertThat(jdbc.sql("select count(*) from cart where id = :id").param("id", id).query(Long.class).single())
            .isZero();
    }

    @Autowired
    org.springframework.context.ApplicationContext context;

    private void purge() throws Exception {
        Object service = context.getBean(Class.forName("app.commerce.cart.internal.CartService"));
        service.getClass().getMethod("purgeExpired").invoke(service);
    }

    // ---- checkout options and quotes ---------------------------------------------------------------------------

    @Test
    void optionsOfferFreeDeliveryWithCashAndPickupWithPayment() throws Exception {
        Browser.storefront(mvc).get("/api/v1/store/checkout/options").andExpect(status().isOk())
            .andExpect(jsonPath("$.methods[0].method").value("DELIVERY"))
            .andExpect(jsonPath("$.methods[0].available").value(true))
            .andExpect(jsonPath("$.methods[0].deliveryCharge.amount").value("0.00"))
            .andExpect(jsonPath("$.methods[0].paymentMethods[0]").value("CASH_ON_DELIVERY"))
            .andExpect(jsonPath("$.methods[1].method").value("PICKUP"))
            // Owner decision of 2026-12-08 (Task 17A): pickup only for signed-in customers until UBD-25.
            .andExpect(jsonPath("$.methods[1].available").value(false))
            .andExpect(jsonPath("$.methods[1].unavailableReason").value("SIGN_IN_REQUIRED"))
            .andExpect(jsonPath("$.methods[1].paymentMethods[0]").value("PAY_AT_PICKUP"))
            .andExpect(jsonPath("$.requiredContactFields[0]").value("name"))
            .andExpect(jsonPath("$.requiredContactFields[1]").value("phone"))
            .andExpect(jsonPath("$.currency").value("USD"));
        customer(accounts.customer(), Browser.storefront(mvc)).get("/api/v1/store/checkout/options")
            .andExpect(status().isOk()).andExpect(jsonPath("$.methods[1].available").value(true))
            .andExpect(jsonPath("$.methods[1].unavailableReason").doesNotExist());
    }

    @Test
    void aQuoteRecalculatesWithoutWriting() throws Exception {
        String sku = product(3);
        Browser guest = Browser.storefront(mvc);
        add(guest, sku, 2).andExpect(status().isOk());
        long before = jdbc.sql("select count(*) from customer_order").query(Long.class).single();
        guest.post("/api/v1/store/checkout/quotes", """
                {"fulfillment":{"method":"DELIVERY","address":{"recipientName":"Dara","recipientPhone":"012345678",
                 "addressLine":"Street 1","province":"%s"}},"paymentMethod":"CASH_ON_DELIVERY"}""".formatted(province))
            .andExpect(status().isOk()).andExpect(jsonPath("$.subtotal.amount").value("25.00"))
            .andExpect(jsonPath("$.deliveryCharge.amount").value("0.00"))
            .andExpect(jsonPath("$.total.amount").value("25.00")).andExpect(jsonPath("$.placeable").value(true))
            .andExpect(jsonPath("$.issues.length()").value(0));
        guest.post("/api/v1/store/checkout/quotes", """
                {"fulfillment":{"method":"DELIVERY","address":{"recipientName":"Dara","recipientPhone":"012345678",
                 "addressLine":"Street 1","province":"Nowhere"}}}""")
            .andExpect(status().isOk()).andExpect(jsonPath("$.placeable").value(false))
            .andExpect(jsonPath("$.issues[0].code").value("AREA_NOT_SERVED"));
        assertThat(jdbc.sql("select count(*) from customer_order").query(Long.class).single()).isEqualTo(before);
        assertThat(balance(sku, "reserved")).isZero();
    }

    // ---- placement ---------------------------------------------------------------------------------------------

    @Test
    void aGuestPlacesADeliveryOrderAtomically() throws Exception {
        String sku = product(5);
        Browser guest = Browser.storefront(mvc);
        add(guest, sku, 2).andExpect(status().isOk());
        String cart = cartId(guest);
        String body = place(guest, key(), deliveryBody(cart, "25.00")).andExpect(status().isCreated())
            .andExpect(header().doesNotExist("Location"))
            .andExpect(jsonPath("$.reference").value(org.hamcrest.Matchers.matchesPattern(
                    "[0-9A-HJKMNP-TV-Z]{4}-[0-9A-HJKMNP-TV-Z]{4}-[0-9A-HJKMNP-TV-Z]{2}")))
            .andExpect(jsonPath("$.state").value("PLACED"))
            .andExpect(jsonPath("$.payment.method").value("CASH_ON_DELIVERY"))
            .andExpect(jsonPath("$.payment.state").value("AWAITING_PAYMENT"))
            .andExpect(jsonPath("$.payment.amountDue.amount").value("25.00"))
            .andExpect(jsonPath("$.deliveryCharge.amount").value("0.00"))
            .andExpect(jsonPath("$.total.amount").value("25.00"))
            .andExpect(jsonPath("$.contact.phone").value("+85512345678"))
            .andExpect(jsonPath("$.fulfillment.address.province").value(province))
            .andExpect(jsonPath("$.lines[0].quantity").value(2))
            .andExpect(jsonPath("$.lines[0].unitPrice.amount").value("12.50"))
            .andExpect(jsonPath("$.lines[0].productName.en").exists())
            .andExpect(jsonPath("$.history[0].toState").value("PLACED"))
            .andReturn().getResponse().getContentAsString();
        String reference = JsonPath.read(body, "$.reference");
        UUID order = jdbc.sql("select id from customer_order where order_reference = :r")
            .param("r", reference.replace("-", "")).query(UUID.class).single();
        // Stock is reserved, not deducted (FR-INV-015); the ledger stays consistent.
        assertThat(balance(sku, "sellable")).isEqualTo(5);
        assertThat(balance(sku, "reserved")).isEqualTo(2);
        assertThat(jdbc.sql("select state from inventory_reservation where order_id = :o").param("o", order)
            .query(String.class).list()).containsExactly("ACTIVE");
        ledgerConsistent();
        // The ordered lines left the cart.
        guest.get(CART).andExpect(jsonPath("$.lines.length()").value(0));
        // History of all three lifecycles; audit without contact details.
        assertThat(jdbc.sql("select lifecycle from order_lifecycle_event where order_id = :o order by lifecycle")
            .param("o", order).query(String.class).list()).containsExactly("ORDER", "PAYMENT", "RESERVATION");
        assertThat(accounts.auditActions(order)).contains("ORDER_PLACED", "INVENTORY_RESERVED");
        String auditJson = jdbc.sql("""
                select coalesce(previous_values::text, '') || coalesce(new_values::text, '') from audit_record
                where resource_id = :id and action = 'ORDER_PLACED'""").param("id", order.toString())
            .query(String.class).single();
        assertThat(auditJson).doesNotContain("12345678").doesNotContain("Sok Dara");
        // A guest receives no message: no channel reaches a phone number yet (UBD-25).
        assertThat(jdbc.sql("select count(*) from notification where dedup_key = :k")
            .param("k", "ORDER_PLACED:" + order).query(Long.class).single()).isZero();
    }

    @Test
    void aPickupOrderTakesPaymentAtPickupOnly() throws Exception {
        String sku = product(2);
        // Owner decision of 2026-12-08 (Task 17A): a guest cannot choose pickup until UBD-25 is decided.
        Browser guest = Browser.storefront(mvc);
        add(guest, sku, 1).andExpect(status().isOk());
        place(guest, key(), pickupBody(cartId(guest), "12.50", "PAY_AT_PICKUP"))
            .andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.code").value("PICKUP_REQUIRES_SIGN_IN"));
        Browser shopper = customer(accounts.customer(), Browser.storefront(mvc));
        add(shopper, sku, 1).andExpect(status().isOk());
        String cart = cartId(shopper);
        place(shopper, key(), pickupBody(cart, "12.50", "CASH_ON_DELIVERY"))
            .andExpect(status().isUnprocessableContent())
            .andExpect(jsonPath("$.code").value("PAYMENT_METHOD_NOT_ALLOWED"));
        place(shopper, key(), pickupBody(cart, "12.50", "CARD")).andExpect(status().isUnprocessableContent());
        place(shopper, key(), pickupBody(cart, "12.50", "PAY_AT_PICKUP")).andExpect(status().isCreated())
            .andExpect(jsonPath("$.fulfillment.method").value("PICKUP"))
            .andExpect(jsonPath("$.fulfillment.pickupLocation.name.en").exists())
            .andExpect(jsonPath("$.deliveryCharge").doesNotExist())
            .andExpect(jsonPath("$.payment.method").value("PAY_AT_PICKUP"))
            .andExpect(jsonPath("$.contact.phone").value("+855971234567"));
    }

    @Test
    void placementValidatesEveryInput() throws Exception {
        String sku = product(2);
        Browser guest = Browser.storefront(mvc);
        add(guest, sku, 1).andExpect(status().isOk());
        String cart = cartId(guest);
        // One purchase attempt, one key (FR-CHK-018): a placement without a key is refused.
        place(guest, null, deliveryBody(cart, "12.50")).andExpect(status().isPreconditionRequired());
        place(guest, key(), deliveryBody(cart, "12.50").replace("012 345 678", "999")).andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors[0].field").value("contact.phone"));
        place(guest, key(), deliveryBody(cart, "12.50").replace("\"name\":\"Sok Dara\"", "\"name\":\" \""))
            .andExpect(status().isBadRequest());
        place(guest, key(), deliveryBody(cart, "12.5e0")).andExpect(status().isBadRequest());
        place(guest, key(), deliveryBody(cart, "12.50").replace("\"currency\":\"USD\"", "\"currency\":\"KHR\""))
            .andExpect(status().isBadRequest());
        place(guest, key(), deliveryBody(cart, "12.50").replace(province, "Nowhere"))
            .andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.code").value("AREA_NOT_SERVED"));
        place(guest, key(), deliveryBody(UUID.randomUUID().toString(), "12.50")).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("CART_NOT_FOUND"));
        place(guest, key(), deliveryBody(cart, "12.50").replace("\"paymentMethod\":\"CASH_ON_DELIVERY\"",
                "\"paymentMethod\":\"CASH_ON_DELIVERY\",\"discount\":\"5.00\"")).andExpect(status().isBadRequest());
        // A guest cannot use somebody's saved address.
        place(guest, key(), pickupBody(cart, "12.50", "PAY_AT_PICKUP").replace("{\"method\":\"PICKUP\"}",
                "{\"method\":\"DELIVERY\",\"savedAddressId\":\"%s\"}".formatted(UUID.randomUUID())))
            .andExpect(status().isBadRequest());
        assertThat(orders(sku)).isZero();
        assertThat(balance(sku, "reserved")).isZero();
    }

    @Test
    void aChangedPriceIsNeverChargedWithoutReconfirmation() throws Exception {
        CatalogFixture.Published p = catalog.published();
        receive(p.skuId(), 3);
        Browser guest = Browser.storefront(mvc);
        add(guest, p.skuId(), 2).andExpect(status().isOk());
        String cart = cartId(guest);
        String etag = admin.browser().get("/api/v1/admin/products/" + p.productId()).andReturn().getResponse()
            .getContentAsString();
        int version = JsonPath.read(etag, "$.skus[0].version");
        admin.browser().postWithIfMatch("/api/v1/admin/skus/" + p.skuId() + "/price-changes", "\"v" + version + "\"",
            "{\"amount\":\"13.00\"}").andExpect(status().isOk());
        guest.get(CART).andExpect(jsonPath("$.lines[0].issues[0]").value("PRICE_CHANGED"))
            .andExpect(jsonPath("$.lines[0].previousUnitPrice.amount").value("12.50"))
            .andExpect(jsonPath("$.lines[0].unitPrice.amount").value("13.00"));
        place(guest, key(), deliveryBody(cart, "25.00")).andExpect(status().isUnprocessableContent())
            .andExpect(jsonPath("$.code").value("PRICE_CHANGED"))
            .andExpect(jsonPath("$.quote.total.amount").value("26.00"));
        assertThat(orders(p.skuId())).isZero();
        assertThat(balance(p.skuId(), "reserved")).isZero();
        // A total the client lowers itself is refused the same way (FR-CHK-015).
        place(guest, key(), deliveryBody(cart, "0.01")).andExpect(status().isUnprocessableContent());
        place(guest, key(), deliveryBody(cart, "26.00")).andExpect(status().isCreated())
            .andExpect(jsonPath("$.lines[0].unitPrice.amount").value("13.00"));
    }

    @Test
    void theSameSubmissionCreatesOneOrder() throws Exception {
        String sku = product(5);
        Browser guest = Browser.storefront(mvc);
        add(guest, sku, 1).andExpect(status().isOk());
        String cart = cartId(guest);
        String k = key();
        String first = place(guest, k, deliveryBody(cart, "12.50")).andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        String again = place(guest, k, deliveryBody(cart, "12.50")).andExpect(status().isCreated())
            .andExpect(header().string("Idempotent-Replayed", "true")).andReturn().getResponse().getContentAsString();
        assertThat((String) JsonPath.read(again, "$.reference")).isEqualTo(JsonPath.read(first, "$.reference"));
        place(guest, k, deliveryBody(cart, "12.51")).andExpect(status().isUnprocessableContent())
            .andExpect(jsonPath("$.code").value("IDEMPOTENCY_KEY_REUSED"));
        assertThat(orders(sku)).isEqualTo(1);
        assertThat(balance(sku, "reserved")).isEqualTo(1);
        // The same key from another visitor is a different purchase attempt.
        Browser other = Browser.storefront(mvc);
        add(other, sku, 1).andExpect(status().isOk());
        place(other, k, deliveryBody(cartId(other), "12.50")).andExpect(status().isCreated());
        assertThat(orders(sku)).isEqualTo(2);
    }

    @Test
    void concurrentDuplicateSubmissionsCreateOneOrder() throws Exception {
        String sku = product(5);
        Browser guest = Browser.storefront(mvc);
        add(guest, sku, 1).andExpect(status().isOk());
        String body = deliveryBody(cartId(guest), "12.50");
        String k = key();
        List<Integer> statuses = runConcurrently(6, i -> place(guest, k, body).andReturn().getResponse().getStatus());
        assertThat(statuses).allMatch(s -> s == 201 || s == 409 || s == 503);
        assertThat(statuses).contains(201);
        assertThat(orders(sku)).isEqualTo(1);
        assertThat(balance(sku, "reserved")).isEqualTo(1);
    }

    @Test
    void anOrderIsReservedInFullOrNotAtAll() throws Exception {
        String plenty = product(10);
        String scarce = product(1);
        Browser guest = Browser.storefront(mvc);
        add(guest, plenty, 2).andExpect(status().isOk());
        add(guest, scarce, 1).andExpect(status().isOk());
        String cart = cartId(guest);
        // Somebody else takes the last unit after this cart was filled.
        Browser rival = Browser.storefront(mvc);
        add(rival, scarce, 1).andExpect(status().isOk());
        place(rival, key(), deliveryBody(cartId(rival), "12.50")).andExpect(status().isCreated());
        place(guest, key(), deliveryBody(cart, "37.50")).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("INSUFFICIENT_STOCK"))
            .andExpect(jsonPath("$.lines[0].skuId").value(scarce))
            .andExpect(jsonPath("$.lines[0].availableQuantity").value(0));
        assertThat(balance(plenty, "reserved")).isZero();
        assertThat(orders(plenty)).isZero();
        guest.get(CART).andExpect(jsonPath("$.lines.length()").value(2))
            .andExpect(jsonPath("$.checkoutReady").value(false));
        ledgerConsistent();
    }

    @Test
    void theLastUnitIsSoldOnceUnderConcurrentPlacement() throws Exception {
        String sku = product(1);
        int buyers = 8;
        List<Browser> browsers = new ArrayList<>();
        List<String> bodies = new ArrayList<>();
        for (int i = 0; i < buyers; i++) {
            Browser b = Browser.storefront(mvc);
            add(b, sku, 1).andExpect(status().isOk());
            browsers.add(b);
            bodies.add(deliveryBody(cartId(b), "12.50"));
        }
        List<Integer> statuses = runConcurrently(buyers,
                i -> place(browsers.get(i), key(), bodies.get(i)).andReturn().getResponse().getStatus());
        assertThat(statuses.stream().filter(s -> s == 201).count()).isEqualTo(1);
        assertThat(statuses).allMatch(s -> s == 201 || s == 409 || s == 503);
        assertThat(orders(sku)).isEqualTo(1);
        assertThat(balance(sku, "reserved")).isEqualTo(1);
        assertThat(balance(sku, "sellable")).isEqualTo(1);
        ledgerConsistent();
    }

    @Test
    void crossingOrdersLockInOneOrderAndNeitherOversells() throws Exception {
        String a = product(3);
        String b = product(3);
        int buyers = 6;
        List<Browser> browsers = new ArrayList<>();
        List<String> bodies = new ArrayList<>();
        for (int i = 0; i < buyers; i++) {
            Browser browser = Browser.storefront(mvc);
            // Half add A then B, half B then A: the reservation still locks in one order (no deadlock).
            add(browser, i % 2 == 0 ? a : b, 1).andExpect(status().isOk());
            add(browser, i % 2 == 0 ? b : a, 1).andExpect(status().isOk());
            browsers.add(browser);
            bodies.add(deliveryBody(cartId(browser), "25.00"));
        }
        List<Integer> statuses = runConcurrently(buyers,
                i -> place(browsers.get(i), key(), bodies.get(i)).andReturn().getResponse().getStatus());
        assertThat(statuses.stream().filter(s -> s == 201).count()).isEqualTo(3);
        assertThat(statuses).allMatch(s -> s == 201 || s == 409);
        assertThat(balance(a, "reserved")).isEqualTo(3);
        assertThat(balance(b, "reserved")).isEqualTo(3);
        ledgerConsistent();
    }

    interface Task {
        int run(int index) throws Exception;
    }

    static List<Integer> runConcurrently(int n, Task task) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(n);
        try {
            CountDownLatch start = new CountDownLatch(1);
            List<Future<Integer>> futures = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                int index = i;
                Callable<Integer> call = () -> {
                    start.await();
                    return task.run(index);
                };
                futures.add(pool.submit(call));
            }
            start.countDown();
            List<Integer> results = new ArrayList<>();
            for (Future<Integer> f : futures) {
                results.add(f.get());
            }
            return results;
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void placementIsRateLimitedPerSource() throws Exception {
        Browser guest = Browser.storefront(mvc);
        int last = 0;
        for (int i = 0; i < 21; i++) {
            last = place(guest, key(), deliveryBody(UUID.randomUUID().toString(), "1.00")).andReturn().getResponse()
                .getStatus();
        }
        assertThat(last).isEqualTo(429);
    }

    // ---- customer orders ---------------------------------------------------------------------------------------

    @Test
    void customersSeeOnlyTheirOwnOrders() throws Exception {
        String sku = product(5);
        TestAccounts.Customer owner = accounts.customer();
        Browser b = customer(owner, Browser.storefront(mvc));
        add(b, sku, 1).andExpect(status().isOk());
        String body = place(b, key(), deliveryBody(cartId(b), "12.50")).andExpect(status().isCreated())
            .andExpect(header().string("Location", org.hamcrest.Matchers.startsWith(ORDERS + "/")))
            .andReturn().getResponse().getContentAsString();
        String reference = JsonPath.read(body, "$.reference");
        b.get(ORDERS).andExpect(status().isOk()).andExpect(jsonPath("$.items[0].reference").value(reference))
            .andExpect(jsonPath("$.items[0].state").value("PLACED"));
        b.get(ORDERS + "/" + reference).andExpect(status().isOk()).andExpect(jsonPath("$.reference").value(reference));
        b.get(ORDERS + "/" + reference.replace("-", "").toLowerCase()).andExpect(status().isOk());
        b.get(ORDERS + "/" + reference + "/history").andExpect(status().isOk())
            .andExpect(jsonPath("$[0].toState").value("PLACED")).andExpect(jsonPath("$[0].actorId").doesNotExist());

        Browser stranger = customer(accounts.customer(), Browser.storefront(mvc));
        stranger.get(ORDERS + "/" + reference).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("ORDER_NOT_FOUND"));
        stranger.get(ORDERS + "/" + reference + "/history").andExpect(status().isNotFound());
        stranger.get(ORDERS).andExpect(jsonPath("$.items.length()").value(0));
        Browser.storefront(mvc).get(ORDERS + "/" + reference).andExpect(status().isUnauthorized());
        Browser.storefront(mvc).get(ORDERS).andExpect(status().isUnauthorized());
    }

    @Test
    void aCustomerCanOrderToASavedAddress() throws Exception {
        String sku = product(2);
        TestAccounts.Customer c = accounts.customer();
        Browser b = customer(c, Browser.storefront(mvc));
        String address = CatalogFixture.id(b.post("/api/v1/store/account/addresses", """
                {"label":"Home","recipientName":"Dara","recipientPhone":"012345678","addressLine":"Street 2",
                 "province":"%s"}""".formatted(province)).andExpect(status().isCreated()).andReturn().getResponse()
            .getContentAsString());
        add(b, sku, 1).andExpect(status().isOk());
        place(b, key(), pickupBody(cartId(b), "12.50", "CASH_ON_DELIVERY").replace("{\"method\":\"PICKUP\"}",
                "{\"method\":\"DELIVERY\",\"savedAddressId\":\"%s\"}".formatted(address)))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.fulfillment.address.addressLine").value("Street 2"));
        // Another customer's address is unknown to this one.
        Browser stranger = customer(accounts.customer(), Browser.storefront(mvc));
        add(stranger, sku, 1).andExpect(status().isOk());
        place(stranger, key(), pickupBody(cartId(stranger), "12.50", "CASH_ON_DELIVERY").replace(
                "{\"method\":\"PICKUP\"}", "{\"method\":\"DELIVERY\",\"savedAddressId\":\"%s\"}".formatted(address)))
            .andExpect(status().isBadRequest());
    }

    // ---- staff -------------------------------------------------------------------------------------------------

    String guestOrder() throws Exception {
        String sku = product(3);
        Browser guest = Browser.storefront(mvc);
        add(guest, sku, 1).andExpect(status().isOk());
        return JsonPath.read(place(guest, key(), deliveryBody(cartId(guest), "12.50")).andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(), "$.reference");
    }

    @Test
    void staffFindAndConfirmPlacedOrders() throws Exception {
        String reference = guestOrder();
        StaffLogin.Signed manager = StaffLogin.signedIn(mvc, accounts, "ORDER_MANAGER");
        manager.browser().get(ADMIN_ORDERS + "?reference=" + reference).andExpect(status().isOk())
            .andExpect(jsonPath("$.items.length()").value(1)).andExpect(jsonPath("$.items[0].state").value("PLACED"));
        manager.browser().get(ADMIN_ORDERS + "?phone=012345678&state=PLACED").andExpect(status().isOk())
            .andExpect(jsonPath("$.items[?(@.reference=='%s')]".formatted(reference)).exists());
        manager.browser().get(ADMIN_ORDERS + "?state=SHIPPED").andExpect(status().isBadRequest());
        manager.browser().get(ADMIN_ORDERS + "?placedFrom=yesterday").andExpect(status().isBadRequest());
        String etag = manager.browser().get(ADMIN_ORDERS + "/" + reference).andExpect(status().isOk())
            .andExpect(jsonPath("$.guest").value(true)).andExpect(jsonPath("$.lines[0].skuCode").exists())
            .andExpect(jsonPath("$.reservations[0].state").value("ACTIVE"))
            .andReturn().getResponse().getHeader("ETag");
        manager.browser().postWithIfMatch(ADMIN_ORDERS + "/" + reference + "/confirmation", null, null)
            .andExpect(status().isPreconditionRequired());
        manager.browser().postWithIfMatch(ADMIN_ORDERS + "/" + reference + "/confirmation", "\"v99\"", null)
            .andExpect(status().isPreconditionFailed());
        String after = manager.browser().postWithIfMatch(ADMIN_ORDERS + "/" + reference + "/confirmation", etag, null)
            .andExpect(status().isOk()).andExpect(jsonPath("$.state").value("CONFIRMED"))
            .andExpect(jsonPath("$.confirmedBy").value(manager.staff().id().toString()))
            .andReturn().getResponse().getHeader("ETag");
        // Confirming twice is an invalid transition (SM-02).
        manager.browser().postWithIfMatch(ADMIN_ORDERS + "/" + reference + "/confirmation", after, null)
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("INVALID_STATE"));
        manager.browser().get(ADMIN_ORDERS + "/" + reference + "/history").andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.toState=='CONFIRMED')].actorType").value("STAFF"));
        UUID order = jdbc.sql("select id from customer_order where order_reference = :r")
            .param("r", reference.replace("-", "")).query(UUID.class).single();
        assertThat(accounts.auditActions(order)).contains("ORDER_CONFIRMED");
        // Reservations remain active until fulfillment consumes them.
        assertThat(jdbc.sql("select state from inventory_reservation where order_id = :o").param("o", order)
            .query(String.class).list()).containsOnly("ACTIVE");
    }

    @Test
    void orderManagementNeedsOrderPermissions() throws Exception {
        String reference = guestOrder();
        StaffLogin.Signed support = StaffLogin.signedIn(mvc, accounts, "CUSTOMER_SUPPORT");
        String etag = support.browser().get(ADMIN_ORDERS + "/" + reference).andExpect(status().isOk())
            .andReturn().getResponse().getHeader("ETag");
        support.browser().postWithIfMatch(ADMIN_ORDERS + "/" + reference + "/confirmation", etag, null)
            .andExpect(status().isForbidden());
        StaffLogin.Signed inventory = StaffLogin.signedIn(mvc, accounts, "INVENTORY_MANAGER");
        inventory.browser().get(ADMIN_ORDERS).andExpect(status().isForbidden());
        inventory.browser().get(ADMIN_ORDERS + "/" + reference).andExpect(status().isForbidden());
        Browser.dashboard(mvc).get(ADMIN_ORDERS).andExpect(status().isUnauthorized());
        // A customer session is not a staff session.
        Browser shopper = customer(accounts.customer(), Browser.storefront(mvc));
        shopper.get(ADMIN_ORDERS).andExpect(status().isUnauthorized());
        support.browser().get(ADMIN_ORDERS + "/0000-0000-00").andExpect(status().isNotFound());
        support.browser().get(ADMIN_ORDERS + "/not-a-reference").andExpect(status().isNotFound());
    }

    // ---- reservations and immutability -------------------------------------------------------------------------

    @Test
    void reservationsEndOnceByReleaseOrConsumption() throws Exception {
        String reference = guestOrder();
        UUID order = jdbc.sql("select id from customer_order where order_reference = :r")
            .param("r", reference.replace("-", "")).query(UUID.class).single();
        String sku = jdbc.sql("select sku_id::text from order_line where order_id = :o").param("o", order)
            .query(String.class).single();
        UUID line = jdbc.sql("select id from order_line where order_id = :o").param("o", order).query(UUID.class)
            .single();
        transactions.executeWithoutResult(s -> reservations.consume(line, "DISPATCHED",
                InventoryReservations.Actor.system()));
        assertThat(balance(sku, "reserved")).isZero();
        assertThat(balance(sku, "sellable")).isEqualTo(2);
        assertThatThrownBy(() -> transactions.executeWithoutResult(s -> reservations.consume(line, "DISPATCHED",
                InventoryReservations.Actor.system())))
            .isInstanceOf(ProblemException.class).hasFieldOrPropertyWithValue("code", "RESERVATION_ENDED");
        // A consumed reservation is never released afterwards.
        assertThat(this.<List<InventoryReservations.Reservation>>tx(s -> reservations.release(order, "CANCELLED",
                InventoryReservations.Actor.system()))).isEmpty();
        assertThat(balance(sku, "sellable")).isEqualTo(2);
        ledgerConsistent();

        String second = guestOrder();
        UUID other = jdbc.sql("select id from customer_order where order_reference = :r")
            .param("r", second.replace("-", "")).query(UUID.class).single();
        String otherSku = jdbc.sql("select sku_id::text from order_line where order_id = :o").param("o", other)
            .query(String.class).single();
        assertThat(this.<List<InventoryReservations.Reservation>>tx(s -> reservations.release(other, "CANCELLED",
                InventoryReservations.Actor.system()))).hasSize(1);
        assertThat(this.<List<InventoryReservations.Reservation>>tx(s -> reservations.release(other, "CANCELLED",
                InventoryReservations.Actor.system()))).isEmpty();
        assertThat(balance(otherSku, "reserved")).isZero();
        assertThat(balance(otherSku, "sellable")).isEqualTo(3);
        ledgerConsistent();
        stock.browser().get("/api/v1/admin/inventory/" + otherSku + "/reservations").andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].state").value("RELEASED"));
    }

    <T> T tx(org.springframework.transaction.support.TransactionCallback<T> callback) {
        return transactions.execute(callback);
    }

    @Test
    void orderSnapshotsAndHistoryCannotBeChangedOrDeleted() throws Exception {
        String reference = guestOrder();
        UUID order = jdbc.sql("select id from customer_order where order_reference = :r")
            .param("r", reference.replace("-", "")).query(UUID.class).single();
        assertThatThrownBy(() -> jdbc.sql("update order_line set unit_price_amount = 0.01 where order_id = :o")
            .param("o", order).update()).isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.sql("delete from order_line where order_id = :o").param("o", order).update())
            .isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.sql("update order_lifecycle_event set to_state = 'X' where order_id = :o")
            .param("o", order).update()).isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.sql("delete from customer_order where id = :o").param("o", order).update())
            .isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.sql("delete from inventory_reservation where order_id = :o").param("o", order)
            .update()).isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.sql("update order_address set province = 'X' where order_id = :o")
            .param("o", order).update()).isInstanceOf(DataAccessException.class);
        // The database refuses a total that is not the sum of its parts.
        assertThatThrownBy(() -> jdbc.sql("update customer_order set total_amount = 0.01 where id = :o")
            .param("o", order).update()).isInstanceOf(DataAccessException.class);
    }
}
