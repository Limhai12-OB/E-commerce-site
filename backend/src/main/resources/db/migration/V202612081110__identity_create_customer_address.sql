-- Task 16A: saved delivery addresses of registered customers (DATA_DICTIONARY.md Section 5.1, FR-ACC-006).
-- Orders keep their own snapshot (order_address), so editing or deleting a saved address never changes an order.
SET lock_timeout = '5s';

CREATE TABLE customer_address (
    id              uuid        NOT NULL DEFAULT uuidv7(),
    customer_id     uuid        NOT NULL,
    label           text,
    recipient_name  text        NOT NULL,
    recipient_phone text        NOT NULL,
    address_line    text        NOT NULL,
    commune         text,
    district        text,
    province        text        NOT NULL,
    landmark        text,
    is_default      boolean     NOT NULL DEFAULT false,
    created_at      timestamptz NOT NULL DEFAULT now(),
    updated_at      timestamptz NOT NULL DEFAULT now(),
    version         bigint      NOT NULL DEFAULT 0,
    CONSTRAINT customer_address_pkey PRIMARY KEY (id),
    CONSTRAINT customer_address_customer_id_fkey FOREIGN KEY (customer_id)
        REFERENCES customer_account (id) ON DELETE CASCADE,
    CONSTRAINT customer_address_label_check CHECK (label IS NULL OR length(label) <= 50),
    CONSTRAINT customer_address_recipient_name_check CHECK (length(btrim(recipient_name)) BETWEEN 1 AND 100),
    CONSTRAINT customer_address_recipient_phone_check CHECK (recipient_phone ~ '^\+855[1-9][0-9]{7,8}$'),
    CONSTRAINT customer_address_address_line_check CHECK (length(btrim(address_line)) BETWEEN 1 AND 300),
    CONSTRAINT customer_address_province_check CHECK (length(btrim(province)) BETWEEN 1 AND 100)
);
CREATE INDEX customer_address_customer_id_idx ON customer_address (customer_id);
CREATE UNIQUE INDEX customer_address_one_default_idx ON customer_address (customer_id) WHERE is_default;
