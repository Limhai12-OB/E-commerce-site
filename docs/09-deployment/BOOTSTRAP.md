# First Owner Bootstrap

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | OPS-002 |
| Title | First Owner Bootstrap Procedure |
| Version | 1.1 |
| Status | Draft — Pending Technical Review |
| Date | 2026-12-07 |
| Source | Task 14 brief Section 10 (First Owner Bootstrap); SECURITY_ARCHITECTURE.md Sections 6 and 7 |

## 2. Purpose

A new installation has no staff account. Staff accounts are normally created by an Administrator, and roles are granted through approval by a Business Owner (FR-STA-001, FR-STA-003). The first Business Owner and the first Administrator therefore cannot be created through the dashboard. This procedure creates them with an operator command.

There is no default administrator, no default password, no account created on ordinary start-up, and no HTTP endpoint for this. The command is not an emergency bypass: once the two accounts exist it refuses to run again.

## 3. What the Command Does

| Step | Creates | Allowed when |
|---|---|---|
| `--step=owner` | An active staff account holding the Business Owner role | No staff account exists at all |
| `--step=administrator` | An active staff account holding the Administrator role | The bootstrapped Business Owner is the only staff account, and is active |

The two steps must create two different people (the second step refuses an email address already in use). Separation of duties (SECURITY_ARCHITECTURE.md Section 7) relies on the Business Owner, who approves access, being a different person from the Administrator, who requests and carries it out.

Each step:

- runs with the `bootstrap` profile, which starts no web server and no scheduled job, and exits when done;
- reads the password from the terminal twice without echo, or once from standard input when no terminal is attached. The password is never a command-line argument, so it does not appear in shell history or process lists;
- applies the password rules (minimum 15 characters, common-password list, must not contain the email address or name);
- serializes concurrent runs with a PostgreSQL advisory lock, so a second concurrent run is refused;
- writes a `STAFF_BOOTSTRAPPED` audit record with actor type `SYSTEM`.

Both accounts must enrol the second factor at their first sign-in, because both roles hold sensitive permissions (NFR-SEC-008, proposed; `APP_STAFF_SECOND_FACTOR`).

## 4. Local Development

```bash
scripts/dev.sh db-up
scripts/dev.sh migrate          # or start the backend once: it migrates on start
scripts/dev.sh bootstrap-owner --step=owner --email=owner@example.test --name="Owner Name"
scripts/dev.sh bootstrap-owner --step=administrator --email=admin@example.test --name="Admin Name"
```

Then sign in at `http://localhost:3001/admin/sign-in`. Use addresses and passwords for this computer only.

The end-to-end tests (`scripts/e2e-stack.sh`) run the same command against their own fresh `commerce_e2e` database, with random passwords passed through standard input.

## 5. Production

Run once per environment, after the migration task, from an operator workstation or a one-off task with access to the database and the application keys:

```bash
SPRING_PROFILES_ACTIVE=production,bootstrap java -jar commerce-backend.jar \
    --step=owner --email=<owner address> --name="<owner full name>"
SPRING_PROFILES_ACTIVE=production,bootstrap java -jar commerce-backend.jar \
    --step=administrator --email=<administrator address> --name="<administrator full name>"
```

**With the container image (AWS-01).** The image starts through Spring Boot's `JarLauncher` from an extracted layout, so there is no `commerce-backend.jar` to call. On the AWS learning deployment the `bootstrap` service of `infrastructure/aws/docker-compose.aws.yml` (profile `ops`) runs the image with `SPRING_PROFILES_ACTIVE=production,bootstrap` and the same environment file as the backend; the arguments follow the service name:

```bash
docker compose -f docker-compose.aws.yml run --rm bootstrap \
    --step=owner --email=<owner address> --name="<owner full name>"
docker compose -f docker-compose.aws.yml run --rm bootstrap \
    --step=administrator --email=<administrator address> --name="<administrator full name>"
```

`run` attaches a terminal, so the password prompt works. AWS-01 ran the owner step with the production image against a rehearsal database (audit `STAFF_BOOTSTRAPPED`) and confirmed that a second run is refused. Details: [AWS_MANUAL_DEPLOYMENT_GUIDE.md](AWS_MANUAL_DEPLOYMENT_GUIDE.md) Section 8.5.

The production profile requires the same settings as the application (database, `APP_DATA_KEY`, `APP_LOOKUP_KEY`, origins, link bases, `APP_STAFF_SECOND_FACTOR`). Provide the password interactively or piped from a password manager; do not put it in a file, an environment variable, or the task definition.

Who runs the command, and how the owner's identity is confirmed before it, is a business decision that is still open (Task 14 brief Section 33). Until it is decided, record who ran each step and when, outside the system.

## 6. Recovery

If the only Business Owner loses access, there is no bypass. The options, both requiring direct database administration and both recorded in the audit log only as far as the database permits, are open business decisions:

- restore access through the second-factor reset approval, if another person holds `ACCESS_APPROVE`;
- otherwise an operator procedure, still to be defined and approved.

The system prevents the last active holder of `ACCESS_APPROVE` or `STAFF_MANAGE` from being deactivated or losing the role (`LAST_PRIVILEGED_ACCESS`), which makes this situation less likely.

## 7. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-07 | Created in Task 14. |
| 1.1 | 2026-12-08 | AWS-01: container form of the command (Compose `bootstrap` service); resolves checklist caveat C-2. |
