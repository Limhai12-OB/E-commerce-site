package app.commerce.notification.internal;

import java.io.UnsupportedEncodingException;

import jakarta.mail.MessagingException;
import jakarta.mail.SendFailedException;
import jakarta.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.mail.MailParseException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

/**
 * Production email transport over SMTP (AWS-01): Amazon SES SMTP (owner-approved provider, UBD-25 in part) or another
 * SMTP relay, configured entirely through {@code spring.mail.*} (host, port, username, password, STARTTLS or implicit
 * TLS, timeouts). Active only with {@code app.notifications.email.transport=smtp} and never together with the
 * development Mailpit sender. Messages come from the notification outbox (Task 19A), whose worker retries temporary
 * failures with backoff; a permanent failure (malformed message, every recipient rejected) is not retried.
 * ProductionSafetyCheck requires TLS and authentication in production.
 */
@Component
@Profile("!dev-notifications")
@ConditionalOnProperty(name = "app.notifications.email.transport", havingValue = "smtp")
class SmtpEmailSender implements EmailSender {

    private final JavaMailSender mail;
    private final String from;
    private final String fromName;

    SmtpEmailSender(JavaMailSender mail, @Value("${app.notifications.from}") String from,
            @Value("${app.notifications.from-name:}") String fromName) {
        if (from == null || from.isBlank() || !from.contains("@")) {
            throw new IllegalStateException("app.notifications.from (APP_MAIL_FROM) must be a sender address");
        }
        this.mail = mail;
        this.from = from.trim();
        this.fromName = fromName == null ? "" : fromName.trim();
    }

    @Override
    public void send(String to, String subject, String body) throws DeliveryException {
        MimeMessage message = mail.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
            if (fromName.isEmpty()) {
                helper.setFrom(from);
            } else {
                helper.setFrom(from, fromName);
            }
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, false);
        } catch (MessagingException | UnsupportedEncodingException e) {
            throw new DeliveryException("INVALID_MESSAGE", true, e);
        }
        try {
            mail.send(message);
        } catch (MailParseException e) {
            throw new DeliveryException("INVALID_MESSAGE", true, e);
        } catch (MailAuthenticationException e) {
            throw new DeliveryException("CHANNEL_AUTHENTICATION", false, e);
        } catch (MailSendException e) {
            throw recipientRejected(e) ? new DeliveryException("RECIPIENT_REJECTED", true, e)
                    : new DeliveryException("CHANNEL_UNAVAILABLE", false, e);
        } catch (MailException e) {
            throw new DeliveryException("CHANNEL_UNAVAILABLE", false, e);
        }
    }

    /** Every recipient refused by the server (a 5xx answer to RCPT): retrying cannot help. */
    private static boolean recipientRejected(MailSendException e) {
        for (Exception failure : e.getFailedMessages().values()) {
            if (failure instanceof SendFailedException sent && sent.getInvalidAddresses() != null
                    && sent.getInvalidAddresses().length > 0
                    && (sent.getValidSentAddresses() == null || sent.getValidSentAddresses().length == 0)
                    && (sent.getValidUnsentAddresses() == null || sent.getValidUnsentAddresses().length == 0)) {
                return true;
            }
        }
        return false;
    }
}
