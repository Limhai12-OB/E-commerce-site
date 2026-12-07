-- Re-applied after every migration run (docs/05-database/MIGRATION_STRATEGY.md Section 2.2).
-- The runtime role commerce_app gets data access only: no DDL, no ownership, no TRUNCATE.
-- Tables with stricter rights (audit_record, inventory_movement: SELECT and INSERT only) revoke
-- the extra privileges here when their milestones add them.
GRANT USAGE ON SCHEMA commerce TO commerce_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA commerce TO commerce_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA commerce TO commerce_app;

-- The application may read the migration history (for start-up validation) but never change it.
REVOKE INSERT, UPDATE, DELETE, TRUNCATE ON commerce.flyway_schema_history FROM commerce_app;
