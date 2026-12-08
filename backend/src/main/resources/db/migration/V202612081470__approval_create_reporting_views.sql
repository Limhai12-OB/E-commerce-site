-- Task 19A. Read-only reporting view published by the approval module (pending approvals, FR-ADM-002).
SET lock_timeout = '5s';

CREATE VIEW report_approval_request AS
SELECT a.id AS approval_request_id, a.operation_type, a.state, a.requested_at
FROM approval_request a;
