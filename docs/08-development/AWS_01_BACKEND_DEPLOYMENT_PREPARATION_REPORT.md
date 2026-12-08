# AWS-01 — Backend Deployment Preparation, Cloud Storage Integration and Final Remediation

## Document Control

| Field | Value |
|---|---|
| Document ID | DEV-AWS01 |
| Title | AWS-01 Backend Deployment Preparation Report |
| Version | 1.0 |
| Status | Draft — Pending Project Owner Review |
| Date | 2026-12-08 |
| Baseline | Commit `2692573` on `main` (Task 20A), in sync with `origin/main` at the start of AWS-01. All AWS-01 changes are uncommitted in the working tree |
| Related documents | [AWS Manual Deployment Guide](../09-deployment/AWS_MANUAL_DEPLOYMENT_GUIDE.md) (OPS-004), [AWS Deployment Handoff](../09-deployment/AWS_DEPLOYMENT_HANDOFF.md), [Deployment Readiness Checklist](BACKEND_DEPLOYMENT_READINESS_CHECKLIST.md), [Configuration Inventory](BACKEND_CONFIGURATION_INVENTORY.md), [Traceability Matrix](BACKEND_REQUIREMENTS_TRACEABILITY_MATRIX.md), [Findings Closure Matrix](BACKEND_FINDINGS_CLOSURE_MATRIX.md), [Task 20A Acceptance Report](TASK_20A_BACKEND_ACCEPTANCE_REPORT.md) |
| Approval | Not approved. |

> **Nothing was provisioned on AWS.** No account, resource, certificate, DNS record or SES identity was created; no AWS command was run; no price was looked up or stated. Every result below comes from the developer computer: unit and integration tests, Docker containers, an S3-compatible emulator (S3Mock), an SMTP test server (Mailpit) and disposable PostgreSQL databases. Nothing here proves behaviour on AWS.

## 1. Executive Summary

AWS-01 removed the technical blockers that Task 20A left open and prepared the backend for a manual, guided AWS deployment by the project owner.

**Built**

- **S3 media adapter** (`S3MediaStorage`, AWS SDK for Java 2.60.1). The file-system adapter is kept for local development.
- **Production SMTP sender** (`SmtpEmailSender`). The owner approved Amazon SES on 2026-12-08.
- **FR-INV-011 completed.** A stock reduction blocked by reservations now records an order exception for every affected order.
- **AC-ORD-001 crash-point verification.** Failure injection at 13 points of order placement, a killed database session, and lost-response retries.
- **Production start-up checks** for storage and email.

**Prepared for deployment**

- A Compose file for one EC2 instance and an Nginx/HTTPS template.
- RDS provisioning and verification scripts, rehearsed on PostgreSQL 18.7 as a non-superuser.
- IAM policy examples and an environment file containing placeholders only.
- Images for both CPU architectures.
- A step-by-step guide in phases AWS-02 to AWS-08.

**Owner decisions of 2026-12-08** (asked in AWS-01):

- FR-MIG-001 to FR-MIG-007 are deferred: the business starts with an empty database. FR-MIG-008 is met by entering data by hand.
- FR-STA-005 (configuring which operations are sensitive) is deferred.
- Amazon SES is approved.
- The EC2 architecture is not decided, so the guide documents both.

**Verification.** `./mvnw -B -ntp verify` passed with 422 tests (119 unit, 303 integration), 0 failures, 0 errors, 0 skipped, in 1 min 02 s.

**Gate A (functional completeness) is re-evaluated as passed, with conditions** (Section 18): every Release 1 requirement is now one of:
- implemented;
- blocked by a named business decision;
- explicitly deferred by the owner.

**Readiness.** The AWS learning deployment can start with AWS-02. The actual AWS deployment has not started. Production launch is not ready.

## 2. Baseline Verification

| Check | Result |
|---|---|
| Repository state at start | `git log`: HEAD `2692573` "Complete backend integration, security verification and acceptance (Task 20A)", up to date with `origin/main`; working tree clean apart from the two untracked `frontend/apps/*/AGENTS.md` files (not part of the project) |
| Regression baseline | No separate run was made at the start of AWS-01. The latest full run on the code committed as `2692573` was the Task 20A final run: `./mvnw -B -ntp verify`, 397 tests (117 unit, 280 integration), 0 failures, BUILD SUCCESS |
| Migrations at baseline | 39 versioned migrations, latest `202612081500` (also the state of the local development database before AWS-01) |
| Open items carried in | Task 20A Gate A not passed: FR-MIG-001 to 008, FR-STA-005, the FR-INV-011 part, AC-ORD-001. Deployment blockers: S3 adapter, email provider, proxy and database settings |

## 3. Files Created and Modified

**Backend: production code**

| File | Change |
|---|---|
| `backend/pom.xml` | AWS SDK BOM 2.60.1; `s3` (Netty and Apache HTTP clients excluded) and `url-connection-client` |
| `catalog/internal/S3MediaStorage.java` | New. S3 implementation of `MediaStorage` |
| `catalog/internal/MediaStorageConfiguration.java` | Rewritten. Builds the file-system or the S3 adapter; validates S3 settings at start-up |
| `catalog/internal/MediaProperties.java` | `app.media.s3.*` settings |
| `catalog/CatalogCodes.java` | `STORAGE_UNAVAILABLE` |
| `inventory/AdjustmentBlockedByReservations.java` | New public event |
| `inventory/internal/StockAdjustmentExecutor.java` | After a refused execution rolls back, records the block in a separate transaction and publishes the event |
| `ordering/internal/InventoryExceptionRecorder.java` | New. Records one `INVENTORY` order exception per affected order |
| `ordering/internal/OrderAdminService.java` | `ExceptionView.stockAdjustmentId` |
| `notification/internal/SmtpEmailSender.java` | New. Production SMTP sender |
| `notification/internal/EmailSender.java` | Javadoc |
| `shared/config/ProductionSafetyCheck.java` | Storage must be `s3` without emulator settings; explicit and encrypted email transport |
| `resources/application.yml`, `application-production.yml` | `APP_S3_*`, `APP_MAIL_TRANSPORT`, production SMTP properties |
| `resources/db/migration/V202612081510__ordering_add_inventory_order_exceptions.sql` | New, additive migration. No applied migration was changed |

**Backend: tests**

- New: `S3IntegrationTest` (base class), `S3MediaIT` (10), `InventoryExceptionIT` (7), `OrderPlacementCrashIT` (3), `SmtpEmailSenderIT` (2).
- Changed:
  - `ProductionSafetyCheckTest`: now 14 tests;
  - `FlywayMigrationIT`: the new version;
  - `DatabaseUpgradeIT`: 40 migrations, plus the new upgrade-from-Task-20A test.

**Deployment files (new, `infrastructure/aws/`)**

- `backend.env.example`
- `docker-compose.aws.yml`
- `nginx/commerce.conf.template`, `nginx/commerce-http-only.conf.template`
- `rds/01-create-roles-and-database.sql`, `rds/02-verify.sql`, `rds/03-rotate-password.sql`
- `iam/ec2-backend-media-policy.json`, `iam/ec2-trust-policy.json`, `iam/s3-bucket-policy.json`, `iam/s3-lifecycle.json`, `iam/ec2-cloudwatch-logs-policy.json`, `iam/README.md`

**Changed elsewhere**

- `infrastructure/docker/backend.Dockerfile`: the build stage runs on the build platform, for fast cross-architecture builds.
- `.env.example`: S3 section, including the local S3Mock option.

**Documentation**

- New: this report; `docs/09-deployment/AWS_MANUAL_DEPLOYMENT_GUIDE.md`.
- Updated:
  - PROJECT_STATUS.md, README.md
  - BACKEND_CONFIGURATION_INVENTORY.md, BACKEND_DEPLOYMENT_READINESS_CHECKLIST.md
  - BACKEND_REQUIREMENTS_TRACEABILITY_MATRIX.md, BACKEND_FINDINGS_CLOSURE_MATRIX.md
  - TASK_20A_BACKEND_ACCEPTANCE_REPORT.md (addendum)
  - INTEGRATION_DESIGN.md (media architecture), SECURITY_ARCHITECTURE.md
  - AWS_DEPLOYMENT_HANDOFF.md, BOOTSTRAP.md
  - API_SPECIFICATION.md, BACKEND_API_INVENTORY.md, BACKEND_FRONTEND_INTEGRATION_HANDOFF.md
  - DATA_DICTIONARY.md

## 4. S3 Adapter Architecture

| Aspect | Design |
|---|---|
| Port | Unchanged `MediaStorage` (`put`, `read`, `exists`, `delete`, `keysOlderThan`). `MediaService` and the endpoints did not change |
| Selection | `APP_STORAGE_MODE=s3` creates `S3MediaStorage`; `filesystem` creates the local adapter. Exactly one bean exists |
| Client | AWS SDK v2 `S3Client` with the URL-connection HTTP client (fewer dependencies than Netty or Apache) |
| Timeouts and retries | Connect 3 s, per attempt 20 s, per call 45 s; SDK standard retry strategy with at most 3 attempts (`APP_S3_*`) |
| Credentials | Default provider chain. On EC2 this is the instance profile through IMDSv2, which needs metadata hop limit 2 for containers. Fixed dummy credentials exist only for the emulator and are refused in production |
| Region, endpoint | Region required. Endpoint override and path-style addressing are for the emulator only; production refuses a plain-HTTP endpoint |
| Object keys | `<APP_S3_KEY_PREFIX>products/<product-id>/<media-id>.<jpg, png or webp>`, generated by the server. The database stores the key without the prefix |
| Validation at start-up | Bucket name, region and prefix format are checked; an invalid value stops start-up |
| Errors | `NoSuchKey` → "missing" (404 to the caller). Any other S3 or SDK error → 503 `STORAGE_UNAVAILABLE` with `Retry-After: 30`, plus a warning log naming the operation, HTTP status and error code |
| Lifecycle | The client is closed when the application stops |

## 5. Media Security and Consistency Strategy

**Security**

- **Private bucket.** Block Public Access is on, objects are encrypted with SSE-S3, and the bucket policy denies requests that do not use TLS.
- **No public URLs.** There are no pre-signed URLs and no public objects. The storefront image optimizer reads originals through the internal media endpoint over the private network, and the edge refuses `/api/v1/internal/` with 404.
- **Least-privilege role.** Put, Get and Delete are allowed only on `<bucket>/media/products/*`; List is allowed only with prefix `media/products/`.
- **No credentials in configuration.** No access key exists anywhere in the configuration.
- **Validated keys.** Client file names are never used. Every key is checked against the generated pattern before any call.

**Consistency**

| Situation | Behaviour | Test |
|---|---|---|
| Upload, then the database transaction fails | Object deleted after the rollback; if that delete fails, the orphan clean-up removes it later | `aDatabaseFailureAfterTheUploadRemovesTheObject` |
| Image deleted | Object deleted only after the database commit | `deletionRemovesTheObjectAfterCommit` |
| Orphans | The job lists only `<prefix>products/`, keeps referenced keys and keys younger than `orphan-grace`, and ignores objects that do not match the pattern | `orphanCleanUpRemovesOnlyUnreferencedApplicationObjects` |
| Store unavailable | 503 `STORAGE_UNAVAILABLE`; nothing is written to the database | `storeFailuresAnswerServiceUnavailable` |

## 6. Local S3-Compatible Test Results

`S3MediaIT` runs against an S3Mock container (`adobe/s3mock:5.2.3`). It is an emulator, not Amazon S3. Result: 10 tests, 0 failures. Each test:

| Test | Asserts |
|---|---|
| `theS3AdapterIsActive` | The S3 bean is the active `MediaStorage` |
| `uploadsAreStoredUnderAPrefixedServerKeyWithTheirTypeAndTheDatabaseKeepsTheBareKey` | Key under `it-media/products/...`, `Content-Type` stored, database row has the key without the prefix |
| `duplicateUploadsGetDistinctKeysAndInvalidFilesStoreNothing` | Two uploads, two keys; a rejected file creates no object |
| `unauthorizedUploadsStoreNothing` | 403 without `CATALOG_MANAGE`; no object |
| `publishedProductsServeTheirS3ImagesAndDraftsDoNot` | Internal endpoint serves published images only |
| `deletionRemovesTheObjectAfterCommit` | Object gone after the delete commits |
| `aMissingObjectAnswersNotFoundWithoutLeakingStorageDetails` | 404 with no bucket or key in the body |
| `aDatabaseFailureAfterTheUploadRemovesTheObject` | A database trigger forces failure; the object is removed |
| `orphanCleanUpRemovesOnlyUnreferencedApplicationObjects` | Only old, unreferenced, pattern-matching keys under the prefix are deleted |
| `storeFailuresAnswerServiceUnavailable` | Wrong bucket and unreachable endpoint → 503 `STORAGE_UNAVAILABLE`; invalid key refused |

The file-system adapter is unchanged and still covered by `MediaIT` and `FileSystemMediaStorageTest`, which pass in the full run.

## 7. FR-INV-011 Remediation

**Requirement.** AC-INV-008 says every order that holds a reservation for the SKU becomes an order exception. No prioritisation between customers is required, so no owner question was needed.

**Behaviour**

1. Executing an approved reduction that would take sellable stock below the reserved quantity still answers 409 `BLOCKED_BY_RESERVATIONS`. The problem now carries `affectedOrders` (a count). The adjustment stays APPROVED, and its transaction rolls back.
2. After the rollback has released its locks, a separate transaction does three things:
   - re-reads the adjustment and the balance, and continues only if the reduction is still approved and still blocked;
   - writes the audit record `STOCK_ADJUSTMENT_BLOCKED`;
   - publishes `AdjustmentBlockedByReservations`.

   Inventory does not depend on ordering (Spring Modulith rule); ordering listens to the event.
3. Ordering inserts one `INVENTORY` order exception per affected order, with `stock_adjustment_id`, and audits `ORDER_EXCEPTION_RAISED`. A unique index on (adjustment, order) makes retries harmless.
4. Nothing is cancelled and no reservation is released. Staff resolve the exceptions, for example by cancelling an order or by waiting for handover. Executing the adjustment again then applies it if it fits.

**Database.** Migration `V202612081510` is additive:
- nullable column `order_exception.stock_adjustment_id` with a foreign key;
- source `INVENTORY`;
- a check tying the source to the column;
- a partial unique index.

**Tests.** `InventoryExceptionIT`: 7 tests, 0 failures.

| Test | Asserts |
|---|---|
| `aReductionWithoutReservationsAppliesAndRaisesNothing` | Normal reduction unchanged |
| `aReductionThatFitsBesideReservationsAppliesAndRaisesNothing` | No false exception |
| `aBlockingReductionIsNotAppliedAndTheOneAffectedOrderBecomesAnException` | 409, balance unchanged, one exception with `stockAdjustmentId`, audit records |
| `everyAffectedOrderIsRecordedOnceHoweverOftenExecutionIsRetriedAndTheReductionAppliesAfterResolution` | Several orders, repeated execution, no duplicates; the reduction applies after staff cancel the orders |
| `onlyAuthorizedStaffAdjustAndSeeExceptions` | Permissions |
| `aConcurrentCheckoutAndReductionNeverBreakTheInvariant` | 4 rounds of concurrent checkout and execution; sellable ≥ reserved, ledger consistent |
| `aConcurrentHandoverAndReductionApplyOnceEach` | Concurrent `reservations.consume` and execution |

`DatabaseUpgradeIT.aTask20ADatabaseUpgradesInPlace` upgrades a database migrated to `202612081500` that already holds an order and a DELIVERY exception. The rows are preserved, and the new check is enforced.

## 8. AC-ORD-001 Verification

`OrderPlacementCrashIT`: 3 tests, 0 failures.

**Interruption at every step.** A PostgreSQL trigger raises an error when the step's statement runs. Points:
1. after the idempotency record;
2. before the order insert (after cart validation and pricing);
3. before the order lines;
4. after the order lines;
5. after the address;
6. after the payment record;
7. after the reservation;
8. after the ledger movement;
9. after the lifecycle event;
10. before the cart is cleared;
11. after the notification outbox row;
12. the last statement before commit;
13. **the COMMIT itself**, through a deferred constraint trigger.

At each point:
- the response is an error;
- there is no order, line, payment, reservation, movement, lifecycle event, notification or idempotency record;
- balances and the cart are unchanged.

After the trigger is removed, the same submission with the same key creates exactly one order.

**Killed database session.** A trigger holds the transaction inside `pg_sleep` after the payment insert. The test then kills the session with `pg_terminate_backend`, as the container superuser. Nothing persists, and the same submission then succeeds once. This reproduces the database side of a crash of the application process. **It is not a kill of the JVM**, and no process crash was executed.

**Lost response.** After a committed placement the client retries with the same key:
- sequentially: the original order is returned with `Idempotent-Replayed: true`;
- concurrently: exactly one order exists, with one reservation and one ledger movement.

## 9. Production Email Compatibility

- **Owner decision.** Amazon SES is approved as the email provider (SMTP interface). Guest messaging and contact verification (rest of UBD-25) stay open.
- **`SmtpEmailSender`**, active when `APP_MAIL_TRANSPORT=smtp` (not with `dev-notifications`):
  - UTF-8 MIME message;
  - sender address with an optional display name;
  - refuses a sender without `@` at start-up.
- **Transport security**
  - STARTTLS on 587 with `starttls.required=true` (default), or `smtps` on 465.
  - Authentication is on and server identity is checked.
  - Timeouts are 10 s.
- **Failure mapping to the existing outbox**

  | Failure | Category | Retried? |
  |---|---|---|
  | Invalid message | `INVALID_MESSAGE`, permanent | No |
  | Every recipient rejected | `RECIPIENT_REJECTED`, permanent | No |
  | Authentication failure | `CHANNEL_AUTHENTICATION`, temporary | Yes |
  | Other send failure | `CHANNEL_UNAVAILABLE`, temporary | Yes |

  Retries, leases and manual resend are unchanged.
- **Production start-up refuses:**
  - a transport other than `smtp` or `disabled`;
  - SMTP without host, credentials or sender;
  - plain SMTP without required STARTTLS.
- **Tests.** `SmtpEmailSenderIT`: 2 tests, 0 failures, against Mailpit configured with a TLS certificate, required STARTTLS and authentication.
  - `sendsOverStartTlsWithAuthenticationAndTheSenderName`: the message arrives with sender name, UTF-8 subject and body.
  - `failuresAreClassifiedForTheOutboxRetry`: wrong password → temporary; a client that requires STARTTLS is refused by a plain server.
- **Not built.** SES bounce and complaint processing (AWS01-05). SES's account-level suppression list applies. Delivery through real SES is checked in AWS-08.

## 10. RDS Compatibility Assessment

| Topic | Finding |
|---|---|
| Engine version | The backend is developed and tested on PostgreSQL 18.7. AWS's "What's New" and RDS release notes list RDS for PostgreSQL 18 minor versions 18.1 to 18.7 (web search on 2026-12-08). The owner should choose the newest 18.x offered in the region |
| Extensions | `citext` and `pg_trgm` (the only ones used) are trusted extensions on RDS; `commerce_owner` can create them as database owner |
| Superuser | The RDS master is not a real superuser. The scripts need only `CREATEROLE` and `CREATEDB`. On PostgreSQL 16+ the master must hold `commerce_owner` with `SET` to create a database owned by it: `GRANT commerce_owner TO <master> WITH SET TRUE` |
| Roles | `commerce_owner` owns the database and schema and runs migrations. `commerce_app` is the runtime role (no DDL), with grants from `afterMigrate__grants.sql`. Both are unchanged |
| Time zone, search path | Database default `UTC`; `search_path` set per role. The application also sets UTC per session |
| TLS | `sslmode=verify-full` with the RDS global CA bundle mounted read-only; `rds.force_ssl=1` in a custom parameter group |
| Flyway | Migrations use no superuser-only statements. `lock_timeout` is set in migrations. `flyway clean` is disabled |
| Rehearsal | `01-create-roles-and-database.sql` was run on PostgreSQL 18.7 as a non-superuser role with `CREATEROLE CREATEDB`, exit 0. The production image's migration task then applied 40 migrations as `commerce_owner`. `02-verify.sql` returned: version 18.7, UTC, citext 1.8, pg_trgm 1.6, 40 of 40 successful (latest `202612081510`), 0 objects owned by `commerce_app`, and `false` for each of runtime create, audit update and history write |
| Limits of the rehearsal | Not RDS. Parameter groups, `rds.force_ssl`, the RDS CA, storage autoscaling and backups are checked in AWS-04 |

## 11. Database Migration Procedure

The procedure is in the guide, Sections 6.2, 8.3 and 13:

1. Run `01-create-roles-and-database.sql` once as the master user from the EC2 instance, with a throwaway `psql` container and `sslmode=verify-full`. The new passwords are read with `read -rs` and passed as `psql` variables. They do not appear in the script, in shell history or on disk.
2. Check with `02-verify.sql`.
3. Run the migration with the one-off Compose service: `docker compose -f docker-compose.aws.yml run --rm migrate`.
   - Profiles `production,migrate`; identity `commerce_owner`.
   - The password is passed from the operator's shell for that one command only. It is never written to the env file.
4. Start the backend. It validates the schema and refuses to start if a migration is pending or differs.
5. Every later release repeats step 3 before step 4. Migrations are expand-and-contract, so the previous image keeps working.

**Upgrades verified in AWS-01**

- `DatabaseUpgradeIT` upgrades a Task 20A database in place and keeps the data.
- `scripts/dev.sh backend` applied `202612081510` to the existing development database: 39 → 40, all successful, readiness UP.
- Public endpoints answered 200, and the process was then stopped.

## 12. Configuration Inventory

Full details are in [BACKEND_CONFIGURATION_INVENTORY.md](BACKEND_CONFIGURATION_INVENTORY.md) version 1.2. New in AWS-01:

| Variable | Production value |
|---|---|
| `APP_STORAGE_MODE` | `s3` (required) |
| `APP_S3_BUCKET`, `APP_S3_REGION` | Bucket and region (required with `s3`) |
| `APP_S3_KEY_PREFIX` | `media/` (matches the IAM policy) |
| `APP_S3_ENDPOINT`, `APP_S3_PATH_STYLE`, `APP_S3_TEST_CREDENTIALS` | Empty / `false` / `false`. Emulator settings are refused |
| `APP_S3_CONNECT_TIMEOUT`, `APP_S3_REQUEST_TIMEOUT`, `APP_S3_CALL_TIMEOUT`, `APP_S3_MAX_ATTEMPTS` | Defaults |
| `APP_MAIL_TRANSPORT` | `disabled` until SES is ready, then `smtp` (required) |
| `APP_MAIL_HOST`, `APP_MAIL_PORT`, `APP_MAIL_PROTOCOL`, `APP_MAIL_STARTTLS_REQUIRED` | SES SMTP endpoint of the region, `587`, `smtp`, `true` |
| `APP_MAIL_USERNAME`, `APP_MAIL_PASSWORD` | SES SMTP credentials (the password is a secret) |
| `APP_MAIL_FROM`, `APP_MAIL_FROM_NAME` | Verified sender, display name |
| `SERVER_TOMCAT_REMOTEIP_INTERNALPROXIES` | `172\.30\.0\.10` (Profile A) |
| `APP_DB_URL` | `...?sslmode=verify-full&sslrootcert=/etc/commerce/rds-ca/global-bundle.pem` |

`infrastructure/aws/backend.env.example` contains only placeholders such as `<rds-endpoint>` and `<generate: openssl rand -base64 32>`. It contains no value that works.

## 13. Docker Deployment Preparation

| Item | Result |
|---|---|
| Image | Same Dockerfile. The build stage runs on the build machine's platform (`--platform=$BUILDPLATFORM`); only the JRE stage is target-specific |
| ARM64 (Graviton) | Built natively in about 25 s; started; ready |
| AMD64 | Built with `docker buildx --platform linux/amd64` in about 22 s. Under emulation it started and became ready in about 18 s; `uname -m` = `x86_64` |
| Runtime hardening (Compose) | uid 10001, read-only root file system, `/tmp` tmpfs, `cap_drop: ALL`, `no-new-privileges`, memory and CPU limits, `stop_grace_period: 40s`, log rotation |
| Production container | Healthy; liveness and readiness UP; `/actuator/env` and `/v3/api-docs` → 401 directly |
| Start-up refusals | Six unsafe configurations each exited 1 with the reason: empty storage, S3 test credentials, plain-HTTP S3 endpoint, missing email transport, missing bucket, SMTP without sender |
| Shutdown | Graceful on SIGTERM (exit 143) |
| Bootstrap | `--step=owner` with the password on stdin created the owner (audit `STAFF_BOOTSTRAPPED`, actor SYSTEM); a second run exited 1 |
| Compose | `docker compose -f infrastructure/aws/docker-compose.aws.yml config -q` is valid, with and without the `ops` profile. Services: `backend`, `nginx`, `migrate` (ops), `bootstrap` (ops). Only Nginx publishes ports (80, 443); 8080 is only exposed inside the private network |
| Transfer | Without a registry: `docker save`, copy, `docker load` (guide Section 8.1). No pipeline was built |

## 14. Nginx Configuration

**Templates**

- `commerce.conf.template` is the HTTPS configuration.
- `commerce-http-only.conf.template` is used only to obtain the first Let's Encrypt certificate (webroot).
- The host name comes from `${API_HOST}`, which the official image substitutes. **No domain was invented**, and no certificate was requested.

**Routing observed locally** (nginx 1.30, self-signed test certificate, the real backend container)

| Request | Result |
|---|---|
| `GET /api/v1/public/categories` | 200 |
| `/api/v1/internal/...` | 404 |
| `/actuator/health/readiness`, `/actuator/health/liveness` | 200 |
| `/actuator/health`, `/actuator/env`, any other actuator path | 404 |
| `/v3/api-docs`, `/swagger-ui/...` | 404 |
| `/` | 404 |
| HTTP | 301 to HTTPS; the ACME challenge path is served |

**Settings**

- TLS 1.2 and 1.3.
- `client_max_body_size 12m`, slightly above the 11 MB request limit.
- Proxy timeouts set.
- `X-Forwarded-For` replaced with the client address; `X-Forwarded-Proto` set.
- No `add_header`: the application's security headers appear exactly once, and the XSRF cookie is `Secure`.

**Checks**

- `nginx -t` reports a valid configuration.
- **Proxy trust check.** With `SERVER_TOMCAT_REMOTEIP_INTERNALPROXIES` matching Nginx's fixed address, HSTS is sent, so the request is treated as HTTPS. With a non-matching value it is not.

## 15. IAM Policy Summary

These are examples in `infrastructure/aws/iam/`. Each JSON file has placeholders such as `<bucket-name>`, `<account-id>` and `<region>`.

| Policy | Grants |
|---|---|
| `ec2-trust-policy.json` | EC2 may assume the backend role |
| `ec2-backend-media-policy.json` | `s3:PutObject`, `s3:GetObject`, `s3:DeleteObject` on `arn:aws:s3:::<bucket>/media/products/*`; `s3:ListBucket` on the bucket only with `s3:prefix` `media/products/*`. Nothing else |
| `s3-bucket-policy.json` | Denies every request without TLS (`aws:SecureTransport` false) |
| `s3-lifecycle.json` | Expires non-current versions and aborts incomplete multipart uploads |
| `ec2-cloudwatch-logs-policy.json` | Create and put log events in the application's log group only |
| SES (guide Section 10.1) | The SES console's "Create SMTP credentials" creates a dedicated IAM user with only the SES send permission. Its SMTP password is not an AWS access key and is used only by the backend |

There is no `*` resource for S3, no administrator policy and no long-term key for the application.

## 16. Security Verification

- **Unchanged.** CSRF, the credentialed CORS allow-list (no wildcard), cookies, sessions, second factor, approvals and the authentication architecture. Their tests pass in the full run.
- **New controls.** S3 least privilege and credential-free access; SMTP with required TLS; production refusal of emulator and unencrypted settings; edge routing; proxy pinning. Details are in [SECURITY_ARCHITECTURE.md](../04-system-architecture/SECURITY_ARCHITECTURE.md) Section 15G.
- **Dependency scan (OSV, 2026-12-08).**
  - Runtime Maven dependencies: 167 packages, including 30 AWS SDK modules, 0 known advisories.
  - Runtime image (Alpine 3.24.4): 49 source packages, 0 advisories.
- **Secret scan (gitleaks)** over the working tree, including untracked files: 33 findings, none in a file that would be committed.
  - 26 in ignored frontend `node_modules`.
  - 7 in the ignored local `.env`.
  - The new files contain only placeholders.
- **Findings.** AWS01-01 to AWS01-08 are listed in the closure matrix, Section 3.11. None is critical or high.

## 17. Actual Automated Test Results

| Run | Command | Result | Duration |
|---|---|---|---|
| Final full regression | `cd backend && ./mvnw -B -ntp verify` | BUILD SUCCESS. Surefire 119 tests, 0 failures, 0 errors, 0 skipped. Failsafe 303 tests, 0 failures, 0 errors, 0 skipped. Total 422 | 1 min 02 s |
| Previous full run (same day) | Same | BUILD FAILURE: 302 integration tests, 3 failures. Migration counts were pinned at 39 in `FlywayMigrationIT` and `DatabaseUpgradeIT`. Expectations were updated to 40, and the upgrade-from-Task-20A test was added | 1 min 11 s |
| New classes (inside the final run) | — | `S3MediaIT` 10, `InventoryExceptionIT` 7, `OrderPlacementCrashIT` 3, `SmtpEmailSenderIT` 2, `ProductionSafetyCheckTest` 14, `DatabaseUpgradeIT` + `FlywayMigrationIT` 20, `ModularityTest` 3: all passed | — |
| Development start | `scripts/dev.sh backend` | Applied 1 migration (`202612081500` → `202612081510`), started in 2.7 s, readiness 200, public categories and products 200; stopped afterwards | — |
| Clean install | `FlywayMigrationIT` (empty database) and the RDS rehearsal | 40 migrations | — |
| Upgrade | `DatabaseUpgradeIT.aTask20ADatabaseUpgradesInPlace`, plus the development database | Passed | — |
| Nginx syntax | `nginx -t` in `nginx:1.30-alpine` | OK | — |
| Compose validity | `docker compose ... config -q` | Exit 0 | — |

**Notes**

- During development, failures of the new tests were fixed before the final run; Section 3 of the closure matrix lists the causes.
- No backend source or test file changed after the final run.
- The HTTP acceptance workflows of Task 20A (124 steps) were **not** re-run in AWS-01. Their API behaviour is covered by the integration suite above.

## 18. Acceptance Gate Re-evaluation

| Gate | Task 20A | AWS-01 | Evidence |
|---|---|---|---|
| A — Functional completeness | Not passed | **Passed, with conditions** | FR-INV-011 and AC-ORD-001 are implemented and verified. FR-MIG-001 to 007 and FR-STA-005 are explicitly deferred by the owner (2026-12-08); FR-MIG-008 is met. Every Release 1 requirement is now implemented, blocked by a named business decision, or explicitly deferred by the owner. Conditions: the blocked items (Section 19) are not done, and three Release 2 requirements (FR-CAT-013, FR-SUP-006, FR-DLV-013) remain "Not implemented" as they are outside Release 1 |
| B — Security | Passed | **Passed** | No critical or high defect; scans clean; new controls tested (Section 16) |
| C — Database integrity | Passed | **Passed** | Additive migration; clean install, in-place upgrade and RDS-like rehearsal; constraints and unique index tested |
| D — Integration | Passed | **Passed** | Task 20A workflows (not re-run) plus the new integration tests for S3, SMTP, inventory exceptions and crash points |
| E — Automated verification | Passed | **Passed** | 422 tests, 0 failures, 0 skipped |
| F — Performance | Passed, with limitations | **Passed, with limitations** | Unchanged. S3 and SES latency are not measured; there is no AWS capacity figure |
| G — Documentation | Passed | **Passed** | Documents updated (Section 3); counts recomputed by script |
| H — Deployment preparation | Passed | **Passed** | Guide AWS-02 to AWS-08, deployment files, rehearsals; no prices invented; nothing provisioned |
| I — Business-policy readiness | Passed | **Passed** | Owner decisions recorded; remaining decisions listed (Section 19) |

**Readiness classifications**

| Area | Status | Reason |
|---|---|---|
| 1. Backend development completion | **Ready** | Release 1 backend complete, apart from owner-deferred items and items blocked by named business decisions |
| 2. Local integration acceptance | **Ready** | Full regression green; gates B to I passed; gate A passed with conditions |
| 3. AWS learning deployment preparation | **Ready** | Guide, files and local rehearsals complete. The owner can start AWS-02. AWS-07 (HTTPS) needs a domain the owner controls (UBD-37). Without HTTPS the secure cookies, and so sign-in, cannot work |
| 4. Actual AWS deployment | **Not started** | AWS-01 provisions nothing, by design. Completed only after AWS-02 to AWS-08 and the deployed verification checklist (guide Section 10.3) |
| 5. Production launch | **Not ready** | Profile B infrastructure (multi-AZ, ALB, Secrets Manager, alarms), SES production access, the domain, the open business decisions, formal document approval and a restore test on AWS are outstanding |
| 6. Frontend integration | **Ready** | APIs stable and documented. AWS-01 adds only `stockAdjustmentId`, `affectedOrders` and `STORAGE_UNAVAILABLE` |

## 19. Remaining Business-Policy Decisions

| Decision | Effect |
|---|---|
| UBD-25 remainder | No guest messages; no contact verification at registration |
| UBD-37 domain | Origins, link bases, certificate, SES domain identity |
| NFR-SEC-008 | `APP_STAFF_SECOND_FACTOR` value per environment |
| UBD-29 | Retention and data location (backups, logs, personal data) |
| UBD-48 | Who receives alerts |
| UBD-16, UBD-45 | Guest order tracking and guest after-sales |
| ORDER_VIEW for Business Owner and Administrator (F-16A-05) | Order screens and alerts for those roles |
| Bootstrap operator and identity check (BOOTSTRAP.md Section 5) | Who runs the first-owner command |
| SR-06 EXIF stripping | Whether to strip image metadata (engineering task, needs a decision on priority) |
| EC2 CPU architecture | ARM64 or AMD64. Both are documented; choose in AWS-03 |
| Commercial launch decisions | PROJECT_STATUS Section 10 |

No AWS-01 decision was recorded as owner-approved unless the owner answered it on 2026-12-08.

## 20. Remaining Deployment Blockers

| Blocker | Where it is resolved |
|---|---|
| AWS account, billing alarm, region | AWS-02 (owner) |
| VPC, security groups, EC2 instance with IMDSv2 (hop limit 2) and the instance role | AWS-03 |
| RDS instance, `rds.force_ssl`, provisioning scripts, backups | AWS-04 |
| S3 bucket, policies, role permissions | AWS-05 |
| Image transfer, environment file with fresh keys, migration, bootstrap | AWS-06 |
| Domain (UBD-37), DNS, Let's Encrypt certificate, Nginx | AWS-07 |
| SES identity, DKIM, SPF, DMARC, production access; CloudWatch logs and alarms; deployed verification | AWS-08 |
| Profile B (production) components | After the learning deployment; not designed in detail here |

## 21. Manual AWS Deployment Roadmap

The details are in [AWS_MANUAL_DEPLOYMENT_GUIDE.md](../09-deployment/AWS_MANUAL_DEPLOYMENT_GUIDE.md). Every phase has:
- a learning objective and prerequisites;
- console actions and terminal commands;
- placeholders and expected results;
- verification steps and common failures;
- security notes, cost considerations (no prices) and clean-up.

| Phase | Outcome |
|---|---|
| AWS-02 | Account secured (root MFA, administrator user), budget alarm, region chosen |
| AWS-03 | Security groups and an EC2 instance (ARM64 or AMD64) with Docker, IMDSv2 and the backend role |
| AWS-04 | RDS for PostgreSQL 18 (Single-AZ), forced TLS, roles and database created, backups on |
| AWS-05 | Private S3 bucket with encryption, versioning, TLS-only policy, lifecycle; role policy attached |
| AWS-06 | Image loaded, environment configured, migration run, backend started, first staff bootstrapped |
| AWS-07 | DNS record, certificate, Nginx HTTPS, edge routing verified |
| AWS-08 | SES configured and tested, logs and alarms, the deployed verification checklist |

After AWS-08 the guide also covers rollback (Section 15), cleanup in dependency order (Section 16) and cost review (Section 17).

## 22. Suggested Git Commit Message

```
Prepare backend for manual AWS deployment and resolve remaining technical blockers (AWS-01)
```

AWS-01 stops here.
- No AWS resource was provisioned, nothing was deployed, and no frontend work was started.
- No payment, refund, CI/CD or infrastructure-as-code work was done.
- No commit was made.

The project owner's review is awaited.

## Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-08 | Created in AWS-01. Not approved. |
