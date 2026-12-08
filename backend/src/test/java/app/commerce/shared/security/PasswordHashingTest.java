package app.commerce.shared.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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

    /** Task 20A (SR-04): when every hashing slot is taken, a request waits briefly and is then answered 503. */
    @Test
    void concurrentHashingIsBoundedAndAnsweredWithTryAgainWhenFull() {
        java.util.concurrent.Semaphore slots = new java.util.concurrent.Semaphore(1);
        PasswordHashing.Bounded bounded = new PasswordHashing.Bounded(new PasswordHashing().passwordEncoder(), slots,
                java.time.Duration.ofMillis(50));
        String hash = bounded.encode("correct horse battery staple");
        assertThat(bounded.matches("correct horse battery staple", hash)).isTrue();
        slots.acquireUninterruptibly();
        try {
            assertThatThrownBy(() -> bounded.matches("x", hash))
                .isInstanceOf(app.commerce.shared.ProblemException.class)
                .hasFieldOrPropertyWithValue("status", org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE);
        } finally {
            slots.release();
        }
        assertThat(slots.availablePermits()).isEqualTo(1);
        assertThat(PasswordHashing.CONCURRENT_HASHES).isGreaterThanOrEqualTo(2);
    }
}
