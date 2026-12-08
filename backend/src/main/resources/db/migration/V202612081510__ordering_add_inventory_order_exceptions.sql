-- AWS-01, FR-INV-011 / AC-INV-008. An approved stock reduction that would leave sellable stock below the units
-- reserved for customers is not applied; every order holding an active reservation for the SKU is recorded as an
-- order exception (source INVENTORY) linked to the blocked adjustment, for staff to resolve. One exception per order
-- and adjustment, however often execution is retried. Additive: the earlier migration is not changed.
SET lock_timeout = '5s';

ALTER TABLE order_exception ADD COLUMN stock_adjustment_id uuid;

ALTER TABLE order_exception ADD CONSTRAINT order_exception_stock_adjustment_id_fkey
    FOREIGN KEY (stock_adjustment_id) REFERENCES stock_adjustment (id) ON DELETE RESTRICT;

ALTER TABLE order_exception DROP CONSTRAINT order_exception_source_check;
-- STAFF: raised by a person; DELIVERY: a failed delivery; PICKUP_CODE: repeated wrong pickup codes (TGT-20);
-- INVENTORY: an approved reduction blocked by this order's reservation (FR-INV-011).
ALTER TABLE order_exception ADD CONSTRAINT order_exception_source_check
    CHECK (source IN ('STAFF', 'DELIVERY', 'PICKUP_CODE', 'INVENTORY'));
ALTER TABLE order_exception ADD CONSTRAINT order_exception_inventory_check
    CHECK ((source = 'INVENTORY') = (stock_adjustment_id IS NOT NULL));

CREATE UNIQUE INDEX order_exception_adjustment_order_key ON order_exception (stock_adjustment_id, order_id)
    WHERE stock_adjustment_id IS NOT NULL;
