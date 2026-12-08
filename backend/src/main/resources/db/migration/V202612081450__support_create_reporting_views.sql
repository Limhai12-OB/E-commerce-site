-- Task 19A. Read-only reporting view published by the support module: no name, contact, message, or notes.
SET lock_timeout = '5s';

CREATE VIEW report_inquiry AS
SELECT i.id AS inquiry_id, i.state, (i.customer_id IS NOT NULL) AS signed_in, (i.assigned_to IS NOT NULL) AS assigned,
       (i.linked_order_id IS NOT NULL) AS linked_order, i.locale, i.created_at, i.closed_at
FROM customer_inquiry i;

CREATE INDEX customer_inquiry_created_at_idx ON customer_inquiry (created_at);
