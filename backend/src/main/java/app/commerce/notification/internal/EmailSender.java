package app.commerce.notification.internal;

/**
 * A delivery channel for email. Only the local development adapter ({@link MailpitEmailSender}, profile
 * {@code dev-notifications}) exists; the production provider is not decided (UBD-25) and no paid service is selected.
 * Without a bean of this type the email channel is unavailable and nothing is sent.
 */
interface EmailSender {

    void send(String to, String subject, String body) throws DeliveryException;

    /** A delivery failure; {@code permanent} failures are not retried. */
    final class DeliveryException extends Exception {

        private final boolean permanent;
        private final String category;

        DeliveryException(String category, boolean permanent, Throwable cause) {
            super(category, cause);
            this.category = category;
            this.permanent = permanent;
        }

        boolean permanent() {
            return permanent;
        }

        String category() {
            return category;
        }
    }
}
