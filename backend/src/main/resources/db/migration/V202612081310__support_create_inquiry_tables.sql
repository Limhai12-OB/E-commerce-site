-- Task 18A: customer inquiries from the contact form (FR-SPT-001, FR-SPT-003; DATA_DICTIONARY.md Section 5.13).
-- Owner decision of 2026-12-08: the approved contact form only. No customer conversation, attachments, priorities,
-- escalation, or service-level targets (SEL-31, no external ticketing platform).
SET lock_timeout = '5s';

CREATE TABLE customer_inquiry (
    id                   uuid        NOT NULL DEFAULT uuidv7(),
    customer_id          uuid,
    sender_name          text        NOT NULL,
    sender_contact       text        NOT NULL,
    order_reference_text text,
    message              text        NOT NULL,
    locale               text        NOT NULL,
    state                text        NOT NULL DEFAULT 'OPEN',
    linked_order_id      uuid,
    assigned_to          uuid,
    outcome              text,
    closed_by            uuid,
    closed_at            timestamptz,
    created_at           timestamptz NOT NULL DEFAULT now(),
    updated_at           timestamptz NOT NULL DEFAULT now(),
    version              bigint      NOT NULL DEFAULT 0,
    CONSTRAINT customer_inquiry_pkey PRIMARY KEY (id),
    CONSTRAINT customer_inquiry_customer_id_fkey FOREIGN KEY (customer_id)
        REFERENCES customer_account (id) ON DELETE SET NULL,
    CONSTRAINT customer_inquiry_linked_order_id_fkey FOREIGN KEY (linked_order_id)
        REFERENCES customer_order (id) ON DELETE RESTRICT,
    CONSTRAINT customer_inquiry_assigned_to_fkey FOREIGN KEY (assigned_to)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT customer_inquiry_closed_by_fkey FOREIGN KEY (closed_by) REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT customer_inquiry_sender_name_check CHECK (length(sender_name) BETWEEN 1 AND 100),
    CONSTRAINT customer_inquiry_sender_contact_check CHECK (length(sender_contact) BETWEEN 1 AND 254),
    CONSTRAINT customer_inquiry_order_reference_text_check CHECK (order_reference_text IS NULL
        OR length(order_reference_text) BETWEEN 1 AND 40),
    CONSTRAINT customer_inquiry_message_check CHECK (length(message) BETWEEN 1 AND 2000),
    CONSTRAINT customer_inquiry_locale_check CHECK (locale IN ('km', 'en')),
    CONSTRAINT customer_inquiry_state_check CHECK (state IN ('OPEN', 'IN_PROGRESS', 'CLOSED')),
    CONSTRAINT customer_inquiry_outcome_check CHECK (outcome IS NULL OR length(outcome) BETWEEN 1 AND 1000),
    -- A closed inquiry records its outcome, who closed it, and when (FR-SPT-003).
    CONSTRAINT customer_inquiry_closed_check CHECK ((state = 'CLOSED') = (closed_at IS NOT NULL)
        AND (closed_at IS NULL) = (closed_by IS NULL) AND (closed_at IS NULL) = (outcome IS NULL))
);
CREATE INDEX customer_inquiry_state_created_at_idx ON customer_inquiry (state, created_at, id);
CREATE INDEX customer_inquiry_assigned_to_idx ON customer_inquiry (assigned_to) WHERE assigned_to IS NOT NULL;
CREATE INDEX customer_inquiry_customer_id_idx ON customer_inquiry (customer_id) WHERE customer_id IS NOT NULL;
CREATE INDEX customer_inquiry_linked_order_id_idx ON customer_inquiry (linked_order_id)
    WHERE linked_order_id IS NOT NULL;

CREATE TABLE inquiry_note (
    id         uuid        NOT NULL DEFAULT uuidv7(),
    inquiry_id uuid        NOT NULL,
    -- NOTE: an internal note; REPLY_RECORD: a record of a reply given through the business's own channel. Neither is
    -- shown to the customer (no customer conversation in Release 1).
    kind       text        NOT NULL,
    staff_id   uuid        NOT NULL,
    note       text        NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT inquiry_note_pkey PRIMARY KEY (id),
    CONSTRAINT inquiry_note_inquiry_id_fkey FOREIGN KEY (inquiry_id) REFERENCES customer_inquiry (id) ON DELETE CASCADE,
    CONSTRAINT inquiry_note_staff_id_fkey FOREIGN KEY (staff_id) REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT inquiry_note_kind_check CHECK (kind IN ('NOTE', 'REPLY_RECORD')),
    CONSTRAINT inquiry_note_note_check CHECK (length(note) BETWEEN 1 AND 2000)
);
CREATE INDEX inquiry_note_inquiry_id_idx ON inquiry_note (inquiry_id, created_at, id);
