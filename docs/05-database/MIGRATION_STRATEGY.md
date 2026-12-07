# Migration Strategy

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | DB-004 |
| Title | Schema Migration and Initial Business Data Migration Strategy |
| Version | 1.0 |
| Status | Draft — Pending Technical Design Review |
| Phase | Technical System Design (Task 12) |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e`; NFR-MNT-005, NFR-MNT-006, NFR-DEP-005; FR-MIG-001 to FR-MIG-009; OP-12; SEL-03, SEL-05, SEL-39 |
| Related documents | [Database Design](DATABASE_DESIGN.md), [Data Dictionary](DATA_DICTIONARY.md), [Core Workflows WF-18](../06-workflows/CORE_WORKFLOWS.md#wf-18-initial-inventory-migration), [Infrastructure](../09-deployment/INFRASTRUCTURE.md) |
| Approval | Not approved. No migration file exists yet; Task 13 creates the first. |

## 2. Part A — Schema Migrations

### 2.1 Tooling and Location

- Flyway, managed by Spring Boot, with the PostgreSQL database module.
- Migrations live in `backend/src/main/resources/db/migration`.
- Production migrations run as a **separate one-off task** using the `commerce_owner` role before the new application version starts. The running application uses `commerce_app` and has Flyway validation only (`spring.flyway.enabled` false at runtime in production; validation in a start-up check).
- In local and test environments the application runs migrations at start-up for convenience.

### 2.2 Naming and Types

| Type | Name pattern | Use |
|---|---|---|
| Versioned | `V<yyyymmddhhmm>__<module>_<description>.sql` | Tables, columns, constraints, indexes, data corrections. Timestamp versions avoid number collisions between parallel branches |
| Repeatable | `R__<module>_<object>.sql` | Views for reporting (`reporting` reads), functions; re-applied when changed |
| Callbacks | `afterMigrate__grants.sql` | Re-apply grants to `commerce_app` and `commerce_report` after each run |

Rules:

1. A versioned migration is never edited after it is merged to `main`; a correction is a new migration. Flyway checksums enforce this.
2. One logical change per migration; module prefix in the name to show ownership.
3. Migrations contain SQL only; no Java-based migrations unless data transformation cannot be expressed in SQL.
4. Every migration is reviewed with the Data Dictionary change in the same pull request (NFR-MNT-005).
5. `outOfOrder` is disabled in production; a branch that falls behind is rebased and its migration renamed.

### 2.3 Seed and Reference Data

| Data | Where | Environments |
|---|---|---|
| Permission catalogue (Security Architecture Section 6.2) | Versioned migration | All |
| Approval policy rows for operation types, with `requires_approval` true where FR-001 mandates it (STOCK_ADJUSTMENT, ACCESS_GRANT, APPROVAL_POLICY_CHANGE, STAFF_MFA_RESET, IMPORT_APPLY) and null where the business decides (ALLOCATION_TRANSFER, UBD-61) | Versioned migration | All |
| Business setting keys with null values | Versioned migration | All |
| The inventory location row | Created by staff during setup, not by migration | — |
| Roles | Not seeded in production; the Business Owner and Administrator create them through the dashboard (proposals in Security Architecture Section 6.2) | — |
| Development sample catalog, staff, customers, orders | `scripts/` seed command using the application's services, with obviously fictitious names and `example.test` addresses | Local only |
| Test data | Built inside each test with builders; Testcontainers databases start empty | Test |

No production password, account, product, or stock record is created by a migration. The first staff account comes from the bootstrap command ([Security Architecture](../04-system-architecture/SECURITY_ARCHITECTURE.md) Section 3.6).

### 2.4 Backward-Compatible Deployment (Expand and Contract)

Because the migration task runs before the new version replaces the old one, the old version must keep working on the migrated schema.

| Change | Step 1 (release N) | Step 2 (release N+1 or later) |
|---|---|---|
| Add a column | Add nullable or with default; new code writes it | Add `NOT NULL` after backfill |
| Rename a column | Add the new column; write both; backfill | Switch reads; drop the old column |
| Drop a column | Stop reading and writing it | Drop it |
| Add a check value | Relax the check | Use the value |
| Remove a check value | Stop producing the value; migrate data | Tighten the check |
| Large index | `CREATE INDEX CONCURRENTLY` in its own non-transactional migration | — |

Locking statements on large tables are avoided during business hours; `lock_timeout` is set inside migrations so a blocked migration fails rather than blocking traffic.

### 2.5 Validation and Recovery

| Control | When |
|---|---|
| `flyway validate` and full migration from empty on PostgreSQL 18 (Testcontainers) | Every build (AC-DEP-002) |
| Migration from the previous release's schema with representative data | Before each release |
| Schema drift check: compare the migrated schema with the Data Dictionary generator's expected table and column list | Every build |
| Snapshot of the production database before a release with migrations | Every production release |
| Failure during migration | The migration task fails; the deployment stops; the old version keeps running on the unchanged or partly changed schema. PostgreSQL DDL is transactional, so a failed versioned migration rolls back unless it used non-transactional statements |
| Recovery | Forward fix with a new migration is the default. Restoring the pre-release snapshot is the last resort and requires the recovery authorization of NFR-REC-009 because it loses later transactions |

## 3. Part B — Initial Business Data Migration

### 3.1 Starting Point

The business keeps paper or manual records (SEL-03, FR-MIG-008). **No electronic catalog, stock, customer, or order history is assumed to exist.** Historical and customer data migration is a Could Have that waits for UBD-04 and UBD-29 (FR-MIG-009). Product import requirements are partly open (UBD-03), SKU standards are open (UBD-06), and initial allocation quantities are open (UBD-61).

### 3.2 Sequence

```mermaid
flowchart LR
    a["1. Agree SKU standard (UBD-06) and minimum product information (UBD-41)"] --> b["2. Prepare catalog: CSV template or manual entry"]
    b --> c["3. Import batch: validate rows, detect duplicates"]
    c --> d["4. Fix errors and re-validate"]
    d --> e["5. Approval by someone other than the importer"]
    e --> f["6. Apply: create categories, products, SKUs (unpublished)"]
    f --> g["7. Physical opening count of every SKU"]
    g --> h["8. Decide online allocation per SKU (UBD-61)"]
    h --> i["9. Opening stock batch approval"]
    i --> j["10. Apply: OPENING movements"]
    j --> k["11. Verification report reviewed by the Business Owner"]
    k --> l["12. Publish products"]
```

### 3.3 Catalog

| Step | Design | Requirement |
|---|---|---|
| Input | CSV template with one row per SKU: product key, category path, names and descriptions in Khmer and English, option values, SKU code, USD price; or manual entry in the dashboard | FR-MIG-001 |
| Validation | Required fields, Unicode and NFC, price format, option consistency, SKU code format once UBD-06 defines it; row errors listed without applying anything | FR-MIG-002, AC-MIG-001 |
| Duplicates | Same SKU code, or same product name in a category, flagged; staff decide merge or correction | FR-MIG-003 |
| Images | Uploaded through the product editor after import; not part of the CSV | FR-CAT-008 |
| Approval | IMPORT_APPLY approval by a person other than the importer | FR-MIG-006 |
| Result | Products created in Draft; nothing is published by the import | FR-CAT-006 |
| Re-import | The same file again creates nothing new (batch hash and SKU uniqueness) | AC-MIG-005 |

### 3.4 Opening Inventory and Online Allocation

| Step | Design | Requirement |
|---|---|---|
| Count | Staff count every SKU physically; enter counted quantity and, where paper records exist, the recorded quantity for comparison | FR-MIG-004 |
| Allocation | The business decides the quantity of each SKU placed in the online allocation; the rest stays as store stock outside the platform (SEL-04) | FR-MIG-005, UBD-61 |
| Approval | Opening stock batch approved by someone other than the person who recorded it | FR-MIG-006, AC-MIG-002 |
| Apply | One transaction per batch: balances set through OPENING movements; no other route can create opening stock | FR-INV-003 |
| Verification | Report: SKUs without stock, SKUs with differences between paper and count, totals by category, approver and time | FR-MIG-007, AC-MIG-004 |
| Suppliers | Supplier records are Release 2 (FR-SUP-006); receipts record their source as text | FR-SUP-003 |

No product, quantity, or supplier is invented for production. Development seed data is fictitious and never loaded into production.

## 4. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-06 | Initial migration strategy for Task 12. Not approved. |
