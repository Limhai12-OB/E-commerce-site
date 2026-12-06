# UI Design System

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | PD-005 |
| Title | UI Design System |
| Version | 1.0 |
| Status | Draft — Pending Product Design Review |
| Phase | Product Design — Task 11, Combined Product and UX/UI Design |
| Date | 2026-12-06 |
| Repository baseline | Commit `9b0625a799a0a2a64e2fcb0d2dc8437f3bb0b39d`; sources and counts in [PD-001 Section 1.1](PRODUCT_VISION.md#11-source-baseline) |
| Related documents | PD-004 UX Specification; PD-006 Prototype Specification |

Every value in this document is a proposed design decision. Brand colours and typography remain proposals until the business identity is confirmed (UBD-37). 104 design tokens and 42 components are defined.

---

## 2. Design Direction

| Quality | Meaning in practice |
|---|---|
| Clean | White surfaces on a light grey page; one accent colour; generous but consistent spacing |
| Modern | Current type and layout conventions without novelty effects |
| Professional | Calm colours, precise alignment, clear hierarchy; data shown plainly |
| Trustworthy | Honest states, no fake urgency, no decorative badges, no invented content |
| Accessible | Contrast, focus, sizes, and semantics are part of each component, not an afterthought |
| Product-focused | Product images and names carry the storefront; the interface recedes |
| Consistent | One token set and one component set for both applications |
| Restrained | No gradients, glass effects, parallax, oversized cards, decorative charts, or ornamental animation |

**Theme.** A light theme is the Release 1 baseline. Dark mode is not a Release 1 feature. Tokens are semantic so that a dark theme can be added later by changing values, not components.

**Brand expression.** Until the business supplies its name, logo, and colours, the design uses a neutral wordmark placeholder "[Business name]" and the proposed palette below. Replacing `color.brand.*` and the wordmark is all that should be needed to apply the real identity; contrast must then be checked again.

---

## 3. Typography

### 3.1 Font Families

| Token | Value | Use |
|---|---|---|
| `font.family.latin` | "Inter", system-ui, -apple-system, "Segoe UI", Roboto, sans-serif | English interface and content |
| `font.family.khmer` | "Noto Sans Khmer", "Inter", "Khmer UI", "Khmer Sangam MN", sans-serif | Khmer interface and content; Inter after it supplies Latin letters and digits inside Khmer text |
| `font.family.mono` | ui-monospace, "SF Mono", Menlo, Consolas, monospace | SKU codes and technical references in the dashboard only |

**Evaluation.**

- **Inter** is a widely used open-source interface typeface with tabular figures, good legibility at small sizes, and a large weight range. It covers English fully.
- **Noto Sans Khmer** is an open-source Khmer typeface designed to harmonize with Latin sans-serifs, with variable weights. It handles Khmer subscript consonants (coeng), vowel signs above and below the base, and stacked clusters.
- **Delivery.** Both fonts are delivered with the application rather than relying on device fonts, as NFR-LOC-002 requires. Both are published under the SIL Open Font License; confirming the licences is part of the Task 12 dependency review.
- **Fallbacks.** "Khmer UI" (Windows) and "Khmer Sangam MN" (Apple) are fallbacks only, if loading fails.

### 3.2 Type Scale

Khmer and English use separate metrics. Khmer needs a larger line height for marks above and below the base line, and a slightly larger size at small steps to stay legible. Sizes are in CSS pixels; line heights are absolute.

| Token | Role | English size / line height / weight | Khmer size / line height / weight |
|---|---|---|---|
| `font.display` | Storefront hero heading, used sparingly | 32 / 40 / 700 | 30 / 50 / 700 |
| `font.heading.page` | Page heading (`h1`) | 28 / 36 / 700 | 26 / 44 / 700 |
| `font.heading.section` | Section heading (`h2`) | 22 / 30 / 600 | 21 / 36 / 600 |
| `font.heading.subsection` | Subsection heading (`h3`) | 18 / 26 / 600 | 18 / 30 / 600 |
| `font.body` | Body text and inputs | 16 / 24 / 400 | 16 / 28 / 400 |
| `font.body-strong` | Emphasized body | 16 / 24 / 600 | 16 / 28 / 600 |
| `font.small` | Secondary text, helper text | 14 / 20 / 400 | 14 / 24 / 400 |
| `font.label` | Form labels, filter labels | 14 / 20 / 500 | 15 / 24 / 500 |
| `font.caption` | Captions, timestamps, image credits | 12 / 16 / 400 | 14 / 22 / 400 |
| `font.table` | Dashboard table cells | 14 / 20 / 400 | 14 / 24 / 400 |
| `font.button` | Button text | 16 / 24 / 600 (small buttons 14 / 20) | 16 / 26 / 600 (small buttons 15 / 24) |
| `font.price` | Product prices | 20 / 28 / 700, tabular figures | Same digits and font as English |
| `font.numeric` | Quantities, counts, totals in tables | Inherits size; tabular figures | Inherits size; tabular figures |
| `font.code` | Order references, pickup codes | 20 / 28 / 600, tabular figures, letter spacing 0.08 em | Uses the Latin font; codes are never in Khmer script |

### 3.3 Khmer Rules

1. Minimum Khmer interface text size 14 px; body text 16 px.
2. Never apply letter spacing, all-caps, small caps, or synthetic italic or oblique to Khmer. Emphasis uses weight only.
3. Line height for Khmer is at least 1.6 times the size for body text and 1.65 for headings, so stacked marks do not collide across lines.
4. Containers never clip vertically. Fixed heights on text containers are not allowed; use minimum heights.
5. Khmer has no spaces between words. Wrapping depends on browser support for Khmer line breaking, which differs between engines. Content editors may insert zero-width spaces at word boundaries in long product names. Rendering is verified on each supported browser (NFR-CMP-001).
6. Mixed Khmer and Latin text, such as a product model name inside a Khmer sentence, keeps the Khmer line height for the whole line.
7. The language attribute is set on every element whose language differs from the page (NFR-ACC-007) so that the correct font and screen reader voice are used.

**Illustrative typography test strings, for font rendering only, marked for linguistic review:** ខ្មែរ (the language name), ស្ត្រី, ក្រុមហ៊ុន, ព្រះរាជាណាចក្រកម្ពុជា. These exercise subscript consonants and stacked vowels. They are not interface labels.

### 3.4 English Rules

1. Sentence case for all labels, buttons, and headings. No all-caps labels, so that Khmer and English styling stays the same.
2. Prices and quantities use tabular figures so columns align.

### 3.5 Numeric Presentation

| Content | Presentation |
|---|---|
| USD price | `USD` code or a currency symbol, as approved with currency presentation (FR-LOC-007); design files use "USD [amount]" with two decimals as a placeholder |
| KHR amount | Reserved secondary line, hidden until the currency decisions are made (UBD-54, UBD-09) |
| Quantities | Whole numbers, tabular figures; negative changes shown with a true minus sign (−) and the word "decrease" available to screen readers |
| Order references and pickup codes | `font.code`, Western digits, grouped for reading if the format allows |
| Dates and times | Cambodia's time zone; format follows the selected language (NFR-LOC-007) |

---

## 4. Color System

### 4.1 Color Tokens

| Token | Value | Use |
|---|---|---|
| `color.brand.primary` | `#0B5E7E` | Primary buttons, links, selected states, active navigation (proposed; replaced by confirmed brand colour) |
| `color.brand.primary-hover` | `#084A63` | Hover and pressed state of primary elements |
| `color.brand.primary-subtle` | `#E6F2F6` | Selected row and option backgrounds, active navigation background |
| `color.brand.secondary` | `#2F3B48` | Secondary emphasis: dashboard sidebar, dark headers, secondary buttons' text |
| `color.background.default` | `#F6F7F9` | Page background |
| `color.surface.default` | `#FFFFFF` | Cards, panels, tables, inputs |
| `color.surface.elevated` | `#FFFFFF` | Dialogs, menus, drawers, with `shadow.lg` or `shadow.md` |
| `color.surface.sunken` | `#EEF1F4` | Table headers, code fields, read-only fields |
| `color.text.primary` | `#18212B` | Body text and headings |
| `color.text.secondary` | `#46525F` | Secondary text, labels in dense areas |
| `color.text.muted` | `#5F6B78` | Helper text, timestamps, placeholders |
| `color.text.on-brand` | `#FFFFFF` | Text on primary and error buttons |
| `color.text.disabled` | `#8C96A0` | Text of disabled controls |
| `color.text.link` | `#0B5E7E` | Links, always underlined in running text |
| `color.border.default` | `#D3D9DF` | Dividers and decorative borders between surfaces |
| `color.border.strong` | `#7A8691` | Input, checkbox, and radio boundaries; table outer border where needed |
| `color.focus.ring` | `#1A73C7` | Focus indicator for all interactive elements |
| `color.status.success` | `#1B7340` | Success text and icons |
| `color.status.success-subtle` | `#E8F5EC` | Success badge and alert backgrounds |
| `color.status.warning` | `#8A5300` | Warning text and icons; needs attention |
| `color.status.warning-subtle` | `#FDF3E1` | Warning badge and alert backgrounds |
| `color.status.error` | `#B3261E` | Error text, icons, destructive buttons |
| `color.status.error-subtle` | `#FCEBEA` | Error badge and alert backgrounds |
| `color.status.info` | `#1B5EA8` | Information text and icons; in progress |
| `color.status.info-subtle` | `#E8F0FA` | Information badge and alert backgrounds |
| `color.status.neutral` | `#46525F` | Neutral and closed states |
| `color.status.neutral-subtle` | `#EEF1F4` | Neutral badge backgrounds |
| `color.disabled.surface` | `#EEF1F4` | Background of disabled controls |
| `color.overlay.scrim` | `#18212B` | Behind dialogs and drawers, at 48 percent opacity |

Text never uses `color.border.*` values. Status colours are always paired with text and an icon (Section 7).

### 4.2 Contrast Verification

Ratios were calculated with the WCAG relative luminance formula for the pairs used by components. This verifies the proposed values only. It is not a compliance test of an implementation.

| Foreground | Background | Ratio | WCAG 2.2 AA requirement | Result |
|---|---|---|---|---|
| `color.text.primary` #18212B | `color.surface.default` #FFFFFF | 16.26:1 | 4.5:1 (normal text) | Meets |
| `color.text.primary` #18212B | `color.background.default` #F6F7F9 | 15.17:1 | 4.5:1 (normal text) | Meets |
| `color.text.secondary` #46525F | `color.surface.default` #FFFFFF | 7.98:1 | 4.5:1 (normal text) | Meets |
| `color.text.muted` #5F6B78 | `color.surface.default` #FFFFFF | 5.44:1 | 4.5:1 (normal text) | Meets |
| `color.text.muted` #5F6B78 | `color.background.default` #F6F7F9 | 5.07:1 | 4.5:1 (normal text) | Meets |
| `color.text.on-brand` #FFFFFF | `color.brand.primary` #0B5E7E | 7.20:1 | 4.5:1 (normal text) | Meets |
| `color.text.on-brand` #FFFFFF | `color.brand.primary-hover` #084A63 | 9.68:1 | 4.5:1 (normal text) | Meets |
| `color.brand.primary` #0B5E7E | `color.surface.default` #FFFFFF | 7.20:1 | 4.5:1 (normal text) | Meets |
| `color.brand.primary` #0B5E7E | `color.brand.primary-subtle` #E6F2F6 | 6.31:1 | 4.5:1 (normal text) | Meets |
| `color.status.success` #1B7340 | `color.status.success-subtle` #E8F5EC | 5.23:1 | 4.5:1 (normal text) | Meets |
| `color.status.warning` #8A5300 | `color.status.warning-subtle` #FDF3E1 | 5.75:1 | 4.5:1 (normal text) | Meets |
| `color.status.error` #B3261E | `color.status.error-subtle` #FCEBEA | 5.67:1 | 4.5:1 (normal text) | Meets |
| `color.status.info` #1B5EA8 | `color.status.info-subtle` #E8F0FA | 5.69:1 | 4.5:1 (normal text) | Meets |
| `color.status.neutral` #46525F | `color.status.neutral-subtle` #EEF1F4 | 7.04:1 | 4.5:1 (normal text) | Meets |
| `color.text.on-brand` #FFFFFF | `color.status.error` #B3261E | 6.54:1 | 4.5:1 (normal text) | Meets |
| `color.border.strong` #7A8691 | `color.surface.default` #FFFFFF | 3.72:1 | 3:1 (non-text: control boundary or focus indicator) | Meets |
| `color.focus.ring` #1A73C7 | `color.surface.default` #FFFFFF | 4.86:1 | 3:1 (non-text: control boundary or focus indicator) | Meets |
| `color.focus.ring` #1A73C7 | `color.background.default` #F6F7F9 | 4.53:1 | 3:1 (non-text: control boundary or focus indicator) | Meets |
| `color.text.disabled` #8C96A0 | `color.surface.default` #FFFFFF | 3.01:1 | None for inactive components | Exempt (disabled control); paired with a non-colour cue |

Placeholder text uses `color.text.muted` and meets 4.5:1. The focus ring is drawn with a 2 px offset on the page or surface colour, so it is measured against those colours, not against the control.

---

## 5. Spacing and Layout

### 5.1 Spacing Scale

A 4 px base. Components use only these values.

| Token | Value | Typical use |
|---|---|---|
| `space.0` | 0 | Reset |
| `space.1` | 4 px | Icon to text in badges |
| `space.2` | 8 px | Icon to label; tight groups |
| `space.3` | 12 px | Inside compact controls; table cell vertical padding |
| `space.4` | 16 px | Default gap; card padding on phones; page margin on phones |
| `space.5` | 20 px | Between form fields in dense dashboard forms |
| `space.6` | 24 px | Between form fields in the storefront; card padding on larger screens |
| `space.8` | 32 px | Between sections within a page |
| `space.10` | 40 px | Page margin on desktop |
| `space.12` | 48 px | Between major page sections |
| `space.16` | 64 px | Storefront section separation on desktop |

### 5.2 Breakpoints

| Token | Minimum width | Class |
|---|---|---|
| `breakpoint.xs` | 0 (designed from 320 px) | Small mobile, 320 to 374 px |
| `breakpoint.sm` | 375 px | Standard mobile, 375 to 599 px |
| `breakpoint.md` | 600 px | Tablet, 600 to 1023 px |
| `breakpoint.lg` | 1024 px | Desktop, 1024 to 1439 px |
| `breakpoint.xl` | 1440 px | Wide desktop |

### 5.3 Grid and Containers

| Token | Value | Use |
|---|---|---|
| `layout.grid.columns-mobile` | 4 columns, 16 px gutter, 16 px margin | Below 600 px |
| `layout.grid.columns-tablet` | 8 columns, 24 px gutter, 24 px margin | 600 to 1023 px |
| `layout.grid.columns-desktop` | 12 columns, 24 px gutter, 32 px margin; 40 px from 1440 px | 1024 px and wider |
| `layout.container.storefront` | 1280 px maximum content width | Storefront pages |
| `layout.container.reading` | 720 px maximum | Policies, long text, checkout forms |
| `layout.container.admin` | Fluid; 1600 px maximum | Dashboard pages |
| `layout.container.admin-form` | 840 px maximum | Dashboard forms and editors without side panels |

### 5.4 Component Sizes

| Token | Value | Use |
|---|---|---|
| `size.header.storefront-mobile` | 56 px | Storefront header below 1024 px |
| `size.header.storefront-desktop` | 72 px | Storefront header from 1024 px |
| `size.header.admin` | 56 px | Dashboard top bar |
| `size.sidebar.expanded` | 248 px | Dashboard sidebar |
| `size.sidebar.collapsed` | 64 px | Dashboard sidebar, icons only |
| `size.control.lg` | 48 px | Storefront primary buttons and the sticky purchase bar |
| `size.control.md` | 44 px | Storefront inputs and buttons; dashboard primary actions on touch devices |
| `size.control.sm` | 36 px | Dashboard buttons and inputs on desktop |
| `size.control.xs` | 32 px | Dashboard icon buttons in tables, with spacing so each target is at least 24 by 24 px apart |
| `size.touch.min` | 44 by 44 px | Minimum target for storefront controls (proposal, stricter than WCAG 2.2 AA) |
| `size.icon.sm` | 16 px | Inline icons, badges |
| `size.icon.md` | 20 px | Buttons, inputs |
| `size.icon.lg` | 24 px | Navigation, empty states |
| `size.table.row` | 44 px | Default dashboard row height |
| `size.table.row-compact` | 36 px | Compact density, desktop only |

### 5.5 Form and Table Spacing

| Context | Rule |
|---|---|
| Storefront forms | One column; `space.6` between fields; label to field `space.2`; helper and error text under the field with `space.1` |
| Dashboard forms | Up to two columns from 1024 px; `space.5` between fields; related fields grouped in sections with headings |
| Tables | Cell padding `space.3` vertical, `space.4` horizontal; numbers right-aligned; text left-aligned; states as badges |

---

## 6. Shape and Elevation

| Token | Value | Use |
|---|---|---|
| `radius.none` | 0 | Tables, full-width bars |
| `radius.sm` | 4 px | Badges, checkboxes, small chips |
| `radius.md` | 8 px | Buttons, inputs, cards, alerts |
| `radius.lg` | 12 px | Dialogs, drawers' inner edge, product images on cards |
| `radius.full` | 9999 px | Pills, counters, avatars |
| `border.width.default` | 1 px | Inputs, cards, dividers |
| `border.width.strong` | 2 px | Selected radio cards, active tabs |
| `focus.ring.width` | 2 px | Focus outline, solid |
| `focus.ring.offset` | 2 px | Gap between control and outline |
| `shadow.none` | none | Flat surfaces in content |
| `shadow.sm` | 0 1 px 2 px, text colour at 8 percent | Cards that can be clicked, sticky headers |
| `shadow.md` | 0 4 px 12 px, text colour at 12 percent | Menus, popovers, the sticky purchase bar |
| `shadow.lg` | 0 12 px 32 px, text colour at 18 percent | Dialogs and drawers |
| `motion.duration.fast` | 120 ms | Hover, press, small state changes |
| `motion.duration.base` | 200 ms | Drawers, dialogs, toasts |
| `motion.easing.standard` | cubic-bezier(0.2, 0, 0, 1) | All transitions |
| `z.header` | 100 | Sticky headers and bars |
| `z.drawer` | 200 | Drawers |
| `z.dialog` | 300 | Dialogs |
| `z.toast` | 400 | Toasts |

**Surface hierarchy.** Page background (`color.background.default`) → content surface (`color.surface.default`, border, no shadow) → interactive card (`shadow.sm` on hover only) → overlay (`color.surface.elevated` with `shadow.lg` on `color.overlay.scrim`). Elevation is used only when something sits above other content.

**Overlays.** Dialogs and drawers trap focus, close with Escape and a visible Close button, and return focus to the control that opened them. Clicking the scrim closes non-destructive overlays only; confirmation dialogs require an explicit choice.

**Motion.** Motion only shows a change of place or state. With reduced motion preferred, durations become 0 and nothing slides.

---

## 7. Status Design

### 7.1 Principles

1. **One lifecycle, one status.** Order, payment, reservation, fulfillment, return, and approval states are shown separately, never combined into one label (FR-ORD-006).
2. **Text first.** Every status is a word, with an icon and a tone colour. Colour alone never carries meaning (NFR-ACC-008).
3. **Same word, same meaning.** A status word means the same thing everywhere it appears, in both applications.
4. **Staff see exact states; customers see plain language.** The dashboard uses the state names of BA-005 Section 32. The storefront uses the plain labels below, which hide internal steps a customer cannot act on.
5. **Labels are proposals.** English customer labels and all Khmer labels need business and linguistic review (UC-001 Section 9, point 5).

| Tone | Meaning | Icon (description) | Tokens |
|---|---|---|---|
| Neutral | Waiting; nothing wrong; or closed without success | Circle or clock | `color.status.neutral`, `color.status.neutral-subtle` |
| Info | In progress | Arrow or truck | `color.status.info`, `color.status.info-subtle` |
| Success | Completed as intended | Check | `color.status.success`, `color.status.success-subtle` |
| Warning | Needs a person's attention or action | Triangle | `color.status.warning`, `color.status.warning-subtle` |
| Error | Failed or blocked | Cross in circle | `color.status.error`, `color.status.error-subtle` |

### 7.2 Customer-Facing Labels (Storefront)

| Lifecycle | State (BA-005) | Customer label, English (proposed) | Explanation shown with it | Tone |
|---|---|---|---|---|
| Product availability | Available online stock above the low-stock level, or no level set | In stock | — | Success |
| Product availability | At or below a level the business set (FR-INV-006) | Low stock | Only if the business sets levels | Warning |
| Product availability | No available online stock | Out of stock | Still visible; cannot be bought | Neutral |
| Product availability | Withdrawn, or SKU on sales hold if approved | Unavailable | Cannot be bought | Neutral |
| Order (SM-02) | Placed | Awaiting payment | Online payment only; deferred | Neutral |
| Order | Confirmed | Confirmed | We have accepted your order | Info |
| Order | In fulfillment | In progress | See delivery or pickup status | Info |
| Order | Completed | Completed | — | Success |
| Order | Cancelled | Cancelled | Reason shown where given | Neutral |
| Order | Expired | Expired | Not paid in time; deferred with online payment | Neutral |
| Payment (SM-03) | Awaiting payment | Not paid yet, or Pay on delivery, or Pay at pickup | According to the method, once approved | Neutral |
| Payment | Pending verification | Payment being checked | Deferred | Info |
| Payment | Paid | Paid | — | Success |
| Payment | Failed | Payment unsuccessful | Deferred | Error |
| Payment | Not required | No payment due | — | Neutral |
| Payment | Partly refunded, Refunded | Partly refunded, Refunded | Deferred | Neutral |
| Delivery (SM-05) | Awaiting preparation | Being prepared | — | Info |
| Delivery | Prepared, Assigned | Ready to send | Internal assignment not shown | Info |
| Delivery | Out for delivery | On its way | — | Info |
| Delivery | Delivered | Delivered | — | Success |
| Delivery | Failed | Delivery attempt unsuccessful | We will contact you | Warning |
| Delivery | Returned to business | Returned to us | — | Neutral |
| Delivery | Cancelled | Cancelled | — | Neutral |
| Pickup (SM-06) | Awaiting preparation | Being prepared | — | Info |
| Pickup | Ready for pickup, Uncollected | Ready for pickup | Bring your pickup code to [pickup location] | Success |
| Pickup | Collected | Collected | — | Success |
| Pickup | Returned to stock, Cancelled | Cancelled | — | Neutral |
| Cancellation request | Requested; approved; rejected | Cancellation requested; Cancellation approved; Cancellation not approved | Decision reason shown | Neutral; Neutral; Warning |
| Return (SM-07) | Requested | Return requested | — | Neutral |
| Return | Approved | Return approved | Next steps per policy | Info |
| Return | Rejected | Return not approved | Reason shown | Warning |
| Return | Goods received | Items received | — | Info |
| Return | Assessed | Return checked | — | Success |

### 7.3 Staff-Facing States (Dashboard)

Staff badges use the exact state names of BA-005 Section 32 with these tones.

| Lifecycle | States and tones |
|---|---|
| Product (SM-01) | Draft — Neutral; Published — Success; Withdrawn — Warning; Archived — Neutral |
| Order (SM-02) | Placed — Neutral; Confirmed — Info; In fulfillment — Info; Completed — Success; Cancelled — Neutral; Expired — Neutral |
| Payment (SM-03), where applicable | Awaiting payment — Neutral; Pending verification — Info; Paid — Success; Failed — Error; Not required — Neutral; Partly refunded and Refunded — Neutral (deferred) |
| Reservation (SM-04) | Active — Info; Consumed — Success; Released — Neutral |
| Delivery (SM-05) | Awaiting preparation — Neutral; Prepared — Info; Assigned — Info; Out for delivery — Info; Delivered — Success; Failed — Warning; Returned to business — Warning until inspected; Cancelled — Neutral |
| Pickup (SM-06) | Awaiting preparation — Neutral; Ready for pickup — Info; Uncollected — Warning; Collected — Success; Returned to stock — Neutral; Cancelled — Neutral |
| Return (SM-07) | Requested — Warning (needs decision); Approved — Info; Rejected — Neutral; Goods received — Warning (needs inspection); Assessed — Success |
| Refund (SM-08) | All states — deferred; Approved carries the note "No money has moved" |
| Cancellation request | Requested — Warning; Approved — Neutral; Rejected — Neutral |
| Approval request | Pending approval — Warning; Approved, awaiting execution — Info; Rejected — Neutral; Executed — Success; Under oversight arrangement — Warning label added to any of these |
| Inventory flags | Low stock — Warning; Discrepancy open — Warning; Blocked by reservations — Error; On sales hold — Warning (proposed, BA-A05) |
| Order flags | Exception — Error; Cancellation requested — Warning; Return requested — Warning |

Inventory quantities are not statuses. They use CMP-29, which always shows Sellable, Reserved, and Available together.

---

## 8. Component Library

Each component is specified for both applications unless marked. Components are described for design and later implementation; no implementation is included.

### 8.1 Actions and Navigation

#### CMP-01 Button

| Aspect | Specification |
|---|---|
| Purpose | Trigger an action |
| Variants | Primary (one per view region); Secondary (outline); Tertiary (text); Destructive (error colour, for irreversible removal or cancellation) |
| Sizes | Large 48 px (storefront main actions), Medium 44 px (storefront default; dashboard on touch), Small 36 px (dashboard default) |
| States | Default, hover, pressed, focus, disabled, loading (spinner plus progress label, width kept) |
| Accessibility | Native button element; label names the action; loading state announced; disabled buttons with a reason show it as text near the button |
| Interaction | Activates on click, Enter, and Space; cannot submit twice while loading |
| Usage | Verb-first labels ("Place order", "Confirm dispatch"); no "OK" or "Submit" alone |

#### CMP-02 Icon button

| Aspect | Specification |
|---|---|
| Purpose | Compact action where an icon is universally understood (close, menu, search, remove) |
| Sizes | 44 px storefront; 32 to 36 px dashboard with 24 px minimum target spacing |
| Accessibility | Accessible name always present; tooltip on hover and focus in the dashboard |
| Usage | Not for actions that need words to be understood |

#### CMP-03 Link

| Aspect | Specification |
|---|---|
| Variants | Inline (underlined); standalone (underlined on hover and focus); navigation link |
| States | Default, hover, visited (storefront long-form pages only), focus |
| Usage | Navigates; never performs an action. External links say so |

#### CMP-04 Breadcrumbs

| Aspect | Specification |
|---|---|
| Purpose | Show location in the catalog hierarchy |
| Behaviour | Home › Category › Subcategory › Product on desktop; a single back link on phones |
| Accessibility | Navigation landmark labelled "Breadcrumb"; current page marked |

#### CMP-05 Pagination

| Aspect | Specification |
|---|---|
| Variants | Storefront: Previous, page numbers (truncated), Next. Dashboard: same plus page size and total count |
| Accessibility | Navigation landmark; current page marked; targets at least 44 px in the storefront |

#### CMP-06 Tabs

| Aspect | Specification |
|---|---|
| Purpose | Switch between views of the same object or worklist |
| Variants | Standard; with counts (worklists) |
| Accessibility | Tab list pattern with arrow key navigation; counts included in the accessible name |
| Usage | Not for steps of a process (use CMP-09) |

#### CMP-07 Navigation item

| Aspect | Specification |
|---|---|
| Variants | Storefront header item; storefront drawer item (expandable); dashboard sidebar item with icon and optional count; sidebar group heading |
| States | Default, hover, active (brand subtle background, brand text, 3 px indicator), focus, collapsed (icon with tooltip) |
| Accessibility | Current page marked; groups are lists with headings |

#### CMP-08 Language switcher

| Aspect | Specification |
|---|---|
| Purpose | Switch storefront language (FR-LOC-002) |
| Variants | Header toggle showing both names: ខ្មែរ and English; drawer list; footer list |
| Behaviour | Current language marked with text and a check; switching keeps the page and entered values |
| Accessibility | Each name has its own language attribute; the control is labelled "Language"; no flags (NFR-ACC-009) |

#### CMP-09 Step indicator

| Aspect | Specification |
|---|---|
| Purpose | Show checkout progress |
| Behaviour | Three steps: Contact, Delivery or pickup, Review; completed steps are links; current step marked |
| Accessibility | Ordered list; "Step 2 of 3" text for assistive technology |

### 8.2 Inputs

#### CMP-10 Text input

| Aspect | Specification |
|---|---|
| Anatomy | Label (always visible), optional hint, field, error message, optional character count |
| Sizes | 44 px storefront; 36 px dashboard desktop, 44 px on touch |
| States | Default, hover, focus, filled, error (error border, icon, message), disabled, read-only |
| Accessibility | Label and hint associated; error linked with the field; autocomplete attributes where relevant; input types for phone and email |
| Usage | Placeholder only as an example; never as the label |

#### CMP-11 Password input

| Aspect | Specification |
|---|---|
| Behaviour | Show or hide toggle; rules listed before typing with met rules marked by text and icon; paste allowed; password managers supported |
| Accessibility | Toggle announces its state; no cognitive test (NFR-ACC-013) |

#### CMP-12 Textarea

| Aspect | Specification |
|---|---|
| Behaviour | Grows with content up to a limit, then scrolls; character count when a limit exists |
| Usage | Reasons, notes, inquiries, product descriptions |

#### CMP-13 Select

| Aspect | Specification |
|---|---|
| Behaviour | Native select for short lists; searchable combobox for long lists in the dashboard (SKUs, categories) |
| Accessibility | Combobox follows the standard keyboard pattern; results count announced |

#### CMP-14 Search input

| Aspect | Specification |
|---|---|
| Variants | Storefront header search; full-width mobile search; dashboard table search; dashboard global search |
| Behaviour | Submit with Enter or the search button; Clear button; the term stays after submitting |
| Accessibility | Search landmark for the header search; labelled |

#### CMP-15 Checkbox

| Aspect | Specification |
|---|---|
| States | Unchecked, checked, indeterminate (table select-all), disabled, error |
| Sizes | 20 px box with a 44 px target in the storefront, 24 px target in the dashboard |
| Accessibility | Native checkbox with visible label |

#### CMP-16 Radio button and radio card

| Aspect | Specification |
|---|---|
| Variants | Standard radio; radio card (fulfillment method, saved addresses) with title, description, and status line |
| States | Default, hover, selected (2 px brand border and check), focus, unavailable with explanation |
| Accessibility | Native radio group with a legend; the explanation of an unavailable option is readable text |

#### CMP-17 Quantity stepper

| Aspect | Specification |
|---|---|
| Anatomy | Decrease button, number field, increase button |
| Behaviour | Minimum 1 (remove is separate); typed values allowed; the server's answer can lower the value, with a message |
| Accessibility | Buttons named "Decrease quantity of [product]" and "Increase quantity of [product]"; value change announced |

#### CMP-18 Date input

| Aspect | Specification |
|---|---|
| Usage | Dashboard period filters and reports |
| Behaviour | Typed date with format hint plus a calendar picker; ranges with start and end; presets (Today, Last 7 days, This month) |
| Accessibility | Typing always works; the picker is optional |

#### CMP-19 File upload

| Aspect | Specification |
|---|---|
| Usage | Product images; initial import files |
| Behaviour | Drop zone and Choose files button; type and size limits stated before upload (TGT-29 proposed); per-file progress, error, retry, remove; image previews with required text alternatives in both languages |
| Accessibility | Choose files button is the primary path; drop zone is an enhancement |

#### CMP-20 Filter controls

| Aspect | Specification |
|---|---|
| Variants | Storefront filter panel (side column on desktop, full-screen dialog on phones); dashboard filter bar with More filters panel |
| Behaviour | Active filters shown as removable chips; Clear all; result count updates |
| Accessibility | Groups with legends; result count announced politely |

#### CMP-21 Variant selector

| Aspect | Specification |
|---|---|
| Variants | Button group for short value sets; select for long sets |
| States | Selected; available; out of stock (still selectable to show state, marked with text); unavailable |
| Accessibility | Group with the attribute name as legend; each option's availability in its accessible name |

#### CMP-22 Code entry

| Aspect | Specification |
|---|---|
| Usage | Guest verification codes; pickup code verification at the counter |
| Behaviour | Single field (not one box per character), paste allowed, numeric keyboard where codes are numeric, large text; Verify button |
| Accessibility | One-time code autocomplete for verification codes; error announced |

### 8.3 Content and Data Display

#### CMP-23 Product card

| Aspect | Specification |
|---|---|
| Anatomy | Image (fixed aspect ratio, proposed 1:1, cropped by the business's photos), name (up to two lines), price (CMP-27), availability (CMP-28) |
| States | Default, hover (`shadow.sm`), focus (ring around the whole card), out of stock (availability label; image not greyed out so the product stays attractive) |
| Accessibility | The whole card is one link named by the product name; price and availability are text inside it |
| Usage | No badges for sales, popularity, or ratings in Release 1 |

#### CMP-24 Information card

| Aspect | Specification |
|---|---|
| Usage | Grouped facts: order summary, delivery or pickup details, customer details, business information |
| Anatomy | Heading, content, optional action link |

#### CMP-25 Badge

| Aspect | Specification |
|---|---|
| Purpose | Short label for a state or count |
| Variants | Tones of Section 7.1; count badge (pill) |
| Accessibility | Text always present; counts have context in their accessible name ("3 unread notifications") |

#### CMP-26 Status indicator

| Aspect | Specification |
|---|---|
| Purpose | Show a lifecycle state with an icon, label, and optional explanation |
| Variants | Inline (tables, lists); panel (order details state panels, with lifecycle name, state, time of last change, explanation) |
| Accessibility | Lifecycle name included ("Delivery: On its way"); never colour alone |

#### CMP-27 Price

| Aspect | Specification |
|---|---|
| Variants | Product card; product page (large); cart line; totals row |
| Behaviour | USD amount; reserved KHR secondary line hidden until decided; "from" prefix when SKU prices differ; no struck-through prices in Release 1 |
| Accessibility | Currency read as a word, not a symbol, where screen readers mispronounce it |

#### CMP-28 Availability indicator

| Aspect | Specification |
|---|---|
| States | In stock; Low stock (only if levels are set); Out of stock; Unavailable |
| Accessibility | Text and icon; changes after variant selection announced politely |

#### CMP-29 Inventory quantity group

| Aspect | Specification |
|---|---|
| Purpose | Make sellable, reserved, and available stock impossible to confuse |
| Anatomy | Sellable · Reserved (lock icon, "held for orders") · Available (emphasized, "Sellable − Reserved") · Damaged · Returned awaiting inspection |
| Variants | Table columns; SKU header block; effect summary in forms (shows before and after for each quantity) |
| Rules | Available is never shown without Sellable and Reserved in the same view; it is derived, never editable |

#### CMP-30 Count tile

| Aspect | Specification |
|---|---|
| Purpose | Dashboard overview counts that lead to a worklist |
| Anatomy | Label, count, optional sublabel (for example "longest waiting 3 days"), link |
| States | Zero ("Nothing waiting"), non-zero, needs-attention tone, loading, not available |
| Usage | Counts only; no trend arrows or percentages without a defined measure |

#### CMP-31 Image gallery

| Aspect | Specification |
|---|---|
| Behaviour | Main image, thumbnails, swipe on touch, arrow buttons, zoom in a dialog |
| Accessibility | Every image has a text alternative; thumbnails are buttons named "Image 2 of 5" |

#### CMP-32 Data table

| Aspect | Specification |
|---|---|
| Anatomy | Toolbar (search, filters, column visibility, bulk actions when selected), header row (sortable columns), rows, row menu, pagination |
| Variants | Default density 44 px rows; compact 36 px on desktop; card list below 768 px |
| States | Loading (skeleton rows), empty, no results, error, selected rows |
| Accessibility | Real table markup; sortable headers announce sort state; row menus labelled with the row identity; sticky header |
| Usage | Behaviour in PD-004 Section 16 |

#### CMP-33 Order timeline

| Aspect | Specification |
|---|---|
| Purpose | Show the history of an order's state changes |
| Variants | Customer (plain labels, dates); staff (exact states, staff member, reason) |
| Accessibility | Ordered list, oldest to newest or newest first, stated |

#### CMP-34 Approval indicator

| Aspect | Specification |
|---|---|
| Purpose | Show where a sensitive operation stands and who did each step |
| Anatomy | Three steps: Requested by [name], Approved by [name], Executed by [name], each with time; current step marked; oversight arrangement label when used |
| Accessibility | List of steps with states in text |

### 8.4 Feedback and Overlays

#### CMP-35 Alert

| Aspect | Specification |
|---|---|
| Variants | Info, success, warning, error; inline or page-level; with optional action |
| Accessibility | Error and warning alerts that appear after an action use an assertive or polite live region as appropriate; static alerts are plain text with an icon |

#### CMP-36 Toast

| Aspect | Specification |
|---|---|
| Usage | Brief confirmation of a minor action (saved, copied, removed with Undo) |
| Behaviour | Bottom centre on phones, bottom right on desktop; stays at least 6 seconds; pauses on hover and focus; never the only record of a consequential result |
| Accessibility | Polite live region; Undo reachable by keyboard |

#### CMP-37 Dialog

| Aspect | Specification |
|---|---|
| Sizes | Small (400 px), medium (560 px), large (800 px); full screen on phones |
| Accessibility | Modal dialog semantics, labelled by its heading; focus trapped and returned; Escape closes (NFR-ACC-011) |

#### CMP-38 Confirmation dialog

| Aspect | Specification |
|---|---|
| Purpose | Confirm a consequential action (PD-004 Section 3.3) |
| Anatomy | Heading naming the action; effect list; irreversibility statement; reason field when required; primary button naming the action; Cancel |
| Behaviour | Focus starts on the heading or Cancel, not on the destructive button; Enter does not confirm a destructive action by default |

#### CMP-39 Drawer

| Aspect | Specification |
|---|---|
| Variants | Storefront menu (left); mobile filters (full screen); dashboard sidebar on tablets and phones; dashboard detail panel (right) |
| Accessibility | Modal when it covers content; same focus rules as dialogs |

#### CMP-40 Skeleton loader

| Aspect | Specification |
|---|---|
| Behaviour | Shapes match the content to come; no shimmer when reduced motion is preferred |
| Accessibility | Container marked busy; a single "Loading" announcement |

#### CMP-41 Empty state

| Aspect | Specification |
|---|---|
| Anatomy | Short heading, one sentence, optional action; optional simple icon; no illustrations that need business branding |

#### CMP-42 Error state

| Aspect | Specification |
|---|---|
| Anatomy | Heading saying what happened; whether anything changed; Retry or the next step; reference code for staff |
| Usage | Never technical messages for customers (NFR-SEC-024) |

---

## 9. Responsive Design

| Class | Width | Storefront | Dashboard |
|---|---|---|---|
| Small mobile | 320 to 374 px | Single column; header with menu, identity, search, cart; product grid 2 columns with compact cards; sticky purchase and checkout bars; no content cut off at 320 px | Usable for approvals, pickup counter, order lookup; tables as card lists; sidebar as drawer |
| Standard mobile | 375 to 599 px | As small mobile with more spacing; 2-column grids | As small mobile |
| Tablet | 600 to 1023 px | 3-column product grid; checkout single column with summary below; filters in a dialog | Sidebar as drawer or collapsed; tables shown with priority columns; pickup counter layout optimized for tablets |
| Desktop | 1024 to 1439 px | 4-column grid; filters in a side column; checkout with summary column; full header | Expanded sidebar; full tables; side panels for details |
| Wide desktop | 1440 px and wider | Content capped at 1280 px and centred | Fluid up to 1600 px; more columns visible by default |

**Strategy.** The storefront is designed mobile-first: each screen is composed for 375 px first and verified at 320 px, then enhanced for larger screens. The dashboard is composed for desktop first, because most of its work is dense, and every function remains usable on tablets and phones (NFR-USA-002). The pickup counter screen (SCR-A-016) and approvals (SCR-A-020) are also composed for tablets and phones.

---

## 10. Accessibility

WCAG 2.2 AA is the design and testing target (SEL-36; NFR-ACC-001). This document defines how the design meets it. Conformance can only be claimed after implementation and testing (NFR-ACC-013), and none is claimed here.

| Area | Design rule |
|---|---|
| Keyboard | Every function works with a keyboard; logical focus order; no keyboard traps except intentional focus containment in dialogs; skip link to main content (NFR-ACC-002) |
| Visible focus | `color.focus.ring` 2 px solid with 2 px offset on all interactive elements; never removed; not hidden by sticky headers or bars (WCAG 2.2 focus not obscured) |
| Accessible labels | Visible labels on all inputs; accessible names match visible text; icon buttons named (NFR-ACC-004) |
| Contrast | Text 4.5:1, large text and non-text boundaries 3:1; verified for the token pairs in Section 4.2 (NFR-ACC-006) |
| Text resizing and reflow | Usable at 200 percent text size and at 320 px width without two-direction scrolling (NFR-ACC-010); Khmer metrics allow growth |
| Touch targets | Storefront controls at least 44 by 44 px; dashboard targets at least 24 by 24 px with spacing (NFR-ACC-012; WCAG 2.2 target size minimum) |
| Screen reader semantics | Landmarks (header, navigation, main, footer), one `h1` per page, headings in order, lists and tables marked up as such (NFR-ACC-003) |
| Dialogs | Modal semantics, labelled, focus contained and returned, Escape closes (NFR-ACC-011) |
| Error messages | Error summary with links, messages next to fields, text and icon, kept until fixed (NFR-ACC-004) |
| Reduced motion | All motion disabled when reduced motion is preferred |
| Status communication | Status changes after actions announced in live regions; statuses never by colour alone (NFR-ACC-008) |
| Language | Page language and language changes marked (NFR-ACC-007); language switcher accessible (NFR-ACC-009) |
| Images | Text alternatives in both languages for product images; decorative images marked as decorative (NFR-ACC-005) |
| Authentication | No cognitive function tests; paste and password managers allowed (NFR-ACC-013) |
| Dragging | Every drag action (image order, category order) has a button alternative (WCAG 2.2 dragging movements) |
| Consistent help | Help and contact links in the same place on every page (WCAG 2.2 consistent help) |
| Redundant entry | Information already given in checkout is not asked again (WCAG 2.2 redundant entry) |

**Validation needed before launch:** automated checks on each build, manual keyboard testing, screen reader testing in Khmer and English on the supported platforms, contrast checks of the final brand colours, and testing at 320 px and 200 percent text size (NFR-ACC-013, NFR-TST-004).

---

## 11. Cross-Interface Consistency

| Shared | How |
|---|---|
| Brand identity | One token set; the dashboard uses the brand colour for actions and the secondary colour for its sidebar |
| Typography principles | Same families and rules; the dashboard uses smaller default sizes and a compact table style |
| Semantic colours | Identical tokens and tones in both applications |
| Form behaviour | Same validation timing, error summary, messages, and preservation of input |
| Accessibility principles | Same rules; the dashboard keeps 24 px minimum targets where density matters |
| Feedback patterns | Same toast, alert, dialog, and confirmation patterns |
| Status terminology | Staff state names and customer labels mapped one to one (Section 7) |
| Error handling | Same structure: what happened, what changed, what to do |

| Allowed to differ | Storefront | Dashboard |
|---|---|---|
| Information density | Spacious, product-led | Dense, task-led |
| Layout | Header navigation, centred content | Sidebar navigation, fluid content |
| Imagery | Product photography leads | Thumbnails only |
| Language | Khmer by default, English available | English, ready for localization |
| Design priority | Mobile first | Desktop first, responsive |

---

## 12. Approval and Revision History

| Role | Name | Decision | Date |
|---|---|---|---|
| Product design reviewer | — | Pending | — |
| Business Owner (brand values) | — | Pending | — |

| Version | Date | Author | Change |
|---|---|---|---|
| 1.0 | 2026-12-06 | Product Design | Initial version for Task 11 |
