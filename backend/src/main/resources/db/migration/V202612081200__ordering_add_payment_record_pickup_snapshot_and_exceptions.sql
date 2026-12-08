-- Task 17A: ordering additions (DATA_DICTIONARY.md Section 6.4).
-- 1. Offline payment record (FR-PAY-011, EP-ORD-11). Owner decision of 2026-12-08 (UBD-19, minimal): staff record once
--    that the full amount due was collected; the payment becomes PAID. No partial amounts, no cash handover or
--    settlement, no refunds.
-- 2. Pickup location snapshot (Task 16A finding F-16A-02): the pickup location's details as they were at placement, so
--    later edits do not rewrite the order (FR-ORD-002, NFR-INT-011). Orders placed before this migration have no
--    snapshot; none is fabricated, and their view falls back to the current location, marked as such.
-- 3. Order exceptions (FR-ORD-011, EP-ORD-08 to EP-ORD-10), Section 5.10 of the data dictionary.
SET lock_timeout = '5s';

ALTER TABLE order_payment
    ADD COLUMN paid_amount numeric(12,2),
    ADD COLUMN paid_at timestamptz,
    ADD COLUMN paid_recorded_by uuid,
    ADD CONSTRAINT order_payment_paid_recorded_by_fkey FOREIGN KEY (paid_recorded_by)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    -- A recorded payment is the full amount due, recorded once (owner decision of 2026-12-08).
    ADD CONSTRAINT order_payment_paid_check CHECK (
        (paid_at IS NULL AND paid_amount IS NULL AND paid_recorded_by IS NULL)
        OR (paid_at IS NOT NULL AND paid_amount = amount_due AND paid_recorded_by IS NOT NULL)),
    ADD CONSTRAINT order_payment_paid_state_check CHECK (
        (state = 'PAID') <= (paid_at IS NOT NULL));

CREATE TABLE order_pickup_location (
    order_id           uuid        NOT NULL,
    pickup_location_id uuid        NOT NULL,
    name               jsonb       NOT NULL,
    address            jsonb       NOT NULL,
    collection_hours   jsonb,
    captured_at        timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT order_pickup_location_pkey PRIMARY KEY (order_id),
    CONSTRAINT order_pickup_location_order_id_fkey FOREIGN KEY (order_id)
        REFERENCES customer_order (id) ON DELETE RESTRICT,
    CONSTRAINT order_pickup_location_pickup_location_id_fkey FOREIGN KEY (pickup_location_id)
        REFERENCES pickup_location (id) ON DELETE RESTRICT,
    CONSTRAINT order_pickup_location_name_check CHECK (jsonb_typeof(name) = 'object'),
    CONSTRAINT order_pickup_location_address_check CHECK (jsonb_typeof(address) = 'object'),
    CONSTRAINT order_pickup_location_hours_check CHECK (collection_hours IS NULL
        OR jsonb_typeof(collection_hours) = 'object')
);
CREATE INDEX order_pickup_location_pickup_location_id_idx ON order_pickup_location (pickup_location_id);

CREATE TABLE order_exception (
    id          uuid        NOT NULL DEFAULT uuidv7(),
    order_id    uuid        NOT NULL,
    source      text        NOT NULL,
    description text        NOT NULL,
    state       text        NOT NULL DEFAULT 'OPEN',
    assigned_to uuid,
    raised_by   uuid,
    resolution  text,
    raised_at   timestamptz NOT NULL DEFAULT now(),
    resolved_by uuid,
    resolved_at timestamptz,
    CONSTRAINT order_exception_pkey PRIMARY KEY (id),
    CONSTRAINT order_exception_order_id_fkey FOREIGN KEY (order_id) REFERENCES customer_order (id) ON DELETE RESTRICT,
    CONSTRAINT order_exception_assigned_to_fkey FOREIGN KEY (assigned_to)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT order_exception_raised_by_fkey FOREIGN KEY (raised_by) REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT order_exception_resolved_by_fkey FOREIGN KEY (resolved_by)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    -- STAFF: raised by a person; DELIVERY: a failed delivery; PICKUP_CODE: repeated wrong pickup codes (TGT-20).
    CONSTRAINT order_exception_source_check CHECK (source IN ('STAFF', 'DELIVERY', 'PICKUP_CODE')),
    CONSTRAINT order_exception_state_check CHECK (state IN ('OPEN', 'RESOLVED')),
    CONSTRAINT order_exception_description_check CHECK (length(btrim(description)) BETWEEN 1 AND 1000),
    CONSTRAINT order_exception_staff_check CHECK ((source = 'STAFF') = (raised_by IS NOT NULL)),
    CONSTRAINT order_exception_resolution_check CHECK (
        (state = 'OPEN' AND resolution IS NULL AND resolved_by IS NULL AND resolved_at IS NULL)
        OR (state = 'RESOLVED' AND length(btrim(resolution)) BETWEEN 1 AND 1000 AND resolved_by IS NOT NULL
            AND resolved_at IS NOT NULL))
);
CREATE INDEX order_exception_state_raised_at_idx ON order_exception (state, raised_at, id);
CREATE INDEX order_exception_order_id_idx ON order_exception (order_id);
