-- Task 17A.
-- Owner decision of 2026-12-08 (UBD-19, minimal offline payment record): the Order Manager records collected cash
-- (PAYMENT_RECORD, FR-PAY-011). PAYMENT_RECORD is a sensitive permission: holders need the second factor.
-- Abuse limit for wrong pickup codes per staff member (SECURITY_ARCHITECTURE.md Section 8, engineering value).
SET lock_timeout = '5s';

INSERT INTO role_permission (role_id, permission_code)
SELECT r.id, 'PAYMENT_RECORD' FROM role r WHERE r.code = 'ORDER_MANAGER'
ON CONFLICT DO NOTHING;

ALTER TABLE request_throttle DROP CONSTRAINT request_throttle_scope_check;
ALTER TABLE request_throttle ADD CONSTRAINT request_throttle_scope_check CHECK (scope IN (
    'CUSTOMER_SIGN_IN_ACCOUNT', 'STAFF_SIGN_IN_ACCOUNT', 'SIGN_IN_SOURCE', 'REGISTRATION_SOURCE',
    'RECOVERY_SOURCE', 'RECOVERY_ACCOUNT', 'CREDENTIAL_SETUP_SOURCE', 'SECOND_FACTOR_ACCOUNT',
    'ORDER_PLACEMENT_SOURCE', 'CART_CHANGE_SOURCE', 'PICKUP_CODE_STAFF'));
