-- Task 19A. Delivery attempt history and manual resend (FR-NOT-013, EP-NOT-01, EP-NOT-02).
--
-- notification_attempt: one append-only row per attempt to hand a message to the transport. SENT means the
-- transport accepted it, not that the recipient received it. Only a failure category is kept, never the error text.
-- attempt_base: attempts made before the latest manual resend, so a resend gets a fresh bounded budget while
-- attempt numbers stay unique. resend_count: manual resends.
SET lock_timeout = '5s';

ALTER TABLE notification
    ADD COLUMN attempt_base integer NOT NULL DEFAULT 0,
    ADD COLUMN resend_count integer NOT NULL DEFAULT 0,
    ADD CONSTRAINT notification_attempt_base_check CHECK (attempt_base >= 0 AND attempt_base <= attempts),
    ADD CONSTRAINT notification_resend_count_check CHECK (resend_count >= 0);

CREATE TABLE notification_attempt (
    id              uuid        NOT NULL DEFAULT uuidv7(),
    notification_id uuid        NOT NULL,
    attempt_number  integer     NOT NULL,
    attempted_at    timestamptz NOT NULL DEFAULT now(),
    outcome         text        NOT NULL,
    error_category  text,
    CONSTRAINT notification_attempt_pkey PRIMARY KEY (id),
    CONSTRAINT notification_attempt_notification_id_fkey FOREIGN KEY (notification_id)
        REFERENCES notification (id) ON DELETE CASCADE,
    CONSTRAINT notification_attempt_number_key UNIQUE (notification_id, attempt_number),
    CONSTRAINT notification_attempt_number_check CHECK (attempt_number >= 1),
    CONSTRAINT notification_attempt_outcome_check CHECK (outcome IN ('SENT', 'RETRY_SCHEDULED', 'FAILED')),
    CONSTRAINT notification_attempt_error_check CHECK ((outcome = 'SENT') = (error_category IS NULL)),
    CONSTRAINT notification_attempt_error_category_check
        CHECK (error_category IS NULL OR error_category ~ '^[A-Z][A-Z0-9_]*$')
);

CREATE INDEX notification_created_at_idx ON notification (created_at);
CREATE INDEX notification_event_type_created_at_idx ON notification (event_type, created_at);

-- Read-only reporting view (alerts and statistics): no destination, payload, or secret.
CREATE VIEW report_notification AS
SELECT n.id AS notification_id, n.event_type, n.recipient_type, n.channel, n.state, n.attempts, n.last_error_category,
       n.created_at, n.sent_at
FROM notification n;
