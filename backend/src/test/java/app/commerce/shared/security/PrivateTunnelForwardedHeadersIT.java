package app.commerce.shared.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

import app.commerce.PostgresIntegrationTest;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;

/**
 * AWS-07.2 with a real Tomcat and the production forwarded-header handling ({@code server.forward-headers-strategy=
 * native}). The test client connects from 127.0.0.1, which this context pins as the trusted proxy (in production:
 * Nginx at 172.30.0.10), so its {@code X-Forwarded-*} headers play the part of Nginx's: the private listener sends
 * {@code X-Forwarded-For: 172.30.0.1} and {@code X-Forwarded-Port: 8443}; the public listener sends the internet
 * client's address and port 443. {@link UntrustedProxyForwardedHeadersIT} shows the same headers from an untrusted
 * peer being ignored.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {"server.forward-headers-strategy=native",
    "server.tomcat.remoteip.internal-proxies=127\\.0\\.0\\.1", "app.api-docs.mode=private-tunnel",
    "app.api-docs.tunnel-client-addresses=172.30.0.1/32", "app.api-docs.username=api-docs",
    "app.api-docs.origin=https://api.example.test:8443"})
class PrivateTunnelForwardedHeadersIT extends PostgresIntegrationTest {

    static final String PASSWORD = "docs-" + UUID.randomUUID() + UUID.randomUUID();

    @DynamicPropertySource
    static void documentationPassword(DynamicPropertyRegistry registry) {
        registry.add("app.api-docs.password", () -> PASSWORD);
    }

    @LocalServerPort
    int port;

    static final Map<String, String> PRIVATE_LISTENER = Map.of("X-Forwarded-For", "172.30.0.1",
            "X-Forwarded-Proto", "https", "X-Forwarded-Host", "api.example.test", "X-Forwarded-Port", "8443");
    static final Map<String, String> PUBLIC_LISTENER = Map.of("X-Forwarded-For", "203.0.113.10",
            "X-Forwarded-Proto", "https", "X-Forwarded-Host", "api.example.test", "X-Forwarded-Port", "443");

    static HttpResponse<String> send(int port, String path, Map<String, String> headers, boolean credentials)
            throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path)).GET();
        headers.forEach(request::header);
        if (credentials) {
            request.header("Authorization", "Basic " + Base64.getEncoder()
                .encodeToString(("api-docs:" + PASSWORD).getBytes(StandardCharsets.UTF_8)));
        }
        try (HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build()) {
            return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
        }
    }

    @Test
    void privateListenerWithCredentialsIsServed() throws Exception {
        assertThat(send(port, "/v3/api-docs", PRIVATE_LISTENER, true).statusCode()).isEqualTo(200);
        assertThat(send(port, "/v3/api-docs/swagger-config", PRIVATE_LISTENER, true).statusCode()).isEqualTo(200);
        assertThat(send(port, "/swagger-ui/index.html", PRIVATE_LISTENER, true).statusCode()).isEqualTo(200);
        assertThat(send(port, "/v3/api-docs", PRIVATE_LISTENER, false).statusCode()).isEqualTo(401);
    }

    /** Redirects keep the private origin, with its port: the browser never falls back to the public listener. */
    @Test
    void redirectsStayOnThePrivateOrigin() throws Exception {
        HttpResponse<String> redirect = send(port, "/swagger-ui.html", PRIVATE_LISTENER, true);
        assertThat(redirect.statusCode()).isBetween(300, 399);
        String location = redirect.headers().firstValue("Location").orElseThrow();
        assertThat(location.startsWith("/") || location.startsWith("https://api.example.test:8443/"))
            .as(location).isTrue();
        assertThat(location).contains("/swagger-ui/index.html").doesNotContain("http://");
    }

    @Test
    void publicListenerIsRefusedEvenWithCredentials() throws Exception {
        assertThat(send(port, "/v3/api-docs", PUBLIC_LISTENER, true).statusCode()).isEqualTo(403);
        assertThat(send(port, "/swagger-ui/index.html", PUBLIC_LISTENER, true).statusCode()).isEqualTo(403);
        // The gateway address arriving through the public listener (IPv6 through Docker's userland proxy): refused.
        Map<String, String> gatewayOnPublic = new java.util.HashMap<>(PUBLIC_LISTENER);
        gatewayOnPublic.put("X-Forwarded-For", "172.30.0.1");
        assertThat(send(port, "/v3/api-docs", gatewayOnPublic, true).statusCode()).isEqualTo(403);
        // A direct connection that bypasses Nginx: plain HTTP on the backend's own port.
        assertThat(send(port, "/v3/api-docs", Map.of(), true).statusCode()).isEqualTo(403);
    }

    /** Tomcat takes the first-hop view from the proxy; a value a client prepended is not the one used. */
    @Test
    void clientAppendedForwardedForCannotChooseTheAddress() throws Exception {
        Map<String, String> appended = new java.util.HashMap<>(PRIVATE_LISTENER);
        appended.put("X-Forwarded-For", "172.30.0.1, 203.0.113.10");
        assertThat(send(port, "/v3/api-docs", appended, true).statusCode()).isEqualTo(403);
    }

    @Test
    void publicReadinessAndCategoriesStayAvailable() throws Exception {
        assertThat(send(port, "/actuator/health/readiness", PUBLIC_LISTENER, false).statusCode()).isEqualTo(200);
        assertThat(send(port, "/api/v1/public/categories", PUBLIC_LISTENER, false).statusCode()).isEqualTo(200);
        assertThat(send(port, "/api/v1/public/categories", PRIVATE_LISTENER, false).statusCode()).isEqualTo(200);
        assertThat(send(port, "/api/v1/admin/me", PRIVATE_LISTENER, true).statusCode()).isEqualTo(401);
    }
}
