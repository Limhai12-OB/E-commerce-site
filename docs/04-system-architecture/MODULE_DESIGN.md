# Module Design

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | SA-002 |
| Title | Module Design and Project Structure |
| Version | 1.1 |
| Status | Draft — Pending Technical Design Review |
| Phase | Technical System Design (Task 12) |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e`; FR-001 v1.1 modules 01 to 17; NFR-MNT-001, NFR-MNT-004 |
| Related documents | [Architecture](ARCHITECTURE.md), [Security Architecture](SECURITY_ARCHITECTURE.md), [Data Dictionary](../05-database/DATA_DICTIONARY.md), [API Specification](../07-api/API_SPECIFICATION.md) |
| Approval | Not approved. Technical selections awaiting project owner review. |

## 2. Module Catalogue

The 17 functional modules of FR-001 Section 4 map to 16 backend modules plus a technical shared kernel. Closely related FR-001 modules are merged where they share data and transactions.

| FR-001 module | Backend module | Reason for merging or splitting |
|---|---|---|
| 01 Authentication and Customer Accounts | `identity` | Credentials, sessions, and verification challenges for both audiences live together |
| 02 Staff Management and Authorization | `access`, `approval` | Approval is used by inventory, setup, access itself, and later refunds, so it is a separate lower-level module |
| 03 Product Catalog | `catalog` | — |
| 04 Inventory Management, 05 Supplier and Goods Receiving | `inventory` | Receipts change stock in the same transaction as the ledger; supplier records are Release 2 (FR-SUP-006) |
| 06 Customer Storefront | No backend module | Read endpoints belong to `catalog` and `inventory`; tracking belongs to `ordering` |
| 07 Shopping Cart and Checkout | `cart`, `ordering` | The cart has its own lifecycle and holds no reservation; checkout creates the order, so it lives in `ordering` |
| 08 Order Management | `ordering` | — |
| 09 Home Delivery, 10 Store Pickup | `fulfillment` | One fulfillment record per order with a method-specific state machine |
| 11 Cancellation and Returns | `aftersales` | Both change orders, fulfillment, and stock after placement |
| 12 Customer Support | `support` | — |
| 13 Notifications | `notification` | — |
| 14 Administration and Reporting | `reporting`, `audit` | Reports are read-only; audit is a foundation used by every module |
| 15 Localization and Configuration | `configuration` (business settings); localization is a cross-cutting convention | Localized content is stored by the owning module |
| 16 Data Migration and Operational Setup | `setup` | Initial import with approval |
| 17 Payment and Currency Boundaries | `payment` (Deferred) and the payment state inside `ordering` | Only the order's payment state exists in Release 1 |

| Module | Name | Milestone | Status | May depend on |
|---|---|---|---|---|
| `shared` | Shared kernel | Task 13 | Selected | — |
| `audit` | Audit | Milestone 1 | Selected | `shared` |
| `approval` | Approval | Milestone 1 | Selected | `shared`, `audit` |
| `access` | Staff and authorization | Milestone 1 | Selected | `shared`, `audit`, `approval` |
| `identity` | Identity, customer accounts, and sessions | Milestone 1 | Selected | `shared`, `audit`, `access` |
| `configuration` | Business configuration | Milestone 1 | Selected | `shared`, `audit`, `access` |
| `catalog` | Product catalog | Milestone 2 | Selected | `shared`, `audit`, `access`, `configuration` |
| `inventory` | Inventory and receiving | Milestone 2 | Selected | `shared`, `audit`, `approval`, `access`, `configuration`, `catalog` |
| `setup` | Initial data setup | Milestone 2 | Selected | `shared`, `audit`, `approval`, `access`, `catalog`, `inventory` |
| `cart` | Shopping cart | Milestone 3 | Selected | `shared`, `identity`, `configuration`, `catalog`, `inventory` |
| `ordering` | Checkout and orders | Milestone 4 | Selected | `shared`, `audit`, `access`, `identity`, `configuration`, `catalog`, `inventory`, `cart` |
| `fulfillment` | Delivery and pickup | Milestone 4 | Selected | `shared`, `audit`, `access`, `configuration`, `inventory`, `ordering` |
| `aftersales` | Cancellation and returns | Milestone 5 | Selected | `shared`, `audit`, `approval`, `access`, `catalog`, `inventory`, `ordering`, `fulfillment` |
| `support` | Customer support | Milestone 5 | Selected | `shared`, `audit`, `access`, `identity`, `ordering` |
| `notification` | Notifications | Milestone 5 | Selected | `shared`, `audit`, `identity`, `configuration`, `ordering`, `fulfillment`, `aftersales`, `support` |
| `reporting` | Reporting | Milestone 5 | Selected | `shared`, `catalog`, `inventory`, `ordering`, `fulfillment`, `aftersales`, `approval` |
| `payment` | Payment and currency boundary | Milestone 6 | Deferred | `shared`, `audit`, `approval`, `access`, `ordering` |

## 3. Dependencies

### 3.1 Dependency Diagram

The diagram shows direct dependencies that are not already implied through another dependency; the table above lists every allowed dependency. Arrows point from a module to the module it uses. `shared` is used by all modules and is omitted.

```mermaid
flowchart BT
    shared["shared"]
    audit["audit"]
    approval["approval"]
    access["access"]
    identity["identity"]
    configuration["configuration"]
    catalog["catalog"]
    inventory["inventory"]
    setup["setup"]
    cart["cart"]
    ordering["ordering"]
    fulfillment["fulfillment"]
    aftersales["aftersales"]
    support["support"]
    notification["notification"]
    reporting["reporting"]
    payment["payment"]
    approval --> audit
    access --> approval
    identity --> access
    configuration --> access
    catalog --> configuration
    inventory --> catalog
    setup --> inventory
    cart --> identity
    cart --> inventory
    ordering --> cart
    fulfillment --> ordering
    aftersales --> fulfillment
    support --> ordering
    notification --> aftersales
    notification --> support
    reporting --> aftersales
    payment --> ordering
```

### 3.2 Dependency Rules

1. Dependencies form a directed acyclic graph. The build fails if Spring Modulith's verification finds a cycle or an access to a non-public type of another module.
2. A module calls another module only through the public types in that module's root package.
3. A module writes only its own tables. A foreign key may point only to a table of a module it may depend on, so the database relationships follow the same direction (checked when the data dictionary is generated).
4. Where a lower module needs a service from a higher one, the lower module defines an interface and the higher module implements it. Example: `identity` defines `VerificationCodeSender`; `notification` implements it. Example: `approval` defines `ApprovedOperationExecutor`; `inventory`, `access`, and `setup` implement it for their operation types.
5. A module reacts to another module's changes by listening to its published events after commit, never by reading its tables.
6. `reporting` reads through read-only database views that each owning module publishes in its migrations; it never writes.

### 3.3 Cross-Module Operations in One Transaction

Some operations must change several modules' data atomically (OP-01 order placement, OP-03 cancellation, OP-04 dispatch, OP-05 collection, OP-07 return inspection). The rule is:

- The module that owns the use case starts the transaction in its application service.
- It calls the public API of each module involved. These API methods require an existing transaction (propagation MANDATORY) and perform only their own module's writes, including their own locking and invariant checks.
- If any call fails, the exception propagates and the whole transaction rolls back. No module compensates another's writes.
- Locks are taken in the global order of [Database Design](../05-database/DATABASE_DESIGN.md) Section 9.3, whatever module takes them.

| Operation | Owning module | Modules joined | Workflow |
|---|---|---|---|
| Order placement | `ordering` | `cart`, `catalog`, `inventory`, `configuration`, `identity` | [WF-07](../06-workflows/CORE_WORKFLOWS.md#wf-07-order-placement) |
| Cancellation | `aftersales` | `ordering`, `fulfillment`, `inventory` | [WF-10](../06-workflows/CORE_WORKFLOWS.md#wf-10-cancellation-before-fulfillment) |
| Dispatch | `fulfillment` | `ordering`, `inventory` | [WF-11](../06-workflows/CORE_WORKFLOWS.md#wf-11-delivery-dispatch) |
| Pickup collection | `fulfillment` | `ordering`, `inventory` | [WF-13](../06-workflows/CORE_WORKFLOWS.md#wf-13-store-pickup-collection) |
| Return inspection | `aftersales` | `inventory` | [WF-14](../06-workflows/CORE_WORKFLOWS.md#wf-14-return-inspection) |
| Approved operation execution | `approval` | The module implementing the executor | [WF-16](../06-workflows/CORE_WORKFLOWS.md#wf-16-sensitive-operation-approval-and-execution) |

## 4. Module Specifications

Permission codes are defined in [Security Architecture](SECURITY_ARCHITECTURE.md) Section 6.2. Table names refer to the [Data Dictionary](../05-database/DATA_DICTIONARY.md).

### 4.1 `shared` — Shared Kernel

| Aspect | Design |
|---|---|
| Responsibility | Technical building blocks: `Money` (amount and ISO currency, exact decimal), identifier types, `Clock`, correlation identifier filter, problem response mapping, idempotency service, permission enumeration, authenticated principal, event publication setup |
| Owned data | `idempotency_record`, `event_publication` |
| Public interfaces | `IdempotencyService.execute(scope, key, requestHash, operation)`; `CurrentPrincipal`; `Permission` enumeration; exception types |
| Dependencies | None |
| Invariants | One stored outcome per scope and key; a key reused with a different request is refused |
| Transactions | Idempotency record written in the caller's transaction |
| Authorization | None of its own |
| Failure handling | Purge of expired idempotency records by a scheduled job |
| Requirements | NFR-REL-002, NFR-REL-011, NFR-OBS-001, NFR-SEC-024 |
| Milestone | Task 13 (kernel), Milestone 1 (idempotency) |

### 4.2 `audit` — Audit

| Aspect | Design |
|---|---|
| Responsibility | Append-only, hash-chained administrative and security audit records; audit review |
| Owned data | `audit_record` |
| Public interfaces | `AuditLog.record(AuditEntry)` (joins the caller's transaction); review queries for the dashboard |
| Dependencies | `shared` |
| Invariants | Records are never updated or deleted by the application role; each record carries the hash of the previous one; reviewers do not review their own actions (PG-AUD) |
| Transactions | Written in the same transaction as the audited change, so an audited change cannot commit without its record |
| Authorization | Review requires `AUDIT_VIEW` |
| Failure handling | A failed audit insert rolls back the business change; chain verification job reports breaks |
| Requirements | FR-STA-010, FR-STA-012, FR-ADM-009, NFR-OBS-008 to NFR-OBS-011 |
| Milestone | Milestone 1 |

### 4.3 `approval` — Sensitive Operation Approval

| Aspect | Design |
|---|---|
| Responsibility | Request, approval, rejection, and execution of sensitive operations of any module; approval policies; the Business Owner oversight arrangement |
| Owned data | `approval_policy`, `approval_request`, `oversight_arrangement` |
| Public interfaces | `ApprovalService.request(operationType, subject, proposal, reason)`; `approve`; `reject`; `execute`; SPI `ApprovedOperationExecutor` implemented by owning modules |
| Dependencies | `shared`, `audit` |
| Invariants | Requester never approves; approver never executes; for policies with `distinct_executor_required` the requester also never executes; execution happens once and only for the approved proposal (hash match); no emergency bypass exists |
| Transactions | Request, decision, and execution are separate transactions; execution runs the owning module's executor in the same transaction as the state change to EXECUTED |
| Authorization | Approve and execute permissions per operation type from `approval_policy`; identity separation from the principal, not from roles |
| Failure handling | Executor failure (for example, an adjustment that would break reservations, FR-INV-011) rolls back and leaves the request APPROVED with the refusal reason shown |
| Requirements | FR-STA-003, FR-STA-005, FR-STA-007, FR-STA-008, FR-STA-011, NFR-SEC-017, OP-09 |
| Milestone | Milestone 1; oversight arrangement Conditional on BA-A02 |

### 4.4 `access` — Staff and Authorization

| Aspect | Design |
|---|---|
| Responsibility | Staff accounts, roles, permission catalogue, role assignments, staff second factor enrollment |
| Owned data | `staff_account`, `role`, `permission`, `role_permission`, `staff_role_assignment` |
| Public interfaces | `StaffDirectory` (lookup, credentials for authentication, effective permissions); events `StaffDisabled`, `StaffPermissionsChanged` |
| Dependencies | `shared`, `audit`, `approval` |
| Invariants | One account per person (FR-STA-001); granting or widening access needs approval by someone other than the requester (FR-STA-003); the Administrator cannot approve access (PG-STF); the permission catalogue is fixed in code |
| Transactions | Account and role edits are single transactions; role grants execute through the approval executor |
| Authorization | `STAFF_MANAGE` to request; `ACCESS_APPROVE` to approve |
| Failure handling | Disabling an account publishes `StaffDisabled`; `identity` revokes the sessions after commit and on next request |
| Requirements | FR-STA-001 to FR-STA-006, FR-STA-009, NFR-SEC-013 to NFR-SEC-016 |
| Milestone | Milestone 1 |

### 4.5 `identity` — Identity, Customer Accounts, and Sessions

| Aspect | Design |
|---|---|
| Responsibility | Customer registration, sign-in for customers and staff, sessions, account recovery, contact verification, guest order verification challenges, abuse throttling, customer profiles and addresses, account closure |
| Owned data | `customer_account`, `customer_address`, `verification_challenge`, `request_throttle`, `spring_session`, `spring_session_attributes` |
| Public interfaces | `CustomerDirectory`; `VerificationService.issue(purpose, subject, destination)` and `verify`; SPI `VerificationCodeSender`; `SessionRevocation.revokeAll(principal)` |
| Dependencies | `shared`, `audit`, `access` |
| Invariants | Email addresses unique and not reused after closure until BA-A03 is decided (NFR-PRV-006); challenges single use, expiring, attempt-limited; responses never reveal whether an account exists (NFR-SEC-004) |
| Transactions | Each authentication step is one transaction; the code is sent after commit and never stored in plain text |
| Authorization | Public endpoints with throttling; profile endpoints require the account holder |
| Failure handling | Sender failure leaves the challenge unusable to the attacker and lets the user request a new one within limits |
| Requirements | FR-ACC-001 to FR-ACC-013, NFR-SEC-001 to NFR-SEC-012, NFR-SEC-033, NFR-PRV-005 to NFR-PRV-007 |
| Milestone | Milestone 1 (authentication), Milestone 3 (profile, addresses), Milestone 4 (guest order verification) |

### 4.6 `configuration` — Business Configuration

| Aspect | Design |
|---|---|
| Responsibility | Business settings with validation schemas, delivery service areas, pickup location, contact channels, fulfillment estimates, optional waiting level for pickups |
| Owned data | `business_setting`, `service_area`, `pickup_location` |
| Public interfaces | `BusinessSettings.get(key)` returning a typed value or "not set"; `ServiceAreas.match(address)`; `PickupLocations.active()` |
| Dependencies | `shared`, `audit`, `access` |
| Invariants | No business value is seeded; an unset value makes the dependent operation refuse with `POLICY_NOT_CONFIGURED` (NFR-CFG-002); technical configuration stays in environment configuration (NFR-CFG-004) |
| Transactions | Each setting change is one transaction with its audit record |
| Authorization | `SETTINGS_MANAGE` |
| Failure handling | Invalid values refused by schema validation (NFR-CFG-003) |
| Requirements | FR-ADM-005, FR-DLV-001, FR-DLV-014, FR-PUP-002, FR-SPT-002, NFR-CFG-001 to NFR-CFG-004 |
| Milestone | Milestone 1 (settings), Milestone 3 (areas and pickup location) |

### 4.7 `catalog` — Product Catalog

| Aspect | Design |
|---|---|
| Responsibility | Categories, products and their lifecycle (SM-01), bilingual content, variant options, SKUs, USD prices and price history, product images, public catalog reads and search |
| Owned data | `category`, `category_translation`, `product`, `product_translation`, `product_category`, `product_option`, `product_option_value`, `sku`, `sku_option_value`, `sku_price_change`, `product_media` |
| Public interfaces | `CatalogQuery` (SKU details, purchasability, current price); events `ProductPublished`, `SkuPriceChanged` |
| Dependencies | `shared`, `audit`, `access`, `configuration` |
| Invariants | Unique SKU codes (FR-CAT-004); publication only with minimum information in both languages once UBD-41 defines it (FR-CAT-007); archival instead of deletion once history exists (FR-CAT-009); price changes keep history and never alter placed orders (FR-ORD-002) |
| Transactions | Product edit with translations and SKUs is one transaction with optimistic locking on the product version |
| Authorization | `CATALOG_MANAGE`; `PRICE_CHANGE` for prices |
| Failure handling | Image upload stored to object storage before the database row; orphaned objects removed by a cleanup job |
| Requirements | FR-CAT-001 to FR-CAT-011, FR-STO-001 to FR-STO-005, FR-LOC-003, FR-LOC-006, FR-LOC-010 |
| Milestone | Milestone 2; storefront reads Milestone 3 |

### 4.8 `inventory` — Inventory and Receiving

| Aspect | Design |
|---|---|
| Responsibility | Online allocation balances, append-only movement ledger, reservations, receipts, allocation transfers, physical counts and discrepancies, adjustments, damaged and returned stock, proposed sales hold |
| Owned data | `inventory_location`, `inventory_balance`, `inventory_movement`, `inventory_reservation`, `goods_receipt`, `goods_receipt_line`, `allocation_transfer`, `stock_count`, `stock_adjustment`, `sales_hold` |
| Public interfaces | `StockReservations.reserve(lines)`, `release(orderLineIds, reason)`, `consume(orderLineIds, reason)`; `StockAvailability.forSkus(ids)`; `ReturnedStock.receive` and `classify`; executors for STOCK_ADJUSTMENT, ALLOCATION_TRANSFER |
| Dependencies | `shared`, `audit`, `approval`, `access`, `configuration`, `catalog` |
| Invariants | Available = sellable − reserved and never negative; each balance change has exactly one movement row in the same transaction; one reservation per order line; a reservation ends once; deduction once per handover (NFR-INT-001 to NFR-INT-008) |
| Transactions | Conditional updates and row locks as in [Database Design](../05-database/DATABASE_DESIGN.md) Section 9 |
| Authorization | `INVENTORY_VIEW`, `INVENTORY_RECEIVE`, `INVENTORY_COUNT`, `INVENTORY_INSPECT`, `ADJUSTMENT_*`, `TRANSFER_*`, `SALES_HOLD_MANAGE` |
| Failure handling | Insufficient stock raises a conflict that rolls back the whole placement; reconciliation job compares balances with the ledger and raises an alert, never correcting silently |
| Requirements | FR-INV-001 to FR-INV-024, FR-SUP-001 to FR-SUP-005, FR-DLV-010, FR-RET-009, FR-RET-010 |
| Milestone | Milestone 2; reservations Milestone 4 |

### 4.9 `setup` — Initial Data Setup

| Aspect | Design |
|---|---|
| Responsibility | Catalog import and manual entry, validation, duplicate detection, opening count, initial online allocation, approval, verification report |
| Owned data | `import_batch`, `import_row` |
| Public interfaces | Executor for IMPORT_APPLY |
| Dependencies | `shared`, `audit`, `approval`, `access`, `catalog`, `inventory` |
| Invariants | Nothing takes effect before approval by someone other than the importer (FR-MIG-006); a batch applies once (AC-MIG-005); no historical electronic data is assumed (FR-MIG-008) |
| Transactions | Application of an approved batch is one transaction creating catalog records and OPENING movements |
| Authorization | `MIGRATION_IMPORT`, `MIGRATION_APPROVE` |
| Failure handling | Row errors keep the batch in VALIDATED with error rows; nothing partial is applied |
| Requirements | FR-MIG-001 to FR-MIG-009 |
| Milestone | Milestone 2 |

### 4.10 `cart` — Shopping Cart

| Aspect | Design |
|---|---|
| Responsibility | Guest and customer carts, cart lines, recheck on view and checkout |
| Owned data | `cart`, `cart_item` |
| Public interfaces | `CartQuery.forCheckout(cartRef)`; `CartCommands.clearAfterPlacement(cartId)` |
| Dependencies | `shared`, `identity`, `configuration`, `catalog`, `inventory` |
| Invariants | A cart holds no reservation (FR-INV-015); quantities positive; one line per SKU; no discount (FR-CHK-020) |
| Transactions | Single-row updates |
| Authorization | Cart token cookie or the signed-in customer |
| Failure handling | Unavailable lines are flagged, not removed silently (FR-CHK-003) |
| Requirements | FR-CHK-001 to FR-CHK-005, FR-CHK-020, OP-11 |
| Milestone | Milestone 3 |

### 4.11 `ordering` — Checkout and Orders

| Aspect | Design |
|---|---|
| Responsibility | Checkout validation, order placement, order snapshots, order lifecycle (SM-02), payment state record (SM-03, conditional), state history of all order lifecycles, order exceptions, order administration, customer and verified-guest order views |
| Owned data | `customer_order`, `order_line`, `order_address`, `order_payment`, `order_lifecycle_event`, `order_exception` |
| Public interfaces | `OrderQuery`; `OrderLifecycle.markInFulfillment`, `complete`, `cancel`, `expire` (MANDATORY transaction); `OrderHistory.record`; events `OrderPlaced`, `OrderConfirmed`, `OrderCancelled`, `OrderCompleted` |
| Dependencies | `shared`, `audit`, `access`, `identity`, `configuration`, `catalog`, `inventory`, `cart` |
| Invariants | Placement is all or nothing (NFR-REL-001); snapshots never change (NFR-INT-011); only SM-02 transitions; independent lifecycles (FR-ORD-006); no modification or partial fulfillment (FR-ORD-009) |
| Transactions | Placement in one transaction; lifecycle transitions lock the order row first |
| Authorization | Customer ownership; verified guest scope; `ORDER_VIEW`, `ORDER_MANAGE` |
| Failure handling | Policy not configured (delivery charge, payment methods, terms) refuses placement before any write (AC-CHK-006) |
| Requirements | FR-CHK-006 to FR-CHK-019, FR-ORD-001 to FR-ORD-012, FR-ACC-007 to FR-ACC-010, FR-STO-006 |
| Milestone | Milestone 4 |

### 4.12 `fulfillment` — Delivery and Pickup

| Aspect | Design |
|---|---|
| Responsibility | Fulfillment record per order, delivery preparation, parties, manual assignment, dispatch, attempts, outcomes, rescheduling, returned packages, pickup preparation, pickup codes, verification, collection, uncollected follow-up |
| Owned data | `fulfillment`, `delivery_party`, `delivery_assignment`, `delivery_attempt`, `pickup_authorization`, `pickup_follow_up` |
| Public interfaces | `FulfillmentLifecycle.cancel(orderId)` (MANDATORY); `PickupCodes.reveal(orderId, principal)`; events `OrderDispatched`, `DeliveryFailed`, `OrderReadyForPickup`, `OrderCollected`, `PickupReminderRequested` |
| Dependencies | `shared`, `audit`, `access`, `configuration`, `inventory`, `ordering` |
| Invariants | Stock deducted once per order at dispatch or collection (`stock_deducted_at` set once); redelivery does not deduct again; pickup code single use; no automatic pickup deadline or cancellation (FR-PUP-010) |
| Transactions | Dispatch and collection lock order, fulfillment, and reservations in the global order, then deduct |
| Authorization | `FULFILLMENT_MANAGE`; `PICKUP_HANDOVER` |
| Failure handling | Concurrent dispatch or collection: the second request finds the state already changed and returns a conflict without effect |
| Requirements | FR-DLV-001 to FR-DLV-012, FR-DLV-014, FR-PUP-001 to FR-PUP-012, FR-INV-021, FR-INV-022 |
| Milestone | Milestone 4 |

### 4.13 `aftersales` — Cancellation and Returns

| Aspect | Design |
|---|---|
| Responsibility | Cancellation requests and decisions, staff cancellation (including after failed delivery or uncollected review), return requests and decisions (SM-07), returned goods receipt and inspection |
| Owned data | `cancellation_request`, `return_request`, `return_line`, `returned_goods_item` |
| Public interfaces | Events `CancellationRequested`, `CancellationDecided`, `ReturnDecided` |
| Dependencies | `shared`, `audit`, `approval`, `access`, `catalog`, `inventory`, `ordering`, `fulfillment` |
| Invariants | A request changes nothing until decided (FR-RET-002); no cancellation request after handover (FR-RET-003); approved cancellation releases only unconsumed reservations; a return is not a refund (FR-RET-011); returned goods are not sellable before inspection (FR-INV-014) |
| Transactions | Cancellation execution and inspection are single transactions across the joined modules |
| Authorization | Customer ownership or verified guest scope to request; `CANCELLATION_DECIDE`, `RETURN_DECIDE`, `INVENTORY_INSPECT` |
| Failure handling | Cancellation racing dispatch: the order row lock serializes them; the loser gets a conflict (NFR-REL-006) |
| Requirements | FR-RET-001 to FR-RET-012, FR-ACC-010, OP-03, OP-07 |
| Milestone | Milestone 5; staff cancellation needed by Milestone 4 flows is delivered with Milestone 4 |

### 4.14 `support` — Customer Support

| Aspect | Design |
|---|---|
| Responsibility | Contact form, inquiries, staff notes, linking inquiries to orders after checking |
| Owned data | `customer_inquiry`, `inquiry_note` |
| Public interfaces | Event `InquiryReceived` |
| Dependencies | `shared`, `audit`, `access`, `identity`, `ordering` |
| Invariants | An order reference typed into the form discloses nothing (FR-SPT-001, NFR-SEC-004) |
| Transactions | Single transactions |
| Authorization | Public form with rate limiting; `SUPPORT_HANDLE` |
| Failure handling | Rate limit exceeded returns 429 with a localized message |
| Requirements | FR-SPT-001 to FR-SPT-003 |
| Milestone | Milestone 5 |

### 4.15 `notification` — Notifications

| Aspect | Design |
|---|---|
| Responsibility | Turning business events into in-app and external notifications in the order's language, delivery attempts, retry under an approved policy, failure visibility, verification code sending |
| Owned data | `notification` |
| Public interfaces | Implements `VerificationCodeSender`; event listeners for ordering, fulfillment, aftersales, support events; port `ExternalMessageChannel` (provider adapter, not selected, UBD-25) |
| Dependencies | `shared`, `audit`, `identity`, `configuration`, `ordering`, `fulfillment`, `aftersales`, `support` |
| Invariants | One notification per event and channel (dedup key); failure never reverses the business change (FR-NOT-012) |
| Transactions | Notification rows written by after-commit listeners in their own transaction; sending outside any transaction |
| Authorization | Customers read their own in-app notifications; `SUPPORT_HANDLE` views the notification log |
| Failure handling | Failed sends recorded with a category and shown to staff (FR-NOT-013); retries only under the approved policy |
| Requirements | FR-NOT-001 to FR-NOT-013, NFR-REL-011, NFR-SCL-006 |
| Milestone | Milestone 5; order confirmation notification with Milestone 4 |

### 4.16 `reporting` — Reporting

| Aspect | Design |
|---|---|
| Responsibility | Operational overview, operational reports, staff alerts list, performance summary; sales, payment, and refund reports are conditional on payment decisions |
| Owned data | None (read-only views owned by other modules) |
| Public interfaces | Report endpoints only |
| Dependencies | `shared`, `catalog`, `inventory`, `ordering`, `fulfillment`, `aftersales`, `approval` |
| Invariants | Reports never write; currencies never mixed (FR-PAY-028) |
| Transactions | Read-only transactions with a statement timeout so reports cannot slow placement (TGT-07) |
| Authorization | One `REPORT_*` permission per report (PG-RPT) |
| Failure handling | Report timeouts return a problem response; a read replica is the scaling option |
| Requirements | FR-ADM-002, FR-ADM-003, FR-ADM-006 to FR-ADM-008, FR-ADM-010, NFR-PER-005 |
| Milestone | Milestone 5 |

### 4.17 `payment` — Payment and Currency Boundary (Deferred)

| Aspect | Design |
|---|---|
| Responsibility | Future online payment, offline collection records, refunds, exchange rates, reconciliation, tax and invoices |
| Owned data | None in Release 1; candidate tables in [ERD](../05-database/ERD.md) Section 12 |
| Public interfaces | Port `PaymentProvider` (initiate, verify callback, query status) with no production implementation |
| Dependencies | `shared`, `audit`, `approval`, `access`, `ordering` |
| Invariants | No simulated payment success outside isolated test profiles; late payment never re-reserves stock automatically (FR-INV-023) |
| Requirements | FR-PAY-001 to FR-PAY-029 |
| Milestone | Milestone 6, after UBD-07 to UBD-11, UBD-21 to UBD-23, UBD-46, UBD-57, UBD-59 |

## 5. Frontend Responsibilities

| Area | Application | Backend modules used | Screens |
|---|---|---|---|
| Browsing, search, product details | Storefront | `catalog`, `inventory` | SCR-S-001 to SCR-S-004 |
| Cart and checkout | Storefront | `cart`, `ordering`, `configuration` | SCR-S-005 to SCR-S-009 |
| Sign-in, registration, recovery, account | Storefront | `identity` | SCR-S-010 to SCR-S-014 |
| Orders, tracking, requests, notifications | Storefront | `ordering`, `aftersales`, `notification` | SCR-S-015, SCR-S-016, SCR-S-018 to SCR-S-020 |
| Guest order access | Storefront | `ordering`, `identity` | SCR-S-017 |
| Support, policies, system pages | Storefront | `support`, `configuration` | SCR-S-021 to SCR-S-023 |
| Online payment step (Deferred); wishlist and reviews (Release 2) | Storefront | `payment` later | SCR-S-024 to SCR-S-026 |
| Dashboard shell, sign-in | Dashboard | `identity`, `access`, `reporting` | SCR-A-001, SCR-A-002 |
| Catalog and inventory | Dashboard | `catalog`, `inventory` | SCR-A-003 to SCR-A-011, SCR-A-019 |
| Orders, fulfillment, after-sales | Dashboard | `ordering`, `fulfillment`, `aftersales` | SCR-A-012 to SCR-A-018 |
| Approvals, customers, support, notifications | Dashboard | `approval`, `identity`, `support`, `notification` | SCR-A-020 to SCR-A-023 |
| Reports, staff, audit, settings, setup | Dashboard | `reporting`, `access`, `audit`, `configuration`, `setup` | SCR-A-024 to SCR-A-029 |
| Finance (Deferred); purchasing (Release 2) | Dashboard | `payment` later | SCR-A-030 to SCR-A-034 |

The screen identifiers are those of PD-004; [API Specification](../07-api/API_SPECIFICATION.md) Section 6 lists the endpoints by group.

## 6. Repository and Project Structure

### 6.1 Repository Layout

```text
E-commerce-site/
├── backend/                      Spring Boot application (Maven)
│   ├── pom.xml
│   ├── mvnw, .mvn/
│   └── src/
│       ├── main/java/app/commerce/<module>/...
│       ├── main/resources/
│       │   ├── application.yml, application-local.yml, application-test.yml
│       │   └── db/migration/      Flyway versioned (V) and repeatable (R) migrations
│       └── test/java/app/commerce/<module>/...
├── frontend/                     pnpm workspace
│   ├── package.json, pnpm-workspace.yaml
│   ├── apps/storefront/          Next.js storefront
│   ├── apps/admin/               Next.js dashboard
│   ├── packages/tokens, ui, api-client, validation, config
│   └── e2e/                      Playwright tests across both applications
├── infrastructure/
│   ├── docker/                   Dockerfiles (Task 13)
│   └── aws/                      Infrastructure as code (later milestone)
├── scripts/                      Developer scripts (database reset, seed for development)
├── docs/                         Documentation (this baseline)
├── .github/workflows/            CI workflows (Task 13)
├── docker-compose.yml            Local services with profiles
├── .env.example                  Documented variables without values for secrets
├── .gitignore
└── README.md
```

Nothing in this structure is created in Task 12.

### 6.2 Backend Package Structure

```text
app.commerce
├── CommerceApplication
├── shared/            money, ids, problem, idempotency, security, events, time
├── audit/             AuditLog, web/, application/, domain/, persistence/
├── approval/
├── access/
├── identity/
├── configuration/
├── catalog/
├── inventory/
├── setup/
├── cart/
├── ordering/
├── fulfillment/
├── aftersales/
├── support/
├── notification/
├── reporting/
└── payment/           port interfaces only until Milestone 6
```

Configuration classes per module live in the module's root package and are package-private where possible. Cross-cutting web configuration (security filter chains, problem handler, correlation filter) lives in `shared`.

### 6.3 Frontend Application Organization

```text
apps/storefront/
├── app/[locale]/(shop)/          home, c/[category], p/[product], search, cart, checkout
├── app/[locale]/(account)/       account, orders, addresses, notifications
├── app/[locale]/(guest)/         order lookup and verification
├── app/[locale]/(info)/          policies, contact
├── components/                   storefront-only compositions of packages/ui
├── messages/km.json, en.json     interface text
└── lib/                          server fetch helpers, session forwarding
apps/admin/  (basePath /admin)
├── app/(auth)/sign-in
├── app/(dashboard)/orders, fulfillment, inventory, catalog, customers, support, approvals, reports, audit, staff, settings, setup
├── components/
└── lib/
```

### 6.4 Test Organization

| Level | Location | Naming |
|---|---|---|
| Backend unit | `backend/src/test/java/.../<module>/domain` | `*Test` |
| Backend integration (PostgreSQL in Testcontainers) | `backend/src/test/java/.../<module>` | `*IT`, run by the Maven Failsafe plugin |
| Module boundary | `backend/src/test/java/app/commerce/ModularityTest` | Spring Modulith verification and ArchUnit rules |
| Frontend unit and component | Next to the source in each package | `*.test.ts(x)` |
| End-to-end | `frontend/e2e` | `*.spec.ts`, tagged by acceptance criterion |

### 6.5 Naming Conventions

| Item | Convention | Example |
|---|---|---|
| Java packages | lower case, module name singular noun | `app.commerce.inventory.application` |
| Java classes | Role suffix: `*Controller`, `*Service`, `*Repository`, `*Request`, `*Response`, `*Event` | `StockReservationService` |
| REST paths | `/api/v1/{audience}/{plural-resource}`; kebab case; actions as sub-resources | `/api/v1/admin/stock-adjustments/{id}/approval` |
| JSON fields | camelCase | `orderReference` |
| Database | snake_case; singular table names; `id` primary keys; `<table>_id` foreign keys; `<table>_<columns>_key` unique, `<table>_<columns>_idx` index, `<table>_<rule>_check` check constraints | `inventory_balance_sku_id_location_id_key` |
| Flyway files | `V<yyyymmddhhmm>__<module>_<description>.sql`; `R__<module>_<view>.sql` | `V202701101200__inventory_create_balance.sql` |
| Permission codes | `UPPER_SNAKE` noun then verb | `ADJUSTMENT_APPROVE` |
| Error codes | `UPPER_SNAKE` | `INSUFFICIENT_STOCK` |
| React components | PascalCase files, one component per file | `OrderStatusPanel.tsx` |
| Environment variables | `APP_` prefix for the backend, `NEXT_PUBLIC_` only for non-secret browser values | `APP_DB_URL` |

## 6A. Implementation Note (Task 17A)

**Dependencies:** the `fulfillment` module depends on `shared`, `audit`, `ordering`, `inventory` and `identity`.

**Deviation:** `identity` is a deviation from this design. It provides `RequestLimits` for the per-staff pickup code throttle, so all throttles stay in one place.

**Ordering:**

- `ordering` does not depend on `fulfillment`.
- It offers `OrderLifecycle` for transitions, history and system-raised exceptions.
- It reads the fulfillment state from its own order history.

**Public interfaces:** `fulfillment` exposes `FulfillmentStatus` and `FulfillmentEvent`.

**Verification:** `ModularityTest` checks these rules. See [TASK_17A_BACKEND_IMPLEMENTATION_REPORT.md](../08-development/TASK_17A_BACKEND_IMPLEMENTATION_REPORT.md) Section 4.

## 6B. Implementation Note (Task 18A)

**Dependencies (within the declared allowed dependencies):**

- `aftersales` uses `shared`, `audit`, `ordering` (`OrderQuery`, `OrderLifecycle`), `fulfillment` (`FulfillmentStatus`, `FulfillmentCancellation`) and `inventory` (`InventoryReservations`, `ReturnedStock`).
- `support` uses `shared`, `audit`, `access` (`StaffDirectory`), `identity` (`RequestLimits`) and `ordering` (`OrderQuery`).
- `notification` listens to `ordering.OrderCancelled`.

**New public interfaces:** `ordering.OrderCancelled`, `OrderLifecycle.cancel`; `fulfillment.FulfillmentCancellation`; `inventory.ReturnedStock`; `identity.RequestLimits.countInquiry`.

**Ordering of a cancellation:** `aftersales` orchestrates in one transaction; no module calls back into `aftersales`.

**Verification:** `ModularityTest`. See [TASK_18A_BACKEND_IMPLEMENTATION_REPORT.md](../08-development/TASK_18A_BACKEND_IMPLEMENTATION_REPORT.md) Section 4.

## 6C. Implementation Note (Task 19A)

**Reporting.**

- `reporting` reads only the `report_*` views that each owning module publishes in its own migration. It uses no other module's tables, repositories or Java services.
- It writes only audit records of exports.
- Its declared dependencies gain `audit`.

**Notification.**

- `notification` listens to the new public events `aftersales.AfterSalesEvent` (sealed: CancellationRequested, CancellationRejected, ReturnRequested, ReturnApproved, ReturnRejected, ReturnReceived, ReturnInspected) and `support.InquiryReceived`.
- These events are published inside the business transaction and carry identifiers, the order reference and the language only.

**Aftersales.**

- `aftersales` now depends on `configuration`, to read the return period setting (`BusinessSettings`). This is a deviation from the dependency table in Section 3, recorded here.
- `ordering` adds `OrderLifecycle.recordCustomerHistory`, so a customer's return request is attributed to the customer, and `OrderQuery.OrderSummary` gains `locale` and `completedAt`.

**Scheduled jobs.**

- Every scheduled job runs through `shared.jobs.ScheduledJobs`, which records its runs. See [SCHEDULED_OPERATIONS.md](SCHEDULED_OPERATIONS.md).
- Jobs on transactional services moved to small schedule classes (`CartJobs`, `CatalogJobs`, `InventoryJobs`, `SharedJobs`), so each job runs through its service's proxy.
- `inventory` adds `LowStockMonitor`.

**Verification:** `ModularityTest`.

## 7. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-06 | Initial module design for Task 12. Not approved. |
| 1.1 | 2026-12-08 | Task 17A: Section 6A, fulfillment module dependencies, including the `identity` deviation. Not approved. |
| 1.2 | 2026-12-08 | Task 18A: Section 6B, aftersales and support module dependencies and new public interfaces. Not approved. |
| 1.3 | 2026-12-08 | Task 19A: Section 6C, reporting through published views, after-sales and inquiry events, aftersales to configuration dependency, scheduled job recording. Not approved. |
