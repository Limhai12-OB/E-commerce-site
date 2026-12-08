-- Task 19A. Read-only reporting views published by the ordering module (MODULE_DESIGN.md Section 3, rule 6:
-- reporting reads through views the owning module publishes; it never writes). Views expose no contact details,
-- addresses, or names: reports are aggregates. The application role gets SELECT only (afterMigrate__grants.sql).
SET lock_timeout = '5s';

-- One row per order with its payment. guest = placed without an account (customer_id is RESTRICT, never cleared).
CREATE VIEW report_order AS
SELECT o.id AS order_id, o.order_reference, o.customer_id, (o.customer_id IS NULL) AS guest, o.state,
       o.fulfillment_method, o.locale, o.currency, o.subtotal_amount, o.delivery_charge_amount, o.total_amount,
       o.placed_at, o.confirmed_at, o.completed_at, o.closed_at,
       p.method_code AS payment_method, p.state AS payment_state, p.amount_due, p.paid_amount, p.paid_at
FROM customer_order o
LEFT JOIN order_payment p ON p.order_id = o.id;

-- Order lines as captured at placement (historical price and name; FR-ORD-003).
CREATE VIEW report_order_line AS
SELECT l.id AS order_line_id, l.order_id, l.line_number, l.product_id, l.sku_id, l.sku_code, l.product_name,
       l.unit_price_amount, l.quantity, l.line_total_amount
FROM order_line l;

CREATE VIEW report_order_exception AS
SELECT e.id AS exception_id, e.order_id, e.source, e.state, e.raised_at, e.resolved_at
FROM order_exception e;

-- Period filters on completion, closing, and payment recording times.
CREATE INDEX customer_order_completed_at_idx ON customer_order (completed_at) WHERE completed_at IS NOT NULL;
CREATE INDEX customer_order_closed_at_idx ON customer_order (closed_at) WHERE closed_at IS NOT NULL;
CREATE INDEX order_payment_paid_at_idx ON order_payment (paid_at) WHERE paid_at IS NOT NULL;
