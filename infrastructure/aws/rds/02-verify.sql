-- AWS-01 — Read-only checks after the migration task (run as the master user or commerce_owner).
\set ON_ERROR_STOP on
\connect commerce
SELECT version();
SHOW server_version;
SHOW timezone;
SELECT extname, extversion FROM pg_extension WHERE extname IN ('citext', 'pg_trgm') ORDER BY 1;
-- Migration history: every row successful; the last version is the newest migration in the release.
SELECT count(*) AS migrations, bool_and(success) AS all_successful, max(version) AS latest
FROM commerce.flyway_schema_history WHERE version IS NOT NULL;
-- The runtime role owns nothing and cannot create objects.
SELECT count(*) AS objects_owned_by_runtime_role FROM pg_class c JOIN pg_roles r ON r.oid = c.relowner
WHERE r.rolname = 'commerce_app';
SELECT has_schema_privilege('commerce_app', 'commerce', 'CREATE') AS runtime_can_create_in_schema,
       has_table_privilege('commerce_app', 'commerce.audit_record', 'UPDATE') AS runtime_can_update_audit,
       has_table_privilege('commerce_app', 'commerce.flyway_schema_history', 'INSERT') AS runtime_can_write_history;
-- Expected: 0, false, false, false.
