# Acceptance Criteria

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | AC-001 |
| Document title | Acceptance Criteria |
| Project | Commercial E-commerce Platform |
| Version | 1.0 |
| Phase | Software Requirements Engineering — Task 10, Requirements Finalization |
| Status | Draft — Pending Requirements Review |
| Parent documents | SRS-001 Version 1.1, FR-001 Version 1.1, NFR-001 Version 1.1 |
| Related document | UC-001 Use Cases, Version 1.0 |
| Repository baseline | Commit `b2a7fbb2dc561b53bd930a419e066fb7215c9ddd` (`main` and `origin/main`), before the Task 10 changes |
| Date | 2026-12-06 |
| Approval status | Pending; nothing in this document has been approved |
| Next planned task | Task 11 — Combined Product and UX/UI Design |

### 1.1 Sources Verified

The documents below were read after the Task 10 consolidation changes (SRS-001 Section 30). Business Analysis documents were not changed.

| Document | ID | Version | Lines |
|---|---|---|---|
| `docs/01-business-analysis/BUSINESS_OVERVIEW.md` | BA-001 | 1.2 | 1269 |
| `docs/01-business-analysis/BUSINESS_REQUIREMENTS.md` | BA-002 | 1.1 | 2226 |
| `docs/01-business-analysis/STAKEHOLDERS.md` | BA-003 | 1.1 | 1412 |
| `docs/01-business-analysis/USER_PERSONAS.md` | BA-004 | 1.1 | 1360 |
| `docs/01-business-analysis/BUSINESS_RULES.md` | BA-005 | 1.1 | 3242 |
| `docs/02-requirements/SRS.md` | SRS-001 | 1.1 | 2292 |
| `docs/02-requirements/FUNCTIONAL_REQUIREMENTS.md` | FR-001 | 1.1 | 1297 |
| `docs/02-requirements/NON_FUNCTIONAL_REQUIREMENTS.md` | NFR-001 | 1.1 | 933 |

Counts verified: 180 business requirements, 331 business rules, 63 business decisions, 43 business acceptance criteria, 356 SRS requirements, 220 functional requirements (219 before FR-INV-024 was added in Version 1.1), 187 non-functional requirements, 33 proposed engineering targets.

---

## 2. Introduction

### 2.1 Purpose

This document states the observable conditions under which Release 1 capabilities are accepted. Each criterion names its use case, requirements, and business sources, so that testing can be planned from it and its result traced back to the business need.

### 2.2 Classes

| Class | Meaning |
|---|---|
| Mandatory business integrity | A condition that must hold for the business to trade safely: stock, orders, money, authorization, audit. Failure blocks release |
| Functional | Confirms a functional capability |
| Proposed engineering target | Measures against a proposed target (NFR-001 Section 9); the value is not approved |
| Conditional | Can be finalized only after the named business decision |
| Deferred | Waits for a deferred payment, currency, refund, tax, or invoicing decision |
| Commercial launch | A business or operational condition for launch, not only a software test |

### 2.3 Conventions

- **Format.** Given, when, then; test data is given in the precondition.
- **Derived sources.** Business requirements, business rules, and business acceptance criteria (BAC) are derived from the cited functional and non-functional requirements; BACs that apply only operationally are added explicitly.
- **Methods.** The verification method codes of NFR-001 Section 3.3: AT automated functional, IT integration or fault injection, CT concurrency, ST security, PT performance, AXT accessibility, UT usability, RT restoration, MON production monitoring, IN inspection, AN analysis, DM demonstration.
- **Status.** No criterion has been executed. Statuses describe readiness to test, not results.
- **Providers.** Payment criteria use a simulator and are written at the capability level; no provider-specific test is defined.
- **Workloads.** WP profiles are hypothetical test inputs, not customer traffic.

---

## 3. Overview

183 acceptance criteria.

| Domain | Mandatory business integrity | Functional | Proposed engineering target | Conditional | Deferred | Commercial launch | Total |
|---|---|---|---|---|---|---|---|
| SEC | 6 | 7 | 4 | 3 | 0 | 0 | 20 |
| PRV | 0 | 3 | 0 | 1 | 0 | 0 | 4 |
| CAT | 0 | 6 | 0 | 1 | 0 | 0 | 7 |
| INV | 13 | 2 | 0 | 2 | 1 | 0 | 18 |
| RCV | 1 | 2 | 0 | 0 | 0 | 0 | 3 |
| CHK | 0 | 5 | 0 | 5 | 0 | 0 | 10 |
| ORD | 5 | 4 | 0 | 1 | 0 | 0 | 10 |
| CAN | 5 | 0 | 0 | 0 | 1 | 0 | 6 |
| DLV | 4 | 3 | 0 | 2 | 0 | 0 | 9 |
| PUP | 4 | 3 | 0 | 0 | 1 | 0 | 8 |
| RET | 3 | 1 | 0 | 1 | 0 | 0 | 5 |
| SPT | 0 | 3 | 0 | 0 | 0 | 0 | 3 |
| CFG | 1 | 1 | 0 | 0 | 0 | 0 | 2 |
| NOT | 1 | 3 | 0 | 1 | 0 | 0 | 5 |
| RPT | 0 | 3 | 1 | 0 | 1 | 0 | 5 |
| AUD | 2 | 2 | 0 | 0 | 0 | 0 | 4 |
| LOC | 0 | 7 | 0 | 0 | 1 | 0 | 8 |
| ACC | 0 | 6 | 0 | 0 | 0 | 0 | 6 |
| PER | 0 | 0 | 5 | 0 | 0 | 0 | 5 |
| AVL | 1 | 2 | 1 | 0 | 0 | 0 | 4 |
| REC | 0 | 2 | 2 | 1 | 0 | 0 | 5 |
| DEP | 0 | 5 | 3 | 0 | 0 | 0 | 8 |
| MIG | 4 | 0 | 0 | 2 | 0 | 0 | 6 |
| PAY | 6 | 0 | 0 | 2 | 4 | 0 | 12 |
| LCH | 0 | 0 | 0 | 0 | 0 | 10 | 10 |
| **Total** | **56** | **70** | **16** | **22** | **9** | **10** | **183** |

---

## 4. Mandatory Business Integrity Criteria

| ID | Use case | Criterion | Requirements | Business sources | Method | Release, status, dependencies |
|---|---|---|---|---|---|---|
| AC-SEC-008 | UC-STA-003 | **Given** A staff member without PG-ADJ, PG-REF, or PG-PRC, **when** requests for a stock adjustment, a refund approval, and a price change are sent directly to the server without the dashboard, **then** every request is refused; no record changes; each refusal is recorded as a security event. | FR-STA-006; NFR-SEC-013, NFR-SEC-014, NFR-OBS-005 | BR-SAL-005, BR-SEC-001, BR-SEC-005, BR-SEC-006, BR-SEC-008, BR-SEC-009; rules: RULE-AUT-001, RULE-AUT-005, RULE-AUT-011, RULE-PAY-003, RULE-PRI-002; BAC-07, BAC-23, BAC-24 | ST | R1. Defined, not executed |
| AC-SEC-009 | UC-ORD-001 | **Given** customers A and B each have orders and addresses, **when** customer A requests customer B's order and address by changing identifiers, **then** nothing of customer B's is returned. | FR-ACC-007; NFR-SEC-015 | BR-CUS-004, BR-ORD-004, BR-SEC-010; rules: RULE-CUS-008, RULE-GST-004, RULE-ORD-009; BAC-05, BAC-06, BAC-13 | ST | R1. Defined, not executed |
| AC-SEC-010 | UC-STA-004 | **Given** one staff member holds requester, approver, and executor roles for stock adjustments, **when** the person requests an adjustment, then tries to approve it; a second person approves it and then tries to execute it, **then** self-approval is refused; execution by the approver is refused; execution by a third person or the requester succeeds once; all steps are recorded. | FR-STA-007; NFR-SEC-017 | BR-SEC-002, BR-SEC-005; rules: RULE-AUD-004, RULE-AUT-005, RULE-AUT-006, RULE-AUT-015, RULE-REF-002; BAC-23, BAC-40 | ST, AT | R1. Defined, not executed |
| AC-SEC-011 | UC-STA-003 | **Given** an administrator with PG-STF, **when** the administrator assigns a role to themself or approves their own access request, **then** both are refused and recorded. | FR-STA-003; NFR-SEC-016 | BR-ADM-008, BR-SEC-001, BR-SEC-005; rules: RULE-AUT-003, RULE-AUT-008; BAC-23 | ST | R1. Defined, not executed |
| AC-SEC-015 | UC-ORD-002 | **Given** A guest order, **when** someone gives the reference alone, the reference with a wrong contact detail, and a series of guessed challenges, **then** no order information is disclosed; responses match those for a correct request; attempts beyond the limit are refused; events are recorded. | FR-ACC-009; NFR-SEC-004, NFR-SEC-033, NFR-OBS-005 | BR-CUS-008, BR-SEC-006, BR-SEC-010; rules: RULE-CUS-008, RULE-GST-004 to RULE-GST-006; BAC-06, BAC-24 | ST | R1. Defined, not executed |
| AC-SEC-016 | UC-ORD-002 | **Given** A used challenge and an expired challenge for a guest order, **when** each is submitted again, **then** both are refused. | FR-ACC-011; NFR-SEC-033 | BR-CUS-001, BR-CUS-008, BR-SEC-010; rules: RULE-CUS-005, RULE-GST-006; BAC-05, BAC-06 | ST | R1. Defined, not executed |
| AC-INV-001 | UC-CHK-003 | **Given** any completed functional, concurrency, or performance test run, **when** the invariant check runs over all SKUs, **then** for every SKU available equals sellable minus reserved, no quantity is negative, and reserved never exceeds sellable. | FR-INV-002, FR-INV-004; NFR-INT-001 | BR-INV-002, BR-INV-003, BR-INV-005, BR-INV-006, BR-INV-009, BR-INV-010, BR-INV-014; rules: RULE-INV-003 to RULE-INV-006, RULE-INV-008, RULE-INV-012, RULE-INV-013, RULE-INV-021; BAC-08, BAC-21, BAC-22, BAC-30 | CT, AT | R1. Defined, not executed |
| AC-INV-002 | UC-CHK-003 | **Given** A SKU has 10 available online units (WP-C), **when** 50 customers simultaneously attempt to purchase one unit each, **then** successful reservations do not exceed 10 units; unsuccessful attempts create no order, no reservation, and no movement; available stock never becomes negative. | FR-INV-016, FR-CHK-017; NFR-INT-002 | BR-INV-004, BR-INV-005, BR-ORD-001, BR-SAL-001; rules: RULE-CHK-008, RULE-CHK-015, RULE-INV-002, RULE-ORD-002, RULE-RSV-005; BAC-07, BAC-08, BAC-09, BAC-13 | CT | R1. Defined, not executed |
| AC-INV-003 | UC-CHK-003 | **Given** A SKU with 2 available units, **when** a customer places an order for 3, **then** no order and no reservation is created; the customer is told 2 can be ordered. | FR-CHK-015, FR-INV-015; NFR-INT-002 | BR-INV-004, BR-INV-005, BR-ORD-001, BR-SAL-005, BR-SAL-008, BR-SAL-013; rules: RULE-CART-007, RULE-CHK-008, RULE-CHK-014, RULE-PRI-002, RULE-PRI-007, RULE-PRI-008, RULE-RSV-001 to RULE-RSV-004; BAC-07, BAC-08, BAC-09, BAC-13, BAC-37 | AT | R1. Defined, not executed |
| AC-INV-004 | UC-SHP-003 | **Given** A SKU with 5 available units, **when** a customer adds 2 to the cart, then places the order, **then** adding to the cart leaves 5 available; placement leaves 3 available and one reservation of 2. | FR-CHK-001, FR-INV-015; NFR-INT-001 | BR-INV-003 to BR-INV-005, BR-INV-009, BR-INV-010, BR-INV-014, BR-SAL-002, BR-SAL-013; rules: RULE-CART-001 to RULE-CART-005, RULE-CART-007, RULE-CHK-014, RULE-RSV-001 to RULE-RSV-004; BAC-07, BAC-08, BAC-09, BAC-21, BAC-30, BAC-37 | AT | R1. Defined, not executed |
| AC-INV-005 | UC-INV-002 | **Given** an online allocation of 10, **when** the platform's stock-changing functions are inspected and exercised, **then** online quantities change only through recorded movements; no function records retail store sales against the online allocation. | FR-INV-001, FR-INV-002; NFR-INT-008 | BR-INV-001, BR-INV-003, BR-INV-005, BR-INV-006, BR-INV-008 to BR-INV-010, BR-INV-013, BR-INV-014, BR-SEC-009; rules: RULE-INV-001, RULE-INV-003 to RULE-INV-006, RULE-INV-012, RULE-INV-013, RULE-INV-021; BAC-08, BAC-21, BAC-23, BAC-30 | IN, AT | R1. Defined, not executed |
| AC-INV-006 | UC-INV-002 | **Given** online sellable 10, reserved 8, **when** a transfer of 4 out of the online allocation is requested and approved, and a transfer of 2 is approved by a person other than the requester, **then** the transfer of 4 is refused; the transfer of 2 changes quantities by one movement each way. | FR-INV-007, FR-INV-008; NFR-SEC-017 | BR-INV-016, BR-SEC-002, BR-SEC-005; rules: RULE-AUT-005, RULE-INV-023, RULE-INV-024; BAC-23, BAC-30, BAC-40 | AT | R1. Defined, not executed; depends on UBD-61 |
| AC-INV-007 | UC-INV-003 | **Given** A damaged unit found, **when** an adjustment is requested without a reason, then with a reason and approved by another person, **then** the first is refused; the second changes stock by one movement linked to the request, approval, and execution. | FR-INV-009, FR-INV-010; NFR-INT-008 | BR-INV-006, BR-INV-008, BR-INV-013, BR-SEC-002, BR-SEC-009; rules: RULE-AUD-003, RULE-AUT-006, RULE-INV-015, RULE-INV-017; BAC-21, BAC-23, BAC-40 | AT | R1. Defined, not executed; depends on UBD-45 |
| AC-INV-008 | UC-INV-003 | **Given** sellable 20, reserved 15, **when** an approved reduction of 10 is executed, **then** it is not applied; every order holding a reservation for the SKU is recorded as an order exception. | FR-INV-011; NFR-INT-001 | BR-INV-003, BR-INV-005, BR-INV-008 to BR-INV-010, BR-INV-014; rules: RULE-INV-004, RULE-INV-005, RULE-INV-016, RULE-ORD-015; BAC-08, BAC-21, BAC-30 | AT | R1. Defined, not executed |
| AC-INV-009 | UC-INV-005 | **Given** recorded sellable 20, reserved 15, physical count 10, **when** the count is recorded and the discrepancy is worked through, **then** quantities are unchanged until an adjustment is applied; a shortfall of 5 against reservations is shown; no reservation is released and no order is cancelled by the system; each staff decision has a reason; the adjustment applies only when it no longer breaks reservations. | FR-INV-012, FR-INV-011, FR-ORD-011, FR-RET-004; NFR-INT-009, NFR-OBS-009 | BR-INV-005, BR-INV-008, BR-INV-012, BR-INV-013, BR-ORD-005, BR-ORD-010, BR-SEC-006, BR-SEC-007; rules: RULE-CAN-001, RULE-CAN-002, RULE-CAN-008, RULE-INV-004, RULE-INV-005, RULE-INV-015, RULE-INV-016, RULE-INV-019, RULE-ORD-015; BAC-08, BAC-17, BAC-18, BAC-21, BAC-22, BAC-24 | AT | R1. Defined, not executed |
| AC-INV-011 | UC-INV-004 | **Given** A test data set after receipts, sales, cancellations, and adjustments, **when** quantities are recomputed from opening stock and movements, and a direct quantity edit is attempted, **then** recomputed and stored quantities agree; no interface allows a direct edit. | FR-INV-003, FR-INV-004; NFR-INT-007, NFR-INT-008 | BR-INV-002, BR-INV-006, BR-INV-008, BR-INV-013, BR-ORD-006, BR-PAY-011, BR-SEC-009; rules: RULE-AUD-009, RULE-DAT-002, RULE-INV-007 to RULE-INV-010, RULE-INV-018; BAC-14, BAC-21, BAC-22, BAC-23, BAC-26 | AT, IN | R1. Defined, not executed |
| AC-INV-012 | UC-CAN-001 | **Given** A consumed reservation and a released reservation, **when** release of the consumed one and consumption of the released one are attempted, **then** both are refused; stock is unchanged. | FR-INV-017, FR-INV-018; NFR-INT-005 | BR-INV-004, BR-ORD-005; rules: RULE-CAN-003, RULE-CAN-010, RULE-RSV-006, RULE-RSV-007; BAC-09, BAC-18 | AT | R1. Defined, not executed |
| AC-INV-013 | UC-INV-003 | **Given** A SKU with limited stock, **when** an adjustment execution, an allocation transfer, and placements run concurrently, **then** the equation holds afterwards, no quantity is negative, and each operation applied once or was refused. | FR-INV-010, FR-INV-016; NFR-INT-001, NFR-TST-006 | BR-INV-003 to BR-INV-005, BR-INV-008 to BR-INV-010, BR-INV-014, BR-ORD-001, BR-PAY-007, BR-SAL-011, BR-SEC-002; rules: RULE-AUT-006, RULE-INV-002, RULE-INV-017, RULE-RSV-005; BAC-08, BAC-09, BAC-12, BAC-13, BAC-21, BAC-30, BAC-40 | CT | R1. Defined, not executed |
| AC-INV-014 | UC-INV-003 | **Given** A unit recorded as damaged, **when** a customer tries to order it, **then** damaged stock is never counted as sellable. | FR-INV-013 | BR-INV-009; rules: RULE-INV-012; BAC-21 | AT | R1. Defined, not executed |
| AC-RCV-002 | UC-INV-001 | **Given** A completed receipt, **when** it is submitted again and concurrently, **then** stock rises once. | FR-SUP-005; NFR-REL-002 | BR-INV-007, BR-PAY-007, BR-SAL-011; rules: RULE-SUP-005, RULE-SUP-006; BAC-12, BAC-20 | CT | R1. Defined, not executed |
| AC-ORD-001 | UC-CHK-003 | **Given** an order being placed, **when** the application is stopped at each step of placement in turn, **then** after each restart the order exists completely with its reservations, or nothing exists; NFR-INT-001 holds. | FR-CHK-017, FR-ORD-001; NFR-REL-001, NFR-AVL-005 | BR-CAT-004, BR-INV-004, BR-ORD-001, BR-ORD-002, BR-ORD-006, BR-PAY-005, BR-SAL-001, BR-SAL-007; rules: RULE-CHK-008, RULE-CHK-015, RULE-DAT-001, RULE-ORD-001, RULE-ORD-002, RULE-PAY-005; BAC-07, BAC-09, BAC-13, BAC-14, BAC-26, BAC-29 | IT | R1. Defined, not executed |
| AC-ORD-002 | UC-CHK-003 | **Given** A complete checkout, **when** the same submission is sent three times, including concurrently, **then** one order, one reservation per line, and one confirmation result; later submissions return the existing order. | FR-CHK-018; NFR-REL-002, NFR-INT-003 | BR-INV-004, BR-PAY-007, BR-SAL-011; rules: RULE-CHK-011, RULE-NOT-006, RULE-ORD-002, RULE-PAY-009, RULE-SUP-006; BAC-09, BAC-12 | CT, IT | R1. Defined, not executed |
| AC-ORD-003 | UC-CHK-003 | **Given** A placement whose response is lost on an unstable connection, **when** the customer returns and checks, **then** the customer can see whether the order exists; resubmission creates no duplicate. | FR-CHK-019; NFR-REL-003, NFR-USA-008 | BR-CUS-016, BR-NOT-008, BR-PAY-004, BR-SAL-001, BR-SAL-006; rules: RULE-CHK-013, RULE-CHK-014, RULE-NOT-007; BAC-07, BAC-08, BAC-12, BAC-17, BAC-42 | IT | R1. Defined, not executed |
| AC-ORD-005 | UC-FUL-001 | **Given** an order in each state of SM-02, **when** every transition not allowed by the state model is attempted, and two conflicting transitions are sent together, **then** disallowed transitions are refused with the current state; of two conflicting transitions exactly one applies. | FR-ORD-004; NFR-REL-005 | BR-ORD-003, BR-ORD-004, BR-PAY-006; rules: RULE-ORD-008, RULE-ORD-014; BAC-13 | AT, CT | R1. Defined, not executed |
| AC-ORD-007 | UC-ORD-001 | **Given** A placed order, **when** the product, price, customer profile, and rate change, **then** the order still shows the values at placement. | FR-ORD-002; NFR-INT-011 | BR-CUR-006, BR-ORD-007; rules: RULE-CUR-007, RULE-CUR-011, RULE-CUS-007, RULE-LOC-007, RULE-ORD-004 to RULE-ORD-007, RULE-PRI-005, RULE-PRI-014, RULE-SKU-012; BAC-14 | AT | R1. Defined, not executed |
| AC-CAN-001 | UC-CAN-001 | **Given** A Placed order reserving 2 units of a SKU with 3 available, **when** its cancellation request is approved with a reason, **then** the reservation is released once; available becomes 5; fulfillment is Cancelled; the customer is notified with the reason. | FR-RET-004, FR-RET-005, FR-INV-018, FR-NOT-003; NFR-INT-005 | BR-INV-004, BR-NOT-003, BR-NOT-006, BR-ORD-005; rules: RULE-CAN-001 to RULE-CAN-003, RULE-CAN-008 to RULE-CAN-010, RULE-NOT-004, RULE-RSV-007; BAC-09, BAC-18, BAC-25 | AT | R1. Defined, not executed |
| AC-CAN-002 | UC-ORD-003 | **Given** A Placed order, **when** the customer requests cancellation, **then** the request is recorded; the order and reservations are unchanged until a decision. | FR-RET-001, FR-RET-002 | BR-CUS-008, BR-ORD-011; rules: RULE-CAN-002, RULE-CAN-011, RULE-GST-003, RULE-GST-008; BAC-06, BAC-18 | AT | R1. Defined, not executed |
| AC-CAN-003 | UC-ORD-003 | **Given** an order Out for delivery, **when** the customer requests cancellation, **then** it is refused and the customer is directed to the return route. | FR-RET-003 | BR-ORD-005, BR-ORD-011; rules: RULE-CAN-006, RULE-CAN-007; BAC-18 | AT | R1. Defined, not executed |
| AC-CAN-004 | UC-CAN-001 | **Given** an order ready for dispatch and another ready for pickup, **when** cancellation is approved at the same moment as dispatch, and as collection, **then** for each order exactly one action succeeds; stock reflects only that action. | FR-RET-004, FR-DLV-005, FR-PUP-006; NFR-REL-006 | BR-FUL-005, BR-FUL-010, BR-FUL-011, BR-INV-017, BR-ORD-005, BR-ORD-011, BR-PAY-004; rules: RULE-CAN-001, RULE-CAN-002, RULE-CAN-008, RULE-DLV-006, RULE-PAY-017, RULE-PUP-006, RULE-PUP-007, RULE-PUP-009, RULE-RSV-011; BAC-12, BAC-15, BAC-16, BAC-18, BAC-38 | CT | R1. Defined, not executed |
| AC-CAN-005 | UC-CAN-001 | **Given** A cancellation request, **when** a decision without a reason is submitted, then an approval is sent twice, **then** the first is refused; the reservations are released once. | FR-RET-004; NFR-REL-002 | BR-ORD-005, BR-PAY-007, BR-SAL-011; rules: RULE-CAN-001, RULE-CAN-002, RULE-CAN-008; BAC-12, BAC-18 | AT, CT | R1. Defined, not executed |
| AC-DLV-002 | UC-FUL-003 | **Given** A packed, assigned order reserving 2 units, **when** staff confirm dispatch, **then** sellable stock falls by 2 once; the reservation is consumed; the order is Out for delivery. | FR-DLV-005, FR-INV-021; NFR-INT-004 | BR-FUL-005, BR-FUL-010, BR-FUL-012, BR-INV-017, BR-PAY-004; rules: RULE-DLV-006, RULE-PAY-017, RULE-RSV-011, RULE-RSV-012, RULE-RSV-016; BAC-12, BAC-15, BAC-16, BAC-17, BAC-38 | AT | R1. Defined, not executed |
| AC-DLV-003 | UC-FUL-003 | **Given** A packed, assigned order, **when** two staff confirm dispatch at the same moment and one repeats it, **then** one deduction and one consumption result. | FR-DLV-005; NFR-INT-004, NFR-REL-002 | BR-FUL-005, BR-FUL-010, BR-FUL-012, BR-INV-017, BR-PAY-004, BR-PAY-007, BR-SAL-011; rules: RULE-DLV-006, RULE-PAY-017, RULE-RSV-011; BAC-12, BAC-15, BAC-16, BAC-17, BAC-38 | CT | R1. Defined, not executed |
| AC-DLV-005 | UC-FUL-005 | **Given** an order Out for delivery, **when** a failed attempt is recorded without and with a reason, then rescheduled, **then** the first is refused; the rescheduled delivery goes out with no further deduction. | FR-DLV-008; NFR-INT-006 | BR-FUL-012, BR-INV-010, BR-INV-017, BR-RET-005; rules: RULE-CAN-007, RULE-DLV-011; BAC-17, BAC-21, BAC-38, BAC-39 | AT | R1. Defined, not executed |
| AC-DLV-006 | UC-FUL-005 | **Given** A failed delivery whose order staff cancel, **when** the package comes back, **then** the consumed reservation and deduction are unchanged; the goods are returned awaiting inspection and not available. | FR-DLV-010, FR-RET-005; NFR-INT-006 | BR-FUL-012, BR-INV-004, BR-INV-010, BR-INV-017, BR-ORD-005, BR-RET-005; rules: RULE-CAN-003, RULE-CAN-010, RULE-DLV-013, RULE-RSV-007, RULE-RSV-016; BAC-09, BAC-17, BAC-18, BAC-21, BAC-38, BAC-39 | AT | R1. Defined, not executed |
| AC-PUP-002 | UC-FUL-007 | **Given** A ready order reserving 1 unit and its valid code, **when** staff verify the code and confirm collection, **then** sellable falls by 1 once; the reservation is consumed; the code no longer verifies. | FR-PUP-006, FR-INV-021; NFR-INT-004 | BR-FUL-010 to BR-FUL-012, BR-INV-017; rules: RULE-PUP-006, RULE-PUP-007, RULE-PUP-009, RULE-RSV-011, RULE-RSV-012, RULE-RSV-016; BAC-16, BAC-17, BAC-38 | AT | R1. Defined, not executed |
| AC-PUP-003 | UC-FUL-007 | **Given** A ready order, **when** wrong codes and a code from another order are entered, **then** each is refused; after the limit in TGT-20 the order is flagged for staff review; no handover is recorded. | FR-PUP-006; NFR-SEC-034 | BR-CUS-008, BR-FUL-010, BR-FUL-011, BR-INV-017, BR-SEC-010; rules: RULE-PUP-006, RULE-PUP-007, RULE-PUP-009, RULE-RSV-011; BAC-06, BAC-16, BAC-38 | ST | R1. Defined, not executed; depends on TGT-20 |
| AC-PUP-004 | UC-FUL-007 | **Given** A ready order, **when** two staff confirm collection at the same moment, **then** one collection and one deduction result. | FR-PUP-006; NFR-INT-004, NFR-REL-002 | BR-FUL-010 to BR-FUL-012, BR-INV-017, BR-PAY-007, BR-SAL-011; rules: RULE-PUP-006, RULE-PUP-007, RULE-PUP-009, RULE-RSV-011; BAC-12, BAC-16, BAC-17, BAC-38 | CT | R1. Defined, not executed |
| AC-PUP-005 | UC-FUL-008 | **Given** A ready order left uncollected for a long simulated period, **when** time passes, **then** the order is not cancelled and its reservation is not released automatically. | FR-PUP-010, FR-INV-022 | BR-FUL-013; rules: RULE-PUP-010, RULE-RSV-014; BAC-17 | AT | R1. Defined, not executed |
| AC-RET-002 | UC-RET-002 | **Given** returned goods recorded as returned awaiting inspection, **when** restoration to sellable stock is attempted before inspection, **then** it is refused; the goods are not available. | FR-RET-009, FR-INV-014, FR-RET-010; NFR-INT-006 | BR-FUL-012, BR-INV-010, BR-INV-017, BR-RET-005, BR-RET-006; rules: RULE-INV-013, RULE-INV-014, RULE-RET-005, RULE-RET-006; BAC-17, BAC-21, BAC-38, BAC-39 | AT | R1. Defined, not executed |
| AC-RET-003 | UC-RET-002 | **Given** two returned units, **when** one is classified sellable and one damaged, and the classification is submitted twice, **then** sellable rises by 1 once; the damaged unit is recorded and not sellable. | FR-RET-010; NFR-INT-006 | BR-FUL-012, BR-INV-010, BR-INV-017, BR-RET-005; rules: RULE-INV-014, RULE-RET-005, RULE-RET-006; BAC-17, BAC-21, BAC-38, BAC-39 | AT | R1. Defined, not executed |
| AC-RET-004 | UC-RET-001 | **Given** an approved return, **when** its effects are checked, **then** approval alone neither refunds nor restores stock. | FR-RET-011 | BR-PAY-008, BR-RET-002; rules: RULE-RET-007; BAC-19, BAC-33 | AT | R1. Defined, not executed |
| AC-CFG-002 | UC-ADM-003 | **Given** an undecided policy value left empty, **when** an operation depending on it is attempted, **then** it is refused rather than performed with an assumed value. | FR-ADM-005, FR-CHK-014; NFR-CFG-002 | BR-ADM-009, BR-CAT-002, BR-CUS-009, BR-FUL-015, BR-SAL-008; rules: RULE-AUT-013, RULE-CHK-010, RULE-PRI-012; BAC-01, BAC-07, BAC-24, BAC-28, BAC-41 | AT | R1. Defined, not executed; depends on UBD-14 |
| AC-NOT-002 | UC-CHK-003 | **Given** the notification simulator is unavailable, **when** an order is placed, dispatched, and marked ready for pickup, **then** every business operation completes; the failed notifications are listed for staff and kept for retry. | FR-NOT-012, FR-NOT-013; NFR-REL-011 | BR-NOT-001, BR-NOT-008; rules: RULE-NOT-007, RULE-NOT-008; BAC-17, BAC-25 | IT | R1. Defined, not executed |
| AC-AUD-001 | UC-ADM-002 | **Given** each action in the NFR-OBS-009 coverage list, **when** the action is performed in test, **then** an audit entry exists naming actor, action, record, time, and previous and new values. | FR-STA-010; NFR-OBS-009 | BR-INV-013, BR-SEC-006, BR-SEC-007; rules: RULE-AUD-001, RULE-AUD-002, RULE-AUD-005, RULE-AUD-009, RULE-INV-018; BAC-21, BAC-24 | AT | R1. Defined, not executed |
| AC-AUD-002 | UC-ADM-002 | **Given** existing audit entries, **when** a reviewer without PG-AUD opens them and a privileged user tries to alter one, **then** viewing is refused; alteration is refused or detected. | FR-ADM-009, FR-STA-012; NFR-OBS-010 | BR-SEC-003, BR-SEC-006; rules: RULE-AUD-006, RULE-AUD-007, RULE-AUT-014; BAC-24, BAC-32 | ST | R1. Defined, not executed |
| AC-AVL-003 | UC-CHK-003 | **Given** operations in progress, **when** the application is stopped and restarted, **then** no manual repair is needed; integrity checks pass. | NFR-AVL-005 | BR-ORD-006, BR-SAL-001; BAC-07, BAC-14 | IT | R1. Defined, not executed |
| AC-MIG-001 | UC-MIG-001 | **Given** an import file with valid, invalid, and duplicate records, **when** it is imported, **then** invalid and duplicate records are rejected with reasons; nothing partial is published. | FR-MIG-002, FR-MIG-003; NFR-INT-012 | BR-CAT-004, BR-CUR-008, BR-INV-006, BR-MIG-004, BR-ORD-002, BR-PAY-005, BR-PAY-011; rules: RULE-DAT-005, RULE-LOC-004, RULE-PRI-003, RULE-SKU-002; BAC-07, BAC-13, BAC-21, BAC-26, BAC-29 | AT | R1. Defined, not executed |
| AC-MIG-002 | UC-MIG-001 | **Given** A recorded opening count, **when** it is approved by the person who recorded it, then by a different person, **then** self-approval is refused; until approval no opening stock exists and nothing can be sold. | FR-MIG-004, FR-MIG-006; NFR-SEC-017 | BR-MIG-002, BR-MIG-005, BR-MIG-006, BR-SEC-002, BR-SEC-005; rules: RULE-AUD-004, RULE-INV-008, RULE-INV-022; BAC-22, BAC-23, BAC-40 | AT | R1. Defined, not executed |
| AC-MIG-004 | UC-MIG-001 | **Given** A completed migration, **when** the verification report is produced, **then** record and quantity counts agree with the source; every product on sale has a unique SKU, a USD price, a category, and an image. | FR-MIG-007, FR-MIG-001; NFR-INT-007 | BR-INV-002, BR-INV-006, BR-INV-013, BR-MIG-001, BR-MIG-004, BR-MIG-012; rules: RULE-DAT-005; BAC-21, BAC-22, BAC-29, BAC-31 | AT, IN | R1. Defined, not executed |
| AC-MIG-005 | UC-MIG-001 | **Given** A completed import, **when** the same file is imported again, **then** no duplicate product, SKU, or stock results. | FR-MIG-003; NFR-REL-002 | BR-CAT-004, BR-MIG-004, BR-PAY-007, BR-SAL-011; rules: RULE-SKU-002; BAC-12, BAC-29 | AT | R1. Defined, not executed |
| AC-PAY-001 | UC-PAY-001 | **Given** an order awaiting payment and a payment simulator, **when** the same confirmation arrives twice, concurrently, and out of order, **then** the order is paid once with one payment record; its state never moves back. | FR-PAY-006; NFR-INT-014, NFR-REL-009 | BR-PAY-007, BR-PAY-008, BR-RET-008, BR-SAL-011; rules: RULE-PAY-008, RULE-PAY-009; BAC-12, BAC-19 | CT, IT | R1. Defined, not executed; depends on UBD-11 |
| AC-PAY-002 | UC-PAY-003 | **Given** A paid order with a refundable amount, **when** two refunds whose sum exceeds it are executed concurrently, and one is executed twice, **then** the refundable amount is never exceeded; each refund executes once. | FR-PAY-020; NFR-INT-014 | BR-PAY-007, BR-PAY-008, BR-RET-008; rules: RULE-PRI-015, RULE-REF-005, RULE-REF-006, RULE-REF-010; BAC-12, BAC-19 | CT | R1. Defined, not executed |
| AC-PAY-003 | UC-PAY-003 | **Given** A refund request, **when** the approver tries to execute it, **then** execution is refused; another authorized person executes it once. | FR-PAY-019; NFR-SEC-017 | BR-RET-003, BR-RET-004, BR-SEC-002, BR-SEC-005, BR-SEC-008; rules: RULE-REF-001, RULE-REF-002, RULE-REF-004, RULE-REF-005; BAC-19, BAC-23, BAC-40 | ST | R1. Defined, not executed; depends on UBD-44 |
| AC-PAY-004 | UC-PAY-001 | **Given** A payment simulator, **when** a payment fails and another is confirmed without verification, **then** neither order becomes Paid. | FR-PAY-003, FR-PAY-007; NFR-INT-015 | BR-PAY-004 to BR-PAY-006, BR-PAY-009, BR-RET-004; rules: RULE-NOT-003, RULE-PAY-002 to RULE-PAY-005, RULE-PAY-010; BAC-12, BAC-13, BAC-19, BAC-26 | IT | R1. Defined, not executed |
| AC-PAY-005 | UC-PAY-004 | **Given** amounts with many decimal places, **when** totals are calculated and rates later change, **then** results are exact decimals with currency; recorded rates are unchanged. | FR-PAY-026; NFR-INT-013 | BR-CUR-006 to BR-CUR-008, BR-ORD-007; rules: RULE-CUR-007, RULE-CUR-013, RULE-PRI-016; BAC-07, BAC-14, BAC-26 | AT | R1. Defined, not executed |
| AC-PAY-006 | UC-PAY-002 | **Given** an order with a pending payment, **when** staff try to dispatch or hand it over, **then** release is refused while payment is pending. | FR-PAY-010 | BR-PAY-004; rules: RULE-PAY-012, RULE-PAY-017; BAC-12 | AT | R1. Defined, not executed |

---

## 5. Functional Acceptance Criteria

| ID | Use case | Criterion | Requirements | Business sources | Method | Release, status, dependencies |
|---|---|---|---|---|---|---|
| AC-SEC-001 | UC-ACC-001 | **Given** an account exists for the address a@example.test, **when** a visitor registers with a@example.test and, separately, with a new address, **then** the first attempt creates no account and its response does not state that the address is registered; the second creates an account that can sign in. | FR-ACC-001; NFR-SEC-004 | BR-CUS-001, BR-CUS-003, BR-CUS-005, BR-CUS-008, BR-SEC-010; rules: RULE-CUS-001, RULE-CUS-002, RULE-CUS-010, RULE-GST-002; BAC-04, BAC-05, BAC-06, BAC-32 | AT, ST | R1. Defined, not executed |
| AC-SEC-002 | UC-ACC-001 | **Given** test accounts with known passwords, **when** the stored credential records are inspected, **then** only salted adaptive hashes with a recorded work factor are found; no password is recoverable. | FR-ACC-001; NFR-SEC-001 | BR-CUS-001, BR-CUS-003, BR-CUS-005, BR-SEC-003; rules: RULE-CUS-001, RULE-CUS-002, RULE-CUS-010, RULE-GST-002; BAC-04, BAC-05, BAC-32 | IN, ST | R1. Defined, not executed |
| AC-SEC-004 | UC-ACC-002 | **Given** one existing and one non-existent account, **when** wrong credentials are submitted repeatedly for each, **then** both receive the same message and status; after the limit in TGT-17 further attempts are delayed; a security event is recorded; the account is not locked permanently. | FR-ACC-003; NFR-SEC-004, NFR-SEC-005 | BR-CUS-001, BR-CUS-008, BR-SEC-003, BR-SEC-006, BR-SEC-010; rules: RULE-CUS-001, RULE-CUS-004; BAC-05, BAC-06, BAC-24, BAC-32 | ST | R1. Defined, not executed; depends on TGT-17 |
| AC-SEC-012 | UC-STA-002 | **Given** A signed-in staff member, **when** the account is deactivated by an administrator, **then** the staff member's next request is refused. | FR-STA-002; NFR-SEC-012 | BR-ADM-008, BR-SEC-003, BR-SEC-010; rules: RULE-AUT-003, RULE-AUT-004; BAC-06, BAC-23, BAC-32 | AT | R1. Defined, not executed |
| AC-SEC-013 | UC-STA-004 | **Given** an oversight arrangement configured by the Business Owner for one operation type, **when** an operation proceeds under it, **then** the use appears in the Business Owner's oversight report with who acted; without the arrangement the same operation is refused. | FR-STA-008 | BR-SEC-002; rules: RULE-AUT-007; BAC-40 | AT | R1. Defined, not executed; depends on UBD-43 |
| AC-SEC-018 | UC-ACC-002 | **Given** test runs of sign-in, recovery, guest verification, and pickup, **when** logs, analytics, error reports, and responses are scanned, **then** no password, session credential, verification code, recovery token, or pickup code appears outside its intended flow. | FR-ACC-004; NFR-SEC-003, NFR-PRV-004 | BR-CUS-001, BR-CUS-008, BR-SEC-003; rules: RULE-CUS-005, RULE-GST-006; BAC-05, BAC-06, BAC-32 | IN, AT | R1. Defined, not executed |
| AC-SEC-019 | — | **Given** all forms and staff content fields, **when** injection, script, and cross-site request forgery payloads are submitted, **then** no payload executes or changes data; error responses show no internal detail. | NFR-SEC-018, NFR-SEC-019, NFR-SEC-020, NFR-SEC-024 | BR-LOC-004, BR-SAL-001, BR-SAL-005, BR-SEC-003, BR-SEC-010; BAC-02, BAC-06, BAC-07, BAC-32 | ST | R1. Defined, not executed |
| AC-PRV-001 | UC-SPT-002 | **Given** staff with and without PG-CUS, **when** each opens a customer record and an order list, **then** only PG-CUS staff see full details; lists mask contact details; each full-record opening is audited. | FR-STA-009; NFR-PRV-003 | BR-SEC-003, BR-SEC-004; rules: RULE-AUT-010; BAC-32 | AT | R1. Defined, not executed |
| AC-PRV-002 | UC-ACC-003 | **Given** A customer with two orders and an active session, **when** the customer closes the account and a visitor then registers with the same address, **then** sessions end; sign-in is refused; the orders remain for authorized staff; the address stays reserved until the lifecycle policy is decided. | FR-ACC-013; NFR-PRV-005, NFR-PRV-006 | BR-CUS-001, BR-CUS-005; rules: RULE-CUS-009; BAC-05, BAC-32 | AT | R1. Defined, not executed; depends on UBD-29 |
| AC-PRV-004 | UC-ACC-003 | **Given** a customer profile with a saved address, **when** the customer edits the address and a PG-CUS staff member corrects a detail, **then** both changes are saved; orders already placed keep their original address; the staff correction is audited with previous and new values. | FR-ACC-005, FR-ACC-006, FR-ADM-004; NFR-PRV-007 | BR-ADM-007, BR-CUS-006, BR-CUS-010; rules: RULE-AUT-010, RULE-CUS-006, RULE-CUS-007, RULE-DAT-004; BAC-05, BAC-28 | AT | R1. Defined, not executed |
| AC-CAT-001 | UC-CAT-002 | **Given** A product with size and colour options, **when** variants are created, one with a SKU already in use, **then** each sellable variant has exactly one unique SKU; the duplicate is refused. | FR-CAT-004, FR-CAT-010; NFR-INT-012 | BR-CAT-003 to BR-CAT-005, BR-CAT-011, BR-CUR-008, BR-INV-003, BR-INV-006, BR-ORD-002, BR-PAY-005, BR-PAY-011, BR-SAL-006; rules: RULE-CART-002, RULE-CAT-004, RULE-CAT-011, RULE-CAT-012, RULE-DAT-001, RULE-INV-003, RULE-PRI-003, RULE-SKU-001 to RULE-SKU-006, RULE-SKU-009; BAC-01, BAC-07, BAC-08, BAC-13, BAC-21, BAC-26, BAC-29, BAC-35 | AT | R1. Defined, not executed |
| AC-CAT-003 | UC-CAT-001 | **Given** A product with past orders, **when** staff archive it, **then** it is no longer shown or orderable; its history and past orders are unchanged; it cannot be deleted. | FR-CAT-006, FR-CAT-009; NFR-INT-016 | BR-CAT-001, BR-CAT-002, BR-CAT-007, BR-INV-006, BR-ORD-006, BR-PAY-010, BR-PAY-011; rules: RULE-CAT-002, RULE-CAT-003, RULE-CAT-008 to RULE-CAT-010, RULE-SKU-011; BAC-01, BAC-14, BAC-21, BAC-26 | AT | R1. Defined, not executed |
| AC-CAT-004 | UC-CAT-002 | **Given** an order placed at the old price, **when** the price changes, **then** the change is audited; the order keeps its original price and details. | FR-CAT-011, FR-ORD-002; NFR-INT-011 | BR-ADM-002, BR-CUR-001, BR-CUR-006, BR-ORD-007, BR-SAL-005, BR-SEC-005, BR-SEC-007; rules: RULE-CUR-007, RULE-CUR-011, RULE-CUS-007, RULE-LOC-007, RULE-ORD-004 to RULE-ORD-007, RULE-PRI-001, RULE-PRI-003 to RULE-PRI-005, RULE-PRI-014, RULE-SKU-007, RULE-SKU-012; BAC-01, BAC-03, BAC-07, BAC-14, BAC-23, BAC-24 | AT | R1. Defined, not executed |
| AC-CAT-005 | UC-CAT-003 | **Given** long Khmer and English product texts, **when** they are saved and published, **then** both are shown complete and unaltered in their languages. | FR-LOC-006, FR-LOC-003; NFR-LOC-003 | BR-CAT-008, BR-LOC-004; rules: RULE-LOC-003, RULE-LOC-004, RULE-LOC-012; BAC-02 | AT | R1. Defined, not executed |
| AC-CAT-006 | UC-SHP-002 | **Given** A published product whose only SKU has 0 available, **when** a customer opens it and tries to add it to the cart, **then** it is shown with an out-of-stock indicator and cannot be added. | FR-STO-005 | BR-CAT-005, BR-CAT-011, BR-INV-003; rules: RULE-CAT-011, RULE-CAT-012, RULE-INV-003; BAC-01, BAC-08, BAC-35 | AT | R1. Defined, not executed |
| AC-CAT-007 | UC-SHP-001 | **Given** published products in several categories, **when** a customer browses, searches in Khmer and English, filters, and sorts, **then** only published matching products are listed with price and availability. | FR-STO-001, FR-STO-002, FR-STO-003 | BR-CAT-002, BR-CAT-009, BR-SAL-001; rules: RULE-CAT-002, RULE-LOC-001, RULE-SKU-005; BAC-01, BAC-07 | AT | R1. Defined, not executed |
| AC-INV-015 | UC-ADM-001 | **Given** SKUs above and below their low-stock level, **when** inventory staff open stock visibility, **then** current quantities are shown and low-stock SKUs are identified. | FR-INV-005, FR-INV-006 | BR-ADM-003, BR-INV-003, BR-INV-011; rules: RULE-INV-006, RULE-INV-015, RULE-INV-020, RULE-INV-023; BAC-08, BAC-21, BAC-27 | AT | R1. Defined, not executed |
| AC-INV-016 | UC-PAY-002 | **Given** an accepted cash-on-delivery order and a pay-at-pickup order, **when** time passes beyond any online payment period, **then** their reservations are not released automatically. | FR-INV-020 | BR-INV-004; rules: RULE-RSV-009, RULE-RSV-013; BAC-09 | AT | R1. Defined, not executed |
| AC-RCV-001 | UC-INV-001 | **Given** goods arrive from a recorded source, **when** staff record a receipt with counted quantities, **then** sellable stock rises by the counted quantities; the receipt shows source, person, and time. | FR-SUP-001, FR-SUP-002, FR-SUP-003 | BR-INV-007, BR-SUP-002, BR-SUP-003; rules: RULE-INV-011, RULE-SUP-001 to RULE-SUP-003; BAC-20 | AT | R1. Defined, not executed |
| AC-RCV-003 | UC-INV-001 | **Given** an expected quantity of 12, **when** 10 are counted, **then** a receiving discrepancy of 2 is recorded; stock rises by 10. | FR-SUP-004 | BR-INV-007; rules: RULE-SUP-004; BAC-20 | AT | R1. Defined, not executed |
| AC-CHK-001 | UC-CHK-002 | **Given** A visitor not signed in, **when** the visitor completes checkout, **then** an order is placed without creating an account. | FR-ACC-008, FR-CHK-006 | BR-CUS-002, BR-SAL-003, BR-SAL-004; rules: RULE-CHK-001, RULE-GST-001, RULE-GST-003; BAC-04, BAC-05 | AT | R1. Defined, not executed |
| AC-CHK-002 | UC-CHK-001 | **Given** A signed-in customer with saved details, **when** checkout starts, **then** saved contact details and addresses are offered. | FR-CHK-007 | BR-CUS-003, BR-CUS-005, BR-LOC-007; rules: RULE-CHK-002, RULE-CUS-010, RULE-GST-002, RULE-LOC-010; BAC-04, BAC-05, BAC-10, BAC-32 | AT | R1. Defined, not executed |
| AC-CHK-003 | UC-CHK-001 | **Given** A cart with two lines, **when** the customer reviews and confirms, **then** an itemized total and its currency are shown, and the confirmed order matches it exactly. | FR-CHK-013, FR-ORD-002; NFR-INT-011 | BR-CUR-005, BR-CUR-006, BR-ORD-007, BR-SAL-008; rules: RULE-CHK-009, RULE-CUR-007, RULE-CUR-011, RULE-CUR-014, RULE-CUS-007, RULE-LOC-007, RULE-ORD-004 to RULE-ORD-007, RULE-PRI-005, RULE-PRI-009 to RULE-PRI-011, RULE-PRI-014, RULE-SKU-012; BAC-03, BAC-07, BAC-14 | AT | R1. Defined, not executed |
| AC-CHK-004 | UC-SHP-004 | **Given** A cart whose price changed after it was filled, **when** the customer places the order, **then** placement stops and shows the new total for confirmation. | FR-CHK-015, FR-CHK-003 | BR-CUR-007, BR-SAL-005, BR-SAL-008, BR-SAL-013; rules: RULE-CART-008, RULE-CART-009, RULE-CHK-008, RULE-CUR-010, RULE-PRI-002, RULE-PRI-006 to RULE-PRI-008; BAC-07, BAC-26, BAC-37 | AT | R1. Defined, not executed |
| AC-CHK-009 | UC-CHK-001 | **Given** release 1, **when** checkout is inspected, **then** no discount or coupon can be applied. | FR-CHK-020 | BR-SAL-005, BR-SAL-012; rules: RULE-PRM-001; BAC-07 | IN | R1. Defined, not executed |
| AC-ORD-004 | UC-ORD-001 | **Given** several orders, **when** staff and the customer view them, **then** each has a unique reference; order, payment, and fulfillment states are shown separately. | FR-ORD-001, FR-ORD-006 | BR-CAT-004, BR-ORD-002, BR-ORD-004, BR-PAY-005, BR-PAY-006, BR-SAL-007; rules: RULE-DAT-001, RULE-ORD-001, RULE-ORD-009, RULE-PAY-005, RULE-REF-008; BAC-07, BAC-13, BAC-26, BAC-29 | AT | R1. Defined, not executed |
| AC-ORD-006 | UC-ORD-001 | **Given** an order taken through several states, **when** its history is opened, **then** each change shows the state, time, and who or what caused it. | FR-ORD-007 | BR-ORD-003, BR-SEC-006; rules: RULE-AUD-001, RULE-ORD-010; BAC-13, BAC-24 | AT | R1. Defined, not executed |
| AC-ORD-008 | UC-SPT-002 | **Given** orders across several periods, **when** staff search by reference, customer, and state, **then** matching orders are found and none has been deleted. | FR-ORD-010, FR-ORD-012 | BR-ADM-004, BR-ORD-006, BR-ORD-008; rules: RULE-ORD-008, RULE-ORD-013, RULE-ORD-016; BAC-13, BAC-14, BAC-15 | AT | R1. Defined, not executed |
| AC-ORD-009 | UC-INV-005 | **Given** order exceptions from a discrepancy and a failed delivery, **when** the exception list is opened, **then** both appear until resolved with a recorded decision. | FR-ORD-011 | BR-ORD-010; rules: RULE-ORD-015; BAC-17 | AT | R1. Defined, not executed |
| AC-DLV-004 | UC-FUL-004 | **Given** an order Out for delivery, **when** delivery is confirmed twice, **then** the order is Delivered once; no stock changes. | FR-DLV-007, FR-ORD-008 | BR-FUL-007, BR-ORD-009, BR-PAY-002; rules: RULE-DLV-008, RULE-DLV-009, RULE-ORD-012, RULE-PAY-014; BAC-11, BAC-15, BAC-16 | AT | R1. Defined, not executed |
| AC-DLV-008 | UC-FUL-003 | **Given** A delivery order, **when** it is dispatched and delivered, **then** the customer is notified of each event; progress is visible to staff. | FR-NOT-004, FR-DLV-006 | BR-FUL-006, BR-NOT-004; rules: RULE-DLV-007, RULE-NOT-005; BAC-15, BAC-25 | AT | R1. Defined, not executed |
| AC-DLV-009 | UC-FUL-001 | **Given** A delivery order, **when** staff record preparation and packing, **then** the fulfillment state advances through the allowed steps. | FR-DLV-002, FR-DLV-012 | BR-ADM-006, BR-FUL-003, BR-FUL-004; rules: RULE-DLV-003 to RULE-DLV-005, RULE-PUP-009; BAC-15 | AT | R1. Defined, not executed |
| AC-PUP-001 | UC-CHK-005, UC-FUL-006 | **Given** A packed pickup order, **when** staff mark it ready, **then** a code unique among open pickup orders is generated and the customer is notified. | FR-PUP-001, FR-PUP-003, FR-PUP-004, FR-PUP-005, FR-NOT-005 | BR-FUL-002, BR-FUL-008 to BR-FUL-010, BR-NOT-005, BR-SEC-010; rules: RULE-PAY-017, RULE-PUP-001 to RULE-PUP-005, RULE-PUP-007, RULE-PUP-013; BAC-06, BAC-16 | AT | R1. Defined, not executed |
| AC-PUP-006 | UC-FUL-008 | **Given** several uncollected orders, **when** staff open the list, send a reminder, and record a review decision, **then** orders are listed by waiting time; the reminder is recorded with sender; a cancellation decision releases the reservation once. | FR-PUP-009, FR-PUP-011, FR-PUP-012 | BR-FUL-013; rules: RULE-PUP-010, RULE-RSV-014; BAC-17 | AT | R1. Defined, not executed |
| AC-PUP-008 | UC-FUL-006 | **Given** A ready order, **when** another customer, a staff member without PG-PUP, and the logs are checked, **then** the code is visible only to the order's customer and permitted staff and never in logs. | FR-PUP-005; NFR-SEC-034, NFR-PRV-004 | BR-CUS-008, BR-FUL-010, BR-SEC-003, BR-SEC-010; rules: RULE-PUP-007, RULE-PUP-013; BAC-06, BAC-16, BAC-32 | ST | R1. Defined, not executed |
| AC-RET-005 | UC-RET-001 | **Given** A return with a decision, **when** support staff open the order, **then** the return and any refund history are visible. | FR-RET-012 | BR-RET-007; rules: RULE-REF-014, RULE-RET-008; BAC-19 | AT | R1. Defined, not executed |
| AC-SPT-001 | UC-SPT-001 | **Given** configured contact channels, **when** a customer submits the contact form, **then** the inquiry is recorded and confirmed in the customer's language; channels are shown. | FR-SPT-001, FR-SPT-002 | BR-CUS-009; rules: RULE-CUS-013; BAC-28 | AT | R1. Defined, not executed |
| AC-SPT-002 | UC-SPT-002 | **Given** open inquiries, **when** a representative finds, answers, and closes one, **then** its status and reply are recorded. | FR-SPT-003 | BR-ADM-007, BR-CUS-009; rules: RULE-AUT-010, RULE-CUS-013; BAC-28 | AT | R1. Defined, not executed |
| AC-SPT-003 | UC-SPT-001 | **Given** rate limits configured, **when** the form is submitted repeatedly from one source, **then** excess submissions are refused without affecting others. | FR-SPT-001; NFR-SEC-023 | BR-CUS-008, BR-CUS-009, BR-SEC-010; rules: RULE-CUS-013; BAC-06, BAC-28 | ST | R1. Defined, not executed |
| AC-CFG-001 | UC-ADM-003 | **Given** A staff member with PG-SET, **when** the service area and an estimate are changed, and an invalid value is entered, **then** valid changes apply without a software release and are audited with previous and new values; the invalid value is refused; technical settings are not offered. | FR-ADM-005; NFR-CFG-001, NFR-CFG-003, NFR-CFG-004 | BR-ADM-009, BR-CAT-002, BR-CUS-009, BR-FUL-015, BR-SEC-006, BR-SEC-007; rules: RULE-AUT-013; BAC-01, BAC-24, BAC-28, BAC-41 | AT | R1. Defined, not executed |
| AC-NOT-001 | UC-CHK-003 | **Given** an order placed in Khmer, **when** placement completes, **then** one confirmation is sent, in Khmer. | FR-NOT-001, FR-NOT-009, FR-NOT-011 | BR-CUS-007, BR-LOC-008, BR-NOT-001, BR-NOT-003; rules: RULE-LOC-006, RULE-LOC-007, RULE-NOT-001, RULE-NOT-006; BAC-25 | AT | R1. Defined, not executed |
| AC-NOT-004 | UC-ORD-001 | **Given** A signed-in customer, **when** an order event occurs, **then** an in-app notification appears. | FR-NOT-007 | BR-NOT-009; rules: RULE-NOT-010; BAC-25 | AT | R1. Defined, not executed |
| AC-NOT-005 | UC-CAN-001 | **Given** orders that are confirmed, cancelled, and expired, **when** each event occurs, **then** one notification per event is sent, the cancellation with its reason. | FR-NOT-003 | BR-NOT-003, BR-NOT-006; rules: RULE-CAN-009, RULE-NOT-004; BAC-18, BAC-25 | AT | R1. Defined, not executed |
| AC-RPT-001 | UC-ADM-001 | **Given** staff with and without PG-RPT, **when** each requests a report, **then** only PG-RPT staff receive it. | FR-ADM-010; NFR-SEC-014 | BR-SAL-005, BR-SEC-001, BR-SEC-004, BR-SEC-005, BR-SEC-008, BR-SEC-009; rules: RULE-AUT-010; BAC-07, BAC-23, BAC-27, BAC-32 | AT, ST | R1. Defined, not executed |
| AC-RPT-002 | UC-ADM-001 | **Given** orders, stock, and exceptions in test data, **when** the overview and operational reports are opened, **then** they show counts that agree with the underlying records. | FR-ADM-002, FR-ADM-006 | BR-ADM-010, BR-INV-016, BR-RPT-002, BR-RPT-004 to BR-RPT-007; rules: RULE-CAN-008, RULE-DLV-011, RULE-INV-006, RULE-INV-007, RULE-INV-023, RULE-ORD-009, RULE-PUP-010, RULE-RET-008; BAC-27, BAC-30 | AT | R1. Defined, not executed |
| AC-RPT-005 | UC-ADM-001 | **Given** approved content for the performance summary, **when** the Business Owner opens it, **then** it shows the approved measures for the chosen period. | FR-ADM-008 | BR-RPT-008; BAC-27 | AT | R1. Defined, not executed |
| AC-AUD-003 | UC-STA-004 | **Given** A completed sensitive operation, **when** its record is opened, **then** requester, approver, executor, times, and reasons are shown. | FR-STA-007, FR-STA-011 | BR-SEC-002, BR-SEC-005; rules: RULE-AUD-003, RULE-AUD-004, RULE-AUT-005, RULE-AUT-006, RULE-AUT-015, RULE-REF-002; BAC-23, BAC-40 | AT | R1. Defined, not executed |
| AC-AUD-004 | UC-ADM-002 | **Given** failed sign-ins and refused operations in test, **when** a reviewer opens security events and follows a correlation identifier, **then** each event is listed and traceable to its request. | NFR-OBS-005, NFR-OBS-001 | BR-ORD-010, BR-SEC-006; BAC-17, BAC-24 | DM | R1. Defined, not executed |
| AC-LOC-001 | UC-LOC-001 | **Given** A first-time visitor, **when** the visitor arrives, switches to English mid-checkout, and returns later, **then** Khmer is shown first; the switch keeps the place and the cart; the choice persists and is stored with the order. | FR-LOC-001, FR-LOC-002; NFR-LOC-004 | BR-CUS-007, BR-CUS-015, BR-LOC-001 to BR-LOC-003, BR-LOC-008; rules: RULE-LOC-001, RULE-LOC-002, RULE-LOC-008; BAC-02, BAC-25, BAC-43 | AT | R1. Defined, not executed; depends on UBD-54 |
| AC-LOC-002 | UC-LOC-001 | **Given** product and interface texts with Khmer subscript consonants, **when** a Khmer reader reviews them on each supported platform, **then** text renders correctly without missing glyphs. | FR-LOC-010; NFR-LOC-001, NFR-LOC-002 | BR-LOC-001, BR-LOC-002, BR-LOC-006; rules: RULE-LOC-013; BAC-02 | UT, IN | R1. Defined, not executed |
| AC-LOC-003 | UC-LOC-001 | **Given** A product with English text only, **when** it is viewed in Khmer, **then** the missing translation is indicated, not silently replaced. | FR-LOC-004 | BR-LOC-004; rules: RULE-LOC-005; BAC-02 | AT | R1. Defined, not executed |
| AC-LOC-004 | UC-LOC-001 | **Given** A customer using English, **when** an error occurs and a notification is sent, **then** both are in English with consistent terms. | FR-LOC-005, FR-NOT-009; NFR-LOC-005 | BR-CUS-007, BR-LOC-004, BR-LOC-008; rules: RULE-LOC-003, RULE-LOC-006, RULE-LOC-007; BAC-02, BAC-25 | AT | R1. Defined, not executed |
| AC-LOC-005 | UC-ORD-001 | **Given** an order placed just before midnight Cambodia time, **when** its dates are shown, **then** dates and times are in Cambodia time in the selected language's format. | NFR-LOC-007 | BR-LOC-001; BAC-02 | AT | R1. Defined, not executed |
| AC-LOC-006 | UC-STA-001 | **Given** staff tasks, **when** staff complete them, **then** the dashboard is fully usable in English; interface text is held outside program logic. | FR-LOC-009; NFR-LOC-008 | BR-LOC-009; rules: RULE-LOC-011; BAC-36 | AT, IN | R1. Defined, not executed |
| AC-LOC-008 | UC-CHK-002 | **Given** cambodian phone numbers and addresses, **when** they are entered at checkout, **then** valid local formats are accepted and invalid ones refused. | FR-LOC-008 | BR-LOC-007; rules: RULE-LOC-010; BAC-10 | AT | R1. Defined, not executed |
| AC-ACC-001 | — | **Given** critical journeys in Khmer and English, **when** automated checks run on every build and manual keyboard and screen reader testing runs before launch, **then** findings against WCAG 2.2 AA are recorded and tracked; no conformance is claimed. | NFR-ACC-001, NFR-ACC-013 | BR-CUS-015; BAC-43 | AXT | R1. Defined, not executed |
| AC-ACC-002 | — | **Given** every page type, **when** it is operated by keyboard alone, **then** every function is reachable; focus is visible, enters and leaves dialogs correctly. | NFR-ACC-002, NFR-ACC-011 | BR-CUS-015; BAC-43 | AXT | R1. Defined, not executed |
| AC-ACC-003 | UC-CHK-001 | **Given** checkout, registration, and staff forms, **when** they are completed with a screen reader and with errors, **then** labels are announced; errors identify the field and the correction. | NFR-ACC-003, NFR-ACC-004 | BR-CUS-015; BAC-43 | AXT | R1. Defined, not executed |
| AC-ACC-004 | — | **Given** status displays and text, **when** contrast and meaning are checked, **then** contrast meets the AA criteria; no status relies on colour alone. | NFR-ACC-006, NFR-ACC-008 | BR-CUS-015; BAC-43 | AXT | R1. Defined, not executed |
| AC-ACC-005 | — | **Given** storefront pages, **when** text is enlarged and the width narrowed, **then** content reflows without loss; touch targets meet the AA size criterion. | NFR-ACC-010, NFR-ACC-012 | BR-CUS-015, BR-CUS-016; BAC-42, BAC-43 | AXT | R1. Defined, not executed |
| AC-ACC-006 | UC-CHK-003 | **Given** the proposed browser policy and screen sizes, **when** a purchase and the main staff tasks are completed on a phone, a tablet, and a desktop, **then** each completes; the dashboard adapts to each size. | NFR-USA-001, NFR-USA-002, NFR-CMP-001, NFR-CMP-002 | BR-ADM-011, BR-CUS-016; BAC-42 | AT, UT | R1. Defined, not executed |
| AC-AVL-002 | UC-CHK-003 | **Given** search, notifications, media, and reporting each made unavailable in turn, **when** customers browse and place orders, **then** ordering continues with reduced function. | NFR-AVL-004, NFR-REL-012 | BR-NOT-001, BR-NOT-008, BR-PAY-004, BR-RPT-001, BR-SAL-001; BAC-07, BAC-12, BAC-17, BAC-25, BAC-27 | IT | R1. Defined, not executed |
| AC-AVL-004 | — | **Given** planned maintenance, **when** maintenance starts during customer activity, **then** a message appears in both languages; no order is half-placed. | NFR-AVL-003 | BR-ADM-006, BR-ORD-006, BR-SAL-001; BAC-07, BAC-14, BAC-15 | DM | R1. Defined, not executed; depends on TGT-14 |
| AC-REC-002 | — | **Given** scheduled backups, **when** backups run and one is made to fail, **then** backups are encrypted and access-restricted; each is checked; the failure raises an alert. | NFR-REC-005, NFR-REC-006 | BR-INV-006, BR-ORD-006, BR-SEC-003, BR-SEC-004; BAC-14, BAC-21, BAC-32 | IN, MON | R1. Defined, not executed |
| AC-REC-005 | — | **Given** documented recovery procedures, **when** they are followed in a restoration test, **then** they are sufficient without other knowledge; the restore was authorized and recorded. | NFR-REC-008, NFR-REC-009 | BR-MIG-008, BR-MIG-010, BR-SEC-002, BR-SEC-005; BAC-23, BAC-31, BAC-34, BAC-40 | RT | R1. Defined, not executed |
| AC-DEP-001 | — | **Given** one source version, **when** it is built twice and deployed to test, **then** both builds are identical; the same automated process deploys it. | NFR-DEP-001, NFR-DEP-004 | — | IN | R1. Defined, not executed |
| AC-DEP-002 | — | **Given** A release with a failing migration, **when** it is deployed, **then** deployment stops and no migration is partly applied. | NFR-DEP-005, NFR-MNT-005 | BR-INV-006, BR-ORD-006, BR-PAY-011; BAC-14, BAC-21, BAC-26 | IT | R1. Defined, not executed |
| AC-DEP-003 | — | **Given** A new version that fails its health check, **when** it is deployed, **then** traffic stays on the previous version. | NFR-DEP-006 | BR-ADM-006, BR-SAL-001; BAC-07, BAC-15 | IT | R1. Defined, not executed |
| AC-DEP-005 | — | **Given** the repository and the test environment, **when** secret scanning runs and production credentials are tried in test, **then** no secret is found; no production credential works outside production. | NFR-SEC-029, NFR-SEC-030 | BR-SEC-003, BR-SEC-004; BAC-32 | IN, ST | R1. Defined, not executed |
| AC-DEP-007 | — | **Given** an isolated environment with payment, notification, and delivery simulators, **when** the automated suite runs, **then** it passes without production data or live providers; every critical rule has a passing test. | NFR-TST-001, NFR-TST-002 | — | AT | R1. Defined, not executed |

---

## 6. Proposed Engineering Target Criteria

These criteria measure against proposed targets. Meeting them will not mean the targets are business commitments; failing them requires either a fix or a revised, approved target.

| ID | Use case | Criterion | Requirements | Business sources | Method | Release, status, dependencies |
|---|---|---|---|---|---|---|
| AC-SEC-003 | UC-ACC-001 | **Given** password rules configured per TGT-21, **when** passwords shorter than the minimum, on the blocklist, and pasted from a password manager are submitted, **then** short and listed passwords are refused with the rule explained; pasted valid passwords are accepted; no composition rule is applied. | FR-ACC-001; NFR-SEC-002 | BR-CUS-001, BR-CUS-003, BR-CUS-005, BR-SEC-003; rules: RULE-CUS-001, RULE-CUS-002, RULE-CUS-010, RULE-GST-002; BAC-04, BAC-05, BAC-32 | AT | R1. Target proposed, not approved; not executed; depends on TGT-21 |
| AC-SEC-006 | UC-ACC-002 | **Given** A signed-in customer with a cart, **when** the session stays idle beyond the TGT-15 inactivity limit, **then** the next request requires sign-in and the cart is still present. | FR-ACC-003, FR-CHK-004; NFR-SEC-010 | BR-CUS-001, BR-SAL-005, BR-SAL-006, BR-SAL-013, BR-SEC-003, BR-SEC-010; rules: RULE-CART-007, RULE-CART-010, RULE-CART-011, RULE-CUS-001, RULE-CUS-004; BAC-05, BAC-06, BAC-07, BAC-08, BAC-32, BAC-37 | AT | R1. Target proposed, not approved; not executed; depends on TGT-15 |
| AC-SEC-007 | UC-STA-001 | **Given** A signed-in staff member, **when** the session stays idle beyond the TGT-16 limit, **then** the session ends; the next action requires sign-in. | FR-STA-001; NFR-SEC-011 | BR-ADM-001, BR-ADM-008, BR-SEC-001, BR-SEC-003, BR-SEC-010; rules: RULE-AUT-002; BAC-06, BAC-23, BAC-32 | AT | R1. Target proposed, not approved; not executed; depends on TGT-16 |
| AC-SEC-020 | UC-CAT-003 | **Given** upload limit per TGT-29, **when** an oversized file, a mislabelled file, and a script-bearing image are uploaded, **then** each is refused or neutralized; valid images are stored without embedded metadata. | FR-CAT-008; NFR-SEC-021 | BR-ADM-002, BR-CAT-006, BR-CAT-008, BR-CUS-015, BR-SAL-005, BR-SEC-003; rules: RULE-CAT-006, RULE-LOC-003; BAC-01, BAC-02, BAC-07, BAC-29, BAC-32, BAC-43 | ST | R1. Target proposed, not approved; not executed; depends on TGT-29 |
| AC-RPT-004 | UC-ADM-001 | **Given** WP-2 load with two concurrent report runs, **when** reports run during placement load, **then** order placement stays within TGT-04 and the report completes within TGT-07. | NFR-PER-005 | BR-RPT-001, BR-SAL-001; BAC-07, BAC-27 | PT | R1. Target proposed, not approved; not executed; depends on TGT-04, TGT-07 |
| AC-PER-001 | UC-SHP-001 | **Given** WP-2 on WP-D in the test environment, **when** browsing, search, and cart operations run, **then** server times meet TGT-01, TGT-02, and TGT-03, reported separately from network and rendering. | NFR-PER-001, NFR-PER-002 | BR-ADM-004, BR-SAL-001; BAC-07, BAC-13 | PT | R1. Target proposed, not approved; not executed; depends on TGT-01, TGT-02, TGT-03 |
| AC-PER-002 | UC-CHK-003 | **Given** WP-2 and WP-C, **when** orders are placed, **then** placement meets TGT-04 excluding provider time; error rate meets TGT-10; zero integrity violations. | NFR-PER-001, NFR-PER-007 | BR-ADM-004, BR-INV-004, BR-ORD-001, BR-SAL-001; BAC-07, BAC-09, BAC-13 | PT, CT | R1. Target proposed, not approved; not executed; depends on TGT-04, TGT-10 |
| AC-PER-003 | UC-SPT-002 | **Given** WP-2 on WP-D, **when** administrative searches and inventory and fulfillment operations run, **then** they meet TGT-05 and TGT-06. | NFR-PER-001 | BR-ADM-004, BR-SAL-001; BAC-07, BAC-13 | PT | R1. Target proposed, not approved; not executed; depends on TGT-05, TGT-06 |
| AC-PER-004 | UC-SHP-002 | **Given** mid-range phone and throttled mobile network profiles, **when** storefront pages are measured, **then** they meet TGT-08 and TGT-09. | NFR-PER-003, NFR-PER-004 | BR-ADM-004, BR-CUS-016, BR-SAL-001; BAC-07, BAC-13, BAC-42 | PT | R1. Target proposed, not approved; not executed; depends on TGT-08, TGT-09 |
| AC-PER-005 | UC-CHK-003 | **Given** WP-2 sustained, **when** the load runs, **then** TGT-12 and TGT-10 are met with no integrity violation. | NFR-PER-007, NFR-SCL-001 | BR-ADM-004, BR-INV-004, BR-ORD-001, BR-SAL-001; BAC-07, BAC-09, BAC-13 | PT | R1. Target proposed, not approved; not executed; depends on TGT-10, TGT-12 |
| AC-AVL-001 | — | **Given** production monitoring configured, **when** the platform operates after launch, **then** availability is measured against TGT-13 as an internal objective; it is not a business objective or a service level. | NFR-AVL-001, NFR-OBS-003 | BR-ADM-006, BR-SAL-001; BAC-07, BAC-15 | MON | R1. Target proposed, not approved; not executed; depends on UBD-48, TGT-13 |
| AC-REC-001 | — | **Given** A backup of a WP-D database, **when** a full restore is performed in the test environment, **then** service resumes within TGT-23; data loss is within TGT-22; integrity checks pass; time and results are recorded. | NFR-REC-001, NFR-REC-002, NFR-REC-007 | BR-INV-006, BR-ORD-006; BAC-14, BAC-21 | RT | R1. Target proposed, not approved; not executed; depends on UBD-48, TGT-22, TGT-23, TGT-26 |
| AC-REC-003 | — | **Given** product media, **when** media is restored, **then** loss is within TGT-27. | NFR-REC-003 | BR-INV-006, BR-ORD-006; BAC-14, BAC-21 | RT | R1. Target proposed, not approved; not executed; depends on TGT-27 |
| AC-DEP-004 | — | **Given** A failed release, **when** rollback or forward recovery is carried out, **then** service is restored within TGT-32. | NFR-DEP-007 | BR-MIG-010; BAC-34 | DM | R1. Target proposed, not approved; not executed; depends on TGT-32 |
| AC-DEP-006 | — | **Given** every build, **when** dependency and static analysis scans run, **then** results are recorded; no critical or high finding is open beyond TGT-30. | NFR-SEC-025, NFR-TST-007 | BR-SAL-005, BR-SEC-001, BR-SEC-003; BAC-07, BAC-23, BAC-32 | AN | R1. Target proposed, not approved; not executed; depends on TGT-30 |
| AC-DEP-008 | — | **Given** the development computer (TGT-28), **when** the core profile starts from the documentation, **then** it runs within TGT-28 and the tests run. | NFR-RES-001, NFR-DEP-002 | — | AN, DM | R1. Target proposed, not approved; not executed; depends on TGT-28 |

---

## 7. Conditional Acceptance Criteria

| ID | Use case | Criterion | Requirements | Business sources | Method | Release, status, dependencies |
|---|---|---|---|---|---|---|
| AC-SEC-005 | UC-ACC-002 | **Given** an account with a recorded contact detail, **when** recovery is requested, completed, and the token reused, **then** the challenge goes only to the recorded contact detail; the new password works; the old one and other sessions do not; reuse or expiry (TGT-19) is refused. | FR-ACC-004, FR-ACC-011; NFR-SEC-006 | BR-CUS-001, BR-CUS-008, BR-SEC-003, BR-SEC-010; rules: RULE-CUS-005, RULE-GST-006; BAC-05, BAC-06, BAC-32 | AT, ST | R1. Conditional; depends on UBD-25, TGT-19 |
| AC-SEC-014 | UC-ORD-002 | **Given** A guest order with a recorded contact detail, **when** the guest gives the reference and contact detail and enters the challenge received, **then** access is granted to that order only, for the period in TGT-18. | FR-ACC-009, FR-ACC-011; NFR-SEC-033 | BR-CUS-001, BR-CUS-008, BR-SEC-010; rules: RULE-CUS-005, RULE-CUS-008, RULE-GST-004 to RULE-GST-006; BAC-05, BAC-06 | AT, ST | R1. Conditional; depends on UBD-25, TGT-18 |
| AC-SEC-017 | UC-STA-001 | **Given** A second factor approved for staff with sensitive permission groups, **when** such a staff member signs in, **then** access requires the second factor. | FR-STA-001; NFR-SEC-008 | BR-ADM-001, BR-ADM-008, BR-SEC-001, BR-SEC-005; rules: RULE-AUT-002; BAC-23 | ST | R1. Conditional; depends on UBD-52 |
| AC-PRV-003 | UC-ACC-003 | **Given** an approved retention policy, **when** an authorized reduction of a customer's personal information is performed, **then** personal fields are removed or reduced; orders, payments, and refunds stay intact. | FR-ADM-011; NFR-PRV-008, NFR-PRV-009 | BR-CUS-005, BR-MIG-003, BR-ORD-006, BR-SEC-006; rules: RULE-AUD-008, RULE-DAT-003, RULE-DAT-007, RULE-GST-009; BAC-14, BAC-24, BAC-32 | DM | R1. Conditional; depends on UBD-29 |
| AC-CAT-002 | UC-CAT-001 | **Given** minimum product information approved by the business, **when** a product missing a required item is published, **then** publication is refused naming the missing item. | FR-CAT-007 | BR-CAT-007, BR-CAT-008; rules: RULE-CAT-005, RULE-CAT-007, RULE-LOC-004; BAC-01, BAC-02 | AT | R1. Conditional; depends on UBD-41 |
| AC-INV-010 | UC-INV-005 | **Given** sales hold approved by the business; a SKU with available stock, **when** the SKU is placed on hold while placements are in progress, **then** no reservation is created after the hold takes effect; the product shows as unavailable; existing reservations are unchanged; hold and release are audited. | FR-INV-024; NFR-INT-010 | BR-INV-008, BR-INV-012; rules: RULE-INV-016, RULE-INV-019; BAC-08, BAC-22 | CT, AT | R1. Conditional; depends on UBD-45 |
| AC-INV-018 | UC-PAY-001 | **Given** an online order expired and its stock resold, **when** a payment confirmation for it arrives late, **then** it becomes a financial exception; stock is not restored automatically; nothing is oversold. | FR-INV-023; NFR-REL-010 | BR-INV-005, BR-PAY-004, BR-PAY-009; rules: RULE-INV-002, RULE-RSV-015; BAC-08, BAC-12 | IT | R1. Conditional; depends on UBD-57 |
| AC-CHK-005 | UC-CHK-004 | **Given** A configured service area (Phnom Penh initially), **when** addresses inside and outside it are entered, **then** the outside address is refused for delivery and pickup is offered. | FR-CHK-009, FR-DLV-001 | BR-ADM-009, BR-FUL-001, BR-SAL-009; rules: RULE-AUT-013, RULE-CHK-003, RULE-CHK-004, RULE-DLV-001, RULE-DLV-002; BAC-10, BAC-15, BAC-24 | AT | R1. Conditional; depends on UBD-13 |
| AC-CHK-006 | UC-CHK-004 | **Given** delivery pricing not configured, **when** a delivery order is submitted, **then** it cannot be confirmed with an assumed charge. | FR-CHK-014; NFR-CFG-002 | BR-ADM-009, BR-CAT-002, BR-CUS-009, BR-FUL-015, BR-SAL-008; rules: RULE-CHK-010, RULE-PRI-012; BAC-01, BAC-07, BAC-24, BAC-28, BAC-41 | AT | R1. Conditional; depends on UBD-14 |
| AC-CHK-007 | UC-CHK-005 | **Given** estimates configured by staff, **when** the customer reviews delivery and pickup options, **then** the estimated times are shown and described as estimates. | FR-CHK-011, FR-DLV-014 | BR-FUL-015; rules: RULE-DLV-015, RULE-PUP-012; BAC-41 | AT | R1. Conditional; depends on UBD-63 |
| AC-CHK-008 | UC-SHP-004 | **Given** A cart and an approved retention period, **when** the session is interrupted and the customer returns, **then** the cart is restored, revalidated, and has held no stock. | FR-CHK-004, FR-CHK-005; NFR-USA-009 | BR-SAL-001, BR-SAL-005, BR-SAL-006, BR-SAL-013; rules: RULE-CART-007, RULE-CART-010, RULE-CART-011; BAC-07, BAC-08, BAC-37 | AT | R1. Conditional; depends on UBD-58 |
| AC-CHK-010 | UC-CHK-001 | **Given** approved, published policies, **when** a customer places an order, **then** the policies are linked and acceptance is recorded with the order. | FR-CHK-016, FR-STO-007 | BR-CUS-014; rules: RULE-CHK-012, RULE-CUS-012, RULE-LOC-003; BAC-33 | AT | R1. Conditional; depends on UBD-29 |
| AC-ORD-010 | UC-FUL-001 | **Given** A placed order, **when** a modification or partial fulfillment is attempted, **then** it is refused until the business decides otherwise. | FR-ORD-009 | BR-ORD-003, BR-ORD-008; rules: RULE-ORD-011, RULE-ORD-016, RULE-RSV-017; BAC-13, BAC-15 | AT | R1. Conditional; depends on UBD-56 |
| AC-DLV-001 | UC-FUL-002 | **Given** own and third-party delivery parties configured, **when** staff assign packed orders, **then** each order is assigned manually to one named party; reassignment before dispatch is recorded. | FR-DLV-003, FR-DLV-004 | BR-FUL-001, BR-FUL-005; rules: RULE-DLV-005, RULE-DLV-014; BAC-15 | AT | R1. Conditional; depends on UBD-12 |
| AC-DLV-007 | UC-FUL-005 | **Given** an approved attempt limit, **when** a further reschedule beyond it is attempted, **then** it is refused. | FR-DLV-009 | BR-FUL-012; rules: RULE-DLV-012; BAC-17 | AT | R1. Conditional; depends on UBD-19 |
| AC-RET-001 | UC-ORD-004, UC-RET-001 | **Given** A delivered order, **when** a return is requested and decided, **then** the request and the decision with its reason are recorded. | FR-RET-007, FR-RET-008 | BR-RET-001, BR-RET-002; rules: RULE-RET-001 to RULE-RET-004; BAC-33, BAC-39 | AT | R1. Conditional; depends on UBD-20 |
| AC-NOT-003 | UC-CHK-003 | **Given** approved external channels, **when** an order event occurs, **then** the notification is sent through the approved channel. | FR-NOT-008 | BR-CUS-007, BR-NOT-009; rules: RULE-GST-007, RULE-NOT-010; BAC-25 | IT | R1. Conditional; depends on UBD-25 |
| AC-REC-004 | — | **Given** A restore to an earlier point, **when** recovery completes, **then** payments and orders after the restore point are identified from provider and notification records before ordering reopens. | NFR-REC-010 | BR-ORD-006, BR-PAY-010, BR-RPT-009; BAC-14, BAC-26 | RT | R1. Conditional; depends on UBD-11, UBD-46 |
| AC-MIG-003 | UC-MIG-001 | **Given** approved opening stock and an approved allocation plan, **when** the initial online allocation is set, **then** it is recorded by movements and the equation holds. | FR-MIG-005 | BR-MIG-006; rules: RULE-INV-025; BAC-22 | AT | R1. Conditional; depends on UBD-61 |
| AC-MIG-006 | UC-MIG-001 | **Given** A decision to migrate historical or customer data, **when** it is migrated, **then** it is validated and reported like the catalog. | FR-MIG-009 | BR-MIG-003, BR-MIG-011; rules: RULE-CUS-010, RULE-DAT-006 | AT | R1. Conditional; depends on UBD-04 |
| AC-PAY-011 | UC-PAY-005 | **Given** reconciliation responsibility decided, **when** a period is reconciled, **then** online, cash, pickup payments, and refunds reconcile against orders. | FR-PAY-015 | BR-PAY-010, BR-PAY-012, BR-RPT-009, BR-SEC-004; rules: RULE-AUT-009, RULE-FIN-001 to RULE-FIN-004, RULE-FIN-010, RULE-FIN-011; BAC-26, BAC-32 | AT | R1. Conditional; depends on UBD-46 |
| AC-PAY-012 | UC-PAY-002 | **Given** approved handover procedures, **when** cash on delivery and pay-at-pickup payments are recorded, **then** each payment is recorded once by an authorized person. | FR-PAY-011, FR-PAY-012 | BR-ADM-005, BR-PAY-012; rules: RULE-DLV-010, RULE-FIN-003, RULE-PAY-014, RULE-PAY-016; BAC-11, BAC-26 | AT | R1. Conditional; depends on UBD-47 |

---

## 8. Deferred Acceptance Criteria

| ID | Use case | Criterion | Requirements | Business sources | Method | Release, status, dependencies |
|---|---|---|---|---|---|---|
| AC-INV-017 | UC-PAY-001 | **Given** an unpaid online order with the conditional 15-minute period, **when** the period passes without verified payment, **then** the order expires and its reservations are released once. | FR-INV-019 | BR-INV-004, BR-PAY-009; rules: RULE-RSV-008 to RULE-RSV-010; BAC-09, BAC-12 | AT | R1. Deferred; depends on UBD-11, UBD-15 |
| AC-CAN-006 | UC-CAN-001 | **Given** A paid order, **when** it is cancelled, **then** a refund is started under the approved refund process. | FR-RET-006 | BR-ORD-005, BR-PAY-008; rules: RULE-CAN-004, RULE-CAN-005; BAC-18, BAC-19 | AT | R1. Deferred; depends on UBD-21 |
| AC-PUP-007 | UC-FUL-007 | **Given** A pay-at-pickup order, **when** collection is attempted before payment is recorded, **then** handover is refused until payment is recorded. | FR-PUP-007 | BR-FUL-011, BR-PAY-003; rules: RULE-PAY-015, RULE-PUP-008; BAC-11, BAC-16 | AT | R1. Deferred; depends on UBD-11, UBD-47 |
| AC-RPT-003 | UC-ADM-001 | **Given** sales and refunds in more than one currency, **when** a sales report is produced, **then** totals are shown per currency and never mixed. | FR-ADM-007, FR-PAY-028 | BR-CUR-007, BR-RPT-001, BR-RPT-003, BR-RPT-006; rules: RULE-CUR-017, RULE-FIN-005, RULE-REF-014; BAC-26, BAC-27 | AT | R1. Deferred; depends on UBD-59 |
| AC-LOC-007 | UC-PAY-004 | **Given** approved currency presentation, **when** prices are shown, **then** USD and KHR appear in the approved format. | FR-LOC-007; NFR-LOC-009 | BR-LOC-005; rules: RULE-LOC-009; BAC-03 | AT | R1. Deferred; depends on UBD-09, UBD-54 |
| AC-PAY-007 | UC-PAY-001 | **Given** A selected provider, **when** a customer chooses a payment method allowed for the fulfillment method and pays online, **then** the payment is verified before the order is Paid, the customer is notified once, and provider-specific criteria are defined after selection. | FR-PAY-002, FR-CHK-012, FR-NOT-002 | BR-NOT-002, BR-PAY-001, BR-PAY-004, BR-RET-004, BR-SAL-010; rules: RULE-CHK-007, RULE-NOT-002, RULE-PAY-001, RULE-PAY-002, RULE-PAY-019; BAC-11, BAC-12, BAC-19, BAC-25 | IT | R1. Deferred; depends on UBD-11 |
| AC-PAY-008 | UC-PAY-004 | **Given** an approved rate source and rounding, **when** KHR prices are shown, **then** each KHR price is the USD price converted at the controlled rate and rounded by the approved rule. | FR-PAY-023, FR-PAY-025 | BR-CUR-002 to BR-CUR-005, BR-CUR-007, BR-CUR-009; rules: RULE-CUR-001, RULE-CUR-002, RULE-CUR-005, RULE-CUR-006, RULE-CUR-008 to RULE-CUR-010; BAC-03, BAC-26 | AT | R1. Deferred; depends on UBD-07, UBD-09 |
| AC-PAY-009 | UC-PAY-003 | **Given** an approved refund mechanism, **when** a refund completes, **then** it is Completed only on confirmation that money was returned, and the customer is notified. | FR-PAY-021, FR-PAY-022, FR-NOT-006 | BR-NOT-007, BR-PAY-008, BR-RET-004; rules: RULE-CUR-015, RULE-REF-007 to RULE-REF-009, RULE-REF-011 to RULE-REF-013; BAC-19 | AT | R1. Deferred; depends on UBD-21 |
| AC-PAY-010 | UC-PAY-005 | **Given** approved tax and invoice requirements, **when** an order is placed, **then** tax and invoice behaviour follows the approved requirements. | FR-PAY-017 | BR-SAL-008; rules: RULE-FIN-009, RULE-PRI-013; BAC-07 | AT | R1. Deferred; depends on UBD-22, UBD-23 |

---

## 9. Commercial Launch Criteria

| ID | Use case | Criterion | Requirements | Business sources | Method | Release, status, dependencies |
|---|---|---|---|---|---|---|
| AC-LCH-001 | — | **Given** all other launch criteria met, **when** the launch decision is taken, **then** the Business Owner's launch approval is recorded. | — | BR-MIG-009; BAC-31 | IN | R1. Launch condition, not met; depends on UBD-28, UBD-36 |
| AC-LCH-002 | — | **Given** delivery, cancellation, return, and privacy policies, **when** launch is prepared, **then** each is approved and published. | FR-STO-007 | BR-CUS-014; rules: RULE-CUS-012, RULE-LOC-003; BAC-33 | IN | R1. Launch condition, not met; depends on UBD-20, UBD-29 |
| AC-LCH-003 | — | **Given** staff roles and procedures, **when** operational readiness is reviewed, **then** staff are trained and assigned; procedures are agreed; business acceptance testing is complete. | — | BR-MIG-007, BR-MIG-008, BR-MIG-012; BAC-31 | IN | R1. Launch condition, not met; depends on UBD-27, UBD-43, UBD-47 |
| AC-LCH-004 | — | **Given** the period after launch, **when** support arrangements are reviewed, **then** named support and technical maintenance arrangements are in place (operational, not a software test). | NFR-MNT-007, NFR-REC-008 | BR-MIG-008, BR-MIG-010; BAC-31, BAC-34 | IN | R1. Launch condition, not met; depends on UBD-48 |
| AC-LCH-005 | UC-MIG-001 | **Given** migration complete, **when** launch is prepared, **then** opening stock is counted, verified, and approved; the initial allocation is set; the verification report is accepted. | FR-MIG-006, FR-MIG-007 | BR-MIG-004, BR-MIG-006, BR-MIG-012; rules: RULE-AUD-004, RULE-DAT-005, RULE-INV-022; BAC-22, BAC-29, BAC-31 | IN | R1. Launch condition, not met; depends on UBD-05, UBD-61 |
| AC-LCH-006 | — | **Given** proposed targets, **when** the release gate is assessed, **then** every target is approved or replaced, and performance and restoration results are recorded against the approved values. | NFR-TST-008, NFR-TST-011 | BR-ADM-004, BR-ORD-006, BR-SAL-001; BAC-07, BAC-13, BAC-14 | IN | R1. Launch condition, not met; depends on UBD-34 |
| AC-LCH-007 | — | **Given** the release candidate, **when** an independent penetration test is completed, **then** no critical or high finding is open beyond TGT-30. | NFR-TST-007 | BR-SAL-005, BR-SEC-001, BR-SEC-003; BAC-07, BAC-23, BAC-32 | ST | R1. Launch condition, not met; depends on TGT-30 |
| AC-LCH-008 | — | **Given** the release candidate, **when** the accessibility assessment, Khmer review, and usability evaluation are completed, **then** findings are recorded with decisions; no conformance claim is made. | NFR-ACC-013, NFR-LOC-001, NFR-USA-010 | BR-CUS-015, BR-CUS-016, BR-LOC-001, BR-LOC-002, BR-LOC-004, BR-LOC-006, BR-SAL-001; BAC-02, BAC-07, BAC-42, BAC-43 | AXT, UT | R1. Launch condition, not met; depends on UBD-53 |
| AC-LCH-009 | — | **Given** the release candidate, **when** the release gate runs, **then** every critical rule test passes, migrations are verified, and release approval is recorded. | NFR-TST-002, NFR-TST-011 | BR-ORD-006; BAC-14 | IN | R1. Launch condition, not met |
| AC-LCH-010 | — | **Given** deferred payment, currency, refund, tax, and invoicing decisions, **when** launch is prepared, **then** each decision is made and its deferred criteria (AC-PAY-007 to AC-PAY-010, AC-INV-017, AC-RPT-003, AC-LOC-007, AC-CAN-006, AC-PUP-007) pass. | — | BAC-03, BAC-11, BAC-12, BAC-19, BAC-26 | IN | R1. Launch condition, not met; depends on UBD-07, UBD-09, UBD-11, UBD-21, UBD-22, UBD-23 |

---

## 10. Coverage

### 10.1 Negative and Exception Scenarios

| Negative or exception scenario | Acceptance criteria |
|---|---|
| Unauthorized staff operations | AC-SEC-008, AC-SEC-011 |
| Unauthorized guest order access | AC-SEC-015, AC-SEC-016 |
| Invalid pickup codes | AC-PUP-003 |
| Repeated pickup confirmation | AC-PUP-004 |
| Repeated dispatch confirmation | AC-DLV-003 |
| Insufficient stock | AC-INV-003 |
| Concurrent inventory operations | AC-INV-002, AC-INV-013 |
| Physical inventory discrepancies | AC-INV-008, AC-INV-009, AC-INV-010 |
| Cancellation during fulfillment | AC-CAN-003, AC-CAN-004 |
| Application interruption during order placement | AC-ORD-001, AC-ORD-003 |
| Notification provider failure | AC-NOT-002 |
| Invalid state transitions | AC-ORD-005 |
| Uninspected returned goods | AC-RET-002, AC-DLV-006 |
| Unauthorized self-approval | AC-SEC-010, AC-MIG-002, AC-PAY-003 |
| Duplicate financial events | AC-PAY-001, AC-PAY-002 |

### 10.2 Coverage Areas

| Coverage area | Acceptance criteria |
|---|---|
| Authentication and authorization | AC-SEC-001 to AC-SEC-020 |
| Customer privacy | AC-PRV-001 to AC-PRV-004 |
| Product and SKU management | AC-CAT-001 to AC-CAT-007 |
| Inventory allocation | AC-INV-005, AC-INV-006, AC-MIG-003 |
| Inventory reservations | AC-INV-004, AC-INV-012, AC-INV-016, AC-INV-017 |
| Inventory concurrency | AC-INV-002, AC-INV-013 |
| Stock movements | AC-INV-007, AC-INV-011, AC-INV-014 |
| Goods receiving | AC-RCV-001 to AC-RCV-003 |
| Checkout | AC-CHK-001 to AC-CHK-010 |
| Order consistency | AC-ORD-001, AC-ORD-004, AC-ORD-005, AC-ORD-007 |
| Duplicate operation prevention | AC-DLV-003, AC-ORD-002, AC-PAY-001, AC-PUP-004, AC-RCV-002 |
| Cancellation | AC-CAN-001 to AC-CAN-006 |
| Delivery | AC-DLV-001 to AC-DLV-009 |
| Store pickup | AC-PUP-001 to AC-PUP-008 |
| Returns | AC-RET-001 to AC-RET-005 |
| Customer support | AC-SPT-001 to AC-SPT-003 |
| Notifications | AC-NOT-001 to AC-NOT-005 |
| Reporting | AC-RPT-001 to AC-RPT-005 |
| Audit records | AC-AUD-001 to AC-AUD-004 |
| Localization | AC-LOC-001 to AC-LOC-008 |
| Accessibility | AC-ACC-001 to AC-ACC-006 |
| Performance | AC-PER-001 to AC-PER-005 |
| Availability | AC-AVL-001 to AC-AVL-004 |
| Backup and recovery | AC-REC-001 to AC-REC-005 |
| Deployment readiness | AC-DEP-001 to AC-DEP-008 |
| Data migration | AC-MIG-001 to AC-MIG-006 |

### 10.3 Business Acceptance Criteria

| BAC | Criterion | Acceptance criteria | Disposition |
|---|---|---|---|
| BAC-01 | Customers can browse categories, search, and view products with their variants, images, and availability. Auth… | AC-CAT-001 to AC-CAT-004, AC-CAT-006, AC-CAT-007, AC-CFG-001, AC-CFG-002, AC-CHK-006, AC-SEC-020 | Covered |
| BAC-02 | Customers can use the storefront in Khmer and in English, switch between them, and read correctly displayed Kh… | AC-CAT-002, AC-CAT-005, AC-LCH-008, AC-LOC-001 to AC-LOC-005, AC-SEC-019, AC-SEC-020 | Covered |
| BAC-03 | Customers see prices in USD and KHR. Every KHR price is the USD price converted at the business's controlled r… | AC-CAT-004, AC-CHK-003, AC-LCH-010, AC-LOC-007, AC-PAY-008 | Covered |
| BAC-04 | Customers can place an order without creating an account. | AC-CHK-001, AC-CHK-002, AC-SEC-001 to AC-SEC-003 | Covered |
| BAC-05 | Registered customers can register with an email address and password, sign in, recover access, check out with… | AC-CHK-001, AC-CHK-002, AC-PRV-002, AC-PRV-004, AC-SEC-001 to AC-SEC-006, AC-SEC-009, AC-SEC-014, AC-SEC-016, AC-SEC-018 | Covered |
| BAC-06 | A guest can look up their own order with the order reference after proving control of the contact detail used… | AC-CAN-002, AC-PUP-001, AC-PUP-003, AC-PUP-008, AC-SEC-001, AC-SEC-004 to AC-SEC-007, AC-SEC-009, AC-SEC-012, AC-SEC-014 to AC-SEC-016, AC-SEC-018, AC-SEC-019, AC-SPT-003 | Covered |
| BAC-07 | Before confirming, the customer sees an itemized total and its currency, and the confirmed order matches it ex… | AC-AVL-001 to AC-AVL-004, AC-CAT-001, AC-CAT-004, AC-CAT-007, AC-CFG-002, AC-CHK-003, AC-CHK-004, AC-CHK-006, AC-CHK-008, AC-CHK-009, AC-DEP-003, AC-DEP-006, AC-INV-002 to AC-INV-004, AC-LCH-006 to AC-LCH-008, AC-MIG-001, AC-ORD-001, AC-ORD-003, AC-ORD-004, AC-PAY-005, AC-PAY-010, AC-PER-001 to AC-PER-005, AC-RPT-001, AC-RPT-004, AC-SEC-006, AC-SEC-008, AC-SEC-019, AC-SEC-020 | Covered |
| BAC-08 | Orders cannot reserve more stock than is available. | AC-CAT-001, AC-CAT-006, AC-CHK-008, AC-INV-001 to AC-INV-005, AC-INV-008 to AC-INV-010, AC-INV-013, AC-INV-015, AC-INV-018, AC-ORD-003, AC-SEC-006 | Covered |
| BAC-09 | Cancelled and expired orders release the stock they reserved. An accepted cash-on-delivery or pay-at-pickup or… | AC-CAN-001, AC-DLV-006, AC-INV-002 to AC-INV-004, AC-INV-012, AC-INV-013, AC-INV-016, AC-INV-017, AC-ORD-001, AC-ORD-002, AC-PER-002, AC-PER-005 | Covered |
| BAC-10 | Customers can choose home delivery or in-store pickup and give contact and address details in the forms used i… | AC-CHK-002, AC-CHK-005, AC-LOC-008 | Covered |
| BAC-11 | Delivery orders can be paid online or in cash on delivery. Pickup orders can be paid online or at pickup. | AC-DLV-004, AC-LCH-010, AC-PAY-007, AC-PAY-012, AC-PUP-007 | Covered |
| BAC-12 | An online payment counts as paid only once verified. A failed payment does not produce a paid order. Repeating… | AC-AVL-002, AC-CAN-004, AC-CAN-005, AC-DLV-002, AC-DLV-003, AC-INV-013, AC-INV-017, AC-INV-018, AC-LCH-010, AC-MIG-005, AC-ORD-002, AC-ORD-003, AC-PAY-001, AC-PAY-002, AC-PAY-004, AC-PAY-006, AC-PAY-007, AC-PUP-004, AC-RCV-002 | Covered |
| BAC-13 | Every order has a unique reference, and its order, payment, and fulfillment states can be seen separately by s… | AC-CAT-001, AC-INV-002, AC-INV-003, AC-INV-013, AC-LCH-006, AC-MIG-001, AC-ORD-001, AC-ORD-004 to AC-ORD-006, AC-ORD-008, AC-ORD-010, AC-PAY-004, AC-PER-001 to AC-PER-005, AC-SEC-009 | Covered |
| BAC-14 | Past orders keep the product details, price, currency, and exchange rate that applied when they were placed. | AC-AVL-003, AC-AVL-004, AC-CAT-003, AC-CAT-004, AC-CHK-003, AC-DEP-002, AC-INV-011, AC-LCH-006, AC-LCH-009, AC-ORD-001, AC-ORD-007, AC-ORD-008, AC-PAY-005, AC-PRV-003, AC-REC-001 to AC-REC-004 | Covered |
| BAC-15 | Staff can take a delivery order through preparation, packing, manual assignment to the business's own delivery… | AC-AVL-001, AC-AVL-004, AC-CAN-004, AC-CHK-005, AC-DEP-003, AC-DLV-001 to AC-DLV-004, AC-DLV-008, AC-DLV-009, AC-ORD-008, AC-ORD-010 | Covered |
| BAC-16 | Staff can mark a pickup order ready. The customer is notified and receives a unique pickup code. Staff verify… | AC-CAN-004, AC-DLV-002 to AC-DLV-004, AC-PUP-001 to AC-PUP-004, AC-PUP-007, AC-PUP-008 | Covered |
| BAC-17 | Failed deliveries, uncollected pickup orders, and other exceptions can be recorded, reviewed by staff, and clo… | AC-AUD-004, AC-AVL-002, AC-DLV-002, AC-DLV-003, AC-DLV-005 to AC-DLV-007, AC-INV-009, AC-NOT-002, AC-ORD-003, AC-ORD-009, AC-PUP-002, AC-PUP-004 to AC-PUP-006, AC-RET-002, AC-RET-003 | Covered |
| BAC-18 | A customer can ask to cancel before dispatch or collection. Authorized staff review the request and can cancel… | AC-CAN-001 to AC-CAN-006, AC-DLV-006, AC-INV-009, AC-INV-012, AC-NOT-005 | Covered |
| BAC-19 | Authorized staff can approve and record a refund. The person who approves a refund is not the person who execu… | AC-CAN-006, AC-LCH-010, AC-PAY-001 to AC-PAY-004, AC-PAY-007, AC-PAY-009, AC-RET-004, AC-RET-005 | Covered |
| BAC-20 | Staff can receive goods into stock with a traceable record of what was received, from where, and by whom. | AC-RCV-001 to AC-RCV-003 | Covered |
| BAC-21 | Staff can adjust stock with a stated reason. Every stock change is traceable to a person or an order. Damaged… | AC-AUD-001, AC-CAT-001, AC-CAT-003, AC-DEP-002, AC-DLV-005, AC-DLV-006, AC-INV-001, AC-INV-004, AC-INV-005, AC-INV-007 to AC-INV-009, AC-INV-011, AC-INV-013 to AC-INV-015, AC-MIG-001, AC-MIG-004, AC-REC-001 to AC-REC-003, AC-RET-002, AC-RET-003 | Covered |
| BAC-22 | Initial inventory has been counted, verified, and approved as opening stock, and the opening online allocation… | AC-INV-001, AC-INV-009 to AC-INV-011, AC-LCH-005, AC-MIG-002 to AC-MIG-004 | Covered |
| BAC-23 | Staff can use only the functions of their role. Unauthorized staff cannot perform restricted operations such a… | AC-AUD-003, AC-CAT-004, AC-DEP-006, AC-INV-005 to AC-INV-007, AC-INV-011, AC-LCH-007, AC-MIG-002, AC-PAY-003, AC-REC-005, AC-RPT-001, AC-SEC-007, AC-SEC-008, AC-SEC-010 to AC-SEC-012, AC-SEC-017 | Covered |
| BAC-24 | Important administrative actions are recorded with who did what and when, and staff cannot alter the record. | AC-AUD-001, AC-AUD-002, AC-AUD-004, AC-CAT-004, AC-CFG-001, AC-CFG-002, AC-CHK-005, AC-CHK-006, AC-INV-009, AC-ORD-006, AC-PRV-003, AC-SEC-004, AC-SEC-008, AC-SEC-015 | Covered |
| BAC-25 | Customers receive order notifications, including confirmation, payment confirmation where applicable, and stat… | AC-AVL-002, AC-CAN-001, AC-DLV-008, AC-LOC-001, AC-LOC-004, AC-NOT-001 to AC-NOT-005, AC-PAY-007 | Covered |
| BAC-26 | Online payments, cash on delivery, payments at pickup, and refunds can be reconciled against orders for a chos… | AC-CAT-001, AC-CAT-003, AC-CHK-004, AC-DEP-002, AC-INV-011, AC-LCH-010, AC-MIG-001, AC-ORD-001, AC-ORD-004, AC-PAY-004, AC-PAY-005, AC-PAY-008, AC-PAY-011, AC-PAY-012, AC-REC-004, AC-RPT-003 | Covered |
| BAC-27 | Essential reports on sales, orders, payments, inventory, stock movements, refunds, and fulfillment are availab… | AC-AVL-002, AC-INV-015, AC-RPT-001 to AC-RPT-005 | Covered |
| BAC-28 | Customers can send an enquiry through the contact form and can see the business's contact channels. Support st… | AC-CFG-001, AC-CFG-002, AC-CHK-006, AC-PRV-004, AC-SPT-001 to AC-SPT-003 | Covered |
| BAC-29 | Product data has been validated before launch. Every product on sale has a unique SKU, a USD price, a category… | AC-CAT-001, AC-LCH-005, AC-MIG-001, AC-MIG-004, AC-MIG-005, AC-ORD-001, AC-ORD-004, AC-SEC-020 | Covered |
| BAC-30 | Online stock is held as a separate allocation. A sale in the physical store changes no online quantity. Stock… | AC-INV-001, AC-INV-004 to AC-INV-006, AC-INV-008, AC-INV-013, AC-RPT-002 | Covered |
| BAC-31 | Staff are trained and assigned to roles, working procedures are agreed, business acceptance testing is complet… | AC-LCH-001, AC-LCH-003 to AC-LCH-005, AC-MIG-004, AC-REC-005 | Covered |
| BAC-32 | Customer personal information and financial information are visible only to the customer concerned and to staf… | AC-AUD-002, AC-CHK-002, AC-DEP-005, AC-DEP-006, AC-LCH-007, AC-PAY-011, AC-PRV-001 to AC-PRV-003, AC-PUP-008, AC-REC-002, AC-RPT-001, AC-SEC-001 to AC-SEC-007, AC-SEC-012, AC-SEC-018 to AC-SEC-020 | Covered |
| BAC-33 | The policies customers rely on are approved and published before launch: delivery, cancellation, return, and p… | AC-CHK-010, AC-LCH-002, AC-RET-001, AC-RET-004 | Covered |
| BAC-34 | Support arrangements for the period after launch are in place. | AC-DEP-004, AC-LCH-004, AC-REC-005 | Covered |
| BAC-35 | A product with no available stock stays visible with an out-of-stock indicator and cannot be ordered. | AC-CAT-001, AC-CAT-006 | Covered |
| BAC-36 | Staff can carry out their tasks in the Administration Dashboard in English. | AC-LOC-006 | Covered |
| BAC-37 | A cart survives an interrupted session. At checkout, prices and stock are checked again, and a kept cart has h… | AC-CHK-004, AC-CHK-008, AC-INV-003, AC-INV-004, AC-SEC-006 | Covered |
| BAC-38 | Stock is deducted once, at delivery dispatch or confirmed pickup collection, and the reservation is consumed a… | AC-CAN-004, AC-DLV-002, AC-DLV-003, AC-DLV-005, AC-DLV-006, AC-PUP-002 to AC-PUP-004, AC-RET-002, AC-RET-003 | Covered |
| BAC-39 | Staff can record a return request, approve or reject it, receive and inspect the goods, classify them, and tra… | AC-DLV-005, AC-DLV-006, AC-RET-001 to AC-RET-003 | Covered |
| BAC-40 | A sensitive operation records who requested, approved, and executed it. The approver is not the executor, and… | AC-AUD-003, AC-INV-006, AC-INV-007, AC-INV-013, AC-MIG-002, AC-PAY-003, AC-REC-005, AC-SEC-010, AC-SEC-013 | Covered |
| BAC-41 | Before confirming an order, the customer sees the estimated delivery or pickup readiness time set by staff, de… | AC-CFG-001, AC-CFG-002, AC-CHK-006, AC-CHK-007 | Covered |
| BAC-42 | A purchase can be completed on a phone, a tablet, and a desktop computer. The Administration Dashboard adapts… | AC-ACC-005, AC-ACC-006, AC-LCH-008, AC-ORD-003, AC-PER-004 | Covered |
| BAC-43 | The storefront and the dashboard have been tested against WCAG 2.2 AA as the target, including keyboard naviga… | AC-ACC-001 to AC-ACC-005, AC-LCH-008, AC-LOC-001, AC-SEC-020 | Covered |

### 10.4 Consolidated Coverage Summary

| Disposition | Meaning |
|---|---|
| Covered | At least one mandatory, functional, or proposed-target acceptance criterion verifies it |
| Partially covered | Reached by requirements and, for functional requirements, by a use case, but verified only through the requirement's own verification condition; no separate acceptance criterion |
| Conditional | Its acceptance criteria wait for a named business decision |
| Deferred | Its acceptance criteria wait for a deferred payment, currency, refund, tax, or invoicing decision |
| Later release | Release 2 or Release 3 |
| Operational rather than software-related | Verified only as a commercial launch condition |
| Requires clarification | No requirement or criterion reaches it |

| Item | Total | Covered | Partially covered | Conditional | Deferred | Later release | Operational rather than software-related | Requires clarification |
|---|---|---|---|---|---|---|---|---|
| Business requirements (BA-002) | 180 | 145 | 0 | 9 | 11 | 13 | 2 | 0 |
| Business acceptance criteria (BA-002) | 43 | 43 | 0 | 0 | 0 | 0 | 0 | 0 |
| SRS requirements (SRS-001) | 356 | 258 | 39 | 34 | 21 | 4 | 0 | 0 |
| Functional requirements (FR-001) | 220 | 143 | 31 | 23 | 19 | 4 | 0 | 0 |
| Non-functional requirements (NFR-001) | 187 | 114 | 47 | 20 | 2 | 0 | 4 | 0 |

Business requirements by release in BA-002: 167 R1, 10 R2, 3 R3.

- **Business requirements partially covered:** none.
- **Business requirements requiring clarification:** none.
- **SRS requirements requiring clarification:** none.
- **Functional requirements requiring clarification:** none.
- **Functional requirements partially covered:** FR-ACC-002, FR-ACC-010, FR-ACC-012, FR-ADM-001, FR-ADM-003, FR-CAT-001 to FR-CAT-003, FR-CAT-005, FR-CHK-002, FR-CHK-008, FR-CHK-010, FR-DLV-011, FR-MIG-008, FR-NOT-010, FR-ORD-003, FR-ORD-005, FR-PAY-001, FR-PAY-004, FR-PAY-005, FR-PAY-009, FR-PAY-014, FR-PAY-018, FR-PAY-024, FR-PAY-029, FR-PUP-002, FR-PUP-008, FR-STA-004, FR-STA-005, FR-STO-004, FR-STO-006.

"Partially covered" does not mean unverified: each functional and non-functional requirement carries its own verification condition, but these have no separate acceptance criterion. Test planning should confirm that this is enough for each of them.

---

## 11. Validation Performed

| Check | Result |
|---|---|
| Baseline | `HEAD` and `origin/main` were `b2a7fbb` before the Task 10 changes |
| Source counts | 180 business requirements, 331 rules, 63 decisions, 43 BAC, 356 SRS, 220 FR, 187 NFR, 33 targets; agree with the reported figures (FR 219 before FR-INV-024) |
| Identifiers | 46 use cases and 5 boundaries, 183 acceptance criteria; all unique; every domain numbered from 001 without gaps; FR-001 now 220 with no renumbering |
| Cross-document references | BR 753 cited, 0 undefined; RULE 1187 cited, 0 undefined; UBD 219 cited, 0 undefined; SEL 81 cited, 0 undefined; STK 28 cited, 0 undefined; SM 26 cited, 0 undefined; BAC 169 cited, 0 undefined; SRS 1080 cited, 0 undefined; FR 725 cited, 0 undefined; NFR 428 cited, 0 undefined; OP 29 cited, 0 undefined; PG 58 cited, 0 undefined; TGT 112 cited, 0 undefined; UC 102 cited, 0 undefined; AC 337 cited, 0 undefined; BA-A 14 cited, 0 undefined; WP 8 cited, 0 undefined; QAS 12 cited, 0 undefined (counted per document, all five documents) |
| Versions | SRS-001 1.1, FR-001 1.1, NFR-001 1.1, UC-001 1.0, AC-001 1.0; each has a matching revision history entry; cross-document version citations agree |
| Release consistency | Every use case and acceptance criterion cites only Release 1 functional requirements; 0 functional requirements differ in release from their SRS sources |
| Priority consistency | Functional priorities equal the highest SRS source priority except FR-INV-024 (stated override: proposed optional control); SRS-SEC-007, SRS-SEC-008, FR-STA-007, NFR-SEC-017 consistently Must Have as an engineering safeguard |
| Maturity consistency | 0 functional requirements are more mature than their SRS sources; use case maturity is derived from functional requirements |
| Coverage dispositions | Every business requirement, BAC, SRS, FR, and NFR has a disposition (Section 10.4) |
| Acceptance structure | Every criterion has a class, a method, and a source; every conditional or deferred criterion names a decision; every target criterion names a target; every use case has at least one criterion |
| Markdown structure | Tables with consistent columns: SRS-001 93, FR-001 50, NFR-001 46, UC-001 54, AC-001 20; sections numbered; internal links resolve; no trailing whitespace |
| Mermaid | UC-001 and AC-001 contain none; SRS-001 contains 3 unchanged diagrams. Rendering was not checked, because no renderer is installed and installing one was not permitted |
| Terms | No payment, messaging, monitoring, or infrastructure product named in UC-001 or AC-001; numbers with units appear only with a target, workload profile, or the conditional 15-minute period; no wording claims execution or approval |

**Semantic review**, by reading, of the critical business operations:

- Available equals sellable minus reserved; reservation at placement, not in the cart; deduction once at dispatch or confirmed collection (AC-INV-001, AC-INV-004, AC-DLV-002, AC-PUP-002).
- Concurrent placement cannot oversell, and failed placements leave nothing behind (AC-INV-002).
- Duplicate effects are prevented for submission, receipt, dispatch, collection, cancellation, payment confirmation, and refund (Section 10.2).
- Authorization is enforced on the server and per record, and independent approval holds across multiple roles with no bypass (AC-SEC-008 to AC-SEC-011).
- Pickup has no automatic deadline or cancellation (AC-PUP-005).
- Returned and failed-delivery goods require inspection before restoration (AC-RET-002, AC-DLV-006).
- Guest access discloses nothing before verification and limits attempts (AC-SEC-015, AC-SEC-016).
- Payment, currency, refund, tax, and invoicing remain deferred (Section 8).
- Engineering targets remain proposed (Section 6).
- No approval is claimed, and no application implementation has started: the repository contains documentation only.

This review was by the author alone.

**Limitations.**

- No acceptance criterion, performance target, or restoration test has been executed.
- The automated checks cover identifiers, references, derived fields, versions, and structure, not meaning.
- Coverage dispositions show that a requirement is reached, not that the criterion is sufficient.
- No stakeholder has reviewed these documents.

---

## 12. Design Readiness

### 12.1 Ready for Product Design (Task 11)

| Area | Use cases | Notes |
|---|---|---|
| Customer journeys: browsing, search, variant selection, cart, checkout, order tracking | UC-SHP-001 to UC-SHP-004, UC-CHK-001 to UC-CHK-005, UC-ORD-001 | Delivery charge and estimates appear as placeholders until UBD-14 and UBD-63 are decided |
| Guest checkout and secure guest access | UC-CHK-002, UC-ORD-002 | Design the flow independent of the verification channel (UBD-25) |
| Accounts and language switching | UC-ACC-001 to UC-ACC-003, UC-LOC-001 | Neutral registration wording is a Task 11 decision |
| Cancellation, returns, support | UC-ORD-003, UC-ORD-004, UC-SPT-001, UC-SPT-002, UC-CAN-001, UC-RET-001 | Return eligibility shown as staff decision until UBD-20 |
| Administration: staff, roles, sensitive approvals | UC-STA-001 to UC-STA-004 | Roles are configurable; who holds them is open |
| Catalog and bilingual content | UC-CAT-001 to UC-CAT-003 | Minimum information list open (UBD-41) |
| Inventory operations | UC-INV-001 to UC-INV-005 | Sales hold shown as a proposed control |
| Order and fulfillment operations | UC-FUL-001 to UC-FUL-008 | Mobile-capable staff screens; staff devices open (UBD-52) |
| Reporting, audit, configuration, migration | UC-ADM-001 to UC-ADM-003, UC-MIG-001 | Report content partly proposed |
| Localization and accessibility | All | Khmer default, English, English dashboard; WCAG 2.2 AA as the design and testing target |

### 12.2 Ready for Technical Design (Task 12)

| Area | Basis | Open technical decisions |
|---|---|---|
| Authentication boundaries | FR-ACC-001 to FR-ACC-004, FR-STA-001, NFR-SEC-001 to NFR-SEC-012 | Session mechanism, second factor (proposed), verification channel (UBD-25) |
| Authorization boundaries | FR-STA-003 to FR-STA-008, 21 permission groups, NFR-SEC-013 to NFR-SEC-017 | Permission model and enforcement points |
| Catalog information | FR-CAT-001 to FR-CAT-011, FR-LOC-006 | Bilingual storage; image handling |
| Inventory allocation and reservation | FR-INV-001 to FR-INV-024, NFR-INT-001 to NFR-INT-010 | Concurrency control that satisfies AC-INV-002 |
| Order lifecycle | FR-ORD-001 to FR-ORD-012, SM-02 | Idempotency approach (AC-ORD-002) |
| Fulfillment lifecycle | FR-DLV-001 to FR-DLV-014, FR-PUP-001 to FR-PUP-012, SM-05, SM-06 | Pickup code generation |
| Auditability | FR-STA-010 to FR-STA-012, NFR-OBS-008 to NFR-OBS-011 | Audit store and integrity protection |
| Data integrity | NFR-INT-011 to NFR-INT-016, NFR-REL-001 to NFR-REL-013 | Transaction boundaries |
| Migration | FR-MIG-001 to FR-MIG-008, NFR-MNT-005 | Import format (UBD-03) |
| Testability | NFR-TST-001 to NFR-TST-011 | Simulators for payment, notification, delivery |

### 12.3 Conditional or Blocked

| Capability | Status | Decisions |
|---|---|---|
| Online payment, payment verification, refunds, settlement, reconciliation | Blocked for implementation; design limited to the boundary | UBD-11, UBD-21, UBD-46, UBD-57 |
| Currency display, conversion, rounding, reporting currency | Blocked for implementation | UBD-07 to UBD-10, UBD-59 |
| Tax and invoicing | Blocked | UBD-22, UBD-23 |
| Delivery charge, service area details, failed delivery limits | Conditional; configurable values | UBD-13, UBD-14, UBD-19 |
| Return eligibility | Conditional | UBD-20 |
| Notification channels, guest verification and recovery delivery | Conditional | UBD-25 |
| Privacy, retention, closed-account email reuse | Conditional | UBD-29, BA-A03 |
| Performance, availability, recovery values | Proposed targets awaiting approval | UBD-34, UBD-35, UBD-48 |
| Sales hold, oversight arrangement, staff second factor | Proposed controls awaiting approval | BA-A02, BA-A05, NFR-SEC-008 |
| Commercial launch | Not ready | AC-LCH-001 to AC-LCH-010 |

No Business Owner approval has been given, and the platform is not ready for commercial launch. **Recommended next task:** Task 11 — Combined Product and UX/UI Design, using Section 12.1 and the open points in UC-001 Section 9; the security, concurrency, and migration approaches in Section 12.2 should be prepared for Task 12.

---

## 13. Approval and Revision History

| Role | Name | Decision | Date |
|---|---|---|---|
| Business Owner (STK-01) | Pending | Pending | Pending |
| Requirements and QA review | Pending | Pending | Pending |

| Version | Date | Author | Summary |
|---|---|---|---|
| 1.0 | 2026-12-06 | Software Requirements Engineering | Initial version: 183 acceptance criteria (70 functional, 16 proposed engineering target, 22 conditional, 56 mandatory business integrity, 9 deferred, 10 commercial launch); consolidated coverage of business requirements, BAC, SRS, FR, and NFR. Nothing executed or approved. |
