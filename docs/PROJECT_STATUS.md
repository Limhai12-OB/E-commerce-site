# Project Status

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | PS-001 |
| Title | Project Status |
| Version | 1.9 |
| Status | Draft — Pending Project Owner Review |
| Date | 2026-12-08 |
| Source baseline | Commit `2692573` on `main` (Task 20A), plus the uncommitted AWS-01 changes |
| Approval | Not approved. No document in the repository has formal Business Owner approval. |

## 2. Summary

The documentation baseline for the first commercial release is complete up to technical system design. Task 13 created the development foundation (Section 13). Task 14 implemented Milestone 1, the platform foundation, and Task 14.1 verified it (Section 14); the project owner accepted Milestone 1 for continued development. **Task 15A implemented the Milestone 2 backend**: categories, products and their lifecycle, variants and SKUs, prices with history, product images, and inventory with receiving, allocation transfers, approved adjustments, counts, sales holds, and the movement ledger (Section 16). Task 15A was accepted for continued development. **Task 16A implemented the cart, checkout, order, and inventory reservation backend** (Section 17): guest and customer carts, checkout with free delivery or pickup and offline payment methods, atomic order placement without overselling, order views, and staff confirmation. **Task 17A implemented the fulfillment, delivery, and pickup backend** (Section 18): preparation, delivery assignment, dispatch with stock deduction, delivery outcomes and rescheduling, pickup codes with verification and collection, uncollected order follow-up, the minimal offline payment record, order exceptions, and order completion. **Task 18A implemented the cancellation, returns, and customer support backend** (Section 19): customer cancellation requests and staff decisions, staff cancellation, failed-delivery recovery, returns with receipt and inspection, and the contact form with inquiry handling; product reviews are deferred by the owner. **Task 19A implemented reporting, analytics, notifications, and scheduled operations** (Section 20): dashboard overview, operational, performance and operational sales reports, CSV export, alerts, after-sales customer messages, delivery attempt history with notification administration and resend, recorded scheduled jobs with a low-stock monitor, and the return period setting. Online payment, refunds, and accounting revenue do not exist. The project owner decided to finish the whole backend before more frontend work, then deploy the backend to AWS manually (Section 15). Business decisions made by the project owner on 2026-12-08 are listed in Sections 16 to 20 (among them UBD-06, UBD-41, UBD-61, BA-A05, UBD-14, UBD-56, UBD-58, UBD-19 minimal payment record, interim UBD-25 guest restriction, BA-A04, BA-A06, and the Task 18A, 19A, 20A and AWS-01 decisions); all other business policies remain unapproved. **Task 20A** verified the whole backend (Section 21, committed `2692573`). **AWS-01** built the S3 and Amazon SES (SMTP) adapters, completed FR-INV-011, added crash-point tests and prepared the manual AWS deployment (Section 22). Nothing is provisioned on AWS yet.

## 3. Phases

| Phase | Task | Documents | Status |
|---|---|---|---|
| Business analysis | Tasks 01 to 06 | BA-001 v1.2, BA-002 to BA-005 v1.1 | Consolidated planning baseline; pending formal business approval |
| Requirements engineering | Tasks 07 to 10 | SRS-001, FR-001, NFR-001 v1.1; UC-001, AC-001 v1.0 | Draft; conditionally accepted for design |
| Product and UX/UI design | Task 11 | PD-001 to PD-006 v1.0 | Draft; conditionally accepted for technical design |
| Technical system design | Task 12 | SA-001 to SA-005, ADR-001 to ADR-013, DB-001 to DB-004, WF-001, API-001, DEV-001, DEV-002, OPS-001, PS-001 | Draft; pending technical design review |
| Project initialization | Task 13 | Code repository structure, CI (Section 13) | Complete; committed as `b1222d7` |
| Implementation | Milestone 1 (Tasks 14, 14.1) | Platform foundation (Section 14) | Accepted for continued development (`c3f2c9b`) |
| Implementation | Milestone 2 backend (Task 15A) | Catalog and inventory backend (Section 16) | Committed (`14b57d0`); accepted for continued development; screens pending (Task 15B) |
| Implementation | Cart, checkout, orders, reservations backend (Task 16A) | Parts of Milestones 3 and 4 (Section 17) | Committed (`9c36b4e`) |
| Implementation | Fulfillment, delivery, and pickup backend (Task 17A) | Rest of the Milestone 4 backend except guest access (Section 18) | Committed (`2be56bf`) |
| Implementation | Cancellation, returns, and support backend (Task 18A) | Most of the Milestone 5 backend (Section 19) | Committed (`b0f389a`) |
| Implementation | Reporting, notifications, and scheduled operations backend (Task 19A) | Rest of the Milestone 5 backend (Section 20) | Committed (`1650636`) |
| Verification | Backend integration, security verification and acceptance (Task 20A) | Whole backend (Section 21) | Committed (`2692573`) |
| Deployment preparation | Backend deployment preparation, S3 storage and final remediation (AWS-01) | S3 and SMTP adapters, FR-INV-011, crash-point tests, AWS deployment files and guide (Section 22) | Verified locally; not committed; nothing provisioned on AWS; awaiting owner review |
| Deployment | Manual AWS learning deployment (AWS-02 to AWS-08) | Owner, following the guide | Not started |
| Implementation | Rest of Milestones 3 to 6 | Application | Not started |

## 4. Baseline Figures (Verified on 2026-12-06)

Counted from the documents at commit `5794d0e` by the Task 12 build script.

| Item | Previously reported | Found |
|---|---|---|
| Business requirements | 180 | 180 |
| Business rules | 331 | 331 |
| Business decisions (UBD) | 63 | 63 |
| Software requirements (SRS) | 356 | 356 |
| Functional requirements | 220 | 220 |
| Non-functional requirements | 187 | 187 |
| Proposed engineering targets | 33 | 33 |
| Use cases | 46 | 46 |
| Acceptance criteria | 183 | 183 |
| User journeys | 38 | 38 |
| Screen specifications | 60 | 60 |
| Design tokens | 104 | 104 |
| Reusable UI components | 42 | 42 |
| Business permission groups | 21 | 21 |
| Critical operations | 12 | 12 |

## 5. Task 12 Document Inventory

| Document | ID | Version | Status |
|---|---|---|---|
| [ARCHITECTURE.md](04-system-architecture/ARCHITECTURE.md) | SA-001 | 1.0 | Draft — Pending Technical Design Review |
| [MODULE_DESIGN.md](04-system-architecture/MODULE_DESIGN.md) | SA-002 | 1.0 | Draft — Pending Technical Design Review |
| [SECURITY_ARCHITECTURE.md](04-system-architecture/SECURITY_ARCHITECTURE.md) | SA-003 | 1.0 | Draft — Pending Technical Design Review |
| [INTEGRATION_DESIGN.md](04-system-architecture/INTEGRATION_DESIGN.md) | SA-004 | 1.0 | Draft — Pending Technical Design Review |
| [ADR/README.md](04-system-architecture/ADR/README.md) and 13 records | SA-005, ADR-001 to ADR-013 | 1.0 | Draft — Pending Technical Design Review |
| [DATABASE_DESIGN.md](05-database/DATABASE_DESIGN.md) | DB-001 | 1.0 | Draft — Pending Technical Design Review |
| [ERD.md](05-database/ERD.md) | DB-002 | 1.0 | Draft — Pending Technical Design Review |
| [DATA_DICTIONARY.md](05-database/DATA_DICTIONARY.md) | DB-003 | 1.0 | Draft — Pending Technical Design Review |
| [MIGRATION_STRATEGY.md](05-database/MIGRATION_STRATEGY.md) | DB-004 | 1.0 | Draft — Pending Technical Design Review |
| [CORE_WORKFLOWS.md](06-workflows/CORE_WORKFLOWS.md) | WF-001 | 1.0 | Draft — Pending Technical Design Review |
| [API_SPECIFICATION.md](07-api/API_SPECIFICATION.md) | API-001 | 1.0 | Draft — Pending Technical Design Review |
| [DEVELOPMENT_PLAN.md](08-development/DEVELOPMENT_PLAN.md) | DEV-001 | 1.0 | Draft — Pending Technical Design Review |
| [TESTING_STRATEGY.md](08-development/TESTING_STRATEGY.md) | DEV-002 | 1.0 | Draft — Pending Technical Design Review |
| [INFRASTRUCTURE.md](09-deployment/INFRASTRUCTURE.md) | OPS-001 | 1.0 | Draft — Pending Technical Design Review |
| PROJECT_STATUS.md (this document) | PS-001 | 1.0 | Draft — Pending Project Owner Review |

## 6. Technical Decisions

| Area | Decision | Status |
|---|---|---|
| Architecture | Modular monolith, 16 backend modules plus a shared kernel | Selected |
| Backend | Java 21 LTS, Spring Boot 4.2.x (fallback 4.1.x), Maven, Spring Modulith, Flyway, springdoc-openapi 3.x | Selected |
| Frontend | pnpm workspace, two Next.js 16 applications (storefront, dashboard), shared packages; React 19.2, TypeScript 6.x, Tailwind CSS 4, shadcn/ui on Radix UI, next-intl, React Hook Form, Zod, TanStack Query | Selected |
| Database | PostgreSQL 18; 64 Release 1 tables; UUID version 7 keys; `numeric(12,2)` money with currency; `timestamptz` UTC | Selected |
| Authentication | Server-managed sessions in PostgreSQL; `__Host-` HttpOnly cookies per audience; CSRF tokens; no CORS | Selected |
| Authorization | Fixed permission catalogue mapped to the 21 permission groups; configurable roles; operation and object checks in the backend | Selected |
| Approval | Separation enforced by service and database constraints; no bypass | Selected |
| Inventory concurrency | Conditional updates for reservations; ordered row locks for other changes; append-only ledger | Selected |
| Asynchronous work | Transactional outbox in PostgreSQL; `SKIP LOCKED` jobs; no broker; no Redis | Selected |
| API | REST `/api/v1`, RFC 9457 problems, idempotency keys, `If-Match` | Selected |
| Search | PostgreSQL full-text and trigram | Selected |
| Local development | PostgreSQL in Docker; applications on the host; optional profiles | Selected |
| Production hosting | AWS ECS Fargate, RDS PostgreSQL, S3, CloudFront, region Thailand or Singapore | Proposed |
| Payment and currency | Boundary only | Deferred |

## 7. Pending Technical Approvals

| Item | Where | Needed by |
|---|---|---|
| Overall technical design review | All Task 12 documents | Task 13 start |
| AWS topology, region, and cost | ADR-010, OPS-001 | Before production infrastructure (Milestone 6); test environment earlier |
| Mandatory staff second factor (NFR-SEC-008) | SA-003 Section 3.6; implemented with the policy `APP_STAFF_SECOND_FACTOR` | Before production; Milestone 1 uses the proposal `SENSITIVE_PERMISSIONS` |
| Proposed engineering targets TGT-01 to TGT-33 | NFR-001; used unchanged | Release gate (AC-LCH-006) |
| Proposed technical values: idempotency retention 24 hours, JSON body 1 MB, CSV 5 MB, 50 lines per order, 99 units per line | API-001 Sections 3.7, 3.8, 4 | Milestone 4 |
| Java 21 versus Java 25 LTS | ADR-002 | Task 13 used Java 21 as selected; confirmation still open |
| S3-compatible emulator for local development | OPS-001 Section 2.2 | Task 13 selected S3Mock 5.2.3 (Section 13.3); confirm in review |
| Performance test tool (k6 proposed) | DEV-002 Section 6 | Milestone 4 |
| Infrastructure-as-code tool | OPS-001 Section 3.2 | Milestone 6 |

## 8. Pending Business Decisions

| Group | Decisions | Affects |
|---|---|---|
| Payment, currency, refunds, tax, invoicing, reconciliation (deferred) | UBD-07, UBD-08, UBD-09, UBD-10, UBD-11, UBD-21, UBD-22, UBD-23, UBD-46, UBD-57, UBD-59 | Milestone 6; checkout payment methods |
| Decisions blocking requirements or implementation | UBD-15, UBD-25, UBD-34, UBD-35, UBD-53, UBD-54 | Unpaid reservation period, notification channel and guest verification, sizing, budget, price display. UBD-14 was decided on 2026-12-08; UBD-56 only for staff confirmation of cash orders (modification and partial fulfillment open) and UBD-58 only for cart retention and merge (guest order linking open) (Section 17.3) |
| Decisions blocking commercial launch | UBD-03, UBD-12, UBD-13, UBD-19, UBD-20, UBD-27, UBD-28, UBD-29, UBD-31, UBD-32, UBD-33, UBD-36, UBD-37, UBD-43, UBD-44, UBD-45, UBD-47, UBD-48, UBD-50, UBD-52, UBD-63 | Configuration values and operations before launch. UBD-06 and UBD-41 were decided on 2026-12-08; UBD-61 only in part (no approval for transfers; the opening allocation stays open) (Section 16.3). See BACKEND_BUSINESS_POLICY_RECONCILIATION.md |
| Proposed amendments to business documents | BA-A01 to BA-A04, BA-A06, BA-A07 (BA-A05 approved 2026-12-08) | Approval priority, oversight scope, closed-account email reuse, uncollected trigger, sales hold, collection by another person, stakeholder list |
| Formal approval | Business Owner approval of BA-001 to BA-005 and later documents | Launch (AC-LCH-001) |

The grouping is that of SRS-001 Section 29.3.

## 9. Implementation Milestones

| Milestone | Scope | Status |
|---|---|---|
| Task 13 | Project initialization and development foundation | Complete (`b1222d7`) |
| Milestone 1 | Platform foundation: identity, staff, roles, approval, audit, configuration, localization | Implemented (`28b7e00`), verified (Task 14.1, `c3f2c9b`), accepted for continued development |
| Milestone 2 | Catalog and inventory, receiving, counts, adjustments, initial setup | Backend implemented (Task 15A, `14b57d0`); screens (Task 15B) and initial data import (FR-MIG) not started |
| Milestone 3 | Storefront, search, accounts, cart, checkout up to review | Backend for cart, addresses, service areas, pickup location, checkout options and quote implemented (Task 16A, `9c36b4e`); screens not started |
| Milestone 4 | Order placement, reservations, delivery, pickup, guest access | Placement, reservations, order views, and staff confirmation (Task 16A, `9c36b4e`); fulfillment, delivery, pickup, offline payment record, and order exceptions (Task 17A, `2be56bf`); guest access (UBD-25) and screens not started |
| Milestone 5 | Cancellation requests, returns, support, notifications, reports | Backend for cancellation, failed-delivery recovery, returns and inspection, contact form and inquiries (Task 18A, `b0f389a`); reports, alerts, export, after-sales messages, notification administration, scheduled job recording, low-stock monitor, return period (Task 19A, `1650636`); reviews deferred; screens not started |
| Milestone 6 | Payment and currency, refunds, launch readiness | Not started; blocked by financial decisions |

## 10. Commercial Launch Blockers

1. Formal Business Owner approval of the baseline (SRS-001 Section 29.3).
2. The 11 deferred financial decisions and their implementation in Milestone 6.
3. The open decisions that block requirements or implementation (Section 8; six listed after the 2026-12-08 decisions).
4. The open decisions that block commercial launch (Section 8).
5. A selected external notification channel (UBD-25): without it, guests cannot verify order access and customers cannot recover accounts.
6. Published delivery, cancellation, return, and privacy policies (SEL-40).
7. Verified physical opening count, approved catalog, and initial import (SEL-05, SEL-39).
8. Production infrastructure approved, priced, provisioned, and restoration-tested.
9. Independent penetration test, accessibility assessment, and Khmer linguistic review (AC-LCH-007, AC-LCH-008).
10. Business acceptance testing, operational readiness review, and the Business Owner's launch approval (SEL-41, AC-LCH-001).

## 11. Previous Documentation Findings

Verified against the repository on 2026-12-06. No source document was changed in Task 12.

| # | Finding | Verified state | Proposed handling | Implementation dependency |
|---|---|---|---|---|
| 1 | Functional requirement count | FR-001 line 45 says the functional SRS requirements are "served by 219 functional requirements"; the document defines 220 (one added in version 1.1) | Editorial correction to 220 during authorized documentation maintenance | None |
| 2 | Outdated source-version references | Current documents cite current versions (BA-001 v1.2, others v1.1, UC-001 and AC-001 v1.0); older versions appear only in revision histories, which is correct | No change needed | None |
| 3 | Historical task numbering | FR-001 lines 53 and 1107 attribute use cases and acceptance criteria to "Task 11" (they were Task 10); NFR-001 line 62 says "Tasks 10–11"; NFR-001 line 856 says "Task 12 (Requirements Consolidation)" | Editorial corrections during authorized maintenance | None |
| 4 | Independent approval priority | FR-STA-007 is a Must Have engineering safeguard; BR-SEC-002 remains Should Have pending BA-A01 | Business Owner decision on BA-A01 | Implemented as Must Have in Milestone 1 regardless |
| 5 | Inventory discrepancy sales restriction | FR-INV-024 is proposed (Should Have) pending BA-A05 | Business Owner decision on BA-A05 | Built in Milestone 2 behind `SALES_HOLD_MANAGE`; BA-A05 approved by the owner on 2026-12-08 and the permission granted to the Inventory Manager |
| 6 | Guest verification channel | UBD-25 partially resolved; channel not selected | Business decision on channels and provider | Built with a development adapter in Milestone 4; launch blocker |
| 7 | Account lifecycle policy | Closure exists (FR-ACC-013); reuse of a closed account's email is undecided (BA-A03, NFR-PRV-006) | Business Owner decision with legal input | Email stays reserved after closure until decided |
| 8 | Engineering target approval | All 33 targets are "Proposed — not approved" | Technical lead and security owner review; Business Owner for business-facing targets | Used as test targets without claiming approval |

## 12. Progress Tracking Approach

- One GitHub milestone per implementation milestone, with issues per deliverable that list the FR, NFR, and AC identifiers they implement.
- A pull request closes issues only when the Definition of Done (DEV-001 Section 6) holds.
- This document is updated at the end of each task or milestone: milestone status, decisions received, blockers removed, and the AC test report summary from CI.
- Business decisions are recorded when the Business Owner makes them, with the date and the configuration or document change they cause.

## 13. Task 13 — Project Initialization and Development Foundation

Status: **complete.** Committed as `b1222d7` and pushed. The section below is the record at the end of Task 13; later changes are in Section 14.

### 13.1 What Exists

| Area | Delivered |
|---|---|
| Backend | Spring Boot 4.2.0, Java 21, Maven Wrapper (Maven 3.9.16, checksum-verified); 17 Spring Modulith modules from SA-002 with declared allowed dependencies and a verification test; correlation id filter (`X-Request-Id`); RFC 9457 problem responses with stable codes; deny-by-default security with CSRF cookie tokens, no CORS, no generated user, no form or basic login; audience-specific session cookies stored by Spring Session JDBC; Actuator exposing health, liveness, and readiness only; springdoc in the local profile only; profiles `local`, `test`, `production`, and the one-off `migrate` task; production start refuses unsafe or missing settings |
| Database | PostgreSQL 18.7 in Docker; roles `commerce_owner` (schema owner, migrations only) and `commerce_app` (data access only); schema `commerce`; Flyway as the only schema authority (Hibernate `validate`, no baseline-on-migrate, clean disabled); two migrations: extensions `citext` and `pg_trgm`, and the Spring Session tables; grants re-applied by an `afterMigrate` callback |
| Local environment | `docker-compose.yml` with PostgreSQL (default; localhost-only port, named volume, health check), Mailpit (`mail` profile), S3Mock (`storage` profile); `.env.example`; `scripts/dev.sh` (setup with generated local secrets, database, run, test, verify) |
| Frontend | pnpm workspace: storefront (Khmer default, English; `/km` and `/en`; language switcher remembering the choice; header, footer, development landing page; loading, error, and not-found pages) and dashboard (English, under `/admin`; application shell with sidebar and top bar; marked as development; no login); packages `tokens` (all 104 PD-005 tokens, Tailwind theme, self-hosted Inter and Noto Sans Khmer), `ui` (Button and Text input), `api-client`, `validation`, `config` |
| Containers | Multi-stage images for backend, storefront, and dashboard in `infrastructure/docker/`; non-root user; no secrets; built locally on ARM64; not pushed |
| CI | `Backend`, `Frontend`, and `Security` workflows (dependency review, CodeQL, gitleaks, `pnpm audit`); Dependabot; read-only permissions; actions pinned by commit SHA; no deployment |

### 13.2 Selected Versions

All versions are stable releases, checked against the registries on 2026-12-07. The font packages are pinned to 5.3.0, not 5.3.1: 5.3.1 was published the day before and pnpm's minimum release age protection is kept on. Dependency install scripts are denied by default; the two that pnpm reported (`@parcel/watcher`, `@swc/core`, from an optional next-intl feature) are explicitly denied in `frontend/pnpm-workspace.yaml`.

| Component | Version |
|---|---|
| Java / Spring Boot / Spring Modulith / springdoc | 21.0.13 (Temurin) / 4.2.0 / 2.2.0 / 3.2.1 |
| Managed by Spring Boot | Spring Framework 7.1.0, Spring Security 7.2.0, Spring Session 4.2.0, Hibernate 7.4.15, Flyway 12.11.0, PostgreSQL JDBC 42.7.14, Testcontainers 2.0.5, JUnit 6.1.3 |
| PostgreSQL image | `postgres:18.7-alpine3.24` |
| Node.js / pnpm | 24 LTS (images 24.23.0) / 12.16.1 |
| Next.js / React / TypeScript | 16.5.0 / 19.3.1 / 6.0.3 |
| Tailwind CSS / next-intl / Zod | 4.3.5 / 4.16.3 / 4.6.7 |
| ESLint / Prettier | 9.39.5 / 3.10.2 |
| Vitest / Testing Library / Playwright / axe-core | 5.1.2 / 16.3.3 / 1.65.2 / 4.14.1 |
| Fonts | `@fontsource-variable/inter` and `@fontsource-variable/noto-sans-khmer` 5.3.0 (SIL OFL 1.1) |
| Local services | Mailpit 1.34.1 (MIT), S3Mock 5.2.3 (Apache-2.0) |

### 13.3 Deviations from the Task 12 Design

None of these changes a business policy. Each is open for confirmation in the review.

| # | Design said | Task 13 did | Reason |
|---|---|---|---|
| 1 | pnpm 10.x (SA-001 Section 12.2) | pnpm 12.16.1 | Current stable release, already installed; pinned through `packageManager` |
| 2 | Next.js 16.3, React 19.2 (SA-001 Section 12.2) | Next.js 16.5.0, React 19.3.1 | Latest stable minors at implementation time |
| 3 | TypeScript 6.x; 7 when tooling supports it | TypeScript 6.0.3 | typescript-eslint and eslint-config-next do not yet accept TypeScript 7 |
| 4 | Fonts self-hosted through `next/font` (SA-001 Section 11) | Self-hosted through `@font-face` in `packages/tokens` | One font definition shared by both applications and the tests; still no third-party font request |
| 5 | `spring_session` tables in Milestone 1 (DB-003) | Created in Task 13 | Session storage is part of the security foundation and its cookie behaviour is tested now; the framework schema is unchanged |
| 6 | `event_publication` in Milestone 1 (DB-003) | Deferred to Milestone 1 as planned | No event is published yet; the Modulith JDBC starter is added with the first event |
| 7 | Roles `commerce_owner`, `commerce_app`, `commerce_report` (DB-001 Section 13) | `commerce_report` not created | No reporting views exist yet; the grants callback adds it with the first view |
| 8 | Problem `type` URIs on the platform domain (API-001 Section 3.6) | `urn:commerce:problem:<code>` | The domain is pending (UBD-37); configurable through `app.problem.type-base-uri` |
| 9 | S3 emulator chosen in Task 13 (OPS-001 Section 2.2), 256 MB | S3Mock 5.2.3, 384 MB limit | Apache-2.0 licence and ARM64 image; 384 MB gives its JVM headroom. 256 MB was not measured and can be tried in review |
| 10 | Dockerfile locations not specified | `infrastructure/docker/` | Keeps images next to the other infrastructure files |
| 11 | shadcn/ui on Radix UI | shadcn-compatible source components; Radix not yet added | Button and Text input need no Radix primitive; Radix is added with the first dialog, menu, or popover |

### 13.4 Verification Results (local, 2026-12-07)

| Check | Result |
|---|---|
| Backend `./mvnw -B -ntp verify` | BUILD SUCCESS, exit 0: 50 tests (19 unit, 31 PostgreSQL integration with Testcontainers), 0 failures; enforcer rules passed |
| Frontend formatting, lint, type checks | Exit 0 each (Prettier check, ESLint with zero warnings, `tsc` in all packages) |
| Frontend unit and component tests (Vitest) | Exit 0: 56 tests (tokens 9, validation 3, api-client 10, ui 13, storefront 15, dashboard 6), 0 failures; includes axe-core checks of the components |
| Frontend production builds | Exit 0 for both applications (Next.js 16.5.0, Turbopack) |
| Playwright (desktop and mobile Chromium, backend running) | Exit 0: 25 passed, 1 skipped by design (keyboard test on desktop only); repeated three times: 75 passed, 3 skipped, no flaky tests |
| Container images (ARM64, local only) | All three built (arm64): backend 418 MB, storefront 290 MB, dashboard 289 MB; each runs as uid 10001 and reports healthy; backend image started with the production profile against the Compose database |
| Docker Compose configuration, all profiles | Valid |
| Clean database initialization, migration, repeated start, ownership, and privileges | Verified (integration tests and manual checks against the Compose database) |
| Production safeguards | Refuses to start with missing database settings, the local profile, insecure cookies, or API documentation enabled; validates the schema; migration task exits 0 |
| GitHub workflows | actionlint 1.7.12: no findings. Not yet run on GitHub |
| Secret scan of the working tree (gitleaks 8.30.1) | No leaks in the files to be committed or in the git history; one documented example value is allowlisted in `.gitleaks.toml` |

### 13.5 Known Limitations

- No business functionality, by design of Task 13. Every API path except health answers 401 or 403.
- The Khmer text is a draft awaiting native-speaker review (`frontend/apps/storefront/messages/REVIEW.md`).
- A Content-Security-Policy is set on backend responses only. The Next.js pages need nonce-based CSP through the proxy; it is planned for Milestone 1 together with sign-in.
- The language switcher keeps the page path but not query values (no current page uses them).
- The dashboard's mobile navigation is a disclosure, not yet the modal drawer of INFORMATION_ARCHITECTURE.md Section 5.2.
- Images are built for the local architecture only. Multi-architecture builds and image publishing come with the deployment work (Milestone 6).
- PD-005 gives `font.caption` Khmer metrics of 14/22 (ratio 1.57), slightly under the 1.6 body-text rule in its own Section 3.3. The token is implemented as documented; design review should confirm the value.

## 14. Task 14 — Milestone 1, Platform Foundation

Status: **accepted for continued development** (stated by the project owner in the Task 15A brief). Task 14 was committed as `28b7e00` and Task 14.1 as `c3f2c9b`; the GitHub Actions workflows Backend, Frontend, Security, and End-to-end passed on `28b7e00`. The full evidence is in [MILESTONE_01_ACCEPTANCE_REPORT.md](08-development/MILESTONE_01_ACCEPTANCE_REPORT.md).

### 14.1 Delivered

| Area | Delivered |
|---|---|
| Backend | Modules `identity` (customer registration, sign-in, profile, password change, recovery; staff sign-in in stages; throttling), `access` (staff accounts, roles, permissions, second factor, bootstrap command), `approval` (request, decision, execution, withdrawal; `ACCESS_GRANT`, `STAFF_MFA_RESET`), `audit` (append-only, hash-chained, redacted; review API), `configuration` (typed settings), `notification` (outbox, encrypted one-time secrets, Mailpit adapter in development only); 47 endpoints (API_SPECIFICATION.md Section 7A) |
| Frontend | Storefront: register, sign in, account, account recovery, in Khmer and English. Dashboard: sign in, second factor, enrolment, credential setup, overview, staff, roles, approvals, audit, settings, own account; permission-aware navigation; modal mobile drawer; idle warning. Shared: API client with CSRF and problem mapping, form components, nonce-based CSP |
| Database | Migrations `V202612071000` to `V202612071070` (DATA_DICTIONARY.md Section 6.1); earlier migrations unchanged |
| Tooling | `scripts/e2e-stack.sh` (full-stack Playwright on a fresh database), `scripts/dev.sh migrate`, `backend --mail`, `bootstrap-owner`; `End-to-end` workflow |
| Documentation | SECURITY_ARCHITECTURE.md Section 15, API_SPECIFICATION.md Section 7A, DATA_DICTIONARY.md Section 6.1, TESTING_STRATEGY.md Section 9A, INFRASTRUCTURE.md Section 2.5, BOOTSTRAP.md, the acceptance report |

### 14.2 Security Controls

Argon2id passwords (19 MiB, 2 iterations; about 20 to 22 ms verification median on the development computer); server-side sessions in PostgreSQL with separate storefront and dashboard cookies (HttpOnly, Secure, SameSite=Lax, `__Host-`), rotation at sign-in and every stage change, idle and absolute limits; CSRF tokens per audience and an allowed-origin check; database-backed throttling with a security event per block; TOTP second factor with AES-256-GCM secrets and single-use Argon2id recovery codes; deny-by-default authorization in the service layer; independent approval comparing people, with proposal hashes and single execution; append-only audit with redaction; production start-up refusal of missing or unsafe settings; nonce-based Content Security Policy. Details: SECURITY_ARCHITECTURE.md Section 15.

### 14.3 Dependencies Added

Backend: Bouncy Castle `bcprov-jdk18on` 1.87 (Argon2id for Spring Security), `com.eatthepath:java-otp` 1.0.0 (TOTP, MIT), `spring-boot-starter-mail` (Mailpit adapter only). Frontend: `qrcode-generator` 2.0.4 (QR code drawn in the browser, no network request). No other dependency was added or upgraded.

### 14.4 Deviations from the Design

| # | Design said | Implemented | Reason |
|---|---|---|---|
| 1 | `notification` table in Milestone 5 (DB-003) | Milestone 1 | Recovery and staff setup links need the outbox |
| 2 | `event_publication` in Milestone 1 | Not created | No module event is published yet; messages use the outbox in the same transaction |
| 3 | Recovery codes as part of the staff account | Table `staff_recovery_code` | One row per code with its use time |
| 4 | Versioned key sets `APP_HMAC_KEYS`, `APP_DATA_KEYS` (OPS-001) | Single keys `APP_LOOKUP_KEY`, `APP_DATA_KEY` | Rotation is an open item before production |
| 5 | Generated API client types | Hand-written `contracts.ts` | Generation remains planned |
| 6 | Separate allowed origins per audience | One list | Cookies and CSRF tokens still separate the audiences |

### 14.5 Verification Results (local, 2026-12-07, final working tree)

| Check | Result |
|---|---|
| `scripts/dev.sh verify` | Exit 0 |
| Backend `./mvnw -B -ntp verify` | Exit 0; 190 tests (61 unit, 129 PostgreSQL integration), 0 failures, 0 skipped |
| Frontend formatting, lint, type checks, Vitest | Exit 0; 150 tests, 0 failures |
| Production builds | Exit 0 for both applications |
| Full-stack Playwright | 44 passed, 0 failed, 1 skipped by design (mobile keyboard test) |
| Container images | All three built (arm64) and healthy; non-root |
| Production safeguards | Missing key, development profile, insecure cookies, plain-HTTP origin refused |
| Query plans with synthetic volume | All main reads under 1.1 ms (acceptance report Section 5) |
| Workflows, dependencies, secrets | actionlint: no findings; `pnpm audit` and OSV (130 backend dependencies): none; gitleaks (history and staged): none |
| GitHub Actions on `28b7e00` | Backend, Frontend, Security, End-to-end succeeded |

### 14.6 Known Limitations

- Khmer text is an unreviewed draft (`frontend/apps/storefront/messages/REVIEW.md`).
- No production notification channel: customer recovery answers 503 in production until UBD-25 is decided.
- CSP allows inline style attributes; pages are rendered per request; one static not-found page has no nonce.
- One allowed-origin list for both audiences; no key rotation; no audit retention (no approved period).
- The audit log detects changes made through the application role only, not by a database administrator.
- Approval-policy changes and the oversight arrangement (BA-A02) are not built; customer administration (EP-CUS) is a later milestone.
- In local development all browsers share one network address through the Next.js rewrite, so per-source limits apply jointly.
- The full-stack end-to-end tests run on desktop Chromium only; WebKit and dashboard mobile journeys are not automated.

### 14.7 Remaining Business Decisions for Milestone 1

Staff second-factor scope (NFR-SEC-008); notification channel and provider (UBD-25); Khmer linguistic review; who runs the first-owner bootstrap and how identity is confirmed; audit retention period; oversight arrangement (BA-A02); approval of the proposed engineering values TGT-15 to TGT-17 and TGT-21.

### 14.8 Acceptance Status

Accepted for continued development by the project owner (Task 15A brief, 2026-12-08), on the conditions in the acceptance report Section 13. Not production-ready.

## 15. Next Milestone

Development sequence decided by the project owner on 2026-12-08 ([DEVELOPMENT_PLAN.md](08-development/DEVELOPMENT_PLAN.md) Section 2.1):

1. Complete all backend modules.
2. Complete backend verification.
3. Deploy the backend to AWS manually.
4. Build the admin frontend.
5. Build the storefront.
6. Run full-stack verification.

Payment and CI/CD remain deferred. Task 19A built the remaining Milestone 5 backend; Task 20A (Section 21) verified the whole backend (step 2) and recorded what is still missing or blocked. Step 3 depends on the deployment items of Section 21.6. Task 15B (screens) waits for step 4.

## 16. Task 15A — Milestone 2 Catalog and Inventory Backend

Status: **implemented and verified locally; committed as `14b57d0`.** Backend only: no frontend page, CI/CD change, payment work, or deployment infrastructure. Full evidence and the frontend handoff: [TASK_15A_BACKEND_IMPLEMENTATION_REPORT.md](08-development/TASK_15A_BACKEND_IMPLEMENTATION_REPORT.md).

### 16.1 Delivered

| Area | Delivered |
|---|---|
| Catalog | Category tree (bilingual, ordered, visible, active, no cycles), products with lifecycle SM-01 and publication conditions, characteristics, variant options, SKUs with unique codes, USD prices with history, code corrections, images with content checks, public catalog with search and filters |
| Inventory | One location, balances and append-only movement ledger, goods receipts confirmed once, allocation transfers, adjustments through the approval engine, counts and discrepancies, sales holds, ledger check (on request and daily), customer availability without quantities |
| Database | Migrations `V202612081000` to `V202612081030` (DATA_DICTIONARY.md Section 6.2); earlier migrations unchanged |
| API | 51 endpoints: 45 from the catalogue and 6 additions (API_SPECIFICATION.md Section 7B) |
| Dependency | TwelveMonkeys `imageio-webp` 3.12.0 (BSD-3; WebP decoding; no known advisories in OSV) |

### 16.2 Verification (local, 2026-12-08)

| Check | Result |
|---|---|
| `./mvnw -B -ntp verify` (backend) | Exit 0; 247 tests (77 unit, 170 PostgreSQL integration), 0 failures, 0 skipped; module verification (`ModularityTest`) passed |
| Remote CI | Not run (not required for Task 15A acceptance) |

### 16.3 Business Decisions Made by the Project Owner (2026-12-08)

| Decision | Outcome |
|---|---|
| UBD-06 SKU standard | Approved as proposed: `^[A-Z0-9]+(-[A-Z0-9]+)*$`, unique across all products including archived ones, entered or generated |
| UBD-41 minimum product information | Approved as proposed: name and description in Khmer and English, plus an active category, an image, an active SKU, and a USD price on every active SKU |
| UBD-61 allocation and transfer policy | Transfers need no approval; staff with `TRANSFER_REQUEST` or `TRANSFER_RECORD` record them directly |
| BA-A05 sales hold | Approved: `SALES_HOLD_MANAGE` for the Inventory Manager role |
| UBD-45 adjustment approver | Not asked; the design default applies (independent approval with `ADJUSTMENT_APPROVE`, Business Owner role) and remains open for confirmation |

### 16.4 Conflict Reported

The Task 15A brief asked for transfers between inventory locations. The approved design has one active location (FR-INV-001) and transfers between the store, which the platform does not track (SEL-04), and the online allocation (FR-INV-007). Task 15A implements the approved design and does not add multi-location transfers; changing this needs a requirements decision.

### 16.5 Deferred

- CI/CD changes and payment work: deferred by the project owner; existing CI/CD and payment documentation and configuration are unchanged.
- Initial data import and setup (FR-MIG-001 to FR-MIG-008, EP-MIG, `import_batch`, `import_row`).
- S3 media adapter and production storage (deployment).
- Reservations (Milestone 4); archival already checks them.
- Deletion of a draft product without history (allowed by SM-01; no endpoint).
- Dashboard and storefront screens (Task 15B).

### 16.6 Known Limitations

- Proposed technical values used without approval: 10 MB per image (TGT-29), 10,000 pixels a side and 40 megapixels, 24-hour orphan grace, at most 5 options with 100 values, 20 categories and 50 characteristics per product, 200 lines per receipt, 50 SKUs per availability request.
- EP-MED-04 relies on the load balancer not routing `/api/v1/internal` from the internet.
- The local file system adapter is for development only; production cannot store images until the S3 adapter exists.
- Receipt numbers use the Cambodia calendar year (Asia/Phnom_Penh) set in code, not a business setting.
- Search uses PostgreSQL full text (`simple`) and trigram matching; Khmer has no word segmentation, so Khmer search matches whole space-separated words or substrings.
- Query performance with production-like volume was not measured in Task 15A.

## 17. Task 16A — Cart, Checkout, Orders, and Inventory Reservations Backend

Status: **committed (`9c36b4e`).** Backend only: no frontend page, payment processing, CI/CD change, or AWS work. Full evidence and the frontend handoff: [TASK_16A_BACKEND_IMPLEMENTATION_REPORT.md](08-development/TASK_16A_BACKEND_IMPLEMENTATION_REPORT.md).

### 17.1 Delivered

| Area | Delivered |
|---|---|
| Cart | Guest carts (HttpOnly cookie, keyed hash stored) and customer carts; add, change, remove, clear; recheck of purchasability, price, and stock on every view; merge at sign-in; 30-day purge |
| Checkout | Options (delivery when a service area is active, pickup when the location is active); quote without writes; placement with idempotency key, exact total confirmation, name and phone contact, delivery address or saved address, offline payment method |
| Orders | Snapshots of lines, prices, address, and contact; payment record `AWAITING_PAYMENT`; history of order, payment, and reservation lifecycles; customer views of own orders; staff search, detail, history, and confirmation |
| Reservations | All-or-nothing reservation at placement under ordered row locks; release and consumption services for later workflows; reservation list per SKU; ledger check includes reservations |
| Settings and accounts | Service areas, the pickup location, saved customer addresses |
| Messages | Order placed and confirmed emails for registered customers |
| Database | Migrations `V202612081100` to `V202612081140` (DATA_DICTIONARY.md Section 6.3); earlier migrations unchanged |
| API | 26 endpoints: 21 from the catalogue, 5 added (API_SPECIFICATION.md Section 7C) |

### 17.2 Verification (local, 2026-12-08)

| Check | Result |
|---|---|
| `./mvnw -B -ntp verify` (backend) | Exit 0; 293 tests (90 unit, 203 PostgreSQL integration), 0 failures, 0 skipped; `ModularityTest` passed |
| Concurrency | Last unit sold once among eight buyers; crossing two-SKU orders without deadlock or oversell; six duplicate submissions create one order |
| Migrations | Clean install and upgrades from Task 13, Milestone 1, and Task 15A (tests); local development database upgraded in place |
| Runtime | Backend started locally; health `UP`; store and admin endpoints answer as specified |
| Remote CI | Not run (deferred by the project owner) |

### 17.3 Business Decisions Made by the Project Owner (2026-12-08)

| Decision | Outcome |
|---|---|
| UBD-14 Delivery charge | Free delivery for now: USD 0.00 on delivery orders |
| UBD-56 Order confirmation | Staff confirm cash-on-delivery and pay-at-pickup orders (EP-ORD-07) |
| UBD-58 Cart retention and merge | 30 days after the last change; guest cart merged into the account cart at sign-in |
| Checkout contact details | Name and phone number; no email |

### 17.4 Still Open (no value invented)

UBD-13 (service areas: none created), UBD-32 and UBD-33 (pickup location and hours: none created), UBD-25 (guest messaging channel and guest order access), UBD-29 (terms), UBD-63 (estimates), UBD-19 (recording cash collection). Proposed technical values used without approval: 999 units per line, 100 lines per cart, 20 saved addresses, 20 placements and 300 cart changes per 10 minutes per source, 5-second lock timeout.

### 17.5 Pre-existing Defect Found

`scripts/dev.sh backend` does not start with the local profile because `app.media.filesystem-root` defaults to the relative path `../var/media`, which cannot be bound (introduced in Task 15A; tests use another profile). Workaround: `APP_MEDIA_ROOT=$PWD/var/media scripts/dev.sh backend`. Not changed in Task 16A. **Fixed in Task 17A** (Section 18).

### 17.6 Known Limitations

- Guests receive no message and cannot look up an order later (UBD-25).
- Pickup orders show the current pickup location details, not a snapshot.
- The fulfillment state is empty and orders reach no final state until the fulfillment and after-sales modules exist.
- The Business Owner and Administrator reference roles have no order permission; order access needs the Order Manager or Customer Support role.
- Khmer message text is a draft (F-07).
- Performance at production volume was not measured.

### 17.7 Recommended Next Backend Task

Task 16B — the `fulfillment` module and its order transitions:

- Delivery preparation and dispatch, which consumes reservations (CONFIRMED to IN_FULFILLMENT to COMPLETED).
- Pickup readiness, pickup codes, and collection.
- Staff cancellation of an order, which releases reservations.
- Recording of offline payment (EP-ORD-11, once UBD-19 is decided).

The services and events these need (`InventoryReservations.consume` and `release`, `OrderConfirmed`, `OrderQuery`) are in place.

## 18. Task 17A — Order Fulfillment, Delivery, and Pickup Backend

Status: **implemented and verified locally; committed as `2be56bf`.** Backend only: no frontend page, payment gateway, CI/CD change, or AWS work. Full evidence, findings closure matrix, and frontend handoff: [TASK_17A_BACKEND_IMPLEMENTATION_REPORT.md](08-development/TASK_17A_BACKEND_IMPLEMENTATION_REPORT.md).

### 18.1 Delivered

| Area | Delivered |
|---|---|
| Fulfillment | Created at confirmation (idempotent, with a recovery endpoint); queues by method, state, and waiting time; per-line preparation; history; allowed actions |
| Delivery | Delivery parties; assignment and reassignment; dispatch deducting stock once; delivered or failed with reason; reschedule without another deduction; per-party report |
| Pickup | Ready for pickup with an 8-digit encrypted code; customer-only code display; verification with per-order and per-staff limits; staff-bound collection token; collection deducting once; reminders, reviews, no deadline |
| Order lifecycle | CONFIRMED → IN_FULFILLMENT → COMPLETED (only with payment recorded); append-only history with actors |
| Payment | Minimal offline payment record at handover (UBD-19, owner decision) |
| Exceptions | Raise, list, resolve; automatic exception after repeated wrong pickup codes |
| Messages | Payment recorded, out for delivery, delivered, ready for pickup, pickup reminder (never the code) |
| Remediation | `scripts/dev.sh backend` without workaround; immutable pickup location snapshots; placement ordered against catalog changes; guest access documented as blocked |
| Database | Migrations `V202612081200` to `V202612081220`; earlier migrations unchanged |
| API | 27 endpoints: 20 from the catalogue, 7 added (API_SPECIFICATION.md Section 7D) |

### 18.2 Verification (local, 2026-12-08)

| Check | Result |
|---|---|
| `./mvnw -B -ntp verify` (backend) | Exit 0; 322 tests (95 unit, 227 PostgreSQL integration), 0 failures, 0 skipped; `ModularityTest` passed |
| Concurrency | Two dispatches or collections deduct once; release against dispatch exclusive; rollback after partial consumption; concurrent wrong codes all counted; placement waits for uncommitted catalog changes |
| Migrations | Clean install and upgrade from Task 16A (tests); local development database upgraded in place |
| Runtime | `scripts/dev.sh backend` started without workaround, health `UP`; HTTP smoke test of delivery and pickup against a disposable local database passed all workflow checks |
| Remote CI | Not run (deferred by the project owner) |

### 18.3 Business Decisions Made by the Project Owner (2026-12-08)

| Decision | Outcome |
|---|---|
| UBD-19 (minimal) | Staff record the full amount once at handover (PAID); no partial amounts, reconciliation, or refunds; PAYMENT_RECORD granted to Order Manager |
| UBD-25 (interim) | Pickup only for signed-in customers until the guest channel is decided |
| BA-A04 | The first reminder makes a pickup order uncollected |
| BA-A06 | Anyone holding the code may collect; the collector's name is recorded |

### 18.4 Still Open (no value invented)

UBD-25 (guest order access and guest pickup), the rest of UBD-19 (attempt limit, cash handover, reconciliation), failure reason codes, pickup code regeneration or expiry, return to business and to stock, delivery proof. Technical values used: 5 wrong codes per order, 10 per staff member per 10 minutes, 10-minute verification token.

### 18.5 Consequence for Staff Accounts

Order Manager now holds PAYMENT_RECORD, a sensitive permission, so Order Managers must enroll the second factor.

### 18.6 Known Limitations

No cancellation or return; no delivery attempt limit; codes cannot be regenerated; guests cannot track orders or choose pickup; Khmer message drafts need review (F-07); Business Owner and Administrator still have no order permission (F-16A-05); performance at production volume not measured.

### 18.7 Recommended Next Backend Task

Task 18A — order cancellation and expiry (staff and customer requests, reservation release, SM-02 CANCELLED and EXPIRED, fulfillment CANCELLED, pickup code invalidation), followed by returns. `InventoryReservations.release` and the fulfillment state checks are in place.

## 19. Task 18A — Cancellation, Returns, Product Reviews, and Customer Support Backend

Status: **implemented, verified locally, and committed (`b0f389a`).** Backend only: no frontend page, payment gateway, refund, CI/CD change, or AWS work. Full evidence, findings closure matrix, and frontend handoff: [TASK_18A_BACKEND_IMPLEMENTATION_REPORT.md](08-development/TASK_18A_BACKEND_IMPLEMENTATION_REPORT.md).

### 19.1 Delivered

| Area | Delivered |
|---|---|
| Cancellation | Customer requests (no immediate effect); staff decision with reason and revalidation; staff cancellation from three sources; one transaction releasing reservations once, cancelling fulfillment and order, payment NOT_REQUIRED, history, audit, message |
| Failed delivery | Cancellation without automatic restore; recovery in one or more receipts; restore only by inspection |
| Returns | Request, decision (Order Manager), receipt, inspection into sellable and damaged; never more than supplied; no refund |
| Support | Approved contact form (public, throttled) and inquiry handling with notes, reply records, assignment, order link, closing with outcome |
| Reviews | Not implemented (deferred by the owner) |
| Messages | ORDER_CANCELLED in km and en (Khmer draft) |
| Database | Migrations `V202612081300` to `V202612081330`; earlier migrations unchanged |
| API | 24 endpoints: 18 from the catalogue, 6 added (API_SPECIFICATION.md Sections 7E, 7F) |

### 19.2 Verification (local, 2026-12-08)

| Check | Result |
|---|---|
| `./mvnw -B -ntp verify` (backend) | Exit 0; 354 tests (103 unit, 251 PostgreSQL integration), 0 failures, 0 errors, 0 skipped; `ModularityTest` passed (previously 322 at Task 17A) |
| Concurrency | Approval against dispatch exclusive; double approval releases once; double inspection restores once; competing return requests cannot exceed the supplied quantity |
| Migrations | Clean install and upgrade from Task 17A (tests); local development database upgraded in place (4 migrations) |
| Runtime | `scripts/dev.sh backend` started, health `UP`; HTTP smoke test against a disposable local database: 39/39 checks passed |
| Remote CI | Not run (deferred by the project owner) |

### 19.3 Business Decisions Made by the Project Owner (2026-12-08)

| Decision | Outcome |
|---|---|
| Reviews | Deferred: no tables or endpoints (UBD-38, UBD-62 open) |
| Support | Approved contact form only; no customer thread, attachments, priorities, escalation or SLA |
| Paid cancellation | Refused (409 `PAYMENT_RECORDED_REFUND_REQUIRED`) until refunds exist |
| Return decision | RETURN_DECIDE to Order Manager; receipt and inspection by Inventory Manager |

### 19.4 Still Open (no value invented)

UBD-20 (return period), UBD-21 and UBD-44 (refunds), UBD-25 (guest requests), UBD-29 (inquiry retention), UBD-38 and UBD-62 (reviews), approved texts for request, rejection, return and inquiry messages, order expiry rule. Technical values used: contact form 10 per address per hour; text and line limits listed in the report, Section 13.

### 19.5 Consequence for Staff Accounts

Order Manager now also holds RETURN_DECIDE. No role was added to Business Owner or Administrator.

### 19.6 Known Limitations

No refunds, so paid orders cannot be cancelled; only the cancellation message exists; customers see no support thread; no order expiry; one receipt per return; Khmer drafts need review (F-07); Business Owner and Administrator still have no order permission (F-16A-05); performance at production volume not measured; not production ready.

### 19.7 Also in the Working Tree

The Swagger UI blank-page fix (CSP for the documentation paths only, with `DocumentationSecurityIT`) was committed with Task 18A (`b0f389a`).

### 19.8 Recommended Next Backend Task

Task 19A — remaining Milestone 5 backend: order expiry (SM-02 EXPIRED) once a rule is approved, after-sales messages once texts are approved, and the reporting module's first queries; or, if the owner prefers, the AWS deployment of the backend before the screens.

## 20. Task 19A — Reporting, Analytics, Notifications, Scheduled Operations, and Backend Remediation

Status: **implemented and verified locally; committed as `1650636`.** Backend only: no frontend page, payment gateway, refund, CI/CD change or AWS work. Full evidence, metric catalogue, findings closure matrix, frontend handoff and Task 20A checklist: [TASK_19A_BACKEND_IMPLEMENTATION_REPORT.md](08-development/TASK_19A_BACKEND_IMPLEMENTATION_REPORT.md).

### 20.1 Delivered

| Area | Delivered |
|---|---|
| Reporting | Overview (EP-RPT-01); 11 operational reports (EP-RPT-02, four of them owner-approved additions); performance with the previous period (EP-RPT-03); operational sales figures (EP-RPT-04); alerts by permission (EP-RPT-05). Read-only views per owning module, reporting zone Asia/Phnom_Penh, day, week and month grouping |
| Export | CSV for every report (REPORT_EXPORT plus the report permission), Khmer-safe, protected against formula injection, at most 50,000 rows, audited |
| Notifications | Seven after-sales messages and the inquiry acknowledgement (en, draft km); attempt history; claim-safe outcomes across instances; interrupted-attempt handling; log, detail, statistics and bounded resend (EP-NOT-01, EP-NOT-02) |
| Scheduled operations | Every job recorded in `scheduled_job_status`; low-stock monitor (FR-INV-006); job failures raise an alert |
| Remediation | Return period setting (blocked until set); customer attribution of return history; after-sales messages; Swagger fix committed with Task 18A |
| Database | Migrations `V202612081400` to `V202612081500`; earlier migrations unchanged |
| API | 13 endpoints: 7 from the catalogue, 6 added (API_SPECIFICATION.md Section 7G) |

### 20.2 Verification (local, 2026-12-08)

| Check | Result |
|---|---|
| `./mvnw -B -ntp verify` (backend) | Exit 0; 389 tests (115 unit, 274 PostgreSQL integration), 0 failures, 0 errors, 0 skipped; `ModularityTest` passed (previously 354 at Task 18A) |
| Accuracy | Deterministic fixture week with zone boundaries and the half-open end; exact counts, amounts and series |
| Concurrency | Concurrent resends queue once; a stale delivery claim cannot record an outcome; low-stock signals unique per fall |
| Migrations | Clean install and upgrade from Task 18A (tests); local development database upgraded in place (12 migrations) |
| Runtime | `scripts/dev.sh backend --mail` started, health `UP`; HTTP smoke test on a disposable database: 54/54 checks, messages received by Mailpit |
| Performance | Synthetic 200,000 orders in a disposable database: every report under 1 s (slowest: products over 366 days, 857 ms). Indicative only |
| Remote CI | Not run (deferred by the project owner) |

### 20.3 Business Decisions Made by the Project Owner (2026-12-08)

| Decision | Outcome |
|---|---|
| Return period (UBD-20) | Setting `returns.period_days` with no default; returns refused until set; counted from completion. The value stays open |
| Sales report (UBD-59) | Operational figures only, never "revenue", no refund or net figures; REPORT_SALES to Business Owner and Accountant |
| Additional analytics | Product, category, support (REPORT_OPERATIONS) and customer aggregates (REPORT_PERFORMANCE) as documented additions |
| After-sales messages | Added for registered customers, en and draft km, never staff notes or decision texts |
| Export | New REPORT_EXPORT (with the report permission), Business Owner only, always audited |
| Timezone | Asia/Phnom_Penh, configurable; UTC storage |

### 20.4 Still Open (no value invented)

UBD-20 value, UBD-59 (accounting revenue), UBD-21 and UBD-44 (refunds), UBD-25 (guest messages and requests), UBD-29 (retention), UBD-38 and UBD-62 (reviews), the order expiry rule (only for online payment, deferred), the production email provider. Engineering values used: statement timeout 15 s, 366-day range, 50,000 export rows, 5 resends, 3 attempts, low-stock check every 15 minutes.

### 20.5 Consequence for Staff Accounts

Business Owner gains REPORT_SALES and REPORT_EXPORT; Accountant gains REPORT_SALES and therefore needs the second factor. REPORT_SALES is now assignable to custom roles.

### 20.6 Known Limitations

Exports are built in memory up to the row limit, not streamed. Category reports use the current classification. With several instances, the ledger check audited a mismatch once per instance that ran (fixed in Task 20A, Section 21). Khmer message drafts need review (F-07). No metrics export or external alerting. Performance was measured on one machine with synthetic data only. Not production ready.

### 20.7 Also Changed

`OrderQuery.OrderSummary` gained `locale` and `completedAt`. `aftersales` now depends on `configuration`, a recorded deviation from MODULE_DESIGN.md Section 3. Scheduled methods on transactional services moved to small schedule classes.

### 20.8 Recommended Next Step

Task 20A, the backend completion review: role-permission matrix review, the open findings, launch configuration and production-readiness checks, before the manual AWS deployment and the screens (Section 15).

## 21. Task 20A — Backend Integration, Security Verification, and Acceptance

Full evidence: [TASK_20A_BACKEND_ACCEPTANCE_REPORT.md](08-development/TASK_20A_BACKEND_ACCEPTANCE_REPORT.md). Supporting documents: requirements traceability, findings closure, API inventory, role-permission matrix, configuration inventory, deployment readiness checklist (all in `docs/08-development/`), and the AWS deployment handoff ([AWS_DEPLOYMENT_HANDOFF.md](09-deployment/AWS_DEPLOYMENT_HANDOFF.md)).

### 21.1 Verification (local, 2026-12-08)

| Check | Result |
|---|---|
| Baseline `1650636` | Equal to `origin/main`; `./mvnw -B -ntp verify` exit 0, 389 tests; patch exports reproduce the committed trees exactly |
| Final `./mvnw -B -ntp verify` | See the acceptance report for the final count (396 tests before the last added test; 0 failures, 0 errors, 0 skipped) |
| HTTP acceptance | Workflows A to G plus security probes through the real API on a disposable database: 124/124 checks, re-run after all fixes |
| Container | Production image built and started; unsafe or missing settings refused at start; only health exposed; security headers present |
| Backup and restore | Rehearsed on disposable databases: identical table fingerprints, migrations, grants and ledger after restore |
| Scans | Maven dependencies: 0 known advisories (OSV). Container base: 18 Alpine advisories, fixed in the Dockerfile, 0 after |
| Load | Local laptop only, not production capacity: browsing about 3,200 requests/s with p99 37 ms and no errors |

### 21.2 Fixed in Task 20A

One high finding (SR-01, staff account takeover through setup links, email change and reactivation, now behind independent approval), four medium security findings (SR-02 role widening by an approver holding the role, SR-03 throttle race, SR-04 unbounded password hashing, SR-05 audit flooding), two low or informational ones (SR-08, SR-09), duplicate integrity-check runs across instances (F-19A-03), three production fail-safe gaps, the container base image advisories, and the permission locks left after owner decisions. Each fix has a test. No migration was added; no security control or test was removed.

### 21.3 Business Decisions Made by the Project Owner (2026-12-08)

| Decision | Outcome |
|---|---|
| Staff account changes (SR-01) | For staff holding sensitive permissions, setup links, sign-in email changes and reactivation need independent ACCESS_APPROVE approval |
| Permission locks | RETURN_DECIDE, SALES_HOLD_MANAGE and PAYMENT_RECORD assignable through the approved role workflow; TRANSFER_APPROVE kept reserved (UBD-61) |
| Production media storage | The object-storage (S3) adapter is a dependency of the deployment task; not built in Task 20A |
| Omitted requirements | Account closure (FR-ACC-013), staff customer administration (FR-ADM-004) and in-app notifications (FR-NOT-007) deferred |

### 21.4 Still Open (no value or decision invented)

Production email provider and guest messages (UBD-25), guest order tracking (UBD-16), the adjustment approver (UBD-45, design default never confirmed), order access for the Business Owner and Administrator, data migration (FR-MIG, not built and never deferred by the owner), the remaining decisions of Section 8.

### 21.5 Readiness

| Area | Classification |
|---|---|
| Backend development completion | Conditionally ready (owner-deferred items; FR-MIG, FR-STA-005 and part of FR-INV-011 need an owner decision) |
| Local integration acceptance | Ready |
| Manual AWS learning or staging deployment | Conditionally ready (product images need the S3 adapter; email needs UBD-25; proxy and database settings of the deployment checklist) |
| Production deployment | Not ready |
| Frontend integration | Ready, with the dependencies listed in the frontend handoff |

### 21.6 Recommended Next Step

Owner review of Task 20A (done; committed as `2692573`). Then the deployment task: AWS-01 (Section 22).

## 22. AWS-01 — Backend Deployment Preparation, Cloud Storage and Final Remediation

Full evidence: [AWS_01_BACKEND_DEPLOYMENT_PREPARATION_REPORT.md](08-development/AWS_01_BACKEND_DEPLOYMENT_PREPARATION_REPORT.md). Owner guide: [AWS_MANUAL_DEPLOYMENT_GUIDE.md](09-deployment/AWS_MANUAL_DEPLOYMENT_GUIDE.md). **Nothing was provisioned on AWS.**

### 22.1 Delivered

- S3 media adapter (`S3MediaStorage`, AWS SDK v2). The file-system adapter is kept for development.
- SMTP sender for Amazon SES (`SmtpEmailSender`).
- FR-INV-011: an approved reduction blocked by reservations records an INVENTORY order exception for each affected order (migration `V202612081510`, additive).
- AC-ORD-001 crash-point tests.
- Production start-up checks for storage and email.
- Deployment files in `infrastructure/aws/`: Compose file for one EC2 instance, Nginx/HTTPS templates, RDS scripts, IAM policy examples, environment placeholders.
- Images for ARM64 and AMD64.

### 22.2 Verification (local, 2026-12-08)

| Check | Result |
|---|---|
| `./mvnw -B -ntp verify` | 422 tests (119 unit, 303 integration), 0 failures, 0 errors, 0 skipped; 1 min 02 s |
| New tests | S3MediaIT 10 (S3Mock emulator), InventoryExceptionIT 7, OrderPlacementCrashIT 3, SmtpEmailSenderIT 2, upgrade from Task 20A |
| `scripts/dev.sh backend` | Development database upgraded 39 → 40 migrations; ready; public endpoints 200 |
| RDS rehearsal | Provisioning script as a non-superuser on PostgreSQL 18.7; 40 migrations as `commerce_owner`; verification script clean |
| Containers | ARM64 and AMD64 images ready; six unsafe configurations refused; bootstrap in the image; graceful shutdown |
| Nginx, Compose | `nginx -t` OK; routing and proxy trust observed; Compose file valid |
| Scans | OSV: 0 advisories (167 Maven packages; Alpine 3.24.4). gitleaks: nothing in committable files |

### 22.3 Business Decisions Made by the Project Owner (2026-12-08)

| Decision | Outcome |
|---|---|
| Data migration (FR-MIG-001 to 008) | The business starts with an empty database and enters catalog and opening stock by hand. Import, opening-count approval and migration report deferred; FR-MIG-008 met |
| Sensitive-operation configuration (FR-STA-005) | Deferred; the fixed list stays |
| Email provider | Amazon SES approved (rest of UBD-25 still open) |
| EC2 CPU architecture | Not decided; both ARM64 and AMD64 documented |

### 22.4 Readiness

| Area | Classification |
|---|---|
| Backend development completion | Ready (owner-deferred and business-blocked items excepted) |
| Local integration acceptance | Ready (Gate A now passed with conditions) |
| AWS learning deployment preparation | Ready; AWS-07 needs a domain (UBD-37) |
| Actual AWS deployment | Not started |
| Production launch | Not ready |
| Frontend integration | Ready |

### 22.5 Still Open

UBD-25 remainder, UBD-37, NFR-SEC-008, UBD-29, UBD-48, UBD-16, UBD-45, order access for the Business Owner and Administrator, bootstrap operator, SR-06 EXIF stripping, EC2 architecture, SES bounce processing (AWS01-05), and the commercial launch decisions (Section 10).

### 22.6 Recommended Next Step

Owner review of AWS-01. Then the owner performs AWS-02 to AWS-08 with guidance, one phase at a time.

## 23. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-06 | Created in Task 12. |
| 1.1 | 2026-12-07 | Task 13: status, selected versions, deviations, verification results, and limitations (Section 13); next task is Task 14. |
| 1.2 | 2026-12-07 | Tasks 14 and 14.1: Milestone 1 delivered, security controls, deviations, verification results, limitations, open decisions, acceptance status (Section 14); next milestone (Section 15). |
| 1.3 | 2026-12-08 | Task 15A: Milestone 1 accepted for continued development; Milestone 2 backend delivered, verification, owner decisions UBD-06, UBD-41, UBD-61, BA-A05, multi-location transfer conflict, deferrals, limitations (Section 16); next task (Section 15). |
| 1.4 | 2026-12-08 | Task 16A: cart, checkout, orders, and reservations backend delivered, verification, owner decisions UBD-14, UBD-56, UBD-58 and contact details, owner development sequence, pre-existing local start defect, limitations, recommended next task (Sections 15, 17). |
| 1.5 | 2026-12-08 | Task 17A: fulfillment, delivery, and pickup backend delivered, verification, owner decisions UBD-19 (minimal), UBD-25 (interim), BA-A04, BA-A06, local start fixed, limitations, recommended next task (Section 18); Task 16A committed. |
| 1.6 | 2026-12-08 | Task 18A: cancellation, returns, and support backend delivered, verification, owner decisions on reviews, support scope, paid cancellation, and return decisions, limitations, recommended next task (Section 19); Task 17A committed. |
| 1.7 | 2026-12-08 | Task 19A: reporting, analytics, notifications, and scheduled operations backend delivered, verification, owner decisions on the return period, sales figures, additional analytics, after-sales messages, export, and timezone, limitations, next step (Section 20); Task 18A committed. |
| 1.8 | 2026-12-08 | Task 20A: backend verification, security fixes, owner decisions on staff account changes, permission locks, media storage and omitted requirements, readiness (Section 21); Task 19A committed. |
| 1.9 | 2026-12-08 | AWS-01: Section 22 (S3 and SMTP adapters, FR-INV-011, crash-point tests, deployment preparation, owner decisions on FR-MIG, FR-STA-005, SES and EC2 architecture, readiness); Task 20A marked committed. |
