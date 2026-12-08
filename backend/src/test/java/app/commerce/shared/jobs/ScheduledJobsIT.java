package app.commerce.shared.jobs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import app.commerce.PostgresIntegrationTest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.jdbc.core.simple.JdbcClient;

/** Task 19A: each scheduled run is recorded; failures are counted and categorised, and do not escape the job. */
class ScheduledJobsIT extends PostgresIntegrationTest {

    @Autowired
    ScheduledJobs jobs;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    java.time.Clock clock;

    Map<String, Object> status(String name) {
        return jdbc.sql("""
                select last_outcome, last_item_count, last_error_category, consecutive_failures,
                    last_success_at is not null as succeeded_once
                from scheduled_job_status where job_name = :n""").param("n", name).query().singleRow();
    }

    @Test
    void runsAreRecordedAndFailuresCounted() {
        assertThat(jobs.run("cart-purge", () -> 3)).isEqualTo(3);
        assertThat(status("cart-purge")).containsEntry("last_outcome", "SUCCEEDED").containsEntry("last_item_count", 3)
            .containsEntry("consecutive_failures", 0);
        assertThat(jobs.run("cart-purge", () -> {
            throw new QueryTimeoutException("slow");
        })).isEqualTo(-1);
        assertThat(jobs.run("cart-purge", () -> {
            throw new ScheduledJobs.FindingException("broken");
        })).isEqualTo(-1);
        assertThat(status("cart-purge")).containsEntry("last_outcome", "FAILED")
            .containsEntry("last_error_category", "INTEGRITY_CHECK_FAILED").containsEntry("consecutive_failures", 2)
            .containsEntry("succeeded_once", true);
        jobs.run("cart-purge", () -> 0);
        assertThat(status("cart-purge")).containsEntry("consecutive_failures", 0);
        assertThatThrownBy(() -> jobs.run("unknown-job", () -> 0)).isInstanceOf(IllegalArgumentException.class);
    }

    /** Task 20A (F-19A-03): instances firing at the same tick run a runOnce job exactly once. */
    @Test
    void aSingleInstanceJobRunsOncePerTickAcrossInstances() throws Exception {
        String name = "inventory-ledger-check";
        jobs.run(name, () -> 0);
        jdbc.sql("update scheduled_job_status set last_started_at = :t where job_name = :n")
            .param("t", java.sql.Timestamp.from(clock.instant().minus(java.time.Duration.ofDays(1)))).param("n", name)
            .update();
        java.util.concurrent.atomic.AtomicInteger executed = new java.util.concurrent.atomic.AtomicInteger();
        int instances = 4;
        java.util.concurrent.CountDownLatch start = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(instances);
        java.util.List<java.util.concurrent.Future<Integer>> results = new java.util.ArrayList<>();
        try {
            for (int i = 0; i < instances; i++) {
                ScheduledJobs instance = new ScheduledJobs(jdbc, clock);
                results.add(pool.submit(() -> {
                    start.await();
                    return instance.runOnce(name, java.time.Duration.ofMinutes(30), executed::incrementAndGet);
                }));
            }
            start.countDown();
            java.util.List<Integer> outcomes = new java.util.ArrayList<>();
            for (var result : results) {
                outcomes.add(result.get());
            }
            assertThat(executed.get()).isEqualTo(1);
            assertThat(outcomes).containsOnlyOnce(1).containsOnly(1, -2);
        } finally {
            pool.shutdownNow();
        }
        assertThat(status(name)).containsEntry("last_outcome", "SUCCEEDED");
        // Within the gap a later tick is skipped as well.
        assertThat(jobs.runOnce(name, java.time.Duration.ofMinutes(30), () -> 7)).isEqualTo(-2);
    }
}
