# Business Rules — Commercial E-commerce Platform

## 1. Document Information

| Field | Value |
|---|---|
| Document ID | BA-005 |
| Document Title | Business Rules |
| Version | 1.0 |
| Status | Draft — Pending Business Approval |
| Parent Documents | BA-001 Business Overview, Version 1.1 — [`BUSINESS_OVERVIEW.md`](BUSINESS_OVERVIEW.md); BA-002 Business Requirements Document, Version 1.0 — [`BUSINESS_REQUIREMENTS.md`](BUSINESS_REQUIREMENTS.md); BA-003 Stakeholder Analysis, Version 1.0 — [`STAKEHOLDERS.md`](STAKEHOLDERS.md); BA-004 User Personas, Version 1.0 — [`USER_PERSONAS.md`](USER_PERSONAS.md) |
| Project Type | Commercial E-commerce Platform |
| Initial Market | Cambodia |
| Date Prepared | 2026-12-06 |
| Prepared By | Business Analysis |
| Reviewers / Approvers | TBD — not yet established (UBD-30) |
| File Location | `docs/01-business-analysis/BUSINESS_RULES.md` |
| Next Planned Document | `docs/02-requirements/SRS.md`, after the Business Analysis review and decision checkpoint (not yet started) |

### 1.1 Reference Identifiers

Identifiers from BA-001 to BA-004 are used unchanged. A business rule is identified as `RULE-<domain>-nnn`. The prefix `RULE` keeps rules apart from business requirements, which are identified as `BR-<category>-nnn`. This document adds the following.

| Prefix | Item | Section |
|---|---|---|
| `RULE-` | Business rule | [7](#7-business-rule-register) to [31](#31-data-integrity-and-historical-record-rules) |
| `SM-` | Business state model | [32](#32-business-state-models) |
| `BI-` | Cross-domain business invariant | [33](#33-cross-domain-business-invariants) |
| `DT-` | Business decision table | [34](#34-business-decision-tables) |
| `EXC-` | Exception and recovery case | [35](#35-exception-and-recovery-rules) |
| `RC-` | Rule conflict or tension | [36](#36-business-rule-conflicts-and-dependencies) |
| `VS-` | Validation scenario | [37](#37-business-rule-validation-scenarios) |
| `UBD-55` to `UBD-60` | Unresolved decisions raised here, continuing the numbering of BA-002 to BA-004 | [38](#38-unresolved-business-decisions) |
| `CP-` | Decision checkpoint item | [40](#40-business-analysis-completion-assessment) |

---

## 2. Table of Contents

1. [Document Information](#1-document-information)
2. [Table of Contents](#2-table-of-contents)
3. [Executive Summary](#3-executive-summary)
4. [Document Purpose](#4-document-purpose)
5. [Business Rule Methodology](#5-business-rule-methodology)
6. [Business Rule Classification](#6-business-rule-classification)
7. [Business Rule Register](#7-business-rule-register)
8. [Product and Catalog Rules](#8-product-and-catalog-rules)
9. [Product Variant and SKU Rules](#9-product-variant-and-sku-rules)
10. [Pricing Rules](#10-pricing-rules)
11. [Currency Conversion Rules](#11-currency-conversion-rules)
12. [Inventory Rules](#12-inventory-rules)
13. [Inventory Reservation Rules](#13-inventory-reservation-rules)
14. [Customer Account Rules](#14-customer-account-rules)
15. [Guest Customer Rules](#15-guest-customer-rules)
16. [Shopping Cart Rules](#16-shopping-cart-rules)
17. [Checkout Rules](#17-checkout-rules)
18. [Order Management Rules](#18-order-management-rules)
19. [Payment Rules](#19-payment-rules)
20. [Delivery Rules](#20-delivery-rules)
21. [Store Pickup Rules](#21-store-pickup-rules)
22. [Cancellation Rules](#22-cancellation-rules)
23. [Return and Refund Rules](#23-return-and-refund-rules)
24. [Supplier and Goods Receiving Rules](#24-supplier-and-goods-receiving-rules)
25. [Promotion and Discount Rules](#25-promotion-and-discount-rules)
26. [Localization Rules](#26-localization-rules)
27. [Staff Authorization Rules](#27-staff-authorization-rules)
28. [Audit and Accountability Rules](#28-audit-and-accountability-rules)
29. [Customer Notification Rules](#29-customer-notification-rules)
30. [Financial Reconciliation Rules](#30-financial-reconciliation-rules)
31. [Data Integrity and Historical Record Rules](#31-data-integrity-and-historical-record-rules)
32. [Business State Models](#32-business-state-models)
33. [Cross-Domain Business Invariants](#33-cross-domain-business-invariants)
34. [Business Decision Tables](#34-business-decision-tables)
35. [Exception and Recovery Rules](#35-exception-and-recovery-rules)
36. [Business Rule Conflicts and Dependencies](#36-business-rule-conflicts-and-dependencies)
37. [Business Rule Validation Scenarios](#37-business-rule-validation-scenarios)
38. [Unresolved Business Decisions](#38-unresolved-business-decisions)
39. [Requirements Traceability Matrix](#39-requirements-traceability-matrix)
40. [Business Analysis Completion Assessment](#40-business-analysis-completion-assessment)
41. [Glossary](#41-glossary)
42. [Document Revision History](#42-document-revision-history)

---

## 3. Executive Summary

This document states the rules that govern how the platform must behave commercially and operationally. A rule says what must be true for the business. It does not say how software will make it true.

**321 rules are defined across 25 domains.** Each is classified by how firmly it stands.

| Classification | Rules | Meaning |
|---|---|---|
| Confirmed | 96 | Directly supported by an approved decision or a confirmed requirement. |
| Derived | 93 | A logical consequence of a confirmed requirement. The derivation is stated. |
| Proposed | 73 | A recommended rule. It needs business approval. |
| Pending Decision | 59 | Cannot be finalized until a named business decision is made. |

**189 of the 321 rules (59%) are Confirmed or Derived.** The rest wait on the business: 73 need approval and 59 need a decision first. No threshold, duration, fee, rate, or deadline has been invented to fill a gap.

**The points that matter most:**

1. **Inventory uses one quantity model.** Available stock is always sellable stock less reserved stock. Stock is reserved when an order is placed and deducted once. The event at which it is deducted has never been decided; handover is proposed (UBD-55).
2. **Order, payment, fulfillment, reservation, return, and refund each have their own lifecycle.** A confirmed order is not necessarily paid. A paid order is not necessarily delivered. An approved refund is not yet returned money.
3. **Money is controlled by three rules.** An online payment counts only when verified against the provider's record. A repeated confirmation has no second effect. Refunds, including those still in process, never exceed the amount paid.
4. **Store sales remain the largest threat to stock accuracy.** Three approaches are analyzed in [Section 12.4](#124-physical-retail-inventory-synchronization). None is selected (UBD-01).
5. **The business analysis phase is not ready for approval as it stands.** Sixty decisions are open, five of them launch-critical. [Section 40](#40-business-analysis-completion-assessment) assesses the phase and proposes a decision checkpoint for the project owner to work through before the Software Requirements Specification is authorized.

The document also contains 8 state models, 12 decision tables, 16 cross-domain invariants, 19 exception cases, and 74 validation scenarios.

This document does not authorize implementation, and BA-001 to BA-004 have not been changed.

---

## 4. Document Purpose

| This document does | This document does not |
|---|---|
| State what must be true from a business perspective | Describe how it will be implemented |
| Classify each rule as confirmed, derived, proposed, or pending | Approve proposed rules or resolve open decisions |
| Trace each rule to decisions and requirements | Create functional or non-functional requirements |
| Describe state models and decision tables conceptually | Define database tables, status values, interfaces, or permissions |
| Give business-level validation scenarios | Provide executable tests |
| Assess the business analysis phase | Declare the phase approved |

It is the foundation for the Software Requirements Specification, domain modeling, data design, state machines, workflows, validation, authorization, exception handling, and both automated and business acceptance testing.

**A business rule and a business requirement are different things.** A requirement (BA-002) says what the business needs the platform to do. A rule says what must hold while it does so. BR-INV-005 requires that overselling be prevented; RULE-INV-002 to RULE-INV-005 and RULE-RSV-003 to RULE-RSV-005 say exactly what "not oversold" means.

---

## 5. Business Rule Methodology

### 5.1 How the Rules Were Produced

```mermaid
flowchart LR
    A[Confirmed decisions<br/>DEC-01 to DEC-25] --> D[Rule]
    B[Business principles<br/>BP-01 to BP-17] --> D
    C[Business requirements<br/>168 in BA-002] --> D
    D --> E{What supports it?}
    E -->|A confirmed source states it| F[Confirmed]
    E -->|A confirmed source implies it| G[Derived]
    E -->|Recommended, or its source<br/>is only proposed| H[Proposed]
    E -->|Needs a business decision| I[Pending Decision]
    F --> J[State models, decision tables,<br/>invariants, validation scenarios]
    G --> J
    H --> J
    I --> J
```

1. Each of the 168 business requirements, 25 confirmed decisions, and 17 business principles was read for what it obliges the business to hold true.
2. Each obligation was written as one rule: atomic, testable, and free of implementation.
3. Each rule was classified by the status of its sources, not by how sensible it appears.
4. Where a rule needs a figure or a policy the business has not set, the rule says so and names the decision. Nothing was filled in.
5. Rules were then checked against each other through the state models, decision tables, invariants, and scenarios.

### 5.2 How a Rule Is Presented

The full definition standard has sixteen fields. To avoid repeating them for every rule, they are presented as follows.

| Field | Where it appears |
|---|---|
| Rule ID, Rule Name, Rule Statement, Classification, Source, Open Decisions | The rule table of each domain, Sections 8 to 31 |
| Business Rationale, derivation, remaining assumptions, Exceptions | The "Basis" column of the rule table. For a confirmed rule the rationale is that of its source. Where no exception is stated, none is approved. |
| Trigger, Preconditions, Expected Outcome | Within the rule statement, which is written as "when or while this holds, this must be so" |
| Violation Outcome, Related Rules, Target Release, Validation Scenario | The rule index, [Section 7.3](#73-rule-index) |
| Business Owner | Per domain, in [Section 7.2](#72-rules-by-domain-and-classification). All owners are proposed (BA-003); none is confirmed. |

### 5.3 Violation Outcomes

Each rule carries one of five outcomes for the case where it is breached or cannot be met.

| Outcome | Meaning |
|---|---|
| **Refused** | The action is not carried out, and nothing changes. The person attempting it is told why. |
| **Blocked** | The item or order cannot proceed to the next step until the condition is met. |
| **Exception** | The situation is recorded as an exception and resolved by the responsible role, with a record of the outcome. |
| **Audit finding** | The breach is recorded and reviewed by the Business Owner or the person appointed. |
| **Held** | The rule cannot take effect until the open decision is made. |

### 5.4 Conventions

- "The business" means the retail business that operates the platform. "Staff" means its employees acting in a business role.
- "Authorized" means holding the authority the business has approved. Who is authorized is in most cases undecided (UBD-27).
- "Handover" means the goods leaving the business's custody: dispatch for a delivery order, collection for a pickup order.
- Target release follows the first requirement cited as a rule's source.
- Illustrative figures are marked as examples. They are not proposals.

---

## 6. Business Rule Classification

| Classification | Test applied | What it permits |
|---|---|---|
| **Confirmed** | A decision (DEC), a principle (BP), or a requirement whose status in BA-002 is Confirmed states the rule directly. | May be relied on in later phases. |
| **Derived** | The rule is not stated, but a confirmed source cannot be satisfied without it. The derivation and any remaining assumption are given. | May be relied on, subject to the stated assumption. The business should confirm the derivation. |
| **Proposed** | The rule is a recommendation, or its only sources are requirements whose status is Proposed. | Must not be treated as approved. Needs business approval. |
| **Pending Decision** | The rule's content depends on an unresolved business decision. | Cannot be specified further until the decision is made. |

Three safeguards were applied mechanically. Every Confirmed and Derived rule cites at least one confirmed source. Every Pending Decision rule cites the decision it waits for. No rule was promoted because its requirement is a Must Have: priority is not approval.

A rule may be Confirmed and still carry an open decision. RULE-CAT-007 is confirmed, because product information must be bilingual, yet which fields that covers is undecided (UBD-41). The rule stands; its reach is not yet fixed.

---

## 7. Business Rule Register

### 7.1 Summary

| Classification | Rules | Share |
|---|---|---|
| Confirmed | 96 | 30% |
| Derived | 93 | 29% |
| Proposed | 73 | 23% |
| Pending Decision | 59 | 18% |
| **Total** | **321** | **100%** |

| Target release | Rules |
|---|---|
| R1 | 310 |
| R2 | 11 |

| Violation outcome | Rules |
|---|---|
| Refused | 120 |
| Blocked | 77 |
| Exception | 36 |
| Audit finding | 28 |
| Held | 60 |

### 7.2 Rules by Domain and Classification

Owners are those proposed in BA-002 and BA-003 for the corresponding requirements. None is confirmed (UBD-27).

| Domain | Prefix | Section | Proposed owner | Confirmed | Derived | Proposed | Pending Decision | Total |
|---|---|---|---|---|---|---|---|---|
| Product and Catalog | `RULE-CAT` | 8 | Administrator (STK-02) | 3 | 5 | 3 | 1 | 12 |
| Product Variant and SKU | `RULE-SKU` | 9 | Administrator (STK-02) | 4 | 4 | 4 | 0 | 12 |
| Pricing | `RULE-PRI` | 10 | Business Owner (STK-01) | 7 | 6 | 1 | 2 | 16 |
| Currency Conversion | `RULE-CUR` | 11 | Accountant (STK-05) | 7 | 5 | 1 | 5 | 18 |
| Inventory | `RULE-INV` | 12 | Inventory Manager (STK-03) | 10 | 6 | 4 | 2 | 22 |
| Inventory Reservation | `RULE-RSV` | 13 | Inventory Manager (STK-03) | 4 | 6 | 3 | 4 | 17 |
| Customer Account | `RULE-CUS` | 14 | Customer Support Representative (STK-06) | 4 | 2 | 3 | 1 | 10 |
| Guest Customer | `RULE-GST` | 15 | Customer Support Representative (STK-06) | 4 | 2 | 1 | 3 | 10 |
| Shopping Cart | `RULE-CART` | 16 | Business Owner (STK-01) | 2 | 4 | 3 | 2 | 11 |
| Checkout | `RULE-CHK` | 17 | Business Owner (STK-01) | 6 | 6 | 1 | 2 | 15 |
| Order Management | `RULE-ORD` | 18 | Order Manager (STK-04) | 10 | 3 | 2 | 1 | 16 |
| Payment | `RULE-PAY` | 19 | Accountant (STK-05) | 6 | 8 | 2 | 4 | 20 |
| Delivery | `RULE-DLV` | 20 | Order Manager (STK-04) | 4 | 3 | 3 | 5 | 15 |
| Store Pickup | `RULE-PUP` | 21 | Order Manager (STK-04) | 4 | 3 | 0 | 5 | 12 |
| Cancellation | `RULE-CAN` | 22 | Order Manager (STK-04) | 3 | 4 | 1 | 2 | 10 |
| Return | `RULE-RET` | 23 | Customer Support Representative (STK-06) | 0 | 3 | 4 | 1 | 8 |
| Refund | `RULE-REF` | 23 | Accountant (STK-05) | 3 | 4 | 4 | 3 | 14 |
| Supplier and Goods Receiving | `RULE-SUP` | 24 | Inventory Manager (STK-03) | 1 | 3 | 5 | 1 | 10 |
| Promotion and Discount | `RULE-PRM` | 25 | Business Owner (STK-01) | 0 | 1 | 4 | 1 | 6 |
| Localization | `RULE-LOC` | 26 | Business Owner (STK-01) | 4 | 2 | 4 | 3 | 13 |
| Staff Authorization | `RULE-AUT` | 27 | Business Owner (STK-01) | 4 | 2 | 7 | 1 | 14 |
| Audit and Accountability | `RULE-AUD` | 28 | Business Owner (STK-01) | 2 | 3 | 3 | 1 | 9 |
| Customer Notification | `RULE-NOT` | 29 | Customer Support Representative (STK-06) | 4 | 2 | 4 | 2 | 12 |
| Financial Reconciliation | `RULE-FIN` | 30 | Accountant (STK-05) | 0 | 3 | 4 | 4 | 11 |
| Data Integrity and Historical Record | `RULE-DAT` | 31 | Business Owner (STK-01) | 0 | 3 | 2 | 3 | 8 |
| **Total** | | | | **96** | **93** | **73** | **59** | **321** |

### 7.3 Rule Index

"Related rules" lists the other rules a rule's basis refers to. "Validation" gives the validation scenarios that exercise the rule; where none does, it gives the BA-002 acceptance criteria of the rule's source requirements.

| Rule ID | Rule | Classification | Release | Related rules | If violated | Validation |
|---|---|---|---|---|---|---|
| RULE-CAT-001 | One Product Record | Confirmed | R1 | — | Blocked | BAC-01 |
| RULE-CAT-002 | Category Before Publication | Derived | R1 | — | Blocked | BAC-01 |
| RULE-CAT-003 | Publication Controls Visibility | Proposed | R1 | — | Blocked | BAC-01 |
| RULE-CAT-004 | Published Is Not Purchasable | Derived | R1 | — | Refused | BAC-01, BAC-08 |
| RULE-CAT-005 | Minimum Information Before Publication | Pending Decision | R1 | — | Held | BAC-01, BAC-29 |
| RULE-CAT-006 | Product Images | Proposed | R1 | — | Blocked | BAC-29 |
| RULE-CAT-007 | Bilingual Product Information | Confirmed | R1 | — | Blocked | VS-073 |
| RULE-CAT-008 | Withdrawal From Sale | Derived | R1 | — | Refused | BAC-01, BAC-14 |
| RULE-CAT-009 | No Deletion of Referenced Products | Derived | R1 | — | Refused | VS-026 |
| RULE-CAT-010 | Archived Products | Derived | R1 | RULE-CAT-009 | Refused | BAC-14 |
| RULE-CAT-011 | Availability From the Business's Stock Record | Confirmed | R1 | — | Blocked | BAC-01 |
| RULE-CAT-012 | Display of Unavailable Products | Proposed | R1 | — | Refused | BAC-01 |
| RULE-SKU-001 | Every Sellable Item Has a SKU | Confirmed | R1 | — | Blocked | BAC-29 |
| RULE-SKU-002 | SKUs Are Unique | Confirmed | R1 | — | Refused | BAC-29 |
| RULE-SKU-003 | A Product Without Variants Has One SKU | Proposed | R1 | — | Blocked | BAC-01, BAC-22, BAC-29 |
| RULE-SKU-004 | A Variant Belongs to One Product | Derived | R1 | — | Refused | BAC-01 |
| RULE-SKU-005 | Variant Combinations Are Unique | Derived | R1 | — | Refused | BAC-01, BAC-29 |
| RULE-SKU-006 | Stock Is Held per SKU | Confirmed | R1 | — | Blocked | BAC-01, BAC-22 |
| RULE-SKU-007 | Price Is Held per SKU | Derived | R1 | — | Blocked | BAC-01, BAC-03 |
| RULE-SKU-008 | Availability Is Determined per SKU | Derived | R1 | RULE-SKU-006 | Refused | BAC-01 |
| RULE-SKU-009 | SKUs Are Not Reused | Proposed | R1 | — | Refused | BAC-29 |
| RULE-SKU-010 | SKU Changes | Proposed | R1 | — | Refused | BAC-14, BAC-24, BAC-29 |
| RULE-SKU-011 | SKU Archival | Proposed | R1 | — | Refused | BAC-09, BAC-15 |
| RULE-SKU-012 | Order Lines Identify the SKU | Confirmed | R1 | — | Blocked | BAC-14 |
| RULE-PRI-001 | Prices Are Set in USD | Confirmed | R1 | — | Blocked | BAC-03 |
| RULE-PRI-002 | The Business's Price Is Authoritative | Confirmed | R1 | — | Refused | VS-030, VS-031 |
| RULE-PRI-003 | Valid Prices | Proposed | R1 | — | Refused | BAC-03, BAC-07 |
| RULE-PRI-004 | Price Change Authority | Confirmed | R1 | — | Refused | VS-032 |
| RULE-PRI-005 | Price Changes Are Not Retroactive | Confirmed | R1 | — | Refused | BAC-14 |
| RULE-PRI-006 | Carts Show the Current Price | Derived | R1 | RULE-CART-007 | Blocked | BAC-07 |
| RULE-PRI-007 | Prices Are Verified at Order Placement | Confirmed | R1 | — | Refused | BAC-07, BAC-13 |
| RULE-PRI-008 | Customer Confirms a Changed Total | Derived | R1 | — | Refused | VS-030 |
| RULE-PRI-009 | Line Subtotal | Derived | R1 | — | Blocked | VS-029 |
| RULE-PRI-010 | Order Subtotal | Derived | R1 | — | Blocked | BAC-07 |
| RULE-PRI-011 | Order Total | Derived | R1 | — | Blocked | VS-029 |
| RULE-PRI-012 | Delivery Charge | Pending Decision | R1 | — | Held | BAC-07, BAC-15 |
| RULE-PRI-013 | Tax | Pending Decision | R1 | — | Held | BAC-07 |
| RULE-PRI-014 | Order Totals Are Preserved | Confirmed | R1 | — | Refused | BAC-14 |
| RULE-PRI-015 | Paid, Refunded, and Outstanding Amounts | Derived | R1 | RULE-PAY-007 | Exception | VS-071 |
| RULE-PRI-016 | Exact Calculation | Confirmed | R1 | — | Blocked | BAC-07 |
| RULE-CUR-001 | Supported Currencies | Confirmed | R1 | — | Refused | BAC-26 |
| RULE-CUR-002 | KHR Is Derived From USD | Confirmed | R1 | — | Refused | VS-033 |
| RULE-CUR-003 | One Rate in Force | Derived | R1 | — | Blocked | BAC-03 |
| RULE-CUR-004 | Controlled Exchange Rate | Confirmed | R1 | — | Refused | VS-036 |
| RULE-CUR-005 | Rate Source and Update Frequency | Pending Decision | R1 | — | Held | BAC-03 |
| RULE-CUR-006 | Valid Rate | Derived | R1 | — | Blocked | VS-035 |
| RULE-CUR-007 | Rate Changes Are Not Retroactive | Confirmed | R1 | — | Refused | VS-034 |
| RULE-CUR-008 | Consistent Conversion | Proposed | R1 | — | Blocked | BAC-03 |
| RULE-CUR-009 | One Rounding Rule | Pending Decision | R1 | — | Held | BAC-03 |
| RULE-CUR-010 | Every Amount States Its Currency | Confirmed | R1 | — | Blocked | VS-033 |
| RULE-CUR-011 | Order Currency | Derived | R1 | — | Refused | BAC-07, BAC-14 |
| RULE-CUR-012 | Payment Currency | Pending Decision | R1 | — | Held | BAC-03, BAC-11 |
| RULE-CUR-013 | Applied Rate Is Preserved | Confirmed | R1 | — | Blocked | VS-034 |
| RULE-CUR-014 | Customer Knows the Amount and Currency | Confirmed | R1 | — | Refused | VS-023 |
| RULE-CUR-015 | Refund Currency | Pending Decision | R1 | — | Held | BAC-14, BAC-19 |
| RULE-CUR-016 | Settlement Currency | Pending Decision | R1 | — | Held | BAC-26 |
| RULE-CUR-017 | Currencies Are Not Mixed in Reports | Derived | R1 | — | Blocked | VS-037 |
| RULE-CUR-018 | Display Currency Is Not a Commitment | Derived | R1 | — | Blocked | BAC-03 |
| RULE-INV-001 | Single Inventory Location | Confirmed | R1 | — | Blocked | BAC-08 |
| RULE-INV-002 | Inventory Cannot Be Oversold | Confirmed | R1 | — | Refused | VS-002, VS-003, VS-010 |
| RULE-INV-003 | Available Stock Is Derived | Derived | R1 | — | Blocked | VS-001 |
| RULE-INV-004 | Sellable Stock Is Never Negative | Derived | R1 | — | Refused | BAC-08, BAC-22 |
| RULE-INV-005 | Reserved Stock Never Exceeds Sellable Stock | Derived | R1 | — | Exception | VS-005 |
| RULE-INV-006 | Inventory Quantity Model | Proposed | R1 | — | Blocked | BAC-21, BAC-22 |
| RULE-INV-007 | Every Stock Change Is a Recorded Movement | Confirmed | R1 | — | Refused | BAC-21 |
| RULE-INV-008 | Quantities Agree With Movements | Derived | R1 | — | Exception | VS-007, VS-009 |
| RULE-INV-009 | Movements Are Never Altered | Derived | R1 | — | Refused | VS-009 |
| RULE-INV-010 | Stock Changes Need a Reason | Confirmed | R1 | — | Refused | VS-004 |
| RULE-INV-011 | Goods Receiving Increases Sellable Stock | Confirmed | R1 | — | Refused | VS-006 |
| RULE-INV-012 | Damaged Stock Is Not Sellable | Confirmed | R1 | — | Refused | VS-006 |
| RULE-INV-013 | Returned Stock Awaits Inspection | Confirmed | R1 | — | Refused | VS-008 |
| RULE-INV-014 | Returned Stock Becomes Sellable Only by Decision | Confirmed | R1 | — | Refused | VS-008 |
| RULE-INV-015 | Adjustments Are Authorized and Explained | Confirmed | R1 | — | Refused | VS-004, VS-064 |
| RULE-INV-016 | Adjustments Respect Reservations | Derived | R1 | RULE-INV-005 | Exception | VS-005 |
| RULE-INV-017 | Review of Adjustments | Pending Decision | R1 | — | Held | BAC-23 |
| RULE-INV-018 | Every Change Is Attributable | Confirmed | R1 | — | Refused | BAC-21 |
| RULE-INV-019 | Reconciliation by Count | Proposed | R1 | — | Exception | BAC-22 |
| RULE-INV-020 | Low-Stock Visibility | Proposed | R1 | — | Blocked | BAC-27 |
| RULE-INV-021 | Store Sales Are Reflected in Online Stock | Pending Decision | R1 | — | Held | BAC-30 |
| RULE-INV-022 | Opening Stock | Proposed | R1 | — | Blocked | BAC-22 |
| RULE-RSV-001 | A Cart Reserves Nothing | Derived | R1 | — | Blocked | VS-014 |
| RULE-RSV-002 | Stock Is Reserved at Order Placement | Confirmed | R1 | — | Refused | BAC-09 |
| RULE-RSV-003 | Availability Is Rechecked at Order Placement | Confirmed | R1 | — | Refused | VS-002 |
| RULE-RSV-004 | Whole Lines Only | Derived | R1 | — | Refused | VS-003 |
| RULE-RSV-005 | Competing Orders | Derived | R1 | RULE-INV-002, RULE-INV-005 | Refused | VS-010 |
| RULE-RSV-006 | A Reservation Ends Exactly Once | Derived | R1 | — | Refused | VS-011, VS-013 |
| RULE-RSV-007 | Cancellation Releases the Reservation | Confirmed | R1 | — | Exception | VS-011, VS-044 |
| RULE-RSV-008 | Expiry Releases the Reservation | Confirmed | R1 | — | Exception | VS-015 |
| RULE-RSV-009 | Reservation Expiry Period | Pending Decision | R1 | — | Held | VS-015 |
| RULE-RSV-010 | Reservation After a Failed Payment | Proposed | R1 | — | Exception | VS-042 |
| RULE-RSV-011 | Stock Is Deducted at Handover | Proposed | R1 | — | Held | VS-012, VS-055 |
| RULE-RSV-012 | No Double Deduction | Derived | R1 | — | Exception | VS-012, VS-013 |
| RULE-RSV-013 | Unpaid Orders Reserve Like Paid Orders | Derived | R1 | — | Refused | BAC-09, BAC-11 |
| RULE-RSV-014 | Uncollected Pickup Orders | Pending Decision | R1 | — | Held | VS-056 |
| RULE-RSV-015 | Late Payment Confirmation | Pending Decision | R1 | — | Held | VS-016 |
| RULE-RSV-016 | Goods Returned From a Failed Delivery | Proposed | R1 | RULE-RSV-011 | Exception | BAC-17 |
| RULE-RSV-017 | Partial Fulfillment | Pending Decision | R1 | — | Held | BAC-15 |
| RULE-CUS-001 | Registration and Sign-In | Confirmed | R1 | — | Blocked | BAC-05 |
| RULE-CUS-002 | One Account per Identifier | Proposed | R1 | — | Refused | BAC-04, BAC-05 |
| RULE-CUS-003 | Verification of Contact Details | Pending Decision | R1 | — | Held | BAC-04, BAC-05 |
| RULE-CUS-004 | Only the Account Holder Uses the Account | Confirmed | R1 | — | Refused | BAC-05, BAC-32 |
| RULE-CUS-005 | Account Recovery | Proposed | R1 | — | Refused | BAC-05, BAC-32 |
| RULE-CUS-006 | Addresses Belong to One Account | Derived | R1 | — | Refused | BAC-05, BAC-32 |
| RULE-CUS-007 | Profile Changes Do Not Alter Orders | Derived | R1 | RULE-ORD-006 | Refused | BAC-05, BAC-14 |
| RULE-CUS-008 | Order History Is Private | Confirmed | R1 | — | Refused | BAC-05, BAC-06 |
| RULE-CUS-009 | Account Closure | Proposed | R1 | — | Refused | BAC-14, BAC-32 |
| RULE-CUS-010 | Personal Information Is Limited | Confirmed | R1 | — | Audit finding | BAC-32 |
| RULE-GST-001 | Purchase Without an Account | Confirmed | R1 | — | Blocked | BAC-04 |
| RULE-GST-002 | Only Necessary Details | Confirmed | R1 | — | Blocked | VS-017 |
| RULE-GST-003 | Guest Orders Are Full Orders | Derived | R1 | — | Blocked | BAC-04, BAC-14 |
| RULE-GST-004 | A Guest Sees Only Their Own Order | Confirmed | R1 | — | Refused | BAC-06 |
| RULE-GST-005 | An Order Reference Alone Is Not Enough | Derived | R1 | — | Refused | BAC-06 |
| RULE-GST-006 | Guest Verification Method | Pending Decision | R1 | — | Held | BAC-06 |
| RULE-GST-007 | Guest Communication | Confirmed | R1 | — | Blocked | BAC-04, BAC-25 |
| RULE-GST-008 | Guest Requests | Proposed | R1 | — | Refused | BAC-04, BAC-28 |
| RULE-GST-009 | Guest Data Retention | Pending Decision | R1 | — | Held | BAC-32 |
| RULE-GST-010 | Guest Orders and Later Accounts | Pending Decision | R1 | — | Held | BAC-05, BAC-06 |
| RULE-CART-001 | Collecting Several Products | Confirmed | R1 | — | Blocked | BAC-07 |
| RULE-CART-002 | Only Purchasable Items | Derived | R1 | RULE-CAT-004, RULE-CAT-008 | Refused | BAC-01 |
| RULE-CART-003 | A Cart Line Is One SKU | Derived | R1 | — | Refused | BAC-01 |
| RULE-CART-004 | One Line per SKU | Proposed | R1 | — | Blocked | BAC-07 |
| RULE-CART-005 | Valid Quantities | Proposed | R1 | — | Refused | BAC-07 |
| RULE-CART-006 | Quantity Against Availability | Proposed | R1 | RULE-CART-007 | Refused | BAC-01, BAC-08 |
| RULE-CART-007 | A Cart Is Not a Commitment | Derived | R1 | — | Blocked | VS-014 |
| RULE-CART-008 | Carts Reflect Current Conditions | Derived | R1 | RULE-PRI-006, RULE-RSV-003 | Blocked | BAC-07, BAC-08 |
| RULE-CART-009 | Cart Amounts State Their Currency | Confirmed | R1 | — | Blocked | BAC-03, BAC-26 |
| RULE-CART-010 | Cart Persistence and Expiry | Pending Decision | R1 | — | Held | BAC-07 |
| RULE-CART-011 | Guest and Registered Carts | Pending Decision | R1 | — | Held | BAC-07 |
| RULE-CHK-001 | Guest or Registered Checkout | Confirmed | R1 | — | Blocked | VS-017 |
| RULE-CHK-002 | Contact Details Are Required | Proposed | R1 | — | Refused | BAC-04, BAC-10 |
| RULE-CHK-003 | Delivery Orders Need an Address | Derived | R1 | — | Refused | VS-022 |
| RULE-CHK-004 | Delivery Only Within the Service Area | Pending Decision | R1 | — | Held | VS-022 |
| RULE-CHK-005 | Pickup Orders Need a Pickup Location | Derived | R1 | — | Refused | BAC-16 |
| RULE-CHK-006 | One Fulfillment Method per Order | Confirmed | R1 | — | Refused | BAC-10 |
| RULE-CHK-007 | Payment Method Must Suit the Fulfillment Method | Confirmed | R1 | — | Refused | VS-018, VS-019 |
| RULE-CHK-008 | Prices and Stock Are Verified at Placement | Confirmed | R1 | — | Refused | BAC-08, BAC-13 |
| RULE-CHK-009 | The Total Is Shown Before Confirmation | Confirmed | R1 | — | Refused | VS-023 |
| RULE-CHK-010 | The Delivery Charge Is Known Before Confirmation | Derived | R1 | — | Refused | BAC-07 |
| RULE-CHK-011 | One Attempt, One Order | Derived | R1 | — | Refused | VS-020 |
| RULE-CHK-012 | Customer Agreement to Terms | Pending Decision | R1 | — | Held | BAC-32, BAC-33 |
| RULE-CHK-013 | Interrupted Checkout | Derived | R1 | — | Blocked | VS-021 |
| RULE-CHK-014 | Failed Checkout | Derived | R1 | — | Exception | BAC-09, BAC-13 |
| RULE-CHK-015 | Explicit Customer Confirmation | Confirmed | R1 | — | Refused | BAC-13 |
| RULE-ORD-001 | Unique Order Reference | Confirmed | R1 | — | Blocked | VS-024 |
| RULE-ORD-002 | Order Creation | Confirmed | R1 | — | Refused | VS-024 |
| RULE-ORD-003 | Order Confirmation | Proposed | R1 | — | Blocked | VS-038 |
| RULE-ORD-004 | Order Line Snapshot | Confirmed | R1 | — | Refused | VS-025 |
| RULE-ORD-005 | Currency, Rate, and Total Snapshot | Confirmed | R1 | — | Refused | BAC-14 |
| RULE-ORD-006 | Contact and Address Snapshot | Derived | R1 | — | Refused | BAC-04, BAC-14 |
| RULE-ORD-007 | Catalog Changes Do Not Alter Orders | Confirmed | R1 | — | Refused | VS-025 |
| RULE-ORD-008 | Defined Order Stages | Confirmed | R1 | — | Refused | BAC-13 |
| RULE-ORD-009 | Independent States | Confirmed | R1 | — | Blocked | VS-027 |
| RULE-ORD-010 | State Changes Are Recorded | Derived | R1 | — | Audit finding | BAC-13, BAC-24 |
| RULE-ORD-011 | Order Modification | Pending Decision | R1 | — | Held | BAC-14, BAC-18 |
| RULE-ORD-012 | Order Completion | Confirmed | R1 | — | Refused | VS-027, VS-050 |
| RULE-ORD-013 | Orders Are Kept | Confirmed | R1 | — | Refused | BAC-14 |
| RULE-ORD-014 | Completed and Cancelled Are Final | Derived | R1 | — | Refused | VS-028 |
| RULE-ORD-015 | Order Exceptions | Proposed | R1 | — | Exception | BAC-17 |
| RULE-ORD-016 | Fulfillment by the Chosen Method | Confirmed | R1 | RULE-ORD-011 | Refused | BAC-15 |
| RULE-PAY-001 | Approved Payment Methods | Confirmed | R1 | — | Refused | BAC-11 |
| RULE-PAY-002 | Online Payments Must Be Verified | Confirmed | R1 | — | Refused | VS-016, VS-038 |
| RULE-PAY-003 | A Customer-Facing Result Is Not Evidence | Derived | R1 | — | Refused | VS-039 |
| RULE-PAY-004 | Every Attempt Is Recorded | Confirmed | R1 | — | Audit finding | BAC-26 |
| RULE-PAY-005 | One Payment, One Order | Derived | R1 | — | Exception | VS-070 |
| RULE-PAY-006 | Amount and Currency Are Checked | Derived | R1 | RULE-PAY-007 | Exception | VS-041 |
| RULE-PAY-007 | Overpayment and Underpayment | Pending Decision | R1 | — | Held | VS-041 |
| RULE-PAY-008 | No Duplicate Charge | Confirmed | R1 | — | Exception | VS-020 |
| RULE-PAY-009 | Duplicate Confirmations Have No Second Effect | Derived | R1 | — | Blocked | VS-040 |
| RULE-PAY-010 | Failed Payment | Derived | R1 | — | Blocked | VS-042 |
| RULE-PAY-011 | Payment Retry | Proposed | R1 | — | Refused | BAC-12 |
| RULE-PAY-012 | Pending Payment | Derived | R1 | — | Refused | VS-039 |
| RULE-PAY-013 | Expired Payment | Pending Decision | R1 | — | Held | BAC-09, BAC-12 |
| RULE-PAY-014 | Cash on Delivery Is Paid When Collected | Confirmed | R1 | — | Refused | VS-043 |
| RULE-PAY-015 | Pay at Pickup Is Paid Before Handover | Derived | R1 | — | Refused | VS-054 |
| RULE-PAY-016 | Offline Collections Are Recorded by the Collector | Proposed | R1 | — | Exception | BAC-26 |
| RULE-PAY-017 | Online-Paid Orders Are Released Only When Paid | Derived | R1 | — | Refused | VS-048 |
| RULE-PAY-018 | Payment Reversals | Pending Decision | R1 | — | Held | BAC-26 |
| RULE-PAY-019 | Provider Capabilities | Pending Decision | R1 | — | Held | BAC-11, BAC-19 |
| RULE-PAY-020 | Financial Traceability | Confirmed | R1 | — | Audit finding | BAC-26 |
| RULE-DLV-001 | Home Delivery | Confirmed | R1 | — | Blocked | BAC-15 |
| RULE-DLV-002 | Delivery Service Area | Pending Decision | R1 | RULE-CHK-004 | Held | BAC-15 |
| RULE-DLV-003 | Delivery Preparation | Confirmed | R1 | — | Refused | BAC-15 |
| RULE-DLV-004 | Packing | Proposed | R1 | — | Blocked | BAC-15 |
| RULE-DLV-005 | Delivery Assignment | Proposed | R1 | — | Refused | BAC-15 |
| RULE-DLV-006 | Dispatch Eligibility | Derived | R1 | — | Refused | VS-048, VS-049 |
| RULE-DLV-007 | Delivery Progress | Confirmed | R1 | — | Blocked | BAC-15 |
| RULE-DLV-008 | Delivery Confirmation | Confirmed | R1 | — | Refused | VS-050 |
| RULE-DLV-009 | Cash Is Collected at Handover | Derived | R1 | — | Exception | VS-043 |
| RULE-DLV-010 | Cash Handover | Proposed | R1 | — | Exception | BAC-26 |
| RULE-DLV-011 | Failed Delivery | Pending Decision | R1 | — | Held | VS-051 |
| RULE-DLV-012 | Delivery Rescheduling | Pending Decision | R1 | — | Held | BAC-17 |
| RULE-DLV-013 | Returned Packages | Derived | R1 | — | Refused | VS-051 |
| RULE-DLV-014 | Delivery Party | Pending Decision | R1 | — | Held | BAC-15, BAC-26 |
| RULE-DLV-015 | Delivery Time Estimates | Pending Decision | R1 | — | Held | BAC-15, BAC-25 |
| RULE-PUP-001 | In-Store Pickup | Confirmed | R1 | — | Blocked | BAC-16 |
| RULE-PUP-002 | Pickup Location | Pending Decision | R1 | — | Held | BAC-16 |
| RULE-PUP-003 | Pickup Preparation | Confirmed | R1 | — | Blocked | BAC-16 |
| RULE-PUP-004 | Ready for Pickup | Derived | R1 | — | Refused | VS-052 |
| RULE-PUP-005 | Ready-for-Pickup Notification | Confirmed | R1 | — | Exception | VS-052 |
| RULE-PUP-006 | The Collector Is Verified | Derived | R1 | — | Refused | VS-053 |
| RULE-PUP-007 | Pickup Verification Method | Pending Decision | R1 | — | Held | BAC-16 |
| RULE-PUP-008 | Online-Paid Pickup | Derived | R1 | — | Refused | BAC-12 |
| RULE-PUP-009 | Pickup Completion | Confirmed | R1 | — | Refused | VS-054, VS-055 |
| RULE-PUP-010 | Uncollected Orders | Pending Decision | R1 | — | Held | VS-056 |
| RULE-PUP-011 | Who Hands Over | Pending Decision | R1 | — | Held | BAC-16 |
| RULE-PUP-012 | Readiness Time Estimates | Pending Decision | R1 | — | Held | BAC-16 |
| RULE-CAN-001 | Orders Can Be Cancelled | Confirmed | R1 | — | Blocked | BAC-18 |
| RULE-CAN-002 | Cancellation Policy | Pending Decision | R1 | — | Held | BAC-18 |
| RULE-CAN-003 | Cancelling an Unpaid Order | Derived | R1 | — | Blocked | VS-044 |
| RULE-CAN-004 | Cancelling a Paid Order | Confirmed | R1 | — | Exception | VS-045 |
| RULE-CAN-005 | Cancellation Does Not Pay a Refund | Derived | R1 | — | Refused | VS-045 |
| RULE-CAN-006 | Delivered and Collected Orders Are Not Cancelled | Derived | R1 | — | Refused | VS-046 |
| RULE-CAN-007 | Cancelling a Dispatched Order | Pending Decision | R1 | — | Held | BAC-17, BAC-18 |
| RULE-CAN-008 | Cancellations Are Recorded | Derived | R1 | — | Audit finding | VS-047 |
| RULE-CAN-009 | Cancellation Notification | Confirmed | R1 | — | Exception | VS-047 |
| RULE-CAN-010 | Cancelling Before Handover | Proposed | R1 | RULE-RSV-011 | Blocked | BAC-09, BAC-18 |
| RULE-RET-001 | Return Requests Are Recorded | Proposed | R2 | — | Blocked | By inspection |
| RULE-RET-002 | Return Eligibility | Pending Decision | R1 | — | Held | BAC-33 |
| RULE-RET-003 | Return Decisions Are Recorded | Proposed | R1 | — | Audit finding | BAC-19, BAC-33 |
| RULE-RET-004 | Returns Relate to Delivered Goods | Derived | R1 | — | Refused | BAC-14, BAC-16, BAC-21 |
| RULE-RET-005 | Inspection of Returned Goods | Proposed | R2 | RULE-INV-013, RULE-INV-014 | Blocked | By inspection |
| RULE-RET-006 | Classification of Returned Goods | Derived | R1 | — | Refused | BAC-21 |
| RULE-RET-007 | A Return Is Not a Refund | Derived | R1 | — | Refused | BAC-19 |
| RULE-RET-008 | Return History | Proposed | R1 | — | Blocked | BAC-19 |
| RULE-REF-001 | Refunds Need Approval | Confirmed | R1 | — | Refused | VS-057, VS-058 |
| RULE-REF-002 | Approval and Processing Are Separate | Proposed | R1 | RULE-AUT-007 | Audit finding | VS-067 |
| RULE-REF-003 | Refund Approval Authority | Pending Decision | R1 | — | Held | BAC-23 |
| RULE-REF-004 | Refunds Are Recorded Against the Order and Payment | Confirmed | R1 | — | Refused | BAC-19 |
| RULE-REF-005 | Refunds Never Exceed the Refundable Amount | Derived | R1 | — | Refused | VS-059, VS-060, VS-061 |
| RULE-REF-006 | Only Paid Amounts Are Refunded | Derived | R1 | RULE-REF-005 | Refused | VS-063 |
| RULE-REF-007 | Full and Partial Refunds | Proposed | R1 | — | Blocked | BAC-19 |
| RULE-REF-008 | A Refund Is Complete Only When Paid | Derived | R1 | — | Refused | VS-057, VS-062 |
| RULE-REF-009 | Failed Refunds | Proposed | R1 | — | Exception | VS-062 |
| RULE-REF-010 | Duplicate Refund Requests | Derived | R1 | RULE-REF-005 | Refused | VS-061 |
| RULE-REF-011 | Refund Method, Currency, and Timing | Pending Decision | R1 | — | Held | BAC-19 |
| RULE-REF-012 | Delivery Charge Refunds | Pending Decision | R1 | — | Held | BAC-19 |
| RULE-REF-013 | Refund Notification | Confirmed | R1 | — | Exception | BAC-19 |
| RULE-REF-014 | Refund Reasons and History | Proposed | R1 | — | Audit finding | BAC-19, BAC-27 |
| RULE-SUP-001 | Receiving Without a Purchase Order | Confirmed | R1 | — | Blocked | BAC-20 |
| RULE-SUP-002 | Receipt Records | Proposed | R1 | — | Audit finding | BAC-20 |
| RULE-SUP-003 | Counted Quantities Are Recorded | Derived | R1 | — | Refused | BAC-20, BAC-22 |
| RULE-SUP-004 | Quantity Discrepancies | Proposed | R1 | — | Exception | BAC-20 |
| RULE-SUP-005 | Receipt Corrections | Derived | R1 | RULE-INV-009 | Refused | BAC-21 |
| RULE-SUP-006 | A Delivery Is Received Once | Derived | R1 | — | Exception | VS-007 |
| RULE-SUP-007 | Supplier Records | Proposed | R2 | — | Blocked | By inspection |
| RULE-SUP-008 | Supplier and Product Relationships | Proposed | R2 | — | Blocked | By inspection |
| RULE-SUP-009 | Purchase Cost | Pending Decision | R2 | — | Held | By inspection |
| RULE-SUP-010 | Purchase Orders | Proposed | R2 | — | Blocked | By inspection |
| RULE-PRM-001 | No Promotions in Release 1 | Derived | R1 | — | Refused | BAC-07 |
| RULE-PRM-002 | Promotion Eligibility and Validity | Proposed | R2 | — | Refused | By inspection |
| RULE-PRM-003 | Discounts Do Not Produce Negative Amounts | Proposed | R2 | — | Refused | BAC-07 |
| RULE-PRM-004 | Discounts Are Kept With the Order | Proposed | R2 | — | Refused | BAC-14 |
| RULE-PRM-005 | Promotion Policy | Pending Decision | R2 | — | Held | By inspection |
| RULE-PRM-006 | Refunds on Discounted Orders | Proposed | R2 | RULE-REF-005 | Refused | BAC-19 |
| RULE-LOC-001 | Khmer and English Storefront | Confirmed | R1 | — | Blocked | BAC-02 |
| RULE-LOC-002 | Language Selection | Confirmed | R1 | — | Blocked | BAC-02 |
| RULE-LOC-003 | Bilingual Published Content | Confirmed | R1 | — | Blocked | BAC-02 |
| RULE-LOC-004 | Incomplete Translations | Derived | R1 | RULE-CAT-007 | Blocked | VS-073 |
| RULE-LOC-005 | No Silent Substitution | Proposed | R1 | — | Blocked | BAC-02 |
| RULE-LOC-006 | Notification Language | Confirmed | R1 | — | Exception | VS-074 |
| RULE-LOC-007 | Language Is Kept With the Order | Derived | R1 | — | Blocked | VS-074 |
| RULE-LOC-008 | Default Language | Pending Decision | R1 | — | Held | BAC-02 |
| RULE-LOC-009 | Currency Presentation | Proposed | R1 | — | Blocked | BAC-03 |
| RULE-LOC-010 | Local Contact and Address Forms | Proposed | R1 | — | Blocked | BAC-10 |
| RULE-LOC-011 | Administration Dashboard Language | Pending Decision | R1 | — | Held | BAC-31 |
| RULE-LOC-012 | Content Ownership | Pending Decision | R1 | — | Held | BAC-02 |
| RULE-LOC-013 | Khmer Text Display | Proposed | R1 | — | Blocked | BAC-02 |
| RULE-AUT-001 | Role-Based Access | Confirmed | R1 | — | Refused | BAC-23 |
| RULE-AUT-002 | Individual Staff Accounts | Derived | R1 | — | Audit finding | BAC-21, BAC-24 |
| RULE-AUT-003 | Access Is Approved Before It Is Granted | Proposed | R1 | — | Audit finding | BAC-23 |
| RULE-AUT-004 | Access Is Removed Promptly | Proposed | R1 | — | Audit finding | BAC-23 |
| RULE-AUT-005 | Sensitive Operations Need Authorization | Confirmed | R1 | — | Refused | BAC-23 |
| RULE-AUT-006 | No Self-Approval | Proposed | R1 | — | Audit finding | BAC-23 |
| RULE-AUT-007 | Compensating Review | Proposed | R1 | — | Audit finding | VS-067 |
| RULE-AUT-008 | Administering Accounts Is Not Approving | Proposed | R1 | — | Audit finding | BAC-23 |
| RULE-AUT-009 | Reconciliation Is Separate From Collection | Proposed | R1 | — | Audit finding | BAC-23, BAC-26 |
| RULE-AUT-010 | Sensitive Information Is Restricted | Confirmed | R1 | — | Refused | VS-066 |
| RULE-AUT-011 | Unauthorized Attempts | Derived | R1 | — | Audit finding | VS-032, VS-036, VS-058, VS-064 |
| RULE-AUT-012 | Role Assignments | Pending Decision | R1 | — | Held | BAC-23 |
| RULE-AUT-013 | Business Settings | Confirmed | R1 | — | Refused | BAC-24 |
| RULE-AUT-014 | Access to Audit Records | Proposed | R1 | — | Audit finding | BAC-23, BAC-24 |
| RULE-AUD-001 | Administrative Actions Are Recorded | Confirmed | R1 | — | Audit finding | VS-065 |
| RULE-AUD-002 | What the Record Contains | Proposed | R1 | — | Audit finding | BAC-24 |
| RULE-AUD-003 | Reasons for Sensitive Actions | Proposed | R1 | — | Refused | BAC-21, BAC-23 |
| RULE-AUD-004 | Approvals Are Recorded | Derived | R1 | — | Audit finding | BAC-19, BAC-23 |
| RULE-AUD-005 | The Record Cannot Be Altered | Confirmed | R1 | — | Refused | VS-065 |
| RULE-AUD-006 | Audit Records Do Not Over-Expose | Derived | R1 | — | Audit finding | BAC-32 |
| RULE-AUD-007 | Audit Review | Proposed | R1 | — | Audit finding | BAC-23, BAC-24 |
| RULE-AUD-008 | Audit Retention | Pending Decision | R1 | — | Held | BAC-24 |
| RULE-AUD-009 | Actions on Behalf of an Order | Derived | R1 | — | Audit finding | BAC-21 |
| RULE-NOT-001 | Order Confirmation Notification | Confirmed | R1 | — | Exception | BAC-25 |
| RULE-NOT-002 | Payment Confirmation Notification | Confirmed | R1 | — | Exception | BAC-25 |
| RULE-NOT-003 | Payment Failure Communication | Proposed | R1 | — | Exception | BAC-12 |
| RULE-NOT-004 | Order Status Notifications | Confirmed | R1 | — | Exception | BAC-25 |
| RULE-NOT-005 | Delivery Notifications | Confirmed | R1 | — | Exception | BAC-25 |
| RULE-NOT-006 | One Notification per Event | Proposed | R1 | RULE-PAY-009 | Blocked | BAC-25 |
| RULE-NOT-007 | A Failed Notification Does Not Undo a Transaction | Derived | R1 | — | Exception | VS-072 |
| RULE-NOT-008 | Failed Notifications Are Visible | Pending Decision | R1 | — | Held | VS-072 |
| RULE-NOT-009 | Transactional and Marketing Messages | Proposed | R1 | — | Audit finding | BAC-32 |
| RULE-NOT-010 | Notification Channels | Pending Decision | R1 | — | Held | BAC-25 |
| RULE-NOT-011 | Staff Alerts | Proposed | R1 | — | Blocked | BAC-17 |
| RULE-NOT-012 | Notifications Do Not Over-Expose | Derived | R1 | — | Audit finding | BAC-32 |
| RULE-FIN-001 | Reconciliation Across All Payment Routes | Proposed | R1 | — | Exception | VS-068 |
| RULE-FIN-002 | Every Payment and Refund Reconciles to One Order | Derived | R1 | RULE-PAY-005 | Exception | VS-068, VS-070 |
| RULE-FIN-003 | Cash Collected Against Cash Handed Over | Proposed | R1 | — | Exception | VS-069 |
| RULE-FIN-004 | Discrepancies Are Recorded and Resolved | Proposed | R1 | — | Audit finding | VS-069 |
| RULE-FIN-005 | Distinct Financial Figures | Derived | R1 | — | Blocked | BAC-13, BAC-26 |
| RULE-FIN-006 | Settlement and Provider Fees | Pending Decision | R1 | — | Held | BAC-26 |
| RULE-FIN-007 | Order Value Is Not Revenue | Pending Decision | R1 | — | Held | BAC-26, BAC-27 |
| RULE-FIN-008 | Reconciliation Frequency and Responsibility | Pending Decision | R1 | — | Held | BAC-26 |
| RULE-FIN-009 | Tax and Invoices | Pending Decision | R1 | — | Held | BAC-07, BAC-26 |
| RULE-FIN-010 | Reconciliation Does Not Rewrite Records | Derived | R1 | — | Refused | BAC-26 |
| RULE-FIN-011 | Reports for Reconciliation | Proposed | R1 | — | Blocked | BAC-26, BAC-27 |
| RULE-DAT-001 | Business Identifiers Are Unique | Derived | R1 | — | Refused | BAC-07, BAC-26, BAC-29 |
| RULE-DAT-002 | Transaction History Is Preserved | Derived | R1 | — | Refused | BAC-14, BAC-21, BAC-26 |
| RULE-DAT-003 | Preservation Is Not Indefinite Retention of Personal Information | Pending Decision | R1 | — | Held | BAC-14, BAC-32 |
| RULE-DAT-004 | Corrections to Personal Information | Proposed | R1 | RULE-ORD-006 | Audit finding | BAC-05, BAC-32 |
| RULE-DAT-005 | Migrated Data Is Validated | Proposed | R1 | — | Blocked | BAC-29 |
| RULE-DAT-006 | Historical Data Migration | Pending Decision | R1 | — | Held | By inspection |
| RULE-DAT-007 | Record Retention | Pending Decision | R1 | — | Held | BAC-14 |
| RULE-DAT-008 | Financial Figures Are Consistent | Derived | R1 | — | Exception | VS-071 |

---

## 8. Product and Catalog Rules

### 8.1 Rules

Proposed owner: Administrator (STK-02). 12 rules: 3 confirmed, 5 derived, 3 proposed, 1 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-CAT-001 | One Product Record | Each product sold online has exactly one authoritative record, maintained in one place. | Confirmed | BR-CAT-001, BP-01 | Stated by the source. | — |
| RULE-CAT-002 | Category Before Publication | A product must belong to at least one category before it is published. | Derived | BR-CAT-002 | Customers browse by category, and BAC-29 expects every product on sale to have one. The category structure itself is undecided. | UBD-31 |
| RULE-CAT-003 | Publication Controls Visibility | Customers see a product only while it is published. Authorized staff decide when it is published and withdrawn. | Proposed | BR-CAT-007 | Restates a requirement that is still Proposed in BA-002. | — |
| RULE-CAT-004 | Published Is Not Purchasable | Publication and purchase eligibility are separate. A published SKU can be ordered only while it is active, has a USD price, and has available stock. | Derived | BR-CAT-005, BR-CAT-007, BR-INV-005 | Follows from showing availability from the stock record and never overselling. See DT-02. | — |
| RULE-CAT-005 | Minimum Information Before Publication | A product may be published only when it holds the minimum information the business has approved. | Pending Decision | BR-CAT-007, BR-CAT-006 | The minimum is not defined. No mandatory attributes are assumed for categories that are not yet known. | UBD-41, UBD-31 |
| RULE-CAT-006 | Product Images | A published product is presented with at least one image. | Proposed | BR-CAT-006 | The requirement is Proposed. The number and kind of images are not set. | UBD-41 |
| RULE-CAT-007 | Bilingual Product Information | Customer-facing information of a published product exists in Khmer and in English. | Confirmed | BR-CAT-008, DEC-06 | Which fields count as customer-facing depends on the approved minimum. | UBD-41, UBD-50 |
| RULE-CAT-008 | Withdrawal From Sale | Staff can withdraw a product or SKU from sale without deleting it. A withdrawn item cannot be added to a cart or ordered. Orders already placed for it are unaffected. | Derived | BR-ORD-007, BR-CAT-007 | Placed orders keep their own record of what was bought, so withdrawal cannot reach back into them. | — |
| RULE-CAT-009 | No Deletion of Referenced Products | A product or SKU that appears in any order, stock movement, payment, or refund record is never permanently deleted. It is archived. | Derived | BR-ORD-006, BR-ORD-007, BR-INV-006, BP-06 | Deleting it would break records the business must keep and retrieve. A product with no such history may be deleted. | — |
| RULE-CAT-010 | Archived Products | An archived product is neither visible to customers nor purchasable, and stays readable wherever historical records refer to it. | Derived | BR-ORD-006, BP-06 | Consequence of RULE-CAT-009. | — |
| RULE-CAT-011 | Availability From the Business's Stock Record | The availability shown to customers is taken only from the business's own stock record. | Confirmed | BR-CAT-005, BP-01 | Stated by the source. | UBD-01 |
| RULE-CAT-012 | Display of Unavailable Products | A published product with no available stock remains visible and is shown as unavailable; it cannot be ordered. | Proposed | BR-CAT-005 | Recommended so that customers can still find the product. Hiding it instead is an equally valid choice for the business. | — |

### 8.2 Published, Purchasable, Withdrawn, and Archived

These four conditions are often confused. They are distinct.

| Condition | Visible to customers | Can be ordered | Appears in past orders | Can be deleted |
|---|---|---|---|---|
| Not yet published | No | No | Not applicable | Yes, if it has no history (RULE-CAT-009) |
| Published and purchasable | Yes | Yes | Yes | No, once it has history |
| Published, not purchasable (no available stock) | Yes, shown as unavailable (RULE-CAT-012, proposed) | No | Yes | No, once it has history |
| Withdrawn from sale | No | No | Yes | No, once it has history |
| Archived | No | No | Yes | No |

**Permanent deletion.** A product or SKU that appears in an order, stock movement, payment, or refund must not be deleted, because the business must keep and be able to read those records (BR-ORD-006, BR-INV-006). A product created in error, with no such history, may be deleted.

**Required product information.** The product categories are not yet known (UBD-31), so no mandatory attributes are set here. BA-002 BAC-29 expects every product on sale to have a unique SKU, a USD price, a category, an image, and the agreed information in both languages. The agreed information is undecided (UBD-41).

---

## 9. Product Variant and SKU Rules

### 9.1 Rules

Proposed owner: Administrator (STK-02). 12 rules: 4 confirmed, 4 derived, 4 proposed, 0 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-SKU-001 | Every Sellable Item Has a SKU | Every item that can be sold carries a SKU. | Confirmed | BR-CAT-004, BP-02 | Stated by the source. | UBD-06 |
| RULE-SKU-002 | SKUs Are Unique | No two sellable items carry the same SKU. | Confirmed | BR-CAT-004 | Stated by the source. | UBD-06 |
| RULE-SKU-003 | A Product Without Variants Has One SKU | A product with no variants is sold as a single stock-tracked SKU. Stock, price, and order lines always attach to a SKU, never to a product directly. | Proposed | BR-CAT-003, BR-CAT-004, BR-INV-002 | The proposed domain principle. Recommended because it gives one model for stock and price whether or not a product has variants. How it is represented is not decided here. | — |
| RULE-SKU-004 | A Variant Belongs to One Product | Every variant belongs to exactly one product. | Derived | BR-CAT-003 | A variant is defined as a version of a product. | — |
| RULE-SKU-005 | Variant Combinations Are Unique | Within one product, no two variants have the same combination of distinguishing characteristics. | Derived | BR-CAT-003, BR-CAT-004 | Two identical variants would be one sellable item with two SKUs. Which characteristics apply depends on the product categories. | UBD-31 |
| RULE-SKU-006 | Stock Is Held per SKU | Stock quantities are recorded for each SKU separately. | Confirmed | BR-CAT-003, BR-INV-002 | Stated by the source. | — |
| RULE-SKU-007 | Price Is Held per SKU | Each SKU carries its own USD price. Variants of one product may carry different prices. | Derived | BR-CAT-003, BR-CUR-001 | Variants are sold separately. It is assumed, not confirmed, that the business wants variant prices to differ. | — |
| RULE-SKU-008 | Availability Is Determined per SKU | A SKU's purchase eligibility is decided on its own stock and status, independently of other variants of the same product. | Derived | BR-CAT-003, BR-CAT-005 | Follows from RULE-SKU-006. | — |
| RULE-SKU-009 | SKUs Are Not Reused | A SKU once assigned, including to an archived item, is not assigned to a different item. | Proposed | BR-CAT-004 | Reuse would make historical records ambiguous. Depends on the SKU standard the business adopts. | UBD-06 |
| RULE-SKU-010 | SKU Changes | The SKU of an item that has orders or stock movements is changed only by an authorized, recorded correction, and historical records keep the SKU as it was when they were made. | Proposed | BR-CAT-004, BR-ORD-007, BR-SEC-007 | Whether a SKU may be changed at all after first use is for the business to decide. | UBD-06 |
| RULE-SKU-011 | SKU Archival | A SKU with reserved stock or with orders not yet completed or cancelled cannot be archived. | Proposed | BR-INV-004, BR-ORD-008 | Archiving it would strand orders the business has accepted. | — |
| RULE-SKU-012 | Order Lines Identify the SKU | Every order line identifies the SKU sold and keeps that SKU as it was when the order was placed. | Confirmed | BR-ORD-007, BP-06 | Stated by the source. | — |

### 9.2 Evaluation of the Proposed Domain Principle

**The principle:** every sellable item has a stock-tracked SKU, including a product that has no variants.

| Question | Assessment |
|---|---|
| Is it supported by the requirements? | Partly. BR-CAT-004 confirms that every sellable item carries a unique SKU, and BR-CAT-003 confirms that variants are sold and stocked separately. Neither says how a product without variants is treated. |
| What does it give the business? | One way of holding stock, price, and order lines, whether or not a product has variants. Staff learn one procedure. Reports and counts treat every item alike. |
| What is the alternative? | Holding stock and price on the product when it has no variants, and on the variant when it has. That gives two procedures and two places where the same rules must be kept true. |
| What does it cost? | A product without variants needs a SKU assigned, even if the business has never used one for it (UBD-06). |
| Recommendation | Adopt the principle (RULE-SKU-003). It is **Proposed** and needs business approval. How it is represented in data is not decided here. |

---

## 10. Pricing Rules

### 10.1 Rules

Proposed owner: Business Owner (STK-01). 16 rules: 7 confirmed, 6 derived, 1 proposed, 2 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-PRI-001 | Prices Are Set in USD | The price of every SKU is set and maintained in USD. | Confirmed | BR-CUR-001, DEC-08 | Stated by the source. | — |
| RULE-PRI-002 | The Business's Price Is Authoritative | The price charged is the business's current recorded price at the moment the order is placed. A price supplied by the customer's device is never accepted. | Confirmed | BR-SAL-005, BP-01 | Stated by the source. | — |
| RULE-PRI-003 | Valid Prices | A SKU cannot be published without a USD price, and a price is never negative. | Proposed | BR-CUR-001, BR-CUR-008 | Whether a price of zero is permitted is not decided. | — |
| RULE-PRI-004 | Price Change Authority | Only authorized staff may change a price. Every change records who made it, when, the previous price, and the new price. | Confirmed | BR-SEC-005, BR-SEC-007 | Who is authorized is undecided. | UBD-27 |
| RULE-PRI-005 | Price Changes Are Not Retroactive | A price change applies to orders placed after it. It does not alter any order already placed. | Confirmed | BR-ORD-007, BP-06 | Stated by the source. | — |
| RULE-PRI-006 | Carts Show the Current Price | Whenever a cart is shown, and again at checkout, its amounts are calculated from the current price. | Derived | BR-SAL-005, BR-SAL-002 | A cart holds no price guarantee (RULE-CART-007). | — |
| RULE-PRI-007 | Prices Are Verified at Order Placement | Prices are verified at the moment the order is placed, immediately before it is created. | Confirmed | BR-ORD-001, BR-SAL-005 | Stated by the source. | — |
| RULE-PRI-008 | Customer Confirms a Changed Total | If a price, charge, or total has changed since the customer last saw it, the order is not placed until the customer has seen the new total and confirmed it. | Derived | BR-SAL-008, BR-ORD-001 | BAC-07 requires the confirmed order to match exactly the total the customer saw. | — |
| RULE-PRI-009 | Line Subtotal | A line subtotal is the unit price multiplied by the quantity. | Derived | BR-CUR-008, BR-SAL-008 | Definition needed for an itemized total. | — |
| RULE-PRI-010 | Order Subtotal | The order subtotal is the sum of the line subtotals. | Derived | BR-CUR-008, BR-SAL-008 | Definition needed for an itemized total. | — |
| RULE-PRI-011 | Order Total | The order total is the order subtotal, less any discount, plus any delivery charge, plus any tax that applies. It is never negative. | Derived | BR-SAL-008, BR-CUR-008 | The components are fixed by BR-SAL-008. Tax treatment and delivery pricing are undecided, and discounts are not in Release 1. | UBD-14, UBD-22 |
| RULE-PRI-012 | Delivery Charge | A delivery order carries the delivery charge set by the approved delivery pricing. A pickup order carries no delivery charge. | Pending Decision | BR-SAL-008, BR-FUL-001 | The pricing is not defined. | UBD-14 |
| RULE-PRI-013 | Tax | Whether prices include tax, which taxes apply, and how tax appears in the total follow the approved tax treatment. | Pending Decision | BR-SAL-008 | Launch-critical. No rate or treatment is assumed. | UBD-22 |
| RULE-PRI-014 | Order Totals Are Preserved | Once an order is placed, its total and the components of that total do not change. Later cancellations and refunds are recorded separately and do not rewrite it. | Confirmed | BR-ORD-007, BP-06 | Stated by the source. | — |
| RULE-PRI-015 | Paid, Refunded, and Outstanding Amounts | The amount paid is the sum of verified or collected payments for the order. The amount refunded is the sum of completed refunds. The outstanding amount is the order total less the amount paid, and is never less than zero. | Derived | BR-PAY-011, BR-ORD-009 | Definitions needed to decide completion and refundable amounts. An amount paid above the total is an overpayment (RULE-PAY-007). | — |
| RULE-PRI-016 | Exact Calculation | Monetary calculations are exact. No amount is produced by approximate arithmetic. | Confirmed | BR-CUR-008, BP-10 | Stated by the source. | — |

### 10.2 Business Meaning of Monetary Terms

| Term | Business meaning | Rule |
|---|---|---|
| Unit price | The price of one unit of a SKU, in USD, as recorded by the business when the order is placed. | RULE-PRI-001, RULE-PRI-002 |
| Quantity | The number of units of one SKU on an order line. | RULE-CART-005 |
| Line subtotal | Unit price multiplied by quantity. | RULE-PRI-009 |
| Order subtotal | The sum of the line subtotals. | RULE-PRI-010 |
| Discount | A reduction the business grants. Not applied in Release 1. | RULE-PRM-001 |
| Delivery charge | The amount charged for delivering the order. Nil for pickup. The pricing is undecided. | RULE-PRI-012 |
| Tax | Any tax the business must charge or show. The treatment is undecided. | RULE-PRI-013 |
| Order total | Order subtotal, less discount, plus delivery charge, plus tax where applicable. The amount the customer agrees to pay. | RULE-PRI-011 |
| Amount paid | The sum of payments verified or collected for the order. | RULE-PRI-015 |
| Amount refunded | The sum of refunds completed for the order. | RULE-PRI-015 |
| Outstanding amount | Order total less amount paid. Never less than zero. | RULE-PRI-015 |
| Refundable amount | Amount paid, less refunds completed, less refunds approved or in process. | RULE-REF-005 |

### 10.3 Illustrative Calculation

**Example only.** The prices and the delivery charge are invented to show the arithmetic. They are not proposed prices or fees. Tax is left out because its treatment is undecided (UBD-22); it is not assumed to be nil.

| Step | Calculation | Amount |
|---|---|---|
| Line 1 subtotal | USD 12.50 × 2 units | USD 25.00 |
| Line 2 subtotal | USD 4.00 × 3 units | USD 12.00 |
| Order subtotal | 25.00 + 12.00 | USD 37.00 |
| Discount | None in Release 1 | USD 0.00 |
| Delivery charge | Hypothetical | USD 1.50 |
| Tax | Treatment undecided | Not shown |
| **Order total** | 37.00 − 0.00 + 1.50 | **USD 38.50** |
| Amount paid, once verified | | USD 38.50 |
| Outstanding amount | 38.50 − 38.50 | USD 0.00 |
| A refund of line 2 is completed | | USD 12.00 |
| Amount refunded | | USD 12.00 |
| Refundable amount remaining | 38.50 − 12.00 | USD 26.50 |

The order total remains USD 38.50 after the refund (RULE-PRI-014). The refund is a separate record.

---

## 11. Currency Conversion Rules

### 11.1 Rules

Proposed owner: Accountant (STK-05). 18 rules: 7 confirmed, 5 derived, 1 proposed, 5 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-CUR-001 | Supported Currencies | The platform records and presents amounts in USD and KHR only. | Confirmed | DEC-07, BR-CUR-007 | Stated by the source. | — |
| RULE-CUR-002 | KHR Is Derived From USD | Every KHR price is the USD price converted at the exchange rate in force. KHR prices are not set independently. | Confirmed | BR-CUR-002, DEC-09, BP-17 | Stated by the source. | — |
| RULE-CUR-003 | One Rate in Force | Exactly one exchange rate is in force at any time. | Derived | BP-17, BR-CUR-004 | A controlled rate means there can be no doubt which rate applies. | — |
| RULE-CUR-004 | Controlled Exchange Rate | Only authorized staff may set the exchange rate. Every change records who made it, when, the previous rate, and the new rate. | Confirmed | BP-17, BR-SEC-007, BR-CUR-003 | Stated by the source. | UBD-27 |
| RULE-CUR-005 | Rate Source and Update Frequency | The rate is taken from the approved source and updated at the approved frequency. | Pending Decision | BR-CUR-003 | Neither is defined. No provider or schedule is assumed. | UBD-07, UBD-08 |
| RULE-CUR-006 | Valid Rate | The rate in force is greater than zero. While no valid rate is in force, no KHR amount is shown or charged. | Derived | BR-CUR-002, BR-CUR-008 | A KHR amount cannot be derived without a rate. | — |
| RULE-CUR-007 | Rate Changes Are Not Retroactive | A rate change applies to conversions made after it. It does not alter any order, payment, or refund already recorded. | Confirmed | BR-ORD-007, BR-CUR-006 | Stated by the source. | — |
| RULE-CUR-008 | Consistent Conversion | At any given time the same rate and the same method are applied wherever an amount is converted. | Proposed | BR-CUR-004 | The requirement is Proposed. | — |
| RULE-CUR-009 | One Rounding Rule | Converted amounts are rounded by one approved rule, applied the same way everywhere. | Pending Decision | BR-CUR-009, BR-LOC-005 | The rule is not defined. No rounding policy is assumed. | UBD-09 |
| RULE-CUR-010 | Every Amount States Its Currency | Every monetary amount recorded or presented states its currency. | Confirmed | BR-CUR-007, BP-11 | Stated by the source. | — |
| RULE-CUR-011 | Order Currency | Each order has one order currency, fixed when the order is placed. The order total is stated in it and it does not change afterwards. | Derived | BR-SAL-008, BR-ORD-007 | The customer must know the amount and currency to pay, and the order keeps them. Which currencies a customer may choose for which payment method is undecided. | UBD-10 |
| RULE-CUR-012 | Payment Currency | A payment is accepted only in a currency the business has approved for that payment method. | Pending Decision | BR-PAY-001, BR-CUR-005 | Depends on what the payment provider accepts and on the cash the business takes. | UBD-10, UBD-11 |
| RULE-CUR-013 | Applied Rate Is Preserved | The rate applied to an order, and to any payment or refund converted between currencies, is kept with that record. | Confirmed | BR-ORD-007, BR-CUR-006 | Stated by the source. | — |
| RULE-CUR-014 | Customer Knows the Amount and Currency | Before confirming, the customer is shown the amount to pay and the currency in which it will be paid. | Confirmed | BR-CUR-005, BR-SAL-008 | Stated by the source. | UBD-54 |
| RULE-CUR-015 | Refund Currency | The currency of a refund, and the rate applied where it differs from the payment currency, follow the approved refund policy. | Pending Decision | BR-RET-004, BR-CUR-006 | Not defined. No refund exchange rate policy is assumed. | UBD-21 |
| RULE-CUR-016 | Settlement Currency | The currency in which the payment provider settles to the business is recorded separately from the order currency and the payment currency. | Pending Decision | BR-PAY-010, BR-CUR-007 | Not known until a provider is chosen. | UBD-10, UBD-11 |
| RULE-CUR-017 | Currencies Are Not Mixed in Reports | A report states the currency of every figure. Amounts in different currencies are not added together unless the conversion and its rate are stated. | Derived | BR-CUR-007, BR-RPT-003 | An added figure without a currency would be meaningless. The reporting currency itself is undecided. | UBD-59 |
| RULE-CUR-018 | Display Currency Is Not a Commitment | Showing a price in a currency does not change the USD base price, and does not by itself fix the order currency. | Derived | BR-CUR-005, BR-CUR-001 | Keeps display, base, and order currency distinct. | UBD-54 |

### 11.2 Six Currencies That Must Not Be Confused

These are six different things. They may coincide for a given order, and they must never be assumed to.

| Term | Business meaning | Status |
|---|---|---|
| Base pricing currency | The currency in which the business sets prices. | **Confirmed:** USD (DEC-08). |
| Display currency | The currency in which a price is shown to a customer at a given moment. | **Confirmed:** USD and KHR are both shown (BR-CUR-005). Whether together or one at a time is undecided (UBD-54). |
| Order currency | The currency in which an order's total is stated and fixed. | **Derived** (RULE-CUR-011). Which currencies a customer may choose is undecided (UBD-10). |
| Payment currency | The currency in which the customer actually pays. | **Pending** (RULE-CUR-012). Depends on the payment method and provider (UBD-10, UBD-11). |
| Settlement currency | The currency in which the payment provider pays the business. | **Pending** (RULE-CUR-016). Unknown until a provider is chosen. |
| Reporting currency | The currency in which the business states its results and keeps its accounts. | **Pending** (RULE-CUR-017). Not decided (UBD-59). |

A customer might view a price in KHR, place the order in USD, pay through a provider that charges in USD, and have the business receive settlement in USD, while a cash-on-delivery customer pays the same order value in KHR notes. Every one of those amounts must state its currency and, where it was converted, the rate applied.

### 11.3 Illustrative Conversion

**Example only.** The exchange rates below are **hypothetical**, chosen to make the arithmetic easy to follow. They are not actual, current, or proposed rates. No rounding is applied, because the rounding rule is undecided (UBD-09).

| Step | Calculation | Result |
|---|---|---|
| Hypothetical rate in force | | 1 USD = 4,000 KHR |
| A SKU priced at USD 12.50 | 12.50 × 4,000 | KHR 50,000 |
| A SKU priced at USD 4.99 | 4.99 × 4,000 | KHR 19,960 before any rounding |
| An order is placed for the first SKU, in KHR | Order keeps: USD 12.50, rate 4,000, KHR 50,000 | KHR 50,000 |
| The rate is changed to a second hypothetical rate | | 1 USD = 4,100 KHR |
| The same SKU is now shown at | 12.50 × 4,100 | KHR 51,250 |
| The order already placed still shows | Unchanged (RULE-CUR-007, RULE-CUR-013) | KHR 50,000 at rate 4,000 |

The second row shows why a rounding rule is needed: KHR 19,960 may not be an amount the business wishes to show or can collect in cash. Which way it is rounded, and to what unit, is a decision for the business. The last row shows why the applied rate is kept with the order: without it, nobody could later explain the KHR 50,000.

**Refunds.** If that order were refunded after the rate changed, the customer could be owed KHR 50,000, or the KHR equivalent of USD 12.50 at the new rate, which is KHR 51,250. The two differ. Which applies is undecided (RULE-CUR-015, UBD-21).

---

## 12. Inventory Rules

### 12.1 Rules

Proposed owner: Inventory Manager (STK-03). 22 rules: 10 confirmed, 6 derived, 4 proposed, 2 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-INV-001 | Single Inventory Location | All stock sold through the platform is held and managed at one inventory location. | Confirmed | BR-INV-001, DEC-05 | Stated by the source. | UBD-32 |
| RULE-INV-002 | Inventory Cannot Be Oversold | The business never accepts an order for more units of a SKU than are available. | Confirmed | BR-INV-005, BP-03 | Stated by the source. | UBD-01 |
| RULE-INV-003 | Available Stock Is Derived | Available stock is sellable stock less reserved stock. It is always calculated from those two quantities and is never maintained as a separate figure. | Derived | BR-INV-003 | The business must be able to tell stock that can still be sold from stock already committed. A separately kept figure could drift from the two it depends on. | — |
| RULE-INV-004 | Sellable Stock Is Never Negative | The sellable quantity of a SKU is never less than zero. | Derived | BR-INV-002, BR-INV-005 | A negative quantity cannot match a physical quantity. | — |
| RULE-INV-005 | Reserved Stock Never Exceeds Sellable Stock | The reserved quantity of a SKU never exceeds its sellable quantity, so available stock is never negative. | Derived | BR-INV-003, BR-INV-005 | Otherwise the business would have committed units it does not hold. | — |
| RULE-INV-006 | Inventory Quantity Model | The physical stock of a SKU is the sum of its sellable stock, its damaged stock, and its returned stock awaiting inspection. Reserved stock is part of sellable stock, not an addition to it. | Proposed | BR-INV-002, BR-INV-009, BR-INV-010 | A proposed model, set out in Section 12.2. If online stock is allocated separately, sellable stock means the allocated quantity. | UBD-01 |
| RULE-INV-007 | Every Stock Change Is a Recorded Movement | Every change to a stock quantity is recorded as a movement stating what changed, by how much, why, when, and by whom. | Confirmed | BR-INV-006, BP-12, DEC-22 | Stated by the source. | — |
| RULE-INV-008 | Quantities Agree With Movements | For every SKU, each recorded quantity equals the approved opening quantity plus and minus all movements recorded since. | Derived | BR-INV-006, BR-MIG-006 | If it did not, some change would be unexplained. | UBD-05 |
| RULE-INV-009 | Movements Are Never Altered | A recorded movement is never changed or deleted. A mistake is corrected by a further recorded movement. | Derived | BR-INV-006, BP-12 | Altering history would destroy the traceability the record exists to give. | — |
| RULE-INV-010 | Stock Changes Need a Reason | No stock quantity changes without a stated business reason. | Confirmed | BR-INV-006 | Stated by the source. | — |
| RULE-INV-011 | Goods Receiving Increases Sellable Stock | Received goods are added to sellable stock only after their quantity and condition have been verified. Units found damaged are recorded as damaged stock. | Confirmed | BR-INV-007, BR-INV-009 | Stated by the source. | — |
| RULE-INV-012 | Damaged Stock Is Not Sellable | Damaged stock is recorded separately and is never available for sale. | Confirmed | BR-INV-009, BP-13 | Stated by the source. | — |
| RULE-INV-013 | Returned Stock Awaits Inspection | Returned goods are held apart from sellable stock until staff have assessed them. | Confirmed | BR-INV-010, BP-13 | Stated by the source. | UBD-20 |
| RULE-INV-014 | Returned Stock Becomes Sellable Only by Decision | Returned or recovered goods re-enter sellable stock only through a recorded staff decision, never automatically. | Confirmed | BR-RET-006, BP-13 | Stated by the source. | — |
| RULE-INV-015 | Adjustments Are Authorized and Explained | Only authorized staff may adjust a stock quantity, and every adjustment states its reason. | Confirmed | BR-SEC-009, BR-INV-008 | Who is authorized is undecided. | UBD-45 |
| RULE-INV-016 | Adjustments Respect Reservations | A reduction that would leave sellable stock below reserved stock is applied only together with identifying the orders whose reservations can no longer be met. Those orders are handled as exceptions. | Derived | BR-INV-005, BR-INV-003 | The goods are physically missing, so the record must be corrected, but RULE-INV-005 must still hold afterwards. | — |
| RULE-INV-017 | Review of Adjustments | Adjustments are reviewed or approved by the person the business appoints, who should not be the person who made them. | Pending Decision | BR-SEC-002, BR-SEC-009 | The authority is not appointed. No approval threshold is assumed. | UBD-45 |
| RULE-INV-018 | Every Change Is Attributable | Every inventory change is attributable to a named staff member or to an identified order. | Confirmed | BR-INV-013 | Stated by the source. | — |
| RULE-INV-019 | Reconciliation by Count | Recorded stock is compared with a physical count, and differences are corrected only through recorded adjustments. | Proposed | BR-INV-012 | The requirement is Proposed. How often counts are made is not defined. | UBD-01, UBD-45 |
| RULE-INV-020 | Low-Stock Visibility | Staff can see which SKUs are at or below the level the business has set for them. | Proposed | BR-INV-011 | The levels are for the business to set. None is assumed. | — |
| RULE-INV-021 | Store Sales Are Reflected in Online Stock | Stock sold over the counter in the physical store is reflected in the stock offered online by the method the business approves. | Pending Decision | BR-INV-014 | Launch-critical. See Section 12.4. No method is selected. | UBD-01, UBD-47 |
| RULE-INV-022 | Opening Stock | The movement history of every SKU begins with an opening quantity that has been physically counted and approved. | Proposed | BR-MIG-006, BR-MIG-005 | Both requirements are Proposed. | UBD-05 |

### 12.2 Inventory Quantity Model

The model below is **proposed** (RULE-INV-006). It gives every unit of stock exactly one place.

| Quantity | Business meaning | Maintained or derived |
|---|---|---|
| **Physical stock** | Every unit of a SKU that the business holds at the inventory location for online sale, in any condition. | Derived: sellable + damaged + returned awaiting inspection. |
| **Sellable stock** | Units fit for sale and held for online sale. Includes units reserved for orders. | Maintained. Changed only by recorded movements. |
| **Reserved stock** | Sellable units committed to orders that have been placed and not yet handed over, cancelled, or expired. | Maintained. Changed only by reservations being created, consumed, or released. |
| **Available stock** | Units a new order can still take. | **Derived: sellable − reserved.** Never maintained separately (RULE-INV-003). |
| **Damaged stock** | Units not fit for sale. | Maintained. Never part of sellable stock. |
| **Returned stock awaiting inspection** | Units that have come back and have not been assessed. | Maintained. Never part of sellable stock. |
| **Allocated online stock** | Under Approach B only ([Section 12.4](#124-physical-retail-inventory-synchronization)): the units set aside for online sale. | If Approach B is approved, sellable stock means this quantity. Not otherwise used. |

```mermaid
flowchart TB
    P[Physical stock]
    P --> S[Sellable stock]
    P --> D[Damaged stock]
    P --> R[Returned stock<br/>awaiting inspection]
    S --> RS[Reserved stock]
    S --> AV[Available stock<br/>= sellable − reserved]
```

**Why available stock is derived.** From a business point of view there is one question, "how many can I still sell?", and it has one answer: what is fit to sell, less what is already promised. If availability were kept as its own figure, it could disagree with the two facts it depends on, and the business would have no way of knowing which was right.

**The quantities must always satisfy:**

- sellable ≥ 0, damaged ≥ 0, returned awaiting inspection ≥ 0 (RULE-INV-004);
- 0 ≤ reserved ≤ sellable (RULE-INV-005);
- available = sellable − reserved ≥ 0 (RULE-INV-003);
- each maintained quantity = opening quantity ± the movements recorded since (RULE-INV-008).

### 12.3 Stock Movements

A stock movement is the record of one change to a maintained quantity. Each movement states the SKU, the quantity, the reason, the time, and the named person or identified order that caused it (RULE-INV-007, RULE-INV-018). Movements are never altered (RULE-INV-009).

| Business event | Effect on sellable | Effect on reserved | Effect on damaged | Effect on returned awaiting inspection | Rules |
|---|---|---|---|---|---|
| Opening stock approved | Set | — | Set | — | RULE-INV-022 |
| Goods received, sound | Increase | — | — | — | RULE-INV-011 |
| Goods received, damaged | — | — | Increase | — | RULE-INV-011, RULE-INV-012 |
| Order placed | — | Increase | — | — | RULE-RSV-002 |
| Order cancelled or expired before handover | — | Decrease | — | — | RULE-RSV-007, RULE-RSV-008 |
| Handover (proposed deduction event) | Decrease | Decrease | — | — | RULE-RSV-011 |
| Stock found damaged | Decrease | — | Increase | — | RULE-INV-012 |
| Goods returned by a customer | — | — | — | Increase | RULE-INV-013 |
| Returned goods assessed as sellable | Increase | — | — | Decrease | RULE-INV-014, RULE-RET-006 |
| Returned goods assessed as damaged | — | — | Increase | Decrease | RULE-RET-006 |
| Adjustment after a count | Increase or decrease | — | — | — | RULE-INV-015, RULE-INV-016 |
| Store sale, under Approach A | Decrease | — | — | — | RULE-INV-021 |

Creating and releasing a reservation changes what is available without any goods moving. Only the handover row removes goods and ends a reservation together. That is how the model avoids deducting stock twice (RULE-RSV-012).

### 12.4 Physical Retail Inventory Synchronization

**This is a launch-critical unresolved decision (UBD-01).** The platform has no POS (DEC-15), and the physical store continues to sell over the counter. If the store sells from the stock the platform offers, the platform's figure is too high until someone corrects it, and RULE-INV-002 is at risk. It is assumed, not confirmed, that store and online sales share stock (BA-001 ASM-10).

RULE-INV-021 requires store sales to be reflected by an approved method. The three approaches below were set out in BA-002 Section 26.2. **No approach is selected here.**

| Aspect | Approach A — Shared inventory with manual updates | Approach B — Separate online inventory allocation | Approach C — Existing retail system integration |
|---|---|---|---|
| Source of inventory authority | The platform's record, corrected by staff for store sales. Between corrections, the shelf is the truth and the record lags. | The platform's record is the authority for the allocated quantity. The store's stock is outside the platform. | The existing system for store sales; the platform for online reservations. Which prevails on disagreement must be agreed. |
| Staff responsibilities | Store Staff or the Inventory Manager record each store sale, or each batch of them, as a reasoned stock movement. A named person is accountable. | The Inventory Manager moves stock between the store and the online allocation by recorded movement. Store Staff must not sell from the allocation. | Staff use the existing system as now. Someone monitors that updates arrive and resolves failures. |
| Stock update requirements | Every store sale reduces sellable stock by an attributed movement, at an agreed frequency. | Each transfer in or out of the allocation is a movement. Store sales need no update. | Each store sale reaches the platform without staff action. |
| Reconciliation requirements | Frequent counts, since every missed update is an error. Frequency rises with sales volume. | Counts of the allocated stock only. Transfers are reconciled against movements. | Periodic comparison of the two records, and a count when they disagree. |
| Overselling risk | Highest. Online stock is wrong from each store sale until it is recorded. | Lowest, provided the allocation is physically or procedurally kept apart. | Low once working. Depends on how quickly and reliably updates arrive. |
| Operational failure scenarios | An update is forgotten or delayed in a busy period. A sale is recorded twice. The last unit is sold in the store while an online order for it is being placed. | Staff sell from the allocation to serve a customer in the store. Stock sits unsold in one channel while the other runs out. | The connection fails unnoticed. The two records use different item identifiers. The existing system cannot provide what is needed. |
| Business dependencies | Who Store Staff are and what they will do (UBD-47); how fast stock sells (UBD-34); adjustment authority (UBD-45). | Space or a procedure to keep stock apart (UBD-32); a policy for dividing stock between channels. | An existing system that can do it, which is unknown (UBD-02); item identifiers that match (UBD-06). Not available for the first release. |
| Rules that change | RULE-INV-021 becomes a duty to record store sales. RULE-INV-019 needs a high count frequency. | RULE-INV-006: sellable stock means the allocated quantity. Transfers become a movement reason. | RULE-INV-021 becomes a duty to monitor. A rule on which record prevails is needed. |

Under every approach the other inventory rules hold unchanged. What differs is how the sellable quantity is kept true.

One physical point applies to all three. Goods set aside for a pickup order are reserved but, under the proposed deduction rule, still in sellable stock until collected. They must be physically kept where the store will not sell them, whichever approach is chosen (RC-02).

---

## 13. Inventory Reservation Rules

### 13.1 Rules

Proposed owner: Inventory Manager (STK-03). 17 rules: 4 confirmed, 6 derived, 3 proposed, 4 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-RSV-001 | A Cart Reserves Nothing | Adding an item to a cart does not reserve stock. | Derived | BR-INV-004 | BR-INV-004 fixes reservation at order placement, so nothing earlier reserves. | — |
| RULE-RSV-002 | Stock Is Reserved at Order Placement | When an order is placed, stock is reserved for each of its lines. | Confirmed | BR-INV-004, BP-04 | Stated by the source. | — |
| RULE-RSV-003 | Availability Is Rechecked at Order Placement | Availability is checked again at the moment the order is placed, whatever the customer was shown earlier. | Confirmed | BR-SAL-006, BR-ORD-001 | Stated by the source. | — |
| RULE-RSV-004 | Whole Lines Only | An order is placed only if every line can be reserved in full. | Derived | BR-INV-005, BR-ORD-001 | An order is created only once its stock is verified. Placing part of an order would need a partial fulfillment policy, which does not exist. | UBD-56 |
| RULE-RSV-005 | Competing Orders | When several orders compete for the same units, reservations are granted only while units are available. The total reserved never exceeds sellable stock, however close together the orders arrive. | Derived | BR-INV-005 | Direct consequence of RULE-INV-002 and RULE-INV-005. | — |
| RULE-RSV-006 | A Reservation Ends Exactly Once | A reservation ends in exactly one way, by being consumed or by being released, and ends only once. | Derived | BR-INV-004, BP-05 | Ending it twice would deduct or restore stock twice. | — |
| RULE-RSV-007 | Cancellation Releases the Reservation | Cancelling an order before handover releases its reservations, and the units become available again. | Confirmed | BR-ORD-005, BP-05 | Stated by the source. | — |
| RULE-RSV-008 | Expiry Releases the Reservation | When an order expires, its reservations are released. | Confirmed | BR-INV-004, BP-05 | Stated by the source. | UBD-15 |
| RULE-RSV-009 | Reservation Expiry Period | An unpaid or unconfirmed order holds its stock for the approved period and no longer. | Pending Decision | BR-INV-004, BR-PAY-009 | No duration is defined, and none is assumed. | UBD-15 |
| RULE-RSV-010 | Reservation After a Failed Payment | A failed online payment does not by itself release the reservation. It is kept until the order is paid, cancelled, or expires. | Proposed | BR-PAY-009, BR-INV-004 | Recommended so that a customer who retries does not lose the stock. Depends on the expiry period. | UBD-15 |
| RULE-RSV-011 | Stock Is Deducted at Handover | Stock leaves sellable stock when the goods leave the business's custody: at dispatch for a delivery order, and at confirmed collection for a pickup order. The reservation is consumed in the same event. | Proposed | BR-INV-004, BR-FUL-007, BR-FUL-011 | The deduction event has not been established and needs approval. Handover is recommended because it is the moment the goods physically leave. | UBD-55 |
| RULE-RSV-012 | No Double Deduction | The units of an order line are deducted from sellable stock once. Consuming a reservation deducts them; nothing else deducts them again. | Derived | BR-INV-002, BR-INV-006 | A second deduction would make recorded stock lower than physical stock. | — |
| RULE-RSV-013 | Unpaid Orders Reserve Like Paid Orders | A cash-on-delivery or pay-at-pickup order reserves stock in the same way as an order paid online. | Derived | BR-INV-004, BR-PAY-002, BR-PAY-003 | BR-INV-004 reserves on placement and makes no exception for payment method. Whether such orders are held for a different period is undecided. | UBD-15, UBD-18 |
| RULE-RSV-014 | Uncollected Pickup Orders | The reservation of a pickup order that is not collected is released only when the order is resolved under the approved procedure. | Pending Decision | BR-FUL-013 | The holding period and the procedure are not defined. | UBD-18 |
| RULE-RSV-015 | Late Payment Confirmation | A payment verified after its order's reservation has ended does not produce a paid order without stock. The order is restored only if stock can be reserved again; otherwise the payment is returned. Which applies, and how, follows the approved policy. | Pending Decision | BR-PAY-004, BR-INV-005 | The policy is not defined. The constraint that stock is never oversold holds either way. | UBD-57, UBD-15 |
| RULE-RSV-016 | Goods Returned From a Failed Delivery | Goods that come back from a failed delivery have already been deducted. They re-enter sellable stock only by a recorded movement after assessment. | Proposed | BR-FUL-012, BP-13 | Follows from RULE-RSV-011 if that rule is approved. | UBD-19, UBD-55 |
| RULE-RSV-017 | Partial Fulfillment | An order is fulfilled in full. Fulfilling part of an order is not permitted unless the business approves a policy for it. | Pending Decision | BR-ORD-008 | No policy exists. | UBD-56 |

### 13.2 Reserving Is Not Removing

**Reserving** stock is a promise: the units are still on the shelf, still part of sellable stock, and no longer available to anyone else. **Deducting** stock is a physical fact: the units have left the business. The model keeps them apart so that neither is done twice.

| Question | Position | Status |
|---|---|---|
| Does adding to a cart reserve stock? | No. | Derived (RULE-RSV-001) |
| When is stock reserved? | When the order is placed. | Confirmed (RULE-RSV-002, BR-INV-004) |
| How long is it held for an unpaid order? | For the approved period. | **Pending — no duration exists (UBD-15)** |
| When is stock deducted? | At handover: dispatch for delivery, confirmed collection for pickup. | **Proposed — the event has never been established and needs approval (UBD-55)** |
| What ends a reservation? | Consumption at handover, or release on cancellation or expiry. Exactly one of them, once. | Derived (RULE-RSV-006) |

**The alternative to deducting at handover** is to deduct when the order is placed or confirmed. The business would then see stock fall sooner, and a cancelled order would need its stock put back by a second movement. Handover is proposed because the record then matches the shelf at every moment before the goods leave. The choice is the business's (UBD-55).

### 13.3 Illustrative Inventory Lifecycle

**Example only.** Quantities are invented. The example assumes the proposed deduction event (RULE-RSV-011).

| Step | Event | Sellable | Reserved | Available | Damaged | Returned awaiting inspection | Physical |
|---|---|---|---|---|---|---|---|
| 1 | Opening stock of ten units is approved | 10 | 0 | 10 | 0 | 0 | 10 |
| 2 | Order A is placed for three units | 10 | 3 | 7 | 0 | 0 | 10 |
| 3 | Order B is placed for two units | 10 | 5 | 5 | 0 | 0 | 10 |
| 4 | Order B is cancelled; its reservation is released | 10 | 3 | 7 | 0 | 0 | 10 |
| 5 | Order A is handed over; its reservation is consumed | 7 | 0 | 7 | 0 | 0 | 7 |
| 6 | Five units are received: four sound, one damaged | 11 | 0 | 11 | 1 | 0 | 12 |
| 7 | One unit of order A is returned by the customer | 11 | 0 | 11 | 1 | 1 | 13 |
| 8 | The returned unit is assessed as sellable | 12 | 0 | 12 | 1 | 0 | 13 |

What the example shows:

- **Step 2.** Reserving three units leaves seven available. Nothing has left the shelf, so sellable and physical stock are unchanged.
- **Step 4.** A cancellation before handover restores availability without any goods moving.
- **Step 5.** At handover, sellable and reserved both fall by three. Available stock is seven before and seven after. The three units are deducted once.
- **Step 7.** A returned unit raises physical stock and does not raise available stock.
- **Step 8.** It becomes available only after a recorded decision.
- **Check.** Ten opening, less three handed over, plus five received, plus one returned, is thirteen physical units, which equals 12 + 1 + 0.

```mermaid
stateDiagram-v2
    direction LR
    [*] --> Active: Order placed
    Active --> Consumed: Handover — stock deducted once
    Active --> Released: Order cancelled or expired — stock available again
    Consumed --> [*]
    Released --> [*]
```

---

## 14. Customer Account Rules

### 14.1 Rules

Proposed owner: Customer Support Representative (STK-06). 10 rules: 4 confirmed, 2 derived, 3 proposed, 1 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-CUS-001 | Registration and Sign-In | A customer can create an account and sign in to it. | Confirmed | BR-CUS-001, DEC-10 | Stated by the source. | — |
| RULE-CUS-002 | One Account per Identifier | Each account is identified by a contact identifier that no other account uses. | Proposed | BR-CUS-001, BR-CUS-003 | Prevents duplicate accounts. Which identifier is used is not decided. | UBD-25 |
| RULE-CUS-003 | Verification of Contact Details | Whether and how a contact detail is verified at registration follows the approved policy. | Pending Decision | BR-CUS-001, BR-CUS-003 | No verification policy is assumed. It depends on the notification channels. | UBD-25 |
| RULE-CUS-004 | Only the Account Holder Uses the Account | An account, and the personal information in it, is accessible only to its holder after they have been authenticated, and to authorized staff. | Confirmed | BR-SEC-003, BR-CUS-001 | The authentication mechanism is not defined here. | — |
| RULE-CUS-005 | Account Recovery | Access to an account is restored only to a person who can show control of a contact detail recorded on it. | Proposed | BR-CUS-001, BR-SEC-003 | The recovery mechanism is not defined here. | UBD-25 |
| RULE-CUS-006 | Addresses Belong to One Account | A saved address belongs to exactly one account and is usable only by that account. | Derived | BR-CUS-006, BR-CUS-005 | Addresses are personal information. | — |
| RULE-CUS-007 | Profile Changes Do Not Alter Orders | A customer may change their own details. A change does not alter any order already placed. | Derived | BR-ORD-007, BR-CUS-010 | Orders keep the details that applied when they were placed (RULE-ORD-006). | — |
| RULE-CUS-008 | Order History Is Private | A registered customer sees their own orders and nobody else's. | Confirmed | BR-SEC-010, BR-CUS-004 | Stated by the source. | — |
| RULE-CUS-009 | Account Closure | A customer account can be closed. Closing it does not delete the orders, payments, or refunds made through it. | Proposed | BR-ORD-006, BR-CUS-005 | What happens to the personal information in a closed account depends on legal obligations. | UBD-29 |
| RULE-CUS-010 | Personal Information Is Limited | Customer personal information is collected only as needed and used only for the business's legitimate purposes. | Confirmed | BR-CUS-005 | Stated by the source. | UBD-29 |

Authentication, recovery, and verification mechanisms are not defined in this document. RULE-CUS-003 to RULE-CUS-005 state only what must be true whatever mechanism is later chosen.

---

## 15. Guest Customer Rules

### 15.1 Rules

Proposed owner: Customer Support Representative (STK-06). 10 rules: 4 confirmed, 2 derived, 1 proposed, 3 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-GST-001 | Purchase Without an Account | A customer can buy without creating an account. | Confirmed | BR-CUS-002, DEC-10 | Stated by the source. | — |
| RULE-GST-002 | Only Necessary Details | A guest is asked only for the details needed for the order. | Confirmed | BR-SAL-003, BR-CUS-005 | Which details are needed depends on fulfillment method and notification channel. | UBD-25 |
| RULE-GST-003 | Guest Orders Are Full Orders | A guest order has the same reference, records, protections, and rules as a registered customer's order. | Derived | BR-CUS-002, BR-ORD-006 | Nothing in the requirements distinguishes the order itself by how the customer checked out. | — |
| RULE-GST-004 | A Guest Sees Only Their Own Order | A guest can check their own order and nobody else's. | Confirmed | BR-SEC-010, BR-CUS-008 | Stated by the source. | UBD-16 |
| RULE-GST-005 | An Order Reference Alone Is Not Enough | Order information is never disclosed on presentation of an order reference alone. | Derived | BR-SEC-010, BR-CUS-008 | A reference can be guessed, seen, or shared, so it cannot prove that the order belongs to the person asking. What else must be presented is undecided. | UBD-16 |
| RULE-GST-006 | Guest Verification Method | What a guest must present to view or act on an order follows the approved method. | Pending Decision | BR-CUS-008 | No method is assumed. | UBD-16 |
| RULE-GST-007 | Guest Communication | A guest is contacted about their order through the contact details given at checkout, in the language they chose. | Confirmed | BR-CUS-007, BR-CUS-003 | Stated by the source. | UBD-25 |
| RULE-GST-008 | Guest Requests | A guest can ask to cancel, return, or be refunded on the same terms as a registered customer, after the same verification as for viewing the order. | Proposed | BR-CUS-009, BR-CUS-002 | Staff apply the same check before acting for a guest. | UBD-16, UBD-40 |
| RULE-GST-009 | Guest Data Retention | How long a guest's personal information is kept follows the approved retention policy. | Pending Decision | BR-CUS-005 | No period is assumed. | UBD-29 |
| RULE-GST-010 | Guest Orders and Later Accounts | A guest order is not attached to a registered account unless the business approves a policy for it. | Pending Decision | BR-CUS-004, BR-CUS-008 | BA-004 RG-04 is a proposed gap, not an approved feature. Attaching an order needs proof that it belongs to the account holder. | UBD-58, UBD-16 |

### 15.2 Guest Order Privacy

A guest has no account to sign in to, so the question is what proves that an order is theirs. An order reference does not: it appears in messages, may be read out or shared, and may be guessable. RULE-GST-005 therefore rules out disclosure on a reference alone. What must be presented with it is for the business to decide (UBD-16), balancing a guest's convenience against the privacy of every other customer.

**Linking guest orders to an account** (BA-004 RG-04) is a proposed requirement gap, not an approved feature. RULE-GST-010 holds the position until the business decides: nothing is attached automatically. Attaching an order on the strength of a matching contact detail alone would let whoever controls that detail see the order, so the same verification question arises.

---

## 16. Shopping Cart Rules

### 16.1 Rules

Proposed owner: Business Owner (STK-01). 11 rules: 2 confirmed, 4 derived, 3 proposed, 2 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-CART-001 | Collecting Several Products | A customer can collect several SKUs in a cart before buying. | Confirmed | BR-SAL-002 | Stated by the source. | — |
| RULE-CART-002 | Only Purchasable Items | Only a published, active SKU can be added to a cart. | Derived | BR-CAT-005, BR-CAT-007 | Follows from RULE-CAT-004 and RULE-CAT-008. | — |
| RULE-CART-003 | A Cart Line Is One SKU | Each cart line identifies exactly one SKU. A product with variants cannot be added until a variant is chosen. | Derived | BR-CAT-003 | Variants are sold separately. | — |
| RULE-CART-004 | One Line per SKU | Adding a SKU that is already in the cart increases the quantity of the existing line. | Proposed | BR-SAL-002 | Avoids two lines for the same item at possibly different displayed prices. | — |
| RULE-CART-005 | Valid Quantities | A cart line has a quantity of at least one. Setting it to zero removes the line. | Proposed | BR-SAL-002 | Whether any product is sold in other than whole units depends on the product categories. | UBD-31 |
| RULE-CART-006 | Quantity Against Availability | A cart line's quantity cannot exceed the quantity available when it is set. | Proposed | BR-CAT-005, BR-INV-005 | An early warning to the customer only. It guarantees nothing (RULE-CART-007). | — |
| RULE-CART-007 | A Cart Is Not a Commitment | A cart is neither a reservation of stock nor a guarantee of price. Both are settled only when the order is placed. | Derived | BR-INV-004, BR-SAL-005 | Stock is reserved at placement, and the price charged is the price at placement. | — |
| RULE-CART-008 | Carts Reflect Current Conditions | Whenever a cart is shown, it reflects the current price and purchase eligibility of each line. A line that can no longer be bought is shown as such and is excluded from checkout. | Derived | BR-SAL-005, BR-SAL-006 | Follows from RULE-PRI-006 and RULE-RSV-003. | — |
| RULE-CART-009 | Cart Amounts State Their Currency | Every amount shown in a cart states its currency. | Confirmed | BR-CUR-007, BR-CUR-005 | Stated by the source. | UBD-54 |
| RULE-CART-010 | Cart Persistence and Expiry | Whether a cart is kept between visits, and for how long, follows the approved policy. | Pending Decision | BR-SAL-002 | BA-004 RG-03. No persistence or retention period is approved. | UBD-58 |
| RULE-CART-011 | Guest and Registered Carts | A guest's cart and a registered customer's cart obey the same rules. What happens to a guest's cart when the customer signs in follows the approved policy. | Pending Decision | BR-SAL-002 | Not defined. | UBD-58 |

### 16.2 Interrupted Purchases

BA-004 RG-03 asks what a customer finds on returning to an unfinished purchase. The rules settle only what must not happen: a cart never holds stock or a price (RULE-CART-007), and an unconfirmed checkout leaves nothing behind (RULE-CHK-013). Whether the cart itself is still there, and for how long, is not approved (RULE-CART-010, UBD-58). Whatever is decided, a cart that is kept must be brought up to date when it is shown again (RULE-CART-008).

---

## 17. Checkout Rules

### 17.1 Rules

Proposed owner: Business Owner (STK-01). 15 rules: 6 confirmed, 6 derived, 1 proposed, 2 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-CHK-001 | Guest or Registered Checkout | A customer can check out as a guest or with a registered account. | Confirmed | BR-SAL-003, BR-SAL-004, DEC-10 | Stated by the source. | — |
| RULE-CHK-002 | Contact Details Are Required | An order is not placed without the contact details needed to fulfill and support it, given in a form used in Cambodia. | Proposed | BR-CUS-003, BR-LOC-007 | Both requirements are Proposed. Which details are required depends on the notification channels. | UBD-25 |
| RULE-CHK-003 | Delivery Orders Need an Address | A delivery order is not placed without a delivery address. | Derived | BR-FUL-001, BR-CUS-006 | The business cannot deliver to an unknown place. | — |
| RULE-CHK-004 | Delivery Only Within the Service Area | A delivery order is placed only for an address within the approved delivery service area. | Pending Decision | BR-FUL-001, BR-SAL-009 | The area is not defined. | UBD-13 |
| RULE-CHK-005 | Pickup Orders Need a Pickup Location | A pickup order identifies the pickup location at which the customer will collect. | Derived | BR-FUL-002 | The customer and staff must both know where. Which locations exist is undecided. | UBD-32 |
| RULE-CHK-006 | One Fulfillment Method per Order | The customer chooses exactly one fulfillment method for each order: home delivery or in-store pickup. | Confirmed | BR-SAL-009, DEC-11 | Stated by the source. | — |
| RULE-CHK-007 | Payment Method Must Suit the Fulfillment Method | The customer is offered only the payment methods approved for the chosen fulfillment method. An order with any other combination is not placed. | Confirmed | BR-SAL-010, DEC-12, DEC-13 | See DT-01. | — |
| RULE-CHK-008 | Prices and Stock Are Verified at Placement | An order is placed only after its prices and its stock have been verified at that moment. | Confirmed | BR-ORD-001, BR-SAL-006 | Stated by the source. | — |
| RULE-CHK-009 | The Total Is Shown Before Confirmation | Before confirming, the customer sees the full amount to pay, what it is made up of, and its currency. The order placed matches it exactly. | Confirmed | BR-SAL-008 | Stated by the source. | UBD-22 |
| RULE-CHK-010 | The Delivery Charge Is Known Before Confirmation | The delivery charge for the order is determined and shown before the customer confirms. | Derived | BR-SAL-008 | It is a component of the total the customer must see. | UBD-14 |
| RULE-CHK-011 | One Attempt, One Order | One purchase attempt creates at most one order, however many times it is submitted. | Derived | BR-PAY-007, BR-SAL-011 | A second order from the same attempt would reserve stock twice and could charge the customer twice. | — |
| RULE-CHK-012 | Customer Agreement to Terms | Whether the customer must accept terms or policies before placing an order follows legal requirements and the approved policies. | Pending Decision | BR-CUS-005, BR-RET-002 | Depends on legal obligations and on the policies being published (BA-004 RG-02). | UBD-29 |
| RULE-CHK-013 | Interrupted Checkout | A checkout that is abandoned or interrupted before the customer confirms creates no order, no reservation, and no charge. | Derived | BR-ORD-001 | An order exists only once the customer confirms it. | UBD-58 |
| RULE-CHK-014 | Failed Checkout | When an order cannot be placed, the customer is told why, and no partial order, reservation, or charge remains. | Derived | BR-ORD-001, BR-INV-004 | Anything left behind would be stock or money held for an order that does not exist. | — |
| RULE-CHK-015 | Explicit Customer Confirmation | An order is placed only by the customer's explicit confirmation. | Confirmed | BR-ORD-001 | Stated by the source. | — |

### 17.2 Fulfillment and Payment Combinations

The combinations are **Confirmed** (DEC-12, DEC-13). They are set out as decision table [DT-01](#341-dt-01-fulfillment-and-payment-method-eligibility). What remains unresolved is not which combinations are allowed, but which online payment methods exist, in which currencies, and how they settle (UBD-10, UBD-11).

### 17.3 What Must Be True at the Moment of Placement

An order is placed only if all of the following hold at that moment. Each is checked then, whatever was checked earlier.

| Condition | Rule |
|---|---|
| The customer has explicitly confirmed | RULE-CHK-015 |
| Required contact details are present | RULE-CHK-002 |
| A fulfillment method is chosen, with an address or a pickup location | RULE-CHK-003 to RULE-CHK-006 |
| The payment method is allowed for that fulfillment method | RULE-CHK-007 |
| Every line is purchasable and can be reserved in full | RULE-CAT-004, RULE-RSV-003, RULE-RSV-004 |
| Prices are the current prices | RULE-PRI-007 |
| The customer has seen and confirmed the exact total and currency | RULE-CHK-009, RULE-PRI-008 |
| The same attempt has not already created an order | RULE-CHK-011 |

---

## 18. Order Management Rules

### 18.1 Rules

Proposed owner: Order Manager (STK-04). 16 rules: 10 confirmed, 3 derived, 2 proposed, 1 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-ORD-001 | Unique Order Reference | Every order has a unique reference that the customer and staff can quote. | Confirmed | BR-SAL-007, BR-ORD-002 | Stated by the source. | — |
| RULE-ORD-002 | Order Creation | An order is created only when the customer has confirmed it and its prices and stock have been verified. | Confirmed | BR-ORD-001 | Stated by the source. | — |
| RULE-ORD-003 | Order Confirmation | An order paid online is confirmed when its payment is verified. An order to be paid in cash on delivery or at pickup is confirmed when it is placed, unpaid. | Proposed | BR-PAY-004, BR-ORD-003, BR-PAY-002, BR-PAY-003 | Recommended. Whether offline-payment orders need a further check by staff before confirmation is for the business to decide. | UBD-56 |
| RULE-ORD-004 | Order Line Snapshot | Each order line keeps the product name, SKU, unit price, and quantity that applied when the order was placed. | Confirmed | BR-ORD-007, BP-06 | Stated by the source. | — |
| RULE-ORD-005 | Currency, Rate, and Total Snapshot | The order keeps its currency, the exchange rate applied, and its total and components as they were when it was placed. | Confirmed | BR-ORD-007 | Stated by the source. | — |
| RULE-ORD-006 | Contact and Address Snapshot | The order keeps the customer contact details and delivery address given for it. Later changes to a customer's profile or saved addresses do not alter it. | Derived | BR-ORD-007, BR-CUS-003 | The order must stay fulfillable and supportable as it was agreed. | — |
| RULE-ORD-007 | Catalog Changes Do Not Alter Orders | No change to a product, SKU, price, or category alters an order already placed. | Confirmed | BP-06, BR-ORD-007 | Stated by the source. | — |
| RULE-ORD-008 | Defined Order Stages | An order moves only through the defined stages, by the allowed transitions. | Confirmed | BR-ORD-003 | The stages are proposed in Section 32.2. | — |
| RULE-ORD-009 | Independent States | The state of the order, the state of its payment, and the state of its fulfillment are held and changed separately. None is inferred from another. Each can be seen separately by staff and by the customer. | Confirmed | BR-PAY-006, BR-ORD-004, BP-07 | Stated by the source. | — |
| RULE-ORD-010 | State Changes Are Recorded | Every change of order, payment, or fulfillment state records when it happened and who or what caused it. | Derived | BR-ORD-003, BR-SEC-006 | Staff must be able to explain how an order reached its state. | — |
| RULE-ORD-011 | Order Modification | After placement, the lines, quantities, fulfillment method, and address of an order change only as the approved modification policy allows. Until a policy is approved, a placed order is not edited; a change is made by cancelling it and placing a new order. | Pending Decision | BR-ORD-007, BR-ORD-005 | No policy exists. The interim position is proposed because it keeps the order record intact. | UBD-56 |
| RULE-ORD-012 | Order Completion | An order is complete only when the customer has the goods and payment has been received. | Confirmed | BR-ORD-009 | Stated by the source. | — |
| RULE-ORD-013 | Orders Are Kept | Every order, including completed and cancelled orders, is kept and can be retrieved. | Confirmed | BR-ORD-006 | How long is a retention question. | UBD-29 |
| RULE-ORD-014 | Completed and Cancelled Are Final | A completed or cancelled order is not reopened. Anything that happens afterwards is a return or a refund, recorded against the order. | Derived | BR-ORD-003, BR-ORD-006 | Reopening would rewrite a record the business must keep as it was. | — |
| RULE-ORD-015 | Order Exceptions | An order that cannot proceed normally is identifiable as an exception and is resolved by the responsible staff, with a record of what was done. | Proposed | BR-ORD-010 | The requirement is Proposed. | — |
| RULE-ORD-016 | Fulfillment by the Chosen Method | A confirmed order is fulfilled by the method the customer chose. | Confirmed | BR-ORD-008 | Changing the method after placement is an order modification (RULE-ORD-011). | UBD-56 |

### 18.2 What an Order Preserves

| Preserved with the order | Rule | Not affected by |
|---|---|---|
| Product name, SKU, unit price, quantity of each line | RULE-ORD-004 | Later changes to the product, SKU, or price |
| Order currency, exchange rate applied, total and its components | RULE-ORD-005 | Later rate, price, charge, or tax changes |
| Customer contact details and delivery address | RULE-ORD-006 | Later changes to the customer's profile or saved addresses |
| Language chosen | RULE-LOC-007 | Later changes of language |
| Fulfillment and payment method chosen | RULE-ORD-016, RULE-CHK-007 | — |

**Order modification** is not approved in any form. Until the business decides (UBD-56), RULE-ORD-011 proposes that a placed order is not edited, and that a change is made by cancelling and placing a new order. This is an interim position, chosen because it cannot corrupt the order record. It may be inconvenient, and the business may prefer to allow defined changes before preparation begins.

---

## 19. Payment Rules

### 19.1 Rules

Proposed owner: Accountant (STK-05). 20 rules: 6 confirmed, 8 derived, 2 proposed, 4 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-PAY-001 | Approved Payment Methods | Payment is taken by online payment, by cash on delivery for delivery orders, or at pickup for pickup orders, and by no other means. | Confirmed | BR-PAY-001, BR-PAY-002, BR-PAY-003, DEC-12, DEC-13 | Which online methods are offered depends on the provider. | UBD-11 |
| RULE-PAY-002 | Online Payments Must Be Verified | An online payment is treated as successful only after it has been verified against the payment provider's authoritative record. | Confirmed | BR-PAY-004, BP-08 | Stated by the source. | UBD-11 |
| RULE-PAY-003 | A Customer-Facing Result Is Not Evidence | A success message shown to the customer, or returned by the customer's device, is not evidence that a payment succeeded. | Derived | BR-PAY-004 | Such a message can be wrong, lost, or forged. Only verification counts. | — |
| RULE-PAY-004 | Every Attempt Is Recorded | Every payment attempt and its outcome are recorded against its order. | Confirmed | BR-PAY-005 | Stated by the source. | — |
| RULE-PAY-005 | One Payment, One Order | Every payment transaction is uniquely identified and belongs to exactly one order. | Derived | BR-PAY-005, BR-PAY-011 | A payment must be traceable to its order. | — |
| RULE-PAY-006 | Amount and Currency Are Checked | A payment is accepted as paying an order only when its verified amount and currency equal the amount due and the order currency. | Derived | BR-PAY-004, BR-CUR-007, BR-ORD-009 | Verification that ignored the amount would not establish that the order was paid. A difference is handled under RULE-PAY-007. | UBD-10 |
| RULE-PAY-007 | Overpayment and Underpayment | A verified payment that differs from the amount due is recorded as an exception and resolved under the approved policy. | Pending Decision | BR-PAY-004, BR-PAY-011 | No policy exists. | UBD-57 |
| RULE-PAY-008 | No Duplicate Charge | A customer is not charged more than once for the same order. | Confirmed | BR-PAY-007, BP-09 | Stated by the source. | — |
| RULE-PAY-009 | Duplicate Confirmations Have No Second Effect | A confirmation received more than once for the same payment changes the order, the stock, and the financial record only once. | Derived | BR-PAY-007, BR-PAY-005 | Providers can repeat confirmations. A second effect would record money that was not received. | — |
| RULE-PAY-010 | Failed Payment | When an online payment fails or is abandoned, the order is not treated as paid, and the customer is told. | Derived | BR-PAY-004, BR-PAY-009 | An unverified payment is not a payment. | UBD-15 |
| RULE-PAY-011 | Payment Retry | While an unpaid online order is still open, the customer may try again to pay for the same order. A retry does not create a second order. | Proposed | BR-PAY-009, BR-SAL-011 | Recommended. How long the order stays open is undecided. | UBD-15 |
| RULE-PAY-012 | Pending Payment | A payment that is neither verified nor failed is pending. A pending online payment does not allow the order to be prepared or released. | Derived | BR-PAY-004, BP-08 | Goods are not released on an unconfirmed payment. | — |
| RULE-PAY-013 | Expired Payment | An online order that remains unpaid at the end of the approved period expires. | Pending Decision | BR-INV-004, BR-PAY-009 | No period is defined. | UBD-15 |
| RULE-PAY-014 | Cash on Delivery Is Paid When Collected | A cash-on-delivery order is paid only when the cash collected at handover has been recorded. | Confirmed | BR-PAY-002, BR-PAY-012 | Stated by the source. | UBD-19 |
| RULE-PAY-015 | Pay at Pickup Is Paid Before Handover | For a pay-at-pickup order, payment is taken and recorded before the goods are handed over. | Derived | BR-PAY-003, BR-ORD-009 | Handing over unpaid goods would leave the business with neither goods nor money. | UBD-47 |
| RULE-PAY-016 | Offline Collections Are Recorded by the Collector | Cash collected on delivery and payments taken at pickup are recorded by the person who took them and are handed over. | Proposed | BR-PAY-012 | The requirement is Proposed. | UBD-19, UBD-47 |
| RULE-PAY-017 | Online-Paid Orders Are Released Only When Paid | An order to be paid online is not prepared for release until its payment is verified. | Derived | BP-08, BR-PAY-004 | BP-08 exists so that goods are not released on an unconfirmed payment. | — |
| RULE-PAY-018 | Payment Reversals | A reversal of a verified payment by the provider is recorded against the order and handled as an exception under the approved procedure. | Pending Decision | BR-PAY-011, BR-PAY-005 | Depends on what the provider supports. | UBD-11, UBD-57 |
| RULE-PAY-019 | Provider Capabilities | Rules that depend on a provider capability, such as authorization before capture or partial refund, apply only where the chosen provider supports it. | Pending Decision | BR-PAY-001, BR-PAY-008 | No provider is chosen, and providers differ. | UBD-11 |
| RULE-PAY-020 | Financial Traceability | Every payment and refund is traceable to its order, time, method, currency, and the person or source that recorded it. | Confirmed | BR-PAY-011 | Stated by the source. | — |

### 19.2 Stages That Must Not Be Confused

| Stage | Business meaning | Applies to |
|---|---|---|
| Payment initiation | The customer begins an online payment. Nothing has been received. | Online payment |
| Payment authorization | The provider holds or approves the amount without yet taking it. **Only if the chosen provider supports it** (RULE-PAY-019). | Online payment, possibly |
| Payment confirmation | The payment is verified against the provider's authoritative record. Only now is the order paid (RULE-PAY-002). | Online payment |
| Payment collection | Cash or other payment is taken at handover and recorded. Only now is the order paid (RULE-PAY-014, RULE-PAY-015). | Cash on delivery; pay at pickup |
| Payment settlement | The provider pays the business, possibly less fees and possibly in another currency (RULE-FIN-006). | Online payment |
| Payment reconciliation | The Accountant matches what was received against orders (RULE-FIN-001). | All routes |
| Refund | Money is returned to the customer after approval (Section 23). | All routes |

No payment gateway is selected. Rules that would depend on one provider's capabilities are marked Pending Decision.

---

## 20. Delivery Rules

### 20.1 Rules

Proposed owner: Order Manager (STK-04). 15 rules: 4 confirmed, 3 derived, 3 proposed, 5 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-DLV-001 | Home Delivery | The business delivers orders to the customer's address. | Confirmed | BR-FUL-001, DEC-11 | Stated by the source. | UBD-12 |
| RULE-DLV-002 | Delivery Service Area | Delivery is offered only within the approved service areas. | Pending Decision | BR-FUL-001 | No area is defined. See RULE-CHK-004. | UBD-13 |
| RULE-DLV-003 | Delivery Preparation | A delivery order is recorded as prepared only when all its items have been picked. | Confirmed | BR-FUL-003 | Stated by the source. | — |
| RULE-DLV-004 | Packing | The business knows whether each order has been packed and is ready to leave. | Proposed | BR-FUL-004 | The requirement is Proposed. | — |
| RULE-DLV-005 | Delivery Assignment | Each delivery order is assigned to a delivery party who is responsible for it. | Proposed | BR-FUL-005 | The requirement is Proposed. Who delivers is undecided. | UBD-12 |
| RULE-DLV-006 | Dispatch Eligibility | An order is dispatched only when it is confirmed, prepared, and assigned, and, if it is to be paid online, paid. | Derived | BP-08, BR-FUL-003, BR-FUL-005 | See DT-07. | — |
| RULE-DLV-007 | Delivery Progress | Staff and the customer can see how far a delivery has progressed. | Confirmed | BR-FUL-006 | The detail available depends on who delivers. | UBD-12 |
| RULE-DLV-008 | Delivery Confirmation | An order is treated as delivered only after delivery has been confirmed. | Confirmed | BR-FUL-007 | How confirmation is obtained depends on who delivers. | UBD-12 |
| RULE-DLV-009 | Cash Is Collected at Handover | The goods of a cash-on-delivery order are handed over only against payment of the amount due. | Derived | BR-PAY-002, BR-ORD-009 | Otherwise the order could never be completed. | UBD-19 |
| RULE-DLV-010 | Cash Handover | Cash collected on delivery is handed over to the business and the handover is recorded. | Proposed | BR-PAY-012 | When and to whom is undecided. | UBD-19 |
| RULE-DLV-011 | Failed Delivery | A delivery that does not succeed is recorded with its reason and resolved under the approved procedure, including what happens to the goods and to any payment. | Pending Decision | BR-FUL-012 | The procedure is not defined. | UBD-19 |
| RULE-DLV-012 | Delivery Rescheduling | Whether a failed delivery is attempted again, how often, and at whose cost follow the approved procedure. | Pending Decision | BR-FUL-012 | Not defined. | UBD-19 |
| RULE-DLV-013 | Returned Packages | Goods returned from a delivery are received back by a recorded movement and assessed before they can be sold again. | Derived | BP-13, BR-FUL-012 | Returned products do not automatically become available for sale. | UBD-19 |
| RULE-DLV-014 | Delivery Party | Who delivers, and how the delivery party records assignment, confirmation, and cash, follow the approved delivery arrangement. | Pending Decision | BR-FUL-005, BR-PAY-012 | No provider is selected, and no delivery application is assumed. | UBD-12 |
| RULE-DLV-015 | Delivery Time Estimates | No delivery time is promised to a customer unless the business has approved the basis for it. | Pending Decision | BR-FUL-001, BR-NOT-004 | BA-004 RG-06 is a proposed gap. No service level exists. | UBD-12, UBD-33 |

No delivery fee, service area, provider, or deadline is set here. **Estimated delivery times** (BA-004 RG-06) are not an approved feature; RULE-DLV-015 holds that no time is promised until the business approves a basis for one.

---

## 21. Store Pickup Rules

### 21.1 Rules

Proposed owner: Order Manager (STK-04). 12 rules: 4 confirmed, 3 derived, 0 proposed, 5 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-PUP-001 | In-Store Pickup | The business hands orders to customers at a pickup location. | Confirmed | BR-FUL-002, DEC-11 | Stated by the source. | — |
| RULE-PUP-002 | Pickup Location | A pickup order is collected at an approved pickup location. | Pending Decision | BR-FUL-002 | The locations are not defined. | UBD-32 |
| RULE-PUP-003 | Pickup Preparation | A pickup order is prepared and set aside for collection. | Confirmed | BR-FUL-008 | Who does this is undecided. | UBD-47 |
| RULE-PUP-004 | Ready for Pickup | An order is marked ready for pickup only when all its items have been set aside. | Derived | BR-FUL-008, BR-FUL-009 | The customer acts on the notification by travelling to the store. | — |
| RULE-PUP-005 | Ready-for-Pickup Notification | When an order is ready, the customer is told, with where and when to collect. | Confirmed | BR-FUL-009, BR-NOT-005 | Stated by the source. | UBD-25, UBD-33 |
| RULE-PUP-006 | The Collector Is Verified | Goods are handed only to a person who has been verified as entitled to the order. | Derived | BR-FUL-010, BP-14 | Collection can be confirmed only if staff know who collected. How the person is verified is undecided. | UBD-17 |
| RULE-PUP-007 | Pickup Verification Method | How the person collecting is verified, and whether someone other than the customer may collect, follow the approved method. | Pending Decision | BR-FUL-010 | No method or authorization policy is assumed. | UBD-17 |
| RULE-PUP-008 | Online-Paid Pickup | The goods of a pickup order paid online are handed over only once the payment is verified. | Derived | BP-08, BR-PAY-004 | Goods are not released on an unconfirmed payment. | — |
| RULE-PUP-009 | Pickup Completion | A pickup order is completed only after collection has been confirmed. | Confirmed | BR-FUL-011, BP-14 | Stated by the source. | — |
| RULE-PUP-010 | Uncollected Orders | A pickup order not collected within the holding period is resolved under the approved procedure. | Pending Decision | BR-FUL-013 | Neither the period nor the procedure is defined. | UBD-18 |
| RULE-PUP-011 | Who Hands Over | Who prepares pickup orders, verifies the collector, takes payment, and confirms collection follows the approved staff responsibilities. | Pending Decision | BR-FUL-010, BR-FUL-011 | Store Staff responsibilities are undecided. | UBD-47 |
| RULE-PUP-012 | Readiness Time Estimates | No readiness time is promised to a customer unless the business has approved the basis for it. | Pending Decision | BR-FUL-009 | BA-004 RG-06 is a proposed gap. | UBD-33 |

### 21.2 Order of Events at Collection

Whatever verification method is approved, the events at the counter have a necessary order.

1. The order is ready for pickup (RULE-PUP-004).
2. The person collecting is verified as entitled (RULE-PUP-006).
3. Payment is established: verified already for an online payment (RULE-PUP-008), or taken and recorded now for pay at pickup (RULE-PAY-015).
4. The goods are handed over, and stock is deducted (RULE-RSV-011, proposed).
5. Collection is confirmed, and the order can complete (RULE-PUP-009, RULE-ORD-012).

No step may be recorded before the one above it has happened. No verification method, holding period, or policy on collection by another person is set here (UBD-17, UBD-18).

---

## 22. Cancellation Rules

### 22.1 Rules

Proposed owner: Order Manager (STK-04). 10 rules: 3 confirmed, 4 derived, 1 proposed, 2 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-CAN-001 | Orders Can Be Cancelled | An order can be cancelled under the conditions the business approves. | Confirmed | BR-ORD-005, DEC-18 | Stated by the source. | UBD-40 |
| RULE-CAN-002 | Cancellation Policy | Up to which stage an order may be cancelled, by whom, and whether customers may cancel for themselves follow the approved cancellation policy. | Pending Decision | BR-ORD-005 | No policy exists. See DT-06. | UBD-40 |
| RULE-CAN-003 | Cancelling an Unpaid Order | An order that has not been paid and has not been handed over can be cancelled. Its reservations are released and no refund arises. | Derived | BR-ORD-005, BP-05 | Nothing has been paid and nothing has left the business. Who may cancel is still a policy matter. | UBD-40 |
| RULE-CAN-004 | Cancelling a Paid Order | Cancelling an order for which payment has been received raises a refund request for the amount paid. | Confirmed | BR-ORD-005 | Stated by the source. | UBD-21 |
| RULE-CAN-005 | Cancellation Does Not Pay a Refund | Cancelling an order does not itself return money. The refund is approved and processed under the refund rules. | Derived | BR-RET-003, BR-ORD-005 | Every refund needs approval before it is paid. | UBD-44 |
| RULE-CAN-006 | Delivered and Collected Orders Are Not Cancelled | An order that has been delivered or collected cannot be cancelled. The customer's remedy is a return or a refund. | Derived | BR-ORD-009, BR-ORD-003 | The goods are with the customer, so there is nothing left to stop. | UBD-20 |
| RULE-CAN-007 | Cancelling a Dispatched Order | Whether an order can be cancelled after dispatch, and how the goods are recovered, follow the approved cancellation and failed-delivery procedures. | Pending Decision | BR-ORD-005, BR-FUL-012 | Not defined. | UBD-40, UBD-19 |
| RULE-CAN-008 | Cancellations Are Recorded | Every cancellation records who cancelled the order, when, and why. | Derived | BR-ORD-005, BR-SEC-006 | BAC-18 expects the reason to be recorded. | — |
| RULE-CAN-009 | Cancellation Notification | The customer is told when their order is cancelled, with the reason. | Confirmed | BR-NOT-006 | Stated by the source. | UBD-25 |
| RULE-CAN-010 | Cancelling Before Handover | Cancelling an order before handover needs no return of stock, because none has been deducted. Goods already picked or set aside go back to the shelf. | Proposed | BR-ORD-005, BR-INV-004 | Holds only if stock is deducted at handover (RULE-RSV-011). | UBD-55 |

### 22.2 Cancellation, Return, and Refund Are Three Things

| | Cancellation | Return | Refund |
|---|---|---|---|
| What it is | Stopping an order before the customer has the goods | Goods coming back after the customer has had them | Money going back to the customer |
| When it can arise | Before handover | After delivery or collection | Whenever money has been paid and is owed back |
| Effect on stock | Releases the reservation | Goods await inspection | None |
| Effect on money | None directly; raises a refund request if the order was paid | None directly; may lead to a refund request | Returns money, after approval |
| Rules | Section 22 | Section 23.1 | Section 23.2 |

The cancellation decision table is [DT-06](#346-dt-06-cancellation-eligibility). Most of its rows are undecided, because no cancellation policy exists (UBD-40).

---

## 23. Return and Refund Rules

### 23.1 Return Rules

Proposed owner: Customer Support Representative (STK-06). 8 rules: 0 confirmed, 3 derived, 4 proposed, 1 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-RET-001 | Return Requests Are Recorded | Every customer request to return a product is recorded and can be tracked. | Proposed | BR-RET-001 | The requirement is Proposed and placed in Release 2, while assessment is in Release 1. See RC-04. | UBD-20 |
| RULE-RET-002 | Return Eligibility | Every return or refund request is assessed against the approved policy, including its conditions and time limits. | Pending Decision | BR-RET-002 | No policy exists. No return window or eligible category is assumed. | UBD-20, UBD-21 |
| RULE-RET-003 | Return Decisions Are Recorded | A return is approved or rejected by authorized staff, and the decision and its reason are recorded. | Proposed | BR-RET-002, BR-RET-007 | Recommended so that decisions are consistent and reviewable. | UBD-20, UBD-27 |
| RULE-RET-004 | Returns Relate to Delivered Goods | A return is accepted only against an order that was delivered or collected, and for no more units of a line than were supplied and not already returned. | Derived | BR-ORD-006, BR-ORD-009, BR-RET-006 | Goods that were never supplied cannot come back. | — |
| RULE-RET-005 | Inspection of Returned Goods | Returned goods are inspected, and their condition recorded, before any decision on them. | Proposed | BR-RET-005 | The requirement is Proposed and placed in Release 2. In Release 1, RULE-INV-013 and RULE-INV-014 still apply. | UBD-20 |
| RULE-RET-006 | Classification of Returned Goods | After assessment, returned goods are recorded either as sellable or as damaged, by a recorded movement. | Derived | BR-RET-006, BR-INV-009, BP-13 | These are the only two stock outcomes the model allows. See DT-10. | — |
| RULE-RET-007 | A Return Is Not a Refund | Accepting a return does not itself return money. Any refund is approved and processed separately. | Derived | BR-RET-003 | Every refund needs approval before it is paid. | UBD-21 |
| RULE-RET-008 | Return History | The business keeps a history of returns for each order and customer. | Proposed | BR-RET-007 | The requirement is Proposed. | — |

No return window, eligible category, or restocking fee is set here (UBD-20).

### 23.2 Refund Rules

Proposed owner: Accountant (STK-05). 14 rules: 3 confirmed, 4 derived, 4 proposed, 3 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-REF-001 | Refunds Need Approval | A refund is approved by authorized staff before it is paid. | Confirmed | BR-RET-003, BR-SEC-008 | Stated by the source. | UBD-44 |
| RULE-REF-002 | Approval and Processing Are Separate | Where staffing allows, the person who approves a refund is not the person who requested it and not the person who pays it. | Proposed | BR-SEC-002 | BA-003 SOD-01. Where one person must do both, the compensating review in RULE-AUT-007 applies. | UBD-44, UBD-27 |
| RULE-REF-003 | Refund Approval Authority | Who may approve refunds, and whether the authority is delegated, follow the business's decision. | Pending Decision | BR-SEC-008 | Not decided. No approval threshold is assumed. | UBD-44 |
| RULE-REF-004 | Refunds Are Recorded Against the Order and Payment | Every refund is recorded against the original order and the payment it returns. | Confirmed | BR-RET-004 | Stated by the source. | — |
| RULE-REF-005 | Refunds Never Exceed the Refundable Amount | The refundable amount of an order is the amount paid, less refunds completed, less refunds approved or in process. A refund is approved only up to that amount. | Derived | BR-RET-004, BP-09, BR-RET-008 | A refund is recorded against a payment, so it cannot exceed it. Counting refunds still in process stops two requests each passing the check separately. | — |
| RULE-REF-006 | Only Paid Amounts Are Refunded | Nothing is refunded for an order on which nothing has been paid. | Derived | BR-RET-004 | Follows from RULE-REF-005. An unpaid cash-on-delivery order that fails has no refund. | — |
| RULE-REF-007 | Full and Partial Refunds | A refund may be for the whole refundable amount or for part of it. | Proposed | BR-PAY-008 | Whether a partial refund can be paid by the original method depends on the provider. | UBD-11, UBD-21 |
| RULE-REF-008 | A Refund Is Complete Only When Paid | A refund is complete only when the return of the money has been confirmed. An approved refund has not yet been paid. | Derived | BR-RET-004, BP-08 | The same standard of verification applies to money going out as to money coming in. | UBD-11 |
| RULE-REF-009 | Failed Refunds | A refund that fails is not counted as refunded. It remains owed and is processed again without a second approval. | Proposed | BR-RET-004 | Recommended. The approval was for the refund, not for one attempt at it. | UBD-21 |
| RULE-REF-010 | Duplicate Refund Requests | A second request to refund the same amount for the same reason is identified before approval and is not paid twice. | Derived | BP-09, BR-RET-008 | Follows from RULE-REF-005. | — |
| RULE-REF-011 | Refund Method, Currency, and Timing | The method by which a refund is paid, its currency, and how quickly it is paid follow the approved refund policy. | Pending Decision | BR-RET-004, BR-PAY-008 | Not defined. No deadline is assumed. | UBD-21 |
| RULE-REF-012 | Delivery Charge Refunds | Whether a delivery charge is refunded follows the approved refund policy. | Pending Decision | BR-RET-004 | Not defined. | UBD-21, UBD-14 |
| RULE-REF-013 | Refund Notification | The customer is told when a refund is made. | Confirmed | BR-NOT-007 | Stated by the source. | UBD-25 |
| RULE-REF-014 | Refund Reasons and History | Every refund records its reason, and the business keeps a history of refunds for each order and customer. | Proposed | BR-RET-007, BR-RPT-006 | Both requirements are Proposed. | — |

No refund deadline, approval threshold, or delivery fee refund policy is set here (UBD-21, UBD-44).

### 23.3 The Refundable Amount

RULE-REF-005 is the rule that prevents excessive refunds. It has three parts.

**Refundable amount = amount paid − refunds completed − refunds approved or in process.**

| Part | Why it is there |
|---|---|
| Amount paid | Only money actually received can be returned. An unpaid order has nothing to refund (RULE-REF-006). |
| Less refunds completed | Money already returned cannot be returned again. |
| Less refunds approved or in process | **This is what stops duplicates.** If two requests were each checked only against completed refunds, both would pass, and both would be paid. A request that has been approved but not yet paid already uses up its share. |

A refund that fails returns its share to the refundable amount only in the sense that it is still owed: it is processed again under the same approval (RULE-REF-009), not approved a second time. A refund request that is rejected releases its share.

**Example only.** Amount paid: USD 38.50. A refund of USD 12.00 is approved and in process. The refundable amount is now USD 26.50. A second request for USD 38.50 is not approved. A second request for USD 26.50 or less may be.

### 23.4 Separation of Approval and Processing

BA-003 (SOD-01) proposes that the person who approves a refund is neither the person who requested it nor the person who pays it. That proposal is preserved in RULE-REF-002 and is **not yet approved**. Who approves is undecided (UBD-44). The proposal in BA-003 is the Business Owner, or a delegate who does not process refunds.

---

## 24. Supplier and Goods Receiving Rules

### 24.1 Rules

Proposed owner: Inventory Manager (STK-03). 10 rules: 1 confirmed, 3 derived, 5 proposed, 1 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-SUP-001 | Receiving Without a Purchase Order | In Release 1, goods can be received into stock without a purchase order existing in the platform. | Confirmed | BR-SUP-002, DEC-23 | Stated by the source. | — |
| RULE-SUP-002 | Receipt Records | Every goods receipt records what was received, how many, where it came from, when, and who received it. | Proposed | BR-SUP-003, BR-INV-007 | Tracing stock to its source is a Proposed requirement. | — |
| RULE-SUP-003 | Counted Quantities Are Recorded | The quantity added to stock is the quantity staff counted, not the quantity a supplier's document states. | Derived | BR-INV-007, BR-INV-002 | Goods are received after verifying their quantity, and recorded stock must match what is held. | — |
| RULE-SUP-004 | Quantity Discrepancies | A difference between what was counted and what the supplier stated is recorded with the receipt. | Proposed | BR-SUP-003 | Recommended so that the business can take it up with the supplier. | — |
| RULE-SUP-005 | Receipt Corrections | A mistake in a recorded receipt is corrected by a further recorded entry, never by changing the receipt. | Derived | BR-INV-006, BP-12 | Follows from RULE-INV-009. | — |
| RULE-SUP-006 | A Delivery Is Received Once | One delivery of goods is recorded as received once. Recording it again does not increase stock again. | Derived | BR-INV-002, BR-INV-006 | A repeated entry would make recorded stock higher than physical stock. | — |
| RULE-SUP-007 | Supplier Records | The business keeps a record of each supplier. | Proposed | BR-SUP-001 | Release 2. No supplier portal or supplier access is implied. | — |
| RULE-SUP-008 | Supplier and Product Relationships | The business records which suppliers provide which products. | Proposed | BR-SUP-004 | Release 2. | — |
| RULE-SUP-009 | Purchase Cost | Whether the cost paid for received goods is recorded from launch follows the business's decision. | Pending Decision | BR-SUP-005 | Not decided. | UBD-42 |
| RULE-SUP-010 | Purchase Orders | Raising purchase orders and receiving goods against them belong to a later release. | Proposed | BR-SUP-007 | Release 2. It is not assumed that the business uses purchase orders today. | UBD-39 |

### 24.2 Release 1 and Later Releases

| | Release 1 | Later releases |
|---|---|---|
| Goods receiving | Yes, without a purchase order (RULE-SUP-001) | Against purchase orders (RULE-SUP-010) |
| Supplier records | Source of each receipt noted (RULE-SUP-002, proposed) | Full supplier records and product relationships (RULE-SUP-007, RULE-SUP-008) |
| Purchase cost | Undecided (RULE-SUP-009, UBD-42) | Planned (BR-SUP-005) |
| Supplier access to the platform | None | None is proposed |

It is not assumed that the business uses purchase orders or any purchasing system today. No supplier portal is introduced.

---

## 25. Promotion and Discount Rules

### 25.1 Rules

Proposed owner: Business Owner (STK-01). 6 rules: 0 confirmed, 1 derived, 4 proposed, 1 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-PRM-001 | No Promotions in Release 1 | In Release 1 the price charged for a SKU is its current price. No discount is applied. | Derived | BR-SAL-005, BR-SAL-012 | Promotions and discounts are placed in Release 2. | — |
| RULE-PRM-002 | Promotion Eligibility and Validity | A promotion applies only to the products, orders, customers, and period for which the business defined it. | Proposed | BR-SAL-012 | Release 2. Not approved. | UBD-60 |
| RULE-PRM-003 | Discounts Do Not Produce Negative Amounts | A discount never reduces a line or an order total below zero. | Proposed | BR-SAL-012, BR-CUR-008 | Release 2. | UBD-60 |
| RULE-PRM-004 | Discounts Are Kept With the Order | A discount applied to an order is kept with the order as it was applied. | Proposed | BR-SAL-012, BR-ORD-007 | Release 2. Consistent with the order snapshot. | UBD-60 |
| RULE-PRM-005 | Promotion Policy | Product discounts, order discounts, coupon codes, limits, combinations, usage counts, and the effect of cancellation and refund on a promotion follow the approved promotion policy. | Pending Decision | BR-SAL-012 | Release 2. No policy exists, and none is finalized here. | UBD-60 |
| RULE-PRM-006 | Refunds on Discounted Orders | A refund on a discounted order is limited by the amount actually paid, not by the undiscounted price. | Proposed | BR-SAL-012, BR-RET-008 | Release 2. Follows from RULE-REF-005. | UBD-60 |

Promotions and discounts are a Should Have requirement placed in Release 2 (BR-SAL-012), and its status is Proposed. **They are not part of Release 1.** RULE-PRM-001 states the Release 1 position. The other rules are recorded so that Release 2 planning starts from them; none is approved, and no discount stacking, coupon, or limit policy is finalized (UBD-60).

---

## 26. Localization Rules

### 26.1 Rules

Proposed owner: Business Owner (STK-01). 13 rules: 4 confirmed, 2 derived, 4 proposed, 3 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-LOC-001 | Khmer and English Storefront | The Customer Storefront is fully usable in Khmer and in English. | Confirmed | BR-LOC-001, BR-LOC-002, DEC-06 | Stated by the source. | — |
| RULE-LOC-002 | Language Selection | A customer can choose their language and change it at any time. Changing it does not alter the cart or any order. | Confirmed | BR-LOC-003 | Stated by the source. | — |
| RULE-LOC-003 | Bilingual Published Content | Everything the business publishes to customers is available in both languages. | Confirmed | BR-LOC-004 | Stated by the source. | UBD-50 |
| RULE-LOC-004 | Incomplete Translations | A product is not published while required customer-facing content is missing in either language. | Derived | BR-CAT-008, BR-LOC-004 | Follows from RULE-CAT-007. Which content is required depends on the approved minimum. | UBD-41 |
| RULE-LOC-005 | No Silent Substitution | Content missing in one language is not replaced with the other language or with automatic translation unless the business approves it. | Proposed | BR-LOC-004 | Automatic translation is not assumed. | UBD-50 |
| RULE-LOC-006 | Notification Language | Messages to a customer use the language the customer chose, with consistent wording. | Confirmed | BR-LOC-008, BR-CUS-007 | Stated by the source. | UBD-25 |
| RULE-LOC-007 | Language Is Kept With the Order | The language chosen when an order is placed is kept with the order and used for its messages. | Derived | BR-LOC-008 | Messages can follow the customer's choice only if it is kept. | — |
| RULE-LOC-008 | Default Language | The language shown to a first-time visitor follows the business's decision. | Pending Decision | BR-LOC-003 | Not decided. | UBD-54 |
| RULE-LOC-009 | Currency Presentation | Amounts are presented in the way customers in Cambodia expect for USD and for KHR. | Proposed | BR-LOC-005 | The requirement is Proposed. Whether both currencies are shown together is undecided. | UBD-09, UBD-54 |
| RULE-LOC-010 | Local Contact and Address Forms | Customers give phone numbers and addresses in the forms used in Cambodia. | Proposed | BR-LOC-007 | The requirement is Proposed. | UBD-13 |
| RULE-LOC-011 | Administration Dashboard Language | The language or languages of the Administration Dashboard follow the business's decision. | Pending Decision | BR-LOC-009 | Not decided. It is not assumed to be bilingual. | UBD-24 |
| RULE-LOC-012 | Content Ownership | Who writes, translates, and maintains customer-facing content follows the business's decision. | Pending Decision | BR-CAT-008, BR-LOC-004 | Not decided. | UBD-50 |
| RULE-LOC-013 | Khmer Text Display | Khmer text displays correctly and legibly wherever customers read it. | Proposed | BR-LOC-006 | The requirement is Proposed. | — |

Automatic translation is not assumed, and the Administration Dashboard is not assumed to be bilingual (UBD-24, UBD-50, UBD-54).

---

## 27. Staff Authorization Rules

### 27.1 Rules

Proposed owner: Business Owner (STK-01). 14 rules: 4 confirmed, 2 derived, 7 proposed, 1 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-AUT-001 | Role-Based Access | Each staff member can do only what their role allows. | Confirmed | BR-SEC-001, DEC-20 | Which roles exist and who holds them is undecided. | UBD-27 |
| RULE-AUT-002 | Individual Staff Accounts | Every staff member acts under their own identified account. Accounts are not shared. | Derived | BR-INV-013, BR-SEC-006 | Actions cannot be attributed to a named person if several people use one account. This affects shared devices. | UBD-52 |
| RULE-AUT-003 | Access Is Approved Before It Is Granted | Staff access is granted or widened only after approval by the person the business appoints. | Proposed | BR-SEC-005, BR-ADM-008 | BA-003 SOD-06. The approver is proposed to be the Business Owner. | UBD-27, UBD-43 |
| RULE-AUT-004 | Access Is Removed Promptly | A staff member's access is removed when they leave or no longer need it. | Proposed | BR-ADM-008 | No period is assumed. | — |
| RULE-AUT-005 | Sensitive Operations Need Authorization | Operations that affect prices, stock, money, or access require explicit authorization. | Confirmed | BR-SEC-005, BP-15 | See DT-12. | UBD-27 |
| RULE-AUT-006 | No Self-Approval | Where staffing allows, the person who requests a sensitive action is not the only person who approves it. | Proposed | BR-SEC-002 | The requirement is Proposed and conditional on staffing. | UBD-27, UBD-43 |
| RULE-AUT-007 | Compensating Review | Where one person must both request and approve, the action is reviewed afterwards by another person or by the Business Owner. | Proposed | BR-SEC-002, BR-SEC-006 | BA-003 Section 16.4. | UBD-43 |
| RULE-AUT-008 | Administering Accounts Is Not Approving | Being able to create and change staff accounts does not confer authority to approve access, refunds, or stock adjustments, or to set prices. | Proposed | BR-SEC-005, BR-ADM-008 | BA-003 SOD-06 and Section 16.2. | UBD-27 |
| RULE-AUT-009 | Reconciliation Is Separate From Collection | The person who reconciles payments is not the person who collected the cash being reconciled. | Proposed | BR-PAY-010, BR-SEC-002 | BA-003 SOD-02 and SOD-03. | UBD-46 |
| RULE-AUT-010 | Sensitive Information Is Restricted | Customer personal information and financial records are visible only to staff whose role requires them. | Confirmed | BR-SEC-003, BR-SEC-004 | Stated by the source. | UBD-27 |
| RULE-AUT-011 | Unauthorized Attempts | An attempt to perform an operation without authority is refused, and the attempt is recorded. | Derived | BR-SEC-001, BR-SEC-006 | Refusal follows from role-based access. Recording it lets the business see attempts. | — |
| RULE-AUT-012 | Role Assignments | Which staff hold which role, and which actions need a second person, follow the business's decision. | Pending Decision | BR-SEC-001, BR-SEC-002 | Not decided. No technical permissions are defined here. | UBD-27, UBD-43 |
| RULE-AUT-013 | Business Settings | Operating values the platform relies on, such as the exchange rate and delivery charges, are changed only by authorized staff, and each change is attributable. | Confirmed | BR-SEC-007, BR-ADM-009 | Stated by the source. | UBD-27 |
| RULE-AUT-014 | Access to Audit Records | Audit records are visible to those the business appoints to review them. The person whose actions are recorded is not the only person able to review them. | Proposed | BR-SEC-006, BR-SEC-002 | BA-003 SOD-07. | UBD-27 |

### 27.2 Confirmed Requirements and Proposed Policies

| Confirmed: authorization must exist | Proposed: how authority is divided |
|---|---|
| Staff do only what their role allows (RULE-AUT-001) | Who holds which role (RULE-AUT-012) |
| Sensitive operations need explicit authorization (RULE-AUT-005) | Access is approved before it is granted, by the Business Owner (RULE-AUT-003) |
| Refunds need approval before payment (RULE-REF-001) | The approver is not the requester or the payer (RULE-REF-002) |
| Only authorized staff adjust stock (RULE-INV-015) | Adjustments are reviewed by someone else (RULE-INV-017) |
| Only authorized staff change prices and the exchange rate (RULE-PRI-004, RULE-CUR-004) | No self-approval, and compensating review where one person holds both duties (RULE-AUT-006, RULE-AUT-007) |
| Sensitive information is restricted (RULE-AUT-010) | Reconciliation is separate from collection (RULE-AUT-009) |

The seven separation-of-duty concerns of BA-003 (SOD-01 to SOD-07) are preserved in the right-hand column. No technical permission or role assignment is defined here.

---

## 28. Audit and Accountability Rules

### 28.1 Rules

Proposed owner: Business Owner (STK-01). 9 rules: 2 confirmed, 3 derived, 3 proposed, 1 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-AUD-001 | Administrative Actions Are Recorded | Important administrative actions are recorded with who did what and when. | Confirmed | BR-SEC-006, BP-16, DEC-21 | Stated by the source. | — |
| RULE-AUD-002 | What the Record Contains | The record of an action identifies the business record affected and, where a value was changed, the previous and the resulting value. | Proposed | BR-SEC-007, BR-SEC-006 | Needed to make changes attributable in a useful way. | — |
| RULE-AUD-003 | Reasons for Sensitive Actions | Stock adjustments, cancellations, refunds, and price changes made outside the normal course each record a reason. | Proposed | BR-INV-006, BR-SEC-005 | Stock changes already require a reason. Extending this to the other actions is recommended. | — |
| RULE-AUD-004 | Approvals Are Recorded | Every approval records who approved, when, and what was approved. | Derived | BR-RET-003, BR-SEC-005 | An approval that leaves no record cannot be shown to have happened. | — |
| RULE-AUD-005 | The Record Cannot Be Altered | Staff cannot alter or delete the audit record. | Confirmed | BR-SEC-006 | Stated by the source. | — |
| RULE-AUD-006 | Audit Records Do Not Over-Expose | An audit record holds no more customer personal information or payment detail than is needed to identify the action. | Derived | BR-SEC-003, BR-SEC-004 | Audit records are read by staff who may not otherwise see that information. | UBD-29 |
| RULE-AUD-007 | Audit Review | The audit record is reviewed by someone other than the person whose actions it records. | Proposed | BR-SEC-002, BR-SEC-006 | BA-003 SOD-07. How often is not defined. | UBD-27 |
| RULE-AUD-008 | Audit Retention | How long audit records are kept follows the approved retention policy. | Pending Decision | BR-SEC-006 | No period is assumed. | UBD-29 |
| RULE-AUD-009 | Actions on Behalf of an Order | A change made in the course of an order, such as a reservation or its release, is recorded as caused by that order. | Derived | BR-INV-013 | Every change is attributable to a named person or an identified order. | — |

No audit retention period is set here (UBD-29).

---

## 29. Customer Notification Rules

### 29.1 Rules

Proposed owner: Customer Support Representative (STK-06). 12 rules: 4 confirmed, 2 derived, 4 proposed, 2 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-NOT-001 | Order Confirmation Notification | The customer is told when their order is accepted. | Confirmed | BR-NOT-001, DEC-24 | Stated by the source. | UBD-25 |
| RULE-NOT-002 | Payment Confirmation Notification | The customer is told when a payment for their order is confirmed, where applicable. | Confirmed | BR-NOT-002 | Stated by the source. | UBD-25 |
| RULE-NOT-003 | Payment Failure Communication | The customer is told when an online payment fails or is abandoned, and what they can do. | Proposed | BR-PAY-009 | The requirement is Proposed. | UBD-25 |
| RULE-NOT-004 | Order Status Notifications | The customer is told of significant changes to their order. | Confirmed | BR-NOT-003 | Which changes are significant is for the business to confirm. | UBD-25 |
| RULE-NOT-005 | Delivery Notifications | The customer is told when their order is out for delivery and when it is delivered. | Confirmed | BR-NOT-004 | Stated by the source. | UBD-12, UBD-25 |
| RULE-NOT-006 | One Notification per Event | A business event is notified to the customer once. A repeated event does not produce a repeated message. | Proposed | BR-NOT-001, BR-LOC-008 | Recommended alongside RULE-PAY-009. | — |
| RULE-NOT-007 | A Failed Notification Does Not Undo a Transaction | A failure to send or deliver a notification does not invalidate, reverse, or alter the order, payment, or refund it relates to. | Derived | BR-ORD-001, BR-PAY-004 | Orders and payments are valid on their own conditions, which do not include notification. | — |
| RULE-NOT-008 | Failed Notifications Are Visible | A notification that could not be sent is recorded and is visible to staff. Whether and how often it is retried follows the approved policy. | Pending Decision | BR-NOT-008, BR-NOT-001 | The retry policy depends on the channels chosen. | UBD-25 |
| RULE-NOT-009 | Transactional and Marketing Messages | Messages about a customer's own order are sent because of the order. Marketing messages are separate and are not sent on the strength of an order alone. | Proposed | BR-CUS-005 | Personal information is used only for legitimate purposes. Consent requirements depend on law. | UBD-29 |
| RULE-NOT-010 | Notification Channels | The channels by which customers are notified follow the business's decision. | Pending Decision | BR-CUS-007 | No channel or provider is selected. | UBD-25 |
| RULE-NOT-011 | Staff Alerts | Responsible staff are alerted to events that need their action. | Proposed | BR-NOT-008 | The requirement is Proposed. | — |
| RULE-NOT-012 | Notifications Do Not Over-Expose | A notification contains no more personal or payment information than its purpose needs. | Derived | BR-CUS-005, BR-SEC-003 | A message may be read by someone other than the customer. | — |

### 29.2 Notifications Defined in Other Domains

To avoid stating a rule twice, three notifications are defined where the event they follow is defined.

| Notification | Rule |
|---|---|
| Ready for pickup | RULE-PUP-005 |
| Order cancelled | RULE-CAN-009 |
| Refund made | RULE-REF-013 |
| Language of all notifications | RULE-LOC-006, RULE-LOC-007 |

**"Must be notified" is an obligation to notify, not a condition of the transaction.** If a message cannot be sent, the order, payment, or refund still stands (RULE-NOT-007), and the failure is made visible so that staff can reach the customer another way (RULE-NOT-008). No channel or provider is selected (UBD-25).

---

## 30. Financial Reconciliation Rules

### 30.1 Rules

Proposed owner: Accountant (STK-05). 11 rules: 0 confirmed, 3 derived, 4 proposed, 4 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-FIN-001 | Reconciliation Across All Payment Routes | The Accountant can match money received and refunded against orders, for online payments, cash on delivery, and payments at pickup. | Proposed | BR-PAY-010 | The requirement is Proposed. | UBD-46 |
| RULE-FIN-002 | Every Payment and Refund Reconciles to One Order | Each payment and each refund is matched to exactly one order. One that cannot be matched is an exception. | Derived | BR-PAY-011, BR-PAY-005 | Follows from RULE-PAY-005. | — |
| RULE-FIN-003 | Cash Collected Against Cash Handed Over | For each person who collects cash, the amount collected is compared with the amount handed over. | Proposed | BR-PAY-012 | BA-003 SOD-03. | UBD-19, UBD-46 |
| RULE-FIN-004 | Discrepancies Are Recorded and Resolved | A difference found in reconciliation is recorded, investigated, and resolved with a record of the outcome. It is never removed by changing the original record. | Proposed | BR-PAY-010, BR-PAY-011 | Recommended. | — |
| RULE-FIN-005 | Distinct Financial Figures | Order value, amount collected, amount settled, amount refunded, and outstanding balance are distinct figures and are recorded and reported separately. | Derived | BR-PAY-006, BR-PAY-011 | Each answers a different question. Section 30.2 defines them. | — |
| RULE-FIN-006 | Settlement and Provider Fees | Amounts settled by the payment provider, and any fees it deducts, are recorded separately from the amount the customer paid. | Pending Decision | BR-PAY-010, BR-RPT-009 | Not known until a provider is chosen. | UBD-10, UBD-11 |
| RULE-FIN-007 | Order Value Is Not Revenue | Gross order value is not treated as recognized revenue. When and how a sale is recognized follows the business's accounting policy. | Pending Decision | BR-RPT-001, BR-RPT-009 | No accounting policy is assumed. | UBD-59 |
| RULE-FIN-008 | Reconciliation Frequency and Responsibility | Who reconciles, and how often, follow the business's decision. | Pending Decision | BR-PAY-010 | Not decided. | UBD-46 |
| RULE-FIN-009 | Tax and Invoices | Which taxes are recorded, and what invoices or receipts are issued, follow the approved tax and invoice requirements. | Pending Decision | BR-RPT-009, BR-SAL-008 | Launch-critical. No treatment is assumed. | UBD-22, UBD-23 |
| RULE-FIN-010 | Reconciliation Does Not Rewrite Records | Reconciliation changes no order, payment, or refund record. A correction is a new recorded entry. | Derived | BR-PAY-011 | Otherwise traceability to the original time, method, and source would be lost. | — |
| RULE-FIN-011 | Reports for Reconciliation | Reports give the Accountant what is needed to reconcile payments and refunds against orders. | Proposed | BR-RPT-009, BR-RPT-003 | The requirement is Proposed. | — |

### 30.2 Financial Figures That Must Not Be Confused

| Figure | Business meaning | Why it differs from the others |
|---|---|---|
| Order value | The order total the customer agreed to pay. | It is a promise, not money. A cancelled or refused order has a value and no payment. |
| Amount collected | Money received from customers: verified online payments and recorded cash. | Less than order value while orders are unpaid. |
| Amount settled | Money the payment provider has paid to the business. | May be later than, less than, and in a different currency from the amount collected. |
| Payment provider fees | What the provider keeps. | The difference, in part, between collected and settled. Unknown until a provider is chosen. |
| Refund amount | Money returned to customers. | Reduces what the business keeps without changing the order value. |
| Outstanding balance | Order value not yet collected. | Significant for cash on delivery and pay at pickup. |
| Delivery charges | The part of order value charged for delivery. | May need separate treatment in accounts and on refund (UBD-21). |
| Recognized revenue | What the business counts as a sale in its accounts. | **Not the same as gross order value** (RULE-FIN-007). When a sale is recognized, and whether tax and delivery charges are included, is the business's accounting policy (UBD-59, UBD-22). |

No accounting, taxation, or invoicing policy is set here.

---

## 31. Data Integrity and Historical Record Rules

### 31.1 Rules

Proposed owner: Business Owner (STK-01). 8 rules: 0 confirmed, 3 derived, 2 proposed, 3 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-DAT-001 | Business Identifiers Are Unique | SKUs, order references, payment transactions, and refunds each carry an identifier that is unique and is not reused. | Derived | BR-CAT-004, BR-SAL-007, BR-PAY-005 | Each must be quotable and traceable without ambiguity. | — |
| RULE-DAT-002 | Transaction History Is Preserved | Orders, payments, refunds, and stock movements are not altered or deleted once recorded. Corrections are made by further records. | Derived | BR-ORD-006, BR-INV-006, BR-PAY-011 | Common consequence of the preservation and traceability requirements. | — |
| RULE-DAT-003 | Preservation Is Not Indefinite Retention of Personal Information | Keeping a transaction record does not require keeping the customer's personal information indefinitely. What is kept, for how long, and what is removed follow the approved policy and the law. | Pending Decision | BR-CUS-005, BR-ORD-006 | Launch-critical. No period is assumed. | UBD-29 |
| RULE-DAT-004 | Corrections to Personal Information | A customer's personal information can be corrected by the customer or by authorized staff, and a correction by staff is recorded. | Proposed | BR-CUS-010, BR-SEC-003 | Does not reach back into placed orders (RULE-ORD-006). | UBD-29 |
| RULE-DAT-005 | Migrated Data Is Validated | Data placed in the platform before launch is checked for completeness and correctness first. | Proposed | BR-MIG-004, BR-MIG-001 | Both requirements are Proposed. | UBD-03 |
| RULE-DAT-006 | Historical Data Migration | Whether historical records are brought into the platform, and which, follow the business's decision. | Pending Decision | BR-MIG-011 | It is not confirmed that such records exist. | UBD-04 |
| RULE-DAT-007 | Record Retention | How long business records are kept follows the approved retention policy and the law. | Pending Decision | BR-ORD-006 | No period is assumed. | UBD-29 |
| RULE-DAT-008 | Financial Figures Are Consistent | For every order, the total equals the sum of its components, and the amount paid less the amount refunded equals the net amount received. | Derived | BR-CUR-008, BR-PAY-011 | Exact calculation and traceability together require the figures to agree. | — |

### 31.2 Preserving Records and Retaining Personal Information

Two duties pull in different directions. The business must keep its transaction records intact (RULE-DAT-002). It must also hold personal information no longer and no more widely than it should (RULE-CUS-010). They are reconciled by RULE-DAT-003: a transaction record can be kept while the personal details in it are, in time, removed or reduced, to the extent the law allows and requires. What must be kept, for how long, and what must be removed are legal questions that are launch-critical and unanswered (UBD-29). No retention period is set here, and no data structure is defined.

---

## 32. Business State Models

These models are **conceptual and subject to business approval**. State names describe business conditions. They are not programming values or database statuses, and the Software Requirements phase may refine them.

### 32.0 Critical State Separation

Six lifecycles run alongside each other for one order. Each answers a different question, and none may be read off another (RULE-ORD-009).

| Lifecycle | Question it answers | Model |
|---|---|---|
| Order | Has the business accepted this order, and is it finished? | SM-02 |
| Payment | Has the business received the money? | SM-03 |
| Reservation | Is stock held for this order? | SM-04 |
| Delivery or pickup | Where are the goods? | SM-05, SM-06 |
| Return | Have goods come back, and in what condition? | SM-07 |
| Refund | Has money gone back to the customer? | SM-08 |

Three consequences follow, and each is a rule:

- **Confirmed does not mean paid.** A cash-on-delivery order is confirmed and unpaid until the cash is collected (RULE-ORD-003, RULE-PAY-014).
- **Paid does not mean delivered.** An order paid online may not yet have been prepared (RULE-DLV-008, RULE-PUP-009).
- **Approved does not mean refunded.** An approved refund is not returned money until its payment is confirmed (RULE-REF-008).

No single combined status is used. An order's position is always the combination of its separate states, for example: order confirmed, payment awaiting, delivery out for delivery, reservation consumed.

### 32.1 SM-01 Product Lifecycle

```mermaid
stateDiagram-v2
    direction LR
    [*] --> Draft
    Draft --> Published: Minimum information met
    Published --> Withdrawn: Staff withdraw from sale
    Withdrawn --> Published: Staff publish again
    Published --> Archived
    Withdrawn --> Archived
    Draft --> [*]: Deleted, only if it has no history
    Archived --> [*]
```

| State | Business meaning | Entered when | May move to | Responsible | Rules |
|---|---|---|---|---|---|
| Draft | The product record exists and customers cannot see it. | Staff create the product. | Published; deleted if it has no history | Administrator (STK-02) | RULE-CAT-001, RULE-CAT-009 |
| Published | Customers can see the product. Whether it can be ordered depends on each SKU's price and available stock. | The minimum information is met and staff publish it. | Withdrawn; Archived | Administrator (STK-02) | RULE-CAT-003 to RULE-CAT-007, RULE-LOC-004 |
| Withdrawn | Customers cannot see or order the product. Its record and history remain. | Staff withdraw it from sale. | Published; Archived | Administrator (STK-02) | RULE-CAT-008 |
| Archived | The product is permanently out of sale and remains readable in historical records. | Staff archive it. No SKU has reserved stock or open orders. | None | Administrator (STK-02) | RULE-CAT-009, RULE-CAT-010, RULE-SKU-011 |

- **Prohibited:** Draft to Published without the minimum information. Any state to deleted once the product has history. Archived to any other state.
- **Terminal:** Archived.
- **Open decisions:** UBD-41 (minimum information), UBD-50 (who supplies content). Whether an archived product may ever be restored is not decided; it is shown as terminal.

"Purchasable" is not a state of the product. It is a condition of each SKU at a given moment (RULE-CAT-004, DT-02).

### 32.2 SM-02 Order Lifecycle

```mermaid
stateDiagram-v2
    direction LR
    [*] --> Placed: Customer confirms, prices and stock verified
    Placed --> Confirmed: Online payment verified
    [*] --> Confirmed: Placed with cash on delivery or pay at pickup
    Placed --> Expired: Unpaid at the end of the approved period
    Placed --> Cancelled
    Confirmed --> InFulfillment: Preparation begins
    Confirmed --> Cancelled
    InFulfillment --> Completed: Goods with customer and payment received
    InFulfillment --> Cancelled: As policy allows
    Completed --> [*]
    Cancelled --> [*]
    Expired --> [*]
```

| State | Business meaning | Entered when | May move to | Responsible | Rules |
|---|---|---|---|---|---|
| Placed | The customer has confirmed the order and stock is reserved. The business is waiting for an online payment to be verified. | The customer confirms; prices and stock are verified. Online payment chosen. | Confirmed; Expired; Cancelled | Order Manager (STK-04) | RULE-ORD-002, RULE-RSV-002 |
| Confirmed | The business has accepted the order and will fulfill it. | An online payment is verified; or the order is placed with cash on delivery or pay at pickup. | In fulfillment; Cancelled | Order Manager (STK-04) | RULE-ORD-003 |
| In fulfillment | The order is being prepared, delivered, or awaiting collection. Its progress is shown by the delivery or pickup lifecycle. | Preparation begins. | Completed; Cancelled, as policy allows | Order Manager (STK-04) | RULE-ORD-008, RULE-ORD-016 |
| Completed | The customer has the goods and the business has the money. | Delivery or collection is confirmed, and payment is received. | None | Order Manager (STK-04) | RULE-ORD-012 |
| Cancelled | The order was stopped before the customer had the goods. | It is cancelled under the approved policy. | None | Order Manager (STK-04) | RULE-CAN-001 to RULE-CAN-010 |
| Expired | The order was never paid within the approved period. | The period ends with the order unpaid. | None | Order Manager (STK-04) | RULE-PAY-013, RULE-RSV-008 |

- **Prohibited:** Placed to In fulfillment or Completed (RULE-PAY-017). Completed without confirmed delivery or collection, or without payment received (RULE-ORD-012). Completed, Cancelled, or Expired to any other state (RULE-ORD-014). Cancelled once the customer has the goods (RULE-CAN-006).
- **Terminal:** Completed, Cancelled, Expired.
- **Open decisions:** UBD-15 (expiry period); UBD-40 (up to which point cancellation is allowed); UBD-56 (whether offline-payment orders need a check before confirmation, and whether a placed order may be modified); UBD-57 (a payment verified after expiry).

A return or a refund after completion does not change the order's state. It is recorded against the order (RULE-ORD-014).

### 32.3 SM-03 Payment Lifecycle

```mermaid
stateDiagram-v2
    direction LR
    [*] --> AwaitingPayment
    AwaitingPayment --> PendingVerification: Online payment begun
    PendingVerification --> Paid: Verified against the provider's record
    PendingVerification --> Failed: Failed or abandoned
    Failed --> PendingVerification: Customer retries
    AwaitingPayment --> Paid: Cash collected and recorded at handover
    AwaitingPayment --> NotRequired: Order cancelled or expired unpaid
    Failed --> NotRequired: Order cancelled or expired unpaid
    Paid --> PartlyRefunded: A refund of part is completed
    Paid --> Refunded: A refund of the whole is completed
    PartlyRefunded --> Refunded
    NotRequired --> [*]
    Refunded --> [*]
```

| State | Business meaning | Entered when | May move to | Responsible | Rules |
|---|---|---|---|---|---|
| Awaiting payment | Nothing has been received. For an online order the customer has not yet paid. For cash on delivery or pay at pickup, payment is due at handover. | The order is placed. | Pending verification; Paid; Not required | Accountant (STK-05) | RULE-PAY-001 |
| Pending verification | An online payment has been begun and is neither verified nor failed. | The customer begins an online payment. | Paid; Failed | Accountant (STK-05) | RULE-PAY-012 |
| Paid | The business has received the amount due. | An online payment is verified for the right amount and currency; or cash is collected and recorded. | Partly refunded; Refunded | Accountant (STK-05) | RULE-PAY-002, RULE-PAY-006, RULE-PAY-014, RULE-PAY-015 |
| Failed | An online payment attempt did not succeed. The order is unpaid. | The provider reports failure, or the attempt is abandoned. | Pending verification, on retry; Not required | Accountant (STK-05) | RULE-PAY-010, RULE-PAY-011 |
| Not required | The order ended without payment becoming due. | The order is cancelled or expires unpaid. | None | Accountant (STK-05) | RULE-CAN-003, RULE-PAY-013 |
| Partly refunded | Part of the amount paid has been returned. | A refund for less than the amount paid is completed. | Partly refunded again; Refunded | Accountant (STK-05) | RULE-REF-005, RULE-REF-008 |
| Refunded | All of the amount paid has been returned. | Completed refunds equal the amount paid. | None | Accountant (STK-05) | RULE-REF-005 |

- **Prohibited:** Any state to Paid without verification or recorded collection (RULE-PAY-002, RULE-PAY-003). Paid entered twice for the same payment (RULE-PAY-009). Refunded or Partly refunded on the strength of an approved refund that has not been completed (RULE-REF-008). Any refund from a state in which nothing was paid (RULE-REF-006).
- **Terminal:** Not required; Refunded. Paid is the normal resting state of a completed order.
- **Open decisions:** UBD-11 (whether an authorization stage exists, and what the provider reports); UBD-15 (when an unpaid order expires); UBD-57 (overpayment, underpayment, late confirmation, and reversal by the provider, none of which is modeled as a state until decided); UBD-10 (currencies).

Reconciliation and settlement are not payment states. They are facts recorded about a payment afterwards (RULE-FIN-005).

### 32.4 SM-04 Inventory Reservation Lifecycle

The diagram is in [Section 13.3](#133-illustrative-inventory-lifecycle).

| State | Business meaning | Entered when | May move to | Responsible | Rules |
|---|---|---|---|---|---|
| Active | Units are held for an order line and are not available to anyone else. They are still in sellable stock. | The order is placed. | Consumed; Released | Inventory Manager (STK-03) | RULE-RSV-002, RULE-RSV-005 |
| Consumed | The units have left the business with the order. | Handover: dispatch, or confirmed collection (proposed). | None | Inventory Manager (STK-03) | RULE-RSV-011, RULE-RSV-012 |
| Released | The units are available again. | The order is cancelled or expires before handover, or an uncollected order is resolved. | None | Inventory Manager (STK-03) | RULE-RSV-007, RULE-RSV-008, RULE-RSV-014 |

- **Prohibited:** Consumed to Released, or Released to Consumed (RULE-RSV-006). Consumed or Released entered twice. Active for more units than are available (RULE-RSV-005). A failed payment moving a reservation to Released by itself (RULE-RSV-010, proposed).
- **Terminal:** Consumed; Released. Expiry is a cause of release, not a separate state.
- **Open decisions:** UBD-15 (how long an unpaid order holds stock); UBD-55 (the deduction event); UBD-18 (uncollected pickup orders); UBD-57 (payment after release).

### 32.5 SM-05 Delivery Lifecycle

```mermaid
stateDiagram-v2
    direction LR
    [*] --> AwaitingPreparation
    AwaitingPreparation --> Prepared: Items picked and packed
    Prepared --> Assigned: Delivery party assigned
    Assigned --> OutForDelivery: Dispatched
    OutForDelivery --> Delivered: Delivery confirmed
    OutForDelivery --> Failed: Not delivered
    Failed --> OutForDelivery: Attempted again, if the procedure allows
    Failed --> ReturnedToBusiness: Goods come back
    AwaitingPreparation --> DeliveryCancelled
    Prepared --> DeliveryCancelled
    Assigned --> DeliveryCancelled
    Delivered --> [*]
    ReturnedToBusiness --> [*]
    DeliveryCancelled --> [*]
```

| State | Business meaning | Entered when | May move to | Responsible | Rules |
|---|---|---|---|---|---|
| Awaiting preparation | The order is confirmed and nothing has been picked. | The order is confirmed with home delivery. | Prepared; Cancelled | Order Manager (STK-04) | RULE-DLV-001 |
| Prepared | All items are picked and, where recorded, packed. | Staff record preparation. | Assigned; Cancelled | Order Manager (STK-04) | RULE-DLV-003, RULE-DLV-004 |
| Assigned | A delivery party is responsible for the order. | Staff assign it. | Out for delivery; Cancelled | Order Manager (STK-04) | RULE-DLV-005 |
| Out for delivery | The goods have left the business. | Dispatch, allowed only under RULE-DLV-006. | Delivered; Failed | Delivery Personnel (STK-07) or provider | RULE-DLV-006, RULE-RSV-011 |
| Delivered | The customer has the goods. | Delivery is confirmed and, for cash on delivery, cash is collected. | None | Delivery Personnel (STK-07) or provider | RULE-DLV-008, RULE-DLV-009 |
| Failed | A delivery attempt did not succeed. | The failure is recorded with its reason. | Out for delivery again; Returned to business | Order Manager (STK-04) | RULE-DLV-011, RULE-DLV-012 |
| Returned to business | The goods are back and await assessment. | The goods are received back by a recorded movement. | None | Inventory Manager (STK-03) | RULE-DLV-013, RULE-RSV-016 |
| Cancelled | Delivery was stopped before dispatch. | The order is cancelled before dispatch. | None | Order Manager (STK-04) | RULE-CAN-010 |

- **Prohibited:** Out for delivery before the order is confirmed, prepared, and assigned, or, for an online payment, before it is paid (RULE-DLV-006). Delivered without confirmation (RULE-DLV-008). Cancelled after dispatch by this route; that case is undecided (RULE-CAN-007).
- **Terminal:** Delivered; Returned to business; Cancelled.
- **Open decisions:** UBD-12 (who delivers, and who records each step); UBD-19 (failed delivery, reattempts, and cash handover); UBD-13 and UBD-14 (areas and charges); UBD-55 (whether dispatch is the deduction event).

### 32.6 SM-06 Pickup Lifecycle

```mermaid
stateDiagram-v2
    direction LR
    [*] --> AwaitingPreparation
    AwaitingPreparation --> ReadyForPickup: All items set aside, customer notified
    ReadyForPickup --> Collected: Collector verified, payment established, collection confirmed
    ReadyForPickup --> Uncollected: Holding period ends
    Uncollected --> Collected: Collected late, if the procedure allows
    Uncollected --> ReturnedToStock: Resolved under the approved procedure
    AwaitingPreparation --> PickupCancelled
    ReadyForPickup --> PickupCancelled
    Collected --> [*]
    ReturnedToStock --> [*]
    PickupCancelled --> [*]
```

| State | Business meaning | Entered when | May move to | Responsible | Rules |
|---|---|---|---|---|---|
| Awaiting preparation | The order is confirmed and nothing has been set aside. | The order is confirmed with in-store pickup. | Ready for pickup; Cancelled | Order Manager (STK-04) | RULE-PUP-001, RULE-PUP-003 |
| Ready for pickup | All items are set aside and the customer has been told. | Staff mark the order ready. | Collected; Uncollected; Cancelled | Order Manager (STK-04) | RULE-PUP-004, RULE-PUP-005 |
| Collected | The customer, or a person entitled, has the goods. | The collector is verified, payment is established, and collection is confirmed. | None | Not decided (UBD-47) | RULE-PUP-006, RULE-PUP-008, RULE-PUP-009, RULE-PAY-015 |
| Uncollected | The holding period has ended and the goods are still in the store. | The approved holding period ends. | Collected; Returned to stock | Order Manager (STK-04) | RULE-PUP-010 |
| Returned to stock | The goods are back on the shelf and available. | The uncollected order is resolved and its reservation released. | None | Inventory Manager (STK-03) | RULE-RSV-014 |
| Cancelled | Pickup was stopped before collection. | The order is cancelled before collection. | None | Order Manager (STK-04) | RULE-CAN-010 |

- **Prohibited:** Ready for pickup before all items are set aside (RULE-PUP-004). Collected without verification of the collector (RULE-PUP-006), without payment (RULE-PUP-008, RULE-PAY-015), or without confirmed collection (RULE-PUP-009). Collected to any other state.
- **Terminal:** Collected; Returned to stock; Cancelled.
- **Open decisions:** UBD-17 (verification, and collection by another person); UBD-18 (holding period and what follows); UBD-47 (who hands over); UBD-32 and UBD-33 (locations and hours).

### 32.7 SM-07 Return Lifecycle

```mermaid
stateDiagram-v2
    direction LR
    [*] --> Requested
    Requested --> ReturnApproved: Meets the approved policy
    Requested --> ReturnRejected: Does not meet it
    ReturnApproved --> GoodsReceived: Goods come back
    GoodsReceived --> Assessed: Condition decided and recorded
    ReturnRejected --> [*]
    Assessed --> [*]
```

| State | Business meaning | Entered when | May move to | Responsible | Rules |
|---|---|---|---|---|---|
| Requested | A customer has asked to return goods. | The request is recorded against a delivered or collected order. | Approved; Rejected | Customer Support Representative (STK-06) | RULE-RET-001, RULE-RET-004 |
| Approved | The request meets the policy and the goods may come back. | Authorized staff approve it. | Goods received | Not decided (UBD-27) | RULE-RET-002, RULE-RET-003 |
| Rejected | The request does not meet the policy. | Authorized staff reject it, with a reason. | None | Not decided (UBD-27) | RULE-RET-003 |
| Goods received | The goods are back and held apart from sellable stock. | The goods are received by a recorded movement. | Assessed | Inventory Manager (STK-03) | RULE-INV-013 |
| Assessed | The goods have been classified as sellable or damaged. | Staff record the decision. | None | Inventory Manager (STK-03) | RULE-RET-005, RULE-RET-006, RULE-INV-014 |

- **Prohibited:** Requested against an order that was never delivered or collected (RULE-RET-004). Goods received to sellable stock without assessment (RULE-INV-014). Any return state creating a refund by itself (RULE-RET-007).
- **Terminal:** Rejected; Assessed.
- **Open decisions:** UBD-20 (eligibility and time limits); UBD-21 (whether and how a refund follows); UBD-27 (who approves). Recording return requests is placed in Release 2 (RC-04).

### 32.8 SM-08 Refund Lifecycle

```mermaid
stateDiagram-v2
    direction LR
    [*] --> RefundRequested
    RefundRequested --> RefundApproved: Authorized approval, within the refundable amount
    RefundRequested --> RefundRejected
    RefundApproved --> InProcess: Sent for payment
    InProcess --> RefundCompleted: Return of the money confirmed
    InProcess --> RefundFailed
    RefundFailed --> InProcess: Processed again under the same approval
    RefundRejected --> [*]
    RefundCompleted --> [*]
```

| State | Business meaning | Entered when | May move to | Responsible | Rules |
|---|---|---|---|---|---|
| Requested | A refund has been asked for, by a customer, by staff, or by the cancellation of a paid order. | The request is recorded against the order and payment. | Approved; Rejected | Customer Support Representative (STK-06) or Order Manager (STK-04) | RULE-CAN-004, RULE-REF-004 |
| Approved | The business has agreed to return the money. **No money has moved.** The amount now counts against the refundable amount. | Authorized staff approve it, within the refundable amount. | In process | Not decided (UBD-44); Business Owner proposed | RULE-REF-001, RULE-REF-002, RULE-REF-005 |
| Rejected | The business has refused the refund. | Authorized staff reject it, with a reason. | None | Not decided (UBD-44) | RULE-REF-014 |
| In process | The refund has been sent for payment and is not yet confirmed. | The Accountant processes it. | Completed; Failed | Accountant (STK-05) | RULE-REF-008 |
| Completed | The money has been returned. | The return of the money is confirmed. | None | Accountant (STK-05) | RULE-REF-008, RULE-REF-013 |
| Failed | An attempt to pay the refund did not succeed. The refund is still owed. | The payment of the refund fails. | In process | Accountant (STK-05) | RULE-REF-009 |

- **Prohibited:** In process without approval (RULE-REF-001). Approved for more than the refundable amount (RULE-REF-005). Completed without confirmation that the money was returned (RULE-REF-008). Completed entered twice (RULE-REF-010). Approval by a person without authority (RULE-AUT-011).
- **Terminal:** Rejected; Completed.
- **Open decisions:** UBD-44 (who approves); UBD-21 (method, currency, timing, delivery charges); UBD-11 (what the provider supports).

---

## 33. Cross-Domain Business Invariants

An invariant is a condition that must hold at all times, across domains, whatever sequence of events occurs. Each is enforced by the rules listed. How it is enforced technically is not prescribed here.

| ID | Invariant | What must always hold | Enforced by | Business consequence if violated |
|---|---|---|---|---|
| BI-01 | Available inventory is never negative | For every SKU, at every moment, sellable stock less reserved stock is zero or more. | RULE-INV-002, RULE-INV-003, RULE-INV-005, RULE-RSV-005 | The business has promised goods it does not hold. Orders must be cancelled and refunded, and customers lose trust. |
| BI-02 | A reservation ends once | Every reservation is consumed or released exactly once. | RULE-RSV-006, RULE-RSV-007, RULE-RSV-008 | Ended twice, stock is deducted or restored twice. Never ended, stock stays locked and cannot be sold. |
| BI-03 | Stock is deducted once per fulfillment | The units of an order line leave sellable stock once, at one event. | RULE-RSV-011, RULE-RSV-012, RULE-INV-008 | Recorded stock falls below physical stock. The business stops selling goods it still has, and counts stop agreeing. |
| BI-04 | Historical order totals do not change | No later change to a product, price, rate, or setting alters the lines, amounts, currency, or rate of a placed order. | RULE-ORD-004, RULE-ORD-005, RULE-ORD-007, RULE-PRI-005, RULE-PRI-014, RULE-CUR-007 | The business cannot show what a customer agreed to pay. Refunds, disputes, and accounts lose their basis. |
| BI-05 | Every amount has a currency | No monetary amount is recorded or shown without its currency. | RULE-CUR-010, RULE-CUR-013, RULE-CUR-017 | A figure cannot be interpreted. USD and KHR amounts are confused, and totals and reconciliation are wrong. |
| BI-06 | Online payment success rests on verification | An order paid online is treated as paid only on verification against the provider's authoritative record. | RULE-PAY-002, RULE-PAY-003, RULE-PAY-012, RULE-PAY-017 | Goods are released without payment, or a customer who paid is treated as unpaid. |
| BI-07 | A payment confirmation takes effect once | Repeated confirmation of one payment changes the order, stock, and financial record once. | RULE-PAY-005, RULE-PAY-008, RULE-PAY-009 | Money is recorded that was not received, or an order advances twice. |
| BI-08 | One purchase attempt creates one order | Repeated submission of one checkout creates at most one order. | RULE-CHK-011, RULE-ORD-002 | Stock is reserved twice, the customer may be charged twice, and staff prepare an order nobody wants. |
| BI-09 | A goods receipt takes effect once | One delivery of goods increases stock once. | RULE-SUP-006, RULE-INV-008, RULE-INV-011 | Recorded stock exceeds physical stock, and the business oversells. |
| BI-10 | Refunds never exceed the refundable amount | Completed refunds, plus refunds approved or in process, never exceed the amount paid on the order. | RULE-REF-004, RULE-REF-005, RULE-REF-006, RULE-REF-010 | The business pays out money it never received. The loss may not be recoverable. |
| BI-11 | Restricted operations need authority | Nobody performs or approves a restricted operation without the authority for it. | RULE-AUT-001, RULE-AUT-005, RULE-AUT-011, RULE-REF-001, RULE-INV-015, RULE-PRI-004 | Prices, stock, or money change without control, and the business cannot rely on its own records. |
| BI-12 | Pickup completion requires confirmed collection | A pickup order is complete only after collection by a verified person has been confirmed. | RULE-PUP-006, RULE-PUP-009, RULE-ORD-012 | Goods still in the store are counted as sold, or are handed to the wrong person. |
| BI-13 | Notification failure does not corrupt transactions | The validity and content of an order, payment, or refund never depend on whether a message was delivered. | RULE-NOT-007, RULE-NOT-008 | A valid order is lost or reversed because of a messaging fault, or a record is left half-made. |
| BI-14 | Exceptions remain traceable | Every exception is recorded with what happened, who resolved it, and how. | RULE-ORD-015, RULE-FIN-004, RULE-AUD-001, RULE-INV-007 | Losses and errors cannot be explained or prevented from recurring. |
| BI-15 | Order, payment, and fulfillment states stay independent | No state of an order, its payment, or its fulfillment is inferred from another. | RULE-ORD-009, RULE-ORD-012, RULE-REF-008 | An unpaid order is treated as paid, a paid order as delivered, or an approved refund as returned money. |
| BI-16 | Completion requires goods and payment | No order is complete until the customer has the goods and the business has the money. | RULE-ORD-012, RULE-PAY-014, RULE-PAY-015, RULE-DLV-008 | The business closes orders on which it is still owed money or still holds the goods. |

---

## 34. Business Decision Tables

Each outcome is marked **Confirmed**, **Derived**, **Proposed**, or **Undecided**. An undecided outcome is not given a default.

### 34.1 DT-01 Fulfillment and Payment Method Eligibility

| Fulfillment | Online payment | Cash on delivery | Pay at pickup |
|---|---|---|---|
| Home delivery | Allowed — Confirmed (DEC-12) | Allowed — Confirmed (DEC-12) | Not allowed — Confirmed (DEC-13 limits it to pickup) |
| In-store pickup | Allowed — Confirmed (DEC-13) | Not allowed — Confirmed (DEC-12 limits it to delivery) | Allowed — Confirmed (DEC-13) |

Rule: RULE-CHK-007. **Undecided:** which online payment methods are offered, the currencies each accepts, and how they settle (UBD-10, UBD-11).

### 34.2 DT-02 Product Purchase Eligibility

A SKU can be ordered only if every row is satisfied.

| Condition | Required | Status | Rule |
|---|---|---|---|
| The product is published | Yes | Proposed | RULE-CAT-003 |
| The product and SKU are not withdrawn or archived | Yes | Derived | RULE-CAT-008, RULE-CAT-010 |
| The SKU has a USD price | Yes | Proposed | RULE-PRI-003 |
| The SKU has available stock for the quantity wanted | Yes | Confirmed | RULE-INV-002 |
| A valid exchange rate is in force, if the amount is to be shown or charged in KHR | Yes | Derived | RULE-CUR-006 |
| The product meets the approved minimum information | Yes | Undecided: the minimum is not defined (UBD-41) | RULE-CAT-005 |

### 34.3 DT-03 Inventory Reservation Eligibility

| Situation | Is stock reserved? | Status | Rule |
|---|---|---|---|
| Item added to a cart | No | Derived | RULE-RSV-001 |
| Order placed, online payment not yet verified | Yes | Confirmed | RULE-RSV-002 |
| Order placed with cash on delivery or pay at pickup | Yes | Derived | RULE-RSV-013 |
| Fewer units available than a line needs | No order is placed, and nothing is reserved | Derived | RULE-RSV-004 |
| Online payment fails | The reservation is kept | Proposed | RULE-RSV-010 |
| Order cancelled before handover | Released | Confirmed | RULE-RSV-007 |
| Unpaid order reaches the end of the holding period | Released | Confirmed; the period is Undecided (UBD-15) | RULE-RSV-008, RULE-RSV-009 |
| Handover | Consumed | Proposed (UBD-55) | RULE-RSV-011 |
| Pickup order not collected | Kept until resolved | Undecided (UBD-18) | RULE-RSV-014 |

### 34.4 DT-04 Order Confirmation Eligibility

| Payment method | Payment state | Order confirmed? | Status | Rule |
|---|---|---|---|---|
| Online payment | Verified | Yes | Proposed | RULE-ORD-003 |
| Online payment | Pending, failed, or not begun | No | Derived | RULE-PAY-012, RULE-PAY-017 |
| Cash on delivery | Unpaid | Yes, on placement | Proposed | RULE-ORD-003 |
| Pay at pickup | Unpaid | Yes, on placement | Proposed | RULE-ORD-003 |
| Any | Order placed more than once from one attempt | One order only | Derived | RULE-CHK-011 |

**Undecided:** whether an offline-payment order needs a check by staff before it is confirmed (UBD-56).

### 34.5 DT-05 Payment Confirmation Eligibility

| Evidence | Treated as paid? | Status | Rule |
|---|---|---|---|
| Verified against the provider's record; amount and currency equal the amount due | Yes | Confirmed | RULE-PAY-002, RULE-PAY-006 |
| Success shown to the customer, no verification | No | Derived | RULE-PAY-003 |
| Verified, but amount or currency differs | Not in full; an exception | Undecided how it is resolved (UBD-57) | RULE-PAY-007 |
| The same confirmation a second time | No further effect | Derived | RULE-PAY-009 |
| Verified after the order expired | Not without stock | Undecided (UBD-57) | RULE-RSV-015 |
| Cash collected at delivery and recorded | Yes | Confirmed | RULE-PAY-014 |
| Payment taken at pickup and recorded | Yes | Derived | RULE-PAY-015 |
| Cash said to be collected, not recorded | No | Confirmed | RULE-PAY-014 |

### 34.6 DT-06 Cancellation Eligibility

The first eight rows are stages. The last three are payment conditions that combine with a stage. No cancellation policy exists (UBD-40), so most outcomes are undecided. **No default is assumed for them.**

| Condition | Can it be cancelled? | Status | Required approval | Inventory | Payment | Refund | Notification |
|---|---|---|---|---|---|---|---|
| Awaiting payment | Yes | Derived (RULE-CAN-003). Who may cancel is Undecided. | Undecided (UBD-40) | Reservation released | None taken. A later payment is handled under RULE-RSV-015. | None | RULE-CAN-009 |
| Failed payment | Yes | Derived (RULE-CAN-003). Who may cancel is Undecided. | Undecided (UBD-40) | Reservation released | None taken | None | RULE-CAN-009 |
| Confirmed, preparation not begun | Not decided | Undecided (UBD-40) | Undecided | If cancelled: reservation released | Depends on the payment condition below | Depends on the payment condition below | RULE-CAN-009 |
| Being prepared | Not decided | Undecided (UBD-40) | Undecided | If cancelled: reservation released; goods return to the shelf (RULE-CAN-010) | As above | As above | RULE-CAN-009 |
| Ready for pickup | Not decided | Undecided (UBD-40, UBD-18) | Undecided | If cancelled: reservation released; goods return to the shelf | As above | As above | RULE-CAN-009 |
| Dispatched | Not decided | Undecided (RULE-CAN-007; UBD-40, UBD-19) | Undecided | Already deducted, if RULE-RSV-011 is approved. Goods return only by a recorded movement (RULE-DLV-013). | As above | As above | RULE-CAN-009 |
| Delivered | No | Prohibited — Derived (RULE-CAN-006) | Not applicable | None. A return applies. | None | Only through a return or refund request | Not applicable |
| Collected | No | Prohibited — Derived (RULE-CAN-006) | Not applicable | None. A return applies. | None | Only through a return or refund request | Not applicable |
| Fully paid, not handed over | Follows the stage | — | Refund approval is always required (RULE-REF-001) | Follows the stage | Payment stays recorded | A refund request for the amount paid is raised — Confirmed (RULE-CAN-004). Money returns only after approval (RULE-CAN-005). | RULE-CAN-009; RULE-REF-013 when refunded |
| Unpaid, not handed over | Follows the stage | — | None for a refund | Follows the stage | Payment becomes not required | None — Derived (RULE-REF-006) | RULE-CAN-009 |
| Partly refunded, not handed over | Follows the stage | — | Refund approval is always required | Follows the stage | Payment stays recorded | A refund request for no more than the remaining refundable amount — Derived (RULE-REF-005) | RULE-CAN-009; RULE-REF-013 when refunded |

### 34.7 DT-07 Delivery Dispatch Eligibility

An order may be dispatched only if every row is satisfied.

| Condition | Required | Status | Rule |
|---|---|---|---|
| The order is confirmed and not cancelled | Yes | Derived | RULE-DLV-006 |
| All items are picked | Yes | Confirmed | RULE-DLV-003 |
| The order is packed | Yes | Proposed | RULE-DLV-004 |
| A delivery party is assigned | Yes | Proposed | RULE-DLV-005 |
| Online payment: payment verified | Yes | Derived | RULE-PAY-017 |
| Cash on delivery: payment not required before dispatch | Dispatched unpaid | Confirmed | RULE-PAY-014 |
| The address is within the service area | Yes | Undecided: no area is defined (UBD-13) | RULE-DLV-002 |

### 34.8 DT-08 Pickup Completion Eligibility

A pickup order is completed only if every row is satisfied.

| Condition | Required | Status | Rule |
|---|---|---|---|
| The order is ready for pickup | Yes | Derived | RULE-PUP-004 |
| The person collecting is verified as entitled | Yes | Derived; the method is Undecided (UBD-17) | RULE-PUP-006, RULE-PUP-007 |
| Online payment: payment verified | Yes | Derived | RULE-PUP-008 |
| Pay at pickup: payment taken and recorded | Yes | Derived | RULE-PAY-015 |
| Collection is confirmed | Yes | Confirmed | RULE-PUP-009 |
| Collection by someone other than the customer | Not decided | Undecided (UBD-17) | RULE-PUP-007 |
| Collection after the holding period | Not decided | Undecided (UBD-18) | RULE-PUP-010 |

### 34.9 DT-09 Refund Eligibility

| Situation | Can a refund be approved? | Status | Rule |
|---|---|---|---|
| Nothing has been paid on the order | No | Derived | RULE-REF-006 |
| Amount requested is within the refundable amount | Yes, by authorized staff | Confirmed that approval is needed; who approves is Undecided (UBD-44) | RULE-REF-001, RULE-REF-005 |
| Amount requested exceeds the refundable amount | No | Derived | RULE-REF-005 |
| A refund for the same amount and reason is already approved or in process | No | Derived | RULE-REF-010 |
| The approver is the requester or the payer | Only with compensating review, where staffing requires it | Proposed | RULE-REF-002, RULE-AUT-007 |
| A paid order is cancelled before handover | A request is raised for the amount paid | Confirmed | RULE-CAN-004 |
| Goods are returned | Depends on the return and refund policy | Undecided (UBD-20, UBD-21) | RULE-RET-002, RULE-RET-007 |
| The delivery charge is included | Not decided | Undecided (UBD-21) | RULE-REF-012 |
| Refund in a currency other than the payment currency | Not decided | Undecided (UBD-21) | RULE-CUR-015 |

### 34.10 DT-10 Returned Stock Classification

| Assessment | Stock outcome | Available for sale? | Status | Rule |
|---|---|---|---|---|
| Not yet assessed | Returned stock awaiting inspection | No | Confirmed | RULE-INV-013 |
| Assessed as fit for sale | Moved to sellable stock by a recorded decision | Yes | Confirmed | RULE-INV-014, RULE-RET-006 |
| Assessed as not fit for sale | Moved to damaged stock | No | Derived | RULE-RET-006, RULE-INV-012 |
| Goods back from a failed delivery | Assessed as above before any sale | Not until assessed | Derived | RULE-DLV-013 |

What makes goods fit for sale is for the business to define (UBD-20). No condition criteria are set here.

### 34.11 DT-11 Inventory Adjustment Approval

| Situation | Outcome | Status | Rule |
|---|---|---|---|
| Staff without authority attempt an adjustment | Refused and recorded | Confirmed | RULE-INV-015, RULE-AUT-011 |
| Adjustment without a reason | Refused | Confirmed | RULE-INV-010 |
| Authorized adjustment with a reason | Applied and attributed | Confirmed | RULE-INV-015, RULE-INV-018 |
| Adjustment that would leave sellable stock below reserved stock | Applied only together with identifying the affected orders | Derived | RULE-INV-016 |
| Whether an adjustment needs approval before it takes effect, or review afterwards | Not decided | Undecided (UBD-45) | RULE-INV-017 |
| Whether approval depends on the size or value of the adjustment | Not decided. No threshold is assumed. | Undecided (UBD-45) | RULE-INV-017 |
| The person adjusting is also the person reviewing | Compensating review by another person or the Business Owner | Proposed | RULE-AUT-007 |

### 34.12 DT-12 Sensitive Administrative Actions

"Authorization required" is Confirmed for every row (RULE-AUT-005). Who holds the authority, and whether a second person is needed, are proposals from BA-003 and are **not approved** (UBD-27).

| Action | Authorization required | Reason recorded | Second person | Proposed authority (BA-003) | Rules |
|---|---|---|---|---|---|
| Change a price | Yes — Confirmed | Proposed | Not proposed | Business Owner accountable; Administrator performs | RULE-PRI-004, RULE-AUD-003 |
| Change the exchange rate | Yes — Confirmed | Proposed | Not proposed | Business Owner approves the policy; Accountant applies it | RULE-CUR-004 |
| Adjust stock | Yes — Confirmed | Yes — Confirmed | Undecided (UBD-45) | Inventory Manager performs; review by the Business Owner proposed | RULE-INV-015, RULE-INV-017 |
| Approve a refund | Yes — Confirmed | Proposed | Proposed: not the requester or the payer | Business Owner, or a delegate who does not process refunds (UBD-44) | RULE-REF-001, RULE-REF-002 |
| Process a refund | Yes — Confirmed | Proposed | Follows approval | Accountant | RULE-REF-008 |
| Cancel an order | Yes — Confirmed | Yes — Derived | Undecided (UBD-40) | Order Manager | RULE-CAN-008 |
| Grant or widen staff access | Yes — Confirmed | Proposed | Proposed: approver is not the Administrator who makes the change | Business Owner approves; Administrator performs | RULE-AUT-003, RULE-AUT-008 |
| Change a business setting | Yes — Confirmed | Proposed | Not proposed | Administrator | RULE-AUT-013 |
| Publish or withdraw a product | Yes — Proposed | Not proposed | Not proposed | Administrator | RULE-CAT-003 |
| Review the audit record | Yes — Proposed | Not applicable | Proposed: not only the person recorded | Business Owner | RULE-AUT-014, RULE-AUD-007 |

---

## 35. Exception and Recovery Rules

Each case states the business outcome expected. None prescribes a technical recovery. Responsible stakeholders are those proposed in BA-003.

| ID | Scenario | Business risk | Expected business outcome | Affected records | Responsible (proposed) | Relevant rules | Reconciliation or recovery | Open decisions |
|---|---|---|---|---|---|---|---|---|
| EXC-01 | Two customers attempt to purchase the last available unit | Overselling | At most one order is placed. The other customer is told the item is no longer available before any order or charge exists. | Reservation; order | Inventory Manager (STK-03) | RULE-INV-002, RULE-RSV-003, RULE-RSV-005 | None needed if the rule holds. | — |
| EXC-02 | Product price changes during checkout | Customer charged an amount they did not agree to | The order is not placed until the customer has seen and confirmed the new total. The current price is charged. | Cart; order | Business Owner (STK-01) | RULE-PRI-002, RULE-PRI-007, RULE-PRI-008 | None. | — |
| EXC-03 | Inventory changes during checkout | Order accepted for stock no longer available | Availability is rechecked at placement. If any line cannot be reserved in full, no order is placed and the customer is told. | Cart; reservation | Inventory Manager (STK-03) | RULE-RSV-003, RULE-RSV-004, RULE-CHK-008 | None. | UBD-56 |
| EXC-04 | Payment failure after order creation | Stock locked by an order that will not be paid; customer unsure what happened | The order is not paid. The customer is told and may retry while the order is open. The reservation is kept until the order is paid, cancelled, or expires. | Order; payment; reservation | Accountant (STK-05) | RULE-PAY-010, RULE-PAY-011, RULE-RSV-010, RULE-NOT-003 | Unpaid orders are reviewed and expire at the end of the approved period. | UBD-15 |
| EXC-05 | Payment confirmation arriving after reservation expiration | Paid order with no stock, or money kept for an order that will not be fulfilled | The payment is recorded. The order is restored only if stock can be reserved again; otherwise the money is returned. | Payment; order; reservation; refund | Accountant (STK-05) | RULE-RSV-015, RULE-PAY-002, RULE-REF-001 | The Accountant identifies the payment as an exception and resolves it under the approved policy. | UBD-57, UBD-15 |
| EXC-06 | Duplicate payment confirmation | Money recorded twice | The second confirmation has no effect. | Payment | Accountant (STK-05) | RULE-PAY-009, RULE-PAY-005 | Reconciliation confirms one payment against the provider's record. | — |
| EXC-07 | Customer charged but order confirmation unavailable | Customer has paid and has no evidence of an order | Verification against the provider's record establishes the payment. The order is confirmed on verification, and the customer is told. If the order cannot be honored, the money is returned. | Payment; order; notification | Accountant (STK-05) | RULE-PAY-002, RULE-PAY-003, RULE-NOT-007, RULE-NOT-008 | Payments at the provider without a confirmed order are found in reconciliation and resolved. | UBD-57, UBD-11 |
| EXC-08 | Duplicate order submission | Two orders, two reservations, possibly two charges | One order exists. | Order; reservation; payment | Order Manager (STK-04) | RULE-CHK-011, RULE-PAY-008 | None if the rule holds. A duplicate found later is cancelled and any second charge refunded. | — |
| EXC-09 | Physical stock discrepancy | Overselling, or sellable goods not offered | The record is corrected by a reasoned, attributed adjustment. Orders whose stock is missing are identified and resolved. | Stock movement; reservation; order | Inventory Manager (STK-03) | RULE-INV-015, RULE-INV-016, RULE-INV-019 | A count, then adjustment, then review by the appointed person. | UBD-45, UBD-01 |
| EXC-10 | Goods receiving quantity mismatch | Stock recorded that was never received | The counted quantity is added. The difference from the supplier's document is recorded with the receipt. | Goods receipt; stock movement | Inventory Manager (STK-03) | RULE-SUP-003, RULE-SUP-004, RULE-INV-011 | The business takes up the difference with the supplier outside the platform. | — |
| EXC-11 | Delivery failure | Goods and money both unaccounted for | The failure is recorded with its reason. Goods that come back are received by a recorded movement and assessed. Any payment already received is dealt with under the refund rules. | Delivery; order; stock movement; refund | Order Manager (STK-04) | RULE-DLV-011, RULE-DLV-013, RULE-RSV-016, RULE-REF-006 | The Order Manager closes the exception under the approved procedure. | UBD-19, UBD-55 |
| EXC-12 | Uncollected pickup order | Stock locked indefinitely; unpaid order never completed | After the holding period the order is resolved under the approved procedure. Its stock is released only then. A payment already received is dealt with under the refund rules. | Pickup; order; reservation; refund | Order Manager (STK-04) | RULE-PUP-010, RULE-RSV-014, RULE-CAN-004 | The Order Manager reviews orders past the holding period. | UBD-18 |
| EXC-13 | Cash collection discrepancy | Loss of cash | The amount recorded as collected stands. The shortfall is recorded against the collector as a discrepancy and investigated. | Payment; cash handover | Accountant (STK-05) | RULE-PAY-016, RULE-FIN-003, RULE-FIN-004 | The Accountant compares collections with handovers for each collector. | UBD-19, UBD-46 |
| EXC-14 | Refund processing failure | Customer not repaid; refund counted when it was not paid | The refund is not counted as refunded. It remains owed and is processed again without a second approval. | Refund | Accountant (STK-05) | RULE-REF-008, RULE-REF-009 | Approved refunds not yet completed are reviewed until they are paid. | UBD-21, UBD-11 |
| EXC-15 | Duplicate refund request | Customer repaid twice | The second request is not approved, because the first already uses the refundable amount. | Refund | Accountant (STK-05) | RULE-REF-005, RULE-REF-010 | None if the rule holds. | — |
| EXC-16 | Unauthorized inventory adjustment | Stock changed without control; concealment of loss | The attempt is refused and recorded. | Audit record | Business Owner (STK-01) | RULE-INV-015, RULE-AUT-011, RULE-AUD-001 | The Business Owner reviews refused attempts. | UBD-45 |
| EXC-17 | Unauthorized refund approval | Money paid out without control | The attempt is refused and recorded. No refund is paid. | Audit record; refund | Business Owner (STK-01) | RULE-REF-001, RULE-AUT-011, RULE-AUD-001 | The Business Owner reviews refused attempts. | UBD-44 |
| EXC-18 | Customer notification failure | Customer uninformed; wasted journey or missed delivery | The transaction stands. The failed message is recorded and visible to staff, who can contact the customer. | Notification | Customer Support Representative (STK-06) | RULE-NOT-007, RULE-NOT-008 | Staff review failed messages. The retry policy is undecided. | UBD-25 |
| EXC-19 | Interrupted checkout session | Customer unsure whether an order exists | If the customer had not confirmed, nothing exists. If they had, one order exists and they can find it. | Cart; order | Business Owner (STK-01) | RULE-CHK-013, RULE-CHK-011, RULE-GST-004 | None. Whether the cart is still there on return is undecided. | UBD-58 |

---

## 36. Business Rule Conflicts and Dependencies

### 36.1 Conflicts and Tensions

No two rules in this document contradict each other. The items below are tensions: places where two legitimate rules or requirements pull against each other, or where an earlier document is inconsistent. Each needs a business decision, not a redraft.

| ID | Tension | Between | Effect if left unresolved | Resolved by |
|---|---|---|---|---|
| RC-01 | Unpaid orders hold stock that paying customers could buy. | RULE-RSV-002, RULE-RSV-010, and RULE-RSV-013 against RULE-INV-002 | A short holding period loses customers who pay slowly. A long one locks stock behind orders that will never be paid. | UBD-15, UBD-18 |
| RC-02 | Goods reserved for an order are still on a shelf the store can sell from. | RULE-RSV-011 against the physical store (DEC-14, DEC-15) | A reserved unit is sold over the counter, and the online order cannot be met. Applies under every synchronization approach. | UBD-01, UBD-55; a physical set-aside procedure |
| RC-03 | A guest should find their order easily, and nobody else should find it at all. | RULE-GST-004 against RULE-GST-005 | Too little verification exposes orders. Too much defeats guest checkout. | UBD-16 |
| RC-04 | Every return request must be assessed in Release 1, but recording return requests is placed in Release 2. | BR-RET-002 (Must Have, R1) against BR-RET-001 (Should Have, R2) | Staff assess requests they have nowhere to record. Decisions cannot be reviewed or kept consistent. | A release decision on BR-RET-001 |
| RC-05 | Returned goods must be assessed before resale in Release 1, but recording their inspection is placed in Release 2. | RULE-INV-013 and RULE-INV-014 (R1) against BR-RET-005 (R2) | The decision is recorded and the condition that justified it is not. | A release decision on BR-RET-005 |
| RC-06 | Sensitive actions should need a second person, and the business may have very few staff. | RULE-AUT-006 and RULE-REF-002 against UBD-43 | Either the control is waived in practice, or one person becomes a bottleneck. | UBD-43, UBD-27; RULE-AUT-007 as the fallback |
| RC-07 | Nothing may be published without content in both languages, and nobody is yet responsible for writing it. | RULE-CAT-007 and RULE-LOC-004 against UBD-50 | The catalog cannot be made ready for launch, or the rule is quietly relaxed. | UBD-50, UBD-41 |
| RC-08 | The customer must see the exact total before confirming, and two of its components are undefined. | RULE-CHK-009 against RULE-PRI-012 and RULE-PRI-013 | Checkout cannot be specified. | UBD-14, UBD-22 |
| RC-09 | A customer may be shown a price in KHR and be charged in another currency. | RULE-CUR-011 and RULE-CUR-014 against RULE-CUR-012 and RULE-CUR-016 | The customer pays an amount or a currency they did not expect. | UBD-10, UBD-11, UBD-54 |
| RC-10 | Customers must be notified, and a failed notification must not undo a transaction. | BR-NOT-001 and related requirements against RULE-NOT-007 | Read strictly, a messaging fault would invalidate a paid order. | Resolved in this document: notification is an obligation with a recovery path (RULE-NOT-008), not a condition of the transaction. The business should confirm. |
| RC-11 | Orders paid online wait for payment before preparation; orders paid in cash are prepared unpaid. | RULE-PAY-017 against RULE-ORD-003 | The business does work, and holds stock, for cash orders that may be refused or never collected (BA-001 RSK-05). | UBD-18, UBD-19, UBD-56 |
| RC-12 | Transaction records must be preserved, and personal information must not be kept indefinitely. | RULE-DAT-002 against RULE-DAT-003 and RULE-CUS-010 | The business either breaches a retention duty or destroys records it must keep. | UBD-29 |
| RC-13 | One requirement covers raising, approving, and recording a refund, under one owner who also pays refunds. | BR-PAY-008 and BR-RET-003 as owned in BA-002 against RULE-REF-002 | The requirement, as written and owned, permits the self-approval the rules propose to prevent. | BA-003 ownership finding; UBD-44 |

### 36.2 Dependencies Between Decisions

Many rules wait on one decision, and several decisions wait on each other. The chains below are the ones that govern the order in which the business should decide.

```mermaid
flowchart LR
    A[UBD-30 Who decides] --> B[UBD-27, UBD-43, UBD-47<br/>Staff and roles]
    B --> C[UBD-44, UBD-45, UBD-46<br/>Approval and reconciliation]
    B --> D[UBD-01 Store stock approach]
    E[UBD-02 Existing systems] --> D
    D --> F[UBD-05 Opening stock]
    D --> G[UBD-55 Deduction event]
    H[UBD-11 Payment gateway] --> I[UBD-10 Settlement and currencies]
    I --> J[UBD-09 Rounding<br/>UBD-59 Reporting currency]
    H --> K[UBD-15 Reservation expiry<br/>UBD-57 Payment exceptions]
    H --> L[UBD-21 Refund policy]
    M[UBD-12 Delivery provider] --> N[UBD-13, UBD-14, UBD-19<br/>Areas, charges, failures]
    O[UBD-29 Legal obligations] --> P[UBD-20, UBD-21, UBD-22, UBD-23<br/>Returns, refunds, tax, invoices]
    Q[UBD-25 Notification channels] --> R[UBD-16 Guest verification]
```

The number of rules waiting on each decision is in [Section 38.4](#384-rules-waiting-on-each-decision).

### 36.3 Requirement Gaps From BA-004

BA-004 proposed eight requirement gaps. The project reviewer recommends investigating RG-01, RG-02, RG-03, RG-06, and RG-08 for Release 1, considering RG-04 and RG-05 for Release 2, and deferring RG-07. **These recommendations are not formally approved.** The gaps remain proposals, BA-002 has not been changed, and none is treated here as a requirement.

| Gap | Subject | Reviewer recommendation (not approved) | Business rule implications | Rules that hold the position |
|---|---|---|---|---|
| RG-01 | Accessibility | Investigate for Release 1 | None on commercial correctness. If adopted, it becomes non-functional requirements against a target the business approves. It may also be a legal obligation. | None. Decision: UBD-51, UBD-29 |
| RG-02 | Published customer policies | Investigate for Release 1 | Significant. Rules on cancellation, return, refund, delivery charges, and tax each refer to "the approved policy". A customer cannot be held to, or rely on, a policy they cannot read. Publication would also bear on whether the customer must accept terms. | RULE-CHK-012, RULE-CAN-002, RULE-RET-002, RULE-REF-011, RULE-PRI-012 |
| RG-03 | Interrupted purchase and cart persistence | Investigate for Release 1 | Limited. A persisted cart must still hold no stock and no price, and must be brought up to date when shown again. Persistence needs a retention decision. | RULE-CART-007, RULE-CART-008, RULE-CART-010, RULE-CHK-013. Decision: UBD-58 |
| RG-04 | Linking guest orders to accounts | Consider for Release 2 | Significant for privacy. Linking needs proof that the order belongs to the account holder, which is the guest verification question again. | RULE-GST-010, RULE-GST-005. Decision: UBD-58, UBD-16 |
| RG-05 | Repeat purchases | Consider for Release 2 | Limited. A repeated order is a new order: it takes current prices and current availability, never those of the earlier order. | RULE-PRI-002, RULE-ORD-007, RULE-CART-008 |
| RG-06 | Expected delivery or readiness times | Investigate for Release 1 | Moderate. A time shown to a customer is a promise. No service level exists to base one on. | RULE-DLV-015, RULE-PUP-012. Decision: UBD-12, UBD-33 |
| RG-07 | Side-by-side product comparison | Defer | None. A presentation matter with no commercial rule. | None |
| RG-08 | Small screens and unreliable networks | Investigate for Release 1 | Significant for integrity. A dropped connection must never leave the customer or the business unsure whether an order or payment exists. The rules already require this; the gap concerns how well it is experienced. | RULE-CHK-011, RULE-CHK-013, RULE-CHK-014, RULE-PAY-003, RULE-PAY-009 |

---

## 37. Business Rule Validation Scenarios

Scenarios are written at business level, in Given / When / Then form. They are not executable tests. Each exercises the rules listed against it. Scenarios that depend on an undecided policy say "the approved period", "the approved policy", or "the approved procedure"; they cannot be run until that policy exists.

### 37.1 Coverage

| Area | Positive | Negative | Boundary | Duplicate event | Exception | Total |
|---|---|---|---|---|---|---|
| Inventory | 3 | 3 | 1 | 1 | 1 | 9 |
| Reservations | 2 | 1 | 1 | 2 | 1 | 7 |
| Checkout | 2 | 3 | — | 1 | 1 | 7 |
| Order creation | 3 | 2 | — | — | — | 5 |
| Pricing | 1 | 2 | — | — | 1 | 4 |
| Currency | 2 | 2 | 1 | — | — | 5 |
| Payment verification | 2 | 3 | — | 1 | — | 6 |
| Cancellation | 3 | 1 | — | — | — | 4 |
| Delivery | 1 | 2 | — | — | 1 | 4 |
| Pickup | 2 | 2 | 1 | — | — | 5 |
| Refunds | 1 | 3 | 1 | 1 | 1 | 7 |
| Staff authorization | 1 | 2 | — | — | 1 | 4 |
| Financial reconciliation | 2 | — | — | — | 2 | 4 |
| Notifications | — | — | — | — | 1 | 1 |
| Localization | 1 | 1 | — | — | — | 2 |
| **Total** | **26** | **27** | **5** | **6** | **10** | **74** |

### 37.2 Scenarios

| ID | Area | Type | Scenario | Rules |
|---|---|---|---|---|
| VS-001 | Inventory | Positive | **Given** a SKU has ten sellable units and three reserved, **when** availability is shown, **then** seven units are available. | RULE-INV-003 |
| VS-002 | Inventory | Boundary | **Given** a SKU has exactly one available unit, **when** a customer places an order for one unit, **then** the order is placed and no units remain available. | RULE-INV-002, RULE-RSV-003 |
| VS-003 | Inventory | Negative | **Given** a SKU has two available units, **when** a customer tries to place an order for three, **then** no order is placed, nothing is reserved, and the customer is told the quantity is not available. | RULE-INV-002, RULE-RSV-004 |
| VS-004 | Inventory | Negative | **Given** a member of staff is authorized to adjust stock, **when** they try to record an adjustment without a reason, **then** the adjustment is refused and the quantity is unchanged. | RULE-INV-010, RULE-INV-015 |
| VS-005 | Inventory | Exception | **Given** a SKU has four sellable units, all four reserved, **when** a count finds only three and the adjustment is recorded, **then** the order that can no longer be met is identified as an exception, and reserved stock does not exceed sellable stock afterwards. | RULE-INV-016, RULE-INV-005 |
| VS-006 | Inventory | Positive | **Given** ten units arrive and staff find eight sound and two damaged, **when** the receipt is recorded, **then** sellable stock rises by eight, damaged stock rises by two, and the movement names the person who received them. | RULE-INV-011, RULE-INV-012 |
| VS-007 | Inventory | Duplicate event | **Given** a delivery of goods has been recorded as received, **when** the same delivery is submitted again, **then** stock does not increase a second time. | RULE-SUP-006, RULE-INV-008 |
| VS-008 | Inventory | Negative | **Given** returned goods are awaiting inspection, **when** no member of staff has recorded a decision on them, **then** they are not available for sale. | RULE-INV-014, RULE-INV-013 |
| VS-009 | Inventory | Positive | **Given** a SKU has an approved opening quantity and recorded movements, **when** its quantity is compared with the opening quantity plus and minus the movements, **then** the two agree, and no movement has been altered. | RULE-INV-008, RULE-INV-009 |
| VS-010 | Reservations | Duplicate event | **Given** one sellable unit remains available, **when** two customers attempt to purchase that unit at the same moment, **then** no more than one reservation is established, and the business does not confirm sales exceeding available stock. | RULE-RSV-005, RULE-INV-002 |
| VS-011 | Reservations | Positive | **Given** an order has reserved three units and has not been handed over, **when** the order is cancelled, **then** the three units become available again, and the reservation cannot be released a second time. | RULE-RSV-007, RULE-RSV-006 |
| VS-012 | Reservations | Positive | **Given** ten sellable units, of which three are reserved for an order, **when** the order is handed over, **then** sellable stock is seven, reserved stock is nil, available stock is still seven, and the three units have been deducted once. | RULE-RSV-011, RULE-RSV-012 |
| VS-013 | Reservations | Duplicate event | **Given** an order's reservation has been consumed at handover, **when** the handover is recorded again, **then** no further stock is deducted. | RULE-RSV-006, RULE-RSV-012 |
| VS-014 | Reservations | Negative | **Given** a customer has the last unit of a SKU in their cart, **when** another customer places an order for it, **then** the order is placed, and the first customer is told at checkout that the item is no longer available. | RULE-RSV-001, RULE-CART-007 |
| VS-015 | Reservations | Boundary | **Given** an unpaid order has reached the end of the approved holding period, **when** the period ends, **then** the order expires and its units become available again. | RULE-RSV-008, RULE-RSV-009 |
| VS-016 | Reservations | Exception | **Given** an order has expired and its stock has been sold to another customer, **when** a payment for the expired order is then verified, **then** the order is not treated as paid and fulfillable without stock, and the payment is resolved under the approved policy. | RULE-RSV-015, RULE-PAY-002 |
| VS-017 | Checkout | Positive | **Given** a customer has items in a cart and no account, **when** they check out as a guest giving the details the order needs, **then** an order is placed without an account being created. | RULE-CHK-001, RULE-GST-002 |
| VS-018 | Checkout | Negative | **Given** a customer has chosen in-store pickup, **when** they attempt to pay by cash on delivery, **then** the combination is not offered and no order is placed with it. | RULE-CHK-007 |
| VS-019 | Checkout | Negative | **Given** a customer has chosen home delivery, **when** they attempt to pay at pickup, **then** the combination is not offered and no order is placed with it. | RULE-CHK-007 |
| VS-020 | Checkout | Duplicate event | **Given** a customer has confirmed an order, **when** the same confirmation is submitted a second time, **then** one order exists, stock is reserved once, and the customer is charged once. | RULE-CHK-011, RULE-PAY-008 |
| VS-021 | Checkout | Exception | **Given** a customer has entered checkout details but has not confirmed, **when** the session is interrupted, **then** no order, reservation, or charge exists. | RULE-CHK-013 |
| VS-022 | Checkout | Negative | **Given** a customer chooses home delivery, **when** they give no address, or an address outside the approved service area, **then** no order is placed. | RULE-CHK-003, RULE-CHK-004 |
| VS-023 | Checkout | Positive | **Given** a customer reaches the final step of checkout, **when** the total is shown, **then** they see each component, the amount to pay, and its currency, and the order placed matches it exactly. | RULE-CHK-009, RULE-CUR-014 |
| VS-024 | Order creation | Positive | **Given** prices and stock have been verified and the customer confirms, **when** the order is created, **then** it has a unique reference the customer can quote. | RULE-ORD-002, RULE-ORD-001 |
| VS-025 | Order creation | Positive | **Given** an order has been placed for a product, **when** the product is later renamed and its price is changed, **then** the order still shows the name, SKU, unit price, and quantity that applied when it was placed. | RULE-ORD-004, RULE-ORD-007 |
| VS-026 | Order creation | Negative | **Given** a product appears in a completed order, **when** a member of staff tries to delete it permanently, **then** the deletion is refused and the product can only be archived. | RULE-CAT-009 |
| VS-027 | Order creation | Positive | **Given** a cash-on-delivery order has been confirmed and prepared, **when** its states are viewed, **then** the order shows as confirmed and unpaid, and it is not complete. | RULE-ORD-009, RULE-ORD-012 |
| VS-028 | Order creation | Negative | **Given** an order has been completed, **when** a member of staff tries to return it to an earlier stage, **then** the change is refused. | RULE-ORD-014 |
| VS-029 | Pricing | Positive | **Given** an order has two lines and a delivery charge, **when** the total is calculated, **then** each line subtotal is its unit price times its quantity, and the total is the sum of the subtotals plus the charge and any applicable tax. | RULE-PRI-009, RULE-PRI-011 |
| VS-030 | Pricing | Exception | **Given** a customer is at checkout and the price of an item in their cart is changed by staff, **when** they try to confirm, **then** the order is not placed until they have seen and confirmed the new total, and the new price is the one charged. | RULE-PRI-008, RULE-PRI-002 |
| VS-031 | Pricing | Negative | **Given** a customer's device submits an order with a price lower than the recorded price, **when** the order is placed, **then** the recorded price is charged and the submitted price is ignored. | RULE-PRI-002 |
| VS-032 | Pricing | Negative | **Given** a member of staff has no authority to change prices, **when** they try to change one, **then** the change is refused and the attempt is recorded. | RULE-PRI-004, RULE-AUT-011 |
| VS-033 | Currency | Positive | **Given** a SKU is priced in USD and a rate is in force, **when** its KHR price is shown, **then** the amount is the USD price converted at that rate, and it states its currency. | RULE-CUR-002, RULE-CUR-010 |
| VS-034 | Currency | Positive | **Given** an order was placed at one rate, **when** the rate is changed afterwards, **then** the order still shows the rate and amounts that applied when it was placed. | RULE-CUR-007, RULE-CUR-013 |
| VS-035 | Currency | Negative | **Given** no valid exchange rate is in force, **when** a customer views a product, **then** no KHR amount is shown or charged. | RULE-CUR-006 |
| VS-036 | Currency | Negative | **Given** a member of staff has no authority to set the exchange rate, **when** they try to change it, **then** the change is refused and the attempt is recorded. | RULE-CUR-004, RULE-AUT-011 |
| VS-037 | Currency | Boundary | **Given** payments have been received in USD and in KHR, **when** a payment report is produced, **then** each figure states its currency, and the two are not added without a stated conversion. | RULE-CUR-017 |
| VS-038 | Payment verification | Positive | **Given** a customer has paid online and the provider's record confirms it, **when** the payment is verified, **then** the order's payment shows as paid and the order is confirmed. | RULE-PAY-002, RULE-ORD-003 |
| VS-039 | Payment verification | Negative | **Given** a customer's screen shows that payment succeeded, **when** no verification has been obtained, **then** the order is not treated as paid and is not prepared for release. | RULE-PAY-003, RULE-PAY-012 |
| VS-040 | Payment verification | Duplicate event | **Given** a payment has been verified and recorded, **when** the same confirmation arrives again, **then** the order, the stock, and the financial record change no further. | RULE-PAY-009 |
| VS-041 | Payment verification | Negative | **Given** an order's amount due is known, **when** a verified payment is for a different amount or currency, **then** the order is not treated as paid in full, and the difference is recorded as an exception. | RULE-PAY-006, RULE-PAY-007 |
| VS-042 | Payment verification | Negative | **Given** a customer attempts an online payment, **when** the payment fails, **then** the order is not paid, the customer is told, and the reservation is kept until the order is paid, cancelled, or expires. | RULE-PAY-010, RULE-RSV-010 |
| VS-043 | Payment verification | Positive | **Given** a cash-on-delivery order is handed over, **when** the cash is collected and recorded, **then** the order's payment shows as paid, and the record names who collected it. | RULE-PAY-014, RULE-DLV-009 |
| VS-044 | Cancellation | Positive | **Given** an unpaid order has not been handed over, **when** it is cancelled under the approved policy, **then** its stock is released, no refund arises, and the customer is told. | RULE-CAN-003, RULE-RSV-007 |
| VS-045 | Cancellation | Positive | **Given** an order paid online has not been handed over, **when** it is cancelled under the approved policy, **then** a refund request for the amount paid is raised, and no money is returned until the refund is approved. | RULE-CAN-004, RULE-CAN-005 |
| VS-046 | Cancellation | Negative | **Given** an order has been delivered, **when** a cancellation is attempted, **then** it is refused, and the matter is handled as a return or refund. | RULE-CAN-006 |
| VS-047 | Cancellation | Positive | **Given** an order is cancelled by a member of staff, **when** the cancellation is recorded, **then** the record shows who cancelled it, when, and why, and the customer is notified with the reason. | RULE-CAN-008, RULE-CAN-009 |
| VS-048 | Delivery | Negative | **Given** a delivery order is to be paid online and its payment is pending, **when** staff try to dispatch it, **then** the dispatch is refused. | RULE-DLV-006, RULE-PAY-017 |
| VS-049 | Delivery | Positive | **Given** a cash-on-delivery order is confirmed, prepared, and assigned, **when** staff dispatch it, **then** the dispatch is accepted although the order is unpaid. | RULE-DLV-006 |
| VS-050 | Delivery | Negative | **Given** an order has been dispatched, **when** no delivery confirmation has been recorded, **then** the order is not treated as delivered or complete. | RULE-DLV-008, RULE-ORD-012 |
| VS-051 | Delivery | Exception | **Given** a delivery cannot be completed, **when** the failure is recorded, **then** the reason is kept, the order is an exception, and the goods return to sellable stock only by a recorded movement after assessment. | RULE-DLV-011, RULE-DLV-013 |
| VS-052 | Pickup | Positive | **Given** all items of a pickup order have been set aside, **when** the order is marked ready, **then** the customer is told where and when to collect. | RULE-PUP-004, RULE-PUP-005 |
| VS-053 | Pickup | Negative | **Given** a pickup order is ready, **when** a person who cannot be verified as entitled asks for it, **then** the goods are not handed over. | RULE-PUP-006 |
| VS-054 | Pickup | Negative | **Given** a pay-at-pickup order is ready and the collector is verified, **when** no payment has been recorded, **then** the goods are not handed over and the order is not complete. | RULE-PAY-015, RULE-PUP-009 |
| VS-055 | Pickup | Positive | **Given** a pickup order is paid and the collector is verified, **when** collection is confirmed, **then** the order is complete and its stock is deducted once. | RULE-PUP-009, RULE-RSV-011 |
| VS-056 | Pickup | Boundary | **Given** a pickup order has not been collected by the end of the holding period, **when** the period ends, **then** the order is an exception to be resolved under the approved procedure, and its stock is not released before then. | RULE-PUP-010, RULE-RSV-014 |
| VS-057 | Refunds | Positive | **Given** a refund has been requested for a paid order, **when** it is approved and then paid and confirmed, **then** the refund is complete, is recorded against the order and payment, and the customer is told. | RULE-REF-001, RULE-REF-008 |
| VS-058 | Refunds | Negative | **Given** a member of staff has no authority to approve refunds, **when** they try to approve one, **then** the approval is refused and the attempt is recorded. | RULE-REF-001, RULE-AUT-011 |
| VS-059 | Refunds | Boundary | **Given** the amount paid on an order is known and nothing has been refunded, **when** a refund of exactly that amount is requested, **then** it can be approved, and nothing further is refundable. | RULE-REF-005 |
| VS-060 | Refunds | Negative | **Given** part of the amount paid on an order has been refunded, **when** a refund is requested for more than the remainder, **then** it is not approved. | RULE-REF-005 |
| VS-061 | Refunds | Duplicate event | **Given** a refund for the full amount paid has been approved and is not yet paid, **when** a second request for the same refund is made, **then** it is not approved, because the pending refund already uses the refundable amount. | RULE-REF-005, RULE-REF-010 |
| VS-062 | Refunds | Exception | **Given** an approved refund is sent for payment, **when** the payment of the refund fails, **then** the refund is not counted as refunded, remains owed, and is processed again without a second approval. | RULE-REF-009, RULE-REF-008 |
| VS-063 | Refunds | Negative | **Given** a cash-on-delivery order was refused at the door and nothing was paid, **when** a refund is requested, **then** none is due. | RULE-REF-006 |
| VS-064 | Staff authorization | Negative | **Given** a member of staff has no authority to adjust stock, **when** they try to record an adjustment, **then** it is refused, the quantity is unchanged, and the attempt is recorded. | RULE-INV-015, RULE-AUT-011 |
| VS-065 | Staff authorization | Positive | **Given** an authorized member of staff changes a price, **when** the change is made, **then** the record shows who made it, when, and the previous and new price, and staff cannot alter that record. | RULE-AUD-001, RULE-AUD-005 |
| VS-066 | Staff authorization | Negative | **Given** a member of staff whose role does not need financial records, **when** they try to view payment records, **then** access is refused. | RULE-AUT-010 |
| VS-067 | Staff authorization | Exception | **Given** one person holds the roles that request and approve refunds, **when** they approve a refund they requested, **then** the approval is recorded as such and is reviewed afterwards by another person or the Business Owner. | RULE-REF-002, RULE-AUT-007 |
| VS-068 | Financial reconciliation | Positive | **Given** payments and refunds have been recorded by all three routes over a period, **when** the Accountant reconciles the period, **then** each payment and refund matches exactly one order, with its currency. | RULE-FIN-001, RULE-FIN-002 |
| VS-069 | Financial reconciliation | Exception | **Given** a deliverer recorded cash collected on several orders, **when** less cash is handed over than was recorded, **then** the difference is recorded as a discrepancy against that collector and is resolved with a record, without changing the original entries. | RULE-FIN-003, RULE-FIN-004 |
| VS-070 | Financial reconciliation | Exception | **Given** a payment has been received from the provider, **when** it cannot be matched to any order, **then** it is recorded as an exception and is not attributed to an order by assumption. | RULE-FIN-002, RULE-PAY-005 |
| VS-071 | Financial reconciliation | Positive | **Given** an order has been paid and partly refunded, **when** its figures are viewed, **then** the total equals its components, and the amount paid less the amount refunded equals the net amount received. | RULE-DAT-008, RULE-PRI-015 |
| VS-072 | Notifications | Exception | **Given** an order has been placed and its payment verified, **when** the confirmation message cannot be sent, **then** the order and payment remain valid, and the failed message is visible to staff. | RULE-NOT-007, RULE-NOT-008 |
| VS-073 | Localization | Negative | **Given** a product has its information in English only, **when** staff try to publish it, **then** it is not published. | RULE-LOC-004, RULE-CAT-007 |
| VS-074 | Localization | Positive | **Given** a customer placed an order with Khmer selected, **when** the order is marked ready for pickup, **then** the message is sent in Khmer. | RULE-LOC-006, RULE-LOC-007 |

---

## 38. Unresolved Business Decisions

### 38.1 Status

No decision is resolved by this document. The 42 decisions of BA-002, the 8 of BA-003 (UBD-43 to UBD-50), and the 4 of BA-004 (UBD-51 to UBD-54) all remain open and unchanged. The numbering was verified against all four parent documents: UBD-54 was the highest in use. This document adds six, bringing the total to 60.

### 38.2 Consolidated Decision Summary

The responsible decision-maker for every row is **the Business Owner (STK-01), proposed**, because decision-making authority is itself unresolved (UBD-30). Advisers are named in the last column. "Required stage" is the classification given where the decision was first registered.

| Topic | Decisions | Business impact | Affected rules | Required stage | Depends on | Recommended resolution approach |
|---|---|---|---|---|---|---|
| Inventory synchronization | UBD-01 | High. Launch-critical. Decides whether online stock can be trusted. | RULE-CAT-011, RULE-INV-002, RULE-INV-006, RULE-INV-019, RULE-INV-021 | Launch-critical | UBD-02, UBD-47 | Business Owner interview and observation of store stock handling; choose among the approaches in Section 12.4. |
| Existing business systems | UBD-02 | High. Decides whether Approach C is possible and what data exists. | None directly | Required before implementation | — | Business Owner and staff interviews. |
| Opening stock | UBD-05 | High. The starting point of every stock record. | RULE-INV-008, RULE-INV-022 | Required before commercial launch | UBD-01 | Agree a count and approval procedure with the Inventory Manager. |
| Inventory reservation timing | — | Not open. BR-INV-004 fixes reservation at order placement. | RULE-RSV-001, RULE-RSV-002 | Not open | — | None needed. Confirm with the business that a cart should not hold stock. |
| Inventory reservation expiration | UBD-15 | High. Decides how long unpaid orders lock stock. | 8 rules, in: RSV, PAY | Required before implementation | UBD-11 | Business Owner decision, informed by how long online payments take to confirm. |
| Inventory deduction timing | UBD-55 | High. Decides when recorded stock falls. | RULE-RSV-011, RULE-RSV-016, RULE-CAN-010 | Required before implementation | UBD-12, UBD-47 | Approve or amend the proposal that stock is deducted at handover. |
| Payment gateway | UBD-11 | High. Launch-critical. Fixes payment, verification, and refund capabilities. | 9 rules, in: CUR, PAY, REF, FIN | Launch-critical | UBD-10 | Compare providers available to the business against the payment rules. |
| Payment settlement | UBD-10 | High. Decides which currencies can be charged and what the Accountant reconciles. | RULE-CUR-011, RULE-CUR-012, RULE-CUR-016, RULE-PAY-006, RULE-FIN-006 | Required before implementation | UBD-11 | Follows provider selection; Accountant to confirm. |
| Exchange rate source | UBD-07 | Medium. Decides where the rate comes from. | RULE-CUR-005 | Required before implementation | — | Business Owner and Accountant decision. |
| Exchange rate updates | UBD-08 | Medium. Decides how current KHR prices are. | RULE-CUR-005 | Required before implementation | UBD-07 | Business Owner and Accountant decision. |
| Currency rounding | UBD-09 | High. Affects every KHR amount shown and charged. | RULE-CUR-009, RULE-LOC-009 | Required before implementation | UBD-10 | Accountant recommendation, tested against the cash denominations in use. |
| Refund currency | UBD-21 | High. Affects the amount a customer gets back. | 8 rules, in: CUR, CAN, RET, REF | Required before implementation | UBD-10, UBD-11 | Decide with the refund policy. |
| Delivery providers | UBD-12 | High. Decides who delivers and who records delivery and cash. | 7 rules, in: DLV, NOT | Required before implementation | — | Business Owner decision after reviewing current delivery practice. |
| Delivery service areas | UBD-13 | Medium. Decides which orders can be accepted. | RULE-CHK-004, RULE-DLV-002, RULE-LOC-010 | Required before implementation | UBD-12 | Business Owner decision. |
| Delivery pricing | UBD-14 | Medium. A component of every delivery order's total. | RULE-PRI-011, RULE-PRI-012, RULE-CHK-010, RULE-REF-012 | Required before implementation | UBD-12, UBD-13 | Business Owner decision. |
| Guest order verification | UBD-16 | High. Balances guest convenience against privacy. | RULE-GST-004, RULE-GST-005, RULE-GST-006, RULE-GST-008, RULE-GST-010 | Required before implementation | UBD-25 | Business Owner decision, tested with customers. |
| Pickup verification | UBD-17 | High. Decides who may collect and what staff check. | RULE-PUP-006, RULE-PUP-007 | Required before implementation | UBD-47 | Business Owner and Order Manager decision. |
| Pickup expiration | UBD-18 | Medium. Decides how long stock is held for uncollected orders. | RULE-RSV-013, RULE-RSV-014, RULE-PUP-010 | Required before commercial launch | UBD-32, UBD-33 | Business Owner decision. |
| Failed delivery procedures | UBD-19 | Medium. Decides what happens to goods, cash, and the order. | 10 rules, in: RSV, PAY, DLV, CAN, FIN | Required before commercial launch | UBD-12 | Business Owner and Order Manager decision. |
| Cancellation eligibility | UBD-40 | High. Decides most rows of the cancellation table. | RULE-GST-008, RULE-CAN-001, RULE-CAN-002, RULE-CAN-003, RULE-CAN-007 | Required before implementation | — | Business Owner decision; publish the policy. |
| Return eligibility | UBD-20 | High. Decides what staff tell customers. | 6 rules, in: INV, CAN, RET | Required before commercial launch | UBD-29 | Business Owner decision, with legal advice. |
| Refund policies | UBD-21, UBD-44 | High. Decides method, timing, and who approves. | 12 rules, in: CUR, CAN, RET, REF | Required before implementation | UBD-11 | Business Owner decision, with the Accountant. |
| Tax and invoicing requirements | UBD-22, UBD-23 | High. Launch-critical. Affects prices, totals, and records. | RULE-PRI-011, RULE-PRI-013, RULE-CHK-009, RULE-FIN-009 | Launch-critical; Required before implementation | UBD-29 | Tax advice obtained by the business. |
| Legal and regulatory obligations | UBD-29 | High. Launch-critical. Affects privacy, retention, and consumer terms. | 11 rules, in: CUS, GST, CHK, ORD, AUD, NOT, DAT | Launch-critical | — | Legal advice obtained by the business. |
| Staff responsibilities | UBD-27, UBD-43, UBD-47 | High. Decides who holds each role and which controls are possible. | 20 rules, in: PRI, CUR, RET, REF, AUT, AUD, INV, PAY, PUP | Required before commercial launch; Required before implementation | UBD-30 | Business Owner interview. |
| Approval authority | UBD-30, UBD-44, UBD-45 | High. Launch-critical. Decides who approves documents, refunds, and adjustments. | 7 rules, in: CAN, REF, INV | Launch-critical; Required before implementation | — | Confirm the decision model proposed in BA-003. |
| Financial reconciliation | UBD-46, UBD-59 | High. Decides who reconciles, how often, and in which currency. | 6 rules, in: AUT, FIN, CUR | Required before commercial launch; Required before implementation | UBD-10 | Accountant interview. |
| Notification channels | UBD-25 | High. Decides which contact details are required and how failures are handled. | 17 rules, in: CUS, GST, CHK, PUP, CAN, REF, LOC, NOT | Required before implementation | — | Business Owner decision, informed by how customers contact the business today. |
| Bilingual content ownership | UBD-50 | High. Nothing can be published without it. | RULE-CAT-007, RULE-LOC-003, RULE-LOC-005, RULE-LOC-012 | Required before commercial launch | UBD-41 | Business Owner to name an owner. |
| Administration Dashboard language | UBD-24 | Medium. Affects every staff user. | RULE-LOC-011 | Required before implementation | UBD-27 | Ask staff. |
| Accessibility targets | UBD-51 | Medium. Affects design and may be a legal matter. | None directly | Required before implementation | UBD-29 | Business Owner decision when non-functional requirements are written. |
| Customer research | UBD-53 | Medium. Decides whether design rests on evidence or assumption. | None directly | Required before implementation | — | Business Owner decision on scope and budget. |
| Default storefront language | UBD-54 | Low. A first-visit choice. | RULE-CUR-014, RULE-CUR-018, RULE-CART-009, RULE-LOC-008, RULE-LOC-009 | Required before implementation | UBD-53 | Business Owner decision. |
| Currency presentation | UBD-54, UBD-09 | Medium. Affects how every price is read. | 6 rules, in: CUR, CART, LOC | Required before implementation | UBD-10 | Business Owner decision, tested with customers. |
| Payment exceptions | UBD-57 | High. Decides what happens to money received outside the normal course. | RULE-RSV-015, RULE-PAY-007, RULE-PAY-018 | Required before implementation | UBD-11, UBD-15 | Accountant recommendation after provider selection. |
| Order modification and partial fulfillment | UBD-56 | Medium. Decides whether a placed order can change. | RULE-RSV-004, RULE-RSV-017, RULE-ORD-003, RULE-ORD-011, RULE-ORD-016 | Required before implementation | UBD-40 | Business Owner and Order Manager decision. |
| Cart persistence and guest order linking | UBD-58 | Low. Affects convenience, not correctness. | RULE-GST-010, RULE-CART-010, RULE-CART-011, RULE-CHK-013 | Required before implementation | UBD-16, UBD-53 | Decide after customer research. |
| Product information and categories | UBD-41, UBD-31, UBD-06 | High. Decides what can be published and how items are identified. | 11 rules, in: CAT, LOC, SKU, CART | Required before commercial launch; Required before implementation | UBD-50 | Business Owner and Administrator decision. |
| Promotion policy | UBD-60 | Low for Release 1. Needed before Release 2. | RULE-PRM-002, RULE-PRM-003, RULE-PRM-004, RULE-PRM-005, RULE-PRM-006 | Deferrable | — | Defer to Release 2 planning. |

### 38.3 Decisions Raised in This Document

These continue the existing numbering and use the classification of BA-002. They are **not yet in BA-002**; adding them is recommended at its next revision. Each was added only because rules in this document cannot be finalized without it and no existing decision covers it.

| ID | Decision | Classification | Why existing decisions do not cover it |
|---|---|---|---|
| UBD-55 | The event at which stock is deducted from sellable stock: order placement, confirmation, or handover. | Required before implementation | BR-INV-004 says stock is held "until the order is fulfilled" and no document says when the stock record falls. UBD-15 concerns only how long a reservation lasts. |
| UBD-56 | Whether a placed order may be modified, whether an order may be fulfilled in part, and whether an order to be paid in cash needs a check by staff before it is confirmed. | Required before implementation | UBD-40 concerns cancellation only. No document addresses changing or partly fulfilling an order. |
| UBD-57 | How payments outside the normal course are resolved: a payment verified after its order expired, an overpayment, an underpayment, and a reversal by the provider. | Required before implementation | UBD-15 sets the expiry period, not what happens to money that arrives afterwards. UBD-21 concerns refunds the business chooses to make. |
| UBD-58 | Whether a cart is kept between visits and for how long, what happens to a guest's cart on sign-in, and whether a guest order may be attached to an account. | Required before implementation | BA-004 RG-03 and RG-04 raised these as gaps without a decision identifier. |
| UBD-59 | The currency in which the business reports and keeps its accounts, and the point at which a sale is recognized as revenue. | Required before implementation | UBD-10 concerns settlement currency. UBD-22 and UBD-23 concern tax and invoices. Neither covers reporting currency or recognition. |
| UBD-60 | The promotion policy: kinds of discount, coupon codes, limits, combinations, and the effect of cancellation and refund. | Deferrable | Promotions are a Release 2 requirement (BR-SAL-012) with no policy and no decision identifier. |

### 38.4 Rules Waiting on Each Decision

The table lists every decision that at least one rule cites, most-cited first. "Pending" counts the rules that cannot be finalized at all until the decision is made.

| Decision | Subject | Required stage | Rules citing it | Of which Pending | Domains |
|---|---|---|---|---|---|
| UBD-25 | Notification channels and providers | Required before implementation | 17 | 3 | CUS, GST, CHK, PUP, CAN, REF, LOC, NOT |
| UBD-27 | Staff responsibilities | Required before commercial launch | 14 | 1 | PRI, CUR, RET, REF, AUT, AUD |
| UBD-29 | Legal and regulatory obligations, including consumer protection, personal data, and record retention | Launch-critical | 11 | 5 | CUS, GST, CHK, ORD, AUD, NOT, DAT |
| UBD-19 | Failed delivery procedures, including refused cash-on-delivery orders and the handover of collected cash | Required before commercial launch | 10 | 3 | RSV, PAY, DLV, CAN, FIN |
| UBD-11 | Payment gateway selection | Launch-critical | 9 | 5 | CUR, PAY, REF, FIN |
| UBD-15 | Inventory reservation expiration | Required before implementation | 8 | 3 | RSV, PAY |
| UBD-21 | Refund policies | Required before implementation | 8 | 4 | CUR, CAN, RET, REF |
| UBD-12 | Delivery provider selection | Required before implementation | 7 | 2 | DLV, NOT |
| UBD-20 | Return eligibility | Required before commercial launch | 6 | 1 | INV, CAN, RET |
| UBD-01 | Existing retail inventory synchronization | Launch-critical | 5 | 1 | CAT, INV |
| UBD-10 | Payment settlement currencies and the currencies the payment gateway accepts | Required before implementation | 5 | 3 | CUR, PAY, FIN |
| UBD-16 | Guest order verification | Required before implementation | 5 | 2 | GST |
| UBD-40 | Cancellation policy | Required before implementation | 5 | 2 | GST, CAN |
| UBD-47 | What Store Staff are responsible for | Required before implementation | 5 | 2 | INV, PAY, PUP |
| UBD-54 | The default storefront language for a first-time visitor, and whether prices are shown in both currencies together or one at a time | Required before implementation | 5 | 1 | CUR, CART, LOC |
| UBD-56 | Whether a placed order may be modified, whether an order may be fulfilled in part, and whether an order to be paid in cash needs a check by staff before it is confirmed | Required before implementation | 5 | 2 | RSV, ORD |
| UBD-60 | The promotion policy | Deferrable | 5 | 1 | PRM |
| UBD-06 | Existing SKU standards | Required before implementation | 4 | 0 | SKU |
| UBD-14 | Delivery pricing | Required before implementation | 4 | 2 | PRI, CHK, REF |
| UBD-22 | Tax requirements | Launch-critical | 4 | 2 | PRI, CHK, FIN |
| UBD-31 | Specific product categories and their structure | Required before implementation | 4 | 1 | CAT, SKU, CART |
| UBD-41 | Minimum product information required before a product may be published | Required before commercial launch | 4 | 1 | CAT, LOC |
| UBD-43 | The actual organizational structure of the business, and the number of staff | Required before implementation | 4 | 1 | AUT |
| UBD-44 | Who has authority to approve refunds, and whether that authority is delegated | Required before implementation | 4 | 1 | CAN, REF |
| UBD-46 | Who carries out financial reconciliation, whether the Accountant is an employee or an outside adviser, and how often reconciliation is done | Required before commercial launch | 4 | 1 | AUT, FIN |
| UBD-50 | Who owns the storefront customer experience and the catalog content, including writing and translating product information in Khmer and English | Required before commercial launch | 4 | 1 | CAT, LOC |
| UBD-58 | Whether a cart is kept between visits and for how long, what happens to a guest's cart on sign-in, and whether a guest order may be attached to an account | Required before implementation | 4 | 3 | GST, CART, CHK |
| UBD-13 | Delivery service areas | Required before implementation | 3 | 2 | CHK, DLV, LOC |
| UBD-18 | Uncollected pickup orders | Required before commercial launch | 3 | 2 | RSV, PUP |
| UBD-32 | Physical store locations and pickup locations, and how goods reach a pickup location that is not the inventory location | Required before implementation | 3 | 1 | INV, CHK, PUP |
| UBD-33 | Business operating hours | Required before commercial launch | 3 | 2 | DLV, PUP |
| UBD-45 | Who has authority to approve or review inventory adjustments | Required before implementation | 3 | 1 | INV |
| UBD-55 | The event at which stock is deducted from sellable stock | Required before implementation | 3 | 0 | RSV, CAN |
| UBD-57 | How payments outside the normal course are resolved | Required before implementation | 3 | 3 | RSV, PAY |
| UBD-05 | Opening inventory quantities | Required before commercial launch | 2 | 0 | INV |
| UBD-09 | Currency rounding, including how KHR amounts are rounded and presented | Required before implementation | 2 | 1 | CUR, LOC |
| UBD-17 | Pickup verification | Required before implementation | 2 | 1 | PUP |
| UBD-59 | The currency in which the business reports and keeps its accounts, and the point at which a sale is recognized as revenue | Required before implementation | 2 | 1 | CUR, FIN |
| UBD-03 | Product data import requirements | Required before implementation | 1 | 0 | DAT |
| UBD-04 | Historical data migration | Required before implementation | 1 | 1 | DAT |
| UBD-07 | Exchange rate source | Required before implementation | 1 | 1 | CUR |
| UBD-08 | Exchange rate update frequency | Required before implementation | 1 | 1 | CUR |
| UBD-23 | Invoice requirements | Required before implementation | 1 | 1 | FIN |
| UBD-24 | Administration Dashboard languages | Required before implementation | 1 | 1 | LOC |
| UBD-39 | Advanced procurement policies | Deferrable | 1 | 0 | SUP |
| UBD-42 | Whether purchase cost is recorded from launch or from Release 2 | Deferrable | 1 | 1 | SUP |
| UBD-52 | Which devices staff will use for the Administration Dashboard, including at the store counter and where stock is kept, and whether devices are shared | Required before implementation | 1 | 0 | AUT |

### 38.5 Launch-Critical Decisions

BA-002 classifies five decisions as launch-critical. That classification is preserved.

| ID | Decision | Rules that cite it |
|---|---|---|
| UBD-01 | Existing retail inventory synchronization | RULE-CAT-011, RULE-INV-002, RULE-INV-006, RULE-INV-019, RULE-INV-021 |
| UBD-11 | Payment gateway selection | RULE-CUR-012, RULE-CUR-016, RULE-PAY-001, RULE-PAY-002, RULE-PAY-018, RULE-PAY-019, RULE-REF-007, RULE-REF-008, RULE-FIN-006 |
| UBD-22 | Tax requirements | RULE-PRI-011, RULE-PRI-013, RULE-CHK-009, RULE-FIN-009 |
| UBD-29 | Legal and regulatory obligations, including consumer protection, personal data, and record retention | RULE-CUS-009, RULE-CUS-010, RULE-GST-009, RULE-CHK-012, RULE-ORD-013, RULE-AUD-006, RULE-AUD-008, RULE-NOT-009, RULE-DAT-003, RULE-DAT-004, RULE-DAT-007 |
| UBD-30 | Decision-maker and approver for business documents and release decisions | None directly. It governs who approves every rule. |

UBD-30 is cited by no rule because it concerns who approves the rules, not what they say. It is nonetheless the first decision needed ([Section 40.9](#409-recommended-business-decision-checkpoint)).

### 38.6 Decisions Not Cited by Any Rule

These decisions remain open. They affect the project, its scope, or its organization, and no business rule depends on them directly.

| Decision | Subject | Required stage |
|---|---|---|
| UBD-30 | Decision-maker and approver for business documents and release decisions | Launch-critical |
| UBD-02 | Existing inventory and sales systems | Required before implementation |
| UBD-34 | Expected customer and order volume | Required before implementation |
| UBD-35 | Operational budget | Required before implementation |
| UBD-26 | Customer support channels | Required before commercial launch |
| UBD-28 | Commercial launch readiness | Required before commercial launch |
| UBD-36 | Commercial launch date | Required before commercial launch |
| UBD-37 | Official business name and platform name | Required before commercial launch |
| UBD-38 | Release placement of wishlist and of ratings and reviews | Deferrable |
| UBD-48 | Who is responsible for technical maintenance and support of the platform after launch | Required before commercial launch |
| UBD-49 | How stakeholders prefer to be consulted | Deferrable |
| UBD-51 | The accessibility target for the Customer Storefront and the Administration Dashboard | Required before implementation |
| UBD-53 | Whether customer research will be carried out before design, by whom, and to what extent | Required before implementation |

---

## 39. Requirements Traceability Matrix

### 39.1 Objective, Requirement, Rule, Scenario, Acceptance Criterion

The chain is: **Business Objective → Business Requirement → Business Rule → Validation Scenario → Business Acceptance Criterion.** Objectives and acceptance criteria are those recorded for each requirement in the BA-002 traceability matrix. A dash under "Validation scenarios" means the rules are covered by the acceptance criterion alone.

| Objective | Business requirement | Business rules | Validation scenarios | Acceptance criteria |
|---|---|---|---|---|
| OBJ-01 | BR-CAT-001 Centralized Product Information | RULE-CAT-001 | — | BAC-01 |
| OBJ-01 | BR-CAT-002 Multiple Product Categories | RULE-CAT-002 | — | BAC-01 |
| OBJ-01, OBJ-03 | BR-CAT-003 Product Variants | RULE-SKU-003, RULE-SKU-004, RULE-SKU-005, RULE-SKU-006, RULE-SKU-007, RULE-SKU-008, RULE-CART-003 | — | BAC-01 |
| OBJ-03 | BR-CAT-004 Unique Product Identification | RULE-SKU-001, RULE-SKU-002, RULE-SKU-003, RULE-SKU-005, RULE-SKU-009, RULE-SKU-010, RULE-DAT-001 | — | BAC-29 |
| OBJ-01, OBJ-03 | BR-CAT-005 Product Availability | RULE-CAT-004, RULE-CAT-011, RULE-CAT-012, RULE-SKU-008, RULE-CART-002, RULE-CART-006 | — | BAC-01 |
| OBJ-01 | BR-CAT-006 Product Images | RULE-CAT-005, RULE-CAT-006 | — | BAC-29 |
| OBJ-01, OBJ-06 | BR-CAT-007 Product Visibility and Publication | RULE-CAT-003, RULE-CAT-004, RULE-CAT-005, RULE-CAT-008, RULE-CART-002 | — | BAC-01 |
| OBJ-02 | BR-CAT-008 Bilingual Product Information | RULE-CAT-007, RULE-LOC-004, RULE-LOC-012 | VS-073 | BAC-02 |
| OBJ-01 | BR-CAT-009 Product Search and Filtering | None — see Section 39.2 | — | BAC-01 |
| OBJ-08 | BR-CAT-010 AI-Powered Product Recommendations | None — see Section 39.2 | — | — |
| OBJ-03 | BR-INV-001 Single Inventory Location | RULE-INV-001 | — | BAC-08 |
| OBJ-03 | BR-INV-002 Accurate Stock Quantities | RULE-SKU-003, RULE-SKU-006, RULE-INV-004, RULE-INV-006, RULE-RSV-012, RULE-SUP-003, RULE-SUP-006 | VS-007, VS-012, VS-013 | BAC-22 |
| OBJ-03 | BR-INV-003 Available and Reserved Inventory | RULE-INV-003, RULE-INV-005, RULE-INV-016 | VS-001, VS-005 | BAC-08 |
| OBJ-03 | BR-INV-004 Inventory Reservations | RULE-SKU-011, RULE-RSV-001, RULE-RSV-002, RULE-RSV-006, RULE-RSV-008, RULE-RSV-009, RULE-RSV-010, RULE-RSV-011, RULE-RSV-013, RULE-CART-007, RULE-CHK-014, RULE-PAY-013, RULE-CAN-010 | VS-011, VS-012, VS-013, VS-014, VS-015, VS-042, VS-055 | BAC-09 |
| OBJ-03 | BR-INV-005 Prevention of Overselling | RULE-CAT-004, RULE-INV-002, RULE-INV-004, RULE-INV-005, RULE-INV-016, RULE-RSV-004, RULE-RSV-005, RULE-RSV-015, RULE-CART-006 | VS-002, VS-003, VS-005, VS-010, VS-016 | BAC-08 |
| OBJ-03, OBJ-06 | BR-INV-006 Stock Movement History | RULE-CAT-009, RULE-INV-007, RULE-INV-008, RULE-INV-009, RULE-INV-010, RULE-RSV-012, RULE-SUP-005, RULE-SUP-006, RULE-AUD-003, RULE-DAT-002 | VS-004, VS-007, VS-009, VS-012, VS-013, VS-026 | BAC-21 |
| OBJ-03 | BR-INV-007 Goods Receiving | RULE-INV-011, RULE-SUP-002, RULE-SUP-003 | VS-006 | BAC-20 |
| OBJ-03, OBJ-06 | BR-INV-008 Inventory Adjustments | RULE-INV-015 | VS-004, VS-064 | BAC-21 |
| OBJ-03 | BR-INV-009 Damaged Inventory | RULE-INV-006, RULE-INV-011, RULE-INV-012, RULE-RET-006 | VS-006 | BAC-21 |
| OBJ-03 | BR-INV-010 Returned Inventory | RULE-INV-006, RULE-INV-013 | VS-008 | BAC-21 |
| OBJ-03, OBJ-07 | BR-INV-011 Low-Stock Monitoring | RULE-INV-020 | — | BAC-27 |
| OBJ-03 | BR-INV-012 Inventory Reconciliation | RULE-INV-019 | — | BAC-22 |
| OBJ-06 | BR-INV-013 Accountability for Inventory Changes | RULE-INV-018, RULE-AUT-002, RULE-AUD-009 | — | BAC-21 |
| OBJ-03 | BR-INV-014 Physical Retail Stock Alignment | RULE-INV-021 | — | BAC-30 |
| OBJ-08 | BR-INV-015 Multiple Inventory Locations | None — see Section 39.2 | — | — |
| OBJ-01, OBJ-02 | BR-CUS-001 Registered Customer Accounts | RULE-CUS-001, RULE-CUS-002, RULE-CUS-003, RULE-CUS-004, RULE-CUS-005 | — | BAC-05 |
| OBJ-02 | BR-CUS-002 Guest Customer Purchasing | RULE-GST-001, RULE-GST-003, RULE-GST-008 | — | BAC-04 |
| OBJ-05 | BR-CUS-003 Customer Contact Information | RULE-CUS-002, RULE-CUS-003, RULE-GST-007, RULE-CHK-002, RULE-ORD-006 | — | BAC-04 |
| OBJ-01 | BR-CUS-004 Customer Order History | RULE-CUS-008, RULE-GST-010 | — | BAC-05 |
| OBJ-06 | BR-CUS-005 Customer Privacy | RULE-CUS-006, RULE-CUS-009, RULE-CUS-010, RULE-GST-002, RULE-GST-009, RULE-CHK-012, RULE-NOT-009, RULE-NOT-012, RULE-DAT-003 | VS-017 | BAC-32 |
| OBJ-05 | BR-CUS-006 Address Management | RULE-CUS-006, RULE-CHK-003 | VS-022 | BAC-05 |
| OBJ-05 | BR-CUS-007 Customer Communication | RULE-GST-007, RULE-LOC-006, RULE-NOT-010 | VS-074 | BAC-25 |
| OBJ-02, OBJ-06 | BR-CUS-008 Secure Guest Order Lookup | RULE-GST-004, RULE-GST-005, RULE-GST-006, RULE-GST-010 | — | BAC-06 |
| OBJ-05 | BR-CUS-009 Customer Support | RULE-GST-008 | — | BAC-28 |
| OBJ-01 | BR-CUS-010 Customer Profile Management | RULE-CUS-007, RULE-DAT-004 | — | BAC-05 |
| OBJ-01 | BR-CUS-011 Wishlist | None — see Section 39.2 | — | — |
| OBJ-01 | BR-CUS-012 Product Ratings and Reviews | None — see Section 39.2 | — | — |
| OBJ-08 | BR-CUS-013 Customer Loyalty Programme | None — see Section 39.2 | — | — |
| OBJ-01 | BR-SAL-001 Online Product Purchasing | None — see Section 39.2 | — | BAC-07 |
| OBJ-01 | BR-SAL-002 Shopping Cart | RULE-PRI-006, RULE-CART-001, RULE-CART-004, RULE-CART-005, RULE-CART-010, RULE-CART-011 | — | BAC-07 |
| OBJ-02 | BR-SAL-003 Guest Checkout | RULE-GST-002, RULE-CHK-001 | VS-017 | BAC-04 |
| OBJ-02 | BR-SAL-004 Registered Checkout | RULE-CHK-001 | VS-017 | BAC-05 |
| OBJ-04 | BR-SAL-005 Accurate Pricing | RULE-PRI-002, RULE-PRI-006, RULE-PRI-007, RULE-CART-007, RULE-CART-008, RULE-PRM-001 | VS-014, VS-030, VS-031 | BAC-07 |
| OBJ-03 | BR-SAL-006 Stock Availability Validation | RULE-RSV-003, RULE-CART-008, RULE-CHK-008 | VS-002 | BAC-08 |
| OBJ-01 | BR-SAL-007 Order Confirmation | RULE-ORD-001, RULE-DAT-001 | VS-024 | BAC-07 |
| OBJ-04 | BR-SAL-008 Transparent Order Totals | RULE-PRI-008, RULE-PRI-009, RULE-PRI-010, RULE-PRI-011, RULE-PRI-012, RULE-PRI-013, RULE-CUR-011, RULE-CUR-014, RULE-CHK-009, RULE-CHK-010, RULE-FIN-009 | VS-023, VS-029, VS-030 | BAC-07 |
| OBJ-02 | BR-SAL-009 Delivery and Pickup Selection | RULE-CHK-004, RULE-CHK-006 | VS-022 | BAC-10 |
| OBJ-02, OBJ-04 | BR-SAL-010 Payment Method Selection | RULE-CHK-007 | VS-018, VS-019 | BAC-11 |
| OBJ-04 | BR-SAL-011 Protection Against Duplicate Orders | RULE-CHK-011, RULE-PAY-011 | VS-020 | BAC-12 |
| OBJ-01 | BR-SAL-012 Promotions and Discounts | RULE-PRM-001, RULE-PRM-002, RULE-PRM-003, RULE-PRM-004, RULE-PRM-005, RULE-PRM-006 | — | — |
| OBJ-01, OBJ-04 | BR-ORD-001 Order Creation | RULE-PRI-007, RULE-PRI-008, RULE-RSV-003, RULE-RSV-004, RULE-CHK-008, RULE-CHK-013, RULE-CHK-014, RULE-CHK-015, RULE-ORD-002, RULE-NOT-007 | VS-002, VS-003, VS-021, VS-024, VS-030, VS-072 | BAC-13 |
| OBJ-05 | BR-ORD-002 Order Identification | RULE-ORD-001 | VS-024 | BAC-13 |
| OBJ-05 | BR-ORD-003 Order Lifecycle Management | RULE-ORD-003, RULE-ORD-008, RULE-ORD-010, RULE-ORD-014, RULE-CAN-006 | VS-028, VS-038, VS-046 | BAC-13 |
| OBJ-05 | BR-ORD-004 Order Status Tracking | RULE-ORD-009 | VS-027 | BAC-13 |
| OBJ-05 | BR-ORD-005 Order Cancellation | RULE-RSV-007, RULE-ORD-011, RULE-CAN-001, RULE-CAN-002, RULE-CAN-003, RULE-CAN-004, RULE-CAN-005, RULE-CAN-007, RULE-CAN-008, RULE-CAN-010 | VS-011, VS-044, VS-045, VS-047 | BAC-18 |
| OBJ-04 | BR-ORD-006 Order History | RULE-CAT-009, RULE-CAT-010, RULE-CUS-009, RULE-GST-003, RULE-ORD-013, RULE-ORD-014, RULE-RET-004, RULE-DAT-002, RULE-DAT-003, RULE-DAT-007 | VS-026, VS-028 | BAC-14 |
| OBJ-04 | BR-ORD-007 Order Information Preservation | RULE-CAT-008, RULE-CAT-009, RULE-SKU-010, RULE-SKU-012, RULE-PRI-005, RULE-PRI-014, RULE-CUR-007, RULE-CUR-011, RULE-CUR-013, RULE-CUS-007, RULE-ORD-004, RULE-ORD-005, RULE-ORD-006, RULE-ORD-007, RULE-ORD-011, RULE-PRM-004 | VS-025, VS-026, VS-034 | BAC-14 |
| OBJ-05 | BR-ORD-008 Order Fulfillment | RULE-SKU-011, RULE-RSV-017, RULE-ORD-016 | — | BAC-15 |
| OBJ-05 | BR-ORD-009 Order Completion | RULE-PRI-015, RULE-ORD-012, RULE-PAY-006, RULE-PAY-015, RULE-DLV-009, RULE-CAN-006, RULE-RET-004 | VS-027, VS-041, VS-043, VS-046, VS-050, VS-054, VS-071 | BAC-16 |
| OBJ-05 | BR-ORD-010 Order Exception Handling | RULE-ORD-015 | — | BAC-17 |
| OBJ-02, OBJ-04 | BR-PAY-001 Online Payment | RULE-CUR-012, RULE-PAY-001, RULE-PAY-019 | — | BAC-11 |
| OBJ-02 | BR-PAY-002 Cash on Delivery | RULE-RSV-013, RULE-ORD-003, RULE-PAY-001, RULE-PAY-014, RULE-DLV-009 | VS-038, VS-043 | BAC-11 |
| OBJ-02 | BR-PAY-003 Pay at Pickup | RULE-RSV-013, RULE-ORD-003, RULE-PAY-001, RULE-PAY-015 | VS-038, VS-054 | BAC-11 |
| OBJ-04 | BR-PAY-004 Payment Verification | RULE-RSV-015, RULE-ORD-003, RULE-PAY-002, RULE-PAY-003, RULE-PAY-006, RULE-PAY-007, RULE-PAY-010, RULE-PAY-012, RULE-PAY-017, RULE-PUP-008, RULE-NOT-007 | VS-016, VS-038, VS-039, VS-041, VS-042, VS-048, VS-072 | BAC-12 |
| OBJ-04 | BR-PAY-005 Payment Transaction Tracking | RULE-PAY-004, RULE-PAY-005, RULE-PAY-009, RULE-PAY-018, RULE-FIN-002, RULE-DAT-001 | VS-040, VS-068, VS-070 | BAC-26 |
| OBJ-04 | BR-PAY-006 Payment Status Management | RULE-ORD-009, RULE-FIN-005 | VS-027 | BAC-13 |
| OBJ-04 | BR-PAY-007 Duplicate Payment Prevention | RULE-CHK-011, RULE-PAY-008, RULE-PAY-009 | VS-020, VS-040 | BAC-12 |
| OBJ-04 | BR-PAY-008 Refund Management | RULE-PAY-019, RULE-REF-007, RULE-REF-011 | — | BAC-19 |
| OBJ-03, OBJ-04 | BR-PAY-009 Failed Payment Handling | RULE-RSV-009, RULE-RSV-010, RULE-PAY-010, RULE-PAY-011, RULE-PAY-013, RULE-NOT-003 | VS-015, VS-042 | BAC-12 |
| OBJ-04 | BR-PAY-010 Payment Reconciliation | RULE-CUR-016, RULE-AUT-009, RULE-FIN-001, RULE-FIN-004, RULE-FIN-006, RULE-FIN-008 | VS-068, VS-069 | BAC-26 |
| OBJ-04, OBJ-06 | BR-PAY-011 Financial Transaction Traceability | RULE-PRI-015, RULE-PAY-005, RULE-PAY-007, RULE-PAY-018, RULE-PAY-020, RULE-FIN-002, RULE-FIN-004, RULE-FIN-005, RULE-FIN-010, RULE-DAT-002, RULE-DAT-008 | VS-041, VS-068, VS-069, VS-070, VS-071 | BAC-26 |
| OBJ-04, OBJ-06 | BR-PAY-012 Offline Payment Collection Recording | RULE-PAY-014, RULE-PAY-016, RULE-DLV-010, RULE-DLV-014, RULE-FIN-003 | VS-043, VS-069 | BAC-26 |
| OBJ-04 | BR-CUR-001 USD Base Pricing | RULE-SKU-007, RULE-PRI-001, RULE-PRI-003, RULE-CUR-018 | — | BAC-03 |
| OBJ-02, OBJ-04 | BR-CUR-002 KHR Converted Pricing | RULE-CUR-002, RULE-CUR-006 | VS-033, VS-035 | BAC-03 |
| OBJ-04, OBJ-06 | BR-CUR-003 Controlled Exchange Rate Management | RULE-CUR-004, RULE-CUR-005 | VS-036 | BAC-03 |
| OBJ-04 | BR-CUR-004 Consistent Currency Conversion | RULE-CUR-003, RULE-CUR-008 | — | BAC-03 |
| OBJ-02 | BR-CUR-005 Transparent Customer-Facing Pricing | RULE-CUR-012, RULE-CUR-014, RULE-CUR-018, RULE-CART-009 | VS-023 | BAC-03 |
| OBJ-04 | BR-CUR-006 Preservation of Applied Exchange Rates | RULE-CUR-007, RULE-CUR-013, RULE-CUR-015 | VS-034 | BAC-14 |
| OBJ-04 | BR-CUR-007 Explicit Transaction Currency | RULE-CUR-001, RULE-CUR-010, RULE-CUR-016, RULE-CUR-017, RULE-CART-009, RULE-PAY-006 | VS-033, VS-037, VS-041 | BAC-26 |
| OBJ-04 | BR-CUR-008 Accurate Financial Calculations | RULE-PRI-003, RULE-PRI-009, RULE-PRI-010, RULE-PRI-011, RULE-PRI-016, RULE-CUR-006, RULE-PRM-003, RULE-DAT-008 | VS-029, VS-035, VS-071 | BAC-07 |
| OBJ-04 | BR-CUR-009 Consistent Currency Rounding | RULE-CUR-009 | — | BAC-03 |
| OBJ-02, OBJ-05 | BR-FUL-001 Home Delivery | RULE-PRI-012, RULE-CHK-003, RULE-CHK-004, RULE-DLV-001, RULE-DLV-002, RULE-DLV-015 | VS-022 | BAC-15 |
| OBJ-02, OBJ-05 | BR-FUL-002 In-Store Pickup | RULE-CHK-005, RULE-PUP-001, RULE-PUP-002 | — | BAC-16 |
| OBJ-05 | BR-FUL-003 Delivery Preparation | RULE-DLV-003, RULE-DLV-006 | VS-048, VS-049 | BAC-15 |
| OBJ-05 | BR-FUL-004 Packaging | RULE-DLV-004 | — | BAC-15 |
| OBJ-05 | BR-FUL-005 Delivery Assignment | RULE-DLV-005, RULE-DLV-006, RULE-DLV-014 | VS-048, VS-049 | BAC-15 |
| OBJ-05 | BR-FUL-006 Delivery Status Tracking | RULE-DLV-007 | — | BAC-15 |
| OBJ-05 | BR-FUL-007 Delivery Confirmation | RULE-RSV-011, RULE-DLV-008 | VS-012, VS-050, VS-055 | BAC-15 |
| OBJ-05 | BR-FUL-008 Pickup Preparation | RULE-PUP-003, RULE-PUP-004 | VS-052 | BAC-16 |
| OBJ-05 | BR-FUL-009 Ready-for-Pickup Notification | RULE-PUP-004, RULE-PUP-005, RULE-PUP-012 | VS-052 | BAC-16 |
| OBJ-05, OBJ-06 | BR-FUL-010 Customer Pickup Verification | RULE-PUP-006, RULE-PUP-007, RULE-PUP-011 | VS-053 | BAC-16 |
| OBJ-05 | BR-FUL-011 Pickup Completion | RULE-RSV-011, RULE-PUP-009, RULE-PUP-011 | VS-012, VS-054, VS-055 | BAC-16 |
| OBJ-05 | BR-FUL-012 Failed Delivery Handling | RULE-RSV-016, RULE-DLV-011, RULE-DLV-012, RULE-DLV-013, RULE-CAN-007 | VS-051 | BAC-17 |
| OBJ-03, OBJ-05 | BR-FUL-013 Uncollected Pickup Order Handling | RULE-RSV-014, RULE-PUP-010 | VS-056 | BAC-17 |
| OBJ-05, OBJ-08 | BR-FUL-014 Third-Party Delivery Provider Integration | None — see Section 39.2 | — | — |
| OBJ-05 | BR-RET-001 Return Request Management | RULE-RET-001 | — | — |
| OBJ-05 | BR-RET-002 Return Eligibility Assessment | RULE-CHK-012, RULE-RET-002, RULE-RET-003 | — | BAC-33 |
| OBJ-04, OBJ-06 | BR-RET-003 Refund Approval | RULE-CAN-005, RULE-RET-007, RULE-REF-001, RULE-AUD-004 | VS-045, VS-057, VS-058 | BAC-19 |
| OBJ-04 | BR-RET-004 Refund Processing | RULE-CUR-015, RULE-REF-004, RULE-REF-005, RULE-REF-006, RULE-REF-008, RULE-REF-009, RULE-REF-011, RULE-REF-012 | VS-057, VS-059, VS-060, VS-061, VS-062, VS-063 | BAC-19 |
| OBJ-03 | BR-RET-005 Product Condition Assessment | RULE-RET-005 | — | — |
| OBJ-03 | BR-RET-006 Inventory Adjustment for Returns | RULE-INV-014, RULE-RET-004, RULE-RET-006 | VS-008 | BAC-21 |
| OBJ-04, OBJ-07 | BR-RET-007 Return and Refund History | RULE-RET-003, RULE-RET-008, RULE-REF-014 | — | BAC-19 |
| OBJ-04 | BR-RET-008 Prevention of Duplicate Refunds | RULE-REF-005, RULE-REF-010, RULE-PRM-006 | VS-059, VS-060, VS-061 | BAC-19 |
| OBJ-07 | BR-SUP-001 Supplier Information Management | RULE-SUP-007 | — | — |
| OBJ-03 | BR-SUP-002 Basic Goods Receiving Without Purchase Orders | RULE-SUP-001 | — | BAC-20 |
| OBJ-03, OBJ-06 | BR-SUP-003 Purchasing Traceability | RULE-SUP-002, RULE-SUP-004 | — | BAC-20 |
| OBJ-07 | BR-SUP-004 Supplier Product Relationships | RULE-SUP-008 | — | — |
| OBJ-04, OBJ-07 | BR-SUP-005 Purchase Cost Records | RULE-SUP-009 | — | — |
| OBJ-07 | BR-SUP-006 Procurement History | None — see Section 39.2 | — | — |
| OBJ-03, OBJ-07 | BR-SUP-007 Purchase Order Management | RULE-SUP-010 | — | — |
| OBJ-02 | BR-LOC-001 Khmer Storefront Language | RULE-LOC-001 | — | BAC-02 |
| OBJ-02 | BR-LOC-002 English Storefront Language | RULE-LOC-001 | — | BAC-02 |
| OBJ-02 | BR-LOC-003 Language Selection | RULE-LOC-002, RULE-LOC-008 | — | BAC-02 |
| OBJ-02 | BR-LOC-004 Bilingual Customer-Facing Content | RULE-LOC-003, RULE-LOC-004, RULE-LOC-005, RULE-LOC-012 | VS-073 | BAC-02 |
| OBJ-02 | BR-LOC-005 Local Currency Presentation | RULE-CUR-009, RULE-LOC-009 | — | BAC-03 |
| OBJ-02 | BR-LOC-006 Khmer Text Rendering | RULE-LOC-013 | — | BAC-02 |
| OBJ-02, OBJ-05 | BR-LOC-007 Cambodia-Compatible Contact and Address Information | RULE-CHK-002, RULE-LOC-010 | — | BAC-10 |
| OBJ-02 | BR-LOC-008 Consistent Localized Customer Communication | RULE-LOC-006, RULE-LOC-007, RULE-NOT-006 | VS-074 | BAC-25 |
| OBJ-06 | BR-LOC-009 Administration Dashboard Language | RULE-LOC-011 | — | BAC-31 |
| OBJ-06, OBJ-07 | BR-ADM-001 Centralized Administration Dashboard | None — see Section 39.2 | — | BAC-23 |
| OBJ-01 | BR-ADM-002 Product Administration | None — see Section 39.2 | — | BAC-01 |
| OBJ-03 | BR-ADM-003 Inventory Administration | None — see Section 39.2 | — | BAC-21 |
| OBJ-05 | BR-ADM-004 Order Administration | None — see Section 39.2 | — | BAC-13 |
| OBJ-04 | BR-ADM-005 Payment Administration | None — see Section 39.2 | — | BAC-26 |
| OBJ-05 | BR-ADM-006 Fulfillment Administration | None — see Section 39.2 | — | BAC-15 |
| OBJ-05 | BR-ADM-007 Customer Administration | None — see Section 39.2 | — | BAC-28 |
| OBJ-06 | BR-ADM-008 Staff Management | RULE-AUT-003, RULE-AUT-004, RULE-AUT-008 | — | BAC-23 |
| OBJ-06 | BR-ADM-009 Business Settings | RULE-AUT-013 | — | BAC-24 |
| OBJ-07 | BR-ADM-010 Operational Oversight | None — see Section 39.2 | — | BAC-27 |
| OBJ-06 | BR-SEC-001 Role-Based Staff Access | RULE-AUT-001, RULE-AUT-011, RULE-AUT-012 | VS-032, VS-036, VS-058, VS-064 | BAC-23 |
| OBJ-06 | BR-SEC-002 Separation of Business Responsibilities | RULE-INV-017, RULE-REF-002, RULE-AUT-006, RULE-AUT-007, RULE-AUT-009, RULE-AUT-012, RULE-AUT-014, RULE-AUD-007 | VS-067 | BAC-23 |
| OBJ-06 | BR-SEC-003 Protection of Sensitive Customer Information | RULE-CUS-004, RULE-CUS-005, RULE-AUT-010, RULE-AUD-006, RULE-NOT-012, RULE-DAT-004 | VS-066 | BAC-32 |
| OBJ-06 | BR-SEC-004 Protection of Financial Information | RULE-AUT-010, RULE-AUD-006 | VS-066 | BAC-32 |
| OBJ-06 | BR-SEC-005 Authorization for Sensitive Operations | RULE-PRI-004, RULE-AUT-003, RULE-AUT-005, RULE-AUT-008, RULE-AUD-003, RULE-AUD-004 | VS-032 | BAC-23 |
| OBJ-06 | BR-SEC-006 Administrative Audit Logs | RULE-ORD-010, RULE-CAN-008, RULE-AUT-002, RULE-AUT-007, RULE-AUT-011, RULE-AUT-014, RULE-AUD-001, RULE-AUD-002, RULE-AUD-005, RULE-AUD-007, RULE-AUD-008 | VS-032, VS-036, VS-047, VS-058, VS-064, VS-065, VS-067 | BAC-24 |
| OBJ-06 | BR-SEC-007 Accountability for Business Changes | RULE-SKU-010, RULE-PRI-004, RULE-CUR-004, RULE-AUT-013, RULE-AUD-002 | VS-032, VS-036 | BAC-24 |
| OBJ-04, OBJ-06 | BR-SEC-008 Prevention of Unauthorized Refunds | RULE-REF-001, RULE-REF-003 | VS-057, VS-058 | BAC-23 |
| OBJ-03, OBJ-06 | BR-SEC-009 Prevention of Unauthorized Inventory Adjustments | RULE-INV-015, RULE-INV-017 | VS-004, VS-064 | BAC-23 |
| OBJ-06 | BR-SEC-010 Secure Access to Customer Order Information | RULE-CUS-008, RULE-GST-004, RULE-GST-005 | — | BAC-06 |
| OBJ-05 | BR-NOT-001 Order Confirmation Notification | RULE-NOT-001, RULE-NOT-006, RULE-NOT-008 | VS-072 | BAC-25 |
| OBJ-04, OBJ-05 | BR-NOT-002 Payment Confirmation Notification | RULE-NOT-002 | — | BAC-25 |
| OBJ-05 | BR-NOT-003 Order Status Update Notifications | RULE-NOT-004 | — | BAC-25 |
| OBJ-05 | BR-NOT-004 Delivery Update Notifications | RULE-DLV-015, RULE-NOT-005 | — | BAC-25 |
| OBJ-05 | BR-NOT-005 Ready-for-Pickup Notification Delivery | RULE-PUP-005 | VS-052 | BAC-16 |
| OBJ-05 | BR-NOT-006 Cancellation Notifications | RULE-CAN-009 | VS-047 | BAC-18 |
| OBJ-04, OBJ-05 | BR-NOT-007 Refund Notifications | RULE-REF-013 | — | BAC-19 |
| OBJ-05 | BR-NOT-008 Operational Exception Notifications | RULE-NOT-008, RULE-NOT-011 | VS-072 | BAC-17 |
| OBJ-07 | BR-RPT-001 Sales Reporting | RULE-FIN-007 | — | BAC-27 |
| OBJ-07 | BR-RPT-002 Order Reporting | None — see Section 39.2 | — | BAC-27 |
| OBJ-04, OBJ-07 | BR-RPT-003 Payment Reporting | RULE-CUR-017, RULE-FIN-011 | VS-037 | BAC-27 |
| OBJ-03, OBJ-07 | BR-RPT-004 Inventory Reporting | None — see Section 39.2 | — | BAC-27 |
| OBJ-03, OBJ-07 | BR-RPT-005 Stock Movement Reporting | None — see Section 39.2 | — | BAC-27 |
| OBJ-04, OBJ-07 | BR-RPT-006 Refund Reporting | RULE-REF-014 | — | BAC-27 |
| OBJ-05, OBJ-07 | BR-RPT-007 Fulfillment Reporting | None — see Section 39.2 | — | BAC-27 |
| OBJ-07 | BR-RPT-008 Basic Business Performance Monitoring | None — see Section 39.2 | — | BAC-27 |
| OBJ-04 | BR-RPT-009 Financial Reconciliation Support | RULE-FIN-006, RULE-FIN-007, RULE-FIN-009, RULE-FIN-011 | — | BAC-26 |
| OBJ-07, OBJ-08 | BR-RPT-010 Advanced Business Reporting and Analytics | None — see Section 39.2 | — | — |
| OBJ-08 | BR-MIG-001 Existing Product Data Assessment | RULE-DAT-005 | — | BAC-29 |
| OBJ-03, OBJ-08 | BR-MIG-002 Existing Inventory Data Assessment | None — see Section 39.2 | — | BAC-22 |
| OBJ-06 | BR-MIG-003 Existing Customer Data Assessment | None — see Section 39.2 | — | — |
| OBJ-03, OBJ-08 | BR-MIG-004 Data Quality Validation | RULE-DAT-005 | — | BAC-29 |
| OBJ-03 | BR-MIG-005 Initial Inventory Reconciliation | RULE-INV-022 | — | BAC-22 |
| OBJ-03 | BR-MIG-006 Opening Stock Establishment | RULE-INV-008, RULE-INV-022 | VS-007, VS-009 | BAC-22 |
| OBJ-08 | BR-MIG-007 Business Process Transition | None — see Section 39.2 | — | BAC-31 |
| OBJ-06, OBJ-08 | BR-MIG-008 Staff Onboarding | None — see Section 39.2 | — | BAC-31 |
| OBJ-08 | BR-MIG-009 Commercial Launch Readiness | None — see Section 39.2 | — | BAC-31 |
| OBJ-08 | BR-MIG-010 Post-Launch Operational Support | None — see Section 39.2 | — | BAC-34 |
| OBJ-08 | BR-MIG-011 Historical Data Migration | RULE-DAT-006 | — | — |

### 39.2 Requirements Without Business Rules

29 of the 168 requirements have no business rule. That is expected: a rule constrains behavior, and these requirements either describe a capability, a report, or a one-off activity, or lie outside the planned releases.

| Requirement | Priority and release | Why no rule is expected |
|---|---|---|
| BR-CAT-009 Product Search and Filtering | Should Have, R1 | A discovery capability that does not constrain commercial behavior. What a search may return is already limited by the visibility rules (RULE-CAT-003, RULE-CAT-010). |
| BR-CAT-010 AI-Powered Product Recommendations | Won't Have, R3 | Excluded from the planned releases (Won't Have). No rule is written for a capability that is not planned. |
| BR-INV-015 Multiple Inventory Locations | Won't Have, R3 | Excluded from the planned releases (Won't Have). No rule is written for a capability that is not planned. |
| BR-CUS-011 Wishlist | Could Have, R2 | Could Have, Release 2, and its placement is undecided (UBD-38). Rules will be written if it is scheduled. A saved product would carry no reservation or price guarantee (RULE-CART-007). |
| BR-CUS-012 Product Ratings and Reviews | Could Have, R2 | Could Have, Release 2, and its placement is undecided (UBD-38). Rules will be written if it is scheduled. |
| BR-CUS-013 Customer Loyalty Programme | Won't Have, R3 | Excluded from the planned releases (Won't Have). No rule is written for a capability that is not planned. |
| BR-SAL-001 Online Product Purchasing | Must Have, R1 | An umbrella requirement. Every cart, checkout, order, and payment rule serves it; it adds no constraint of its own. |
| BR-FUL-014 Third-Party Delivery Provider Integration | Could Have, R2 | Could Have, Release 2. It depends on the delivery provider decision (UBD-12). The delivery rules hold whether or not a provider is connected. |
| BR-SUP-006 Procurement History | Should Have, R2 | Release 2. A history of procurement for review; it describes information to be kept, not a constraint on behavior. |
| BR-ADM-001 Centralized Administration Dashboard | Must Have, R1 | A capability requirement: it says staff must be able to carry out a function. The rules that constrain the function are in the corresponding domain. |
| BR-ADM-002 Product Administration | Must Have, R1 | A capability requirement: it says staff must be able to carry out a function. The rules that constrain the function are in the corresponding domain. |
| BR-ADM-003 Inventory Administration | Must Have, R1 | A capability requirement: it says staff must be able to carry out a function. The rules that constrain the function are in the corresponding domain. |
| BR-ADM-004 Order Administration | Must Have, R1 | A capability requirement: it says staff must be able to carry out a function. The rules that constrain the function are in the corresponding domain. |
| BR-ADM-005 Payment Administration | Must Have, R1 | A capability requirement: it says staff must be able to carry out a function. The rules that constrain the function are in the corresponding domain. |
| BR-ADM-006 Fulfillment Administration | Must Have, R1 | A capability requirement: it says staff must be able to carry out a function. The rules that constrain the function are in the corresponding domain. |
| BR-ADM-007 Customer Administration | Should Have, R1 | A capability requirement: it says staff must be able to carry out a function. The rules that constrain the function are in the corresponding domain. |
| BR-ADM-010 Operational Oversight | Should Have, R1 | A capability requirement: it says staff must be able to carry out a function. The rules that constrain the function are in the corresponding domain. |
| BR-RPT-002 Order Reporting | Should Have, R1 | A reporting requirement. It describes information the business needs to see, not a constraint on behavior. The figures it reports are governed by the currency, payment, and financial rules. |
| BR-RPT-004 Inventory Reporting | Should Have, R1 | A reporting requirement. It describes information the business needs to see, not a constraint on behavior. The figures it reports are governed by the currency, payment, and financial rules. |
| BR-RPT-005 Stock Movement Reporting | Should Have, R1 | A reporting requirement. It describes information the business needs to see, not a constraint on behavior. The figures it reports are governed by the currency, payment, and financial rules. |
| BR-RPT-007 Fulfillment Reporting | Should Have, R1 | A reporting requirement. It describes information the business needs to see, not a constraint on behavior. The figures it reports are governed by the currency, payment, and financial rules. |
| BR-RPT-008 Basic Business Performance Monitoring | Should Have, R1 | A reporting requirement. It describes information the business needs to see, not a constraint on behavior. The figures it reports are governed by the currency, payment, and financial rules. |
| BR-RPT-010 Advanced Business Reporting and Analytics | Could Have, R2 | A reporting requirement. It describes information the business needs to see, not a constraint on behavior. The figures it reports are governed by the currency, payment, and financial rules. |
| BR-MIG-002 Existing Inventory Data Assessment | Must Have, R1 | A one-off transition activity before launch, not a standing rule. |
| BR-MIG-003 Existing Customer Data Assessment | Could Have, R1 | A one-off transition activity before launch, not a standing rule. |
| BR-MIG-007 Business Process Transition | Must Have, R1 | A one-off transition activity before launch, not a standing rule. |
| BR-MIG-008 Staff Onboarding | Must Have, R1 | A one-off transition activity before launch, not a standing rule. |
| BR-MIG-009 Commercial Launch Readiness | Must Have, R1 | A one-off transition activity before launch, not a standing rule. |
| BR-MIG-010 Post-Launch Operational Support | Should Have, R1 | A one-off transition activity before launch, not a standing rule. |

### 39.3 Cross-Reference by Domain

Stakeholders are the proposed owners. Personas are those of BA-004 most affected. None is confirmed or validated.

| Domain | Rules | Objectives served | Proposed owner | Personas most affected | Confirmed decisions cited | Open decisions cited | Requirement gaps |
|---|---|---|---|---|---|---|---|
| Product and Catalog | 12 | OBJ-01, OBJ-02, OBJ-03, OBJ-04, OBJ-06 | STK-02 | PER-ADM-002, PER-CUS-003 | DEC-06 | UBD-01, UBD-31, UBD-41, UBD-50 | RG-07 |
| Product Variant and SKU | 12 | OBJ-01, OBJ-03, OBJ-04, OBJ-05, OBJ-06 | STK-02 | PER-ADM-002, PER-ADM-003 | — | UBD-06, UBD-31 | — |
| Pricing | 16 | OBJ-01, OBJ-02, OBJ-04, OBJ-05, OBJ-06 | STK-01 | PER-ADM-001, PER-CUS-001 | DEC-08 | UBD-14, UBD-22, UBD-27 | RG-02 |
| Currency Conversion | 18 | OBJ-02, OBJ-04, OBJ-06, OBJ-07 | STK-05 | PER-ADM-005, PER-CUS-001 | DEC-07, DEC-09 | UBD-07, UBD-08, UBD-09, UBD-10, UBD-11, UBD-21, UBD-27, UBD-54, UBD-59 | — |
| Inventory | 22 | OBJ-03, OBJ-06, OBJ-07 | STK-03 | PER-ADM-003, PER-CND-001 | DEC-05, DEC-22 | UBD-01, UBD-05, UBD-20, UBD-32, UBD-45, UBD-47 | — |
| Inventory Reservation | 17 | OBJ-01, OBJ-02, OBJ-03, OBJ-04, OBJ-05, OBJ-06 | STK-03 | PER-ADM-003, PER-ADM-004 | — | UBD-15, UBD-18, UBD-19, UBD-55, UBD-56, UBD-57 | RG-03 |
| Customer Account | 10 | OBJ-01, OBJ-02, OBJ-04, OBJ-05, OBJ-06 | STK-06 | PER-CUS-002, PER-ADM-006 | DEC-10 | UBD-25, UBD-29 | RG-05 |
| Guest Customer | 10 | OBJ-01, OBJ-02, OBJ-04, OBJ-05, OBJ-06 | STK-06 | PER-CUS-001, PER-ADM-006 | DEC-10 | UBD-16, UBD-25, UBD-29, UBD-40, UBD-58 | RG-04 |
| Shopping Cart | 11 | OBJ-01, OBJ-02, OBJ-03, OBJ-04, OBJ-06 | STK-01 | PER-CUS-001, PER-CUS-002 | — | UBD-31, UBD-54, UBD-58 | RG-03, RG-08 |
| Checkout | 15 | OBJ-01, OBJ-02, OBJ-03, OBJ-04, OBJ-05, OBJ-06 | STK-01 | PER-CUS-001, PER-CUS-002 | DEC-10, DEC-11, DEC-12, DEC-13 | UBD-13, UBD-14, UBD-22, UBD-25, UBD-29, UBD-32, UBD-58 | RG-01, RG-02, RG-08 |
| Order Management | 16 | OBJ-01, OBJ-02, OBJ-04, OBJ-05, OBJ-06 | STK-04 | PER-ADM-004, PER-CUS-002 | — | UBD-29, UBD-56 | RG-05 |
| Payment | 20 | OBJ-02, OBJ-03, OBJ-04, OBJ-05, OBJ-06 | STK-05 | PER-ADM-005, PER-CUS-001 | DEC-12, DEC-13 | UBD-10, UBD-11, UBD-15, UBD-19, UBD-47, UBD-57 | RG-08 |
| Delivery | 15 | OBJ-02, OBJ-04, OBJ-05, OBJ-06 | STK-04 | PER-ADM-004, PER-CND-002 | DEC-11 | UBD-12, UBD-13, UBD-19, UBD-33 | RG-06 |
| Store Pickup | 12 | OBJ-02, OBJ-03, OBJ-04, OBJ-05, OBJ-06 | STK-04 | PER-ADM-004, PER-CND-001 | DEC-11 | UBD-17, UBD-18, UBD-25, UBD-32, UBD-33, UBD-47 | RG-06 |
| Cancellation | 10 | OBJ-03, OBJ-04, OBJ-05, OBJ-06 | STK-04 | PER-ADM-004, PER-ADM-006 | DEC-18 | UBD-19, UBD-20, UBD-21, UBD-25, UBD-40, UBD-44, UBD-55 | RG-02 |
| Return | 8 | OBJ-03, OBJ-04, OBJ-05, OBJ-06, OBJ-07 | STK-06 | PER-ADM-006, PER-ADM-003 | — | UBD-20, UBD-21, UBD-27 | RG-02 |
| Refund | 14 | OBJ-04, OBJ-05, OBJ-06, OBJ-07 | STK-05 | PER-ADM-005, PER-ADM-001 | — | UBD-11, UBD-14, UBD-21, UBD-25, UBD-27, UBD-44 | RG-02 |
| Supplier and Goods Receiving | 10 | OBJ-03, OBJ-04, OBJ-06, OBJ-07 | STK-03 | PER-ADM-003 | DEC-23 | UBD-39, UBD-42 | — |
| Promotion and Discount | 6 | OBJ-01, OBJ-04 | STK-01 | PER-ADM-001 | — | UBD-60 | — |
| Localization | 13 | OBJ-02, OBJ-05, OBJ-06 | STK-01 | PER-CUS-003, PER-ADM-002 | DEC-06 | UBD-09, UBD-13, UBD-24, UBD-25, UBD-41, UBD-50, UBD-54 | RG-01 |
| Staff Authorization | 14 | OBJ-04, OBJ-06 | STK-01 | PER-ADM-001, PER-ADM-002 | DEC-20 | UBD-27, UBD-43, UBD-46, UBD-52 | — |
| Audit and Accountability | 9 | OBJ-03, OBJ-04, OBJ-06 | STK-01 | PER-ADM-001 | DEC-21 | UBD-27, UBD-29 | — |
| Customer Notification | 12 | OBJ-01, OBJ-02, OBJ-03, OBJ-04, OBJ-05, OBJ-06 | STK-06 | PER-CUS-001, PER-ADM-006 | DEC-24 | UBD-12, UBD-25, UBD-29 | RG-06 |
| Financial Reconciliation | 11 | OBJ-04, OBJ-06, OBJ-07 | STK-05 | PER-ADM-005, PER-ADM-001 | — | UBD-10, UBD-11, UBD-19, UBD-22, UBD-23, UBD-46, UBD-59 | — |
| Data Integrity and Historical Record | 8 | OBJ-01, OBJ-03, OBJ-04, OBJ-06, OBJ-08 | STK-01 | PER-ADM-001 | — | UBD-03, UBD-04, UBD-29 | RG-04 |

### 39.4 Traceability Check

| Check | Result |
|---|---|
| Rules with a unique identifier, numbered without gaps in each domain | 321 of 321 |
| Rule sources that exist in BA-001 or BA-002 | All; 171 distinct sources |
| Confirmed and Derived rules citing at least one confirmed source | 189 of 189 |
| Pending Decision rules citing the decision they wait for | 59 of 59 |
| Derived and Proposed rules with a stated basis | 166 of 166 |
| Business requirements with at least one rule | 139 of 168 |
| Business requirements without a rule, each with a stated reason | 29 |
| Rules exercised by at least one validation scenario | 109 of 321; the rest are traced to acceptance criteria or verified by inspection |
| Validation scenarios, each citing existing rules | 74 |
| Invariants and exception cases, each citing existing rules | 16 and 19 |
| Distinct unresolved decisions cited, all found in BA-002 to BA-004 or defined in Section 38.3 | 60 of 60 |
| Distinct acceptance criteria cited, all found in BA-002 | 34 of 34 |
| New unresolved decision identifiers checked for collision | UBD-55 to UBD-60; the highest in the parent documents was UBD-54 |
| Illustrative inventory lifecycle checked for arithmetic consistency | 8 of 8 steps |
| Identifiers created for functional requirements, interfaces, data, or components | None |
| Unresolved decisions marked resolved, or proposed rules marked approved | None |

---

## 40. Business Analysis Completion Assessment

BA-005 is the last planned document of Phase 01. This section assesses the phase as a whole. **It does not declare the phase approved.** Approval is for the project owner, once the decision-making authority is established (UBD-30).

### 40.1 Documents Reviewed

| Document | Version and status | What it establishes | What it leaves open |
|---|---|---|---|
| BA-001 Business Overview | 1.1, Draft | 25 confirmed decisions, 8 objectives, 17 business principles, 6 workflows, scope by release | Who the project owner is; stakeholders added later are not in it |
| BA-002 Business Requirements | 1.0, Draft | 168 requirements, 34 acceptance criteria, 42 unresolved decisions | 60 requirements are Proposed and 11 are Pending Decision; no requirement is approved by a named approver |
| BA-003 Stakeholder Analysis | 1.0, Draft | 16 stakeholders, a RACI of 29 activities, 7 separation-of-duty concerns, a proposed decision model | Every responsibility is proposed; no stakeholder has been consulted |
| BA-004 User Personas | 1.0, Draft | 11 hypothesis-based personas, 8 proposed requirement gaps, a research plan | No persona is validated; no research has been done |
| BA-005 Business Rules | 1.0, Draft | 321 rules, 8 state models, 12 decision tables, 74 validation scenarios | 73 rules need approval and 59 need a decision first |

### 40.2 What Is Confirmed

- **Business decisions:** DEC-01 to DEC-25 in BA-001. They fix the business type, model, market, languages, currencies, checkout modes, fulfillment and payment methods, the single inventory location, the exclusions (marketplace, third-party sellers, POS), and eight operational capabilities required at launch.
- **Requirements:** 97 of 168 have the status Confirmed in BA-002.
- **Rules:** 96 are Confirmed and 93 are Derived from confirmed sources.

Nothing else in the five documents is confirmed.

### 40.3 What Needs Approval or Decision

| Item | Count | Where |
|---|---|---|
| Requirements with status Proposed | 60 | BA-002 Section 14 |
| Requirements with status Pending Decision | 11 | BA-002 Section 14 |
| Business rules classified Proposed | 73 | Sections 8 to 31 |
| Business rules classified Pending Decision | 59 | Sections 8 to 31 |
| Derived rules whose derivation the business should confirm | 93 | Sections 8 to 31 |
| Unresolved business decisions | 60 | [Section 38](#38-unresolved-business-decisions) |
| Launch-critical decisions | 5 | [Section 38.5](#385-launch-critical-decisions) |
| Stakeholder responsibilities, all proposed | 29 activities; 8 recommended owner changes | BA-003 Sections 14 and 18 |
| Additional stakeholders proposed | 7 (STK-10 to STK-16) | BA-003 Section 7 |
| Unvalidated behavioral assumptions | 18 | BA-004 Section 14 |
| Proposed requirement gaps | 8 | BA-004 Section 19.2; [Section 36.3](#363-requirement-gaps-from-ba-004) |
| Discovery items not yet gathered | 16 | BA-002 DISC-01 to DISC-16 |

### 40.4 Unresolved Operational Policies

The business has not yet set a policy for any of the following. Each blocks rules in this document, and none has been given a default.

| Policy | Decisions | Rules blocked |
|---|---|---|
| How store sales are kept in step with online stock | UBD-01 | RULE-INV-021 |
| How long an unpaid order holds stock, and when stock is deducted | UBD-15, UBD-55 | RULE-RSV-009, RULE-RSV-011, RULE-PAY-013 |
| Cancellation | UBD-40 | RULE-CAN-002, RULE-CAN-007, and most of DT-06 |
| Returns and refunds, and who approves refunds | UBD-20, UBD-21, UBD-44 | RULE-RET-002, RULE-REF-003, RULE-REF-011, RULE-REF-012, RULE-CUR-015 |
| Tax and invoices | UBD-22, UBD-23 | RULE-PRI-013, RULE-FIN-009 |
| Exchange rate source, frequency, and rounding | UBD-07, UBD-08, UBD-09 | RULE-CUR-005, RULE-CUR-009 |
| Delivery areas, charges, provider, and failed delivery | UBD-12, UBD-13, UBD-14, UBD-19 | RULE-DLV-002, RULE-DLV-011, RULE-DLV-012, RULE-DLV-014, RULE-PRI-012, RULE-CHK-004 |
| Pickup verification, holding period, and who hands over | UBD-17, UBD-18, UBD-47 | RULE-PUP-007, RULE-PUP-010, RULE-PUP-011, RULE-RSV-014 |
| Guest order verification | UBD-16 | RULE-GST-006 |
| Stock adjustment approval | UBD-45 | RULE-INV-017 |
| Personal data and record retention | UBD-29 | RULE-DAT-003, RULE-DAT-007, RULE-GST-009, RULE-AUD-008 |

### 40.5 Conflicts and Inconsistencies Between Documents

| # | Finding | Documents | Recommended correction |
|---|---|---|---|
| 1 | "Project owner" is used without being related to the Business Owner. | BA-001 Sections 3.1 and 17.4 | Define it once UBD-30 is decided. |
| 2 | Stakeholders STK-10 to STK-16 are not in BA-001, so BA-002 cannot cite them. | BA-001, BA-003 | Add them to BA-001 if accepted. |
| 3 | Three requirements are owned by the role they control, and five more have a doubtful owner. | BA-002, BA-003 Section 18 | Apply the eight owner changes if accepted. |
| 4 | Decisions UBD-43 to UBD-60 are not in the BA-002 register. | BA-002, BA-003, BA-004, BA-005 | Add them at the next revision. |
| 5 | Return requests must be assessed in Release 1 and are recorded only from Release 2; returned goods must be assessed in Release 1 and their inspection is recorded only from Release 2. | BA-002 (BR-RET-001, BR-RET-002, BR-RET-005); RC-04, RC-05 | Decide the release of BR-RET-001 and BR-RET-005. |
| 6 | BR-PAY-008 combines raising, approving, and recording a refund in one requirement. | BA-002; RC-13 | Split it, so that approval and processing can be owned separately. |
| 7 | No requirement states when stock is deducted. BR-INV-004 says stock is held "until the order is fulfilled". | BA-002 | Add the deduction event once UBD-55 is decided. |
| 8 | Several requirements are Must Have with status Proposed although a confirmed principle already implies them: BR-SAL-011, BR-RET-008, BR-PAY-009, BR-PAY-010, BR-PAY-012, BR-CUR-004, BR-CUR-006, BR-ORD-002. | BA-002 | Ask the business to confirm them at the checkpoint. |
| 9 | Three requirements have status Pending Decision although only their method is undecided, not the requirement: BR-CUS-008, BR-FUL-010, BR-CUR-003. | BA-002 | Separate the confirmed requirement from the undecided method. |
| 10 | No accessibility requirement exists, and policies must be published (BAC-33) with no requirement that the storefront present them. | BA-002; BA-004 RG-01, RG-02 | Decide the gaps at the checkpoint. |
| 11 | The default storefront language is recorded as undecided without an identifier. | BA-002 Section 18 | Refer to UBD-54. |
| 12 | The "next planned document" field is out of date. | BA-001, BA-002, BA-003, BA-004 | Update at the next revision. |

None of these corrections has been made. BA-001 to BA-004 are unchanged.

### 40.6 Missing Business Information

Everything in the five documents has been produced from the project's stated decisions. **No stakeholder has been interviewed, no customer has been consulted, and none of the business's existing records or procedures has been seen.** In particular, it is not known:

- who the staff are, how many there are, and who holds which role (UBD-27, UBD-43);
- what the business uses today to record stock and sales (UBD-02);
- how many products there are and in which categories (UBD-31, UBD-34);
- whether the business delivers today, and how (UBD-12);
- which payment providers are available to it (UBD-11);
- its tax and legal position (UBD-22, UBD-29).

The interview and research plans in BA-003 Section 21 and BA-004 Section 25 set out how to find these out.

### 40.7 Release 1 Scope Review

**No approved requirement is removed or deferred here, and the scope is not reduced.** The observations below are for the project owner.

Release 1 holds 153 of the 168 requirements, 126 of them Must Have. Each traces to a confirmed decision, and the eight operational capabilities of DEC-18 to DEC-25 were added deliberately so that the launch is safe. On that basis the scope is **commercially necessary as decided**.

Whether it is **practical** cannot yet be judged, because budget, timeline, and team are undefined (BA-001 CON-10). Four observations bear on it.

1. **The confirmed decisions multiply.** Two languages, two currencies, two checkout modes, two fulfillment methods, and three payment routes combine into many paths that must each be correct. The rules in this document hold for all of them, and each combination still has to be specified, built, and tested.
2. **Online payment carries the most undecided rules.** Verification, expiry, late confirmation, currencies, settlement, and refunds all wait on the provider (UBD-11). Cash on delivery and pay at pickup are simpler to specify and carry more operational risk (RC-11).
3. **Charging in KHR is not the same as showing KHR.** The decisions confirm that both currencies are supported and that KHR prices are converted. They do not say whether a customer can be charged in KHR online. If KHR were display-only for online payment at launch, several pending currency rules would fall away. That is a business decision (UBD-10), not a recommendation to change scope.
4. **Thirty-two Release 1 requirements are Should Have.** If the launch must be made smaller, these are where the business would look first. Which, if any, is for the project owner.

### 40.8 Readiness for the Software Requirements Phase

Readiness is assessed per domain from the rules themselves. A domain is "firm" to the extent its rules are Confirmed or Derived.

| Domain | Rules | Confirmed or Derived | Proposed | Pending Decision | Assessment |
|---|---|---|---|---|---|
| Product and Catalog | 12 | 8 | 3 | 1 | Can be specified with open decisions carried as assumptions |
| Product Variant and SKU | 12 | 8 | 4 | 0 | Can be specified with open decisions carried as assumptions |
| Pricing | 16 | 13 | 1 | 2 | Can be specified with open decisions carried as assumptions |
| Currency Conversion | 18 | 12 | 1 | 5 | Can be specified with open decisions carried as assumptions |
| Inventory | 22 | 16 | 4 | 2 | Can be specified with open decisions carried as assumptions |
| Inventory Reservation | 17 | 10 | 3 | 4 | Can be specified with open decisions carried as assumptions |
| Customer Account | 10 | 6 | 3 | 1 | Can be specified with open decisions carried as assumptions |
| Guest Customer | 10 | 6 | 1 | 3 | Can be specified with open decisions carried as assumptions |
| Shopping Cart | 11 | 6 | 3 | 2 | Can be specified with open decisions carried as assumptions |
| Checkout | 15 | 12 | 1 | 2 | Can be specified with open decisions carried as assumptions |
| Order Management | 16 | 13 | 2 | 1 | Can be specified now |
| Payment | 20 | 14 | 2 | 4 | Can be specified with open decisions carried as assumptions |
| Delivery | 15 | 7 | 3 | 5 | Wait for the checkpoint |
| Store Pickup | 12 | 7 | 0 | 5 | Can be specified with open decisions carried as assumptions |
| Cancellation | 10 | 7 | 1 | 2 | Can be specified now |
| Return | 8 | 3 | 4 | 1 | Wait for the checkpoint |
| Refund | 14 | 7 | 4 | 3 | Can be specified with open decisions carried as assumptions |
| Supplier and Goods Receiving | 10 | 4 | 5 | 1 | Wait for the checkpoint |
| Promotion and Discount | 6 | 1 | 4 | 1 | Wait for the checkpoint |
| Localization | 13 | 6 | 4 | 3 | Wait for the checkpoint |
| Staff Authorization | 14 | 6 | 7 | 1 | Wait for the checkpoint |
| Audit and Accountability | 9 | 5 | 3 | 1 | Can be specified with open decisions carried as assumptions |
| Customer Notification | 12 | 6 | 4 | 2 | Can be specified with open decisions carried as assumptions |
| Financial Reconciliation | 11 | 3 | 4 | 4 | Wait for the checkpoint |
| Data Integrity and Historical Record | 8 | 3 | 2 | 3 | Wait for the checkpoint |

Summary: 15 domains — can be specified with open decisions carried as assumptions; 2 domains — can be specified now; 8 domains — wait for the checkpoint.

The assessment is mechanical: a domain can be specified now if at least seven in ten of its rules are Confirmed or Derived, no more than two are Pending Decision, and none of those waits on a launch-critical decision; with assumptions if at least half are; otherwise it should wait. It is a guide to sequencing, not an approval.

**Overall assessment.** The business analysis is **complete as a draft and not ready for approval**. It is internally consistent and traceable, and it says plainly what is not known. Three things stand between it and a sound Software Requirements Specification:

1. **No one has yet been established as the approver** (UBD-30).
2. **Five launch-critical decisions and a further group of operating policies are open** ([Section 40.4](#404-unresolved-operational-policies)). Requirements written on top of them would be written on assumptions.
3. **Nothing has been validated with the business or its customers** ([Section 40.6](#406-missing-business-information)).

A Software Requirements Specification could begin now for the domains marked "can be specified now", provided the open decisions are carried forward as explicit assumptions. Beginning it for the remaining domains before the checkpoint below would mean specifying behavior the business has not chosen.

### 40.9 Recommended Business Decision Checkpoint

The checkpoint is a single review at which the project owner works through the items below, in this order, before authorizing the Software Requirements Specification. Earlier items unblock later ones. It is a recommendation; the project owner may order it differently.

| ID | Decision or approval needed | Covers | Why at this point |
|---|---|---|---|
| CP-01 | Confirm who decides and who approves. | UBD-30; the decision model in BA-003 Section 15 | Nothing else can be approved until this is settled. |
| CP-02 | Confirm the staff, their roles, and the proposed responsibilities. | UBD-27, UBD-43, UBD-47; the RACI and owner changes in BA-003 | Determines which separation-of-duty rules are workable. |
| CP-03 | Choose how store sales are kept in step with online stock, and how opening stock is set. | UBD-01, UBD-02, UBD-05 | Launch-critical. The inventory rules depend on it. |
| CP-04 | Approve the inventory model, the SKU principle, and the deduction event; set the reservation holding period. | RULE-INV-006, RULE-SKU-003, RULE-RSV-011; UBD-55, UBD-15 | The foundation of every stock and order rule. |
| CP-05 | Select the payment provider; settle currencies, rounding, and the exchange rate source. | UBD-11, UBD-10, UBD-57, UBD-07, UBD-08, UBD-09, UBD-59 | Launch-critical. The payment and currency rules depend on it. |
| CP-06 | Obtain tax and legal advice. | UBD-22, UBD-23, UBD-29 | Launch-critical. Affects prices, totals, retention, and customer terms. |
| CP-07 | Approve the cancellation, return, and refund policies, and who approves refunds. | UBD-40, UBD-20, UBD-21, UBD-44, UBD-56; BA-004 RG-02 | Customers and staff both rely on them. They complete DT-06 and DT-09. |
| CP-08 | Settle delivery and pickup arrangements. | UBD-12, UBD-13, UBD-14, UBD-19, UBD-17, UBD-18, UBD-32, UBD-33 | Completes the fulfillment rules and the order total. |
| CP-09 | Choose notification channels and the guest verification method. | UBD-25, UBD-16 | Decides which contact details checkout must collect. |
| CP-10 | Settle the catalog: categories, minimum information, SKU standard, and who owns content. | UBD-31, UBD-41, UBD-06, UBD-50 | The catalog must be ready before anything can be sold. |
| CP-11 | Approve, amend, or reject the Proposed rules, and confirm the Derived rules. | 73 Proposed and 93 Derived rules; the requirements listed in finding 8 of Section 40.5 | Turns recommendations into approved policy. |
| CP-12 | Decide the requirement gaps and whether customer research is done. | BA-004 RG-01 to RG-08; UBD-51, UBD-52, UBD-53, UBD-54, UBD-58, UBD-24 | Fixes what design and non-functional requirements must cover. |
| CP-13 | Authorize a revision of BA-001 to BA-004 to apply the accumulated corrections. | [Section 40.5](#405-conflicts-and-inconsistencies-between-documents) | The Software Requirements Specification should cite corrected documents. |
| CP-14 | Confirm the Release 1 scope in the light of the above, and authorize the Software Requirements Specification. | [Section 40.7](#407-release-1-scope-review); BA-001 CON-07 | The staged process requires approval before the next phase. |

Items CP-01 to CP-03 need only the Business Owner. CP-05 and CP-06 need outside parties and should be started early, since they take longest.

---

## 41. Glossary

Terms defined in BA-002 Section 32, BA-003 Section 27, and BA-004 Section 29 keep their meaning. The following are added or made precise.

| Term | Meaning |
|---|---|
| Amount paid | The sum of payments verified or collected for an order. |
| Available stock | Sellable stock less reserved stock. Always derived. |
| Business invariant | A condition that must hold at all times across domains. |
| Business rule | A statement of what must be true for the business, independent of how it is implemented. |
| Consumed (reservation) | Ended by handover, with the stock deducted. |
| Damaged stock | Units not fit for sale. Never part of sellable stock. |
| Decision table | A table giving the outcome for each combination of conditions. |
| Deduction | The removal of units from sellable stock because they have left the business. |
| Derived rule | A rule not stated by any source but necessary to satisfy a confirmed one. |
| Display currency | The currency in which a price is shown at a given moment. |
| Handover | The goods leaving the business's custody: dispatch for delivery, collection for pickup. |
| Order currency | The currency in which an order's total is stated and fixed. |
| Order total | The amount the customer agrees to pay: subtotal, less discount, plus delivery charge, plus applicable tax. |
| Outstanding amount | Order total less amount paid. |
| Payment currency | The currency in which the customer actually pays. |
| Physical stock | All units of a SKU held at the inventory location for online sale, in any condition. |
| Purchasable | Able to be ordered at this moment: published, active, priced, and with available stock. |
| Refundable amount | Amount paid, less refunds completed, less refunds approved or in process. |
| Released (reservation) | Ended without handover; the units are available again. |
| Reporting currency | The currency in which the business states its results. |
| Reservation | A commitment of sellable units to an order line. The units stay in sellable stock. |
| Reserved stock | Sellable units committed to orders not yet handed over, cancelled, or expired. |
| Sellable stock | Units fit for sale and held for online sale, including reserved units. |
| Settlement currency | The currency in which a payment provider pays the business. |
| Snapshot | The details an order keeps as they were when it was placed. |
| State model | A description of the conditions a business object passes through and the changes allowed between them. |
| Stock movement | The record of one change to a stock quantity. |
| Validation scenario | A business-level description of a situation and the outcome a rule requires. |
| Verified (payment) | Confirmed against the payment provider's authoritative record. |
| Withdrawn | Removed from sale without being deleted. |

---

## 42. Document Revision History

| Version | Date | Author | Status | Description |
|---|---|---|---|---|
| 1.0 | 2026-12-06 | Business Analysis | Draft — Pending Business Approval | Initial business rules, derived from BA-001 Version 1.1, BA-002 Version 1.0, BA-003 Version 1.0, and BA-004 Version 1.0. Adds 321 rules, 8 state models, 12 decision tables, 16 invariants, 19 exception cases, 74 validation scenarios, six unresolved decisions (UBD-55 to UBD-60), and the Phase 01 completion assessment. No rule is approved. |
