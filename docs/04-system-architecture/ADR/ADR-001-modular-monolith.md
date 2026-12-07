# ADR-001: Modular Monolith Backend

| Field | Value |
|---|---|
| ADR | ADR-001 |
| Version | 1.0 |
| Status | Selected — pending project owner review |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e` |

## Context

The platform serves one retailer with one inventory location, a small staff (BA-003), and an undecided technical maintenance arrangement (UBD-48). Order placement must reserve stock and create the order atomically (NFR-REL-001, OP-01), and modules must keep clear responsibilities (NFR-MNT-001).

## Decision

Build one Spring Boot application divided into the business modules of [Module Design](../MODULE_DESIGN.md), with boundaries verified by Spring Modulith and ArchUnit tests, one PostgreSQL database, and stateless horizontally scalable instances.

## Alternatives

- Microservices per FR-001 module: rejected; distributed transactions or sagas for OP-01, OP-03, OP-04, and OP-05, many deployables, and operational cost out of proportion to the business.
- Unstructured monolith: rejected; no protection of module boundaries, which NFR-MNT-001 and NFR-MNT-004 require.
- Serverless functions: rejected; transactional workflows and connection management to PostgreSQL become harder, cold starts affect TGT-04 (proposed).

## Rationale

Local transactions give the strongest integrity guarantees with the least code; module verification keeps the codebase extractable later; a single deployable fits the team.

## Consequences

- One backend artifact; a fault in one module can affect the process, mitigated by health checks and several instances.
- Modules cannot be scaled independently; acceptable at the hypothetical volumes of TGT-11.
- Discipline is enforced by tests rather than by network boundaries.

## Dependencies

Spring Modulith release compatible with the selected Spring Boot line (ADR-002).
