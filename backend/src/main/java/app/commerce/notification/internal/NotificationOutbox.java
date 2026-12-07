package app.commerce.notification.internal;

import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.Objects;
import java.util.Optional;

import app.commerce.identity.AccountMessages;
import app.commerce.notification.Notifications;
import app.commerce.notification.OutboundMessage;
import app.commerce.shared.crypto.SecretBox;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

@Service
class NotificationOutbox implements Notifications, AccountMessages {

    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final SecretBox secretBox;
    private final ObjectProvider<EmailSender> email;

    NotificationOutbox(JdbcClient jdbc, JsonMapper json, SecretBox secretBox, ObjectProvider<EmailSender> email) {
        this.jdbc = jdbc;
        this.json = json;
        this.secretBox = secretBox;
        this.email = email;
    }

    @Override
    public boolean available(Channel channel) {
        return switch (channel) {
            case EMAIL -> email.getIfAvailable() != null;
        };
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void enqueue(OutboundMessage message) {
        Objects.requireNonNull(message.dedupKey(), "dedupKey");
        if (message.secret() != null && message.expiresAt() == null) {
            throw new IllegalArgumentException("A message with a secret needs an expiry");
        }
        // The row id is not known before the insert; the secret is bound to the deduplication key instead.
        byte[] box = message.secret() == null ? null
                : secretBox.encrypt(message.secret().getBytes(StandardCharsets.UTF_8), context(message.dedupKey()));
        jdbc.sql("""
                insert into notification (dedup_key, recipient_type, customer_id, staff_id, event_type, channel, locale,
                    destination, payload, secret_ciphertext, next_attempt_at, expires_at)
                values (:dedup, :recipientType, :customer, :staff, :event, :channel, :locale, :destination,
                    cast(:payload as jsonb), :secret, now(), :expires)
                on conflict (dedup_key) do nothing""")
            .param("dedup", message.dedupKey()).param("recipientType", message.recipient().name())
            .param("customer", message.recipient() == OutboundMessage.Recipient.CUSTOMER ? message.recipientId() : null)
            .param("staff", message.recipient() == OutboundMessage.Recipient.STAFF ? message.recipientId() : null)
            .param("event", message.eventType()).param("channel", message.channel().name())
            .param("locale", message.locale()).param("destination", message.destination())
            .param("payload", json.writeValueAsString(message.payload())).param("secret", box)
            .param("expires", Optional.ofNullable(message.expiresAt()).map(Timestamp::from).orElse(null))
            .update();
    }

    @Override
    public boolean emailAvailable() {
        return available(Channel.EMAIL);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void queueEmail(AccountMessages.Message message) {
        enqueue(new OutboundMessage(message.dedupKey(), OutboundMessage.Recipient.valueOf(message.recipient().name()),
                message.recipientId(), message.eventType(), Channel.EMAIL, message.locale(), message.destination(),
                message.payload(), message.secret(), message.expiresAt()));
    }

    static String context(String dedupKey) {
        return "notification:" + dedupKey;
    }
}
