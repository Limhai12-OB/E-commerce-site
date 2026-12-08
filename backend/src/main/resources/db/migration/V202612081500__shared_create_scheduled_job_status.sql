-- Task 19A. Last run of each scheduled job, shared by all application instances (operational visibility; jobs
-- themselves stay safe across instances through their own conditional updates and SKIP LOCKED claims).
SET lock_timeout = '5s';

CREATE TABLE scheduled_job_status (
    job_name             text        NOT NULL,
    last_started_at      timestamptz NOT NULL,
    last_finished_at     timestamptz,
    last_outcome         text        NOT NULL,
    last_item_count      integer,
    last_error_category  text,
    consecutive_failures integer     NOT NULL DEFAULT 0,
    last_success_at      timestamptz,
    CONSTRAINT scheduled_job_status_pkey PRIMARY KEY (job_name),
    CONSTRAINT scheduled_job_status_name_check CHECK (job_name ~ '^[a-z][a-z0-9-]*$'),
    CONSTRAINT scheduled_job_status_outcome_check CHECK (last_outcome IN ('RUNNING', 'SUCCEEDED', 'FAILED')),
    CONSTRAINT scheduled_job_status_failures_check CHECK (consecutive_failures >= 0)
);

CREATE VIEW report_scheduled_job AS
SELECT job_name, last_started_at, last_finished_at, last_outcome, last_item_count, last_error_category,
       consecutive_failures, last_success_at
FROM scheduled_job_status;
