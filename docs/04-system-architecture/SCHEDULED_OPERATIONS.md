# Scheduled Operations

## Document Control

| Field | Value |
|---|---|
| Document | Scheduled Operations |
| Version | 1.0 |
| Status | Draft, not approved |
| Created | 2026-12-08 (Task 19A) |
| Related | [MODULE_DESIGN.md](MODULE_DESIGN.md), [ADR-007](ADR/ADR-007-database-backed-async.md), [TASK_19A_BACKEND_IMPLEMENTATION_REPORT.md](../08-development/TASK_19A_BACKEND_IMPLEMENTATION_REPORT.md) |

## 1. Principles

- **In process:** jobs run inside the modular monolith with Spring scheduling. There is no separate scheduler, queue or broker (ADR-001, ADR-007).
- **Recorded:** every job runs through `shared.jobs.ScheduledJobs`, which records the last start, finish, outcome, item count, failure category and consecutive failures in `scheduled_job_status`.
  - A failing job is logged with its category only, never its message.
  - A failure does not stop later runs.
  - An integrity finding (audit chain break, ledger mismatch) is recorded as FAILED with INTEGRITY_CHECK_FAILED.
- **Safe on several instances:** each job is safe through its own conditional updates, `FOR UPDATE SKIP LOCKED` claims, unique indexes or idempotent deletes. The recorder adds no lock; with several instances, the status row shows the latest run of any instance.
- **Bounded:** batch sizes, leases and retry counts are fixed per job. Intervals are configurable.
- **Disabled in tests:** tests run jobs explicitly.

## 2. Job Catalogue

| Job name | Module | Default schedule | Setting | What it does | Multi-instance safety |
|---|---|---|---|---|---|
| `notification-delivery` | notification | every 5 s (after 10 s) | `APP_NOTIFICATIONS_POLL_INTERVAL` | Expires unsent messages whose secret expired; fails messages whose claim ran out after the last attempt (INTERRUPTED); claims up to 20 due messages with a 2-minute lease and sends them; records each attempt | `FOR UPDATE SKIP LOCKED` claim, lease, outcome written only while the claim is held |
| `idempotency-cleanup` | shared | every 15 min (after 1 min) | `app.cleanup.interval` | Deletes expired idempotency records | Idempotent delete |
| `identity-maintenance` | identity | hourly at minute 17 | `app.maintenance.identity-cron` | Removes expired abuse counters and verification challenges | Idempotent delete |
| `media-orphan-cleanup` | catalog | every 6 h (after 10 min) | `app.media.orphan-cleanup-interval` | Deletes stored images no row refers to after the grace period | Deleting a missing object is harmless |
| `audit-chain-verification` | audit | 02:30 UTC daily | `app.audit.chain-verification-cron` | Verifies the audit hash chain | Read-only |
| `cart-purge` | cart | 03:15 Phnom Penh daily | `app.cart.purge-cron` | Deletes carts inactive past the retention period | Idempotent delete |
| `inventory-ledger-check` | inventory | 02:30 Phnom Penh daily | `app.inventory.ledger-check-cron` | Compares balances with the ledger; audits a mismatch | Read-only check; each instance that runs it audits a mismatch it finds |
| `low-stock-monitor` | inventory | every 15 min (after 2 min) | `APP_INVENTORY_LOW_STOCK_INTERVAL` | Opens a signal when a SKU falls to or below its level, closes it on recovery, level removal or deactivation | Partial unique index and `ON CONFLICT DO NOTHING`; closing is idempotent |

## 3. Observability

- **Status:** `scheduled_job_status` (view `report_scheduled_job`). Holders of AUDIT_VIEW see the alert `SCHEDULED_JOBS_FAILING` (EP-RPT-05) when any job's last run failed.
- **Logs:** a failure is logged at ERROR with the job name and category; audit chain and ledger findings keep their own logs and audit records.
- **Not built:** metrics export and external alerting (deployment is deferred, see the AWS considerations in the Task 19A report).

## 4. Not Scheduled

- **Order expiry:** only online-paid orders expire (FR-INV-020) and online payment is deferred (UBD-11). Cash orders never expire, so no expiry job exists.
- **Report delivery by email:** not requested.
- **Retention purges of personal data:** UBD-29 is open.

## Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-08 | Task 19A: job catalogue, recording, multi-instance safety, observability. Not approved. |
