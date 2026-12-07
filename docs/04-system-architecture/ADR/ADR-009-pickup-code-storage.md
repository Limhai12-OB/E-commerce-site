# ADR-009: Pickup Code Storage: Encryption plus Keyed Hash

| Field | Value |
|---|---|
| ADR | ADR-009 |
| Version | 1.0 |
| Status | Selected — pending project owner review |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e` |

## Context

Pickup codes must resist guessing (TGT-20, proposed), be single use, and be shown again to the customer when they reopen the order (PD-004). A one-way hash cannot be shown again.

## Decision

Store each code twice: AES-256-GCM ciphertext under an application data key (with key version) for redisplay to the owner, and an HMAC-SHA-256 under a separate lookup key for verification and uniqueness. Keys are held in the secret store, not in the database.

## Alternatives

- Plain text: rejected; database readers could collect codes.
- Hash only: rejected; cannot redisplay.
- Regenerate a new code on each view: rejected; confuses customers who already noted a code and invalidates codes sent earlier.

## Rationale

Meets redisplay and verification needs while a database leak alone reveals no code.

## Consequences

- Key management and rotation are needed; key versions allow re-encryption.

## Dependencies

Secret management (SECURITY_ARCHITECTURE Section 9).
