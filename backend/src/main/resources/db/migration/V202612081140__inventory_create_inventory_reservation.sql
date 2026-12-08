-- Task 16A: inventory reservations (DATA_DICTIONARY.md Section 5.7, SM-04, FR-INV-015 to FR-INV-017). Stock is
-- reserved when an order is placed, never for a cart; each reservation ends once, by consumption or release. The
-- balance's reserved quantity always equals the sum of active reservations (checked by EP-INV-04).
-- Deviation: order_id is added (no foreign key across modules) so that an order's reservations are found together.
SET lock_timeout = '5s';

CREATE TABLE inventory_reservation (
    id            uuid        NOT NULL DEFAULT uuidv7(),
    order_id      uuid        NOT NULL,
    order_line_id uuid        NOT NULL,
    sku_id        uuid        NOT NULL,
    location_id   uuid        NOT NULL,
    quantity      integer     NOT NULL,
    state         text        NOT NULL DEFAULT 'ACTIVE',
    created_at    timestamptz NOT NULL DEFAULT now(),
    ended_at      timestamptz,
    end_reason    text,
    CONSTRAINT inventory_reservation_pkey PRIMARY KEY (id),
    CONSTRAINT inventory_reservation_order_line_id_key UNIQUE (order_line_id),
    CONSTRAINT inventory_reservation_sku_id_fkey FOREIGN KEY (sku_id) REFERENCES sku (id) ON DELETE RESTRICT,
    CONSTRAINT inventory_reservation_location_id_fkey FOREIGN KEY (location_id)
        REFERENCES inventory_location (id) ON DELETE RESTRICT,
    CONSTRAINT inventory_reservation_quantity_check CHECK (quantity BETWEEN 1 AND 999),
    CONSTRAINT inventory_reservation_state_check CHECK (state IN ('ACTIVE', 'CONSUMED', 'RELEASED')),
    CONSTRAINT inventory_reservation_end_reason_check CHECK (end_reason IS NULL OR end_reason IN ('DISPATCHED',
        'COLLECTED', 'CANCELLED', 'EXPIRED', 'UNCOLLECTED_CANCELLED')),
    -- Terminal states carry their time and reason; an active reservation has neither (FR-INV-017).
    CONSTRAINT inventory_reservation_end_check CHECK ((state = 'ACTIVE') = (ended_at IS NULL AND end_reason IS NULL)),
    CONSTRAINT inventory_reservation_end_reason_state_check CHECK (state <> 'CONSUMED'
        OR end_reason IN ('DISPATCHED', 'COLLECTED')),
    CONSTRAINT inventory_reservation_release_reason_state_check CHECK (state <> 'RELEASED'
        OR end_reason IN ('CANCELLED', 'EXPIRED', 'UNCOLLECTED_CANCELLED'))
);
CREATE INDEX inventory_reservation_order_id_idx ON inventory_reservation (order_id);
CREATE INDEX inventory_reservation_sku_id_active_idx ON inventory_reservation (sku_id) WHERE state = 'ACTIVE';
CREATE INDEX inventory_reservation_location_id_idx ON inventory_reservation (location_id);

-- A reservation never leaves a terminal state (NFR-INT-005), whatever the code does.
CREATE FUNCTION inventory_reservation_guard() RETURNS trigger
    LANGUAGE plpgsql AS
$$
BEGIN
    IF TG_OP = 'DELETE' THEN
        RAISE EXCEPTION 'inventory_reservation rows are kept' USING ERRCODE = 'insufficient_privilege';
    END IF;
    IF OLD.state <> 'ACTIVE' THEN
        RAISE EXCEPTION 'inventory_reservation % is % and cannot change', OLD.id, OLD.state
            USING ERRCODE = 'check_violation';
    END IF;
    IF NEW.order_id <> OLD.order_id OR NEW.order_line_id <> OLD.order_line_id OR NEW.sku_id <> OLD.sku_id
        OR NEW.location_id <> OLD.location_id OR NEW.quantity <> OLD.quantity OR NEW.created_at <> OLD.created_at THEN
        RAISE EXCEPTION 'inventory_reservation % may only change its state', OLD.id USING ERRCODE = 'check_violation';
    END IF;
    RETURN NEW;
END;
$$;

CREATE TRIGGER inventory_reservation_guard
    BEFORE UPDATE OR DELETE ON inventory_reservation
    FOR EACH ROW EXECUTE FUNCTION inventory_reservation_guard();
