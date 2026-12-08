package app.commerce.shared.jobs;

import java.sql.Timestamp;
import java.time.Clock;
import java.util.List;
import java.util.function.IntSupplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * Task 19A: records the last run of each scheduled job in {@code scheduled_job_status}, shared by all instances, so
 * operations can see when a job last ran, whether it succeeded, how many items it handled, and how many runs in a row
 * failed. Recording never changes the job's own behaviour: a failure to record is logged and ignored, and a failing
 * job is logged with its category (never its error message, which may carry data) and does not stop later runs.
 *
 * <p>The recorder adds no locking: each job stays safe across instances on its own (conditional updates,
 * {@code FOR UPDATE SKIP LOCKED} claims, idempotent deletes). With several instances the row shows the latest run of
 * any instance.
 */
@Component
public class ScheduledJobs {

    private static final Logger log = LoggerFactory.getLogger(ScheduledJobs.class);

    /** Job names, also the documented catalogue (docs/04-system-architecture/SCHEDULED_OPERATIONS.md). */
    public static final List<String> NAMES = List.of("notification-delivery", "idempotency-cleanup",
            "identity-maintenance", "media-orphan-cleanup", "audit-chain-verification", "cart-purge",
            "inventory-ledger-check", "low-stock-monitor");

    private final JdbcClient jdbc;
    private final Clock clock;

    public ScheduledJobs(JdbcClient jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    /**
     * Runs a job and records its outcome. Returns the job's item count, or -1 if it failed. The job must manage its own
     * transactions: the record is written outside them, so a job that rolls back is still recorded as failed.
     */
    public int run(String name, IntSupplier job) {
        if (!NAMES.contains(name)) {
            throw new IllegalArgumentException("Unknown scheduled job " + name);
        }
        record("""
                insert into scheduled_job_status (job_name, last_started_at, last_finished_at, last_outcome)
                values (:name, :now, null, 'RUNNING')
                on conflict (job_name) do update set last_started_at = excluded.last_started_at,
                    last_finished_at = null, last_outcome = 'RUNNING'""", name, null, null);
        try {
            int items = job.getAsInt();
            record("""
                    update scheduled_job_status set last_finished_at = :now, last_outcome = 'SUCCEEDED',
                        last_item_count = :items, last_error_category = null, consecutive_failures = 0,
                        last_success_at = :now
                    where job_name = :name""", name, items, null);
            return items;
        } catch (RuntimeException e) {
            String category = category(e);
            log.error("Scheduled job {} failed: {} ({})", name, category, e.getClass().getSimpleName());
            record("""
                    update scheduled_job_status set last_finished_at = :now, last_outcome = 'FAILED',
                        last_item_count = null, last_error_category = :category,
                        consecutive_failures = consecutive_failures + 1
                    where job_name = :name""", name, null, category);
            return -1;
        }
    }

    /** Thrown by a check job that ran but found a problem (audit chain break, ledger mismatch). */
    public static final class FindingException extends RuntimeException {
        public FindingException(String message) {
            super(message, null, false, false);
        }
    }

    static String category(RuntimeException e) {
        if (e instanceof FindingException) {
            return "INTEGRITY_CHECK_FAILED";
        }
        if (e instanceof QueryTimeoutException) {
            return "TIMEOUT";
        }
        if (e instanceof PessimisticLockingFailureException) {
            return "LOCK_CONFLICT";
        }
        if (e instanceof DataAccessException) {
            return "DATABASE";
        }
        return "UNEXPECTED";
    }

    private void record(String sql, String name, Integer items, String category) {
        try {
            var statement = jdbc.sql(sql).param("name", name).param("now", Timestamp.from(clock.instant()));
            if (sql.contains(":items")) {
                statement = statement.param("items", items);
            }
            if (sql.contains(":category")) {
                statement = statement.param("category", category);
            }
            statement.update();
        } catch (DataAccessException e) {
            log.warn("Could not record the run of scheduled job {}: {}", name, e.getClass().getSimpleName());
        }
    }
}
