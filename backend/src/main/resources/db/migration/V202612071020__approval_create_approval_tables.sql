-- Milestone 1 (Task 14): sensitive operation approval (DATA_DICTIONARY.md Section 5.3,
-- SECURITY_ARCHITECTURE.md Section 7, ADR-012). oversight_arrangement is Milestone 5 (Conditional,
-- BA-A02), so approval_request.oversight_arrangement_id is created without its foreign key; the
-- Milestone 5 migration adds the constraint together with the table.
SET lock_timeout = '5s';

CREATE TABLE approval_policy (
    operation_type             text        NOT NULL,
    requires_approval          boolean,
    approve_permission         text        NOT NULL,
    execute_permission         text        NOT NULL,
    distinct_executor_required boolean     NOT NULL DEFAULT false,
    updated_at                 timestamptz NOT NULL DEFAULT now(),
    version                    bigint      NOT NULL DEFAULT 0,
    CONSTRAINT approval_policy_pkey PRIMARY KEY (operation_type),
    CONSTRAINT approval_policy_operation_type_check CHECK (operation_type ~ '^[A-Z][A-Z0-9_]*$')
);

CREATE TABLE approval_request (
    id                         uuid        NOT NULL DEFAULT uuidv7(),
    operation_type             text        NOT NULL,
    subject_type               text        NOT NULL,
    subject_id                 uuid        NOT NULL,
    proposal                   jsonb       NOT NULL,
    proposal_hash              bytea       NOT NULL,
    distinct_executor_required boolean     NOT NULL,
    reason                     text        NOT NULL,
    state                      text        NOT NULL DEFAULT 'PENDING',
    requested_by               uuid        NOT NULL,
    requested_at               timestamptz NOT NULL DEFAULT now(),
    decided_by                 uuid,
    decided_at                 timestamptz,
    decision_reason            text,
    executed_by                uuid,
    executed_at                timestamptz,
    oversight_arrangement_id   uuid,
    version                    bigint      NOT NULL DEFAULT 0,
    CONSTRAINT approval_request_pkey PRIMARY KEY (id),
    CONSTRAINT approval_request_operation_type_fkey FOREIGN KEY (operation_type)
        REFERENCES approval_policy (operation_type) ON DELETE RESTRICT,
    CONSTRAINT approval_request_reason_check CHECK (length(btrim(reason)) BETWEEN 1 AND 1000),
    CONSTRAINT approval_request_state_check
        CHECK (state IN ('PENDING', 'APPROVED', 'REJECTED', 'WITHDRAWN', 'EXECUTED')),
    CONSTRAINT approval_request_proposal_hash_length_check CHECK (length(proposal_hash) = 32),
    -- Separation of duties (SECURITY_ARCHITECTURE.md Section 7, rule 2), repeated in the database
    -- so that a coding error cannot store a self-approved or approver-executed request.
    CONSTRAINT approval_request_no_self_approval_check
        CHECK (oversight_arrangement_id IS NOT NULL OR decided_by IS NULL OR decided_by <> requested_by),
    CONSTRAINT approval_request_executor_separation_check
        CHECK (oversight_arrangement_id IS NOT NULL OR executed_by IS NULL
               OR (executed_by <> decided_by
                   AND (NOT distinct_executor_required OR executed_by <> requested_by))),
    CONSTRAINT approval_request_rejection_reason_check
        CHECK (state <> 'REJECTED' OR decision_reason IS NOT NULL),
    -- Each state carries the facts that led to it. A request may be withdrawn before or after approval,
    -- so WITHDRAWN may or may not carry a decision.
    CONSTRAINT approval_request_pending_undecided_check
        CHECK (state <> 'PENDING' OR (decided_by IS NULL AND decided_at IS NULL)),
    CONSTRAINT approval_request_decision_facts_check
        CHECK (state IN ('PENDING', 'WITHDRAWN') OR (decided_by IS NOT NULL AND decided_at IS NOT NULL)),
    CONSTRAINT approval_request_execution_facts_check
        CHECK ((state = 'EXECUTED') = (executed_by IS NOT NULL AND executed_at IS NOT NULL))
);

CREATE INDEX approval_request_operation_type_idx ON approval_request (operation_type);
CREATE INDEX approval_request_state_requested_at_idx ON approval_request (state, requested_at);
CREATE INDEX approval_request_requested_by_idx ON approval_request (requested_by);
CREATE INDEX approval_request_subject_idx ON approval_request (subject_type, subject_id);

-- Operation types implemented in Milestone 1 (SECURITY_ARCHITECTURE.md Section 7). Later milestones
-- add their own rows (STOCK_ADJUSTMENT, ALLOCATION_TRANSFER, IMPORT_APPLY) with the operation.
INSERT INTO approval_policy (operation_type, requires_approval, approve_permission, execute_permission,
                             distinct_executor_required)
VALUES ('ACCESS_GRANT', true, 'ACCESS_APPROVE', 'STAFF_MANAGE', false),
       ('STAFF_MFA_RESET', true, 'ACCESS_APPROVE', 'STAFF_MANAGE', false);
