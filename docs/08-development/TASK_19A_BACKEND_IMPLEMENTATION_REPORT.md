# Task 19A Backend Implementation Report — Reporting, Analytics, Notifications, Scheduled Operations, and Backend Remediation

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | DEV-19A |
| Version | 1.0 |
| Status | Draft — Pending Project Owner Review |
| Date | 2026-12-08 |
| Baseline | Commit `b0f389a` on `main` (Task 18A) |
| Result | Implemented and verified locally; **not committed** |
| Approval | Not approved. Owner decisions taken during the task are listed in Section 4 and nowhere presented as broader approval. |

## 2. Summary

Task 19A completes the Milestone 5 backend, except reviews (deferred by the owner) and guest after-sales access (UBD-25). Backend only: no frontend, payment gateway, refund, CI/CD change, or AWS resource.

- **Reporting:** a dashboard overview, 11 operational reports, a performance report with the previous period, operational sales figures, and live alerts. Every report reads read-only `report_*` views in one snapshot under a statement timeout, in the Asia/Phnom_Penh reporting zone.
- **CSV export:** needs a new REPORT_EXPORT permission plus the report's own permission. Khmer-safe, protected against formula injection, bounded, and audited.
- **Notifications:** seven after-sales messages and an inquiry acknowledgement. Delivery now keeps a per-attempt history, refuses outcomes from a lost claim, and fails interrupted attempts. Staff with SUPPORT_HANDLE get a masked message log, statistics, and a bounded resend.
- **Scheduled operations:** every job records its runs in `scheduled_job_status` with failure categories. A new low-stock monitor opens and closes signals. Failing jobs raise an alert.
- **Remediation:**
  - Returns require the `returns.period_days` setting.
  - Customer-initiated returns are attributed to the customer.
  - The missing after-sales messages now exist.
  - Order expiry was reviewed and is not needed, since only online-paid orders expire.
- **Verification:**
  - `./mvnw -B -ntp verify`: 389 tests, all passing.
  - HTTP smoke test on a disposable database: 54 of 54 checks.
  - Synthetic 200,000-order timing: every report under 1 s.

## 3. Scope

| Required area | Delivered | Not delivered (reason) |
|---|---|---|
| Dashboard | EP-RPT-01 overview: live queues, today's figures, payments and customers sections by permission | — |
| Sales / recorded revenue | EP-RPT-04 operational figures (order value, completed value, recorded cash payments, awaiting payment) | Accounting revenue, net, refunds (UBD-59, UBD-21, UBD-44) |
| Orders, fulfillment, inventory, low stock | EP-RPT-02 `ORDERS`, `FULFILLMENT`, `INVENTORY`, `LOW_STOCK`, `OUT_OF_STOCK`, `STOCK_MOVEMENTS` | — |
| Products, customers, support | `PRODUCTS`, `CATEGORIES`, `SUPPORT`, `CUSTOMERS` (owner-approved additions, aggregates only) | Lists of individual customers (privacy) |
| Cancellations and returns | `CANCELLATIONS_RETURNS` | Refund figures (no refunds exist) |
| Filters and grouping | `from`/`to` dates, `groupBy` DAY, WEEK, MONTH, half-open, zone-aware, zero-filled | Free-form filters (allowlists only) |
| CSV export | Three export endpoints, REPORT_EXPORT, UTF-8 BOM, RFC 4180, formula guard, 50,000-row limit, audit | Streaming from a cursor (bounded in-memory build instead, Section 20) |
| Notification coverage | After-sales and inquiry events, km and en | Guest messages for after-sales (UBD-25) |
| Notification reliability | Attempt history, 3-attempt budget, terminal FAILED, INTERRUPTED, error categories, claim-safe outcomes | Exactly-once delivery (impossible with SMTP; at-least-once documented) |
| Notification administration | List, filter, detail with attempts, statistics, resend | Editing or composing messages |
| Scheduled operations | Recorder, low-stock monitor, configurable intervals, alert | Metrics export and external alerting (deployment) |
| Remediation | Return period, actor attribution, after-sales messages | Order expiry (no expiring orders exist, Section 12.4) |

## 4. Owner Decisions (2026-12-08)

Asked during the task because the prompt forbids inventing commercial policy. Only these points are treated as decided.

| Topic | Decision | What stays open |
|---|---|---|
| Return period (UBD-20) | Setting `returns.period_days`, **no default**. Requests answer 409 `RETURN_PERIOD_NOT_CONFIGURED` until it is set. Counted from order completion | The number of days |
| Sales report (UBD-59) | Operational, non-accounting figures only, never labelled revenue, no net or refund figures. REPORT_SALES to Business Owner and Accountant | Accounting revenue definition |
| Additional analytics | Products, categories, support under REPORT_OPERATIONS; customer aggregates under REPORT_PERFORMANCE; aggregates only; documented as additions | — |
| After-sales messages | Registered customers only; en plus a km draft for review; never staff notes or decision texts | Approved Khmer wording (F-07), guest messages (UBD-25) |
| Export | New REPORT_EXPORT (sensitive), Business Owner only, required with the report permission, every export audited | — |
| Timezone | Asia/Phnom_Penh, configurable (`APP_REPORTING_ZONE`); UTC storage | — |
| Reviews and support threads | Deferral confirmed in Task 18A; verified unchanged (Section 12.5) | UBD-38, UBD-62 |

## 5. Architecture

- **Module:** `reporting` (Spring Modulith). It reads only the published `report_*` views of the owning modules and never their tables or internal repositories. Allowed dependencies: `shared` and `audit` (for the export audit).
- **Views:** one migration per owning module publishes its views:
  - ordering: `report_order`, `report_order_line`, `report_order_exception`;
  - fulfillment: fulfillment, attempts, pickups;
  - inventory: balances, movements, low-stock signals;
  - catalog: products, SKUs, categories;
  - aftersales: cancellation, return requests, return lines, returned goods;
  - support: `report_inquiry`;
  - identity: `report_customer`;
  - approval: `report_approval_request`;
  - notification: `report_notification`;
  - shared: `report_scheduled_job`.

  Views expose only the columns reports need, with no contact details, notes or secrets.
- **Read only, enforced twice:**
  - Each report runs in `TransactionTemplate(readOnly, REPEATABLE_READ)` with `set_config('statement_timeout', …, true)`.
  - The grants callback revokes INSERT, UPDATE, DELETE and TRUNCATE on every `report\_%` view, because simple views are automatically updatable in PostgreSQL. Verified by `reportsReadInAReadOnlyTransactionWithATimeout`.
- **SQL safety:**
  - Fixed SQL with bound parameters.
  - Report codes, `groupBy`, `sort` and `table` come from enums or allowlists; anything else answers 400 (`requestsAreValidatedAgainstAllowlists`).
  - The bucket expression `date_trunc(:unit, col at time zone :zone)::date` uses bound values and `group by 1`.
- **No new infrastructure:** no analytics database, cache, broker or search engine.

## 6. Metric Catalogue

Period figures use the half-open interval [from 00:00, to + 1 day 00:00) in the reporting zone. "Live" figures are taken at generation time. Amounts are USD; orders in other currencies are counted separately (`ordersInOtherCurrencies`) and never summed. A ratio or median without data is `null`; nothing is estimated.

### 6.1 Overview (EP-RPT-01)

| Metric | Definition | Basis |
|---|---|---|
| `ordersPlacedToday` | Orders placed today (zone) | `placed_at` |
| `awaitingConfirmation`, `inFulfillment`, `readyForPickup`, `outForDelivery`, `uncollectedPickups` | Current work queues | Live state |
| `failedDeliveriesAwaitingReview`, `openOrderExceptions`, `pendingCancellationRequests`, `pendingReturnRequests`, `returnedGoodsAwaitingInspection`, `lowStockSkus`, `outOfStockPublishedSkus`, `openInquiries`, `pendingApprovals` | Waiting items | Live state |
| `ordersPlaced`, `placedThenCancelled`, `ordersCompleted` | Period figures (default last 30 days) | `placed_at`, `completed_at` |
| `paymentsRecordedToday`, `amountRecordedToday`, `ordersAwaitingPayment`, `amountAwaitingPayment` | Payments section, REPORT_SALES only | `paid_at`; live payment state |
| `newAccountsToday`, `newAccountsInPeriod` | Customers section, REPORT_PERFORMANCE only | Account `created_at` |

### 6.2 Operational Reports (EP-RPT-02)

| Code | Summary metrics | Series | Detail |
|---|---|---|---|
| ORDERS | `placed` and placed-by-state counts (`stillPlaced`, `confirmed`, `inFulfillment`, `completed`, `cancelled`, `expired`), `delivery`, `pickup`, `guestOrders`, `registeredOrders` (all by placement); `completedInPeriod` (`completed_at`); `cancelledInPeriod` (`closed_at`); `openNow` (live) | placed, completed, cancelled | state × method × customer type |
| FULFILLMENT | Live queues (`awaitingPreparation`, `prepared`, `assigned`, `outForDelivery`, `readyForPickup`, `uncollected`, `deliveryFailed`); `deliveredInPeriod`, `collectedInPeriod`, `medianHoursPlacedToCompleted` (fulfillments completed in the period); `attemptsDelivered`, `attemptsFailed`, `firstAttempts`, `firstAttemptsDelivered`, `firstAttemptDeliveryRatePercent` (attempts recorded in the period); `failedAttemptsAwaitingReview` (live) | delivered, collected, failed attempts | method × state |
| INVENTORY | `activeSkus`, `outOfStock` (available ≤ 0), `lowStock` (available ≤ level), `withoutLowStockLevel`; live, active SKUs of non-archived products at the active location | — | Per SKU: sellable, reserved, available, damaged, returned pending, on hold, level |
| LOW_STOCK | `lowStock` (live), `signalsOpenedInPeriod`, `openSignals` | signals opened | Low SKUs |
| OUT_OF_STOCK | `outOfStockPublished`: published products' SKUs with available ≤ 0 | — | SKUs |
| STOCK_MOVEMENTS | `movements`, `receivedUnits`, `deductedUnits`, `restoredFromReturnsUnits`, `adjustments` (ledger `occurred_at`) | received, deducted, adjustments | Per movement type: count and deltas |
| CANCELLATIONS_RETURNS | `ordersPlaced`, `placedThenCancelled`, `cancellationRatePercent` (placement cohort); cancellation requests by source and decision; `returnRequests`, decisions, `returnUnitsRequested`; `unitsReceivedBack`, `unitsRecoveredFromFailedDelivery`, `unitsInspectedSellable`, `unitsInspectedDamaged` (receipt and inspection times); `itemsAwaitingInspection` (live) | cancellation requests, return requests, units received back | kind × source × state |
| PRODUCTS | `productsWithActivity`; per product `unitsOrdered`, `orders` (orders placed, not cancelled or expired), `unitsCompleted` (completed in period), `unitsReturnRequested`; `completedLineValue` only with REPORT_SALES. Sort allowlist | — | Products |
| CATEGORIES | `categoriesWithActivity`; per category the same unit figures (current classification, Section 20) | — | Categories |
| SUPPORT | `received`, `fromSignedInCustomers`, `fromGuests`, `linkedToOrder`, `stillOpen`, `closedInPeriod`, `medianHoursToClose`, `openUnassigned` | received, closed | — |
| CUSTOMERS | `newAccounts`, `activeAccountsNow`, `buyingCustomers`, `firstTimeBuyers`, `returningBuyers` (ordered before the period), `customersWithSeveralOrders`. Aggregates only; guest orders cannot be linked to people | new accounts, registered orders, guest orders | Customers by number of orders (1, 2, 3–5, 6+) |

### 6.3 Performance (EP-RPT-03)

Indicators: `ordersPlaced`, `ordersCompleted`, `cancellationRatePercent`, `medianHoursPlacedToCompleted`, `firstAttemptDeliveryRatePercent`, `returnRequests`, `newCustomerAccounts`, `inquiriesReceived`, `medianHoursToCloseInquiry`. Each indicator gives `current`, `previous` (the previous period of the same length, `previousFrom` to `previousTo`), `change` and `changePercent` (`null` when previous is 0 or missing).

### 6.4 Sales (EP-RPT-04)

| Metric | Definition | Basis |
|---|---|---|
| `orderValuePlaced` | Totals of orders placed and not cancelled or expired | `placed_at` |
| `ordersCompleted`, `completedOrderValue`, `completedItemsValue`, `completedDeliveryCharges` | Completed orders and their totals, item subtotals, delivery charges | `completed_at` |
| `paymentsRecorded`, `recordedPaymentAmount` | Offline payments recorded by staff | `paid_at` |
| `ordersAwaitingPayment`, `amountAwaitingPayment` | Open orders with payment awaiting or pending verification | Live |
| `breakdown` | By fulfillment method and payment method | As above |

Never "revenue": no refunds, discounts, taxes or net amounts exist (UBD-59, UBD-21). The report says so in its notes.

## 7. Periods, Grouping, and Timezone

- `from` and `to` are inclusive dates in `APP_REPORTING_ZONE`, converted to [from 00:00, to + 1 day 00:00) against UTC timestamps. Without dates, the period is the last 30 days up to today.
- At most 366 days (`APP_REPORTING_MAX_RANGE_DAYS`). A reversed range answers 400 `INVALID_RANGE`; a longer one 400 `RANGE_TOO_LONG`.
- DAY, WEEK (ISO, Monday) and MONTH buckets carry their first day as the label. Every bucket appears, empty ones as zero.
- Evidence:
  - `ReportPeriodTest`: zone conversion, the default period, week and month starts, refusals.
  - `theOrdersReportCountsByPlacementInTheReportingZone`: an order at 23:30 Phnom Penh on the last day is counted; one at 00:00 the next day is not.

## 8. Export

- **Endpoints:**
  - `GET /api/v1/admin/reports/operations/{code}/export` (`table=detail` by default, or `series`);
  - `GET /api/v1/admin/reports/performance/export`;
  - `GET /api/v1/admin/reports/sales/export`.
- **Permission:** REPORT_EXPORT and the report's own permission. A user with only one of them gets 403.
- **Format:** UTF-8 with a byte-order mark, header row of column keys, RFC 4180 quoting, CRLF, `Content-Disposition: attachment`.
- **Formula guard:** text starting with `=`, `+`, `-`, `@`, tab or CR gets a leading apostrophe. Numbers are never altered, so negatives stay numeric (`CsvTest`).
- **Bound:** the reader fetches `limit + 1` rows. More than 50,000 rows answers 422 `EXPORT_TOO_LARGE`; an export is never truncated. Memory is bounded by the limit.
- **Audit:** `REPORT_EXPORTED`, written independently of the read-only transaction, with report code, period, table and row count. The audit holds no data values (`anExportIsCsvAndAudited`; smoke check "export audited").

## 9. Alerts (EP-RPT-05)

Computed live per request; nothing is stored. Each alert appears only when there are waiting items **and** the caller holds the permission to act on them. The mapping is in REPORTING_AND_NOTIFICATIONS.md Section 4. Evidence: `permissionsFollowTheOwnerDecisions` and the smoke check that the Inventory Manager sees LOW_STOCK but not INQUIRIES_OPEN or APPROVALS_PENDING.

## 10. Notifications

### 10.1 Event Coverage

| Event | Recipient | Payload | Since |
|---|---|---|---|
| ORDER_PLACED, ORDER_CONFIRMED, PAYMENT_RECORDED, ORDER_CANCELLED | Customer or guest contact | Reference and approved amounts or reason | 16A to 18A |
| Fulfillment events (dispatch, ready for pickup, delivered, collected, failed attempt) | Customer or guest contact | Reference | 17A |
| CANCELLATION_REQUESTED, CANCELLATION_REJECTED | Registered customer | Reference | **19A** |
| RETURN_REQUESTED, RETURN_APPROVED, RETURN_REJECTED, RETURN_RECEIVED, RETURN_INSPECTED | Registered customer | Reference | **19A** |
| INQUIRY_RECEIVED | Signed-in customer who sent the inquiry | none | **19A** |
| Staff account messages (invitations, resets) | Staff | One-time secrets with expiry | 14 |

- **Delivery path:** `aftersales` publishes the sealed `AfterSalesEvent` and `support` publishes `InquiryReceived`, both after the business change.
- **Deduplication:** `AfterSalesMessages` queues each message once, keyed by `EVENT:subjectId`, in the order's language.
- **Guests:** guest orders and guest inquiries are not messaged (UBD-25) (`guestOrdersAreNotMessaged`, `aSignedInCustomersInquiryIsAcknowledgedButAGuestsIsNot`).
- **Content:** decision texts, customer reasons and staff notes never enter a payload (smoke check "no decision text in any payload").

### 10.2 Templates

Plain text in English and Khmer. The Khmer texts are drafts flagged for native-speaker review (F-07). Every after-sales template names the order reference in both languages (`everyAfterSalesMessageNamesTheOrderInBothLanguages`).

### 10.3 Reliability

- **Claims:** up to 20 due messages per batch with `FOR UPDATE SKIP LOCKED`, under a 2-minute lease.
- **Outcomes:** written only `where state = 'SENDING' and attempts = :attempt`, so a worker whose claim expired and was taken over cannot record an outcome (`aWorkerWhoseClaimWasTakenOverCannotRecordAnOutcome`).
- **Attempt history:** one append-only `notification_attempt` row per attempt (SENT, RETRY_SCHEDULED, FAILED) with an error category only (TRANSPORT, PERMANENT, TEMPLATE, INTERRUPTED, …). Never a server message or address.
- **Budget:** 3 attempts (`attempts - attempt_base`) with 2, 4 and 8-minute delays. Permanent and template errors fail at once.
- **Interrupted attempts:** a message whose lease ran out after the last attempt becomes FAILED with INTERRUPTED (`aClaimThatRanOutAfterTheLastAttemptFailsAsInterrupted`).
- **Guarantee:** at least once, never exactly once. A crash between the SMTP hand-off and the outcome write can repeat a message.

### 10.4 Administration (SUPPORT_HANDLE)

- **Viewing:** list with filters (state, event type, recipient type, period ≤ 366 days, paging), detail with attempts, and statistics.
  - Only customer and guest messages are shown; staff account messages are excluded.
  - The destination is masked (`s***@example.test`).
  - The only payload field shown is the order reference; never a secret.
- **Resend:**
  - FAILED messages only.
  - Refused for messages that carried a now-erased secret, after 5 resends, or when the customer can no longer receive messages.
  - A conditional update requeues the same record with a new budget, so concurrent resends queue once (`concurrentResendsQueueTheMessageOnce`).
  - Audited as `NOTIFICATION_RESENT`.
- **Evidence:** `NotificationAdminIT` (6 tests, Mailpit). The smoke test ran resend, the refused second resend, the worker delivery (attempt 4, SENT) and Mailpit receipt.

## 11. Scheduled Operations

See SCHEDULED_OPERATIONS.md for the job catalogue.

- **Recording:** all eight jobs run through `ScheduledJobs.run`, which upserts the start, finish, outcome, item count, category (TIMEOUT, LOCK_CONFLICT, DATABASE, INTEGRITY_CHECK_FAILED, UNEXPECTED) and consecutive failures.
- **Placement:** scheduled entry points moved out of transactional services into small `*Jobs` classes, so a schedule never runs inside a long transaction.
- **Low-stock monitor (FR-INV-006):** every 15 minutes it closes signals that recovered, lost their level or were deactivated, then opens signals for SKUs at or below their level. One open signal per SKU is enforced by a partial unique index and `ON CONFLICT DO NOTHING` (`aFallBelowTheLevelIsRecordedOnceAndClosedOnRecovery`).
- **Alert:** AUDIT_VIEW holders see SCHEDULED_JOBS_FAILING. The recorder itself is covered by `runsAreRecordedAndFailuresCounted`.

## 12. Remediation

### 12.1 Return Period (F-18A-03)

- `returns.period_days` (schema `positive-days-v1`, RESTRICTED, editable with SETTINGS_MANAGE, dependency UBD-20) is added with a NULL value.
- Requests answer 409 `RETURN_PERIOD_NOT_CONFIGURED` until it is set, and 409 `RETURN_PERIOD_ENDED` (with `periodDays` and `endedAt`) after completion plus the period. The end instant is included.
- The customer after-sales view shows `returnEligibility`.
- Evidence: `ReturnPeriodTest`, `returnsAreRefusedUntilAReturnPeriodIsSet`, `returnsAreRefusedOnceThePeriodFromCompletionHasEnded`, and smoke checks (refused, 0 refused, 14 set, accepted).

### 12.2 Return History Actor (F-18A-06)

Customer-initiated return requests are now recorded with actor type CUSTOMER and the customer id (`aCustomersReturnRequestIsAttributedToTheCustomerAndPublishesEvents`; smoke check "return history names the customer").

### 12.3 After-Sales Messages (F-18A-04)

Implemented as in Section 10.1, with the owner's approval of draft texts.

### 12.4 Order Expiry (F-18A-05)

Reviewed; not implemented:

- FR-INV-020 and SM-02 EXPIRED apply only to orders awaiting online payment.
- Online payment is deferred (UBD-11), and cash orders never expire.
- An expiry job would invent a commercial rule.

The `expired` figure stays in reports (always 0 until then).

### 12.5 Deferrals Verified

- **Reviews:** no review table, endpoint or permission exists.
- **Support:** remains the contact form with staff handling, with no customer thread.

Both checked against the schema (`FlywayMigrationIT` table list) and the API catalogue.

### 12.6 Other Findings Reviewed

See the closure matrix (Section 18).

## 13. Database Changes

Twelve additive migrations, `V202612081400` to `V202612081500`. No applied migration was changed.

| Migration | Content |
|---|---|
| 1400 ordering | `report_order` (with payment), `report_order_line`, `report_order_exception`; indexes on `completed_at`, `closed_at`, `paid_at` |
| 1410 fulfillment | Fulfillment, attempt, pickup views; period indexes |
| 1420 inventory | Balance and movement views; `inventory_low_stock_signal` (partial unique open index); `report_low_stock_signal` |
| 1430 catalog | Product, SKU, category views |
| 1440 aftersales | Request, line, returned goods views; period indexes |
| 1450 support | `report_inquiry` (no contact details or message text) |
| 1460 identity | `report_customer` (id, status, created; no contact details) |
| 1470 approval | `report_approval_request` |
| 1480 notification | `attempt_base`, `resend_count`; `notification_attempt`; `report_notification` |
| 1490 access | Permission REPORT_EXPORT; grants REPORT_SALES and REPORT_EXPORT to Business Owner, REPORT_SALES to Accountant |
| 1495 configuration | `returns.period_days` with SQL NULL value |
| 1500 shared | `scheduled_job_status`, `report_scheduled_job` |

- **Grants:**
  - `notification_attempt`: append-only.
  - `inventory_low_stock_signal`: no DELETE.
  - All report views: write-revoked.
  - The application role keeps no DDL.
- **Evidence:**
  - `FlywayMigrationIT`: clean install.
  - `DatabaseUpgradeIT.aTask18ADatabaseUpgradesInPlace`: upgrade from Task 18A with data.
  - `scripts/dev.sh migrate` on the local development database: 12 applied.

## 14. Permissions

### 14.1 Changes

| Change | Effect |
|---|---|
| New REPORT_EXPORT (PG-RPT, sensitive) | Business Owner only |
| REPORT_SALES granted | Business Owner, Accountant. Accountant now holds a sensitive permission, so needs the second factor |
| REPORT_SALES assignable to custom roles | Removed from `NOT_YET_ASSIGNABLE` |
| Endpoint permissions | Section 7G of API_SPECIFICATION.md; least privilege verified by `permissionsFollowTheOwnerDecisions`, `NotificationAdminIT` and the smoke 403 checks |

### 14.2 Role-Permission Matrix (as seeded, read from the local database after migration)

| Reference role | Permissions |
|---|---|
| BUSINESS_OWNER | ACCESS_APPROVE, ADJUSTMENT_APPROVE, AUDIT_VIEW, MIGRATION_APPROVE, REPORT_EXPORT, REPORT_OPERATIONS, REPORT_PERFORMANCE, REPORT_SALES |
| ADMINISTRATOR | CATALOG_MANAGE, CUSTOMER_EDIT, CUSTOMER_VIEW, MIGRATION_IMPORT, PRICE_CHANGE, SETTINGS_MANAGE, STAFF_MANAGE |
| ORDER_MANAGER | CANCELLATION_DECIDE, FULFILLMENT_MANAGE, INVENTORY_VIEW, ORDER_MANAGE, ORDER_VIEW, PAYMENT_RECORD, PICKUP_HANDOVER, REPORT_OPERATIONS, RETURN_DECIDE |
| INVENTORY_MANAGER | ADJUSTMENT_EXECUTE, ADJUSTMENT_REQUEST, INVENTORY_COUNT, INVENTORY_INSPECT, INVENTORY_RECEIVE, INVENTORY_VIEW, MIGRATION_IMPORT, REPORT_OPERATIONS, SALES_HOLD_MANAGE, TRANSFER_RECORD, TRANSFER_REQUEST |
| CUSTOMER_SUPPORT | CUSTOMER_EDIT, CUSTOMER_VIEW, ORDER_VIEW, SUPPORT_HANDLE |
| ACCOUNTANT | REPORT_SALES |
| *(no role)* | FINANCE_RECONCILE, OVERSIGHT_CONFIGURE, PAYMENT_VIEW, REFUND_APPROVE, REFUND_EXECUTE, REFUND_REQUEST, TRANSFER_APPROVE |

Points for Task 20A: see Section 22.

## 15. Security

- **Authorization:** every new endpoint is staff-only, with method security. Unauthenticated calls answer 401 (checked on the running backend). Unsafe calls need CSRF and an allowed origin, unchanged.
- **Data minimisation:**
  - Report views carry no contact details, addresses, notes or message bodies.
  - The customer report is aggregate only.
  - The notification log masks destinations and shows only the order reference.
  - Secrets and pickup codes are never shown, exported or logged; the smoke log scan found no customer data.
- **Denial of service:** bounded ranges (366 days), page sizes (100), export rows (50,000), a statement timeout (15 s, answering 503 `REPORT_TIMEOUT`) and read-only snapshots.
- **Injection:** allowlists and bound parameters (Section 5); CSV formula guard (Section 8).
- **Audit:** `REPORT_EXPORTED`, `NOTIFICATION_RESENT`. Reading reports is not audited, which is consistent with other reads.
- **Reports never mutate:** read-only transactions and revoked view writes. The smoke run found no report-written rows besides the export audit.

## 16. Tests

| Kind | New or changed in Task 19A |
|---|---|
| Unit | `CsvTest` (3), `ReportPeriodTest` (4), `ReturnPeriodTest` (2), `AfterSalesTemplatesTest` (3) |
| PostgreSQL integration | `ReportingIT` (7, deterministic fixture week 2021-03-01..07 with orders A–F inserted directly, exact counts, amounts and zone boundaries), `NotificationAdminIT` (6), `AfterSalesMessagesIT` (3, Mailpit), `LowStockMonitorIT` (1), `ScheduledJobsIT` (1), `AftersalesIT` (+4), `FlywayMigrationIT` (12 versions, 3 tables), `DatabaseUpgradeIT` (+1, Task 18A upgrade) |
| Concurrency | Concurrent resends; claim takeover; low-stock signal uniqueness |
| Security | Permission matrix per endpoint, export double permission, masked log, no staff messages, read-only and timeout |
| Regression | Full suite (389) including all earlier ITs and `ModularityTest` |

No test was weakened. During the task, the low-stock fixture first changed balances without ledger movements, which broke ten unrelated ledger checks. The fixture was corrected to write movements; the checks were kept.

## 17. Verification (local, 2026-12-08)

### 17.1 Commands

| Command | Exit | Result |
|---|---|---|
| `cd backend && ./mvnw -B -ntp verify` | 0 | BUILD SUCCESS: 389 tests (115 unit, 274 PostgreSQL integration), 0 failures, 0 errors, 0 skipped; `ModularityTest` passed (354 at Task 18A) |
| `scripts/dev.sh migrate` (local development database, upgrade from 18A) | 0 | 12 migrations applied, now at `v202612081500` |
| `scripts/dev.sh backend --mail` | — (stopped by me) | Health `UP`; reports, alerts, notifications answer 401 without a session; `notification-delivery` recorded SUCCEEDED; 0 ERROR log lines |
| Smoke backend (jar on disposable `commerce_smoke`, port 8091, `local,dev-notifications`) | — (stopped by me; database and media folder removed) | 54/54 checks (Section 17.2) |
| Remote CI | — | Not run (deferred by the project owner) |

### 17.2 HTTP Smoke Test

Signed-in staff of six roles, each with the second factor. The checks covered:

- **Returns:**
  - refused while the period was unset;
  - 0 days refused;
  - 14 days set by the Administrator;
  - return accepted and attributed to the customer;
  - approval queued RETURN_REQUESTED and RETURN_APPROVED once each, with no decision text, and Mailpit received the messages.
- **Cancellation:** rejected request queued "received" and "rejected".
- **Reports:**
  - overview with payments and customers sections;
  - all 11 operational reports;
  - orders and completions counted;
  - low-stock SKU listed;
  - performance;
  - Accountant sales with the recorded payment and no "revenue" key.
- **Report permissions:** 403 for Accountant on operational reports, and for the Inventory Manager on sales and on export.
- **Export:** CSV with BOM and header, audited.
- **Alerts:** filtered by permission.
- **Notification administration:**
  - masked log;
  - 403 for the Order Manager;
  - resend, then a refused second resend;
  - worker sent attempt 4, received by Mailpit;
  - statistics.
- **Jobs and integrity:** delivery job SUCCEEDED; inventory ledger consistent; no report-written rows.

The backend log had no ERROR lines and no customer data.

### 17.3 Performance (synthetic, isolated)

- **Data:** the disposable `commerce_smoke` database only, filled with 200,002 orders spread over 365 days (70% completed, 10% cancelled), 400,002 lines, 5,001 customer accounts and payment rows. Never the development database. Dropped afterwards.
- **Method:** median of 3 HTTP requests as Business Owner, on one laptop with PostgreSQL in Docker.

| Request | 30 days (ms) | 366 days (ms) |
|---|---|---|
| Overview | 54 | — |
| ORDERS | 45 | 313 |
| FULFILLMENT | 12 | 11 |
| CANCELLATIONS_RETURNS | 10 | 20 |
| PRODUCTS | 122 | 857 |
| CUSTOMERS | 42 | 141 |
| INVENTORY | 8 | 10 |
| PERFORMANCE | 25 | 152 |
| SALES (day / month) | 127 / 124 | 388 / 500 |
| ORDERS series CSV | — | 241 |
| Alerts | 8 | — |

- **EXPLAIN ANALYZE:**
  - Period counts use the new indexes: `customer_order_placed_at_idx` 6.9 ms for 30 days; `customer_order_completed_at_idx` 1.7 ms.
  - The product aggregation over 366 days scans `order_line` and orders sequentially (370 ms), which is the expected plan when most rows qualify.
  - The live "awaiting payment" figure is a parallel scan (23 ms).
- **Conclusion:** indicative only. It is not a load test, used no production hardware, and ran no concurrent users (F-NFR stays open). If production volume grows well past this, the first candidates are a product-day summary table and a partial index on open payment states.

## 18. Findings Closure Matrix (Tasks 15A to 18A)

| ID | Description | Status after 19A | Evidence | Dependency | Target |
|---|---|---|---|---|---|
| F-07 | Khmer message text is a draft | Open; 8 more drafts added | `MessageTemplates`, `AfterSalesTemplatesTest` | Native speaker review | Before launch |
| F-15A-01 | Technical limits proposed without approval | Carried forward; new limits in Section 19 | — | Owner confirmation | Task 20A |
| F-15A-02 | No production image storage | Carried forward | — | Deployment | AWS phase |
| F-15A-03 | Internal media endpoint relies on load balancer routing | Carried forward | — | Deployment | AWS phase |
| F-15A-04 | Multi-location transfers: requirements conflict | Carried forward | — | Requirements decision | After decision |
| F-15A-05 | `reserved` always 0 outside tests | Closed (Task 16A) | — | — | — |
| F-15A-06 | Khmer search without word segmentation | Carried forward | — | — | Search improvement |
| F-16A-01 to F-16A-03 | Start defect, pickup snapshot, placement concurrency | Closed (16A, 17A) | Earlier reports | — | — |
| F-16A-04 | No final state on cancellation | Closed (18A) | — | — | — |
| F-16A-05 | Business Owner and Administrator have no order permission | Carried forward; Business Owner now sees order figures through reports, not order screens | Section 14.2 | Owner decision on reference roles | Task 20A |
| F-16A-06 | Guests cannot look up orders or request after-sales | Blocked | — | UBD-25 | After decision |
| F-16A-07 | Customers cannot cancel orders | Closed (18A) | — | — | — |
| F-16A-08 | Offline payment recording missing | Closed (17A, minimal); reported in sales figures | `theSalesReportShowsOperationalFiguresOnly` | Remainder of UBD-19 | Finance task |
| F-NFR | Performance at production volume not measured | Partly addressed: synthetic timing (Section 17.3) | Section 17.3 | Load test environment | Before launch |
| F-18A-01 | Reviews not implemented | Blocked; deferral verified | Section 12.5 | UBD-38, UBD-62 | After decision |
| F-18A-02 | Paid orders cannot be cancelled; no refunds | Blocked | — | UBD-21, UBD-44 | Finance task |
| F-18A-03 | No return period | **Fixed** (setting, blocked until set) | Section 12.1 | UBD-20 value | Owner sets the value |
| F-18A-04 | No after-sales or inquiry messages | **Fixed** (registered customers) | Section 10.1 | Khmer review; guests UBD-25 | — |
| F-18A-05 | Order expiry not implemented | **Closed as not applicable** until online payment | Section 12.4 | UBD-11 | Payment task |
| F-18A-06 | Customer returns recorded as SYSTEM | **Fixed** | Section 12.2 | — | — |
| F-18A-07 | Swagger CSP fix uncommitted | **Closed** (committed in `b0f389a`) | `DocumentationSecurityIT` | — | — |

## 19. New Findings and Engineering Values

| ID | Finding | Severity | Target |
|---|---|---|---|
| F-19A-01 | `NOT_YET_ASSIGNABLE` still lists RETURN_DECIDE (UBD-27) and SALES_HOLD_MANAGE (BA-A05) although both were decided and are on reference roles. Custom roles cannot receive them. Not changed here because custom-role assignability was not part of the decisions | Low | Task 20A |
| F-19A-02 | Seven permissions are on no role (Section 14.2); the refund and finance ones are deferred, TRANSFER_APPROVE and OVERSIGHT_CONFIGURE wait on UBD-61 details and BA-A02 | Info | Task 20A |
| F-19A-03 | The ledger check audits a mismatch once per instance that runs it | Low | AWS phase (single scheduler instance or lock) |
| F-19A-04 | CSV built in memory up to 50,000 rows, not streamed | Low | If export sizes grow |
| F-19A-05 | Category reports use the current classification, not the one at order time | Info | Documented in report notes |
| F-19A-06 | Production email provider undecided; without it messages wait in the outbox | Medium | AWS phase |

Engineering values (not business policy; for owner confirmation with F-15A-01):

- statement timeout 15 s;
- range 366 days;
- page size 100;
- export 50,000 rows;
- 3 delivery attempts with 2, 4 and 8-minute delays;
- 5 manual resends;
- 2-minute lease;
- batch of 20;
- low-stock check every 15 minutes;
- notification log window 366 days.

## 20. Deviations

| Deviation | Reason |
|---|---|
| `aftersales` depends on `configuration` (MODULE_DESIGN.md Section 3) | The return period is a business setting read through the published configuration API |
| `reporting` depends on `audit` | Exports must be audited |
| `OrderQuery.OrderSummary` gained `locale` and `completedAt` | Messages in the order's language; return period from completion |
| CSV not cursor-streamed | Bounded by the row limit; simpler, transactional, and testable |
| Scheduled methods moved to `*Jobs` classes | Recording and no long transactions; behaviour unchanged |

## 21. Frontend Handoff

| Screen | Endpoints | Notes |
|---|---|---|
| Admin dashboard home | EP-RPT-01, EP-RPT-05 | Show only sections present in the response (payments and customers depend on permissions). Alerts link to the matching work queues |
| Reports | EP-RPT-02 (by code), EP-RPT-03, EP-RPT-04 | Render `summary`, `series`, `detail` generically from column types. Show `notes[]`. Show `null` as "—". Show the zone from `period.zone`. Page `detail` with `page` and `size` ≤ 100. Never label sales figures "revenue" |
| Export button | `…/export` | Show only with REPORT_EXPORT (from the session's permissions). Handle 422 `EXPORT_TOO_LARGE` by asking for a shorter period. Download as file |
| Notification log | EP-NOT-01, `…/{id}`, `…/statistics`, EP-NOT-02 | Resend only for FAILED; show the 409 codes as messages. Destinations are already masked |
| Settings | EP-SET `returns.period_days` | Positive whole days; explain that returns stay closed until set |
| Storefront order page | `GET /api/v1/store/orders/{ref}/after-sales` | Use `returnEligibility` (`configured`, `endsAt`, `open`). Map 409 `RETURN_PERIOD_NOT_CONFIGURED` and `RETURN_PERIOD_ENDED` to messages |

Error codes: `INVALID_RANGE`, `RANGE_TOO_LONG`, `UNKNOWN_REPORT`, `INVALID_SORT`, `REPORT_TIMEOUT` (503), `EXPORT_TOO_LARGE`, `NOTIFICATION_NOT_FAILED`, `NOTIFICATION_NOT_RESENDABLE`, `RESEND_LIMIT_REACHED`, `RECIPIENT_UNAVAILABLE`, `RETURN_PERIOD_NOT_CONFIGURED`, `RETURN_PERIOD_ENDED`.

## 22. Task 20A Checklist

1. **Role-permission matrix review** (Section 14.2) with the owner:
   - F-16A-05 (Business Owner and Administrator order access);
   - F-19A-01 (stale non-assignable entries);
   - F-19A-02 (unassigned permissions);
   - whether Order Manager should see sales figures.
2. **Owner values:** UBD-20 (days), engineering values (Section 19, F-15A-01), Khmer review of all message drafts (F-07).
3. **Open decisions confirmed still open:** UBD-25, UBD-29, UBD-38, UBD-62, UBD-59, UBD-21, UBD-44, UBD-11.
4. **Launch configuration:** email provider (F-19A-06), `APP_REPORTING_ZONE`, job intervals, single-instance ledger check (F-19A-03).
5. **Full verification:** clean install, upgrade from 19A, every report against a hand-checked dataset, and a security review of the whole backend.
6. **Load test** in a production-like environment (F-NFR).
7. **Documentation consistency pass:** API catalogue against the controllers, permission catalogue against migrations.

## 23. AWS Considerations (for the manual deployment; nothing provisioned)

- **Database:** RDS PostgreSQL. Reports run on the primary within the statement timeout. A read replica is possible later but would need a separate data source, so it is not configured.
- **Several instances:**
  - Delivery, low-stock, cleanup and purge jobs are safe through their claims, unique indexes and idempotent deletes.
  - The audit chain verification and ledger check are read-only but would audit findings once per instance.
  - Either run one scheduler instance or add a lock (F-19A-03).
- **Email:** an SES (or other) sender bean is required for the email channel. Bounce and complaint handling are not built.
- **Observability:** `scheduled_job_status` and the ERROR logs with categories are ready for CloudWatch log metrics and alarms. There is no metrics export yet.
- **Time:** containers run in UTC. Reporting uses `APP_REPORTING_ZONE`, so no host timezone is needed.
- **Exports:** served synchronously within the request, so a load balancer idle timeout above the statement timeout (15 s) is needed.

## 24. Limitations

- No accounting revenue, refunds or net figures.
- Guests receive no after-sales messages.
- Khmer drafts are not reviewed.
- Exports are not streamed.
- Categories use the current classification.
- No metrics export or external alerting.
- Delivery is at least once.
- Performance was measured on synthetic data on one machine only.
- Remote CI was not run.
- **Not production ready.**

## 25. Files

- **New main code:**
  - `aftersales/AfterSalesEvent.java`, `aftersales/internal/ReturnPeriod.java`;
  - `support/InquiryReceived.java`;
  - `notification/internal/AfterSalesMessages.java`, `NotificationAdminService.java`, `NotificationAdminController.java`;
  - `reporting/internal/*` (10 classes);
  - `shared/jobs/*`;
  - `cart/internal/CartJobs.java`, `catalog/internal/CatalogJobs.java`, `inventory/internal/InventoryJobs.java`, `inventory/internal/LowStockMonitor.java`;
  - 12 migrations.
- **Changed main code:**
  - after-sales and support services (events);
  - `DeliveryWorker`, `MessageTemplates`;
  - `OrderQuery`, `OrderReader`, `OrderLifecycle(Service)`;
  - setting definition and validator;
  - `Permission`, `RoleService`;
  - job hosts (`IdempotencyService`, `IdentityMaintenance`, `AuditChainVerifier`, `CartService`, `MediaService`, `InventoryQueryService`);
  - `application.yml`, `afterMigrate__grants.sql`.
- **Tests:** Section 16.
- **Docs:**
  - updated: API_SPECIFICATION 1.6, DATABASE_DESIGN 1.5, DATA_DICTIONARY 1.6, SECURITY_ARCHITECTURE 1.6, MODULE_DESIGN 1.3, TESTING_STRATEGY 1.6, DEVELOPMENT_PLAN 1.5, PROJECT_STATUS 1.7, README, `.env.example`;
  - new: SCHEDULED_OPERATIONS.md, REPORTING_AND_NOTIFICATIONS.md, this report.

## 26. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-08 | Created for Task 19A. |
