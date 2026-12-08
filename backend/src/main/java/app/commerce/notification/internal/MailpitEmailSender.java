package app.commerce.notification.internal;

import org.springframework.context.annotation.Profile;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.mail.MailParseException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * Local delivery to Mailpit (a development mail catcher started by the repository's {@code docker-compose.yml}), active only with the
 * {@code dev-notifications} profile. ProductionSafetyCheck refuses to start production with this profile, so
 * production never falls back to it.
 */
@Component
@Profile("dev-notifications")
class MailpitEmailSender implements EmailSender {

    private final JavaMailSender mail;
    private final String from;

    MailpitEmailSender(JavaMailSender mail,
            @org.springframework.beans.factory.annotation.Value("${app.notifications.from:no-reply@localhost}")
            String from) {
        this.mail = mail;
        this.from = from;
    }

    @Override
    public void send(String to, String subject, String body) throws DeliveryException {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        try {
            mail.send(message);
        } catch (MailParseException e) {
            throw new DeliveryException("INVALID_MESSAGE", true, e);
        } catch (MailAuthenticationException e) {
            throw new DeliveryException("CHANNEL_AUTHENTICATION", false, e);
        } catch (MailException e) {
            throw new DeliveryException("CHANNEL_UNAVAILABLE", false, e);
        }
    }
}
