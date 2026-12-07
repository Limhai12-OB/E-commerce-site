package app.commerce.shared.idempotency;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Idempotent creation (NFR-REL-002, DATABASE_DESIGN.md Section 10). The record is inserted in the caller's transaction
 * before the operation runs: a concurrent duplicate waits on the unique index until the first transaction ends and
 * then finds its outcome. A key reused with a different request is refused with 422 {@code IDEMPOTENCY_KEY_REUSED}.
 * If the first transaction rolls back, nothing is stored and a retry runs normally.
 */
@Service
public class IdempotencyService {

    /** Retention of stored outcomes (proposed technical value, API_SPECIFICATION.md Section 3.7). */
    static final Duration RETENTION = Duration.ofHours(24);

    private final JdbcClient jdbc;
    private final Clock clock;

    IdempotencyService(JdbcClient jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    public record Outcome(int status, String resourceType, UUID resourceId, boolean replayed) {
    }

    /**
     * Runs the operation once per scope and key. The operation returns the created resource identifier; a replay
     * returns the identifier stored the first time.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public Outcome execute(String scope, String key, String canonicalRequest, String resourceType, int status,
            Supplier<UUID> operation) {
        validateKey(key);
        byte[] hash = sha256(canonicalRequest);
        int inserted = jdbc.sql("""
                insert into idempotency_record (scope, idempotency_key, request_hash, response_status, resource_type,
                                                expires_at)
                values (:scope, :key, :hash, :status, :type, :expires)
                on conflict (scope, idempotency_key) do nothing""")
            .param("scope", scope).param("key", key).param("hash", hash).param("status", status)
            .param("type", resourceType).param("expires", Timestamp.from(clock.instant().plus(RETENTION)))
            .update();
        if (inserted == 0) {
            Optional<Outcome> existing = jdbc.sql("""
                    select request_hash, response_status, resource_type, resource_id
                    from idempotency_record where scope = :scope and idempotency_key = :key""")
                .param("scope", scope).param("key", key)
                .query((rs, n) -> {
                    if (!MessageDigest.isEqual(rs.getBytes("request_hash"), hash)) {
                        throw new ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, ProblemCodes.IDEMPOTENCY_KEY_REUSED,
                                "The idempotency key was already used for a different request.");
                    }
                    return new Outcome(rs.getInt("response_status"), rs.getString("resource_type"),
                            rs.getObject("resource_id", UUID.class), true);
                })
                .optional();
            return existing.orElseThrow(() -> new ProblemException(HttpStatus.CONFLICT, ProblemCodes.CONFLICT,
                    "The request is being processed. Try again."));
        }
        UUID resourceId = operation.get();
        jdbc.sql("update idempotency_record set resource_id = :id where scope = :scope and idempotency_key = :key")
            .param("id", resourceId).param("scope", scope).param("key", key).update();
        return new Outcome(status, resourceType, resourceId, false);
    }

    static void validateKey(String key) {
        if (key == null || key.isBlank()) {
            throw new ProblemException(HttpStatus.PRECONDITION_REQUIRED, ProblemCodes.PRECONDITION_REQUIRED,
                    "The Idempotency-Key header is required.");
        }
        if (key.length() < 16 || key.length() > 100 || !key.matches("[A-Za-z0-9._:-]+")) {
            throw new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.VALIDATION_FAILED,
                    "The Idempotency-Key header must be 16 to 100 letters, digits, or . _ : -");
        }
    }

    /** Deletes expired outcomes (technical data with expiry, DATABASE_DESIGN.md Section 12). */
    @Scheduled(fixedDelayString = "${app.cleanup.interval:PT15M}", initialDelayString = "${app.cleanup.initial-delay:PT1M}")
    @Transactional
    public int purgeExpired() {
        return jdbc.sql("delete from idempotency_record where expires_at < :now")
            .param("now", Timestamp.from(clock.instant())).update();
    }

    static byte[] sha256(String text) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
