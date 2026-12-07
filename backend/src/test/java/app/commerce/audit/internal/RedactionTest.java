package app.commerce.audit.internal;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/** Secret-looking keys never reach the audit record, at any depth (NFR-PRV-004). */
class RedactionTest {

    @Test
    void redactsSensitiveKeysAtAnyDepth() {
        Map<String, Object> redacted = Redaction.redact(Map.of("fullName", "Sok Dara", "newPassword", "x",
            "nested", Map.of("mfaSecret", "y", "list", List.of(Map.of("sessionToken", "z")))));
        assertThat(redacted.toString()).contains("Sok Dara").doesNotContain("=x").doesNotContain("=y")
            .doesNotContain("=z").contains(Redaction.MARKER);
    }

    @Test
    void nullStaysNull() {
        assertThat(Redaction.redact(null)).isNull();
    }

    @Test
    void sensitivityIgnoresCaseAndSeparators() {
        assertThat(Redaction.sensitive("RECOVERY_CODE")).isTrue();
        assertThat(Redaction.sensitive("password_hash")).isTrue();
        assertThat(Redaction.sensitive("email")).isFalse();
    }
}
