# Backend Role and Permission Matrix

## Document Control

| Field | Value |
|---|---|
| Document ID | DEV-RPM |
| Title | Backend Role and Permission Matrix (Task 20A) |
| Version | 1.0 |
| Status | Draft — Pending Project Owner Review |
| Date | 2026-12-08 |
| Source baseline | Commit `1650636` on `main` (Task 19A) plus the uncommitted Task 20A working tree |
| Sources | `backend/src/main/java/app/commerce/shared/security/Permission.java` (catalogue, groups, sensitive flag); `@PreAuthorize` and `CurrentPrincipal.require/has` in `backend/src/main/java`; `RoleService.NOT_YET_ASSIGNABLE`; `approval_policy` rows (migrations `V202612071020`, `V202612081020`); seeded role-permission rows read from the database (unchanged by Task 20A); [SECURITY_ARCHITECTURE.md](../04-system-architecture/SECURITY_ARCHITECTURE.md) Sections 6, 7, 15 to 15F; [TASK_15A](TASK_15A_BACKEND_IMPLEMENTATION_REPORT.md) to [TASK_19A](TASK_19A_BACKEND_IMPLEMENTATION_REPORT.md) reports; [BACKEND_FINDINGS_CLOSURE_MATRIX.md](BACKEND_FINDINGS_CLOSURE_MATRIX.md) |
| Related documents | [API Specification](../07-api/API_SPECIFICATION.md), [Backend API Inventory](BACKEND_API_INVENTORY.md) |
| Approval | Not approved. This document records the implemented state. It makes no business decision. Section 9 lists proposed corrections; none of them is applied. |

## 1. Purpose and Reading Guide

This matrix shows, for each of the 39 permissions in the fixed catalogue:

- which of the six seeded reference roles hold it;
- whether it is sensitive (triggers the staff second factor);
- whether it can be assigned through the role workflow after Task 20A, and if not, which decision blocks it;
- where the backend enforces it;
- whether any endpoint uses it at all.

Customer and guest access is not permission-based. It is described in Section 6.

Role abbreviations:

| Abbreviation | Seeded role code |
|---|---|
| BO | `BUSINESS_OWNER` |
| ADM | `ADMINISTRATOR` |
| OM | `ORDER_MANAGER` |
| IM | `INVENTORY_MANAGER` |
| CS | `CUSTOMER_SUPPORT` |
| ACC | `ACCOUNTANT` |

All administrative paths below start with `/api/v1/admin`. Every administrative request also needs a full staff session (password and, where required, second factor). Permission checks run in the application service (`@PreAuthorize`, often repeated by `CurrentPrincipal.require`), not only at the controller.

## 2. Role-Permission Matrix (as seeded; unchanged by Task 20A)

"X" means the role holds the permission. "S" in the Sensitive column means the permission is sensitive in `Permission.java`.

| Permission | Group | Sensitive | BO | ADM | OM | IM | CS | ACC |
|---|---|---|---|---|---|---|---|---|
| `CATALOG_MANAGE` | PG-CAT | — | | X | | | | |
| `PRICE_CHANGE` | PG-PRC | S | | X | | | | |
| `INVENTORY_VIEW` | PG-INV | — | | | X | X | | |
| `INVENTORY_RECEIVE` | PG-INV | — | | | | X | | |
| `INVENTORY_COUNT` | PG-INV | — | | | | X | | |
| `INVENTORY_INSPECT` | PG-INV | — | | | | X | | |
| `ADJUSTMENT_REQUEST` | PG-ADJ | S | | | | X | | |
| `ADJUSTMENT_APPROVE` | PG-ADJ | S | X | | | | | |
| `ADJUSTMENT_EXECUTE` | PG-ADJ | S | | | | X | | |
| `SALES_HOLD_MANAGE` | PG-ADJ | S | | | | X | | |
| `TRANSFER_REQUEST` | PG-TRF | — | | | | X | | |
| `TRANSFER_RECORD` | PG-TRF | S | | | | X | | |
| `TRANSFER_APPROVE` | PG-TRF | S | | | | | | |
| `ORDER_VIEW` | PG-ORD | — | | | X | | X | |
| `ORDER_MANAGE` | PG-ORD | — | | | X | | | |
| `FULFILLMENT_MANAGE` | PG-FUL | — | | | X | | | |
| `PICKUP_HANDOVER` | PG-PUP | — | | | X | | | |
| `CANCELLATION_DECIDE` | PG-CAN | — | | | X | | | |
| `RETURN_DECIDE` | PG-RET | — | | | X | | | |
| `SUPPORT_HANDLE` | PG-SUP | — | | | | | X | |
| `CUSTOMER_VIEW` | PG-CUS | S | | X | | | X | |
| `CUSTOMER_EDIT` | PG-CUS | S | | X | | | X | |
| `STAFF_MANAGE` | PG-STF | S | | X | | | | |
| `ACCESS_APPROVE` | PG-ACC | S | X | | | | | |
| `OVERSIGHT_CONFIGURE` | PG-ACC | S | | | | | | |
| `SETTINGS_MANAGE` | PG-SET | — | | X | | | | |
| `REPORT_OPERATIONS` | PG-RPT | — | X | | X | X | | |
| `REPORT_PERFORMANCE` | PG-RPT | — | X | | | | | |
| `REPORT_SALES` | PG-RPT | S | X | | | | | X |
| `REPORT_EXPORT` | PG-RPT | S | X | | | | | |
| `AUDIT_VIEW` | PG-AUD | S | X | | | | | |
| `MIGRATION_IMPORT` | PG-MIG | S | | X | | X | | |
| `MIGRATION_APPROVE` | PG-MIG | S | X | | | | | |
| `PAYMENT_VIEW` | PG-PAY | S | | | | | | |
| `PAYMENT_RECORD` | PG-PAY | S | | | X | | | |
| `REFUND_REQUEST` | PG-REF | S | | | | | | |
| `REFUND_APPROVE` | PG-REF | S | | | | | | |
| `REFUND_EXECUTE` | PG-REF | S | | | | | | |
| `FINANCE_RECONCILE` | PG-FIN | S | | | | | | |

Totals: 39 permissions, 23 sensitive, 16 not sensitive. Seven permissions are held by no role: `TRANSFER_APPROVE`, `OVERSIGHT_CONFIGURE`, `PAYMENT_VIEW`, `REFUND_REQUEST`, `REFUND_APPROVE`, `REFUND_EXECUTE`, `FINANCE_RECONCILE`. No role received a new permission in Task 20A.

## 3. Assignability After Task 20A

A permission is assignable when it can be added to a role through `PUT /roles/{id}/permissions`. Adding a permission widens the role, so it becomes an `ACCESS_GRANT` approval request (Section 5). Removing a permission applies at once.

`RoleService.NOT_YET_ASSIGNABLE` now holds seven entries. The permission list (`GET /permissions`) shows each as not assignable, with its blocking decision (`StaffAdministrationIT.permissionsAwaitingABusinessDecisionAreShownAsNotAssignable`).

| Permission | Assignable after 20A | Blocking decision or note | Change in Task 20A |
|---|---|---|---|
| `TRANSFER_APPROVE` | No | Reserved: UBD-61 decided that transfers need no second approval (owner decision of 2026-12-08, Task 15A) | Kept locked; reason changed to "reserved" (owner decision of 2026-12-08, Task 20A) |
| `OVERSIGHT_CONFIGURE` | No | BA-A02 (oversight arrangement) | None |
| `PAYMENT_VIEW` | No | Payment decisions | None |
| `REFUND_REQUEST` | No | UBD-44 | None |
| `REFUND_APPROVE` | No | UBD-44 | None |
| `REFUND_EXECUTE` | No | UBD-44 | None |
| `FINANCE_RECONCILE` | No | UBD-46 | None |
| `RETURN_DECIDE` | Yes | — | Unlocked (owner decision of 2026-12-08, Task 20A; previously F-19A-01) |
| `SALES_HOLD_MANAGE` | Yes | — | Unlocked (owner decision of 2026-12-08, Task 20A; previously F-19A-01) |
| `PAYMENT_RECORD` | Yes | — | Unlocked (owner decision of 2026-12-08, Task 20A; previously F-20A-01) |
| All other 29 permissions | Yes | — | None |

Unlocking does not grant anything. A grant still needs a request by `STAFF_MANAGE`, an independent approval by `ACCESS_APPROVE`, and execution by `STAFF_MANAGE`.

## 4. Enforcement Points

"No endpoint" means no service method checks the permission. Holding it then gives no access, but a sensitive one still triggers the second factor.

| Permission | Where enforced (service; endpoints) | Notes |
|---|---|---|
| `CATALOG_MANAGE` | `ProductService`, `CategoryService`, `SkuService`, `MediaService`: all of `/products/**` (list, read, create, update, options, publication, withdrawal, archival), `/categories/**` (tree, search, read, create, update, delete), `POST /products/{id}/skus`, `PATCH /skus/{id}`, `POST /skus/{id}/code-corrections`, `/products/{id}/media`, `/media/{id}` (update, delete, staff preview `GET /media/{id}/content`); `GET /skus/{id}/price-changes` (or `PRICE_CHANGE`) | |
| `PRICE_CHANGE` | `SkuService`: `POST /skus/{id}/price-changes`; `GET /skus/{id}/price-changes` (or `CATALOG_MANAGE`); also required when a SKU is created with a price (`CurrentPrincipal.require`) | |
| `INVENTORY_VIEW` | `InventoryQueryService`, `ReservationService`, `GoodsReceiptService`, `StockAdjustmentService`, `StockControlService`, `AllocationTransferService`, `ReturnedGoodsService`, `InventoryLocations`: `GET /inventory`, `/inventory/{skuId}`, `/movements`, `/reservations`, `/inventory/ledger-check`, `GET /goods-receipts/**`, `GET /stock-adjustments/**`, `GET /stock-counts/**`, `GET /sales-holds`, `GET /allocation-transfers`, `GET /returned-goods/**` (including `/expected`), `GET /inventory-locations` (or `SETTINGS_MANAGE`); alerts `OUT_OF_STOCK`, `LOW_STOCK` (or `REPORT_OPERATIONS`) | |
| `INVENTORY_RECEIVE` | `GoodsReceiptService`: `POST /goods-receipts`, `PUT /goods-receipts/{id}`, `POST /goods-receipts/{id}/confirmation` | |
| `INVENTORY_COUNT` | `StockControlService`: `POST /stock-counts`, `POST /stock-counts/{id}/resolution` | |
| `INVENTORY_INSPECT` | `ReturnService`, `ReturnedGoodsService`: `POST /returns/{id}/goods-receipt`, `POST /returned-goods`, `POST /returned-goods/{id}/inspection`; alert `RETURNED_GOODS_AWAITING_INSPECTION` | |
| `ADJUSTMENT_REQUEST` | `StockAdjustmentService`: `POST /stock-adjustments` (creates a `STOCK_ADJUSTMENT` approval request) | |
| `ADJUSTMENT_APPROVE` | `approval_policy` STOCK_ADJUSTMENT: `POST /approvals/{id}/decision`; alert `APPROVALS_PENDING` | No `@PreAuthorize`; checked by `ApprovalService.decide` against the policy |
| `ADJUSTMENT_EXECUTE` | `approval_policy` STOCK_ADJUSTMENT: `POST /approvals/{id}/execution` | Used only through the approval policy |
| `SALES_HOLD_MANAGE` | `StockControlService`: `POST /sales-holds`, `POST /sales-holds/{id}/lift` | |
| `TRANSFER_REQUEST` | `AllocationTransferService`: `POST /allocation-transfers` (or `TRANSFER_RECORD`) | |
| `TRANSFER_RECORD` | `AllocationTransferService`: `POST /allocation-transfers` (or `TRANSFER_REQUEST`) | Also the `execute_permission` of the ALLOCATION_TRANSFER policy row, which has `requires_approval = false` |
| `TRANSFER_APPROVE` | No endpoint. Appears only in the `APPROVALS_PENDING` alert condition and as `approve_permission` of the ALLOCATION_TRANSFER policy row (`requires_approval = false`) | Reserved (Section 3) |
| `ORDER_VIEW` | `OrderService`, `OrderAdminService`, `FulfillmentService`, `CancellationService`, `ReturnService`, `AftersalesQueryService`: `GET /orders`, `/orders/{reference}`, `/history`, `GET /order-exceptions`, `GET /fulfillments/**` (list, detail, history), `GET /cancellation-requests/**`, `GET /returns/**`, `GET /orders/{reference}/after-sales`; alerts `ORDERS_AWAITING_CONFIRMATION`, `ORDER_EXCEPTIONS_OPEN` | |
| `ORDER_MANAGE` | `OrderService`, `OrderAdminService`, `PickupService`: `POST /orders/{reference}/confirmation`, `POST /order-exceptions`, `POST /order-exceptions/{id}/resolution`, `POST /pickups/{id}/code-flag-clearance` | |
| `FULFILLMENT_MANAGE` | `FulfillmentService`, `DeliveryPartyService`: `POST /fulfillments`, `/preparation-start`, `PUT /lines/{orderLineId}`, `/preparation`, `/assignment`, `/dispatch`, `/delivery-outcome`, `/reschedule`, `/ready`, `POST /pickups/{id}/reminders`, `POST /pickups/{id}/reviews`, all of `/delivery-parties/**` (including reads and the party report); alerts `FAILED_DELIVERIES_AWAITING_REVIEW`, `PICKUPS_UNCOLLECTED` | |
| `PICKUP_HANDOVER` | `PickupService`: `POST /pickups/code-verifications`, `POST /pickups/{id}/collection` | |
| `CANCELLATION_DECIDE` | `CancellationService`: `POST /cancellation-requests/{id}/decision`, `POST /orders/{reference}/cancellation`; alert `CANCELLATION_REQUESTS_PENDING` | |
| `RETURN_DECIDE` | `ReturnService`: `POST /returns/{id}/decision`; alert `RETURN_REQUESTS_PENDING` | |
| `SUPPORT_HANDLE` | `CancellationService`, `ReturnService`, `InquiryService`, `NotificationAdminService`: `POST /orders/{reference}/cancellation-requests`, `POST /orders/{reference}/return-requests` (on a customer's behalf), `/inquiries/**` (list, read, notes, update), `/notifications/**` (log, detail, statistics, resend); alerts `INQUIRIES_OPEN`, `NOTIFICATIONS_FAILED` | |
| `CUSTOMER_VIEW` | No endpoint | FR-ADM-004 staff customer administration owner-deferred (2026-12-08, Task 20A) |
| `CUSTOMER_EDIT` | No endpoint | As `CUSTOMER_VIEW` |
| `STAFF_MANAGE` | `StaffManagementService`, `RoleService`: all of `/staff/**` (list, read, create, update, deactivation, reactivation, session revocations, credential setups, role-change requests, second-factor reset requests), `POST /roles`, `PUT /roles/{id}/permissions`; `GET /roles`, `/roles/{id}`, `/permissions`, `/approval-policies` (or `ACCESS_APPROVE`); `approval_policy` ACCESS_GRANT and STAFF_MFA_RESET: `POST /approvals/{id}/execution` | Essential permission (last active holder protected) |
| `ACCESS_APPROVE` | `approval_policy` ACCESS_GRANT and STAFF_MFA_RESET: `POST /approvals/{id}/decision`; `GET /roles`, `/roles/{id}`, `/permissions`, `/approval-policies` (or `STAFF_MANAGE`); alert `APPROVALS_PENDING` | Essential permission (last active holder protected) |
| `OVERSIGHT_CONFIGURE` | No endpoint | BA-A02 |
| `SETTINGS_MANAGE` | `SettingsService`, `FulfillmentSettingsService`, `InventoryLocations`: `/settings/**` (list, read, update, history), `/service-areas/**`, `/pickup-locations/**`, `POST /inventory-locations`, `GET /inventory-locations` (or `INVENTORY_VIEW`) | Reads are also restricted to this permission |
| `REPORT_OPERATIONS` | `ReportService`: `GET /reports/overview`, `GET /reports/operations/{code}` for every code except `CUSTOMERS`; alerts `OUT_OF_STOCK`, `LOW_STOCK` (or `INVENTORY_VIEW`) | The overview needs this permission, so the Accountant role has no overview |
| `REPORT_PERFORMANCE` | `ReportService`: `GET /reports/performance`, `GET /reports/operations/CUSTOMERS`; customer figures in the overview | |
| `REPORT_SALES` | `ReportService`: `GET /reports/sales`; payment figures in the overview; product line values in operational reports | |
| `REPORT_EXPORT` | `ReportService.export`: `GET /reports/operations/{code}/export`, `/reports/performance/export`, `/reports/sales/export`, each also requiring the report's own permission | Every export audited (`REPORT_EXPORTED`) |
| `AUDIT_VIEW` | `AuditReviewService`: `GET /audit-records`, `GET /audit-records/{id}`; alert `SCHEDULED_JOBS_FAILING` | A reviewer does not see records of their own actions |
| `MIGRATION_IMPORT` | No endpoint | FR-MIG-001 to FR-MIG-008 not built (open, not an owner deferral) |
| `MIGRATION_APPROVE` | No endpoint | As `MIGRATION_IMPORT`; no IMPORT_APPLY policy row exists |
| `PAYMENT_VIEW` | No endpoint | Not assignable |
| `PAYMENT_RECORD` | `OrderAdminService`: `POST /orders/{reference}/offline-payments` | |
| `REFUND_REQUEST`, `REFUND_APPROVE`, `REFUND_EXECUTE` | No endpoint | UBD-44; no REFUND policy row exists |
| `FINANCE_RECONCILE` | No endpoint | UBD-46 |

Endpoints that need only a full staff session, without a specific permission:

- `GET /alerts` (each alert shown only with the permission named above);
- `GET /approvals`, `GET /approvals/{id}` (visible when the viewer requested it or holds the policy's approve or execute permission), `POST /approvals/{id}/withdrawal` (requester);
- `/me` and `/me/**` (own profile, second-factor enrolment, recovery codes, password);
- authentication endpoints under `/auth/**`.

## 5. Approval Policies and Separation of Duties

### 5.1 Policies in the Database

| Operation type | Requires approval | Approve permission | Execute permission | Distinct executor required | Holders (seeded) |
|---|---|---|---|---|---|
| ACCESS_GRANT | Yes | `ACCESS_APPROVE` | `STAFF_MANAGE` | No | Approve: BO. Execute: ADM |
| STAFF_MFA_RESET | Yes | `ACCESS_APPROVE` | `STAFF_MANAGE` | No | Approve: BO. Execute: ADM |
| STOCK_ADJUSTMENT | Yes | `ADJUSTMENT_APPROVE` | `ADJUSTMENT_EXECUTE` | No | Approve: BO. Request and execute: IM |
| ALLOCATION_TRANSFER | No (UBD-61) | `TRANSFER_APPROVE` | `TRANSFER_RECORD` | No | Not used: transfers are recorded directly |

The design policies APPROVAL_POLICY_CHANGE, IMPORT_APPLY and REFUND ([SECURITY_ARCHITECTURE.md](../04-system-architecture/SECURITY_ARCHITECTURE.md) Section 7) have no row and no endpoint.

### 5.2 What Goes Through ACCESS_GRANT

| Operation | Endpoint | Path | Introduced |
|---|---|---|---|
| Grant a role to a staff member | `POST /staff/{id}/role-change-requests` | Approval (202); removals apply at once (200) | Milestone 1 |
| Widen a role's permissions | `PUT /roles/{id}/permissions` | Approval; removals apply at once | Milestone 1 |
| Issue a credential setup link for an account holding any sensitive permission | `POST /staff/{id}/credential-setups` | Approval (202), proposal kind `STAFF_CREDENTIAL_SETUP` | Task 20A (SR-01) |
| Change the sign-in email of an account holding any sensitive permission | `PATCH /staff/{id}` | Approval (202), proposal kind `STAFF_EMAIL_CHANGE`; a name change in the same request applies at once | Task 20A (SR-01) |
| Reactivate an account holding any sensitive permission | `POST /staff/{id}/reactivation` | Approval (202), proposal kind `STAFF_REACTIVATION` | Task 20A (SR-01) |

Accounts without any sensitive permission keep the direct path: setup link 201, email change and reactivation 200. Second-factor resets use STAFF_MFA_RESET (`POST /staff/{id}/second-factor-reset-requests`, 202).

### 5.3 Separation Rules (enforced in `ApprovalService`, executors and database constraints)

1. The requester cannot approve (`SELF_APPROVAL_NOT_ALLOWED`).
2. The approver cannot execute (`APPROVER_CANNOT_EXECUTE`).
3. Where the policy sets a distinct executor, the requester cannot execute (`REQUESTER_CANNOT_EXECUTE`). No seeded policy sets it.
4. Nobody decides or executes a request whose subject is their own staff account (`SELF_APPROVAL_NOT_ALLOWED`).
5. **Task 20A, SR-02:** nobody approves the widening of a role they hold (403 `SELF_APPROVAL_NOT_ALLOWED`, checked through the new SPI default method `ApprovedOperationExecutor.checkApprover` before the decision is stored). If the approver gained the role after deciding, execution is refused (409). Nobody requests or executes the widening of a role they hold (unchanged).
6. **Task 20A, SR-01:** account-change proposals are bound to the staff account's version; any later change to the account makes them stale (409 `APPROVAL_STALE`). The setup link is returned once, in the execution result key `setupToken`, is redacted in the audit record, and the execution response is `Cache-Control: no-store`.
7. The proposal is stored with a SHA-256 hash of its canonical JSON and re-checked at execution (`PROPOSAL_INTEGRITY_FAILED`).
8. Nobody changes their own roles or permissions.
9. The last active holder of an essential permission (`ACCESS_APPROVE`, `STAFF_MANAGE`) cannot lose it (`LAST_PRIVILEGED_ACCESS`).
10. There is no emergency bypass. The oversight arrangement (BA-A02, `OVERSIGHT_CONFIGURE`) is not built.

Tests: `ApprovalIT.sensitiveAccountTakeoverPathsNeedIndependentApproval` (SR-01), `ApprovalIT.nobodyApprovesTheWideningOfARoleTheyHold` (SR-02).

## 6. Customer and Guest Access

Customers and guests hold no permission. Access is decided by the store security chain (`SecurityConfiguration.storeSecurity`) and by ownership in the query. Every other `/api/v1/store/**` path is denied.

| Area | Endpoints | Guest (no session) | Signed-in customer |
|---|---|---|---|
| Public catalog | `GET /api/v1/public/categories`, `/products`, `/products/{slug}`, `/availability`, `/storefront-settings` | Yes | Yes |
| Session and authentication | `GET /store/session`; `POST /store/auth/registrations`, `/auth/sessions`, `/auth/recovery-requests`, `/auth/recovery-completions` | Yes (throttled) | Yes |
| Sign-out | `DELETE /store/auth/sessions/current` | No | Own session |
| Cart | `/store/cart`, `/store/cart/**` | Own cart, found by the `__Host-sf_cart` cookie token | Own cart, found by the session |
| Checkout | `GET /store/checkout/options`, `POST /store/checkout/quotes`, `POST /store/orders` | Yes, delivery only (owner decision of 2026-12-08, Task 17A: guest pickup off until UBD-25) | Yes, delivery or pickup |
| Account and addresses | `/store/account`, `/store/account/password`, `/store/account/addresses/**` | No | Own only |
| Orders | `GET /store/orders`, `/orders/{reference}`, `/history`, `/pickup-code`, `/after-sales` | No (no guest order tracking: UBD-16, EP-GST open) | Own only; another customer's order answers 404 |
| Cancellation and return requests | `POST /store/orders/{reference}/cancellation-requests`, `/return-requests` | No (UBD-25) | Own orders only |
| Contact form | `POST /store/inquiries` | Yes (idempotency key required, throttled) | Yes |

Object-level access was tested: another customer's orders, addresses and returns answer 404 (Task 20A HTTP acceptance, BOLA checks). Not built: account closure (FR-ACC-013) and in-app notifications (FR-NOT-007), both owner-deferred on 2026-12-08 (Task 20A).

## 7. Second-Factor Rule

- Staff holding any sensitive permission must use TOTP. The policy `APP_STAFF_SECOND_FACTOR` (`SENSITIVE_PERMISSIONS` or `ALL_STAFF`) must be set explicitly in production; the production start-up check refuses to start without it.
- Mandatory second factor (NFR-SEC-008) is a proposed target, not an approved policy ([SECURITY_ARCHITECTURE.md](../04-system-architecture/SECURITY_ARCHITECTURE.md) Section 3.6).
- With the seeded roles, **every role holds at least one sensitive permission**, so every holder must enrol:

| Role | Sensitive permissions held |
|---|---|
| BO | `ADJUSTMENT_APPROVE`, `ACCESS_APPROVE`, `REPORT_SALES`, `REPORT_EXPORT`, `AUDIT_VIEW`, `MIGRATION_APPROVE` |
| ADM | `PRICE_CHANGE`, `CUSTOMER_VIEW`, `CUSTOMER_EDIT`, `STAFF_MANAGE`, `MIGRATION_IMPORT` |
| OM | `PAYMENT_RECORD` |
| IM | `ADJUSTMENT_REQUEST`, `ADJUSTMENT_EXECUTE`, `SALES_HOLD_MANAGE`, `TRANSFER_RECORD`, `MIGRATION_IMPORT` |
| CS | `CUSTOMER_VIEW`, `CUSTOMER_EDIT` (both without an endpoint, Section 9 P-03) |
| ACC | `REPORT_SALES` |

- Non-sensitive permissions: `CATALOG_MANAGE`, `INVENTORY_VIEW`, `INVENTORY_RECEIVE`, `INVENTORY_COUNT`, `INVENTORY_INSPECT`, `TRANSFER_REQUEST`, `ORDER_VIEW`, `ORDER_MANAGE`, `FULFILLMENT_MANAGE`, `PICKUP_HANDOVER`, `CANCELLATION_DECIDE`, `RETURN_DECIDE`, `SUPPORT_HANDLE`, `SETTINGS_MANAGE`, `REPORT_OPERATIONS`, `REPORT_PERFORMANCE`.
- Task 20A (SR-01): the sensitive flag also decides whether a setup link, sign-in email change or reactivation needs independent approval (Section 5.2).

## 8. Decision Provenance

"Owner decision" means an answer the project owner gave in a recorded task checkpoint. "Design default" means the BA-003 proposed initial mapping carried into [SECURITY_ARCHITECTURE.md](../04-system-architecture/SECURITY_ARCHITECTURE.md) Section 6.2 and seeded in Milestone 1; it is not owner-approved. "Open" means no decision exists.

### 8.1 Owner Decisions

| Item | Decision | Date, task | Source |
|---|---|---|---|
| `SALES_HOLD_MANAGE` to IM | BA-A05 approved; granted to the Inventory Manager role | 2026-12-08, Task 15A | TASK_15A report |
| ALLOCATION_TRANSFER | UBD-61: no second-person approval; staff with `TRANSFER_REQUEST` or `TRANSFER_RECORD` record transfers directly | 2026-12-08, Task 15A | TASK_15A report |
| `PAYMENT_RECORD` to OM | UBD-19 minimal: record once that the full amount was collected | 2026-12-08, Task 17A | TASK_17A report |
| `RETURN_DECIDE` to OM only | Receiving and inspection stay with `INVENTORY_INSPECT` | 2026-12-08, Task 18A | TASK_18A report |
| `REPORT_SALES` to BO and ACC | Operational, non-accounting sales figures only (UBD-59 remains open) | 2026-12-08, Task 19A | TASK_19A Section 4 |
| `REPORT_EXPORT` | New sensitive permission, Business Owner only, always with the report's own permission; every export audited | 2026-12-08, Task 19A | TASK_19A Section 4 |
| Report code placement | Products, categories, support under `REPORT_OPERATIONS`; customer aggregates under `REPORT_PERFORMANCE` | 2026-12-08, Task 19A | TASK_19A Section 4 |
| SR-01 | Setup link, sign-in email change and reactivation of accounts holding sensitive permissions need ACCESS_GRANT approval | 2026-12-08, Task 20A | Task 20A owner questions |
| Assignability | `RETURN_DECIDE`, `SALES_HOLD_MANAGE`, `PAYMENT_RECORD` assignable through the approved role workflow; `TRANSFER_APPROVE` reserved; no automatic grants | 2026-12-08, Task 20A | Task 20A owner questions |
| Deferrals | FR-ACC-013 account closure, FR-ADM-004 staff customer administration, FR-NOT-007 in-app notifications | 2026-12-08, Task 20A | Task 20A owner questions |

### 8.2 Design Defaults (not owner-approved)

- All other seeded grants: the BA-003 proposed mapping of Section 6.2. This includes `REPORT_OPERATIONS` for BO, OM and IM and `REPORT_PERFORMANCE` for BO; the owner decided the report code placement, not these holders.
- `ADJUSTMENT_APPROVE` on BO: the design's mandatory independent approval. UBD-45 (adjustment approver) was not separately asked (Milestone 2 checkpoint).
- `ACCESS_APPROVE` and `AUDIT_VIEW` on BO: Section 6.2 proposes "Business Owner or appointee" (UBD-43) and "Business Owner or appointed reviewer".
- `MIGRATION_IMPORT` on ADM and IM, `MIGRATION_APPROVE` on BO: proposed mapping; the module is not built.
- `CUSTOMER_VIEW` and `CUSTOMER_EDIT` on ADM and CS: proposed mapping; no endpoint.
- Approval policy rows for ACCESS_GRANT, STAFF_MFA_RESET and STOCK_ADJUSTMENT: design (ADR-012, Section 7).
- The sensitive flags: design (Section 6.2). Mandatory second factor: proposed NFR-SEC-008.
- Engineering values of Task 20A (concurrent hash limit, ACCESS_DENIED audit cap): engineering values, not owner decisions.

### 8.3 Open

UBD-27, UBD-43 and UBD-47 (roles); UBD-45 (adjustment approver); F-16A-05 (Business Owner and Administrator order access); UBD-44 (refunds); UBD-46 (reconciliation); BA-A02 (oversight); payment decisions (`PAYMENT_VIEW`); UBD-16 and UBD-25 (guest order access, production email); whether the Order Manager sees sales figures (TASK_19A Section 22).

## 9. Proposed Corrections Requiring Owner Approval (not applied)

None of these is implemented. Each needs an owner decision; afterwards, a grant still goes through ACCESS_GRANT.

| ID | Finding | Proposal for the owner to decide | Effect if accepted |
|---|---|---|---|
| P-01 | F-16A-05: BO and ADM have no `ORDER_VIEW` or other order permission. In the Task 20A load test, 7,970 of 23,915 staff dashboard requests answered 403 for this reason | Either grant `ORDER_VIEW` (not sensitive, read only) to BO, or confirm that the owner sees orders only through reports or an assigned order role | Business Owner could open order, fulfillment and after-sales screens |
| P-02 | UBD-45: `ADJUSTMENT_APPROVE` sits on BO by design default; never confirmed | Confirm BO as adjustment approver, or name another approver role | Confirms or moves stock adjustment approval |
| P-03 | `CUSTOMER_VIEW` and `CUSTOMER_EDIT` are held by ADM and CS but used by no endpoint until FR-ADM-004 (owner-deferred). Both are sensitive, so they alone force CS holders to enrol the second factor | Either keep them for FR-ADM-004, or remove them from CS (and ADM) until FR-ADM-004 is built | If removed, CS holds no sensitive permission and needs no second factor under `SENSITIVE_PERMISSIONS` |
| P-04 | `MIGRATION_IMPORT` (ADM, IM) and `MIGRATION_APPROVE` (BO) have no endpoint (FR-MIG not built); two roles hold the import permission | Decide the import holder when FR-MIG is scheduled | Least privilege for migration |
| P-05 | ACC holds only `REPORT_SALES`: no overview (needs `REPORT_OPERATIONS`), no `PAYMENT_VIEW` (not assignable) | Decide whether the Accountant should see the overview, and the payment-view policy | Accountant dashboard content |
| P-06 | No Store Staff role, although `PICKUP_HANDOVER` and `TRANSFER_REQUEST` were intended for store staff (UBD-47); only OM holds `PICKUP_HANDOVER` | Decide whether to add a Store Staff reference role | Pickup handover by store staff |
| P-07 | `TRANSFER_APPROVE` is reserved but still named in the `APPROVALS_PENDING` alert condition and in the ALLOCATION_TRANSFER policy row | Retire it fully (remove from the alert condition and the catalogue) or keep it reserved | Cleanup only; no access change today |
| P-08 | `ACCESS_APPROVE` and `AUDIT_VIEW` are on BO only (UBD-43 appointee open) | Decide whether an appointee may hold them | With one BO, every access change waits for that person |
| P-09 | Whether OM should see sales figures (TASK_19A Section 22) | Decide | `REPORT_SALES` for OM |

## 10. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-08 | Created for Task 20A: role-permission matrix, assignability after the Task 20A owner decision, enforcement points, approval policies and separation (SR-01, SR-02), customer and guest access, second-factor rule, decision provenance, proposed corrections (not applied). Not approved. |
