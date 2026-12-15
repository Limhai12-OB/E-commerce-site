# Backend Configuration Inventory

## Document Control

| Field | Value |
|---|---|
| Document ID | DEV-CFG |
| Title | Backend Configuration Inventory |
| Version | 1.3 |
| Status | Draft — Pending Project Owner Review |
| Phase | Task 20A — Backend acceptance |
| Date | 2026-12-08 |
| Source baseline | Commit `1650636` (working tree clean apart from untracked frontend `AGENTS.md` files). Read: `backend/src/main/resources/application*.yml` (7 files), `META-INF/spring.factories`, the `@ConfigurationProperties` classes (`AppProperties`, `MediaProperties`, `PickupProperties`), every `@Value` / `@Scheduled("${…}")` placeholder in `backend/src/main/java`, `.env.example`, `docker-compose.yml`, `infrastructure/docker/backend.Dockerfile`, `scripts/dev.sh`, `scripts/e2e-stack.sh` |
| Related documents | [Infrastructure](../09-deployment/INFRASTRUCTURE.md) Section 2.5, [Bootstrap](../09-deployment/BOOTSTRAP.md), [Security Architecture](../04-system-architecture/SECURITY_ARCHITECTURE.md), [Testing Strategy](TESTING_STRATEGY.md) |
| Method | Version 1.0: static reading of code and configuration of `1650636`. Version 1.1: status of the gaps after the Task 20A fixes (Section 4.3a), verified by tests and by starting the production image (TASK_20A_BACKEND_ACCEPTANCE_REPORT.md Section 21). Version 1.2: AWS-01 adapters and deployment files (AWS_01_BACKEND_DEPLOYMENT_PREPARATION_REPORT.md). |
| Approval | Not approved. Proposed targets (TGT-xx, NFR-SEC-008) quoted here are not business decisions. |

## 1. Conventions

**Profiles.** The backend has these Spring profiles (there is no profile called `prod`; the production profile is `production`):

| Profile | File | Purpose |
|---|---|---|
| (default) | `application.yml` | Shared values; credentials have no defaults |
| `local` | `application-local.yml` | Developer computer; reads `.env`; runs Flyway on start; Swagger on; `cookie-secure` may be false |
| `test` | `application-test.yml` | Automated tests (Testcontainers supplies database and keys at runtime) |
| `production` | `application-production.yml` | Every deployed AWS environment (Test/staging and Production). Set by default in the image (`backend.Dockerfile:27`) |
| `migrate` | `application-migrate.yml` | One-off Flyway task (`production,migrate` or `local,migrate`); no web server, exits |
| `bootstrap` | `application-bootstrap.yml` | One-off first-owner/administrator command; no web server, no jobs |
| `dev-notifications` | `application-dev-notifications.yml` | Mailpit SMTP sender; refused next to `production` |

**Environment columns.** *Local* = `local` profile. *Test* = automated tests (`test` profile, CI). *Staging* = an AWS Test or staging environment running the `production` profile (INFRASTRUCTURE.md Section 3.3); requirements equal Production. *Prod* = Production. "Req" = must be supplied; "opt" = optional, default applies; "—" = not used.

**Environment variable names.** Where a YAML file maps a property to a named variable (for example `${APP_DB_URL}`) that name is given. Other properties can still be set through Spring Boot relaxed binding (upper case, `.` → `_`, `-` removed), for example `app.security.sessions.staff-idle` → `APP_SECURITY_SESSIONS_STAFFIDLE`; these are shown in *italics*.

**Defaults.** A default is shown only if it is safe to rely on. Secrets never have a default; the example column uses placeholders such as `<from-secrets-manager>`. No value in this document is a real credential.

**Validation vocabulary.** *Fails start-up* = the process exits before serving traffic, with the cited code throwing. *Fails on use* = start-up succeeds; the feature fails when called. *Silent* = no check found.

**Deployment dependency.** The AWS service the value comes from, per INFRASTRUCTURE.md Section 3.1 (proposed): Secrets Manager (via ECS task role), RDS for PostgreSQL 18, S3, ALB, CloudWatch. Since AWS-01 the owner has approved Amazon SES (SMTP) as the email provider (2026-12-08). The AWS-01 learning deployment (Profile A) uses one EC2 instance with a Compose file instead of ECS, and a placeholder environment file instead of Secrets Manager (`infrastructure/aws/`, AWS_MANUAL_DEPLOYMENT_GUIDE.md).

## 2. Inventory Tables by Group

### 2.1 Database (runtime connection, pool)

| Property | Env var | Purpose | Local | Test | Staging | Prod | Default | Secret | Validation | Example | Deployment dependency |
|---|---|---|---|---|---|---|---|---|---|---|---|
| `spring.datasource.url` | `APP_DB_URL` | JDBC URL of the runtime connection | opt (local default `jdbc:postgresql://localhost:5432/commerce`, `application-local.yml:10`) | supplied by Testcontainers | Req | Req | none in `application.yml:13` | No (but reveals topology) | Production: `RequiredProductionSettings` refuses blank (`RequiredProductionSettings.java:23,59-71`), before any bean. Other profiles: unresolved placeholder fails data source creation. No check of `sslmode` | `jdbc:postgresql://<rds-endpoint>:5432/commerce?sslmode=verify-full` | RDS endpoint |
| `spring.datasource.username` | `APP_DB_USER` | Restricted runtime role `commerce_app` | opt (local default `commerce_app`, `application-local.yml:11`) | Testcontainers | Req | Req | none (`application.yml:14`) | No | As above (`RequiredProductionSettings.java:23`). Nothing checks that it differs from the migration owner | `commerce_app` | RDS role created by migration/DBA |
| `spring.datasource.password` | `APP_DB_PASSWORD` | Password of `commerce_app` | Req (generated by `scripts/dev.sh setup`, `dev.sh:64`) | Testcontainers (random, `PostgresIntegrationTest.java:38`) | Req | Req | none (`application.yml:15`) | **Yes** | As above | `<from-secrets-manager>` | Secrets Manager (RDS secret) |
| `spring.datasource.hikari.maximum-pool-size` | `APP_DB_POOL_SIZE` | Connection pool size | opt | opt | opt | opt | `10` (`application.yml:18`) | No | Silent (Hikari rejects < 1) | `10` | Sized against RDS `max_connections` × tasks |
| `spring.datasource.hikari.pool-name` | — | Pool name in logs/metrics | fixed `commerce-app` (`application.yml:17`) | | | | | No | — | — | — |
| `spring.datasource.hikari.connection-init-sql` | — | Forces DB session time zone UTC | fixed `SET TIME ZONE 'UTC'` (`application.yml:21`) | | | | | No | — | — | — |
| `spring.jpa.hibernate.ddl-auto` | — | Hibernate only validates mapped entities | fixed `validate` (`application.yml:26`) | | | | | No | Mismatch fails start-up | — | — |
| `spring.jpa.properties.hibernate.default_schema` / `jdbc.time_zone` | — | Schema `commerce`, UTC | fixed (`application.yml:29-31`) | | | | | No | — | — | — |
| `spring.jpa.open-in-view` | — | Disabled | fixed `false` (`application.yml:23`) | | | | | No | — | — | — |

### 2.2 Flyway and the migration user

| Property | Env var | Purpose | Local | Test | Staging | Prod | Default | Secret | Validation | Example | Deployment dependency |
|---|---|---|---|---|---|---|---|---|---|---|---|
| `spring.flyway.enabled` | *`SPRING_FLYWAY_ENABLED`* | Whether migrations run on start | `true` (`application-local.yml:13`) | `true` (`application-test.yml:5`) | `false`, except `migrate` task | `false` (`application-production.yml:5`); `true` in `migrate` (`application-migrate.yml:14`) | `false` (`application.yml:35`) | No | Production with Flyway enabled outside `migrate` fails start-up before any bean (`RequiredProductionSettings.java:53-55`) and again in `ProductionSafetyCheck.java:57-59` | `false` | — |
| `spring.flyway.user` | `APP_DB_MIGRATION_USER` | Schema owner `commerce_owner` used by Flyway only | opt (default `commerce_owner`, `application-local.yml:14`) | Testcontainers | Req for `migrate` task | Req for `migrate` task | none (`application-migrate.yml:15`) | No | `production,migrate`: blank fails start-up (`RequiredProductionSettings.java:27,64-66`) | `commerce_owner` | RDS role |
| `spring.flyway.password` | `APP_DB_MIGRATION_PASSWORD` | Password of schema owner | Req (generated, `dev.sh:62`) | Testcontainers | Req for `migrate` task only; must **not** be given to the running service | same | none (`application-local.yml:15`, `application-migrate.yml:16`) | **Yes** | As above | `<from-secrets-manager>` | Secrets Manager; only the migration task definition reads it |
| `spring.flyway.schemas`, `default-schema`, `create-schemas`, `baseline-on-migrate`, `validate-on-migrate`, `out-of-order`, `clean-disabled` | — | Fixed migration safety settings | fixed (`application.yml:36-42`; `clean-disabled: true`, `out-of-order: false`) | | | | | No | — | — | — |
| (validator) | — | Running production app validates applied migrations with its own credentials | — | — | active | active (`@Profile("production & !migrate")`, `FlywaySchemaValidator.java:19`) | | | Pending or differing migrations fail start-up (`FlywaySchemaValidator.java:40-43`) | — | — |

### 2.3 Sessions

| Property | Env var | Purpose | Default | Secret | Validation | Notes |
|---|---|---|---|---|---|---|
| `spring.session.timeout` | *`SPRING_SESSION_TIMEOUT`* | Idle limit of a not-signed-in session (CSRF token only) | `30m` (`application.yml:46`) | No | Binding error fails start-up | Signed-in sessions set their own limit (below) |
| `spring.session.jdbc.table-name` / `initialize-schema` | — | JDBC sessions in `commerce.spring_session`; schema from Flyway | fixed (`application.yml:48-49`) | No | — | Store is PostgreSQL (no Redis, ADR-004) |
| `spring.session.jdbc.cleanup-cron` | *`SPRING_SESSION_JDBC_CLEANUPCRON`* | Spring Session expired-row cleanup | Spring default (every minute); `-` (off) in `migrate`/`bootstrap` (`application-migrate.yml:8`, `application-bootstrap.yml:8`) | No | — | Runs on every instance; idempotent delete |
| `app.security.sessions.customer-idle` | *`APP_SECURITY_SESSIONS_CUSTOMERIDLE`* | TGT-15 (proposed) | `60m` (`AppProperties.java:74`) | No | `@NotNull`, `@Validated` record: invalid duration fails start-up | |
| `app.security.sessions.customer-absolute` | *…_CUSTOMERABSOLUTE* | TGT-15 | `24h` (`AppProperties.java:75`) | No | same | |
| `app.security.sessions.staff-idle` | *…_STAFFIDLE* | TGT-16 | `15m` (`AppProperties.java:76`) | No | same | |
| `app.security.sessions.staff-absolute` | *…_STAFFABSOLUTE* | TGT-16 | `8h` (`AppProperties.java:77`) | No | same | |
| `app.security.sessions.second-factor-window` | *…_SECONDFACTORWINDOW* | Time between password and second factor | `5m` (`AppProperties.java:78`) | No | same | |
| `app.security.staff-second-factor` | `APP_STAFF_SECOND_FACTOR` | NFR-SEC-008 (proposed): `SENSITIVE_PERMISSIONS` or `ALL_STAFF`; no "off" value | local `SENSITIVE_PERMISSIONS` (`application-local.yml:29`); record default `SENSITIVE_PERMISSIONS` (`AppProperties.java:64`); **no default in production** (`application-production.yml:17`) | No | Production: blank fails start-up (`RequiredProductionSettings.java:26`; `ProductionSafetyCheck.java:74-77`). Unknown value fails enum binding | `SENSITIVE_PERMISSIONS` |
| `app.security.totp-issuer` | *`APP_SECURITY_TOTPISSUER`* | Issuer shown in authenticator apps | `Commerce Dashboard` (`SecondFactorService.java:62`) | No | Silent | Business name pending |
| `app.credentials.password-min-length` | *`APP_CREDENTIALS_PASSWORDMINLENGTH`* | Min password length (NIST/TGT-21 proposed) | `15`, range 8–64 (`AppProperties.java:39`) | No | `@Min/@Max`: out of range fails start-up | |
| `app.credentials.password-max-length` | *…_PASSWORDMAXLENGTH* | Longer input refused | `256`, range 64–1024 (`AppProperties.java:40`) | No | same | |
| `app.credentials.recovery-validity` | *…_RECOVERYVALIDITY* | Customer recovery link lifetime (TGT-19) | `30m` (`AppProperties.java:41`) | No | `@NotNull` | |
| `app.credentials.credential-setup-validity` | *…_CREDENTIALSETUPVALIDITY* | Staff setup link lifetime | `24h` (`AppProperties.java:42`) | No | `@NotNull` | |

Fixed in code (not configurable): staff enrolment window 30 min (`StaffAuthenticationService.java:52`), TOTP step 30 s and enrolment window 15 min (`SecondFactorService.java:47,51`), session fixation handled by the application (`SecurityConfiguration.java:191`).

### 2.4 Cookies

Only one property controls cookies: `app.security.cookie-secure` (env `APP_COOKIE_SECURE`, honoured only by the `local` profile placeholder `application-local.yml:26`). Default `true` (`application.yml:103`, `AppProperties.java:62`); `true` literally in `application-production.yml:14` and `application-test.yml:9`. Production with `false` fails start-up (`ProductionSafetyCheck.java:50-52`). When `true`, HSTS (`max-age=31536000; includeSubDomains`) is also sent (`SecurityConfiguration.java:206-209`).

| Cookie | Name with `cookie-secure=true` | Name with `false` (local only) | HttpOnly | Secure | SameSite | Path / domain | Lifetime | Source |
|---|---|---|---|---|---|---|---|---|
| Storefront session | `__Host-sf_session` | `sf_session` | Yes | = cookie-secure | Lax | `/`, host-only | Browser session; server-side idle/absolute limits | `AudienceSessionIdResolver.java:22,29-34,65-67` |
| Dashboard session | `__Host-adm_session` | `adm_session` | Yes | = cookie-secure | Lax | `/`, host-only | as above | `AudienceSessionIdResolver.java:23,30` |
| Storefront CSRF | `XSRF-TOKEN` | `XSRF-TOKEN` | No (must be read by JS) | = cookie-secure | Lax | `/` | Browser session | `AudienceCsrfTokenRepository.java:19,59-63` |
| Dashboard CSRF | `ADM-XSRF-TOKEN` | `ADM-XSRF-TOKEN` | No | = cookie-secure | Lax | `/` | Browser session | `AudienceCsrfTokenRepository.java:20` |
| Guest cart | `__Host-sf_cart` | `sf_cart` | Yes | = cookie-secure | Lax | `/` | 30 days (`CartService.java:54`) | `CartService.java:58-59,422-424` |

CSRF header: `X-XSRF-TOKEN` (`AudienceCsrfTokenRepository.java:21`). Cookie names and prefixes are code constants, not configuration.

### 2.5 Allowed origins and CSRF

| Property | Env var | Purpose | Local | Test | Staging | Prod | Default | Secret | Validation | Example | Dependency |
|---|---|---|---|---|---|---|---|---|---|---|---|
| `app.security.allowed-origins` (list of URI) | `APP_ALLOWED_ORIGINS` (comma-separated) | Origins allowed to send state-changing requests (`OriginCheckFilter`, before `CsrfFilter`, `SecurityConfiguration.java:188`) | opt (`http://localhost:3000,http://localhost:3001`, `application-local.yml:27`) | set by tests | Req | Req | empty (`application.yml:104`) | No | Production (not `migrate`): blank fails start-up (`RequiredProductionSettings.java:26`); empty list or non-`https` origin fails (`ProductionSafetyCheck.java:61-65`). Malformed URI fails binding | `https://shop.<domain>,https://admin.<domain>` | Public DNS names (UBD-37 domain pending) |

CSRF protection is on for every chain (`SecurityConfiguration.java:185-187`); CORS is disabled (`:192`). No other CSRF property.

### 2.6 Trusted proxy and forwarded headers

| Property | Env var | Purpose | Local/Test | Staging/Prod | Validation | Notes |
|---|---|---|---|---|---|---|
| `server.forward-headers-strategy` | *`SERVER_FORWARDHEADERSSTRATEGY`* | Trust `X-Forwarded-For/-Proto` from the load balancer so client address, scheme, and redirects are correct | not set (Spring default: off) | `native` (`application-production.yml:10`) | Silent | Uses Tomcat `RemoteIpValve` (Tomcat is the embedded server, `pom.xml:54`) |
| `server.tomcat.remoteip.internal-proxies` | *`SERVER_TOMCAT_REMOTEIP_INTERNALPROXIES`* | Which proxy addresses are trusted | not set | **AWS-01 Profile A:** `172\.30\.0\.10` (fixed Nginx address on the private Compose network, `infrastructure/aws/backend.env.example`, `docker-compose.aws.yml`). Profile B: the load balancer subnets. Not set → Tomcat default regex (all RFC 1918, loopback, link-local, CGNAT and IPv6 ULA/link-local) | Silent | Gap G-05 (resolved for Profile A by deployment configuration). AWS-01 local check: with a non-matching value the request is not treated as HTTPS |

Client address use: `ClientAddress.of` returns `request.getRemoteAddr()` (`ClientAddress.java:16-18`), which feeds per-source abuse counters (Section 2.11). Without the production profile behind an ALB, every client would share the ALB's address.

### 2.7 Data encryption and lookup keys

| Property | Env var | Purpose | Local | Test | Staging | Prod | Default | Secret | Validation | Example | Dependency |
|---|---|---|---|---|---|---|---|---|---|---|---|
| `app.crypto.data-key` | `APP_DATA_KEY` | AES-256-GCM key (32 bytes, Base64) for retrievable secrets: staff TOTP secrets, queued recovery/setup links (secret part of notifications), pickup-code material (`PickupService`/`FulfillmentService` inject `SecretBox`) | Req (generated, `dev.sh:30,65`) | random per run (`PostgresIntegrationTest.java:64`) | Req | Req | empty (`application.yml:115`), no built-in key | **Yes** | Production: blank fails start-up (`RequiredProductionSettings.java:25`). Any profile: blank, non-Base64, or not 32 bytes throws in `CryptoConfiguration.java:44-61`. The bean is `@Lazy` (`:25`) but injected into eager singletons (e.g. `DeliveryWorker`, `PickupService`), so the web application fails start-up; `migrate` never creates it | `<from-secrets-manager>` | Secrets Manager |
| `app.crypto.data-key-id` | *`APP_CRYPTO_DATAKEYID`* | Identifier written with each ciphertext (rotation) | opt | opt | opt | opt | `1`, range 1–255 (`AppProperties.java:105`) | No | `@Min/@Max` fails start-up | `2` | — |
| `app.crypto.retired-data-keys.<id>` | *`APP_CRYPTO_RETIREDDATAKEYS_<id>`* | Old keys still accepted for decryption | — | — | during rotation | during rotation | empty map (`AppProperties.java:106`) | **Yes** | Each validated like the data key (`CryptoConfiguration.java:29`) | `<from-secrets-manager>` | Secrets Manager. INFRASTRUCTURE.md 2.5 still calls rotation "an open item" — doc drift |
| `app.crypto.lookup-key` | `APP_LOOKUP_KEY` | HMAC-SHA-256 key (≥ 32 bytes, Base64) for one-way lookups: recovery/setup tokens, abuse-counter keys (`Throttle`, `Challenges`), pickup code and verification-token matching (`PickupService.java:143,251`), guest cart tokens (`CartService.java:65`) | Req (generated, `dev.sh:66`) | random per run | Req | Req | empty (`application.yml:116`) | **Yes** | Production blank fails start-up (`RequiredProductionSettings.java:25`); blank / non-Base64 / < 32 bytes throws (`CryptoConfiguration.java:36-41`) | `<from-secrets-manager>` | Secrets Manager |

Since Task 20A, production start refuses equal `APP_DATA_KEY` and `APP_LOOKUP_KEY` (G-09).

### 2.8 Notifications and email transport

| Property | Env var | Purpose | Local | Test | Staging | Prod | Default | Secret | Validation | Example | Dependency |
|---|---|---|---|---|---|---|---|---|---|---|---|
| (profile) `dev-notifications` | `SPRING_PROFILES_ACTIVE` | Registers `MailpitEmailSender` (`MailpitEmailSender.java:17`) | opt (`scripts/dev.sh backend --mail`) | e2e uses it (`e2e-stack.sh:92`) | **forbidden** | **forbidden** | off | No | `production` + `dev-notifications` fails start-up (`RequiredProductionSettings.java`, `ProductionSafetyCheck.java`) | `local,dev-notifications` | — |
| `app.notifications.email.transport` | `APP_MAIL_TRANSPORT` | AWS-01. `smtp` registers `SmtpEmailSender` (production SMTP); `disabled` = email channel deliberately off | empty | empty (Mailpit tests use the profile; `SmtpEmailSenderIT` sets `smtp`) | Req | Req | empty (`application.yml:148`) | No | Production (outside the migrate task) fails start-up unless `smtp` or `disabled` (`ProductionSafetyCheck.mailViolations`) | `disabled` until SES is ready, then `smtp` | Amazon SES (AWS-08) |
| `spring.mail.host` | `APP_MAIL_HOST` | SMTP host: Mailpit (dev) or SES SMTP endpoint (production) | opt | e2e | Req with `smtp` | Req with `smtp` | dev `localhost`; production empty (`application-production.yml:9`) | No | Production + `smtp`: blank fails start-up | `email-smtp.<region>.amazonaws.com` | SES |
| `spring.mail.port` | `APP_MAIL_PORT` | SMTP port | `1025` | e2e | opt | opt | production `587` (`application-production.yml:10`) | No | Silent | `587` (STARTTLS) or `465` with `smtps` | SES |
| `spring.mail.protocol` | `APP_MAIL_PROTOCOL` | `smtp` (STARTTLS) or `smtps` (implicit TLS) | — | — | opt | opt | `smtp` (`application-production.yml:12`) | No | Production + `smtp` transport: plain SMTP without required STARTTLS fails start-up | `smtp` | — |
| `spring.mail.username`, `spring.mail.password` | `APP_MAIL_USERNAME`, `APP_MAIL_PASSWORD` | SES SMTP credentials (derived from an IAM user's key, region specific) | — | — | Req with `smtp` | Req with `smtp` | empty | **Yes (password)** | Production + `smtp`: blank fails start-up | `<ses-smtp-username>`, `<ses-smtp-password>` | SES; stored on the instance env file (Profile A) or Secrets Manager (Profile B) |
| `spring.mail.properties.mail.smtp.starttls.required` | `APP_MAIL_STARTTLS_REQUIRED` | Refuse to send without STARTTLS | — | — | opt | opt | `true` (`application-production.yml:18`) | No | `false` with protocol `smtp` fails production start-up | `true` | — |
| `spring.mail.properties.mail.smtp(s).*timeout` | `APP_MAIL_CONNECT_TIMEOUT_MS`, `APP_MAIL_READ_TIMEOUT_MS`, `APP_MAIL_WRITE_TIMEOUT_MS` | Connect/read/write timeouts | dev fixed 5000 ms | | production 10000 ms | 10000 ms | | No | — | `10000` | — |
| `app.notifications.from` | `APP_MAIL_FROM` (production), *`APP_NOTIFICATIONS_FROM`* | Sender address | `no-reply@commerce.localhost` (`application-dev-notifications.yml:14`) | | Req with `smtp` | Req with `smtp` | production empty (`application-production.yml:41`) | No | Production + `smtp`: blank fails start-up; `SmtpEmailSender` refuses a value without `@` | `no-reply@<domain>` | Verified SES identity (domain) |
| `app.notifications.from-name` | `APP_MAIL_FROM_NAME` | Sender display name | — | — | opt | opt | empty | No | — | `<store name>` | — |
| `app.notifications.poll-interval` | `APP_NOTIFICATIONS_POLL_INTERVAL` | Delay between outbox delivery rounds (`DeliveryWorker.java:76`, initial delay 10 s) | opt (e2e uses `1s`, `e2e-stack.sh:93`) | scheduling often off | opt | opt | `5s` (`application.yml:130`) | No | Invalid duration fails start-up | `5s` | — |
| (production sender) | — | Since AWS-01 `SmtpEmailSender` is the production `EmailSender`. With `APP_MAIL_TRANSPORT=disabled` there is no sender: `available(EMAIL)` is false, order and after-sales emails are skipped, recovery answers 503 | | | | | | | Explicit choice required at production start (`smtp` or `disabled`) | — | SES |

Fixed in code: 3 attempts per message (`DeliveryWorker.java:44`), 2-minute claim lease (`:46`), batch 20 (`:45`), exponential retry 1–64 min (`:169`), 5 manual resends (`NotificationAdminService.java:46`).

### 2.9 Media storage

| Property | Env var | Purpose | Local | Test | Staging | Prod | Default | Secret | Validation | Example | Dependency |
|---|---|---|---|---|---|---|---|---|---|---|---|
| `app.media.storage` | `APP_STORAGE_MODE` | `filesystem` (dev only), `s3` (AWS-01 `S3MediaStorage`), or empty (uploads answer 503 `STORAGE_NOT_CONFIGURED`) | `filesystem` (`application-local.yml:32`) | `filesystem`; `s3` in `S3IntegrationTest` | `s3` | `s3` | empty (`application.yml:111`) | No | Production fails start-up unless `s3` (`ProductionSafetyCheck`; only the migrate task may leave it empty); unknown values fail start-up | `s3` | S3 private bucket |
| `app.media.filesystem-root` | `APP_MEDIA_ROOT` | Directory of the local adapter | `$ROOT/var/media` (absolute, set by `dev.sh:21`); YAML default `../var/media` (`application-local.yml:33`) | `${java.io.tmpdir}/commerce-test-media` | — | — | empty | No | Missing with `filesystem` fails start-up (`MediaStorageConfiguration.java:14-16`). Relative paths are refused by Spring's resource loader (comment `dev.sh:18-20`) | `/absolute/path/var/media` | — |
| `app.media.max-upload-size` | *`APP_MEDIA_MAXUPLOADSIZE`* | Per-image limit (TGT-29 proposed) | `10MB` (`application.yml:113`, `MediaProperties.java:29`) | | | | | No | `@NotNull` | | Keep aligned with `spring.servlet.multipart.max-file-size: 10MB` / `max-request-size: 11MB` (`application.yml:8-9`) and `app.web.max-upload-request-bytes` |
| `app.media.max-dimension` | *…_MAXDIMENSION* | Longest side, px | `10000`, range 100–30000 (`MediaProperties.java:30`) | | | | | No | `@Min/@Max` | | |
| `app.media.max-pixels` | *…_MAXPIXELS* | Width × height | `40000000`, min 10000 (`MediaProperties.java:31`) | | | | | No | `@Min` | | |
| `app.media.orphan-grace` | *…_ORPHANGRACE* | Age before orphaned objects are deleted (NFR-RES-004) | `24h` (`MediaProperties.java:31`) | | | | | No | `@NotNull` | | |
| `app.media.orphan-cleanup-interval` | *`APP_MEDIA_ORPHANCLEANUPINTERVAL`* | Orphan cleanup job delay | `PT6H` (`CatalogJobs.java:20`, initial 10 min) | | | | | No | Invalid fails start-up | | |
| `app.media.s3.bucket` | `APP_S3_BUCKET` | Bucket name | S3Mock option in `.env.example` | `commerce-media-test` | Req with `s3` | Req with `s3` | empty | No | With `s3`: blank or invalid name fails start-up (`MediaStorageConfiguration.validate`) | `<bucket-name>` | S3 (AWS-05). Also used by the local S3Mock container |
| `app.media.s3.region` | `APP_S3_REGION` | Bucket region | opt | `ap-southeast-1` | Req | Req | empty | No | With `s3`: blank or malformed fails start-up | `ap-southeast-1` (owner's choice) | — |
| `app.media.s3.key-prefix` | `APP_S3_KEY_PREFIX` | Prefix before `products/...` (one to four lower-case segments ending in `/`) | — | `it-media/` | opt | `media/` (matches the IAM policy) | empty | No | Malformed prefix fails start-up | `media/` | IAM policy resource `<bucket>/media/products/*` |
| `app.media.s3.endpoint` | `APP_S3_ENDPOINT` | Endpoint override, emulator only | `http://localhost:9090` (S3Mock) | container URL | **must be empty or https** | **empty** | empty | No | Production: plain-HTTP endpoint fails start-up; relative URI fails start-up | — | — |
| `app.media.s3.path-style` | `APP_S3_PATH_STYLE` | Path-style addressing (emulator) | `true` with S3Mock | `true` | `false` | `false` | `false` | No | — | `false` | — |
| `app.media.s3.test-credentials` | `APP_S3_TEST_CREDENTIALS` | Fixed dummy credentials for the emulator instead of the default chain (instance profile) | `true` with S3Mock | `true` | **forbidden** | **forbidden** | `false` | No | Production: `true` fails start-up | `false` | EC2 instance profile (IMDSv2, hop limit 2) |
| `app.media.s3.connect-timeout`, `request-timeout`, `call-timeout`, `max-attempts` | `APP_S3_CONNECT_TIMEOUT`, `APP_S3_REQUEST_TIMEOUT`, `APP_S3_CALL_TIMEOUT`, `APP_S3_MAX_ATTEMPTS` | Client timeouts and SDK standard retry attempts | | | opt | opt | `3s`, `20s`, `45s`, `3` (range 1–10) | No | Out-of-range attempts fail start-up | defaults | — |
| Internal media endpoint | — | `GET /api/v1/internal/media/*/original` is `permitAll` for the storefront image optimizer (`SecurityConfiguration.java`) | | | | | | | No application-level authentication; the AWS-01 Nginx template answers 404 for `/api/v1/internal/` and port 8080 is not published | | Nginx template (Profile A); ALB rules (Profile B) |

### 2.10 Reporting

| Property | Env var | Purpose | Default | Secret | Validation | Example |
|---|---|---|---|---|---|---|
| `app.reporting.zone` | `APP_REPORTING_ZONE` | Day boundaries for report requests (owner decision 2026-12-08); storage stays UTC. Also used by `NotificationAdminService.java:59` | `Asia/Phnom_Penh` (`application.yml:125`, `ReportReader.java:42`) | No | Unknown zone fails `ZoneId` conversion at start-up | `Asia/Phnom_Penh` |
| `app.reporting.statement-timeout` | `APP_REPORTING_STATEMENT_TIMEOUT` | Per-transaction `statement_timeout` for report reads (`ReportReader.java:59-60`) | `15s` (`application.yml:126`) | No | Invalid duration fails start-up; no range check | `15s` |
| `app.reporting.max-range-days` | `APP_REPORTING_MAX_RANGE_DAYS` | Longest report range | `366` (`application.yml:127`) | No | Not an integer fails start-up; no range check | `366` |
| `app.reporting.export-max-rows` | `APP_REPORTING_EXPORT_MAX_ROWS` | Row cap of CSV exports | `50000` (`application.yml:128`) | No | as above | `50000` |

All four are optional in every environment. Note: the cart purge and inventory ledger crons hard-code `zone = "Asia/Phnom_Penh"` (`CartJobs.java:20`, `InventoryJobs.java:25`) instead of reading `app.reporting.zone`.

### 2.11 Rate limits and abuse counters

Abuse counters are stored in PostgreSQL table `request_throttle` with keys hashed by `APP_LOOKUP_KEY` (`Throttle.java:24-35`). **None of the limits is configurable**; they are code constants (TGT-17 proposed, other values engineering choices):

| Scope | Kind | Limit | Window | Source |
|---|---|---|---|---|
| Customer / staff sign-in per account; second factor per account | consecutive failures | 5, then delay 1 min doubling to 15 min; forgotten after 24 h | — | `Throttle.java:40-42,75-78` |
| Sign-in per source | window | 20 | 10 min | `:43` |
| Registration per source | window | 10 | 1 h | `:44` |
| Recovery per source / per account | window | 10 / 3 | 1 h | `:45-46` |
| Credential setup per source | window | 20 | 10 min | `:47` |
| Order placement per source | window | 20 | 10 min | `:49` |
| Cart changes per source | window | 300 | 10 min | `:51` |
| Wrong pickup codes per staff member | window | 10 | 10 min | `:53` |
| Contact form per source | window | 10 | 1 h | `:55` |
| Pickup failed verifications per order before review flag | — | `app.pickup.max-failed-attempts`, default 5, range 1–20 (*`APP_PICKUP_MAXFAILEDATTEMPTS`*) | — | `PickupProperties.java:24` |
| Pickup verification token lifetime | — | `app.pickup.verification-validity`, default `10m` | — | `PickupProperties.java:25` |

Request size limits: `app.web.max-request-bytes` default 1 MiB (`RequestSizeLimitFilter.java:37`); `app.web.max-upload-request-bytes` 11534336 (`application.yml:107`, `RequestSizeLimitFilter.java:38`). Idempotency keys retained 24 h (`IdempotencyService.java:32`).

### 2.12 Scheduled jobs

Scheduling is on unless `app.scheduling.enabled=false` (`SchedulingConfiguration.java:14`, `matchIfMissing = true`); it is off in `migrate` and `bootstrap` (`application-migrate.yml:21`, `application-bootstrap.yml:18`). All jobs are documented as safe on several instances (`SchedulingConfiguration.java:7-10`).

| Job | Property (env by relaxed binding) | Default | Zone | Source |
|---|---|---|---|---|
| Notification delivery | `app.notifications.poll-interval` (`APP_NOTIFICATIONS_POLL_INTERVAL`) | fixed delay `5s`, initial `10s` | — | `DeliveryWorker.java:76` |
| Low-stock check | `app.inventory.low-stock-interval` (`APP_INVENTORY_LOW_STOCK_INTERVAL`) | `PT15M`, initial `PT2M` | — | `application.yml:132`, `InventoryJobs.java:36` |
| Inventory ledger check | `app.inventory.ledger-check-cron` | `0 30 2 * * *` | Asia/Phnom_Penh (hard-coded) | `InventoryJobs.java:25` |
| Cart purge | `app.cart.purge-cron` | `0 15 3 * * *` | Asia/Phnom_Penh (hard-coded) | `CartJobs.java:20` |
| Audit chain verification | `app.audit.chain-verification-cron` | `0 30 2 * * *` | UTC | `AuditChainVerifier.java:74` |
| Identity maintenance (counters, challenges) | `app.maintenance.identity-cron` | `0 17 * * * *` (hourly) | JVM default (UTC in the image) | `IdentityMaintenance.java:30` |
| Media orphan cleanup | `app.media.orphan-cleanup-interval` | `PT6H`, initial `PT10M` | — | `CatalogJobs.java:20` |
| Idempotency cleanup | `app.cleanup.interval`, `app.cleanup.initial-delay` | `PT15M`, `PT1M` | — | `SharedJobs.java:20` |
| Spring Session cleanup | `spring.session.jdbc.cleanup-cron` | Spring default (every minute) | — | Spring Session |

An invalid interval or cron fails start-up (scheduled method registration).

### 2.13 Actuator

| Item | Value | Source |
|---|---|---|
| Exposed web endpoints | `health` only | `application.yml:78-81` |
| Port | Same as the application (`server.port`); no `management.server.port` | not set |
| Details | `show-details: never`, `show-components: never` | `application.yml:84-85` |
| Probes | `/actuator/health/liveness`, `/actuator/health/readiness` (readiness = `readinessState,db`) | `application.yml:86-90` |
| Authentication | None; `GET` on the three health paths is `permitAll`, everything else under `/actuator` is denied by the catch-all chain | `SecurityConfiguration.java:52-53,138,144` |
| Mail health | Disabled | `application.yml:76-77` |
| `info.env` | Disabled | `application.yml:92-93` |

### 2.14 API documentation (springdoc)

| Property | Local | Others | Validation |
|---|---|---|---|
| `springdoc.api-docs.enabled`, `springdoc.swagger-ui.enabled` | `true` (`application-local.yml`) | `false` (`application.yml`); switched to `true` by `RestrictedApiDocumentation` only when `app.api-docs.mode=restricted` and neither `migrate` nor `bootstrap` is active | Production with either `true` and mode not `restricted` fails start-up (`ProductionSafetyCheck`). The documentation security chain exists only when enabled (`SecurityConfiguration.documentationSecurity`) |
| `springdoc.swagger-ui.csrf.enabled` | `true` | `true` (`application.yml`) | Swagger UI sends the audience's CSRF token (`OpenApiConfiguration.AudienceCsrfIndexTransformer`) |
| `springdoc.paths-to-exclude` | `/api/v1/internal/**` | same | Internal endpoints are never documented |

**AWS-07.1 restricted and AWS-07.2 private-tunnel documentation (`app.api-docs.*`).** With `private-tunnel`, production also requires `server.forward-headers-strategy=native`, `SERVER_TOMCAT_REMOTEIP_INTERNALPROXIES` pinned to Nginx (no pattern matching loopback, private ranges or a tunnel client address), and an empty `server.tomcat.remoteip.trusted-proxies`.

| Property | Env var | Purpose | Local / Test | Prod | Default | Secret | Validation | Example |
|---|---|---|---|---|---|---|---|---|
| `app.api-docs.mode` | `APP_API_DOCS_MODE` | `disabled`, `restricted` (AWS-07.1) or `private-tunnel` (AWS-07.2) | opt | opt | `disabled` | No | Unknown value fails binding at start-up (there is no public mode) | `disabled` |
| `app.api-docs.allowed-cidrs` | `APP_API_DOCS_ALLOWED_CIDRS` | Developer networks (comma-separated) | Req with `restricted` | Req with `restricted` | empty | No (but personal addresses: keep out of Git) | `ApiDocsAccess`: explicit prefix; no `/0`; IPv4 ≥ /16, IPv6 ≥ /48; production also refuses private, loopback, link-local, ULA, 100.64/10 | `203.0.113.10/32` |
| `app.api-docs.tunnel-client-addresses` | `APP_API_DOCS_TUNNEL_CLIENT_ADDRESSES` | Private listener's client address(es): the Docker gateway (AWS-07.2) | Req with `private-tunnel` | Req with `private-tunnel` | empty | No | `ApiDocsAccess`: 1–4 entries, each a single host (`/32`, `/128`), RFC 1918 or fc00::/7 only; refused: networks, public, loopback, link-local, unspecified, 100.64/10; must be empty in `restricted`; `allowed-cidrs` must be empty in `private-tunnel` | `172.30.0.1/32` |
| `app.api-docs.tunnel-port` | `APP_API_DOCS_TUNNEL_PORT` | Private listener's port as Nginx reports it (`X-Forwarded-Port`) | opt | opt | `8443` | No | 1024–65535, not 8080, not `server.port` | `8443` |
| `app.api-docs.username` | `APP_API_DOCS_USERNAME` | Dedicated documentation user | Req when published | Req when published | empty | No | Not blank, no `:`, no surrounding spaces | `api-docs` |
| `app.api-docs.password` | `APP_API_DOCS_PASSWORD` | Documentation password | Req when published | Req when published | empty | **Yes** | ≥ 32 characters; never printed (`ApiDocs.toString`) | `openssl rand -base64 33` |
| `app.api-docs.origin` | `APP_API_DOCS_ORIGIN` | Swagger UI origin accepted by the origin check while documentation is published | opt (Req with `private-tunnel`) | opt (https; Req with `private-tunnel`) | empty | No | Scheme and host only, https in production; with `private-tunnel`: https and the tunnel port | `https://<api-host>` / `https://<api-host>:8443` |

Nginx counterpart: `infrastructure/aws/nginx/snippets/` (`api-docs-disabled.conf` default, `api-docs-restricted.conf`, server-only `api-docs-allowlist.conf`), mounted by `docker-compose.aws.yml` at `/etc/nginx/commerce-snippets`.

### 2.15 Logging

| Item | Value | Source |
|---|---|---|
| Format | Plain text console (local/test); structured JSON `logstash` console format in production | `application-production.yml:19-22` |
| Correlation id | `X-Request-Id` accepted if it matches `[A-Za-z0-9._:-]{8,64}`, else a UUID; echoed on the response, put in MDC `correlationId`, added to problem responses | `CorrelationIdFilter.java:22-26,31-34,47-52` |
| Pattern | `logging.pattern.correlation: "[%X{correlationId:-}] "` (text format); JSON format carries MDC fields | `application.yml:136` |
| Levels | `LobCreatorBuilderImpl` at `warn`; others Spring default (`INFO`). Override with `LOGGING_LEVEL_<logger>` | `application.yml:138` |
| PII | Log statements found log identifiers and exception class names, not messages or addresses (e.g. `DeliveryWorker.java:162,192`, `ScheduledJobs.java:67`, `GlobalProblemHandler.java:64,76`). Client addresses are never stored, only keyed hashes (`ClientAddress.java:9`). Exception: the operator-only `BootstrapCommand` prints the created account's email to stdout (`BootstrapCommand.java:67`) | static grep only |
| Error responses | No message, binding errors, stack trace, or exception in error bodies; whitelabel off | `application.yml:64-70` |
| Shipping | stdout → CloudWatch Logs via the container log driver (INFRASTRUCTURE.md 3.1); retention not configured in code | — |

### 2.16 Server, JVM, and container

| Property / item | Env var | Value | Source | Notes |
|---|---|---|---|---|
| `server.port` | `SERVER_PORT` | `8080` default | `application.yml:63` | Image `EXPOSE 8080` and `HEALTHCHECK` hard-code 8080 (`backend.Dockerfile:29-31`) |
| `server.shutdown` | — | `graceful` | `application.yml:71` | Uses Spring default `spring.lifecycle.timeout-per-shutdown-phase` 30 s; ECS `stopTimeout` must be ≥ this |
| `server.forward-headers-strategy` | — | `native` in production | `application-production.yml:10` | Section 2.6 |
| `server.error.*` | — | everything hidden | `application.yml:64-70` | |
| `spring.servlet.multipart.*` | — | lazy parsing, 10 MB file, 11 MB request | `application.yml:7-9` | |
| `spring.jackson.deserialization.fail-on-unknown-properties` | — | `true` | `application.yml:56` | |
| `spring.mvc.problemdetails.enabled` | — | `true` | `application.yml:52` | `app.problem.type-base-uri` = `urn:commerce:problem:` (`application.yml:121`; UBD-37) |
| `spring.autoconfigure.exclude` | — | `UserDetailsServiceAutoConfiguration` (no default user/password) | `application.yml:58-60` | |
| `app.links.store-base-url` | `APP_STORE_BASE_URL` | local `http://localhost:3000`; prod Req, https | `application.yml:118`, `application-local.yml:35` | Production: blank fails (`RequiredProductionSettings.java:26`); non-https fails (`ProductionSafetyCheck.java:66-71`). Example `https://shop.<domain>` |
| `app.links.admin-base-url` | `APP_ADMIN_BASE_URL` | local `http://localhost:3001/admin`; prod Req, https | `application.yml:119`, `application-local.yml:36` | Example `https://admin.<domain>/admin` |
| `SPRING_PROFILES_ACTIVE` | `SPRING_PROFILES_ACTIVE` | image default `production` | `backend.Dockerfile:27` | migration task: `production,migrate`; bootstrap: `production,bootstrap` (BOOTSTRAP.md:57) |
| Base images | — | build `eclipse-temurin:21.0.13_9-jdk-alpine-3.24`; runtime `…-jre-alpine-3.24` | `backend.Dockerfile:6,15` | Java 21 (`pom.xml:20`), Spring Boot 4.2.0 (`pom.xml:9`) |
| User | — | non-root `10001:10001` | `backend.Dockerfile:16,23` | |
| `JAVA_TOOL_OPTIONS` | `JAVA_TOOL_OPTIONS` | `-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError` | `backend.Dockerfile:28` | No explicit `-Duser.timezone`; Alpine image default is UTC |
| Container health check | — | `wget /actuator/health/liveness` every 15 s, start period 60 s | `backend.Dockerfile:30-31` | |
| Secrets in image | — | none baked in | `backend.Dockerfile:4` | |

### 2.17 Local-only infrastructure variables (Docker Compose, scripts)

| Variable | Used by | Secret | Default | Notes |
|---|---|---|---|---|
| `POSTGRES_HOST_PORT` | compose | No | `5432` | Binds `127.0.0.1` only (`docker-compose.yml:28`) |
| `POSTGRES_SUPERUSER_PASSWORD` | compose (container superuser) | **Yes** (local) | none: compose refuses (`:?`, `docker-compose.yml:17`) | Generated by `dev.sh:58-60`; never used by the application |
| `COMMERCE_DB` | compose, init script | No | `commerce` | |
| `COMMERCE_OWNER_PASSWORD`, `COMMERCE_APP_PASSWORD` | compose → `infrastructure/local/postgres/initdb/10-commerce-roles.sh` | **Yes** (local) | none (`:?`, `docker-compose.yml:19-20`; `10-commerce-roles.sh:13-14`) | Same generated values as `APP_DB_MIGRATION_PASSWORD` / `APP_DB_PASSWORD` (`dev.sh:61-64`) |
| `MAILPIT_SMTP_PORT`, `MAILPIT_UI_PORT` | compose profile `mail` | No | `1025`, `8025` | |
| `S3MOCK_HTTP_PORT`, `APP_S3_BUCKET`, `APP_S3_REGION` | compose profile `storage` | No | `9090`, `commerce-media-local`, `ap-southeast-1` | |
| `BACKEND_INTERNAL_URL`, `STOREFRONT_PORT`, `ADMIN_PORT`, `NEXT_PUBLIC_*` | frontend | No | see `.env.example:61-67` | Out of backend scope |

`.env` is created by `scripts/dev.sh setup` with mode 600 (`dev.sh:68`), is git-ignored (`.gitignore:2-4`), and Spring imports it only in the `local` profile (`application-local.yml:5-8`).

## 3. Business Settings (Database)

Business settings are not Spring properties. They live in the database, are changed through the dashboard by staff holding `SETTINGS_MANAGE` (`SettingDefinition.java:91-93`), need no approval in this milestone (`:96-98`), and **every key starts unset (null)** — no business value is invented (`:13-18`). There is no free key-value editor and no technical property can be changed this way.

| Key | Schema | Visibility | Editable | Open dependency | Requirement | Behaviour while unset | Source |
|---|---|---|---|---|---|---|---|
| `business.display_name` | `localized-text-v1` | PUBLIC | Yes | — | FR-ADM-005 | Storefront shows no name | `SettingDefinition.java:21-22` |
| `business.contact_channels` | `contact-channels-v1` | PUBLIC | Yes | — | FR-SPT-002 | No contact channel shown | `:23-24` |
| `customer.policy_links` | `policy-links-v1` (https URLs only, `:110-120`) | PUBLIC | Yes | — | FR-STO-007 | No policy links | `:25-26` |
| `pickup.waiting_level_hours` | `positive-hours-v1` | RESTRICTED | **No** | BA-A04 | FR-PUP-009 | No waiting level | `:27-29` |
| `returns.period_days` | `positive-days-v1` | RESTRICTED | Yes | UBD-20 | FR-RET-007 | Return requests refused with `RETURN_PERIOD_NOT_CONFIGURED` | `:30-32` |
| `delivery.pricing` | `undecided` | RESTRICTED | **No** | UBD-14 | FR-ADM-005 | Delivery free (USD 0.00) applied in code (owner decision 2026-12-08) | `:33-35` |

Public settings are served with `Cache-Control: public, max-age=300` (`SettingsController.java:63`). Fulfillment areas (provinces/districts, `FulfillmentSettingsService.java:44-45`) are separate managed data, not keys of this registry.

**Go-live dependency:** `business.display_name`, `business.contact_channels`, `customer.policy_links`, and `returns.period_days` must be entered by the business after the first deployment; they are not deployment configuration.

## 4. Production Safety Review

### 4.1 Does production start-up fail safely?

Yes, for every value the running service cannot do without. The production profile exists (`application-production.yml`; the name is `production`, not `prod`), the image selects it by default (`backend.Dockerfile:27`), and two independent guards run:

1. `RequiredProductionSettings` (registered in `META-INF/spring.factories`, runs on `ApplicationEnvironmentPreparedEvent`, before any bean or Flyway) refuses a blank `APP_DB_URL`, `APP_DB_USER`, `APP_DB_PASSWORD`, and — for the application — `APP_DATA_KEY`, `APP_LOOKUP_KEY`, `APP_ALLOWED_ORIGINS`, `APP_STORE_BASE_URL`, `APP_ADMIN_BASE_URL`, `APP_STAFF_SECOND_FACTOR`; for `migrate`, `APP_DB_MIGRATION_USER` and `APP_DB_MIGRATION_PASSWORD` (`RequiredProductionSettings.java:23-27,59-71`). It also refuses development profiles and Flyway outside `migrate` (`:42-57`).
2. `ProductionSafetyCheck` (`@Profile("production")`, bean initialisation) refuses development profiles, `filesystem` storage, `cookie-secure=false`, enabled Swagger/API docs, Flyway outside `migrate`, empty or non-https origins, non-https link bases, and an unset second-factor policy (`ProductionSafetyCheck.java:39-80`).
3. Key format: invalid Base64 or wrong key length throws (`CryptoConfiguration.java:44-61`); schema drift throws (`FlywaySchemaValidator.java:40-43`); `@Validated` property records reject out-of-range values (`AppProperties.java:22`, `MediaProperties.java:27`, `PickupProperties.java:22`).

Values that are safe by default even without the production profile: `cookie-secure: true` (`application.yml:103`), Flyway off (`:35`), Swagger off (`:95-99`), actuator `health` only with no details (`:78-85`), error details hidden (`:64-70`), no credential defaults (`:13-15`, `:115-116`).

### 4.2 Unsafe-default checklist

| Item | Unsafe value possible in production? | Evidence |
|---|---|---|
| Cookie `Secure=false` | No — refused | `application-production.yml:14`; `ProductionSafetyCheck.java:50-52` |
| Filesystem media storage | No — refused | `ProductionSafetyCheck.java:47-49` |
| Mailpit host / `dev-notifications` | No — profile refused | `RequiredProductionSettings.java:48-52`; `ProductionSafetyCheck.java:21` |
| Swagger / API docs | No — refused | `ProductionSafetyCheck.java:53-56` |
| Open actuator | No — `health` only, no details; but on the public port | `application.yml:78-85` (see G-07) |
| Flyway in running service | No — refused | `RequiredProductionSettings.java:53-55` |
| `http` origins / link bases | No — refused | `ProductionSafetyCheck.java:61-71` |
| Second factor off | No — no "off" value; must be explicit | `AppProperties.java:81-86`; `ProductionSafetyCheck.java:74-77` |

### 4.3 Gaps

| ID | Gap | Severity | Evidence | Recommendation |
|---|---|---|---|---|
| G-01 | **No production email channel.** Only `MailpitEmailSender` exists. In production the email channel is silently unavailable: order and after-sales emails are skipped, recovery and staff-setup messages wait in the outbox and expire. No start-up failure or warning. | **High** (go-live blocker, availability not confidentiality) | `EmailSender.java:3-6`; `MailpitEmailSender.java:17`; `NotificationOutbox.java:37-40`; `DeliveryWorker.java:84-87`; `OrderMessages.java:122` | Decide UBD-25; build a provider adapter with its own required settings added to `RequiredProductionSettings`; log a warning at start-up while no sender exists |
| G-02 | **No object storage adapter.** Production must leave `APP_STORAGE_MODE` empty, so product image uploads answer 503. An unrecognised value (e.g. `s3`) is silently treated as "no storage". | **High** (go-live blocker) | `application.yml:109-111`; `MediaStorageConfiguration.java:12`; `MediaService.java:313` | Build the S3 adapter (INTEGRATION_DESIGN.md Section 5) with `APP_S3_BUCKET`/`APP_S3_REGION`; refuse unknown `app.media.storage` values at start-up |
| G-03 | **Internal media endpoint is unauthenticated** and depends entirely on the ALB not routing `/api/v1/internal/**` from the internet. A misconfigured listener rule exposes originals of published images (not secret, but bypasses the image optimizer). | Medium | `SecurityConfiguration.java:139-141` | Add an ALB rule test to the deployment checklist; consider a shared-secret header or a separate internal port |
| G-04 | **No TLS enforcement on the database URL.** `APP_DB_URL` is only checked for non-blank; pgjdbc's default `sslmode=prefer` does not verify the server certificate. RDS `rds.force_ssl` (INFRASTRUCTURE.md:103) forces encryption but not verification. | Medium | `RequiredProductionSettings.java:67-70`; `application.yml:13` | Require `sslmode=verify-full` (with the RDS CA bundle) in production, checked by `ProductionSafetyCheck` |
| G-05 | **Trusted proxies not pinned.** `forward-headers-strategy: native` trusts `X-Forwarded-For` from any address in Tomcat's default private ranges. Inside a VPC this is broadly correct, but any compromised host in those ranges can choose its apparent client address and evade per-source abuse limits. | Medium | `application-production.yml:10`; `server.tomcat.remoteip.internal-proxies` not set; `ClientAddress.java:16-18` | Set `server.tomcat.remoteip.internal-proxies` to the ALB subnets' CIDR regex |
| G-06 | **Runtime and migration credentials are not checked to be different.** Nothing stops `APP_DB_USER=commerce_owner`; the running service would then hold DDL rights. | Low | `RequiredProductionSettings.java:23-27`; `ProductionSafetyCheck.java:39-80` | Refuse start-up when `APP_DB_USER` equals `APP_DB_MIGRATION_USER` or when `spring.flyway.password` is set outside `migrate` |
| G-07 | **Actuator shares the public port.** Only health without details is exposed, so the disclosure is minimal (UP/DOWN, probe state). | Low | `application.yml:78-90`; no `management.server.port` | Optionally move management to a separate port reachable only by the ALB health check |
| G-08 | **One-off tasks skip the bean-level safety check.** `migrate` and `bootstrap` use `lazy-initialization: true`, so `ProductionSafetyCheck` (a component nothing references) is most likely never created; only the environment-level `RequiredProductionSettings` checks run. The unchecked items (origins, cookies, storage) are irrelevant to these tasks. | Low | `application-migrate.yml:12`; `application-bootstrap.yml:12`; `ProductionSafetyCheck.java:17-19` | Accept, or mark `ProductionSafetyCheck` `@Lazy(false)` |
| G-09 | **Data key and lookup key may be identical.** Only length/format is checked. Reusing one key for AES and HMAC weakens separation. | Low | `CryptoConfiguration.java:24-42` | Refuse equal values at start-up |
| G-10 | **Job time zones inconsistent.** Cart purge and ledger check hard-code `Asia/Phnom_Penh`; identity maintenance uses the JVM zone; audit verification uses UTC. Harmless today (image is UTC) but not driven by `app.reporting.zone`. | Low | `CartJobs.java:20`; `InventoryJobs.java:25`; `IdentityMaintenance.java:30`; `AuditChainVerifier.java:74` | Document, or set `zone` explicitly on every cron |
| G-11 | **Health check port hard-coded.** Overriding `SERVER_PORT` in the container breaks the image `HEALTHCHECK` and `EXPOSE`. | Low | `backend.Dockerfile:29-31`; `application.yml:63` | Do not override `SERVER_PORT` in task definitions, or use `$SERVER_PORT` in the check |
| G-12 | **Documentation drift.** INFRASTRUCTURE.md 2.5 says data-key rotation is an open item, but `app.crypto.data-key-id` / `retired-data-keys` exist; it does not list `APP_MEDIA_ROOT`, the reporting variables, or `APP_NOTIFICATIONS_POLL_INTERVAL` / `APP_INVENTORY_LOW_STOCK_INTERVAL`. `application.yml:2` lists four profiles (omits `bootstrap`, `dev-notifications`). `MailpitEmailSender.java:12` refers to `infra/compose.yaml`, which does not exist (it is `docker-compose.yml`). `.env.example:49-50` suggests the backend reads `APP_S3_*`; it does not. | Info | as cited | Update INFRASTRUCTURE.md 2.5 to point to this inventory |

### 4.3a Status After Task 20A (updated in AWS-01)

| ID | Status |
|---|---|
| G-01 | **Resolved in AWS-01**: `SmtpEmailSender` for Amazon SES SMTP (owner approval 2026-12-08); production requires an explicit `APP_MAIL_TRANSPORT`. SES delivery verified in AWS-08. Guest channel remains UBD-25 |
| G-02 | **Resolved in AWS-01**: `S3MediaStorage`; production requires `APP_STORAGE_MODE=s3` and refuses emulator settings |
| G-03 | **Mitigated in AWS-01** by the Nginx template (404 for `/api/v1/internal/`, port 8080 private); apply on AWS (AWS-07) |
| G-04 | **Mitigated in AWS-01**: `backend.env.example` uses `sslmode=verify-full` with the RDS CA bundle mounted by the Compose file. Not refused at start-up (AWS01-04) |
| G-05 | **Resolved for Profile A in AWS-01**: Nginx pinned to `172.30.0.10`, `SERVER_TOMCAT_REMOTEIP_INTERNALPROXIES` set to it |
| G-06 | Fixed: production start refuses a runtime `spring.datasource.username` equal to `spring.flyway.user` or `APP_DB_MIGRATION_USER` outside the migrate task (`ProductionSafetyCheckTest`) |
| G-07 | Accepted: only health is exposed, without details |
| G-08 | Accepted (low) |
| G-09 | Fixed: equal data and lookup keys refused at production start |
| G-10 | Documented; the daily integrity jobs now run once per tick across instances |
| G-11 | Open: keep `SERVER_PORT` 8080 in the container |
| G-12 | Fixed in INFRASTRUCTURE.md 1.2, `.env.example` and the code comments of `application.yml` and `MailpitEmailSender` |

### 4.4 Development credentials and committed secrets

- **No development credential is presented as a production example.** `.env.example` uses `<generated>` / `<generated-key>` placeholders for every password and key (`.env.example:9-12,24,28,36-37`) and states production secrets come from AWS Secrets Manager (`:3`). The only concrete values are non-secret local defaults (role names, `localhost` URLs, `APP_COOKIE_SECURE=false` labelled "Local HTTP only"). BOOTSTRAP.md uses `example.test` addresses.
- **Tracked files** (`git ls-files`): no `.env`, key store, or certificate is tracked; `.env` and `var/` are ignored (`.gitignore:2-4,18`). Pattern searches for passwords, API keys, private keys, and 32-byte Base64 values in tracked files found only placeholders, environment references, and test values generated at runtime (`PostgresIntegrationTest.java:37-38,64-65` use random UUIDs/keys; `CustomerRecoveryIT.java:31` is a test passphrase for a disposable Testcontainers database). `git log --all -p` showed no added secret-like values and no history for `.env`.
- A `.gitleaks.toml` with default rules is present; its only allowlist entry is an example UUID in the API specification.
- The local `.env` exists in the working tree with mode 600 and is not tracked.

**Result: nothing that looks like a real secret is committed.**

## 5. Revision History

| Version | Date | Author | Change |
|---|---|---|---|
| 1.0 | 2026-12-08 | Task 20A (backend acceptance) | First inventory from static reading of commit `1650636`: all profiles, property classes, placeholders, compose, Dockerfile, scripts; business settings registry; production safety review with gaps G-01 to G-12 |
| 1.1 | 2026-12-08 | Task 20A | Status of the gaps after the Task 20A fixes (Section 4.3a); Dockerfile line references updated |
| 1.2 | 2026-12-08 | AWS-01 | S3 adapter properties (`APP_S3_*`), production SMTP (`APP_MAIL_*`, `APP_MAIL_TRANSPORT`), trusted proxy for Profile A; G-01, G-02, G-05 resolved, G-03 and G-04 mitigated. SES approved by the owner. Not approved. |
| 1.4 | 2026-12-15 | AWS-07.2 | `private-tunnel` mode: `app.api-docs.tunnel-client-addresses`, `app.api-docs.tunnel-port`; origin required with the port; proxy-trust checks. Not approved. |
| 1.3 | 2026-12-08 | AWS-07.1 | Restricted API documentation: `app.api-docs.*` (`APP_API_DOCS_*`), springdoc CSRF and path exclusion, Nginx snippets. Not approved. |
