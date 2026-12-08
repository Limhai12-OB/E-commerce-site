# Backend–Frontend Integration Handoff

## Document Control

| Field | Value |
|---|---|
| Document ID | DEV-FE-HANDOFF |
| Title | Backend–Frontend Integration Handoff (Task 20A, backend acceptance) |
| Version | 1.1 |
| Date | 2026-12-08 |
| Status | Draft — Pending Project Owner Review |
| Audience | Storefront (`frontend/apps/storefront`) and dashboard (`frontend/apps/admin`) developers, `packages/api-client` maintainers |
| Source baseline | Commit `1650636` (Task 19A) plus the uncommitted Task 20A changes (SR-01 to SR-09, role lock decision) |
| Method | Read from code under `backend/src/main/java/app/commerce/**` and `backend/src/main/resources/**`. Where an earlier document and the code differ, this document follows the code and lists the difference in Section 18 |
| Related documents | [API Specification](../07-api/API_SPECIFICATION.md) (API-001, full contracts), [Backend API Inventory](BACKEND_API_INVENTORY.md) (endpoint-by-endpoint detail), [Role–Permission Matrix](BACKEND_ROLE_PERMISSION_MATRIX.md), [Task 19A report §6 Metric Catalogue](TASK_19A_BACKEND_IMPLEMENTATION_REPORT.md#6-metric-catalogue), [Reporting and Notifications](../04-system-architecture/REPORTING_AND_NOTIFICATIONS.md), earlier handoffs: [15A §12](TASK_15A_BACKEND_IMPLEMENTATION_REPORT.md#12-frontend-handoff-for-task-15b), [16A §16](TASK_16A_BACKEND_IMPLEMENTATION_REPORT.md#16-frontend-integration-requirements), [17A §20](TASK_17A_BACKEND_IMPLEMENTATION_REPORT.md#20-frontend-integration-requirements), [18A §20](TASK_18A_BACKEND_IMPLEMENTATION_REPORT.md#20-frontend-integration-requirements), [19A §21](TASK_19A_BACKEND_IMPLEMENTATION_REPORT.md#21-frontend-handoff) |

This document tells the frontend teams how to call the backend. It does not repeat request and response schemas: follow the links into API_SPECIFICATION (Sections 5 to 7G) and the earlier task handoffs, and use the generated OpenAPI document (local profile only: `/v3/api-docs`, groups `public`, `store`, `admin`). Row identifiers such as `S21` or `A95` refer to the tables of [BACKEND_API_INVENTORY.md](BACKEND_API_INVENTORY.md#2-inventory), which give the controller line, request and response type, and endpoint-specific error codes.

## 1. Base Paths, Hosts and Transport

| Prefix | Caller | Session cookie | CSRF cookie |
|---|---|---|---|
| `/api/v1/public/**` | Anyone (GET only) | — (storefront cookies are still read) | `XSRF-TOKEN` |
| `/api/v1/store/**` | Visitors, guests, signed-in customers | `sf_session` | `XSRF-TOKEN` |
| `/api/v1/admin/**` | Staff | `adm_session` | `ADM-XSRF-TOKEN` |
| `/api/v1/internal/media/{id}/original` | Storefront image optimizer only (private network) | — | — |

- **Same origin.** CORS is disabled (`SecurityConfiguration`), and every cookie is host-only with `Path=/`. The browser must reach the API on the same origin as the page: the storefront host serves `/api/v1/store` and `/api/v1/public`, the dashboard host serves `/api/v1/admin` (load-balancer or reverse-proxy path routing; Next.js rewrites locally). Send `credentials: 'include'` (or same-origin) on every call.
- **JSON** request and response bodies. Unknown request members are refused with 400 (`spring.jackson.deserialization.fail-on-unknown-properties: true`). PATCH endpoints accept `application/merge-patch+json` or `application/json`; the inquiry PATCH (A140) binds plain JSON.
- **Correlation.** Every response carries `X-Request-Id`. A client-supplied value is kept when it matches `[A-Za-z0-9._:-]{8,64}`; otherwise the server generates one. The same value appears as `correlationId` in problem responses. Show it in error dialogs so users can quote it.
- **Money** is `{ "amount": "12.50", "currency": "USD" }` with a decimal string; inputs follow [15A §12.1](TASK_15A_BACKEND_IMPLEMENTATION_REPORT.md#121-conventions). **Times** are ISO-8601 UTC instants; report dates are local dates in the reporting zone (Section 15).
- **Order references** are 10 characters from `0-9 A-H J K M N P-T V-Z`, shown as `XXXX-XXXX-XX`; paths accept either form ([16A §16](TASK_16A_BACKEND_IMPLEMENTATION_REPORT.md#16-frontend-integration-requirements)).
- **Security headers on API responses:** `Content-Security-Policy: default-src 'none'; frame-ancestors 'none'`, `X-Frame-Options: DENY`, `Referrer-Policy: no-referrer`, `X-Content-Type-Options: nosniff`, and HSTS when cookies are secure.

## 2. Public Storefront API Catalogue

Anonymous, GET only, no CSRF token. Full contracts: [API §6.4](../07-api/API_SPECIFICATION.md#64-catalog), [§6.5](../07-api/API_SPECIFICATION.md#65-inventory), [§7B](../07-api/API_SPECIFICATION.md#7b-milestone-2-backend-implementation-status-task-15a).

| Inv. | Endpoint | Purpose | Parameters | Caching |
|---|---|---|---|---|
| P1 | `GET /api/v1/public/categories` | Category tree, one language | `locale` | private, 5 min, `Vary: Accept-Language` |
| P2 | `GET /api/v1/public/products` | Product cards, paged | `locale`, `q`, `category`, `minPrice`, `maxPrice`, `attribute` (≤ 5, `name:value`), `sort`, `page`, `size` | private, 60 s |
| P3 | `GET /api/v1/public/products/{slug}` | Product page | `locale` | no-cache |
| P4 | `GET /api/v1/public/availability` | Availability per SKU | `skuIds` (≤ 50, comma-separated) | no-store |
| P5 | `GET /api/v1/public/storefront-settings` | `businessName`, `contactChannels`, `policyLinks` | — | public, 5 min (see Section 18, D-11) |

## 3. Customer API Catalogue (`/api/v1/store`)

"Visitor" means anonymous, guest or customer; "Customer" means a signed-in customer session (otherwise 401). The customer is always taken from the session; another customer's order, address or request answers 404. Every POST, PUT, PATCH and DELETE needs the CSRF header (Section 7).

| Group | Endpoints (inventory row) | Access | Key / If-Match | Contract |
|---|---|---|---|---|
| Session and authentication | `POST /auth/registrations` (S1, 202), `POST /auth/sessions` (S2, 204), `DELETE /auth/sessions/current` (S3, 204), `POST /auth/recovery-requests` (S4, 202), `POST /auth/recovery-completions` (S5, 204), `GET /session` (S6) | Visitor; S3 Customer | — | [API §5.1](../07-api/API_SPECIFICATION.md#51-customer-sign-in), [§6.1](../07-api/API_SPECIFICATION.md#61-authentication-and-session), Section 5 below |
| Account | `GET /account` (S7, ETag), `PATCH /account` (S8: `fullName`, `phone`, `preferredLocale` only), `POST /account/password` (S9) | Customer | S8 If-Match | [API §6.2](../07-api/API_SPECIFICATION.md#62-customer-accounts) |
| Addresses | `GET/POST /account/addresses` (S10, S11; ≤ 20), `PUT/DELETE /account/addresses/{id}` (S12, S13) | Customer | S12 If-Match | [API §7C](../07-api/API_SPECIFICATION.md#7c-cart-checkout-orders-and-reservations-backend-status-task-16a) |
| Cart | `GET /cart` (S14), `POST /cart/items` (S15), `PATCH/DELETE /cart/items/{id}` (S16, S17), `DELETE /cart` (S18) | Visitor; cart from session or guest cookie `sf_cart` | — | [16A §16](TASK_16A_BACKEND_IMPLEMENTATION_REPORT.md#16-frontend-integration-requirements), [API §5.2](../07-api/API_SPECIFICATION.md#52-add-to-cart) |
| Checkout | `GET /checkout/options` (S19), `POST /checkout/quotes` (S20), `POST /orders` (S21, 201) | Visitor (guest checkout enabled; guest pickup refused with `PICKUP_REQUIRES_SIGN_IN`) | S21 Key | [API §5.3–5.4](../07-api/API_SPECIFICATION.md#54-place-order), [16A §16](TASK_16A_BACKEND_IMPLEMENTATION_REPORT.md#16-frontend-integration-requirements) |
| Orders | `GET /orders` (S22, filter `state`), `GET /orders/{reference}` (S23), `GET /orders/{reference}/history` (S24), `GET /orders/{reference}/pickup-code` (S28, no-store) | Customer | — | [API §7C](../07-api/API_SPECIFICATION.md#7c-cart-checkout-orders-and-reservations-backend-status-task-16a), [§7D](../07-api/API_SPECIFICATION.md#7d-fulfillment-delivery-pickup-and-offline-payment-backend-status-task-17a) |
| After-sales | `POST /orders/{reference}/cancellation-requests` (S25), `POST /orders/{reference}/return-requests` (S26), `GET /orders/{reference}/after-sales` (S27) | Customer | S25, S26 Key | [18A §20.2](TASK_18A_BACKEND_IMPLEMENTATION_REPORT.md#202-customer-screens), [19A §21](TASK_19A_BACKEND_IMPLEMENTATION_REPORT.md#21-frontend-handoff) |
| Contact form | `POST /inquiries` (S29, 201 `{received, receivedAt}`) | Visitor, 10 per hour per network address | Key | [API §7F](../07-api/API_SPECIFICATION.md#7f-customer-support-backend-status-task-18a) |

There is no guest order lookup, no guest cancellation or return, and no customer review endpoint (Section 17).

## 4. Admin API Catalogue (`/api/v1/admin`)

Every row needs a **full** staff session (stage `FULL`) unless stated, and the listed permission. The permission is checked on the service method; a missing permission answers 403 `FORBIDDEN`. "Key" = `Idempotency-Key` required, "Ver" = `If-Match` required. Full contracts: [API §6.3–6.9](../07-api/API_SPECIFICATION.md#63-staff-roles-permissions-approvals) and Sections 7A–7G of the specification.

### 4.1 Staff Authentication and Self-Service

| Endpoint (row) | Stage | Notes |
|---|---|---|
| `POST /auth/sessions` (A1) | none (throttled) | Returns `SessionView{authenticated, stage, absoluteExpiresAt, idleTimeoutSeconds}` |
| `POST /auth/sessions/current/second-factor` (A2) | `SECOND_FACTOR` | `{code}`: TOTP or recovery code |
| `DELETE /auth/sessions/current` (A3) | any staff stage | 204 |
| `GET /auth/session` (A4) | none | Anonymous answer `{authenticated:false}`; also materialises `ADM-XSRF-TOKEN` |
| `POST /auth/credential-setups` (A5) | none (throttled) | `{token, password}` from a setup link; 204; does not sign in |
| `GET /me` (A6) | `FULL` or `ENROLLMENT` | Permissions listed only at `FULL` (Section 9) |
| `POST /me/second-factor-enrollment` (A7), `…/confirmation` (A8) | `FULL` or `ENROLLMENT` | Section 8 |
| `POST /me/recovery-codes` (A9), `POST /me/password` (A10) | `FULL` | A10 ends other sessions and rotates this one |

### 4.2 Staff, Roles and Approvals

| Endpoints (rows) | Permission | Key / Ver | Notes |
|---|---|---|---|
| `GET /roles`, `GET /roles/{id}`, `GET /permissions`, `GET /approval-policies` (A11, A13, A15, A31) | `STAFF_MANAGE` or `ACCESS_APPROVE` | — | Permission view has `sensitive`, `assignable`, and the reason when not assignable |
| `POST /roles` (A12), `PUT /roles/{id}/permissions` (A14) | `STAFF_MANAGE` | A14 Ver | A14: removals apply at once (200); additions become `ACCESS_GRANT` approvals (202) |
| `GET /staff`, `GET /staff/{id}` (A16, A18) | `STAFF_MANAGE` | — | List filters `q`, `status`, `roleId` |
| `POST /staff` (A17) | `STAFF_MANAGE` | Key | 201 `{staff, setupLink?}`, no-store |
| `PATCH /staff/{id}` (A19) | `STAFF_MANAGE` | Ver | **SR-01:** a sign-in email change of an account holding any sensitive permission answers **202** `{staff, approvalRequest}`; name changes in the same request apply at once. Otherwise 200 |
| `POST /staff/{id}/deactivation` (A20) | `STAFF_MANAGE` | Ver | Not on self; essential-holder guard |
| `POST /staff/{id}/reactivation` (A21) | `STAFF_MANAGE` | Ver | **SR-01:** sensitive account → **202** with the `ApprovalView` (no ETag); otherwise 200 |
| `POST /staff/{id}/session-revocations` (A22) | `STAFF_MANAGE` | — | `{sessionsEnded}` |
| `POST /staff/{id}/credential-setups` (A23) | `STAFF_MANAGE` | — | Not on self. **SR-01:** sensitive account → **202** `ApprovalView`; otherwise 201 setup link (no-store) |
| `POST /staff/{id}/role-change-requests` (A24) | `STAFF_MANAGE` | — | 200 when only removals; 202 with one approval request per granted role |
| `POST /staff/{id}/second-factor-reset-requests` (A25) | `STAFF_MANAGE` | — | Always 202 (`STAFF_MFA_RESET` approval) |
| `GET /approvals`, `GET /approvals/{id}` (A26, A27) | any FULL staff; rows limited to own requests and operation types the caller may decide or execute | — | `queue` = `AWAITING_MY_DECISION`, `MINE`, `AWAITING_EXECUTION`, `ALL`; `state`, `type`; each item has `allowedActions{approve,reject,execute,withdraw}` |
| `POST /approvals/{id}/decision` (A28) | policy approve permission | Ver | `{decision: APPROVE|REJECT, reason}` |
| `POST /approvals/{id}/execution` (A29) | policy execute permission | Ver | `{request, state, result}`, no-store; SR-01 setup link appears once as `result.setupToken{url, expiresAt}` |
| `POST /approvals/{id}/withdrawal` (A30) | requester only | Ver | From `PENDING` or `APPROVED` |

Approval policies in the database: `ACCESS_GRANT` and `STAFF_MFA_RESET` (approve `ACCESS_APPROVE`, execute `STAFF_MANAGE`), `STOCK_ADJUSTMENT` (approve `ADJUSTMENT_APPROVE`, execute `ADJUSTMENT_EXECUTE`), `ALLOCATION_TRANSFER` (no approval required). The requester never approves; the approver never executes (`APPROVER_CANNOT_EXECUTE`); nobody approves or executes a change to their own account or a widening of a role they hold (403 `SELF_APPROVAL_NOT_ALLOWED`); a proposal bound to a version that changed answers 409 `APPROVAL_STALE`.

### 4.3 Catalog, Settings and Configuration

| Endpoints (rows) | Permission | Ver | Notes |
|---|---|---|---|
| Categories: tree, search, create, get, update, delete (A34–A39) | `CATALOG_MANAGE` | update | Delete refused when in use |
| Products: list, create, get, update, options, publication, withdrawal, archival (A40–A47) | `CATALOG_MANAGE` | update, options, lifecycle actions | Editor data: [15A §12.3](TASK_15A_BACKEND_IMPLEMENTATION_REPORT.md#123-product-editor-data-ep-prd-06) |
| `POST /products/{productId}/skus` (A48) | `CATALOG_MANAGE`, plus `PRICE_CHANGE` when a price is sent | — | |
| `PATCH /skus/{id}` (A49), `POST /skus/{id}/code-corrections` (A52) | `CATALOG_MANAGE` | yes | A49 allowlist `active`, `lowStockLevel` |
| `POST /skus/{id}/price-changes` (A50) / `GET` history (A51) | `PRICE_CHANGE` / `CATALOG_MANAGE` or `PRICE_CHANGE` | A50 | |
| Media: upload (A53, multipart), patch (A54), delete (A55), preview content (A56) | `CATALOG_MANAGE` | — | Section 13 |
| Settings: list, get, update, history (A57–A60) | `SETTINGS_MANAGE` | update | Values validated against per-key schema; `returns.period_days` ([19A §21](TASK_19A_BACKEND_IMPLEMENTATION_REPORT.md#21-frontend-handoff)) |
| Service areas, pickup locations (A61–A66) | `SETTINGS_MANAGE` | updates | One active pickup location |
| `GET /inventory-locations` (A72) / `POST` (A73) | `INVENTORY_VIEW` or `SETTINGS_MANAGE` / `SETTINGS_MANAGE` | — | |

### 4.4 Inventory

| Endpoints (rows) | Permission | Key / Ver |
|---|---|---|
| Stock list, ledger check, SKU detail, movements (cursor), reservations (A67–A71) | `INVENTORY_VIEW` | — |
| Allocation transfers list / create (A74 / A75) | `INVENTORY_VIEW` / `TRANSFER_REQUEST` or `TRANSFER_RECORD` | A75 Key |
| Goods receipts list, get (A76, A78) / create, update, confirm (A77, A79, A80) | `INVENTORY_VIEW` / `INVENTORY_RECEIVE` | A77 Key; A79, A80 Ver |
| Stock adjustments list, get (A81, A83) / request (A82) | `INVENTORY_VIEW` / `ADJUSTMENT_REQUEST` (then `STOCK_ADJUSTMENT` approval) | A82 Key |
| Stock counts list, get (A85, A86) / create, resolve (A84, A87) | `INVENTORY_VIEW` / `INVENTORY_COUNT` | A84 Key; A87 Ver |
| Sales holds list (A88) / create, lift (A89, A90) | `INVENTORY_VIEW` / `SALES_HOLD_MANAGE` | — |

### 4.5 Orders, Fulfillment, Delivery and Pickup

| Endpoints (rows) | Permission | Key / Ver | Notes |
|---|---|---|---|
| `GET /orders`, `/orders/{reference}`, `/orders/{reference}/history` (A91–A93) | `ORDER_VIEW` | — | A92 has ETag |
| `POST /orders/{reference}/confirmation` (A94) | `ORDER_MANAGE` | Ver | Creates the fulfillment |
| `POST /orders/{reference}/offline-payments` (A95) | `PAYMENT_RECORD` (response re-read needs `ORDER_VIEW`, Section 17) | Key | `{amount}` must equal the amount due |
| Order exceptions list (A96) / raise, resolve (A97, A98) | `ORDER_VIEW` / `ORDER_MANAGE` | — | |
| Fulfillment list, get, history (A99, A101, A102) | `ORDER_VIEW` | — | Sort Section 11 |
| Initialize (A100), start, line quantity, prepared, assign, dispatch, outcome, reschedule, ready (A103–A109, A115) | `FULFILLMENT_MANAGE` | Ver (except A100) | Show buttons from `allowedActions` ([17A §20.2](TASK_17A_BACKEND_IMPLEMENTATION_REPORT.md#202-states-and-actions)) |
| Delivery parties list, create, get, update, report (A110–A114) | `FULFILLMENT_MANAGE` | A113 Ver | |
| `POST /pickups/code-verifications` (A116), `POST /pickups/{id}/collection` (A117) | `PICKUP_HANDOVER` | — | Verification token valid 10 minutes, bound to the staff member |
| `POST /pickups/{id}/reminders`, `/reviews` (A118, A119) | `FULFILLMENT_MANAGE` | Ver | |
| `POST /pickups/{id}/code-flag-clearance` (A120) | `ORDER_MANAGE` (response re-read needs `ORDER_VIEW`) | — | |

### 4.6 After-Sales, Support, Notifications, Audit, Reports

| Endpoints (rows) | Permission | Key / Ver |
|---|---|---|
| Cancellation requests list, get (A121, A122); returns list, get (A126, A127); order after-sales panel (A136) | `ORDER_VIEW` | — |
| Cancellation decision (A123); staff cancellation (A124) | `CANCELLATION_DECIDE` | A124 Key |
| Cancellation / return request on a customer's behalf (A125, A128) | `SUPPORT_HANDLE` | Key |
| Return decision (A129) | `RETURN_DECIDE` | — |
| Return goods receipt (A130); failed-delivery recovery receipt (A131); inspection (A135) | `INVENTORY_INSPECT` | A130, A131 Key |
| Returned goods list, expected, get (A132–A134) | `INVENTORY_VIEW` | — |
| Inquiries list, get, note, update (A137–A140) | `SUPPORT_HANDLE` | A140 Ver |
| Notifications list, statistics, get, resend (A141–A144) | `SUPPORT_HANDLE` | — |
| Audit records (cursor) and detail (A32, A33) | `AUDIT_VIEW` (own actions excluded) | — |
| Overview (A145); operations report by code (A146); performance (A147); sales (A148) | `REPORT_OPERATIONS`; per code (Section 15); `REPORT_PERFORMANCE`; `REPORT_SALES` | — |
| Exports (A150–A152) | `REPORT_EXPORT` and the report's permission | — |
| `GET /alerts` (A149) | any FULL staff; each alert filtered by permission | — |

## 5. Customer Authentication Flows

| Flow | Calls | Result and UI handling |
|---|---|---|
| Bootstrap | `GET /api/v1/store/session` | `{authenticated, customer{id, fullName, preferredLocale}, absoluteExpiresAt, idleTimeoutSeconds}`; sets `XSRF-TOKEN` when missing |
| Register | `POST /auth/registrations` `{email, password, fullName, phone?, preferredLocale: km|en}` | **202 with no body for new and already-registered addresses alike** (enumeration resistance). The account is `ACTIVE` at once: there is no contact verification (EP-AUT-06 not built; UBD-25). Registration does **not** sign in: send the user to sign-in. Password errors: 400 `VALIDATION_FAILED` with `errors[].code` `PASSWORD_TOO_SHORT` (`minLength`), `PASSWORD_TOO_LONG` (`maxLength`), `PASSWORD_TOO_COMMON`, `PASSWORD_CONTAINS_ACCOUNT_DETAILS`. Limit 10 per hour per address (429) |
| Sign in | `POST /auth/sessions` `{email, password}` | 204; new `sf_session` and a **rotated** `XSRF-TOKEN` (re-read the cookie). Wrong email or password: 401 `NOT_VERIFIED` (same for both). A guest cart is merged into the customer cart |
| Sign out | `DELETE /auth/sessions/current` | 204; session ended, CSRF token rotated |
| Recovery request | `POST /auth/recovery-requests` `{email}` | 202 neutral when a channel exists. **Today 503 `CHANNEL_NOT_CONFIGURED`** wherever no email sender is configured (production: UBD-25). Show "contact the shop" |
| Recovery completion | User opens `{storeBaseUrl}/{locale}/account-recovery#token=…`; the page reads the fragment and calls `POST /auth/recovery-completions` `{token, newPassword}` | 204; every session of the account ends; not signed in. Invalid, used or expired link (30 min): 400 `NOT_VERIFIED` |
| Password change | `POST /account/password` `{currentPassword, newPassword}` | 204; other sessions end, this one is rotated (re-read the CSRF cookie). Wrong current password: 400 `NOT_VERIFIED` on field `currentPassword`; same new password: `PASSWORD_UNCHANGED` |

Throttles (`identity/internal/Throttle.java`): sign-in 20 per 10 minutes per network address; 5 consecutive failures per account start a delay of 1 to 15 minutes; recovery 10 per hour per address and 3 per hour per account. Since SR-03, attempts in flight count toward the address window, so a user who double-submits may see 429 sooner. Any of these answers 429 `RATE_LIMITED` with `Retry-After`.

## 6. Staff Authentication, Session Stages and Step-Up

```
POST /admin/auth/sessions ──► stage FULL            (no second factor required and none enrolled)
                         ├──► stage SECOND_FACTOR   (factor enrolled; 5-minute window)
                         │        └─ POST /admin/auth/sessions/current/second-factor {code} ──► FULL
                         └──► stage ENROLLMENT      (factor required, not enrolled; 30-minute window)
                                  ├─ POST /admin/me/second-factor-enrollment          → {secret, otpauthUri, digits, periodSeconds}
                                  └─ POST /admin/me/second-factor-enrollment/confirmation {code}
                                                                                      → {recoveryCodes, session{stage: FULL}}
```

- Route on `stage` from the sign-in response or `GET /admin/auth/session`. Partial stages carry **no permissions**: any other endpoint answers 403 `FORBIDDEN`. Allowed in `SECOND_FACTOR`: the second-factor call and sign-out. Allowed in `ENROLLMENT`: `GET /me`, enrollment, sign-out.
- Every stage change issues a new session identifier and a new `ADM-XSRF-TOKEN`: re-read the cookie after sign-in, second factor, enrollment confirmation, password change and sign-out.
- Wrong password: 401 `NOT_VERIFIED`. Wrong code: 400 `NOT_VERIFIED`. 5 consecutive wrong codes or passwords per account start the 1–15 minute delay (429).
- An enrolled factor is always asked for, even where the policy would not require it.
- **Who must use the factor:** `app.security.staff-second-factor` = `SENSITIVE_PERMISSIONS` (default; holders of any sensitive permission, see [Role–Permission Matrix](BACKEND_ROLE_PERMISSION_MATRIX.md)) or `ALL_STAFF`. Production must set it explicitly.
- **Step-up:** permissions are re-read from the database on every request. If a staff member in a full session gains a permission that requires the factor without having passed it, the session is treated as `SECOND_FACTOR` (or `ENROLLMENT`) from that request on: endpoints answer 403 and `GET /admin/auth/session` reports the lower stage. The UI should then send the user to the code (or enrollment) screen. There is no other step-up (no re-authentication prompt for individual sensitive actions); sensitive changes go through approvals instead.
- **First password:** an administrator creates the account (A17) or issues a link (A23). The link is `{adminBaseUrl}/credential-setup#token=…`, valid 24 hours, single use; the page calls `POST /admin/auth/credential-setups` `{token, password}` (204, all sessions end, not signed in). Under SR-01 the link for an account with sensitive permissions is obtained only from the approval execution result (`result.setupToken.url`). There is no staff self-service recovery.

## 7. Sessions, Cookies and CSRF

### 7.1 Cookies

| Cookie | Set by | Attributes | Lifetime |
|---|---|---|---|
| `sf_session` / `__Host-sf_session` | Customer sign-in | HttpOnly, SameSite=Lax, Path=/, host-only; Secure and `__Host-` prefix when `app.security.cookie-secure=true` | Idle `app.security.sessions.customer-idle` (default 60 min); absolute `customer-absolute` (default 24 h) |
| `adm_session` / `__Host-adm_session` | Staff sign-in | as above | Idle `staff-idle` (default 15 min; `second-factor-window` 5 min while waiting for the code; 30 min fixed window for enrollment); absolute `staff-absolute` (default 8 h, counted from the password step) |
| `sf_cart` / `__Host-sf_cart` | First cart change | HttpOnly, SameSite=Lax, Secure when secure | Guest cart kept 30 days |
| `XSRF-TOKEN` | Any storefront or public response | **Not HttpOnly** (script must read it), SameSite=Lax, Path=/, Secure when secure, **no `__Host-` prefix** (SR-10) | Session cookie |
| `ADM-XSRF-TOKEN` | Any admin response | as above | Session cookie |

- Local development (`local` profile) runs over HTTP with `cookie-secure=false`, so names have no prefix. Production refuses to start with insecure cookies.
- Session timeout values are proposed targets (TGT-15, TGT-16), not approved. Read `idleTimeoutSeconds` and `absoluteExpiresAt` from the session summary instead of hard-coding them.
- An ended session (absolute expiry, deactivated account, revoked session) answers 401 `SESSION_EXPIRED` on the request that discovers it; an absent session answers 401 `UNAUTHENTICATED`. On either, clear client state and show sign-in.
- A customer session is ignored by the admin API and the reverse (401).

### 7.2 CSRF Integration

1. Obtain the token: call `GET /api/v1/store/session` (storefront) or `GET /api/v1/admin/auth/session` (dashboard) at start-up. Any response of the audience also sets the cookie when it is missing.
2. On every POST, PUT, PATCH and DELETE, send header `X-XSRF-TOKEN: <cookie value>` (the raw cookie value; no masking). The storefront reads `XSRF-TOKEN`, the dashboard `ADM-XSRF-TOKEN`.
3. After sign-in, sign-out, second factor, enrollment confirmation or password change, the token is rotated: read the cookie again before the next unsafe call.
4. Missing or wrong token: 403 `CSRF_TOKEN_INVALID` (detail "Reload the page and try again"). Recover by calling the session endpoint and retrying once.

`packages/api-client/src/client.ts` already defines `XSRF-TOKEN`, `ADM-XSRF-TOKEN` and `X-XSRF-TOKEN`.

### 7.3 Origin Check

Unsafe requests are refused with 403 `ORIGIN_NOT_ALLOWED` when the `Origin` header is present and not in `app.security.allowed-origins` (`APP_ALLOWED_ORIGINS`), or, without `Origin`, when `Sec-Fetch-Site: cross-site`. Requests with neither header (non-browser clients) rely on the token alone. Local default: `http://localhost:3000` (storefront) and `http://localhost:3001` (dashboard). Production requires the list, and only `https` origins are accepted (`ProductionSafetyCheck`).

## 8. Second-Factor (MFA) Integration

| Screen | Call | Notes |
|---|---|---|
| Enrollment | `POST /admin/me/second-factor-enrollment` (201) | `{secret, otpauthUri, digits, periodSeconds}`; **draw the QR code in the dashboard** from `otpauthUri`; show the secret for manual entry; never log it. 409 `INVALID_STATE` (`currentState: ENROLLED`) if a factor exists |
| Confirm | `POST /admin/me/second-factor-enrollment/confirmation` `{code}` | Returns `recoveryCodes` **once** and the new FULL session; ask the user to store the codes |
| Sign-in code | `POST /admin/auth/sessions/current/second-factor` `{code}` | Accepts a TOTP code or one recovery code (≤ 20 characters) |
| Status | `GET /admin/me` → `secondFactor{enrolled, required, remainingRecoveryCodes}` | Warn when few recovery codes remain |
| New recovery codes | `POST /admin/me/recovery-codes` `{code}` | Needs a current code; old codes stop working |
| Lost device | Administrator: `POST /admin/staff/{id}/second-factor-reset-requests` (202) → Business Owner approves → administrator executes | After execution the user signs in again and enrols. A session waiting for the removed factor ends |

## 9. Permissions in the Dashboard

The full role and permission mapping is in [BACKEND_ROLE_PERMISSION_MATRIX.md](BACKEND_ROLE_PERMISSION_MATRIX.md) (being written in parallel). How the UI should use it:

- Call `GET /api/v1/admin/me` after every stage change and on load. It returns `{id, email, fullName, roles[{id, code, name}], permissions[], secondFactor{…}, session{…}}`. `permissions` is empty below stage `FULL`.
- Build navigation and buttons from `permissions` (and, for fulfillment and approvals, from `allowedActions`). This is a convenience only: the server checks every call, and permissions are re-read per request, so a 403 can occur after a role change. On 403 `FORBIDDEN`, re-fetch `/me` and refresh the navigation.
- Combined checks the UI must mirror: price on SKU creation needs `PRICE_CHANGE`; exports need `REPORT_EXPORT` **and** the report's permission; overview sections for payments (`REPORT_SALES`) and customers (`REPORT_PERFORMANCE`) appear only when present in the response.
- Permissions with no screen yet: `CUSTOMER_VIEW`, `CUSTOMER_EDIT`, `MIGRATION_IMPORT`, `MIGRATION_APPROVE`, `PAYMENT_VIEW`, `REFUND_*`, `FINANCE_RECONCILE`, `OVERSIGHT_CONFIGURE` have no endpoint. In the permission editor, use `assignable` and its reason from `GET /permissions`: `TRANSFER_APPROVE`, `OVERSIGHT_CONFIGURE`, `PAYMENT_VIEW`, `REFUND_REQUEST`, `REFUND_APPROVE`, `REFUND_EXECUTE` and `FINANCE_RECONCILE` cannot be granted.
- Business Owner and Administrator hold **no `ORDER_VIEW`** (F-16A-05, open): hide order, fulfillment, cancellation and return lists for them, and do not treat the 403 as an error.

## 10. Errors and Validation

### 10.1 Problem Shape

Every error is `application/problem+json` (RFC 9457):

```json
{
  "type": "urn:commerce:problem:validation-failed",
  "title": "Bad Request",
  "status": 400,
  "detail": "The request contains invalid values.",
  "instance": "/api/v1/store/account/addresses",
  "code": "VALIDATION_FAILED",
  "correlationId": "…",
  "errors": [ { "field": "recipientPhone", "code": "NOT_BLANK" } ]
}
```

- Translate `code` and `errors[].code`; `title` and `detail` are English fallbacks and must not be shown as the primary message. `type` is the configured base (`urn:commerce:problem:` until the domain is known, UBD-37) plus the code in kebab case.
- Endpoint-specific extension members are added next to `code`, for example `currentVersion` (412), `currentState` (409), `retryAfterSeconds` (429/503), `returnRoute`, `orderState`, `fulfillmentState`, `quote`, `lines[].availableQuantity`. See the inventory Errors column and the task handoffs.
- Bean Validation failures name the constraint in upper snake case: `NOT_BLANK`, `NOT_NULL`, `SIZE`, `EMAIL`, `PATTERN`, `MIN`, `MAX`; a value of the wrong JSON type gives `INVALID_TYPE`. Rule failures use domain codes (`REQUIRED`, `TOO_LONG`, `OUT_OF_RANGE`, `UNSUPPORTED_SORT`, `INVALID_FILTER`, `TOO_MANY`, `UNSUPPORTED_LOCALE`, `INVALID_RANGE`, `RANGE_TOO_LONG`, `INVALID_SORT`, …) inside `errors[]` under top-level `VALIDATION_FAILED`.
- Text inputs are trimmed and NFC-normalised (`shared/text/Texts`); email addresses are stored in lower case. Khmer and English are accepted in free text.
- Malformed JSON: 400 `MALFORMED_REQUEST`. Unknown member: 400 (`MALFORMED_REQUEST`).

### 10.2 Status Codes

| Status | Codes | Meaning and UI action |
|---|---|---|
| 400 | `VALIDATION_FAILED`, `MALFORMED_REQUEST`, `NOT_VERIFIED` (codes, links, current password) | Map `errors[].field` onto form fields |
| 401 | `UNAUTHENTICATED`, `SESSION_EXPIRED`, `NOT_VERIFIED` (sign-in) | Go to sign-in; for `NOT_VERIFIED` show one neutral message |
| 403 | `FORBIDDEN`, `CSRF_TOKEN_INVALID`, `ORIGIN_NOT_ALLOWED`, `SELF_APPROVAL_NOT_ALLOWED`, `SELF_ACCESS_CHANGE_NOT_ALLOWED` | Permission or partial stage: refresh `/me`; CSRF: refresh token and retry once |
| 404 | `NOT_FOUND`, `ORDER_NOT_FOUND`, `…_NOT_FOUND` | Not found **or not yours** (customer objects of others, own audit records) |
| 409 | `INVALID_STATE` (with `currentState`), `CONFLICT`, `APPROVAL_STALE`, `INSUFFICIENT_STOCK`, domain codes | Reload and show the new state. `CONFLICT` "The request is being processed" also answers a concurrent duplicate of an idempotent call: retry with the same key |
| 412 | `VERSION_CONFLICT` (with `currentVersion` when stale; also for a malformed `If-Match`) | Reload the record, show the change, let the user re-apply |
| 413 | `PAYLOAD_TOO_LARGE` | JSON body over 1 MiB; image upload over 10 MB file / 11 MB request |
| 415 | `UNSUPPORTED_MEDIA_TYPE` | Client bug: wrong `Content-Type` |
| 422 | `IDEMPOTENCY_KEY_REUSED`, `PRICE_CHANGED`, `POLICY_NOT_CONFIGURED`, `PUBLICATION_REQUIREMENTS_NOT_MET`, `EXPORT_TOO_LARGE`, `PICKUP_CODE_INVALID`, `QUANTITY_EXCEEDS_RETURNABLE` (request), … | Semantic refusal; see the code |
| 428 | `PRECONDITION_REQUIRED` | Missing `If-Match` or `Idempotency-Key`: client bug |
| 429 | `RATE_LIMITED` | Header `Retry-After` and member `retryAfterSeconds`; disable the button until then |
| 503 | `TRY_AGAIN` | Lock timeout or deadlock (`Retry-After: 1`), order placement retry (1 s), **password hashing saturated (SR-04: `Retry-After: 5`, on registration, sign-in, password change, recovery and setup completion)**, no free SKU code. Retry after the delay with the same idempotency key |
| 503 | `CHANNEL_NOT_CONFIGURED`, `STORAGE_NOT_CONFIGURED`, `STORAGE_UNAVAILABLE` (retry later, `Retry-After`; AWS-01), `REPORT_TIMEOUT` | Feature not available in this environment (email, image storage) or report too slow: no `Retry-After`; show an explanatory message |
| 500 | `INTERNAL_ERROR` | Generic; show `correlationId` |

### 10.3 202 Accepted

| Endpoint | Body | Meaning |
|---|---|---|
| Customer registration, recovery request | none | Neutral acknowledgement |
| `PUT /admin/roles/{id}/permissions` with additions | `PermissionChangeResult` | Removals applied; additions await `ACCESS_GRANT` approval |
| `POST /admin/staff/{id}/role-change-requests` with grants | `RoleChangeResult` | One approval request per granted role |
| `POST /admin/staff/{id}/second-factor-reset-requests` | `ApprovalView` | `STAFF_MFA_RESET` approval |
| **SR-01** `PATCH /admin/staff/{id}` (email change of a sensitive account) | `{staff, approvalRequest}` + ETag | Other fields applied; email awaits approval (`STAFF_EMAIL_CHANGE`) |
| **SR-01** `POST /admin/staff/{id}/reactivation` (sensitive account) | `ApprovalView` | Awaits approval (`STAFF_REACTIVATION`) |
| **SR-01** `POST /admin/staff/{id}/credential-setups` (sensitive account) | `ApprovalView` | Awaits approval (`STAFF_CREDENTIAL_SETUP`); the link comes from the execution result once |

For every 202 with an approval, show "Waiting for approval" with a link to the approval and do not assume the change happened. The approval proposal is bound to the account version: any later change to the account makes execution fail with 409 `APPROVAL_STALE`.

## 11. Pagination, Filtering and Sorting

- **Offset pages:** `page` from 0 (default 0), `size` 1–100 (default 20). Out of range: 400 `VALIDATION_FAILED`, `errors[{field: "page"|"size", code: "OUT_OF_RANGE"}]`. Response `{items, page: {number, size, totalElements, totalPages}}` (`shared/web/PageResponse`). Use `page.totalElements` for counts.
- **Cursor pages** (audit records A32, stock movements A70): `cursor`, `size`; response `{items, nextCursor}`; `null` means the end. A bad cursor answers 400.
- **Unpaged lists:** roles, permissions, policies, category tree, settings, service areas, pickup locations, inventory locations, histories, alerts, expected returned goods.
- **Filters** are query parameters named in the inventory Params column; an unknown enum value answers 400 with `INVALID_FILTER`.
- **Sort allowlists** (anything else: 400 with `errors[].code` `UNSUPPORTED_SORT`, or `INVALID_SORT` for reports):

| Endpoint | Allowed `sort` | Default |
|---|---|---|
| `GET /public/products` (P2) | `relevance`, `newest`, `price,asc`, `price,desc`, `name,asc` | `relevance` with `q`, otherwise `newest` |
| `GET /admin/products` (A40) | `updatedAt,desc`, `createdAt,desc`, `name,asc`, `name,desc` | `updatedAt,desc` |
| `GET /admin/orders` (A91) | `placedAt,desc`, `placedAt,asc`, `total,desc` | `placedAt,desc` |
| `GET /admin/fulfillments` (A99) | `createdAt,asc`, `createdAt,desc`, `waiting` (longest-ready first) | `createdAt,asc` |
| `GET /admin/reports/operations/PRODUCTS` (A146) | `unitsCompleted`, `unitsOrdered`, `orders`, `unitsReturnRequested` | `unitsCompleted` |

## 12. Idempotency and Optimistic Concurrency

### 12.1 Idempotency-Key

Required on: `POST /store/orders` (S21), `/store/orders/{ref}/cancellation-requests` (S25), `/return-requests` (S26), `/store/inquiries` (S29), `POST /admin/staff` (A17), allocation transfers (A75), goods receipts (A77), stock adjustments (A82), stock counts (A84), offline payments (A95), staff cancellation (A124), cancellation and return requests on behalf (A125, A128), return goods receipt (A130), failed-delivery recovery receipt (A131).

- Format: 16–100 characters from `A-Z a-z 0-9 . _ : -` (a UUID is fine). Missing: 428 `PRECONDITION_REQUIRED`; malformed: 400 `VALIDATION_FAILED`.
- Generate one key per user intent (for example per purchase attempt) and reuse it for every retry, double click or network failure of that intent. A new intent (for example after `PRICE_CHANGED`) needs a new key.
- Same key and same body within 24 hours: the original outcome is returned with the original status (no second effect). Same key, different body: 422 `IDEMPOTENCY_KEY_REUSED`. A duplicate arriving while the first is still running: 409 `CONFLICT`; retry.
- Scope: usually the caller; for offline payment, staff cancellation, return goods receipt and recovery receipt the scope is the order or return, so two staff members using the same key on the same object get one outcome.
- **`Idempotent-Replayed: true`** is sent on replays of S21, S25, S26, A95, A124, A125, A128 only. Replays of S29 (inquiry), A17, A75, A77, A82, A84, A130 and A131 answer the stored outcome without this header. Do not depend on the header; treat any success as success.
- The contact form counts every submission (replays included) against the 10-per-hour limit before the replay is recognised.

### 12.2 ETag and If-Match

- Editable resources return `ETag: "v<version>"` and a `version` member. Send `If-Match` with the ETag (or `"v" + version`); `W/` is tolerated.
- Missing `If-Match` on a "Ver" endpoint: 428 `PRECONDITION_REQUIRED`. Malformed: 412 `VERSION_CONFLICT`. Stale: 412 `VERSION_CONFLICT` with `currentVersion` in the body (no new `ETag` header): reload.
- 409 instead of 412 for approvals whose bound subject changed (`APPROVAL_STALE`) and for state guards (`INVALID_STATE`).
- Endpoints without `If-Match` rely on state guards: media PATCH (A54), cancellation and return decisions (A123, A129), inspection (A135), hold lift (A90), exception resolution (A98).

## 13. Media URLs

- Public catalog responses carry image references, not URLs: `image{id, width, height, altText}` (cards) and `images[]` (product page). The storefront builds image URLs through its own image optimizer (`next/image`), which fetches the original from `GET /api/v1/internal/media/{id}/original` over the private network and serves re-encoded variants. Only images of published products are served there; other ids answer 404.
- `/api/v1/internal/**` must never be routed from the internet (SR-06 open: the application does not protect it and originals keep EXIF metadata).
- Dashboard previews use `GET /api/v1/admin/media/{id}/content` (`CATALOG_MANAGE`, no-store, `Content-Security-Policy: default-src 'none'; sandbox`).
- Uploads (A53): multipart `file` plus optional `skuId`, `altTextKm`, `altTextEn`; JPEG, PNG or WebP verified by content; at most 10 MB, 10,000 px per side and 40 megapixels. Errors `UNSUPPORTED_IMAGE`, `IMAGE_TOO_LARGE`, 413, and 503 `STORAGE_NOT_CONFIGURED` or `STORAGE_UNAVAILABLE`.
- **Deployed environments (AWS-01):** the S3 adapter exists; deployed environments store images in a private S3 bucket. Image URLs and endpoints are unchanged; the storefront image optimizer still reads originals from the internal media endpoint over the private network.
- **Order exceptions (AWS-01):** `source` can be `INVENTORY` with `stockAdjustmentId`: an approved stock reduction was blocked because this order holds reserved stock. Executing a blocked adjustment answers 409 `BLOCKED_BY_RESERVATIONS` with `affectedOrders` (a count); show that the orders were recorded as exceptions.

## 14. Localization

| Topic | Behaviour (code) |
|---|---|
| Public catalog language | `?locale=km|en`, else the first tag of `Accept-Language` **only if it is exactly `km` or `en`**, else Khmer. `en-US` or `fr` fall back to Khmer. An explicit `?locale=fr` answers 400 `UNSUPPORTED_LOCALE`. The storefront should always send `locale` |
| Missing translation | `name: null` (or description `null`) with `translationMissing: true`; never replaced by the other language. Show a "not available in this language" treatment |
| Staff APIs | Return both languages: `translations{km, en}`, labels `{km, en}`; the dashboard picks |
| Customer data | `preferredLocale` (`km`/`en`) on the account; orders and inquiries carry `locale`; customer messages are sent in the order's language |
| Response header | **No `Content-Language`** header is sent; public responses carry `Vary: Accept-Language` |
| Error texts | The frontends own all user-facing messages for `code` values. Backend Khmer message templates (emails) are drafts pending native review |

## 15. Reporting Metrics

Definitions are in [Task 19A §6 Metric Catalogue](TASK_19A_BACKEND_IMPLEMENTATION_REPORT.md#6-metric-catalogue) and [REPORTING_AND_NOTIFICATIONS.md](../04-system-architecture/REPORTING_AND_NOTIFICATIONS.md); screen guidance in [19A §21](TASK_19A_BACKEND_IMPLEMENTATION_REPORT.md#21-frontend-handoff). Summary for the UI:

- **Period:** `from`, `to` are inclusive local dates in `APP_REPORTING_ZONE` (default Asia/Phnom_Penh), read as [from 00:00, to + 1 day 00:00). Default: the last 30 days. At most 366 days. Errors (400 `VALIDATION_FAILED`): `INVALID_RANGE` (reversed), `RANGE_TOO_LONG`. `groupBy` = `day` (default), `week` (ISO, Monday), `month`; every bucket appears. Show `period.zone`.
- **Live versus period figures:** queue sizes and stock are live at generation time; period figures use the timestamp named in the catalogue (placement, completion, payment recording, receipt, inspection, closure).
- **Nulls:** a ratio or median without data is `null` — show "—", never 0.
- **Sales report:** operational order values and recorded offline payments only. Never label it "revenue" (no refunds, discounts, taxes or net amounts exist).
- **Report permissions:** overview and operational codes `ORDERS`, `FULFILLMENT`, `INVENTORY`, `LOW_STOCK`, `OUT_OF_STOCK`, `STOCK_MOVEMENTS`, `CANCELLATIONS_RETURNS`, `PRODUCTS`, `CATEGORIES`, `SUPPORT` need `REPORT_OPERATIONS`; `CUSTOMERS` and performance need `REPORT_PERFORMANCE`; sales needs `REPORT_SALES`; PRODUCTS `completedLineValue` appears only with `REPORT_SALES`.
- **Export:** CSV (UTF-8 with BOM), `table=detail` (default) or `series`; more than 50,000 rows answers 422 `EXPORT_TOO_LARGE` (never truncated): ask for a shorter period. A slow report answers 503 `REPORT_TIMEOUT` (15 s statement timeout).
- **Alerts:** `GET /admin/alerts` lists only alerts with waiting items that the caller may act on; link each to its work queue.

## 16. State Machines

States are strings in responses. Transitions not listed are refused with 409 `INVALID_STATE`. Sources: `ordering/internal/OrderStates.java`, `fulfillment/internal/FulfillmentStates.java`, `aftersales/internal/*`, `approval/internal/ApprovalService.java`.

### 16.1 Order (`PLACED`, `CONFIRMED`, `IN_FULFILLMENT`, `COMPLETED`, `CANCELLED`, `EXPIRED`)

| From | To | Trigger | Who |
|---|---|---|---|
| — | PLACED | `POST /store/orders` | Customer or guest |
| PLACED | CONFIRMED | `POST /admin/orders/{ref}/confirmation`; creates the fulfillment (AWAITING_PREPARATION) | `ORDER_MANAGE` |
| CONFIRMED | IN_FULFILLMENT | First preparation step (A103 or A104) | `FULFILLMENT_MANAGE` |
| IN_FULFILLMENT | COMPLETED | Delivery outcome DELIVERED (A108) or pickup collection (A117); both require payment `PAID` | `FULFILLMENT_MANAGE` / `PICKUP_HANDOVER` |
| PLACED, CONFIRMED, IN_FULFILLMENT | CANCELLED | Approved cancellation request (A123) or staff cancellation (A124); refused after handover (`ORDER_HANDED_OVER`, except failed delivery and uncollected pickup sources) or once money is recorded (`PAYMENT_RECORDED_REFUND_REQUIRED`) | `CANCELLATION_DECIDE` |
| PLACED | EXPIRED | Allowed by the state machine; **no code path triggers it** (online payment deferred) | — |

COMPLETED, CANCELLED and EXPIRED are final.

### 16.2 Payment (`AWAITING_PAYMENT` → `PAID` or `NOT_REQUIRED`)

- AWAITING_PAYMENT → PAID: `POST /admin/orders/{ref}/offline-payments` (`PAYMENT_RECORD`), only when the order is IN_FULFILLMENT and the fulfillment is OUT_FOR_DELIVERY (delivery) or READY_FOR_PICKUP / UNCOLLECTED (pickup); `amount` must equal the amount due (`AMOUNT_MISMATCH`).
- Any unpaid state → NOT_REQUIRED: on cancellation.
- `PENDING_VERIFICATION`, `FAILED`, `PARTLY_REFUNDED`, `REFUNDED` exist in the schema but are never set (no online payment, no refunds).
- Payment methods: `CASH_ON_DELIVERY` (delivery), `PAY_AT_PICKUP` (pickup). No other method exists.

### 16.3 Fulfillment

| Method | From | To | Trigger (permission) |
|---|---|---|---|
| both | — | AWAITING_PREPARATION | Order confirmation; A100 is an idempotent recovery (`FULFILLMENT_MANAGE`) |
| DELIVERY | AWAITING_PREPARATION | PREPARED | A105, all lines fully prepared (`FULFILLMENT_MANAGE`) |
| DELIVERY | PREPARED | ASSIGNED | A106 assign party (reassignment allowed while ASSIGNED) |
| DELIVERY | ASSIGNED | OUT_FOR_DELIVERY | A107 dispatch; stock deducted |
| DELIVERY | OUT_FOR_DELIVERY | DELIVERED or FAILED | A108 outcome (DELIVERED needs payment PAID; FAILED needs a reason) |
| DELIVERY | FAILED | OUT_FOR_DELIVERY | A109 reschedule (not after a failed-delivery cancellation) |
| DELIVERY | FAILED | RETURNED_TO_BUSINESS | First recovery receipt (A131, `INVENTORY_INSPECT`) after a `FAILED_DELIVERY` cancellation |
| DELIVERY | AWAITING_PREPARATION, PREPARED, ASSIGNED | CANCELLED | Order cancellation (`CANCELLATION_DECIDE`) |
| PICKUP | AWAITING_PREPARATION | READY_FOR_PICKUP | A115, all lines prepared; pickup code issued |
| PICKUP | READY_FOR_PICKUP | UNCOLLECTED | First reminder A118 (`FULFILLMENT_MANAGE`) |
| PICKUP | READY_FOR_PICKUP, UNCOLLECTED | COLLECTED | A116 verify code + A117 collect (`PICKUP_HANDOVER`; payment PAID); stock deducted |
| PICKUP | UNCOLLECTED | RETURNED_TO_STOCK | Order cancellation (any source while UNCOLLECTED) |
| PICKUP | AWAITING_PREPARATION, READY_FOR_PICKUP | CANCELLED | Order cancellation |

Five wrong pickup codes flag the code (409 `PICKUP_CODE_LOCKED`) and raise an order exception until A120 clears it.

### 16.4 Cancellation Request (`REQUESTED`, `APPROVED`, `REJECTED`)

- REQUESTED: customer (S25) or support on behalf (A125); one open request per order; refused at once when not eligible.
- REQUESTED → APPROVED or REJECTED: A123 (`CANCELLATION_DECIDE`, reason required); approval re-checks eligibility and executes the cancellation.
- Staff cancellation A124 (`STAFF_DECISION` before handover, `FAILED_DELIVERY` when FAILED, `UNCOLLECTED_PICKUP` when UNCOLLECTED) cancels at once and approves an open customer request instead of duplicating it.
- Use `eligibility{executable, blockedBy, …}` from the staff view to enable Approve ([18A §20.3](TASK_18A_BACKEND_IMPLEMENTATION_REPORT.md#203-staff-screens)).

### 16.5 Return (`REQUESTED`, `APPROVED`, `REJECTED`, `GOODS_RECEIVED`, `ASSESSED`)

| From | To | Trigger | Who |
|---|---|---|---|
| — | REQUESTED | S26 or A128; order COMPLETED; within the return period (409 `RETURN_PERIOD_NOT_CONFIGURED` until `returns.period_days` is set, `RETURN_PERIOD_ENDED` after) | Customer owner / `SUPPORT_HANDLE` |
| REQUESTED | APPROVED or REJECTED | A129 with reason | `RETURN_DECIDE` |
| APPROVED | GOODS_RECEIVED | A130 (one receipt) | `INVENTORY_INSPECT` |
| GOODS_RECEIVED | ASSESSED | Automatically when every received item is inspected (A135) | `INVENTORY_INSPECT` |

No refund or payment change follows a return.

### 16.6 Other Lifecycles

- **Approval request:** PENDING → APPROVED or REJECTED (decision) → EXECUTED (execution); PENDING or APPROVED → WITHDRAWN (requester).
- **Inquiry:** OPEN → IN_PROGRESS → CLOSED (closing requires `outcome`; IN_PROGRESS cannot go back to OPEN; CLOSED is read-only).
- **Order exception:** OPEN → RESOLVED.

## 17. Remaining Frontend Integration Dependencies

| # | Dependency | Frontend consequence |
|---|---|---|
| 1 | **UBD-25** guest messages and contact verification (Amazon SES approved for customer email, AWS-01) | Recovery answers 503 `CHANNEL_NOT_CONFIGURED` only where email is disabled; registration has no contact verification (accounts active at once); guests receive no after-sales messages; guest pickup is off (`PICKUP_REQUIRES_SIGN_IN`). Design these screens with the "not available" state |
| 2 | **UBD-16 / EP-GST** guest order tracking | Not built: after guest checkout show the reference and contact options; no guest order page, guest cancellation or return |
| 3 | S3 media storage in deployed environments | Built in AWS-01; no frontend change. Handle 503 `STORAGE_UNAVAILABLE` as a retryable error |
| 4 | **FR-ADM-004** staff customer administration (owner-deferred 2026-12-08) | No customer list, detail or edit screens for staff; `CUSTOMER_VIEW`/`CUSTOMER_EDIT` have no endpoints. FR-ACC-013 account closure is also deferred: no "close account" in the storefront |
| 5 | **FR-NOT-007** in-app notifications (owner-deferred) | No notification centre; staff use `/admin/alerts` and work queues |
| 6 | Product reviews (owner-deferred, Task 18A) | No review UI |
| 7 | Online payment (UBD-11) | None: only `CASH_ON_DELIVERY` and `PAY_AT_PICKUP`; no payment pages, refunds or `PAYMENT_VIEW` screens |
| 8 | Khmer texts | Backend message templates in Khmer are drafts pending native review; frontend Khmer copy needs the same review |
| 9 | Business Owner and Administrator have no `ORDER_VIEW` (F-16A-05, open) | Hide order screens for these roles; `ORDERS_AWAITING_CONFIRMATION` alerts do not reach them |
| 10 | F-03: `PAYMENT_RECORD` without `ORDER_VIEW`, or `ORDER_MANAGE` without `ORDER_VIEW` | A95 and A120 apply the change and then answer 403. Treat a 403 on these two as "done, cannot display"; or keep `ORDER_VIEW` in every role that holds them |
| 11 | Other open decisions with UI impact | UBD-45 adjustment approver (design default Business Owner), UBD-19 delivery attempt limit, UBD-20/21/44/46/59, UBD-29 retention; migration import (FR-MIG-001..008) has no endpoints |
| 12 | Minor API gaps (Task 20A) | No `Content-Language` header; `Idempotent-Replayed` missing on some replays (Section 12.1); storefront-settings response is `public` cacheable and may carry `Set-Cookie: XSRF-TOKEN` (do not put a shared cache in front of it); CSRF cookies have no `__Host-` prefix (SR-10) |

## 18. Differences Between Earlier Documents and the Code

This document follows the code in each case.

| # | Document | Statement | Code |
|---|---|---|---|
| D-1 | API_SPECIFICATION §1 Document Control | Version 1.4, date 2026-12-06, phase Task 12 | Revision History reaches 1.6 (Task 19A); the control table was not updated |
| D-2 | API_SPECIFICATION §7A.2, BACKEND_API_INVENTORY A19, A21, A23 | Staff email change 200, reactivation 200, setup link 201 only | Task 20A SR-01: 202 with an approval request for accounts holding sensitive permissions (`StaffController.java:83-127`) |
| D-3 | BACKEND_API_INVENTORY §1.3, TASK_18A §20.1 | Replays add `Idempotent-Replayed: true` on "most" endpoints | Only S21, S25, S26, A95, A124, A125, A128 add it; 8 of the 15 keyed endpoints do not (Section 12.1). The Task 20A facts mention only the inquiry |
| D-4 | TASK_18A §20.1 | Pages are `{items, page, size, total}` | `{items, page: {number, size, totalElements, totalPages}}` (`PageResponse.java`) |
| D-5 | TASK_17A §20.1 | "An `Origin` header is required" | `Origin` is checked when present; without it, only `Sec-Fetch-Site: cross-site` is refused (`OriginCheckFilter.java`) |
| D-6 | API_SPECIFICATION §3.9 | A 412 returns the current `ETag` | The 412 body carries `currentVersion`; no `ETag` header is set (`Versions.java`). A malformed `If-Match` also answers 412 |
| D-7 | API_SPECIFICATION §3.4 | Every 201 has `Location` | Several 201 responses have none (inventory M-9) |
| D-8 | API_SPECIFICATION §3.7 | Idempotency key scoped to the caller | Resource scope for A95, A124, A130, A131 (inventory M-11) |
| D-9 | BACKEND_API_INVENTORY §1.5 | 503 `TRY_AGAIN` = lock timeout | Also password-hashing saturation (SR-04, `Retry-After: 5`), order placement retry, SKU code exhaustion |
| D-10 | TASK_19A §7, §21 | "400 `INVALID_RANGE`", "`RANGE_TOO_LONG`", `INVALID_SORT` as codes | Top-level code is `VALIDATION_FAILED`; these are `errors[].code` values (`FieldErrors.invalid`). Same for `UNSUPPORTED_SORT`, `UNSUPPORTED_LOCALE`, `INVALID_FILTER`, `TOO_MANY` |
| D-11 | API_SPECIFICATION §3.1, TASK_15A §12.2 | Language from `locale`, else `Accept-Language` | `Accept-Language` is honoured only when its first tag is exactly `km` or `en` (`PublicCatalogController.choose`); regional tags fall back to Khmer |
| D-12 | API_SPECIFICATION §3.6 example | `type` is an `https://errors.<domain>/…` URI | `urn:commerce:problem:<kebab-code>` until UBD-37 |
| D-13 | TASK_16A §11, TASK_17A §7, TASK_18A §9 | Cancellation, RETURNED_TO_* not implemented; no return period | Historical statements superseded by Tasks 18A and 19A; Section 16 reflects current code |

## 19. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-08 | Initial backend–frontend integration handoff for Task 20A, derived from code and earlier task handoffs; includes SR-01 approval responses, SR-04 503, step-up behaviour and documentation differences. Draft — Pending Project Owner Review. |
| 1.1 | 2026-12-08 | AWS-01: S3 storage built, `STORAGE_UNAVAILABLE`, INVENTORY order exceptions, SES approved for customer email. |
