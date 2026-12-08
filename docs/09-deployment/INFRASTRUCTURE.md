# Infrastructure and Deployment

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | OPS-001 |
| Title | Infrastructure, Deployment, and Recovery Plan |
| Version | 1.2 |
| Status | Draft — Pending Technical Design Review |
| Phase | Technical System Design (Task 12); environment variables and deployment links updated in Task 20A |
| Date | 2026-12-08 |
| Source baseline | Commit `5794d0e`; NFR-DEP-001 to NFR-DEP-008, NFR-REC-001 to NFR-REC-011, NFR-RES-001 to NFR-RES-006, NFR-AVL-001 to NFR-AVL-005; TGT-13, TGT-22 to TGT-28, TGT-31, TGT-32 |
| Related documents | [Architecture](../04-system-architecture/ARCHITECTURE.md), [ADR-010](../04-system-architecture/ADR/ADR-010-aws-hosting.md), [Migration Strategy](../05-database/MIGRATION_STRATEGY.md), [Development Plan](../08-development/DEVELOPMENT_PLAN.md), [Backend Configuration Inventory](../08-development/BACKEND_CONFIGURATION_INVENTORY.md), [Backend Deployment Readiness Checklist](../08-development/BACKEND_DEPLOYMENT_READINESS_CHECKLIST.md), [AWS Deployment Handoff](AWS_DEPLOYMENT_HANDOFF.md), [Bootstrap](BOOTSTRAP.md) |
| Approval | Not approved. No resource is provisioned and no pricing was verified. The production topology is Proposed and needs the project owner's cost review. Recovery targets are proposed and not shown to be achievable. |

## 2. Local Development

### 2.1 Constraints

Apple Silicon MacBook Pro with 16 GB unified memory. Target: core container profile at most 4 GB and full profile at most 8 GB of container memory (TGT-28, proposed), leaving memory for the IDE, browser, JVM, and Node.js.

### 2.2 Design

| Component | Where it runs | Memory guide | Required |
|---|---|---|---|
| PostgreSQL 18 (ARM64 image) | Docker, profile default | Container limit 1 GB; `shared_buffers` 256 MB | Yes |
| Backend | Host JVM (`./mvnw spring-boot:run`, profile `local`) | `-Xmx768m` | When working on the backend or end-to-end |
| Storefront | Host Node.js (`pnpm --filter storefront dev`) | About 1 to 1.5 GB in development mode | When working on it |
| Dashboard | Host Node.js (`pnpm --filter admin dev`) | About 1 to 1.5 GB in development mode | When working on it |
| Mail catcher | Docker, profile `mail` | 64 MB limit | Optional, for notification and verification flows |
| S3-compatible emulator | Docker, profile `storage` | 256 MB limit | Optional; the default is the file system adapter. `docker-compose.yml` runs S3Mock, but the backend has no S3 adapter yet, so nothing uses it |
| Redis | Not used | — | No |

Running applications on the host avoids rebuilding images during development and keeps container memory small. All images used must provide `linux/arm64`.

### 2.3 Testcontainers

- One PostgreSQL container per test run, shared by integration test classes (singleton container pattern), not one per class.
- Container reuse enabled on developer machines (`testcontainers.reuse.enable=true` in the user's Testcontainers properties) to avoid restarts between runs; never in CI.
- Test parallelism limited to the number of performance cores minus two; Maven Failsafe forks set to 1.
- Docker Desktop or an alternative runtime (for example OrbStack or Colima) with a memory cap set, typically 6 GB.

### 2.4 Local Workflow

1. Run `scripts/dev.sh setup`: it creates `.env` from `.env.example` with generated local-only database passwords and keys, and adds keys missing from an existing `.env` without changing the others.
2. `docker compose up -d` starts PostgreSQL (add `--profile mail` or `--profile storage` when needed).
3. Start the backend; Flyway migrates the local database.
4. Run the seed script for fictitious data (optional).
5. Start the application being worked on; its development server proxies `/api` to the backend for same-origin behaviour.
6. `./mvnw verify` and `pnpm test` before pushing; Playwright locally for journeys touched.

### 2.5 Environment Variables

The complete, source-cited list (every property, default, validation, and the business settings held in the database) is the [Backend Configuration Inventory](../08-development/BACKEND_CONFIGURATION_INVENTORY.md). The table below is a summary.

| Variable | Used by | Secret | Purpose |
|---|---|---|---|
| `APP_DB_URL`, `APP_DB_USER`, `APP_DB_PASSWORD` | Backend | Password yes | Runtime database connection (`commerce_app`). Deployed environments add `sslmode=verify-full` to the URL (not enforced by code) |
| `APP_DB_MIGRATION_USER`, `APP_DB_MIGRATION_PASSWORD` | Migration task (and the `local` profile) | Yes | Schema owner for Flyway; never given to the running service |
| `APP_DB_POOL_SIZE` | Backend | No | Connection pool size (default 10) |
| `APP_LOOKUP_KEY` | Backend | Yes | 32 random bytes, Base64: HMAC key for one-time tokens, throttle keys, pickup codes and guest cart tokens (one key, not a versioned set) |
| `APP_DATA_KEY` | Backend | Yes | 32 random bytes, Base64: AES-256-GCM key for retrievable secrets (staff TOTP secrets, queued setup/recovery links, pickup-code material). Must differ from `APP_LOOKUP_KEY` (refused in production). Rotation is supported through `app.crypto.data-key-id` and `app.crypto.retired-data-keys.<id>`; the operator runbook is still to be written |
| `APP_STORAGE_MODE` | Backend | No | `filesystem` (development only) or empty. Production refuses `filesystem` and any unknown value; with no mode set, uploads answer 503 `STORAGE_NOT_CONFIGURED`. The S3 adapter is a deployment-task dependency (owner decision 2026-12-08) |
| `APP_MEDIA_ROOT` | Backend, `filesystem` mode only | No | Absolute directory of the local media adapter (set by `scripts/dev.sh`; local profile default `../var/media`) |
| `APP_S3_BUCKET`, `APP_S3_REGION` | Local S3Mock container only | No | **Not read by the backend** until the S3 adapter exists |
| `APP_ALLOWED_ORIGINS` | Backend | No | Comma-separated browser origins accepted on state-changing requests; https only in production |
| `APP_STORE_BASE_URL`, `APP_ADMIN_BASE_URL` | Backend | No | Bases for links in messages (recovery, staff setup); https only in production |
| `APP_COOKIE_SECURE` | Backend, `local` profile only | No | `false` only for local HTTP; production sets `true` and refuses `false` |
| `APP_STAFF_SECOND_FACTOR` | Backend | No | `SENSITIVE_PERMISSIONS` or `ALL_STAFF` (proposed target NFR-SEC-008); required in production, no value turns it off |
| `APP_REPORTING_ZONE`, `APP_REPORTING_STATEMENT_TIMEOUT`, `APP_REPORTING_MAX_RANGE_DAYS`, `APP_REPORTING_EXPORT_MAX_ROWS` | Backend | No | Optional; defaults `Asia/Phnom_Penh`, `15s`, `366`, `50000` |
| `APP_NOTIFICATIONS_POLL_INTERVAL`, `APP_INVENTORY_LOW_STOCK_INTERVAL` | Backend | No | Optional job intervals; defaults `5s`, `PT15M` |
| `APP_MAIL_HOST`, `APP_MAIL_PORT` | Backend, `dev-notifications` profile only | No | Mailpit; no production email channel exists (UBD-25) |
| `SERVER_PORT` | Backend | No | Default 8080; do not override in the container (image health check uses 8080) |
| `SERVER_TOMCAT_REMOTEIP_INTERNALPROXIES` | Backend, deployed environments | No | Regular expression of the trusted load balancer / proxy addresses (not set by default; see the readiness checklist) |
| `SPRING_PROFILES_ACTIVE` | Backend | No | `local`, `test`, `production` (image default); one-off tasks `production,migrate` and `production,bootstrap`; `dev-notifications` locally only (refused with `production`) |
| `BACKEND_INTERNAL_URL` | Next.js server | No | Private URL for server-side fetches |
| `NEXT_PUBLIC_DEFAULT_LOCALE` | Storefront | No | `km` |
| `NEXT_PUBLIC_MEDIA_BASE_URL` | Storefront | No | CDN base for images |

Secrets are never committed. Production values come from AWS Secrets Manager.

## 3. Production Options on AWS

Pricing was not verified in this task. Cost drivers are listed so that the project owner can price both options with the AWS Pricing Calculator before choosing ([ADR-010](../04-system-architecture/ADR/ADR-010-aws-hosting.md)).

The backend's concrete deployment handoff (a learning/staging profile and a production profile, settings mapping, routing rules, migration and bootstrap order, verification) is [AWS Deployment Handoff](AWS_DEPLOYMENT_HANDOFF.md); the item-by-item status is the [Backend Deployment Readiness Checklist](../08-development/BACKEND_DEPLOYMENT_READINESS_CHECKLIST.md). Nothing was provisioned in Task 20A.

### 3.1 Initial Cost-Conscious Option (Proposed)

```mermaid
flowchart TB
    users["Customers and staff"] --> r53["Route 53 DNS"]
    r53 --> cf["CloudFront with AWS WAF and ACM certificates"]
    cf --> alb["Application Load Balancer (public subnets)"]
    subgraph vpc["VPC in one region, two availability zones"]
        alb --> sf["ECS Fargate: storefront"]
        alb --> ad["ECS Fargate: dashboard"]
        alb --> be["ECS Fargate: backend"]
        sf --> be
        ad --> be
        be --> rds[("RDS PostgreSQL 18, Single-AZ, automated backups")]
        be --> vpce["VPC endpoints: S3, Secrets Manager, CloudWatch, ECR"]
    end
    vpce --> s3[("S3 private bucket, versioned")]
    be --> cw["CloudWatch logs, metrics, alarms"]
```

| Concern | Initial option |
|---|---|
| Region | Asia Pacific (Thailand) if all services used and RDS for PostgreSQL 18 are available there; otherwise Asia Pacific (Singapore). Data location subject to UBD-29 |
| Application hosting | ECS on Fargate; one task each for storefront, dashboard, backend (backend minimum one, scalable to two); ARM64 (Graviton) tasks |
| Database | RDS for PostgreSQL 18, Single-AZ, gp3 storage, automated backups with point-in-time recovery, encryption with KMS, `rds.force_ssl` |
| Object storage | S3 private bucket, versioning, KMS encryption, lifecycle rules for old versions |
| CDN and TLS | CloudFront in front of the load balancer; ACM certificates; HTTP to HTTPS redirect |
| DNS | Route 53 hosted zone for the business's domain (UBD-37) |
| Secrets | Secrets Manager; tasks read secrets at start through task roles |
| Network | Private subnets for tasks and database; VPC endpoints instead of NAT gateways where possible to reduce cost; database not publicly accessible |
| Monitoring | CloudWatch Container Insights, log groups with retention, alarms on 5xx rate, latency, database CPU and storage, failed jobs, ledger differences; notifications to the operators' channel (UBD-48) |
| Image registry | ECR with scanning on push |

Cost drivers: Fargate vCPU and memory hours per task; the load balancer hours and capacity units; RDS instance class, storage, backup storage beyond the free allocation, and Multi-AZ if chosen; CloudFront requests and data transfer; WAF rules and requests; Secrets Manager secrets and API calls; CloudWatch log ingestion and retention; NAT gateway hours and data if used; S3 storage and requests; data transfer out to the internet.

### 3.2 Resilient Future Option

| Change from the initial option | Effect |
|---|---|
| RDS Multi-AZ | Automatic failover of the database; supports TGT-13 (proposed) |
| At least two tasks per service across two zones | No single task failure stops sales |
| RDS read replica for reporting | Reports isolated from placement (NFR-PER-005) |
| Cross-region copy of snapshots and S3 replication | Recovery from regional loss |
| AWS Backup plans with vault lock | Backup protection and separation (NFR-REC-005) |
| Infrastructure as code (Terraform or AWS CDK, chosen in Milestone 6) | Repeatable environments (NFR-DEP-004) |

### 3.3 Environments

| Environment | Purpose | Hosting |
|---|---|---|
| Local | Development | Developer computer |
| CI | Automated tests | GitHub-hosted runners with Testcontainers |
| Test | Integration, end-to-end, performance, security scans, restoration tests | Small AWS environment, separate account or VPC, fictitious data |
| Production | Live operation | Initial option, later resilient option |

A separate staging environment is added when business acceptance testing starts if the test environment cannot be frozen for it.

## 4. CI/CD

Workflow files are created in Task 13; none exist now.

| Stage | Trigger | Steps |
|---|---|---|
| Pull request: backend | Changes under `backend/` | Build, unit and integration tests with Testcontainers, module verification, Flyway validate from empty, CodeQL, dependency review |
| Pull request: frontend | Changes under `frontend/` | Install with frozen lockfile, lint, type check, Vitest, build both applications, Playwright smoke with the backend container |
| Pull request: always | Every pull request | Secret scanning (gitleaks), Actions pinned by commit hash |
| Main branch | Merge to `main` | All of the above; build ARM64 images; push to ECR with the commit hash tag; image scan; deploy to the test environment; full Playwright suite; ZAP baseline |
| Release | Tag `v*` | Migration check against a copy of the previous release schema; promote the tested images (no rebuild) |
| Production deployment | Manual approval in a protected GitHub environment by an authorized person (NFR-DEP-008) | Run the migration task; wait for success; update ECS services with rolling deployment and circuit breaker; health checks; smoke tests |

- AWS access from GitHub Actions uses OpenID Connect roles; no long-lived AWS keys are stored.
- Environment separation: separate roles, secrets, and approval rules per environment (NFR-SEC-030).

### 4.1 Rollback and Forward Recovery

| Failure | Response | Target |
|---|---|---|
| New tasks fail health checks | ECS deployment circuit breaker rolls back to the previous task definition automatically (AC-DEP-003) | TGT-32 (proposed): within 30 minutes |
| Defect found after release, schema compatible | Redeploy the previous image | TGT-32 |
| Defect involving a migration | Forward fix with a new migration (expand and contract makes the previous image still compatible) | TGT-32 |
| Migration failed | Deployment stops before new tasks start; old version keeps running (AC-DEP-002) | — |

## 5. Backup and Recovery

| Target (all proposed) | How it could be achieved | How it will be tested |
|---|---|---|
| RPO ≤ 1 hour for the database (TGT-22) | RDS automated backups with point-in-time recovery (transaction logs captured continuously) | Restore to a point in time in the test environment and compare with known transactions |
| RTO ≤ 4 hours after a decision to restore (TGT-23) | Documented runbook: restore to a new instance, switch the connection secret, restart tasks, run reconciliation | Timed restoration exercise (AC-REC-001, AC-REC-005) |
| Daily full backup plus continuous change capture (TGT-24) | RDS daily snapshots and continuous logs | Backup inventory checks; alarm on a missed backup (AC-REC-002) |
| Operational retention: 30 daily, 12 monthly (TGT-25) | RDS retention for daily; AWS Backup monthly plan | Inventory inspection |
| Restoration test before launch, quarterly, and after major changes (TGT-26) | Scheduled exercise | Restoration records |
| Media loss ≤ 24 hours (TGT-27) | S3 versioning (and replication in the resilient option) | Restore of deleted objects |
| Reconciliation after restoration (NFR-REC-010) | Ledger check, order state review, comparison with provider records later | Part of the restoration exercise (AC-REC-004) |

**These targets are not claimed as achievable.** Point-in-time recovery inside the retention window is a standard RDS capability, but whether the 4-hour RTO holds depends on database size, the restore duration measured in exercises, and who is available to act (UBD-48). The first restoration exercise in the test environment will provide evidence.

## 6. Monitoring and Health

| Signal | Source | Alert |
|---|---|---|
| Liveness and readiness | Actuator `/actuator/health/liveness` and `/readiness`; readiness includes the database | Load balancer health checks |
| Error rate and latency | Load balancer and application metrics | 5xx rate, P95 latency above proposed targets |
| Business integrity | Ledger check job, audit chain verification | Any difference (critical) |
| Jobs | Outbox backlog age, notification failures | Backlog older than a threshold |
| Database | CPU, connections, storage, replication lag (later) | Thresholds set during readiness |
| Security events | Sign-in failures, refused operations, pickup code flags | Spikes (NFR-OBS-005) |

Alert latency within 5 minutes of detection is TGT-31 (proposed); who receives alerts depends on UBD-48.

## 7. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-06 | Initial infrastructure plan for Task 12. Not approved. |
| 1.1 | 2026-12-07 | Task 14: environment variables as implemented (`APP_DATA_KEY`, `APP_LOOKUP_KEY`, origins, link bases, `APP_STAFF_SECOND_FACTOR`); setup script. |
| 1.2 | 2026-12-08 | Task 20A: Section 2.5 corrected against the code (gap G-12 of the Backend Configuration Inventory): data-key rotation exists, `APP_MEDIA_ROOT`, reporting and job-interval variables added, `APP_S3_*` marked as not read by the backend, storage refusal of unknown values, all profiles listed, trusted-proxy setting added; S3 emulator note; links to the configuration inventory, readiness checklist and AWS deployment handoff. |
