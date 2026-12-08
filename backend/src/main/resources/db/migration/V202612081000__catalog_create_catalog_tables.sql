-- Milestone 2 (Task 15A): product catalog (DATA_DICTIONARY.md Section 5.6, DATABASE_DESIGN.md Sections 4, 6, 8).
-- Owner-approved policies of 2026-12-08: SKU codes are upper-case letters and digits with single hyphens, unique
-- across the catalog including archived items (UBD-06). Amounts are numeric(12,2) USD (FR-CAT-011); no floating point.
-- Deviation: category.is_active (FR-CAT-002 "retire") is not in the data dictionary, which has only is_visible.
SET lock_timeout = '5s';

CREATE TABLE category (
    id         uuid        NOT NULL DEFAULT uuidv7(),
    parent_id  uuid,
    slug       text        NOT NULL,
    position   integer     NOT NULL DEFAULT 0,
    is_visible boolean     NOT NULL DEFAULT true,
    is_active  boolean     NOT NULL DEFAULT true,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    version    bigint      NOT NULL DEFAULT 0,
    CONSTRAINT category_pkey PRIMARY KEY (id),
    CONSTRAINT category_parent_id_fkey FOREIGN KEY (parent_id) REFERENCES category (id) ON DELETE RESTRICT,
    CONSTRAINT category_slug_key UNIQUE (slug),
    CONSTRAINT category_slug_check CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$' AND length(slug) <= 100),
    CONSTRAINT category_position_check CHECK (position >= 0),
    CONSTRAINT category_not_own_parent_check CHECK (parent_id IS NULL OR parent_id <> id)
);
CREATE INDEX category_parent_id_idx ON category (parent_id);

CREATE TABLE category_translation (
    category_id uuid NOT NULL,
    locale      text NOT NULL,
    name        text NOT NULL,
    description text,
    CONSTRAINT category_translation_pkey PRIMARY KEY (category_id, locale),
    CONSTRAINT category_translation_category_id_fkey FOREIGN KEY (category_id)
        REFERENCES category (id) ON DELETE CASCADE,
    CONSTRAINT category_translation_locale_check CHECK (locale IN ('km', 'en')),
    CONSTRAINT category_translation_name_check CHECK (length(btrim(name)) BETWEEN 1 AND 200)
);

CREATE TABLE product (
    id           uuid        NOT NULL DEFAULT uuidv7(),
    slug         text        NOT NULL,
    state        text        NOT NULL DEFAULT 'DRAFT',
    published_at timestamptz,
    archived_at  timestamptz,
    created_by   uuid        NOT NULL,
    created_at   timestamptz NOT NULL DEFAULT now(),
    updated_at   timestamptz NOT NULL DEFAULT now(),
    version      bigint      NOT NULL DEFAULT 0,
    CONSTRAINT product_pkey PRIMARY KEY (id),
    CONSTRAINT product_slug_key UNIQUE (slug),
    CONSTRAINT product_created_by_fkey FOREIGN KEY (created_by) REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT product_slug_check CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$' AND length(slug) <= 120),
    CONSTRAINT product_state_check CHECK (state IN ('DRAFT', 'PUBLISHED', 'WITHDRAWN', 'ARCHIVED')),
    -- SM-01: a product that has been published keeps its first publication time; Archived is final.
    CONSTRAINT product_published_at_check CHECK (state = 'DRAFT' OR published_at IS NOT NULL),
    CONSTRAINT product_archived_at_check CHECK ((state = 'ARCHIVED') = (archived_at IS NOT NULL))
);
CREATE INDEX product_state_updated_at_idx ON product (state, updated_at DESC);
CREATE INDEX product_published_at_idx ON product (published_at DESC) WHERE state = 'PUBLISHED';
CREATE INDEX product_created_by_idx ON product (created_by);

CREATE TABLE product_translation (
    product_id  uuid NOT NULL,
    locale      text NOT NULL,
    name        text NOT NULL,
    description text,
    attributes  jsonb,
    -- 'simple' configuration: no stemming, works for English words and Khmer tokens alike (ADR-011).
    search_text tsvector GENERATED ALWAYS AS (
        to_tsvector('simple'::regconfig, coalesce(name, '') || ' ' || coalesce(description, ''))) STORED,
    CONSTRAINT product_translation_pkey PRIMARY KEY (product_id, locale),
    CONSTRAINT product_translation_product_id_fkey FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE CASCADE,
    CONSTRAINT product_translation_locale_check CHECK (locale IN ('km', 'en')),
    CONSTRAINT product_translation_name_check CHECK (length(btrim(name)) BETWEEN 1 AND 200),
    CONSTRAINT product_translation_attributes_check CHECK (attributes IS NULL OR jsonb_typeof(attributes) = 'array')
);
CREATE INDEX product_translation_search_text_idx ON product_translation USING gin (search_text);
CREATE INDEX product_translation_name_trgm_idx ON product_translation USING gin (name gin_trgm_ops);
CREATE INDEX product_translation_attributes_idx ON product_translation USING gin (attributes jsonb_path_ops);

CREATE TABLE product_category (
    product_id  uuid NOT NULL,
    category_id uuid NOT NULL,
    CONSTRAINT product_category_pkey PRIMARY KEY (product_id, category_id),
    CONSTRAINT product_category_product_id_fkey FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE CASCADE,
    CONSTRAINT product_category_category_id_fkey FOREIGN KEY (category_id) REFERENCES category (id) ON DELETE RESTRICT
);
CREATE INDEX product_category_category_id_idx ON product_category (category_id);

CREATE TABLE product_option (
    id         uuid    NOT NULL DEFAULT uuidv7(),
    product_id uuid    NOT NULL,
    position   integer NOT NULL,
    name       jsonb   NOT NULL,
    CONSTRAINT product_option_pkey PRIMARY KEY (id),
    CONSTRAINT product_option_product_id_fkey FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE CASCADE,
    CONSTRAINT product_option_name_check CHECK (jsonb_typeof(name) = 'object')
);
CREATE INDEX product_option_product_id_idx ON product_option (product_id);

CREATE TABLE product_option_value (
    id        uuid    NOT NULL DEFAULT uuidv7(),
    option_id uuid    NOT NULL,
    position  integer NOT NULL,
    value     jsonb   NOT NULL,
    CONSTRAINT product_option_value_pkey PRIMARY KEY (id),
    CONSTRAINT product_option_value_option_id_fkey FOREIGN KEY (option_id)
        REFERENCES product_option (id) ON DELETE CASCADE,
    CONSTRAINT product_option_value_value_check CHECK (jsonb_typeof(value) = 'object')
);
CREATE INDEX product_option_value_option_id_idx ON product_option_value (option_id);

CREATE TABLE sku (
    id               uuid          NOT NULL DEFAULT uuidv7(),
    product_id       uuid          NOT NULL,
    sku_code         text          NOT NULL,
    option_signature text          NOT NULL,
    price_amount     numeric(12,2),
    price_currency   char(3)       NOT NULL DEFAULT 'USD',
    is_active        boolean       NOT NULL DEFAULT true,
    low_stock_level  integer,
    created_at       timestamptz   NOT NULL DEFAULT now(),
    updated_at       timestamptz   NOT NULL DEFAULT now(),
    version          bigint        NOT NULL DEFAULT 0,
    CONSTRAINT sku_pkey PRIMARY KEY (id),
    CONSTRAINT sku_product_id_fkey FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE RESTRICT,
    CONSTRAINT sku_sku_code_key UNIQUE (sku_code),
    CONSTRAINT sku_product_id_option_signature_key UNIQUE (product_id, option_signature),
    -- UBD-06, approved by the project owner on 2026-12-08.
    CONSTRAINT sku_sku_code_check CHECK (sku_code ~ '^[A-Z0-9]+(-[A-Z0-9]+)*$' AND length(sku_code) <= 64),
    CONSTRAINT sku_price_amount_check CHECK (price_amount IS NULL OR price_amount >= 0),
    -- Relaxed by migration when UBD-10 (additional currencies) is decided.
    CONSTRAINT sku_price_currency_check CHECK (price_currency = 'USD'),
    CONSTRAINT sku_low_stock_level_check CHECK (low_stock_level IS NULL OR low_stock_level >= 0)
);

CREATE TABLE sku_option_value (
    sku_id          uuid NOT NULL,
    option_value_id uuid NOT NULL,
    CONSTRAINT sku_option_value_pkey PRIMARY KEY (sku_id, option_value_id),
    CONSTRAINT sku_option_value_sku_id_fkey FOREIGN KEY (sku_id) REFERENCES sku (id) ON DELETE CASCADE,
    CONSTRAINT sku_option_value_option_value_id_fkey FOREIGN KEY (option_value_id)
        REFERENCES product_option_value (id) ON DELETE RESTRICT
);
CREATE INDEX sku_option_value_option_value_id_idx ON sku_option_value (option_value_id);

-- Price history (FR-CAT-011): append-only for the runtime role (afterMigrate__grants.sql).
CREATE TABLE sku_price_change (
    id              uuid          NOT NULL DEFAULT uuidv7(),
    sku_id          uuid          NOT NULL,
    previous_amount numeric(12,2),
    new_amount      numeric(12,2) NOT NULL,
    currency        char(3)       NOT NULL DEFAULT 'USD',
    changed_by      uuid          NOT NULL,
    reason          text,
    changed_at      timestamptz   NOT NULL DEFAULT now(),
    CONSTRAINT sku_price_change_pkey PRIMARY KEY (id),
    CONSTRAINT sku_price_change_sku_id_fkey FOREIGN KEY (sku_id) REFERENCES sku (id) ON DELETE RESTRICT,
    CONSTRAINT sku_price_change_changed_by_fkey FOREIGN KEY (changed_by)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT sku_price_change_new_amount_check CHECK (new_amount >= 0),
    CONSTRAINT sku_price_change_currency_check CHECK (currency = 'USD')
);
CREATE INDEX sku_price_change_sku_id_idx ON sku_price_change (sku_id, changed_at DESC);
CREATE INDEX sku_price_change_changed_by_idx ON sku_price_change (changed_by);

CREATE TABLE product_media (
    id           uuid        NOT NULL DEFAULT uuidv7(),
    product_id   uuid        NOT NULL,
    sku_id       uuid,
    storage_key  text        NOT NULL,
    content_type text        NOT NULL,
    byte_size    integer     NOT NULL,
    width        integer     NOT NULL,
    height       integer     NOT NULL,
    position     integer     NOT NULL,
    alt_text     jsonb       NOT NULL DEFAULT '{}'::jsonb,
    created_by   uuid        NOT NULL,
    created_at   timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT product_media_pkey PRIMARY KEY (id),
    CONSTRAINT product_media_product_id_fkey FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE CASCADE,
    CONSTRAINT product_media_sku_id_fkey FOREIGN KEY (sku_id) REFERENCES sku (id) ON DELETE SET NULL,
    CONSTRAINT product_media_created_by_fkey FOREIGN KEY (created_by) REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT product_media_storage_key_key UNIQUE (storage_key),
    CONSTRAINT product_media_storage_key_check CHECK (storage_key ~ '^[a-z0-9/-]+\.(jpg|png|webp)$'),
    CONSTRAINT product_media_content_type_check CHECK (content_type IN ('image/jpeg', 'image/png', 'image/webp')),
    CONSTRAINT product_media_byte_size_check CHECK (byte_size > 0),
    CONSTRAINT product_media_dimensions_check CHECK (width > 0 AND height > 0),
    CONSTRAINT product_media_position_check CHECK (position >= 0),
    CONSTRAINT product_media_alt_text_check CHECK (jsonb_typeof(alt_text) = 'object')
);
CREATE INDEX product_media_product_id_idx ON product_media (product_id, position);
CREATE INDEX product_media_sku_id_idx ON product_media (sku_id);
