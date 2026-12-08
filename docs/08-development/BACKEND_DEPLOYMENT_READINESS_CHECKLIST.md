# Backend Deployment Readiness Checklist

## Document Control

| Field | Value |
|---|---|
| Document ID | DEV-DRC |
| Title | Backend Deployment Readiness Checklist |
| Version | 1.1 |
| Status | Draft — Pending Project Owner Review |
| Phase | Task 20A — Backend acceptance; updated in AWS-01 (deployment preparation) |
| Date | 2026-12-08 |
| Source baseline | Commit `1650636` plus the uncommitted Task 20A working tree. Evidence: Task 20A verification runs (local only), [Backend Configuration Inventory](BACKEND_CONFIGURATION_INVENTORY.md), `infrastructure/docker/backend.Dockerfile`, `backend/src/main/resources/application*.yml`, `RequiredProductionSettings.java`, `ProductionSafetyCheck.java` |
| Related documents | [AWS Deployment Handoff](../09-deployment/AWS_DEPLOYMENT_HANDOFF.md), [Infrastructure](../09-deployment/INFRASTRUCTURE.md), [Bootstrap](../09-deployment/BOOTSTRAP.md), [Configuration Inventory](BACKEND_CONFIGURATION_INVENTORY.md) |
| Scope | The backend service only. Nothing was provisioned on AWS in Task 20A; no cost or price was checked. CI/CD pipeline design is out of scope. Frontend applications are out of scope. |
| Approval | Not approved. |

## 1. Status Vocabulary

| Status | Meaning |
|---|---|
| **Done — verified locally** / **Done — prepared and verified locally (AWS-01)** | Built and checked in Task 20A or AWS-01 on the developer computer (Docker, local PostgreSQL, disposable databases). Not yet shown on AWS. |
| **Required before deployment** | Work or configuration the deployment task must do. No business decision is needed. |
| **Blocked by owner decision** | Cannot be completed until the project owner decides the named item. |

Every "Done — verified locally" item must be re-checked in the target environment during the first deployment (see the verification steps in the [AWS Deployment Handoff](../09-deployment/AWS_DEPLOYMENT_HANDOFF.md)).

## 2. Checklist

### 2.1 Image build and patching

| # | Item | Status | Evidence / action |
|---|---|---|---|
| IMG-1 | Backend image builds from `infrastructure/docker/backend.Dockerfile` (build context `backend/`) | Done — verified locally | Image built in 19 s, 440 MB |
| IMG-2 | Runs as non-root user | Done — verified locally | uid 10001 (`backend.Dockerfile:19,26`) |
| IMG-3 | No secret baked into the image | Done — verified locally | All configuration from environment variables (`backend.Dockerfile:4`); git history scan found no committed secrets |
| IMG-4 | OS packages patched at build time | Done — verified locally | Runtime stage runs `apk upgrade --no-cache`. OSV scan: 18 Alpine advisories in `eclipse-temurin:21.0.13_9-jre-alpine-3.24` before the fix, 0 after |
| IMG-5 | Java dependencies free of known advisories | Done — verified locally | OSV: 188 Maven packages, 0 known advisories (query date 2026-12-08) |
| IMG-6 | Rebuild and re-scan on a schedule and before each release (new advisories appear after 2026-12-08) | Required before deployment | Use registry scanning (for example ECR scan on push) or an equivalent; rebuild to pick up Alpine fixes. Pipeline design is out of scope for Task 20A |
| IMG-7 | Build for the target CPU architecture | Done — prepared and verified locally (AWS-01) | Both architectures built from one Dockerfile (`--platform` build stage): `linux/arm64` (native) and `linux/amd64` (emulated, `uname -m` = x86_64, healthy). The owner has not chosen the EC2 architecture; the guide covers both (AWS-03) |
| IMG-8 | Tag images immutably (commit hash) and keep the previous image for rollback | Required before deployment | See Section 2.18 |

### 2.2 Database roles and migration task

| # | Item | Status | Evidence / action |
|---|---|---|---|
| DB-1 | Migration runs as a separate one-off task (`SPRING_PROFILES_ACTIVE=production,migrate`), never in the running service | Done — verified locally | AWS-01: as `commerce_owner` on a PostgreSQL 18.7 rehearsal of the RDS roles, the image applied 40 versioned migrations (`02-verify.sql`: 40 migrations, all successful, latest `202612081510`) |
| DB-2 | Running service validates the schema and refuses to start on pending/differing migrations | Done — verified locally | `FlywaySchemaValidator`; also exercised on the restored database (Section 2.11) |
| DB-3 | Create the two database roles on the target PostgreSQL before the first migration: `commerce_owner` (owns database and schema, migration only) and `commerce_app` (runtime, no DDL) | Done — prepared and verified locally (AWS-01) | `infrastructure/aws/rds/01-create-roles-and-database.sql` (runs as the non-superuser RDS master; `GRANT commerce_owner TO <master> WITH SET TRUE` for PostgreSQL 16+), `02-verify.sql`, `03-rotate-password.sql`. Rehearsed as a non-superuser `CREATEROLE CREATEDB` role. Run on RDS in AWS-04 |
| DB-4 | Give `APP_DB_MIGRATION_USER` / `APP_DB_MIGRATION_PASSWORD` only to the migration task, never to the running service | Required before deployment | See caveat in Section 3, item C-1 |
| DB-5 | Runtime grants come from `afterMigrate__grants.sql` (data access only; append-only tables protected) | Done — verified locally | Grants preserved after restore (runtime role cannot update `audit_record`, cannot write report views) |
| DB-6 | Deployment order: migration task succeeds before any new application instance starts | Required before deployment | Migrations are expand-and-contract so the previous image keeps working (INFRASTRUCTURE.md 4.1) |

### 2.3 Bootstrap of the first staff

| # | Item | Status | Evidence / action |
|---|---|---|---|
| BOOT-1 | First Business Owner and first Administrator are created by the one-off `bootstrap` command, not by an HTTP endpoint | Done — verified locally | Used by the local and end-to-end set-ups (BOOTSTRAP.md Section 4) |
| BOOT-2 | Run `--step=owner` then `--step=administrator` once per environment, after the migration task | Required before deployment | AWS-01: container form in the guide (`docker compose --profile ops run --rm bootstrap --step=owner`); owner step verified against the rehearsal database, a second run refused. Run on AWS in AWS-07 |
| BOOT-3 | The bootstrap task needs the same settings as the application (database, keys, origins, link bases, second-factor policy) | Required before deployment | `RequiredProductionSettings.REQUIRED_FOR_APPLICATION` applies to every `production` start other than `migrate` |
| BOOT-4 | Who runs the bootstrap and how the owner's identity is confirmed | Blocked by owner decision | Open (BOOTSTRAP.md Section 5). Until decided, record who ran each step and when, outside the system |
| BOOT-5 | Both bootstrapped accounts enrol TOTP at first sign-in | Done — verified locally | Both roles hold sensitive permissions; second factor required for them |
| BOOT-6 | Further staff accounts with sensitive permissions: setup link, sign-in email change, and reactivation go through `ACCESS_GRANT` approval (owner decision SR-01, 2026-12-08) | Done — verified locally | `ApprovalIT.sensitiveAccountTakeoverPathsNeedIndependentApproval`. The setup link is returned once in the execution result (`setupToken`) because no production email channel exists (Section 2.13) |

### 2.4 Required environment settings

The running service refuses to start in the `production` profile when any of these is blank; the error lists every missing name (verified locally: "production start without settings fails listing all missing settings").

| # | Setting | Status | Notes |
|---|---|---|---|
| ENV-1 | `APP_DB_URL`, `APP_DB_USER`, `APP_DB_PASSWORD` | Required before deployment | Always required (also for `migrate`). URL must carry `sslmode` (Section 2.7) |
| ENV-2 | `APP_DATA_KEY`, `APP_LOOKUP_KEY` | Required before deployment | 32 random bytes each, Base64; must differ (refused if equal, G-09 fixed) |
| ENV-3 | `APP_ALLOWED_ORIGINS` | Required before deployment | Comma-separated `https` origins of storefront and dashboard; non-https refused. Depends on the domain (UBD-37) |
| ENV-4 | `APP_STORE_BASE_URL`, `APP_ADMIN_BASE_URL` | Required before deployment | `https` only. Depends on the domain (UBD-37) |
| ENV-5 | `APP_STAFF_SECOND_FACTOR` | Required before deployment | See Section 2.14 |
| ENV-6 | `APP_DB_MIGRATION_USER`, `APP_DB_MIGRATION_PASSWORD` | Required before deployment | Migration task only |
| ENV-7 | `SPRING_PROFILES_ACTIVE` | Required before deployment | Image default `production`; migration `production,migrate`; bootstrap `production,bootstrap`. `local`, `test`, `dev-notifications` are refused next to `production` |
| ENV-8 | `APP_STORAGE_MODE` | Done — prepared and verified locally (AWS-01) | `s3`. Production start refuses empty, `filesystem`, unknown values, S3 test credentials and a plain-HTTP endpoint. Requires `APP_S3_BUCKET`, `APP_S3_REGION`; `APP_S3_KEY_PREFIX=media/`. See Section 2.12 |
| ENV-9 | Optional tuning (`APP_DB_POOL_SIZE`, `APP_REPORTING_*`, `APP_NOTIFICATIONS_POLL_INTERVAL`, `APP_INVENTORY_LOW_STOCK_INTERVAL`) | Required before deployment (review only) | Defaults apply; size `APP_DB_POOL_SIZE` × instance count below the database connection limit |
| ENV-10 | Do not override `SERVER_PORT` in the container | Required before deployment | Image `EXPOSE` and `HEALTHCHECK` hard-code 8080 (G-11) |
| ENV-11 | Unsafe values refused at start-up | Done — verified locally | `cookie-secure=false`, Swagger/API docs, Flyway outside `migrate`, development profiles, storage other than `s3`, S3 emulator settings, missing or unencrypted email transport, equal keys, runtime user equal to `spring.flyway.user` (`ProductionSafetyCheckTest`, 14). AWS-01: six bad configurations each refused by the production image with the reason |
| ENV-12 | `APP_MAIL_TRANSPORT` (`smtp` or `disabled`) and, with `smtp`, `APP_MAIL_HOST`, `APP_MAIL_USERNAME`, `APP_MAIL_PASSWORD`, `APP_MAIL_FROM` | Required before deployment | AWS-01. Production refuses an empty or unknown transport and SMTP without TLS or credentials. Start with `disabled` until SES is ready (AWS-08) |

Full list with sources: [Backend Configuration Inventory](BACKEND_CONFIGURATION_INVENTORY.md).

### 2.5 Secrets

| # | Item | Status | Evidence / action |
|---|---|---|---|
| SEC-1 | No real secret in the repository or image | Done — verified locally | Git history scan; `.env` and `var/` ignored; `.env.example` holds placeholders only |
| SEC-2 | Store `APP_DB_PASSWORD`, `APP_DB_MIGRATION_PASSWORD`, `APP_DATA_KEY`, `APP_LOOKUP_KEY` in a secrets store (Secrets Manager or SSM Parameter Store SecureString) and inject at start | Required before deployment | Profile A (AWS-01 learning deployment): one root-only (`0600`) env file on the instance from `infrastructure/aws/backend.env.example`; the migration password is typed at run time, not stored. Profile B: Secrets Manager or SSM Parameter Store. Separate values per environment |
| SEC-3 | Generate fresh keys per environment; never reuse local `.env` values | Required before deployment | Losing `APP_DATA_KEY` makes staff TOTP secrets, queued setup links and pickup-code material unreadable: back the keys up as carefully as the database |
| SEC-4 | Key rotation procedure | Done — prepared and verified locally (AWS-01) | Data key: `APP_CRYPTO_DATAKEYID` and `APP_CRYPTO_RETIREDDATAKEYS_<id>` procedure in AWS_MANUAL_DEPLOYMENT_GUIDE.md. The lookup key has no versioned set (changing it invalidates outstanding tokens) |
| SEC-5 | Bootstrap passwords never in files, environment variables or task definitions | Required before deployment | BOOTSTRAP.md Section 5 |

### 2.6 TLS

| # | Item | Status | Evidence / action |
|---|---|---|---|
| TLS-1 | TLS terminates at the load balancer / reverse proxy; the service speaks HTTP on 8080 inside the private network | Required before deployment | AWS-01 Profile A: Nginx terminates TLS with a Let's Encrypt certificate (`infrastructure/aws/nginx/commerce.conf.template`, TLS 1.2/1.3); `nginx -t` passed locally with a self-signed test certificate. Needs the domain (UBD-37); no certificate was requested |
| TLS-2 | Redirect HTTP to HTTPS at the load balancer | Done — prepared and verified locally (AWS-01) | Template redirects HTTP to HTTPS (301) except the ACME challenge; observed locally |
| TLS-3 | Secure cookies and security headers are sent by the application | Done — verified locally | Production container: XSRF cookie `Secure; SameSite=Lax`; `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy: no-referrer`, CSP `default-src 'none'` |
| TLS-4 | HSTS reaches browsers | Required before deployment | AWS-01: observed through the Nginx template when `SERVER_TOMCAT_REMOTEIP_INTERNALPROXIES` matches Nginx (HSTS sent), and absent when it does not. Re-check on AWS |

### 2.7 Database TLS (`sslmode`)

| # | Item | Status | Evidence / action |
|---|---|---|---|
| DBTLS-1 | `APP_DB_URL` includes `sslmode=verify-full` with the database CA bundle available to the JVM driver | Done — prepared and verified locally (AWS-01); not enforced by code | `backend.env.example`: `sslmode=verify-full&sslrootcert=/etc/commerce/rds-ca/global-bundle.pem`; the Compose file mounts the RDS bundle read-only (C-3). Not refused at start-up (AWS01-04). Verified on AWS in AWS-04 |
| DBTLS-2 | Force TLS on the database server (for RDS: parameter `rds.force_ssl=1`) | Required before deployment | INFRASTRUCTURE.md 3.1 |

### 2.8 Trusted proxies and forwarded headers

| # | Item | Status | Evidence / action |
|---|---|---|---|
| PRX-1 | `server.forward-headers-strategy: native` in production | Done — verified locally (configuration) | `application-production.yml:10` |
| PRX-2 | Set `SERVER_TOMCAT_REMOTEIP_INTERNALPROXIES` (property `server.tomcat.remoteip.internal-proxies`) to a regular expression matching only the load balancer / reverse proxy addresses | Done — prepared and verified locally (AWS-01) | Profile A: Nginx has the fixed address `172.30.0.10`; `SERVER_TOMCAT_REMOTEIP_INTERNALPROXIES=172\.30\.0\.10`. Local check passed (G-05). Profile B: the load balancer subnets |
| PRX-3 | Proxy sets `X-Forwarded-For` and `X-Forwarded-Proto` (and does not pass client-supplied values through unchanged) | Done — prepared and verified locally (AWS-01) | Nginx template overwrites `X-Forwarded-For` with `$remote_addr` and sets `X-Forwarded-Proto` |
| PRX-4 | Verify after deployment that per-source limits see the real client address | Required before deployment | For example, sign-in per source (20 per 10 min) answers 429 for one client without affecting another |

### 2.9 Reverse proxy must block `/api/v1/internal`

| # | Item | Status | Evidence / action |
|---|---|---|---|
| INT-1 | Public listener does not route `/api/v1/internal/*` (answer 403/404 at the proxy) | Done — prepared and verified locally (AWS-01) | Nginx template: `/api/v1/internal/` → 404, only `/api/` and the two health probes proxied; observed locally. EXIF metadata still not stripped (SR-06) |
| INT-2 | Application port 8080 not reachable from the internet; only the proxy and the storefront server (image optimizer) reach it | Done — prepared and verified locally (AWS-01) (configuration) | Compose publishes only Nginx (80/443); backend uses `expose: 8080` on the private network. Security groups in AWS-03 |
| INT-3 | Verification request from the internet to `/api/v1/internal/...` is refused | Required before deployment | Add to post-deployment checks |

### 2.10 Health checks

| # | Item | Status | Evidence / action |
|---|---|---|---|
| HC-1 | `/actuator/health`, `/actuator/health/liveness`, `/actuator/health/readiness` answer 200 without details | Done — verified locally | Production container healthy in 6 s; health/readiness 200 |
| HC-2 | Every other actuator path and the API docs refuse | Done — verified locally | `info`, `env`, `metrics`, `prometheus`, `api-docs`, `swagger` → 401 directly; through Nginx every actuator path except liveness and readiness, and the API docs, → 404 (AWS-01) |
| HC-3 | Load balancer target health check on `/actuator/health/readiness` (includes the database) on port 8080 | Required before deployment | Profile A: Compose waits for the container health check before starting Nginx; Nginx proxies `/actuator/health/readiness` for external monitoring. Profile B: target group on readiness |
| HC-4 | Graceful shutdown: allow at least 30 s between stop signal and kill | Done — prepared and verified locally (AWS-01) | Compose `stop_grace_period: 40s`; local container stopped cleanly (exit 143) |

### 2.11 Backups and restore

| # | Item | Status | Evidence / action |
|---|---|---|---|
| BKP-1 | Logical backup and restore of the schema works | Done — verified locally (rehearsal) | Online `pg_dump` of the disposable smoke database restored into a disposable database: all 68 tables matched by row count and checksum except `scheduled_job_status` (updated live after the dump); 40 Flyway rows, 0 failed; ledger mismatches 0; grants preserved; the application started on the restored database, its audit-chain and ledger jobs succeeded, and it served products |
| BKP-2 | Automated database backups with point-in-time recovery in each AWS environment | Required before deployment | Retention per TGT-25 (proposed) |
| BKP-3 | First restore exercise on AWS before go-live and then periodically (TGT-26, proposed); record duration against TGT-23 (proposed) | Required before deployment | Restore to a new instance, point `APP_DB_URL` at it, start the application, check the audit-chain and ledger jobs |
| BKP-4 | Back up `APP_DATA_KEY` / `APP_LOOKUP_KEY` separately from the database | Required before deployment | A restored database is unusable for encrypted fields without the matching data key |
| BKP-5 | Backup retention and data location | Blocked by owner decision | UBD-29 (retention / data location) open |

### 2.12 Media storage

| # | Item | Status | Evidence / action |
|---|---|---|---|
| MED-1 | Production refuses filesystem and unknown storage values | Done — verified locally | G-02 fixed (`ProductionSafetyCheckTest`) |
| MED-2 | S3 object-storage adapter | Done — prepared and verified locally (AWS-01) | `S3MediaStorage` (AWS-01), 10 integration tests against S3Mock: keys under the prefix, content type, draft/published access, delete after commit, compensation on database failure, orphan clean-up limited to the prefix, 503 `STORAGE_UNAVAILABLE` on store failure. Amazon S3 itself verified in AWS-05 |
| MED-3 | Private, versioned, encrypted bucket; access through the task role, no access keys | Required before deployment | AWS-01: `infrastructure/aws/iam/` (role policy on `<bucket>/media/products/*`, TLS-only bucket policy, lifecycle); SSE-S3, Block Public Access, versioning in guide Section 7. Credentials from the EC2 instance profile (IMDSv2, hop limit 2); no access keys |

### 2.13 Email provider

| # | Item | Status | Evidence / action |
|---|---|---|---|
| MAIL-1 | Notification outbox: retries, permanent-failure handling, restart recovery, single claim across workers | Done — verified locally | Integration tests (including the new `NotificationOutboxIT.aPermanentFailureIsNotRetried`); 29 messages sent through Mailpit in the smoke run (21 en, 8 km) |
| MAIL-2 | Production email provider and sender adapter | Done — prepared and verified locally (AWS-01); SES approved by the owner 2026-12-08 | `SmtpEmailSender` (G-01 resolved), tested against a STARTTLS + AUTH SMTP server (`SmtpEmailSenderIT`). SES domain identity, DKIM/SPF/DMARC and sandbox exit in AWS-08. Guest channel remains UBD-25 |
| MAIL-3 | Never enable `dev-notifications` in a deployed environment | Done — verified locally | Refused next to `production` |

### 2.14 Second-factor policy

| # | Item | Status | Evidence / action |
|---|---|---|---|
| MFA-1 | `APP_STAFF_SECOND_FACTOR` must be set explicitly (`SENSITIVE_PERMISSIONS` or `ALL_STAFF`); no value turns it off | Done — verified locally (refusal when unset) | `ProductionSafetyCheck.java:88-93` |
| MFA-2 | Choose the value per environment | Blocked by owner decision | NFR-SEC-008 is proposed, not approved. `SENSITIVE_PERMISSIONS` is the value used locally and in tests |
| MFA-3 | Host clock synchronised (TOTP uses 30-second steps) | Required before deployment | Managed container platforms provide time sync; check on a self-managed host |

### 2.15 Logging and observability

| # | Item | Status | Evidence / action |
|---|---|---|---|
| LOG-1 | Structured JSON logs to stdout in production; correlation id (`X-Request-Id`) echoed and logged | Done — verified locally (configuration) | `application-production.yml:19-22`; no ERROR or PII observed in the acceptance-run log |
| LOG-2 | Ship stdout to a log service with a set retention (for example CloudWatch Logs) | Required before deployment | AWS-01: json-file rotation in Compose; CloudWatch agent or `awslogs` driver and log-group retention in the guide (monitoring section); policy `iam/ec2-cloudwatch-logs-policy.json` |
| LOG-3 | Alarms: 5xx rate, latency, unhealthy targets, database CPU/storage/connections, failed scheduled jobs (audit-chain, inventory-ledger), notification backlog | Required before deployment | INFRASTRUCTURE.md Section 6. There is no metrics endpoint exposed (actuator `health` only), so application signals come from logs, load balancer metrics and database metrics |
| LOG-4 | Who receives alerts | Blocked by owner decision | UBD-48 |
| LOG-5 | ACCESS_DENIED audit records capped at 10 per principal per 10 min, excess summarised by one log warning | Done — verified locally | `AuditIT.refusedRequestsAreAuditedWithinABoundPerPrincipal` (SR-05). See Section 2.17 for multi-instance behaviour |

### 2.16 Time zone

| # | Item | Status | Evidence / action |
|---|---|---|---|
| TZ-1 | Storage and database sessions in UTC | Done — verified locally (configuration) | `connection-init-sql: SET TIME ZONE 'UTC'`, Hibernate `jdbc.time_zone: UTC` |
| TZ-2 | Report day boundaries in `Asia/Phnom_Penh` (owner decision, Task 19A) | Done — verified locally | `APP_REPORTING_ZONE` default; report figures cross-checked against the database in the acceptance run |
| TZ-3 | Leave the container JVM zone at UTC (do not set `TZ` / `-Duser.timezone`) | Required before deployment | Identity maintenance cron uses the JVM zone; the audit-chain job is UTC; cart purge and inventory-ledger check hard-code `Asia/Phnom_Penh` (G-10, documented, harmless) |

### 2.17 Scaling notes (more than one instance)

| # | Item | Status | Evidence / action |
|---|---|---|---|
| SCL-1 | Sessions, abuse counters (throttle) and idempotency keys are stored in PostgreSQL and shared by all instances; no sticky sessions needed | Done — verified locally (design and tests) | Throttle reserves attempts atomically under a row lock (SR-03) |
| SCL-2 | Daily integrity jobs (`audit-chain-verification`, `inventory-ledger-check`) run once per tick across instances | Done — verified locally | `ScheduledJobs.runOnce` (F-19A-03); `ScheduledJobsIT.aSingleInstanceJobRunsOncePerTickAcrossInstances` |
| SCL-3 | Notification delivery is safe with several workers | Done — verified locally | `SKIP LOCKED` claims; each message claimed once |
| SCL-4 | ACCESS_DENIED audit cap is **per instance**: with N instances up to 10 × N records per principal per 10 min | Done — verified locally (single instance); accepted behaviour | Every request is still refused; only the audit volume scales with instances |
| SCL-5 | Argon2id hashing is bounded per instance (max(2, CPU count) concurrent; 503 `TRY_AGAIN` after 10 s) | Done — verified locally | Size instance CPU with sign-in load in mind |
| SCL-6 | Database connections: `APP_DB_POOL_SIZE` (default 10) × instances (+ migration/bootstrap tasks) must fit the database connection limit | Required before deployment | Local load test peaked at 11 connections for one instance |
| SCL-7 | Capacity on AWS | Required before deployment | The local load test (one laptop, everything on one machine) is **not** production capacity. Repeat a load test in the AWS staging environment if a capacity figure is needed |

### 2.18 Rollback

| # | Item | Status | Evidence / action |
|---|---|---|---|
| RB-1 | Keep the previous image tag and task/service definition; roll back by redeploying it | Required before deployment | AWS-01 guide rollback section: keep the previous tag (`BACKEND_IMAGE`), re-run `docker compose up -d` |
| RB-2 | Failed migration stops the deployment before new instances start; old version keeps running | Required before deployment | Order the deployment steps accordingly (handoff document) |
| RB-3 | Defect involving a migration: forward fix with a new migration (Flyway `clean` is disabled; no down migrations) | Required before deployment | INFRASTRUCTURE.md 4.1 |
| RB-4 | Data-level recovery from backup (point-in-time) as last resort | Required before deployment | Section 2.11 |

## 3. Caveats Found While Preparing This Checklist

| ID | Caveat | Effect | Recommendation |
|---|---|---|---|
| C-1 | The G-06 guard compares the runtime user with `spring.flyway.user`. Outside `local`/`migrate`, that property is not mapped from `APP_DB_MIGRATION_USER` (only `application-migrate.yml:15` and `application-local.yml:14` map it). In the running production service it is normally blank, so the guard only fires if `SPRING_FLYWAY_USER` is also supplied | Starting the service with `APP_DB_USER=commerce_owner` would not be refused by this check | Keep DB-4 as a deployment rule (runtime gets only `commerce_app`); verify on the database that the connected user of the service is `commerce_app` |
| C-2 | BOOTSTRAP.md shows `java -jar commerce-backend.jar`; the image uses `JarLauncher` from an extracted layout | Operators using the image must pass arguments to the container instead | **Resolved in AWS-01**: `bootstrap` service in `docker-compose.aws.yml` and container form in BOOTSTRAP.md |
| C-3 | The application must reach the database CA bundle for `verify-full`; the image does not contain it | `verify-full` fails until the file is provided | **Resolved in AWS-01**: the Compose file mounts the RDS global bundle read-only at `/etc/commerce/rds-ca/`; the guide downloads it (AWS-07) |

## 4. Open Business Dependencies Affecting Deployment

UBD-25 remainder (guest channel and contact verification; SES itself approved in AWS-01), UBD-37 (domain: origins, link bases, certificates), NFR-SEC-008 (second-factor value), UBD-29 (retention and data location), UBD-48 (alert recipients), bootstrap operator and identity check (BOOTSTRAP.md Section 5), EC2 architecture (owner undecided; both documented). The S3 adapter and the SMTP sender were built in AWS-01.

## 5. Revision History

| Version | Date | Author | Change |
|---|---|---|---|
| 1.0 | 2026-12-08 | Task 20A (backend acceptance) | First checklist from the Task 20A local verification and configuration review |
| 1.1 | 2026-12-08 | AWS-01 (deployment preparation) | S3 adapter, SMTP sender, RDS provisioning scripts, deployment Compose file and Nginx template, both CPU architectures; rows IMG-7, DB-3, ENV-8, ENV-12, SEC-4, TLS-2, DBTLS-1, PRX-2, PRX-3, INT-1, INT-2, HC-4, MED-2, MAIL-2 now prepared and verified locally; C-2, C-3 resolved. Nothing provisioned on AWS. |
