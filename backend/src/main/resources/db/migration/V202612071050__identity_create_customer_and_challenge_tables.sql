-- Milestone 1 (Task 14): customer accounts, verification challenges, and shared abuse counters
-- (DATA_DICTIONARY.md Section 5.1). The session tables already exist (V202612070910).
--
-- Amendments to the data dictionary, recorded in DATA_DICTIONARY.md Section 5.1:
--   customer_account.status also allows DISABLED (containment of a compromised account, NFR-SEC-007),
--     in addition to ACTIVE and CLOSED.
--   verification_challenge.purpose STAFF_CREDENTIAL_SETUP: the single-use link with which a staff
--     member sets the first password, or a new one after an administrator-initiated reset.
--   verification_challenge.secret_hmac is unique: link tokens are looked up by their keyed hash.
SET lock_timeout = '5s';

CREATE TABLE customer_account (
    id                  uuid        NOT NULL DEFAULT uuidv7(),
    email               citext      NOT NULL,
    password_hash       text        NOT NULL,
    full_name           text        NOT NULL,
    phone               text,
    preferred_locale    text        NOT NULL DEFAULT 'km',
    status              text        NOT NULL DEFAULT 'ACTIVE',
    contact_verified_at timestamptz,
    closed_at           timestamptz,
    created_at          timestamptz NOT NULL DEFAULT now(),
    updated_at          timestamptz NOT NULL DEFAULT now(),
    version             bigint      NOT NULL DEFAULT 0,
    CONSTRAINT customer_account_pkey PRIMARY KEY (id),
    -- The address stays reserved after closure until BA-A03 decides on reuse (NFR-PRV-006).
    CONSTRAINT customer_account_email_key UNIQUE (email),
    CONSTRAINT customer_account_email_format_check CHECK (email ~ '^[^@\s]+@[^@\s]+$' AND length(email) <= 254),
    CONSTRAINT customer_account_full_name_check CHECK (length(btrim(full_name)) BETWEEN 1 AND 200),
    CONSTRAINT customer_account_phone_check CHECK (phone IS NULL OR phone ~ '^\+855[1-9][0-9]{7,8}$'),
    CONSTRAINT customer_account_preferred_locale_check CHECK (preferred_locale IN ('km', 'en')),
    CONSTRAINT customer_account_status_check CHECK (status IN ('ACTIVE', 'DISABLED', 'CLOSED')),
    CONSTRAINT customer_account_closed_check CHECK ((status = 'CLOSED') = (closed_at IS NOT NULL))
);

CREATE INDEX customer_account_status_idx ON customer_account (status);

CREATE TABLE verification_challenge (
    id                    uuid        NOT NULL DEFAULT uuidv7(),
    purpose               text        NOT NULL,
    subject_type          text        NOT NULL,
    subject_id            uuid        NOT NULL,
    secret_hmac           bytea       NOT NULL,
    expires_at            timestamptz NOT NULL,
    failed_attempts       integer     NOT NULL DEFAULT 0,
    max_attempts          integer     NOT NULL,
    consumed_at           timestamptz,
    requester_fingerprint bytea,
    created_at            timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT verification_challenge_pkey PRIMARY KEY (id),
    CONSTRAINT verification_challenge_secret_hmac_key UNIQUE (secret_hmac),
    CONSTRAINT verification_challenge_purpose_check
        CHECK (purpose IN ('CUSTOMER_RECOVERY', 'STAFF_CREDENTIAL_SETUP', 'CONTACT_VERIFICATION', 'GUEST_ORDER_ACCESS')),
    CONSTRAINT verification_challenge_subject_type_check CHECK (subject_type IN ('CUSTOMER', 'STAFF', 'ORDER')),
    CONSTRAINT verification_challenge_failed_attempts_check CHECK (failed_attempts >= 0),
    CONSTRAINT verification_challenge_max_attempts_check CHECK (max_attempts BETWEEN 1 AND 20),
    CONSTRAINT verification_challenge_secret_hmac_length_check CHECK (length(secret_hmac) = 32),
    CONSTRAINT verification_challenge_expiry_check CHECK (expires_at > created_at)
);

CREATE INDEX verification_challenge_subject_type_subject_id_created_at_idx
    ON verification_challenge (subject_type, subject_id, created_at);
CREATE INDEX verification_challenge_expires_at_idx ON verification_challenge (expires_at);

CREATE TABLE request_throttle (
    throttle_key      bytea       NOT NULL,
    scope             text        NOT NULL,
    failures          integer     NOT NULL DEFAULT 0,
    window_started_at timestamptz NOT NULL,
    blocked_until     timestamptz,
    CONSTRAINT request_throttle_pkey PRIMARY KEY (throttle_key),
    CONSTRAINT request_throttle_scope_check CHECK (scope IN (
        'CUSTOMER_SIGN_IN_ACCOUNT', 'STAFF_SIGN_IN_ACCOUNT', 'SIGN_IN_SOURCE', 'REGISTRATION_SOURCE',
        'RECOVERY_SOURCE', 'RECOVERY_ACCOUNT', 'CREDENTIAL_SETUP_SOURCE', 'SECOND_FACTOR_ACCOUNT')),
    CONSTRAINT request_throttle_failures_check CHECK (failures >= 0),
    CONSTRAINT request_throttle_throttle_key_length_check CHECK (length(throttle_key) = 32)
);

CREATE INDEX request_throttle_window_started_at_idx ON request_throttle (window_started_at);
