# Business Rules — Commercial E-commerce Platform

## 1. Document Information

| Field | Value |
|---|---|
| Document ID | BA-005 |
| Document Title | Business Rules |
| Version | 1.1 |
| Status | Consolidated Planning Baseline — Pending Formal Business Approval |
| Parent Documents | BA-001 Business Overview, Version 1.2 — [`BUSINESS_OVERVIEW.md`](BUSINESS_OVERVIEW.md); BA-002 Business Requirements Document, Version 1.1 — [`BUSINESS_REQUIREMENTS.md`](BUSINESS_REQUIREMENTS.md); BA-003 Stakeholder Analysis, Version 1.1 — [`STAKEHOLDERS.md`](STAKEHOLDERS.md); BA-004 User Personas, Version 1.1 — [`USER_PERSONAS.md`](USER_PERSONAS.md) |
| Project Type | Commercial E-commerce Platform |
| Initial Market | Cambodia |
| Date Prepared | 2026-12-06 (Version 1.0) |
| Date Revised | 2026-12-06 (Version 1.1) |
| Prepared By | Business Analysis |
| Reviewers / Approvers | The project owner proposes; the Business Owner approves (SEL-01, UBD-30). No formal approval has been given. |
| File Location | `docs/01-business-analysis/BUSINESS_RULES.md` |
| Next Planned Document | `docs/02-requirements/SRS.md` (not yet started) |

### 1.1 Reference Identifiers

Identifiers from BA-001 to BA-004 are used unchanged. Selections made by the project owner at Checkpoints A, B, and C are cited as `SEL-01` to `SEL-42`; they are recorded in BA-001 Section 3.2. A business rule is identified as `RULE-<domain>-nnn`. The prefix `RULE` keeps rules apart from business requirements, which are identified as `BR-<category>-nnn`. This document adds the following.

| Prefix | Item | Section |
|---|---|---|
| `RULE-` | Business rule | [7](#7-business-rule-register) to [31](#31-data-integrity-and-historical-record-rules) |
| `SM-` | Business state model | [32](#32-business-state-models) |
| `BI-` | Cross-domain business invariant | [33](#33-cross-domain-business-invariants) |
| `DT-` | Business decision table | [34](#34-business-decision-tables) |
| `EXC-` | Exception and recovery case | [35](#35-exception-and-recovery-rules) |
| `RC-` | Rule conflict or tension | [36](#36-business-rule-conflicts-and-dependencies) |
| `VS-` | Validation scenario | [37](#37-business-rule-validation-scenarios) |
| `UBD-55` to `UBD-60` | Decisions first raised in Version 1.0 of this document. They are now kept, with every other decision, in the register in BA-002 Section 31 | [38](#38-unresolved-business-decisions) |
| `CP-` | Decision checkpoint item, with its outcome | [40](#40-business-analysis-completion-assessment) |

**No identifier has been renumbered or reused in Version 1.1.** Rules added in this version continue the numbering of their domain. Scenarios, invariants, and exception cases added in this version follow the last identifier of Version 1.0.

### 1.2 Status Labels Used in This Document

| Label | Meaning |
|---|---|
| **Confirmed** | Stated by an approved business decision (DEC), a business principle (BP), or a requirement whose status in BA-002 is Confirmed. |
| **Selected** | Chosen by the project owner at Checkpoint A, B, or C and recorded in BA-001 Section 3.2. **It is pending formal approval by the Business Owner.** A selection is a planning baseline, not an approved policy. |
| **Proposed** | Recommended by the analysis. Not selected and not approved. |
| **Deferred** | Postponed by the project owner. The matter stays open and nothing is assumed about it. |
| **Undecided** or **Unresolved** | No position has been taken. |

The status of each decision is kept in one place, the Consolidated Business Decision Register in BA-002 Section 31. Where a statement in this document differs from that register, the register governs.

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

**331 rules are defined across 25 domains.** Each is classified by how firmly it stands.

| Classification | Rules | Meaning |
|---|---|---|
| Confirmed | 96 | Directly supported by an approved decision or a confirmed requirement. |
| Derived | 94 | A logical consequence of a confirmed requirement. The derivation is stated. |
| Selected | 44 | Rests on a policy the project owner selected at Checkpoint A, B, or C. Pending formal approval by the Business Owner. |
| Proposed | 58 | A recommended rule. Not selected. It needs business approval. |
| Pending Decision | 39 | Cannot be finalized until a named business decision is made. |

**190 of the 331 rules (57%) are Confirmed or Derived.** A further 44 follow the project owner's selections. The rest wait on the business: 58 need approval and 39 need a decision first. No threshold, duration, fee, rate, quantity, or deadline has been invented to fill a gap. The one duration in this document, 15 minutes for an unpaid online order, is the project owner's selection and is conditional.

Version 1.0 held 321 rules. Version 1.1 revises 72 of them and adds 10. The changes are listed in [Section 7.4](#74-changes-in-version-11).

**The points that matter most:**

1. **Online stock is a separate allocation.** The store sells from its own stock and the platform sells from the online allocation (SEL-04). Available online stock is always sellable online stock less reserved online stock. Stock is reserved when an order is placed (SEL-07) and deducted once, at delivery dispatch or confirmed pickup collection (SEL-09).
2. **Order, payment, fulfillment, reservation, return, and refund each have their own lifecycle.** A confirmed order is not necessarily paid. A paid order is not necessarily delivered. An approved refund is not yet returned money.
3. **Money is controlled by three rules.** An online payment counts only when verified against the provider's record. A repeated confirmation has no second effect. Refunds, including those still in process, never exceed the amount paid.
4. **Sensitive operations separate approval from execution.** The person who approves is not the person who executes, and nobody approves their own request, whatever roles they hold (SEL-10). No monetary threshold is set.
5. **Payment, currency, tax, and invoicing policies are deferred.** No payment provider is selected. Rules that depend on those policies stay Pending Decision, and a late payment never creates an oversold order whatever is later decided.
6. **The phase is a consolidated planning baseline, not an approved one.** The decision register holds 63 decisions: 12 selected and awaiting formal approval, 20 partially resolved, 11 deferred, and 20 unresolved. [Section 40](#40-business-analysis-completion-assessment) assesses which modules are ready for the Software Requirements Specification and what blocks commercial launch.

The document also contains 8 state models, 12 decision tables, 19 cross-domain invariants, 21 exception cases, and 90 validation scenarios.

This document does not authorize implementation. Version 1.1 was prepared together with BA-001 Version 1.2 and BA-002 to BA-004 Version 1.1. No formal approval by the Business Owner is recorded for any of the five documents, and no customer research has taken place.

---

## 4. Document Purpose

| This document does | This document does not |
|---|---|
| State what must be true from a business perspective | Describe how it will be implemented |
| Classify each rule as confirmed, derived, selected, proposed, or pending | Approve selected or proposed rules, or resolve open decisions |
| Trace each rule to decisions and requirements | Create functional or non-functional requirements |
| Describe state models and decision tables conceptually | Define database tables, status values, interfaces, or permissions |
| Give business-level validation scenarios | Provide executable tests |
| Assess the business analysis phase and its readiness for the next phase | Declare the phase approved |

It is the foundation for the Software Requirements Specification, domain modeling, data design, state machines, workflows, validation, authorization, exception handling, and both automated and business acceptance testing.

**A business rule and a business requirement are different things.** A requirement (BA-002) says what the business needs the platform to do. A rule says what must hold while it does so. BR-INV-005 requires that overselling be prevented; RULE-INV-002 to RULE-INV-005 and RULE-RSV-003 to RULE-RSV-005 say exactly what "not oversold" means.

---

## 5. Business Rule Methodology

### 5.1 How the Rules Were Produced

```mermaid
flowchart LR
    A[Confirmed decisions<br/>DEC-01 to DEC-25] --> D[Rule]
    B[Business principles<br/>BP-01 to BP-17] --> D
    C[Business requirements<br/>180 in BA-002] --> D
    S[Project-owner selections<br/>SEL-01 to SEL-42] --> D
    D --> E{What supports it?}
    E -->|A confirmed source states it| F[Confirmed]
    E -->|A confirmed source implies it| G[Derived]
    E -->|The project owner selected it,<br/>approval is pending| K[Selected]
    E -->|Recommended, or its source<br/>is only proposed| H[Proposed]
    E -->|Needs a business decision| I[Pending Decision]
    F --> J[State models, decision tables,<br/>invariants, validation scenarios]
    G --> J
    K --> J
    H --> J
    I --> J
```

1. Each of the 180 business requirements, 25 confirmed decisions, 17 business principles, and 42 project-owner selections was read for what it obliges the business to hold true.
2. Each obligation was written as one rule: atomic, testable, and free of implementation.
3. Each rule was classified by the status of its sources, not by how sensible it appears.
4. Where a rule needs a figure or a policy the business has not set, the rule says so and names the decision. Nothing was filled in.
5. Rules were then checked against each other through the state models, decision tables, invariants, and scenarios.
6. In Version 1.1 every rule was read again against the selections of Checkpoints A, B, and C. A rule moved to Selected only where a selection states it or directly implies it, and the selection is cited. A rule that a selection leaves open stayed Proposed or Pending Decision.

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
- "Online stock" means stock in the online allocation. The store's own stock, the physical retail allocation, is outside the platform's stock record.
- "Sensitive operation" means an operation for which approval and execution are separated ([DT-12](#3412-dt-12-sensitive-administrative-actions)).
- Target release follows the first requirement cited as a rule's source.
- Illustrative figures are marked as examples. They are not proposals.

---

## 6. Business Rule Classification

| Classification | Test applied | What it permits |
|---|---|---|
| **Confirmed** | A decision (DEC), a principle (BP), or a requirement whose status in BA-002 is Confirmed states the rule directly. | May be relied on in later phases. |
| **Derived** | The rule is not stated, but a confirmed source cannot be satisfied without it. The derivation and any remaining assumption are given. | May be relied on, subject to the stated assumption. The business should confirm the derivation. |
| **Selected** | The project owner selected the policy at Checkpoint A, B, or C, and the rule states that selection or follows directly from it. The selection is cited as a source. | May be used as the planning baseline for later phases. It is **not approved**: the Business Owner may still change it, and work based on it carries that risk. |
| **Proposed** | The rule is a recommendation, or its only sources are requirements whose status is Proposed. | Must not be treated as approved or selected. Needs business approval. |
| **Pending Decision** | The rule's content depends on an unresolved business decision. | Cannot be specified further until the decision is made. |

Five safeguards were applied mechanically. Every Confirmed and Derived rule cites at least one confirmed source; a selection does not count as one. Every Selected rule cites the selection it rests on. Every Pending Decision rule cites the decision it waits for. No rule's open-decision column names a decision that the register records as selected. No rule was promoted because its requirement is a Must Have: priority is not approval.

**Order of authority.** Where sources differ, an explicit project-owner selection prevails over an earlier proposal, a confirmed decision prevails over a derived constraint, and nothing proposed or assumed is raised to Selected or Confirmed without a source that says so.

A rule may be Confirmed or Selected and still carry an open decision. RULE-CAT-007 is confirmed, because product information must be bilingual, yet which fields that covers is undecided (UBD-41). The rule stands; its reach is not yet fixed.

---

## 7. Business Rule Register

### 7.1 Summary

| Classification | Rules | Share |
|---|---|---|
| Confirmed | 96 | 29% |
| Derived | 94 | 28% |
| Selected | 44 | 13% |
| Proposed | 58 | 18% |
| Pending Decision | 39 | 12% |
| **Total** | **331** | **100%** |

| Target release | Rules |
|---|---|
| R1 | 321 |
| R2 | 10 |

| Violation outcome | Rules |
|---|---|
| Refused | 130 |
| Blocked | 89 |
| Exception | 43 |
| Audit finding | 30 |
| Held | 39 |

**Change since Version 1.0.**

| Classification | Version 1.0 | Version 1.1 | Change |
|---|---|---|---|
| Confirmed | 96 | 96 | 0 |
| Derived | 93 | 94 | +1 |
| Selected | — | 44 | +44 |
| Proposed | 73 | 58 | -15 |
| Pending Decision | 59 | 39 | -20 |
| **Total** | **321** | **331** | **+10** |

72 rules were revised and 10 were added. No rule was removed, and no identifier was renumbered or reused. 37 of the revised rules changed classification: 20 from Pending Decision to Selected; 16 from Proposed to Selected; 1 from Pending Decision to Proposed. The added rules are 1 Derived, 8 Selected, 1 Pending Decision.

### 7.2 Rules by Domain and Classification

Owners are those proposed in BA-002 and BA-003 for the corresponding requirements. None is confirmed (UBD-27).

| Domain | Prefix | Section | Proposed owner | Confirmed | Derived | Selected | Proposed | Pending Decision | Total |
|---|---|---|---|---|---|---|---|---|---|
| Product and Catalog | `RULE-CAT` | 8 | Administrator (STK-02) | 3 | 5 | 1 | 2 | 1 | 12 |
| Product Variant and SKU | `RULE-SKU` | 9 | Administrator (STK-02) | 4 | 4 | 1 | 3 | 0 | 12 |
| Pricing | `RULE-PRI` | 10 | Business Owner (STK-01) | 7 | 6 | 0 | 1 | 2 | 16 |
| Currency Conversion | `RULE-CUR` | 11 | Accountant (STK-05) | 7 | 5 | 0 | 1 | 5 | 18 |
| Inventory | `RULE-INV` | 12 | Inventory Manager (STK-03) | 10 | 7 | 4 | 3 | 1 | 25 |
| Inventory Reservation | `RULE-RSV` | 13 | Inventory Manager (STK-03) | 4 | 6 | 4 | 1 | 2 | 17 |
| Customer Account | `RULE-CUS` | 14 | Customer Support Representative (STK-06) | 4 | 2 | 4 | 2 | 1 | 13 |
| Guest Customer | `RULE-GST` | 15 | Customer Support Representative (STK-06) | 4 | 2 | 1 | 1 | 2 | 10 |
| Shopping Cart | `RULE-CART` | 16 | Business Owner (STK-01) | 2 | 4 | 1 | 3 | 1 | 11 |
| Checkout | `RULE-CHK` | 17 | Business Owner (STK-01) | 6 | 6 | 1 | 1 | 1 | 15 |
| Order Management | `RULE-ORD` | 18 | Order Manager (STK-04) | 10 | 3 | 0 | 2 | 1 | 16 |
| Payment | `RULE-PAY` | 19 | Accountant (STK-05) | 6 | 8 | 1 | 2 | 3 | 20 |
| Delivery | `RULE-DLV` | 20 | Order Manager (STK-04) | 4 | 3 | 4 | 2 | 2 | 15 |
| Store Pickup | `RULE-PUP` | 21 | Order Manager (STK-04) | 4 | 3 | 4 | 0 | 2 | 13 |
| Cancellation | `RULE-CAN` | 22 | Order Manager (STK-04) | 3 | 4 | 4 | 0 | 0 | 11 |
| Return | `RULE-RET` | 23 | Customer Support Representative (STK-06) | 0 | 3 | 3 | 1 | 1 | 8 |
| Refund | `RULE-REF` | 23 | Accountant (STK-05) | 3 | 4 | 1 | 3 | 3 | 14 |
| Supplier and Goods Receiving | `RULE-SUP` | 24 | Inventory Manager (STK-03) | 1 | 3 | 0 | 5 | 1 | 10 |
| Promotion and Discount | `RULE-PRM` | 25 | Business Owner (STK-01) | 0 | 1 | 0 | 4 | 1 | 6 |
| Localization | `RULE-LOC` | 26 | Business Owner (STK-01) | 4 | 2 | 3 | 4 | 0 | 13 |
| Staff Authorization | `RULE-AUT` | 27 | Business Owner (STK-01) | 4 | 2 | 4 | 5 | 1 | 16 |
| Audit and Accountability | `RULE-AUD` | 28 | Business Owner (STK-01) | 2 | 3 | 0 | 3 | 1 | 9 |
| Customer Notification | `RULE-NOT` | 29 | Customer Support Representative (STK-06) | 4 | 2 | 1 | 4 | 1 | 12 |
| Financial Reconciliation | `RULE-FIN` | 30 | Accountant (STK-05) | 0 | 3 | 0 | 4 | 4 | 11 |
| Data Integrity and Historical Record | `RULE-DAT` | 31 | Business Owner (STK-01) | 0 | 3 | 2 | 1 | 2 | 8 |
| **Total** | | | | **96** | **94** | **44** | **58** | **39** | **331** |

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
| RULE-CAT-011 | Availability From the Business's Stock Record | Confirmed | R1 | RULE-INV-021 | Blocked | BAC-01 |
| RULE-CAT-012 | Display of Unavailable Products | Selected | R1 | — | Refused | VS-081 |
| RULE-SKU-001 | Every Sellable Item Has a SKU | Confirmed | R1 | — | Blocked | BAC-29 |
| RULE-SKU-002 | SKUs Are Unique | Confirmed | R1 | — | Refused | BAC-29 |
| RULE-SKU-003 | A Product Without Variants Has One SKU | Selected | R1 | — | Blocked | BAC-01, BAC-22, BAC-29 |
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
| RULE-INV-002 | Inventory Cannot Be Oversold | Confirmed | R1 | — | Refused | VS-002, VS-003, VS-010, VS-081 |
| RULE-INV-003 | Available Stock Is Derived | Derived | R1 | — | Blocked | VS-001, VS-075, VS-076 |
| RULE-INV-004 | Sellable Stock Is Never Negative | Derived | R1 | — | Refused | BAC-08, BAC-22 |
| RULE-INV-005 | Reserved Stock Never Exceeds Sellable Stock | Derived | R1 | — | Exception | VS-005 |
| RULE-INV-006 | Inventory Quantity Model | Selected | R1 | — | Blocked | VS-075 |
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
| RULE-INV-017 | Approval of Adjustments | Proposed | R1 | — | Audit finding | BAC-21, BAC-23, BAC-40 |
| RULE-INV-018 | Every Change Is Attributable | Confirmed | R1 | — | Refused | BAC-21 |
| RULE-INV-019 | Reconciliation by Count | Proposed | R1 | — | Exception | VS-080 |
| RULE-INV-020 | Low-Stock Visibility | Proposed | R1 | — | Blocked | BAC-27 |
| RULE-INV-021 | Store Sales Do Not Draw on the Online Allocation | Selected | R1 | — | Exception | VS-080 |
| RULE-INV-022 | Opening Stock | Selected | R1 | RULE-INV-025 | Blocked | BAC-22 |
| RULE-INV-023 | Allocation Transfers | Selected | R1 | — | Refused | VS-079 |
| RULE-INV-024 | Transfers Respect Reservations | Derived | R1 | RULE-INV-002, RULE-INV-005 | Refused | VS-079 |
| RULE-INV-025 | Initial Online Allocation | Pending Decision | R1 | — | Held | BAC-22, BAC-30 |
| RULE-RSV-001 | A Cart Reserves Nothing | Derived | R1 | — | Blocked | VS-014 |
| RULE-RSV-002 | Stock Is Reserved at Order Placement | Confirmed | R1 | — | Refused | BAC-09 |
| RULE-RSV-003 | Availability Is Rechecked at Order Placement | Confirmed | R1 | — | Refused | VS-002 |
| RULE-RSV-004 | Whole Lines Only | Derived | R1 | — | Refused | VS-003 |
| RULE-RSV-005 | Competing Orders | Derived | R1 | RULE-INV-002, RULE-INV-005 | Refused | VS-010 |
| RULE-RSV-006 | A Reservation Ends Exactly Once | Derived | R1 | — | Refused | VS-011, VS-013 |
| RULE-RSV-007 | Cancellation Releases the Reservation | Confirmed | R1 | — | Exception | VS-011, VS-044, VS-076 |
| RULE-RSV-008 | Expiry Releases the Reservation | Confirmed | R1 | — | Exception | VS-015 |
| RULE-RSV-009 | Reservation Expiry Period | Selected | R1 | — | Exception | VS-015, VS-078 |
| RULE-RSV-010 | Reservation After a Failed Payment | Proposed | R1 | RULE-RSV-009 | Exception | VS-042 |
| RULE-RSV-011 | Stock Is Deducted at Handover | Selected | R1 | — | Exception | VS-012, VS-055, VS-077 |
| RULE-RSV-012 | No Double Deduction | Derived | R1 | — | Exception | VS-012, VS-013, VS-077, VS-082 |
| RULE-RSV-013 | Unpaid Orders Reserve Like Paid Orders | Derived | R1 | RULE-RSV-009 | Refused | VS-078 |
| RULE-RSV-014 | Uncollected Pickup Orders | Selected | R1 | — | Exception | VS-056 |
| RULE-RSV-015 | Late Payment Confirmation | Pending Decision | R1 | — | Held | VS-016 |
| RULE-RSV-016 | Goods Returned From a Failed Delivery | Selected | R1 | RULE-RSV-011, RULE-DLV-011 | Exception | VS-082 |
| RULE-RSV-017 | Partial Fulfillment | Pending Decision | R1 | — | Held | BAC-15 |
| RULE-CUS-001 | Registration and Sign-In | Confirmed | R1 | — | Blocked | BAC-05 |
| RULE-CUS-002 | One Account per Identifier | Selected | R1 | — | Refused | BAC-04, BAC-05 |
| RULE-CUS-003 | Verification of Contact Details | Pending Decision | R1 | — | Held | BAC-04, BAC-05 |
| RULE-CUS-004 | Only the Account Holder Uses the Account | Confirmed | R1 | — | Refused | BAC-05, BAC-32 |
| RULE-CUS-005 | Account Recovery | Proposed | R1 | — | Refused | BAC-05, BAC-32 |
| RULE-CUS-006 | Addresses Belong to One Account | Derived | R1 | — | Refused | BAC-05, BAC-32 |
| RULE-CUS-007 | Profile Changes Do Not Alter Orders | Derived | R1 | RULE-ORD-006 | Refused | BAC-05, BAC-14 |
| RULE-CUS-008 | Order History Is Private | Confirmed | R1 | — | Refused | BAC-05, BAC-06 |
| RULE-CUS-009 | Account Closure | Proposed | R1 | — | Refused | BAC-14, BAC-32 |
| RULE-CUS-010 | Personal Information Is Limited | Confirmed | R1 | — | Audit finding | BAC-32 |
| RULE-CUS-011 | Reviews Only From Verified Purchasers | Selected | R2 | — | Refused | By inspection |
| RULE-CUS-012 | Published Customer Policies | Selected | R1 | — | Blocked | BAC-33 |
| RULE-CUS-013 | Customer Support Channels | Selected | R1 | — | Blocked | BAC-28 |
| RULE-GST-001 | Purchase Without an Account | Confirmed | R1 | — | Blocked | BAC-04 |
| RULE-GST-002 | Only Necessary Details | Confirmed | R1 | — | Blocked | VS-017 |
| RULE-GST-003 | Guest Orders Are Full Orders | Derived | R1 | — | Blocked | BAC-04, BAC-14 |
| RULE-GST-004 | A Guest Sees Only Their Own Order | Confirmed | R1 | — | Refused | BAC-06 |
| RULE-GST-005 | An Order Reference Alone Is Not Enough | Derived | R1 | RULE-GST-006 | Refused | VS-087 |
| RULE-GST-006 | Guest Verification Method | Selected | R1 | — | Refused | VS-087 |
| RULE-GST-007 | Guest Communication | Confirmed | R1 | — | Blocked | BAC-04, BAC-25 |
| RULE-GST-008 | Guest Requests | Proposed | R1 | RULE-GST-006 | Refused | BAC-04, BAC-28 |
| RULE-GST-009 | Guest Data Retention | Pending Decision | R1 | — | Held | BAC-32 |
| RULE-GST-010 | Guest Orders and Later Accounts | Pending Decision | R1 | — | Held | BAC-05, BAC-06 |
| RULE-CART-001 | Collecting Several Products | Confirmed | R1 | — | Blocked | BAC-07 |
| RULE-CART-002 | Only Purchasable Items | Derived | R1 | RULE-CAT-004, RULE-CAT-008 | Refused | BAC-01 |
| RULE-CART-003 | A Cart Line Is One SKU | Derived | R1 | — | Refused | BAC-01 |
| RULE-CART-004 | One Line per SKU | Proposed | R1 | — | Blocked | BAC-07 |
| RULE-CART-005 | Valid Quantities | Proposed | R1 | — | Refused | BAC-07 |
| RULE-CART-006 | Quantity Against Availability | Proposed | R1 | RULE-CART-007 | Refused | BAC-01, BAC-08 |
| RULE-CART-007 | A Cart Is Not a Commitment | Derived | R1 | — | Blocked | VS-014 |
| RULE-CART-008 | Carts Reflect Current Conditions | Derived | R1 | RULE-PRI-006, RULE-RSV-003 | Blocked | VS-088 |
| RULE-CART-009 | Cart Amounts State Their Currency | Confirmed | R1 | — | Blocked | BAC-03, BAC-26 |
| RULE-CART-010 | Cart Persistence and Expiry | Selected | R1 | — | Blocked | VS-088 |
| RULE-CART-011 | Guest and Registered Carts | Pending Decision | R1 | — | Held | BAC-07 |
| RULE-CHK-001 | Guest or Registered Checkout | Confirmed | R1 | — | Blocked | VS-017 |
| RULE-CHK-002 | Contact Details Are Required | Proposed | R1 | — | Refused | BAC-04, BAC-10 |
| RULE-CHK-003 | Delivery Orders Need an Address | Derived | R1 | — | Refused | VS-022 |
| RULE-CHK-004 | Delivery Only Within the Service Area | Selected | R1 | — | Refused | VS-022 |
| RULE-CHK-005 | Pickup Orders Need a Pickup Location | Derived | R1 | — | Refused | BAC-16 |
| RULE-CHK-006 | One Fulfillment Method per Order | Confirmed | R1 | — | Refused | BAC-10 |
| RULE-CHK-007 | Payment Method Must Suit the Fulfillment Method | Confirmed | R1 | — | Refused | VS-018, VS-019 |
| RULE-CHK-008 | Prices and Stock Are Verified at Placement | Confirmed | R1 | — | Refused | BAC-08, BAC-13 |
| RULE-CHK-009 | The Total Is Shown Before Confirmation | Confirmed | R1 | — | Refused | VS-023 |
| RULE-CHK-010 | The Delivery Charge Is Known Before Confirmation | Derived | R1 | — | Refused | BAC-07 |
| RULE-CHK-011 | One Attempt, One Order | Derived | R1 | — | Refused | VS-020 |
| RULE-CHK-012 | Customer Agreement to Terms | Pending Decision | R1 | RULE-CUS-012 | Held | BAC-32, BAC-33 |
| RULE-CHK-013 | Interrupted Checkout | Derived | R1 | RULE-CART-010 | Blocked | VS-021 |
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
| RULE-PAY-011 | Payment Retry | Proposed | R1 | RULE-RSV-009 | Refused | BAC-12 |
| RULE-PAY-012 | Pending Payment | Derived | R1 | — | Refused | VS-039 |
| RULE-PAY-013 | Expired Payment | Selected | R1 | RULE-RSV-009 | Exception | BAC-09, BAC-12 |
| RULE-PAY-014 | Cash on Delivery Is Paid When Collected | Confirmed | R1 | — | Refused | VS-043 |
| RULE-PAY-015 | Pay at Pickup Is Paid Before Handover | Derived | R1 | — | Refused | VS-054 |
| RULE-PAY-016 | Offline Collections Are Recorded by the Collector | Proposed | R1 | — | Exception | BAC-26 |
| RULE-PAY-017 | Online-Paid Orders Are Released Only When Paid | Derived | R1 | — | Refused | VS-048 |
| RULE-PAY-018 | Payment Reversals | Pending Decision | R1 | — | Held | BAC-26 |
| RULE-PAY-019 | Provider Capabilities | Pending Decision | R1 | — | Held | BAC-11, BAC-19 |
| RULE-PAY-020 | Financial Traceability | Confirmed | R1 | — | Audit finding | BAC-26 |
| RULE-DLV-001 | Home Delivery | Confirmed | R1 | — | Blocked | BAC-15 |
| RULE-DLV-002 | Delivery Service Area | Selected | R1 | RULE-CHK-004 | Refused | BAC-15 |
| RULE-DLV-003 | Delivery Preparation | Confirmed | R1 | — | Refused | BAC-15 |
| RULE-DLV-004 | Packing | Proposed | R1 | — | Blocked | BAC-15 |
| RULE-DLV-005 | Delivery Assignment | Selected | R1 | — | Refused | BAC-15 |
| RULE-DLV-006 | Dispatch Eligibility | Derived | R1 | — | Refused | VS-048, VS-049 |
| RULE-DLV-007 | Delivery Progress | Confirmed | R1 | — | Blocked | BAC-15 |
| RULE-DLV-008 | Delivery Confirmation | Confirmed | R1 | — | Refused | VS-050 |
| RULE-DLV-009 | Cash Is Collected at Handover | Derived | R1 | — | Exception | VS-043 |
| RULE-DLV-010 | Cash Handover | Proposed | R1 | — | Exception | BAC-26 |
| RULE-DLV-011 | Failed Delivery | Selected | R1 | — | Exception | VS-051 |
| RULE-DLV-012 | Delivery Rescheduling | Pending Decision | R1 | RULE-DLV-011 | Held | BAC-17 |
| RULE-DLV-013 | Returned Packages | Derived | R1 | — | Refused | VS-051 |
| RULE-DLV-014 | Delivery Party | Pending Decision | R1 | — | Held | BAC-15, BAC-26 |
| RULE-DLV-015 | Delivery Time Estimates | Selected | R1 | — | Blocked | VS-083 |
| RULE-PUP-001 | In-Store Pickup | Confirmed | R1 | — | Blocked | BAC-16 |
| RULE-PUP-002 | Pickup Location | Pending Decision | R1 | — | Held | BAC-16 |
| RULE-PUP-003 | Pickup Preparation | Confirmed | R1 | — | Blocked | BAC-16 |
| RULE-PUP-004 | Ready for Pickup | Derived | R1 | — | Refused | VS-052 |
| RULE-PUP-005 | Ready-for-Pickup Notification | Confirmed | R1 | — | Exception | VS-052 |
| RULE-PUP-006 | The Collector Is Verified | Derived | R1 | RULE-PUP-007 | Refused | VS-053 |
| RULE-PUP-007 | Pickup Verification Method | Selected | R1 | — | Refused | VS-053 |
| RULE-PUP-008 | Online-Paid Pickup | Derived | R1 | — | Refused | BAC-12 |
| RULE-PUP-009 | Pickup Completion | Confirmed | R1 | — | Refused | VS-054, VS-055 |
| RULE-PUP-010 | Uncollected Orders | Selected | R1 | — | Exception | VS-056 |
| RULE-PUP-011 | Who Hands Over | Pending Decision | R1 | — | Held | BAC-16 |
| RULE-PUP-012 | Readiness Time Estimates | Selected | R1 | — | Blocked | VS-083 |
| RULE-PUP-013 | A Pickup Code Is Not a Credential | Selected | R1 | — | Refused | VS-084 |
| RULE-CAN-001 | Orders Can Be Cancelled | Confirmed | R1 | RULE-CAN-002 | Blocked | BAC-18 |
| RULE-CAN-002 | Cancellation Policy | Selected | R1 | — | Refused | VS-085, VS-086 |
| RULE-CAN-003 | Cancelling an Unpaid Order | Derived | R1 | RULE-CAN-002 | Blocked | VS-044 |
| RULE-CAN-004 | Cancelling a Paid Order | Confirmed | R1 | — | Exception | VS-045 |
| RULE-CAN-005 | Cancellation Does Not Pay a Refund | Derived | R1 | — | Refused | VS-045 |
| RULE-CAN-006 | Delivered and Collected Orders Are Not Cancelled | Derived | R1 | — | Refused | VS-046 |
| RULE-CAN-007 | Cancelling a Dispatched Order | Selected | R1 | — | Refused | VS-086 |
| RULE-CAN-008 | Cancellations Are Recorded | Derived | R1 | — | Audit finding | VS-047 |
| RULE-CAN-009 | Cancellation Notification | Confirmed | R1 | — | Exception | VS-047 |
| RULE-CAN-010 | Cancelling Before Handover | Selected | R1 | RULE-RSV-011 | Blocked | BAC-09, BAC-18, BAC-38 |
| RULE-CAN-011 | A Request Is Not a Cancellation | Selected | R1 | RULE-CAN-002 | Blocked | VS-085 |
| RULE-RET-001 | Return Requests Are Recorded | Selected | R1 | — | Blocked | BAC-39 |
| RULE-RET-002 | Return Eligibility | Pending Decision | R1 | — | Held | BAC-33 |
| RULE-RET-003 | Return Decisions Are Recorded | Proposed | R1 | — | Audit finding | BAC-19, BAC-33 |
| RULE-RET-004 | Returns Relate to Delivered Goods | Derived | R1 | — | Refused | BAC-14, BAC-16, BAC-21 |
| RULE-RET-005 | Inspection of Returned Goods | Selected | R1 | — | Blocked | BAC-39 |
| RULE-RET-006 | Classification of Returned Goods | Derived | R1 | — | Refused | BAC-21 |
| RULE-RET-007 | A Return Is Not a Refund | Derived | R1 | — | Refused | BAC-19 |
| RULE-RET-008 | Return History | Selected | R1 | — | Blocked | BAC-19 |
| RULE-REF-001 | Refunds Need Approval | Confirmed | R1 | — | Refused | VS-057, VS-058 |
| RULE-REF-002 | Approval and Processing Are Separate | Selected | R1 | RULE-AUT-007 | Audit finding | VS-067 |
| RULE-REF-003 | Refund Approval Authority | Pending Decision | R1 | RULE-REF-002 | Held | BAC-23 |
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
| RULE-LOC-008 | Default Language | Selected | R1 | — | Blocked | VS-089 |
| RULE-LOC-009 | Currency Presentation | Proposed | R1 | — | Blocked | BAC-03 |
| RULE-LOC-010 | Local Contact and Address Forms | Proposed | R1 | — | Blocked | BAC-10 |
| RULE-LOC-011 | Administration Dashboard Language | Selected | R1 | — | Blocked | BAC-36 |
| RULE-LOC-012 | Content Ownership | Selected | R1 | — | Blocked | BAC-02 |
| RULE-LOC-013 | Khmer Text Display | Proposed | R1 | — | Blocked | BAC-02 |
| RULE-AUT-001 | Role-Based Access | Confirmed | R1 | — | Refused | BAC-23 |
| RULE-AUT-002 | Individual Staff Accounts | Derived | R1 | — | Audit finding | BAC-21, BAC-24 |
| RULE-AUT-003 | Access Is Approved Before It Is Granted | Proposed | R1 | — | Audit finding | BAC-23 |
| RULE-AUT-004 | Access Is Removed Promptly | Proposed | R1 | — | Audit finding | BAC-23 |
| RULE-AUT-005 | Sensitive Operations Need Authorization | Confirmed | R1 | — | Refused | BAC-23 |
| RULE-AUT-006 | No Self-Approval | Selected | R1 | — | Audit finding | VS-090 |
| RULE-AUT-007 | Compensating Review | Selected | R1 | — | Audit finding | VS-067 |
| RULE-AUT-008 | Administering Accounts Is Not Approving | Proposed | R1 | — | Audit finding | BAC-23 |
| RULE-AUT-009 | Reconciliation Is Separate From Collection | Proposed | R1 | — | Audit finding | BAC-26, BAC-40 |
| RULE-AUT-010 | Sensitive Information Is Restricted | Confirmed | R1 | — | Refused | VS-066 |
| RULE-AUT-011 | Unauthorized Attempts | Derived | R1 | — | Audit finding | VS-032, VS-036, VS-058, VS-064 |
| RULE-AUT-012 | Role Assignments | Pending Decision | R1 | — | Held | BAC-23, BAC-40 |
| RULE-AUT-013 | Business Settings | Confirmed | R1 | — | Refused | BAC-24 |
| RULE-AUT-014 | Access to Audit Records | Proposed | R1 | — | Audit finding | BAC-24, BAC-40 |
| RULE-AUT-015 | Sensitive Operations Record Three People | Selected | R1 | RULE-AUT-006 | Audit finding | VS-090 |
| RULE-AUT-016 | Launch Approval | Selected | R1 | — | Blocked | BAC-31 |
| RULE-AUD-001 | Administrative Actions Are Recorded | Confirmed | R1 | — | Audit finding | VS-065 |
| RULE-AUD-002 | What the Record Contains | Proposed | R1 | — | Audit finding | BAC-24 |
| RULE-AUD-003 | Reasons for Sensitive Actions | Proposed | R1 | — | Refused | BAC-21, BAC-23 |
| RULE-AUD-004 | Approvals Are Recorded | Derived | R1 | — | Audit finding | BAC-19, BAC-23 |
| RULE-AUD-005 | The Record Cannot Be Altered | Confirmed | R1 | — | Refused | VS-065 |
| RULE-AUD-006 | Audit Records Do Not Over-Expose | Derived | R1 | — | Audit finding | BAC-32 |
| RULE-AUD-007 | Audit Review | Proposed | R1 | — | Audit finding | BAC-24, BAC-40 |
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
| RULE-NOT-010 | Notification Channels | Selected | R1 | — | Blocked | BAC-25 |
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
| RULE-DAT-005 | Migrated Data Is Validated | Selected | R1 | — | Blocked | BAC-29 |
| RULE-DAT-006 | Historical Data Migration | Selected | R1 | — | Blocked | By inspection |
| RULE-DAT-007 | Record Retention | Pending Decision | R1 | — | Held | BAC-14 |
| RULE-DAT-008 | Financial Figures Are Consistent | Derived | R1 | — | Exception | VS-071 |

### 7.4 Changes in Version 1.1

Every rule revised or added in Version 1.1 is listed. A rule not listed is word for word as in Version 1.0. "Selections cited" names the project-owner selections the revised rule refers to.

| Rule | Name | Change | Version 1.0 | Version 1.1 | Selections cited |
|---|---|---|---|---|---|
| RULE-CAT-002 | Category Before Publication | Sources updated; Basis updated | Derived | Derived | SEL-21 |
| RULE-CAT-011 | Availability From the Business's Stock Record | Statement revised; Basis updated; Open decisions updated | Confirmed | Confirmed | — |
| RULE-CAT-012 | Display of Unavailable Products | Reclassified; Statement revised; Sources updated; Basis updated | Proposed | Selected | SEL-23 |
| RULE-SKU-003 | A Product Without Variants Has One SKU | Reclassified; Sources updated; Basis updated | Proposed | Selected | SEL-06 |
| RULE-PRI-012 | Delivery Charge | Basis updated | Pending Decision | Pending Decision | SEL-13 |
| RULE-PRI-013 | Tax | Basis updated | Pending Decision | Pending Decision | SEL-38 |
| RULE-INV-001 | Single Inventory Location | Basis updated | Confirmed | Confirmed | SEL-04 |
| RULE-INV-002 | Inventory Cannot Be Oversold | Statement revised; Open decisions updated | Confirmed | Confirmed | — |
| RULE-INV-003 | Available Stock Is Derived | Statement revised; Sources updated; Basis updated | Derived | Derived | SEL-04 |
| RULE-INV-006 | Inventory Quantity Model | Reclassified; Statement revised; Sources updated; Basis updated; Open decisions updated | Proposed | Selected | SEL-04 |
| RULE-INV-008 | Quantities Agree With Movements | Open decisions updated | Derived | Derived | — |
| RULE-INV-017 | Approval of Adjustments | Reclassified; Renamed (was "Review of Adjustments"); Statement revised; Sources updated; Basis updated; Violation outcome updated | Pending Decision | Proposed | SEL-10 |
| RULE-INV-019 | Reconciliation by Count | Statement revised; Basis updated; Open decisions updated | Proposed | Proposed | SEL-03 |
| RULE-INV-021 | Store Sales Do Not Draw on the Online Allocation | Reclassified; Renamed (was "Store Sales Are Reflected in Online Stock"); Statement revised; Sources updated; Basis updated; Open decisions updated; Violation outcome updated | Pending Decision | Selected | SEL-04 |
| RULE-INV-022 | Opening Stock | Reclassified; Statement revised; Sources updated; Basis updated; Open decisions updated | Proposed | Selected | SEL-05 |
| RULE-RSV-002 | Stock Is Reserved at Order Placement | Sources updated; Basis updated | Confirmed | Confirmed | SEL-07 |
| RULE-RSV-009 | Reservation Expiry Period | Reclassified; Statement revised; Sources updated; Basis updated; Open decisions updated; Violation outcome updated | Pending Decision | Selected | SEL-08 |
| RULE-RSV-010 | Reservation After a Failed Payment | Basis updated; Open decisions updated | Proposed | Proposed | SEL-42 |
| RULE-RSV-011 | Stock Is Deducted at Handover | Reclassified; Statement revised; Sources updated; Basis updated; Open decisions updated; Violation outcome updated | Proposed | Selected | SEL-09 |
| RULE-RSV-013 | Unpaid Orders Reserve Like Paid Orders | Basis updated; Open decisions updated | Derived | Derived | — |
| RULE-RSV-014 | Uncollected Pickup Orders | Reclassified; Statement revised; Sources updated; Basis updated; Open decisions updated; Violation outcome updated | Pending Decision | Selected | SEL-17, SEL-18 |
| RULE-RSV-015 | Late Payment Confirmation | Statement revised; Basis updated | Pending Decision | Pending Decision | SEL-42 |
| RULE-RSV-016 | Goods Returned From a Failed Delivery | Reclassified; Statement revised; Sources updated; Basis updated; Open decisions updated | Proposed | Selected | SEL-19, SEL-09 |
| RULE-CUS-002 | One Account per Identifier | Reclassified; Statement revised; Sources updated; Basis updated; Open decisions updated | Proposed | Selected | SEL-30 |
| RULE-GST-004 | A Guest Sees Only Their Own Order | Open decisions updated | Confirmed | Confirmed | — |
| RULE-GST-005 | An Order Reference Alone Is Not Enough | Basis updated; Open decisions updated | Derived | Derived | — |
| RULE-GST-006 | Guest Verification Method | Reclassified; Statement revised; Sources updated; Basis updated; Open decisions updated; Violation outcome updated | Pending Decision | Selected | SEL-29 |
| RULE-GST-008 | Guest Requests | Basis updated; Open decisions updated | Proposed | Proposed | — |
| RULE-GST-010 | Guest Orders and Later Accounts | Basis updated; Open decisions updated | Pending Decision | Pending Decision | — |
| RULE-CART-010 | Cart Persistence and Expiry | Reclassified; Statement revised; Sources updated; Basis updated; Violation outcome updated | Pending Decision | Selected | SEL-37 |
| RULE-CHK-004 | Delivery Only Within the Service Area | Reclassified; Statement revised; Sources updated; Basis updated; Violation outcome updated | Pending Decision | Selected | SEL-12 |
| RULE-CHK-012 | Customer Agreement to Terms | Basis updated | Pending Decision | Pending Decision | — |
| RULE-CHK-013 | Interrupted Checkout | Basis updated; Open decisions updated | Derived | Derived | — |
| RULE-PAY-011 | Payment Retry | Basis updated; Open decisions updated | Proposed | Proposed | SEL-42 |
| RULE-PAY-013 | Expired Payment | Reclassified; Statement revised; Sources updated; Basis updated; Open decisions updated; Violation outcome updated | Pending Decision | Selected | SEL-08 |
| RULE-DLV-002 | Delivery Service Area | Reclassified; Statement revised; Sources updated; Basis updated; Violation outcome updated | Pending Decision | Selected | SEL-12 |
| RULE-DLV-005 | Delivery Assignment | Reclassified; Statement revised; Sources updated; Basis updated | Proposed | Selected | SEL-11, SEL-14 |
| RULE-DLV-008 | Delivery Confirmation | Statement revised; Sources updated; Basis updated | Confirmed | Confirmed | SEL-15 |
| RULE-DLV-011 | Failed Delivery | Reclassified; Statement revised; Sources updated; Basis updated; Open decisions updated; Violation outcome updated | Pending Decision | Selected | SEL-19 |
| RULE-DLV-012 | Delivery Rescheduling | Statement revised; Basis updated | Pending Decision | Pending Decision | — |
| RULE-DLV-013 | Returned Packages | Statement revised; Sources updated | Derived | Derived | SEL-19 |
| RULE-DLV-014 | Delivery Party | Statement revised; Basis updated; Open decisions updated | Pending Decision | Pending Decision | SEL-11 |
| RULE-DLV-015 | Delivery Time Estimates | Reclassified; Statement revised; Sources updated; Basis updated; Open decisions updated; Violation outcome updated | Pending Decision | Selected | SEL-20 |
| RULE-PUP-006 | The Collector Is Verified | Basis updated; Open decisions updated | Derived | Derived | — |
| RULE-PUP-007 | Pickup Verification Method | Reclassified; Statement revised; Sources updated; Basis updated; Open decisions updated; Violation outcome updated | Pending Decision | Selected | SEL-16 |
| RULE-PUP-010 | Uncollected Orders | Reclassified; Statement revised; Sources updated; Basis updated; Open decisions updated; Violation outcome updated | Pending Decision | Selected | SEL-17, SEL-18 |
| RULE-PUP-011 | Who Hands Over | Statement revised; Basis updated | Pending Decision | Pending Decision | — |
| RULE-PUP-012 | Readiness Time Estimates | Reclassified; Statement revised; Sources updated; Basis updated; Open decisions updated; Violation outcome updated | Pending Decision | Selected | SEL-20 |
| RULE-CAN-001 | Orders Can Be Cancelled | Basis updated; Open decisions updated | Confirmed | Confirmed | — |
| RULE-CAN-002 | Cancellation Policy | Reclassified; Statement revised; Sources updated; Basis updated; Open decisions updated; Violation outcome updated | Pending Decision | Selected | SEL-25 |
| RULE-CAN-003 | Cancelling an Unpaid Order | Basis updated; Open decisions updated | Derived | Derived | — |
| RULE-CAN-007 | Cancelling a Dispatched Order | Reclassified; Statement revised; Sources updated; Basis updated; Open decisions updated; Violation outcome updated | Pending Decision | Selected | SEL-25, SEL-19 |
| RULE-CAN-010 | Cancelling Before Handover | Reclassified; Sources updated; Basis updated; Open decisions updated | Proposed | Selected | SEL-09 |
| RULE-RET-001 | Return Requests Are Recorded | Reclassified; Sources updated; Basis updated | Proposed | Selected | SEL-26 |
| RULE-RET-002 | Return Eligibility | Basis updated | Pending Decision | Pending Decision | SEL-27 |
| RULE-RET-005 | Inspection of Returned Goods | Reclassified; Sources updated; Basis updated | Proposed | Selected | SEL-26, SEL-28 |
| RULE-RET-008 | Return History | Reclassified; Sources updated; Basis updated | Proposed | Selected | SEL-26 |
| RULE-REF-002 | Approval and Processing Are Separate | Reclassified; Statement revised; Sources updated; Basis updated | Proposed | Selected | SEL-10, SEL-02 |
| RULE-REF-003 | Refund Approval Authority | Basis updated | Pending Decision | Pending Decision | — |
| RULE-LOC-008 | Default Language | Reclassified; Statement revised; Sources updated; Basis updated; Open decisions updated; Violation outcome updated | Pending Decision | Selected | SEL-33 |
| RULE-LOC-011 | Administration Dashboard Language | Reclassified; Statement revised; Sources updated; Basis updated; Open decisions updated; Violation outcome updated | Pending Decision | Selected | SEL-34 |
| RULE-LOC-012 | Content Ownership | Reclassified; Statement revised; Sources updated; Basis updated; Violation outcome updated | Pending Decision | Selected | SEL-24 |
| RULE-AUT-006 | No Self-Approval | Reclassified; Statement revised; Sources updated; Basis updated; Open decisions updated | Proposed | Selected | SEL-10, SEL-02 |
| RULE-AUT-007 | Compensating Review | Reclassified; Statement revised; Sources updated; Basis updated; Open decisions updated | Proposed | Selected | SEL-10 |
| RULE-AUT-012 | Role Assignments | Statement revised; Basis updated | Pending Decision | Pending Decision | SEL-02 |
| RULE-AUT-014 | Access to Audit Records | Basis updated | Proposed | Proposed | — |
| RULE-AUD-007 | Audit Review | Basis updated | Proposed | Proposed | — |
| RULE-NOT-010 | Notification Channels | Reclassified; Statement revised; Sources updated; Basis updated; Violation outcome updated | Pending Decision | Selected | SEL-32 |
| RULE-FIN-009 | Tax and Invoices | Basis updated | Pending Decision | Pending Decision | SEL-38 |
| RULE-DAT-005 | Migrated Data Is Validated | Reclassified; Statement revised; Sources updated; Basis updated | Proposed | Selected | SEL-39, SEL-05 |
| RULE-DAT-006 | Historical Data Migration | Reclassified; Statement revised; Sources updated; Basis updated; Violation outcome updated | Pending Decision | Selected | SEL-39 |
| RULE-DAT-003 | Preservation Is Not Indefinite Retention of Personal Information | Basis updated | Pending Decision | Pending Decision | — |
| RULE-INV-023 | Allocation Transfers | New in Version 1.1 | — | Selected | SEL-04 |
| RULE-INV-024 | Transfers Respect Reservations | New in Version 1.1 | — | Derived | — |
| RULE-INV-025 | Initial Online Allocation | New in Version 1.1 | — | Pending Decision | — |
| RULE-CUS-011 | Reviews Only From Verified Purchasers | New in Version 1.1 | — | Selected | SEL-22 |
| RULE-CUS-012 | Published Customer Policies | New in Version 1.1 | — | Selected | SEL-40 |
| RULE-CUS-013 | Customer Support Channels | New in Version 1.1 | — | Selected | SEL-31 |
| RULE-PUP-013 | A Pickup Code Is Not a Credential | New in Version 1.1 | — | Selected | SEL-16 |
| RULE-CAN-011 | A Request Is Not a Cancellation | New in Version 1.1 | — | Selected | SEL-25 |
| RULE-AUT-015 | Sensitive Operations Record Three People | New in Version 1.1 | — | Selected | SEL-10 |
| RULE-AUT-016 | Launch Approval | New in Version 1.1 | — | Selected | SEL-41 |

---

## 8. Product and Catalog Rules

### 8.1 Rules

Proposed owner: Administrator (STK-02). 12 rules: 3 confirmed, 5 derived, 1 selected, 2 proposed, 1 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-CAT-001 | One Product Record | Each product sold online has exactly one authoritative record, maintained in one place. | Confirmed | BR-CAT-001, BP-01 | Stated by the source. | — |
| RULE-CAT-002 | Category Before Publication | A product must belong to at least one category before it is published. | Derived | BR-CAT-002, SEL-21 | Customers browse by category, and BAC-29 expects every product on sale to have one. The business configures its own categories (SEL-21). The initial set is not settled. | UBD-31 |
| RULE-CAT-003 | Publication Controls Visibility | Customers see a product only while it is published. Authorized staff decide when it is published and withdrawn. | Proposed | BR-CAT-007 | Restates a requirement that is still Proposed in BA-002. | — |
| RULE-CAT-004 | Published Is Not Purchasable | Publication and purchase eligibility are separate. A published SKU can be ordered only while it is active, has a USD price, and has available stock. | Derived | BR-CAT-005, BR-CAT-007, BR-INV-005 | Follows from showing availability from the stock record and never overselling. See DT-02. | — |
| RULE-CAT-005 | Minimum Information Before Publication | A product may be published only when it holds the minimum information the business has approved. | Pending Decision | BR-CAT-007, BR-CAT-006 | The minimum is not defined. No mandatory attributes are assumed for categories that are not yet known. | UBD-41, UBD-31 |
| RULE-CAT-006 | Product Images | A published product is presented with at least one image. | Proposed | BR-CAT-006 | The requirement is Proposed. The number and kind of images are not set. | UBD-41 |
| RULE-CAT-007 | Bilingual Product Information | Customer-facing information of a published product exists in Khmer and in English. | Confirmed | BR-CAT-008, DEC-06 | Which fields count as customer-facing depends on the approved minimum. | UBD-41, UBD-50 |
| RULE-CAT-008 | Withdrawal From Sale | Staff can withdraw a product or SKU from sale without deleting it. A withdrawn item cannot be added to a cart or ordered. Orders already placed for it are unaffected. | Derived | BR-ORD-007, BR-CAT-007 | Placed orders keep their own record of what was bought, so withdrawal cannot reach back into them. | — |
| RULE-CAT-009 | No Deletion of Referenced Products | A product or SKU that appears in any order, stock movement, payment, or refund record is never permanently deleted. It is archived. | Derived | BR-ORD-006, BR-ORD-007, BR-INV-006, BP-06 | Deleting it would break records the business must keep and retrieve. A product with no such history may be deleted. | — |
| RULE-CAT-010 | Archived Products | An archived product is neither visible to customers nor purchasable, and stays readable wherever historical records refer to it. | Derived | BR-ORD-006, BP-06 | Consequence of RULE-CAT-009. | — |
| RULE-CAT-011 | Availability From the Business's Stock Record | The availability shown to customers is taken only from the business's own record of online stock. | Confirmed | BR-CAT-005, BP-01 | Under the selected allocation model the record is that of the online allocation (RULE-INV-021). | — |
| RULE-CAT-012 | Display of Unavailable Products | A published product with no available online stock remains visible, carries an out-of-stock indicator, and cannot be ordered. | Selected | BR-CAT-011, BR-CAT-005, SEL-23 | Selected at Checkpoint C. Version 1.0 proposed the same position. | — |

### 8.2 Published, Purchasable, Withdrawn, and Archived

These four conditions are often confused. They are distinct.

| Condition | Visible to customers | Can be ordered | Appears in past orders | Can be deleted |
|---|---|---|---|---|
| Not yet published | No | No | Not applicable | Yes, if it has no history (RULE-CAT-009) |
| Published and purchasable | Yes | Yes | Yes | No, once it has history |
| Published, not purchasable (no available stock) | Yes, with an out-of-stock indicator (RULE-CAT-012, selected) | No | Yes | No, once it has history |
| Withdrawn from sale | No | No | Yes | No, once it has history |
| Archived | No | No | Yes | No |

**Permanent deletion.** A product or SKU that appears in an order, stock movement, payment, or refund must not be deleted, because the business must keep and be able to read those records (BR-ORD-006, BR-INV-006). A product created in error, with no such history, may be deleted.

**Required product information.** The business configures its own categories (SEL-21), and the initial set is not settled (UBD-31), so no mandatory attributes are set here. BA-002 BAC-29 expects every product on sale to have a unique SKU, a USD price, a category, an image, and the agreed information in both languages. The agreed information is undecided (UBD-41). Khmer and English content is maintained by an authorized catalog administrator (RULE-LOC-012).

---

## 9. Product Variant and SKU Rules

### 9.1 Rules

Proposed owner: Administrator (STK-02). 12 rules: 4 confirmed, 4 derived, 1 selected, 3 proposed, 0 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-SKU-001 | Every Sellable Item Has a SKU | Every item that can be sold carries a SKU. | Confirmed | BR-CAT-004, BP-02 | Stated by the source. | UBD-06 |
| RULE-SKU-002 | SKUs Are Unique | No two sellable items carry the same SKU. | Confirmed | BR-CAT-004 | Stated by the source. | UBD-06 |
| RULE-SKU-003 | A Product Without Variants Has One SKU | A product with no variants is sold as a single stock-tracked SKU. Stock, price, and order lines always attach to a SKU, never to a product directly. | Selected | BR-CAT-003, BR-CAT-004, BR-INV-002, SEL-06 | A unique SKU for every sellable product or variant was selected at Checkpoint A. That stock, price, and order lines attach to the SKU is the reading of that selection made here, and the business should confirm it when it approves the selection. How it is represented is not decided here. | — |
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
| Position | A unique SKU for every sellable product or variant was selected at Checkpoint A (SEL-06). RULE-SKU-003 is therefore **Selected**, pending formal approval. That stock, price, and order lines attach to the SKU and never to the product is the reading of the selection made here, and the business should confirm it. How it is represented in data is not decided here. |

---

## 10. Pricing Rules

### 10.1 Rules

Proposed owner: Business Owner (STK-01). 16 rules: 7 confirmed, 6 derived, 0 selected, 1 proposed, 2 pending decision.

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
| RULE-PRI-012 | Delivery Charge | A delivery order carries the delivery charge set by the approved delivery pricing. A pickup order carries no delivery charge. | Pending Decision | BR-SAL-008, BR-FUL-001 | Delivery pricing is undecided (SEL-13). Delivery is not assumed to be free, and no fee is assumed. | UBD-14 |
| RULE-PRI-013 | Tax | Whether prices include tax, which taxes apply, and how tax appears in the total follow the approved tax treatment. | Pending Decision | BR-SAL-008 | Deferred by the project owner (SEL-38). No rate or treatment is assumed, and tax is not assumed to be nil. | UBD-22 |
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
| Delivery charge | The amount charged for delivering the order. Nil for pickup. The pricing is undecided (SEL-13), and delivery is not assumed to be free. | RULE-PRI-012 |
| Tax | Any tax the business must charge or show. The treatment is deferred (SEL-38). | RULE-PRI-013 |
| Order total | Order subtotal, less discount, plus delivery charge, plus tax where applicable. The amount the customer agrees to pay. | RULE-PRI-011 |
| Amount paid | The sum of payments verified or collected for the order. | RULE-PRI-015 |
| Amount refunded | The sum of refunds completed for the order. | RULE-PRI-015 |
| Outstanding amount | Order total less amount paid. Never less than zero. | RULE-PRI-015 |
| Refundable amount | Amount paid, less refunds completed, less refunds approved or in process. | RULE-REF-005 |

### 10.3 Illustrative Calculation

**Example only.** The prices and the delivery charge are invented to show the arithmetic. They are not proposed prices or fees. Tax is left out because its treatment is deferred (UBD-22); it is not assumed to be nil.

| Step | Calculation | Amount |
|---|---|---|
| Line 1 subtotal | USD 12.50 × 2 units | USD 25.00 |
| Line 2 subtotal | USD 4.00 × 3 units | USD 12.00 |
| Order subtotal | 25.00 + 12.00 | USD 37.00 |
| Discount | None in Release 1 | USD 0.00 |
| Delivery charge | Hypothetical | USD 1.50 |
| Tax | Treatment deferred | Not shown |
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

Proposed owner: Accountant (STK-05). 18 rules: 7 confirmed, 5 derived, 0 selected, 1 proposed, 5 pending decision.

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

The transaction currency, the settlement currency, the exchange rate source and its updates, rounding, and the refund currency are all deferred by the project owner (SEL-42). Nothing in this section selects any of them.

A customer might view a price in KHR, place the order in USD, pay through a provider that charges in USD, and have the business receive settlement in USD, while a cash-on-delivery customer pays the same order value in KHR notes. Every one of those amounts must state its currency and, where it was converted, the rate applied.

### 11.3 Illustrative Conversion

**Example only.** The exchange rates below are **hypothetical**, chosen to make the arithmetic easy to follow. They are not actual, current, or proposed rates. No rounding is applied, because the rounding rule is deferred (UBD-09).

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

**Refunds.** If that order were refunded after the rate changed, the customer could be owed KHR 50,000, or the KHR equivalent of USD 12.50 at the new rate, which is KHR 51,250. The two differ. Which applies is deferred (RULE-CUR-015, UBD-21).

---

## 12. Inventory Rules

### 12.1 Rules

Proposed owner: Inventory Manager (STK-03). 25 rules: 10 confirmed, 7 derived, 4 selected, 3 proposed, 1 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-INV-001 | Single Inventory Location | All stock sold through the platform is held and managed at one inventory location. | Confirmed | BR-INV-001, DEC-05 | The online allocation is a quantity within this one location (SEL-04). It is not a second warehouse. | UBD-32 |
| RULE-INV-002 | Inventory Cannot Be Oversold | The business never accepts an order for more units of a SKU than are available online. | Confirmed | BR-INV-005, BP-03 | Stated by the source. | — |
| RULE-INV-003 | Available Stock Is Derived | Available online stock is sellable online stock less reserved online stock. It is always calculated from those two quantities and is never maintained as a separate figure. | Derived | BR-INV-003, SEL-04 | The business must be able to tell stock that can still be sold from stock already committed. A separately kept figure could drift from the two it depends on. The project owner stated the same calculation at Checkpoint A. | — |
| RULE-INV-004 | Sellable Stock Is Never Negative | The sellable quantity of a SKU is never less than zero. | Derived | BR-INV-002, BR-INV-005 | A negative quantity cannot match a physical quantity. | — |
| RULE-INV-005 | Reserved Stock Never Exceeds Sellable Stock | The reserved quantity of a SKU never exceeds its sellable quantity, so available stock is never negative. | Derived | BR-INV-003, BR-INV-005 | Otherwise the business would have committed units it does not hold. | — |
| RULE-INV-006 | Inventory Quantity Model | Every unit the business holds belongs either to the physical retail allocation or to the online allocation. Within the online allocation a unit is sellable, damaged, or returned awaiting inspection. Reserved online stock is part of sellable online stock, not an addition to it. | Selected | BR-INV-002, BR-INV-009, BR-INV-010, BR-INV-014, SEL-04 | The model selected at Checkpoint A, set out in Section 12.2. Version 1.0 proposed the same quantities without the two allocations. No allocation quantity is assumed. | UBD-61 |
| RULE-INV-007 | Every Stock Change Is a Recorded Movement | Every change to a stock quantity is recorded as a movement stating what changed, by how much, why, when, and by whom. | Confirmed | BR-INV-006, BP-12, DEC-22 | Stated by the source. | — |
| RULE-INV-008 | Quantities Agree With Movements | For every SKU, each recorded quantity equals the approved opening quantity plus and minus all movements recorded since. | Derived | BR-INV-006, BR-MIG-006 | If it did not, some change would be unexplained. | — |
| RULE-INV-009 | Movements Are Never Altered | A recorded movement is never changed or deleted. A mistake is corrected by a further recorded movement. | Derived | BR-INV-006, BP-12 | Altering history would destroy the traceability the record exists to give. | — |
| RULE-INV-010 | Stock Changes Need a Reason | No stock quantity changes without a stated business reason. | Confirmed | BR-INV-006 | Stated by the source. | — |
| RULE-INV-011 | Goods Receiving Increases Sellable Stock | Received goods are added to sellable stock only after their quantity and condition have been verified. Units found damaged are recorded as damaged stock. | Confirmed | BR-INV-007, BR-INV-009 | Stated by the source. | — |
| RULE-INV-012 | Damaged Stock Is Not Sellable | Damaged stock is recorded separately and is never available for sale. | Confirmed | BR-INV-009, BP-13 | Stated by the source. | — |
| RULE-INV-013 | Returned Stock Awaits Inspection | Returned goods are held apart from sellable stock until staff have assessed them. | Confirmed | BR-INV-010, BP-13 | Stated by the source. | UBD-20 |
| RULE-INV-014 | Returned Stock Becomes Sellable Only by Decision | Returned or recovered goods re-enter sellable stock only through a recorded staff decision, never automatically. | Confirmed | BR-RET-006, BP-13 | Stated by the source. | — |
| RULE-INV-015 | Adjustments Are Authorized and Explained | Only authorized staff may adjust a stock quantity, and every adjustment states its reason. | Confirmed | BR-SEC-009, BR-INV-008 | Who is authorized is undecided. | UBD-45 |
| RULE-INV-016 | Adjustments Respect Reservations | A reduction that would leave sellable stock below reserved stock is applied only together with identifying the orders whose reservations can no longer be met. Those orders are handled as exceptions. | Derived | BR-INV-005, BR-INV-003 | The goods are physically missing, so the record must be corrected, but RULE-INV-005 must still hold afterwards. | — |
| RULE-INV-017 | Approval of Adjustments | A stock adjustment is approved by a person other than the one who carries it out, under the oversight of the Business Owner. | Proposed | BR-SEC-002, BR-SEC-009, BR-INV-008, SEL-10 | Separate approval and execution of sensitive operations was selected at Checkpoint A. Treating a stock adjustment as a sensitive operation is proposed, not selected. Nobody is appointed to approve, and no approval threshold is assumed. | UBD-45 |
| RULE-INV-018 | Every Change Is Attributable | Every inventory change is attributable to a named staff member or to an identified order. | Confirmed | BR-INV-013 | Stated by the source. | — |
| RULE-INV-019 | Reconciliation by Count | Recorded online stock is compared with a physical count of the online allocation, and differences are corrected only through recorded adjustments. | Proposed | BR-INV-012 | The requirement is Proposed. How often counts are made is not defined. The store keeps paper or manual records (SEL-03), so a count is the only check on the allocation. | UBD-61, UBD-45 |
| RULE-INV-020 | Low-Stock Visibility | Staff can see which SKUs are at or below the level the business has set for them. | Proposed | BR-INV-011 | The levels are for the business to set. None is assumed. | — |
| RULE-INV-021 | Store Sales Do Not Draw on the Online Allocation | The store sells from the physical retail allocation, and the platform sells from the online allocation. A store sale does not reduce online stock. | Selected | BR-INV-014, SEL-04 | Restated in Version 1.1. Version 1.0 required store sales to be reflected in online stock by an approved method, and no method was selected. The separate online allocation was selected at Checkpoint A (Section 12.4). How online stock is kept physically apart is not decided. | UBD-61, UBD-47 |
| RULE-INV-022 | Opening Stock | The movement history of every SKU begins with an opening quantity that has been physically counted and verified before it is imported. | Selected | BR-MIG-006, BR-MIG-005, SEL-05 | Selected at Checkpoint A. How much of the counted stock is placed in the online allocation is not decided (RULE-INV-025). | UBD-61 |
| RULE-INV-023 | Allocation Transfers | Units move between the physical retail allocation and the online allocation only by a recorded transfer that states the SKU, the quantity, the reason, and who requested it and who carried it out. | Selected | BR-INV-016, BR-INV-006, SEL-04 | Follows from the selected allocation model. Who may request a transfer and who approves it are undecided. BA-003 SOD-08. | UBD-61 |
| RULE-INV-024 | Transfers Respect Reservations | A transfer out of the online allocation never takes reserved units, and never leaves sellable online stock below reserved online stock. | Derived | BR-INV-005, BP-03, BR-INV-016 | Otherwise an order already placed would lose its stock, which is overselling (RULE-INV-002, RULE-INV-005). | — |
| RULE-INV-025 | Initial Online Allocation | The quantity of each SKU placed in the online allocation at opening follows the business's decision. | Pending Decision | BR-MIG-006, BR-INV-014 | Not decided. No quantity or proportion is assumed. | UBD-61 |

### 12.2 Inventory Quantity Model

The model below was **selected** by the project owner at Checkpoint A (SEL-04, RULE-INV-006) and is pending formal approval. It gives every unit of stock exactly one place. It introduces no second warehouse and no POS: both allocations are held at the single inventory location (RULE-INV-001).

| Quantity | Business meaning | Maintained or derived |
|---|---|---|
| **Physical stock** | Every unit of a SKU that the business holds at the inventory location, in either allocation and in any condition. | Known by counting. The platform does not record the store's part of it. |
| **Physical retail allocation** | Units set aside for sale over the counter. The store sells them and records the sales in its own paper or manual records (SEL-03). | Outside the platform's stock record. It changes in the platform's view only through an allocation transfer. |
| **Online allocation** | Units set aside for sale through the platform. | Derived: sellable online + damaged + returned awaiting inspection. |
| **Sellable online stock** | Online units fit for sale. Includes units reserved for orders. | Maintained. Changed only by recorded movements. |
| **Reserved online stock** | Sellable online units committed to orders that have been placed and not yet handed over, cancelled, or expired. | Maintained. Changed only by reservations being created, consumed, or released. |
| **Available online stock** | Units a new order can still take. | **Derived: sellable online − reserved online.** Never maintained separately (RULE-INV-003). |
| **Damaged stock** | Online units not fit for sale. | Maintained. Never part of sellable online stock. |
| **Returned stock awaiting inspection** | Units that have come back and have not been inspected and classified. | Maintained. Never part of sellable online stock. |

```mermaid
flowchart TB
    P[Physical stock<br/>single inventory location]
    P --> PR[Physical retail allocation<br/>sold by the store, outside the platform record]
    P --> ON[Online allocation]
    ON --> S[Sellable online stock]
    ON --> D[Damaged stock]
    ON --> R[Returned stock<br/>awaiting inspection]
    S --> RS[Reserved online stock]
    S --> AV[Available online stock<br/>= sellable online − reserved online]
    PR <-->|Recorded allocation transfer only| ON
```

**Why available online stock is derived.** From a business point of view there is one question, "how many can I still sell online?", and it has one answer: what is fit to sell, less what is already promised. If availability were kept as its own figure, it could disagree with the two facts it depends on, and the business would have no way of knowing which was right.

**Illustration.** The quantities are those the project owner used to state the model. They are examples, not targets, and no allocation quantity is assumed for any product.

| Situation | Sellable online | Reserved online | Available online |
|---|---|---|---|
| Starting position | 30 | 5 | 25 |
| The reservation of five units is cancelled instead | 30 | 0 | 30 |
| The five reserved units are dispatched or collected instead | 25 | 0 | 25 |

Cancelling the reservation frees five units and moves no goods. Dispatch or collection removes five units from sellable online stock and ends the reservation in the same event, so available online stock is 25 before and 25 after.

**The quantities must always satisfy:**

- sellable online ≥ 0, damaged ≥ 0, returned awaiting inspection ≥ 0 (RULE-INV-004);
- 0 ≤ reserved online ≤ sellable online (RULE-INV-005);
- available online = sellable online − reserved online ≥ 0 (RULE-INV-003);
- each maintained quantity = opening quantity ± the movements recorded since (RULE-INV-008);
- each unit is in one allocation only, and moves between them only by a recorded transfer (RULE-INV-006, RULE-INV-023).

**What is not decided (UBD-61).** How much of each SKU is placed in the online allocation at opening, who may request and who approves a transfer, and how online stock is kept physically identifiable. No quantity or proportion is assumed (RULE-INV-025).

### 12.3 Stock Movements

A stock movement is the record of one change to a maintained quantity. Each movement states the SKU, the quantity, the reason, the time, and the named person or identified order that caused it (RULE-INV-007, RULE-INV-018). Movements are never altered (RULE-INV-009).

| Business event | Effect on sellable online | Effect on reserved online | Effect on damaged | Effect on returned awaiting inspection | Rules |
|---|---|---|---|---|---|
| Opening stock counted, verified, and imported | Set | — | Set | — | RULE-INV-022, RULE-INV-025 |
| Goods received, sound | Increase | — | — | — | RULE-INV-011 |
| Goods received, damaged | — | — | Increase | — | RULE-INV-011, RULE-INV-012 |
| Order placed | — | Increase | — | — | RULE-RSV-002 |
| Order cancelled or expired before handover | — | Decrease | — | — | RULE-RSV-007, RULE-RSV-008 |
| Handover: delivery dispatch or confirmed pickup collection (selected deduction event) | Decrease | Decrease | — | — | RULE-RSV-011 |
| Stock found damaged | Decrease | — | Increase | — | RULE-INV-012 |
| Goods returned by a customer | — | — | — | Increase | RULE-INV-013 |
| Goods back from a failed delivery | — | — | — | Increase | RULE-RSV-016, RULE-DLV-013 |
| Failed delivery sent out again without the goods having come back | — | — | — | — | RULE-RSV-016 |
| Returned goods assessed as sellable | Increase | — | — | Decrease | RULE-INV-014, RULE-RET-006 |
| Returned goods assessed as damaged | — | — | Increase | Decrease | RULE-RET-006 |
| Adjustment after a count | Increase or decrease | — | — | — | RULE-INV-015, RULE-INV-016 |
| Transfer from the physical retail allocation into the online allocation | Increase | — | — | — | RULE-INV-023 |
| Transfer out of the online allocation to the physical retail allocation | Decrease, never below reserved | — | — | — | RULE-INV-023, RULE-INV-024 |
| Sale over the counter from the physical retail allocation | — | — | — | — | RULE-INV-021 |

Creating and releasing a reservation changes what is available without any goods moving. Only the handover row removes goods and ends a reservation together. That is how the model avoids deducting stock twice (RULE-RSV-012). A store sale changes nothing in the platform's record, because the store sells from its own allocation.

### 12.4 Physical Retail Inventory Synchronization

**The situation.** The platform has no POS (DEC-15), and the physical store continues to sell over the counter, keeping paper or manual records (SEL-03). If the store sold from the stock the platform offers, the platform's figure would be too high until someone corrected it, and RULE-INV-002 would be at risk.

**Selected approach (SEL-04).** The store and the online channel use **separate stock allocations within the single inventory location**. In Version 1.0 this was the principal unresolved decision, classified as critical to launch (UBD-01). It is now selected by the project owner and pending formal approval by the Business Owner. Version 1.0 assumed that store and online sales share stock (BA-001 ASM-10); that assumption is superseded.

| Aspect | Under the selected approach |
|---|---|
| Source of inventory authority | The platform's record is the authority for the online allocation. The store's stock is outside the platform. |
| Staff responsibilities | The Inventory Manager records each transfer between the store's stock and the online allocation. Store Staff do not sell from the online allocation. All responsibilities are proposed (BA-003). |
| Stock updates | A store sale needs no update in the platform (RULE-INV-021). Each transfer in or out of the online allocation is a recorded movement with a reason (RULE-INV-023). |
| Protection of placed orders | A transfer out never takes reserved units (RULE-INV-024). |
| Reconciliation | Counts of the online allocation, compared with the record; differences corrected only by recorded adjustments (RULE-INV-019). |
| Overselling risk | Lowest of the approaches considered, provided online stock is kept physically or procedurally apart. The remaining risk is allocation drift: goods taken from the online allocation without a transfer (BA-001 RSK-23, EXC-20). |
| Still to be decided | Opening allocation quantities, who requests and approves transfers, and how online stock is kept identifiable (UBD-61); what Store Staff are responsible for (UBD-47); who approves adjustments (UBD-45). |

**Decision history.** BA-002 Version 1.0 set out three approaches and Version 1.0 of this document compared them without selecting one. The comparison is kept as a record of what was considered and as possible future directions. The approaches not selected are not rules.

| Aspect | Shared inventory with manual updates — not selected | Separate online inventory allocation — **selected (SEL-04)** | Existing retail system integration — not selected |
|---|---|---|---|
| Source of inventory authority | The platform's record, corrected by staff for store sales. Between corrections, the shelf is the truth and the record lags. | The platform's record is the authority for the allocated quantity. The store's stock is outside the platform. | An existing system for store sales; the platform for online reservations. Which prevails on disagreement would have to be agreed. |
| Stock update requirements | Every store sale reduces sellable stock by an attributed movement, at an agreed frequency. | Each transfer in or out of the allocation is a movement. Store sales need no update. | Each store sale reaches the platform without staff action. |
| Reconciliation requirements | Frequent counts, since every missed update is an error. | Counts of the allocated stock only. Transfers are reconciled against movements. | Periodic comparison of the two records, and a count when they disagree. |
| Overselling risk | Highest. Online stock is wrong from each store sale until it is recorded. | Lowest, provided the allocation is kept apart. | Low once working. Depends on how quickly and reliably updates arrive. |
| Operational failure scenarios | An update is forgotten or delayed in a busy period. A sale is recorded twice. The last unit is sold in the store while an online order for it is being placed. | Staff sell from the allocation to serve a customer in the store. Stock sits unsold in one channel while the other runs out. | The connection fails unnoticed. The two records use different item identifiers. |
| Why it was or was not selected | Not selected. | Selected by the project owner at Checkpoint A. | Not selected. The business keeps paper or manual records and has no such system (SEL-03). It remains a possible later expansion. |

Goods set aside for a pickup order are reserved and, under the selected deduction rule, still in sellable online stock until collected. They must be physically kept where the store will not sell them (RC-02).

---


## 13. Inventory Reservation Rules

### 13.1 Rules

Proposed owner: Inventory Manager (STK-03). 17 rules: 4 confirmed, 6 derived, 4 selected, 1 proposed, 2 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-RSV-001 | A Cart Reserves Nothing | Adding an item to a cart does not reserve stock. | Derived | BR-INV-004 | BR-INV-004 fixes reservation at order placement, so nothing earlier reserves. | — |
| RULE-RSV-002 | Stock Is Reserved at Order Placement | When an order is placed, stock is reserved for each of its lines. | Confirmed | BR-INV-004, BP-04, SEL-07 | Stated by the sources. The project owner selected the same position at Checkpoint A. | — |
| RULE-RSV-003 | Availability Is Rechecked at Order Placement | Availability is checked again at the moment the order is placed, whatever the customer was shown earlier. | Confirmed | BR-SAL-006, BR-ORD-001 | Stated by the source. | — |
| RULE-RSV-004 | Whole Lines Only | An order is placed only if every line can be reserved in full. | Derived | BR-INV-005, BR-ORD-001 | An order is created only once its stock is verified. Placing part of an order would need a partial fulfillment policy, which does not exist. | UBD-56 |
| RULE-RSV-005 | Competing Orders | When several orders compete for the same units, reservations are granted only while units are available. The total reserved never exceeds sellable stock, however close together the orders arrive. | Derived | BR-INV-005 | Direct consequence of RULE-INV-002 and RULE-INV-005. | — |
| RULE-RSV-006 | A Reservation Ends Exactly Once | A reservation ends in exactly one way, by being consumed or by being released, and ends only once. | Derived | BR-INV-004, BP-05 | Ending it twice would deduct or restore stock twice. | — |
| RULE-RSV-007 | Cancellation Releases the Reservation | Cancelling an order before handover releases its reservations, and the units become available again. | Confirmed | BR-ORD-005, BP-05 | Stated by the source. | — |
| RULE-RSV-008 | Expiry Releases the Reservation | When an order expires, its reservations are released. | Confirmed | BR-INV-004, BP-05 | Stated by the source. | UBD-15 |
| RULE-RSV-009 | Reservation Expiry Period | An unpaid order that is to be paid online holds its stock for 15 minutes from placement and no longer, provided the payment provider can work within that period. The period does not apply automatically to an accepted cash-on-delivery or pay-at-pickup order. | Selected | BR-INV-004, BR-PAY-009, SEL-08 | Selected at Checkpoint A, conditionally. No payment provider is selected, so the condition cannot yet be tested (BA-001 RSK-26). If the provider cannot work within the period, the period returns to the business for decision. | UBD-15, UBD-11 |
| RULE-RSV-010 | Reservation After a Failed Payment | A failed online payment does not by itself release the reservation. It is kept until the order is paid, cancelled, or expires. | Proposed | BR-PAY-009, BR-INV-004 | Recommended so that a customer who retries within the reservation period does not lose the stock (RULE-RSV-009). Payment retry itself is deferred with the payment policies (SEL-42). | UBD-15, UBD-11 |
| RULE-RSV-011 | Stock Is Deducted at Handover | Stock leaves sellable online stock when the goods leave the business's custody: at dispatch for a delivery order, and at confirmed collection for a pickup order. The reservation is consumed in the same event. | Selected | BR-INV-017, BR-INV-004, BR-FUL-007, BR-FUL-011, SEL-09 | Selected at Checkpoint A. Version 1.0 proposed the same event. | — |
| RULE-RSV-012 | No Double Deduction | The units of an order line are deducted from sellable stock once. Consuming a reservation deducts them; nothing else deducts them again. | Derived | BR-INV-002, BR-INV-006 | A second deduction would make recorded stock lower than physical stock. | — |
| RULE-RSV-013 | Unpaid Orders Reserve Like Paid Orders | A cash-on-delivery or pay-at-pickup order reserves stock in the same way as an order paid online. | Derived | BR-INV-004, BR-PAY-002, BR-PAY-003 | BR-INV-004 reserves on placement and makes no exception for payment method. The 15-minute period does not apply automatically to these orders (RULE-RSV-009). How long an accepted order of this kind may hold stock is not set. | UBD-15 |
| RULE-RSV-014 | Uncollected Pickup Orders | A pickup order that has not been collected keeps its reservation until authorized staff have reviewed the order and resolved it. The reservation is not released automatically. | Selected | BR-FUL-013, SEL-17, SEL-18 | Selected at Checkpoint B. No collection deadline applies, so stock stays reserved until staff act (BA-001 RSK-24). | — |
| RULE-RSV-015 | Late Payment Confirmation | A payment verified after its order's reservation has ended never produces an oversold order. The order is restored only if stock can be reserved again. How the payment is otherwise resolved follows the approved policy. | Pending Decision | BR-PAY-004, BR-INV-005 | The policy is deferred with the payment decisions (SEL-42). The constraint that stock is never oversold holds whatever is decided. | UBD-57, UBD-15 |
| RULE-RSV-016 | Goods Returned From a Failed Delivery | Goods that come back from a failed delivery have already been deducted. They re-enter sellable online stock only by a recorded movement after inspection. Goods that are sent out again without having come back are not deducted a second time. | Selected | BR-FUL-012, BR-INV-017, BP-13, SEL-19, SEL-09 | Follows from the selected deduction event (RULE-RSV-011) and the selected failed-delivery procedure (RULE-DLV-011). | UBD-19 |
| RULE-RSV-017 | Partial Fulfillment | An order is fulfilled in full. Fulfilling part of an order is not permitted unless the business approves a policy for it. | Pending Decision | BR-ORD-008 | No policy exists. | UBD-56 |

### 13.2 Reserving Is Not Removing

**Reserving** stock is a promise: the units are still on the shelf, still part of sellable stock, and no longer available to anyone else. **Deducting** stock is a physical fact: the units have left the business. The model keeps them apart so that neither is done twice.

| Question | Position | Status |
|---|---|---|
| Does adding to a cart reserve stock? | No. | Derived (RULE-RSV-001) |
| When is stock reserved? | When the order is placed. | Confirmed (RULE-RSV-002, BR-INV-004); selected to the same effect (SEL-07) |
| How long is it held for an unpaid order that is to be paid online? | 15 minutes, provided the payment provider can work within that period. | **Selected, conditional (RULE-RSV-009, SEL-08).** No provider is selected (UBD-15, UBD-11) |
| How long is it held for an accepted cash-on-delivery or pay-at-pickup order? | The 15-minute period is not applied automatically. No period is set. | Selected as to the exclusion; the period itself is open (UBD-15) |
| When is stock deducted? | At handover: dispatch for delivery, confirmed collection for pickup. | **Selected (RULE-RSV-011, SEL-09)** |
| What ends a reservation? | Consumption at handover, or release on cancellation or expiry. Exactly one of them, once. | Derived (RULE-RSV-006) |

**The alternative to deducting at handover** was to deduct when the order is placed or confirmed. The business would then see stock fall sooner, and a cancelled order would need its stock put back by a second movement. With deduction at handover the record matches the shelf at every moment before the goods leave. Version 1.0 proposed handover; the project owner selected it at Checkpoint A (UBD-55).

**A late payment never creates an oversold order.** If a payment is verified after the reservation has ended, the order is restored only if stock can be reserved again (RULE-RSV-015). How the payment is otherwise resolved is deferred with the payment policies (UBD-57).

### 13.3 Illustrative Inventory Lifecycle

**Example only.** Quantities are invented. All quantities are online stock, and "Physical" here means the online allocation. The example uses the selected deduction event (RULE-RSV-011).

| Step | Event | Sellable online | Reserved online | Available online | Damaged | Returned awaiting inspection | Online allocation |
|---|---|---|---|---|---|---|---|
| 1 | Opening online stock of ten units is counted, verified, and imported | 10 | 0 | 10 | 0 | 0 | 10 |
| 2 | Order A is placed for three units | 10 | 3 | 7 | 0 | 0 | 10 |
| 3 | Order B is placed for two units | 10 | 5 | 5 | 0 | 0 | 10 |
| 4 | Order B is cancelled; its reservation is released | 10 | 3 | 7 | 0 | 0 | 10 |
| 5 | Order A is handed over; its reservation is consumed | 7 | 0 | 7 | 0 | 0 | 7 |
| 6 | Five units are received: four sound, one damaged | 11 | 0 | 11 | 1 | 0 | 12 |
| 7 | One unit of order A is returned by the customer | 11 | 0 | 11 | 1 | 1 | 13 |
| 8 | The returned unit is assessed as sellable | 12 | 0 | 12 | 1 | 0 | 13 |

What the example shows:

- **Step 2.** Reserving three units leaves seven available. Nothing has left the shelf, so sellable online stock and the online allocation are unchanged.
- **Step 4.** A cancellation before handover restores availability without any goods moving.
- **Step 5.** At handover, sellable and reserved both fall by three. Available stock is seven before and seven after. The three units are deducted once.
- **Step 7.** A returned unit raises the online allocation and does not raise available online stock.
- **Step 8.** It becomes available only after it is inspected and classified by a recorded decision.
- **Check.** Ten opening, less three handed over, plus five received, plus one returned, is thirteen units in the online allocation, which equals 12 + 1 + 0.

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

Proposed owner: Customer Support Representative (STK-06). 13 rules: 4 confirmed, 2 derived, 4 selected, 2 proposed, 1 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-CUS-001 | Registration and Sign-In | A customer can create an account and sign in to it. | Confirmed | BR-CUS-001, DEC-10 | Stated by the source. | — |
| RULE-CUS-002 | One Account per Identifier | Each account is identified by an email address that no other account uses, and is protected by a password. | Selected | BR-CUS-001, BR-CUS-003, SEL-30 | Registration by email address and password was selected at Checkpoint C. That an email address identifies one account only is the reading of that selection made here; it prevents duplicate accounts. | — |
| RULE-CUS-003 | Verification of Contact Details | Whether and how a contact detail is verified at registration follows the approved policy. | Pending Decision | BR-CUS-001, BR-CUS-003 | No verification policy is assumed. It depends on the notification channels. | UBD-25 |
| RULE-CUS-004 | Only the Account Holder Uses the Account | An account, and the personal information in it, is accessible only to its holder after they have been authenticated, and to authorized staff. | Confirmed | BR-SEC-003, BR-CUS-001 | The authentication mechanism is not defined here. | — |
| RULE-CUS-005 | Account Recovery | Access to an account is restored only to a person who can show control of a contact detail recorded on it. | Proposed | BR-CUS-001, BR-SEC-003 | The recovery mechanism is not defined here. | UBD-25 |
| RULE-CUS-006 | Addresses Belong to One Account | A saved address belongs to exactly one account and is usable only by that account. | Derived | BR-CUS-006, BR-CUS-005 | Addresses are personal information. | — |
| RULE-CUS-007 | Profile Changes Do Not Alter Orders | A customer may change their own details. A change does not alter any order already placed. | Derived | BR-ORD-007, BR-CUS-010 | Orders keep the details that applied when they were placed (RULE-ORD-006). | — |
| RULE-CUS-008 | Order History Is Private | A registered customer sees their own orders and nobody else's. | Confirmed | BR-SEC-010, BR-CUS-004 | Stated by the source. | — |
| RULE-CUS-009 | Account Closure | A customer account can be closed. Closing it does not delete the orders, payments, or refunds made through it. | Proposed | BR-ORD-006, BR-CUS-005 | What happens to the personal information in a closed account depends on legal obligations. | UBD-29 |
| RULE-CUS-010 | Personal Information Is Limited | Customer personal information is collected only as needed and used only for the business's legitimate purposes. | Confirmed | BR-CUS-005 | Stated by the source. | UBD-29 |
| RULE-CUS-011 | Reviews Only From Verified Purchasers | A product review is accepted only from a registered customer who has bought that product. | Selected | BR-CUS-012, SEL-22 | Selected at Checkpoint C. The release in which reviews are delivered is open, and so are moderation and any time limit on reviewing. | UBD-38, UBD-62 |
| RULE-CUS-012 | Published Customer Policies | The delivery, cancellation, return, and privacy policies are published to customers before the platform begins trading. | Selected | BR-CUS-014, SEL-40 | Selected at Checkpoint C. BA-004 RG-02. The content of the return policy waits on the eligibility period, and legal review of the policies is outstanding. | UBD-20, UBD-29 |
| RULE-CUS-013 | Customer Support Channels | Customers reach the business through a contact form and through the contact channels the business configures. Live chat is not provided. | Selected | BR-CUS-009, SEL-31 | Selected at Checkpoint C. Which contact channels are configured is for the business. | — |

Registration uses an email address and a password (SEL-30, RULE-CUS-002). Authentication, recovery, and verification mechanisms are not defined in this document. RULE-CUS-003 to RULE-CUS-005 state only what must be true whatever mechanism is later chosen.

---

## 15. Guest Customer Rules

### 15.1 Rules

Proposed owner: Customer Support Representative (STK-06). 10 rules: 4 confirmed, 2 derived, 1 selected, 1 proposed, 2 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-GST-001 | Purchase Without an Account | A customer can buy without creating an account. | Confirmed | BR-CUS-002, DEC-10 | Stated by the source. | — |
| RULE-GST-002 | Only Necessary Details | A guest is asked only for the details needed for the order. | Confirmed | BR-SAL-003, BR-CUS-005 | Which details are needed depends on fulfillment method and notification channel. | UBD-25 |
| RULE-GST-003 | Guest Orders Are Full Orders | A guest order has the same reference, records, protections, and rules as a registered customer's order. | Derived | BR-CUS-002, BR-ORD-006 | Nothing in the requirements distinguishes the order itself by how the customer checked out. | — |
| RULE-GST-004 | A Guest Sees Only Their Own Order | A guest can check their own order and nobody else's. | Confirmed | BR-SEC-010, BR-CUS-008 | Stated by the source. | — |
| RULE-GST-005 | An Order Reference Alone Is Not Enough | Order information is never disclosed on presentation of an order reference alone. | Derived | BR-SEC-010, BR-CUS-008 | A reference can be guessed, seen, or shared, so it cannot prove that the order belongs to the person asking. What must be presented with it is stated in RULE-GST-006. | — |
| RULE-GST-006 | Guest Verification Method | A guest views or acts on an order only after giving the order reference and showing, through a secure mechanism, that they control a contact detail recorded on that order. | Selected | BR-CUS-008, SEL-29 | Selected at Checkpoint C as a policy. The mechanism is not finalized and is a design matter. | — |
| RULE-GST-007 | Guest Communication | A guest is contacted about their order through the contact details given at checkout, in the language they chose. | Confirmed | BR-CUS-007, BR-CUS-003 | Stated by the source. | UBD-25 |
| RULE-GST-008 | Guest Requests | A guest can ask to cancel, return, or be refunded on the same terms as a registered customer, after the same verification as for viewing the order. | Proposed | BR-CUS-009, BR-CUS-002 | Staff apply the same check before acting for a guest (RULE-GST-006). | — |
| RULE-GST-009 | Guest Data Retention | How long a guest's personal information is kept follows the approved retention policy. | Pending Decision | BR-CUS-005 | No period is assumed. | UBD-29 |
| RULE-GST-010 | Guest Orders and Later Accounts | A guest order is not attached to a registered account unless the business approves a policy for it. | Pending Decision | BR-CUS-004, BR-CUS-008 | BA-004 RG-04 is proposed for consideration in Release 2. It is not an approved feature. Attaching an order needs proof that it belongs to the account holder. | UBD-58 |

### 15.2 Guest Order Privacy

A guest has no account to sign in to, so the question is what proves that an order is theirs. An order reference does not: it appears in messages, may be read out or shared, and may be guessable. RULE-GST-005 therefore rules out disclosure on a reference alone.

**Selected policy (SEL-29).** A guest gives the order reference and shows, through a secure mechanism, that they control a contact detail recorded on that order (RULE-GST-006). The selection is a policy. The mechanism is not finalized; it is a design matter for the next phase, and no mechanism is assumed here.

**Linking guest orders to an account** (BA-004 RG-04) is proposed for consideration in Release 2. It is not an approved feature. RULE-GST-010 holds the position until the business decides: nothing is attached automatically. Attaching an order on the strength of a matching contact detail alone would let whoever controls that detail see the order, so the same verification applies.

---


## 16. Shopping Cart Rules

### 16.1 Rules

Proposed owner: Business Owner (STK-01). 11 rules: 2 confirmed, 4 derived, 1 selected, 3 proposed, 1 pending decision.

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
| RULE-CART-010 | Cart Persistence and Expiry | A cart is kept across interrupted sessions. Keeping it guarantees nothing: not stock, price, exchange rate, delivery charge, or promotion. | Selected | BR-SAL-013, BR-SAL-002, SEL-37 | Selected at Checkpoint C. No retention period is set, and none is assumed. | UBD-58 |
| RULE-CART-011 | Guest and Registered Carts | A guest's cart and a registered customer's cart obey the same rules. What happens to a guest's cart when the customer signs in follows the approved policy. | Pending Decision | BR-SAL-002 | Not defined. | UBD-58 |

### 16.2 Interrupted Purchases

BA-004 RG-03 asked what a customer finds on returning to an unfinished purchase. **Selected policy (SEL-37):** the cart is kept across interrupted sessions (RULE-CART-010). Keeping it guarantees nothing. A cart never holds stock or a price (RULE-CART-007), a kept cart is brought up to date when it is shown again (RULE-CART-008), and an unconfirmed checkout leaves no order, reservation, or charge behind (RULE-CHK-013). No retention period is set (UBD-58).

---


## 17. Checkout Rules

### 17.1 Rules

Proposed owner: Business Owner (STK-01). 15 rules: 6 confirmed, 6 derived, 1 selected, 1 proposed, 1 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-CHK-001 | Guest or Registered Checkout | A customer can check out as a guest or with a registered account. | Confirmed | BR-SAL-003, BR-SAL-004, DEC-10 | Stated by the source. | — |
| RULE-CHK-002 | Contact Details Are Required | An order is not placed without the contact details needed to fulfill and support it, given in a form used in Cambodia. | Proposed | BR-CUS-003, BR-LOC-007 | Both requirements are Proposed. Which details are required depends on the notification channels. | UBD-25 |
| RULE-CHK-003 | Delivery Orders Need an Address | A delivery order is not placed without a delivery address. | Derived | BR-FUL-001, BR-CUS-006 | The business cannot deliver to an unknown place. | — |
| RULE-CHK-004 | Delivery Only Within the Service Area | A delivery order is placed only for an address within the delivery service area, which is Phnom Penh initially. | Selected | BR-FUL-001, BR-SAL-009, SEL-12 | Selected at Checkpoint B. How the boundary of the area is described, and how an address is tested against it, are not decided. | UBD-13 |
| RULE-CHK-005 | Pickup Orders Need a Pickup Location | A pickup order identifies the pickup location at which the customer will collect. | Derived | BR-FUL-002 | The customer and staff must both know where. Which locations exist is undecided. | UBD-32 |
| RULE-CHK-006 | One Fulfillment Method per Order | The customer chooses exactly one fulfillment method for each order: home delivery or in-store pickup. | Confirmed | BR-SAL-009, DEC-11 | Stated by the source. | — |
| RULE-CHK-007 | Payment Method Must Suit the Fulfillment Method | The customer is offered only the payment methods approved for the chosen fulfillment method. An order with any other combination is not placed. | Confirmed | BR-SAL-010, DEC-12, DEC-13 | See DT-01. | — |
| RULE-CHK-008 | Prices and Stock Are Verified at Placement | An order is placed only after its prices and its stock have been verified at that moment. | Confirmed | BR-ORD-001, BR-SAL-006 | Stated by the source. | — |
| RULE-CHK-009 | The Total Is Shown Before Confirmation | Before confirming, the customer sees the full amount to pay, what it is made up of, and its currency. The order placed matches it exactly. | Confirmed | BR-SAL-008 | Stated by the source. | UBD-22 |
| RULE-CHK-010 | The Delivery Charge Is Known Before Confirmation | The delivery charge for the order is determined and shown before the customer confirms. | Derived | BR-SAL-008 | It is a component of the total the customer must see. | UBD-14 |
| RULE-CHK-011 | One Attempt, One Order | One purchase attempt creates at most one order, however many times it is submitted. | Derived | BR-PAY-007, BR-SAL-011 | A second order from the same attempt would reserve stock twice and could charge the customer twice. | — |
| RULE-CHK-012 | Customer Agreement to Terms | Whether the customer must accept terms or policies before placing an order follows legal requirements and the approved policies. | Pending Decision | BR-CUS-005, BR-RET-002 | Depends on legal obligations. The policies themselves are to be published before launch (RULE-CUS-012). | UBD-29 |
| RULE-CHK-013 | Interrupted Checkout | A checkout that is abandoned or interrupted before the customer confirms creates no order, no reservation, and no charge. | Derived | BR-ORD-001 | An order exists only once the customer confirms it. The cart itself is kept (RULE-CART-010). | — |
| RULE-CHK-014 | Failed Checkout | When an order cannot be placed, the customer is told why, and no partial order, reservation, or charge remains. | Derived | BR-ORD-001, BR-INV-004 | Anything left behind would be stock or money held for an order that does not exist. | — |
| RULE-CHK-015 | Explicit Customer Confirmation | An order is placed only by the customer's explicit confirmation. | Confirmed | BR-ORD-001 | Stated by the source. | — |

### 17.2 Fulfillment and Payment Combinations

The combinations are **Confirmed** (DEC-12, DEC-13). They are set out as decision table [DT-01](#341-dt-01-fulfillment-and-payment-method-eligibility). What remains open is not which combinations are allowed, but which online payment methods exist, in which currencies, and how they settle. Those matters are deferred (UBD-10, UBD-11).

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
| The customer has been shown the fulfillment estimate, as an estimate | RULE-DLV-015, RULE-PUP-012 |
| The same attempt has not already created an order | RULE-CHK-011 |

---

## 18. Order Management Rules

### 18.1 Rules

Proposed owner: Order Manager (STK-04). 16 rules: 10 confirmed, 3 derived, 0 selected, 2 proposed, 1 pending decision.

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

Proposed owner: Accountant (STK-05). 20 rules: 6 confirmed, 8 derived, 1 selected, 2 proposed, 3 pending decision.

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
| RULE-PAY-011 | Payment Retry | While an unpaid online order is still open, the customer may try again to pay for the same order. A retry does not create a second order. | Proposed | BR-PAY-009, BR-SAL-011 | Recommended. The order stays open for the reservation period (RULE-RSV-009). Payment retry is deferred with the payment policies (SEL-42). | UBD-15, UBD-11 |
| RULE-PAY-012 | Pending Payment | A payment that is neither verified nor failed is pending. A pending online payment does not allow the order to be prepared or released. | Derived | BR-PAY-004, BP-08 | Goods are not released on an unconfirmed payment. | — |
| RULE-PAY-013 | Expired Payment | An online order that remains unpaid at the end of the reservation period expires. | Selected | BR-INV-004, BR-PAY-009, SEL-08 | The period is 15 minutes, selected conditionally at Checkpoint A (RULE-RSV-009). | UBD-15, UBD-11 |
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

No payment gateway is selected. The gateway, provider eligibility, payment instruments, transaction and settlement currency, payment retry, settlement and reconciliation procedures, and late-payment handling are deferred by the project owner (SEL-42). Rules that would depend on one provider's capabilities are marked Pending Decision. The Software Requirements Specification may proceed for the other modules; commercial launch cannot take place until these policies are resolved ([Section 40.8](#408-readiness-for-the-software-requirements-phase)).

---

## 20. Delivery Rules

### 20.1 Rules

Proposed owner: Order Manager (STK-04). 15 rules: 4 confirmed, 3 derived, 4 selected, 2 proposed, 2 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-DLV-001 | Home Delivery | The business delivers orders to the customer's address. | Confirmed | BR-FUL-001, DEC-11 | Stated by the source. | UBD-12 |
| RULE-DLV-002 | Delivery Service Area | Delivery is offered in Phnom Penh initially. Another area is added only by a decision of the business. | Selected | BR-FUL-001, SEL-12 | Selected at Checkpoint B. The boundary of the area is not defined. See RULE-CHK-004. | UBD-13 |
| RULE-DLV-003 | Delivery Preparation | A delivery order is recorded as prepared only when all its items have been picked. | Confirmed | BR-FUL-003 | Stated by the source. | — |
| RULE-DLV-004 | Packing | The business knows whether each order has been packed and is ready to leave. | Proposed | BR-FUL-004 | The requirement is Proposed. | — |
| RULE-DLV-005 | Delivery Assignment | Each delivery order is assigned by authorized staff to a delivery party that is responsible for it: the business's own delivery staff or a third-party provider. Assignment is manual. | Selected | BR-FUL-005, SEL-11, SEL-14 | Selected at Checkpoint B. No provider is named. | UBD-12 |
| RULE-DLV-006 | Dispatch Eligibility | An order is dispatched only when it is confirmed, prepared, and assigned, and, if it is to be paid online, paid. | Derived | BP-08, BR-FUL-003, BR-FUL-005 | See DT-07. | — |
| RULE-DLV-007 | Delivery Progress | Staff and the customer can see how far a delivery has progressed. | Confirmed | BR-FUL-006 | The detail available depends on who delivers. | UBD-12 |
| RULE-DLV-008 | Delivery Confirmation | An order is treated as delivered only after authorized staff have confirmed the delivery. | Confirmed | BR-FUL-007, SEL-15 | Confirmation by authorized staff was selected at Checkpoint B. How a third-party provider reports a completed delivery to them is not decided. | UBD-12 |
| RULE-DLV-009 | Cash Is Collected at Handover | The goods of a cash-on-delivery order are handed over only against payment of the amount due. | Derived | BR-PAY-002, BR-ORD-009 | Otherwise the order could never be completed. | UBD-19 |
| RULE-DLV-010 | Cash Handover | Cash collected on delivery is handed over to the business and the handover is recorded. | Proposed | BR-PAY-012 | When and to whom is undecided. | UBD-19 |
| RULE-DLV-011 | Failed Delivery | A delivery that does not succeed is recorded with its reason and reviewed by authorized staff, who either reschedule the delivery or cancel the order. | Selected | BR-FUL-012, SEL-19 | Selected at Checkpoint B. What happens to a payment already received, or to cash not collected, is deferred with the payment policies. | UBD-19, UBD-21 |
| RULE-DLV-012 | Delivery Rescheduling | How many times a failed delivery may be attempted again, and at whose cost, follow the approved procedure. | Pending Decision | BR-FUL-012 | Authorized staff decide for each failed delivery whether to reschedule (RULE-DLV-011). No limit on attempts and no charge is set. | UBD-19 |
| RULE-DLV-013 | Returned Packages | Goods returned from a delivery are received back by a recorded movement and inspected before they can be sold again. They are not restored to sellable online stock automatically. | Derived | BP-13, BR-FUL-012, SEL-19 | Returned products do not automatically become available for sale. | UBD-19 |
| RULE-DLV-014 | Delivery Party | How the delivery party reports a delivery and hands over cash it has collected follows the approved delivery arrangement. | Pending Decision | BR-FUL-005, BR-PAY-012 | The business's own delivery staff and third-party providers were selected (SEL-11). No provider is named, no delivery application is assumed, and how a provider reports and hands over cash is undecided. | UBD-12, UBD-19 |
| RULE-DLV-015 | Delivery Time Estimates | Before confirming a delivery order, the customer is shown an estimated delivery time or date that the business has configured. The estimate is not a guarantee. | Selected | BR-FUL-015, BR-FUL-001, SEL-20 | Selected at Checkpoint B. No estimate value is set, and no service level exists. | UBD-63 |

**Selected at Checkpoint B.** Delivery is carried out by the business's own delivery staff and by third-party providers (SEL-11), in Phnom Penh initially (SEL-12). Authorized staff assign each delivery manually (SEL-14) and confirm it (SEL-15). A failed delivery is reviewed by staff, who reschedule or cancel, and returned goods are inspected (SEL-19). An estimated delivery time or date, configured by the business, is shown before the customer confirms the order; it is an estimate and not a guarantee (SEL-20, BA-004 RG-06).

**Not set here.** Delivery pricing is undecided, and delivery is not assumed to be free (SEL-13). No provider is named, no service level exists, no estimate value is set, and no limit on delivery attempts is assumed.

---

## 21. Store Pickup Rules

### 21.1 Rules

Proposed owner: Order Manager (STK-04). 13 rules: 4 confirmed, 3 derived, 4 selected, 0 proposed, 2 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-PUP-001 | In-Store Pickup | The business hands orders to customers at a pickup location. | Confirmed | BR-FUL-002, DEC-11 | Stated by the source. | — |
| RULE-PUP-002 | Pickup Location | A pickup order is collected at an approved pickup location. | Pending Decision | BR-FUL-002 | The locations are not defined. | UBD-32 |
| RULE-PUP-003 | Pickup Preparation | A pickup order is prepared and set aside for collection. | Confirmed | BR-FUL-008 | Who does this is undecided. | UBD-47 |
| RULE-PUP-004 | Ready for Pickup | An order is marked ready for pickup only when all its items have been set aside. | Derived | BR-FUL-008, BR-FUL-009 | The customer acts on the notification by travelling to the store. | — |
| RULE-PUP-005 | Ready-for-Pickup Notification | When an order is ready, the customer is told, with where and when to collect. | Confirmed | BR-FUL-009, BR-NOT-005 | Stated by the source. | UBD-25, UBD-33 |
| RULE-PUP-006 | The Collector Is Verified | Goods are handed only to a person who has been verified as entitled to the order. | Derived | BR-FUL-010, BP-14 | Collection can be confirmed only if staff know that the collector is entitled. Entitlement is shown by the pickup code (RULE-PUP-007). | — |
| RULE-PUP-007 | Pickup Verification Method | Each pickup order has a unique pickup code. Staff verify the code before handing over the goods. | Selected | BR-FUL-010, SEL-16 | Selected at Checkpoint B. No code format or length is set. The selection does not say whether a person other than the customer may collect by presenting the code; the business should confirm that when it approves the selection. | — |
| RULE-PUP-008 | Online-Paid Pickup | The goods of a pickup order paid online are handed over only once the payment is verified. | Derived | BP-08, BR-PAY-004 | Goods are not released on an unconfirmed payment. | — |
| RULE-PUP-009 | Pickup Completion | A pickup order is completed only after collection has been confirmed. | Confirmed | BR-FUL-011, BP-14 | Stated by the source. | — |
| RULE-PUP-010 | Uncollected Orders | A pickup order that has not been collected is not cancelled automatically. The customer is notified, and authorized staff then review the order and decide what happens to it. | Selected | BR-FUL-013, SEL-17, SEL-18 | Selected at Checkpoint B. No collection deadline is set. What happens to a payment already received is deferred with the payment policies. | UBD-21 |
| RULE-PUP-011 | Who Hands Over | Who prepares pickup orders, verifies the pickup code, takes payment, and confirms collection follows the approved staff responsibilities. | Pending Decision | BR-FUL-010, BR-FUL-011 | BA-003 proposes Store Staff. Their responsibilities are not settled. | UBD-47 |
| RULE-PUP-012 | Readiness Time Estimates | Before confirming a pickup order, the customer is shown an estimated readiness time or date that the business has configured. The estimate is not a guarantee. | Selected | BR-FUL-015, BR-FUL-009, SEL-20 | Selected at Checkpoint B. No estimate value is set. | UBD-63, UBD-33 |
| RULE-PUP-013 | A Pickup Code Is Not a Credential | A pickup code shows entitlement to collect one order. It gives no access to the customer's account, personal information, or other orders. | Selected | BR-FUL-010, BR-SEC-010, SEL-16 | Selected at Checkpoint B. A code may be read out or passed on, so it must open nothing except the handover of that order. | — |

### 21.2 Order of Events at Collection

Whatever verification method is approved, the events at the counter have a necessary order.

1. The order is ready for pickup (RULE-PUP-004).
2. Staff verify the pickup code, which shows that the person collecting is entitled (RULE-PUP-006, RULE-PUP-007).
3. Payment is established: verified already for an online payment (RULE-PUP-008), or taken and recorded now for pay at pickup (RULE-PAY-015).
4. The goods are handed over, and stock is deducted (RULE-RSV-011, selected).
5. Collection is confirmed, and the order can complete (RULE-PUP-009, RULE-ORD-012).

No step may be recorded before the one above it has happened.

**Selected at Checkpoint B.** Each pickup order has a unique pickup code that staff verify (SEL-16). The code is not a credential: it opens nothing except the handover of that order (RULE-PUP-013). There is no fixed collection deadline (SEL-17). An uncollected order is not cancelled automatically: the customer is notified, and authorized staff then review it (SEL-18). No code format or length, and no holding period, is set here. Who hands over is not settled (UBD-47).

---

## 22. Cancellation Rules

### 22.1 Rules

Proposed owner: Order Manager (STK-04). 11 rules: 3 confirmed, 4 derived, 4 selected, 0 proposed, 0 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-CAN-001 | Orders Can Be Cancelled | An order can be cancelled under the conditions the business approves. | Confirmed | BR-ORD-005, DEC-18 | The conditions selected at Checkpoint C are in RULE-CAN-002. | — |
| RULE-CAN-002 | Cancellation Policy | A customer may request cancellation of an order until it is dispatched or collected. Authorized staff review each request and decide it. | Selected | BR-ORD-011, BR-ORD-005, SEL-25 | Selected at Checkpoint C. The grounds on which staff refuse a request are not defined, and none is assumed. See DT-06. | — |
| RULE-CAN-003 | Cancelling an Unpaid Order | An order that has not been paid and has not been handed over can be cancelled. Its reservations are released and no refund arises. | Derived | BR-ORD-005, BP-05 | Nothing has been paid and nothing has left the business. A customer's request is decided by staff (RULE-CAN-002). | — |
| RULE-CAN-004 | Cancelling a Paid Order | Cancelling an order for which payment has been received raises a refund request for the amount paid. | Confirmed | BR-ORD-005 | Stated by the source. | UBD-21 |
| RULE-CAN-005 | Cancellation Does Not Pay a Refund | Cancelling an order does not itself return money. The refund is approved and processed under the refund rules. | Derived | BR-RET-003, BR-ORD-005 | Every refund needs approval before it is paid. | UBD-44 |
| RULE-CAN-006 | Delivered and Collected Orders Are Not Cancelled | An order that has been delivered or collected cannot be cancelled. The customer's remedy is a return or a refund. | Derived | BR-ORD-009, BR-ORD-003 | The goods are with the customer, so there is nothing left to stop. | UBD-20 |
| RULE-CAN-007 | Cancelling a Dispatched Order | A customer cannot request cancellation of an order after it is dispatched. A dispatched order that cannot be delivered is handled as a failed delivery, in which authorized staff may cancel it. | Selected | BR-ORD-011, BR-FUL-012, SEL-25, SEL-19 | Follows from two selections: requests end at dispatch (SEL-25), and a failed delivery is reviewed by staff, who reschedule or cancel (SEL-19). | UBD-19 |
| RULE-CAN-008 | Cancellations Are Recorded | Every cancellation records who cancelled the order, when, and why. | Derived | BR-ORD-005, BR-SEC-006 | BAC-18 expects the reason to be recorded. | — |
| RULE-CAN-009 | Cancellation Notification | The customer is told when their order is cancelled, with the reason. | Confirmed | BR-NOT-006 | Stated by the source. | UBD-25 |
| RULE-CAN-010 | Cancelling Before Handover | Cancelling an order before handover needs no return of stock, because none has been deducted. Goods already picked or set aside go back to the shelf. | Selected | BR-ORD-005, BR-INV-004, BR-INV-017, SEL-09 | Follows from the selected deduction event (RULE-RSV-011). | — |
| RULE-CAN-011 | A Request Is Not a Cancellation | A cancellation request changes nothing by itself. The order, its reservation, and its payment stay as they are until authorized staff approve the request. | Selected | BR-ORD-011, SEL-25 | Follows from the selection that staff review each request (RULE-CAN-002). Without it a request would release stock that is still committed. | — |

### 22.2 Cancellation, Return, and Refund Are Three Things

| | Cancellation | Return | Refund |
|---|---|---|---|
| What it is | Stopping an order before the customer has the goods | Goods coming back after the customer has had them | Money going back to the customer |
| When it can arise | Before handover, on a customer's request or by staff; after dispatch only when a delivery fails and staff cancel | After delivery or collection | Whenever money has been paid and is owed back |
| Effect on stock | Releases the reservation | Goods await inspection | None |
| Effect on money | None directly; raises a refund request if the order was paid | None directly; may lead to a refund request | Returns money, after approval |
| Rules | Section 22 | Section 23.1 | Section 23.2 |

**Selected at Checkpoint C (SEL-25).** A customer may request cancellation until the order is dispatched or collected, and authorized staff review and decide each request (RULE-CAN-002). A request changes nothing until it is approved (RULE-CAN-011). The cancellation decision table is [DT-06](#346-dt-06-cancellation-eligibility).

---

## 23. Return and Refund Rules

### 23.1 Return Rules

Proposed owner: Customer Support Representative (STK-06). 8 rules: 0 confirmed, 3 derived, 3 selected, 1 proposed, 1 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-RET-001 | Return Requests Are Recorded | Every customer request to return a product is recorded and can be tracked. | Selected | BR-RET-001, SEL-26 | Selected at Checkpoint C: return requests, inspection, and tracking are in Release 1. Version 1.0 placed the requirement in Release 2 (RC-04). | UBD-20 |
| RULE-RET-002 | Return Eligibility | Every return or refund request is assessed against the approved policy, including its conditions and time limits. | Pending Decision | BR-RET-002 | The return eligibility period is undecided (SEL-27). No return window or eligible category is assumed. | UBD-20, UBD-21 |
| RULE-RET-003 | Return Decisions Are Recorded | A return is approved or rejected by authorized staff, and the decision and its reason are recorded. | Proposed | BR-RET-002, BR-RET-007 | Recommended so that decisions are consistent and reviewable. | UBD-20, UBD-27 |
| RULE-RET-004 | Returns Relate to Delivered Goods | A return is accepted only against an order that was delivered or collected, and for no more units of a line than were supplied and not already returned. | Derived | BR-ORD-006, BR-ORD-009, BR-RET-006 | Goods that were never supplied cannot come back. | — |
| RULE-RET-005 | Inspection of Returned Goods | Returned goods are inspected, and their condition recorded, before any decision on them. | Selected | BR-RET-005, SEL-26, SEL-28 | Selected at Checkpoint C. Version 1.0 placed the requirement in Release 2 (RC-05). | UBD-20 |
| RULE-RET-006 | Classification of Returned Goods | After assessment, returned goods are recorded either as sellable or as damaged, by a recorded movement. | Derived | BR-RET-006, BR-INV-009, BP-13 | These are the only two stock outcomes the model allows. See DT-10. | — |
| RULE-RET-007 | A Return Is Not a Refund | Accepting a return does not itself return money. Any refund is approved and processed separately. | Derived | BR-RET-003 | Every refund needs approval before it is paid. | UBD-21 |
| RULE-RET-008 | Return History | The business keeps a history of returns for each order and customer. | Selected | BR-RET-007, SEL-26 | Selected at Checkpoint C as part of return tracking in Release 1. | — |

Return requests, inspection, and tracking are in Release 1 (SEL-26), and returned goods are inspected and classified before any of them is restored to sellable online stock (SEL-28). The return eligibility period is undecided (SEL-27). No return window, eligible category, or restocking fee is set here (UBD-20).

### 23.2 Refund Rules

Proposed owner: Accountant (STK-05). 14 rules: 3 confirmed, 4 derived, 1 selected, 3 proposed, 3 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-REF-001 | Refunds Need Approval | A refund is approved by authorized staff before it is paid. | Confirmed | BR-RET-003, BR-SEC-008 | Stated by the source. | UBD-44 |
| RULE-REF-002 | Approval and Processing Are Separate | The person who approves a refund is not the person who executes it, and nobody approves a refund they requested. Holding more than one role does not remove this. | Selected | BR-RET-003, BR-SEC-002, SEL-10, SEL-02 | Selected at Checkpoint A. BA-003 SOD-01. Where there are too few staff to separate the steps, RULE-AUT-007 applies. No monetary threshold is set. | UBD-44, UBD-27 |
| RULE-REF-003 | Refund Approval Authority | Who may approve refunds, and whether the authority is delegated, follow the business's decision. | Pending Decision | BR-SEC-008 | Not decided. The approver is not the person who executes the refund (RULE-REF-002). No approval threshold is assumed. | UBD-44 |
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

No refund deadline, approval threshold, or delivery fee refund policy is set here (UBD-21, UBD-44). The refund currency and the way a refund is executed are deferred (SEL-42).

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

Approval and execution of a refund are separate steps carried out by different people (RULE-REF-002). This was proposed in BA-003 (SOD-01) and **selected** by the project owner at Checkpoint A (SEL-10), with oversight by the Business Owner. It is pending formal approval.

- The person who approves a refund is not the person who executes it.
- Nobody approves a refund they requested.
- One employee may hold several roles (SEL-02). Holding two roles does not let a person do both parts.
- Where there are too few staff to separate the steps, the oversight arrangement the Business Owner approves applies, and its use is recorded (RULE-AUT-007). The arrangement has not been defined.
- No monetary threshold is set.

Who approves is undecided (UBD-44). BA-003 proposes the Business Owner, or a delegate who does not execute refunds. How a refund is executed, and in which currency, is deferred (UBD-21).

---


## 24. Supplier and Goods Receiving Rules

### 24.1 Rules

Proposed owner: Inventory Manager (STK-03). 10 rules: 1 confirmed, 3 derived, 0 selected, 5 proposed, 1 pending decision.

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

Proposed owner: Business Owner (STK-01). 6 rules: 0 confirmed, 1 derived, 0 selected, 4 proposed, 1 pending decision.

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

Proposed owner: Business Owner (STK-01). 13 rules: 4 confirmed, 2 derived, 3 selected, 4 proposed, 0 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-LOC-001 | Khmer and English Storefront | The Customer Storefront is fully usable in Khmer and in English. | Confirmed | BR-LOC-001, BR-LOC-002, DEC-06 | Stated by the source. | — |
| RULE-LOC-002 | Language Selection | A customer can choose their language and change it at any time. Changing it does not alter the cart or any order. | Confirmed | BR-LOC-003 | Stated by the source. | — |
| RULE-LOC-003 | Bilingual Published Content | Everything the business publishes to customers is available in both languages. | Confirmed | BR-LOC-004 | Stated by the source. | UBD-50 |
| RULE-LOC-004 | Incomplete Translations | A product is not published while required customer-facing content is missing in either language. | Derived | BR-CAT-008, BR-LOC-004 | Follows from RULE-CAT-007. Which content is required depends on the approved minimum. | UBD-41 |
| RULE-LOC-005 | No Silent Substitution | Content missing in one language is not replaced with the other language or with automatic translation unless the business approves it. | Proposed | BR-LOC-004 | Automatic translation is not assumed. | UBD-50 |
| RULE-LOC-006 | Notification Language | Messages to a customer use the language the customer chose, with consistent wording. | Confirmed | BR-LOC-008, BR-CUS-007 | Stated by the source. | UBD-25 |
| RULE-LOC-007 | Language Is Kept With the Order | The language chosen when an order is placed is kept with the order and used for its messages. | Derived | BR-LOC-008 | Messages can follow the customer's choice only if it is kept. | — |
| RULE-LOC-008 | Default Language | A first-time visitor is shown the storefront in Khmer and can switch to English. | Selected | BR-LOC-003, SEL-33 | Selected at Checkpoint C. | — |
| RULE-LOC-009 | Currency Presentation | Amounts are presented in the way customers in Cambodia expect for USD and for KHR. | Proposed | BR-LOC-005 | The requirement is Proposed. Whether both currencies are shown together is undecided. | UBD-09, UBD-54 |
| RULE-LOC-010 | Local Contact and Address Forms | Customers give phone numbers and addresses in the forms used in Cambodia. | Proposed | BR-LOC-007 | The requirement is Proposed. | UBD-13 |
| RULE-LOC-011 | Administration Dashboard Language | The Administration Dashboard is in English initially. It is prepared so that another language can be added later. | Selected | BR-LOC-009, SEL-34 | Selected at Checkpoint C. Being prepared for another language is a design objective, not a commitment to deliver one. | — |
| RULE-LOC-012 | Content Ownership | Khmer and English customer-facing content is maintained by an authorized catalog administrator. | Selected | BR-CAT-008, BR-LOC-004, SEL-24 | Selected at Checkpoint C. Who holds that authority is not named, and who owns the storefront as a whole remains unresolved. | UBD-50 |
| RULE-LOC-013 | Khmer Text Display | Khmer text displays correctly and legibly wherever customers read it. | Proposed | BR-LOC-006 | The requirement is Proposed. | — |

**Selected at Checkpoint C.** The storefront opens in Khmer for a first-time visitor, who can switch to English (SEL-33). The Administration Dashboard is in English initially and is prepared for further languages (SEL-34). Khmer and English content is maintained by an authorized catalog administrator (SEL-24); nobody is named, and who owns the storefront as a whole remains unresolved (UBD-50). Automatic translation is not assumed. Whether both currencies are shown together is open (UBD-54).

---

## 27. Staff Authorization Rules

### 27.1 Rules

Proposed owner: Business Owner (STK-01). 16 rules: 4 confirmed, 2 derived, 4 selected, 5 proposed, 1 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-AUT-001 | Role-Based Access | Each staff member can do only what their role allows. | Confirmed | BR-SEC-001, DEC-20 | Which roles exist and who holds them is undecided. | UBD-27 |
| RULE-AUT-002 | Individual Staff Accounts | Every staff member acts under their own identified account. Accounts are not shared. | Derived | BR-INV-013, BR-SEC-006 | Actions cannot be attributed to a named person if several people use one account. This affects shared devices. | UBD-52 |
| RULE-AUT-003 | Access Is Approved Before It Is Granted | Staff access is granted or widened only after approval by the person the business appoints. | Proposed | BR-SEC-005, BR-ADM-008 | BA-003 SOD-06. The approver is proposed to be the Business Owner. | UBD-27, UBD-43 |
| RULE-AUT-004 | Access Is Removed Promptly | A staff member's access is removed when they leave or no longer need it. | Proposed | BR-ADM-008 | No period is assumed. | — |
| RULE-AUT-005 | Sensitive Operations Need Authorization | Operations that affect prices, stock, money, or access require explicit authorization. | Confirmed | BR-SEC-005, BP-15 | See DT-12. | UBD-27 |
| RULE-AUT-006 | No Self-Approval | The person who requests a sensitive operation does not approve it, and the person who approves it does not execute it. The separation applies to people, not to roles. | Selected | BR-SEC-002, SEL-10, SEL-02 | Selected at Checkpoint A. One employee may hold several roles, so holding two roles does not let a person approve their own request. Which operations are sensitive is set out in DT-12: refund approval is confirmed as one, and the others are proposed. | UBD-27 |
| RULE-AUT-007 | Compensating Review | Where there are too few staff to separate a step of a sensitive operation, the operation is carried out under the oversight arrangement the Business Owner has approved, and its use is recorded. | Selected | BR-SEC-002, BR-SEC-006, SEL-10 | Selected at Checkpoint A. BA-003 Section 16.4. The arrangement itself has not been defined. | UBD-43, UBD-27 |
| RULE-AUT-008 | Administering Accounts Is Not Approving | Being able to create and change staff accounts does not confer authority to approve access, refunds, or stock adjustments, or to set prices. | Proposed | BR-SEC-005, BR-ADM-008 | BA-003 SOD-06 and Section 16.2. | UBD-27 |
| RULE-AUT-009 | Reconciliation Is Separate From Collection | The person who reconciles payments is not the person who collected the cash being reconciled. | Proposed | BR-PAY-010, BR-SEC-002 | BA-003 SOD-02 and SOD-03. | UBD-46 |
| RULE-AUT-010 | Sensitive Information Is Restricted | Customer personal information and financial records are visible only to staff whose role requires them. | Confirmed | BR-SEC-003, BR-SEC-004 | Stated by the source. | UBD-27 |
| RULE-AUT-011 | Unauthorized Attempts | An attempt to perform an operation without authority is refused, and the attempt is recorded. | Derived | BR-SEC-001, BR-SEC-006 | Refusal follows from role-based access. Recording it lets the business see attempts. | — |
| RULE-AUT-012 | Role Assignments | Which staff hold which role, and which operations beyond refunds are treated as sensitive, follow the business's decision. | Pending Decision | BR-SEC-001, BR-SEC-002 | One employee may hold several roles (SEL-02). Who holds which is not decided. No technical permissions are defined here. | UBD-27, UBD-43 |
| RULE-AUT-013 | Business Settings | Operating values the platform relies on, such as the exchange rate and delivery charges, are changed only by authorized staff, and each change is attributable. | Confirmed | BR-SEC-007, BR-ADM-009 | Stated by the source. | UBD-27 |
| RULE-AUT-014 | Access to Audit Records | Audit records are visible to those the business appoints to review them. The person whose actions are recorded is not the only person able to review them. | Proposed | BR-SEC-006, BR-SEC-002 | BA-003 SOD-07. Independent review of the audit record is to be evaluated by the business. It is not approved. | UBD-27 |
| RULE-AUT-015 | Sensitive Operations Record Three People | Every sensitive operation records who requested it, who approved it, and who executed it. | Selected | BR-SEC-002, BR-SEC-005, SEL-10 | Selected at Checkpoint A. BAC-40 tests it. Without the record the separation in RULE-AUT-006 could not be shown. | — |
| RULE-AUT-016 | Launch Approval | The platform begins trading only after the Business Owner has approved the launch, following business acceptance testing and an operational readiness review. | Selected | BR-MIG-009, BR-MIG-012, SEL-41 | Selected at Checkpoint C. The readiness criteria are not yet set. | UBD-28 |

### 27.2 Confirmed Requirements and Proposed Policies

| Confirmed: authorization must exist | Selected or proposed: how authority is divided |
|---|---|
| Staff do only what their role allows (RULE-AUT-001) | Who holds which role is undecided; one employee may hold several (RULE-AUT-012, SEL-02) |
| Sensitive operations need explicit authorization (RULE-AUT-005) | **Selected:** the requester does not approve and the approver does not execute, whatever roles they hold (RULE-AUT-006) |
| Refunds need approval before payment (RULE-REF-001) | **Selected:** the approver is not the requester or the executor (RULE-REF-002) |
| Only authorized staff adjust stock (RULE-INV-015) | Proposed: adjustments are approved by someone other than the person who makes them (RULE-INV-017) |
| Only authorized staff change prices and the exchange rate (RULE-PRI-004, RULE-CUR-004) | **Selected:** where staffing prevents separation, the Business Owner's approved oversight arrangement applies (RULE-AUT-007) |
| Sensitive information is restricted (RULE-AUT-010) | Proposed: access is approved before it is granted, and reconciliation is separate from collection (RULE-AUT-003, RULE-AUT-009) |
| The Business Owner approves commercial launch (RULE-AUT-016, selected) | To be evaluated, not approved: independent review of the audit record (RULE-AUT-014, RULE-AUD-007) |


The 8 separation-of-duty concerns of BA-003 (SOD-01 to SOD-08) are preserved in the right-hand column. No technical permission or role assignment is defined here, and no monetary approval threshold is set.

---

## 28. Audit and Accountability Rules

### 28.1 Rules

Proposed owner: Business Owner (STK-01). 9 rules: 2 confirmed, 3 derived, 0 selected, 3 proposed, 1 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-AUD-001 | Administrative Actions Are Recorded | Important administrative actions are recorded with who did what and when. | Confirmed | BR-SEC-006, BP-16, DEC-21 | Stated by the source. | — |
| RULE-AUD-002 | What the Record Contains | The record of an action identifies the business record affected and, where a value was changed, the previous and the resulting value. | Proposed | BR-SEC-007, BR-SEC-006 | Needed to make changes attributable in a useful way. | — |
| RULE-AUD-003 | Reasons for Sensitive Actions | Stock adjustments, cancellations, refunds, and price changes made outside the normal course each record a reason. | Proposed | BR-INV-006, BR-SEC-005 | Stock changes already require a reason. Extending this to the other actions is recommended. | — |
| RULE-AUD-004 | Approvals Are Recorded | Every approval records who approved, when, and what was approved. | Derived | BR-RET-003, BR-SEC-005 | An approval that leaves no record cannot be shown to have happened. | — |
| RULE-AUD-005 | The Record Cannot Be Altered | Staff cannot alter or delete the audit record. | Confirmed | BR-SEC-006 | Stated by the source. | — |
| RULE-AUD-006 | Audit Records Do Not Over-Expose | An audit record holds no more customer personal information or payment detail than is needed to identify the action. | Derived | BR-SEC-003, BR-SEC-004 | Audit records are read by staff who may not otherwise see that information. | UBD-29 |
| RULE-AUD-007 | Audit Review | The audit record is reviewed by someone other than the person whose actions it records. | Proposed | BR-SEC-002, BR-SEC-006 | BA-003 SOD-07. Independent review is to be evaluated by the business. It is not approved, and how often it would happen is not defined. | UBD-27 |
| RULE-AUD-008 | Audit Retention | How long audit records are kept follows the approved retention policy. | Pending Decision | BR-SEC-006 | No period is assumed. | UBD-29 |
| RULE-AUD-009 | Actions on Behalf of an Order | A change made in the course of an order, such as a reservation or its release, is recorded as caused by that order. | Derived | BR-INV-013 | Every change is attributable to a named person or an identified order. | — |

No audit retention period is set here (UBD-29).

---

## 29. Customer Notification Rules

### 29.1 Rules

Proposed owner: Customer Support Representative (STK-06). 12 rules: 4 confirmed, 2 derived, 1 selected, 4 proposed, 1 pending decision.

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
| RULE-NOT-010 | Notification Channels | A registered customer is notified within the platform. Every customer, registered or guest, is also notified through the external channels the business configures. | Selected | BR-NOT-009, BR-CUS-007, SEL-32 | Selected at Checkpoint C. No external channel or provider is selected. | UBD-25 |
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

**"Must be notified" is an obligation to notify, not a condition of the transaction.** If a message cannot be sent, the order, payment, or refund still stands (RULE-NOT-007), and the failure is made visible so that staff can reach the customer another way (RULE-NOT-008). Registered customers are notified within the platform, and every customer through the external channels the business configures (RULE-NOT-010, SEL-32). No external channel or provider is selected (UBD-25).

---

## 30. Financial Reconciliation Rules

### 30.1 Rules

Proposed owner: Accountant (STK-05). 11 rules: 0 confirmed, 3 derived, 0 selected, 4 proposed, 4 pending decision.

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
| RULE-FIN-009 | Tax and Invoices | Which taxes are recorded, and what invoices or receipts are issued, follow the approved tax and invoice requirements. | Pending Decision | BR-RPT-009, BR-SAL-008 | Deferred by the project owner (SEL-38). No treatment is assumed. | UBD-22, UBD-23 |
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

No accounting, taxation, or invoicing policy is set here. Tax and invoicing are deferred (SEL-38), and settlement and reconciliation procedures are deferred with the payment policies (SEL-42).

---

## 31. Data Integrity and Historical Record Rules

### 31.1 Rules

Proposed owner: Business Owner (STK-01). 8 rules: 0 confirmed, 3 derived, 2 selected, 1 proposed, 2 pending decision.

| Rule ID | Rule | Statement | Classification | Source | Basis, assumptions, and exceptions | Open decisions |
|---|---|---|---|---|---|---|
| RULE-DAT-001 | Business Identifiers Are Unique | SKUs, order references, payment transactions, and refunds each carry an identifier that is unique and is not reused. | Derived | BR-CAT-004, BR-SAL-007, BR-PAY-005 | Each must be quotable and traceable without ambiguity. | — |
| RULE-DAT-002 | Transaction History Is Preserved | Orders, payments, refunds, and stock movements are not altered or deleted once recorded. Corrections are made by further records. | Derived | BR-ORD-006, BR-INV-006, BR-PAY-011 | Common consequence of the preservation and traceability requirements. | — |
| RULE-DAT-003 | Preservation Is Not Indefinite Retention of Personal Information | Keeping a transaction record does not require keeping the customer's personal information indefinitely. What is kept, for how long, and what is removed follow the approved policy and the law. | Pending Decision | BR-CUS-005, BR-ORD-006 | Legal advice has not been obtained, and the matter blocks commercial launch. No period is assumed. | UBD-29 |
| RULE-DAT-004 | Corrections to Personal Information | A customer's personal information can be corrected by the customer or by authorized staff, and a correction by staff is recorded. | Proposed | BR-CUS-010, BR-SEC-003 | Does not reach back into placed orders (RULE-ORD-006). | UBD-29 |
| RULE-DAT-005 | Migrated Data Is Validated | The product catalog and the opening inventory are verified for completeness and correctness before they are placed in the platform. | Selected | BR-MIG-004, BR-MIG-001, SEL-39, SEL-05 | Selected at Checkpoint C. In what form the existing product information is held has not been established. | UBD-03 |
| RULE-DAT-006 | Historical Data Migration | Historical records are brought into the platform only if the business requires them. | Selected | BR-MIG-011, SEL-39 | Selected at Checkpoint C. Whether any are required has not been established, and it is not confirmed that such records exist. | UBD-04 |
| RULE-DAT-007 | Record Retention | How long business records are kept follows the approved retention policy and the law. | Pending Decision | BR-ORD-006 | No period is assumed. | UBD-29 |
| RULE-DAT-008 | Financial Figures Are Consistent | For every order, the total equals the sum of its components, and the amount paid less the amount refunded equals the net amount received. | Derived | BR-CUR-008, BR-PAY-011 | Exact calculation and traceability together require the figures to agree. | — |

### 31.2 Preserving Records and Retaining Personal Information

**Migration (SEL-39).** The product catalog and the opening inventory are verified before they are placed in the platform (RULE-DAT-005). Historical records are brought in only if the business requires them (RULE-DAT-006).

Two duties pull in different directions. The business must keep its transaction records intact (RULE-DAT-002). It must also hold personal information no longer and no more widely than it should (RULE-CUS-010). They are reconciled by RULE-DAT-003: a transaction record can be kept while the personal details in it are, in time, removed or reduced, to the extent the law allows and requires. What must be kept, for how long, and what must be removed are legal questions that are unanswered and block commercial launch (UBD-29). No retention period is set here, and no data structure is defined.

---

## 32. Business State Models

These models are **conceptual and subject to business approval**. Version 1.1 brings them into line with the policies selected at Checkpoints A, B, and C; transitions that follow a selection are pending formal approval like the selection itself. State names describe business conditions. They are not programming values or database statuses, and the Software Requirements phase may refine them.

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
| Published | Customers can see the product. Whether it can be ordered depends on each SKU's price and available online stock. A product with none stays visible with an out-of-stock indicator (RULE-CAT-012). | The minimum information is met and staff publish it. | Withdrawn; Archived | Administrator (STK-02) | RULE-CAT-003 to RULE-CAT-007, RULE-LOC-004 |
| Withdrawn | Customers cannot see or order the product. Its record and history remain. | Staff withdraw it from sale. | Published; Archived | Administrator (STK-02) | RULE-CAT-008 |
| Archived | The product is permanently out of sale and remains readable in historical records. | Staff archive it. No SKU has reserved stock or open orders. | None | Administrator (STK-02) | RULE-CAT-009, RULE-CAT-010, RULE-SKU-011 |

- **Prohibited:** Draft to Published without the minimum information. Any state to deleted once the product has history. Archived to any other state.
- **Terminal:** Archived.
- **Open decisions:** UBD-41 (minimum information), UBD-50 (who holds the catalog administrator authority). Whether an archived product may ever be restored is not decided; it is shown as terminal.

"Purchasable" is not a state of the product. It is a condition of each SKU at a given moment (RULE-CAT-004, DT-02).

### 32.2 SM-02 Order Lifecycle

```mermaid
stateDiagram-v2
    direction LR
    [*] --> Placed: Customer confirms, prices and stock verified
    Placed --> Confirmed: Online payment verified
    [*] --> Confirmed: Placed with cash on delivery or pay at pickup
    Placed --> Expired: Unpaid at the end of the reservation period
    Placed --> Cancelled: Request approved by staff
    Confirmed --> InFulfillment: Preparation begins
    Confirmed --> Cancelled: Request approved by staff
    InFulfillment --> Completed: Goods with customer and payment received
    InFulfillment --> Cancelled: Before handover, or after a failed delivery
    Completed --> [*]
    Cancelled --> [*]
    Expired --> [*]
```

| State | Business meaning | Entered when | May move to | Responsible | Rules |
|---|---|---|---|---|---|
| Placed | The customer has confirmed the order and stock is reserved. The business is waiting for an online payment to be verified. | The customer confirms; prices and stock are verified. Online payment chosen. | Confirmed; Expired; Cancelled | Order Manager (STK-04) | RULE-ORD-002, RULE-RSV-002 |
| Confirmed | The business has accepted the order and will fulfill it. | An online payment is verified; or the order is placed with cash on delivery or pay at pickup. | In fulfillment; Cancelled | Order Manager (STK-04) | RULE-ORD-003 |
| In fulfillment | The order is being prepared, delivered, or awaiting collection. Its progress is shown by the delivery or pickup lifecycle. | Preparation begins. | Completed; Cancelled, before handover or after a failed delivery | Order Manager (STK-04) | RULE-ORD-008, RULE-ORD-016 |
| Completed | The customer has the goods and the business has the money. | Delivery or collection is confirmed, and payment is received. | None | Order Manager (STK-04) | RULE-ORD-012 |
| Cancelled | The order was stopped before the customer had the goods. | Authorized staff cancel it: on a customer's request made before dispatch or collection, on their own decision, or after a failed delivery. | None | Order Manager (STK-04) | RULE-CAN-001 to RULE-CAN-011, RULE-DLV-011 |
| Expired | An order to be paid online was not paid within the reservation period. | The period ends with the order unpaid. It is 15 minutes, selected conditionally. | None | Order Manager (STK-04) | RULE-PAY-013, RULE-RSV-008, RULE-RSV-009 |

- **Prohibited:** Placed to In fulfillment or Completed (RULE-PAY-017). Completed without confirmed delivery or collection, or without payment received (RULE-ORD-012). Completed, Cancelled, or Expired to any other state (RULE-ORD-014). Cancelled once the customer has the goods (RULE-CAN-006). Cancelled on a customer's request alone, without a decision by staff (RULE-CAN-011). Expired for an accepted cash-on-delivery or pay-at-pickup order merely because 15 minutes have passed (RULE-RSV-009).
- **Terminal:** Completed, Cancelled, Expired.
- **Open decisions:** UBD-15 (whether the selected period fits the payment provider, and how long an accepted cash order may hold stock); UBD-56 (whether offline-payment orders need a check before confirmation, and whether a placed order may be modified); UBD-57 (a payment verified after expiry, deferred).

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
- **Open decisions:** all deferred with the payment policies (SEL-42). UBD-11 (whether an authorization stage exists, and what the provider reports); UBD-15 (whether the selected 15-minute period fits the provider); UBD-57 (overpayment, underpayment, late confirmation, and reversal by the provider, none of which is modeled as a state until decided); UBD-10 (currencies).

Reconciliation and settlement are not payment states. They are facts recorded about a payment afterwards (RULE-FIN-005).

### 32.4 SM-04 Inventory Reservation Lifecycle

The diagram is in [Section 13.3](#133-illustrative-inventory-lifecycle).

| State | Business meaning | Entered when | May move to | Responsible | Rules |
|---|---|---|---|---|---|
| Active | Units are held for an order line and are not available to anyone else. They are still in sellable online stock. | The order is placed. | Consumed; Released | Inventory Manager (STK-03) | RULE-RSV-002, RULE-RSV-005 |
| Consumed | The units have left the business with the order, and have been deducted once. | Handover: delivery dispatch, or confirmed pickup collection (selected). | None | Inventory Manager (STK-03) | RULE-RSV-011, RULE-RSV-012 |
| Released | The units are available online again. | The order is cancelled or expires before handover, or authorized staff resolve an uncollected pickup order by cancelling it. | None | Inventory Manager (STK-03) | RULE-RSV-007, RULE-RSV-008, RULE-RSV-014 |

- **Prohibited:** Consumed to Released, or Released to Consumed (RULE-RSV-006). Consumed or Released entered twice. Active for more units than are available (RULE-RSV-005). A failed payment moving a reservation to Released by itself (RULE-RSV-010, proposed). An uncollected pickup order moving to Released without a staff decision (RULE-RSV-014). A cancellation request moving a reservation to Released before staff approve it (RULE-CAN-011). A transfer out of the online allocation taking units of an Active reservation (RULE-INV-024).
- **Terminal:** Consumed; Released. Expiry is a cause of release, not a separate state.
- **Open decisions:** UBD-15 (whether the 15-minute period fits the payment provider; no period is set for accepted cash orders); UBD-57 (payment after release, deferred). With no collection deadline, a reservation for an uncollected order ends only when staff act (BA-001 RSK-24).

### 32.5 SM-05 Delivery Lifecycle

```mermaid
stateDiagram-v2
    direction LR
    [*] --> AwaitingPreparation
    AwaitingPreparation --> Prepared: Items picked and packed
    Prepared --> Assigned: Assigned manually by authorized staff
    Assigned --> OutForDelivery: Dispatched
    OutForDelivery --> Delivered: Confirmed by authorized staff
    OutForDelivery --> Failed: Not delivered
    Failed --> OutForDelivery: Rescheduled after staff review, no second deduction
    Failed --> ReturnedToBusiness: Order cancelled after staff review, goods come back for inspection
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
| Assigned | A delivery party is responsible for the order: the business's own delivery staff or a third-party provider. | Authorized staff assign it manually. | Out for delivery; Cancelled | Order Manager (STK-04) | RULE-DLV-005 |
| Out for delivery | The goods have left the business, and stock has been deducted. | Dispatch, allowed only under RULE-DLV-006. | Delivered; Failed | Delivery Personnel (STK-07) or provider | RULE-DLV-006, RULE-RSV-011 |
| Delivered | The customer has the goods. | Authorized staff confirm the delivery and, for cash on delivery, the cash is collected. | None | Order Manager (STK-04), on the report of the delivery party | RULE-DLV-008, RULE-DLV-009 |
| Failed | A delivery attempt did not succeed. | The failure is recorded with its reason and reviewed by authorized staff. | Out for delivery again, if staff reschedule; Returned to business, if staff cancel | Order Manager (STK-04) | RULE-DLV-011, RULE-DLV-012 |
| Returned to business | The goods are back and await inspection. They are not restored to sellable online stock automatically. | The goods are received back by a recorded movement. | None | Inventory Manager (STK-03) | RULE-DLV-013, RULE-RSV-016 |
| Cancelled | Delivery was stopped before dispatch. | The order is cancelled before dispatch. | None | Order Manager (STK-04) | RULE-CAN-010 |

- **Prohibited:** Out for delivery before the order is confirmed, prepared, and assigned, or, for an online payment, before it is paid (RULE-DLV-006). Delivered without confirmation (RULE-DLV-008). A customer's cancellation request after dispatch (RULE-CAN-007). A second deduction when a failed delivery is sent out again (RULE-RSV-016).
- **Terminal:** Delivered; Returned to business; Cancelled.
- **Open decisions:** UBD-12 (which providers, and how a provider reports a delivery); UBD-19 (cash handover, the number of attempts, and the financial consequences of a failed delivery); UBD-13 and UBD-14 (the boundary of the Phnom Penh service area, and delivery pricing); UBD-63 (estimate values).

### 32.6 SM-06 Pickup Lifecycle

```mermaid
stateDiagram-v2
    direction LR
    [*] --> AwaitingPreparation
    AwaitingPreparation --> ReadyForPickup: All items set aside, customer notified
    ReadyForPickup --> Collected: Pickup code verified, payment established, collection confirmed
    ReadyForPickup --> Uncollected: Not collected, customer notified
    Uncollected --> Collected: Collected before staff resolve the order
    Uncollected --> ReturnedToStock: Cancelled after staff review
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
| Collected | The person entitled to the order has the goods. | Staff verify the pickup code, payment is established, and collection is confirmed. | None | Store Staff, proposed (UBD-47) | RULE-PUP-006, RULE-PUP-007, RULE-PUP-008, RULE-PUP-009, RULE-PAY-015 |
| Uncollected | The goods are still in the store and the customer has been notified. No fixed deadline applies, and the order is not cancelled automatically. | The order has not been collected and the customer is notified. | Collected; Returned to stock | Order Manager (STK-04) | RULE-PUP-010 |
| Returned to stock | The goods are back on the shelf and available online. | Authorized staff have reviewed the uncollected order and cancelled it, and its reservation is released. | None | Inventory Manager (STK-03) | RULE-RSV-014 |
| Cancelled | Pickup was stopped before collection. | The order is cancelled before collection. | None | Order Manager (STK-04) | RULE-CAN-010 |

- **Prohibited:** Ready for pickup before all items are set aside (RULE-PUP-004). Collected without verification of the pickup code (RULE-PUP-006, RULE-PUP-007), without payment (RULE-PUP-008, RULE-PAY-015), or without confirmed collection (RULE-PUP-009). Collected to any other state. Uncollected to Returned to stock without a decision by staff (RULE-PUP-010). Use of a pickup code to obtain anything other than the handover of its order (RULE-PUP-013).
- **Terminal:** Collected; Returned to stock; Cancelled.
- **Open decisions:** UBD-47 (who hands over); UBD-32 and UBD-33 (locations and hours); UBD-21 (a payment already received on an order that staff cancel, deferred). The selection of the pickup code does not say whether another person may collect with it; that is to be confirmed when the selection is approved.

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
| Goods received | The goods are back and held apart from sellable online stock. | The goods are received by a recorded movement. | Assessed | Inventory Manager (STK-03) | RULE-INV-013 |
| Assessed | The goods have been inspected and classified as sellable or damaged. | Staff record the decision. | None | Inventory Manager (STK-03) | RULE-RET-005, RULE-RET-006, RULE-INV-014 |

- **Prohibited:** Requested against an order that was never delivered or collected (RULE-RET-004). Goods received to sellable stock without assessment (RULE-INV-014). Any return state creating a refund by itself (RULE-RET-007).
- **Terminal:** Rejected; Assessed.
- **Open decisions:** UBD-20 (eligibility and the eligibility period, which is undecided); UBD-21 (whether and how a refund follows, deferred); UBD-27 (who approves). Return requests, inspection, and tracking are in Release 1 (SEL-26); Version 1.0 recorded part of this lifecycle as Release 2 (RC-04, RC-05).

### 32.8 SM-08 Refund Lifecycle

```mermaid
stateDiagram-v2
    direction LR
    [*] --> RefundRequested
    RefundRequested --> RefundApproved: Authorized approval, within the refundable amount
    RefundRequested --> RefundRejected
    RefundApproved --> InProcess: Executed by a person other than the approver
    InProcess --> RefundCompleted: Return of the money confirmed
    InProcess --> RefundFailed
    RefundFailed --> InProcess: Processed again under the same approval
    RefundRejected --> [*]
    RefundCompleted --> [*]
```

| State | Business meaning | Entered when | May move to | Responsible | Rules |
|---|---|---|---|---|---|
| Requested | A refund has been asked for, by a customer, by staff, or by the cancellation of a paid order. | The request is recorded against the order and payment. | Approved; Rejected | Customer Support Representative (STK-06) or Order Manager (STK-04) | RULE-CAN-004, RULE-REF-004 |
| Approved | The business has agreed to return the money. **No money has moved.** The amount now counts against the refundable amount. | Authorized staff approve it, within the refundable amount. The approver neither requested it nor executes it. | In process | Not decided (UBD-44); Business Owner proposed | RULE-REF-001, RULE-REF-002, RULE-REF-005 |
| Rejected | The business has refused the refund. | Authorized staff reject it, with a reason. | None | Not decided (UBD-44) | RULE-REF-014 |
| In process | The refund has been sent for payment and is not yet confirmed. | A person other than the approver executes it. BA-003 proposes the Accountant. | Completed; Failed | Accountant (STK-05) | RULE-REF-008, RULE-REF-002 |
| Completed | The money has been returned. | The return of the money is confirmed. | None | Accountant (STK-05) | RULE-REF-008, RULE-REF-013 |
| Failed | An attempt to pay the refund did not succeed. The refund is still owed. | The payment of the refund fails. | In process | Accountant (STK-05) | RULE-REF-009 |

- **Prohibited:** In process without approval (RULE-REF-001). Approved for more than the refundable amount (RULE-REF-005). Completed without confirmation that the money was returned (RULE-REF-008). Completed entered twice (RULE-REF-010). Approval by a person without authority (RULE-AUT-011). Approval by the requester, or execution by the approver, on the strength of holding two roles (RULE-REF-002, RULE-AUT-006).
- **Terminal:** Rejected; Completed.
- **Open decisions:** UBD-44 (who approves); UBD-21 (method, currency, timing, and delivery charges, deferred); UBD-11 (what the provider supports, deferred).

---

## 33. Cross-Domain Business Invariants

An invariant is a condition that must hold at all times, across domains, whatever sequence of events occurs. Each is enforced by the rules listed. How it is enforced technically is not prescribed here.

| ID | Invariant | What must always hold | Enforced by | Business consequence if violated |
|---|---|---|---|---|
| BI-01 | Available inventory is never negative | For every SKU, at every moment, sellable online stock less reserved online stock is zero or more. | RULE-INV-002, RULE-INV-003, RULE-INV-005, RULE-RSV-005, RULE-INV-024 | The business has promised goods it does not hold. Orders must be cancelled and refunded, and customers lose trust. |
| BI-02 | A reservation ends once | Every reservation is consumed or released exactly once. | RULE-RSV-006, RULE-RSV-007, RULE-RSV-008 | Ended twice, stock is deducted or restored twice. Never ended, stock stays locked and cannot be sold. |
| BI-03 | Stock is deducted once per fulfillment | The units of an order line leave sellable online stock once, at one event, however many delivery attempts are made. | RULE-RSV-011, RULE-RSV-012, RULE-RSV-016, RULE-INV-008 | Recorded stock falls below physical stock. The business stops selling goods it still has, and counts stop agreeing. |
| BI-04 | Historical order totals do not change | No later change to a product, price, rate, or setting alters the lines, amounts, currency, or rate of a placed order. | RULE-ORD-004, RULE-ORD-005, RULE-ORD-007, RULE-PRI-005, RULE-PRI-014, RULE-CUR-007 | The business cannot show what a customer agreed to pay. Refunds, disputes, and accounts lose their basis. |
| BI-05 | Every amount has a currency | No monetary amount is recorded or shown without its currency. | RULE-CUR-010, RULE-CUR-013, RULE-CUR-017 | A figure cannot be interpreted. USD and KHR amounts are confused, and totals and reconciliation are wrong. |
| BI-06 | Online payment success rests on verification | An order paid online is treated as paid only on verification against the provider's authoritative record. | RULE-PAY-002, RULE-PAY-003, RULE-PAY-012, RULE-PAY-017 | Goods are released without payment, or a customer who paid is treated as unpaid. |
| BI-07 | A payment confirmation takes effect once | Repeated confirmation of one payment changes the order, stock, and financial record once. | RULE-PAY-005, RULE-PAY-008, RULE-PAY-009 | Money is recorded that was not received, or an order advances twice. |
| BI-08 | One purchase attempt creates one order | Repeated submission of one checkout creates at most one order. | RULE-CHK-011, RULE-ORD-002 | Stock is reserved twice, the customer may be charged twice, and staff prepare an order nobody wants. |
| BI-09 | A goods receipt takes effect once | One delivery of goods increases stock once. | RULE-SUP-006, RULE-INV-008, RULE-INV-011 | Recorded stock exceeds physical stock, and the business oversells. |
| BI-10 | Refunds never exceed the refundable amount | Completed refunds, plus refunds approved or in process, never exceed the amount paid on the order. | RULE-REF-004, RULE-REF-005, RULE-REF-006, RULE-REF-010 | The business pays out money it never received. The loss may not be recoverable. |
| BI-11 | Restricted operations need authority | Nobody performs or approves a restricted operation without the authority for it. | RULE-AUT-001, RULE-AUT-005, RULE-AUT-011, RULE-REF-001, RULE-INV-015, RULE-PRI-004 | Prices, stock, or money change without control, and the business cannot rely on its own records. |
| BI-12 | Pickup completion requires confirmed collection | A pickup order is complete only after the pickup code has been verified and collection has been confirmed. | RULE-PUP-006, RULE-PUP-007, RULE-PUP-009, RULE-ORD-012 | Goods still in the store are counted as sold, or are handed to the wrong person. |
| BI-13 | Notification failure does not corrupt transactions | The validity and content of an order, payment, or refund never depend on whether a message was delivered. | RULE-NOT-007, RULE-NOT-008 | A valid order is lost or reversed because of a messaging fault, or a record is left half-made. |
| BI-14 | Exceptions remain traceable | Every exception is recorded with what happened, who resolved it, and how. | RULE-ORD-015, RULE-FIN-004, RULE-AUD-001, RULE-INV-007 | Losses and errors cannot be explained or prevented from recurring. |
| BI-15 | Order, payment, and fulfillment states stay independent | No state of an order, its payment, or its fulfillment is inferred from another. | RULE-ORD-009, RULE-ORD-012, RULE-REF-008 | An unpaid order is treated as paid, a paid order as delivered, or an approved refund as returned money. |
| BI-16 | Completion requires goods and payment | No order is complete until the customer has the goods and the business has the money. | RULE-ORD-012, RULE-PAY-014, RULE-PAY-015, RULE-DLV-008 | The business closes orders on which it is still owed money or still holds the goods. |
| BI-17 | Each unit belongs to one allocation | Every unit is in the physical retail allocation or in the online allocation, never both, and moves between them only by a recorded transfer. | RULE-INV-006, RULE-INV-021, RULE-INV-023, RULE-INV-024 | Store sales silently reduce the stock offered online, and the platform accepts orders for goods that are no longer there. |
| BI-18 | Approval and execution are done by different people | No sensitive operation is approved by the person who requested it or executed by the person who approved it, whatever roles they hold, except under the recorded oversight arrangement approved by the Business Owner. | RULE-AUT-006, RULE-AUT-007, RULE-AUT-015, RULE-REF-002 | One person can move money or stock unchecked, and the business cannot show afterwards that anyone else agreed. |
| BI-19 | A request changes nothing until staff decide | A customer's cancellation or return request alters no order, reservation, stock, or payment until authorized staff have decided it. | RULE-CAN-002, RULE-CAN-011, RULE-RET-003, RULE-RET-007 | Stock is released or money returned on a request the business never accepted. |

---

## 34. Business Decision Tables

Each outcome is marked **Confirmed**, **Derived**, **Selected**, **Proposed**, **Deferred**, or **Undecided**. A Selected outcome follows a project-owner selection and is pending formal approval. A deferred or undecided outcome is not given a default.

### 34.1 DT-01 Fulfillment and Payment Method Eligibility

| Fulfillment | Online payment | Cash on delivery | Pay at pickup |
|---|---|---|---|
| Home delivery | Allowed — Confirmed (DEC-12) | Allowed — Confirmed (DEC-12) | Not allowed — Confirmed (DEC-13 limits it to pickup) |
| In-store pickup | Allowed — Confirmed (DEC-13) | Not allowed — Confirmed (DEC-12 limits it to delivery) | Allowed — Confirmed (DEC-13) |

Rule: RULE-CHK-007. **Deferred:** which online payment methods are offered, the currencies each accepts, and how they settle (UBD-10, UBD-11).

### 34.2 DT-02 Product Purchase Eligibility

A SKU can be ordered only if every row is satisfied.

| Condition | Required | Status | Rule |
|---|---|---|---|
| The product is published | Yes | Proposed | RULE-CAT-003 |
| The product and SKU are not withdrawn or archived | Yes | Derived | RULE-CAT-008, RULE-CAT-010 |
| The SKU has a USD price | Yes | Proposed | RULE-PRI-003 |
| The SKU has available online stock for the quantity wanted | Yes. A product with none stays visible with an out-of-stock indicator (RULE-CAT-012, Selected) | Confirmed | RULE-INV-002 |
| A valid exchange rate is in force, if the amount is to be shown or charged in KHR | Yes | Derived | RULE-CUR-006 |
| The product meets the approved minimum information | Yes | Undecided: the minimum is not defined (UBD-41) | RULE-CAT-005 |

### 34.3 DT-03 Inventory Reservation Eligibility

| Situation | Is stock reserved? | Status | Rule |
|---|---|---|---|
| Item added to a cart | No | Derived | RULE-RSV-001 |
| Order placed, online payment not yet verified | Yes | Confirmed; selected to the same effect (SEL-07) | RULE-RSV-002 |
| Order placed with cash on delivery or pay at pickup | Yes | Derived | RULE-RSV-013 |
| Fewer units available than a line needs | No order is placed, and nothing is reserved | Derived | RULE-RSV-004 |
| Online payment fails | The reservation is kept | Proposed | RULE-RSV-010 |
| Order cancelled before handover | Released | Confirmed | RULE-RSV-007 |
| Unpaid online order reaches the end of the 15-minute reservation period | Released | Selected, conditional on the payment provider (UBD-15) | RULE-RSV-008, RULE-RSV-009 |
| Accepted cash-on-delivery or pay-at-pickup order, 15 minutes after placement | Kept. The period is not applied automatically | Selected | RULE-RSV-009, RULE-RSV-013 |
| Handover: delivery dispatch or confirmed pickup collection | Consumed, and the stock deducted once | Selected | RULE-RSV-011 |
| Pickup order not collected | Kept until authorized staff review and resolve the order | Selected | RULE-RSV-014 |
| Customer has requested cancellation, staff have not decided | Kept | Selected | RULE-CAN-011 |
| Failed delivery sent out again | Already consumed. Nothing further is deducted | Selected | RULE-RSV-016 |
| Payment verified after the reservation ended | Reserved again only if stock is available. Never oversold | Constraint Derived; the policy is Deferred (UBD-57) | RULE-RSV-015 |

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
| Verified, but amount or currency differs | Not in full; an exception | Deferred: how it is resolved (UBD-57) | RULE-PAY-007 |
| The same confirmation a second time | No further effect | Derived | RULE-PAY-009 |
| Verified after the order expired | Not without stock. Never an oversold order | Deferred (UBD-57) | RULE-RSV-015 |
| Cash collected at delivery and recorded | Yes | Confirmed | RULE-PAY-014 |
| Payment taken at pickup and recorded | Yes | Derived | RULE-PAY-015 |
| Cash said to be collected, not recorded | No | Confirmed | RULE-PAY-014 |

### 34.6 DT-06 Cancellation Eligibility

The first eight rows are stages. The last three are payment conditions that combine with a stage. **Selected policy (SEL-25):** a customer may request cancellation until the order is dispatched or collected, and authorized staff review and decide each request. A request changes nothing until staff approve it (RULE-CAN-011). The grounds on which staff refuse a request are not defined, and **no default is assumed for them**.

| Condition | Can it be cancelled? | Status | Required approval | Inventory | Payment | Refund | Notification |
|---|---|---|---|---|---|---|---|
| Awaiting payment | Yes, on a customer's request or by staff | Derived (RULE-CAN-003); the request route is Selected (RULE-CAN-002) | Authorized staff decide the request | Reservation released on approval | None taken. A later payment is handled under RULE-RSV-015. | None | RULE-CAN-009 |
| Failed payment | Yes, on a customer's request or by staff | Derived (RULE-CAN-003); the request route is Selected (RULE-CAN-002) | Authorized staff decide the request | Reservation released on approval | None taken | None | RULE-CAN-009 |
| Confirmed, preparation not begun | On request, if staff approve | Selected (RULE-CAN-002) | Authorized staff decide the request | If cancelled: reservation released | Depends on the payment condition below | Depends on the payment condition below | RULE-CAN-009 |
| Being prepared | On request, if staff approve | Selected (RULE-CAN-002) | Authorized staff decide the request | If cancelled: reservation released; goods return to the shelf (RULE-CAN-010) | As above | As above | RULE-CAN-009 |
| Ready for pickup | On request, if staff approve; or by staff after reviewing an uncollected order | Selected (RULE-CAN-002, RULE-PUP-010) | Authorized staff | If cancelled: reservation released; goods return to the shelf | As above | As above | RULE-CAN-009 |
| Dispatched | Not on a customer's request. Staff may cancel after a failed delivery | Selected (RULE-CAN-007, RULE-DLV-011) | Authorized staff, on reviewing the failed delivery | Already deducted (RULE-RSV-011). Goods return only by a recorded movement and are inspected (RULE-DLV-013). | As above. Consequences for cash not collected are Undecided (UBD-19) | As above | RULE-CAN-009 |
| Delivered | No | Prohibited — Derived (RULE-CAN-006) | Not applicable | None. A return applies. | None | Only through a return or refund request | Not applicable |
| Collected | No | Prohibited — Derived (RULE-CAN-006) | Not applicable | None. A return applies. | None | Only through a return or refund request | Not applicable |
| Fully paid, not handed over | Follows the stage | — | Refund approval is always required, by a person who does not execute the refund (RULE-REF-001, RULE-REF-002) | Follows the stage | Payment stays recorded | A refund request for the amount paid is raised — Confirmed (RULE-CAN-004). Money returns only after approval (RULE-CAN-005). How it is returned is Deferred (UBD-21). | RULE-CAN-009; RULE-REF-013 when refunded |
| Unpaid, not handed over | Follows the stage | — | None for a refund | Follows the stage | Payment becomes not required | None — Derived (RULE-REF-006) | RULE-CAN-009 |
| Partly refunded, not handed over | Follows the stage | — | Refund approval is always required | Follows the stage | Payment stays recorded | A refund request for no more than the remaining refundable amount — Derived (RULE-REF-005) | RULE-CAN-009; RULE-REF-013 when refunded |


### 34.7 DT-07 Delivery Dispatch Eligibility

An order may be dispatched only if every row is satisfied.

| Condition | Required | Status | Rule |
|---|---|---|---|
| The order is confirmed and not cancelled | Yes | Derived | RULE-DLV-006 |
| All items are picked | Yes | Confirmed | RULE-DLV-003 |
| The order is packed | Yes | Proposed | RULE-DLV-004 |
| A delivery party is assigned manually by authorized staff | Yes | Selected | RULE-DLV-005 |
| Online payment: payment verified | Yes | Derived | RULE-PAY-017 |
| Cash on delivery: payment not required before dispatch | Dispatched unpaid | Confirmed | RULE-PAY-014 |
| The address is within the service area | Yes | Selected: Phnom Penh initially. The boundary is Undecided (UBD-13) | RULE-DLV-002 |

### 34.8 DT-08 Pickup Completion Eligibility

A pickup order is completed only if every row is satisfied.

| Condition | Required | Status | Rule |
|---|---|---|---|
| The order is ready for pickup | Yes | Derived | RULE-PUP-004 |
| Staff have verified the pickup code | Yes | Derived that the collector is verified; the pickup code is Selected | RULE-PUP-006, RULE-PUP-007 |
| Online payment: payment verified | Yes | Derived | RULE-PUP-008 |
| Pay at pickup: payment taken and recorded | Yes | Derived | RULE-PAY-015 |
| Collection is confirmed | Yes | Confirmed | RULE-PUP-009 |
| Collection by someone other than the customer, presenting the code | Not stated by the selection | To be confirmed when the selection is approved | RULE-PUP-007 |
| Collection after the customer has been notified that the order is uncollected | Allowed until staff resolve the order. No deadline is set | Selected | RULE-PUP-010 |

### 34.9 DT-09 Refund Eligibility

| Situation | Can a refund be approved? | Status | Rule |
|---|---|---|---|
| Nothing has been paid on the order | No | Derived | RULE-REF-006 |
| Amount requested is within the refundable amount | Yes, by authorized staff | Confirmed that approval is needed; who approves is Undecided (UBD-44) | RULE-REF-001, RULE-REF-005 |
| Amount requested exceeds the refundable amount | No | Derived | RULE-REF-005 |
| A refund for the same amount and reason is already approved or in process | No | Derived | RULE-REF-010 |
| The approver is the requester or the person who executes the refund | No, even where that person holds both roles. Where staffing prevents separation, only under the oversight arrangement approved by the Business Owner | Selected | RULE-REF-002, RULE-AUT-007 |
| A paid order is cancelled before handover | A request is raised for the amount paid | Confirmed | RULE-CAN-004 |
| Goods are returned | Depends on the return and refund policy | Undecided: eligibility period (UBD-20). Deferred: refund execution (UBD-21) | RULE-RET-002, RULE-RET-007 |
| The delivery charge is included | Not decided | Deferred (UBD-21) | RULE-REF-012 |
| Refund in a currency other than the payment currency | Not decided | Deferred (UBD-21) | RULE-CUR-015 |

### 34.10 DT-10 Returned Stock Classification

| Assessment | Stock outcome | Available for sale? | Status | Rule |
|---|---|---|---|---|
| Not yet assessed | Returned stock awaiting inspection | No | Confirmed | RULE-INV-013 |
| Inspected and classified as fit for sale | Moved to sellable online stock by a recorded decision | Yes | Confirmed; selected to the same effect (SEL-28) | RULE-INV-014, RULE-RET-006 |
| Assessed as not fit for sale | Moved to damaged stock | No | Derived | RULE-RET-006, RULE-INV-012 |
| Goods back from a failed delivery | Inspected and classified as above before any sale. Not restored automatically | Not until inspected | Derived; selected to the same effect (SEL-19) | RULE-DLV-013 |

What makes goods fit for sale is for the business to define (UBD-20). No condition criteria are set here.

### 34.11 DT-11 Inventory Adjustment Approval

| Situation | Outcome | Status | Rule |
|---|---|---|---|
| Staff without authority attempt an adjustment | Refused and recorded | Confirmed | RULE-INV-015, RULE-AUT-011 |
| Adjustment without a reason | Refused | Confirmed | RULE-INV-010 |
| Authorized adjustment with a reason | Applied and attributed | Confirmed | RULE-INV-015, RULE-INV-018 |
| Adjustment that would leave sellable stock below reserved stock | Applied only together with identifying the affected orders | Derived | RULE-INV-016 |
| Approval of an adjustment by a person other than the one who makes it | Proposed. Treating an adjustment as a sensitive operation is not selected | Proposed (UBD-45) | RULE-INV-017 |
| Whether approval depends on the size or value of the adjustment | Not decided. No threshold is set or assumed. | Undecided (UBD-45) | RULE-INV-017 |
| The person adjusting also holds the approving role | Holding both roles does not allow self-approval. Where staffing prevents separation, the oversight arrangement approved by the Business Owner applies | Selected for sensitive operations; Proposed for adjustments | RULE-AUT-006, RULE-AUT-007 |
| Transfer between the physical retail allocation and the online allocation | Recorded with its reason, who requested it, and who carried it out. Never takes reserved units | Selected; who approves is Undecided (UBD-61) | RULE-INV-023, RULE-INV-024 |

### 34.12 DT-12 Sensitive Administrative Actions

"Authorization required" is Confirmed wherever the row says so (RULE-AUT-005). **Separation of approval and execution is selected for sensitive operations (SEL-10)**, with oversight by the Business Owner; it applies to people, not to roles, and no monetary threshold is set. Refund approval is confirmed as a sensitive operation. For the other rows, who holds the authority and whether a second person is needed are proposals from BA-003 and are **not approved** (UBD-27).

| Action | Authorization required | Reason recorded | Second person | Proposed authority (BA-003) | Rules |
|---|---|---|---|---|---|
| Change a price | Yes — Confirmed | Proposed | Not proposed | Business Owner accountable; Administrator performs | RULE-PRI-004, RULE-AUD-003 |
| Change the exchange rate | Yes — Confirmed | Proposed | Not proposed | Business Owner approves the policy; Accountant applies it | RULE-CUR-004 |
| Adjust stock | Yes — Confirmed | Yes — Confirmed | Proposed: the approver is not the person who adjusts (UBD-45) | Inventory Manager performs; the approver is not appointed | RULE-INV-015, RULE-INV-017 |
| Approve a refund | Yes — Confirmed | Proposed | Selected: not the requester and not the person who executes | Business Owner, or a delegate who does not execute refunds (UBD-44) | RULE-REF-001, RULE-REF-002 |
| Execute a refund | Yes — Confirmed | Proposed | Selected: not the approver | Accountant | RULE-REF-008, RULE-REF-002 |
| Cancel an order | Yes — Confirmed | Yes — Derived | Selected: authorized staff decide a customer's request | Order Manager | RULE-CAN-002, RULE-CAN-008 |
| Grant or widen staff access | Yes — Confirmed | Proposed | Proposed: approver is not the Administrator who makes the change | Business Owner approves; Administrator performs | RULE-AUT-003, RULE-AUT-008 |
| Change a business setting | Yes — Confirmed | Proposed | Not proposed | Administrator | RULE-AUT-013 |
| Publish or withdraw a product | Yes — Proposed | Not proposed | Not proposed | Administrator | RULE-CAT-003 |
| Review the audit record | Yes — Proposed | Not applicable | To be evaluated, not approved: not only the person recorded | Business Owner | RULE-AUT-014, RULE-AUD-007 |
| Transfer stock between allocations | Yes — Selected | Yes — Selected | Undecided (UBD-61) | Inventory Manager records; who approves is undecided | RULE-INV-023 |
| Approve commercial launch | Yes — Selected | Not applicable | Not applicable | Business Owner, after acceptance testing and a readiness review | RULE-AUT-016 |

---

## 35. Exception and Recovery Rules

Each case states the business outcome expected. None prescribes a technical recovery. Responsible stakeholders are those proposed in BA-003. EXC-20 and EXC-21 were added in Version 1.1.

| ID | Scenario | Business risk | Expected business outcome | Affected records | Responsible (proposed) | Relevant rules | Reconciliation or recovery | Open decisions |
|---|---|---|---|---|---|---|---|---|
| EXC-01 | Two customers attempt to purchase the last available unit | Overselling | At most one order is placed. The other customer is told the item is no longer available before any order or charge exists. | Reservation; order | Inventory Manager (STK-03) | RULE-INV-002, RULE-RSV-003, RULE-RSV-005 | None needed if the rule holds. | — |
| EXC-02 | Product price changes during checkout | Customer charged an amount they did not agree to | The order is not placed until the customer has seen and confirmed the new total. The current price is charged. | Cart; order | Business Owner (STK-01) | RULE-PRI-002, RULE-PRI-007, RULE-PRI-008 | None. | — |
| EXC-03 | Inventory changes during checkout | Order accepted for stock no longer available | Availability is rechecked at placement. If any line cannot be reserved in full, no order is placed and the customer is told. | Cart; reservation | Inventory Manager (STK-03) | RULE-RSV-003, RULE-RSV-004, RULE-CHK-008 | None. | UBD-56 |
| EXC-04 | Payment failure after order creation | Stock locked by an order that will not be paid; customer unsure what happened | The order is not paid. The customer is told and may retry while the order is open. The reservation is kept until the order is paid, cancelled, or expires. | Order; payment; reservation | Accountant (STK-05) | RULE-PAY-010, RULE-PAY-011, RULE-RSV-010, RULE-NOT-003 | Unpaid online orders expire at the end of the reservation period (RULE-RSV-009). | UBD-15, UBD-11 |
| EXC-05 | Payment confirmation arriving after reservation expiration | Paid order with no stock, or money kept for an order that will not be fulfilled | The payment is recorded. No oversold order results: the order is restored only if stock can be reserved again. How the payment is otherwise resolved is deferred. | Payment; order; reservation; refund | Accountant (STK-05) | RULE-RSV-015, RULE-PAY-002, RULE-REF-001 | The Accountant identifies the payment as an exception and resolves it under the policy, once it is approved. | UBD-57, UBD-15 |
| EXC-06 | Duplicate payment confirmation | Money recorded twice | The second confirmation has no effect. | Payment | Accountant (STK-05) | RULE-PAY-009, RULE-PAY-005 | Reconciliation confirms one payment against the provider's record. | — |
| EXC-07 | Customer charged but order confirmation unavailable | Customer has paid and has no evidence of an order | Verification against the provider's record establishes the payment. The order is confirmed on verification, and the customer is told. If the order cannot be honored, the money is returned. | Payment; order; notification | Accountant (STK-05) | RULE-PAY-002, RULE-PAY-003, RULE-NOT-007, RULE-NOT-008 | Payments at the provider without a confirmed order are found in reconciliation and resolved. | UBD-57, UBD-11 |
| EXC-08 | Duplicate order submission | Two orders, two reservations, possibly two charges | One order exists. | Order; reservation; payment | Order Manager (STK-04) | RULE-CHK-011, RULE-PAY-008 | None if the rule holds. A duplicate found later is cancelled and any second charge refunded. | — |
| EXC-09 | Physical stock discrepancy | Overselling, or sellable goods not offered | The record is corrected by a reasoned, attributed adjustment. Orders whose stock is missing are identified and resolved. | Stock movement; reservation; order | Inventory Manager (STK-03) | RULE-INV-015, RULE-INV-016, RULE-INV-019 | A count of the online allocation, then adjustment, then approval or review by the person appointed. | UBD-45, UBD-61 |
| EXC-10 | Goods receiving quantity mismatch | Stock recorded that was never received | The counted quantity is added. The difference from the supplier's document is recorded with the receipt. | Goods receipt; stock movement | Inventory Manager (STK-03) | RULE-SUP-003, RULE-SUP-004, RULE-INV-011 | The business takes up the difference with the supplier outside the platform. | — |
| EXC-11 | Delivery failure | Goods and money both unaccounted for | The failure is recorded with its reason. Authorized staff review it and either reschedule the delivery or cancel the order. Goods that come back are received by a recorded movement and inspected. Goods sent out again are not deducted twice. Any payment already received is dealt with under the refund rules. | Delivery; order; stock movement; refund | Order Manager (STK-04) | RULE-DLV-011, RULE-DLV-013, RULE-RSV-016, RULE-REF-006 | The Order Manager closes the exception after the review. | UBD-19, UBD-21 |
| EXC-12 | Uncollected pickup order | Stock locked indefinitely; unpaid order never completed | The customer is notified, and authorized staff then review the order. It is not cancelled automatically, and its stock is released only when staff resolve it. A payment already received is dealt with under the refund rules. | Pickup; order; reservation; refund | Order Manager (STK-04) | RULE-PUP-010, RULE-RSV-014, RULE-CAN-004 | The Order Manager reviews outstanding pickup orders. No deadline is set, so the review has to be a routine (BA-001 RSK-24). | UBD-21, UBD-47 |
| EXC-13 | Cash collection discrepancy | Loss of cash | The amount recorded as collected stands. The shortfall is recorded against the collector as a discrepancy and investigated. | Payment; cash handover | Accountant (STK-05) | RULE-PAY-016, RULE-FIN-003, RULE-FIN-004 | The Accountant compares collections with handovers for each collector. | UBD-19, UBD-46 |
| EXC-14 | Refund processing failure | Customer not repaid; refund counted when it was not paid | The refund is not counted as refunded. It remains owed and is processed again without a second approval. | Refund | Accountant (STK-05) | RULE-REF-008, RULE-REF-009 | Approved refunds not yet completed are reviewed until they are paid. | UBD-21, UBD-11 |
| EXC-15 | Duplicate refund request | Customer repaid twice | The second request is not approved, because the first already uses the refundable amount. | Refund | Accountant (STK-05) | RULE-REF-005, RULE-REF-010 | None if the rule holds. | — |
| EXC-16 | Unauthorized inventory adjustment | Stock changed without control; concealment of loss | The attempt is refused and recorded. | Audit record | Business Owner (STK-01) | RULE-INV-015, RULE-AUT-011, RULE-AUD-001 | The Business Owner reviews refused attempts. | UBD-45 |
| EXC-17 | Unauthorized refund approval | Money paid out without control | The attempt is refused and recorded. No refund is paid. | Audit record; refund | Business Owner (STK-01) | RULE-REF-001, RULE-AUT-011, RULE-AUD-001 | The Business Owner reviews refused attempts. | UBD-44 |
| EXC-18 | Customer notification failure | Customer uninformed; wasted journey or missed delivery | The transaction stands. The failed message is recorded and visible to staff, who can contact the customer. | Notification | Customer Support Representative (STK-06) | RULE-NOT-007, RULE-NOT-008 | Staff review failed messages. The retry policy is undecided. | UBD-25 |
| EXC-19 | Interrupted checkout session | Customer unsure whether an order exists | If the customer had not confirmed, nothing exists. If they had, one order exists and they can find it. | Cart; order | Business Owner (STK-01) | RULE-CHK-013, RULE-CHK-011, RULE-GST-004 | None. The cart is kept (RULE-CART-010). No retention period is set. | UBD-58 |
| EXC-20 | Online stock sold over the counter without a transfer | Overselling online; the allocation record no longer matches the shelf | The difference is recorded when it is found. The record is corrected only by a recorded transfer or adjustment, and orders whose stock is missing are identified and resolved. | Stock movement; reservation; order | Inventory Manager (STK-03) | RULE-INV-021, RULE-INV-023, RULE-INV-019, RULE-INV-016 | A count of the online allocation. The Business Owner sees transfers and discrepancies (BA-001 RSK-23). | UBD-61, UBD-47 |
| EXC-21 | One person holds both the approving and the executing role | A refund or other sensitive operation completed by one person unchecked | The second role does not make the approval valid. Another person approves or executes; where there is nobody else, the oversight arrangement approved by the Business Owner is applied and its use is recorded. | Audit record; refund; stock movement | Business Owner (STK-01) | RULE-AUT-006, RULE-AUT-007, RULE-AUT-015, RULE-REF-002 | The Business Owner reviews each use of the arrangement. | UBD-43, UBD-27 |

---

## 36. Business Rule Conflicts and Dependencies

### 36.1 Conflicts and Tensions

No two rules in this document contradict each other. The items below are tensions: places where two legitimate rules or requirements pull against each other, or where an earlier document is inconsistent. The last column gives the position after the consolidation of Version 1.1. A tension recorded as resolved rests on a project-owner selection that is pending formal approval.

| ID | Tension | Between | Effect if left unresolved | Resolved by | Position in Version 1.1 |
|---|---|---|---|---|---|
| RC-01 | Unpaid orders hold stock that paying customers could buy. | RULE-RSV-002, RULE-RSV-010, and RULE-RSV-013 against RULE-INV-002 | A short holding period loses customers who pay slowly. A long one locks stock behind orders that will never be paid. | UBD-15 | **Partly resolved.** An unpaid online order holds stock for 15 minutes, conditionally (SEL-08). Accepted cash orders and uncollected pickup orders have no fixed period and wait for staff review (SEL-17, SEL-18), so the tension remains for them (BA-001 RSK-24). |
| RC-02 | Goods reserved for an order are still on a shelf the store can sell from. | RULE-RSV-011 against the physical store (DEC-14, DEC-15) | A reserved unit is sold over the counter, and the online order cannot be met. The separate online allocation removes most of the risk. | UBD-61; a physical set-aside procedure | **Resolved in principle.** The store does not sell from the online allocation (SEL-04, RULE-INV-021). How online stock, and goods set aside for pickup, are kept physically apart is open (UBD-61). |
| RC-03 | A guest should find their order easily, and nobody else should find it at all. | RULE-GST-004 against RULE-GST-005 | Too little verification exposes orders. Too much defeats guest checkout. | The guest verification policy | **Resolved as a policy.** Order reference and a verified contact, through a secure mechanism (SEL-29, RULE-GST-006). The mechanism is a design matter. |
| RC-04 | Every return request must be assessed in Release 1, but recording return requests is placed in Release 2. | BR-RET-002 (Must Have, R1) against BR-RET-001 (Should Have, R2) | Staff assess requests they have nowhere to record. Decisions cannot be reviewed or kept consistent. | A release decision on BR-RET-001 | **Resolved.** BR-RET-001 is in Release 1 (SEL-26). |
| RC-05 | Returned goods must be assessed before resale in Release 1, but recording their inspection is placed in Release 2. | RULE-INV-013 and RULE-INV-014 (R1) against BR-RET-005 (R2) | The decision is recorded and the condition that justified it is not. | A release decision on BR-RET-005 | **Resolved.** BR-RET-005 is in Release 1 (SEL-26, SEL-28). |
| RC-06 | Sensitive actions should need a second person, and the business may have very few staff. | RULE-AUT-006 and RULE-REF-002 against UBD-43 | Either the control is waived in practice, or one person becomes a bottleneck. | UBD-43, UBD-27; RULE-AUT-007 as the fallback | **Addressed.** The separation applies to people, not roles, and the Business Owner's approved oversight arrangement is the fallback (SEL-10, RULE-AUT-007). The number of staff is still unknown (UBD-43), and the arrangement is not defined. |
| RC-07 | Nothing may be published without content in both languages, and nobody is yet responsible for writing it. | RULE-CAT-007 and RULE-LOC-004 against UBD-50 | The catalog cannot be made ready for launch, or the rule is quietly relaxed. | UBD-50, UBD-41 | **Partly resolved.** An authorized catalog administrator maintains the content (SEL-24, RULE-LOC-012). Nobody is named (UBD-50). |
| RC-08 | The customer must see the exact total before confirming, and two of its components are undefined. | RULE-CHK-009 against RULE-PRI-012 and RULE-PRI-013 | Checkout cannot be specified. | UBD-14, UBD-22 | **Open.** Delivery pricing is undecided (SEL-13) and tax is deferred (SEL-38). |
| RC-09 | A customer may be shown a price in KHR and be charged in another currency. | RULE-CUR-011 and RULE-CUR-014 against RULE-CUR-012 and RULE-CUR-016 | The customer pays an amount or a currency they did not expect. | UBD-10, UBD-11, UBD-54 | **Open.** Deferred with the currency policies (SEL-42). |
| RC-10 | Customers must be notified, and a failed notification must not undo a transaction. | BR-NOT-001 and related requirements against RULE-NOT-007 | Read strictly, a messaging fault would invalidate a paid order. | Resolved in this document: notification is an obligation with a recovery path (RULE-NOT-008), not a condition of the transaction. The business should confirm. | Unchanged. The business has not yet confirmed the reading. |
| RC-11 | Orders paid online wait for payment before preparation; orders paid in cash are prepared unpaid. | RULE-PAY-017 against RULE-ORD-003 | The business does work, and holds stock, for cash orders that may be refused or never collected (BA-001 RSK-05). | UBD-19, UBD-56 | **Partly resolved.** Uncollected orders and failed deliveries are reviewed by staff (SEL-18, SEL-19). Whether a cash order needs a check before confirmation is open (UBD-56). |
| RC-12 | Transaction records must be preserved, and personal information must not be kept indefinitely. | RULE-DAT-002 against RULE-DAT-003 and RULE-CUS-010 | The business either breaches a retention duty or destroys records it must keep. | UBD-29 | **Open.** Legal advice has not been obtained (UBD-29). |
| RC-13 | One requirement covers raising, approving, and recording a refund, under one owner who also pays refunds. | BR-PAY-008 and BR-RET-003 as owned in BA-002 against RULE-REF-002 | The requirement, as written and owned, permits the self-approval the rules propose to prevent. | BA-003 ownership finding; UBD-44 | **Resolved in BA-002 Version 1.1.** BR-PAY-008 no longer combines the steps, and BR-RET-003 is proposed to the Business Owner. Who approves is still open (UBD-44). |

### 36.2 Dependencies Between Decisions

Many rules wait on one decision, and several decisions wait on each other. The chains below are the ones that govern the order in which the business should decide.

```mermaid
flowchart LR
    A[Formal approval by the Business Owner<br/>of the selected decision authority] --> B[UBD-27, UBD-43, UBD-47<br/>Staff and roles]
    B --> C[UBD-44, UBD-45, UBD-46<br/>Approvers and reconciliation]
    B --> D[UBD-61 Allocation quantities<br/>and transfer authority]
    D --> F[Opening count and verified import]
    H[UBD-11 Payment gateway, deferred] --> I[UBD-10 Settlement and currencies]
    I --> J[UBD-09 Rounding<br/>UBD-59 Reporting currency]
    H --> K[UBD-15 Fit of the 15-minute period<br/>UBD-57 Payment exceptions]
    H --> L[UBD-21 Refund currency and execution]
    M[UBD-12 Delivery providers] --> N[UBD-13, UBD-14, UBD-19, UBD-63<br/>Area, pricing, failures, estimates]
    O[UBD-29 Legal obligations] --> P[UBD-20, UBD-22, UBD-23<br/>Returns, tax, invoices]
    Q[UBD-25 External notification channels] --> R[Design of the guest verification mechanism]
```

The chains that Version 1.0 began with the store stock approach (UBD-01), the deduction event (UBD-55), and opening stock (UBD-05) are no longer shown as open: those three are selected and await formal approval only.


The number of rules waiting on each decision is in [Section 38.4](#384-rules-waiting-on-each-decision).

### 36.3 Requirement Gaps From BA-004

BA-004 proposed eight requirement gaps. The project owner has given a direction on each. **The directions are pending formal approval by the Business Owner.** Gaps directed into Release 1 are carried by requirements in BA-002 Version 1.1 and by the rules below. Gaps proposed for Release 2 or for deferral are not requirements.

| Gap | Subject | Project-owner direction (pending formal approval) | Business rule implications | Rules that hold the position |
|---|---|---|---|---|
| RG-01 | Accessibility | Incorporated in Release 1 (BR-CUS-015). WCAG 2.2 Level AA is a design and testing target, not a claim of conformance (SEL-36). | None on commercial correctness. It becomes non-functional requirements. It may also be a legal obligation. | None. Decision: UBD-29 |
| RG-02 | Published customer policies | Incorporated in Release 1 (BR-CUS-014). Delivery, cancellation, return, and privacy policies are published before launch (SEL-40). | Significant. Rules on cancellation, return, refund, delivery charges, and tax each refer to a policy. A customer cannot be held to, or rely on, a policy they cannot read. | RULE-CUS-012, RULE-CHK-012, RULE-CAN-002, RULE-RET-002, RULE-REF-011, RULE-PRI-012 |
| RG-03 | Interrupted purchase and cart persistence | Incorporated in Release 1 (BR-SAL-013). The cart is kept, without guaranteeing stock, prices, rates, charges, or promotions (SEL-37). | Limited. A kept cart holds no stock and no price, and is brought up to date when shown again. No retention period is set. | RULE-CART-007, RULE-CART-008, RULE-CART-010, RULE-CHK-013. Decision: UBD-58 |
| RG-04 | Linking guest orders to accounts | Proposed for consideration in Release 2 | Significant for privacy. Linking needs proof that the order belongs to the account holder, which is the guest verification question again. | RULE-GST-010, RULE-GST-005, RULE-GST-006. Decision: UBD-58 |
| RG-05 | Repeat purchases | Proposed for consideration in Release 2 | Limited. A repeated order is a new order: it takes current prices and current availability, never those of the earlier order. | RULE-PRI-002, RULE-ORD-007, RULE-CART-008 |
| RG-06 | Expected delivery or readiness times | Incorporated in Release 1 (BR-FUL-015). A configurable estimate is shown before confirmation (SEL-20). | Moderate. An estimate is not a guarantee, and no service level exists. No value is set. | RULE-DLV-015, RULE-PUP-012. Decision: UBD-63, UBD-33 |
| RG-07 | Side-by-side product comparison | Proposed for deferral | None. A presentation matter with no commercial rule. | None |
| RG-08 | Small screens and unreliable networks | Responsive design incorporated in Release 1 (BR-CUS-016, BR-ADM-011; SEL-35). Recovery from an unreliable network is to be investigated. | Significant for integrity. A dropped connection must never leave the customer or the business unsure whether an order or payment exists. The rules already require this; the investigation concerns how well it is experienced. | RULE-CHK-011, RULE-CHK-013, RULE-CHK-014, RULE-PAY-003, RULE-PAY-009 |

---


## 37. Business Rule Validation Scenarios

Scenarios are written at business level, in Given / When / Then form. They are not executable tests. Each exercises the rules listed against it. Scenarios that depend on an undecided or deferred policy say "the approved policy" or "the approved procedure"; they cannot be run until that policy exists. Scenarios that follow a project-owner selection state the selected position, which is pending formal approval. VS-001 to VS-074 keep their Version 1.0 identifiers; eight of them were reworded for the selections, and VS-075 to VS-090 are new.

### 37.1 Coverage

| Area | Positive | Negative | Boundary | Duplicate event | Exception | Total |
|---|---|---|---|---|---|---|
| Inventory | 4 | 5 | 1 | 1 | 2 | 13 |
| Reservations | 4 | 1 | 2 | 2 | 1 | 10 |
| Checkout | 2 | 4 | 1 | 1 | 1 | 9 |
| Order creation | 3 | 2 | — | — | — | 5 |
| Pricing | 1 | 2 | — | — | 1 | 4 |
| Currency | 2 | 2 | 1 | — | — | 5 |
| Payment verification | 2 | 3 | — | 1 | — | 6 |
| Cancellation | 3 | 2 | 1 | — | — | 6 |
| Delivery | 2 | 2 | — | 1 | 1 | 6 |
| Pickup | 2 | 3 | 1 | — | — | 6 |
| Refunds | 1 | 3 | 1 | 1 | 1 | 7 |
| Staff authorization | 1 | 3 | — | — | 1 | 5 |
| Financial reconciliation | 2 | — | — | — | 2 | 4 |
| Notifications | — | — | — | — | 1 | 1 |
| Localization | 2 | 1 | — | — | — | 3 |
| **Total** | **31** | **33** | **8** | **7** | **11** | **90** |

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
| VS-015 | Reservations | Boundary | **Given** an unpaid order that is to be paid online has been held for the selected 15 minutes, **when** the period ends, **then** the order expires and its units become available online again. | RULE-RSV-008, RULE-RSV-009 |
| VS-016 | Reservations | Exception | **Given** an order has expired and its stock has been sold to another customer, **when** a payment for the expired order is then verified, **then** no oversold order results, the order is not treated as paid and fulfillable without stock, and the payment is resolved under the policy that is still to be approved. | RULE-RSV-015, RULE-PAY-002 |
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
| VS-044 | Cancellation | Positive | **Given** an unpaid order has not been handed over and the customer has requested cancellation, **when** authorized staff approve the request, **then** its stock is released, no refund arises, and the customer is told. | RULE-CAN-003, RULE-RSV-007 |
| VS-045 | Cancellation | Positive | **Given** an order paid online has not been handed over and the customer has requested cancellation, **when** authorized staff approve the request, **then** a refund request for the amount paid is raised, and no money is returned until the refund is approved. | RULE-CAN-004, RULE-CAN-005 |
| VS-046 | Cancellation | Negative | **Given** an order has been delivered, **when** a cancellation is attempted, **then** it is refused, and the matter is handled as a return or refund. | RULE-CAN-006 |
| VS-047 | Cancellation | Positive | **Given** an order is cancelled by a member of staff, **when** the cancellation is recorded, **then** the record shows who cancelled it, when, and why, and the customer is notified with the reason. | RULE-CAN-008, RULE-CAN-009 |
| VS-048 | Delivery | Negative | **Given** a delivery order is to be paid online and its payment is pending, **when** staff try to dispatch it, **then** the dispatch is refused. | RULE-DLV-006, RULE-PAY-017 |
| VS-049 | Delivery | Positive | **Given** a cash-on-delivery order is confirmed, prepared, and assigned, **when** staff dispatch it, **then** the dispatch is accepted although the order is unpaid. | RULE-DLV-006 |
| VS-050 | Delivery | Negative | **Given** an order has been dispatched, **when** no delivery confirmation has been recorded, **then** the order is not treated as delivered or complete. | RULE-DLV-008, RULE-ORD-012 |
| VS-051 | Delivery | Exception | **Given** a delivery cannot be completed, **when** the failure is recorded, **then** the reason is kept, authorized staff review it and either reschedule the delivery or cancel the order, and goods that come back return to sellable online stock only by a recorded movement after inspection. | RULE-DLV-011, RULE-DLV-013 |
| VS-052 | Pickup | Positive | **Given** all items of a pickup order have been set aside, **when** the order is marked ready, **then** the customer is told where and when to collect. | RULE-PUP-004, RULE-PUP-005 |
| VS-053 | Pickup | Negative | **Given** a pickup order is ready, **when** a person asks for it without a valid pickup code, **then** the goods are not handed over. | RULE-PUP-006, RULE-PUP-007 |
| VS-054 | Pickup | Negative | **Given** a pay-at-pickup order is ready and the collector is verified, **when** no payment has been recorded, **then** the goods are not handed over and the order is not complete. | RULE-PAY-015, RULE-PUP-009 |
| VS-055 | Pickup | Positive | **Given** a pickup order is paid and the collector is verified, **when** collection is confirmed, **then** the order is complete and its stock is deducted once. | RULE-PUP-009, RULE-RSV-011 |
| VS-056 | Pickup | Boundary | **Given** a pickup order is ready and has not been collected, **when** the customer has been notified and still has not collected, **then** the order is not cancelled automatically, authorized staff review it, and its stock is not released before they decide. | RULE-PUP-010, RULE-RSV-014 |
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
| VS-067 | Staff authorization | Exception | **Given** one person holds the roles that request and approve refunds, **when** they try to approve a refund they requested, **then** holding the second role does not make the approval valid; another person approves, or the oversight arrangement approved by the Business Owner is applied and its use is recorded. | RULE-REF-002, RULE-AUT-007 |
| VS-068 | Financial reconciliation | Positive | **Given** payments and refunds have been recorded by all three routes over a period, **when** the Accountant reconciles the period, **then** each payment and refund matches exactly one order, with its currency. | RULE-FIN-001, RULE-FIN-002 |
| VS-069 | Financial reconciliation | Exception | **Given** a deliverer recorded cash collected on several orders, **when** less cash is handed over than was recorded, **then** the difference is recorded as a discrepancy against that collector and is resolved with a record, without changing the original entries. | RULE-FIN-003, RULE-FIN-004 |
| VS-070 | Financial reconciliation | Exception | **Given** a payment has been received from the provider, **when** it cannot be matched to any order, **then** it is recorded as an exception and is not attributed to an order by assumption. | RULE-FIN-002, RULE-PAY-005 |
| VS-071 | Financial reconciliation | Positive | **Given** an order has been paid and partly refunded, **when** its figures are viewed, **then** the total equals its components, and the amount paid less the amount refunded equals the net amount received. | RULE-DAT-008, RULE-PRI-015 |
| VS-072 | Notifications | Exception | **Given** an order has been placed and its payment verified, **when** the confirmation message cannot be sent, **then** the order and payment remain valid, and the failed message is visible to staff. | RULE-NOT-007, RULE-NOT-008 |
| VS-073 | Localization | Negative | **Given** a product has its information in English only, **when** staff try to publish it, **then** it is not published. | RULE-LOC-004, RULE-CAT-007 |
| VS-074 | Localization | Positive | **Given** a customer placed an order with Khmer selected, **when** the order is marked ready for pickup, **then** the message is sent in Khmer. | RULE-LOC-006, RULE-LOC-007 |
| VS-075 | Inventory | Positive | **Given** sellable online stock of a SKU is 30 units and reserved online stock is 5, **when** available online stock is calculated, **then** it is 25. | RULE-INV-003, RULE-INV-006 |
| VS-076 | Reservations | Positive | **Given** sellable online stock is 30 units, of which 5 are reserved for an order, **when** the order is cancelled before handover, **then** sellable online stock is 30, reserved online stock is nil, available online stock is 30, and no goods have moved. | RULE-RSV-007, RULE-INV-003 |
| VS-077 | Reservations | Positive | **Given** sellable online stock is 30 units, of which 5 are reserved for an order, **when** the five units are dispatched or their collection is confirmed, **then** sellable online stock is 25, reserved online stock is nil, available online stock is still 25, and the five units have been deducted once. | RULE-RSV-011, RULE-RSV-012 |
| VS-078 | Reservations | Boundary | **Given** a cash-on-delivery order has been accepted, **when** 15 minutes pass without payment, **then** the order does not expire automatically and its reservation is kept. | RULE-RSV-009, RULE-RSV-013 |
| VS-079 | Inventory | Negative | **Given** every sellable online unit of a SKU is reserved for placed orders, **when** a transfer of that SKU out of the online allocation is attempted, **then** the transfer is refused and the reservations are unaffected. | RULE-INV-024, RULE-INV-023 |
| VS-080 | Inventory | Exception | **Given** a unit of the online allocation has been sold over the counter without a recorded transfer, **when** a count of the online allocation finds the unit missing, **then** the difference is recorded as an exception and corrected only by a recorded, attributed movement. | RULE-INV-021, RULE-INV-019 |
| VS-081 | Inventory | Negative | **Given** a published SKU has no available online stock, **when** a customer views the product and tries to order it, **then** the product is shown with an out-of-stock indicator and no order is placed for it. | RULE-CAT-012, RULE-INV-002 |
| VS-082 | Delivery | Duplicate event | **Given** a delivery has failed and the goods have not come back to the business, **when** authorized staff reschedule it and the goods go out again, **then** stock is not deducted a second time. | RULE-RSV-016, RULE-RSV-012 |
| VS-083 | Delivery | Positive | **Given** the business has configured fulfillment estimates, **when** a customer reaches the point of confirming an order, **then** the estimated delivery or readiness time is shown before they confirm, described as an estimate and not a guarantee. | RULE-DLV-015, RULE-PUP-012 |
| VS-084 | Pickup | Negative | **Given** a person presents a valid pickup code, **when** they ask to see the customer's details or other orders, **then** nothing is disclosed beyond the handover of that order. | RULE-PUP-013 |
| VS-085 | Cancellation | Boundary | **Given** a customer has requested cancellation and staff have not yet decided, **when** the order is examined, **then** the order, its reservation, and its payment are unchanged. | RULE-CAN-002, RULE-CAN-011 |
| VS-086 | Cancellation | Negative | **Given** a delivery order has been dispatched, **when** the customer asks to cancel it, **then** no cancellation request is accepted, and the order continues unless the delivery fails and staff cancel it. | RULE-CAN-007, RULE-CAN-002 |
| VS-087 | Checkout | Negative | **Given** a guest order exists, **when** someone gives its order reference and cannot show control of a contact detail recorded on the order, **then** no order information is disclosed. | RULE-GST-005, RULE-GST-006 |
| VS-088 | Checkout | Boundary | **Given** a customer left items in a cart and the session was interrupted, and a price has since changed, **when** the customer returns, **then** the cart is still there, it shows the current price and availability of each line, and no stock was held for it. | RULE-CART-010, RULE-CART-008 |
| VS-089 | Localization | Positive | **Given** a visitor opens the storefront for the first time, **when** the first page is shown, **then** it is in Khmer, and the visitor can switch to English. | RULE-LOC-008 |
| VS-090 | Staff authorization | Negative | **Given** a refund has been approved by one person, **when** the same person tries to execute it, **then** the execution is not accepted from that person, and the record shows who requested, approved, and executed the refund. | RULE-AUT-006, RULE-AUT-015 |

---

## 38. Unresolved Business Decisions

### 38.1 Status

**The status of every decision is kept in one place: the Consolidated Business Decision Register in BA-002 Section 31.** This section keeps no separate status. It shows which rules each decision affects, using the status and the stage that the register records. Where a statement here differs from the register, the register governs.

The register holds 63 decisions. None is recorded as approved.

| Register status | Decisions |
|---|---|
| Selected by Project Owner — Pending Formal Business Approval | 12 |
| Partially Resolved | 20 |
| Deferred | 11 |
| Unresolved | 20 |
| **Total** | **63** |

| What the decision blocks | Decisions |
|---|---|
| Awaits formal approval only | 12 |
| Blocks the affected software requirements | 3 |
| Blocks implementation of the affected modules | 16 |
| Blocks commercial launch | 25 |
| Can be deferred to a later release | 7 |
| **Total** | **63** |

In the tables below, "Selected" abbreviates the first status. Version 1.0 of this document treated all 60 decisions then known as open. The register has since added UBD-61 to UBD-63.

A rule's open-decision column names only decisions that are still partially resolved, deferred, or unresolved. A decision recorded as selected is cited through its selection (`SEL-`) in the rule's sources instead.


### 38.2 Consolidated Decision Summary

The decision-maker for every row is **the Business Owner (STK-01)**, on the proposal of the project owner (SEL-01). That authority is itself selected and pending formal approval. "Register status" and "What it blocks" are taken from the register.

| Topic | Decisions | Position and business impact | Affected rules | Register status | What it blocks | Depends on | Next step |
|---|---|---|---|---|---|---|---|
| Inventory synchronization | UBD-01 | High. Selected: a separate online inventory allocation (SEL-04). | None directly | Selected | Awaits formal approval only | UBD-61 | Formal approval by the Business Owner, then settle the allocation quantities and the transfer authority. |
| Online allocation quantities and transfers | UBD-61 | High. Decides how much stock the platform can sell at opening and who may move stock between the store and the online allocation. | 6 rules, in: INV | Unresolved | Blocks commercial launch | UBD-47 | Business Owner and Inventory Manager decision before the opening count. |
| Existing business systems | UBD-02 | Selected: the business keeps paper or manual records (SEL-03). No integration is planned. | None directly | Selected | Awaits formal approval only | — | Formal approval by the Business Owner. |
| Opening stock | UBD-05 | High. Selected: a physical stock count and a verified initial import (SEL-05). | None directly | Selected | Awaits formal approval only | UBD-61 | Formal approval, then agree who counts and who verifies. |
| Inventory reservation timing | — | Not open. BR-INV-004 fixes reservation at order placement, and SEL-07 selects the same position. | RULE-RSV-001, RULE-RSV-002 | Not open | Not open | — | None needed. |
| Inventory reservation expiration | UBD-15 | High. Selected conditionally: 15 minutes for an unpaid online order, subject to the payment provider (SEL-08). Not applied automatically to accepted cash-on-delivery or pay-at-pickup orders. | 8 rules, in: RSV, PAY | Partially Resolved | Blocks implementation of the affected modules | UBD-11 | Test the period against the provider once one is selected. |
| Inventory deduction timing | UBD-55 | High. Selected: delivery dispatch or confirmed pickup collection (SEL-09). | None directly | Selected | Awaits formal approval only | — | Formal approval by the Business Owner. |
| Payment gateway | UBD-11 | High. Deferred by the project owner (SEL-42). Fixes payment, verification, and refund capabilities. | 13 rules, in: CUR, RSV, PAY, REF, FIN | Deferred | Blocks implementation of the affected modules | UBD-10 | Deferred. To be resolved before the payment module is implemented. |
| Payment settlement | UBD-10 | High. Deferred (SEL-42). Decides which currencies can be charged and what the Accountant reconciles. | RULE-CUR-011, RULE-CUR-012, RULE-CUR-016, RULE-PAY-006, RULE-FIN-006 | Deferred | Blocks implementation of the affected modules | UBD-11 | Deferred. Follows provider selection. |
| Exchange rate source | UBD-07 | Medium. Deferred (SEL-42). Decides where the rate comes from. | RULE-CUR-005 | Deferred | Blocks implementation of the affected modules | — | Deferred. Business Owner and Accountant decision. |
| Exchange rate updates | UBD-08 | Medium. Deferred (SEL-42). Decides how current KHR prices are. | RULE-CUR-005 | Deferred | Blocks implementation of the affected modules | UBD-07 | Deferred. Business Owner and Accountant decision. |
| Currency rounding | UBD-09 | High. Deferred (SEL-42). Affects every KHR amount shown and charged. | RULE-CUR-009, RULE-LOC-009 | Deferred | Blocks implementation of the affected modules | UBD-10 | Deferred. Accountant recommendation, tested against the cash denominations in use. |
| Refund currency and execution | UBD-21 | High. Deferred (SEL-42). Affects the amount a customer gets back and how it is returned. | 10 rules, in: CUR, DLV, PUP, CAN, RET, REF | Deferred | Blocks implementation of the affected modules | UBD-10, UBD-11 | Deferred. Decide with the payment policies. |
| Delivery providers | UBD-12 | High. Selected: the business's own delivery staff and third-party providers (SEL-11), assigned manually (SEL-14). No provider is named. | 6 rules, in: DLV, NOT | Partially Resolved | Blocks commercial launch | — | Name the providers, and agree how each reports delivery and hands over cash. |
| Delivery service areas | UBD-13 | Medium. Selected: Phnom Penh initially (SEL-12). The boundary is not defined. | RULE-CHK-004, RULE-DLV-002, RULE-LOC-010 | Partially Resolved | Blocks commercial launch | UBD-12 | Business Owner decision on how the area is described. |
| Delivery pricing | UBD-14 | Medium. Undecided (SEL-13). A component of every delivery order's total. Delivery is not assumed to be free. | RULE-PRI-011, RULE-PRI-012, RULE-CHK-010, RULE-REF-012 | Unresolved | Blocks the affected software requirements | UBD-12, UBD-13 | Business Owner decision. |
| Fulfillment estimates | UBD-63 | Medium. Selected: configurable estimates shown before confirmation (SEL-20). The values are not set. | RULE-DLV-015, RULE-PUP-012 | Unresolved | Blocks commercial launch | UBD-12, UBD-33 | Business Owner and Order Manager decision before launch. |
| Guest order verification | UBD-16 | High. Selected: order reference and a verified contact, through a secure mechanism (SEL-29). The mechanism is a design matter. | None directly | Selected | Awaits formal approval only | UBD-25 | Formal approval, then design the mechanism. |
| Pickup verification | UBD-17 | High. Selected: a unique pickup code verified by staff (SEL-16). | None directly | Selected | Awaits formal approval only | UBD-47 | Formal approval. Confirm whether another person may collect with the code. |
| Pickup expiration | UBD-18 | Medium. Selected: no fixed deadline; the customer is notified and staff then review (SEL-17, SEL-18). | None directly | Selected | Awaits formal approval only | UBD-47 | Formal approval, then agree the review routine. |
| Failed delivery procedures | UBD-19 | Medium. Selected in part: staff review, reschedule or cancel, and inspect returned goods (SEL-19). Cash handover and financial consequences are open. | 11 rules, in: RSV, PAY, DLV, CAN, FIN | Partially Resolved | Blocks commercial launch | UBD-12, UBD-21 | Business Owner and Order Manager decision on the remainder. |
| Cancellation eligibility | UBD-40 | High. Selected: customers request cancellation before dispatch or collection, and staff decide (SEL-25). | None directly | Selected | Awaits formal approval only | — | Formal approval, then publish the policy. |
| Return eligibility | UBD-20 | High. Return requests, inspection, and tracking are in Release 1 (SEL-26). The eligibility period is undecided (SEL-27). | 7 rules, in: INV, CUS, CAN, RET | Unresolved | Blocks commercial launch | UBD-29 | Business Owner decision, with legal advice. |
| Refund approval authority | UBD-44 | High. Approval and execution are separate (SEL-10). Who approves is not appointed. | RULE-CAN-005, RULE-REF-001, RULE-REF-002, RULE-REF-003 | Partially Resolved | Blocks commercial launch | UBD-27 | Business Owner decision. |
| Tax and invoicing requirements | UBD-22, UBD-23 | High. Deferred (SEL-38). Affects prices, totals, and records. | RULE-PRI-011, RULE-PRI-013, RULE-CHK-009, RULE-FIN-009 | Deferred | Blocks implementation of the affected modules | UBD-29 | Deferred. Tax advice obtained by the business. |
| Legal and regulatory obligations | UBD-29 | High. Unresolved. Affects privacy, retention, and consumer terms. | 12 rules, in: CUS, GST, CHK, ORD, AUD, NOT, DAT | Unresolved | Blocks commercial launch | — | Legal advice obtained by the business. |
| Staff responsibilities | UBD-27, UBD-43, UBD-47 | High. One employee may hold several roles (SEL-02). Who holds each role is not decided. | 20 rules, in: PRI, CUR, RET, REF, AUT, AUD, INV, PAY, PUP | Partially Resolved | Blocks commercial launch | UBD-30 | Business Owner interview. |
| Approval authority | UBD-30, UBD-45 | High. Selected: the project owner proposes and the Business Owner approves (SEL-01). Whether stock adjustments are a sensitive operation, and who approves them, is open. | RULE-INV-015, RULE-INV-017, RULE-INV-019 | Selected; Partially Resolved | Awaits formal approval only; Blocks commercial launch | — | Formal approval of the decision model. Business Owner decision on adjustments. |
| Financial reconciliation | UBD-46, UBD-59 | High. Deferred (SEL-42). Decides who reconciles, how often, and in which currency. | 6 rules, in: AUT, FIN, CUR | Deferred | Blocks commercial launch; Blocks implementation of the affected modules | UBD-10 | Deferred. Accountant interview. |
| Notification channels | UBD-25 | High. Selected in part: in-platform notifications for registered customers and configurable external channels for all (SEL-32). No external channel or provider is selected. | 16 rules, in: CUS, GST, CHK, PUP, CAN, REF, LOC, NOT | Partially Resolved | Blocks implementation of the affected modules | — | Business Owner decision on the external channels. |
| Bilingual content ownership | UBD-50 | High. Selected in part: an authorized catalog administrator maintains Khmer and English content (SEL-24). Nobody is named, and storefront ownership is unresolved. | RULE-CAT-007, RULE-LOC-003, RULE-LOC-005, RULE-LOC-012 | Partially Resolved | Blocks commercial launch | UBD-41 | Business Owner to name the catalog administrator and a storefront owner. |
| Administration Dashboard language | UBD-24 | Medium. Selected: English initially, prepared for other languages (SEL-34). | None directly | Selected | Awaits formal approval only | — | Formal approval by the Business Owner. |
| Customer support channels | UBD-26 | Medium. Selected: a contact form and configurable contact channels, without live chat (SEL-31). | None directly | Selected | Awaits formal approval only | — | Formal approval by the Business Owner. |
| Accessibility targets | UBD-51 | Medium. Selected: WCAG 2.2 Level AA as a design and testing target (SEL-36). Not a claim of conformance. | None directly | Selected | Awaits formal approval only | UBD-29 | Formal approval, then non-functional requirements. |
| Customer research | UBD-53 | Medium. Unresolved. No research has been carried out. | None directly | Unresolved | Blocks implementation of the affected modules | — | Business Owner decision on scope and budget. |
| Default storefront language and currency presentation | UBD-54 | Medium. Khmer is the default language, with switching to English (SEL-33). Whether both currencies are shown together is open. | RULE-CUR-014, RULE-CUR-018, RULE-CART-009, RULE-LOC-009 | Partially Resolved | Blocks implementation of the affected modules | UBD-09, UBD-10 | Business Owner decision on currency presentation, with the deferred currency policies. |
| Payment exceptions | UBD-57 | High. Deferred (SEL-42). Decides what happens to money received outside the normal course. A late payment never creates an oversold order. | RULE-RSV-015, RULE-PAY-007, RULE-PAY-018 | Deferred | Blocks implementation of the affected modules | UBD-11, UBD-15 | Deferred. Accountant recommendation after provider selection. |
| Order modification and partial fulfillment | UBD-56 | Medium. Unresolved. Decides whether a placed order can change. | RULE-RSV-004, RULE-RSV-017, RULE-ORD-003, RULE-ORD-011, RULE-ORD-016 | Unresolved | Blocks the affected software requirements | — | Business Owner and Order Manager decision. |
| Cart persistence and guest order linking | UBD-58 | Low. Cart persistence is selected (SEL-37) without a retention period. Guest order linking is proposed for consideration in Release 2. | RULE-GST-010, RULE-CART-010, RULE-CART-011 | Partially Resolved | Blocks implementation of the affected modules | UBD-53 | Decide the retention period with the non-functional requirements. |
| Product information and categories | UBD-41, UBD-31, UBD-06 | High. Categories are configurable (SEL-21) and every sellable item has a unique SKU (SEL-06). The minimum product information and the SKU standard are open. | 11 rules, in: CAT, LOC, SKU, CART | Unresolved; Partially Resolved | Blocks commercial launch | UBD-50 | Business Owner and catalog administrator decision. |
| Product reviews | UBD-38, UBD-62 | Low. Reviews come only from registered customers with verified purchases (SEL-22). The release and the moderation policy are open. | RULE-CUS-011 | Partially Resolved; Unresolved | Can be deferred to a later release | — | Decide in Release 2 planning. |
| Launch readiness | UBD-28 | High. Selected: the Business Owner approves launch after acceptance testing and an operational readiness review (SEL-41). The criteria are not set. | RULE-AUT-016 | Partially Resolved | Blocks commercial launch | UBD-29 | Business Owner to set the criteria before acceptance testing. |
| Promotion policy | UBD-60 | Low for Release 1. Needed before Release 2. | RULE-PRM-002, RULE-PRM-003, RULE-PRM-004, RULE-PRM-005, RULE-PRM-006 | Unresolved | Can be deferred to a later release | — | Defer to Release 2 planning. |

### 38.3 Decisions Raised in This Document

Version 1.0 raised six decisions, continuing the numbering then in use, because rules in this document could not be finalized without them. They are now registered in BA-002 Section 31, as Version 1.0 recommended. The classification shown is the one given in Version 1.0. The last column is the position after consolidation, as the register records it.

| ID | Decision | Classification in Version 1.0 | Why existing decisions did not cover it | Position after consolidation |
|---|---|---|---|---|
| UBD-55 | The event at which stock is deducted from sellable stock: order placement, confirmation, or handover. | Required before implementation | BR-INV-004 says stock is held "until the order is fulfilled" and no document says when the stock record falls. UBD-15 concerns only how long a reservation lasts. | **Selected:** delivery dispatch or confirmed pickup collection (SEL-09). Awaits formal approval. |
| UBD-56 | Whether a placed order may be modified, whether an order may be fulfilled in part, and whether an order to be paid in cash needs a check by staff before it is confirmed. | Required before implementation | UBD-40 concerns cancellation only. No document addresses changing or partly fulfilling an order. | Unresolved. |
| UBD-57 | How payments outside the normal course are resolved: a payment verified after its order expired, an overpayment, an underpayment, and a reversal by the provider. | Required before implementation | UBD-15 sets the expiry period, not what happens to money that arrives afterwards. UBD-21 concerns refunds the business chooses to make. | Deferred with the payment policies (SEL-42). Whatever is decided, a late payment never creates an oversold order. |
| UBD-58 | Whether a cart is kept between visits and for how long, what happens to a guest's cart on sign-in, and whether a guest order may be attached to an account. | Required before implementation | BA-004 RG-03 and RG-04 raised these as gaps without a decision identifier. | Partially resolved. Cart persistence is selected (SEL-37). The retention period, a guest's cart on sign-in, and guest order linking are open. |
| UBD-59 | The currency in which the business reports and keeps its accounts, and the point at which a sale is recognized as revenue. | Required before implementation | UBD-10 concerns settlement currency. UBD-22 and UBD-23 concern tax and invoices. Neither covers reporting currency or recognition. | Deferred (SEL-42). |
| UBD-60 | The promotion policy: kinds of discount, coupon codes, limits, combinations, and the effect of cancellation and refund. | Deferrable | Promotions are a Release 2 requirement (BR-SAL-012) with no policy and no decision identifier. | Unresolved. It can wait for Release 2 planning. |

### 38.4 Rules Waiting on Each Decision

The table lists every decision that at least one rule cites, most-cited first. "Pending" counts the rules that cannot be finalized at all until the decision is made.

| Decision | Subject | Register status | What it blocks | Rules citing it | Of which Pending | Domains |
|---|---|---|---|---|---|---|
| UBD-25 | Notification channels and providers | Partially Resolved | Blocks implementation of the affected modules | 16 | 2 | CUS, GST, CHK, PUP, CAN, REF, LOC, NOT |
| UBD-27 | Staff responsibilities | Partially Resolved | Blocks commercial launch | 15 | 1 | PRI, CUR, RET, REF, AUT, AUD |
| UBD-11 | Payment gateway selection | Deferred | Blocks implementation of the affected modules | 13 | 5 | CUR, RSV, PAY, REF, FIN |
| UBD-29 | Legal and regulatory obligations, including consumer protection, personal data, and record retention | Unresolved | Blocks commercial launch | 12 | 5 | CUS, GST, CHK, ORD, AUD, NOT, DAT |
| UBD-19 | Failed delivery procedures, including refused cash-on-delivery orders and the handover of collected cash | Partially Resolved | Blocks commercial launch | 11 | 2 | RSV, PAY, DLV, CAN, FIN |
| UBD-21 | Refund policies | Deferred | Blocks implementation of the affected modules | 10 | 4 | CUR, DLV, PUP, CAN, RET, REF |
| UBD-15 | Inventory reservation expiration | Partially Resolved | Blocks implementation of the affected modules | 8 | 1 | RSV, PAY |
| UBD-20 | Return eligibility | Unresolved | Blocks commercial launch | 7 | 1 | INV, CUS, CAN, RET |
| UBD-12 | Delivery provider selection | Partially Resolved | Blocks commercial launch | 6 | 1 | DLV, NOT |
| UBD-61 | Initial online allocation and allocation transfers | Unresolved | Blocks commercial launch | 6 | 1 | INV |
| UBD-10 | Payment settlement currencies and the currencies the payment gateway accepts | Deferred | Blocks implementation of the affected modules | 5 | 3 | CUR, PAY, FIN |
| UBD-47 | What Store Staff are responsible for | Partially Resolved | Blocks commercial launch | 5 | 1 | INV, PAY, PUP |
| UBD-56 | Whether a placed order may be modified, whether an order may be fulfilled in part, and whether an order to be paid in cash needs a check by staff before it is confirmed | Unresolved | Blocks the affected software requirements | 5 | 2 | RSV, ORD |
| UBD-60 | The promotion policy | Unresolved | Can be deferred to a later release | 5 | 1 | PRM |
| UBD-06 | Existing SKU standards | Partially Resolved | Blocks commercial launch | 4 | 0 | SKU |
| UBD-14 | Delivery pricing | Unresolved | Blocks the affected software requirements | 4 | 2 | PRI, CHK, REF |
| UBD-22 | Tax requirements | Deferred | Blocks implementation of the affected modules | 4 | 2 | PRI, CHK, FIN |
| UBD-31 | Specific product categories and their structure | Partially Resolved | Blocks commercial launch | 4 | 1 | CAT, SKU, CART |
| UBD-41 | Minimum product information required before a product may be published | Unresolved | Blocks commercial launch | 4 | 1 | CAT, LOC |
| UBD-44 | Who has authority to approve refunds, and whether that authority is delegated | Partially Resolved | Blocks commercial launch | 4 | 1 | CAN, REF |
| UBD-46 | Who carries out financial reconciliation, whether the Accountant is an employee or an outside adviser, and how often reconciliation is done | Deferred | Blocks commercial launch | 4 | 1 | AUT, FIN |
| UBD-50 | Who owns the storefront customer experience and the catalog content, including writing and translating product information in Khmer and English | Partially Resolved | Blocks commercial launch | 4 | 0 | CAT, LOC |
| UBD-54 | The default storefront language for a first-time visitor, and whether prices are shown in both currencies together or one at a time | Partially Resolved | Blocks implementation of the affected modules | 4 | 0 | CUR, CART, LOC |
| UBD-13 | Delivery service areas | Partially Resolved | Blocks commercial launch | 3 | 0 | CHK, DLV, LOC |
| UBD-32 | Physical store locations and pickup locations, and how goods reach a pickup location that is not the inventory location | Unresolved | Blocks commercial launch | 3 | 1 | INV, CHK, PUP |
| UBD-43 | The actual organizational structure of the business, and the number of staff | Partially Resolved | Blocks commercial launch | 3 | 1 | AUT |
| UBD-45 | Who has authority to approve or review inventory adjustments | Partially Resolved | Blocks commercial launch | 3 | 0 | INV |
| UBD-57 | How payments outside the normal course are resolved | Deferred | Blocks implementation of the affected modules | 3 | 3 | RSV, PAY |
| UBD-58 | Whether a cart is kept between visits and for how long, what happens to a guest's cart on sign-in, and whether a guest order may be attached to an account | Partially Resolved | Blocks implementation of the affected modules | 3 | 2 | GST, CART |
| UBD-09 | Currency rounding, including how KHR amounts are rounded and presented | Deferred | Blocks implementation of the affected modules | 2 | 1 | CUR, LOC |
| UBD-33 | Business operating hours | Unresolved | Blocks commercial launch | 2 | 0 | PUP |
| UBD-59 | The currency in which the business reports and keeps its accounts, and the point at which a sale is recognized as revenue | Deferred | Blocks implementation of the affected modules | 2 | 1 | CUR, FIN |
| UBD-63 | Fulfillment estimate values | Unresolved | Blocks commercial launch | 2 | 0 | DLV, PUP |
| UBD-03 | Product data import requirements | Partially Resolved | Blocks commercial launch | 1 | 0 | DAT |
| UBD-04 | Historical data migration | Partially Resolved | Can be deferred to a later release | 1 | 0 | DAT |
| UBD-07 | Exchange rate source | Deferred | Blocks implementation of the affected modules | 1 | 1 | CUR |
| UBD-08 | Exchange rate update frequency | Deferred | Blocks implementation of the affected modules | 1 | 1 | CUR |
| UBD-23 | Invoice requirements | Deferred | Blocks implementation of the affected modules | 1 | 1 | FIN |
| UBD-28 | Commercial launch readiness | Partially Resolved | Blocks commercial launch | 1 | 0 | AUT |
| UBD-38 | Release placement of wishlist and of ratings and reviews | Partially Resolved | Can be deferred to a later release | 1 | 0 | CUS |
| UBD-39 | Advanced procurement policies | Unresolved | Can be deferred to a later release | 1 | 0 | SUP |
| UBD-42 | Whether purchase cost is recorded from launch or from Release 2 | Unresolved | Can be deferred to a later release | 1 | 1 | SUP |
| UBD-52 | Which devices staff will use for the Administration Dashboard, including at the store counter and where stock is kept, and whether devices are shared | Partially Resolved | Blocks commercial launch | 1 | 0 | AUT |
| UBD-62 | Product review policy | Unresolved | Can be deferred to a later release | 1 | 0 | CUS |

### 38.5 Decisions That Block Commercial Launch

The register records 25 decisions as blocking commercial launch.

| ID | Decision | Register status | Rules that cite it |
|---|---|---|---|
| UBD-03 | Product data import requirements | Partially Resolved | RULE-DAT-005 |
| UBD-06 | Existing SKU standards | Partially Resolved | RULE-SKU-001, RULE-SKU-002, RULE-SKU-009, RULE-SKU-010 |
| UBD-12 | Delivery provider selection | Partially Resolved | 6 rules, in: DLV, NOT |
| UBD-13 | Delivery service areas | Partially Resolved | RULE-CHK-004, RULE-DLV-002, RULE-LOC-010 |
| UBD-19 | Failed delivery procedures, including refused cash-on-delivery orders and the handover of collected cash | Partially Resolved | 11 rules, in: RSV, PAY, DLV, CAN, FIN |
| UBD-20 | Return eligibility | Unresolved | 7 rules, in: INV, CUS, CAN, RET |
| UBD-27 | Staff responsibilities | Partially Resolved | 15 rules, in: PRI, CUR, RET, REF, AUT, AUD |
| UBD-28 | Commercial launch readiness | Partially Resolved | RULE-AUT-016 |
| UBD-29 | Legal and regulatory obligations, including consumer protection, personal data, and record retention | Unresolved | 12 rules, in: CUS, GST, CHK, ORD, AUD, NOT, DAT |
| UBD-31 | Specific product categories and their structure | Partially Resolved | RULE-CAT-002, RULE-CAT-005, RULE-SKU-005, RULE-CART-005 |
| UBD-32 | Physical store locations and pickup locations, and how goods reach a pickup location that is not the inventory location | Unresolved | RULE-INV-001, RULE-CHK-005, RULE-PUP-002 |
| UBD-33 | Business operating hours | Unresolved | RULE-PUP-005, RULE-PUP-012 |
| UBD-36 | Commercial launch date | Unresolved | None directly |
| UBD-37 | Official business name and platform name | Unresolved | None directly |
| UBD-41 | Minimum product information required before a product may be published | Unresolved | RULE-CAT-005, RULE-CAT-006, RULE-CAT-007, RULE-LOC-004 |
| UBD-43 | The actual organizational structure of the business, and the number of staff | Partially Resolved | RULE-AUT-003, RULE-AUT-007, RULE-AUT-012 |
| UBD-44 | Who has authority to approve refunds, and whether that authority is delegated | Partially Resolved | RULE-CAN-005, RULE-REF-001, RULE-REF-002, RULE-REF-003 |
| UBD-45 | Who has authority to approve or review inventory adjustments | Partially Resolved | RULE-INV-015, RULE-INV-017, RULE-INV-019 |
| UBD-46 | Who carries out financial reconciliation, whether the Accountant is an employee or an outside adviser, and how often reconciliation is done | Deferred | RULE-AUT-009, RULE-FIN-001, RULE-FIN-003, RULE-FIN-008 |
| UBD-47 | What Store Staff are responsible for | Partially Resolved | RULE-INV-021, RULE-PAY-015, RULE-PAY-016, RULE-PUP-003, RULE-PUP-011 |
| UBD-48 | Who is responsible for technical maintenance and support of the platform after launch | Unresolved | None directly |
| UBD-50 | Who owns the storefront customer experience and the catalog content, including writing and translating product information in Khmer and English | Partially Resolved | RULE-CAT-007, RULE-LOC-003, RULE-LOC-005, RULE-LOC-012 |
| UBD-52 | Which devices staff will use for the Administration Dashboard, including at the store counter and where stock is kept, and whether devices are shared | Partially Resolved | RULE-AUT-002 |
| UBD-61 | Initial online allocation and allocation transfers | Unresolved | 6 rules, in: INV |
| UBD-63 | Fulfillment estimate values | Unresolved | RULE-DLV-015, RULE-PUP-012 |

Version 1.0 listed five decisions as critical to launch. Two of them, UBD-01 and UBD-30, are now selected and await formal approval only. Two, UBD-11 and UBD-22, are deferred; the register stages them at implementation of the modules they affect, and those modules must exist before launch. One, UBD-29, is unresolved and is in the table above. All the launch blockers are brought together in [Section 40.8](#408-readiness-for-the-software-requirements-phase).


### 38.6 Decisions Not Cited by Any Rule

No rule's open-decision column names these decisions. Those recorded as Selected are settled as far as the rules are concerned and await formal approval; the rules that follow them cite the selection instead. The others affect the project, its scope, or its organization.

| Decision | Subject | Register status | What it blocks |
|---|---|---|---|
| UBD-01 | Existing retail inventory synchronization | Selected | Awaits formal approval only |
| UBD-02 | Existing inventory and sales systems | Selected | Awaits formal approval only |
| UBD-05 | Opening inventory quantities | Selected | Awaits formal approval only |
| UBD-16 | Guest order verification | Selected | Awaits formal approval only |
| UBD-17 | Pickup verification | Selected | Awaits formal approval only |
| UBD-18 | Uncollected pickup orders | Selected | Awaits formal approval only |
| UBD-24 | Administration Dashboard languages | Selected | Awaits formal approval only |
| UBD-26 | Customer support channels | Selected | Awaits formal approval only |
| UBD-30 | Decision-maker and approver for business documents and release decisions | Selected | Awaits formal approval only |
| UBD-34 | Expected customer and order volume | Unresolved | Blocks the affected software requirements |
| UBD-35 | Operational budget | Unresolved | Blocks implementation of the affected modules |
| UBD-36 | Commercial launch date | Unresolved | Blocks commercial launch |
| UBD-37 | Official business name and platform name | Unresolved | Blocks commercial launch |
| UBD-40 | Cancellation policy | Selected | Awaits formal approval only |
| UBD-48 | Who is responsible for technical maintenance and support of the platform after launch | Unresolved | Blocks commercial launch |
| UBD-49 | How stakeholders prefer to be consulted | Unresolved | Can be deferred to a later release |
| UBD-51 | The accessibility target for the Customer Storefront and the Administration Dashboard | Selected | Awaits formal approval only |
| UBD-53 | Whether customer research will be carried out before design, by whom, and to what extent | Unresolved | Blocks implementation of the affected modules |
| UBD-55 | The event at which stock is deducted from sellable stock | Selected | Awaits formal approval only |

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
| OBJ-01, OBJ-03 | BR-CAT-005 Product Availability | RULE-CAT-004, RULE-CAT-011, RULE-CAT-012, RULE-SKU-008, RULE-CART-002, RULE-CART-006 | VS-081 | BAC-01 |
| OBJ-01 | BR-CAT-006 Product Images | RULE-CAT-005, RULE-CAT-006 | — | BAC-29 |
| OBJ-01, OBJ-06 | BR-CAT-007 Product Visibility and Publication | RULE-CAT-003, RULE-CAT-004, RULE-CAT-005, RULE-CAT-008, RULE-CART-002 | — | BAC-01 |
| OBJ-02 | BR-CAT-008 Bilingual Product Information | RULE-CAT-007, RULE-LOC-004, RULE-LOC-012 | VS-073 | BAC-02 |
| OBJ-01 | BR-CAT-009 Product Search and Filtering | None — see Section 39.2 | — | BAC-01 |
| OBJ-08 | BR-CAT-010 AI-Powered Product Recommendations | None — see Section 39.2 | — | — |
| OBJ-01 | BR-CAT-011 Out-of-Stock Product Visibility | RULE-CAT-012 | VS-081 | BAC-35 |
| OBJ-03 | BR-INV-001 Single Inventory Location | RULE-INV-001 | — | BAC-08 |
| OBJ-03 | BR-INV-002 Accurate Stock Quantities | RULE-SKU-003, RULE-SKU-006, RULE-INV-004, RULE-INV-006, RULE-RSV-012, RULE-SUP-003, RULE-SUP-006 | VS-007, VS-012, VS-013, VS-075, VS-077, VS-082 | BAC-22 |
| OBJ-03 | BR-INV-003 Available and Reserved Inventory | RULE-INV-003, RULE-INV-005, RULE-INV-016 | VS-001, VS-005, VS-075, VS-076 | BAC-08 |
| OBJ-03 | BR-INV-004 Inventory Reservations | RULE-SKU-011, RULE-RSV-001, RULE-RSV-002, RULE-RSV-006, RULE-RSV-008, RULE-RSV-009, RULE-RSV-010, RULE-RSV-011, RULE-RSV-013, RULE-CART-007, RULE-CHK-014, RULE-PAY-013, RULE-CAN-010 | VS-011, VS-012, VS-013, VS-014, VS-015, VS-042, VS-055, VS-077, VS-078 | BAC-09 |
| OBJ-03 | BR-INV-005 Prevention of Overselling | RULE-CAT-004, RULE-INV-002, RULE-INV-004, RULE-INV-005, RULE-INV-016, RULE-INV-024, RULE-RSV-004, RULE-RSV-005, RULE-RSV-015, RULE-CART-006 | VS-002, VS-003, VS-005, VS-010, VS-016, VS-079, VS-081 | BAC-08 |
| OBJ-03, OBJ-06 | BR-INV-006 Stock Movement History | RULE-CAT-009, RULE-INV-007, RULE-INV-008, RULE-INV-009, RULE-INV-010, RULE-INV-023, RULE-RSV-012, RULE-SUP-005, RULE-SUP-006, RULE-AUD-003, RULE-DAT-002 | VS-004, VS-007, VS-009, VS-012, VS-013, VS-026, VS-077, VS-079, VS-082 | BAC-21 |
| OBJ-03 | BR-INV-007 Goods Receiving | RULE-INV-011, RULE-SUP-002, RULE-SUP-003 | VS-006 | BAC-20 |
| OBJ-03, OBJ-06 | BR-INV-008 Inventory Adjustments | RULE-INV-015, RULE-INV-017 | VS-004, VS-064 | BAC-21 |
| OBJ-03 | BR-INV-009 Damaged Inventory | RULE-INV-006, RULE-INV-011, RULE-INV-012, RULE-RET-006 | VS-006, VS-075 | BAC-21 |
| OBJ-03 | BR-INV-010 Returned Inventory | RULE-INV-006, RULE-INV-013 | VS-008, VS-075 | BAC-21 |
| OBJ-03, OBJ-07 | BR-INV-011 Low-Stock Monitoring | RULE-INV-020 | — | BAC-27 |
| OBJ-03 | BR-INV-012 Inventory Reconciliation | RULE-INV-019 | VS-080 | BAC-22 |
| OBJ-06 | BR-INV-013 Accountability for Inventory Changes | RULE-INV-018, RULE-AUT-002, RULE-AUD-009 | — | BAC-21 |
| OBJ-03 | BR-INV-014 Separate Online Stock Allocation | RULE-INV-006, RULE-INV-021, RULE-INV-025 | VS-075, VS-080 | BAC-30 |
| OBJ-08 | BR-INV-015 Multiple Inventory Locations | None — see Section 39.2 | — | — |
| OBJ-03, OBJ-06 | BR-INV-016 Controlled Allocation Transfers | RULE-INV-023, RULE-INV-024 | VS-079 | BAC-30 |
| OBJ-03 | BR-INV-017 Stock Deduction at Handover | RULE-RSV-011, RULE-RSV-016, RULE-CAN-010 | VS-012, VS-055, VS-077, VS-082 | BAC-38 |
| OBJ-01, OBJ-02 | BR-CUS-001 Registered Customer Accounts | RULE-CUS-001, RULE-CUS-002, RULE-CUS-003, RULE-CUS-004, RULE-CUS-005 | — | BAC-05 |
| OBJ-02 | BR-CUS-002 Guest Customer Purchasing | RULE-GST-001, RULE-GST-003, RULE-GST-008 | — | BAC-04 |
| OBJ-05 | BR-CUS-003 Customer Contact Information | RULE-CUS-002, RULE-CUS-003, RULE-GST-007, RULE-CHK-002, RULE-ORD-006 | — | BAC-04 |
| OBJ-01 | BR-CUS-004 Customer Order History | RULE-CUS-008, RULE-GST-010 | — | BAC-05 |
| OBJ-06 | BR-CUS-005 Customer Privacy | RULE-CUS-006, RULE-CUS-009, RULE-CUS-010, RULE-GST-002, RULE-GST-009, RULE-CHK-012, RULE-NOT-009, RULE-NOT-012, RULE-DAT-003 | VS-017 | BAC-32 |
| OBJ-05 | BR-CUS-006 Address Management | RULE-CUS-006, RULE-CHK-003 | VS-022 | BAC-05 |
| OBJ-05 | BR-CUS-007 Customer Communication | RULE-GST-007, RULE-LOC-006, RULE-NOT-010 | VS-074 | BAC-25 |
| OBJ-02, OBJ-06 | BR-CUS-008 Secure Guest Order Lookup | RULE-GST-004, RULE-GST-005, RULE-GST-006, RULE-GST-010 | VS-087 | BAC-06 |
| OBJ-05 | BR-CUS-009 Customer Support | RULE-CUS-013, RULE-GST-008 | — | BAC-28 |
| OBJ-01 | BR-CUS-010 Customer Profile Management | RULE-CUS-007, RULE-DAT-004 | — | BAC-05 |
| OBJ-01 | BR-CUS-011 Wishlist | None — see Section 39.2 | — | — |
| OBJ-01 | BR-CUS-012 Product Ratings and Reviews | RULE-CUS-011 | — | — |
| OBJ-08 | BR-CUS-013 Customer Loyalty Programme | None — see Section 39.2 | — | — |
| OBJ-01, OBJ-05 | BR-CUS-014 Published Customer Policies | RULE-CUS-012 | — | BAC-33 |
| OBJ-01 | BR-CUS-015 Accessibility Target | None — see Section 39.2 | — | BAC-43 |
| OBJ-01, OBJ-02 | BR-CUS-016 Mobile-First Responsive Storefront | None — see Section 39.2 | — | BAC-42 |
| OBJ-01 | BR-SAL-001 Online Product Purchasing | None — see Section 39.2 | — | BAC-07 |
| OBJ-01 | BR-SAL-002 Shopping Cart | RULE-PRI-006, RULE-CART-001, RULE-CART-004, RULE-CART-005, RULE-CART-010, RULE-CART-011 | VS-088 | BAC-07 |
| OBJ-02 | BR-SAL-003 Guest Checkout | RULE-GST-002, RULE-CHK-001 | VS-017 | BAC-04 |
| OBJ-02 | BR-SAL-004 Registered Checkout | RULE-CHK-001 | VS-017 | BAC-05 |
| OBJ-04 | BR-SAL-005 Accurate Pricing | RULE-PRI-002, RULE-PRI-006, RULE-PRI-007, RULE-CART-007, RULE-CART-008, RULE-PRM-001 | VS-014, VS-030, VS-031, VS-088 | BAC-07 |
| OBJ-03 | BR-SAL-006 Stock Availability Validation | RULE-RSV-003, RULE-CART-008, RULE-CHK-008 | VS-002, VS-088 | BAC-08 |
| OBJ-01 | BR-SAL-007 Order Confirmation | RULE-ORD-001, RULE-DAT-001 | VS-024 | BAC-07 |
| OBJ-04 | BR-SAL-008 Transparent Order Totals | RULE-PRI-008, RULE-PRI-009, RULE-PRI-010, RULE-PRI-011, RULE-PRI-012, RULE-PRI-013, RULE-CUR-011, RULE-CUR-014, RULE-CHK-009, RULE-CHK-010, RULE-FIN-009 | VS-023, VS-029, VS-030 | BAC-07 |
| OBJ-02 | BR-SAL-009 Delivery and Pickup Selection | RULE-CHK-004, RULE-CHK-006 | VS-022 | BAC-10 |
| OBJ-02, OBJ-04 | BR-SAL-010 Payment Method Selection | RULE-CHK-007 | VS-018, VS-019 | BAC-11 |
| OBJ-04 | BR-SAL-011 Protection Against Duplicate Orders | RULE-CHK-011, RULE-PAY-011 | VS-020 | BAC-12 |
| OBJ-01 | BR-SAL-012 Promotions and Discounts | RULE-PRM-001, RULE-PRM-002, RULE-PRM-003, RULE-PRM-004, RULE-PRM-005, RULE-PRM-006 | — | — |
| OBJ-01 | BR-SAL-013 Persistent Shopping Cart | RULE-CART-010 | VS-088 | BAC-37 |
| OBJ-01, OBJ-04 | BR-ORD-001 Order Creation | RULE-PRI-007, RULE-PRI-008, RULE-RSV-003, RULE-RSV-004, RULE-CHK-008, RULE-CHK-013, RULE-CHK-014, RULE-CHK-015, RULE-ORD-002, RULE-NOT-007 | VS-002, VS-003, VS-021, VS-024, VS-030, VS-072 | BAC-13 |
| OBJ-05 | BR-ORD-002 Order Identification | RULE-ORD-001 | VS-024 | BAC-13 |
| OBJ-05 | BR-ORD-003 Order Lifecycle Management | RULE-ORD-003, RULE-ORD-008, RULE-ORD-010, RULE-ORD-014, RULE-CAN-006 | VS-028, VS-038, VS-046 | BAC-13 |
| OBJ-05 | BR-ORD-004 Order Status Tracking | RULE-ORD-009 | VS-027 | BAC-13 |
| OBJ-05 | BR-ORD-005 Order Cancellation | RULE-RSV-007, RULE-ORD-011, RULE-CAN-001, RULE-CAN-002, RULE-CAN-003, RULE-CAN-004, RULE-CAN-005, RULE-CAN-008, RULE-CAN-010 | VS-011, VS-044, VS-045, VS-047, VS-076, VS-085, VS-086 | BAC-18 |
| OBJ-04 | BR-ORD-006 Order History | RULE-CAT-009, RULE-CAT-010, RULE-CUS-009, RULE-GST-003, RULE-ORD-013, RULE-ORD-014, RULE-RET-004, RULE-DAT-002, RULE-DAT-003, RULE-DAT-007 | VS-026, VS-028 | BAC-14 |
| OBJ-04 | BR-ORD-007 Order Information Preservation | RULE-CAT-008, RULE-CAT-009, RULE-SKU-010, RULE-SKU-012, RULE-PRI-005, RULE-PRI-014, RULE-CUR-007, RULE-CUR-011, RULE-CUR-013, RULE-CUS-007, RULE-ORD-004, RULE-ORD-005, RULE-ORD-006, RULE-ORD-007, RULE-ORD-011, RULE-PRM-004 | VS-025, VS-026, VS-034 | BAC-14 |
| OBJ-05 | BR-ORD-008 Order Fulfillment | RULE-SKU-011, RULE-RSV-017, RULE-ORD-016 | — | BAC-15 |
| OBJ-05 | BR-ORD-009 Order Completion | RULE-PRI-015, RULE-ORD-012, RULE-PAY-006, RULE-PAY-015, RULE-DLV-009, RULE-CAN-006, RULE-RET-004 | VS-027, VS-041, VS-043, VS-046, VS-050, VS-054, VS-071 | BAC-16 |
| OBJ-05 | BR-ORD-010 Order Exception Handling | RULE-ORD-015 | — | BAC-17 |
| OBJ-05 | BR-ORD-011 Customer Cancellation Requests | RULE-CAN-002, RULE-CAN-007, RULE-CAN-011 | VS-085, VS-086 | BAC-18 |
| OBJ-02, OBJ-04 | BR-PAY-001 Online Payment | RULE-CUR-012, RULE-PAY-001, RULE-PAY-019 | — | BAC-11 |
| OBJ-02 | BR-PAY-002 Cash on Delivery | RULE-RSV-013, RULE-ORD-003, RULE-PAY-001, RULE-PAY-014, RULE-DLV-009 | VS-038, VS-043, VS-078 | BAC-11 |
| OBJ-02 | BR-PAY-003 Pay at Pickup | RULE-RSV-013, RULE-ORD-003, RULE-PAY-001, RULE-PAY-015 | VS-038, VS-054, VS-078 | BAC-11 |
| OBJ-04 | BR-PAY-004 Payment Verification | RULE-RSV-015, RULE-ORD-003, RULE-PAY-002, RULE-PAY-003, RULE-PAY-006, RULE-PAY-007, RULE-PAY-010, RULE-PAY-012, RULE-PAY-017, RULE-PUP-008, RULE-NOT-007 | VS-016, VS-038, VS-039, VS-041, VS-042, VS-048, VS-072 | BAC-12 |
| OBJ-04 | BR-PAY-005 Payment Transaction Tracking | RULE-PAY-004, RULE-PAY-005, RULE-PAY-009, RULE-PAY-018, RULE-FIN-002, RULE-DAT-001 | VS-040, VS-068, VS-070 | BAC-26 |
| OBJ-04 | BR-PAY-006 Payment Status Management | RULE-ORD-009, RULE-FIN-005 | VS-027 | BAC-13 |
| OBJ-04 | BR-PAY-007 Duplicate Payment Prevention | RULE-CHK-011, RULE-PAY-008, RULE-PAY-009 | VS-020, VS-040 | BAC-12 |
| OBJ-04 | BR-PAY-008 Refund Management | RULE-PAY-019, RULE-REF-007, RULE-REF-011 | — | BAC-19 |
| OBJ-03, OBJ-04 | BR-PAY-009 Failed Payment Handling | RULE-RSV-009, RULE-RSV-010, RULE-PAY-010, RULE-PAY-011, RULE-PAY-013, RULE-NOT-003 | VS-015, VS-042, VS-078 | BAC-12 |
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
| OBJ-02, OBJ-05 | BR-FUL-001 Home Delivery | RULE-PRI-012, RULE-CHK-003, RULE-CHK-004, RULE-DLV-001, RULE-DLV-002, RULE-DLV-015 | VS-022, VS-083 | BAC-15 |
| OBJ-02, OBJ-05 | BR-FUL-002 In-Store Pickup | RULE-CHK-005, RULE-PUP-001, RULE-PUP-002 | — | BAC-16 |
| OBJ-05 | BR-FUL-003 Delivery Preparation | RULE-DLV-003, RULE-DLV-006 | VS-048, VS-049 | BAC-15 |
| OBJ-05 | BR-FUL-004 Packaging | RULE-DLV-004 | — | BAC-15 |
| OBJ-05 | BR-FUL-005 Delivery Assignment | RULE-DLV-005, RULE-DLV-006, RULE-DLV-014 | VS-048, VS-049 | BAC-15 |
| OBJ-05 | BR-FUL-006 Delivery Status Tracking | RULE-DLV-007 | — | BAC-15 |
| OBJ-05 | BR-FUL-007 Delivery Confirmation | RULE-RSV-011, RULE-DLV-008 | VS-012, VS-050, VS-055, VS-077 | BAC-15 |
| OBJ-05 | BR-FUL-008 Pickup Preparation | RULE-PUP-003, RULE-PUP-004 | VS-052 | BAC-16 |
| OBJ-05 | BR-FUL-009 Ready-for-Pickup Notification | RULE-PUP-004, RULE-PUP-005, RULE-PUP-012 | VS-052, VS-083 | BAC-16 |
| OBJ-05, OBJ-06 | BR-FUL-010 Customer Pickup Verification | RULE-PUP-006, RULE-PUP-007, RULE-PUP-011, RULE-PUP-013 | VS-053, VS-084 | BAC-16 |
| OBJ-05 | BR-FUL-011 Pickup Completion | RULE-RSV-011, RULE-PUP-009, RULE-PUP-011 | VS-012, VS-054, VS-055, VS-077 | BAC-16 |
| OBJ-05 | BR-FUL-012 Failed Delivery Handling | RULE-RSV-016, RULE-DLV-011, RULE-DLV-012, RULE-DLV-013, RULE-CAN-007 | VS-051, VS-082, VS-086 | BAC-17 |
| OBJ-03, OBJ-05 | BR-FUL-013 Uncollected Pickup Order Handling | RULE-RSV-014, RULE-PUP-010 | VS-056 | BAC-17 |
| OBJ-05, OBJ-08 | BR-FUL-014 Third-Party Delivery Provider Integration | None — see Section 39.2 | — | — |
| OBJ-05 | BR-FUL-015 Fulfillment Estimates | RULE-DLV-015, RULE-PUP-012 | VS-083 | BAC-41 |
| OBJ-05 | BR-RET-001 Return Request Management | RULE-RET-001 | — | BAC-39 |
| OBJ-05 | BR-RET-002 Return Eligibility Assessment | RULE-CHK-012, RULE-RET-002, RULE-RET-003 | — | BAC-33 |
| OBJ-04, OBJ-06 | BR-RET-003 Refund Approval | RULE-CAN-005, RULE-RET-007, RULE-REF-001, RULE-REF-002, RULE-AUD-004 | VS-045, VS-057, VS-058, VS-067 | BAC-19 |
| OBJ-04 | BR-RET-004 Refund Processing | RULE-CUR-015, RULE-REF-004, RULE-REF-005, RULE-REF-006, RULE-REF-008, RULE-REF-009, RULE-REF-011, RULE-REF-012 | VS-057, VS-059, VS-060, VS-061, VS-062, VS-063 | BAC-19 |
| OBJ-03 | BR-RET-005 Product Condition Assessment | RULE-RET-005 | — | BAC-39 |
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
| OBJ-02 | BR-LOC-003 Language Selection | RULE-LOC-002, RULE-LOC-008 | VS-089 | BAC-02 |
| OBJ-02 | BR-LOC-004 Bilingual Customer-Facing Content | RULE-LOC-003, RULE-LOC-004, RULE-LOC-005, RULE-LOC-012 | VS-073 | BAC-02 |
| OBJ-02 | BR-LOC-005 Local Currency Presentation | RULE-CUR-009, RULE-LOC-009 | — | BAC-03 |
| OBJ-02 | BR-LOC-006 Khmer Text Rendering | RULE-LOC-013 | — | BAC-02 |
| OBJ-02, OBJ-05 | BR-LOC-007 Cambodia-Compatible Contact and Address Information | RULE-CHK-002, RULE-LOC-010 | — | BAC-10 |
| OBJ-02 | BR-LOC-008 Consistent Localized Customer Communication | RULE-LOC-006, RULE-LOC-007, RULE-NOT-006 | VS-074 | BAC-25 |
| OBJ-06 | BR-LOC-009 Administration Dashboard Language | RULE-LOC-011 | — | BAC-36 |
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
| OBJ-05 | BR-ADM-011 Responsive Administration Dashboard | None — see Section 39.2 | — | BAC-42 |
| OBJ-06 | BR-SEC-001 Role-Based Staff Access | RULE-AUT-001, RULE-AUT-011, RULE-AUT-012 | VS-032, VS-036, VS-058, VS-064 | BAC-23 |
| OBJ-06 | BR-SEC-002 Separation of Business Responsibilities | RULE-INV-017, RULE-REF-002, RULE-AUT-006, RULE-AUT-007, RULE-AUT-009, RULE-AUT-012, RULE-AUT-014, RULE-AUT-015, RULE-AUD-007 | VS-067, VS-090 | BAC-40 |
| OBJ-06 | BR-SEC-003 Protection of Sensitive Customer Information | RULE-CUS-004, RULE-CUS-005, RULE-AUT-010, RULE-AUD-006, RULE-NOT-012, RULE-DAT-004 | VS-066 | BAC-32 |
| OBJ-06 | BR-SEC-004 Protection of Financial Information | RULE-AUT-010, RULE-AUD-006 | VS-066 | BAC-32 |
| OBJ-06 | BR-SEC-005 Authorization for Sensitive Operations | RULE-PRI-004, RULE-AUT-003, RULE-AUT-005, RULE-AUT-008, RULE-AUT-015, RULE-AUD-003, RULE-AUD-004 | VS-032, VS-090 | BAC-23 |
| OBJ-06 | BR-SEC-006 Administrative Audit Logs | RULE-ORD-010, RULE-CAN-008, RULE-AUT-002, RULE-AUT-007, RULE-AUT-011, RULE-AUT-014, RULE-AUD-001, RULE-AUD-002, RULE-AUD-005, RULE-AUD-007, RULE-AUD-008 | VS-032, VS-036, VS-047, VS-058, VS-064, VS-065, VS-067 | BAC-24 |
| OBJ-06 | BR-SEC-007 Accountability for Business Changes | RULE-SKU-010, RULE-PRI-004, RULE-CUR-004, RULE-AUT-013, RULE-AUD-002 | VS-032, VS-036 | BAC-24 |
| OBJ-04, OBJ-06 | BR-SEC-008 Prevention of Unauthorized Refunds | RULE-REF-001, RULE-REF-003 | VS-057, VS-058 | BAC-23 |
| OBJ-03, OBJ-06 | BR-SEC-009 Prevention of Unauthorized Inventory Adjustments | RULE-INV-015, RULE-INV-017 | VS-004, VS-064 | BAC-23 |
| OBJ-06 | BR-SEC-010 Secure Access to Customer Order Information | RULE-CUS-008, RULE-GST-004, RULE-GST-005, RULE-PUP-013 | VS-084, VS-087 | BAC-06 |
| OBJ-05 | BR-NOT-001 Order Confirmation Notification | RULE-NOT-001, RULE-NOT-006, RULE-NOT-008 | VS-072 | BAC-25 |
| OBJ-04, OBJ-05 | BR-NOT-002 Payment Confirmation Notification | RULE-NOT-002 | — | BAC-25 |
| OBJ-05 | BR-NOT-003 Order Status Update Notifications | RULE-NOT-004 | — | BAC-25 |
| OBJ-05 | BR-NOT-004 Delivery Update Notifications | RULE-NOT-005 | — | BAC-25 |
| OBJ-05 | BR-NOT-005 Ready-for-Pickup Notification Delivery | RULE-PUP-005 | VS-052 | BAC-16 |
| OBJ-05 | BR-NOT-006 Cancellation Notifications | RULE-CAN-009 | VS-047 | BAC-18 |
| OBJ-04, OBJ-05 | BR-NOT-007 Refund Notifications | RULE-REF-013 | — | BAC-19 |
| OBJ-05 | BR-NOT-008 Operational Exception Notifications | RULE-NOT-008, RULE-NOT-011 | VS-072 | BAC-17 |
| OBJ-05 | BR-NOT-009 In-App Notifications | RULE-NOT-010 | — | BAC-25 |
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
| OBJ-03 | BR-MIG-006 Opening Stock Establishment | RULE-INV-008, RULE-INV-022, RULE-INV-025 | VS-007, VS-009 | BAC-22 |
| OBJ-08 | BR-MIG-007 Business Process Transition | None — see Section 39.2 | — | BAC-31 |
| OBJ-06, OBJ-08 | BR-MIG-008 Staff Onboarding | None — see Section 39.2 | — | BAC-31 |
| OBJ-08 | BR-MIG-009 Commercial Launch Readiness | RULE-AUT-016 | — | BAC-31 |
| OBJ-08 | BR-MIG-010 Post-Launch Operational Support | None — see Section 39.2 | — | BAC-34 |
| OBJ-08 | BR-MIG-011 Historical Data Migration | RULE-DAT-006 | — | — |
| OBJ-08 | BR-MIG-012 Business Acceptance Testing | RULE-AUT-016 | — | BAC-31 |

### 39.2 Requirements Without Business Rules

30 of the 180 requirements have no business rule. That is expected: a rule constrains behavior, and these requirements either describe a capability, a report, or a one-off activity, or lie outside the planned releases.

| Requirement | Priority and release | Why no rule is expected |
|---|---|---|
| BR-CAT-009 Product Search and Filtering | Should Have, R1 | A discovery capability that does not constrain commercial behavior. What a search may return is already limited by the visibility rules (RULE-CAT-003, RULE-CAT-010). |
| BR-CAT-010 AI-Powered Product Recommendations | Won't Have, R3 | Excluded from the planned releases (Won't Have). No rule is written for a capability that is not planned. |
| BR-INV-015 Multiple Inventory Locations | Won't Have, R3 | Excluded from the planned releases (Won't Have). No rule is written for a capability that is not planned. |
| BR-CUS-011 Wishlist | Could Have, R2 | Could Have, Release 2, and its placement is undecided (UBD-38). Rules will be written if it is scheduled. A saved product would carry no reservation or price guarantee (RULE-CART-007). |
| BR-CUS-013 Customer Loyalty Programme | Won't Have, R3 | Excluded from the planned releases (Won't Have). No rule is written for a capability that is not planned. |
| BR-CUS-015 Accessibility Target | Must Have, R1 | A design and testing target, to be turned into non-functional requirements. It does not constrain commercial behavior, and it is not a claim that the platform conforms. |
| BR-CUS-016 Mobile-First Responsive Storefront | Must Have, R1 | A design approach for the storefront, to be turned into non-functional requirements. It does not constrain commercial behavior. |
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
| BR-ADM-011 Responsive Administration Dashboard | Should Have, R1 | A design approach for the Administration Dashboard, to be turned into non-functional requirements. The rules that constrain what staff do are in the corresponding domains. |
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
| BR-MIG-010 Post-Launch Operational Support | Should Have, R1 | A one-off transition activity before launch, not a standing rule. |

### 39.3 Cross-Reference by Domain

Stakeholders are the proposed owners. Personas are those of BA-004 most affected. None is confirmed or validated.

| Domain | Rules | Objectives served | Proposed owner | Personas most affected | Confirmed decisions cited | Open decisions cited | Requirement gaps |
|---|---|---|---|---|---|---|---|
| Product and Catalog | 12 | OBJ-01, OBJ-02, OBJ-03, OBJ-04, OBJ-06 | STK-02 | PER-ADM-002, PER-CUS-003 | DEC-06 | UBD-31, UBD-41, UBD-50 | RG-07 |
| Product Variant and SKU | 12 | OBJ-01, OBJ-03, OBJ-04, OBJ-05, OBJ-06 | STK-02 | PER-ADM-002, PER-ADM-003 | — | UBD-06, UBD-31 | — |
| Pricing | 16 | OBJ-01, OBJ-02, OBJ-04, OBJ-05, OBJ-06 | STK-01 | PER-ADM-001, PER-CUS-001 | DEC-08 | UBD-14, UBD-22, UBD-27 | RG-02 |
| Currency Conversion | 18 | OBJ-02, OBJ-04, OBJ-06, OBJ-07 | STK-05 | PER-ADM-005, PER-CUS-001 | DEC-07, DEC-09 | UBD-07, UBD-08, UBD-09, UBD-10, UBD-11, UBD-21, UBD-27, UBD-54, UBD-59 | — |
| Inventory | 25 | OBJ-03, OBJ-06, OBJ-07 | STK-03 | PER-ADM-003, PER-CND-001 | DEC-05, DEC-22 | UBD-20, UBD-32, UBD-45, UBD-47, UBD-61 | — |
| Inventory Reservation | 17 | OBJ-01, OBJ-02, OBJ-03, OBJ-04, OBJ-05, OBJ-06 | STK-03 | PER-ADM-003, PER-ADM-004 | — | UBD-11, UBD-15, UBD-19, UBD-56, UBD-57 | RG-03 |
| Customer Account | 13 | OBJ-01, OBJ-02, OBJ-04, OBJ-05, OBJ-06 | STK-06 | PER-CUS-002, PER-ADM-006 | DEC-10 | UBD-20, UBD-25, UBD-29, UBD-38, UBD-62 | RG-05 |
| Guest Customer | 10 | OBJ-01, OBJ-02, OBJ-04, OBJ-05, OBJ-06 | STK-06 | PER-CUS-001, PER-ADM-006 | DEC-10 | UBD-25, UBD-29, UBD-58 | RG-04 |
| Shopping Cart | 11 | OBJ-01, OBJ-02, OBJ-03, OBJ-04, OBJ-06 | STK-01 | PER-CUS-001, PER-CUS-002 | — | UBD-31, UBD-54, UBD-58 | RG-03, RG-08 |
| Checkout | 15 | OBJ-01, OBJ-02, OBJ-03, OBJ-04, OBJ-05, OBJ-06 | STK-01 | PER-CUS-001, PER-CUS-002 | DEC-10, DEC-11, DEC-12, DEC-13 | UBD-13, UBD-14, UBD-22, UBD-25, UBD-29, UBD-32 | RG-01, RG-02, RG-08 |
| Order Management | 16 | OBJ-01, OBJ-02, OBJ-04, OBJ-05, OBJ-06 | STK-04 | PER-ADM-004, PER-CUS-002 | — | UBD-29, UBD-56 | RG-05 |
| Payment | 20 | OBJ-02, OBJ-03, OBJ-04, OBJ-05, OBJ-06 | STK-05 | PER-ADM-005, PER-CUS-001 | DEC-12, DEC-13 | UBD-10, UBD-11, UBD-15, UBD-19, UBD-47, UBD-57 | RG-08 |
| Delivery | 15 | OBJ-02, OBJ-04, OBJ-05, OBJ-06 | STK-04 | PER-ADM-004, PER-CND-002 | DEC-11 | UBD-12, UBD-13, UBD-19, UBD-21, UBD-63 | RG-06 |
| Store Pickup | 13 | OBJ-02, OBJ-03, OBJ-04, OBJ-05, OBJ-06 | STK-04 | PER-ADM-004, PER-CND-001 | DEC-11 | UBD-21, UBD-25, UBD-32, UBD-33, UBD-47, UBD-63 | RG-06 |
| Cancellation | 11 | OBJ-03, OBJ-04, OBJ-05, OBJ-06 | STK-04 | PER-ADM-004, PER-ADM-006 | DEC-18 | UBD-19, UBD-20, UBD-21, UBD-25, UBD-44 | RG-02 |
| Return | 8 | OBJ-03, OBJ-04, OBJ-05, OBJ-06, OBJ-07 | STK-06 | PER-ADM-006, PER-ADM-003 | — | UBD-20, UBD-21, UBD-27 | RG-02 |
| Refund | 14 | OBJ-04, OBJ-05, OBJ-06, OBJ-07 | STK-05 | PER-ADM-005, PER-ADM-001 | — | UBD-11, UBD-14, UBD-21, UBD-25, UBD-27, UBD-44 | RG-02 |
| Supplier and Goods Receiving | 10 | OBJ-03, OBJ-04, OBJ-06, OBJ-07 | STK-03 | PER-ADM-003 | DEC-23 | UBD-39, UBD-42 | — |
| Promotion and Discount | 6 | OBJ-01, OBJ-04 | STK-01 | PER-ADM-001 | — | UBD-60 | — |
| Localization | 13 | OBJ-02, OBJ-05, OBJ-06 | STK-01 | PER-CUS-003, PER-ADM-002 | DEC-06 | UBD-09, UBD-13, UBD-25, UBD-41, UBD-50, UBD-54 | RG-01 |
| Staff Authorization | 16 | OBJ-04, OBJ-06, OBJ-08 | STK-01 | PER-ADM-001, PER-ADM-002 | DEC-20 | UBD-27, UBD-28, UBD-43, UBD-46, UBD-52 | — |
| Audit and Accountability | 9 | OBJ-03, OBJ-04, OBJ-06 | STK-01 | PER-ADM-001 | DEC-21 | UBD-27, UBD-29 | — |
| Customer Notification | 12 | OBJ-01, OBJ-02, OBJ-03, OBJ-04, OBJ-05, OBJ-06 | STK-06 | PER-CUS-001, PER-ADM-006 | DEC-24 | UBD-12, UBD-25, UBD-29 | RG-06 |
| Financial Reconciliation | 11 | OBJ-04, OBJ-06, OBJ-07 | STK-05 | PER-ADM-005, PER-ADM-001 | — | UBD-10, UBD-11, UBD-19, UBD-22, UBD-23, UBD-46, UBD-59 | — |
| Data Integrity and Historical Record | 8 | OBJ-01, OBJ-03, OBJ-04, OBJ-06, OBJ-08 | STK-01 | PER-ADM-001 | — | UBD-03, UBD-04, UBD-29 | RG-04 |

### 39.4 Traceability Check

| Check | Result |
|---|---|
| Rules with a unique identifier, numbered without gaps in each domain | 331 of 331 |
| Rule sources that exist in BA-001 or BA-002 | All; 216 distinct sources |
| Confirmed and Derived rules citing at least one confirmed source | 190 of 190 |
| Selected rules citing the project-owner selection they rest on | 44 of 44 |
| Rules whose open-decision column names a decision the register records as selected | None |
| Pending Decision rules citing the decision they wait for | 39 of 39 |
| Derived, Selected, and Proposed rules with a stated basis | 196 of 196 |
| Business requirements with at least one rule | 150 of 180 |
| Business requirements without a rule, each with a stated reason | 30 |
| Rules exercised by at least one validation scenario | 131 of 331; the rest are traced to acceptance criteria or verified by inspection |
| Validation scenarios, each citing existing rules | 90 |
| Invariants and exception cases, each citing existing rules | 19 and 21 |
| Distinct decisions cited, all found in the BA-002 register (BA-002 Section 31) | 63 of 63 |
| Distinct acceptance criteria cited, all found in BA-002 | 43 of 43 |
| Rules unchanged from Version 1.0, compared field by field | 249 of 249 |
| Version 1.0 rule identifiers still present, none renumbered or reused | 321 of 321 |
| Version 1.0 scenario, invariant, and exception identifiers kept in place | 74, 16, and 19 |
| Decision identifiers | UBD-01 to UBD-63, as in the register; none added by this document in Version 1.1 |
| Illustrative inventory lifecycle checked for arithmetic consistency | 8 of 8 steps |
| Allocation example checked: available online = sellable online − reserved online | 3 of 3 rows |
| Identifiers created for functional requirements, interfaces, data, or components | None |
| Selections recorded as formally approved, or rules recorded as Selected without a cited selection | None |

---

## 40. Business Analysis Completion Assessment

This section assesses Phase 01 as a whole after the consolidation of BA-001 to BA-005. **It does not declare the phase approved.** The project owner proposes and the Business Owner approves (SEL-01). No formal approval by the Business Owner has been recorded for any of the five documents or for any selection, and none is claimed.

### 40.1 Documents Consolidated

All five documents have the status Consolidated Planning Baseline — Pending Formal Business Approval.

| Document | Version | What it establishes | What it leaves open |
|---|---|---|---|
| BA-001 Business Overview | 1.2 | 25 confirmed decisions, 42 project-owner selections, 8 objectives, 17 business principles, 6 workflows, scope by release | Formal approval of the selections |
| BA-002 Business Requirements | 1.1 | 180 requirements, 43 acceptance criteria, and the single register of 63 decisions | 49 requirements are Proposed and 5 are Pending Decision; no requirement is approved by a named approver |
| BA-003 Stakeholder Analysis | 1.1 | 16 stakeholders, a RACI of 35 activities, 8 separation-of-duty concerns, the decision model | Every responsibility is proposed; no stakeholder has been consulted |
| BA-004 User Personas | 1.1 | 11 hypothesis-based personas, 8 requirement gaps with the project owner's direction on each, a research plan | No persona is validated; no research has been done |
| BA-005 Business Rules | 1.1 | 331 rules, 8 state models, 12 decision tables, 19 invariants, 21 exception cases, 90 validation scenarios | 44 rules rest on selections awaiting approval, 58 need approval, and 39 need a decision first |

### 40.2 What Is Confirmed, Selected, and Open

- **Confirmed.** DEC-01 to DEC-25 in BA-001. 97 of the 180 requirements have the status Confirmed in BA-002. 96 rules are Confirmed and 94 are Derived from confirmed sources.
- **Selected by the project owner, pending formal approval.** SEL-01 to SEL-42 in BA-001 Section 3.2. Four of them record that a matter stays undecided or deferred: delivery pricing (SEL-13), the return eligibility period (SEL-27), tax and invoicing (SEL-38), and the payment and currency policies (SEL-42). 29 requirements and 44 rules have the status Selected. 12 decisions in the register are recorded as selected.
- **Open.** Everything else: Proposed and Pending Decision requirements and rules, and the 20 partially resolved, 11 deferred, and 20 unresolved decisions.

Nothing in the five documents has been formally approved by the Business Owner.

### 40.3 What Still Needs Approval or Decision

| Item | Count | Where |
|---|---|---|
| Requirements with status Selected, awaiting formal approval | 29 | BA-002 Section 14 |
| Requirements with status Proposed | 49 | BA-002 Section 14 |
| Requirements with status Pending Decision | 5 | BA-002 Section 14 |
| Business rules classified Selected, awaiting formal approval | 44 | Sections 8 to 31 |
| Business rules classified Proposed | 58 | Sections 8 to 31 |
| Business rules classified Pending Decision | 39 | Sections 8 to 31 |
| Derived rules whose derivation the business should confirm | 94 | Sections 8 to 31 |
| Decisions selected, awaiting formal approval only | 12 | BA-002 Section 31 |
| Decisions partially resolved | 20 | BA-002 Section 31 |
| Decisions deferred | 11 | BA-002 Section 31 |
| Decisions unresolved | 20 | BA-002 Section 31 |
| Decisions that block commercial launch | 25 | [Section 38.5](#385-decisions-that-block-commercial-launch) |
| Stakeholder responsibilities, all proposed | 35 activities | BA-003 Sections 14 and 18 |
| Additional stakeholders proposed | 7 (STK-10 to STK-16) | BA-003 Section 7 |
| Unvalidated behavioral assumptions | 18 | BA-004 Section 14 |
| Requirement gaps proposed for Release 2 or for deferral | 3 (RG-04, RG-05, RG-07) | [Section 36.3](#363-requirement-gaps-from-ba-004) |
| Discovery items not yet gathered | 16 | BA-002, items with the prefix `DISC` |

### 40.4 Operational Policies: Selected, Deferred, and Open

Every position marked Selected is pending formal approval. Nothing deferred or open has been given a default.

| Policy | Position after consolidation | Decisions still open | Rules |
|---|---|---|---|
| How store sales are kept apart from online stock | **Selected:** separate online inventory allocation (SEL-04); opening stock by physical count and verified import (SEL-05) | UBD-61 | RULE-INV-006, RULE-INV-021 to RULE-INV-025 |
| Reservation and deduction | **Selected:** reserve at order placement (SEL-07); 15 minutes for an unpaid online order, conditional on the payment provider (SEL-08); deduct at delivery dispatch or confirmed pickup collection (SEL-09) | UBD-15, UBD-57 | RULE-RSV-002, RULE-RSV-009, RULE-RSV-011, RULE-RSV-015, RULE-PAY-013 |
| Cancellation | **Selected:** customers request cancellation before dispatch or collection, and staff decide (SEL-25) | None. The grounds for refusing a request are not defined | RULE-CAN-002, RULE-CAN-007, RULE-CAN-011, and DT-06 |
| Returns | **Selected:** return requests, inspection, and tracking in Release 1 (SEL-26); returned goods inspected and classified before restoring stock (SEL-28). **Undecided:** the eligibility period (SEL-27) | UBD-20 | RULE-RET-001, RULE-RET-002, RULE-RET-005, RULE-INV-014 |
| Refunds | **Selected:** approval and execution are separate (SEL-10). **Deferred:** refund currency and execution (SEL-42). The approver is not appointed | UBD-21, UBD-44 | RULE-REF-002, RULE-REF-003, RULE-REF-011, RULE-REF-012, RULE-CUR-015 |
| Tax and invoices | **Deferred** (SEL-38) | UBD-22, UBD-23 | RULE-PRI-013, RULE-FIN-009 |
| Exchange rate source and updates, rounding, transaction and settlement currency | **Deferred** (SEL-42) | UBD-07, UBD-08, UBD-09, UBD-10 | RULE-CUR-005, RULE-CUR-009, RULE-CUR-012, RULE-CUR-016 |
| Payment provider, instruments, retry, late payment, settlement, and reconciliation | **Deferred** (SEL-42). No provider is selected | UBD-11, UBD-57, UBD-46, UBD-59 | RULE-PAY-011, RULE-PAY-019, RULE-RSV-015, RULE-FIN-001 |
| Delivery | **Selected:** own delivery staff and third-party providers (SEL-11); Phnom Penh initially (SEL-12); manual assignment (SEL-14); confirmation by authorized staff (SEL-15); failed deliveries reviewed by staff (SEL-19); configurable estimates (SEL-20). **Undecided:** delivery pricing, which is not assumed to be free (SEL-13) | UBD-12, UBD-13, UBD-14, UBD-19, UBD-63 | RULE-DLV-002, RULE-DLV-005, RULE-DLV-008, RULE-DLV-011, RULE-DLV-012, RULE-DLV-014, RULE-DLV-015, RULE-PRI-012 |
| Pickup | **Selected:** unique pickup code verified by staff (SEL-16); no fixed deadline (SEL-17); uncollected orders notified and then reviewed by staff (SEL-18) | UBD-47, UBD-32, UBD-33 | RULE-PUP-007, RULE-PUP-010, RULE-PUP-011, RULE-PUP-013, RULE-RSV-014 |
| Guest order verification | **Selected** as a policy (SEL-29). The mechanism is a design matter | None | RULE-GST-006 |
| Sensitive operations and stock adjustments | **Selected:** separate approval and execution, with Business Owner oversight (SEL-10). Applying it to stock adjustments is proposed | UBD-45, UBD-27, UBD-43 | RULE-AUT-006, RULE-AUT-007, RULE-AUT-015, RULE-INV-017 |
| Customer policies and launch approval | **Selected:** policies published before launch (SEL-40); the Business Owner approves launch after acceptance testing and a readiness review (SEL-41) | UBD-28, UBD-29 | RULE-CUS-012, RULE-AUT-016 |
| Personal data and record retention | **Unresolved** | UBD-29 | RULE-DAT-003, RULE-DAT-007, RULE-GST-009, RULE-AUD-008 |

### 40.5 Conflicts and Inconsistencies Between Documents

Version 1.0 recorded twelve findings. The consolidation acted on them as follows.

| # | Finding in Version 1.0 | Outcome |
|---|---|---|
| 1 | "Project owner" was used without being related to the Business Owner. | **Corrected.** BA-001 Section 3.3 states that the project owner proposes and the Business Owner approves (SEL-01). |
| 2 | Stakeholders STK-10 to STK-16 are not in BA-001. | **Not corrected.** BA-001 keeps STK-01 to STK-09. BA-003 remains the source for STK-10 to STK-16. |
| 3 | Three requirements were owned by the role they control, and five more had a doubtful owner. | **Corrected in part.** BR-SEC-008, BR-SEC-009, and BR-RET-003 are now proposed to the Business Owner. The change of owner for the checkout requirements was not made, because storefront ownership is unresolved (UBD-50). BA-003 Section 18 records each item. |
| 4 | Decisions UBD-43 to UBD-60 were not in the BA-002 register. | **Corrected.** BA-002 Section 31 is the single register for UBD-01 to UBD-63. |
| 5 | Return requests and returned-goods inspection were assessed in Release 1 and recorded only from Release 2. | **Corrected.** BR-RET-001 and BR-RET-005 are in Release 1 (SEL-26). |
| 6 | BR-PAY-008 combined raising, approving, and recording a refund. | **Corrected.** BR-PAY-008 now follows a refund through approval (BR-RET-003) and execution (BR-RET-004) as separate steps. |
| 7 | No requirement stated when stock is deducted. | **Corrected.** BR-INV-017 states deduction at delivery dispatch or confirmed pickup collection (SEL-09). |
| 8 | Eight Must Have requirements are Proposed although a confirmed principle implies them: BR-SAL-011, BR-RET-008, BR-PAY-009, BR-PAY-010, BR-PAY-012, BR-CUR-004, BR-CUR-006, BR-ORD-002. | **Not corrected.** The checkpoints did not address them. They remain Proposed, for the Business Owner to confirm. |
| 9 | Three requirements were Pending Decision although only their method was undecided: BR-CUS-008, BR-FUL-010, BR-CUR-003. | **Corrected for two.** BR-CUS-008 and BR-FUL-010 are Selected. BR-CUR-003 stays Pending Decision because the exchange rate policy is deferred. |
| 10 | No accessibility requirement existed, and no requirement that the storefront present the published policies. | **Corrected.** BR-CUS-015 and BR-CUS-014. |
| 11 | The default storefront language was undecided and had no identifier. | **Corrected.** Khmer by default, with switching to English (SEL-33). Currency presentation remains under UBD-54. |
| 12 | The "next planned document" field was out of date. | **Corrected.** All five documents name `docs/02-requirements/SRS.md`, not yet started. |

**Remaining inconsistencies and open points.** These were found or left during the consolidation. None has been given a default.

| # | Point | Where | What is needed |
|---|---|---|---|
| 13 | BA-001 does not list the stakeholders STK-10 to STK-16 that BA-003 defines (finding 2 above). | BA-001, BA-003 | Add them to BA-001 if the Business Owner accepts them. |
| 14 | Nobody owns the storefront as a whole. A catalog administrator maintains content (SEL-24), and that is not the same thing. | BA-002, BA-003; UBD-50 | Business Owner to name an owner. |
| 15 | The selection of a pickup code (SEL-16) does not say whether a person other than the customer may collect by presenting it. | RULE-PUP-007, DT-08 | Confirm when the selection is approved. |
| 16 | The 15-minute period covers unpaid online orders only (SEL-08). No period exists for accepted cash-on-delivery or pay-at-pickup orders, and uncollected orders have no deadline (SEL-17), so stock can stay reserved until staff act. | RULE-RSV-009, RULE-RSV-013, RULE-RSV-014; BA-001 RSK-24 | A review routine, or a later decision on a period (UBD-15). |
| 17 | Staff may approve the cancellation of a paid order, but how and when the money is returned is deferred. The published cancellation policy cannot yet say. | RULE-CAN-004, RULE-CAN-005; UBD-21 | Resolve with the deferred payment policies before launch. |
| 18 | Version 1.0 of this section said that thirty-two Release 1 requirements were Should Have. Thirty-two was the count across all releases; the Release 1 figure was 25. | [Section 40.7](#407-release-1-scope-review) | Corrected in this version. |

### 40.6 Missing Business Information

The selections of Checkpoints A, B, and C were supplied by the project owner. **Beyond them, no stakeholder has been interviewed, no customer has been consulted, no customer research has taken place, and none of the business's existing records or procedures has been seen.** One fact is now recorded: the business keeps its stock records on paper or by hand (SEL-03). It is still not known:

- who the staff are, how many there are, and who holds which role (UBD-27, UBD-43);
- how many products there are and in which categories (UBD-31, UBD-34);
- how much of each product would be offered online (UBD-61);
- which delivery providers the business would use (UBD-12);
- which payment providers are available to it (UBD-11, deferred);
- its tax and legal position (UBD-22, UBD-29).

The interview and research plans in BA-003 Section 21 and BA-004 Section 25 set out how to find these out.

### 40.7 Release 1 Scope Review

**No approved requirement is removed or deferred here, and the scope is not reduced.**

Release 1 holds 167 of the 180 requirements: 132 Must Have and 33 Should Have, with the remainder Could Have. Version 1.0 held 153 of 168, 126 of them Must Have and 25 Should Have. The increase has two sources. Twelve requirements were added in BA-002 Version 1.1 to carry the selections, all in Release 1. Two existing requirements, return request management and product condition assessment, moved from Release 2 to Release 1 (SEL-26).

Whether the scope is **practical** cannot yet be judged, because budget, timeline, and team are undefined (BA-001 CON-10). Four observations bear on it.

1. **The confirmed decisions multiply.** Two languages, two currencies, two checkout modes, two fulfillment methods, and three payment routes combine into many paths that must each be correct. The rules in this document hold for all of them, and each combination still has to be specified, built, and tested.
2. **Online payment carries the most deferred rules.** Verification, expiry, late confirmation, currencies, settlement, and refunds all wait on the provider (UBD-11). Cash on delivery and pay at pickup are simpler to specify and carry more operational risk (RC-11).
3. **Charging in KHR is not the same as showing KHR.** The decisions confirm that both currencies are supported and that KHR prices are converted. They do not say whether a customer can be charged in KHR online. That is part of the deferred transaction currency decision (UBD-10), and nothing is recommended here.
4. **The selections added manual work.** Allocation transfers, manual delivery assignment, staff confirmation of delivery, review of every cancellation request, and review of uncollected orders and failed deliveries all depend on staff acting. The number of staff is unknown (UBD-43).

### 40.8 Readiness for the Software Requirements Phase

Readiness is assessed from the rules and from the decisions they cite, using the stage the register gives each decision.

| Assessment | Test |
|---|---|
| **Ready** | Every decision the module's rules still cite either blocks commercial launch only, or can wait for a later release. The module can be specified now, with those items written as values or assignments the business will set. |
| **Conditionally Ready** | At least one rule cites a deferred decision, or a decision that blocks the affected software requirements or the implementation of the module. The rest of the module can be specified, with the cited decisions carried as explicit open items. |
| **Not Ready** | A third or more of the module's rules cite a deferred decision. Only the parts that do not depend on the deferred policies can be specified. |

A module takes the least ready assessment of its rule domains. The assessment is mechanical. It is a guide to sequencing, not an approval.

**By module.** 4 modules are Ready, 14 are Conditionally Ready, and 4 are Not Ready. Promotions are planned for Release 2 and are not assessed. "Decisions to carry as open items" are those that are deferred or that block the software requirements or implementation. A dash means none.

| Module | Rule domains | Assessment | Decisions to carry as open items | Decisions to settle before launch | Note |
|---|---|---|---|---|---|
| Product catalog and SKUs | `RULE-CAT`, `RULE-SKU` | **Ready** | — | UBD-06, UBD-31, UBD-41, UBD-50 | The minimum product information and the SKU standard are values the business sets. |
| Inventory and online allocation | `RULE-INV` | **Ready** | — | UBD-20, UBD-32, UBD-45, UBD-47, UBD-61 | Allocation quantities, transfer authority, and adjustment approval are assignments the business makes. |
| Goods receiving and suppliers | `RULE-SUP` | **Ready** | — | — | Purchase cost recording can wait for a later release. |
| Data migration and records | `RULE-DAT` | **Ready** | — | UBD-03, UBD-29 | Retention obligations wait on legal advice. |
| Reservation and stock deduction | `RULE-RSV` | **Conditionally Ready** | UBD-11, UBD-15, UBD-56, UBD-57 | UBD-19 | The 15-minute period is conditional on the payment provider. Late-payment handling is deferred. |
| Customer accounts and support | `RULE-CUS` | **Conditionally Ready** | UBD-25 | UBD-20, UBD-29 | Contact verification depends on the external notification channels. Reviews are for a later release. |
| Guest checkout and order lookup | `RULE-GST` | **Conditionally Ready** | UBD-25, UBD-58 | UBD-29 | The verification mechanism is designed in the next phase. Guest order linking is not in Release 1. |
| Shopping cart | `RULE-CART` | **Conditionally Ready** | UBD-54, UBD-58 | UBD-31 | No cart retention period is set. |
| Checkout | `RULE-CHK` | **Conditionally Ready** | UBD-14, UBD-22, UBD-25 | UBD-13, UBD-29, UBD-32 | The payment step, tax, and the delivery charge cannot be specified yet. |
| Order management | `RULE-ORD` | **Conditionally Ready** | UBD-56 | UBD-29 | Order modification and partial fulfillment are undecided. |
| Home delivery | `RULE-DLV` | **Conditionally Ready** | UBD-21 | UBD-12, UBD-13, UBD-19, UBD-63 | The financial consequences of a failed delivery are deferred. |
| Store pickup | `RULE-PUP` | **Conditionally Ready** | UBD-21, UBD-25 | UBD-32, UBD-33, UBD-47, UBD-63 | A payment already received on an uncollected order waits on the deferred refund policies. |
| Cancellation | `RULE-CAN` | **Conditionally Ready** | UBD-21, UBD-25 | UBD-19, UBD-20, UBD-44 | The refund that follows a cancelled paid order waits on the deferred refund policies. |
| Returns | `RULE-RET` | **Conditionally Ready** | UBD-21 | UBD-20, UBD-27 | The eligibility period is undecided and should be specified as a value the business sets. Refunds after a return are deferred. |
| Localization | `RULE-LOC` | **Conditionally Ready** | UBD-09, UBD-25, UBD-54 | UBD-13, UBD-41, UBD-50 | Currency presentation and rounding wait on the deferred currency policies. |
| Staff authorization and audit | `RULE-AUT`, `RULE-AUD` | **Conditionally Ready** | UBD-46 | UBD-27, UBD-28, UBD-29, UBD-43, UBD-52 | Separating reconciliation from collection waits on the deferred reconciliation procedures. |
| Customer notifications | `RULE-NOT` | **Conditionally Ready** | UBD-25 | UBD-12, UBD-29 | External channels are not selected. |
| Pricing | `RULE-PRI` | **Conditionally Ready** | UBD-14, UBD-22 | UBD-27 | USD pricing and price snapshots can be specified. Delivery pricing is undecided and tax is deferred. |
| Currency conversion | `RULE-CUR` | **Not Ready** | UBD-07, UBD-08, UBD-09, UBD-10, UBD-11, UBD-21, UBD-54, UBD-59 | UBD-27 | Exchange rate source and updates, rounding, and transaction currency are deferred. |
| Online payment | `RULE-PAY` | **Not Ready** | UBD-10, UBD-11, UBD-15, UBD-57 | UBD-19, UBD-47 | No provider is selected. Verification and duplicate-confirmation rules can be specified; instruments, retry, and late payment cannot. |
| Refunds | `RULE-REF` | **Not Ready** | UBD-11, UBD-14, UBD-21, UBD-25 | UBD-27, UBD-44 | Approval rules can be specified. Refund currency and execution are deferred. |
| Financial reconciliation | `RULE-FIN` | **Not Ready** | UBD-10, UBD-11, UBD-22, UBD-23, UBD-46, UBD-59 | UBD-19 | Settlement, reconciliation procedures, tax, and invoicing are deferred. |
| Promotions | `RULE-PRM` | **Later release** | — | — | Planned for Release 2. No promotion policy exists. |

**By rule domain.**

| Domain | Rules | Confirmed or Derived | Selected | Proposed | Pending Decision | Rules citing a deferred decision | Assessment |
|---|---|---|---|---|---|---|---|
| Product and Catalog | 12 | 8 | 1 | 2 | 1 | 0 | Ready |
| Product Variant and SKU | 12 | 8 | 1 | 3 | 0 | 0 | Ready |
| Pricing | 16 | 13 | 0 | 1 | 2 | 2 | Conditionally Ready |
| Currency Conversion | 18 | 12 | 0 | 1 | 5 | 7 | Not Ready |
| Inventory | 25 | 17 | 4 | 3 | 1 | 0 | Ready |
| Inventory Reservation | 17 | 10 | 4 | 1 | 2 | 3 | Conditionally Ready |
| Customer Account | 13 | 6 | 4 | 2 | 1 | 0 | Conditionally Ready |
| Guest Customer | 10 | 6 | 1 | 1 | 2 | 0 | Conditionally Ready |
| Shopping Cart | 11 | 6 | 1 | 3 | 1 | 0 | Conditionally Ready |
| Checkout | 15 | 12 | 1 | 1 | 1 | 1 | Conditionally Ready |
| Order Management | 16 | 13 | 0 | 2 | 1 | 0 | Conditionally Ready |
| Payment | 20 | 14 | 1 | 2 | 3 | 8 | Not Ready |
| Delivery | 15 | 7 | 4 | 2 | 2 | 1 | Conditionally Ready |
| Store Pickup | 13 | 7 | 4 | 0 | 2 | 1 | Conditionally Ready |
| Cancellation | 11 | 7 | 4 | 0 | 0 | 1 | Conditionally Ready |
| Return | 8 | 3 | 3 | 1 | 1 | 2 | Conditionally Ready |
| Refund | 14 | 7 | 1 | 3 | 3 | 5 | Not Ready |
| Supplier and Goods Receiving | 10 | 4 | 0 | 5 | 1 | 0 | Ready |
| Promotion and Discount | 6 | 1 | 0 | 4 | 1 | 0 | Later release |
| Localization | 13 | 6 | 3 | 4 | 0 | 1 | Conditionally Ready |
| Staff Authorization | 16 | 6 | 4 | 5 | 1 | 1 | Conditionally Ready |
| Audit and Accountability | 9 | 5 | 0 | 3 | 1 | 0 | Ready |
| Customer Notification | 12 | 6 | 1 | 4 | 1 | 0 | Conditionally Ready |
| Financial Reconciliation | 11 | 3 | 0 | 4 | 4 | 6 | Not Ready |
| Data Integrity and Historical Record | 8 | 3 | 2 | 1 | 2 | 0 | Ready |

Summary: 6 domains Ready; 14 domains Conditionally Ready; 4 domains Not Ready; 1 planned for a later release and not assessed.

**Launch blockers.** The platform cannot begin trading until all of the following are settled. None is settled now.

1. **Formal approval.** The Business Owner approves the consolidated baseline and the selections of BA-001 Section 3.2, or changes them.
2. **The deferred payment, currency, tax, and invoicing policies.** The payment gateway and provider eligibility, payment instruments, transaction and settlement currency, exchange rate source and updates, rounding, refund currency and execution, payment retry, fit of the reservation period with the provider, settlement and reconciliation procedures, and late-payment handling (UBD-07 to UBD-11, UBD-21, UBD-22, UBD-23, UBD-46, UBD-57, UBD-59).
3. **Legal and regulatory obligations** (UBD-29), and with them the published delivery, cancellation, return, and privacy policies (RULE-CUS-012).
4. **The 25 decisions that the register records as blocking commercial launch** ([Section 38.5](#385-decisions-that-block-commercial-launch)). Among them: allocation quantities and transfer authority (UBD-61), role assignments (UBD-27, UBD-43), the approvers of refunds and adjustments (UBD-44, UBD-45), delivery providers (UBD-12), and estimate values (UBD-63).
5. **The opening count and verified import** of the catalog and the online stock (RULE-INV-022, RULE-DAT-005).
6. **Business acceptance testing and an operational readiness review,** followed by the Business Owner's approval of the launch (RULE-AUT-016).

**Overall assessment.** The business analysis is a **consolidated planning baseline**. It is internally consistent and traceable, and it says plainly what is selected, what is deferred, and what is not known. It is **not formally approved**.

The project owner has indicated that the Software Requirements Specification may proceed for the defined modules, and that commercial launch stays blocked until the payment, financial, and regulatory policies are resolved. On the assessment above, that means: the Ready modules can be specified now; the Conditionally Ready modules can be specified with their open items carried explicitly; and for the Not Ready modules only the parts that do not depend on a deferred policy can be specified. Work that rests on a selection carries the risk that the Business Owner changes the selection when approving it.

### 40.9 Decision Checkpoint Outcome

Version 1.0 recommended a checkpoint of fourteen items. The project owner worked through them at Checkpoints A, B, and C. Every outcome marked Selected is pending formal approval.

| ID | Decision or approval needed | Outcome | Still open |
|---|---|---|---|
| CP-01 | Confirm who decides and who approves. | **Selected:** the project owner proposes and the Business Owner approves (SEL-01). | The formal approval itself |
| CP-02 | Confirm the staff, their roles, and the proposed responsibilities. | **Partly.** One employee may hold several roles (SEL-02), and approval and execution of sensitive operations are separate (SEL-10). The staff and their roles are not confirmed. | UBD-27, UBD-43, UBD-47 |
| CP-03 | Choose how store sales are kept in step with online stock, and how opening stock is set. | **Selected:** paper or manual records today (SEL-03); a separate online allocation (SEL-04); a physical count and verified import (SEL-05). | UBD-61 |
| CP-04 | Approve the inventory model, the SKU principle, and the deduction event; set the reservation holding period. | **Selected:** a unique SKU for every sellable product or variant (SEL-06); reservation at placement (SEL-07); 15 minutes for unpaid online orders, conditional (SEL-08); deduction at dispatch or confirmed collection (SEL-09). | UBD-15 |
| CP-05 | Select the payment provider; settle currencies, rounding, and the exchange rate source. | **Deferred** by the project owner (SEL-42). No provider is selected. | UBD-07, UBD-08, UBD-09, UBD-10, UBD-11, UBD-57, UBD-59 |
| CP-06 | Obtain tax and legal advice. | **Not done.** Tax and invoicing are deferred (SEL-38). No legal advice is recorded. | UBD-22, UBD-23, UBD-29 |
| CP-07 | Approve the cancellation, return, and refund policies, and who approves refunds. | **Partly.** Cancellation requests are selected (SEL-25). Return management is in Release 1 (SEL-26, SEL-28). The return eligibility period is undecided (SEL-27). Refund execution is deferred, and the approver is not appointed. | UBD-20, UBD-21, UBD-44, UBD-56 |
| CP-08 | Settle delivery and pickup arrangements. | **Selected,** except delivery pricing (SEL-11 to SEL-20). | UBD-12, UBD-13, UBD-14, UBD-19, UBD-32, UBD-33, UBD-63 |
| CP-09 | Choose notification channels and the guest verification method. | **Selected** as policies: in-platform and configurable external notifications (SEL-32); order reference and verified contact (SEL-29). | UBD-25 |
| CP-10 | Settle the catalog: categories, minimum information, SKU standard, and who owns content. | **Partly.** Categories are configurable (SEL-21), reviews come from verified purchasers (SEL-22), out-of-stock products stay visible (SEL-23), and a catalog administrator maintains content (SEL-24). | UBD-31, UBD-41, UBD-06, UBD-50 |
| CP-11 | Approve, amend, or reject the Proposed rules, and confirm the Derived rules. | **Not done as such.** Rules that a selection states or directly implies moved to Selected ([Section 7.4](#74-changes-in-version-11)). 58 Proposed and 94 Derived rules remain for the Business Owner. | The requirements listed in finding 8 of Section 40.5 |
| CP-12 | Decide the requirement gaps and whether customer research is done. | **Partly.** A direction is given on each gap ([Section 36.3](#363-requirement-gaps-from-ba-004)). Accessibility target (SEL-36), cart persistence (SEL-37), dashboard language (SEL-34), default language (SEL-33), and responsive design (SEL-35) are selected. Customer research is not decided and has not taken place. | UBD-52, UBD-53, UBD-54, UBD-58 |
| CP-13 | Authorize a revision of BA-001 to BA-004 to apply the accumulated corrections. | **Done.** This consolidation: BA-001 Version 1.2 and BA-002 to BA-005 Version 1.1. | The points in [Section 40.5](#405-conflicts-and-inconsistencies-between-documents) |
| CP-14 | Confirm the Release 1 scope in the light of the above, and authorize the Software Requirements Specification. | **Not formally done.** The route to launch approval is selected (SEL-41). The project owner has indicated that the Software Requirements Specification may proceed for the defined modules. | Formal approval; UBD-28 |

---


## 41. Glossary

Terms defined in BA-002 Section 32, BA-003 Section 27, and BA-004 Section 29 keep their meaning. The following are added or made precise.

| Term | Meaning |
|---|---|
| Allocation transfer | A recorded movement of units between the physical retail allocation and the online allocation. |
| Amount paid | The sum of payments verified or collected for an order. |
| Available online stock | Sellable online stock less reserved online stock. Always derived. "Available stock" in a rule means this quantity. |
| Business invariant | A condition that must hold at all times across domains. |
| Business rule | A statement of what must be true for the business, independent of how it is implemented. |
| Consumed (reservation) | Ended by handover, with the stock deducted. |
| Damaged stock | Online units not fit for sale. Never part of sellable online stock. |
| Decision table | A table giving the outcome for each combination of conditions. |
| Deduction | The removal of units from sellable online stock because they have left the business, at delivery dispatch or confirmed pickup collection. |
| Deferred | Postponed by the project owner. The matter stays open, and nothing is assumed about it. |
| Derived rule | A rule not stated by any source but necessary to satisfy a confirmed one. |
| Display currency | The currency in which a price is shown at a given moment. |
| Handover | The goods leaving the business's custody: dispatch for delivery, collection for pickup. |
| Online allocation | The units set aside for sale through the platform. The platform's stock record covers it. |
| Order currency | The currency in which an order's total is stated and fixed. |
| Order total | The amount the customer agrees to pay: subtotal, less discount, plus delivery charge, plus applicable tax. |
| Outstanding amount | Order total less amount paid. |
| Payment currency | The currency in which the customer actually pays. |
| Physical retail allocation | The units set aside for sale over the counter. The store sells them and records the sales outside the platform. |
| Physical stock | Every unit of a SKU held at the inventory location, in either allocation and in any condition. |
| Pickup code | A unique code for one pickup order, verified by staff before handover. It is not a credential. |
| Purchasable | Able to be ordered at this moment: published, active, priced, and with available stock. |
| Refundable amount | Amount paid, less refunds completed, less refunds approved or in process. |
| Released (reservation) | Ended without handover; the units are available again. |
| Reporting currency | The currency in which the business states its results. |
| Reservation | A commitment of sellable online units to an order line. The units stay in sellable online stock. |
| Reserved online stock | Sellable online units committed to orders not yet handed over, cancelled, or expired. |
| Selected | Chosen by the project owner at Checkpoint A, B, or C. Pending formal approval by the Business Owner. |
| Sellable online stock | Online units fit for sale, including reserved units. |
| Sensitive operation | An operation whose approval and execution are carried out by different people, under the oversight of the Business Owner. |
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
| 1.1 | 2026-12-06 | Business Analysis | Consolidated Planning Baseline — Pending Formal Business Approval | Consolidation of Version 1.0 against BA-001 Version 1.2 and BA-002 to BA-004 Version 1.1, after Checkpoints A, B, and C. **Classification:** a fifth class, Selected, for rules that rest on a project-owner selection pending formal approval. **Rules:** 72 revised and 10 added, giving 331 (96 Confirmed, 94 Derived, 44 Selected, 58 Proposed, 39 Pending Decision); none removed, none renumbered ([Section 7.4](#74-changes-in-version-11)). **Inventory:** the quantity model now distinguishes the physical retail allocation from the online allocation; store sales no longer reduce online stock; allocation transfers are recorded and never take reserved units; deduction at delivery dispatch or confirmed pickup collection is selected; the earlier synchronization approaches are kept as decision history. **Policies:** a conditional 15-minute period for unpaid online orders; pickup codes; no pickup deadline and staff review of uncollected orders; staff review of failed deliveries without a second deduction; cancellation requests decided by staff; return management in Release 1; guest order verification; separation of approval and execution for sensitive operations. **Deferred:** payment, currency, tax, and invoicing policies stay Pending Decision. **Models:** state models SM-02 and SM-04 to SM-08, decision tables DT-02, DT-03, DT-05 to DT-09, DT-11, and DT-12, the tensions RC-01 to RC-13, and the requirement gaps revised. **Added:** 90 validation scenarios in all (16 new), 19 invariants (3 new), 21 exception cases (2 new). **Decisions:** Section 38 now defers to the register in BA-002 Section 31. **Assessment:** Section 40 rewritten as a readiness assessment with launch blockers and the checkpoint outcome. No formal business approval is recorded, and no customer research has taken place. |
