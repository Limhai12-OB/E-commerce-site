package app.commerce.reporting.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import app.commerce.PostgresIntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;
import app.commerce.shared.ProblemException;

import com.jayway.jsonpath.JsonPath;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Task 19A reporting: accuracy against a deterministic set of orders in a historical week (2021-03-01 to 2021-03-07,
 * Asia/Phnom_Penh, UTC+7) that no other test uses, period boundaries in the reporting zone, grouping, permissions,
 * export, and the read-only and timeout guarantees.
 *
 * <p>Fixture (all delivery, guest): A placed 03-01 10:00, completed and paid 03-02 (9.00 + 1.00 charge); B placed
 * 03-01 23:30 local (still 03-01 locally), completed and paid 03-03 (20.00); C placed 03-02 00:30 local (03-01 in UTC),
 * cancelled the same day (5.00); D placed 03-03, confirmed, awaiting payment (7.50); E placed 03-08 00:00 local (the
 * excluded end of the half-open period, 100.00); F placed 02-28 23:59:59 local (in the previous period, 50.00).
 */
class ReportingIT extends PostgresIntegrationTest {

    static final String BASE = "/api/v1/admin/reports";
    static final String WEEK = "from=2021-03-01&to=2021-03-07";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    @Autowired
    PlatformTransactionManager transactions;

    @Autowired
    ReportReader reader;

    static boolean seeded;

    @BeforeEach
    void seed() {
        if (seeded || jdbc.sql("""
                select count(*) from customer_order where placed_at >= '2021-02-20' and placed_at < '2021-03-15'""")
            .query(Long.class).single() > 0) {
            seeded = true;
            return;
        }
        UUID staff = accounts.staff().id();
        order("PLACED_A", "COMPLETED", "2021-03-01T03:00:00Z", "9.00", "1.00", "2021-03-02T03:00:00Z", null, staff);
        order("PLACED_B", "COMPLETED", "2021-03-01T16:30:00Z", "20.00", "0.00", "2021-03-03T03:00:00Z", null, staff);
        order("PLACED_C", "CANCELLED", "2021-03-01T17:30:00Z", "5.00", "0.00", null, "2021-03-01T22:00:00Z", staff);
        order("PLACED_D", "CONFIRMED", "2021-03-03T05:00:00Z", "7.50", "0.00", null, null, staff);
        order("PLACED_E", "PLACED", "2021-03-07T17:00:00Z", "100.00", "0.00", null, null, staff);
        order("PLACED_F", "PLACED", "2021-02-28T16:59:59Z", "50.00", "0.00", null, null, staff);
        seeded = true;
    }

    static final String ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ";

    void order(String label, String state, String placedAt, String subtotal, String charge, String completedAt,
            String closedAt, UUID staff) {
        StringBuilder reference = new StringBuilder();
        java.util.Random random = new java.security.SecureRandom();
        for (int i = 0; i < 10; i++) {
            reference.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        java.math.BigDecimal total = new java.math.BigDecimal(subtotal).add(new java.math.BigDecimal(charge));
        boolean confirmed = List.of("CONFIRMED", "COMPLETED").contains(state);
        UUID id = jdbc.sql("""
                insert into customer_order (order_reference, state, fulfillment_method, locale, contact_name,
                    contact_phone, currency, subtotal_amount, delivery_charge_amount, total_amount, placed_at,
                    confirmed_at, completed_at, closed_at, close_reason)
                values (:ref, :state, 'DELIVERY', 'en', :label, '+85512345678', 'USD', cast(:sub as numeric),
                    cast(:charge as numeric), cast(:total as numeric), cast(:placed as timestamptz),
                    case when :confirmed then cast(:placed as timestamptz) + interval '1 hour' end,
                    cast(:completed as timestamptz), cast(:closed as timestamptz),
                    case when cast(:closed as timestamptz) is not null then 'STAFF_DECISION' end)
                returning id""")
            .param("ref", reference.toString()).param("state", state).param("label", label).param("sub", subtotal)
            .param("charge", charge).param("total", total.toPlainString()).param("placed", placedAt)
            .param("confirmed", confirmed).param("completed", completedAt).param("closed", closedAt)
            .query(UUID.class).single();
        boolean paid = "COMPLETED".equals(state);
        jdbc.sql("""
                insert into order_payment (order_id, method_code, state, amount_due, currency, paid_amount, paid_at,
                    paid_recorded_by)
                values (:id, 'CASH_ON_DELIVERY', :state, cast(:total as numeric), 'USD',
                    case when :paid then cast(:total as numeric) end, case when :paid then cast(:completed as timestamptz) end,
                    case when :paid then cast(:staff as uuid) end)""")
            .param("id", id).param("state", paid ? "PAID" : "CANCELLED".equals(state) ? "NOT_REQUIRED" : "AWAITING_PAYMENT")
            .param("total", total.toPlainString()).param("paid", paid).param("completed", completedAt)
            .param("staff", staff.toString()).update();
    }

    @Test
    void theOrdersReportCountsByPlacementInTheReportingZone() throws Exception {
        StaffLogin.Signed owner = StaffLogin.signedIn(mvc, accounts, "BUSINESS_OWNER");
        String body = owner.browser().get(BASE + "/operations/ORDERS?" + WEEK).andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("ORDERS"))
            .andExpect(jsonPath("$.period.zone").value("Asia/Phnom_Penh"))
            .andExpect(jsonPath("$.summary.placed").value(4))
            .andExpect(jsonPath("$.summary.completed").value(2))
            .andExpect(jsonPath("$.summary.cancelled").value(1))
            .andExpect(jsonPath("$.summary.confirmed").value(1))
            .andExpect(jsonPath("$.summary.completedInPeriod").value(2))
            .andExpect(jsonPath("$.summary.cancelledInPeriod").value(1))
            .andExpect(jsonPath("$.summary.guestOrders").value(4))
            .andExpect(jsonPath("$.series.rows.length()").value(7))
            .andReturn().getResponse().getContentAsString();
        assertThat(series(body, "2021-03-01")).containsEntry("placed", 2).containsEntry("completed", 0);
        assertThat(series(body, "2021-03-02")).containsEntry("placed", 1).containsEntry("completed", 1)
            .containsEntry("cancelled", 1);
        assertThat(series(body, "2021-03-03")).containsEntry("placed", 1).containsEntry("completed", 1);
        assertThat(series(body, "2021-03-07")).containsEntry("placed", 0);
        owner.browser().get(BASE + "/operations/ORDERS?" + WEEK + "&groupBy=WEEK").andExpect(status().isOk())
            .andExpect(jsonPath("$.series.rows.length()").value(1))
            .andExpect(jsonPath("$.series.rows[0].bucket").value("2021-03-01"))
            .andExpect(jsonPath("$.series.rows[0].placed").value(4));
        owner.browser().get(BASE + "/operations/ORDERS?from=2021-03-01&to=2021-03-01").andExpect(status().isOk())
            .andExpect(jsonPath("$.summary.placed").value(2));
        owner.browser().get(BASE + "/operations/ORDERS?from=2021-03-08&to=2021-03-08").andExpect(status().isOk())
            .andExpect(jsonPath("$.summary.placed").value(1));
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> series(String body, String bucket) {
        List<Map<String, Object>> rows = JsonPath.read(body, "$.series.rows[?(@.bucket == '" + bucket + "')]");
        assertThat(rows).hasSize(1);
        return rows.getFirst();
    }

    @Test
    void theSalesReportShowsOperationalFiguresOnly() throws Exception {
        StaffLogin.Signed accountant = StaffLogin.signedIn(mvc, accounts, "ACCOUNTANT");
        String body = accountant.browser().get(BASE + "/sales?" + WEEK).andExpect(status().isOk())
            .andExpect(jsonPath("$.summary.currency").value("USD"))
            .andExpect(jsonPath("$.summary.ordersPlaced").value(3))
            .andExpect(jsonPath("$.summary.orderValuePlaced").value(37.50))
            .andExpect(jsonPath("$.summary.ordersCompleted").value(2))
            .andExpect(jsonPath("$.summary.completedOrderValue").value(30.00))
            .andExpect(jsonPath("$.summary.completedItemsValue").value(29.00))
            .andExpect(jsonPath("$.summary.completedDeliveryCharges").value(1.00))
            .andExpect(jsonPath("$.summary.paymentsRecorded").value(2))
            .andExpect(jsonPath("$.summary.recordedPaymentAmount").value(30.00))
            .andExpect(jsonPath("$.summary.amountAwaitingPayment").value(Matchers.greaterThanOrEqualTo(7.5)))
            .andReturn().getResponse().getContentAsString();
        assertThat(body.toLowerCase()).doesNotContain("revenue\"").doesNotContain("refund\"").doesNotContain("net\"");
        assertThat(series(body, "2021-03-01").get("orderValuePlaced")).hasToString("30.0");
        assertThat(series(body, "2021-03-02").get("recordedPaymentAmount")).hasToString("10.0");
        assertThat(series(body, "2021-03-03").get("completedOrderValue")).hasToString("20.0");
        accountant.browser().get(BASE + "/operations/ORDERS?" + WEEK).andExpect(status().isForbidden());
        accountant.browser().get(BASE + "/sales/export?" + WEEK).andExpect(status().isForbidden());
    }

    @Test
    void performanceComparesWithThePreviousPeriod() throws Exception {
        StaffLogin.Signed owner = StaffLogin.signedIn(mvc, accounts, "BUSINESS_OWNER");
        String body = owner.browser().get(BASE + "/performance?" + WEEK).andExpect(status().isOk())
            .andExpect(jsonPath("$.summary.ordersPlaced").value(4))
            .andExpect(jsonPath("$.summary.cancellationRatePercent").value(25.0))
            .andExpect(jsonPath("$.summary.previousFrom").value("2021-02-22"))
            .andExpect(jsonPath("$.summary.previousTo").value("2021-02-28"))
            .andReturn().getResponse().getContentAsString();
        List<Map<String, Object>> placed = JsonPath.read(body, "$.detail.rows[?(@.indicator == 'ordersPlaced')]");
        assertThat(placed.getFirst()).containsEntry("current", 4).containsEntry("previous", 1);
        assertThat(placed.getFirst().get("changePercent")).hasToString("300.0");
    }

    @Test
    void permissionsFollowTheOwnerDecisions() throws Exception {
        StaffLogin.Signed stock = StaffLogin.signedIn(mvc, accounts, "INVENTORY_MANAGER");
        stock.browser().get(BASE + "/operations/INVENTORY").andExpect(status().isOk());
        stock.browser().get(BASE + "/operations/CUSTOMERS").andExpect(status().isForbidden());
        stock.browser().get(BASE + "/performance").andExpect(status().isForbidden());
        stock.browser().get(BASE + "/sales").andExpect(status().isForbidden());
        stock.browser().get(BASE + "/operations/INVENTORY/export").andExpect(status().isForbidden());
        stock.browser().get(BASE + "/overview").andExpect(status().isOk())
            .andExpect(jsonPath("$.payments").doesNotExist()).andExpect(jsonPath("$.customers").doesNotExist())
            .andExpect(jsonPath("$.operations.lowStockSkus").isNumber());
        // Product values need REPORT_SALES.
        stock.browser().get(BASE + "/operations/PRODUCTS?" + WEEK).andExpect(status().isOk())
            .andExpect(jsonPath("$.detail.columns[?(@.key == 'completedLineValue')]").isEmpty());
        StaffLogin.Signed owner = StaffLogin.signedIn(mvc, accounts, "BUSINESS_OWNER");
        owner.browser().get(BASE + "/overview").andExpect(status().isOk())
            .andExpect(jsonPath("$.payments.currency").value("USD"))
            .andExpect(jsonPath("$.customers.newAccountsToday").isNumber());
        owner.browser().get(BASE + "/operations/CUSTOMERS?" + WEEK).andExpect(status().isOk())
            .andExpect(jsonPath("$.summary.buyingCustomers").isNumber())
            .andExpect(result -> assertThat(result.getResponse().getContentAsString()).doesNotContain("@"));
        owner.browser().get(BASE + "/operations/PRODUCTS?" + WEEK).andExpect(status().isOk())
            .andExpect(jsonPath("$.detail.columns[?(@.key == 'completedLineValue')]").isNotEmpty());
        StaffLogin.Signed support = StaffLogin.signedIn(mvc, accounts, "CUSTOMER_SUPPORT");
        support.browser().get(BASE + "/overview").andExpect(status().isForbidden());
        String alerts = support.browser().get("/api/v1/admin/alerts").andExpect(status().isOk()).andReturn()
            .getResponse().getContentAsString();
        List<String> codes = JsonPath.read(alerts, "$[*].code");
        // Customer Support holds ORDER_VIEW and SUPPORT_HANDLE only: no stock, approval, or job alerts.
        assertThat(codes).isSubsetOf("INQUIRIES_OPEN", "NOTIFICATIONS_FAILED", "ORDERS_AWAITING_CONFIRMATION",
                "ORDER_EXCEPTIONS_OPEN");
    }

    @Test
    void requestsAreValidatedAgainstAllowlists() throws Exception {
        StaffLogin.Signed owner = StaffLogin.signedIn(mvc, accounts, "BUSINESS_OWNER");
        owner.browser().get(BASE + "/operations/NOPE").andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors[0].code").value("UNKNOWN_REPORT"));
        owner.browser().get(BASE + "/operations/ORDERS?groupBy=HOUR").andExpect(status().isBadRequest());
        owner.browser().get(BASE + "/operations/ORDERS?from=2021-03-07&to=2021-03-01").andExpect(status().isBadRequest());
        owner.browser().get(BASE + "/operations/ORDERS?from=2020-01-01&to=2021-03-01").andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors[0].code").value("RANGE_TOO_LONG"));
        owner.browser().get(BASE + "/operations/PRODUCTS?sort=name;drop").andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors[0].code").value("INVALID_SORT"));
        owner.browser().get(BASE + "/operations/ORDERS?from=not-a-date").andExpect(status().isBadRequest());
    }

    @Test
    void anExportIsCsvAndAudited() throws Exception {
        StaffLogin.Signed owner = StaffLogin.signedIn(mvc, accounts, "BUSINESS_OWNER");
        byte[] csv = owner.browser().get(BASE + "/sales/export?" + WEEK).andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith("text/csv"))
            .andExpect(header().string("Content-Disposition",
                    Matchers.containsString("report-sales-2021-03-01-to-2021-03-07.csv")))
            .andReturn().getResponse().getContentAsByteArray();
        assertThat(csv).startsWith(0xEF, 0xBB, 0xBF);
        String text = new String(csv, StandardCharsets.UTF_8).substring(1);
        assertThat(text).startsWith("breakdown,key,currency,orders,amount\r\n").contains("PAYMENT_RECORDED,CASH_ON_DELIVERY,USD,2,30.00");
        owner.browser().get(BASE + "/operations/ORDERS/export?" + WEEK + "&table=series").andExpect(status().isOk())
            .andExpect(result -> assertThat(result.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .contains("2021-03-01,2,0,0"));
        assertThat(jdbc.sql("""
                select count(*) from audit_record where action = 'REPORT_EXPORTED' and resource_id = 'SALES'
                  and new_values ->> 'from' = '2021-03-01' and (new_values ->> 'rows')::int > 0""")
            .query(Long.class).single()).isPositive();
        owner.browser().get(BASE + "/operations/ORDERS/export?table=other").andExpect(status().isBadRequest());
    }

    @Test
    void reportsReadInAReadOnlyTransactionWithATimeout() {
        assertThatThrownBy(() -> reader.read(() -> jdbc.sql("update business_setting set value = value where false")
            .update())).isInstanceOf(DataAccessException.class).hasMessageContaining("read-only");
        ReportReader quick = new ReportReader(jdbc, transactions, ZoneId.of("Asia/Phnom_Penh"), Duration.ofMillis(100),
                366, 10);
        assertThatThrownBy(() -> quick.read(() -> jdbc.sql("select pg_sleep(2)").query().singleValue()))
            .isInstanceOf(ProblemException.class).hasMessageContaining("too long");
    }
}
