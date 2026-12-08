-- Milestone 2 (Task 15A): approval policies of the inventory operations (SECURITY_ARCHITECTURE.md Section 7,
-- MIGRATION_STRATEGY.md Section 2.3).
-- STOCK_ADJUSTMENT: approval is mandatory (FR-INV-010, FR-STA-007). The approver holds ADJUSTMENT_APPROVE; the
--   executor holds ADJUSTMENT_EXECUTE and must not be the approver (FR-INV-010). The requester may execute.
-- ALLOCATION_TRANSFER: the project owner decided on 2026-12-08 (UBD-61) that transfers need no second approval;
--   staff with TRANSFER_REQUEST or TRANSFER_RECORD carry them out directly.
SET lock_timeout = '5s';

INSERT INTO approval_policy (operation_type, requires_approval, approve_permission, execute_permission,
                             distinct_executor_required)
VALUES ('STOCK_ADJUSTMENT', true, 'ADJUSTMENT_APPROVE', 'ADJUSTMENT_EXECUTE', false),
       ('ALLOCATION_TRANSFER', false, 'TRANSFER_APPROVE', 'TRANSFER_RECORD', false);
