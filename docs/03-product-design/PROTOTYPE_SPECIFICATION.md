# Prototype Specification

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | PD-006 |
| Title | Prototype Specification |
| Version | 1.0 |
| Status | Draft — Pending Product Design Review |
| Phase | Product Design — Task 11, Combined Product and UX/UI Design |
| Date | 2026-12-06 |
| Repository baseline | Commit `9b0625a799a0a2a64e2fcb0d2dc8437f3bb0b39d`; sources and counts in [PD-001 Section 1.1](PRODUCT_VISION.md#11-source-baseline) |
| Related documents | PD-002 User Journeys; PD-003 Information Architecture; PD-004 UX Specification; PD-005 UI Design System |
| Next planned task | Task 12 — Combined Technical System Design |

---

## 2. Purpose and Scope

This document is the handoff to a UI designer, a design tool, or a later frontend implementation agent. It describes how the priority screens are composed and connected. **No visual prototype or design file has been created.** Everything here is a specification for creating one. No external design project was created or changed.

### 2.1 Priority Groups

| Group | Meaning | Screens |
|---|---|---|
| P0 | Essential for initial design and implementation | 34 |
| P1 | Required Release 1 operational screens | 18 |
| P2 | Conditional, deferred, or later-release screens | 8 |

Groups are design execution priorities. They do not replace the business priorities of the requirements. The full list with readiness is in PD-004 Section 5.

### 2.2 Viewports

| Frame | Size | Used for |
|---|---|---|
| Mobile S | 320 × 640 | Verification of every storefront screen |
| Mobile | 375 × 812 | Primary storefront composition |
| Tablet | 768 × 1024 | Storefront check; pickup counter and approvals |
| Desktop | 1440 × 900 | Storefront desktop; primary dashboard composition |
| Desktop M | 1280 × 800 | Dashboard check on common laptops |

### 2.3 Reading the Compositions

Wireframes are schematic. Brackets mark business placeholders, for example [Business name]. Component names refer to PD-005 (CMP-NN). Behaviour and states are specified in PD-004; compositions add only layout, hierarchy, and annotations.

---

## 3. Storefront Priority Screens

### 3.1 Homepage — SCR-S-001

```text
Mobile 375
┌─────────────────────────────────┐
│ ☰  [Business name]      🔍  🛒2 │  header 56, sticky compact
│                    ខ្មែរ | English│  language switcher (CMP-08)
├─────────────────────────────────┤
│ [ Search products         ] (→) │  search (CMP-14), prominent
├─────────────────────────────────┤
│ Categories                      │  h2
│ [Cat] [Cat] [Cat] [Cat] →       │  scrollable row, See all
├─────────────────────────────────┤
│ [Category name]        See all →│  one section per category
│ ┌──────┐ ┌──────┐               │  product cards (CMP-23), 2 col
│ │ img  │ │ img  │               │
│ │ Name │ │ Name │               │
│ │ USD  │ │ USD  │               │
│ │ In st│ │ Out  │               │
│ └──────┘ └──────┘               │
├─────────────────────────────────┤
│ Delivery in [service area] ·    │  business information band
│ Pickup at [pickup location] ·   │  (CMP-24)
│ Contact us                      │
├─────────────────────────────────┤
│ Footer: help, policies, track   │
└─────────────────────────────────┘
```

| Aspect | Specification |
|---|---|
| Information priority | Search and categories, then products, then service information |
| Desktop transformation | Header 72 with inline category menu and search field; categories as a 6-tile grid; product sections in 4 columns |
| States | Skeleton tiles and cards; empty product sections hidden; section errors inline |
| Accessibility | One `h1` (visually the business name); sections with `h2`; horizontal row also reachable through See all |
| Annotations | No hero banner unless the business supplies one. No promotional content |

### 3.2 Product Listing — SCR-S-002 and SCR-S-003

| Aspect | Specification |
|---|---|
| Layout | Breadcrumb or back link; `h1` with result count; Filter and sort button (mobile) or filter column (desktop); grid; pagination |
| Components | CMP-04, CMP-20, CMP-23, CMP-05, CMP-41 |
| Primary action | Open product |
| Secondary | Filter, sort, clear filters |
| Responsive | 2, 3, 4 columns; filters as full-screen dialog below 1024 px |
| States | Grid skeleton; "No products match these filters" with Clear all; search empty state with the term |
| Annotations | Filter changes update the count live; the dialog's Apply shows "Show [n] products" |

### 3.3 Product Details — SCR-S-004

```text
Mobile 375
┌─────────────────────────────────┐
│ ← [Category]                    │
│ ┌─────────────────────────────┐ │
│ │         image 1:1           │ │  gallery (CMP-31), swipe
│ └─────────────────────────────┘ │
│  ● ○ ○ ○                         │
│ Product name (h1, 2 lines max)  │
│ USD [price]                     │  price (CMP-27); KHR line hidden
│ ✓ In stock                      │  availability (CMP-28)
│ Colour: [value]                 │  variant selector (CMP-21)
│ [A] [B] [C ✕ Out of stock]      │
│ Size: [value]                   │
│ [S] [M] [L]                     │
│ Quantity  [−] 1 [+]             │  stepper (CMP-17)
│ [        Add to cart        ]   │  primary, 48
│ Delivery in [service area]      │  information card
│ Pickup at [pickup location]     │
│ Description …                   │
│ Delivery · Returns · Privacy    │  policy links
├─────────────────────────────────┤
│ USD [price]   [ Add to cart ]   │  sticky bar after scroll
└─────────────────────────────────┘
```

| Aspect | Specification |
|---|---|
| Information priority | Image, name, price, availability, variant, Add to cart; then delivery and pickup; then description |
| Desktop transformation | Two columns: gallery 7 of 12, purchase panel 5 of 12 and sticky; description full width below |
| States | Selected variant out of stock: Add to cart disabled with "This option is out of stock"; added: toast with View cart |
| Accessibility | Variant groups with legends; sticky bar does not cover focus |
| Annotations | Address updates with `sku`; selecting an unavailable value updates price and state but not the button |

### 3.4 Shopping Cart — SCR-S-005

| Aspect | Specification |
|---|---|
| Layout | `h1` Cart ([n] items); line list; notice "Items are not reserved"; summary card with Subtotal and "Delivery charge calculated at checkout"; Checkout |
| Components | CMP-17, CMP-02, CMP-27, CMP-35 (line notices), CMP-36 (Undo) |
| Primary action | Checkout (sticky on mobile) |
| Secondary | Change quantity, remove, continue shopping |
| Responsive | Desktop: lines 8 columns, summary 4 columns sticky |
| States | Changed lines show inline warning alerts; empty cart state with categories |
| Annotations | A blocking line disables Checkout with "Remove unavailable items to continue" |

### 3.5 Checkout — SCR-S-006, SCR-S-007, SCR-S-008

```text
Mobile 375, step 3
┌─────────────────────────────────┐
│ [Business name]   ខ្មែរ|EN  Help │  reduced header
│ ① Contact ─ ② Delivery ─ ❸ Review│  step indicator (CMP-09)
│ Review your order (h1)          │
│ Items (2)                 Edit  │
│  Name · variant · qty · USD     │
│ Contact                   Edit  │
│ Delivery to [address]     Edit  │
│  Usually [estimate]             │  only if configured
│ Payment                         │  conditional section
│  [approved methods only]        │
│ ☐ I accept the [terms]          │  only if required
│ Subtotal          USD [amount]  │
│ Delivery charge   [amount or    │
│                   not available]│
│ Total             USD [amount]  │  hidden if any part unknown
├─────────────────────────────────┤
│ Total USD [amount] [Place order]│  sticky action bar
└─────────────────────────────────┘
```

| Aspect | Specification |
|---|---|
| Step 1 layout | Guest and Sign in as two equal radio cards; contact form; Continue |
| Step 2 layout | Fulfillment radio cards (Home delivery, Store pickup); address form or saved addresses; service area result; estimate; Continue |
| Step 3 layout | As wireframe |
| Information priority | What, where, how much, then the action |
| Desktop transformation | Form column 7 of 12, order summary 5 of 12 sticky |
| States | Validation summary at top; placement progress "Placing your order…"; refusal banners for price change, stock, unavailable delivery charge; connection loss "Checking whether your order was placed" |
| Accessibility | Focus to step heading on each step; error summary focus; sticky bar repeats total in text |
| Annotations | Place order is disabled when the total is not determined, with the reason in text next to it |

### 3.6 Order Confirmation — SCR-S-009

| Aspect | Specification |
|---|---|
| Layout | Success icon and `h1` "Order placed"; reference in `font.code` with Copy; next step for delivery or pickup; summary card; how to find the order later; buttons |
| Primary action | View order (registered) or Track order instructions (guest) |
| Secondary | Continue shopping |
| Annotations | No upsell sections |

### 3.7 Login and Registration — SCR-S-010, SCR-S-011

| Aspect | Specification |
|---|---|
| Layout | Centred reading container; `h1`; form; secondary links; on checkout entry, a "Continue as guest" link of equal weight |
| Components | CMP-10, CMP-11, CMP-01, CMP-35 |
| States | Neutral sign-in error; neutral registration response; rate limit message |
| Responsive | Same single column at all sizes, maximum 440 px |

### 3.8 Customer Account — SCR-S-013

| Aspect | Specification |
|---|---|
| Layout | Account navigation (tabs on mobile, side list on desktop); recent orders; profile card with Edit; language preference; Close account section at the bottom |
| Primary action | View orders |
| Annotations | Close account opens a confirmation dialog with password re-entry |

### 3.9 Order History — SCR-S-015

| Aspect | Specification |
|---|---|
| Layout | Filter tabs Current and Past; order cards: reference, date, item count, total, order and fulfillment status badges (payment where applicable) |
| States | Empty state with note on guest orders |
| Responsive | Cards on all sizes; two columns from 1024 px |

### 3.10 Order Details — SCR-S-016

```text
Mobile 375
┌─────────────────────────────────┐
│ ← Orders                        │
│ Order [reference]     Copy      │
│ Placed [date, time]             │
│ ┌ Order ──────────────────────┐ │  status panels (CMP-26)
│ │ ● In progress               │ │
│ └─────────────────────────────┘ │
│ ┌ Payment ────────────────────┐ │  where applicable
│ │ ○ Pay at pickup             │ │
│ └─────────────────────────────┘ │
│ ┌ Pickup ─────────────────────┐ │
│ │ ✓ Ready for pickup          │ │
│ │ Bring your pickup code to   │ │
│ │ [pickup location]           │ │
│ │ Code  [ 4 8 2 7 1 9 ]  Copy │ │  font.code
│ └─────────────────────────────┘ │
│ Timeline                        │  CMP-33
│ Items · totals as placed        │
│ [Request cancellation]          │  only while allowed
│ Need help with this order?      │
└─────────────────────────────────┘
```

The code in the wireframe is illustrative; the format of the pickup code is decided in Task 12 within TGT-20.

| Aspect | Specification |
|---|---|
| Desktop transformation | Status panels in three columns; timeline and items side by side |
| Accessibility | Each panel headed by its lifecycle name |
| Annotations | Actions appear only when allowed; the reason is shown when an expected action is missing ("Already dispatched") |

### 3.11 Guest Order Verification — SCR-S-017

| Aspect | Specification |
|---|---|
| Layout | Reading container; `h1` "Track your order"; Step 1 fields (reference, contact detail) and Send code; Step 2 code entry (CMP-22), Verify, Send a new code |
| States | Neutral message after Step 1; invalid, expired, too many attempts; verified → SCR-S-016 with a verified-access banner |
| Accessibility | One-time code autocomplete; error announced |
| Annotations | No order data in any state before verification |

### 3.12 Customer Support — SCR-S-021

| Aspect | Specification |
|---|---|
| Layout | `h1` Contact us; contact channels card (placeholders); contact form; link to policies |
| States | Sent confirmation; abuse-protection wait message |

---

## 4. Administration Priority Screens

All dashboard screens share the shell:

```text
Desktop 1440
┌────────────┬───────────────────────────────────────────────────────┐
│ [Business] │ ☰  Search orders, products, customers   🔔3  ✔2  Name ▾│  top bar 56
│ Overview   ├───────────────────────────────────────────────────────┤
│ Orders     │ Page title                      [Secondary] [Primary] │
│ Fulfillment│ Filters / tabs                                        │
│ Inventory  │ Content                                               │
│ Catalog    │                                                       │
│ Customers  │                                                       │
│ Approvals 2│                                                       │
│ Reports    │                                                       │
│ Admin      │                                                       │
└────────────┴───────────────────────────────────────────────────────┘
 sidebar 248, only permitted groups
```

### 4.1 Staff Login — SCR-A-001

| Aspect | Specification |
|---|---|
| Layout | Centred card on `color.background.default`; [Business name] wordmark; email, password, Sign in; second factor step when required |
| Annotations | Environment label shown in non-production environments |

### 4.2 Dashboard Overview — SCR-A-002

```text
Desktop 1440 (content area)
Overview                               Data as of [time]  Refresh
Needs action
┌───────────┐┌───────────┐┌───────────┐┌───────────┐
│Awaiting   ││Failed     ││Awaiting   ││Approvals  │
│preparation││deliveries ││collection ││for you    │
│    12     ││     2     ││  5        ││    2      │
│Open list →││Review →   ││longest 3d ││Open →     │
└───────────┘└───────────┘└───────────┘└───────────┘
┌───────────┐┌───────────┐┌───────────┐┌───────────┐
│Cancellation││Returns   ││Exceptions ││Failed     │
│requests 1 ││ 0         ││ 1         ││notices 0  │
└───────────┘└───────────┘└───────────┘└───────────┘
Inventory: Low stock [n] · Open discrepancies [n]
Orders by state: Placed [n] · Confirmed [n] · In fulfillment [n] …
Recent activity (list)
```

Figures in the wireframe are illustrative layout values, not data.

| Aspect | Specification |
|---|---|
| Information priority | Needs action first; then orders and inventory; then activity |
| Responsive | 4, 2, 1 tiles per row |
| Annotations | Tiles hidden without permission; no charts or financial figures |

### 4.3 Product List — SCR-A-003

| Aspect | Specification |
|---|---|
| Layout | Title and New product; filter bar (state, category, missing Khmer, missing English, no image); table (CMP-32) |
| Columns | Thumbnail, name (EN, KM), category, state, SKUs, content KM, content EN, updated |
| Annotations | Content columns show "Complete" or "Missing" with icons |

### 4.4 Product Editor — SCR-A-004

| Aspect | Specification |
|---|---|
| Layout | Sticky header (name, state badge, Save, Publish or Withdraw, more); left: section navigation; centre: sections; right column (from 1280 px): publication checklist and history |
| Sections | Details; Content (English and Khmer side by side); Images (CMP-19, reorder with buttons and drag); Variants and SKUs (attribute builder and SKU grid); Prices; Categories |
| States | Unsaved changes banner; checklist items link to fields; concurrent edit refusal |
| Annotations | Publish opens a confirmation listing the checklist; price changes open a confirmation with previous and new values |

### 4.5 Category Management — SCR-A-005

| Aspect | Specification |
|---|---|
| Layout | Tree (left) with Move up, Move down, Indent, Outdent buttons and drag; detail form (right) with names in both languages |

### 4.6 Inventory Overview — SCR-A-006

```text
Desktop 1440
Inventory                [Record count] [New transfer] [Receive goods]
Search SKU or product   Filters: Low stock · Discrepancy · On hold
┌────────────────────┬────────┬──────────────┬───────────┬───────┬──────────┬──────┐
│ Product · variant  │Sellable│Reserved 🔒    │ Available │Damaged│Returned  │Flags │
│ SKU                │        │held for orders│ =S − R    │       │awaiting  │      │
├────────────────────┼────────┼──────────────┼───────────┼───────┼──────────┼──────┤
│ [Product] · [var]  │   20   │     15       │  **5**    │   1   │    0     │ Low  │
│ [SKU]              │        │              │           │       │          │      │
└────────────────────┴────────┴──────────────┴───────────┴───────┴──────────┴──────┘
```

Figures are illustrative.

| Aspect | Specification |
|---|---|
| Information priority | Available, with Sellable and Reserved beside it; then flags |
| Responsive | Below 768 px each SKU is a card: Available large, Sellable and Reserved beneath |
| Annotations | Column help explains each quantity; no inline editing of quantities |

### 4.7 Stock Movement History — SCR-A-007

| Aspect | Specification |
|---|---|
| Layout | SKU header with CMP-29; movement table: time, type, change per quantity, reference link, staff member, reason |
| Annotations | Read-only; filters by type and period |

### 4.8 Goods Receiving — SCR-A-008

| Aspect | Specification |
|---|---|
| Layout | Receipt form: source, date; lines table with SKU picker, stated, counted, damaged, note; effect summary panel (CMP-29 before and after); Confirm receipt |
| Annotations | Discrepancy rows highlighted with warning tone; confirmation dialog lists the effect per SKU |

### 4.9 Online Inventory Allocation — SCR-A-009

| Aspect | Specification |
|---|---|
| Layout | Transfer form: SKU, direction toggle, quantity (maximum shown for Out), reason; effect summary; Submit; transfer history table |
| Annotations | When configured as sensitive, the button reads "Submit for approval" |

### 4.10 Inventory Adjustment — SCR-A-010

| Aspect | Specification |
|---|---|
| Layout | Request list with state badges; New request form: SKU, quantity column, change, reason, evidence note; effect summary; request detail with approval indicator (CMP-34) |
| States | Pending approval; approved awaiting execution; blocked by reservations with affected orders list; executed |
| Annotations | The requester sees "Waiting for approval by another person" instead of Approve |

### 4.11 Order List — SCR-A-012

| Aspect | Specification |
|---|---|
| Layout | Quick views as tabs with counts (Needs preparation, Ready to dispatch, Failed deliveries, Awaiting collection, Exceptions, All); filter bar; table |
| Columns | Reference, placed, customer, method, order state, payment state, fulfillment state, total, flags |

### 4.12 Order Details — SCR-A-013

```text
Desktop 1440
Order [reference] · placed [date time]     Flags: Exception
┌ Order ───────┐┌ Payment ─────┐┌ Reservation ─┐┌ Pickup ──────┐
│ In fulfill-  ││ Awaiting     ││ Active (2)   ││ Ready for    │
│ ment         ││ payment      ││              ││ pickup       │
│ since [time] ││ (pay at      ││              ││ waiting 2d   │
│              ││ pickup)      ││              ││              │
└──────────────┘└──────────────┘└──────────────┘└──────────────┘
Next actions: [Verify pickup code] [Send reminder] [Cancel order…]
┌ Items (snapshot) ──────────────────────┐┌ Customer (restricted) ─┐
│ Name · variant · SKU · qty · price     ││ Name, contact          │
└────────────────────────────────────────┘│ Pickup location        │
┌ History ───────────────────────────────┐└────────────────────────┘
│ time · state change · staff · reason   │
└────────────────────────────────────────┘
```

| Aspect | Specification |
|---|---|
| Information priority | States, then next actions, then items, then customer and history |
| Responsive | Tablet: state panels 2 by 2; phone: stacked, next actions in a sticky bar |
| Annotations | Next actions computed from states and permissions; Cancel order requires a reason |

### 4.13 Delivery Management — SCR-A-014

| Aspect | Specification |
|---|---|
| Layout | State tabs with counts; table per tab; row actions per state: Mark prepared, Assign, Confirm dispatch, Record delivered, Record failed attempt, Review |
| Dispatch dialog | Lists orders and SKUs; states the stock deduction and the end of customer cancellation; Confirm dispatch |
| Annotations | Assign opens a delivery party picker; no automatic assignment |

### 4.14 Pickup Management — SCR-A-016

```text
Tablet 768, counter mode
┌──────────────────────────────────────────────┐
│ Pickup        [ Enter pickup code      ] (Verify)│
├──────────────────────────────────────────────┤
│ ✓ Code matches order [reference]              │
│ Customer: [name]                              │
│ Items: 2 · [Product] · [Product]              │
│ Payment: Paid ✓   or   Pay at pickup: [amount]│
│                                               │
│ [        Confirm collection        ]          │  primary 48
└──────────────────────────────────────────────┘
Tabs: Awaiting preparation · Ready (waiting time ↓) · Collected · …
```

| Aspect | Specification |
|---|---|
| States | Invalid code (error, attempt recorded); already collected (neutral, shows when and by whom, no action); payment not established (Confirm disabled with reason) |
| Annotations | Collection confirmation dialog states the stock deduction; Ready tab shows waiting time and Send reminder; no deadline indicators unless a waiting level is set |

### 4.15 Return Inspection — SCR-A-019

| Aspect | Specification |
|---|---|
| Layout | Queue of units awaiting inspection; inspection panel per unit: product, source (return or failed delivery), condition note, Sellable or Damaged choice, effect summary, Confirm |
| Annotations | Classification is required before any stock is restored |

### 4.16 Approval Requests — SCR-A-020

```text
Desktop 1440
Approvals   [Awaiting my decision 2] [My requests] [Approved awaiting execution] [History]
┌───────────────────────────────────────────────────────────┐
│ Stock adjustment · [SKU] · −3 sellable                    │
│ Requested by [name] · [time] · Reason: [text]             │
│ Effect: Sellable 20 → 17 · Reserved 15 · Available 5 → 2  │
│ Requested ✓ [name] → Approval ○ → Execution ○             │  CMP-34
│                                  [Reject…] [Approve]      │
└───────────────────────────────────────────────────────────┘
```

Figures are illustrative.

| Aspect | Specification |
|---|---|
| Responsive | Cards stack on phones; Approve and Reject full width |
| Annotations | Requester sees no Approve button; approver sees no Execute button; oversight arrangement label where used |

### 4.17 Staff Management — SCR-A-025

| Aspect | Specification |
|---|---|
| Layout | Staff table (name, roles, state, last sign-in); staff detail with roles, effective permissions summary, sessions, Disable |
| Annotations | Assign roles opens a request for approval; own roles not editable |

### 4.18 Audit Logs — SCR-A-027

| Aspect | Specification |
|---|---|
| Layout | Filters: period, person, action type, record; table: time, person, action, record link, previous and new values (expandable), reason |
| Annotations | Read-only; the viewer's own entries are marked "Your action" |

---

## 5. Prototype Interaction Flows

Each flow lists the frames to connect and the business transition each step represents. Frames are named per Section 6.2.

| Flow | Frames and triggers | Business transitions preserved |
|---|---|---|
| Browse → Product → Cart → Checkout → Confirmation | S-001 tap category → S-002 tap card → S-004 select variant → tap Add to cart → toast View cart → S-005 Checkout → S-006 Continue as guest → S-007 choose pickup → S-008 Place order → S-009 | Cart holds no reservation; reservation created only at placement (Placed or Confirmed per payment method); alternative frames for price change and insufficient stock on S-008 |
| Guest verification → Order details | S-017 enter reference and contact → neutral message frame → code entry → S-016 verified | No order data before verification; frames for invalid, expired, too many attempts |
| Customer order → Cancellation request | S-016 Request cancellation → S-018 form → S-016 with "Cancellation requested" | Request changes nothing until staff decide; frame for refusal after dispatch |
| Product list → Product editor → Publication | A-003 New product → A-004 draft → complete checklist → Publish dialog → A-004 Published | Draft → Published (SM-01) only with checklist met |
| Goods receiving → Inventory update | A-008 new receipt → effect summary → Confirm dialog → A-007 shows receipt movement → A-006 updated quantities | Sellable increases by counted undamaged units; damaged to Damaged |
| Order details → Preparation → Dispatch | A-013 Prepare → A-014 Prepared tab → Assign → Confirm dispatch dialog → A-013 Out for delivery | Confirmed → In fulfillment; Delivery Awaiting preparation → Prepared → Assigned → Out for delivery; reservation Active → Consumed at dispatch |
| Pickup preparation → Verification → Collection | A-016 Awaiting preparation → Mark ready → Ready tab → counter Verify code → match frame → Confirm collection dialog → Collected | Ready for pickup → Collected only with code and payment; reservation Consumed at collection; already-collected frame |
| Return request → Inspection → Classification | S-019 request → A-018 approve → A-019 receive → inspect → Sellable or Damaged | Requested → Approved → Goods received → Assessed (SM-07); stock restored only after classification |
| Sensitive operation → Approval → Execution | A-010 request (requester) → A-020 as approver: Approve → A-020 as a third person: Execute → A-010 Executed | Requester, approver, executor are different people; frames show the blocked actions for the requester and the approver |

---

## 6. Design Tool Handoff

These instructions prepare later design tool work. No design file was created and none should be created or changed without the business's authorization.

### 6.1 Page Organization

| Page | Contents |
|---|---|
| 00 Cover | Project name placeholder, version, status, links to PD-001 to PD-006 |
| 01 Foundations | Colour, typography (Khmer and English specimens), spacing, radius, shadow, grid, breakpoints |
| 02 Components | CMP-01 to CMP-42 with all variants and states |
| 03 Patterns | Forms, tables, confirmations, empty and error states, status presentation |
| 10 Storefront P0 | P0 storefront screens at Mobile and Desktop, plus Mobile S checks |
| 11 Storefront P1 | P1 storefront screens |
| 20 Dashboard P0 | P0 dashboard screens at Desktop, plus Tablet for SCR-A-016 and SCR-A-020 |
| 21 Dashboard P1 | P1 dashboard screens |
| 30 Prototypes | Flows of Section 5 |
| 90 Conditional and later | P2 screens as outlines only, each labelled with its blocking decision |
| 99 Archive | Superseded explorations |

### 6.2 Naming Conventions

| Item | Convention | Example |
|---|---|---|
| Frame | `[Screen ID] [Screen name] / [Viewport] / [State]` | `SCR-S-008 Checkout review / Mobile / Price changed` |
| Component | `[Category]/[Component]/[Variant]` | `Action/Button/Primary` |
| Component variant properties | `size`, `state`, `tone`, `hasIcon`, `language` | `size=md, state=loading` |
| Token variables | Same names as PD-005 tokens | `color.status.warning` |
| Text styles | `[token] / [language]` | `font.body / km` |

### 6.3 Design Token Organization

| Collection | Modes | Contents |
|---|---|---|
| Primitives | — | Raw colour values and numeric scales |
| Semantic | Light (dark reserved, not designed) | `color.*` tokens of PD-005 Section 4 referencing primitives |
| Typography | English, Khmer | `font.*` tokens with language-specific size and line height |
| Spacing and size | Storefront, Dashboard | `space.*`, `size.*`, `radius.*`; dashboard mode uses smaller control sizes |

### 6.4 Component Variants

Every component includes, where it applies: all sizes; states default, hover, pressed, focus, disabled, loading, error; tones; English and Khmer content; long-content variants (two-line labels, long Khmer names) to test text expansion.

### 6.5 Responsive Frames

Each P0 storefront screen at Mobile S, Mobile, and Desktop; each P0 dashboard screen at Desktop and Desktop M, plus Tablet where Section 4 says so. Every screen has frames for loading, empty, error, and success states where PD-004 defines them, in at least one viewport.

### 6.6 Auto-Layout Expectations

1. All components and screens use auto layout with spacing from `space.*` only.
2. Text layers hug content vertically; no fixed text heights (Khmer expansion).
3. Buttons hug content horizontally with minimum widths; never fixed widths.
4. Grids use layout grids from PD-005 Section 5.3.
5. Tables are built from row components so density modes switch by variant.

### 6.7 Prototype Interaction Requirements

1. Connect the nine flows of Section 5 with their failure branches.
2. Use instant or short dissolve transitions; no decorative motion.
3. Overlays (dialogs, drawers, toasts) as overlays, not as separate full frames.
4. Show focus order annotations on P0 screens.
5. Mark every placeholder in brackets; never use realistic invented brand names, prices, or addresses.

### 6.8 Developer Handoff Expectations

1. Each frame names its screen ID, so it traces to PD-004 and the requirements.
2. Tokens are referenced by name; no unnamed values.
3. Annotations cover: accessible names, focus order, live region announcements, keyboard behaviour, and states.
4. Khmer specimens are reviewed by a linguistic reviewer before handoff.
5. The handoff states which screens are conditional and on which decision (Section 8).

---

## 7. Design Traceability

### 7.1 Persona → Journey → Use Case → Screen → Requirement → Acceptance Criterion

Functional requirements and acceptance criteria are those UC-001 and AC-001 assign to each use case. Persona columns come from the journeys.

| Use case | Personas | Journeys | Screens | Functional requirements | Acceptance criteria |
|---|---|---|---|---|---|
| UC-ACC-001 | PER-CUS-002 | UJ-PUR-002 | SCR-S-011 | FR-ACC-001, FR-ACC-002, FR-ACC-011 | AC-SEC-001 to AC-SEC-003 |
| UC-ACC-002 | PER-CUS-002 | UJ-PUR-002 | SCR-S-010, SCR-S-012 | FR-ACC-003, FR-ACC-004, FR-ACC-011 | AC-SEC-004 to AC-SEC-006, AC-SEC-018 |
| UC-ACC-003 | PER-CUS-001, PER-CUS-002 | UJ-PUR-004 | SCR-S-013, SCR-S-014, SCR-A-021 | FR-ACC-005, FR-ACC-006, FR-ACC-013, FR-ADM-004 | AC-PRV-002 to AC-PRV-004 |
| UC-SHP-001 | PER-CUS-001, PER-CUS-003 | UJ-DIS-001, UJ-DIS-002 | SCR-S-001, SCR-S-002, SCR-S-003 | FR-STO-001 to FR-STO-003, FR-STO-005 | AC-CAT-007, AC-PER-001 |
| UC-SHP-002 | PER-CUS-003 | UJ-DIS-003 | SCR-S-004 | FR-CAT-010, FR-LOC-003, FR-STO-004, FR-STO-005 | AC-CAT-006, AC-PER-004 |
| UC-SHP-003 | PER-CUS-001 | UJ-PUR-001 | SCR-S-005 | FR-CHK-001 to FR-CHK-003 | AC-INV-004 |
| UC-SHP-004 | PER-CUS-001, PER-CUS-002 | UJ-PUR-003 | SCR-S-005, SCR-S-023 | FR-CHK-003 to FR-CHK-005 | AC-CHK-004, AC-CHK-008 |
| UC-CHK-001 | PER-CUS-002 | UJ-PUR-002 | SCR-S-006 | FR-CHK-006 to FR-CHK-008, FR-CHK-013, FR-CHK-016 | AC-ACC-003, AC-CHK-002, AC-CHK-003, AC-CHK-009, AC-CHK-010 |
| UC-CHK-002 | PER-CUS-001 | UJ-PUR-001 | SCR-S-006 | FR-ACC-008, FR-CHK-006, FR-CHK-007, FR-CHK-013, FR-CHK-016 | AC-CHK-001, AC-LOC-008 |
| UC-CHK-003 (critical) | PER-CUS-001, PER-CUS-002 | UJ-PUR-001, UJ-PUR-002 | SCR-S-008, SCR-S-009 | FR-CHK-015, FR-CHK-017 to FR-CHK-019, FR-INV-015, FR-INV-016, FR-NOT-001, FR-NOT-010, FR-ORD-001 to FR-ORD-003 | AC-ACC-006, AC-AVL-002, AC-AVL-003, AC-INV-001 to AC-INV-003, AC-NOT-001 to AC-NOT-003, AC-ORD-001 to AC-ORD-003, AC-PER-002, AC-PER-005 |
| UC-CHK-004 | PER-CUS-001, PER-CUS-002 | UJ-PUR-004 | SCR-S-007 | FR-CHK-008, FR-CHK-009, FR-CHK-011, FR-CHK-014 | AC-CHK-005, AC-CHK-006 |
| UC-CHK-005 | PER-CUS-001 | UJ-PUR-005 | SCR-S-007, SCR-S-022 | FR-CHK-008, FR-CHK-010, FR-CHK-011, FR-PUP-002 | AC-CHK-007, AC-PUP-001 |
| UC-ORD-001 | PER-CUS-002 | UJ-ORD-001 | SCR-S-015, SCR-S-016, SCR-S-020 | FR-ACC-007, FR-NOT-007, FR-ORD-006, FR-STO-006 | AC-LOC-005, AC-NOT-004, AC-ORD-004, AC-ORD-006, AC-ORD-007, AC-SEC-009 |
| UC-ORD-002 (critical) | PER-CUS-001 | UJ-ORD-002 | SCR-S-016, SCR-S-017 | FR-ACC-009 to FR-ACC-012 | AC-SEC-014 to AC-SEC-016 |
| UC-ORD-003 | PER-CUS-001, PER-CUS-002 | UJ-ORD-003 | SCR-S-018 | FR-RET-001 to FR-RET-003 | AC-CAN-002, AC-CAN-003 |
| UC-ORD-004 | PER-CUS-002 | UJ-ORD-004 | SCR-S-019 | FR-RET-007 | AC-RET-001 |
| UC-SPT-001 | PER-CUS-001, PER-CUS-002, PER-CUS-003 | UJ-SPT-001 | SCR-S-021 | FR-SPT-001, FR-SPT-002 | AC-SPT-001, AC-SPT-003 |
| UC-LOC-001 | PER-CUS-001, PER-CUS-002, PER-CUS-003 | UJ-DIS-001, UJ-LOC-001 | SCR-S-001 | FR-LOC-001 to FR-LOC-005 | AC-LOC-001 to AC-LOC-004 |
| UC-STA-001 | PER-ADM-001, PER-ADM-002, PER-ADM-003, PER-ADM-004, PER-ADM-005, PER-ADM-006 | UJ-STA-001 | SCR-A-001 | FR-ADM-001, FR-STA-001 | AC-LOC-006, AC-SEC-007, AC-SEC-017 |
| UC-STA-002 | PER-ADM-001, PER-ADM-002 | UJ-STF-001 | SCR-A-025 | FR-STA-002, FR-STA-010 | AC-SEC-012 |
| UC-STA-003 | PER-ADM-001, PER-ADM-002 | UJ-STF-001 | SCR-A-026 | FR-STA-003 to FR-STA-006 | AC-SEC-008, AC-SEC-011 |
| UC-STA-004 (critical) | PER-ADM-001, PER-ADM-002, PER-ADM-003 | UJ-APR-001 | SCR-A-020 | FR-STA-007, FR-STA-008, FR-STA-010, FR-STA-011 | AC-AUD-003, AC-SEC-010, AC-SEC-013 |
| UC-CAT-001 | PER-ADM-002 | UJ-CAT-001 | SCR-A-003, SCR-A-004, SCR-A-005 | FR-CAT-001 to FR-CAT-003, FR-CAT-006, FR-CAT-007, FR-CAT-009 | AC-CAT-002, AC-CAT-003 |
| UC-CAT-002 | PER-ADM-002 | UJ-CAT-002 | SCR-A-004 | FR-CAT-004, FR-CAT-005, FR-CAT-010, FR-CAT-011 | AC-CAT-001, AC-CAT-004 |
| UC-CAT-003 | PER-ADM-002 | UJ-CAT-003 | SCR-A-004 | FR-CAT-008, FR-LOC-006, FR-LOC-010 | AC-CAT-005, AC-SEC-020 |
| UC-INV-001 | PER-ADM-003 | UJ-INV-002 | SCR-A-008 | FR-SUP-001 to FR-SUP-005 | AC-RCV-001 to AC-RCV-003 |
| UC-INV-002 | PER-ADM-003, PER-CND-001 | UJ-INV-003 | SCR-A-006, SCR-A-007, SCR-A-009 | FR-INV-001, FR-INV-002, FR-INV-007, FR-INV-008, FR-MIG-005 | AC-INV-005, AC-INV-006 |
| UC-INV-003 | PER-ADM-001, PER-ADM-003 | UJ-INV-004 | SCR-A-010 | FR-INV-009 to FR-INV-011, FR-INV-013 | AC-INV-007, AC-INV-008, AC-INV-013, AC-INV-014 |
| UC-INV-004 | PER-ADM-001, PER-ADM-003, PER-ADM-004 | UJ-INV-005 | SCR-A-007, SCR-A-011 | FR-INV-004, FR-INV-005, FR-INV-012 | AC-INV-011 |
| UC-INV-005 (critical) | PER-ADM-001, PER-ADM-003, PER-ADM-004 | UJ-INV-005 | SCR-A-011 | FR-INV-009 to FR-INV-012, FR-INV-024, FR-ORD-011, FR-RET-004 | AC-INV-009, AC-INV-010, AC-ORD-009 |
| UC-FUL-001 | PER-ADM-004 | UJ-FUL-001 | SCR-A-012, SCR-A-013, SCR-A-014 | FR-DLV-002, FR-DLV-012, FR-ORD-004, FR-ORD-012, FR-PUP-003 | AC-DLV-009, AC-ORD-005, AC-ORD-010 |
| UC-FUL-002 | PER-ADM-004, PER-CND-002 | UJ-FUL-002 | SCR-A-014, SCR-A-015 | FR-DLV-003, FR-DLV-004 | AC-DLV-001 |
| UC-FUL-003 (critical) | PER-ADM-004, PER-CND-002 | UJ-FUL-002 | SCR-A-014 | FR-DLV-005, FR-DLV-006, FR-INV-017, FR-INV-021, FR-NOT-004 | AC-DLV-002, AC-DLV-003, AC-DLV-008 |
| UC-FUL-004 | PER-ADM-004, PER-CND-002 | UJ-FUL-002 | SCR-A-014 | FR-DLV-007, FR-DLV-011, FR-NOT-004, FR-ORD-008 | AC-DLV-004 |
| UC-FUL-005 (critical) | PER-ADM-003, PER-ADM-004 | UJ-FUL-003 | SCR-A-014 | FR-DLV-008 to FR-DLV-010, FR-ORD-011, FR-RET-004, FR-RET-005 | AC-DLV-005 to AC-DLV-007 |
| UC-FUL-006 | PER-ADM-004, PER-CND-001 | UJ-FUL-004 | SCR-A-016 | FR-NOT-005, FR-PUP-001, FR-PUP-003 to FR-PUP-005 | AC-PUP-001, AC-PUP-008 |
| UC-FUL-007 (critical) | PER-ADM-004, PER-CND-001 | UJ-FUL-005 | SCR-A-016 | FR-INV-017, FR-INV-021, FR-PUP-006 to FR-PUP-008 | AC-PUP-002 to AC-PUP-004, AC-PUP-007 |
| UC-FUL-008 | PER-ADM-004, PER-ADM-006 | UJ-FUL-006 | SCR-A-016 | FR-ADM-003, FR-INV-022, FR-PUP-009 to FR-PUP-012 | AC-PUP-005, AC-PUP-006 |
| UC-CAN-001 (critical) | PER-ADM-004 | UJ-CAN-001 | SCR-A-013, SCR-A-017 | FR-INV-018, FR-NOT-003, FR-RET-004 to FR-RET-006 | AC-CAN-001, AC-CAN-004 to AC-CAN-006, AC-INV-012, AC-NOT-005 |
| UC-RET-001 | PER-ADM-003, PER-ADM-004, PER-ADM-006 | UJ-RET-001 | SCR-A-018 | FR-RET-008, FR-RET-011, FR-RET-012 | AC-RET-001, AC-RET-004, AC-RET-005 |
| UC-RET-002 (critical) | PER-ADM-003, PER-ADM-004, PER-ADM-006 | UJ-RET-001 | SCR-A-019 | FR-DLV-010, FR-INV-014, FR-RET-009, FR-RET-010 | AC-RET-002, AC-RET-003 |
| UC-SPT-002 | PER-ADM-006 | UJ-SPT-002 | SCR-A-012, SCR-A-013, SCR-A-021, SCR-A-022 | FR-ORD-010, FR-SPT-003, FR-STA-009 | AC-ORD-008, AC-PER-003, AC-PRV-001, AC-SPT-002 |
| UC-ADM-001 | PER-ADM-001, PER-ADM-003, PER-ADM-004 | UJ-RPT-001 | SCR-A-002, SCR-A-024 | FR-ADM-002, FR-ADM-006 to FR-ADM-008, FR-ADM-010, FR-INV-006 | AC-INV-015, AC-RPT-001 to AC-RPT-005 |
| UC-ADM-002 | PER-ADM-001, PER-ADM-003, PER-ADM-004 | UJ-RPT-001 | SCR-A-027 | FR-ADM-009, FR-STA-010, FR-STA-012 | AC-AUD-001, AC-AUD-002, AC-AUD-004 |
| UC-ADM-003 | PER-ADM-002 | UJ-CFG-001 | SCR-A-023, SCR-A-028 | FR-ADM-003, FR-ADM-005, FR-DLV-001, FR-DLV-014, FR-NOT-013, FR-SPT-002 | AC-CFG-001, AC-CFG-002 |
| UC-MIG-001 (critical) | PER-ADM-001, PER-ADM-002, PER-ADM-003 | UJ-INV-001 | SCR-A-029 | FR-MIG-001 to FR-MIG-008 | AC-LCH-005, AC-MIG-001 to AC-MIG-006 |
| UC-PAY-001 (deferred boundary) | — | — | SCR-S-024 | see UC-001 Section 6 | AC-INV-017, AC-INV-018, AC-PAY-001, AC-PAY-004, AC-PAY-007 |
| UC-PAY-002 (deferred boundary) | — | — | SCR-A-030 | see UC-001 Section 6 | AC-INV-016, AC-PAY-006, AC-PAY-012 |
| UC-PAY-003 (deferred boundary) | — | — | SCR-A-031 | see UC-001 Section 6 | AC-PAY-002, AC-PAY-003, AC-PAY-009 |
| UC-PAY-004 (deferred boundary) | — | — | SCR-A-033 | see UC-001 Section 6 | AC-LOC-007, AC-PAY-005, AC-PAY-008 |
| UC-PAY-005 (deferred boundary) | — | — | SCR-A-032 | see UC-001 Section 6 | AC-PAY-010, AC-PAY-011 |

### 7.2 Coverage Summary

| Item | Result |
|---|---|
| Use cases with at least one screen and one journey | All 46 Release 1 use cases |
| Deferred payment boundaries | 5 (UC-PAY-001 to UC-PAY-005), mapped to deferred screens SCR-S-024 and SCR-A-030 to SCR-A-033 |
| Screens ready for visual design | 26 |
| Screens ready with business content placeholders | 5 |
| Conditional screens | 21 |
| Deferred screens | 5 |
| Later-release screens | 3 |

**Fully specified screens** are all P0 and P1 screens of PD-004 Sections 6 to 15 with a full field table. **Conditional screens** have a complete layout; the named decision changes part of their behaviour. **Deferred and later-release screens** have outlines only.

### 7.3 Capabilities Without a Direct UI Requirement

26 Release 1 functional requirements are not cited by any screen. Most are system rules whose effect appears on other screens (for example reservation, release, and deduction rules appear as state changes and refusals). No screen was created only to cover them.

| Kind | Functional requirements | Design treatment |
|---|---|---|
| System behaviour shown through other screens | FR-INV-015 to FR-INV-023, FR-MIG-008, FR-NOT-002, FR-NOT-006, FR-NOT-011, FR-ORD-005, FR-PAY-001, FR-PAY-003 to FR-PAY-006, FR-PAY-009, FR-PAY-010, FR-PAY-014, FR-PAY-023, FR-PAY-026 to FR-PAY-028 (26) | No screen of its own. Its outcome appears as a state, message, or refusal on the screens that trigger it (Section 3 of PD-004 and the screen specifications). |

---

## 8. Design Readiness Assessment

Product design readiness is not implementation readiness. Implementation also needs the technical system design of Task 12 and, for conditional screens, the named business decisions.

| Category | Screens or items | Note |
|---|---|---|
| Ready for visual design | SCR-S-003, SCR-S-006, SCR-S-009, SCR-S-010, SCR-S-013 to SCR-S-016, SCR-S-018, SCR-S-020, SCR-S-023; SCR-A-002, SCR-A-003, SCR-A-005 to SCR-A-008, SCR-A-012, SCR-A-013, SCR-A-017, SCR-A-019, SCR-A-021, SCR-A-022, SCR-A-024, SCR-A-025, SCR-A-027 | Behaviour and content defined |
| Ready with business content placeholders | SCR-S-001, SCR-S-002, SCR-S-021, SCR-S-022; SCR-A-028 | Business name, categories, contact channels, policies, locations, hours (UBD-37, UBD-31, UBD-26, UBD-29, UBD-32, UBD-33) |
| Ready for implementation after technical design | All ready screens above, once Task 12 defines architecture, routing, authorization, and data contracts | Task 12 |
| Reusable components ready for implementation design | CMP-01 to CMP-42, with tokens of PD-005 | Brand values to be confirmed (UBD-37) |
| Requiring business clarification | SCR-S-004 (UBD-63; sales hold BA-A05), SCR-S-005 (UBD-58), SCR-S-007 (UBD-13, UBD-14, UBD-32, UBD-33, UBD-63), SCR-S-008 (UBD-14, UBD-29), SCR-S-011, SCR-S-012, SCR-S-017, SCR-A-001 (UBD-25), SCR-S-019, SCR-A-018 (UBD-20, UBD-27), SCR-A-004 (UBD-41, UBD-06), SCR-A-009 (UBD-61), SCR-A-010 (UBD-45), SCR-A-011 (BA-A05), SCR-A-014, SCR-A-015 (UBD-12, UBD-19), SCR-A-016 (UBD-47, BA-A04, BA-A06), SCR-A-020, SCR-A-026 (UBD-27, UBD-43, BA-A01, BA-A02), SCR-A-023 (UBD-25), SCR-A-029 (UBD-03, UBD-05, UBD-61) | Layout complete; behaviour waits for the decision |
| Requiring financial decisions | SCR-S-004 and SCR-S-008 (currency and payment parts), SCR-S-024, SCR-A-030 to SCR-A-033 | SEL-42: UBD-07 to UBD-11, UBD-21 to UBD-23, UBD-57, UBD-59 |
| Accessibility validation | All screens | Automated checks per build; manual keyboard and screen reader testing in Khmer and English; contrast of final brand colours; 320 px and 200 percent text checks (NFR-ACC-013) |
| Localization review | All storefront screens; PD-005 Section 7.2 labels; Khmer specimens | Linguistic review of Khmer strings, status vocabulary, address fields, numerals |
| Technical dependencies | Search approach for Khmer and English (TGT-02); session and verification mechanisms (TGT-15 to TGT-19); single submission identity for placement; image delivery (NFR-PER-004); font delivery (NFR-LOC-002); route and language prefix strategy | Task 12 |

---

## 9. Documentation Maintenance Findings

The Task 11 brief asked for the reported editorial inconsistencies to be verified. No requirements document was changed.

| No. | Location | Finding | Verified | Suggested correction, for authorization |
|---|---|---|---|---|
| M1 | FR-001 Section 2, "Grouped, not expanded" | States "314 functional SRS requirements are served by 219 functional requirements". Version 1.1 has 220 | Confirmed | Change 219 to 220 |
| M2 | FR-001 Section 2, scope paragraph; FR-001 Section 11 introduction | Say use cases and acceptance criteria belong to Task 11. They were produced in Task 10 | Confirmed | Change "Task 11" to "Task 10" in both places |
| M3 | NFR-001 Section 2, scope paragraph | Says use cases and acceptance criteria are "Tasks 10–11" | Confirmed | Change to "Task 10" |
| M4 | NFR-001 Section 12 | Says findings are "preserved for Task 12 (Requirements Consolidation)". Consolidation was Task 10; Task 12 is now technical system design | Confirmed | Change to "Task 10 (Requirements Consolidation)" |
| — | FR-001 Section 13 validation table and Version 1.0 revision row (219) | Describe Version 1.0, and say so | Not an error | None |
| — | SRS-001 Section 30.1 (219 before Version 1.1; 220 after) | Explicit and correct | Not an error | None |

Remaining inconsistencies within the product design set itself: none found by the checks in Section 10. Open design points are listed in PD-004 Section 17.

---

## 10. Validation Performed

Automated checks were run by a script over the six documents and the ten source documents. Results:

| Check | Result |
|---|---|
| Unique journeys | Pass: 38 defined, duplicates: none |
| journeys match inventory | Pass: missing none, unlisted none |
| Unique screens | Pass: 60 defined, duplicates: none |
| screens match inventory | Pass: missing none, unlisted none |
| Unique components | Pass: 42 defined, duplicates: none |
| Identifier references | Pass: BR 14 cited, 0 undefined; RULE 1 cited, 0 undefined; UBD 45 cited, 0 undefined; SEL 7 cited, 0 undefined; STK 8 cited, 0 undefined; SM 8 cited, 0 undefined; DT 0 cited, 0 undefined; BAC 0 cited, 0 undefined; OBJ 8 cited, 0 undefined; PER 11 cited, 0 undefined; SRS 0 cited, 0 undefined; FR 284 cited, 0 undefined; NFR 86 cited, 0 undefined; UC 51 cited, 0 undefined; AC 154 cited, 0 undefined; TGT 12 cited, 0 undefined; OP 0 cited, 0 undefined; PG 21 cited, 0 undefined; BA-A 5 cited, 0 undefined; WP 0 cited, 0 undefined; SOD 0 cited, 0 undefined; UJ 38 cited, 0 undefined; SCR 60 cited, 0 undefined; CMP 42 cited, 0 undefined |
| Use case coverage | Pass: 46 use cases; without a screen: none; without a journey: none |
| Release consistency | Pass: Release 1 screens cite only Release 1 functional requirements; later-release screens (SCR-S-025, SCR-S-026, SCR-A-034) cite only Release 2 requirements (FR-CAT-012, FR-CAT-013, FR-SUP-006); no Release 1 journey uses a later-release screen |
| Statement: Khmer default | Pass: 2 occurrence(s) |
| Statement: English storefront | Pass: 1 occurrence(s) |
| Statement: English dashboard | Pass: 2 occurrence(s) |
| Statement: Mobile-first | Pass: 2 occurrence(s) |
| Statement: Guest access verified | Pass: 2 occurrence(s) |
| Statement: Quantities distinguished | Pass: 1 occurrence(s) |
| Statement: Independent approval | Pass: 3 occurrence(s) |
| Statement: No pickup deadline | Pass: 2 occurrence(s) |
| Statement: Financial deferred | Pass: 1 occurrence(s) |
| Statement: Hidden navigation not security | Pass: 1 occurrence(s) |
| No provider, channel, price, or marketing claims | Pass: 22 patterns; hits: none |
| No claims of approval, testing, or compliance | Pass: hits: none |
| No application code | Pass: hits: none |
| Markdown structure | Pass: tables: PD-001 13, PD-002 66, PD-003 11, PD-004 62, PD-005 64, PD-006 44; sections numbered; internal links resolve; no trailing whitespace |
| Mermaid syntax (structural lint) | Pass: 10 diagrams: PD-002 6, PD-003 4; rendering not checked |

**Checked by reading**, against the brief's final validation list: all ten source documents were reviewed; Khmer is the default storefront language and English is available on every page; the dashboard is in English and ready for localization; the storefront is mobile-first and responsive behaviour is specified for five size classes; WCAG 2.2 AA is preserved as the target without any claim of conformance; guest order access shows nothing before verification; inventory quantities are always shown together and Available is derived; sensitive operations keep requester, approver, and executor apart; pickup has no automatic deadline; financial screens are deferred; no business identity, category, price, policy, address, or contact detail was invented; no application code was written.

**Limitations.** Mermaid diagrams were checked by a structural lint only; they were not rendered, because no renderer is installed and installing one was not permitted. Contrast ratios were calculated for token pairs, not measured in an implementation. No usability, accessibility, or linguistic testing has taken place. Khmer strings were not reviewed by a native linguist.

---

## 11. Approval and Revision History

| Role | Name | Decision | Date |
|---|---|---|---|
| Product design reviewer | — | Pending | — |
| Business Owner | — | Pending | — |

| Version | Date | Author | Change |
|---|---|---|---|
| 1.0 | 2026-12-06 | Product Design | Initial version for Task 11 |
