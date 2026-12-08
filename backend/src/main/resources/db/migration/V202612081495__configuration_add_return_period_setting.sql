-- Task 19A. Owner decision of 2026-12-08 (UBD-20 unresolved): the return period is a business setting with no
-- default; return requests are refused until it is set.
SET lock_timeout = '5s';

INSERT INTO business_setting (setting_key, value, value_schema) VALUES ('returns.period_days', NULL, 'positive-days-v1');
