# Backend Business Policy Reconciliation

## Document Control

| Field | Value |
|---|---|
| Document ID | DEV-BPR |
| Version | 1.0 |
| Status | Draft — Pending Project Owner Review |
| Date | 2026-12-08 |
| Created in | Task 20A |
| Purpose | Separates project-owner decisions from business-analysis selections and agent or design defaults, for every open decision, with the backend behaviour and release impact. No decision is made here |
| Related | [TASK_20A_BACKEND_ACCEPTANCE_REPORT.md](TASK_20A_BACKEND_ACCEPTANCE_REPORT.md) Section 7, [BACKEND_ROLE_PERMISSION_MATRIX.md](BACKEND_ROLE_PERMISSION_MATRIX.md), [PROJECT_STATUS.md](../PROJECT_STATUS.md) Section 8 |

## 0. How to read this

**Sources.** I read these:

- BUSINESS_RULES.md Section 38 (BA-005; the register of record is BA-002 Section 31).
- SRS.md Section 30 (BA-A01 to BA-A07).
- PROJECT_STATUS.md v1.7 (corrected in v1.8 where Section 5 says so).
- MILESTONE_01_ACCEPTANCE_REPORT.md.
- The TASK_15A to TASK_19A reports.
- DEVELOPMENT_PLAN.md v1.5.
- SECURITY_ARCHITECTURE.md Sections 15 to 15E.
- The owner-decision memory notes.

I checked the backend code where noted.

**Status vocabulary.**

| Status | Meaning |
|---|---|
| **Owner-approved** | The project owner answered an explicit question on 2026-12-08. Evidence is a memory note, cited as "owner answer recorded 2026-12-08, Task NN", plus the report section that applies it. These are project-owner decisions. The register still makes the Business Owner (STK-01) the formal approver, so every one of them still needs formal Business Owner approval (AC-LCH-001). |
| **Selected (BA)** | Selected by the project owner in the business-analysis baseline (SEL-xx) and pending formal approval. It was not re-asked in a Task 15A to 19A dialog. The backend follows the selection. |
| **Agent/design default — not approved** | A value or behaviour chosen by the implementing agent or carried from the Task 12 design without an owner answer. |
| **Open** | No decision. The backend refuses the operation, or leaves the value unset. |
| **N/A backend** | No backend behaviour depends on it. |

**Release impact.**

| Impact | Meaning |
|---|---|
| **Launch blocker** | The register, PROJECT_STATUS Section 10, or the behaviour itself prevents commercial launch. |
| **Limits a feature** | Launch is possible with the feature unavailable or reduced. |
| **None** | No release impact. |

## 1. Focus Topics

| Topic | Decision ids | Status | Evidence | What the backend does now | Release impact |
|---|---|---|---|---|---|
| Return period | UBD-20 | **Owner-approved mechanism; value Open.** No default; returns are refused until the value is set; the period counts from completion | Owner answer recorded 2026-12-08, Task 19A; TASK_19A §4, §12.1; PS §20.3 | Setting `returns.period_days` is NULL. Return requests get 409 `RETURN_PERIOD_NOT_CONFIGURED` until it is set, and 409 `RETURN_PERIOD_ENDED` after the period. Verified in code: `aftersales/internal/ReturnPeriod.java:59-70`, `ReturnService.java:197` | **Launch blocker** (register). Returns are impossible until the owner sets the number of days, with legal advice (UBD-29) |
| Stock adjustment approval authority | UBD-45 | **Agent/design default — not approved** | TASK_15A §7 ("Not asked; design default"); PS §16.3; memory note milestone2 ("not separately asked") | Policy `STOCK_ADJUSTMENT` requires independent approval. `ADJUSTMENT_APPROVE` is on the Business Owner reference role and `ADJUSTMENT_EXECUTE` on the Inventory Manager role. The requester, approver and executor must be different people | **Launch blocker** (register). The design is coherent, but the approver is not confirmed. With fewer than 3 people it interacts with UBD-43 and BA-A02 |
| Guest checkout verification | UBD-16 (Selected), UBD-25 (Open channel) | UBD-16 **Selected (BA)**; UBD-25 **Open** | PS §10 item 5; TASK_16A §7.3; TASK_17A §14 (7.4) | Guests can place orders (cart cookie). No contact verification exists and no guest message is sent. Customer recovery answers 503 `CHANNEL_NOT_CONFIGURED` in production | **Launch blocker** (PS §10 item 5) |
| Guest order tracking | UBD-25, UBD-16; FR-ACC-009, FR-ACC-010, EP-GST | **Open** (blocked) | TASK_16A §14; TASK_17A §14; F-16A-06 | No EP-GST endpoint exists; verified in code (no guest route in `SecurityConfiguration.java:91-106`). Guests see the reference only on the confirmation page. Guest after-sales (EP-GST-04, EP-GST-05) is not built | **Limits a feature.** It becomes a launch blocker if guest checkout stays enabled without any order access, through UBD-25 |
| Guest pickup eligibility | UBD-25 (interim) | **Owner-approved (interim)** | Owner answer recorded 2026-12-08, Task 17A; TASK_17A §13; PS §18.3 | Checkout offers pickup only to signed-in customers. Guests get `SIGN_IN_REQUIRED` or 422 `PICKUP_REQUIRES_SIGN_IN`. Verified in code: `ordering/internal/CheckoutService.java:435,492` | **Limits a feature** (guests get delivery only) |
| Pickup code regeneration | none (17A §13 "still open") | **Open** | TASK_17A §9, §13, §18 | No regeneration or expiry exists. A code is invalidated only by cancellation. A customer who loses account access cannot obtain the code. Verified: no endpoint (`grep regenerat` finds only staff recovery codes) | **Limits a feature.** The operational workaround is cancellation |
| Failed delivery retry limits | UBD-19 remainder; FR-DLV-009 (Conditional) | **Open** | Owner answer recorded 2026-12-08, Task 17A, leaves this open; TASK_17A §8, §13 | Rescheduling is unlimited. Failure reasons are free text (no approved codes) | **Launch blocker** as part of UBD-19 in the register. Functionally it limits a feature |
| Failed delivery recovery | UBD-19 (SEL-19 part), FR-DLV-010 | **Selected (BA)** for review, reschedule or cancel and inspection; cash and financial consequences **Open** | TASK_18A §7, §8; BUSINESS_RULES 38.2 (UBD-19) | Cancelling a FAILED delivery keeps stock consumed (AWAITING_GOODS_RETURN). Goods come back in one or more receipts to `returned_pending` and are restored only by inspection. There is no path to close a package that never comes back, except a stock adjustment | **Launch blocker** (UBD-19 remainder: cash handover, refused cash-on-delivery) |
| Uncollected pickups | UBD-18 (Selected), BA-A04 | UBD-18 **Selected (BA)**; BA-A04 **Owner-approved** | Owner answer recorded 2026-12-08, Task 17A; TASK_17A §9; TASK_18A §7 | The first staff reminder sets UNCOLLECTED. There is no deadline and no automatic release. Staff may record a KEEP_WAITING review, or cancel with source UNCOLLECTED_PICKUP, which releases the reservations. The optional waiting level (FR-PUP-009) exists as a setting (`pickup.waiting_level_hours`) but is not editable and nothing reads it (F-20A-15) | **None.** Optional waiting level: limits a feature |
| Offline payment recording | UBD-19 (minimal), FR-PAY-011 | **Owner-approved (minimal)**; cash handover (FR-PAY-012) and reconciliation **Open** | Owner answer recorded 2026-12-08, Task 17A; TASK_17A §13; PS §18.3 | The full amount is recorded once (AWAITING_PAYMENT → PAID). There are no partial amounts and no handover. `PAYMENT_RECORD` is held by Order Manager. Delivered and collected both require PAID. Since Task 20A (owner decision of 2026-12-08) `PAYMENT_RECORD` is assignable through the approved role workflow | Minimal record: **None**. Handover and reconciliation: **Launch blocker** (UBD-19, UBD-46) |
| Paid-order cancellation | UBD-21, UBD-44 | **Owner-approved interim**: refuse until refunds exist | Owner answer recorded 2026-12-08, Task 18A; TASK_18A §13 | 409 `PAYMENT_RECORDED_REFUND_REQUIRED`. Unpaid orders cancel normally and the payment becomes NOT_REQUIRED. Verified: `ordering/internal/OrderLifecycleService.java:93`, `aftersales/internal/CancellationService.java:388` | **Limits a feature** (paid problems are handled outside the system) |
| Financial resolution of returns | UBD-21, UBD-44, UBD-59 | **Open** (deferred) | TASK_18A §9, §18; TASK_19A §6.4 | Returns change stock only. The payment stays PAID. There is no refund or credit, and reports show no refund or net figures | **Launch blocker** per PS §10 item 2 (financial decisions). Limits a feature if the owner accepts manual refunds outside the platform |
| Low-stock thresholds | FR-INV-006 (no UBD) | **Approved requirement**: per-SKU level set by the business, no default. Monitor interval: **Agent/design default** | TASK_15A §2; TASK_19A §11, §19 | `lowStockLevel` per SKU is nullable, and a SKU without a level is never flagged. The monitor runs every 15 minutes (engineering value) | **None.** Staff must enter levels |
| Reference role permissions | UBD-27, UBD-43, UBD-47; BA-003 proposed roles | **Mixed.** Five grants are Owner-approved: `SALES_HOLD_MANAGE`→Inventory Manager; `PAYMENT_RECORD`→Order Manager; `RETURN_DECIDE`→Order Manager; `REPORT_SALES`→Business Owner and Accountant; `REPORT_EXPORT`→Business Owner. Everything else in the matrix is **Agent/design default (BA-003 proposed)** | Memory notes milestone2, 17A, 18A, 19A; TASK_19A §14.2 | Matrix as in TASK_19A §14.2. The Business Owner and Administrator have no order permission (F-16A-05). Seven permissions are on no role (F-19A-02). `ADJUSTMENT_APPROVE`→Business Owner is a design default (UBD-45) | **Launch blocker** (UBD-27, UBD-43, UBD-47 in the register) |
| Product review deferral | UBD-38, UBD-62; FR-CAT-012 | **Owner-approved deferral**; review policy **Open** | Owner answer recorded 2026-12-08, Task 18A; TASK_18A §13; TASK_19A §12.5 | No table, endpoint or permission exists. Verified: no review controller; `SecurityBoundaryIT` uses `/api/v1/store/reviews` as an unruled path | **None** (Release 2) |
| Full support conversation deferral | UBD-26 (Selected); FR-SPT-001 to FR-SPT-003 | **Owner-approved scope**: approved contact form only | Owner answer recorded 2026-12-08, Task 18A; TASK_18A §13 | Public contact form (throttled, idempotent) and staff inquiry handling with notes and reply records. There is no customer thread, attachment, priority, escalation or SLA. Inquiry acknowledgement goes to signed-in senders only | **None** |
| Reporting timezone | (no UBD) | **Owner-approved** | Owner answer recorded 2026-12-08, Task 19A; TASK_19A §4, §7 | `APP_REPORTING_ZONE` defaults to `Asia/Phnom_Penh`; storage is UTC. Three other places hard-code the same zone: `GoodsReceiptService.java:47` (receipt year), `CartJobs.java:20`, `InventoryJobs.java:25` | **None.** If the zone is ever changed, the hard-coded uses diverge (F-20A-09) |
| Data retention | UBD-29 | **Open** (except cart retention, UBD-58, Owner-approved) | PS §14.6, §19.4; M1 report §12; TASK_18A §3 | No retention or purge exists for audit, orders, customers, inquiries or notifications. `customer_inquiry` keeps DELETE for a future purge. Only purely technical data is purged: carts after 30 days (approved), idempotency records, throttle counters, expired challenges, orphan media | **Launch blocker** (register; legal advice) |
| Operational configuration limits | TGT-xx; engineering values | **Agent/design default — not approved** (F-15A-01) | TASK_15A §10; TASK_16A §7.3; TASK_17A §13; TASK_18A §13; TASK_19A §19; PS §7 | Image: 10 MB, 10,000 px, 40 MP. Product: 5 options with 100 values, 20 categories, 50 characteristics. 200 receipt lines. Cart: 999 units per line, 100 lines, 20 addresses. Rate limits: 20 placements and 300 cart changes per 10 minutes. Lock timeout 5 s. Pickup: 5 codes per order, 10 per staff member in 10 minutes, 10-minute token. Contact form: 10 per hour. Returns: 100 lines, 9999 quantity. Reports: 15 s timeout, 366 days, 50,000 export rows. Notifications: 3 attempts, 5 resends. Low-stock check every 15 minutes. Session limits TGT-15 to TGT-17 | **Limits a feature** (needs confirmation before launch). PS §7 still lists older values (50 lines per order, 99 units per line), which are inconsistent with the code (F-20A-06) |

## 2. Unresolved Business Decisions UBD-01 to UBD-63

Abbreviations:

| Abbreviation | Meaning |
|---|---|
| OA | Owner-approved (evidence given) |
| Sel | Selected (BA), pending formal approval |
| Def | Agent/design default — not approved |
| Open | No decision |
| N/A | Not applicable to backend |
| LB | Launch blocker |
| LF | Limits a feature |
| — | None |

| UBD | Topic | Current status | Evidence | Backend now | Release impact |
|---|---|---|---|---|---|
| 01 | Store/online inventory synchronization | Sel (SEL-04) | BR 38.2 | One location; online allocation; transfers between the untracked store and online | — (formal approval only) |
| 02 | Existing systems | Sel (SEL-03) | BR 38.2 | No integration | N/A |
| 03 | Product data import | Open (partially resolved) | BR 38.5; TASK_15A §11 | FR-MIG / EP-MIG not built; manual entry only through the API | LB (register); LF in practice |
| 04 | Historical data migration | Open (deferrable) | BR 38.4 | None | — |
| 05 | Opening stock | Sel (SEL-05) | BR 38.6 | Goods receipts, counts and adjustments can load stock; no import | LF (needs import or manual entry) |
| 06 | SKU standard | **OA** | Owner answer recorded 2026-12-08, Task 15A; TASK_15A §7; PS §16.3 | Regex `^[A-Z0-9]+(-[A-Z0-9]+)*$`, unique including archived SKUs, entered or generated. The 64-character cap and the `XXXXX-XXXXX` Crockford generated format are agent details shown under "Approved" in TASK_15A §7 | — |
| 07 | Exchange rate source | Open (deferred) | BR 38.2 | USD only | LB per PS §10 item 2 (financial group) |
| 08 | Exchange rate updates | Open (deferred) | — | USD only | LB (financial group) |
| 09 | Currency rounding | Open (deferred) | — | USD only | LB (financial group) |
| 10 | Settlement currency | Open (deferred) | — | USD only; totals checked as USD in the database | LB (financial group) |
| 11 | Payment gateway | Open (deferred; owner deferred payment work, Task 15A/16A briefs) | PS §6, §15; DEV-001 §2.1 | Offline methods only (COD, pay at pickup). No online payment, no expiry | LB per PS §10 item 2. Could become LF if the owner approves a cash-only launch |
| 12 | Delivery providers | Open (partially resolved, SEL-11, SEL-14) | Owner answer recorded 2026-12-08, Task 17A, lists it as open | Delivery party records (own staff or third party) and manual assignment. No integration, no cash columns | LB (register) |
| 13 | Service areas | Open (partially, SEL-12 Phnom Penh) | TASK_16A §7.3 | Staff create areas (province with optional districts); none seeded; delivery is NOT_CONFIGURED until one exists | LB (configuration before launch) |
| 14 | Delivery pricing | **OA**: free delivery for now | Owner answer recorded 2026-12-08, Task 16A; TASK_16A §7.1; PS §17.3 | USD 0.00 with basis `FREE_DELIVERY`; the setting is read-only. BA register still says "Unresolved… not assumed to be free" (not updated; baseline document) | — |
| 15 | Reservation expiry | Open (partial, SEL-08, online only) | TASK_16A §7.2; TASK_19A §12.4 | Cash orders never expire (FR-INV-020); no expiry job | — for cash-only |
| 16 | Guest order verification | Sel (SEL-29); mechanism waits for UBD-25 | BR 38.6 | Not built (EP-GST) | LB (PS §10 item 5, through UBD-25) |
| 17 | Pickup verification | Sel (SEL-16), plus BA-A06 OA | TASK_17A §9 | 8-digit encrypted code, staff verification, token, single use | — |
| 18 | Uncollected pickups | Sel (SEL-17, SEL-18), plus BA-A04 OA | TASK_17A §9 | No deadline; reminders; review; staff cancellation | — |
| 19 | Failed delivery procedures | **OA (minimal payment record only)**; attempt limit, cash handover, reconciliation and refused COD **Open** | Owner answer recorded 2026-12-08, Task 17A; TASK_17A §13 | Unlimited reschedules; free-text reasons; minimal PAID record; recovery through receipt and inspection (18A) | LB (register) |
| 20 | Return eligibility | **OA mechanism** (no default, blocked until set, from completion); **value Open** | Owner answer recorded 2026-12-08, Task 19A; TASK_19A §12.1 | 409 until set | LB |
| 21 | Refund policies | Open (deferred); **OA interim**: refuse paid cancellation | Owner answer recorded 2026-12-08, Task 18A | No refunds; paid cancellation refused | LB (financial group) |
| 22 | Tax | Open (deferred) | TASK_16A §7.2 | No tax; totals are subtotal plus delivery | LB (financial group) |
| 23 | Invoices | Open (deferred) | — | None | LB (financial group) |
| 24 | Dashboard language | Sel (SEL-34) | — | English dashboard (frontend) | N/A |
| 25 | Notification channels | Open (partial, SEL-32); **OA interim**: guests get no pickup | Owner answer recorded 2026-12-08, Task 17A | Development Mailpit adapter only; production has no sender (F-19A-06); guests get no messages; recovery answers 503 | LB (PS §10 item 5) |
| 26 | Customer support channels | Sel (SEL-31), plus **OA scope**: contact form only | Owner answer recorded 2026-12-08, Task 18A | Contact form and inquiries | — |
| 27 | Staff responsibilities | Open (partial). **OA** only for the specific grants listed in Section 1 | Memory notes milestone2, 17A, 18A, 19A | BA-003 proposed reference roles; F-16A-05; F-19A-01; F-19A-02 | LB (register) |
| 28 | Launch readiness criteria | Open | BR 38.5 | N/A | LB |
| 29 | Legal and regulatory obligations, retention | Open | BR 38.5 | No retention; `termsRequired=false`, accepted flag stored if sent | LB |
| 30 | Decision-maker | Sel (SEL-01) | — | N/A | — |
| 31 | Categories | Open (partial, SEL-21) | — | Configurable bilingual tree | LB (content) |
| 32 | Pickup locations | Open | TASK_16A §7.3 | At most one active location; none seeded; immutable snapshot per order | LB (configuration) |
| 33 | Operating hours | Open | — | Optional free-text collection hours | LB (configuration) |
| 34 | Customer and order volume | Open | F-NFR | Synthetic timing only | LF (sizing unknown) |
| 35 | Operational budget | Open | — | N/A (affects AWS) | N/A |
| 36 | Launch date | Open | — | N/A | LB (planning) |
| 37 | Business and platform name | Open | PS §13.3 #8 | Problem type `urn:commerce:problem:*`; message sender name | LB (texts, domain) |
| 38 | Reviews release placement | **OA**: deferred | Owner answer recorded 2026-12-08, Task 18A | Nothing built | — |
| 39 | Procurement policies | Open (deferrable) | — | None | — |
| 40 | Cancellation policy | Sel (SEL-25) | TASK_18A §7 | Customer request before handover; staff decide with a reason | — (policy text must be published, PS §10 item 6) |
| 41 | Minimum product information | **OA** | Owner answer recorded 2026-12-08, Task 15A; TASK_15A §7 | `PublicationRules`: names and descriptions in km and en, active category, image, active SKU, price on every active SKU | — |
| 42 | Purchase cost | Open (deferrable) | — | Not recorded | — |
| 43 | Organization and staff count | Open (partial) | — | Separation needs up to 3 people (request, approve, execute) | LB (with BA-A02) |
| 44 | Refund approval authority | Open (partial, SEL-10); **OA interim** as UBD-21 | Owner answer recorded 2026-12-08, Task 18A | `REFUND_*` permissions on no role and not assignable | LB (financial group) |
| 45 | Adjustment approval authority | **Def** (design: independent approval, Business Owner) | TASK_15A §7; PS §16.3 | Implemented as the design default | LB (register) |
| 46 | Reconciliation | Open (deferred) | — | `FINANCE_RECONCILE` unassigned; none built | LB (financial group) |
| 47 | Store Staff responsibilities | Open (partial) | — | No Store Staff reference role; `PICKUP_HANDOVER` is on Order Manager only | LB |
| 48 | Technical maintenance owner | Open | — | N/A | LB (operations) |
| 49 | Stakeholder consultation | Open (deferrable) | — | N/A | N/A |
| 50 | Content ownership | Open (partial, SEL-24) | — | `CATALOG_MANAGE` on Administrator | LB (people) |
| 51 | Accessibility target | Sel (SEL-36) | — | N/A (frontend) | N/A |
| 52 | Staff devices | Open (partial) | — | Session limits are proposed (TGT-16) | LB (operations) |
| 53 | Customer research | Open | — | N/A | N/A |
| 54 | Currency presentation | Open (partial, SEL-33) | — | USD only | LF (frontend) |
| 55 | Deduction timing | Sel (SEL-09) | TASK_17A §10 | Deducted at dispatch or collection, exactly once | — |
| 56 | Order modification, partial fulfillment, staff check of cash orders | **OA only for "staff confirm"**; modification and partial fulfillment **Open** (not asked) | Owner answer recorded 2026-12-08, Task 16A; TASK_16A §7.1 | PLACED → CONFIRMED by `ORDER_MANAGE`. No modification. Preparation requires every line in full (no partial fulfillment, TASK_17A §1) | — (the conservative behaviour holds). **Flag:** PS §8 says UBD-56 was "decided", but only one of its three questions was |
| 57 | Payment exceptions | Open (deferred) | — | N/A for cash only | — |
| 58 | Cart retention and guest order linking | **OA**: 30 days, merge at sign-in; guest order linking **Open** (Release 2) | Owner answer recorded 2026-12-08, Task 16A | Daily purge; merge at sign-in; guest orders never attached (FR-ACC-012) | — (**Flag:** PS §8 says "decided" without the linking caveat) |
| 59 | Reporting currency and revenue recognition | Open (deferred); **OA interim**: operational figures only, never "revenue" | Owner answer recorded 2026-12-08, Task 19A | EP-RPT-04 operational figures | LB (financial group); LF in practice |
| 60 | Promotions | Open (deferrable, Release 2) | — | No discounts | — |
| 61 | Online allocation quantities and transfers | **OA for transfer approval** (none needed); opening allocation quantities **Open** | Owner answer recorded 2026-12-08, Task 15A ("Allocation quantities … still undecided"); TASK_15A §7 | Transfers complete when recorded (`TRANSFER_REQUEST` or `TRANSFER_RECORD`); `TRANSFER_APPROVE` unassigned and non-assignable | LB (opening allocation). **Flag:** PS §8 says UBD-61 was "decided" |
| 62 | Review policy | Open | Owner answer recorded 2026-12-08, Task 18A (deferred with reviews) | None | — |
| 63 | Fulfillment estimates | Open | TASK_16A §7.3 | `estimate` is null | LB (register) |

## 3. Proposed Amendments BA-A01 to BA-A07

| Id | Topic | Status | Evidence | Backend now | Release impact |
|---|---|---|---|---|---|
| BA-A01 | Raise BR-SEC-002 (separation) to Must Have | Open | PS §8, §11 #4 | Applied as a Must Have engineering safeguard regardless | — |
| BA-A02 | Oversight arrangement scope | Open | M1 report §12; F-19A-02 | Not built; `OVERSIGHT_CONFIGURE` on no role and non-assignable | LF. Becomes a LB if the business has fewer than 3 staff able to request, approve and execute (with UBD-43) |
| BA-A03 | Reuse of a closed account's email | Open | PS §11 #7 | The address stays reserved | — |
| BA-A04 | Uncollected trigger = first reminder | **OA** (as proposed) | Owner answer recorded 2026-12-08, Task 17A; TASK_17A §13 | Implemented | — |
| BA-A05 | Sales hold during a discrepancy | **OA**; `SALES_HOLD_MANAGE`→Inventory Manager | Owner answer recorded 2026-12-08, Task 15A; migration `V202612081030` | Implemented. Assignable to custom roles since Task 20A (owner decision of 2026-12-08). The permission catalogue description still says "Conditional on BA-A05" (`V202612071040…sql:25`) | — |
| BA-A06 | Collection by another person | **OA**: anyone holding the code; collector's name recorded | Owner answer recorded 2026-12-08, Task 17A | Implemented | — |
| BA-A07 | Stakeholder list STK-10 to STK-16 | Open | SRS §30 | N/A | N/A |

## 4. Other Policy Items (not UBD or BA-A)

| Item | Status | Evidence | Backend | Impact |
|---|---|---|---|---|
| Checkout contact details: name and phone, no email | **OA** | Owner answer recorded 2026-12-08, Task 16A | Implemented | — |
| Development sequence (backend → verification → manual AWS → admin → storefront) | **OA** | Owner answer recorded 2026-12-08, Task 16A; DEV-001 §2.1 | — | — |
| Additional analytics (products, support, customer aggregates) | **OA** | Owner answer recorded 2026-12-08, Task 19A | Implemented. The CATEGORIES report is an agent extension of "product performance": the memory note names products, customers and support only | — |
| After-sales customer emails | **OA** to add them, in en plus a draft km flagged for review. The wording itself is **not approved** | Owner answer recorded 2026-12-08, Task 19A | Implemented for registered customers | LB for Khmer (F-07) |
| `REPORT_EXPORT` (Business Owner only, audited) | **OA** | Owner answer recorded 2026-12-08, Task 19A | Implemented | — |
| Staff second-factor scope (NFR-SEC-008) | Open | M1 report §12 | Production refuses to start without an explicit `APP_STAFF_SECOND_FACTOR` | LB (a value must be chosen) |
| Order expiry (SM-02 EXPIRED) | **Def** conclusion: "not applicable" until online payment | TASK_19A §12.4 | No job | — |
| Maker-checker for cancellation | **Def**: single decision (PG-CAN). TASK_18A §13 calls this "Existing policy", but it is a design proposal | TASK_18A §13 | Single `CANCELLATION_DECIDE` | — |
| Failure reason codes, delivery proof, penalties | Open | TASK_17A §13 | Free text; none | LF |
| First-owner bootstrap procedure | Open | M1 report §12 | Bootstrap command exists | LB (operations) |
| Khmer linguistic review | Open | F-07 | Drafts | LB |
| Multi-location transfers | Conflict; not adopted | PS §16.4 | One location | — |

## 5. Records That Present an Agent Proposal, or a Partial Decision, as Approved

Corrections made in Task 20A: items 1 and 2 in PROJECT_STATUS v1.8 Section 8; item 3 in DEVELOPMENT_PLAN v1.6 Section 4.6; item 5 in SECURITY_ARCHITECTURE v1.7 Section 15E; item 9 in code. Items 4, 6, 7 and 8 are in task reports kept as historical records; this table is the correction of record for them.

| # | Document and place | What it says | What the evidence supports | Severity |
|---|---|---|---|---|
| 1 | PROJECT_STATUS.md §8, row 2 | "UBD-14, UBD-56, and UBD-58 were decided on 2026-12-08" | UBD-14: yes. UBD-56: only the staff confirmation of cash orders; modification and partial fulfillment were never asked. UBD-58: retention and merge only; guest order linking is open | Medium (scope overstatement) |
| 2 | PROJECT_STATUS.md §8, row 3 | "UBD-06, UBD-41, and UBD-61 were decided" | UBD-61: only "no second-person approval for transfers". The memory note says allocation quantities are still undecided, and the register's UBD-61 is mainly about the opening allocation | Medium |
| 3 | DEVELOPMENT_PLAN.md §4.6, Task 18A status | "RETURN_DECIDE to Order Manager (UBD-27 settled for now)" | The owner decided one permission holder. UBD-27 covers 15 rules of staff responsibilities and stays partially resolved (the migration comment says "UBD-27 partly resolved") | Medium |
| 4 | TASK_19A report §12.3 | "Implemented … with the owner's approval of draft texts" | The owner approved adding the messages (en plus draft km flagged for review). No evidence approves the wording, and Khmer stays unreviewed (F-07) | Low to medium |
| 5 | SECURITY_ARCHITECTURE.md §15E table heading | "Permissions (owner decisions of 2026-12-08…)" | Only `REPORT_SALES` and `REPORT_EXPORT` holders were owner decisions. `REPORT_OPERATIONS` for Inventory and Order Managers comes from the Milestone 1 seed (BA-003 proposal), and the notification administration permission `SUPPORT_HANDLE` is a design or agent mapping | Low |
| 6 | TASK_15A report §7, UBD-06 row | The 64-character limit, upper-casing and the generated format are listed under "Approved by the project owner" | The owner approved the pattern, uniqueness and generation. The length and the generated format are agent details | Low |
| 7 | TASK_18A report §13 | Maker-checker for cancellation "Not applied … Existing policy" | PG-CAN single decision is a Task 12 design proposal, not an owner decision | Low |
| 8 | TASK_19A report §3 and PS §20.1 | Categories report counted among the "owner-approved additions" | The memory note lists products, customers and support. Categories is an agent extension | Info |
| 9 | Seeded permission catalogue (`V202612071040`) and `RoleService.NOT_YET_ASSIGNABLE` | The reverse problem: decided items were described as undecided (`SALES_HOLD_MANAGE`, `RETURN_DECIDE`, `PAYMENT_RECORD`) | The code was corrected in Task 20A (owner decision of 2026-12-08). The seeded descriptions remain (applied migrations are never edited) | Low (F-19A-01, F-20A-01 fixed; F-20A-02 open) |
| 10 | BUSINESS_RULES / BA-002 register | UBD-06, 14, 41, 56, 58, 61 still shown as Unresolved or Partially Resolved | That is correct for formal (Business Owner) approval. But it is not annotated with the project-owner decisions, so readers of the baseline see conflicting positions | Info |

No document claims formal Business Owner approval; every report and status document says "Not approved". UBD-45 is correctly recorded everywhere as a design default.

## 6. Deferred Features

Owner deferrals added in Task 20A (2026-12-08): account closure (FR-ACC-013), staff customer administration (FR-ADM-004), in-app notifications (FR-NOT-007), and the S3 adapter as part of the deployment task. The same day the owner decided that setup links, sign-in email changes and reactivation of staff accounts holding sensitive permissions need independent ACCESS_APPROVE approval (SR-01).

| Feature | Original requirement ids | Reason | Evidence of owner approval of the deferral | Partial implementation | Dependencies | Future requirements | Release impact |
|---|---|---|---|---|---|---|---|
| Online payment | FR-PAY-002 to FR-PAY-010, FR-PAY-016, FR-PAY-027; SRS-PAY; ADR-013 | Gateway and settlement undecided (SEL-42) | Yes: payment deferred in the owner's Task 15A/16A briefs (memory note 16A: "Payment integration and CI/CD remain deferred"); DEV-001 §2.1 | Payment states (SM-03) exist with offline methods. EXPIRED exists in the state machine but is unused | UBD-07 to UBD-11, UBD-15, UBD-57 | Provider adapter, verification callbacks, 15-minute expiry, retry | LB per PS §10 item 2, unless the owner approves a cash-only launch |
| Payment gateways and provider integration | FR-PAY-002, FR-PAY-003, FR-PAY-016 | As above | As above | None | UBD-11, UBD-10 | Sandbox tests, idempotent webhooks (DEV-001 §4.7) | As above |
| Automated refunds | FR-PAY-018 to FR-PAY-022, FR-RET-006, AC-CAN-006 | Refund policy and authority undecided | Interim refusal of paid cancellation: owner answer recorded 2026-12-08, Task 18A. The deferral itself is SEL-42 | `REFUND_REQUEST`, `REFUND_APPROVE` and `REFUND_EXECUTE` are in the catalogue and unassigned. Paid cancellation gets 409 | UBD-21, UBD-44, UBD-11 | Three-person refund approval; refundable amount | LB (financial group); paid orders cannot be cancelled in the system |
| Financial reconciliation and cash handover | FR-PAY-012, FR-PAY-014, FR-PAY-015, FR-ADM-007 (refund part) | Undecided (UBD-19 remainder, UBD-46) | Owner answer recorded 2026-12-08, Task 17A: minimal record only; handover and reconciliation are not approved | Minimal PAID record; operational sales figures (EP-RPT-04) | UBD-46, UBD-59, UBD-19, UBD-10 | Handover records, matching, settlement, accounting revenue | LB (financial group) |
| CI/CD (remote CI runs, deployment pipelines) | NFR-DEP-001 to NFR-DEP-008 (deployment part), AC-DEP | Owner choice: manual AWS deployment first | Yes: memory note 16A; reports 15A to 19A ("Remote CI not run, deferred by the project owner") | Workflows from Tasks 13 and 14 exist and last passed on `28b7e00`; not run since | Owner decision | Pipeline, image publishing, infrastructure as code | LF. Task 15A to 19A changes are not verified remotely |
| Product reviews | FR-CAT-012, BR-CUS-011, RULE-CUS-011 | Release 2 placement (SEL-22) | Yes: owner answer recorded 2026-12-08, Task 18A | None (verified absent) | UBD-38, UBD-62 | Verified-purchase reviews and moderation | — |
| Full support conversations | Beyond FR-SPT-001 to FR-SPT-003 (thread, attachments, priority, escalation, SLA) | Not in approved requirements | Yes: owner answer recorded 2026-12-08, Task 18A | Contact form and staff notes and reply records; acknowledgement email to signed-in senders | Owner decision | Customer thread | — |
| Guest order tracking and guest requests | FR-ACC-009, FR-ACC-010, FR-ACC-011; EP-GST-01 to EP-GST-05; NFR-SEC-004 (guest part); AC-SEC-018 (guest part) | No verification channel (UBD-25) | **Not an owner deferral.** Blocked by an open decision; recorded as blocked (TASK_17A §14) | Guest checkout; reference shown once; guest messages suppressed | UBD-25, UBD-16 | Verification mechanism and channel provider | LB (PS §10 item 5) |
| Guest pickup | FR-CHK-011 (guest part), UBD-25 | Guests cannot be verified at collection or messaged | Yes (interim): owner answer recorded 2026-12-08, Task 17A | Pickup for signed-in customers only | UBD-25 | Re-enable for guests | LF |
| Draft product deletion | SM-01 (DRAFT → deleted without history) | Not built in Task 15A | **No owner approval.** Agent scope choice (TASK_15A §11) | None: no product DELETE mapping (verified, `catalog/internal/ProductController.java`) | None | EP for draft deletion | LF (drafts accumulate; archive is available only from Published or Withdrawn) |
| Initial data import | FR-MIG-001 to FR-MIG-008, EP-MIG | Scope | No owner approval; planned M2 deliverable | `MIGRATION_*` permissions seeded | UBD-03, UBD-05, UBD-61 | Import batches | LB (SEL-05 opening stock, PS §10 item 7) |
| S3 media adapter (production storage) | FR-CAT-008 (production), OPS-001 | Deployment phase | **Yes: owner decision of 2026-12-08, Task 20A (dependency of the deployment task)** | Filesystem adapter, refused in production; uploads 503 without storage | AWS deployment | S3 adapter | LB: products cannot be published without an image (UBD-41) |
| Delivery provider integration, proof, GPS | FR-DLV-013 | Release 2 | BA baseline, not an owner dialog | Manual parties | UBD-12 | — | — |
| Oversight arrangement and approval-policy changes | FR-STA-008, EP-ROL-06 to EP-ROL-08, EP-AUD-03 | BA-A02 open | Not deferred by the owner; blocked | Not built | BA-A02 | — | LF (LB with small staff) |
| Customer administration | FR-ADM-004, EP-CUS-01 to EP-CUS-03, NFR-SEC-007 (customer part) | Later task | **Yes: owner decision of 2026-12-08, Task 20A** | `CUSTOMER_VIEW` and `CUSTOMER_EDIT` seeded but unused | — | — | LF |
| Order expiry | SM-02 EXPIRED, FR-PAY-009 | Online payment only | Agent conclusion (TASK_19A §12.4), consistent with FR-INV-020 | `expired` stays 0 in reports | UBD-11 | — | — |
| Multi-currency, KHR, tax and invoices | FR-PAY-017, FR-PAY-023 to FR-PAY-026 | Deferred (SEL-38, SEL-42) | BA baseline | USD only | UBD-07 to UBD-10, UBD-22, UBD-23 | — | LB (financial group) |
| Production email provider, bounces | FR-NOT (external), F-19A-06 | Provider undecided | Not an owner deferral | Outbox and Mailpit development adapter | UBD-25, AWS | SES sender, bounce handling | LB for customer messaging and recovery |
| Metrics export and external alerting | NFR-OBS (operations) | AWS phase | Agent | `scheduled_job_status`, alerts | AWS | CloudWatch | LF |
| Promotions | BR-SAL-012 | Release 2 | BA baseline | None | UBD-60 | — | — |

## Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-08 | Created in Task 20A from the policy review, updated with the owner decisions of 2026-12-08. Not approved. |
