# Task 18A Backend Implementation Report — Cancellation, Returns, Product Reviews, and Customer Support

## Document Control

| Field | Value |
|---|---|
| Document | Task 18A backend implementation report |
| Version | 1.0 |
| Date | 2026-12-08 |
| Baseline | Commit `2be56bf` on `main` (Task 17A) |
| Status | Implemented and verified locally; **not committed**; not approved |
| Scope | Backend only. No frontend, payment gateway, refund, CI/CD, or AWS work |

## 1. Summary

Task 18A adds two backend modules and extends three:

| Area | Delivered |
|---|---|
| Cancellation | Customer requests that change nothing until staff decide; staff decision with revalidation; staff cancellation from three approved sources; one atomic execution that cancels the fulfillment, releases reservations once, sets the payment to NOT_REQUIRED, cancels the order, and writes history, audit and an outbox message |
| Failed delivery | Cancellation of a failed delivery leaves stock untouched (goods are still with the delivery party); goods are recovered in one or more receipts and restored only by inspection |
| Returns | Request (customer or support on their behalf), decision by the Order Manager, receipt by inventory staff, inspection that classifies every unit as sellable or damaged; never more than was supplied; no refund |
| Returned goods | One inspection queue for returns and recovered deliveries; expected-goods list; recovery status per order |
| Support | The approved contact form (public, throttled) and staff inquiry handling: notes, reply records, assignment, order link, closing with an outcome |
| Reviews | **Not implemented**: deferred by the owner (UBD-38, UBD-62) |
| Notifications | ORDER_CANCELLED message (km and en) queued only when an order is actually cancelled |
| Database | Migrations `V202612081300` to `V202612081330`; earlier migrations unchanged |
| API | 24 endpoints: 18 from the catalogue, 6 added (Section 5) |

## 2. Requirements Traceability

| Requirement | Implementation | Evidence |
|---|---|---|
| FR-RET-001 (customer requests cancellation) | EP-ORD-03; EP-CAN-04 on the customer's behalf | `aCustomerRequestChanges…`, `afterSalesOperationsNeedTheirPermissions` |
| FR-RET-002 (request changes nothing) | Request inserted only; no order, fulfillment, reservation or payment change | `aCustomerRequestChanges…` |
| FR-RET-003 (no cancellation after handover) | Eligibility check; 409 `ORDER_HANDED_OVER` with `returnRoute: true` | `aRequestAfterDispatch…` |
| FR-RET-004 (staff decide with reason) | EP-CAN-01, EP-CAN-02; reason required | `aCustomerRequestChanges…`, `aRejectedRequest…` |
| FR-RET-005 (execution releases reservations) | `CancellationService.execute` through `InventoryReservations.release` | `aCustomerRequestChanges…`, `twoApprovals…ReleaseOnce` |
| FR-RET-006 (no fake refund) | Paid orders refused (owner decision); unpaid payment becomes NOT_REQUIRED | `aPaidOrderIsNotCancelled…` |
| FR-RET-007 (return request) | EP-ORD-04; EP-RET-02 on the customer's behalf | `aReturnIsRequested…`, `returnsAreOnlyFor…` |
| FR-RET-008 (return decision) | EP-RET-03, RETURN_DECIDE (Order Manager) | `aReturnIsRequested…` |
| FR-RET-009 (receive returned goods) | EP-RET-04 into `returned_pending` | `aReturnIsRequested…` |
| FR-RET-010 (inspect and classify) | EP-RET-07; every unit sellable or damaged | `aCancelledFailedDelivery…`, `twoInspections…` |
| FR-RET-011 (restore only after inspection) | `ReturnedStock.classify`; idempotent movements | `aReturnIsRequested…`, `aCancelledFailedDelivery…` |
| FR-RET-012 (customer sees status) | `GET /store/orders/{ref}/after-sales` | `aReturnIsRequested…` |
| FR-DLV-008, AC-DLV-006 (failed delivery) | Source FAILED_DELIVERY; effect AWAITING_GOODS_RETURN; no automatic restore | `aCancelledFailedDelivery…` |
| FR-DLV-010 (recovered package) | EP-RET-05; partial receipts; RETURNED_TO_BUSINESS | `aCancelledFailedDelivery…`, `goodsAreReceivedOnly…` |
| FR-PUP-012 (uncollected pickup) | Source UNCOLLECTED_PICKUP; review CANCEL_ORDER; RETURNED_TO_STOCK | `anUncollectedPickup…` |
| FR-PUP (code invalidation) | Pickup code invalidated on cancellation | `cancellingAReadyPickupOrder…` |
| FR-INV-014 (inspection queue) | EP-RET-06 and the expected-goods list | `aCancelledFailedDelivery…` |
| FR-NOT-003 (cancellation message) | ORDER_CANCELLED with the staff reason | `aCustomerIsToldOnce…`, `CancellationTemplateTest` |
| FR-SPT-001 (contact form) | EP-SPT-01, public, throttled, idempotent | `SupportIT` |
| FR-SPT-002 (contact channels) | Already served by `/api/v1/public/storefront-settings` | Task 15A |
| FR-SPT-003 (inquiry handling) | EP-SPT-02 to EP-SPT-05 | `SupportIT` |
| FR-RVW (reviews) | Not implemented: deferred (UBD-38, UBD-62) | Section 13 |

## 3. Database Migrations

| Migration | Content |
|---|---|
| `V202612081300__aftersales_create_cancellation_and_return_tables.sql` | `cancellation_request`, `return_request`, `return_line`, `returned_goods_item` with state, decision and inspection checks; partial unique indexes: one open and one approved cancellation per order; one returned item per return line |
| `V202612081310__support_create_inquiry_tables.sql` | `customer_inquiry` and `inquiry_note`; closing requires time, staff and outcome together |
| `V202612081320__fulfillment_allow_cancel_order_review.sql` | `pickup_follow_up` review decision allows CANCEL_ORDER |
| `V202612081330__access_grant_return_decide_and_inquiry_throttle.sql` | RETURN_DECIDE to ORDER_MANAGER; `request_throttle` scope INQUIRY_SOURCE |

`afterMigrate__grants.sql` revokes DELETE and TRUNCATE on cancellation, return and returned-goods records, and UPDATE, DELETE and TRUNCATE on return lines and inquiry notes. `customer_inquiry` keeps DELETE for a future retention purge; the application never deletes. Clean install and upgrade from Task 17A are tested (`FlywayMigrationIT`, `DatabaseUpgradeIT.aTask17ADatabaseUpgradesInPlace`).

**Schema notes:**

- `customer_order.closed_at` and `close_reason` (existing columns) are now set on cancellation.
- Recovery status of a failed delivery is derived from `cancellation_request` and `returned_goods_item`; no extra table.
- `inventory_balance.returned_pending` (Task 15A) holds received, uninspected units.

## 4. Module Boundaries

| Module | Role | Uses |
|---|---|---|
| `aftersales` (new) | Cancellation requests, returns, returned goods, after-sales views | `OrderQuery`, `OrderLifecycle`, `FulfillmentCancellation`, `InventoryReservations`, `ReturnedStock`, `IdempotencyService`, `AuditLog` |
| `support` (new) | Contact form, inquiries, notes | `OrderQuery`, `StaffDirectory`, `RequestLimits`, `IdempotencyService`, `AuditLog` |
| `ordering` | `OrderLifecycle.cancel`, `OrderCancelled` event, RETURN history | — |
| `fulfillment` | `FulfillmentCancellation` (cancel, mark goods returned) | — |
| `inventory` | `ReturnedStock` (receive, classify) | `StockLedger` |
| `identity` | `RequestLimits.countInquiry` | — |
| `notification` | ORDER_CANCELLED listener and templates | `OrderCancelled` |

No module reads another module's tables. `ModularityTest` passes.

## 5. Endpoint Inventory

### 5.1 From the Catalogue (18)

| ID | Method and path | Permission |
|---|---|---|
| EP-ORD-03 | POST `/api/v1/store/orders/{reference}/cancellation-requests` | Customer, owner |
| EP-ORD-04 | POST `/api/v1/store/orders/{reference}/return-requests` | Customer, owner |
| EP-CAN-01 | GET `/api/v1/admin/cancellation-requests` | `ORDER_VIEW` |
| EP-CAN-02 | POST `/api/v1/admin/cancellation-requests/{id}/decision` | `CANCELLATION_DECIDE` |
| EP-CAN-03 | POST `/api/v1/admin/orders/{reference}/cancellation` | `CANCELLATION_DECIDE` |
| EP-CAN-04 | POST `/api/v1/admin/orders/{reference}/cancellation-requests` | `SUPPORT_HANDLE` |
| EP-RET-01 | GET `/api/v1/admin/returns` | `ORDER_VIEW` |
| EP-RET-02 | POST `/api/v1/admin/orders/{reference}/return-requests` | `SUPPORT_HANDLE` |
| EP-RET-03 | POST `/api/v1/admin/returns/{id}/decision` | `RETURN_DECIDE` |
| EP-RET-04 | POST `/api/v1/admin/returns/{id}/goods-receipt` | `INVENTORY_INSPECT` |
| EP-RET-05 | POST `/api/v1/admin/returned-goods` | `INVENTORY_INSPECT` |
| EP-RET-06 | GET `/api/v1/admin/returned-goods` | `INVENTORY_VIEW` |
| EP-RET-07 | POST `/api/v1/admin/returned-goods/{id}/inspection` | `INVENTORY_INSPECT` |
| EP-SPT-01 | POST `/api/v1/store/inquiries` | Public, throttled |
| EP-SPT-02 | GET `/api/v1/admin/inquiries` | `SUPPORT_HANDLE` |
| EP-SPT-03 | GET `/api/v1/admin/inquiries/{id}` | `SUPPORT_HANDLE` |
| EP-SPT-04 | POST `/api/v1/admin/inquiries/{id}/notes` | `SUPPORT_HANDLE` |
| EP-SPT-05 | PATCH `/api/v1/admin/inquiries/{id}` | `SUPPORT_HANDLE` |

### 5.2 Added (6)

| Method and path | Permission | Purpose |
|---|---|---|
| GET `/api/v1/store/orders/{reference}/after-sales` | Customer, owner | Customer's cancellation requests and returns (FR-RET-012) |
| GET `/api/v1/admin/cancellation-requests/{id}` | `ORDER_VIEW` | One request with current eligibility |
| GET `/api/v1/admin/returns/{id}` | `ORDER_VIEW` | One return with lines and ETag |
| GET `/api/v1/admin/returned-goods/expected` | `INVENTORY_VIEW` | Goods expected back (recoveries and approved returns) |
| GET `/api/v1/admin/returned-goods/{id}` | `INVENTORY_VIEW` | One returned item |
| GET `/api/v1/admin/orders/{reference}/after-sales` | `ORDER_VIEW` | Everything after-sales for one order, with recovery status |

The catalogue's EP-GST-04 and EP-GST-05 (guest requests) are not implemented: blocked by UBD-25.

## 6. Permission Changes

| Permission | Holder | Change |
|---|---|---|
| RETURN_DECIDE | Order Manager | Granted (owner decision 2026-12-08) |
| CANCELLATION_DECIDE | Order Manager | Unchanged (existing) |
| INVENTORY_INSPECT, INVENTORY_VIEW | Inventory Manager | Unchanged; now used for receipt and inspection |
| SUPPORT_HANDLE | Customer Support | Unchanged; now used for inquiries and requests on a customer's behalf |

No permission was granted to Business Owner or Administrator. Tests assert that the Administrator role is refused for cancellation decisions and inquiries (F-16A-05 remains open).

## 7. Cancellation Workflow

1. **Request** (customer, or support on their behalf): idempotent; one open request per order; the order is locked and eligibility computed. Refused at once when the order was handed over (`ORDER_HANDED_OVER`, `returnRoute: true`), when money was recorded (`PAYMENT_RECORDED_REFUND_REQUIRED`), or when the order is closed (`CANCELLATION_NOT_ALLOWED`). Nothing else changes.
2. **Decision** (CANCELLATION_DECIDE, reason required): REJECT closes the request. APPROVE re-checks eligibility under the order lock; if the order was dispatched or paid since the request, the approval is refused with 409 and nothing changes (the request stays open for rejection).
3. **Staff cancellation** (EP-CAN-03): source must match the fulfillment state:

| Source | Allowed when | Effect |
|---|---|---|
| STAFF_DECISION | No fulfillment, or before handover (AWAITING_PREPARATION, PREPARED, ASSIGNED, READY_FOR_PICKUP) | Fulfillment CANCELLED, code invalidated, reservations released |
| UNCOLLECTED_PICKUP | UNCOLLECTED | Review CANCEL_ORDER recorded; fulfillment RETURNED_TO_STOCK; reservations released (`UNCOLLECTED_CANCELLED`) |
| FAILED_DELIVERY | FAILED | Attempt review CANCELLED; fulfillment stays FAILED; reservations stay CONSUMED; effect AWAITING_GOODS_RETURN |

An open customer request for the same order is approved by the staff cancellation rather than duplicated.

4. **Execution** (one transaction): fulfillment → reservations → payment NOT_REQUIRED (if not already) → order CANCELLED with `closed_at` and `close_reason` → history (FULFILLMENT, RESERVATION, PAYMENT, ORDER) → audit → `OrderCancelled` → ORDER_CANCELLED outbox row.

## 8. Failed-Delivery Recovery

- Cancellation of a failed delivery does not touch stock: the units left the shelf at dispatch and are with the delivery party.
- Inventory staff receive the package (EP-RET-05) in one or more receipts, each capped by what remains; the first moves the fulfillment to RETURNED_TO_BUSINESS. Received units go to `returned_pending` (movement RETURN_RECEIVED).
- Each received item is inspected once: sellable units move to `sellable` (INSPECTED_SELLABLE), damaged ones to `damaged` (INSPECTED_DAMAGED). Sellable plus damaged must equal the quantity; a condition note is required.
- Recovery status per order: AWAITING_RECOVERY → PARTLY_RECEIVED or AWAITING_INSPECTION → INSPECTED.
- Rescheduling a cancelled failed delivery is refused.

## 9. Returns Workflow

| State | Entered by | Permission |
|---|---|---|
| REQUESTED | Customer (EP-ORD-04) or support (EP-RET-02) | Customer owner / SUPPORT_HANDLE |
| APPROVED or REJECTED | Decision with reason (EP-RET-03) | RETURN_DECIDE |
| GOODS_RECEIVED | One receipt per return (EP-RET-04), at most the requested quantity per line | INVENTORY_INSPECT |
| ASSESSED | Automatically once every received item is inspected (EP-RET-07) | INVENTORY_INSPECT |

- Only COMPLETED orders; another customer's order answers 404.
- Returnable quantity per line = supplied − units in REQUESTED or APPROVED returns − units already received. A rejected return frees its units.
- No return period applies (UBD-20 open). No refund and no payment change (UBD-21, UBD-44 open).

## 10. Inventory Semantics

| Movement | Delta (sellable, reserved, damaged, returned_pending) | When |
|---|---|---|
| RELEASE (existing) | (0, −q, 0, 0) | Cancellation before handover |
| RETURN_RECEIVED | (0, 0, 0, +q) | Return receipt or recovery receipt |
| INSPECTED_SELLABLE | (+s, 0, 0, −s) | Inspection |
| INSPECTED_DAMAGED | (0, 0, +d, −d) | Inspection |

Every movement is unique on (type, reference type, reference id, SKU), so a replay cannot apply twice. The ledger check covers `returned_pending`.

## 11. Transaction Boundaries and Lock Order

All mutations run in one transaction each. Lock order (unchanged from Task 17A, extended):

1. `customer_order` (`OrderLifecycle.lock`, FOR NO KEY UPDATE)
2. `cancellation_request` / `return_request` / `returned_goods_item` (FOR UPDATE)
3. `fulfillment`, then pickup authorization and attempts
4. reservations
5. balances in ascending SKU order (`StockLedger`)

State changes are conditional (`where state = :from`).

## 12. Concurrency Verification

| Race | Result |
|---|---|
| Cancellation approval vs dispatch | Exactly one succeeds; the loser gets 409 (approval) or 409/412 (dispatch, stale version); stock consistent either way |
| Two approvals of one request | One 200, one 409; one RELEASE movement; at most one message |
| Two inspections of one item | One 200, one 409; one INSPECTED_SELLABLE movement |
| Two return requests for the last unit | One 201, one 422 |

## 13. Business-Policy Decisions

| Decision | Outcome | Source |
|---|---|---|
| Reviews | Deferred: no tables, no endpoints | Owner, 2026-12-08 (UBD-38, UBD-62 open) |
| Support scope | Approved contact form only: no customer thread, attachments, priorities, escalation or SLA | Owner, 2026-12-08 |
| Paid order cancellation | Refused with 409 `PAYMENT_RECORDED_REFUND_REQUIRED` until refunds exist | Owner, 2026-12-08 |
| Return decision | RETURN_DECIDE to Order Manager only; receipt and inspection by Inventory Manager | Owner, 2026-12-08 |
| Maker-checker for cancellation | Not applied: single decision (PG-CAN) | Existing policy |
| Guest requests | Not offered | UBD-25 open |
| Return period | None applied | UBD-20 open |

**Engineering values (not business-approved):** contact form 10 per network address per hour; 100 lines per return; quantities up to 9999; text limits 500 (cancellation reason), 1000 (return reason, condition note), 2000 (inquiry message, notes).

## 14. Remediation of Earlier Findings

| Finding | Action |
|---|---|
| F-16A-04 (orders reach no final state for cancellation) | Fixed: CANCELLED with `closed_at` |
| F-16A-07 (customers cannot cancel) | Fixed: request workflow |
| Swagger UI blank page (found during this session) | Fixed: CSP for the documentation paths only (`SecurityConfiguration`, `DocumentationSecurityIT`); uncommitted |

## 15. Findings Closure Matrix

| ID | Description | Status | Evidence | Dependency | Target |
|---|---|---|---|---|---|
| F-16A-04 | Orders reach no final state on cancellation | **Fixed** | `aCustomerRequestChanges…` | None | — |
| F-16A-05 | Business Owner and Administrator have no order permission | Carried forward | `afterSalesOperationsNeedTheirPermissions` asserts no broad grant | Owner decision on reference roles | Role review before launch |
| F-16A-06 | Guests cannot look up orders or request after-sales | **Blocked** | Section 5.2 | UBD-25 | After decision |
| F-16A-07 | Customers cannot cancel orders | **Fixed** | `aCustomerRequestChanges…` | None | — |
| F-07 | Khmer message text is a draft | Open; ORDER_CANCELLED added | `MessageTemplates` | Native speaker review | Before launch |
| F-15A-01 | Proposed technical limits without approval | Carried forward; new limits listed in Section 13 | — | Owner confirmation | Before launch |
| F-15A-02 | No production image storage | Carried forward | — | Deployment | AWS phase |
| F-15A-03 | Internal media endpoint relies on load balancer routing | Carried forward | — | Deployment | AWS phase |
| F-15A-04 | Multi-location transfers: requirements conflict | Carried forward | — | Requirements decision | After decision |
| F-15A-06 | Khmer search without word segmentation | Carried forward | — | — | Search improvement |
| F-NFR | Performance at production volume not measured | Carried forward | — | Load test environment | Before launch |
| F-18A-01 | Reviews not implemented | **Blocked** | Section 13 | UBD-38, UBD-62 | After decision |
| F-18A-02 | Paid orders cannot be cancelled; no refunds | **Blocked** | `aPaidOrderIsNotCancelled…` | UBD-21, UBD-44 | Finance task |
| F-18A-03 | No return period | **Blocked** | Section 9 | UBD-20 | After decision |
| F-18A-04 | No messages for requests, rejections, returns or inquiries (none approved) | Open | `OrderMessages` Javadoc | Approved texts | Task 19A or later |
| F-18A-05 | Order expiry (SM-02 EXPIRED) not implemented | Carried forward | — | Expiry rule | Task 19A |
| F-18A-06 | History of customer-initiated returns shows actor SYSTEM | Open (minor) | `recordHistory` takes a staff id only | — | Task 19A |
| F-18A-07 | Swagger CSP fix uncommitted | Open | `DocumentationSecurityIT` | Commit | With Task 18A |

## 16. Local Verification

### 16.1 Commands and Results (2026-12-08)

| Command | Exit | Result |
|---|---|---|
| `cd backend && ./mvnw -B -ntp verify` | 0 | Exit 0; 354 tests (103 unit, 251 PostgreSQL integration), 0 failures, 0 errors, 0 skipped; `ModularityTest` passed (previously 322 at Task 17A) |
| `scripts/dev.sh migrate` (local development database, upgrade from Task 17A) | 0 | 4 migrations applied, now at `v202612081330`; grants callback ran |
| `scripts/dev.sh backend` | — (stopped by me after the check) | Started; `GET /actuator/health` → `{"status":"UP"}` |
| Smoke backend (jar on disposable `commerce_smoke`, port 8091, profiles `local,dev-notifications`) | — (stopped by me) | Health 200; 39/39 smoke checks passed (Section 16.3) |
| Remote CI | — | Not run (deferred by the project owner) |

Failures found and fixed during this task (before the final run): a cancelled order did not set `closed_at` (database check `customer_order_closed_check` refused it: fixed in `OrderLifecycleService.cancel`); a missing space in a returned-goods query (500 on inspection); two test fixtures inserted orders without a delivery charge or payment row; the cancellation-versus-dispatch race test accepted only 409 although a stale dispatch correctly answers 412 (assertion widened to "exactly one 200, the other 409 or 412", which still proves exclusivity).

### 16.2 New and Changed Tests

| Test | Kind | Count | Covers |
|---|---|---|---|
| `AftersalesIT` | PostgreSQL integration | 17 | Cancellation, failed delivery, returns, inspection, concurrency, permissions, integrity |
| `SupportIT` | PostgreSQL integration | 4 | Contact form, handling, throttle, permissions, audit content, note cascade on purge |
| `FulfillmentMessagesIT.aCustomerIsToldOnce…` | Integration (Mailpit) | 1 | ORDER_CANCELLED outbox and delivery through the local mail server |
| `DatabaseUpgradeIT.aTask17ADatabaseUpgradesInPlace` | Integration | 1 | Upgrade from Task 17A |
| `FlywayMigrationIT` | Integration | changed | New versions and tables |
| `AftersalesRulesTest`, `InquiryRulesTest`, `CancellationTemplateTest` | Unit | 8 | Line validation, decisions, text, contact normalisation, template |

No test was weakened, skipped or removed.

### 16.3 HTTP Smoke Test Against Real PostgreSQL

Disposable database `commerce_smoke` (created with the same grants as the local init script, dropped afterwards; `var/media-smoke` removed). Script: `smoke18a.py` (reuses the Task 17A client; never prints secrets). Exit 0, **39/39 checks passed**:

| Workflow | Checks |
|---|---|
| Setup | Administrator, Inventory Manager, Order Manager, Customer Support signed in with second factor; service area; pickup location |
| Customer cancellation | Request accepted; nothing changed (5 sellable / 2 reserved); executable in the queue; approval without reason refused; approval cancels, releases once (5/0), payment NOT_REQUIRED, fulfillment CANCELLED; second approval refused; ORDER_CANCELLED queued once; customer sees APPROVED |
| After dispatch | Customer request refused with `ORDER_HANDED_OVER`, `returnRoute: true` |
| Failed delivery | Failed; staff cancellation AWAITING_GOODS_RETURN with no restore (4 sellable); expected list AWAITING_RECOVERY; receipt into `returned_pending` (2); over-receipt refused; unaccounted units refused; inspection 1 sellable + 1 damaged (5/0/1/0); second inspection refused; recovery INSPECTED |
| Return | Delivered and completed; over-quantity refused (422); request with idempotent replay; support cannot decide (403); Order Manager approves, no stock change; receipt into `returned_pending`; inspection restores 1 unit, return ASSESSED, payment still PAID |
| Support | Guest inquiry received (no id returned); reply recorded → IN_PROGRESS; closed with outcome; Order Manager refused (403); audit without message or contact |
| Integrity | Inventory ledger consistent |

Outbox after the run: ORDER_CANCELLED 2, plus earlier order messages, all SENT to the local Mailpit server (development profile only; this is not delivery to real customers). Backend log: 0 ERROR lines; no inquiry message, customer reason, or contact detail.

## 17. Security Verification

- Customer endpoints require a customer session and CSRF; another customer's order answers 404; guests are refused.
- The contact form is public but idempotent and throttled per network address (INQUIRY_SOURCE).
- Staff endpoints require the specific permission; Administrator and Business Owner hold none of them.
- Audit records hold identifiers, states and staff reasons, but no customer reason, inquiry message, contact detail or note text (tested).
- Outbox payloads hold the reference and the staff reason only (tested); no pickup code or contact details.
- Return lines, inquiry notes and decided records cannot be changed or deleted by the application role (tested).

## 18. Known Limitations

- No refund, so paid orders cannot be cancelled and returns change no payment.
- No messages for requests, rejections, returns, or inquiry replies; only ORDER_CANCELLED.
- Customers see no support thread; replies are made outside the system and recorded.
- No order expiry.
- One goods receipt per return; partial returns must be requested separately.
- Khmer texts are drafts.
- Not production ready: no load test, no deployment configuration for these modules beyond Task 17A.

## 19. Deferred Functionality

Product reviews (UBD-38, UBD-62); refunds and paid cancellations (UBD-21, UBD-44); return period (UBD-20); guest after-sales (UBD-25); support thread, attachments, priorities, escalation (owner decision); order expiry; after-sales reporting (reporting module).

## 20. Frontend Integration Requirements

### 20.1 Conventions

As in Task 17A: JSON, `application/problem+json` errors with `code`, CSRF header on every unsafe request, `Idempotency-Key` on the POSTs marked Key (428 when missing; replays answer the original status with `Idempotent-Replayed: true`), `If-Match` on PATCH of inquiries (428 missing, 412 stale), pages as `{items, page, size, total}`.

### 20.2 Customer Screens

- **Order detail:** show "Request cancellation" while the order is not handed over and unpaid; on 409 `ORDER_HANDED_OVER` with `returnRoute: true`, offer a return after delivery. On 409 `PAYMENT_RECORDED_REFUND_REQUIRED`, tell the customer to contact support.
- **Return request:** completed orders only; per line up to the returnable quantity (422 `QUANTITY_EXCEEDS_RETURNABLE` carries `returnableQuantity`); reason required.
- **After-sales status:** `GET /store/orders/{ref}/after-sales` → `{orderReference, cancellationRequests[{id, state, reason, createdAt, decidedAt}], returns[{id, state, reason, createdAt, decidedAt, lines[{orderLineId, quantity}]}]}`.
- **Contact form:** `{name, contact (email or Cambodian phone), orderReference?, message, locale}` → 201 `{received, receivedAt}`; 429 `RATE_LIMITED`.

### 20.3 Staff Screens

- **Cancellation queue:** list with `state` filter (default REQUESTED) and `orderReference`; each item has `eligibility {executable, blockedBy, orderState, fulfillmentState, paymentState}` — disable Approve when not executable.
- **Staff cancellation:** source select limited by fulfillment state (Section 7); reason required.
- **Returns:** list, detail (ETag), decision, goods receipt (inventory), with `lines[{orderLineId, skuId, quantity, receivedQuantity, returnedGoodsItemId}]`.
- **Returned goods:** inspection queue (`status` AWAITING_INSPECTION | INSPECTED | ALL, `sourceType`), expected list, inspection form (`sellableQuantity + damagedQuantity = quantity`, `conditionNote` required).
- **Order after-sales panel:** `GET /admin/orders/{ref}/after-sales` with `recovery {status, expectedUnits, receivedUnits, awaitingInspectionUnits, sellableUnits, damagedUnits}`.
- **Inquiries:** list (`state`, `assignedTo`, `mine`), detail with notes, add note (`NOTE` or `REPLY_RECORD`), PATCH state/assignment/linked order; closing requires `outcome`; closed inquiries are read-only.

### 20.4 Error Codes

| Code | Status | Meaning |
|---|---|---|
| CANCELLATION_REQUEST_EXISTS | 409 | An open request exists |
| ORDER_HANDED_OVER | 409 | Dispatched or collected; `returnRoute: true` |
| PAYMENT_RECORDED_REFUND_REQUIRED | 409 | Money recorded; refunds do not exist |
| CANCELLATION_NOT_ALLOWED | 409 | Order closed |
| CANCELLATION_SOURCE_MISMATCH | 409 | Source does not match fulfillment state |
| CANCELLATION_REQUEST_NOT_FOUND, RETURN_NOT_FOUND, RETURNED_GOODS_NOT_FOUND, INQUIRY_NOT_FOUND, ORDER_NOT_FOUND | 404 | Not found or not yours |
| RETURN_NOT_ALLOWED | 409 | Order not completed, or return not in the needed state |
| QUANTITY_EXCEEDS_RETURNABLE | 422 / 409 | More than supplied (request) or than remains (receipt) |
| RECOVERY_NOT_EXPECTED | 409 | No cancelled failed delivery awaiting goods |
| ALREADY_INSPECTED | 409 | Item already inspected |
| VALIDATION_FAILED | 400 | Field errors in `errors[{field, code}]` (e.g. UNITS_NOT_ACCOUNTED, NOT_ASSIGNABLE) |
| RATE_LIMITED | 429 | Contact form limit |

### 20.5 Localization

ORDER_CANCELLED exists in km and en; Khmer needs native review. All other texts are for the frontend to provide.

## 21. Deployment Considerations

No new infrastructure. Four new migrations run on start. The contact form throttle uses the existing `request_throttle` table. Nothing AWS-specific was added; the modules remain portable.

## Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-08 | Created for Task 18A. Not approved. |
