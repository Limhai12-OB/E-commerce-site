-- Task 19A. Read-only reporting views published by the fulfillment module. No collector names, party contacts,
-- pickup codes, or tokens.
SET lock_timeout = '5s';

CREATE VIEW report_fulfillment AS
SELECT f.id AS fulfillment_id, f.order_id, f.method, f.state, f.created_at, f.preparation_started_at, f.prepared_at,
       f.ready_at, f.stock_deducted_at, f.completed_at
FROM fulfillment f;

CREATE VIEW report_delivery_attempt AS
SELECT a.id AS attempt_id, a.fulfillment_id, a.attempt_number, a.started_at, a.outcome, a.outcome_recorded_at,
       a.review_decision, a.reviewed_at
FROM delivery_attempt a;

CREATE INDEX fulfillment_completed_at_idx ON fulfillment (completed_at) WHERE completed_at IS NOT NULL;
CREATE INDEX delivery_attempt_outcome_recorded_at_idx ON delivery_attempt (outcome_recorded_at)
    WHERE outcome_recorded_at IS NOT NULL;
