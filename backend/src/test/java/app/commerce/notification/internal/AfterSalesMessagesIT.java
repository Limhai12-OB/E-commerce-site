package app.commerce.notification.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import app.commerce.Browser;
import app.commerce.MailpitIntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;
import app.commerce.aftersales.AfterSalesEvent;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Task 19A (owner decision of 2026-12-08): after-sales and inquiry events become one email each for a registered
 * customer, in the order's language, holding only the order reference; guests get none (UBD-25).
 */
class AfterSalesMessagesIT extends MailpitIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    @Autowired
    DeliveryWorker worker;

    @Autowired
    ApplicationEventPublisher publisher;

    @Autowired
    TransactionTemplate transactions;

    long messages(String dedupKey) {
        return jdbc.sql("select count(*) from notification where dedup_key = :k").param("k", dedupKey)
            .query(Long.class).single();
    }

    @Test
    void anApprovedReturnIsEmailedOnceInTheOrdersLanguage() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        UUID returnId = UUID.randomUUID();
        AfterSalesEvent event = new AfterSalesEvent.ReturnApproved(returnId, UUID.randomUUID(), "QWER-TYUP-KM",
                customer.id(), "km");
        transactions.executeWithoutResult(s -> publisher.publishEvent(event));
        transactions.executeWithoutResult(s -> publisher.publishEvent(event));
        assertThat(messages("RETURN_APPROVED:" + returnId)).isEqualTo(1);
        assertThat(jdbc.sql("select payload::text from notification where dedup_key = :k")
            .param("k", "RETURN_APPROVED:" + returnId).query(String.class).single())
            .isEqualTo("{\"reference\": \"QWER-TYUP-KM\"}");
        worker.run();
        assertThat(messagesTo(customer.email())).anySatisfy(text -> assertThat(text).contains("QWER-TYUP-KM")
            .contains("យល់ព្រម"));
        assertThat(jdbc.sql("""
                select a.outcome from notification_attempt a join notification n on n.id = a.notification_id
                where n.dedup_key = :k""").param("k", "RETURN_APPROVED:" + returnId).query(String.class).list())
            .containsExactly("SENT");
    }

    @Test
    void guestOrdersAreNotMessaged() {
        UUID id = UUID.randomUUID();
        transactions.executeWithoutResult(s -> publisher.publishEvent(
                new AfterSalesEvent.CancellationRejected(id, UUID.randomUUID(), "QWER-TYUP-GG", null, "en")));
        assertThat(messages("CANCELLATION_REJECTED:" + id)).isZero();
    }

    @Test
    void aSignedInCustomersInquiryIsAcknowledgedButAGuestsIsNot() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        Browser b = Browser.storefront(mvc);
        b.post("/api/v1/store/auth/sessions", StaffLogin.credentials(customer.email(), TestAccounts.PASSWORD))
            .andExpect(status().is2xxSuccessful());
        String message = "Acknowledge me " + UUID.randomUUID();
        b.perform(MockMvcRequestBuilders.post("/api/v1/store/inquiries").header("Idempotency-Key", "i-" + UUID.randomUUID())
            .contentType("application/json").content("""
                    {"name":"Sok Dara","contact":"012 345 678","message":"%s","locale":"en"}""".formatted(message)))
            .andExpect(status().isCreated());
        UUID inquiry = jdbc.sql("select id from customer_inquiry where message = :m").param("m", message)
            .query(UUID.class).single();
        assertThat(messages("INQUIRY_RECEIVED:" + inquiry)).isEqualTo(1);
        assertThat(jdbc.sql("select payload::text from notification where dedup_key = :k")
            .param("k", "INQUIRY_RECEIVED:" + inquiry).query(String.class).single()).isEqualTo("{}");

        String guestMessage = "Guest " + UUID.randomUUID();
        Browser.storefront(mvc).perform(MockMvcRequestBuilders.post("/api/v1/store/inquiries")
            .header("Idempotency-Key", "i-" + UUID.randomUUID()).contentType("application/json").content("""
                    {"name":"Visitor","contact":"012 999 888","message":"%s","locale":"km"}""".formatted(guestMessage)))
            .andExpect(status().isCreated());
        UUID guestInquiry = jdbc.sql("select id from customer_inquiry where message = :m").param("m", guestMessage)
            .query(UUID.class).single();
        assertThat(messages("INQUIRY_RECEIVED:" + guestInquiry)).isZero();
    }
}
