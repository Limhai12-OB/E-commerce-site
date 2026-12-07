package app.commerce.shared.security;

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

    @Bean
    PasswordEncoder passwordEncoder() {
        Argon2PasswordEncoder argon2 = new Argon2PasswordEncoder(SALT_BYTES, HASH_BYTES, PARALLELISM, MEMORY_KIB,
                ITERATIONS);
        return new DelegatingPasswordEncoder("argon2", Map.of("argon2", argon2));
    }
}
