# System Architecture

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | SA-001 |
| Title | System Architecture |
| Version | 1.0 |
| Status | Draft — Pending Technical Design Review |
| Phase | Technical System Design (Task 12) |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e` on `main`: BA-001 v1.2; BA-002 to BA-005 v1.1; SRS-001, FR-001, NFR-001 v1.1; UC-001, AC-001 v1.0; PD-001 to PD-006 v1.0 |
| Related documents | [Module Design](MODULE_DESIGN.md), [Security Architecture](SECURITY_ARCHITECTURE.md), [Integration Design](INTEGRATION_DESIGN.md), [Architecture Decision Records](ADR/), [Database Design](../05-database/DATABASE_DESIGN.md), [Infrastructure](../09-deployment/INFRASTRUCTURE.md) |
| Approval | Not approved. Decisions marked Selected are technical selections awaiting project owner review. The business baseline they rest on is conditionally accepted for technical design; formal Business Owner approval is pending. |

### 1.1 Decision Status Used in Task 12 Documents

| Status | Meaning |
|---|---|
| Selected | Technical decision made in this design. Implementation proceeds on it unless the project owner's review changes it. |
| Proposed | Technical decision that needs the project owner's explicit review before it is relied on, usually because it has cost or operational consequences. |
| Conditional | Design that is complete but switched on only when a named business decision is made (for example a policy value). Until then the system refuses the dependent operation. |
| Deferred | Only a boundary is designed. The capability is not built until the business decisions listed with it are made. |

## 2. Purpose and Scope

This document fixes the architecture of the first commercial release: the system context, the deployable containers, the backend structure, the frontend structure, the technology stack with versions, and the communication and trust boundaries. It does not contain application code, build files, or infrastructure definitions; Task 13 creates those.

The architecture serves the Release 1 scope of FR-001 (220 functional requirements, of which the Release 2 items FR-CAT-012, FR-CAT-013, FR-SUP-006, and FR-DLV-013 are out of scope) under the quality requirements of NFR-001 (187 requirements, 33 proposed engineering targets).

## 3. Architecture Drivers

| Driver | Source | Consequence for the architecture |
|---|---|---|
| Inventory correctness under contention | NFR-INT-001 to NFR-INT-007, FR-INV-015 to FR-INV-023, OP-01, OP-02 | One transactional database is the source of truth; stock changes and order changes commit together |
| Atomic order placement | NFR-REL-001, FR-CHK-015, FR-CHK-017 | Placement is one local database transaction; no distributed transaction |
| Separation of duties | FR-STA-007, NFR-SEC-017, OP-09 | Approval enforced in the backend and in database constraints, not in the user interface |
| Small team, small business | BA-003 (small staff), UBD-35, UBD-48 | Few deployable units, managed services, no message broker or service mesh |
| Two audiences | PD-003 (storefront, dashboard) | Separate storefront and dashboard applications sharing one design system |
| Khmer default, English available | FR-LOC-001, FR-LOC-002, NFR-LOC-001 | Locale-prefixed routes, server rendering of public pages, Khmer font loading |
| Mobile and slow networks | NFR-PER-003, TGT-08, TGT-09 | Server-rendered storefront, optimized images, small client bundles |
| Unresolved payment and currency policy | UBD-07 to UBD-11, UBD-21 to UBD-23, UBD-57, UBD-59 | Payment is a deferred module boundary; nothing simulates payment success in production |
| Resource-conscious development | NFR-RES-001, TGT-28 | Applications run on the host; only PostgreSQL is required in containers |

## 4. Architecture Style

**Selected: modular monolith** ([ADR-001](ADR/ADR-001-modular-monolith.md)). One Spring Boot backend application contains 16 business modules with enforced boundaries. Two Next.js applications provide the storefront and the dashboard.

| Criterion | Modular monolith | Microservices |
|---|---|---|
| Business scope | One retailer, one location, one catalog; fits one application | Built for many teams and independent domains |
| Development complexity | One codebase, one build, one database schema | Service contracts, versioning, distributed debugging |
| Transaction consistency | Order, reservation, and history commit in one database transaction | Requires sagas and compensation for OP-01, which NFR-REL-001 forbids leaving partial |
| Operational cost | One backend service and one database | Many services, a broker, service discovery, per-service monitoring |
| Deployment complexity | One backend artifact | Coordinated releases across services |
| Team maintainability | Suits a small team (UBD-48 open) | Needs platform engineering capacity the business does not have |
| Future scalability | Stateless instances scale horizontally behind a load balancer; modules can be extracted later along their boundaries | Scales per service, which is not needed at the hypothetical volumes of TGT-11 |

Microservices are rejected for Release 1. A module is extracted later only if measurement shows a need; the boundaries in [Module Design](MODULE_DESIGN.md) make that possible without a rewrite.

## 5. System Context

```mermaid
flowchart TB
    customer["Customer — visitor, guest, or registered (Khmer or English)"]
    staff["Staff — Business Owner, Administrator, Order, Inventory, Support, Store Staff"]
    platform["E-commerce Platform"]
    storage["Object storage (product images)"]
    notify["External notification provider — not selected (UBD-25)"]
    payment["Payment provider — not selected (UBD-11)"]
    rates["Exchange rate source — not selected (UBD-07)"]
    delivery["Delivery parties — own staff and third parties; no integration in Release 1"]
    customer -->|"browse, order, track (HTTPS)"| platform
    staff -->|"operate the business (HTTPS)"| platform
    platform -->|"store and read images"| storage
    platform -.->|"send messages (conditional)"| notify
    platform -.->|"deferred boundary"| payment
    platform -.->|"deferred boundary"| rates
    staff -->|"assign manually, record outcomes"| delivery
```

Dashed lines are boundaries without a selected provider. Delivery parties do not use the platform in Release 1; staff record assignments and outcomes on their behalf (FR-DLV-003, FR-DLV-007). The delivery provider integration FR-DLV-013 is Release 2.

## 6. Containers

```mermaid
flowchart TB
    subgraph internet["Public internet"]
        browser["Browser (mobile first)"]
    end
    subgraph edge["Edge — TLS termination, caching, rate limiting"]
        cdn["CDN and web application firewall"]
        lb["Load balancer with host and path routing"]
    end
    subgraph app["Private application network"]
        store["Storefront — Next.js (www host)"]
        admin["Dashboard — Next.js (admin host)"]
        api["Backend — Spring Boot modular monolith"]
    end
    subgraph data["Private data network"]
        db[("PostgreSQL 18 — system of record")]
        s3[("Object storage — private bucket")]
    end
    browser --> cdn
    cdn --> lb
    lb -->|"www host, page paths"| store
    lb -->|"admin host, page paths"| admin
    lb -->|"both hosts, /api paths"| api
    store -->|"server-side REST over private network"| api
    admin -->|"server-side REST over private network"| api
    api -->|"JDBC over TLS"| db
    api -->|"S3 API over TLS"| s3
    cdn -->|"image variants via storefront optimizer"| store
```

| Container | Technology | Responsibility | Scales by |
|---|---|---|---|
| Storefront | Next.js 16 (App Router), React 19, TypeScript | Public catalog pages rendered on the server, cart, checkout, account, guest order access; Khmer and English | Stateless instances |
| Dashboard | Next.js 16 (App Router), React 19, TypeScript | Staff operations in English; client-side data fetching after server-side session check | Stateless instances |
| Backend | Java 21, Spring Boot 4.2 | All business rules, authorization, transactions, REST API, background jobs | Stateless instances; sessions are in PostgreSQL |
| Database | PostgreSQL 18 | System of record: catalog, stock, orders, sessions, audit, outbox | Vertical first; read replica for reporting later |
| Object storage | S3-compatible | Product images (originals private; served only as optimized variants) | Managed |

The backend is the only container that touches the database and object storage. The Next.js applications hold no business rules that the backend does not enforce again (NFR-SEC-014).

## 7. Routing and Same-Origin Design

Both Next.js applications are served with the backend API under the same host, so that browser requests to the API are same-origin, cookies are host-only, and no cross-origin resource sharing is needed.

| Host (placeholder; domain pending UBD-37) | Path | Target |
|---|---|---|
| `www.<domain>` | `/api/v1/store/**`, `/api/v1/public/**` | Backend |
| `www.<domain>` | everything else (`/km/...`, `/en/...`, `/_next/...`) | Storefront |
| `admin.<domain>` | `/api/v1/admin/**` | Backend |
| `admin.<domain>` | `/admin/...`, `/_next/...` | Dashboard (keeps the PD-003 routes under `/admin`) |

The backend rejects administrative API paths arriving on the storefront host and storefront paths arriving on the administrative host, so a session cookie of one audience can never be presented to the other's API ([Security Architecture](SECURITY_ARCHITECTURE.md) Section 4). In local development each Next.js development server proxies `/api` to the backend, giving the same same-origin behaviour.

## 8. Trust Boundaries

| Boundary | Between | Controls |
|---|---|---|
| TB-1 Internet to edge | Browsers and the CDN | TLS 1.2 or later, web application firewall rules, rate limits, security headers |
| TB-2 Edge to applications | Load balancer and containers | Private subnets; only the load balancer reaches the containers |
| TB-3 Next.js to backend | Server-side fetches | Private network; the session cookie of the user is forwarded unchanged; no service credential grants user rights |
| TB-4 Backend to data | Backend and PostgreSQL, object storage | Private subnets, TLS, least-privilege database role, bucket policy denying public access |
| TB-5 Backend to external providers | Notification provider and later payment provider | Outbound allow-list (NFR-SEC-022), timeouts (TGT-33), signed callbacks where offered |
| TB-6 Staff to dashboard | Staff devices | Separate host, staff session policy (TGT-16), second factor for sensitive permission groups (NFR-SEC-008, proposed) |

## 9. Communication Patterns

| Pattern | Used for | Rule |
|---|---|---|
| Synchronous REST (JSON over HTTPS) | Every browser and Next.js request to the backend | Versioned under `/api/v1`; conventions in [API Specification](../07-api/API_SPECIFICATION.md) |
| In-process method calls | Module to module inside the backend | Only through a module's public API package; checked by architecture tests |
| In-process domain events, recorded in the database | Side effects after commit: notifications, alerts | Transactional event publication registry (outbox) in PostgreSQL; delivery retried after failure ([Integration Design](INTEGRATION_DESIGN.md)) |
| Database-backed jobs | Scheduled sweeps and retries | `SELECT … FOR UPDATE SKIP LOCKED` work claiming; safe with several instances |
| Outbound HTTPS | Notification provider, later payment provider | Adapter per provider behind a port interface; isolated failure |

There is no message broker, no Redis, and no second database in Release 1 ([ADR-007](ADR/ADR-007-database-backed-async.md)).

## 10. Backend Architecture

### 10.1 Structure

Each module is a top-level Java package under the root package `app.commerce` (a neutral name; the business name is pending UBD-37). A module has a small public API and keeps everything else package-private.

| Package in a module | Contents | Visibility |
|---|---|---|
| `<module>` (root) | Public API: facade interfaces, command and result records, published events, identifiers | Public to other modules |
| `<module>.web` | REST controllers and request and response DTOs | Only Spring MVC uses them |
| `<module>.application` | Application services: use-case methods, transactions, authorization checks | Internal |
| `<module>.domain` | Entities, value objects, state machines, invariants | Internal |
| `<module>.persistence` | Spring Data repositories, custom SQL for locking and conditional updates | Internal |

Dependency direction inside a module: `web` → `application` → `domain` ← `persistence`. Across modules: a module calls only the root package of the modules it may depend on ([Module Design](MODULE_DESIGN.md) Section 3). Spring Modulith's verification test and ArchUnit rules enforce both.

Deliberately absent: separate port and adapter layers for every module, generic repositories, mapping frameworks, and a CQRS split. DTO mapping is written by hand in the `web` package, which keeps the API contract visible and avoids accidental exposure of entity fields.

### 10.2 Transactions

- An application service method that a controller calls is the **transaction boundary** (`@Transactional`, isolation READ COMMITTED). Controllers never open transactions; repositories never commit.
- A public API method of another module that writes data **joins the caller's transaction** and refuses to run without one (propagation MANDATORY). This is the controlled mechanism for operations that span modules in one consistent transaction, such as order placement (ordering, cart, inventory, history) and dispatch (fulfillment, inventory, ordering).
- Each module writes only its own tables. Another module's tables are changed only by calling that module's API inside the shared transaction.
- Side effects outside the database (messages, outbound calls) happen only after commit, through recorded events.
- Row locking, lock order, and retries are defined in [Database Design](../05-database/DATABASE_DESIGN.md) Section 9.

### 10.3 Error Handling

Domain and application code raise a small set of typed exceptions (validation, not found, forbidden, conflict, precondition, policy not configured). One global handler maps them to RFC 9457 problem responses with a stable error code ([API Specification](../07-api/API_SPECIFICATION.md) Section 3.6). Unexpected exceptions produce a generic 500 problem with a correlation identifier and are logged with the stack trace; the stack trace never reaches the client (NFR-SEC-024).

### 10.4 Shared Infrastructure

The `shared` kernel holds only technical building blocks used by every module: money and identifier value types, the problem response mapping, correlation identifier propagation, idempotency handling, the permission catalogue enumeration, the clock, and the security principal type. It contains no business rules and depends on no module.

## 11. Frontend Architecture

### 11.1 Application Structure Decision

**Selected: one pnpm workspace with two Next.js applications and shared packages** ([ADR-003](ADR/ADR-003-frontend-monorepo.md)).

| Option | Strengths | Weaknesses | Result |
|---|---|---|---|
| Two independent repositories or applications without shared packages | Full isolation | Design tokens and components duplicated; drift from PD-005 | Rejected |
| One Next.js application with route groups for storefront and dashboard | One build, one server | Dashboard code and routes deployed on the public storefront host; one cookie scope for both audiences; a storefront change redeploys staff tooling | Rejected |
| Workspace with two applications and shared packages | Separate hosts, cookies, navigation, and deployment; one design system | Two builds; slightly more configuration | **Selected** |

Local resource use stays low because a developer normally runs only the application being worked on ([Infrastructure](../09-deployment/INFRASTRUCTURE.md) Section 2).

### 11.2 Workspace Layout

| Package | Purpose |
|---|---|
| `frontend/apps/storefront` | Customer storefront, Khmer and English |
| `frontend/apps/admin` | Administration Dashboard, English, localization-ready (FR-LOC-009) |
| `frontend/packages/tokens` | The 104 design tokens of PD-005 as CSS custom properties and a Tailwind CSS theme |
| `frontend/packages/ui` | The reusable components of PD-005 (CMP-01 to CMP-42), built on shadcn/ui source and Radix UI primitives |
| `frontend/packages/api-client` | Typed fetch functions and types for the backend API, error mapping for problem responses |
| `frontend/packages/validation` | Zod schemas mirroring backend validation for shared forms |
| `frontend/packages/config` | Shared TypeScript, ESLint, and Prettier settings |

### 11.3 Rendering and Component Boundaries

| Area | Rendering | Data fetching |
|---|---|---|
| Storefront public pages: home, category, search, product, policies | React Server Components, rendered on the server; cached with short revalidation | Server-side fetch to the public catalog API, no cookies; availability fetched fresh |
| Product variant selection, add to cart, cart drawer | Client components | TanStack Query mutations to the store API |
| Cart and checkout | Server component shell checks the session; client components for forms | React Hook Form with Zod; placement through the API with an idempotency key |
| Account and order tracking | Server components forwarding the session cookie to the backend | Server-side fetch; no caching |
| Guest order access | Client components for the two-step verification | Store API; verified scope held in the server session |
| Dashboard pages | Server component layout verifies the staff session and loads the permission set; page bodies are client components | TanStack Query for lists, filters, and actions; optimistic concurrency with entity versions |

Rules: no secrets or session identifiers in client bundles; environment values exposed to the browser are limited to non-secret settings with the `NEXT_PUBLIC_` prefix; the permission set loaded in the layout only hides navigation and is never relied on for authorization (PD-003 Section 6).

### 11.4 Internationalization

- Library: **next-intl** (Selected). It supports the App Router, server components, and locale-prefixed routing.
- Storefront routes keep the PD-003 proposal: `/km/...` and `/en/...`; `/` redirects to the stored language or Khmer (FR-LOC-002, UBD-54 for prices).
- Interface text lives in message files per locale in the storefront application; product content comes from the API in both languages and the page chooses the requested one without silent substitution (FR-LOC-004).
- Khmer text uses `lang="km"` and the Khmer typography metrics of PD-005; the Noto Sans Khmer and Inter fonts are self-hosted through `next/font` to avoid third-party font requests.
- The dashboard is English. Its text is still externalized so that a later Khmer dashboard does not need code changes (FR-LOC-009).
- Dates and times are shown in `Asia/Phnom_Penh` (NFR-LOC-007); the API returns UTC instants.

### 11.5 State, Forms, Errors, and Loading

| Concern | Decision |
|---|---|
| Server state | TanStack Query in client components; server components fetch directly. No global client store library |
| Local UI state | React state and URL search parameters (filters, sorting, pagination) so that views are shareable |
| Forms | React Hook Form with Zod schemas from `packages/validation`; the backend validates again and its problem response maps field errors back to the form (NFR-USA-004) |
| Errors | Problem responses are mapped to localized messages by error code; unknown errors show a generic localized message with the correlation identifier |
| Loading and empty states | Skeletons and empty states as specified in PD-004; route-level `loading` and `error` files |
| Duplicate actions | Submit buttons disabled while pending; idempotency keys for placements and requests (NFR-USA-005) |

### 11.6 Cart Persistence

The cart lives on the server (`cart` table). A guest cart is identified by a random 256-bit token in an HttpOnly, Secure, SameSite=Lax cookie; the database stores only its HMAC. Nothing about the cart, the customer, or the session is stored in local storage or session storage. Retention and the sign-in merge rule wait for UBD-58 (FR-CHK-005); until then a guest cart is kept and is not merged automatically.

### 11.7 Search Engine Optimization, Accessibility, Images

- Public pages are server-rendered with localized titles, descriptions, canonical links, `hreflang` alternates for `km` and `en`, a generated sitemap, and structured product data without prices in KHR until UBD-09.
- Accessibility follows the WCAG 2.2 AA design and testing target (NFR-ACC-001): Radix UI primitives for dialogs, menus, and tabs; automated checks in component and end-to-end tests ([Testing Strategy](../08-development/TESTING_STRATEGY.md)).
- Images use `next/image` in the storefront. The storefront image optimizer re-encodes uploaded originals into sized WebP or AVIF variants, which the CDN caches. Originals in object storage are never served publicly.

### 11.8 Design System Preservation

The provisional visual identity of PD-005 is kept: primary colour #0B5E7E, Inter for English, Noto Sans Khmer for Khmer, semantic tokens, and the 42 components. Tokens are implemented once in `packages/tokens` and consumed by both applications; components are not restyled per application. All branding remains provisional pending UBD-37.

## 12. Technology Stack

Versions were checked against official release announcements on 2026-12-06. The table fixes the major and minor lines; exact patch versions are pinned when Task 13 creates the build files, using the latest patch of each line at that time. No preview, milestone, release candidate, or snapshot version is used.

### 12.1 Backend

| Component | Selected line | Status | Notes and compatibility |
|---|---|---|---|
| Java | 21 LTS (Eclipse Temurin) | Selected | Required by the brief; supported by Spring Boot 4. Java 25 LTS is the evaluated alternative ([ADR-002](ADR/ADR-002-backend-stack.md)) |
| Spring Boot | 4.2.x (4.2.0 released 2026-11-19) | Selected, with fallback | Fallback 4.1.x if a required companion library has no compatible release at Task 13. Open-source support of 4.2 is published as running to the end of 2027; verify on the Spring support page |
| Spring Framework, Security, Data JPA, Session JDBC | Managed by Spring Boot 4.2 (Framework 7.1) | Selected | No independent version overrides |
| Hibernate ORM | Managed by Spring Boot | Selected | JPA provider |
| Jakarta Bean Validation | Managed by Spring Boot (Hibernate Validator) | Selected | |
| Spring Modulith | Line matching Spring Boot 4.2 | Selected | Module verification and JDBC event publication registry; verify the matching release at Task 13 |
| Flyway | Managed by Spring Boot, with the PostgreSQL database module | Selected | |
| springdoc-openapi | 3.x line (the Spring Boot 4 line) | Selected | Confirm the release that supports Spring Boot 4.2 at Task 13 |
| HTTP client | Spring `RestClient` | Selected | `RestTemplate` is deprecated in Spring Boot 4.2 and is not used |
| JUnit Jupiter, AssertJ, Mockito | Managed by Spring Boot | Selected | Spring Boot 4 manages the current JUnit generation; the Jupiter programming model is used |
| Testcontainers | 2.x, managed by Spring Boot | Selected | PostgreSQL 18 image for integration tests |
| ArchUnit | Current 1.x | Selected | Architecture rules beyond Spring Modulith |
| Build | Maven 3.9.x with the Maven Wrapper | Selected | |

### 12.2 Frontend

| Component | Selected line | Status | Notes |
|---|---|---|---|
| Node.js | 24 LTS | Selected | Supported until 2028-04-30 per the Node.js release schedule. Node.js 26 became Active LTS on 2026-10-28 and is adopted once Next.js lists it as supported |
| pnpm | 10.x | Selected | Workspaces; installed explicitly because Corepack is no longer bundled with newer Node.js releases |
| Next.js | 16.x (App Router) | Selected | 16.3 is the latest minor found; apply the scheduled security releases |
| React | 19.2.x | Selected | Version required by Next.js 16 |
| TypeScript | 6.x | Selected | TypeScript 7.0 (native compiler, released 2026-07-08) is adopted when Next.js type checking and typescript-eslint confirm support |
| Tailwind CSS | 4.x | Selected | Theme generated from `packages/tokens` |
| Component foundation | shadcn/ui (copied source) on Radix UI primitives | Selected | Components are owned in the repository and styled with the PD-005 tokens; accessible primitives for dialogs, menus, tabs, popovers |
| Forms and validation | React Hook Form 7.x, Zod 4.x | Selected | |
| Server state | TanStack Query 5.x | Selected | Client components only |
| Internationalization | next-intl 4.x | Selected | |
| Unit and component tests | Vitest (current major), React Testing Library 16.x, jest-axe or equivalent | Selected | |
| End-to-end tests | Playwright (current 1.x) with axe-core | Selected | |
| Lint and format | ESLint 9 (flat configuration), Prettier 3 | Selected | |

Libraries not listed are not introduced without a requirement and a review note in the pull request.

### 12.3 Data and Infrastructure

| Component | Selected | Status | Notes |
|---|---|---|---|
| Database | PostgreSQL 18 (latest minor 18.7 as found) | Selected | Native `uuidv7()`; extensions `pg_trgm` and `citext` |
| Cache | None in Release 1 | Selected | Redis deferred until a measured need ([ADR-007](ADR/ADR-007-database-backed-async.md)) |
| Object storage | S3 in production; local file system adapter in development | Selected | An S3-compatible emulator is optional locally |
| Containers | Docker images for the backend and both Next.js applications | Selected | ARM64 and AMD64 builds |
| Local orchestration | Docker Compose with profiles | Selected | Only PostgreSQL in the default profile |
| Continuous integration | GitHub Actions | Selected | Workflows created in Task 13 |
| Production hosting | AWS: ECS on Fargate, RDS for PostgreSQL, S3, CloudFront, ALB | Proposed | Requires project owner review of cost ([ADR-010](ADR/ADR-010-aws-hosting.md)) |

## 13. Deployment Boundaries

| Unit | Artifact | Deployed with | Can be released alone |
|---|---|---|---|
| Backend | Container image | Database migrations run as a separate one-off task before the new version starts | Yes, if migrations are backward compatible ([Migration Strategy](../05-database/MIGRATION_STRATEGY.md)) |
| Storefront | Container image (Next.js standalone output) | — | Yes, if it uses only released API versions |
| Dashboard | Container image | — | Yes |
| Database schema | Flyway migrations inside the backend repository | Migration task | Only with a backend release |

## 14. Quality Attribute Approach

| Quality | Approach | Related |
|---|---|---|
| Performance | Server-rendered catalog, indexed queries, bounded page sizes, image variants via CDN | NFR-PER-001, NFR-PER-003, TGT-01 to TGT-09 (proposed) |
| Availability | Stateless instances, health checks, graceful degradation of notifications and search | NFR-AVL-001, NFR-AVL-004, TGT-13 (proposed) |
| Reliability | Local transactions, idempotency records, outbox, retries only for safe operations | NFR-REL-001 to NFR-REL-013 |
| Integrity | Constraints, ledger, conditional updates, row locks | NFR-INT-001 to NFR-INT-016 |
| Security | Server sessions, deny-by-default authorization, approval constraints | NFR-SEC-001 to NFR-SEC-035 |
| Observability | Structured JSON logs with correlation identifiers, Actuator health and metrics, separate audit records | NFR-OBS-001 to NFR-OBS-011 |
| Maintainability | Module boundaries verified by tests, migration discipline, conventions in the Development Plan | NFR-MNT-001 to NFR-MNT-008 |

## 15. Architecture Risks

| Risk | Effect | Mitigation |
|---|---|---|
| Spring Boot 4.2 is a recent release | Companion libraries may lag | Fallback to 4.1.x decided at Task 13; versions pinned |
| PostgreSQL full-text search does not segment Khmer words | Lower search quality for Khmer | Trigram matching on Khmer names; search quality reviewed with real catalog data; dedicated search engine only if needed ([ADR-011](ADR/ADR-011-postgresql-search.md)) |
| Single database is a single point of failure | Outage stops all sales | Managed backups and point-in-time recovery; Multi-AZ in the resilient option ([Infrastructure](../09-deployment/INFRASTRUCTURE.md)) |
| Unresolved staff structure (UBD-27, UBD-43) | Separation of duties may be hard to staff | Roles are configurable; the oversight arrangement FR-STA-008 is conditional on BA-A02 |
| Hypothetical workloads only (UBD-34) | Sizing may be wrong | Start small with vertical headroom; measure after launch |

## 16. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-06 | Initial architecture for Task 12. Not approved. |
