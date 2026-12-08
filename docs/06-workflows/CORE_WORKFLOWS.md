# Core Workflows

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | WF-001 |
| Title | Core Technical Workflows and State Models |
| Version | 1.2 |
| Status | Draft — Pending Technical Design Review |
| Phase | Technical System Design (Task 12) |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e`; FR-001 v1.1 Section 7 (OP-01 to OP-12); BA-005 SM-01 to SM-08; UC-001 v1.0; AC-001 v1.0; PD-002 v1.0 |
| Related documents | [Module Design](../04-system-architecture/MODULE_DESIGN.md), [Database Design](../05-database/DATABASE_DESIGN.md), [API Specification](../07-api/API_SPECIFICATION.md), [Testing Strategy](../08-development/TESTING_STRATEGY.md) |
| Approval | Not approved. Financial workflows are Conditional or Deferred; no payment provider is selected. |

## 2. Conventions

- Each workflow lists modules, API calls, transactions with their database operations, authorization, validation, side effects, failure recovery, and the requirements and acceptance criteria it serves.
- **TX** marks one database transaction. All transactions use READ COMMITTED with the lock order of [Database Design](../05-database/DATABASE_DESIGN.md) Section 9.3.
- "After commit" means an event recorded in the outbox in the same transaction and processed afterwards ([Integration Design](../04-system-architecture/INTEGRATION_DESIGN.md) Section 3.1).
- API paths are abbreviated without `/api/v1`.
- The diagrams were checked for structure by a script; they have not been rendered in a Mermaid viewer during this task.

## 3. State Models

The state models implement BA-005 SM-02 to SM-08. Each lifecycle is stored in its own column and recorded in `order_lifecycle_event` with the lifecycle name, so that order, payment, reservation, and fulfillment states are never merged (FR-ORD-006). A transition not listed is refused with 409 `INVALID_STATE` and changes nothing (AC-ORD-005).

### 3.1 Order (SM-02)

```mermaid
stateDiagram-v2
    [*] --> PLACED : order placed
    PLACED --> CONFIRMED : confirmation rule met
    PLACED --> EXPIRED : unpaid online deadline passed (conditional)
    PLACED --> CANCELLED : cancellation executed
    CONFIRMED --> IN_FULFILLMENT : preparation started
    CONFIRMED --> CANCELLED : cancellation executed
    IN_FULFILLMENT --> COMPLETED : delivered or collected
    IN_FULFILLMENT --> CANCELLED : before handover, or after failed delivery
    COMPLETED --> [*]
    CANCELLED --> [*]
    EXPIRED --> [*]
```

| Transition | Guard | Actor | Side effects in the same TX | After commit |
|---|---|---|---|---|
| → PLACED | Placement validation (WF-07) | Customer, guest | Reservations, history, audit | Confirmation notification |
| PLACED → CONFIRMED | Confirmation rule (FR-ORD-005): for cash on delivery and pay at pickup, acceptance; for online payment, Paid. Rule values Conditional on UBD-11, UBD-56 | System or `ORDER_MANAGE` | Fulfillment record created (AWAITING_PREPARATION) | Status notification |
| PLACED → EXPIRED | Online payment not Paid by `payment_deadline_at` (Conditional; never for cash on delivery or pay at pickup) | System job | Reservations released | Notification |
| → CANCELLED | No stock deducted, or failed delivery with goods not delivered | `CANCELLATION_DECIDE` | Release unconsumed reservations; fulfillment CANCELLED; pickup code invalidated | Notification |
| IN_FULFILLMENT → COMPLETED | Fulfillment DELIVERED or COLLECTED | System | Completion time | Notification |

### 3.2 Payment (SM-03, Conditional)

```mermaid
stateDiagram-v2
    [*] --> AWAITING_PAYMENT : order placed with a payable method
    [*] --> NOT_REQUIRED : no payment due
    AWAITING_PAYMENT --> PENDING_VERIFICATION : provider reports or staff records
    AWAITING_PAYMENT --> PAID : verified
    AWAITING_PAYMENT --> NOT_REQUIRED : order cancelled before payment
    PENDING_VERIFICATION --> PAID : verified amount and currency
    PENDING_VERIFICATION --> FAILED : verification failed
    FAILED --> PENDING_VERIFICATION : retry
    FAILED --> NOT_REQUIRED : order cancelled
    PAID --> PARTLY_REFUNDED : partial refund completed
    PAID --> REFUNDED : full refund completed
    PARTLY_REFUNDED --> PARTLY_REFUNDED : further partial refund
    PARTLY_REFUNDED --> REFUNDED : remaining refunded
    NOT_REQUIRED --> [*]
    REFUNDED --> [*]
```

Release 1 implements only the states reachable without a provider: AWAITING_PAYMENT for cash on delivery and pay at pickup, PAID when staff record the collection (Conditional on UBD-19 and FR-PAY-011), and NOT_REQUIRED on cancellation before payment. Online payment states and refunds are Deferred to Milestone 6. Dispatch and pickup handover check payment as required by FR-PUP-007 and AC-PAY-006.

### 3.3 Inventory Reservation (SM-04)

```mermaid
stateDiagram-v2
    [*] --> ACTIVE : reserved at placement
    ACTIVE --> CONSUMED : dispatch or collection
    ACTIVE --> RELEASED : cancellation or expiry
    CONSUMED --> [*]
    RELEASED --> [*]
```

Both end states are terminal (NFR-INT-005). Each transition is a conditional update `WHERE state = 'ACTIVE'` together with the balance update and movement. Late payment never reactivates a released reservation (FR-INV-023).

### 3.4 Delivery (SM-05)

```mermaid
stateDiagram-v2
    [*] --> AWAITING_PREPARATION : order confirmed
    AWAITING_PREPARATION --> PREPARED : items picked and packed
    PREPARED --> ASSIGNED : delivery party assigned
    ASSIGNED --> OUT_FOR_DELIVERY : dispatched, stock deducted once
    OUT_FOR_DELIVERY --> DELIVERED : delivery confirmed
    OUT_FOR_DELIVERY --> FAILED : failed attempt recorded with reason
    FAILED --> OUT_FOR_DELIVERY : rescheduled, no new deduction
    FAILED --> RETURNED_TO_BUSINESS : order cancelled, package received back
    AWAITING_PREPARATION --> CANCELLED : order cancelled
    PREPARED --> CANCELLED : order cancelled
    ASSIGNED --> CANCELLED : order cancelled
    DELIVERED --> [*]
    RETURNED_TO_BUSINESS --> [*]
    CANCELLED --> [*]
```

### 3.5 Pickup (SM-06)

```mermaid
stateDiagram-v2
    [*] --> AWAITING_PREPARATION : order confirmed
    AWAITING_PREPARATION --> READY_FOR_PICKUP : items set aside, code issued
    READY_FOR_PICKUP --> COLLECTED : code verified, collection confirmed
    READY_FOR_PICKUP --> UNCOLLECTED : event defined by BA-A04
    READY_FOR_PICKUP --> CANCELLED : order cancelled
    UNCOLLECTED --> COLLECTED : code verified, collection confirmed
    UNCOLLECTED --> RETURNED_TO_STOCK : staff review cancels the order
    AWAITING_PREPARATION --> CANCELLED : order cancelled
    COLLECTED --> [*]
    RETURNED_TO_STOCK --> [*]
    CANCELLED --> [*]
```

The event that moves an order to UNCOLLECTED is not defined (BA-A04); it is implemented as a staff action recorded with the first reminder once BA-A04 is decided. There is no automatic transition based on time and no automatic cancellation (FR-PUP-010).

### 3.6 Cancellation Request

```mermaid
stateDiagram-v2
    [*] --> REQUESTED : customer, guest, or support requests
    REQUESTED --> APPROVED : staff approve with reason, cancellation executed
    REQUESTED --> REJECTED : staff reject with reason
    APPROVED --> [*]
    REJECTED --> [*]
```

A request changes nothing until decided (FR-RET-002) and is refused once stock has been deducted (FR-RET-003). Staff cancellation after a failed delivery or an uncollected review creates the same record with requester type STAFF.

### 3.7 Return (SM-07)

```mermaid
stateDiagram-v2
    [*] --> REQUESTED : return requested for a delivered or collected order
    REQUESTED --> APPROVED : eligible, decided with reason
    REQUESTED --> REJECTED : not eligible, decided with reason
    APPROVED --> GOODS_RECEIVED : goods received, held for inspection
    GOODS_RECEIVED --> ASSESSED : every unit classified
    REJECTED --> [*]
    ASSESSED --> [*]
```

Eligibility rules are Conditional on UBD-20. Approval alone changes no stock and no payment (AC-RET-004).

### 3.8 Refund (SM-08, Deferred)

```mermaid
stateDiagram-v2
    [*] --> REQUESTED : refund requested
    REQUESTED --> APPROVED : approved by a second person
    REQUESTED --> REJECTED : rejected with reason
    APPROVED --> IN_PROCESS : executed by a third person
    IN_PROCESS --> COMPLETED : provider or staff confirms
    IN_PROCESS --> FAILED : execution failed
    FAILED --> IN_PROCESS : retried
    COMPLETED --> [*]
    REJECTED --> [*]
```

Built in Milestone 6 through the approval module with `distinct_executor_required` set (three people, PG-REF). The refundable amount never exceeds the amount paid minus earlier refunds (FR-PAY-020).

## 4. Workflows

### WF-01 Customer Registration and Authentication

```mermaid
sequenceDiagram
    actor C as Customer
    participant SF as Storefront
    participant ID as identity
    participant DB as PostgreSQL
    C->>SF: submit registration form
    SF->>ID: POST /store/auth/registrations
    ID->>DB: TX insert customer_account (Argon2id hash), audit
    ID-->>SF: 202 neutral response
    C->>SF: sign in
    SF->>ID: POST /store/auth/sessions
    ID->>DB: TX check request_throttle, verify hash, create session
    alt valid
        ID-->>SF: 204, new __Host-sf_session cookie
    else invalid
        ID->>DB: TX increment throttle, security event
        ID-->>SF: 401 neutral problem
    end
```

| Aspect | Design |
|---|---|
| Modules | `identity`, `audit` |
| API | `POST /store/auth/registrations`, `POST /store/auth/sessions`, `DELETE /store/auth/sessions/current`, `POST /store/auth/recovery-requests`, `POST /store/auth/recovery-completions` |
| Transactions | One TX per step; registration inserts the account; sign-in updates throttle counters and inserts the session row |
| Authorization | Public, throttled |
| Validation | Email format; password rules (TGT-21, proposed); duplicate email produces the same neutral response (AC-SEC-001) |
| Side effects | Notice to an existing address holder and verification messages once a channel exists (UBD-25) |
| Failure recovery | A failed send lets the user request again within limits |
| Requirements | FR-ACC-001 to FR-ACC-004, NFR-SEC-001 to NFR-SEC-006; AC-SEC-001 to AC-SEC-006; UC-ACC-001, UC-ACC-002 |

### WF-02 Staff Authentication and Authorization

| Aspect | Design |
|---|---|
| Modules | `identity`, `access`, `audit` |
| API | `POST /admin/auth/sessions` (password), `POST /admin/auth/sessions/current/second-factor` (TOTP when required), `GET /admin/me` (profile and permission set), `DELETE /admin/auth/sessions/current` |
| Transactions | Sign-in TX checks throttle and password and creates a session in state "second factor pending" when the staff member holds a sensitive permission and the second factor is enabled; second TX completes it |
| Authorization | Each administrative request: staff principal, active account, unchanged permission version, then the operation's permission and object rules |
| Validation | Account ACTIVE; second factor code within the allowed time step window; replay of the same TOTP step refused |
| Side effects | Security events for failures; staff failures raise alerts per TGT-17 (proposed) |
| Failure recovery | Disabled account or role change ends sessions on the next request (AC-SEC-012) |
| Requirements | FR-STA-001, FR-STA-006, FR-ADM-001, NFR-SEC-008, NFR-SEC-011; AC-SEC-007, AC-SEC-008, AC-SEC-012, AC-SEC-017; UC-STA-001 |

### WF-03 Guest Order Verification

```mermaid
sequenceDiagram
    actor G as Guest
    participant SF as Storefront
    participant ORD as ordering
    participant ID as identity
    participant NS as notification sender
    participant DB as PostgreSQL
    G->>SF: order reference and contact detail
    SF->>ORD: POST /store/guest-access/challenges
    ORD->>DB: TX find order by reference, compare contact (constant time)
    alt match and within limits
        ORD->>ID: issue(GUEST_ORDER_ACCESS, order)
        ID->>DB: insert verification_challenge (HMAC only)
        ID->>NS: after commit, send code to the recorded contact
    else no match or limit reached
        ORD->>ORD: create random handle that never verifies
    end
    ORD-->>SF: 202 with opaque handle (same response in both cases)
    G->>SF: enter code
    SF->>ORD: POST /store/guest-access/verifications
    ORD->>ID: verify(handle, code)
    ID->>DB: TX conditional update consumed_at where unused, unexpired, under limit
    alt verified
        ORD-->>SF: 204, session rotated with guestOrderScope (30 minutes, proposed)
    else not verified
        ORD-->>SF: 400 neutral problem
    end
```

| Aspect | Design |
|---|---|
| Modules | `ordering`, `identity`, `notification` |
| Transactions | Challenge issue TX; verification TX (single conditional update increments failures or consumes) |
| Authorization | Public, throttled per order and per source |
| Validation | Normalized reference and contact; limits of TGT-18 (proposed) |
| Side effects | Code sent through the channel adapter (Conditional on UBD-25) |
| Failure recovery | Expired or exhausted challenge: request a new one within limits |
| Requirements | FR-ACC-009, FR-ACC-011, NFR-SEC-033, OP-10; AC-SEC-014 to AC-SEC-016; UC-ORD-002 |

### WF-04 Product Publication

| Aspect | Design |
|---|---|
| Modules | `catalog`, `inventory` (read), `audit` |
| API | `POST /admin/products`, `PUT /admin/products/{id}` (If-Match), `POST /admin/products/{id}/media`, `POST /admin/products/{id}/publication`, `POST /admin/products/{id}/withdrawal`, `POST /admin/products/{id}/archival` |
| Transactions | Edit TX: product, translations, options, SKUs with optimistic lock; publication TX: completeness check and state DRAFT or WITHDRAWN → PUBLISHED |
| Authorization | `CATALOG_MANAGE`; price fields need `PRICE_CHANGE` |
| Validation | Minimum information in both languages per UBD-41 once defined (FR-CAT-007, AC-CAT-002); at least one active SKU with a price; unique SKU codes |
| Side effects | `ProductPublished` event; storefront cache revalidation by tag |
| Failure recovery | Version conflict 412 returns the current version for the editor to reload |
| Requirements | FR-CAT-001 to FR-CAT-011, FR-LOC-006; AC-CAT-001 to AC-CAT-005; UC-CAT-001 to UC-CAT-003 |

### WF-05 Goods Receiving

| Aspect | Design |
|---|---|
| Modules | `inventory`, `audit` |
| API | `POST /admin/goods-receipts` (Idempotency-Key), `PUT /admin/goods-receipts/{id}`, `POST /admin/goods-receipts/{id}/confirmation` |
| Transactions | Draft TX; confirmation TX: lock receipt, conditional update DRAFT → CONFIRMED, for each line in ascending SKU order increment `sellable` (good units) and `damaged`, insert RECEIPT movements |
| Authorization | `INVENTORY_RECEIVE` |
| Validation | Counted quantities, damaged ≤ counted, stated versus counted differences require a note (FR-SUP-004, AC-RCV-003) |
| Side effects | Low-stock alerts recalculated |
| Failure recovery | Second or concurrent confirmation: 409 without effect (AC-RCV-002) |
| Requirements | FR-SUP-001 to FR-SUP-005, FR-INV-003; AC-RCV-001 to AC-RCV-003; UC-INV-001 |

### WF-06 Online Stock Allocation Transfer

| Aspect | Design |
|---|---|
| Modules | `inventory`, `approval` (when configured), `audit` |
| API | `POST /admin/allocation-transfers`, `POST /admin/approvals/{id}/decision`, `POST /admin/approvals/{id}/execution` |
| Transactions | Without required approval: one TX locking the balance, checking available for transfers out, writing TRANSFER_IN or TRANSFER_OUT; with approval: request TX, decision TX, execution TX |
| Authorization | `TRANSFER_REQUEST`, `TRANSFER_RECORD`, `TRANSFER_APPROVE` |
| Validation | A transfer out never exceeds available (AC-INV-006); policy for approval unset → refused until UBD-61 is decided |
| Side effects | Availability on the storefront changes immediately |
| Failure recovery | Insufficient available stock: 409 |
| Requirements | FR-INV-007, FR-INV-008, OP-08; AC-INV-005, AC-INV-006; UC-INV-002 |

### WF-07 Order Placement

```mermaid
sequenceDiagram
    actor C as Customer or guest
    participant SF as Storefront
    participant ORD as ordering
    participant CRT as cart
    participant CAT as catalog
    participant CFG as configuration
    participant INV as inventory
    participant DB as PostgreSQL
    C->>SF: place order
    SF->>ORD: POST /store/orders with Idempotency-Key
    ORD->>DB: BEGIN; insert idempotency_record
    ORD->>CRT: load cart lines
    ORD->>CAT: validate SKUs purchasable and current prices
    ORD->>CFG: validate fulfillment method, service area or pickup location, delivery charge, payment method, terms
    ORD->>DB: insert customer_order, order_line, order_address, order_payment
    loop each line in ascending sku_id
        ORD->>INV: reserve(line)
        INV->>DB: conditional UPDATE inventory_balance; insert reservation and RESERVE movement
    end
    alt all reserved
        ORD->>DB: history, audit, outbox event, clear cart, complete idempotency; COMMIT
        ORD-->>SF: 201 with order reference
    else any line short or validation failed
        ORD->>DB: ROLLBACK (nothing kept)
        ORD-->>SF: 409 or 422 problem naming the lines
    end
```

| Aspect | Design |
|---|---|
| Modules | `ordering` (owner), `cart`, `catalog`, `configuration`, `inventory`, `identity`, `audit`; `notification` after commit |
| Transactions | One TX for everything shown; isolation READ COMMITTED; `lock_timeout` 5 s |
| Authorization | Signed-in customer (order linked to the account) or guest (order without account); the cart must belong to the caller |
| Validation | Authoritative server-side checks of every value; price changes since the cart was viewed are reported and the order is not placed until the customer confirms the new total (FR-CHK-003, AC-CHK-004); no discount (FR-CHK-020) |
| Policy gates | Delivery charge unset (UBD-14), no approved payment method (UBD-11), terms required but unpublished (UBD-29), service area or pickup location not configured: placement refused with `POLICY_NOT_CONFIGURED` before any write (AC-CHK-006) |
| Side effects after commit | Order confirmation notification in the order's language (FR-NOT-001, AC-NOT-001); staff alert |
| Failure recovery | Lost response: the client resubmits with the same key and receives the same order (AC-ORD-003); crash before commit leaves nothing (AC-ORD-001) |
| Requirements | FR-CHK-006 to FR-CHK-019, FR-ORD-001 to FR-ORD-003, FR-INV-015, FR-INV-016, NFR-REL-001, NFR-REL-002, OP-01; AC-ORD-001 to AC-ORD-003, AC-INV-003, AC-CHK-001 to AC-CHK-004; UC-CHK-001 to UC-CHK-003 |

### WF-08 Concurrent Stock Reservation

Fifty customers order the last ten units (AC-INV-002, WP-C):

```mermaid
sequenceDiagram
    participant T1 as Placement 1
    participant T2 as Placement 2
    participant BAL as inventory_balance row
    T1->>BAL: UPDATE reserved + 1 WHERE sellable - reserved >= 1
    Note over BAL: row locked by T1 until commit
    T2->>BAL: same UPDATE (waits for the row lock)
    T1->>BAL: COMMIT (reserved 10 of 10)
    BAL-->>T2: re-evaluates condition on the new row version: 0 rows
    T2->>T2: raise INSUFFICIENT_STOCK, ROLLBACK
```

PostgreSQL re-checks the `WHERE` condition against the latest committed row after the lock wait (READ COMMITTED update semantics), so exactly as many placements succeed as there are available units, and the rest fail without partial effects. Multi-item placements lock balances in ascending SKU order, so two placements over the same SKUs cannot deadlock on balances; any deadlock elsewhere is retried (Database Design Section 9.6). Requirements: FR-INV-016, NFR-INT-002, OP-02.

### WF-09 Duplicate Order Submission

```mermaid
sequenceDiagram
    participant R1 as Request 1 (key K)
    participant R2 as Request 2 (key K)
    participant DB as PostgreSQL
    R1->>DB: BEGIN; INSERT idempotency_record (scope, K)
    R2->>DB: BEGIN; INSERT idempotency_record (scope, K)
    Note over DB: R2 waits on the unique index
    R1->>DB: place order; complete record (201, order id); COMMIT
    DB-->>R2: unique violation
    R2->>DB: ROLLBACK; read committed record for (scope, K)
    alt same request hash
        R2->>R2: return 201 with the same order
    else different body
        R2->>R2: return 422 IDEMPOTENCY_KEY_REUSED
    end
```

The scope is the session (guest) or the customer identifier, so a key cannot reveal another person's order. The frontend creates the key when the review step opens and keeps it until the result is shown (NFR-USA-005). Requirements: FR-CHK-018, NFR-REL-002, NFR-REL-003; AC-ORD-002, AC-ORD-003.

### WF-10 Cancellation Before Fulfillment

```mermaid
sequenceDiagram
    actor C as Customer
    actor M as Order Manager
    participant AS as aftersales
    participant ORD as ordering
    participant FUL as fulfillment
    participant INV as inventory
    participant DB as PostgreSQL
    C->>AS: POST /store/orders/{ref}/cancellation-requests
    AS->>DB: TX insert cancellation_request REQUESTED (order unchanged)
    M->>AS: POST /admin/cancellation-requests/{id}/decision (approve, reason)
    AS->>DB: BEGIN; lock customer_order FOR UPDATE
    AS->>ORD: check state allows cancellation (no deduction yet)
    AS->>FUL: cancel fulfillment, invalidate pickup code
    AS->>INV: release ACTIVE reservations of the order
    INV->>DB: conditional updates, RELEASE movements
    AS->>ORD: order CANCELLED, history, payment NOT_REQUIRED if unpaid
    AS->>DB: request APPROVED, audit, outbox event; COMMIT
```

| Aspect | Design |
|---|---|
| Modules | `aftersales` (owner), `ordering`, `fulfillment`, `inventory`, `audit` |
| Transactions | Request TX; decision TX as shown |
| Authorization | Request: order owner or verified guest scope or `SUPPORT_HANDLE`; decision: `CANCELLATION_DECIDE` |
| Validation | No request once stock is deducted (FR-RET-003, AC-CAN-003); reason required for decisions (AC-CAN-005); one open request per order |
| Side effects | Notification (AC-NOT-005); refund start for paid orders is Deferred (FR-RET-006, AC-CAN-006) |
| Failure recovery | Dispatch committed first: the decision TX sees IN_FULFILLMENT with deduction and returns 409 (AC-CAN-004) |
| Requirements | FR-RET-001 to FR-RET-006, FR-INV-018, NFR-REL-006, OP-03; AC-CAN-001 to AC-CAN-005, AC-INV-012; UC-ORD-003, UC-CAN-001 |

### WF-11 Delivery Dispatch

```mermaid
sequenceDiagram
    actor M as Order Manager
    participant FUL as fulfillment
    participant ORD as ordering
    participant INV as inventory
    participant DB as PostgreSQL
    M->>FUL: POST /admin/fulfillments/{id}/dispatch
    FUL->>DB: BEGIN; lock customer_order, then fulfillment FOR UPDATE
    FUL->>FUL: guard state ASSIGNED, stock_deducted_at null, payment rule
    FUL->>DB: insert delivery_attempt 1
    FUL->>INV: consume reservations of the order
    INV->>DB: reservations ACTIVE to CONSUMED; sellable and reserved minus q; DEDUCT movements
    FUL->>DB: fulfillment OUT_FOR_DELIVERY, stock_deducted_at = now()
    FUL->>ORD: order IN_FULFILLMENT if not already, history
    FUL->>DB: audit, outbox event; COMMIT
```

| Aspect | Design |
|---|---|
| Modules | `fulfillment` (owner), `inventory`, `ordering`, `audit` |
| Preparation and assignment | `POST /admin/fulfillments/{id}/preparation` (AWAITING_PREPARATION → PREPARED), `POST /admin/fulfillments/{id}/assignment` (PREPARED → ASSIGNED, `delivery_assignment` current row) |
| Authorization | `FULFILLMENT_MANAGE` |
| Validation | Payment rule before dispatch (AC-PAY-006, Conditional); assignment to an active party |
| Side effects | Delivery notification (FR-NOT-004) |
| Failure recovery | Concurrent dispatch: the second TX sees OUT_FOR_DELIVERY and returns 409; the movement unique key is a second barrier (AC-DLV-003) |
| Requirements | FR-DLV-002 to FR-DLV-006, FR-INV-021, NFR-INT-004, OP-04; AC-DLV-001 to AC-DLV-003, AC-DLV-009; UC-FUL-001 to UC-FUL-003 |

### WF-12 Failed Delivery and Rescheduling

```mermaid
sequenceDiagram
    actor M as Order Manager
    participant FUL as fulfillment
    participant AS as aftersales
    participant INV as inventory
    participant DB as PostgreSQL
    M->>FUL: POST /admin/fulfillments/{id}/delivery-outcome (FAILED, reason)
    FUL->>DB: TX lock order and fulfillment; attempt outcome FAILED; state FAILED
    alt reschedule
        M->>FUL: POST /admin/fulfillments/{id}/reschedule
        FUL->>DB: TX attempt review RESCHEDULE; new attempt; state OUT_FOR_DELIVERY; no stock change
    else cancel
        M->>AS: POST /admin/orders/{ref}/cancellation (source FAILED_DELIVERY, reason)
        AS->>DB: TX order CANCELLED; review CANCEL_ORDER; fulfillment stays FAILED until goods return
        M->>INV: POST /admin/returned-goods (source FAILED_DELIVERY)
        INV->>DB: TX returned_goods_item; returned_pending plus q; RETURN_RECEIVED movement; fulfillment RETURNED_TO_BUSINESS
    end
```

| Aspect | Design |
|---|---|
| Rules | Redelivery of the same dispatched goods never deducts again because `stock_deducted_at` is already set and reservations are consumed. Rescheduling limits wait for UBD-19 (FR-DLV-009, AC-DLV-007); until set, staff decide each time. Goods returned from a failed delivery are held for inspection, not added to sellable (AC-DLV-006) |
| Authorization | `FULFILLMENT_MANAGE`; cancellation `CANCELLATION_DECIDE`; receipt `INVENTORY_INSPECT` |
| Side effects | Notifications; cash and refund handling for cash on delivery Conditional on UBD-19, UBD-21 |
| Requirements | FR-DLV-008 to FR-DLV-010, FR-RET-005, OP-06; AC-DLV-005 to AC-DLV-007; UC-FUL-005 |

### WF-13 Store Pickup Collection

```mermaid
sequenceDiagram
    actor S as Store Staff
    participant FUL as fulfillment
    participant INV as inventory
    participant ORD as ordering
    participant DB as PostgreSQL
    S->>FUL: POST /admin/pickups/code-verifications (code, optional order)
    FUL->>DB: TX find live code by HMAC; count failure per order and staff session
    alt code matches a READY or UNCOLLECTED order
        FUL-->>S: order summary, lines, payment state
        S->>FUL: POST /admin/pickups/{fulfillmentId}/collection (verification token)
        FUL->>DB: BEGIN; lock order, fulfillment, pickup_authorization
        FUL->>FUL: guard state, consumed_at null, payment established
        FUL->>INV: consume reservations
        INV->>DB: DEDUCT movements, balances
        FUL->>DB: consumed_at, COLLECTED, stock_deducted_at
        FUL->>ORD: order COMPLETED, history
        FUL->>DB: audit, outbox event; COMMIT
    else already collected
        FUL-->>S: 409 ALREADY_COLLECTED with date and staff
    else no match
        FUL-->>S: 400 CODE_NOT_MATCHED; flag after 5 failures (TGT-20, proposed)
    end
```

| Aspect | Design |
|---|---|
| Ready for pickup | `POST /admin/fulfillments/{id}/ready` generates the code (Security Architecture Section 8) in the same TX as the state change; customer notified after commit (FR-NOT-005) |
| Verification token | A short-lived token returned by the verification step and bound to the staff session and order, so the collection request cannot be sent for a different order |
| Authorization | `PICKUP_HANDOVER`; preparation and readiness `FULFILLMENT_MANAGE` |
| Uncollected orders | Listed by waiting time (FR-PUP-009); reminders through `POST /admin/pickups/{id}/reminders`; review decisions keep waiting or cancel through `aftersales`. There is no automatic deadline, cancellation, or expiry |
| Requirements | FR-PUP-001 to FR-PUP-012, FR-INV-021, FR-INV-022, OP-05; AC-PUP-001 to AC-PUP-008; UC-FUL-006 to UC-FUL-008 |

### WF-14 Return Inspection

```mermaid
sequenceDiagram
    actor I as Inventory Manager
    participant AS as aftersales
    participant INV as inventory
    participant DB as PostgreSQL
    I->>AS: POST /admin/returns/{id}/goods-receipt (lines, quantities)
    AS->>DB: TX returned_goods_item rows; return GOODS_RECEIVED
    AS->>INV: receive returned (returned_pending plus q, RETURN_RECEIVED)
    I->>AS: POST /admin/returned-goods/{id}/inspection (sellable, damaged, note)
    AS->>DB: BEGIN; lock returned_goods_item
    AS->>INV: classify (returned_pending minus q; sellable or damaged plus q; INSPECTED movements)
    AS->>DB: inspection recorded; return ASSESSED when all items inspected; audit; COMMIT
```

| Aspect | Design |
|---|---|
| Rules | Returned units are never sellable before inspection (FR-INV-014, AC-RET-002); classification must account for every unit (constraint); a return is not a refund (FR-RET-011) |
| Authorization | Decision `RETURN_DECIDE` (holder pending UBD-27); receipt and inspection `INVENTORY_INSPECT` |
| Eligibility | Conditional on UBD-20 |
| Requirements | FR-RET-007 to FR-RET-012, FR-INV-014, OP-07; AC-RET-001 to AC-RET-005; UC-ORD-004, UC-RET-001, UC-RET-002 |

### WF-15 Inventory Discrepancy Resolution

```mermaid
sequenceDiagram
    actor I as Inventory Manager
    participant INV as inventory
    participant AP as approval
    actor B as Approver
    participant DB as PostgreSQL
    I->>INV: POST /admin/stock-counts (sku, counted)
    INV->>DB: TX snapshot recorded sellable and reserved; discrepancy OPEN; balances unchanged
    opt sales hold approved by the business (BA-A05)
        I->>INV: POST /admin/sales-holds
        INV->>DB: TX on_sales_hold true; sales_hold row; audit
    end
    I->>INV: POST /admin/stock-adjustments (delta, reason, count)
    INV->>AP: request STOCK_ADJUSTMENT
    B->>AP: POST /admin/approvals/{id}/decision (approve)
    I->>AP: POST /admin/approvals/{id}/execution
    AP->>INV: execute adjustment
    alt keeps sellable at or above reserved
        INV->>DB: ADJUSTMENT movement; adjustment EXECUTED; count RESOLVED
    else would break reservations
        INV->>DB: adjustment BLOCKED_BY_RESERVATIONS; order exception for staff
    end
```

Staff resolve affected orders by decision (cancellation with reason, or waiting for stock) before the adjustment can execute. The system never cancels reservations or chooses orders. Requirements: FR-INV-009 to FR-INV-012, FR-INV-024, NFR-INT-009, NFR-INT-010; AC-INV-007 to AC-INV-010, AC-ORD-009; UC-INV-003 to UC-INV-005.

### WF-16 Sensitive Operation Approval and Execution

```mermaid
sequenceDiagram
    actor R as Requester
    actor A as Approver
    actor E as Executor
    participant AP as approval
    participant MOD as owning module executor
    participant DB as PostgreSQL
    R->>AP: request (operation type, proposal, reason)
    AP->>DB: TX approval_request PENDING with proposal hash; audit
    A->>AP: decision approve
    AP->>AP: approver holds approve permission and is not the requester
    AP->>DB: TX APPROVED (CHECK constraint repeats the rule); audit
    E->>AP: execute
    AP->>AP: executor holds execute permission, is not the approver, and not the requester when required
    AP->>DB: BEGIN; lock approval_request; state APPROVED
    AP->>MOD: execute(stored proposal)
    MOD->>DB: module changes
    AP->>DB: EXECUTED; audit; COMMIT
```

| Aspect | Design |
|---|---|
| Rules | No self-approval, no approver execution, no emergency bypass; the oversight arrangement (FR-STA-008) is the only exception, Conditional on BA-A02, flagged on each use |
| Failure recovery | Executor refusal rolls back and leaves the request APPROVED with the refusal shown; a second execution of an EXECUTED request does nothing |
| Requirements | FR-STA-003, FR-STA-005, FR-STA-007, FR-STA-008, FR-INV-010, NFR-SEC-017, OP-09; AC-SEC-010, AC-SEC-011, AC-SEC-013, AC-AUD-003; UC-STA-004 |

### WF-17 Notification Failure and Retry

| Aspect | Design |
|---|---|
| Modules | `notification` and the publishing module |
| Flow | Business TX commits with the outbox row → listener creates notification rows (dedup key) → dispatcher sends → SENT or FAILED with category (diagram in [Integration Design](../04-system-architecture/INTEGRATION_DESIGN.md) Section 6) |
| Retry | Automatic retries only under an approved policy (`notification.retry` setting); otherwise failures stay visible to staff, who may resend manually (FR-NOT-013) |
| Guarantees | The business change is never reversed (FR-NOT-012); a listener crash leaves the outbox row incomplete and it is resubmitted (AC-AVL-003); duplicate delivery of an event creates no second notification (FR-NOT-011) |
| Requirements | FR-NOT-008, FR-NOT-011 to FR-NOT-013, NFR-REL-011; AC-NOT-002, AC-AVL-002, AC-AVL-003 |

### WF-18 Initial Inventory Migration

| Aspect | Design |
|---|---|
| Modules | `setup` (owner), `catalog`, `inventory`, `approval`, `audit` |
| API | `POST /admin/import-batches` (CSV or manual), `GET /admin/import-batches/{id}` (row errors), `POST /admin/import-batches/{id}/submission`, approval endpoints, `POST /admin/approvals/{id}/execution` |
| Transactions | Validation TX per batch; application TX through the IMPORT_APPLY executor: catalog rows (Draft) or OPENING movements and balances |
| Authorization | `MIGRATION_IMPORT`; approval `MIGRATION_APPROVE` by another person |
| Validation | Strict CSV parsing, duplicate detection, counted and allocation quantities non-negative, allocation not above counted |
| Failure recovery | Errors keep the batch unapplied; re-import of an applied file has no effect (AC-MIG-005) |
| Requirements | FR-MIG-001 to FR-MIG-008, OP-12; AC-MIG-001 to AC-MIG-005, AC-LCH-005; UC-MIG-001; [Migration Strategy](../05-database/MIGRATION_STRATEGY.md) Part B |

## 5. Conditional Payment Workflows

| Workflow | Status | Design boundary |
|---|---|---|
| Online payment and verification | Deferred (UBD-11, UBD-10, UBD-57) | [Integration Design](../04-system-architecture/INTEGRATION_DESIGN.md) Section 7; 15-minute unpaid reservation only for online payment (Conditional) |
| Cash on delivery and pay at pickup recording | Conditional (UBD-19, FR-PAY-011) | Staff record collection; payment PAID; no expiry of the order or reservation (FR-INV-020) |
| Refund | Deferred (UBD-21, UBD-44) | SM-08 through the approval module, three people |
| Reconciliation, tax, invoices | Deferred (UBD-22, UBD-23, UBD-46) | Candidate tables only |

## 6. Traceability of Critical Operations

| Requirement | Use case | Screen | API | Application service | Transaction | Acceptance |
|---|---|---|---|---|---|---|
| FR-CHK-017 | UC-CHK-003 | SCR-S-008 | `POST /store/orders` | `OrderPlacementService.place` | WF-07 | AC-ORD-001, AC-INV-002 |
| FR-ACC-009 | UC-ORD-002 | SCR-S-017 | `POST /store/guest-access/verifications` | `GuestAccessService.verify` | WF-03 | AC-SEC-014 |
| FR-DLV-005 | UC-FUL-003 | SCR-A-014 | `POST /admin/fulfillments/{id}/dispatch` | `DispatchService.dispatch` | WF-11 | AC-DLV-002, AC-DLV-003 |
| FR-PUP-006 | UC-FUL-007 | SCR-A-016 | `POST /admin/pickups/{id}/collection` | `PickupService.confirmCollection` | WF-13 | AC-PUP-002, AC-PUP-004 |
| FR-RET-004 | UC-CAN-001 | SCR-A-017 | `POST /admin/cancellation-requests/{id}/decision` | `CancellationService.decide` | WF-10 | AC-CAN-001, AC-CAN-004 |
| FR-RET-010 | UC-RET-002 | SCR-A-019 | `POST /admin/returned-goods/{id}/inspection` | `ReturnInspectionService.inspect` | WF-14 | AC-RET-002, AC-RET-003 |
| FR-INV-010 | UC-INV-003 | SCR-A-010 | `POST /admin/approvals/{id}/execution` | `ApprovalService.execute` | WF-16 | AC-SEC-010, AC-INV-008 |
| FR-INV-012 | UC-INV-005 | SCR-A-011 | `POST /admin/stock-counts` | `StockCountService.record` | WF-15 | AC-INV-009 |
| FR-MIG-006 | UC-MIG-001 | SCR-A-029 | `POST /admin/import-batches/{id}/submission` | `ImportService.submit` | WF-18 | AC-MIG-002 |

## 6A. Order and Reservation Workflows as Implemented (Task 16A)

Task 16A implements WF-07 (order placement), WF-08 (concurrent reservation), WF-09 (duplicate submission), the SM-04 reservation model, and the SM-02 transition PLACED to CONFIRMED. Details are in [TASK_16A_BACKEND_IMPLEMENTATION_REPORT.md](../08-development/TASK_16A_BACKEND_IMPLEMENTATION_REPORT.md) Sections 8 to 11.

Owner decisions of 2026-12-08 applied to these workflows:

| Item | Decision | Effect on the workflows |
|---|---|---|
| UBD-14 | Free delivery | The WF-07 policy gate "delivery charge unset" no longer applies: delivery orders record USD 0.00 |
| UBD-56 | Staff confirm | Cash-on-delivery and pay-at-pickup orders stay PLACED until a staff member with `ORDER_MANAGE` confirms them (EP-ORD-07). There is no automatic confirmation |
| UBD-58 | 30 days, merge at sign-in | Carts unchanged for 30 days are deleted; a guest cart is merged into the account cart at sign-in |
| Contact | Name and phone | No email is collected at checkout |

Differences from Sections 3 and 4:

| # | Workflow | As designed | As implemented | Reason |
|---|---|---|---|---|
| 1 | WF-07, WF-08 | Conditional `UPDATE … WHERE sellable − reserved >= q` per line | All balances of the order are locked with `SELECT … FOR UPDATE` in ascending SKU order, every line is checked, then the reservations are written | Same guarantee. Every short line can be reported in one response, and nothing is written unless all lines fit |
| 2 | WF-07 | Notification after commit | The outbox message is written in the placement transaction by a synchronous listener; the worker delivers it after commit | The message exists exactly when the order does (ADR-007) |
| 3 | WF-07 | Notification to every customer | Only registered customers are emailed. Guests gave a phone number only, and the messaging channel is undecided (UBD-25) | Owner decision on contact details; UBD-25 |
| 4 | WF-08 | Deadlocks retried by the server | A lock timeout, deadlock, or serialization failure rolls back and answers 503 `TRY_AGAIN`. The client resubmits with the same idempotency key | The idempotency record rolls back with the order, so a client retry is safe and stays visible |
| 5 | Section 6 | `OrderPlacementService.place` | `CheckoutService.place` (ordering module) | Naming only |
| 6 | SM-02 | All transitions | Only placement and PLACED to CONFIRMED have workflows. The others are checked by the state machine (`OrderStates`) for the fulfillment and after-sales modules | Delivery, pickup, cancellation, and return workflows are outside Task 16A |
| 7 | SM-04 | Reservation created, consumed, or released | All three exist as services. Only creation is reachable from an endpoint until fulfillment and cancellation are built | As row 6 |

## 6B. Fulfillment, Delivery, and Pickup Workflows as Implemented (Task 17A)

Details: [TASK_17A_BACKEND_IMPLEMENTATION_REPORT.md](../08-development/TASK_17A_BACKEND_IMPLEMENTATION_REPORT.md) Sections 7 to 10.

| Ref | Item | As implemented | Not implemented |
|---|---|---|---|
| SM-02 | Order | CONFIRMED → IN_FULFILLMENT at the first preparation step; IN_FULFILLMENT → COMPLETED when delivered or collected and payment is PAID; history with actor | CANCELLED and EXPIRED (cancellation workflow, Task 18A) |
| SM-05 | Delivery | AWAITING_PREPARATION → PREPARED → ASSIGNED → OUT_FOR_DELIVERY → DELIVERED or FAILED; FAILED → OUT_FOR_DELIVERY (reschedule) | CANCELLED, RETURNED_TO_BUSINESS |
| SM-06 | Pickup | AWAITING_PREPARATION → READY_FOR_PICKUP → UNCOLLECTED (first reminder, BA-A04) → COLLECTED; READY_FOR_PICKUP → COLLECTED | CANCELLED, RETURNED_TO_STOCK |
| SM-04 | Reservation | ACTIVE → CONSUMED at dispatch (`DISPATCHED`) or collection (`COLLECTED`), all lines in one transaction, recorded in history | Release by cancellation (Task 18A) |
| Payment | AWAITING_PAYMENT → PAID | Recorded by staff at handover (EP-ORD-11), full amount once (UBD-19 minimal) | Partial payments, refunds, reconciliation |

**Workflow rules:**

- Fulfillment is created in the confirmation transaction; repeats are ignored; a recovery endpoint exists.
- Preparation is complete only when every line is prepared in full (no partial fulfillment or substitution).
- A failed delivery keeps the deduction. Rescheduling never deducts again.
- Pickup codes: 8 digits, shown only to the owning customer. 5 wrong codes lock the order for review. Collection needs a staff-bound token and records the collector's name (BA-A06).
- Uncollected orders wait without a deadline. Nothing is released automatically (FR-PUP-010).
- Guests cannot choose pickup until UBD-25 is decided (owner decision 2026-12-08).

## 6C. Cancellation, Returns, and Support Workflows as Implemented (Task 18A)

Details: [TASK_18A_BACKEND_IMPLEMENTATION_REPORT.md](../08-development/TASK_18A_BACKEND_IMPLEMENTATION_REPORT.md) Sections 7 to 10.

| Ref | Item | As implemented | Not implemented |
|---|---|---|---|
| SM-02 | Order | PLACED, CONFIRMED or IN_FULFILLMENT (before handover) → CANCELLED, with `closed_at` and reason; a cancelled failed delivery also ends CANCELLED | EXPIRED; cancellation of paid orders (owner decision until refunds exist) |
| SM-05 | Delivery | Before dispatch → CANCELLED; FAILED stays FAILED when cancelled (review CANCELLED) → RETURNED_TO_BUSINESS at the first receipt | — |
| SM-06 | Pickup | Before collection → CANCELLED (code invalidated); UNCOLLECTED → RETURNED_TO_STOCK (review CANCEL_ORDER) | — |
| SM-04 | Reservation | ACTIVE → RELEASED (`CANCELLED`, `UNCOLLECTED_CANCELLED`) once, in the cancellation transaction | — |
| Payment | AWAITING_PAYMENT → NOT_REQUIRED on cancellation | Refunds (UBD-21, UBD-44) |
| Cancellation request | REQUESTED → APPROVED (executed) or REJECTED, with reason | Guest requests (UBD-25) |
| Return | REQUESTED → APPROVED or REJECTED → GOODS_RECEIVED → ASSESSED | Return period (UBD-20), refunds, guest requests |
| Returned goods | Received into `returned_pending` → inspected into sellable and damaged | — |
| Inquiry | OPEN → IN_PROGRESS → CLOSED with outcome | Customer thread, escalation (owner decision) |

**Workflow rules:**

- A customer request changes nothing until a staff member with CANCELLATION_DECIDE approves it; the approval re-checks the order and is refused if it was handed over or paid in the meantime.
- After dispatch or collection, only the return route remains.
- A cancelled failed delivery restores nothing automatically: goods are received (possibly in parts) and only inspection makes units sellable.
- Returns are for completed orders; the requested total per line never exceeds what was supplied minus what is already claimed; a rejected return frees its units.
- No refund is recorded or simulated; a return leaves the payment unchanged.
- The customer is told when an order is cancelled (ORDER_CANCELLED with the staff reason). No message is sent for requests, rejections, returns or inquiries (no approved text).

## 7. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-06 | Initial workflows for Task 12. Not approved. |
| 1.1 | 2026-12-08 | Task 16A: Section 6A, order placement, reservation, and confirmation as implemented, with owner decisions UBD-14, UBD-56, UBD-58. Not approved. |
| 1.2 | 2026-12-08 | Task 17A: Section 6B, SM-02, SM-05, SM-06, SM-04 consumption and offline payment as implemented, with owner decisions UBD-19 (minimal), UBD-25 (interim), BA-A04, BA-A06. Not approved. |
| 1.3 | 2026-12-08 | Task 18A: Section 6C, cancellation, failed-delivery recovery, returns, returned goods, and inquiry workflows as implemented, with owner decisions of 2026-12-08. Not approved. |
