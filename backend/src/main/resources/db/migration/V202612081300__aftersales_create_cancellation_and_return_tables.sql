-- Task 18A: cancellation requests (CORE_WORKFLOWS.md Section 3.6), returns (SM-07), and returned goods held for
-- inspection (FR-RET-009, FR-RET-010, FR-DLV-010). DATA_DICTIONARY.md Section 5.12, with the additions recorded in
-- Section 6.5: source and effect of a cancellation, the order line of every returned goods item, and the inspection
-- outcome of a return.
-- Owner decisions of 2026-12-08: guests do not request cancellation or returns until UBD-25 is decided; a paid order is
-- not cancelled until refunds exist (UBD-21, UBD-44); no return period is applied (UBD-20).
SET lock_timeout = '5s';

CREATE TABLE cancellation_request (
    id                uuid        NOT NULL DEFAULT uuidv7(),
    order_id          uuid        NOT NULL,
    -- CUSTOMER_REQUEST (customer or support on the customer's behalf); STAFF_DECISION, FAILED_DELIVERY and
    -- UNCOLLECTED_PICKUP are staff cancellations (EP-CAN-03), recorded directly as APPROVED.
    source            text        NOT NULL,
    requested_by_type text        NOT NULL,
    requested_by_id   uuid        NOT NULL,
    reason            text,
    state             text        NOT NULL DEFAULT 'REQUESTED',
    -- What the executed cancellation did: RESERVATIONS_RELEASED (before handover, or an uncollected pickup), or
    -- AWAITING_GOODS_RETURN (after a failed delivery: the stock stays deducted until the goods are received and inspected).
    effect            text,
    fulfillment_id    uuid,
    decided_by        uuid,
    decided_at        timestamptz,
    decision_reason   text,
    created_at        timestamptz NOT NULL DEFAULT now(),
    updated_at        timestamptz NOT NULL DEFAULT now(),
    version           bigint      NOT NULL DEFAULT 0,
    CONSTRAINT cancellation_request_pkey PRIMARY KEY (id),
    CONSTRAINT cancellation_request_order_id_fkey FOREIGN KEY (order_id)
        REFERENCES customer_order (id) ON DELETE RESTRICT,
    CONSTRAINT cancellation_request_fulfillment_id_fkey FOREIGN KEY (fulfillment_id)
        REFERENCES fulfillment (id) ON DELETE RESTRICT,
    CONSTRAINT cancellation_request_decided_by_fkey FOREIGN KEY (decided_by)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT cancellation_request_source_check CHECK (source IN ('CUSTOMER_REQUEST', 'STAFF_DECISION',
        'FAILED_DELIVERY', 'UNCOLLECTED_PICKUP')),
    CONSTRAINT cancellation_request_requested_by_type_check CHECK (requested_by_type IN ('CUSTOMER', 'STAFF')),
    CONSTRAINT cancellation_request_state_check CHECK (state IN ('REQUESTED', 'APPROVED', 'REJECTED')),
    CONSTRAINT cancellation_request_effect_check CHECK (effect IS NULL
        OR effect IN ('RESERVATIONS_RELEASED', 'AWAITING_GOODS_RETURN')),
    CONSTRAINT cancellation_request_reason_check CHECK (reason IS NULL OR length(reason) <= 500),
    CONSTRAINT cancellation_request_decision_reason_check CHECK (decision_reason IS NULL
        OR length(decision_reason) BETWEEN 1 AND 500),
    -- A decided request has a decider, a time, and a reason (FR-RET-004); an approved one records its effect.
    CONSTRAINT cancellation_request_decision_check CHECK (
        (state = 'REQUESTED') = (decided_at IS NULL)
        AND (decided_at IS NULL) = (decided_by IS NULL)
        AND (decided_at IS NULL) = (decision_reason IS NULL)
        AND (state = 'APPROVED') = (effect IS NOT NULL)),
    CONSTRAINT cancellation_request_staff_source_check CHECK (source = 'CUSTOMER_REQUEST' OR state = 'APPROVED')
);
-- One open request per order (DATA_DICTIONARY.md Section 5.12) and at most one executed cancellation.
CREATE UNIQUE INDEX cancellation_request_open_key ON cancellation_request (order_id) WHERE state = 'REQUESTED';
CREATE UNIQUE INDEX cancellation_request_approved_key ON cancellation_request (order_id) WHERE state = 'APPROVED';
CREATE INDEX cancellation_request_state_created_at_idx ON cancellation_request (state, created_at, id);
CREATE INDEX cancellation_request_awaiting_goods_idx ON cancellation_request (fulfillment_id)
    WHERE effect = 'AWAITING_GOODS_RETURN';

CREATE TABLE return_request (
    id                uuid        NOT NULL DEFAULT uuidv7(),
    order_id          uuid        NOT NULL,
    requested_by_type text        NOT NULL,
    requested_by_id   uuid        NOT NULL,
    reason            text        NOT NULL,
    state             text        NOT NULL DEFAULT 'REQUESTED',
    decided_by        uuid,
    decided_at        timestamptz,
    decision_reason   text,
    received_by       uuid,
    received_at       timestamptz,
    assessed_at       timestamptz,
    created_at        timestamptz NOT NULL DEFAULT now(),
    updated_at        timestamptz NOT NULL DEFAULT now(),
    version           bigint      NOT NULL DEFAULT 0,
    CONSTRAINT return_request_pkey PRIMARY KEY (id),
    CONSTRAINT return_request_order_id_fkey FOREIGN KEY (order_id) REFERENCES customer_order (id) ON DELETE RESTRICT,
    CONSTRAINT return_request_decided_by_fkey FOREIGN KEY (decided_by) REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT return_request_received_by_fkey FOREIGN KEY (received_by)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT return_request_requested_by_type_check CHECK (requested_by_type IN ('CUSTOMER', 'STAFF')),
    CONSTRAINT return_request_state_check CHECK (state IN ('REQUESTED', 'APPROVED', 'REJECTED', 'GOODS_RECEIVED',
        'ASSESSED')),
    CONSTRAINT return_request_reason_check CHECK (length(reason) BETWEEN 1 AND 1000),
    CONSTRAINT return_request_decision_reason_check CHECK (decision_reason IS NULL
        OR length(decision_reason) BETWEEN 1 AND 500),
    CONSTRAINT return_request_decision_check CHECK ((state = 'REQUESTED') = (decided_at IS NULL)
        AND (decided_at IS NULL) = (decided_by IS NULL) AND (decided_at IS NULL) = (decision_reason IS NULL)),
    CONSTRAINT return_request_receipt_check CHECK ((state IN ('GOODS_RECEIVED', 'ASSESSED')) = (received_at IS NOT NULL)
        AND (received_at IS NULL) = (received_by IS NULL)),
    CONSTRAINT return_request_assessed_check CHECK ((state = 'ASSESSED') = (assessed_at IS NOT NULL))
);
CREATE INDEX return_request_order_id_idx ON return_request (order_id);
CREATE INDEX return_request_state_created_at_idx ON return_request (state, created_at, id);

CREATE TABLE return_line (
    id                uuid    NOT NULL DEFAULT uuidv7(),
    return_request_id uuid    NOT NULL,
    order_line_id     uuid    NOT NULL,
    quantity          integer NOT NULL,
    CONSTRAINT return_line_pkey PRIMARY KEY (id),
    CONSTRAINT return_line_return_request_id_fkey FOREIGN KEY (return_request_id)
        REFERENCES return_request (id) ON DELETE CASCADE,
    CONSTRAINT return_line_order_line_id_fkey FOREIGN KEY (order_line_id) REFERENCES order_line (id) ON DELETE RESTRICT,
    CONSTRAINT return_line_return_request_id_order_line_id_key UNIQUE (return_request_id, order_line_id),
    CONSTRAINT return_line_quantity_check CHECK (quantity > 0)
);
CREATE INDEX return_line_order_line_id_idx ON return_line (order_line_id);

CREATE TABLE returned_goods_item (
    id                uuid        NOT NULL DEFAULT uuidv7(),
    source_type       text        NOT NULL,
    return_line_id    uuid,
    fulfillment_id    uuid,
    order_id          uuid        NOT NULL,
    order_line_id     uuid        NOT NULL,
    sku_id            uuid        NOT NULL,
    quantity          integer     NOT NULL,
    received_by       uuid        NOT NULL,
    received_at       timestamptz NOT NULL DEFAULT now(),
    sellable_quantity integer,
    damaged_quantity  integer,
    condition_note    text,
    inspected_by      uuid,
    inspected_at      timestamptz,
    CONSTRAINT returned_goods_item_pkey PRIMARY KEY (id),
    CONSTRAINT returned_goods_item_return_line_id_fkey FOREIGN KEY (return_line_id)
        REFERENCES return_line (id) ON DELETE RESTRICT,
    CONSTRAINT returned_goods_item_fulfillment_id_fkey FOREIGN KEY (fulfillment_id)
        REFERENCES fulfillment (id) ON DELETE RESTRICT,
    CONSTRAINT returned_goods_item_order_id_fkey FOREIGN KEY (order_id) REFERENCES customer_order (id) ON DELETE RESTRICT,
    CONSTRAINT returned_goods_item_order_line_id_fkey FOREIGN KEY (order_line_id)
        REFERENCES order_line (id) ON DELETE RESTRICT,
    CONSTRAINT returned_goods_item_sku_id_fkey FOREIGN KEY (sku_id) REFERENCES sku (id) ON DELETE RESTRICT,
    CONSTRAINT returned_goods_item_received_by_fkey FOREIGN KEY (received_by)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT returned_goods_item_inspected_by_fkey FOREIGN KEY (inspected_by)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT returned_goods_item_source_type_check CHECK (source_type IN ('RETURN', 'FAILED_DELIVERY')),
    CONSTRAINT returned_goods_item_source_check CHECK ((source_type = 'RETURN') = (return_line_id IS NOT NULL)
        AND (source_type = 'FAILED_DELIVERY') = (fulfillment_id IS NOT NULL)),
    CONSTRAINT returned_goods_item_quantity_check CHECK (quantity > 0),
    CONSTRAINT returned_goods_item_sellable_quantity_check CHECK (sellable_quantity IS NULL OR sellable_quantity >= 0),
    CONSTRAINT returned_goods_item_damaged_quantity_check CHECK (damaged_quantity IS NULL OR damaged_quantity >= 0),
    CONSTRAINT returned_goods_item_condition_note_check CHECK (condition_note IS NULL
        OR length(condition_note) BETWEEN 1 AND 1000),
    -- Every unit is classified once, as sellable or damaged, with a condition note (FR-RET-010, OP-07).
    CONSTRAINT returned_goods_item_inspection_check CHECK (
        (inspected_at IS NULL) = (inspected_by IS NULL)
        AND (inspected_at IS NULL) = (sellable_quantity IS NULL)
        AND (inspected_at IS NULL) = (damaged_quantity IS NULL)
        AND (inspected_at IS NULL) = (condition_note IS NULL)
        AND (inspected_at IS NULL OR sellable_quantity + damaged_quantity = quantity))
);
-- One receipt per return line (a return is received once, EP-RET-04).
CREATE UNIQUE INDEX returned_goods_item_return_line_id_key ON returned_goods_item (return_line_id)
    WHERE return_line_id IS NOT NULL;
CREATE INDEX returned_goods_item_order_line_id_idx ON returned_goods_item (order_line_id);
CREATE INDEX returned_goods_item_fulfillment_id_idx ON returned_goods_item (fulfillment_id)
    WHERE fulfillment_id IS NOT NULL;
CREATE INDEX returned_goods_item_awaiting_inspection_idx ON returned_goods_item (received_at, id)
    WHERE inspected_at IS NULL;
