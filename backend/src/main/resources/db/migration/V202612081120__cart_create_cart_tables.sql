-- Task 16A: shopping carts (DATA_DICTIONARY.md Section 5.8). A cart reserves nothing and guarantees no price
-- (FR-INV-015, RULE-CART-007). Retention: 30 days after the last change; a guest cart is merged into the customer's
-- cart at sign-in (UBD-58, owner decision of 2026-12-08).
SET lock_timeout = '5s';

CREATE TABLE cart (
    id               uuid        NOT NULL DEFAULT uuidv7(),
    customer_id      uuid,
    guest_token_hmac bytea,
    locale           text        NOT NULL DEFAULT 'km',
    created_at       timestamptz NOT NULL DEFAULT now(),
    last_activity_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT cart_pkey PRIMARY KEY (id),
    CONSTRAINT cart_customer_id_fkey FOREIGN KEY (customer_id) REFERENCES customer_account (id) ON DELETE CASCADE,
    CONSTRAINT cart_customer_id_key UNIQUE (customer_id),
    CONSTRAINT cart_guest_token_hmac_key UNIQUE (guest_token_hmac),
    -- A cart belongs either to a customer or to one guest browser, never both and never neither.
    CONSTRAINT cart_owner_check CHECK ((customer_id IS NULL) <> (guest_token_hmac IS NULL)),
    CONSTRAINT cart_locale_check CHECK (locale IN ('km', 'en'))
);
CREATE INDEX cart_last_activity_at_idx ON cart (last_activity_at);

CREATE TABLE cart_item (
    id                uuid          NOT NULL DEFAULT uuidv7(),
    cart_id           uuid          NOT NULL,
    sku_id            uuid          NOT NULL,
    quantity          integer       NOT NULL,
    price_seen_amount numeric(12,2),
    added_at          timestamptz   NOT NULL DEFAULT now(),
    updated_at        timestamptz   NOT NULL DEFAULT now(),
    CONSTRAINT cart_item_pkey PRIMARY KEY (id),
    CONSTRAINT cart_item_cart_id_fkey FOREIGN KEY (cart_id) REFERENCES cart (id) ON DELETE CASCADE,
    CONSTRAINT cart_item_sku_id_fkey FOREIGN KEY (sku_id) REFERENCES sku (id) ON DELETE CASCADE,
    -- One line per SKU (RULE-CART-004).
    CONSTRAINT cart_item_cart_id_sku_id_key UNIQUE (cart_id, sku_id),
    -- Positive whole units (RULE-CART-005); the upper bound is a technical limit against overflow and abuse.
    CONSTRAINT cart_item_quantity_check CHECK (quantity BETWEEN 1 AND 999),
    CONSTRAINT cart_item_price_seen_amount_check CHECK (price_seen_amount IS NULL OR price_seen_amount >= 0)
);
CREATE INDEX cart_item_sku_id_idx ON cart_item (sku_id);
