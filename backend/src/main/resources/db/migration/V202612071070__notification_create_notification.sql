-- Milestone 1 (Task 14): the notification table, brought forward from Milestone 5 because account
-- recovery needs a transactional outbox now (DATA_DICTIONARY.md Section 5.14).
--
-- Amendments to the data dictionary, recorded in DATA_DICTIONARY.md Section 5.14:
--   order_id is not created yet: customer_order arrives in Milestone 4, whose migration adds the
--     column and its foreign key.
--   staff_id: recipient when the message is for a staff member.
--   secret_ciphertext: a short-lived secret (recovery link token) encrypted with AES-256-GCM under the
--     application data key, which is not stored in the database. It is erased when the message is
--     sent, fails, or expires; payload never contains secrets.
--   expires_at: a message carrying a secret is not sent after the secret expires.
--   claimed_until: lease of a delivery worker; rows are claimed with FOR UPDATE SKIP LOCKED so that
--     several instances never send the same message at the same time.
SET lock_timeout = '5s';

CREATE TABLE notification (
    id                  uuid        NOT NULL DEFAULT uuidv7(),
    dedup_key           text        NOT NULL,
    recipient_type      text        NOT NULL,
    customer_id         uuid,
    staff_id            uuid,
    event_type          text        NOT NULL,
    channel             text        NOT NULL,
    locale              text        NOT NULL,
    destination         text,
    payload             jsonb       NOT NULL,
    secret_ciphertext   bytea,
    state               text        NOT NULL DEFAULT 'PENDING',
    attempts            integer     NOT NULL DEFAULT 0,
    next_attempt_at     timestamptz,
    claimed_until       timestamptz,
    expires_at          timestamptz,
    last_error_category text,
    read_at             timestamptz,
    created_at          timestamptz NOT NULL DEFAULT now(),
    sent_at             timestamptz,
    CONSTRAINT notification_pkey PRIMARY KEY (id),
    CONSTRAINT notification_dedup_key_key UNIQUE (dedup_key),
    CONSTRAINT notification_customer_id_fkey FOREIGN KEY (customer_id)
        REFERENCES customer_account (id) ON DELETE SET NULL,
    CONSTRAINT notification_staff_id_fkey FOREIGN KEY (staff_id)
        REFERENCES staff_account (id) ON DELETE RESTRICT,
    CONSTRAINT notification_recipient_type_check CHECK (recipient_type IN ('CUSTOMER', 'GUEST', 'STAFF')),
    CONSTRAINT notification_channel_check CHECK (channel IN ('EMAIL', 'IN_APP')),
    CONSTRAINT notification_locale_check CHECK (locale IN ('km', 'en')),
    CONSTRAINT notification_state_check CHECK (state IN ('PENDING', 'SENDING', 'SENT', 'FAILED', 'EXPIRED')),
    CONSTRAINT notification_attempts_check CHECK (attempts >= 0),
    CONSTRAINT notification_event_type_check CHECK (event_type ~ '^[A-Z][A-Z0-9_]*$'),
    CONSTRAINT notification_secret_cleared_check
        CHECK (state IN ('PENDING', 'SENDING') OR secret_ciphertext IS NULL),
    CONSTRAINT notification_secret_expiry_check CHECK (secret_ciphertext IS NULL OR expires_at IS NOT NULL)
);

CREATE INDEX notification_customer_id_idx ON notification (customer_id);
CREATE INDEX notification_staff_id_idx ON notification (staff_id);
CREATE INDEX notification_state_idx ON notification (state);
CREATE INDEX notification_next_attempt_at_idx ON notification (next_attempt_at);
