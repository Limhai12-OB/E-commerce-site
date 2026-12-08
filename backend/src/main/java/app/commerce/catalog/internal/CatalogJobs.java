package app.commerce.catalog.internal;

import app.commerce.shared.jobs.ScheduledJobs;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Schedule of the media orphan clean-up, recorded in scheduled_job_status. */
@Component
class CatalogJobs {

    private final ScheduledJobs jobs;
    private final MediaService media;

    CatalogJobs(ScheduledJobs jobs, MediaService media) {
        this.jobs = jobs;
        this.media = media;
    }

    @Scheduled(fixedDelayString = "${app.media.orphan-cleanup-interval:PT6H}", initialDelayString = "PT10M")
    void purgeOrphans() {
        jobs.run("media-orphan-cleanup", media::purgeOrphans);
    }
}
