-- Milestone 1 (Task 14): stored outcomes of idempotent requests (docs/05-database/DATA_DICTIONARY.md
-- Section 5.15, DATABASE_DESIGN.md Section 10). Owned by the shared kernel.
SET lock_timeout = '5s';

CREATE TABLE idempotency_record (
    id              uuid        NOT NULL DEFAULT uuidv7(),
    scope           text        NOT NULL,
    idempotency_key text        NOT NULL,
    request_hash    bytea       NOT NULL,
    response_status integer     NOT NULL,
    resource_type   text,
    resource_id     uuid,
    created_at      timestamptz NOT NULL DEFAULT now(),
    expires_at      timestamptz NOT NULL,
    CONSTRAINT idempotency_record_pkey PRIMARY KEY (id),
    CONSTRAINT idempotency_record_scope_idempotency_key_key UNIQUE (scope, idempotency_key),
    CONSTRAINT idempotency_record_key_length_check CHECK (length(idempotency_key) BETWEEN 16 AND 100),
    CONSTRAINT idempotency_record_request_hash_length_check CHECK (length(request_hash) = 32),
    CONSTRAINT idempotency_record_response_status_check CHECK (response_status BETWEEN 200 AND 599)
);

CREATE INDEX idempotency_record_expires_at_idx ON idempotency_record (expires_at);
