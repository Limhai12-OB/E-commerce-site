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

    DeliveryWorker(JdbcClient jdbc, JsonMapper json, SecretBox secretBox, ObjectProvider<EmailSender> email,
            TransactionTemplate transactions, Clock clock) {
        this.jdbc = jdbc;
        this.json = json;
        this.secretBox = secretBox;
        this.email = email;
        this.transactions = transactions;
        this.clock = clock;
    }

    record Claimed(UUID id, String dedupKey, String eventType, String locale, String destination, String payload,
            byte[] secret, Instant expiresAt, int attempts) {
    }

    @Scheduled(fixedDelayString = "${app.notifications.poll-interval:5s}", initialDelayString = "10s")
    void run() {
        expire();
        EmailSender sender = email.getIfAvailable();
        if (sender == null) {
            return;
        }
        for (Claimed message : claim()) {
            deliver(sender, message);
        }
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
                           or (state = 'SENDING' and claimed_until < :now))
                      and (expires_at is null or expires_at > :now)
                    order by next_attempt_at
                    limit :batch
                    for update skip locked)
                returning n.id, n.dedup_key, n.event_type, n.locale, n.destination, n.payload::text, n.secret_ciphertext,
                    n.expires_at, n.attempts""")
            .param("lease", Timestamp.from(now.plus(LEASE))).param("now", Timestamp.from(now)).param("batch", BATCH)
            .query((rs, n) -> new Claimed(rs.getObject(1, UUID.class), rs.getString(2), rs.getString(3),
                    rs.getString(4), rs.getString(5), rs.getString(6), rs.getBytes(7),
                    rs.getTimestamp(8) == null ? null : rs.getTimestamp(8).toInstant(), rs.getInt(9)))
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
            jdbc.sql("""
                    update notification set state = 'SENT', sent_at = :now, secret_ciphertext = null,
                        claimed_until = null, last_error_category = null where id = :id and state = 'SENDING'""")
                .param("now", Timestamp.from(clock.instant())).param("id", message.id()).update();
        } catch (EmailSender.DeliveryException e) {
            failed(message, e.category(), e.permanent());
        } catch (RuntimeException e) {
            log.warn("Notification {} could not be prepared: {}", message.id(), e.getClass().getSimpleName());
            failed(message, "TEMPLATE_ERROR", true);
        }
    }

    private void failed(Claimed message, String category, boolean permanent) {
        boolean last = permanent || message.attempts() >= MAX_ATTEMPTS;
        Instant retryAt = clock.instant().plus(Duration.ofMinutes(1L << Math.min(message.attempts(), 6)));
        if (last) {
            jdbc.sql("""
                    update notification set state = 'FAILED', secret_ciphertext = null, claimed_until = null,
                        last_error_category = :category where id = :id""")
                .param("category", category).param("id", message.id()).update();
            log.warn("Notification {} failed permanently: {}", message.id(), category);
        } else {
            jdbc.sql("""
                    update notification set state = 'PENDING', claimed_until = null, next_attempt_at = :retry,
                        last_error_category = :category where id = :id""")
                .param("retry", Timestamp.from(retryAt)).param("category", category).param("id", message.id())
                .update();
        }
    }
}
