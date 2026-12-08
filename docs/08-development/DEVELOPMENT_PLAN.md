# Development Plan

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | DEV-001 |
| Title | Development Plan, Coding Standards, and Definition of Done |
| Version | 1.6 |
| Status | Draft — Pending Technical Design Review |
| Phase | Technical System Design (Task 12) |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e`; FR-001 v1.1 Section 11.2 (proposed implementation order); NFR-MNT-001 to NFR-MNT-008; NFR-TST-001 to NFR-TST-011 |
| Related documents | [Module Design](../04-system-architecture/MODULE_DESIGN.md), [Testing Strategy](TESTING_STRATEGY.md), [Infrastructure](../09-deployment/INFRASTRUCTURE.md), [Project Status](../PROJECT_STATUS.md) |
| Approval | Not approved. The milestones are an initial proposal; no milestone has been started and no delivery date is set. |

## 2. Approach

- Incremental milestones, each ending with working, tested software on `main` that can be deployed to the test environment.
- Foundational security, audit, idempotency, and approval enforcement come first (Milestone 1), before any sensitive operation exists.
- Inventory integrity is built with its tests in Milestone 2, before orders consume stock in Milestone 4.
- Every capability that depends on an undecided policy is built with the policy as configuration that is empty by default; the operation refuses until the business sets it (NFR-CFG-002). This lets development continue without inventing policy.
- Financial capabilities stay gated: nothing simulates payment success outside test profiles.

Sequence adjustment compared with the brief: staff cancellation of an order (needed for failed deliveries and uncollected pickup reviews in Milestone 4) is delivered in Milestone 4 together with the reservation release it requires; customer cancellation requests and returns remain in Milestone 5. The order confirmation notification is delivered with Milestone 4 on the notification foundation of Milestone 1.

### 2.1 Development Sequence Decided by the Project Owner (2026-12-08)

The project owner decided to complete the whole backend before more frontend work:

1. Complete all backend modules.
2. Complete backend verification.
3. Deploy the backend to AWS manually (the owner is learning manual deployment; no infrastructure as code yet).
4. Build the admin frontend.
5. Build the storefront.
6. Run full-stack verification.

Status of step 2 (2026-12-08): Task 20A verified the whole backend locally and fixed the findings it could without new business decisions (TASK_20A_BACKEND_ACCEPTANCE_REPORT.md). Step 3 needs the object-storage adapter (owner decision: part of the deployment task) and, for customer email, a decision on UBD-25. Account closure (FR-ACC-013, Milestone 3) was deferred by the owner in Task 20A, so the Milestone 3 backend is complete except that requirement.

Payment (online methods, ADR-013) and CI/CD remain deferred by the owner. The milestone contents in Section 4 are unchanged; only their order of work changes. Frontend tasks (15B, the screens of Milestones 3 and 4) wait until step 4.

## 3. Milestone Overview

```mermaid
flowchart LR
    t13["Task 13 Project initialization"] --> m1["M1 Platform foundation"]
    m1 --> m2["M2 Catalog and inventory"]
    m2 --> m3["M3 Customer commerce"]
    m3 --> m4["M4 Orders and fulfillment"]
    m4 --> m5["M5 Commercial operations"]
    m5 --> m6["M6 Financial and launch readiness"]
```

## 4. Milestones

### 4.1 Task 13 — Project Initialization

| Aspect | Content |
|---|---|
| Objective | A buildable, testable skeleton of every container with CI, without business modules |
| Deliverables | Spring Boot 4.2 project (Maven Wrapper, Java 21) with empty module packages, Spring Modulith verification test, problem handler, correlation filter, Actuator health; Flyway configured with an empty baseline; springdoc in local profile; pnpm workspace with `storefront` and `admin` Next.js applications, `tokens` (all 104 tokens), `ui` skeleton with two reference components, `api-client`, `validation`, `config`; next-intl with `km` and `en`; Docker Compose with `postgres` (default), `mail`, and `storage` profiles; `.env.example`; Dockerfiles; GitHub Actions for backend and frontend build and tests, dependency and secret scanning |
| Dependencies | Approval of this technical design or the parts needed to start |
| Requirements | NFR-DEP-001, NFR-DEP-002, NFR-RES-001, NFR-MNT-003, NFR-MNT-004, NFR-TST-001 |
| Database migrations | Baseline only; roles `commerce_owner`, `commerce_app` created by a local initialization script |
| Tests | Context start test against PostgreSQL in Testcontainers; module verification; one component test and one Playwright smoke test per application |
| Acceptance | AC-DEP-001 (reproducible build), AC-DEP-008 (core profile on the development computer), AC-DEP-005 (secret scanning runs) |
| Completion | CI green on `main`; `docker compose up` plus host applications start within TGT-28 limits (proposed); README describes the workflow |
| Business blockers | None |

### 4.2 Milestone 1 — Platform Foundation

| Aspect | Content |
|---|---|
| Objective | Secure identity, authorization, approval, audit, configuration, and localization foundations |
| Deliverables | Modules `shared` (idempotency, money), `audit`, `approval`, `access`, `identity` (customer registration, sign-in, staff sign-in, sessions, throttling, staff second factor behind a setting), `configuration` (settings framework); bootstrap command for the first Business Owner; dashboard shell with sign-in, navigation by permission, staff and role screens (SCR-A-001, SCR-A-002, SCR-A-025, SCR-A-026), approvals (SCR-A-020), audit log (SCR-A-027), settings (SCR-A-028); storefront layout, language switch, sign-in and registration (SCR-S-010, SCR-S-011) |
| Dependencies | Task 13 |
| Requirements | FR-ACC-001, FR-ACC-003, FR-STA-001 to FR-STA-012, FR-ADM-001, FR-ADM-005, FR-ADM-009, FR-LOC-001, FR-LOC-002, FR-LOC-009, NFR-SEC-001 to NFR-SEC-017, NFR-OBS-008 to NFR-OBS-011, NFR-CFG-001 to NFR-CFG-004 |
| Database migrations | Identity, access, approval, audit, configuration, idempotency, event publication, session tables; permission catalogue; approval policy rows; empty setting keys |
| Backend work | Security filter chains, CSRF, session policies, Argon2id, permission evaluation, approval service and constraints, audit hash chain, problem codes |
| Frontend work | Design tokens and the components needed for forms, tables, dialogs, navigation; next-intl message structure; API client with problem mapping |
| Tests | Authorization matrix tests for every administrative endpoint; separation tests; session expiry and revocation tests; audit append-only and chain tests |
| Acceptance | AC-SEC-001 to AC-SEC-004, AC-SEC-007, AC-SEC-008, AC-SEC-010 to AC-SEC-012, AC-SEC-017 (when enabled), AC-SEC-018, AC-AUD-001 to AC-AUD-004, AC-CFG-002, AC-LOC-001, AC-LOC-006 |
| Completion | Definition of Done met; no sensitive operation can execute without an independent approval in any test |
| Business blockers | Recovery and verification channel (UBD-25) for recovery flows; second factor approval (NFR-SEC-008); oversight scope (BA-A02) |

### 4.3 Milestone 2 — Catalog and Inventory

| Aspect | Content |
|---|---|
| Objective | Maintain the bilingual catalog and an exact, audited online inventory with receiving, transfers, counts, adjustments, and initial setup |
| Deliverables | Modules `catalog`, `inventory`, `setup`; screens SCR-A-003 to SCR-A-011, SCR-A-029; media upload with storage adapters |
| Dependencies | Milestone 1 (approval, audit, permissions) |
| Requirements | FR-CAT-001 to FR-CAT-011, FR-INV-001 to FR-INV-014, FR-INV-024, FR-SUP-001 to FR-SUP-005, FR-MIG-001 to FR-MIG-008, FR-LOC-003, FR-LOC-006, FR-LOC-010 |
| Database migrations | Catalog, inventory, receiving, counts, adjustments, sales hold, import tables; ledger grants |
| Backend work | Ledger-writing balance service with conditional updates and locks; adjustment and transfer executors; import validation and application; ledger check; search indexes |
| Frontend work | Product editor with Khmer and English fields, SKU matrix, image upload; inventory screens with sellable, reserved, available shown separately |
| Tests | PostgreSQL concurrency tests for adjustments and transfers; ledger agreement tests; receipt once-only; import approval and re-import |
| Acceptance | AC-CAT-001, AC-CAT-003 to AC-CAT-005, AC-INV-005 to AC-INV-009, AC-INV-011, AC-INV-013 to AC-INV-015, AC-RCV-001 to AC-RCV-003, AC-MIG-001 to AC-MIG-005, AC-SEC-020; AC-INV-010 and AC-CAT-002 when the decisions exist |
| Completion | Definition of Done; ledger check reports zero differences after the full test suite (AC-INV-011) |
| Business blockers | UBD-06 (SKU standard), UBD-41 (minimum information), UBD-45 (adjustment approver), UBD-61 (allocation and transfer policy), BA-A05 (sales hold). UBD-06, UBD-41, UBD-61 (no approval for transfers), and BA-A05 decided by the project owner on 2026-12-08; UBD-45 open (design default applied) |
| Status (2026-12-08) | Split into Task 15A (backend: `catalog` and `inventory` modules, migrations, media with a development file system adapter, tests; implemented and verified locally, see TASK_15A_BACKEND_IMPLEMENTATION_REPORT.md) and Task 15B (screens; not started). Not yet done: `setup` module and import (FR-MIG), S3 storage adapter, SCR-A-003 to SCR-A-011 and SCR-A-029 |

### 4.4 Milestone 3 — Customer Commerce

| Aspect | Content |
|---|---|
| Objective | The Khmer-first storefront for browsing, search, product details, accounts, cart, and checkout up to the review step |
| Deliverables | Screens SCR-S-001 to SCR-S-007, SCR-S-012 to SCR-S-014, SCR-S-021 to SCR-S-023; modules `cart`, catalog public reads, customer profile and addresses, service areas and pickup location configuration; checkout options and quote endpoints |
| Dependencies | Milestone 2 |
| Requirements | FR-STO-001 to FR-STO-005, FR-STO-007, FR-CHK-001 to FR-CHK-016, FR-ACC-004 to FR-ACC-006, FR-ACC-013, FR-LOC-004, FR-LOC-005, FR-LOC-008, FR-SPT-002, NFR-PER-003, NFR-ACC-001 to NFR-ACC-013 |
| Database migrations | Cart, address, service area, pickup location tables |
| Backend work | Public catalog API with caching headers; availability endpoint; cart recheck; quote calculation with policy gates |
| Frontend work | Server-rendered catalog with SEO metadata and `hreflang`; Khmer typography; cart; checkout steps; accessibility checks |
| Tests | Component tests with axe; Playwright journeys in both languages on mobile viewport; performance budget checks for page weight (TGT-09, proposed) |
| Acceptance | AC-CAT-006, AC-CAT-007, AC-INV-004, AC-CHK-005, AC-CHK-006, AC-CHK-008 (when decided), AC-LOC-001 to AC-LOC-004, AC-LOC-008, AC-ACC-001 to AC-ACC-006, AC-PRV-004 |
| Completion | Definition of Done; storefront passes automated accessibility checks on critical pages (manual assessment remains for launch) |
| Business blockers | UBD-13 (service area), UBD-14 (delivery pricing), UBD-31 (categories), UBD-54 (price display), UBD-58 (cart retention and merge), UBD-37 (name and domain) |
| Status (2026-12-08) | Backend implemented and verified locally in Task 16A: `cart` module, customer addresses, service areas and pickup location configuration, checkout options and quote. UBD-14 decided (free delivery for now) and UBD-58 decided (30 days, merge at sign-in) on 2026-12-08. Screens not started (owner sequence, Section 2.1) |

### 4.5 Milestone 4 — Orders and Fulfillment

| Aspect | Content |
|---|---|
| Objective | Atomic order placement with reservations, order administration, delivery, pickup, and fulfillment exceptions |
| Deliverables | Module `ordering` and `fulfillment`; guest order access; staff cancellation; order confirmation notification; screens SCR-S-008, SCR-S-009, SCR-S-015 to SCR-S-017, SCR-A-012 to SCR-A-016 |
| Dependencies | Milestone 3 |
| Requirements | FR-CHK-017 to FR-CHK-019, FR-ORD-001 to FR-ORD-012, FR-INV-015 to FR-INV-018, FR-INV-020 to FR-INV-022, FR-DLV-001 to FR-DLV-012, FR-DLV-014, FR-PUP-001 to FR-PUP-012, FR-ACC-007 to FR-ACC-012, FR-STO-006, FR-NOT-001 |
| Database migrations | Order, fulfillment, delivery, pickup tables; reporting views for queues |
| Backend work | Placement transaction; idempotency; lock order; dispatch and collection; pickup code encryption and lookup; guest verification (with the development channel adapter) |
| Frontend work | Review and placement with idempotency key; order tracking with separate status panels; guest verification; delivery and pickup queues; pickup verification at the counter |
| Tests | Overselling contention test (AC-INV-002); crash-point test (AC-ORD-001); duplicate submission; concurrent dispatch and collection; cancellation race; guest verification limits; pickup code guessing limits |
| Acceptance | AC-ORD-001 to AC-ORD-010, AC-INV-001 to AC-INV-003, AC-INV-012, AC-INV-016, AC-CHK-001 to AC-CHK-004, AC-CHK-007, AC-CHK-009, AC-CHK-010 (when decided), AC-DLV-001 to AC-DLV-009, AC-PUP-001 to AC-PUP-008, AC-SEC-009, AC-SEC-014 to AC-SEC-016, AC-NOT-001, AC-LOC-005 |
| Completion | Definition of Done; all critical integrity tests of Testing Strategy Section 4 green |
| Business blockers | UBD-11 and UBD-19 (which payment methods are offered and how cash is recorded), UBD-56 (confirmation rule), UBD-25 (guest channel), UBD-32 and UBD-33 (pickup location and hours), UBD-63 (estimates), UBD-19 (rescheduling limit), BA-A04, BA-A06 |
| Status (2026-12-08) | Task 16A implemented and verified locally: the `ordering` module (placement, snapshots, idempotency, lock order, customer and staff views, staff confirmation), inventory reservations (create, consume, release), and order messages for customers. UBD-56 decided (staff confirm) on 2026-12-08. Not yet done: `fulfillment` (delivery, pickup, pickup codes), staff cancellation, offline payment recording (UBD-19), order exceptions, guest order access (UBD-25), and all screens. See TASK_16A_BACKEND_IMPLEMENTATION_REPORT.md |
| Status (2026-12-08, Task 17A) | Task 17A implemented and verified locally: the `fulfillment` module (preparation, delivery parties, assignment, dispatch with stock deduction, delivery outcome and reschedule, pickup readiness, pickup codes, verification and collection, uncollected follow-up), order completion, the minimal offline payment record (UBD-19), and order exceptions. BA-A04 and BA-A06 decided, guest pickup restricted pending UBD-25, on 2026-12-08. Not yet done: cancellation and expiry, returns, guest order access (UBD-25), delivery attempt limit (UBD-19), and all screens. See TASK_17A_BACKEND_IMPLEMENTATION_REPORT.md |

### 4.6 Milestone 5 — Commercial Operations

| Aspect | Content |
|---|---|
| Objective | Customer cancellation requests, returns and inspection, support, notifications, reports, oversight arrangement |
| Deliverables | Modules `aftersales` (customer requests, returns), `support`, `notification` (full), `reporting`; screens SCR-S-018 to SCR-S-020, SCR-A-017 to SCR-A-019, SCR-A-021 to SCR-A-024 |
| Dependencies | Milestone 4 |
| Requirements | FR-RET-001 to FR-RET-012, FR-SPT-001, FR-SPT-003, FR-NOT-002 to FR-NOT-013, FR-ADM-002 to FR-ADM-004, FR-ADM-006, FR-ADM-008, FR-ADM-010, FR-ADM-011, FR-STA-008 |
| Database migrations | After-sales, support, notification tables; reporting views |
| Backend work | Cancellation request decisions; return lifecycle; returned goods inspection; outbox listeners; notification templates in Khmer and English; report queries with timeouts |
| Frontend work | Request forms, notification centre, staff queues, reports |
| Tests | Inspection never restores stock early; notification failure isolation; report isolation under load (AC-RPT-004) |
| Acceptance | AC-CAN-001 to AC-CAN-005, AC-RET-001 to AC-RET-005, AC-SPT-001 to AC-SPT-003, AC-NOT-002 to AC-NOT-005, AC-RPT-001, AC-RPT-002, AC-RPT-004, AC-RPT-005, AC-PRV-001 to AC-PRV-003, AC-SEC-013, AC-AVL-002, AC-AVL-003 |
| Completion | Definition of Done |
| Business blockers | UBD-20 (returns), UBD-25 (external notifications), UBD-27 (return decision role), UBD-29 (retention), BA-A02 (oversight) |
| Status (2026-12-08, Task 18A) | Task 18A implemented and verified locally (backend only): `aftersales` (customer and staff cancellation, failed-delivery recovery, returns, receipt and inspection) and `support` (contact form, inquiry handling), and the ORDER_CANCELLED message. Owner decisions 2026-12-08: reviews deferred, contact form only, no paid cancellation until refunds exist, RETURN_DECIDE to Order Manager (an interim role decision; UBD-27 itself stays open). Not yet done: frontend screens, other after-sales messages (no approved texts), reporting, order expiry, guest requests (UBD-25), return period (UBD-20). |
| Status (2026-12-08, Task 19A) | Task 19A implemented and verified locally (backend only, committed `1650636`): `reporting` (overview, 11 operational reports, performance, operational sales figures, alerts, CSV export with REPORT_EXPORT), after-sales and inquiry messages, notification attempt history and administration (EP-NOT-01, EP-NOT-02), recorded scheduled jobs and a low-stock monitor, and the return period setting. Owner decisions 2026-12-08: return period blocked until set, operational sales only, additional analytics, after-sales messages, REPORT_EXPORT, Asia/Phnom_Penh. Remaining in Milestone 5: reviews (deferred), guest requests (UBD-25), staff customer administration (FR-ADM-004) and in-app notifications (FR-NOT-007), both deferred by the owner in Task 20A, screens. See TASK_19A_BACKEND_IMPLEMENTATION_REPORT.md |

### 4.7 Milestone 6 — Financial and Launch Readiness

| Aspect | Content |
|---|---|
| Objective | Payment, currency, refunds, reconciliation, tax and invoicing after the business decisions; operational readiness; production deployment; business acceptance |
| Deliverables | Module `payment` with the selected provider adapter; refunds through approval (three people); exchange rates and KHR display; reconciliation; tax and invoice documents as required; production infrastructure; runbooks; restoration test; security review and penetration test; accessibility assessment |
| Dependencies | Milestone 5 and the financial decisions UBD-07 to UBD-11, UBD-21 to UBD-23, UBD-46, UBD-57, UBD-59 |
| Requirements | FR-PAY-001 to FR-PAY-029, FR-ADM-007, FR-LOC-007, FR-RET-006, NFR-REC-001 to NFR-REC-011, NFR-DEP-003 to NFR-DEP-008 |
| Database migrations | Financial tables designed at that time (ERD Section 12 candidates) |
| Tests | Provider sandbox tests, idempotent callbacks, late payment (AC-INV-018), refund separation, restoration test (AC-REC-001), performance tests (AC-PER-001 to AC-PER-005) |
| Acceptance | AC-PAY-001 to AC-PAY-012, AC-INV-017, AC-INV-018, AC-CAN-006, AC-PUP-007, AC-RPT-003, AC-LOC-007, AC-REC-001 to AC-REC-005, AC-DEP-001 to AC-DEP-008, AC-LCH-001 to AC-LCH-010 |
| Completion | Business Owner's launch approval (AC-LCH-001) |
| Business blockers | All launch blockers in [Project Status](../PROJECT_STATUS.md) Section 7 |

## 5. Coding Standards

### 5.1 Java

| Topic | Standard |
|---|---|
| Style | Google Java Style enforced by a formatter plugin in the build; no wildcard imports |
| Language | Java 21 features where clearer: records for DTOs and value objects, sealed interfaces for result types, pattern matching; no preview features |
| Nullness | No `null` returns from public module APIs; `Optional` for optional results; validation annotations on inputs |
| Entities | JPA entities package-private inside the module; no entity leaves its module or reaches a controller |
| Transactions | `@Transactional` only on application services (Architecture Section 10.2); public module write APIs use propagation MANDATORY |
| Money and time | `Money` and `Instant`; never `double`, `float`, or `LocalDateTime` for instants |
| Exceptions | Typed exceptions from `shared`; no catching of `Exception` except at the global handler and job boundaries |
| Logging | SLF4J with structured key-value arguments; no personal data or secrets; one log line per failure, at the boundary that handles it |
| Tests | Given-when-then naming; AssertJ assertions; no mocking of the database for persistence logic |

### 5.2 TypeScript and React

| Topic | Standard |
|---|---|
| Compiler | `strict` mode, `noUncheckedIndexedAccess`; no `any` without a comment explaining why |
| Components | Function components; PascalCase file per component; server components by default, `"use client"` only where interaction needs it |
| Styling | Tailwind classes using token-based theme values only; no raw colour or spacing values outside `packages/tokens` |
| Data | All backend calls through `packages/api-client`; no direct `fetch` to the backend elsewhere |
| Forms | React Hook Form with Zod schemas from `packages/validation` |
| Text | No hard-coded user-facing text; next-intl messages in both locales |
| Accessibility | Radix primitives for interactive patterns; every input labelled; lint rules for accessibility enabled |
| Security | No `dangerouslySetInnerHTML` with untrusted content; no secrets in `NEXT_PUBLIC_` variables; no sensitive data in browser storage |

### 5.3 API, Database, and Package Naming

Defined in [Module Design](../04-system-architecture/MODULE_DESIGN.md) Section 6.5 and [API Specification](../07-api/API_SPECIFICATION.md) Section 3.

### 5.4 Error Handling and Logging

- Backend: typed exceptions mapped to RFC 9457 problems with stable codes; unexpected exceptions logged once with the correlation identifier.
- Logs are JSON (Logback with a JSON encoder) containing timestamp, level, logger, message, correlation identifier, principal type and identifier (not names), module, and outcome.
- Frontend: error boundaries per route; problem codes mapped to localized messages; client errors reported to the backend logging endpoint only after Milestone 5 if needed, without personal data.

### 5.5 Configuration

- Technical configuration in `application.yml` with environment variable overrides; no secret values in the repository; `.env.example` lists every variable with a description and no real values.
- Business configuration only in `business_setting` through the dashboard (NFR-CFG-004).
- Profiles: `local`, `test`, `production`; development adapters only in `local` and `test`; the application fails start-up if a development adapter is active with `production`.

### 5.6 Dependency Management

- Backend: Spring Boot dependency management; explicit versions only for libraries Spring Boot does not manage; Maven Enforcer bans duplicate and snapshot dependencies.
- Frontend: exact versions with a committed `pnpm-lock.yaml`; `pnpm audit` and Dependabot.
- A new dependency needs a reason in the pull request description (licence, maintenance, size, alternative considered).

### 5.7 Git Workflow and Commits

| Topic | Standard |
|---|---|
| Branching | Trunk-based: short-lived branches from `main`, merged by pull request; `main` always deployable to the test environment |
| Branch names | `feature/<milestone>-<short-name>`, `fix/<short-name>`, `docs/<short-name>` |
| Commits | Conventional Commits (`feat(inventory): …`, `fix(ordering): …`, `docs: …`), imperative mood, referencing requirement identifiers in the body where relevant |
| Pull requests | Description with requirement and acceptance criterion identifiers, test evidence, migration notes, and screenshots for UI changes |
| Protection | `main` protected: CI must pass; at least one review once a second developer exists; no force pushes |
| Releases | Tags `vMAJOR.MINOR.PATCH`; release notes generated from commits |

### 5.8 Code Review

Reviewers check: requirement traceability; authorization on every new endpoint; validation on both sides; transaction boundaries and lock order; migration backward compatibility; tests at the right level; no secrets or personal data in logs; localization of new text; accessibility of new UI.

### 5.9 Documentation Updates

A pull request that changes a contract, table, workflow, or decision updates the affected Task 12 document in the same pull request (NFR-MNT-007). A changed decision is recorded as a new ADR. Requirement documents are changed only with authorization, as before.

## 6. Definition of Done

A change is done only when every applicable item holds:

| # | Criterion |
|---|---|
| 1 | Working implementation merged to `main` and deployed to the test environment |
| 2 | Traceability: pull request lists the FR, NFR, and AC identifiers it implements |
| 3 | Authorization enforced on the backend for every new endpoint and object; authorization tests added |
| 4 | Validation on the backend; matching frontend validation for forms |
| 5 | Automated tests at the levels in the Testing Strategy, all passing in CI, including PostgreSQL integration tests for data changes |
| 6 | Database migrations run from empty and from the previous release in CI; Data Dictionary updated |
| 7 | Errors return problem responses with stable codes; no stack traces exposed |
| 8 | Accessibility: automated checks pass; keyboard operation verified for new UI |
| 9 | Localization: all new storefront text in Khmer and English (Khmer marked for linguistic review where not yet reviewed); dashboard text externalized |
| 10 | Security checks: static analysis, dependency scan, and secret scan without new high or critical findings |
| 11 | No secrets, credentials, or personal data in code, logs, or fixtures |
| 12 | No placeholder production behaviour: no simulated payment, stub provider, or hard-coded policy value reachable in the production profile |
| 13 | No unresolved critical or high defects in the change |
| 14 | Documentation updated where contracts, data, workflows, or decisions changed |

## 7. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-06 | Initial development plan for Task 12. Not approved. |
| 1.1 | 2026-12-08 | Task 15A: Milestone 2 status and business decisions (Section 4.3). Not approved. |
| 1.2 | 2026-12-08 | Task 16A: owner development sequence (Section 2.1); Milestone 3 and 4 backend status (Sections 4.4, 4.5). Not approved. |
| 1.3 | 2026-12-08 | Task 17A: Milestone 4 backend status (Section 4.5). Not approved. |
| 1.4 | 2026-12-08 | Task 18A: Milestone 5 backend status (Section 4.6). Not approved. |
| 1.5 | 2026-12-08 | Task 19A: Milestone 5 backend status (Section 4.6). Not approved. |
| 1.6 | 2026-12-08 | Task 20A: status of step 2 (Section 2.1), Milestone 5 remaining items, correction of the UBD-27 wording (Section 4.6). Not approved. |
