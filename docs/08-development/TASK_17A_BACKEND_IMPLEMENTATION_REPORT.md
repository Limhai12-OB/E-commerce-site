# Task 17A — Order Fulfillment, Delivery, and Pickup Backend: Implementation Report

## Document Control

| Field | Value |
|---|---|
| Document ID | DEV-RPT-17A |
| Title | Task 17A — Order Fulfillment, Delivery, and Pickup Backend: Implementation Report |
| Version | 1.0 |
| Status | Draft — Pending Project Owner Review |
| Date | 2026-12-08 |
| Source baseline | Commit `9c36b4e` on `main` (Task 16A), plus the uncommitted Task 17A changes |
| Scope | Backend only. No frontend page, payment gateway, online payment, CI/CD change, or AWS work |
| Approval | Not approved. |

## 1. Summary

Task 17A adds the `fulfillment` module and the order transitions it drives:

- **Fulfillment initialization:** a fulfillment record is created when an order is confirmed. The step is idempotent and safe to repeat, and staff can trigger it again as a recovery path.
- **Preparation:** prepared quantities are recorded per line. Partial fulfillment and substitution are not possible.
- **Delivery:**
  - Delivery parties are managed, without platform accounts. Orders are assigned and reassigned before dispatch.
  - Dispatch deducts stock once by consuming the reservations.
  - Staff record delivered or failed, with a reason when failed. A failed delivery can be rescheduled without a second deduction.
  - A per-party attempt report is available.
- **Pickup:**
  - Marking an order ready issues an 8-digit pickup code, stored encrypted and as a keyed hash. Only the customer who owns the order can read it.
  - Staff verify the code. Wrong attempts are limited per order and per staff member.
  - Collection is confirmed once with a staff-bound verification token. It deducts stock once and records the collector's name.
  - Uncollected orders are visible to staff, who send reminders and record reviews. Nothing expires or is released automatically.
- **Order lifecycle:**
  - CONFIRMED moves to IN_FULFILLMENT at the first preparation step.
  - IN_FULFILLMENT moves to COMPLETED when the order is delivered or collected, and only once payment is recorded.
  - Every transition is written to the append-only order history with its actor.
- **Offline payment record (minimal, owner-approved, UBD-19):** at handover, staff record that the full amount was collected, and the payment moves from AWAITING_PAYMENT to PAID. Nothing marks a payment PAID automatically.
- **Order exceptions (EP-ORD-08 to EP-ORD-10):** staff raise and resolve exceptions. Repeated wrong pickup codes raise one automatically.
- **Messages:** customers receive payment recorded, out for delivery, delivered, ready for pickup and pickup reminder. Messages never contain the pickup code.
- **Remediation:**
  - `scripts/dev.sh backend` starts without the workaround (7.1).
  - Pickup orders keep an immutable location snapshot (7.2).
  - Placement is ordered against catalog changes, with regression tests (7.3).
  - Guest order access stays blocked by UBD-25 (7.4).
  - Findings closure matrix (Section 15).

Verification is in Section 16:

- `./mvnw -B -ntp verify` exits 0 with 322 tests (95 unit, 227 PostgreSQL integration), 0 failures and 0 skipped.
- `scripts/dev.sh backend` started healthy.
- An HTTP smoke test of both workflows ran against real local PostgreSQL.

## 2. Requirements Traceability

| Requirement | Implementation | Evidence (tests) |
|---|---|---|
| SM-02 CONFIRMED → IN_FULFILLMENT → COMPLETED | `OrderLifecycleService.transition`, first preparation step; `complete` after delivered or collected, payment PAID | `aDeliveryOrderIsPrepared…Completed`, `aPickupOrderIsSetAside…Completed` |
| SM-05 delivery states | `FulfillmentStates` DELIVERY map; conditional updates | `FulfillmentRulesTest.deliveryFollowsSm05` |
| SM-06 pickup states | `FulfillmentStates` PICKUP map | `FulfillmentRulesTest.pickupFollowsSm06` |
| FR-DLV-002 prepare delivery | EP-FUL-03 after every line prepared in full | `aDeliveryOrderIsPrepared…` (`PREPARATION_INCOMPLETE`) |
| FR-DLV-003 assign party | EP-DLV-01; current assignment unique; reassignment kept in history | same test; `history.assignments` |
| FR-DLV-004 delivery parties | EP-DLV-05 to EP-DLV-07 and added GET by id | `deliveryPartiesAreValidatedAndNeverDeleted` |
| FR-DLV-005, FR-INV-021 dispatch deducts | EP-DLV-02 consumes every reservation (`DISPATCHED`) | balance 5/2 → 3/0, one DEDUCT per line |
| FR-DLV-006 progress visible | Customer and staff order views show the latest fulfillment state from the order history | `…Completed` (`fulfillment.state`) |
| FR-DLV-007 delivered | EP-DLV-03 `DELIVERED` requires payment PAID | `PAYMENT_NOT_RECORDED` before payment |
| FR-DLV-008 failed with reason | EP-DLV-03 `FAILED` requires `failureReason` | `aFailedDeliveryKeepsTheDeduction…` |
| FR-DLV-009 reschedule | EP-DLV-04, new attempt, no deduction; no limit (Conditional, UBD-19) | same test |
| FR-DLV-011 per-party report | EP-DLV-08: attempts by outcome; no cash columns | `deliveryPartiesAre…`, smoke test |
| FR-DLV-012, FR-PUP-008, FR-PUP-009 queues | EP-FUL-01 filters `method`, `state` (CSV), `reference`; sort `createdAt` or `waiting` | `confirmationCreatesOneFulfillment…`, `anUncollectedOrderWaits…` |
| FR-PUP-003, FR-PUP-004 prepare and set aside | Line preparation, EP-PUP-01 | `aPickupOrderIsSetAside…` |
| FR-PUP-005 pickup code | 8 digits from `SecureRandom`, AES-GCM ciphertext plus keyed hash (ADR-009); owner-only read | same test, code absent from staff views, audit and the database in clear |
| FR-PUP-006 verify and collect once | EP-PUP-02 and EP-PUP-03, token bound to the verifying staff member, 10-minute validity | `twoCollectionsOfTheSameOrderDeductOnce`, `anExpiredVerificationToken…` |
| FR-PUP-007 pay at pickup first | Collection requires payment PAID | `PAYMENT_NOT_RECORDED` before payment |
| FR-PUP-010, FR-INV-022 no deadline | No expiry, no automatic release | `anUncollectedOrderWaitsWithoutDeadline…` (clock +365 days) |
| FR-PUP-011 reminders | EP-PUP-04 records staff and time; first reminder → UNCOLLECTED (BA-A04); message per reminder | same test, `FulfillmentMessagesIT` |
| FR-PUP-012 review | EP-PUP-05 `KEEP_WAITING` only; cancellation is not in scope | same test |
| TGT-20 code guessing | 5 failures per order → flagged and order exception; 10 failures per staff member per 10 minutes → 429 | `wrongPickupCodesAreLimited…`, `concurrentWrongCodesAreAllCounted` |
| FR-PAY-011 offline payment (UBD-19, minimal) | EP-ORD-11, full amount once, at handover only, idempotency key | `…Completed`, `AMOUNT_MISMATCH`, replay header |
| FR-ORD-011 exceptions | EP-ORD-08 to EP-ORD-10 | `orderExceptionsAreRaisedListedAndResolved` |
| FR-NOT-002, FR-NOT-004, FR-NOT-005 | `OrderMessages` listeners, km/en templates | `FulfillmentMessagesIT` |
| AC-DLV-002, AC-DLV-003 | One deduction, repeat dispatch refused | `twoStaffDispatchingTheSameOrderDeductOnce` |
| AC-DLV-006 | Failed delivery keeps the deduction | `aFailedDeliveryKeeps…` |
| AC-PUP-002 | Code single use | `aPickupOrderIsSetAside…` (`PICKUP_ALREADY_COLLECTED`) |

## 3. Database Migrations

The new migrations continue the numbering. No earlier migration was changed (`FlywayMigrationIT` validates the checksums).

| Migration | Content |
|---|---|
| `V202612081200__ordering_add_payment_record_pickup_snapshot_and_exceptions.sql` | `order_payment.paid_amount`, `paid_at`, `paid_recorded_by` with checks: all null, or the full amount with the staff member; PAID requires `paid_at`. Adds `order_pickup_location` (snapshot of name, address, collection hours and location id) and `order_exception` (source STAFF, DELIVERY or PICKUP_CODE; OPEN or RESOLVED; resolution consistency) |
| `V202612081210__fulfillment_create_fulfillment_tables.sql` | `fulfillment` (one per order; state check per method; stock-deducted, completed, ready and collector checks), `fulfillment_line` (prepared quantity between 0 and the ordered quantity), `delivery_party` (unique name ignoring case), `delivery_assignment` (one current), `delivery_attempt` (one open; reason when failed), `pickup_authorization` (ciphertext, key version, keyed hash, failed attempts, flag, verification token hash, consumption; live code hash unique), `pickup_follow_up` (REMINDER or REVIEW). Backfills fulfillment and lines for orders already CONFIRMED, with a history entry noting the migration |
| `V202612081220__access_grant_payment_record_and_pickup_throttle.sql` | PAYMENT_RECORD granted to ORDER_MANAGER (owner decision); throttle scope `PICKUP_CODE_STAFF` |
| `afterMigrate__grants.sql` | Runtime role cannot update or delete `order_pickup_location`, delete `order_exception` or fulfillment tables, or update or delete `pickup_follow_up` |

**Legacy strategy for pickup snapshots (7.2):**

- Orders placed before this migration get no invented snapshot.
- Their views show the current location and mark it `source: CURRENT_LOCATION`.
- New orders show `source: ORDER_SNAPSHOT`.

`DatabaseUpgradeIT.aTask16ADatabaseUpgradesInPlace` checks the upgrade from the Task 16A baseline:

- the backfill for a confirmed order;
- nothing for a placed order;
- no invented snapshot;
- the new grant;
- payments untouched.

## 4. Module Boundaries

- **`fulfillment` (new)**
  - Public API: `FulfillmentStatus` (read-only status for later modules) and the sealed `FulfillmentEvent` (OrderDispatched, OrderDelivered, DeliveryFailed, OrderReadyForPickup, PickupReminderRequested, OrderCollected).
  - Internal: services, store and controller.
  - Allowed dependencies: `shared`, `audit`, `ordering`, `inventory`, `identity`.
  - **Deviation from MODULE_DESIGN.md:** `identity` is added for `RequestLimits`, the per-staff pickup code throttle that lives with the other throttles.
- **`ordering`**
  - Ordering still knows nothing of fulfillment.
  - It offers `OrderLifecycle` (lock, transitions, history, system-raised exceptions) and an extended `OrderQuery` (`findByReference`, `details`).
  - It publishes `OrderCompleted` and `OrderPaymentRecorded`.
  - The customer-visible fulfillment state is read from ordering's own `order_lifecycle_event` table.
- **`catalog`:** `CatalogQuery.lockForSale` (shared row locks on SKU and product).
- **`inventory`:** unchanged. Fulfillment uses `InventoryReservations.consume`.
- **`notification`:** listens to the fulfillment and payment events.

`ModularityTest` passes.

## 5. Endpoint Inventory

There are 27 endpoints: 20 from the catalogue and 7 added.

| ID | Method and path | Permission | Notes |
|---|---|---|---|
| EP-FUL-01 | GET `/api/v1/admin/fulfillments` | ORDER_VIEW | `method`, `state` (comma-separated), `reference`, `sort` (`createdAt,asc`, `createdAt,desc` or `waiting`), `page`, `size` |
| EP-FUL-02 | GET `/api/v1/admin/fulfillments/{id}` | ORDER_VIEW | ETag |
| EP-FUL-03 | POST `/api/v1/admin/fulfillments/{id}/preparation` | FULFILLMENT_MANAGE | If-Match; delivery only |
| EP-DLV-01 | POST `/api/v1/admin/fulfillments/{id}/assignment` | FULFILLMENT_MANAGE | If-Match; `{deliveryPartyId}` |
| EP-DLV-02 | POST `/api/v1/admin/fulfillments/{id}/dispatch` | FULFILLMENT_MANAGE | If-Match; deducts |
| EP-DLV-03 | POST `/api/v1/admin/fulfillments/{id}/delivery-outcome` | FULFILLMENT_MANAGE | If-Match; `{outcome, failureReason, note}` |
| EP-DLV-04 | POST `/api/v1/admin/fulfillments/{id}/reschedule` | FULFILLMENT_MANAGE | If-Match; `{deliveryPartyId?, note?}` |
| EP-DLV-05 | GET `/api/v1/admin/delivery-parties` | FULFILLMENT_MANAGE | `active`, `page`, `size` |
| EP-DLV-06 | POST `/api/v1/admin/delivery-parties` | FULFILLMENT_MANAGE | 201, ETag |
| EP-DLV-07 | PUT `/api/v1/admin/delivery-parties/{id}` | FULFILLMENT_MANAGE | If-Match; deactivate with `active: false` |
| EP-DLV-08 | GET `/api/v1/admin/delivery-parties/{id}/report` | FULFILLMENT_MANAGE | `from`, `to` (ISO-8601) |
| EP-PUP-01 | POST `/api/v1/admin/fulfillments/{id}/ready` | FULFILLMENT_MANAGE | If-Match; issues the code |
| EP-PUP-02 | POST `/api/v1/admin/pickups/code-verifications` | PICKUP_HANDOVER | `{code, fulfillmentId?}`; throttled per staff member |
| EP-PUP-03 | POST `/api/v1/admin/pickups/{id}/collection` | PICKUP_HANDOVER | `{verificationToken, collectorName}` |
| EP-PUP-04 | POST `/api/v1/admin/pickups/{id}/reminders` | FULFILLMENT_MANAGE | If-Match; `{note?}` |
| EP-PUP-05 | POST `/api/v1/admin/pickups/{id}/reviews` | FULFILLMENT_MANAGE | If-Match; `{decision: KEEP_WAITING, note?}` |
| EP-ORD-08 | GET `/api/v1/admin/order-exceptions` | ORDER_VIEW | `state` (default OPEN), `orderReference`, `page`, `size` |
| EP-ORD-09 | POST `/api/v1/admin/order-exceptions` | ORDER_MANAGE | `{orderReference, description, assignedTo?}`; 201 |
| EP-ORD-10 | POST `/api/v1/admin/order-exceptions/{id}/resolution` | ORDER_MANAGE | `{resolution}` |
| EP-ORD-11 | POST `/api/v1/admin/orders/{reference}/offline-payments` | PAYMENT_RECORD | Idempotency-Key; `{amount: {amount, currency}}` |
| Added | POST `/api/v1/admin/fulfillments` | FULFILLMENT_MANAGE | `{orderReference}`; recovery initialization: 201 created, or 200 when it exists |
| Added | GET `/api/v1/admin/fulfillments/{id}/history` | ORDER_VIEW | Assignments, attempts and follow-ups |
| Added | POST `/api/v1/admin/fulfillments/{id}/preparation-start` | FULFILLMENT_MANAGE | If-Match; records who started and moves the order to IN_FULFILLMENT |
| Added | PUT `/api/v1/admin/fulfillments/{id}/lines/{orderLineId}` | FULFILLMENT_MANAGE | If-Match; `{preparedQuantity}` |
| Added | GET `/api/v1/admin/delivery-parties/{id}` | FULFILLMENT_MANAGE | ETag for EP-DLV-07 |
| Added | POST `/api/v1/admin/pickups/{id}/code-flag-clearance` | ORDER_MANAGE | `{reason}`; lifts the lock after 5 wrong codes |
| Added | GET `/api/v1/store/orders/{reference}/pickup-code` | Customer, owner only | 404 for other customers; 409 when not collectable |

Every response carries `Cache-Control: no-store`. Mutations return the fulfillment with its new `ETag`.

## 6. Permission Changes

| Change | Reason |
|---|---|
| PAYMENT_RECORD granted to ORDER_MANAGER | Owner decision of 2026-12-08 (UBD-19 minimal record) |
| ORDER_MANAGER now needs the second factor | PAYMENT_RECORD has been sensitive since Milestone 1 (Permission catalogue, NFR-SEC-008) |

**Test consequence:** ten existing tests used Order Manager as their example of password-only staff. They now use `TestAccounts.staffWithoutSensitivePermissions()`, which has the role's former, non-sensitive permissions. Each test still checks the same behaviour.

No other role changed. The Business Owner and Administrator reference roles still have no order or fulfillment permission (carried-forward finding F-16A-05).

## 7. Fulfillment Lifecycle

| Method | States (SM-05 / SM-06) | Implemented transitions |
|---|---|---|
| DELIVERY | AWAITING_PREPARATION, PREPARED, ASSIGNED, OUT_FOR_DELIVERY, DELIVERED, FAILED, RETURNED_TO_BUSINESS, CANCELLED | → PREPARED → ASSIGNED → OUT_FOR_DELIVERY → DELIVERED or FAILED; FAILED → OUT_FOR_DELIVERY |
| PICKUP | AWAITING_PREPARATION, READY_FOR_PICKUP, UNCOLLECTED, COLLECTED, RETURNED_TO_STOCK, CANCELLED | → READY_FOR_PICKUP → UNCOLLECTED (first reminder) → COLLECTED; READY_FOR_PICKUP → COLLECTED |

**Not implemented:**

- CANCELLED, RETURNED_TO_BUSINESS and RETURNED_TO_STOCK. These need the cancellation and return workflows, which are out of scope.
- Orders that are cancelled, expired or completed are refused by every fulfillment endpoint with 409 `INVALID_STATE`.

**`allowedActions`** in the detail view lists the next operations for the dashboard. The server checks every operation again.

## 8. Delivery Workflow

1. **Confirmation (EP-ORD-07)** creates the fulfillment and its lines (AWAITING_PREPARATION).
2. **Preparation:**
   - Preparation start, or any first preparation step, moves the order CONFIRMED → IN_FULFILLMENT and records who started.
   - Line quantities are recorded (0 up to the ordered quantity).
   - EP-FUL-03 requires every line prepared in full.
3. **Assignment:**
   - Assign an active delivery party (400 when unknown or inactive).
   - Reassignment before dispatch keeps the earlier assignment in history (`DELIVERY_REASSIGNED`).
4. **Dispatch:**
   - Allowed from ASSIGNED only.
   - Consumes each reservation (`DISPATCHED`), sets `stock_deducted_at` and `handover_by`, and opens attempt 1.
   - Sends the customer message `ORDER_DISPATCHED`.
5. **Outcome:**
   - DELIVERED requires payment PAID. It closes the attempt and completes the order (`ORDER_COMPLETED`, `OrderCompleted`).
   - FAILED requires a reason (free text; no reason codes are approved). The stock stays deducted.
6. **Reschedule:** marks the failed attempt RESCHEDULED and opens a new attempt, optionally with another party. There is no new deduction and a new dispatch message is sent.

**Not provided:** no limit on attempts (UBD-19), no return to the business, and no proof photos, GPS, driver app or provider integration.

## 9. Pickup Workflow

1. Confirmation creates the fulfillment. Lines are prepared as above.
2. **EP-PUP-01** requires full preparation. It moves to READY_FOR_PICKUP and issues the code:
   - 8 digits from `SecureRandom`;
   - stored as AES-GCM ciphertext with associated data `pickup-code:<fulfillmentId>`, plus an HMAC for lookup;
   - unique among live codes, with up to 5 retries on a collision.
   - The customer gets the message `ORDER_READY_FOR_PICKUP` with location, hours and how to show the code. It never contains the code.
3. **Code display:** the owner reads the code with GET `/store/orders/{reference}/pickup-code`. It is shown as `1234 5678`.
4. **EP-PUP-02 verification:**
   - The code can be given alone (lookup by keyed hash) or with `fulfillmentId` (order-scoped). Spaces and hyphens are ignored.
   - **A wrong code:**
     - increments the order's counter;
     - is audited;
     - counts against the staff member's limit.
   - **At 5 failures:**
     - the code is flagged;
     - an order exception (source PICKUP_CODE) is raised;
     - 409 `PICKUP_CODE_LOCKED` is returned until a manager clears it with a reason.
   - Refusals are returned after the transaction commits, so failed attempts stay counted.
   - **On success:** returns order summary, payment state, lines and a verification token. The token is valid for 10 minutes, bound to this staff member, and only its hash is stored.
5. **Payment:** staff record pay-at-pickup (EP-ORD-11).
6. **EP-PUP-03 collection:**
   - Requires the token from the same staff member, unexpired, and payment PAID.
   - Consumes the reservations (`COLLECTED`), consumes the code, and records the collector's name (BA-A06: anyone holding the code may collect).
   - Completes the order.
7. **Uncollected orders:**
   - The first reminder moves the order to UNCOLLECTED (BA-A04). Each reminder is recorded and messaged.
   - A review records KEEP_WAITING.
   - There is no deadline and nothing is released automatically.

Codes are not regenerated or invalidated, because no requirement approves it (Section 18).

## 10. Inventory Consumption Semantics

| Guarantee | Mechanism | Test |
|---|---|---|
| Deducted exactly once per order | Handover locks the order, then the fulfillment, then consumes reservations through the inventory module. `consume` refuses an ended reservation with 409 `RESERVATION_ENDED`. The conditional state update refuses a second handover | `twoStaffDispatching…`, `twoCollections…` |
| All or nothing | One transaction. A failure after consuming one line rolls everything back | `aFailureAfterConsumingOneReservationRollsBackTheWholeDispatch` |
| Release and consumption exclusive | Both lock the reservation rows; whichever goes second sees the ended state | `releaseAndDispatchOfTheSameOrderNeverBothSucceed` |
| Redelivery deducts nothing | Rescheduling does not touch inventory; `stock_deducted_at` is set once (database check) | `aFailedDeliveryKeeps…` |
| Ledger consistent | Every test ends with EP-INV-04 | all fulfillment tests |

## 11. Transaction Boundaries

Each command is one database transaction. It includes:

- the conditional state update;
- the order history;
- the audit record;
- reservation consumption;
- outbox rows, written by synchronous listeners in the same transaction.

Verification is the one exception: its refusal is thrown by the controller after commit (Section 9).

Fulfillment initialization runs in the confirmation transaction through a synchronous `@EventListener`:

- A failure rolls back the confirmation, so no confirmed order is left without a fulfillment.
- Orders confirmed before this task were backfilled by the migration.
- POST `/admin/fulfillments` is the documented recovery path.

## 12. Concurrency Strategy

**Lock order** (DATABASE_DESIGN.md Section 9.3):

1. customer order (`FOR NO KEY UPDATE`, so history and exception inserts are not blocked);
2. fulfillment;
3. pickup authorization or delivery attempt;
4. reservations (ascending order line);
5. balances (ascending SKU).

**Integrity rules:**

- Every state change is conditional on the expected state.
- Optimistic `If-Match` versions protect staff edits. A missing version gives 428 and a stale version gives 412.
- Partial unique indexes enforce one current assignment, one open attempt and one live code hash.

**Catalog and checkout (7.3):**

- Placement takes `FOR SHARE` locks on the SKU and product rows before pricing. A price change, SKU deactivation or withdrawal that has not committed yet makes placement wait, and placement then sees the committed state.
- Sales holds and adjustments are ordered with placement by the inventory balance row lock, which both take.
- The inventory locks do not protect catalog changes, and this report does not claim they do.

Tests: `CatalogCheckoutConcurrencyIT`, five tests, each of which proves that placement is waiting on a lock.

## 13. Business-Policy Decisions

**Owner decisions (2026-12-08):**

| Decision | Outcome |
|---|---|
| UBD-19 (minimal) | Staff record the full amount once at handover (AWAITING_PAYMENT → PAID). No partial amounts, settlement, cash reconciliation or refunds. PAYMENT_RECORD granted to Order Manager |
| UBD-25 (interim) | Pickup only for signed-in customers until the guest verification channel is decided. Guests get `unavailableReason: SIGN_IN_REQUIRED` and 422 `PICKUP_REQUIRES_SIGN_IN` |
| BA-A04 | The first reminder makes a pickup order UNCOLLECTED |
| BA-A06 | Anyone holding the code may collect; staff record the collector's name |

**Technical values (not business policy):**

- 5 failed codes per order (proposed TGT-20).
- 10 failures per staff member in 10 minutes.
- 10-minute verification token.
- 8-digit code.
- Configurable through `app.pickup.max-failed-attempts` and `app.pickup.verification-validity`.

**Still open (nothing invented):**

- UBD-19 remainder: delivery attempt limit, cash handover by delivery parties, and reconciliation.
- UBD-25: guest order access and guest pickup.
- Failure reason codes.
- Code regeneration or expiry.
- Return to business and return to stock.
- Delivery proof.
- Penalties.

## 14. Task 16A Remediation

| Item | Result |
|---|---|
| 7.1 Local start | `scripts/dev.sh` exports `APP_MEDIA_ROOT="${APP_MEDIA_ROOT:-$ROOT/var/media}"`; an explicit value is kept. Root cause: Spring converts a relative path string through its resource loader and normalizes `../var/media` to null. Verified: default start, health 200, and `var/media` created. An explicit `APP_MEDIA_ROOT` was used for the smoke run (Section 16.3). Test and production profiles are unchanged; production must set `APP_MEDIA_ROOT` |
| 7.2 Pickup snapshot | `order_pickup_location` written at placement. The runtime role cannot change it. Legacy fallback marked `CURRENT_LOCATION`. Test: snapshot unchanged after a location rename |
| 7.3 Catalog concurrency | Section 12 |
| 7.4 Guest access | **Blocked.** EP-GST needs an approved verification channel (UBD-25), so nothing is exposed by reference alone. The existing restriction is kept, and guest pickup is now disabled as well |
| 7.5 Findings | Section 15 |

## 15. Findings Closure Matrix

| ID | Finding | Status | Evidence | Remaining dependency | Target |
|---|---|---|---|---|---|
| F-16A-01 | `scripts/dev.sh backend` fails: relative media root | **Fixed** | `scripts/dev.sh`; start with health 200 | None | — |
| F-16A-02 | Pickup orders show current location, not a snapshot | **Fixed** (new orders); legacy fallback marked | `aPickupOrderIsSetAside…`, `DatabaseUpgradeIT` | None | — |
| F-16A-03 | Placement and concurrent catalog changes not ordered or tested | **Fixed** | `CatalogCheckoutConcurrencyIT` (5 tests) | None | — |
| F-16A-04 | Fulfillment state null; orders reach no final state | **Fixed** for delivery and pickup completion | Fulfillment tests | Cancellation and expiry | Task 18A |
| F-16A-05 | Business Owner and Administrator roles have no order permission | Carried forward (role policy, BA-003) | Permission catalogue | Owner decision on reference roles | Role review before launch |
| F-16A-06 | Guests cannot look up orders; no guest messages (UBD-25) | **Blocked** | Section 14 | UBD-25 | After decision |
| F-16A-07 | Customers cannot cancel orders | Carried forward | — | Cancellation workflow | Task 18A |
| F-16A-08 | Offline payment recording and order exceptions missing | **Fixed** (minimal UBD-19 record; EP-ORD-08 to EP-ORD-11) | `…Completed`, `orderExceptions…` | Remainder of UBD-19 | Finance task |
| F-07 | Khmer message text is a draft | Open; new texts added | `MessageTemplates` | Native speaker review | Before launch |
| F-15A-01 | Proposed technical limits without approval (images, options, receipts) | Carried forward | Task 15A Section 10 | Owner confirmation | Before launch |
| F-15A-02 | No production image storage (S3 adapter) | Carried forward | — | Deployment | AWS deployment task |
| F-15A-03 | Internal media endpoint relies on load balancer routing | Carried forward | — | Deployment | AWS deployment task |
| F-15A-04 | Transfers between several locations: requirements conflict | Carried forward | — | Requirements decision | After decision |
| F-15A-05 | `reserved` always 0 outside tests | **Closed** by Task 16A reservations, now consumed at handover | `InventoryIT`, fulfillment tests | None | — |
| F-15A-06 | Khmer search without word segmentation | Carried forward | — | — | Search improvement |
| F-NFR | Performance at production volume not measured | Carried forward | — | Load test environment | Before launch |

## 16. Local Verification

### 16.1 Commands and Results (2026-12-08)

| Command | Result |
|---|---|
| `cd backend && ./mvnw -B -ntp verify` | See the table below; `ModularityTest` passed |
| `scripts/dev.sh migrate` | Exit 0; applied `V202612081200`, `V202612081210` and `V202612081220` to the local development database in place |
| `scripts/dev.sh backend` (no workaround) | Started in 2.4 s; `/actuator/health` 200 `UP`. New admin endpoints and the pickup code endpoint answer 401 without a session. Stopped afterwards |
| HTTP smoke test (Section 16.3) | 37 of 37 workflow checks passed |

**`./mvnw -B -ntp verify` (final run):**

| Measure | Result |
|---|---|
| Exit code | 0 (`BUILD SUCCESS`, 40 s) |
| Unit tests | 95 |
| PostgreSQL integration tests | 227 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |

An earlier full run found 10 failures. They were the role consequence described in Section 6, fixed before the final run.

### 16.2 New and Changed Tests

**New:**

- `FulfillmentIT` (16 tests): delivery and pickup workflows, failure and reschedule, concurrent dispatch, concurrent collection, concurrent wrong codes, release against dispatch, rollback after partial consumption, code limits and flag clearance, uncollected orders, token expiry, permissions, CSRF and origin, exceptions, delivery parties, runtime grants and database checks.
- `FulfillmentRulesTest` (5 tests).
- `CatalogCheckoutConcurrencyIT` (5 tests).
- `FulfillmentMessagesIT` (2 tests).

**Changed:**

- `FlywayMigrationIT`: new versions and tables.
- `DatabaseUpgradeIT`: upgrade from the Task 16A baseline.
- `CheckoutIT`: guest pickup refused, customer pickup allowed.
- The 10 identity, staff, approval, configuration and session tests from Section 6.

No test was removed, weakened or skipped.

### 16.3 HTTP Smoke Test Against Real PostgreSQL

**Setup:**

- A disposable database `commerce_smoke` on the local PostgreSQL 18.7 container, migrated by the application (23 migrations).
- The packaged backend ran on port 8091 with `local,dev-notifications` and an explicit `APP_MEDIA_ROOT`.
- Staff and a customer were seeded by SQL with an Argon2id hash. Each staff member enrolled the second factor through the real API.
- Everything else used the HTTP API with CSRF tokens and an Origin header.

**Checks that passed:**

- Sign-in with the second factor for Administrator, Inventory Manager and Order Manager.
- **Delivery:** guest order; fulfillment created on confirmation; preparation and assignment; dispatch moving the balance 5/2 → 3/0; repeat dispatch refused; failure without a reason refused; failure recorded; reschedule without a deduction; delivered refused before payment; wrong amount refused; payment recorded; delivered and order COMPLETED; party report 2 attempts.
- **Pickup:** guest pickup refused; customer order with a snapshot; no code before ready; ready with the code hidden from staff; owner reads the code (`no-store`); another customer gets 404; wrong code counted; reminder → UNCOLLECTED; lookup verification; collection refused before payment; payment; collection moving the balance 4/2 → 2/0 and order COMPLETED; second collection and code reuse refused.
- **Integrity:**
  - The code is absent from audit records, outbox payloads and the backend log.
  - Ready-for-pickup, reminder and payment-recorded messages were delivered to the local Mailpit.
  - The ledger check is consistent.

**Runs:**

- The first run used the `local` profile without email, so no outbox rows were created. This is the Task 16A design: messages are queued only when an email channel exists.
- The second run used `dev-notifications` and passed every workflow check. Its one failed setup step was creating a second pickup location, correctly refused with 409 because Release 1 allows one active location.

**Cleanup:** the backend was stopped, and the database and smoke media directory were dropped.

## 17. Security Verification

| Control | Evidence |
|---|---|
| Authentication | Anonymous and customer requests to admin endpoints get 401 (`fulfillmentOperationsNeedTheirPermissions`, smoke) |
| Permissions | Customer Support can read but cannot dispatch, record payment, manage parties or raise exceptions. Inventory Manager cannot read. PICKUP_HANDOVER alone cannot dispatch. FULFILLMENT_MANAGE cannot verify codes or record payment. Flag clearance needs ORDER_MANAGE |
| Object-level access | Another customer's pickup code gives 404; an anonymous request gives 401 |
| Code guessing | 5 wrong codes per order lock it; 10 failures per staff member in 10 minutes give 429; concurrent attempts are all counted |
| Code reuse | Collected code refused at verification and collection |
| Code regeneration | No endpoint exists, so it cannot be done without authorization |
| Token binding | Token from another staff member, a forged token or an expired token gives 409 `VERIFICATION_REQUIRED` |
| Sensitive data | Code never in staff views, audit, outbox, messages or logs; stored encrypted. Collector name and contact details not in audit. Responses `no-store` |
| CSRF and origin | Missing token or foreign origin gives 403, with no state change |
| Immutability | Runtime role cannot delete fulfillment rows or authorizations, change follow-ups, or change snapshots. Database checks refuse over-preparation and impossible states |

## 18. Known Limitations

- **Missing workflows:** no cancellation or return workflow, so the CANCELLED, RETURNED_TO_BUSINESS and RETURNED_TO_STOCK states are unused.
- **Delivery attempts and failures:** no limit on delivery attempts (UBD-19). Failure reasons are free text.
- **Pickup codes:** cannot be regenerated or invalidated by staff. A customer who loses access to the account cannot get the code (UBD-25 and a future policy).
- **Payment and cash:** the payment record is all-or-nothing. There is no cash handover from delivery parties, and the per-party report has no cash columns.
- **Guests:** guests cannot track orders or choose pickup (UBD-25).
- **Khmer text:** the Khmer message drafts need review (F-07).
- **Order Manager:** now needs the second factor, which affects onboarding.
- **Performance:** performance at production volume was not measured.

## 19. Deferred Functionality

| Functionality | Reason | Target |
|---|---|---|
| Cancellation, expiry and returns | Out of scope | Task 18A |
| Guest order access (EP-GST) | UBD-25 | After decision |
| Cash reconciliation, partial payments, refunds | UBD-19 remainder | Finance task |
| Delivery provider integration, GPS, driver app, proof of delivery | Release 2 (FR-DLV-013) | Release 2 |
| Online payment | ADR-013, deferred by the owner | — |
| CI/CD, AWS | Deferred by the owner | Deployment phase |
| Dashboard and storefront screens | Owner sequence | Task 15B and later |

## 20. Frontend Integration Requirements

### 20.1 Conventions

These follow the Task 16A conventions:

- Session cookies; the `ADM-XSRF-TOKEN` cookie value is sent in `X-XSRF-TOKEN`; an `Origin` header is required.
- Errors are problem details with a `code`.
- Pages are `{items, page: {number, size, totalElements, totalPages}}`.
- Money is `{amount: "12.50", currency: "USD"}`.
- Translated text is `{km, en}`; the client picks the active language.
- Staff mutations need the `If-Match` value from the last ETag. A missing value gives 428 and a stale value gives 412, after which the client must reload.

### 20.2 States and Actions

**States:** see Section 7.

**`allowedActions` values:**

| Value | Operation |
|---|---|
| START_PREPARATION | Start preparation |
| RECORD_PREPARED_QUANTITY | Record a line's prepared quantity |
| MARK_PREPARED | Mark a delivery order prepared |
| MARK_READY_FOR_PICKUP | Mark a pickup order ready |
| ASSIGN | Assign a delivery party |
| REASSIGN | Assign a different party before dispatch |
| DISPATCH | Dispatch |
| RECORD_DELIVERY_OUTCOME | Record delivered or failed |
| RESCHEDULE | Reschedule after a failure |
| VERIFY_CODE | Verify a pickup code |
| SEND_REMINDER | Send a pickup reminder |
| RECORD_REVIEW | Record a review of an uncollected order |

Show buttons from `allowedActions`, and also check the user's permissions.

### 20.3 Schemas

**Fulfillment detail (EP-FUL-02 and every mutation):**

```json
{
  "id": "…", "orderId": "…", "orderReference": "ABCD-EFGH-JK", "method": "PICKUP", "state": "READY_FOR_PICKUP",
  "preparationStartedAt": "…", "preparationStartedBy": "…", "preparedAt": null, "preparedBy": null,
  "readyAt": "…", "waitingSeconds": 3600, "stockDeductedAt": null, "handoverBy": null, "collectorName": null,
  "completedAt": null,
  "order": { "state": "IN_FULFILLMENT", "paymentMethod": "PAY_AT_PICKUP", "paymentState": "AWAITING_PAYMENT",
             "amountDue": {"amount": "25.00", "currency": "USD"}, "contactName": "…", "contactPhone": "+855…",
             "deliveryAddress": null,
             "pickupLocation": {"id": "…", "name": {"km": "…", "en": "…"}, "address": {"km": "…", "en": "…"},
                                "collectionHours": null, "source": "ORDER_SNAPSHOT"}, "locale": "en" },
  "lines": [{"orderLineId": "…", "lineNumber": 1, "skuCode": "…", "productName": {"km": "…", "en": "…"},
             "quantity": 2, "preparedQuantity": 2}],
  "currentAssignment": null, "attempts": [],
  "pickupCode": {"issuedAt": "…", "failedAttempts": 0, "flaggedAt": null, "consumedAt": null, "invalidatedAt": null},
  "followUps": [], "allowedActions": ["VERIFY_CODE", "SEND_REMINDER"],
  "createdAt": "…", "updatedAt": "…", "version": 4
}
```

**Records within the detail:**

- **Attempt:** `attemptNumber`, `deliveryPartyId`, `deliveryPartyName`, `startedBy`, `startedAt`, `outcome` (null, DELIVERED or FAILED), `failureReason`, `note`, `outcomeRecordedBy`, `outcomeRecordedAt`, `reviewDecision`, `reviewedBy`, `reviewedAt`.
- **Assignment:** `deliveryPartyId`, `deliveryPartyName`, `kind`, `assignedBy`, `assignedAt`, `current`.
- **Follow-up:** `kind` (REMINDER or REVIEW), `decision`, `note`, `staffId`, `occurredAt`.

**Queue item (EP-FUL-01):** `id`, `orderId`, `orderReference`, `method`, `state`, `createdAt`, `readyAt`, `waitingSeconds`, `stockDeductedAt`, `completedAt`, `deliveryParty`, `pickupCodeFlagged`, `version`.

**Verification:**

- Request: `{"code": "1234 5678", "fulfillmentId": "…"}`, where `fulfillmentId` is optional.
- Response: `fulfillmentId`, `orderReference`, `contactName`, `paymentMethod`, `paymentState`, `amountDue`, `lines` (lineNumber, skuCode, productName, quantity), `verificationToken`, `verificationExpiresAt`, `version`.

**Collection:** request `{"verificationToken": "…", "collectorName": "…"}`; the response is the fulfillment detail.

**Customer pickup code:** `{"orderReference": "…", "code": "1234 5678", "issuedAt": "…", "pickupLocationName": {"km": "…", "en": "…"}}`. Show it only on request, and never cache or log it.

**Offline payment:** request `{"amount": {"amount": "25.00", "currency": "USD"}}` with the `Idempotency-Key` header. The response is the staff order view, with `payment.state` PAID and `payment.paidAt` set, plus an ETag. A replay carries `Idempotent-Replayed: true`.

**Order exception:** `id`, `orderReference`, `source`, `description`, `state`, `assignedTo`, `raisedBy`, `raisedAt`, `resolution`, `resolvedBy`, `resolvedAt`.

**Delivery party:** `id`, `name`, `kind` (OWN_STAFF or THIRD_PARTY), `contactPhone` (E.164), `active`, `createdAt`, `updatedAt`, `version`.

**Party report:** `deliveryPartyId`, `name`, `attempts`, `delivered`, `failed`, `outForDelivery`.

### 20.4 Validation

| Field | Rule |
|---|---|
| `preparedQuantity` | 0 to the ordered quantity |
| `failureReason` | Required when FAILED, up to 500 characters; not allowed with DELIVERED |
| `note` | Up to 1000 characters |
| `collectorName` | Required, up to 100 characters |
| Flag clearance `reason` | Required, up to 500 characters |
| Exception `description` and `resolution` | Required, up to 1000 characters |
| Party `name` | Required, up to 100 characters, unique ignoring case |
| Party `contactPhone` | Optional; Cambodian number, normalized |
| Party `active` | Required on PUT |
| Payment `amount` | Must equal the order total |
| Pickup code | 8 ASCII digits; spaces and hyphens allowed |

Unknown fields give 400.

### 20.5 Error Codes

| Code | Meaning |
|---|---|
| `FULFILLMENT_NOT_FOUND` (404) | The fulfillment does not exist |
| `INVALID_STATE` (409, with `currentState` or `orderState`) | The current state does not allow the operation |
| `FULFILLMENT_METHOD_MISMATCH` (409) | Delivery operation on a pickup order, or the reverse |
| `PREPARATION_INCOMPLETE` (409) | Not every line is prepared in full |
| `LINE_NOT_FOUND` (404) | The order line is not part of the fulfillment |
| `DELIVERY_PARTY_NOT_FOUND` (404, or 400 field error when assigning) | The delivery party does not exist |
| `DELIVERY_PARTY_EXISTS` (409) | A party with this name exists |
| `RESERVATION_ENDED` (409) | A reservation already ended (release or consumption) |
| `PAYMENT_NOT_RECORDED` (409) | Payment must be recorded first |
| `AMOUNT_MISMATCH` (422) | The amount is not the order total |
| `PICKUP_CODE_INVALID` (422) | Wrong code |
| `PICKUP_CODE_LOCKED` (409) | Locked after too many wrong codes |
| `PICKUP_ALREADY_COLLECTED` (409) | The order was already collected |
| `VERIFICATION_REQUIRED` (409) | Verify again |
| `PICKUP_CODE_NOT_AVAILABLE` (409) | The order is not ready or is already collected |
| `NOT_FLAGGED` (409) | The code is not flagged |
| `PICKUP_REQUIRES_SIGN_IN` (422) | Guests cannot choose pickup |
| `EXCEPTION_NOT_FOUND` (404) | The order exception does not exist |
| `RATE_LIMITED` (429, with `Retry-After`) | Rate limit reached |
| 428 / 412 | Missing or stale `If-Match` |

### 20.6 Localization

- Staff screens choose the `km` or `en` value of translated fields.
- Customer messages use the order's language.
- The display reference and code formats are the same in both languages.

### 20.7 Example

```http
POST /api/v1/admin/fulfillments/0193…/dispatch
If-Match: "v5"
X-XSRF-TOKEN: …
Origin: https://admin.example.com

200 OK
ETag: "v6"
Cache-Control: no-store
{"id":"0193…","state":"OUT_FOR_DELIVERY","stockDeductedAt":"2026-12-08T03:40:00Z",
 "attempts":[{"attemptNumber":1,"outcome":null,…}],"allowedActions":["RECORD_DELIVERY_OUTCOME"],…}
```

## 21. Deployment Considerations

- **Configuration:** new settings are `app.pickup.max-failed-attempts` (default 5) and `app.pickup.verification-validity` (default 10m). Pickup code encryption reuses the existing data key (`SecretBox`, key id in the first byte) and the keyed-hash secret.
- **Multiple instances:** all state is in PostgreSQL (locks, throttles, outbox), with no in-memory state, so several instances are safe.
- **Media path:** production must set `APP_MEDIA_ROOT` explicitly. The `scripts/dev.sh` default is local only.
- **Migrations:** the three migrations run in seconds on small data. The backfill touches only orders that are CONFIRMED.
- **Second factor:** Order Manager staff must enrol the second factor before their first sign-in after deployment.
- **Not done:** no infrastructure change, Terraform or CloudFormation.

## Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-08 | Initial report for Task 17A. Not approved. |
