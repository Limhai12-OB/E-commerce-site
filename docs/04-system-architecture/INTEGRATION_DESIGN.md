# Integration Design

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | SA-004 |
| Title | Integration Design |
| Version | 1.1 |
| Status | Draft — Pending Technical Design Review |
| Phase | Technical System Design (Task 12) |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e`; NFR-REL-007 to NFR-REL-013, NFR-SEC-022, NFR-SEC-032, NFR-OBS-007; FR-NOT-001 to FR-NOT-013; FR-PAY-001 to FR-PAY-029; SRS-001 Section 29.3 |
| Related documents | [Architecture](ARCHITECTURE.md), [Module Design](MODULE_DESIGN.md), [ADR-007](ADR/ADR-007-database-backed-async.md), [ADR-013](ADR/ADR-013-payment-boundary.md) |
| Approval | Not approved. No external provider is selected by this document. |

## 2. Integration Inventory

| Integration | Direction | Release 1 status | Selected technical approach | Blocking decision |
|---|---|---|---|---|
| Object storage | Outbound | Built (AWS-01) | `S3MediaStorage` through the `MediaStorage` port; file system adapter locally | None |
| In-app notifications | Internal | Selected | Database rows written by event listeners | None |
| External notifications (messages to customers and verification codes) | Outbound | Email built (AWS-01); guest channel conditional | `EmailSender` port; `SmtpEmailSender` for Amazon SES SMTP (owner approval 2026-12-08) | UBD-25 for guests and contact verification |
| Payment provider | Both (requests, callbacks) | Deferred | `PaymentProvider` port only | UBD-10, UBD-11, UBD-57 |
| Exchange rate source | Inbound data | Deferred | `ExchangeRateSource` port only | UBD-07, UBD-08, UBD-09 |
| Delivery providers | Outbound | Not in Release 1 | Manual assignment (FR-DLV-003); provider integration FR-DLV-013 is Release 2 | UBD-12 |
| Monitoring and alerting | Outbound | Selected | CloudWatch logs and metrics, alarms to the operators' channel | UBD-48 for who responds |

## 3. Processing Styles

| Style | Used when | Not used when |
|---|---|---|
| Synchronous inside the request | The user needs the result now and the work is local: placement, dispatch, collection | The work calls an external provider or may be slow |
| Recorded event, processed after commit | A side effect must happen eventually and must not undo the business change: notifications, alerts | The side effect is part of the invariant (stock, order state) |
| Scheduled database job | Time-based work: expired sessions, idempotency purge, notification retries under policy, ledger reconciliation | Work triggered by a single request |
| Synchronous outbound call with timeout | Verification code delivery where the user waits; later payment initiation | Bulk sending |

### 3.1 Transactional Outbox

**Selected:** Spring Modulith's JDBC event publication registry ([ADR-007](ADR/ADR-007-database-backed-async.md)). When a module publishes an event inside a business transaction, a row in `event_publication` is written in the same transaction for each after-commit listener. After commit, the listener runs; on success the row is marked complete. If the application stops or the listener fails, the row stays incomplete and is resubmitted at start-up and by a scheduled job. Therefore:

- An order is never committed without its pending notification work (no lost events).
- A notification failure never rolls back the order (FR-NOT-012, NFR-REL-011).
- Listeners must be idempotent because an event can be delivered more than once (Section 4).

A message broker is not needed: all producers and consumers are in one application and the expected volume is small (TGT-11 hypothetical profiles). A broker is reconsidered only if a module is extracted into its own service.

### 3.2 Job Execution with Several Instances

Jobs claim work with `SELECT … FOR UPDATE SKIP LOCKED LIMIT n` in short transactions, so two backend instances never process the same row and need no coordination service. Singleton jobs (ledger reconciliation, chain verification) take a PostgreSQL advisory lock and skip the run if another instance holds it.

| Job | Schedule | Work | Requirement |
|---|---|---|---|
| Event publication resubmission | Every minute | Retry incomplete publications older than a threshold | NFR-REL-011 |
| Notification dispatch | Continuous polling, every few seconds | Send PENDING external notifications; record outcome | FR-NOT-008, FR-NOT-013 |
| Notification retry | Every minute | Retry FAILED notifications only when an approved retry policy is configured | FR-NOT-013, NFR-REL-008 |
| Session cleanup | Every 10 minutes | Delete expired sessions | NFR-SEC-010 |
| Idempotency purge | Hourly | Delete expired idempotency records | NFR-REL-002 |
| Unpaid reservation expiry | Every minute | Expire unpaid online orders past their deadline (Conditional, FR-INV-019; inactive until online payment exists) | FR-PAY-009 |
| Ledger reconciliation | Daily, and on demand | Compare balances with the sum of movements; raise an alert on difference | FR-INV-004, NFR-INT-007 |
| Audit chain verification | Daily | Recompute hashes; alert on a break | NFR-OBS-010 |
| Orphaned media cleanup | Daily | Delete stored objects without a database row after a grace period | NFR-RES-004 |

There is no job that cancels or expires pickup orders, cash-on-delivery orders, or pay-at-pickup orders (FR-PUP-010, FR-INV-020).

## 4. Reliability Rules

| Rule | Design | Requirement |
|---|---|---|
| Timeouts | Connect 2 s, read 10 s for synchronous outbound calls (TGT-33, proposed); the customer is told the status within 30 s | NFR-REL-007 |
| Retries | Only for idempotent operations, with exponential backoff and jitter, and a maximum count; never for an operation whose outcome is unknown unless the provider supports an idempotency key | NFR-REL-008 |
| Duplicate events | Notifications use `dedup_key` = event identifier plus channel with a unique constraint; inventory and order effects are protected by state checks and unique movement keys | FR-NOT-011, NFR-REL-009 |
| Out-of-order events | Listeners act on the current state read from the database, not on the event payload alone | NFR-REL-009 |
| Failure isolation | Each external integration has its own adapter, timeout, and failure category; an unavailable provider degrades only its feature | NFR-REL-012, NFR-AVL-004 |
| Validation of external data | Provider responses validated against expected schema and amounts before use | NFR-REL-013 |
| Visibility | Each integration exposes success and failure counters, latency, and a health indicator; persistent failure raises an alert | NFR-OBS-007 |

## 5. Object Storage

| Aspect | Design |
|---|---|
| Port | `MediaStorage`: `put(key, bytes, contentType)`, `read(key)`, `exists(key)`, `delete(key)`, `keysOlderThan(instant)` (orphan clean-up) |
| Production adapter (AWS-01) | `S3MediaStorage`: AWS SDK for Java 2.x S3 client with the URL-connection HTTP client (Netty and Apache clients excluded), standard retry strategy (`APP_S3_MAX_ATTEMPTS`, default 3), connect/attempt/call timeouts. Credentials from the default provider chain: on EC2 the instance profile through IMDSv2 (metadata hop limit 2 for containers); no access keys in configuration |
| Bucket | Private; Block Public Access on; SSE-S3 (SSE-KMS optional); versioning on (TGT-27, proposed) with a lifecycle rule for non-current versions; bucket policy denies non-TLS requests (`infrastructure/aws/iam/`) |
| Object keys | Server-generated: `<APP_S3_KEY_PREFIX>products/<product-id>/<media-id>.<jpg, png or webp>` (prefix default empty, production `media/`). Client file names are never used. The IAM role may only Put/Get/Delete under `<bucket>/media/products/*` and list that prefix |
| Errors | Missing key → 404 to the caller; every other store failure (wrong bucket, denied, timeout, unreachable) → 503 `STORAGE_UNAVAILABLE` with `Retry-After: 30` and a warning log naming operation, status and error code (no credentials) |
| Local adapter | File system directory outside the repository (development and most tests). S3 adapter tests run against the S3Mock emulator container (`S3MediaIT`); never against AWS |
| Consistency | Object stored first, then the database row. If the transaction does not commit, the object is deleted after completion; if that delete also fails, the object is an orphan for the clean-up job. Deletion of an object happens only after the database commit. The orphan clean-up job lists only `<prefix>products/` and deletes keys that match the generated pattern, are older than `orphan-grace` (24 h) and have no database row |
| Serving | The storefront image optimizer reads originals through `GET /api/v1/internal/media/*/original` on the private network; the edge (Nginx template in AWS-01, ALB in Profile B) answers 404 for `/api/v1/internal/`. Only published products are served; EXIF metadata is not stripped (SR-06). No public bucket and no pre-signed URLs |
| Selection | `APP_STORAGE_MODE=s3` (required in production; empty, `filesystem` and emulator settings are refused at start-up) |

## 6. Notification Delivery

```mermaid
sequenceDiagram
    participant ORD as ordering
    participant DB as PostgreSQL
    participant NL as notification listener
    participant ND as notification dispatcher
    participant EXT as External channel adapter
    ORD->>DB: commit order and event_publication row
    DB-->>NL: after commit, event delivered
    NL->>DB: insert notification rows (in-app, external) with dedup_key
    NL->>DB: mark publication complete
    ND->>DB: claim PENDING rows (SKIP LOCKED)
    ND->>EXT: send with timeout
    alt sent
        EXT-->>ND: accepted
        ND->>DB: state SENT
    else failed
        EXT-->>ND: error or timeout
        ND->>DB: state FAILED with category; visible to staff
    end
```

- Content is rendered from templates per locale (`km`, `en`) using the order's stored language (FR-NOT-009).
- Payloads contain the data needed for the template and no secrets; pickup codes are not sent in messages.
- Verification codes take a separate synchronous path: `VerificationCodeSender` sends immediately after the challenge commits and does not store the code.
- External email (AWS-01): the owner approved Amazon SES on 2026-12-08. `SmtpEmailSender` sends over SMTP with required STARTTLS (port 587) or implicit TLS (465), authenticated with SES SMTP credentials, UTF-8, with a sender display name. It is selected by `APP_MAIL_TRANSPORT=smtp`; `disabled` turns the email channel off deliberately, and production refuses any other value. Failures map to the outbox categories: rejected recipient or invalid message permanent; authentication or connection failure temporary (retried). Bounce and complaint processing is not built (AWS01-05); SES's account suppression list applies.
- Guests still receive nothing externally (no channel for a phone number) and contact verification is not built: UBD-25 remains open for these.
- Development uses a capture adapter (for example a local mail catcher) in the `local` profile only.

## 7. Payment Provider Boundary (Deferred)

Only the port and the rules below are designed; no provider, instrument, or currency is selected ([ADR-013](ADR/ADR-013-payment-boundary.md)).

| Rule | Design |
|---|---|
| Port | `PaymentProvider.initiate(orderRef, amount, currency, idempotencyKey)`, `verifyCallback(request)`, `queryStatus(providerRef)` |
| Verification | A payment is Paid only after server-side verification of amount and currency against the order (FR-PAY-003, FR-PAY-004), never from a browser redirect alone |
| Callbacks | Signature verified; processed idempotently by provider event identifier; out-of-order callbacks resolved by querying status (NFR-REL-009) |
| Late payment | A payment confirmed after the order expired does not reserve stock again; it becomes a payment exception for staff (FR-INV-023, AC-INV-018, UBD-57) |
| Reservation period | The 15-minute unpaid online reservation (FR-PAY-009) is conditional and applies only to online payment, never to accepted cash-on-delivery or pay-at-pickup orders (FR-INV-020, AC-INV-016) |
| Test adapters | A payment simulator exists only in the `test` profile and in isolated test environments (AC-DEP-007); the production profile refuses to start if it is present |
| Production without a provider | Online payment is not offered. Checkout offers only payment methods the business has approved and configured (FR-CHK-012); if none is configured, placement is refused with `POLICY_NOT_CONFIGURED` |

## 8. Exchange Rate Boundary (Deferred)

`ExchangeRateSource` and an `exchange_rate` table are designed as candidates only (ERD Section 12). KHR prices are not shown until UBD-07, UBD-08, UBD-09, and UBD-54 are decided (FR-LOC-007, NFR-LOC-009). All prices and order amounts are USD in Release 1 data; no conversion or rounding rule is assumed.

## 9. Delivery Parties

Release 1 has no delivery provider integration. Delivery parties are records (`delivery_party`) that staff assign manually; outcomes are recorded by staff (FR-DLV-003 to FR-DLV-008). A future provider adapter would sit behind a `DeliveryProvider` port and translate provider events into the same fulfillment transitions, using the same idempotency and state guards.

## 10. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-06 | Initial integration design for Task 12. Not approved. |
| 1.1 | 2026-12-08 | AWS-01: object storage as built (`S3MediaStorage`, keys, errors, consistency, serving) and email over Amazon SES SMTP (owner approval). Not approved. |
