# AWS-07.2 — Private API Documentation through AWS Session Manager: Implementation Report

| Field | Value |
|---|---|
| Task | AWS-07.2 |
| Date | 2026-12-15 |
| Baseline | `ea1cbdb` (AWS-07.1 restricted documentation) |
| Status | Implemented and verified **locally** (automated tests and a production-profile Docker/Nginx simulation) — **not deployed to AWS** |
| Operation | [AWS Manual Deployment Guide](../09-deployment/AWS_MANUAL_DEPLOYMENT_GUIDE.md), Section 9B |
| Security reference | [SECURITY_ARCHITECTURE.md](../04-system-architecture/SECURITY_ARCHITECTURE.md), Section 15I |

## 1. Summary

A third documentation mode, `APP_API_DOCS_MODE=private-tunnel`, publishes Swagger UI and OpenAPI **only** through a private HTTPS listener (Nginx, port 8443, published on the instance's `127.0.0.1` only). A developer reaches it with AWS Systems Manager Session Manager port forwarding, so access no longer depends on the developer's public IP address. The backend admits a documentation request only when the pinned Nginx proxy reports it as **HTTPS on port 8443 from the tunnel client address** (`172.30.0.1/32`, the Compose network gateway) **and** it carries the dedicated documentation credentials. The public listener keeps answering 404 for every documentation path. `disabled` stays the default, restricted mode is unchanged (it still refuses private networks), and there is no public mode. No database migration, no new dependency, no change to business API rules.

## 2. Root Cause Analysis

| Item | Finding |
|---|---|
| Symptom | `APP_API_DOCS_ALLOWED_CIDRS=172.30.0.1/32` on the instance → Spring Boot start-up failure → Docker restart loop |
| Immediate cause | `ProductionSafetyCheck` → `ApiDocsAccess.problems(settings, production=true)` refuses private, loopback and link-local networks in restricted mode (`Unsafe production configuration: app.api-docs.allowed-cidrs entry '172.30.0.1/32' is a private, loopback or link-local network`). Reproduced with the ARM64 image (exit 1) |
| Why the check exists (and stays) | Restricted mode serves the documentation on the **public** listener. There, `172.30.0.1` is not a developer: Docker's userland proxy presents connections it relays (for example IPv6 clients when the Compose network has no IPv6, or connections from the host) with the gateway address. Allowing the gateway on the public listener would open the documentation to those clients. Relaxing the validation globally would reintroduce that hole |
| Design gap | Restricted mode could only express "who" (an address), not "through which listener". Through the SSM tunnel the only distinguishing fact is the listener: SSM agent → `127.0.0.1:8443` → Docker → Nginx 8443 (client `172.30.0.1`) |
| Resolution | A separate mode in which the address check is bound to the listener: Nginx reports `X-Forwarded-Port: 8443` and HTTPS from the private listener only, Tomcat accepts those values only from Nginx's pinned address, and the backend requires all three (address, port, HTTPS). The restricted-mode refusal is unchanged and still covered by tests |

## 3. Architecture and Threat Model

```
Mac browser ──(Chrome rule: api.trylimhai.site:8443 → 127.0.0.1:8443)──► session-manager-plugin :8443
   └─ TLS to api.trylimhai.site (Let's Encrypt cert verified end to end; SSM only carries bytes)
SSM (IAM-authorized StartSession, AWS-StartPortForwardingSession) ──► SSM agent on EC2 ──► 127.0.0.1:8443
Docker publish 127.0.0.1:8443 → nginx container :8443  (client seen: 172.30.0.1 = network gateway)
Nginx private server: allow 172.30.0.1 only; replace X-Forwarded-*; X-Forwarded-Port 8443; GET-only docs; /api/ proxied
Tomcat (trusts forwarded headers ONLY from 172.30.0.10) → remoteAddr 172.30.0.1, serverPort 8443, secure
Spring Security documentation chain: NetworkFilter (address + port + HTTPS, else 403) → HTTP Basic docs login (else 401)
```

**Assets.** The API description (full surface of public, store and admin APIs); the documentation password; staff and customer sessions used through "Try it out".

**Trust boundaries and what each layer proves.**

| Layer | Proves | Does **not** prove |
|---|---|---|
| Security group (no 8443) | Nobody on the internet can open 8443 | — |
| `127.0.0.1:8443` publication | The connection originated on the instance | Which process or user on the instance |
| SSM `StartSession` (IAM) | The developer is an IAM principal allowed to start a port-forwarding session to this instance | Anything about other local processes |
| Nginx `allow 172.30.0.1` | The connection reached Nginx through Docker's port publication (or from the host namespace), not from another container | IAM identity |
| Backend address + port + HTTPS | The request came through Nginx's private listener (values from the pinned proxy only) | IAM identity |
| Documentation login | The caller knows the documentation password | — |

**The gateway address is not proof of IAM authentication.** Any process or user with access to the instance can connect to `127.0.0.1:8443` (or directly to Nginx's container address) and be seen as `172.30.0.1`. Security therefore also depends on: host access control (SSH keys, Session Manager *shell* permissions, `docker` group membership, anyone able to run commands on the instance), network isolation (only Nginx is a trusted proxy; other containers have their own addresses), the IAM policy that limits port-forwarding sessions (`infrastructure/aws/iam/developer-ssm-port-forwarding-policy.json`), Docker Engine kept up to date (loopback-only publication enforced by the engine), and the documentation password.

**Threats considered.**

| Threat | Mitigation | Verified |
|---|---|---|
| Internet client requests docs on 443 | Nginx 404; backend would also refuse (port 443) | Local simulation; `PrivateTunnelForwardedHeadersIT` |
| Internet client reaches 8443 | Security group; loopback-only publication | Compose config shows `host_ip: 127.0.0.1`; security group **not verified** (AWS) |
| IPv6/userland-proxied client appears as `172.30.0.1` on 443 | Backend requires port 8443 from the pinned proxy; public listener reports 443 | `PrivateTunnelForwardedHeadersIT.publicListenerIsRefusedEvenWithCredentials` |
| Client forges `X-Forwarded-For/Port/Proto`, `Forwarded`, `X-Real-IP` | Nginx replaces/removes them; Tomcat ignores them from any peer other than `172.30.0.10` | Local simulation; `UntrustedProxyForwardedHeadersIT`; `PrivateTunnelDocumentationIT` |
| Another container poses as the private listener (direct to `backend:8080`) | Untrusted peer → headers ignored → port 8080, plain HTTP → 403 | Local simulation (403) |
| Another container connects to Nginx 8443 | Its own address ≠ `172.30.0.1` → 403 | Local simulation (403) |
| Misconfiguration widens trust (broad `internal-proxies`, Tomcat default, `trusted-proxies`) | Start-up refusal | `ProductionSafetyCheckTest`; image exit 1 |
| Alternate host names / SNI on 8443 | Default server rejects unknown SNI; other `Host` → 421/444 | Local simulation |
| Path tricks (`//`, `..`, `%2e%2e`, `%2F`, `..;`) on 443 | Nginx normalization → 404; Spring firewall 400; backend port check | Local simulation |
| Documentation credentials used on business APIs | Business chains have no HTTP Basic | `PrivateTunnelDocumentationIT` (401) |
| Local process on the instance | Documentation login still required | By design (residual) |

## 4. Changed Files

| File | Change |
|---|---|
| `backend/src/main/java/app/commerce/shared/config/AppProperties.java` | `ApiDocsMode.PRIVATE_TUNNEL`; `tunnelClientAddresses`, `tunnelPort`; `privateTunnel()`, `published()`; `toString` (password still never printed) |
| `backend/src/main/java/app/commerce/shared/config/ApiDocsAccess.java` | Private-tunnel validation (single private hosts, mode exclusivity, port, origin with port) and `allows(address, port, secure)`; restricted rules unchanged |
| `backend/src/main/java/app/commerce/shared/config/ProductionSafetyCheck.java` | Published = restricted or private-tunnel; private-tunnel proxy-trust checks (`native` strategy, pinned `internal-proxies`, no `trusted-proxies`, tunnel port ≠ `server.port`) |
| `backend/src/main/java/app/commerce/shared/config/RestrictedApiDocumentation.java` | Switches springdoc on for `private-tunnel` too (any spelling the enum binder accepts); never in `migrate`/`bootstrap` |
| `backend/src/main/java/app/commerce/shared/security/DocumentationAccess.java` | Network filter checks address, port and HTTPS; mode-specific log message |
| `backend/src/main/java/app/commerce/shared/security/SecurityConfiguration.java` | Documentation chain and Swagger origin apply to both protected modes |
| `backend/src/main/java/app/commerce/shared/web/OpenApiConfiguration.java` | Documentation only (relative server URL covers the private origin) |
| `backend/src/main/resources/application.yml` | `APP_API_DOCS_TUNNEL_CLIENT_ADDRESSES`, `APP_API_DOCS_TUNNEL_PORT` (default 8443) |
| `backend/src/test/.../PrivateTunnelDocumentationIT.java` | New (8 tests) |
| `backend/src/test/.../PrivateTunnelForwardedHeadersIT.java` | New (5 tests, real Tomcat, native forwarded headers) |
| `backend/src/test/.../UntrustedProxyForwardedHeadersIT.java` | New (1 test) |
| `backend/src/test/.../ApiDocsAccessTest.java`, `ProductionSafetyCheckTest.java`, `PasswordPolicyTest.java` | +4, +5 tests; constructor shape updated |
| `infrastructure/aws/nginx/commerce.conf.template` | Private 8443 listener (default server rejecting unknown SNI; named server with gateway allowlist, header replacement, GET-only docs, `/api/`, 404 elsewhere); public listener also removes `Forwarded` and `X-Real-IP` |
| `infrastructure/aws/docker-compose.aws.yml` | `127.0.0.1:8443:8443` for Nginx; comments |
| `infrastructure/aws/backend.env.example` | Private-tunnel variables and rules |
| `infrastructure/aws/iam/developer-ssm-port-forwarding-policy.json`, `iam/README.md` | New least-privilege developer policy example |
| `docs/09-deployment/AWS_MANUAL_DEPLOYMENT_GUIDE.md` | Section 9B; Section 9 table; Section 18 evidence; v1.2 |
| `docs/04-system-architecture/SECURITY_ARCHITECTURE.md` | Section 15I; v2.0 |
| `docs/08-development/BACKEND_CONFIGURATION_INVENTORY.md` | New settings and rules; v1.4 |
| This report | New |

## 5. Configuration Reference

| Variable | Mode | Value on the instance | Rule (start-up refuses otherwise) |
|---|---|---|---|
| `APP_API_DOCS_MODE` | — | `private-tunnel` | `disabled` (default), `restricted`, `private-tunnel`; anything else fails binding |
| `APP_API_DOCS_TUNNEL_CLIENT_ADDRESSES` | private-tunnel | `172.30.0.1/32` | 1–4 entries; each `/32` or `/128`; RFC 1918 or fc00::/7 only; must be empty in restricted mode |
| `APP_API_DOCS_TUNNEL_PORT` | private-tunnel | `8443` (default) | 1024–65535; not 8080; not `server.port` |
| `APP_API_DOCS_ORIGIN` | both (required for private-tunnel) | `https://api.trylimhai.site:8443` | https; scheme, host and the tunnel port only |
| `APP_API_DOCS_USERNAME` / `APP_API_DOCS_PASSWORD` | both | `api-docs` / `openssl rand -base64 33` | not blank, no `:`; password ≥ 32 characters |
| `APP_API_DOCS_ALLOWED_CIDRS` | restricted only | unset | must be empty in private-tunnel mode |
| `SERVER_TOMCAT_REMOTEIP_INTERNALPROXIES` | — | `172\.30\.0\.10` (unchanged) | private-tunnel: required; must not match loopback/private-range probes or the tunnel address |
| Nginx `snippets/api-docs.conf` | — | copy of `api-docs-disabled.conf` | public listener 404 |

## 6. Test Results

All runs on 2026-12-15, macOS arm64, Docker 29.9.2. **Everything below is local; nothing was run against AWS.**

| Run | Result |
|---|---|
| `./mvnw -B -ntp verify` (full regression) | **462 tests: 138 unit, 324 integration; 0 failures, 0 errors, 0 skipped** (1:11 min). Before AWS-07.2: 129 + 310 |
| New/changed tests | `ApiDocsAccessTest` 10, `ProductionSafetyCheckTest` 23, `PrivateTunnelDocumentationIT` 8, `PrivateTunnelForwardedHeadersIT` 5, `UntrustedProxyForwardedHeadersIT` 1; `RestrictedDocumentationIT` 7 and `DocumentationSecurityIT` unchanged and passing |
| Lint / formatting | No Checkstyle/Spotless configured; Maven enforcer passed in `verify`; `git diff --check` clean |
| `docker compose config` (repository file) | Valid, with and without the `ops` profile; Nginx ports `80`, `443`, `127.0.0.1:8443→8443` |
| `nginx -t` (nginx 1.30.8) | OK, inside Compose and with the standalone command of guide 9B.1 |

**Production-profile Docker/Nginx simulation (local).** ARM64 image built from the working tree, `production` profile, PostgreSQL 18.7 container with the repository's role script and the image's `migrate` task (40 migrations), the repository's `docker-compose.aws.yml` and `commerce.conf.template` (server name `api.example.test`), certificate from a throw-away local CA. Differences from AWS: no RDS, S3 or SES calls; host ports moved (public 18080/18444; private `127.0.0.1:18443`) because a live SSM tunnel occupied 8443 on the Mac; Docker Desktop instead of Docker Engine on Ubuntu.

| Check | Result |
|---|---|
| Valid private-tunnel configuration | Started, healthy |
| Public listener: `/v3/api-docs`, `/admin`, `/swagger-config`, `.yaml`, `/swagger-ui.html`, `/swagger-ui/index.html`, `//v3/api-docs`, `/api/../v3/api-docs`, `/api/%2e%2e/v3/api-docs`, `..%2F` variant — with and without credentials | 404 each; `..;` variant 400 |
| Public: categories, readiness / internal, `actuator/env` / `admin/me` | 200, 200 / 404, 404 / 401 |
| Private: no credentials, wrong password, wrong user | 401, 401, 401 |
| Private, valid credentials: `/v3/api-docs`, `public`, `store`, `admin`, `swagger-config`, `.yaml`, `swagger-ui/index.html`, `swagger-initializer.js` | 200 each; admin document 126 paths, 163 schemas, `servers: [/]`; no internal path |
| `/swagger-ui.html` redirect | `302 location: /swagger-ui/index.html` (relative) |
| Private: `POST /v3/api-docs` / docs login on `/api/v1/admin/me` / categories / internal / actuator / `/` | 403 / 401 / 200 / 404 / 404 / 404 |
| Address Nginx logged for private-listener requests | `172.30.0.1` (same as observed on EC2) |
| Forged `X-Forwarded-For/Port` and `Forwarded` from the tunnel client | 200: replaced by Nginx, not appended |
| Other container (`172.30.0.50`) → Nginx 8443 claiming the gateway | 403 (Nginx) |
| Other container → `backend:8080` with private-listener headers | 403 (backend; untrusted peer) |
| Other `Host` header / unknown SNI / wrong host name for certificate | 421 / handshake refused / curl verification failure |
| Headless Chrome, `--host-resolver-rules="MAP api.example.test:8443 127.0.0.1:18443"`, Basic challenge answered through DevTools | Swagger UI rendered ("Commerce Platform API v1"), groups admin/public/store; every response `secure` on `https://api.example.test:8443`; no mixed content; `swagger-config` and the admin document loaded; same-origin `POST /api/v1/store/auth/sessions` without token 403 `CSRF_TOKEN_INVALID`, with the `XSRF-TOKEN` cookie value accepted by CSRF and origin checks (401 `NOT_VERIFIED`, unknown account) |
| Start-up refusals (exit 1 each, reason in the log) | `restricted` + `172.30.0.1/32` (the incident); tunnel `172.30.0.0/24`; `0.0.0.0/0`; `127.0.0.1/32`; `172.30.0.1` without prefix; tunnel + allowed CIDRs; no origin; short password; Tomcat default proxy trust; `internal-proxies` matching the gateway; `mode=public` (binding failure) |
| Switch off (`disabled`) | Private docs 401, public docs 404, categories 200, readiness 200 |
| Configuration rollback (restore backup) | Private docs 200 again |
| Image rollback to `ea1cbdb` with `private-tunnel` still set | **exit 1** (`Failed to bind properties under 'app.api-docs.mode'`) — the guide's rollback sets the mode first |
| Image rollback to `ea1cbdb` after setting `disabled` | Healthy; private docs 401; public API 200; then forward again to the new image: private docs 200 |

The Chrome check used `--ignore-certificate-errors-spki-list` for the throw-away test CA only (Chrome on macOS trusts the system store). TLS host-name verification itself was verified with `curl --cacert`. On AWS the real Let's Encrypt certificate needs no such flag and none is documented.

## 7. Security Verification (requirements)

| Requirement | Evidence |
|---|---|
| Disabled mode inaccessible | `ApiDocsAccessTest`, `ProductionSafetyCheckTest`, simulation (401/404) |
| Restricted mode unchanged; still rejects private CIDRs | `RestrictedDocumentationIT` (7) unchanged; `restrictedModeStillRefusesTheDockerGateway`; image exit 1 |
| Valid private-tunnel starts; unsafe fails | `validPrivateTunnelConfigurationIsAccepted`, `unsafePrivateTunnelConfigurationFailsStartUp`, `privateTunnelRequiresPinnedProxyTrust`; image runs |
| Public Swagger 404 | Simulation (Nginx); backend refuses the public listener (403) in `PrivateTunnelForwardedHeadersIT` |
| Private without credentials 401; invalid rejected; valid 200 | `PrivateTunnelDocumentationIT`, `PrivateTunnelForwardedHeadersIT`, simulation |
| Unauthorized private client addresses rejected | `requestsOutsideThePrivateListenerAreRefusedEvenWithValidCredentials`; simulation (other container 403) |
| Spoofed forwarding headers cannot bypass | `spoofedForwardingHeadersDoNotOpenTheDocumentation`, `clientAppendedForwardedForCannotChooseTheAddress`, `UntrustedProxyForwardedHeadersIT`; simulation |
| Documentation credentials cannot authenticate business APIs | `documentationCredentialsCannotAuthenticateBusinessApis`; simulation |
| Business API security unchanged | Full regression (462, 0 failures); `tryItOutUsesTheApplicationsOwnSessionCsrfAndSecondFactor` |
| Readiness and categories operational | `publicBusinessEndpointsAndHealthAreUnchanged`, `publicReadinessAndCategoriesStayAvailable`; simulation |

## 8. Known Limitations

- **Not deployed or verified on AWS.** Guide Sections 9B.1 and 9B.3 must be run on the instance and their results recorded. In particular not verified: the real security group, Docker Engine on Ubuntu publishing to loopback only, the gateway address on the instance's `commerce_private` network, the Let's Encrypt certificate on 8443, the SSM session and IAM policy, and Chrome against the real host name.
- Anyone with access to the instance (shell, Session Manager shell, `docker` group) can reach the private listener; the documentation password remains required. Restrict host access accordingly.
- `AWS-StartPortForwardingSession` lets the session choose any remote port on the instance. To pin 8443, use a custom session document (see `iam/README.md`).
- All tunnel users share the address `172.30.0.1` for IP-keyed sign-in throttles.
- HTTP Basic has no lockout (mitigated by the private listener and a 32+ character random password).
- The documentation login is remembered by the browser while that Chrome profile is open; it is ignored by business APIs.
- Cookies are host-scoped, not port-scoped: in the dedicated Chrome profile, sessions are shared between `:8443` and `:443` of the API host. Use that profile only for Swagger UI.
- If the local port 8443 is busy, the Chrome rule must target the other local port while the URL keeps `:8443` (guide 9B.2).
- The previous image cannot start with `APP_API_DOCS_MODE=private-tunnel`; rollback must change the mode first (guide 9B.5).

## 9. Manual Deployment Instructions

Guide Section 9B: 9B.1 (backup, ARM64 commit-tagged build, local validation, transfer, configuration, Compose and Nginx validation, recreation, readiness, public API and public Swagger checks), 9B.2 (SSM tunnel command, `~/.zshrc` shortcuts `commerce-docs-tunnel` and `commerce-docs-browser`, exact browser procedure), 9B.3 (verification through SSM and on the instance), 9B.4 (switch off), 9B.5 (rollback, with the mode-before-image order).

## 10. Remaining AWS Acceptance Checks

1. 9B.1 step 6: Compose shows `127.0.0.1:8443`; `docker network inspect commerce_private` shows gateway `172.30.0.1`; `nginx -t` OK with the real certificate.
2. 9B.1 step 8: backend healthy with `private-tunnel`; `ss -ltnp` shows 8443 on `127.0.0.1` only.
3. 9B.1 steps 9–10: public categories and readiness 200; every documentation path 404 on 443; internal and actuator 404.
4. From an outside network: port 8443 closed (security group).
5. 9B.3 through the SSM tunnel: 401 without/with wrong credentials, 200 with the documentation login on every documentation path, relative redirect, `POST` 403, documentation login on `/api/v1/admin/me` 401.
6. 9B.3 on the instance: other container → Nginx 8443 403; headers posed to `backend:8080` 403; Nginx log shows `172.30.0.1` for tunnel requests.
7. Chrome via `commerce-docs-browser`: valid padlock for `api.trylimhai.site`, Swagger UI loads all groups, "Try it out" on `GET /api/v1/public/categories`, and a staff sign-in through the second factor with a test account.
8. Developer IAM policy attached (with `<account-id>` filled in) and a session started with it.
9. Record the results in guide Section 18 and in this report.
