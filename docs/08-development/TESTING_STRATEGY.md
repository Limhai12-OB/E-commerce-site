# Testing Strategy

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | DEV-002 |
| Title | Testing Strategy |
| Version | 1.7 |
| Status | Draft — Pending Technical Design Review |
| Phase | Technical System Design (Task 12) |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e`; AC-001 v1.0 (183 acceptance criteria); NFR-TST-001 to NFR-TST-011; NFR-001 Section 5 workload profiles; TGT-01 to TGT-33 |
| Related documents | [Development Plan](DEVELOPMENT_PLAN.md), [Core Workflows](../06-workflows/CORE_WORKFLOWS.md), [Security Architecture](../04-system-architecture/SECURITY_ARCHITECTURE.md), [Infrastructure](../09-deployment/INFRASTRUCTURE.md) |
| Approval | Not approved. No test has been written or run. Performance targets are proposed engineering targets; workloads are hypothetical (UBD-34). |

## 2. Principles

1. Database-specific behaviour (constraints, locks, conditional updates, migrations) will be tested against **real PostgreSQL 18** in Testcontainers. No in-memory database is used for integrity or concurrency tests (NFR-TST-006).
2. Critical rules are a release gate: a failing test in Section 4 blocks a merge (NFR-TST-002).
3. Every acceptance criterion that can be automated maps to at least one named test; test names carry the AC identifier, so a report can be filtered by criterion.
4. Coverage percentages are reported as information, not as a gate (NFR-TST-010).
5. Tests run without production systems or real providers (NFR-TST-001); simulators exist only in test profiles.

## 3. Test Levels

| Level | Tools | Scope | Runs |
|---|---|---|---|
| Backend unit | JUnit Jupiter, AssertJ | Domain logic: state machines, money, validation, approval rules | Every build |
| Backend integration | Spring Boot test slices and full context, Testcontainers PostgreSQL 18 | Repositories, transactions, locking, migrations, security filter chains | Every build |
| Module boundary | Spring Modulith `ApplicationModules.verify()`, ArchUnit | No cycles, only public APIs used, no entity leaks, `@Transactional` placement, permission annotations present | Every build |
| API | Spring MockMvc or `RestClient` against a running context | Status codes, problem bodies, authorization matrix, idempotency, `If-Match` | Every build |
| Concurrency | JUnit with an executor and a start barrier; real PostgreSQL | Contention on stock, dispatch, collection, approval execution | Every build (short), nightly (long) |
| Migration | Flyway on empty database and from the previous release snapshot | Validate, migrate, schema drift against the dictionary list | Every build; before release |
| Frontend unit and component | Vitest, React Testing Library, axe | Components, forms, problem mapping, formatting in `Asia/Phnom_Penh` | Every build |
| End-to-end | Playwright (Chromium, WebKit, mobile viewports), axe-core | Critical journeys in Khmer and English against the backend and PostgreSQL | Pull requests (smoke), nightly (full) |
| Security | CodeQL, dependency review, gitleaks, OWASP ZAP baseline, authorization suite | Static, dependency, secret, dynamic checks | Pull requests and nightly |
| Performance | k6 (proposed) against the test environment | TGT-01 to TGT-07, TGT-10, TGT-12 with WP-2, WP-C, WP-D | Before release from Milestone 4 |
| Accessibility | axe in component and end-to-end tests; manual assessment | NFR-ACC-001 to NFR-ACC-013 | Every build (automated); before launch (manual) |
| Backup and restoration | Scripted restore into an isolated environment | TGT-22 to TGT-27 | Before launch, then quarterly (TGT-26, proposed) |

## 4. Critical Test Catalogue

| Test | Method | Acceptance criteria |
|---|---|---|
| Overselling prevention: 50 concurrent placements for 10 available units; exactly 10 succeed; no negative availability | Concurrency, PostgreSQL | AC-INV-002, AC-INV-001 |
| Multi-item placement fails entirely when one line is short; no order, reservation, or movement remains | Integration | AC-INV-003, AC-ORD-001 |
| Crash at each step of placement (forced exception after each write) leaves nothing | Integration with fault injection | AC-ORD-001 |
| Same placement submitted three times, including concurrently; one order | Concurrency | AC-ORD-002 |
| Lost response; retry with the same key returns the same order | API | AC-ORD-003 |
| Requester cannot approve; approver cannot execute; executor runs once | Integration, API | AC-SEC-010, AC-AUD-003 |
| Oversight arrangement allows reduced separation only when configured, and reports it | Integration | AC-SEC-013 |
| Requests to administrative endpoints without permission are refused and recorded | API authorization matrix | AC-SEC-008, AC-SEC-011 |
| Customer A cannot read customer B's orders or addresses | API | AC-SEC-009 |
| Guest reference alone, or reference with contact, never grants access; used and expired challenges refused; limits enforced | API, integration | AC-SEC-014, AC-SEC-015, AC-SEC-016 |
| Dispatch consumes reservations and deducts once; concurrent dispatch has one effect | Concurrency | AC-DLV-002, AC-DLV-003 |
| Redelivery after a failed attempt does not deduct again; returned package held for inspection | Integration | AC-DLV-005, AC-DLV-006 |
| Collection with a valid code deducts once; wrong codes refused and flagged after the limit; concurrent collection has one effect | Concurrency, API | AC-PUP-002, AC-PUP-003, AC-PUP-004 |
| Only the owner or verified guest sees the pickup code | API | AC-PUP-008 |
| No automatic pickup cancellation after a long simulated wait | Integration with a controllable clock | AC-PUP-005 |
| Cancellation releases only unconsumed reservations; cancellation racing dispatch has one winner | Concurrency | AC-CAN-001, AC-CAN-004, AC-INV-012 |
| Returned units not sellable before inspection; classification splits units correctly | Integration | AC-RET-002, AC-RET-003 |
| Adjustment that would break reservations is blocked; no reservation released automatically | Integration | AC-INV-008, AC-INV-009 |
| Sales hold stops new reservations during placements in progress (when approved) | Concurrency | AC-INV-010 |
| Ledger agrees with balances after the whole suite | Integration (suite end) | AC-INV-011 |
| Goods receipt confirmed twice or concurrently increases stock once | Concurrency | AC-RCV-002 |
| Undecided policy blocks the dependent operation | API | AC-CFG-002, AC-CHK-006 |
| Notification outage does not affect placement; failures visible | Integration with failing adapter | AC-NOT-002, AC-AVL-002 |
| Restart during in-progress operations leaves consistent state; outbox resumes | Integration | AC-AVL-003 |
| Import with errors applies nothing; re-import has no effect; approval by another person | Integration | AC-MIG-001, AC-MIG-002, AC-MIG-005 |
| Logs and audit records contain no passwords, codes, or tokens | Log capture assertions | AC-SEC-018 |
| Uploads: oversized, mislabelled, and malformed files refused | API | AC-SEC-020 |
| Session idle and absolute expiry; revocation on deactivation | Integration with a controllable clock | AC-SEC-006, AC-SEC-007, AC-SEC-012 |

## 5. Concurrency Test Design

- Each test prepares data, starts N threads that wait on a `CountDownLatch`, releases them together, and asserts final database state and the count of each outcome.
- Connection pool size in tests is at least N so that contention happens in PostgreSQL rather than in the pool.
- Assertions are on the database, not only on responses: `sellable − reserved ≥ 0`, one movement per source event, reservation states, and the ledger check.
- Long variants (thousands of iterations) run nightly to surface rare interleavings.

## 6. Performance Testing

| Item | Design |
|---|---|
| Workloads | WP-1, WP-2, WP-C, WP-D as defined in NFR-001 Section 5; they are hypothetical, not forecasts (TGT-11) |
| Targets | TGT-01 to TGT-07, TGT-10, TGT-12; all "Proposed — not approved" |
| Environment | Test environment sized like the proposed production option; results are valid only for that sizing |
| Tool | k6 scripts in the repository (proposed tool); results stored per run |
| Storefront experience | Lighthouse or WebPageTest on a mid-range phone profile with throttled network for TGT-08 and TGT-09 (proposed) |
| Reporting | Each run reports measured values next to targets; a target is called met only for the measured run |

## 7. Accessibility Testing

Automated checks (axe) run on components and on every page type in both languages. They do not replace the manual assessment with keyboard and screen readers required before launch (AC-LCH-008, NFR-ACC-013). Khmer screen reader support is assessed with the devices the business's customers use (UBD-53 affects the depth).

## 8. Test Data and Environments

| Environment | Data | Providers |
|---|---|---|
| Local | Fictitious seed data from `scripts/`; `example.test` addresses | Development adapters (mail catcher, file storage) |
| CI | Created per test; empty containers | Simulators in the `test` profile |
| Test environment | Fictitious data set sized as WP-D | Simulators; provider sandboxes in Milestone 6 |
| Production | Real data | Real providers only |

Production data is never copied to lower environments without approved reduction (NFR-SEC-030).

## 9. Traceability and Reporting

- Test names include AC identifiers (for example `AC_INV_002_concurrentPlacementsNeverOversell`); a CI step produces a table of AC identifiers with their latest result.
- Acceptance criteria that need business decisions are marked "blocked by" the decision and are not counted as failed or passed.
- Acceptance criteria that are procedural (AC-LCH-001 to AC-LCH-010, parts of AC-REC and AC-DEP) are checked by inspection or demonstration and recorded in the release record.

## 9A. Milestone 1 Test Set-Up (Task 14)

### 9A.1 Full-Stack End-to-End Tests

`scripts/e2e-stack.sh` (also `scripts/dev.sh e2e`, and the `End-to-end` CI workflow) runs the critical Milestone 1 journeys against real services:

| Part | How |
|---|---|
| Database | A fresh `commerce_e2e` database in the local PostgreSQL 18 container for every run; migrations applied by the backend at start. The development database and the Docker volumes are not touched |
| Backend | The packaged jar, profiles `local` and `dev-notifications`, port 18080; second-factor policy `SENSITIVE_PERMISSIONS`; outbox polled every second |
| First accounts | The real bootstrap command creates the Business Owner and the Administrator, with random passwords passed through standard input and the environment only |
| Messages | Mailpit receives recovery messages; tests read them through the Mailpit API |
| Applications | Production builds of both Next.js applications on ports 13000 and 13001 (production Content Security Policy) |
| Second factor | Tests compute RFC 6238 codes from the setup key shown on screen and never reuse a time step, as the server refuses that |
| Isolation | One worker; files run in order and share only the accounts of this run (`test-results/.e2e-state.json`, Git-ignored, excluded from CI artifacts) |

Nothing is skipped when a service is missing: a global setup fails the run when the backend, Mailpit, or the bootstrap credentials are absent (Task 14 finding F-03). The storefront-only smoke tests from Task 13 still run in the same suite, on desktop and mobile Chromium; the full-stack files run on desktop Chromium.

Journeys covered: customer registration, sign-in, profile update, password change, sign-out, recovery through the mail channel, idle expiry; first-owner and administrator second-factor enrolment; staff creation and one-time setup link; role grant through approval with the self-approval, approver-execution, and duplicate-execution refusals; a person holding two roles; second-factor reset through approval; customer and staff session isolation; CSRF and origin refusal; removal of a role taking effect on the next request; browser storage and cookie flags; the production Content Security Policy; axe checks of the storefront account pages and the dashboard pages visited. The second-factor reset through approval is covered by backend integration tests only.

### 9A.2 What Is Not Yet Automated

- WebKit and mobile viewports for the full-stack journeys (only the storefront smoke tests run on mobile Chromium).
- Khmer journeys beyond language selection and rendering: the Khmer text is still a draft awaiting review.
- Load and concurrency at volume: Task 14 measured password hashing time and query plans only (PROJECT_STATUS.md Section 14).
- OWASP ZAP and the manual accessibility assessment.

## 9B. Milestone 2 Backend Tests (Task 15A)

| Test | Level | Covers |
|---|---|---|
| `CatalogRulesTest`, `MoneyTest` | Unit | UBD-06 SKU format and generated codes, UBD-41 publication conditions, slugs, bilingual labels, decimal money parsing |
| `ImageInspectorTest`, `FileSystemMediaStorageTest` | Unit | Content-based type detection, SVG/HTML/polyglot/truncated files refused, dimension limits, path traversal and key validation |
| `RequestSizeLimitFilterTest`, `ProductionSafetyCheckTest` | Unit | Upload-only body limit; production refuses the file system media adapter |
| `CatalogAdminIT` | PostgreSQL | Category tree and cycles, deletion and retirement guards, product lifecycle SM-01, publication conditions, options and variant uniqueness, global SKU uniqueness, code corrections, price history and `PRICE_CHANGE`, permissions, pagination bounds |
| `MediaIT` | PostgreSQL | Upload, server keys, unsafe content refused with nothing stored, oversize, permissions, ordering, internal originals for published products only, orphan clean-up |
| `PublicCatalogIT` | PostgreSQL | Only published data, no staff-only fields, localization and `translationMissing`, search, category subtree, price and attribute filters, read-only |
| `InventoryIT` | PostgreSQL | One location, receipt idempotency and single confirmation, availability without quantities, archived SKUs, transfers, five concurrent transfers (no overselling), adjustments with independent approval, self-approval refused, rejection, `BLOCKED_BY_RESERVATIONS` with the request still approved, archival blocked by reservations, counts, sales holds, append-only ledger, permissions, movement cursor |
| `FlywayMigrationIT`, `DatabaseUpgradeIT` | PostgreSQL | New migrations and tables, append-only grants, upgrade of a Milestone 1 database in place |

Every inventory test ends with the ledger agreeing with the balances where it checks it; `InventoryIT` calls EP-INV-04 after the concurrency and reservation tests. Since Task 16A these tests reserve stock through the real `InventoryReservations` service (Section 9C). Performance with production-like volume is not measured in Task 15A.

## 9C. Cart, Checkout, Order, and Reservation Tests (Task 16A)

| Test | Level | Covers |
|---|---|---|
| `OrderRulesTest` | Unit | SM-02 transitions and final states; reference format and parsing; exact totals without rounding; confirmed total in USD; payment method per fulfillment method; contact name and phone |
| `CartRulesTest` | Unit | Quantity bounds 1 to 999 (0 to remove); cart owners and idempotency scopes |
| `CambodianAddressTest` | Unit | Address cleaning, required fields, length limits, +855 phone |
| `CheckoutIT` (24 tests) | PostgreSQL | Guest cart cookie and availability; validation and other owners' lines; CSRF and origin; forged cookie; merge at sign-in; 30-day purge; options; quote without writes; atomic delivery and pickup placement; input validation; price change and lowered totals; idempotent replay and key reuse; **six concurrent duplicate submissions → one order**; all-or-nothing reservation; **eight buyers for the last unit → one order**; **crossing two-SKU orders → no deadlock, no oversell**; placement rate limit; own orders only (IDOR); saved addresses; staff search, `If-Match`, confirmation, repeated confirmation refused; permissions; reservation consume and release once; append-only snapshots and amount checks |
| `FulfillmentSettingsIT` | PostgreSQL | Area matching by province and district; deactivation; versions; validation; unknown fields; one active pickup location; `SETTINGS_MANAGE` |
| `CustomerAddressIT` | PostgreSQL | Create, default, update with versions, delete; validation; other customers' addresses are invisible |
| `OrderMessagesIT` | PostgreSQL and Mailpit | Placement and confirmation emails for a registered customer; no contact data in the payload |
| `FlywayMigrationIT`, `DatabaseUpgradeIT` | PostgreSQL | 20 migrations; new tables; append-only order grants; upgrade from Task 15A |

The concurrency tests use real threads against the shared PostgreSQL container and end with EP-INV-04, which also compares `reserved` with the active reservations. Performance at production volume (NFR-PERF) is not measured in Task 16A.

## 9D. Fulfillment, Delivery, and Pickup Tests (Task 17A)

| Suite | Kind | Covers |
|---|---|---|
| `FulfillmentIT` (16) | PostgreSQL integration | Delivery and pickup workflows end to end; failure and reschedule; concurrent dispatch, concurrent collection, concurrent wrong codes; release against dispatch; rollback after partial consumption; code limits, flag clearance, token binding and expiry; uncollected orders without deadline (clock +365 days); permissions, CSRF and origin; exceptions; delivery parties; runtime grants and database checks |
| `FulfillmentRulesTest` (5) | Unit | SM-05 and SM-06 transitions, full preparation, allowed actions, code format |
| `CatalogCheckoutConcurrencyIT` (5) | PostgreSQL integration | Placement against an uncommitted price change, SKU deactivation, withdrawal and balance lock (each proves placement waits on a lock); committed orders unchanged by later price changes |
| `FulfillmentMessagesIT` (2) | PostgreSQL and Mailpit | Ready, reminder, payment, dispatch per attempt, delivered; never the code; no failure message |
| `DatabaseUpgradeIT.aTask16ADatabaseUpgradesInPlace` | Migration | Upgrade from the Task 16A baseline with backfill and no invented snapshot |

**Ledger checks:** every fulfillment test that deducts stock ends with EP-INV-04.

**Password-only staff:** tests of password-only staff use `TestAccounts.staffWithoutSensitivePermissions()`, because Order Manager now needs the second factor.

**Runtime smoke test:** an HTTP smoke test against a disposable local database is described in the report, Section 16.3.

**Not measured:** performance at production volume.

## 9E. Cancellation, Returns, and Support Tests (Task 18A)

| Suite | Kind | Covers |
|---|---|---|
| `AftersalesIT` (17) | PostgreSQL integration | Customer request changes nothing; approval releases once, cancels fulfillment and order, payment NOT_REQUIRED, history and audit; rejection; refusal after dispatch with return route; pickup code invalidation; staff sources and mismatch; uncollected pickup; paid order refused; failed delivery recovery in parts, over-receipt, inspection once; return lifecycle with limits, permissions and replay; ownership; concurrent approval vs dispatch, double approval, double inspection, competing return requests; permissions without Administrator; database immutability and checks; no customer reason in audit |
| `SupportIT` (4) | PostgreSQL integration | Contact form validation, idempotency and contact normalisation; notes, assignment, linking, closing with outcome; closed is read-only; throttle per address; permissions; no message or contact in audit; immutable notes; note cascade on purge |
| `FulfillmentMessagesIT.aCustomerIsToldOnce…` | PostgreSQL and Mailpit | Nothing on request; one ORDER_CANCELLED with the reason; no contact details in the payload |
| `AftersalesRulesTest` (4), `InquiryRulesTest` (3), `CancellationTemplateTest` (1) | Unit | Return line rules, decisions, text limits, contact normalisation, template |
| `DatabaseUpgradeIT.aTask17ADatabaseUpgradesInPlace` | Migration | Upgrade from the Task 17A baseline |

**Ledger checks:** every after-sales test that moves stock ends with EP-INV-04.

**Runtime smoke test:** described in the report, Section 16.3 (39 checks).

**Not measured:** performance at production volume.

## 9F. Reporting, Notification, and Scheduled Operation Tests (Task 19A)

| Suite | Kind | Covers |
|---|---|---|
| `ReportingIT` (7) | PostgreSQL integration | Deterministic fixture week checking several things. **Accuracy:** counts by placement in the reporting zone, the zone boundary (23:30 and 00:30 local), the half-open end, day, week and single-day periods, sales figures with exact amounts and series, performance against the previous period (300 %). **Permissions:** Inventory Manager, Accountant, Business Owner, Customer Support; product values only with REPORT_SALES; alerts filtered by permission. **Input:** allowlist validation (code, grouping, range, sort, dates). **Export:** CSV content, file name, byte-order mark and audit. **Read-only:** refusal to write and the statement timeout |
| `NotificationAdminIT` (6) | PostgreSQL and Mailpit | Attempt history and three bounded attempts; a stale claim cannot record an outcome; an interrupted final attempt fails; masked log without payload or address; resend once with audit and a new attempt number; no resend of erased-secret or staff messages; concurrent resends (200 and 409) |
| `AfterSalesMessagesIT` (3) | PostgreSQL and Mailpit | One message per event in the order's language, holding only the reference, delivered to Mailpit with a SENT attempt; guests not messaged; signed-in inquiry acknowledged and guest inquiry not |
| `AftersalesIT` (+4) | PostgreSQL integration | Return refused while the period is unset (customer and staff) and after it ends; eligibility in the customer view; the customer named in the return history; after-sales events published |
| `LowStockMonitorIT` (1) | PostgreSQL integration | One signal per fall, none without a level, closing on recovery and level removal, a new signal on a new fall |
| `ScheduledJobsIT` (1) | PostgreSQL integration | Recorded runs, failure categories, consecutive failures, unknown job refused |
| `DatabaseUpgradeIT.aTask18ADatabaseUpgradesInPlace` | Migration | Upgrade from the Task 18A baseline with a failed message; views readable and not writable; empty return period; report grants |
| `CsvTest` (3), `ReportPeriodTest` (4), `ReturnPeriodTest` (2), `AfterSalesTemplatesTest` (3) | Unit | CSV quoting, Khmer, formula injection; zone periods, weeks, months, limits; period boundary; templates in both languages and masking |

**Fixture isolation:** reporting fixtures sit in a historical week that no other test uses. Stock fixtures write ledger movements, so the shared ledger check stays consistent.

**Performance:** measured once on synthetic data in a disposable database (report Section 17); not a production benchmark.

## 9G. Backend Acceptance Evidence (Task 20A)

All results below were obtained on 2026-12-08 on the developer laptop, from commit `1650636` plus the uncommitted Task 20A changes. Disposable databases only; the owner's development database `commerce` was never changed destructively.

### 9G.1 Regression

| Run | Command | Result |
|---|---|---|
| Baseline (`1650636`, before any change) | `cd backend && ./mvnw -B -ntp verify` | Exit 0, 49 s, 389 tests (115 unit, 274 integration), 0 failures, 0 skipped |
| Final (after all Task 20A fixes) | same | Exit 0, 55 s, **397 tests (117 unit, 280 integration)**, 0 failures, 0 errors, 0 skipped. BUILD SUCCESS |

### 9G.2 Tests Added in Task 20A

| Test | Kind | Covers |
|---|---|---|
| `ApprovalIT.sensitiveAccountTakeoverPathsNeedIndependentApproval` | PostgreSQL integration | SR-01: setup link, email change and reactivation of a sensitive account are approval requests (202); approval by `ACCESS_APPROVE`, execution by `STAFF_MANAGE`; stale proposal 409; no self-approval; `setupToken` once, redacted in audit; `no-store`; direct path kept for non-sensitive accounts. While written, it found two defects that were fixed (email written directly on the approval path; proposal version bound before a same-request name change) |
| `ApprovalIT.nobodyApprovesTheWideningOfARoleTheyHold` | PostgreSQL integration | SR-02: 403 for an approver holding the role; 409 at execution if the approver gained it afterwards |
| `CustomerIdentityIT.concurrentWrongPasswordsCannotExceedTheAccountLimit` | PostgreSQL integration | SR-03: 12 concurrent wrong passwords; no more than 5 are verified. Fails on the old code, passes with the fix |
| `PasswordHashingTest.concurrentHashingIsBoundedAndAnsweredWithTryAgainWhenFull` | Unit | SR-04: bounded concurrent hashing; 503 `TRY_AGAIN` when no slot frees in time |
| `AuditIT.refusedRequestsAreAuditedWithinABoundPerPrincipal` | PostgreSQL integration | SR-05: at most 10 `ACCESS_DENIED` records per principal per 10 minutes; every request still refused |
| `ScheduledJobsIT.aSingleInstanceJobRunsOncePerTickAcrossInstances` | PostgreSQL integration | F-19A-03: one run per tick across instances (claim on `scheduled_job_status`) |
| `ProductionSafetyCheckTest.refusesUnknownStorageSharedKeysAndTheMigrationRoleAtRuntime` | Unit | G-02, G-06, G-09: unknown storage value, equal data and lookup keys, migration user at runtime (`spring.flyway.user` or `APP_DB_MIGRATION_USER`) |
| `NotificationOutboxIT.aPermanentFailureIsNotRetried` | PostgreSQL and Mailpit | A permanent transport failure ends FAILED after one attempt, secret erased, no retry |

Changed: `StaffAdministrationIT.permissionsAwaitingABusinessDecisionAreShownAsNotAssignable` now expects `RETURN_DECIDE`, `SALES_HOLD_MANAGE` and `PAYMENT_RECORD` to be assignable (owner decision 2026-12-08). SR-08 (current-password check counted against the sign-in limit) has no dedicated test; the identity integration tests cover it. SR-09 is covered by `SupportIT` as a regression.

### 9G.3 HTTP Acceptance

Real HTTP against the packaged jar on port 8091, a fresh `commerce_smoke` database, profiles `local,dev-notifications`, and Mailpit. **124 of 124 checks passed**, re-run after all fixes. The script is not in the repository.

| Area | Checks |
|---|---|
| Workflows | A registered delivery (step 2, contact verification, blocked by UBD-25: accounts are ACTIVE at once); B pickup; C cancellation (paid cancellation refused, Task 18A); D failed delivery recovery; E return; F support contact form; G reporting accuracy (figures cross-checked against the database) |
| Staff operations | Inventory approval (STOCK_ADJUSTMENT); role management |
| Security | BOLA (other customers' orders, addresses and returns answer 404); CSRF; Origin check; logout; limits of a session before the second factor; mass assignment; page bounds; sort allowlists; path traversal; malformed JSON; 413 body limit; enumeration resistance; CSV formula guard; throttling |
| End state | Ledger consistent; no invariant violation; no ERROR and no personal data in the log; 29 messages SENT through Mailpit (21 English, 8 Khmer) |

**Localization observed:** Khmer by default; English with `Accept-Language: en`; `fr` in the `Accept-Language` header falls back to Khmer; the `translationMissing` flag is present; messages are sent in the order's language. Khmer texts are drafts awaiting native review (F-07).

**Minor inconsistency observed:** a replayed inquiry receipt has no `Idempotent-Replayed` header.

### 9G.4 Load Test

**Caveat: local laptop, not production capacity.** The backend jar (profile `local`), PostgreSQL in Docker and the load generator ran on one machine. Closed-loop virtual users; `commerce_smoke` with 25 published products. The generator script is not in the repository.

| Scenario | Users | Seconds | Requests | Req/s | p50 ms | p95 ms | p99 ms | Max ms | 5xx | Statuses | Peak CPU % | Peak RSS MiB | Peak DB connections |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Anonymous browsing (list, categories, settings, detail) | 50 | 45 | 144,912 | 3,219.3 | 15 | 27 | 37 | 125 | 0 | 200: 144,912 | 301 | 409 | 11 |
| Signed-in customers (cart, account, orders, product list) | 20 | 30 | 48,733 | 1,623.9 | 12 | 18 | 23 | 48 | 0 | 200: 48,733 | 147 | 373 | 11 |
| Staff dashboards (overview, alerts, order list) | 8 | 30 | 23,915 | 797.0 | 9 | 19 | 25 | 99 | 0 | 200: 15,945; 403: 7,970 (the Business Owner has no `ORDER_VIEW`, by design) | 120 | 416 | 11 |
| Customer sign-in burst (Argon2id per request) | 16 | 20 | 2,949 | 147.0 | 104 | 157 | 188 | 321 | 0 | 204: 2,907; 429: 42 | 696 | 1,672 | 11 |

Notes:

- CPU % is per core (696 % is about 7 cores).
- The JVM ran without `-Xmx` on the laptop, so resident memory grows with heap sizing; the container uses `MaxRAMPercentage=75`.
- The 42 responses of 429 in the sign-in burst come from one source address: attempts in flight count toward the source window (SR-03 trade-off).
- Order placement was not load-tested over HTTP, because `ORDER_PLACEMENT_SOURCE` allows 20 per 10 minutes per address. Order concurrency and oversell protection are covered by the integration tests (Section 9C).
- At most 11 database connections were observed (Hikari default pool of 10 plus monitoring).
- CSV export builds up to 50,000 rows (configurable) in memory; not re-measured, because report code did not change after Task 19A. The Task 19A timings stand.

### 9G.5 Backup and Restore Rehearsal

Disposable databases only:

1. Online `pg_dump` of `commerce_smoke` (342 KB, 68 table-data entries), restored into `commerce_restore`.
2. Per-table row count and md5 fingerprint: identical for all 68 tables except `scheduled_job_status`, which was updated live after the dump.
3. Restored database: 40 Flyway history rows, 0 failed; ledger mismatches 0; grants preserved (the runtime role cannot update `audit_record` and cannot write report views).
4. The application started on the restored database, validated the schema, ran the audit-chain and ledger jobs (SUCCEEDED), and served products.
5. The restored database and the dump were removed.

This is not a production backup procedure (NFR-REC-001 to NFR-REC-009 remain deployment work).

### 9G.6 Container Verification

- Image build 19 s, 440 MB; runs as non-root uid 10001; `HEALTHCHECK` on liveness.
- A production start without settings fails and lists every missing setting.
- The migration task (profiles `production,migrate`) applied 39 versioned migrations (40 Flyway rows, including the `afterMigrate` grants) to a disposable database.
- The production application was healthy in 6 s; health and readiness 200; `info`, `env`, `metrics`, `prometheus`, API docs and Swagger answer 401.
- Security headers: `nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy: no-referrer`, CSP `default-src 'none'`. The XSRF cookie is `Secure` and `SameSite=Lax`.
- Memory 284 MiB of a 1 GiB limit; graceful shutdown (exit 143).

### 9G.7 Scans

| Scan | Result (2026-12-08) |
|---|---|
| OSV, Maven dependencies | 188 packages, 0 known advisories |
| OSV, runtime image (Alpine) | 18 advisories in `eclipse-temurin:21.0.13_9-jre-alpine-3.24` (OpenSSL, GnuTLS, zlib, BusyBox, libfontenc); 0 after adding `apk upgrade --no-cache` to the runtime stage |
| Git history | No committed secrets; `.env` and `var/` are ignored |

Still missing before launch: dynamic application scan, manual ASVS review, penetration test, accessibility assessment, remote CI (deferred by the owner), and a load test in a production-like environment.

## 10. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-06 | Initial testing strategy for Task 12. Not approved. |
| 1.1 | 2026-12-07 | Task 14: Section 9A, full-stack end-to-end set-up and current gaps. Not approved. |
| 1.2 | 2026-12-08 | Task 15A: Section 9B, Milestone 2 backend tests. Not approved. |
| 1.3 | 2026-12-08 | Task 16A: Section 9C, cart, checkout, order, and reservation tests. Not approved. |
| 1.4 | 2026-12-08 | Task 17A: Section 9D, fulfillment, delivery, pickup, catalog race, and message tests. Not approved. |
| 1.5 | 2026-12-08 | Task 18A: Section 9E, cancellation, returns, returned goods, support, and message tests. Not approved. |
| 1.6 | 2026-12-08 | Task 19A: Section 9F, reporting, notification administration, after-sales message, low-stock, scheduled job, and upgrade tests. Not approved. |
| 1.7 | 2026-12-08 | Task 20A: Section 9G, backend acceptance evidence (final regression 397 tests, tests added for SR-01 to SR-05, F-19A-03, G-02/G-06/G-09 and permanent notification failure, HTTP acceptance 124/124, laptop load test with its caveat, backup and restore rehearsal, container verification, scans). Document Control version corrected (it read 1.4 after v1.6). Not approved. |
