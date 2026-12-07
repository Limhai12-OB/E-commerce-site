-- Re-applied after every migration run (docs/05-database/MIGRATION_STRATEGY.md Section 2.2).
-- The runtime role commerce_app gets data access only: no DDL, no ownership, no TRUNCATE.
GRANT USAGE ON SCHEMA commerce TO commerce_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA commerce TO commerce_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA commerce TO commerce_app;

-- The application may read the migration history (for start-up validation) but never change it.
REVOKE INSERT, UPDATE, DELETE, TRUNCATE ON commerce.flyway_schema_history FROM commerce_app;

-- The statements below name tables by version; each applies only once its table exists, so that a migration run
-- with an earlier target (an upgrade test, or a partial roll-forward) does not fail here.
DO $$
BEGIN
    -- Append-only audit record (DATABASE_DESIGN.md Section 13, NFR-OBS-010): SELECT and INSERT only.
    -- The table's trigger refuses UPDATE, DELETE, and TRUNCATE as well.
    IF to_regclass('commerce.audit_record') IS NOT NULL THEN
        REVOKE UPDATE, DELETE, TRUNCATE ON commerce.audit_record FROM commerce_app;
    END IF;
    -- The permission catalogue is fixed in code and changed only by migrations (FR-STA-006).
    IF to_regclass('commerce.permission') IS NOT NULL THEN
        REVOKE INSERT, UPDATE, DELETE, TRUNCATE ON commerce.permission FROM commerce_app;
    END IF;
END
$$;
