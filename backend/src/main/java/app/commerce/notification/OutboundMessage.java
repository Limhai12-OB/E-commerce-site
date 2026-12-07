package app.commerce.notification;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * A message to queue. {@code payload} holds only what the template needs and never secrets; {@code secret}, when
 * present, is encrypted at rest and requires {@code expiresAt}.
 */
public record OutboundMessage(String dedupKey, Recipient recipient, UUID recipientId, String eventType,
        Notifications.Channel channel, String locale, String destination, Map<String, Object> payload, String secret,
        Instant expiresAt) {

    public enum Recipient {
        CUSTOMER,
        GUEST,
        STAFF
    }
}
