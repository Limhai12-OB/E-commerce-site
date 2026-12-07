package app.commerce.notification;

/**
 * The notification outbox (DATA_DICTIONARY.md Section 5.14). Messages are written in the caller's transaction and
 * delivered afterwards by a worker, so a message is sent only if the business change committed, and a delivery
 * failure never undoes it. Secrets carried by a message (a recovery link) are encrypted and erased once the message is
 * sent, has failed, or has expired.
 *
 * <p>The production email channel is not decided (UBD-25). Without a configured channel {@link #available} is false
 * and callers refuse operations that depend on it ({@code CHANNEL_NOT_CONFIGURED}) instead of pretending to send.
 */
public interface Notifications {

    boolean available(Channel channel);

    /** Queues a message in the current transaction; a repeated deduplication key is ignored. */
    void enqueue(OutboundMessage message);

    enum Channel {
        EMAIL
    }
}
