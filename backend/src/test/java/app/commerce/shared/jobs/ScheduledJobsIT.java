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
}
