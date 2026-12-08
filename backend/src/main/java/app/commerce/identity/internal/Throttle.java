package app.commerce.identity.internal;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.audit.AuditOutcome;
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
        CREDENTIAL_SETUP_SOURCE(Kind.WINDOW, 20, Duration.ofMinutes(10)),
        /** Order placements per network address (Task 16A engineering value, SECURITY_ARCHITECTURE.md 15B). */
        ORDER_PLACEMENT_SOURCE(Kind.WINDOW, 20, Duration.ofMinutes(10)),
        /** Cart changes per network address (Task 16A engineering value). */
        CART_CHANGE_SOURCE(Kind.WINDOW, 300, Duration.ofMinutes(10)),
        /** Wrong pickup codes per staff member (Task 17A engineering value, SECURITY_ARCHITECTURE.md Section 8). */
        PICKUP_CODE_STAFF(Kind.WINDOW, 10, Duration.ofMinutes(10)),
        /** Contact form inquiries per network address (Task 18A engineering value until the security owner sets one). */
        INQUIRY_SOURCE(Kind.WINDOW, 10, Duration.ofHours(1));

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
    private final AuditLog audit;

    Throttle(JdbcClient jdbc, KeyedHash keyedHash, Clock clock, PlatformTransactionManager transactions,
            AuditLog audit) {
        this.jdbc = jdbc;
        this.keyedHash = keyedHash;
        this.clock = clock;
        this.audit = audit;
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
        begin(scope, subject);
    }

    /**
     * Task 20A (SR-03): reserves one attempt before the caller verifies anything. Under a row lock it refuses with 429
     * while the subject is blocked and otherwise counts the attempt as a failure at once, so concurrent attempts cannot
     * all pass a check made before any of their failures was counted. A verified attempt then calls
     * {@link #succeeded}; a failed one needs no further call. Attempts beyond the limit never reach verification.
     */
    void begin(Scope scope, String subject) {
        byte[] key = key(scope, subject);
        Reservation reservation = ownTransaction.execute(status -> reserve(scope, key));
        record(scope, reservation.block());
        if (reservation.refusedFor() != null) {
            throw limited(reservation.refusedFor());
        }
    }

    /**
     * Undoes the reservation of {@link #begin} after a verified attempt: a consecutive counter is cleared (as
     * {@link #reset}); a window counter gives the attempt back, and a block it started ends.
     */
    void succeeded(Scope scope, String subject) {
        byte[] key = key(scope, subject);
        if (scope.kind == Kind.CONSECUTIVE) {
            jdbc.sql("delete from request_throttle where throttle_key = :key").param("key", key).update();
            return;
        }
        jdbc.sql("""
                update request_throttle set failures = greatest(failures - 1, 0),
                    blocked_until = case when failures - 1 < :limit then null else blocked_until end
                where throttle_key = :key""")
            .param("limit", scope.limit).param("key", key).update();
    }

    private record Reservation(NewBlock block, Duration refusedFor) {
    }

    private Reservation reserve(Scope scope, byte[] key) {
        Instant now = clock.instant();
        jdbc.sql("""
                insert into request_throttle (throttle_key, scope, failures, window_started_at)
                values (:key, :scope, 0, :now) on conflict (throttle_key) do nothing""")
            .param("key", key).param("scope", scope.name()).param("now", Timestamp.from(now)).update();
        Timestamp blocked = jdbc.sql("select blocked_until from request_throttle where throttle_key = :key for update")
            .param("key", key).query(Timestamp.class).optional().orElse(null);
        if (blocked != null && blocked.toInstant().isAfter(now)) {
            return new Reservation(null, Duration.between(now, blocked.toInstant()));
        }
        return new Reservation(increment(scope, key), null);
    }

    /** Counts a failure without refusing this request (the caller answers with its own neutral failure). */
    void failure(Scope scope, String subject) {
        record(scope, ownTransaction.execute(status -> increment(scope, key(scope, subject))));
    }

    /**
     * NFR-SEC-005: each block that begins is recorded as a security event, kept even when the request fails. It names
     * the scope, the end of the block, and a short prefix of the keyed hash (enough to match the counter row), never
     * the email address or network address. The request's correlation identifier links it to the request (AC-AUD-004).
     */
    private void record(Scope scope, NewBlock block) {
        if (block == null) {
            return;
        }
        audit.recordIndependently(AuditEntry.system("REQUEST_THROTTLE_BLOCKED")
            .resource("REQUEST_THROTTLE", scope.name()).outcome(AuditOutcome.DENIED)
            .next(Map.of("scope", scope.name(), "blockedUntil", block.until().toString(), "attempts", block.attempts(),
                    "subjectReference", HexFormat.of().formatHex(block.key(), 0, 8)))
            .build());
    }

    /** A block that this attempt started (null when none started or one was already in force). */
    private record NewBlock(byte[] key, Instant until, int attempts) {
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

    private NewBlock increment(Scope scope, byte[] key) {
        Instant now = clock.instant();
        jdbc.sql("""
                insert into request_throttle (throttle_key, scope, failures, window_started_at)
                values (:key, :scope, 0, :now) on conflict (throttle_key) do nothing""")
            .param("key", key).param("scope", scope.name()).param("now", Timestamp.from(now)).update();
        record Row(int failures, Instant windowStart, Instant blockedUntil) {
        }
        Row row = jdbc.sql("""
                select failures, window_started_at, blocked_until from request_throttle
                where throttle_key = :key for update""")
            .param("key", key)
            .query((rs, n) -> new Row(rs.getInt(1), rs.getTimestamp(2).toInstant(),
                    rs.getTimestamp(3) == null ? null : rs.getTimestamp(3).toInstant()))
            .single();
        int failures = row.failures();
        Instant windowStart = row.windowStart();
        boolean alreadyBlocked = row.blockedUntil() != null && row.blockedUntil().isAfter(now);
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
        return blockedUntil == null || alreadyBlocked ? null : new NewBlock(key, blockedUntil, failures);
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
