-- Task 18A.
-- Owner decision of 2026-12-08 (UBD-27 partly resolved): the Order Manager decides return requests (RETURN_DECIDE).
-- Receiving and inspecting returned goods stays with INVENTORY_INSPECT (Inventory Manager).
-- Abuse limit for the public contact form per network address (SECURITY_ARCHITECTURE.md Section 4, AC-SPT-003;
-- engineering value until the security owner sets one).
SET lock_timeout = '5s';

INSERT INTO role_permission (role_id, permission_code)
SELECT r.id, 'RETURN_DECIDE' FROM role r WHERE r.code = 'ORDER_MANAGER'
ON CONFLICT DO NOTHING;

ALTER TABLE request_throttle DROP CONSTRAINT request_throttle_scope_check;
ALTER TABLE request_throttle ADD CONSTRAINT request_throttle_scope_check CHECK (scope IN (
    'CUSTOMER_SIGN_IN_ACCOUNT', 'STAFF_SIGN_IN_ACCOUNT', 'SIGN_IN_SOURCE', 'REGISTRATION_SOURCE',
    'RECOVERY_SOURCE', 'RECOVERY_ACCOUNT', 'CREDENTIAL_SETUP_SOURCE', 'SECOND_FACTOR_ACCOUNT',
    'ORDER_PLACEMENT_SOURCE', 'CART_CHANGE_SOURCE', 'PICKUP_CODE_STAFF', 'INQUIRY_SOURCE'));
