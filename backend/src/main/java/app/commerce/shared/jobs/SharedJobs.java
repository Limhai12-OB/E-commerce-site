package app.commerce.shared.jobs;

import app.commerce.shared.idempotency.IdempotencyService;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Schedule of the shared kernel's own job; the work stays in {@link IdempotencyService}. */
@Component
class SharedJobs {

    private final ScheduledJobs jobs;
    private final IdempotencyService idempotency;

    SharedJobs(ScheduledJobs jobs, IdempotencyService idempotency) {
        this.jobs = jobs;
        this.idempotency = idempotency;
    }

    @Scheduled(fixedDelayString = "${app.cleanup.interval:PT15M}", initialDelayString = "${app.cleanup.initial-delay:PT1M}")
    void idempotencyCleanup() {
        jobs.run("idempotency-cleanup", idempotency::purgeExpired);
    }
}
