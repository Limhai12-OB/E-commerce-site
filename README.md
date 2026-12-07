# Commerce Platform

Single-business e-commerce platform for a retailer in Phnom Penh: a Khmer-first customer storefront, an English
administration dashboard, and a Spring Boot modular monolith on PostgreSQL.

> **Status: development foundation (Task 13).** The projects, tooling, tests, and CI are in place. No business
> feature is implemented yet: there is no sign-in, catalog, cart, checkout, order, payment, or delivery. See
> [docs/PROJECT_STATUS.md](docs/PROJECT_STATUS.md).

## Repository Layout

| Path | Contents |
|---|---|
| `backend/` | Spring Boot 4.2 application (Java 21, Maven Wrapper): 17 Spring Modulith modules, security, problem responses, Flyway migrations |
| `frontend/` | pnpm workspace: `apps/storefront`, `apps/admin`, shared `packages/` (`tokens`, `ui`, `api-client`, `validation`, `config`), `e2e/` Playwright tests |
| `infrastructure/local/` | PostgreSQL initialization for local development (roles and database) |
| `infrastructure/docker/` | Container images for the backend, storefront, and dashboard |
| `scripts/dev.sh` | Developer commands (setup, database, run, test) |
| `docker-compose.yml` | Local PostgreSQL (default), Mailpit (`mail` profile), S3Mock (`storage` profile) |
| `.github/` | CI workflows (backend, frontend, security) and Dependabot |
| `docs/` | Business analysis, requirements, product design, architecture, database, API, development, and deployment documents |

## Prerequisites

| Tool | Version | Notes |
|---|---|---|
| Java (JDK) | 21 | `JAVA_HOME` must point to a JDK 21; Maven is provided by the wrapper (`backend/mvnw`) |
| Node.js | 24 LTS (24.11 or later) | `frontend/.nvmrc` |
| pnpm | 12.16.1 | `npm install -g pnpm@12.16.1` (pinned in `frontend/package.json`) |
| Docker | Docker Desktop or Engine with Compose v2 | Runs PostgreSQL and the optional services |
| Git, OpenSSL, Bash | Any current version | `scripts/dev.sh` works with the macOS Bash 3.2 |

Check your machine with `scripts/dev.sh doctor`. Apple silicon (ARM64) and x86-64 are both supported; every image used
has an ARM64 variant.

## First-Time Setup

```bash
scripts/dev.sh setup     # creates .env with locally generated secrets (mode 600, never overwritten, git-ignored)
scripts/dev.sh db-up     # starts PostgreSQL 18 on 127.0.0.1:5432 and waits until it is healthy
cd frontend && pnpm install && cd ..
```

`.env` holds local-only credentials. It is never committed; `.env.example` documents every variable. There are no
default passwords and no administrator account: staff sign-in is built in Milestone 1.

The first database start runs `infrastructure/local/postgres/initdb/10-commerce-roles.sh`, which creates the database
`commerce` and two roles: `commerce_owner` (owns the schema, used only by Flyway) and `commerce_app` (data access
only, used by the running application).

## Running Locally

Run each in its own terminal:

```bash
scripts/dev.sh backend      # http://localhost:8080 (profile local; applies Flyway migrations on start)
scripts/dev.sh storefront   # http://localhost:3000  → redirects to /km
scripts/dev.sh admin        # http://localhost:3001/admin
```

The Next.js development servers forward `/api/v1/store/**` and `/api/v1/public/**` (storefront) and
`/api/v1/admin/**` (dashboard) to the backend, so browser requests stay same-origin as in production.

| Address | What |
|---|---|
| http://localhost:8080/actuator/health | Overall health (`/liveness`, `/readiness` also available) |
| http://localhost:8080/swagger-ui.html | API documentation (local profile only) |
| http://localhost:8025 | Mailpit inbox, with `scripts/dev.sh db-up --mail` |
| http://localhost:9090 | S3Mock, with `scripts/dev.sh db-up --storage` |

Other commands: `scripts/dev.sh db-psql` (psql as the schema owner), `db-stop` (keeps data), `db-reset` (deletes the
local volume after typed confirmation).

## Testing

```bash
scripts/dev.sh test-backend    # ./mvnw verify: unit tests, module verification, PostgreSQL integration tests
scripts/dev.sh test-frontend   # formatting, lint, type checks, Vitest unit and component tests
scripts/dev.sh e2e             # production builds and Playwright smoke tests (desktop and mobile Chromium)
scripts/dev.sh verify          # all of the above
```

Backend integration tests start their own PostgreSQL 18 container with Testcontainers; Docker must be running. The
Playwright tests start both applications from their production builds; tests that need the backend skip themselves
when it is not running. Install the browser once with `pnpm --filter @commerce/e2e install-browsers`.

## Database Migrations

Flyway owns the schema (`backend/src/main/resources/db/migration`); Hibernate only validates it. Migrations are named
`V<yyyyMMddHHmm>__<module>_<description>.sql` and are never edited once merged. Locally they run when the backend
starts (as `commerce_owner`). In deployed environments they run as a separate one-off task:

```bash
SPRING_PROFILES_ACTIVE=production,migrate java -jar backend/target/commerce-backend.jar
```

The production application itself never migrates: it validates the schema at startup and refuses to start if
migrations are missing, if required settings are missing, or if an unsafe setting (insecure cookies, API
documentation, local or test profile) is active.

## Container Images

```bash
docker build -f infrastructure/docker/backend.Dockerfile    -t commerce-backend:dev    backend
docker build -f infrastructure/docker/storefront.Dockerfile -t commerce-storefront:dev frontend
docker build -f infrastructure/docker/admin.Dockerfile      -t commerce-admin:dev      frontend
```

The images run as a non-root user and hold no secrets; configuration comes from environment variables. Nothing is
pushed to a registry, and no cloud resource is provisioned by this repository yet.

## Continuous Integration

| Workflow | Runs |
|---|---|
| `Backend` | `./mvnw verify` with Testcontainers; backend image build |
| `Frontend` | Formatting, lint, type checks, unit tests, production builds, Playwright; image builds |
| `Security` | Dependency review (pull requests), CodeQL (Java, TypeScript, Actions), gitleaks secret scan, `pnpm audit` |

Workflows have read-only permissions (CodeQL may upload results), pin every action to a commit SHA, and deploy
nothing.

## Language and Text

The storefront is in Khmer (default, `/km/...`) and English (`/en/...`); the dashboard is in English and fully
message-based so it can be localized later. All user-facing text lives in `frontend/apps/*/messages/`. The Khmer text
is a draft awaiting native-speaker review: see `frontend/apps/storefront/messages/REVIEW.md`.

## Documentation

Start with [docs/PROJECT_STATUS.md](docs/PROJECT_STATUS.md), then
[ARCHITECTURE.md](docs/04-system-architecture/ARCHITECTURE.md),
[MODULE_DESIGN.md](docs/04-system-architecture/MODULE_DESIGN.md),
[DEVELOPMENT_PLAN.md](docs/08-development/DEVELOPMENT_PLAN.md), and
[UI_DESIGN_SYSTEM.md](docs/03-product-design/UI_DESIGN_SYSTEM.md).

## Troubleshooting

| Symptom | Cause and fix |
|---|---|
| `POSTGRES_SUPERUSER_PASSWORD is required` | No `.env`: run `scripts/dev.sh setup` |
| Backend fails with `password authentication failed` | The database volume was created with other passwords. Restore the old `.env`, or run `scripts/dev.sh db-reset` (deletes local data) |
| Port 5432, 8080, 3000, or 3001 in use | Stop the other process, or change `POSTGRES_HOST_PORT`, `SERVER_PORT`, `STOREFRONT_PORT`, `ADMIN_PORT` in `.env` |
| Backend tests fail with `Could not find a valid Docker environment` | Start Docker; Testcontainers needs it |
| `Unsupported class file major version` or enforcer error on Java | `JAVA_HOME` points to a JDK other than 21 |
| Storefront shows "Not connected" | The backend is not running, or `BACKEND_INTERNAL_URL` points elsewhere |
| pnpm reports ignored build scripts | Expected: dependency install scripts are denied unless approved in `frontend/pnpm-workspace.yaml` |
