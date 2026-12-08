package app.commerce.notification.internal;

import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import app.commerce.shared.crypto.SecretBox;
import app.commerce.shared.jobs.ScheduledJobs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Sends queued messages. A batch is claimed with {@code FOR UPDATE SKIP LOCKED} and a lease ({@code claimed_until}),
 * so several application instances never send the same message at the same time, and a message claimed by an instance
 * that stopped is picked up again after the lease. Delivery is at least once: a crash between sending and recording
 * can repeat a message. At most {@link #MAX_ATTEMPTS} attempts with growing delays; a message is never sent after it
 * expired. Only the failure category is stored, never the address or the content of the error.
 *
 * <p>Task 19A: each attempt is recorded in {@code notification_attempt}. Outcomes are written only while this worker
 * still holds the claim ({@code state = 'SENDING'} and the attempt number it claimed), so an instance whose lease ran
 * out cannot overwrite the outcome of the instance that took the message over. A message whose lease ran out after
 * its last allowed attempt is marked FAILED (INTERRUPTED) instead of being tried again. A manual resend starts a new
 * budget of attempts ({@code attempt_base}).
 */
@Component
class DeliveryWorker {

    private static final Logger log = LoggerFactory.getLogger(DeliveryWorker.class);

    static final int MAX_ATTEMPTS = 3;
    static final int BATCH = 20;
    static final Duration LEASE = Duration.ofMinutes(2);

    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final SecretBox secretBox;
    private final ObjectProvider<EmailSender> email;
    private final TransactionTemplate transactions;
    private final Clock clock;
    private final ScheduledJobs jobs;

    DeliveryWorker(JdbcClient jdbc, JsonMapper json, SecretBox secretBox, ObjectProvider<EmailSender> email,
            TransactionTemplate transactions, Clock clock, ScheduledJobs jobs) {
        this.jobs = jobs;
        this.jdbc = jdbc;
        this.json = json;
        this.secretBox = secretBox;
        this.email = email;
        this.transactions = transactions;
        this.clock = clock;
    }

    record Claimed(UUID id, String dedupKey, String eventType, String locale, String destination, String payload,
            byte[] secret, Instant expiresAt, int attempts, int attemptBase) {

        /** Attempts made since the message was queued or last resent. */
        int budgetUsed() {
            return attempts - attemptBase;
        }
    }

    @Scheduled(fixedDelayString = "${app.notifications.poll-interval:5s}", initialDelayString = "10s")
    void run() {
        jobs.run("notification-delivery", this::deliverBatch);
    }

    /** One polling round; returns the number of messages handled. */
    int deliverBatch() {
        int handled = expire() + interrupted();
        EmailSender sender = email.getIfAvailable();
        if (sender == null) {
            return handled;
        }
        List<Claimed> batch = claim();
        for (Claimed message : batch) {
            deliver(sender, message);
        }
        return handled + batch.size();
    }

    /**
     * Messages whose claim ran out after their last allowed attempt (the instance stopped while sending): FAILED with
     * the category INTERRUPTED, never tried again automatically. The message may or may not have been sent.
     */
    int interrupted() {
        return jdbc.sql("""
                update notification set state = 'FAILED', secret_ciphertext = null, claimed_until = null,
                    last_error_category = 'INTERRUPTED'
                where state = 'SENDING' and claimed_until < :now and attempts - attempt_base >= :max""")
            .param("now", Timestamp.from(clock.instant())).param("max", MAX_ATTEMPTS).update();
    }

    /** Marks unsent messages whose secret has expired, and erases the secret. */
    int expire() {
        return jdbc.sql("""
                update notification set state = 'EXPIRED', secret_ciphertext = null, claimed_until = null
                where state in ('PENDING', 'SENDING') and expires_at is not null and expires_at <= :now""")
            .param("now", Timestamp.from(clock.instant())).update();
    }

    List<Claimed> claim() {
        Instant now = clock.instant();
        return transactions.execute(status -> jdbc.sql("""
                update notification n set state = 'SENDING', claimed_until = :lease, attempts = n.attempts + 1
                where n.id in (
                    select id from notification
                    where channel = 'EMAIL' and destination is not null
                      and ((state = 'PENDING' and next_attempt_at <= :now)
                           or (state = 'SENDING' and claimed_until < :now and attempts - attempt_base < :max))
                      and (expires_at is null or expires_at > :now)
                    order by next_attempt_at
                    limit :batch
                    for update skip locked)
                returning n.id, n.dedup_key, n.event_type, n.locale, n.destination, n.payload::text, n.secret_ciphertext,
                    n.expires_at, n.attempts, n.attempt_base""")
            .param("lease", Timestamp.from(now.plus(LEASE))).param("now", Timestamp.from(now)).param("batch", BATCH)
            .param("max", MAX_ATTEMPTS)
            .query((rs, n) -> new Claimed(rs.getObject(1, UUID.class), rs.getString(2), rs.getString(3),
                    rs.getString(4), rs.getString(5), rs.getString(6), rs.getBytes(7),
                    rs.getTimestamp(8) == null ? null : rs.getTimestamp(8).toInstant(), rs.getInt(9), rs.getInt(10)))
            .list());
    }

    void deliver(EmailSender sender, Claimed message) {
        try {
            String secret = message.secret() == null ? null
                    : new String(secretBox.decrypt(message.secret(), NotificationOutbox.context(message.dedupKey())),
                            StandardCharsets.UTF_8);
            Map<String, Object> payload = json.readValue(message.payload(), new TypeReference<Map<String, Object>>() {
            });
            MessageTemplates.Rendered rendered = MessageTemplates.render(message.eventType(), message.locale(),
                    payload, secret);
            sender.send(message.destination(), rendered.subject(), rendered.body());
            transactions.executeWithoutResult(status -> {
                int updated = jdbc.sql("""
                        update notification set state = 'SENT', sent_at = :now, secret_ciphertext = null,
                            claimed_until = null, last_error_category = null
                        where id = :id and state = 'SENDING' and attempts = :attempt""")
                    .param("now", Timestamp.from(clock.instant())).param("id", message.id())
                    .param("attempt", message.attempts()).update();
                if (updated == 1) {
                    attempt(message, "SENT", null);
                }
            });
        } catch (EmailSender.DeliveryException e) {
            failed(message, e.category(), e.permanent());
        } catch (RuntimeException e) {
            log.warn("Notification {} could not be prepared: {}", message.id(), e.getClass().getSimpleName());
            failed(message, "TEMPLATE_ERROR", true);
        }
    }

    private void failed(Claimed message, String category, boolean permanent) {
        boolean last = permanent || message.budgetUsed() >= MAX_ATTEMPTS;
        Instant retryAt = clock.instant().plus(Duration.ofMinutes(1L << Math.min(message.budgetUsed(), 6)));
        transactions.executeWithoutResult(status -> {
            int updated;
            if (last) {
                updated = jdbc.sql("""
                        update notification set state = 'FAILED', secret_ciphertext = null, claimed_until = null,
                            last_error_category = :category
                        where id = :id and state = 'SENDING' and attempts = :attempt""")
                    .param("category", category).param("id", message.id()).param("attempt", message.attempts())
                    .update();
            } else {
                updated = jdbc.sql("""
                        update notification set state = 'PENDING', claimed_until = null, next_attempt_at = :retry,
                            last_error_category = :category
                        where id = :id and state = 'SENDING' and attempts = :attempt""")
                    .param("retry", Timestamp.from(retryAt)).param("category", category).param("id", message.id())
                    .param("attempt", message.attempts()).update();
            }
            if (updated == 1) {
                attempt(message, last ? "FAILED" : "RETRY_SCHEDULED", category);
            }
        });
        if (last) {
            log.warn("Notification {} failed permanently: {}", message.id(), category);
        }
    }

    private void attempt(Claimed message, String outcome, String category) {
        jdbc.sql("""
                insert into notification_attempt (notification_id, attempt_number, attempted_at, outcome, error_category)
                values (:id, :number, :now, :outcome, :category)
                on conflict (notification_id, attempt_number) do nothing""")
            .param("id", message.id()).param("number", message.attempts())
            .param("now", Timestamp.from(clock.instant())).param("outcome", outcome).param("category", category)
            .update();
    }
}
