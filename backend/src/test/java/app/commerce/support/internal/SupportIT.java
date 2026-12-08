package app.commerce.support.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import app.commerce.Browser;
import app.commerce.PostgresIntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/**
 * Task 18A: the contact form and inquiry handling (FR-SPT-001, FR-SPT-003). Owner decision of 2026-12-08: the approved
 * contact form only; no customer conversation, attachments, priorities, or escalation.
 */
class SupportIT extends PostgresIntegrationTest {

    static final String FORM = "/api/v1/store/inquiries";
    static final String INQUIRIES = "/api/v1/admin/inquiries";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    StaffLogin.Signed support;

    @BeforeEach
    void setUp() throws Exception {
        support = StaffLogin.signedIn(mvc, accounts, "CUSTOMER_SUPPORT");
    }

    static String key() {
        return "key-" + UUID.randomUUID();
    }

    static ResultActions send(Browser b, String key, String json) throws Exception {
        var builder = MockMvcRequestBuilders.post(FORM).contentType("application/json").content(json);
        if (key != null) {
            builder.header("Idempotency-Key", key);
        }
        return b.perform(builder);
    }

    static String form(String message) {
        return """
                {"name":"Chan Sophea","contact":"012 777 888","orderReference":"ABCD-EFGH-JK",
                 "message":"%s","locale":"km"}""".formatted(message);
    }

    UUID latest(String message) {
        return jdbc.sql("select id from customer_inquiry where message = :m").param("m", message).query(UUID.class)
            .single();
    }

    @Test
    void aVisitorSendsAnInquiryThatSupportHandlesAndClosesWithAnOutcome() throws Exception {
        Browser visitor = Browser.storefront(mvc);
        send(visitor, null, form("Where is my parcel?")).andExpect(status().isPreconditionRequired());
        send(visitor, key(), "{\"name\":\"\",\"contact\":\"012 777 888\",\"message\":\"x\"}")
            .andExpect(status().isBadRequest());
        send(visitor, key(), "{\"name\":\"A\",\"contact\":\"not a contact\",\"message\":\"x\"}")
            .andExpect(status().isBadRequest());
        send(visitor, key(), "{\"name\":\"A\",\"contact\":\"a@b.test\",\"message\":\"x\",\"locale\":\"fr\"}")
            .andExpect(status().isBadRequest());
        String message = "Where is my parcel? " + UUID.randomUUID();
        String key = key();
        send(visitor, key, form(message)).andExpect(status().isCreated()).andExpect(jsonPath("$.received").value(true))
            .andExpect(jsonPath("$.id").doesNotExist());
        send(visitor, key, form(message)).andExpect(status().isCreated());
        UUID id = latest(message);
        assertThat(jdbc.sql("select sender_contact from customer_inquiry where id = :id").param("id", id)
            .query(String.class).single()).isEqualTo("+85512777888");
        // The typed reference links nothing (FR-SPT-001).
        support.browser().get(INQUIRIES + "/" + id).andExpect(status().isOk())
            .andExpect(jsonPath("$.state").value("OPEN")).andExpect(jsonPath("$.orderReferenceText").value("ABCD-EFGH-JK"))
            .andExpect(jsonPath("$.linkedOrder").doesNotExist()).andExpect(jsonPath("$.message").value(message));
        support.browser().get(INQUIRIES + "?state=OPEN&size=100").andExpect(status().isOk())
            .andExpect(jsonPath("$.items[?(@.id=='%s')]".formatted(id)).exists());
        // Notes: internal, append-only; the first moves the inquiry in progress.
        support.browser().post(INQUIRIES + "/" + id + "/notes", "{\"note\":\"\"}").andExpect(status().isBadRequest());
        support.browser().post(INQUIRIES + "/" + id + "/notes", "{\"kind\":\"CHAT\",\"note\":\"x\"}")
            .andExpect(status().isBadRequest());
        support.browser().post(INQUIRIES + "/" + id + "/notes", "{\"note\":\"Checked courier\"}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.state").value("IN_PROGRESS"))
            .andExpect(jsonPath("$.notes[0].kind").value("NOTE"));
        String etag = support.browser().post(INQUIRIES + "/" + id + "/notes",
            "{\"kind\":\"REPLY_RECORD\",\"note\":\"Called the customer back\"}").andExpect(status().isOk())
            .andReturn().getResponse().getHeader("ETag");
        // Assignment needs an active staff member who handles inquiries; Order Managers do not.
        StaffLogin.Signed manager = StaffLogin.signedIn(mvc, accounts, "ORDER_MANAGER");
        support.browser().patch(INQUIRIES + "/" + id, etag, "{\"assignedTo\":\"%s\"}".formatted(manager.staff().id()))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors[0].code").value("NOT_ASSIGNABLE"));
        support.browser().patch(INQUIRIES + "/" + id, null, "{}").andExpect(status().isPreconditionRequired());
        etag = support.browser().patch(INQUIRIES + "/" + id, etag,
            "{\"assignedTo\":\"%s\",\"linkedOrderReference\":\"0000-0000-00\"}".formatted(support.staff().id()))
            .andExpect(status().isBadRequest()).andReturn().getResponse().getHeader("ETag");
        etag = support.browser().get(INQUIRIES + "/" + id).andReturn().getResponse().getHeader("ETag");
        etag = support.browser().patch(INQUIRIES + "/" + id, etag,
            "{\"assignedTo\":\"%s\"}".formatted(support.staff().id())).andExpect(status().isOk())
            .andExpect(jsonPath("$.assignedTo").value(support.staff().id().toString())).andReturn().getResponse()
            .getHeader("ETag");
        support.browser().get(INQUIRIES + "?mine=true").andExpect(status().isOk())
            .andExpect(jsonPath("$.items[?(@.id=='%s')]".formatted(id)).exists());
        support.browser().patch(INQUIRIES + "/" + id, "\"v0\"", "{\"state\":\"CLOSED\",\"outcome\":\"x\"}")
            .andExpect(status().isPreconditionFailed());
        support.browser().patch(INQUIRIES + "/" + id, etag, "{\"state\":\"CLOSED\"}").andExpect(status().isBadRequest());
        support.browser().patch(INQUIRIES + "/" + id, etag, "{\"state\":\"OPEN\"}").andExpect(status().isBadRequest());
        etag = support.browser().patch(INQUIRIES + "/" + id, etag,
            "{\"state\":\"CLOSED\",\"outcome\":\"Parcel delivered next day\"}").andExpect(status().isOk())
            .andExpect(jsonPath("$.state").value("CLOSED")).andExpect(jsonPath("$.outcome").value("Parcel delivered next day"))
            .andExpect(jsonPath("$.closedBy").value(support.staff().id().toString())).andReturn().getResponse()
            .getHeader("ETag");
        // Closed: no more notes or changes; a follow-up is a new inquiry.
        support.browser().post(INQUIRIES + "/" + id + "/notes", "{\"note\":\"late\"}").andExpect(status().isConflict());
        support.browser().patch(INQUIRIES + "/" + id, etag, "{\"state\":\"IN_PROGRESS\"}")
            .andExpect(status().isConflict());
        // Audit records hold no message, contact, or note text.
        String audit = jdbc.sql("""
                select string_agg(action || coalesce(previous_values::text, '') || coalesce(new_values::text, '')
                    || coalesce(reason, ''), ' ') from audit_record where resource_id = :r""")
            .param("r", id.toString()).query(String.class).single();
        assertThat(audit).contains("INQUIRY_RECEIVED", "INQUIRY_NOTE_ADDED", "INQUIRY_CLOSED")
            .doesNotContain("parcel").doesNotContain("777888").doesNotContain("Chan Sophea")
            .doesNotContain("Checked courier");
        // Notes cannot be rewritten by the application.
        assertThatThrownBy(() -> jdbc.sql("update inquiry_note set note = 'x' where inquiry_id = :i").param("i", id)
            .update()).isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.sql("delete from inquiry_note where inquiry_id = :i").param("i", id).update())
            .isInstanceOf(DataAccessException.class);
    }

    @Test
    void staffLinkAnOrderAfterCheckingItAndASignedInSenderIsRecognised() throws Exception {
        TestAccounts.Customer c = accounts.customer();
        Browser customer = Browser.storefront(mvc);
        customer.post("/api/v1/store/auth/sessions", StaffLogin.credentials(c.email(), TestAccounts.PASSWORD))
            .andExpect(status().is2xxSuccessful());
        String message = "Question " + UUID.randomUUID();
        send(customer, key(), """
                {"name":"Customer","contact":"Someone@Example.TEST","message":"%s","locale":"en"}""".formatted(message))
            .andExpect(status().isCreated());
        UUID id = latest(message);
        support.browser().get(INQUIRIES + "/" + id).andExpect(jsonPath("$.customerId").value(c.id().toString()))
            .andExpect(jsonPath("$.senderContact").value("someone@example.test"));
        UUID order = jdbc.sql("""
                insert into customer_order (order_reference, state, fulfillment_method, locale, contact_name,
                    contact_phone, currency, subtotal_amount, delivery_charge_amount, total_amount)
                values (lpad((floor(random() * 1e9))::bigint::text, 10, '7'), 'PLACED', 'DELIVERY', 'en', 'C',
                    '+85512345678', 'USD', 10.00, 0.00, 10.00) returning id""").query(UUID.class).single();
        jdbc.sql("""
                insert into order_payment (order_id, method_code, state, amount_due, currency)
                values (:o, 'CASH_ON_DELIVERY', 'AWAITING_PAYMENT', 10.00, 'USD')""").param("o", order).update();
        String reference = jdbc.sql("select order_reference from customer_order where id = :o").param("o", order)
            .query(String.class).single();
        String etag = support.browser().get(INQUIRIES + "/" + id).andReturn().getResponse().getHeader("ETag");
        etag = support.browser().patch(INQUIRIES + "/" + id, etag, "{\"linkedOrderReference\":\"%s\"}".formatted(reference))
            .andExpect(status().isOk()).andExpect(jsonPath("$.linkedOrder.state").value("PLACED")).andReturn()
            .getResponse().getHeader("ETag");
        support.browser().patch(INQUIRIES + "/" + id, etag, "{\"linkedOrderReference\":\"\"}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.linkedOrder").doesNotExist());
    }

    @Test
    void theContactFormIsLimitedPerNetworkAddressAndInquiriesNeedSupportHandle() throws Exception {
        Browser visitor = Browser.storefront(mvc);
        for (int i = 0; i < 10; i++) {
            send(visitor, key(), form("Spam " + i + " " + UUID.randomUUID())).andExpect(status().isCreated());
        }
        send(visitor, key(), form("One too many")).andExpect(status().isTooManyRequests())
            .andExpect(jsonPath("$.code").value("RATE_LIMITED"));
        // Another address is not affected.
        send(Browser.storefront(mvc), key(), form("Other address " + UUID.randomUUID()))
            .andExpect(status().isCreated());
        StaffLogin.Signed manager = StaffLogin.signedIn(mvc, accounts, "ORDER_MANAGER");
        manager.browser().get(INQUIRIES).andExpect(status().isForbidden());
        StaffLogin.Signed admin = StaffLogin.signedIn(mvc, accounts, "ADMINISTRATOR");
        admin.browser().get(INQUIRIES).andExpect(status().isForbidden());
        Browser.dashboard(mvc).get(INQUIRIES).andExpect(status().isUnauthorized());
        visitor.get(INQUIRIES).andExpect(status().isUnauthorized());
        support.browser().get(INQUIRIES + "/" + UUID.randomUUID()).andExpect(status().isNotFound());
        support.browser().get(INQUIRIES + "?state=URGENT").andExpect(status().isBadRequest());
    }

    /** A future retention purge deletes an inquiry; its notes go with it although the role cannot delete notes. */
    @Test
    void deletingAnInquiryRemovesItsNotesThroughTheForeignKey() {
        UUID id = jdbc.sql("""
                insert into customer_inquiry (sender_name, sender_contact, message, locale)
                values ('T', 't@example.test', 'purge probe', 'en') returning id""").query(UUID.class).single();
        jdbc.sql("insert into inquiry_note (inquiry_id, kind, staff_id, note) values (:i, 'NOTE', :s, 'n')")
            .param("i", id).param("s", support.staff().id()).update();
        assertThat(jdbc.sql("delete from customer_inquiry where id = :i").param("i", id).update()).isEqualTo(1);
        assertThat(jdbc.sql("select count(*) from inquiry_note where inquiry_id = :i").param("i", id)
            .query(Long.class).single()).isZero();
    }
}
