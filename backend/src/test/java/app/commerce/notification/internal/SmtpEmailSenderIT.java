package app.commerce.notification.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.Properties;

import app.commerce.MailpitIntegrationTest;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;

/**
 * AWS-01: the production SMTP transport against a local SMTP server that, like Amazon SES SMTP, requires STARTTLS
 * and authentication (Mailpit with a generated certificate). This verifies the transport settings, the sender name,
 * UTF-8 content, and failure classification; it is not a delivery test against Amazon SES (AWS-08).
 */
class SmtpEmailSenderIT {

    @SuppressWarnings("resource")
    static final GenericContainer<?> SMTP = new GenericContainer<>(MailpitIntegrationTest.MAILPIT_IMAGE)
        .withEnv("MP_SMTP_TLS_CERT", "sans:localhost")
        .withEnv("MP_SMTP_TLS_KEY", "sans:localhost")
        .withEnv("MP_SMTP_REQUIRE_STARTTLS", "true")
        .withEnv("MP_SMTP_AUTH", "smtp-user:smtp-secret")
        .withExposedPorts(1025, 8025)
        .waitingFor(Wait.forHttp("/readyz").forPort(8025));

    @BeforeAll
    static void start() {
        SMTP.start();
    }

    @AfterAll
    static void stop() {
        SMTP.stop();
    }

    static JavaMailSenderImpl transport(String password, boolean startTls) {
        JavaMailSenderImpl mail = new JavaMailSenderImpl();
        mail.setHost(SMTP.getHost());
        mail.setPort(SMTP.getMappedPort(1025));
        mail.setUsername("smtp-user");
        mail.setPassword(password);
        Properties p = mail.getJavaMailProperties();
        p.put("mail.smtp.auth", "true");
        p.put("mail.smtp.starttls.enable", String.valueOf(startTls));
        p.put("mail.smtp.starttls.required", String.valueOf(startTls));
        // The test certificate is self-signed; production keeps certificate and host checks (no trust override).
        p.put("mail.smtp.ssl.trust", SMTP.getHost());
        p.put("mail.smtp.connectiontimeout", "5000");
        p.put("mail.smtp.timeout", "5000");
        p.put("mail.smtp.writetimeout", "5000");
        return mail;
    }

    @Test
    void sendsOverStartTlsWithAuthenticationAndTheSenderName() throws Exception {
        SmtpEmailSender sender = new SmtpEmailSender(transport("smtp-secret", true), "no-reply@shop.example.test",
                "ហាង Shop");
        sender.send("buyer@example.test", "ការបញ្ជាទិញ Order ABCD-1234-XY", "សូមអរគុណ Thank you");
        String list = http("/api/v1/search?query=to:buyer@example.test");
        String id = JsonPath.read(list, "$.messages[0].ID");
        Map<String, Object> message = JsonPath.read(http("/api/v1/message/" + id), "$");
        assertThat(JsonPath.<String>read(message, "$.From.Address")).isEqualTo("no-reply@shop.example.test");
        assertThat(JsonPath.<String>read(message, "$.From.Name")).isEqualTo("ហាង Shop");
        assertThat(JsonPath.<String>read(message, "$.Subject")).isEqualTo("ការបញ្ជាទិញ Order ABCD-1234-XY");
        assertThat(JsonPath.<String>read(message, "$.Text")).contains("សូមអរគុណ");
    }

    @Test
    void failuresAreClassifiedForTheOutboxRetry() {
        SmtpEmailSender wrongPassword = new SmtpEmailSender(transport("wrong", true), "no-reply@shop.example.test", "");
        assertThatThrownBy(() -> wrongPassword.send("a@example.test", "s", "b"))
            .isInstanceOfSatisfying(EmailSender.DeliveryException.class, e -> {
                assertThat(e.category()).isEqualTo("CHANNEL_AUTHENTICATION");
                assertThat(e.permanent()).isFalse();
            });
        // With STARTTLS required (the production setting) a server that offers no TLS is refused: nothing is sent
        // in clear text.
        try (GenericContainer<?> plainServer = new GenericContainer<>(MailpitIntegrationTest.MAILPIT_IMAGE)
                .withExposedPorts(1025, 8025).waitingFor(Wait.forHttp("/readyz").forPort(8025))) {
            plainServer.start();
            JavaMailSenderImpl toPlain = transport("smtp-secret", true);
            toPlain.setPort(plainServer.getMappedPort(1025));
            assertThatThrownBy(() -> new SmtpEmailSender(toPlain, "no-reply@shop.example.test", "")
                .send("a@example.test", "s", "b")).isInstanceOf(EmailSender.DeliveryException.class);
        }
        JavaMailSenderImpl down = transport("smtp-secret", true);
        down.setPort(1);
        assertThatThrownBy(() -> new SmtpEmailSender(down, "no-reply@shop.example.test", "").send("a@example.test",
                "s", "b")).isInstanceOfSatisfying(EmailSender.DeliveryException.class, e -> {
                    assertThat(e.category()).isEqualTo("CHANNEL_UNAVAILABLE");
                    assertThat(e.permanent()).isFalse();
                });
        assertThatThrownBy(() -> new SmtpEmailSender(transport("x", true), "", ""))
            .isInstanceOf(IllegalStateException.class);
    }

    static String http(String path) throws Exception {
        URI uri = URI.create("http://" + SMTP.getHost() + ":" + SMTP.getMappedPort(8025) + path);
        return HttpClient.newHttpClient().send(HttpRequest.newBuilder(uri).build(),
                HttpResponse.BodyHandlers.ofString()).body();
    }
}
