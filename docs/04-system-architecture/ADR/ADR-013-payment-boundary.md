# ADR-013: Deferred Payment and Currency Boundary

| Field | Value |
|---|---|
| ADR | ADR-013 |
| Version | 1.0 |
| Status | Deferred — pending project owner review |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e` |

## Context

Payment gateway, instruments, exchange rate source, rounding, settlement currency, refund mechanism, tax, and invoicing are undecided (UBD-07 to UBD-11, UBD-21 to UBD-23, UBD-46, UBD-57, UBD-59). The brief forbids selecting them and forbids fake payment success in production.

## Decision

Release 1 stores a payment state per order (`order_payment`) with USD amounts, defines ports `PaymentProvider` and `ExchangeRateSource`, and builds no provider integration. Payment simulators exist only in test profiles. Checkout offers only payment methods the business has approved and configured; without one, placement is refused.

## Alternatives

- Building against a guessed provider: rejected; rework and possible commitment without approval.
- Simulated success in production until a provider is chosen: rejected by the brief and by NFR-INT-015.

## Rationale

Keeps the core commerce flow buildable and testable while financial decisions remain open.

## Consequences

- Commercial launch is blocked until the financial decisions are made and Milestone 6 is complete.
- Data model for payments, refunds, and rates is a candidate design only (ERD Section 12).

## Dependencies

SRS-001 Section 29.3 decisions.
