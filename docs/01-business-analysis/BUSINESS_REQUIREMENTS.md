# Business Requirements Document — Commercial E-commerce Platform

## 1. Document Information

| Field | Value |
|---|---|
| Document ID | BA-002 |
| Document Title | Business Requirements Document |
| Document Type | Business Requirements Document (BRD) |
| Version | 1.0 |
| Status | Draft — Pending Review |
| Parent Document | BA-001 Business Overview, Version 1.1 — [`BUSINESS_OVERVIEW.md`](BUSINESS_OVERVIEW.md) |
| Project Type | Commercial E-commerce Platform |
| Business Type | Existing retail business |
| Business Model | Single-Vendor Retail |
| Initial Market | Cambodia |
| Date Prepared | 2026-12-06 |
| Prepared By | Business Analysis |
| Reviewers / Approvers | TBD — to be named by the Business Owner (UBD-30) |
| File Location | `docs/01-business-analysis/BUSINESS_REQUIREMENTS.md` |
| Next Planned Document | `docs/01-business-analysis/STAKEHOLDERS.md` (not yet started) |

### 1.1 Labels Used in This Document

This document uses the labels defined in BA-001 Section 1.2: **Confirmed**, **Proposed**, **Assumption**, **TBD**, and **Resolved**. Each business requirement also carries one of three statuses.

| Requirement status | Meaning |
|---|---|
| **Confirmed** | The requirement follows directly from a decision, principle, or capability that BA-001 records as confirmed or stated by the business. |
| **Proposed** | The requirement was derived during analysis to make a confirmed need workable. It needs business approval. |
| **Pending Decision** | The need is real, but the requirement cannot be fully defined until an unresolved business decision is made. The decision is named in the Dependencies column. |

### 1.2 Reference Identifiers

Identifiers from BA-001 are used unchanged. This document adds the following.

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
| `UBD-` | Unresolved business decision | [31](#31-unresolved-business-decisions) |

Requirement identifiers are stable. A requirement that is withdrawn keeps its identifier and is marked withdrawn; identifiers are not reused.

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
31. [Unresolved Business Decisions](#31-unresolved-business-decisions)
32. [Glossary](#32-glossary)
33. [Document Revision History](#33-document-revision-history)

---

## 3. Executive Summary

An existing retail business in Cambodia is adding an online sales channel. This document states what the business needs that channel to achieve, and why. It contains **168 business requirements** in 16 categories, each with a stable identifier, a priority, a target release, a proposed owner, a source in BA-001, and an observable acceptance criterion.

The requirements rest on the decisions approved in BA-001 Version 1.1: a single-vendor business selling general products across multiple categories; a storefront in Khmer and English; prices set in USD with KHR converted from USD; guest and registered checkout; home delivery paid online or in cash on delivery; in-store pickup paid online or at pickup; a single inventory location at launch; and no Point of Sale within the initial scope.

Three points deserve the reader's attention.

1. **Stock shared with the physical store is the main launch risk.** POS is outside the platform, yet the store may sell the same stock over the counter. Unless the business approves a way to keep the two in step, the platform will offer stock that has already been sold. This is recorded as a launch-critical unresolved decision (UBD-01). Three possible approaches are set out in [Section 26.2](#262-stock-shared-with-the-physical-store); none has been selected.
2. **Current operations are undocumented.** Nothing is yet known about how the business manages products, stock, sales, payments, suppliers, or customers today. Nothing has been assumed. [Section 10](#10-current-state-analysis-as-is) lists the information to be collected. Until it is, the size of the transition, including any data migration, cannot be estimated.
3. **Several requirements wait on decisions.** 11 requirements are marked Pending Decision, and a further 60 are Proposed and need approval. 5 unresolved decisions are classified launch-critical ([Section 31](#31-unresolved-business-decisions)).

Of the 168 requirements, 153 are targeted at Release 1, the commercial launch. That scope includes the eight operational controls the project owner approved for launch: basic order cancellation, basic refund management, staff roles and permissions, administrative audit logs, inventory movement tracking, basic goods receiving, order-related customer notifications, and basic customer support processes.

This document does not authorize implementation.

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

The official business name, the platform name, the specific product categories, and the store and pickup locations have not been provided (UBD-37, UBD-31, UBD-32).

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
| 8 | Stock shared with the physical store | BR-INV-014, BR-INV-012 |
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
| OBJ-01 | Launch a commercial online sales channel | 18 |
| OBJ-02 | Support local buying preferences | 23 |
| OBJ-03 | Protect inventory accuracy | 32 |
| OBJ-04 | Protect financial accuracy | 37 |
| OBJ-05 | Run fulfillment reliably | 40 |
| OBJ-06 | Control and account for staff activity | 28 |
| OBJ-07 | Give the business visibility | 18 |
| OBJ-08 | Build for staged growth | 13 |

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
        A[Online orders] --> B[Home delivery]
        A --> C[In-store pickup]
    end
    subgraph OUT[Outside the platform]
        D[Over-the-counter sales<br/>in the physical store]
    end
    S[(Stock the business holds)] --> A
    S -.->|May draw on the same stock| D
    D -.->|How this is reflected online<br/>is undecided: UBD-01| S
```

The boundary is confirmed. What crosses it is not: how store sales reduce the stock that the platform offers is a launch-critical unresolved decision.

---

## 9. Existing Business Operations

### 9.1 What Is Known

Only the following is established about the existing business. Each item comes from a confirmed decision.

| Fact | Source |
|---|---|
| The business is an existing retail business. | DEC-01 |
| It sells physical general products across multiple categories. | DEC-03 |
| It operates in Cambodia. | DEC-04 |
| It has physical store sales, which stay outside the platform. | DEC-14 |
| It is the only seller of its products. | DEC-02, DEC-16 |

### 9.2 What Is Not Known

Everything else about current operations is unknown. In particular, **no assumption has been made** about whether the business currently uses spreadsheets, paper records, POS software, accounting software, or any other system, or about how many stores, staff, products, or suppliers it has.

The information to be collected is listed in [Section 10](#10-current-state-analysis-as-is). Collecting it is a business dependency (DEP-01) and should begin with the stakeholder analysis.

---

## 10. Current-State Analysis (AS-IS)

The current state has **not** been analyzed, because the information is not available. This section is therefore a discovery register: it states what must be found out, why, and which requirements depend on it. Every item has the status **Requires stakeholder discovery**.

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

---

## 11. Future-State Analysis (TO-BE)

The future state is **Proposed**. It describes the intended operating model once the platform is in use. It is consistent with the confirmed decisions but does not decide any open policy.

### 11.1 Future Operating Model

```mermaid
flowchart TB
    CUS([Customers<br/>guest or registered]) -->|Browse and order<br/>Khmer or English · USD or KHR| SF[Customer Storefront]
    SF --> ORD[Orders]
    ORD --> PAY[Payment<br/>online · cash on delivery · at pickup]
    ORD --> RES[Stock reserved at the<br/>single inventory location]
    RES --> FUL{Fulfillment}
    FUL -->|Home delivery| DEL[Prepared, packed, assigned, delivered]
    FUL -->|In-store pickup| PIC[Prepared, ready, verified, collected]
    DEL --> DONE[Order completed]
    PIC --> DONE
    ORD -.-> NOTE[Customer notifications]
    STAFF([Authorized staff<br/>by role]) --> AD[Administration Dashboard]
    AD --> ORD
    AD --> INV[Stock: receiving, adjustment,<br/>reconciliation, movement history]
    AD --> RPT[Reports and reconciliation]
    AD --> AUD[Audit record]
    INV --> RES
```

### 11.2 Elements of the Future State

| Element | Future state | Requirements |
|---|---|---|
| Centralized online product catalog | One authoritative record of each product, organized by category, with variants, images, and bilingual information, published under staff control. | BR-CAT |
| Digital inventory management | Stock at a single location is recorded per SKU, with held, reserved, and available quantities known at all times. | BR-INV-001 to BR-INV-005 |
| Online customer ordering | Customers order online at any time, with prices and availability decided by the business's own records. | BR-SAL, BR-ORD |
| Guest and registered checkout | Customers buy with or without an account. Guests can still follow their order. | BR-CUS-001, BR-CUS-002, BR-CUS-008 |
| Digital payment and order tracking | Payments are verified and recorded against orders. Customers and staff see order, payment, and fulfillment states separately. | BR-PAY, BR-ORD-004 |
| Delivery and pickup management | Each order is taken through defined steps to confirmed delivery or confirmed collection, with exceptions handled. | BR-FUL |
| Centralized administration | Staff run the online business from one application. | BR-ADM |
| Traceable inventory movements | Every stock change is recorded with its reason and the person or order behind it. | BR-INV-006, BR-INV-013 |
| Controlled staff access | Staff can do only what their role allows, and important actions are recorded. | BR-SEC |
| Business reporting | The owner and managers obtain essential reports directly. | BR-RPT |
| Customer communication | Customers are told what is happening to their order, in their language. | BR-NOT, BR-CUS-007 |
| Reliable financial and operational records | Payments, refunds, and stock can be reconciled, and past orders keep the values that applied. | BR-PAY-010, BR-PAY-011, BR-ORD-007, BR-CUR-006 |

### 11.3 What the Future State Does Not Include

The future state does not include recording over-the-counter sales. The business will therefore operate two sales activities side by side: online orders within the platform, and store sales outside it. The future state is complete only when the business has approved how the two share stock (UBD-01).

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
| GAP-05 | Managed delivery and pickup of online orders | No delivery model, service area, pricing, or pickup procedure has been decided. | BR-FUL, UBD-12 to UBD-14, UBD-17, UBD-18 |
| GAP-06 | Stock reserved against online orders | No reservation of stock for online orders exists. | BR-INV-003 to BR-INV-005 |
| GAP-07 | Store sales reflected in online availability | No approach has been approved. | BR-INV-014, UBD-01 |
| GAP-08 | Order-related customer notifications | No channel or provider has been selected. | BR-NOT, UBD-25 |
| GAP-09 | Role-based staff access and audit records on the platform | Roles and responsibilities for the platform have not been assigned. | BR-SEC, UBD-27 |
| GAP-10 | Published policies for returns, refunds, delivery, and tax | The policies have not been decided. | BR-RET-002, UBD-20 to UBD-23 |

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

---

## 13. Stakeholder Overview

The stakeholders are those of BA-001 Section 9. Detailed stakeholder analysis belongs to the next planned document and is not attempted here.

Each business requirement names a **proposed** owner: the stakeholder role best placed to confirm that the requirement is met. **No ownership has been formally assigned.** All owners in this document are proposals for the Business Owner to confirm.

| ID | Stakeholder | Interest in these requirements | Requirements proposed to own |
|---|---|---|---|
| STK-01 | Business Owner | Commercial viability, safe launch, approval of policies and scope. | 30: BR-CAT (1), BR-INV (2), BR-CUS (5), BR-SAL (3), BR-CUR (3), BR-LOC (4), BR-ADM (1), BR-SEC (2), BR-RPT (3), BR-MIG (6) |
| STK-02 | Administrator | A secure, controlled platform; catalog and staff administration. | 20: BR-CAT (7), BR-CUS (1), BR-LOC (2), BR-ADM (4), BR-SEC (4), BR-MIG (2) |
| STK-03 | Inventory Manager | Accurate, traceable stock. | 31: BR-CAT (2), BR-INV (13), BR-SAL (1), BR-RET (2), BR-SUP (6), BR-ADM (1), BR-SEC (1), BR-RPT (2), BR-MIG (3) |
| STK-04 | Order Manager | Orders that move reliably from confirmation to completion. | 36: BR-CUS (1), BR-SAL (6), BR-ORD (9), BR-FUL (14), BR-LOC (1), BR-ADM (2), BR-NOT (1), BR-RPT (2) |
| STK-05 | Accountant | Precise, reconcilable financial records. | 33: BR-SAL (2), BR-ORD (1), BR-PAY (12), BR-CUR (6), BR-RET (4), BR-SUP (1), BR-LOC (1), BR-ADM (1), BR-SEC (2), BR-RPT (3) |
| STK-06 | Customer Support Representative | The means to help customers quickly and consistently. | 18: BR-CUS (6), BR-RET (2), BR-LOC (1), BR-ADM (1), BR-SEC (1), BR-NOT (7) |
| STK-07 | Delivery Personnel | Clear assignments and simple recording of delivery and cash collected. | None proposed; affected by BR-FUL and BR-PAY-012 |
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
| Source | The BA-001 identifiers the requirement derives from. Where BA-001 gives no identifier, the section is cited. |
| Acceptance Criteria | The observable business outcome that shows the requirement is met. |
| Dependencies | Related requirements and unresolved decisions (`UBD-`). |
| Status | Confirmed, Proposed, or Pending Decision (see [Section 1.1](#11-labels-used-in-this-document)). |

Requirements say **what** the business needs. They do not say how the platform provides it. Where a requirement depends on a policy the business has not decided, the requirement states the need and names the decision; it does not supply the policy.

### 14.2 Summary

| Category | Name | Requirements |
|---|---|---|
| BR-CAT | Product Catalog | 10 |
| BR-INV | Inventory Management | 15 |
| BR-CUS | Customer Management | 13 |
| BR-SAL | Sales and Checkout | 12 |
| BR-ORD | Order Management | 10 |
| BR-PAY | Payment Management | 12 |
| BR-CUR | Currency Management | 9 |
| BR-FUL | Fulfillment | 14 |
| BR-RET | Returns and Refunds | 8 |
| BR-SUP | Suppliers and Procurement | 7 |
| BR-LOC | Localization | 9 |
| BR-ADM | Administration | 10 |
| BR-SEC | Business Security and Governance | 10 |
| BR-NOT | Notifications | 8 |
| BR-RPT | Business Reporting | 10 |
| BR-MIG | Business Transition and Migration | 11 |
| | **Total** | **168** |

### 14.3 BR-CAT — Product Catalog

No catalog or merchandising role exists among the BA-001 stakeholders. The Administrator is proposed as owner until the stakeholder analysis assigns one.

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-CAT-001 | Centralized Product Information | The business must hold one authoritative record of each product it sells online, maintained in one place. | Conflicting product records cause wrong prices, wrong descriptions, and customer disputes. | Must Have | R1 | Administrator (STK-02) | CAP-A-02, CAP-S-02, BP-01 | Each product sold online has exactly one record, and the storefront shows what that record holds. | BR-MIG-001 | Confirmed |
| BR-CAT-002 | Multiple Product Categories | Products must be organized into categories that customers can browse, across the range of general products the business sells. | The business sells across multiple categories, and customers need a way to navigate them. | Must Have | R1 | Administrator (STK-02) | DEC-03, CAP-S-04, CAP-A-02 | Every published product belongs to at least one category and can be reached by browsing. | UBD-31 | Confirmed |
| BR-CAT-003 | Product Variants | A product must be able to have variants, each sold and stocked separately. | Customers choose between versions of a product, and the business must price and stock each one. | Must Have | R1 | Administrator (STK-02) | BP-02, CAP-S-05, CAP-A-03 | A customer can choose a variant, and each variant has its own price and stock. | UBD-31 | Confirmed |
| BR-CAT-004 | Unique Product Identification | Every sellable item must carry a unique SKU. | Stock, orders, and reports depend on identifying each item without ambiguity. | Must Have | R1 | Inventory Manager (STK-03) | BP-02, CAP-A-03, ASM-06, RSK-18 | No two sellable items share a SKU. | UBD-06, BR-MIG-004 | Confirmed |
| BR-CAT-005 | Product Availability | Customers must be shown whether a product can currently be bought, based on the business's own stock record. | Showing unavailable products as available leads to cancelled orders. | Must Have | R1 | Inventory Manager (STK-03) | BP-01, BP-03, CAP-S-05 | A product with no available stock cannot be ordered. | BR-INV-003 | Confirmed |
| BR-CAT-006 | Product Images | Products must be presented to customers with images. | Online customers cannot inspect a product; images support the buying decision. | Must Have | R1 | Administrator (STK-02) | CAP-S-05, CAP-A-02, RSK-17 | Every published product displays at least one image. | UBD-41 | Proposed |
| BR-CAT-007 | Product Visibility and Publication | Staff must control which products are visible to customers, and when. | A product must not be offered before its information, price, and stock are ready. | Must Have | R1 | Administrator (STK-02) | CAP-A-02, BP-15 | A product that is not published cannot be found or bought by customers. | UBD-41 | Proposed |
| BR-CAT-008 | Bilingual Product Information | Customer-facing product information must be available in Khmer and English. | The storefront serves customers in both languages. | Must Have | R1 | Administrator (STK-02) | DEC-06, CAP-S-19, ASM-12 | A customer sees product names and descriptions in the language they have chosen. | BR-LOC-004, UBD-41 | Confirmed |
| BR-CAT-009 | Product Search and Filtering | Customers must be able to find products by searching and by narrowing results. | Across many categories, browsing alone is not enough to find a product. | Should Have | R1 | Administrator (STK-02) | CAP-S-03 | A customer can find a known product by searching for it in either storefront language. | BR-CAT-008 | Confirmed |
| BR-CAT-010 | AI-Powered Product Recommendations | The business may later suggest relevant products to customers automatically. | Supports growth once the core operation is stable. | Won't Have | R3 | Business Owner (STK-01) | BA-001 §17.2 | Not part of the commercial launch. To be defined if approved. | — | Confirmed |

### 14.4 BR-INV — Inventory Management

BR-INV-014 is the requirement behind the launch-critical decision on stock sold in the physical store. It cannot be fully defined until that decision is made (Section 26.2).

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-INV-001 | Single Inventory Location | All stock sold through the platform must be held and managed at one inventory location at launch. | The business approved a single location for launch, which keeps stock control simple. | Must Have | R1 | Inventory Manager (STK-03) | DEC-05, CON-11 | Every stock quantity in the platform belongs to the one inventory location. | UBD-32 | Confirmed |
| BR-INV-002 | Accurate Stock Quantities | The recorded stock quantity of each SKU must match the physical quantity the business holds for online sale. | Every availability decision depends on this figure. | Must Have | R1 | Inventory Manager (STK-03) | BP-03, CAP-A-04, RSK-16 | A physical count of sampled SKUs matches the recorded quantities, or the differences are explained and corrected. | UBD-01, BR-INV-012 | Confirmed |
| BR-INV-003 | Available and Reserved Inventory | The business must be able to tell stock that can still be sold from stock already committed to orders. | Committed stock must not be sold twice. | Must Have | R1 | Inventory Manager (STK-03) | BP-04, CAP-A-04 | For each SKU, staff can see the quantity held, the quantity reserved, and the quantity available. | — | Confirmed |
| BR-INV-004 | Inventory Reservations | Stock must be reserved for an order when the order is placed and held until the order is fulfilled, cancelled, or expires. | An order in progress must be sure of its stock, and abandoned orders must not lock stock. | Must Have | R1 | Inventory Manager (STK-03) | BP-04, BP-05 | Placing an order reduces the available quantity; cancelling it or letting it expire restores it. | UBD-15 | Confirmed |
| BR-INV-005 | Prevention of Overselling | The business must never accept an order for more stock than is available. | Selling unavailable stock leads to cancellations, refunds, and loss of trust. | Must Have | R1 | Inventory Manager (STK-03) | BP-03, RSK-02 | When two customers try to buy the last unit, only one order is accepted. | BR-INV-003, UBD-01 | Confirmed |
| BR-INV-006 | Stock Movement History | Every change to a stock quantity must be recorded with what changed, by how much, why, when, and by whom. | The business must be able to explain every change in stock. | Must Have | R1 | Inventory Manager (STK-03) | BP-12, CAP-A-05, DEC-22 | For any SKU, staff can list every movement between two dates, and the movements account for the change in quantity. | — | Confirmed |
| BR-INV-007 | Goods Receiving | Staff must be able to record goods received into stock after verifying their quantity and condition. | Stock must enter the platform in a controlled way from the first day of trading. | Must Have | R1 | Inventory Manager (STK-03) | DEC-23, CAP-A-08, WF-04 | Received goods increase stock only after staff record and verify them, and each receipt leaves a movement record. | BR-SUP-002 | Confirmed |
| BR-INV-008 | Inventory Adjustments | Authorized staff must be able to correct a stock quantity, stating the reason. | Counting errors, loss, and breakage happen; corrections must be controlled and visible. | Must Have | R1 | Inventory Manager (STK-03) | BP-12, BP-15, CAP-A-04 | Every adjustment shows its reason and the staff member who made it. | BR-SEC-009 | Proposed |
| BR-INV-009 | Damaged Inventory | Damaged stock must be recorded separately and must not be available for sale. | Customers must not receive damaged goods. | Must Have | R1 | Inventory Manager (STK-03) | BP-13 | Stock recorded as damaged cannot be ordered by customers. | — | Confirmed |
| BR-INV-010 | Returned Inventory | Returned products must be held apart from sellable stock until staff have assessed them. | A returned product may not be fit for resale. | Must Have | R1 | Inventory Manager (STK-03) | BP-13, WF-05 | A returned item becomes available for sale only after staff decide it is fit for resale. | BR-RET-006 | Confirmed |
| BR-INV-011 | Low-Stock Monitoring | Staff must be able to see which products are running low. | Timely replenishment avoids lost sales. | Should Have | R1 | Inventory Manager (STK-03) | CAP-A-04, WF-04 | Staff can list the SKUs at or below a level the business sets. | — | Proposed |
| BR-INV-012 | Inventory Reconciliation | The business must be able to compare recorded stock with a physical count and correct the differences in a controlled way. | Records drift from reality, especially while the store also sells over the counter. | Must Have | R1 | Inventory Manager (STK-03) | BP-12, RSK-15, RSK-16 | After a count, differences are listed, approved, and corrected through recorded adjustments. | UBD-01, BR-INV-008 | Proposed |
| BR-INV-013 | Accountability for Inventory Changes | Every inventory change must be attributable to a named staff member or to an identified order. | Unattributed stock changes cannot be investigated. | Must Have | R1 | Inventory Manager (STK-03) | BP-12, BP-16, DEC-21 | No stock movement exists without an identified staff member or order behind it. | BR-SEC-006 | Confirmed |
| BR-INV-014 | Physical Retail Stock Alignment | Stock sold over the counter in the physical store must be reflected in the stock the platform offers online, by a method the business approves. | POS is outside the platform, yet store sales may reduce the same stock. | Must Have | R1 | Business Owner (STK-01) | DEC-14, DEC-15, RSK-15, OQ-14, ASM-10 | An approved method is operating at launch, and a stock count shows that online availability reflects store sales within the tolerance the business sets. | UBD-01 | Pending Decision |
| BR-INV-015 | Multiple Inventory Locations | The business may later hold and fulfill stock from more than one location. | Supports growth beyond a single location. | Won't Have | R3 | Business Owner (STK-01) | DEC-05, BA-001 §17.2 | Not part of the commercial launch. To be defined if approved. | — | Confirmed |

### 14.5 BR-CUS — Customer Management

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-CUS-001 | Registered Customer Accounts | Customers must be able to create an account and sign in to it. | Returning customers benefit from saved details and a record of their orders. | Must Have | R1 | Administrator (STK-02) | DEC-10, CAP-S-01 | A customer can register, sign in, and place an order under the account. | — | Confirmed |
| BR-CUS-002 | Guest Customer Purchasing | Customers must be able to buy without creating an account. | Requiring an account turns away customers who want to buy once and quickly. | Must Have | R1 | Business Owner (STK-01) | DEC-10, CAP-S-17 | A customer can place an order without registering or signing in. | — | Confirmed |
| BR-CUS-003 | Customer Contact Information | The business must hold the contact details needed to fulfill and support each order, for guests and registered customers alike. | Delivery, pickup, and notifications all depend on reaching the customer. | Must Have | R1 | Customer Support Representative (STK-06) | CAP-S-16, CAP-A-13, DEC-24 | Every order carries contact details sufficient to deliver it or to announce that it is ready for pickup. | UBD-25 | Proposed |
| BR-CUS-004 | Customer Order History | Registered customers must be able to see their past orders. | Customers expect to check what they bought and when. | Should Have | R1 | Customer Support Representative (STK-06) | CAP-S-12 | A signed-in customer sees a list of their own orders and no one else's. | BR-CUS-001 | Proposed |
| BR-CUS-005 | Customer Privacy | Customer personal information must be collected only as needed, used only for the business's legitimate purposes, and seen only by those entitled to see it. | Customers trust the business with personal details; misuse harms them and the business. | Must Have | R1 | Business Owner (STK-01) | BP-15, CON-09, RSK-11 | Staff without a need cannot view customer personal information, and customers see only their own. | UBD-29 | Confirmed |
| BR-CUS-006 | Address Management | Customers must be able to give a delivery address suited to Cambodia, and registered customers must be able to save addresses. | Home delivery depends on a usable address. | Must Have | R1 | Order Manager (STK-04) | CAP-S-09, WF-02 | A delivery order carries an address the delivery party can use, and a registered customer can reuse a saved address. | BR-LOC-007, UBD-13 | Proposed |
| BR-CUS-007 | Customer Communication | The business must be able to contact customers about their orders in the customer's chosen language. | Customers need to know what is happening to their order. | Must Have | R1 | Customer Support Representative (STK-06) | CAP-S-15, DEC-24, DEC-06 | A customer who ordered in Khmer or English receives order messages in that language. | UBD-25 | Confirmed |
| BR-CUS-008 | Secure Guest Order Lookup | A guest must be able to check their own order, and nobody else's. | Guests have no account, yet still need to follow their order without exposing it to others. | Must Have | R1 | Customer Support Representative (STK-06) | CAP-S-18, DEC-10, RSK-20, OQ-15 | A guest can view their order after the approved check, and the same check fails for someone who lacks the required details. | UBD-16 | Pending Decision |
| BR-CUS-009 | Customer Support | Customers must have a way to get help with an order, and staff must be able to find the customer and order and record what was done. | Customers will need help from the first order. | Must Have | R1 | Customer Support Representative (STK-06) | DEC-25, CAP-A-22 | Support staff can find any order from the details a customer gives, and each enquiry leaves a record of its outcome. | UBD-26 | Confirmed |
| BR-CUS-010 | Customer Profile Management | Registered customers must be able to keep their own details up to date. | Out-of-date contact details cause failed deliveries and missed notifications. | Should Have | R1 | Customer Support Representative (STK-06) | CAP-S-16 | A signed-in customer can change their own contact details. | BR-CUS-001 | Proposed |
| BR-CUS-011 | Wishlist | Customers may save products they are interested in for later. | Encourages return visits; not needed to trade. | Could Have | R2 | Business Owner (STK-01) | CAP-S-07 | A registered customer can save a product and find it again later. | UBD-38 | Proposed |
| BR-CUS-012 | Product Ratings and Reviews | Customers may rate and review products they have bought. | Reviews help other customers decide, but require moderation effort. | Could Have | R2 | Business Owner (STK-01) | CAP-S-14 | A customer who bought a product can rate it, and the business controls what is published. | UBD-38 | Proposed |
| BR-CUS-013 | Customer Loyalty Programme | The business may later reward repeat customers. | Supports growth once the core operation is stable. | Won't Have | R3 | Business Owner (STK-01) | BA-001 §17.2 | Not part of the commercial launch. To be defined if approved. | — | Confirmed |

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
| BR-SAL-008 | Transparent Order Totals | Before confirming, the customer must see the full amount to pay, what it is made up of, and its currency. | Unexpected charges cause abandoned orders and disputes. | Must Have | R1 | Accountant (STK-05) | BP-11, WF-01, CAP-S-20 | The total shown before confirmation equals the total on the confirmed order, with every charge itemized. | UBD-14, UBD-22 | Confirmed |
| BR-SAL-009 | Delivery and Pickup Selection | The customer must be able to choose home delivery or in-store pickup for each order. | Confirmed fulfillment methods. | Must Have | R1 | Order Manager (STK-04) | DEC-11, CAP-S-11 | At checkout the customer chooses one of the two methods, and the order records the choice. | UBD-13, UBD-32 | Confirmed |
| BR-SAL-010 | Payment Method Selection | The customer must be offered the payment methods approved for the chosen fulfillment method, and no others. | Cash on delivery applies to delivery; payment at pickup applies to pickup. | Must Have | R1 | Accountant (STK-05) | DEC-12, DEC-13, CAP-S-10 | A delivery order offers online payment or cash on delivery; a pickup order offers online payment or payment at pickup. | UBD-11 | Confirmed |
| BR-SAL-011 | Protection Against Duplicate Orders | One purchase attempt must not create more than one order. | Repeated submission must not lead to duplicate orders, reservations, or charges. | Must Have | R1 | Order Manager (STK-04) | BP-09 | Submitting the same checkout more than once results in a single order. | — | Proposed |
| BR-SAL-012 | Promotions and Discounts | The business must be able to offer promotional prices and discounts. | Supports sales campaigns; not needed to begin trading. | Should Have | R2 | Business Owner (STK-01) | CAP-A-14 | Authorized staff can define an offer, and qualifying orders show the discount in their total. | — | Proposed |

### 14.7 BR-ORD — Order Management

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-ORD-001 | Order Creation | An order must be created only when the customer confirms it and its prices and stock have been verified. | An order is a commitment by the business and must rest on verified facts. | Must Have | R1 | Order Manager (STK-04) | BP-01, WF-01, CAP-A-09 | No order exists whose items were unavailable or wrongly priced when it was placed. | BR-SAL-005, BR-SAL-006 | Confirmed |
| BR-ORD-002 | Order Identification | Every order must have a unique reference that customers and staff can quote. | Support, fulfillment, and reconciliation all need to refer to one specific order. | Must Have | R1 | Order Manager (STK-04) | CAP-A-09 | No two orders share a reference, and staff can find an order from its reference. | — | Proposed |
| BR-ORD-003 | Order Lifecycle Management | Every order must move through defined stages from confirmation to completion or cancellation, and staff must be able to progress it. | Staff need to know what each order is waiting for. | Must Have | R1 | Order Manager (STK-04) | BP-07, CAP-A-09 | At any time staff can tell what stage an order is at and what happens next. | — | Confirmed |
| BR-ORD-004 | Order Status Tracking | Customers and staff must be able to see the current state of an order, its payment, and its fulfillment. | The three advance separately and each answers a different question. | Must Have | R1 | Order Manager (STK-04) | BP-07, CAP-S-13 | A cash-on-delivery order can be seen as dispatched and not yet paid at the same time. | — | Confirmed |
| BR-ORD-005 | Order Cancellation | An order must be cancellable under approved conditions, releasing its stock and raising a refund where payment was received. | Orders that cannot or should not be fulfilled must be closed in a controlled way. | Must Have | R1 | Order Manager (STK-04) | DEC-18, CAP-A-20, WF-06, BP-05 | A cancelled order no longer holds stock, shows who cancelled it and why, and leads to a refund if it was paid. | UBD-40, BR-PAY-008 | Confirmed |
| BR-ORD-006 | Order History | The business must keep every order, including completed and cancelled orders, and be able to retrieve it. | Past orders are needed for support, accounting, and disputes. | Must Have | R1 | Order Manager (STK-04) | BP-06, CAP-A-09 | Staff can retrieve any past order with its full details. | UBD-29 | Confirmed |
| BR-ORD-007 | Order Information Preservation | An order must keep the product, price, currency, and exchange rate that applied when it was placed. | Later changes to products or prices must not rewrite what was bought. | Must Have | R1 | Accountant (STK-05) | BP-06, BP-11 | After a product's price or name changes, earlier orders still show the original values. | BR-CUR-006 | Confirmed |
| BR-ORD-008 | Order Fulfillment | Every confirmed order must be fulfilled by the method the customer chose. | The customer has been promised delivery or pickup. | Must Have | R1 | Order Manager (STK-04) | WF-02, WF-03, DEC-11 | Every confirmed order ends as delivered, collected, or cancelled; none is left without an outcome. | — | Confirmed |
| BR-ORD-009 | Order Completion | An order must be treated as complete only when the customer has the goods and payment has been received. | Completing an order early hides unfinished work and unpaid amounts. | Must Have | R1 | Order Manager (STK-04) | BP-14, WF-01 | No order is complete while goods remain with the business or payment remains outstanding. | — | Confirmed |
| BR-ORD-010 | Order Exception Handling | Orders that cannot proceed normally must be identifiable and resolved by responsible staff, with a record of what was done. | Stock shortfalls found at picking, unreachable customers, and payment discrepancies must not be lost. | Should Have | R1 | Order Manager (STK-04) | WF-02, WF-03, RSK-07 | Staff can list orders needing attention, and each shows how it was resolved. | UBD-19, UBD-18 | Proposed |

### 14.8 BR-PAY — Payment Management

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-PAY-001 | Online Payment | Customers must be able to pay for an order online. | Confirmed payment method for delivery and pickup orders. | Must Have | R1 | Accountant (STK-05) | DEC-12, DEC-13, CAP-S-10 | A customer can pay online for a delivery order and for a pickup order. | UBD-11, UBD-10 | Confirmed |
| BR-PAY-002 | Cash on Delivery | Customers must be able to pay in cash when a delivery order is handed over. | Confirmed payment method for delivery orders. | Must Have | R1 | Accountant (STK-05) | DEC-12, WF-02 | A delivery order can be placed without prior payment and is recorded as paid once cash is collected. | UBD-19 | Confirmed |
| BR-PAY-003 | Pay at Pickup | Customers must be able to pay when they collect a pickup order. | Confirmed payment method for pickup orders. | Must Have | R1 | Accountant (STK-05) | DEC-13, WF-03 | A pickup order can be placed without prior payment, and goods are handed over only once payment is recorded. | UBD-18 | Confirmed |
| BR-PAY-004 | Payment Verification | An online payment must be treated as successful only after it has been verified. | Goods must not be released against an unconfirmed payment. | Must Have | R1 | Accountant (STK-05) | BP-08 | An order whose online payment has not been verified is never shown as paid. | UBD-11 | Confirmed |
| BR-PAY-005 | Payment Transaction Tracking | Every payment attempt and its outcome must be recorded against its order. | The business must be able to answer what happened to any payment. | Must Have | R1 | Accountant (STK-05) | CAP-A-10, BP-09 | For any order, staff can see each payment attempt, its outcome, and when it happened. | — | Confirmed |
| BR-PAY-006 | Payment Status Management | The payment state of an order must be managed separately from its order and fulfillment states. | Payment and fulfillment do not advance together. | Must Have | R1 | Accountant (STK-05) | BP-07 | Staff can see whether an order is unpaid, paid, or refunded regardless of where its goods are. | — | Confirmed |
| BR-PAY-007 | Duplicate Payment Prevention | A customer must not be charged more than once for the same order. | Double charging harms customers and creates refund work. | Must Have | R1 | Accountant (STK-05) | BP-09, RSK-03 | Repeating a payment attempt for an order that is already paid does not take a second payment. | UBD-11 | Confirmed |
| BR-PAY-008 | Refund Management | Authorized staff must be able to raise, approve, and record a refund against a payment. | Once payments are accepted, the business needs a controlled way to return money. | Must Have | R1 | Accountant (STK-05) | DEC-19, CAP-A-10, WF-05 | A refund is recorded against the order and payment it relates to, with who approved it. | UBD-21, UBD-11 | Confirmed |
| BR-PAY-009 | Failed Payment Handling | When an online payment fails or is abandoned, the customer must be told, the order must not be treated as paid, and its stock must be released under the reservation policy. | Failed payments must not leave orders or stock in an uncertain state. | Must Have | R1 | Accountant (STK-05) | BP-08, BP-05 | An order with a failed payment shows as unpaid, and its stock returns to available when the holding period ends. | UBD-15 | Proposed |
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
| BR-FUL-001 | Home Delivery | The business must be able to deliver orders to the customer's address. | Confirmed fulfillment method. | Must Have | R1 | Order Manager (STK-04) | DEC-11, WF-02 | A delivery order reaches the customer at the address given and is confirmed as delivered. | UBD-12, UBD-13 | Confirmed |
| BR-FUL-002 | In-Store Pickup | The business must be able to hand orders to customers at a pickup location. | Confirmed fulfillment method. | Must Have | R1 | Order Manager (STK-04) | DEC-11, WF-03 | A pickup order is collected by the customer at the location they chose. | UBD-32 | Confirmed |
| BR-FUL-003 | Delivery Preparation | Staff must be able to see which delivery orders are ready to prepare and to record that the items have been picked. | Preparation is the first point at which a stock shortfall can be found. | Must Have | R1 | Order Manager (STK-04) | WF-02, CAP-A-11 | Staff can list delivery orders awaiting preparation and mark each as picked. | — | Confirmed |
| BR-FUL-004 | Packaging | The business must know whether an order has been packed and is ready to leave. | Dispatch must not be attempted for an order that is not packed. | Should Have | R1 | Order Manager (STK-04) | WF-02 | Staff can tell which prepared orders are packed. | — | Proposed |
| BR-FUL-005 | Delivery Assignment | Each delivery order must be assigned to a delivery party responsible for it. | Someone must be accountable for each parcel and any cash collected. | Must Have | R1 | Order Manager (STK-04) | WF-02, CAP-A-11, TBD-07 | Every dispatched order shows who is delivering it. | UBD-12 | Proposed |
| BR-FUL-006 | Delivery Status Tracking | Staff and customers must be able to see how far a delivery has progressed. | Customers ask where their order is; staff need to see deliveries at risk. | Should Have | R1 | Order Manager (STK-04) | CAP-A-11, CAP-S-13 | The current delivery stage of an order is visible to staff and to its customer. | UBD-12 | Confirmed |
| BR-FUL-007 | Delivery Confirmation | A delivery must be confirmed before the order is treated as delivered. | An unconfirmed delivery may not have happened. | Must Have | R1 | Order Manager (STK-04) | WF-02, BP-07 | No order shows as delivered without a recorded confirmation of who confirmed it and when. | UBD-12 | Confirmed |
| BR-FUL-008 | Pickup Preparation | Staff must be able to prepare a pickup order and set it aside for collection. | The order must be ready and findable when the customer arrives. | Must Have | R1 | Order Manager (STK-04) | WF-03, CAP-A-12 | Staff can list pickup orders awaiting preparation and mark each as ready. | UBD-32 | Confirmed |
| BR-FUL-009 | Ready-for-Pickup Notification | The customer must be told when a pickup order is ready to collect. | Customers must not travel to the store before the order is ready. | Must Have | R1 | Order Manager (STK-04) | WF-03, DEC-24 | Marking an order ready results in the customer being notified. | UBD-25 | Confirmed |
| BR-FUL-010 | Customer Pickup Verification | Staff must confirm that the person collecting is entitled to the order before handing it over. | Goods must not be given to the wrong person. | Must Have | R1 | Order Manager (STK-04) | WF-03, BP-14, OQ-19 | An order cannot be recorded as collected without the approved verification having been recorded. | UBD-17 | Pending Decision |
| BR-FUL-011 | Pickup Completion | A pickup order must be completed only after collection has been confirmed. | An order is not complete while the goods are still in the store. | Must Have | R1 | Order Manager (STK-04) | BP-14, WF-03 | No pickup order is complete without a recorded collection. | BR-PAY-003 | Confirmed |
| BR-FUL-012 | Failed Delivery Handling | A delivery that does not succeed must be recorded and resolved under an approved procedure, including what happens to the goods and any payment. | Failed and refused deliveries tie up stock and cost money. | Must Have | R1 | Order Manager (STK-04) | WF-02, RSK-07, RSK-05, OQ-08 | Each failed delivery shows its reason and its outcome, and its stock is accounted for. | UBD-19 | Pending Decision |
| BR-FUL-013 | Uncollected Pickup Order Handling | A pickup order that is not collected within the holding period must be resolved under an approved procedure. | Uncollected orders keep stock reserved, especially when unpaid. | Must Have | R1 | Order Manager (STK-04) | WF-03, RSK-19, OQ-19 | Each uncollected order is closed under the approved procedure, and its stock is released or accounted for. | UBD-18 | Pending Decision |
| BR-FUL-014 | Third-Party Delivery Provider Integration | The business may connect the platform to delivery providers so that bookings and tracking are exchanged automatically. | Reduces manual effort once delivery volumes justify it. | Could Have | R2 | Order Manager (STK-04) | TBD-07, BA-001 §23 | Deliveries are booked and tracked without staff re-entering details. | UBD-12 | Proposed |

### 14.11 BR-RET — Returns and Refunds

Detailed eligibility rules, time limits, and refund policies are TBD (UBD-20, UBD-21). Basic refund management is in Release 1; the full return process is proposed for Release 2. In Release 1, return requests are handled through the basic customer support process (BR-CUS-009).

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-RET-001 | Return Request Management | The business must be able to record and track customer requests to return products. | Requests must not be lost, and customers must receive an answer. | Should Have | R2 | Customer Support Representative (STK-06) | WF-05, BA-001 §17.2 | Every return request is recorded with its status and outcome. | UBD-20, BR-CUS-009 | Proposed |
| BR-RET-002 | Return Eligibility Assessment | Every return or refund request must be assessed against the business's approved policy. | Customers must be treated consistently and fairly. | Must Have | R1 | Customer Support Representative (STK-06) | WF-05, TBD-09, RSK-22 | An approved return and refund policy is published before launch, and each decision records the reason. | UBD-20 | Pending Decision |
| BR-RET-003 | Refund Approval | A refund must be approved by authorized staff before it is paid. | Refunds move money out of the business and must be controlled. | Must Have | R1 | Accountant (STK-05) | DEC-19, BP-15, WF-05 | No refund is paid without a recorded approval by a staff member entitled to give it. | BR-SEC-008 | Confirmed |
| BR-RET-004 | Refund Processing | An approved refund must be paid to the customer and recorded against the original order and payment. | The customer must receive the money, and the books must show it. | Must Have | R1 | Accountant (STK-05) | DEC-19, WF-05, CAP-A-10 | An approved refund shows its amount, currency, method, and date, linked to its order. | UBD-21, UBD-11 | Confirmed |
| BR-RET-005 | Product Condition Assessment | Returned products must be inspected, and their condition recorded, before a decision is made on them. | Condition determines both the refund decision and whether the product can be resold. | Should Have | R2 | Inventory Manager (STK-03) | WF-05, BP-13 | Each returned product has a recorded condition and decision. | UBD-20 | Proposed |
| BR-RET-006 | Inventory Adjustment for Returns | Stock records must be updated when goods come back, without making them available for sale automatically. | Returned goods are stock the business holds, but may not be sellable. | Must Have | R1 | Inventory Manager (STK-03) | BP-13, BP-12, WF-05 | Goods that come back are recorded by a stock movement and are not sellable until assessed. | BR-INV-010 | Confirmed |
| BR-RET-007 | Return and Refund History | The business must keep a history of returns and refunds for each order and customer. | Needed for support, reconciliation, and spotting repeated problems. | Should Have | R1 | Accountant (STK-05) | WF-05, BP-16 | Staff can see every refund made against an order and by whom. | — | Proposed |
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

The Administration Dashboard language requirement is TBD (UBD-24).

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-LOC-001 | Khmer Storefront Language | The Customer Storefront must be fully usable in Khmer. | Confirmed storefront language. | Must Have | R1 | Business Owner (STK-01) | DEC-06, CON-12 | A customer can complete a purchase using the storefront in Khmer throughout. | — | Confirmed |
| BR-LOC-002 | English Storefront Language | The Customer Storefront must be fully usable in English. | Confirmed storefront language. | Must Have | R1 | Business Owner (STK-01) | DEC-06, CON-12 | A customer can complete a purchase using the storefront in English throughout. | — | Confirmed |
| BR-LOC-003 | Language Selection | Customers must be able to choose their language and change it at any time. | Customers should not be held to a language they did not choose. | Must Have | R1 | Business Owner (STK-01) | CAP-S-19, DEC-06 | A customer can switch between Khmer and English, and the choice is kept as they continue. | — | Confirmed |
| BR-LOC-004 | Bilingual Customer-Facing Content | All content the business publishes to customers must be available in both languages. | Missing content in one language leaves those customers poorly served. | Must Have | R1 | Administrator (STK-02) | DEC-06, ASM-12, RSK-17 | Product information, policies, and help content exist in Khmer and English before launch. | UBD-41 | Confirmed |
| BR-LOC-005 | Local Currency Presentation | Amounts must be presented in the way customers in Cambodia expect for USD and for KHR. | Familiar presentation avoids misreading prices. | Must Have | R1 | Accountant (STK-05) | DEC-07, CAP-S-20 | USD and KHR amounts are shown with their currency and in the approved format. | UBD-09 | Proposed |
| BR-LOC-006 | Khmer Text Rendering | Khmer text must display correctly and legibly wherever customers read it. | Poorly rendered Khmer is hard to read and undermines trust. | Must Have | R1 | Business Owner (STK-01) | DEC-06 | A Khmer-speaking reviewer confirms that storefront and message text is displayed correctly on phones and computers. | — | Proposed |
| BR-LOC-007 | Cambodia-Compatible Contact and Address Information | Customers must be able to give phone numbers and addresses in the forms used in Cambodia. | Details that do not fit local practice cause failed deliveries and missed contact. | Must Have | R1 | Order Manager (STK-04) | DEC-04, CAP-S-09 | A customer in the delivery area can enter their phone number and address without workarounds. | UBD-13 | Proposed |
| BR-LOC-008 | Consistent Localized Customer Communication | Messages sent to customers must use the customer's chosen language and consistent wording. | Mixed-language or inconsistent messages confuse customers. | Must Have | R1 | Customer Support Representative (STK-06) | DEC-06, DEC-24, CAP-S-15 | Every order message a customer receives is in the language they chose. | UBD-25 | Confirmed |
| BR-LOC-009 | Administration Dashboard Language | The Administration Dashboard must be usable in the language or languages staff work in. | Staff who cannot comfortably read the dashboard will make mistakes. | Should Have | R1 | Administrator (STK-02) | OQ-13 | Staff can carry out their tasks in the approved dashboard language or languages. | UBD-24 | Pending Decision |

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

### 14.15 BR-SEC — Business Security and Governance

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-SEC-001 | Role-Based Staff Access | Each staff member must be able to do only what their role allows. | Sensitive operations must be limited to those entitled to perform them. | Must Have | R1 | Administrator (STK-02) | DEC-20, CAP-A-17, BP-15 | A staff member cannot open or use a function outside their role. | UBD-27 | Confirmed |
| BR-SEC-002 | Separation of Business Responsibilities | Where staffing allows, the person who requests a sensitive action should not be the only person who approves it. | Separation reduces error and fraud; a small team may not always achieve it. | Should Have | R1 | Business Owner (STK-01) | BP-15, ASM-03 | The business has decided which actions need a second person, and those actions record both. | UBD-27 | Proposed |
| BR-SEC-003 | Protection of Sensitive Customer Information | Customer personal information must be protected from unauthorized access and disclosure. | Exposure harms customers and the business. | Must Have | R1 | Business Owner (STK-01) | BP-15, CON-09, RSK-11 | Only staff whose role requires it can view customer personal information. | UBD-29 | Confirmed |
| BR-SEC-004 | Protection of Financial Information | Payment and financial records must be visible only to staff who need them. | Financial information is commercially sensitive and a target for misuse. | Must Have | R1 | Accountant (STK-05) | BP-15, RSK-11 | Staff without a finance-related role cannot view financial reports or payment details beyond what their task needs. | UBD-27 | Confirmed |
| BR-SEC-005 | Authorization for Sensitive Operations | Operations that affect prices, stock, money, or access must require explicit authorization. | These operations can cause loss if misused. | Must Have | R1 | Administrator (STK-02) | BP-15 | Each sensitive operation is refused to staff who lack authority for it. | UBD-27 | Confirmed |
| BR-SEC-006 | Administrative Audit Logs | Important administrative actions must be recorded with who did what and when, and staff must not be able to alter the record. | The business must be able to establish what happened. | Must Have | R1 | Administrator (STK-02) | DEC-21, CAP-A-19, BP-16 | For any important action, authorized staff can see who performed it and when, and the record cannot be edited. | — | Confirmed |
| BR-SEC-007 | Accountability for Business Changes | Changes to products, prices, the exchange rate, and settings must be attributable to the person who made them. | A wrong price or rate must be traceable to its source. | Must Have | R1 | Administrator (STK-02) | BP-16 | A price or rate change shows the previous value, the new value, who changed it, and when. | — | Confirmed |
| BR-SEC-008 | Prevention of Unauthorized Refunds | Only authorized staff may approve refunds. | Refunds are a direct route for financial loss. | Must Have | R1 | Accountant (STK-05) | BP-15, DEC-19 | A staff member without refund authority cannot approve a refund. | UBD-27 | Confirmed |
| BR-SEC-009 | Prevention of Unauthorized Inventory Adjustments | Only authorized staff may adjust stock quantities. | Adjustments can conceal loss or theft. | Must Have | R1 | Inventory Manager (STK-03) | BP-15, BP-12 | A staff member without adjustment authority cannot change a stock quantity. | UBD-27 | Confirmed |
| BR-SEC-010 | Secure Access to Customer Order Information | Order information must be available only to the customer it belongs to and to authorized staff. | Orders contain names, addresses, and purchases. | Must Have | R1 | Customer Support Representative (STK-06) | BP-15, CAP-S-18, RSK-20 | A customer cannot view another customer's order, whether registered or guest. | UBD-16 | Confirmed |

### 14.16 BR-NOT — Notifications

Notification channels and providers are TBD (UBD-25). Every requirement in this category depends on that decision.

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-NOT-001 | Order Confirmation Notification | The customer must be notified when their order is accepted. | Confirms the order exists and gives the customer its reference. | Must Have | R1 | Customer Support Representative (STK-06) | DEC-24, CAP-S-15, WF-01 | Every accepted order results in a confirmation reaching the customer. | UBD-25 | Confirmed |
| BR-NOT-002 | Payment Confirmation Notification | The customer must be notified when a payment for their order is confirmed, where applicable. | Reassures the customer that an online payment succeeded. | Should Have | R1 | Customer Support Representative (STK-06) | DEC-24, BP-08 | A verified online payment results in a confirmation reaching the customer. | UBD-25 | Confirmed |
| BR-NOT-003 | Order Status Update Notifications | The customer must be notified of significant changes to their order. | Reduces enquiries and uncertainty. | Should Have | R1 | Customer Support Representative (STK-06) | DEC-24, CAP-S-13 | The customer is told when their order reaches each stage the business has chosen to announce. | UBD-25 | Confirmed |
| BR-NOT-004 | Delivery Update Notifications | The customer must be notified when their order is out for delivery and when it is delivered. | The customer needs to be available to receive it. | Should Have | R1 | Customer Support Representative (STK-06) | DEC-24, WF-02 | A customer with a delivery order is told when it has been dispatched. | UBD-25, UBD-12 | Confirmed |
| BR-NOT-005 | Ready-for-Pickup Notification Delivery | The ready-for-pickup message must reach the customer and tell them where and when to collect. | The pickup process depends on it. | Must Have | R1 | Customer Support Representative (STK-06) | DEC-24, WF-03 | The ready-for-pickup message states the pickup location, opening hours, and what to bring. | UBD-25, UBD-33, UBD-17 | Confirmed |
| BR-NOT-006 | Cancellation Notifications | The customer must be notified when their order is cancelled, with the reason. | A customer must not wait for an order that will not arrive. | Must Have | R1 | Customer Support Representative (STK-06) | DEC-18, DEC-24, WF-06 | Every cancelled order results in a notification to its customer. | UBD-25 | Confirmed |
| BR-NOT-007 | Refund Notifications | The customer must be notified when a refund is made. | The customer needs to know money is being returned and how. | Must Have | R1 | Customer Support Representative (STK-06) | DEC-19, DEC-24 | Every refund results in a notification stating the amount and currency. | UBD-25 | Confirmed |
| BR-NOT-008 | Operational Exception Notifications | Responsible staff must be alerted to events that need their action. | Failed payments, failed deliveries, uncollected orders, and low stock need a timely response. | Should Have | R1 | Order Manager (STK-04) | RSK-07, RSK-19, CAP-A-01 | Staff responsible for an exception are made aware of it without having to search for it. | UBD-25 | Proposed |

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

Migration of historical data is not assumed. BR-MIG-003 and BR-MIG-011 apply only if the business confirms that the data exists and that it wants it brought across.

| ID | Requirement | Description | Business Rationale | Priority | Release | Owner (proposed) | Source (BA-001) | Acceptance Criteria | Dependencies | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| BR-MIG-001 | Existing Product Data Assessment | The business's existing product information must be assessed before it is used in the platform. | What exists, and in what state, is not yet known. | Must Have | R1 | Business Owner (STK-01) | DEC-01, OQ-01, RSK-17 | The business has confirmed what product information exists, where, and whether it will be used. | UBD-02, UBD-03 | Proposed |
| BR-MIG-002 | Existing Inventory Data Assessment | The business's existing stock records must be assessed before opening quantities are set. | Existing records may not be reliable enough to load. | Must Have | R1 | Inventory Manager (STK-03) | DEC-01, OQ-01, RSK-16 | The business has confirmed what stock records exist and how reliable they are. | UBD-02 | Proposed |
| BR-MIG-003 | Existing Customer Data Assessment | Where the business holds customer records, it must decide whether any are brought into the platform, and on what basis. | Customer data may not exist, and using it may be restricted. | Could Have | R1 | Business Owner (STK-01) | DEC-01, OQ-01, ASM-09 | The business has recorded a decision on existing customer data before launch. | UBD-04, UBD-29 | Pending Decision |
| BR-MIG-004 | Data Quality Validation | Any data placed in the platform before launch must be checked for completeness and correctness. | Errors loaded at the start affect every later order. | Must Have | R1 | Administrator (STK-02) | RSK-17, RSK-18, RSK-21 | Every product loaded has a unique SKU, a USD price, a category, and the agreed minimum information. | UBD-41, UBD-06 | Proposed |
| BR-MIG-005 | Initial Inventory Reconciliation | Stock must be physically counted and compared with any existing records before launch. | The platform must start from the truth. | Must Have | R1 | Inventory Manager (STK-03) | RSK-16, BP-12 | A pre-launch count has been completed, and its differences have been resolved. | UBD-05 | Proposed |
| BR-MIG-006 | Opening Stock Establishment | Opening stock quantities must be approved and recorded as the starting point of the platform's stock records. | All later movements are measured from the opening position. | Must Have | R1 | Inventory Manager (STK-03) | RSK-16, BP-12, DEC-22 | Each SKU's opening quantity is recorded as a traceable movement and approved by the responsible person. | UBD-05, UBD-01 | Proposed |
| BR-MIG-007 | Business Process Transition | The business must define how its current ways of working change when the platform is introduced. | An existing business has established habits; the platform only works if the processes around it do. | Must Have | R1 | Business Owner (STK-01) | DEC-01, RSK-12 | Each process in Section 15 has a named responsible role and an agreed way of working before launch. | UBD-27, UBD-02 | Proposed |
| BR-MIG-008 | Staff Onboarding | Staff must be trained for their role before they use the platform in live operation. | Untrained staff make errors with stock, orders, and money. | Must Have | R1 | Administrator (STK-02) | RSK-12, ASM-03 | Each staff member has completed training for their role before launch. | UBD-27, UBD-24 | Proposed |
| BR-MIG-009 | Commercial Launch Readiness | The business must confirm that agreed readiness criteria are met before it begins trading on the platform. | A launch without controls in place puts customers and the business at risk. | Must Have | R1 | Business Owner (STK-01) | CON-08, RSK-09, SC-09 | The Business Owner has signed off the launch against the agreed criteria. | UBD-28, UBD-30 | Proposed |
| BR-MIG-010 | Post-Launch Operational Support | The business must have support arrangements for staff and for problems in the period after launch. | Problems are most likely in the first weeks of trading. | Should Have | R1 | Business Owner (STK-01) | RSK-12, SC-09 | Staff know whom to contact about a problem, and problems raised are tracked to resolution. | — | Proposed |
| BR-MIG-011 | Historical Data Migration | Where the business confirms that historical records exist and are needed, it must decide which are brought into the platform. | Migration must not be assumed; it carries cost and risk. | Could Have | R1 | Business Owner (STK-01) | ASM-09, OQ-01, RSK-21 | The business has recorded a decision on historical data, and anything migrated has been validated. | UBD-04 | Pending Decision |

---

## 15. Business Process Requirements

> **Status: Proposed.** These processes describe how the business is expected to operate with the platform. They elaborate the BA-001 workflows WF-01 to WF-06 at business level. They are not finalized procedures: timings, approval levels, and exception rules are open wherever a `UBD-` is cited. Detailed process and rule definition belongs to later documents.

| ID | Process | Elaborates | Main requirements | Open decisions |
|---|---|---|---|---|
| BPR-01 | Registered customer purchasing | WF-01 | BR-SAL-001, BR-SAL-004, BR-CUS-001 | UBD-14 |
| BPR-02 | Guest customer purchasing | WF-01 | BR-SAL-003, BR-CUS-002, BR-CUS-008 | UBD-16 |
| BPR-03 | Online payment ordering | WF-01 | BR-PAY-001, BR-PAY-004, BR-PAY-007 | UBD-11, UBD-10 |
| BPR-04 | Cash-on-delivery ordering | WF-01, WF-02 | BR-PAY-002, BR-PAY-012 | UBD-19 |
| BPR-05 | Pay-at-pickup ordering | WF-01, WF-03 | BR-PAY-003, BR-PAY-012 | UBD-18 |
| BPR-06 | Home delivery | WF-02 | BR-FUL-001, BR-FUL-003 to BR-FUL-007, BR-FUL-012 | UBD-12, UBD-13, UBD-19 |
| BPR-07 | Store pickup | WF-03 | BR-FUL-002, BR-FUL-008 to BR-FUL-011, BR-FUL-013 | UBD-17, UBD-18, UBD-32 |
| BPR-08 | Order cancellation | WF-06 | BR-ORD-005, BR-NOT-006 | UBD-40 |
| BPR-09 | Payment failure | WF-01 | BR-PAY-009, BR-INV-004 | UBD-15 |
| BPR-10 | Refund processing | WF-05, WF-06 | BR-PAY-008, BR-RET-003, BR-RET-004, BR-RET-008 | UBD-21 |
| BPR-11 | Goods receiving | WF-04 | BR-INV-007, BR-SUP-002, BR-SUP-003 | — |
| BPR-12 | Inventory adjustment | — | BR-INV-008, BR-INV-009, BR-SEC-009 | UBD-27 |
| BPR-13 | Inventory reconciliation | — | BR-INV-012, BR-INV-014 | UBD-01 |
| BPR-14 | Customer support | — | BR-CUS-009, BR-ADM-007 | UBD-26 |
| BPR-15 | Existing business transition | — | BR-MIG-001 to BR-MIG-010 | UBD-02 to UBD-06, UBD-28 |

### 15.1 BPR-01 and BPR-02 — Registered and Guest Purchasing

Both kinds of customer follow the same path. They differ only in where the customer's details come from and in how the customer follows the order afterwards.

```mermaid
flowchart LR
    A[Browse and select products] --> B[Shopping cart]
    B --> C{Signed in?}
    C -->|Yes| D[Registered checkout<br/>saved details available]
    C -->|No| E[Guest checkout<br/>contact details given]
    D --> F[Choose delivery or pickup]
    E --> F
    F --> G[Choose payment method]
    G --> H[Price and stock confirmed<br/>by the business]
    H --> I[Order confirmed<br/>stock reserved]
    I --> J[Confirmation sent]
```

After the order, a registered customer sees it in their order history. A guest follows it through the secure order lookup.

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
    C --> D[Delivery assigned]
    D --> E[Out for delivery]
    E --> F{Delivered?}
    F -->|Yes| G[Delivery confirmed<br/>cash recorded where due]
    G --> H[Order completed]
    F -->|No| I[Failed delivery recorded]
    I --> J[Resolved under the<br/>approved procedure]
```

### 15.4 BPR-07 — Store Pickup

```mermaid
flowchart LR
    A[Order validated] --> B[Items picked and set aside]
    B --> C[Marked ready for pickup]
    C --> D[Customer notified]
    D --> E{Collected within<br/>the holding period?}
    E -->|Yes| F[Customer verified]
    F --> G[Payment taken where due]
    G --> H[Collection confirmed]
    H --> I[Order completed]
    E -->|No| J[Uncollected order handled under<br/>the approved procedure]
```

### 15.5 BPR-08 — Order Cancellation

```mermaid
flowchart LR
    A[Cancellation requested<br/>or required] --> B{May the order still<br/>be cancelled?}
    B -->|Yes| C[Authorized staff confirm<br/>and record the reason]
    C --> D[Reserved stock released]
    D --> E{Was payment received?}
    E -->|Yes| F[Refund process<br/>BPR-10]
    E -->|No| G[Customer notified]
    F --> G
    B -->|No| H[Customer informed<br/>return process may apply]
```

### 15.6 BPR-09 — Payment Failure

```mermaid
flowchart LR
    A[Online payment attempted] --> B{Verified?}
    B -->|Yes| G[Order proceeds as paid]
    B -->|No| C[Customer told the payment<br/>did not succeed]
    C --> D{Paid within the<br/>holding period?}
    D -->|Yes| G
    D -->|No| E[Order expires or is cancelled]
    E --> F[Reserved stock released]
```

### 15.7 BPR-10 — Refund Processing

```mermaid
flowchart LR
    A[Refund needed] --> B[Checked against the<br/>original payment]
    B --> C{Approved by<br/>authorized staff?}
    C -->|Yes| D[Refund paid by the<br/>approved method]
    D --> E[Refund recorded against<br/>the order and payment]
    E --> F[Customer notified]
    F --> G[Included in reconciliation]
    C -->|No| H[Reason recorded<br/>customer informed]
```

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
    B --> C{Authorized?}
    C -->|Yes| D[Quantity adjusted]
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

How often reconciliation is needed depends on the approach chosen for stock shared with the physical store (UBD-01).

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
    D --> E[Count stock and set<br/>opening quantities]
    E --> F[Train staff and<br/>assign roles]
    F --> G[Launch readiness review]
    G --> H[Commercial launch]
    H --> I[Post-launch support]
```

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
| BDS-06 | Stock quantity | For each SKU: held, reserved, available, damaged, and awaiting assessment. | Internal | BR-INV-002, BR-INV-003, BR-INV-009, BR-INV-010 |
| BDS-07 | Stock movement | Every change to stock: what, how much, why, when, who. | Internal | BR-INV-006, BR-INV-013 |
| BDS-08 | Goods receipt | What was received, from where, when, and its verified quantity and condition. | Internal | BR-INV-007, BR-SUP-003 |
| BDS-09 | Supplier | Who supplies the business. | Commercially sensitive | BR-SUP-001 |
| BDS-10 | Registered customer | Identity and contact details of customers with an account. | Personal | BR-CUS-001, BR-CUS-005 |
| BDS-11 | Guest contact | Contact details a guest gives for one order. | Personal | BR-CUS-002, BR-CUS-003 |
| BDS-12 | Address | Where an order is to be delivered. | Personal | BR-CUS-006, BR-LOC-007 |
| BDS-13 | Order | What was ordered, by whom, at what price, in which currency and at which rate, and its current states. | Personal and financial | BR-ORD-001 to BR-ORD-007 |
| BDS-14 | Payment | Each payment attempt and result: amount, currency, method, time, origin. | Financial | BR-PAY-005, BR-PAY-011 |
| BDS-15 | Refund | Each refund: amount, currency, reason, approver, method, time. | Financial | BR-PAY-008, BR-RET-007 |
| BDS-16 | Delivery | Who is delivering an order, its progress, and its confirmation. | Personal | BR-FUL-005 to BR-FUL-007 |
| BDS-17 | Pickup | Readiness, verification, and collection of a pickup order. | Personal | BR-FUL-008 to BR-FUL-011 |
| BDS-18 | Notification | What the customer was told, when, and in which language. | Personal | BR-NOT |
| BDS-19 | Support enquiry | What the customer asked and how it was resolved. | Personal | BR-CUS-009 |
| BDS-20 | Staff account and role | Who works on the platform and what they may do. | Personal; security-sensitive | BR-ADM-008, BR-SEC-001 |
| BDS-21 | Audit record | Who did what and when. | Security-sensitive | BR-SEC-006 |
| BDS-22 | Business settings and policies | The operating values and published policies the platform relies on. | Internal; policies public | BR-ADM-009 |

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
| Default language for a first-time visitor | Not decided | TBD — to be settled with the functional requirements |
| Administration Dashboard language | Not decided | TBD (UBD-24) |
| Format and rounding of KHR amounts | Not decided | TBD (UBD-09) |

Bilingual content is a business task as much as a platform one. Someone in the business must write, translate, and maintain product information, policies, and message wording in both languages (DEP-05).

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

None of the undecided policies has been assumed.

### 19.3 Financial Integrity

The following hold for every financial record: exact calculation (BR-CUR-008); an explicit currency (BR-CUR-007); a link to its order (BR-PAY-011); an identified origin (BR-PAY-011); and inclusion in reconciliation (BR-PAY-010). Refunds additionally need approval (BR-RET-003) and cannot exceed the amount paid (BR-RET-008).

Tax and invoice treatment are undecided (UBD-22, UBD-23). They affect prices, order totals, and the records the Accountant needs, and are classified launch-critical and required before implementation respectively.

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
| Responsibilities are separated where possible | BR-SEC-002 | Proposed |

**Roles are not defined here.** Which staff hold which role, what each role may do, and which actions need a second person are for the stakeholder analysis and later documents (UBD-27). BR-SEC-002 is a Should Have because a small team may not be able to separate every responsibility; where it cannot, the audit record (BR-SEC-006) is the compensating control.

**Legal obligations are not identified.** The obligations that apply to customer information and to business records in Cambodia must be confirmed by qualified advice (UBD-29). This document assumes none.

---

## 21. Operational Requirements

Operational requirements describe what the business needs in order to run the platform day to day. Most are already stated as business requirements; they are gathered here by activity.

| Daily activity | What the business needs | Requirements | Open |
|---|---|---|---|
| Keeping the catalog current | Staff maintain products, prices, and publication without technical help. | BR-ADM-002, BR-CAT-007 | UBD-41 |
| Keeping the exchange rate current | Authorized staff update the rate under control. | BR-CUR-003 | UBD-07, UBD-08 |
| Processing orders | Staff see what needs doing and progress each order. | BR-ADM-004, BR-ORD-003, BR-ORD-010 | — |
| Preparing and dispatching deliveries | Staff pick, pack, assign, and confirm. | BR-FUL-003 to BR-FUL-007 | UBD-12 |
| Handing over pickup orders | Store staff prepare, verify, take payment, and confirm. | BR-FUL-008 to BR-FUL-011 | UBD-17, UBD-33 |
| Receiving stock | Staff record and verify incoming goods. | BR-INV-007, BR-SUP-002 | — |
| Keeping stock accurate | Staff adjust, count, and reconcile, and reflect store sales. | BR-INV-008, BR-INV-012, BR-INV-014 | UBD-01 |
| Handling money | Offline payments are recorded and handed over; all payments are reconciled. | BR-PAY-010, BR-PAY-012 | UBD-19 |
| Helping customers | Support staff find orders and record outcomes. | BR-CUS-009 | UBD-26 |
| Overseeing the business | Managers see current activity and exceptions. | BR-ADM-010, BR-NOT-008 | — |

**Operational matters not yet defined.** The following are needed to operate but cannot be stated yet. No values have been invented.

| Matter | Depends on |
|---|---|
| Operating hours for order processing, pickup, and support | UBD-33 |
| How quickly orders are to be prepared, delivered, or made ready | UBD-12, UBD-34 |
| How many orders the operation must handle | UBD-34 |
| When the platform must be available, and what the business does if it is not | UBD-33, UBD-34; to be addressed with non-functional requirements |
| Staffing levels | UBD-27, UBD-34, UBD-35 |

---

## 22. Business Transition and Data Migration

The transition requirements are defined in category BR-MIG in [Section 14](#14-business-requirements). The process is BPR-15 in [Section 15.12](#1512-bpr-15--existing-business-transition).

### 22.1 Position on Data Migration

**Migration of historical data is not assumed** (ASM-09). Whether any existing data is brought into the platform depends on what exists, its quality, and whether the business wants it. The table separates what the launch needs from what is optional.

| Data | Needed for launch? | Position |
|---|---|---|
| Product information | Yes | Must exist in the platform before launch. Whether it is loaded from existing records or entered afresh depends on DISC-01 and UBD-03. |
| Opening stock quantities | Yes | Must be established by a validated count (BR-MIG-005, BR-MIG-006). Existing records alone are not sufficient unless the business confirms their reliability. |
| Prices in USD | Yes | Must exist before launch. How current prices are held is unknown (DISC-05). |
| Existing customer records | No | Only if the business confirms they exist and may be used (BR-MIG-003). |
| Historical sales and orders | No | Only if the business confirms a need (BR-MIG-011). |
| Supplier records | No, for launch | Supplier management is proposed for Release 2. |

### 22.2 Transition Stages

| Stage | Outcome | Requirements |
|---|---|---|
| Discovery | Current operations and data are understood. | BR-MIG-001, BR-MIG-002, BR-MIG-003 |
| Decision | The business decides what is brought across and how stock is shared with the store. | BR-MIG-011, BR-INV-014 |
| Preparation | Product data is complete, bilingual, and validated. | BR-MIG-004, BR-CAT-004, BR-LOC-004 |
| Opening stock | Stock is counted, reconciled, and approved. | BR-MIG-005, BR-MIG-006 |
| People and process | Roles are assigned, procedures agreed, and staff trained. | BR-MIG-007, BR-MIG-008 |
| Readiness | The Business Owner confirms the launch criteria are met. | BR-MIG-009 |
| Support | Problems after launch are raised and tracked. | BR-MIG-010 |

Opening stock and the approach to store sales are linked. If the store keeps selling from the same stock between the count and the launch, the opening position will be wrong on the first day unless the approved approach (UBD-01) is already operating.

---

## 23. Business Constraints

The constraints are those of BA-001 Section 20.2. They are restated in brief; BA-001 is authoritative.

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

---

## 24. Business Assumptions

The assumptions of BA-001 Section 20.1 (ASM-01 to ASM-12, with ASM-08 superseded) apply to this document. The following additional assumptions were made in preparing it. All need validation.

| ID | Assumption | If false |
|---|---|---|
| BRA-01 | "Basic" in the approved Release 1 inclusions means the minimum that lets the business operate safely: staff can perform and record the activity under control, without automation or self-service beyond that. | The Release 1 scope of BR-ORD-005, BR-PAY-008, BR-INV-007, and BR-CUS-009 must be redefined. |
| BRA-02 | Return requests in Release 1 are handled by staff through the basic customer support process, against a published policy, while the dedicated return process follows in Release 2. | Return request management (BR-RET-001) and condition assessment (BR-RET-005) must move to Release 1. |
| BRA-03 | Cancellation and refund in Release 1 are performed by authorized staff. Customers request them through support rather than performing them themselves. | Customer self-service cancellation must be added (UBD-40). |
| BRA-04 | Pay at pickup means the customer pays at the store when collecting. Which means of payment the store accepts at that point is for the business to decide. | BR-PAY-003 and BR-PAY-012 must be revised. |
| BRA-05 | The stakeholder roles in BA-001 are sufficient to propose requirement owners, although roles may be merged, split, or added later. | Owners must be reassigned. |
| BRA-06 | Guest customers can be contacted through the details they give at checkout, by whichever channel the business selects. | Guest notifications and order lookup must be reconsidered (UBD-16, UBD-25). |
| BRA-07 | The Business Owner, or a named delegate, will take part in discovery of current operations. | Section 10 cannot be completed and transition planning stalls. |

---

## 25. Business Dependencies

| ID | Dependency | Needed for | Related decision |
|---|---|---|---|
| DEP-01 | Discovery of current operations with the business. | Gap analysis, transition, reporting, roles. | UBD-02 |
| DEP-02 | Approval of an approach to stock shared with the physical store. | Stock accuracy from the first day. | UBD-01 |
| DEP-03 | Selection and onboarding of a payment provider. | Online payment, verification, refunds, settlement. | UBD-11, UBD-10 |
| DEP-04 | Decision on the delivery model and selection of any delivery providers. | Home delivery, delivery pricing, cash on delivery. | UBD-12 to UBD-14 |
| DEP-05 | Product content in Khmer and English, with images, supplied and maintained by the business. | Publishing the catalog. | UBD-41 |
| DEP-06 | A physical stock count before launch. | Opening stock. | UBD-05 |
| DEP-07 | Selection of notification channels and providers. | All customer notifications. | UBD-25 |
| DEP-08 | Qualified legal and tax advice for Cambodia. | Tax, invoicing, privacy, consumer terms. | UBD-22, UBD-23, UBD-29 |
| DEP-09 | Approved and published customer policies. | Returns, refunds, delivery, cancellation. | UBD-20, UBD-21, UBD-40 |
| DEP-10 | Named staff for each role, available for training. | Access control and operation. | UBD-27 |
| DEP-11 | A named decision-maker and approver. | Approval of this and later documents. | UBD-30 |
| DEP-12 | Exchange rate policy. | KHR pricing. | UBD-07 to UBD-09 |

---

## 26. Business Risks

The full risk register is BA-001 Section 21 (RSK-01 to RSK-22). This section assesses the risks that arise from adding an online channel to an existing retail business. Identifiers are those of BA-001.

Likelihood has not been rated, because the information needed is not available. The **Significance** column is a proposed judgement of how the risk bears on a safe launch, for the business to confirm.

### 26.1 Risk Assessment

| Risk | BA-001 ID | How it arises | Consequence | Significance (proposed) | Requirements that respond | Still needed |
|---|---|---|---|---|---|---|
| Inventory discrepancy between the platform and the physical store | RSK-15 | Store sales outside the platform reduce the same stock. | Overselling, cancellations, refunds, loss of trust. | **Launch-critical** | BR-INV-014, BR-INV-012, BR-INV-005 | UBD-01 |
| Incorrect opening stock | RSK-16 | Quantities first recorded do not match what is held. | Every later availability figure is wrong. | Launch-critical | BR-MIG-005, BR-MIG-006, BR-INV-002 | UBD-05 |
| Incomplete product information | RSK-17 | Products lack prices, images, or content in one language. | Products cannot be published, or mislead customers. | High | BR-MIG-004, BR-CAT-006 to BR-CAT-008 | UBD-41 |
| Duplicate SKUs | RSK-18 | Existing identifiers are missing, duplicated, or inconsistent. | Stock and sales recorded against the wrong item. | High | BR-CAT-004, BR-MIG-004 | UBD-06 |
| Incorrect currency conversion | RSK-06 | The rate is wrong, out of date, or applied or rounded inconsistently. | Wrong prices, payments, refunds, and reports. | High | BR-CUR-003, BR-CUR-004, BR-CUR-006, BR-CUR-009 | UBD-07 to UBD-09 |
| Payment reconciliation discrepancies | RSK-03, RSK-05 | Payments by three routes in two currencies do not match orders; cash is not fully handed over. | Financial loss and unreliable accounts. | High | BR-PAY-010 to BR-PAY-012, BR-RPT-009 | UBD-10, UBD-19 |
| Failed deliveries | RSK-07, RSK-05 | Customer unreachable or refuses, especially with cash on delivery. | Wasted cost; stock tied up. | Medium | BR-FUL-012, BR-ORD-010 | UBD-19 |
| Uncollected pickup orders | RSK-19 | Customers do not collect, especially where unpaid. | Stock stays reserved and unsold. | Medium | BR-FUL-013, BR-INV-004 | UBD-18 |
| Unauthorized administrative actions | RSK-11 | Staff change prices, stock, or refunds without authority. | Financial loss; loss of control. | High | BR-SEC-001, BR-SEC-005 to BR-SEC-009 | UBD-27 |
| Staff training gaps | RSK-12 | Staff used to current ways of working are not prepared for the platform. | Errors in stock, orders, and money after launch. | High | BR-MIG-007, BR-MIG-008, BR-MIG-010 | UBD-27 |
| Data migration failures | RSK-21 | Existing data, if migrated, is incomplete or wrong. | Wrong products, prices, stock, or customer records at launch. | Medium, if migration is chosen | BR-MIG-001 to BR-MIG-004, BR-MIG-011 | UBD-03, UBD-04 |
| Customer privacy risks | RSK-11, RSK-20 | Personal details are seen by the wrong person, including through guest order lookup. | Harm to customers; legal exposure. | High | BR-CUS-005, BR-CUS-008, BR-SEC-003, BR-SEC-010 | UBD-16, UBD-29 |
| Inadequate return and refund procedures | RSK-22 | The business launches without an approved policy or a consistent way to handle requests. | Disputes; uncontrolled refunds. | High | BR-RET-002 to BR-RET-004, BR-RET-008 | UBD-20, UBD-21 |

### 26.2 Stock Shared With the Physical Store

**The situation.** The platform does not include POS (DEC-15). The physical store continues to sell over the counter. If store sales take from the same stock that the platform offers online, each store sale makes the platform's figure too high until someone corrects it. The platform would then accept orders for goods that are no longer there. This directly threatens the principle that inventory must not be oversold (BP-03).

**Whether the situation applies is itself unconfirmed.** It is assumed that store and online sales share stock (ASM-10). The business must confirm this.

**Possible approaches.** The following are options for the business to consider. They are not mutually exclusive, and others may exist. **No approach has been selected, and none is recommended here without business input.**

| Option | How it works | What it asks of the business | Strengths | Weaknesses |
|---|---|---|---|---|
| **A. Controlled manual stock adjustments** | Staff record store sales in the platform as stock adjustments, at agreed intervals. | Discipline, at a frequency matched to how fast stock sells; a named person responsible. | No separation of stock; all stock can be sold in either channel. | Online stock is wrong between updates. Depends entirely on staff. Risk grows with sales volume. |
| **B. Separate online inventory** | A quantity of each product is set aside for online sale. The store does not sell from it. | Physical or procedural separation of stock; a process for moving stock between the two. | Online availability is reliable. Simple to understand. | Stock set aside online cannot be sold in store, and the reverse. Needs space and discipline. |
| **C. Future integration with an existing inventory or POS system** | Store sales recorded in another system update the platform automatically. | An existing system capable of it, which is unknown (UBD-02), and later investment. | Removes manual effort and delay. | Not available for the initial release. Depends on systems not yet identified. |

**What the decision affects.** The choice determines how BR-INV-014 is met, how often reconciliation (BR-INV-012) is needed, how opening stock is set (BR-MIG-006), and what staff must do each day. It should be made with knowledge of current sales channels and stock handling (DISC-02, DISC-06).

**Classification.** Inventory synchronization with existing physical retail operations is a **launch-critical unresolved decision** (UBD-01, BA-001 OQ-14). The business should not begin trading on the platform until an approach is approved and operating (BAC-30).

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
| Must Have | 126 |
| Should Have | 32 |
| Could Have | 7 |
| Won't Have | 3 |
| **Total** | **168** |

### 27.3 Reasoning

- **Must Have** covers what is needed to take an order, be paid for it, fulfill it, keep stock and money correct, and control who does what. It includes all eight approved Release 1 inclusions (DEC-18 to DEC-25), because the project owner approved them as essential operational controls.
- **Should Have in Release 1** covers things the business will want from the first day but could cover manually for a short time: for example product search (BR-CAT-009), low-stock monitoring (BR-INV-011), packing and delivery status (BR-FUL-004, BR-FUL-006), status and delivery update notifications (BR-NOT-003, BR-NOT-004), most reports, and order history for registered customers (BR-CUS-004).
- **Separation of responsibilities (BR-SEC-002) is a Should Have**, not a Must Have, because a small team may not be able to separate every duty. The audit record is the compensating control.
- **Should Have in Release 2** covers the supplier and procurement requirements, the dedicated return process, and promotions, which the business has placed after launch.
- **Could Have** covers wishlist, ratings and reviews, delivery provider integration, supplier and product links, advanced analytics, and the two migration requirements that apply only if the business confirms the data exists and is wanted.
- **Won't Have** covers three growth features recorded for Release 3.

The proportion of Must Have requirements is high. This reflects that the document describes a commercial launch from nothing, where most of what is listed is needed to trade safely, and that the project owner explicitly added controls to the launch scope. It should still be challenged in review: every Must Have in Release 1 adds to what must be ready before launch.

---

## 28. Release Scope

### 28.1 Requirements by Target Release

| Release | Requirements |
|---|---|
| Release 1 — Commercial Launch | 153 |
| Release 2 — Business Operations | 12 |
| Release 3 — Business Growth | 3 |
| **Total** | **168** |

### 28.2 Requirements by Category and Release

| Category | R1 | R2 | R3 | Total |
|---|---|---|---|---|
| BR-CAT — Product Catalog | 9 | 0 | 1 | 10 |
| BR-INV — Inventory Management | 14 | 0 | 1 | 15 |
| BR-CUS — Customer Management | 10 | 2 | 1 | 13 |
| BR-SAL — Sales and Checkout | 11 | 1 | 0 | 12 |
| BR-ORD — Order Management | 10 | 0 | 0 | 10 |
| BR-PAY — Payment Management | 12 | 0 | 0 | 12 |
| BR-CUR — Currency Management | 9 | 0 | 0 | 9 |
| BR-FUL — Fulfillment | 13 | 1 | 0 | 14 |
| BR-RET — Returns and Refunds | 6 | 2 | 0 | 8 |
| BR-SUP — Suppliers and Procurement | 2 | 5 | 0 | 7 |
| BR-LOC — Localization | 9 | 0 | 0 | 9 |
| BR-ADM — Administration | 10 | 0 | 0 | 10 |
| BR-SEC — Business Security and Governance | 10 | 0 | 0 | 10 |
| BR-NOT — Notifications | 8 | 0 | 0 | 8 |
| BR-RPT — Business Reporting | 9 | 1 | 0 | 10 |
| BR-MIG — Business Transition and Migration | 11 | 0 | 0 | 11 |
| **Total** | **153** | **12** | **3** | **168** |

### 28.3 Priority Within Each Release

| Release | Must Have | Should Have | Could Have | Won't Have | Total |
|---|---|---|---|---|---|
| R1 | 126 | 25 | 2 | 0 | 153 |
| R2 | 0 | 7 | 5 | 0 | 12 |
| R3 | 0 | 0 | 0 | 3 | 3 |
| **Total** | **126** | **32** | **7** | **3** | **168** |

### 28.4 Release 1 — Commercial Launch

Release 1 contains everything needed to trade online safely. The eight approved inclusions map to requirements as follows.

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

### 28.5 Release 2 — Business Operations

- BR-CUS-011 Wishlist (Could Have)
- BR-CUS-012 Product Ratings and Reviews (Could Have)
- BR-SAL-012 Promotions and Discounts (Should Have)
- BR-FUL-014 Third-Party Delivery Provider Integration (Could Have)
- BR-RET-001 Return Request Management (Should Have)
- BR-RET-005 Product Condition Assessment (Should Have)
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
| 1 | Return requests are handled through customer support in Release 1 (BRA-02). | If the business expects many returns, the dedicated process may be needed at launch. |
| 2 | Purchase cost is not recorded until Release 2 (BR-SUP-005). | Without it, the business cannot see margin or stock value from the platform at launch (UBD-42). |
| 3 | Wishlist and ratings and reviews are proposed for Release 2. | BA-001 did not place them in a release (UBD-38). |
| 4 | Customers cannot cancel orders for themselves in Release 1 (BRA-03). | Affects support workload (UBD-40). |

---

## 29. Business Acceptance Criteria

These criteria define when the business can accept the platform for commercial launch. Each is observable. None sets a revenue, volume, conversion, or service-level target, because no such targets have been provided.

They apply to Release 1. Requirements targeted at later releases are accepted against the acceptance criterion in their own row in [Section 14](#14-business-requirements) until release-level criteria are written.

| ID | Acceptance criterion | How it is observed | Requirements covered |
|---|---|---|---|
| BAC-01 | Customers can browse categories, search, and view products with their variants, images, and availability. | Walk-through of the storefront with published products. | BR-CAT-001 to BR-CAT-003, BR-CAT-005, BR-CAT-007, BR-CAT-009, BR-ADM-002 |
| BAC-02 | Customers can use the storefront in Khmer and in English, switch between them, and read correctly displayed Khmer text. | Complete a purchase in each language; review by a Khmer-speaking reader. | BR-CAT-008, BR-LOC-001 to BR-LOC-004, BR-LOC-006 |
| BAC-03 | Customers see prices in USD and KHR. Every KHR price is the USD price converted at the business's controlled rate and rounded by the approved rule. | Compare displayed prices with the USD price and the rate in force, before and after a rate change. | BR-CUR-001 to BR-CUR-005, BR-CUR-009, BR-LOC-005 |
| BAC-04 | Customers can place an order without creating an account. | Place a guest order for delivery and for pickup. | BR-CUS-002, BR-CUS-003, BR-SAL-003 |
| BAC-05 | Registered customers can sign in, check out with saved details, manage addresses and profile, and view their own order history. | Place orders under a test account and review the account. | BR-CUS-001, BR-CUS-004, BR-CUS-006, BR-CUS-010, BR-SAL-004 |
| BAC-06 | A guest can look up their own order after the approved check. No customer can view another customer's order. | Attempt lookups with correct and incorrect details. | BR-CUS-008, BR-SEC-010 |
| BAC-07 | Before confirming, the customer sees an itemized total and its currency, and the confirmed order matches it exactly. | Compare checkout totals with confirmed orders across test cases. | BR-SAL-001, BR-SAL-002, BR-SAL-005, BR-SAL-007, BR-SAL-008, BR-CUR-008 |
| BAC-08 | Orders cannot reserve more stock than is available. | Attempt to order the last unit from two sessions at once; only one order is accepted. | BR-INV-001, BR-INV-003, BR-INV-005, BR-SAL-006 |
| BAC-09 | Cancelled and expired orders release the stock they reserved. | Cancel an order and let another expire; check available stock. | BR-INV-004 |
| BAC-10 | Customers can choose home delivery or in-store pickup and give contact and address details in the forms used in Cambodia. | Place one order of each kind. | BR-SAL-009, BR-LOC-007 |
| BAC-11 | Delivery orders can be paid online or in cash on delivery. Pickup orders can be paid online or at pickup. | Place an order with each of the four combinations. | BR-SAL-010, BR-PAY-001 to BR-PAY-003 |
| BAC-12 | An online payment counts as paid only once verified. A failed payment does not produce a paid order. Repeating a submission creates neither a second order nor a second charge. | Test successful, failed, abandoned, and repeated payments. | BR-SAL-011, BR-PAY-004, BR-PAY-007, BR-PAY-009 |
| BAC-13 | Every order has a unique reference, and its order, payment, and fulfillment states can be seen separately by staff and by the customer. | Review orders at different stages. | BR-ORD-001 to BR-ORD-004, BR-PAY-006, BR-ADM-004 |
| BAC-14 | Past orders keep the product details, price, currency, and exchange rate that applied when they were placed. | Change a price and the rate; review an earlier order. | BR-ORD-006, BR-ORD-007, BR-CUR-006 |
| BAC-15 | Staff can take a delivery order through preparation, packing, assignment, and confirmed delivery, with cash recorded where due. | Process a delivery order end to end. | BR-ORD-008, BR-FUL-001, BR-FUL-003 to BR-FUL-007, BR-ADM-006 |
| BAC-16 | Staff can mark a pickup order ready, the customer is notified, staff verify the collector, payment is taken where due, and the order completes only after collection is confirmed. | Process a pickup order end to end, paid online and paid at pickup. | BR-ORD-009, BR-FUL-002, BR-FUL-008 to BR-FUL-011, BR-NOT-005 |
| BAC-17 | Failed deliveries, uncollected pickup orders, and other exceptions can be recorded and closed under the approved procedures, with the stock accounted for. | Process one of each exception. | BR-ORD-010, BR-FUL-012, BR-FUL-013, BR-NOT-008 |
| BAC-18 | Authorized staff can cancel an order. Its stock is released, the reason is recorded, and the customer is notified. | Cancel a paid order and an unpaid order. | BR-ORD-005, BR-NOT-006 |
| BAC-19 | Authorized staff can approve and record a refund. A refund cannot exceed the amount paid or be made twice, and the customer is notified. | Process a refund; attempt an excess refund and a repeat refund. | BR-PAY-008, BR-RET-003, BR-RET-004, BR-RET-007, BR-RET-008, BR-NOT-007 |
| BAC-20 | Staff can receive goods into stock with a traceable record of what was received, from where, and by whom. | Record a goods receipt and review the resulting movement. | BR-INV-007, BR-SUP-002, BR-SUP-003 |
| BAC-21 | Staff can adjust stock with a stated reason. Every stock change is traceable to a person or an order. Damaged and returned goods are not sellable until assessed. | Make an adjustment; record damaged and returned goods; review the movement history. | BR-INV-006, BR-INV-008 to BR-INV-010, BR-INV-013, BR-RET-006, BR-ADM-003 |
| BAC-22 | Initial inventory has been counted, validated, and approved as opening stock before launch. | Signed opening stock record; sample count. | BR-INV-002, BR-INV-012, BR-MIG-002, BR-MIG-005, BR-MIG-006 |
| BAC-23 | Staff can use only the functions of their role. Unauthorized staff cannot perform restricted operations such as refunds, stock adjustments, price changes, or staff management. | Attempt each restricted operation with a role that lacks authority. | BR-ADM-001, BR-ADM-008, BR-SEC-001, BR-SEC-002, BR-SEC-005, BR-SEC-008, BR-SEC-009 |
| BAC-24 | Important administrative actions are recorded with who did what and when, and staff cannot alter the record. | Perform sensitive actions and review the audit log. | BR-ADM-009, BR-SEC-006, BR-SEC-007 |
| BAC-25 | Customers receive order notifications, including confirmation, payment confirmation where applicable, and status updates, in the language they chose. | Place orders in each language and review the messages received. | BR-CUS-007, BR-LOC-008, BR-NOT-001 to BR-NOT-004 |
| BAC-26 | Online payments, cash on delivery, payments at pickup, and refunds can be reconciled against orders for a chosen period, each with its currency. | The Accountant reconciles a test period. | BR-PAY-005, BR-PAY-010 to BR-PAY-012, BR-CUR-007, BR-ADM-005, BR-RPT-009 |
| BAC-27 | Essential reports on sales, orders, payments, inventory, stock movements, refunds, and fulfillment are available to authorized staff. | Each report is produced for a test period and checked against known figures. | BR-INV-011, BR-ADM-010, BR-RPT-001 to BR-RPT-008 |
| BAC-28 | Support staff can find a customer and order and record how an enquiry was handled. The approved support channels are published to customers. | Handle sample enquiries from registered customers and guests. | BR-CUS-009, BR-ADM-007 |
| BAC-29 | Product data has been validated before launch. Every product on sale has a unique SKU, a USD price, a category, an image, and the agreed information in Khmer and English. | Data validation report signed off. | BR-CAT-004, BR-CAT-006, BR-MIG-001, BR-MIG-004 |
| BAC-30 | The approved approach for keeping store sales and online stock in step is in operation. | Approval on record; a stock count after a trial period shows online availability reflects store sales. | BR-INV-014 |
| BAC-31 | Staff are trained and assigned to roles, working procedures are agreed, and the Business Owner has signed off launch readiness. | Training record; signed readiness checklist. | BR-LOC-009, BR-MIG-007 to BR-MIG-009 |
| BAC-32 | Customer personal information and financial information are visible only to the customer concerned and to staff whose role requires it. | Access review across roles. | BR-CUS-005, BR-SEC-003, BR-SEC-004 |
| BAC-33 | The policies customers rely on are approved and published: return and refund, delivery areas and charges, and tax and invoice treatment. | Policies are visible on the storefront in both languages. | BR-RET-002 |
| BAC-34 | Support arrangements for the period after launch are in place. | Named contacts and an agreed way of raising and tracking problems. | BR-MIG-010 |

Criteria BAC-22, BAC-29, BAC-30, BAC-31, BAC-33, and BAC-34 concern the readiness of the business, not only of the platform. A platform that passes every other criterion is still not ready to launch if they are not met.

---

## 30. Requirements Traceability Matrix

Every requirement is listed with its business objective, its source in BA-001, its proposed owner, its priority, its target release, and its acceptance reference.

- **Source Reference** uses identifiers that exist in BA-001 Version 1.1. Where BA-001 gives no identifier, the BA-001 section is cited.
- **Acceptance Criteria Reference** is a launch acceptance criterion from [Section 29](#29-business-acceptance-criteria), or "Section 14" where the requirement is accepted against its own row.
- Columns for functional requirements, use cases, implementation, and test cases will be added by later documents. They are deliberately absent.

| Business Requirement ID | Business Objective | Source Reference | Stakeholder (proposed owner) | Priority | Target Release | Acceptance Criteria Reference |
|---|---|---|---|---|---|---|
| BR-CAT-001 | OBJ-01 | CAP-A-02, CAP-S-02, BP-01 | Administrator (STK-02) | Must Have | R1 | BAC-01 |
| BR-CAT-002 | OBJ-01 | DEC-03, CAP-S-04, CAP-A-02 | Administrator (STK-02) | Must Have | R1 | BAC-01 |
| BR-CAT-003 | OBJ-01, OBJ-03 | BP-02, CAP-S-05, CAP-A-03 | Administrator (STK-02) | Must Have | R1 | BAC-01 |
| BR-CAT-004 | OBJ-03 | BP-02, CAP-A-03, ASM-06, RSK-18 | Inventory Manager (STK-03) | Must Have | R1 | BAC-29 |
| BR-CAT-005 | OBJ-01, OBJ-03 | BP-01, BP-03, CAP-S-05 | Inventory Manager (STK-03) | Must Have | R1 | BAC-01 |
| BR-CAT-006 | OBJ-01 | CAP-S-05, CAP-A-02, RSK-17 | Administrator (STK-02) | Must Have | R1 | BAC-29 |
| BR-CAT-007 | OBJ-01, OBJ-06 | CAP-A-02, BP-15 | Administrator (STK-02) | Must Have | R1 | BAC-01 |
| BR-CAT-008 | OBJ-02 | DEC-06, CAP-S-19, ASM-12 | Administrator (STK-02) | Must Have | R1 | BAC-02 |
| BR-CAT-009 | OBJ-01 | CAP-S-03 | Administrator (STK-02) | Should Have | R1 | BAC-01 |
| BR-CAT-010 | OBJ-08 | BA-001 §17.2 | Business Owner (STK-01) | Won't Have | R3 | Section 14 |
| BR-INV-001 | OBJ-03 | DEC-05, CON-11 | Inventory Manager (STK-03) | Must Have | R1 | BAC-08 |
| BR-INV-002 | OBJ-03 | BP-03, CAP-A-04, RSK-16 | Inventory Manager (STK-03) | Must Have | R1 | BAC-22 |
| BR-INV-003 | OBJ-03 | BP-04, CAP-A-04 | Inventory Manager (STK-03) | Must Have | R1 | BAC-08 |
| BR-INV-004 | OBJ-03 | BP-04, BP-05 | Inventory Manager (STK-03) | Must Have | R1 | BAC-09 |
| BR-INV-005 | OBJ-03 | BP-03, RSK-02 | Inventory Manager (STK-03) | Must Have | R1 | BAC-08 |
| BR-INV-006 | OBJ-03, OBJ-06 | BP-12, CAP-A-05, DEC-22 | Inventory Manager (STK-03) | Must Have | R1 | BAC-21 |
| BR-INV-007 | OBJ-03 | DEC-23, CAP-A-08, WF-04 | Inventory Manager (STK-03) | Must Have | R1 | BAC-20 |
| BR-INV-008 | OBJ-03, OBJ-06 | BP-12, BP-15, CAP-A-04 | Inventory Manager (STK-03) | Must Have | R1 | BAC-21 |
| BR-INV-009 | OBJ-03 | BP-13 | Inventory Manager (STK-03) | Must Have | R1 | BAC-21 |
| BR-INV-010 | OBJ-03 | BP-13, WF-05 | Inventory Manager (STK-03) | Must Have | R1 | BAC-21 |
| BR-INV-011 | OBJ-03, OBJ-07 | CAP-A-04, WF-04 | Inventory Manager (STK-03) | Should Have | R1 | BAC-27 |
| BR-INV-012 | OBJ-03 | BP-12, RSK-15, RSK-16 | Inventory Manager (STK-03) | Must Have | R1 | BAC-22 |
| BR-INV-013 | OBJ-06 | BP-12, BP-16, DEC-21 | Inventory Manager (STK-03) | Must Have | R1 | BAC-21 |
| BR-INV-014 | OBJ-03 | DEC-14, DEC-15, RSK-15, OQ-14, ASM-10 | Business Owner (STK-01) | Must Have | R1 | BAC-30 |
| BR-INV-015 | OBJ-08 | DEC-05, BA-001 §17.2 | Business Owner (STK-01) | Won't Have | R3 | Section 14 |
| BR-CUS-001 | OBJ-01, OBJ-02 | DEC-10, CAP-S-01 | Administrator (STK-02) | Must Have | R1 | BAC-05 |
| BR-CUS-002 | OBJ-02 | DEC-10, CAP-S-17 | Business Owner (STK-01) | Must Have | R1 | BAC-04 |
| BR-CUS-003 | OBJ-05 | CAP-S-16, CAP-A-13, DEC-24 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-04 |
| BR-CUS-004 | OBJ-01 | CAP-S-12 | Customer Support Representative (STK-06) | Should Have | R1 | BAC-05 |
| BR-CUS-005 | OBJ-06 | BP-15, CON-09, RSK-11 | Business Owner (STK-01) | Must Have | R1 | BAC-32 |
| BR-CUS-006 | OBJ-05 | CAP-S-09, WF-02 | Order Manager (STK-04) | Must Have | R1 | BAC-05 |
| BR-CUS-007 | OBJ-05 | CAP-S-15, DEC-24, DEC-06 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-25 |
| BR-CUS-008 | OBJ-02, OBJ-06 | CAP-S-18, DEC-10, RSK-20, OQ-15 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-06 |
| BR-CUS-009 | OBJ-05 | DEC-25, CAP-A-22 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-28 |
| BR-CUS-010 | OBJ-01 | CAP-S-16 | Customer Support Representative (STK-06) | Should Have | R1 | BAC-05 |
| BR-CUS-011 | OBJ-01 | CAP-S-07 | Business Owner (STK-01) | Could Have | R2 | Section 14 |
| BR-CUS-012 | OBJ-01 | CAP-S-14 | Business Owner (STK-01) | Could Have | R2 | Section 14 |
| BR-CUS-013 | OBJ-08 | BA-001 §17.2 | Business Owner (STK-01) | Won't Have | R3 | Section 14 |
| BR-SAL-001 | OBJ-01 | WF-01, CAP-S-08 | Business Owner (STK-01) | Must Have | R1 | BAC-07 |
| BR-SAL-002 | OBJ-01 | CAP-S-06 | Order Manager (STK-04) | Must Have | R1 | BAC-07 |
| BR-SAL-003 | OBJ-02 | DEC-10, CAP-S-17, CAP-S-08 | Order Manager (STK-04) | Must Have | R1 | BAC-04 |
| BR-SAL-004 | OBJ-02 | DEC-10, CAP-S-08, CAP-S-01 | Order Manager (STK-04) | Must Have | R1 | BAC-05 |
| BR-SAL-005 | OBJ-04 | BP-01 | Business Owner (STK-01) | Must Have | R1 | BAC-07 |
| BR-SAL-006 | OBJ-03 | BP-01, BP-03 | Inventory Manager (STK-03) | Must Have | R1 | BAC-08 |
| BR-SAL-007 | OBJ-01 | WF-01, CAP-S-08 | Order Manager (STK-04) | Must Have | R1 | BAC-07 |
| BR-SAL-008 | OBJ-04 | BP-11, WF-01, CAP-S-20 | Accountant (STK-05) | Must Have | R1 | BAC-07 |
| BR-SAL-009 | OBJ-02 | DEC-11, CAP-S-11 | Order Manager (STK-04) | Must Have | R1 | BAC-10 |
| BR-SAL-010 | OBJ-02, OBJ-04 | DEC-12, DEC-13, CAP-S-10 | Accountant (STK-05) | Must Have | R1 | BAC-11 |
| BR-SAL-011 | OBJ-04 | BP-09 | Order Manager (STK-04) | Must Have | R1 | BAC-12 |
| BR-SAL-012 | OBJ-01 | CAP-A-14 | Business Owner (STK-01) | Should Have | R2 | Section 14 |
| BR-ORD-001 | OBJ-01, OBJ-04 | BP-01, WF-01, CAP-A-09 | Order Manager (STK-04) | Must Have | R1 | BAC-13 |
| BR-ORD-002 | OBJ-05 | CAP-A-09 | Order Manager (STK-04) | Must Have | R1 | BAC-13 |
| BR-ORD-003 | OBJ-05 | BP-07, CAP-A-09 | Order Manager (STK-04) | Must Have | R1 | BAC-13 |
| BR-ORD-004 | OBJ-05 | BP-07, CAP-S-13 | Order Manager (STK-04) | Must Have | R1 | BAC-13 |
| BR-ORD-005 | OBJ-05 | DEC-18, CAP-A-20, WF-06, BP-05 | Order Manager (STK-04) | Must Have | R1 | BAC-18 |
| BR-ORD-006 | OBJ-04 | BP-06, CAP-A-09 | Order Manager (STK-04) | Must Have | R1 | BAC-14 |
| BR-ORD-007 | OBJ-04 | BP-06, BP-11 | Accountant (STK-05) | Must Have | R1 | BAC-14 |
| BR-ORD-008 | OBJ-05 | WF-02, WF-03, DEC-11 | Order Manager (STK-04) | Must Have | R1 | BAC-15 |
| BR-ORD-009 | OBJ-05 | BP-14, WF-01 | Order Manager (STK-04) | Must Have | R1 | BAC-16 |
| BR-ORD-010 | OBJ-05 | WF-02, WF-03, RSK-07 | Order Manager (STK-04) | Should Have | R1 | BAC-17 |
| BR-PAY-001 | OBJ-02, OBJ-04 | DEC-12, DEC-13, CAP-S-10 | Accountant (STK-05) | Must Have | R1 | BAC-11 |
| BR-PAY-002 | OBJ-02 | DEC-12, WF-02 | Accountant (STK-05) | Must Have | R1 | BAC-11 |
| BR-PAY-003 | OBJ-02 | DEC-13, WF-03 | Accountant (STK-05) | Must Have | R1 | BAC-11 |
| BR-PAY-004 | OBJ-04 | BP-08 | Accountant (STK-05) | Must Have | R1 | BAC-12 |
| BR-PAY-005 | OBJ-04 | CAP-A-10, BP-09 | Accountant (STK-05) | Must Have | R1 | BAC-26 |
| BR-PAY-006 | OBJ-04 | BP-07 | Accountant (STK-05) | Must Have | R1 | BAC-13 |
| BR-PAY-007 | OBJ-04 | BP-09, RSK-03 | Accountant (STK-05) | Must Have | R1 | BAC-12 |
| BR-PAY-008 | OBJ-04 | DEC-19, CAP-A-10, WF-05 | Accountant (STK-05) | Must Have | R1 | BAC-19 |
| BR-PAY-009 | OBJ-03, OBJ-04 | BP-08, BP-05 | Accountant (STK-05) | Must Have | R1 | BAC-12 |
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
| BR-FUL-001 | OBJ-02, OBJ-05 | DEC-11, WF-02 | Order Manager (STK-04) | Must Have | R1 | BAC-15 |
| BR-FUL-002 | OBJ-02, OBJ-05 | DEC-11, WF-03 | Order Manager (STK-04) | Must Have | R1 | BAC-16 |
| BR-FUL-003 | OBJ-05 | WF-02, CAP-A-11 | Order Manager (STK-04) | Must Have | R1 | BAC-15 |
| BR-FUL-004 | OBJ-05 | WF-02 | Order Manager (STK-04) | Should Have | R1 | BAC-15 |
| BR-FUL-005 | OBJ-05 | WF-02, CAP-A-11, TBD-07 | Order Manager (STK-04) | Must Have | R1 | BAC-15 |
| BR-FUL-006 | OBJ-05 | CAP-A-11, CAP-S-13 | Order Manager (STK-04) | Should Have | R1 | BAC-15 |
| BR-FUL-007 | OBJ-05 | WF-02, BP-07 | Order Manager (STK-04) | Must Have | R1 | BAC-15 |
| BR-FUL-008 | OBJ-05 | WF-03, CAP-A-12 | Order Manager (STK-04) | Must Have | R1 | BAC-16 |
| BR-FUL-009 | OBJ-05 | WF-03, DEC-24 | Order Manager (STK-04) | Must Have | R1 | BAC-16 |
| BR-FUL-010 | OBJ-05, OBJ-06 | WF-03, BP-14, OQ-19 | Order Manager (STK-04) | Must Have | R1 | BAC-16 |
| BR-FUL-011 | OBJ-05 | BP-14, WF-03 | Order Manager (STK-04) | Must Have | R1 | BAC-16 |
| BR-FUL-012 | OBJ-05 | WF-02, RSK-07, RSK-05, OQ-08 | Order Manager (STK-04) | Must Have | R1 | BAC-17 |
| BR-FUL-013 | OBJ-03, OBJ-05 | WF-03, RSK-19, OQ-19 | Order Manager (STK-04) | Must Have | R1 | BAC-17 |
| BR-FUL-014 | OBJ-05, OBJ-08 | TBD-07, BA-001 §23 | Order Manager (STK-04) | Could Have | R2 | Section 14 |
| BR-RET-001 | OBJ-05 | WF-05, BA-001 §17.2 | Customer Support Representative (STK-06) | Should Have | R2 | Section 14 |
| BR-RET-002 | OBJ-05 | WF-05, TBD-09, RSK-22 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-33 |
| BR-RET-003 | OBJ-04, OBJ-06 | DEC-19, BP-15, WF-05 | Accountant (STK-05) | Must Have | R1 | BAC-19 |
| BR-RET-004 | OBJ-04 | DEC-19, WF-05, CAP-A-10 | Accountant (STK-05) | Must Have | R1 | BAC-19 |
| BR-RET-005 | OBJ-03 | WF-05, BP-13 | Inventory Manager (STK-03) | Should Have | R2 | Section 14 |
| BR-RET-006 | OBJ-03 | BP-13, BP-12, WF-05 | Inventory Manager (STK-03) | Must Have | R1 | BAC-21 |
| BR-RET-007 | OBJ-04, OBJ-07 | WF-05, BP-16 | Accountant (STK-05) | Should Have | R1 | BAC-19 |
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
| BR-LOC-003 | OBJ-02 | CAP-S-19, DEC-06 | Business Owner (STK-01) | Must Have | R1 | BAC-02 |
| BR-LOC-004 | OBJ-02 | DEC-06, ASM-12, RSK-17 | Administrator (STK-02) | Must Have | R1 | BAC-02 |
| BR-LOC-005 | OBJ-02 | DEC-07, CAP-S-20 | Accountant (STK-05) | Must Have | R1 | BAC-03 |
| BR-LOC-006 | OBJ-02 | DEC-06 | Business Owner (STK-01) | Must Have | R1 | BAC-02 |
| BR-LOC-007 | OBJ-02, OBJ-05 | DEC-04, CAP-S-09 | Order Manager (STK-04) | Must Have | R1 | BAC-10 |
| BR-LOC-008 | OBJ-02 | DEC-06, DEC-24, CAP-S-15 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-25 |
| BR-LOC-009 | OBJ-06 | OQ-13 | Administrator (STK-02) | Should Have | R1 | BAC-31 |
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
| BR-SEC-001 | OBJ-06 | DEC-20, CAP-A-17, BP-15 | Administrator (STK-02) | Must Have | R1 | BAC-23 |
| BR-SEC-002 | OBJ-06 | BP-15, ASM-03 | Business Owner (STK-01) | Should Have | R1 | BAC-23 |
| BR-SEC-003 | OBJ-06 | BP-15, CON-09, RSK-11 | Business Owner (STK-01) | Must Have | R1 | BAC-32 |
| BR-SEC-004 | OBJ-06 | BP-15, RSK-11 | Accountant (STK-05) | Must Have | R1 | BAC-32 |
| BR-SEC-005 | OBJ-06 | BP-15 | Administrator (STK-02) | Must Have | R1 | BAC-23 |
| BR-SEC-006 | OBJ-06 | DEC-21, CAP-A-19, BP-16 | Administrator (STK-02) | Must Have | R1 | BAC-24 |
| BR-SEC-007 | OBJ-06 | BP-16 | Administrator (STK-02) | Must Have | R1 | BAC-24 |
| BR-SEC-008 | OBJ-04, OBJ-06 | BP-15, DEC-19 | Accountant (STK-05) | Must Have | R1 | BAC-23 |
| BR-SEC-009 | OBJ-03, OBJ-06 | BP-15, BP-12 | Inventory Manager (STK-03) | Must Have | R1 | BAC-23 |
| BR-SEC-010 | OBJ-06 | BP-15, CAP-S-18, RSK-20 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-06 |
| BR-NOT-001 | OBJ-05 | DEC-24, CAP-S-15, WF-01 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-25 |
| BR-NOT-002 | OBJ-04, OBJ-05 | DEC-24, BP-08 | Customer Support Representative (STK-06) | Should Have | R1 | BAC-25 |
| BR-NOT-003 | OBJ-05 | DEC-24, CAP-S-13 | Customer Support Representative (STK-06) | Should Have | R1 | BAC-25 |
| BR-NOT-004 | OBJ-05 | DEC-24, WF-02 | Customer Support Representative (STK-06) | Should Have | R1 | BAC-25 |
| BR-NOT-005 | OBJ-05 | DEC-24, WF-03 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-16 |
| BR-NOT-006 | OBJ-05 | DEC-18, DEC-24, WF-06 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-18 |
| BR-NOT-007 | OBJ-04, OBJ-05 | DEC-19, DEC-24 | Customer Support Representative (STK-06) | Must Have | R1 | BAC-19 |
| BR-NOT-008 | OBJ-05 | RSK-07, RSK-19, CAP-A-01 | Order Manager (STK-04) | Should Have | R1 | BAC-17 |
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
| BR-MIG-001 | OBJ-08 | DEC-01, OQ-01, RSK-17 | Business Owner (STK-01) | Must Have | R1 | BAC-29 |
| BR-MIG-002 | OBJ-03, OBJ-08 | DEC-01, OQ-01, RSK-16 | Inventory Manager (STK-03) | Must Have | R1 | BAC-22 |
| BR-MIG-003 | OBJ-06 | DEC-01, OQ-01, ASM-09 | Business Owner (STK-01) | Could Have | R1 | Section 14 |
| BR-MIG-004 | OBJ-03, OBJ-08 | RSK-17, RSK-18, RSK-21 | Administrator (STK-02) | Must Have | R1 | BAC-29 |
| BR-MIG-005 | OBJ-03 | RSK-16, BP-12 | Inventory Manager (STK-03) | Must Have | R1 | BAC-22 |
| BR-MIG-006 | OBJ-03 | RSK-16, BP-12, DEC-22 | Inventory Manager (STK-03) | Must Have | R1 | BAC-22 |
| BR-MIG-007 | OBJ-08 | DEC-01, RSK-12 | Business Owner (STK-01) | Must Have | R1 | BAC-31 |
| BR-MIG-008 | OBJ-06, OBJ-08 | RSK-12, ASM-03 | Administrator (STK-02) | Must Have | R1 | BAC-31 |
| BR-MIG-009 | OBJ-08 | CON-08, RSK-09, SC-09 | Business Owner (STK-01) | Must Have | R1 | BAC-31 |
| BR-MIG-010 | OBJ-08 | RSK-12, SC-09 | Business Owner (STK-01) | Should Have | R1 | BAC-34 |
| BR-MIG-011 | OBJ-08 | ASM-09, OQ-01, RSK-21 | Business Owner (STK-01) | Could Have | R1 | Section 14 |

### 30.1 Traceability Check

| Check | Result |
|---|---|
| Requirements with a unique identifier | 168 of 168 |
| Requirements linked to at least one business objective | 168 of 168 |
| Requirements with at least one BA-001 source | 168 of 168 |
| Source identifiers that exist in BA-001 Version 1.1 | All; 6 sources cite a BA-001 section because BA-001 gives the item no identifier |
| Requirements with a proposed owner | 168 of 168 |
| Release 1 Must Have and Should Have requirements mapped to a launch acceptance criterion | 151 of 151 |
| Pending Decision requirements that name the decision they wait on | 11 of 11 |
| Approved decisions (DEC) | 22 of 25 cited by at least one requirement. Not cited: DEC-02, DEC-16, DEC-17 |
| Business objectives (OBJ) | 8 of 8 cited by at least one requirement |
| Storefront capabilities (CAP-S) | 20 of 20 cited by at least one requirement |
| Dashboard capabilities (CAP-A) | 22 of 22 cited by at least one requirement |
| Workflows (WF) | 6 of 6 cited by at least one requirement |
| Core business principles (BP) | 17 of 17 cited by at least one requirement |

DEC-02, DEC-16, and DEC-17 fix the business model and its exclusions. They are not cited as the source of any requirement because they state what the platform will not do. They are recorded as scope exclusions in [Section 8.2](#82-out-of-scope) and as constraint CON-01.

---

## 31. Unresolved Business Decisions

No answer has been assumed for any decision below. Owners and target dates are to be assigned by the Business Owner.

### 31.1 Classification

| Class | Meaning |
|---|---|
| **Launch-critical** | A safe commercial launch is not possible without the decision, and it shapes core design. It should be made first. |
| **Required before implementation** | The affected area cannot be designed or built correctly without the decision. |
| **Required before commercial launch** | The decision does not block building, but the business cannot go live without it. |
| **Deferrable** | The decision can wait until after launch without harm. |

### 31.2 Summary

| Class | Decisions |
|---|---|
| Launch-critical | 5 |
| Required before implementation | 23 |
| Required before commercial launch | 11 |
| Deferrable | 3 |
| **Total** | **42** |

### 31.3 Decisions

The **BA-001 Reference** column shows the BA-001 item each decision comes from or relates to. Several decisions here divide one BA-001 item into its parts.

**Launch-critical**

| ID | Decision | BA-001 Reference | Requirements affected |
|---|---|---|---|
| UBD-01 | Existing retail inventory synchronization: how stock sold over the counter is kept in step with the stock offered online. | OQ-14 | BR-INV-002, BR-INV-005, BR-INV-012, BR-INV-014, BR-MIG-006 |
| UBD-11 | Payment gateway selection. | TBD-06 | BR-SAL-010, BR-PAY-001, BR-PAY-004, BR-PAY-007, BR-PAY-008, BR-RET-004 |
| UBD-22 | Tax requirements: which taxes apply and how they appear in prices and totals. | TBD-10 | BR-SAL-008 |
| UBD-29 | Legal and regulatory obligations, including consumer protection, personal data, and record retention. | OQ-10 | BR-CUS-005, BR-ORD-006, BR-SEC-003, BR-MIG-003 |
| UBD-30 | Decision-maker and approver for business documents and release decisions. | OQ-12 | BR-MIG-009 |

**Required before implementation**

| ID | Decision | BA-001 Reference | Requirements affected |
|---|---|---|---|
| UBD-02 | Existing inventory and sales systems: what the business uses today, and whether the platform must work alongside any of it. | OQ-01 | BR-MIG-001, BR-MIG-002, BR-MIG-007 |
| UBD-03 | Product data import requirements: whether existing product information will be loaded, and in what form it exists. | OQ-01 | BR-MIG-001 |
| UBD-04 | Historical data migration: whether any historical sales, order, or customer records are brought into the platform. | OQ-01 | BR-MIG-003, BR-MIG-011 |
| UBD-06 | Existing SKU standards: whether items already carry identifiers, and the standard to be used. | OQ-01 | BR-CAT-004, BR-MIG-004 |
| UBD-07 | Exchange rate source. | TBD-11 | BR-CUR-003 |
| UBD-08 | Exchange rate update frequency. | TBD-11 | BR-CUR-003 |
| UBD-09 | Currency rounding, including how KHR amounts are rounded and presented. | TBD-11 | BR-CUR-002, BR-CUR-009, BR-LOC-005 |
| UBD-10 | Payment settlement currencies and the currencies the payment gateway accepts. | OQ-16 | BR-PAY-001, BR-PAY-010, BR-CUR-005 |
| UBD-12 | Delivery provider selection: internal personnel, third-party providers, or both, and how the delivery party records assignments, confirmation, and cash. | TBD-07, OQ-07 | BR-PAY-012, BR-FUL-001, BR-FUL-005 to BR-FUL-007, BR-FUL-014, BR-NOT-004 |
| UBD-13 | Delivery service areas. | OQ-03 | BR-CUS-006, BR-SAL-009, BR-FUL-001, BR-LOC-007 |
| UBD-14 | Delivery pricing. | TBD-08 | BR-SAL-008 |
| UBD-15 | Inventory reservation expiration: how long an unpaid or unconfirmed order holds stock. | OQ-17 | BR-INV-004, BR-PAY-009 |
| UBD-16 | Guest order verification: what a guest must present to view or act on an order. | OQ-15 | BR-CUS-008, BR-SEC-010 |
| UBD-17 | Pickup verification: how the person collecting is verified. | OQ-19 | BR-FUL-010, BR-NOT-005 |
| UBD-21 | Refund policies: when refunds are due, by what method, in which currency, and how quickly. | TBD-09 | BR-PAY-008, BR-RET-004 |
| UBD-23 | Invoice requirements: what invoices or receipts must be issued and what they must contain. | TBD-10 | BR-RPT-009 |
| UBD-24 | Administration Dashboard languages. | OQ-13 | BR-LOC-009, BR-MIG-008 |
| UBD-25 | Notification channels and providers. | OQ-18 | BR-CUS-003, BR-CUS-007, BR-FUL-009, BR-LOC-008, BR-NOT-001 to BR-NOT-008 |
| UBD-31 | Specific product categories and their structure. | TBD-03 | BR-CAT-002, BR-CAT-003 |
| UBD-32 | Physical store locations and pickup locations, and how goods reach a pickup location that is not the inventory location. | TBD-04, TBD-05 | BR-INV-001, BR-SAL-009, BR-FUL-002, BR-FUL-008 |
| UBD-34 | Expected customer and order volume. | TBD-14, TBD-15 | — |
| UBD-35 | Operational budget. | TBD-16 | — |
| UBD-40 | Cancellation policy: up to which stage an order may be cancelled, by whom, and whether customers may cancel for themselves. | WF-06 | BR-ORD-005 |

**Required before commercial launch**

| ID | Decision | BA-001 Reference | Requirements affected |
|---|---|---|---|
| UBD-05 | Opening inventory quantities: how and when stock is counted and approved as the opening position. | OQ-01 | BR-MIG-005, BR-MIG-006 |
| UBD-18 | Uncollected pickup orders: the holding period and what happens afterwards, including for unpaid orders. | OQ-19 | BR-ORD-010, BR-PAY-003, BR-FUL-013 |
| UBD-19 | Failed delivery procedures, including refused cash-on-delivery orders and the handover of collected cash. | OQ-08 | BR-ORD-010, BR-PAY-002, BR-PAY-010, BR-PAY-012, BR-FUL-012 |
| UBD-20 | Return eligibility: conditions and time limits. | TBD-09 | BR-RET-001, BR-RET-002, BR-RET-005 |
| UBD-26 | Customer support channels. | TBD-12 | BR-CUS-009 |
| UBD-27 | Staff responsibilities: who holds which role, and which actions need a second person. | ASM-03 | BR-ADM-008, BR-SEC-001, BR-SEC-002, BR-SEC-004, BR-SEC-005, BR-SEC-008, BR-SEC-009, BR-MIG-007, BR-MIG-008 |
| UBD-28 | Commercial launch readiness: the criteria and who signs them off. | CON-08, RSK-09 | BR-MIG-009 |
| UBD-33 | Business operating hours. | TBD-13 | BR-NOT-005 |
| UBD-36 | Commercial launch date. | TBD-17 | — |
| UBD-37 | Official business name and platform name. | TBD-01, TBD-02 | — |
| UBD-41 | Minimum product information required before a product may be published. | RSK-17 | BR-CAT-006 to BR-CAT-008, BR-LOC-004, BR-MIG-004 |

**Deferrable**

| ID | Decision | BA-001 Reference | Requirements affected |
|---|---|---|---|
| UBD-38 | Release placement of wishlist and of ratings and reviews. | CAP-S-07, CAP-S-14 | BR-CUS-011, BR-CUS-012 |
| UBD-39 | Advanced procurement policies: purchase order approval levels and supplier payment terms. | WF-04 | BR-SUP-007 |
| UBD-42 | Whether purchase cost is recorded from launch or from Release 2. | CAP-A-07 | BR-SUP-005 |

### 31.4 Coverage of BA-001

Every decision that remains open in BA-001 Version 1.1 is carried into this document. BA-001 has 30 open or partly resolved items.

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

BA-001 items OQ-02, OQ-04, OQ-05, OQ-06, OQ-09, and OQ-11 were resolved in Version 1.1 and are not carried. Decisions in this document with no TBD or OQ reference were identified during requirements analysis; their reference column cites the BA-001 item that gave rise to them.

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

---

## 33. Document Revision History

| Version | Date | Author | Status | Description |
|---|---|---|---|---|
| 1.0 | 2026-12-06 | Business Analysis | Draft — Pending Review | Initial draft of the Business Requirements Document, derived from BA-001 Version 1.1. |
