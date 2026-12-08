-- Milestone 2 (Task 15A): BA-A05 (sales hold during a discrepancy, FR-INV-024) was approved by the project owner on
-- 2026-12-08, so SALES_HOLD_MANAGE is granted to the proposed Inventory Manager reference role. Roles stay
-- configurable through the approval of access changes.
SET lock_timeout = '5s';

INSERT INTO role_permission (role_id, permission_code)
SELECT id, 'SALES_HOLD_MANAGE' FROM role WHERE code = 'INVENTORY_MANAGER'
ON CONFLICT DO NOTHING;
