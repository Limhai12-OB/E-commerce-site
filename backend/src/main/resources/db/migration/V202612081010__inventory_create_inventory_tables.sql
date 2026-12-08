-- Milestone 2 (Task 15A): inventory and receiving (DATA_DICTIONARY.md Section 5.7, DATABASE_DESIGN.md Section 9,
-- ADR-006). One active location in Release 1 (FR-INV-001); store stock outside the platform is not recorded (SEL-04).
-- Available = sellable - reserved is never stored. inventory_reservation is Milestone 4.
-- Deviation: stock_count.resolved_by and resolution_reason, and the goods_receipt_number counter, are additions.
SET lock_timeout = '5s';

CREATE TABLE inventory_location (
    id         uuid        NOT NULL DEFAULT uuidv7(),
    code       text        NOT NULL,
    name       text        NOT NULL,
    is_active  boolean     NOT NULL DEFAULT true,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT inventory_location_pkey PRIMARY KEY (id),
    CONSTRAINT inventory_location_code_key UNIQUE (code),
    CONSTRAINT inventory_location_code_check CHECK (code ~ '^[A-Z0-9]+([_-][A-Z0-9]+)*$' AND length(code) <= 40),
    CONSTRAINT inventory_location_name_check CHECK (length(btrim(name)) BETWEEN 1 AND 200)
);
-- Exactly one active location in Release 1 (FR-INV-001).
CREATE UNIQUE INDEX inventory_location_one_active_idx ON inventory_location ((true)) WHERE is_active;

CREATE TABLE inventory_balance (
    sku_id           uuid        NOT NULL,
    location_id      uuid        NOT NULL,
    sellable         integer     NOT NULL DEFAULT 0,
    reserved         integer     NOT NULL DEFAULT 0,
    damaged          integer     NOT NULL DEFAULT 0,
    returned_pending integer     NOT NULL DEFAULT 0,
    on_sales_hold    boolean     NOT NULL DEFAULT false,
    version          bigint      NOT NULL DEFAULT 0,
    updated_at       timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT inventory_balance_pkey PRIMARY KEY (sku_id, location_id),
    CONSTRAINT inventory_balance_sku_id_fkey FOREIGN KEY (sku_id) REFERENCES sku (id) ON DELETE RESTRICT,
    CONSTRAINT inventory_balance_location_id_fkey FOREIGN KEY (location_id)
        REFERENCES inventory_location (id) ON DELETE RESTRICT,
    -- NFR-INT-001: no quantity is negative and reserved never exceeds sellable, so available is never negative.
    CONSTRAINT inventory_balance_sellable_check CHECK (sellable >= 0),
    CONSTRAINT inventory_balance_reserved_check CHECK (reserved >= 0 AND reserved <= sellable),
    CONSTRAINT inventory_balance_damaged_check CHECK (damaged >= 0),
    CONSTRAINT inventory_balance_returned_pending_check CHECK (returned_pending >= 0)
);
CREATE INDEX inventory_balance_location_id_idx ON inventory_balance (location_id);
CREATE INDEX inventory_balance_on_sales_hold_idx ON inventory_balance (sku_id) WHERE on_sales_hold;

-- The ledger (FR-INV-003, NFR-INT-016): one row per change, written in the same transaction as the balance change.
CREATE TABLE inventory_movement (
    id             uuid        NOT NULL DEFAULT uuidv7(),
    sku_id         uuid        NOT NULL,
    location_id    uuid        NOT NULL,
    movement_type  text        NOT NULL,
    sellable_delta integer     NOT NULL DEFAULT 0,
    reserved_delta integer     NOT NULL DEFAULT 0,
    damaged_delta  integer     NOT NULL DEFAULT 0,
    returned_delta integer     NOT NULL DEFAULT 0,
    reference_type text        NOT NULL,
    reference_id   uuid        NOT NULL,
    reason         text,
    actor_staff_id uuid,
    correlation_id text,
    occurred_at    timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT inventory_movement_pkey PRIMARY KEY (id),
    CONSTRAINT inventory_movement_sku_id_fkey FOREIGN KEY (sku_id) REFERENCES sku (id) ON DELETE RESTRICT,
    CONSTRAINT inventory_movement_location_id_fkey FOREIGN KEY (location_id)
        REFERENCES inventory_location (id) ON DELETE RESTRICT,
    CONSTRAINT inventory_movement_actor_staff_id_fkey FOREIGN KEY (actor_staff_id)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    -- One movement per source event: a repeated confirmation or execution cannot change stock twice (NFR-INT-004).
    CONSTRAINT inventory_movement_source_key UNIQUE (movement_type, reference_type, reference_id, sku_id),
    CONSTRAINT inventory_movement_movement_type_check CHECK (movement_type IN ('OPENING', 'RECEIPT', 'TRANSFER_IN',
        'TRANSFER_OUT', 'RESERVE', 'RELEASE', 'DEDUCT', 'ADJUSTMENT', 'RETURN_RECEIVED', 'INSPECTED_SELLABLE',
        'INSPECTED_DAMAGED')),
    CONSTRAINT inventory_movement_reference_type_check CHECK (reference_type ~ '^[A-Z][A-Z0-9_]*$'),
    CONSTRAINT inventory_movement_change_check CHECK (sellable_delta <> 0 OR reserved_delta <> 0
                                                      OR damaged_delta <> 0 OR returned_delta <> 0)
);
CREATE INDEX inventory_movement_sku_id_occurred_at_idx ON inventory_movement (sku_id, occurred_at DESC, id DESC);
CREATE INDEX inventory_movement_location_id_idx ON inventory_movement (location_id);
CREATE INDEX inventory_movement_actor_staff_id_idx ON inventory_movement (actor_staff_id);

-- Append-only independently of grants, as audit_record.
CREATE FUNCTION inventory_movement_refuse_change() RETURNS trigger
    LANGUAGE plpgsql AS
$$
BEGIN
    RAISE EXCEPTION 'inventory_movement is append-only: % refused', TG_OP
        USING ERRCODE = 'insufficient_privilege';
END;
$$;

CREATE TRIGGER inventory_movement_append_only
    BEFORE UPDATE OR DELETE ON inventory_movement
    FOR EACH ROW EXECUTE FUNCTION inventory_movement_refuse_change();

CREATE TRIGGER inventory_movement_no_truncate
    BEFORE TRUNCATE ON inventory_movement
    FOR EACH STATEMENT EXECUTE FUNCTION inventory_movement_refuse_change();

CREATE TABLE goods_receipt_number (
    year       integer NOT NULL,
    last_value integer NOT NULL,
    CONSTRAINT goods_receipt_number_pkey PRIMARY KEY (year),
    CONSTRAINT goods_receipt_number_last_value_check CHECK (last_value > 0)
);

CREATE TABLE goods_receipt (
    id                 uuid        NOT NULL DEFAULT uuidv7(),
    receipt_number     text        NOT NULL,
    source_description text        NOT NULL,
    state              text        NOT NULL DEFAULT 'DRAFT',
    received_at        timestamptz NOT NULL,
    received_by        uuid        NOT NULL,
    confirmed_at       timestamptz,
    confirmed_by       uuid,
    note               text,
    created_at         timestamptz NOT NULL DEFAULT now(),
    updated_at         timestamptz NOT NULL DEFAULT now(),
    version            bigint      NOT NULL DEFAULT 0,
    CONSTRAINT goods_receipt_pkey PRIMARY KEY (id),
    CONSTRAINT goods_receipt_receipt_number_key UNIQUE (receipt_number),
    CONSTRAINT goods_receipt_received_by_fkey FOREIGN KEY (received_by) REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT goods_receipt_confirmed_by_fkey FOREIGN KEY (confirmed_by)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT goods_receipt_state_check CHECK (state IN ('DRAFT', 'CONFIRMED')),
    CONSTRAINT goods_receipt_confirmation_check CHECK ((state = 'CONFIRMED') = (confirmed_at IS NOT NULL
                                                                                AND confirmed_by IS NOT NULL)),
    CONSTRAINT goods_receipt_source_description_check CHECK (length(btrim(source_description)) BETWEEN 1 AND 500)
);
CREATE INDEX goods_receipt_received_at_idx ON goods_receipt (received_at DESC, id DESC);
CREATE INDEX goods_receipt_received_by_idx ON goods_receipt (received_by);
CREATE INDEX goods_receipt_confirmed_by_idx ON goods_receipt (confirmed_by);

CREATE TABLE goods_receipt_line (
    id               uuid    NOT NULL DEFAULT uuidv7(),
    receipt_id       uuid    NOT NULL,
    sku_id           uuid    NOT NULL,
    stated_quantity  integer,
    counted_quantity integer NOT NULL,
    damaged_quantity integer NOT NULL DEFAULT 0,
    note             text,
    CONSTRAINT goods_receipt_line_pkey PRIMARY KEY (id),
    CONSTRAINT goods_receipt_line_receipt_id_fkey FOREIGN KEY (receipt_id)
        REFERENCES goods_receipt (id) ON DELETE CASCADE,
    CONSTRAINT goods_receipt_line_sku_id_fkey FOREIGN KEY (sku_id) REFERENCES sku (id) ON DELETE RESTRICT,
    CONSTRAINT goods_receipt_line_receipt_id_sku_id_key UNIQUE (receipt_id, sku_id),
    CONSTRAINT goods_receipt_line_stated_quantity_check CHECK (stated_quantity IS NULL OR stated_quantity >= 0),
    -- counted_quantity is every unit counted; damaged_quantity is the part of it found damaged.
    CONSTRAINT goods_receipt_line_counted_quantity_check CHECK (counted_quantity >= 0),
    CONSTRAINT goods_receipt_line_damaged_quantity_check CHECK (damaged_quantity >= 0
                                                                AND damaged_quantity <= counted_quantity)
);
CREATE INDEX goods_receipt_line_sku_id_idx ON goods_receipt_line (sku_id);

CREATE TABLE allocation_transfer (
    id                  uuid        NOT NULL DEFAULT uuidv7(),
    sku_id              uuid        NOT NULL,
    location_id         uuid        NOT NULL,
    direction           text        NOT NULL,
    quantity            integer     NOT NULL,
    reason              text        NOT NULL,
    state               text        NOT NULL,
    requested_by        uuid        NOT NULL,
    performed_by        uuid,
    approval_request_id uuid,
    completed_at        timestamptz,
    created_at          timestamptz NOT NULL DEFAULT now(),
    updated_at          timestamptz NOT NULL DEFAULT now(),
    version             bigint      NOT NULL DEFAULT 0,
    CONSTRAINT allocation_transfer_pkey PRIMARY KEY (id),
    CONSTRAINT allocation_transfer_sku_id_fkey FOREIGN KEY (sku_id) REFERENCES sku (id) ON DELETE RESTRICT,
    CONSTRAINT allocation_transfer_location_id_fkey FOREIGN KEY (location_id)
        REFERENCES inventory_location (id) ON DELETE RESTRICT,
    CONSTRAINT allocation_transfer_requested_by_fkey FOREIGN KEY (requested_by)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT allocation_transfer_performed_by_fkey FOREIGN KEY (performed_by)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT allocation_transfer_approval_request_id_fkey FOREIGN KEY (approval_request_id)
        REFERENCES approval_request (id) ON DELETE RESTRICT,
    CONSTRAINT allocation_transfer_direction_check CHECK (direction IN ('TO_ONLINE', 'FROM_ONLINE')),
    CONSTRAINT allocation_transfer_quantity_check CHECK (quantity > 0),
    CONSTRAINT allocation_transfer_reason_check CHECK (length(btrim(reason)) BETWEEN 1 AND 1000),
    -- UBD-61 (owner decision 2026-12-08): transfers need no second approval, so they complete when recorded.
    CONSTRAINT allocation_transfer_state_check CHECK (state IN ('COMPLETED')),
    CONSTRAINT allocation_transfer_completion_check CHECK (state <> 'COMPLETED'
                                                           OR (performed_by IS NOT NULL AND completed_at IS NOT NULL))
);
CREATE INDEX allocation_transfer_sku_id_idx ON allocation_transfer (sku_id, created_at DESC);
CREATE INDEX allocation_transfer_created_at_idx ON allocation_transfer (created_at DESC, id DESC);
CREATE INDEX allocation_transfer_location_id_idx ON allocation_transfer (location_id);
CREATE INDEX allocation_transfer_requested_by_idx ON allocation_transfer (requested_by);
CREATE INDEX allocation_transfer_performed_by_idx ON allocation_transfer (performed_by);
CREATE INDEX allocation_transfer_approval_request_id_idx ON allocation_transfer (approval_request_id);

CREATE TABLE stock_count (
    id                uuid        NOT NULL DEFAULT uuidv7(),
    sku_id            uuid        NOT NULL,
    location_id       uuid        NOT NULL,
    recorded_sellable integer     NOT NULL,
    recorded_reserved integer     NOT NULL,
    counted_quantity  integer     NOT NULL,
    discrepancy_state text        NOT NULL,
    counted_by        uuid        NOT NULL,
    counted_at        timestamptz NOT NULL,
    note              text,
    resolved_at       timestamptz,
    resolved_by       uuid,
    resolution_reason text,
    created_at        timestamptz NOT NULL DEFAULT now(),
    updated_at        timestamptz NOT NULL DEFAULT now(),
    version           bigint      NOT NULL DEFAULT 0,
    CONSTRAINT stock_count_pkey PRIMARY KEY (id),
    CONSTRAINT stock_count_sku_id_fkey FOREIGN KEY (sku_id) REFERENCES sku (id) ON DELETE RESTRICT,
    CONSTRAINT stock_count_location_id_fkey FOREIGN KEY (location_id)
        REFERENCES inventory_location (id) ON DELETE RESTRICT,
    CONSTRAINT stock_count_counted_by_fkey FOREIGN KEY (counted_by) REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT stock_count_resolved_by_fkey FOREIGN KEY (resolved_by) REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT stock_count_counted_quantity_check CHECK (counted_quantity >= 0),
    CONSTRAINT stock_count_discrepancy_state_check CHECK (discrepancy_state IN ('NONE', 'OPEN', 'RESOLVED')),
    CONSTRAINT stock_count_resolution_check CHECK ((discrepancy_state = 'RESOLVED')
        = (resolved_at IS NOT NULL AND resolved_by IS NOT NULL AND resolution_reason IS NOT NULL))
);
CREATE INDEX stock_count_sku_id_idx ON stock_count (sku_id, counted_at DESC);
CREATE INDEX stock_count_discrepancy_state_idx ON stock_count (discrepancy_state, counted_at DESC);
CREATE INDEX stock_count_location_id_idx ON stock_count (location_id);
CREATE INDEX stock_count_counted_by_idx ON stock_count (counted_by);
CREATE INDEX stock_count_resolved_by_idx ON stock_count (resolved_by);

CREATE TABLE stock_adjustment (
    id                  uuid        NOT NULL DEFAULT uuidv7(),
    sku_id              uuid        NOT NULL,
    location_id         uuid        NOT NULL,
    bucket              text        NOT NULL,
    quantity_delta      integer     NOT NULL,
    reason              text        NOT NULL,
    evidence_note       text,
    state               text        NOT NULL,
    stock_count_id      uuid,
    approval_request_id uuid        NOT NULL,
    requested_by        uuid        NOT NULL,
    executed_by         uuid,
    executed_at         timestamptz,
    created_at          timestamptz NOT NULL DEFAULT now(),
    updated_at          timestamptz NOT NULL DEFAULT now(),
    version             bigint      NOT NULL DEFAULT 0,
    CONSTRAINT stock_adjustment_pkey PRIMARY KEY (id),
    CONSTRAINT stock_adjustment_sku_id_fkey FOREIGN KEY (sku_id) REFERENCES sku (id) ON DELETE RESTRICT,
    CONSTRAINT stock_adjustment_location_id_fkey FOREIGN KEY (location_id)
        REFERENCES inventory_location (id) ON DELETE RESTRICT,
    CONSTRAINT stock_adjustment_stock_count_id_fkey FOREIGN KEY (stock_count_id)
        REFERENCES stock_count (id) ON DELETE RESTRICT,
    CONSTRAINT stock_adjustment_approval_request_id_fkey FOREIGN KEY (approval_request_id)
        REFERENCES approval_request (id) ON DELETE RESTRICT,
    CONSTRAINT stock_adjustment_approval_request_id_key UNIQUE (approval_request_id),
    CONSTRAINT stock_adjustment_requested_by_fkey FOREIGN KEY (requested_by)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT stock_adjustment_executed_by_fkey FOREIGN KEY (executed_by)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT stock_adjustment_bucket_check CHECK (bucket IN ('SELLABLE', 'DAMAGED')),
    CONSTRAINT stock_adjustment_quantity_delta_check CHECK (quantity_delta <> 0),
    CONSTRAINT stock_adjustment_reason_check CHECK (length(btrim(reason)) BETWEEN 1 AND 1000),
    CONSTRAINT stock_adjustment_state_check
        CHECK (state IN ('PENDING_APPROVAL', 'APPROVED', 'REJECTED', 'WITHDRAWN', 'EXECUTED')),
    CONSTRAINT stock_adjustment_execution_check CHECK ((state = 'EXECUTED')
                                                       = (executed_by IS NOT NULL AND executed_at IS NOT NULL))
);
CREATE INDEX stock_adjustment_sku_id_idx ON stock_adjustment (sku_id);
CREATE INDEX stock_adjustment_state_created_at_idx ON stock_adjustment (state, created_at DESC);
CREATE INDEX stock_adjustment_location_id_idx ON stock_adjustment (location_id);
CREATE INDEX stock_adjustment_stock_count_id_idx ON stock_adjustment (stock_count_id);
CREATE INDEX stock_adjustment_requested_by_idx ON stock_adjustment (requested_by);
CREATE INDEX stock_adjustment_executed_by_idx ON stock_adjustment (executed_by);

-- Sales hold (FR-INV-024; BA-A05 approved by the project owner on 2026-12-08).
CREATE TABLE sales_hold (
    id             uuid        NOT NULL DEFAULT uuidv7(),
    sku_id         uuid        NOT NULL,
    location_id    uuid        NOT NULL,
    stock_count_id uuid,
    placed_by      uuid        NOT NULL,
    placed_reason  text        NOT NULL,
    placed_at      timestamptz NOT NULL DEFAULT now(),
    lifted_by      uuid,
    lifted_reason  text,
    lifted_at      timestamptz,
    CONSTRAINT sales_hold_pkey PRIMARY KEY (id),
    CONSTRAINT sales_hold_sku_id_fkey FOREIGN KEY (sku_id) REFERENCES sku (id) ON DELETE RESTRICT,
    CONSTRAINT sales_hold_location_id_fkey FOREIGN KEY (location_id)
        REFERENCES inventory_location (id) ON DELETE RESTRICT,
    CONSTRAINT sales_hold_stock_count_id_fkey FOREIGN KEY (stock_count_id) REFERENCES stock_count (id) ON DELETE RESTRICT,
    CONSTRAINT sales_hold_placed_by_fkey FOREIGN KEY (placed_by) REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT sales_hold_lifted_by_fkey FOREIGN KEY (lifted_by) REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT sales_hold_placed_reason_check CHECK (length(btrim(placed_reason)) BETWEEN 1 AND 1000),
    CONSTRAINT sales_hold_lift_check CHECK ((lifted_at IS NULL) = (lifted_by IS NULL)
                                            AND (lifted_at IS NULL) = (lifted_reason IS NULL))
);
-- One open hold per SKU and location.
CREATE UNIQUE INDEX sales_hold_open_idx ON sales_hold (sku_id, location_id) WHERE lifted_at IS NULL;
CREATE INDEX sales_hold_sku_id_idx ON sales_hold (sku_id, placed_at DESC);
CREATE INDEX sales_hold_location_id_idx ON sales_hold (location_id);
CREATE INDEX sales_hold_stock_count_id_idx ON sales_hold (stock_count_id);
CREATE INDEX sales_hold_placed_by_idx ON sales_hold (placed_by);
CREATE INDEX sales_hold_lifted_by_idx ON sales_hold (lifted_by);
