package app.commerce.identity.internal;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import app.commerce.shared.crypto.KeyedHash;
import app.commerce.shared.crypto.SecureTokens;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * Single-use secrets in {@code verification_challenge}: 256-bit random tokens stored only as an HMAC under the lookup
 * key, so a database copy does not reveal usable links. Issuing a new challenge retires the open ones of the same
 * purpose and subject.
 */
@Component
class Challenges {

    static final String TOKEN_PATTERN = "[A-Za-z0-9_-]{43}";

    private final JdbcClient jdbc;
    private final KeyedHash keyedHash;
    private final Clock clock;

    Challenges(JdbcClient jdbc, KeyedHash keyedHash, Clock clock) {
        this.jdbc = jdbc;
        this.keyedHash = keyedHash;
        this.clock = clock;
    }

    record Issued(UUID id, String token, Instant expiresAt) {
    }

    record Open(UUID id, UUID subjectId, Instant expiresAt) {
    }

    Issued issue(String purpose, String subjectType, UUID subjectId, Duration validity) {
        Instant now = clock.instant();
        jdbc.sql("""
                update verification_challenge set consumed_at = :now
                where purpose = :purpose and subject_type = :type and subject_id = :subject and consumed_at is null""")
            .param("now", Timestamp.from(now)).param("purpose", purpose).param("type", subjectType)
            .param("subject", subjectId).update();
        String token = SecureTokens.urlToken();
        Instant expiresAt = now.plus(validity);
        UUID id = jdbc.sql("""
                insert into verification_challenge (purpose, subject_type, subject_id, secret_hmac, expires_at,
                    max_attempts, created_at)
                values (:purpose, :type, :subject, :hmac, :expires, 1, :now) returning id""")
            .param("purpose", purpose).param("type", subjectType).param("subject", subjectId)
            .param("hmac", hash(token)).param("expires", Timestamp.from(expiresAt)).param("now", Timestamp.from(now))
            .query(UUID.class).single();
        return new Issued(id, token, expiresAt);
    }

    /** The unexpired, unused challenge for this token, locked for the current transaction. */
    Optional<Open> lockOpen(String purpose, String token) {
        if (token == null || !token.matches(TOKEN_PATTERN)) {
            return Optional.empty();
        }
        return jdbc.sql("""
                select id, subject_id, expires_at from verification_challenge
                where secret_hmac = :hmac and purpose = :purpose and consumed_at is null and expires_at > :now
                for update""")
            .param("hmac", hash(token)).param("purpose", purpose).param("now", Timestamp.from(clock.instant()))
            .query((rs, n) -> new Open(rs.getObject(1, UUID.class), rs.getObject(2, UUID.class),
                    rs.getTimestamp(3).toInstant()))
            .optional();
    }

    void consume(UUID id) {
        jdbc.sql("update verification_challenge set consumed_at = :now where id = :id and consumed_at is null")
            .param("now", Timestamp.from(clock.instant())).param("id", id).update();
    }

    /** Same work as a lookup, for requests that have no account (keeps the two paths similar in cost). */
    void hashOnly(String token) {
        hash(token == null ? "" : token);
    }

    /** Deletes challenges that expired more than a week ago. */
    int purge() {
        return jdbc.sql("delete from verification_challenge where expires_at < :cutoff")
            .param("cutoff", Timestamp.from(clock.instant().minus(Duration.ofDays(7)))).update();
    }

    private byte[] hash(String token) {
        return keyedHash.of("verification-challenge", token);
    }
}
