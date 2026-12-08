# AWS Deployment Handoff — Backend

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | OPS-003 |
| Title | AWS Deployment Handoff — Backend |
| Version | 1.1 |
| Status | Draft — Pending Project Owner Review |
| Phase | Task 20A — Backend acceptance |
| Date | 2026-12-08 |
| Source baseline | Commit `1650636` plus the uncommitted Task 20A working tree; [Backend Deployment Readiness Checklist](../08-development/BACKEND_DEPLOYMENT_READINESS_CHECKLIST.md); [Backend Configuration Inventory](../08-development/BACKEND_CONFIGURATION_INVENTORY.md) |
| Related documents | [Infrastructure](INFRASTRUCTURE.md), [Bootstrap](BOOTSTRAP.md), [ADR-010](../04-system-architecture/ADR/ADR-010-aws-hosting.md) |
| Approval | Not approved. |

> **AWS-01 update.** Profile (a) is now detailed, step by step, in [AWS_MANUAL_DEPLOYMENT_GUIDE.md](AWS_MANUAL_DEPLOYMENT_GUIDE.md) (OPS-004), with the files in `infrastructure/aws/` (Compose file, Nginx templates, RDS scripts, IAM policies, environment placeholders). Where this document and the guide differ, the guide is current. The S3 adapter and the SMTP sender now exist; the owner approved Amazon SES (2026-12-08).
>
> **Nothing was provisioned on AWS in Task 20A or AWS-01.** All evidence comes from the developer computer (Docker, local PostgreSQL, disposable databases).
>
> **No prices are given.** This document lists components only. The project owner must price each profile with the AWS Pricing Calculator for the chosen region before deciding (ADR-010, INFRASTRUCTURE.md Section 3).
>
> **Out of scope:** CI/CD pipeline design, infrastructure-as-code, and the storefront/dashboard deployment (only their routing to the backend is mentioned).

## 2. Two Profiles at a Glance

| Concern | (a) Learning / staging | (b) Production |
|---|---|---|
| Purpose | Learn the deployment, run the backend on AWS with fictitious data, rehearse migration, bootstrap and restore | Live operation |
| Backend instances | 1 | At least 2, in two availability zones |
| Compute | One container host (for example one EC2 instance running Docker, or one ECS service with one task) | ECS (for example Fargate) service behind an Application Load Balancer |
| Entry point | Nginx on the host (or a single ALB) terminating TLS | ALB with ACM certificate (CloudFront in front is optional, per INFRASTRUCTURE.md 3.1) |
| Database | RDS for PostgreSQL 18, Single-AZ, automated backups | RDS for PostgreSQL 18, Multi-AZ, automated backups + point-in-time recovery |
| Media | S3 private bucket, `APP_STORAGE_MODE=s3`, credentials from the EC2 instance profile (AWS-01 adapter) | S3 private bucket, adapter credentials from the task role |
| Email | Amazon SES SMTP (owner approval 2026-12-08); `APP_MAIL_TRANSPORT=disabled` until SES is out of the sandbox | Amazon SES SMTP, verified domain with DKIM, SPF and DMARC |
| Secrets | SSM Parameter Store SecureString or Secrets Manager | Secrets Manager (or SSM SecureString), read by task roles |
| Logs / alarms | CloudWatch Logs (container log driver), basic alarms | CloudWatch Logs with retention, alarms (Section 4.9) |
| WAF | No | Optional (AWS WAF on ALB or CloudFront) |
| Backups | RDS automated backups; one restore rehearsal | RDS automated backups + PITR, periodic restore test, separate key backup |

Both profiles run the same image with `SPRING_PROFILES_ACTIVE=production`; the application cannot tell staging from production, and every production safety check applies to both.

## 3. Profile (a): Learning / Staging

### 3.1 Components

| Component | Choice | Notes |
|---|---|---|
| Region | As proposed in INFRASTRUCTURE.md 3.1 | Data location subject to UBD-29 |
| VPC | One VPC, one public subnet for the host (or ALB), private subnets for RDS (RDS needs a DB subnet group spanning two zones even when Single-AZ) | |
| Container host | One EC2 instance with Docker, running the backend container and Nginx; or one ECS service with desired count 1 | Use an instance profile / task role for secrets; no long-lived access keys on the host |
| Image registry | ECR (or build on the host for learning) | Build for the host's CPU architecture |
| Database | RDS for PostgreSQL 18, Single-AZ, not publicly accessible, encryption at rest, `rds.force_ssl=1`, automated backups enabled | |
| TLS | Certificate on Nginx (for example from a public CA) or ACM on a single ALB | Needs a domain name (UBD-37); a test subdomain is enough |
| Secrets | SSM Parameter Store SecureString or Secrets Manager | Separate values from any other environment |
| Logs | CloudWatch Logs via the Docker `awslogs` driver or the ECS log configuration | Set a retention period |
| Media | S3 bucket through `S3MediaStorage` | Guide Section 7 (AWS-05) |

### 3.2 Environment settings mapping

| Variable | Staging value / source |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `production` (image default); `production,migrate` for the migration run; `production,bootstrap` for the bootstrap run |
| `APP_DB_URL` | `jdbc:postgresql://<rds-endpoint>:5432/commerce?sslmode=verify-full&sslrootcert=<path-to-rds-ca-bundle>` (CA bundle file mounted into the container) |
| `APP_DB_USER` | `commerce_app` |
| `APP_DB_PASSWORD` | Secret store |
| `APP_DB_MIGRATION_USER` / `APP_DB_MIGRATION_PASSWORD` | `commerce_owner` / secret store — **migration run only**, not in the service's environment |
| `APP_DATA_KEY`, `APP_LOOKUP_KEY` | Secret store; 32 random bytes each, Base64, different from each other, generated for this environment |
| `APP_ALLOWED_ORIGINS` | `https://<staging-shop-host>,https://<staging-admin-host>` |
| `APP_STORE_BASE_URL` / `APP_ADMIN_BASE_URL` | `https://<staging-shop-host>` / `https://<staging-admin-host>/admin` |
| `APP_STAFF_SECOND_FACTOR` | `SENSITIVE_PERMISSIONS` or `ALL_STAFF` (NFR-SEC-008 proposed; owner to confirm) |
| `APP_STORAGE_MODE` | **empty** (any value is refused until the adapter exists) |
| `SERVER_TOMCAT_REMOTEIP_INTERNALPROXIES` | Regular expression matching only the Nginx address as seen by the container (for example the Docker bridge gateway, or `127\.0\.0\.1` with host networking); for a single ALB, the ALB subnets |
| `SERVER_PORT` | Do not set (image expects 8080) |
| `APP_STORAGE_MODE`, `APP_S3_BUCKET`, `APP_S3_REGION`, `APP_S3_KEY_PREFIX` | `s3`, bucket, region, `media/` (AWS-01; see `infrastructure/aws/backend.env.example`) |
| `APP_MAIL_TRANSPORT`, `APP_MAIL_*` | `disabled`, later `smtp` with the SES SMTP endpoint and credentials (AWS-08) |
| `SERVER_TOMCAT_REMOTEIP_INTERNALPROXIES` | `172\.30\.0\.10` (Nginx's fixed address on the Compose network) |
| `APP_DB_POOL_SIZE`, `APP_REPORTING_*`, `APP_NOTIFICATIONS_POLL_INTERVAL`, `APP_INVENTORY_LOW_STOCK_INTERVAL` | Defaults |

### 3.3 Network and security groups

| Security group | Inbound | Outbound |
|---|---|---|
| `sg-edge` (host with Nginx, or ALB) | 443 (and 80 for redirect only) from the internet; SSH not opened (use SSM Session Manager) | To the backend on 8080 |
| Backend container | 8080 only from Nginx on the same host (bind the container port to the loopback/bridge address, never `0.0.0.0` on a public interface) | 5432 to `sg-db`; 443 to AWS APIs (secrets, logs, ECR) |
| `sg-db` (RDS) | 5432 only from the backend host / task security group (and from the operator path used for migration/bootstrap) | None needed |

RDS is not publicly accessible. Operators reach it through the host (SSM Session Manager) or a one-off task, never by opening 5432 to the internet.

### 3.4 Routing rules (Nginx example)

The API must be served on the same host as each frontend (session cookies are `__Host-`, host-only), so the shop and admin hosts each route `/api/` to the backend. Frontend routing itself is outside this document.

```nginx
# Inside each server { listen 443 ssl; server_name <shop-or-admin-host>; ... }

# Internal endpoints are never reachable from the internet (G-03, SR-06).
location ^~ /api/v1/internal/ { return 404; }
# Health is checked locally, not from the internet; other actuator paths answer 401 anyway.
location ^~ /actuator/        { return 404; }

location /api/ {
    proxy_pass http://127.0.0.1:8080;
    proxy_set_header Host              $host;
    # Overwrite (do not append) so a client cannot choose its own address.
    proxy_set_header X-Forwarded-For   $remote_addr;
    proxy_set_header X-Forwarded-Proto https;
    proxy_set_header X-Request-Id      $request_id;
    client_max_body_size 11m;   # matches the 11 MB upload request limit
}

# server { listen 80; ... return 301 https://$host$request_uri; }
```

The storefront server's image optimizer reaches `/api/v1/internal/media/*/original` directly on the private address, not through the public server block.

### 3.5 Migration and bootstrap procedure

1. **Create roles (once).** Connect to RDS as the master user (through the host) and create `commerce_owner` and `commerce_app` and the `commerce` database exactly as `infrastructure/local/postgres/initdb/10-commerce-roles.sh` does. Put both passwords in the secret store.
2. **Migrate.** Run the image once with `SPRING_PROFILES_ACTIVE=production,migrate`, `APP_DB_URL`, `APP_DB_USER`, `APP_DB_PASSWORD`, `APP_DB_MIGRATION_USER`, `APP_DB_MIGRATION_PASSWORD`. It exits 0 when done. Expect 40 rows in `commerce.flyway_schema_history` on an empty database at this baseline (39 versioned migrations plus the `afterMigrate` grants), none failed.
3. **Start the service** (Section 3.6).
4. **Bootstrap (once).** With the service's settings (not the migration credentials), run the image interactively with `SPRING_PROFILES_ACTIVE=production,bootstrap` and the arguments appended, for example `docker run -it --rm --env-file <service-env> <image> --step=owner --email=<owner address> --name="<owner name>"`, then `--step=administrator`. The password is typed at the prompt; never put it in a file or variable. Record who ran each step and when (BOOTSTRAP.md Section 5; the operator/identity check is an open decision).
5. Both accounts enrol TOTP at first sign-in.

### 3.6 Deployment steps in order

1. VPC, subnets, security groups.
2. RDS instance (Single-AZ, encrypted, `rds.force_ssl=1`, backups on, not public).
3. Secrets in the secret store.
4. Container host (instance profile with read access to the secrets and log write), Docker, Nginx, certificate, CloudWatch log configuration.
5. Image pushed to ECR (or built on the host).
6. Roles and database (Section 3.5 step 1).
7. Migration run (step 2) — stop here if it fails.
8. Start the backend container (`restart: unless-stopped` or ECS desired count 1), stop timeout at least 30 s.
9. Nginx configuration (Section 3.4), reload.
10. Verification (Section 5).
11. Bootstrap (Section 3.5 step 4).
12. Business settings entered in the dashboard (display name, contact channels, policy links, return period).

### 3.7 Rollback

Keep the previous image tag. Redeploy it if the new version misbehaves; schema changes are expand-and-contract, so the previous image works on the migrated schema. A failed migration leaves the old container running.

### 3.8 Backups and restore rehearsal

Enable RDS automated backups. Rehearse once: restore a snapshot or point in time to a new instance, point a second container at it, check that it starts (schema validation), that the audit-chain and ledger jobs succeed, and that products are served — the same checks passed locally in Task 20A.

### 3.9 Scaling

Single instance. All shared state (sessions, throttle counters, idempotency keys, job claims) is in PostgreSQL, so moving to profile (b) needs no application change.

### 3.10 Open dependencies for this profile

- **S3 adapter:** built in AWS-01 (`S3MediaStorage`); the bucket and role are created in AWS-05.
- **UBD-25 remainder:** customer email through SES is built (AWS-01); guests still receive no message and registration has no contact verification. Recovery answers 503 `CHANNEL_NOT_CONFIGURED` only while `APP_MAIL_TRANSPORT=disabled`.
- UBD-37 domain (certificate, origins, link bases); NFR-SEC-008 value; bootstrap operator decision.

## 4. Profile (b): Production

### 4.1 Components

| Component | Choice | Notes |
|---|---|---|
| Region / data location | As INFRASTRUCTURE.md 3.1 | UBD-29 |
| VPC | Two availability zones; public subnets for the ALB; private subnets for tasks and RDS; VPC endpoints (S3, Secrets Manager/SSM, CloudWatch Logs, ECR) or NAT | |
| Compute | ECS service, at least 2 backend tasks spread over two zones, rolling deployment with deployment circuit breaker | |
| Load balancer | Application Load Balancer, HTTPS listener with ACM certificate, HTTP→HTTPS redirect | Optional CloudFront and AWS WAF in front |
| Database | RDS for PostgreSQL 18 Multi-AZ, encrypted (KMS), `rds.force_ssl=1`, automated backups with point-in-time recovery, deletion protection | Optional read replica for reports later (INFRASTRUCTURE.md 3.2) |
| Media | S3 private bucket, versioning, encryption, Block Public Access; S3 adapter in the backend; access through the task role | Adapter built in AWS-01; settings `APP_S3_*`. Settings added to the start-up checks |
| Email | Amazon SES (approved 2026-12-08); verified sender domain | `SmtpEmailSender` built in AWS-01 |
| Secrets | Secrets Manager (or SSM SecureString); injected as ECS task secrets | Migration secret readable only by the migration task's role |
| Logs and alarms | CloudWatch Logs with retention; CloudWatch alarms | Section 4.9 |
| Registry | ECR with scan on push; immutable tags | |
| WAF | Optional | Application already rate-limits sign-in, registration, recovery, orders, cart, contact form per source and per account |

### 4.2 Environment settings mapping

As Section 3.2, with these differences:

| Variable | Production value / source |
|---|---|
| `APP_DB_URL` | Multi-AZ RDS endpoint, `sslmode=verify-full` with the RDS CA bundle |
| `APP_DATA_KEY`, `APP_LOOKUP_KEY` | Production-only secrets; backed up separately from the database (a restored database needs the matching data key) |
| `APP_ALLOWED_ORIGINS`, `APP_STORE_BASE_URL`, `APP_ADMIN_BASE_URL` | Production `https` hosts (UBD-37) |
| `APP_STAFF_SECOND_FACTOR` | Owner's choice (NFR-SEC-008) |
| `SERVER_TOMCAT_REMOTEIP_INTERNALPROXIES` | Regular expression matching only the ALB subnets' private addresses |
| `APP_DB_POOL_SIZE` | Default 10; (pool × maximum task count) + one-off tasks must stay below the RDS connection limit |
| `APP_STORAGE_MODE` | `s3` with `APP_S3_BUCKET`, `APP_S3_REGION`, `APP_S3_KEY_PREFIX` (AWS-01) |
| Email settings | `APP_MAIL_TRANSPORT=smtp`, `APP_MAIL_HOST`, `APP_MAIL_PORT`, `APP_MAIL_USERNAME`, `APP_MAIL_PASSWORD` (secret), `APP_MAIL_FROM`, `APP_MAIL_FROM_NAME` (AWS-01) |

### 4.3 Network and security groups

| Security group | Inbound | Outbound |
|---|---|---|
| `sg-alb` | 443 (and 80 for redirect) from the internet, or from CloudFront only if CloudFront is used | 8080 to `sg-backend` |
| `sg-backend` | 8080 from `sg-alb`; 8080 from the storefront task security group (image optimizer, internal endpoint) | 5432 to `sg-db`; 443 to VPC endpoints / AWS APIs |
| `sg-db` | 5432 from `sg-backend` and from the migration/bootstrap task security group | — |

### 4.4 ALB routing rules

| Priority | Condition | Action |
|---|---|---|
| 1 | Path `/api/v1/internal/*` (both hosts) | Fixed response 404 |
| 2 | Path `/actuator/*` | Fixed response 404 (target health checks go straight to targets and are not affected) |
| 3 | Host `<shop-host>` or `<admin-host>`, path `/api/*` | Forward to the backend target group (port 8080) |
| — | Other paths | Frontend target groups (outside this document) |

- Target group health check: `GET /actuator/health/readiness`, port 8080, success code 200. Readiness includes the database.
- Deregistration delay at least 30 s (graceful shutdown); ECS `stopTimeout` at least 30 s.
- The ALB appends the client address to `X-Forwarded-For` and sets `X-Forwarded-Proto`; with `internal-proxies` set to the ALB subnets, Tomcat takes the address the ALB saw and ignores client-supplied entries.
- Stickiness is not needed (sessions are in PostgreSQL).
- Keep the ALB idle timeout above the longest request (report statement timeout default 15 s; CSV exports up to 50,000 rows).

### 4.5 Migration and bootstrap procedure

- **Roles** created once, as in Section 3.5 step 1, by the database administrator.
- **Migration** as a one-off ECS task (same image, `SPRING_PROFILES_ACTIVE=production,migrate`, its own task role that can read the migration secret). The deployment waits for exit code 0; non-zero stops the deployment and the running version continues.
- **Bootstrap** once per environment, after the first migration, interactively (ECS Exec into a one-off task, or an operator workstation with database access through a controlled path). Same settings as the service, never the migration credentials. Owner decision still needed on who runs it and how identity is confirmed.

### 4.6 Deployment steps in order

First deployment:

1. Network, security groups, VPC endpoints.
2. RDS Multi-AZ (encrypted, `rds.force_ssl=1`, backups + PITR, deletion protection, not public).
3. S3 bucket; SES domain identity and production access.
4. Secrets.
5. ECR repository; image built, scanned, pushed with an immutable tag.
6. ECS cluster, task definitions (service, migration, bootstrap), IAM task roles (least privilege), CloudWatch log groups with retention.
7. ALB, certificate, listener rules (Section 4.4), target group health check.
8. Roles and database; migration task.
9. ECS service with at least 2 tasks over two zones.
10. Verification (Section 5).
11. Bootstrap; TOTP enrolment.
12. Alarms (Section 4.9) and their recipients (UBD-48).
13. Restore test (Section 4.8) before go-live.
14. Business settings entered in the dashboard.

Each release afterwards: build and scan image → migration task → rolling update of the service with circuit breaker → verification. Promote the image already tested on staging, do not rebuild.

### 4.7 Rollback

ECS deployment circuit breaker returns to the previous task definition when new tasks fail health checks. Otherwise update the service to the previous task definition/image. A defect involving a migration is fixed forward with a new migration (Flyway `clean` disabled, no down migrations). Point-in-time restore is the last resort.

### 4.8 Backups and restore testing

- RDS automated backups with point-in-time recovery; retention per TGT-25 (proposed) and UBD-29.
- Restore test before go-live and periodically (TGT-26, proposed): restore to a new instance, start a task against it, confirm schema validation, audit-chain and inventory-ledger jobs, and spot-check orders. Record the time against TGT-23 (proposed).
- Data keys backed up separately and access-controlled.
- S3 versioning for media (TGT-27, proposed).

### 4.9 Observability

Alarms on: ALB 5xx rate and target response time; unhealthy target count; RDS CPU, free storage, connections; ECS task restarts; log patterns for failed scheduled jobs (audit-chain-verification, inventory-ledger-check), notification failures, and the ACCESS_DENIED summary warning. The application exposes no metrics endpoint (actuator `health` only), so these come from ALB, RDS, ECS and log metric filters. Logs are JSON with a correlation id (`X-Request-Id`).

### 4.10 Scaling notes

- Sessions, throttle counters, idempotency keys and job claims are in PostgreSQL; any task can serve any request.
- `audit-chain-verification` and `inventory-ledger-check` run once per tick across all tasks (`runOnce`).
- Notification delivery is safe on several tasks (each message claimed once).
- The ACCESS_DENIED audit cap (10 per principal per 10 min) is per task; with N tasks up to 10 × N records. Requests are always refused.
- Argon2id hashing is bounded per task by its CPU count; sign-in capacity grows with task CPU and count.
- The local load test is not a production capacity figure; repeat on staging if one is needed.

### 4.11 Open dependencies for this profile

S3 adapter (deployment task); UBD-25 email provider and adapter (G-01, High — without it customers cannot recover accounts and receive no order emails); UBD-37 domain; NFR-SEC-008 value; UBD-29 retention and data location; UBD-48 alert recipients; bootstrap operator decision; pricing by the owner.

## 5. Verification Steps (both profiles)

Run from outside (internet) unless stated. Expected results are those observed on the local production container in Task 20A, plus the deployment-specific checks.

| # | Check | Expected |
|---|---|---|
| V-1 | `GET /actuator/health`, `/actuator/health/liveness`, `/actuator/health/readiness` on the target (from inside the VPC) | 200, no details |
| V-2 | Same paths through the public host | 404 at the proxy (Sections 3.4 / 4.4) |
| V-3 | Other actuator paths (`/actuator/info`, `/actuator/env`, `/actuator/metrics`, `/actuator/prometheus`) and the API docs / Swagger UI paths on the target | 401 (as observed locally) |
| V-4 | `GET /api/v1/internal/media/<id>/original` through the public host | Refused at the proxy (404) |
| V-5 | Any public API response headers | `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy: no-referrer`, `Content-Security-Policy: default-src 'none'`, `Strict-Transport-Security` present over HTTPS |
| V-6 | Cookies set by the API | `Secure`, `SameSite=Lax`; session cookies `__Host-` prefixed |
| V-7 | `http://` request | Redirect to `https://` |
| V-8 | Start-up log | JSON lines; no ERROR; schema validated; no "Missing required production settings" / "Unsafe production configuration" |
| V-9 | On the database: `SELECT usename, ssl FROM pg_stat_ssl JOIN pg_stat_activity USING (pid) WHERE datname = 'commerce'` | Service connections use `commerce_app` with `ssl = t` |
| V-10 | `commerce.flyway_schema_history` | All rows successful; latest version equals the release |
| V-11 | Client address | Repeated wrong sign-ins from one client reach 429 for that client only; another client unaffected |
| V-12 | Product image upload | 201; the object appears under `media/products/` in the bucket (AWS-01 adapter; guide AWS-05/AWS-07) |
| V-13 | Customer recovery request | 503 `CHANNEL_NOT_CONFIGURED` until an email adapter exists (UBD-25) |
| V-14 | Next day: scheduled jobs | `audit-chain-verification` and `inventory-ledger-check` succeeded once (not once per task) |
| V-15 | Graceful stop of one task | In-flight requests complete; no 5xx at the ALB during a rolling update |

## 6. Revision History

| Version | Date | Author | Change |
|---|---|---|---|
| 1.0 | 2026-12-08 | Task 20A (backend acceptance) | First handoff: learning/staging and production profiles, settings mapping, routing, migration/bootstrap order, verification. Nothing provisioned; no prices |
| 1.1 | 2026-12-08 | AWS-01 | Points to AWS_MANUAL_DEPLOYMENT_GUIDE.md for Profile (a); S3 and SES rows and settings updated (adapters built, SES approved). |
