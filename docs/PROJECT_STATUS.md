# Project Status

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | PS-001 |
| Title | Project Status |
| Version | 1.0 |
| Status | Draft — Pending Project Owner Review |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e` on `main` |
| Approval | Not approved. No document in the repository has formal Business Owner approval. |

## 2. Summary

The documentation baseline for the first commercial release is complete up to technical system design. **The application is not implemented**: no backend, frontend, database, infrastructure, or CI code exists. Task 13 begins actual coding.

## 3. Phases

| Phase | Task | Documents | Status |
|---|---|---|---|
| Business analysis | Tasks 01 to 06 | BA-001 v1.2, BA-002 to BA-005 v1.1 | Consolidated planning baseline; pending formal business approval |
| Requirements engineering | Tasks 07 to 10 | SRS-001, FR-001, NFR-001 v1.1; UC-001, AC-001 v1.0 | Draft; conditionally accepted for design |
| Product and UX/UI design | Task 11 | PD-001 to PD-006 v1.0 | Draft; conditionally accepted for technical design |
| Technical system design | Task 12 (current) | SA-001 to SA-005, ADR-001 to ADR-013, DB-001 to DB-004, WF-001, API-001, DEV-001, DEV-002, OPS-001, PS-001 | Draft; pending technical design review |
| Project initialization | Task 13 (next) | Code repository structure, CI | Not started |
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
| Java 21 versus Java 25 LTS | ADR-002 | Task 13 |
| S3-compatible emulator for local development | OPS-001 Section 2.2 | Task 13 |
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
| Task 13 | Project initialization and development foundation | Not started |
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

## 13. Next Task

**Task 13 — Project Initialization and Development Foundation.** It creates the backend and frontend projects, the shared UI foundation, Docker Compose, Flyway configuration, environment configuration, API documentation set-up, health checks, test infrastructure, and the CI foundation, as defined in DEV-001 Section 4.1. Task 13 begins actual application implementation; it implements no complete business module.

## 14. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-06 | Created in Task 12. |
