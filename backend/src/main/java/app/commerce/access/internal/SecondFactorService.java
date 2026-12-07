package app.commerce.access.internal;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import app.commerce.access.StaffSecondFactor;
import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.crypto.SecretBox;
import app.commerce.shared.crypto.SecureTokens;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eatthepath.otp.TimeBasedOneTimePasswordGenerator;

/**
 * TOTP second factor (RFC 6238 through the java-otp library: HMAC-SHA-1, 6 digits, 30-second steps, the parameters
 * every common authenticator app supports). Codes are accepted for the current step and one step either side (clock
 * skew); a step once used is never accepted again (replay protection), enforced with a conditional update. Attempt
 * limits are applied by the callers in the identity module through the shared throttle table.
 */
@Service
class SecondFactorService implements StaffSecondFactor {

    static final int DIGITS = 6;
    static final Duration STEP = Duration.ofSeconds(30);
    static final int SECRET_BYTES = 20;
    static final int RECOVERY_CODES = 10;
    /** Time allowed to confirm an enrollment. */
    static final Duration ENROLLMENT_WINDOW = Duration.ofMinutes(15);

    private final JdbcClient jdbc;
    private final SecretBox secretBox;
    private final PasswordEncoder encoder;
    private final AuditLog audit;
    private final Clock clock;
    private final String issuer;
    private final TimeBasedOneTimePasswordGenerator totp = new TimeBasedOneTimePasswordGenerator(STEP, DIGITS);

    SecondFactorService(JdbcClient jdbc, SecretBox secretBox, PasswordEncoder encoder, AuditLog audit, Clock clock,
            @Value("${app.security.totp-issuer:Commerce Dashboard}") String issuer) {
        this.jdbc = jdbc;
        this.secretBox = secretBox;
        this.encoder = encoder;
        this.audit = audit;
        this.clock = clock;
        this.issuer = issuer;
    }

    @Override
    @Transactional
    public Enrollment beginEnrollment(UUID staffId) {
        String email = jdbc.sql("select email from staff_account where id = :id and status = 'ACTIVE' for update")
            .param("id", staffId).query(String.class).optional()
            .orElseThrow(() -> new ProblemException(HttpStatus.NOT_FOUND, ProblemCodes.NOT_FOUND, "Unknown account."));
        byte[] secret = SecureTokens.bytes(SECRET_BYTES);
        jdbc.sql("""
                update staff_account set mfa_pending_ciphertext = :box, mfa_pending_created_at = :now,
                    updated_at = :now where id = :id""")
            .param("box", secretBox.encrypt(secret, pendingContext(staffId)))
            .param("now", Timestamp.from(clock.instant())).param("id", staffId).update();
        audit.record(AuditEntry.staff(staffId, "SECOND_FACTOR_ENROLLMENT_STARTED").resource("STAFF_ACCOUNT", staffId)
            .build());
        String base32 = Base32.encode(secret);
        String label = enc(issuer) + ":" + enc(email);
        String uri = "otpauth://totp/" + label + "?secret=" + base32 + "&issuer=" + enc(issuer)
                + "&algorithm=SHA1&digits=" + DIGITS + "&period=" + STEP.toSeconds();
        return new Enrollment(base32, uri, DIGITS, (int) STEP.toSeconds());
    }

    @Override
    @Transactional(noRollbackFor = ProblemException.class)
    public List<String> confirmEnrollment(UUID staffId, String code) {
        var pending = jdbc.sql("""
                select mfa_pending_ciphertext, mfa_pending_created_at from staff_account
                where id = :id and status = 'ACTIVE' for update""")
            .param("id", staffId)
            .query((rs, n) -> new Object[] {rs.getBytes(1), rs.getTimestamp(2)}).optional()
            .orElseThrow(() -> invalid());
        byte[] box = (byte[]) pending[0];
        Timestamp created = (Timestamp) pending[1];
        if (box == null || created.toInstant().plus(ENROLLMENT_WINDOW).isBefore(clock.instant())) {
            throw new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                    "No enrollment is in progress, or it has expired. Start again.");
        }
        byte[] secret = secretBox.decrypt(box, pendingContext(staffId));
        long step = matchingStep(secret, code, null);
        if (step < 0) {
            throw invalid();
        }
        Instant now = clock.instant();
        jdbc.sql("""
                update staff_account set mfa_secret_ciphertext = :box, mfa_enrolled_at = :now, mfa_last_used_step = :step,
                    mfa_pending_ciphertext = null, mfa_pending_created_at = null, updated_at = :now,
                    version = version + 1
                where id = :id""")
            .param("box", secretBox.encrypt(secret, activeContext(staffId))).param("now", Timestamp.from(now))
            .param("step", step).param("id", staffId).update();
        List<String> codes = replaceRecoveryCodes(staffId);
        audit.record(AuditEntry.staff(staffId, "SECOND_FACTOR_ENROLLED").resource("STAFF_ACCOUNT", staffId)
            .next(Map.of("secondFactor", "TOTP", "recoveryCodesIssued", codes.size())).build());
        return codes;
    }

    @Override
    @Transactional
    public List<String> regenerateRecoveryCodes(UUID staffId, String code) {
        if (verifyTotp(staffId, code) < 0) {
            throw invalid();
        }
        List<String> codes = replaceRecoveryCodes(staffId);
        audit.record(AuditEntry.staff(staffId, "RECOVERY_CODES_REGENERATED").resource("STAFF_ACCOUNT", staffId)
            .next(Map.of("recoveryCodesIssued", codes.size())).build());
        return codes;
    }

    @Override
    @Transactional
    public Verification verify(UUID staffId, String code) {
        String normalized = code == null ? "" : code.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
        if (normalized.matches("[0-9]{" + DIGITS + "}")) {
            return verifyTotp(staffId, normalized) >= 0 ? Verification.ACCEPTED_TOTP : Verification.REJECTED;
        }
        if (normalized.matches("[0-9A-Z]{10}")) {
            List<Object[]> candidates = jdbc.sql("""
                    select id, code_hash from staff_recovery_code where staff_id = :id and used_at is null""")
                .param("id", staffId).query((rs, n) -> new Object[] {rs.getObject(1, UUID.class), rs.getString(2)})
                .list();
            for (Object[] candidate : candidates) {
                if (encoder.matches(normalized, (String) candidate[1])) {
                    int used = jdbc.sql("""
                            update staff_recovery_code set used_at = :now where id = :id and used_at is null""")
                        .param("now", Timestamp.from(clock.instant())).param("id", candidate[0]).update();
                    if (used == 1) {
                        audit.record(AuditEntry.staff(staffId, "RECOVERY_CODE_USED").resource("STAFF_ACCOUNT", staffId)
                            .next(Map.of("remaining", remainingRecoveryCodes(staffId))).build());
                        return Verification.ACCEPTED_RECOVERY_CODE;
                    }
                }
            }
        }
        return Verification.REJECTED;
    }

    @Override
    @Transactional(readOnly = true)
    public int remainingRecoveryCodes(UUID staffId) {
        return jdbc.sql("select count(*) from staff_recovery_code where staff_id = :id and used_at is null")
            .param("id", staffId).query(Integer.class).single();
    }

    /** Verifies an authenticator code against the active secret and consumes its time step; -1 if rejected. */
    private long verifyTotp(UUID staffId, String code) {
        var active = jdbc.sql("""
                select mfa_secret_ciphertext, mfa_last_used_step from staff_account
                where id = :id and status = 'ACTIVE' and mfa_secret_ciphertext is not null for update""")
            .param("id", staffId)
            .query((rs, n) -> new Object[] {rs.getBytes(1), rs.getObject(2, Long.class)}).optional();
        if (active.isEmpty()) {
            return -1;
        }
        byte[] secret = secretBox.decrypt((byte[]) active.get()[0], activeContext(staffId));
        long step = matchingStep(secret, code, (Long) active.get()[1]);
        if (step < 0) {
            return -1;
        }
        int updated = jdbc.sql("""
                update staff_account set mfa_last_used_step = :step
                where id = :id and (mfa_last_used_step is null or mfa_last_used_step < :step)""")
            .param("step", step).param("id", staffId).update();
        return updated == 1 ? step : -1;
    }

    /** The time step (current, previous, or next) whose code equals the input and is newer than lastUsed, or -1. */
    private long matchingStep(byte[] secret, String code, Long lastUsed) {
        if (code == null || !code.matches("[0-9]{" + DIGITS + "}")) {
            return -1;
        }
        SecretKey key = new SecretKeySpec(secret, "HmacSHA1");
        long current = clock.instant().getEpochSecond() / STEP.toSeconds();
        long accepted = -1;
        for (long step = current - 1; step <= current + 1; step++) {
            if (lastUsed != null && step <= lastUsed) {
                continue;
            }
            try {
                String expected = totp.generateOneTimePasswordString(key, Instant.ofEpochSecond(step * STEP.toSeconds()),
                        Locale.ROOT);
                if (MessageDigest.isEqual(expected.getBytes(StandardCharsets.US_ASCII),
                        code.getBytes(StandardCharsets.US_ASCII)) && accepted < 0) {
                    accepted = step;
                }
            } catch (InvalidKeyException e) {
                throw new IllegalStateException(e);
            }
        }
        return accepted;
    }

    private List<String> replaceRecoveryCodes(UUID staffId) {
        jdbc.sql("delete from staff_recovery_code where staff_id = :id").param("id", staffId).update();
        List<String> codes = new ArrayList<>();
        for (int i = 0; i < RECOVERY_CODES; i++) {
            String raw = SecureTokens.crockford(10);
            jdbc.sql("insert into staff_recovery_code (staff_id, code_hash) values (:id, :hash)")
                .param("id", staffId).param("hash", encoder.encode(raw)).update();
            codes.add(raw.substring(0, 5) + "-" + raw.substring(5));
        }
        return codes;
    }

    static String pendingContext(UUID staffId) {
        return "staff-mfa-pending:" + staffId;
    }

    static String activeContext(UUID staffId) {
        return "staff-mfa:" + staffId;
    }

    private static ProblemException invalid() {
        return new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.NOT_VERIFIED, "The code is not valid.");
    }

    private static String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }
}
