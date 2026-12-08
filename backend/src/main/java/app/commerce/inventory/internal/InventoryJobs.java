package app.commerce.inventory.internal;

import app.commerce.shared.jobs.ScheduledJobs;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Schedules of the inventory module (through the services' transactional proxies), recorded in scheduled_job_status.
 * A ledger mismatch is audited by the check itself and recorded here as a failed run (INTEGRITY_CHECK_FAILED).
 */
@Component
class InventoryJobs {

    private final ScheduledJobs jobs;
    private final InventoryQueryService queries;
    private final LowStockMonitor lowStock;

    InventoryJobs(ScheduledJobs jobs, InventoryQueryService queries, LowStockMonitor lowStock) {
        this.jobs = jobs;
        this.queries = queries;
        this.lowStock = lowStock;
    }

    @Scheduled(cron = "${app.inventory.ledger-check-cron:0 30 2 * * *}", zone = "Asia/Phnom_Penh")
    void ledgerCheck() {
        jobs.runOnce("inventory-ledger-check", java.time.Duration.ofMinutes(30), () -> {
            InventoryQueryService.LedgerCheck result = queries.scheduledLedgerCheck();
            if (!result.consistent()) {
                throw new ScheduledJobs.FindingException("inventory ledger mismatch");
            }
            return (int) Math.min(result.balancesChecked(), Integer.MAX_VALUE);
        });
    }

    @Scheduled(fixedDelayString = "${app.inventory.low-stock-interval:PT15M}", initialDelayString = "PT2M")
    void lowStockMonitor() {
        jobs.run("low-stock-monitor", () -> {
            LowStockMonitor.Result result = lowStock.run();
            return result.opened() + result.closed();
        });
    }
}
