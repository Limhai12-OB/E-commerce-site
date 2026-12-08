-- Task 19A. Read-only reporting view published by the identity module: account identifier, status, and dates only;
-- no email, name, or phone (aggregate customer reporting, FR-ADM-008 and owner decision of 2026-12-08).
SET lock_timeout = '5s';

CREATE VIEW report_customer AS
SELECT c.id AS customer_id, c.status, c.created_at, c.closed_at
FROM customer_account c;

CREATE INDEX customer_account_created_at_idx ON customer_account (created_at);
