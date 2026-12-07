# Architecture Decision Records

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | SA-005 |
| Title | Architecture Decision Record Index |
| Version | 1.0 |
| Status | Draft — Pending Technical Design Review |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e` |
| Approval | Not approved. Each record carries its own decision status. |

## 2. Records

| ADR | Title | Status |
|---|---|---|
| [ADR-001](ADR-001-modular-monolith.md) | Modular Monolith Backend | Selected |
| [ADR-002](ADR-002-backend-stack.md) | Backend Stack and Versions | Selected |
| [ADR-003](ADR-003-frontend-monorepo.md) | Frontend Workspace with Two Next.js Applications | Selected |
| [ADR-004](ADR-004-server-sessions.md) | Server-Managed Sessions with Same-Origin Cookies | Selected |
| [ADR-005](ADR-005-identifiers-and-references.md) | Identifiers, Public References, and Data Types | Selected |
| [ADR-006](ADR-006-inventory-concurrency.md) | Inventory Concurrency and Ledger | Selected |
| [ADR-007](ADR-007-database-backed-async.md) | Database-Backed Asynchronous Processing; No Broker or Redis | Selected |
| [ADR-008](ADR-008-api-conventions.md) | REST API Conventions and RFC 9457 Problem Details | Selected |
| [ADR-009](ADR-009-pickup-code-storage.md) | Pickup Code Storage: Encryption plus Keyed Hash | Selected |
| [ADR-010](ADR-010-aws-hosting.md) | AWS Hosting Topology | Proposed |
| [ADR-011](ADR-011-postgresql-search.md) | Product Search in PostgreSQL | Selected |
| [ADR-012](ADR-012-approval-enforcement.md) | Independent Approval Enforcement | Selected |
| [ADR-013](ADR-013-payment-boundary.md) | Deferred Payment and Currency Boundary | Deferred |

Statuses follow [Architecture](../ARCHITECTURE.md) Section 1.1. A record is changed by adding a new record that supersedes it, not by editing the decision.
