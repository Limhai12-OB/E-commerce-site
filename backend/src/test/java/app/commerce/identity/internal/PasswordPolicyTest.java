package app.commerce.identity.internal;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import app.commerce.identity.IdentityCodes;
import app.commerce.shared.config.AppProperties;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Password rules (NFR-SEC-001, NIST SP 800-63B as adopted in SECURITY_ARCHITECTURE.md Section 4.2). */
class PasswordPolicyTest {

    static final PasswordPolicy POLICY = new PasswordPolicy(new AppProperties(
        new AppProperties.Security(true, List.of(), new AppProperties.Sessions(Duration.ofMinutes(60),
            Duration.ofHours(24), Duration.ofMinutes(15), Duration.ofHours(8), Duration.ofMinutes(5)),
            AppProperties.StaffSecondFactorPolicy.SENSITIVE_PERMISSIONS),
        new AppProperties.Problem(URI.create("urn:commerce:problem:")),
        new AppProperties.Crypto(null, 1, Map.of(), null),
        new AppProperties.Credentials(15, 256, Duration.ofMinutes(30), Duration.ofHours(24)),
        new AppProperties.Links(null, null),
        new AppProperties.ApiDocs(AppProperties.ApiDocsMode.DISABLED, List.of(), List.of(), 8443, null, null, null)));

    static String check(String password) {
        return POLICY.violation(PasswordPolicy.normalize(password), "dara.sok@example.test", "Sok Dara");
    }

    @Test
    void lengthIsCountedInCharactersNotBytes() {
        assertThat(check("fourteen chars")).isEqualTo(IdentityCodes.PASSWORD_TOO_SHORT);
        // 15 Khmer characters are 45 bytes in UTF-8 but satisfy a 15-character minimum.
        assertThat(check("ពាក្យសម្ងាត់ខ្លាំងណាស់")).isNull();
        assertThat(check("x".repeat(257))).isEqualTo(IdentityCodes.PASSWORD_TOO_LONG);
    }

    @Test
    void longPassphrasesAreNotTruncated() {
        String base = "an unremarkable but long passphrase ";
        assertThat(check(base + "a".repeat(200))).isNull();
        assertThat(check(base + "q".repeat(221))).isEqualTo(IdentityCodes.PASSWORD_TOO_LONG);
    }

    @Test
    void spacesAndAnyCharactersAreAllowed() {
        assertThat(check("   spaced  out   phrase   ")).isNull();
        assertThat(check("ẞtrange ünïcödé phrase ✓")).isNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {"passwordpassword", "aaaaaaaaaaaaaaaa", "abcdefghijklmnopq", "1234567890123456",
        "qwertyuiopasdfgh"})
    void commonRepetitiveAndSequentialPasswordsAreRefused(String password) {
        assertThat(check(password)).isEqualTo(IdentityCodes.PASSWORD_TOO_COMMON);
    }

    @Test
    void passwordsContainingTheEmailOrNameAreRefused() {
        assertThat(check("my name is dara.sok and that is it")).isEqualTo(IdentityCodes.PASSWORD_CONTAINS_ACCOUNT_DETAILS);
        assertThat(check("I am SOK DARA from the shop")).isEqualTo(IdentityCodes.PASSWORD_CONTAINS_ACCOUNT_DETAILS);
    }

    @Test
    void normalizationMakesComposedAndDecomposedFormsEqual() {
        assertThat(PasswordPolicy.normalize("cafe\u0301 au lait please")).isEqualTo(PasswordPolicy.normalize(
            "caf\u00e9 au lait please"));
    }
}
