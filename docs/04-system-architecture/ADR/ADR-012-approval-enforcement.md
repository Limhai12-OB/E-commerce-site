# ADR-012: Independent Approval Enforcement

| Field | Value |
|---|---|
| ADR | ADR-012 |
| Version | 1.0 |
| Status | Selected — pending project owner review |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e` |

## Context

FR-STA-007 requires that a requester never approves and an approver never executes, whatever roles they hold, with no emergency bypass; FR-STA-008 allows a Business Owner oversight arrangement whose scope awaits BA-A02. Refunds need three different people (PG-REF).

## Decision

One `approval` module records request, decision, and execution with the person identifiers; the service compares identifiers, and database CHECK constraints repeat the rules. A per-policy flag requires the executor to differ from the requester. The proposal is stored immutably with its hash and executed by the owning module's executor exactly once. The oversight arrangement is a separate record, off by default, flagged on every use.

## Alternatives

- Role-based separation only (different roles for approve and execute): rejected; one person may hold several roles (SEL-02).
- Frontend enforcement: rejected; NFR-SEC-014.

## Rationale

Separation holds even if a role is misconfigured or code has a defect.

## Consequences

- Very small staffing may leave some operations without an eligible approver until BA-A02 and UBD-43 are decided.

## Dependencies

BA-A01 (priority amendment), BA-A02 (oversight scope).
