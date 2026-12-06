# Business Requirements Document — Commercial E-commerce Platform

## 1. Document Information

| Field | Value |
|---|---|
| Document ID | BA-002 |
| Document Title | Business Requirements Document |
| Document Type | Business Requirements Document (BRD) |
| Version | 1.1 |
| Status | Consolidated Planning Baseline — Pending Formal Business Approval |
| Parent Document | BA-001 Business Overview, Version 1.2 — [`BUSINESS_OVERVIEW.md`](BUSINESS_OVERVIEW.md) |
| Project Type | Commercial E-commerce Platform |
| Business Type | Existing retail business |
| Business Model | Single-Vendor Retail |
| Initial Market | Cambodia |
| Date Prepared | 2026-12-06 (Version 1.0) |
| Date Revised | 2026-12-06 (Version 1.1) |
| Prepared By | Business Analysis |
| Reviewers / Approvers | The project owner proposes; the Business Owner approves (SEL-01, UBD-30). No formal approval has been given. |
| File Location | `docs/01-business-analysis/BUSINESS_REQUIREMENTS.md` |
| Next Planned Document | `docs/02-requirements/SRS.md` (not yet started) |

### 1.1 Labels Used in This Document

This document uses the labels defined in BA-001 Section 1.2: **Confirmed**, **Proposed**, **Assumption**, **TBD**, **Resolved**, and **Selected**. Each business requirement also carries one of four statuses.

| Requirement status | Meaning |
|---|---|
| **Confirmed** | The requirement follows directly from a decision, principle, or capability that BA-001 records as confirmed or stated by the business. |
| **Proposed** | The requirement was derived during analysis to make a confirmed need workable. It needs business approval. |
| **Selected** | The requirement rests on a policy the project owner selected at Checkpoint A, B, or C (BA-001 Section 3.2). It is the planning baseline and is pending formal approval by the Business Owner. *(Added in Version 1.1.)* |
| **Pending Decision** | The need is real, but the requirement cannot be fully defined until an unresolved business decision is made. The decision is named in the Dependencies column. |

**Selected is not approved.** Under the selected governance model the project owner proposes and the Business Owner approves (SEL-01). No requirement in this document has been formally approved. A Confirmed requirement rests on business context established in BA-001 Version 1.1; a Selected requirement rests on a checkpoint selection. Neither label records formal approval.

### 1.2 Reference Identifiers

Identifiers from BA-001 are used unchanged, including the `SEL-` identifiers of the policies selected in BA-001 Version 1.2. `RG-` identifiers are the requirement gaps raised in BA-004. This document adds the following.

| Prefix | Item | Section |
|---|---|---|
| `BR-<CAT>-nnn` | Business requirement, by category | [14](#14-business-requirements) |
| `DISC-` | Information to be discovered about current operations | [10](#10-current-state-analysis-as-is) |
| `GAP-` | Gap between current and future state | [12](#12-gap-analysis) |
| `BPR-` | Business process | [15](#15-business-process-requirements) |
| `BDS-` | Business data subject | [16](#16-business-data-requirements) |
| `BRA-` | Assumption specific to this document | [24](#24-business-assumptions) |
| `DEP-` | Business dependency | [25](#25-business-dependencies) |
| `BAC-` | Business acceptance criterion for the commercial launch | [29](#29-business-acceptance-criteria) |
| `UBD-` | Business decision, tracked in the Consolidated Business Decision Register | [31](#31-consolidated-business-decision-register) |

Requirement identifiers are stable. A requirement that is withdrawn or superseded keeps its identifier and is marked; identifiers are not reused. No requirement was withdrawn or superseded in Version 1.1.

---

## 2. Table of Contents

1. [Document Information](#1-document-information)
2. [Table of Contents](#2-table-of-contents)
3. [Executive Summary](#3-executive-summary)
4. [Document Purpose](#4-document-purpose)
5. [Business Background](#5-business-background)
6. [Business Problem Statement](#6-business-problem-statement)
7. [Business Objectives](#7-business-objectives)
8. [Business Scope](#8-business-scope)
9. [Existing Business Operations](#9-existing-business-operations)
10. [Current-State Analysis (AS-IS)](#10-current-state-analysis-as-is)
11. [Future-State Analysis (TO-BE)](#11-future-state-analysis-to-be)
12. [Gap Analysis](#12-gap-analysis)
13. [Stakeholder Overview](#13-stakeholder-overview)
14. [Business Requirements](#14-business-requirements)
15. [Business Process Requirements](#15-business-process-requirements)
16. [Business Data Requirements](#16-business-data-requirements)
17. [Business Reporting Requirements](#17-business-reporting-requirements)
18. [Localization Requirements](#18-localization-requirements)
19. [Financial and Payment Requirements](#19-financial-and-payment-requirements)
20. [Business Security and Governance Requirements](#20-business-security-and-governance-requirements)
21. [Operational Requirements](#21-operational-requirements)
22. [Business Transition and Data Migration](#22-business-transition-and-data-migration)
23. [Business Constraints](#23-business-constraints)
24. [Business Assumptions](#24-business-assumptions)
25. [Business Dependencies](#25-business-dependencies)
26. [Business Risks](#26-business-risks)
27. [Requirement Prioritization](#27-requirement-prioritization)
28. [Release Scope](#28-release-scope)
29. [Business Acceptance Criteria](#29-business-acceptance-criteria)
30. [Requirements Traceability Matrix](#30-requirements-traceability-matrix)
31. [Consolidated Business Decision Register](#31-consolidated-business-decision-register)
32. [Glossary](#32-glossary)
33. [Document Revision History](#33-document-revision-history)

---

## 3. Executive Summary

An existing retail business in Cambodia is adding an online sales channel. This document states what the business needs that channel to achieve, and why. It contains **180 business requirements** in 16 categories, each with a stable identifier, a priority, a target release, a proposed owner, a source in BA-001, and an observable acceptance criterion.

The requirements rest on two things. The first is the business context confirmed in BA-001 Version 1.1: a single-vendor business selling general products across multiple categories; a storefront in Khmer and English; prices set in USD with KHR converted from USD; guest and registered checkout; home delivery paid online or in cash on delivery; in-store pickup paid online or at pickup; a single inventory location at launch; and no Point of Sale within the initial scope. The second is the set of policies the project owner selected at Checkpoints A, B, and C, recorded in BA-001 Version 1.2 as SEL-01 to SEL-42. The selections are the planning baseline. The Business Owner has not formally approved them.

Three points deserve the reader's attention.

1. **Store stock and online stock are kept apart.** POS is outside the platform and the store keeps paper or manual records. The project owner has selected a separate online stock allocation within the single inventory location (SEL-04). Stock is reserved when an order is placed and deducted once, at delivery dispatch or confirmed pickup collection (SEL-07, SEL-09). The quantity model is in [Section 26.2](#262-stock-shared-with-the-physical-store). How much is allocated to online sale, and who approves a transfer, remain open (UBD-61).
2. **Payment, currency, tax, and legal policies are not decided.** Detailed payment and currency policies were postponed at the project owner's request (SEL-42), and tax and invoicing are deferred until the regulatory position is verified (SEL-38). The requirements in BR-PAY and BR-CUR state what must hold whatever those policies turn out to be. Requirements work may proceed on the modules that do not depend on them. Commercial launch may not.
3. **Status of the requirements and decisions.** Of the 180 requirements, 97 are Confirmed, 29 are Selected, 49 are Proposed, and 5 are Pending Decision. The Consolidated Business Decision Register ([Section 31](#31-consolidated-business-decision-register)) tracks 63 decisions: 12 selected and awaiting formal approval, 20 partially resolved, 11 deferred, and 20 unresolved.

Of the 180 requirements, 167 are targeted at Release 1, the commercial launch. That scope includes the eight operational controls approved in BA-001 Version 1.1 and the twelve capabilities selected in Version 1.2 ([Section 28.4](#284-release-1--commercial-launch)). Current operations beyond what the project owner has stated are still undocumented ([Section 10](#10-current-state-analysis-as-is)).

This document does not authorize implementation. It has not been formally approved by the Business Owner.

---

## 4. Document Purpose

This document defines the **business requirements** for the platform: what the business must be able to do, and why it matters.

| This document does | This document does not |
|---|---|
| State business needs in business terms | Specify system functions, screens, or behaviour in detail |
| Explain the reason for each need | Define business rules, status values, or calculations |
| Give each requirement a priority, release, owner, and source | Design data structures, interfaces, or architecture |
| Define observable acceptance outcomes | Define test cases |
| Record what is undecided | Decide open business policies |

It is written for the Business Owner and other business stakeholders, who must be able to confirm that it describes what they need, and for the analysts and designers who will derive later documents from it.

**Traceability.** Each requirement traces back to BA-001 and is ready to be traced forward. The intended chain is:

```mermaid
flowchart LR
    A[Business Objective<br/>BA-001] --> B[Business Requirement<br/>this document]
    B --> C[Functional Requirement]
    C --> D[Use Case]
    D --> E[Implementation]
    E --> F[Test Case]
    F --> G[Acceptance]
```

Only the first two links exist today. Identifiers for functional requirements and later artifacts have deliberately not been created.

---

## 5. Business Background

The business is an existing retail business in Cambodia (DEC-01). It sells physical general products across multiple categories (DEC-03) that it owns or controls, directly to customers (DEC-02). It has no third-party sellers and will not operate a marketplace (DEC-16, DEC-17).

The business intends to add an online sales channel through a platform consisting of a Customer Storefront and an Administration Dashboard, as described in BA-001 Section 10. Customers will order online for home delivery or in-store pickup (DEC-11).

The physical store continues to trade. Its over-the-counter sales are outside the platform, and Point of Sale functionality is outside the initial scope (DEC-14, DEC-15). Within the store, the platform handles online orders and their pickup only.

The business manages its stock with paper or manual records (SEL-03). No point-of-sale system, spreadsheet, or electronic stock record is assumed. One employee may hold several business roles (SEL-02).

The official business name, the platform name, the exact product categories, and the store and pickup address have not been provided (UBD-37, UBD-31, UBD-32).

---

## 6. Business Problem Statement

BA-001 Section 4 sets out nine business problems. They are restated here as the needs this document must answer.

| # | Problem (BA-001 Section 4) | Answered mainly by |
|---|---|---|
| 1 | Stock accuracy across online orders, delivery, and pickup | BR-INV |
| 2 | Payment certainty across online and offline payment | BR-PAY |
| 3 | Two currencies | BR-CUR |
| 4 | Two fulfillment paths | BR-FUL, BR-ORD |
| 5 | Operational control over staff actions | BR-SEC, BR-ADM |
| 6 | Integrity of past records | BR-ORD, BR-CUR |
| 7 | Visibility of business performance | BR-RPT |
| 8 | Stock shared with the physical store | BR-INV-014, BR-INV-016, BR-INV-012 |
| 9 | Two languages | BR-LOC, BR-CAT-008 |

Because the business already trades, a tenth problem applies to this document specifically:

| # | Problem | Answered mainly by |
|---|---|---|
| 10 | **Transition.** The business must move from how it works today to working with the platform, without losing control of stock, money, or customers on the way. | BR-MIG |

---

## 7. Business Objectives

The objectives are those of BA-001 Section 6. They remain **Proposed** pending Business Owner approval. Every requirement in this document is linked to at least one objective in the [traceability matrix](#30-requirements-traceability-matrix).

| ID | Objective | Requirements linked |
|---|---|---|
| OBJ-01 | Launch a commercial online sales channel | 23 |
| OBJ-02 | Support local buying preferences | 24 |
| OBJ-03 | Protect inventory accuracy | 34 |
| OBJ-04 | Protect financial accuracy | 37 |
| OBJ-05 | Run fulfillment reliably | 45 |
| OBJ-06 | Control and account for staff activity | 29 |
| OBJ-07 | Give the business visibility | 18 |
| OBJ-08 | Build for staged growth | 14 |

No numeric targets are set. The data needed to set them has not been provided (UBD-34).

---

## 8. Business Scope

### 8.1 In Scope

The business requirements cover the following, for the platform as a whole. Release allocation is in [Section 28](#28-release-scope).

- Online sale of the business's physical products through a storefront in Khmer and English.
- Guest and registered checkout.
- Prices in USD, with KHR converted from USD.
- Home delivery, paid online or in cash on delivery.
- In-store pickup, paid online or at pickup.
- Stock management at a single inventory location, including goods receiving, adjustment, reconciliation, and movement history.
- Order management, including cancellation.
- Payment tracking, reconciliation, and refunds.
- Customer notifications and customer support.
- Staff access control, audit records, and business reporting.
- The transition of the existing business onto the platform.

Added in Version 1.1 from the checkpoint selections:

- A separate online stock allocation, with controlled transfers between the store's stock and the online allocation (SEL-04).
- Stock deduction at delivery dispatch or confirmed pickup collection (SEL-09).
- Return requests, return inspection, classification of returned stock, and return tracking (SEL-26, SEL-28).
- Customer cancellation requests, reviewed by staff (SEL-25).
- Pickup code verification (SEL-16) and review of uncollected pickup orders (SEL-17, SEL-18).
- Fulfillment estimates shown before order confirmation (SEL-20).
- Published delivery, cancellation, return, and privacy policies (SEL-40).
- A mobile-first storefront and a responsive Administration Dashboard, with WCAG 2.2 AA as the design and testing target (SEL-35, SEL-36).
- A shopping cart that survives an interrupted session (SEL-37).

### 8.2 Out of Scope

| Item | Basis |
|---|---|
| Point of Sale functionality and over-the-counter sales | DEC-14, DEC-15, CON-15 |
| Third-party sellers and marketplace functionality | DEC-16, DEC-17, CON-01 |
| Sale of digital products or services | CON-02 |
| A supplier-facing application | BA-001 Section 11.2 |
| Markets outside Cambodia | DEC-04, CON-03 |
| More than one inventory location at launch | DEC-05, CON-11 |
| Native mobile applications at launch | BA-001 Section 11.2 |

### 8.3 Scope Boundary With the Physical Store

```mermaid
flowchart LR
    subgraph IN[Within the platform]
        OA[(Online allocation)] --> A[Online orders]
        A --> B[Home delivery]
        A --> C[In-store pickup]
    end
    subgraph OUT[Outside the platform]
        RA[(Store's stock)] --> D[Over-the-counter sales<br/>in the physical store]
    end
    RA <-.->|Recorded, authorized<br/>allocation transfer| OA
```

The boundary is confirmed. What crosses it is now selected: the store sells from its own stock, the platform sells from the online allocation, and units move between the two only by a recorded, authorized transfer (SEL-04, BR-INV-014, BR-INV-016). Both allocations are held at the single inventory location.

---

## 9. Existing Business Operations

### 9.1 What Is Known

Only the following is established about the existing business. Each item comes from a confirmed decision or from a checkpoint selection.

| Fact | Source |
|---|---|
| The business is an existing retail business. | DEC-01 |
| It sells physical general products across multiple categories. | DEC-03 |
| It operates in Cambodia. | DEC-04 |
| It has physical store sales, which stay outside the platform. | DEC-14 |
| It is the only seller of its products. | DEC-02, DEC-16 |
| It manages stock with paper or manual records. | SEL-03 |
| One employee may hold several business roles. | SEL-02 |

### 9.2 What Is Not Known

Everything else about current operations is unknown. In particular, **no assumption has been made** that the business has a POS system, a spreadsheet system, accounting software, or any electronic stock record, or about how many staff, products, or suppliers it has.

The information to be collected is listed in [Section 10](#10-current-state-analysis-as-is). Collecting it is a business dependency (DEP-01) and should begin with the stakeholder analysis.

---

## 10. Current-State Analysis (AS-IS)

The current state has **not** been analyzed, because most of the information is not available. This section is therefore a discovery register: it states what must be found out, why, and which requirements depend on it. Every item has the status **Requires stakeholder discovery**, except as noted under the table.

| ID | Area | Information required | Why it is needed | Feeds |
|---|---|---|---|---|
| DISC-01 | Current product management | What products are sold; how product information is recorded and kept up to date; who maintains it. | Determines how much catalog content exists and how much must be created. | BR-CAT, BR-MIG-001 |
| DISC-02 | Current inventory management | How stock is recorded and counted; how often; how accurate the business believes it to be. | Determines whether existing stock records can be trusted. | BR-INV, BR-MIG-002 |
| DISC-03 | Existing product identifiers and SKUs | Whether items carry identifiers; whether they are unique and consistently used. | A unique SKU for every sellable item is required. | BR-CAT-004, UBD-06 |
| DISC-04 | Existing inventory quantities | Whether current quantities are recorded, and when they were last verified. | Determines how opening stock is established. | BR-MIG-005, BR-MIG-006 |
| DISC-05 | Existing pricing information | How prices are recorded; in which currency or currencies; who sets and changes them. | Prices must be set in USD in the platform. | BR-CUR-001, BR-SAL-005 |
| DISC-06 | Current sales channels | Through which channels the business sells today, and which will continue alongside the platform. | Every channel that sells the same stock affects online availability. | BR-INV-014, UBD-01 |
| DISC-07 | Existing order management | Whether the business takes orders for later delivery or collection today, and how it tracks them. | Shows what staff already do and what will be new to them. | BR-ORD, BR-MIG-007 |
| DISC-08 | Current payment processes | Which payment methods are accepted today; how takings are recorded, checked, and banked; in which currencies. | Reconciliation must fit how the business handles money. | BR-PAY-010, UBD-10 |
| DISC-09 | Existing customer records | Whether customer records are kept, what they contain, and on what basis they were collected. | Determines whether any customer data could be brought across. | BR-MIG-003, BR-CUS-005 |
| DISC-10 | Supplier relationships | Who the suppliers are and how the business deals with them. | Needed for goods receiving and later procurement. | BR-SUP |
| DISC-11 | Current purchasing processes | How purchasing needs are identified, approved, and ordered. | Shapes the Release 2 procurement requirements. | BR-SUP-007, UBD-39 |
| DISC-12 | Current goods receiving processes | How deliveries from suppliers are checked and recorded today. | Basic goods receiving is in Release 1. | BR-INV-007, BR-SUP-002 |
| DISC-13 | Existing financial records | How sales, cash, and refunds are recorded; what accounting records and tax filings exist. | Determines what the platform's financial records must support. | BR-RPT-009, UBD-22, UBD-23 |
| DISC-14 | Current reporting methods | What the owner and managers look at today to run the business, and how it is produced. | Essential reports should answer the questions the business already asks. | BR-RPT |
| DISC-15 | Staff responsibilities | Who does what today; how many staff; who is trusted with stock, money, and prices. | Roles and permissions must reflect the real organization. | BR-SEC-001, UBD-27 |
| DISC-16 | Current customer support processes | How customers contact the business today and how complaints and returns are handled. | Basic customer support is in Release 1. | BR-CUS-009, UBD-26 |

**Update in Version 1.1.** The checkpoint selections answer part of four items. Nothing else in the table has been answered.

| Item | What is now known | Source | What still requires discovery |
|---|---|---|---|
| DISC-02, DISC-04 | Stock is managed with paper or manual records. Opening stock comes from a physical count and a verified initial import. | SEL-03, SEL-05 | How the records are kept and how reliable the business believes them to be. |
| DISC-03 | Every sellable product or variant is to have a unique SKU. | SEL-06 | Whether items carry identifiers today. |
| DISC-06 | Store sales continue outside the platform, from the store's own stock. | SEL-04 | Whether the business sells through any other channel. |
| DISC-15 | One employee may hold several roles. | SEL-02 | Who does what, and how many staff there are. |

---

## 11. Future-State Analysis (TO-BE)

The future state is **Proposed**. It describes the intended operating model once the platform is in use. It is consistent with the confirmed decisions but does not decide any open policy.

### 11.1 Future Operating Model

```mermaid
flowchart TB
    CUS([Customers<br/>guest or registered]) -->|Browse and order<br/>Khmer or English · USD or KHR| SF[Customer Storefront]
    SF --> ORD[Orders]
    ORD --> PAY[Payment<br/>online · cash on delivery · at pickup]
    ORD --> RES[Stock reserved from the<br/>online allocation]
    RES --> FUL{Fulfillment}
    FUL -->|Home delivery| DEL[Prepared, packed, assigned,<br/>dispatched, delivered]
    FUL -->|In-store pickup| PIC[Prepared, ready,<br/>pickup code verified, collected]
    DEL --> DONE[Order completed]
    PIC --> DONE
    ORD -.-> NOTE[Customer notifications]
    STAFF([Authorized staff<br/>by role]) --> AD[Administration Dashboard]
    AD --> ORD
    AD --> INV[Stock: receiving, adjustment, transfer,<br/>reconciliation, movement history]
    AD --> RPT[Reports and reconciliation]
    AD --> AUD[Audit record]
    INV --> RES
```

### 11.2 Elements of the Future State

| Element | Future state | Requirements |
|---|---|---|
| Centralized online product catalog | One authoritative record of each product, organized by category, with variants, images, and bilingual information, published under staff control. | BR-CAT |
| Digital inventory management | The online allocation at the single location is recorded per SKU, with sellable, reserved, and available quantities known at all times. Stock moves between the store's stock and the online allocation only by recorded transfer, and is deducted at dispatch or collection. | BR-INV-001 to BR-INV-005, BR-INV-014, BR-INV-016, BR-INV-017 |
| Online customer ordering | Customers order online at any time, with prices and availability decided by the business's own records. | BR-SAL, BR-ORD |
| Guest and registered checkout | Customers buy with or without an account. Guests can still follow their order. | BR-CUS-001, BR-CUS-002, BR-CUS-008 |
| Digital payment and order tracking | Payments are verified and recorded against orders. Customers and staff see order, payment, and fulfillment states separately. | BR-PAY, BR-ORD-004 |
| Delivery and pickup management | Each order is taken through defined steps to delivery confirmed by staff or collection verified by pickup code, with exceptions reviewed by staff. Customers see an estimate before they confirm. | BR-FUL |
| Centralized administration | Staff run the online business from one application. | BR-ADM |
| Traceable inventory movements | Every stock change is recorded with its reason and the person or order behind it. | BR-INV-006, BR-INV-013 |
| Controlled staff access | Staff can do only what their role allows, and important actions are recorded. | BR-SEC |
| Business reporting | The owner and managers obtain essential reports directly. | BR-RPT |
| Customer communication | Customers are told what is happening to their order, in their language. Registered customers also see notifications in their account. Customers can reach the business through a contact form and its published channels. | BR-NOT, BR-CUS-007, BR-CUS-009 |
| Reliable financial and operational records | Payments, refunds, and stock can be reconciled, and past orders keep the values that applied. | BR-PAY-010, BR-PAY-011, BR-ORD-007, BR-CUR-006 |
| Return management | Return requests are recorded, assessed, and tracked. Returned goods are inspected and classified before any stock is restored. | BR-RET-001, BR-RET-002, BR-RET-005 to BR-RET-007 |
| Published policies | Customers can read the delivery, cancellation, return, and privacy policies before they buy. | BR-CUS-014 |

### 11.3 What the Future State Does Not Include

The future state does not include recording over-the-counter sales. The business will therefore operate two sales activities side by side: online orders within the platform, and store sales outside it. They use separate stock allocations (SEL-04), so a store sale does not change what the platform offers. The future state depends on that separation being kept in practice (RSK-23).

---

## 12. Gap Analysis

A full gap analysis needs the current state, which is not yet known. The gaps are therefore given in two groups.

### 12.1 Gaps That Exist Whatever the Current State

These follow from the fact that no online platform exists for this project.

| ID | Future state needed | Gap | Closed by |
|---|---|---|---|
| GAP-01 | Customers can order online | No online ordering channel exists in this project. | BR-SAL, BR-ORD, BR-CUS |
| GAP-02 | Bilingual product catalog published online | No online catalog exists. Whether bilingual content exists is unknown. | BR-CAT, BR-LOC |
| GAP-03 | Prices in USD with converted KHR | No controlled exchange rate or conversion policy has been decided. | BR-CUR, UBD-07 to UBD-09 |
| GAP-04 | Verified online payment | No payment provider has been selected. | BR-PAY, UBD-11 |
| GAP-05 | Managed delivery and pickup of online orders | The delivery model, initial coverage, assignment, confirmation, and pickup procedure are selected (SEL-11 to SEL-19). Delivery pricing and the specific providers are not. | BR-FUL, UBD-12 to UBD-14 |
| GAP-06 | Stock reserved against online orders | No reservation of stock for online orders exists. | BR-INV-003 to BR-INV-005 |
| GAP-07 | Store sales kept from consuming online stock | A separate online allocation is selected (SEL-04). Allocation quantities and transfer authority are open. | BR-INV-014, BR-INV-016, UBD-61 |
| GAP-08 | Order-related customer notifications | In-app and configurable external notifications are selected (SEL-32). No external channel or provider has been selected. | BR-NOT, UBD-25 |
| GAP-09 | Role-based staff access and audit records on the platform | One employee may hold several roles, and sensitive operations have separate approval and execution (SEL-02, SEL-10). Roles have not been assigned to people. | BR-SEC, UBD-27 |
| GAP-10 | Published policies for delivery, cancellation, returns, and privacy | Publication before launch is selected (SEL-40). Delivery pricing, the return eligibility period, refund policy, and tax are not decided. | BR-CUS-014, BR-RET-002, UBD-14, UBD-20 to UBD-23 |

### 12.2 Gaps That Depend on Discovery

The size of these gaps cannot be stated until the current state is known.

| ID | Future state needed | What discovery must establish | Discovery items |
|---|---|---|---|
| GAP-11 | Complete, validated product data with unique SKUs | How much usable product data and how many reliable identifiers exist. | DISC-01, DISC-03, DISC-05 |
| GAP-12 | Approved opening stock | Whether existing stock records are reliable, or a full count is needed. | DISC-02, DISC-04 |
| GAP-13 | Traceable goods receiving | How receiving is done and recorded today. | DISC-12 |
| GAP-14 | Reconciled financial records | How money is recorded and checked today, and what the platform must align with. | DISC-08, DISC-13 |
| GAP-15 | Essential business reports | What information the business uses today and what it lacks. | DISC-14 |
| GAP-16 | Staff working to defined roles | How responsibilities are divided today and how much will change. | DISC-15 |
| GAP-17 | Basic customer support process | How customers are supported today. | DISC-16 |
| GAP-18 | Supplier and purchasing records | How suppliers and purchasing are managed today. | DISC-10, DISC-11 |

### 12.3 Requirement Gaps Raised in BA-004

BA-004 raised eight requirement gaps, RG-01 to RG-08. Their resolution in this version follows the project owner's consolidation direction. The gap identifiers are kept. Where an existing requirement already covered part of a gap, it was revised and no duplicate was created.

| Gap | Subject | Direction | Resolution in this document | Status |
|---|---|---|---|---|
| RG-01 | Accessibility | Incorporate the selected target into Release 1 | New requirement BR-CUS-015. | Incorporated (SEL-36). A target, not a compliance claim. |
| RG-02 | Published customer policies | Incorporate into Release 1 | New requirement BR-CUS-014. BR-RET-002 and BAC-33 revised. | Incorporated (SEL-40). Policy content still depends on UBD-14, UBD-20, and UBD-29. |
| RG-03 | Interrupted sessions and cart persistence | Incorporate into Release 1 | New requirement BR-SAL-013. BR-SAL-011 already prevents a repeated submission from creating a second order. | Incorporated (SEL-37). How long a cart is kept is open (UBD-58). |
| RG-04 | Linking guest orders to accounts | Proposed Release 2 consideration | No requirement created. | Proposed for Release 2. Not approved. Carried in UBD-58. |
| RG-05 | Repeat purchases | Proposed Release 2 consideration | No requirement created. | Proposed for Release 2. Not approved. |
| RG-06 | Delivery and pickup estimates | Incorporate into Release 1 | New requirement BR-FUL-015. | Incorporated (SEL-20). The estimate values are open (UBD-63). |
| RG-07 | Side-by-side product comparison | Proposed deferral | No requirement created. | Proposed deferral. Not approved. |
| RG-08 | Responsive design and unreliable network handling | Incorporate the selected responsive design; investigate network-specific recovery | New requirements BR-CUS-016 and BR-ADM-011. BR-SAL-013 and BR-SAL-011 cover resuming a cart and repeated submission. | Partly incorporated (SEL-35, SEL-37). Recovery from an unreliable network beyond these is not approved and is left to requirements refinement. |

---

## 13. Stakeholder Overview

The stakeholders are those of BA-001 Section 9. The full stakeholder analysis is BA-003, which identifies further stakeholders; none of them is proposed here as a requirement owner.

Each business requirement names a **proposed** owner: the stakeholder role best placed to confirm that the requirement is met. **No ownership has been formally assigned.** All owners in this document are proposals for the Business Owner to confirm.

| ID | Stakeholder | Interest in these requirements | Requirements proposed to own |
|---|---|---|---|
| STK-01 | Business Owner | Commercial viability, safe launch, approval of policies and scope. | 36: BR-CAT (1), BR-INV (1), BR-CUS (8), BR-SAL (3), BR-CUR (3), BR-RET (1), BR-LOC (4), BR-ADM (1), BR-SEC (4), BR-RPT (3), BR-MIG (7) |
| STK-02 | Administrator | A secure, controlled platform; catalog and staff administration. | 22: BR-CAT (8), BR-CUS (1), BR-LOC (2), BR-ADM (5), BR-SEC (4), BR-MIG (2) |
| STK-03 | Inventory Manager | Accurate, traceable stock. | 33: BR-CAT (2), BR-INV (16), BR-SAL (1), BR-RET (2), BR-SUP (6), BR-ADM (1), BR-RPT (2), BR-MIG (3) |
| STK-04 | Order Manager | Orders that move reliably from confirmation to completion. | 39: BR-CUS (1), BR-SAL (7), BR-ORD (10), BR-FUL (15), BR-LOC (1), BR-ADM (2), BR-NOT (1), BR-RPT (2) |
| STK-05 | Accountant | Precise, reconcilable financial records. | 31: BR-SAL (2), BR-ORD (1), BR-PAY (12), BR-CUR (6), BR-RET (3), BR-SUP (1), BR-LOC (1), BR-ADM (1), BR-SEC (1), BR-RPT (3) |
| STK-06 | Customer Support Representative | The means to help customers quickly and consistently. | 19: BR-CUS (6), BR-RET (2), BR-LOC (1), BR-ADM (1), BR-SEC (1), BR-NOT (8) |
| STK-07 | Delivery Personnel | Clear assignments. The business's own delivery staff and third-party providers both deliver (SEL-11). | None proposed; affected by BR-FUL and BR-PAY-012 |
| STK-08 | Supplier | Accurate receiving of the goods supplied. | None proposed; affected by BR-SUP |
| STK-09 | Customer | Correct prices and availability, convenient checkout, reliable fulfillment, privacy. | None; the beneficiary of BR-CAT, BR-CUS, BR-SAL, BR-LOC, and BR-NOT |

Two ownership gaps were found. No catalog or merchandising role exists, so the Administrator is proposed for catalog requirements. No role is named for staff at the store who hand over pickup orders, so the Order Manager is proposed for pickup requirements. Both should be settled in the stakeholder analysis (UBD-27).

---

## 14. Business Requirements

### 14.1 How Requirements Are Defined

Each requirement is one row with the following fields.

| Field | Content |
|---|---|
| ID | Unique, stable identifier in the form `BR-<category>-nnn`. |
| Requirement | Short name. |
| Description | What the business requires. |
| Business Rationale | Why the requirement exists. |
| Priority | Must Have, Should Have, Could Have, or Won't Have (see [Section 27](#27-requirement-prioritization)). |
| Release | Target release: R1, R2, or R3. |
| Owner | Proposed stakeholder owner. Not formally assigned. |
| Source | The BA-001 identifiers the requirement derives from, including `SEL-` identifiers for checkpoint selections. Where BA-001 gives no identifier, the section is cited. |
| Acceptance Criteria | The observable business outcome that shows the requirement is met. |
| Dependencies | Related requirements and unresolved decisions (`UBD-`). |
| Status | Confirmed, Selected, Proposed, or Pending Decision (see [Section 1.1](#11-labels-used-in-this-document)). |

Requirements say **what** the business needs. They do not say how the platform provides it. Where a requirement depends on a policy the business has not decided, the requirement states the need and names the decision; it does not supply the policy.

### 14.2 Summary

| Category | Name | Requirements |
|---|---|---|
| BR-CAT | Product Catalog | 11 |
| BR-INV | Inventory Management | 17 |
| BR-CUS | Customer Management | 16 |
| BR-SAL | Sales and Checkout | 13 |
| BR-ORD | Order Management | 11 |
| BR-PAY | Payment Management | 12 |
| BR-CUR | Currency Management | 9 |
| BR-FUL | Fulfillment | 15 |
| BR-RET | Returns and Refunds | 8 |
| BR-SUP | Suppliers and Procurement | 7 |
| BR-LOC | Localization | 9 |
| BR-ADM | Administration | 11 |
| BR-SEC | Business Security and Governance | 10 |
| BR-NOT | Notifications | 9 |
| BR-RPT | Business Reporting | 10 |
| BR-MIG | Business Transition and Migration | 12 |
| | **Total** | **180** |

### 14.3 BR-CAT — Product Catalog

No catalog or merchandising role exists among the BA-001 stakeholders. Catalog content in Khmer and English is maintained by an authorized catalog administrator (SEL-24), a responsibility held within the Administrator role unless the business assigns it elsewhere (BA-003).

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-CAT-001 | Centralized Product Information | The business must hold one authoritative record of each product it sells online, maintained in one place. | Conflicting product records cause wrong prices, wrong descriptions, and customer disputes. | Must Have | R1 | Administrator (STK-02) | CAP-A-02, CAP-S-02, BP-01 | Each product sold online has exactly one record, and the storefront shows what that record holds. | BR-MIG-001 | Confirmed |
| BR-CAT-002 | Multiple Product Categories | Products must be organized into categories that customers can browse, across the range of general products the business sells. Authorized staff must be able to create and change the categories. | The business sells across multiple categories, and customers need a way to navigate them. | Must Have | R1 | Administrator (STK-02) | DEC-03, CAP-S-04, CAP-A-02, SEL-21 | Every published product belongs to at least one category and can be reached by browsing. Staff can add, rename, and retire a category; the list is not fixed in advance. | UBD-31 | Confirmed |
| BR-CAT-003 | Product Variants | A product must be able to have variants, each sold and stocked separately. | Customers choose between versions of a product, and the business must price and stock each one. | Must Have | R1 | Administrator (STK-02) | BP-02, CAP-S-05, CAP-A-03 | A customer can choose a variant, and each variant has its own price and stock. | UBD-31 | Confirmed |
| BR-CAT-004 | Unique Product Identification | Every sellable product or variant must carry a unique SKU. | Stock, orders, and reports depend on identifying each item without ambiguity. | Must Have | R1 | Inventory Manager (STK-03) | BP-02, CAP-A-03, ASM-06, RSK-18, SEL-06 | No two sellable items share a SKU. | UBD-06, BR-MIG-004 | Confirmed |
| BR-CAT-005 | Product Availability | Customers must be shown whether a product can currently be bought, based on the business's own stock record. | Showing unavailable products as available leads to cancelled orders. | Must Have | R1 | Inventory Manager (STK-03) | BP-01, BP-03, CAP-S-05 | A product with no available stock cannot be ordered. | BR-INV-003 | Confirmed |
| BR-CAT-006 | Product Images | Products must be presented to customers with images. | Online customers cannot inspect a product; images support the buying decision. | Must Have | R1 | Administrator (STK-02) | CAP-S-05, CAP-A-02, RSK-17 | Every published product displays at least one image. | UBD-41 | Proposed |
| BR-CAT-007 | Product Visibility and Publication | Staff must control which products are visible to customers, and when. | A product must not be offered before its information, price, and stock are ready. | Must Have | R1 | Administrator (STK-02) | CAP-A-02, BP-15 | A product that is not published cannot be found or bought by customers. | UBD-41 | Proposed |
| BR-CAT-008 | Bilingual Product Information | Customer-facing product information must be available in Khmer and English, and must be maintained in both languages by an authorized catalog administrator. | The storefront serves customers in both languages. | Must Have | R1 | Administrator (STK-02) | DEC-06, CAP-S-19, ASM-12, SEL-24 | A customer sees product names and descriptions in the language they have chosen. | BR-LOC-004, UBD-41 | Confirmed |
| BR-CAT-009 | Product Search and Filtering | Customers must be able to find products by searching and by narrowing results. | Across many categories, browsing alone is not enough to find a product. | Should Have | R1 | Administrator (STK-02) | CAP-S-03 | A customer can find a known product by searching for it in either storefront language. | BR-CAT-008 | Confirmed |
| BR-CAT-010 | AI-Powered Product Recommendations | The business may later suggest relevant products to customers automatically. | Supports growth once the core operation is stable. | Won't Have | R3 | Business Owner (STK-01) | BA-001 §17.2 | Not part of the commercial launch. To be defined if approved. | — | Confirmed |
| BR-CAT-011 | Out-of-Stock Product Visibility | A published product with no available stock must stay visible to customers, marked as out of stock, and must not be purchasable. | Customers can still find the product and learn that it is unavailable, instead of concluding that the business does not sell it. | Should Have | R1 | Administrator (STK-02) | SEL-23, CAP-S-05, BP-03 | A product whose available stock is zero appears when browsing and searching, carries an out-of-stock indicator, and cannot be ordered. | BR-CAT-005 | Selected |

### 14.4 BR-INV — Inventory Management

Online stock is a separate allocation within the single inventory location (SEL-04). BR-INV-014 states the separation, BR-INV-016 the transfers between the store's stock and the online allocation, and BR-INV-017 the point at which stock is deducted. The quantity model is in Section 26.2.

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-INV-001 | Single Inventory Location | All stock sold through the platform must be held and managed at one inventory location at launch. | The business approved a single location for launch, which keeps stock control simple. | Must Have | R1 | Inventory Manager (STK-03) | DEC-05, CON-11 | Every stock quantity in the platform belongs to the one inventory location. | UBD-32 | Confirmed |
| BR-INV-002 | Accurate Stock Quantities | The recorded quantity of each SKU in the online allocation must match the physical quantity the business holds for online sale. | Every availability decision depends on this figure. | Must Have | R1 | Inventory Manager (STK-03) | BP-03, CAP-A-04, RSK-16, SEL-04 | A physical count of sampled SKUs matches the recorded quantities, or the differences are explained and corrected. | BR-INV-014, BR-INV-012 | Confirmed |
| BR-INV-003 | Available and Reserved Inventory | The business must be able to tell stock that can still be sold from stock already committed to orders. | Committed stock must not be sold twice. | Must Have | R1 | Inventory Manager (STK-03) | BP-04, CAP-A-04 | For each SKU, staff can see the quantity held, the quantity reserved, and the quantity available. | — | Confirmed |
| BR-INV-004 | Inventory Reservations | Stock must be reserved from the online allocation when an order is placed, and held until the order is dispatched or collected, is cancelled, or expires. | An order in progress must be sure of its stock, and abandoned orders must not lock stock. | Must Have | R1 | Inventory Manager (STK-03) | BP-04, BP-05, SEL-07, SEL-08 | Placing an order reduces the available quantity. Cancelling it or letting it expire restores it. Dispatch or collection consumes the reservation and leaves the available quantity unchanged. | UBD-15 | Confirmed |
| BR-INV-005 | Prevention of Overselling | The business must never accept an order for more stock than is available. | Selling unavailable stock leads to cancellations, refunds, and loss of trust. | Must Have | R1 | Inventory Manager (STK-03) | BP-03, RSK-02 | When two customers try to buy the last unit, only one order is accepted. | BR-INV-003, BR-INV-014 | Confirmed |
| BR-INV-006 | Stock Movement History | Every change to a stock quantity must be recorded with what changed, by how much, why, when, and by whom. | The business must be able to explain every change in stock. | Must Have | R1 | Inventory Manager (STK-03) | BP-12, CAP-A-05, DEC-22 | For any SKU, staff can list every movement between two dates, and the movements account for the change in quantity. | — | Confirmed |
| BR-INV-007 | Goods Receiving | Staff must be able to record goods received into stock after verifying their quantity and condition. | Stock must enter the platform in a controlled way from the first day of trading. | Must Have | R1 | Inventory Manager (STK-03) | DEC-23, CAP-A-08, WF-04 | Received goods increase stock only after staff record and verify them, and each receipt leaves a movement record. | BR-SUP-002 | Confirmed |
| BR-INV-008 | Inventory Adjustments | Authorized staff must be able to correct a stock quantity, stating the reason, under the approval the business requires for a sensitive operation. | Counting errors, loss, and breakage happen; corrections must be controlled and visible. | Must Have | R1 | Inventory Manager (STK-03) | BP-12, BP-15, CAP-A-04, SEL-10 | Every adjustment shows its reason and the staff member who made it. | BR-SEC-009, BR-SEC-002, UBD-45 | Proposed |
| BR-INV-009 | Damaged Inventory | Damaged stock must be recorded separately and must not be available for sale. | Customers must not receive damaged goods. | Must Have | R1 | Inventory Manager (STK-03) | BP-13 | Stock recorded as damaged cannot be ordered by customers. | — | Confirmed |
| BR-INV-010 | Returned Inventory | Returned products must be held apart from sellable stock until staff have inspected and classified them. | A returned product may not be fit for resale. | Must Have | R1 | Inventory Manager (STK-03) | BP-13, WF-05, SEL-28 | A returned item becomes available for sale only after staff have inspected it and classified it as sellable. | BR-RET-006 | Confirmed |
| BR-INV-011 | Low-Stock Monitoring | Staff must be able to see which products are running low. | Timely replenishment avoids lost sales. | Should Have | R1 | Inventory Manager (STK-03) | CAP-A-04, WF-04 | Staff can list the SKUs at or below a level the business sets. | — | Proposed |
| BR-INV-012 | Inventory Reconciliation | The business must be able to compare the recorded online allocation with a physical count, record the discrepancies, and correct them in a controlled way. | Records drift from reality, and goods may move between the store's stock and the online allocation without a recorded transfer. | Must Have | R1 | Inventory Manager (STK-03) | BP-12, RSK-15, RSK-16, RSK-23, SEL-04 | After a count, differences are listed, approved, and corrected through recorded adjustments. | BR-INV-014, BR-INV-008 | Proposed |
| BR-INV-013 | Accountability for Inventory Changes | Every inventory change must be attributable to a named staff member or to an identified order. | Unattributed stock changes cannot be investigated. | Must Have | R1 | Inventory Manager (STK-03) | BP-12, BP-16, DEC-21 | No stock movement exists without an identified staff member or order behind it. | BR-SEC-006 | Confirmed |
| BR-INV-014 | Separate Online Stock Allocation | Stock for online sale must be held as a separate online allocation within the single inventory location, so that sales made over the counter in the physical store do not draw on stock allocated to online sale or reserved for online orders. | POS is outside the platform and the store keeps paper or manual records, so the platform cannot see store sales. | Must Have | R1 | Inventory Manager (STK-03) | DEC-14, DEC-15, RSK-15, OQ-14, CON-17, SEL-04 | Online availability is calculated from the online allocation only. A store sale changes no online quantity. Goods reserved for an online order are not sold in the store. | UBD-01, UBD-61 | Selected |
| BR-INV-015 | Multiple Inventory Locations | The business may later hold and fulfill stock from more than one location. | Supports growth beyond a single location. | Won't Have | R3 | Business Owner (STK-01) | DEC-05, BA-001 §17.2 | Not part of the commercial launch. To be defined if approved. | — | Confirmed |
| BR-INV-016 | Controlled Allocation Transfers | Stock must move between the store's stock and the online allocation only through a transfer that an authorized person records with its quantity and reason. | Unrecorded movement between the two allocations makes the online stock record wrong. | Must Have | R1 | Inventory Manager (STK-03) | SEL-04, CON-17, BP-12, RSK-23, CAP-A-23 | Every transfer shows the SKU, quantity, direction, reason, date, and the person who recorded it, and appears in the stock movement history. A transfer out of the online allocation cannot take stock that is reserved. | BR-INV-014, BR-INV-006, UBD-61 | Selected |
| BR-INV-017 | Stock Deduction at Handover | Stock must be deducted from sellable online stock once, when a delivery order is dispatched or a pickup order's collection is confirmed. The order's reservation must be consumed at the same moment. | Deducting earlier, later, or more than once makes the stock record disagree with the goods. | Must Have | R1 | Inventory Manager (STK-03) | SEL-09, BP-03, BP-04, BP-12, WF-02, WF-03 | Dispatch or confirmed collection reduces sellable stock by the order quantity and leaves available stock unchanged. A redelivery, a repeated confirmation, or a later cancellation does not change stock again. | BR-INV-004, BR-FUL-011 | Selected |

### 14.5 BR-CUS — Customer Management

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-CUS-001 | Registered Customer Accounts | Customers must be able to create an account with an email address and password, sign in to it, and recover access to it. | Returning customers benefit from saved details and a record of their orders. | Must Have | R1 | Administrator (STK-02) | DEC-10, CAP-S-01, SEL-30 | A customer can register with an email address and password, sign in, recover access after forgetting the password, and place an order under the account. | — | Confirmed |
| BR-CUS-002 | Guest Customer Purchasing | Customers must be able to buy without creating an account. | Requiring an account turns away customers who want to buy once and quickly. | Must Have | R1 | Business Owner (STK-01) | DEC-10, CAP-S-17 | A customer can place an order without registering or signing in. | — | Confirmed |
| BR-CUS-003 | Customer Contact Information | The business must hold the contact details needed to fulfill and support each order, for guests and registered customers alike. | Delivery, pickup, and notifications all depend on reaching the customer. | Must Have | R1 | Customer Support Representative (STK-06) | CAP-S-16, CAP-A-13, DEC-24 | Every order carries contact details sufficient to deliver it or to announce that it is ready for pickup. | UBD-25 | Proposed |
| BR-CUS-004 | Customer Order History | Registered customers must be able to see their past orders. | Customers expect to check what they bought and when. | Should Have | R1 | Customer Support Representative (STK-06) | CAP-S-12 | A signed-in customer sees a list of their own orders and no one else's. | BR-CUS-001 | Proposed |
| BR-CUS-005 | Customer Privacy | Customer personal information must be collected only as needed, used only for the business's legitimate purposes, and seen only by those entitled to see it. | Customers trust the business with personal details; misuse harms them and the business. | Must Have | R1 | Business Owner (STK-01) | BP-15, CON-09, RSK-11 | Staff without a need cannot view customer personal information, and customers see only their own. | UBD-29 | Confirmed |
| BR-CUS-006 | Address Management | Customers must be able to give a delivery address suited to Cambodia, and registered customers must be able to save addresses. | Home delivery depends on a usable address. | Must Have | R1 | Order Manager (STK-04) | CAP-S-09, WF-02 | A delivery order carries an address the delivery party can use, and a registered customer can reuse a saved address. | BR-LOC-007, UBD-13 | Proposed |
| BR-CUS-007 | Customer Communication | The business must be able to contact customers about their orders in the customer's chosen language. | Customers need to know what is happening to their order. | Must Have | R1 | Customer Support Representative (STK-06) | CAP-S-15, DEC-24, DEC-06 | A customer who ordered in Khmer or English receives order messages in that language. | UBD-25 | Confirmed |
| BR-CUS-008 | Secure Guest Order Lookup | A guest must be able to check their own order, and nobody else's, by giving the order reference and proving control of the contact detail used for the order. | Guests have no account, yet still need to follow their order without exposing it to others. | Must Have | R1 | Customer Support Representative (STK-06) | CAP-S-18, DEC-10, RSK-20, OQ-15, SEL-29 | A guest can view their order after the check. A person who knows the order reference and the contact detail, but cannot prove control of that contact, cannot. | UBD-16 | Selected |
| BR-CUS-009 | Customer Support | Customers must be able to reach the business through a contact form and the contact channels the business publishes. Staff must be able to find the customer and order and record what was done. | Customers will need help from the first order. | Must Have | R1 | Customer Support Representative (STK-06) | DEC-25, CAP-A-22, CAP-S-24, SEL-31 | A customer can send an enquiry through the contact form. The business's contact channels are shown on the storefront. Support staff can find any order from the details a customer gives, and each enquiry leaves a record of its outcome. | UBD-26 | Confirmed |
| BR-CUS-010 | Customer Profile Management | Registered customers must be able to keep their own details up to date. | Out-of-date contact details cause failed deliveries and missed notifications. | Should Have | R1 | Customer Support Representative (STK-06) | CAP-S-16 | A signed-in customer can change their own contact details. | BR-CUS-001 | Proposed |
| BR-CUS-011 | Wishlist | Customers may save products they are interested in for later. | Encourages return visits; not needed to trade. | Could Have | R2 | Business Owner (STK-01) | CAP-S-07 | A registered customer can save a product and find it again later. | UBD-38 | Proposed |
| BR-CUS-012 | Product Ratings and Reviews | Registered customers may rate and review a product. Only a customer with a verified purchase of that product may review it. | Reviews help other customers decide, but require moderation effort. | Could Have | R2 | Business Owner (STK-01) | CAP-S-14, SEL-22 | A registered customer with a completed purchase of a product can rate and review it. A guest, or a customer who has not bought it, cannot. The business controls what is published. | UBD-38, UBD-62, BR-CUS-001 | Selected |
| BR-CUS-013 | Customer Loyalty Programme | The business may later reward repeat customers. | Supports growth once the core operation is stable. | Won't Have | R3 | Business Owner (STK-01) | BA-001 §17.2 | Not part of the commercial launch. To be defined if approved. | — | Confirmed |
| BR-CUS-014 | Published Customer Policies | The business's delivery, cancellation, return, and privacy policies must be published to customers in Khmer and English before commercial launch. | Customers and staff need the same statement of what the business will do. Several requirements refer to an approved policy that customers could not otherwise read. | Must Have | R1 | Business Owner (STK-01) | SEL-40, CON-19, RSK-22, CAP-S-22 | Each of the four policies is approved by the Business Owner and can be read on the storefront in both languages before launch. | UBD-14, UBD-20, UBD-29, BR-LOC-004 | Selected |
| BR-CUS-015 | Accessibility Target | The Customer Storefront and the Administration Dashboard must be designed and tested against WCAG 2.2 AA as the target. | Customers and staff with disabilities must be able to use the platform. A stated target makes accessibility something that can be designed for and tested. | Must Have | R1 | Business Owner (STK-01) | SEL-36 | Accessibility has been considered in design, and both applications have been tested against WCAG 2.2 AA. The results and any known gaps are recorded. This is a target, not a statement of compliance. | UBD-51 | Selected |
| BR-CUS-016 | Mobile-First Responsive Storefront | The Customer Storefront must be designed for phones first and must work on tablets and desktop computers. | Customers are expected to shop mainly on phones (ASM-05). | Must Have | R1 | Business Owner (STK-01) | SEL-35, ASM-05 | A customer can complete a purchase on a phone-sized screen, and on a tablet and a desktop computer, without loss of function. | — | Selected |

### 14.6 BR-SAL — Sales and Checkout

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-SAL-001 | Online Product Purchasing | Customers must be able to buy the business's products online from start to finish. | This is the purpose of the platform. | Must Have | R1 | Business Owner (STK-01) | WF-01, CAP-S-08 | A customer can complete a purchase from choosing a product to receiving an order confirmation. | — | Confirmed |
| BR-SAL-002 | Shopping Cart | Customers must be able to collect several products before buying. | Customers commonly buy more than one item at a time. | Must Have | R1 | Order Manager (STK-04) | CAP-S-06 | A customer can add, change, and remove items before checking out. | — | Confirmed |
| BR-SAL-003 | Guest Checkout | A guest must be able to complete checkout by giving only the details needed for the order. | Confirmed checkout model. | Must Have | R1 | Order Manager (STK-04) | DEC-10, CAP-S-17, CAP-S-08 | A guest completes an order without creating an account. | BR-CUS-002 | Confirmed |
| BR-SAL-004 | Registered Checkout | A registered customer must be able to check out using the details saved on their account. | Confirmed checkout model; saves returning customers effort. | Must Have | R1 | Order Manager (STK-04) | DEC-10, CAP-S-08, CAP-S-01 | A signed-in customer completes an order using saved details, and the order appears in their history. | BR-CUS-001 | Confirmed |
| BR-SAL-005 | Accurate Pricing | The price charged must be the business's current price when the order is placed, whatever the customer's screen showed earlier. | The business, not the customer's device, decides the price. | Must Have | R1 | Business Owner (STK-01) | BP-01 | An order placed after a price change is charged the new price, and the customer is shown it before confirming. | — | Confirmed |
| BR-SAL-006 | Stock Availability Validation | Availability must be checked again at the moment the order is placed. | Stock may have been sold since the customer added it to the cart. | Must Have | R1 | Inventory Manager (STK-03) | BP-01, BP-03 | An order for an item that has just sold out is not accepted, and the customer is told why. | BR-INV-005 | Confirmed |
| BR-SAL-007 | Order Confirmation | The customer must receive a clear confirmation that the order was accepted, with a reference they can quote. | Customers need certainty that the order exists. | Must Have | R1 | Order Manager (STK-04) | WF-01, CAP-S-08 | Every accepted order shows the customer its reference and what was ordered. | BR-ORD-002, BR-NOT-001 | Confirmed |
| BR-SAL-008 | Transparent Order Totals | Before confirming, the customer must see the full amount to pay, what it is made up of, and its currency. A charge that has not been decided must not be shown as free. | Unexpected charges cause abandoned orders and disputes. | Must Have | R1 | Accountant (STK-05) | BP-11, WF-01, CAP-S-20, SEL-13, SEL-38 | The total shown before confirmation equals the total on the confirmed order, with every charge itemized. | UBD-14, UBD-22 | Confirmed |
| BR-SAL-009 | Delivery and Pickup Selection | The customer must be able to choose home delivery or in-store pickup for each order. | Confirmed fulfillment methods. | Must Have | R1 | Order Manager (STK-04) | DEC-11, CAP-S-11 | At checkout the customer chooses one of the two methods, and the order records the choice. | UBD-13, UBD-32 | Confirmed |
| BR-SAL-010 | Payment Method Selection | The customer must be offered the payment methods approved for the chosen fulfillment method, and no others. | Cash on delivery applies to delivery; payment at pickup applies to pickup. | Must Have | R1 | Accountant (STK-05) | DEC-12, DEC-13, CAP-S-10 | A delivery order offers online payment or cash on delivery; a pickup order offers online payment or payment at pickup. | UBD-11 | Confirmed |
| BR-SAL-011 | Protection Against Duplicate Orders | One purchase attempt must not create more than one order. | Repeated submission must not lead to duplicate orders, reservations, or charges. | Must Have | R1 | Order Manager (STK-04) | BP-09 | Submitting the same checkout more than once results in a single order. | — | Proposed |
| BR-SAL-012 | Promotions and Discounts | The business must be able to offer promotional prices and discounts. | Supports sales campaigns; not needed to begin trading. | Should Have | R2 | Business Owner (STK-01) | CAP-A-14 | Authorized staff can define an offer, and qualifying orders show the discount in their total. | — | Proposed |
| BR-SAL-013 | Persistent Shopping Cart | A customer's cart must be kept when a session is interrupted, so that the customer can resume. A kept cart reserves no stock and guarantees no price, exchange rate, or promotion; all are checked again at checkout. | Customers are interrupted, especially on phones and unreliable connections, and should not have to start again. | Should Have | R1 | Order Manager (STK-04) | SEL-37, CAP-S-06, BP-01 | After an interrupted session the customer finds the cart as they left it. At checkout, an item that is no longer available, or whose price has changed, is shown as such before the order is placed. | BR-SAL-002, BR-SAL-005, BR-SAL-006, UBD-58 | Selected |

### 14.7 BR-ORD — Order Management

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-ORD-001 | Order Creation | An order must be created only when the customer confirms it and its prices and stock have been verified. | An order is a commitment by the business and must rest on verified facts. | Must Have | R1 | Order Manager (STK-04) | BP-01, WF-01, CAP-A-09 | No order exists whose items were unavailable or wrongly priced when it was placed. | BR-SAL-005, BR-SAL-006 | Confirmed |
| BR-ORD-002 | Order Identification | Every order must have a unique reference that customers and staff can quote. | Support, fulfillment, and reconciliation all need to refer to one specific order. | Must Have | R1 | Order Manager (STK-04) | CAP-A-09 | No two orders share a reference, and staff can find an order from its reference. | — | Proposed |
| BR-ORD-003 | Order Lifecycle Management | Every order must move through defined stages from confirmation to completion or cancellation, and staff must be able to progress it. | Staff need to know what each order is waiting for. | Must Have | R1 | Order Manager (STK-04) | BP-07, CAP-A-09 | At any time staff can tell what stage an order is at and what happens next. | — | Confirmed |
| BR-ORD-004 | Order Status Tracking | Customers and staff must be able to see the current state of an order, its payment, and its fulfillment. | The three advance separately and each answers a different question. | Must Have | R1 | Order Manager (STK-04) | BP-07, CAP-S-13 | A cash-on-delivery order can be seen as dispatched and not yet paid at the same time. | — | Confirmed |
| BR-ORD-005 | Order Cancellation | An order must be cancellable under approved conditions before it is dispatched or collected. Cancellation releases its stock and leads to a refund request where payment was received. | Orders that cannot or should not be fulfilled must be closed in a controlled way. | Must Have | R1 | Order Manager (STK-04) | DEC-18, CAP-A-20, WF-06, BP-05, SEL-25 | A cancelled order no longer holds stock, shows who approved the cancellation and why, and leads to a refund request if it was paid. An order that has been dispatched or collected cannot be cancelled this way. | UBD-40, BR-PAY-008, BR-ORD-011 | Confirmed |
| BR-ORD-006 | Order History | The business must keep every order, including completed and cancelled orders, and be able to retrieve it. | Past orders are needed for support, accounting, and disputes. | Must Have | R1 | Order Manager (STK-04) | BP-06, CAP-A-09 | Staff can retrieve any past order with its full details. | UBD-29 | Confirmed |
| BR-ORD-007 | Order Information Preservation | An order must keep the product, price, currency, and exchange rate that applied when it was placed. | Later changes to products or prices must not rewrite what was bought. | Must Have | R1 | Accountant (STK-05) | BP-06, BP-11 | After a product's price or name changes, earlier orders still show the original values. | BR-CUR-006 | Confirmed |
| BR-ORD-008 | Order Fulfillment | Every confirmed order must be fulfilled by the method the customer chose. | The customer has been promised delivery or pickup. | Must Have | R1 | Order Manager (STK-04) | WF-02, WF-03, DEC-11 | Every confirmed order ends as delivered, collected, or cancelled; none is left without an outcome. | — | Confirmed |
| BR-ORD-009 | Order Completion | An order must be treated as complete only when the customer has the goods and payment has been received. | Completing an order early hides unfinished work and unpaid amounts. | Must Have | R1 | Order Manager (STK-04) | BP-14, WF-01 | No order is complete while goods remain with the business or payment remains outstanding. | — | Confirmed |
| BR-ORD-010 | Order Exception Handling | Orders that cannot proceed normally must be identifiable and resolved by responsible staff, with a record of what was done. | Stock shortfalls found at picking, unreachable customers, and payment discrepancies must not be lost. | Should Have | R1 | Order Manager (STK-04) | WF-02, WF-03, RSK-07 | Staff can list orders needing attention, and each shows how it was resolved. | UBD-19, UBD-18 | Proposed |
| BR-ORD-011 | Customer Cancellation Requests | A customer must be able to ask to cancel an order before it is dispatched or collected. Authorized staff must review the request. The request does not cancel the order by itself. | Customers change their minds, and the business must decide each case knowingly. | Should Have | R1 | Order Manager (STK-04) | SEL-25, WF-06, DEC-18, CAP-S-23 | A request made before dispatch or collection is recorded and shown to staff, who approve or reject it. The order's status is checked again when the cancellation is carried out. The customer is told the outcome. | BR-ORD-005 | Selected |

### 14.8 BR-PAY — Payment Management

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-PAY-001 | Online Payment | Customers must be able to pay for an order online. | Confirmed payment method for delivery and pickup orders. | Must Have | R1 | Accountant (STK-05) | DEC-12, DEC-13, CAP-S-10, SEL-42 | A customer can pay online for a delivery order and for a pickup order. | UBD-11, UBD-10 | Confirmed |
| BR-PAY-002 | Cash on Delivery | Customers must be able to pay in cash when a delivery order is handed over. | Confirmed payment method for delivery orders. | Must Have | R1 | Accountant (STK-05) | DEC-12, WF-02 | A delivery order can be placed without prior payment and is recorded as paid once cash is collected. | UBD-19 | Confirmed |
| BR-PAY-003 | Pay at Pickup | Customers must be able to pay when they collect a pickup order. | Confirmed payment method for pickup orders. | Must Have | R1 | Accountant (STK-05) | DEC-13, WF-03 | A pickup order can be placed without prior payment, and goods are handed over only once payment is recorded. | UBD-18 | Confirmed |
| BR-PAY-004 | Payment Verification | An online payment must be treated as successful only after it has been verified. | Goods must not be released against an unconfirmed payment. | Must Have | R1 | Accountant (STK-05) | BP-08 | An order whose online payment has not been verified is never shown as paid. | UBD-11 | Confirmed |
| BR-PAY-005 | Payment Transaction Tracking | Every payment attempt and its outcome must be recorded against its order. | The business must be able to answer what happened to any payment. | Must Have | R1 | Accountant (STK-05) | CAP-A-10, BP-09 | For any order, staff can see each payment attempt, its outcome, and when it happened. | — | Confirmed |
| BR-PAY-006 | Payment Status Management | The payment state of an order must be managed separately from its order and fulfillment states. | Payment and fulfillment do not advance together. | Must Have | R1 | Accountant (STK-05) | BP-07 | Staff can see whether an order is unpaid, paid, or refunded regardless of where its goods are. | — | Confirmed |
| BR-PAY-007 | Duplicate Payment Prevention | A customer must not be charged more than once for the same order. | Double charging harms customers and creates refund work. | Must Have | R1 | Accountant (STK-05) | BP-09, RSK-03 | Repeating a payment attempt for an order that is already paid does not take a second payment. | UBD-11 | Confirmed |
| BR-PAY-008 | Refund Management | Authorized staff must be able to raise a refund against a payment and follow it through approval (BR-RET-003) and execution (BR-RET-004) to a recorded outcome. | Once payments are accepted, the business needs a controlled way to return money. | Must Have | R1 | Accountant (STK-05) | DEC-19, CAP-A-10, WF-05, SEL-10 | A refund is recorded against the order and payment it relates to, with who raised it, who approved it, and who executed it. | UBD-21, UBD-11, BR-RET-003, BR-RET-004 | Confirmed |
| BR-PAY-009 | Failed Payment Handling | When an online payment fails or is abandoned, the customer must be told, the order must not be treated as paid, and its stock must be released when the reservation period for unpaid online orders ends. | Failed payments must not leave orders or stock in an uncertain state. | Must Have | R1 | Accountant (STK-05) | BP-08, BP-05, SEL-08 | An order with a failed payment shows as unpaid, and its stock returns to available when the reservation period ends. | UBD-15, UBD-57 | Proposed |
| BR-PAY-010 | Payment Reconciliation | The Accountant must be able to match money received and refunded against orders, for online payments, cash on delivery, and payments at pickup. | Unmatched money indicates error or loss. | Must Have | R1 | Accountant (STK-05) | CAP-A-10, RSK-03, RSK-05 | For a chosen period, payments and refunds can be matched to orders, and any that do not match are listed. | UBD-10, UBD-19 | Proposed |
| BR-PAY-011 | Financial Transaction Traceability | Every payment and refund must be traceable to its order, time, method, currency, and the person or source that recorded it. | Financial records must stand up to review. | Must Have | R1 | Accountant (STK-05) | BP-11, BP-16 | No payment or refund exists without an order, a currency, and an identified origin. | — | Confirmed |
| BR-PAY-012 | Offline Payment Collection Recording | Cash collected on delivery and payments taken at pickup must be recorded by the person who took them and handed over under control. | Money handled outside the online payment route is where discrepancies arise. | Must Have | R1 | Accountant (STK-05) | WF-02, WF-03, RSK-05, OQ-08 | Each offline payment shows who collected it and when, and collected amounts can be compared with amounts handed over. | UBD-19, UBD-12 | Proposed |

### 14.9 BR-CUR — Currency Management

The exchange rate source, update frequency, rounding policy, settlement currency, and payment gateway currency support are unresolved. The requirements below state what must hold whatever those policies turn out to be; they do not set the policies.

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-CUR-001 | USD Base Pricing | Product prices must be set and maintained in USD. | Confirmed base pricing currency; one base price avoids conflicting prices. | Must Have | R1 | Business Owner (STK-01) | DEC-08, BP-17 | Every product has one USD price, and staff set no separate KHR price. | — | Confirmed |
| BR-CUR-002 | KHR Converted Pricing | KHR prices must be derived from USD prices by conversion. | Confirmed secondary currency pricing. | Must Have | R1 | Business Owner (STK-01) | DEC-09, BP-17, DEC-07 | Every KHR price shown equals the USD price converted at the rate in force. | BR-CUR-003, UBD-09 | Confirmed |
| BR-CUR-003 | Controlled Exchange Rate Management | The exchange rate used for conversion must be set only by authorized staff, and every change must be recorded. | The rate affects every KHR price; an uncontrolled change misprices the whole catalog. | Must Have | R1 | Accountant (STK-05) | CAP-A-21, BP-15, BP-17, TBD-11 | Only authorized staff can change the rate, and the history shows each rate, when it applied, and who set it. | UBD-07, UBD-08 | Pending Decision |
| BR-CUR-004 | Consistent Currency Conversion | The same rate and the same method must be applied wherever an amount is converted at a given time. | A customer must not see different KHR amounts for the same price. | Must Have | R1 | Accountant (STK-05) | BP-17, BP-10 | At any moment, the KHR amount for a given USD amount is the same everywhere it appears. | BR-CUR-003 | Proposed |
| BR-CUR-005 | Transparent Customer-Facing Pricing | Customers must be shown prices in the supported currencies and must know the amount and currency they will pay before confirming. | Customers must not be surprised by the amount or currency charged. | Must Have | R1 | Business Owner (STK-01) | BP-11, CAP-S-20, DEC-07 | Before confirming, the customer sees the amount and currency that will be charged. | UBD-10 | Confirmed |
| BR-CUR-006 | Preservation of Applied Exchange Rates | The exchange rate applied to a transaction must be kept with that transaction. | Past orders, payments, and refunds must be explainable after the rate changes. | Must Have | R1 | Accountant (STK-05) | BP-06, BP-11, BP-17 | After the rate changes, an earlier order still shows the rate and amounts that applied to it. | — | Proposed |
| BR-CUR-007 | Explicit Transaction Currency | Every monetary amount recorded must state its currency. | With two currencies in use, an amount without a currency is ambiguous. | Must Have | R1 | Accountant (STK-05) | BP-11 | No order, payment, refund, or report shows an amount without its currency. | — | Confirmed |
| BR-CUR-008 | Accurate Financial Calculations | Monetary calculations must be exact. | Small errors repeated across many orders become real discrepancies. | Must Have | R1 | Accountant (STK-05) | BP-10 | Order totals equal the sum of their parts exactly, in every tested case. | — | Confirmed |
| BR-CUR-009 | Consistent Currency Rounding | Amounts must be rounded by one approved rule, applied the same way everywhere. | KHR amounts in particular need a rounding rule that customers and the Accountant both recognize. | Must Have | R1 | Accountant (STK-05) | BP-10, TBD-11 | The same amount is rounded to the same result wherever it appears, following the approved rule. | UBD-09 | Pending Decision |

### 14.10 BR-FUL — Fulfillment

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-FUL-001 | Home Delivery | The business must be able to deliver orders to the customer's address within the area it serves, using its own delivery staff and third-party providers. | Confirmed fulfillment method. | Must Have | R1 | Order Manager (STK-04) | DEC-11, WF-02, SEL-11, SEL-12 | A delivery order for an address in the served area reaches the customer and is confirmed as delivered. An address outside the served area is not offered home delivery. | UBD-12, UBD-13 | Confirmed |
| BR-FUL-002 | In-Store Pickup | The business must be able to hand orders to customers at a pickup location. | Confirmed fulfillment method. | Must Have | R1 | Order Manager (STK-04) | DEC-11, WF-03 | A pickup order is collected by the customer at the location they chose. | UBD-32 | Confirmed |
| BR-FUL-003 | Delivery Preparation | Staff must be able to see which delivery orders are ready to prepare and to record that the items have been picked. | Preparation is the first point at which a stock shortfall can be found. | Must Have | R1 | Order Manager (STK-04) | WF-02, CAP-A-11 | Staff can list delivery orders awaiting preparation and mark each as picked. | — | Confirmed |
| BR-FUL-004 | Packaging | The business must know whether an order has been packed and is ready to leave. | Dispatch must not be attempted for an order that is not packed. | Should Have | R1 | Order Manager (STK-04) | WF-02 | Staff can tell which prepared orders are packed. | — | Proposed |
| BR-FUL-005 | Delivery Assignment | Authorized staff must assign each delivery order to the delivery party responsible for it: a member of the business's own delivery staff or a third-party provider. | Someone must be accountable for each parcel and any cash collected. | Must Have | R1 | Order Manager (STK-04) | WF-02, CAP-A-11, TBD-07, SEL-11, SEL-14 | Every dispatched order shows who assigned it and who is delivering it. | UBD-12 | Selected |
| BR-FUL-006 | Delivery Status Tracking | Staff and customers must be able to see how far a delivery has progressed. | Customers ask where their order is; staff need to see deliveries at risk. | Should Have | R1 | Order Manager (STK-04) | CAP-A-11, CAP-S-13 | The current delivery stage of an order is visible to staff and to its customer. | UBD-12 | Confirmed |
| BR-FUL-007 | Delivery Confirmation | A delivery must be confirmed by authorized staff before the order is treated as delivered. | An unconfirmed delivery may not have happened. | Must Have | R1 | Order Manager (STK-04) | WF-02, BP-07, SEL-15 | No order shows as delivered without a recorded confirmation of who confirmed it and when. | UBD-12 | Confirmed |
| BR-FUL-008 | Pickup Preparation | Staff must be able to prepare a pickup order and set it aside for collection. | The order must be ready and findable when the customer arrives. | Must Have | R1 | Order Manager (STK-04) | WF-03, CAP-A-12 | Staff can list pickup orders awaiting preparation and mark each as ready. | UBD-32 | Confirmed |
| BR-FUL-009 | Ready-for-Pickup Notification | The customer must be told when a pickup order is ready to collect. | Customers must not travel to the store before the order is ready. | Must Have | R1 | Order Manager (STK-04) | WF-03, DEC-24 | Marking an order ready results in the customer being notified. | UBD-25 | Confirmed |
| BR-FUL-010 | Customer Pickup Verification | Each pickup order must have a unique pickup code. Staff must verify the code before handing the order over, and a code must not be usable once the order has been collected. | Goods must not be given to the wrong person. | Must Have | R1 | Order Manager (STK-04) | WF-03, BP-14, OQ-19, SEL-16 | An order cannot be recorded as collected without a recorded verification of its pickup code. A used code, or the code of another order, is refused. | UBD-17 | Selected |
| BR-FUL-011 | Pickup Completion | A pickup order must be completed only after collection has been confirmed. | An order is not complete while the goods are still in the store. | Must Have | R1 | Order Manager (STK-04) | BP-14, WF-03 | No pickup order is complete without a recorded collection. | BR-PAY-003 | Confirmed |
| BR-FUL-012 | Failed Delivery Handling | A delivery that does not succeed must be recorded and reviewed by staff, who reschedule it or cancel the order where it is eligible. Goods that come back must be inspected before any stock is restored. | Failed and refused deliveries tie up stock and cost money. | Must Have | R1 | Order Manager (STK-04) | WF-02, RSK-07, RSK-05, OQ-08, SEL-19 | Each failed delivery shows its reason, the staff decision, and its outcome. Returned goods are restored to sellable stock only after inspection, and a redelivery does not deduct stock a second time. | UBD-19, BR-INV-017, BR-INV-010 | Selected |
| BR-FUL-013 | Uncollected Pickup Order Handling | A pickup order that has not been collected must not be cancelled automatically. The customer must be reminded, and authorized staff must be able to see outstanding pickup orders, review them, and decide what is done. | Uncollected orders keep stock reserved, especially when unpaid, and no fixed deadline ends the reservation. The view of outstanding orders, reservation age, and reminder history is a proposed safeguard. | Must Have | R1 | Order Manager (STK-04) | WF-03, RSK-19, RSK-24, OQ-19, SEL-17, SEL-18 | Staff can see each outstanding pickup order with the date it became ready, how long its stock has been reserved, and the reminders sent. Its stock is released only by an authorized cancellation or another approved process. | UBD-18 | Selected |
| BR-FUL-014 | Third-Party Delivery Provider Integration | The business may connect the platform to delivery providers so that bookings and tracking are exchanged automatically. | Reduces manual effort once delivery volumes justify it. | Could Have | R2 | Order Manager (STK-04) | TBD-07, BA-001 §23 | Deliveries are booked and tracked without staff re-entering details. | UBD-12 | Proposed |
| BR-FUL-015 | Fulfillment Estimates | Before confirming an order, the customer must be shown the estimated time or date of delivery or of pickup readiness, as maintained by authorized staff. An estimate is not a guarantee. | Customers decide whether and how to buy partly on when they will have the goods. | Should Have | R1 | Order Manager (STK-04) | SEL-20, CAP-S-21 | The estimate staff have set for the chosen fulfillment method is shown before confirmation and is described as an estimate. Authorized staff can change it. | UBD-63 | Selected |

### 14.11 BR-RET — Returns and Refunds

Return requests, inspection, classification of returned stock, and return tracking are in Release 1 (SEL-26, SEL-28). The return eligibility period and conditions are undecided (UBD-20). Refund method, currency, timing, and calculation are deferred (UBD-21). A return approval is not a refund approval.

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-RET-001 | Return Request Management | The business must be able to record customer requests to return products and track each from request to outcome. | Requests must not be lost, and customers must receive an answer. | Should Have | R1 | Customer Support Representative (STK-06) | WF-05, CAP-A-24, SEL-26 | Every return request is recorded with its status and outcome. | UBD-20, BR-CUS-009 | Selected |
| BR-RET-002 | Return Eligibility Assessment | Every return request must be assessed against the business's approved return policy and approved or rejected, with the reason recorded. | Customers must be treated consistently and fairly. | Must Have | R1 | Customer Support Representative (STK-06) | WF-05, TBD-09, RSK-22, SEL-26, SEL-27 | An approved return and refund policy is published before launch, and each decision records the reason. | UBD-20 | Pending Decision |
| BR-RET-003 | Refund Approval | A refund must be approved by an authorized person before it is paid. The approver must not be the person who carries the refund out, and nobody approves their own request. | Refunds move money out of the business and must be controlled. | Must Have | R1 | Business Owner (STK-01) | DEC-19, BP-15, WF-05, SEL-10 | No refund is paid without a recorded approval by a staff member entitled to give it, who neither requested it nor executes it. | BR-SEC-008, BR-SEC-002, UBD-44 | Confirmed |
| BR-RET-004 | Refund Processing | An approved refund must be executed by an authorized person other than its approver, paid to the customer, and recorded against the original order and payment. | The customer must receive the money, and the books must show it. | Must Have | R1 | Accountant (STK-05) | DEC-19, WF-05, CAP-A-10, SEL-10 | An approved refund shows its amount, currency, method, date, and who executed it, linked to its order. | UBD-21, UBD-11 | Confirmed |
| BR-RET-005 | Product Condition Assessment | Returned products must be inspected, their condition recorded, and each classified as sellable or not, before any stock is restored. | Condition determines both the refund decision and whether the product can be resold. | Should Have | R1 | Inventory Manager (STK-03) | WF-05, BP-13, SEL-26, SEL-28 | Each returned product has a recorded condition and classification. Only products classified as sellable return to sellable stock. | BR-INV-010, BR-RET-001 | Selected |
| BR-RET-006 | Inventory Adjustment for Returns | Stock records must be updated when goods come back, without making them available for sale automatically. | Returned goods are stock the business holds, but may not be sellable. | Must Have | R1 | Inventory Manager (STK-03) | BP-13, BP-12, WF-05, SEL-28 | Goods that come back are recorded by a stock movement and are not sellable until assessed. | BR-INV-010 | Confirmed |
| BR-RET-007 | Return and Refund History | The business must keep a history of returns and refunds for each order and customer, showing the stage each has reached. | Needed for support, reconciliation, and spotting repeated problems. | Should Have | R1 | Accountant (STK-05) | WF-05, BP-16, SEL-26 | Staff can see every return and refund against an order, its current stage, and who acted on it. | — | Selected |
| BR-RET-008 | Prevention of Duplicate Refunds | The business must not refund more than was paid for an order, or refund the same amount twice. | Duplicate refunds are a direct financial loss. | Must Have | R1 | Accountant (STK-05) | BP-09, DEC-19 | A refund that would take total refunds above the amount paid is not allowed. | — | Proposed |

### 14.12 BR-SUP — Suppliers and Procurement

Launch-critical goods receiving (BR-SUP-002, with BR-INV-007) is separated from advanced procurement, which is planned for Release 2.

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-SUP-001 | Supplier Information Management | The business must be able to keep records of its suppliers. | Supplier details support purchasing and traceability. | Should Have | R2 | Inventory Manager (STK-03) | CAP-A-06 | Staff can record a supplier and find it again. | — | Proposed |
| BR-SUP-002 | Basic Goods Receiving Without Purchase Orders | At launch, staff must be able to receive goods into stock without a purchase order existing in the platform. | Purchase orders are planned for Release 2, but stock must enter the platform from the first day. | Must Have | R1 | Inventory Manager (STK-03) | DEC-23, CAP-A-08, WF-04 | Staff can record a goods receipt that is not linked to a purchase order. | BR-INV-007 | Confirmed |
| BR-SUP-003 | Purchasing Traceability | The business must be able to trace received stock back to where it came from and when it arrived. | Supports supplier queries and investigation of stock problems. | Should Have | R1 | Inventory Manager (STK-03) | BP-12, WF-04 | Each goods receipt shows its source and date. | — | Proposed |
| BR-SUP-004 | Supplier Product Relationships | The business may record which suppliers provide which products. | Speeds up reordering. | Could Have | R2 | Inventory Manager (STK-03) | CAP-A-06, WF-04 | Staff can see the suppliers of a product. | BR-SUP-001 | Proposed |
| BR-SUP-005 | Purchase Cost Records | The business must be able to record what it paid for the goods it receives. | Cost is needed to understand margin and stock value. | Should Have | R2 | Accountant (STK-05) | CAP-A-07, WF-04 | Received goods can carry a purchase cost and its currency. | UBD-42 | Proposed |
| BR-SUP-006 | Procurement History | The business must be able to review what it has ordered and received over time. | Supports planning and supplier review. | Should Have | R2 | Inventory Manager (STK-03) | CAP-A-07, WF-04 | Staff can list past purchases and receipts for a supplier or product. | BR-SUP-007 | Proposed |
| BR-SUP-007 | Purchase Order Management | The business must be able to raise purchase orders, track them, and receive goods against them. | Brings purchasing under the same control as sales; advanced procurement is planned after launch. | Should Have | R2 | Inventory Manager (STK-03) | CAP-A-07, WF-04 | A purchase order can be raised, followed, and matched to the goods received against it. | UBD-39, BR-SUP-001 | Proposed |

### 14.13 BR-LOC — Localization

Khmer is the default storefront language (SEL-33). The Administration Dashboard is in English initially (SEL-34).

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-LOC-001 | Khmer Storefront Language | The Customer Storefront must be fully usable in Khmer. | Confirmed storefront language. | Must Have | R1 | Business Owner (STK-01) | DEC-06, CON-12 | A customer can complete a purchase using the storefront in Khmer throughout. | — | Confirmed |
| BR-LOC-002 | English Storefront Language | The Customer Storefront must be fully usable in English. | Confirmed storefront language. | Must Have | R1 | Business Owner (STK-01) | DEC-06, CON-12 | A customer can complete a purchase using the storefront in English throughout. | — | Confirmed |
| BR-LOC-003 | Language Selection | The storefront must open in Khmer for a first-time visitor. Customers must be able to choose their language and change it at any time. | Customers should not be held to a language they did not choose. | Must Have | R1 | Business Owner (STK-01) | CAP-S-19, DEC-06, SEL-33 | A first-time visitor sees Khmer. A customer can switch between Khmer and English, and the choice is kept as they continue. | — | Confirmed |
| BR-LOC-004 | Bilingual Customer-Facing Content | All content the business publishes to customers must be available in both languages. The business provides the content in each language; automatic translation is not assumed. | Missing content in one language leaves those customers poorly served. | Must Have | R1 | Administrator (STK-02) | DEC-06, ASM-12, RSK-17, SEL-24 | Product information, policies, and help content exist in Khmer and English before launch. | UBD-41 | Confirmed |
| BR-LOC-005 | Local Currency Presentation | Amounts must be presented in the way customers in Cambodia expect for USD and for KHR. | Familiar presentation avoids misreading prices. | Must Have | R1 | Accountant (STK-05) | DEC-07, CAP-S-20 | USD and KHR amounts are shown with their currency and in the approved format. | UBD-09 | Proposed |
| BR-LOC-006 | Khmer Text Rendering | Khmer text must display correctly and legibly wherever customers read it. | Poorly rendered Khmer is hard to read and undermines trust. | Must Have | R1 | Business Owner (STK-01) | DEC-06 | A Khmer-speaking reviewer confirms that storefront and message text is displayed correctly on phones and computers. | — | Proposed |
| BR-LOC-007 | Cambodia-Compatible Contact and Address Information | Customers must be able to give phone numbers and addresses in the forms used in Cambodia. | Details that do not fit local practice cause failed deliveries and missed contact. | Must Have | R1 | Order Manager (STK-04) | DEC-04, CAP-S-09 | A customer in the delivery area can enter their phone number and address without workarounds. | UBD-13 | Proposed |
| BR-LOC-008 | Consistent Localized Customer Communication | Messages sent to customers must use the customer's chosen language and consistent wording. | Mixed-language or inconsistent messages confuse customers. | Must Have | R1 | Customer Support Representative (STK-06) | DEC-06, DEC-24, CAP-S-15 | Every order message a customer receives is in the language they chose. | UBD-25 | Confirmed |
| BR-LOC-009 | Administration Dashboard Language | The Administration Dashboard must be usable in English at launch, and must be built so that further languages can be added. | Staff must be able to read the dashboard. English is selected for launch; the business may want another language later. | Should Have | R1 | Administrator (STK-02) | OQ-13, SEL-34 | Staff can carry out their tasks in English, and dashboard text can be translated later without redesign. | UBD-24 | Selected |

### 14.14 BR-ADM — Administration

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-ADM-001 | Centralized Administration Dashboard | Staff must run the online business from one secure internal application. | Scattered tools lead to inconsistent records and weak control. | Must Have | R1 | Administrator (STK-02) | CAP-A-01, CON-07 | Authorized staff carry out their platform tasks in one application they sign in to. | — | Confirmed |
| BR-ADM-002 | Product Administration | Authorized staff must be able to create and maintain products, categories, variants, prices, and images. | The catalog changes continually and must be maintained by the business itself. | Must Have | R1 | Administrator (STK-02) | CAP-A-02, CAP-A-03 | Staff can add a product and see it on the storefront once published, without technical help. | — | Confirmed |
| BR-ADM-003 | Inventory Administration | Authorized staff must be able to view stock and carry out receiving, adjustment, and reconciliation. | Stock control is a daily activity. | Must Have | R1 | Inventory Manager (STK-03) | CAP-A-04, CAP-A-05 | Staff can carry out each inventory task and see its effect on stock. | — | Confirmed |
| BR-ADM-004 | Order Administration | Authorized staff must be able to find, review, and progress orders. | Orders need staff action to be fulfilled. | Must Have | R1 | Order Manager (STK-04) | CAP-A-09, CAP-A-20 | Staff can find any order and move it to its next stage. | — | Confirmed |
| BR-ADM-005 | Payment Administration | Authorized staff must be able to view payments, record offline payments, and manage refunds. | Payment records must be maintained and checked by the business. | Must Have | R1 | Accountant (STK-05) | CAP-A-10 | Staff can see the payment position of any order and record an offline payment or refund. | — | Confirmed |
| BR-ADM-006 | Fulfillment Administration | Authorized staff must be able to manage delivery and pickup from preparation to completion. | Fulfillment is coordinated by staff. | Must Have | R1 | Order Manager (STK-04) | CAP-A-11, CAP-A-12 | Staff can take a delivery order and a pickup order through every stage. | — | Confirmed |
| BR-ADM-007 | Customer Administration | Authorized staff must be able to find and view customer records in order to support customers. | Support depends on finding the customer quickly. | Should Have | R1 | Customer Support Representative (STK-06) | CAP-A-13, CAP-A-22 | Staff can find a registered customer or a guest's order from the details the customer gives. | BR-CUS-005 | Proposed |
| BR-ADM-008 | Staff Management | Administrators must be able to add staff, assign their roles, and remove their access. | Access must follow who actually works for the business. | Must Have | R1 | Administrator (STK-02) | DEC-20, CAP-A-16 | A departing staff member's access can be removed at once, and a new one given only the role they need. | UBD-27 | Confirmed |
| BR-ADM-009 | Business Settings | Authorized staff must be able to maintain the business information and operating values the platform relies on. | Values such as store details and charges change and must not need technical work. | Should Have | R1 | Administrator (STK-02) | CAP-A-18 | Authorized staff can change an operating value, and the change is recorded. | — | Proposed |
| BR-ADM-010 | Operational Oversight | The Business Owner and managers must be able to see the current state of orders, stock, and payments at a glance. | Problems should be seen before customers report them. | Should Have | R1 | Business Owner (STK-01) | CAP-A-01 | A manager can see today's orders, orders needing attention, and low stock in one view. | — | Proposed |
| BR-ADM-011 | Responsive Administration Dashboard | The Administration Dashboard must adapt to the screen sizes staff use. | Staff may work at a counter or where stock is kept, and not only at a desk. | Should Have | R1 | Administrator (STK-02) | SEL-35 | Staff can carry out their tasks on the screen sizes the business uses. | UBD-52 | Selected |

### 14.15 BR-SEC — Business Security and Governance

Approval and execution of a sensitive operation are separate, with Business Owner oversight (SEL-10). No monetary approval threshold has been set.

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-SEC-001 | Role-Based Staff Access | Each staff member must be able to do only what their role allows. | Sensitive operations must be limited to those entitled to perform them. | Must Have | R1 | Administrator (STK-02) | DEC-20, CAP-A-17, BP-15 | A staff member cannot open or use a function outside their role. | UBD-27 | Confirmed |
| BR-SEC-002 | Separation of Business Responsibilities | Approval and execution of a sensitive operation must be carried out by different people, under the oversight of the Business Owner. Holding more than one role must not allow a person to approve their own request. | Separation reduces error and fraud. One employee may hold several roles, so the control must apply to people and not to roles. | Should Have | R1 | Business Owner (STK-01) | BP-15, ASM-03, RSK-25, CAP-A-25, SEL-10, SEL-02 | Each sensitive operation records who requested, approved, and executed it. The approver differs from the executor. Where staffing prevents this, the oversight arrangement the Business Owner approved is applied and recorded. | UBD-27, UBD-44, UBD-45 | Selected |
| BR-SEC-003 | Protection of Sensitive Customer Information | Customer personal information must be protected from unauthorized access and disclosure. | Exposure harms customers and the business. | Must Have | R1 | Business Owner (STK-01) | BP-15, CON-09, RSK-11 | Only staff whose role requires it can view customer personal information. | UBD-29 | Confirmed |
| BR-SEC-004 | Protection of Financial Information | Payment and financial records must be visible only to staff who need them. | Financial information is commercially sensitive and a target for misuse. | Must Have | R1 | Accountant (STK-05) | BP-15, RSK-11 | Staff without a finance-related role cannot view financial reports or payment details beyond what their task needs. | UBD-27 | Confirmed |
| BR-SEC-005 | Authorization for Sensitive Operations | Operations that affect prices, stock, money, or access must require explicit authorization. | These operations can cause loss if misused. | Must Have | R1 | Administrator (STK-02) | BP-15 | Each sensitive operation is refused to staff who lack authority for it. | UBD-27 | Confirmed |
| BR-SEC-006 | Administrative Audit Logs | Important administrative actions must be recorded with who did what and when, and staff must not be able to alter the record. | The business must be able to establish what happened. | Must Have | R1 | Administrator (STK-02) | DEC-21, CAP-A-19, BP-16 | For any important action, authorized staff can see who performed it and when, and the record cannot be edited. | — | Confirmed |
| BR-SEC-007 | Accountability for Business Changes | Changes to products, prices, the exchange rate, and settings must be attributable to the person who made them. | A wrong price or rate must be traceable to its source. | Must Have | R1 | Administrator (STK-02) | BP-16 | A price or rate change shows the previous value, the new value, who changed it, and when. | — | Confirmed |
| BR-SEC-008 | Prevention of Unauthorized Refunds | Only authorized staff may approve refunds. | Refunds are a direct route for financial loss. | Must Have | R1 | Business Owner (STK-01) | BP-15, DEC-19, SEL-10 | A staff member without refund authority cannot approve a refund. | UBD-27 | Confirmed |
| BR-SEC-009 | Prevention of Unauthorized Inventory Adjustments | Only authorized staff may adjust stock quantities. | Adjustments can conceal loss or theft. | Must Have | R1 | Business Owner (STK-01) | BP-15, BP-12, SEL-10 | A staff member without adjustment authority cannot change a stock quantity. | UBD-27 | Confirmed |
| BR-SEC-010 | Secure Access to Customer Order Information | Order information must be available only to the customer it belongs to and to authorized staff. | Orders contain names, addresses, and purchases. | Must Have | R1 | Customer Support Representative (STK-06) | BP-15, CAP-S-18, RSK-20 | A customer cannot view another customer's order, whether registered or guest. | UBD-16 | Confirmed |

### 14.16 BR-NOT — Notifications

Registered customers see notifications in their account, and all customers receive external notifications through channels the business configures (SEL-32). The external channels and providers are not selected (UBD-25).

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-NOT-001 | Order Confirmation Notification | The customer must be notified when their order is accepted. | Confirms the order exists and gives the customer its reference. | Must Have | R1 | Customer Support Representative (STK-06) | DEC-24, CAP-S-15, WF-01 | Every accepted order results in a confirmation reaching the customer. | UBD-25 | Confirmed |
| BR-NOT-002 | Payment Confirmation Notification | The customer must be notified when a payment for their order is confirmed, where applicable. | Reassures the customer that an online payment succeeded. | Should Have | R1 | Customer Support Representative (STK-06) | DEC-24, BP-08 | A verified online payment results in a confirmation reaching the customer. | UBD-25 | Confirmed |
| BR-NOT-003 | Order Status Update Notifications | The customer must be notified of significant changes to their order. | Reduces enquiries and uncertainty. | Should Have | R1 | Customer Support Representative (STK-06) | DEC-24, CAP-S-13 | The customer is told when their order reaches each stage the business has chosen to announce. | UBD-25 | Confirmed |
| BR-NOT-004 | Delivery Update Notifications | The customer must be notified when their order is out for delivery and when it is delivered. | The customer needs to be available to receive it. | Should Have | R1 | Customer Support Representative (STK-06) | DEC-24, WF-02 | A customer with a delivery order is told when it has been dispatched. | UBD-25, UBD-12 | Confirmed |
| BR-NOT-005 | Ready-for-Pickup Notification Delivery | The ready-for-pickup message must reach the customer and tell them where and when to collect and how to present the pickup code. | The pickup process depends on it. | Must Have | R1 | Customer Support Representative (STK-06) | DEC-24, WF-03, SEL-16 | The ready-for-pickup message states the pickup location, opening hours, and the pickup code or how to obtain it. | UBD-25, UBD-33, UBD-17 | Confirmed |
| BR-NOT-006 | Cancellation Notifications | The customer must be notified when their order is cancelled, with the reason. | A customer must not wait for an order that will not arrive. | Must Have | R1 | Customer Support Representative (STK-06) | DEC-18, DEC-24, WF-06 | Every cancelled order results in a notification to its customer. | UBD-25 | Confirmed |
| BR-NOT-007 | Refund Notifications | The customer must be notified when a refund is made. | The customer needs to know money is being returned and how. | Must Have | R1 | Customer Support Representative (STK-06) | DEC-19, DEC-24 | Every refund results in a notification stating the amount and currency. | UBD-25 | Confirmed |
| BR-NOT-008 | Operational Exception Notifications | Responsible staff must be alerted to events that need their action. | Failed payments, failed deliveries, uncollected orders, and low stock need a timely response. | Should Have | R1 | Order Manager (STK-04) | RSK-07, RSK-19, CAP-A-01 | Staff responsible for an exception are made aware of it without having to search for it. | UBD-25 | Proposed |
| BR-NOT-009 | In-App Notifications | Registered customers must be able to see their order notifications within their account on the storefront. External notifications must be sent to all customers through the channels the business configures. | A registered customer has somewhere to look that does not depend on an external channel. A guest has no account and depends on external notifications. | Should Have | R1 | Customer Support Representative (STK-06) | SEL-32, DEC-24, CAP-S-15 | A signed-in customer sees the notifications for their orders in their account. A guest receives order notifications through a configured external channel. | UBD-25, BR-CUS-001 | Selected |

### 14.17 BR-RPT — Business Reporting

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-RPT-001 | Sales Reporting | The business must be able to see what it has sold, over a chosen period. | Sales are the primary measure of the channel. | Must Have | R1 | Business Owner (STK-01) | CAP-A-15, SC-08 | A manager can obtain sales for a chosen period by product and category, with currency stated. | — | Proposed |
| BR-RPT-002 | Order Reporting | The business must be able to see the number and state of orders over a chosen period. | Shows workload and where orders are held up. | Should Have | R1 | Order Manager (STK-04) | CAP-A-15, SC-06 | A manager can see orders by state, fulfillment method, and checkout type for a chosen period. | — | Proposed |
| BR-RPT-003 | Payment Reporting | The business must be able to see payments received by method and currency. | Supports cash control and reconciliation. | Must Have | R1 | Accountant (STK-05) | CAP-A-15, CAP-A-10, SC-05 | The Accountant can obtain payments for a chosen period by method and currency. | — | Proposed |
| BR-RPT-004 | Inventory Reporting | The business must be able to see current stock held, reserved, and available. | Supports replenishment and control. | Should Have | R1 | Inventory Manager (STK-03) | CAP-A-15, CAP-A-04 | The Inventory Manager can obtain current stock for all SKUs. | — | Proposed |
| BR-RPT-005 | Stock Movement Reporting | The business must be able to review stock movements by period, product, and type. | Reveals patterns of loss, damage, and adjustment. | Should Have | R1 | Inventory Manager (STK-03) | CAP-A-05, BP-12, SC-04 | The Inventory Manager can list movements for a chosen period and type. | — | Proposed |
| BR-RPT-006 | Refund Reporting | The business must be able to see refunds made, with amounts and reasons. | Rising refunds point to product, fulfillment, or control problems. | Should Have | R1 | Accountant (STK-05) | CAP-A-10, CAP-A-15 | The Accountant can list refunds for a chosen period with their reasons. | — | Proposed |
| BR-RPT-007 | Fulfillment Reporting | The business must be able to see how deliveries and pickups are performing. | Shows failed deliveries and uncollected orders. | Should Have | R1 | Order Manager (STK-04) | CAP-A-11, CAP-A-12, SC-06 | A manager can see completed, failed, and uncollected orders for a chosen period. | — | Proposed |
| BR-RPT-008 | Basic Business Performance Monitoring | The Business Owner must be able to see a summary of how the online business is performing. | Supports day-to-day decisions without assembling figures by hand. | Should Have | R1 | Business Owner (STK-01) | CAP-A-01, SC-08 | The Business Owner can see a summary of sales, orders, and stock for a chosen period. | — | Proposed |
| BR-RPT-009 | Financial Reconciliation Support | Reports must give the Accountant what is needed to reconcile payments and refunds against orders. | Reconciliation is how payment errors are found. | Must Have | R1 | Accountant (STK-05) | CAP-A-10, RSK-03, SC-05 | The Accountant can reconcile a period from the reports, without rebuilding figures by hand. | BR-PAY-010, UBD-23 | Proposed |
| BR-RPT-010 | Advanced Business Reporting and Analytics | The business may later obtain deeper analysis of sales, customers, and operations. | Useful once there is enough trading history to analyze. | Could Have | R2 | Business Owner (STK-01) | CAP-A-15, BA-001 §17.2 | Managers can analyze trends beyond the essential reports. | — | Proposed |

### 14.18 BR-MIG — Business Transition and Migration

The verified product catalog and the opening stock are brought into the platform. Historical data is brought in only if required (SEL-39). BR-MIG-003 and BR-MIG-011 apply only if the business finds that the data exists and is needed.

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-MIG-001 | Existing Product Data Assessment | The business's existing product information must be assessed, verified, and prepared before it is used in the platform. | Existing records are paper or manual, so product information may have to be compiled and checked by hand. | Must Have | R1 | Business Owner (STK-01) | DEC-01, OQ-01, RSK-17, SEL-03, SEL-39 | The business has confirmed what product information exists and has verified the catalog that is loaded. | UBD-03 | Selected |
| BR-MIG-002 | Existing Inventory Data Assessment | The business's existing stock records must be assessed before opening quantities are set. They inform the count; they do not replace it. | Existing records are paper or manual and may not be reliable enough to load. | Must Have | R1 | Inventory Manager (STK-03) | DEC-01, OQ-01, RSK-16, SEL-03, SEL-05 | The business has confirmed what stock records exist and how reliable they are. | BR-MIG-005 | Proposed |
| BR-MIG-003 | Existing Customer Data Assessment | Where the business holds customer records, it must decide whether any are brought into the platform, and on what basis. | Customer data may not exist, and using it may be restricted. | Could Have | R1 | Business Owner (STK-01) | DEC-01, OQ-01, ASM-09 | The business has recorded a decision on existing customer data before launch. | UBD-04, UBD-29 | Pending Decision |
| BR-MIG-004 | Data Quality Validation | Any data placed in the platform before launch must be checked for completeness and correctness. | Errors loaded at the start affect every later order. | Must Have | R1 | Administrator (STK-02) | RSK-17, RSK-18, RSK-21, SEL-39 | Every product loaded has a unique SKU, a USD price, a category, and the agreed minimum information. | UBD-41, UBD-06 | Selected |
| BR-MIG-005 | Initial Inventory Reconciliation | Stock must be physically counted and compared with any existing records before launch. | The platform must start from the truth. | Must Have | R1 | Inventory Manager (STK-03) | RSK-16, BP-12, SEL-05 | A pre-launch count has been completed, and its differences have been resolved. | UBD-05 | Selected |
| BR-MIG-006 | Opening Stock Establishment | Opening stock quantities must be verified, approved, and recorded as the starting point of the platform's stock records, together with the initial online allocation of each SKU. | All later movements are measured from the opening position. | Must Have | R1 | Inventory Manager (STK-03) | RSK-16, BP-12, DEC-22, SEL-05, SEL-04 | Each SKU's opening online quantity is recorded as a traceable movement, verified against the count, and approved by the responsible person. | UBD-05, UBD-61, BR-INV-014 | Selected |
| BR-MIG-007 | Business Process Transition | The business must define how its current ways of working change when the platform is introduced. | An existing business has established habits; the platform only works if the processes around it do. | Must Have | R1 | Business Owner (STK-01) | DEC-01, RSK-12 | Each process in Section 15 has a named responsible role and an agreed way of working before launch. | UBD-27, UBD-02 | Proposed |
| BR-MIG-008 | Staff Onboarding | Staff must be trained for their role before they use the platform in live operation. | Untrained staff make errors with stock, orders, and money. | Must Have | R1 | Administrator (STK-02) | RSK-12, ASM-03 | Each staff member has completed training for their role before launch. | UBD-27, UBD-24 | Proposed |
| BR-MIG-009 | Commercial Launch Readiness | The Business Owner must approve commercial launch, after business acceptance testing and an operational readiness review confirm that the agreed criteria are met. | A launch without controls in place puts customers and the business at risk. | Must Have | R1 | Business Owner (STK-01) | CON-08, CON-20, RSK-09, SC-09, SEL-41, SEL-01 | The Business Owner's approval is on record and follows the acceptance test results and the readiness review. | UBD-28, BR-MIG-012, BR-CUS-014 | Selected |
| BR-MIG-010 | Post-Launch Operational Support | The business must have support arrangements for staff and for problems in the period after launch. | Problems are most likely in the first weeks of trading. | Should Have | R1 | Business Owner (STK-01) | RSK-12, SC-09 | Staff know whom to contact about a problem, and problems raised are tracked to resolution. | — | Proposed |
| BR-MIG-011 | Historical Data Migration | Historical records are brought into the platform only if the business finds that they are required. It must then decide which. | Migration must not be assumed; it carries cost and risk. | Could Have | R1 | Business Owner (STK-01) | ASM-09, OQ-01, RSK-21, SEL-39 | The business has recorded a decision on historical data, and anything migrated has been validated. | UBD-04 | Pending Decision |
| BR-MIG-012 | Business Acceptance Testing | Before launch, the business must test the platform against the business acceptance criteria and record the results. | The Business Owner's launch approval rests on evidence that the platform does what the business needs. | Must Have | R1 | Business Owner (STK-01) | SEL-41, CON-20 | Each launch acceptance criterion has a recorded result. Failures are resolved, or accepted by the Business Owner, before launch. | UBD-28 | Selected |

### 14.19 Requirement Changes in Version 1.1

No requirement was removed, withdrawn, superseded, or renumbered. Version 1.0 had 168 requirements; this version has 180.

**New requirements**

| ID | Requirement | Priority | Release | Basis | Requirement gap resolved |
|---|---|---|---|---|---|
| BR-CAT-011 | Out-of-Stock Product Visibility | Should Have | R1 | SEL-23 | — |
| BR-INV-016 | Controlled Allocation Transfers | Must Have | R1 | SEL-04 | — |
| BR-INV-017 | Stock Deduction at Handover | Must Have | R1 | SEL-09 | — |
| BR-CUS-014 | Published Customer Policies | Must Have | R1 | SEL-40 | RG-02 |
| BR-CUS-015 | Accessibility Target | Must Have | R1 | SEL-36 | RG-01 |
| BR-CUS-016 | Mobile-First Responsive Storefront | Must Have | R1 | SEL-35 | RG-08 |
| BR-SAL-013 | Persistent Shopping Cart | Should Have | R1 | SEL-37 | RG-03 |
| BR-ORD-011 | Customer Cancellation Requests | Should Have | R1 | SEL-25 | — |
| BR-FUL-015 | Fulfillment Estimates | Should Have | R1 | SEL-20 | RG-06 |
| BR-ADM-011 | Responsive Administration Dashboard | Should Have | R1 | SEL-35 | RG-08 |
| BR-NOT-009 | In-App Notifications | Should Have | R1 | SEL-32 | — |
| BR-MIG-012 | Business Acceptance Testing | Must Have | R1 | SEL-41 | — |

The priorities of the new requirements are proposed by the analysis. The selections establish that each capability is in Release 1; they do not set its priority.

**Modified requirements**

| ID | Requirement | What changed | Basis |
|---|---|---|---|
| BR-CAT-002 | Multiple Product Categories | Categories are configurable; the exact categories are decided later. | SEL-21 |
| BR-CAT-004 | Unique Product Identification | Wording aligned with the selected SKU strategy. | SEL-06 |
| BR-CAT-008 | Bilingual Product Information | Names who maintains bilingual content. | SEL-24 |
| BR-INV-002 | Accurate Stock Quantities | Refers to the online allocation. No longer waits on UBD-01. | SEL-04 |
| BR-INV-004 | Inventory Reservations | States when a reservation ends. The period for unpaid online orders is selected conditionally (UBD-15). | SEL-07, SEL-08 |
| BR-INV-005 | Prevention of Overselling | No longer waits on UBD-01. | — |
| BR-INV-008 | Inventory Adjustments | Linked to the separation of approval and execution. | SEL-10 |
| BR-INV-010 | Returned Inventory | Inspection and classification are stated. | SEL-28 |
| BR-INV-012 | Inventory Reconciliation | Reconciliation is of the online allocation. No longer waits on UBD-01. | SEL-04 |
| BR-INV-014 | Separate Online Stock Allocation | Renamed from "Physical Retail Stock Alignment". Restated for the selected approach. Pending Decision to Selected. Proposed owner moved from the Business Owner to the Inventory Manager. | SEL-04 |
| BR-CUS-001 | Registered Customer Accounts | Registration method and account recovery are stated. | SEL-30 |
| BR-CUS-008 | Secure Guest Order Lookup | Verification policy selected. Pending Decision to Selected. The mechanism is a design decision. | SEL-29 |
| BR-CUS-009 | Customer Support | Support channels selected. | SEL-31 |
| BR-CUS-012 | Product Ratings and Reviews | Eligibility selected. Proposed to Selected. The release remains provisional. | SEL-22 |
| BR-SAL-008 | Transparent Order Totals | Delivery pricing and tax remain undecided. An undecided charge is not presented as free. | SEL-13, SEL-38 |
| BR-PAY-001 | Online Payment | Requirement unchanged. The detailed payment policies it depends on are deferred. | SEL-42 |
| BR-ORD-005 | Order Cancellation | Limited to orders not yet dispatched or collected. | SEL-25 |
| BR-PAY-008 | Refund Management | No longer combines raising, approving, and recording in one step. Approval and execution are separate requirements. | SEL-10 |
| BR-PAY-009 | Failed Payment Handling | Refers to the selected, conditional reservation period. | SEL-08 |
| BR-FUL-001 | Home Delivery | Delivery model and initial coverage selected. | SEL-11, SEL-12 |
| BR-FUL-005 | Delivery Assignment | Manual assignment selected. Proposed to Selected. | SEL-11, SEL-14 |
| BR-FUL-007 | Delivery Confirmation | Names who confirms delivery. | SEL-15 |
| BR-FUL-010 | Customer Pickup Verification | Verification method selected. Pending Decision to Selected. | SEL-16 |
| BR-FUL-012 | Failed Delivery Handling | Procedure selected. Pending Decision to Selected. Financial consequences remain deferred. | SEL-19 |
| BR-FUL-013 | Uncollected Pickup Order Handling | No holding period. Pending Decision to Selected. | SEL-17, SEL-18 |
| BR-RET-001 | Return Request Management | Release 2 to Release 1. Proposed to Selected. | SEL-26 |
| BR-RET-002 | Return Eligibility Assessment | Separated from refund approval. Still waits on the eligibility policy (UBD-20). | SEL-26, SEL-27 |
| BR-RET-003 | Refund Approval | Approval is separated from execution. Proposed owner moved from the Accountant, who executes refunds, to the Business Owner (BA-003 OWN-03). | SEL-10 |
| BR-SEC-008 | Prevention of Unauthorized Refunds | Proposed owner moved from the Accountant to the Business Owner, so that the role that executes refunds does not also own the control over them (BA-003 OWN-01). Text unchanged. | SEL-10 |
| BR-SEC-009 | Prevention of Unauthorized Inventory Adjustments | Proposed owner moved from the Inventory Manager to the Business Owner, so that the role that adjusts stock does not also own the control over adjustments (BA-003 OWN-02). Text unchanged. | SEL-10 |
| BR-RET-004 | Refund Processing | Execution is separated from approval. Refund mechanisms remain deferred. | SEL-10 |
| BR-RET-005 | Product Condition Assessment | Release 2 to Release 1. Proposed to Selected. | SEL-26, SEL-28 |
| BR-RET-006 | Inventory Adjustment for Returns | Source added. | SEL-28 |
| BR-RET-007 | Return and Refund History | Return tracking selected for Release 1. Proposed to Selected. | SEL-26 |
| BR-LOC-003 | Language Selection | Default language selected. | SEL-33 |
| BR-LOC-004 | Bilingual Customer-Facing Content | Clarifies that the business provides both language versions. | SEL-24 |
| BR-LOC-009 | Administration Dashboard Language | Language selected. Pending Decision to Selected. | SEL-34 |
| BR-SEC-002 | Separation of Business Responsibilities | Restated from a qualified aim to the selected policy. Proposed to Selected. | SEL-10, SEL-02 |
| BR-NOT-005 | Ready-for-Pickup Notification Delivery | Includes the pickup code. | SEL-16 |
| BR-MIG-001 | Existing Product Data Assessment | Verified product catalog selected. Proposed to Selected. | SEL-03, SEL-39 |
| BR-MIG-002 | Existing Inventory Data Assessment | Reflects paper or manual records. | SEL-03, SEL-05 |
| BR-MIG-004 | Data Quality Validation | Verification of loaded data selected. Proposed to Selected. | SEL-39 |
| BR-MIG-005 | Initial Inventory Reconciliation | Physical count selected. Proposed to Selected. | SEL-05 |
| BR-MIG-006 | Opening Stock Establishment | Includes the initial online allocation. Proposed to Selected. | SEL-05, SEL-04 |
| BR-MIG-009 | Commercial Launch Readiness | Launch approval selected. Proposed to Selected. | SEL-41, SEL-01 |
| BR-MIG-011 | Historical Data Migration | Historical data only if required. | SEL-39 |

**Status before and after**

| Status | Version 1.0 | Version 1.1 |
|---|---|---|
| Confirmed | 97 | 97 |
| Selected | 0 | 29 |
| Proposed | 60 | 49 |
| Pending Decision | 11 | 5 |
| **Total** | **168** | **180** |

---

## 15. Business Process Requirements

> **Status: Proposed, except where a step follows a checkpoint selection.** These processes describe how the business is expected to operate with the platform. They elaborate the BA-001 workflows WF-01 to WF-06 at business level. Steps that follow a selection cite it and are Selected, pending formal approval. Timings, approval levels, and exception rules are open wherever a `UBD-` is cited. Business rules are in BA-005.

| ID | Process | Elaborates | Main requirements | Open decisions |
|---|---|---|---|---|
| BPR-01 | Registered customer purchasing | WF-01 | BR-SAL-001, BR-SAL-004, BR-SAL-013, BR-CUS-001, BR-FUL-015 | UBD-14 |
| BPR-02 | Guest customer purchasing | WF-01 | BR-SAL-003, BR-CUS-002, BR-CUS-008 | UBD-14 |
| BPR-03 | Online payment ordering | WF-01 | BR-PAY-001, BR-PAY-004, BR-PAY-007 | UBD-11, UBD-10 |
| BPR-04 | Cash-on-delivery ordering | WF-01, WF-02 | BR-PAY-002, BR-PAY-012 | UBD-19 |
| BPR-05 | Pay-at-pickup ordering | WF-01, WF-03 | BR-PAY-003, BR-PAY-012 | UBD-11 |
| BPR-06 | Home delivery | WF-02 | BR-FUL-001, BR-FUL-003 to BR-FUL-007, BR-FUL-012, BR-INV-017 | UBD-12, UBD-13, UBD-19 |
| BPR-07 | Store pickup | WF-03 | BR-FUL-002, BR-FUL-008 to BR-FUL-011, BR-FUL-013, BR-INV-017 | UBD-32, UBD-33 |
| BPR-08 | Order cancellation | WF-06 | BR-ORD-005, BR-ORD-011, BR-NOT-006 | UBD-21 |
| BPR-09 | Payment failure | WF-01 | BR-PAY-009, BR-INV-004 | UBD-15, UBD-57 |
| BPR-10 | Refund processing | WF-05, WF-06 | BR-PAY-008, BR-RET-003, BR-RET-004, BR-RET-008, BR-SEC-002 | UBD-21, UBD-44 |
| BPR-11 | Goods receiving | WF-04 | BR-INV-007, BR-SUP-002, BR-SUP-003 | — |
| BPR-12 | Inventory adjustment | — | BR-INV-008, BR-INV-009, BR-SEC-009, BR-SEC-002 | UBD-27, UBD-45 |
| BPR-13 | Inventory reconciliation | — | BR-INV-012, BR-INV-014 | UBD-61 |
| BPR-14 | Customer support | — | BR-CUS-009, BR-ADM-007 | — |
| BPR-15 | Existing business transition | — | BR-MIG-001 to BR-MIG-010, BR-MIG-012 | UBD-03 to UBD-06, UBD-28, UBD-61 |
| BPR-16 | Allocation transfer | — | BR-INV-016, BR-INV-014, BR-INV-006 | UBD-61 |
| BPR-17 | Return management | WF-05 | BR-RET-001, BR-RET-002, BR-RET-005 to BR-RET-007, BR-INV-010 | UBD-20 |

### 15.1 BPR-01 and BPR-02 — Registered and Guest Purchasing

Both kinds of customer follow the same path. They differ only in where the customer's details come from and in how the customer follows the order afterwards.

```mermaid
flowchart LR
    A[Browse and select products] --> B[Shopping cart]
    B -->|Cart kept if the<br/>session is interrupted| C{Signed in?}
    C -->|Yes| D[Registered checkout<br/>saved details available]
    C -->|No| E[Guest checkout<br/>contact details given]
    D --> F[Choose delivery or pickup]
    E --> F
    F --> G[Choose payment method]
    G --> H[Price and stock checked again<br/>estimate shown]
    H --> I[Order confirmed<br/>stock reserved]
    I --> J[Confirmation sent]
```

After the order, a registered customer sees it in their order history. A guest follows it through the secure order lookup, giving the order reference and proving control of the contact detail used for the order (SEL-29). A cart that is kept reserves no stock and fixes no price (SEL-37).

### 15.2 BPR-03, BPR-04 and BPR-05 — Ordering by Payment Method

```mermaid
flowchart TB
    A[Order placed] --> B{Payment method}
    B -->|Online payment| C[Customer pays online]
    C --> D{Payment verified?}
    D -->|Yes| E[Order proceeds to fulfillment as paid]
    D -->|No| F[Payment failure process<br/>BPR-09]
    B -->|Cash on delivery<br/>delivery orders only| G[Order proceeds unpaid]
    G --> H[Cash collected at delivery]
    H --> I[Collection recorded and handed over]
    B -->|Pay at pickup<br/>pickup orders only| J[Order prepared unpaid]
    J --> K[Payment taken at pickup]
    K --> L[Payment recorded]
    E --> M[Payment reconciled against the order]
    I --> M
    L --> M
```

| Fulfillment method | Payment methods offered | Source |
|---|---|---|
| Home delivery | Online payment; cash on delivery | DEC-12 |
| In-store pickup | Online payment; pay at pickup | DEC-13 |

### 15.3 BPR-06 — Home Delivery

```mermaid
flowchart LR
    A[Order validated] --> B[Items picked]
    B --> C[Packed]
    C --> D[Assigned manually by<br/>authorized staff]
    D --> E[Dispatched<br/>stock deducted once]
    E --> F{Delivered?}
    F -->|Yes| G[Delivery confirmed by authorized staff<br/>cash recorded where due]
    G --> H[Order completed]
    F -->|No| I[Failed delivery recorded]
    I --> J{Staff review}
    J -->|Reschedule| E2[Redelivered<br/>no second deduction]
    E2 --> F
    J -->|Cancel where eligible| K[Goods returned and inspected<br/>before stock is restored]
```

**Version 1.1.** The order is assigned to the business's own delivery staff or a third-party provider (SEL-11, SEL-14). Home delivery is offered within the served area, which is Phnom Penh at launch (SEL-12). Stock is deducted at dispatch (SEL-09). A failed delivery does not restore stock by itself (SEL-19). The financial consequences of a failed or refused delivery are deferred (UBD-19).

### 15.4 BPR-07 — Store Pickup

```mermaid
flowchart LR
    A[Order validated] --> B[Items picked and set aside]
    B --> C[Marked ready for pickup]
    C --> D[Customer notified<br/>pickup code issued]
    D --> E{Customer comes<br/>to collect?}
    E -->|Yes| F[Pickup code verified<br/>by staff]
    F --> G[Payment taken where due]
    G --> H[Collection confirmed<br/>stock deducted once]
    H --> I[Order completed]
    E -->|Not yet| J[Customer reminded]
    J --> K[Authorized staff review<br/>and decide]
    K -->|Keep waiting| E
    K -->|Authorized cancellation| L[Reservation released]
```

**Version 1.1.** Each pickup order has a unique pickup code, verified by staff at handover and unusable afterwards (SEL-16). The code is for collection only and gives no access to the customer's private information. There is no fixed collection deadline and no automatic cancellation (SEL-17, SEL-18). Stock is deducted at confirmed collection (SEL-09). Payment-specific prerequisites follow the deferred payment policies.

### 15.5 BPR-08 — Order Cancellation

```mermaid
flowchart LR
    A[Cancellation requested<br/>or required] --> B{Staff review: not yet<br/>dispatched or collected?}
    B -->|Yes| C[Authorized staff approve<br/>and record the reason]
    C --> C2[Cancellation executed<br/>status checked again]
    C2 --> D[Reserved stock released]
    D --> E{Was payment received?}
    E -->|Yes| F[Refund process<br/>BPR-10]
    E -->|No| G[Customer notified]
    F --> G
    B -->|No| H[Customer informed<br/>failed delivery or return<br/>process applies]
```

**Version 1.1.** A customer may ask to cancel before dispatch or pickup collection, and staff review every request (SEL-25). A request does not cancel the order. Because the order may have moved on between the request and its execution, its status is checked again when the cancellation is carried out, so that an order is never both cancelled and handed over.

### 15.6 BPR-09 — Payment Failure

```mermaid
flowchart LR
    A[Online payment attempted] --> B{Verified?}
    B -->|Yes| G[Order proceeds as paid]
    B -->|No| C[Customer told the payment<br/>did not succeed]
    C --> D{Paid within the<br/>reservation period?}
    D -->|Yes| G
    D -->|No| E[Order expires or is cancelled]
    E --> F[Reserved stock released]
```

**Version 1.1.** The reservation period for an unpaid online order is 15 minutes, subject to payment provider compatibility (SEL-08). It is not applied automatically to an accepted cash-on-delivery or pay-at-pickup order. What happens to a payment confirmed after the order has expired is deferred (UBD-57); it must never create an oversold order.

### 15.7 BPR-10 — Refund Processing

```mermaid
flowchart LR
    A[Refund requested] --> B[Checked against the<br/>original payment]
    B --> C{Approved by an authorized person<br/>who did not request it?}
    C -->|Yes| D[Refund executed by a<br/>different authorized person]
    D --> E[Refund recorded against<br/>the order and payment]
    E --> F[Customer notified]
    F --> G[Included in reconciliation]
    C -->|No| H[Reason recorded<br/>customer informed]
```

**Version 1.1.** Refund request, approval, and execution are separate steps. The approver is not the executor, and nobody approves their own request (SEL-10). Where staffing prevents this, the oversight arrangement approved by the Business Owner applies. Refund method, currency, timing, and calculation are deferred (UBD-21).

### 15.8 BPR-11 — Goods Receiving

In Release 1, goods are received without a purchase order in the platform (BR-SUP-002).

```mermaid
flowchart LR
    A[Goods arrive] --> B[Source recorded]
    B --> C[Quantity counted]
    C --> D[Condition checked]
    D --> E{Accepted?}
    E -->|Yes| F[Stock increased<br/>movement recorded]
    E -->|Damaged or<br/>not accepted| G[Recorded separately<br/>not available for sale]
```

### 15.9 BPR-12 — Inventory Adjustment

```mermaid
flowchart LR
    A[Difference, loss, or<br/>damage identified] --> B[Reason stated]
    B --> C{Approved under the<br/>business's arrangement?}
    C -->|Yes| D[Quantity adjusted by<br/>an authorized person]
    D --> E[Movement and audit<br/>record kept]
    C -->|No| F[Adjustment refused]
```

### 15.10 BPR-13 — Inventory Reconciliation

```mermaid
flowchart LR
    A[Physical count] --> B[Compared with<br/>recorded stock]
    B --> C[Differences listed]
    C --> D[Differences reviewed<br/>and approved]
    D --> E[Adjustments recorded]
    E --> F[Result reported]
```

Reconciliation compares the recorded online allocation with a count of the goods held for online sale. How often it is done has not been decided. It is the check that shows whether goods have moved between the store's stock and the online allocation without a recorded transfer (RSK-23).

### 15.11 BPR-14 — Customer Support

```mermaid
flowchart LR
    A[Customer contacts<br/>the business] --> B[Customer and order identified]
    B --> C{Resolved directly?}
    C -->|Yes| D[Outcome recorded]
    C -->|No| E[Passed to responsible staff]
    E --> F[Action taken, such as<br/>cancellation or refund]
    F --> D
    D --> G[Customer informed]
```

### 15.12 BPR-15 — Existing Business Transition

```mermaid
flowchart LR
    A[Discover current<br/>operations] --> B[Assess existing data]
    B --> C[Decide what to<br/>bring across]
    C --> D[Prepare and validate<br/>product data]
    D --> E[Count stock, verify, and set<br/>the opening online allocation]
    E --> F[Train staff and<br/>assign roles]
    F --> F2[Publish customer policies]
    F2 --> F3[Business acceptance testing]
    F3 --> G[Operational readiness review]
    G --> G2[Business Owner approves launch]
    G2 --> H[Commercial launch]
    H --> I[Post-launch support]
```

### 15.13 BPR-16 — Allocation Transfer

*Added in Version 1.1 (SEL-04).*

```mermaid
flowchart LR
    A[Need to move stock between the<br/>store's stock and the online allocation] --> B[Quantity and reason stated]
    B --> C{Authorized?}
    C -->|No| R[Transfer refused]
    C -->|Yes| D{Out of the online allocation:<br/>is the quantity unreserved?}
    D -->|No| R
    D -->|Yes| E[Goods moved and<br/>online allocation updated]
    E --> F[Stock movement and<br/>audit record kept]
```

A transfer into the online allocation increases sellable online stock. A transfer out decreases it and cannot take units that are reserved. Who may request and approve a transfer is not decided (UBD-61). No transfer quantity is assumed.

### 15.14 BPR-17 — Return Management

*Added in Version 1.1 (SEL-26, SEL-28).*

```mermaid
flowchart LR
    A[Return request recorded] --> B{Assessed against<br/>the return policy}
    B -->|Rejected| R[Reason recorded<br/>customer informed]
    B -->|Approved| C[Goods received<br/>held apart from sellable stock]
    C --> D[Inspected<br/>condition recorded]
    D --> E{Classified}
    E -->|Sellable| F[Restored to sellable<br/>online stock]
    E -->|Not sellable| G[Recorded as damaged]
    D --> H[Refund request where one is due<br/>BPR-10]
```

Each return is tracked from request to outcome. Approving a return does not approve a refund. The return eligibility period and conditions are undecided (UBD-20), and no return window is assumed.

---

## 16. Business Data Requirements

This section lists the information the business needs to hold, in business terms. It is **not** a data model, and it does not define structures, fields, or relationships. Those belong to later design work.

| ID | Data subject | What the business needs to know | Sensitivity | Requirements |
|---|---|---|---|---|
| BDS-01 | Product | What is sold, in Khmer and English, with images and publication state. | Public once published | BR-CAT-001, BR-CAT-006 to BR-CAT-008 |
| BDS-02 | Category | How products are grouped for customers. | Public | BR-CAT-002 |
| BDS-03 | Variant and SKU | Each separately sellable item and its unique identifier. | Internal | BR-CAT-003, BR-CAT-004 |
| BDS-04 | Price | The USD price of each sellable item, and its history. | Public; history internal | BR-CUR-001, BR-SEC-007 |
| BDS-05 | Exchange rate | The rate in force, when it applied, and who set it. | Internal | BR-CUR-003, BR-CUR-006 |
| BDS-06 | Stock quantity | For each SKU in the online allocation: sellable, reserved, available, damaged, and awaiting inspection. | Internal | BR-INV-002, BR-INV-003, BR-INV-009, BR-INV-010, BR-INV-014 |
| BDS-07 | Stock movement | Every change to stock: what, how much, why, when, who. | Internal | BR-INV-006, BR-INV-013 |
| BDS-08 | Goods receipt | What was received, from where, when, and its verified quantity and condition. | Internal | BR-INV-007, BR-SUP-003 |
| BDS-09 | Supplier | Who supplies the business. | Commercially sensitive | BR-SUP-001 |
| BDS-10 | Registered customer | Identity and contact details of customers with an account. | Personal | BR-CUS-001, BR-CUS-005 |
| BDS-11 | Guest contact | Contact details a guest gives for one order. | Personal | BR-CUS-002, BR-CUS-003 |
| BDS-12 | Address | Where an order is to be delivered. | Personal | BR-CUS-006, BR-LOC-007 |
| BDS-13 | Order | What was ordered, by whom, at what price, in which currency and at which rate, and its current states. | Personal and financial | BR-ORD-001 to BR-ORD-007 |
| BDS-14 | Payment | Each payment attempt and result: amount, currency, method, time, origin. | Financial | BR-PAY-005, BR-PAY-011 |
| BDS-15 | Refund | Each refund: amount, currency, reason, requester, approver, executor, method, time. | Financial | BR-PAY-008, BR-RET-003, BR-RET-004, BR-RET-007 |
| BDS-16 | Delivery | Who is delivering an order, its progress, and its confirmation. | Personal | BR-FUL-005 to BR-FUL-007 |
| BDS-17 | Pickup | Readiness, pickup code verification, reminders sent, and collection of a pickup order. | Personal | BR-FUL-008 to BR-FUL-011, BR-FUL-013 |
| BDS-18 | Notification | What the customer was told, when, and in which language. | Personal | BR-NOT |
| BDS-19 | Support enquiry | What the customer asked and how it was resolved. | Personal | BR-CUS-009 |
| BDS-20 | Staff account and role | Who works on the platform and what they may do. | Personal; security-sensitive | BR-ADM-008, BR-SEC-001 |
| BDS-21 | Audit record | Who did what and when. | Security-sensitive | BR-SEC-006 |
| BDS-22 | Business settings and policies | The operating values, fulfillment estimates, contact channels, and published policies the platform relies on. | Internal; policies public | BR-ADM-009, BR-CUS-014, BR-FUL-015 |
| BDS-23 | Allocation transfer | Each movement between the store's stock and the online allocation: what, how much, which direction, why, when, who. *(Added in Version 1.1.)* | Internal | BR-INV-016 |
| BDS-24 | Return | Each return request, its assessment, the inspection result, the classification, and its outcome. *(Added in Version 1.1.)* | Personal | BR-RET-001, BR-RET-002, BR-RET-005 |

**Data principles carried from BA-001.** Past orders keep the values that applied at the time (BP-06). Every amount carries its currency (BP-11). Every stock change is traceable (BP-12). Important administrative actions are auditable (BP-16).

**Open data matters.** How long each kind of record must be kept, and what customers must be told about the use of their information, depend on legal obligations that have not been identified (UBD-29).

---

## 17. Business Reporting Requirements

The reporting requirements are defined in category BR-RPT in [Section 14](#14-business-requirements). This section explains their intent.

| Business question | Who asks | Requirement | Release |
|---|---|---|---|
| What have we sold? | Business Owner | BR-RPT-001 | R1 |
| How many orders do we have, and where are they held up? | Order Manager | BR-RPT-002 | R1 |
| What money have we received, by method and currency? | Accountant | BR-RPT-003 | R1 |
| What stock do we hold, and what can we still sell? | Inventory Manager | BR-RPT-004 | R1 |
| Why did our stock change? | Inventory Manager | BR-RPT-005 | R1 |
| What have we refunded, and why? | Accountant | BR-RPT-006 | R1 |
| Are deliveries and pickups succeeding? | Order Manager | BR-RPT-007 | R1 |
| How is the online business doing overall? | Business Owner | BR-RPT-008 | R1 |
| Do our payment records agree with our orders? | Accountant | BR-RPT-009 | R1 |
| What are the longer-term trends? | Business Owner | BR-RPT-010 | R2 |

Reports must state the currency of every amount (BR-CUR-007). In which currency totals are reported, and whether KHR amounts are consolidated into USD, has not been decided and depends on UBD-10 and UBD-22.

The reports the business relies on today are not known (DISC-14). The essential reports should be confirmed against them.

No report layouts, measures, or targets are defined in this document.

---

## 18. Localization Requirements

The localization requirements are defined in category BR-LOC in [Section 14](#14-business-requirements).

| Aspect | Position | Label |
|---|---|---|
| Storefront languages | Khmer and English | Confirmed (DEC-06) |
| Customer chooses and changes language | Required | Confirmed (CAP-S-19) |
| Product information in both languages | Required | Confirmed (DEC-06); availability of content is an assumption (ASM-12) |
| Customer notifications in the chosen language | Required | Confirmed (DEC-06, DEC-24) |
| Currencies presented | USD and KHR | Confirmed (DEC-07) |
| Phone numbers and addresses in Cambodian forms | Required | Proposed |
| Default language for a first-time visitor | Khmer, with English switching | Selected (SEL-33) |
| Administration Dashboard language | English initially; localization-ready | Selected (SEL-34) |
| Device support | Mobile-first storefront; responsive Administration Dashboard | Selected (SEL-35) |
| Accessibility | WCAG 2.2 AA as the design and testing target | Selected (SEL-36). A target, not a statement of compliance. |
| Translation | Provided by the business. Automatic translation is not assumed. | Selected (SEL-24) |
| Format and rounding of KHR amounts | Not decided | TBD (UBD-09) |

Bilingual content is a business task as much as a platform one. An authorized catalog administrator maintains product information in Khmer and English (SEL-24, DEP-05). Policies and message wording must also exist in both languages. The accessibility target covers navigation, forms, validation messages, keyboard use, and use with a screen reader (BR-CUS-015); it is to be tested, and no compliance is claimed.

---

## 19. Financial and Payment Requirements

The financial requirements are defined in categories BR-PAY and BR-CUR in [Section 14](#14-business-requirements).

### 19.1 Payment Methods

| | Online payment | Cash on delivery | Pay at pickup |
|---|---|---|---|
| **Home delivery** | Yes (DEC-12) | Yes (DEC-12) | Not applicable |
| **In-store pickup** | Yes (DEC-13) | Not applicable | Yes (DEC-13) |
| When the business is paid | Before fulfillment, once verified | At handover of the goods | At collection, before handover |
| Main control | Verification (BR-PAY-004) | Recording and handover of cash (BR-PAY-012) | Payment recorded before goods released (BR-PAY-003) |

### 19.2 Currency

| Matter | Position | Label |
|---|---|---|
| Base pricing currency | USD | Confirmed (DEC-08) |
| KHR prices | Converted from USD | Confirmed (DEC-09) |
| Exchange rate is controlled and its history kept | Required | Proposed (BR-CUR-003) |
| Rate applied is kept with each transaction | Required | Proposed (BR-CUR-006) |
| Exchange rate source | Not decided | TBD (UBD-07) |
| Exchange rate update frequency | Not decided | TBD (UBD-08) |
| Rounding policy | Not decided | TBD (UBD-09) |
| Settlement currency | Not decided | TBD (UBD-10) |
| Payment gateway currency support | Not decided | TBD (UBD-10, UBD-11) |
| Currency of refunds | Not decided | TBD (UBD-21) |

None of the undecided policies has been assumed. All of them were postponed at the project owner's request (SEL-42) and are recorded as Deferred in [Section 31](#31-consolidated-business-decision-register). The confirmed payment methods and the confirmed currency context are unchanged.

### 19.3 Financial Integrity

The following hold for every financial record: exact calculation (BR-CUR-008); an explicit currency (BR-CUR-007); a link to its order (BR-PAY-011); an identified origin (BR-PAY-011); and inclusion in reconciliation (BR-PAY-010). Refunds additionally need approval (BR-RET-003) and cannot exceed the amount paid (BR-RET-008).

Tax and invoice treatment are deferred until business and regulatory requirements are verified (SEL-38, UBD-22, UBD-23). They affect prices, order totals, and the records the Accountant needs.

These integrity requirements do not depend on which payment provider is chosen: authoritative payment verification, prevention of duplicate payments, an explicit currency on every amount, preservation of past transactions, refunds limited to the amount paid, traceability, and separate order and payment states. Commercial launch remains blocked until the payment, financial, and regulatory policies that apply to it are resolved (CON-21).

---

## 20. Business Security and Governance Requirements

The security and governance requirements are defined in category BR-SEC in [Section 14](#14-business-requirements). They express the business's need for control, not technical security measures, which belong to later design.

| Governance need | Requirements | Approved for Release 1 by |
|---|---|---|
| Staff do only what their role allows | BR-SEC-001, BR-SEC-005, BR-ADM-008 | DEC-20 |
| Sensitive actions are recorded | BR-SEC-006, BR-SEC-007 | DEC-21 |
| Refunds are controlled | BR-SEC-008, BR-RET-003, BR-RET-008 | DEC-19 |
| Stock adjustments are controlled | BR-SEC-009, BR-INV-008, BR-INV-013 | DEC-22 |
| Customer information is protected | BR-SEC-003, BR-SEC-010, BR-CUS-005 | BP-15, CON-09 |
| Financial information is protected | BR-SEC-004 | BP-15 |
| Approval and execution of sensitive operations are separate | BR-SEC-002, BR-RET-003, BR-RET-004, BR-INV-008 | Selected (SEL-10) |

**Roles are not defined here.** One employee may hold several roles (SEL-02). Which staff hold which role is not decided (UBD-27).

**Sensitive operations (SEL-10).** Approval and execution are separate, with oversight by the Business Owner. The separation applies to people: holding two roles does not let a person approve their own request. Where there are too few staff to separate a step, the Business Owner's oversight is the control, under an arrangement the Business Owner approves. No monetary approval threshold is set. The operations evaluated are listed below. Only refund approval and execution were named explicitly in the consolidation; the others are proposed.

| Operation | Approval and execution separate? | Position |
|---|---|---|
| Refund | Yes: request, approval, and execution are distinct (BR-RET-003, BR-RET-004) | Selected (SEL-10) |
| Inventory adjustment | Proposed: the adjustment is approved by a person other than the one who records it (BR-INV-008) | Proposed (UBD-45) |
| Allocation transfer | Proposed: recorded by an authorized person; whether a second person approves is open (BR-INV-016) | Proposed (UBD-61) |
| Granting privileged staff access | Proposed: approved by the Business Owner (BR-ADM-008) | Proposed (UBD-27) |
| Changing sensitive business settings, including the exchange rate | Proposed: recorded and reviewable (BR-SEC-007, BR-CUR-003) | Proposed (UBD-27) |
| Financial reconciliation | Proposed: reconciled by someone other than the person who took the payment (BR-PAY-010) | Proposed (UBD-46) |
| Audit review | Proposed: the Business Owner reviews the audit record independently (BR-SEC-006) | Proposed (UBD-27) |

**Legal obligations are not identified.** The obligations that apply to customer information and to business records in Cambodia must be confirmed by qualified advice (UBD-29). This document assumes none.

---

## 21. Operational Requirements

Operational requirements describe what the business needs in order to run the platform day to day. Most are already stated as business requirements; they are gathered here by activity.

| Daily activity | What the business needs | Requirements | Open |
|---|---|---|---|
| Keeping the catalog current | Staff maintain products, prices, and publication without technical help. | BR-ADM-002, BR-CAT-007 | UBD-41 |
| Keeping the exchange rate current | Authorized staff update the rate under control. | BR-CUR-003 | UBD-07, UBD-08 |
| Processing orders | Staff see what needs doing and progress each order. | BR-ADM-004, BR-ORD-003, BR-ORD-010 | — |
| Preparing and dispatching deliveries | Staff pick, pack, assign manually, dispatch, and confirm delivery. | BR-FUL-003 to BR-FUL-007, BR-INV-017 | UBD-12 |
| Handing over pickup orders | Store staff prepare, verify the pickup code, take payment, and confirm. Staff review orders that are not collected. | BR-FUL-008 to BR-FUL-011, BR-FUL-013 | UBD-33 |
| Receiving stock | Staff record and verify incoming goods. | BR-INV-007, BR-SUP-002 | — |
| Keeping stock accurate | Staff adjust, count, and reconcile the online allocation, and record transfers between the store's stock and the online allocation. | BR-INV-008, BR-INV-012, BR-INV-014, BR-INV-016 | UBD-61 |
| Handling money | Offline payments are recorded and handed over; all payments are reconciled. | BR-PAY-010, BR-PAY-012 | UBD-19 |
| Helping customers | Support staff answer enquiries from the contact form and the published channels, find orders, and record outcomes. | BR-CUS-009 | — |
| Handling cancellations and returns | Staff review cancellation requests, assess return requests, and inspect and classify returned goods. | BR-ORD-011, BR-RET-001, BR-RET-002, BR-RET-005 | UBD-20 |
| Overseeing the business | Managers see current activity and exceptions. | BR-ADM-010, BR-NOT-008 | — |

**Operational matters not yet defined.** The following are needed to operate but cannot be stated yet. No values have been invented.

| Matter | Depends on |
|---|---|
| Operating hours for order processing, pickup, and support | UBD-33 |
| The estimated delivery and pickup readiness times shown to customers | UBD-63, UBD-12 |
| How many orders the operation must handle | UBD-34 |
| When the platform must be available, and what the business does if it is not | UBD-33, UBD-34; to be addressed with non-functional requirements |
| Staffing levels | UBD-27, UBD-34, UBD-35 |

---

## 22. Business Transition and Data Migration

The transition requirements are defined in category BR-MIG in [Section 14](#14-business-requirements). The process is BPR-15 in [Section 15.12](#1512-bpr-15--existing-business-transition).

### 22.1 Position on Data Migration

**Selected (SEL-39).** The verified product catalog and the opening stock are brought into the platform. Historical data is brought in only if the business finds that it is required. Existing records are paper or manual (SEL-03), so it is not assumed that all of them must be migrated, or that any can be loaded without being compiled and checked. The table separates what the launch needs from what is optional.

| Data | Needed for launch? | Position |
|---|---|---|
| Product information | Yes | A verified product catalog must exist in the platform before launch (BR-MIG-001, BR-MIG-004). How it is compiled from existing records depends on DISC-01 and UBD-03. |
| Opening stock quantities | Yes | Established by a physical count and a verified initial import, together with the initial online allocation (BR-MIG-005, BR-MIG-006). Existing records inform the count; they do not replace it. |
| Prices in USD | Yes | Must exist before launch. How current prices are held is unknown (DISC-05). |
| Existing customer records | No | Only if the business confirms they exist and may be used (BR-MIG-003). |
| Historical sales and orders | No | Only if the business finds a need (BR-MIG-011). Whether it does is open (UBD-04). |
| Supplier records | No, for launch | Supplier management is proposed for Release 2. |

### 22.2 Transition Stages

| Stage | Outcome | Requirements |
|---|---|---|
| Discovery | Current operations and data are understood. | BR-MIG-001, BR-MIG-002, BR-MIG-003 |
| Decision | The business decides what is brought across, and how much of each product is allocated to online sale. | BR-MIG-011, BR-INV-014 |
| Preparation | Product data is complete, bilingual, and validated. | BR-MIG-004, BR-CAT-004, BR-LOC-004 |
| Opening stock | Stock is counted, reconciled, and approved. | BR-MIG-005, BR-MIG-006 |
| People and process | Roles are assigned, procedures agreed, and staff trained. | BR-MIG-007, BR-MIG-008 |
| Policies | The delivery, cancellation, return, and privacy policies are published. | BR-CUS-014 |
| Acceptance | The business tests the platform against the acceptance criteria. | BR-MIG-012 |
| Readiness | An operational readiness review is held, and the Business Owner approves the launch. | BR-MIG-009 |
| Support | Problems after launch are raised and tracked. | BR-MIG-010 |

Opening stock and the online allocation are set together. Between the count and the launch, goods must not leave the online allocation, or enter it, without a recorded transfer; otherwise the opening position is wrong on the first day.

---

## 23. Business Constraints

The constraints are those of BA-001 Section 20.2. They are restated in brief; BA-001 is authoritative. CON-17 to CON-21 were added in BA-001 Version 1.2 from checkpoint selections.

| ID | Constraint | Label |
|---|---|---|
| CON-01 | Single-vendor; no marketplace. | Confirmed |
| CON-02 | Physical products only. | Confirmed |
| CON-03 | Initial market is Cambodia. | Confirmed |
| CON-04 | USD and KHR are both supported. | Confirmed |
| CON-05 | Delivery: online payment or cash on delivery. Pickup: online payment or payment at pickup. | Confirmed |
| CON-06 | Home delivery and in-store pickup are both supported. | Confirmed |
| CON-07 | Staged SDLC; no phase proceeds without review and approval. | Confirmed |
| CON-08 | Essential operational requirements are not postponed if needed for a safe launch. | Confirmed |
| CON-09 | Compliance with applicable law in Cambodia; specifics not identified. | Confirmed in principle; specifics TBD |
| CON-10 | Budget, timeline, and team size are not defined. | TBD |
| CON-11 | Single inventory location at launch. | Confirmed |
| CON-12 | Storefront in Khmer and English. | Confirmed |
| CON-13 | Prices set in USD; KHR converted from USD. | Confirmed |
| CON-14 | Guest and registered checkout. | Confirmed |
| CON-15 | POS outside the initial scope. | Confirmed |
| CON-16 | Launch includes the capabilities registered as DEC-18 to DEC-25. | Confirmed |
| CON-17 | Online stock is a separate allocation; movement only by recorded, authorized transfer. | Selected (SEL-04) |
| CON-18 | Home delivery covers Phnom Penh at launch. | Selected (SEL-12) |
| CON-19 | Delivery, cancellation, return, and privacy policies are published before launch. | Selected (SEL-40) |
| CON-20 | Launch requires the Business Owner's approval after acceptance testing and a readiness review. | Selected (SEL-41) |
| CON-21 | Launch is blocked until the applicable payment, financial, and regulatory policies are resolved. | Selected (SEL-38, SEL-42) |

---

## 24. Business Assumptions

The assumptions of BA-001 Section 20.1 (ASM-01 to ASM-12, with ASM-08 and ASM-10 superseded) apply to this document. The following additional assumptions were made in preparing it. Those not marked superseded still need validation.

| ID | Assumption | If false |
|---|---|---|
| BRA-01 | "Basic" in the approved Release 1 inclusions means the minimum that lets the business operate safely: staff can perform and record the activity under control, without automation or self-service beyond that. | The Release 1 scope of BR-ORD-005, BR-PAY-008, BR-INV-007, and BR-CUS-009 must be redefined. |
| BRA-02 | **Superseded in Version 1.1.** The original assumption was that return requests in Release 1 are handled through the basic customer support process while the dedicated return process follows in Release 2. Basic return requests, inspection, and tracking are now selected for Release 1 (SEL-26). | — |
| BRA-03 | **Revised in Version 1.1.** Cancellation and refund are performed by authorized staff. Customers may request cancellation before dispatch or pickup collection, and staff review each request (SEL-25). Customers do not cancel an order by themselves. | BR-ORD-011 and BR-ORD-005 must be revised. |
| BRA-04 | Pay at pickup means the customer pays at the store when collecting. Which means of payment the store accepts at that point is for the business to decide. | BR-PAY-003 and BR-PAY-012 must be revised. |
| BRA-05 | The stakeholder roles in BA-001 are sufficient to propose requirement owners, although roles may be merged, split, or added later. | Owners must be reassigned. |
| BRA-06 | Guest customers can be contacted through the details they give at checkout, by whichever channel the business selects. | Guest notifications and order lookup must be reconsidered (UBD-16, UBD-25). |
| BRA-07 | The Business Owner, or a named delegate, will take part in discovery of current operations. | Section 10 cannot be completed and transition planning stalls. |

---

## 25. Business Dependencies

| ID | Dependency | Needed for | Related decision |
|---|---|---|---|
| DEP-01 | Discovery of current operations with the business. | Gap analysis, transition, reporting, roles. | UBD-02 |
| DEP-02 | A decision on the initial online allocation and on who approves allocation transfers. | Stock accuracy from the first day. | UBD-61 |
| DEP-03 | Selection and onboarding of a payment provider. | Online payment, verification, refunds, settlement. | UBD-11, UBD-10 |
| DEP-04 | Selection of the third-party delivery providers, and a decision on delivery pricing. | Home delivery, delivery pricing, cash on delivery. | UBD-12 to UBD-14 |
| DEP-05 | Product content in Khmer and English, with images, supplied and maintained by the business. | Publishing the catalog. | UBD-41 |
| DEP-06 | A physical stock count before launch. | Opening stock. | UBD-05 |
| DEP-07 | Selection of notification channels and providers. | All customer notifications. | UBD-25 |
| DEP-08 | Qualified legal and tax advice for Cambodia. | Tax, invoicing, privacy, consumer terms. | UBD-22, UBD-23, UBD-29 |
| DEP-09 | Approved and published customer policies: delivery, cancellation, return, and privacy. | Launch (CON-19). | UBD-14, UBD-20, UBD-21, UBD-29 |
| DEP-10 | Named staff for each role, available for training. | Access control and operation. | UBD-27 |
| DEP-11 | Formal approval by the Business Owner, who approves what the project owner proposes. | Approval of this and later documents. | UBD-30 |
| DEP-12 | Exchange rate policy. | KHR pricing. | UBD-07 to UBD-09 |

---

## 26. Business Risks

The full risk register is BA-001 Section 21 (RSK-01 to RSK-26). This section assesses the risks that arise from adding an online channel to an existing retail business. Identifiers are those of BA-001.

Likelihood has not been rated, because the information needed is not available. The **Significance** column is a proposed judgement of how the risk bears on a safe launch, for the business to confirm.

### 26.1 Risk Assessment

| Risk | BA-001 ID | How it arises | Consequence | Significance (proposed) | Requirements that respond | Still needed |
|---|---|---|---|---|---|---|
| Inventory discrepancy between the platform and the physical store | RSK-15, RSK-23 | Goods move between the store's stock and the online allocation without a recorded transfer. | Overselling, cancellations, refunds, loss of trust. | **High.** Reduced from launch-critical by the selected separate allocation (SEL-04). | BR-INV-014, BR-INV-016, BR-INV-012, BR-INV-005 | UBD-61 |
| Incorrect opening stock | RSK-16 | Quantities first recorded do not match what is held. | Every later availability figure is wrong. | Launch-critical | BR-MIG-005, BR-MIG-006, BR-INV-002 | UBD-05 |
| Incomplete product information | RSK-17 | Products lack prices, images, or content in one language. | Products cannot be published, or mislead customers. | High | BR-MIG-004, BR-CAT-006 to BR-CAT-008 | UBD-41 |
| Duplicate SKUs | RSK-18 | Existing identifiers are missing, duplicated, or inconsistent. | Stock and sales recorded against the wrong item. | High | BR-CAT-004, BR-MIG-004 | UBD-06 |
| Incorrect currency conversion | RSK-06 | The rate is wrong, out of date, or applied or rounded inconsistently. | Wrong prices, payments, refunds, and reports. | High | BR-CUR-003, BR-CUR-004, BR-CUR-006, BR-CUR-009 | UBD-07 to UBD-09 |
| Payment reconciliation discrepancies | RSK-03, RSK-05 | Payments by three routes in two currencies do not match orders; cash is not fully handed over. | Financial loss and unreliable accounts. | High | BR-PAY-010 to BR-PAY-012, BR-RPT-009 | UBD-10, UBD-19 |
| Failed deliveries | RSK-07, RSK-05 | Customer unreachable or refuses, especially with cash on delivery. | Wasted cost; stock tied up. | Medium | BR-FUL-012, BR-ORD-010 | UBD-19 |
| Uncollected pickup orders | RSK-19, RSK-24 | Customers do not collect, especially where unpaid, and no fixed deadline ends the reservation. | Stock stays reserved and unsold until staff act. | Medium | BR-FUL-013, BR-INV-004 | — |
| Unauthorized administrative actions | RSK-11, RSK-25 | Staff change prices, stock, or refunds without authority, or one person both approves and executes. | Financial loss; loss of control. | High | BR-SEC-001, BR-SEC-002, BR-SEC-005 to BR-SEC-009 | UBD-27, UBD-44, UBD-45 |
| Staff training gaps | RSK-12 | Staff used to current ways of working are not prepared for the platform. | Errors in stock, orders, and money after launch. | High | BR-MIG-007, BR-MIG-008, BR-MIG-010 | UBD-27 |
| Data migration failures | RSK-21 | Existing data, if migrated, is incomplete or wrong. | Wrong products, prices, stock, or customer records at launch. | Medium, if migration is chosen | BR-MIG-001 to BR-MIG-004, BR-MIG-011 | UBD-03, UBD-04 |
| Customer privacy risks | RSK-11, RSK-20 | Personal details are seen by the wrong person, including through guest order lookup. | Harm to customers; legal exposure. | High | BR-CUS-005, BR-CUS-008, BR-SEC-003, BR-SEC-010 | UBD-16, UBD-29 |
| Inadequate return and refund procedures | RSK-22 | The business launches without an approved policy or a consistent way to handle requests. | Disputes; uncontrolled refunds. | High | BR-RET-002 to BR-RET-004, BR-RET-008 | UBD-20, UBD-21 |
| Reservation period incompatible with the payment provider | RSK-26 | The selected 15-minute period is conditional, and no provider is selected. | A payment is confirmed after the reservation expired, or the period must change. | High | BR-INV-004, BR-PAY-009 | UBD-11, UBD-15, UBD-57 |

### 26.2 Stock Shared With the Physical Store

**The situation.** The platform does not include POS (DEC-15). The physical store continues to sell over the counter, and it keeps paper or manual records (SEL-03). If store sales took from the stock that the platform offers online, the platform would accept orders for goods that are no longer there. That would break the principle that inventory must not be oversold (BP-03).

**Selected approach (SEL-04).** The store and the online channel use **separate stock allocations within the single inventory location**. The store sells from its own stock. The platform sells from the online allocation. This is option B of Version 1.0. It introduces no second warehouse and no POS.

**Quantity model.**

| Quantity | Meaning |
|---|---|
| Physical stock | Every unit the business holds at the inventory location. |
| Physical retail allocation | Units set aside for over-the-counter sale. The platform does not sell them, and store sales are recorded outside the platform. |
| Online allocation | Units set aside for sale through the platform. The platform's stock record covers it. |
| Sellable online stock | Online units fit for sale, including those reserved for orders. |
| Reserved online stock | Sellable online units committed to placed orders not yet dispatched or collected. |
| Available online stock | Sellable online stock minus reserved online stock. Calculated, never kept as a separate count. |
| Damaged stock | Online units not fit for sale. |
| Returned stock awaiting inspection | Units that have come back and are not yet inspected and classified. |

Each unit is counted once. An online unit is sellable, damaged, or awaiting inspection. Reserved stock is part of sellable stock.

| Event (illustrative quantities, not targets) | Sellable online | Reserved online | Available online |
|---|---|---|---|
| Starting position | 30 | 5 | 25 |
| The reservation is cancelled instead | 30 | 0 | 30 |
| The five reserved units are dispatched or collected instead | 25 | 0 | 25 |

**What the selected approach requires.**

| Need | Requirement |
|---|---|
| A physical count before launch | BR-MIG-005 |
| A verified opening position and initial online allocation | BR-MIG-006 |
| Controlled transfers between the store's stock and the online allocation, each with a reason | BR-INV-016 |
| A history of every stock movement | BR-INV-006, BR-INV-013 |
| Reconciliation of the online allocation, and recorded discrepancies | BR-INV-012 |
| Authorized adjustments | BR-INV-008, BR-SEC-009 |
| Store sales that do not consume stock reserved for online orders | BR-INV-014 |
| Reservation at order placement | BR-INV-004 |
| Deduction once, at dispatch or confirmed collection | BR-INV-017 |

**What is not decided (UBD-61).** How much of each product is allocated to online sale at opening; who may request and approve a transfer; and how online stock is kept physically identifiable. No quantity or percentage is assumed.

**Decision history.** Version 1.0 set out three options and selected none. They are kept for the record and as possible future directions.

| Option | How it works | Outcome |
|---|---|---|
| A. Controlled manual stock adjustments | Staff record store sales in the platform as stock adjustments, at agreed intervals. | Not selected. |
| B. Separate online inventory | A quantity of each product is set aside for online sale. The store does not sell from it. | **Selected by the project owner (SEL-04).** Pending formal approval. |
| C. Future integration with an existing inventory or POS system | Store sales recorded in another system update the platform automatically. | Not selected. The business has no such system (SEL-03). A possible later expansion. |

**Classification.** Inventory synchronization was a launch-critical unresolved decision in Version 1.0 (UBD-01, BA-001 OQ-14). It is now Selected by the Project Owner, pending formal business approval. The business should still not begin trading on the platform until the separate allocation is operating (BAC-30).

---

## 27. Requirement Prioritization

### 27.1 Method

Requirements are prioritized with the MoSCoW method.

| Priority | Meaning in this document |
|---|---|
| **Must Have** | Essential for safe and successful commercial operation. Without it the business should not trade on the platform, or the release it belongs to fails its purpose. |
| **Should Have** | Important, and expected, but the business could operate for a time without it, usually by a manual workaround. |
| **Could Have** | A valuable enhancement, included only if it does not put higher priorities at risk. |
| **Won't Have** | Explicitly outside the commercial launch. Recorded so that the need is not lost. |

**Priority and release are separate.** Priority says how much the business needs something; release says when it is planned. A Should Have may be in Release 1, and a requirement planned for Release 2 may be a Should Have for that release.

### 27.2 Result

| Priority | Requirements |
|---|---|
| Must Have | 132 |
| Should Have | 38 |
| Could Have | 7 |
| Won't Have | 3 |
| **Total** | **180** |

### 27.3 Reasoning

- **Must Have** covers what is needed to take an order, be paid for it, fulfill it, keep stock and money correct, and control who does what. It includes all eight approved Release 1 inclusions (DEC-18 to DEC-25), because the project owner approved them as essential operational controls.
- **Should Have in Release 1** covers things the business will want from the first day but could cover manually for a short time: for example product search (BR-CAT-009), low-stock monitoring (BR-INV-011), packing and delivery status (BR-FUL-004, BR-FUL-006), status and delivery update notifications (BR-NOT-003, BR-NOT-004), most reports, and order history for registered customers (BR-CUS-004).
- **Separation of approval and execution (BR-SEC-002) is recorded as a Should Have**, as in Version 1.0. It now rests on a selected policy (SEL-10), and raising it to Must Have is recommended in [Section 28.8](#288-scope-and-priority-changes-requiring-approval). The change has not been applied.
- **Should Have in Release 2** covers the supplier and procurement requirements and promotions, which the business has placed after launch. Return request management and return inspection moved to Release 1 in Version 1.1 (SEL-26).
- **Could Have** covers wishlist, ratings and reviews, delivery provider integration, supplier and product links, advanced analytics, and the two migration requirements that apply only if the business confirms the data exists and is wanted.
- **Won't Have** covers three growth features recorded for Release 3.

The proportion of Must Have requirements is high. This reflects that the document describes a commercial launch from nothing, where most of what is listed is needed to trade safely, and that the project owner explicitly added controls to the launch scope. It should still be challenged in review: every Must Have in Release 1 adds to what must be ready before launch.

---

## 28. Release Scope

### 28.1 Requirements by Target Release

| Release | Requirements |
|---|---|
| Release 1 — Commercial Launch | 167 |
| Release 2 — Business Operations | 10 |
| Release 3 — Business Growth | 3 |
| **Total** | **180** |

### 28.2 Requirements by Category and Release

| Category | R1 | R2 | R3 | Total |
|---|---|---|---|---|
| BR-CAT — Product Catalog | 10 | 0 | 1 | 11 |
| BR-INV — Inventory Management | 16 | 0 | 1 | 17 |
| BR-CUS — Customer Management | 13 | 2 | 1 | 16 |
| BR-SAL — Sales and Checkout | 12 | 1 | 0 | 13 |
| BR-ORD — Order Management | 11 | 0 | 0 | 11 |
| BR-PAY — Payment Management | 12 | 0 | 0 | 12 |
| BR-CUR — Currency Management | 9 | 0 | 0 | 9 |
| BR-FUL — Fulfillment | 14 | 1 | 0 | 15 |
| BR-RET — Returns and Refunds | 8 | 0 | 0 | 8 |
| BR-SUP — Suppliers and Procurement | 2 | 5 | 0 | 7 |
| BR-LOC — Localization | 9 | 0 | 0 | 9 |
| BR-ADM — Administration | 11 | 0 | 0 | 11 |
| BR-SEC — Business Security and Governance | 10 | 0 | 0 | 10 |
| BR-NOT — Notifications | 9 | 0 | 0 | 9 |
| BR-RPT — Business Reporting | 9 | 1 | 0 | 10 |
| BR-MIG — Business Transition and Migration | 12 | 0 | 0 | 12 |
| **Total** | **167** | **10** | **3** | **180** |

### 28.3 Priority Within Each Release

| Release | Must Have | Should Have | Could Have | Won't Have | Total |
|---|---|---|---|---|---|
| R1 | 132 | 33 | 2 | 0 | 167 |
| R2 | 0 | 5 | 5 | 0 | 10 |
| R3 | 0 | 0 | 0 | 3 | 3 |
| **Total** | **132** | **38** | **7** | **3** | **180** |

### 28.4 Release 1 — Commercial Launch

Release 1 contains everything needed to trade online safely. The eight inclusions approved in BA-001 Version 1.1 map to requirements as follows. They are unchanged.

| Approved inclusion | BA-001 | Requirements |
|---|---|---|
| Basic order cancellation | DEC-18 | BR-ORD-005, BR-NOT-006 |
| Basic refund management | DEC-19 | BR-PAY-008, BR-RET-003, BR-RET-004, BR-RET-008, BR-SEC-008, BR-NOT-007 |
| Staff roles and permissions | DEC-20 | BR-SEC-001, BR-SEC-005, BR-ADM-008 |
| Administrative audit logs | DEC-21 | BR-SEC-006, BR-SEC-007, BR-INV-013 |
| Inventory movement tracking | DEC-22 | BR-INV-006, BR-RPT-005 |
| Basic goods receiving | DEC-23 | BR-INV-007, BR-SUP-002, BR-SUP-003 |
| Order-related customer notifications | DEC-24 | BR-NOT-001 to BR-NOT-007 |
| Basic customer support processes | DEC-25 | BR-CUS-009, BR-ADM-007 |

The twelve capabilities selected in BA-001 Version 1.2 (Section 17.5) map as follows. They are Selected, pending formal approval.

| Selected inclusion | BA-001 | Requirements |
|---|---|---|
| Separate online inventory allocation | SEL-04 | BR-INV-014 |
| Controlled stock allocation transfers | SEL-04 | BR-INV-016 |
| Verified opening inventory | SEL-05 | BR-MIG-005, BR-MIG-006 |
| Basic return requests | SEL-26 | BR-RET-001, BR-RET-002 |
| Return inspection and classification | SEL-26, SEL-28 | BR-RET-005, BR-RET-006, BR-INV-010 |
| Return tracking | SEL-26 | BR-RET-007 |
| Pickup code verification | SEL-16 | BR-FUL-010, BR-NOT-005 |
| Configurable fulfillment estimates | SEL-20 | BR-FUL-015 |
| Published customer policies | SEL-40 | BR-CUS-014 |
| Responsive storefront and administration dashboard | SEL-35 | BR-CUS-016, BR-ADM-011 |
| Accessibility design and testing target | SEL-36 | BR-CUS-015 |
| Persistent shopping cart | SEL-37 | BR-SAL-013 |

### 28.5 Release 2 — Business Operations

- BR-CUS-011 Wishlist (Could Have)
- BR-CUS-012 Product Ratings and Reviews (Could Have)
- BR-SAL-012 Promotions and Discounts (Should Have)
- BR-FUL-014 Third-Party Delivery Provider Integration (Could Have)
- BR-SUP-001 Supplier Information Management (Should Have)
- BR-SUP-004 Supplier Product Relationships (Could Have)
- BR-SUP-005 Purchase Cost Records (Should Have)
- BR-SUP-006 Procurement History (Should Have)
- BR-SUP-007 Purchase Order Management (Should Have)
- BR-RPT-010 Advanced Business Reporting and Analytics (Could Have)

### 28.6 Release 3 — Business Growth

- BR-CAT-010 AI-Powered Product Recommendations (Won't Have)
- BR-INV-015 Multiple Inventory Locations (Won't Have)
- BR-CUS-013 Customer Loyalty Programme (Won't Have)

BA-001 also lists marketing automation, international expansion, and native mobile applications for Release 3. They are not yet expressed as business requirements, because nothing is known about what the business would need from them. They should be added when Release 3 is planned.

### 28.7 Matters for Business Validation

| # | Matter | Why it needs a decision |
|---|---|---|
| 1 | **Resolved in Version 1.1.** Return requests, inspection, and tracking are in Release 1 (SEL-26). BRA-02 is superseded. | — |
| 2 | Purchase cost is not recorded until Release 2 (BR-SUP-005). | Without it, the business cannot see margin or stock value from the platform at launch (UBD-42). |
| 3 | Wishlist and ratings and reviews are proposed for Release 2. Review eligibility is selected (SEL-22). | BA-001 did not place them in a release (UBD-38). |
| 4 | **Resolved in Version 1.1.** Customers may request cancellation before dispatch or collection; staff review each request (SEL-25). | — |
| 5 | Linking guest orders to accounts (RG-04) and repeat purchasing (RG-05) are proposed for Release 2 consideration, and product comparison (RG-07) for deferral. | None has a requirement. Each needs approval before one is written. |

### 28.8 Scope and Priority Changes Requiring Approval

**Applied in this version, on the project owner's selection.** Two requirements moved from Release 2 to Release 1, and twelve requirements were added to Release 1 ([Section 14.19](#1419-requirement-changes-in-version-11)). No requirement was removed from Release 1 or deferred.

**Recommended, not applied.** The following priority changes are recommended by the analysis. The priorities in Section 14 are unchanged until the Business Owner approves them.

| Requirement | Version 1.0 | Version 1.1 as applied | Recommended | Business rationale | Dependencies | Impact of not raising | Approval required |
|---|---|---|---|---|---|---|---|
| BR-RET-001 | Should Have, R2 | Should Have, R1 (applied: release) | Must Have, R1 | BR-RET-002 is a Must Have and cannot be met unless requests are recorded. | BR-RET-002, BR-CUS-009 | Return requests would be handled only through general support, without a record of each request and its outcome. | Business Owner |
| BR-RET-005 | Should Have, R2 | Should Have, R1 (applied: release) | Must Have, R1 | The selected policy is that returned goods are inspected and classified before stock is restored (SEL-28). BR-INV-010 and BR-RET-006 are Must Have and depend on it. | BR-INV-010, BR-RET-006 | Returned goods would have no recorded inspection, so nothing could safely be restored to sellable stock. | Business Owner |
| BR-SEC-002 | Should Have, R1 | Should Have, R1 (unchanged) | Must Have, R1 | Separate approval and execution is now a selected policy (SEL-10), no longer an aim qualified by staffing. | BR-RET-003, BR-RET-004, BR-INV-008 | The separation would depend on the audit record alone. | Business Owner |

Release 2 and Release 3 placements remain provisional.

---

## 29. Business Acceptance Criteria

These criteria define when the business can accept the platform for commercial launch. Each is observable. None sets a revenue, volume, conversion, or service-level target, because no such targets have been provided.

They apply to Release 1. Requirements targeted at later releases are accepted against the acceptance criterion in their own row in [Section 14](#14-business-requirements) until release-level criteria are written.

| ID | Acceptance criterion | How it is observed | Requirements covered |
|---|---|---|---|
| BAC-01 | Customers can browse categories, search, and view products with their variants, images, and availability. Authorized staff can create and change the categories. | Walk-through of the storefront with published products. | BR-CAT-001 to BR-CAT-003, BR-CAT-005, BR-CAT-007, BR-CAT-009, BR-ADM-002 |
| BAC-02 | Customers can use the storefront in Khmer and in English, switch between them, and read correctly displayed Khmer text. A first-time visitor sees Khmer. | Complete a purchase in each language; review by a Khmer-speaking reader. | BR-CAT-008, BR-LOC-001 to BR-LOC-004, BR-LOC-006 |
| BAC-03 | Customers see prices in USD and KHR. Every KHR price is the USD price converted at the business's controlled rate and rounded by the approved rule. | Compare displayed prices with the USD price and the rate in force, before and after a rate change. | BR-CUR-001 to BR-CUR-005, BR-CUR-009, BR-LOC-005 |
| BAC-04 | Customers can place an order without creating an account. | Place a guest order for delivery and for pickup. | BR-CUS-002, BR-CUS-003, BR-SAL-003 |
| BAC-05 | Registered customers can register with an email address and password, sign in, recover access, check out with saved details, manage addresses and profile, and view their own order history. | Place orders under a test account and review the account. | BR-CUS-001, BR-CUS-004, BR-CUS-006, BR-CUS-010, BR-SAL-004 |
| BAC-06 | A guest can look up their own order with the order reference after proving control of the contact detail used for it. Knowing the reference and the contact detail is not enough. No customer can view another customer's order. | Attempt lookups with correct details, with incorrect details, and with correct details but without control of the contact. | BR-CUS-008, BR-SEC-010 |
| BAC-07 | Before confirming, the customer sees an itemized total and its currency, and the confirmed order matches it exactly. | Compare checkout totals with confirmed orders across test cases. | BR-SAL-001, BR-SAL-002, BR-SAL-005, BR-SAL-007, BR-SAL-008, BR-CUR-008 |
| BAC-08 | Orders cannot reserve more stock than is available. | Attempt to order the last unit from two sessions at once; only one order is accepted. | BR-INV-001, BR-INV-003, BR-INV-005, BR-SAL-006 |
| BAC-09 | Cancelled and expired orders release the stock they reserved. An accepted cash-on-delivery or pay-at-pickup order does not expire automatically. | Cancel an order and let an unpaid online order expire; check available stock. Leave a pay-at-pickup order uncollected; check that it is not cancelled. | BR-INV-004 |
| BAC-10 | Customers can choose home delivery or in-store pickup and give contact and address details in the forms used in Cambodia. | Place one order of each kind. | BR-SAL-009, BR-LOC-007 |
| BAC-11 | Delivery orders can be paid online or in cash on delivery. Pickup orders can be paid online or at pickup. | Place an order with each of the four combinations. | BR-SAL-010, BR-PAY-001 to BR-PAY-003 |
| BAC-12 | An online payment counts as paid only once verified. A failed payment does not produce a paid order. Repeating a submission creates neither a second order nor a second charge. | Test successful, failed, abandoned, and repeated payments. | BR-SAL-011, BR-PAY-004, BR-PAY-007, BR-PAY-009 |
| BAC-13 | Every order has a unique reference, and its order, payment, and fulfillment states can be seen separately by staff and by the customer. | Review orders at different stages. | BR-ORD-001 to BR-ORD-004, BR-PAY-006, BR-ADM-004 |
| BAC-14 | Past orders keep the product details, price, currency, and exchange rate that applied when they were placed. | Change a price and the rate; review an earlier order. | BR-ORD-006, BR-ORD-007, BR-CUR-006 |
| BAC-15 | Staff can take a delivery order through preparation, packing, manual assignment to the business's own delivery staff or a third-party provider, dispatch, and delivery confirmed by authorized staff, with cash recorded where due. | Process a delivery order end to end. | BR-ORD-008, BR-FUL-001, BR-FUL-003 to BR-FUL-007, BR-ADM-006 |
| BAC-16 | Staff can mark a pickup order ready. The customer is notified and receives a unique pickup code. Staff verify the code, payment is taken where due, and the order completes only after collection is confirmed. A used code is refused. | Process a pickup order end to end, paid online and paid at pickup. Present a used code and the code of another order. | BR-ORD-009, BR-FUL-002, BR-FUL-008 to BR-FUL-011, BR-NOT-005 |
| BAC-17 | Failed deliveries, uncollected pickup orders, and other exceptions can be recorded, reviewed by staff, and closed, with the stock accounted for. An uncollected pickup order is not cancelled automatically: the customer is reminded and staff can see the outstanding orders. Goods returned from a failed delivery are inspected before stock is restored. | Process one of each exception. | BR-ORD-010, BR-FUL-012, BR-FUL-013, BR-NOT-008 |
| BAC-18 | A customer can ask to cancel before dispatch or collection. Authorized staff review the request and can cancel an eligible order. Its stock is released, the reason is recorded, and the customer is notified. A dispatched or collected order cannot be cancelled this way. | Request cancellation of a paid order and an unpaid order; attempt to cancel a dispatched order. | BR-ORD-005, BR-ORD-011, BR-NOT-006 |
| BAC-19 | Authorized staff can approve and record a refund. The person who approves a refund is not the person who executes it. A refund cannot exceed the amount paid or be made twice, and the customer is notified. | Process a refund; attempt an excess refund, a repeat refund, and a refund approved and executed by one person. | BR-PAY-008, BR-RET-003, BR-RET-004, BR-RET-007, BR-RET-008, BR-NOT-007 |
| BAC-20 | Staff can receive goods into stock with a traceable record of what was received, from where, and by whom. | Record a goods receipt and review the resulting movement. | BR-INV-007, BR-SUP-002, BR-SUP-003 |
| BAC-21 | Staff can adjust stock with a stated reason. Every stock change is traceable to a person or an order. Damaged and returned goods are not sellable until inspected and classified. | Make an adjustment; record damaged and returned goods; review the movement history. | BR-INV-006, BR-INV-008 to BR-INV-010, BR-INV-013, BR-RET-006, BR-ADM-003 |
| BAC-22 | Initial inventory has been counted, verified, and approved as opening stock, and the opening online allocation has been recorded, before launch. | Signed opening stock record; sample count. | BR-INV-002, BR-INV-012, BR-MIG-002, BR-MIG-005, BR-MIG-006 |
| BAC-23 | Staff can use only the functions of their role. Unauthorized staff cannot perform restricted operations such as refunds, stock adjustments, price changes, or staff management. | Attempt each restricted operation with a role that lacks authority. | BR-ADM-001, BR-ADM-008, BR-SEC-001, BR-SEC-005, BR-SEC-008, BR-SEC-009 |
| BAC-24 | Important administrative actions are recorded with who did what and when, and staff cannot alter the record. | Perform sensitive actions and review the audit log. | BR-ADM-009, BR-SEC-006, BR-SEC-007 |
| BAC-25 | Customers receive order notifications, including confirmation, payment confirmation where applicable, and status updates, in the language they chose. Registered customers also see them in their account. | Place orders in each language and review the messages received. | BR-CUS-007, BR-LOC-008, BR-NOT-001 to BR-NOT-004, BR-NOT-009 |
| BAC-26 | Online payments, cash on delivery, payments at pickup, and refunds can be reconciled against orders for a chosen period, each with its currency. | The Accountant reconciles a test period. | BR-PAY-005, BR-PAY-010 to BR-PAY-012, BR-CUR-007, BR-ADM-005, BR-RPT-009 |
| BAC-27 | Essential reports on sales, orders, payments, inventory, stock movements, refunds, and fulfillment are available to authorized staff. | Each report is produced for a test period and checked against known figures. | BR-INV-011, BR-ADM-010, BR-RPT-001 to BR-RPT-008 |
| BAC-28 | Customers can send an enquiry through the contact form and can see the business's contact channels. Support staff can find a customer and order and record how an enquiry was handled. | Handle sample enquiries from registered customers and guests. | BR-CUS-009, BR-ADM-007 |
| BAC-29 | Product data has been validated before launch. Every product on sale has a unique SKU, a USD price, a category, an image, and the agreed information in Khmer and English. | Data validation report signed off. | BR-CAT-004, BR-CAT-006, BR-MIG-001, BR-MIG-004 |
| BAC-30 | Online stock is held as a separate allocation. A sale in the physical store changes no online quantity. Stock moves between the store's stock and the online allocation only by an authorized transfer recorded with a reason. | Record a transfer in each direction; attempt to transfer reserved stock; compare the online allocation with a count. | BR-INV-014, BR-INV-016 |
| BAC-31 | Staff are trained and assigned to roles, working procedures are agreed, business acceptance testing is complete, an operational readiness review has been held, and the Business Owner has approved commercial launch. | Training record; acceptance test results; readiness review record; the Business Owner's recorded approval. | BR-MIG-007 to BR-MIG-009, BR-MIG-012 |
| BAC-32 | Customer personal information and financial information are visible only to the customer concerned and to staff whose role requires it. | Access review across roles. | BR-CUS-005, BR-SEC-003, BR-SEC-004 |
| BAC-33 | The policies customers rely on are approved and published before launch: delivery, cancellation, return, and privacy. Refund, delivery charge, and tax and invoice treatment are included once they are decided. | Policies are visible on the storefront in both languages. | BR-CUS-014, BR-RET-002 |
| BAC-34 | Support arrangements for the period after launch are in place. | Named contacts and an agreed way of raising and tracking problems. | BR-MIG-010 |
| BAC-35 | A product with no available stock stays visible with an out-of-stock indicator and cannot be ordered. | Reduce a product's available stock to zero and view it on the storefront. | BR-CAT-011 |
| BAC-36 | Staff can carry out their tasks in the Administration Dashboard in English. | Each role completes its main tasks in the English dashboard. | BR-LOC-009 |
| BAC-37 | A cart survives an interrupted session. At checkout, prices and stock are checked again, and a kept cart has held no stock. | Interrupt a session and return. Change a price and sell out an item in between. | BR-SAL-013 |
| BAC-38 | Stock is deducted once, at delivery dispatch or confirmed pickup collection, and the reservation is consumed at the same moment. A redelivery or a repeated confirmation deducts nothing further. | Dispatch and collect test orders; repeat a confirmation; redeliver a failed delivery; review the stock movements. | BR-INV-017 |
| BAC-39 | Staff can record a return request, approve or reject it, receive and inspect the goods, classify them, and track the return to its outcome. Only goods classified as sellable return to sellable stock. | Process one return that is restocked and one that is classified as damaged. | BR-RET-001, BR-RET-005 |
| BAC-40 | A sensitive operation records who requested, approved, and executed it. The approver is not the executor, and a person holding several roles cannot approve their own request. Where staffing prevents separation, the approved oversight arrangement applies. | Attempt a refund and a stock adjustment with one person in both parts. | BR-SEC-002 |
| BAC-41 | Before confirming an order, the customer sees the estimated delivery or pickup readiness time set by staff, described as an estimate. | Change the estimate and place an order of each kind. | BR-FUL-015 |
| BAC-42 | A purchase can be completed on a phone, a tablet, and a desktop computer. The Administration Dashboard adapts to the screen sizes staff use. | Complete the main customer and staff tasks on each screen size. | BR-CUS-016, BR-ADM-011 |
| BAC-43 | The storefront and the dashboard have been tested against WCAG 2.2 AA as the target, including keyboard navigation, forms and validation messages, and use with a screen reader. The results are recorded. | Accessibility test report. Passing is not presumed; known gaps are listed. | BR-CUS-015 |

Criteria BAC-22, BAC-29, BAC-30, BAC-31, BAC-33, and BAC-34 concern the readiness of the business, not only of the platform. A platform that passes every other criterion is still not ready to launch if they are not met.

**Version 1.1.** Seventeen criteria were revised and BAC-35 to BAC-43 were added. Verified-purchase reviews (BR-CUS-012) are a Release 2 requirement and are accepted against the criterion in their own row in Section 14. BAC-43 records that accessibility has been tested against the target; it does not assert that the target has been met.

### 29.1 Coverage of the Consolidation Topics

| Topic | Criterion |
|---|---|
| Configurable product categories | BAC-01 |
| Unique SKU identification | BAC-29 |
| Out-of-stock product visibility | BAC-35 |
| Verified purchase reviews | BR-CUS-012, Section 14 (Release 2) |
| Bilingual storefront; Khmer default language | BAC-02 |
| English Administration Dashboard | BAC-36 |
| Secure guest order access | BAC-06 |
| Email and password registration | BAC-05 |
| Persistent shopping cart; price and stock revalidation | BAC-37, BAC-07, BAC-08 |
| Separate online inventory allocation; controlled allocation transfers | BAC-30 |
| Verified opening inventory | BAC-22 |
| Inventory reservation; prevention of overselling | BAC-08, BAC-09 |
| Stock deduction at the selected fulfillment event | BAC-38 |
| Manual delivery assignment; delivery confirmation | BAC-15 |
| Pickup code verification | BAC-16 |
| Uncollected pickup review; failed delivery handling | BAC-17 |
| Return requests; return inspection | BAC-39 |
| Sensitive operation approvals | BAC-40, BAC-19 |
| Customer support | BAC-28 |
| Customer notifications | BAC-25 |
| Fulfillment estimates | BAC-41 |
| Published customer policies | BAC-33 |
| Responsive design | BAC-42 |
| Accessibility testing | BAC-43 |
| Business owner launch approval | BAC-31 |

---

## 30. Requirements Traceability Matrix

Every requirement is listed with its business objective, its source in BA-001, its proposed owner, its priority, its target release, and its acceptance reference.

- **Source Reference** uses identifiers that exist in BA-001 Version 1.2, including `SEL-` identifiers. Where BA-001 gives no identifier, the BA-001 section is cited.
- **Acceptance Criteria Reference** is a launch acceptance criterion from [Section 29](#29-business-acceptance-criteria), or "Section 14" where the requirement is accepted against its own row.
- Stakeholders, personas, business rules, and validation scenarios are traced from this matrix in BA-003, BA-004, and BA-005. The chain from objective to acceptance criterion is checked in BA-005 Section 39.
- Columns for functional requirements, use cases, implementation, and test cases will be added by later documents. They are deliberately absent.

| Business Requirement ID | Business Objective | Source Reference | Stakeholder (proposed owner) | Priority | Target Release | Acceptance Criteria Reference |
|---|---|---|---|---|---|---|
| BR-CAT-001 | OBJ-01 | CAP-A-02, CAP-S-02, BP-01 | Administrator (STK-02) | Must Have | R1 | BAC-01 |
| BR-CAT-002 | OBJ-01 | DEC-03, CAP-S-04, CAP-A-02, SEL-21 | Administrator (STK-02) | Must Have | R1 | BAC-01 |
| BR-CAT-003 | OBJ-01, OBJ-03 | BP-02, CAP-S-05, CAP-A-03 | Administrator (STK-02) | Must Have | R1 | BAC-01 |
| BR-CAT-004 | OBJ-03 | BP-02, CAP-A-03, ASM-06, RSK-18, SEL-06 | Inventory Manager (STK-03) | Must Have | R1 | BAC-29 |
| BR-CAT-005 | OBJ-01, OBJ-03 | BP-01, BP-03, CAP-S-05 | Inventory Manager (STK-03) | Must Have | R1 | BAC-01 |
| BR-CAT-006 | OBJ-01 | CAP-S-05, CAP-A-02, RSK-17 | Administrator (STK-02) | Must Have | R1 | BAC-29 |
| BR-CAT-007 | OBJ-01, OBJ-06 | CAP-A-02, BP-15 | Administrator (STK-02) | Must Have | R1 | BAC-01 |
| BR-CAT-008 | OBJ-02 | DEC-06, CAP-S-19, ASM-12, SEL-24 | Administrator (STK-02) | Must Have | R1 | BAC-02 |
| BR-CAT-009 | OBJ-01 | CAP-S-03 | Administrator (STK-02) | Should Have | R1 | BAC-01 |
| BR-CAT-010 | OBJ-08 | BA-001 §17.2 | Business Owner (STK-01) | Won't Have | R3 | Section 14 |
| BR-CAT-011 | OBJ-01 | SEL-23, CAP-S-05, BP-03 | Administrator (STK-02) | Should Have | R1 | BAC-35 |
| BR-INV-001 | OBJ-03 | DEC-05, CON-11 | Inventory Manager (STK-03) | Must Have | R1 | BAC-08 |
| BR-INV-002 | OBJ-03 | BP-03, CAP-A-04, RSK-16, SEL-04 | Inventory Manager (STK-03) | Must Have | R1 | BAC-22 |
| BR-INV-003 | OBJ-03 | BP-04, CAP-A-04 | Inventory Manager (STK-03) | Must Have | R1 | BAC-08 |
| BR-INV-004 | OBJ-03 | BP-04, BP-05, SEL-07, SEL-08 | Inventory Manager (STK-03) | Must Have | R1 | BAC-09 |
| BR-INV-005 | OBJ-03 | BP-03, RSK-02 | Inventory Manager (STK-03) | Must Have | R1 | BAC-08 |
| BR-INV-006 | OBJ-03, OBJ-06 | BP-12, CAP-A-05, DEC-22 | Inventory Manager (STK-03) | Must Have | R1 | BAC-21 |
| BR-INV-007 | OBJ-03 | DEC-23, CAP-A-08, WF-04 | Inventory Manager (STK-03) | Must Have | R1 | BAC-20 |
| BR-INV-008 | OBJ-03, OBJ-06 | BP-12, BP-15, CAP-A-04, SEL-10 | Inventory Manager (STK-03) | Must Have | R1 | BAC-21 |
| BR-INV-009 | OBJ-03 | BP-13 | Inventory Manager (STK-03) | Must Have | R1 | BAC-21 |
| BR-INV-010 | OBJ-03 | BP-13, WF-05, SEL-28 | Inventory Manager (STK-03) | Must Have | R1 | BAC-21 |
| BR-INV-011 | OBJ-03, OBJ-07 | CAP-A-04, WF-04 | Inventory Manager (STK-03) | Should Have | R1 | BAC-27 |
| BR-INV-012 | OBJ-03 | BP-12, RSK-15, RSK-16, RSK-23, SEL-04 | Inventory Manager (STK-03) | Must Have | R1 | BAC-22 |
| BR-INV-013 | OBJ-06 | BP-12, BP-16, DEC-21 | Inventory Manager (STK-03) | Must Have | R1 | BAC-21 |
| BR-INV-014 | OBJ-03 | DEC-14, DEC-15, RSK-15, OQ-14, CON-17, SEL-04 | Inventory Manager (STK-03) | Must Have | R1 | BAC-30 |
| BR-INV-015 | OBJ-08 | DEC-05, BA-001 §17.2 | Business Owner (STK-01) | Won't Have | R3 | Section 14 |
| BR-INV-016 | OBJ-03, OBJ-06 | SEL-04, CON-17, BP-12, RSK-23, CAP-A-23 | Inventory Manager (STK-03) | Must Have | R1 | BAC-30 |
| BR-INV-017 | OBJ-03 | SEL-09, BP-03, BP-04, BP-12, WF-02, WF-03 | Inventory Manager (STK-03) | Must Have | R1 | BAC-38 |
| BR-CUS-001 | OBJ-01, OBJ-02 | DEC-10, CAP-S-01, SEL-30 | Administrator (STK-02) | Must Have | R1 | BAC-05 |
| BR-CUS-002 | OBJ-02 | DEC-10, CAP-S-17 | Business Owner (STK-01) | Must Have | R1 | BAC-04 |
| BR-CUS-003 | OBJ-05 | CAP-S-16, CAP-A-13, DEC-24 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-04 |
| BR-CUS-004 | OBJ-01 | CAP-S-12 | Customer Support Representative (STK-06) | Should Have | R1 | BAC-05 |
| BR-CUS-005 | OBJ-06 | BP-15, CON-09, RSK-11 | Business Owner (STK-01) | Must Have | R1 | BAC-32 |
| BR-CUS-006 | OBJ-05 | CAP-S-09, WF-02 | Order Manager (STK-04) | Must Have | R1 | BAC-05 |
| BR-CUS-007 | OBJ-05 | CAP-S-15, DEC-24, DEC-06 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-25 |
| BR-CUS-008 | OBJ-02, OBJ-06 | CAP-S-18, DEC-10, RSK-20, OQ-15, SEL-29 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-06 |
| BR-CUS-009 | OBJ-05 | DEC-25, CAP-A-22, CAP-S-24, SEL-31 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-28 |
| BR-CUS-010 | OBJ-01 | CAP-S-16 | Customer Support Representative (STK-06) | Should Have | R1 | BAC-05 |
| BR-CUS-011 | OBJ-01 | CAP-S-07 | Business Owner (STK-01) | Could Have | R2 | Section 14 |
| BR-CUS-012 | OBJ-01 | CAP-S-14, SEL-22 | Business Owner (STK-01) | Could Have | R2 | Section 14 |
| BR-CUS-013 | OBJ-08 | BA-001 §17.2 | Business Owner (STK-01) | Won't Have | R3 | Section 14 |
| BR-CUS-014 | OBJ-01, OBJ-05 | SEL-40, CON-19, RSK-22, CAP-S-22 | Business Owner (STK-01) | Must Have | R1 | BAC-33 |
| BR-CUS-015 | OBJ-01 | SEL-36 | Business Owner (STK-01) | Must Have | R1 | BAC-43 |
| BR-CUS-016 | OBJ-01, OBJ-02 | SEL-35, ASM-05 | Business Owner (STK-01) | Must Have | R1 | BAC-42 |
| BR-SAL-001 | OBJ-01 | WF-01, CAP-S-08 | Business Owner (STK-01) | Must Have | R1 | BAC-07 |
| BR-SAL-002 | OBJ-01 | CAP-S-06 | Order Manager (STK-04) | Must Have | R1 | BAC-07 |
| BR-SAL-003 | OBJ-02 | DEC-10, CAP-S-17, CAP-S-08 | Order Manager (STK-04) | Must Have | R1 | BAC-04 |
| BR-SAL-004 | OBJ-02 | DEC-10, CAP-S-08, CAP-S-01 | Order Manager (STK-04) | Must Have | R1 | BAC-05 |
| BR-SAL-005 | OBJ-04 | BP-01 | Business Owner (STK-01) | Must Have | R1 | BAC-07 |
| BR-SAL-006 | OBJ-03 | BP-01, BP-03 | Inventory Manager (STK-03) | Must Have | R1 | BAC-08 |
| BR-SAL-007 | OBJ-01 | WF-01, CAP-S-08 | Order Manager (STK-04) | Must Have | R1 | BAC-07 |
| BR-SAL-008 | OBJ-04 | BP-11, WF-01, CAP-S-20, SEL-13, SEL-38 | Accountant (STK-05) | Must Have | R1 | BAC-07 |
| BR-SAL-009 | OBJ-02 | DEC-11, CAP-S-11 | Order Manager (STK-04) | Must Have | R1 | BAC-10 |
| BR-SAL-010 | OBJ-02, OBJ-04 | DEC-12, DEC-13, CAP-S-10 | Accountant (STK-05) | Must Have | R1 | BAC-11 |
| BR-SAL-011 | OBJ-04 | BP-09 | Order Manager (STK-04) | Must Have | R1 | BAC-12 |
| BR-SAL-012 | OBJ-01 | CAP-A-14 | Business Owner (STK-01) | Should Have | R2 | Section 14 |
| BR-SAL-013 | OBJ-01 | SEL-37, CAP-S-06, BP-01 | Order Manager (STK-04) | Should Have | R1 | BAC-37 |
| BR-ORD-001 | OBJ-01, OBJ-04 | BP-01, WF-01, CAP-A-09 | Order Manager (STK-04) | Must Have | R1 | BAC-13 |
| BR-ORD-002 | OBJ-05 | CAP-A-09 | Order Manager (STK-04) | Must Have | R1 | BAC-13 |
| BR-ORD-003 | OBJ-05 | BP-07, CAP-A-09 | Order Manager (STK-04) | Must Have | R1 | BAC-13 |
| BR-ORD-004 | OBJ-05 | BP-07, CAP-S-13 | Order Manager (STK-04) | Must Have | R1 | BAC-13 |
| BR-ORD-005 | OBJ-05 | DEC-18, CAP-A-20, WF-06, BP-05, SEL-25 | Order Manager (STK-04) | Must Have | R1 | BAC-18 |
| BR-ORD-006 | OBJ-04 | BP-06, CAP-A-09 | Order Manager (STK-04) | Must Have | R1 | BAC-14 |
| BR-ORD-007 | OBJ-04 | BP-06, BP-11 | Accountant (STK-05) | Must Have | R1 | BAC-14 |
| BR-ORD-008 | OBJ-05 | WF-02, WF-03, DEC-11 | Order Manager (STK-04) | Must Have | R1 | BAC-15 |
| BR-ORD-009 | OBJ-05 | BP-14, WF-01 | Order Manager (STK-04) | Must Have | R1 | BAC-16 |
| BR-ORD-010 | OBJ-05 | WF-02, WF-03, RSK-07 | Order Manager (STK-04) | Should Have | R1 | BAC-17 |
| BR-ORD-011 | OBJ-05 | SEL-25, WF-06, DEC-18, CAP-S-23 | Order Manager (STK-04) | Should Have | R1 | BAC-18 |
| BR-PAY-001 | OBJ-02, OBJ-04 | DEC-12, DEC-13, CAP-S-10, SEL-42 | Accountant (STK-05) | Must Have | R1 | BAC-11 |
| BR-PAY-002 | OBJ-02 | DEC-12, WF-02 | Accountant (STK-05) | Must Have | R1 | BAC-11 |
| BR-PAY-003 | OBJ-02 | DEC-13, WF-03 | Accountant (STK-05) | Must Have | R1 | BAC-11 |
| BR-PAY-004 | OBJ-04 | BP-08 | Accountant (STK-05) | Must Have | R1 | BAC-12 |
| BR-PAY-005 | OBJ-04 | CAP-A-10, BP-09 | Accountant (STK-05) | Must Have | R1 | BAC-26 |
| BR-PAY-006 | OBJ-04 | BP-07 | Accountant (STK-05) | Must Have | R1 | BAC-13 |
| BR-PAY-007 | OBJ-04 | BP-09, RSK-03 | Accountant (STK-05) | Must Have | R1 | BAC-12 |
| BR-PAY-008 | OBJ-04 | DEC-19, CAP-A-10, WF-05, SEL-10 | Accountant (STK-05) | Must Have | R1 | BAC-19 |
| BR-PAY-009 | OBJ-03, OBJ-04 | BP-08, BP-05, SEL-08 | Accountant (STK-05) | Must Have | R1 | BAC-12 |
| BR-PAY-010 | OBJ-04 | CAP-A-10, RSK-03, RSK-05 | Accountant (STK-05) | Must Have | R1 | BAC-26 |
| BR-PAY-011 | OBJ-04, OBJ-06 | BP-11, BP-16 | Accountant (STK-05) | Must Have | R1 | BAC-26 |
| BR-PAY-012 | OBJ-04, OBJ-06 | WF-02, WF-03, RSK-05, OQ-08 | Accountant (STK-05) | Must Have | R1 | BAC-26 |
| BR-CUR-001 | OBJ-04 | DEC-08, BP-17 | Business Owner (STK-01) | Must Have | R1 | BAC-03 |
| BR-CUR-002 | OBJ-02, OBJ-04 | DEC-09, BP-17, DEC-07 | Business Owner (STK-01) | Must Have | R1 | BAC-03 |
| BR-CUR-003 | OBJ-04, OBJ-06 | CAP-A-21, BP-15, BP-17, TBD-11 | Accountant (STK-05) | Must Have | R1 | BAC-03 |
| BR-CUR-004 | OBJ-04 | BP-17, BP-10 | Accountant (STK-05) | Must Have | R1 | BAC-03 |
| BR-CUR-005 | OBJ-02 | BP-11, CAP-S-20, DEC-07 | Business Owner (STK-01) | Must Have | R1 | BAC-03 |
| BR-CUR-006 | OBJ-04 | BP-06, BP-11, BP-17 | Accountant (STK-05) | Must Have | R1 | BAC-14 |
| BR-CUR-007 | OBJ-04 | BP-11 | Accountant (STK-05) | Must Have | R1 | BAC-26 |
| BR-CUR-008 | OBJ-04 | BP-10 | Accountant (STK-05) | Must Have | R1 | BAC-07 |
| BR-CUR-009 | OBJ-04 | BP-10, TBD-11 | Accountant (STK-05) | Must Have | R1 | BAC-03 |
| BR-FUL-001 | OBJ-02, OBJ-05 | DEC-11, WF-02, SEL-11, SEL-12 | Order Manager (STK-04) | Must Have | R1 | BAC-15 |
| BR-FUL-002 | OBJ-02, OBJ-05 | DEC-11, WF-03 | Order Manager (STK-04) | Must Have | R1 | BAC-16 |
| BR-FUL-003 | OBJ-05 | WF-02, CAP-A-11 | Order Manager (STK-04) | Must Have | R1 | BAC-15 |
| BR-FUL-004 | OBJ-05 | WF-02 | Order Manager (STK-04) | Should Have | R1 | BAC-15 |
| BR-FUL-005 | OBJ-05 | WF-02, CAP-A-11, TBD-07, SEL-11, SEL-14 | Order Manager (STK-04) | Must Have | R1 | BAC-15 |
| BR-FUL-006 | OBJ-05 | CAP-A-11, CAP-S-13 | Order Manager (STK-04) | Should Have | R1 | BAC-15 |
| BR-FUL-007 | OBJ-05 | WF-02, BP-07, SEL-15 | Order Manager (STK-04) | Must Have | R1 | BAC-15 |
| BR-FUL-008 | OBJ-05 | WF-03, CAP-A-12 | Order Manager (STK-04) | Must Have | R1 | BAC-16 |
| BR-FUL-009 | OBJ-05 | WF-03, DEC-24 | Order Manager (STK-04) | Must Have | R1 | BAC-16 |
| BR-FUL-010 | OBJ-05, OBJ-06 | WF-03, BP-14, OQ-19, SEL-16 | Order Manager (STK-04) | Must Have | R1 | BAC-16 |
| BR-FUL-011 | OBJ-05 | BP-14, WF-03 | Order Manager (STK-04) | Must Have | R1 | BAC-16 |
| BR-FUL-012 | OBJ-05 | WF-02, RSK-07, RSK-05, OQ-08, SEL-19 | Order Manager (STK-04) | Must Have | R1 | BAC-17 |
| BR-FUL-013 | OBJ-03, OBJ-05 | WF-03, RSK-19, RSK-24, OQ-19, SEL-17, SEL-18 | Order Manager (STK-04) | Must Have | R1 | BAC-17 |
| BR-FUL-014 | OBJ-05, OBJ-08 | TBD-07, BA-001 §23 | Order Manager (STK-04) | Could Have | R2 | Section 14 |
| BR-FUL-015 | OBJ-05 | SEL-20, CAP-S-21 | Order Manager (STK-04) | Should Have | R1 | BAC-41 |
| BR-RET-001 | OBJ-05 | WF-05, CAP-A-24, SEL-26 | Customer Support Representative (STK-06) | Should Have | R1 | BAC-39 |
| BR-RET-002 | OBJ-05 | WF-05, TBD-09, RSK-22, SEL-26, SEL-27 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-33 |
| BR-RET-003 | OBJ-04, OBJ-06 | DEC-19, BP-15, WF-05, SEL-10 | Business Owner (STK-01) | Must Have | R1 | BAC-19 |
| BR-RET-004 | OBJ-04 | DEC-19, WF-05, CAP-A-10, SEL-10 | Accountant (STK-05) | Must Have | R1 | BAC-19 |
| BR-RET-005 | OBJ-03 | WF-05, BP-13, SEL-26, SEL-28 | Inventory Manager (STK-03) | Should Have | R1 | BAC-39 |
| BR-RET-006 | OBJ-03 | BP-13, BP-12, WF-05, SEL-28 | Inventory Manager (STK-03) | Must Have | R1 | BAC-21 |
| BR-RET-007 | OBJ-04, OBJ-07 | WF-05, BP-16, SEL-26 | Accountant (STK-05) | Should Have | R1 | BAC-19 |
| BR-RET-008 | OBJ-04 | BP-09, DEC-19 | Accountant (STK-05) | Must Have | R1 | BAC-19 |
| BR-SUP-001 | OBJ-07 | CAP-A-06 | Inventory Manager (STK-03) | Should Have | R2 | Section 14 |
| BR-SUP-002 | OBJ-03 | DEC-23, CAP-A-08, WF-04 | Inventory Manager (STK-03) | Must Have | R1 | BAC-20 |
| BR-SUP-003 | OBJ-03, OBJ-06 | BP-12, WF-04 | Inventory Manager (STK-03) | Should Have | R1 | BAC-20 |
| BR-SUP-004 | OBJ-07 | CAP-A-06, WF-04 | Inventory Manager (STK-03) | Could Have | R2 | Section 14 |
| BR-SUP-005 | OBJ-04, OBJ-07 | CAP-A-07, WF-04 | Accountant (STK-05) | Should Have | R2 | Section 14 |
| BR-SUP-006 | OBJ-07 | CAP-A-07, WF-04 | Inventory Manager (STK-03) | Should Have | R2 | Section 14 |
| BR-SUP-007 | OBJ-03, OBJ-07 | CAP-A-07, WF-04 | Inventory Manager (STK-03) | Should Have | R2 | Section 14 |
| BR-LOC-001 | OBJ-02 | DEC-06, CON-12 | Business Owner (STK-01) | Must Have | R1 | BAC-02 |
| BR-LOC-002 | OBJ-02 | DEC-06, CON-12 | Business Owner (STK-01) | Must Have | R1 | BAC-02 |
| BR-LOC-003 | OBJ-02 | CAP-S-19, DEC-06, SEL-33 | Business Owner (STK-01) | Must Have | R1 | BAC-02 |
| BR-LOC-004 | OBJ-02 | DEC-06, ASM-12, RSK-17, SEL-24 | Administrator (STK-02) | Must Have | R1 | BAC-02 |
| BR-LOC-005 | OBJ-02 | DEC-07, CAP-S-20 | Accountant (STK-05) | Must Have | R1 | BAC-03 |
| BR-LOC-006 | OBJ-02 | DEC-06 | Business Owner (STK-01) | Must Have | R1 | BAC-02 |
| BR-LOC-007 | OBJ-02, OBJ-05 | DEC-04, CAP-S-09 | Order Manager (STK-04) | Must Have | R1 | BAC-10 |
| BR-LOC-008 | OBJ-02 | DEC-06, DEC-24, CAP-S-15 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-25 |
| BR-LOC-009 | OBJ-06 | OQ-13, SEL-34 | Administrator (STK-02) | Should Have | R1 | BAC-36 |
| BR-ADM-001 | OBJ-06, OBJ-07 | CAP-A-01, CON-07 | Administrator (STK-02) | Must Have | R1 | BAC-23 |
| BR-ADM-002 | OBJ-01 | CAP-A-02, CAP-A-03 | Administrator (STK-02) | Must Have | R1 | BAC-01 |
| BR-ADM-003 | OBJ-03 | CAP-A-04, CAP-A-05 | Inventory Manager (STK-03) | Must Have | R1 | BAC-21 |
| BR-ADM-004 | OBJ-05 | CAP-A-09, CAP-A-20 | Order Manager (STK-04) | Must Have | R1 | BAC-13 |
| BR-ADM-005 | OBJ-04 | CAP-A-10 | Accountant (STK-05) | Must Have | R1 | BAC-26 |
| BR-ADM-006 | OBJ-05 | CAP-A-11, CAP-A-12 | Order Manager (STK-04) | Must Have | R1 | BAC-15 |
| BR-ADM-007 | OBJ-05 | CAP-A-13, CAP-A-22 | Customer Support Representative (STK-06) | Should Have | R1 | BAC-28 |
| BR-ADM-008 | OBJ-06 | DEC-20, CAP-A-16 | Administrator (STK-02) | Must Have | R1 | BAC-23 |
| BR-ADM-009 | OBJ-06 | CAP-A-18 | Administrator (STK-02) | Should Have | R1 | BAC-24 |
| BR-ADM-010 | OBJ-07 | CAP-A-01 | Business Owner (STK-01) | Should Have | R1 | BAC-27 |
| BR-ADM-011 | OBJ-05 | SEL-35 | Administrator (STK-02) | Should Have | R1 | BAC-42 |
| BR-SEC-001 | OBJ-06 | DEC-20, CAP-A-17, BP-15 | Administrator (STK-02) | Must Have | R1 | BAC-23 |
| BR-SEC-002 | OBJ-06 | BP-15, ASM-03, RSK-25, CAP-A-25, SEL-10, SEL-02 | Business Owner (STK-01) | Should Have | R1 | BAC-40 |
| BR-SEC-003 | OBJ-06 | BP-15, CON-09, RSK-11 | Business Owner (STK-01) | Must Have | R1 | BAC-32 |
| BR-SEC-004 | OBJ-06 | BP-15, RSK-11 | Accountant (STK-05) | Must Have | R1 | BAC-32 |
| BR-SEC-005 | OBJ-06 | BP-15 | Administrator (STK-02) | Must Have | R1 | BAC-23 |
| BR-SEC-006 | OBJ-06 | DEC-21, CAP-A-19, BP-16 | Administrator (STK-02) | Must Have | R1 | BAC-24 |
| BR-SEC-007 | OBJ-06 | BP-16 | Administrator (STK-02) | Must Have | R1 | BAC-24 |
| BR-SEC-008 | OBJ-04, OBJ-06 | BP-15, DEC-19, SEL-10 | Business Owner (STK-01) | Must Have | R1 | BAC-23 |
| BR-SEC-009 | OBJ-03, OBJ-06 | BP-15, BP-12, SEL-10 | Business Owner (STK-01) | Must Have | R1 | BAC-23 |
| BR-SEC-010 | OBJ-06 | BP-15, CAP-S-18, RSK-20 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-06 |
| BR-NOT-001 | OBJ-05 | DEC-24, CAP-S-15, WF-01 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-25 |
| BR-NOT-002 | OBJ-04, OBJ-05 | DEC-24, BP-08 | Customer Support Representative (STK-06) | Should Have | R1 | BAC-25 |
| BR-NOT-003 | OBJ-05 | DEC-24, CAP-S-13 | Customer Support Representative (STK-06) | Should Have | R1 | BAC-25 |
| BR-NOT-004 | OBJ-05 | DEC-24, WF-02 | Customer Support Representative (STK-06) | Should Have | R1 | BAC-25 |
| BR-NOT-005 | OBJ-05 | DEC-24, WF-03, SEL-16 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-16 |
| BR-NOT-006 | OBJ-05 | DEC-18, DEC-24, WF-06 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-18 |
| BR-NOT-007 | OBJ-04, OBJ-05 | DEC-19, DEC-24 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-19 |
| BR-NOT-008 | OBJ-05 | RSK-07, RSK-19, CAP-A-01 | Order Manager (STK-04) | Should Have | R1 | BAC-17 |
| BR-NOT-009 | OBJ-05 | SEL-32, DEC-24, CAP-S-15 | Customer Support Representative (STK-06) | Should Have | R1 | BAC-25 |
| BR-RPT-001 | OBJ-07 | CAP-A-15, SC-08 | Business Owner (STK-01) | Must Have | R1 | BAC-27 |
| BR-RPT-002 | OBJ-07 | CAP-A-15, SC-06 | Order Manager (STK-04) | Should Have | R1 | BAC-27 |
| BR-RPT-003 | OBJ-04, OBJ-07 | CAP-A-15, CAP-A-10, SC-05 | Accountant (STK-05) | Must Have | R1 | BAC-27 |
| BR-RPT-004 | OBJ-03, OBJ-07 | CAP-A-15, CAP-A-04 | Inventory Manager (STK-03) | Should Have | R1 | BAC-27 |
| BR-RPT-005 | OBJ-03, OBJ-07 | CAP-A-05, BP-12, SC-04 | Inventory Manager (STK-03) | Should Have | R1 | BAC-27 |
| BR-RPT-006 | OBJ-04, OBJ-07 | CAP-A-10, CAP-A-15 | Accountant (STK-05) | Should Have | R1 | BAC-27 |
| BR-RPT-007 | OBJ-05, OBJ-07 | CAP-A-11, CAP-A-12, SC-06 | Order Manager (STK-04) | Should Have | R1 | BAC-27 |
| BR-RPT-008 | OBJ-07 | CAP-A-01, SC-08 | Business Owner (STK-01) | Should Have | R1 | BAC-27 |
| BR-RPT-009 | OBJ-04 | CAP-A-10, RSK-03, SC-05 | Accountant (STK-05) | Must Have | R1 | BAC-26 |
| BR-RPT-010 | OBJ-07, OBJ-08 | CAP-A-15, BA-001 §17.2 | Business Owner (STK-01) | Could Have | R2 | Section 14 |
| BR-MIG-001 | OBJ-08 | DEC-01, OQ-01, RSK-17, SEL-03, SEL-39 | Business Owner (STK-01) | Must Have | R1 | BAC-29 |
| BR-MIG-002 | OBJ-03, OBJ-08 | DEC-01, OQ-01, RSK-16, SEL-03, SEL-05 | Inventory Manager (STK-03) | Must Have | R1 | BAC-22 |
| BR-MIG-003 | OBJ-06 | DEC-01, OQ-01, ASM-09 | Business Owner (STK-01) | Could Have | R1 | Section 14 |
| BR-MIG-004 | OBJ-03, OBJ-08 | RSK-17, RSK-18, RSK-21, SEL-39 | Administrator (STK-02) | Must Have | R1 | BAC-29 |
| BR-MIG-005 | OBJ-03 | RSK-16, BP-12, SEL-05 | Inventory Manager (STK-03) | Must Have | R1 | BAC-22 |
| BR-MIG-006 | OBJ-03 | RSK-16, BP-12, DEC-22, SEL-05, SEL-04 | Inventory Manager (STK-03) | Must Have | R1 | BAC-22 |
| BR-MIG-007 | OBJ-08 | DEC-01, RSK-12 | Business Owner (STK-01) | Must Have | R1 | BAC-31 |
| BR-MIG-008 | OBJ-06, OBJ-08 | RSK-12, ASM-03 | Administrator (STK-02) | Must Have | R1 | BAC-31 |
| BR-MIG-009 | OBJ-08 | CON-08, CON-20, RSK-09, SC-09, SEL-41, SEL-01 | Business Owner (STK-01) | Must Have | R1 | BAC-31 |
| BR-MIG-010 | OBJ-08 | RSK-12, SC-09 | Business Owner (STK-01) | Should Have | R1 | BAC-34 |
| BR-MIG-011 | OBJ-08 | ASM-09, OQ-01, RSK-21, SEL-39 | Business Owner (STK-01) | Could Have | R1 | Section 14 |
| BR-MIG-012 | OBJ-08 | SEL-41, CON-20 | Business Owner (STK-01) | Must Have | R1 | BAC-31 |

### 30.1 Traceability Check

| Check | Result |
|---|---|
| Requirements with a unique identifier | 180 of 180 |
| Requirements linked to at least one business objective | 180 of 180 |
| Requirements with at least one BA-001 source | 180 of 180 |
| Source identifiers that exist in BA-001 Version 1.2 | All; 5 sources cite a BA-001 section because BA-001 gives the item no identifier |
| Requirements with a proposed owner | 180 of 180 |
| Release 1 Must Have and Should Have requirements mapped to a launch acceptance criterion | 165 of 165 |
| Pending Decision requirements that name the decision they wait on | 5 of 5 |
| Approved decisions (DEC) | 22 of 25 cited by at least one requirement. Not cited: DEC-02, DEC-16, DEC-17 |
| Selected policies (SEL) | 42 of 42 cited by at least one requirement |
| Business objectives (OBJ) | 8 of 8 cited by at least one requirement |
| Storefront capabilities (CAP-S) | 24 of 24 cited by at least one requirement |
| Dashboard capabilities (CAP-A) | 25 of 25 cited by at least one requirement |
| Workflows (WF) | 6 of 6 cited by at least one requirement |
| Core business principles (BP) | 17 of 17 cited by at least one requirement |

DEC-02, DEC-16, and DEC-17 fix the business model and its exclusions. They are not cited as the source of any requirement because they state what the platform will not do. They are recorded as scope exclusions in [Section 8.2](#82-out-of-scope) and as constraint CON-01.

---

## 31. Consolidated Business Decision Register

This is the **single authoritative register** of business decisions for BA-001 to BA-005. The other documents cross-reference it and keep no separate status. Where a statement elsewhere differs from this register, the register governs.

It covers every decision identifier raised in the five documents: UBD-01 to UBD-42 from Version 1.0 of this document, UBD-43 to UBD-50 from BA-003, UBD-51 to UBD-54 from BA-004, UBD-55 to UBD-60 from BA-005, and UBD-61 to UBD-63, which are new in this version. No identifier has been renumbered or reused. The wording of each selection is recorded in BA-001 Section 3.2.

No answer has been assumed for any decision that is not selected. **No decision is recorded as Resolved and Formally Approved, because no formal approval by the Business Owner is on record.**

### 31.1 Status Model

| Status | Meaning |
|---|---|
| **Selected by Project Owner — Pending Formal Business Approval** | The project owner chose a policy at Checkpoint A, B, or C that answers the decision. It is the planning baseline. |
| **Resolved and Formally Approved** | The Business Owner has formally approved the decision, and the approval is on record. Not used in this version. |
| **Partially Resolved** | Part of the decision is selected, or it is selected subject to a condition. The remainder is named. |
| **Deferred** | The project owner postponed the decision deliberately. No answer is assumed. |
| **Unresolved** | No decision has been made. |
| **Superseded** | The decision has been replaced by another. Not used in this version. |

| Required resolution stage | Meaning |
|---|---|
| **Awaits formal approval only** | Nothing blocks work. The selection needs the Business Owner's approval. |
| **Blocks the affected software requirements** | The requirements that depend on it cannot be written in final form. Other requirements are not affected. |
| **Blocks implementation of the affected modules** | The affected requirements can be written provisionally, but the modules cannot be built correctly. |
| **Blocks commercial launch** | Requirements and building can proceed. The business cannot go live without it. |
| **Can be deferred to a later release** | The decision can wait until after launch. |

The stages are cumulative: a decision that blocks requirements or implementation also blocks launch until it is made. Not every open decision blocks the project.

### 31.2 Summary

| Current status | Awaits formal approval only | Blocks the affected software requirements | Blocks implementation of the affected modules | Blocks commercial launch | Can be deferred to a later release | Total |
|---|---|---|---|---|---|---|
| Selected by Project Owner — Pending Formal Business Approval | 12 | — | — | — | — | 12 |
| Partially Resolved | — | — | 4 | 14 | 2 | 20 |
| Deferred | — | — | 10 | 1 | — | 11 |
| Unresolved | — | 3 | 2 | 10 | 5 | 20 |
| **Total** | **12** | **3** | **16** | **25** | **7** | **63** |

Version 1.0 of this document held 42 decisions, all unresolved. BA-003, BA-004, and BA-005 added 18, and this version adds 3.

### 31.3 Register — Status

The **Previous status** column gives the classification the decision carried before this consolidation. The **Source** column names the checkpoint and the selection.

| ID | Decision | Previous status | Current status | Selected policy | Source | Remaining dependencies | Required resolution stage |
|---|---|---|---|---|---|---|---|
| UBD-01 | Existing retail inventory synchronization: how stock sold over the counter is kept in step with the stock offered online. | Unresolved — launch-critical | Selected by Project Owner — Pending Formal Business Approval | Separate online inventory allocation within the single inventory location. | A: SEL-04 | Formal approval by the Business Owner. Allocation quantities and transfer authority are a separate decision (UBD-61). | Awaits formal approval only |
| UBD-02 | Existing inventory and sales systems: what the business uses today, and whether the platform must work alongside any of it. | Unresolved — required before implementation | Selected by Project Owner — Pending Formal Business Approval | Stock is managed with paper or manual records. No POS, spreadsheet, or electronic stock system is assumed, and no integration is required. | A: SEL-03 | Formal approval by the Business Owner. The rest of current operations is still to be documented (Section 10). | Awaits formal approval only |
| UBD-03 | Product data import requirements: whether existing product information will be loaded, and in what form it exists. | Unresolved — required before implementation | Partially Resolved | The verified product catalog is brought into the platform. | C: SEL-39 | The form in which product information exists today, and who compiles and verifies it. | Blocks commercial launch |
| UBD-04 | Historical data migration: whether any historical sales, order, or customer records are brought into the platform. | Unresolved — required before implementation | Partially Resolved | Historical data is brought in only if required. | C: SEL-39 | Whether any historical record is required. | Can be deferred to a later release |
| UBD-05 | Opening inventory quantities: how and when stock is counted and approved as the opening position. | Unresolved — required before commercial launch | Selected by Project Owner — Pending Formal Business Approval | Physical stock count and verified initial import. | A: SEL-05 | Formal approval by the Business Owner. The date of the count, and who approves the opening position. | Awaits formal approval only |
| UBD-06 | Existing SKU standards: whether items already carry identifiers, and the standard to be used. | Unresolved — required before implementation | Partially Resolved | Every sellable product or variant has a unique SKU. | A: SEL-06 | Whether items already carry identifiers, and the SKU format the business will use. | Blocks commercial launch |
| UBD-07 | Exchange rate source. | Unresolved — required before implementation | Deferred | — | SEL-42 | Deferred with the payment and currency policies at the project owner's request. | Blocks implementation of the affected modules |
| UBD-08 | Exchange rate update frequency. | Unresolved — required before implementation | Deferred | — | SEL-42 | Deferred with the payment and currency policies at the project owner's request. | Blocks implementation of the affected modules |
| UBD-09 | Currency rounding, including how KHR amounts are rounded and presented. | Unresolved — required before implementation | Deferred | — | SEL-42 | Deferred with the payment and currency policies at the project owner's request. | Blocks implementation of the affected modules |
| UBD-10 | Payment settlement currencies and the currencies the payment gateway accepts. | Unresolved — required before implementation | Deferred | — | SEL-42 | Deferred with the payment and currency policies at the project owner's request. Includes the transaction currency policy. | Blocks implementation of the affected modules |
| UBD-11 | Payment gateway selection. | Unresolved — launch-critical | Deferred | — | SEL-42 | Deferred with the payment and currency policies at the project owner's request. Includes provider eligibility, the payment instruments offered, and the payment retry policy. | Blocks implementation of the affected modules |
| UBD-12 | Delivery provider selection: internal personnel, third-party providers, or both, and how the delivery party records assignments, confirmation, and cash. | Unresolved — required before implementation | Partially Resolved | The business's own delivery staff and third-party providers. Authorized staff assign deliveries manually and confirm delivery. | B: SEL-11, SEL-14, SEL-15 | The specific providers. How a provider's outcome and collected cash reach the staff who confirm. | Blocks commercial launch |
| UBD-13 | Delivery service areas. | Unresolved — required before implementation | Partially Resolved | Phnom Penh at launch, expanding later. | B: SEL-12 | The detailed boundaries of the served area. | Blocks commercial launch |
| UBD-14 | Delivery pricing. | Unresolved — required before implementation | Unresolved | Left undecided at Checkpoint B. | B: SEL-13 | The whole delivery pricing policy. An undefined charge is not free delivery. | Blocks the affected software requirements |
| UBD-15 | Inventory reservation expiration: how long an unpaid or unconfirmed order holds stock. | Unresolved — required before implementation | Partially Resolved | 15 minutes for an unpaid online order, subject to payment provider compatibility. Not applied automatically to an accepted cash-on-delivery or pay-at-pickup order. | A: SEL-08 | Compatibility with the payment provider (UBD-11). Late-payment handling (UBD-57). | Blocks implementation of the affected modules |
| UBD-16 | Guest order verification: what a guest must present to view or act on an order. | Unresolved — required before implementation | Selected by Project Owner — Pending Formal Business Approval | Order reference and verified contact through a secure mechanism. | C: SEL-29 | Formal approval by the Business Owner. The mechanism is a design decision. | Awaits formal approval only |
| UBD-17 | Pickup verification: how the person collecting is verified. | Unresolved — required before implementation | Selected by Project Owner — Pending Formal Business Approval | Unique pickup code with staff verification. | B: SEL-16 | Formal approval by the Business Owner. The form of the code and how it reaches the customer are design decisions. | Awaits formal approval only |
| UBD-18 | Uncollected pickup orders: the holding period and what happens afterwards, including for unpaid orders. | Unresolved — required before commercial launch | Selected by Project Owner — Pending Formal Business Approval | No fixed collection deadline. The customer is notified, and authorized staff then review. | B: SEL-17, SEL-18 | Formal approval by the Business Owner. The money consequences of cancelling a paid order follow UBD-21. | Awaits formal approval only |
| UBD-19 | Failed delivery procedures, including refused cash-on-delivery orders and the handover of collected cash. | Unresolved — required before commercial launch | Partially Resolved | Staff review the failed delivery, reschedule it or cancel the order, and inspect returned goods. | B: SEL-19 | Financial consequences, refused cash-on-delivery orders, and the handover of collected cash. Deferred with the payment and currency policies at the project owner's request. | Blocks commercial launch |
| UBD-20 | Return eligibility: conditions and time limits. | Unresolved — required before commercial launch | Unresolved | Left undecided at Checkpoint C. Returned goods are inspected and classified before stock is restored (SEL-28). | C: SEL-27 | The return eligibility period and conditions. | Blocks commercial launch |
| UBD-21 | Refund policies: when refunds are due, by what method, in which currency, and how quickly. | Unresolved — required before implementation | Deferred | — | SEL-42 | Deferred with the payment and currency policies at the project owner's request. Covers refund method, currency, timing, calculation, and execution mechanism. | Blocks implementation of the affected modules |
| UBD-22 | Tax requirements: which taxes apply and how they appear in prices and totals. | Unresolved — launch-critical | Deferred | — | C: SEL-38 | Deferred until business and regulatory requirements are verified. | Blocks implementation of the affected modules |
| UBD-23 | Invoice requirements: what invoices or receipts must be issued and what they must contain. | Unresolved — required before implementation | Deferred | — | C: SEL-38 | Deferred until business and regulatory requirements are verified. | Blocks implementation of the affected modules |
| UBD-24 | Administration Dashboard languages. | Unresolved — required before implementation | Selected by Project Owner — Pending Formal Business Approval | English initially; localization-ready. | C: SEL-34 | Formal approval by the Business Owner. | Awaits formal approval only |
| UBD-25 | Notification channels and providers. | Unresolved — required before implementation | Partially Resolved | In-app notifications for registered customers, and configurable external notifications for all customers. | C: SEL-32 | The external channels and providers. | Blocks implementation of the affected modules |
| UBD-26 | Customer support channels. | Unresolved — required before commercial launch | Selected by Project Owner — Pending Formal Business Approval | Contact form and configurable business contact channels. | C: SEL-31 | Formal approval by the Business Owner. The contact details to be published. | Awaits formal approval only |
| UBD-27 | Staff responsibilities: who holds which role, and which actions need a second person. | Unresolved — required before commercial launch | Partially Resolved | One employee may hold multiple business roles. Approval and execution of a sensitive operation are separate, with Business Owner oversight. | A: SEL-02, SEL-10 | Actual employee assignments; which operations are sensitive; the arrangement where separation cannot be staffed. | Blocks commercial launch |
| UBD-28 | Commercial launch readiness: the criteria and who signs them off. | Unresolved — required before commercial launch | Partially Resolved | The Business Owner approves launch after acceptance testing and an operational readiness review. | C: SEL-41 | The readiness criteria. | Blocks commercial launch |
| UBD-29 | Legal and regulatory obligations, including consumer protection, personal data, and record retention. | Unresolved — launch-critical | Unresolved | — | — | Qualified advice on consumer protection, personal data, privacy, and record retention. | Blocks commercial launch |
| UBD-30 | Decision-maker and approver for business documents and release decisions. | Unresolved — launch-critical | Selected by Project Owner — Pending Formal Business Approval | The project owner proposes; the Business Owner approves. | A: SEL-01 | Formal approval by the Business Owner. | Awaits formal approval only |
| UBD-31 | Specific product categories and their structure. | Unresolved — required before implementation | Partially Resolved | Multiple configurable categories. | C: SEL-21 | The exact categories and their structure. | Blocks commercial launch |
| UBD-32 | Physical store locations and pickup locations, and how goods reach a pickup location that is not the inventory location. | Unresolved — required before implementation | Unresolved | — | — | The physical store and pickup address. | Blocks commercial launch |
| UBD-33 | Business operating hours. | Unresolved — required before commercial launch | Unresolved | — | — | Operating hours for the store, pickup, and support. | Blocks commercial launch |
| UBD-34 | Expected customer and order volume. | Unresolved — required before implementation | Unresolved | — | — | Expected customer and order volume. | Blocks the affected software requirements |
| UBD-35 | Operational budget. | Unresolved — required before implementation | Unresolved | — | — | The operational budget. | Blocks implementation of the affected modules |
| UBD-36 | Commercial launch date. | Unresolved — required before commercial launch | Unresolved | — | — | The launch date. | Blocks commercial launch |
| UBD-37 | Official business name and platform name. | Unresolved — required before commercial launch | Unresolved | — | — | The official business name and platform name. | Blocks commercial launch |
| UBD-38 | Release placement of wishlist and of ratings and reviews. | Unresolved — deferrable | Partially Resolved | Reviews are limited to registered customers with verified purchases. | C: SEL-22 | The release in which wishlist and reviews are delivered. | Can be deferred to a later release |
| UBD-39 | Advanced procurement policies: purchase order approval levels and supplier payment terms. | Unresolved — deferrable | Unresolved | — | — | Purchase order approval levels and supplier payment terms. | Can be deferred to a later release |
| UBD-40 | Cancellation policy: up to which stage an order may be cancelled, by whom, and whether customers may cancel for themselves. | Unresolved — required before implementation | Selected by Project Owner — Pending Formal Business Approval | Customers may request cancellation before dispatch or pickup collection. Staff review each request. | C: SEL-25 | Formal approval by the Business Owner. | Awaits formal approval only |
| UBD-41 | Minimum product information required before a product may be published. | Unresolved — required before commercial launch | Unresolved | — | — | The minimum information a product needs before publication. An authorized catalog administrator maintains the content (SEL-24). | Blocks commercial launch |
| UBD-42 | Whether purchase cost is recorded from launch or from Release 2. | Unresolved — deferrable | Unresolved | — | — | Whether purchase cost is recorded from launch. | Can be deferred to a later release |
| UBD-43 | The actual organizational structure of the business, and the number of staff. | Unresolved — required before implementation | Partially Resolved | One employee may hold multiple business roles. | A: SEL-02 | The actual structure of the business and the number of staff. | Blocks commercial launch |
| UBD-44 | Who has authority to approve refunds, and whether that authority is delegated. | Unresolved — required before implementation | Partially Resolved | Refund approval is separate from refund execution, with Business Owner oversight. | A: SEL-10 | Who approves refunds, and whether the authority is delegated. | Blocks commercial launch |
| UBD-45 | Who has authority to approve or review inventory adjustments. | Unresolved — required before implementation | Partially Resolved | Sensitive operations have separate approval and execution, with Business Owner oversight. Inventory adjustment is proposed as one of them. | A: SEL-10 | Whether inventory adjustment is confirmed as a sensitive operation, and who approves. | Blocks commercial launch |
| UBD-46 | Who carries out financial reconciliation, whether the Accountant is an employee or an outside adviser, and how often reconciliation is done. | Unresolved — required before commercial launch | Deferred | — | SEL-42 | Deferred with the payment and currency policies at the project owner's request. Covers who reconciles, and how often. | Blocks commercial launch |
| UBD-47 | What Store Staff are responsible for: pickup handover, payment at pickup, and their part in store stock; who directs them; and whether they use the Administration Dashboard. | Unresolved — required before implementation | Partially Resolved | Store staff verify the pickup code at handover. Store sales draw on the store's stock, not on the online allocation. | B: SEL-16; A: SEL-04 | Who directs store staff, whether they use the Administration Dashboard, and how payment at pickup is taken. | Blocks commercial launch |
| UBD-48 | Who is responsible for technical maintenance and support of the platform after launch. | Unresolved — required before commercial launch | Unresolved | — | — | Who maintains and supports the platform after launch. | Blocks commercial launch |
| UBD-49 | How stakeholders prefer to be consulted: channels, language, and availability. | Unresolved — deferrable | Unresolved | — | — | Consultation preferences. | Can be deferred to a later release |
| UBD-50 | Who owns the storefront customer experience and the catalog content, including writing and translating product information in Khmer and English. | Unresolved — required before commercial launch | Partially Resolved | An authorized catalog administrator maintains Khmer and English content. | C: SEL-24 | Who owns the storefront customer experience as a whole. | Blocks commercial launch |
| UBD-51 | The accessibility target for the Customer Storefront and the Administration Dashboard. | Unresolved — required before implementation | Selected by Project Owner — Pending Formal Business Approval | WCAG 2.2 AA as the design and testing target. | C: SEL-36 | Formal approval by the Business Owner. Any legal accessibility requirement (UBD-29). | Awaits formal approval only |
| UBD-52 | Which devices staff will use for the Administration Dashboard, including at the store counter and where stock is kept, and whether devices are shared. | Unresolved — required before implementation | Partially Resolved | The Administration Dashboard is responsive. | C: SEL-35 | Which devices staff use, and whether they are shared. | Blocks commercial launch |
| UBD-53 | Whether customer research will be carried out before design, by whom, and to what extent. | Unresolved — required before implementation | Unresolved | — | — | Whether customer research is carried out. No research has been done. | Blocks implementation of the affected modules |
| UBD-54 | The default storefront language for a first-time visitor, and whether prices are shown in both currencies together or one at a time. | Unresolved — required before implementation | Partially Resolved | Khmer is the default storefront language, with English switching. | C: SEL-33 | Whether prices are shown in both currencies together or one at a time. Deferred with the payment and currency policies at the project owner's request. | Blocks implementation of the affected modules |
| UBD-55 | The event at which stock is deducted from sellable stock: order placement, confirmation, or handover. | Unresolved — required before implementation | Selected by Project Owner — Pending Formal Business Approval | Delivery dispatch or confirmed pickup collection. | A: SEL-09 | Formal approval by the Business Owner. | Awaits formal approval only |
| UBD-56 | Whether a placed order may be modified, whether an order may be fulfilled in part, and whether an order to be paid in cash needs a check by staff before it is confirmed. | Unresolved — required before implementation | Unresolved | — | — | Order modification, partial fulfillment, and whether a cash order is checked by staff before confirmation. | Blocks the affected software requirements |
| UBD-57 | How payments outside the normal course are resolved: a payment verified after its order expired, an overpayment, an underpayment, and a reversal by the provider. | Unresolved — required before implementation | Deferred | — | SEL-42 | Deferred with the payment and currency policies at the project owner's request. A late payment confirmation must never create an oversold order. | Blocks implementation of the affected modules |
| UBD-58 | Whether a cart is kept between visits and for how long, what happens to a guest's cart on sign-in, and whether a guest order may be attached to an account. | Unresolved — required before implementation | Partially Resolved | A cart is preserved across interrupted sessions without guaranteeing stock or prices. | C: SEL-37 | How long a cart is kept; a guest's cart at sign-in; linking a guest order to an account (proposed for Release 2, RG-04). | Blocks implementation of the affected modules |
| UBD-59 | The currency in which the business reports and keeps its accounts, and the point at which a sale is recognized as revenue. | Unresolved — required before implementation | Deferred | — | SEL-42 | Deferred with the payment and currency policies at the project owner's request. | Blocks implementation of the affected modules |
| UBD-60 | The promotion policy: kinds of discount, coupon codes, limits, combinations, and the effect of cancellation and refund. | Unresolved — deferrable | Unresolved | — | — | The promotion policy. | Can be deferred to a later release |
| UBD-61 | Initial online allocation and allocation transfers: how much of each product is allocated to online sale at opening, who may request and approve a transfer between the store's stock and the online allocation, and how online stock is kept physically identifiable. | New in Version 1.1 | Unresolved | The approach is selected (SEL-04). These details are new. | — | Initial allocation quantities, transfer authority, and physical identification of online stock. No quantity or percentage is assumed. | Blocks commercial launch |
| UBD-62 | Product review policy: moderation, limits, and any period within which a purchase qualifies a customer to review. | New in Version 1.1 | Unresolved | Eligibility is selected (SEL-22). These details are new. | — | Moderation, limits, and any eligibility period. | Can be deferred to a later release |
| UBD-63 | Fulfillment estimate values: the estimated delivery and pickup readiness times shown to customers, and who maintains them. | New in Version 1.1 | Unresolved | That estimates are shown is selected (SEL-20). The values are new. | — | The estimate values and who maintains them. No duration is assumed. | Blocks commercial launch |

### 31.4 Register — Impact

The **Defined in** column names the document that first raised the decision. **Affected documents** lists the other business analysis documents that cite it. **Affected rules** are the BA-005 business rules whose open-decision column names the decision. For a decision recorded as selected, they are instead the rules that cite its selection as a source, because a rule no longer lists a selected decision as open.

| ID | Defined in | BA-001 reference | Affected documents | Affected requirements | Affected rules | Responsible approver |
|---|---|---|---|---|---|---|
| UBD-01 | BA-002 | OQ-14 | BA-003, BA-004, BA-005 | BR-INV-014 | RULE-INV-003, RULE-INV-006, RULE-INV-021, RULE-INV-023 | Business Owner (STK-01) |
| UBD-02 | BA-002 | OQ-01 | BA-003, BA-004, BA-005 | BR-MIG-007 | — | Business Owner (STK-01) |
| UBD-03 | BA-002 | OQ-01 | BA-003, BA-005 | BR-MIG-001 | RULE-DAT-005 | Business Owner (STK-01) |
| UBD-04 | BA-002 | OQ-01 | BA-003, BA-004, BA-005 | BR-MIG-003, BR-MIG-011 | RULE-DAT-006 | Business Owner (STK-01) |
| UBD-05 | BA-002 | OQ-01 | BA-003, BA-005 | BR-MIG-005, BR-MIG-006 | RULE-INV-022, RULE-DAT-005 | Business Owner (STK-01) |
| UBD-06 | BA-002 | OQ-01 | BA-003, BA-004, BA-005 | BR-CAT-004, BR-MIG-004 | RULE-SKU-001, RULE-SKU-002, RULE-SKU-009, RULE-SKU-010 | Business Owner (STK-01) |
| UBD-07 | BA-002 | TBD-11 | BA-003, BA-004, BA-005 | BR-CUR-003 | RULE-CUR-005 | Business Owner (STK-01) |
| UBD-08 | BA-002 | TBD-11 | BA-003, BA-004, BA-005 | BR-CUR-003 | RULE-CUR-005 | Business Owner (STK-01) |
| UBD-09 | BA-002 | TBD-11 | BA-003, BA-004, BA-005 | BR-CUR-002, BR-CUR-009, BR-LOC-005 | RULE-CUR-009, RULE-LOC-009 | Business Owner (STK-01) |
| UBD-10 | BA-002 | OQ-16 | BA-003, BA-004, BA-005 | BR-PAY-001, BR-PAY-010, BR-CUR-005 | RULE-CUR-011, RULE-CUR-012, RULE-CUR-016, RULE-PAY-006, RULE-FIN-006 | Business Owner (STK-01) |
| UBD-11 | BA-002 | TBD-06 | BA-003, BA-004, BA-005 | BR-SAL-010, BR-PAY-001, BR-PAY-004, BR-PAY-007, BR-PAY-008, BR-RET-004 | RULE-CUR-012, RULE-CUR-016, RULE-RSV-009, RULE-RSV-010, RULE-PAY-001, RULE-PAY-002, RULE-PAY-011, RULE-PAY-013, RULE-PAY-018, RULE-PAY-019, RULE-REF-007, RULE-REF-008, RULE-FIN-006 | Business Owner (STK-01) |
| UBD-12 | BA-002 | TBD-07, OQ-07 | BA-003, BA-004, BA-005 | BR-PAY-012, BR-FUL-001, BR-FUL-005 to BR-FUL-007, BR-FUL-014, BR-NOT-004 | RULE-DLV-001, RULE-DLV-005, RULE-DLV-007, RULE-DLV-008, RULE-DLV-014, RULE-NOT-005 | Business Owner (STK-01) |
| UBD-13 | BA-002 | OQ-03 | BA-003, BA-004, BA-005 | BR-CUS-006, BR-SAL-009, BR-FUL-001, BR-LOC-007 | RULE-CHK-004, RULE-DLV-002, RULE-LOC-010 | Business Owner (STK-01) |
| UBD-14 | BA-002 | TBD-08 | BA-003, BA-004, BA-005 | BR-CUS-014, BR-SAL-008 | RULE-PRI-011, RULE-PRI-012, RULE-CHK-010, RULE-REF-012 | Business Owner (STK-01) |
| UBD-15 | BA-002 | OQ-17 | BA-003, BA-004, BA-005 | BR-INV-004, BR-PAY-009 | RULE-RSV-008 to RULE-RSV-010, RULE-RSV-013, RULE-RSV-015, RULE-PAY-010, RULE-PAY-011, RULE-PAY-013 | Business Owner (STK-01) |
| UBD-16 | BA-002 | OQ-15 | BA-003, BA-004, BA-005 | BR-CUS-008, BR-SEC-010 | RULE-GST-006 | Business Owner (STK-01) |
| UBD-17 | BA-002 | OQ-19 | BA-003, BA-004, BA-005 | BR-FUL-010, BR-NOT-005 | RULE-PUP-007, RULE-PUP-013 | Business Owner (STK-01) |
| UBD-18 | BA-002 | OQ-19 | BA-003, BA-004, BA-005 | BR-ORD-010, BR-PAY-003, BR-FUL-013 | RULE-RSV-014, RULE-PUP-010 | Business Owner (STK-01) |
| UBD-19 | BA-002 | OQ-08 | BA-003, BA-004, BA-005 | BR-ORD-010, BR-PAY-002, BR-PAY-010, BR-PAY-012, BR-FUL-012 | RULE-RSV-016, RULE-PAY-014, RULE-PAY-016, RULE-DLV-009 to RULE-DLV-014, RULE-CAN-007, RULE-FIN-003 | Business Owner (STK-01) |
| UBD-20 | BA-002 | TBD-09 | BA-003, BA-004, BA-005 | BR-CUS-014, BR-RET-001, BR-RET-002 | RULE-INV-013, RULE-CUS-012, RULE-CAN-006, RULE-RET-001 to RULE-RET-003, RULE-RET-005 | Business Owner (STK-01) |
| UBD-21 | BA-002 | TBD-09 | BA-003, BA-004, BA-005 | BR-PAY-008, BR-RET-004 | RULE-CUR-015, RULE-DLV-011, RULE-PUP-010, RULE-CAN-004, RULE-RET-002, RULE-RET-007, RULE-REF-007, RULE-REF-009, RULE-REF-011, RULE-REF-012 | Business Owner (STK-01) |
| UBD-22 | BA-002 | TBD-10 | BA-003, BA-004, BA-005 | BR-SAL-008 | RULE-PRI-011, RULE-PRI-013, RULE-CHK-009, RULE-FIN-009 | Business Owner (STK-01), on qualified tax advice |
| UBD-23 | BA-002 | TBD-10 | BA-003, BA-004, BA-005 | BR-RPT-009 | RULE-FIN-009 | Business Owner (STK-01), on qualified tax advice |
| UBD-24 | BA-002 | OQ-13 | BA-003, BA-004, BA-005 | BR-LOC-009, BR-MIG-008 | RULE-LOC-011 | Business Owner (STK-01) |
| UBD-25 | BA-002 | OQ-18 | BA-003, BA-004, BA-005 | BR-CUS-003, BR-CUS-007, BR-FUL-009, BR-LOC-008, BR-NOT-001 to BR-NOT-009 | RULE-CUS-003, RULE-CUS-005, RULE-GST-002, RULE-GST-007, RULE-CHK-002, RULE-PUP-005, RULE-CAN-009, RULE-REF-013, RULE-LOC-006, RULE-NOT-001 to RULE-NOT-005, RULE-NOT-008, RULE-NOT-010 | Business Owner (STK-01) |
| UBD-26 | BA-002 | TBD-12 | BA-003, BA-004, BA-005 | BR-CUS-009 | RULE-CUS-013 | Business Owner (STK-01) |
| UBD-27 | BA-002 | ASM-03 | BA-003, BA-004, BA-005 | BR-ADM-008, BR-SEC-001, BR-SEC-002, BR-SEC-004, BR-SEC-005, BR-SEC-008, BR-SEC-009, BR-MIG-007, BR-MIG-008 | RULE-PRI-004, RULE-CUR-004, RULE-RET-003, RULE-REF-002, RULE-AUT-001, RULE-AUT-003, RULE-AUT-005 to RULE-AUT-008, RULE-AUT-010, RULE-AUT-012 to RULE-AUT-014, RULE-AUD-007 | Business Owner (STK-01) |
| UBD-28 | BA-002 | CON-08, RSK-09 | BA-003, BA-005 | BR-MIG-009, BR-MIG-012 | RULE-AUT-016 | Business Owner (STK-01) |
| UBD-29 | BA-002 | OQ-10 | BA-003, BA-004, BA-005 | BR-CUS-005, BR-CUS-014, BR-ORD-006, BR-SEC-003, BR-MIG-003 | RULE-CUS-009, RULE-CUS-010, RULE-CUS-012, RULE-GST-009, RULE-CHK-012, RULE-ORD-013, RULE-AUD-006, RULE-AUD-008, RULE-NOT-009, RULE-DAT-003, RULE-DAT-004, RULE-DAT-007 | Business Owner (STK-01), on qualified legal advice |
| UBD-30 | BA-002 | OQ-12 | BA-003, BA-004, BA-005 | — | — | Business Owner (STK-01) |
| UBD-31 | BA-002 | TBD-03 | BA-003, BA-004, BA-005 | BR-CAT-002, BR-CAT-003 | RULE-CAT-002, RULE-CAT-005, RULE-SKU-005, RULE-CART-005 | Business Owner (STK-01) |
| UBD-32 | BA-002 | TBD-04, TBD-05 | BA-003, BA-004, BA-005 | BR-INV-001, BR-SAL-009, BR-FUL-002, BR-FUL-008 | RULE-INV-001, RULE-CHK-005, RULE-PUP-002 | Business Owner (STK-01) |
| UBD-33 | BA-002 | TBD-13 | BA-003, BA-004, BA-005 | BR-NOT-005 | RULE-PUP-005, RULE-PUP-012 | Business Owner (STK-01) |
| UBD-34 | BA-002 | TBD-14, TBD-15 | BA-003, BA-005 | — | — | Business Owner (STK-01) |
| UBD-35 | BA-002 | TBD-16 | BA-003, BA-005 | — | — | Business Owner (STK-01) |
| UBD-36 | BA-002 | TBD-17 | BA-003, BA-005 | — | — | Business Owner (STK-01) |
| UBD-37 | BA-002 | TBD-01, TBD-02 | BA-005 | — | — | Business Owner (STK-01) |
| UBD-38 | BA-002 | CAP-S-07, CAP-S-14 | BA-004, BA-005 | BR-CUS-011, BR-CUS-012 | RULE-CUS-011 | Business Owner (STK-01) |
| UBD-39 | BA-002 | WF-04 | BA-003, BA-005 | BR-SUP-007 | RULE-SUP-010 | Business Owner (STK-01) |
| UBD-40 | BA-002 | WF-06 | BA-003, BA-005 | BR-ORD-005 | RULE-CAN-002, RULE-CAN-007, RULE-CAN-011 | Business Owner (STK-01) |
| UBD-41 | BA-002 | RSK-17 | BA-003, BA-004, BA-005 | BR-CAT-006 to BR-CAT-008, BR-LOC-004, BR-MIG-004 | RULE-CAT-005 to RULE-CAT-007, RULE-LOC-004 | Business Owner (STK-01) |
| UBD-42 | BA-002 | CAP-A-07 | BA-003, BA-004, BA-005 | BR-SUP-005 | RULE-SUP-009 | Business Owner (STK-01) |
| UBD-43 | BA-003 | — | BA-003, BA-004, BA-005 | — | RULE-AUT-003, RULE-AUT-007, RULE-AUT-012 | Business Owner (STK-01) |
| UBD-44 | BA-003 | — | BA-003, BA-004, BA-005 | BR-RET-003, BR-SEC-002 | RULE-CAN-005, RULE-REF-001 to RULE-REF-003 | Business Owner (STK-01) |
| UBD-45 | BA-003 | — | BA-003, BA-004, BA-005 | BR-INV-008, BR-SEC-002 | RULE-INV-015, RULE-INV-017, RULE-INV-019 | Business Owner (STK-01) |
| UBD-46 | BA-003 | — | BA-003, BA-004, BA-005 | — | RULE-AUT-009, RULE-FIN-001, RULE-FIN-003, RULE-FIN-008 | Business Owner (STK-01) |
| UBD-47 | BA-003 | — | BA-003, BA-004, BA-005 | — | RULE-INV-021, RULE-PAY-015, RULE-PAY-016, RULE-PUP-003, RULE-PUP-011 | Business Owner (STK-01) |
| UBD-48 | BA-003 | — | BA-003, BA-004, BA-005 | — | — | Business Owner (STK-01) |
| UBD-49 | BA-003 | — | BA-003, BA-005 | — | — | Business Owner (STK-01) |
| UBD-50 | BA-003 | — | BA-003, BA-004, BA-005 | — | RULE-CAT-007, RULE-LOC-003, RULE-LOC-005, RULE-LOC-012 | Business Owner (STK-01) |
| UBD-51 | BA-004 | — | BA-004, BA-005 | BR-CUS-015 | — | Business Owner (STK-01) |
| UBD-52 | BA-004 | — | BA-004, BA-005 | BR-ADM-011 | RULE-AUT-002 | Business Owner (STK-01) |
| UBD-53 | BA-004 | — | BA-004, BA-005 | — | — | Business Owner (STK-01) |
| UBD-54 | BA-004 | — | BA-004, BA-005 | — | RULE-CUR-014, RULE-CUR-018, RULE-CART-009, RULE-LOC-009 | Business Owner (STK-01) |
| UBD-55 | BA-005 | — | BA-005 | — | RULE-RSV-011, RULE-RSV-016, RULE-CAN-010 | Business Owner (STK-01) |
| UBD-56 | BA-005 | — | BA-003, BA-005 | — | RULE-RSV-004, RULE-RSV-017, RULE-ORD-003, RULE-ORD-011, RULE-ORD-016 | Business Owner (STK-01) |
| UBD-57 | BA-005 | — | BA-005 | BR-PAY-009 | RULE-RSV-015, RULE-PAY-007, RULE-PAY-018 | Business Owner (STK-01) |
| UBD-58 | BA-005 | — | BA-005 | BR-SAL-013 | RULE-GST-010, RULE-CART-010, RULE-CART-011 | Business Owner (STK-01) |
| UBD-59 | BA-005 | — | BA-005 | — | RULE-CUR-017, RULE-FIN-007 | Business Owner (STK-01) |
| UBD-60 | BA-005 | — | BA-005 | — | RULE-PRM-002 to RULE-PRM-006 | Business Owner (STK-01) |
| UBD-61 | BA-002 | CON-17 | BA-001, BA-003, BA-004, BA-005 | BR-INV-014, BR-INV-016, BR-MIG-006 | RULE-INV-006, RULE-INV-019, RULE-INV-021 to RULE-INV-023, RULE-INV-025 | Business Owner (STK-01) |
| UBD-62 | BA-002 | CAP-S-14 | BA-004, BA-005 | BR-CUS-012 | RULE-CUS-011 | Business Owner (STK-01) |
| UBD-63 | BA-002 | CAP-S-21 | BA-003, BA-004, BA-005 | BR-FUL-015 | RULE-DLV-015, RULE-PUP-012 | Business Owner (STK-01) |

### 31.5 Decisions by What They Block

| Required resolution stage | Decisions | Count |
|---|---|---|
| Awaits formal approval only | UBD-01, UBD-02, UBD-05, UBD-16, UBD-17, UBD-18, UBD-24, UBD-26, UBD-30, UBD-40, UBD-51, UBD-55 | 12 |
| Blocks the affected software requirements | UBD-14, UBD-34, UBD-56 | 3 |
| Blocks implementation of the affected modules | UBD-07, UBD-08, UBD-09, UBD-10, UBD-11, UBD-15, UBD-21, UBD-22, UBD-23, UBD-25, UBD-35, UBD-53, UBD-54, UBD-57, UBD-58, UBD-59 | 16 |
| Blocks commercial launch | UBD-03, UBD-06, UBD-12, UBD-13, UBD-19, UBD-20, UBD-27, UBD-28, UBD-29, UBD-31, UBD-32, UBD-33, UBD-36, UBD-37, UBD-41, UBD-43, UBD-44, UBD-45, UBD-46, UBD-47, UBD-48, UBD-50, UBD-52, UBD-61, UBD-63 | 25 |
| Can be deferred to a later release | UBD-04, UBD-38, UBD-39, UBD-42, UBD-49, UBD-60, UBD-62 | 7 |


### 31.6 Coverage of BA-001

Every decision that BA-001 lists in its Sections 22.1 and 22.2, other than those resolved in Version 1.1, is carried into this register. There are 30 such items. BA-001 Version 1.2 shows which of them the project owner has since selected.

| BA-001 open item | Carried in this document as |
|---|---|
| TBD-01 | UBD-37 |
| TBD-02 | UBD-37 |
| TBD-03 | UBD-31 |
| TBD-04 | UBD-32 |
| TBD-05 | UBD-32 |
| TBD-06 | UBD-11 |
| TBD-07 | UBD-12 |
| TBD-08 | UBD-14 |
| TBD-09 | UBD-20, UBD-21 |
| TBD-10 | UBD-22, UBD-23 |
| TBD-11 | UBD-07, UBD-08, UBD-09 |
| TBD-12 | UBD-26 |
| TBD-13 | UBD-33 |
| TBD-14 | UBD-34 |
| TBD-15 | UBD-34 |
| TBD-16 | UBD-35 |
| TBD-17 | UBD-36 |
| OQ-01 | UBD-02, UBD-03, UBD-04, UBD-05, UBD-06 |
| OQ-03 | UBD-13 |
| OQ-07 | UBD-12 |
| OQ-08 | UBD-19 |
| OQ-10 | UBD-29 |
| OQ-12 | UBD-30 |
| OQ-13 | UBD-24 |
| OQ-14 | UBD-01 |
| OQ-15 | UBD-16 |
| OQ-16 | UBD-10 |
| OQ-17 | UBD-15 |
| OQ-18 | UBD-25 |
| OQ-19 | UBD-17, UBD-18 |

BA-001 items OQ-02, OQ-04, OQ-05, OQ-06, OQ-09, and OQ-11 were resolved in Version 1.1 and are not carried. Decisions with no TBD or OQ reference were identified during analysis; their reference column cites the BA-001 item that gave rise to them, or is empty where the decision was first raised in BA-003, BA-004, or BA-005.

---

## 32. Glossary

| Term | Meaning |
|---|---|
| Administration Dashboard | The secure internal web application used by authorized staff to run the online business. |
| AS-IS | The way the business operates today. |
| Audit log | A record of who performed important administrative actions and when. |
| Available stock | Stock that can still be sold: stock held, less stock reserved, damaged, or awaiting assessment. |
| Base pricing currency | The currency in which prices are set. For this business, USD. |
| BRD | Business Requirements Document: this document. |
| Business requirement | A statement of what the business needs to achieve, and why, without saying how. |
| Cash on delivery | Payment in cash when a delivery order is handed to the customer. |
| Customer Storefront | The public web application where customers browse, order, pay, and track purchases. |
| Exchange rate | The rate used to convert USD prices into KHR. |
| Fulfillment | Getting the goods to the customer, by home delivery or in-store pickup. |
| Goods receiving | Recording and verifying goods that arrive into stock. |
| Guest checkout | Buying without creating an account. |
| Holding period | The time for which stock is kept reserved for an unpaid order, or an order is kept for collection. Not yet decided. |
| Inventory location | The place where stock for online sale is held. One location at launch. |
| KHR | Cambodian riel. |
| MoSCoW | A prioritization method: Must Have, Should Have, Could Have, Won't Have. |
| Opening stock | The approved stock quantities with which the platform's records begin. |
| Overselling | Accepting an order for stock that is not available. |
| Pay at pickup | Payment made at the store when a pickup order is collected. |
| Point of Sale (POS) | A system for recording over-the-counter sales in a store. Outside the initial scope. |
| Reconciliation (inventory) | Comparing recorded stock with a physical count and correcting the differences. |
| Reconciliation (payment) | Matching money received and refunded against orders. |
| Registered checkout | Buying while signed in to a customer account. |
| Release 1 | The commercial launch. |
| Reservation | Stock set aside for an order that is in progress. |
| Single-vendor | A business model in which the business is the only seller on its platform. |
| SKU | Stock Keeping Unit: the unique identifier of one sellable item. |
| Stock movement | A record of one change to a stock quantity. |
| TO-BE | The way the business is intended to operate with the platform. |
| USD | United States dollar. |
| Variant | A version of a product that is sold and stocked separately, such as a size or colour. |
| Allocation transfer | A recorded, authorized movement of units between the store's stock and the online allocation. |
| Fulfillment estimate | The estimated time or date of delivery or of pickup readiness shown to the customer before the order is confirmed. Not a guarantee. |
| Online allocation | The units set aside for sale through the platform, within the single inventory location. |
| Pickup code | A unique code issued for a pickup order, which staff verify before handing the order over. |
| Selected | Chosen by the project owner at a decision checkpoint and pending formal approval by the Business Owner. |
| Sensitive operation | An operation that affects money, stock, prices, or access, for which approval and execution are separate. |

---

## 33. Document Revision History

| Version | Date | Author | Status | Description |
|---|---|---|---|---|
| 1.0 | 2026-12-06 | Business Analysis | Draft — Pending Review | Initial draft of the Business Requirements Document, derived from BA-001 Version 1.1. |
| 1.1 | 2026-12-06 | Business Analysis | Consolidated Planning Baseline — Pending Formal Business Approval | Consolidation of Version 1.0 against BA-001 Version 1.2, after Checkpoints A (business operations and inventory), B (delivery and store pickup), and C (commercial policies and release scope). **Policy changes:** separate online stock allocation with controlled transfers; reservation at order placement; a conditional 15-minute period for unpaid online orders; stock deduction at dispatch or confirmed collection; manual delivery assignment and staff confirmation; pickup code; no fixed collection deadline; cancellation by request with staff review; return management in Release 1; separate refund approval and execution; secure guest lookup; email and password registration; Khmer default; English dashboard; responsive design; accessibility target; persistent cart; published policies; Business Owner launch approval. **Requirement changes:** 12 requirements added and 46 modified (Section 14.19); none removed or superseded; BR-RET-001 and BR-RET-005 moved from Release 2 to Release 1; status Selected introduced. **Acceptance criteria:** 17 revised; BAC-35 to BAC-43 added. **Corrected:** the return release inconsistency; BR-PAY-008 no longer combines raising, approving, and recording a refund; BR-INV-014 no longer waits on an open decision; BRA-02 superseded and BRA-03 revised. **Decisions:** Section 31 became the Consolidated Business Decision Register for all five documents, covering UBD-01 to UBD-63; UBD-61 to UBD-63 are new. **Still open:** delivery pricing, the return eligibility period, tax and invoicing, payment and currency policies (deferred), and the other decisions listed in Section 31.5. **Approval:** selected by the project owner; formal approval by the Business Owner has not been given. |
