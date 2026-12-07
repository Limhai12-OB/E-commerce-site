-- Milestone 1 (Task 14): the fixed permission catalogue (SECURITY_ARCHITECTURE.md Section 6.2), kept
-- identical to app.commerce.shared.security.Permission (checked by PermissionCatalogueIT), and the
-- reference roles proposed by BA-003 for the initial configuration.
--
-- The roles are proposals, not decisions (FR-STA-005, UBD-27): the business may change them through
-- the dashboard, where every widening of access needs an independent approval. No person is assigned
-- to any role here. Permissions that are Conditional or Deferred in Section 6.2 are given to no role
-- until their business decision is made: SALES_HOLD_MANAGE (BA-A05), TRANSFER_APPROVE (UBD-61),
-- RETURN_DECIDE (holder undecided, UBD-27), OVERSIGHT_CONFIGURE (BA-A02), REPORT_SALES, PAYMENT_VIEW,
-- PAYMENT_RECORD (payment decisions), REFUND_REQUEST, REFUND_APPROVE, REFUND_EXECUTE (UBD-44), and
-- FINANCE_RECONCILE (UBD-46). The proposed roles Store Staff (UBD-47) and Catalog administrator
-- (UBD-50) depend on open decisions and are not created.
SET lock_timeout = '5s';

INSERT INTO permission (code, permission_group, description) VALUES
    ('CATALOG_MANAGE', 'PG-CAT', 'Create and edit categories, products, translations, SKUs, and images; publish, withdraw, archive'),
    ('PRICE_CHANGE', 'PG-PRC', 'Change SKU prices'),
    ('INVENTORY_VIEW', 'PG-INV', 'View stock, movements, and low-stock lists'),
    ('INVENTORY_RECEIVE', 'PG-INV', 'Record and confirm goods receipts'),
    ('INVENTORY_COUNT', 'PG-INV', 'Record physical counts and discrepancy notes'),
    ('INVENTORY_INSPECT', 'PG-INV', 'Receive returned goods and packages; inspect and classify'),
    ('ADJUSTMENT_REQUEST', 'PG-ADJ', 'Request a stock adjustment'),
    ('ADJUSTMENT_APPROVE', 'PG-ADJ', 'Approve or reject a stock adjustment'),
    ('ADJUSTMENT_EXECUTE', 'PG-ADJ', 'Execute an approved adjustment'),
    ('SALES_HOLD_MANAGE', 'PG-ADJ', 'Place and lift a sales hold (Conditional on BA-A05)'),
    ('TRANSFER_REQUEST', 'PG-TRF', 'Request an allocation transfer'),
    ('TRANSFER_RECORD', 'PG-TRF', 'Record a transfer'),
    ('TRANSFER_APPROVE', 'PG-TRF', 'Approve a transfer when transfers are configured as sensitive (UBD-61)'),
    ('ORDER_VIEW', 'PG-ORD', 'View and search orders'),
    ('ORDER_MANAGE', 'PG-ORD', 'Confirm orders and manage exceptions'),
    ('FULFILLMENT_MANAGE', 'PG-FUL', 'Prepare, assign, dispatch, record delivery outcomes, mark ready, send pickup reminders'),
    ('PICKUP_HANDOVER', 'PG-PUP', 'Verify pickup codes and confirm collection'),
    ('CANCELLATION_DECIDE', 'PG-CAN', 'Decide cancellation requests'),
    ('RETURN_DECIDE', 'PG-RET', 'Decide return requests (holder not decided, UBD-27)'),
    ('SUPPORT_HANDLE', 'PG-SUP', 'Handle inquiries and requests on a customer''s behalf; view the notification log'),
    ('CUSTOMER_VIEW', 'PG-CUS', 'View customer personal information'),
    ('CUSTOMER_EDIT', 'PG-CUS', 'Correct customer details; close accounts; reduce personal data under an approved policy'),
    ('STAFF_MANAGE', 'PG-STF', 'Create, edit, and disable staff accounts; request role changes; execute approved grants'),
    ('ACCESS_APPROVE', 'PG-ACC', 'Approve granted or widened access and approval policy changes'),
    ('OVERSIGHT_CONFIGURE', 'PG-ACC', 'Configure and end the Business Owner oversight arrangement (Conditional on BA-A02)'),
    ('SETTINGS_MANAGE', 'PG-SET', 'Business settings, service area, pickup location, estimates, contact channels'),
    ('REPORT_OPERATIONS', 'PG-RPT', 'Operational overview, operational reports, alerts'),
    ('REPORT_PERFORMANCE', 'PG-RPT', 'Performance summary'),
    ('REPORT_SALES', 'PG-RPT', 'Sales, payment, and refund reports (Conditional on payment decisions)'),
    ('AUDIT_VIEW', 'PG-AUD', 'Review audit records except one''s own actions'),
    ('MIGRATION_IMPORT', 'PG-MIG', 'Import or enter catalog and opening stock; apply approved batches'),
    ('MIGRATION_APPROVE', 'PG-MIG', 'Approve an import other than one''s own'),
    ('PAYMENT_VIEW', 'PG-PAY', 'View payment states and records (Conditional)'),
    ('PAYMENT_RECORD', 'PG-PAY', 'Record offline payments and cash handover (Conditional, UBD-19)'),
    ('REFUND_REQUEST', 'PG-REF', 'Request a refund (Deferred)'),
    ('REFUND_APPROVE', 'PG-REF', 'Approve a refund (Deferred, UBD-44)'),
    ('REFUND_EXECUTE', 'PG-REF', 'Execute a refund (Deferred)'),
    ('FINANCE_RECONCILE', 'PG-FIN', 'Reconciliation and financial records (Deferred, UBD-46)');

INSERT INTO role (code, name, description) VALUES
    ('BUSINESS_OWNER', 'Business Owner', 'Proposed initial role (BA-003): approves access and sensitive operations, reviews audit records'),
    ('ADMINISTRATOR', 'Administrator', 'Proposed initial role (BA-003): staff accounts, settings, catalog administration'),
    ('INVENTORY_MANAGER', 'Inventory Manager', 'Proposed initial role (BA-003): receiving, counts, adjustment requests and execution'),
    ('ORDER_MANAGER', 'Order Manager', 'Proposed initial role (BA-003): orders, fulfillment, cancellations'),
    ('CUSTOMER_SUPPORT', 'Customer Support Representative', 'Proposed initial role (BA-003): inquiries and customer records'),
    ('ACCOUNTANT', 'Accountant', 'Proposed initial role (BA-003): its payment, refund, and finance permissions await business decisions');

INSERT INTO role_permission (role_id, permission_code)
SELECT r.id, p.code
FROM (VALUES
    ('BUSINESS_OWNER', 'ACCESS_APPROVE'),
    ('BUSINESS_OWNER', 'AUDIT_VIEW'),
    ('BUSINESS_OWNER', 'ADJUSTMENT_APPROVE'),
    ('BUSINESS_OWNER', 'MIGRATION_APPROVE'),
    ('BUSINESS_OWNER', 'REPORT_OPERATIONS'),
    ('BUSINESS_OWNER', 'REPORT_PERFORMANCE'),
    ('ADMINISTRATOR', 'STAFF_MANAGE'),
    ('ADMINISTRATOR', 'SETTINGS_MANAGE'),
    ('ADMINISTRATOR', 'CATALOG_MANAGE'),
    ('ADMINISTRATOR', 'PRICE_CHANGE'),
    ('ADMINISTRATOR', 'CUSTOMER_VIEW'),
    ('ADMINISTRATOR', 'CUSTOMER_EDIT'),
    ('ADMINISTRATOR', 'MIGRATION_IMPORT'),
    ('INVENTORY_MANAGER', 'INVENTORY_VIEW'),
    ('INVENTORY_MANAGER', 'INVENTORY_RECEIVE'),
    ('INVENTORY_MANAGER', 'INVENTORY_COUNT'),
    ('INVENTORY_MANAGER', 'INVENTORY_INSPECT'),
    ('INVENTORY_MANAGER', 'ADJUSTMENT_REQUEST'),
    ('INVENTORY_MANAGER', 'ADJUSTMENT_EXECUTE'),
    ('INVENTORY_MANAGER', 'TRANSFER_REQUEST'),
    ('INVENTORY_MANAGER', 'TRANSFER_RECORD'),
    ('INVENTORY_MANAGER', 'MIGRATION_IMPORT'),
    ('INVENTORY_MANAGER', 'REPORT_OPERATIONS'),
    ('ORDER_MANAGER', 'INVENTORY_VIEW'),
    ('ORDER_MANAGER', 'ORDER_VIEW'),
    ('ORDER_MANAGER', 'ORDER_MANAGE'),
    ('ORDER_MANAGER', 'FULFILLMENT_MANAGE'),
    ('ORDER_MANAGER', 'PICKUP_HANDOVER'),
    ('ORDER_MANAGER', 'CANCELLATION_DECIDE'),
    ('ORDER_MANAGER', 'REPORT_OPERATIONS'),
    ('CUSTOMER_SUPPORT', 'ORDER_VIEW'),
    ('CUSTOMER_SUPPORT', 'SUPPORT_HANDLE'),
    ('CUSTOMER_SUPPORT', 'CUSTOMER_VIEW'),
    ('CUSTOMER_SUPPORT', 'CUSTOMER_EDIT')
) AS grant_row (role_code, permission_code)
JOIN role r ON r.code = grant_row.role_code
JOIN permission p ON p.code = grant_row.permission_code;
