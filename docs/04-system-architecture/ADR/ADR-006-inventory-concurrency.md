# ADR-006: Inventory Concurrency and Ledger

| Field | Value |
|---|---|
| ADR | ADR-006 |
| Version | 1.0 |
| Status | Selected — pending project owner review |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e` |

## Context

Stock must never be oversold, reservations must end once, and deductions must happen once (NFR-INT-001 to NFR-INT-007, AC-INV-002, AC-DLV-003, AC-PUP-004).

## Decision

PostgreSQL is the only source of truth. Reservation uses atomic conditional updates (`UPDATE … SET reserved = reserved + q WHERE sellable - reserved >= q AND NOT on_sales_hold`) per SKU in ascending SKU order within the placement transaction; adjustments, transfers, and counts lock the balance row with `SELECT … FOR UPDATE`; state transitions lock the order row first. Every balance change writes one append-only movement row in the same transaction, with a unique key per source event. Isolation level READ COMMITTED.

## Alternatives

- Optimistic locking with retries for reservations: rejected; high retry rates on popular SKUs under WP-C contention.
- SERIALIZABLE isolation everywhere: rejected; frequent serialization failures and retries without extra benefit over targeted locks.
- Redis counters for stock: rejected; a second source of truth that can diverge (the brief forbids depending on Redis for correctness).
- Storing available quantity: rejected; derived value that could disagree with sellable and reserved.

## Rationale

Conditional updates hold the row lock only for the statement and the transaction, give exact results, and make overselling impossible by construction; deterministic lock order prevents most deadlocks.

## Consequences

- Hot SKUs serialize on one row; acceptable for the expected volume and measured by AC-INV-002 and TGT-04 (proposed).
- Deadlocks remain possible in rare paths; handled by a bounded retry of idempotent operations.

## Dependencies

DATABASE_DESIGN Section 9; CORE_WORKFLOWS WF-07, WF-08.
