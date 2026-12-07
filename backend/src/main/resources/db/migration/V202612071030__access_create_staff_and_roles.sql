-- Milestone 1 (Task 14): staff accounts, roles, permissions, and role assignments
-- (DATA_DICTIONARY.md Section 5.2).
--
-- Amendments to the data dictionary, recorded in DATA_DICTIONARY.md Section 5.2:
--   staff_account.password_hash is nullable and password_set_at is added: an account created by an
--     administrator has no password until its holder completes the single-use credential setup.
--   staff_account.mfa_pending_ciphertext, mfa_pending_created_at: a TOTP secret being enrolled, kept
--     apart from the active secret so that enrollment takes effect only after confirmation.
--   staff_account.mfa_last_used_step: last accepted TOTP time step; a code is never accepted twice.
--   staff_recovery_code: single-use second-factor recovery codes, stored only as Argon2id hashes.
--   staff_role_assignment.approval_request_id is null only for bootstrap assignments, made by the
--     operator bootstrap command (initial Business Owner and initial Administrator).
SET lock_timeout = '5s';

CREATE TABLE staff_account (
    id                     uuid        NOT NULL DEFAULT uuidv7(),
    email                  citext      NOT NULL,
    password_hash          text,
    password_set_at        timestamptz,
    full_name              text        NOT NULL,
    status                 text        NOT NULL DEFAULT 'ACTIVE',
    mfa_secret_ciphertext  bytea,
    mfa_enrolled_at        timestamptz,
    mfa_last_used_step     bigint,
    mfa_pending_ciphertext bytea,
    mfa_pending_created_at timestamptz,
    last_sign_in_at        timestamptz,
    created_at             timestamptz NOT NULL DEFAULT now(),
    updated_at             timestamptz NOT NULL DEFAULT now(),
    version                bigint      NOT NULL DEFAULT 0,
    CONSTRAINT staff_account_pkey PRIMARY KEY (id),
    CONSTRAINT staff_account_email_key UNIQUE (email),
    CONSTRAINT staff_account_status_check CHECK (status IN ('ACTIVE', 'DISABLED')),
    CONSTRAINT staff_account_email_format_check CHECK (email ~ '^[^@\s]+@[^@\s]+$' AND length(email) <= 254),
    CONSTRAINT staff_account_full_name_check CHECK (length(btrim(full_name)) BETWEEN 1 AND 200),
    CONSTRAINT staff_account_password_check CHECK ((password_hash IS NULL) = (password_set_at IS NULL)),
    CONSTRAINT staff_account_mfa_check CHECK ((mfa_secret_ciphertext IS NULL) = (mfa_enrolled_at IS NULL)),
    CONSTRAINT staff_account_mfa_pending_check
        CHECK ((mfa_pending_ciphertext IS NULL) = (mfa_pending_created_at IS NULL))
);

CREATE TABLE staff_recovery_code (
    id         uuid        NOT NULL DEFAULT uuidv7(),
    staff_id   uuid        NOT NULL,
    code_hash  text        NOT NULL,
    used_at    timestamptz,
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT staff_recovery_code_pkey PRIMARY KEY (id),
    CONSTRAINT staff_recovery_code_staff_id_fkey FOREIGN KEY (staff_id)
        REFERENCES staff_account (id) ON DELETE CASCADE
);

CREATE INDEX staff_recovery_code_staff_id_idx ON staff_recovery_code (staff_id);

CREATE TABLE role (
    id          uuid        NOT NULL DEFAULT uuidv7(),
    code        text        NOT NULL,
    name        text        NOT NULL,
    description text,
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now(),
    version     bigint      NOT NULL DEFAULT 0,
    CONSTRAINT role_pkey PRIMARY KEY (id),
    CONSTRAINT role_code_key UNIQUE (code),
    CONSTRAINT role_code_check CHECK (code ~ '^[A-Z][A-Z0-9_]{1,49}$'),
    CONSTRAINT role_name_check CHECK (length(btrim(name)) BETWEEN 1 AND 100)
);

CREATE TABLE permission (
    code             text NOT NULL,
    permission_group text NOT NULL,
    description      text NOT NULL,
    CONSTRAINT permission_pkey PRIMARY KEY (code),
    CONSTRAINT permission_permission_group_check CHECK (permission_group ~ '^PG-[A-Z]{3}$')
);

CREATE INDEX permission_permission_group_idx ON permission (permission_group);

CREATE TABLE role_permission (
    role_id         uuid        NOT NULL,
    permission_code text        NOT NULL,
    granted_at      timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT role_permission_pkey PRIMARY KEY (role_id, permission_code),
    CONSTRAINT role_permission_role_id_fkey FOREIGN KEY (role_id) REFERENCES role (id) ON DELETE CASCADE,
    CONSTRAINT role_permission_permission_code_fkey FOREIGN KEY (permission_code)
        REFERENCES permission (code) ON DELETE RESTRICT
);

CREATE INDEX role_permission_permission_code_idx ON role_permission (permission_code);

CREATE TABLE staff_role_assignment (
    staff_id            uuid        NOT NULL,
    role_id             uuid        NOT NULL,
    approval_request_id uuid,
    granted_at          timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT staff_role_assignment_pkey PRIMARY KEY (staff_id, role_id),
    CONSTRAINT staff_role_assignment_staff_id_fkey FOREIGN KEY (staff_id)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT staff_role_assignment_role_id_fkey FOREIGN KEY (role_id) REFERENCES role (id) ON DELETE RESTRICT,
    CONSTRAINT staff_role_assignment_approval_request_id_fkey FOREIGN KEY (approval_request_id)
        REFERENCES approval_request (id) ON DELETE RESTRICT
);

CREATE INDEX staff_role_assignment_role_id_idx ON staff_role_assignment (role_id);
CREATE INDEX staff_role_assignment_approval_request_id_idx ON staff_role_assignment (approval_request_id);
