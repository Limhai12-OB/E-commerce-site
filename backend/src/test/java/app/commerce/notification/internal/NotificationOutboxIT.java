package app.commerce.notification.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import app.commerce.MailpitIntegrationTest;
import app.commerce.TestAccounts;
import app.commerce.TestClock;
import app.commerce.identity.AccountMessages;
import app.commerce.shared.crypto.SecretBox;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.support.TransactionTemplate;

/** The notification outbox and its worker (DATA_DICTIONARY.md Section 5.14) with a real Mailpit. */
class NotificationOutboxIT extends MailpitIntegrationTest {

    @Autowired
    AccountMessages messages;

    @Autowired
    DeliveryWorker worker;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TransactionTemplate transactions;

    @Autowired
    TestAccounts accounts;

    @Autowired
    TestClock clock;

    @Autowired
    SecretBox secretBox;

    AccountMessages.Message message(TestAccounts.Customer customer, String secret, Instant expiresAt) {
        return new AccountMessages.Message("test:" + UUID.randomUUID(), AccountMessages.Recipient.CUSTOMER, customer.id(),
                secret == null ? "CUSTOMER_PASSWORD_CHANGED" : "CUSTOMER_RECOVERY", "en", customer.email(),
                secret == null ? Map.of() : Map.of("linkBase", "https://shop.example.test/en/account-recovery#token=",
                    "validMinutes", 30), secret, expiresAt);
    }

    String state(String dedupKey) {
        return jdbc.sql("select state from notification where dedup_key = :k").param("k", dedupKey).query(String.class)
            .single();
    }

    @Test
    void messagesAreQueuedOnlyInsideATransactionAndDisappearWithItsRollback() {
        TestAccounts.Customer customer = accounts.customer();
        assertThatThrownBy(() -> messages.queueEmail(message(customer, null, null)))
            .isInstanceOf(IllegalTransactionStateException.class);
        AccountMessages.Message rolledBack = message(customer, null, null);
        transactions.executeWithoutResult(status -> {
            messages.queueEmail(rolledBack);
            status.setRollbackOnly();
        });
        assertThat(jdbc.sql("select count(*) from notification where dedup_key = :k").param("k", rolledBack.dedupKey())
            .query(Integer.class).single()).isZero();
    }

    @Test
    void secretsAreEncryptedAtRestDeliveredOnceAndThenErased() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        String secret = "s3cr3t-" + UUID.randomUUID();
        AccountMessages.Message queued = message(customer, secret, clock.instant().plus(Duration.ofMinutes(30)));
        transactions.executeWithoutResult(status -> {
            messages.queueEmail(queued);
            messages.queueEmail(queued); // the same deduplication key is ignored
        });
        byte[] stored = jdbc.sql("select secret_ciphertext from notification where dedup_key = :k")
            .param("k", queued.dedupKey()).query(byte[].class).single();
        assertThat(new String(stored, StandardCharsets.ISO_8859_1)).doesNotContain(secret);
        assertThat(jdbc.sql("select payload::text from notification where dedup_key = :k").param("k", queued.dedupKey())
            .query(String.class).single()).doesNotContain(secret);

        worker.run();
        worker.run();
        assertThat(state(queued.dedupKey())).isEqualTo("SENT");
        assertThat(jdbc.sql("select secret_ciphertext is null from notification where dedup_key = :k")
            .param("k", queued.dedupKey()).query(Boolean.class).single()).isTrue();
        assertThat(messagesTo(customer.email())).singleElement().asString().contains(secret);
    }

    @Test
    void anExpiredSecretIsNeverSent() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        AccountMessages.Message queued = message(customer, "expiring", clock.instant().plus(Duration.ofSeconds(5)));
        transactions.executeWithoutResult(status -> messages.queueEmail(queued));
        clock.advance(Duration.ofSeconds(10));
        worker.run();
        assertThat(state(queued.dedupKey())).isEqualTo("EXPIRED");
        assertThat(messagesTo(customer.email())).isEmpty();
    }

    @Test
    void concurrentWorkersClaimEachMessageOnce() throws Exception {
        List<String> keys = new ArrayList<>();
        transactions.executeWithoutResult(status -> {
            for (int i = 0; i < 12; i++) {
                AccountMessages.Message m = message(accounts.customer(), null, null);
                keys.add(m.dedupKey());
                messages.queueEmail(m);
            }
        });
        ConcurrentLinkedQueue<UUID> claimed = new ConcurrentLinkedQueue<>();
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(4);
        try {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                futures.add(pool.submit(() -> {
                    start.await();
                    worker.claim().forEach(c -> claimed.add(c.id()));
                    return null;
                }));
            }
            start.countDown();
            for (Future<?> f : futures) {
                f.get();
            }
        } finally {
            pool.shutdownNow();
        }
        assertThat(claimed).doesNotHaveDuplicates();
        List<UUID> ours = jdbc.sql("select id from notification where dedup_key in (:k)").param("k", keys)
            .query(UUID.class).list();
        assertThat(claimed).containsAll(ours);
    }

    @Test
    void failedDeliveriesAreRetriedThenGivenUpWithoutKeepingTheSecret() {
        TestAccounts.Customer customer = accounts.customer();
        AccountMessages.Message queued = message(customer, "retry-secret", clock.instant().plus(Duration.ofHours(6)));
        transactions.executeWithoutResult(status -> messages.queueEmail(queued));
        EmailSender failing = (to, subject, body) -> {
            throw new EmailSender.DeliveryException("CHANNEL_UNAVAILABLE", false, null);
        };
        EmailSender discard = (to, subject, body) -> { };
        for (int attempt = 1; attempt <= DeliveryWorker.MAX_ATTEMPTS; attempt++) {
            DeliveryWorker.Claimed ours = claimOurs(queued.dedupKey(), discard);
            assertThat(ours).as("attempt %d", attempt).isNotNull();
            worker.deliver(failing, ours);
            clock.advance(Duration.ofMinutes(70));
            if (attempt < DeliveryWorker.MAX_ATTEMPTS) {
                assertThat(state(queued.dedupKey())).isEqualTo("PENDING");
            }
        }
        assertThat(state(queued.dedupKey())).isEqualTo("FAILED");
        assertThat(jdbc.sql("select secret_ciphertext is null and last_error_category = 'CHANNEL_UNAVAILABLE'"
                + " from notification where dedup_key = :k").param("k", queued.dedupKey()).query(Boolean.class).single())
            .isTrue();
    }

    /** Task 20A: a permanent transport failure (for example a refused address) ends the message at once, no retry. */
    @Test
    void aPermanentFailureIsNotRetried() {
        TestAccounts.Customer customer = accounts.customer();
        AccountMessages.Message queued = message(customer, "permanent-secret", clock.instant().plus(Duration.ofHours(6)));
        transactions.executeWithoutResult(status -> messages.queueEmail(queued));
        EmailSender refusing = (to, subject, body) -> {
            throw new EmailSender.DeliveryException("RECIPIENT_REJECTED", true, null);
        };
        worker.deliver(refusing, claimOurs(queued.dedupKey(), (to, subject, body) -> { }));
        assertThat(state(queued.dedupKey())).isEqualTo("FAILED");
        assertThat(jdbc.sql("""
                select n.secret_ciphertext is null and n.last_error_category = 'RECIPIENT_REJECTED'
                    and (select count(*) from notification_attempt a where a.notification_id = n.id) = 1
                from notification n where dedup_key = :k""").param("k", queued.dedupKey()).query(Boolean.class)
            .single()).isTrue();
    }

    /** Claims batches until this test's message is among them; messages left by other tests are discarded. */
    private DeliveryWorker.Claimed claimOurs(String dedupKey, EmailSender discard) {
        for (int round = 0; round < 20; round++) {
            DeliveryWorker.Claimed found = null;
            for (DeliveryWorker.Claimed claimed : worker.claim()) {
                if (claimed.dedupKey().equals(dedupKey)) {
                    found = claimed;
                } else {
                    worker.deliver(discard, claimed);
                }
            }
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    @Test
    void theDatabaseRefusesASentMessageThatStillCarriesASecret() {
        TestAccounts.Customer customer = accounts.customer();
        AccountMessages.Message queued = message(customer, "x", clock.instant().plus(Duration.ofMinutes(5)));
        transactions.executeWithoutResult(status -> messages.queueEmail(queued));
        assertThatThrownBy(() -> jdbc.sql("update notification set state = 'SENT' where dedup_key = :k")
            .param("k", queued.dedupKey()).update()).hasMessageContaining("notification_secret_cleared_check");
    }
}
