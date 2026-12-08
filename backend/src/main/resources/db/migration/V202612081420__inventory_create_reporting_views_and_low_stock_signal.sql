-- Task 19A. Read-only reporting views published by the inventory module, and the low-stock signal record.
--
-- available = sellable - reserved, exactly as InventoryQueryService computes it (FR-INV-006); only the active
-- location exists (single online allocation, UBD-01/UBD-61).
SET lock_timeout = '5s';

CREATE VIEW report_inventory_balance AS
SELECT b.sku_id, b.location_id, b.sellable, b.reserved, b.sellable - b.reserved AS available, b.damaged,
       b.returned_pending, b.on_sales_hold, b.updated_at
FROM inventory_balance b
JOIN inventory_location l ON l.id = b.location_id AND l.is_active;

CREATE VIEW report_inventory_movement AS
SELECT m.id AS movement_id, m.sku_id, m.movement_type, m.sellable_delta, m.reserved_delta, m.damaged_delta,
       m.returned_delta, m.reference_type, m.reference_id, m.occurred_at
FROM inventory_movement m;

CREATE VIEW report_goods_receipt_line AS
SELECT r.id AS receipt_id, r.receipt_number, r.state, r.received_at, r.confirmed_at, gl.sku_id,
       gl.stated_quantity, gl.counted_quantity, gl.damaged_quantity
FROM goods_receipt r
JOIN goods_receipt_line gl ON gl.receipt_id = r.id;

CREATE VIEW report_stock_count AS
SELECT c.id AS count_id, c.sku_id, c.recorded_sellable, c.recorded_reserved, c.counted_quantity,
       c.counted_quantity - c.recorded_sellable AS discrepancy, c.discrepancy_state, c.counted_at, c.resolved_at
FROM stock_count c;

CREATE VIEW report_stock_adjustment AS
SELECT a.id AS adjustment_id, a.sku_id, a.bucket, a.quantity_delta, a.state, a.created_at, a.executed_at
FROM stock_adjustment a;

CREATE VIEW report_reservation AS
SELECT r.id AS reservation_id, r.order_id, r.sku_id, r.quantity, r.state, r.created_at, r.ended_at, r.end_reason
FROM inventory_reservation r;

CREATE INDEX inventory_movement_occurred_at_idx ON inventory_movement (occurred_at, movement_type);

-- FR-INV-006 monitoring: one open signal per SKU while its available stock is at or below its level. The monitor
-- opens a signal when a SKU crosses down and closes it when stock recovers or the level is removed, so a crossing is
-- recorded once however often the monitor runs, and a later fall below the level opens a new signal.
CREATE TABLE inventory_low_stock_signal (
    id              uuid        NOT NULL DEFAULT uuidv7(),
    sku_id          uuid        NOT NULL,
    low_stock_level integer     NOT NULL,
    available_at_open integer   NOT NULL,
    opened_at       timestamptz NOT NULL DEFAULT now(),
    closed_at       timestamptz,
    close_reason    text,
    CONSTRAINT inventory_low_stock_signal_pkey PRIMARY KEY (id),
    CONSTRAINT inventory_low_stock_signal_sku_id_fkey FOREIGN KEY (sku_id) REFERENCES sku (id) ON DELETE RESTRICT,
    CONSTRAINT inventory_low_stock_signal_level_check CHECK (low_stock_level >= 0),
    CONSTRAINT inventory_low_stock_signal_close_check CHECK ((closed_at IS NULL) = (close_reason IS NULL)),
    CONSTRAINT inventory_low_stock_signal_close_reason_check
        CHECK (close_reason IS NULL OR close_reason IN ('RECOVERED', 'LEVEL_REMOVED', 'SKU_INACTIVE'))
);

CREATE UNIQUE INDEX inventory_low_stock_signal_open_key ON inventory_low_stock_signal (sku_id) WHERE closed_at IS NULL;
CREATE INDEX inventory_low_stock_signal_opened_at_idx ON inventory_low_stock_signal (opened_at);

CREATE VIEW report_low_stock_signal AS
SELECT s.id AS signal_id, s.sku_id, s.low_stock_level, s.available_at_open, s.opened_at, s.closed_at, s.close_reason
FROM inventory_low_stock_signal s;
