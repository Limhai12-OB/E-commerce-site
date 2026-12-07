package app.commerce.identity.internal;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;

import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.crypto.KeyedHash;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Abuse counters in PostgreSQL ({@code request_throttle}), shared by every application instance, so limits hold across
 * instances and restarts without another service (ADR-004: no Redis). Keys are keyed hashes of the subject (email
 * address or network address), so the table holds neither. Counters are written in their own transaction and survive
 * the rollback of the request that failed.
 *
 * <p>Values follow TGT-17 (proposed): after 5 consecutive failures on an account a delay of 1 minute, doubling up to
 * 15 minutes; at most 20 failed attempts per source in 10 minutes. The registration and recovery limits are
 * engineering values in the same spirit, recorded in SECURITY_ARCHITECTURE.md. Accounts are delayed, never locked
 * permanently. Keys are derived from what was submitted, not from a looked-up account, so unknown addresses behave
 * exactly like known ones.
 */
@Component
class Throttle {

    enum Scope {
        CUSTOMER_SIGN_IN_ACCOUNT(Kind.CONSECUTIVE, 5, null),
        STAFF_SIGN_IN_ACCOUNT(Kind.CONSECUTIVE, 5, null),
        SECOND_FACTOR_ACCOUNT(Kind.CONSECUTIVE, 5, null),
        SIGN_IN_SOURCE(Kind.WINDOW, 20, Duration.ofMinutes(10)),
        REGISTRATION_SOURCE(Kind.WINDOW, 10, Duration.ofHours(1)),
        RECOVERY_SOURCE(Kind.WINDOW, 10, Duration.ofHours(1)),
        RECOVERY_ACCOUNT(Kind.WINDOW, 3, Duration.ofHours(1)),
        CREDENTIAL_SETUP_SOURCE(Kind.WINDOW, 20, Duration.ofMinutes(10));

        final Kind kind;
        final int limit;
        final Duration window;

        Scope(Kind kind, int limit, Duration window) {
            this.kind = kind;
            this.limit = limit;
            this.window = window;
        }
    }

    enum Kind {
        /** Consecutive failures with a growing delay; reset by success. */
        CONSECUTIVE,
        /** Events within a fixed window. */
        WINDOW
    }

    static final Duration FIRST_DELAY = Duration.ofMinutes(1);
    static final Duration MAX_DELAY = Duration.ofMinutes(15);
    /** Consecutive counters are forgotten after this long without a failure. */
    static final Duration CONSECUTIVE_MEMORY = Duration.ofHours(24);

    private final JdbcClient jdbc;
    private final KeyedHash keyedHash;
    private final Clock clock;
    private final TransactionTemplate ownTransaction;

    Throttle(JdbcClient jdbc, KeyedHash keyedHash, Clock clock, PlatformTransactionManager transactions) {
        this.jdbc = jdbc;
        this.keyedHash = keyedHash;
        this.clock = clock;
        this.ownTransaction = new TransactionTemplate(transactions);
        this.ownTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /** Refuses with 429 while the subject is blocked. */
    void check(Scope scope, String subject) {
        Timestamp blocked = jdbc.sql("select blocked_until from request_throttle where throttle_key = :key")
            .param("key", key(scope, subject)).query(Timestamp.class).optional().orElse(null);
        Instant now = clock.instant();
        if (blocked != null && blocked.toInstant().isAfter(now)) {
            throw limited(Duration.between(now, blocked.toInstant()));
        }
    }

    /**
     * For limits on attempts rather than failures (registration, recovery requests): refuses with 429 while blocked,
     * otherwise counts this attempt. With a limit of 10, ten attempts pass and the eleventh is refused.
     */
    void count(Scope scope, String subject) {
        check(scope, subject);
        ownTransaction.executeWithoutResult(status -> increment(scope, key(scope, subject)));
    }

    /** Counts a failure without refusing this request (the caller answers with its own neutral failure). */
    void failure(Scope scope, String subject) {
        ownTransaction.executeWithoutResult(status -> increment(scope, key(scope, subject)));
    }

    /** Clears a consecutive-failure counter after a success. */
    void reset(Scope scope, String subject) {
        jdbc.sql("delete from request_throttle where throttle_key = :key").param("key", key(scope, subject)).update();
    }

    /** Removes counters that no longer affect anything. */
    int purge() {
        Instant now = clock.instant();
        return jdbc.sql("""
                delete from request_throttle where (blocked_until is null or blocked_until < :now)
                and window_started_at < :old""")
            .param("now", Timestamp.from(now)).param("old", Timestamp.from(now.minus(CONSECUTIVE_MEMORY))).update();
    }

    private Instant increment(Scope scope, byte[] key) {
        Instant now = clock.instant();
        jdbc.sql("""
                insert into request_throttle (throttle_key, scope, failures, window_started_at)
                values (:key, :scope, 0, :now) on conflict (throttle_key) do nothing""")
            .param("key", key).param("scope", scope.name()).param("now", Timestamp.from(now)).update();
        var row = jdbc.sql("select failures, window_started_at from request_throttle where throttle_key = :key for update")
            .param("key", key)
            .query((rs, n) -> Map.entry(rs.getInt(1), rs.getTimestamp(2).toInstant())).single();
        int failures = row.getKey();
        Instant windowStart = row.getValue();
        Duration memory = scope.kind == Kind.WINDOW ? scope.window : CONSECUTIVE_MEMORY;
        if (!now.isBefore(windowStart.plus(memory))) {
            failures = 0;
            windowStart = now;
        }
        failures++;
        if (scope.kind == Kind.CONSECUTIVE) {
            // A consecutive counter's window restarts with each failure, so it is forgotten only after a quiet period.
            windowStart = now;
        }
        Instant blockedUntil = null;
        if (scope.kind == Kind.CONSECUTIVE && failures >= scope.limit) {
            long factor = 1L << Math.min(failures - scope.limit, 10);
            Duration delay = FIRST_DELAY.multipliedBy(factor);
            blockedUntil = now.plus(delay.compareTo(MAX_DELAY) > 0 ? MAX_DELAY : delay);
        } else if (scope.kind == Kind.WINDOW && failures >= scope.limit) {
            blockedUntil = windowStart.plus(scope.window);
        }
        jdbc.sql("""
                update request_throttle set failures = :failures, window_started_at = :start, blocked_until = :blocked
                where throttle_key = :key""")
            .param("failures", failures).param("start", Timestamp.from(windowStart))
            .param("blocked", blockedUntil == null ? null : Timestamp.from(blockedUntil)).param("key", key).update();
        return blockedUntil;
    }

    private byte[] key(Scope scope, String subject) {
        return keyedHash.of("throttle:" + scope.name(), subject == null ? "" : subject);
    }

    static ProblemException limited(Duration retryAfter) {
        long seconds = Math.max(1, (retryAfter.toMillis() + 999) / 1000);
        return new ProblemException(HttpStatus.TOO_MANY_REQUESTS, ProblemCodes.RATE_LIMITED,
                "Too many attempts. Try again later.", Map.of(ProblemException.RETRY_AFTER, seconds));
    }
}
