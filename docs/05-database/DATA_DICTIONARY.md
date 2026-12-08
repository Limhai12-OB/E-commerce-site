# Data Dictionary

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | DB-003 |
| Title | Data Dictionary |
| Version | 1.7 |
| Status | Draft — Pending Technical Design Review |
| Phase | Technical System Design (Task 12) |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e`; FR-001 v1.1; NFR-001 v1.1; BA-005 state models |
| Related documents | [Database Design](DATABASE_DESIGN.md), [ERD](ERD.md), [Migration Strategy](MIGRATION_STRATEGY.md) |
| Approval | Not approved. Policy values are never seeded: where a business value is undecided the column is nullable or the setting is empty. |

## 2. Conventions

| Column | Meaning |
|---|---|
| Type | PostgreSQL 18 type |
| Null | Whether the column accepts null |
| Default | Column default; `—` means none |
| Keys and indexes | PK primary key; FK foreign key with target and deletion behaviour; UQ unique; IDX indexed |
| Check | Column check constraint; table-level checks are listed under the table |
| Requirement | Main FR or NFR the column serves |
| Class | Public (shown to visitors), Internal (business data not shown publicly), Personal (identifies or describes a person), Restricted (credentials, secrets, tokens), Financial (amounts and prices) |

Every table that has `created_at` and `updated_at` uses `timestamptz NOT NULL DEFAULT now()`; `updated_at` is set by the application on each change. `version` columns support optimistic locking.

## 3. Table Index

Created in: the milestone whose migrations create the table. Status: Selected (built as designed) or Conditional (built, but used only after the named business decision).

| Table | Module | Created in | Status | Purpose |
|---|---|---|---|---|
| `customer_account` | `identity` | Milestone 1 | Selected | Registered customer account and credentials |
| `customer_address` | `identity` | Milestone 3 | Selected | Saved delivery addresses of a registered customer |
| `verification_challenge` | `identity` | Milestone 1 | Selected | Single-use verification codes and recovery tokens for guest order access, account recovery, and contact verification |
| `request_throttle` | `identity` | Milestone 1 | Selected | Counters for sign-in, verification, contact form, and pickup lookup abuse protection, shared by all instances |
| `spring_session` | `identity` | Milestone 1 | Selected | Server-side session store managed by Spring Session JDBC (framework schema) |
| `spring_session_attributes` | `identity` | Milestone 1 | Selected | Session attributes (framework schema) |
| `staff_account` | `access` | Milestone 1 | Selected | Individual staff account |
| `role` | `access` | Milestone 1 | Selected | Configurable staff role |
| `permission` | `access` | Milestone 1 | Selected | Fixed catalogue of permissions defined by the application; grouped by permission group (PG) |
| `role_permission` | `access` | Milestone 1 | Selected | Permissions granted by a role |
| `staff_role_assignment` | `access` | Milestone 1 | Selected | Roles held by a staff member; one person may hold several |
| `approval_policy` | `approval` | Milestone 1 | Selected | Which operation types are sensitive and require separated approval |
| `approval_request` | `approval` | Milestone 1 | Selected | Request, approval, and execution record of one sensitive operation |
| `oversight_arrangement` | `approval` | Milestone 5 | Conditional | Business Owner's configured arrangement allowing reduced separation for very small staffing (scope pending BA-A02) |
| `audit_record` | `audit` | Milestone 1 | Selected | Append-only administrative and security audit record |
| `business_setting` | `configuration` | Milestone 1 | Selected | Business operating values maintained by staff; null value means not set |
| `service_area` | `configuration` | Milestone 3 | Conditional | Delivery service areas; definition method pending UBD-13 |
| `pickup_location` | `configuration` | Milestone 3 | Conditional | Pickup location shown to customers; one in Release 1; details pending UBD-32, UBD-33 |
| `category` | `catalog` | Milestone 2 | Selected | Configurable category tree |
| `category_translation` | `catalog` | Milestone 2 | Selected | Category name and description per language |
| `product` | `catalog` | Milestone 2 | Selected | Product record with its lifecycle (SM-01) |
| `product_translation` | `catalog` | Milestone 2 | Selected | Product content per language; drives completeness checks and search |
| `product_category` | `catalog` | Milestone 2 | Selected | Categories a product belongs to |
| `product_option` | `catalog` | Milestone 2 | Selected | Variant attribute of a product, for example colour |
| `product_option_value` | `catalog` | Milestone 2 | Selected | Value of a variant attribute |
| `sku` | `catalog` | Milestone 2 | Selected | Purchasable variant with a unique SKU code and USD price |
| `sku_option_value` | `catalog` | Milestone 2 | Selected | Option values that define a SKU |
| `sku_price_change` | `catalog` | Milestone 2 | Selected | Price change history |
| `product_media` | `catalog` | Milestone 2 | Selected | Product images stored in object storage |
| `inventory_location` | `inventory` | Milestone 2 | Selected | Inventory location; exactly one active in Release 1 |
| `inventory_balance` | `inventory` | Milestone 2 | Selected | Current online allocation quantities per SKU and location; available is derived, never stored |
| `inventory_movement` | `inventory` | Milestone 2 | Selected | Append-only ledger of every quantity change |
| `inventory_reservation` | `inventory` | Milestone 4 | Selected | One reservation per order line (SM-04) |
| `goods_receipt` | `inventory` | Milestone 2 | Selected | Goods received into the online allocation without purchase orders |
| `goods_receipt_line` | `inventory` | Milestone 2 | Selected | Counted quantities per SKU in a receipt |
| `allocation_transfer` | `inventory` | Milestone 2 | Selected | Transfer between store stock and the online allocation |
| `stock_count` | `inventory` | Milestone 2 | Selected | Physical count of the online allocation and its discrepancy |
| `stock_adjustment` | `inventory` | Milestone 2 | Selected | Adjustment request executed only after independent approval |
| `sales_hold` | `inventory` | Milestone 2 | Conditional | History of sales holds placed and lifted (proposed FR-INV-024, pending BA-A05) |
| `import_batch` | `setup` | Milestone 2 | Selected | Initial catalog or opening stock import, approved before it takes effect |
| `import_row` | `setup` | Milestone 2 | Selected | Row of an import with validation results |
| `cart` | `cart` | Milestone 3 | Selected | Shopping cart of a guest browser or registered customer; holds no reservation |
| `cart_item` | `cart` | Milestone 3 | Selected | Line in a cart |
| `customer_order` | `ordering` | Milestone 4 | Selected | Placed order with snapshots and its order lifecycle (SM-02) |
| `order_line` | `ordering` | Milestone 4 | Selected | Order line snapshot |
| `order_address` | `ordering` | Milestone 4 | Selected | Delivery address snapshot of a delivery order |
| `order_payment` | `ordering` | Milestone 4 | Conditional | Payment lifecycle state (SM-03) of an order; methods pending UBD-11; no provider data |
| `order_lifecycle_event` | `ordering` | Milestone 4 | Selected | State change history of every order lifecycle: order, payment, reservation, fulfillment, return |
| `order_exception` | `ordering` | Milestone 4 | Selected | Order that cannot proceed normally |
| `fulfillment` | `fulfillment` | Milestone 4 | Selected | Delivery or pickup lifecycle of a confirmed order (SM-05, SM-06) |
| `delivery_party` | `fulfillment` | Milestone 4 | Selected | Own delivery staff or third-party providers available for manual assignment; no platform accounts |
| `delivery_assignment` | `fulfillment` | Milestone 4 | Selected | Manual assignment of a delivery to a party |
| `delivery_attempt` | `fulfillment` | Milestone 4 | Selected | Each time the goods go out for delivery, with its outcome and review |
| `pickup_authorization` | `fulfillment` | Milestone 4 | Selected | Pickup code of a pickup order: encrypted for redisplay to the owner, keyed hash for lookup |
| `pickup_follow_up` | `fulfillment` | Milestone 4 | Selected | Reminders and reviews of uncollected pickup orders; no deadline, no automatic action |
| `cancellation_request` | `aftersales` | Milestone 5 | Selected | Customer or guest request to cancel an order, decided by staff |
| `return_request` | `aftersales` | Milestone 5 | Selected | Return request and its lifecycle (SM-07) |
| `return_line` | `aftersales` | Milestone 5 | Selected | Order line and quantity requested for return |
| `returned_goods_item` | `aftersales` | Milestone 5 | Selected | Goods back from a return or a failed delivery, held until inspected and classified |
| `customer_inquiry` | `support` | Milestone 5 | Selected | Inquiry sent through the contact form |
| `inquiry_note` | `support` | Milestone 5 | Selected | Staff notes and replies recorded on an inquiry |
| `notification` | `notification` | Milestone 5 | Selected | One notification per event and channel, with delivery state and retries |
| `idempotency_record` | `shared` | Milestone 1 | Selected | Stored outcomes of idempotent requests |
| `event_publication` | `shared` | Milestone 1 | Selected | Spring Modulith event publication registry: transactional outbox for after-commit listeners (framework schema) |
## 4. Relationship Summary

Cardinalities and deletion behaviour are stated under each table as "Relationships". General rules:

- `RESTRICT` protects history: an order, SKU, staff account, or approval that is referenced cannot be deleted.
- `CASCADE` removes dependent parts only: translations with their product, cart items with their cart, import rows with their batch, session attributes with their session.
- `SET NULL` keeps an inquiry or notification when the customer record it mentions is removed by an approved reduction.
- Subject references across modules without a foreign key (`verification_challenge.subject_id`, `inventory_reservation.order_line_id`, `approval_request.subject_id`, staff identifiers in the approval module) are validated by the owning service because the referenced table belongs to a higher module (MODULE_DESIGN Section 3.2).

## 5. Tables by Module

### 5.1 Module `identity` — Identity, customer accounts, and sessions

#### Table `customer_account`

| Property | Value |
|---|---|
| Owning module | `identity` |
| Purpose | Registered customer account and credentials |
| Created in | Milestone 1 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | — | Internal |
| `email` | `citext` | No | — | UQ | — | Sign-in email; stays reserved after closure until a reuse policy is approved (NFR-PRV-006) | FR-ACC-001, FR-ACC-013 | Personal |
| `password_hash` | `text` | No | — | — | — | Adaptive hash with algorithm prefix | NFR-SEC-001 | Restricted |
| `full_name` | `text` | No | — | — | — | Customer name | FR-ACC-005 | Personal |
| `phone` | `text` | Yes | — | — | — | Cambodian phone number as entered, normalized | FR-LOC-008 | Personal |
| `preferred_locale` | `text` | No | `'km'` | — | `preferred_locale` | Storefront language preference | FR-LOC-002, NFR-LOC-004 | Internal |
| `status` | `text` | No | `'ACTIVE'` | IDX | `status` | Account state; closure blocks sign-in | FR-ACC-013 | Internal |
| `contact_verified_at` | `timestamptz` | Yes | — | — | — | When contact verification completed, if the policy requires it | FR-ACC-002 | Internal |
| `closed_at` | `timestamptz` | Yes | — | — | — | Closure time | FR-ACC-013 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Row creation time (UTC) | NFR-LOC-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change time (UTC) | — | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

#### Table `customer_address`

| Property | Value |
|---|---|
| Owning module | `identity` |
| Purpose | Saved delivery addresses of a registered customer |
| Created in | Milestone 3 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | — | Internal |
| `customer_id` | `uuid` | No | — | FK → customer_account.id (cascade), IDX | — | Owner | FR-ACC-006 | Internal |
| `label` | `text` | Yes | — | — | — | Customer's own label | FR-ACC-006 | Personal |
| `recipient_name` | `text` | No | — | — | — | Recipient | FR-ACC-006 | Personal |
| `recipient_phone` | `text` | No | — | — | — | Recipient phone | FR-LOC-008 | Personal |
| `address_line` | `text` | No | — | — | — | House, street, and directions | FR-LOC-008 | Personal |
| `commune` | `text` | Yes | — | — | — | Commune or sangkat | FR-LOC-008 | Personal |
| `district` | `text` | Yes | — | — | — | District or khan | FR-LOC-008 | Personal |
| `province` | `text` | No | — | — | — | City or province | FR-LOC-008 | Personal |
| `landmark` | `text` | Yes | — | — | — | Landmark or directions note | FR-LOC-008 | Personal |
| `is_default` | `boolean` | No | `false` | — | — | Default address; at most one per customer (partial unique index) | FR-ACC-006 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Row creation time (UTC) | NFR-LOC-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change time (UTC) | — | Internal |

Relationships: `customer_address.customer_id` → `customer_account.id`: many-to-one, required; on delete cascade.

Constraints and notes:

- Partial unique index on (customer_id) where is_default

#### Table `verification_challenge`

| Property | Value |
|---|---|
| Owning module | `identity` |
| Purpose | Single-use verification codes and recovery tokens for guest order access, account recovery, and contact verification |
| Created in | Milestone 1 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | — | Internal |
| `purpose` | `text` | No | — | — | `purpose` | What the challenge proves | FR-ACC-011 | Internal |
| `subject_type` | `text` | No | — | — | `subject_type` | Kind of record the challenge protects | FR-ACC-009 | Internal |
| `subject_id` | `uuid` | No | — | IDX | — | Order or customer protected; no foreign key because the subject belongs to another module | FR-ACC-009 | Internal |
| `secret_hmac` | `bytea` | No | — | — | — | HMAC-SHA-256 of the code or token with a server key; the code itself is never stored | NFR-SEC-033 | Restricted |
| `expires_at` | `timestamptz` | No | — | — | — | Expiry (proposed TGT-18, TGT-19) | NFR-SEC-033 | Internal |
| `failed_attempts` | `integer` | No | `0` | — | `failed_attempts` | Failed verifications so far | NFR-SEC-033 | Internal |
| `max_attempts` | `integer` | No | — | — | `max_attempts` | Limit copied from configuration at issue time | NFR-SEC-033 | Internal |
| `consumed_at` | `timestamptz` | Yes | — | — | — | Set once on successful use; replay prevention | NFR-SEC-033 | Internal |
| `requester_fingerprint` | `bytea` | Yes | — | — | — | HMAC of the client address for abuse limits | NFR-SEC-023 | Restricted |
| `created_at` | `timestamptz` | No | `now()` | — | — | Issue time | — | Internal |

Constraints and notes:

- Index on (subject_type, subject_id, created_at) for per-order issue limits

#### Table `request_throttle`

| Property | Value |
|---|---|
| Owning module | `identity` |
| Purpose | Counters for sign-in, verification, contact form, and pickup lookup abuse protection, shared by all instances |
| Created in | Milestone 1 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `throttle_key` | `bytea` | No | — | PK | — | HMAC of the scope and subject, for example account or source address | NFR-SEC-005 | Restricted |
| `scope` | `text` | No | — | — | `scope` | Counter kind | NFR-SEC-005, NFR-SEC-023 | Internal |
| `failures` | `integer` | No | `0` | — | `failures` | Consecutive failures in the window | NFR-SEC-005 | Internal |
| `window_started_at` | `timestamptz` | No | — | — | — | Start of the counting window | NFR-SEC-005 | Internal |
| `blocked_until` | `timestamptz` | Yes | — | — | — | Delay end (proposed TGT-17) | NFR-SEC-005 | Internal |

#### Table `spring_session`

| Property | Value |
|---|---|
| Owning module | `identity` |
| Purpose | Server-side session store managed by Spring Session JDBC (framework schema) |
| Created in | Milestone 1 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `primary_id` | `char(36)` | No | — | PK | — | Internal session row identifier | NFR-SEC-009 | Internal |
| `session_id` | `char(36)` | No | — | UQ | — | Session identifier carried in the cookie | NFR-SEC-009 | Restricted |
| `creation_time` | `bigint` | No | — | — | — | Creation time in milliseconds | NFR-SEC-010 | Internal |
| `last_access_time` | `bigint` | No | — | — | — | Last access in milliseconds | NFR-SEC-010 | Internal |
| `max_inactive_interval` | `integer` | No | — | — | — | Idle limit in seconds (proposed TGT-15, TGT-16) | NFR-SEC-010, NFR-SEC-011 | Internal |
| `expiry_time` | `bigint` | No | — | IDX | — | Calculated expiry | NFR-SEC-010 | Internal |
| `principal_name` | `varchar(100)` | Yes | — | IDX | — | Principal key: CUSTOMER or STAFF prefix and account id; used to revoke all sessions of an account | NFR-SEC-012 | Internal |

Constraints and notes:

- Schema owned by Spring Session; created by a Flyway migration copied from the framework's schema script

#### Table `spring_session_attributes`

| Property | Value |
|---|---|
| Owning module | `identity` |
| Purpose | Session attributes (framework schema) |
| Created in | Milestone 1 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `session_primary_id` | `char(36)` | No | — | PK, FK → spring_session.primary_id (cascade) | — | Session | NFR-SEC-009 | Internal |
| `attribute_name` | `varchar(200)` | No | — | PK | — | Attribute name: security context, absolute expiry, guest order scope | NFR-SEC-010 | Internal |
| `attribute_bytes` | `bytea` | No | — | — | — | Serialized value | NFR-SEC-009 | Restricted |

Relationships: `spring_session_attributes.session_primary_id` → `spring_session.primary_id`: many-to-one, required; on delete cascade.

### 5.2 Module `access` — Staff and authorization

#### Table `staff_account`

| Property | Value |
|---|---|
| Owning module | `access` |
| Purpose | Individual staff account |
| Created in | Milestone 1 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-STA-001 | Internal |
| `email` | `citext` | No | — | UQ | — | Sign-in email | FR-STA-001 | Personal |
| `password_hash` | `text` | No | — | — | — | Adaptive hash | NFR-SEC-001 | Restricted |
| `full_name` | `text` | No | — | — | — | Staff name shown in records | FR-STA-001 | Personal |
| `status` | `text` | No | `'ACTIVE'` | — | `status` | Disabled accounts cannot sign in; sessions revoked | FR-STA-002 | Internal |
| `mfa_secret_ciphertext` | `bytea` | Yes | — | — | — | TOTP secret encrypted with the application data key | NFR-SEC-008 | Restricted |
| `mfa_enrolled_at` | `timestamptz` | Yes | — | — | — | Second factor enrollment time | NFR-SEC-008 | Internal |
| `last_sign_in_at` | `timestamptz` | Yes | — | — | — | Last successful sign-in | NFR-OBS-005 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Row creation time (UTC) | NFR-LOC-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change time (UTC) | — | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

#### Table `role`

| Property | Value |
|---|---|
| Owning module | `access` |
| Purpose | Configurable staff role |
| Created in | Milestone 1 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-STA-004 | Internal |
| `code` | `text` | No | — | UQ | — | Stable code, for example ORDER_MANAGER | FR-STA-005 | Internal |
| `name` | `text` | No | — | — | — | Display name (English dashboard) | FR-STA-005 | Internal |
| `description` | `text` | Yes | — | — | — | Purpose | FR-STA-005 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Row creation time (UTC) | NFR-LOC-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change time (UTC) | — | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

#### Table `permission`

| Property | Value |
|---|---|
| Owning module | `access` |
| Purpose | Fixed catalogue of permissions defined by the application; grouped by permission group (PG) |
| Created in | Milestone 1 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `code` | `text` | No | — | PK | — | Permission code, for example INVENTORY_ADJUSTMENT_APPROVE | FR-STA-006 | Internal |
| `permission_group` | `text` | No | — | IDX | — | Permission group of FR-001 Section 6.2, for example PG-ADJ | FR-STA-005 | Internal |
| `description` | `text` | No | — | — | — | What it allows | FR-STA-005 | Internal |

Constraints and notes:

- Rows are inserted by a versioned migration from the permission catalogue in SECURITY_ARCHITECTURE.md; not editable at runtime

#### Table `role_permission`

| Property | Value |
|---|---|
| Owning module | `access` |
| Purpose | Permissions granted by a role |
| Created in | Milestone 1 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `role_id` | `uuid` | No | — | PK, FK → role.id (cascade) | — | Role | FR-STA-005 | Internal |
| `permission_code` | `text` | No | — | PK, FK → permission.code (restrict) | — | Permission | FR-STA-005 | Internal |
| `granted_at` | `timestamptz` | No | `now()` | — | — | When added | FR-STA-005 | Internal |

Relationships: `role_permission.role_id` → `role.id`: many-to-one, required; on delete cascade; `role_permission.permission_code` → `permission.code`: many-to-one, required; on delete restrict.

#### Table `staff_role_assignment`

| Property | Value |
|---|---|
| Owning module | `access` |
| Purpose | Roles held by a staff member; one person may hold several |
| Created in | Milestone 1 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `staff_id` | `uuid` | No | — | PK, FK → staff_account.id (restrict) | — | Staff member | FR-STA-004 | Internal |
| `role_id` | `uuid` | No | — | PK, FK → role.id (restrict) | — | Role | FR-STA-004 | Internal |
| `approval_request_id` | `uuid` | Yes | — | FK → approval_request.id (restrict) | — | Approval that granted it; null only for the bootstrap Business Owner assignment | FR-STA-003 | Internal |
| `granted_at` | `timestamptz` | No | `now()` | — | — | Grant time | FR-STA-003 | Internal |

Relationships: `staff_role_assignment.staff_id` → `staff_account.id`: many-to-one, required; on delete restrict; `staff_role_assignment.role_id` → `role.id`: many-to-one, required; on delete restrict; `staff_role_assignment.approval_request_id` → `approval_request.id`: many-to-one, optional; on delete restrict.

### 5.3 Module `approval` — Approval

#### Table `approval_policy`

| Property | Value |
|---|---|
| Owning module | `approval` |
| Purpose | Which operation types are sensitive and require separated approval |
| Created in | Milestone 1 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `operation_type` | `text` | No | — | PK | — | Operation type, for example STOCK_ADJUSTMENT | FR-STA-005 | Internal |
| `requires_approval` | `boolean` | Yes | — | — | — | Whether request, approval, and execution are separated; null means the business has not decided and the operation is refused (for example allocation transfers, UBD-61) | FR-STA-007, FR-INV-008 | Internal |
| `approve_permission` | `text` | No | — | — | — | Permission needed to approve | FR-STA-007 | Internal |
| `execute_permission` | `text` | No | — | — | — | Permission needed to execute | FR-STA-007 | Internal |
| `distinct_executor_required` | `boolean` | No | `false` | — | — | Executor must also differ from the requester (three people, as for refunds under PG-REF); otherwise only the approver is excluded from executing | FR-STA-007, FR-PAY-019 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change | FR-STA-005 | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

Constraints and notes:

- Permission codes are validated against the code-defined permission catalogue; no foreign key because the approval module sits below the access module
- Changes to this table are themselves an approval-controlled operation (ACCESS_POLICY_CHANGE)

#### Table `approval_request`

| Property | Value |
|---|---|
| Owning module | `approval` |
| Purpose | Request, approval, and execution record of one sensitive operation |
| Created in | Milestone 1 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-STA-007 | Internal |
| `operation_type` | `text` | No | — | FK → approval_policy.operation_type (restrict), IDX | — | Operation | FR-STA-007 | Internal |
| `subject_type` | `text` | No | — | — | — | Kind of record affected | FR-STA-007 | Internal |
| `subject_id` | `uuid` | No | — | — | — | Record affected, owned by the requesting module | FR-STA-007 | Internal |
| `proposal` | `jsonb` | No | — | — | — | Immutable description of the requested change | FR-STA-007 | Internal |
| `proposal_hash` | `bytea` | No | — | — | — | SHA-256 of the proposal; execution must match it | NFR-SEC-017 | Internal |
| `distinct_executor_required` | `boolean` | No | — | — | — | Copied from the policy when the request is made | FR-STA-007 | Internal |
| `reason` | `text` | No | — | — | `length(reason)` | Requester's reason | FR-STA-011 | Internal |
| `state` | `text` | No | `'PENDING'` | IDX | `state` | Request state | FR-STA-007 | Internal |
| `requested_by` | `uuid` | No | — | — | — | Requester staff id | FR-STA-007 | Internal |
| `requested_at` | `timestamptz` | No | `now()` | — | — | Request time | FR-STA-007 | Internal |
| `decided_by` | `uuid` | Yes | — | — | — | Approver or rejecter staff id | FR-STA-007 | Internal |
| `decided_at` | `timestamptz` | Yes | — | — | — | Decision time | FR-STA-007 | Internal |
| `decision_reason` | `text` | Yes | — | — | — | Reason, required on rejection | FR-STA-011 | Internal |
| `executed_by` | `uuid` | Yes | — | — | — | Executor staff id | FR-STA-007 | Internal |
| `executed_at` | `timestamptz` | Yes | — | — | — | Execution time | FR-STA-007 | Internal |
| `oversight_arrangement_id` | `uuid` | Yes | — | FK → oversight_arrangement.id (restrict) | — | Set only when the Business Owner's arrangement relaxed separation | FR-STA-008 | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

Relationships: `approval_request.operation_type` → `approval_policy.operation_type`: many-to-one, required; on delete restrict; `approval_request.oversight_arrangement_id` → `oversight_arrangement.id`: many-to-one, optional; on delete restrict.

Constraints and notes:

- CHECK (oversight_arrangement_id IS NOT NULL OR decided_by IS NULL OR decided_by <> requested_by)
- CHECK (oversight_arrangement_id IS NOT NULL OR executed_by IS NULL OR (executed_by <> decided_by AND (NOT distinct_executor_required OR executed_by <> requested_by)))
- CHECK (state <> 'REJECTED' OR decision_reason IS NOT NULL)

#### Table `oversight_arrangement`

| Property | Value |
|---|---|
| Owning module | `approval` |
| Purpose | Business Owner's configured arrangement allowing reduced separation for very small staffing (scope pending BA-A02) |
| Created in | Milestone 5 |
| Design status | Conditional |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-STA-008 | Internal |
| `operation_type` | `text` | No | — | FK → approval_policy.operation_type (restrict) | — | Operation it covers | FR-STA-008 | Internal |
| `staff_id` | `uuid` | No | — | — | — | Staff id of the person allowed to act under it | FR-STA-008 | Internal |
| `active_from` | `timestamptz` | No | — | — | — | Start | FR-STA-008 | Internal |
| `active_until` | `timestamptz` | Yes | — | — | — | End; null until ended by the Business Owner | FR-STA-008 | Internal |
| `configured_by` | `uuid` | No | — | — | — | Staff id of the Business Owner who configured it | FR-STA-008 | Internal |
| `reason` | `text` | No | — | — | — | Why it is needed | FR-STA-008 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Creation time | — | Internal |

Relationships: `oversight_arrangement.operation_type` → `approval_policy.operation_type`: many-to-one, required; on delete restrict.

### 5.4 Module `audit` — Audit

#### Table `audit_record`

| Property | Value |
|---|---|
| Owning module | `audit` |
| Purpose | Append-only administrative and security audit record |
| Created in | Milestone 1 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-STA-010 | Internal |
| `occurred_at` | `timestamptz` | No | `now()` | IDX | — | Event time | NFR-OBS-009 | Internal |
| `actor_type` | `text` | No | — | — | `actor_type` | Who acted | NFR-OBS-011 | Internal |
| `actor_id` | `uuid` | Yes | — | IDX | — | Staff or customer id; null for guest and system | NFR-OBS-011 | Internal |
| `action` | `text` | No | — | IDX | — | Action code, for example ORDER_CANCELLED | FR-ADM-009 | Internal |
| `resource_type` | `text` | No | — | — | — | Kind of record | NFR-OBS-011 | Internal |
| `resource_id` | `text` | Yes | — | — | — | Record identifier | NFR-OBS-011 | Internal |
| `previous_values` | `jsonb` | Yes | — | — | — | Changed fields before, personal data reduced to what is needed | FR-STA-010, FR-STA-012 | Personal |
| `new_values` | `jsonb` | Yes | — | — | — | Changed fields after | FR-STA-010 | Personal |
| `reason` | `text` | Yes | — | — | — | Stated reason where required | FR-STA-011 | Internal |
| `approval_request_id` | `uuid` | Yes | — | — | — | Related approval, if any | NFR-OBS-009 | Internal |
| `under_oversight` | `boolean` | No | `false` | — | — | Done under the oversight arrangement | FR-STA-008 | Internal |
| `correlation_id` | `text` | Yes | — | — | — | Request correlation identifier | NFR-OBS-001 | Internal |
| `previous_hash` | `bytea` | Yes | — | — | — | Hash of the previous record (tamper evidence chain) | NFR-OBS-010 | Internal |
| `record_hash` | `bytea` | No | — | — | — | SHA-256 over this record and previous_hash | NFR-OBS-010 | Internal |

Constraints and notes:

- Application database role has INSERT and SELECT only on this table
- Index on (resource_type, resource_id, occurred_at)

### 5.5 Module `configuration` — Business configuration

#### Table `business_setting`

| Property | Value |
|---|---|
| Owning module | `configuration` |
| Purpose | Business operating values maintained by staff; null value means not set |
| Created in | Milestone 1 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `setting_key` | `text` | No | — | PK | — | Key, for example delivery.pricing or pickup.waiting_level_hours | FR-ADM-005 | Internal |
| `value` | `jsonb` | Yes | — | — | — | Value; null means the business has not set it and dependent operations are refused | NFR-CFG-002 | Internal |
| `value_schema` | `text` | No | — | — | — | Name of the validation schema applied before saving | NFR-CFG-003 | Internal |
| `updated_by` | `uuid` | Yes | — | FK → staff_account.id (restrict) | — | Last editor | NFR-CFG-003 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change | NFR-CFG-003 | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

Relationships: `business_setting.updated_by` → `staff_account.id`: many-to-one, optional; on delete restrict.

Constraints and notes:

- Keys are created by migrations with a null value; no business value is seeded

#### Table `service_area`

| Property | Value |
|---|---|
| Owning module | `configuration` |
| Purpose | Delivery service areas; definition method pending UBD-13 |
| Created in | Milestone 3 |
| Design status | Conditional |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-DLV-001 | Internal |
| `code` | `text` | No | — | UQ | — | Stable code | FR-DLV-001 | Internal |
| `name` | `jsonb` | No | — | — | — | Localized name (km, en) | FR-LOC-003 | Public |
| `definition` | `jsonb` | No | — | — | — | Area definition, for example a list of districts; format decided with UBD-13 | FR-DLV-001 | Internal |
| `is_active` | `boolean` | No | `true` | — | — | Accepting deliveries | FR-DLV-001 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Row creation time (UTC) | NFR-LOC-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change time (UTC) | — | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

#### Table `pickup_location`

| Property | Value |
|---|---|
| Owning module | `configuration` |
| Purpose | Pickup location shown to customers; one in Release 1; details pending UBD-32, UBD-33 |
| Created in | Milestone 3 |
| Design status | Conditional |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-PUP-002 | Internal |
| `name` | `jsonb` | No | — | — | — | Localized name | FR-PUP-002 | Public |
| `address` | `jsonb` | No | — | — | — | Localized address text | FR-PUP-002 | Public |
| `collection_hours` | `jsonb` | Yes | — | — | — | Localized hours text; null until set | FR-PUP-002 | Public |
| `is_active` | `boolean` | No | `false` | — | — | Offered at checkout only when active and complete | FR-CHK-010 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Row creation time (UTC) | NFR-LOC-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change time (UTC) | — | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

### 5.6 Module `catalog` — Product catalog

#### Table `category`

| Property | Value |
|---|---|
| Owning module | `catalog` |
| Purpose | Configurable category tree |
| Created in | Milestone 2 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-CAT-002 | Internal |
| `parent_id` | `uuid` | Yes | — | FK → category.id (restrict), IDX | — | Parent; null for top level | FR-CAT-002 | Internal |
| `slug` | `text` | No | — | UQ | — | Address segment | FR-STO-001 | Public |
| `position` | `integer` | No | `0` | — | — | Order among siblings | FR-CAT-002 | Internal |
| `is_visible` | `boolean` | No | `true` | — | — | Shown in storefront navigation | FR-CAT-002 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Row creation time (UTC) | NFR-LOC-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change time (UTC) | — | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

Relationships: `category.parent_id` → `category.id`: many-to-one, optional; on delete restrict.

#### Table `category_translation`

| Property | Value |
|---|---|
| Owning module | `catalog` |
| Purpose | Category name and description per language |
| Created in | Milestone 2 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `category_id` | `uuid` | No | — | PK, FK → category.id (cascade) | — | Category | FR-LOC-003 | Internal |
| `locale` | `text` | No | — | PK | `locale` | Language | FR-LOC-001 | Internal |
| `name` | `text` | No | — | — | — | Name | FR-CAT-002 | Public |
| `description` | `text` | Yes | — | — | — | Optional description | FR-CAT-002 | Public |

Relationships: `category_translation.category_id` → `category.id`: many-to-one, required; on delete cascade.

#### Table `product`

| Property | Value |
|---|---|
| Owning module | `catalog` |
| Purpose | Product record with its lifecycle (SM-01) |
| Created in | Milestone 2 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-CAT-001 | Internal |
| `slug` | `text` | No | — | UQ | — | Address segment | FR-STO-004 | Public |
| `state` | `text` | No | `'DRAFT'` | IDX | `state` | Lifecycle state | FR-CAT-006 | Internal |
| `published_at` | `timestamptz` | Yes | — | — | — | First publication | FR-CAT-006 | Internal |
| `archived_at` | `timestamptz` | Yes | — | — | — | Archival time | FR-CAT-009 | Internal |
| `created_by` | `uuid` | No | — | FK → staff_account.id (restrict) | — | Creator | FR-STA-010 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Row creation time (UTC) | NFR-LOC-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change time (UTC) | — | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

Relationships: `product.created_by` → `staff_account.id`: many-to-one, required; on delete restrict.

#### Table `product_translation`

| Property | Value |
|---|---|
| Owning module | `catalog` |
| Purpose | Product content per language; drives completeness checks and search |
| Created in | Milestone 2 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `product_id` | `uuid` | No | — | PK, FK → product.id (cascade) | — | Product | FR-LOC-006 | Internal |
| `locale` | `text` | No | — | PK | `locale` | Language | FR-LOC-001 | Internal |
| `name` | `text` | No | — | — | — | Product name | FR-CAT-003 | Public |
| `description` | `text` | Yes | — | — | — | Description | FR-CAT-003 | Public |
| `attributes` | `jsonb` | Yes | — | — | — | Maintained characteristics used by filters | FR-STO-003 | Public |
| `search_text` | `tsvector` | Yes | — | — | — | Generated column for the 'simple' text search configuration | FR-STO-002 | Internal |

Relationships: `product_translation.product_id` → `product.id`: many-to-one, required; on delete cascade.

Constraints and notes:

- GIN index on search_text; trigram (pg_trgm) GIN index on name for partial and Khmer matching

#### Table `product_category`

| Property | Value |
|---|---|
| Owning module | `catalog` |
| Purpose | Categories a product belongs to |
| Created in | Milestone 2 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `product_id` | `uuid` | No | — | PK, FK → product.id (cascade) | — | Product | FR-CAT-006 | Internal |
| `category_id` | `uuid` | No | — | PK, FK → category.id (restrict), IDX | — | Category | FR-CAT-006 | Internal |

Relationships: `product_category.product_id` → `product.id`: many-to-one, required; on delete cascade; `product_category.category_id` → `category.id`: many-to-one, required; on delete restrict.

#### Table `product_option`

| Property | Value |
|---|---|
| Owning module | `catalog` |
| Purpose | Variant attribute of a product, for example colour |
| Created in | Milestone 2 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-CAT-004 | Internal |
| `product_id` | `uuid` | No | — | FK → product.id (cascade), IDX | — | Product | FR-CAT-004 | Internal |
| `position` | `integer` | No | — | — | — | Display order | FR-CAT-004 | Internal |
| `name` | `jsonb` | No | — | — | — | Localized name (km, en) | FR-LOC-003 | Public |

Relationships: `product_option.product_id` → `product.id`: many-to-one, required; on delete cascade.

#### Table `product_option_value`

| Property | Value |
|---|---|
| Owning module | `catalog` |
| Purpose | Value of a variant attribute |
| Created in | Milestone 2 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-CAT-004 | Internal |
| `option_id` | `uuid` | No | — | FK → product_option.id (cascade), IDX | — | Attribute | FR-CAT-004 | Internal |
| `position` | `integer` | No | — | — | — | Display order | FR-CAT-004 | Internal |
| `value` | `jsonb` | No | — | — | — | Localized value | FR-LOC-003 | Public |

Relationships: `product_option_value.option_id` → `product_option.id`: many-to-one, required; on delete cascade.

#### Table `sku`

| Property | Value |
|---|---|
| Owning module | `catalog` |
| Purpose | Purchasable variant with a unique SKU code and USD price |
| Created in | Milestone 2 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-CAT-004 | Internal |
| `product_id` | `uuid` | No | — | FK → product.id (restrict), IDX | — | Product | FR-CAT-004 | Internal |
| `sku_code` | `text` | No | — | UQ | — | Business SKU code; unique across the catalog | FR-CAT-004, FR-CAT-005 | Internal |
| `option_signature` | `text` | No | — | — | — | Sorted option value ids; unique per product | FR-CAT-004 | Internal |
| `price_amount` | `numeric(12,2)` | Yes | — | — | `price_amount` | Current price; null until set; publication requires it | FR-CAT-011 | Financial |
| `price_currency` | `char(3)` | No | `'USD'` | — | `price_currency` | Price currency; USD base pricing | FR-CAT-011 | Financial |
| `is_active` | `boolean` | No | `true` | — | — | Offered for sale when the product is published | FR-CAT-010 | Internal |
| `low_stock_level` | `integer` | Yes | — | — | `low_stock_level` | Level set by the business; null means not flagged | FR-INV-006 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Row creation time (UTC) | NFR-LOC-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change time (UTC) | — | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

Relationships: `sku.product_id` → `product.id`: many-to-one, required; on delete restrict.

Constraints and notes:

- UNIQUE (product_id, option_signature)

#### Table `sku_option_value`

| Property | Value |
|---|---|
| Owning module | `catalog` |
| Purpose | Option values that define a SKU |
| Created in | Milestone 2 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `sku_id` | `uuid` | No | — | PK, FK → sku.id (cascade) | — | SKU | FR-CAT-004 | Internal |
| `option_value_id` | `uuid` | No | — | PK, FK → product_option_value.id (restrict) | — | Option value | FR-CAT-004 | Internal |

Relationships: `sku_option_value.sku_id` → `sku.id`: many-to-one, required; on delete cascade; `sku_option_value.option_value_id` → `product_option_value.id`: many-to-one, required; on delete restrict.

#### Table `sku_price_change`

| Property | Value |
|---|---|
| Owning module | `catalog` |
| Purpose | Price change history |
| Created in | Milestone 2 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-CAT-011 | Internal |
| `sku_id` | `uuid` | No | — | FK → sku.id (restrict), IDX | — | SKU | FR-CAT-011 | Internal |
| `previous_amount` | `numeric(12,2)` | Yes | — | — | — | Previous price | FR-CAT-011 | Financial |
| `new_amount` | `numeric(12,2)` | No | — | — | `new_amount` | New price | FR-CAT-011 | Financial |
| `currency` | `char(3)` | No | `'USD'` | — | — | Currency | FR-CAT-011 | Financial |
| `changed_by` | `uuid` | No | — | FK → staff_account.id (restrict) | — | Who changed it | FR-CAT-011 | Internal |
| `reason` | `text` | Yes | — | — | — | Reason where required | FR-STA-011 | Internal |
| `changed_at` | `timestamptz` | No | `now()` | — | — | When | FR-CAT-011 | Internal |

Relationships: `sku_price_change.sku_id` → `sku.id`: many-to-one, required; on delete restrict; `sku_price_change.changed_by` → `staff_account.id`: many-to-one, required; on delete restrict.

#### Table `product_media`

| Property | Value |
|---|---|
| Owning module | `catalog` |
| Purpose | Product images stored in object storage |
| Created in | Milestone 2 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-CAT-008 | Internal |
| `product_id` | `uuid` | No | — | FK → product.id (cascade), IDX | — | Product | FR-CAT-008 | Internal |
| `sku_id` | `uuid` | Yes | — | FK → sku.id (set_null) | — | Variant-specific image, optional | FR-CAT-008 | Internal |
| `storage_key` | `text` | No | — | UQ | — | Object key generated by the server | NFR-SEC-021 | Internal |
| `content_type` | `text` | No | — | — | `content_type` | Verified type | NFR-SEC-021 | Internal |
| `byte_size` | `integer` | No | — | — | `byte_size` | Size (limit proposed TGT-29) | NFR-SEC-021 | Internal |
| `width` | `integer` | No | — | — | — | Pixel width | NFR-PER-004 | Internal |
| `height` | `integer` | No | — | — | — | Pixel height | NFR-PER-004 | Internal |
| `position` | `integer` | No | — | — | — | Display order | FR-CAT-008 | Internal |
| `alt_text` | `jsonb` | No | — | — | — | Text alternative per language | NFR-ACC-005 | Public |
| `created_by` | `uuid` | No | — | FK → staff_account.id (restrict) | — | Uploader | FR-STA-010 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Upload time | — | Internal |

Relationships: `product_media.product_id` → `product.id`: many-to-one, required; on delete cascade; `product_media.sku_id` → `sku.id`: many-to-one, optional; on delete set null; `product_media.created_by` → `staff_account.id`: many-to-one, required; on delete restrict.

### 5.7 Module `inventory` — Inventory and receiving

#### Table `inventory_location`

| Property | Value |
|---|---|
| Owning module | `inventory` |
| Purpose | Inventory location; exactly one active in Release 1 |
| Created in | Milestone 2 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-INV-001 | Internal |
| `code` | `text` | No | — | UQ | — | Stable code | NFR-SCL-005 | Internal |
| `name` | `text` | No | — | — | — | Name entered by staff at setup | FR-INV-001 | Internal |
| `is_active` | `boolean` | No | `true` | — | — | Active location | FR-INV-001 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Row creation time (UTC) | NFR-LOC-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change time (UTC) | — | Internal |

#### Table `inventory_balance`

| Property | Value |
|---|---|
| Owning module | `inventory` |
| Purpose | Current online allocation quantities per SKU and location; available is derived, never stored |
| Created in | Milestone 2 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `sku_id` | `uuid` | No | — | PK, FK → sku.id (restrict) | — | SKU | FR-INV-002 | Internal |
| `location_id` | `uuid` | No | — | PK, FK → inventory_location.id (restrict) | — | Location | NFR-SCL-005 | Internal |
| `sellable` | `integer` | No | `0` | — | `sellable` | Sellable online units, including reserved | FR-INV-002 | Internal |
| `reserved` | `integer` | No | `0` | — | `reserved` | Units held by active reservations | FR-INV-002, NFR-INT-001 | Internal |
| `damaged` | `integer` | No | `0` | — | `damaged` | Damaged units held apart | FR-INV-013 | Internal |
| `returned_pending` | `integer` | No | `0` | — | `returned_pending` | Returned units awaiting inspection | FR-INV-014 | Internal |
| `on_sales_hold` | `boolean` | No | `false` | — | — | Sales hold flag (proposed FR-INV-024, pending BA-A05) | FR-INV-024 | Internal |
| `version` | `bigint` | No | `0` | — | — | Incremented on every change | NFR-INT-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change | — | Internal |

Relationships: `inventory_balance.sku_id` → `sku.id`: many-to-one, required; on delete restrict; `inventory_balance.location_id` → `inventory_location.id`: many-to-one, required; on delete restrict.

Constraints and notes:

- Available = sellable − reserved, computed in queries and views only
- Changed only by the inventory module, in the same transaction as a movement row

#### Table `inventory_movement`

| Property | Value |
|---|---|
| Owning module | `inventory` |
| Purpose | Append-only ledger of every quantity change |
| Created in | Milestone 2 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-INV-003 | Internal |
| `sku_id` | `uuid` | No | — | FK → sku.id (restrict) | — | SKU | FR-INV-003 | Internal |
| `location_id` | `uuid` | No | — | FK → inventory_location.id (restrict) | — | Location | FR-INV-003 | Internal |
| `movement_type` | `text` | No | — | — | `movement_type` | Movement kind | FR-INV-003 | Internal |
| `sellable_delta` | `integer` | No | `0` | — | — | Change to sellable | NFR-INT-007 | Internal |
| `reserved_delta` | `integer` | No | `0` | — | — | Change to reserved | NFR-INT-007 | Internal |
| `damaged_delta` | `integer` | No | `0` | — | — | Change to damaged | NFR-INT-007 | Internal |
| `returned_delta` | `integer` | No | `0` | — | — | Change to returned awaiting inspection | NFR-INT-007 | Internal |
| `reference_type` | `text` | No | — | — | — | Source record kind, for example ORDER_LINE or GOODS_RECEIPT | FR-INV-003 | Internal |
| `reference_id` | `uuid` | No | — | — | — | Source record | FR-INV-003 | Internal |
| `reason` | `text` | Yes | — | — | — | Reason where required | FR-STA-011 | Internal |
| `actor_staff_id` | `uuid` | Yes | — | FK → staff_account.id (restrict) | — | Staff member; null for system movements | FR-INV-003 | Internal |
| `correlation_id` | `text` | Yes | — | — | — | Request correlation | NFR-OBS-001 | Internal |
| `occurred_at` | `timestamptz` | No | `now()` | — | — | Time | FR-INV-003 | Internal |

Relationships: `inventory_movement.sku_id` → `sku.id`: many-to-one, required; on delete restrict; `inventory_movement.location_id` → `inventory_location.id`: many-to-one, required; on delete restrict; `inventory_movement.actor_staff_id` → `staff_account.id`: many-to-one, optional; on delete restrict.

Constraints and notes:

- UNIQUE (movement_type, reference_type, reference_id, sku_id): one movement per source event, prevents duplicate effects
- Index on (sku_id, occurred_at)
- No UPDATE or DELETE grants for the application role

#### Table `inventory_reservation`

| Property | Value |
|---|---|
| Owning module | `inventory` |
| Purpose | One reservation per order line (SM-04) |
| Created in | Milestone 4 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-INV-015 | Internal |
| `order_line_id` | `uuid` | No | — | UQ | — | Order line; no foreign key across modules, uniqueness gives one reservation per line | NFR-INT-003 | Internal |
| `sku_id` | `uuid` | No | — | FK → sku.id (restrict), IDX | — | SKU | FR-INV-015 | Internal |
| `location_id` | `uuid` | No | — | FK → inventory_location.id (restrict) | — | Location | NFR-SCL-005 | Internal |
| `quantity` | `integer` | No | — | — | `quantity` | Units held | FR-INV-015 | Internal |
| `state` | `text` | No | `'ACTIVE'` | — | `state` | Reservation state; terminal states never change | FR-INV-017, NFR-INT-005 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Reserved at | FR-INV-015 | Internal |
| `ended_at` | `timestamptz` | Yes | — | — | — | Consumed or released at | FR-INV-017 | Internal |
| `end_reason` | `text` | Yes | — | — | — | DISPATCHED, COLLECTED, CANCELLED, EXPIRED, UNCOLLECTED_CANCELLED | FR-INV-018 | Internal |

Relationships: `inventory_reservation.sku_id` → `sku.id`: many-to-one, required; on delete restrict; `inventory_reservation.location_id` → `inventory_location.id`: many-to-one, required; on delete restrict.

Constraints and notes:

- CHECK ((state = 'ACTIVE') = (ended_at IS NULL))

#### Table `goods_receipt`

| Property | Value |
|---|---|
| Owning module | `inventory` |
| Purpose | Goods received into the online allocation without purchase orders |
| Created in | Milestone 2 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-SUP-001 | Internal |
| `receipt_number` | `text` | No | — | UQ | — | Human-readable number | FR-SUP-003 | Internal |
| `source_description` | `text` | No | — | — | — | Source as text; supplier records are Release 2 | FR-SUP-003 | Internal |
| `state` | `text` | No | `'DRAFT'` | — | `state` | Draft or confirmed; confirmation happens once | FR-SUP-005 | Internal |
| `received_at` | `timestamptz` | No | — | — | — | When goods arrived | FR-SUP-003 | Internal |
| `received_by` | `uuid` | No | — | FK → staff_account.id (restrict) | — | Receiver | FR-SUP-003 | Internal |
| `confirmed_at` | `timestamptz` | Yes | — | — | — | Confirmation time | FR-SUP-005 | Internal |
| `note` | `text` | Yes | — | — | — | Note | FR-SUP-004 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Row creation time (UTC) | NFR-LOC-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change time (UTC) | — | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

Relationships: `goods_receipt.received_by` → `staff_account.id`: many-to-one, required; on delete restrict.

#### Table `goods_receipt_line`

| Property | Value |
|---|---|
| Owning module | `inventory` |
| Purpose | Counted quantities per SKU in a receipt |
| Created in | Milestone 2 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-SUP-002 | Internal |
| `receipt_id` | `uuid` | No | — | FK → goods_receipt.id (cascade), IDX | — | Receipt | FR-SUP-002 | Internal |
| `sku_id` | `uuid` | No | — | FK → sku.id (restrict) | — | SKU | FR-SUP-002 | Internal |
| `stated_quantity` | `integer` | Yes | — | — | `stated_quantity` | Quantity the source stated | FR-SUP-004 | Internal |
| `counted_quantity` | `integer` | No | — | — | `counted_quantity` | Counted quantity | FR-SUP-002 | Internal |
| `damaged_quantity` | `integer` | No | `0` | — | `damaged_quantity` | Units found damaged | FR-SUP-002 | Internal |
| `note` | `text` | Yes | — | — | — | Discrepancy note | FR-SUP-004 | Internal |

Relationships: `goods_receipt_line.receipt_id` → `goods_receipt.id`: many-to-one, required; on delete cascade; `goods_receipt_line.sku_id` → `sku.id`: many-to-one, required; on delete restrict.

Constraints and notes:

- UNIQUE (receipt_id, sku_id)

#### Table `allocation_transfer`

| Property | Value |
|---|---|
| Owning module | `inventory` |
| Purpose | Transfer between store stock and the online allocation |
| Created in | Milestone 2 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-INV-007 | Internal |
| `sku_id` | `uuid` | No | — | FK → sku.id (restrict), IDX | — | SKU | FR-INV-007 | Internal |
| `direction` | `text` | No | — | — | `direction` | Direction | FR-INV-007 | Internal |
| `quantity` | `integer` | No | — | — | `quantity` | Units | FR-INV-007 | Internal |
| `reason` | `text` | No | — | — | — | Reason | FR-INV-007 | Internal |
| `state` | `text` | No | — | — | `state` | State | FR-INV-008 | Internal |
| `requested_by` | `uuid` | No | — | FK → staff_account.id (restrict) | — | Requester | FR-INV-007 | Internal |
| `performed_by` | `uuid` | Yes | — | FK → staff_account.id (restrict) | — | Who carried it out | FR-INV-007 | Internal |
| `approval_request_id` | `uuid` | Yes | — | FK → approval_request.id (restrict) | — | Approval when configured as sensitive | FR-INV-008 | Internal |
| `completed_at` | `timestamptz` | Yes | — | — | — | Completion | FR-INV-007 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Row creation time (UTC) | NFR-LOC-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change time (UTC) | — | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

Relationships: `allocation_transfer.sku_id` → `sku.id`: many-to-one, required; on delete restrict; `allocation_transfer.requested_by` → `staff_account.id`: many-to-one, required; on delete restrict; `allocation_transfer.performed_by` → `staff_account.id`: many-to-one, optional; on delete restrict; `allocation_transfer.approval_request_id` → `approval_request.id`: many-to-one, optional; on delete restrict.

#### Table `stock_count`

| Property | Value |
|---|---|
| Owning module | `inventory` |
| Purpose | Physical count of the online allocation and its discrepancy |
| Created in | Milestone 2 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-INV-012 | Internal |
| `sku_id` | `uuid` | No | — | FK → sku.id (restrict), IDX | — | SKU | FR-INV-012 | Internal |
| `recorded_sellable` | `integer` | No | — | — | — | Sellable at count time | FR-INV-012 | Internal |
| `recorded_reserved` | `integer` | No | — | — | — | Reserved at count time | FR-INV-012 | Internal |
| `counted_quantity` | `integer` | No | — | — | `counted_quantity` | Counted units | FR-INV-012 | Internal |
| `discrepancy_state` | `text` | No | — | IDX | `discrepancy_state` | Discrepancy state | NFR-INT-009 | Internal |
| `counted_by` | `uuid` | No | — | FK → staff_account.id (restrict) | — | Counter | FR-INV-012 | Internal |
| `counted_at` | `timestamptz` | No | — | — | — | Count time | FR-INV-012 | Internal |
| `note` | `text` | Yes | — | — | — | Note | FR-INV-012 | Internal |
| `resolved_at` | `timestamptz` | Yes | — | — | — | Resolution time | NFR-INT-009 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Row creation time (UTC) | NFR-LOC-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change time (UTC) | — | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

Relationships: `stock_count.sku_id` → `sku.id`: many-to-one, required; on delete restrict; `stock_count.counted_by` → `staff_account.id`: many-to-one, required; on delete restrict.

#### Table `stock_adjustment`

| Property | Value |
|---|---|
| Owning module | `inventory` |
| Purpose | Adjustment request executed only after independent approval |
| Created in | Milestone 2 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-INV-009 | Internal |
| `sku_id` | `uuid` | No | — | FK → sku.id (restrict), IDX | — | SKU | FR-INV-009 | Internal |
| `bucket` | `text` | No | — | — | `bucket` | Quantity changed | FR-INV-009 | Internal |
| `quantity_delta` | `integer` | No | — | — | `quantity_delta` | Signed change | FR-INV-009 | Internal |
| `reason` | `text` | No | — | — | — | Reason | FR-STA-011 | Internal |
| `evidence_note` | `text` | Yes | — | — | — | Evidence | FR-INV-009 | Internal |
| `state` | `text` | No | — | IDX | `state` | State | FR-INV-010, FR-INV-011 | Internal |
| `stock_count_id` | `uuid` | Yes | — | FK → stock_count.id (restrict) | — | Count that caused it | FR-INV-012 | Internal |
| `approval_request_id` | `uuid` | No | — | FK → approval_request.id (restrict) | — | Approval record | FR-INV-010 | Internal |
| `requested_by` | `uuid` | No | — | FK → staff_account.id (restrict) | — | Requester | FR-INV-009 | Internal |
| `executed_by` | `uuid` | Yes | — | FK → staff_account.id (restrict) | — | Executor | FR-INV-010 | Internal |
| `executed_at` | `timestamptz` | Yes | — | — | — | Execution | FR-INV-010 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Row creation time (UTC) | NFR-LOC-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change time (UTC) | — | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

Relationships: `stock_adjustment.sku_id` → `sku.id`: many-to-one, required; on delete restrict; `stock_adjustment.stock_count_id` → `stock_count.id`: many-to-one, optional; on delete restrict; `stock_adjustment.approval_request_id` → `approval_request.id`: many-to-one, required; on delete restrict; `stock_adjustment.requested_by` → `staff_account.id`: many-to-one, required; on delete restrict; `stock_adjustment.executed_by` → `staff_account.id`: many-to-one, optional; on delete restrict.

#### Table `sales_hold`

| Property | Value |
|---|---|
| Owning module | `inventory` |
| Purpose | History of sales holds placed and lifted (proposed FR-INV-024, pending BA-A05) |
| Created in | Milestone 2 |
| Design status | Conditional |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-INV-024 | Internal |
| `sku_id` | `uuid` | No | — | FK → sku.id (restrict), IDX | — | SKU | FR-INV-024 | Internal |
| `stock_count_id` | `uuid` | Yes | — | FK → stock_count.id (restrict) | — | Related discrepancy | FR-INV-024 | Internal |
| `placed_by` | `uuid` | No | — | FK → staff_account.id (restrict) | — | Who placed it | FR-INV-024 | Internal |
| `placed_reason` | `text` | No | — | — | — | Why | FR-INV-024 | Internal |
| `placed_at` | `timestamptz` | No | `now()` | — | — | When | FR-INV-024 | Internal |
| `lifted_by` | `uuid` | Yes | — | FK → staff_account.id (restrict) | — | Who lifted it | FR-INV-024 | Internal |
| `lifted_reason` | `text` | Yes | — | — | — | Why | FR-INV-024 | Internal |
| `lifted_at` | `timestamptz` | Yes | — | — | — | When | FR-INV-024 | Internal |

Relationships: `sales_hold.sku_id` → `sku.id`: many-to-one, required; on delete restrict; `sales_hold.stock_count_id` → `stock_count.id`: many-to-one, optional; on delete restrict; `sales_hold.placed_by` → `staff_account.id`: many-to-one, required; on delete restrict; `sales_hold.lifted_by` → `staff_account.id`: many-to-one, optional; on delete restrict.

Constraints and notes:

- Partial unique index on (sku_id) where lifted_at IS NULL: one open hold per SKU

### 5.8 Module `setup` — Initial data setup

#### Table `import_batch`

| Property | Value |
|---|---|
| Owning module | `setup` |
| Purpose | Initial catalog or opening stock import, approved before it takes effect |
| Created in | Milestone 2 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-MIG-001 | Internal |
| `kind` | `text` | No | — | — | `kind` | Import kind | FR-MIG-001, FR-MIG-004 | Internal |
| `storage_key` | `text` | Yes | — | — | — | Uploaded file, if any; manual entry has none | FR-MIG-001 | Internal |
| `state` | `text` | No | — | — | `state` | State | FR-MIG-006 | Internal |
| `row_count` | `integer` | No | `0` | — | — | Rows | FR-MIG-007 | Internal |
| `error_count` | `integer` | No | `0` | — | — | Rows with errors | FR-MIG-002 | Internal |
| `created_by` | `uuid` | No | — | FK → staff_account.id (restrict) | — | Importer | FR-MIG-006 | Internal |
| `approval_request_id` | `uuid` | Yes | — | FK → approval_request.id (restrict) | — | Approval by someone other than the importer | FR-MIG-006 | Internal |
| `applied_at` | `timestamptz` | Yes | — | — | — | Applied | FR-MIG-007 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Row creation time (UTC) | NFR-LOC-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change time (UTC) | — | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

Relationships: `import_batch.created_by` → `staff_account.id`: many-to-one, required; on delete restrict; `import_batch.approval_request_id` → `approval_request.id`: many-to-one, optional; on delete restrict.

#### Table `import_row`

| Property | Value |
|---|---|
| Owning module | `setup` |
| Purpose | Row of an import with validation results |
| Created in | Milestone 2 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-MIG-002 | Internal |
| `batch_id` | `uuid` | No | — | FK → import_batch.id (cascade) | — | Batch | FR-MIG-002 | Internal |
| `row_number` | `integer` | No | — | — | — | Position | FR-MIG-002 | Internal |
| `data` | `jsonb` | No | — | — | — | Entered or imported values | FR-MIG-001 | Internal |
| `errors` | `jsonb` | Yes | — | — | — | Validation errors | FR-MIG-002 | Internal |
| `duplicate_of` | `text` | Yes | — | — | — | Suspected duplicate SKU or product | FR-MIG-003 | Internal |
| `counted_quantity` | `integer` | Yes | — | — | `counted_quantity` | Opening count, for opening stock rows | FR-MIG-004 | Internal |
| `recorded_quantity` | `integer` | Yes | — | — | `recorded_quantity` | Quantity in existing paper records, if any | FR-MIG-004 | Internal |
| `online_allocation` | `integer` | Yes | — | — | `online_allocation` | Initial online allocation decided by the business | FR-MIG-005 | Internal |

Relationships: `import_row.batch_id` → `import_batch.id`: many-to-one, required; on delete cascade.

Constraints and notes:

- UNIQUE (batch_id, row_number)

### 5.9 Module `cart` — Shopping cart

#### Table `cart`

| Property | Value |
|---|---|
| Owning module | `cart` |
| Purpose | Shopping cart of a guest browser or registered customer; holds no reservation |
| Created in | Milestone 3 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-CHK-004 | Internal |
| `customer_id` | `uuid` | Yes | — | FK → customer_account.id (cascade), UQ | — | Registered owner; null for a guest cart | FR-CHK-004 | Internal |
| `guest_token_hmac` | `bytea` | Yes | — | UQ | — | HMAC of the random cart token in the guest's HttpOnly cookie | FR-CHK-004 | Restricted |
| `locale` | `text` | No | — | — | `locale` | Language at last use | FR-LOC-002 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Created | — | Internal |
| `last_activity_at` | `timestamptz` | No | `now()` | IDX | — | Last change; retention applied when approved (UBD-58) | FR-CHK-005 | Internal |

Relationships: `cart.customer_id` → `customer_account.id`: one-to-one, optional; on delete cascade.

Constraints and notes:

- CHECK (customer_id IS NOT NULL OR guest_token_hmac IS NOT NULL)

#### Table `cart_item`

| Property | Value |
|---|---|
| Owning module | `cart` |
| Purpose | Line in a cart |
| Created in | Milestone 3 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-CHK-001 | Internal |
| `cart_id` | `uuid` | No | — | FK → cart.id (cascade) | — | Cart | FR-CHK-001 | Internal |
| `sku_id` | `uuid` | No | — | FK → sku.id (cascade) | — | SKU | FR-CHK-001 | Internal |
| `quantity` | `integer` | No | — | — | `quantity` | Requested quantity | FR-CHK-002 | Internal |
| `price_seen_amount` | `numeric(12,2)` | Yes | — | — | — | Price when last shown, used only to tell the customer about a change | FR-CHK-003 | Financial |
| `added_at` | `timestamptz` | No | `now()` | — | — | Added | FR-CHK-001 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Changed | FR-CHK-002 | Internal |

Relationships: `cart_item.cart_id` → `cart.id`: many-to-one, required; on delete cascade; `cart_item.sku_id` → `sku.id`: many-to-one, required; on delete cascade.

Constraints and notes:

- UNIQUE (cart_id, sku_id)

### 5.10 Module `ordering` — Checkout and orders

#### Table `customer_order`

| Property | Value |
|---|---|
| Owning module | `ordering` |
| Purpose | Placed order with snapshots and its order lifecycle (SM-02) |
| Created in | Milestone 4 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-ORD-001 | Internal |
| `order_reference` | `text` | No | — | UQ | — | Public reference, random, not a secret and not proof of access | FR-ORD-001 | Personal |
| `customer_id` | `uuid` | Yes | — | FK → customer_account.id (restrict), IDX | — | Registered owner; null for a guest order | FR-ACC-007, FR-ACC-012 | Internal |
| `state` | `text` | No | — | IDX | `state` | Order state | FR-ORD-004 | Internal |
| `fulfillment_method` | `text` | No | — | — | `fulfillment_method` | Method chosen | FR-CHK-008 | Internal |
| `locale` | `text` | No | — | — | `locale` | Language stored with the order | NFR-LOC-004 | Internal |
| `contact_name` | `text` | No | — | — | — | Contact name snapshot | FR-ORD-002 | Personal |
| `contact_phone` | `text` | No | — | — | — | Contact phone snapshot | FR-ORD-002 | Personal |
| `contact_email` | `citext` | Yes | — | — | — | Contact email snapshot | FR-ORD-002 | Personal |
| `currency` | `char(3)` | No | — | — | `currency` | Transaction currency in Release 1 pending UBD-10 | FR-PAY-027 | Financial |
| `subtotal_amount` | `numeric(12,2)` | No | — | — | `subtotal_amount` | Sum of line totals | FR-CHK-013 | Financial |
| `delivery_charge_amount` | `numeric(12,2)` | Yes | — | — | `delivery_charge_amount` | Delivery charge; required for delivery orders, determined by approved pricing | FR-CHK-014 | Financial |
| `total_amount` | `numeric(12,2)` | No | — | — | `total_amount` | Total shown and placed | FR-CHK-013 | Financial |
| `pickup_location_id` | `uuid` | Yes | — | FK → pickup_location.id (restrict) | — | Pickup location for pickup orders | FR-CHK-010 | Internal |
| `fulfillment_estimate` | `jsonb` | Yes | — | — | — | Estimate text shown at placement, if configured | FR-CHK-011 | Internal |
| `terms_accepted_at` | `timestamptz` | Yes | — | — | — | Terms acceptance where required | FR-CHK-016 | Internal |
| `placed_at` | `timestamptz` | No | `now()` | IDX | — | Placement time | FR-ORD-001 | Internal |
| `confirmed_at` | `timestamptz` | Yes | — | — | — | Confirmation | FR-ORD-005 | Internal |
| `completed_at` | `timestamptz` | Yes | — | — | — | Completion | FR-ORD-008 | Internal |
| `closed_at` | `timestamptz` | Yes | — | — | — | Cancellation or expiry time | FR-RET-005 | Internal |
| `close_reason` | `text` | Yes | — | — | — | Cancellation or expiry reason | FR-RET-004 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Row creation time (UTC) | NFR-LOC-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change time (UTC) | — | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

Relationships: `customer_order.customer_id` → `customer_account.id`: many-to-one, optional; on delete restrict; `customer_order.pickup_location_id` → `pickup_location.id`: many-to-one, optional; on delete restrict.

Constraints and notes:

- CHECK (fulfillment_method <> 'DELIVERY' OR delivery_charge_amount IS NOT NULL)
- CHECK (fulfillment_method <> 'PICKUP' OR pickup_location_id IS NOT NULL)
- CHECK (total_amount = subtotal_amount + COALESCE(delivery_charge_amount, 0))

#### Table `order_line`

| Property | Value |
|---|---|
| Owning module | `ordering` |
| Purpose | Order line snapshot |
| Created in | Milestone 4 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-ORD-002 | Internal |
| `order_id` | `uuid` | No | — | FK → customer_order.id (restrict), IDX | — | Order | FR-ORD-002 | Internal |
| `line_number` | `integer` | No | — | — | `line_number` | Position | FR-ORD-002 | Internal |
| `sku_id` | `uuid` | No | — | FK → sku.id (restrict) | — | SKU ordered | FR-ORD-002 | Internal |
| `sku_code` | `text` | No | — | — | — | SKU code snapshot | FR-ORD-002 | Internal |
| `product_name` | `jsonb` | No | — | — | — | Product name snapshot in both languages | FR-ORD-002, NFR-INT-011 | Internal |
| `option_summary` | `jsonb` | No | — | — | — | Variant values snapshot | FR-ORD-002 | Internal |
| `unit_price_amount` | `numeric(12,2)` | No | — | — | `unit_price_amount` | Price at placement | FR-ORD-002 | Financial |
| `quantity` | `integer` | No | — | — | `quantity` | Quantity | FR-ORD-002 | Internal |
| `line_total_amount` | `numeric(12,2)` | No | — | — | — | unit price × quantity | FR-CHK-013 | Financial |

Relationships: `order_line.order_id` → `customer_order.id`: many-to-one, required; on delete restrict; `order_line.sku_id` → `sku.id`: many-to-one, required; on delete restrict.

Constraints and notes:

- UNIQUE (order_id, line_number)
- UNIQUE (order_id, sku_id): one line per SKU
- CHECK (line_total_amount = unit_price_amount * quantity)

#### Table `order_address`

| Property | Value |
|---|---|
| Owning module | `ordering` |
| Purpose | Delivery address snapshot of a delivery order |
| Created in | Milestone 4 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `order_id` | `uuid` | No | — | PK, FK → customer_order.id (restrict) | — | Order | FR-ORD-002 | Internal |
| `recipient_name` | `text` | No | — | — | — | Recipient | FR-ORD-002 | Personal |
| `recipient_phone` | `text` | No | — | — | — | Phone | FR-ORD-002 | Personal |
| `address_line` | `text` | No | — | — | — | Address | FR-ORD-002 | Personal |
| `commune` | `text` | Yes | — | — | — | Commune or sangkat | FR-LOC-008 | Personal |
| `district` | `text` | Yes | — | — | — | District or khan | FR-LOC-008 | Personal |
| `province` | `text` | No | — | — | — | City or province | FR-LOC-008 | Personal |
| `landmark` | `text` | Yes | — | — | — | Directions | FR-LOC-008 | Personal |
| `service_area_id` | `uuid` | No | — | FK → service_area.id (restrict) | — | Area matched at placement | FR-CHK-009 | Internal |

Relationships: `order_address.order_id` → `customer_order.id`: one-to-one, required; on delete restrict; `order_address.service_area_id` → `service_area.id`: many-to-one, required; on delete restrict.

#### Table `order_payment`

| Property | Value |
|---|---|
| Owning module | `ordering` |
| Purpose | Payment lifecycle state (SM-03) of an order; methods pending UBD-11; no provider data |
| Created in | Milestone 4 |
| Design status | Conditional |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `order_id` | `uuid` | No | — | PK, FK → customer_order.id (restrict) | — | Order | FR-ORD-006 | Internal |
| `method_code` | `text` | No | — | — | — | Approved payment method code from configuration; none exists until approved | FR-CHK-012, FR-PAY-001 | Internal |
| `state` | `text` | No | — | — | `state` | Payment state | FR-PAY-005 | Financial |
| `amount_due` | `numeric(12,2)` | No | — | — | `amount_due` | Amount due | FR-PAY-004 | Financial |
| `currency` | `char(3)` | No | — | — | — | Currency | FR-PAY-004 | Financial |
| `payment_deadline_at` | `timestamptz` | Yes | — | — | — | Online payment reservation deadline (15 minutes conditional, SEL-08); null for cash on delivery and pay at pickup | FR-PAY-009 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Row creation time (UTC) | NFR-LOC-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change time (UTC) | — | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

Relationships: `order_payment.order_id` → `customer_order.id`: one-to-one, required; on delete restrict.

#### Table `order_lifecycle_event`

| Property | Value |
|---|---|
| Owning module | `ordering` |
| Purpose | State change history of every order lifecycle: order, payment, reservation, fulfillment, return |
| Created in | Milestone 4 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-ORD-007 | Internal |
| `order_id` | `uuid` | No | — | FK → customer_order.id (restrict), IDX | — | Order | FR-ORD-007 | Internal |
| `lifecycle` | `text` | No | — | — | `lifecycle` | Which lifecycle changed | FR-ORD-006 | Internal |
| `from_state` | `text` | Yes | — | — | — | Previous state | FR-ORD-007 | Internal |
| `to_state` | `text` | No | — | — | — | New state | FR-ORD-007 | Internal |
| `actor_type` | `text` | No | — | — | `actor_type` | Who | FR-ORD-007 | Internal |
| `actor_id` | `uuid` | Yes | — | — | — | Staff or customer id | FR-ORD-007 | Internal |
| `reason` | `text` | Yes | — | — | — | Reason | FR-STA-011 | Internal |
| `occurred_at` | `timestamptz` | No | `now()` | — | — | When | FR-ORD-007 | Internal |

Relationships: `order_lifecycle_event.order_id` → `customer_order.id`: many-to-one, required; on delete restrict.

Constraints and notes:

- Written through the ordering module's history API by any module that changes a lifecycle of the order, in the same transaction

#### Table `order_exception`

| Property | Value |
|---|---|
| Owning module | `ordering` |
| Purpose | Order that cannot proceed normally |
| Created in | Milestone 4 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-ORD-011 | Internal |
| `order_id` | `uuid` | No | — | FK → customer_order.id (restrict), IDX | — | Order | FR-ORD-011 | Internal |
| `source` | `text` | No | — | — | `source` | Raised by | FR-ORD-011, FR-INV-011 | Internal |
| `description` | `text` | No | — | — | — | What is wrong | FR-ORD-011 | Internal |
| `state` | `text` | No | `'OPEN'` | IDX | `state` | State | FR-ORD-011 | Internal |
| `assigned_to` | `uuid` | Yes | — | FK → staff_account.id (restrict) | — | Responsible staff | FR-ORD-011 | Internal |
| `resolution` | `text` | Yes | — | — | — | Action taken | FR-ORD-011 | Internal |
| `raised_at` | `timestamptz` | No | `now()` | — | — | Raised | FR-ORD-011 | Internal |
| `resolved_by` | `uuid` | Yes | — | FK → staff_account.id (restrict) | — | Resolver | FR-ORD-011 | Internal |
| `resolved_at` | `timestamptz` | Yes | — | — | — | Resolved | FR-ORD-011 | Internal |
| `stock_adjustment_id` | `uuid` | Yes | — | FK → stock_adjustment.id (restrict); unique with `order_id` where not null (`order_exception_adjustment_order_key`) | `order_exception_inventory_check`: set exactly when `source = 'INVENTORY'` | Approved stock reduction that was blocked by this order's reservation (AWS-01, migration V202612081510). `source` values: `STAFF`, `DELIVERY`, `PICKUP_CODE`, `INVENTORY` | FR-INV-011, AC-INV-008 | Internal |

Relationships: `order_exception.order_id` → `customer_order.id`: many-to-one, required; on delete restrict; `order_exception.assigned_to` → `staff_account.id`: many-to-one, optional; on delete restrict; `order_exception.resolved_by` → `staff_account.id`: many-to-one, optional; on delete restrict.

### 5.11 Module `fulfillment` — Delivery and pickup

#### Table `fulfillment`

| Property | Value |
|---|---|
| Owning module | `fulfillment` |
| Purpose | Delivery or pickup lifecycle of a confirmed order (SM-05, SM-06) |
| Created in | Milestone 4 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-ORD-012 | Internal |
| `order_id` | `uuid` | No | — | FK → customer_order.id (restrict), UQ | — | Order | FR-ORD-012 | Internal |
| `method` | `text` | No | — | — | `method` | Method | FR-ORD-012 | Internal |
| `state` | `text` | No | — | IDX | — | Delivery or pickup state; allowed values depend on method (check constraint) | FR-DLV-006, FR-PUP-008 | Internal |
| `prepared_at` | `timestamptz` | Yes | — | — | — | Preparation complete | FR-DLV-002, FR-PUP-003 | Internal |
| `prepared_by` | `uuid` | Yes | — | FK → staff_account.id (restrict) | — | Preparer | FR-DLV-002 | Internal |
| `ready_at` | `timestamptz` | Yes | — | — | — | Ready for pickup; waiting time counts from here | FR-PUP-004, FR-PUP-009 | Internal |
| `stock_deducted_at` | `timestamptz` | Yes | — | — | — | Set once at dispatch or collection; never set twice | FR-DLV-005, FR-PUP-006, NFR-INT-004 | Internal |
| `handover_by` | `uuid` | Yes | — | FK → staff_account.id (restrict) | — | Staff who dispatched or handed over | FR-DLV-005, FR-PUP-006 | Internal |
| `completed_at` | `timestamptz` | Yes | — | — | — | Delivered or collected | FR-DLV-007, FR-PUP-006 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Row creation time (UTC) | NFR-LOC-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change time (UTC) | — | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

Relationships: `fulfillment.order_id` → `customer_order.id`: one-to-one, required; on delete restrict; `fulfillment.prepared_by` → `staff_account.id`: many-to-one, optional; on delete restrict; `fulfillment.handover_by` → `staff_account.id`: many-to-one, optional; on delete restrict.

Constraints and notes:

- CHECK (method = 'DELIVERY' AND state IN ('AWAITING_PREPARATION','PREPARED','ASSIGNED','OUT_FOR_DELIVERY','DELIVERED','FAILED','RETURNED_TO_BUSINESS','CANCELLED') OR method = 'PICKUP' AND state IN ('AWAITING_PREPARATION','READY_FOR_PICKUP','UNCOLLECTED','COLLECTED','RETURNED_TO_STOCK','CANCELLED'))

#### Table `delivery_party`

| Property | Value |
|---|---|
| Owning module | `fulfillment` |
| Purpose | Own delivery staff or third-party providers available for manual assignment; no platform accounts |
| Created in | Milestone 4 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-DLV-004 | Internal |
| `name` | `text` | No | — | — | — | Name | FR-DLV-004 | Personal |
| `kind` | `text` | No | — | — | `kind` | Kind | FR-DLV-004 | Internal |
| `contact_phone` | `text` | Yes | — | — | — | Contact | FR-DLV-004 | Personal |
| `is_active` | `boolean` | No | `true` | — | — | Available for assignment | FR-DLV-004 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Row creation time (UTC) | NFR-LOC-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change time (UTC) | — | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

#### Table `delivery_assignment`

| Property | Value |
|---|---|
| Owning module | `fulfillment` |
| Purpose | Manual assignment of a delivery to a party |
| Created in | Milestone 4 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-DLV-003 | Internal |
| `fulfillment_id` | `uuid` | No | — | FK → fulfillment.id (restrict), IDX | — | Delivery | FR-DLV-003 | Internal |
| `delivery_party_id` | `uuid` | No | — | FK → delivery_party.id (restrict) | — | Party | FR-DLV-003 | Internal |
| `assigned_by` | `uuid` | No | — | FK → staff_account.id (restrict) | — | Staff | FR-DLV-003 | Internal |
| `assigned_at` | `timestamptz` | No | `now()` | — | — | When | FR-DLV-003 | Internal |
| `is_current` | `boolean` | No | `true` | — | — | Current assignment | FR-DLV-003 | Internal |

Relationships: `delivery_assignment.fulfillment_id` → `fulfillment.id`: many-to-one, required; on delete restrict; `delivery_assignment.delivery_party_id` → `delivery_party.id`: many-to-one, required; on delete restrict; `delivery_assignment.assigned_by` → `staff_account.id`: many-to-one, required; on delete restrict.

Constraints and notes:

- Partial unique index on (fulfillment_id) where is_current

#### Table `delivery_attempt`

| Property | Value |
|---|---|
| Owning module | `fulfillment` |
| Purpose | Each time the goods go out for delivery, with its outcome and review |
| Created in | Milestone 4 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-DLV-006 | Internal |
| `fulfillment_id` | `uuid` | No | — | FK → fulfillment.id (restrict) | — | Delivery | FR-DLV-006 | Internal |
| `attempt_number` | `integer` | No | — | — | `attempt_number` | Sequence | FR-DLV-009 | Internal |
| `delivery_party_id` | `uuid` | No | — | FK → delivery_party.id (restrict) | — | Party carrying it | FR-DLV-006 | Internal |
| `started_at` | `timestamptz` | No | `now()` | — | — | Out for delivery | FR-DLV-006 | Internal |
| `outcome` | `text` | Yes | — | — | `outcome` | Outcome; null while out | FR-DLV-007, FR-DLV-008 | Internal |
| `failure_reason` | `text` | Yes | — | — | — | Reason, required when failed | FR-DLV-008 | Internal |
| `outcome_recorded_by` | `uuid` | Yes | — | FK → staff_account.id (restrict) | — | Recorder | FR-DLV-007 | Internal |
| `outcome_recorded_at` | `timestamptz` | Yes | — | — | — | When | FR-DLV-007 | Internal |
| `review_decision` | `text` | Yes | — | — | `review_decision` | Staff review of a failure | FR-DLV-008 | Internal |
| `reviewed_by` | `uuid` | Yes | — | FK → staff_account.id (restrict) | — | Reviewer | FR-DLV-008 | Internal |
| `reviewed_at` | `timestamptz` | Yes | — | — | — | When | FR-DLV-008 | Internal |

Relationships: `delivery_attempt.fulfillment_id` → `fulfillment.id`: many-to-one, required; on delete restrict; `delivery_attempt.delivery_party_id` → `delivery_party.id`: many-to-one, required; on delete restrict; `delivery_attempt.outcome_recorded_by` → `staff_account.id`: many-to-one, optional; on delete restrict; `delivery_attempt.reviewed_by` → `staff_account.id`: many-to-one, optional; on delete restrict.

Constraints and notes:

- UNIQUE (fulfillment_id, attempt_number)
- CHECK (outcome <> 'FAILED' OR failure_reason IS NOT NULL)

#### Table `pickup_authorization`

| Property | Value |
|---|---|
| Owning module | `fulfillment` |
| Purpose | Pickup code of a pickup order: encrypted for redisplay to the owner, keyed hash for lookup |
| Created in | Milestone 4 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `fulfillment_id` | `uuid` | No | — | PK, FK → fulfillment.id (restrict) | — | Pickup fulfillment | FR-PUP-005 | Internal |
| `code_ciphertext` | `bytea` | No | — | — | — | AES-256-GCM encrypted code with key version; decrypted only to show the code to the verified owner | NFR-SEC-034 | Restricted |
| `code_key_version` | `integer` | No | — | — | — | Data key version for rotation | NFR-SEC-029 | Internal |
| `code_lookup_hmac` | `bytea` | No | — | — | — | HMAC-SHA-256 of the code; used to find and verify the code | NFR-SEC-034 | Restricted |
| `issued_at` | `timestamptz` | No | `now()` | — | — | Issued when the order becomes ready for pickup | FR-PUP-005 | Internal |
| `failed_attempts` | `integer` | No | `0` | — | `failed_attempts` | Failed verifications | NFR-SEC-034 | Internal |
| `flagged_at` | `timestamptz` | Yes | — | — | — | Flagged for review after repeated failures (proposed TGT-20) | NFR-SEC-034 | Internal |
| `consumed_at` | `timestamptz` | Yes | — | — | — | Set once at confirmed collection; single use | FR-PUP-006 | Internal |
| `invalidated_at` | `timestamptz` | Yes | — | — | — | Set when the order is cancelled | FR-PUP-006 | Internal |

Relationships: `pickup_authorization.fulfillment_id` → `fulfillment.id`: one-to-one, required; on delete restrict.

Constraints and notes:

- Partial unique index on (code_lookup_hmac) where consumed_at IS NULL AND invalidated_at IS NULL: codes are unique among live pickup orders

#### Table `pickup_follow_up`

| Property | Value |
|---|---|
| Owning module | `fulfillment` |
| Purpose | Reminders and reviews of uncollected pickup orders; no deadline, no automatic action |
| Created in | Milestone 4 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-PUP-011 | Internal |
| `fulfillment_id` | `uuid` | No | — | FK → fulfillment.id (restrict), IDX | — | Pickup | FR-PUP-011 | Internal |
| `kind` | `text` | No | — | — | `kind` | Reminder or review | FR-PUP-011, FR-PUP-012 | Internal |
| `decision` | `text` | Yes | — | — | `decision` | Review decision | FR-PUP-012 | Internal |
| `note` | `text` | Yes | — | — | — | Note | FR-PUP-012 | Internal |
| `staff_id` | `uuid` | No | — | FK → staff_account.id (restrict) | — | Staff | FR-PUP-011 | Internal |
| `occurred_at` | `timestamptz` | No | `now()` | — | — | When | FR-PUP-011 | Internal |

Relationships: `pickup_follow_up.fulfillment_id` → `fulfillment.id`: many-to-one, required; on delete restrict; `pickup_follow_up.staff_id` → `staff_account.id`: many-to-one, required; on delete restrict.

Constraints and notes:

- CHECK ((kind = 'REVIEW') = (decision IS NOT NULL))

### 5.12 Module `aftersales` — Cancellation and returns

#### Table `cancellation_request`

| Property | Value |
|---|---|
| Owning module | `aftersales` |
| Purpose | Customer or guest request to cancel an order, decided by staff |
| Created in | Milestone 5 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-RET-001 | Internal |
| `order_id` | `uuid` | No | — | FK → customer_order.id (restrict) | — | Order | FR-RET-001 | Internal |
| `requested_by_type` | `text` | No | — | — | `requested_by_type` | Requester kind | FR-RET-001 | Internal |
| `requested_by_id` | `uuid` | Yes | — | — | — | Customer or staff id | FR-RET-001 | Internal |
| `reason` | `text` | Yes | — | — | — | Optional customer reason | FR-RET-001 | Personal |
| `state` | `text` | No | `'REQUESTED'` | IDX | `state` | Request state | FR-RET-004 | Internal |
| `decided_by` | `uuid` | Yes | — | FK → staff_account.id (restrict) | — | Decider | FR-RET-004 | Internal |
| `decided_at` | `timestamptz` | Yes | — | — | — | When | FR-RET-004 | Internal |
| `decision_reason` | `text` | Yes | — | — | — | Reason, required on rejection | FR-RET-004 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Requested at | FR-RET-001 | Internal |

Relationships: `cancellation_request.order_id` → `customer_order.id`: many-to-one, required; on delete restrict; `cancellation_request.decided_by` → `staff_account.id`: many-to-one, optional; on delete restrict.

Constraints and notes:

- Partial unique index on (order_id) where state = 'REQUESTED': one open request per order

#### Table `return_request`

| Property | Value |
|---|---|
| Owning module | `aftersales` |
| Purpose | Return request and its lifecycle (SM-07) |
| Created in | Milestone 5 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-RET-007 | Internal |
| `order_id` | `uuid` | No | — | FK → customer_order.id (restrict), IDX | — | Delivered or collected order | FR-RET-007 | Internal |
| `requested_by_type` | `text` | No | — | — | `requested_by_type` | Requester kind | FR-RET-007 | Internal |
| `requested_by_id` | `uuid` | Yes | — | — | — | Customer or staff id | FR-RET-007 | Internal |
| `reason` | `text` | No | — | — | — | Reason | FR-RET-007 | Personal |
| `state` | `text` | No | `'REQUESTED'` | IDX | `state` | State | FR-RET-008 | Internal |
| `decided_by` | `uuid` | Yes | — | FK → staff_account.id (restrict) | — | Decider (role pending UBD-27) | FR-RET-008 | Internal |
| `decided_at` | `timestamptz` | Yes | — | — | — | When | FR-RET-008 | Internal |
| `decision_reason` | `text` | Yes | — | — | — | Reason | FR-RET-008 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Row creation time (UTC) | NFR-LOC-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change time (UTC) | — | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

Relationships: `return_request.order_id` → `customer_order.id`: many-to-one, required; on delete restrict; `return_request.decided_by` → `staff_account.id`: many-to-one, optional; on delete restrict.

#### Table `return_line`

| Property | Value |
|---|---|
| Owning module | `aftersales` |
| Purpose | Order line and quantity requested for return |
| Created in | Milestone 5 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-RET-007 | Internal |
| `return_request_id` | `uuid` | No | — | FK → return_request.id (cascade) | — | Return | FR-RET-007 | Internal |
| `order_line_id` | `uuid` | No | — | FK → order_line.id (restrict) | — | Order line | FR-RET-007 | Internal |
| `quantity` | `integer` | No | — | — | `quantity` | Units; total per line never exceeds supplied minus already returned (checked under lock) | FR-RET-007 | Internal |

Relationships: `return_line.return_request_id` → `return_request.id`: many-to-one, required; on delete cascade; `return_line.order_line_id` → `order_line.id`: many-to-one, required; on delete restrict.

Constraints and notes:

- UNIQUE (return_request_id, order_line_id)

#### Table `returned_goods_item`

| Property | Value |
|---|---|
| Owning module | `aftersales` |
| Purpose | Goods back from a return or a failed delivery, held until inspected and classified |
| Created in | Milestone 5 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-RET-009 | Internal |
| `source_type` | `text` | No | — | — | `source_type` | Where it came from | FR-RET-009, FR-DLV-010 | Internal |
| `return_line_id` | `uuid` | Yes | — | FK → return_line.id (restrict) | — | Return line, for returns | FR-RET-009 | Internal |
| `fulfillment_id` | `uuid` | Yes | — | FK → fulfillment.id (restrict) | — | Delivery, for failed deliveries | FR-DLV-010 | Internal |
| `sku_id` | `uuid` | No | — | FK → sku.id (restrict) | — | SKU | FR-RET-009 | Internal |
| `quantity` | `integer` | No | — | — | `quantity` | Units received | FR-RET-009 | Internal |
| `received_by` | `uuid` | No | — | FK → staff_account.id (restrict) | — | Receiver | FR-RET-009 | Internal |
| `received_at` | `timestamptz` | No | `now()` | — | — | When | FR-RET-009 | Internal |
| `sellable_quantity` | `integer` | Yes | — | — | `sellable_quantity` | Classified sellable after inspection | FR-RET-010 | Internal |
| `damaged_quantity` | `integer` | Yes | — | — | `damaged_quantity` | Classified damaged | FR-RET-010 | Internal |
| `condition_note` | `text` | Yes | — | — | — | Inspection note, required at inspection | FR-RET-010 | Internal |
| `inspected_by` | `uuid` | Yes | — | FK → staff_account.id (restrict) | — | Inspector | FR-RET-010 | Internal |
| `inspected_at` | `timestamptz` | Yes | — | — | — | When | FR-RET-010 | Internal |

Relationships: `returned_goods_item.return_line_id` → `return_line.id`: many-to-one, optional; on delete restrict; `returned_goods_item.fulfillment_id` → `fulfillment.id`: many-to-one, optional; on delete restrict; `returned_goods_item.sku_id` → `sku.id`: many-to-one, required; on delete restrict; `returned_goods_item.received_by` → `staff_account.id`: many-to-one, required; on delete restrict; `returned_goods_item.inspected_by` → `staff_account.id`: many-to-one, optional; on delete restrict.

Constraints and notes:

- CHECK ((source_type = 'RETURN') = (return_line_id IS NOT NULL))
- CHECK (inspected_at IS NULL OR (sellable_quantity + damaged_quantity = quantity AND condition_note IS NOT NULL))

### 5.13 Module `support` — Customer support

#### Table `customer_inquiry`

| Property | Value |
|---|---|
| Owning module | `support` |
| Purpose | Inquiry sent through the contact form |
| Created in | Milestone 5 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-SPT-001 | Internal |
| `customer_id` | `uuid` | Yes | — | FK → customer_account.id (set_null) | — | Signed-in sender, if any | FR-SPT-003 | Internal |
| `sender_name` | `text` | No | — | — | — | Name | FR-SPT-001 | Personal |
| `sender_contact` | `text` | No | — | — | — | Email or phone | FR-SPT-001 | Personal |
| `order_reference_text` | `text` | Yes | — | — | — | Order reference as typed; not linked automatically and discloses nothing | FR-SPT-001 | Personal |
| `message` | `text` | No | — | — | — | Message | FR-SPT-001 | Personal |
| `locale` | `text` | No | — | — | `locale` | Language | FR-LOC-005 | Internal |
| `state` | `text` | No | `'OPEN'` | IDX | `state` | State | FR-SPT-003 | Internal |
| `linked_order_id` | `uuid` | Yes | — | FK → customer_order.id (restrict) | — | Order linked by staff after checking | FR-SPT-003 | Internal |
| `assigned_to` | `uuid` | Yes | — | FK → staff_account.id (restrict) | — | Staff | FR-SPT-003 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Row creation time (UTC) | NFR-LOC-007 | Internal |
| `updated_at` | `timestamptz` | No | `now()` | — | — | Last change time (UTC) | — | Internal |
| `version` | `bigint` | No | `0` | — | — | Optimistic lock version | NFR-REL-005 | Internal |

Relationships: `customer_inquiry.customer_id` → `customer_account.id`: many-to-one, optional; on delete set null; `customer_inquiry.linked_order_id` → `customer_order.id`: many-to-one, optional; on delete restrict; `customer_inquiry.assigned_to` → `staff_account.id`: many-to-one, optional; on delete restrict.

#### Table `inquiry_note`

| Property | Value |
|---|---|
| Owning module | `support` |
| Purpose | Staff notes and replies recorded on an inquiry |
| Created in | Milestone 5 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-SPT-003 | Internal |
| `inquiry_id` | `uuid` | No | — | FK → customer_inquiry.id (cascade), IDX | — | Inquiry | FR-SPT-003 | Internal |
| `staff_id` | `uuid` | No | — | FK → staff_account.id (restrict) | — | Author | FR-SPT-003 | Internal |
| `note` | `text` | No | — | — | — | Note | FR-SPT-003 | Personal |
| `created_at` | `timestamptz` | No | `now()` | — | — | When | FR-SPT-003 | Internal |

Relationships: `inquiry_note.inquiry_id` → `customer_inquiry.id`: many-to-one, required; on delete cascade; `inquiry_note.staff_id` → `staff_account.id`: many-to-one, required; on delete restrict.

### 5.14 Module `notification` — Notifications

#### Table `notification`

| Property | Value |
|---|---|
| Owning module | `notification` |
| Purpose | One notification per event and channel, with delivery state and retries |
| Created in | Milestone 5 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | FR-NOT-010 | Internal |
| `dedup_key` | `text` | No | — | UQ | — | Event id and channel; prevents duplicates | FR-NOT-011 | Internal |
| `recipient_type` | `text` | No | — | — | `recipient_type` | Recipient kind | FR-NOT-010 | Internal |
| `customer_id` | `uuid` | Yes | — | FK → customer_account.id (set_null), IDX | — | Registered recipient | FR-NOT-007 | Internal |
| `order_id` | `uuid` | Yes | — | FK → customer_order.id (restrict) | — | Related order | FR-NOT-010 | Internal |
| `event_type` | `text` | No | — | — | — | For example ORDER_CONFIRMED | FR-NOT-001 | Internal |
| `channel` | `text` | No | — | — | `channel` | Channel kind; external provider pending UBD-25 | FR-NOT-008 | Internal |
| `locale` | `text` | No | — | — | `locale` | Language of the order or account | FR-NOT-009 | Internal |
| `destination` | `text` | Yes | — | — | — | External address, copied at creation | FR-NOT-008 | Personal |
| `payload` | `jsonb` | No | — | — | — | Template variables; no secrets except a guest verification code reference | FR-NOT-010 | Personal |
| `state` | `text` | No | `'PENDING'` | IDX | `state` | Delivery state | FR-NOT-013 | Internal |
| `attempts` | `integer` | No | `0` | — | — | Attempts made | FR-NOT-013 | Internal |
| `next_attempt_at` | `timestamptz` | Yes | — | IDX | — | Next retry; set only by an approved retry policy | FR-NOT-013 | Internal |
| `last_error_category` | `text` | Yes | — | — | — | Failure category, no provider payloads | FR-NOT-013 | Internal |
| `read_at` | `timestamptz` | Yes | — | — | — | Read by the customer (in-app) | FR-NOT-007 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | Created | — | Internal |
| `sent_at` | `timestamptz` | Yes | — | — | — | Sent | FR-NOT-013 | Internal |

Relationships: `notification.customer_id` → `customer_account.id`: many-to-one, optional; on delete set null; `notification.order_id` → `customer_order.id`: many-to-one, optional; on delete restrict.

### 5.15 Module `shared` — Shared kernel

#### Table `idempotency_record`

| Property | Value |
|---|---|
| Owning module | `shared` |
| Purpose | Stored outcomes of idempotent requests |
| Created in | Milestone 1 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | `uuidv7()` | PK | — | Internal identifier | NFR-REL-002 | Internal |
| `scope` | `text` | No | — | — | — | Operation and principal, for example PLACE_ORDER:session or STAFF:id | NFR-REL-002 | Internal |
| `idempotency_key` | `text` | No | — | — | `length(idempotency_key)` | Client-supplied key | NFR-REL-002 | Internal |
| `request_hash` | `bytea` | No | — | — | — | SHA-256 of the canonical request; a different body with the same key is refused | NFR-REL-002 | Internal |
| `response_status` | `integer` | No | — | — | — | HTTP status of the stored outcome | NFR-REL-002 | Internal |
| `resource_type` | `text` | Yes | — | — | — | Created or changed resource | NFR-REL-002 | Internal |
| `resource_id` | `uuid` | Yes | — | — | — | Resource identifier | NFR-REL-002 | Internal |
| `created_at` | `timestamptz` | No | `now()` | — | — | First seen | NFR-REL-002 | Internal |
| `expires_at` | `timestamptz` | No | — | IDX | — | When the record may be purged (proposed 24 hours) | NFR-REL-002 | Internal |

Constraints and notes:

- UNIQUE (scope, idempotency_key)

#### Table `event_publication`

| Property | Value |
|---|---|
| Owning module | `shared` |
| Purpose | Spring Modulith event publication registry: transactional outbox for after-commit listeners (framework schema) |
| Created in | Milestone 1 |
| Design status | Selected |

| Column | Type | Null | Default | Keys and indexes | Check | Business meaning | Requirement | Class |
|---|---|---|---|---|---|---|---|---|
| `id` | `uuid` | No | — | PK | — | Publication identifier | NFR-REL-011 | Internal |
| `listener_id` | `text` | No | — | — | — | Listener that must process the event | NFR-REL-011 | Internal |
| `event_type` | `text` | No | — | — | — | Event class | NFR-REL-011 | Internal |
| `serialized_event` | `text` | No | — | — | — | Event payload; contains identifiers, not personal data | NFR-PRV-004 | Internal |
| `publication_date` | `timestamptz` | No | — | — | — | Published in the business transaction | NFR-REL-011 | Internal |
| `completion_date` | `timestamptz` | Yes | — | IDX | — | Completed by the listener; null means pending or failed | NFR-REL-011 | Internal |

Constraints and notes:

- Exact column set follows the Spring Modulith version selected at Task 13; verified by migration tests
## 6. Required Initial Tables and Later Tables

| Milestone | Tables created |
|---|---|
| Milestone 1 — platform foundation | `customer_account`, `verification_challenge`, `request_throttle`, `spring_session`, `spring_session_attributes`, `staff_account`, `role`, `permission`, `role_permission`, `staff_role_assignment`, `approval_policy`, `approval_request`, `audit_record`, `business_setting`, `idempotency_record`, `event_publication` |
| Milestone 2 — catalog and inventory | `category`, `category_translation`, `product`, `product_translation`, `product_category`, `product_option`, `product_option_value`, `sku`, `sku_option_value`, `sku_price_change`, `product_media`, `inventory_location`, `inventory_balance`, `inventory_movement`, `goods_receipt`, `goods_receipt_line`, `allocation_transfer`, `stock_count`, `stock_adjustment`, `sales_hold`, `import_batch`, `import_row` |
| Milestone 3 — customer commerce | `customer_address`, `service_area`, `pickup_location`, `cart`, `cart_item` |
| Milestone 4 — orders and fulfillment | `inventory_reservation`, `customer_order`, `order_line`, `order_address`, `order_payment`, `order_lifecycle_event`, `order_exception`, `fulfillment`, `delivery_party`, `delivery_assignment`, `delivery_attempt`, `pickup_authorization`, `pickup_follow_up` |
| Milestone 5 — commercial operations | `oversight_arrangement`, `cancellation_request`, `return_request`, `return_line`, `returned_goods_item`, `customer_inquiry`, `inquiry_note`, `notification` |

Task 13 creates no business tables; it creates the Flyway baseline and verifies the migration pipeline. Financial tables (ERD Section 12) are not created before Milestone 6.

### 6.1 Milestone 1 as Implemented (Task 14)

| Migration | Module | Tables |
|---|---|---|
| `V202612070900__shared_baseline` (Task 13) | shared | Schema `commerce` and privileges |
| `V202612070910__identity_create_spring_session` (Task 13) | identity | `spring_session`, `spring_session_attributes` |
| `V202612071000__shared_create_idempotency_record` | shared | `idempotency_record` |
| `V202612071010__audit_create_audit_record` | audit | `audit_record` (no `UPDATE` or `DELETE` for the runtime role; hash chain) |
| `V202612071020__approval_create_approval_tables` | approval | `approval_policy`, `approval_request`; policies for `ACCESS_GRANT` and `STAFF_MFA_RESET` (approve `ACCESS_APPROVE`, execute `STAFF_MANAGE`) |
| `V202612071030__access_create_staff_and_roles` | access | `staff_account`, `staff_recovery_code`, `role`, `permission`, `role_permission`, `staff_role_assignment` |
| `V202612071040__access_insert_permission_catalogue_and_reference_roles` | access | Reference data: permission catalogue, Business Owner and Administrator roles |
| `V202612071050__identity_create_customer_and_challenge_tables` | identity | `customer_account`, `verification_challenge`, `request_throttle` |
| `V202612071060__configuration_create_business_setting` | configuration | `business_setting` |
| `V202612071070__notification_create_notification` | notification | `notification` |

Differences from the plan above:

- `staff_recovery_code` is a separate table (one row per second-factor recovery code, stored as an Argon2id hash with its use time), rather than a column of `staff_account`.
- `notification` is created in Milestone 1, not Milestone 5, because account recovery and staff setup links need the outbox. Messages wait in it until a channel is configured; none is configured in production.
- `event_publication` is not created: Milestone 1 publishes no module events. Messages are written to the `notification` outbox in the same transaction instead. The table will be added with the first event listener.
- No migration applied before Task 14 was changed.

### 6.2 Milestone 2 Catalog and Inventory as Implemented (Task 15A)

| Migration | Module | Tables and data |
|---|---|---|
| `V202612081000__catalog_create_catalog_tables` | catalog | `category`, `category_translation`, `product`, `product_translation` (generated `search_text` with the `simple` configuration; GIN indexes on `search_text`, trigram on `name`, `jsonb_path_ops` on `attributes`), `product_category`, `product_option`, `product_option_value`, `sku` (code format check of UBD-06, unique `sku_code`, unique `(product_id, option_signature)`), `sku_option_value`, `sku_price_change`, `product_media` (key format check, verified content type) |
| `V202612081010__inventory_create_inventory_tables` | inventory | `inventory_location` (unique index allowing one active location), `inventory_balance` (non-negative quantities, `reserved <= sellable`), `inventory_movement` (unique source key, append-only triggers), `goods_receipt_number`, `goods_receipt`, `goods_receipt_line`, `allocation_transfer`, `stock_count`, `stock_adjustment`, `sales_hold` (one open hold per SKU and location) |
| `V202612081020__approval_insert_inventory_operation_policies` | approval | Policies `STOCK_ADJUSTMENT` (requires approval; approve `ADJUSTMENT_APPROVE`, execute `ADJUSTMENT_EXECUTE`; UBD-45 design default) and `ALLOCATION_TRANSFER` (no approval; UBD-61 owner decision 2026-12-08) |
| `V202612081030__access_grant_sales_hold_to_inventory_manager` | access | `SALES_HOLD_MANAGE` granted to the Inventory Manager reference role (BA-A05, owner decision 2026-12-08) |
| `afterMigrate__grants.sql` (repeatable callback, changed) | shared | Revokes `UPDATE`, `DELETE`, `TRUNCATE` on `inventory_movement` and `sku_price_change` from the runtime role |

Differences from Section 5:

| # | Table | Difference | Reason |
|---|---|---|---|
| 1 | `category` | Added `is_active` | FR-CAT-002 retires a category without deleting it; retired categories take no new products and are hidden from the storefront |
| 2 | `allocation_transfer`, `stock_count`, `stock_adjustment`, `sales_hold` | Added `location_id` (FK to `inventory_location`) | Every stock record names the location whose balance it concerns (NFR-SCL-005); one active location in Release 1 |
| 3 | `allocation_transfer` | `state` accepts only `COMPLETED`; completion facts required | UBD-61: transfers need no approval and complete when recorded. `approval_request_id` stays for a future policy change |
| 4 | `goods_receipt` | Added `confirmed_by`; confirmation facts required together | Who confirmed is needed for FR-SUP-005 and is not always the receiver |
| 5 | `goods_receipt_number` | New counter table (year, last value) | Human-readable numbers `GR-<year>-<6 digits>` without gaps from rolled-back sequences being a concern; one row lock per year |
| 6 | `goods_receipt_line` | `damaged_quantity <= counted_quantity` | `counted_quantity` is every unit counted; damaged units are part of it |
| 7 | `stock_count` | Added `resolved_by`, `resolution_reason`; resolution facts required together | NFR-INT-009 requires the resolution to be attributable and explained |
| 8 | `stock_adjustment` | `approval_request_id` unique | One approval request per adjustment |
| 9 | `inventory_movement` | Append-only also by trigger (as `audit_record`) | NFR-INT-016: the ledger cannot be rewritten even by a coding error |
| 10 | `import_batch`, `import_row` | Not created | The initial data import (FR-MIG, `setup` module) is deferred from Task 15A |
| 11 | `event_publication` | Still not created | The only event, `ApprovalStateChanged`, is handled synchronously in the same transaction |

No migration applied before Task 15A was changed.

### 6.3 Cart, Orders, Reservations, and Fulfillment Settings as Implemented (Task 16A)

| Migration | Module | Tables and data |
|---|---|---|
| `V202612081100__configuration_create_service_area_and_pickup_location` | configuration | `service_area` (code format check, `name` with `km` and `en`, `definition.provinces` a non-empty array), `pickup_location` (bilingual `name` and `address`; unique index allowing one active, inactive by default). No row is created (UBD-13, UBD-32) |
| `V202612081110__identity_create_customer_address` | identity | `customer_address` (phone check `^\+855[1-9][0-9]{7,8}$`; one default per customer by partial unique index) |
| `V202612081115__identity_add_storefront_throttle_scopes` | identity | `request_throttle` scope check gains `ORDER_PLACEMENT_SOURCE` and `CART_CHANGE_SOURCE` |
| `V202612081120__cart_create_cart_tables` | cart | `cart` (exactly one of `customer_id`, unique, cascade on account deletion, and `guest_token_hmac`, unique), `cart_item` (unique `(cart_id, sku_id)`, quantity 1 to 999) |
| `V202612081130__ordering_create_order_tables` | ordering | `customer_order`, `order_line`, `order_address`, `order_payment`, `order_lifecycle_event` (append-only trigger) |
| `V202612081140__inventory_create_inventory_reservation` | inventory | `inventory_reservation` (guard trigger: no deletion, no change after a final state, only `state`, `ended_at`, `end_reason` change) |
| `afterMigrate__grants.sql` (repeatable callback, changed) | shared | Revokes `UPDATE`, `DELETE`, `TRUNCATE` on `order_line`, `order_address`, `order_lifecycle_event`; `DELETE`, `TRUNCATE` on `customer_order`, `order_payment`, `inventory_reservation` |

Differences from Section 5:

| # | Table | Difference | Reason |
|---|---|---|---|
| 1 | `customer_order` | `contact_email` not created | Owner decision of 2026-12-08: checkout contact is a name and a phone number |
| 2 | `customer_order` | Added `cart_id` (no foreign key) and `confirmed_by` (FK to `staff_account`) | Support tracing of the source cart; FR-ORD-005 confirmation is attributable |
| 3 | `customer_order` | Checks: `currency = 'USD'`; `total = subtotal + coalesce(delivery_charge, 0)`; delivery orders have a charge and no pickup location, pickup orders the reverse; confirmation, completion, and closing facts consistent with the state | UBD-10, UBD-22, FR-CHK-020; NFR-INT-011. Delivery orders record 0.00 (UBD-14, free delivery) |
| 4 | `order_line` | Added `product_id`; unique `(order_id, sku_id)`; `line_total = unit_price × quantity` | Product links for the order view without the catalog; one line per SKU as in the cart |
| 5 | `order_payment` | `method_code` accepts `CASH_ON_DELIVERY` and `PAY_AT_PICKUP` only; `state` the SM-03 subset `AWAITING_PAYMENT`, `PAID`, `NOT_REQUIRED` | FR-PAY-001; online payment deferred (ADR-013) |
| 6 | `order_lifecycle_event` | `actor_id` required for `CUSTOMER` and `STAFF` actors; append-only by trigger | NFR-INT-016 |
| 7 | `inventory_reservation` | Added `order_id` (no foreign key; the order belongs to another module) | An order's reservations are found together for release and display |
| 8 | `customer_address` | Added `version` | Edits use `If-Match` (ADR-008) |
| 9 | `cart` | `customer_id` cascades on account deletion | A cart has no value after the account is gone; orders keep their own snapshots |

The header comments of the cart and ordering migrations cite this document's Sections 5.8 and 5.9; the tables are in Sections 5.9 and 5.10. The comments were not corrected because the migrations had already been applied to a development database and a change would alter their checksums.

No migration applied before Task 16A was changed.

### 6.4 Fulfillment, Offline Payment, Pickup Snapshots, and Order Exceptions as Implemented (Task 17A)

**Migrations:** `V202612081200`, `V202612081210` and `V202612081220` ([TASK_17A_BACKEND_IMPLEMENTATION_REPORT.md](../08-development/TASK_17A_BACKEND_IMPLEMENTATION_REPORT.md) Section 3). No earlier migration was changed.

**Implemented as in Section 5:** `fulfillment`, `delivery_party`, `delivery_assignment`, `delivery_attempt`, `pickup_authorization`, `pickup_follow_up` and `order_exception`.

**Differences from Section 5:**

| Table | Difference | Reason |
|---|---|---|
| `fulfillment` | Added `order_reference` (copy for queues and search), `preparation_started_at`, `preparation_started_by`, `collector_name` | Queue search without a join; who started preparation; BA-A06 collector name |
| `fulfillment_line` (new) | `fulfillment_id`, `order_line_id`, `quantity`, `prepared_quantity` (0 to `quantity`), `updated_by`, `updated_at` | Preparation progress per line (FR-DLV-002, FR-PUP-003); Section 5 had no per-line record |
| `delivery_attempt` | Added `started_by`, `note` | Actor of dispatch and reschedule; outcome note |
| `pickup_authorization` | Added `verification_token_hmac`, `verified_by`, `verification_expires_at` | Staff-bound verification token between EP-PUP-02 and EP-PUP-03 (only the hash is stored) |
| `order_exception` | Added `raised_by`, required exactly when `source` is STAFF. Sources implemented: STAFF, DELIVERY, PICKUP_CODE | Actor of staff-raised exceptions |
| `order_payment` | Added `paid_amount`, `paid_at`, `paid_recorded_by` (all null, or the full amount with the staff member); PAID requires `paid_at` | Minimal offline payment record (UBD-19, owner decision 2026-12-08) |
| `order_pickup_location` (new) | `order_id` (PK), `pickup_location_id`, `name`, `address`, `collection_hours` (jsonb, km and en), `captured_at` | Immutable pickup location snapshot (F-16A-02). No backfill: older orders show the current location marked `CURRENT_LOCATION` |
| `request_throttle` | Scope `PICKUP_CODE_STAFF` added to the check | Per-staff pickup code failures |

**Classification:** `delivery_party.name` and `contact_phone`, `fulfillment.collector_name` are personal data and are not copied into audit records. `pickup_authorization` stores the code only as AES-GCM ciphertext and an HMAC.

### 6.5 Cancellation, Returns, Returned Goods, and Support as Implemented (Task 18A)

**Migrations:** `V202612081300` to `V202612081330` ([TASK_18A_BACKEND_IMPLEMENTATION_REPORT.md](../08-development/TASK_18A_BACKEND_IMPLEMENTATION_REPORT.md) Section 3). No earlier migration was changed.

**Implemented as in Sections 5.12 and 5.13:** `cancellation_request`, `return_request`, `return_line`, `returned_goods_item`, `customer_inquiry`, `inquiry_note`.

**Differences from Sections 5.12 and 5.13:**

| Table | Difference | Reason |
|---|---|---|
| `cancellation_request` | Added `source` (CUSTOMER_REQUEST, STAFF_DECISION, FAILED_DELIVERY, UNCOLLECTED_PICKUP), `effect` (RESERVATIONS_RELEASED, AWAITING_GOODS_RETURN), `fulfillment_id`, `updated_at`, `version`. `requested_by_id` is required. `decision_reason` is required for every decision. States REQUESTED, APPROVED, REJECTED | One record for customer and staff cancellations; failed-delivery recovery is derived from `effect`; AC-CAN-005 |
| `return_request` | Added `received_by`, `received_at`, `assessed_at`; states REQUESTED, APPROVED, REJECTED, GOODS_RECEIVED, ASSESSED; `requested_by_id` required | Receipt and assessment stages (FR-RET-009, FR-RET-010) |
| `return_line` | Unique (`return_request_id`, `order_line_id`); quantity > 0 | One line per order line |
| `returned_goods_item` | Added `order_id`, `order_line_id`; inspection columns set together and sellable + damaged = quantity; unique `return_line_id` | Recovery per order line; every unit classified once |
| `customer_inquiry` | Added `outcome`, `closed_by`, `closed_at` (all set exactly when CLOSED); states OPEN, IN_PROGRESS, CLOSED; length limits (name 100, contact 254, reference 40, message 2000) | FR-SPT-003 closing with outcome |
| `inquiry_note` | Added `kind` (NOTE, REPLY_RECORD); note at most 2000 | Distinguish internal notes from records of replies made outside the system |
| `pickup_follow_up` | Review decision CANCEL_ORDER allowed | Uncollected pickup cancellation (FR-PUP-012) |
| `request_throttle` | Scope INQUIRY_SOURCE | Contact form limit |
| `role_permission` | RETURN_DECIDE granted to ORDER_MANAGER | Owner decision 2026-12-08 |
| `customer_order` | `closed_at`, `close_reason` now written on cancellation | Existing columns |

**Classification:** cancellation and return `reason`, inquiry `sender_name`, `sender_contact`, `order_reference_text`, `message`, and `inquiry_note.note` are personal data and are never copied into audit records or outbox payloads. Product review tables are not created (reviews deferred, UBD-38, UBD-62).

### 6.6 Reporting Views, Notification Attempts, Low-Stock Signals, and Job Status as Implemented (Task 19A)

**Migrations:** `V202612081400` to `V202612081500` ([TASK_19A_BACKEND_IMPLEMENTATION_REPORT.md](../08-development/TASK_19A_BACKEND_IMPLEMENTATION_REPORT.md) Section 3). No earlier migration was changed.

**New tables**

| Table | Columns | Rules |
|---|---|---|
| `notification_attempt` | `id`, `notification_id` (FK, cascade), `attempt_number` (≥ 1), `attempted_at`, `outcome` (SENT, RETRY_SCHEDULED, FAILED), `error_category` | Unique (`notification_id`, `attempt_number`); `error_category` is null exactly when SENT and is an upper-case code; never the error text or address. Append-only for the application role |
| `inventory_low_stock_signal` | `id`, `sku_id` (FK), `low_stock_level`, `available_at_open`, `opened_at`, `closed_at`, `close_reason` (RECOVERED, LEVEL_REMOVED, SKU_INACTIVE) | One open signal per SKU (partial unique index); closed together with a reason; never deleted by the application |
| `scheduled_job_status` | `job_name` (PK, lower-case with hyphens), `last_started_at`, `last_finished_at`, `last_outcome` (RUNNING, SUCCEEDED, FAILED), `last_item_count`, `last_error_category`, `consecutive_failures`, `last_success_at` | One row per job, upserted by every instance |

**Changed tables**

| Table | Change | Reason |
|---|---|---|
| `notification` | Added `attempt_base` (attempts before the latest manual resend, ≤ `attempts`) and `resend_count` (≥ 0) | A resend gets a fresh bounded budget while attempt numbers stay unique (EP-NOT-02) |
| `business_setting` | Row `returns.period_days`, schema `positive-days-v1` (whole days 1 to 3650), value NULL | Owner decision of 2026-12-08 (UBD-20 value unresolved) |
| `permission` | Row `REPORT_EXPORT` (PG-RPT) | Owner decision of 2026-12-08 |

**Reporting views (read-only)**

| View | Owner module | Content |
|---|---|---|
| `report_order`, `report_order_line`, `report_order_exception` | ordering | Order state, method, guest flag, amounts, timestamps, payment method, state, amounts and `paid_at`; line snapshots (product, SKU, quantity, prices); exception source and state |
| `report_fulfillment`, `report_delivery_attempt` | fulfillment | State timestamps; attempt number, outcome, review decision |
| `report_inventory_balance`, `report_inventory_movement`, `report_goods_receipt_line`, `report_stock_count`, `report_stock_adjustment`, `report_reservation`, `report_low_stock_signal` | inventory | Balances at the active location with `available` = sellable − reserved; ledger deltas; receipts, counts, adjustments, reservations, signals |
| `report_product`, `report_sku`, `report_product_category` | catalog | Product state and names (en, km), SKU code, active flag, low-stock level, current categories |
| `report_cancellation`, `report_return`, `report_return_line`, `report_returned_goods` | aftersales | Source, requester type, state, effect, timestamps, quantities; no reasons or decision texts |
| `report_inquiry` | support | State, signed-in, assigned, linked-order flags, locale, timestamps; no name, contact or message |
| `report_customer` | identity | Account identifier, status, created and closed time; no email, name or phone |
| `report_approval_request` | approval | Operation type, state, requested time |
| `report_notification` | notification | Event type, recipient type, channel, state, attempts, error category, times; no destination, payload or secret |
| `report_scheduled_job` | shared | Job status |

## 7. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-06 | Initial data dictionary for Task 12. Not approved. |
| 1.1 | 2026-12-07 | Task 14: Section 6.1, Milestone 1 migrations as implemented and differences from the plan. Not approved. |
| 1.2 | 2026-12-08 | Task 15A: Section 6.2, Milestone 2 catalog and inventory migrations as implemented and differences from Section 5. Not approved. |
| 1.3 | 2026-12-08 | Task 16A: Section 6.3, cart, order, reservation, service area, pickup location, and saved address migrations as implemented and differences from Section 5. Not approved. |
| 1.4 | 2026-12-08 | Task 17A: Section 6.4, fulfillment, delivery, pickup, offline payment record, pickup snapshot, and order exception migrations as implemented and differences from Section 5. Not approved. |
| 1.5 | 2026-12-08 | Task 18A: Section 6.5, after-sales and support migrations as implemented and differences from Sections 5.12 and 5.13. Not approved. |
| 1.6 | 2026-12-08 | Task 19A: Section 6.6, reporting views, notification attempts, low-stock signals, scheduled job status, return period setting, REPORT_EXPORT. Not approved. |
| 1.7 | 2026-12-08 | AWS-01 (header previously showed 1.4; corrected): `order_exception.stock_adjustment_id` and source `INVENTORY` (migration V202612081510, additive). Not approved. |
