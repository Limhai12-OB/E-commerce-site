# API Specification

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | API-001 |
| Title | REST API Specification |
| Version | 1.8 |
| Status | Draft — Pending Technical Design Review |
| Phase | Technical System Design (Task 12) |
| Date | 2026-12-08 (first issued 2026-12-06) |
| Source baseline | Commit `5794d0e`; FR-001 v1.1; NFR-001 v1.1; PD-003 v1.0 routes; PD-004 v1.0 screens |
| Related documents | [Security Architecture](../04-system-architecture/SECURITY_ARCHITECTURE.md), [Core Workflows](../06-workflows/CORE_WORKFLOWS.md), [Data Dictionary](../05-database/DATA_DICTIONARY.md), [ADR-008](../04-system-architecture/ADR/ADR-008-api-conventions.md) |
| Approval | Not approved. Numerical limits in this document are proposed engineering targets or proposed technical values. |

## 2. Scope

This document fixes API conventions and the endpoint catalogue: 177 endpoints, of which 173 are Release 1 endpoints and the rest are deferred payment boundaries that are not registered in production. Detailed contracts are given for foundational and critical operations (Section 5); the remaining endpoints are summarized and receive full contracts in the generated OpenAPI document during their milestone.

## 3. Conventions

### 3.1 Base Paths and Audiences

| Prefix | Audience | Host | Authentication |
|---|---|---|---|
| `/api/v1/public` | Anyone; cacheable reads | Storefront host | None |
| `/api/v1/store` | Visitors, guests, registered customers | Storefront host | `__Host-sf_session` when signed in or guest-verified; anonymous otherwise |
| `/api/v1/admin` | Staff | Administrative host | `__Host-adm_session` |
| `/api/v1/internal` | Next.js image optimizer | Private network only; not routed by the load balancer | Network restriction |
| `/actuator/health` | Load balancer | Private network | None |

### 3.2 Versioning

The major version is in the path (`/v1`). Additive changes (new fields, new endpoints, new optional parameters) do not change the version. Clients ignore unknown fields. A breaking change requires `/v2` for the affected resources and a deprecation period during which both versions run; because the backend and both frontends are released by the same team, breaking changes are expected to be rare.

### 3.3 Resources and Methods

| Rule | Example |
|---|---|
| Plural nouns, kebab case | `/admin/goods-receipts` |
| Customer-facing orders addressed by public reference; staff resources by UUID | `/store/orders/7KQ4M2XD9P`, `/admin/fulfillments/{id}` |
| State changes as sub-resource actions with POST, named by the resulting fact | `/fulfillments/{id}/dispatch`, `/approvals/{id}/decision` |
| `GET` safe and cacheable only on `/public` | — |
| `PUT` replaces an editable aggregate; `PATCH` changes listed fields (JSON merge patch) | `PUT /admin/products/{id}` |
| `DELETE` only for drafts or user-owned items without history | `DELETE /store/cart/items/{id}` |

### 3.4 Status Codes

| Code | Use |
|---|---|
| 200 | Read or action returning a body |
| 201 | Created, with `Location` |
| 202 | Accepted with a neutral answer (registration, recovery, guest challenge) |
| 204 | Success without body |
| 400 | Malformed request or validation failure (`VALIDATION_FAILED` with field errors) |
| 401 | Not authenticated or wrong audience |
| 403 | Authenticated but not permitted |
| 404 | Not found, or an object the caller may not know exists |
| 409 | State conflict (`INVALID_STATE`, `INSUFFICIENT_STOCK`, `ALREADY_COLLECTED`) |
| 412 | `If-Match` version does not match (`VERSION_CONFLICT`) |
| 413 | Request or upload too large |
| 415 | Unsupported media type |
| 422 | Semantically refused: `POLICY_NOT_CONFIGURED`, `IDEMPOTENCY_KEY_REUSED`, `PRICE_CHANGED` |
| 428 | `If-Match` or `Idempotency-Key` required but missing |
| 429 | Rate limit, with `Retry-After` |
| 500 | Unexpected error (generic problem) |
| 503 | Temporary unavailability or lock timeout (`TRY_AGAIN`), with `Retry-After` |

### 3.5 Pagination, Filtering, Sorting

- Offset pages for staff lists: `page` (from 0) and `size` (default 20, maximum 100; NFR-SCL-002). Response: `items` and `page` with `number`, `size`, `totalElements`, `totalPages`.
- Cursor pages for append-only histories (movements, audit records, lifecycle events): `cursor` and `size`; response `items` and `nextCursor`.
- Filters as query parameters named after fields (`state`, `method`, `skuId`, `placedFrom`, `placedTo`); multiple values comma-separated.
- Sorting: `sort=field,asc|desc`; only documented sort fields accepted; default sort stated per endpoint.
- Storefront catalog: `q` (search), `category`, attribute filters, `sort=relevance|newest|price,asc|price,desc` (FR-STO-002, FR-STO-003).

### 3.6 Errors: RFC 9457 Problem Details

**Selected:** RFC 9457 `application/problem+json` through Spring's `ProblemDetail` support, with extension members.

```json
{
  "type": "https://errors.<domain>/insufficient-stock",
  "title": "Insufficient stock",
  "status": 409,
  "detail": "Some items are no longer available in the requested quantity.",
  "instance": "/api/v1/store/orders",
  "code": "INSUFFICIENT_STOCK",
  "correlationId": "01JF3M8Z6Q4V7W2K9T5R8YB3NC",
  "errors": [
    { "field": "lines[1].quantity", "code": "INSUFFICIENT_STOCK", "params": { "skuId": "0193b1d2-…", "available": 1 } }
  ]
}
```

| Rule | Design |
|---|---|
| Stable codes | `code` and `errors[].code` are stable `UPPER_SNAKE` codes that the frontends translate (FR-LOC-005) |
| Localization | `title` and `detail` are English fallbacks; the storefront shows its own Khmer or English message for the code |
| Redaction | No stack traces, exception class names, SQL, internal hostnames, or other users' data (NFR-SEC-024); 500 responses carry only a generic title and the correlation identifier |
| Enumeration | Authentication, recovery, and guest access failures use one neutral code (`NOT_VERIFIED`) |

**As implemented:** the problem `type` is `urn:commerce:problem:<code>`, with the code in lower case and `_` replaced by `-` (for example `urn:commerce:problem:insufficient-stock`), until the business domain is decided (UBD-37). The prefix is the setting `app.problem.type-base-uri` (Task 13 deviation 8).

### 3.7 Headers

| Header | Direction | Use |
|---|---|---|
| `X-Request-Id` | Both | Correlation identifier; accepted if well formed, otherwise generated; returned on every response and logged (NFR-OBS-001) |
| `Idempotency-Key` | Request | Required on endpoints marked "Key" in Section 6; 16 to 100 characters; scoped to the caller; stored 24 hours (proposed) |
| `If-Match` | Request | Required on endpoints marked "Version"; value is the entity `ETag` (`"v<version>"`) |
| `ETag` | Response | Entity version of editable staff resources |
| `X-XSRF-TOKEN` | Request | CSRF token on all state-changing requests |
| `Accept-Language` | Request | `km` or `en`; used for localized content when the path has no locale; the storefront sends it explicitly |
| `Retry-After` | Response | With 429 and 503 |

### 3.8 Validation

- Bean Validation annotations on request DTOs; domain invariants in the domain model; database constraints as the last line.
- The same rules are expressed as Zod schemas in `packages/validation` for forms; the backend remains authoritative and its field errors are mapped onto the form fields.
- Unknown JSON properties are rejected on administrative write requests to catch client mistakes.
- Text inputs are trimmed and normalized to Unicode NFC; Khmer and English are accepted in all free-text fields (FR-LOC-010).
- Request body size: 1 MB for JSON (proposed technical value); 10 MB for image uploads (TGT-29, proposed); 5 MB for import CSV files (proposed technical value).

### 3.9 Concurrency

Staff updates of editable resources require `If-Match`; a mismatch returns 412, and the dashboard asks the user to reload (NFR-REL-005). **As implemented** (`shared/web/Versions.java`): a missing `If-Match` answers 428 `PRECONDITION_REQUIRED`; a malformed value (anything other than `"v<number>"`, optionally weak) answers 412 `VERSION_CONFLICT`; a stale version answers 412 `VERSION_CONFLICT` with `currentVersion` (for example `"v7"`) in the problem body and no `ETag` header. State-changing actions are protected by state guards and return 409 `INVALID_STATE` with the current state when the transition is no longer allowed.

### 3.10 Localization of Content

Public catalog responses include both languages only where the page needs them; otherwise the `locale` query parameter (`km` or `en`) selects the language. Missing translations are reported as missing (`null` with `translationMissing: true`), never silently replaced (FR-LOC-004). **As implemented** for the public catalog (`PublicCatalogController.choose`): `locale` wins when given, and a value other than `km` or `en` answers 400 `UNSUPPORTED_LOCALE` (for example `?locale=fr`). Without it, `Accept-Language` is used only when its first tag is exactly `km` or `en`; anything else, including `en-US` or `fr`, gives Khmer. Monetary values are objects `{ "amount": "12.50", "currency": "USD" }` with the amount as a decimal string, never a floating-point number.

## 4. API Security

| Control | Design |
|---|---|
| Object-level access | Store endpoints derive the customer from the session, never from a path or body parameter; guest endpoints use only the order in the verified scope; staff endpoints check permission, then object rules (NFR-SEC-015) |
| Guest scope | Only `/store/guest-orders/current/**` accepts the guest scope; it cannot list or address other orders |
| Staff permissions | Every `/admin` endpoint states its permission in Section 6; the default for an undeclared endpoint is refusal |
| Sensitive operations | Executed only through `/admin/approvals/{id}/execution` after an independent decision |
| Request limits | Body size limits (Section 3.8); maximum page size 100; maximum 50 lines per order and 99 units per line (proposed technical values pending business review) |
| Uploads | Multipart only on media and import endpoints; type and size checks (Security Architecture Section 10) |
| Rate limiting | Application throttles on authentication, recovery, guest challenges, the contact form, and pickup code lookup; edge rules for general traffic; values are the proposed targets TGT-17 and TGT-18 or set at operational readiness |
| Error redaction | Section 3.6 |

## 5. Detailed Contracts

### 5.1 Customer Sign-In

```http
POST /api/v1/store/auth/sessions
Content-Type: application/json
X-XSRF-TOKEN: <token>

{ "email": "customer@example.test", "password": "••••••••" }
```

| Outcome | Response |
|---|---|
| Success | 204; `Set-Cookie: __Host-sf_session=…; Path=/; Secure; HttpOnly; SameSite=Lax`; new CSRF token cookie |
| Wrong email or password | 401 `NOT_VERIFIED` (same for both) |
| Throttled | 429 with `Retry-After` |

Requirements: FR-ACC-003, NFR-SEC-004, NFR-SEC-005, NFR-SEC-009.

### 5.2 Add to Cart

```http
POST /api/v1/store/cart/items
Content-Type: application/json

{ "skuId": "0193b1d2-6c1e-7a4b-9f00-3c2d1e0f4a55", "quantity": 2 }
```

Response 200: the full cart.

```json
{
  "id": "0193b1d3-…",
  "lines": [
    {
      "id": "0193b1d4-…",
      "skuId": "0193b1d2-…",
      "productName": { "km": "…", "en": "Cotton shirt" },
      "options": [{ "name": { "km": "…", "en": "Size" }, "value": { "km": "…", "en": "M" } }],
      "quantity": 2,
      "unitPrice": { "amount": "12.50", "currency": "USD" },
      "lineTotal": { "amount": "25.00", "currency": "USD" },
      "availability": "AVAILABLE",
      "issues": []
    }
  ],
  "subtotal": { "amount": "25.00", "currency": "USD" }
}
```

A guest without a cart cookie receives a new `__Host-sf_cart` cookie. Availability values: `AVAILABLE`, `LIMITED` (with available quantity), `UNAVAILABLE`. Adding to the cart reserves nothing (FR-INV-015, AC-INV-004). Errors: 404 SKU not purchasable, 400 quantity invalid.

### 5.3 Checkout Quote

`POST /api/v1/store/checkout/quotes` validates the current cart with the chosen fulfillment method and address, and returns totals, the delivery charge, the estimate, available payment methods, and issues (price changes, unavailable lines, area not served, policy not configured). It writes nothing. The storefront calls it when the review step opens and shows the result before placement (FR-CHK-013, FR-CHK-015).

### 5.4 Place Order

```http
POST /api/v1/store/orders
Content-Type: application/json
Idempotency-Key: 5f0c8e3a-2b7d-4c61-9a1e-7d2f3b4c5a6e
X-XSRF-TOKEN: <token>

{
  "cartId": "0193b1d3-…",
  "expectedTotal": { "amount": "27.00", "currency": "USD" },
  "contact": { "name": "…", "phone": "+855 12 345 678", "email": "customer@example.test" },
  "fulfillment": {
    "method": "DELIVERY",
    "address": { "recipientName": "…", "recipientPhone": "+855 12 345 678", "addressLine": "…", "commune": "…", "district": "…", "province": "Phnom Penh", "landmark": "…" }
  },
  "paymentMethod": "<approved method code>",
  "termsAccepted": true,
  "locale": "km"
}
```

Response 201, `Location: /api/v1/store/orders/7KQ4M2XD9P` (or the guest equivalent):

```json
{
  "reference": "7KQ4-M2XD-9P",
  "state": "PLACED",
  "payment": { "state": "AWAITING_PAYMENT", "method": "<approved method code>" },
  "fulfillment": { "method": "DELIVERY", "state": null },
  "total": { "amount": "27.00", "currency": "USD" },
  "placedAt": "2027-03-01T03:15:42Z"
}
```

| Error | Status, code |
|---|---|
| Cart empty or not the caller's | 404 `CART_NOT_FOUND` |
| Total differs from `expectedTotal` (price or charge changed) | 422 `PRICE_CHANGED` with the new quote |
| A line short of stock or on sales hold | 409 `INSUFFICIENT_STOCK` with the lines |
| Address outside the service area | 422 `AREA_NOT_SERVED` |
| Delivery pricing, payment method, terms, or pickup location not configured | 422 `POLICY_NOT_CONFIGURED` |
| Same key, different body | 422 `IDEMPOTENCY_KEY_REUSED` |
| Lock timeout | 503 `TRY_AGAIN` (resubmit with the same key) |

Idempotency: a repeat with the same key and body returns the same 201 response. Requirements: FR-CHK-015 to FR-CHK-019, FR-ORD-001, NFR-REL-001, NFR-REL-002; workflow WF-07.

### 5.5 Guest Verification

```http
POST /api/v1/store/guest-access/challenges
{ "orderReference": "7KQ4-M2XD-9P", "contact": "+855 12 345 678" }
```

Response 202 always: `{ "challenge": "<opaque handle>", "retryAfterSeconds": 60 }`.

```http
POST /api/v1/store/guest-access/verifications
{ "challenge": "<opaque handle>", "code": "48302917" }
```

Response 204 with a rotated session that carries the guest scope; or 400 `NOT_VERIFIED`; or 429. Then `GET /api/v1/store/guest-orders/current` returns the order details, including the pickup code when the order is ready for pickup. Requirements: FR-ACC-009, NFR-SEC-033; workflow WF-03.

### 5.6 Dispatch

```http
POST /api/v1/admin/fulfillments/{id}/dispatch
X-XSRF-TOKEN: <token>
{ "note": "optional" }
```

Response 200: fulfillment with `state: "OUT_FOR_DELIVERY"`, `stockDeductedAt`, current attempt. Errors: 409 `INVALID_STATE` (not ASSIGNED, already dispatched, order cancelled), 422 `PAYMENT_NOT_ESTABLISHED` (Conditional rule), 403. Idempotency: state guard; a repeat returns 409 with the current state and no effect. Requirements: FR-DLV-005, FR-INV-021; workflow WF-11.

### 5.7 Pickup Code Verification and Collection

```http
POST /api/v1/admin/pickups/code-verifications
{ "code": "4830 2917", "fulfillmentId": "optional, when the order is already open" }
```

Response 200:

```json
{
  "fulfillmentId": "0193…",
  "orderReference": "7KQ4-M2XD-9P",
  "customerName": "…",
  "lines": [{ "productName": "Cotton shirt", "options": "M", "quantity": 2 }],
  "payment": { "state": "PAID" },
  "verificationToken": "<short-lived token bound to this staff session and order>"
}
```

Errors: 400 `CODE_NOT_MATCHED` (failure counted; flag after 5 for an order, TGT-20 proposed), 409 `ALREADY_COLLECTED` with date and staff name.

```http
POST /api/v1/admin/pickups/{fulfillmentId}/collection
{ "verificationToken": "…", "collectorName": "optional" }
```

Response 200 with `state: "COLLECTED"`. Errors: 409 `ALREADY_COLLECTED`, 409 `INVALID_STATE`, 422 `PAYMENT_NOT_ESTABLISHED`, 400 `VERIFICATION_EXPIRED`. Requirements: FR-PUP-006, FR-PUP-007; workflow WF-13.

### 5.8 Stock Adjustment and Approval

```http
POST /api/v1/admin/stock-adjustments
Idempotency-Key: …
{ "skuId": "…", "bucket": "SELLABLE", "quantityDelta": -5, "reason": "Count shortfall", "stockCountId": "…" }
```

Response 201: adjustment with `state: "PENDING_APPROVAL"` and `approvalRequestId`.

```http
POST /api/v1/admin/approvals/{id}/decision
{ "decision": "APPROVE", "reason": "Verified against count sheet" }
```

Response 200 with `state: "APPROVED"`. Errors: 403 `SELF_APPROVAL_NOT_ALLOWED`, 403 missing permission, 409 `INVALID_STATE`, 400 reason missing on rejection.

```http
POST /api/v1/admin/approvals/{id}/execution
```

Response 200 with `state: "EXECUTED"` and the result, or 403 `APPROVER_CANNOT_EXECUTE`, or 409 `BLOCKED_BY_RESERVATIONS` (request stays approved). Since AWS-01 the 409 problem also carries `affectedOrders` (number of orders holding reservations for the SKU at the location), and each affected order receives one order exception with `source: "INVENTORY"` and `stockAdjustmentId` (EP-ORD-08). Executing again after the exceptions are resolved applies the reduction if it now fits; repeated refusals do not duplicate exceptions. Requirements: FR-INV-009 to FR-INV-011, FR-STA-007, AC-INV-008; workflow WF-16.

### 5.9 Staff Identity

`GET /api/v1/admin/me` returns the staff member's name, roles, permission codes, second-factor state, and session expiry. The dashboard uses it to build navigation; the backend does not rely on it.

## 6. Endpoint Catalogue

Columns: identifier, method, path, purpose, authorization (permission codes in code format), notes (Key = `Idempotency-Key` required; Version = `If-Match` required), and requirements. Paths use `{id}` for UUIDs and `{reference}` for public order references.

### 6.1 Authentication and Session

| ID | Method | Path | Purpose | Authorization | Notes | Requirements |
|---|---|---|---|---|---|---|
| EP-AUT-01 | POST | `/api/v1/store/auth/registrations` | Register a customer account | Public, throttled | 202 neutral | FR-ACC-001 |
| EP-AUT-02 | POST | `/api/v1/store/auth/sessions` | Customer sign-in | Public, throttled | — | FR-ACC-003 |
| EP-AUT-03 | DELETE | `/api/v1/store/auth/sessions/current` | Customer sign-out | Customer | — | FR-ACC-003 |
| EP-AUT-04 | POST | `/api/v1/store/auth/recovery-requests` | Request account recovery | Public, throttled | 202 neutral; channel Conditional (UBD-25) | FR-ACC-004 |
| EP-AUT-05 | POST | `/api/v1/store/auth/recovery-completions` | Complete recovery with token or code and new password | Public, throttled | Ends all sessions | FR-ACC-004 |
| EP-AUT-06 | POST | `/api/v1/store/auth/contact-verifications` | Verify the registered contact detail | Customer | Conditional (FR-ACC-002) | FR-ACC-002, FR-ACC-011 |
| EP-AUT-07 | GET | `/api/v1/store/session` | Session summary and CSRF token | Public | — | NFR-SEC-020 |
| EP-AUT-08 | POST | `/api/v1/admin/auth/sessions` | Staff sign-in (first factor) | Public, throttled | — | FR-STA-001 |
| EP-AUT-09 | POST | `/api/v1/admin/auth/sessions/current/second-factor` | Staff second factor | Staff, pending second factor | When enabled (NFR-SEC-008) | NFR-SEC-008 |
| EP-AUT-10 | DELETE | `/api/v1/admin/auth/sessions/current` | Staff sign-out | Staff | — | FR-ADM-001 |
| EP-AUT-11 | GET | `/api/v1/admin/me` | Staff profile and permissions | Staff | — | FR-ADM-001 |
| EP-AUT-12 | POST | `/api/v1/admin/me/second-factor-enrollment` | Enroll TOTP | Staff | — | NFR-SEC-008 |
| EP-AUT-13 | POST | `/api/v1/admin/me/password` | Change own password | Staff | Ends other sessions | NFR-SEC-012 |

### 6.2 Customer Accounts

| ID | Method | Path | Purpose | Authorization | Notes | Requirements |
|---|---|---|---|---|---|---|
| EP-ACC-01 | GET | `/api/v1/store/account` | Own profile | Customer | — | FR-ACC-005 |
| EP-ACC-02 | PATCH | `/api/v1/store/account` | Update own profile | Customer | — | FR-ACC-005 |
| EP-ACC-03 | POST | `/api/v1/store/account/password` | Change password | Customer | Ends other sessions | NFR-SEC-012 |
| EP-ACC-04 | GET | `/api/v1/store/account/addresses` | List saved addresses | Customer | — | FR-ACC-006 |
| EP-ACC-05 | POST | `/api/v1/store/account/addresses` | Add an address | Customer | — | FR-ACC-006 |
| EP-ACC-06 | PUT | `/api/v1/store/account/addresses/{id}` | Edit an address | Customer, owner | — | FR-ACC-006 |
| EP-ACC-07 | DELETE | `/api/v1/store/account/addresses/{id}` | Delete an address | Customer, owner | Orders keep snapshots | FR-ACC-006 |
| EP-ACC-08 | POST | `/api/v1/store/account/closure` | Close own account | Customer | Password confirmation | FR-ACC-013 |
| EP-ACC-09 | GET | `/api/v1/store/account/notifications` | In-app notifications | Customer | — | FR-NOT-007 |
| EP-ACC-10 | POST | `/api/v1/store/account/notifications/{id}/read` | Mark read | Customer, owner | — | FR-NOT-007 |
| EP-CUS-01 | GET | `/api/v1/admin/customers` | Search customers | `CUSTOMER_VIEW` | Access recorded | FR-ADM-004 |
| EP-CUS-02 | GET | `/api/v1/admin/customers/{id}` | Customer details | `CUSTOMER_VIEW` | Access recorded (NFR-PRV-003) | FR-ADM-004 |
| EP-CUS-03 | PATCH | `/api/v1/admin/customers/{id}` | Correct customer details | `CUSTOMER_EDIT` | Version; audited | FR-ACC-005 |
| EP-CUS-04 | POST | `/api/v1/admin/customers/{id}/closure` | Close an account | `CUSTOMER_EDIT` | Reason | FR-ACC-013 |
| EP-CUS-05 | POST | `/api/v1/admin/customers/{id}/password-reset` | Force reset and end sessions | `CUSTOMER_EDIT` | Reason | NFR-SEC-007 |

### 6.3 Staff, Roles, Permissions, Approvals

| ID | Method | Path | Purpose | Authorization | Notes | Requirements |
|---|---|---|---|---|---|---|
| EP-STF-01 | GET | `/api/v1/admin/staff` | List staff | `STAFF_MANAGE` | — | FR-STA-002 |
| EP-STF-02 | POST | `/api/v1/admin/staff` | Create staff account (no roles) | `STAFF_MANAGE` | Key; setup link | FR-STA-001 |
| EP-STF-03 | GET | `/api/v1/admin/staff/{id}` | Staff details | `STAFF_MANAGE` | — | FR-STA-002 |
| EP-STF-04 | PATCH | `/api/v1/admin/staff/{id}` | Edit name or email | `STAFF_MANAGE` | Version | FR-STA-002 |
| EP-STF-05 | POST | `/api/v1/admin/staff/{id}/deactivation` | Disable and end sessions | `STAFF_MANAGE` | Reason | FR-STA-002 |
| EP-STF-06 | POST | `/api/v1/admin/staff/{id}/role-change-requests` | Request role grant or removal | `STAFF_MANAGE` | Grants need approval; removals apply at once | FR-STA-003, FR-STA-004 |
| EP-STF-07 | POST | `/api/v1/admin/staff/{id}/second-factor-reset-requests` | Request second factor reset | `STAFF_MANAGE` | Approval STAFF_MFA_RESET | NFR-SEC-008 |
| EP-ROL-01 | GET | `/api/v1/admin/roles` | List roles | `STAFF_MANAGE` | — | FR-STA-005 |
| EP-ROL-02 | POST | `/api/v1/admin/roles` | Create a role without permissions | `STAFF_MANAGE` | — | FR-STA-005 |
| EP-ROL-03 | PUT | `/api/v1/admin/roles/{id}/permissions` | Change role permissions | `STAFF_MANAGE` | Additions through approval | FR-STA-005 |
| EP-ROL-04 | GET | `/api/v1/admin/permissions` | Permission catalogue | `STAFF_MANAGE` | — | FR-STA-006 |
| EP-ROL-05 | GET | `/api/v1/admin/approval-policies` | Sensitive operation policies | `STAFF_MANAGE` | — | FR-STA-005 |
| EP-ROL-06 | POST | `/api/v1/admin/approval-policies/{operationType}/change-requests` | Request a policy change | `STAFF_MANAGE` | Approval APPROVAL_POLICY_CHANGE | FR-STA-005 |
| EP-ROL-07 | POST | `/api/v1/admin/oversight-arrangements` | Configure oversight arrangement | `OVERSIGHT_CONFIGURE` | Conditional (BA-A02) | FR-STA-008 |
| EP-ROL-08 | POST | `/api/v1/admin/oversight-arrangements/{id}/end` | End an arrangement | `OVERSIGHT_CONFIGURE` | — | FR-STA-008 |
| EP-APR-01 | GET | `/api/v1/admin/approvals` | Approval requests visible to the caller | Staff with any approve or execute permission | Filters: state, type | FR-STA-007 |
| EP-APR-02 | GET | `/api/v1/admin/approvals/{id}` | Request with proposal | Requester, eligible approver or executor | — | FR-STA-007 |
| EP-APR-03 | POST | `/api/v1/admin/approvals/{id}/decision` | Approve or reject | Policy approve permission; not the requester | Reason on rejection | FR-STA-007, FR-STA-011 |
| EP-APR-04 | POST | `/api/v1/admin/approvals/{id}/execution` | Execute approved operation | Policy execute permission; not the approver | — | FR-STA-007 |
| EP-APR-05 | POST | `/api/v1/admin/approvals/{id}/withdrawal` | Withdraw own pending request | Requester | — | FR-STA-007 |

### 6.4 Catalog

| ID | Method | Path | Purpose | Authorization | Notes | Requirements |
|---|---|---|---|---|---|---|
| EP-CAT-01 | GET | `/api/v1/public/categories` | Category tree in a locale | Public | Cacheable | FR-STO-001 |
| EP-CAT-02 | GET | `/api/v1/admin/categories` | Category tree for editing | `CATALOG_MANAGE` | — | FR-CAT-002 |
| EP-CAT-03 | POST | `/api/v1/admin/categories` | Create category | `CATALOG_MANAGE` | — | FR-CAT-002 |
| EP-CAT-04 | PUT | `/api/v1/admin/categories/{id}` | Edit category, translations, position | `CATALOG_MANAGE` | Version | FR-CAT-002 |
| EP-CAT-05 | DELETE | `/api/v1/admin/categories/{id}` | Delete an empty category | `CATALOG_MANAGE` | Refused when products or children exist | FR-CAT-002 |
| EP-PRD-01 | GET | `/api/v1/public/products` | Listing, search, filters, sort | Public | Cacheable briefly | FR-STO-001 to FR-STO-003 |
| EP-PRD-02 | GET | `/api/v1/public/products/{slug}` | Product details with SKUs | Public | — | FR-STO-004 |
| EP-PRD-03 | GET | `/api/v1/public/availability` | Current availability for SKUs | Public | Not cached | FR-STO-005 |
| EP-PRD-04 | GET | `/api/v1/admin/products` | Product list | `CATALOG_MANAGE` | Filters: state, category | FR-CAT-003 |
| EP-PRD-05 | POST | `/api/v1/admin/products` | Create draft product | `CATALOG_MANAGE` | — | FR-CAT-003 |
| EP-PRD-06 | GET | `/api/v1/admin/products/{id}` | Product editor data | `CATALOG_MANAGE` | — | FR-CAT-003 |
| EP-PRD-07 | PUT | `/api/v1/admin/products/{id}` | Save product, translations, categories | `CATALOG_MANAGE` | Version | FR-CAT-003, FR-LOC-006 |
| EP-PRD-08 | POST | `/api/v1/admin/products/{id}/publication` | Publish | `CATALOG_MANAGE` | Completeness check | FR-CAT-006, FR-CAT-007 |
| EP-PRD-09 | POST | `/api/v1/admin/products/{id}/withdrawal` | Withdraw from sale | `CATALOG_MANAGE` | — | FR-CAT-006 |
| EP-PRD-10 | POST | `/api/v1/admin/products/{id}/archival` | Archive | `CATALOG_MANAGE` | — | FR-CAT-009 |
| EP-SKU-01 | PUT | `/api/v1/admin/products/{id}/options` | Define variant options and values | `CATALOG_MANAGE` | Version | FR-CAT-004 |
| EP-SKU-02 | POST | `/api/v1/admin/products/{id}/skus` | Create SKU | `CATALOG_MANAGE` | Unique code | FR-CAT-004 |
| EP-SKU-03 | PATCH | `/api/v1/admin/skus/{id}` | Activate, deactivate, low-stock level | `CATALOG_MANAGE` | Version | FR-CAT-010, FR-INV-006 |
| EP-SKU-04 | POST | `/api/v1/admin/skus/{id}/price-changes` | Change price | `PRICE_CHANGE` | Audited with previous value | FR-CAT-011 |
| EP-SKU-05 | POST | `/api/v1/admin/skus/{id}/code-corrections` | Correct a SKU code | `CATALOG_MANAGE` | Reason; orders keep the old code | FR-CAT-005 |
| EP-MED-01 | POST | `/api/v1/admin/products/{id}/media` | Upload image (multipart) | `CATALOG_MANAGE` | 10 MB (TGT-29, proposed) | FR-CAT-008, NFR-SEC-021 |
| EP-MED-02 | PATCH | `/api/v1/admin/media/{id}` | Alternative text, position, variant link | `CATALOG_MANAGE` | — | NFR-ACC-005 |
| EP-MED-03 | DELETE | `/api/v1/admin/media/{id}` | Remove image | `CATALOG_MANAGE` | — | FR-CAT-008 |
| EP-MED-04 | GET | `/api/v1/internal/media/{id}/original` | Original for the image optimizer | Private network only | Not routed publicly | NFR-PER-004 |

Supplier records are Release 2 (FR-SUP-006); Release 1 has no supplier endpoints. Goods receipts record their source as text.

### 6.5 Inventory

| ID | Method | Path | Purpose | Authorization | Notes | Requirements |
|---|---|---|---|---|---|---|
| EP-INV-01 | GET | `/api/v1/admin/inventory` | Stock overview: sellable, reserved, available, damaged, returned, hold, low stock | `INVENTORY_VIEW` | Filters | FR-INV-005, FR-INV-006 |
| EP-INV-02 | GET | `/api/v1/admin/inventory/{skuId}` | SKU stock record with reservations | `INVENTORY_VIEW` | — | FR-INV-005 |
| EP-INV-03 | GET | `/api/v1/admin/inventory/{skuId}/movements` | Movement history | `INVENTORY_VIEW` | Cursor | FR-INV-003 |
| EP-INV-04 | GET | `/api/v1/admin/inventory/ledger-check` | Compare balances with movements | `INVENTORY_VIEW` | Read only | FR-INV-004 |
| EP-INV-05 | POST | `/api/v1/admin/inventory-locations` | Create the inventory location at setup | `SETTINGS_MANAGE` | One active location | FR-INV-001 |
| EP-INV-06 | GET | `/api/v1/admin/allocation-transfers` | Transfer history | `INVENTORY_VIEW` | — | FR-INV-007 |
| EP-INV-07 | POST | `/api/v1/admin/allocation-transfers` | Request or record a transfer | `TRANSFER_REQUEST` or `TRANSFER_RECORD` | Key; refused until UBD-61 policy set | FR-INV-007, FR-INV-008 |
| EP-RCV-01 | GET | `/api/v1/admin/goods-receipts` | Receipt list | `INVENTORY_VIEW` | — | FR-SUP-003 |
| EP-RCV-02 | POST | `/api/v1/admin/goods-receipts` | Create draft receipt | `INVENTORY_RECEIVE` | Key | FR-SUP-001 |
| EP-RCV-03 | GET | `/api/v1/admin/goods-receipts/{id}` | Receipt details | `INVENTORY_VIEW` | — | FR-SUP-003 |
| EP-RCV-04 | PUT | `/api/v1/admin/goods-receipts/{id}` | Edit draft lines | `INVENTORY_RECEIVE` | Version | FR-SUP-002, FR-SUP-004 |
| EP-RCV-05 | POST | `/api/v1/admin/goods-receipts/{id}/confirmation` | Confirm once; stock increases | `INVENTORY_RECEIVE` | State guard | FR-SUP-005 |
| EP-ADJ-01 | GET | `/api/v1/admin/stock-adjustments` | Adjustment list | `INVENTORY_VIEW` | — | FR-INV-009 |
| EP-ADJ-02 | POST | `/api/v1/admin/stock-adjustments` | Request adjustment | `ADJUSTMENT_REQUEST` | Key; reason required | FR-INV-009 |
| EP-ADJ-03 | GET | `/api/v1/admin/stock-adjustments/{id}` | Adjustment with approval state | `INVENTORY_VIEW` | — | FR-INV-010 |
| EP-REC-01 | POST | `/api/v1/admin/stock-counts` | Record a physical count | `INVENTORY_COUNT` | Key | FR-INV-012 |
| EP-REC-02 | GET | `/api/v1/admin/stock-counts` | Counts and open discrepancies | `INVENTORY_VIEW` | — | FR-INV-012 |
| EP-REC-03 | GET | `/api/v1/admin/stock-counts/{id}` | Count with affected orders | `INVENTORY_VIEW` | — | NFR-INT-009 |
| EP-REC-04 | POST | `/api/v1/admin/stock-counts/{id}/resolution` | Record resolution | `INVENTORY_COUNT` | Reason | NFR-INT-009 |
| EP-REC-05 | POST | `/api/v1/admin/sales-holds` | Place sales hold | `SALES_HOLD_MANAGE` | Conditional (BA-A05) | FR-INV-024 |
| EP-REC-06 | POST | `/api/v1/admin/sales-holds/{id}/lift` | Lift sales hold | `SALES_HOLD_MANAGE` | Reason | FR-INV-024 |

### 6.6 Cart, Checkout, Orders

| ID | Method | Path | Purpose | Authorization | Notes | Requirements |
|---|---|---|---|---|---|---|
| EP-CRT-01 | GET | `/api/v1/store/cart` | Current cart, rechecked | Cart owner | — | FR-CHK-003, FR-CHK-004 |
| EP-CRT-02 | POST | `/api/v1/store/cart/items` | Add item | Visitor | — | FR-CHK-001 |
| EP-CRT-03 | PATCH | `/api/v1/store/cart/items/{id}` | Change quantity | Cart owner | — | FR-CHK-002 |
| EP-CRT-04 | DELETE | `/api/v1/store/cart/items/{id}` | Remove item | Cart owner | — | FR-CHK-002 |
| EP-CHK-01 | GET | `/api/v1/store/checkout/options` | Fulfillment methods, pickup location, payment methods, estimates | Visitor | Only configured options | FR-CHK-008, FR-CHK-010 to FR-CHK-012 |
| EP-CHK-02 | POST | `/api/v1/store/checkout/quotes` | Validate and total without writing | Cart owner | — | FR-CHK-013 to FR-CHK-015 |
| EP-CHK-03 | POST | `/api/v1/store/orders` | Place order | Cart owner | Key | FR-CHK-017, FR-CHK-018 |
| EP-ORD-01 | GET | `/api/v1/store/orders` | Own orders | Customer | — | FR-ACC-007 |
| EP-ORD-02 | GET | `/api/v1/store/orders/{reference}` | Own order details with separate statuses and pickup code | Customer, owner | 404 for others | FR-STO-006, FR-ORD-006 |
| EP-ORD-03 | POST | `/api/v1/store/orders/{reference}/cancellation-requests` | Request cancellation | Customer, owner | Key | FR-RET-001 |
| EP-ORD-04 | POST | `/api/v1/store/orders/{reference}/return-requests` | Request return | Customer, owner | Key; Conditional (UBD-20) | FR-RET-007 |
| EP-GST-01 | POST | `/api/v1/store/guest-access/challenges` | Start guest verification | Public, throttled | 202 neutral | FR-ACC-009 |
| EP-GST-02 | POST | `/api/v1/store/guest-access/verifications` | Verify the code | Public, throttled | Rotates session | FR-ACC-009 |
| EP-GST-03 | GET | `/api/v1/store/guest-orders/current` | Verified guest order details | Guest scope | — | FR-ACC-009, FR-STO-006 |
| EP-GST-04 | POST | `/api/v1/store/guest-orders/current/cancellation-requests` | Guest cancellation request | Guest scope | Key | FR-ACC-010 |
| EP-GST-05 | POST | `/api/v1/store/guest-orders/current/return-requests` | Guest return request | Guest scope | Key; Conditional (UBD-20) | FR-ACC-010 |
| EP-GST-06 | DELETE | `/api/v1/store/guest-access/current` | End guest access | Guest scope | — | NFR-SEC-033 |
| EP-ORD-05 | GET | `/api/v1/admin/orders` | Search orders | `ORDER_VIEW` | Filters; page size 100 maximum | FR-ORD-010 |
| EP-ORD-06 | GET | `/api/v1/admin/orders/{reference}` | Order details with all lifecycles and history | `ORDER_VIEW` | — | FR-ORD-007, FR-ORD-012 |
| EP-ORD-07 | POST | `/api/v1/admin/orders/{reference}/confirmation` | Confirm when the rule needs staff | `ORDER_MANAGE` | Conditional (UBD-56) | FR-ORD-005 |
| EP-ORD-08 | GET | `/api/v1/admin/order-exceptions` | Open exceptions | `ORDER_VIEW` | — | FR-ORD-011 |
| EP-ORD-09 | POST | `/api/v1/admin/order-exceptions` | Raise exception | `ORDER_MANAGE` | — | FR-ORD-011 |
| EP-ORD-10 | POST | `/api/v1/admin/order-exceptions/{id}/resolution` | Resolve exception | `ORDER_MANAGE` | Reason | FR-ORD-011 |
| EP-ORD-11 | POST | `/api/v1/admin/orders/{reference}/offline-payments` | Record cash on delivery or pay-at-pickup collection | `PAYMENT_RECORD` | Conditional (UBD-19); Key | FR-PAY-011 |

### 6.7 Fulfillment

| ID | Method | Path | Purpose | Authorization | Notes | Requirements |
|---|---|---|---|---|---|---|
| EP-FUL-01 | GET | `/api/v1/admin/fulfillments` | Delivery or pickup queue by state, waiting time | `ORDER_VIEW` | Filter `method` | FR-DLV-012, FR-PUP-008, FR-PUP-009 |
| EP-FUL-02 | GET | `/api/v1/admin/fulfillments/{id}` | Fulfillment details | `ORDER_VIEW` | — | FR-DLV-006 |
| EP-FUL-03 | POST | `/api/v1/admin/fulfillments/{id}/preparation` | Mark delivery order prepared | `FULFILLMENT_MANAGE` | State guard | FR-DLV-002 |
| EP-DLV-01 | POST | `/api/v1/admin/fulfillments/{id}/assignment` | Assign delivery party | `FULFILLMENT_MANAGE` | — | FR-DLV-003 |
| EP-DLV-02 | POST | `/api/v1/admin/fulfillments/{id}/dispatch` | Dispatch and deduct | `FULFILLMENT_MANAGE` | State guard | FR-DLV-005, FR-INV-021 |
| EP-DLV-03 | POST | `/api/v1/admin/fulfillments/{id}/delivery-outcome` | Record delivered or failed | `FULFILLMENT_MANAGE` | Reason when failed | FR-DLV-007, FR-DLV-008 |
| EP-DLV-04 | POST | `/api/v1/admin/fulfillments/{id}/reschedule` | Reschedule after failure | `FULFILLMENT_MANAGE` | Limit Conditional (UBD-19) | FR-DLV-009 |
| EP-DLV-05 | GET | `/api/v1/admin/delivery-parties` | Delivery parties | `FULFILLMENT_MANAGE` | — | FR-DLV-004 |
| EP-DLV-06 | POST | `/api/v1/admin/delivery-parties` | Add party | `FULFILLMENT_MANAGE` | — | FR-DLV-004 |
| EP-DLV-07 | PUT | `/api/v1/admin/delivery-parties/{id}` | Edit or deactivate party | `FULFILLMENT_MANAGE` | Version | FR-DLV-004 |
| EP-DLV-08 | GET | `/api/v1/admin/delivery-parties/{id}/report` | Deliveries per party | `FULFILLMENT_MANAGE` | Cash columns Conditional | FR-DLV-011 |
| EP-PUP-01 | POST | `/api/v1/admin/fulfillments/{id}/ready` | Mark ready for pickup; issue code | `FULFILLMENT_MANAGE` | State guard | FR-PUP-004, FR-PUP-005 |
| EP-PUP-02 | POST | `/api/v1/admin/pickups/code-verifications` | Verify a presented code | `PICKUP_HANDOVER` | Throttled per staff session | FR-PUP-006 |
| EP-PUP-03 | POST | `/api/v1/admin/pickups/{id}/collection` | Confirm collection once | `PICKUP_HANDOVER` | Verification token | FR-PUP-006, FR-PUP-007 |
| EP-PUP-04 | POST | `/api/v1/admin/pickups/{id}/reminders` | Send reminder | `FULFILLMENT_MANAGE` | Records staff and time | FR-PUP-011 |
| EP-PUP-05 | POST | `/api/v1/admin/pickups/{id}/reviews` | Record review: keep waiting | `FULFILLMENT_MANAGE` | Cancellation goes through EP-CAN-03 | FR-PUP-012 |

### 6.8 Cancellation and Returns

| ID | Method | Path | Purpose | Authorization | Notes | Requirements |
|---|---|---|---|---|---|---|
| EP-CAN-01 | GET | `/api/v1/admin/cancellation-requests` | Open requests | `ORDER_VIEW` | — | FR-RET-004 |
| EP-CAN-02 | POST | `/api/v1/admin/cancellation-requests/{id}/decision` | Approve and execute, or reject | `CANCELLATION_DECIDE` | Reason | FR-RET-004, FR-RET-005 |
| EP-CAN-03 | POST | `/api/v1/admin/orders/{reference}/cancellation` | Staff cancellation (failed delivery, uncollected review) | `CANCELLATION_DECIDE` | Key; reason; source | FR-DLV-008, FR-PUP-012 |
| EP-CAN-04 | POST | `/api/v1/admin/orders/{reference}/cancellation-requests` | Request on a customer's behalf | `SUPPORT_HANDLE` | Key | FR-RET-001 |
| EP-RET-01 | GET | `/api/v1/admin/returns` | Return requests | `ORDER_VIEW` | — | FR-RET-012 |
| EP-RET-02 | POST | `/api/v1/admin/orders/{reference}/return-requests` | Return on a customer's behalf | `SUPPORT_HANDLE` | Key | FR-RET-007 |
| EP-RET-03 | POST | `/api/v1/admin/returns/{id}/decision` | Approve or reject | `RETURN_DECIDE` | Reason; Conditional (UBD-20) | FR-RET-008 |
| EP-RET-04 | POST | `/api/v1/admin/returns/{id}/goods-receipt` | Receive returned goods | `INVENTORY_INSPECT` | Key | FR-RET-009 |
| EP-RET-05 | POST | `/api/v1/admin/returned-goods` | Receive a returned package after failed delivery | `INVENTORY_INSPECT` | Key | FR-DLV-010 |
| EP-RET-06 | GET | `/api/v1/admin/returned-goods` | Goods awaiting inspection | `INVENTORY_VIEW` | — | FR-INV-014 |
| EP-RET-07 | POST | `/api/v1/admin/returned-goods/{id}/inspection` | Inspect and classify | `INVENTORY_INSPECT` | Every unit classified | FR-RET-010 |

### 6.9 Support, Notifications, Reports, Audit, Configuration, Setup

| ID | Method | Path | Purpose | Authorization | Notes | Requirements |
|---|---|---|---|---|---|---|
| EP-SPT-01 | POST | `/api/v1/store/inquiries` | Contact form | Public, throttled | Key | FR-SPT-001 |
| EP-SPT-02 | GET | `/api/v1/admin/inquiries` | Inquiry list | `SUPPORT_HANDLE` | — | FR-SPT-003 |
| EP-SPT-03 | GET | `/api/v1/admin/inquiries/{id}` | Inquiry with notes | `SUPPORT_HANDLE` | — | FR-SPT-003 |
| EP-SPT-04 | POST | `/api/v1/admin/inquiries/{id}/notes` | Add note or reply record | `SUPPORT_HANDLE` | — | FR-SPT-003 |
| EP-SPT-05 | PATCH | `/api/v1/admin/inquiries/{id}` | State, assignment, linked order | `SUPPORT_HANDLE` | Version | FR-SPT-003 |
| EP-NOT-01 | GET | `/api/v1/admin/notifications` | Notification log and failures | `SUPPORT_HANDLE` | — | FR-NOT-013 |
| EP-NOT-02 | POST | `/api/v1/admin/notifications/{id}/resend` | Resend a failed notification | `SUPPORT_HANDLE` | Same dedup record | FR-NOT-013 |
| EP-RPT-01 | GET | `/api/v1/admin/reports/overview` | Operational overview | `REPORT_OPERATIONS` | — | FR-ADM-002 |
| EP-RPT-02 | GET | `/api/v1/admin/reports/operations/{reportCode}` | Operational report | `REPORT_OPERATIONS` | Statement timeout | FR-ADM-006 |
| EP-RPT-03 | GET | `/api/v1/admin/reports/performance` | Performance summary | `REPORT_PERFORMANCE` | — | FR-ADM-008 |
| EP-RPT-04 | GET | `/api/v1/admin/reports/sales` | Sales report | `REPORT_SALES` | Conditional (UBD-59) | FR-ADM-007 |
| EP-RPT-05 | GET | `/api/v1/admin/alerts` | Staff alerts, filtered by the caller's permissions | Staff | — | FR-ADM-003 |
| EP-AUD-01 | GET | `/api/v1/admin/audit-records` | Search audit records | `AUDIT_VIEW` | Cursor; own actions excluded | FR-ADM-009 |
| EP-AUD-02 | GET | `/api/v1/admin/audit-records/{id}` | Audit record | `AUDIT_VIEW` | — | FR-ADM-009 |
| EP-AUD-03 | GET | `/api/v1/admin/oversight-uses` | Uses of the oversight arrangement | `AUDIT_VIEW` | Conditional (BA-A02) | FR-STA-008 |
| EP-CFG-01 | GET | `/api/v1/admin/settings` | Business settings with set or unset state | `SETTINGS_MANAGE` | — | FR-ADM-005 |
| EP-CFG-02 | PUT | `/api/v1/admin/settings/{key}` | Set a value | `SETTINGS_MANAGE` | Version; schema validated; audited | NFR-CFG-003 |
| EP-CFG-03 | GET | `/api/v1/admin/service-areas` | Service areas | `SETTINGS_MANAGE` | — | FR-DLV-001 |
| EP-CFG-04 | POST | `/api/v1/admin/service-areas` | Add service area | `SETTINGS_MANAGE` | Conditional (UBD-13) | FR-DLV-001 |
| EP-CFG-05 | PUT | `/api/v1/admin/service-areas/{id}` | Edit service area | `SETTINGS_MANAGE` | Version | FR-DLV-001 |
| EP-CFG-06 | POST | `/api/v1/admin/pickup-locations` | Create pickup location | `SETTINGS_MANAGE` | Conditional (UBD-32) | FR-PUP-002 |
| EP-CFG-07 | PUT | `/api/v1/admin/pickup-locations/{id}` | Edit pickup location | `SETTINGS_MANAGE` | Version | FR-PUP-002 |
| EP-CFG-08 | GET | `/api/v1/public/storefront-settings` | Contact channels, published policies, pickup information | Public | Cacheable | FR-SPT-002, FR-STO-007 |
| EP-MIG-01 | POST | `/api/v1/admin/import-batches` | Create batch from CSV or manual rows | `MIGRATION_IMPORT` | Key; 5 MB (proposed) | FR-MIG-001, FR-MIG-004 |
| EP-MIG-02 | GET | `/api/v1/admin/import-batches` | Batches | `MIGRATION_IMPORT` | — | FR-MIG-006 |
| EP-MIG-03 | GET | `/api/v1/admin/import-batches/{id}` | Batch with row errors and duplicates | `MIGRATION_IMPORT` | — | FR-MIG-002, FR-MIG-003 |
| EP-MIG-04 | POST | `/api/v1/admin/import-batches/{id}/validation` | Re-validate after corrections | `MIGRATION_IMPORT` | — | FR-MIG-002 |
| EP-MIG-05 | POST | `/api/v1/admin/import-batches/{id}/submission` | Submit for approval | `MIGRATION_IMPORT` | Approval IMPORT_APPLY | FR-MIG-006 |
| EP-MIG-06 | GET | `/api/v1/admin/import-batches/{id}/verification-report` | Verification report | `MIGRATION_APPROVE` | — | FR-MIG-007 |

### 6.10 Deferred Financial Endpoints

These routes are designed as boundaries only. They are **not registered** in any production build until Milestone 6 and the decisions listed in [Integration Design](../04-system-architecture/INTEGRATION_DESIGN.md) Section 7.

| ID | Method | Path | Purpose | Authorization | Notes | Requirements |
|---|---|---|---|---|---|---|
| EP-PAY-01 | POST | `/api/v1/store/orders/{reference}/payments` | Start online payment | Order owner or guest scope | Deferred (UBD-11) | FR-PAY-002 |
| EP-PAY-02 | POST | `/api/v1/public/payment-callbacks/{provider}` | Provider callback | Signature verified | Deferred | FR-PAY-003, FR-PAY-006 |
| EP-PAY-03 | POST | `/api/v1/admin/refunds` | Request refund | `REFUND_REQUEST` | Deferred (UBD-21) | FR-PAY-018 |
| EP-PAY-04 | GET | `/api/v1/admin/exchange-rates` | Exchange rates | `PRICE_CHANGE` | Deferred (UBD-07) | FR-PAY-024 |

## 7. OpenAPI Strategy

- springdoc-openapi generates OpenAPI 3.1 from controllers and DTOs; separate groups for `public`, `store`, and `admin`.
- Each milestone's pull requests include the generated document diff; an unexpected change fails review.
- The generated document is served only in local and test environments; in production it is not exposed.
- `packages/api-client` types are generated from the document with a type generator in the frontend build, so frontend and backend contracts cannot drift silently.
- This specification gives enough contract detail to start Task 13 and Milestones 1 to 4; the generated document becomes the detailed contract as endpoints are built.

## 7A. Milestone 1 Implementation Status (Task 14)

Task 14 implements 47 endpoints: 37 from the catalogue (Section 7A.1) and 10 added (Section 7A.2), plus the Actuator health probes. The catalogue in Section 6 is unchanged. This section records which Milestone 1 endpoints exist, the endpoints Task 14 added, and where the implementation differs. The generated OpenAPI document (local profile, `/v3/api-docs`, groups `public`, `store`, `admin`) is the detailed contract.

### 7A.1 Implemented from the Catalogue

| Area | Endpoints | Notes |
|---|---|---|
| Customer authentication | EP-AUT-01 to EP-AUT-05, EP-AUT-07 | Registration and recovery requests answer 202 without a body, the same for known and unknown addresses. Recovery links go to the address on file only when a notification channel is configured; otherwise 503 `CHANNEL_NOT_CONFIGURED` |
| Staff authentication | EP-AUT-08 to EP-AUT-13 | Sign-in answers the session summary with its `stage` (`SECOND_FACTOR`, `ENROLLMENT`, `FULL`) |
| Customer account | EP-ACC-01 to EP-ACC-03 | PATCH uses `application/merge-patch+json` and requires `If-Match` (428 without, 412 when stale). Email changes are not editable in Release 1 (`NOT_EDITABLE`) |
| Staff | EP-STF-01 to EP-STF-07 | EP-STF-02 requires `Idempotency-Key`. EP-STF-06 answers the removed roles and one approval request per granted role |
| Roles | EP-ROL-01 to EP-ROL-05 | Reading roles, permissions, and approval policies is also allowed with `ACCESS_APPROVE`, so approvers can see what they approve |
| Approvals | EP-APR-01 to EP-APR-05 | EP-APR-01 takes `queue` = `AWAITING_MY_DECISION`, `MINE`, `AWAITING_EXECUTION`, or `ALL`; each request carries `allowedActions` for the caller. Decision, execution, and withdrawal require `If-Match` |
| Audit | EP-AUD-01, EP-AUD-02 | Cursor pages (`cursor`, `size`); filters `from`, `to`, `actorId`, `action`, `resourceType`, `resourceId`, `outcome` |
| Settings | EP-CFG-01, EP-CFG-02, EP-CFG-08 | Only the settings defined in code; each has a value schema; `delivery.pricing` is listed as `UNDECIDED` and refuses changes (`POLICY_NOT_CONFIGURED`) |

### 7A.2 Added in Task 14

| Method | Path | Purpose | Access |
|---|---|---|---|
| GET | `/api/v1/admin/auth/session` | Staff session summary and dashboard CSRF token | Public |
| POST | `/api/v1/admin/auth/credential-setups` | Set the password with a one-time setup token | Public, throttled |
| POST | `/api/v1/admin/me/second-factor-enrollment/confirmation` | Activate the pending authenticator secret with a code; returns recovery codes once | Staff, signed in |
| POST | `/api/v1/admin/me/recovery-codes` | Replace recovery codes (needs a current code) | Staff, full session |
| GET | `/api/v1/admin/roles/{id}` | One role with its permissions | `STAFF_MANAGE` or `ACCESS_APPROVE` |
| POST | `/api/v1/admin/staff/{id}/reactivation` | Reactivate a deactivated account | `STAFF_MANAGE`; reason; `If-Match` |
| POST | `/api/v1/admin/staff/{id}/credential-setups` | Issue a new one-time setup link (ends earlier links) | `STAFF_MANAGE`; reason |
| POST | `/api/v1/admin/staff/{id}/session-revocations` | End all sessions of a staff member | `STAFF_MANAGE`; reason |
| GET | `/api/v1/admin/settings/{key}` | One setting with its version | `SETTINGS_MANAGE` |
| GET | `/api/v1/admin/settings/{key}/history` | Audit records of the setting | `SETTINGS_MANAGE` |

### 7A.3 Not Implemented in Task 14

EP-AUT-06 (contact verification is not required in Release 1 unless the business decides otherwise; FR-ACC-002 is Conditional), EP-ROL-06 (approval policy changes), EP-ROL-07 and EP-ROL-08 and EP-AUD-03 (oversight arrangement, Conditional on BA-A02), EP-CFG-03 to EP-CFG-07 (service areas and pickup locations, later milestones), and all customer administration and later-milestone endpoints.

### 7A.4 Differences from Section 7

- `packages/api-client` types for these endpoints are written by hand (`src/contracts.ts`), not generated from the OpenAPI document. Generation remains the plan; until then a contract change must update both sides in the same change.
- Problem `type` values use `urn:commerce:problem:<code>` (Task 13 deviation 8).

## 7B. Milestone 2 Backend Implementation Status (Task 15A)

Task 15A implements the catalog and inventory backend: 51 endpoints, 45 from the catalogue (Section 7B.1) and 6 added (Section 7B.2). No frontend uses them yet (Task 15B). The catalogue in Section 6 is unchanged. Request and response shapes, validation codes, and examples are in [TASK_15A_BACKEND_IMPLEMENTATION_REPORT.md](../08-development/TASK_15A_BACKEND_IMPLEMENTATION_REPORT.md) Section 12 (frontend handoff); the generated OpenAPI document (local profile) is the detailed contract.

### 7B.1 Implemented from the Catalogue

| Area | Endpoints | Notes |
|---|---|---|
| Public catalog | EP-CAT-01, EP-PRD-01, EP-PRD-02, EP-PRD-03 | `locale` query parameter (`km`, `en`); without it, an `Accept-Language` of exactly `km` or `en`; otherwise `km`. Listing: `q`, `category` (slug, includes subcategories), `minPrice`, `maxPrice`, repeated `attribute=name:value` (at most 5, exact match in the requested language), `sort` = `relevance`, `newest`, `price,asc`, `price,desc`, `name,asc`, `page`, `size`. Only published products with at least one active priced SKU; no SKU codes or quantities; availability is `IN_STOCK` or `OUT_OF_STOCK`. EP-PRD-03 takes `skuIds` (comma-separated, at most 50) and answers only offered SKUs, with `Cache-Control: no-store` |
| Categories | EP-CAT-02 to EP-CAT-05 | PUT requires `If-Match`; omitted `slug`, `position`, `visible`, `active` keep their values, `parentId` is always taken (null is the top level). Cycles are refused (409 `CATEGORY_CYCLE`); deletion only without children and products (409 `CATEGORY_IN_USE`); retiring is refused while a published product would keep no active category |
| Products | EP-PRD-04 to EP-PRD-10 | Lifecycle SM-01: Draft, Published, Withdrawn, Archived (final). Publication checks UBD-41 (owner decision 2026-12-08) and answers 422 `PUBLICATION_REQUIREMENTS_NOT_MET` with `missing`. Lifecycle actions require `If-Match`. Archival is refused (409 `ARCHIVAL_BLOCKED`) while SKUs hold reservations |
| Variants and prices | EP-SKU-01 to EP-SKU-05 | SKU codes per UBD-06 (owner decision 2026-12-08): `^[A-Z0-9]+(-[A-Z0-9]+)*$`, at most 64, unique across all products including archived ones; given or generated (`generateCode: true`). One SKU per combination of one value per option. Prices are decimal strings in USD; setting a price needs `PRICE_CHANGE` |
| Media | EP-MED-01 to EP-MED-04 | Multipart field `file`, optional `skuId`, `altTextKm`, `altTextEn`. JPEG, PNG, WebP only, detected from the content and fully decoded; 10 MB (TGT-29, proposed); 10,000 pixels a side and 40 megapixels (proposed). EP-MED-04 serves only images of published products and must not be routed publicly |
| Stock | EP-INV-01 to EP-INV-07 | EP-INV-03 is a cursor page (`cursor`, `size`). EP-INV-05 creates the one active location (409 `LOCATION_ALREADY_CONFIGURED` afterwards). EP-INV-07 requires `Idempotency-Key`; transfers complete when recorded (UBD-61, owner decision 2026-12-08) |
| Receiving | EP-RCV-01 to EP-RCV-05 | Create requires `Idempotency-Key`; edit and confirmation require `If-Match`. Receipt numbers `GR-<year>-<6 digits>` |
| Adjustments | EP-ADJ-01 to EP-ADJ-03 | Request requires `Idempotency-Key`; decision and execution use EP-APR-03 and EP-APR-04 with operation type `STOCK_ADJUSTMENT` |
| Counts and holds | EP-REC-01 to EP-REC-06 | Count creation requires `Idempotency-Key`; resolution requires `If-Match` and a reason. EP-REC-03 has no affected orders until Milestone 4 |

### 7B.2 Added in Task 15A

| Method | Path | Purpose | Access |
|---|---|---|---|
| GET | `/api/v1/admin/categories/search` | Paginated category list: `q`, `active`, `parentId`, `roots`, `page`, `size` | `CATALOG_MANAGE` |
| GET | `/api/v1/admin/categories/{id}` | One category with its version | `CATALOG_MANAGE` |
| GET | `/api/v1/admin/skus/{id}/price-changes` | Price history, newest first | `CATALOG_MANAGE` or `PRICE_CHANGE` |
| GET | `/api/v1/admin/media/{id}/content` | Staff preview of any product image (`no-store`) | `CATALOG_MANAGE` |
| GET | `/api/v1/admin/inventory-locations` | The configured location | `INVENTORY_VIEW` or `SETTINGS_MANAGE` |
| GET | `/api/v1/admin/sales-holds` | Holds: `open`, `skuId`, `page`, `size` | `INVENTORY_VIEW` |

Filters were also added to catalogue endpoints: `skuId` on EP-INV-06; `discrepancyState` and `skuId` on EP-REC-02; `state` and `skuId` on EP-ADJ-01; `state`, `skuId`, and `q` on EP-RCV-01; `q`, `lowStock`, `onHold`, and `includeArchived` on EP-INV-01; `state`, `categoryId`, `q`, and `sort` on EP-PRD-04.

### 7B.3 Not Implemented in Task 15A

EP-MIG-01 to EP-MIG-06 (initial data import and setup, FR-MIG; the `setup` module); deletion of a draft product without history (SM-01 allows it; no endpoint); an approval path for transfers (UBD-61 decided that none is needed); transfers between several locations (see Section 7B.4); reservation lists in EP-INV-02 (reservations arrive with Milestone 4).

### 7B.4 Differences from Section 7 and Conflicts

- "Cacheable" public catalog responses are sent with `Cache-Control: private, max-age=…` (categories 5 minutes, listing 60 seconds; product page `no-cache`), not `public`: a response to an anonymous request can carry the CSRF cookie, which a shared cache must not store.
- Allocation transfers move stock between the store (outside the platform, SEL-04) and the online allocation at the one active location (FR-INV-001, FR-INV-007). The Task 15A brief mentioned transfers between locations; that conflicts with the approved one-location design and was not implemented (reported in PROJECT_STATUS.md Section 16).
- Transfers read the `ALLOCATION_TRANSFER` approval policy: an undecided policy answers 422 `POLICY_NOT_CONFIGURED`, a policy requiring approval answers 409 `OPERATION_NOT_AVAILABLE`.

## 7C. Cart, Checkout, Orders, and Reservations Backend Status (Task 16A)

Task 16A implements 26 endpoints: 21 from the catalogue (Section 7C.1) and 5 added (Section 7C.2). No frontend uses them yet. The catalogue in Section 6 is unchanged. Request and response shapes, error handling, and client rules are in [TASK_16A_BACKEND_IMPLEMENTATION_REPORT.md](../08-development/TASK_16A_BACKEND_IMPLEMENTATION_REPORT.md) Section 16.

Owner decisions of 2026-12-08 that shape these endpoints:

- Free delivery (UBD-14): the delivery charge is USD 0.00, basis `FREE_DELIVERY`.
- Staff confirm cash orders (UBD-56).
- Carts are kept 30 days and merged at sign-in (UBD-58).
- Checkout contact is a name and a phone number.

### 7C.1 Implemented from the Catalogue

| Area | Endpoints | Notes |
|---|---|---|
| Cart | EP-CRT-01 to EP-CRT-04 | The cart is found from the customer session or the guest cookie `__Host-sf_cart` (`sf_cart` without HTTPS locally), never from a client identifier. Quantity 1 to 999 (`OUT_OF_RANGE`); PATCH with 0 removes the line. Unknown or unoffered SKU: 404 `SKU_NOT_PURCHASABLE`; more than available: 409 `QUANTITY_UNAVAILABLE` with `availableQuantity`. Every response is the whole rechecked cart, `no-store`. Changes are limited to 300 per 10 minutes per source |
| Checkout | EP-CHK-01, EP-CHK-02 | Options list `DELIVERY` (available when a service area is active; `CASH_ON_DELIVERY`) and `PICKUP` (available when the pickup location is active; `PAY_AT_PICKUP`); otherwise `unavailableReason: NOT_CONFIGURED`. `estimate` is null (UBD-63); `termsRequired` is false (UBD-29). A quote writes nothing and returns `lines`, `excludedLines`, totals, `issues`, and `placeable` |
| Placement | EP-CHK-03 | Requires `Idempotency-Key` (428 without it). Body: `cartId`, `expectedTotal {amount, currency}`, `contact {name, phone}`, `fulfillment {method, address \| savedAddressId, pickupLocationId}`, `paymentMethod`, `termsAccepted`, `locale`. Errors: 404 `CART_NOT_FOUND`; 422 `PRICE_CHANGED` with `quote`; 409 `INSUFFICIENT_STOCK` with `lines [{skuId, requestedQuantity, availableQuantity, reason}]`; 422 `AREA_NOT_SERVED`; 422 `POLICY_NOT_CONFIGURED`; 422 `PAYMENT_METHOD_NOT_ALLOWED`; 422 `IDEMPOTENCY_KEY_REUSED`; 503 `TRY_AGAIN` with `Retry-After`; 429. 201 with the customer order view; `Location` for customers only; `Idempotent-Replayed: true` on a replay. Limited to 20 per 10 minutes per source |
| Customer orders | EP-ORD-01, EP-ORD-02 | Own orders only; another customer's reference answers 404 `ORDER_NOT_FOUND`. References are accepted as `XXXX-XXXX-XX` or without hyphens, in any case. The order, payment, and fulfillment states are separate fields; fulfillment state is null until the fulfillment module exists. No pickup code yet |
| Staff orders | EP-ORD-05 to EP-ORD-07 | Search filters `reference`, `state`, `customerId`, `fulfillmentMethod`, `phone`, `placedFrom`, `placedTo` (ISO-8601 instants), `sort` (`placedAt,desc`, `placedAt,asc`, `total,desc`), page size 100 at most. Detail carries `ETag`, lines with SKU codes, reservations, and history with actors. Confirmation needs `If-Match`; any state other than `PLACED` answers 409 `INVALID_STATE` |
| Service areas | EP-CFG-03 to EP-CFG-05 | Code `^[A-Z0-9]+(_[A-Z0-9]+)*$` (at most 40, cannot change); `name {km, en}`; `definition {provinces [1..30], districts [0..200]}`, matched without case or surrounding spaces; no districts means the whole province. No area is seeded (UBD-13) |
| Pickup location | EP-CFG-06, EP-CFG-07 | `name`, `address` (`km`, `en` required), optional `collectionHours`; at most one active (409 `CONFLICT`). None is seeded (UBD-32) |
| Saved addresses | EP-ACC-04 to EP-ACC-07 | Caller's own only (404 otherwise); PUT needs `If-Match`; at most 20; the first is the default; phone normalized to +855 |

### 7C.2 Added in Task 16A

| Method | Path | Purpose | Access |
|---|---|---|---|
| DELETE | `/api/v1/store/cart` | Clear the cart (204) | Cart owner |
| GET | `/api/v1/store/orders/{reference}/history` | Own order's ORDER, PAYMENT, and FULFILLMENT history, without staff identities | Customer, owner |
| GET | `/api/v1/admin/orders/{reference}/history` | Full history with actor types and identifiers | `ORDER_VIEW` |
| GET | `/api/v1/admin/pickup-locations` | Pickup locations, active or not | `SETTINGS_MANAGE` |
| GET | `/api/v1/admin/inventory/{skuId}/reservations` | Reservations of a SKU: `state`, `page`, `size`; completes EP-INV-02 | `INVENTORY_VIEW` |

### 7C.3 Not Implemented in Task 16A

- EP-ORD-03 and EP-ORD-04 (cancellation and return requests).
- EP-ORD-08 to EP-ORD-10 (order exceptions). Since AWS-01 the exception view has `stockAdjustmentId` (null unless `source` is `INVENTORY`).
- Product image upload (EP-MED-01) and media reads: 503 `STORAGE_UNAVAILABLE` with `Retry-After: 30` when the object store fails (AWS-01 S3 adapter); 503 `STORAGE_NOT_CONFIGURED` remains for an environment without storage.
- EP-ORD-11 (offline payment recording, UBD-19).
- EP-GST-01 to EP-GST-06 (guest order access; needs the verification channel, UBD-25).
- Fulfillment, pickup, and payment endpoints.

Correction (Task 20A): earlier versions also listed EP-CFG-08 (public storefront settings) here. It was implemented in Task 14 (Section 7A.1; `SettingsController.java:61`).

### 7C.4 Differences from Section 7

- Lock timeouts, deadlocks, and serialization failures on any endpoint now answer 503 `TRY_AGAIN` with `Retry-After: 1` instead of 500.
- EP-CHK-03 answers 404 `CART_NOT_FOUND` both for an empty cart and for a `cartId` that is not the caller's, so cart identifiers cannot be probed.

## 7D. Fulfillment, Delivery, Pickup, and Offline Payment Backend Status (Task 17A)

Task 17A implements 27 endpoints: 20 from the catalogue and 7 added. No frontend uses them yet. The catalogue in Section 6 is unchanged. Request and response shapes, validation, error codes and examples are in [TASK_17A_BACKEND_IMPLEMENTATION_REPORT.md](../08-development/TASK_17A_BACKEND_IMPLEMENTATION_REPORT.md) Sections 5 and 20.

### 7D.1 From the Catalogue

EP-FUL-01 to EP-FUL-03, EP-DLV-01 to EP-DLV-08, EP-PUP-01 to EP-PUP-05, and EP-ORD-08 to EP-ORD-11. Paths and permissions are as catalogued.

**Notes:**

- **EP-ORD-11:** records the full amount once, at handover only (UBD-19 minimal, owner decision 2026-12-08).
- **EP-DLV-04:** has no attempt limit (UBD-19 open).
- **EP-DLV-08:** has no cash columns.
- **EP-PUP-05:** accepts KEEP_WAITING only.

### 7D.2 Added in Task 17A

| Method | Path | Permission | Purpose |
|---|---|---|---|
| POST | `/api/v1/admin/fulfillments` | `FULFILLMENT_MANAGE` | Recovery: create the fulfillment of a confirmed order (201) or return it (200) |
| GET | `/api/v1/admin/fulfillments/{id}/history` | `ORDER_VIEW` | Assignments, attempts, follow-ups |
| POST | `/api/v1/admin/fulfillments/{id}/preparation-start` | `FULFILLMENT_MANAGE` | Start preparation (order → IN_FULFILLMENT) |
| PUT | `/api/v1/admin/fulfillments/{id}/lines/{orderLineId}` | `FULFILLMENT_MANAGE` | Record prepared quantity |
| GET | `/api/v1/admin/delivery-parties/{id}` | `FULFILLMENT_MANAGE` | Read a party with its ETag |
| POST | `/api/v1/admin/pickups/{id}/code-flag-clearance` | `ORDER_MANAGE` | Lift the lock after repeated wrong codes, with a reason |
| GET | `/api/v1/store/orders/{reference}/pickup-code` | Customer (owner) | Show the pickup code; 404 for others |

### 7D.3 Changed Behaviour

- **Checkout options and placement:** pickup is offered to signed-in customers only (`unavailableReason: SIGN_IN_REQUIRED`; 422 `PICKUP_REQUIRES_SIGN_IN`) until UBD-25 is decided.
- **Order views:** order views show `fulfillment.state`. Pickup orders show `pickupLocation.source`: `ORDER_SNAPSHOT`, or `CURRENT_LOCATION` for orders placed before Task 17A.

### 7D.4 Not Implemented

- EP-GST (guest access): blocked by UBD-25.
- EP-CAN and EP-RET: cancellation and returns (implemented later in Task 18A, Section 7E).
- Online payment endpoints: deferred by the owner.

## 7E. Cancellation and Returns Backend Status (Task 18A)

Task 18A implements 19 after-sales endpoints: 13 from the catalogue and 6 added. No frontend uses them yet. Shapes, validation, error codes and states are in [TASK_18A_BACKEND_IMPLEMENTATION_REPORT.md](../08-development/TASK_18A_BACKEND_IMPLEMENTATION_REPORT.md) Sections 5, 7 to 9 and 20.

### 7E.1 From the Catalogue

EP-ORD-03, EP-ORD-04, EP-CAN-01 to EP-CAN-04, EP-RET-01 to EP-RET-07. Paths and permissions are as catalogued.

**Notes:**

- **EP-ORD-03, EP-CAN-02:** a request changes nothing; approval re-checks the order and answers 409 `ORDER_HANDED_OVER` (with `returnRoute: true`) after dispatch or collection, and 409 `PAYMENT_RECORDED_REFUND_REQUIRED` when money was recorded (owner decision 2026-12-08: no paid cancellation until refunds exist). A decision needs a reason.
- **EP-CAN-03:** `source` is STAFF_DECISION (before handover), UNCOLLECTED_PICKUP (UNCOLLECTED; replaces the cancellation branch of EP-PUP-05), or FAILED_DELIVERY (FAILED; goods awaited, nothing restored). Other combinations answer 409 `CANCELLATION_SOURCE_MISMATCH`.
- **EP-ORD-04, EP-RET-03:** completed orders only; no return period (UBD-20 open); RETURN_DECIDE held by Order Manager (owner decision).
- **EP-RET-04:** one receipt per return. **EP-RET-05:** may be repeated until every unit is back.
- **EP-RET-07:** sellable plus damaged must equal the quantity; a condition note is required; only inspection makes units sellable.

### 7E.2 Added in Task 18A

| Method | Path | Permission | Purpose |
|---|---|---|---|
| GET | `/api/v1/store/orders/{reference}/after-sales` | Customer (owner) | Own cancellation requests and returns |
| GET | `/api/v1/admin/cancellation-requests/{id}` | `ORDER_VIEW` | One request with current eligibility |
| GET | `/api/v1/admin/returns/{id}` | `ORDER_VIEW` | One return with lines (ETag) |
| GET | `/api/v1/admin/returned-goods/expected` | `INVENTORY_VIEW` | Goods expected back |
| GET | `/api/v1/admin/returned-goods/{id}` | `INVENTORY_VIEW` | One returned item |
| GET | `/api/v1/admin/orders/{reference}/after-sales` | `ORDER_VIEW` | All after-sales records of an order, with recovery status |

### 7E.3 Not Implemented

- EP-GST-04, EP-GST-05 (guest requests): blocked by UBD-25.
- Refunds: UBD-21, UBD-44.
- Product reviews: deferred by the owner (UBD-38, UBD-62).

## 7F. Customer Support Backend Status (Task 18A)

EP-SPT-01 to EP-SPT-05 are implemented as catalogued (owner decision 2026-12-08: the approved contact form only, no customer thread, attachments, priorities or escalation).

- **EP-SPT-01:** public; `Idempotency-Key` required; limited to 10 submissions per network address per hour (engineering value, 429 `RATE_LIMITED`); contact is an email address or a Cambodian phone number; the response is `{received, receivedAt}` without an identifier.
- **EP-SPT-04:** `kind` NOTE or REPLY_RECORD; notes are append-only; the first note moves OPEN to IN_PROGRESS.
- **EP-SPT-05:** `If-Match` required; closing requires `outcome`; no reopening; the assignee must hold SUPPORT_HANDLE; an empty `linkedOrderReference` unlinks.
- FR-SPT-002 (contact channels) is served by `/api/v1/public/storefront-settings` (EP-CFG-08, implemented in Task 14; earlier versions said Task 15A).

## 7G. Reporting, Notification Administration, and Return Period (Task 19A)

Task 19A implements EP-RPT-01 to EP-RPT-05 and EP-NOT-01 to EP-NOT-02 as catalogued, and adds 5 endpoints (Section 7G.3; earlier versions said 6). No frontend uses them yet. The metric catalogue, response shapes and error codes are in [TASK_19A_BACKEND_IMPLEMENTATION_REPORT.md](../08-development/TASK_19A_BACKEND_IMPLEMENTATION_REPORT.md) Sections 6 to 9 and 18. The owner decisions of 2026-12-08 apply.

### 7G.1 Common Report Parameters and Shape

- **Dates:** `from` and `to` are ISO dates (both inclusive) in the reporting zone (`APP_REPORTING_ZONE`, default `Asia/Phnom_Penh`). They are read as the half-open interval [from 00:00, to + 1 day 00:00) against UTC timestamps.
  - Without dates the period is the last 30 days up to today.
  - At most 366 days (`APP_REPORTING_MAX_RANGE_DAYS`); `to` before `from` answers 400 `INVALID_RANGE`, a longer period 400 `RANGE_TOO_LONG`.
- **`groupBy`:** `DAY` (default), `WEEK` (ISO, Monday start) or `MONTH`. Buckets are labelled by their first day; every bucket is present, empty ones as zero.
- **Response:** `{code, period{from,to,groupBy,zone}, generatedAt, summary{}, series{columns,rows}, detail{columns,rows,page,size,total}, notes[]}`.
  - Column types: TEXT, INTEGER, DECIMAL, MONEY, PERCENT, DATE, TIMESTAMP, BOOLEAN, ID.
  - `detail` is paged with `page` and `size` (maximum 100).
  - Amounts are USD numbers; a percentage or median without data is `null`.
- **Reading:** read-only REPEATABLE READ transaction with its own statement timeout (`APP_REPORTING_STATEMENT_TIMEOUT`, default 15 s); a timeout answers 503 `REPORT_TIMEOUT`. Responses are `Cache-Control: no-store`.

### 7G.2 From the Catalogue

| Endpoint | Notes |
|---|---|
| EP-RPT-01 `GET /api/v1/admin/reports/overview` | `REPORT_OPERATIONS`. `operations` (live counts of waiting work), `periodFigures`, `payments` (only with `REPORT_SALES`, otherwise absent), `customers` (only with `REPORT_PERFORMANCE`). |
| EP-RPT-02 `GET /api/v1/admin/reports/operations/{reportCode}` | Codes: `ORDERS`, `FULFILLMENT`, `INVENTORY`, `LOW_STOCK`, `OUT_OF_STOCK`, `STOCK_MOVEMENTS`, `CANCELLATIONS_RETURNS`, plus the owner-approved additions `PRODUCTS`, `CATEGORIES`, `SUPPORT` (all `REPORT_OPERATIONS`) and `CUSTOMERS` (`REPORT_PERFORMANCE`). An unknown code answers 400 `UNKNOWN_REPORT`. `PRODUCTS` accepts `sort` = `unitsCompleted` (default), `unitsOrdered`, `orders`, `unitsReturnRequested` (other values 400 `INVALID_SORT`) and shows `completedLineValue` only with `REPORT_SALES`. |
| EP-RPT-03 `GET /api/v1/admin/reports/performance` | `REPORT_PERFORMANCE`. Indicators with the previous period of the same length (`current`, `previous`, `change`, `changePercent`). |
| EP-RPT-04 `GET /api/v1/admin/reports/sales` | `REPORT_SALES` (Business Owner, Accountant). Operational figures only: order value placed, completed order value, recorded cash payments, amount awaiting payment. Never "revenue"; no refund, discount, tax or net figures (UBD-59, UBD-21 unresolved). |
| EP-RPT-05 `GET /api/v1/admin/alerts` | Any signed-in staff member. `[{code, severity, count}]` for each kind of waiting work that has items and that the caller holds the permission to act on (Section 9 of the Task 19A report). |
| EP-NOT-01 `GET /api/v1/admin/notifications` | `SUPPORT_HANDLE`. Customer and guest messages only (staff account messages are excluded). Filters: `state`, `eventType`, `recipientType`, `from`, `to`, `page`, `size`; newest first. The destination is masked; no payload except `orderReference`; never a secret. |
| EP-NOT-02 `POST /api/v1/admin/notifications/{id}/resend` | `SUPPORT_HANDLE`. FAILED messages only (409 `NOTIFICATION_NOT_FAILED`). Refused for a message that carried a one-time code or link (409 `NOTIFICATION_NOT_RESENDABLE`), after 5 resends (409 `RESEND_LIMIT_REACHED`), or when the customer account no longer receives messages (409 `RECIPIENT_UNAVAILABLE`). The same record is queued again with a new budget of 3 attempts; concurrent resends queue it once; audited `NOTIFICATION_RESENT`. |

### 7G.3 Added in Task 19A

| Method | Path | Permission | Purpose |
|---|---|---|---|
| GET | `/api/v1/admin/notifications/{id}` | `SUPPORT_HANDLE` | One message with its attempt history (number, time, outcome, error category) |
| GET | `/api/v1/admin/notifications/statistics` | `SUPPORT_HANDLE` | Counts by state, by event type, failures by category, retries scheduled, oldest waiting message |
| GET | `/api/v1/admin/reports/operations/{reportCode}/export` | `REPORT_EXPORT` + the report's permission | CSV of the detail table (`table=series` for the series) |
| GET | `/api/v1/admin/reports/performance/export` | `REPORT_EXPORT` + `REPORT_PERFORMANCE` | CSV |
| GET | `/api/v1/admin/reports/sales/export` | `REPORT_EXPORT` + `REPORT_SALES` | CSV |

- **CSV:** UTF-8 with a byte-order mark, CRLF, RFC 4180 quoting, header row of column keys, `Content-Disposition: attachment; filename="report-{code}-{from}-to-{to}.csv"`.
  - Text cells that start with `=`, `+`, `-`, `@`, tab or carriage return are prefixed with an apostrophe; numbers are left unchanged.
  - Above `APP_REPORTING_EXPORT_MAX_ROWS` (default 50,000) the export answers 422 `EXPORT_TOO_LARGE`; it is never cut short.
  - Every export is audited (`REPORT_EXPORTED`, with the report, period, table and row count).

### 7G.4 Changed Behaviour

- **EP-ORD-04 and the staff return request:** a return now needs the business setting `returns.period_days` (no default; set through EP-SET with `SETTINGS_MANAGE`).
  - Until it is set, requests answer 409 `RETURN_PERIOD_NOT_CONFIGURED`.
  - A request after the period, counted from order completion, answers 409 `RETURN_PERIOD_ENDED` with `periodDays` and `endedAt`.
- **`GET /api/v1/store/orders/{reference}/after-sales`:** for a completed order the response adds `returnEligibility {configured, periodDays, endsAt, open}`.

### 7G.5 Not Implemented

- **Accounting revenue, refunds, net sales** (UBD-59, UBD-21, UBD-44).
- **Scheduled report delivery by email.** Not requested.
- **Order expiry job:** only online-paid orders expire (FR-INV-020) and online payment is deferred (UBD-11).

## 7H. Backend Acceptance Changes (Task 20A)

Task 20A adds no endpoint and removes none: the code still registers 187 endpoints ([BACKEND_API_INVENTORY.md](../08-development/BACKEND_API_INVENTORY.md)). It changes the responses of four staff endpoints and adds two error cases. Source: `access/internal/StaffController.java`, `access/internal/StaffManagementService.java`, `access/internal/AccessGrantExecutor.java`, `approval/internal/ApprovalController.java`, `shared/security/PasswordHashing.java`, `identity/internal/Throttle.java`.

### 7H.1 Account Changes for Staff Holding Sensitive Permissions (SR-01)

Owner decision of 2026-12-08: changes that would hand over or restore an account holding any sensitive permission (SECURITY_ARCHITECTURE.md Section 6) need an independent approval. Each becomes an ACCESS_GRANT approval request; the operation then follows EP-APR-03 (decision, `ACCESS_APPROVE`, Business Owner) and EP-APR-04 (execution, `STAFF_MANAGE`, Administrator). For accounts without sensitive permissions the earlier direct responses are unchanged.

| Endpoint | Direct path (no sensitive permission) | Sensitive account |
|---|---|---|
| EP-STF-04 `PATCH /api/v1/admin/staff/{id}` with a new `email` | 200 `StaffDetail` + `ETag` | 202 `{staff, approvalRequest}` + `ETag`. A name change in the same request applies at once; the email stays unchanged until execution. Proposal kind `STAFF_EMAIL_CHANGE`. 409 `EMAIL_IN_USE` if the address is taken (checked again at execution) |
| `POST /api/v1/admin/staff/{id}/reactivation` (added in Task 14) | 200 `StaffDetail` + `ETag` | 202 with the `ApprovalView` as the body. Proposal kind `STAFF_REACTIVATION` |
| `POST /api/v1/admin/staff/{id}/credential-setups` (added in Task 14) | 201 `SetupLink`, `Cache-Control: no-store` | 202 with the `ApprovalView` as the body; no link is issued yet. Proposal kind `STAFF_CREDENTIAL_SETUP` |

Rules:

- **One open request per change.** A second request of the same kind for the same account while one is PENDING or APPROVED answers 409 `REQUEST_ALREADY_OPEN`.
- **Bound to the account version.** The proposal records the account version after any direct change in the same request. Any later change of the account (another email change, deactivation, reactivation) makes execution answer 409 `APPROVAL_STALE`. Reactivation of an account that is already active, or a setup link for a disabled account, also answers 409 `APPROVAL_STALE`.
- **No self-approval.** Nobody approves or executes a change to their own account: 403 `SELF_APPROVAL_NOT_ALLOWED`. The existing rules of EP-APR-03 and EP-APR-04 also apply (the requester does not approve; the approver does not execute).
- **Execution result** (EP-APR-04, `{request, state, result}`): `result.staffId`, plus `result.email` (email change), `result.status` = `ACTIVE` (reactivation), or `result.setupToken` = `{url, expiresAt}` (setup link). The setup link is shown once, to the executor; audit records keep only a marker.
- **Caching.** Every EP-APR-04 response now carries `Cache-Control: no-store`, because a result may hold a one-time secret.

### 7H.2 Approval of Role Widening (SR-02)

EP-APR-03 answers 403 `SELF_APPROVAL_NOT_ALLOWED` when the approver holds the role whose permissions the request widens. EP-APR-04 answers 409 `SELF_APPROVAL_NOT_ALLOWED` when the approver has come to hold that role after deciding; a new approval is needed.

Permission assignability (owner decision 2026-12-08): EP-ROL-03 now accepts `RETURN_DECIDE`, `SALES_HOLD_MANAGE` and `PAYMENT_RECORD` (through the approval workflow). `TRANSFER_APPROVE`, `OVERSIGHT_CONFIGURE`, `PAYMENT_VIEW`, `REFUND_REQUEST`, `REFUND_APPROVE`, `REFUND_EXECUTE` and `FINANCE_RECONCILE` are still refused; EP-ROL-04 shows them as not assignable with the reason.

### 7H.3 503 `TRY_AGAIN` When Password Hashing Is Saturated (SR-04)

At most max(2, processor count) password hashes run at once (engineering value, not approved). A request that waits more than 10 seconds for a slot answers **503 `TRY_AGAIN`** with `Retry-After: 5`. This can happen on every endpoint that hashes or verifies a password or a recovery code:

- customer: registration (EP-AUT-01), sign-in (EP-AUT-02), recovery completion (EP-AUT-05), password change (EP-ACC-03);
- staff: sign-in (EP-AUT-08), password change (EP-AUT-13), credential setup (`POST /api/v1/admin/auth/credential-setups`), second-factor sign-in with a recovery code (EP-AUT-09), recovery-code regeneration (`POST /api/v1/admin/me/recovery-codes`).

Clients should retry after the `Retry-After` interval; nothing has changed on the server.

### 7H.4 429 Behaviour (SR-03, SR-08)

- **Attempts are reserved before verification.** Sign-in, staff second-factor verification and enrolment, recovery-code regeneration, customer recovery completion and staff credential setup reserve an attempt in the limit before checking the secret, and give it back on success. Concurrent wrong attempts can no longer exceed the limits.
- **Consequence for bursts.** Attempts still in flight from one network address count toward the source window (20 per 10 minutes) until they finish. A burst of correct sign-ins from one address can therefore receive 429 `RATE_LIMITED` (in the Task 20A laptop load test, 42 of 2,949).
- **Password change.** The current-password check of EP-ACC-03 and EP-AUT-13 counts against the same account limit as sign-in; repeated wrong current passwords answer 429 with `Retry-After`.
- Limits and delays are unchanged (TGT-17, proposed): 5 consecutive failures per account, then 1 to 15 minutes; 20 attempts per source per 10 minutes.

### 7H.5 Known Minor Differences (not changed)

- `GET /api/v1/public/storefront-settings` is `Cache-Control: public` and can also set the CSRF cookie (BACKEND_API_INVENTORY F-01).
- Localized responses carry no `Content-Language` header.
- A replayed EP-SPT-01 receipt carries no `Idempotent-Replayed` header.

## 8. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-06 | Initial API specification for Task 12. Not approved. |
| 1.1 | 2026-12-07 | Task 14: Section 7A, Milestone 1 implementation status, additions, and differences. Not approved. |
| 1.2 | 2026-12-08 | Task 15A: Section 7B, Milestone 2 backend implementation status, additions, differences, and the multi-location transfer conflict. Not approved. |
| 1.3 | 2026-12-08 | Task 16A: Section 7C, cart, checkout, order, configuration, address, and reservation endpoints as implemented, with the owner decisions UBD-14, UBD-56, UBD-58. Not approved. |
| 1.4 | 2026-12-08 | Task 17A: Section 7D, fulfillment, delivery, pickup, offline payment, and order exception endpoints as implemented; guest pickup restriction; snapshot source. Not approved. |
| 1.5 | 2026-12-08 | Task 18A: Sections 7E and 7F, cancellation, returns, returned goods, and support endpoints as implemented, with owner decisions on reviews, support scope, paid cancellation, and return decisions. Not approved. |
| 1.6 | 2026-12-08 | Task 19A: Section 7G, reporting, alerts, CSV export, notification administration, and the return period as implemented, with the owner decisions of 2026-12-08. Not approved. |
| 1.7 | 2026-12-08 | Task 20A: Section 7H (approval path for account changes of staff with sensitive permissions, with 202 responses, `setupToken` and `no-store`; approver check on role widening; permission assignability; 503 `TRY_AGAIN` for saturated password hashing; 429 behaviour). Corrections: Section 7G endpoint count (5, not 6), EP-CFG-08 implemented in Task 14 (Sections 7C.3 and 7F), Document Control version field (it read 1.4 after v1.6). As-implemented notes added to Section 3.6 (problem `type` URN until UBD-37), Section 3.9 (412 with `currentVersion`, no `ETag`; malformed `If-Match` also 412) and Section 3.10 (locale selection). Not approved. |
| 1.8 | 2026-12-08 | AWS-01: `affectedOrders` on 409 `BLOCKED_BY_RESERVATIONS`, INVENTORY order exceptions with `stockAdjustmentId`, 503 `STORAGE_UNAVAILABLE`. Not approved. |
