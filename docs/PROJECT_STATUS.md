# Project Status

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | PS-001 |
| Title | Project Status |
| Version | 1.1 |
| Status | Draft — Pending Project Owner Review |
| Date | 2026-12-07 |
| Source baseline | Commit `ffe6a1a` on `main`, plus the uncommitted Task 13 changes under review |
| Approval | Not approved. No document in the repository has formal Business Owner approval. |

## 2. Summary

The documentation baseline for the first commercial release is complete up to technical system design. Task 13 created the development foundation: the backend and frontend projects, local PostgreSQL, the baseline migrations, test infrastructure, container images, and CI workflows (Section 13). **No business feature is implemented**: there is no sign-in, catalog, inventory, cart, checkout, order, payment, or delivery logic.

## 3. Phases

| Phase | Task | Documents | Status |
|---|---|---|---|
| Business analysis | Tasks 01 to 06 | BA-001 v1.2, BA-002 to BA-005 v1.1 | Consolidated planning baseline; pending formal business approval |
| Requirements engineering | Tasks 07 to 10 | SRS-001, FR-001, NFR-001 v1.1; UC-001, AC-001 v1.0 | Draft; conditionally accepted for design |
| Product and UX/UI design | Task 11 | PD-001 to PD-006 v1.0 | Draft; conditionally accepted for technical design |
| Technical system design | Task 12 | SA-001 to SA-005, ADR-001 to ADR-013, DB-001 to DB-004, WF-001, API-001, DEV-001, DEV-002, OPS-001, PS-001 | Draft; pending technical design review |
| Project initialization | Task 13 | Code repository structure, CI (Section 13) | Complete locally; pending human review; not committed |
| Implementation | Milestones 1 to 6 | Application | Not started |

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
| Mandatory staff second factor (NFR-SEC-008) | SA-003 Section 3.6 | Milestone 1 completion |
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
| Decisions blocking requirements or implementation | UBD-14, UBD-15, UBD-25, UBD-34, UBD-35, UBD-53, UBD-54, UBD-56, UBD-58 | Delivery charge, unpaid reservation period, notification channel and guest verification, sizing, budget, price display, confirmation rule, cart retention |
| Decisions blocking commercial launch | UBD-03, UBD-06, UBD-12, UBD-13, UBD-19, UBD-20, UBD-27, UBD-28, UBD-29, UBD-31, UBD-32, UBD-33, UBD-36, UBD-37, UBD-41, UBD-43, UBD-44, UBD-45, UBD-47, UBD-48, UBD-50, UBD-52, UBD-61, UBD-63 | Configuration values and operations before launch |
| Proposed amendments to business documents | BA-A01 to BA-A07 | Approval priority, oversight scope, closed-account email reuse, uncollected trigger, sales hold, collection by another person, stakeholder list |
| Formal approval | Business Owner approval of BA-001 to BA-005 and later documents | Launch (AC-LCH-001) |

The grouping is that of SRS-001 Section 29.3.

## 9. Implementation Milestones

| Milestone | Scope | Status |
|---|---|---|
| Task 13 | Project initialization and development foundation | Complete locally; pending review |
| Milestone 1 | Platform foundation: identity, staff, roles, approval, audit, configuration, localization | Not started |
| Milestone 2 | Catalog and inventory, receiving, counts, adjustments, initial setup | Not started |
| Milestone 3 | Storefront, search, accounts, cart, checkout up to review | Not started |
| Milestone 4 | Order placement, reservations, delivery, pickup, guest access | Not started |
| Milestone 5 | Cancellation requests, returns, support, notifications, reports | Not started |
| Milestone 6 | Payment and currency, refunds, launch readiness | Not started; blocked by financial decisions |

## 10. Commercial Launch Blockers

1. Formal Business Owner approval of the baseline (SRS-001 Section 29.3).
2. The 11 deferred financial decisions and their implementation in Milestone 6.
3. The 9 decisions that block requirements or implementation (Section 8).
4. The 24 decisions that block commercial launch (Section 8).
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
| 5 | Inventory discrepancy sales restriction | FR-INV-024 is proposed (Should Have) pending BA-A05 | Business Owner decision on BA-A05 | Built in Milestone 2 behind `SALES_HOLD_MANAGE`, granted to no role until approved |
| 6 | Guest verification channel | UBD-25 partially resolved; channel not selected | Business decision on channels and provider | Built with a development adapter in Milestone 4; launch blocker |
| 7 | Account lifecycle policy | Closure exists (FR-ACC-013); reuse of a closed account's email is undecided (BA-A03, NFR-PRV-006) | Business Owner decision with legal input | Email stays reserved after closure until decided |
| 8 | Engineering target approval | All 33 targets are "Proposed — not approved" | Technical lead and security owner review; Business Owner for business-facing targets | Used as test targets without claiming approval |

## 12. Progress Tracking Approach

- One GitHub milestone per implementation milestone, with issues per deliverable that list the FR, NFR, and AC identifiers they implement.
- A pull request closes issues only when the Definition of Done (DEV-001 Section 6) holds.
- This document is updated at the end of each task or milestone: milestone status, decisions received, blockers removed, and the AC test report summary from CI.
- Business decisions are recorded when the Business Owner makes them, with the date and the configuration or document change they cause.

## 13. Task 13 — Project Initialization and Development Foundation

Status: **complete locally, pending human review.** The changes are not committed or pushed. Remote CI has not run yet: the workflows were validated locally with actionlint only.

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

## 14. Next Task

**Task 14 — Milestone 1, Platform Foundation**: identity, staff accounts, roles and permissions, approval, audit, configuration, and localization (DEV-001 Section 4.2). It starts after the human review of Task 13.

## 15. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-06 | Created in Task 12. |
| 1.1 | 2026-12-07 | Task 13: status, selected versions, deviations, verification results, and limitations (Section 13); next task is Task 14. |
