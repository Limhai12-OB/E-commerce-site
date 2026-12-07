-- Task 13 baseline: database infrastructure only. Business tables are added by the milestone that
-- implements them (docs/05-database/DATA_DICTIONARY.md). Flyway creates the schema `commerce`,
-- owned by the migration role commerce_owner, before this script runs.
SET lock_timeout = '5s';

-- Extensions selected in docs/04-system-architecture/ARCHITECTURE.md Section 12.3. Both are trusted
-- extensions, so the database owner can create them without superuser rights.
CREATE EXTENSION IF NOT EXISTS citext WITH SCHEMA commerce;   -- case-insensitive email uniqueness
CREATE EXTENSION IF NOT EXISTS pg_trgm WITH SCHEMA commerce;  -- catalog search (ADR-011)
