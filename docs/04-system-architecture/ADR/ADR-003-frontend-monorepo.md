# ADR-003: Frontend Workspace with Two Next.js Applications

| Field | Value |
|---|---|
| ADR | ADR-003 |
| Version | 1.0 |
| Status | Selected — pending project owner review |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e` |

## Context

PD-003 separates the customer storefront (Khmer default, mobile first) from the English Administration Dashboard (desktop first, responsive). PD-005 defines one design system of 104 tokens and 42 components. Authentication boundaries must be separate (SECURITY_ARCHITECTURE Section 3.2).

## Decision

Create a pnpm workspace under `frontend/` with `apps/storefront` and `apps/admin` (Next.js 16, App Router) and shared packages `tokens`, `ui`, `api-client`, `validation`, and `config`. Deploy the two applications separately on separate hosts.

## Alternatives

- One Next.js application with route groups: rejected; staff code and routes on the public host, one cookie scope, and coupled releases.
- Two applications without shared packages: rejected; duplicated tokens and components drift from PD-005.
- Turborepo or Nx: not needed initially; pnpm workspace scripts suffice. Reconsider if build times grow.

## Rationale

Separate hosts give separate cookies and attack surfaces; shared packages keep one design system; developers run only the application they work on.

## Consequences

- Two builds and two container images.
- Shared packages need versioning discipline inside the workspace (workspace protocol, no publishing).

## Dependencies

Node.js 24 LTS, pnpm 10, Next.js 16, React 19.2 (ARCHITECTURE Section 12.2).
