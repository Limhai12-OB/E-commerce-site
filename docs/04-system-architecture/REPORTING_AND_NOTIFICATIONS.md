# Reporting, Dashboard, and Notification Design

## Document Control

| Field | Value |
|---|---|
| Document | Reporting, Dashboard, and Notification Design |
| Version | 1.0 |
| Status | Draft, not approved |
| Created | 2026-12-08 (Task 19A) |
| Related | [API_SPECIFICATION.md](../07-api/API_SPECIFICATION.md) Section 7G, [TASK_19A_BACKEND_IMPLEMENTATION_REPORT.md](../08-development/TASK_19A_BACKEND_IMPLEMENTATION_REPORT.md) (metric catalogue), [SCHEDULED_OPERATIONS.md](SCHEDULED_OPERATIONS.md) |

## 1. Reporting Architecture

- **Source:** the PostgreSQL operational database through read-only `report_*` views published by the owning modules. There is no separate analytics database, warehouse, cache or search engine.
- **Reading:** one read-only REPEATABLE READ transaction per report, so all figures of a report come from one snapshot.
  - Statement timeout: `APP_REPORTING_STATEMENT_TIMEOUT`, default 15 s.
  - Fixed SQL with bound parameters.
- **Time:** timestamps are stored in UTC. Request dates are whole days in `APP_REPORTING_ZONE` (default Asia/Phnom_Penh, owner decision of 2026-12-08), read as half-open intervals. Grouping is by day, ISO week or month in that zone.
- **Truthfulness:**
  - Every figure is computed from recorded data; nothing is estimated, sampled or invented.
  - Empty periods give zeros, and a ratio or median without data is `null`.
  - Each report carries notes stating the basis of its figures.
- **Live and period figures:** queue sizes and stock are live at generation time; period figures use the timestamp named in the metric catalogue (placement, completion, recording, receipt, inspection, closure).
- **Scale:** the indexes on every period column and the bounded ranges and pages keep queries on the database itself. Summary tables or materialised views are a later option if measured volumes need them (report Section 17).

## 2. Report Catalogue

| Code | Permission | Kind |
|---|---|---|
| Overview (EP-RPT-01) | REPORT_OPERATIONS (+ sections for REPORT_SALES, REPORT_PERFORMANCE) | Live work queues and period figures |
| ORDERS | REPORT_OPERATIONS | Orders by placement, state, method, customer type; completions and cancellations |
| FULFILLMENT | REPORT_OPERATIONS | Queues, completions, attempts, first-attempt rate, median hours to completion |
| INVENTORY | REPORT_OPERATIONS | Stock snapshot per SKU |
| LOW_STOCK | REPORT_OPERATIONS | SKUs at or below their level; signals opened |
| OUT_OF_STOCK | REPORT_OPERATIONS | Published SKUs without available stock |
| STOCK_MOVEMENTS | REPORT_OPERATIONS | Ledger movements by type |
| CANCELLATIONS_RETURNS | REPORT_OPERATIONS | Cancellation rate, requests by source and state, units back and inspected |
| PRODUCTS, CATEGORIES | REPORT_OPERATIONS | Owner-approved additions: units ordered, completed and returned per product or category |
| SUPPORT | REPORT_OPERATIONS | Owner-approved addition: inquiries received, closed, open, time to close |
| CUSTOMERS | REPORT_PERFORMANCE | Owner-approved addition: aggregate accounts and buyers, never lists of people |
| PERFORMANCE (EP-RPT-03) | REPORT_PERFORMANCE | Indicators against the previous period |
| SALES (EP-RPT-04) | REPORT_SALES | Operational figures: order value, completed value, recorded cash payments, amount awaiting payment (never revenue) |

## 3. Export

CSV only, for any report table, with REPORT_EXPORT and the report's permission.

- **Encoding:** UTF-8 with a byte-order mark (Khmer opens correctly in spreadsheet programs), RFC 4180 quoting, CRLF.
- **Formula injection:** text cells starting with `=`, `+`, `-`, `@`, tab or carriage return get an apostrophe; numbers are written unchanged.
- **Size:** at most 50,000 rows (configurable). A larger export is refused rather than cut short. Memory use is bounded by this limit; rows are not streamed from a database cursor.
- **Audit:** every export is audited.

## 4. Alerts (EP-RPT-05)

Alerts are computed live, per request; nothing is stored. Each alert appears only when there is something waiting and the caller holds the permission to act on it:

| Alert | Permission |
|---|---|
| ORDERS_AWAITING_CONFIRMATION, ORDER_EXCEPTIONS_OPEN | ORDER_VIEW |
| FAILED_DELIVERIES_AWAITING_REVIEW, PICKUPS_UNCOLLECTED | FULFILLMENT_MANAGE |
| CANCELLATION_REQUESTS_PENDING | CANCELLATION_DECIDE |
| RETURN_REQUESTS_PENDING | RETURN_DECIDE |
| RETURNED_GOODS_AWAITING_INSPECTION | INVENTORY_INSPECT |
| OUT_OF_STOCK, LOW_STOCK | INVENTORY_VIEW or REPORT_OPERATIONS |
| INQUIRIES_OPEN, NOTIFICATIONS_FAILED (7 days) | SUPPORT_HANDLE |
| APPROVALS_PENDING | ADJUSTMENT_APPROVE, TRANSFER_APPROVE or ACCESS_APPROVE |
| SCHEDULED_JOBS_FAILING | AUDIT_VIEW |

## 5. Notifications

- **Outbox:** messages are queued in the business transaction (`notification`, unique `dedup_key` = event type and subject). Messages exist exactly when the change committed.
- **Delivery:** at least once, never exactly once. A crash between handing a message to the transport and recording the outcome can repeat it.
  - At most 3 attempts per budget, with delays of 2, 4 and 8 minutes.
  - Permanent failures and template errors are not retried.
  - Expired secrets are never sent.
  - Only error categories are stored.
- **Attempt history:** `notification_attempt`, one row per attempt (SENT, RETRY_SCHEDULED, FAILED), written only by the instance that still holds the claim.
- **Manual resend:** FAILED messages only, at most 5 times, never for an erased one-time secret. The same record is reused with a new budget; the resend is audited.
- **Events and templates:**
  - Order events: placed, confirmed, payment recorded, cancelled.
  - Fulfillment events (Tasks 16A to 18A).
  - Task 19A after-sales events: cancellation request received and rejected; return requested, approved, rejected, received and inspected; inquiry received.
  - Registered customers only (guests: UBD-25). Plain text in English and Khmer; the Khmer texts are drafts awaiting native review.
  - Payloads hold the order reference and, where approved, amounts or the staff cancellation reason, never contact details, customer reasons, decision texts or notes.
- **Transport:** Mailpit in development only. The production email provider is undecided (UBD-25); without a sender bean, the email channel is unavailable and messages wait.

## Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-08 | Task 19A: reporting architecture, catalogue, export, alerts, notification reliability and administration. Not approved. |
