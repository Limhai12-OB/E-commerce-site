# ADR-007: Database-Backed Asynchronous Processing; No Broker or Redis

| Field | Value |
|---|---|
| ADR | ADR-007 |
| Version | 1.0 |
| Status | Selected — pending project owner review |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e` |

## Context

Notifications and alerts must happen after business changes without reversing them (FR-NOT-012, NFR-REL-011). The system must work without optional components (NFR-RES-002) and fit a 16 GB development machine (TGT-28).

## Decision

Use Spring Modulith's JDBC event publication registry as a transactional outbox, scheduled jobs that claim work with `FOR UPDATE SKIP LOCKED`, and PostgreSQL advisory locks for singleton jobs. Do not use a message broker or Redis in Release 1.

## Alternatives

- RabbitMQ, Kafka, or Amazon SQS: rejected for Release 1; another service to run, monitor, and pay for, with no consumer outside the application.
- Redis for sessions, cache, and rate limits: deferred until measurement shows a need.
- In-memory asynchronous events: rejected; events lost on restart.

## Rationale

At-least-once delivery with transactional consistency and no extra infrastructure.

## Consequences

- Database load from polling; bounded by small batches and intervals.
- Listeners must be idempotent.

## Dependencies

Spring Modulith (ADR-002).
