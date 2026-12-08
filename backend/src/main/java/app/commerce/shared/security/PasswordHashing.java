package app.commerce.shared.security;

import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import java.time.Duration;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import org.springframework.http.HttpStatus;

import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Password and recovery-code hashing (NFR-SEC-001, SECURITY_ARCHITECTURE.md Section 4): Argon2id with the OWASP
 * Password Storage Cheat Sheet's first configuration, 19 MiB memory, 2 iterations, parallelism 1, 16-byte salt, 32-byte
 * hash. Hashes carry the {@code {argon2}} prefix and their own parameters, so the work factor can be raised later
 * without forcing resets: {@link PasswordEncoder#upgradeEncoding} reports hashes made with older parameters, and the
 * sign-in services re-hash them after a successful sign-in.
 */
@Configuration(proxyBeanMethods = false)
public class PasswordHashing {

    static final int SALT_BYTES = 16;
    static final int HASH_BYTES = 32;
    static final int PARALLELISM = 1;
    static final int MEMORY_KIB = 19 * 1024;
    static final int ITERATIONS = 2;

    /**
     * Task 20A (SR-04): at most this many hashes run at once (each needs 19 MiB), so a burst of sign-ins or
     * registrations cannot exhaust the heap. Engineering value: one per processor, at least two.
     */
    static final int CONCURRENT_HASHES = Math.max(2, Runtime.getRuntime().availableProcessors());
    /** How long a request waits for a free slot before it is answered 503 TRY_AGAIN. */
    static final Duration SLOT_WAIT = Duration.ofSeconds(10);

    @Bean
    PasswordEncoder passwordEncoder() {
        Argon2PasswordEncoder argon2 = new Argon2PasswordEncoder(SALT_BYTES, HASH_BYTES, PARALLELISM, MEMORY_KIB,
                ITERATIONS);
        return new Bounded(new DelegatingPasswordEncoder("argon2", Map.of("argon2", argon2)),
                new Semaphore(CONCURRENT_HASHES, true), SLOT_WAIT);
    }

    /** Limits concurrent hashing; {@code upgradeEncoding} only parses the stored parameters and is not limited. */
    record Bounded(PasswordEncoder delegate, Semaphore slots, Duration slotWait) implements PasswordEncoder {

        @Override
        public String encode(CharSequence rawPassword) {
            return limited(() -> delegate.encode(rawPassword));
        }

        @Override
        public boolean matches(CharSequence rawPassword, String encodedPassword) {
            return limited(() -> delegate.matches(rawPassword, encodedPassword));
        }

        @Override
        public boolean upgradeEncoding(String encodedPassword) {
            return delegate.upgradeEncoding(encodedPassword);
        }

        private <T> T limited(Supplier<T> work) {
            boolean acquired;
            try {
                acquired = slots.tryAcquire(slotWait.toMillis(), TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                acquired = false;
            }
            if (!acquired) {
                throw new ProblemException(HttpStatus.SERVICE_UNAVAILABLE, ProblemCodes.TRY_AGAIN,
                        "The service is busy. Try again in a moment.", Map.of(ProblemException.RETRY_AFTER, 5L));
            }
            try {
                return work.get();
            } finally {
                slots.release();
            }
        }
    }
}
