# Security Architecture

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | SA-003 |
| Title | Security Architecture |
| Version | 1.9 |
| Status | Draft — Pending Technical Design Review |
| Phase | Technical System Design (Task 12); implementation notes to Task 20A (Sections 15 to 15F) |
| Date | 2026-12-08 |
| Source baseline | Commit `5794d0e`; NFR-001 v1.1 Sections on security and privacy (NFR-SEC-001 to NFR-SEC-035, NFR-PRV-001 to NFR-PRV-009); FR-001 v1.1 Section 5.2 permission groups; OP-09, OP-10 |
| Related documents | [Architecture](ARCHITECTURE.md), [API Specification](../07-api/API_SPECIFICATION.md), [Testing Strategy](../08-development/TESTING_STRATEGY.md), [ADR-004](ADR/ADR-004-server-sessions.md), [ADR-009](ADR/ADR-009-pickup-code-storage.md), [ADR-012](ADR/ADR-012-approval-enforcement.md) |
| Approval | Not approved. All numerical security values below are the proposed engineering targets of NFR-001 Section 6 (TGT-15 to TGT-21, TGT-29, TGT-30) and keep the status "Proposed — not approved". No security testing has been carried out. |

## 2. Security Principles

1. The backend enforces every authorization decision. Hidden navigation, disabled buttons, and frontend checks are conveniences only (NFR-SEC-014).
2. Deny by default: an endpoint without an explicit rule is refused (NFR-SEC-013).
3. Separation of duties is a data rule, not a role convention: the same person cannot request and approve, or approve and execute, whatever roles they hold (FR-STA-007). There is no emergency bypass; the only relaxation is the Business Owner's oversight arrangement (FR-STA-008), which is conditional on amendment BA-A02.
4. Secrets never reach the browser's local storage or session storage, URLs, logs, or the audit record.
5. Undecided policies fail closed: an operation that depends on an unset value is refused (NFR-CFG-002).

Prohibited practices for implementation:

- Do not store session identifiers, tokens, pickup codes, or personal data in browser local storage or session storage.
- Do not put tokens or codes in URLs, query strings, or logs.
- Do not add an emergency bypass, a superuser approval shortcut, or a test-only route to production builds.
- Do not decide authorization from fields supplied by the client (customer identifier, role, price, or total).
- Do not enable CORS for the API; the frontends call it on the same origin.

## 3. Authentication Architecture

### 3.1 Options Evaluated

| Option | Assessment | Result |
|---|---|---|
| Access and refresh tokens (JWT) held by the browser | Revocation needs a deny list anyway (NFR-SEC-012); token theft through script injection exposes long-lived credentials; extra refresh logic in both applications | Rejected |
| Tokens in HttpOnly cookies | Removes script access but keeps revocation and rotation complexity without benefit for a same-origin design | Rejected |
| Server-managed sessions with HttpOnly cookies | Immediate revocation, short idle limits, simple model for same-origin applications; session store shared by all backend instances | **Selected** |

**Selected design** ([ADR-004](ADR/ADR-004-server-sessions.md)): Spring Security with Spring Session JDBC. Sessions are stored in PostgreSQL (`spring_session`), so any backend instance serves any request and revocation is a delete.

### 3.2 Two Authentication Boundaries

| Aspect | Customer storefront | Staff dashboard |
|---|---|---|
| Host | `www.<domain>` | `admin.<domain>` |
| API prefix | `/api/v1/store/**` | `/api/v1/admin/**` |
| Cookie | `__Host-sf_session` | `__Host-adm_session` |
| Principal type | `CUSTOMER` (or anonymous with guest scope) | `STAFF` |
| Idle limit, absolute lifetime | 60 minutes, 24 hours (TGT-15, proposed) | 15 minutes, 8 hours (TGT-16, proposed) |
| Second factor | Not offered in Release 1 | TOTP for staff holding sensitive permission groups (NFR-SEC-008, proposed; Section 3.6) |

Two Spring Security filter chains, one per API prefix, each accepting only its own cookie and principal type. A storefront session presented to an administrative path is refused with 401, and the reverse also. The `__Host-` prefix forces `Secure`, `Path=/`, and no `Domain` attribute, so each cookie is host-only and cannot be set or read by the other host. Both cookies are `HttpOnly` and `SameSite=Lax`.

### 3.3 Session Lifecycle

| Event | Behaviour | Requirement |
|---|---|---|
| Sign-in | Credentials checked; throttling applied; new session identifier issued (fixation protection); absolute expiry stored as a session attribute | FR-ACC-003, NFR-SEC-009 |
| Each request | Idle and absolute expiry checked; staff session also checks that the account is still active and its permission version unchanged | NFR-SEC-010, NFR-SEC-011 |
| Sign-out | Session deleted; cookie cleared | FR-ACC-003 |
| Password change or recovery | All sessions of the account deleted except the current one (change) or all (recovery) | NFR-SEC-006, NFR-SEC-012 |
| Staff disabled or roles reduced | `StaffDisabled` or `StaffPermissionsChanged` event deletes all sessions of the account (indexed by principal name) | FR-STA-002, NFR-SEC-012, AC-SEC-012 |
| Customer account closed | All sessions deleted | FR-ACC-013, AC-PRV-002 |
| Expired session cleanup | Scheduled job deletes expired rows | NFR-RES-003 |

The cart is not stored in the session; it survives sign-out and session expiry as its own record (TGT-15 note).

### 3.4 Credential Storage

- **Argon2id** through Spring Security's `DelegatingPasswordEncoder` with the `{argon2}` prefix, so parameters or algorithm can be upgraded on next sign-in (NFR-SEC-001). Starting parameters follow the OWASP Password Storage Cheat Sheet (memory 19 MiB, iterations 2, parallelism 1) and are tuned so that a hash takes a few hundred milliseconds on production hardware. Argon2id is chosen over bcrypt because bcrypt ignores input beyond 72 bytes, and Khmer characters take three bytes each in UTF-8, so the 64-character maximum of TGT-21 could be silently truncated.
- Password rules from TGT-21 (proposed): customers at least 8 characters, staff at least 15 while staff use passwords alone, at least 64 accepted, all Unicode accepted, checked against a list of known breached or common passwords bundled with the application, no composition rules (NFR-SEC-002).
- Staff TOTP secrets are encrypted with AES-256-GCM under the application data key; recovery codes are stored as Argon2id hashes.

### 3.5 Customer Authentication Flows

| Flow | Design |
|---|---|
| Registration | Neutral response for an address already held: "check your email" style answer and a notice to the holder once a channel exists (FR-ACC-001, NFR-SEC-004, AC-SEC-001). Contact verification only when the approved policy requires it (FR-ACC-002) |
| Sign-in | Same response and similar timing for unknown account and wrong password; failure recorded as a security event (FR-ACC-003, AC-SEC-004) |
| Recovery | Request always answered neutrally; a single-use token of 256 bits (link) or an 8-digit code, depending on the channel chosen in UBD-25, valid 30 minutes (TGT-19, proposed); stored only as an HMAC; success sets a new password and ends all sessions (FR-ACC-004, NFR-SEC-006) |
| Closure | Account status CLOSED, sessions deleted, orders kept; the email address stays reserved until BA-A03 decides whether it may be reused (NFR-PRV-006). No account lifecycle beyond this is assumed |
| Compromised account | Administrator can force a password reset and end sessions, audited (NFR-SEC-007) |

Recovery and verification depend on an external channel that is not selected (UBD-25). Until it is, these flows can be built and tested with the development adapter only, and they remain a commercial launch blocker.

### 3.6 Staff Authentication and Second Factor

- Individual accounts only (FR-STA-001). The first Business Owner account is created by a one-time bootstrap command run by an operator; it issues a single-use setup link that expires and forces password creation and second-factor enrollment. No default password exists in any environment.
- **Second factor (Selected design, enablement Proposed):** TOTP (RFC 6238) for every staff member holding a permission marked sensitive in Section 6.2. The design is built in Milestone 1 behind a setting (implemented as `APP_STAFF_SECOND_FACTOR`, Section 15.3). Whether it is mandatory is the proposed target NFR-SEC-008 and needs the security owner's approval. Passkeys (WebAuthn) are a later option supported by Spring Security.
- A second-factor reset for a staff member is the sensitive operation STAFF_MFA_RESET (Section 7).
- Staff sign-in failures raise a security event and count towards TGT-17 (proposed).

### 3.7 Abuse Protection

| Control | Layer | Values |
|---|---|---|
| Per-account sign-in delay | Backend, `request_throttle` | After 5 consecutive failures a delay of at least 1 minute, doubling up to 15 minutes (TGT-17, proposed) |
| Per-source limit | Backend, `request_throttle` (HMAC of the address) | 20 failed attempts per source per 10 minutes (TGT-17, proposed) |
| Guest challenge issue | Backend | 5 challenges per order per hour (TGT-18, proposed) |
| Contact form | Backend | Limit set by the security owner (AC-SPT-003); value not proposed in NFR-001 and left as a configuration value |
| General request flooding | Edge web application firewall rate-based rules | Values set during operational readiness |

Counters are in PostgreSQL so that limits hold across instances and restarts without Redis (NFR-RES-002).

## 4. Browser Security

| Control | Design | Requirement |
|---|---|---|
| Cross-site request forgery | Spring Security CSRF protection with a cookie-to-header token (`XSRF-TOKEN` cookie readable by script, `X-XSRF-TOKEN` header) on every state-changing request; `SameSite=Lax` session cookies; the backend also checks the `Origin` header against the host's own origin | NFR-SEC-020 |
| Cross-origin resource sharing | Not enabled. The API is same-origin with each application; cross-origin requests receive no CORS headers | NFR-SEC-026 |
| Mutations from Next.js | Browser code calls the API directly through `packages/api-client`. Next.js Server Actions are not used for backend mutations, so CSRF has one mechanism | NFR-SEC-020 |
| Server-side rendering with a session | Server components forward the incoming `Cookie` header to the backend over the private network for GET requests only | NFR-SEC-014 |
| Content Security Policy | Per-request nonce set by Next.js middleware; `default-src 'self'`; images from self and the CDN; `frame-ancestors 'none'`; no inline scripts without the nonce | NFR-SEC-019 |
| Other headers | `Strict-Transport-Security` (with `includeSubDomains` once the domain is fixed), `X-Content-Type-Options: nosniff`, `Referrer-Policy: strict-origin-when-cross-origin`, `Permissions-Policy` denying unused features | NFR-SEC-026 |
| Output encoding | React escaping; no `dangerouslySetInnerHTML` for user or staff content; product descriptions stored as plain text with a restricted formatting subset rendered by a sanitizing renderer | NFR-SEC-019, AC-SEC-019 |
| Browser storage | Local storage and session storage hold no passwords, session identifiers, verification codes, pickup codes, personal data, or cart contents. Only the language choice and non-sensitive interface preferences may be stored | NFR-SEC-003, NFR-SEC-009 |

## 5. Guest Order Access

Guest order access implements FR-ACC-009 and OP-10 with the proposed limits of TGT-18. The external channel is not selected (UBD-25); the design defines the boundary only.

### 5.1 Verification Challenge

| Step | Design |
|---|---|
| Request | The guest enters the order reference and a contact detail recorded on the order. The backend normalizes both, looks up the order, and compares the contact detail in constant time |
| Neutral answer | The response is the same whether or not the order exists or the contact matches: 202 with an opaque challenge handle. When nothing matches, the handle is random and can never verify (NFR-SEC-004, AC-SEC-015) |
| Secret generation | 8 decimal digits from `SecureRandom` (10^8 values); with 5 attempts per challenge the chance of guessing one challenge is 5 in 10^8 |
| Storage | `verification_challenge` stores only HMAC-SHA-256 of the handle and code under a server key held in the secret store; the code is never stored or logged |
| Delivery | After commit, `VerificationCodeSender` sends the code to the matched contact detail through the channel adapter. Delivery failure is recorded; the guest may request a new challenge within the limits |
| Expiry and attempts | 10 minutes, single use, 5 attempts per challenge, 5 challenges per order per hour (TGT-18, proposed) |
| Replay prevention | Verification is one conditional update: it succeeds only if not consumed, not expired, and under the attempt limit, and sets `consumed_at` in the same statement |

### 5.2 Verified Scope

- On success the storefront session identifier is rotated and the session receives the attribute `guestOrderScope` holding the order identifier and its expiry, 30 minutes after verification (TGT-18, proposed).
- Guest endpoints (`/api/v1/store/guest-orders/current/**`) read only the order in the scope. No endpoint accepts an order identifier from a guest.
- The scope allows viewing the order, revealing its pickup code, and requesting cancellation or return (FR-ACC-010). It grants no account rights.
- Revocation: expiry, the guest ending access, session expiry, or sign-in as a registered customer (which replaces the session). An order reference alone, or a reference with a contact detail, never grants access (AC-SEC-014, AC-SEC-016).

## 6. Authorization

### 6.1 Enforcement Model

| Layer | Mechanism |
|---|---|
| Endpoint | Filter chain per audience requires an authenticated principal of the right type except for explicitly public endpoints |
| Operation | Application service methods are annotated with the required permission (`@PreAuthorize("hasAuthority('…')")`); methods without an annotation in administrative services fail an architecture test |
| Object | Customer ownership (`customer_id` equals the principal), verified guest scope, or staff permission; checked in the application service before any data is returned, and expressed in the query (`WHERE customer_id = :principal`) so that a missing check returns nothing rather than another customer's data (NFR-SEC-015, AC-SEC-009) |
| Separation | Approval service compares person identifiers, not roles (Section 7) |
| Data | Database constraints repeat the separation rules on `approval_request` (Data Dictionary) |

A refused request returns 403 for an authenticated principal lacking permission and 404 for an object the principal may not know exists (another customer's order), and is recorded as a security event (AC-SEC-008).

### 6.2 Permission Catalogue

Permissions are fixed in code (`shared.security.Permission`) and inserted by migration into `permission`. Roles are configurable by the business (FR-STA-005); the roles shown are BA-003 proposals for the initial configuration, not assignments. "Sensitive" marks permissions that trigger the staff second factor when it is enabled.

The table below is the design baseline and is not kept current. The seeded holders, assignability, enforcement points and decision provenance as implemented after Task 20A are in [BACKEND_ROLE_PERMISSION_MATRIX.md](../08-development/BACKEND_ROLE_PERMISSION_MATRIX.md). Several "Proposed initial roles" entries below were later changed by owner decisions (for example `SALES_HOLD_MANAGE`, `RETURN_DECIDE`, `PAYMENT_RECORD`, `REPORT_SALES`).

| Permission | Group | Allows | Proposed initial roles | Sensitive |
|---|---|---|---|---|
| `CATALOG_MANAGE` | PG-CAT | Create and edit categories, products, translations, SKUs, images; publish, withdraw, archive; correct SKU codes (audited) | Administrator, Catalog administrator (UBD-50) | No |
| `PRICE_CHANGE` | PG-PRC | Change SKU prices (later also exchange rates) | Administrator | Yes |
| `INVENTORY_VIEW` | PG-INV | View stock, movements, low-stock lists | Inventory Manager, Order Manager | No |
| `INVENTORY_RECEIVE` | PG-INV | Record and confirm goods receipts | Inventory Manager | No |
| `INVENTORY_COUNT` | PG-INV | Record physical counts and discrepancy notes | Inventory Manager | No |
| `INVENTORY_INSPECT` | PG-INV | Receive returned goods and returned packages; inspect and classify | Inventory Manager | No |
| `ADJUSTMENT_REQUEST` | PG-ADJ | Request a stock adjustment | Inventory Manager | Yes |
| `ADJUSTMENT_APPROVE` | PG-ADJ | Approve or reject a stock adjustment | Business Owner (UBD-45) | Yes |
| `ADJUSTMENT_EXECUTE` | PG-ADJ | Execute an approved adjustment | Inventory Manager | Yes |
| `SALES_HOLD_MANAGE` | PG-ADJ | Place and lift a sales hold (Conditional on BA-A05) | Inventory Manager | Yes |
| `TRANSFER_REQUEST` | PG-TRF | Request an allocation transfer | Store Staff, Inventory Manager | No |
| `TRANSFER_RECORD` | PG-TRF | Record a transfer | Inventory Manager | Yes |
| `TRANSFER_APPROVE` | PG-TRF | Approve a transfer when transfers are configured as sensitive (UBD-61) | Business Owner | Yes |
| `ORDER_VIEW` | PG-ORD | View and search orders | Order Manager, Customer Support Representative | No |
| `ORDER_MANAGE` | PG-ORD | Confirm orders, manage exceptions | Order Manager | No |
| `FULFILLMENT_MANAGE` | PG-FUL | Prepare, assign, dispatch, record delivery outcomes, reschedule, mark ready, send pickup reminders | Order Manager | No |
| `PICKUP_HANDOVER` | PG-PUP | Verify pickup codes and confirm collection | Store Staff (UBD-47), Order Manager | No |
| `CANCELLATION_DECIDE` | PG-CAN | Decide cancellation requests; cancel after failed delivery or uncollected review | Order Manager | No |
| `RETURN_DECIDE` | PG-RET | Decide return requests (holder not decided, UBD-27) | Not decided | No |
| `SUPPORT_HANDLE` | PG-SUP | Handle inquiries; requests on a customer's behalf; view notification log | Customer Support Representative | No |
| `CUSTOMER_VIEW` | PG-CUS | View customer personal information | Customer Support Representative, Administrator | Yes |
| `CUSTOMER_EDIT` | PG-CUS | Correct customer details; close accounts; reduce personal data under an approved policy | Customer Support Representative, Administrator | Yes |
| `STAFF_MANAGE` | PG-STF | Create, edit, disable staff accounts; request role changes; execute approved grants | Administrator | Yes |
| `ACCESS_APPROVE` | PG-ACC | Approve granted or widened access and approval policy changes | Business Owner or appointee (UBD-43) | Yes |
| `OVERSIGHT_CONFIGURE` | PG-ACC | Configure and end the Business Owner oversight arrangement (Conditional on BA-A02) | Business Owner only | Yes |
| `SETTINGS_MANAGE` | PG-SET | Business settings, service area, pickup location, estimates, contact channels | Administrator | No |
| `REPORT_OPERATIONS` | PG-RPT | Operational overview, operational reports, alerts | Business Owner, Order Manager, Inventory Manager | No |
| `REPORT_PERFORMANCE` | PG-RPT | Performance summary | Business Owner | No |
| `REPORT_SALES` | PG-RPT | Sales, payment, refund reports (Conditional on payment decisions; Task 19A: operational sales figures only) | Accountant, Business Owner | Yes |
| `REPORT_EXPORT` | PG-RPT | Export a report as CSV, in addition to the report's own permission (added in Task 19A, owner decision 2026-12-08) | Business Owner | Yes |
| `AUDIT_VIEW` | PG-AUD | Review audit records except one's own actions | Business Owner or appointed reviewer | Yes |
| `MIGRATION_IMPORT` | PG-MIG | Import or enter catalog and opening stock; apply approved batches | Administrator, Inventory Manager | Yes |
| `MIGRATION_APPROVE` | PG-MIG | Approve an import other than one's own | Business Owner | Yes |
| `PAYMENT_VIEW` | PG-PAY | View payment states and records (Conditional) | Accountant | Yes |
| `PAYMENT_RECORD` | PG-PAY | Record offline payments and cash handover (Conditional, UBD-19) | Accountant; collectors for their own collections | Yes |
| `REFUND_REQUEST` | PG-REF | Request a refund (Deferred) | Customer Support Representative, Order Manager | Yes |
| `REFUND_APPROVE` | PG-REF | Approve a refund (Deferred, UBD-44) | Business Owner or delegate | Yes |
| `REFUND_EXECUTE` | PG-REF | Execute a refund (Deferred) | Accountant | Yes |
| `FINANCE_RECONCILE` | PG-FIN | Reconciliation and financial records (Deferred, UBD-46) | Accountant | Yes |

### 6.3 Resource-Level Rules

| Resource | Customer | Verified guest | Staff |
|---|---|---|---|
| Customer profile, addresses | Own only | None | `CUSTOMER_VIEW`, `CUSTOMER_EDIT` |
| Cart | Own cart; guest cart by its cookie token | Own guest cart | None |
| Order | Own orders (`customer_id`) | The scoped order only | `ORDER_VIEW` |
| Pickup code | Own order, revealed in order details | Scoped order | Never revealed to staff; staff verify a code presented to them |
| Cancellation or return request | Own order, allowed states only | Scoped order | `CANCELLATION_DECIDE`, `RETURN_DECIDE`, `SUPPORT_HANDLE` on behalf |
| In-app notifications | Own | None | `SUPPORT_HANDLE` sees the log |
| Audit records | None | None | `AUDIT_VIEW`, excluding records where the reviewer is the actor (PG-AUD) |

## 7. Sensitive Operations and Independent Approval

Sensitive operation types are rows of `approval_policy`. The design follows OP-09 and [ADR-012](ADR/ADR-012-approval-enforcement.md).

| Operation type | Requested with | Approved with | Executed with | Executor may be requester | Status |
|---|---|---|---|---|---|
| STOCK_ADJUSTMENT | `ADJUSTMENT_REQUEST` | `ADJUSTMENT_APPROVE` | `ADJUSTMENT_EXECUTE` | Yes (AC-SEC-010) | Selected |
| ALLOCATION_TRANSFER | `TRANSFER_REQUEST` | `TRANSFER_APPROVE` | `TRANSFER_RECORD` | Yes | UBD-61 decided by the owner on 2026-12-08 (Task 15A): no approval required (`requires_approval = false`); TRANSFER_APPROVE is reserved and not assignable (Task 20A) |
| ACCESS_GRANT | `STAFF_MANAGE` | `ACCESS_APPROVE` | `STAFF_MANAGE` | Yes | Selected |
| APPROVAL_POLICY_CHANGE | `STAFF_MANAGE` | `ACCESS_APPROVE` | `STAFF_MANAGE` | Yes | Selected |
| STAFF_MFA_RESET | `STAFF_MANAGE` | `ACCESS_APPROVE` | `STAFF_MANAGE` | Yes | Selected |
| IMPORT_APPLY | `MIGRATION_IMPORT` | `MIGRATION_APPROVE` | `MIGRATION_IMPORT` | Yes | Selected |
| REFUND | `REFUND_REQUEST` | `REFUND_APPROVE` | `REFUND_EXECUTE` | No: three different people (PG-REF) | Deferred |

Enforcement:

1. The request stores the requester, the immutable proposal, its SHA-256 hash, and the separation flag copied from the policy.
2. Approval checks the approver's permission and that the approver is not the requester. Execution checks the executor's permission, that the executor is not the approver, and, where the flag is set, not the requester. The same checks are database `CHECK` constraints, so a coding error cannot store a self-approved record.
3. Execution runs the owning module's executor with the stored proposal, verifies the hash, and marks the request EXECUTED in the same transaction. A second execution finds the state EXECUTED and does nothing.
4. Holding several roles does not change these rules (AC-SEC-010).
5. **There is no emergency bypass and no self-approval.** The oversight arrangement (FR-STA-008, AC-SEC-013) is the only exception: a Business Owner configures it per operation type and person; each use is flagged on the request and the audit record and listed for the Business Owner's review. Its scope awaits BA-A02, so it is built in Milestone 5 as Conditional and is off until configured.

## 8. Pickup Code Security

Implements FR-PUP-005, FR-PUP-006, NFR-SEC-034, OP-05, and [ADR-009](ADR/ADR-009-pickup-code-storage.md).

| Aspect | Design |
|---|---|
| Generation | When an order becomes Ready for pickup: 8 decimal digits from `SecureRandom`, shown as two groups of four |
| Guessing resistance | 10^8 values and 5 attempts per order before it is flagged: chance of guessing a given order's code at most 5 in 10^8, within the TGT-20 bound of 1 in 1,000,000 (proposed) |
| Uniqueness | Unique among live codes (not consumed, not invalidated) through a partial unique index on the lookup HMAC; a collision regenerates the code |
| Storage | Two values: `code_lookup_hmac` (HMAC-SHA-256 under a lookup key) to find and verify; `code_ciphertext` (AES-256-GCM under a data key, with key version) so that the owner can see the code again |
| Why both | A hash alone cannot be shown again; the customer must be able to reopen the order and read the code (PD-004 SCR-S-016). Encryption permits redisplay to the owner; the HMAC permits lookup without decrypting every row. Neither key is in the database; a database leak alone reveals no code |
| Redisplay | Decrypted only in the order details response for the account holder or the verified guest scope; never in lists, notifications, logs, or staff screens. External notifications tell the customer the order is ready and where to see the code |
| Staff verification | Two paths from SCR-A-016: open the order and enter the code (order-scoped), or enter the code alone (lookup). Both need `PICKUP_HANDOVER`. Failures count per order and per staff session; after 5 failures for an order it is flagged for review (TGT-20, proposed) and counted in the security events |
| Single use | Collection sets `consumed_at` with a conditional update in the same transaction as the stock deduction; a second confirmation finds it consumed and shows "already collected" (AC-PUP-004) |
| Invalidation | Cancellation sets `invalidated_at`; the code then never verifies |
| Collection by another person | Whether someone other than the customer may collect with the code awaits BA-A06; staff may record the collector's name meanwhile |
| Deadline | None. There is no automatic expiry of the code or the order (FR-PUP-010) |

## 9. Data Protection

| Topic | Design | Requirement |
|---|---|---|
| Classification | Every column has a class in the Data Dictionary: Public, Internal, Personal, Restricted (credentials and secrets), Financial | NFR-PRV-001 |
| Encryption in transit | TLS 1.2 or later at the edge; TLS from the load balancer to the containers where supported by the hosting option; TLS required by the database (`rds.force_ssl`) and object storage | NFR-SEC-027 |
| Encryption at rest | Database storage, snapshots, and object storage encrypted with AWS KMS keys; application-level encryption for TOTP secrets and pickup codes | NFR-SEC-028 |
| Keys and secrets | AWS Secrets Manager for database credentials, HMAC keys, and data keys; injected as environment variables at container start; rotation supported by key versions | NFR-SEC-029 |
| Personal data in logs | Never logged: passwords, codes, tokens, session identifiers, cookies, authorization headers, full addresses and phone numbers. Logback masking for known fields; request bodies not logged | NFR-PRV-004, AC-SEC-018 |
| Audit records | Record changed fields with personal data reduced to what the review needs | FR-STA-012 |
| Retention | Configurable reduction jobs exist but no retention period is assumed; legal retention awaits UBD-29 | NFR-PRV-008, FR-ADM-011 |
| Payment data | No card or account data is stored or passes through the platform (NFR-SEC-035) | NFR-SEC-035 |

## 10. File Upload Security

| Control | Design |
|---|---|
| Accepted types | JPEG, PNG, WebP only, checked by magic bytes and by a full decode of the image, not by file name or declared type |
| Size | 10 MB per upload (TGT-29, proposed); request size limit set at the edge and in Spring |
| Dimensions | Maximum pixel dimensions configured to prevent decompression bombs |
| Storage | Server-generated object keys in a private bucket; no user-supplied paths |
| Delivery | Originals never served; the public sees only variants re-encoded by the storefront image optimizer (metadata removed) |
| Authorization | `CATALOG_MANAGE` only; uploads audited |
| Import files | CSV only, size-limited, parsed with a strict parser; cells starting with formula characters are neutralized in any export (formula injection) |

Requirement: NFR-SEC-021, AC-SEC-020.

## 11. Supply Chain and Secure Configuration

| Topic | Design | Requirement |
|---|---|---|
| Dependency scanning | GitHub Dependabot alerts and updates for Maven, npm, Docker, and Actions; OWASP Dependency-Check or GitHub dependency review on pull requests; container image scanning in the registry | NFR-SEC-025, TGT-30 (proposed) |
| Pinning | Exact versions in `pom.xml` and `pnpm-lock.yaml`; Actions pinned to commit hashes | NFR-DEP-001 |
| Secret scanning | GitHub secret scanning and push protection; gitleaks in CI | AC-DEP-005 |
| Static analysis | CodeQL for Java and TypeScript | AC-DEP-006 |
| Actuator | Design: only `health` and `info` public, metrics on a separate management port. Implemented (Task 20A verified): only `health` (liveness, readiness, no details) is exposed, on the application port; `info` and all other endpoints answer 401 | NFR-SEC-026 |
| Error responses | Problem details without stack traces, SQL, or internal identifiers (NFR-SEC-024) | NFR-SEC-024 |
| Environment separation | Separate AWS accounts or at least separate VPCs, databases, buckets, and secrets per environment; production data never copied to lower environments without reduction | NFR-SEC-030 |
| Production access | Named individual access with multi-factor authentication; no shared root use; break-glass access logged | NFR-SEC-031 |
| Outbound requests | Only to configured provider hosts; no URL fetching from user input | NFR-SEC-022 |
| Development adapters | The development notification and storage adapters are in a separate Spring profile that fails start-up if active together with the production profile | NFR-SEC-030, AC-DEP-007 |

## 12. Threat Model

| Asset | Threat (STRIDE) | Scenario | Controls |
|---|---|---|---|
| Customer accounts | Spoofing | Credential stuffing | Argon2id, throttling (TGT-17), breached-password list, neutral responses |
| Guest orders | Spoofing, information disclosure | Guessing order references to read orders | Reference never sufficient; verification challenge; neutral answers; limits |
| Stock | Tampering | Staff adjusting stock to hide loss | Separation of request, approval, execution; ledger; audit chain |
| Approvals | Elevation of privilege | One person holding all roles approving their own request | Identity comparison in service and database constraint |
| Pickup goods | Spoofing | Collecting someone else's order | 8-digit code, attempt limits, single use, staff check of order summary |
| Sessions | Spoofing | Session theft through script injection | HttpOnly cookies, CSP with nonces, no tokens in storage |
| Orders | Repudiation | Disputed changes | Lifecycle history and audit with actor, time, reason |
| Personal data | Information disclosure | Over-broad staff access, logs | Permission groups PG-CUS, log redaction, minimal audit content |
| Availability | Denial of service | Request floods, expensive searches | Edge rate rules, bounded page sizes, statement timeouts |
| Images | Tampering, elevation | Malicious upload | Type and decode checks, re-encoding, private storage |
| Payments (later) | Tampering | Forged payment confirmation | Deferred: signed callbacks, server-side status query, idempotent processing |

## 13. OWASP Top 10 Mapping

| OWASP Top 10 (2021) category | Controls in this design |
|---|---|
| A01 Broken Access Control | Deny by default, operation and object checks, guest scope, separation constraints, authorization tests (NFR-TST-005) |
| A02 Cryptographic Failures | TLS, KMS encryption at rest, Argon2id, HMAC and AES-GCM for codes, secrets outside code |
| A03 Injection | JPA parameter binding, no string-built SQL, Bean Validation, output encoding |
| A04 Insecure Design | Threat model, state machines with guards, idempotency, fail-closed policies |
| A05 Security Misconfiguration | Restricted Actuator, security headers, environment separation, no default credentials |
| A06 Vulnerable and Outdated Components | Dependabot, dependency review, image scanning, remediation targets TGT-30 (proposed) |
| A07 Identification and Authentication Failures | Server sessions, rotation on sign-in, idle and absolute expiry, throttling, staff second factor |
| A08 Software and Data Integrity Failures | Pinned dependencies, signed deployment through GitHub OIDC, Flyway checksums, audit hash chain |
| A09 Security Logging and Monitoring Failures | Security events, audit records distinct from logs, alerts (NFR-OBS-005, NFR-OBS-006) |
| A10 Server-Side Request Forgery | No user-controlled outbound URLs; outbound allow-list |

The project should review the mapping against the newest edition of the OWASP Top 10 when Milestone 1 starts. The OWASP Application Security Verification Standard (current version, Level 2) is the proposed checklist for the security review before launch.

## 14. Security Verification Strategy

| Activity | When | Evidence |
|---|---|---|
| Authorization test suite: every administrative endpoint called with each role and without permission | Every build from Milestone 1 | Test reports (NFR-TST-005) |
| Separation of duties tests (AC-SEC-010, AC-SEC-013) | Milestone 1 onward | Integration tests |
| Guest access and pickup code tests (AC-SEC-014 to AC-SEC-016, AC-PUP-003) | Milestone 4 | Integration and end-to-end tests |
| Static analysis, dependency, secret, and image scans | Every pull request | CI results |
| Dynamic scan (OWASP ZAP baseline) against the test environment | Milestone 4 onward, nightly | Scan reports |
| Manual security review against ASVS Level 2 | Before launch | Review record |
| Independent penetration test | Before commercial launch (AC-LCH-007) | Report; not yet carried out |

No result of these activities exists yet.

## 15. Milestone 1 Implementation Notes (Task 14)

This section records what Task 14 implemented and the values it chose. It does not change the design above; where the implementation adds a detail, the detail is listed here for review. All values remain proposed engineering values, not approved business policy.

### 15.1 Sessions and Cookies

| Item | Implemented |
|---|---|
| Session store | Spring Session JDBC (`spring_session`), one row per session; the principal index name is `customer:<id>` or `staff:<id>`, so all sessions of a person can be ended at once |
| Cookies | `__Host-sf_session` (storefront) and `__Host-adm_session` (dashboard): `HttpOnly`, `Secure`, `SameSite=Lax`, `Path=/`. Over local HTTP only (`APP_COOKIE_SECURE=false`, refused in production) the cookies have no `__Host-` prefix and no `Secure` flag |
| Idle and absolute limits | Customer 60 minutes idle, 24 hours absolute; staff 15 minutes idle, 8 hours absolute (TGT-16, proposed). The dashboard warns two minutes before the idle limit |
| Staff sign-in stages | `SECOND_FACTOR` (password accepted, code pending; 5 minutes), `ENROLLMENT` (second factor required but not set up), `FULL`. Only `FULL` carries permissions |
| Session fixation | A new session identifier at every sign-in and at every stage change |
| Ending sessions | Sign-out, password change and recovery, deactivation, role removal, and second-factor reset end the affected sessions on the server |

### 15.2 CSRF and Origins

- Cookie-to-header tokens per audience: cookie `XSRF-TOKEN` (storefront) and `ADM-XSRF-TOKEN` (dashboard), header `X-XSRF-TOKEN`. A missing or wrong token answers 403 `CSRF_TOKEN_INVALID`; the API client fetches a fresh token and retries once.
- State-changing requests must carry an `Origin` (or `Referer`) from `APP_ALLOWED_ORIGINS`; otherwise 403 `ORIGIN_NOT_ALLOWED`. No CORS is configured: the browser applications call their own origin, which routes `/api/v1/**` to the backend.
- **Limitation:** one allowed-origin list serves both audiences, so the dashboard origin is accepted on storefront endpoints and the reverse. The separate session cookies and CSRF tokens still keep the audiences apart. Per-audience origin lists are an open item.

### 15.3 Passwords, Second Factor, and Secrets

| Item | Implemented |
|---|---|
| Password hashing | Argon2id, 19 MiB, 2 iterations, parallelism 1 (OWASP first configuration); parameters stored with the hash and upgraded on sign-in. Measured verification time: 21.9 ms median on the development computer (Apple M4), not a production figure |
| Password rules | 15 to 256 characters (code points), Unicode NFC normalization, common-password list, must not contain the email address or name; no composition rules |
| Unknown accounts | Sign-in performs the same Argon2id work for unknown addresses; registration and recovery answer identically whether or not the address exists |
| Staff second factor | TOTP (RFC 6238, SHA-1, 6 digits, 30 seconds, ±1 step). Secrets are encrypted with AES-256-GCM under `APP_DATA_KEY`, which is not stored in the database. A time step is accepted once only. Ten recovery codes, stored as Argon2id hashes, each usable once. Policy `APP_STAFF_SECOND_FACTOR`: `SENSITIVE_PERMISSIONS` (default proposal) or `ALL_STAFF`; production refuses to start without an explicit value |
| QR code | Drawn in the browser from the provisioning URI (`qrcode-generator`, no network request). The secret and URI are never logged |
| One-time tokens | 256-bit random, sent only in the URL fragment (`#token=`), stored as an HMAC-SHA-256 under `APP_LOOKUP_KEY`; single use; recovery links valid 30 minutes |
| Abuse limits (database-backed, shared by all instances) | 5 consecutive failures per account: delay of 1 minute, doubling to 15 minutes, never a permanent lock (sign-in, staff sign-in, second factor); per network address: 20 failed sign-ins per 10 minutes, 10 registrations per hour, 10 recovery requests per hour, 20 credential-setup attempts per 10 minutes; per account: 3 recovery requests per hour. Subjects are stored only as keyed hashes. Answers carry `RATE_LIMITED` and `retryAfterSeconds`. Each block that begins is recorded as a `REQUEST_THROTTLE_BLOCKED` audit event with the scope, end time, and a hash prefix, never the address (NFR-SEC-005; added in Task 14.1) |

**Limitation:** in local development, browser requests reach the backend through the Next.js rewrite, so every browser appears with the same network address and the per-address limits apply to all of them together. Production routes `/api/v1/**` from the load balancer (`server.forward-headers-strategy=native`).

### 15.4 Authorization, Approval, and Audit

- Every administrative operation is checked in the service layer (`@PreAuthorize` and an explicit check), independently of the dashboard, which only hides what the staff member cannot use.
- Granting a role, widening a role's permissions, and resetting a second factor are approval requests (`ACCESS_GRANT`, `STAFF_MFA_RESET`). The proposal is stored with a SHA-256 hash of its canonical JSON and is re-checked before execution (`PROPOSAL_INTEGRITY_FAILED`); a proposal whose preconditions changed is refused (`APPROVAL_STALE`). The requester cannot approve (`SELF_APPROVAL_NOT_ALLOWED`), the approver cannot execute (`APPROVER_CANNOT_EXECUTE`), nobody can execute a change to their own access, and the last active holder of `ACCESS_APPROVE` or `STAFF_MANAGE` cannot lose it (`LAST_PRIVILEGED_ACCESS`).
- Removing access applies at once, without approval, and ends the affected sessions' permissions on their next request.
- Audit records are appended only: the runtime database role has no `UPDATE` or `DELETE` on `audit_record`, and each record carries a SHA-256 hash chained to the previous one under an advisory lock; a scheduled job verifies the chain. This detects changes made through the application role. **It is not tamper-proof against a database administrator**, who can rewrite the table and the chain together. A reviewer does not see records of their own actions.
- Sensitive values (passwords, codes, tokens, secrets) are redacted before a record is written. No retention period is implemented, because none is approved.

### 15.5 Browser Pages

| Item | Implemented |
|---|---|
| Content Security Policy | Set by each Next.js application's proxy on every page: a new nonce per request, `script-src 'nonce-…' 'strict-dynamic'`, `object-src 'none'`, `base-uri 'self'`, `frame-src 'none'`, `frame-ancestors 'none'`, `form-action 'self'`, `connect-src 'self'`; `upgrade-insecure-requests` over HTTPS. Development adds `'unsafe-eval'` and WebSocket connections for hot reload; production builds never contain them. Strict-Transport-Security is added only when the page is served over HTTPS |
| Limitations | `style-src-attr 'unsafe-inline'` is allowed because React and Next.js set inline `style` attributes; style elements use the nonce. Pages are rendered per request (no static generation), because a nonce cannot be part of a static page. The root not-found page of the storefront is static and is served without a nonce-bearing script |
| Other headers | `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy: same-origin`, `Permissions-Policy`, and `Cross-Origin-Opener-Policy: same-origin`; dashboard pages also `X-Robots-Tag: noindex` |
| Browser storage | No credential, token, or session identifier is written to `localStorage` or `sessionStorage` (enforced by a lint rule and checked by the end-to-end tests). Recovery codes and setup links are shown once and kept only in component memory |

### 15.6 Configuration Required in Production

`APP_DB_URL`, `APP_DB_USER`, `APP_DB_PASSWORD`, `APP_DATA_KEY`, `APP_LOOKUP_KEY` (32 random bytes each, Base64, from the secrets manager), `APP_ALLOWED_ORIGINS` (https only), `APP_STORE_BASE_URL`, `APP_ADMIN_BASE_URL` (https only), and `APP_STAFF_SECOND_FACTOR`. The production profile refuses to start when one is missing, when a development profile is active, when cookies are not `Secure`, or when API documentation is enabled. Missing settings, development profiles, and schema migration outside the `migrate` task are refused when the environment is prepared, before any bean (and so before Flyway) is created (Task 14.1). No production notification channel is configured (no provider is approved): messages stay in the outbox and are never sent through a development adapter.

## 15A. Milestone 2 Backend Implementation Notes (Task 15A)

### 15A.1 Product Images (Section 10)

| Control | Implemented |
|---|---|
| Type | The first bytes decide the format (JPEG `FF D8 FF`, PNG signature, `RIFF…WEBP`); the declared type and file name are ignored. Then the image is decoded completely (subsampled so memory stays bounded); anything that fails is refused with 415 `UNSUPPORTED_IMAGE`. SVG, HTML, GIF, and polyglot files are refused. WebP decoding uses TwelveMonkeys `imageio-webp` 3.12.0 (BSD-3) |
| Size | 10 MB per image (TGT-29, proposed; 413). The 1 MiB body limit is raised to 11 MiB only for multipart `POST /api/v1/admin/products/{id}/media`; multipart parsing is lazy, so other paths never parse parts |
| Dimensions | Read from the header before decoding: at most 10,000 pixels a side and 40 megapixels (proposed technical values; 422 `IMAGE_TOO_LARGE`) |
| Keys | `products/{productId}/{random id}.{jpg|png|webp}`, generated by the server and checked against that pattern; the local adapter also checks that the resolved path stays inside its root (path traversal). Existing objects are never overwritten |
| Consistency | The object is stored before its row; a rolled-back transaction deletes it; a scheduled clean-up deletes objects without a row after 24 hours (proposed) |
| Delivery | Staff preview (`CATALOG_MANAGE`) and EP-MED-04 answer with the verified type, `X-Content-Type-Options: nosniff`, `Content-Security-Policy: default-src 'none'; sandbox`, and inline disposition. EP-MED-04 serves only images of published products; it is open in the application security chain and **must not be routed from the internet** by the load balancer |
| Storage adapters | `app.media.storage=filesystem` (local and test only; the production start-up check refuses it). With no storage configured, uploads answer 503 `STORAGE_NOT_CONFIGURED`. The S3 adapter is built with deployment (deferred) |
| Audit | `MEDIA_UPLOADED`, `MEDIA_UPDATED`, `MEDIA_REMOVED` |

### 15A.2 Catalog and Inventory Authorization

Every service method carries its permission (`@PreAuthorize`), as in Milestone 1: `CATALOG_MANAGE` (categories, products, options, SKUs, media), `PRICE_CHANGE` (prices, including a price given when a SKU is created), `INVENTORY_VIEW`, `INVENTORY_RECEIVE`, `INVENTORY_COUNT`, `ADJUSTMENT_REQUEST`, `TRANSFER_REQUEST` or `TRANSFER_RECORD`, `SALES_HOLD_MANAGE` (granted to the Inventory Manager role, BA-A05), and `SETTINGS_MANAGE` for the location. Adjustments are approved with `ADJUSTMENT_APPROVE` and executed with `ADJUSTMENT_EXECUTE` through the approval engine (Section 7), so self-approval and approver execution are refused there and by the database. Denials are audited as in Milestone 1.

### 15A.3 Data Integrity

`inventory_movement` and `sku_price_change` are append-only for the runtime role; `inventory_movement` also refuses changes by trigger. Quantities cannot become negative and reserved stock cannot exceed sellable stock (constraints and checks under row locks). Every catalog and inventory change is audited with previous and new values; SKU code corrections keep the old code.

### 15A.4 Public Catalog Exposure

Public endpoints show only published products, active and visible categories, and active priced SKUs; they never contain SKU codes, quantities, versions, staff identifiers, or storage keys. Public responses are cacheable only privately (`Cache-Control: private`), because an anonymous response can carry the CSRF cookie. Search input is bound as parameters; `LIKE` patterns are escaped.

## 15B. Cart, Checkout, and Order Implementation Notes (Task 16A)

### 15B.1 Store Routes

The store security chain now admits visitors to `/api/v1/store/cart`, `/api/v1/store/cart/**`, `/api/v1/store/checkout/**`, and `POST /api/v1/store/orders`. Reading orders (`GET /api/v1/store/orders`, `/api/v1/store/orders/**`) needs the customer authority. Every other store path is still denied. CSRF and Origin checks apply to all unsafe requests as in Milestone 1.

### 15B.2 Guest Cart Token

| Aspect | Implemented |
|---|---|
| Token | 32 random bytes (`SecureTokens.urlToken`), issued only when a guest first adds an item |
| Cookie | `__Host-sf_cart` (with `app.security.cookie-secure`; `sf_cart` on plain HTTP locally); `HttpOnly`, `Secure`, `SameSite=Lax`, `Path=/`, `Max-Age` 30 days, refreshed on each change |
| Storage | Only `HMAC-SHA-256(lookup key, "cart", token)` is stored (`cart.guest_token_hmac`); a database copy cannot be used as a cookie |
| Unknown or forged token | Treated as no cart; a new random token is issued on the next addition (no fixation) |
| Sign-in | The guest cart is merged into the account cart and the cookie is cleared |

### 15B.3 Object-Level Access

- The cart is always found from the session or cookie. `cartId` in a placement must equal the caller's own cart, otherwise 404.
- Cart lines, saved addresses, and orders of other owners answer 404, the same as missing ones.
- A saved address can be used at checkout only by its owner.
- Staff order endpoints check `ORDER_VIEW` or `ORDER_MANAGE` on the service method. Configuration checks `SETTINGS_MANAGE`; the reservation list checks `INVENTORY_VIEW`.

### 15B.4 Price and Total Integrity

- Prices, delivery charge, and totals come only from the catalog and configuration.
- The client's `expectedTotal` is compared exactly and never used. A mismatch answers 422 `PRICE_CHANGED` with the recalculated quote (FR-CHK-015).
- Unknown request fields are refused (400), so a client cannot send a price, discount, or fee.
- The database checks that line totals and order totals add up and that the currency is USD.

### 15B.5 Abuse Limits

Counted in PostgreSQL (`request_throttle`), shared by all instances:

- Order placement: 20 per 10 minutes per source.
- Cart changes: 300 per 10 minutes per source.

These are proposed technical values, not owner decisions. Excess requests answer 429 with `Retry-After`.

### 15B.6 Personal Data

- Contact name and phone, and the delivery address, are stored on the order as snapshots. They are shown only to the owning customer and to staff with `ORDER_VIEW`.
- Audit records of placement and confirmation carry the reference, states, method, line count, and total, never contact details.
- Message payloads carry the reference and amounts only.
- Order and cart responses are `Cache-Control: no-store`.

### 15B.7 Integrity and Retry

- The runtime role cannot update or delete order lines, address snapshots, or history, and cannot delete orders, payment records, or reservations.
- A trigger keeps reservations from leaving a final state and from being deleted.
- Lock timeouts, deadlocks, and serialization failures answer 503 `TRY_AGAIN` with no partial effect.

## 15C. Fulfillment and Pickup Implementation Notes (Task 17A)

Details: [TASK_17A_BACKEND_IMPLEMENTATION_REPORT.md](../08-development/TASK_17A_BACKEND_IMPLEMENTATION_REPORT.md) Sections 9 and 17.

**Pickup codes (Section 8, ADR-009):**

- 8 digits from `SecureRandom`, stored as AES-256-GCM ciphertext (associated data `pickup-code:<fulfillmentId>`, data key version) and an HMAC-SHA-256 lookup value.
- Never in staff views, audit records, message payloads, messages or logs.
- Shown only to the owning customer, `no-store`.

**Guessing limits (proposed TGT-20, technical values):**

- 5 failed verifications per order flag it, raise an order exception, and refuse even the right code until a manager clears the flag with a reason.
- 10 failures per staff member in 10 minutes give 429 (throttle `PICKUP_CODE_STAFF`).
- Refusals are returned after the transaction commits, so failures always count.

**Handover:**

- Verification issues a 10-minute token bound to the verifying staff member. Only its HMAC is stored.
- Collection requires the token, payment PAID and the collector's name.
- The code is single use.

**Second factor:** Order Manager now holds PAYMENT_RECORD (sensitive since Milestone 1), so it needs the second factor.

**Personal data:**

- Collector names, delivery party names and phones are not audited.
- Every fulfillment response is `no-store`.

**Object-level access:** another customer's pickup code gives 404.

## 15D. After-Sales and Support Implementation Notes (Task 18A)

Details: [TASK_18A_BACKEND_IMPLEMENTATION_REPORT.md](../08-development/TASK_18A_BACKEND_IMPLEMENTATION_REPORT.md) Sections 6 and 17.

**Permissions (no broad grant):**

| Operation | Permission | Holder |
|---|---|---|
| Decide cancellation, staff cancellation | CANCELLATION_DECIDE | Order Manager |
| Decide return | RETURN_DECIDE (granted in Task 18A, owner decision) | Order Manager |
| Receive and inspect returned goods | INVENTORY_INSPECT | Inventory Manager |
| Expected and returned goods lists | INVENTORY_VIEW | Inventory Manager |
| Requests on a customer's behalf; inquiries | SUPPORT_HANDLE | Customer Support |
| Read after-sales records | ORDER_VIEW | Order Manager, Customer Support |

Business Owner and Administrator received nothing (tests assert 403); F-16A-05 stays open.

**Customer endpoints:** customer session, CSRF and origin checks; another customer's order answers 404; guests are refused until UBD-25 is decided.

**Contact form:** public, but `Idempotency-Key` is required and the throttle INQUIRY_SOURCE allows 10 submissions per network address per hour (engineering value). The response reveals no identifier. A typed order reference is stored as text and never linked or disclosed automatically.

**Personal data:**

- Customer reasons, inquiry messages, sender name and contact, and notes are never copied into audit records, outbox payloads or logs (tested; smoke log checked).
- ORDER_CANCELLED payloads hold the reference and the staff reason only.
- Return lines, inquiry notes and decided records cannot be changed or deleted by the application role. Inquiries keep DELETE for a future retention purge (UBD-29).

## 15E. Reporting, Export, and Notification Administration Notes (Task 19A)

Details: [TASK_19A_BACKEND_IMPLEMENTATION_REPORT.md](../08-development/TASK_19A_BACKEND_IMPLEMENTATION_REPORT.md) Sections 5 and 15.

**Permissions (no broad grant):**

| Operation | Permission | Holder | Provenance |
|---|---|---|---|
| Overview, operational reports (ORDERS to SUPPORT) | REPORT_OPERATIONS | Business Owner, Inventory Manager, Order Manager | Holders: design default (Section 6.2, BA-003). Placement of the added product, category and support reports under this permission: owner decision of 2026-12-08 (Task 19A) |
| Performance, customer aggregates (CUSTOMERS) | REPORT_PERFORMANCE | Business Owner | Holder: design default (Section 6.2). Placement of customer aggregates: owner decision of 2026-12-08 (Task 19A) |
| Sales (operational figures) | REPORT_SALES (sensitive; newly granted) | Business Owner, Accountant | Owner decision of 2026-12-08 (Task 19A): operational, non-accounting figures only; UBD-59 stays open |
| CSV export | REPORT_EXPORT (new, sensitive) and the report's own permission | Business Owner | Owner decision of 2026-12-08 (Task 19A) |
| Notification log, detail, statistics, resend | SUPPORT_HANDLE | Customer Support | Design default (Section 6.2) |
| Alerts | Each alert needs the permission to act on it | Any staff | Design (EP-RPT-05) |

*Correction in v1.7 (Task 20A, finding F-20A-08 (d)):* version 1.6 labelled every row of this table as an owner decision. Only the REPORT_SALES grant, REPORT_EXPORT, and the placement of the additional report codes were owner decisions (TASK_19A Section 4). The other holders are the BA-003 proposed mapping.

**Second factor:**

- The Accountant now holds a sensitive permission (REPORT_SALES), so Accountant holders must enroll the second factor (NFR-SEC-008).
- REPORT_SALES is no longer listed as "not yet assignable".

**Data exposure:**

- Reports are aggregates read through `report_*` views. The views contain no email addresses, phone numbers, addresses, names of people, free-text reasons, notes, pickup codes or tokens.
- The customer report gives counts only.
- Product line values appear only with REPORT_SALES.
- The notification log masks the destination (first character and domain), returns no payload except the order reference, never returns a secret, and leaves out staff account messages.
- Attempt history stores only an upper-case failure category.

**Injection and abuse:**

- Report SQL is fixed text. Request values (dates, grouping unit, zone) are bound parameters; the grouping unit comes from an enum; sort fields come from an allowlist.
- Report codes, states and event types are validated.
- Periods are limited to 366 days.
- Each report runs in a read-only transaction with a statement timeout (503 `REPORT_TIMEOUT`).
- Exports are limited to 50,000 rows (422 beyond, never silently cut short), protected against spreadsheet formula injection, and audited (`REPORT_EXPORTED`).
- Resends are bounded (5), audited (`NOTIFICATION_RESENT`), and refused for messages whose one-time secret was erased.

**Read-only guarantee:** reporting runs in read-only transactions, and the application role cannot write through the views (grants revoked; tested in `DatabaseUpgradeIT`).

## 15F. Backend Acceptance Security Changes (Task 20A)

Baseline: commit `1650636` (Task 19A); the Task 20A changes are uncommitted in the working tree. The current role-permission state is in [BACKEND_ROLE_PERMISSION_MATRIX.md](../08-development/BACKEND_ROLE_PERMISSION_MATRIX.md). All numbers below that are not owner decisions are engineering values.

### 15F.1 Security Review Findings

| ID | Severity | Status | Change | Test |
|---|---|---|---|---|
| SR-01 | High | Fixed (owner decision of 2026-12-08) | For staff accounts holding any sensitive permission, issuing a setup link (`POST /staff/{id}/credential-setups`), changing the sign-in email (`PATCH /staff/{id}`) and reactivation (`POST /staff/{id}/reactivation`) become ACCESS_GRANT approval requests (proposal kinds `STAFF_CREDENTIAL_SETUP`, `STAFF_EMAIL_CHANGE`, `STAFF_REACTIVATION`), answered 202. Business Owner (`ACCESS_APPROVE`) approves; Administrator (`STAFF_MANAGE`) executes. Accounts without sensitive permissions keep the direct path (201/200). Details in 15F.2 | `ApprovalIT.sensitiveAccountTakeoverPathsNeedIndependentApproval` |
| SR-02 | Medium | Fixed | An approver holding a role cannot approve its widening (403); execution is refused (409) if the approver gained the role after deciding. Details in 15F.3 | `ApprovalIT.nobodyApprovesTheWideningOfARoleTheyHold` |
| SR-03 | Medium | Fixed | Race between throttle check, verification and failure recording. Details in 15F.4 | `CustomerIdentityIT.concurrentWrongPasswordsCannotExceedTheAccountLimit` |
| SR-04 | Medium | Fixed | Argon2id hashing bounded. Details in 15F.5 | `PasswordHashingTest.concurrentHashingIsBoundedAndAnsweredWithTryAgainWhenFull` |
| SR-05 | Medium | Fixed | ACCESS_DENIED audit records capped. Details in 15F.6 | `AuditIT.refusedRequestsAreAuditedWithinABoundPerPrincipal` |
| SR-06 | Low | Open (documented) | The internal media endpoint (`/api/v1/internal/...`) is reachable if the application port is exposed. It serves only images of published products; EXIF metadata is not stripped. Mitigation: the reverse proxy must not route `/api/v1/internal`, and the application port stays private | — |
| SR-07 | Low | Open, accepted for now | Targeted account lockout: anyone who knows an email address can keep its sign-in delayed (5 failures, then 1 to 15 minute delays). Inherent in per-account throttling | — |
| SR-08 | Low | Fixed | The current-password check of a password change (customer and staff) uses the sign-in account limit (`begin`/`succeeded`) | Covered by identity integration tests; no dedicated test |
| SR-09 | Info | Fixed | The guest inquiry idempotency scope stores a keyed hash of the client address, not the raw address | `SupportIT` (regression) |
| SR-10 | Info | Open (documented) | The CSRF cookies `XSRF-TOKEN` and `ADM-XSRF-TOKEN` have no `__Host-` prefix (the session cookies have it when secure) | — |

Minor API observations, not fixed: the public `storefront-settings` response is cacheable and also sets a CSRF cookie; localized responses carry no `Content-Language` header; an inquiry receipt replay has no `Idempotent-Replayed` header.

### 15F.2 Account Changes Through Approval (SR-01)

- The proposal is bound to the staff account's version. Any later change to the account (another email change, a deactivation, a reactivation) makes it stale (409 `APPROVAL_STALE`). A name change sent in the same `PATCH` applies at once, and the proposal is bound to the version after it.
- Nobody approves or executes a change to their own account (403 `SELF_APPROVAL_NOT_ALLOWED`). A staff member cannot change their own sign-in email.
- The setup link is returned once, in the execution result key `setupToken`. It is redacted in the audit record, and `POST /approvals/{id}/execution` answers with `Cache-Control: no-store`.
- Section 15.4 listed role grants, role widening and second-factor resets as approval requests. These three account changes are now added for sensitive accounts.

### 15F.3 Approver Checks (SR-02)

- New SPI default method `ApprovedOperationExecutor.checkApprover(approver, subjectType, subjectId, operation)`. `ApprovalService.decide` calls it before an approval is recorded; the default accepts every approver. A refusal is audited as a failed decision.
- `AccessGrantExecutor` refuses an approver who holds the role being widened, and an approver who is the subject of a role grant or account change.
- At execution, a role widening is refused (409 `SELF_APPROVAL_NOT_ALLOWED`) if the approver holds the role by then.

### 15F.4 Throttle Reservation (SR-03)

- New `Throttle.begin` reserves one attempt atomically under a row lock **before** verification. It refuses with 429 while the subject is blocked; otherwise it counts the attempt as a failure at once. A verified attempt calls `succeeded()`, which gives the attempt back (window counters) or clears the counter (consecutive counters).
- Applied to customer and staff sign-in, staff TOTP verification, enrolment and recovery-code regeneration, customer recovery completion, staff credential setup, and (SR-08) the current-password check of password changes.
- Proof: the new test fails on the old code (more than 5 of 12 concurrent wrong passwords were verified) and passes with the fix.
- Trade-off: attempts in flight from one source count toward the source window (20 per 10 minutes) until they finish. In the Task 20A load test, 42 of 2,949 burst sign-ins from one address received 429.

### 15F.5 Bounded Password Hashing (SR-04)

Argon2id hashing runs behind a fair semaphore: at most `max(2, number of processors)` concurrent hashes. A request waits at most 10 seconds for a slot, then receives 503 `TRY_AGAIN` with `Retry-After: 5`. This keeps a burst of sign-ins or registrations from exhausting memory (each hash uses 19 MiB). Engineering values.

### 15F.6 ACCESS_DENIED Audit Cap (SR-05)

At most 10 ACCESS_DENIED audit records per principal per 10 minutes, counted per instance. The excess is summarized by one log warning. Every request is still refused; only the audit volume is bounded. Engineering values.

### 15F.7 Permission Assignability

Owner decision of 2026-12-08 (Task 20A): `RETURN_DECIDE`, `SALES_HOLD_MANAGE` and `PAYMENT_RECORD` are now assignable through the approved role workflow (ACCESS_GRANT). This closes F-19A-01 and F-20A-01. `TRANSFER_APPROVE` stays not assignable and is marked reserved, because UBD-61 decided that transfers need no approval. Still not assignable: `TRANSFER_APPROVE`, `OVERSIGHT_CONFIGURE` (BA-A02), `PAYMENT_VIEW`, `REFUND_REQUEST`, `REFUND_APPROVE`, `REFUND_EXECUTE` (UBD-44), `FINANCE_RECONCILE` (UBD-46). No role received a new permission. Test: `StaffAdministrationIT.permissionsAwaitingABusinessDecisionAreShownAsNotAssignable`.

### 15F.8 Production Fail-Safe Additions

`ProductionSafetyCheck` now also refuses to start when:

| Gap | Refused condition |
|---|---|
| G-02 | `app.media.storage` has an unknown value. Only empty or `filesystem` are known, and `filesystem` is already refused in production |
| G-06 | `app.crypto.data-key` equals `app.crypto.lookup-key` |
| G-09 | The runtime datasource user equals `spring.flyway.user` outside the `migrate` task |

Test: `ProductionSafetyCheckTest.refusesUnknownStorageSharedKeysAndTheMigrationRoleAtRuntime`.

Owner decision of 2026-12-08 (Task 20A): the S3 object-storage adapter is a dependency of the deployment task and was not built. Until it exists, a production-profile deployment (staging included) cannot upload images, so it cannot publish products.

Still to be handled by deployment configuration: G-04 (`sslmode=verify-full` in `APP_DB_URL`), G-05 (`server.tomcat.remoteip.internal-proxies` set to the load balancer or proxy range), G-03 and SR-06 (block `/api/v1/internal` at the proxy), G-01 (no production email sender, UBD-25).

### 15F.9 Scheduled Integrity Checks Across Instances

The daily audit-chain verification and inventory-ledger check now use `ScheduledJobs.runOnce`: one conditional claim per 30-minute gap. Several instances at the same tick run the job once, so they do not record duplicate audits or findings (F-19A-03). Test: `ScheduledJobsIT.aSingleInstanceJobRunsOncePerTickAcrossInstances`.

### 15F.10 Supply Chain and Container

- The runtime stage of `infrastructure/docker/backend.Dockerfile` now runs `apk upgrade --no-cache`. OSV found 18 Alpine advisories (OpenSSL, GnuTLS, zlib, BusyBox, libfontenc) in `eclipse-temurin:21.0.13_9-jre-alpine-3.24`; after the fix, the rebuilt image had 0.
- OSV: 188 Maven packages, 0 known advisories (query date 2026-12-08).
- Git history: no committed secrets found; `.env` and `var/` are ignored.
- Container: non-root user (uid 10001), Docker `HEALTHCHECK` (liveness).

### 15F.11 Runtime Verification (production profile, local container)

- Start-up without the required settings fails and lists every missing setting.
- `health` and readiness answer 200. `info`, `env`, `metrics`, `prometheus`, API documentation and Swagger answer 401.
- API response headers: `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy: no-referrer`, `Content-Security-Policy: default-src 'none'`. The XSRF cookie is `Secure` and `SameSite=Lax`.
- The HTTP acceptance run (124 of 124 checks) covered BOLA, CSRF, the Origin check, sign-out, the session limits before the second factor, mass assignment, page bounds, sort allowlists, path traversal, malformed JSON, the 413 body limit, enumeration resistance, the CSV formula guard, and throttling.

No dynamic scan (Section 14), ASVS review or independent penetration test is recorded. AC-LCH-007 remains open.

### 15F.12 Differences Between Earlier Sections and the Code

Recorded here; the earlier sections are not rewritten:

- **Section 6.2:** several "Proposed initial roles" are no longer the seeded state. See [BACKEND_ROLE_PERMISSION_MATRIX.md](../08-development/BACKEND_ROLE_PERMISSION_MATRIX.md) Section 2.
- **Section 7:**
  - The ALLOCATION_TRANSFER status reads "Conditional … refused until it is set". UBD-61 was decided (owner decision of 2026-12-08, Task 15A): the policy row has `requires_approval = false`, and transfers are recorded directly.
  - No `approval_policy` row exists for APPROVAL_POLICY_CHANGE, IMPORT_APPLY or REFUND.
- **Section 3.6:** the setting is named `security.staff-mfa.required`. The implemented setting is `APP_STAFF_SECOND_FACTOR` (Section 15.3).
- **Section 11 (Actuator):** "`health` and `info` exposed publicly; metrics on a separate management port". As implemented, the actuator is on the application port, only health is public, and `info` answers 401 (BACKEND_CONFIGURATION_INVENTORY G-07).
- **Document Control:** version 1.6 left the version field at 1.4. Corrected in v1.7.

## 15G. Deployment Preparation Security (AWS-01)

Nothing was provisioned on AWS. Every statement below is verified locally (tests, the production image, the Nginx template, emulators) unless marked otherwise. Guide: [AWS_MANUAL_DEPLOYMENT_GUIDE.md](../09-deployment/AWS_MANUAL_DEPLOYMENT_GUIDE.md); report: [AWS_01_BACKEND_DEPLOYMENT_PREPARATION_REPORT.md](../08-development/AWS_01_BACKEND_DEPLOYMENT_PREPARATION_REPORT.md).

### 15G.1 Object Storage (S3)

| Control | Design | Evidence |
|---|---|---|
| Credentials | Default provider chain; on EC2 the instance profile through IMDSv2 (required, hop limit 2). No access keys in files or environment. Fixed test credentials only for the emulator, refused in production | `ProductionSafetyCheckTest.requiresS3StorageWithoutEmulatorSettings` |
| Least privilege | Role policy: `s3:PutObject`, `GetObject`, `DeleteObject` on `<bucket>/media/products/*`; `s3:ListBucket` only with prefix `media/products/` | `infrastructure/aws/iam/ec2-backend-media-policy.json` |
| Bucket | Private, Block Public Access, SSE-S3, versioning, `aws:SecureTransport` deny | `iam/s3-bucket-policy.json`; guide Section 7 (applied in AWS-05, not verified) |
| Keys | Server generated, validated against the key pattern before every call; client file names never used; clean-up limited to the prefix and the pattern | `S3MediaIT` (invalid key refused; orphan clean-up leaves foreign objects) |
| Failures | 503 `STORAGE_UNAVAILABLE` without internal detail; logs name operation, status and error code only | `S3MediaIT.storeFailuresAnswerServiceUnavailable` |
| Exposure | Images reach the storefront only through the internal media endpoint on the private network; the edge returns 404 for `/api/v1/internal/` (SR-06, F-15A-03 mitigated). EXIF metadata still not stripped | Local Nginx run |

### 15G.2 Email (Amazon SES SMTP)

- TLS required: STARTTLS with `starttls.required=true` on 587, or `smtps` on 465; server identity checked. Production refuses plain SMTP, a missing transport choice, and SMTP without host, credentials or sender.
- The SES SMTP password is a secret (root-only env file in Profile A; Secrets Manager in Profile B). It belongs to the dedicated IAM user that the SES console creates with only the SES send permission (guide Section 10.1).
- Pickup codes and other secrets are still not sent by email; recovery and setup links are sent as before (single use, hashed lookup).

### 15G.3 Edge and Proxy Trust (Profile A)

- Nginx terminates TLS (1.2 and 1.3), redirects HTTP to HTTPS, and proxies only `/api/` plus the liveness and readiness probes; every other actuator path, the API documentation and `/api/v1/internal/` answer 404. Port 8080 is not published.
- Nginx overwrites `X-Forwarded-For` with the client address and sets `X-Forwarded-Proto`. Tomcat trusts forwarded headers only from Nginx's fixed address (`SERVER_TOMCAT_REMOTEIP_INTERNALPROXIES=172\.30\.0\.10`), so per-source limits see the real client (G-05 resolved for Profile A). Verified: with a non-matching value the request is not treated as HTTPS.
- Security headers come from the application only (Nginx adds none, so no duplicate headers); HSTS is sent on HTTPS requests.
- The container runs as uid 10001 with a read-only root file system, all capabilities dropped and `no-new-privileges`.

### 15G.4 Database

- `sslmode=verify-full` with the RDS CA bundle mounted read-only; `rds.force_ssl=1` on the server (AWS-04). Not refused at start-up (AWS01-04).
- Roles unchanged: `commerce_owner` (migration only, password typed at run time and not stored on the instance) and `commerce_app` (runtime, no DDL). The provisioning script runs as the RDS master, which is not a superuser.

### 15G.5 Unchanged Controls

CSRF, the credentialed CORS allow-list (no wildcard), session and cookie settings, second-factor policy, approval rules and authentication architecture are unchanged. The security regression suite ran in the full `verify` (422 tests, 0 failures).

### 15G.6 Dependency and Secret Scans (2026-12-08)

OSV: 167 runtime Maven packages (30 AWS SDK modules), 0 advisories; Alpine 3.24 runtime packages, 0 advisories. gitleaks: no finding in files that would be committed (findings only in ignored files: local `.env`, frontend `node_modules`).

## 15H. Restricted API Documentation (AWS-07.1)

Optional Swagger UI and OpenAPI on a deployed server for named developers, for a limited testing period. **Off by default**; the only opt-in is `APP_API_DOCS_MODE=restricted` (`app.api-docs.mode`), which switches springdoc on (`RestrictedApiDocumentation`; never in the `migrate` or `bootstrap` tasks). Open documentation (the local profile's mode) remains refused in production.

| Control | Implementation |
|---|---|
| Network allowlist, edge | Nginx `snippets/api-docs-restricted.conf`: `allow` lines from a server-only file, then `deny all` (403). Address = TCP peer; client `X-Forwarded-For` replaced. Default snippet `api-docs-disabled.conf` answers 404 |
| Network allowlist, backend | `DocumentationAccess.NetworkFilter` (first filter of the documentation chain, 403 `FORBIDDEN` before any credential prompt) against `APP_API_DOCS_ALLOWED_CIDRS`, on `getRemoteAddr()`; Tomcat replaces that with the forwarded address only for requests from the pinned Nginx address (Section 15G, PRX-2). Literal parsing only, never DNS |
| Allowlist validation | `ApiDocsAccess`: explicit prefix length required; `/0`, IPv4 broader than `/16`, IPv6 broader than `/48`, malformed entries refused; in production also private, loopback, link-local, unique-local and shared (100.64/10) networks, which would match the Docker network or other infrastructure rather than a developer |
| Dedicated authentication | HTTP Basic **on the documentation chain only**, against one documentation user (`APP_API_DOCS_USERNAME`, `APP_API_DOCS_PASSWORD` ≥ 32 characters, run-time only, never committed). Constant-time comparison of SHA-256 digests. 401 problem with a `Basic` challenge. Failures logged (WARN, no address, no credentials) |
| Isolation from business APIs | The documentation authentication holds only the authority `API_DOCUMENTATION`, lives in a request attribute (stateless, no session), and the store, admin and application chains have no HTTP Basic: an `Authorization: Basic` header there is ignored (401 `UNAUTHENTICATED`) |
| Read-only, scope | `GET` only on `/v3/api-docs`, `/v3/api-docs/**` (groups, `swagger-config`), `/v3/api-docs.yaml`, `/swagger-ui.html`, `/swagger-ui/**`; other methods 403. Internal endpoints excluded from every document (`springdoc.paths-to-exclude`) |
| Content Security Policy | Unchanged documentation policy for these paths; the API keeps `default-src 'none'` |
| "Try it out" | Same-origin (`servers: [/]`). Uses the application's own session cookies and CSRF tokens: the Swagger UI interceptor sends `ADM-XSRF-TOKEN` for `/api/v1/admin/**` and `XSRF-TOKEN` otherwise. `APP_API_DOCS_ORIGIN` (https in production) is added to the origin check only while restricted mode is on. Staff second factor, approvals, throttles, permissions and audit apply unchanged |
| Start-up refusal | `ProductionSafetyCheck`: restricted mode with any invalid setting, or documentation enabled without restricted mode. Every other production rule unchanged |

Residual risks: the documentation reveals the full API surface to allowed developers (accepted for the testing period); HTTP Basic has no lockout (mitigated by the two allowlists and a 32+ character random password); allowed developers' actions are real (use test accounts). Tests: `RestrictedDocumentationIT`, `ProductionSafetyCheckTest`, `ApiDocsAccessTest`, `DocumentationSecurityIT`, `SecurityBoundaryIT`. Operation: [AWS Manual Deployment Guide](../09-deployment/AWS_MANUAL_DEPLOYMENT_GUIDE.md) Section 9A. Not verified on AWS.

## 15I. Private-Tunnel API Documentation (AWS-07.2)

Permanent Swagger UI and OpenAPI for developers through AWS Systems Manager Session Manager port forwarding, independent of the developer's public address. Opt-in `APP_API_DOCS_MODE=private-tunnel`; `disabled` stays the default; there is no public mode. Restricted mode (15H) and its refusal of private networks are unchanged: `restricted` + `172.30.0.1/32` still stops start-up.

| Control | Implementation |
|---|---|
| No public reachability | Nginx private listener on 8443 published as `127.0.0.1:8443:8443`; the security group never opens 8443. The public listener keeps `api-docs-disabled.conf` (404) |
| Private listener | Only client `172.30.0.1` (the Compose network gateway, through which Docker forwards loopback connections); default server refuses unknown TLS server names; other `Host` values 421/444; internal and actuator paths 404; documentation `GET` only; `/api/` proxied for "Try it out" |
| Header integrity | Both listeners replace `X-Forwarded-For/Proto/Host/Port` and remove `Forwarded` and `X-Real-IP`. Tomcat honours them only from `172.30.0.10` (15G, PRX-2) |
| Backend channel check | `DocumentationAccess.NetworkFilter` with `ApiDocsAccess` in private-tunnel mode: the client address must be a listed tunnel client address **and** the request must be HTTPS on `APP_API_DOCS_TUNNEL_PORT` as reported by the pinned proxy; otherwise 403 before any credential prompt. The public listener reports 443, so a gateway address arriving there (for example IPv6 through Docker's userland proxy) is refused; a direct connection to `backend:8080` is plain HTTP on 8080 and refused |
| Validation (fail closed) | `ApiDocsAccess`: 1–4 single private host addresses (`/32`, `/128`; RFC 1918 or fc00::/7); networks, wildcards, malformed, public, loopback, link-local, unspecified and 100.64/10 refused; `allowed-cidrs` must be empty (and `tunnel-client-addresses` empty in restricted mode); tunnel port 1024–65535, not 8080; origin required, https, with the tunnel port. `ProductionSafetyCheck` additionally requires `forward-headers-strategy=native`, an explicit `internal-proxies` pattern that matches no loopback or private-range probe and no tunnel client address, no `trusted-proxies`, and a tunnel port different from `server.port` |
| Authentication and isolation | As 15H: dedicated documentation login on the documentation chain only, stateless, authority `API_DOCUMENTATION`, ignored by business chains |
| "Try it out" | Same-origin through `https://<api-host>:8443` (relative server URL and redirects); `APP_API_DOCS_ORIGIN` with the port joins the origin check while published. Sessions, CSRF, second factor, permissions, approvals, throttles and audit unchanged |

**Threat model.** `172.30.0.1` identifies the instance's own network namespace, not an IAM principal: any process or user on the instance can connect to `127.0.0.1:8443` (or to Nginx's container address) and appear as the gateway. Protection therefore depends on (1) the security group and loopback-only publication, (2) host access control (SSH keys, Session Manager shell permissions, who can run commands or containers on the instance), (3) network isolation and pinned proxy trust, (4) the IAM policy limiting `ssm:StartSession` with `AWS-StartPortForwardingSession` to authorized developers (`infrastructure/aws/iam/developer-ssm-port-forwarding-policy.json`), and (5) the documentation password. Residual risks: anyone with host access can reach the listener (documentation login still required); `AWS-StartPortForwardingSession` lets the caller choose any remote port (pin it with a custom document if needed); HTTP Basic has no lockout (32+ random characters); rate limits key tunnel users under one address. Tests: `PrivateTunnelDocumentationIT`, `PrivateTunnelForwardedHeadersIT`, `UntrustedProxyForwardedHeadersIT`, `ApiDocsAccessTest`, `ProductionSafetyCheckTest`. Operation: [AWS Manual Deployment Guide](../09-deployment/AWS_MANUAL_DEPLOYMENT_GUIDE.md) Section 9B. Not verified on AWS.

## 16. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-06 | Initial security architecture for Task 12. Not approved. |
| 1.1 | 2026-12-07 | Task 14: Section 15, Milestone 1 implementation notes (values, limitations, production configuration); Task 14.1: throttle security events, early refusal of unsafe production start-up. Not approved. |
| 1.2 | 2026-12-08 | Task 15A: Section 15A, product image controls as implemented, catalog and inventory authorization, data integrity, public catalog exposure. Not approved. |
| 1.3 | 2026-12-08 | Task 16A: Section 15B, store routes, guest cart token, object-level access, price integrity, abuse limits, personal data in orders. Not approved. |
| 1.4 | 2026-12-08 | Task 17A: Section 15C, pickup code storage and limits, staff-bound verification token, Order Manager second factor, personal data in fulfillment. Not approved. |
| 1.5 | 2026-12-08 | Task 18A: Section 15D, after-sales and support permissions, contact form throttle, personal data rules. Not approved. |
| 1.6 | 2026-12-08 | Task 19A: Section 15E, report and export permissions, Accountant second factor, data exposure in reports and the notification log, injection and abuse limits. Not approved. |
| 1.7 | 2026-12-08 | Task 20A: Section 15F (status of SR-01 to SR-10; account changes through approval; approver check; throttle reservation; bounded hashing; ACCESS_DENIED audit cap; permission assignability; production fail-safe additions; single-run integrity jobs; container patching and scans; runtime verification; differences between earlier sections and the code). Section 15E corrected: only the REPORT_SALES grant, REPORT_EXPORT and the report code placement were owner decisions (F-20A-08 (d)). Section 6.2 points to BACKEND_ROLE_PERMISSION_MATRIX.md. Document Control version field corrected (it read 1.4 after v1.6). Not approved. |
| 1.8 | 2026-12-08 | AWS-01: Section 15G (S3 credentials and least privilege, SES SMTP with required TLS, Nginx edge and proxy trust, database TLS, scans). Not approved. |
| 2.0 | 2026-12-15 | AWS-07.2: Section 15I (private-tunnel documentation through Session Manager: loopback-only private listener, backend channel check, fail-closed validation and proxy-trust requirements, threat model). Not approved. |
| 1.9 | 2026-12-08 | AWS-07.1: Section 15H (restricted Swagger UI and OpenAPI: two allowlists, dedicated documentation login on the documentation chain only, isolation from business APIs, CSRF in Swagger UI, start-up refusals). Not approved. |
