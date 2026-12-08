-- Task 16A: orders (DATA_DICTIONARY.md Section 5.9, ERD Section 8, SM-02, SM-03 subset). Orders are kept in every
-- state (FR-ORD-010) and their snapshots never change (FR-ORD-002, NFR-INT-011): lines and the address snapshot are
-- written once and the runtime role may not update or delete them (afterMigrate__grants.sql).
-- Owner decisions of 2026-12-08: delivery is free (UBD-14), so a delivery order records a charge of 0.00; cash orders
-- wait in PLACED until staff confirm them (UBD-56); contact details are a name and a phone number (FR-CHK-007).
-- Release 1 currency is USD only (FR-CAT-011, UBD-10); no tax (UBD-22) and no discount (FR-CHK-020).
-- Deviations from Section 5.9: contact_email is not created (the owner chose name and phone only); order_line also
-- keeps product_id; customer_order keeps cart_id (the cart it came from, no foreign key, for support) and
-- confirmed_by (the staff member who confirmed it).
SET lock_timeout = '5s';

CREATE TABLE customer_order (
    id                     uuid          NOT NULL DEFAULT uuidv7(),
    order_reference        text          NOT NULL,
    customer_id            uuid,
    state                  text          NOT NULL,
    fulfillment_method     text          NOT NULL,
    locale                 text          NOT NULL,
    contact_name           text          NOT NULL,
    contact_phone          text          NOT NULL,
    currency               char(3)       NOT NULL,
    subtotal_amount        numeric(12,2) NOT NULL,
    delivery_charge_amount numeric(12,2),
    total_amount           numeric(12,2) NOT NULL,
    pickup_location_id     uuid,
    fulfillment_estimate   jsonb,
    terms_accepted_at      timestamptz,
    cart_id                uuid,
    placed_at              timestamptz   NOT NULL DEFAULT now(),
    confirmed_at           timestamptz,
    confirmed_by           uuid,
    completed_at           timestamptz,
    closed_at              timestamptz,
    close_reason           text,
    created_at             timestamptz   NOT NULL DEFAULT now(),
    updated_at             timestamptz   NOT NULL DEFAULT now(),
    version                bigint        NOT NULL DEFAULT 0,
    CONSTRAINT customer_order_pkey PRIMARY KEY (id),
    -- Random, never reused (FR-ORD-001): 10 characters of Crockford Base32, shown as XXXX-XXXX-XX.
    CONSTRAINT customer_order_order_reference_key UNIQUE (order_reference),
    CONSTRAINT customer_order_order_reference_check CHECK (order_reference ~ '^[0-9A-HJKMNP-TV-Z]{10}$'),
    CONSTRAINT customer_order_customer_id_fkey FOREIGN KEY (customer_id)
        REFERENCES customer_account (id) ON DELETE RESTRICT,
    CONSTRAINT customer_order_pickup_location_id_fkey FOREIGN KEY (pickup_location_id)
        REFERENCES pickup_location (id) ON DELETE RESTRICT,
    CONSTRAINT customer_order_confirmed_by_fkey FOREIGN KEY (confirmed_by)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT customer_order_state_check CHECK (state IN ('PLACED', 'CONFIRMED', 'IN_FULFILLMENT', 'COMPLETED',
        'CANCELLED', 'EXPIRED')),
    CONSTRAINT customer_order_fulfillment_method_check CHECK (fulfillment_method IN ('DELIVERY', 'PICKUP')),
    CONSTRAINT customer_order_locale_check CHECK (locale IN ('km', 'en')),
    CONSTRAINT customer_order_contact_name_check CHECK (length(btrim(contact_name)) BETWEEN 1 AND 100),
    CONSTRAINT customer_order_contact_phone_check CHECK (contact_phone ~ '^\+855[1-9][0-9]{7,8}$'),
    CONSTRAINT customer_order_currency_check CHECK (currency = 'USD'),
    CONSTRAINT customer_order_amounts_check CHECK (subtotal_amount > 0 AND total_amount > 0
        AND (delivery_charge_amount IS NULL OR delivery_charge_amount >= 0)),
    CONSTRAINT customer_order_total_check CHECK (total_amount = subtotal_amount + coalesce(delivery_charge_amount, 0)),
    -- A delivery order has a determined charge and no pickup location; a pickup order the reverse (FR-CHK-008 to 010).
    CONSTRAINT customer_order_method_details_check CHECK (
        (fulfillment_method = 'DELIVERY' AND delivery_charge_amount IS NOT NULL AND pickup_location_id IS NULL)
        OR (fulfillment_method = 'PICKUP' AND delivery_charge_amount IS NULL AND pickup_location_id IS NOT NULL)),
    CONSTRAINT customer_order_confirmed_check CHECK ((state = 'PLACED' AND confirmed_at IS NULL)
        OR (state IN ('CONFIRMED', 'IN_FULFILLMENT', 'COMPLETED') AND confirmed_at IS NOT NULL)
        OR state IN ('CANCELLED', 'EXPIRED')),
    CONSTRAINT customer_order_confirmed_by_check CHECK (confirmed_by IS NULL OR confirmed_at IS NOT NULL),
    CONSTRAINT customer_order_closed_check CHECK ((closed_at IS NULL) = (state NOT IN ('CANCELLED', 'EXPIRED'))),
    CONSTRAINT customer_order_completed_check CHECK ((completed_at IS NULL) = (state <> 'COMPLETED'))
);
CREATE INDEX customer_order_customer_id_placed_at_idx ON customer_order (customer_id, placed_at DESC, id DESC);
CREATE INDEX customer_order_state_placed_at_idx ON customer_order (state, placed_at DESC, id DESC);
CREATE INDEX customer_order_placed_at_idx ON customer_order (placed_at DESC, id DESC);
CREATE INDEX customer_order_contact_phone_idx ON customer_order (contact_phone);
CREATE INDEX customer_order_pickup_location_id_idx ON customer_order (pickup_location_id);

CREATE TABLE order_line (
    id                uuid          NOT NULL DEFAULT uuidv7(),
    order_id          uuid          NOT NULL,
    line_number       integer       NOT NULL,
    product_id        uuid          NOT NULL,
    sku_id            uuid          NOT NULL,
    sku_code          text          NOT NULL,
    product_name      jsonb         NOT NULL,
    option_summary    jsonb         NOT NULL,
    unit_price_amount numeric(12,2) NOT NULL,
    quantity          integer       NOT NULL,
    line_total_amount numeric(12,2) NOT NULL,
    CONSTRAINT order_line_pkey PRIMARY KEY (id),
    CONSTRAINT order_line_order_id_fkey FOREIGN KEY (order_id) REFERENCES customer_order (id) ON DELETE RESTRICT,
    CONSTRAINT order_line_product_id_fkey FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE RESTRICT,
    CONSTRAINT order_line_sku_id_fkey FOREIGN KEY (sku_id) REFERENCES sku (id) ON DELETE RESTRICT,
    CONSTRAINT order_line_order_id_line_number_key UNIQUE (order_id, line_number),
    CONSTRAINT order_line_order_id_sku_id_key UNIQUE (order_id, sku_id),
    CONSTRAINT order_line_line_number_check CHECK (line_number >= 1),
    CONSTRAINT order_line_quantity_check CHECK (quantity BETWEEN 1 AND 999),
    CONSTRAINT order_line_unit_price_amount_check CHECK (unit_price_amount > 0),
    CONSTRAINT order_line_total_check CHECK (line_total_amount = unit_price_amount * quantity),
    CONSTRAINT order_line_product_name_check CHECK (jsonb_typeof(product_name) = 'object'),
    CONSTRAINT order_line_option_summary_check CHECK (jsonb_typeof(option_summary) = 'array')
);
CREATE INDEX order_line_sku_id_idx ON order_line (sku_id);
CREATE INDEX order_line_product_id_idx ON order_line (product_id);

CREATE TABLE order_address (
    order_id        uuid NOT NULL,
    recipient_name  text NOT NULL,
    recipient_phone text NOT NULL,
    address_line    text NOT NULL,
    commune         text,
    district        text,
    province        text NOT NULL,
    landmark        text,
    service_area_id uuid NOT NULL,
    CONSTRAINT order_address_pkey PRIMARY KEY (order_id),
    CONSTRAINT order_address_order_id_fkey FOREIGN KEY (order_id) REFERENCES customer_order (id) ON DELETE RESTRICT,
    CONSTRAINT order_address_service_area_id_fkey FOREIGN KEY (service_area_id)
        REFERENCES service_area (id) ON DELETE RESTRICT,
    CONSTRAINT order_address_recipient_phone_check CHECK (recipient_phone ~ '^\+855[1-9][0-9]{7,8}$')
);
CREATE INDEX order_address_service_area_id_idx ON order_address (service_area_id);

-- The order's payment state (SM-03, subset reachable without a provider). No provider data; nothing is processed.
CREATE TABLE order_payment (
    order_id            uuid          NOT NULL,
    method_code         text          NOT NULL,
    state               text          NOT NULL,
    amount_due          numeric(12,2) NOT NULL,
    currency            char(3)       NOT NULL,
    payment_deadline_at timestamptz,
    created_at          timestamptz   NOT NULL DEFAULT now(),
    updated_at          timestamptz   NOT NULL DEFAULT now(),
    version             bigint        NOT NULL DEFAULT 0,
    CONSTRAINT order_payment_pkey PRIMARY KEY (order_id),
    CONSTRAINT order_payment_order_id_fkey FOREIGN KEY (order_id) REFERENCES customer_order (id) ON DELETE RESTRICT,
    -- Offline methods only (FR-PAY-001); online payment is deferred (UBD-11).
    CONSTRAINT order_payment_method_code_check CHECK (method_code IN ('CASH_ON_DELIVERY', 'PAY_AT_PICKUP')),
    CONSTRAINT order_payment_state_check CHECK (state IN ('AWAITING_PAYMENT', 'PENDING_VERIFICATION', 'PAID', 'FAILED',
        'NOT_REQUIRED', 'PARTLY_REFUNDED', 'REFUNDED')),
    CONSTRAINT order_payment_amount_due_check CHECK (amount_due >= 0),
    CONSTRAINT order_payment_currency_check CHECK (currency = 'USD')
);

-- History of every lifecycle of an order (FR-ORD-007). Append-only.
CREATE TABLE order_lifecycle_event (
    id          uuid        NOT NULL DEFAULT uuidv7(),
    order_id    uuid        NOT NULL,
    lifecycle   text        NOT NULL,
    from_state  text,
    to_state    text        NOT NULL,
    actor_type  text        NOT NULL,
    actor_id    uuid,
    reason      text,
    occurred_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT order_lifecycle_event_pkey PRIMARY KEY (id),
    CONSTRAINT order_lifecycle_event_order_id_fkey FOREIGN KEY (order_id)
        REFERENCES customer_order (id) ON DELETE RESTRICT,
    CONSTRAINT order_lifecycle_event_lifecycle_check CHECK (lifecycle IN ('ORDER', 'PAYMENT', 'RESERVATION',
        'FULFILLMENT', 'RETURN')),
    CONSTRAINT order_lifecycle_event_actor_type_check CHECK (actor_type IN ('CUSTOMER', 'GUEST', 'STAFF', 'SYSTEM')),
    CONSTRAINT order_lifecycle_event_actor_check CHECK ((actor_type IN ('CUSTOMER', 'STAFF')) = (actor_id IS NOT NULL)),
    CONSTRAINT order_lifecycle_event_reason_check CHECK (reason IS NULL OR length(reason) <= 500)
);
CREATE INDEX order_lifecycle_event_order_id_idx ON order_lifecycle_event (order_id, occurred_at, id);

CREATE FUNCTION order_lifecycle_event_refuse_change() RETURNS trigger
    LANGUAGE plpgsql AS
$$
BEGIN
    RAISE EXCEPTION 'order_lifecycle_event is append-only: % refused', TG_OP
        USING ERRCODE = 'insufficient_privilege';
END;
$$;

CREATE TRIGGER order_lifecycle_event_append_only
    BEFORE UPDATE OR DELETE ON order_lifecycle_event
    FOR EACH ROW EXECUTE FUNCTION order_lifecycle_event_refuse_change();
