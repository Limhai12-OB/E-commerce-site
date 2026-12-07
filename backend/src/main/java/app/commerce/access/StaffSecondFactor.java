package app.commerce.access;

import java.util.List;
import java.util.UUID;

/**
 * The staff second factor (NFR-SEC-008): TOTP (RFC 6238) with single-use recovery codes. The TOTP secret is encrypted
 * with the application data key; recovery codes are stored only as Argon2id hashes. Enrollment takes effect only after
 * a valid code from the authenticator confirms it.
 */
public interface StaffSecondFactor {

    /** Starts (or restarts) enrollment; the secret is returned once, for display as a QR code and as text. */
    Enrollment beginEnrollment(UUID staffId);

    /** Confirms enrollment with a current code and returns new recovery codes, shown once. */
    List<String> confirmEnrollment(UUID staffId, String code);

    /** Replaces all recovery codes after checking a current authenticator code. */
    List<String> regenerateRecoveryCodes(UUID staffId, String code);

    /** Verifies an authenticator code or a recovery code; each is accepted at most once. */
    Verification verify(UUID staffId, String code);

    int remainingRecoveryCodes(UUID staffId);

    /** {@code otpauth} URI for authenticator apps and the Base32 secret for manual entry. */
    record Enrollment(String secret, String otpauthUri, int digits, int periodSeconds) {
    }

    enum Verification {
        ACCEPTED_TOTP,
        ACCEPTED_RECOVERY_CODE,
        REJECTED
    }
}
