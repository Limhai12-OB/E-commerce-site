package app.commerce.identity.internal;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Performs a password comparison when there is no account to compare against, so that an unknown address costs about
 * the same Argon2id work as a wrong password (NFR-SEC-004). This reduces, but does not remove, timing differences.
 */
@Component
class TimingEqualizer {

    private final PasswordEncoder encoder;
    private volatile String reference;

    TimingEqualizer(PasswordEncoder encoder) {
        this.encoder = encoder;
    }

    void compare(String password) {
        String hash = reference;
        if (hash == null) {
            hash = encoder.encode("timing-reference-" + System.nanoTime());
            reference = hash;
        }
        encoder.matches(password == null ? "" : password, hash);
    }
}
