-- Task 18A: the review of an uncollected pickup can now end in cancellation of the order (FR-PUP-012, EP-CAN-03,
-- SM-06 UNCOLLECTED to RETURNED_TO_STOCK). The cancellation itself is recorded by after-sales.
SET lock_timeout = '5s';

ALTER TABLE pickup_follow_up DROP CONSTRAINT pickup_follow_up_decision_check;
ALTER TABLE pickup_follow_up ADD CONSTRAINT pickup_follow_up_decision_check CHECK ((kind = 'REVIEW') = (decision IS NOT NULL)
    AND (decision IS NULL OR decision IN ('KEEP_WAITING', 'CANCEL_ORDER')));
