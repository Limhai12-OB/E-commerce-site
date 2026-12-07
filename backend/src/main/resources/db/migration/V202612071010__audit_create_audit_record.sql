-- Milestone 1 (Task 14): append-only, hash-chained audit record (DATA_DICTIONARY.md Section 5.4,
-- SECURITY_ARCHITECTURE.md, NFR-OBS-009 to NFR-OBS-011).
--
-- Amendments to the data dictionary, recorded in DATA_DICTIONARY.md Section 5.4:
--   sequence_number  orders the hash chain; values are assigned while the chain lock is held, so the
--                    chain order equals the commit order.
--   outcome          distinguishes successful, failed, and refused actions (failed sign-ins and
--                    refused operations are audited too).
SET lock_timeout = '5s';

CREATE TABLE audit_record (
    id                  uuid        NOT NULL DEFAULT uuidv7(),
    sequence_number     bigint      GENERATED ALWAYS AS IDENTITY,
    occurred_at         timestamptz NOT NULL DEFAULT now(),
    actor_type          text        NOT NULL,
    actor_id            uuid,
    action              text        NOT NULL,
    outcome             text        NOT NULL DEFAULT 'SUCCESS',
    resource_type       text        NOT NULL,
    resource_id         text,
    previous_values     jsonb,
    new_values          jsonb,
    reason              text,
    approval_request_id uuid,
    under_oversight     boolean     NOT NULL DEFAULT false,
    correlation_id      text,
    previous_hash       bytea,
    record_hash         bytea       NOT NULL,
    CONSTRAINT audit_record_pkey PRIMARY KEY (id),
    CONSTRAINT audit_record_sequence_number_key UNIQUE (sequence_number),
    CONSTRAINT audit_record_actor_type_check CHECK (actor_type IN ('STAFF', 'CUSTOMER', 'GUEST', 'SYSTEM')),
    CONSTRAINT audit_record_actor_id_check CHECK (actor_type IN ('GUEST', 'SYSTEM') OR actor_id IS NOT NULL),
    CONSTRAINT audit_record_outcome_check CHECK (outcome IN ('SUCCESS', 'FAILURE', 'DENIED')),
    CONSTRAINT audit_record_action_check CHECK (action ~ '^[A-Z][A-Z0-9_]*$'),
    CONSTRAINT audit_record_record_hash_length_check CHECK (length(record_hash) = 32),
    CONSTRAINT audit_record_previous_hash_length_check CHECK (previous_hash IS NULL OR length(previous_hash) = 32)
);

CREATE INDEX audit_record_occurred_at_idx ON audit_record (occurred_at);
CREATE INDEX audit_record_actor_id_idx ON audit_record (actor_id);
CREATE INDEX audit_record_action_idx ON audit_record (action);
CREATE INDEX audit_record_resource_type_resource_id_occurred_at_idx
    ON audit_record (resource_type, resource_id, occurred_at);

-- Append-only, independently of grants: the application role has only SELECT and INSERT
-- (afterMigrate__grants.sql), and this trigger also refuses UPDATE and DELETE by any role that has
-- not disabled it. A schema owner or superuser can still disable the trigger; the hash chain makes
-- such changes detectable, not impossible (SECURITY_ARCHITECTURE.md, residual trust).
CREATE FUNCTION audit_record_refuse_change() RETURNS trigger
    LANGUAGE plpgsql AS
$$
BEGIN
    RAISE EXCEPTION 'audit_record is append-only: % refused', TG_OP
        USING ERRCODE = 'insufficient_privilege';
END;
$$;

CREATE TRIGGER audit_record_append_only
    BEFORE UPDATE OR DELETE ON audit_record
    FOR EACH ROW EXECUTE FUNCTION audit_record_refuse_change();

CREATE TRIGGER audit_record_no_truncate
    BEFORE TRUNCATE ON audit_record
    FOR EACH STATEMENT EXECUTE FUNCTION audit_record_refuse_change();
