package app.commerce.shared.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

/** AWS-07.1: the documentation allowlist and the opt-in that switches springdoc on. */
class ApiDocsAccessTest {

    private static AppProperties.ApiDocs restricted(List<String> cidrs) {
        return new AppProperties.ApiDocs(AppProperties.ApiDocsMode.RESTRICTED, cidrs, "api-docs",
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
                List.of("0.0.0.0/0"), null, null, null), true)).isEmpty();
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
}
