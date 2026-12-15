package app.commerce.shared.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

/** AWS-07.1: the documentation allowlist and the opt-in that switches springdoc on. */
class ApiDocsAccessTest {

    private static AppProperties.ApiDocs restricted(List<String> cidrs) {
        return new AppProperties.ApiDocs(AppProperties.ApiDocsMode.RESTRICTED, cidrs, List.of(), 8443, "api-docs",
                "test-only-documentation-password-0123456789", null);
    }

    @Test
    void matchesOnlyAddressesInsideTheListedNetworks() {
        ApiDocsAccess access = ApiDocsAccess.of(restricted(List.of("203.0.113.10/32", " 198.51.100.0/24",
                "2001:db8:1234::/48")));
        assertThat(access.allows("203.0.113.10")).isTrue();
        assertThat(access.allows("203.0.113.11")).isFalse();
        assertThat(access.allows("198.51.100.200")).isTrue();
        assertThat(access.allows("198.51.101.1")).isFalse();
        assertThat(access.allows("2001:db8:1234:ffff::1")).isTrue();
        assertThat(access.allows("2001:db8:1235::1")).isFalse();
        // IPv4-mapped IPv6 form of an allowed IPv4 address.
        assertThat(access.allows("::ffff:203.0.113.10")).isTrue();
        // Never a host name, an empty value, or a forwarded-header list.
        assertThat(access.allows("localhost")).isFalse();
        assertThat(access.allows("")).isFalse();
        assertThat(access.allows(null)).isFalse();
        assertThat(access.allows("198.51.101.1, 203.0.113.10")).isFalse();
    }

    @Test
    void hostBitsInANetworkAreIgnored() {
        assertThat(ApiDocsAccess.of(restricted(List.of("198.51.100.77/24"))).allows("198.51.100.1")).isTrue();
    }

    @Test
    void invalidSettingsCannotBuildAnAllowlist() {
        assertThatThrownBy(() -> ApiDocsAccess.of(restricted(List.of("0.0.0.0/0"))))
            .isInstanceOf(IllegalStateException.class).hasMessageContaining("too broad");
        assertThatThrownBy(() -> ApiDocsAccess.of(restricted(List.of())))
            .isInstanceOf(IllegalStateException.class).hasMessageContaining("APP_API_DOCS_ALLOWED_CIDRS");
        // Outside production, loopback is allowed (local testing of restricted mode).
        assertThat(ApiDocsAccess.of(restricted(List.of("127.0.0.1/32"))).allows("127.0.0.1")).isTrue();
        assertThat(ApiDocsAccess.problems(restricted(List.of("127.0.0.1/32")), true)).singleElement().asString()
            .contains("private, loopback or link-local");
    }

    @Test
    void disabledModeHasNoProblems() {
        assertThat(ApiDocsAccess.problems(new AppProperties.ApiDocs(AppProperties.ApiDocsMode.DISABLED,
                List.of("0.0.0.0/0"), List.of(), 8443, null, null, null), true)).isEmpty();
    }

    @Test
    void passwordIsNeverPrinted() {
        assertThat(restricted(List.of("203.0.113.10/32")).toString()).doesNotContain("test-only-documentation")
            .contains("password=<set>");
    }

    /** Tests 1 and 14: only restricted mode switches springdoc on, and never in the one-off tasks. */
    @Test
    void onlyRestrictedModeSwitchesTheDocumentationOn() {
        MockEnvironment disabled = new MockEnvironment();
        disabled.setActiveProfiles("production");
        RestrictedApiDocumentation.apply(disabled);
        assertThat(disabled.getProperty("springdoc.api-docs.enabled")).isNull();

        MockEnvironment restricted = new MockEnvironment().withProperty("app.api-docs.mode", "restricted")
            .withProperty("springdoc.api-docs.enabled", "false");
        restricted.setActiveProfiles("production");
        RestrictedApiDocumentation.apply(restricted);
        assertThat(restricted.getProperty("springdoc.api-docs.enabled")).isEqualTo("true");
        assertThat(restricted.getProperty("springdoc.swagger-ui.enabled")).isEqualTo("true");

        for (String task : RestrictedApiDocumentation.TASK_PROFILES) {
            MockEnvironment oneOff = new MockEnvironment().withProperty("app.api-docs.mode", "RESTRICTED");
            oneOff.setActiveProfiles("production", task);
            RestrictedApiDocumentation.apply(oneOff);
            assertThat(oneOff.getProperty("springdoc.api-docs.enabled")).as(task).isNull();
        }
    }

    // --- AWS-07.2 private-tunnel mode ---------------------------------------------------------------------------

    static AppProperties.ApiDocs tunnel(List<String> addresses) {
        return new AppProperties.ApiDocs(AppProperties.ApiDocsMode.PRIVATE_TUNNEL, List.of(), addresses, 8443,
                "api-docs", "test-only-documentation-password-0123456789",
                java.net.URI.create("https://api.example.test:8443"));
    }

    @Test
    void privateTunnelAdmitsOnlyTheListedAddressOverHttpsOnThePrivateListener() {
        ApiDocsAccess access = ApiDocsAccess.of(tunnel(List.of("172.30.0.1/32")));
        assertThat(access.privateListenerOnly()).isTrue();
        assertThat(access.allows("172.30.0.1", 8443, true)).isTrue();
        // Public listener (443), plain HTTP, the backend's own port, or any other address: refused.
        assertThat(access.allows("172.30.0.1", 443, true)).isFalse();
        assertThat(access.allows("172.30.0.1", 8443, false)).isFalse();
        assertThat(access.allows("172.30.0.1", 8080, false)).isFalse();
        assertThat(access.allows("172.30.0.10", 8443, true)).isFalse();
        assertThat(access.allows("172.30.0.2", 8443, true)).isFalse();
        assertThat(access.allows("203.0.113.10", 8443, true)).isFalse();
        assertThat(access.allows("127.0.0.1", 8443, true)).isFalse();
        assertThat(access.allows("172.30.0.1, 203.0.113.10", 8443, true)).isFalse();
        // Restricted mode keeps ignoring the listener.
        assertThat(ApiDocsAccess.of(restricted(List.of("203.0.113.10/32"))).allows("203.0.113.10", 443, true))
            .isTrue();
    }

    @Test
    void privateTunnelAcceptsSinglePrivateHostAddressesOnly() {
        assertThat(ApiDocsAccess.problems(tunnel(List.of("172.30.0.1/32")), true)).isEmpty();
        assertThat(ApiDocsAccess.problems(tunnel(List.of("10.0.0.1/32", "192.168.5.1/32", "fd00:30::1/128")), true))
            .isEmpty();
        for (String wide : List.of("172.30.0.0/24", "172.30.0.1/31", "10.0.0.0/8", "0.0.0.0/0", "::/0",
                "fd00::/64")) {
            assertThat(ApiDocsAccess.problems(tunnel(List.of(wide)), true)).as(wide).singleElement().asString()
                .contains("single host address");
        }
        for (String notPrivate : List.of("127.0.0.1/32", "169.254.169.254/32", "0.0.0.0/32", "203.0.113.10/32",
                "100.64.0.1/32", "::1/128", "fe80::1/128", "2001:db8::1/128", "::/128")) {
            assertThat(ApiDocsAccess.problems(tunnel(List.of(notPrivate)), true)).as(notPrivate).singleElement()
                .asString().contains("must be a private host address");
        }
        for (String malformed : List.of("172.30.0.1", "*", "172.30.0.*/32", "gateway/32", "172.30.0.1/32/1",
                "300.0.0.1/32", "::ffff:172.30.0.1/128")) {
            assertThat(ApiDocsAccess.problems(tunnel(List.of(malformed)), true)).as(malformed).singleElement()
                .asString().contains("app.api-docs.tunnel-client-addresses entry");
        }
        assertThat(ApiDocsAccess.problems(tunnel(List.of()), true)).singleElement().asString()
            .contains("APP_API_DOCS_TUNNEL_CLIENT_ADDRESSES");
        assertThat(ApiDocsAccess.problems(tunnel(List.of("10.0.0.1/32", "10.0.0.2/32", "10.0.0.3/32", "10.0.0.4/32",
                "10.0.0.5/32")), true)).singleElement().asString().contains("more than 4");
        assertThatThrownBy(() -> ApiDocsAccess.of(tunnel(List.of("172.30.0.0/24"))))
            .isInstanceOf(IllegalStateException.class).hasMessageContaining("private-tunnel");
    }

    @Test
    void privateTunnelRefusesMixedModesPortsAndOrigins() {
        AppProperties.ApiDocs good = tunnel(List.of("172.30.0.1/32"));
        AppProperties.ApiDocs mixed = new AppProperties.ApiDocs(AppProperties.ApiDocsMode.PRIVATE_TUNNEL,
                List.of("203.0.113.10/32"), good.tunnelClientAddresses(), 8443, good.username(), good.password(),
                good.origin());
        assertThat(ApiDocsAccess.problems(mixed, true)).singleElement().asString()
            .contains("APP_API_DOCS_ALLOWED_CIDRS");
        AppProperties.ApiDocs restrictedWithTunnel = new AppProperties.ApiDocs(AppProperties.ApiDocsMode.RESTRICTED,
                List.of("203.0.113.10/32"), List.of("172.30.0.1/32"), 8443, good.username(), good.password(), null);
        assertThat(ApiDocsAccess.problems(restrictedWithTunnel, true)).singleElement().asString()
            .contains("must be empty in restricted mode");
        for (int port : new int[] {0, 80, 443, 1023, 8080, 65536}) {
            AppProperties.ApiDocs badPort = new AppProperties.ApiDocs(AppProperties.ApiDocsMode.PRIVATE_TUNNEL,
                    List.of(), good.tunnelClientAddresses(), port, good.username(), good.password(),
                    java.net.URI.create("https://api.example.test:" + port));
            assertThat(ApiDocsAccess.problems(badPort, true)).as("port " + port)
                .anySatisfy(p -> assertThat(p).contains("APP_API_DOCS_TUNNEL_PORT"));
        }
        for (String origin : new String[] {"https://api.example.test", "https://api.example.test:443",
            "http://api.example.test:8443", "https://api.example.test:8443/swagger-ui", "https://api.example.test:9443"}) {
            AppProperties.ApiDocs badOrigin = new AppProperties.ApiDocs(AppProperties.ApiDocsMode.PRIVATE_TUNNEL,
                    List.of(), good.tunnelClientAddresses(), 8443, good.username(), good.password(),
                    java.net.URI.create(origin));
            assertThat(ApiDocsAccess.problems(badOrigin, false)).as(origin).singleElement().asString()
                .contains("origin of the private listener");
        }
        AppProperties.ApiDocs noOrigin = new AppProperties.ApiDocs(AppProperties.ApiDocsMode.PRIVATE_TUNNEL,
                List.of(), good.tunnelClientAddresses(), 8443, good.username(), good.password(), null);
        assertThat(ApiDocsAccess.problems(noOrigin, true)).singleElement().asString().contains("required");
        AppProperties.ApiDocs weak = new AppProperties.ApiDocs(AppProperties.ApiDocsMode.PRIVATE_TUNNEL, List.of(),
                good.tunnelClientAddresses(), 8443, " ", "short", good.origin());
        assertThat(ApiDocsAccess.problems(weak, true)).hasSize(2)
            .anySatisfy(p -> assertThat(p).contains("APP_API_DOCS_USERNAME"))
            .anySatisfy(p -> assertThat(p).contains("at least 32 characters"));
        assertThatThrownBy(() -> ApiDocsAccess.of(new AppProperties.ApiDocs(AppProperties.ApiDocsMode.DISABLED,
                List.of(), List.of(), 8443, null, null, null))).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void privateTunnelModeSwitchesTheDocumentationOnInEverySpelling() {
        for (String spelling : List.of("private-tunnel", "PRIVATE_TUNNEL", " Private-Tunnel ")) {
            MockEnvironment environment = new MockEnvironment().withProperty("app.api-docs.mode", spelling);
            environment.setActiveProfiles("production");
            RestrictedApiDocumentation.apply(environment);
            assertThat(environment.getProperty("springdoc.api-docs.enabled")).as(spelling).isEqualTo("true");
            assertThat(environment.getProperty("springdoc.swagger-ui.enabled")).as(spelling).isEqualTo("true");
        }
        for (String other : List.of("public", "open", "tunnel", "private")) {
            MockEnvironment environment = new MockEnvironment().withProperty("app.api-docs.mode", other);
            RestrictedApiDocumentation.apply(environment);
            assertThat(environment.getProperty("springdoc.api-docs.enabled")).as(other).isNull();
        }
        MockEnvironment migrate = new MockEnvironment().withProperty("app.api-docs.mode", "private-tunnel");
        migrate.setActiveProfiles("production", "migrate");
        RestrictedApiDocumentation.apply(migrate);
        assertThat(migrate.getProperty("springdoc.api-docs.enabled")).isNull();
    }
}
