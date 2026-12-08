package app.commerce.ordering.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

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
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * AWS-01, AC-ORD-001 (with AC-ORD-002/003, NFR-INT-001, NFR-REL-001): order placement interrupted at each step.
 *
 * <p>What is executed, precisely:
 * <ul>
 * <li><b>Injected database failures</b> at twelve points of the one placement transaction, each by a temporary
 * PostgreSQL trigger that raises an error when the step's statement runs (or, for the commit point, a deferred
 * constraint trigger that fails the COMMIT itself). The application sees a real database error mid-transaction.</li>
 * <li><b>Connection interruption</b>: the placement's database session is killed with {@code pg_terminate_backend}
 * while the transaction is open (held inside a trigger), as happens when the application process or its network
 * connection dies. PostgreSQL discards the open transaction.</li>
 * <li><b>Lost response after commit</b>: the order commits, the response is discarded, and the client resubmits the
 * same submission, sequentially and concurrently.</li>
 * </ul>
 * After every interruption nothing of the order exists (no order, line, payment, reservation, ledger movement,
 * lifecycle history, audit record, outbox message, or idempotency record), the cart is unchanged, stock is unchanged,
 * and resubmitting the same key creates the order exactly once. A JVM kill of the running application is not executed
 * here: its database effect is the connection interruption above (an uncommitted transaction never survives the
 * session that opened it).
 */
class OrderPlacementCrashIT extends MailpitIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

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
    }

    /** One interruption point: a trigger on a table of the placement transaction. */
    record Point(String name, String table, String timing, String event) {
    }

    static final List<Point> POINTS = List.of(
            new Point("after idempotency record creation", "idempotency_record", "AFTER", "INSERT"),
            new Point("after cart validation and pricing, before order insertion", "customer_order", "BEFORE",
                    "INSERT"),
            new Point("after order insertion, before order lines", "order_line", "BEFORE", "INSERT"),
            new Point("after order line insertion", "order_line", "AFTER", "INSERT"),
            new Point("after delivery address insertion", "order_address", "AFTER", "INSERT"),
            new Point("after payment record creation", "order_payment", "AFTER", "INSERT"),
            new Point("after inventory reservation creation", "inventory_reservation", "AFTER", "INSERT"),
            new Point("after inventory ledger insertion", "inventory_movement", "AFTER", "INSERT"),
            new Point("after lifecycle history creation", "order_lifecycle_event", "AFTER", "INSERT"),
            new Point("before cart clearing", "cart_item", "BEFORE", "DELETE"),
            new Point("after notification outbox insertion", "notification", "AFTER", "INSERT"),
            new Point("before transaction commit (last statement)", "idempotency_record", "BEFORE", "UPDATE"));

    @Test
    void anInterruptionAtAnyStepLeavesNothingAndTheSameSubmissionThenSucceedsOnce() throws Exception {
        String sku = product(5);
        Buyer buyer = buyer(sku, 2);
        String key = "crash-" + UUID.randomUUID();
        State before = state(sku, buyer);
        List<String> executed = new ArrayList<>();
        for (Point point : POINTS) {
            int status;
            try (Connection owner = connect(OWNER_ROLE, OWNER_PASSWORD); Statement sql = owner.createStatement()) {
                sql.execute("create function commerce.crash_point() returns trigger language plpgsql as $$ "
                        + "begin raise exception 'injected crash'; end $$");
                sql.execute("create trigger crash_point " + point.timing() + " " + point.event() + " on commerce."
                        + point.table() + " for each row execute function commerce.crash_point()");
                try {
                    status = place(buyer, key).getStatus();
                } finally {
                    sql.execute("drop trigger crash_point on commerce." + point.table());
                    sql.execute("drop function commerce.crash_point()");
                }
            }
            assertThat(status).as(point.name()).isGreaterThanOrEqualTo(500);
            assertThat(state(sku, buyer)).as(point.name()).isEqualTo(before);
            executed.add(point.name());
        }
        assertThat(executed).hasSize(12);

        // A failure of the COMMIT itself (deferred constraint trigger).
        try (Connection owner = connect(OWNER_ROLE, OWNER_PASSWORD); Statement sql = owner.createStatement()) {
            sql.execute("create function commerce.crash_point() returns trigger language plpgsql as $$ "
                    + "begin raise exception 'injected commit failure'; end $$");
            sql.execute("create constraint trigger crash_point after insert on commerce.customer_order "
                    + "deferrable initially deferred for each row execute function commerce.crash_point()");
            try {
                assertThat(place(buyer, key).getStatus()).isGreaterThanOrEqualTo(500);
            } finally {
                sql.execute("drop trigger crash_point on commerce.customer_order");
                sql.execute("drop function commerce.crash_point()");
            }
        }
        assertThat(state(sku, buyer)).as("commit failure").isEqualTo(before);

        // The same submission now succeeds, once.
        MockHttpServletResponse created = place(buyer, key);
        assertThat(created.getStatus()).isEqualTo(201);
        assertCreatedOnce(sku, buyer, key, JsonPath.read(created.getContentAsString(), "$.reference"));
    }

    @Test
    void aKilledDatabaseSessionMidTransactionLeavesNothing() throws Exception {
        String sku = product(5);
        Buyer buyer = buyer(sku, 2);
        String key = "crash-" + UUID.randomUUID();
        State before = state(sku, buyer);
        try (Connection owner = connect(OWNER_ROLE, OWNER_PASSWORD); Statement sql = owner.createStatement()) {
            // Holds the placement inside its transaction, after the order, its line, and the payment record exist.
            sql.execute("create function commerce.crash_hold() returns trigger language plpgsql as $$ "
                    + "begin perform pg_sleep(30); return new; end $$");
            sql.execute("create trigger crash_hold after insert on commerce.order_payment for each row "
                    + "execute function commerce.crash_hold()");
            try {
                CompletableFuture<Integer> placing = CompletableFuture.supplyAsync(() -> {
                    try {
                        return place(buyer, key).getStatus();
                    } catch (Exception e) {
                        throw new IllegalStateException(e);
                    }
                });
                int killed = 0;
                try (Connection admin = connect(POSTGRES.getUsername(), POSTGRES.getPassword());
                        Statement kill = admin.createStatement()) {
                    Instant deadline = Instant.now().plus(Duration.ofSeconds(20));
                    while (killed == 0 && Instant.now().isBefore(deadline)) {
                        Thread.sleep(100);
                        try (ResultSet rs = kill.executeQuery("""
                                select count(*) filter (where pg_terminate_backend(pid)) from pg_stat_activity
                                where usename = 'commerce_app' and state = 'active' and query like '%order_payment%'
                                  and wait_event = 'PgSleep'""")) {
                            rs.next();
                            killed = rs.getInt(1);
                        }
                    }
                }
                assertThat(killed).as("the placement session was terminated").isEqualTo(1);
                assertThat(placing.get()).isGreaterThanOrEqualTo(500);
            } finally {
                sql.execute("drop trigger crash_hold on commerce.order_payment");
                sql.execute("drop function commerce.crash_hold()");
            }
        }
        assertThat(state(sku, buyer)).isEqualTo(before);
        MockHttpServletResponse created = place(buyer, key);
        assertThat(created.getStatus()).isEqualTo(201);
        assertCreatedOnce(sku, buyer, key, JsonPath.read(created.getContentAsString(), "$.reference"));
    }

    @Test
    void aLostResponseAfterCommitIsRecoveredByResubmittingWithoutADuplicate() throws Exception {
        String sku = product(5);
        Buyer buyer = buyer(sku, 1);
        String key = "crash-" + UUID.randomUUID();
        // The order commits; the client never reads the response.
        String reference = JsonPath.read(place(buyer, key).getContentAsString(), "$.reference");
        // The client resubmits, sequentially and concurrently: every answer names the same order.
        List<CompletableFuture<MockHttpServletResponse>> retries = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            retries.add(CompletableFuture.supplyAsync(() -> {
                try {
                    return place(buyer, key);
                } catch (Exception e) {
                    throw new IllegalStateException(e);
                }
            }));
        }
        for (var retry : retries) {
            MockHttpServletResponse r = retry.get();
            assertThat(r.getStatus()).isEqualTo(201);
            assertThat(r.getHeader("Idempotent-Replayed")).isEqualTo("true");
            assertThat((String) JsonPath.read(r.getContentAsString(), "$.reference")).isEqualTo(reference);
        }
        // The customer can also see the order in their account (AC-ORD-003).
        buyer.browser().get("/api/v1/store/orders").andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].reference").value(reference));
        assertCreatedOnce(sku, buyer, key, reference);
        buyer.browser().perform(MockMvcRequestBuilders.post("/api/v1/store/orders").header("Idempotency-Key", key)
            .contentType("application/json").content(buyer.body())).andExpect(header().string("Idempotent-Replayed",
                    "true"));
    }

    // ---- fixtures and checks -----------------------------------------------------------------------------------

    record Buyer(UUID customerId, Browser browser, String body) {
    }

    /** Everything a placement could leave behind, for one SKU and one customer. */
    record State(long orders, long lines, long reservations, long movements, int sellable, int reserved,
            long notifications, long placedAudits, long idempotency, long cartItems, long history) {
    }

    State state(String sku, Buyer buyer) {
        UUID s = UUID.fromString(sku);
        return new State(
                count("select count(*) from customer_order where customer_id = :c", buyer.customerId()),
                count("select count(*) from order_line where sku_id = :c", s),
                count("select count(*) from inventory_reservation where sku_id = :c", s),
                count("select count(*) from inventory_movement where sku_id = :c", s),
                jdbc.sql("select sellable from inventory_balance where sku_id = :s").param("s", s).query(Integer.class)
                    .single(),
                jdbc.sql("select reserved from inventory_balance where sku_id = :s").param("s", s).query(Integer.class)
                    .single(),
                count("select count(*) from notification where customer_id = :c", buyer.customerId()),
                count("select count(*) from audit_record where action = 'ORDER_PLACED' and actor_id = :c",
                        buyer.customerId()),
                count("select count(*) from idempotency_record where scope like '%' || :c || '%'",
                        buyer.customerId()),
                count("select count(*) from cart_item i join cart c on c.id = i.cart_id where c.customer_id = :c",
                        buyer.customerId()),
                count("""
                        select count(*) from order_lifecycle_event e join customer_order o on o.id = e.order_id
                        where o.customer_id = :c""", buyer.customerId()));
    }

    void assertCreatedOnce(String sku, Buyer buyer, String key, String reference) throws Exception {
        State after = state(sku, buyer);
        assertThat(after.orders()).isEqualTo(1);
        assertThat(after.lines()).isEqualTo(1);
        assertThat(after.reservations()).isEqualTo(1);
        assertThat(after.reserved()).isEqualTo(jdbc.sql("select quantity from order_line where sku_id = :s")
            .param("s", UUID.fromString(sku)).query(Integer.class).single());
        assertThat(after.notifications()).isEqualTo(1);
        assertThat(after.placedAudits()).isEqualTo(1);
        assertThat(after.cartItems()).isZero();
        assertThat(after.history()).isEqualTo(3);
        assertThat(count("""
                select count(*) from inventory_movement m join inventory_reservation r on r.id = m.reference_id
                where r.sku_id = :c and m.movement_type = 'RESERVE'""", UUID.fromString(sku))).isEqualTo(1);
        stock.browser().get("/api/v1/admin/inventory/ledger-check").andExpect(jsonPath("$.consistent").value(true));
        assertThat(reference).isNotBlank();
    }

    long count(String sql, UUID parameter) {
        return jdbc.sql(sql).param("c", parameter).query(Long.class).single();
    }

    String product(int units) throws Exception {
        String sku = catalog.published().skuId();
        String body = stock.browser().perform(MockMvcRequestBuilders.post("/api/v1/admin/goods-receipts")
            .header("Idempotency-Key", "gr-" + UUID.randomUUID()).contentType("application/json").content("""
                    {"sourceDescription":"Supplier","lines":[{"skuId":"%s","statedQuantity":%d,"countedQuantity":%d,
                     "damagedQuantity":0}]}""".formatted(sku, units, units)))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        stock.browser().postWithIfMatch("/api/v1/admin/goods-receipts/" + CatalogFixture.id(body) + "/confirmation",
            "\"v0\"", null).andExpect(status().isOk());
        return sku;
    }

    /** A signed-in customer (so that placement also queues an outbox message) with {@code quantity} in the cart. */
    Buyer buyer(String sku, int quantity) throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        Browser browser = Browser.storefront(mvc);
        browser.post("/api/v1/store/auth/sessions", StaffLogin.credentials(customer.email(), TestAccounts.PASSWORD))
            .andExpect(status().is2xxSuccessful());
        browser.post("/api/v1/store/cart/items", "{\"skuId\":\"%s\",\"quantity\":%d}".formatted(sku, quantity))
            .andExpect(status().isOk());
        String cart = JsonPath.read(browser.get("/api/v1/store/cart").andReturn().getResponse().getContentAsString(),
                "$.id");
        String total = new java.math.BigDecimal("12.50").multiply(java.math.BigDecimal.valueOf(quantity))
            .toPlainString();
        String body = """
                {"cartId":"%s","expectedTotal":{"amount":"%s","currency":"USD"},
                 "contact":{"name":"Sok Dara","phone":"012 345 678"},
                 "fulfillment":{"method":"DELIVERY","address":{"recipientName":"Sok Dara","recipientPhone":"012345678",
                   "addressLine":"House 12, Street 271","district":"Tuol Kouk","province":"%s"}},
                 "paymentMethod":"CASH_ON_DELIVERY","locale":"en"}""".formatted(cart, total, province);
        return new Buyer(customer.id(), browser, body);
    }

    MockHttpServletResponse place(Buyer buyer, String key) throws Exception {
        return buyer.browser().perform(MockMvcRequestBuilders.post("/api/v1/store/orders").header("Idempotency-Key", key)
            .contentType("application/json").content(buyer.body())).andReturn().getResponse();
    }

    static Connection connect(String user, String password) throws Exception {
        return DriverManager.getConnection("jdbc:postgresql://%s:%d/%s".formatted(POSTGRES.getHost(),
                POSTGRES.getMappedPort(PostgreSQLContainer.POSTGRESQL_PORT), DATABASE), user, password);
    }
}
