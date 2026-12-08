-- Task 17A: delivery and pickup (DATA_DICTIONARY.md Section 5.11 and 6.4, SM-05, SM-06, WF-11 to WF-13).
-- Deviations from Section 5.11, recorded in the data dictionary:
--   fulfillment keeps order_reference (immutable copy, so staff lists need no join into ordering),
--   preparation_started_at/by (SM-02 CONFIRMED to IN_FULFILLMENT "preparation started") and collector_name (BA-A06,
--   owner decision of 2026-12-08: anyone with the code may collect; staff record the collector's name);
--   fulfillment_line is new: picked or set-aside quantities per order line (FR-DLV-002, FR-PUP-003);
--   pickup_authorization keeps the verification token of WF-13 (keyed hash, staff, expiry).
SET lock_timeout = '5s';

CREATE TABLE fulfillment (
    id                     uuid        NOT NULL DEFAULT uuidv7(),
    order_id               uuid        NOT NULL,
    order_reference        text        NOT NULL,
    method                 text        NOT NULL,
    state                  text        NOT NULL,
    preparation_started_at timestamptz,
    preparation_started_by uuid,
    prepared_at            timestamptz,
    prepared_by            uuid,
    ready_at               timestamptz,
    stock_deducted_at      timestamptz,
    handover_by            uuid,
    collector_name         text,
    completed_at           timestamptz,
    created_at             timestamptz NOT NULL DEFAULT now(),
    updated_at             timestamptz NOT NULL DEFAULT now(),
    version                bigint      NOT NULL DEFAULT 0,
    CONSTRAINT fulfillment_pkey PRIMARY KEY (id),
    -- One fulfillment per order: a repeated initialization inserts nothing.
    CONSTRAINT fulfillment_order_id_key UNIQUE (order_id),
    CONSTRAINT fulfillment_order_id_fkey FOREIGN KEY (order_id) REFERENCES customer_order (id) ON DELETE RESTRICT,
    CONSTRAINT fulfillment_preparation_started_by_fkey FOREIGN KEY (preparation_started_by)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT fulfillment_prepared_by_fkey FOREIGN KEY (prepared_by) REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT fulfillment_handover_by_fkey FOREIGN KEY (handover_by) REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT fulfillment_order_reference_check CHECK (order_reference ~ '^[0-9A-HJKMNP-TV-Z]{10}$'),
    CONSTRAINT fulfillment_method_state_check CHECK (
        (method = 'DELIVERY' AND state IN ('AWAITING_PREPARATION', 'PREPARED', 'ASSIGNED', 'OUT_FOR_DELIVERY',
            'DELIVERED', 'FAILED', 'RETURNED_TO_BUSINESS', 'CANCELLED'))
        OR (method = 'PICKUP' AND state IN ('AWAITING_PREPARATION', 'READY_FOR_PICKUP', 'UNCOLLECTED', 'COLLECTED',
            'RETURNED_TO_STOCK', 'CANCELLED'))),
    -- Stock is deducted once, at dispatch or collection (FR-INV-021), and only in the states that follow it.
    CONSTRAINT fulfillment_stock_deducted_check CHECK ((stock_deducted_at IS NOT NULL)
        = (state IN ('OUT_FOR_DELIVERY', 'DELIVERED', 'FAILED', 'RETURNED_TO_BUSINESS', 'COLLECTED'))),
    CONSTRAINT fulfillment_handover_check CHECK ((stock_deducted_at IS NULL) = (handover_by IS NULL)),
    CONSTRAINT fulfillment_completed_check CHECK ((completed_at IS NOT NULL) = (state IN ('DELIVERED', 'COLLECTED'))),
    CONSTRAINT fulfillment_prepared_check CHECK ((prepared_at IS NULL) = (prepared_by IS NULL)),
    CONSTRAINT fulfillment_ready_check CHECK (method = 'DELIVERY' OR state IN ('AWAITING_PREPARATION', 'CANCELLED')
        OR ready_at IS NOT NULL),
    CONSTRAINT fulfillment_collector_check CHECK (collector_name IS NULL
        OR (state = 'COLLECTED' AND length(btrim(collector_name)) BETWEEN 1 AND 100))
);
CREATE INDEX fulfillment_method_state_idx ON fulfillment (method, state, created_at, id);
CREATE INDEX fulfillment_state_ready_at_idx ON fulfillment (state, ready_at, id) WHERE method = 'PICKUP';
CREATE INDEX fulfillment_order_reference_idx ON fulfillment (order_reference);

CREATE TABLE fulfillment_line (
    fulfillment_id    uuid        NOT NULL,
    order_line_id     uuid        NOT NULL,
    quantity          integer     NOT NULL,
    prepared_quantity integer     NOT NULL DEFAULT 0,
    updated_by        uuid,
    updated_at        timestamptz,
    CONSTRAINT fulfillment_line_pkey PRIMARY KEY (fulfillment_id, order_line_id),
    CONSTRAINT fulfillment_line_order_line_id_key UNIQUE (order_line_id),
    CONSTRAINT fulfillment_line_fulfillment_id_fkey FOREIGN KEY (fulfillment_id)
        REFERENCES fulfillment (id) ON DELETE RESTRICT,
    CONSTRAINT fulfillment_line_order_line_id_fkey FOREIGN KEY (order_line_id)
        REFERENCES order_line (id) ON DELETE RESTRICT,
    CONSTRAINT fulfillment_line_updated_by_fkey FOREIGN KEY (updated_by) REFERENCES staff_account (id) ON DELETE RESTRICT,
    -- No partial fulfillment and no substitution (FR-ORD-009): prepared never exceeds ordered.
    CONSTRAINT fulfillment_line_quantity_check CHECK (quantity BETWEEN 1 AND 999),
    CONSTRAINT fulfillment_line_prepared_quantity_check CHECK (prepared_quantity BETWEEN 0 AND quantity)
);

CREATE TABLE delivery_party (
    id            uuid        NOT NULL DEFAULT uuidv7(),
    name          text        NOT NULL,
    kind          text        NOT NULL,
    contact_phone text,
    is_active     boolean     NOT NULL DEFAULT true,
    created_at    timestamptz NOT NULL DEFAULT now(),
    updated_at    timestamptz NOT NULL DEFAULT now(),
    version       bigint      NOT NULL DEFAULT 0,
    CONSTRAINT delivery_party_pkey PRIMARY KEY (id),
    -- SEL-11: the business's own delivery staff and third-party providers; providers are not selected (UBD-12).
    CONSTRAINT delivery_party_kind_check CHECK (kind IN ('OWN_STAFF', 'THIRD_PARTY')),
    CONSTRAINT delivery_party_name_check CHECK (length(btrim(name)) BETWEEN 1 AND 100),
    CONSTRAINT delivery_party_contact_phone_check CHECK (contact_phone IS NULL
        OR contact_phone ~ '^\+855[1-9][0-9]{7,8}$')
);
CREATE UNIQUE INDEX delivery_party_name_key ON delivery_party (lower(name));

CREATE TABLE delivery_assignment (
    id                uuid        NOT NULL DEFAULT uuidv7(),
    fulfillment_id    uuid        NOT NULL,
    delivery_party_id uuid        NOT NULL,
    assigned_by       uuid        NOT NULL,
    assigned_at       timestamptz NOT NULL DEFAULT now(),
    is_current        boolean     NOT NULL DEFAULT true,
    CONSTRAINT delivery_assignment_pkey PRIMARY KEY (id),
    CONSTRAINT delivery_assignment_fulfillment_id_fkey FOREIGN KEY (fulfillment_id)
        REFERENCES fulfillment (id) ON DELETE RESTRICT,
    CONSTRAINT delivery_assignment_delivery_party_id_fkey FOREIGN KEY (delivery_party_id)
        REFERENCES delivery_party (id) ON DELETE RESTRICT,
    CONSTRAINT delivery_assignment_assigned_by_fkey FOREIGN KEY (assigned_by)
        REFERENCES staff_account (id) ON DELETE RESTRICT
);
CREATE INDEX delivery_assignment_fulfillment_id_idx ON delivery_assignment (fulfillment_id, assigned_at);
CREATE UNIQUE INDEX delivery_assignment_current_key ON delivery_assignment (fulfillment_id) WHERE is_current;
CREATE INDEX delivery_assignment_delivery_party_id_idx ON delivery_assignment (delivery_party_id);

CREATE TABLE delivery_attempt (
    id                  uuid        NOT NULL DEFAULT uuidv7(),
    fulfillment_id      uuid        NOT NULL,
    attempt_number      integer     NOT NULL,
    delivery_party_id   uuid        NOT NULL,
    started_by          uuid        NOT NULL,
    started_at          timestamptz NOT NULL DEFAULT now(),
    outcome             text,
    failure_reason      text,
    note                text,
    outcome_recorded_by uuid,
    outcome_recorded_at timestamptz,
    review_decision     text,
    reviewed_by         uuid,
    reviewed_at         timestamptz,
    CONSTRAINT delivery_attempt_pkey PRIMARY KEY (id),
    CONSTRAINT delivery_attempt_fulfillment_id_attempt_number_key UNIQUE (fulfillment_id, attempt_number),
    CONSTRAINT delivery_attempt_fulfillment_id_fkey FOREIGN KEY (fulfillment_id)
        REFERENCES fulfillment (id) ON DELETE RESTRICT,
    CONSTRAINT delivery_attempt_delivery_party_id_fkey FOREIGN KEY (delivery_party_id)
        REFERENCES delivery_party (id) ON DELETE RESTRICT,
    CONSTRAINT delivery_attempt_started_by_fkey FOREIGN KEY (started_by) REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT delivery_attempt_outcome_recorded_by_fkey FOREIGN KEY (outcome_recorded_by)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT delivery_attempt_reviewed_by_fkey FOREIGN KEY (reviewed_by)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT delivery_attempt_attempt_number_check CHECK (attempt_number >= 1),
    CONSTRAINT delivery_attempt_outcome_check CHECK (outcome IS NULL OR outcome IN ('DELIVERED', 'FAILED')),
    -- A failed attempt needs a reason (FR-DLV-008); no reason codes are approved, so it is free text.
    CONSTRAINT delivery_attempt_failure_reason_check CHECK ((outcome = 'FAILED') = (failure_reason IS NOT NULL)
        AND (failure_reason IS NULL OR length(btrim(failure_reason)) BETWEEN 1 AND 500)),
    CONSTRAINT delivery_attempt_note_check CHECK (note IS NULL OR length(note) <= 1000),
    CONSTRAINT delivery_attempt_recorded_check CHECK ((outcome IS NULL) = (outcome_recorded_at IS NULL)
        AND (outcome IS NULL) = (outcome_recorded_by IS NULL)),
    -- Only a failure is reviewed; RESCHEDULED here, cancellation by after-sales (Task 18A).
    CONSTRAINT delivery_attempt_review_check CHECK ((review_decision IS NULL OR outcome = 'FAILED')
        AND (review_decision IS NULL OR review_decision IN ('RESCHEDULED', 'CANCELLED'))
        AND (review_decision IS NULL) = (reviewed_at IS NULL) AND (review_decision IS NULL) = (reviewed_by IS NULL))
);
-- At most one attempt is out at a time.
CREATE UNIQUE INDEX delivery_attempt_open_key ON delivery_attempt (fulfillment_id) WHERE outcome IS NULL;
CREATE INDEX delivery_attempt_delivery_party_id_idx ON delivery_attempt (delivery_party_id, started_at);

CREATE TABLE pickup_authorization (
    fulfillment_id          uuid        NOT NULL,
    code_ciphertext         bytea       NOT NULL,
    code_key_version        integer     NOT NULL,
    code_lookup_hmac        bytea       NOT NULL,
    issued_at               timestamptz NOT NULL DEFAULT now(),
    failed_attempts         integer     NOT NULL DEFAULT 0,
    flagged_at              timestamptz,
    verification_token_hmac bytea,
    verified_by             uuid,
    verification_expires_at timestamptz,
    consumed_at             timestamptz,
    invalidated_at          timestamptz,
    CONSTRAINT pickup_authorization_pkey PRIMARY KEY (fulfillment_id),
    CONSTRAINT pickup_authorization_fulfillment_id_fkey FOREIGN KEY (fulfillment_id)
        REFERENCES fulfillment (id) ON DELETE RESTRICT,
    CONSTRAINT pickup_authorization_verified_by_fkey FOREIGN KEY (verified_by)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT pickup_authorization_failed_attempts_check CHECK (failed_attempts >= 0),
    CONSTRAINT pickup_authorization_key_version_check CHECK (code_key_version BETWEEN 1 AND 255),
    CONSTRAINT pickup_authorization_verification_check CHECK (
        (verification_token_hmac IS NULL) = (verified_by IS NULL)
        AND (verification_token_hmac IS NULL) = (verification_expires_at IS NULL)),
    CONSTRAINT pickup_authorization_end_check CHECK (consumed_at IS NULL OR invalidated_at IS NULL)
);
-- Codes are unique among live pickup orders (FR-PUP-005, ADR-009).
CREATE UNIQUE INDEX pickup_authorization_live_code_key ON pickup_authorization (code_lookup_hmac)
    WHERE consumed_at IS NULL AND invalidated_at IS NULL;

CREATE TABLE pickup_follow_up (
    id             uuid        NOT NULL DEFAULT uuidv7(),
    fulfillment_id uuid        NOT NULL,
    kind           text        NOT NULL,
    decision       text,
    note           text,
    staff_id       uuid        NOT NULL,
    occurred_at    timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT pickup_follow_up_pkey PRIMARY KEY (id),
    CONSTRAINT pickup_follow_up_fulfillment_id_fkey FOREIGN KEY (fulfillment_id)
        REFERENCES fulfillment (id) ON DELETE RESTRICT,
    CONSTRAINT pickup_follow_up_staff_id_fkey FOREIGN KEY (staff_id) REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT pickup_follow_up_kind_check CHECK (kind IN ('REMINDER', 'REVIEW')),
    -- Cancellation after review is decided through after-sales (Task 18A); here staff can only keep waiting.
    CONSTRAINT pickup_follow_up_decision_check CHECK ((kind = 'REVIEW') = (decision IS NOT NULL)
        AND (decision IS NULL OR decision IN ('KEEP_WAITING'))),
    CONSTRAINT pickup_follow_up_note_check CHECK (note IS NULL OR length(note) <= 1000)
);
CREATE INDEX pickup_follow_up_fulfillment_id_idx ON pickup_follow_up (fulfillment_id, occurred_at);

-- Orders confirmed before this migration have no fulfillment record. The confirmation step creates it from now on;
-- these orders get the record confirmation would have created (AWAITING_PREPARATION), noted as a migration in the
-- history. No preparation, dispatch, or collection is invented.
INSERT INTO fulfillment (order_id, order_reference, method, state)
SELECT o.id, o.order_reference, o.fulfillment_method, 'AWAITING_PREPARATION'
FROM customer_order o
WHERE o.state = 'CONFIRMED';

INSERT INTO fulfillment_line (fulfillment_id, order_line_id, quantity)
SELECT f.id, l.id, l.quantity
FROM fulfillment f JOIN order_line l ON l.order_id = f.order_id;

INSERT INTO order_lifecycle_event (order_id, lifecycle, from_state, to_state, actor_type, reason)
SELECT f.order_id, 'FULFILLMENT', NULL, 'AWAITING_PREPARATION', 'SYSTEM', 'Created by migration V202612081210'
FROM fulfillment f;
