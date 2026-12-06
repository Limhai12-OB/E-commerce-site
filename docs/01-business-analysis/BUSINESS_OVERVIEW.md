# Business Overview — Commercial E-commerce Platform

## 1. Document Information

| Field | Value |
|---|---|
| Document ID | BA-001 |
| Document Title | Business Overview |
| Document Type | Business Overview |
| Version | 1.2 |
| Status | Consolidated Planning Baseline — Pending Formal Business Approval |
| Project Type | Commercial E-commerce Platform |
| Business Model | Single-Vendor Retail |
| Initial Market | Cambodia |
| Date Prepared | 2026-12-06 (Version 1.0) |
| Date Revised | 2026-12-06 (Version 1.1); 2026-12-06 (Version 1.2) |
| Prepared By | Business Analysis |
| Reviewers / Approvers | The project owner proposes; the Business Owner approves (SEL-01). No formal approval has been given. |
| File Location | `docs/01-business-analysis/BUSINESS_OVERVIEW.md` |
| Child Documents | BA-002 Business Requirements (Version 1.1); BA-003 Stakeholder Analysis (Version 1.1); BA-004 User Personas (Version 1.1); BA-005 Business Rules (Version 1.1). All in `docs/01-business-analysis/`. |
| Next Planned Document | `docs/02-requirements/SRS.md` (not yet started) |

### 1.1 Purpose of This Document

This document is the foundation for all later business, product, and technical documentation. It records what the business intends to build, for whom, and under which principles, and it makes explicit what has **not** yet been decided.

It is a business-level document. It does not define detailed requirements, business rules, permissions, architecture, database design, or API contracts. Those belong to later documents.

### 1.2 How to Read This Document

Every significant statement is given one of four labels. A statement's label determines how much later work may rely on it.

| Label | Meaning | How later documents may use it |
|---|---|---|
| **Confirmed** | Stated by the business as established context for this project. | May be relied on. Changing it requires a recorded revision of this document. |
| **Proposed** | A recommended direction that has not been approved. | May be used for planning, but must be approved before it is treated as a commitment. |
| **Assumption** | Something taken as true so that work can proceed, without confirmation. | Must be validated. If it proves false, dependent work must be reviewed. |
| **TBD** | An open decision with no answer yet. | Must not be answered by guesswork. Dependent work is blocked or kept flexible. |
| **Resolved** | A previously open item that has since been decided. The entry is kept for traceability and cites the decision that resolved it. | Rely on the cited decision. |
| **Selected** | A policy chosen by the project owner at a decision checkpoint. It is pending formal approval by the Business Owner. *(Added in Version 1.2.)* | May be used as the planning baseline for requirements work. It is not a formally approved policy, and a selection marked conditional must not be treated as settled. |

**Version 1.1.** This version records the business decisions approved by the project owner after Version 1.0. They are registered with `DEC-` identifiers in [Section 3.1](#31-approved-business-decisions-version-11) and [Section 17.4](#174-release-1-inclusions-approved-in-version-11) and are **Confirmed**. No identifier from Version 1.0 has been removed or renumbered. Items that no longer apply are kept and marked as resolved or superseded. New items continue the existing numbering. Changes are summarized in [Section 25](#25-document-revision-history).

**Version 1.2.** This version consolidates the policies the project owner selected at three decision checkpoints held after the business analysis documents were drafted. They are registered with `SEL-` identifiers in [Section 3.2](#32-policies-selected-at-checkpoints-a-b-and-c-version-12) and are **Selected**, not Confirmed: under the selected governance model the project owner proposes and the Business Owner approves (SEL-01), and no formal approval has been given. Decisions DEC-01 to DEC-25 keep their Confirmed label as established business context. No identifier from an earlier version has been renumbered or reused.

### 1.3 Reference Identifiers

Items in this document carry stable identifiers so that later documents can cite them.

| Prefix | Item | Section |
|---|---|---|
| `DEC-` | Approved business decision | [3.1](#31-approved-business-decisions-version-11), [17.4](#174-release-1-inclusions-approved-in-version-11) |
| `SEL-` | Policy selected by the project owner, pending formal approval | [3.2](#32-policies-selected-at-checkpoints-a-b-and-c-version-12) |
| `OBJ-` | Business objective | [6](#6-business-objectives) |
| `STK-` | Stakeholder | [9](#9-business-stakeholders) |
| `CAP-S-` | Customer Storefront capability | [14](#14-core-business-capabilities) |
| `CAP-A-` | Administration Dashboard capability | [14](#14-core-business-capabilities) |
| `WF-` | Business workflow | [15](#15-high-level-business-workflows) |
| `BP-` | Core business principle | [16](#16-core-business-principles) |
| `SC-` | Success criterion | [19](#19-business-success-criteria) |
| `ASM-` | Assumption | [20](#20-assumptions-and-constraints) |
| `CON-` | Constraint | [20](#20-assumptions-and-constraints) |
| `RSK-` | Business risk | [21](#21-business-risks) |
| `TBD-` | Unresolved business decision | [22](#22-unresolved-business-decisions) |
| `OQ-` | Additional open question raised during analysis | [22](#22-unresolved-business-decisions) |

---

## Table of Contents

1. [Document Information](#1-document-information)
2. [Executive Summary](#2-executive-summary)
3. [Business Background](#3-business-background)
4. [Business Problem Statement](#4-business-problem-statement)
5. [Business Vision](#5-business-vision)
6. [Business Objectives](#6-business-objectives)
7. [Business Model](#7-business-model)
8. [Target Market](#8-target-market)
9. [Business Stakeholders](#9-business-stakeholders)
10. [Platform Overview](#10-platform-overview)
11. [Business Scope](#11-business-scope)
12. [Customer Storefront Overview](#12-customer-storefront-overview)
13. [Administration Dashboard Overview](#13-administration-dashboard-overview)
14. [Core Business Capabilities](#14-core-business-capabilities)
15. [High-Level Business Workflows](#15-high-level-business-workflows)
16. [Core Business Principles](#16-core-business-principles)
17. [Preliminary Release Strategy](#17-preliminary-release-strategy)
18. [Preliminary Technical Direction](#18-preliminary-technical-direction)
19. [Business Success Criteria](#19-business-success-criteria)
20. [Assumptions and Constraints](#20-assumptions-and-constraints)
21. [Business Risks](#21-business-risks)
22. [Unresolved Business Decisions](#22-unresolved-business-decisions)
23. [Future Expansion Opportunities](#23-future-expansion-opportunities)
24. [Conclusion](#24-conclusion)
25. [Document Revision History](#25-document-revision-history)

---

## 2. Executive Summary

An **existing retail business** intends to build and operate a production-grade e-commerce platform for real commercial use. It is a **single-vendor** platform: the business sells physical products that it owns or controls directly to customers. It sells general products across multiple categories. There are no third-party sellers.

The initial market is **Cambodia**. The storefront will be offered in **Khmer and English**. Prices are set in **USD**, and **KHR** prices are converted from USD. Customers may buy as **guests or registered customers**. Orders are fulfilled by **home delivery or in-store pickup**. Delivery orders are paid **online or in cash on delivery**; pickup orders are paid **online or at pickup**. Stock is held at a **single inventory location** at launch.

Within the physical store, the platform covers online orders and pickup only. **Point of Sale (POS) is outside the initial scope.** The store continues to sell over the counter from its own records. To keep those sales from consuming stock offered online, the project owner has selected a **separate online stock allocation** within the single inventory location (SEL-04, [Section 16.7](#167-inventory-allocation-model-version-12)). This answers the question that Version 1.1 recorded as launch-critical ([OQ-14](#222-additional-open-questions-raised-during-analysis)).

The platform consists of two applications:

- a **Customer Storefront**, where customers discover products, place orders, pay, and track purchases; and
- an **Administration Dashboard**, where authorized staff run the business: products, inventory, orders, payments, fulfillment, customers, and reporting.

The platform is to be delivered through a controlled Software Development Life Cycle in staged releases. A three-release strategy is proposed: commercial launch, business operations, and business growth. A technology stack is also proposed. Neither is final.

Version 1.1 resolved several decisions that were open in Version 1.0 and added eight operational controls to the commercial launch scope ([Section 17.4](#174-release-1-inclusions-approved-in-version-11)).

Version 1.2 records 42 selections made by the project owner at Checkpoints A, B, and C ([Section 3.2](#32-policies-selected-at-checkpoints-a-b-and-c-version-12)). They cover decision authority, staffing, the inventory model, delivery and pickup, catalog, cancellation and returns, customer accounts and support, localization, accessibility, and commercial readiness. Three subjects were deliberately left open: delivery pricing, the return eligibility period, and tax and invoicing. Detailed payment and currency policies were postponed at the project owner's request (SEL-42). The business and platform names, the exact product categories, the store and pickup address, operating hours, legal obligations, staff assignments, expected volumes, budget, and launch date also remain open. The status of every open decision is kept in one register in BA-002 ([Section 22.4](#224-authoritative-decision-register)).

This document does not authorize implementation. It is a consolidated planning baseline. It has not been formally approved by the Business Owner.

---

## 3. Business Background

**Confirmed context**

- The project is a real commercial undertaking. It is not an academic, demonstration, or portfolio project.
- The business is an existing retail business ([DEC-01](#31-approved-business-decisions-version-11)). The platform adds an online sales channel to it; it does not start a new business.
- The business will sell physical products directly to customers through its own online platform.
- The business owns or controls its products and inventory.
- The business will serve customers online, with home delivery and in-store pickup. Sales made over the counter in the physical store remain outside the platform ([DEC-14](#31-approved-business-decisions-version-11), [DEC-15](#31-approved-business-decisions-version-11)).
- The initial market is Cambodia, trading in USD and KHR.
- The project will follow a professional SDLC, with business analysis, requirements, design, architecture, implementation, testing, and deployment completed in controlled stages.

**Not yet established**

The following background is not available and has not been assumed. It is needed to complete later analysis.

- The official name of the business ([TBD-01](#22-unresolved-business-decisions)).
- The specific product categories. It is confirmed that the business sells general products across multiple categories ([DEC-03](#31-approved-business-decisions-version-11)); the category list has not been provided ([TBD-03](#22-unresolved-business-decisions)).
- Where the business physically operates ([TBD-04](#22-unresolved-business-decisions), [TBD-05](#22-unresolved-business-decisions)).
- How the business operates today, beyond what the project owner has stated. Stock is managed with paper or manual records (SEL-03); no point-of-sale system, spreadsheet, or electronic stock record is assumed. The verified product catalog and the opening stock will be brought into the platform, and historical records only if the business finds it needs them (SEL-39). The rest of current operations remains to be documented ([OQ-01](#222-additional-open-questions-raised-during-analysis)).
- How much of each product is allocated to online sale at opening, and who approves a transfer between the store's stock and the online allocation. The approach itself is selected (SEL-04); the quantities and the authority are not (BA-002 UBD-61).

### 3.1 Approved Business Decisions (Version 1.1)

The project owner has approved the decisions below. They are **Confirmed**.

| ID | Decision | Approved value | Effect on this document |
|---|---|---|---|
| DEC-01 | Business type | Existing retail business | Resolves the first part of OQ-01. Supersedes ASM-08. |
| DEC-02 | Business model | Single-vendor retail | Reaffirms CON-01. |
| DEC-03 | Product types | General products across multiple categories | Partly resolves TBD-03. |
| DEC-04 | Target market | Cambodia | Reaffirms CON-03. |
| DEC-05 | Inventory locations at launch | Single location | Resolves OQ-09. Adds CON-11. |
| DEC-06 | Storefront languages | Khmer and English | Resolves OQ-02. Adds CON-12. |
| DEC-07 | Supported currencies | USD and KHR | Reaffirms CON-04. |
| DEC-08 | Base pricing currency | USD | Resolves OQ-11. Partly resolves TBD-11. Adds BP-17. |
| DEC-09 | Secondary currency pricing | KHR converted from USD | Resolves OQ-11. Partly resolves TBD-11. Adds BP-17. |
| DEC-10 | Checkout | Guest and registered checkout | Resolves OQ-05. Adds CON-14. |
| DEC-11 | Fulfillment | Home delivery and in-store pickup | Reaffirms CON-06. |
| DEC-12 | Delivery payment | Online payment or cash on delivery | Refines CON-05. |
| DEC-13 | Pickup payment | Online payment or pay at pickup | Resolves OQ-06. Refines CON-05. |
| DEC-14 | Physical store sales | Online orders and pickup only within platform scope | Resolves OQ-04. Raises OQ-14. |
| DEC-15 | Point of Sale (POS) | Outside initial platform scope | Resolves OQ-04. Adds CON-15. Raises OQ-14. |
| DEC-16 | Third-party sellers | Not supported | Reaffirms CON-01. |
| DEC-17 | Marketplace functionality | Not supported | Reaffirms CON-01. |

Decisions DEC-18 to DEC-25, which add capabilities to the commercial launch scope, are registered in [Section 17.4](#174-release-1-inclusions-approved-in-version-11).

### 3.2 Policies Selected at Checkpoints A, B, and C (Version 1.2)

The project owner selected the policies below at three decision checkpoints. Each is **Selected**: it is the planning baseline, and it is pending formal approval by the Business Owner. The wording in the "Selected policy" column is the project owner's. Where a subject was left open at a checkpoint, the row says so.

| ID | Checkpoint | Decision | Selected policy | Status | Effect on this document |
|---|---|---|---|---|---|
| SEL-01 | A | Decision-making authority | Project owner proposes; business owner approves | Selected | Answers OQ-12. See [Section 3.3](#33-decision-authority-version-12). |
| SEL-02 | A | Staff organization | One employee may hold multiple business roles | Selected | Establishes ASM-03 as policy. A role is not a headcount. |
| SEL-03 | A | Existing inventory management | Paper or manual records | Selected | Partly answers OQ-01. No electronic stock system is assumed. |
| SEL-04 | A | Inventory synchronization | Separate online inventory allocation | Selected | Answers OQ-14. Supersedes ASM-10. Adds CON-17. [Section 16.7](#167-inventory-allocation-model-version-12). |
| SEL-05 | A | Opening inventory | Physical stock count and verified initial import | Selected | Partly answers OQ-01. Response to RSK-16. |
| SEL-06 | A | SKU strategy | Every sellable product or variant has a unique SKU | Selected | Establishes ASM-06 as policy. Applies BP-02. |
| SEL-07 | A | Inventory reservation | Reserve when an order is placed | Selected | Applies BP-04. Consistent with WF-01. |
| SEL-08 | A | Unpaid online reservation duration | 15 minutes, subject to payment provider compatibility | Selected — conditional | Partly answers OQ-17. Not applied automatically to accepted cash-on-delivery or pay-at-pickup orders. |
| SEL-09 | A | Inventory deduction | Delivery dispatch or confirmed pickup collection | Selected | New. [Section 16.7](#167-inventory-allocation-model-version-12). |
| SEL-10 | A | Sensitive operations | Separate approval and execution, with business owner oversight | Selected | Applies BP-15. See [Section 3.3](#33-decision-authority-version-12). |
| SEL-11 | B | Delivery operating model | Own delivery staff and third-party providers | Selected | Partly answers TBD-07. No provider is selected. |
| SEL-12 | B | Initial delivery coverage | Phnom Penh, expand later | Selected | Partly answers OQ-03. Adds CON-18. Detailed boundaries remain open. |
| SEL-13 | B | Delivery pricing | Undecided | Undecided | TBD-08 stays open. An undefined charge is not free delivery. |
| SEL-14 | B | Delivery assignment | Manual assignment by authorized staff | Selected | WF-02. |
| SEL-15 | B | Delivery confirmation | Authorized staff confirmation | Selected | Partly answers OQ-07. WF-02. |
| SEL-16 | B | Pickup verification | Unique pickup code with staff verification | Selected | Partly answers OQ-19. WF-03. |
| SEL-17 | B | Pickup collection deadline | No fixed deadline; manual review | Selected | Partly answers OQ-19. |
| SEL-18 | B | Uncollected pickup orders | Notify customer, then authorized staff review | Selected | Partly answers OQ-19. See RSK-19 and RSK-24. |
| SEL-19 | B | Failed delivery | Staff review, reschedule or cancel, inspect returned goods | Selected | Partly answers OQ-08. Financial consequences are deferred with the payment policies. |
| SEL-20 | B | Fulfillment estimates | Configurable estimated time or date shown before order confirmation | Selected | New. An estimate is not a guarantee. |
| SEL-21 | C | Product categories | Multiple configurable categories; exact categories decided later | Selected | TBD-03 stays partly resolved. |
| SEL-22 | C | Product reviews | Registered customers with verified purchases only | Selected | CAP-S-14. The release in which reviews are delivered remains open. |
| SEL-23 | C | Out-of-stock visibility | Keep visible with out-of-stock indicator | Selected | New. |
| SEL-24 | C | Bilingual content ownership | Authorized catalog administrator maintains Khmer and English content | Selected | Response to RSK-17. Does not settle who owns the storefront experience as a whole. |
| SEL-25 | C | Customer cancellation eligibility | Requests before dispatch or pickup collection; staff review | Selected | WF-06. |
| SEL-26 | C | Return management | Basic return requests, inspection and tracking in Release 1 | Selected | WF-05. [Section 17.5](#175-release-1-inclusions-selected-in-version-12). |
| SEL-27 | C | Return eligibility period | Undecided; requires business policy | Undecided | TBD-09 stays open. |
| SEL-28 | C | Returned inventory | Inspect and classify before restoring sellable stock | Selected | Applies BP-13. |
| SEL-29 | C | Guest order verification | Order reference and verified contact through a secure mechanism | Selected | Answers OQ-15 as a policy. The mechanism is a design matter. |
| SEL-30 | C | Registration | Email and password | Selected | CAP-S-01. |
| SEL-31 | C | Customer support | Contact form and configurable business contact channels | Selected | Answers TBD-12 as a policy. The contact details themselves are still to be provided. |
| SEL-32 | C | Notifications | In-app for registered users and configurable external notifications for all customers | Selected | Partly answers OQ-18. No external channel or provider is selected. |
| SEL-33 | C | Default storefront language | Khmer, with English language switching | Selected | CAP-S-19. |
| SEL-34 | C | Administration Dashboard | English initially; localization-ready | Selected | Answers OQ-13. |
| SEL-35 | C | Responsive design | Mobile-first storefront; responsive administration dashboard | Selected | Sections 12 and 13. Consistent with ASM-05. |
| SEL-36 | C | Accessibility | WCAG 2.2 AA as design and testing target | Selected | A target. Not a statement of compliance. |
| SEL-37 | C | Cart persistence | Preserve across interrupted sessions without guaranteeing stock or prices | Selected | CAP-S-06. |
| SEL-38 | C | Tax and invoicing | Deferred until business and regulatory requirements are verified | Deferred | TBD-10 stays open. |
| SEL-39 | C | Existing data migration | Verified product catalog and opening inventory; historical data only if required | Selected | Partly answers OQ-01. Refines ASM-09. |
| SEL-40 | C | Customer policy publication | Publish delivery, cancellation, return and privacy policies before launch | Selected | Adds CON-19. Response to RSK-22. |
| SEL-41 | C | Commercial launch approval | Business owner approves after acceptance testing and operational readiness review | Selected | Adds CON-20. |
| SEL-42 | — | Detailed payment and currency policies | Postponed at the project owner's request | Deferred | TBD-06, TBD-11, and OQ-16 stay open. Adds CON-21. |

**What the selections do not change.** The confirmed context of Version 1.1 stands: an existing single-vendor retail business; general physical products in several categories; stock the business owns or controls; Cambodia; USD base pricing with KHR converted from USD; Khmer and English; guest and registered checkout; a single inventory location; home delivery and in-store pickup; online payment, cash on delivery, and payment at pickup; two separate applications; no marketplace, no third-party sellers, and no POS.

**What was postponed (SEL-42).** The payment gateway, provider eligibility, the online payment instruments offered, transaction and settlement currency, the exchange rate source and update policy, rounding, refund currency and refund execution, payment retry, late-payment handling, and settlement and reconciliation procedures. The payment methods of DEC-12 and DEC-13 and the financial principles BP-08 to BP-11 and BP-17 are unaffected. Requirements work may proceed on the modules that do not depend on these. Commercial launch may not (CON-21).

### 3.3 Decision Authority (Version 1.2)

**Selected (SEL-01).** The project owner proposes business decisions and the Business Owner (STK-01) approves them.

- The selections in Section 3.2 are proposals by the project owner under this model. They are the planning baseline.
- Formal approval by the Business Owner has not been recorded for this document or for any of BA-002 to BA-005.
- Whether the project owner and the Business Owner are the same person has not been stated. The two are treated as distinct responsibilities.
- Commercial launch is approved by the Business Owner after acceptance testing and an operational readiness review (SEL-41).

**Sensitive operations (SEL-10).** Approval and execution of a sensitive operation are separate, with oversight by the Business Owner. One employee may hold several roles (SEL-02), so the separation applies to people, not to roles: a person does not approve their own request merely because they hold two roles. Where there are too few staff to separate a step, the Business Owner's oversight is the control, under an arrangement the Business Owner approves. No monetary approval threshold has been set. Which operations are sensitive, and who approves each, is developed in BA-003 and BA-005.

---

## 4. Business Problem Statement

The business is an existing retailer. It needs a dependable way to sell its physical products online in Cambodia and to run the operations that follow each sale. No online platform currently exists for this project. How the business currently manages products, stock, orders, and payments has not yet been documented.

Selling online commercially creates operational problems that the platform must solve. These follow directly from the confirmed business model.

| # | Problem | Why it matters to the business |
|---|---|---|
| 1 | **Stock accuracy.** The same inventory serves online orders, delivery, and store pickup. | Selling stock that is not available leads to cancelled orders, refunds, and loss of customer trust. |
| 2 | **Payment certainty.** Orders may be paid online or in cash on delivery. | The business must know, reliably, which orders have actually been paid, and must not charge a customer twice. |
| 3 | **Two currencies.** Customers transact in USD and KHR. | Prices, payments, refunds, and reports must be unambiguous about currency and amount. |
| 4 | **Two fulfillment paths.** Orders are delivered or collected. | Each path has different steps, responsible staff, and completion conditions. |
| 5 | **Operational control.** Several staff roles act on products, stock, orders, and money. | The business must control who can do what and be able to see who did what. |
| 6 | **Record integrity.** Prices and products change over time. | Past orders must remain accurate for customer service, accounting, and dispute handling. |
| 7 | **Visibility.** The owner and managers need to understand business performance. | Decisions on stock, pricing, and growth depend on trustworthy information. |
| 8 | **Stock shared with the physical store.** The business also sells over the counter, outside this platform. | Stock sold in the store reduces what can be sold online. Unless the two are kept in step, the platform will offer stock that has already been sold. |
| 9 | **Two languages.** Customers are served in Khmer and English. | Product information and customer communication must be complete and consistent in both languages. |

The platform is intended to address these problems as one coherent system rather than through disconnected tools.

---

## 5. Business Vision

> **Proposed vision statement — pending Business Owner approval.**
>
> To operate a trusted online retail platform in Cambodia where customers can buy the business's products with confidence, pay in the way that suits them, and receive their orders by delivery or store pickup, supported by internal operations that are accurate, controlled, and accountable.

The vision rests on three ideas:

- **Customer confidence.** What the customer sees — price, availability, order status — is correct.
- **Operational integrity.** Stock, money, and orders are always accounted for.
- **Room to grow.** The platform can expand in products, locations, channels, and markets without being rebuilt.

---

## 6. Business Objectives

The objectives below are **Proposed**. They are derived from the confirmed business context and need Business Owner approval. No numeric targets are stated because no supporting business data has been provided; measurement is addressed in [Section 19](#19-business-success-criteria).

| ID | Objective | Description |
|---|---|---|
| OBJ-01 | Launch a commercial online sales channel | Enable customers in Cambodia to find, order, and pay for the business's products online. |
| OBJ-02 | Support local buying preferences | Serve customers in Khmer and English, with prices in USD and KHR, guest or registered checkout, home delivery or in-store pickup, and online payment, cash on delivery, or payment at pickup. |
| OBJ-03 | Protect inventory accuracy | Prevent overselling and keep every stock change traceable. |
| OBJ-04 | Protect financial accuracy | Record payments, refunds, and order values precisely, in the correct currency, without duplication. |
| OBJ-05 | Run fulfillment reliably | Move each order from confirmation to delivery or collection through clear, trackable steps. |
| OBJ-06 | Control and account for staff activity | Restrict sensitive operations to authorized staff and keep an audit record of important actions. |
| OBJ-07 | Give the business visibility | Provide the owner and managers with reliable information on sales, stock, orders, and customers. |
| OBJ-08 | Build for staged growth | Deliver in controlled releases on a foundation that supports later operational and growth capabilities. |

---

## 7. Business Model

### 7.1 Confirmed Characteristics

| Aspect | Confirmed position |
|---|---|
| Business type | An existing retail business (DEC-01). |
| Model | Single-vendor retail (DEC-02). |
| Seller | The business itself. No third-party sellers and no marketplace functionality. |
| Products | Physical general products across multiple categories (DEC-03). |
| Inventory | Owned or controlled by the business. |
| Sales relationship | Direct to customer. |
| Sales channels within the platform | Online shopping, with physical store pickup supported (DEC-14). |
| Sales channels outside the platform | Over-the-counter sales in the physical store. Point of Sale is outside the initial platform scope (DEC-15). |
| Initial market | Cambodia (DEC-04). |
| Storefront languages | Khmer and English (DEC-06). |
| Currencies | USD and KHR (DEC-07). |
| Pricing | Prices are set in USD. KHR prices are converted from USD (DEC-08, DEC-09). |
| Checkout | Guest and registered checkout (DEC-10). |
| Fulfillment methods | Home delivery; in-store pickup (DEC-11). |
| Payment methods for home delivery | Online payment; cash on delivery (DEC-12). |
| Payment methods for in-store pickup | Online payment; payment at pickup (DEC-13). |
| Inventory locations at launch | A single location (DEC-05). |
| Supply | Products are obtained from suppliers through procurement. |

### 7.2 Undetermined Characteristics

| Aspect | Status |
|---|---|
| Specific product categories and their structure | TBD ([TBD-03](#22-unresolved-business-decisions)). Categories are to be configurable; the exact categories are decided later (SEL-21). |
| Exchange rate source, update frequency, and rounding | TBD ([TBD-11](#22-unresolved-business-decisions)) |
| How store sales and online stock are kept in step | **Selected in Version 1.2:** a separate online stock allocation (SEL-04). Initial allocation quantities and transfer authority are open. |
| Payment gateway provider | TBD ([TBD-06](#22-unresolved-business-decisions)) |
| Delivery by internal personnel, third-party providers, or both | **Selected in Version 1.2:** both (SEL-11). The specific providers are TBD ([TBD-07](#22-unresolved-business-decisions)). |
| Delivery pricing | TBD ([TBD-08](#22-unresolved-business-decisions)). Left undecided at Checkpoint B (SEL-13). |
| Pricing, margin, and revenue expectations | Not provided. Not assumed. |

### 7.3 Business Model Overview

```mermaid
flowchart LR
    SUP[Suppliers] -->|Supply products| BUS[The Business<br/>owns or controls inventory]
    BUS -->|Sells directly| CUS[Customers in Cambodia]
    CUS -->|Pay online, cash on delivery,<br/>or at pickup · USD or KHR| BUS
    BUS -.->|Over-the-counter sales<br/>outside the platform| WALK[Walk-in customers]
    BUS -->|Home delivery| CUS
    BUS -->|In-store pickup| CUS
```

---

## 8. Target Market

| Aspect | Position | Label |
|---|---|---|
| Geography | Cambodia | Confirmed |
| Customer type | Customers buying physical products directly from the business | Confirmed |
| Currencies | USD and KHR | Confirmed |
| Payment preferences served | Home delivery: online payment or cash on delivery. In-store pickup: online payment or payment at pickup | Confirmed (DEC-12, DEC-13) |
| Purchasing with or without an account | Guest and registered checkout | Confirmed (DEC-10) |
| Pricing | Set in USD; KHR prices converted from USD | Confirmed (DEC-08, DEC-09) |
| Fulfillment preferences served | Home delivery and in-store pickup | Confirmed |
| Delivery coverage within Cambodia (cities, provinces) | Not defined | TBD ([OQ-03](#222-additional-open-questions-raised-during-analysis)) |
| Storefront languages | Khmer and English | Confirmed (DEC-06) |
| Administration Dashboard languages | Not defined | TBD ([OQ-13](#222-additional-open-questions-raised-during-analysis)) |
| Customer segments and demographics | Not defined; depends on product categories | TBD |
| Expected customer and order volume | Not defined | TBD ([TBD-14](#22-unresolved-business-decisions), [TBD-15](#22-unresolved-business-decisions)) |

No market size, growth, or customer behaviour statistics are included. None have been provided, and none have been assumed. If market research is available or commissioned, it should be referenced in a revision of this section.

International expansion is identified as a possible later step ([Section 23](#23-future-expansion-opportunities)), not as part of the initial market.

---

## 9. Business Stakeholders

The roles below are **preliminary business responsibilities**. They are not a permission model. One person may hold several roles, and roles may be merged or split once the organization is known. Detailed permissions will be defined in later documentation.

### 9.1 Stakeholder Summary

| ID | Stakeholder | Type | Primary application |
|---|---|---|---|
| STK-01 | Business Owner | Internal | Administration Dashboard |
| STK-02 | Administrator | Internal | Administration Dashboard |
| STK-03 | Inventory Manager | Internal | Administration Dashboard |
| STK-04 | Order Manager | Internal | Administration Dashboard |
| STK-05 | Accountant | Internal | Administration Dashboard |
| STK-06 | Customer Support Representative | Internal | Administration Dashboard |
| STK-07 | Delivery Personnel | Internal and external (SEL-11) | None required by the selected policies — see [OQ-07](#222-additional-open-questions-raised-during-analysis) |
| STK-08 | Supplier | External | None planned — see note below |
| STK-09 | Customer | External | Customer Storefront |

### 9.2 Responsibilities and Interests

| ID | Stakeholder | Responsibilities | Interests |
|---|---|---|---|
| STK-01 | **Business Owner** | Sets business direction and priorities. Approves policies, scope, budget, and releases. Resolves the open decisions in [Section 22](#22-unresolved-business-decisions). | Commercial viability, controlled cost, trustworthy reporting, protection of the business's reputation and assets. |
| STK-02 | **Administrator** | Manages staff accounts, roles, and system settings. Oversees day-to-day use of the Administration Dashboard. | A secure, stable, well-controlled system; clear accountability for staff actions. |
| STK-03 | **Inventory Manager** | Maintains stock accuracy. Manages stock movements, adjustments, and goods receiving. Identifies replenishment needs. | Accurate stock figures, traceable changes, no overselling, timely replenishment. |
| STK-04 | **Order Manager** | Reviews and progresses orders. Coordinates preparation, packaging, delivery assignment, and pickup readiness. Handles order exceptions. | Clear order status, smooth handover between steps, few fulfillment errors. |
| STK-05 | **Accountant** | Reconciles payments, cash-on-delivery collections, and refunds. Supports invoicing, tax, and financial reporting. | Precise, complete, auditable financial records in the correct currency. |
| STK-06 | **Customer Support Representative** | Answers customer enquiries. Assists with orders, deliveries, returns, and refund requests. | Fast access to accurate customer and order information; clear policies to apply. |
| STK-07 | **Delivery Personnel** | Collects prepared orders, delivers them, collects cash where applicable, and confirms delivery. | Clear assignments, accurate addresses and contact details, simple confirmation of delivery. |
| STK-08 | **Supplier** | Supplies products against purchase orders. | Clear purchase orders, accurate receiving, a dependable trading relationship. |
| STK-09 | **Customer** | Browses, orders as a guest or a registered customer, pays, and receives or collects products. Provides ratings and reviews. | Correct prices and availability, convenient payment and fulfillment, reliable order tracking, protection of personal data, fair treatment in returns. |

**Note on suppliers.** Suppliers are a business stakeholder, but no supplier-facing application is planned. Supplier and purchase order records are managed by staff in the Administration Dashboard.

**Note on customers (Version 1.1).** A customer may buy as a registered customer or as a guest (DEC-10). Both are covered by STK-09.

**Note on store staff (Version 1.1).** In-store pickup is handled by staff at the store. Which of the roles above they hold, and how staff who serve walk-in customers relate to the platform, is to be confirmed in the stakeholder analysis.

**Note on staffing and content (Version 1.2).** One employee may hold several of these roles (SEL-02); the list is not a headcount, and no staffing level is assumed. Khmer and English catalog content is maintained by an authorized catalog administrator (SEL-24), a responsibility held within the Administrator role unless the business assigns it elsewhere. Home delivery is carried out by the business's own delivery staff and by third-party providers (SEL-11), so Delivery Personnel are both internal and external. BA-003 holds the full stakeholder register.

### 9.3 Stakeholder Involvement by Workflow

| Workflow | Stakeholders primarily involved |
|---|---|
| [WF-01](#151-wf-01--customer-purchase-workflow) Customer Purchase | Customer |
| [WF-02](#152-wf-02--home-delivery-workflow) Home Delivery | Order Manager, Inventory Manager, Delivery Personnel, Customer |
| [WF-03](#153-wf-03--store-pickup-workflow) Store Pickup | Order Manager, Inventory Manager, store staff, Customer |
| [WF-04](#154-wf-04--procurement-workflow) Procurement | Inventory Manager, Supplier, Accountant |
| [WF-05](#155-wf-05--return-and-refund-workflow) Return and Refund | Customer, Customer Support Representative, Inventory Manager, Accountant |
| [WF-06](#156-wf-06--order-cancellation-workflow) Order Cancellation | Customer, Customer Support Representative, Order Manager, Accountant |

---

## 10. Platform Overview

The platform consists of two applications that share one set of business data and business rules.

| Application | Users | Purpose |
|---|---|---|
| **Customer Storefront** | Customers | A responsive web application for discovering products, placing orders, paying, and tracking purchases. |
| **Administration Dashboard** | Authorized staff | A secure internal web application for managing business operations, products, inventory, customers, orders, payments, and fulfillment. |

The Customer Storefront is offered in Khmer and English (DEC-06). The language of the Administration Dashboard has not been decided ([OQ-13](#222-additional-open-questions-raised-during-analysis)).

Both applications depend on common business services. The business rules that protect prices, stock, and money are applied in one place and are the same regardless of which application is used ([BP-01](#16-core-business-principles)).

```mermaid
flowchart TB
    CUS([Customers]) --> SF[Customer Storefront<br/>responsive web application]
    STAFF([Authorized staff]) --> AD[Administration Dashboard<br/>secure internal web application]

    SF --> CORE[Shared business services<br/>catalog · pricing · inventory · orders · payments · fulfillment]
    AD --> CORE

    CORE -.-> PAY[Payment provider<br/>TBD]
    CORE -.-> DEL[Delivery providers<br/>TBD]
    CORE -.-> NOTIF[Notification channels<br/>TBD]
```

*Dashed lines indicate external parties that have not yet been selected. This is a business context diagram, not an architecture design. Over-the-counter sales in the physical store are not handled by the platform (DEC-14, DEC-15).*

---

## 11. Business Scope

### 11.1 In Scope

The following are within the overall scope of the platform. Scope here describes the full platform, not a single release; release allocation is covered in [Section 17](#17-preliminary-release-strategy).

- A Customer Storefront for online retail of the business's physical products.
- An Administration Dashboard for internal business operations.
- A storefront in Khmer and English (DEC-06).
- Guest and registered checkout (DEC-10).
- Sales in USD and KHR, priced in USD with KHR prices converted from USD (DEC-07 to DEC-09).
- Online payment, cash on delivery for home delivery, and payment at pickup for in-store pickup (DEC-12, DEC-13), with payment verification and transaction tracking.
- Home delivery and in-store pickup (DEC-11).
- Stock held and managed at a single inventory location at launch (DEC-05).
- Product, variant, SKU, and category management.
- Inventory management, including reservations and stock movement tracking.
- Supplier management, purchase orders, and goods receiving.
- Order, payment, refund, delivery, and pickup management.
- Order cancellation, returns, and refunds.
- Promotions and discounts.
- Customer accounts, profiles, addresses, wishlists, order history, ratings and reviews, and notifications.
- Staff management, role-based access control, system settings, and audit logs.
- Business analytics and reporting.

**Added to the scope statement in Version 1.2 (Selected):**

- A separate online stock allocation within the single inventory location, with controlled transfers between the store's stock and the online allocation (SEL-04).
- Verified opening stock, established by physical count (SEL-05).
- Return requests, return inspection, classification of returned stock, and return tracking (SEL-26, SEL-28).
- Pickup verification by a unique pickup code (SEL-16).
- Estimated delivery and pickup readiness times shown before the order is confirmed (SEL-20).
- Published delivery, cancellation, return, and privacy policies (SEL-40).
- A contact form and configurable business contact channels (SEL-31).
- A mobile-first storefront and a responsive Administration Dashboard (SEL-35), designed and tested against WCAG 2.2 AA as a target (SEL-36).
- A shopping cart that survives an interrupted session (SEL-37).

### 11.2 Out of Scope

| Item | Basis |
|---|---|
| Third-party sellers and marketplace functionality | Confirmed exclusion (DEC-16, DEC-17). |
| Point of Sale (POS) functionality and over-the-counter sales in the physical store | Confirmed exclusion from the initial platform scope (DEC-14, DEC-15). Within the store, the platform covers online orders and pickup only. The effect on stock accuracy is recorded as RSK-15. |
| More than one inventory location at launch | Confirmed: a single inventory location at launch (DEC-05). Multiple locations remain a possible later expansion. |
| Sale of digital products or services | Follows from the confirmed physical-product model. Would require a business decision to add. |
| A supplier-facing application or portal | Not requested. Suppliers are managed by staff. |
| Markets outside Cambodia | Not part of the initial market. Possible future expansion. |
| Native mobile applications | Possible future expansion (Release 3). The storefront is a responsive web application. |

### 11.3 Scope Not Yet Determined

| Item | Dependency |
|---|---|
| Use of the platform for in-store, over-the-counter sales (point of sale) | **Resolved in Version 1.1.** Excluded from the initial scope (DEC-14, DEC-15). See Section 11.2. |
| How stock sold in the physical store is kept in step with the platform | **Selected in Version 1.2.** A separate online stock allocation (SEL-04). The store's over-the-counter sales stay outside the platform. See Section 16.7. |
| Migration of existing product, stock, customer, or historical data | **Partly selected in Version 1.2.** The verified product catalog and the opening stock are brought in; historical data only if the business finds it is required (SEL-39). Whether it is required is open ([OQ-01](#222-additional-open-questions-raised-during-analysis)). |
| An application or interface for delivery personnel | Not assumed. Deliveries are assigned manually and confirmed by authorized staff (SEL-14, SEL-15), so a dedicated delivery application is not required by the selected policies. See [OQ-07](#222-additional-open-questions-raised-during-analysis). |
| Integration with accounting or other business systems | Depends on existing systems and tax requirements. See [OQ-01](#222-additional-open-questions-raised-during-analysis), [TBD-10](#22-unresolved-business-decisions). |

### 11.4 Out of Scope for This Phase

The business analysis phase produces business documents only. No application code, database schema, API, authentication, infrastructure, or user interface design is produced.

---

## 12. Customer Storefront Overview

The Customer Storefront is the public face of the business. It is a responsive web application intended to work on phones, tablets, and desktop computers. It is designed for phones first (SEL-35), and WCAG 2.2 AA is its design and testing target (SEL-36). The target is an aim to be tested against; no claim of compliance is made.

Its purpose is to let a customer complete a purchase with confidence, from finding a product to receiving it.

| Area | What the customer can do |
|---|---|
| **Language and currency** | Use the storefront in Khmer or English, and see prices in USD and KHR. A first-time visitor sees Khmer and can switch to English (SEL-33). |
| **Account** | Register with an email address and password (SEL-30), sign in, recover access, and manage a personal profile and saved addresses. An account is optional: customers may also buy as guests. |
| **Discovery** | Browse products by category, search, and filter results. |
| **Product information** | View product details and choose between variants. A product that is out of stock stays visible and is marked as out of stock (SEL-23). |
| **Selection** | Add products to a shopping cart or save them to a wishlist. The cart is kept across an interrupted session; it does not hold stock or fix prices (SEL-37). |
| **Purchase** | Check out as a guest or a registered customer, choose delivery or pickup, and choose a payment method available for that choice. |
| **After purchase** | Registered customers view their order history. Guests look up an individual order with the order reference and a verified contact detail (SEL-29). All customers track order progress and receive order notifications. Customers can ask to cancel before dispatch or collection (SEL-25), ask to return a product (SEL-26), and reach the business through a contact form and its published contact channels (SEL-31). |
| **Feedback** | Rate and review products. Reviews are limited to registered customers with a verified purchase (SEL-22). |

The storefront displays prices and availability but does not decide them. The business's servers are the authoritative source for both ([BP-01](#16-core-business-principles)).

The individual capabilities are listed in [Section 14.1](#141-customer-storefront-capabilities).

---

## 13. Administration Dashboard Overview

The Administration Dashboard is the internal workspace for staff. It is a secure web application available only to authorized staff, and what each person can see and do depends on their role. It is in English initially and is built so that it can be localized later (SEL-34). It is responsive (SEL-35), and WCAG 2.2 AA is its design and testing target (SEL-36).

Its purpose is to let the business run its operations accurately and accountably.

| Area | What staff can do |
|---|---|
| **Oversight** | View a business overview dashboard, analytics, and reports. |
| **Catalog** | Manage products, categories, variants, and SKUs. |
| **Inventory** | Manage the online stock allocation, record transfers between the store's stock and the online allocation, and review stock movements. |
| **Procurement** | Manage suppliers, purchase orders, and goods receiving. |
| **Sales operations** | Manage orders, payments, and refunds. |
| **Fulfillment** | Manage home delivery and store pickup, including manual delivery assignment, delivery confirmation, pickup code verification, and review of uncollected and failed orders. |
| **Customers** | Manage customer records, support customer enquiries, and handle cancellation and return requests. |
| **Commercial** | Manage promotions and discounts. |
| **Administration** | Manage staff, roles and access, system settings, and audit logs. |

The individual capabilities are listed in [Section 14.2](#142-administration-dashboard-capabilities).

---

## 14. Core Business Capabilities

The capability lists below are **Confirmed** as the intended high-level capabilities of the platform. The **Release** column is preliminary:

- **R1 / R2 / R3 — Stated** means the capability is named in the preliminary release strategy provided by the business.
- **Proposed** means the capability was not explicitly placed in a release and a placement is suggested here for approval.
- **R1 — Confirmed** means the capability was approved for the commercial launch scope in Version 1.1. The approving decision is cited.
- **R1 — Selected** means the capability was selected for the commercial launch scope by the project owner in Version 1.2 and is pending formal approval. The selection is cited.

Descriptions are high level. Detailed requirements will be defined in the Business Requirements document.

### 14.1 Customer Storefront Capabilities

| ID | Capability | Description | Release |
|---|---|---|---|
| CAP-S-01 | Customer registration and authentication | Customers create an account with an email address and password and sign in securely. | R1 — Stated; method selected (SEL-30) |
| CAP-S-02 | Product browsing | Customers view the product catalog. | R1 — Stated |
| CAP-S-03 | Product search and filtering | Customers find products by search terms and filters. | R1 — Stated |
| CAP-S-04 | Product categories | Products are organized into categories for navigation. | R1 — Stated (part of catalog) |
| CAP-S-05 | Product details and variants | Customers view product information and select a variant. | R1 — Stated (part of catalog) |
| CAP-S-06 | Shopping cart | Customers collect products before purchase. The cart is kept across an interrupted session. | R1 — Stated; persistence selected (SEL-37) |
| CAP-S-07 | Wishlist | Customers save products for later. | Proposed — release TBD |
| CAP-S-08 | Checkout | Customers confirm an order, as a guest or a registered customer. | R1 — Stated |
| CAP-S-09 | Address management | Customers save and manage delivery addresses. | Proposed R1 — needed for home delivery |
| CAP-S-10 | Payment selection | Customers choose a payment method available for the chosen fulfillment method: online payment or cash on delivery for home delivery; online payment or payment at pickup for in-store pickup. | R1 — Stated; options confirmed (DEC-12, DEC-13) |
| CAP-S-11 | Delivery or pickup selection | Customers choose home delivery or in-store pickup. | R1 — Stated |
| CAP-S-12 | Order history | Customers view their past orders. | Proposed R1 |
| CAP-S-13 | Order tracking | Customers follow the progress of an order. | Proposed R1 |
| CAP-S-14 | Product ratings and reviews | Registered customers with a verified purchase rate and review products. | Proposed — release TBD. Eligibility selected (SEL-22) |
| CAP-S-15 | Customer notifications | Customers are informed of important order events. | R1 — Confirmed for order-related notifications (DEC-24) |
| CAP-S-16 | Customer profile management | Customers maintain their personal details. | Proposed R1 |
| CAP-S-17 | Guest checkout | Customers buy without creating an account. *(Added in Version 1.1.)* | R1 — Confirmed (DEC-10) |
| CAP-S-18 | Guest order lookup | Guests check the progress of their own order through a secure check. *(Added in Version 1.1.)* | Proposed R1 — follows from DEC-10; verification policy selected (SEL-29) |
| CAP-S-19 | Language selection | Customers use the storefront in Khmer or English. *(Added in Version 1.1.)* | R1 — Confirmed (DEC-06); Khmer default selected (SEL-33) |
| CAP-S-20 | Dual-currency price display | Customers see prices in USD and in KHR converted from USD. *(Added in Version 1.1.)* | R1 — Confirmed (DEC-07 to DEC-09) |
| CAP-S-21 | Fulfillment estimates | Customers see an estimated delivery or pickup readiness time before confirming an order. *(Added in Version 1.2.)* | R1 — Selected (SEL-20) |
| CAP-S-22 | Published customer policies | Customers can read the delivery, cancellation, return, and privacy policies. *(Added in Version 1.2.)* | R1 — Selected (SEL-40) |
| CAP-S-23 | Cancellation and return requests | Customers ask to cancel an order before dispatch or collection, and ask to return a product. *(Added in Version 1.2.)* | R1 — Selected (SEL-25, SEL-26) |
| CAP-S-24 | Customer contact and support requests | Customers reach the business through a contact form and its published contact channels. *(Added in Version 1.2.)* | R1 — Selected (SEL-31) |

### 14.2 Administration Dashboard Capabilities

| ID | Capability | Description | Release |
|---|---|---|---|
| CAP-A-01 | Business overview dashboard | A summary view of current business activity. | Proposed R1 (essential form) |
| CAP-A-02 | Product and category management | Staff create and maintain products and categories. | R1 — Stated |
| CAP-A-03 | Product variant and SKU management | Staff maintain variants and their unique SKUs. | R1 — Stated (part of catalog) |
| CAP-A-04 | Inventory management | Staff view and manage stock levels in the online allocation. | R1 — Stated |
| CAP-A-05 | Stock movement tracking | Every stock change is recorded and reviewable. | R1 — Confirmed (DEC-22) |
| CAP-A-06 | Supplier management | Staff maintain supplier records. | R2 — Stated |
| CAP-A-07 | Purchase order management | Staff raise and track purchase orders. | R2 — Stated |
| CAP-A-08 | Goods receiving | Staff record and verify received goods. | Basic goods receiving: R1 — Confirmed (DEC-23). Receiving against purchase orders: R2 — Stated |
| CAP-A-09 | Order management | Staff review and progress customer orders. | R1 — Stated |
| CAP-A-10 | Payment and refund management | Staff view, verify, and reconcile payments and process refunds. | Payments: R1 — Stated. Basic refund management: R1 — Confirmed (DEC-19). Detailed refund mechanisms: deferred (SEL-42) |
| CAP-A-11 | Delivery management | Authorized staff assign deliveries manually to the business's own delivery staff or a third-party provider, and confirm delivery. | R1 — Stated; method selected (SEL-11, SEL-14, SEL-15) |
| CAP-A-12 | Store pickup management | Staff manage pickup readiness, verify the pickup code, and confirm collection. | R1 — Stated; verification selected (SEL-16) |
| CAP-A-13 | Customer management | Staff view and manage customer records. | Proposed R1 (essential form) |
| CAP-A-14 | Promotions and discounts | Staff create and manage promotional offers. | R2 — Stated |
| CAP-A-15 | Business analytics and reporting | Staff view reports on business performance. | Essential reporting: Proposed R1. Advanced reporting: R2 — Stated |
| CAP-A-16 | Staff management | Administrators manage staff accounts. | R1 — Confirmed (DEC-20) |
| CAP-A-17 | Role-based access control | Access is granted according to role. | R1 — Confirmed (DEC-20) |
| CAP-A-18 | System settings | Administrators maintain platform configuration. | Proposed R1 (essential form) |
| CAP-A-19 | Audit logs | Important administrative actions are recorded. | R1 — Confirmed (DEC-21) |
| CAP-A-20 | Order cancellation | Authorized staff cancel orders and release their reserved stock. *(Added in Version 1.1.)* | R1 — Confirmed for basic cancellation (DEC-18) |
| CAP-A-21 | Exchange rate management | Authorized staff maintain the rate used to convert USD prices to KHR. *(Added in Version 1.1.)* | Proposed R1 — follows from DEC-08, DEC-09 |
| CAP-A-22 | Customer support handling | Staff look up customers and orders and record how enquiries are handled. *(Added in Version 1.1.)* | Basic support processes: R1 — Confirmed (DEC-25). Extended customer support: R2 — Stated |
| CAP-A-23 | Online stock allocation and transfers | Authorized staff maintain the online allocation and record transfers between the store's stock and the online allocation, each with a reason. *(Added in Version 1.2.)* | R1 — Selected (SEL-04) |
| CAP-A-24 | Return management | Staff record return requests, approve or reject them, inspect and classify returned goods, and track each return. *(Added in Version 1.2.)* | R1 — Selected (SEL-26, SEL-28) |
| CAP-A-25 | Approval of sensitive operations | A sensitive operation is approved by one authorized person and executed by another, with Business Owner oversight. *(Added in Version 1.2.)* | R1 — Selected (SEL-10) |

### 14.3 Supporting Capabilities

These are implied by the confirmed context and are listed so they are not overlooked.

| Capability | Basis |
|---|---|
| Payment verification and transaction tracking | Confirmed requirement of the payment methods. |
| Inventory reservation | Required by [BP-03](#16-core-business-principles) to [BP-05](#16-core-business-principles). |
| Multi-currency handling (USD and KHR) | Confirmed: prices are set in USD and KHR prices are converted from USD ([BP-17](#16-core-business-principles)). The rate source, update frequency, and rounding remain open ([TBD-11](#22-unresolved-business-decisions)). |
| Bilingual customer-facing content (Khmer and English) | Confirmed storefront languages (DEC-06). |
| Single inventory location | Confirmed for launch (DEC-05). Within it, online stock is a separate allocation (SEL-04). |

---

## 15. High-Level Business Workflows

> **Status of these workflows: Proposed.**
>
> The workflows below describe the intended sequence of business activity. Where the project owner has selected a policy, the workflow follows it and cites the selection; those steps are **Selected**, pending formal approval. Timings, approval levels, and eligibility conditions that have not been selected are not defined here. Each workflow lists the policies it depends on that remain open. Business rules are documented in BA-005.

### 15.1 WF-01 — Customer Purchase Workflow

```mermaid
flowchart LR
    A[Product discovery] --> B[Product selection]
    B --> C[Shopping cart]
    C --> D[Checkout]
    D --> E[Payment selection]
    E --> F[Order confirmation]
    F --> G[Fulfillment]
    G --> H[Order completion]
```

| Step | Business description |
|---|---|
| Product discovery | The customer browses, searches, and filters to find products. |
| Product selection | The customer views product details and chooses a variant. |
| Shopping cart | The customer collects the items they intend to buy. The cart is kept if the session is interrupted. It reserves no stock and fixes no price (SEL-37). |
| Checkout | The customer checks out as a guest or a registered customer, confirms items, chooses delivery or pickup, and provides the necessary details. Prices and availability are confirmed again by the business's servers. The customer is shown an estimated delivery or pickup readiness time (SEL-20). |
| Payment selection | For home delivery, the customer chooses online payment or cash on delivery. For in-store pickup, the customer chooses online payment or payment at pickup. |
| Order confirmation | The order is accepted and stock is reserved for it from the online allocation (SEL-07). An online payment counts as successful only once verified. The customer is sent an order confirmation. |
| Fulfillment | The order follows the Home Delivery ([WF-02](#152-wf-02--home-delivery-workflow)) or Store Pickup ([WF-03](#153-wf-03--store-pickup-workflow)) workflow. |
| Order completion | The customer has received or collected the order. |

**Changed in Version 1.1:** guest and registered checkout (DEC-10); payment options by fulfillment method (DEC-12, DEC-13).

**Changed in Version 1.2:** cart persistence (SEL-37); fulfillment estimate (SEL-20); reservation at order placement from the online allocation (SEL-04, SEL-07). An unpaid online order holds its reservation for 15 minutes, subject to payment provider compatibility (SEL-08). That period is not applied automatically to an accepted cash-on-delivery or pay-at-pickup order.

**Open policies:** payment gateway ([TBD-06](#22-unresolved-business-decisions)); exchange rate source, update frequency, and rounding ([TBD-11](#22-unresolved-business-decisions)); delivery pricing ([TBD-08](#22-unresolved-business-decisions)); whether the selected reservation period is compatible with the payment provider, and what happens to a payment that arrives after it ([OQ-17](#222-additional-open-questions-raised-during-analysis)).

### 15.2 WF-02 — Home Delivery Workflow

```mermaid
flowchart LR
    A[Order received] --> B[Order validation]
    B --> C[Inventory preparation]
    C --> D[Packaging]
    D --> E[Manual delivery<br/>assignment]
    E --> F[Dispatch<br/>stock deducted]
    F --> G[Delivery]
    G --> H[Confirmation by<br/>authorized staff]
    G -.->|Delivery fails| X[Staff review:<br/>reschedule, or cancel<br/>and inspect returned goods]
```

| Step | Business description |
|---|---|
| Order received | A confirmed order for home delivery reaches the operations team. |
| Order validation | Staff check that the order can be fulfilled, including payment status and delivery details. |
| Inventory preparation | The reserved items are picked from the online allocation at the single inventory location. |
| Packaging | The items are packed for delivery. |
| Delivery assignment | Authorized staff assign the order manually to the business's own delivery staff or to a third-party provider (SEL-11, SEL-14). |
| Dispatch | The order leaves the business's custody. Stock is deducted and the reservation is consumed at this point, once (SEL-09). |
| Delivery | The order is taken to the customer. Cash is collected for cash-on-delivery orders. |
| Confirmation | Authorized staff confirm the delivery (SEL-15). The order is completed when delivery is confirmed and payment has been received. |
| Failed delivery | Staff review a delivery that does not succeed. They reschedule it, or cancel the order where it is eligible. Returned goods are inspected before any stock is restored. A redelivery of the same package does not deduct stock again (SEL-19). |

**Changed in Version 1.2:** delivery model (SEL-11); initial coverage of Phnom Penh (SEL-12); manual assignment (SEL-14); confirmation by authorized staff (SEL-15); stock deduction at dispatch (SEL-09); failed delivery handling (SEL-19).

**Open policies:** the specific delivery providers ([TBD-07](#22-unresolved-business-decisions)); delivery pricing ([TBD-08](#22-unresolved-business-decisions)); the detailed boundaries of delivery coverage ([OQ-03](#222-additional-open-questions-raised-during-analysis)); how a third-party provider's outcome reaches the staff who confirm delivery ([OQ-07](#222-additional-open-questions-raised-during-analysis)); the financial consequences of a failed or refused delivery, and the handover and reconciliation of collected cash ([OQ-08](#222-additional-open-questions-raised-during-analysis)).

### 15.3 WF-03 — Store Pickup Workflow

```mermaid
flowchart LR
    A[Order received] --> B[Order validation]
    B --> C[Inventory preparation]
    C --> D[Ready for pickup]
    D --> E[Customer notified<br/>with pickup information]
    E --> F[Pickup code<br/>verified by staff]
    F --> G[Collection<br/>stock deducted]
    G --> H[Completion]
    E -.->|Not collected| U[Customer reminded,<br/>then staff review]
```

| Step | Business description |
|---|---|
| Order received | A confirmed order for store pickup reaches the operations team. |
| Order validation | Staff check that the order can be fulfilled, including payment status. A pay-at-pickup order proceeds without prior payment. |
| Inventory preparation | The reserved items are picked from the online allocation and set aside at the pickup location, apart from goods on sale in the store. |
| Ready for pickup | The order is marked as ready to collect. |
| Customer notification | The customer is told the order is ready and receives the information needed to collect it, including a unique pickup code (SEL-16). |
| Customer verification | The customer presents the pickup code and authorized staff verify it (SEL-16). The code is for collection only; it does not give access to the customer's private information. |
| Collection | The commercial prerequisites are met: for a pay-at-pickup order, payment is taken and recorded before the goods are handed over. The customer then takes the order. Stock is deducted and the reservation is consumed at confirmed collection, once (SEL-09). |
| Completion | The order is completed only after collection is confirmed ([BP-14](#16-core-business-principles)). |
| Uncollected order | There is no fixed collection deadline (SEL-17). The customer is notified, and authorized staff then review the order and decide what to do. Stock is released only through an authorized cancellation or another approved process (SEL-18). |

**Changed in Version 1.1:** payment at pickup is permitted (DEC-13); stock is held at a single inventory location (DEC-05).

**Changed in Version 1.2:** pickup code verification (SEL-16); no fixed collection deadline (SEL-17); uncollected orders are notified and then reviewed by staff (SEL-18); stock deduction at confirmed collection (SEL-09).

**Open policies:** pickup locations ([TBD-05](#22-unresolved-business-decisions)), including how goods reach a pickup location that is not the inventory location; operating hours ([TBD-13](#22-unresolved-business-decisions)); payment-specific prerequisites at pickup, which follow the deferred payment policies (SEL-42).

### 15.4 WF-04 — Procurement Workflow

```mermaid
flowchart LR
    A[Inventory requirement identified] --> B[Supplier selection]
    B --> C[Purchase order]
    C --> D[Goods receiving]
    D --> E[Quantity and quality verification]
    E --> F[Inventory update]
```

| Step | Business description |
|---|---|
| Inventory requirement identified | A need to replenish or introduce stock is recognized. |
| Supplier selection | A supplier is chosen for the required products. |
| Purchase order | A purchase order is raised to the supplier. |
| Goods receiving | Delivered goods are received against the purchase order. |
| Quantity and quality verification | Received goods are checked against what was ordered. |
| Inventory update | Accepted goods are added to stock, with a stock movement record ([BP-12](#16-core-business-principles)). |

**Open policies:** purchase order approval levels; handling of short, excess, or damaged deliveries; supplier payment terms and their recording.

**Changed in Version 1.1:** basic goods receiving is part of Release 1 (DEC-23). At launch, staff record received goods and verify their quantity and condition without needing a purchase order in the platform. Supplier selection and purchase orders within the platform remain proposed for Release 2.

### 15.5 WF-05 — Return and Refund Workflow

```mermaid
flowchart LR
    A[Return request] --> B{Return approval<br/>or rejection}
    B -->|Rejected| R[Customer informed]
    B -->|Approved| C[Goods received<br/>and inspected]
    C --> D[Returned stock classified]
    D --> E[Refund request<br/>where one is due]
    E --> F[Refund approval]
    F --> G[Refund execution]
```

| Step | Business description |
|---|---|
| Return request | The customer asks to return a product. The request is recorded and tracked (SEL-26). |
| Return approval or rejection | Staff assess the request against the return policy and approve or reject it. The customer is informed. |
| Inspection | Returned goods are received and their condition is inspected (SEL-26). They are held apart from sellable stock until then. |
| Classification | Inspected goods are classified. Only goods classified as sellable are restored to sellable stock (SEL-28, [BP-13](#16-core-business-principles)). |
| Refund request, approval, and execution | Where a refund is due, it is requested, approved by one authorized person, and executed by another (SEL-10). A return approval is not a refund approval. |

**Changed in Version 1.1:** basic refund management is part of Release 1 (DEC-19).

**Changed in Version 1.2:** return requests, inspection, classification of returned stock, and return tracking are part of Release 1 (SEL-26, SEL-28). This supersedes the Version 1.1 statement that the full return process remained proposed for Release 2. Refund approval and execution are separate (SEL-10).

**Open policies:** the return eligibility period and conditions ([TBD-09](#22-unresolved-business-decisions), SEL-27); refund method, refund currency, timing, and calculation, which are deferred with the payment policies (SEL-42); who bears return delivery cost.

### 15.6 WF-06 — Order Cancellation Workflow

*Added in Version 1.1. Basic order cancellation is part of Release 1 (DEC-18).*

```mermaid
flowchart LR
    A[Cancellation requested<br/>or required] --> B[Staff review]
    B --> C{Approval}
    C -->|Rejected| R[Customer informed]
    C -->|Approved| D[Cancellation executed<br/>status checked again]
    D --> E[Stock reservation released]
    E --> F[Refund request where<br/>payment was received]
    F --> G[Customer notified]
```

| Step | Business description |
|---|---|
| Cancellation requested or required | The customer asks to cancel before dispatch or pickup collection (SEL-25), or the business must cancel, for example because an item proves unavailable or a payment is not completed. A request does not cancel the order. |
| Staff review and approval | Authorized staff review the request against the order's current stage and approve or reject it. |
| Cancellation executed | The order and fulfillment status are checked again when the cancellation is carried out, and the reason is recorded. An order that has been dispatched or collected is not cancelled this way; it follows the failed delivery or return process. |
| Stock reservation released | Stock held for the order becomes available again ([BP-05](#16-core-business-principles)). |
| Refund request where payment was received | Where the customer has already paid, a refund is requested. Its approval and execution are separate steps (SEL-10). |
| Customer notified | The customer is told that the order has been cancelled and, where applicable, refunded. |

**Changed in Version 1.2:** customers may request cancellation before dispatch or pickup collection, and staff review every request (SEL-25).

**Open policies:** refund method and timing ([TBD-09](#22-unresolved-business-decisions), SEL-42); whether the selected period after which an unpaid online order expires is compatible with the payment provider ([OQ-17](#222-additional-open-questions-raised-during-analysis)).

### 15.7 How the Workflows Relate

```mermaid
flowchart TB
    WF4[WF-04 Procurement] -->|Stock becomes available| WF1[WF-01 Customer Purchase]
    WF1 -->|Home delivery chosen| WF2[WF-02 Home Delivery]
    WF1 -->|Store pickup chosen| WF3[WF-03 Store Pickup]
    WF2 --> DONE[Order completed]
    WF3 --> DONE
    DONE -.->|Where the customer requests it| WF5[WF-05 Return and Refund]
    WF5 -.->|Inventory adjustment| WF4
    WF1 -.->|Where the order is cancelled| WF6[WF-06 Order Cancellation]
    WF2 -.->|Where the order is cancelled| WF6
    WF3 -.->|Where the order is cancelled| WF6
```

---

## 16. Core Business Principles

The principles below are **Confirmed** as high-level principles for the platform. They state what must hold true; they do not state how. Detailed business rules will be documented separately in a future phase and must be consistent with these principles.

### 16.1 Pricing and Catalog

| ID | Principle | Business rationale |
|---|---|---|
| BP-01 | The server is the authoritative source of product prices and inventory availability. | Customers must be charged the correct price for products that are actually available, regardless of what a browser displays or submits. |
| BP-02 | Products may have multiple variants and unique SKUs. | The business must be able to sell, stock, and track each distinct sellable item separately. |

### 16.2 Inventory

| ID | Principle | Business rationale |
|---|---|---|
| BP-03 | Inventory must not be oversold. | Selling unavailable stock results in cancellations, refunds, and loss of trust. |
| BP-04 | Inventory reservations must be managed throughout the order lifecycle. | Stock committed to an order must not be sold to someone else while that order is in progress. |
| BP-05 | Cancelled or expired orders must release applicable inventory reservations. | Stock must not remain locked by orders that will never be fulfilled. |
| BP-12 | Inventory changes must be traceable through stock movement records. | The business must be able to explain every change in stock for control and loss prevention. |
| BP-13 | Returned or damaged products must not automatically become available for sale. | Products must be assessed before resale to protect customers and the business's reputation. |

### 16.3 Orders and Fulfillment

| ID | Principle | Business rationale |
|---|---|---|
| BP-06 | Historical orders must preserve product and pricing information at the time of purchase. | Later changes to products or prices must not alter the record of what was bought and at what price. |
| BP-07 | Order, payment, and fulfillment statuses must be managed independently. | An order's progress, its payment, and its physical fulfillment advance separately. For example, a cash-on-delivery order is dispatched before it is paid. |
| BP-14 | Pickup orders must only be completed after confirmed customer collection. | An order must not be treated as complete while goods are still in the store. |

### 16.4 Payments and Finance

| ID | Principle | Business rationale |
|---|---|---|
| BP-08 | Online payments must be verified before being considered successful. | The business must not release goods on the basis of an unconfirmed payment. |
| BP-09 | Payment processing must prevent duplicate transactions. | A customer must not be charged more than once for the same order. |
| BP-10 | Financial calculations must use precise decimal values. | Rounding errors in money are unacceptable in commercial and accounting records. |
| BP-11 | Monetary amounts must include their associated currency. | With USD and KHR in use, an amount without a currency is ambiguous. |
| BP-17 | Product prices are set in USD. KHR prices are derived from USD prices using a controlled exchange rate. *(Added in Version 1.1 from DEC-08 and DEC-09.)* | One base price per product avoids conflicting prices, and a controlled rate keeps KHR amounts consistent for every customer. |

### 16.5 Security and Accountability

| ID | Principle | Business rationale |
|---|---|---|
| BP-15 | Sensitive business operations must be protected by appropriate authorization. | Actions affecting prices, stock, money, and customer data must be limited to those entitled to perform them. |
| BP-16 | Important administrative actions must be auditable. | The business must be able to establish who did what and when. |

### 16.6 Illustration of Independent Statuses (BP-07)

```mermaid
flowchart LR
    ORD[An order] --> OS[Order status<br/>where the order is in its lifecycle]
    ORD --> PS[Payment status<br/>whether and how it has been paid]
    ORD --> FS[Fulfillment status<br/>where the goods physically are]
```

*The specific status values and permitted transitions are not defined in this document. They will be defined with the detailed business rules.*

### 16.7 Inventory Allocation Model (Version 1.2)

**Selected (SEL-04, SEL-07, SEL-09).** The store and the online channel use separate stock allocations within the single inventory location. This applies BP-03, BP-04, BP-05, BP-12, and BP-13. It introduces no second warehouse and no POS.

| Quantity | Meaning |
|---|---|
| Physical stock | Every unit the business holds at the inventory location. |
| Physical retail allocation | Units set aside for over-the-counter sale in the store. The platform does not sell them, and store sales are recorded outside the platform. |
| Online allocation | Units set aside for sale through the platform. The platform's stock record covers the online allocation. |
| Sellable online stock | Units in the online allocation that are fit for sale. It includes units reserved for orders. |
| Reserved online stock | Sellable online units committed to placed orders that have not yet been dispatched or collected. |
| Available online stock | Sellable online stock minus reserved online stock. It is calculated, never kept as a separate count. |
| Damaged stock | Units in the online allocation that are not fit for sale. |
| Returned stock awaiting inspection | Units that have come back and have not yet been inspected and classified. |

Each unit is counted once. A unit in the online allocation is sellable, damaged, or awaiting inspection, and never two of these. Reserved stock is part of sellable stock, not an addition to it.

**Illustration.** The quantities are examples, not targets.

| Event | Sellable online | Reserved online | Available online |
|---|---|---|---|
| Starting position | 30 | 5 | 25 |
| The reservation is cancelled instead | 30 | 0 | 30 |
| The five reserved units are dispatched or collected instead | 25 | 0 | 25 |

Dispatch or collection reduces sellable stock and consumes the reservation in one step, so available stock is unchanged. Stock is never deducted twice for one order, and a consumed reservation is never released.

**Movement between allocations.** Units move between the store's stock and the online allocation only by a transfer that an authorized person records with a reason. A store sale must not take units that are reserved for an online order. The quantities first allocated to online sale, and who approves a transfer, have not been decided, and no quantity or percentage is assumed.

**Opening stock.** The opening online allocation is established by a physical count and a verified initial import (SEL-05).

---

## 17. Preliminary Release Strategy

> **Status: Proposed — subject to business validation, except where marked Confirmed or Selected.** The Release 1 inclusions in [Section 17.4](#174-release-1-inclusions-approved-in-version-11) were approved in Version 1.1 and are Confirmed. Those in [Section 17.5](#175-release-1-inclusions-selected-in-version-12) were selected by the project owner in Version 1.2 and are pending formal approval. The remaining release contents are as provided by the business. Release dates are not set ([TBD-17](#22-unresolved-business-decisions)).

**Governing condition (Confirmed):** essential operational requirements must not be postponed if they are necessary for a safe commercial launch. Where this condition conflicts with the release list below, the condition takes precedence.

### 17.1 Release Overview

```mermaid
flowchart LR
    R1[Release 1<br/>Commercial Launch] --> R2[Release 2<br/>Business Operations]
    R2 --> R3[Release 3<br/>Business Growth]
```

### 17.2 Release Contents

| Release | Theme | Capabilities stated |
|---|---|---|
| **Release 1** | Commercial Launch | Customer authentication; product catalog; product search and filtering; shopping cart; checkout, as a guest or a registered customer; online payment, cash on delivery, and payment at pickup; inventory management at a single location; order management; delivery and pickup; essential administration functionality; Khmer and English storefront; prices in USD and KHR. **Added in Version 1.1 (DEC-18 to DEC-25):** basic order cancellation; basic refund management; staff roles and permissions; administrative audit logs; inventory movement tracking; basic goods receiving; order-related customer notifications; basic customer support processes. |
| **Release 2** | Business Operations | Supplier management; procurement; goods receiving against purchase orders; promotions; extended customer support; advanced business reporting. *The basic forms of goods receiving, refund management, and customer support moved to Release 1 in Version 1.1. Basic return management moved to Release 1 in Version 1.2 (SEL-26). Linking guest orders to accounts and repeat purchasing are proposed for consideration in Release 2.* |
| **Release 3** | Business Growth | AI-powered product recommendations; customer loyalty programs; marketing automation; advanced analytics; multiple warehouses; international expansion; native mobile applications. |

### 17.3 Observations Requiring Business Validation

Applying the governing condition to the release list raises the following points. These are **Proposed** observations for the Business Owner to decide; they do not change the stated release contents.

| # | Observation | Reason it may affect a safe launch |
|---|---|---|
| 1 | **Refunds and cancellations are placed in Release 2, while online payment is in Release 1.** | Once the business accepts online payments, it will need a controlled way to cancel paid orders and return money, for example when an item proves unavailable or a customer is charged in error. A minimum cancellation and refund capability may be needed at launch, with the full returns process following in Release 2. |
| 2 | **"Essential administration functionality" is not defined.** | Staff management, role-based access control, and audit logs are required by [BP-15](#16-core-business-principles) and [BP-16](#16-core-business-principles) from the first day of trading. It is proposed that these be treated as part of Release 1. |
| 3 | **Stock movement tracking is not explicitly placed.** | [BP-12](#16-core-business-principles) applies from the first stock change. It is proposed as part of Release 1 inventory management. |
| 4 | **Procurement and goods receiving are in Release 2.** | Stock must still enter the system in Release 1. A basic, traceable way to record incoming stock is needed at launch. |
| 5 | **Customer notifications are not explicitly placed.** | The Store Pickup workflow depends on notifying the customer. Order confirmation and status notifications are proposed for Release 1. |
| 6 | **Customer support is in Release 2.** | Customers will need help from the first order. A basic way for staff to look up customers and orders is proposed for Release 1; the support channels are open ([TBD-12](#22-unresolved-business-decisions)). |
| 7 | **Several storefront capabilities are not placed in any release.** | Wishlist, ratings and reviews, address management, order history, order tracking, and profile management need a release. Suggested placements are in [Section 14.1](#141-customer-storefront-capabilities). |
| 8 | **Multiple warehouses are in Release 3, while in-store pickup is in Release 1.** | If orders can be collected from more than one location, the business must know which stock is at which location from launch. See [OQ-09](#222-additional-open-questions-raised-during-analysis). |

**Resolution in Version 1.1**

| # | Outcome |
|---|---|
| 1 | **Resolved.** Basic order cancellation (DEC-18) and basic refund management (DEC-19) are in Release 1. The full returns process stays in Release 2. |
| 2 | **Resolved.** Staff roles and permissions (DEC-20) and administrative audit logs (DEC-21) are in Release 1. |
| 3 | **Resolved.** Inventory movement tracking is in Release 1 (DEC-22). |
| 4 | **Resolved.** Basic goods receiving is in Release 1 (DEC-23). |
| 5 | **Resolved.** Order-related customer notifications are in Release 1 (DEC-24). Channels remain open ([OQ-18](#222-additional-open-questions-raised-during-analysis)). |
| 6 | **Resolved.** Basic customer support processes are in Release 1 (DEC-25). Channels remain open ([TBD-12](#22-unresolved-business-decisions)). |
| 7 | **Partly resolved in Version 1.2.** Review eligibility is selected (SEL-22). Wishlist and ratings and reviews are still not placed in a release. The other capabilities carry proposed placements in [Section 14.1](#141-customer-storefront-capabilities) and BA-002. |
| 8 | **Resolved for launch.** Stock is held at a single location at launch (DEC-05). If pickup is offered at a place other than the inventory location, how goods reach it is part of [TBD-05](#22-unresolved-business-decisions). |

### 17.4 Release 1 Inclusions Approved in Version 1.1

The project owner has approved the following capabilities as part of the commercial launch scope. They are **Confirmed**.

| ID | Approved Release 1 inclusion | Related capability |
|---|---|---|
| DEC-18 | Basic order cancellation | CAP-A-20 |
| DEC-19 | Basic refund management | CAP-A-10 |
| DEC-20 | Staff roles and permissions | CAP-A-16, CAP-A-17 |
| DEC-21 | Administrative audit logs | CAP-A-19 |
| DEC-22 | Inventory movement tracking | CAP-A-05 |
| DEC-23 | Basic goods receiving | CAP-A-08 |
| DEC-24 | Order-related customer notifications | CAP-S-15 |
| DEC-25 | Basic customer support processes | CAP-A-22 |

Advanced procurement, loyalty programs, AI-powered recommendations, and other growth features remain in later releases. What "basic" means for each inclusion is defined at business level in BA-002.

### 17.5 Release 1 Inclusions Selected in Version 1.2

The project owner has selected the following capabilities for the commercial launch scope. They are **Selected**, pending formal approval by the Business Owner. The eight inclusions of Section 17.4 are unchanged.

| Selected Release 1 inclusion | Selection | Related capability |
|---|---|---|
| Separate online inventory allocation | SEL-04 | CAP-A-23 |
| Controlled stock allocation transfers | SEL-04 | CAP-A-23 |
| Verified opening inventory | SEL-05 | CAP-A-04 |
| Basic return requests | SEL-26 | CAP-S-23, CAP-A-24 |
| Return inspection and classification | SEL-26, SEL-28 | CAP-A-24 |
| Return tracking | SEL-26 | CAP-A-24 |
| Pickup code verification | SEL-16 | CAP-A-12 |
| Configurable fulfillment estimates | SEL-20 | CAP-S-21 |
| Published customer policies | SEL-40 | CAP-S-22 |
| Responsive storefront and administration dashboard | SEL-35 | Sections 12, 13 |
| Accessibility design and testing target | SEL-36 | Sections 12, 13 |
| Persistent shopping cart | SEL-37 | CAP-S-06 |

No capability previously placed in Release 1 has been removed or deferred. Placements in Release 2 and Release 3 remain provisional.

---

## 18. Preliminary Technical Direction

> **Status: Proposed — not a finalized architecture decision.** The technologies below indicate the intended direction. They will be confirmed, changed, or rejected through formal architecture work in a later phase. Nothing in this section is a design.

### 18.1 Proposed Technology Stack

| Component | Proposed technology | Purpose in business terms |
|---|---|---|
| Backend | Java 21, Spring Boot | Runs the business rules and services shared by both applications. |
| Frontend | Next.js, React, TypeScript | Provides the Customer Storefront and Administration Dashboard web interfaces. |
| Database | PostgreSQL | Stores business records such as products, stock, orders, and payments. |
| Caching | Redis | Helps the platform respond quickly under load. |
| Authentication and Authorization | Spring Security | Controls who can sign in and what they may do. |
| ORM | Spring Data JPA / Hibernate | Connects the business services to the database. |
| Database Migration | Flyway | Applies changes to the database structure in a controlled, repeatable way. |
| API Documentation | OpenAPI / Swagger | Documents how the applications communicate with the business services. |
| File Storage | S3-compatible object storage | Stores files such as product images. |
| Containerization | Docker | Packages the platform so it runs consistently across environments. |
| Cloud Infrastructure | AWS | Hosts the platform. |
| CI/CD | GitHub Actions | Automates building, testing, and releasing changes. |
| Backend Testing | JUnit, Mockito, Testcontainers | Verifies that business services behave correctly. |
| End-to-End Testing | Playwright | Verifies complete user journeys through the web applications. |
| Architectural Approach | Modular Monolith | See below. |

### 18.2 Rationale in Brief

- **Modular monolith.** The platform would be built as one deployable system divided internally into well-separated business areas such as catalog, inventory, orders, and payments. This suits a new platform: it is simpler to build, test, and operate than many separate services, while clear internal boundaries keep the option of separating parts later if growth requires it.
- **Mature, widely used technologies.** The proposed stack consists of established technologies with strong support for transactional correctness, security, and testing. These qualities matter for the inventory and financial principles in [Section 16](#16-core-business-principles).
- **Server-side authority.** The direction is consistent with [BP-01](#16-core-business-principles): business rules are applied by the backend, not by the web interfaces.

### 18.3 Matters Deferred to Architecture Work

Detailed architecture, database schemas, API contracts, security design, hosting design, and implementation plans are deliberately excluded from this document. Technology choices may also be affected by open business decisions, notably the payment gateway ([TBD-06](#22-unresolved-business-decisions)), delivery providers ([TBD-07](#22-unresolved-business-decisions)), expected volumes ([TBD-14](#22-unresolved-business-decisions), [TBD-15](#22-unresolved-business-decisions)), and budget ([TBD-16](#22-unresolved-business-decisions)).

---

## 19. Business Success Criteria

The criteria below are **Proposed**. They define what success means in qualitative terms and identify what should be measured.

**No numeric targets are set.** Targets require business data that is not yet available, including expected customer and order volumes, budget, and launch date. Targets should be agreed by the Business Owner once that data exists, and recorded in a revision of this document or in the Business Requirements document.

| ID | Success criterion | Related objective | Indicators to measure (targets TBD) |
|---|---|---|---|
| SC-01 | Customers can complete purchases online end to end. | OBJ-01 | Orders placed; checkout completion; order completion. |
| SC-02 | Customers can use each supported language, currency, checkout type, payment method, and fulfillment method. | OBJ-02 | Orders by language, currency, guest or registered checkout, payment method, and fulfillment method. |
| SC-03 | The business does not sell stock it does not have. | OBJ-03 | Orders cancelled for lack of stock; differences between recorded and physical stock. |
| SC-04 | Every stock change can be explained. | OBJ-03 | Stock changes without a corresponding movement record. |
| SC-05 | Payment records are complete and correct. | OBJ-04 | Unreconciled payments; duplicate charges; cash-on-delivery collection discrepancies. |
| SC-06 | Orders are fulfilled reliably. | OBJ-05 | Time from order to delivery or pickup readiness; failed deliveries; uncollected pickup orders. |
| SC-07 | Sensitive operations are controlled and auditable. | OBJ-06 | Coverage of audit records for important actions; access review findings. |
| SC-08 | The owner and managers have the information they need. | OBJ-07 | Availability and accuracy of agreed reports. |
| SC-09 | The platform is launched safely and in controlled stages. | OBJ-08 | Release readiness criteria met before each release; serious incidents after release. |
| SC-10 | Customers are satisfied with the service. | OBJ-01, OBJ-05 | Customer ratings, reviews, complaints, and repeat purchases. |

---

## 20. Assumptions and Constraints

### 20.1 Assumptions

These have been taken as true in preparing this document. They are **not confirmed** and must be validated.

| ID | Assumption | If false |
|---|---|---|
| ASM-01 | The business is, or will be, legally able to trade online in Cambodia and accept payments in USD and KHR. | Scope, payment, and launch plans must be reviewed. |
| ASM-02 | The existing business has at least one physical store that can serve in-store pickup. *(Reworded in Version 1.1 following DEC-01.)* | In-store pickup cannot be offered at launch. |
| ASM-03 | The business will have staff to perform the roles in [Section 9](#9-business-stakeholders), though one person may hold several roles. *(Established as policy in Version 1.2: one employee may hold multiple business roles, SEL-02.)* | Workflows and access design must be simplified or adjusted. |
| ASM-04 | A payment provider that supports verified online payments in Cambodia in the required currencies can be engaged. | Online payment in Release 1 is at risk. |
| ASM-05 | Customers will use the storefront mainly through web browsers on phones and computers, so a responsive web application is sufficient for launch. | Native mobile applications may need to be brought forward. |
| ASM-06 | Every sellable item can be identified by a unique SKU. *(Established as policy in Version 1.2: every sellable product or variant has a unique SKU, SEL-06.)* | Catalog and inventory design must be reviewed. |
| ASM-07 | Business decisions marked TBD will be made by the Business Owner or a delegate in time to avoid delaying dependent work. *(Refined in Version 1.2: the project owner proposes and the Business Owner approves, SEL-01.)* | Requirements and design work will be delayed or need rework. |
| ASM-08 | **Superseded in Version 1.1.** The original assumption, that the platform is new with no existing system or data to migrate, no longer holds because the business is an existing retailer (DEC-01). Replaced by ASM-09. | — |
| ASM-09 | Migration of existing or historical data is not assumed. Existing product, stock, and customer data will be assessed first, and the business will decide what is brought into the platform. *(Refined in Version 1.2: the verified product catalog and the opening stock are brought in; historical data only if required, SEL-39.)* | Migration effort and launch timing must be reviewed once the data is known. See [OQ-01](#222-additional-open-questions-raised-during-analysis). |
| ASM-10 | **Superseded in Version 1.2.** The original assumption was that store sales may draw on the same stock that the platform sells online. The project owner has selected a separate online stock allocation (SEL-04), so store sales draw on the store's stock and not on the online allocation. | If the separation is not kept in practice, RSK-23 applies. |
| ASM-11 | The single inventory location can supply both home delivery orders and in-store pickup orders. | Order preparation for pickup or delivery must be reconsidered. See [TBD-05](#22-unresolved-business-decisions). |
| ASM-12 | The business can provide customer-facing product information in both Khmer and English for the products it will sell online. | Launch content will be incomplete in one language (RSK-17). |

### 20.2 Constraints

| ID | Constraint | Label |
|---|---|---|
| CON-01 | The platform is single-vendor. Marketplace functionality is excluded. | Confirmed |
| CON-02 | The platform sells physical products. | Confirmed |
| CON-03 | The initial market is Cambodia. | Confirmed |
| CON-04 | USD and KHR must both be supported. | Confirmed |
| CON-05 | Online payment and cash on delivery must both be supported for home delivery. Online payment and payment at pickup must both be supported for in-store pickup. *(Refined in Version 1.1.)* | Confirmed (DEC-12, DEC-13) |
| CON-06 | Home delivery and in-store pickup must both be supported. | Confirmed |
| CON-07 | The project must follow a staged SDLC. Work must not proceed to the next phase without review and approval. | Confirmed |
| CON-08 | Essential operational requirements must not be postponed if they are necessary for a safe commercial launch. | Confirmed |
| CON-09 | The platform must comply with the laws and regulations that apply to the business in Cambodia, including those on tax, invoicing, consumer protection, and personal data. The specific obligations have not been identified. | Confirmed in principle; specifics TBD ([TBD-10](#22-unresolved-business-decisions), [OQ-10](#222-additional-open-questions-raised-during-analysis)) |
| CON-10 | Budget, timeline, and team size are not defined. | TBD ([TBD-16](#22-unresolved-business-decisions), [TBD-17](#22-unresolved-business-decisions)) |
| CON-11 | Stock is held and managed at a single inventory location at launch. | Confirmed (DEC-05) |
| CON-12 | The Customer Storefront must be available in Khmer and English. | Confirmed (DEC-06) |
| CON-13 | Prices are set in USD. KHR prices are converted from USD. | Confirmed (DEC-08, DEC-09) |
| CON-14 | Customers must be able to check out as guests and as registered customers. | Confirmed (DEC-10) |
| CON-15 | Point of Sale functionality is outside the initial platform scope. Within the physical store, the platform covers online orders and pickup only. | Confirmed (DEC-14, DEC-15) |
| CON-16 | The commercial launch must include the capabilities registered as DEC-18 to DEC-25. | Confirmed |
| CON-17 | Stock sold through the platform is a separate online allocation within the single inventory location. Units move between the store's stock and the online allocation only by a recorded, authorized transfer. *(Added in Version 1.2.)* | Selected (SEL-04) |
| CON-18 | Home delivery covers Phnom Penh at launch and may expand later. *(Added in Version 1.2.)* | Selected (SEL-12) |
| CON-19 | The delivery, cancellation, return, and privacy policies must be published before commercial launch. *(Added in Version 1.2.)* | Selected (SEL-40) |
| CON-20 | Commercial launch requires the Business Owner's approval, given after acceptance testing and an operational readiness review. *(Added in Version 1.2.)* | Selected (SEL-41) |
| CON-21 | Commercial launch is blocked until the payment, financial, and regulatory policies that apply to it are resolved. *(Added in Version 1.2.)* | Selected (SEL-38, SEL-42) |

---

## 21. Business Risks

These are preliminary business risks identified from the confirmed context and the open decisions. Likelihood and impact have **not** been rated, because the information needed to rate them is not yet available. A rated risk register should be established once the open decisions progress.

| ID | Risk | Potential consequence | Proposed response direction |
|---|---|---|---|
| RSK-01 | **Open decisions delay the project.** Many foundational decisions are unresolved. | Requirements and design work stalls or is built on guesses and reworked. | Prioritize decisions as set out in [Section 22.3](#223-decision-priority); assign an owner and target date to each. |
| RSK-02 | **Overselling.** Stock is sold that is not available. | Cancellations, refunds, and loss of customer trust. | Apply [BP-03](#16-core-business-principles) to [BP-05](#16-core-business-principles); verify them thoroughly in testing. |
| RSK-03 | **Payment errors.** Payments are unverified, duplicated, or wrongly recorded. | Financial loss, customer disputes, and accounting errors. | Apply [BP-08](#16-core-business-principles) to [BP-11](#16-core-business-principles); select a suitable provider early. |
| RSK-04 | **Payment provider dependency.** A suitable provider is not identified, or onboarding takes longer than planned. | Online payment is unavailable at launch. | Begin provider evaluation early; keep the design independent of any single provider. |
| RSK-05 | **Cash on delivery losses.** Customers refuse orders on delivery, or collected cash is not fully accounted for. | Wasted delivery cost, stock tied up, and cash discrepancies. | Define cash-on-delivery policies and reconciliation ([OQ-08](#222-additional-open-questions-raised-during-analysis)). |
| RSK-06 | **Currency handling errors.** USD prices are converted to KHR incorrectly or inconsistently, or the rate and rounding policy is unclear. | Incorrect prices, payments, refunds, and reports. | The base currency is decided (DEC-08, DEC-09). Decide the rate source, update frequency, and rounding ([TBD-11](#22-unresolved-business-decisions)) before pricing and payment are designed. |
| RSK-07 | **Delivery performance.** Delivery partners or internal capacity do not meet customer expectations. | Late or failed deliveries and complaints. | Decide the delivery model ([TBD-07](#22-unresolved-business-decisions)); define service expectations. |
| RSK-08 | **Regulatory non-compliance.** Tax, invoicing, consumer protection, or data protection obligations are missed. | Penalties, forced changes, and reputational damage. | Obtain qualified legal and tax advice for Cambodia early ([TBD-10](#22-unresolved-business-decisions), [OQ-10](#222-additional-open-questions-raised-during-analysis)). |
| RSK-09 | **Unsafe launch scope.** Capabilities needed for safe trading are deferred to a later release. | The business trades without adequate controls. | Reduced in Version 1.1: eight launch controls were added to Release 1 (DEC-18 to DEC-25). Launch readiness criteria are still to be defined and approved. |
| RSK-10 | **Scope growth.** Release 1 expands beyond what is needed to launch. | Delayed launch and higher cost. | Control scope through approved requirements and change management. |
| RSK-11 | **Security and privacy incidents.** Customer data, staff accounts, or payment information is compromised. | Harm to customers, financial loss, and loss of trust. | Apply [BP-15](#16-core-business-principles) and [BP-16](#16-core-business-principles); treat security as a requirement from the start. |
| RSK-12 | **Operational readiness.** Staff, processes, and stock records are not ready when the platform is. As an existing business, staff must also change how they work today. | The platform launches but operations cannot support it. | Plan staffing, training, process transition, and initial stock recording alongside development. |
| RSK-13 | **Unknown volumes.** Customer and order volumes are not estimated. | The platform or operations are sized incorrectly. | Obtain volume estimates ([TBD-14](#22-unresolved-business-decisions), [TBD-15](#22-unresolved-business-decisions)) before architecture and capacity decisions. |
| RSK-14 | **Unconfirmed technical direction is treated as final.** Work proceeds as if the proposed stack were approved. | Rework if architecture review reaches a different conclusion. | Keep [Section 18](#18-preliminary-technical-direction) as Proposed until formal architecture decisions are recorded. |
| RSK-15 | **Stock discrepancy with the physical store.** *(Added in Version 1.1.)* The store sells over the counter outside the platform, and POS is out of scope, so store sales may not be reflected in the stock offered online. | Overselling, cancelled orders, refunds, and loss of customer trust from the first day of trading. | **Reduced in Version 1.2.** A separate online stock allocation is selected (SEL-04), so store sales do not draw on online stock. The remaining exposure is that the separation is not kept in practice (RSK-23). |
| RSK-16 | **Incorrect opening stock.** *(Added in Version 1.1.)* The quantities first entered into the platform do not match what the business physically holds. | Every later availability figure is wrong, and errors are hard to trace back. | Count and validate stock, and have the opening quantities approved, before launch. *Version 1.2:* a physical count and a verified initial import are selected (SEL-05). |
| RSK-17 | **Incomplete product information.** *(Added in Version 1.1.)* Products lack prices, images, descriptions, or content in one of the two languages. | Products cannot be published, or are published in a misleading or incomplete state. | Assess existing product data early; agree the minimum information a product needs before it is published. *Version 1.2:* an authorized catalog administrator maintains Khmer and English content (SEL-24). |
| RSK-18 | **Duplicate or inconsistent SKUs.** *(Added in Version 1.1.)* Existing product identifiers are missing, duplicated, or used inconsistently. | Stock and sales are recorded against the wrong item. | Assess existing identifiers and agree a SKU standard before product data is loaded. *Version 1.2:* every sellable product or variant has a unique SKU (SEL-06). Existing records are paper or manual (SEL-03), so identifiers may have to be assigned. |
| RSK-19 | **Uncollected pickup orders.** *(Added in Version 1.1.)* Customers do not collect, especially where payment is due only at pickup. | Stock stays reserved and unsold; staff time is wasted. | **Version 1.2:** there is no fixed collection deadline. The customer is notified and authorized staff then review the order (SEL-17, SEL-18). See RSK-24. |
| RSK-20 | **Guest checkout misuse and exposure.** *(Added in Version 1.1.)* Guest orders are placed with false details, or a guest's order information is seen by someone else. | Wasted fulfillment effort, refused deliveries, and breach of customer privacy. | **Version 1.2:** a guest order is looked up with the order reference and a verified contact detail through a secure mechanism (SEL-29). Knowing the reference and the contact detail is not enough. |
| RSK-21 | **Data migration failure.** *(Added in Version 1.1.)* Existing data, if migrated, is loaded incompletely or incorrectly. | Wrong products, prices, stock, or customer records at launch. | Do not assume migration. Assess the data first, then validate and reconcile anything that is loaded ([OQ-01](#222-additional-open-questions-raised-during-analysis)). *Version 1.2:* only the verified product catalog and the opening stock are brought in; historical data only if required (SEL-39). |
| RSK-22 | **Inadequate return and refund procedures.** *(Added in Version 1.1.)* The business launches without an approved policy or a consistent way to handle requests. | Inconsistent treatment of customers, disputes, and uncontrolled refunds. | **Version 1.2:** basic return management is in Release 1 (SEL-26) and the policies must be published before launch (SEL-40). The return eligibility period is still undecided (SEL-27, [TBD-09](#22-unresolved-business-decisions)). |
| RSK-23 | **Allocation drift.** *(Added in Version 1.2.)* Goods are taken from the online allocation for a store sale, or moved the other way, without a recorded transfer. Store records are paper or manual (SEL-03). | The online stock record no longer matches the goods, leading to overselling or to stock that is never offered. | Keep online stock physically identifiable where practicable; record every transfer with a reason; reconcile the online allocation by count. |
| RSK-24 | **Stock held indefinitely for uncollected orders.** *(Added in Version 1.2.)* With no fixed collection deadline (SEL-17), a reservation ends only when staff act. | Stock stays unavailable for sale, and unpaid pay-at-pickup orders accumulate. | Give staff a view of outstanding pickup orders, how long each has waited, and the reminders sent, so that review happens. Proposed in BA-002 and BA-005. |
| RSK-25 | **Separation of duties in a small team.** *(Added in Version 1.2.)* One employee may hold several roles (SEL-02), so the person who approves a sensitive operation could also be the person who carries it out. | Refunds, stock adjustments, or access changes are made without an independent check. | Apply the separation to people, not roles (SEL-10). Where it cannot be staffed, the Business Owner's oversight is the control, under an approved arrangement. |
| RSK-26 | **The selected reservation period does not fit the payment provider.** *(Added in Version 1.2.)* The 15-minute period for unpaid online orders (SEL-08) is conditional, and no provider is selected. | A payment may be confirmed after the reservation has expired, or the period may have to change. | Confirm compatibility when the provider is selected. A late payment confirmation must never create an oversold order. |

---

## 22. Unresolved Business Decisions

### 22.1 Decisions To Be Determined

Items below are **TBD** unless marked otherwise. No answer has been assumed for any open item. Two items were partly resolved in Version 1.1. The Status column was updated in Version 1.2 to show what the project owner selected at Checkpoints A, B, and C; a selection is pending formal approval by the Business Owner.

| ID | Decision | Status | What it affects |
|---|---|---|---|
| TBD-01 | Official business name | TBD | Legal documents, invoices, branding, customer communications. |
| TBD-02 | Official platform name | TBD | Branding, web address, customer communications. |
| TBD-03 | Product categories | **Partly resolved.** General products across multiple categories is confirmed (DEC-03). Categories are to be configurable (SEL-21). The exact categories and their structure remain TBD. | Catalog structure, product attributes and variants, search and filtering, delivery and return rules. |
| TBD-04 | Physical store locations | TBD | Pickup, stock locations, delivery origin. |
| TBD-05 | Pickup locations | TBD | Store Pickup workflow, checkout options, stock allocation. |
| TBD-06 | Payment gateway provider | TBD. **Deferred** at the project owner's request (SEL-42). | Online payment methods, verification, refunds, fees, currencies. |
| TBD-07 | Delivery service providers | **Partly resolved in Version 1.2.** The business's own delivery staff and third-party providers (SEL-11). The specific providers remain TBD. | Home Delivery workflow, tracking, cash-on-delivery handling. |
| TBD-08 | Delivery pricing | TBD. Left undecided at Checkpoint B (SEL-13). | Checkout totals, promotions, customer expectations. |
| TBD-09 | Return and refund policies | **Partly resolved in Version 1.2.** Basic return management is in Release 1 and returned goods are inspected and classified (SEL-26, SEL-28). The return eligibility period is undecided (SEL-27). Refund policies are deferred (SEL-42). | Return and Refund workflow, customer terms, inventory and finance handling. |
| TBD-10 | Tax and invoicing requirements | TBD. **Deferred** until business and regulatory requirements are verified (SEL-38). | Pricing display, order totals, invoices, financial reporting. |
| TBD-11 | USD/KHR exchange rate policy | **Partly resolved.** USD is the base pricing currency and KHR prices are converted from USD (DEC-08, DEC-09). The rate source, update frequency, and rounding remain TBD and are **deferred** (SEL-42). | Pricing, payment, refunds, reporting, rounding. |
| TBD-12 | Customer support channels | **Selected in Version 1.2.** A contact form and configurable business contact channels (SEL-31). The contact details are still to be provided. | Support capability, staffing, storefront contact options. |
| TBD-13 | Business operating hours | TBD | Pickup availability, delivery scheduling, support availability. |
| TBD-14 | Expected customer volume | TBD | Capacity planning, operational staffing, success targets. |
| TBD-15 | Expected order volume | TBD | Capacity planning, fulfillment staffing, success targets. |
| TBD-16 | Operational budget | TBD | Scope, technology and provider choices, staffing. |
| TBD-17 | Commercial launch date | TBD | Release planning and scope. |

### 22.2 Additional Open Questions Raised During Analysis

These questions were not in the original list of unresolved decisions. They were identified during analysis and are raised for the business to consider. No answers are assumed. Questions resolved in Version 1.1 are kept and marked for traceability. The last column was updated in Version 1.2.

| ID | Question | Why it matters | Status (Version 1.2) |
|---|---|---|---|
| OQ-01 | Is this a new business or an existing retailer, and are there existing systems, product data, customer data, or stock records to migrate or integrate? | Determines whether migration and integration are in scope. | **Partly resolved.** The business is an existing retailer (DEC-01). Stock is managed with paper or manual records (SEL-03). The verified product catalog and the opening stock are brought in, and historical data only if required (SEL-39). Whether historical data is required, and the rest of current operations, remain open. |
| OQ-02 | Which languages must the storefront and customer communications support? | Affects content, design, and effort for both applications. | **Resolved.** Khmer and English (DEC-06). The Administration Dashboard language is carried forward as OQ-13. |
| OQ-03 | Which areas of Cambodia will home delivery cover at launch? | Affects delivery providers, pricing, and address handling. | **Partly resolved in Version 1.2.** Phnom Penh at launch, expanding later (SEL-12). The detailed boundaries remain open. |
| OQ-04 | Will the physical stores also sell over the counter, and if so, will those sales use this platform or a separate system? | In-store sales draw on the same stock. If they are recorded elsewhere, overselling becomes harder to prevent. | **Resolved.** Over-the-counter sales and POS are outside the initial platform scope (DEC-14, DEC-15). The resulting stock question is carried forward as OQ-14. |
| OQ-05 | Must customers register before buying, or is guest checkout to be allowed? | Affects checkout, order tracking, and customer records. | **Resolved.** Guest and registered checkout (DEC-10). Guest order verification is carried forward as OQ-15. |
| OQ-06 | For in-store pickup, may the customer pay when collecting? | "Cash on delivery" may or may not extend to payment at pickup. | **Resolved.** Pickup orders may be paid online or at pickup (DEC-13). |
| OQ-07 | How will delivery personnel record assignments, delivery confirmation, and cash collected? | Determines whether a delivery-facing interface is needed. | **Partly resolved in Version 1.2.** Authorized staff assign deliveries manually and confirm delivery (SEL-14, SEL-15). How a third-party provider's outcome and collected cash are reported remains open. |
| OQ-08 | What happens when a delivery fails or a cash-on-delivery order is refused, and how is collected cash handed over and reconciled? | Affects stock release, cost recovery, and financial control. | **Partly resolved in Version 1.2.** Staff review a failed delivery, reschedule or cancel it, and inspect returned goods (SEL-19). The financial consequences and cash handover are deferred (SEL-42). |
| OQ-09 | Will stock be held in one location or several at launch, and can pickup orders be collected from more than one location? | Multi-location stock is listed for Release 3, but several pickup locations may require it sooner. | **Resolved.** A single inventory location at launch (DEC-05). The pickup locations themselves remain TBD-05. |
| OQ-10 | Which legal and regulatory obligations apply, including business licensing, consumer protection, and personal data protection? | Must be known before launch; requires qualified advice. | Open |
| OQ-11 | In which currency are products priced: one base currency converted to the other, or separate prices in each? | Fundamental to pricing and closely linked to TBD-11. | **Resolved.** Priced in USD, with KHR converted from USD (DEC-08, DEC-09). |
| OQ-12 | Who is the decision-maker and approver for business documents and release decisions? | Needed to move this and later documents from Draft to Approved. | **Selected in Version 1.2.** The project owner proposes and the Business Owner approves (SEL-01). Formal approval has not yet been given. |
| OQ-13 | Which language or languages must the Administration Dashboard support? *(Added in Version 1.1.)* | Affects staff usability, training, and effort. | **Selected in Version 1.2.** English initially; localization-ready (SEL-34). |
| OQ-14 | How will stock sold over the counter in the physical store be kept in step with the stock the platform offers online? *(Added in Version 1.1.)* | POS is outside the platform, but store sales may reduce the same stock. Without an approved approach the platform will oversell (RSK-15). | **Selected in Version 1.2.** A separate online stock allocation (SEL-04). Initial allocation quantities and transfer authority remain open. |
| OQ-15 | How does a guest prove entitlement to view or act on an order? *(Added in Version 1.1.)* | Guests have no account. Order information must not be exposed to others (RSK-20). | **Selected in Version 1.2.** The order reference and a verified contact detail, through a secure mechanism (SEL-29). The mechanism is a design matter. |
| OQ-16 | In which currency or currencies are online payments settled to the business, and which currencies will the payment gateway accept? *(Added in Version 1.1.)* | Affects what customers are charged, reconciliation, and refunds. Depends on TBD-06. | Open. **Deferred** (SEL-42). |
| OQ-17 | How long does an unpaid or unconfirmed order hold reserved stock before it expires? *(Added in Version 1.1.)* | Too short loses sales; too long locks stock. | **Partly resolved in Version 1.2.** 15 minutes for an unpaid online order, subject to payment provider compatibility (SEL-08). Not applied automatically to accepted cash-on-delivery or pay-at-pickup orders. |
| OQ-18 | Through which channels are customers notified, and by which providers? *(Added in Version 1.1.)* | Order notifications are in Release 1 (DEC-24). The channel determines what contact details must be collected. | **Partly resolved in Version 1.2.** In-app notifications for registered customers and configurable external notifications for all customers (SEL-32). External channels and providers remain open. |
| OQ-19 | How is a customer verified at pickup, how long is an uncollected order held, and what happens to it afterwards? *(Added in Version 1.1.)* | Affects stock release, pay-at-pickup risk, and store procedure (RSK-19). | **Selected in Version 1.2.** A unique pickup code verified by staff (SEL-16); no fixed collection deadline (SEL-17); the customer is notified and authorized staff then review (SEL-18). |

### 22.3 Decision Priority

The grouping below is a **Proposed** order for resolving the decisions that remain open after Version 1.2. It is not a schedule. Items selected at the checkpoints are no longer listed, although each still awaits formal approval. BA-002 classifies every open decision by what it blocks.

| Priority | Decisions | Reason |
|---|---|---|
| **Blocks commercial launch** | TBD-06, TBD-10, TBD-11, OQ-10, OQ-16 | Payment, currency, tax, and legal obligations. Deferred or unresolved. Launch is blocked until they are settled (CON-21). |
| **Needed before the affected requirements are final** | TBD-08, TBD-09, TBD-14, TBD-15, TBD-16, OQ-17 | Delivery pricing, the return eligibility period, expected volumes, budget, and the provider-dependent reservation period shape the requirements they touch. |
| **Needed before commercial launch** | TBD-01, TBD-02, TBD-03, TBD-04, TBD-05, TBD-07, TBD-13, TBD-17, OQ-01, OQ-03, OQ-07, OQ-08, OQ-18 | Names, the exact categories, locations, providers, hours, the launch date, and the remaining operational detail. They do not prevent requirements work. |

### 22.4 Authoritative Decision Register

This document records what was asked (Sections 22.1 and 22.2) and what the project owner selected (Section 3.2). The status of every open decision, in all five business analysis documents, is kept in one place: the **Consolidated Business Decision Register in BA-002, Section 31**. Where a status here differs from that register, the register governs. BA-003, BA-004, and BA-005 cross-reference it and keep no separate status.

---

## 23. Future Expansion Opportunities

The following are **possibilities**, not commitments. They are recorded so that earlier decisions do not unnecessarily prevent them. Each would need its own business case and approval.

| Opportunity | Description | Source |
|---|---|---|
| AI-powered product recommendations | Suggest relevant products to customers. | Release 3 (preliminary) |
| Customer loyalty programs | Reward repeat customers. | Release 3 (preliminary) |
| Marketing automation | Automate customer communications and campaigns. | Release 3 (preliminary) |
| Advanced analytics | Deeper insight into sales, customers, and operations. | Release 3 (preliminary) |
| Multiple warehouses | Hold and fulfill stock from several locations. | Release 3 (preliminary). Launch uses a single location (DEC-05) |
| Point of Sale, or integration with in-store sales | Record over-the-counter sales in the platform, or connect them to it, so that store and online stock could be managed as one. The alternatives considered before the separate online allocation was selected (SEL-04) are kept in BA-005 as decision history. | Outside the initial scope (DEC-14, DEC-15) |
| International expansion | Sell to markets beyond Cambodia. | Release 3 (preliminary) |
| Native mobile applications | Dedicated applications for mobile devices. | Release 3 (preliminary) |
| Integration with third-party delivery providers | Automated booking and tracking of deliveries. At launch, deliveries are assigned manually (SEL-14). | Under consideration ([TBD-07](#22-unresolved-business-decisions)) |
| Additional payment methods | Further ways for customers to pay as the market requires. | Dependent on [TBD-06](#22-unresolved-business-decisions) |
| Delivery beyond Phnom Penh | Extend home delivery to further areas. | Selected direction: expand later (SEL-12) |
| Linking guest orders to an account; repeat purchasing; product comparison | Conveniences identified in BA-004 (RG-04, RG-05, RG-07). | Proposed for Release 2 consideration (RG-04, RG-05); proposed deferral (RG-07) |

---

## 24. Conclusion

This document establishes the business foundation for a commercial, single-vendor e-commerce platform that adds an online sales channel to an existing retail business in Cambodia. It confirms the business model, the two applications, the storefront languages, the pricing and currency approach, the checkout model, the payment and fulfillment methods, the launch scope, the intended capabilities, and seventeen core business principles that later work must respect.

It also proposes objectives, workflows, a release strategy, a technical direction, and success criteria. These remain proposals until the business approves them.

Version 1.1 settled the decisions that most constrained requirements work. Version 1.2 records the project owner's selections on the questions that remained most pressing: who decides, how the store's stock and online stock are kept apart, when stock is reserved and deducted, how delivery and pickup run, how cancellations and returns are handled, and what must be in place before launch. What now stands between this baseline and a commercial launch is formal approval by the Business Owner, and the payment, currency, tax, and legal policies that were deferred.

**Requested actions**

1. Business Owner: review this document and BA-002 to BA-005, and approve the selections of Section 3.2 or request changes.
2. Confirm or amend the Proposed items: vision, objectives, workflows, release strategy, technical direction, and success criteria.
3. Decide the initial online allocation and who approves allocation transfers (BA-002 UBD-61).
4. Assign owners and target dates to the decisions that remain open (BA-002, Section 31), beginning with those that block commercial launch.

**Related and next documents.** BA-002 Business Requirements, BA-003 Stakeholder Analysis, BA-004 User Personas, and BA-005 Business Rules have been consolidated against this version, each at Version 1.1. The next planned document is the Software Requirements Specification (`docs/02-requirements/SRS.md`). It has not been started.

---

## 25. Document Revision History

| Version | Date | Author | Status | Description |
|---|---|---|---|---|
| 1.0 | 2026-12-06 | Business Analysis | Draft — Pending Review | Initial draft of the Business Overview. |
| 1.1 | 2026-12-06 | Business Analysis | Revised — Pending Final Review | Recorded the approved business decisions DEC-01 to DEC-17 (Section 3.1) and the approved Release 1 inclusions DEC-18 to DEC-25 (Section 17.4). Updated the business background to an existing retail business; storefront languages; USD base pricing with converted KHR; guest and registered checkout; single inventory location; payment options for delivery and pickup; exclusion of POS; and the commercial launch scope. Added CAP-S-17 to CAP-S-20, CAP-A-20 to CAP-A-22, WF-06, BP-17, ASM-09 to ASM-12, CON-11 to CON-16, RSK-15 to RSK-22, and OQ-13 to OQ-19. Marked OQ-02, OQ-04, OQ-05, OQ-06, OQ-09, and OQ-11 as resolved; OQ-01, TBD-03, and TBD-11 as partly resolved; and ASM-08 as superseded. Revised OBJ-02, SC-02, ASM-02, CON-05, RSK-06, RSK-09, RSK-12, WF-01 to WF-05, and the decision priority. No identifier was removed or renumbered. |
| 1.2 | 2026-12-06 | Business Analysis | Consolidated Planning Baseline — Pending Formal Business Approval | Consolidation of Version 1.1 after Checkpoints A (business operations and inventory), B (delivery and store pickup), and C (commercial policies and release scope). Registered the project owner's selections SEL-01 to SEL-42 (Section 3.2) and the decision authority (Section 3.3). **Policy changes:** separate online stock allocation, reservation at order placement, a conditional 15-minute period for unpaid online orders, and stock deduction at dispatch or confirmed collection (Section 16.7); own and third-party delivery, Phnom Penh coverage, manual assignment, staff confirmation; pickup code, no fixed collection deadline; cancellation by request with staff review; basic return management in Release 1; email and password registration; secure guest order lookup; Khmer default; English dashboard; mobile-first and responsive design; WCAG 2.2 AA as a target; persistent cart; published policies; Business Owner launch approval. **Additions:** label Selected; capabilities CAP-S-21 to CAP-S-24 and CAP-A-23 to CAP-A-25; constraints CON-17 to CON-21; risks RSK-23 to RSK-26; Section 17.5; Section 22.4. **Corrected:** WF-05 no longer places the return process in Release 2; refund approval and execution are separate; ASM-10 superseded; RSK-15 reduced. **Workflows revised:** WF-01, WF-02, WF-03, WF-05, WF-06. **Still open:** delivery pricing, the return eligibility period, tax and invoicing, payment and currency policies (deferred), names, exact categories, locations, hours, legal obligations, staff assignments, volumes, budget, and launch date. **Approval:** selected by the project owner; formal approval by the Business Owner has not been given. No identifier was renumbered or reused. |
