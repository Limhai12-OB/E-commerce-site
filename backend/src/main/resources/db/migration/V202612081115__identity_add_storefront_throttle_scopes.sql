-- Task 16A: abuse limits for order placement and cart changes per network address (SECURITY_ARCHITECTURE.md 15B).
SET lock_timeout = '5s';

ALTER TABLE request_throttle DROP CONSTRAINT request_throttle_scope_check;
ALTER TABLE request_throttle ADD CONSTRAINT request_throttle_scope_check CHECK (scope IN (
    'CUSTOMER_SIGN_IN_ACCOUNT', 'STAFF_SIGN_IN_ACCOUNT', 'SIGN_IN_SOURCE', 'REGISTRATION_SOURCE',
    'RECOVERY_SOURCE', 'RECOVERY_ACCOUNT', 'CREDENTIAL_SETUP_SOURCE', 'SECOND_FACTOR_ACCOUNT',
    'ORDER_PLACEMENT_SOURCE', 'CART_CHANGE_SOURCE'));
