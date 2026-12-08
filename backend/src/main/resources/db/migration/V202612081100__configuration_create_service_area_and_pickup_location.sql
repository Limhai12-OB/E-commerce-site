-- Task 16A: delivery service areas and the pickup location (DATA_DICTIONARY.md Section 5.5).
-- Both are configured by staff (SETTINGS_MANAGE); no area, location, address, or hours is inserted here. The area
-- definition format is technical (a list of provinces and optional districts matched against the address); the actual
-- area, initially Phnom Penh (RULE-CHK-004, SEL-12), is entered by the business (UBD-13). The pickup location's details
-- are undecided (UBD-32, UBD-33): a location is offered at checkout only when it is active.
SET lock_timeout = '5s';

CREATE TABLE service_area (
    id         uuid        NOT NULL DEFAULT uuidv7(),
    code       text        NOT NULL,
    name       jsonb       NOT NULL,
    definition jsonb       NOT NULL,
    is_active  boolean     NOT NULL DEFAULT true,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    version    bigint      NOT NULL DEFAULT 0,
    CONSTRAINT service_area_pkey PRIMARY KEY (id),
    CONSTRAINT service_area_code_key UNIQUE (code),
    CONSTRAINT service_area_code_check CHECK (code ~ '^[A-Z0-9]+(_[A-Z0-9]+)*$' AND length(code) <= 40),
    CONSTRAINT service_area_name_check CHECK (jsonb_typeof(name) = 'object' AND name ? 'km' AND name ? 'en'),
    CONSTRAINT service_area_definition_check CHECK (jsonb_typeof(definition -> 'provinces') = 'array'
        AND jsonb_array_length(definition -> 'provinces') > 0)
);

CREATE TABLE pickup_location (
    id               uuid        NOT NULL DEFAULT uuidv7(),
    name             jsonb       NOT NULL,
    address          jsonb       NOT NULL,
    collection_hours jsonb,
    is_active        boolean     NOT NULL DEFAULT false,
    created_at       timestamptz NOT NULL DEFAULT now(),
    updated_at       timestamptz NOT NULL DEFAULT now(),
    version          bigint      NOT NULL DEFAULT 0,
    CONSTRAINT pickup_location_pkey PRIMARY KEY (id),
    CONSTRAINT pickup_location_name_check CHECK (jsonb_typeof(name) = 'object' AND name ? 'km' AND name ? 'en'),
    CONSTRAINT pickup_location_address_check CHECK (jsonb_typeof(address) = 'object' AND address ? 'km'
        AND address ? 'en')
);
-- One pickup location in Release 1 (FR-CHK-010, FR-INV-001).
CREATE UNIQUE INDEX pickup_location_one_active_idx ON pickup_location ((true)) WHERE is_active;
