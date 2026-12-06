# Business Overview — Commercial E-commerce Platform

## 1. Document Information

| Field | Value |
|---|---|
| Document ID | BA-001 |
| Document Title | Business Overview |
| Document Type | Business Overview |
| Version | 1.1 |
| Status | Revised — Pending Final Review |
| Project Type | Commercial E-commerce Platform |
| Business Model | Single-Vendor Retail |
| Initial Market | Cambodia |
| Date Prepared | 2026-12-06 (Version 1.0) |
| Date Revised | 2026-12-06 (Version 1.1) |
| Prepared By | Business Analysis |
| Reviewers / Approvers | TBD — to be named by the Business Owner |
| File Location | `docs/01-business-analysis/BUSINESS_OVERVIEW.md` |
| Child Document | BA-002 Business Requirements Document — `docs/01-business-analysis/BUSINESS_REQUIREMENTS.md` |
| Next Planned Document | `docs/01-business-analysis/STAKEHOLDERS.md` (not yet started) |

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

**Version 1.1.** This version records the business decisions approved by the project owner after Version 1.0. They are registered with `DEC-` identifiers in [Section 3.1](#31-approved-business-decisions-version-11) and [Section 17.4](#174-release-1-inclusions-approved-in-version-11) and are **Confirmed**. No identifier from Version 1.0 has been removed or renumbered. Items that no longer apply are kept and marked as resolved or superseded. New items continue the existing numbering. Changes are summarized in [Section 25](#25-document-revision-history).

### 1.3 Reference Identifiers

Items in this document carry stable identifiers so that later documents can cite them.

| Prefix | Item | Section |
|---|---|---|
| `DEC-` | Approved business decision | [3.1](#31-approved-business-decisions-version-11), [17.4](#174-release-1-inclusions-approved-in-version-11) |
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

Within the physical store, the platform covers online orders and pickup only. **Point of Sale (POS) is outside the initial scope.** Because the store may still sell the same stock over the counter, keeping store sales and online availability in step is a launch-critical open decision ([OQ-14](#222-additional-open-questions-raised-during-analysis)).

The platform consists of two applications:

- a **Customer Storefront**, where customers discover products, place orders, pay, and track purchases; and
- an **Administration Dashboard**, where authorized staff run the business: products, inventory, orders, payments, fulfillment, customers, and reporting.

The platform is to be delivered through a controlled Software Development Life Cycle in staged releases. A three-release strategy is proposed: commercial launch, business operations, and business growth. A technology stack is also proposed. Neither is final.

Version 1.1 resolves several decisions that were open in Version 1.0 and adds eight operational controls to the commercial launch scope ([Section 17.4](#174-release-1-inclusions-approved-in-version-11)). Decisions still open include the business and platform names, the specific product categories, store and pickup locations, the payment gateway, delivery providers and pricing, return and refund policy, tax and invoicing requirements, and the exchange rate source, update frequency, and rounding. How the business operates today has not yet been documented. Open items are listed in [Section 22](#22-unresolved-business-decisions).

This document does not authorize implementation. It is a revised version pending final review.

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
- How the business operates today: its existing systems, records, data, and processes for products, stock, sales, payments, suppliers, and customers ([OQ-01](#222-additional-open-questions-raised-during-analysis)). Nothing about current operations has been assumed. The information to be collected is set out in BA-002.
- How stock sold over the counter in the physical store will be kept in step with the platform ([OQ-14](#222-additional-open-questions-raised-during-analysis)).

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
| Specific product categories and their structure | TBD ([TBD-03](#22-unresolved-business-decisions)). General products across multiple categories is confirmed (DEC-03). |
| Exchange rate source, update frequency, and rounding | TBD ([TBD-11](#22-unresolved-business-decisions)) |
| How store sales and online stock are kept in step | TBD — launch-critical ([OQ-14](#222-additional-open-questions-raised-during-analysis)) |
| Payment gateway provider | TBD ([TBD-06](#22-unresolved-business-decisions)) |
| Delivery by internal personnel, third-party providers, or both | TBD ([TBD-07](#22-unresolved-business-decisions)) — both are under consideration |
| Delivery pricing | TBD ([TBD-08](#22-unresolved-business-decisions)) |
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
| STK-07 | Delivery Personnel | Internal or external (TBD) | TBD — see [OQ-07](#222-additional-open-questions-raised-during-analysis) |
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
| How stock sold in the physical store is kept in step with the platform | Launch-critical and undecided. See [OQ-14](#222-additional-open-questions-raised-during-analysis). |
| Migration of existing product, stock, customer, or historical data | Depends on what data exists and whether the business wants it migrated. Not assumed. See [OQ-01](#222-additional-open-questions-raised-during-analysis). |
| An application or interface for delivery personnel | Depends on the delivery model. See [OQ-07](#222-additional-open-questions-raised-during-analysis). |
| Integration with accounting or other business systems | Depends on existing systems and tax requirements. See [OQ-01](#222-additional-open-questions-raised-during-analysis), [TBD-10](#22-unresolved-business-decisions). |

### 11.4 Out of Scope for This Phase

This phase produces this document only. No application code, database schema, API, authentication, infrastructure, or user interface design is produced.

---

## 12. Customer Storefront Overview

The Customer Storefront is the public face of the business. It is a responsive web application intended to work on phones, tablets, and desktop computers.

Its purpose is to let a customer complete a purchase with confidence, from finding a product to receiving it.

| Area | What the customer can do |
|---|---|
| **Language and currency** | Use the storefront in Khmer or English, and see prices in USD and KHR. |
| **Account** | Register, sign in, and manage a personal profile and saved addresses. An account is optional: customers may also buy as guests. |
| **Discovery** | Browse products by category, search, and filter results. |
| **Product information** | View product details and choose between variants. |
| **Selection** | Add products to a shopping cart or save them to a wishlist. |
| **Purchase** | Check out as a guest or a registered customer, choose delivery or pickup, and choose a payment method available for that choice. |
| **After purchase** | Registered customers view their order history. Guests look up an individual order through a secure check. All customers track order progress and receive order notifications. |
| **Feedback** | Rate and review products. |

The storefront displays prices and availability but does not decide them. The business's servers are the authoritative source for both ([BP-01](#16-core-business-principles)).

The individual capabilities are listed in [Section 14.1](#141-customer-storefront-capabilities).

---

## 13. Administration Dashboard Overview

The Administration Dashboard is the internal workspace for staff. It is a secure web application available only to authorized staff, and what each person can see and do depends on their role.

Its purpose is to let the business run its operations accurately and accountably.

| Area | What staff can do |
|---|---|
| **Oversight** | View a business overview dashboard, analytics, and reports. |
| **Catalog** | Manage products, categories, variants, and SKUs. |
| **Inventory** | Manage stock levels and review stock movements. |
| **Procurement** | Manage suppliers, purchase orders, and goods receiving. |
| **Sales operations** | Manage orders, payments, and refunds. |
| **Fulfillment** | Manage home delivery and store pickup. |
| **Customers** | Manage customer records and support customer enquiries. |
| **Commercial** | Manage promotions and discounts. |
| **Administration** | Manage staff, roles and access, system settings, and audit logs. |

The individual capabilities are listed in [Section 14.2](#142-administration-dashboard-capabilities).

---

## 14. Core Business Capabilities

The capability lists below are **Confirmed** as the intended high-level capabilities of the platform. The **Release** column is preliminary:

- **R1 / R2 / R3 — Stated** means the capability is named in the preliminary release strategy provided by the business.
- **Proposed** means the capability was not explicitly placed in a release and a placement is suggested here for approval.
- **R1 — Confirmed** means the capability was approved for the commercial launch scope in Version 1.1. The approving decision is cited.

Descriptions are high level. Detailed requirements will be defined in the Business Requirements document.

### 14.1 Customer Storefront Capabilities

| ID | Capability | Description | Release |
|---|---|---|---|
| CAP-S-01 | Customer registration and authentication | Customers create an account and sign in securely. | R1 — Stated |
| CAP-S-02 | Product browsing | Customers view the product catalog. | R1 — Stated |
| CAP-S-03 | Product search and filtering | Customers find products by search terms and filters. | R1 — Stated |
| CAP-S-04 | Product categories | Products are organized into categories for navigation. | R1 — Stated (part of catalog) |
| CAP-S-05 | Product details and variants | Customers view product information and select a variant. | R1 — Stated (part of catalog) |
| CAP-S-06 | Shopping cart | Customers collect products before purchase. | R1 — Stated |
| CAP-S-07 | Wishlist | Customers save products for later. | Proposed — release TBD |
| CAP-S-08 | Checkout | Customers confirm an order, as a guest or a registered customer. | R1 — Stated |
| CAP-S-09 | Address management | Customers save and manage delivery addresses. | Proposed R1 — needed for home delivery |
| CAP-S-10 | Payment selection | Customers choose a payment method available for the chosen fulfillment method: online payment or cash on delivery for home delivery; online payment or payment at pickup for in-store pickup. | R1 — Stated; options confirmed (DEC-12, DEC-13) |
| CAP-S-11 | Delivery or pickup selection | Customers choose home delivery or in-store pickup. | R1 — Stated |
| CAP-S-12 | Order history | Customers view their past orders. | Proposed R1 |
| CAP-S-13 | Order tracking | Customers follow the progress of an order. | Proposed R1 |
| CAP-S-14 | Product ratings and reviews | Customers rate and review products. | Proposed — release TBD |
| CAP-S-15 | Customer notifications | Customers are informed of important order events. | R1 — Confirmed for order-related notifications (DEC-24) |
| CAP-S-16 | Customer profile management | Customers maintain their personal details. | Proposed R1 |
| CAP-S-17 | Guest checkout | Customers buy without creating an account. *(Added in Version 1.1.)* | R1 — Confirmed (DEC-10) |
| CAP-S-18 | Guest order lookup | Guests check the progress of their own order through a secure check. *(Added in Version 1.1.)* | Proposed R1 — follows from DEC-10 |
| CAP-S-19 | Language selection | Customers use the storefront in Khmer or English. *(Added in Version 1.1.)* | R1 — Confirmed (DEC-06) |
| CAP-S-20 | Dual-currency price display | Customers see prices in USD and in KHR converted from USD. *(Added in Version 1.1.)* | R1 — Confirmed (DEC-07 to DEC-09) |

### 14.2 Administration Dashboard Capabilities

| ID | Capability | Description | Release |
|---|---|---|---|
| CAP-A-01 | Business overview dashboard | A summary view of current business activity. | Proposed R1 (essential form) |
| CAP-A-02 | Product and category management | Staff create and maintain products and categories. | R1 — Stated |
| CAP-A-03 | Product variant and SKU management | Staff maintain variants and their unique SKUs. | R1 — Stated (part of catalog) |
| CAP-A-04 | Inventory management | Staff view and manage stock levels. | R1 — Stated |
| CAP-A-05 | Stock movement tracking | Every stock change is recorded and reviewable. | R1 — Confirmed (DEC-22) |
| CAP-A-06 | Supplier management | Staff maintain supplier records. | R2 — Stated |
| CAP-A-07 | Purchase order management | Staff raise and track purchase orders. | R2 — Stated |
| CAP-A-08 | Goods receiving | Staff record and verify received goods. | Basic goods receiving: R1 — Confirmed (DEC-23). Receiving against purchase orders: R2 — Stated |
| CAP-A-09 | Order management | Staff review and progress customer orders. | R1 — Stated |
| CAP-A-10 | Payment and refund management | Staff view, verify, and reconcile payments and process refunds. | Payments: R1 — Stated. Basic refund management: R1 — Confirmed (DEC-19). Full returns and refunds process: R2 — Stated |
| CAP-A-11 | Delivery management | Staff assign and track deliveries. | R1 — Stated |
| CAP-A-12 | Store pickup management | Staff manage pickup readiness and collection. | R1 — Stated |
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

### 14.3 Supporting Capabilities

These are implied by the confirmed context and are listed so they are not overlooked.

| Capability | Basis |
|---|---|
| Payment verification and transaction tracking | Confirmed requirement of the payment methods. |
| Inventory reservation | Required by [BP-03](#16-core-business-principles) to [BP-05](#16-core-business-principles). |
| Multi-currency handling (USD and KHR) | Confirmed: prices are set in USD and KHR prices are converted from USD ([BP-17](#16-core-business-principles)). The rate source, update frequency, and rounding remain open ([TBD-11](#22-unresolved-business-decisions)). |
| Bilingual customer-facing content (Khmer and English) | Confirmed storefront languages (DEC-06). |
| Single inventory location | Confirmed for launch (DEC-05). |

---

## 15. High-Level Business Workflows

> **Status of these workflows: Proposed.**
>
> The workflows below describe the intended sequence of business activity. They are **not** finalized operational policies. Timings, responsibilities, approval levels, exceptions, and eligibility conditions are not defined here. Each workflow lists the policies it depends on that remain open. Detailed workflows and business rules will be documented in later phases.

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
| Shopping cart | The customer collects the items they intend to buy. |
| Checkout | The customer checks out as a guest or a registered customer, confirms items, chooses delivery or pickup, and provides the necessary details. Prices and availability are confirmed by the business's servers. |
| Payment selection | For home delivery, the customer chooses online payment or cash on delivery. For in-store pickup, the customer chooses online payment or payment at pickup. |
| Order confirmation | The order is accepted and stock is reserved for it. An online payment counts as successful only once verified. The customer is sent an order confirmation. |
| Fulfillment | The order follows the Home Delivery ([WF-02](#152-wf-02--home-delivery-workflow)) or Store Pickup ([WF-03](#153-wf-03--store-pickup-workflow)) workflow. |
| Order completion | The customer has received or collected the order. |

**Changed in Version 1.1:** guest and registered checkout (DEC-10); payment options by fulfillment method (DEC-12, DEC-13).

**Open policies:** payment gateway ([TBD-06](#22-unresolved-business-decisions)); exchange rate source, update frequency, and rounding ([TBD-11](#22-unresolved-business-decisions)); delivery pricing ([TBD-08](#22-unresolved-business-decisions)); how long an unpaid order holds stock ([OQ-17](#222-additional-open-questions-raised-during-analysis)); how a guest proves entitlement to view an order ([OQ-15](#222-additional-open-questions-raised-during-analysis)).

### 15.2 WF-02 — Home Delivery Workflow

```mermaid
flowchart LR
    A[Order received] --> B[Order validation]
    B --> C[Inventory preparation]
    C --> D[Packaging]
    D --> E[Delivery assignment]
    E --> F[Delivery]
    F --> G[Confirmation]
```

| Step | Business description |
|---|---|
| Order received | A confirmed order for home delivery reaches the operations team. |
| Order validation | Staff check that the order can be fulfilled, including payment status and delivery details. |
| Inventory preparation | The reserved items are picked from stock at the single inventory location. |
| Packaging | The items are packed for delivery. |
| Delivery assignment | The order is assigned to internal delivery personnel or a third-party provider. |
| Delivery | The order is taken to the customer. Cash is collected for cash-on-delivery orders. |
| Confirmation | Delivery is confirmed and the order is completed. |

**Open policies:** delivery providers ([TBD-07](#22-unresolved-business-decisions)); delivery pricing ([TBD-08](#22-unresolved-business-decisions)); delivery coverage ([OQ-03](#222-additional-open-questions-raised-during-analysis)); handling of failed deliveries and refused cash-on-delivery orders ([OQ-08](#222-additional-open-questions-raised-during-analysis)); handover and reconciliation of collected cash ([OQ-08](#222-additional-open-questions-raised-during-analysis)).

### 15.3 WF-03 — Store Pickup Workflow

```mermaid
flowchart LR
    A[Order received] --> B[Order validation]
    B --> C[Inventory preparation]
    C --> D[Ready for pickup]
    D --> E[Customer notification]
    E --> F[Customer verification]
    F --> G[Collection]
    G --> H[Completion]
```

| Step | Business description |
|---|---|
| Order received | A confirmed order for store pickup reaches the operations team. |
| Order validation | Staff check that the order can be fulfilled, including payment status. A pay-at-pickup order proceeds without prior payment. |
| Inventory preparation | The reserved items are picked and set aside at the pickup location. |
| Ready for pickup | The order is marked as ready to collect. |
| Customer notification | The customer is told the order is ready. |
| Customer verification | Staff confirm that the person collecting is entitled to the order. |
| Collection | For a pay-at-pickup order, payment is taken and recorded before the goods are handed over. The customer then takes the order. |
| Completion | The order is completed only after collection is confirmed ([BP-14](#16-core-business-principles)). |

**Changed in Version 1.1:** payment at pickup is permitted (DEC-13); stock is held at a single inventory location (DEC-05).

**Open policies:** pickup locations ([TBD-05](#22-unresolved-business-decisions)), including how goods reach a pickup location that is not the inventory location; operating hours ([TBD-13](#22-unresolved-business-decisions)); the verification method, how long an uncollected order is held, and what happens afterwards ([OQ-19](#222-additional-open-questions-raised-during-analysis)).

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
    A[Customer request] --> B[Eligibility review]
    B --> C[Product inspection<br/>where applicable]
    C --> D{Approval or rejection}
    D -->|Approved| E[Refund processing<br/>where applicable]
    D -->|Rejected| R[Customer informed]
    E --> F[Inventory adjustment]
```

| Step | Business description |
|---|---|
| Customer request | The customer asks to return a product or receive a refund. |
| Eligibility review | Staff assess the request against the return and refund policy. |
| Product inspection | Where a product is returned, its condition is inspected. |
| Approval or rejection | The request is approved or rejected, and the customer is informed. |
| Refund processing | Where a refund is due, it is processed and recorded. |
| Inventory adjustment | Stock records are updated. Returned or damaged products do not automatically become available for sale ([BP-13](#16-core-business-principles)). |

**Changed in Version 1.1:** basic refund management is part of Release 1 (DEC-19). The full return process remains proposed for Release 2.

**Open policies:** the return and refund policy itself ([TBD-09](#22-unresolved-business-decisions)), including eligibility, time limits, refund method, refund currency, and who bears return delivery cost.

### 15.6 WF-06 — Order Cancellation Workflow

*Added in Version 1.1. Basic order cancellation is part of Release 1 (DEC-18).*

```mermaid
flowchart LR
    A[Cancellation requested<br/>or required] --> B[Eligibility check]
    B --> C[Cancellation confirmed<br/>by authorized staff]
    C --> D[Stock reservation released]
    D --> E[Refund where payment<br/>was received]
    E --> F[Customer notified]
```

| Step | Business description |
|---|---|
| Cancellation requested or required | The customer asks to cancel, or the business must cancel, for example because an item proves unavailable or a payment is not completed. |
| Eligibility check | Staff check that the order can still be cancelled at its current stage. |
| Cancellation confirmed | Authorized staff confirm the cancellation and record the reason. |
| Stock reservation released | Stock held for the order becomes available again ([BP-05](#16-core-business-principles)). |
| Refund where payment was received | Where the customer has already paid, a refund is raised and recorded. |
| Customer notified | The customer is told that the order has been cancelled and, where applicable, refunded. |

**Open policies:** up to which stage an order may be cancelled, and by whom; whether customers may cancel for themselves; refund method and timing ([TBD-09](#22-unresolved-business-decisions)); how long an unpaid order is held before it expires ([OQ-17](#222-additional-open-questions-raised-during-analysis)).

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

---

## 17. Preliminary Release Strategy

> **Status: Proposed — subject to business validation, except where marked Confirmed.** The Release 1 inclusions in [Section 17.4](#174-release-1-inclusions-approved-in-version-11) were approved in Version 1.1 and are Confirmed. The remaining release contents are as provided by the business. Release dates are not set ([TBD-17](#22-unresolved-business-decisions)).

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
| **Release 2** | Business Operations | Supplier management; procurement; goods receiving against purchase orders; the full returns and refunds process; promotions; extended customer support; advanced business reporting. *The basic forms of goods receiving, refund management, and customer support moved to Release 1 in Version 1.1.* |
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
| 7 | **Open.** Wishlist and ratings and reviews are still not placed in a release. The other capabilities carry proposed placements in [Section 14.1](#141-customer-storefront-capabilities) and BA-002. |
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
| ASM-03 | The business will have staff to perform the roles in [Section 9](#9-business-stakeholders), though one person may hold several roles. | Workflows and access design must be simplified or adjusted. |
| ASM-04 | A payment provider that supports verified online payments in Cambodia in the required currencies can be engaged. | Online payment in Release 1 is at risk. |
| ASM-05 | Customers will use the storefront mainly through web browsers on phones and computers, so a responsive web application is sufficient for launch. | Native mobile applications may need to be brought forward. |
| ASM-06 | Every sellable item can be identified by a unique SKU. | Catalog and inventory design must be reviewed. |
| ASM-07 | Business decisions marked TBD will be made by the Business Owner or a delegate in time to avoid delaying dependent work. | Requirements and design work will be delayed or need rework. |
| ASM-08 | **Superseded in Version 1.1.** The original assumption, that the platform is new with no existing system or data to migrate, no longer holds because the business is an existing retailer (DEC-01). Replaced by ASM-09. | — |
| ASM-09 | Migration of existing or historical data is not assumed. Existing product, stock, and customer data will be assessed first, and the business will decide what is brought into the platform. | Migration effort and launch timing must be reviewed once the data is known. See [OQ-01](#222-additional-open-questions-raised-during-analysis). |
| ASM-10 | The physical store will continue to sell over the counter outside the platform, and those sales may draw on the same stock that the platform sells online. | If store stock and online stock are fully separate, RSK-15 is reduced and [OQ-14](#222-additional-open-questions-raised-during-analysis) is simpler to decide. |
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
| RSK-15 | **Stock discrepancy with the physical store.** *(Added in Version 1.1.)* The store sells over the counter outside the platform, and POS is out of scope, so store sales may not be reflected in the stock offered online. | Overselling, cancelled orders, refunds, and loss of customer trust from the first day of trading. | **Launch-critical.** The business must approve an approach before launch ([OQ-14](#222-additional-open-questions-raised-during-analysis)). The options are assessed in BA-002. No approach has been selected. |
| RSK-16 | **Incorrect opening stock.** *(Added in Version 1.1.)* The quantities first entered into the platform do not match what the business physically holds. | Every later availability figure is wrong, and errors are hard to trace back. | Count and validate stock, and have the opening quantities approved, before launch. |
| RSK-17 | **Incomplete product information.** *(Added in Version 1.1.)* Products lack prices, images, descriptions, or content in one of the two languages. | Products cannot be published, or are published in a misleading or incomplete state. | Assess existing product data early; agree the minimum information a product needs before it is published. |
| RSK-18 | **Duplicate or inconsistent SKUs.** *(Added in Version 1.1.)* Existing product identifiers are missing, duplicated, or used inconsistently. | Stock and sales are recorded against the wrong item. | Assess existing identifiers and agree a SKU standard before product data is loaded. |
| RSK-19 | **Uncollected pickup orders.** *(Added in Version 1.1.)* Customers do not collect, especially where payment is due only at pickup. | Stock stays reserved and unsold; staff time is wasted. | Decide the holding period and what happens afterwards ([OQ-19](#222-additional-open-questions-raised-during-analysis)). |
| RSK-20 | **Guest checkout misuse and exposure.** *(Added in Version 1.1.)* Guest orders are placed with false details, or a guest's order information is seen by someone else. | Wasted fulfillment effort, refused deliveries, and breach of customer privacy. | Decide how guests are verified ([OQ-15](#222-additional-open-questions-raised-during-analysis)); limit what an order lookup reveals. |
| RSK-21 | **Data migration failure.** *(Added in Version 1.1.)* Existing data, if migrated, is loaded incompletely or incorrectly. | Wrong products, prices, stock, or customer records at launch. | Do not assume migration. Assess the data first, then validate and reconcile anything that is loaded ([OQ-01](#222-additional-open-questions-raised-during-analysis)). |
| RSK-22 | **Inadequate return and refund procedures.** *(Added in Version 1.1.)* The business launches without an approved policy or a consistent way to handle requests. | Inconsistent treatment of customers, disputes, and uncontrolled refunds. | Approve and publish the policy before launch ([TBD-09](#22-unresolved-business-decisions)). Basic refund management is in Release 1 (DEC-19). |

---

## 22. Unresolved Business Decisions

### 22.1 Decisions To Be Determined

Items below are **TBD** unless marked otherwise. No answer has been assumed for any open item. Owners and target dates are also to be assigned. Two items were partly resolved in Version 1.1 and are marked.

| ID | Decision | Status | What it affects |
|---|---|---|---|
| TBD-01 | Official business name | TBD | Legal documents, invoices, branding, customer communications. |
| TBD-02 | Official platform name | TBD | Branding, web address, customer communications. |
| TBD-03 | Product categories | **Partly resolved.** General products across multiple categories is confirmed (DEC-03). The specific categories and their structure remain TBD. | Catalog structure, product attributes and variants, search and filtering, delivery and return rules. |
| TBD-04 | Physical store locations | TBD | Pickup, stock locations, delivery origin. |
| TBD-05 | Pickup locations | TBD | Store Pickup workflow, checkout options, stock allocation. |
| TBD-06 | Payment gateway provider | TBD | Online payment methods, verification, refunds, fees, currencies. |
| TBD-07 | Delivery service providers | TBD | Home Delivery workflow, tracking, cash-on-delivery handling. |
| TBD-08 | Delivery pricing | TBD | Checkout totals, promotions, customer expectations. |
| TBD-09 | Return and refund policies | TBD | Return and Refund workflow, customer terms, inventory and finance handling. |
| TBD-10 | Tax and invoicing requirements | TBD | Pricing display, order totals, invoices, financial reporting. |
| TBD-11 | USD/KHR exchange rate policy | **Partly resolved.** USD is the base pricing currency and KHR prices are converted from USD (DEC-08, DEC-09). The rate source, update frequency, and rounding remain TBD. | Pricing, payment, refunds, reporting, rounding. |
| TBD-12 | Customer support channels | TBD | Support capability, staffing, storefront contact options. |
| TBD-13 | Business operating hours | TBD | Pickup availability, delivery scheduling, support availability. |
| TBD-14 | Expected customer volume | TBD | Capacity planning, operational staffing, success targets. |
| TBD-15 | Expected order volume | TBD | Capacity planning, fulfillment staffing, success targets. |
| TBD-16 | Operational budget | TBD | Scope, technology and provider choices, staffing. |
| TBD-17 | Commercial launch date | TBD | Release planning and scope. |

### 22.2 Additional Open Questions Raised During Analysis

These questions were not in the original list of unresolved decisions. They were identified during analysis and are raised for the business to consider. No answers are assumed. Questions resolved in Version 1.1 are kept and marked for traceability.

| ID | Question | Why it matters | Status (Version 1.1) |
|---|---|---|---|
| OQ-01 | Is this a new business or an existing retailer, and are there existing systems, product data, customer data, or stock records to migrate or integrate? | Determines whether migration and integration are in scope. | **Partly resolved.** The business is an existing retailer (DEC-01). Its existing systems, data, and records, and whether any are migrated or integrated, remain open. |
| OQ-02 | Which languages must the storefront and customer communications support? | Affects content, design, and effort for both applications. | **Resolved.** Khmer and English (DEC-06). The Administration Dashboard language is carried forward as OQ-13. |
| OQ-03 | Which areas of Cambodia will home delivery cover at launch? | Affects delivery providers, pricing, and address handling. | Open |
| OQ-04 | Will the physical stores also sell over the counter, and if so, will those sales use this platform or a separate system? | In-store sales draw on the same stock. If they are recorded elsewhere, overselling becomes harder to prevent. | **Resolved.** Over-the-counter sales and POS are outside the initial platform scope (DEC-14, DEC-15). The resulting stock question is carried forward as OQ-14. |
| OQ-05 | Must customers register before buying, or is guest checkout to be allowed? | Affects checkout, order tracking, and customer records. | **Resolved.** Guest and registered checkout (DEC-10). Guest order verification is carried forward as OQ-15. |
| OQ-06 | For in-store pickup, may the customer pay when collecting? | "Cash on delivery" may or may not extend to payment at pickup. | **Resolved.** Pickup orders may be paid online or at pickup (DEC-13). |
| OQ-07 | How will delivery personnel record assignments, delivery confirmation, and cash collected? | Determines whether a delivery-facing interface is needed. | Open |
| OQ-08 | What happens when a delivery fails or a cash-on-delivery order is refused, and how is collected cash handed over and reconciled? | Affects stock release, cost recovery, and financial control. | Open |
| OQ-09 | Will stock be held in one location or several at launch, and can pickup orders be collected from more than one location? | Multi-location stock is listed for Release 3, but several pickup locations may require it sooner. | **Resolved.** A single inventory location at launch (DEC-05). The pickup locations themselves remain TBD-05. |
| OQ-10 | Which legal and regulatory obligations apply, including business licensing, consumer protection, and personal data protection? | Must be known before launch; requires qualified advice. | Open |
| OQ-11 | In which currency are products priced: one base currency converted to the other, or separate prices in each? | Fundamental to pricing and closely linked to TBD-11. | **Resolved.** Priced in USD, with KHR converted from USD (DEC-08, DEC-09). |
| OQ-12 | Who is the decision-maker and approver for business documents and release decisions? | Needed to move this and later documents from Draft to Approved. | Open |
| OQ-13 | Which language or languages must the Administration Dashboard support? *(Added in Version 1.1.)* | Affects staff usability, training, and effort. | Open |
| OQ-14 | How will stock sold over the counter in the physical store be kept in step with the stock the platform offers online? *(Added in Version 1.1.)* | POS is outside the platform, but store sales may reduce the same stock. Without an approved approach the platform will oversell (RSK-15). | Open — **launch-critical** |
| OQ-15 | How does a guest prove entitlement to view or act on an order? *(Added in Version 1.1.)* | Guests have no account. Order information must not be exposed to others (RSK-20). | Open |
| OQ-16 | In which currency or currencies are online payments settled to the business, and which currencies will the payment gateway accept? *(Added in Version 1.1.)* | Affects what customers are charged, reconciliation, and refunds. Depends on TBD-06. | Open |
| OQ-17 | How long does an unpaid or unconfirmed order hold reserved stock before it expires? *(Added in Version 1.1.)* | Too short loses sales; too long locks stock. | Open |
| OQ-18 | Through which channels are customers notified, and by which providers? *(Added in Version 1.1.)* | Order notifications are in Release 1 (DEC-24). The channel determines what contact details must be collected. | Open |
| OQ-19 | How is a customer verified at pickup, how long is an uncollected order held, and what happens to it afterwards? *(Added in Version 1.1.)* | Affects stock release, pay-at-pickup risk, and store procedure (RSK-19). | Open |

### 22.3 Decision Priority

The grouping below is a **Proposed** order for resolving the decisions that remain open, based on how much later work each one blocks. It is not a schedule. Resolved items are no longer listed. BA-002 classifies the open decisions in finer detail.

| Priority | Decisions | Reason |
|---|---|---|
| **Launch-critical** | OQ-14, TBD-06, TBD-10, OQ-10, OQ-12 | A safe commercial launch is not possible without them, and they shape core design. They should be decided first. |
| **1 — Needed before implementation** | TBD-03, TBD-04, TBD-05, TBD-07, TBD-08, TBD-09, TBD-11, TBD-14, TBD-15, TBD-16, OQ-01, OQ-03, OQ-07, OQ-13, OQ-15, OQ-16, OQ-17, OQ-18, OQ-19 | These determine the catalog, pricing, providers, policies, data, and scale that the affected areas are built around. |
| **2 — Needed before commercial launch** | TBD-01, TBD-02, TBD-12, TBD-13, TBD-17, OQ-08 | These are required to go live but block less of the earlier work. |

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
| Point of Sale, or integration with in-store sales | Record over-the-counter sales in the platform, or connect them to it, so that store and online stock stay in step automatically. | Outside the initial scope (DEC-15). One possible answer to [OQ-14](#222-additional-open-questions-raised-during-analysis) |
| International expansion | Sell to markets beyond Cambodia. | Release 3 (preliminary) |
| Native mobile applications | Dedicated applications for mobile devices. | Release 3 (preliminary) |
| Integration with third-party delivery providers | Automated booking and tracking of deliveries. | Under consideration ([TBD-07](#22-unresolved-business-decisions)) |
| Additional payment methods | Further ways for customers to pay as the market requires. | Dependent on [TBD-06](#22-unresolved-business-decisions) |

---

## 24. Conclusion

This document establishes the business foundation for a commercial, single-vendor e-commerce platform that adds an online sales channel to an existing retail business in Cambodia. It confirms the business model, the two applications, the storefront languages, the pricing and currency approach, the checkout model, the payment and fulfillment methods, the launch scope, the intended capabilities, and seventeen core business principles that later work must respect.

It also proposes objectives, workflows, a release strategy, a technical direction, and success criteria. These remain proposals until the business approves them.

Version 1.1 settles the decisions that most constrained requirements work. Two findings now matter most. First, POS is outside the platform while the store may still sell the same stock, so the business must approve how store sales and online availability are kept in step before launch ([OQ-14](#222-additional-open-questions-raised-during-analysis)). Second, how the business operates today has not been documented, so the size of the transition, including any data migration, is not yet known ([OQ-01](#222-additional-open-questions-raised-during-analysis)).

**Requested actions**

1. Review this document and approve it or request changes.
2. Confirm or amend the Proposed items: vision, objectives, workflows, release strategy, technical direction, and success criteria.
3. Decide how stock sold in the physical store will be kept in step with the platform ([OQ-14](#222-additional-open-questions-raised-during-analysis)).
4. Assign owners and target dates to the decisions in [Section 22](#22-unresolved-business-decisions).

**Related and next documents.** The Business Requirements Document (BA-002, `docs/01-business-analysis/BUSINESS_REQUIREMENTS.md`) has been drafted against this version. The next planned document is the stakeholder analysis (`docs/01-business-analysis/STAKEHOLDERS.md`). It has not been started.

---

## 25. Document Revision History

| Version | Date | Author | Status | Description |
|---|---|---|---|---|
| 1.0 | 2026-12-06 | Business Analysis | Draft — Pending Review | Initial draft of the Business Overview. |
| 1.1 | 2026-12-06 | Business Analysis | Revised — Pending Final Review | Recorded the approved business decisions DEC-01 to DEC-17 (Section 3.1) and the approved Release 1 inclusions DEC-18 to DEC-25 (Section 17.4). Updated the business background to an existing retail business; storefront languages; USD base pricing with converted KHR; guest and registered checkout; single inventory location; payment options for delivery and pickup; exclusion of POS; and the commercial launch scope. Added CAP-S-17 to CAP-S-20, CAP-A-20 to CAP-A-22, WF-06, BP-17, ASM-09 to ASM-12, CON-11 to CON-16, RSK-15 to RSK-22, and OQ-13 to OQ-19. Marked OQ-02, OQ-04, OQ-05, OQ-06, OQ-09, and OQ-11 as resolved; OQ-01, TBD-03, and TBD-11 as partly resolved; and ASM-08 as superseded. Revised OBJ-02, SC-02, ASM-02, CON-05, RSK-06, RSK-09, RSK-12, WF-01 to WF-05, and the decision priority. No identifier was removed or renumbered. |
