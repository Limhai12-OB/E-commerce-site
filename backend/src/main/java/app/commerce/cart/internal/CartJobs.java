package app.commerce.cart.internal;

import app.commerce.shared.jobs.ScheduledJobs;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Schedule of the cart purge (through the service's transactional proxy), recorded in scheduled_job_status. */
@Component
class CartJobs {

    private final ScheduledJobs jobs;
    private final CartService carts;

    CartJobs(ScheduledJobs jobs, CartService carts) {
        this.jobs = jobs;
        this.carts = carts;
    }

    @Scheduled(cron = "${app.cart.purge-cron:0 15 3 * * *}", zone = "Asia/Phnom_Penh")
    void purge() {
        jobs.run("cart-purge", carts::purgeExpired);
    }
}
