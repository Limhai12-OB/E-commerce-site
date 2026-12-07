-- Milestone 1 (Task 14): business settings (DATA_DICTIONARY.md Section 5.5). Keys are created with a
-- null value: no business value is seeded, and an unset value makes a dependent operation refuse with
-- POLICY_NOT_CONFIGURED (NFR-CFG-002). The keys and their validation schemas are defined in code
-- (app.commerce.configuration.SettingDefinition); BusinessSettingsIT checks that both lists agree.
SET lock_timeout = '5s';

CREATE TABLE business_setting (
    setting_key  text        NOT NULL,
    value        jsonb,
    value_schema text        NOT NULL,
    updated_by   uuid,
    updated_at   timestamptz NOT NULL DEFAULT now(),
    version      bigint      NOT NULL DEFAULT 0,
    CONSTRAINT business_setting_pkey PRIMARY KEY (setting_key),
    CONSTRAINT business_setting_updated_by_fkey FOREIGN KEY (updated_by)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT business_setting_setting_key_check CHECK (setting_key ~ '^[a-z]+(\.[a-z_]+)+$'),
    CONSTRAINT business_setting_value_check CHECK (value IS NULL OR jsonb_typeof(value) <> 'null')
);

CREATE INDEX business_setting_updated_by_idx ON business_setting (updated_by);

-- Settings whose meaning is established by the requirements (FR-ADM-005, FR-SPT-002, FR-STO-007,
-- SCR-A-028). delivery.pricing has no value schema yet because the pricing model is undecided
-- (UBD-14): it is listed so the dashboard can show it as not set, and it cannot be edited.
INSERT INTO business_setting (setting_key, value, value_schema) VALUES
    ('business.display_name', NULL, 'localized-text-v1'),
    ('business.contact_channels', NULL, 'contact-channels-v1'),
    ('customer.policy_links', NULL, 'policy-links-v1'),
    ('pickup.waiting_level_hours', NULL, 'positive-hours-v1'),
    ('delivery.pricing', NULL, 'undecided');
