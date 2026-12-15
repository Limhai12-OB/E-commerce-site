package app.commerce.shared.security;

import static org.assertj.core.api.Assertions.assertThat;

import app.commerce.PostgresIntegrationTest;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;

/**
 * AWS-07.2: the same private-listener headers as {@link PrivateTunnelForwardedHeadersIT}, sent by a peer that is NOT
 * the pinned proxy (here the trusted proxy is 10.9.9.9 and the client connects from 127.0.0.1), are ignored by Tomcat:
 * a client that reaches the backend directly cannot pose as the private listener.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {"server.forward-headers-strategy=native",
    "server.tomcat.remoteip.internal-proxies=10\\.9\\.9\\.9", "app.api-docs.mode=private-tunnel",
    "app.api-docs.tunnel-client-addresses=172.30.0.1/32", "app.api-docs.username=api-docs",
    "app.api-docs.origin=https://api.example.test:8443"})
class UntrustedProxyForwardedHeadersIT extends PostgresIntegrationTest {

    @DynamicPropertySource
    static void documentationPassword(DynamicPropertyRegistry registry) {
        registry.add("app.api-docs.password", () -> PrivateTunnelForwardedHeadersIT.PASSWORD);
    }

    @LocalServerPort
    int port;

    @Test
    void forwardedHeadersFromAnUntrustedPeerAreIgnored() throws Exception {
        assertThat(PrivateTunnelForwardedHeadersIT.send(port, "/v3/api-docs",
                PrivateTunnelForwardedHeadersIT.PRIVATE_LISTENER, true).statusCode()).isEqualTo(403);
        assertThat(PrivateTunnelForwardedHeadersIT.send(port, "/swagger-ui/index.html",
                PrivateTunnelForwardedHeadersIT.PRIVATE_LISTENER, true).statusCode()).isEqualTo(403);
        assertThat(PrivateTunnelForwardedHeadersIT.send(port, "/api/v1/public/categories",
                PrivateTunnelForwardedHeadersIT.PRIVATE_LISTENER, false).statusCode()).isEqualTo(200);
    }
}
