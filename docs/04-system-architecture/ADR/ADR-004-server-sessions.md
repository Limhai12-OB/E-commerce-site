# ADR-004: Server-Managed Sessions with Same-Origin Cookies

| Field | Value |
|---|---|
| ADR | ADR-004 |
| Version | 1.0 |
| Status | Selected — pending project owner review |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e` |

## Context

NFR-SEC-009 to NFR-SEC-012 require protected session identifiers, idle and absolute expiry, and immediate revocation. Long-lived secrets must not be stored in browser storage. The applications are served on the same host as their API (ARCHITECTURE Section 7).

## Decision

Use Spring Security with Spring Session JDBC: opaque session identifiers in `__Host-` prefixed, HttpOnly, Secure, SameSite=Lax cookies, one per audience; sessions stored in PostgreSQL; CSRF protection with a cookie-to-header token; no CORS.

## Alternatives

- JWT access and refresh tokens in the browser: rejected; revocation and storage risks.
- Tokens in HttpOnly cookies: rejected; no benefit over sessions for same-origin applications.
- Sessions in Redis: deferred; PostgreSQL is sufficient at expected volume and avoids another service (NFR-RES-002).

## Rationale

Simplest model that meets revocation and expiry requirements; works across instances without sticky sessions.

## Consequences

- Every authenticated request reads the session table; indexed and small, acceptable at expected volume.
- Next.js server components must forward the cookie for authenticated server-side rendering.

## Dependencies

Same-origin routing at the load balancer and in local development proxies.
