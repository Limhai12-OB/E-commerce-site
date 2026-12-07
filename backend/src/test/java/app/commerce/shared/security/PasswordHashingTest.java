package app.commerce.shared.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Argon2id parameters and a foundation-level duration check (Task 14 brief Section 29). The measured median is
 * printed for the verification report; the bound only catches a configuration that is clearly too weak or too slow
 * for an interactive sign-in. It is not a performance certification.
 */
class PasswordHashingTest {

    private final PasswordEncoder encoder = new PasswordHashing().passwordEncoder();

    @Test
    void hashesWithArgon2idAndItsOwnParameters() {
        String hash = encoder.encode("a sentence used only in this test");
        assertThat(hash).startsWith("{argon2}$argon2id$v=19$m=19456,t=2,p=1$");
        assertThat(encoder.matches("a sentence used only in this test", hash)).isTrue();
        assertThat(encoder.matches("a different sentence entirely", hash)).isFalse();
        assertThat(encoder.encode("a sentence used only in this test")).isNotEqualTo(hash);
        assertThat(encoder.upgradeEncoding(hash)).isFalse();
    }

    @Test
    void verificationTakesAnInteractiveAmountOfTime() {
        String hash = encoder.encode("warm-up sentence for the measurement");
        long[] nanos = new long[9];
        for (int i = 0; i < nanos.length; i++) {
            long start = System.nanoTime();
            encoder.matches("warm-up sentence for the measurement", hash);
            nanos[i] = System.nanoTime() - start;
        }
        Arrays.sort(nanos);
        double medianMs = nanos[nanos.length / 2] / 1_000_000.0;
        System.out.printf("Argon2id (m=19 MiB, t=2, p=1) verification median: %.1f ms over %d runs%n", medianMs,
                nanos.length);
        assertThat(medianMs).isBetween(5.0, 2_000.0);
    }
}
