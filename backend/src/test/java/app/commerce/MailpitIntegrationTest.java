package app.commerce;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import com.jayway.jsonpath.JsonPath;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;

/**
 * Integration tests with the local delivery adapter enabled ({@code dev-notifications}) and a real Mailpit, the same
 * image as docker-compose.yml. Messages are read back through Mailpit's HTTP API.
 */
@ActiveProfiles({"test", "dev-notifications"})
public abstract class MailpitIntegrationTest extends PostgresIntegrationTest {

    public static final String MAILPIT_IMAGE = "axllent/mailpit:v1.34.1";

    @SuppressWarnings("resource")
    protected static final GenericContainer<?> MAILPIT = new GenericContainer<>(MAILPIT_IMAGE)
            .withExposedPorts(1025, 8025)
            .waitingFor(Wait.forHttp("/readyz").forPort(8025));

    static {
        MAILPIT.start();
    }

    @DynamicPropertySource
    static void mailProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.mail.host", MAILPIT::getHost);
        registry.add("spring.mail.port", () -> MAILPIT.getMappedPort(1025));
    }

    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    protected static String mailpit(String method, String path) throws Exception {
        URI uri = URI.create("http://" + MAILPIT.getHost() + ":" + MAILPIT.getMappedPort(8025) + path);
        HttpResponse<String> response = HTTP.send(HttpRequest.newBuilder(uri).method(method,
                HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString());
        return response.body();
    }

    /** Text bodies of the messages sent to an address, newest first. */
    protected static List<String> messagesTo(String address) throws Exception {
        String list = mailpit("GET", "/api/v1/search?query=" + java.net.URLEncoder.encode("to:" + address,
                java.nio.charset.StandardCharsets.UTF_8));
        List<String> ids = JsonPath.read(list, "$.messages[*].ID");
        return ids.stream().map(id -> {
            try {
                Map<String, Object> message = JsonPath.read(mailpit("GET", "/api/v1/message/" + id), "$");
                return (String) message.get("Text");
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }).toList();
    }
}
