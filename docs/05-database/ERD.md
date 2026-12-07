# Entity Relationship Diagrams

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | DB-002 |
| Title | Entity Relationship Diagrams |
| Version | 1.0 |
| Status | Draft — Pending Technical Design Review |
| Phase | Technical System Design (Task 12) |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e`; FR-001 v1.1; NFR-001 v1.1; BA-005 state models |
| Related documents | [Database Design](DATABASE_DESIGN.md), [Data Dictionary](DATA_DICTIONARY.md) |
| Approval | Not approved. The diagrams are generated from the same table definitions as the Data Dictionary, so the two agree by construction; they have not been rendered in a Mermaid viewer during this task. |

## 2. Reading the Diagrams

- Mermaid `erDiagram` notation: `||` exactly one, `|o` zero or one, `o{` zero or many, `|{` one or many. The relationship label is the foreign key column.
- Columns show the PostgreSQL type without precision (for example `numeric` for `numeric(12,2)`); the Data Dictionary has the full types, constraints, and deletion behaviour.
- References from business tables to `staff_account` that record who acted (`created_by`, `requested_by`, `received_by`, and similar) are omitted from the domain diagrams to keep them readable. They are listed in the Data Dictionary.
- A table that belongs to another diagram is drawn with only its key.
- There are 11 diagrams: one high-level diagram, 9 domain diagrams, and one diagram of conditional financial boundaries.

## 3. High-Level Domain Relationships

Simplified: only central entities, with relationship names instead of columns.

```mermaid
erDiagram
    customer_account ||--o{ customer_order : "places"
    customer_account |o--o| cart : "owns"
    category }o--o{ product : "classifies"
    product ||--|{ sku : "has"
    sku ||--o{ inventory_balance : "stocked as"
    sku ||--o{ inventory_movement : "moved by"
    order_line ||--o| inventory_reservation : "reserves"
    customer_order ||--|{ order_line : "contains"
    sku ||--o{ order_line : "ordered as"
    customer_order ||--o| fulfillment : "fulfilled by"
    customer_order ||--o{ return_request : "returned through"
    customer_order |o--o{ notification : "announced by"
    staff_account ||--o{ approval_request : "requests"
    staff_account |o--o{ audit_record : "acts in"
```
## 4. Identity and Authorization

Customer and staff identity, sessions, verification, roles, and permissions.

```mermaid
erDiagram
    customer_account {
        uuid id PK
        citext email UK
        text password_hash
        text full_name
        text phone
        text preferred_locale
        text status
        timestamptz contact_verified_at
        timestamptz closed_at
        timestamptz created_at
        timestamptz updated_at
        bigint version
    }
    verification_challenge {
        uuid id PK
        text purpose
        text subject_type
        uuid subject_id
        bytea secret_hmac
        timestamptz expires_at
        integer failed_attempts
        integer max_attempts
        timestamptz consumed_at
        bytea requester_fingerprint
        timestamptz created_at
    }
    request_throttle {
        bytea throttle_key PK
        text scope
        integer failures
        timestamptz window_started_at
        timestamptz blocked_until
    }
    spring_session {
        char primary_id PK
        char session_id UK
        bigint creation_time
        bigint last_access_time
        integer max_inactive_interval
        bigint expiry_time
        varchar principal_name
    }
    spring_session_attributes {
        char session_primary_id PK,FK
        varchar attribute_name PK
        bytea attribute_bytes
    }
    staff_account {
        uuid id PK
        citext email UK
        text password_hash
        text full_name
        text status
        bytea mfa_secret_ciphertext
        timestamptz mfa_enrolled_at
        timestamptz last_sign_in_at
        timestamptz created_at
        timestamptz updated_at
        bigint version
    }
    role {
        uuid id PK
        text code UK
        text name
        text description
        timestamptz created_at
        timestamptz updated_at
        bigint version
    }
    permission {
        text code PK
        text permission_group
        text description
    }
    role_permission {
        uuid role_id PK,FK
        text permission_code PK,FK
        timestamptz granted_at
    }
    staff_role_assignment {
        uuid staff_id PK,FK
        uuid role_id PK,FK
        uuid approval_request_id FK
        timestamptz granted_at
    }
    approval_request {
        uuid id PK
    }
    spring_session ||--o{ spring_session_attributes : "session_primary_id"
    role ||--o{ role_permission : "role_id"
    permission ||--o{ role_permission : "permission_code"
    staff_account ||--o{ staff_role_assignment : "staff_id"
    role ||--o{ staff_role_assignment : "role_id"
    approval_request |o--o{ staff_role_assignment : "approval_request_id"
```

Tables drawn with only their key belong to another diagram: `approval_request`.

Tables: `customer_account`, `verification_challenge`, `request_throttle`, `spring_session`, `spring_session_attributes`, `staff_account`, `role`, `permission`, `role_permission`, `staff_role_assignment`.
## 5. Product Catalog

Categories, products, translations, options, SKUs, prices, and media.

```mermaid
erDiagram
    category {
        uuid id PK
        uuid parent_id FK
        text slug UK
        integer position
        boolean is_visible
        timestamptz created_at
        timestamptz updated_at
        bigint version
    }
    category_translation {
        uuid category_id PK,FK
        text locale PK
        text name
        text description
    }
    product {
        uuid id PK
        text slug UK
        text state
        timestamptz published_at
        timestamptz archived_at
        uuid created_by FK
        timestamptz created_at
        timestamptz updated_at
        bigint version
    }
    product_translation {
        uuid product_id PK,FK
        text locale PK
        text name
        text description
        jsonb attributes
        tsvector search_text
    }
    product_category {
        uuid product_id PK,FK
        uuid category_id PK,FK
    }
    product_option {
        uuid id PK
        uuid product_id FK
        integer position
        jsonb name
    }
    product_option_value {
        uuid id PK
        uuid option_id FK
        integer position
        jsonb value
    }
    sku {
        uuid id PK
        uuid product_id FK
        text sku_code UK
        text option_signature
        numeric price_amount
        char price_currency
        boolean is_active
        integer low_stock_level
        timestamptz created_at
        timestamptz updated_at
        bigint version
    }
    sku_option_value {
        uuid sku_id PK,FK
        uuid option_value_id PK,FK
    }
    sku_price_change {
        uuid id PK
        uuid sku_id FK
        numeric previous_amount
        numeric new_amount
        char currency
        uuid changed_by FK
        text reason
        timestamptz changed_at
    }
    product_media {
        uuid id PK
        uuid product_id FK
        uuid sku_id FK
        text storage_key UK
        text content_type
        integer byte_size
        integer width
        integer height
        integer position
        jsonb alt_text
        uuid created_by FK
        timestamptz created_at
    }
    category |o--o{ category : "parent_id"
    category ||--o{ category_translation : "category_id"
    product ||--o{ product_translation : "product_id"
    product ||--o{ product_category : "product_id"
    category ||--o{ product_category : "category_id"
    product ||--o{ product_option : "product_id"
    product_option ||--o{ product_option_value : "option_id"
    product ||--o{ sku : "product_id"
    sku ||--o{ sku_option_value : "sku_id"
    product_option_value ||--o{ sku_option_value : "option_value_id"
    sku ||--o{ sku_price_change : "sku_id"
    product ||--o{ product_media : "product_id"
    sku |o--o{ product_media : "sku_id"
```

Tables: `category`, `category_translation`, `product`, `product_translation`, `product_category`, `product_option`, `product_option_value`, `sku`, `sku_option_value`, `sku_price_change`, `product_media`.
## 6. Inventory and Receiving

Balances, ledger, reservations, receipts, transfers, counts, adjustments, holds, and initial setup.

```mermaid
erDiagram
    inventory_location {
        uuid id PK
        text code UK
        text name
        boolean is_active
        timestamptz created_at
        timestamptz updated_at
    }
    inventory_balance {
        uuid sku_id PK,FK
        uuid location_id PK,FK
        integer sellable
        integer reserved
        integer damaged
        integer returned_pending
        boolean on_sales_hold
        bigint version
        timestamptz updated_at
    }
    inventory_movement {
        uuid id PK
        uuid sku_id FK
        uuid location_id FK
        text movement_type
        integer sellable_delta
        integer reserved_delta
        integer damaged_delta
        integer returned_delta
        text reference_type
        uuid reference_id
        text reason
        uuid actor_staff_id FK
        text correlation_id
        timestamptz occurred_at
    }
    inventory_reservation {
        uuid id PK
        uuid order_line_id UK
        uuid sku_id FK
        uuid location_id FK
        integer quantity
        text state
        timestamptz created_at
        timestamptz ended_at
        text end_reason
    }
    goods_receipt {
        uuid id PK
        text receipt_number UK
        text source_description
        text state
        timestamptz received_at
        uuid received_by FK
        timestamptz confirmed_at
        text note
        timestamptz created_at
        timestamptz updated_at
        bigint version
    }
    goods_receipt_line {
        uuid id PK
        uuid receipt_id FK
        uuid sku_id FK
        integer stated_quantity
        integer counted_quantity
        integer damaged_quantity
        text note
    }
    allocation_transfer {
        uuid id PK
        uuid sku_id FK
        text direction
        integer quantity
        text reason
        text state
        uuid requested_by FK
        uuid performed_by FK
        uuid approval_request_id FK
        timestamptz completed_at
        timestamptz created_at
        timestamptz updated_at
        bigint version
    }
    stock_count {
        uuid id PK
        uuid sku_id FK
        integer recorded_sellable
        integer recorded_reserved
        integer counted_quantity
        text discrepancy_state
        uuid counted_by FK
        timestamptz counted_at
        text note
        timestamptz resolved_at
        timestamptz created_at
        timestamptz updated_at
        bigint version
    }
    stock_adjustment {
        uuid id PK
        uuid sku_id FK
        text bucket
        integer quantity_delta
        text reason
        text evidence_note
        text state
        uuid stock_count_id FK
        uuid approval_request_id FK
        uuid requested_by FK
        uuid executed_by FK
        timestamptz executed_at
        timestamptz created_at
        timestamptz updated_at
        bigint version
    }
    sales_hold {
        uuid id PK
        uuid sku_id FK
        uuid stock_count_id FK
        uuid placed_by FK
        text placed_reason
        timestamptz placed_at
        uuid lifted_by FK
        text lifted_reason
        timestamptz lifted_at
    }
    import_batch {
        uuid id PK
        text kind
        text storage_key
        text state
        integer row_count
        integer error_count
        uuid created_by FK
        uuid approval_request_id FK
        timestamptz applied_at
        timestamptz created_at
        timestamptz updated_at
        bigint version
    }
    import_row {
        uuid id PK
        uuid batch_id FK
        integer row_number
        jsonb data
        jsonb errors
        text duplicate_of
        integer counted_quantity
        integer recorded_quantity
        integer online_allocation
    }
    approval_request {
        uuid id PK
    }
    sku {
        uuid id PK
    }
    sku ||--o{ inventory_balance : "sku_id"
    inventory_location ||--o{ inventory_balance : "location_id"
    sku ||--o{ inventory_movement : "sku_id"
    inventory_location ||--o{ inventory_movement : "location_id"
    sku ||--o{ inventory_reservation : "sku_id"
    inventory_location ||--o{ inventory_reservation : "location_id"
    goods_receipt ||--o{ goods_receipt_line : "receipt_id"
    sku ||--o{ goods_receipt_line : "sku_id"
    sku ||--o{ allocation_transfer : "sku_id"
    approval_request |o--o{ allocation_transfer : "approval_request_id"
    sku ||--o{ stock_count : "sku_id"
    sku ||--o{ stock_adjustment : "sku_id"
    stock_count |o--o{ stock_adjustment : "stock_count_id"
    approval_request ||--o{ stock_adjustment : "approval_request_id"
    sku ||--o{ sales_hold : "sku_id"
    stock_count |o--o{ sales_hold : "stock_count_id"
    approval_request |o--o{ import_batch : "approval_request_id"
    import_batch ||--o{ import_row : "batch_id"
```

Tables drawn with only their key belong to another diagram: `approval_request`, `sku`.

Tables: `inventory_location`, `inventory_balance`, `inventory_movement`, `inventory_reservation`, `goods_receipt`, `goods_receipt_line`, `allocation_transfer`, `stock_count`, `stock_adjustment`, `sales_hold`, `import_batch`, `import_row`.
## 7. Customer and Cart

Addresses, carts, and cart items.

```mermaid
erDiagram
    customer_address {
        uuid id PK
        uuid customer_id FK
        text label
        text recipient_name
        text recipient_phone
        text address_line
        text commune
        text district
        text province
        text landmark
        boolean is_default
        timestamptz created_at
        timestamptz updated_at
    }
    cart {
        uuid id PK
        uuid customer_id FK,UK
        bytea guest_token_hmac UK
        text locale
        timestamptz created_at
        timestamptz last_activity_at
    }
    cart_item {
        uuid id PK
        uuid cart_id FK
        uuid sku_id FK
        integer quantity
        numeric price_seen_amount
        timestamptz added_at
        timestamptz updated_at
    }
    customer_account {
        uuid id PK
    }
    sku {
        uuid id PK
    }
    customer_account ||--o{ customer_address : "customer_id"
    customer_account |o--o| cart : "customer_id"
    cart ||--o{ cart_item : "cart_id"
    sku ||--o{ cart_item : "sku_id"
```

Tables drawn with only their key belong to another diagram: `customer_account`, `sku`.

Tables: `customer_address`, `cart`, `cart_item`.
## 8. Checkout and Order

Orders, lines, snapshots, payment state, history, exceptions.

```mermaid
erDiagram
    customer_order {
        uuid id PK
        text order_reference UK
        uuid customer_id FK
        text state
        text fulfillment_method
        text locale
        text contact_name
        text contact_phone
        citext contact_email
        char currency
        numeric subtotal_amount
        numeric delivery_charge_amount
        numeric total_amount
        uuid pickup_location_id FK
        jsonb fulfillment_estimate
        timestamptz terms_accepted_at
        timestamptz placed_at
        timestamptz confirmed_at
        timestamptz completed_at
        timestamptz closed_at
        text close_reason
        timestamptz created_at
        timestamptz updated_at
        bigint version
    }
    order_line {
        uuid id PK
        uuid order_id FK
        integer line_number
        uuid sku_id FK
        text sku_code
        jsonb product_name
        jsonb option_summary
        numeric unit_price_amount
        integer quantity
        numeric line_total_amount
    }
    order_address {
        uuid order_id PK,FK
        text recipient_name
        text recipient_phone
        text address_line
        text commune
        text district
        text province
        text landmark
        uuid service_area_id FK
    }
    order_payment {
        uuid order_id PK,FK
        text method_code
        text state
        numeric amount_due
        char currency
        timestamptz payment_deadline_at
        timestamptz created_at
        timestamptz updated_at
        bigint version
    }
    order_lifecycle_event {
        uuid id PK
        uuid order_id FK
        text lifecycle
        text from_state
        text to_state
        text actor_type
        uuid actor_id
        text reason
        timestamptz occurred_at
    }
    order_exception {
        uuid id PK
        uuid order_id FK
        text source
        text description
        text state
        uuid assigned_to FK
        text resolution
        timestamptz raised_at
        uuid resolved_by FK
        timestamptz resolved_at
    }
    customer_account {
        uuid id PK
    }
    pickup_location {
        uuid id PK
    }
    service_area {
        uuid id PK
    }
    sku {
        uuid id PK
    }
    customer_account |o--o{ customer_order : "customer_id"
    pickup_location |o--o{ customer_order : "pickup_location_id"
    customer_order ||--o{ order_line : "order_id"
    sku ||--o{ order_line : "sku_id"
    customer_order ||--o| order_address : "order_id"
    service_area ||--o{ order_address : "service_area_id"
    customer_order ||--o| order_payment : "order_id"
    customer_order ||--o{ order_lifecycle_event : "order_id"
    customer_order ||--o{ order_exception : "order_id"
```

Tables drawn with only their key belong to another diagram: `customer_account`, `pickup_location`, `service_area`, `sku`.

Tables: `customer_order`, `order_line`, `order_address`, `order_payment`, `order_lifecycle_event`, `order_exception`.
## 9. Fulfillment

Delivery and pickup records.

```mermaid
erDiagram
    fulfillment {
        uuid id PK
        uuid order_id FK,UK
        text method
        text state
        timestamptz prepared_at
        uuid prepared_by FK
        timestamptz ready_at
        timestamptz stock_deducted_at
        uuid handover_by FK
        timestamptz completed_at
        timestamptz created_at
        timestamptz updated_at
        bigint version
    }
    delivery_party {
        uuid id PK
        text name
        text kind
        text contact_phone
        boolean is_active
        timestamptz created_at
        timestamptz updated_at
        bigint version
    }
    delivery_assignment {
        uuid id PK
        uuid fulfillment_id FK
        uuid delivery_party_id FK
        uuid assigned_by FK
        timestamptz assigned_at
        boolean is_current
    }
    delivery_attempt {
        uuid id PK
        uuid fulfillment_id FK
        integer attempt_number
        uuid delivery_party_id FK
        timestamptz started_at
        text outcome
        text failure_reason
        uuid outcome_recorded_by FK
        timestamptz outcome_recorded_at
        text review_decision
        uuid reviewed_by FK
        timestamptz reviewed_at
    }
    pickup_authorization {
        uuid fulfillment_id PK,FK
        bytea code_ciphertext
        integer code_key_version
        bytea code_lookup_hmac
        timestamptz issued_at
        integer failed_attempts
        timestamptz flagged_at
        timestamptz consumed_at
        timestamptz invalidated_at
    }
    pickup_follow_up {
        uuid id PK
        uuid fulfillment_id FK
        text kind
        text decision
        text note
        uuid staff_id FK
        timestamptz occurred_at
    }
    customer_order {
        uuid id PK
    }
    customer_order ||--o| fulfillment : "order_id"
    fulfillment ||--o{ delivery_assignment : "fulfillment_id"
    delivery_party ||--o{ delivery_assignment : "delivery_party_id"
    fulfillment ||--o{ delivery_attempt : "fulfillment_id"
    delivery_party ||--o{ delivery_attempt : "delivery_party_id"
    fulfillment ||--o| pickup_authorization : "fulfillment_id"
    fulfillment ||--o{ pickup_follow_up : "fulfillment_id"
```

Tables drawn with only their key belong to another diagram: `customer_order`.

Tables: `fulfillment`, `delivery_party`, `delivery_assignment`, `delivery_attempt`, `pickup_authorization`, `pickup_follow_up`.
## 10. Cancellation and Returns

Requests, return lines, and returned goods inspection.

```mermaid
erDiagram
    cancellation_request {
        uuid id PK
        uuid order_id FK
        text requested_by_type
        uuid requested_by_id
        text reason
        text state
        uuid decided_by FK
        timestamptz decided_at
        text decision_reason
        timestamptz created_at
    }
    return_request {
        uuid id PK
        uuid order_id FK
        text requested_by_type
        uuid requested_by_id
        text reason
        text state
        uuid decided_by FK
        timestamptz decided_at
        text decision_reason
        timestamptz created_at
        timestamptz updated_at
        bigint version
    }
    return_line {
        uuid id PK
        uuid return_request_id FK
        uuid order_line_id FK
        integer quantity
    }
    returned_goods_item {
        uuid id PK
        text source_type
        uuid return_line_id FK
        uuid fulfillment_id FK
        uuid sku_id FK
        integer quantity
        uuid received_by FK
        timestamptz received_at
        integer sellable_quantity
        integer damaged_quantity
        text condition_note
        uuid inspected_by FK
        timestamptz inspected_at
    }
    customer_order {
        uuid id PK
    }
    fulfillment {
        uuid id PK
    }
    order_line {
        uuid id PK
    }
    sku {
        uuid id PK
    }
    customer_order ||--o{ cancellation_request : "order_id"
    customer_order ||--o{ return_request : "order_id"
    return_request ||--o{ return_line : "return_request_id"
    order_line ||--o{ return_line : "order_line_id"
    return_line |o--o{ returned_goods_item : "return_line_id"
    fulfillment |o--o{ returned_goods_item : "fulfillment_id"
    sku ||--o{ returned_goods_item : "sku_id"
```

Tables drawn with only their key belong to another diagram: `customer_order`, `fulfillment`, `order_line`, `sku`.

Tables: `cancellation_request`, `return_request`, `return_line`, `returned_goods_item`.
## 11. Notification and Support

Inquiries, notifications, and the event publication registry.

```mermaid
erDiagram
    customer_inquiry {
        uuid id PK
        uuid customer_id FK
        text sender_name
        text sender_contact
        text order_reference_text
        text message
        text locale
        text state
        uuid linked_order_id FK
        uuid assigned_to FK
        timestamptz created_at
        timestamptz updated_at
        bigint version
    }
    inquiry_note {
        uuid id PK
        uuid inquiry_id FK
        uuid staff_id FK
        text note
        timestamptz created_at
    }
    notification {
        uuid id PK
        text dedup_key UK
        text recipient_type
        uuid customer_id FK
        uuid order_id FK
        text event_type
        text channel
        text locale
        text destination
        jsonb payload
        text state
        integer attempts
        timestamptz next_attempt_at
        text last_error_category
        timestamptz read_at
        timestamptz created_at
        timestamptz sent_at
    }
    event_publication {
        uuid id PK
        text listener_id
        text event_type
        text serialized_event
        timestamptz publication_date
        timestamptz completion_date
    }
    customer_account {
        uuid id PK
    }
    customer_order {
        uuid id PK
    }
    customer_account |o--o{ customer_inquiry : "customer_id"
    customer_order |o--o{ customer_inquiry : "linked_order_id"
    customer_inquiry ||--o{ inquiry_note : "inquiry_id"
    customer_account |o--o{ notification : "customer_id"
    customer_order |o--o{ notification : "order_id"
```

Tables drawn with only their key belong to another diagram: `customer_account`, `customer_order`.

Tables: `customer_inquiry`, `inquiry_note`, `notification`, `event_publication`.
## 12. Audit, Approval, and Configuration

Audit records, approvals, idempotency, settings, service areas, pickup locations.

```mermaid
erDiagram
    approval_policy {
        text operation_type PK
        boolean requires_approval
        text approve_permission
        text execute_permission
        boolean distinct_executor_required
        timestamptz updated_at
        bigint version
    }
    approval_request {
        uuid id PK
        text operation_type FK
        text subject_type
        uuid subject_id
        jsonb proposal
        bytea proposal_hash
        boolean distinct_executor_required
        text reason
        text state
        uuid requested_by
        timestamptz requested_at
        uuid decided_by
        timestamptz decided_at
        text decision_reason
        uuid executed_by
        timestamptz executed_at
        uuid oversight_arrangement_id FK
        bigint version
    }
    oversight_arrangement {
        uuid id PK
        text operation_type FK
        uuid staff_id
        timestamptz active_from
        timestamptz active_until
        uuid configured_by
        text reason
        timestamptz created_at
    }
    audit_record {
        uuid id PK
        timestamptz occurred_at
        text actor_type
        uuid actor_id
        text action
        text resource_type
        text resource_id
        jsonb previous_values
        jsonb new_values
        text reason
        uuid approval_request_id
        boolean under_oversight
        text correlation_id
        bytea previous_hash
        bytea record_hash
    }
    business_setting {
        text setting_key PK
        jsonb value
        text value_schema
        uuid updated_by FK
        timestamptz updated_at
        bigint version
    }
    service_area {
        uuid id PK
        text code UK
        jsonb name
        jsonb definition
        boolean is_active
        timestamptz created_at
        timestamptz updated_at
        bigint version
    }
    pickup_location {
        uuid id PK
        jsonb name
        jsonb address
        jsonb collection_hours
        boolean is_active
        timestamptz created_at
        timestamptz updated_at
        bigint version
    }
    idempotency_record {
        uuid id PK
        text scope
        text idempotency_key
        bytea request_hash
        integer response_status
        text resource_type
        uuid resource_id
        timestamptz created_at
        timestamptz expires_at
    }
    approval_policy ||--o{ approval_request : "operation_type"
    oversight_arrangement |o--o{ approval_request : "oversight_arrangement_id"
    approval_policy ||--o{ oversight_arrangement : "operation_type"
```

Tables: `approval_policy`, `approval_request`, `oversight_arrangement`, `audit_record`, `business_setting`, `service_area`, `pickup_location`, `idempotency_record`.
## 13. Conditional Financial Entity Boundaries

Only `order_payment` exists in Release 1 (Conditional): it holds the payment state of SM-03 and the amount due in USD, with no provider data. The tables below are **candidates, not created**: they are designed in Milestone 6 once the blocking decisions are made, and their columns are deliberately not specified. Relationships show the intended direction only.

```mermaid
erDiagram
    customer_order ||--o| order_payment : "payment state (R1, conditional)"
    order_payment ||--o{ payment_transaction : "deferred"
    customer_order ||--o{ financial_event : "deferred"
    order_payment ||--o{ cash_collection : "deferred"
    customer_order ||--o{ refund : "deferred"
    exchange_rate ||--o{ currency_conversion_snapshot : "deferred"
    customer_order ||--o| currency_conversion_snapshot : "deferred"
    financial_event }o--o| reconciliation_record : "deferred"
    customer_order ||--o{ invoice : "deferred"
```

| Candidate table | Module | Purpose | Blocked by | Requirements |
|---|---|---|---|---|
| `payment_transaction` | `payment` | Provider payment attempts and verification results | UBD-11, UBD-10, UBD-57 | FR-PAY-002, FR-PAY-003 |
| `financial_event` | `payment` | Append-only money events: collected, verified, refunded, settled | UBD-46, UBD-59 | FR-PAY-014 |
| `cash_collection` | `payment` | Cash collected on delivery or at pickup and its handover | UBD-19, UBD-46 | FR-PAY-011, FR-PAY-012 |
| `refund` | `payment` | Refund request, approval, execution, completion (SM-08) | UBD-21, UBD-44 | FR-PAY-018, FR-PAY-019 |
| `exchange_rate` | `payment` | Approved USD to KHR rates with validity | UBD-07, UBD-08, UBD-09 | FR-PAY-024 |
| `currency_conversion_snapshot` | `payment` | Rate and rounding applied to an order | UBD-09, UBD-54 | FR-PAY-026 |
| `reconciliation_record` | `payment` | Reconciliation of payments and settlements | UBD-46 | FR-PAY-015 |
| `invoice` | `payment` | Invoice or receipt documents | UBD-22, UBD-23 | FR-PAY-017 |
## 14. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-06 | Initial diagrams for Task 12. Not approved. |
