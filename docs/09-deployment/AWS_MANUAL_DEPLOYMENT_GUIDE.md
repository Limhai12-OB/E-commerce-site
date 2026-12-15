# Manual AWS Deployment Guide — Backend (Learning / Staging Profile)

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | OPS-004 |
| Title | Manual AWS Deployment Guide — Backend |
| Version | 1.1 |
| Status | Draft — Pending Project Owner Review |
| Phase | AWS-01 — Deployment preparation (the guide is executed by the owner in AWS-02 to AWS-08) |
| Date | 2026-12-08 |
| Files used | `infrastructure/aws/` (Compose, Nginx, environment example, RDS SQL, IAM policies), `infrastructure/docker/backend.Dockerfile` |
| Related documents | [AWS Deployment Handoff](AWS_DEPLOYMENT_HANDOFF.md) (profiles A and B), [Infrastructure](INFRASTRUCTURE.md), [Bootstrap](BOOTSTRAP.md), [Deployment Readiness Checklist](../08-development/BACKEND_DEPLOYMENT_READINESS_CHECKLIST.md), [Configuration Inventory](../08-development/BACKEND_CONFIGURATION_INVENTORY.md) |

> **Nothing in this guide has been executed on AWS.** AWS-01 prepared and verified the files locally only: Docker, a PostgreSQL 18.7 container that rehearses RDS's non-superuser master, an S3-compatible emulator (S3Mock), and a local SMTP server that requires STARTTLS and authentication. Each phase below records what was verified locally and what can only be verified on AWS.
>
> **No prices are given.** Every phase names the services that may charge. Check them with the AWS Pricing Calculator and the service pricing pages for your region before you create anything, and set a budget alarm first (AWS-02).
>
> **The AWS console changes over time.** Menu names below describe the intent; if a label differs, follow the AWS documentation for that service.

## 2. What You Will Build (Profile A — Learning and Staging)

```
                Internet (HTTPS 443, HTTP 80 → redirect)
                                │
                     ┌──────────▼───────────┐   public subnet (one AZ)
                     │  EC2 instance        │   security group sg-commerce-web
                     │  Docker Compose:     │   inbound 80, 443 from anywhere; SSH from your IP only
                     │   nginx  :80 :443  ──┼──► backend :8080 (private Compose network only)
                     │   backend (Spring)   │
                     └───┬──────────┬───────┘
          IAM role via   │          │ TLS (verify-full), port 5432
          instance profile          │
                ┌────────▼──┐   ┌───▼──────────────────────┐ private subnets (two AZs, no internet route)
                │ S3 bucket │   │ RDS PostgreSQL 18        │ security group sg-commerce-db
                │ (private) │   │ Single-AZ, not public    │ inbound 5432 from sg-commerce-web only
                └───────────┘   └──────────────────────────┘
                Amazon SES SMTP (port 587, STARTTLS)  ◄── backend (outbound)
```

Profile A is **not production-grade**: one instance, one availability zone for compute, a Single-AZ database, and no load balancer. It is for learning AWS, testing the REST API and product media, and preparing frontend integration. Profile B (production) is described in the [handoff, Section 4](AWS_DEPLOYMENT_HANDOFF.md) and in Section 14 of this guide.

## 3. Values Worksheet

Decide these before AWS-03 and keep them in your password manager. Placeholders used throughout:

| Placeholder | Meaning | Example form (not a real value) |
|---|---|---|
| `<aws-region>` | One region for everything | `ap-southeast-1` |
| `<account-id>` | 12-digit AWS account number | — |
| `<bucket-name>` | Globally unique, lower case, no dots | `yourshop-media-learning-<random>` |
| `<rds-endpoint>` | Shown by RDS after creation | `commerce-learning.xxxx.<aws-region>.rds.amazonaws.com` |
| `<master-user>` | RDS master user name | `commerce_admin` |
| `<api-host>` | DNS name for the API | `api.<your-domain>` |
| `<storefront-host>`, `<dashboard-host>` | Future frontend hosts | `shop.<your-domain>`, `admin.<your-domain>` |
| `<your-ip>/32` | Your current public IP, for SSH | — |
| `<version>` | Release tag of the image | Git short commit, e.g. `a1b2c3d` |

Passwords and keys (never in Git, never in a chat or ticket): RDS master password, `commerce_owner` password, `commerce_app` password, `APP_DATA_KEY`, `APP_LOOKUP_KEY`, SES SMTP credentials, first-owner and first-administrator passwords.

---

## 4. AWS-02 — Account, Billing and Region Preparation

**Learning objective.** A safe AWS account: root locked away, a daily-use administrator with MFA, billing alerts, and one chosen region.

**Prerequisites.** An AWS account (created by you; AWS-01 did not create one), an authenticator app, a payment method.

**Console actions.**
1. Sign in as root once. Enable MFA on the root user. Do not create root access keys.
2. Enable IAM Identity Center (or, if you prefer, create one IAM user) and create an administrative user for yourself with MFA. Use it for everything from now on.
3. Billing: enable billing alerts; create an **AWS Budgets** cost budget with email alerts at a low monthly amount you choose (for example at 50 % and 100 % of it). Enable Cost Explorer.
4. Choose `<aws-region>`. Confirm in the console that the region offers everything this guide needs: EC2 (your chosen instance family), RDS for PostgreSQL **18** (`aws rds describe-db-engine-versions --engine postgres --region <aws-region> --query "DBEngineVersions[?starts_with(EngineVersion,'18')].EngineVersion"`), S3, and SES SMTP. AWS lists RDS for PostgreSQL 18.1 to 18.7; the application is tested on 18.7.
5. Install the AWS CLI v2 on your Mac and sign in with IAM Identity Center: `aws configure sso`, then `aws sts get-caller-identity`.

**Expected results.** Root has MFA and no keys; you work as an administrative user; a budget exists; `aws sts get-caller-identity` shows your administrative identity.

**Verification.** IAM → Security recommendations shows no root access keys and MFA enabled. Budgets lists your budget.

**Common failures.** CLI uses an old profile (`AWS_PROFILE` set elsewhere); budget alerts not confirmed by email; region chosen where PostgreSQL 18 or SES is not offered.

**Security.** Never use root for daily work. Never create long-lived access keys for yourself if SSO works; never for the application.

**Costs.** Budgets and IAM Identity Center have no direct charge for this use (confirm on their pricing pages). Nothing billable is created in this phase.

**Cleanup.** Keep the account settings. At the end of the learning period, follow Section 16.

---

## 5. AWS-03 — Networking and EC2

**Learning objective.** A VPC with one public subnet for the instance and private subnets for the database; an EC2 instance that runs Docker; only the ports you intend are open.

**Prerequisites.** AWS-02. Decide the CPU architecture (Section 5.1).

### 5.1 Instance type and architecture

| Choice | Example families | Image you build on the Mac |
|---|---|---|
| ARM64 (AWS Graviton) | `t4g` | `docker build` (native on Apple Silicon) |
| AMD64 (x86) | `t3`, `t3a` | `docker buildx build --platform linux/amd64` |

An image runs only on the architecture it was built for; an ARM64 image built on the Mac will **not** run on an AMD64 instance (`exec format error`). AWS-01 built and started both (Section 18). Memory: the backend container is limited to 1.5 GiB by default (`BACKEND_MEM_LIMIT`), Nginx to 128 MiB, plus the operating system; an instance with **4 GiB** gives headroom. With 2 GiB, lower `BACKEND_MEM_LIMIT` to `1024m` and watch memory (Section 12). The owner decides the size after checking prices; the local load test of Task 20A is not a capacity figure for AWS.

### 5.2 Console actions

1. **VPC** → *Create VPC* → "VPC and more": 2 availability zones, **1 public subnet** used for EC2 (the wizard creates one per AZ; that is fine), **2 private subnets** (for RDS), **NAT gateways: None**, **VPC endpoints: S3 Gateway** (optional; see costs). DNS hostnames and resolution enabled.
2. **Security groups** (in that VPC):
   - `sg-commerce-web` (EC2): inbound TCP 443 from `0.0.0.0/0` (and `::/0` if you use IPv6), TCP 80 from `0.0.0.0/0` (certificate challenge and redirect only), TCP 22 from `<your-ip>/32` **only** — or no SSH rule at all if you use Session Manager. Outbound: default (all).
   - `sg-commerce-db` (RDS, used in AWS-04): inbound TCP 5432 **from the security group `sg-commerce-web`** (not from an IP range). No other inbound rule.
   - Never add 8080 or 5432 from the internet.
3. **IAM role** `commerce-backend-ec2` (trust policy `infrastructure/aws/iam/ec2-trust-policy.json`). Attach the media policy after AWS-05 creates the bucket; optionally `AmazonSSMManagedInstanceCore` for Session Manager.
4. **EC2** → *Launch instance*: Amazon Linux 2023 (architecture matching 5.1), the public subnet, *auto-assign public IP* on (or attach an Elastic IP later), `sg-commerce-web`, the IAM instance profile `commerce-backend-ec2`, a key pair (if using SSH), root volume gp3 30 GiB encrypted. **Advanced → Metadata**: IMDSv2 *required*, **metadata response hop limit 2** (containers sit one network hop behind the host; with hop limit 1 the backend cannot obtain the role's credentials).

### 5.3 Terminal commands (on the instance)

```bash
ssh -i <key.pem> ec2-user@<public-ip>            # or: aws ssm start-session --target <instance-id>
sudo dnf update -y
sudo dnf install -y docker
sudo systemctl enable --now docker
sudo usermod -aG docker ec2-user && exit         # sign in again for the group to apply
# Docker Compose v2 plugin (not packaged in Amazon Linux 2023):
sudo mkdir -p /usr/local/lib/docker/cli-plugins
sudo curl -fsSL -o /usr/local/lib/docker/cli-plugins/docker-compose \
  "https://github.com/docker/compose/releases/latest/download/docker-compose-linux-$(uname -m)"
sudo chmod +x /usr/local/lib/docker/cli-plugins/docker-compose
docker compose version
timedatectl status                               # "System clock synchronized: yes" (TOTP needs correct time)
sudo mkdir -p /opt/commerce/{nginx,rds-ca,certbot-webroot,releases} && sudo chown -R ec2-user /opt/commerce
```

**Expected results.** `docker compose version` prints a v2 version; the clock is synchronised; `/opt/commerce` exists.

**Verification.** From your Mac: `nc -vz <public-ip> 22` succeeds only from your IP; `nc -vz <public-ip> 8080` times out. On the instance: `TOKEN=$(curl -s -X PUT http://169.254.169.254/latest/api/token -H "X-aws-ec2-metadata-token-ttl-seconds: 60"); curl -s -H "X-aws-ec2-metadata-token: $TOKEN" http://169.254.169.254/latest/meta-data/iam/info` shows the role.

**Common failures.** Wrong architecture AMI vs. image; SSH open to `0.0.0.0/0`; hop limit left at 1 (S3 uploads later answer 503 and the log shows a credentials error); no public IP; security group of the wrong VPC.

**Security.** SSH only from your address (update the rule when your IP changes) or use Session Manager with no port 22 at all. Keep the key pair file private (`chmod 400`). Patch with `sudo dnf update` regularly.

**Costs (check before creating).** EC2 instance hours by type; EBS gp3 storage; **public IPv4 addresses are charged per hour** (including Elastic IPs, attached or not); data transfer out. **NAT gateways have an hourly and per-GB charge — this design does not need one** (the instance is in a public subnet; RDS needs no internet). An S3 *gateway* endpoint is documented by AWS as having no additional charge; *interface* endpoints are charged and are not used here. An Application Load Balancer is not used in Profile A.

**Cleanup.** Terminate the instance; delete its EBS volume if not deleted on termination; release any Elastic IP; delete the key pair; delete the VPC (after RDS, Section 16).

---

## 6. AWS-04 — Amazon RDS for PostgreSQL

**Learning objective.** A private PostgreSQL 18 database, reachable only from the EC2 instance over verified TLS, with separate migration and runtime roles.

**Prerequisites.** AWS-03 (VPC, private subnets, `sg-commerce-db`).

### 6.1 Console actions

1. **RDS → Subnet groups** → create `commerce-private` with the two **private** subnets (two AZs are required even for Single-AZ).
2. **RDS → Parameter groups** → create a parameter group for family `postgres18`; set `rds.force_ssl = 1` (already the default on recent versions — verify). Leave other parameters at default.
3. **Create database** → Standard create → PostgreSQL → engine version **18.x** (18.7 matches local testing) → template *Dev/Test* or *Free tier* if offered → Single-AZ → instance class: a small burstable class (check price) → storage gp3, smallest size you are comfortable with, **storage autoscaling** with a maximum → master user `<master-user>`, password from your password manager (do not let it appear in screenshots) → **Public access: No** → VPC as above, subnet group `commerce-private`, security group `sg-commerce-db` only → database authentication: password → initial database name: leave empty (the script creates `commerce`) → parameter group from step 2 → **automated backups on**, retention you choose (1–35 days) → encryption on (default KMS key) → deletion protection on (you will turn it off before cleanup) → Performance Insights / Enhanced Monitoring: off unless you want them (check cost).

### 6.2 Terminal commands (on the EC2 instance)

```bash
# RDS certificate authority bundle, for sslmode=verify-full (application and psql)
curl -fsSL -o /opt/commerce/rds-ca/global-bundle.pem https://truststore.pki.rds.amazonaws.com/global/global-bundle.pem
# psql client in a throwaway container (same major version as the server); repository files copied to /opt/commerce
alias pg18='docker run --rm -it -v /opt/commerce:/opt/commerce:ro postgres:18.7-alpine3.24'
read -rs OWNER_PW; echo; read -rs APP_PW; echo          # new passwords for commerce_owner and commerce_app
pg18 psql "host=<rds-endpoint> port=5432 dbname=postgres user=<master-user> sslmode=verify-full sslrootcert=/opt/commerce/rds-ca/global-bundle.pem" \
  -v owner_password="$OWNER_PW" -v app_password="$APP_PW" -v master_user=<master-user> \
  -f /opt/commerce/rds/01-create-roles-and-database.sql
unset OWNER_PW APP_PW
```

`01-create-roles-and-database.sql` must run as the **RDS master user**: only it can create roles and the database. It creates `commerce_owner` (migration identity: owns the schema; used only by the one-off migration task) and `commerce_app` (runtime identity: data access only, granted by Flyway after each migration). AWS-01 rehearsed this script as a non-superuser role with `CREATEROLE CREATEDB` on PostgreSQL 18.7 — the same privilege shape as the RDS master — and then applied all 40 migrations as `commerce_owner` (Section 18).

**Expected results.** `CREATE ROLE`, `CREATE DATABASE`, `ALTER DATABASE` lines, no `ERROR`.

**Verification.** After AWS-06's migration task: `pg18 psql "<master connection with dbname=postgres>" -f /opt/commerce/rds/02-verify.sql` → server 18.x, `UTC`, extensions `citext` and `pg_trgm`, 40 successful migrations (in this release), and `0, f, f, f` for the runtime-role checks.

**Common failures.** `could not translate host name` (instance not in the same VPC or DNS hostnames off); timeout (security group rule references an IP range instead of `sg-commerce-web`); `certificate verify failed` (bundle missing or wrong path, or `sslmode=verify-full` with the instance IP instead of the endpoint name); `must be able to SET ROLE "commerce_owner"` (the `GRANT ... WITH SET TRUE` line was skipped).

**Security.** Database not publicly accessible; inbound only from the application security group; TLS verified; the master user is for provisioning, rotation and emergencies only — never in `backend.env`; the migration password is never stored on the server (entered per migration run); the runtime role cannot create or alter objects, cannot change the migration history, the audit log, the stock ledger or order snapshots (enforced by grants and triggers).

**Password rotation.** `infrastructure/aws/rds/03-rotate-password.sql` (run as master), then update `APP_DB_PASSWORD` in `backend.env` and recreate the backend container. Rotate `commerce_owner` before the next migration. Rotate the master password in the RDS console (*Modify*).

**Costs (check before creating).** Instance hours by class; storage GB-month; backup storage beyond the free allowance; snapshots you keep; Multi-AZ roughly doubles instance cost (not used in Profile A); Performance Insights and Enhanced Monitoring if enabled; RDS Extended Support charges apply if a major version passes its end of standard support (PostgreSQL 18: listed by AWS as 28 February 2031).

**Cleanup.** Turn off deletion protection → delete the instance (choose whether to keep a final snapshot; snapshots keep costing) → delete manual snapshots you no longer need → delete the subnet group and parameter group.

---

## 7. AWS-05 — Amazon S3 and IAM

**Learning objective.** A private, encrypted media bucket that only the EC2 role can use, and only under one prefix.

**Prerequisites.** AWS-03 (role `commerce-backend-ec2`).

### 7.1 Console actions

1. **S3 → Create bucket** `<bucket-name>` in `<aws-region>`: Object Ownership **Bucket owner enforced** (ACLs disabled); **Block all public access: on** (all four); Versioning: on (recommended: protects against accidental deletion; noncurrent versions expire per the lifecycle rule) or off (cheaper); Default encryption **SSE-S3** (or SSE-KMS — then add `kms:GenerateDataKey` and `kms:Decrypt` on that key to the role policy).
2. Bucket → Permissions → **Bucket policy**: paste `infrastructure/aws/iam/s3-bucket-policy.json` with `<bucket-name>` filled in (refuses non-TLS access).
3. Bucket → Management → **Lifecycle rules**: create the two rules of `infrastructure/aws/iam/s3-lifecycle.json` (abort incomplete multipart uploads after 1 day; expire noncurrent versions after 30 days). No rule may expire current objects under `media/`: images are referenced by the database.
4. **IAM → Roles → `commerce-backend-ec2` → Add permissions → Create inline policy** from `infrastructure/aws/iam/ec2-backend-media-policy.json` (bucket name filled in; prefix `media/` must equal `APP_S3_KEY_PREFIX`).
5. Make sure the EC2 instance has this role attached (*Actions → Security → Modify IAM role*).

### 7.2 How the application uses the bucket

| Aspect | Behaviour (AWS-01) |
|---|---|
| Object key | `APP_S3_KEY_PREFIX` + `products/{product id}/{random UUID}.{jpg\|png\|webp}`. Generated by the server; the uploaded file name is never used. The database stores the key without the prefix — never a URL |
| Credentials | AWS default credentials chain → EC2 instance profile (IMDSv2). No access keys in any file |
| Public access | None. The bucket stays private; there are no presigned URLs and no public object URLs. Images are served by the application: staff previews at `/api/v1/admin/media/{id}/content` (signed-in staff), and published product images at `/api/v1/internal/media/{id}/original` for the storefront's image optimizer over the private network only (Nginx refuses `/api/v1/internal/` from the internet) |
| Failures | Timeouts, access denied, missing bucket → HTTP 503 `STORAGE_UNAVAILABLE` (Retry-After 30); logs record the S3 status and error code only |
| Consistency | Upload writes the object, then the database row in a transaction; a failed transaction deletes the object. Deletion removes the row, then the object after commit. Anything left behind (for example a crash between the two) is removed by the daily orphan clean-up after 24 h, which never deletes a key referenced by `product_media` and never touches keys outside `<prefix>products/` |

### 7.3 Verification (after AWS-06)

```bash
# On the instance: the role works and is limited to the prefix
docker run --rm amazon/aws-cli s3 ls s3://<bucket-name>/media/products/ --region <aws-region>     # allowed (may be empty)
docker run --rm amazon/aws-cli s3 ls s3://<bucket-name>/ --region <aws-region>                   # AccessDenied (expected)
```

Then upload an image through the dashboard API as a staff user with `CATALOG_MANAGE` (Section 11), publish the product, and check the object appears under `media/products/<product id>/`. From the internet, `https://<api-host>/api/v1/internal/media/<id>/original` must answer 404; `https://<bucket-name>.s3.<aws-region>.amazonaws.com/media/...` must answer 403.

**Common failures.** 503 `STORAGE_UNAVAILABLE` with `AccessDenied` in the log (policy prefix differs from `APP_S3_KEY_PREFIX`, or role not attached); credentials error (IMDS hop limit 1); `NoSuchBucket` (name or region typo — the application treats it as unavailable, never as "image missing").

**Security.** No public bucket, no ACLs, TLS-only bucket policy, least-privilege role (no `s3:*`, no bucket-wide delete), no IAM user keys. EXIF metadata is not stripped from originals (SR-06, open); originals are not publicly reachable.

**Costs (check before creating).** S3 storage GB-month (and noncurrent versions if versioning is on), requests (PUT/GET/LIST), data transfer out to the internet (images go out through EC2, so EC2 data-transfer pricing applies); SSE-KMS adds KMS request charges (SSE-S3 does not).

**Cleanup.** Empty the bucket (all versions: *Empty* button), delete the bucket, delete the inline policy.

**Moving existing local images to S3 (only if you want to keep them).** The database keys do not change: for each file under the local `var/media/products/...`, upload it to `s3://<bucket-name>/<prefix>products/...` with the same relative path and its content type, e.g. `aws s3 cp var/media/products s3://<bucket-name>/media/products --recursive --content-type <per extension>` (run per extension: `--exclude "*" --include "*.png" --content-type image/png`). Then point the application at the bucket; verify every `product_media.storage_key` exists (`aws s3api head-object`). Not needed for an empty start (owner decision: the business starts with an empty database). AWS-01 uploaded nothing to AWS.

**CloudFront (future, not approved).** A CloudFront distribution with origin access control in front of the bucket (or in front of the storefront's image optimizer) would cache images near customers. It is a possible optimization for Profile B; it is not part of this design and needs a separate decision.

---

## 8. AWS-06 — Spring Boot Backend Deployment

**Learning objective.** Build a versioned image on the Mac, move it to the instance, migrate the database with the migration identity, start the backend with the runtime identity, and create the first two staff accounts.

**Prerequisites.** AWS-03, AWS-04 (roles and database), AWS-05 (bucket and role policy).

### 8.1 Build and transfer the image (no registry, no pipeline)

```bash
# On the Mac, from the repository root, at the commit you deploy
VERSION=$(git rev-parse --short HEAD)
# ARM64 instance (t4g):
docker build -f infrastructure/docker/backend.Dockerfile -t commerce-backend:$VERSION backend
# AMD64 instance (t3/t3a):
docker buildx build --platform linux/amd64 -f infrastructure/docker/backend.Dockerfile \
  -t commerce-backend:$VERSION --load backend
docker image inspect -f '{{.Architecture}}' commerce-backend:$VERSION     # arm64 or amd64 — must match the instance
docker save commerce-backend:$VERSION | gzip > commerce-backend-$VERSION.tar.gz
scp commerce-backend-$VERSION.tar.gz ec2-user@<public-ip>:/opt/commerce/releases/
scp -r infrastructure/aws/{docker-compose.aws.yml,backend.env.example,nginx,rds} ec2-user@<public-ip>:/opt/commerce/
# On the instance
gunzip -c /opt/commerce/releases/commerce-backend-$VERSION.tar.gz | docker load
```

Alternative: clone the repository on the instance and run the same `docker build` there (needs Git and enough memory/CPU on the instance; the build downloads Maven dependencies). Keep at least the previous image on the instance for rollback (Section 15). The Maven stage of the Dockerfile always runs natively on the build machine, so the AMD64 build on Apple Silicon took about 22 s in AWS-01 rather than a fully emulated build.

### 8.2 Configure

```bash
cd /opt/commerce
cp backend.env.example backend.env && chmod 600 backend.env
openssl rand -base64 32     # → APP_DATA_KEY
openssl rand -base64 32     # → APP_LOOKUP_KEY (a different value)
vi backend.env              # fill every <placeholder>; keep APP_MAIL_TRANSPORT=disabled until AWS-08
echo "BACKEND_IMAGE=commerce-backend:<version>" > .env    # Compose reads the image tag from here
cp nginx/commerce-http-only.conf.template nginx/commerce.conf   # until the certificate exists (AWS-07)
sed -i 's/api.example.invalid/<api-host>/g' nginx/commerce.conf
docker compose -f docker-compose.aws.yml config -q && echo valid
```

Keys: store `APP_DATA_KEY` and `APP_LOOKUP_KEY` in your password manager **and** an offline copy before the first start. They are never generated by the application and never stored in the database. Losing `APP_DATA_KEY` makes the staff second-factor secrets and queued recovery links unreadable (staff then need a second-factor reset); changing `APP_LOOKUP_KEY` invalidates outstanding recovery and setup links and resets abuse counters. Rotation of the data key is supported by configuration (`app.crypto.data-key-id`, `app.crypto.retired-data-keys`): set the new key as `APP_DATA_KEY` with a new identifier `APP_CRYPTO_DATAKEYID=<n>` (default 1), and keep each old key as `APP_CRYPTO_RETIREDDATAKEYS_<old id>=<old key>` so existing ciphertexts stay readable (Configuration Inventory). There is no automatic re-encryption job; keep retired keys for as long as records encrypted with them may exist. Do not restore a database backup without the keys that were current when it was taken.

### 8.3 Migrate (migration identity, one-off)

```bash
read -rs APP_DB_MIGRATION_PASSWORD; export APP_DB_MIGRATION_PASSWORD
docker compose -f docker-compose.aws.yml run --rm migrate
unset APP_DB_MIGRATION_PASSWORD
```

Expected: `Successfully applied 40 migrations` (first run) or `Schema "commerce" is up to date` and `Schema migration finished; exiting migration task`, exit code 0. The running service never has the migration password and never migrates (`spring.flyway.enabled=false` in production; start-up refuses the migration role as runtime user). Then run `02-verify.sql` (Section 6.2).

### 8.4 Start

```bash
docker compose -f docker-compose.aws.yml up -d
docker compose -f docker-compose.aws.yml ps            # backend "healthy", nginx "running"
docker compose -f docker-compose.aws.yml logs --tail 50 backend
```

The production start-up check refuses unsafe settings and stops with `Unsafe production configuration: ...` (exit 1): missing or non-S3 storage, emulator settings, plain-HTTP origins or links, missing second-factor policy, equal data and lookup keys, the migration role as runtime user, an email transport that is neither `smtp` nor `disabled`, SMTP without TLS or credentials. AWS-01 confirmed each refusal with the production image.

### 8.5 First staff accounts (bootstrap)

```bash
docker compose -f docker-compose.aws.yml run --rm bootstrap \
  --step=owner --email=<owner address> --name="<owner full name>"
docker compose -f docker-compose.aws.yml run --rm bootstrap \
  --step=administrator --email=<administrator address> --name="<administrator full name>"
```

The password is typed twice without echo (or piped from a password manager); it is never an argument or environment variable. The first command refuses to run once any staff account exists; the second only while the owner is the only account. Both write a `STAFF_BOOTSTRAPPED` audit record. Both people enrol the second factor at their first sign-in (`APP_STAFF_SECOND_FACTOR`). There is no HTTP bootstrap endpoint and no default password. Record outside the system who ran each step and when (BOOTSTRAP.md Section 5; operator identity check is an open business decision). AWS-01 rehearsed `--step=owner` in the production image and confirmed that a second run is refused.

**Verification.**
```bash
curl -s http://localhost/ -H "Host: <api-host>"        # before TLS: 404 (only the challenge path is served)
docker compose -f docker-compose.aws.yml exec backend wget -qO- http://127.0.0.1:8080/actuator/health/readiness   # {"status":"UP"}
docker compose -f docker-compose.aws.yml exec backend wget -qO- http://127.0.0.1:8080/api/v1/public/categories    # []
```

**Common failures.** `exec format error` (architecture mismatch); backend restarts with `Unsafe production configuration` (read the listed items); `PSQLException: ... certificate` (CA bundle path or `sslmode`); readiness DOWN (security group, password, or database name); `Schema validation` errors (migration task not run for this release); out-of-memory restarts (raise the instance size or lower `BACKEND_MEM_LIMIT` and `MaxRAMPercentage`).

**Security.** `backend.env` is `chmod 600` and owned by you or root; the container runs as uid 10001 with a read-only root file system, no Linux capabilities and `no-new-privileges`; 8080 is not published on the host.

**Costs.** No new AWS resources in this phase (EBS space for images; data transfer for `scp` is inbound and normally not charged — confirm).

**Cleanup.** `docker compose -f docker-compose.aws.yml down` (keeps data: it lives in RDS and S3); `docker image prune` for old images beyond the rollback copy.

---

## 9. AWS-07 — Domain, Nginx and HTTPS

**Learning objective.** A DNS name for the API, a free publicly trusted certificate, HTTPS with HTTP redirect, and the edge rules that keep internal paths private.

**Prerequisites.** A domain you own (UBD-37 open: no domain is assumed here). AWS-06 running with the HTTP-only Nginx configuration.

**Console / registrar actions.** Create a DNS **A record** `<api-host>` → the instance's public IPv4 (use an **Elastic IP** so it survives stop/start — note it is charged per hour). If your domain is in Route 53: hosted zone → create record. AAAA only if you configured IPv6.

**Terminal commands (instance).**
```bash
dig +short <api-host>                                    # must print the instance IP
docker run --rm -v /etc/letsencrypt:/etc/letsencrypt -v /opt/commerce/certbot-webroot:/var/www/certbot \
  certbot/certbot certonly --webroot -w /var/www/certbot -d <api-host> \
  --email <your-email> --agree-tos --no-eff-email
cp nginx/commerce.conf.template nginx/commerce.conf && sed -i 's/api.example.invalid/<api-host>/g' nginx/commerce.conf
cp nginx/snippets/api-docs-disabled.conf nginx/snippets/api-docs.conf     # documentation closed (AWS-07.1 default)
docker compose -f docker-compose.aws.yml up -d nginx      # picks up the snippets mount if the Compose file changed
docker compose -f docker-compose.aws.yml exec nginx nginx -t && docker compose -f docker-compose.aws.yml exec nginx nginx -s reload
# Renewal (twice daily is the usual cadence; certbot renews only when due):
( crontab -l 2>/dev/null; echo '17 3,15 * * * docker run --rm -v /etc/letsencrypt:/etc/letsencrypt -v /opt/commerce/certbot-webroot:/var/www/certbot certbot/certbot renew --quiet && docker compose -f /opt/commerce/docker-compose.aws.yml exec nginx nginx -s reload' ) | crontab -
```
Try the first issuance against the Let's Encrypt staging environment (`--test-cert`) if you are experimenting, to avoid rate limits; then repeat without it.

**What the Nginx template does (verified locally in AWS-01 with nginx 1.30 and a self-signed certificate).**

| Request | Result |
|---|---|
| `http://<api-host>/...` | 301 to `https://` (only `/.well-known/acme-challenge/` is served over HTTP) |
| `https://<api-host>/api/...` | Proxied to the backend; `Host`, `X-Forwarded-Proto/Host/Port` set; `X-Forwarded-For` **replaced** by the client address |
| `/api/v1/internal/...` | 404 at the edge |
| `/actuator/health/liveness`, `/actuator/health/readiness` | Proxied (status only, no details) |
| any other `/actuator/...` | 404 |
| `/v3/api-docs...`, `/swagger-ui...` | 404 with `snippets/api-docs-disabled.conf` (default, and always with private-tunnel mode); with the restricted snippet, 403 outside the allowlist and proxied inside it (Section 9A) |
| Port 8443 (private listener, AWS-07.2) | Published on `127.0.0.1` only, never in the security group; reached through Session Manager port forwarding (Section 9B). Only client `172.30.0.1`; documentation (GET only) and `/api/` proxied; internal and actuator paths 404 |
| anything else | 404 |
| Upload body over 12 MB | 413 at the edge (the application limits images to 10 MB) |

Security headers (HSTS, `nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy: no-referrer`, deny-all CSP) come from the application; HSTS is sent because the backend trusts Nginx's `X-Forwarded-Proto`. The backend trusts forwarded headers **only from Nginx's fixed address** `172.30.0.10` (`SERVER_TOMCAT_REMOTEIP_INTERNALPROXIES`): AWS-01 verified that with a different trusted address the backend stops treating the request as HTTPS (no HSTS), so a spoofed `X-Forwarded-*` from anything else is ignored. Cookies (`__Host-` session cookies, `XSRF-TOKEN`) and the `X-XSRF-TOKEN` header pass through unchanged.

**Verification.**
```bash
curl -sI https://<api-host>/api/v1/public/categories | head -1                # HTTP/2 200
curl -sI https://<api-host>/api/v1/public/categories | grep -i strict-transport  # present
curl -s -o /dev/null -w "%{http_code}\n" https://<api-host>/api/v1/internal/media/00000000-0000-0000-0000-000000000000/original  # 404
curl -s -o /dev/null -w "%{http_code}\n" https://<api-host>/actuator/env      # 404
curl -s -o /dev/null -w "%{http_code}\n" http://<api-host>/api/v1/public/categories  # 301
```
An external TLS test (for example SSL Labs) should show TLS 1.2/1.3 only.

**Common failures.** Certbot fails: DNS not yet pointing at the instance, port 80 closed, HTTP-only config not active; Nginx refuses to start with the full template before the certificate exists (use the HTTP-only template first); renewal succeeds but Nginx keeps the old certificate (reload missing).

**Security.** Port 80 serves nothing but the challenge and redirect; TLS 1.2+; no server version string; internal and operational paths closed at the edge as well as in the application.

**Costs.** Domain registration (registrar) and, if used, Route 53 hosted zone and queries; Elastic IP hours. Let's Encrypt certificates have no charge. (ACM certificates are free but cannot be installed on an EC2 instance's Nginx — they need a load balancer or CloudFront, Profile B.)

**Cleanup.** Delete the DNS record (and the hosted zone if created for this); release the Elastic IP; remove the crontab line.

## 9A. AWS-07.1 — Restricted Swagger UI and OpenAPI (optional, for a testing period)

**Purpose.** Let named developers explore and call the deployed API through Swagger UI before the frontends exist, without publishing the documentation. It is **off by default** and stays off unless you switch it on as below. Switch it off again when the testing period ends.

**How it is protected (three independent layers).**

| Layer | Where | Refuses |
|---|---|---|
| Edge allowlist | Nginx, `snippets/api-docs-restricted.conf` + server-only `snippets/api-docs-allowlist.conf` | Every client address not listed → **403**. The address is the TCP peer; a client's `X-Forwarded-For` is ignored and replaced |
| Backend allowlist | `APP_API_DOCS_ALLOWED_CIDRS` | Same networks checked again on the address Tomcat accepts **only** from Nginx's pinned address `172.30.0.10` → **403** |
| Documentation login | `APP_API_DOCS_USERNAME` / `APP_API_DOCS_PASSWORD` | Missing or wrong credentials → **401** with a browser login prompt (HTTP Basic, documentation paths only) |

The documentation login is **not** a customer or staff account. It works only on `/swagger-ui*` and `/v3/api-docs*`, is never stored in a session, and the business APIs ignore it completely (they have no HTTP Basic). Documentation is read-only: only `GET` is served. Internal endpoints (`/api/v1/internal/**`) are in no document and stay 404 at the edge. Start-up refuses (exit 1, `Unsafe production configuration: ...`): restricted mode without an allowlist or credentials; `0.0.0.0/0`, `::/0` or networks broader than `/16` (IPv4) or `/48` (IPv6); private, loopback, link-local or Docker networks (for example `172.30.0.0/24`); malformed entries or entries without a prefix length; a password shorter than 32 characters; a non-https `APP_API_DOCS_ORIGIN`; and, as before, open documentation without restricted mode. No other production rule is relaxed. The `migrate` and `bootstrap` tasks never serve documentation.

### 9A.1 One-time upgrade of an AWS-01 installation (documentation stays closed)

Installations made with version 1.0 of this guide have the documentation 404 rules written into `nginx/commerce.conf` and no snippets mount. Do this once, with the new release:

```bash
# On the Mac, from the repository root, at the commit you deploy (the instance is ARM64, t4g)
VERSION=$(git rev-parse --short HEAD)
docker buildx build --platform linux/arm64 -f infrastructure/docker/backend.Dockerfile \
  -t commerce-backend:$VERSION --load backend
docker image inspect -f '{{.Architecture}}' commerce-backend:$VERSION        # arm64
docker save commerce-backend:$VERSION | gzip > commerce-backend-$VERSION.tar.gz
scp commerce-backend-$VERSION.tar.gz ec2-user@<public-ip>:/opt/commerce/releases/
ssh ec2-user@<public-ip> 'rm -rf /opt/commerce/staging && mkdir -p /opt/commerce/staging'
scp infrastructure/aws/docker-compose.aws.yml infrastructure/aws/backend.env.example ec2-user@<public-ip>:/opt/commerce/staging/
scp -r infrastructure/aws/nginx ec2-user@<public-ip>:/opt/commerce/staging/

# On the instance
cd /opt/commerce
gunzip -c releases/commerce-backend-$VERSION.tar.gz | docker load
STAMP=$(date +%Y%m%d%H%M)
cp docker-compose.aws.yml docker-compose.aws.yml.$STAMP      # backups for rollback (9A.6)
cp nginx/commerce.conf nginx/commerce.conf.$STAMP
cp backend.env backend.env.$STAMP && chmod 600 backend.env.$STAMP
cp .env .env.$STAMP
cp staging/docker-compose.aws.yml docker-compose.aws.yml
mkdir -p nginx/snippets && cp staging/nginx/snippets/api-docs-disabled.conf staging/nginx/snippets/api-docs-restricted.conf \
  staging/nginx/snippets/api-docs-allowlist.conf.example nginx/snippets/
cp nginx/snippets/api-docs-disabled.conf nginx/snippets/api-docs.conf
# Regenerate the HTTPS configuration from the new template with your host name:
cp staging/nginx/commerce.conf.template nginx/commerce.conf && sed -i 's/api.example.invalid/api.trylimhai.site/g' nginx/commerce.conf
diff nginx/commerce.conf.$STAMP nginx/commerce.conf     # expect only the documentation lines → include line
docker compose -f docker-compose.aws.yml config -q && echo valid

# New backend image (documentation still disabled), then Nginx with the snippets mount
sed -i "s/^BACKEND_IMAGE=.*/BACKEND_IMAGE=commerce-backend:$VERSION/" .env
docker compose -f docker-compose.aws.yml up -d backend
docker compose -f docker-compose.aws.yml ps backend                          # wait for "healthy"
docker compose -f docker-compose.aws.yml up -d nginx                         # recreated: new mount
docker compose -f docker-compose.aws.yml exec nginx nginx -t
docker compose -f docker-compose.aws.yml exec nginx nginx -s reload          # re-resolve the new backend container
```

Run the migration task first if the release contains new migrations (Section 8.3); AWS-07.1 adds none. **Regression check (documentation closed):** `curl -s -o /dev/null -w "%{http_code}\n" https://api.trylimhai.site/v3/api-docs` → `404`; `/swagger-ui/index.html` → `404`; `/api/v1/public/categories` → `200`; `/actuator/health/readiness` → `200`.

> Nginx resolves the `backend` name when it loads its configuration. After any recreation of the backend container, run `nginx -s reload` (as above) or Nginx may keep the old container's address and answer 502.

### 9A.2 Credentials and allowlist

```bash
# On your own computer: your public address (the one the server will see)
curl -s https://checkip.amazonaws.com
# On the instance: a documentation password (44 characters); store it in your password manager
openssl rand -base64 33
```

Share the documentation password with the developers through the password manager or another private channel, never in chat history, tickets or Git. Use one `/32` per developer address (or the narrowest IPv6 network). If a developer's address changes, update both allowlists.

### 9A.3 Switch restricted mode on

```bash
cd /opt/commerce
cp backend.env backend.env.before-docs && chmod 600 backend.env.before-docs
vi backend.env
#   APP_API_DOCS_MODE=restricted
#   APP_API_DOCS_ALLOWED_CIDRS=<developer-ip>/32[,<second-ip>/32]
#   APP_API_DOCS_USERNAME=api-docs
#   APP_API_DOCS_PASSWORD=<generated password>
#   APP_API_DOCS_ORIGIN=https://api.trylimhai.site
cp nginx/snippets/api-docs-allowlist.conf.example nginx/snippets/api-docs-allowlist.conf
vi nginx/snippets/api-docs-allowlist.conf      # one "allow <developer-ip>/32;" per network; delete the example lines
cp nginx/snippets/api-docs-restricted.conf nginx/snippets/api-docs.conf
docker compose -f docker-compose.aws.yml up -d --force-recreate backend
docker compose -f docker-compose.aws.yml ps backend                          # "healthy"; if it restarts: logs (below)
docker compose -f docker-compose.aws.yml exec nginx nginx -t && \
  docker compose -f docker-compose.aws.yml exec nginx nginx -s reload
docker compose -f docker-compose.aws.yml logs --tail 30 backend | grep -i "unsafe\|started"
```

`APP_API_DOCS_ORIGIN` lets "Try it out" pass the origin check for state-changing requests (POST, PUT, PATCH, DELETE); without it only GET requests work from Swagger UI. It is honoured only while restricted mode is on.

### 9A.4 Verification

```bash
API=https://api.trylimhai.site
# From an ALLOWED address:
curl -s -o /dev/null -w "%{http_code}\n" $API/v3/api-docs                       # 401 (credentials missing)
curl -s -o /dev/null -w "%{http_code}\n" -u api-docs:wrong $API/v3/api-docs     # 401
read -rs DOCS_PW                                                               # paste the documentation password
curl -s -o /dev/null -w "%{http_code}\n" -u "api-docs:$DOCS_PW" $API/v3/api-docs             # 200
curl -s -u "api-docs:$DOCS_PW" $API/v3/api-docs/swagger-config                 # lists public, store, admin
curl -s -o /dev/null -w "%{http_code}\n" -u "api-docs:$DOCS_PW" $API/v3/api-docs/admin       # 200
curl -s -u "api-docs:$DOCS_PW" $API/v3/api-docs | grep -c /api/v1/internal     # 0
curl -s -o /dev/null -w "%{http_code}\n" -u "api-docs:$DOCS_PW" $API/api/v1/admin/me         # 401: docs login grants nothing
curl -s -o /dev/null -w "%{http_code}\n" -u "api-docs:$DOCS_PW" -X POST $API/v3/api-docs     # 403: read-only
unset DOCS_PW
# From a NOT allowed address (for example a phone on mobile data):
curl -s -o /dev/null -w "%{http_code}\n" $API/v3/api-docs                       # 403 (Nginx)
curl -s -o /dev/null -w "%{http_code}\n" -H "X-Forwarded-For: <developer-ip>" $API/v3/api-docs   # 403
# Unchanged:
curl -s -o /dev/null -w "%{http_code}\n" $API/api/v1/internal/media/00000000-0000-0000-0000-000000000000/original  # 404
curl -s -o /dev/null -w "%{http_code}\n" $API/actuator/env                      # 404
```

If an allowed developer gets **403**, compare the address in the Nginx log (`docker compose -f docker-compose.aws.yml logs --tail 20 nginx`) with the allowlists. The Nginx log shows the address the server sees; a `172.30.0.x` address means the request came through Docker's userland proxy (typically IPv6 when Docker has no IPv6 network): use IPv4 (`curl -4`) rather than allowing the Docker network.

### 9A.5 Using Swagger UI (sessions, CSRF, staff MFA)

1. Open `https://api.trylimhai.site/swagger-ui/index.html` from an allowed address and enter the documentation user and password in the browser prompt. Choose the group (`public`, `store` or `admin`) at the top right.
2. **Public** endpoints: "Try it out" works directly.
3. **Customer** endpoints (`store`): first run `GET /api/v1/store/session` (sets the `XSRF-TOKEN` cookie), then `POST /api/v1/store/auth/sessions` with a customer's email and password. The session cookie (`__Host-sf_session`) is set by the browser and sent automatically; Swagger UI copies the CSRF token from the `XSRF-TOKEN` cookie into `X-XSRF-TOKEN` for state-changing requests.
4. **Staff** endpoints (`admin`): first run `GET /api/v1/admin/auth/session` (sets `ADM-XSRF-TOKEN`), then `POST /api/v1/admin/auth/sessions`. If the answer is `"stage": "SECOND_FACTOR"`, run `POST /api/v1/admin/auth/sessions/current/second-factor` with the current code from the authenticator app; a staff member who has not enrolled must complete enrolment first (`/api/v1/admin/me/second-factor-enrollment`), which needs the authenticator app as well. For `/api/v1/admin/**` requests Swagger UI sends the `ADM-XSRF-TOKEN` token; for everything else `XSRF-TOKEN`.
5. Sign out with `DELETE .../auth/sessions/current` when done.

**Limitations.** Swagger UI has no "Authorize" button for sessions: sign in through the endpoints as above. After sign-in and sign-out the CSRF token is replaced; Swagger UI reads the cookie on every request, so this needs no action, but if a request answers `CSRF_TOKEN_INVALID`, run the session `GET` again. Staff with sensitive permissions always need the second factor (no bypass exists). Sign-in throttling, approvals, audit records and every permission check apply exactly as for the real frontends, and actions are **real**: they change the deployed database, send emails (if SES is on) and write audit records. Use test accounts and test data. The browser remembers the documentation login until it is closed; it may also send it to `/api/...` requests, where it is ignored. Image uploads from Swagger UI are subject to the same 10 MB limit.

### 9A.6 Switch it off again (end of testing) and rollback

```bash
cd /opt/commerce
cp nginx/snippets/api-docs-disabled.conf nginx/snippets/api-docs.conf
docker compose -f docker-compose.aws.yml exec nginx nginx -t && \
  docker compose -f docker-compose.aws.yml exec nginx nginx -s reload       # edge closed immediately (404)
vi backend.env        # APP_API_DOCS_MODE=disabled; delete APP_API_DOCS_PASSWORD (and the other APP_API_DOCS_* lines)
docker compose -f docker-compose.aws.yml up -d --force-recreate backend
docker compose -f docker-compose.aws.yml exec nginx nginx -s reload       # after the backend is healthy
rm nginx/snippets/api-docs-allowlist.conf
curl -s -o /dev/null -w "%{http_code}\n" https://api.trylimhai.site/v3/api-docs   # 404
```

Then remove the documentation password from the password manager entry or mark it retired; a new testing period gets a new password.

| Rollback situation | Action |
|---|---|
| Backend does not start after enabling (`Unsafe production configuration: ... app.api-docs ...`) | Fix the listed setting, or `cp backend.env.before-docs backend.env`, then `up -d --force-recreate backend` and `nginx -s reload` |
| Nginx `-t` fails after switching the snippet (for example a missing allowlist file) | `cp nginx/snippets/api-docs-disabled.conf nginx/snippets/api-docs.conf`, `nginx -t`, reload. The running Nginx keeps its previous configuration until a reload succeeds |
| The new image misbehaves | `cp .env.$STAMP .env` (previous `BACKEND_IMAGE`), `up -d --force-recreate backend`, `nginx -s reload`. AWS-07.1 has no migration, so the previous image runs unchanged |
| Return to the AWS-01 layout entirely | Restore `docker-compose.aws.yml.$STAMP`, `nginx/commerce.conf.$STAMP`, `backend.env.$STAMP` and `.env.$STAMP`, then `docker compose -f docker-compose.aws.yml up -d` and `nginx -s reload` |

**Costs.** None beyond the existing instance. **Not verified on AWS by AWS-07.1:** all of 9A was verified locally only (Section 18); run 9A.4 on the instance and record the results before relying on it.

---

## 9B. AWS-07.2 — Private Swagger UI and OpenAPI through AWS Session Manager

**Purpose.** Permanent, private access to Swagger UI and OpenAPI that does **not** depend on the developer's public IP address (home, school, café and mobile networks all work). The documentation is never reachable from the internet: it is served only on a **private HTTPS listener (port 8443)** that Docker publishes on the instance's **loopback interface only**, and that a developer reaches with **AWS Systems Manager Session Manager port forwarding**. It replaces the restricted mode of Section 9A for day-to-day use; the two modes are never combined.

**Why not restricted mode with `172.30.0.1/32`.** Through the tunnel Nginx sees the Docker gateway `172.30.0.1`. Restricted mode deliberately refuses private addresses in production (on the public listener such an address would match the server's own infrastructure, for example IPv6 clients arriving through Docker's userland proxy), so `APP_API_DOCS_ALLOWED_CIDRS=172.30.0.1/32` stops start-up. That validation stays. Private-tunnel mode admits the gateway **only** together with proof that the request came through the private listener.

**How it is protected.**

| Layer | Where | Refuses |
|---|---|---|
| Security group | EC2 | 8443 is never opened; only 80 and 443 are public |
| Loopback publication | `docker-compose.aws.yml`: `127.0.0.1:8443:8443` | Any connection that does not originate on the instance itself |
| IAM / Session Manager | `ssm:StartSession` with `AWS-StartPortForwardingSession` (`infrastructure/aws/iam/developer-ssm-port-forwarding-policy.json`) | Developers without permission to open a session to this instance |
| Private listener allowlist | Nginx `server` on 8443: `allow 172.30.0.1; deny all;` | Other containers on the Compose network and any other client → **403** |
| Virtual host pinning | Nginx 8443: unknown TLS server name → handshake refused; other `Host` → 421/444 | Alternate host names on the private port |
| Header replacement | Nginx 8443 (and 443): `X-Forwarded-For/Proto/Host/Port` replaced; `Forwarded`, `X-Real-IP` removed | Client-chosen forwarding values |
| Backend channel check | `APP_API_DOCS_TUNNEL_CLIENT_ADDRESSES`, `APP_API_DOCS_TUNNEL_PORT`; Tomcat honours forwarded headers only from `172.30.0.10` | Documentation requests not reported **by Nginx** as HTTPS on port 8443 from the gateway → **403** (this includes the public listener, which reports port 443, and direct connections to `backend:8080`) |
| Documentation login | `APP_API_DOCS_USERNAME` / `APP_API_DOCS_PASSWORD` | Missing or wrong credentials → **401** |
| Public listener | `snippets/api-docs-disabled.conf` | Every documentation path on 443 → **404** |

**Threat model in one paragraph.** The gateway address `172.30.0.1` is **not** proof of IAM authentication. It proves only that the TCP connection was made from the instance's own network namespace: the SSM agent, but equally any other process or user on the instance (`curl https://127.0.0.1:8443`, or a connection to `172.30.0.10:8443`). Security therefore rests on the combination of: no public 8443 (security group, loopback-only publication), restricted host access (who can log in to the instance or run commands on it, including through Session Manager shell sessions), network isolation (only Nginx is trusted to forward headers; other containers have their own addresses and are refused), the IAM policy that limits who can start port-forwarding sessions, and the documentation password. Full analysis: `docs/08-development/AWS_07_2_PRIVATE_SSM_API_DOCS_REPORT.md`, Section 3.

### 9B.1 Deployment (manual, ARM64)

Run the migration task first only if a release contains new migrations (Section 8.3); AWS-07.2 adds none. `<ssh-user>` is `ubuntu` on the Ubuntu AMI; use your existing transfer method if SSH is closed.

```bash
# --- 2. On the Mac: build a commit-tagged ARM64 image from a clean checkout of the commit you deploy ------------
VERSION=$(git rev-parse --short HEAD)
git status --short                                    # expect nothing but untracked local files
docker buildx build --platform linux/arm64 -f infrastructure/docker/backend.Dockerfile \
  -t commerce-backend:$VERSION --load backend
# --- 3. Validate the image locally ---------------------------------------------------------------------------
docker image inspect -f '{{.Architecture}}' commerce-backend:$VERSION                 # arm64
docker run --rm -e SPRING_PROFILES_ACTIVE=production -e APP_API_DOCS_MODE=private-tunnel \
  commerce-backend:$VERSION 2>&1 | grep -o "Missing required production settings: [A-Z_, ]*" | head -1
#   → refuses to start without the database settings: the image and its start-up checks work
# --- 4. Transfer --------------------------------------------------------------------------------------------
docker save commerce-backend:$VERSION | gzip > commerce-backend-$VERSION.tar.gz
scp commerce-backend-$VERSION.tar.gz <ssh-user>@<instance>:/opt/commerce/releases/
ssh <ssh-user>@<instance> 'rm -rf /opt/commerce/staging && mkdir -p /opt/commerce/staging'
scp infrastructure/aws/docker-compose.aws.yml infrastructure/aws/backend.env.example <ssh-user>@<instance>:/opt/commerce/staging/
scp -r infrastructure/aws/nginx <ssh-user>@<instance>:/opt/commerce/staging/
```

```bash
# --- On the instance ----------------------------------------------------------------------------------------
cd /opt/commerce
VERSION=<short-commit>                                  # the tag built above
# 1. Back up the current deployment configuration (rollback: 9B.5)
STAMP=$(date +%Y%m%d%H%M)
cp docker-compose.aws.yml docker-compose.aws.yml.$STAMP
cp nginx/commerce.conf nginx/commerce.conf.$STAMP
cp nginx/snippets/api-docs.conf nginx/snippets/api-docs.conf.$STAMP
sudo cp backend.env backend.env.$STAMP && sudo chmod 600 backend.env.$STAMP
cp .env .env.$STAMP
docker compose -f docker-compose.aws.yml images backend     # note the running image tag for rollback
gunzip -c releases/commerce-backend-$VERSION.tar.gz | docker load

# 5. Update the deployment configuration
cp staging/docker-compose.aws.yml docker-compose.aws.yml
cp staging/nginx/commerce.conf.template nginx/commerce.conf && sed -i 's/api.example.invalid/api.trylimhai.site/g' nginx/commerce.conf
diff nginx/commerce.conf.$STAMP nginx/commerce.conf          # review: Forwarded/X-Real-IP removal on 443, the 8443 servers
cp staging/nginx/snippets/api-docs-disabled.conf nginx/snippets/api-docs-disabled.conf
cp nginx/snippets/api-docs-disabled.conf nginx/snippets/api-docs.conf     # public listener: documentation 404
sudo vi backend.env
#   APP_API_DOCS_MODE=private-tunnel
#   APP_API_DOCS_TUNNEL_CLIENT_ADDRESSES=172.30.0.1/32
#   APP_API_DOCS_TUNNEL_PORT=8443
#   APP_API_DOCS_USERNAME=api-docs
#   APP_API_DOCS_PASSWORD=<openssl rand -base64 33; keep it in your password manager>
#   APP_API_DOCS_ORIGIN=https://api.trylimhai.site:8443
#   delete APP_API_DOCS_ALLOWED_CIDRS (refused in this mode)
#   keep SERVER_TOMCAT_REMOTEIP_INTERNALPROXIES=172\.30\.0\.10 (required; start-up refuses a broader pattern)
sed -i "s/^BACKEND_IMAGE=.*/BACKEND_IMAGE=commerce-backend:$VERSION/" .env

# 6. Validate Compose and Nginx
docker compose -f docker-compose.aws.yml config -q && echo valid
docker compose -f docker-compose.aws.yml config --format json | python3 -c \
  "import json,sys;[print(p) for p in json.load(sys.stdin)['services']['nginx']['ports']]"   # 8443 only with host_ip 127.0.0.1
docker network inspect commerce_private -f '{{range .IPAM.Config}}{{.Subnet}} gw {{.Gateway}}{{end}}'  # 172.30.0.0/24 gw 172.30.0.1
docker run --rm -v /opt/commerce/nginx/commerce.conf:/etc/nginx/conf.d/default.conf:ro \
  -v /opt/commerce/nginx/snippets:/etc/nginx/commerce-snippets:ro -v /etc/letsencrypt:/etc/letsencrypt:ro \
  --add-host backend:127.0.0.1 nginx:1.30-alpine nginx -t                                # syntax is ok / test is successful

# 7. Recreate the containers (backend first; Nginx because its configuration and possibly its ports change)
docker compose -f docker-compose.aws.yml up -d --force-recreate backend
docker compose -f docker-compose.aws.yml up -d --force-recreate nginx
docker compose -f docker-compose.aws.yml exec nginx nginx -s reload

# 8. Backend readiness
docker compose -f docker-compose.aws.yml ps                                 # backend "healthy", nginx "Up"
docker compose -f docker-compose.aws.yml logs --tail 40 backend | grep -iE "unsafe|started"
sudo ss -ltnp | grep 8443                                                   # 127.0.0.1:8443 only, never 0.0.0.0 or [::]

# 9. Public API still accessible   10. Public Swagger blocked
API=https://api.trylimhai.site
for p in /api/v1/public/categories /actuator/health/readiness; do curl -s -o /dev/null -w "$p %{http_code}\n" $API$p; done   # 200 200
for p in /v3/api-docs /v3/api-docs/swagger-config /v3/api-docs.yaml /swagger-ui.html /swagger-ui/index.html; do
  curl -s -o /dev/null -w "$p %{http_code}\n" $API$p; done                                                                   # 404 each
curl -s -o /dev/null -w "%{http_code}\n" $API/api/v1/internal/media/00000000-0000-0000-0000-000000000000/original           # 404
curl -s -o /dev/null -w "%{http_code}\n" $API/actuator/env                                                                   # 404
```

If the backend restarts in a loop, `docker compose -f docker-compose.aws.yml logs --tail 50 backend | grep -i unsafe` names the setting; fix it or restore `backend.env.$STAMP` (9B.5). Then do step 11 (9B.3) from the Mac.

### 9B.2 Mac: tunnel, shortcut and browser

Prerequisites (once): AWS CLI v2 and the Session Manager plugin (`session-manager-plugin --version`), Google Chrome, and an identity with the permissions of `developer-ssm-port-forwarding-policy.json`. Sign in first with the AWS CLI's browser-based login you already use (for example `aws login`, or `aws sso login --profile <profile>`, then add `--profile <profile>` to the command below).

The tunnel (leave this terminal open; Ctrl-C ends it):

```bash
aws ssm start-session \
  --target i-0122e967fbedcfd8d \
  --region ap-southeast-1 \
  --document-name AWS-StartPortForwardingSession \
  --parameters '{"portNumber":["8443"],"localPortNumber":["8443"]}'
```

Reusable shortcut — add to `~/.zshrc`, then `source ~/.zshrc`:

```zsh
# Commerce: private API documentation through AWS Session Manager (AWS-07.2)
commerce-docs-tunnel() {
  aws ssm start-session \
    --target i-0122e967fbedcfd8d \
    --region ap-southeast-1 \
    --document-name AWS-StartPortForwardingSession \
    --parameters '{"portNumber":["8443"],"localPortNumber":["8443"]}'
}
# Separate Chrome profile in which ONLY api.trylimhai.site:8443 goes to the tunnel; every other address, including
# https://api.trylimhai.site (port 443), resolves normally.
commerce-docs-browser() {
  open -na "Google Chrome" --args \
    --user-data-dir="$HOME/Library/Application Support/commerce-api-docs-chrome" \
    --host-resolver-rules="MAP api.trylimhai.site:8443 127.0.0.1:8443" \
    "https://api.trylimhai.site:8443/swagger-ui/index.html"
}
```

**Browser access, exactly:**
1. Terminal 1: `commerce-docs-tunnel` → wait for `Waiting for connections...`.
2. Terminal 2: `commerce-docs-browser`. A separate Chrome window opens (its own profile, so the command-line rule applies even while your normal Chrome is running).
3. Chrome shows the browser login prompt: user `api-docs`, the documentation password. The padlock is valid: the browser talks to `api.trylimhai.site:8443` and verifies the existing Let's Encrypt certificate for that name; nothing is ignored or disabled.
4. Use Swagger UI as in Section 9A.5. Its documents, configuration and "Try it out" calls all go to `https://api.trylimhai.site:8443` (relative URLs, relative redirect), never to the public origin, and `APP_API_DOCS_ORIGIN` lets state-changing calls pass the origin check. Sessions, CSRF tokens, the staff second factor, permissions, approvals, rate limits and audit records apply unchanged; actions are real.
5. When done: sign out (`DELETE .../auth/sessions/current`), close that Chrome window, Ctrl-C the tunnel.

**Why this method.** The certificate covers `api.trylimhai.site`, so the browser must use that name; `https://localhost:8443` would fail certificate verification (and must not be "fixed" by ignoring errors). The Chrome rule maps only host **and port 8443** to the tunnel. Editing `/etc/hosts` instead (`127.0.0.1 api.trylimhai.site`) also works but sends **all** traffic for the API host (including port 443) to the tunnel while the line exists, so the public API is unreachable from that Mac until you remove it; not recommended.

**Command-line checks through the tunnel** (no browser): `curl --resolve api.trylimhai.site:8443:127.0.0.1 https://api.trylimhai.site:8443/...` (full TLS verification).

**Cookies.** Cookies are scoped to the host, not the port: a sign-in in the dedicated profile is shared between `:8443` and `:443` of the API host inside that profile only. Use the dedicated profile for Swagger UI only.

**If the local port is busy** (`localPortNumber` 8443 already in use): end the other session, or use another local port **and** change the Chrome rule's target only (`MAP api.trylimhai.site:8443 127.0.0.1:<local-port>`); keep `:8443` in the browser URL, because the origin (`APP_API_DOCS_ORIGIN`) includes it.

### 9B.3 Verification through SSM (step 11)

```bash
# Mac, with the tunnel open
API=https://api.trylimhai.site:8443; R="--resolve api.trylimhai.site:8443:127.0.0.1"
curl -s -o /dev/null -w "%{http_code}\n" $R $API/v3/api-docs                          # 401 (no credentials)
curl -s -o /dev/null -w "%{http_code}\n" $R -u api-docs:wrong $API/v3/api-docs        # 401
read -rs DOCS_PW                                                                      # paste the password
for p in /v3/api-docs /v3/api-docs/public /v3/api-docs/store /v3/api-docs/admin /v3/api-docs/swagger-config /swagger-ui/index.html; do
  curl -s -o /dev/null -w "$p %{http_code}\n" $R -u "api-docs:$DOCS_PW" $API$p; done   # 200 each
curl -s -D - -o /dev/null $R -u "api-docs:$DOCS_PW" $API/swagger-ui.html | grep -i '^location'   # location: /swagger-ui/index.html
curl -s $R -u "api-docs:$DOCS_PW" $API/v3/api-docs/admin | python3 -c 'import json,sys;print(json.load(sys.stdin)["servers"])'  # [{'url': '/', ...}]
curl -s -o /dev/null -w "%{http_code}\n" $R -u "api-docs:$DOCS_PW" -X POST $API/v3/api-docs        # 403 read-only
curl -s -o /dev/null -w "%{http_code}\n" $R -u "api-docs:$DOCS_PW" $API/api/v1/admin/me           # 401 docs login grants nothing
curl -s -o /dev/null -w "%{http_code}\n" $R -u "api-docs:$DOCS_PW" -H "X-Forwarded-Port: 443" -H "X-Forwarded-For: 203.0.113.9" $API/v3/api-docs   # 200: replaced, not appended
unset DOCS_PW
```

```bash
# Instance: the listener is private, and other clients are refused
sudo ss -ltnp | grep 8443                                                             # 127.0.0.1:8443 only
docker run --rm --network commerce_private curlimages/curl -s -o /dev/null -w "%{http_code}\n" -k \
  --resolve api.trylimhai.site:8443:172.30.0.10 https://api.trylimhai.site:8443/v3/api-docs   # 403 (not the gateway)
docker run --rm --network commerce_private curlimages/curl -s -o /dev/null -w "%{http_code}\n" \
  -H "X-Forwarded-For: 172.30.0.1" -H "X-Forwarded-Port: 8443" -H "X-Forwarded-Proto: https" \
  http://backend:8080/v3/api-docs                                                    # 403 (headers from an untrusted peer)
docker compose -f docker-compose.aws.yml logs --tail 20 nginx | grep 8443            # tunnel requests from 172.30.0.1
```

Then open Swagger UI as in 9B.2 and run `GET /api/v1/public/categories` with "Try it out". From any outside network, `nc -vz api.trylimhai.site 8443` must fail (closed by the security group).

### 9B.4 Switch it off

```bash
cd /opt/commerce
sudo cp backend.env backend.env.before-off && sudo chmod 600 backend.env.before-off
sudo vi backend.env        # APP_API_DOCS_MODE=disabled; delete the APP_API_DOCS_* lines (password included)
docker compose -f docker-compose.aws.yml up -d --force-recreate backend
docker compose -f docker-compose.aws.yml exec nginx nginx -s reload     # after the backend is healthy
```
The 8443 listener may stay: with documentation disabled every documentation path answers 401/404 there, and the business API behind it is the same as on 443. Retire the documentation password in the password manager.

### 9B.5 Rollback

| Situation | Action (on the instance, in `/opt/commerce`) |
|---|---|
| Backend restarts in a loop with `Unsafe production configuration: ... app.api-docs ...` | Correct the named setting, or `sudo cp backend.env.$STAMP backend.env`; `docker compose -f docker-compose.aws.yml up -d --force-recreate backend`; `nginx -s reload` |
| `nginx -t` fails with the new `commerce.conf` | Do not reload; `cp nginx/commerce.conf.$STAMP nginx/commerce.conf`; `nginx -t`; reload. The running Nginx keeps its last good configuration until a reload succeeds |
| The new image misbehaves (**order matters**) | 1) `sudo vi backend.env`: `APP_API_DOCS_MODE=disabled` (or restore `backend.env.$STAMP`) — **the previous image does not know `private-tunnel` and refuses to start with it** (`Failed to bind properties under 'app.api-docs.mode'`), which would recreate the restart loop; 2) `cp .env.$STAMP .env` (previous `BACKEND_IMAGE`); 3) `up -d --force-recreate backend`; 4) `nginx -s reload`. AWS-07.2 has no migration, so the previous image runs unchanged |
| Return to the configuration before AWS-07.2 entirely | Restore `docker-compose.aws.yml.$STAMP`, `nginx/commerce.conf.$STAMP`, `nginx/snippets/api-docs.conf.$STAMP`, `backend.env.$STAMP`, `.env.$STAMP`; `docker compose -f docker-compose.aws.yml up -d --force-recreate backend nginx`; `nginx -s reload` |

Rows 1–3 were exercised in the local simulation (report Section 6); they have not been run on AWS.

**Costs.** None beyond the existing instance; Session Manager port forwarding has no additional charge for EC2 managed instances in the standard tier (confirm for your account). **Not yet verified on AWS:** the whole of 9B. AWS-07.2 verified the backend, the image, Nginx, Compose and the browser method in a local production-profile simulation only (Section 18); run 9B.1 and 9B.3 on the instance and record the results.

---

## 10. AWS-08 — Email, Monitoring and Deployed Verification

### 10.1 Amazon SES (owner-approved provider, AWS-01)

**Learning objective.** Send order and account emails through SES SMTP with a verified domain, and know the sandbox limits.

**Console actions.**
1. **SES → Identities → Create identity → Domain** `<your-domain>` with **Easy DKIM** (RSA 2048). Add the three DKIM CNAME records at your DNS provider; wait for *Verified*.
2. **Custom MAIL FROM domain** (for SPF alignment), e.g. `mail.<your-domain>`: add the MX and SPF TXT records SES shows.
3. **DMARC**: add a TXT record `_dmarc.<your-domain>` with a policy you choose (start with `p=none` and a reporting address, tighten later).
4. **SMTP settings → Create SMTP credentials.** SES creates a dedicated IAM user with only the SES send permission and shows a **SMTP username and password once** — store them in your password manager. They are not your AWS access keys.
5. While the account is in the **SES sandbox**, mail can be sent only to verified addresses and with low sending limits; verify the test recipients you will use. To send to customers, request **production access** in the SES console (AWS reviews the use case). AWS-01 requested nothing.
6. Bounces and complaints: SES's account-level suppression list is on by default; review the *Reputation metrics*. The application does not yet process bounce or complaint notifications (a configuration set with SNS topics could feed them later — not built, not approved).

**Configure the backend.** In `backend.env`: `APP_MAIL_TRANSPORT=smtp`, `APP_MAIL_HOST=email-smtp.<aws-region>.amazonaws.com`, `APP_MAIL_PORT=587`, `APP_MAIL_STARTTLS_REQUIRED=true`, `APP_MAIL_USERNAME`, `APP_MAIL_PASSWORD`, `APP_MAIL_FROM=no-reply@<your-domain>` (a verified identity), `APP_MAIL_FROM_NAME`. Then `docker compose -f docker-compose.aws.yml up -d --force-recreate backend`. (Implicit TLS on port 465 instead: `APP_MAIL_PORT=465`, `APP_MAIL_PROTOCOL=smtps`.)

**Verification.** Register a customer account with a verified test address (sandbox) or place an order as a signed-in customer; the message arrives; the admin notification list shows `SENT`. A wrong SMTP password shows messages retrying with category `CHANNEL_AUTHENTICATION`; nothing is lost (outbox).

**What AWS-01 verified locally.** The SMTP transport against a server that, like SES, requires STARTTLS and authentication: delivery with display name and Khmer/English UTF-8 content; wrong password → temporary failure `CHANNEL_AUTHENTICATION`; unreachable server → `CHANNEL_UNAVAILABLE` (retried); with STARTTLS required, a server offering no TLS is refused (nothing sent in clear text); production start-up refuses SMTP without TLS or credentials. **Delivery through Amazon SES has not been verified** and will be in this phase.

**Common failures.** `535 Authentication Credentials Invalid` (IAM keys used instead of SMTP credentials, or credentials from another region); `554 Message rejected: Email address is not verified` (sandbox, or `APP_MAIL_FROM` not on a verified identity); timeouts (outbound 587 blocked by a network ACL).

**Security.** SMTP credentials only in `backend.env`; TLS required; DKIM/SPF/DMARC protect the domain from spoofing.

**Costs (check).** SES per-message and data charges; dedicated IPs (not needed).

**Cleanup.** Delete the SMTP IAM user (IAM → Users → `ses-smtp-user...`), the identities and their DNS records.

### 10.2 Monitoring and logs

| Signal | Where | Learning-profile approach |
|---|---|---|
| Container logs (JSON, one event per line, correlation id) | `docker compose logs`; rotated by Docker (5 × 20 MB per container) | Optionally ship to CloudWatch Logs: create log group `/commerce/learning` with a retention period, attach `iam/ec2-cloudwatch-logs-policy.json` to the role, and add to the backend service in `docker-compose.aws.yml`: `logging: {driver: awslogs, options: {awslogs-region: <aws-region>, awslogs-group: /commerce/learning, awslogs-stream: backend}}` |
| Health | `/actuator/health/readiness` (includes the database), Docker `HEALTHCHECK` (liveness) with `restart: unless-stopped` | External uptime check on `https://<api-host>/actuator/health/readiness` |
| Database connectivity, pool | Readiness DOWN; log `HikariPool` warnings; RDS metrics *DatabaseConnections*, *CPUUtilization*, *FreeStorageSpace* | CloudWatch alarms on the RDS metrics |
| Notification failures | Admin notification list (`FAILED`, `last_error_category`), log warnings | Check after deployments |
| Scheduled-job failures | `GET /api/v1/admin/alerts` → `SCHEDULED_JOBS_FAILING` (staff with `AUDIT_VIEW`); table `scheduled_job_status` (`last_outcome`, `consecutive_failures`) | Daily glance; alarm via log metric filter on `ERROR` if logs are shipped |
| Media storage errors | 503 `STORAGE_UNAVAILABLE`; log `Media storage <op> failed: S3 status <code> (<error code>)` | Log metric filter on `Media storage` |
| JVM memory | Container restarts (`ExitOnOutOfMemoryError`), `docker stats` | CloudWatch agent memory metric (optional) |
| Disk | `df -h /` and `docker system df` | CloudWatch agent disk metric (optional); prune old images |
| EC2 health | EC2 status checks | Alarm on `StatusCheckFailed` with recover action |

Logs never contain passwords, keys, SMTP or AWS credentials, request signatures, card data, or contact details in audit values; S3 failures log only the status and AWS error code. No metrics endpoint is exposed publicly (Actuator exposes `health` only, without details). Alert recipients are an open decision (UBD-48). Costs: CloudWatch Logs ingestion and storage, custom metrics, alarms — check before enabling.

### 10.3 Deployed verification checklist (end of AWS-08)

1. `https://<api-host>/actuator/health/readiness` → `{"status":"UP"}`; liveness UP.
2. Internal, actuator, and API-documentation paths → 404 from the internet; port 8080 and 5432 closed from the internet (`nc -vz`).
3. Staff sign-in for owner and administrator with second-factor enrolment; an administrator creates a category and a product, uploads an image (object appears under `media/products/`), adds a SKU and price, receives stock, publishes; `GET /api/v1/public/products` lists it.
4. Per-source limits see the real client address (checklist PRX-4): repeated wrong sign-ins from one machine are limited without affecting another.
5. A customer registers (SES verified address in sandbox), places a cash-on-delivery order; the confirmation email arrives; staff confirm it.
6. `02-verify.sql` checks; `/api/v1/admin/inventory/ledger-check` consistent; scheduled-job status shows successful runs after a day.
7. A restore rehearsal (Section 13) on a temporary RDS instance, then delete it.

---

## 11. Frontend Connectivity (for the later frontend deployment)

| Topic | Backend behaviour and required settings |
|---|---|
| API base URL | `https://<api-host>/api/v1` (public `/public`, customer `/store`, staff `/admin`) |
| Allowed origins | `APP_ALLOWED_ORIGINS` = exact `https://<storefront-host>,https://<dashboard-host>`; no wildcard; credentialed CORS only for these origins; unsafe methods also check `Origin` |
| Sessions | Server-side sessions in PostgreSQL; cookies `__Host-` prefixed, `Secure`, `HttpOnly`, `Path=/`; customer and staff sessions are separate |
| CSRF | Cookie `XSRF-TOKEN` (readable by script) → send its value in `X-XSRF-TOKEN` on every unsafe request; obtain it from any `GET` response (for example the cart or session endpoint). CSRF is never disabled |
| SameSite | Cookies are `SameSite=Lax`. Cross-site `fetch` with credentials does not send Lax cookies, so **the storefront and dashboard must be same-site with the API**: subdomains of one registrable domain (`shop.`, `admin.`, `api.<your-domain>`) satisfy this. Different domains would need a design change (not proposed); JWT is not planned |
| Redirects | The API answers 401/403 problem documents; the frontends handle sign-in redirects. Email links use `APP_STORE_BASE_URL` / `APP_ADMIN_BASE_URL` |
| Media URLs | Catalog responses carry image ids, not URLs. The storefront server (`next/image`) fetches originals from `http://backend:8080/api/v1/internal/media/{id}/original` over the private Compose network when it runs on the same host (add it to `docker-compose.aws.yml` in the frontend task) — never through Nginx. Dashboard previews use `/api/v1/admin/media/{id}/content` with the staff session |

Details: [Backend Frontend Integration Handoff](../08-development/BACKEND_FRONTEND_INTEGRATION_HANDOFF.md).

## 12. Production Environment Configuration Summary

The complete list with defaults is in the [Configuration Inventory](../08-development/BACKEND_CONFIGURATION_INVENTORY.md); `infrastructure/aws/backend.env.example` is the template. Settings that must be explicit in every deployed environment: database URL with `sslmode=verify-full`, runtime user and password, `APP_DB_MIGRATION_USER` (name only), the two keys, `APP_COOKIE_SECURE=true`, `APP_STAFF_SECOND_FACTOR`, `APP_ALLOWED_ORIGINS`, both link bases, `SERVER_TOMCAT_REMOTEIP_INTERNALPROXIES`, `APP_STORAGE_MODE=s3` with bucket, region and prefix, `APP_MAIL_TRANSPORT` (`smtp` or `disabled`). Reporting time zone defaults to `Asia/Phnom_Penh`; scheduled jobs run in every instance and are safe with more than one. Back up `backend.env` (encrypted, outside the instance) after every change.

## 13. Database Migration, Backup and Recovery

**Every release that contains migrations:**
1. Read the release notes for migrations (`backend/src/main/resources/db/migration`). All migrations are additive (expand/contract); the previous image keeps working with the new schema unless the notes say otherwise.
2. Take a **manual RDS snapshot** (`aws rds create-db-snapshot --db-instance-identifier <id> --db-snapshot-identifier pre-<version>`) and wait until it is *available*.
3. Load the new image, run the migration task (Section 8.3), run `02-verify.sql`.
4. `docker compose up -d` with the new `BACKEND_IMAGE`; check health.
Flyway never runs `clean`; there are no down migrations; a faulty migration is fixed by a new migration.

**Backups.** RDS automated backups with point-in-time recovery inside the retention window; manual snapshots before risky changes (kept until deleted, and charged). Optional logical export: `pg18 pg_dump "host=<rds-endpoint> dbname=commerce user=commerce_owner sslmode=verify-full sslrootcert=..." -Fc -f /opt/commerce/releases/commerce-<date>.dump`, copied off the instance to encrypted storage. S3: versioning protects against overwrite/delete. Keys: `APP_DATA_KEY`/`APP_LOOKUP_KEY` and `backend.env` backed up separately from the database.

**Restore rehearsal.** RDS → *Restore to point in time* (or from snapshot) to a **new** instance in the same subnet group and security group → point a second copy of `backend.env` at it → start a temporary backend container (`docker run --rm --env-file backend-restore.env ...`) → check health, ledger check, audit-chain job → delete the temporary instance. Record the duration (TGT-23, proposed). Never restore over the live instance.

## 14. Profile B — Production (summary; not built)

See [handoff Section 4](AWS_DEPLOYMENT_HANDOFF.md). In short: at least two backend instances (ECS Fargate or an EC2 Auto Scaling group) in two AZs behind an Application Load Balancer with an ACM certificate; RDS Multi-AZ with PITR, longer retention and tested restores; secrets in AWS Secrets Manager or SSM Parameter Store (SecureString) instead of an env file; private subnets for compute with VPC endpoints or NAT (cost); CloudWatch logs, metrics and alarms with named recipients (UBD-48); SES in production mode with bounce/complaint handling; optional AWS WAF and CloudFront for media. Profile A is not production-grade and must not be presented as such. Production launch additionally needs the open business decisions (Section 17).

## 15. Rollback

| Situation | Action |
|---|---|
| New image fails health checks, no new migrations | `BACKEND_IMAGE=commerce-backend:<previous>` in `.env` → `docker compose up -d` |
| New image fails, migrations were applied | Same: migrations are additive, the previous image runs on the newer schema. If release notes mark a migration as incompatible with the previous image, rollback of the application is not possible — fix forward |
| Migration task failed | The running (old) backend was not stopped; fix the cause and rerun; Flyway records the failed version — on PostgreSQL the failed migration's transaction is rolled back, so rerun after fixing (do not edit applied migrations) |
| Data damaged | Point-in-time restore to a new instance (Section 13), verify, then switch `APP_DB_URL`. Never delete production records to "undo" a migration |
| Configuration error | Restore the previous `backend.env` from its backup; recreate the container |
| Media inconsistency | Run the ledger and media checks: every `product_media.storage_key` must exist in S3 (`head-object`); objects without rows are removed by the orphan clean-up after 24 h |

Keep the previous two images (`docker image ls commerce-backend`) and their `.tar.gz` files in `/opt/commerce/releases`, named by version.

## 16. Resource Cleanup (end of learning, in this order)

1. `docker compose down` on the instance; copy off any dump you want to keep.
2. RDS: disable deletion protection → delete (final snapshot optional) → delete manual snapshots → subnet group, parameter group.
3. S3: empty (all versions) → delete bucket.
4. EC2: terminate instance → delete leftover volumes and snapshots → release Elastic IP → delete key pair.
5. IAM: delete role `commerce-backend-ec2` (and its instance profile), the SES SMTP user, unused policies.
6. SES identities and DNS records; Route 53 records/hosted zone; CloudWatch log groups and alarms.
7. VPC (deletes subnets, route tables, internet gateway, the S3 gateway endpoint, security groups).
8. Check **Billing → Bills** and **Cost Explorer** for the following days; keep the budget alarm.

## 17. Cost Considerations (no prices — check each)

| Service | What can charge in Profile A | Avoidable surprises |
|---|---|---|
| EC2 | Instance hours, EBS GB-month, EBS snapshots, data transfer out | Leaving a stopped instance's volume; large instance types |
| Public IPv4 | Every public IPv4 address per hour (instance or Elastic IP) | Unattached Elastic IPs |
| RDS | Instance hours, storage, backup storage beyond allowance, snapshots, Extended Support after end of standard support | Multi-AZ, Performance Insights, forgotten manual snapshots |
| S3 | Storage, requests, noncurrent versions | Versioning without the lifecycle rule |
| SES | Messages, data | — |
| CloudWatch | Log ingestion and storage, alarms, custom metrics | Logs without retention |
| Route 53 | Hosted zone, queries, domain | — |
| Not used in Profile A | NAT gateway (hourly + per GB), Application Load Balancer (hourly + LCU), interface VPC endpoints, CloudFront, WAF, Secrets Manager (per secret) | Wizard defaults that create NAT gateways |

Free-tier offers change and depend on the account; do not assume them. Confirm with the AWS Pricing Calculator and keep the budget alarm.

## 18. What AWS-01 Verified Locally (evidence)

| Item | Result |
|---|---|
| RDS-like provisioning: `01-create-roles-and-database.sql` as a non-superuser `CREATEROLE CREATEDB` role on PostgreSQL 18.7 | Succeeded; then the production image's migration task applied 40 migrations as `commerce_owner`; `02-verify.sql`: 18.7, UTC, citext 1.8, pg_trgm 1.6, 40/40 successful, runtime role owns 0 objects, cannot create, cannot update audit, cannot write history |
| Production image ARM64 and AMD64 | Both built (`docker build`, `docker buildx --platform linux/amd64`); both started and became ready (AMD64 under emulation, ~18 s) |
| Container hardening | uid 10001, read-only root file system, `cap_drop: ALL`, `no-new-privileges`; healthy; graceful shutdown on SIGTERM |
| Start-up refusals | Empty storage, S3 test credentials, plain-HTTP S3 endpoint, missing email transport, missing bucket, SMTP without sender: each exit 1 with the reason |
| Bootstrap in the image | `--step=owner` with the password on stdin created the owner and a `STAFF_BOOTSTRAPPED` record; a second run was refused |
| Nginx template | `nginx -t` OK (nginx 1.30); routing table of Section 9 observed; security headers once each; HTTP → 301 |
| Trusted proxy pinning | With `SERVER_TOMCAT_REMOTEIP_INTERNALPROXIES` matching Nginx's address the request is treated as HTTPS (HSTS sent); with any other value it is not |
| Compose file | `docker compose config` valid with and without the `ops` profile (again in AWS-07.1 with the snippets mount) |
| Restricted documentation, backend (AWS-07.1) | `RestrictedDocumentationIT` (7), `ProductionSafetyCheckTest` (+4), `ApiDocsAccessTest` (6), `DocumentationSecurityIT` (local mode) — allowlist, credentials, groups, CSRF and origin, isolation from business APIs |
| Restricted documentation, production image (AWS-07.1) | ARM64 image, `production` profile, local PostgreSQL: `0.0.0.0/0` plus a private network → exit 1 naming both entries; valid settings → ready; allowed address via trusted proxy: no credentials 401, wrong 401, correct 200 on every documentation path (126 admin paths, 163 schemas, `servers: /`), other address 403, documentation login on `/api/v1/admin/me` 401, `POST` 403, no internal path documented, HSTS and documentation CSP sent; with trust pinned to `172.30.0.10` a client-sent `X-Forwarded-For` → 403; mode `disabled` → 401 on every documentation path |
| Restricted documentation, Nginx (AWS-07.1) | nginx 1.30, self-signed certificate, stub backend: `nginx -t` OK; disabled snippet → 404 on every documentation path; restricted snippet → 403 outside the allowlist (also with a spoofed `X-Forwarded-For`), proxied inside it with `X-Forwarded-For` replaced; internal and actuator paths still 404; missing allowlist file → `nginx -t` fails |
| Private-tunnel documentation, backend (AWS-07.2) | `PrivateTunnelDocumentationIT` (8), `PrivateTunnelForwardedHeadersIT` (5, real Tomcat with `forward-headers-strategy=native`), `UntrustedProxyForwardedHeadersIT` (1), `ApiDocsAccessTest` (+4), `ProductionSafetyCheckTest` (+5); full suite 138 unit + 324 integration, 0 failures |
| Private-tunnel documentation, production image + Compose + Nginx (AWS-07.2, LOCAL simulation) | ARM64 image, `production` profile, PostgreSQL container (not RDS), the repository's `docker-compose.aws.yml` and `commerce.conf.template` with a test CA certificate (not Let's Encrypt), private listener published on `127.0.0.1` (host port 18443 locally). Public listener: every documentation path 404 (also `//`, `..`, `%2e%2e`, `%2F` variants; `..;` 400); categories and readiness 200; internal and actuator 404. Private listener (Nginx saw `172.30.0.1`, as on EC2): 401 without or with wrong credentials, 200 on every documentation path, relative redirect, `servers: /`, POST 403, documentation login on `/api/v1/admin/me` 401, other `Host` 421, unknown SNI refused, other container 403 at Nginx, headers posed directly to `backend:8080` 403. Headless Chrome with `--host-resolver-rules="MAP api.example.test:8443 127.0.0.1:18443"`: Swagger UI rendered with all groups, all requests secure, no mixed content, CSRF 403 without token and accepted with it. Ten unsafe configurations (including the production incident `restricted` + `172.30.0.1/32`) exit 1 with the reason. Switch-off, configuration rollback and image rollback to `ea1cbdb` exercised |
| S3 adapter | 10 integration tests against S3Mock (emulator — not Amazon S3) |
| SMTP transport | 2 integration tests against a STARTTLS + AUTH SMTP server (not Amazon SES) |

Not verifiable without AWS (to be checked in AWS-02 to AWS-08): IAM role credentials through IMDSv2, the bucket policy and Block Public Access, SSE, RDS TLS with the RDS CA, `rds.force_ssl`, SES delivery, DNS and Let's Encrypt issuance, CloudWatch shipping, real network latency and capacity.

## 19. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-08 | Created in AWS-01. |
| 1.2 | 2026-12-15 | AWS-07.2: Section 9B (private Swagger UI and OpenAPI through Session Manager port forwarding: protection layers, threat model, ARM64 deployment, Mac tunnel shortcut and Chrome host mapping, verification, switch-off, rollback with the image/mode order); private listener row in Section 9; evidence in Section 18. |
| 1.1 | 2026-12-08 | AWS-07.1: Section 9A (restricted Swagger UI and OpenAPI: upgrade, credentials, allowlist, enable, verify, Swagger sessions and CSRF, disable, rollback); documentation snippets in Sections 8.2 and 9; Nginx reload after backend recreation; evidence in Section 18. |
