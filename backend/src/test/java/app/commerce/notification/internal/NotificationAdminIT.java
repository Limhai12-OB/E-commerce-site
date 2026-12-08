package app.commerce.notification.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import app.commerce.MailpitIntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Task 19A: delivery attempt history, bounded retry, claim safety across instances, and notification administration
 * (EP-NOT-01 log, detail, statistics; EP-NOT-02 resend), FR-NOT-013.
 */
class NotificationAdminIT extends MailpitIntegrationTest {

    static final String BASE = "/api/v1/admin/notifications";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    @Autowired
    DeliveryWorker worker;

    UUID insert(String state, String recipientType, boolean secret, int attempts) {
        UUID id = UUID.randomUUID();
        jdbc.sql("""
                insert into notification (id, dedup_key, recipient_type, event_type, channel, locale, destination,
                    payload, state, attempts, attempt_base, next_attempt_at, expires_at, last_error_category)
                values (:id, :key, :type, 'ORDER_CONFIRMED', 'EMAIL', 'en', :to,
                    cast(:payload as jsonb), :state, :attempts, 0, now(),
                    case when :secret then now() + interval '1 hour' end,
                    case when :state = 'FAILED' then 'TRANSPORT' end)""")
            .param("id", id).param("key", "TEST:" + id).param("type", recipientType)
            .param("to", "resend-" + id.toString().substring(0, 8) + "@example.test")
            .param("payload", "{\"reference\":\"RSND-0000-01\",\"fulfillmentMethod\":\"PICKUP\",\"secretish\":\"x\"}")
            .param("state", state).param("attempts", attempts).param("secret", secret).update();
        return id;
    }

    String state(UUID id) {
        return jdbc.sql("select state from notification where id = :id").param("id", id).query(String.class).single();
    }

    List<String> attempts(UUID id) {
        return jdbc.sql("""
                select attempt_number || ':' || outcome || ':' || coalesce(error_category, '-') from notification_attempt
                where notification_id = :id order by attempt_number""").param("id", id).query(String.class).list();
    }

    static final EmailSender FAILING = (to, subject, body) -> {
        throw new EmailSender.DeliveryException("TRANSPORT", false, null);
    };

    @Test
    void failedAttemptsAreRecordedAndRetriedAtMostThreeTimes() {
        UUID id = insert("PENDING", "GUEST", false, 0);
        for (int i = 1; i <= DeliveryWorker.MAX_ATTEMPTS; i++) {
            jdbc.sql("update notification set next_attempt_at = now() - interval '1 second' where id = :id")
                .param("id", id).update();
            worker.claim().stream().filter(c -> c.id().equals(id)).forEach(c -> worker.deliver(FAILING, c));
        }
        assertThat(state(id)).isEqualTo("FAILED");
        assertThat(attempts(id)).containsExactly("1:RETRY_SCHEDULED:TRANSPORT", "2:RETRY_SCHEDULED:TRANSPORT",
                "3:FAILED:TRANSPORT");
        jdbc.sql("update notification set next_attempt_at = now() - interval '1 second' where id = :id")
            .param("id", id).update();
        assertThat(worker.claim()).noneMatch(c -> c.id().equals(id));
    }

    @Test
    void aWorkerWhoseClaimWasTakenOverCannotRecordAnOutcome() {
        UUID id = insert("PENDING", "GUEST", false, 0);
        DeliveryWorker.Claimed stale = worker.claim().stream().filter(c -> c.id().equals(id)).findFirst().orElseThrow();
        // The lease ran out and another instance claimed the message (attempt 2) before the first one finished.
        jdbc.sql("update notification set claimed_until = now() - interval '1 second' where id = :id")
            .param("id", id).update();
        DeliveryWorker.Claimed current = worker.claim().stream().filter(c -> c.id().equals(id)).findFirst()
            .orElseThrow();
        assertThat(current.attempts()).isEqualTo(2);
        worker.deliver(FAILING, stale);
        assertThat(state(id)).isEqualTo("SENDING");
        assertThat(attempts(id)).isEmpty();
        worker.deliver((to, subject, body) -> {
        }, current);
        assertThat(state(id)).isEqualTo("SENT");
        assertThat(attempts(id)).containsExactly("2:SENT:-");
    }

    @Test
    void aClaimThatRanOutAfterTheLastAttemptFailsAsInterrupted() {
        UUID id = insert("PENDING", "GUEST", false, 0);
        jdbc.sql("""
                update notification set state = 'SENDING', attempts = 3, claimed_until = now() - interval '1 second'
                where id = :id""").param("id", id).update();
        worker.interrupted();
        assertThat(state(id)).isEqualTo("FAILED");
        assertThat(jdbc.sql("select last_error_category from notification where id = :id").param("id", id)
            .query(String.class).single()).isEqualTo("INTERRUPTED");
    }

    @Test
    void supportSeesAMaskedLogAndResendsAFailedMessageOnce() throws Exception {
        StaffLogin.Signed support = StaffLogin.signedIn(mvc, accounts, "CUSTOMER_SUPPORT");
        StaffLogin.Signed manager = StaffLogin.signedIn(mvc, accounts, "ORDER_MANAGER");
        UUID id = insert("FAILED", "GUEST", false, 3);
        manager.browser().get(BASE).andExpect(status().isForbidden());
        manager.browser().post(BASE + "/" + id + "/resend", "").andExpect(status().isForbidden());
        support.browser().get(BASE + "?state=FAILED&eventType=ORDER_CONFIRMED&size=100").andExpect(status().isOk())
            .andExpect(jsonPath("$.items[?(@.id == '" + id + "')].maskedDestination")
                .value(org.hamcrest.Matchers.contains("r***@example.test")))
            .andExpect(jsonPath("$.items[?(@.id == '" + id + "')].orderReference")
                .value(org.hamcrest.Matchers.contains("RSND-0000-01")))
            .andExpect(jsonPath("$.items[?(@.id == '" + id + "')].resendable")
                .value(org.hamcrest.Matchers.contains(true)))
            .andExpect(result -> assertThat(result.getResponse().getContentAsString()).doesNotContain("secretish")
                .doesNotContain("resend-" + id.toString().substring(0, 8)));
        support.browser().get(BASE + "?state=BROKEN").andExpect(status().isBadRequest());
        support.browser().get(BASE + "?eventType=drop%20table").andExpect(status().isBadRequest());

        support.browser().post(BASE + "/" + id + "/resend", "").andExpect(status().isOk())
            .andExpect(jsonPath("$.notification.state").value("PENDING"))
            .andExpect(jsonPath("$.notification.resendCount").value(1));
        support.browser().post(BASE + "/" + id + "/resend", "").andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("NOTIFICATION_NOT_FAILED"));
        assertThat(jdbc.sql("select count(*) from notification where dedup_key = :k").param("k", "TEST:" + id)
            .query(Long.class).single()).as("same record, no duplicate").isEqualTo(1);
        assertThat(jdbc.sql("""
                select count(*) from audit_record where action = 'NOTIFICATION_RESENT' and resource_id = :id""")
            .param("id", id.toString()).query(Long.class).single()).isEqualTo(1);
        worker.run();
        assertThat(state(id)).isEqualTo("SENT");
        assertThat(attempts(id)).containsExactly("4:SENT:-");
        support.browser().get(BASE + "/" + id).andExpect(status().isOk())
            .andExpect(jsonPath("$.attempts[0].attemptNumber").value(4))
            .andExpect(jsonPath("$.notification.state").value("SENT"));
        support.browser().get(BASE + "/statistics").andExpect(status().isOk())
            .andExpect(jsonPath("$.byState.SENT").isNumber()).andExpect(jsonPath("$.zone").value("Asia/Phnom_Penh"));
    }

    @Test
    void messagesWithAnErasedSecretOrForStaffCannotBeResent() throws Exception {
        StaffLogin.Signed support = StaffLogin.signedIn(mvc, accounts, "CUSTOMER_SUPPORT");
        UUID secret = insert("FAILED", "GUEST", false, 3);
        jdbc.sql("update notification set expires_at = now() + interval '1 hour' where id = :id")
            .param("id", secret).update();
        support.browser().post(BASE + "/" + secret + "/resend", "").andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("NOTIFICATION_NOT_RESENDABLE"));
        UUID staff = insert("FAILED", "STAFF", false, 3);
        support.browser().get(BASE + "/" + staff).andExpect(status().isNotFound());
        support.browser().post(BASE + "/" + staff + "/resend", "").andExpect(status().isNotFound());
        UUID sent = insert("SENT", "GUEST", false, 1);
        support.browser().post(BASE + "/" + sent + "/resend", "").andExpect(status().isConflict());
    }

    @Test
    void concurrentResendsQueueTheMessageOnce() throws Exception {
        StaffLogin.Signed first = StaffLogin.signedIn(mvc, accounts, "CUSTOMER_SUPPORT");
        StaffLogin.Signed second = StaffLogin.signedIn(mvc, accounts, "CUSTOMER_SUPPORT");
        UUID id = insert("FAILED", "GUEST", false, 3);
        List<Callable<Integer>> calls = List.of(
                () -> first.browser().post(BASE + "/" + id + "/resend", "").andReturn().getResponse().getStatus(),
                () -> second.browser().post(BASE + "/" + id + "/resend", "").andReturn().getResponse().getStatus());
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            List<Future<Integer>> futures = new ArrayList<>();
            for (Callable<Integer> call : calls) {
                futures.add(pool.submit(() -> {
                    start.await();
                    return call.call();
                }));
            }
            start.countDown();
            List<Integer> statuses = new ArrayList<>();
            for (Future<Integer> f : futures) {
                statuses.add(f.get());
            }
            assertThat(statuses).containsExactlyInAnyOrder(200, 409);
        } finally {
            pool.shutdownNow();
        }
        assertThat(jdbc.sql("select resend_count from notification where id = :id").param("id", id)
            .query(Integer.class).single()).isEqualTo(1);
    }
}
