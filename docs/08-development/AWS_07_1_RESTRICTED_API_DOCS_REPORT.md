# AWS-07.1 — Restricted Swagger UI and OpenAPI Access: Implementation Report

| Field | Value |
|---|---|
| Phase | AWS-07.1 |
| Date | 2026-12-08 |
| Status | Implemented and verified locally — **not deployed to AWS** |
| Related | [AWS Manual Deployment Guide](../09-deployment/AWS_MANUAL_DEPLOYMENT_GUIDE.md) Section 9A, [Security Architecture](../04-system-architecture/SECURITY_ARCHITECTURE.md) Section 15H, [Configuration Inventory](BACKEND_CONFIGURATION_INVENTORY.md) Section 2.14 |

## 1. Summary

An optional restricted mode for Swagger UI and OpenAPI on the deployed backend lets authorized developers explore and call the API before the frontends exist. It is off by default. Opt-in is `APP_API_DOCS_MODE=restricted`. Access then needs **an allowed network** (checked by Nginx and again by the backend) **and** the **dedicated documentation login** (HTTP Basic on the documentation paths only). The login never authorizes a business API. "Try it out" uses the application's own session cookies and CSRF tokens. There is no database migration, no new dependency, and no change to the business API rules.

## 2. Changed Files

| File | Change |
|---|---|
| `backend/src/main/java/app/commerce/shared/config/AppProperties.java` | `app.api-docs.*` (`ApiDocs`, `ApiDocsMode`); password never printed |
| `backend/src/main/java/app/commerce/shared/config/ApiDocsAccess.java` | New: settings validation, CIDR parsing (literals only) and matching |
| `backend/src/main/java/app/commerce/shared/config/RestrictedApiDocumentation.java` | New: the opt-in switches springdoc on (not in `migrate`/`bootstrap`) |
| `backend/src/main/java/app/commerce/shared/config/ProductionSafetyCheck.java` | Documentation allowed only in valid restricted mode; restricted settings validated |
| `backend/src/main/java/app/commerce/shared/security/DocumentationAccess.java` | New: network filter, documentation credentials provider, Basic challenge |
| `backend/src/main/java/app/commerce/shared/security/SecurityConfiguration.java` | Documentation chain: open (local) or restricted; `.yaml` path covered; documentation origin in the origin check while restricted |
| `backend/src/main/java/app/commerce/shared/web/OpenApiConfiguration.java` | Relative server `/`; description of session/CSRF use; per-audience CSRF interceptor for Swagger UI |
| `backend/src/main/resources/application.yml` | `app.api-docs.*`, `springdoc.swagger-ui.csrf.enabled`, `springdoc.paths-to-exclude` |
| `backend/src/main/resources/META-INF/spring.factories` | Registers `RestrictedApiDocumentation` |
| Tests | New `RestrictedDocumentationIT` (7), `ApiDocsAccessTest` (6); `ProductionSafetyCheckTest` (+4); `DocumentationSecurityIT` (local mode extended); `PasswordPolicyTest` (constructor) |
| `infrastructure/aws/nginx/commerce.conf.template` | Documentation locations replaced by `include /etc/nginx/commerce-snippets/api-docs.conf` |
| `infrastructure/aws/nginx/snippets/` | New: `api-docs-disabled.conf` (default 404), `api-docs-restricted.conf`, `api-docs-allowlist.conf.example` |
| `infrastructure/aws/docker-compose.aws.yml` | Snippets directory mount for Nginx |
| `infrastructure/aws/backend.env.example` | `APP_API_DOCS_*` (disabled) |
| `.gitignore` | Server-only `api-docs.conf` and `api-docs-allowlist.conf` |
| Documentation | Guide 1.1 (Section 9A, Section 18 evidence), Security Architecture 1.9 (15H), Configuration Inventory 1.3, this report |

## 3. Configuration

| Variable | Property | Default | Notes |
|---|---|---|---|
| `APP_API_DOCS_MODE` | `app.api-docs.mode` | `disabled` | `disabled` or `restricted`; an unknown value fails start-up |
| `APP_API_DOCS_ALLOWED_CIDRS` | `app.api-docs.allowed-cidrs` | empty | Required when restricted. Explicit prefix; no `/0`; IPv4 ≥ /16, IPv6 ≥ /48; production also refuses private, loopback, link-local, ULA, 100.64/10 |
| `APP_API_DOCS_USERNAME` | `app.api-docs.username` | empty | Required when restricted; no `:` |
| `APP_API_DOCS_PASSWORD` | `app.api-docs.password` | empty | Required when restricted; ≥ 32 characters; secret, run-time only |
| `APP_API_DOCS_ORIGIN` | `app.api-docs.origin` | empty | Optional; https origin of Swagger UI, accepted by the origin check only while restricted |

The local profile keeps open documentation (unchanged). Production refuses open documentation.

## 4. Security Decisions

1. **One opt-in.** Only `APP_API_DOCS_MODE=restricted` publishes documentation outside local development. No springdoc variable is ever set by hand on a server.
2. **Two allowlists, one source of truth for the address.** Nginx denies by TCP peer and replaces `X-Forwarded-For`. The backend checks `getRemoteAddr()`, which Tomcat derives from forwarded headers only for the pinned Nginx address. The application itself never reads a forwarded header.
3. **Network before credentials.** Outside the allowlist the answer is 403 with no login prompt, so credentials are not exposed to guessing from the internet.
4. **Dedicated login, scoped to documentation.** HTTP Basic exists only on the documentation chain:
   - The login is compared in constant time.
   - It holds the single authority `API_DOCUMENTATION`.
   - It is stateless: no session is created.
   - The business chains have no Basic authentication, so the login cannot reach them.
   - JWT was not introduced.
5. **Swagger uses the real mechanisms.** Sessions, CSRF (per audience), origin check, staff second factor, approvals, throttles, permissions and audit all apply unchanged.
6. **Read-only, nothing internal.**
   - Only `GET` is served.
   - Internal endpoints are excluded from every document and stay 404 at the edge.
   - The documentation CSP is unchanged.
7. **Fail closed.**
   - Unsafe settings stop start-up.
   - A missing Nginx allowlist file fails `nginx -t`, and the running configuration stays.
   - The default snippet answers 404.

## 5. Test Results

| Run | Result |
|---|---|
| `./mvnw -B -ntp verify` (full regression) | **439 tests: 129 unit, 310 integration; 0 failures, 0 errors, 0 skipped** (1:10 min). Before AWS-07.1: 119 + 303 |
| Targeted: `ProductionSafetyCheckTest` 18, `ApiDocsAccessTest` 6, `PasswordPolicyTest` 10, `RestrictedDocumentationIT` 7, `DocumentationSecurityIT` 1, `SecurityBoundaryIT` 10 | All passed |
| ARM64 production image, `production` profile, local PostgreSQL | Results in guide Section 18: refusal exit 1, allowed 200, outside 403, missing or wrong credentials 401, business API 401 with the documentation login, spoofed `X-Forwarded-For` with pinned proxy 403, disabled mode 401 |
| Nginx 1.30 with the snippets (stub backend) | `nginx -t` OK; disabled 404; restricted 403 outside the allowlist (also when spoofed), proxied inside with `X-Forwarded-For` replaced; internal and actuator paths 404; missing allowlist file → `nginx -t` fails |
| `docker compose config` | Valid, with and without the `ops` profile |

Brief requirements 1–14 map to these tests:

| # | Requirement | Tests |
|---|---|---|
| 1 | Production documentation disabled by default | `SecurityBoundaryIT`, `ApiDocsAccessTest.onlyRestrictedModeSwitches…`, `ProductionSafetyCheckTest.openDocumentation…` |
| 2 | Unsafe Swagger configuration rejected at start-up | `ProductionSafetyCheckTest` (`refusesPublishedApiDocumentation` and the new tests) |
| 3 | Restricted mode requires valid configuration | `restrictedModeRequires…` |
| 4 | Unrestricted or malformed CIDRs rejected | `restrictedModeRefusesUnrestricted…`, `ApiDocsAccessTest` |
| 5 | Authorized developer access succeeds | `RestrictedDocumentationIT.authorizedDeveloper…` |
| 6 | Unauthorized access denied | `…OutsideTheAllowlist…` |
| 7 | Missing or invalid credentials rejected | `missingOrInvalidCredentials…` |
| 8 | Swagger resources and grouped specifications load | `authorizedDeveloper…` |
| 9 | Documentation login cannot authorize business APIs | `documentationCredentialsCannot…` |
| 10 | CSRF protections remain active | `csrfAndOriginChecks…`, `swaggerOriginUses…` |
| 11 | Internal endpoints stay inaccessible | `internalEndpointsAreNotDocumented` (plus Nginx 404) |
| 12 | Existing production safety checks still effective | `restrictedModeKeepsEveryOtherProductionRule` and the unchanged tests |
| 13 | Local Swagger still works | `DocumentationSecurityIT` |
| 14 | Disabling restores the original behaviour | `openDocumentation…` (disabled leftovers), `onlyRestrictedMode…`, the production image with mode `disabled` |

## 6. Known Limitations

- **Not deployed or verified on AWS.** The guide's Section 9A.4 must be run on the instance.
- **No "Authorize" button for sessions.** Developers sign in through the authentication endpoints. Staff complete the second factor with an authenticator app, and unenrolled staff must enrol first.
- **CSRF cookie first.** The CSRF cookie must exist before the first state-changing request: run `GET /api/v1/store/session` or `GET /api/v1/admin/auth/session` first.
- **No HTTP Basic lockout.** This is mitigated by the two allowlists and a password of 32+ random characters.
- **Shared login.** The documentation login is one shared account; rotate it per testing period.
- **Real actions.** Actions taken through Swagger UI are real: they change data, send email if SES is on, and write audit records.
- **IPv6 through Docker's userland proxy** may appear as a `172.30.0.x` address. Use IPv4. Production refuses allowlisting that network.
- **Browser behaviour.** The browser may also send the documentation login to `/api/...`, where it is ignored.

## 7. Deployment, Verification and Rollback

These steps are in [guide Section 9A](../09-deployment/AWS_MANUAL_DEPLOYMENT_GUIDE.md):
- 9A.1: ARM64 build, `docker save`/`scp`/`docker load`, file upgrade with backups, backend recreation, Nginx recreation and reload, regression check.
- 9A.2: credentials and allowlist.
- 9A.3: switching restricted mode on.
- 9A.4: `curl` verification from allowed and other networks.
- 9A.5: Swagger session, CSRF and MFA use.
- 9A.6: switching it off, and rollback of the image, `backend.env` and the Nginx files.

## 8. Recommended Commit Message

`feat(deployment): add restricted Swagger documentation mode for AWS testing`
