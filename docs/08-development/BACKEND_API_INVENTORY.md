# Backend API Inventory and Authorization Audit

## Document Control

| Field | Value |
|---|---|
| Document ID | DEV-API-INV |
| Title | Backend REST API Inventory and Authorization Audit (Task 20A, backend acceptance) |
| Version | 1.2 |
| Date | 2026-12-08 |
| Status | Draft — Pending Project Owner Review |
| Scope | Every `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, `@DeleteMapping` in `backend/src/main/java/app/commerce/**/*Controller.java` (23 controllers), the four `SecurityFilterChain` beans, and the springdoc configuration |
| Method | Version 1.0: static reading of source code at `1650636`; Maven was not run and the application was not started. Version 1.1: rows changed by Task 20A re-read in the working tree of 2026-12-08, and runtime behaviour exercised by the Task 20A HTTP acceptance run (124/124). Every finding cites `file:line` under `backend/src/main/java/app/commerce/` unless stated otherwise |
| Related documents | [API Specification](../07-api/API_SPECIFICATION.md) (API-001 v1.6), [Testing Strategy](TESTING_STRATEGY.md), Task 15A to 19A implementation reports |

**Summary.** The code registers **187 REST endpoints**: 5 public, 1 internal, 29 storefront (`/api/v1/store`) and 152 staff (`/api/v1/admin`). There are also 3 Actuator health probes, the springdoc paths (local profile only), and the `/error` renderer. The set of endpoints matches what API_SPECIFICATION Sections 7A to 7G say is implemented: no endpoint is undocumented and no endpoint documented as implemented is missing. The audit found **no critical, high, or medium authorization findings**. It found 3 low findings and 5 informational ones (Section 4).

## 1. Conventions

### 1.1 Realms and Filter Chains

`shared/security/SecurityConfiguration.java` sets up four ordered chains. All of them deny by default.

| Order | Chain | Matcher | Rules (line) | Session / CSRF cookie |
|---|---|---|---|---|
| 1 | `adminSecurity` | `/api/v1/admin/**` | `POST /auth/sessions`, `GET /auth/session`, `POST /auth/credential-setups` permitAll (68–70). `POST /auth/sessions/current/second-factor` needs `STAGE_SECOND_FACTOR` (71–72). `DELETE /auth/sessions/current` needs `REALM_STAFF` (73–74). `GET /me` and `/me/second-factor-enrollment/**` need `STAGE_FULL` or `STAGE_ENROLLMENT` (75–78). **Everything else needs `STAGE_FULL`** (79) | `__Host-adm_session` / `ADM-XSRF-TOKEN` |
| 2 | `storeSecurity` | `/api/v1/store/**`, `/api/v1/public/**` | `GET /public/**` permitAll (91). `GET /store/session` and auth POSTs permitAll (92–94). `/store/account/**` needs a customer (96). `/store/cart/**` and `/store/checkout/**` permitAll (99). `POST /store/orders` permitAll (100). `GET /store/orders/**` needs a customer (101). `POST /store/orders/*/cancellation-requests` and `/return-requests` need a customer (104–105). `POST /store/inquiries` permitAll (106). Anything else denyAll (107) | `__Host-sf_session` / `XSRF-TOKEN` |
| 3 | `documentationSecurity` | `/v3/api-docs/**`, `/swagger-ui/**` | Only when `springdoc.api-docs.enabled=true` (121). GET permitAll, everything else denyAll (124–127) | — |
| 4 | `applicationSecurity` | everything else | `GET /actuator/health{,/liveness,/readiness}` (138). `GET /api/v1/internal/media/*/original` (141). `/error` (143). Anything else denyAll (144) | — |

Validating the principal (`shared/security/SessionPrincipalFilter.java:50-67`):

- A principal from the other realm is cleared.
- A session past its absolute lifetime is ended.
- Account state and permissions are re-read from the database on every request.

Granting authorities (`shared/security/PrincipalAuthentication.java:31-37`): permission authorities are granted **only at stage `FULL`**. Partial staff sessions (`SECOND_FACTOR`, `ENROLLMENT`) carry the realm and stage authorities and nothing else.

**Permission mechanism.** Spring method security is enabled with `@EnableMethodSecurity` (`SecurityConfiguration.java:48`).

- Permissions are declared as `@PreAuthorize("hasAuthority('<PERMISSION>')")` on the **application service method**. They are not declared on the controller. The one exception is `ApprovalController.java:87`.
- Most services check the permission again inside the method with `CurrentPrincipal.require(Permission.X)` (`shared/security/CurrentPrincipal.java:64-68`).
- `ApprovalService` checks the approve/execute permission of each operation's policy (`approval/internal/ApprovalService.java:164,206,364-370`).

### 1.2 CSRF and Origin

- CSRF protection is active on every chain, with no ignored paths (`SecurityConfiguration.java:185-187`).
- Every unsafe method (POST, PUT, PATCH, DELETE) needs the `X-XSRF-TOKEN` header, matching the audience cookie (`shared/security/AudienceCsrfTokenRepository.java:19-21`).
- The token is materialised on every request (`shared/security/CsrfCookieFilter.java`).
- `OriginCheckFilter` refuses unsafe requests from foreign origins (`ORIGIN_NOT_ALLOWED`).
- CORS is disabled.
- In the inventory tables, the CSRF column shows **Y** for every unsafe method. GET needs no token.

### 1.3 Idempotency

- Endpoints marked **Key** call `IdempotencyService.execute`.
- A missing key gives 428 `PRECONDITION_REQUIRED`. The key must be 16–100 characters from `[A-Za-z0-9._:-]` (`shared/idempotency/IdempotencyService.java:86-92`).
- Reusing a key with a different body gives 422 `IDEMPOTENCY_KEY_REUSED`.
- A replay answers the original status. Only S21, S25, S26, A95, A124, A125 and A128 add `Idempotent-Replayed: true` (`CheckoutController.java:75`, `AftersalesController.java:197`, `AdminOrderController.java:77`). S29, A17, A75, A77, A82, A84, A130 and A131 replay without it.
- Retention is 24 hours.

### 1.4 Optimistic Concurrency

- Endpoints marked **Ver** call `Versions.required(ifMatch)` (`shared/web/Versions.java:23-37`). A missing header gives 428 `PRECONDITION_REQUIRED`; a malformed or stale tag gives 412 `VERSION_CONFLICT`, with `currentVersion` when stale.
- Entity tags are `"v<version>"`.
- **ETag** in the Response column means the response carries an `ETag` header.

### 1.5 Error Shape

- Errors are RFC 9457 `application/problem+json` with extension members `code`, `correlationId` and `errors[{field, code}]` (`shared/web/ProblemFactory.java:25-27`).
- `type` is the configured base URI (`app.problem.type-base-uri`, default `urn:commerce:problem:` until UBD-37 is decided) plus the code in kebab case.
- Generic codes that apply to every endpoint and are not repeated in the tables:
  - 400 `VALIDATION_FAILED` and `MALFORMED_REQUEST`
  - 401 `UNAUTHENTICATED` and `SESSION_EXPIRED`
  - 403 `FORBIDDEN`, `CSRF_TOKEN_INVALID` and `ORIGIN_NOT_ALLOWED`
  - 404 `NOT_FOUND` (unknown route)
  - 413 `PAYLOAD_TOO_LARGE` (1 MiB JSON, `shared/web/RequestSizeLimitFilter.java:37`)
  - 415 `UNSUPPORTED_MEDIA_TYPE`
  - 503 `TRY_AGAIN`: lock timeout, deadlock or serialization failure (`Retry-After: 1`); password-hashing saturation on the endpoints that hash or verify a password or recovery code (SR-04, Task 20A, `Retry-After: 5`, `shared/security/PasswordHashing.java:78`); order placement that could not be completed after its retries (`CheckoutService.java:332`); no free generated SKU code (`SkuService.java:339`)
- The tables list codes that are specific to each endpoint.

### 1.6 Pagination, Filtering, Sorting

- **Offset pages:** `page` (from 0) and `size` (default 20, at most 100). Every list endpoint validates both through `PageRequests.page`/`size` (`shared/web/PageRequests.java:9-34`). Out-of-range values give 400 `VALIDATION_FAILED` with `OUT_OF_RANGE`. Response: `{items, page{number,size,totalElements,totalPages}}` (`shared/web/PageResponse.java`).
- **Cursor pages:** used for audit records and stock movements. Parameters `cursor` and `size` (same maximum). Response `{items, nextCursor}`.
- **Sort:** accepted only from a fixed list per endpoint, through `switch` or `enum` mappings. Any other value gives 400 `UNSUPPORTED_SORT` or `INVALID_SORT` (Section 4.5).
- **Abbreviations in the tables:** `p,s` = `page,size`; `c,s` = `cursor,size`.

## 2. Inventory

Column legend:

- **Perm**: permission required. The value is checked by `@PreAuthorize` on the service method named in brackets.
- **Own**: object-ownership rule.
- **Req**: request body type.
- **Resp**: response body type.
- **OK**: success status.
- **Errors**: main codes specific to the endpoint.
- **Params**: query parameters.
- **Key**: `Idempotency-Key` required.
- **Ver**: `If-Match` required.
- **CSRF**: CSRF token required.
- **EP**: catalogue identifier in API_SPECIFICATION. "added" means the endpoint was added in a task section (7A.2, 7B.2, 7C.2, 7D.2, 7E.2 or 7G.3).

### 2.1 Public Realm (`/api/v1/public`, anonymous, GET only)

| # | Method | Path | Module, controller:line | Req | Resp | OK | Errors | Params | Cache | EP |
|---|---|---|---|---|---|---|---|---|---|---|
| P1 | GET | `/api/v1/public/categories` | catalog, PublicCatalogController:33 | — | `List<PublicCategory>` | 200 | `UNSUPPORTED_LOCALE` | `locale`, header `Accept-Language` | private, 5 min | EP-CAT-01 |
| P2 | GET | `/api/v1/public/products` | catalog, PublicCatalogController:41 | — | `PageResponse<ProductCard>` | 200 | `UNSUPPORTED_SORT`, `INVALID_FILTER`, `TOO_MANY` (more than 5 attributes) | `locale`, `q`, `category`, `minPrice`, `maxPrice`, `attribute`*, `sort` (relevance, newest, price,asc, price,desc, name,asc), p,s | private, 60 s | EP-PRD-01 |
| P3 | GET | `/api/v1/public/products/{slug}` | catalog, PublicCatalogController:56 | — | `ProductPage` | 200 | 404 `NOT_FOUND` | `locale` | no-cache | EP-PRD-02 |
| P4 | GET | `/api/v1/public/availability` | inventory, InventoryController:91 | — | `List<PublicAvailability>` | 200 | `REQUIRED`, `TOO_MANY` (more than 50 SKUs) | `skuIds` | no-store | EP-PRD-03 |
| P5 | GET | `/api/v1/public/storefront-settings` | configuration, SettingsController:61 | — | `PublicSettings` | 200 | — | — | **public**, 5 min (see F-01) | EP-CFG-08 |

None of these endpoints takes a permission, needs an ownership check, or uses Key, Ver or CSRF.

### 2.2 Internal Realm

| # | Method | Path | Module, controller:line | Access | Resp | OK | Errors | EP |
|---|---|---|---|---|---|---|---|---|
| I1 | GET | `/api/v1/internal/media/{id}/original` | catalog, MediaController:60 | permitAll in the application (`SecurityConfiguration.java:141`). Network restriction only: the load balancer must not route it. Serves only media of published products (`MediaService.java:264-270`) | image bytes, `no-cache`, `nosniff`, CSP `sandbox` | 200 | 404 `NOT_FOUND` | EP-MED-04 |

### 2.3 Customer Realm (`/api/v1/store`)

Access values:

- **Visitor**: anonymous, guest or customer.
- **Customer**: a signed-in customer session (`REALM_CUSTOMER`). Otherwise 401.

How customer endpoints are restricted to the signed-in customer:

- The customer identifier always comes from `CurrentPrincipal.customer()` and never from the request.
- Order look-ups filter on `customerId` and answer 404 for another customer's order.

#### 2.3.1 identity — CustomerAuthController (`identity/internal/CustomerAuthController.java`)

| # | Method | Path | Line | Access | Own | Req | Resp | OK | Errors | Key | Ver | CSRF | EP |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| S1 | POST | `/api/v1/store/auth/registrations` | 99 | Visitor, throttled | — | `Registration` (validated record) | — | 202 | `PASSWORD_TOO_*`, 429 `RATE_LIMITED` | — | — | Y | EP-AUT-01 |
| S2 | POST | `/api/v1/store/auth/sessions` | 105 | Visitor, throttled | — | `SignIn` | — | 204 | 401 `NOT_VERIFIED`, 429 | — | — | Y | EP-AUT-02 |
| S3 | DELETE | `/api/v1/store/auth/sessions/current` | 112 | Customer | own session | — | — | 204 | — | — | — | Y | EP-AUT-03 |
| S4 | POST | `/api/v1/store/auth/recovery-requests` | 118 | Visitor, throttled | — | `RecoveryRequest` | — | 202 | 503 `CHANNEL_NOT_CONFIGURED`, 429 | — | — | Y | EP-AUT-04 |
| S5 | POST | `/api/v1/store/auth/recovery-completions` | 124 | Visitor, throttled | token | `RecoveryCompletion` | — | 204 | 400 `NOT_VERIFIED`, `PASSWORD_*` | — | — | Y | EP-AUT-05 |
| S6 | GET | `/api/v1/store/session` | 131 | Visitor | principal only (line 133–140) | — | `SessionSummary` | 200 | — | — | — | — | EP-AUT-07 |
| S7 | GET | `/api/v1/store/account` | 144 | Customer | `CurrentPrincipal.customer()` (`CustomerAccountService.java:183`) | — | `AccountView` + ETag | 200 | — | — | — | — | EP-ACC-01 |
| S8 | PATCH | `/api/v1/store/account` | 151 | Customer | session principal (`CustomerAccountService.java:188`) | `Map` with allowlist `fullName, phone, preferredLocale` (line 155–163) | `AccountView` + ETag | 200 | `NOT_EDITABLE`, `INVALID_TYPE` | — | Y | Y | EP-ACC-02 |
| S9 | POST | `/api/v1/store/account/password` | 171 | Customer | session principal | `PasswordChange` | — | 204 | `NOT_VERIFIED`, `PASSWORD_UNCHANGED`, `PASSWORD_*`, 429 (current-password guesses count against the sign-in account limit, SR-08, Task 20A) | — | — | Y | EP-ACC-03 |

#### 2.3.2 identity — CustomerAddressController (`identity/internal/CustomerAddressController.java`)

| # | Method | Path | Line | Access | Own | Req | Resp | OK | Errors | Key | Ver | CSRF | EP |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| S10 | GET | `/api/v1/store/account/addresses` | 33 | Customer | `where customer_id = :c` (`CustomerAddressService.java:54-55`) | — | `List<AddressView>` | 200 | — | — | — | — | EP-ACC-04 |
| S11 | POST | `/api/v1/store/account/addresses` | 38 | Customer | inserted for the session customer (`:60,76`) | `AddressInput` | `AddressView` + ETag | 201 | `TOO_MANY` (at most 20), `REQUIRED` | — | — | Y | EP-ACC-05 |
| S12 | PUT | `/api/v1/store/account/addresses/{id}` | 46 | Customer | `id = :id and customer_id = :c`; otherwise 404 (`:88-105,156`) | `AddressInput` | `AddressView` + ETag | 200 | 404 | — | Y | Y | EP-ACC-06 |
| S13 | DELETE | `/api/v1/store/account/addresses/{id}` | 54 | Customer | `delete … where id and customer_id` (`:114-116`) | — | — | 204 | 404 | — | — | Y | EP-ACC-07 |

#### 2.3.3 cart — CartController (`cart/internal/CartController.java`)

The cart is resolved from the session or the HMAC-protected guest cookie. It is never taken from a client identifier (`CartController.java:22-25`).

| # | Method | Path | Line | Access | Own | Req | Resp | OK | Errors | Key | Ver | CSRF | EP |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| S14 | GET | `/api/v1/store/cart` | 39 | Visitor | resolved cart | — | `CartView` (no-store) | 200 | — | — | — | — | EP-CRT-01 |
| S15 | POST | `/api/v1/store/cart/items` | 45 | Visitor, 300 per 10 min | resolved cart | `AddInput{skuId,quantity}` | `CartView` | 200 | 404 `SKU_NOT_PURCHASABLE`, 409 `QUANTITY_UNAVAILABLE`, `OUT_OF_RANGE`, `TOO_MANY` | — | — | Y | EP-CRT-02 |
| S16 | PATCH | `/api/v1/store/cart/items/{id}` | 52 | Visitor | `id = :id and cart_id = :cart` (`CartService.java:190,197`) | `QuantityInput` | `CartView` | 200 | 404, 409 `QUANTITY_UNAVAILABLE` | — | — | Y | EP-CRT-03 |
| S17 | DELETE | `/api/v1/store/cart/items/{id}` | 59 | Visitor | `id and cart_id` (`CartService.java:208`) | — | `CartView` | 200 | 404 | — | — | Y | EP-CRT-04 |
| S18 | DELETE | `/api/v1/store/cart` | 66 | Visitor | `cart_id` (`CartService.java:220`) | — | — | 204 | — | — | — | Y | added (7C.2) |

#### 2.3.4 ordering — CheckoutController (`ordering/internal/CheckoutController.java`)

| # | Method | Path | Line | Access | Own | Req | Resp | OK | Errors | Params | Key | Ver | CSRF | EP |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| S19 | GET | `/api/v1/store/checkout/options` | 47 | Visitor | — | — | `OptionsView` | 200 | — | — | — | — | — | EP-CHK-01 |
| S20 | POST | `/api/v1/store/checkout/quotes` | 54 | Visitor | resolved cart | `QuoteInput` | `QuoteView` | 200 | `CART_NOT_FOUND`; issues in body | — | — | — | Y | EP-CHK-02 |
| S21 | POST | `/api/v1/store/orders` | 61 | Visitor, 20 per 10 min | `cartId` must equal the caller's locked cart, otherwise 404 (`CheckoutService.java:209-211`). A saved address is scoped to the session customer (`:463`). Idempotency scope is the owner (`:202`) | `PlaceInput` | `CustomerOrderView`; `Location` for customers only | 201 | 404 `CART_NOT_FOUND`, 422 `PRICE_CHANGED`, 409 `INSUFFICIENT_STOCK`, 422 `AREA_NOT_SERVED`, `POLICY_NOT_CONFIGURED`, `PAYMENT_METHOD_NOT_ALLOWED`, `PICKUP_REQUIRES_SIGN_IN`, 422 `IDEMPOTENCY_KEY_REUSED`, 429 | — | Y | — | Y | EP-CHK-03 |
| S22 | GET | `/api/v1/store/orders` | 80 | Customer | `where o.customer_id = :c` (`OrderService.java:59-67`) | — | `PageResponse<Summary>` | 200 | `INVALID_FILTER` | `state`, p,s | — | — | — | EP-ORD-01 |
| S23 | GET | `/api/v1/store/orders/{reference}` | 86 | Customer | `own(reference)` filters `customerId`, otherwise 404 (`OrderService.java:86-90`) | — | `CustomerOrderView` | 200 | 404 `ORDER_NOT_FOUND` | — | — | — | — | EP-ORD-02 |
| S24 | GET | `/api/v1/store/orders/{reference}/history` | 91 | Customer | `own(reference)` (`OrderService.java:82-84`) | — | `List<HistoryEntry>` | 200 | 404 `ORDER_NOT_FOUND` | — | — | — | — | added (7C.2) |

#### 2.3.5 aftersales and fulfillment — customer endpoints

| # | Method | Path | Controller:line | Access | Own | Req | Resp | OK | Errors | Key | Ver | CSRF | EP |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| S25 | POST | `/api/v1/store/orders/{reference}/cancellation-requests` | AftersalesController:47 | Customer | `AftersalesSupport.ownOrder` (`aftersales/internal/AftersalesSupport.java:48-52`); idempotency scope `CANCELLATION_REQUEST:<customer>` (`CancellationService.java:126-133`) | `RequestInput{reason}` | `CancellationService.CustomerView` | 201 | 404 `ORDER_NOT_FOUND`, 409 `CANCELLATION_REQUEST_EXISTS`, `CANCELLATION_NOT_ALLOWED`, `INVALID_STATE` | Y | — | Y | EP-ORD-03 |
| S26 | POST | `/api/v1/store/orders/{reference}/return-requests` | AftersalesController:55 | Customer | `ownOrder` (`ReturnService.java:126-133`); every `orderLineId` must belong to the order (`ReturnService.java:198-206`, `NOT_IN_ORDER`) | `RequestInput{reason,lines}` | `ReturnService.CustomerView` | 201 | 404, 409 `RETURN_NOT_ALLOWED`, `RETURN_PERIOD_NOT_CONFIGURED`, `RETURN_PERIOD_ENDED`, `QUANTITY_EXCEEDS_RETURNABLE` | Y | — | Y | EP-ORD-04 |
| S27 | GET | `/api/v1/store/orders/{reference}/after-sales` | AftersalesController:63 | Customer | `ownOrder` (`AftersalesQueryService.java:48-53`) | — | `AftersalesQueryService.CustomerView` | 200 | 404 `ORDER_NOT_FOUND` | — | — | — | added (7E.2) |
| S28 | GET | `/api/v1/store/orders/{reference}/pickup-code` | FulfillmentController:207 | Customer | filters `customerId`, otherwise 404 (`fulfillment/internal/PickupService.java:322-327`) | — | `PickupService.CodeView` (no-store) | 200 | 404 `ORDER_NOT_FOUND`, `PICKUP_CODE_NOT_AVAILABLE` | — | — | — | added (7D.2) |

#### 2.3.6 support — public contact form

| # | Method | Path | Controller:line | Access | Own | Req | Resp | OK | Errors | Key | Ver | CSRF | EP |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| S29 | POST | `/api/v1/store/inquiries` | InquiryController:41 | Visitor, 10 per hour per address | idempotency scope is the customer or the network address (`support/internal/InquiryService.java:135`) | `InquiryInput` | `Receipt{received,receivedAt}` | 201 (no `Location`) | `CONTACT_INVALID`, `ORDER_NOT_FOUND`, 429 `RATE_LIMITED`, 422 `IDEMPOTENCY_KEY_REUSED` | Y | — | Y | EP-SPT-01 |

### 2.4 Staff Realm (`/api/v1/admin`)

Every row needs a **full** staff session (`STAGE_FULL`, `SecurityConfiguration.java:79`) unless the Perm column says otherwise. CSRF (`ADM-XSRF-TOKEN`) is required on every POST, PUT, PATCH and DELETE.

#### 2.4.1 identity — StaffAuthController (`identity/internal/StaffAuthController.java`)

| # | Method | Path | Line | Perm / stage | Req | Resp | OK | Errors | Key | Ver | CSRF | EP |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| A1 | POST | `/api/v1/admin/auth/sessions` | 69 | permitAll, throttled | `SignIn` | `SessionView{stage,…}` | 200 | 401 `NOT_VERIFIED`, 429 | — | — | Y | EP-AUT-08 |
| A2 | POST | `/api/v1/admin/auth/sessions/current/second-factor` | 75 | `STAGE_SECOND_FACTOR` only | `Code` | `SessionView` | 200 | 400 `NOT_VERIFIED`, 429 | — | — | Y | EP-AUT-09 |
| A3 | DELETE | `/api/v1/admin/auth/sessions/current` | 81 | any staff stage | — | — | 204 | — | — | — | Y | EP-AUT-10 |
| A4 | GET | `/api/v1/admin/auth/session` | 87 | permitAll | — | `SessionView` | 200 | — | — | — | — | added (7A.2) |
| A5 | POST | `/api/v1/admin/auth/credential-setups` | 92 | permitAll, throttled, one-time token | `CredentialSetup` | — | 204 | 400 `NOT_VERIFIED`, `PASSWORD_*` | — | — | Y | added (7A.2) |
| A6 | GET | `/api/v1/admin/me` | 99 | `STAGE_FULL` or `STAGE_ENROLLMENT`; permissions are listed only at FULL (`StaffAuthenticationService.java:232-234`) | — | `Me` | 200 | — | — | — | — | EP-AUT-11 |
| A7 | POST | `/api/v1/admin/me/second-factor-enrollment` | 105 | FULL or ENROLLMENT; 409 if already enrolled (`StaffAuthenticationService.java:183-187`) | — | `Enrollment` | 201 | 409 `INVALID_STATE` | — | — | Y | EP-AUT-12 |
| A8 | POST | `/api/v1/admin/me/second-factor-enrollment/confirmation` | 110 | FULL or ENROLLMENT | `Code` | `EnrollmentResult{recoveryCodes,session}` | 200 | 400 `NOT_VERIFIED`, 429 | — | — | Y | added (7A.2) |
| A9 | POST | `/api/v1/admin/me/recovery-codes` | 116 | FULL | `Code` | `{recoveryCodes}` | 200 | 400 `NOT_VERIFIED`, 429 | — | — | Y | added (7A.2) |
| A10 | POST | `/api/v1/admin/me/password` | 121 | FULL | `PasswordChange` | — | 204 | `NOT_VERIFIED`, `PASSWORD_*`, 429 (SR-08, Task 20A) | — | — | Y | EP-AUT-13 |

#### 2.4.2 access — RoleController and StaffController (`access/internal/`)

Version 1.1: StaffController rows A19 to A25 carry the line numbers of the Task 20A working tree; RoleController rows keep those of `1650636`.

| # | Method | Path | Ctrl:line | Perm [service:line] | Req | Resp | OK | Errors | Params | Key | Ver | EP |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| A11 | GET | `/api/v1/admin/roles` | Role:44 | `STAFF_MANAGE` or `ACCESS_APPROVE` [RoleService:88] | — | `List<RoleView>` | 200 | — | — | — | — | EP-ROL-01 |
| A12 | POST | `/api/v1/admin/roles` | Role:49 | `STAFF_MANAGE` [RoleService:112] | `CreateRole` | `RoleView` + ETag | 201 | `CONFLICT` | — | — | — | EP-ROL-02 |
| A13 | GET | `/api/v1/admin/roles/{id}` | Role:56 | `STAFF_MANAGE` or `ACCESS_APPROVE` [RoleService:95] | — | `RoleView` + ETag | 200 | 404 | — | — | — | added (7A.2) |
| A14 | PUT | `/api/v1/admin/roles/{id}/permissions` | Role:62 | `STAFF_MANAGE` [RoleService:138]; additions go through approval | `SetPermissions` | `PermissionChangeResult` + ETag | 200 or 202 | `REQUEST_ALREADY_OPEN`, `POLICY_NOT_CONFIGURED`, `LAST_PRIVILEGED_ACCESS` | — | — | Y | EP-ROL-03 |
| A15 | GET | `/api/v1/admin/permissions` | Role:71 | `STAFF_MANAGE` or `ACCESS_APPROVE` [RoleService:101] | — | `List<PermissionView>` | 200 | — | — | — | — | EP-ROL-04 |
| A16 | GET | `/api/v1/admin/staff` | Staff:58 | `STAFF_MANAGE` [StaffManagementService:97] | — | `PageResponse<StaffSummary>` | 200 | — | `q`, `status`, `roleId`, p,s | — | — | EP-STF-01 |
| A17 | POST | `/api/v1/admin/staff` | Staff:65 | `STAFF_MANAGE` [:141] | `CreateStaff` | `{staff, setupLink?}` + ETag, no-store | 201 | `EMAIL_IN_USE` | — | Y | — | EP-STF-02 |
| A18 | GET | `/api/v1/admin/staff/{id}` | Staff:77 | `STAFF_MANAGE` [:133] | — | `StaffDetail` + ETag | 200 | 404 | — | — | — | EP-STF-03 |
| A19 | PATCH | `/api/v1/admin/staff/{id}` | Staff:84 | `STAFF_MANAGE` [:173] | `UpdateStaff` | `StaffDetail` + ETag (200); or `{staff, approvalRequest}` + ETag (202) when the email of an account holding a sensitive permission changes (SR-01, Task 20A; proposal `STAFF_EMAIL_CHANGE`) | 200 or 202 | `EMAIL_IN_USE`, `SELF_ACCESS_CHANGE_NOT_ALLOWED`, `REQUEST_ALREADY_OPEN` | — | — | Y | EP-STF-04 |
| A20 | POST | `/api/v1/admin/staff/{id}/deactivation` | Staff:96 | `STAFF_MANAGE` [:238]; not self (:244) | `Reason` | `StaffDetail` + ETag | 200 | `SELF_ACCESS_CHANGE_NOT_ALLOWED`, `LAST_PRIVILEGED_ACCESS`, `INVALID_STATE` | — | — | Y | EP-STF-05 |
| A21 | POST | `/api/v1/admin/staff/{id}/reactivation` | Staff:104 | `STAFF_MANAGE` [:268] | `Reason` | `StaffDetail` + ETag (200); or `ApprovalView` (202) for an account holding a sensitive permission (SR-01, Task 20A; proposal `STAFF_REACTIVATION`) | 200 or 202 | `INVALID_STATE`, `REQUEST_ALREADY_OPEN` | — | — | Y | added (7A.2) |
| A22 | POST | `/api/v1/admin/staff/{id}/session-revocations` | Staff:114 | `STAFF_MANAGE` [:292] | `Reason` | `{sessionsEnded}` | 200 | 404 | — | — | — | added (7A.2) |
| A23 | POST | `/api/v1/admin/staff/{id}/credential-setups` | Staff:120 | `STAFF_MANAGE` [:314]; not self (:320) | `Reason` | `SetupLink`, no-store (201); or `ApprovalView` (202) for an account holding a sensitive permission, the link then being issued at execution (SR-01, Task 20A; proposal `STAFF_CREDENTIAL_SETUP`) | 201 or 202 | `SELF_ACCESS_CHANGE_NOT_ALLOWED`, `INVALID_STATE`, `REQUEST_ALREADY_OPEN` | — | — | — | added (7A.2) |
| A24 | POST | `/api/v1/admin/staff/{id}/role-change-requests` | Staff:129 | `STAFF_MANAGE` [:373]; not self (:379) | `RoleChange` | `RoleChangeResult` | 200 or 202 | `SELF_ACCESS_CHANGE_NOT_ALLOWED`, `REQUEST_ALREADY_OPEN`, `LAST_PRIVILEGED_ACCESS` | — | — | — | EP-STF-06 |
| A25 | POST | `/api/v1/admin/staff/{id}/second-factor-reset-requests` | Staff:137 | `STAFF_MANAGE` [:441]; not self (:447) | `Reason` | `ApprovalView` | 202 | `SECOND_FACTOR_NOT_ENROLLED`, `REQUEST_ALREADY_OPEN` | — | — | — | EP-STF-07 |

#### 2.4.3 approval — ApprovalController (`approval/internal/ApprovalController.java`)

| # | Method | Path | Line | Perm / object rule | Req | Resp | OK | Errors | Params | Ver | EP |
|---|---|---|---|---|---|---|---|---|---|---|---|
| A26 | GET | `/api/v1/admin/approvals` | 50 | any FULL staff. Rows limited to the caller's own requests or operation types whose approve/execute permission the caller holds (`ApprovalService.java:290-335`) | — | `PageResponse<ApprovalView>` | 200 | — | `queue` (AWAITING_MY_DECISION, MINE, AWAITING_EXECUTION, ALL), `state`, `type`, p,s | — | EP-APR-01 |
| A27 | GET | `/api/v1/admin/approvals/{id}` | 57 | visible to the requester or an eligible approver/executor, otherwise 404 (`:338-342,364-370`) | — | `ApprovalView` + ETag | 200 | 404 | — | — | EP-APR-02 |
| A28 | POST | `/api/v1/admin/approvals/{id}/decision` | 63 | the policy's approve permission; not the requester; not one's own access; for ACCESS_GRANT not a holder of the role being widened, and not the subject of an account change (`AccessGrantExecutor.checkApprover`, SR-01, SR-02, Task 20A) | `DecisionRequest` | `ApprovalView` + ETag | 200 | 403 `FORBIDDEN`, `SELF_APPROVAL_NOT_ALLOWED`, 409 `INVALID_STATE` | — | Y | EP-APR-03 |
| A29 | POST | `/api/v1/admin/approvals/{id}/execution` | 71 | the policy's execute permission; not the approver; not the requester when distinct execution is required; proposal hash checked (`:206-229`). Account changes: not the subject; proposal bound to the account version (Task 20A) | — | `{request,state,result}` + ETag, `Cache-Control: no-store` (Task 20A). An approved setup link is in `result.setupToken` `{url, expiresAt}`, shown once | 200 | `APPROVER_CANNOT_EXECUTE`, `REQUESTER_CANNOT_EXECUTE`, `PROPOSAL_INTEGRITY_FAILED`, `BLOCKED_BY_RESERVATIONS`, `APPROVAL_STALE`, `OPERATION_NOT_AVAILABLE`, 403/409 `SELF_APPROVAL_NOT_ALLOWED`, `EMAIL_IN_USE` | — | Y | EP-APR-04 |
| A30 | POST | `/api/v1/admin/approvals/{id}/withdrawal` | 79 | requester only (`:260-263`) | — | `ApprovalView` + ETag | 200 | 403, 409 `INVALID_STATE` | — | Y | EP-APR-05 |
| A31 | GET | `/api/v1/admin/approval-policies` | 86 | `STAFF_MANAGE` or `ACCESS_APPROVE` (controller `@PreAuthorize`, :87) | — | `List<PolicyView>` | 200 | — | — | — | EP-ROL-05 |

#### 2.4.4 audit — AuditRecordController (`audit/internal/AuditRecordController.java`)

| # | Method | Path | Line | Perm [service:line] | Resp | OK | Errors | Params | EP |
|---|---|---|---|---|---|---|---|---|---|
| A32 | GET | `/api/v1/admin/audit-records` | 30 | `AUDIT_VIEW` [AuditReviewService:53]; the caller's own actions are excluded (:60) | `CursorPage{items,nextCursor}` | 200 | `VALIDATION_FAILED` (bad cursor) | `from`, `to`, `actorId`, `action`, `resourceType`, `resourceId`, `outcome`, c,s | EP-AUD-01 |
| A33 | GET | `/api/v1/admin/audit-records/{id}` | 50 | `AUDIT_VIEW` [:106]; the caller's own record answers 404 (:111) | `AuditRecordView` | 200 | 404 | — | EP-AUD-02 |

#### 2.4.5 catalog — Category, Product, Sku, Media controllers (`catalog/internal/`)

| # | Method | Path | Ctrl:line | Perm [service:line] | Req | Resp | OK | Errors | Params | Key | Ver | EP |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| A34 | GET | `/api/v1/admin/categories` | Category:34 | `CATALOG_MANAGE` [CategoryService:215] | — | `List<TreeNode>` | 200 | — | — | — | — | EP-CAT-02 |
| A35 | GET | `/api/v1/admin/categories/search` | Category:39 | `CATALOG_MANAGE` [:235] | — | `PageResponse<CategoryView>` | 200 | — | `q`, `active`, `parentId`, `roots`, p,s | — | — | added (7B.2) |
| A36 | POST | `/api/v1/admin/categories` | Category:47 | `CATALOG_MANAGE` [:90] | `CategoryInput` | `CategoryView` + ETag | 201 | `SLUG_IN_USE`, `CATEGORY_NOT_ACTIVE` | — | — | — | EP-CAT-03 |
| A37 | GET | `/api/v1/admin/categories/{id}` | Category:54 | `CATALOG_MANAGE` [:206] | — | `CategoryView` + ETag | 200 | 404 | — | — | — | added (7B.2) |
| A38 | PUT | `/api/v1/admin/categories/{id}` | Category:60 | `CATALOG_MANAGE` [:118] | `CategoryInput` | `CategoryView` + ETag | 200 | `CATEGORY_CYCLE`, `SLUG_IN_USE` | — | — | Y | EP-CAT-04 |
| A39 | DELETE | `/api/v1/admin/categories/{id}` | Category:68 | `CATALOG_MANAGE` [:182] | — | — | 204 | 409 `CATEGORY_IN_USE` | — | — | — | EP-CAT-05 |
| A40 | GET | `/api/v1/admin/products` | Product:35 | `CATALOG_MANAGE` [ProductService:431] | — | `PageResponse<ProductSummary>` | 200 | `UNSUPPORTED_SORT` | `state`, `categoryId`, `q`, `sort` (updatedAt,desc, createdAt,desc, name,asc, name,desc), p,s | — | — | EP-PRD-04 |
| A41 | POST | `/api/v1/admin/products` | Product:43 | `CATALOG_MANAGE` [:100] | `ProductInput` | `ProductDetail` + ETag | 201 | `SLUG_IN_USE`, `CATEGORY_NOT_ACTIVE` | — | — | — | EP-PRD-05 |
| A42 | GET | `/api/v1/admin/products/{id}` | Product:50 | `CATALOG_MANAGE` [:397] | — | `ProductDetail` + ETag | 200 | 404 | — | — | — | EP-PRD-06 |
| A43 | PUT | `/api/v1/admin/products/{id}` | Product:55 | `CATALOG_MANAGE` [:128] | `ProductInput` | `ProductDetail` + ETag | 200 | `SLUG_IN_USE` | — | — | Y | EP-PRD-07 |
| A44 | PUT | `/api/v1/admin/products/{id}/options` | Product:62 | `CATALOG_MANAGE` [:279] | `OptionsInput` | `ProductDetail` + ETag | 200 | `OPTIONS_IN_USE`, `DUPLICATE_LABEL` | — | — | Y | EP-SKU-01 |
| A45 | POST | `/api/v1/admin/products/{id}/publication` | Product:69 | `CATALOG_MANAGE` [:197] | — | `ProductDetail` + ETag | 200 | 422 `PUBLICATION_REQUIREMENTS_NOT_MET` | — | — | Y | EP-PRD-08 |
| A46 | POST | `/api/v1/admin/products/{id}/withdrawal` | Product:75 | `CATALOG_MANAGE` [:220] | `Reason?` | `ProductDetail` + ETag | 200 | 409 `INVALID_STATE` | — | — | Y | EP-PRD-09 |
| A47 | POST | `/api/v1/admin/products/{id}/archival` | Product:82 | `CATALOG_MANAGE` [:237] | `Reason?` | `ProductDetail` + ETag | 200 | 409 `ARCHIVAL_BLOCKED` | — | — | Y | EP-PRD-10 |
| A48 | POST | `/api/v1/admin/products/{productId}/skus` | Sku:32 | `CATALOG_MANAGE` [SkuService:76]; **+`PRICE_CHANGE`** if a price is given (:80-83) | `SkuInput` | `SkuView` + ETag | 201 | `SKU_CODE_IN_USE`, `DUPLICATE_VARIANT`, `INVALID_OPTION_COMBINATION` | — | — | — | EP-SKU-02 |
| A49 | PATCH | `/api/v1/admin/skus/{id}` | Sku:39 | `CATALOG_MANAGE` [:141]; allowlist `active`, `lowStockLevel` (:148-152) | `JsonNode` (merge patch) | `SkuView` + ETag | 200 | `UNKNOWN_FIELD`, `PRICE_REQUIRED`, `LAST_ACTIVE_SKU` | — | — | Y | EP-SKU-03 |
| A50 | POST | `/api/v1/admin/skus/{id}/price-changes` | Sku:46 | `PRICE_CHANGE` [:208] | `PriceInput` | `SkuView` + ETag | 200 | `UNCHANGED` | — | — | Y | EP-SKU-04 |
| A51 | GET | `/api/v1/admin/skus/{id}/price-changes` | Sku:54 | `CATALOG_MANAGE` or `PRICE_CHANGE` [:230] | — | `PageResponse<PriceChangeView>` | 200 | 404 | p,s | — | — | added (7B.2) |
| A52 | POST | `/api/v1/admin/skus/{id}/code-corrections` | Sku:60 | `CATALOG_MANAGE` [:254] | `CodeCorrection` | `SkuView` + ETag | 200 | `SKU_CODE_IN_USE` | — | — | Y | EP-SKU-05 |
| A53 | POST | `/api/v1/admin/products/{productId}/media` | Media:33 | `CATALOG_MANAGE` [MediaService:78]; the SKU must belong to the product (:108,319-322) | multipart `file`, `skuId`, `altTextKm`, `altTextEn` | `MediaView` | 201 | `UNSUPPORTED_IMAGE`, `IMAGE_TOO_LARGE`, `STORAGE_NOT_CONFIGURED` | — | — | — | EP-MED-01 |
| A54 | PATCH | `/api/v1/admin/media/{id}` | Media:43 | `CATALOG_MANAGE` [:138]; allowlist `altText`, `position`, `skuId` (:145-149) | `JsonNode` | `MediaView` | 200 | `UNKNOWN_FIELD`, `INVALID_TYPE` | — | — | — | EP-MED-02 |
| A55 | DELETE | `/api/v1/admin/media/{id}` | Media:48 | `CATALOG_MANAGE` [:220] | — | — | 204 | `LAST_IMAGE` | — | — | — | EP-MED-03 |
| A56 | GET | `/api/v1/admin/media/{id}/content` | Media:54 | `CATALOG_MANAGE` [:252] | — | image bytes, no-store, CSP sandbox | 200 | 404 | — | — | — | added (7B.2) |

#### 2.4.6 configuration — Settings and FulfillmentSettings controllers (`configuration/internal/`)

| # | Method | Path | Ctrl:line | Perm [service:line] | Req | Resp | OK | Errors | Ver | EP |
|---|---|---|---|---|---|---|---|---|---|---|
| A57 | GET | `/api/v1/admin/settings` | Settings:37 | `SETTINGS_MANAGE` [SettingsService:84] | — | `List<SettingView>` | 200 | — | — | EP-CFG-01 |
| A58 | GET | `/api/v1/admin/settings/{key}` | Settings:42 | `SETTINGS_MANAGE` [:92] | — | `SettingView` + ETag | 200 | 404 | — | added (7A.2) |
| A59 | PUT | `/api/v1/admin/settings/{key}` | Settings:48 | `SETTINGS_MANAGE` [:101] | `SettingUpdate{value: JsonNode}` (schema-validated) | `SettingView` + ETag | 200 | 422 `POLICY_NOT_CONFIGURED`, `VALIDATION_FAILED` | Y | EP-CFG-02 |
| A60 | GET | `/api/v1/admin/settings/{key}/history` | Settings:55 | `SETTINGS_MANAGE` [:140]; at most 50 records (:145) | — | `List<AuditRecordView>` | 200 | 404 | — | added (7A.2) |
| A61 | GET | `/api/v1/admin/service-areas` | FulfillmentSettings:31 | `SETTINGS_MANAGE` [FulfillmentSettingsService:128] | — | `List<AreaView>` | 200 | — | — | EP-CFG-03 |
| A62 | POST | `/api/v1/admin/service-areas` | FulfillmentSettings:36 | `SETTINGS_MANAGE` [:134] | `AreaInput` | `AreaView` + ETag | 201 (no `Location`) | `DUPLICATE`, `INVALID_CODE`, `TOO_MANY` | — | EP-CFG-04 |
| A63 | PUT | `/api/v1/admin/service-areas/{id}` | FulfillmentSettings:44 | `SETTINGS_MANAGE` [:157] | `AreaInput` | `AreaView` + ETag | 200 | `NOT_EDITABLE` (code) | Y | EP-CFG-05 |
| A64 | GET | `/api/v1/admin/pickup-locations` | FulfillmentSettings:52 | `SETTINGS_MANAGE` [:183] | — | `List<PickupView>` | 200 | — | — | added (7C.2) |
| A65 | POST | `/api/v1/admin/pickup-locations` | FulfillmentSettings:57 | `SETTINGS_MANAGE` [:189] | `PickupInput` | `PickupView` + ETag | 201 (no `Location`) | 409 `CONFLICT` (one active) | — | EP-CFG-06 |
| A66 | PUT | `/api/v1/admin/pickup-locations/{id}` | FulfillmentSettings:65 | `SETTINGS_MANAGE` [:211] | `PickupInput` | `PickupView` + ETag | 200 | 409 `CONFLICT` | Y | EP-CFG-07 |

#### 2.4.7 inventory — InventoryController (`inventory/internal/InventoryController.java`)

| # | Method | Path | Line | Perm [service:line] | Req | Resp | OK | Errors | Params | Key | Ver | EP |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| A67 | GET | `/api/v1/admin/inventory` | 60 | `INVENTORY_VIEW` [InventoryQueryService:101] | — | `PageResponse<StockRow>` | 200 | — | `q`, `lowStock`, `onHold`, `includeArchived`, p,s | — | — | EP-INV-01 |
| A68 | GET | `/api/v1/admin/inventory/ledger-check` | 68 | `INVENTORY_VIEW` [:186] | — | `LedgerCheck` | 200 | — | — | — | — | EP-INV-04 |
| A69 | GET | `/api/v1/admin/inventory/{skuId}` | 73 | `INVENTORY_VIEW` [:132] | — | `StockDetail` | 200 | 404 | — | — | — | EP-INV-02 |
| A70 | GET | `/api/v1/admin/inventory/{skuId}/movements` | 78 | `INVENTORY_VIEW` [:150] | — | `MovementPage` | 200 | `INVALID_CURSOR` | c,s | — | — | EP-INV-03 |
| A71 | GET | `/api/v1/admin/inventory/{skuId}/reservations` | 84 | `INVENTORY_VIEW` [ReservationService:226] | — | `PageResponse<Reservation>` | 200 | `INVALID_FILTER` | `state`, p,s | — | — | added (7C.2) |
| A72 | GET | `/api/v1/admin/inventory-locations` | 99 | `INVENTORY_VIEW` or `SETTINGS_MANAGE` [InventoryLocations:52] | — | `List<LocationView>` | 200 | — | — | — | — | added (7B.2) |
| A73 | POST | `/api/v1/admin/inventory-locations` | 104 | `SETTINGS_MANAGE` [InventoryLocations:61] | `LocationInput` | `LocationView` | 201 | 409 `LOCATION_ALREADY_CONFIGURED`, `INVALID_CODE` | — | — | — | EP-INV-05 |
| A74 | GET | `/api/v1/admin/allocation-transfers` | 112 | `INVENTORY_VIEW` [AllocationTransferService:143] | — | `PageResponse<TransferSummary>` | 200 | — | `skuId`, p,s | — | — | EP-INV-06 |
| A75 | POST | `/api/v1/admin/allocation-transfers` | 118 | `TRANSFER_REQUEST` or `TRANSFER_RECORD` [:80] | `TransferInput` | `TransferView` | 201 | 422 `POLICY_NOT_CONFIGURED`, 409 `OPERATION_NOT_AVAILABLE`, 409 `INSUFFICIENT_STOCK` | — | Y | — | EP-INV-07 |
| A76 | GET | `/api/v1/admin/goods-receipts` | 128 | `INVENTORY_VIEW` [GoodsReceiptService:219] | — | `PageResponse<ReceiptSummary>` | 200 | — | `state`, `skuId`, `q`, p,s | — | — | EP-RCV-01 |
| A77 | POST | `/api/v1/admin/goods-receipts` | 135 | `INVENTORY_RECEIVE` [:100] | `ReceiptInput` | `ReceiptView` + ETag | 201 | `SKU_ARCHIVED`, `IN_FUTURE`, `EXCEEDS_COUNTED` | — | Y | — | EP-RCV-02 |
| A78 | GET | `/api/v1/admin/goods-receipts/{id}` | 144 | `INVENTORY_VIEW` [:213] | — | `ReceiptView` + ETag | 200 | 404 | — | — | — | EP-RCV-03 |
| A79 | PUT | `/api/v1/admin/goods-receipts/{id}` | 150 | `INVENTORY_RECEIVE` [:132] | `ReceiptInput` | `ReceiptView` + ETag | 200 | 409 `INVALID_STATE` | — | — | Y | EP-RCV-04 |
| A80 | POST | `/api/v1/admin/goods-receipts/{id}/confirmation` | 158 | `INVENTORY_RECEIVE` [:162] | — | `ReceiptView` + ETag | 200 | 409 `INVALID_STATE`, `INVENTORY_LOCATION_NOT_CONFIGURED` | — | — | Y | EP-RCV-05 |
| A81 | GET | `/api/v1/admin/stock-adjustments` | 167 | `INVENTORY_VIEW` [StockAdjustmentService:170] | — | `PageResponse<AdjustmentView>` | 200 | — | `state`, `skuId`, p,s | — | — | EP-ADJ-01 |
| A82 | POST | `/api/v1/admin/stock-adjustments` | 174 | `ADJUSTMENT_REQUEST` [:88] | `AdjustmentInput` | `AdjustmentView` | 201 | `POLICY_NOT_CONFIGURED`, `OUT_OF_RANGE` | — | Y | — | EP-ADJ-02 |
| A83 | GET | `/api/v1/admin/stock-adjustments/{id}` | 182 | `INVENTORY_VIEW` [:164] | — | `AdjustmentView` | 200 | 404 | — | — | — | EP-ADJ-03 |
| A84 | POST | `/api/v1/admin/stock-counts` | 189 | `INVENTORY_COUNT` [StockControlService:82] | `CountInput` | `CountView` + ETag | 201 | 404 | — | Y | — | EP-REC-01 |
| A85 | GET | `/api/v1/admin/stock-counts` | 198 | `INVENTORY_VIEW` [:146] | — | `PageResponse<CountView>` | 200 | — | `discrepancyState`, `skuId`, p,s | — | — | EP-REC-02 |
| A86 | GET | `/api/v1/admin/stock-counts/{id}` | 205 | `INVENTORY_VIEW` [:140] | — | `CountView` + ETag | 200 | 404 | — | — | — | EP-REC-03 |
| A87 | POST | `/api/v1/admin/stock-counts/{id}/resolution` | 211 | `INVENTORY_COUNT` [:116] | `Reason` | `CountView` + ETag | 200 | 409 `INVALID_STATE` | — | — | Y | EP-REC-04 |
| A88 | GET | `/api/v1/admin/sales-holds` | 218 | `INVENTORY_VIEW` [:249] | — | `PageResponse<HoldView>` | 200 | — | `open`, `skuId`, p,s | — | — | added (7B.2) |
| A89 | POST | `/api/v1/admin/sales-holds` | 225 | `SALES_HOLD_MANAGE` [:190] | `HoldInput` | `HoldView` | 201 | 409 `ALREADY_ON_HOLD` | — | — | — | EP-REC-05 |
| A90 | POST | `/api/v1/admin/sales-holds/{id}/lift` | 231 | `SALES_HOLD_MANAGE` [:223] | `Reason` | `HoldView` | 200 | 409 `INVALID_STATE` | — | — | — | EP-REC-06 |

#### 2.4.8 ordering — AdminOrderController (`ordering/internal/AdminOrderController.java`)

| # | Method | Path | Line | Perm [service:line] | Req | Resp | OK | Errors | Params | Key | Ver | EP |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| A91 | GET | `/api/v1/admin/orders` | 39 | `ORDER_VIEW` [OrderService:99] | — | `PageResponse<StaffSummary>` | 200 | `UNSUPPORTED_SORT`, `INVALID_FILTER` | `reference`, `state`, `customerId`, `fulfillmentMethod`, `phone`, `placedFrom`, `placedTo`, `sort` (placedAt,desc, placedAt,asc, total,desc), p,s | — | — | EP-ORD-05 |
| A92 | GET | `/api/v1/admin/orders/{reference}` | 50 | `ORDER_VIEW` [:157] | — | `StaffOrderView` + ETag | 200 | 404 `ORDER_NOT_FOUND` | — | — | — | EP-ORD-06 |
| A93 | GET | `/api/v1/admin/orders/{reference}/history` | 56 | `ORDER_VIEW` [:163] | — | `List<StaffHistoryEntry>` | 200 | 404 | — | — | — | added (7C.2) |
| A94 | POST | `/api/v1/admin/orders/{reference}/confirmation` | 61 | `ORDER_MANAGE` [:174] | — | `StaffOrderView` + ETag | 200 | 409 `INVALID_STATE` | — | — | Y | EP-ORD-07 |
| A95 | POST | `/api/v1/admin/orders/{reference}/offline-payments` | 68 | `PAYMENT_RECORD` [OrderAdminService:83]; the response re-read needs `ORDER_VIEW` (see F-03) | `PaymentInput{amount}` | `StaffOrderView` + ETag | 200 | `AMOUNT_MISMATCH`, 409 `INVALID_STATE`, `UNSUPPORTED_CURRENCY` | — | Y | — | EP-ORD-11 |
| A96 | GET | `/api/v1/admin/order-exceptions` | 82 | `ORDER_VIEW` [:163] | — | `PageResponse<ExceptionView>` | 200 | `INVALID_FILTER` | `state`, `orderReference`, p,s | — | — | EP-ORD-08 |
| A97 | POST | `/api/v1/admin/order-exceptions` | 90 | `ORDER_MANAGE` [:191] | `RaiseInput` | `ExceptionView` | 201 | 400 `UNKNOWN` (orderReference or assignee) | — | — | — | EP-ORD-09 |
| A98 | POST | `/api/v1/admin/order-exceptions/{id}/resolution` | 98 | `ORDER_MANAGE` [:216] | `ResolveInput` | `ExceptionView` | 200 | 404 `EXCEPTION_NOT_FOUND`, 409 `INVALID_STATE` | — | — | — | EP-ORD-10 |

#### 2.4.9 fulfillment — FulfillmentController (`fulfillment/internal/FulfillmentController.java`)

All responses are `no-store`. Fulfillment actions return `DetailView` + ETag.

| # | Method | Path | Line | Perm [service:line] | Req | OK | Errors | Params | Ver | EP |
|---|---|---|---|---|---|---|---|---|---|---|
| A99 | GET | `/api/v1/admin/fulfillments` | 45 | `ORDER_VIEW` [FulfillmentService:190] | — | 200 | `UNSUPPORTED_SORT`, `INVALID_FILTER` | `method`, `state`, `reference`, `sort` (createdAt,asc, createdAt,desc, waiting), p,s | — | EP-FUL-01 |
| A100 | POST | `/api/v1/admin/fulfillments` | 54 | `FULFILLMENT_MANAGE` [:132] | `InitializeInput{orderReference}` | 201 or 200 | 404, 409 `INVALID_STATE` | — | — | added (7D.2) |
| A101 | GET | `/api/v1/admin/fulfillments/{id}` | 65 | `ORDER_VIEW` [:249] | — | 200 | 404 `FULFILLMENT_NOT_FOUND` | — | — | EP-FUL-02 |
| A102 | GET | `/api/v1/admin/fulfillments/{id}/history` | 70 | `ORDER_VIEW` [:255] | — | 200 | 404 | — | — | added (7D.2) |
| A103 | POST | `/api/v1/admin/fulfillments/{id}/preparation-start` | 77 | `FULFILLMENT_MANAGE` [:339] | — | 200 | 409 `INVALID_STATE` | — | Y | added (7D.2) |
| A104 | PUT | `/api/v1/admin/fulfillments/{id}/lines/{orderLineId}` | 83 | `FULFILLMENT_MANAGE` [:366]; the line must belong to the fulfillment (:381-384) | `LineInput` | 200 | `LINE_NOT_FOUND`, `OUT_OF_RANGE` | — | Y | added (7D.2) |
| A105 | POST | `/api/v1/admin/fulfillments/{id}/preparation` | 90 | `FULFILLMENT_MANAGE` [:406] | — | 200 | `PREPARATION_INCOMPLETE`, `FULFILLMENT_METHOD_MISMATCH` | — | Y | EP-FUL-03 |
| A106 | POST | `/api/v1/admin/fulfillments/{id}/assignment` | 98 | `FULFILLMENT_MANAGE` [:450] | `AssignInput` | 200 | `DELIVERY_PARTY_NOT_FOUND`, `INACTIVE` | — | Y | EP-DLV-01 |
| A107 | POST | `/api/v1/admin/fulfillments/{id}/dispatch` | 105 | `FULFILLMENT_MANAGE` [:516] | — (no body) | 200 | 409 `INVALID_STATE` | — | Y | EP-DLV-02 |
| A108 | POST | `/api/v1/admin/fulfillments/{id}/delivery-outcome` | 111 | `FULFILLMENT_MANAGE` [:572] | `OutcomeInput` | 200 | 409 `INVALID_STATE`, `REQUIRED` | — | Y | EP-DLV-03 |
| A109 | POST | `/api/v1/admin/fulfillments/{id}/reschedule` | 118 | `FULFILLMENT_MANAGE` [:633] | `RescheduleInput` | 200 | 409 `INVALID_STATE` | — | Y | EP-DLV-04 |
| A110 | GET | `/api/v1/admin/delivery-parties` | 125 | `FULFILLMENT_MANAGE` [DeliveryPartyService:61] | — | 200 `PageResponse<PartyView>` | — | `active`, p,s | — | EP-DLV-05 |
| A111 | POST | `/api/v1/admin/delivery-parties` | 132 | `FULFILLMENT_MANAGE` [:84] | `PartyInput` | 201 + ETag | `DELIVERY_PARTY_EXISTS` | — | — | EP-DLV-06 |
| A112 | GET | `/api/v1/admin/delivery-parties/{id}` | 140 | `FULFILLMENT_MANAGE` [:78] | — | 200 + ETag | `DELIVERY_PARTY_NOT_FOUND` | — | — | added (7D.2) |
| A113 | PUT | `/api/v1/admin/delivery-parties/{id}` | 146 | `FULFILLMENT_MANAGE` [:102] | `PartyInput` | 200 + ETag | `DELIVERY_PARTY_EXISTS` | — | Y | EP-DLV-07 |
| A114 | GET | `/api/v1/admin/delivery-parties/{id}/report` | 154 | `FULFILLMENT_MANAGE` [:125] | — | 200 `ReportView` | `INVALID_FILTER` | `from`, `to` | — | EP-DLV-08 |
| A115 | POST | `/api/v1/admin/fulfillments/{id}/ready` | 162 | `FULFILLMENT_MANAGE` [:684] | — | 200 | 409 `INVALID_STATE` | — | Y | EP-PUP-01 |
| A116 | POST | `/api/v1/admin/pickups/code-verifications` | 168 | `PICKUP_HANDOVER` [PickupService:107] | `VerifyInput{code,fulfillmentId?}` | 200 `Verified` | 422 `PICKUP_CODE_INVALID`, `PICKUP_CODE_LOCKED`, 409 `PICKUP_ALREADY_COLLECTED` | — | — | EP-PUP-02 |
| A117 | POST | `/api/v1/admin/pickups/{id}/collection` | 178 | `PICKUP_HANDOVER` [:219]; token bound to the verifying staff member (:250) | `CollectInput{verificationToken,collectorName}` | 200 | 409 `VERIFICATION_REQUIRED`, `PICKUP_ALREADY_COLLECTED`, `INVALID_STATE` | — | — | EP-PUP-03 |
| A118 | POST | `/api/v1/admin/pickups/{id}/reminders` | 184 | `FULFILLMENT_MANAGE` [FulfillmentService:741] | `FollowUpInput` | 200 | 409 `INVALID_STATE` | — | Y | EP-PUP-04 |
| A119 | POST | `/api/v1/admin/pickups/{id}/reviews` | 191 | `FULFILLMENT_MANAGE` [:782] | `ReviewInput` (KEEP_WAITING only) | 200 | 409 `INVALID_STATE` | — | Y | EP-PUP-05 |
| A120 | POST | `/api/v1/admin/pickups/{id}/code-flag-clearance` | 198 | `ORDER_MANAGE` [PickupService:293]; the response re-read needs `ORDER_VIEW` (see F-03) | `ClearInput{reason}` | 200 | `NOT_FLAGGED` | — | — | added (7D.2) |

None of the fulfillment endpoints requires `Idempotency-Key`.

#### 2.4.10 aftersales — staff endpoints (`aftersales/internal/AftersalesController.java`)

All responses are `no-store`.

| # | Method | Path | Line | Perm [service:line] | Req | Resp | OK | Errors | Params | Key | EP |
|---|---|---|---|---|---|---|---|---|---|---|---|
| A121 | GET | `/api/v1/admin/cancellation-requests` | 70 | `ORDER_VIEW` [CancellationService:176] | — | `PageResponse<StaffView>` | 200 | `INVALID_FILTER` | `state`, `orderReference`, p,s | — | EP-CAN-01 |
| A122 | GET | `/api/v1/admin/cancellation-requests/{id}` | 77 | `ORDER_VIEW` [:208] | — | `StaffView` | 200 | 404 `CANCELLATION_REQUEST_NOT_FOUND` | — | — | added (7E.2) |
| A123 | POST | `/api/v1/admin/cancellation-requests/{id}/decision` | 82 | `CANCELLATION_DECIDE` [:224] | `DecisionInput{decision,reason}` | `StaffView` | 200 | 409 `INVALID_STATE`, `ORDER_HANDED_OVER`, `PAYMENT_RECORDED_REFUND_REQUIRED` | — | — | EP-CAN-02 |
| A124 | POST | `/api/v1/admin/orders/{reference}/cancellation` | 88 | `CANCELLATION_DECIDE` [:269] | `StaffCancellationInput{source,reason}` | `StaffView`, `Location` | 201 | `CANCELLATION_SOURCE_MISMATCH`, `CANCELLATION_NOT_ALLOWED` | — | Y | EP-CAN-03 |
| A125 | POST | `/api/v1/admin/orders/{reference}/cancellation-requests` | 97 | `SUPPORT_HANDLE` [:137] | `RequestInput` | `StaffView`, `Location` | 201 | `CANCELLATION_REQUEST_EXISTS` | — | Y | EP-CAN-04 |
| A126 | GET | `/api/v1/admin/returns` | 108 | `ORDER_VIEW` [ReturnService:267] | — | `PageResponse<StaffView>` | 200 | `INVALID_FILTER` | `state`, `orderReference`, p,s | — | EP-RET-01 |
| A127 | GET | `/api/v1/admin/returns/{id}` | 115 | `ORDER_VIEW` [:298] | — | `StaffView` + ETag | 200 | 404 `RETURN_NOT_FOUND` | — | — | added (7E.2) |
| A128 | POST | `/api/v1/admin/orders/{reference}/return-requests` | 121 | `SUPPORT_HANDLE` [:137] | `RequestInput` | `StaffView`, `Location` | 201 | `RETURN_NOT_ALLOWED`, `RETURN_PERIOD_*`, `NOT_IN_ORDER` | — | Y | EP-RET-02 |
| A129 | POST | `/api/v1/admin/returns/{id}/decision` | 129 | `RETURN_DECIDE` [:310] | `DecisionInput` | `StaffView` | 200 | 409 `INVALID_STATE` | — | — | EP-RET-03 |
| A130 | POST | `/api/v1/admin/returns/{id}/goods-receipt` | 135 | `INVENTORY_INSPECT` [:342] | `ReceiptInput{lines}` | `StaffView` | 200 | `NOT_IN_RETURN`, `NOTHING_RECEIVED` | — | Y | EP-RET-04 |
| A131 | POST | `/api/v1/admin/returned-goods` | 144 | `INVENTORY_INSPECT` [ReturnedGoodsService:121] | `RecoveryInput` | `List<ItemView>` | 201 (no `Location`) | `RECOVERY_NOT_EXPECTED`, `QUANTITY_EXCEEDS_RETURNABLE` | — | Y | EP-RET-05 |
| A132 | GET | `/api/v1/admin/returned-goods` | 152 | `INVENTORY_VIEW` [:248] | — | `PageResponse<ItemView>` | 200 | `INVALID_FILTER` | `status`, `sourceType`, p,s | — | EP-RET-06 |
| A133 | GET | `/api/v1/admin/returned-goods/expected` | 159 | `INVENTORY_VIEW` [:293] | — | `List<Expected>` (unpaged, see F-06) | 200 | — | — | — | added (7E.2) |
| A134 | GET | `/api/v1/admin/returned-goods/{id}` | 164 | `INVENTORY_VIEW` [:282] | — | `ItemView` | 200 | 404 `RETURNED_GOODS_NOT_FOUND` | — | — | added (7E.2) |
| A135 | POST | `/api/v1/admin/returned-goods/{id}/inspection` | 169 | `INVENTORY_INSPECT` [:194] | `InspectionInput` | `ItemView` | 200 | `ALREADY_INSPECTED`, `UNITS_NOT_ACCOUNTED` | — | — | EP-RET-07 |
| A136 | GET | `/api/v1/admin/orders/{reference}/after-sales` | 177 | `ORDER_VIEW` [AftersalesQueryService:55] | — | `StaffView` | 200 | 404 `ORDER_NOT_FOUND` | — | — | added (7E.2) |

None of the staff after-sales endpoints requires `If-Match`.

#### 2.4.11 support — InquiryController (`support/internal/InquiryController.java`)

| # | Method | Path | Line | Perm [service:line] | Req | Resp | OK | Errors | Params | Ver | EP |
|---|---|---|---|---|---|---|---|---|---|---|---|
| A137 | GET | `/api/v1/admin/inquiries` | 50 | `SUPPORT_HANDLE` [InquiryService:172] | — | `PageResponse<Summary>` | 200 | `INVALID_FILTER` | `state`, `assignedTo`, `mine`, p,s | — | EP-SPT-02 |
| A138 | GET | `/api/v1/admin/inquiries/{id}` | 58 | `SUPPORT_HANDLE` [:207] | — | `Detail` + ETag | 200 | 404 `INQUIRY_NOT_FOUND` | — | — | EP-SPT-03 |
| A139 | POST | `/api/v1/admin/inquiries/{id}/notes` | 63 | `SUPPORT_HANDLE` [:217] | `NoteInput` | `Detail` + ETag | 200 | `INQUIRY_CLOSED` | — | — | EP-SPT-04 |
| A140 | PATCH | `/api/v1/admin/inquiries/{id}` | 69 | `SUPPORT_HANDLE` [:250]; the assignee must be active and hold `SUPPORT_HANDLE` (:283-287) | `UpdateInput` | `Detail` + ETag | 200 | `INVALID_TRANSITION`, `NOT_ASSIGNABLE` | — | Y | EP-SPT-05 |

#### 2.4.12 notification — NotificationAdminController (`notification/internal/NotificationAdminController.java`)

| # | Method | Path | Line | Perm [service:line] | Resp | OK | Errors | Params | EP |
|---|---|---|---|---|---|---|---|---|---|
| A141 | GET | `/api/v1/admin/notifications` | 32 | `SUPPORT_HANDLE` [NotificationAdminService:106] | `PageResponse<Summary>` | 200 | `INVALID_FILTER`, `INVALID_RANGE`, `RANGE_TOO_LONG` | `state`, `eventType`, `recipientType`, `from`, `to`, p,s | EP-NOT-01 |
| A142 | GET | `/api/v1/admin/notifications/statistics` | 42 | `SUPPORT_HANDLE` [:158] | `Statistics` | 200 | `INVALID_RANGE` | `from`, `to` | added (7G.3) |
| A143 | GET | `/api/v1/admin/notifications/{id}` | 49 | `SUPPORT_HANDLE` [:152] | `Detail` | 200 | 404 `NOTIFICATION_NOT_FOUND` | — | added (7G.3) |
| A144 | POST | `/api/v1/admin/notifications/{id}/resend` | 54 | `SUPPORT_HANDLE` [:198] | `Detail` | 200 | 409 `NOTIFICATION_NOT_FAILED`, `NOTIFICATION_NOT_RESENDABLE`, `RESEND_LIMIT_REACHED`, `RECIPIENT_UNAVAILABLE` | — | EP-NOT-02 |

#### 2.4.13 reporting — ReportController (`reporting/internal/ReportController.java`)

All responses are `no-store`.

| # | Method | Path | Line | Perm [service:line] | Resp | OK | Errors | Params | EP |
|---|---|---|---|---|---|---|---|---|---|
| A145 | GET | `/api/v1/admin/reports/overview` | 34 | `REPORT_OPERATIONS` [ReportService:62] | `Overview` | 200 | `INVALID_RANGE`, `RANGE_TOO_LONG`, 503 `REPORT_TIMEOUT` | `from`, `to` | EP-RPT-01 |
| A146 | GET | `/api/v1/admin/reports/operations/{code}` | 41 | `REPORT_OPERATIONS` or `REPORT_PERFORMANCE` [:67], then the report's own permission | `Report` | 200 | `UNKNOWN_REPORT`, `INVALID_SORT`, 403 | `from`, `to`, `groupBy`, `sort` (PRODUCTS only), p,s | EP-RPT-02 |
| A147 | GET | `/api/v1/admin/reports/performance` | 50 | `REPORT_PERFORMANCE` [:77] | `Report` | 200 | as A145 | `from`, `to`, `groupBy` | EP-RPT-03 |
| A148 | GET | `/api/v1/admin/reports/sales` | 58 | `REPORT_SALES` [:83] | `Report` | 200 | as A145 | `from`, `to`, `groupBy`, p,s | EP-RPT-04 |
| A149 | GET | `/api/v1/admin/alerts` | 67 | any FULL staff (`ReportService.java:90-93`); each alert is filtered by the caller's permissions | `List<Alert>` | 200 | — | — | EP-RPT-05 |
| A150 | GET | `/api/v1/admin/reports/operations/{code}/export` | 72 | `REPORT_EXPORT` [:100] + the report's permission (:114) | CSV attachment, `nosniff` | 200 | 422 `EXPORT_TOO_LARGE`, `INVALID_FILTER` | `from`, `to`, `groupBy`, `table`, `sort` | added (7G.3) |
| A151 | GET | `/api/v1/admin/reports/performance/export` | 82 | `REPORT_EXPORT` + `REPORT_PERFORMANCE` | CSV | 200 | as A150 | `from`, `to`, `groupBy`, `table` | added (7G.3) |
| A152 | GET | `/api/v1/admin/reports/sales/export` | 91 | `REPORT_EXPORT` + `REPORT_SALES` | CSV | 200 | as A150 | `from`, `to`, `groupBy`, `table` | added (7G.3) |

### 2.5 Platform Paths (not REST resources)

| Method | Path | Chain | Access | Notes |
|---|---|---|---|---|
| GET | `/actuator/health`, `/actuator/health/liveness`, `/actuator/health/readiness` | applicationSecurity:138 | permitAll | Only `health` is exposed (`application.yml:80-81`) |
| GET | `/v3/api-docs`, `/v3/api-docs/**`, `/swagger-ui.html`, `/swagger-ui/**` | documentationSecurity:119-129 | GET permitAll, other methods denyAll | Present only when `springdoc.api-docs.enabled=true` (Section 3.4) |
| any | `/error` | applicationSecurity:143 | permitAll | `shared/web/ProblemErrorController.java:30` renders a problem for requests already authorized or refused |

### 2.6 Counts

| Realm | Endpoints | Access breakdown |
|---|---|---|
| Public (`/api/v1/public`) | 5 | anonymous GET |
| Internal (`/api/v1/internal`) | 1 | network restriction only |
| Customer (`/api/v1/store`) | 29 | 14 open to visitors (5 auth/session, 5 cart, 3 checkout/placement, 1 contact form); 15 need a customer session |
| Staff (`/api/v1/admin`) | 152 | 3 permitAll (sign-in, session summary, credential setup); 1 `SECOND_FACTOR` stage; 1 any staff stage (sign-out); 3 `FULL` or `ENROLLMENT`; 144 `FULL`, of which 136 have an explicit `@PreAuthorize`, 5 use policy checks in `ApprovalService`, and 3 are self-service (`/me/recovery-codes`, `/me/password`, `/alerts`) |
| **Total** | **187** | plus 3 health probes, documentation paths (local only), and `/error` |

## 3. Comparison with API_SPECIFICATION.md (API-001 v1.6)

The sections that report implementation status add up as follows:

| Section | Endpoints | Breakdown |
|---|---|---|
| 7A | 47 | 37 catalogue + 10 added |
| 7B | 51 | 45 + 6 |
| 7C | 26 | 21 + 5 |
| 7D | 27 | 20 + 7 |
| 7E | 19 | 13 + 6 |
| 7F | 5 | — |
| 7G | 12 | 7 catalogue + 5 listed additions |
| **Total** | **187** | |

The code registers exactly the same 187 method-and-path pairs. Each was checked one by one against the tables in Section 2.

### 3.1 (a) Endpoints in Code but Not Documented

None. The only route not listed in API_SPECIFICATION is `/error` (`ProblemErrorController.java:30`). It is a container error renderer, not an API endpoint.

### 3.2 (b) Documented as Implemented but Missing in Code

No missing endpoint. The specification has three internal inconsistencies:

| # | Location in API_SPECIFICATION | Issue |
|---|---|---|
| D-1 | §7G intro | (Corrected in API-001 v1.7.) Says Task 19A "adds 6 endpoints". The §7G.3 table lists 5 (notification detail, notification statistics, three exports), and the code has 5 (`NotificationAdminController.java:42,49`; `ReportController.java:72,82,91`). |
| D-2 | §7C.3 | (Corrected in API-001 v1.7.) Lists EP-CFG-08 (public storefront settings) as not implemented. §7A.1 records it as implemented in Task 14, and the code has it (`SettingsController.java:61`). |
| D-3 | §7F last bullet | (Corrected in API-001 v1.7.) Says `/api/v1/public/storefront-settings` came from Task 15A. It came from Task 14 (§7A.1; `SettingsController.java:23`). |

### 3.3 (c) Mismatches of Method, Path, Permission, Status or Headers

No method or path differs from the catalogue. The differences are in permissions, statuses, headers and error names.

| # | Endpoint | Specification | Code | Assessment |
|---|---|---|---|---|
| M-1 | EP-APR-01 `GET /admin/approvals` | §6.3: "Staff with any approve or execute permission" | Any FULL staff member may call it. Rows are limited to the caller's own requests and to visible operation types (`ApprovalService.java:290-335`) | Harmless broadening; staff with no approval permissions see only their own requests. Update §6.3 or §7A.1 |
| M-2 | EP-ROL-01, EP-ROL-04, EP-ROL-05 | §6.3: `STAFF_MANAGE` | `STAFF_MANAGE` or `ACCESS_APPROVE` (`RoleService.java:88,101`; `ApprovalController.java:87`) | Documented in §7A.1; no action |
| M-3 | EP-RPT-02 | §6.9: `REPORT_OPERATIONS` | `REPORT_OPERATIONS` or `REPORT_PERFORMANCE`, then a per-code check (`ReportService.java:67`) | Documented in §7G.2; no action |
| M-4 | EP-SKU-02 | §6.4: `CATALOG_MANAGE` | Also needs `PRICE_CHANGE` when a price is supplied (`SkuService.java:80-83`) | Documented in §7B.1; no action |
| M-5 | EP-SKU-04, EP-SKU-05 | §6.4: no "Version"; §7B.1 does not mention it | `If-Match` required (`SkuController.java:48,62`) | Documented only in the Task 15A report (lines 285–286). Add it to the specification |
| M-6 | EP-FUL-03, EP-DLV-01 to 04, EP-PUP-01, 04, 05, and the added fulfillment actions | §6.7: "State guard"; §7D: "as catalogued" | `If-Match` required (`FulfillmentService.java:342…785`) | Documented only in the Task 17A report (§5). Add it to the specification |
| M-7 | EP-DLV-02 (§5.6) | Body `{ "note": "optional" }` | No request body is read (`FulfillmentController.java:105-109`) | Update §5.6 |
| M-8 | EP-PUP-02 and 03 (§5.7) | 400 `CODE_NOT_MATCHED`, 409 `ALREADY_COLLECTED`, 400 `VERIFICATION_EXPIRED`; token "bound to this staff session" | 422 `PICKUP_CODE_INVALID`, 409 `PICKUP_ALREADY_COLLECTED`, 409 `VERIFICATION_REQUIRED` (`FulfillmentCodes`); token bound to the staff member (`PickupService.java:250`) | Documented in the Task 17A report (lines 432, 577–580). Update §5.7 |
| M-9 | §3.4 "201 Created, with `Location`" | All 201 responses carry `Location` | No `Location` on: `POST /store/account/addresses`, `/store/orders/{ref}/cancellation-requests`, `/store/orders/{ref}/return-requests`, `/store/inquiries` (deliberately, §7F), `/admin/service-areas`, `/admin/pickup-locations`, `/admin/returned-goods`, `/admin/staff/{id}/credential-setups`, `/admin/me/second-factor-enrollment`. Guest `POST /store/orders` also has none (deliberate, §7C.1) | Low; align §3.4 or add headers |
| M-10 | §3.3 "PATCH changes listed fields (JSON merge patch)" | Merge-patch media type | EP-SPT-05 `PATCH /admin/inquiries/{id}` declares no `consumes` and binds a typed record (`InquiryController.java:69-74`). The other PATCH endpoints accept `application/merge-patch+json` and `application/json` | Cosmetic |
| M-11 | §3.7 `Idempotency-Key` "scoped to the caller" | Scope is the caller | Scope is the resource for EP-ORD-11 (`OFFLINE_PAYMENT:<ref>`, `OrderAdminService.java:94`), EP-CAN-03 (`CancellationService.java:280`), EP-RET-04 (`ReturnService.java:353`) and EP-RET-05 (`ReturnedGoodsService.java:132`) | Info (F-05); document it or change the scope |
| M-12 | §3.9 "Staff updates of editable resources require If-Match" | — | Not required on EP-MED-02 (media PATCH), EP-CAN-02 and EP-RET-03 (decisions), EP-RET-07 (inspection), EP-REC-06 (lift), EP-ORD-10. These rely on state guards; EP-MED-02 has neither a version nor a state guard | Consistent with the catalogue's "Notes" column, except the media PATCH. Info |

### 3.4 OpenAPI, Documentation CSP and Production Profile

| Check | Evidence | Result |
|---|---|---|
| Groups `public`, `store`, `admin` (§7) | `shared/web/OpenApiConfiguration.java` beans `publicApi`, `storeApi`, `adminApi` | Conforms. `/api/v1/internal/**` is in no group, which is acceptable |
| Disabled by default | `src/main/resources/application.yml:95-99` (`api-docs.enabled: false`, `swagger-ui.enabled: false`) | Verified |
| Enabled only locally | `application-local.yml:17-21` | Verified |
| Production refuses documentation | `shared/config/ProductionSafetyCheck.java:18` (`@Profile("production")`) and `:53-56` (refuses start-up if either flag is true); `:41-45` (refuses `local`/`test` profiles together with `production`) | Verified |
| No bean or chain when disabled | `OpenApiConfiguration` and `documentationSecurity` are both `@ConditionalOnProperty(springdoc.api-docs.enabled=true)` (`SecurityConfiguration.java:121`). Otherwise the paths fall to `applicationSecurity` denyAll (:144) | Verified; `SecurityBoundaryIT.apiDocumentationIsNotPublishedOutsideDevelopment` (`src/test/.../SecurityBoundaryIT.java:103`) |
| Documentation CSP | `DOCUMENTATION_POLICY` = `default-src 'none'; script-src 'self'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; connect-src 'self'; frame-ancestors 'none'; base-uri 'none'; form-action 'none'` (`SecurityConfiguration.java:131-132`), only on documentation paths. The API keeps `default-src 'none'; frame-ancestors 'none'` (:172) | Verified by `DocumentationSecurityIT` (Swagger UI 200 with the documentation policy; `POST /v3/api-docs` 403; API response keeps `API_POLICY`) |
| Documentation is read-only | `documentationSecurity` denies every method except GET (:126) | Verified |

## 4. Authorization Audit Results

Severity scale: critical, high, medium, low, info. "Verified safe" means the code path was read and the control was found.

### 4.1 Missing Permission Checks — verified safe

All 152 staff endpoints were mapped to their service method (Section 2.4):

- **136** carry `@PreAuthorize` with the catalogued permission. Most also re-check with `CurrentPrincipal.require`.
- **5** approval operations enforce the policy's approve/execute permission and requester/approver separation inside `ApprovalService` (`:164-174`, `:206-223`, `:260-263`, `:338-342`, `:364-370`).
- **`GET /admin/alerts`** is any staff by design (EP-RPT-05; `ReportService.java:89-93`).
- **The 10 StaffAuth endpoints** are self-service or public sign-in steps.

Any route without a rule is refused (`SecurityConfiguration.java:79,107,144`).

The 15 customer endpoints that need a session are gated by the store chain (`:95-105`) and call `CurrentPrincipal.customer()`. The 14 visitor endpoints are intended to be public (FR-CHK-006) and are throttled where abuse is plausible: cart changes, placement, the contact form, authentication.

**No finding.**

### 4.2 BOLA / IDOR on Customer Endpoints — verified safe

Every customer endpoint that takes an identifier or reference scopes it to the session principal and answers 404 otherwise.

| Endpoint | Scoping evidence |
|---|---|
| S12, S13 addresses | `CustomerAddressService.java:88-105,114-116,156`: `where id = :id and customer_id = :c` |
| S16, S17 cart items | `CartService.java:190,197,208`: `where id = :id and cart_id = :cart`; the cart comes from the session or HMAC cookie |
| S21 place order | `CheckoutService.java:209-211`: client `cartId` must equal the caller's locked cart; `:463` saved address scoped to `owner.customerId()`; `:202` idempotency scoped to the owner |
| S23, S24 order, history | `OrderService.java:86-90`: `filter(o -> customer.equals(o.customerId()))` |
| S22 order list | `OrderService.java:64`: `where o.customer_id = :c` |
| S25, S26, S27 after-sales | `AftersalesSupport.java:48-52` `ownOrder`; return lines must belong to the order (`ReturnService.java:198-206`); idempotency scope includes the customer (`CancellationService.java:130`, `ReturnService.java:130`) |
| S28 pickup code | `PickupService.java:322-327` |
| S7 to S9 account | `CustomerAccountService.java:173,183,188,238`: `CurrentPrincipal.customer()` |

Test evidence:

- `CheckoutIT.customersSeeOnlyTheirOwnOrders` (`src/test/.../CheckoutIT.java:615`)
- `CheckoutIT.aForgedOrUnknownCartCookieGetsAFreshCart` (:243)
- `CustomerAddressIT.customersManageTheirOwnAddresses` (:42)

Staff object rules were also checked:

- Self-access changes are refused (`StaffManagementService.java:189,218,277,305,373`).
- Audit reviewers never see their own records (`AuditReviewService.java:60,111`).
- A media `skuId` must belong to the product (`MediaService.java:319-322`).
- A fulfillment line must belong to the fulfillment (`FulfillmentService.java:381-384`).
- An inquiry assignee must hold `SUPPORT_HANDLE` (`InquiryService.java:283-287`).

**No finding.**

### 4.3 Staff Endpoints Reachable with Partial Sessions — verified safe

- Partial stages reach only the second-factor step (`STAGE_SECOND_FACTOR`), sign-out, `GET /me` and enrollment (`STAGE_ENROLLMENT`) (`SecurityConfiguration.java:71-78`). Everything else needs `STAGE_FULL` (:79).
- Partial sessions carry no permission authorities (`PrincipalAuthentication.java:35-37`), so `@PreAuthorize` would also refuse them.
- Enrollment cannot replace an existing factor (`StaffAuthenticationService.java:183-187`).
- `/me` hides permissions below FULL (:232-234).
- Tests: `StaffIdentityIT.sensitiveStaffWithoutAFactorMustEnrolBeforeAnyPermissionApplies` (:63), `enrolledStaffReceiveNoPermissionUntilTheSecondFactorSucceeds` (:113), `gainingASensitivePermissionMidSessionRequiresTheSecondFactorFirst` (:197).

**No finding.** F-04 is a defense-in-depth note.

### 4.4 Mass Assignment — verified safe

- There are no JPA entities in `src/main/java`; `@Entity` and `@Table` do not occur. Every request body is a purpose-built Java `record` that exposes no `id`, `version`, `state`, owner or actor fields. The exceptions are state-transition inputs whose state field is the intended action, such as inquiry `state`, which is validated.
- Unknown JSON properties are rejected globally (`application.yml:56`, `fail-on-unknown-properties: true`).
- Free-form bodies have explicit allowlists:
  - customer profile PATCH: `CustomerAuthController.java:155-163`
  - SKU PATCH: `SkuService.java:148-152`
  - media PATCH: `MediaService.java:145-149`
  - setting value: schema-validated through `SettingValidator`
- The actor always comes from `CurrentPrincipal`.

**No finding.**

### 4.5 Sort and Filter Values Concatenated into SQL — verified safe

Every `JdbcClient.sql(...)` built with `+` or `StringBuilder` was reviewed. Request values are always bound as named parameters. Only constant fragments are concatenated.

| Location | Concatenated fragment | Origin |
|---|---|---|
| `ProductService.java:415-427, 466` | `Sort.sql` | enum constants via `switch` whitelist; otherwise `UNSUPPORTED_SORT` |
| `PublicCatalogService.java:140-152, 229-243` | `order` from enum `switch`; `where`/`joins` constant text; attribute filters bound as `:attr<i>` (:217-218) | whitelist |
| `FulfillmentService.java:220-225` | `order` | `switch` whitelist |
| `OrderService.java:140-144` | `order` | `switch` whitelist |
| `OperationsReports.java:382-390, 414` | `productOrder(sort)` | `switch` whitelist, `INVALID_SORT` |
| `ReportPeriod.java:104-105` (`bucket(column)`) | constant column names; unit and zone bound as `:unit`, `:zone` | constants |
| `ApprovalService.java:301-333` | `where` built from constant fragments; operation types bound as `:decidable`, `:executable`, `:visible` | constants |
| `AuditReviewService.java:58-97` | constant predicates; all values bound | constants |
| `StaffManagementService.java:100-121`, `CategoryService.java:239-260`, `InventoryQueryService.java:105-125,160-167`, `GoodsReceiptService.java:222-251`, `StockControlService.java:149,252-266`, `StockAdjustmentService.java:173`, `AllocationTransferService.java:147-149`, `ReservationService.java:234-236`, `NotificationAdminService.java:122-142,163-176`, `InquiryService.java:181-192`, `CancellationService.java:186-197`, `ReturnService.java:276-287`, `ReturnedGoodsService.java:260,381-390`, `DeliveryPartyService.java:66-68`, `OrderAdminService.java:172-181`, `CartService.java:241-245`, `FulfillmentStore.java:111-112`, `OrderLifecycleService.java:126-127` | constant predicates, `for update` suffixes, internal `extraSet` | constants |

`LIKE` inputs are escaped (`CategoryService.like`, used at `PublicCatalogService.java:182`).

**No finding.**

### 4.6 Unbounded Page Sizes — verified safe for paged lists

- Every offset page goes through `PageRequests.size` (maximum 100), either in the controller or at the top of the service (`NotificationAdminService.java:120-121`, `DeliveryPartyService.java:64-65`, `FulfillmentService.java:194-195`, `InquiryService.java:179-180`, `OrderService.java:62-63,102-103`, `OrderAdminService.java:166-167`, `CancellationService.java:184-185`, `ReturnService.java:274-275`, `ReturnedGoodsService.java:258-259`, `ReservationService.java:232-233`, `ReportService.java:72-73,86`).
- Cursor pages use the same limit (`AuditRecordController.java:47`, `InventoryController.java:81`).
- Public availability is limited to 50 SKUs (`InventoryQueryService.java:266-268`).
- Attribute filters are limited to 5 (`PublicCatalogService.java:205-207`).
- CSV exports are refused above `APP_REPORTING_EXPORT_MAX_ROWS` (`ReportService.java:108`).
- Settings history is limited to 50 (`SettingsService.java:145`; at most 200 in `AuditReviewService.java:123`).

Some list endpoints are not paged: roles, permissions, approval policies, the category tree, service areas, pickup locations, settings, inventory locations, order and fulfillment histories, alerts, and expected returned goods. All are configuration-sized or per-order except F-06.

### 4.7 Findings

| ID | Severity | Finding | Evidence | Recommendation |
|---|---|---|---|---|
| F-01 | Low | `GET /api/v1/public/storefront-settings` is sent with `Cache-Control: public, max-age=300`. The CSRF filter materialises the token on every request, so a response to a request without a cookie can carry `Set-Cookie: XSRF-TOKEN`. A shared cache or CDN could store it and hand the same token to other visitors. The public catalog deliberately uses `private` for this reason. CSRF exploitation is not practical, because the double-submit header cannot be sent cross-origin (no CORS, `OriginCheckFilter`). | `configuration/internal/SettingsController.java:61-65`; `shared/security/CsrfCookieFilter.java` (token loaded on every request); contrast `catalog/internal/PublicCatalogController.java:21-22` | Use `cachePrivate()`, or skip CSRF cookie issuance on this path. Add a check to `SecurityBoundaryIT.publicCatalogIsCachedOnlyPrivately` |
| F-02 | Low | (Same as SR-06 in the findings closure matrix; open, deployment dependency.) `GET /api/v1/internal/media/{id}/original` is permitAll inside the application. It is protected only by load-balancer routing. Originals are stored as uploaded: the inspector decodes them but does not re-encode, and only the optimizer strips metadata. If routing is misconfigured, EXIF data such as location or device details of published images becomes public. Scope is limited to images of published products. | `shared/security/SecurityConfiguration.java:141`; `catalog/internal/MediaController.java:59-63`; `catalog/internal/MediaService.java:258-270` | Add an operational-readiness check of the LB rule. Consider a shared-secret header or a separate management port, and strip metadata at upload |
| F-03 | Low | Two staff mutations re-read the result with a stricter or different permission after the change has committed. A caller who holds the action permission but not `ORDER_VIEW` gets 403 although the change was applied: an offline payment is recorded, or a pickup-code flag is cleared. The audit trail and the change are correct; the response misleads the user. The reference role `ORDER_MANAGER` holds both permissions; custom roles may not. | `ordering/internal/AdminOrderController.java:72-73` (`recordPayment` [PAYMENT_RECORD] then `staffOrder` [ORDER_VIEW, `OrderService.java:157`]); `fulfillment/internal/FulfillmentController.java:201-202` (`clearFlag` [ORDER_MANAGE] then `get` [ORDER_VIEW, `FulfillmentService.java:249`]) | Return the view from inside the authorized operation, or document `ORDER_VIEW` as a prerequisite and enforce it in role editing |
| F-04 | Info | `CurrentPrincipal.staff()` is described as "the fully signed-in staff member" but does not check `AuthStage.FULL`. Operations that rely only on identity (`ReportService.alerts`, approval list/get/withdraw) are protected solely by the URL rule `anyRequest().hasAuthority(STAGE_FULL)`. Safe today. | `shared/security/CurrentPrincipal.java:29-36`; `reporting/internal/ReportService.java:90-93`; `approval/internal/ApprovalService.java:257-263,290-342`; `SecurityConfiguration.java:79` | Defense in depth: filter on `stage() == FULL` in `staff()` |
| F-05 | Info | Some idempotency scopes are the resource rather than the caller, which deviates from API §3.7. A second staff member replaying the same key and identical body receives the first outcome. No privilege gain: both callers need the same permission. | `OrderAdminService.java:94`, `CancellationService.java:280`, `ReturnService.java:353`, `ReturnedGoodsService.java:132` | Document in the specification, or append the actor to the scope |
| F-06 | Info | `GET /admin/returned-goods/expected` is unpaged and makes per-item queries: an order summary and received counts for each pending cancellation or return. Response size and latency grow with open work. Permission `INVENTORY_VIEW` is correctly enforced. | `aftersales/internal/ReturnedGoodsService.java:290-310` | Page it, or cap it, before volumes grow |
| F-07 | Info | An order exception may be assigned to any existing staff member, including disabled accounts and accounts without order permissions. The check is only that the staff member exists by name. Inquiries, by contrast, check that the assignee is active and holds `SUPPORT_HANDLE`. Assignment grants no access. | `ordering/internal/OrderAdminService.java:202-203` vs `support/internal/InquiryService.java:283-287` | Require an active assignee holding `ORDER_MANAGE` |
| F-08 | Info | The pickup verification token is bound to the staff member, not to the staff session as §5.7 states. A token verified in one session of the same person can be used in another session within its expiry. | `fulfillment/internal/PickupService.java:250` | Accept and update §5.7, or bind the token to the session identifier |

No critical, high or medium findings.

The Task 20A security review found and fixed the account-takeover paths of A19, A21 and A23 for accounts with sensitive permissions (SR-01, high) and the approver check of A28 and A29 (SR-02); see [BACKEND_FINDINGS_CLOSURE_MATRIX.md](BACKEND_FINDINGS_CLOSURE_MATRIX.md) Section 3.10. This audit (version 1.0) had not identified them, because it checked permissions and object scoping, not whether an operation needed independent approval.

### 4.8 Items Not Verified

- Version 1.0 did not exercise runtime behaviour. The Task 20A HTTP acceptance run later did (124/124 checks, including BOLA, CSRF, Origin, mass assignment, page bounds, sort allowlists, path traversal, malformed JSON, 413, enumeration and throttling).
- Load-balancer routing of `/api/v1/internal/**` and `/actuator/**` is an operational control outside the repository.
- The comma-separated multi-value filters promised in API §3.5 were not checked endpoint by endpoint.

## 5. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-08 | Initial backend API inventory (187 endpoints), comparison with API-001 v1.6, OpenAPI and documentation-CSP review, and authorization audit for Task 20A. Draft — Pending Project Owner Review. |
| 1.1 | 2026-12-08 | Task 20A changes: A19, A21 and A23 answer 202 with an approval request for accounts holding sensitive permissions (SR-01); A28 and A29 approver rules, `setupToken` and `no-store` (SR-01, SR-02); StaffController line numbers refreshed. Section 1.3 corrected (which endpoints send `Idempotent-Replayed`); Section 1.5 lists every 503 `TRY_AGAIN` cause, including password-hashing saturation (SR-04), and the problem `type` prefix. D-1 to D-3 marked corrected in API-001 v1.7. Endpoint count unchanged (187). Draft — Pending Project Owner Review. |
| 1.2 | 2026-12-08 | AWS-01: A29 409 `BLOCKED_BY_RESERVATIONS` carries `affectedOrders` and records INVENTORY order exceptions; `ExceptionView.stockAdjustmentId` (A96 to A98); media endpoints may answer 503 `STORAGE_UNAVAILABLE`. No endpoint added or removed. |
