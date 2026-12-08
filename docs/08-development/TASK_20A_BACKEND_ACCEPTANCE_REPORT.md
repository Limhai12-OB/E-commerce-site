# Task 20A — Backend Integration, Security Verification, and Acceptance Report

## Document Control

| Field | Value |
|---|---|
| Document ID | DEV-20A |
| Version | 1.1 |
| Status | Draft — Pending Project Owner Review |
| Date | 2026-12-08 |
| Baseline | Commit `1650636` on `main` (Task 19A), equal to `origin/main` |
| Scope | Backend only. No frontend, payment, CI/CD, or AWS provisioning work |
| Related | [Requirements traceability](BACKEND_REQUIREMENTS_TRACEABILITY_MATRIX.md), [Findings closure](BACKEND_FINDINGS_CLOSURE_MATRIX.md), [API inventory](BACKEND_API_INVENTORY.md), [Role-permission matrix](BACKEND_ROLE_PERMISSION_MATRIX.md), [Business policy reconciliation](BACKEND_BUSINESS_POLICY_RECONCILIATION.md), [Configuration inventory](BACKEND_CONFIGURATION_INVENTORY.md), [Deployment readiness checklist](BACKEND_DEPLOYMENT_READINESS_CHECKLIST.md), [Frontend integration handoff](BACKEND_FRONTEND_INTEGRATION_HANDOFF.md), [AWS deployment handoff](../09-deployment/AWS_DEPLOYMENT_HANDOFF.md), [Project status](../PROJECT_STATUS.md) Section 21 |

All results below were obtained on the developer laptop between the baseline and this report. Performance figures come from one machine and are not production capacity. A decision is called an owner decision only where the project owner made it, and the date is given.

## 1. Executive Summary

The backend at `1650636` was verified end to end. Task 20A covered requirements traceability, a review of the roles and permissions, security reviews, the API contract, database installation and upgrade, a backup and restore rehearsal, workflows A to G over real HTTP, concurrency, reporting accuracy, notification reliability, scheduled jobs, dependency and container scans, a local load test, production configuration, and the container.

The review found one high-severity security defect: an administrator could take over a staff account. It also found four medium ones. All five are fixed and have tests. So are two low or informational findings, duplicate integrity-check runs across instances, three gaps in production configuration checks, and 18 advisories in the container base image.

The project owner made four decisions on 2026-12-08:
- approval for sensitive staff-account changes;
- unlocking permissions whose decisions had already been made;
- the S3 media adapter as a deployment dependency;
- deferral of three omitted requirements.

**Verification results**
- **Automated tests:** the full regression passes. Results are in Section 19.
- **HTTP acceptance:** 124 of 124 checks pass, re-run after every fix.
- **Gates (Section 22):** gates B to I pass. Gate A does not, because data migration (FR-MIG), configurable sensitive operations (FR-STA-005) and part of FR-INV-011 are neither built nor deferred by the owner.

**Readiness (Section 26)**

| Area | Status |
|---|---|
| Local integration and frontend integration | Ready |
| Backend completion and learning/staging deployment | Conditionally ready |
| Production | Not ready |

## 2. Baseline Verification

| Check | Result |
|---|---|
| Branch state | `HEAD` = `origin/main` = `1650636`. The only untracked files are `frontend/apps/{admin,storefront}/AGENTS.md` (local tool files, excluded) |
| `git diff b0f389a..1650636` | Matches the Task 19A report: reporting, notification, scheduled-job and return-period changes and migrations `V202612081400` to `V202612081500` |
| Patch export inconsistency | Investigated. `git format-patch` exports of `1650636`, `b0f389a`, `2be56bf`, `9c36b4e` and `14b57d0` re-applied to their parents give identical trees. All 667 text files use LF endings. No inconsistency exists in the repository; the earlier report came from the export method, not the commits |
| Baseline regression | `./mvnw -B -ntp verify`: exit 0 in 49 s; 389 tests (115 unit, 274 integration); 0 failures, 0 errors, 0 skipped |

## 3. Backend Module Inventory

Spring Modulith modular monolith. `ModularityTest` verifies the module boundaries.

| Module | Java files | Endpoints | Responsibility |
|---|---|---|---|
| `access` | 20 | 15 | Staff administration, roles, permissions, second factor |
| `aftersales` | 10 | 19 | Cancellation requests, staff cancellation, failed-delivery recovery, returns, inspection |
| `approval` | 11 | 6 | Approval requests, decisions, execution, policies |
| `audit` | 13 | 2 | Hash-chained audit log, chain verification, access-denied recording |
| `cart` | 7 | 5 | Guest and customer carts, merge, purge |
| `catalog` | 29 | 27 | Categories, products, SKUs, prices, media, publication |
| `configuration` | 9 | 11 | Business settings, service areas, pickup location, storefront settings |
| `fulfillment` | 14 | 23 | Preparation, delivery, pickup codes, payment record, completion, exceptions |
| `identity` | 21 | 23 | Customer accounts, staff and customer authentication, throttling, sessions |
| `inventory` | 19 | 25 | Receiving, balances, ledger, transfers, adjustments, counts, holds, low stock |
| `notification` | 12 | 4 | Outbox, delivery worker, attempt history, administration |
| `ordering` | 19 | 14 | Checkout, placement, reservations, order views, confirmation |
| `payment` | 1 | 0 | Placeholder (online payment deferred) |
| `reporting` | 11 | 8 | Overview, reports, performance, sales figures, alerts, export |
| `setup` | 1 | 0 | Placeholder. Data migration (FR-MIG) is not built |
| `shared` | 55 | 0 | Security, problems, idempotency, versions, crypto, scheduled-job recording |
| `support` | 4 | 5 | Contact form, inquiries |
| **Total** | **256** | **187** | |

The database has 39 versioned Flyway migrations plus `afterMigrate__grants.sql`. Task 20A added no migration.

## 4. Requirements Traceability Summary

[BACKEND_REQUIREMENTS_TRACEABILITY_MATRIX.md](BACKEND_REQUIREMENTS_TRACEABILITY_MATRIX.md) lists all 220 functional requirements and the 158 backend-applicable non-functional requirements, with an explicit status each. The other non-functional requirements are listed as not applicable. Counts by status are in its summary table.

The review found three requirements that earlier task reports had left out without a decision. The owner deferred them on 2026-12-08:
- FR-ACC-013, account closure;
- FR-ADM-004, staff customer administration;
- FR-NOT-007, in-app notifications.

The following remain without an implementation and without an owner deferral:
- FR-MIG-001 to 008: data migration; the `setup` module is empty.
- FR-STA-005: changing which operations are sensitive (EP-ROL-06).
- Part of FR-INV-011: an adjustment that is blocked by reservations is refused, but the affected orders are not raised as exceptions.
- AC-ORD-001: the planned crash-point test.

The matrix also corrects statements in earlier task reports that overstated completion.

## 5. Implemented Functionality

The functionality of Tasks 14 to 19A is unchanged. Their implementation reports describe it:
- platform security, sessions and approvals;
- catalog and inventory;
- cart, checkout and orders;
- fulfillment, delivery and pickup;
- cancellation, returns and support;
- reporting, notifications and scheduled jobs.

Task 20A changed behaviour only to fix findings (Section 8) and to apply the owner decisions (Section 7).

## 6. Deferred Functionality

| Item | Deferral |
|---|---|
| Online payment, refunds, accounting revenue, reconciliation | Owner (payment and CI/CD deferred) |
| Product reviews | Owner, Task 18A |
| Account closure (FR-ACC-013), staff customer administration (FR-ADM-004), in-app notifications (FR-NOT-007) | Owner, Task 20A (2026-12-08) |
| S3 object-storage adapter | Owner, Task 20A: part of the deployment task |
| Guest pickup, guest order tracking, guest messages | Waiting for UBD-25 and UBD-16 (guest pickup is off by owner decision, Task 17A) |
| Automatic expiry of cash orders | Not approved; not built |

Each deferral was checked: the API answers in the documented way, either 404 for an absent endpoint or 503 CHANNEL_NOT_CONFIGURED or STORAGE_NOT_CONFIGURED for a missing channel. No partly built path is exposed.

## 7. Unresolved Business Decisions

The policy reconciliation ([BACKEND_BUSINESS_POLICY_RECONCILIATION.md](BACKEND_BUSINESS_POLICY_RECONCILIATION.md)) covers every UBD and BA-A item. It separates owner decisions (with date and task) from design defaults. It corrected documents that had presented defaults as approved: DEVELOPMENT_PLAN on UBD-27, and SECURITY_ARCHITECTURE on report permissions.

**Owner decisions of 2026-12-08 in this task**

| Decision | Outcome |
|---|---|
| SR-01 | For staff holding sensitive permissions, setup links, sign-in email changes and reactivation need independent ACCESS_APPROVE approval |
| Permission locks | RETURN_DECIDE, SALES_HOLD_MANAGE and PAYMENT_RECORD become assignable through the approved role workflow; TRANSFER_APPROVE stays reserved because UBD-61 needs no transfer approval |
| Media storage | The S3 adapter is a deployment dependency |
| Omitted requirements | FR-ACC-013, FR-ADM-004 and FR-NOT-007 deferred |

**Still open**

| Decision | Release impact |
|---|---|
| UBD-25: production email provider, guest messages, contact verification | Customer password recovery answers 503 in production; registration does not verify contact details (workflow A step 2); no customer email is sent in deployed environments |
| UBD-16: guest order tracking | Guests cannot follow their orders |
| UBD-45: adjustment approver | The Business Owner approves (a design default that was never confirmed) |
| Order access for Business Owner and Administrator (F-16A-05) | Neither role holds ORDER_VIEW; the dashboard order list answers 403 for them. This is a proposal, not applied |
| FR-MIG, FR-STA-005, FR-INV-011 part | Build them or defer them (owner choice) |
| Launch and configuration values | UBD-03, 12, 13, 15, 19 (remainder), 20 (the period value), 21, 27, 28, 29, 31 to 37, 43, 44, 46 to 48, 50, 52 to 54, 57, 59, 63, and BA-A01 to A04, A06 and A07 (PROJECT_STATUS Section 8) |

## 8. Findings Closure Matrix

[BACKEND_FINDINGS_CLOSURE_MATRIX.md](BACKEND_FINDINGS_CLOSURE_MATRIX.md) holds every finding from earlier tasks and this one, with its status and evidence.

**Fixed in Task 20A**

| ID | Severity | Fix | Test |
|---|---|---|---|
| SR-01 | High | A STAFF_MANAGE holder could change a staff email, issue a setup link (returned in the response) and take over any account without a second factor; reactivation restored roles without approval. Now, for accounts with sensitive permissions, these become ACCESS_GRANT approval requests (202). The Business Owner approves; an administrator executes. The request is bound to the account version. Nobody approves a change to their own account. The link is shown once, at execution; it is redacted in the audit log and the response is marked `no-store` | `ApprovalIT.sensitiveAccountTakeoverPathsNeedIndependentApproval` |
| SR-02 | Medium | An approver who held a role could approve widening it. Now refused at decision (403), and at execution if the approver gained the role meanwhile (409). New `ApprovedOperationExecutor.checkApprover` hook | `ApprovalIT.nobodyApprovesTheWideningOfARoleTheyHold` |
| SR-03 | Medium | Throttle race: concurrent guesses all passed the check before any failure was counted. Attempts are now reserved atomically before verification (`Throttle.begin`) and given back on success. This applies to sign-in, second-factor verification, enrollment, recovery-code regeneration, recovery completion and credential setup. The new test fails on the old code and passes with the fix | `CustomerIdentityIT.concurrentWrongPasswordsCannotExceedTheAccountLimit` |
| SR-04 | Medium | Unbounded concurrent Argon2id hashing, 19 MiB each. Now at most max(2, CPUs) at once; a request waits up to 10 s, then gets 503 TRY_AGAIN | `PasswordHashingTest.concurrentHashingIsBoundedAndAnsweredWithTryAgainWhenFull` |
| SR-05 | Medium | Any signed-in account could flood the hash-chained audit log with ACCESS_DENIED records. Now at most 10 records per principal per 10 minutes on each instance; every request is still refused | `AuditIT.refusedRequestsAreAuditedWithinABoundPerPrincipal` |
| SR-08 | Low | The current-password check on password change was not throttled. It now counts against the sign-in account limit | Identity integration tests |
| SR-09 | Info | Guest inquiry idempotency stored the raw client address. It now stores a keyed hash | `SupportIT` |
| F-19A-03 | Medium | The daily integrity checks ran, and recorded audits and findings, once per instance. They now run once per tick across instances (`ScheduledJobs.runOnce`) | `ScheduledJobsIT.aSingleInstanceJobRunsOncePerTickAcrossInstances` |
| G-02, G-06, G-09 | Medium/Low | Production start now refuses an unknown media storage value, a data key equal to the lookup key, and a runtime database user equal to the migration user (`spring.flyway.user` or `APP_DB_MIGRATION_USER`) | `ProductionSafetyCheckTest.refusesUnknownStorageSharedKeysAndTheMigrationRoleAtRuntime` |
| Container | High (supply chain) | The base image carried 18 Alpine advisories (OpenSSL, GnuTLS, zlib, BusyBox, libfontenc). `apk upgrade` in the runtime stage removes all of them | Image re-scan |
| Permission locks | — | Permissions the owner had already assigned were still locked. Owner decision applied | `StaffAdministrationIT.permissionsAwaitingABusinessDecisionAreShownAsNotAssignable` |

While writing the SR-01 tests, two defects in the new code were found and fixed before completion:
- the email was still written directly;
- the request was bound to the account version before a name change in the same request.

**Open**

| ID | Severity | Finding | Mitigation |
|---|---|---|---|
| SR-06 | Low | The internal media endpoint is reachable if the application port is exposed. It serves published images only; EXIF metadata is kept | The proxy must not route `/api/v1/internal/**`; the application port stays private |
| SR-07 | Low | Targeted lockout: anyone who knows an address can keep its sign-in delayed | Inherent in per-account throttling; accepted for now |
| SR-10 | Info | The CSRF cookies lack the `__Host-` prefix | — |
| API F-01 | Low | The cacheable storefront-settings response also sets a CSRF cookie | — |
| API (minor) | — | No `Content-Language` header. `Idempotent-Replayed` is sent by 7 of the 15 keyed endpoints only (the inquiry form among those without it). `Accept-Language: en-US` falls back to Khmer (only an exact `km` or `en` first tag is used). A 412 carries `currentVersion` in the body, not an ETag header. Details: frontend handoff Section 18 | — |

## 9. Role-Permission Review

The full matrix, for 6 roles plus customer and guest, is in [BACKEND_ROLE_PERMISSION_MATRIX.md](BACKEND_ROLE_PERMISSION_MATRIX.md). Seeded holdings were read from the database. Task 20A gave no role any new permission.

**Not assignable**
- TRANSFER_APPROVE (reserved).
- OVERSIGHT_CONFIGURE (BA-A02).
- PAYMENT_VIEW.
- REFUND_REQUEST, REFUND_APPROVE and REFUND_EXECUTE (UBD-44).
- FINANCE_RECONCILE (UBD-46).

These seven are held by no role.

**Held but used by no endpoint**
- CUSTOMER_VIEW and CUSTOMER_EDIT: FR-ADM-004 is deferred.
- MIGRATION_IMPORT and MIGRATION_APPROVE: FR-MIG is not built.

**Separation of duties**
- The requester is never the approver.
- Nobody changes their own access or approves a change to their own account.
- The last holder of essential access is protected.
- Staff holding sensitive permissions must use a second factor.

**Proposals for owner decision (not applied)**
- Order access for the Business Owner and Administrator.
- Confirmation of UBD-45.

## 10. Security Assessment

| Area | Result |
|---|---|
| Authentication | Argon2id; throttling per account and per source, now race-free (SR-03), including refusal of the right password while throttled; a session before the second factor cannot use sensitive permissions; a signed-out session cookie no longer authenticates; registration and recovery answer alike for known and unknown addresses; no password hash or TOTP secret in responses |
| Authorization | Every staff endpoint checks a permission (API inventory). BOLA tested over HTTP: another customer's order, history, after-sales, pickup code, return and cancellation requests and addresses answer 404, and order lists show only own orders. A customer session cannot reach the staff API; unauthenticated staff calls answer 401; unknown fields are refused (MALFORMED_REQUEST, integration tests) |
| Approval and audit | SR-01 and SR-02 fixed. The audit log is append-only for the runtime role (checked after restore). The hash chain is verified daily, once per tick. ACCESS_DENIED records are bounded (SR-05) |
| OWASP API Top 10 | Checked: BOLA, broken authentication, property-level authorization, resource consumption (body limit 413, page bounds, hashing bound, rate limits), function-level authorization, sensitive flows (approvals), SSRF (no outbound URL fetch), security misconfiguration (production fail-safe, headers, actuator), inventory (Section 13), unsafe API consumption (none) |
| Input handling | Sort allowlists, path traversal, malformed JSON, oversize bodies and the CSV formula guard were tested over HTTP |
| Secrets | No committed secrets in the git history; `.env` and `var/` ignored; secrets in notifications are encrypted at rest and erased after sending |
| Unresolved critical or high defects | None |

All security testing ran against local environments only.

## 11. Database Verification

| Check | Result |
|---|---|
| Clean install | `FlywayMigrationIT`: all 39 migrations on an empty database; the expected tables, constraints and grants exist |
| Upgrades | `DatabaseUpgradeIT`: upgrades from earlier task baselines keep data and add the owner-approved grants |
| Production migration task | Profile `production,migrate` applied all migrations to a disposable database from the production image |
| Runtime role | `commerce_app` has no DDL, cannot update or delete audit records, and cannot write report views |
| Inventory invariants | Ledger and balance consistent after acceptance and after restore; no completed order without a PAID record; scheduled ledger check succeeded |
| Constraints | Database constraints refuse a sent notification still carrying a secret, duplicate idempotency keys, invalid states and negative balances (integration tests) |

## 12. Backup and Recovery Results

The rehearsal used disposable databases only; the development database was not touched.
1. An online `pg_dump` of the smoke database (342 KB, 68 tables with data) was restored into a new database.
2. The per-table row count and md5 fingerprint were identical for all 68 tables, except `scheduled_job_status`, which was written by the running application after the dump.
3. On the restored database:
   - 40 Flyway history rows, no failed migration;
   - ledger mismatches 0;
   - grants preserved.
4. The application started on the restored database:
   - schema validated;
   - audit-chain and ledger jobs succeeded;
   - the API served the catalog.
5. The restore database and the dump were removed afterwards.

Production backups are a deployment item: RDS automated backups with point-in-time recovery, plus a periodic restore test (AWS handoff).

## 13. API Inventory

[BACKEND_API_INVENTORY.md](BACKEND_API_INVENTORY.md) lists 187 endpoints and matches the API specification one for one:

| Kind | Endpoints |
|---|---|
| Public | 5 |
| Internal | 1 |
| Customer | 29 |
| Staff | 152 |

It found no critical, high or medium authorization issue.

Corrections made in API_SPECIFICATION:
- the §7G endpoint count;
- the status of EP-CFG-08;
- the §7F attribution;
- the SR-01 202 responses;
- 503 TRY_AGAIN.

## 14. End-to-End Workflow Results

Real HTTP against the packaged application on port 8091, using a fresh disposable database, profiles `local,dev-notifications` and Mailpit. **124 of 124 checks passed.** The run was repeated after all Task 20A fixes.

| Workflow | Result |
|---|---|
| A — registered customer, delivery | Passed (register, sign in, cart, checkout, confirm, prepare, dispatch, deliver, pay, complete, messages). Step 2, contact verification, is blocked by policy: UBD-25 is open and accounts are active at once |
| B — pickup | Passed (ready, code, wrong code throttled, verification, payment, collection) |
| C — cancellation | Passed (customer request and decision, staff cancellation, stock released); cancelling a paid order is refused per owner decision |
| D — failed delivery recovery | Passed (failed attempt, review, reschedule or recovery, stock handled) |
| E — return | Passed (request, approval, receipt, inspection, stock back); the return period was set first, because returns are blocked until it is set |
| F — support | Passed (contact form, assignment, closure) |
| G — reporting accuracy | Passed: orders placed, completed and cancelled; recorded payments (no revenue label); cancellation and return figures; fulfillment counts; inventory report against balances; buying customers; support counts; CSV against the report; notification statistics against the outbox; overview sections hidden by permission |
| Also tested | Stock adjustment approval; role management with approval; the security probes of Section 10 |

After the run, the ledger was consistent, there were no invariant violations, and the log held no ERROR entries or personal data.

## 15. Concurrency Verification

| Scenario | Evidence |
|---|---|
| Overselling the last unit; concurrent placement and idempotent replay | Ordering integration tests (Task 16A) |
| Concurrent registration of one address | `CustomerIdentityIT` |
| Concurrent wrong passwords (new) | `CustomerIdentityIT`: at most the limit is verified |
| Concurrent notification workers and resends | `NotificationOutboxIT`, `NotificationAdminIT` |
| Scheduled integrity checks on several instances (new) | `ScheduledJobsIT` |
| Approvals: stale versions, concurrent decisions | `ApprovalIT` |

Order placement was not load-tested over HTTP. Its limit of 20 orders per 10 minutes per address prevents that from one machine; the integration tests cover the invariants.

## 16. Reporting Accuracy Results

The Task 19A deterministic fixtures (zone boundaries, half-open intervals, exact counts, amounts and series) pass in `ReportingIT`. Over HTTP in workflow G, the following matched the activity created by workflows A to F:
- orders, payments, cancellations and returns;
- fulfillment, inventory, customers and support;
- the CSV export and the notification statistics.

STOCK_MOVEMENTS has no exact-figure check. FULFILLMENT and CANCELLATIONS_RETURNS have exact checks only in this HTTP run, not in the automated suite. Metric definitions are in the Task 19A report.

## 17. Notification Reliability Results

| Case | Evidence |
|---|---|
| Temporary transport failure | Retried, at most 3 attempts with backoff, then FAILED; the secret is erased |
| Permanent failure (new test) | FAILED after one attempt; no retry; secret erased |
| Template error | Permanent |
| Restart during delivery | The expired claim is marked INTERRUPTED and never resent automatically (the message may or may not have gone) |
| Stale worker | A worker whose claim was taken over cannot record an outcome |
| Concurrent workers | Each message claimed once (`SKIP LOCKED`) |
| Expired secrets | Never sent |
| Live run | 29 messages sent through Mailpit (21 English, 8 Khmer) |

Delivery is at least once, by design.

## 18. Performance Measurements

The backend, PostgreSQL (Docker) and the load generator ran on one laptop, with closed-loop virtual users and 25 published products. This shows behaviour under concurrency, not capacity.

| Scenario | Users | Requests | Req/s | p50 ms | p95 ms | p99 ms | 5xx | Peak CPU % | Peak RSS MiB | Peak DB connections |
|---|---|---|---|---|---|---|---|---|---|---|
| Anonymous browsing (list, categories, settings, detail), 45 s | 50 | 144,912 | 3,219 | 15 | 27 | 37 | 0 | 301 | 409 | 11 |
| Signed-in customers (cart, account, orders, products), 30 s | 20 | 48,733 | 1,624 | 12 | 18 | 23 | 0 | 147 | 373 | 11 |
| Staff dashboards (overview, alerts, order list), 30 s | 8 | 23,915 | 797 | 9 | 19 | 25 | 0 | 120 | 416 | 11 |
| Customer sign-in burst (Argon2id each), 20 s | 16 | 2,949 | 147 | 104 | 157 | 188 | 0 | 696 | 1,672 | 11 |

Notes:
- CPU % is per core.
- The laptop JVM had no heap limit; the container image limits it to 75 % of its memory, and the production image ran in 284 MiB of 1 GiB.
- The 403 answers in the staff scenario are by design: the Business Owner has no ORDER_VIEW.
- **429 answers in the sign-in burst:** 42 of 2,949 sign-ins from one address were refused. Since the SR-03 fix, attempts still in progress count against the per-address window. A shared office address would see this only with about 20 sign-ins at the same moment.
- Report timings from Task 19A still apply: every report took under 1 s on 200,000 synthetic orders.

**CSV export limit (50,000 rows)**
- An export is built in memory, so memory use is bounded by the row limit; rows are not streamed from a database cursor.
- Decision: keep the limit. Stream later if measured volumes need it.

No approved numeric performance criterion was certified at production scale.

## 19. Automated Test Results

| Run | Result |
|---|---|
| Baseline (`1650636`) | Exit 0, 49 s, 389 tests (115 unit, 274 integration), 0 failures, 0 errors, 0 skipped |
| Full run after the security fixes | Exit 0, 55 s, 396 tests (117 unit, 279 integration), 0 failures, 0 errors, 0 skipped |
| Final full run (all Task 20A changes) | Exit 0, 58 s, **397 tests (117 unit, 280 integration), 0 failures, 0 errors, 0 skipped** |

New tests:
- `ApprovalIT` (2);
- `CustomerIdentityIT` (1);
- `AuditIT` (1);
- `ScheduledJobsIT` (1);
- `NotificationOutboxIT` (1);
- `PasswordHashingTest` (1);
- `ProductionSafetyCheckTest` (1).

`StaffAdministrationIT` gained assertions for the permission locks. No test was removed, skipped or weakened.

### 19.1 Final Run

`cd backend && ./mvnw -B -ntp verify` on the final working tree, 2026-12-08: BUILD SUCCESS in 58 s; 397 tests (117 unit, 280 PostgreSQL integration including `ModularityTest`); 0 failures, 0 errors, 0 skipped. The HTTP acceptance (124/124) and load test scripts are kept outside the repository (local scratch) and were run against the packaged jar of the same code before the last two changes (the G-06 check and two code comments), which do not affect request handling.

## 20. Configuration Inventory

[BACKEND_CONFIGURATION_INVENTORY.md](BACKEND_CONFIGURATION_INVENTORY.md) lists every setting, its default, profile and secret status.

**Production fail-safe**

Missing settings are listed together before start. Production also refuses:
- development profiles;
- filesystem or unknown media storage;
- insecure cookies;
- API documentation;
- Flyway in the running application;
- http origins or links;
- an unset second-factor policy;
- equal data and lookup keys;
- the migration user at runtime.

**Configuration gaps**

| Gap | Status |
|---|---|
| G-01: no production email sender | Open, UBD-25 |
| G-02: S3 adapter | Deployment dependency (owner) |
| G-03: internal media endpoint | Proxy must block it |
| G-04: TLS to the database | Set `sslmode=verify-full` |
| G-05: proxy address handling | Set the trusted proxy range |
| G-07: health on the application port | Accepted |
| G-10: job time zones | Documented |
| G-11: health-check port | Keep port 8080 in the container |

G-02, G-06 and G-09 are fixed in code. The documentation drift of G-12 was corrected in `INFRASTRUCTURE.md` and `.env.example`.

## 21. Container Verification

| Check | Result |
|---|---|
| Build | 19 s; 440 MB; non-root user 10001; health check |
| Base image | 18 Alpine advisories before the fix, 0 after (OSV); Maven dependencies: 188 packages, 0 known advisories |
| Start without settings | Refused, listing every missing setting |
| Migration task | Applied all migrations to a disposable database |
| Production start | Healthy in 6 s |
| Endpoint exposure | Liveness and readiness 200; info, env, metrics, prometheus, API docs and Swagger 401 |
| Security headers | `nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy: no-referrer`, CSP `default-src 'none'`; CSRF cookie `Secure; SameSite=Lax` |
| Resources | 284 MiB in a 1 GiB limit |
| Shutdown | Graceful (exit 143) |
| `scripts/dev.sh backend` | Run on 2026-12-08 with the Task 20A code against the development database: 40 migrations validated, schema up to date (no migration needed), started in 2.5 s, health `UP`; then stopped |

The production image was then rebuilt with the patched base.

## 22. Acceptance Gate Results

| Gate | Result | Evidence |
|---|---|---|
| A — Functional completeness | **Not passed** | Everything else is implemented, blocked by a named decision, or deferred by the owner. FR-MIG-001 to 008, FR-STA-005, part of FR-INV-011 and the AC-ORD-001 crash-point test are not built and were never deferred. Closed by owner deferral or by a build task |
| B — Security | **Passed** | No unresolved critical or high implementation defect. SR-01 (high) and SR-02 to SR-05 (medium) fixed with tests. Remaining: low and informational (Section 8) |
| C — Database integrity | **Passed** | Clean install and upgrade tests, production migration task, constraints, runtime grants, inventory ledger checks, restore rehearsal |
| D — Integration | **Passed** | Workflows A to G, 124/124. The only unexecuted step (A2, contact verification) is blocked by UBD-25 |
| E — Automated verification | **Passed** | Full suite green; no skipped tests (Section 19) |
| F — Performance | **Passed, with documented limitations** | Local measurements and Task 19A report timings; no production-scale claim |
| G — Documentation | **Passed** | Inventories, matrices, API, security, database, testing and status documents updated to the verified behaviour; contradictions found were corrected |
| H — Deployment preparation | **Passed** | Readiness checklist and AWS handoff for two profiles, with every dependency listed; no prices invented |
| I — Business-policy readiness | **Passed** | Every open decision identified, with its release impact (Section 7) |

## 23. Remaining Deployment Blockers

| Blocker | Blocks |
|---|---|
| S3 object-storage adapter | Uploading images and therefore publishing products in any production-profile deployment, staging included |
| Production email provider (UBD-25) | Customer recovery, registration verification and all customer messages |
| Proxy and network settings | `/api/v1/internal/**` blocked at the proxy, trusted proxy range set, application port private |
| Database settings | `sslmode=verify-full`, separate migration and runtime roles, RDS backups with point-in-time recovery |
| Secrets | Data and lookup keys generated and kept in a secrets store; `APP_STAFF_SECOND_FACTOR` set explicitly; first staff bootstrap ([BOOTSTRAP.md](../09-deployment/BOOTSTRAP.md)) |
| Launch decisions | Production only: PROJECT_STATUS Section 8, formal document approval |

## 24. AWS Deployment Handoff

[AWS_DEPLOYMENT_HANDOFF.md](../09-deployment/AWS_DEPLOYMENT_HANDOFF.md) covers two profiles.

**Learning or staging**
- A single application container.
- Single-AZ RDS PostgreSQL.

**Production**
- At least two application instances behind a load balancer.
- Multi-AZ RDS with point-in-time recovery.
- S3 with the new adapter.
- SES once UBD-25 is decided.
- CloudWatch logs and alarms.
- Secrets Manager.

**Both profiles**
- Order of setup: network, database, secrets, migration task, bootstrap, application, proxy rules.
- Verification steps, rollback, and which resources need current pricing.

The handoff gives no prices. Nothing was provisioned.

## 25. Frontend Integration Handoff

[BACKEND_FRONTEND_INTEGRATION_HANDOFF.md](BACKEND_FRONTEND_INTEGRATION_HANDOFF.md) covers:
- the public, customer and staff API catalogues;
- authentication and second-factor flows;
- sessions and cookies, CSRF and the Origin check;
- errors, validation, pagination, filters and sort allowlists;
- idempotency, ETag and If-Match;
- media URLs and localization;
- the order, fulfillment, cancellation and return state machines;
- report metrics;
- the remaining frontend dependencies.

The main dependencies are: no staff customer screens (FR-ADM-004 deferred), no in-app notifications, no guest tracking, no reviews or online payment, Khmer texts still drafts, and no order list for the Business Owner and Administrator.

## 26. Final Readiness Classification

| Area | Status | Reason |
|---|---|---|
| Backend development completion | **Conditionally ready** | Complete except owner-deferred items and FR-MIG, FR-STA-005 and part of FR-INV-011, which need an owner decision |
| Local integration acceptance | **Ready** | Gates B to I passed; workflows 124/124; full regression green |
| Manual AWS learning or staging deployment | **Conditionally ready** | Possible now for learning, but products cannot be published without the S3 adapter and no customer email can be sent without UBD-25; proxy and database settings from the checklist are required |
| Production deployment | **Not ready** | S3 adapter, email provider, production infrastructure (multi-AZ, backups, monitoring), launch decisions and formal approvals outstanding |
| Frontend integration | **Ready** | Stable, documented APIs; dependencies listed in the handoff |

## 27. Suggested Git Commit Message

```
Complete backend integration, security verification and acceptance (Task 20A)
```

Task 20A stops here. Nothing was deployed, no frontend was started, and no payment or CI/CD work was done. The project owner's review and acceptance are awaited.

## Addendum — AWS-01 (2026-12-08)

This report records Task 20A as it was accepted for review. It is not rewritten. AWS-01 changed the following results; details are in [AWS_01_BACKEND_DEPLOYMENT_PREPARATION_REPORT.md](AWS_01_BACKEND_DEPLOYMENT_PREPARATION_REPORT.md).

| Item in this report | After AWS-01 |
|---|---|
| Section 22, Gate A (not passed) | **Passed, with conditions.** FR-INV-011 implemented (InventoryExceptionIT) and AC-ORD-001 verified (OrderPlacementCrashIT). FR-MIG-001 to 007 and FR-STA-005 were explicitly deferred by the owner on 2026-12-08; FR-MIG-008 is met by manual entry |
| Gates B to I | Still passed; Gate F with the same limitations |
| Section 23, S3 adapter | Built (`S3MediaStorage`); verified against an S3-compatible emulator only |
| Section 23, email provider (UBD-25) | Amazon SES approved by the owner; `SmtpEmailSender` built and tested against a local SMTP server. Guest messaging and contact verification remain open |
| Section 23, proxy, network and database settings | Prepared in `infrastructure/aws/` (Nginx template, Compose file, env placeholders with `verify-full`), verified locally |
| Section 19, regression | 422 tests (119 unit, 303 integration), 0 failures, 0 skipped |
| Section 26, readiness | Replaced by the six classifications of the AWS-01 report, Section 18. Actual AWS deployment has not started; production launch is not ready |

## Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-08 | Created in Task 20A. Not approved. |
| 1.1 | 2026-12-08 | AWS-01 addendum (gate A, blockers, regression, readiness). Original sections unchanged. Not approved. |
