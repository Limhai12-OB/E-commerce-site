package app.commerce.identity.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import app.commerce.shared.jobs.ScheduledJobs;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Removes expired abuse counters and old challenges. Expired sessions are removed by Spring Session JDBC's own cleanup
 * job ({@code spring.session.jdbc.cleanup-cron}, every minute by default).
 */
@Component
class IdentityMaintenance {

    private static final Logger log = LoggerFactory.getLogger(IdentityMaintenance.class);

    private final Throttle throttle;
    private final Challenges challenges;

    private final ScheduledJobs jobs;

    IdentityMaintenance(Throttle throttle, Challenges challenges, ScheduledJobs jobs) {
        this.jobs = jobs;
        this.throttle = throttle;
        this.challenges = challenges;
    }

    @Scheduled(cron = "${app.maintenance.identity-cron:0 17 * * * *}")
    void purge() {
        jobs.run("identity-maintenance", () -> {
            int counters = throttle.purge();
            int expired = challenges.purge();
            if (counters + expired > 0) {
                log.info("Removed {} abuse counters and {} expired challenges", counters, expired);
            }
            return counters + expired;
        });
    }
}
