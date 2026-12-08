-- Task 19A. Read-only reporting views published by the aftersales module. Customer reasons and staff decision texts
-- are free text with personal data: they are not exposed, so reports count by source and state, not by reason.
SET lock_timeout = '5s';

CREATE VIEW report_cancellation AS
SELECT c.id AS cancellation_id, c.order_id, c.source, c.requested_by_type, c.state, c.effect, c.created_at,
       c.decided_at
FROM cancellation_request c;

CREATE VIEW report_return AS
SELECT r.id AS return_id, r.order_id, r.requested_by_type, r.state, r.created_at, r.decided_at, r.received_at,
       r.assessed_at
FROM return_request r;

CREATE VIEW report_return_line AS
SELECT l.id AS return_line_id, l.return_request_id AS return_id, l.order_line_id, l.quantity
FROM return_line l;

CREATE VIEW report_returned_goods AS
SELECT g.id AS item_id, g.source_type, g.return_line_id, g.fulfillment_id, g.order_id, g.order_line_id, g.sku_id,
       g.quantity, g.received_at, g.sellable_quantity, g.damaged_quantity, g.inspected_at
FROM returned_goods_item g;

CREATE INDEX returned_goods_item_received_at_idx ON returned_goods_item (received_at);
CREATE INDEX returned_goods_item_inspected_at_idx ON returned_goods_item (inspected_at) WHERE inspected_at IS NOT NULL;
CREATE INDEX cancellation_request_created_at_idx ON cancellation_request (created_at);
CREATE INDEX return_request_created_at_idx ON return_request (created_at);
