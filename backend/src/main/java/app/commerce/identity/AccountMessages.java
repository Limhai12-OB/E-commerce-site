package app.commerce.identity;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Messages the identity module needs delivered (recovery links, security notices). Defined here and implemented by the
 * notification module, which depends on identity (MODULE_DESIGN.md), so identity never depends on notification.
 * Messages are queued in the caller's transaction (transactional outbox) and sent afterwards.
 */
public interface AccountMessages {

    /** Whether an email delivery channel is configured. The production channel is not decided (UBD-25). */
    boolean emailAvailable();

    /** Queues an email in the current transaction; a repeated deduplication key is ignored. */
    void queueEmail(Message message);

    /**
     * @param payload  values for the template; never secrets
     * @param secret   a short-lived secret (recovery token), encrypted at rest and erased after delivery; needs
     *                 {@code expiresAt}
     */
    record Message(String dedupKey, Recipient recipient, UUID recipientId, String eventType, String locale,
            String destination, Map<String, Object> payload, String secret, Instant expiresAt) {
    }

    enum Recipient {
        CUSTOMER,
        STAFF
    }
}
