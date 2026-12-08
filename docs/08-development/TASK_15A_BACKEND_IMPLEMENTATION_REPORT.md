# Task 15A — Milestone 2 Catalog and Inventory Backend: Implementation Report

## Document Control

| Field | Value |
|---|---|
| Document ID | DEV-015A |
| Title | Task 15A Backend Implementation Report |
| Version | 1.0 |
| Status | Draft — for project owner review |
| Date | 2026-12-08 |
| Baseline | Commit `c3f2c9b` (Task 14.1); Task 15A changes are uncommitted |
| Scope | Backend only: catalog, media, pricing, inventory. No frontend, CI/CD, payment, or deployment work |
| Related documents | [API_SPECIFICATION.md](../07-api/API_SPECIFICATION.md) Section 7B, [DATA_DICTIONARY.md](../05-database/DATA_DICTIONARY.md) Section 6.2, [DATABASE_DESIGN.md](../05-database/DATABASE_DESIGN.md) Section 9.10, [SECURITY_ARCHITECTURE.md](../04-system-architecture/SECURITY_ARCHITECTURE.md) Section 15A, [TESTING_STRATEGY.md](TESTING_STRATEGY.md) Section 9B, [PROJECT_STATUS.md](../PROJECT_STATUS.md) Section 16 |

## 1. Summary

Task 15A implements the Milestone 2 backend on the accepted Milestone 1 platform:

- **Catalog:** a bilingual category tree, products with the SM-01 lifecycle and the approved publication conditions, characteristics, variant options, SKUs with unique codes, and USD prices with history.
- **Media:** product images with content-based validation.
- **Public catalog:** search and filters.
- **Inventory:** one location, an append-only movement ledger, receipts confirmed once, allocation transfers, adjustments through the approval engine, counts, sales holds, a ledger check, and customer availability that never shows quantities.

There are 51 endpoints and four migrations. One dependency was added: WebP decoding.

The backend verification passed locally: `./mvnw -B -ntp verify` exited 0 with 247 tests, 0 failures, and 0 skipped. Remote CI was not run.

Not done here, and deferred:

- The screens (Task 15B).
- The initial data import (FR-MIG).
- The S3 adapter.
- Reservations (Milestone 4).
- CI/CD and payment, both deferred by the project owner.

## 2. Requirements Traceability

| Requirement | Implementation | Test |
|---|---|---|
| FR-CAT-001, FR-CAT-003 | `ProductService` create, update, list; translations and characteristics | `CatalogAdminIT` |
| FR-CAT-002 | `CategoryService`: tree, translations, position, visibility, activation, cycles refused, deletion guarded | `CatalogAdminIT`, `PublicCatalogIT` |
| FR-CAT-004 | `ProductService.replaceOptions`, `SkuService.create`: one value per option, unique combination | `CatalogAdminIT` |
| FR-CAT-005 | `SkuService.correctCode` with reason; old code in audit | `CatalogAdminIT` |
| FR-CAT-006, FR-CAT-007 | Publication with `PublicationRules` (UBD-41); published products must stay complete | `CatalogRulesTest`, `CatalogAdminIT` |
| FR-CAT-008 | `MediaService`, `ImageInspector`, `FileSystemMediaStorage` | `MediaIT`, `ImageInspectorTest`, `FileSystemMediaStorageTest` |
| FR-CAT-009 | Archival from Published or Withdrawn; refused while reservations exist (`SkuArchivalCheck`) | `CatalogAdminIT`, `InventoryIT` |
| FR-CAT-010 | SKU activation; last active SKU of a published product kept | `CatalogAdminIT` |
| FR-CAT-011 | `sku_price_change`, `SKU_PRICE_CHANGED` audit, `PRICE_CHANGE` permission | `CatalogAdminIT`, `MoneyTest` |
| FR-STO-001 to FR-STO-005 | `PublicCatalogService`, availability in `InventoryQueryService` | `PublicCatalogIT`, `InventoryIT` |
| FR-LOC-003, FR-LOC-004, FR-LOC-006 | Labels in both languages; missing translations reported as `null` with `translationMissing` | `CatalogRulesTest`, `PublicCatalogIT` |
| FR-INV-001 | `InventoryLocations`: one active location | `InventoryIT` |
| FR-INV-002, FR-INV-003, FR-INV-004 | `StockLedger`, `inventory_movement`, ledger check (EP-INV-04 and daily job) | `InventoryIT`, `FlywayMigrationIT` |
| FR-INV-005, FR-INV-006 | Stock overview and detail, low-stock flag | `InventoryIT` |
| FR-INV-007, FR-INV-008 | `AllocationTransferService` (UBD-61) | `InventoryIT` |
| FR-INV-009 to FR-INV-011 | `StockAdjustmentService`, `StockAdjustmentExecutor`, approval engine | `InventoryIT` |
| FR-INV-012, NFR-INT-009 | Counts and resolution in `StockControlService` | `InventoryIT` |
| FR-INV-024 | Sales holds (BA-A05) | `InventoryIT` |
| FR-SUP-001 to FR-SUP-005 | `GoodsReceiptService` | `InventoryIT` |
| NFR-INT-001, NFR-INT-004, NFR-INT-007, NFR-INT-016 | Constraints, row locks, unique movement source, append-only ledger | `InventoryIT`, `FlywayMigrationIT` |
| NFR-SEC-021, AC-SEC-020 | Upload controls (SECURITY_ARCHITECTURE.md Section 15A.1) | `MediaIT`, `ImageInspectorTest` |
| NFR-REL-002, NFR-REL-005 | Idempotency keys; `If-Match` versions | `InventoryIT`, `CatalogAdminIT` |

## 3. Migrations

| Migration | Content |
|---|---|
| `V202612081000__catalog_create_catalog_tables` | 11 catalog tables, search indexes (ADR-011) |
| `V202612081010__inventory_create_inventory_tables` | 10 inventory tables, append-only trigger on the ledger |
| `V202612081020__approval_insert_inventory_operation_policies` | `STOCK_ADJUSTMENT` and `ALLOCATION_TRANSFER` policies |
| `V202612081030__access_grant_sales_hold_to_inventory_manager` | BA-A05 grant |

Details and differences from the data dictionary are in DATA_DICTIONARY.md Section 6.2.

- The repeatable `afterMigrate__grants.sql` now also makes `inventory_movement` and `sku_price_change` append-only for the runtime role.
- No applied migration was changed.
- `DatabaseUpgradeIT` upgrades a Milestone 1 database in place.

## 4. Module Boundaries

| Module | Public API (package `app.commerce.<module>`) | Depends on |
|---|---|---|
| `catalog` | `CatalogQuery`, `SkuSummary`, `CatalogCodes`; ports it declares: `StockIndicator`, `SkuArchivalCheck` | shared, audit, access, configuration |
| `inventory` | `InventoryCodes`; implements `StockIndicator`, `SkuArchivalCheck`, `ApprovedOperationExecutor` (`STOCK_ADJUSTMENT`) | shared, audit, approval, access, configuration, catalog |
| `approval` (changed) | Adds `Approvals.requiresApproval` and the synchronous event `ApprovalStateChanged` | unchanged |

The catalog never depends on inventory: it declares the two ports, and inventory implements them, so the dependency is inverted. Spring Modulith verification (`ModularityTest`) passes. No new deployable service was introduced.

## 5. Endpoint Inventory

| Area | Method and path | Permission |
|---|---|---|
| Public | `GET /api/v1/public/categories`, `GET /api/v1/public/products`, `GET /api/v1/public/products/{slug}`, `GET /api/v1/public/availability` | None |
| Internal | `GET /api/v1/internal/media/{id}/original` | None; private network only |
| Categories | `GET /api/v1/admin/categories`, `GET …/categories/search`, `POST …/categories`, `GET …/categories/{id}`, `PUT …/categories/{id}`, `DELETE …/categories/{id}` | `CATALOG_MANAGE` |
| Products | `GET`/`POST /api/v1/admin/products`, `GET`/`PUT …/products/{id}`, `PUT …/{id}/options`, `POST …/{id}/publication`, `POST …/{id}/withdrawal`, `POST …/{id}/archival` | `CATALOG_MANAGE` |
| SKUs | `POST …/products/{id}/skus` (and `PRICE_CHANGE` with a price), `PATCH /api/v1/admin/skus/{id}`, `POST …/skus/{id}/code-corrections` | `CATALOG_MANAGE` |
| Prices | `POST …/skus/{id}/price-changes` | `PRICE_CHANGE` |
| Price history | `GET …/skus/{id}/price-changes` | `CATALOG_MANAGE` or `PRICE_CHANGE` |
| Media | `POST …/products/{id}/media`, `PATCH /api/v1/admin/media/{id}`, `DELETE …/media/{id}`, `GET …/media/{id}/content` | `CATALOG_MANAGE` |
| Stock | `GET /api/v1/admin/inventory`, `GET …/inventory/{skuId}`, `GET …/inventory/{skuId}/movements`, `GET …/inventory/ledger-check` | `INVENTORY_VIEW` |
| Location | `GET /api/v1/admin/inventory-locations` (`INVENTORY_VIEW` or `SETTINGS_MANAGE`), `POST …` (`SETTINGS_MANAGE`) | As stated |
| Transfers | `GET /api/v1/admin/allocation-transfers` (`INVENTORY_VIEW`), `POST …` (`TRANSFER_REQUEST` or `TRANSFER_RECORD`) | As stated |
| Receipts | `GET /api/v1/admin/goods-receipts`, `GET …/{id}` (`INVENTORY_VIEW`); `POST`, `PUT …/{id}`, `POST …/{id}/confirmation` (`INVENTORY_RECEIVE`) | As stated |
| Adjustments | `GET /api/v1/admin/stock-adjustments`, `GET …/{id}` (`INVENTORY_VIEW`); `POST` (`ADJUSTMENT_REQUEST`). Decision and execution: `POST /api/v1/admin/approvals/{id}/decision` (`ADJUSTMENT_APPROVE`), `…/execution` (`ADJUSTMENT_EXECUTE`) | As stated |
| Counts | `GET /api/v1/admin/stock-counts`, `GET …/{id}` (`INVENTORY_VIEW`); `POST`, `POST …/{id}/resolution` (`INVENTORY_COUNT`) | As stated |
| Holds | `GET /api/v1/admin/sales-holds` (`INVENTORY_VIEW`); `POST`, `POST …/{id}/lift` (`SALES_HOLD_MANAGE`) | As stated |

## 6. Permission Changes

- `SALES_HOLD_MANAGE` is granted to the Inventory Manager reference role (BA-A05, project owner decision of 2026-12-08). No other role or permission changed; all permissions used already existed in the Milestone 1 catalogue.
- The approval policies were added as follows:
  - `STOCK_ADJUSTMENT` requires approval. It is approved with `ADJUSTMENT_APPROVE` (Business Owner role) and executed with `ADJUSTMENT_EXECUTE` (Inventory Manager role).
  - `ALLOCATION_TRANSFER` requires no approval.

## 7. Policy Decisions

| Item | Status | Applied as |
|---|---|---|
| UBD-06 SKU standard | Approved by the project owner, 2026-12-08 | Format `^[A-Z0-9]+(-[A-Z0-9]+)*$`, at most 64 characters, upper-cased on input. Unique across all products including archived ones. Entered by staff, or generated (`XXXXX-XXXXX`, Crockford alphabet) |
| UBD-41 minimum information | Approved by the project owner, 2026-12-08 | Publication needs: name and description in Khmer and in English; an active category; an image; an active SKU; a price on every active SKU |
| UBD-61 transfer policy | Approved by the project owner, 2026-12-08 | No approval. A transfer completes when recorded |
| BA-A05 sales hold | Approved by the project owner, 2026-12-08 | `SALES_HOLD_MANAGE` for the Inventory Manager role |
| UBD-45 adjustment approver | Not asked; design default | Independent approval with `ADJUSTMENT_APPROVE`; open for confirmation |
| Category deletion and reassignment | Not invented | Deletion only for an empty category, as the catalogue states. Retiring is refused while a published product would have no other active category. No automatic reassignment |
| Currency, tax, discounts, exchange | Not invented | Prices are USD only; no conversion, tax, or discount logic |
| In-transit, partial receipt, transfer cancellation | Not invented | A receipt is confirmed once, as a whole. Transfers complete immediately and cannot be cancelled; a correction is an opposite transfer or an adjustment |

**Conflict reported (not adopted).** The brief asked for transfers between locations. The approved design has one active location (FR-INV-001), and its transfers move stock between the untracked store and the online allocation (FR-INV-007, SEL-04). Task 15A implements the approved design (PROJECT_STATUS.md Section 16.4).

## 8. Security Controls

SECURITY_ARCHITECTURE.md Section 15A has the details. In brief:

- **Uploads:**
  - The type is detected from the file content, then the image is fully decoded.
  - Size and dimension limits apply.
  - Keys are generated by the server, and path traversal is blocked.
  - Images are served with `nosniff` and a sandbox CSP.
  - Originals of unpublished products are never served by the internal endpoint.
  - The development adapter is refused in production.
- **Authorization:** checked on every service method; denied requests are audited.
- **Separation of duties:** adjustments go through the approval engine, which the database also enforces.
- **Integrity:** the ledger is append-only, row locks are taken in a fixed order, and constraints keep quantities non-negative with `reserved` never above `sellable`.
- **Requests:** idempotency keys on creation; optimistic versions on edits.
- **Public responses:** no staff-only fields, and caching is private only.
- **Audit:** every change is audited with previous and new values.

## 9. Verification Results

Run on the development computer on 2026-12-08 against the final working tree.

| Command | Exit code | Result |
|---|---|---|
| `cd backend && ./mvnw -B -ntp verify` | 0 | 247 tests: 77 unit (surefire) and 170 PostgreSQL 18 integration tests (failsafe); 0 failures, 0 errors, 0 skipped; Spring Modulith verification passed; build 27 s |
| `scripts/dev.sh test-frontend` (regression; frontend unchanged) | 0 | Formatting, lint, type checks; Vitest 150 tests in 6 packages, 0 failures |

New tests: `CatalogRulesTest`, `MoneyTest`, `ImageInspectorTest`, `FileSystemMediaStorageTest`, `RequestSizeLimitFilterTest`, `CatalogAdminIT`, `MediaIT`, `PublicCatalogIT`, `InventoryIT`.

Extended tests:

- `FlywayMigrationIT`: new migration and table lists, append-only grants.
- `DatabaseUpgradeIT`: upgrade of a Milestone 1 database.
- `ProductionSafetyCheckTest`: refusal of the file-system media adapter in production.
- `SecurityBoundaryIT`: see the change below.

One existing assertion was changed, and the change does not weaken it. `SecurityBoundaryIT.securityHeadersAreSet` requested `/api/v1/public/products`, which returned 404 before Task 15A, and asserted `Cache-Control: no-store`. That endpoint is now an approved cacheable listing. The test keeps all of its assertions and now runs against a public path that is not cacheable. The new test `publicCatalogIsCachedOnlyPrivately` asserts that the listing is cached privately only.

Not run: remote CI (not required); full-stack Playwright (no frontend change); load tests.

## 10. Limitations

- Proposed technical values are used without approval:
  - 10 MB per image (TGT-29).
  - 10,000 pixels on a side and 40 megapixels.
  - Orphaned images are deleted after 24 hours.
  - At most 5 options per product, with 100 values each; 20 categories and 50 characteristics per product.
  - At most 200 lines per receipt and 50 SKUs per availability request.
- The internal original endpoint (EP-MED-04) depends on the load balancer not routing `/api/v1/internal` from the internet. Until deployment, nothing routes it.
- There is no production image storage until the S3 adapter exists. Uploads answer 503 when no storage is configured.
- Receipt numbers follow the Cambodia calendar year (Asia/Phnom_Penh), fixed in code.
- Khmer search has no word segmentation. It matches space-separated words or substrings.
- Reservations are not implemented. `reserved` stays 0 outside tests, so `BLOCKED_BY_RESERVATIONS` and the archival blocker cannot occur in use yet.
- Performance with production-like volume was not measured. Reads are batched (no per-row queries) and every list is paginated or bounded.
- Rejecting or withdrawing an adjustment's approval request updates the adjustment in the same transaction through a synchronous event. No event-publication table is used.

## 11. Deferred Items

- **CI/CD and payment:** deferred by the project owner. Existing workflows and payment documentation are unchanged.
- **Dashboard and storefront screens:** Task 15B.
- **Initial data import and setup:** FR-MIG-001 to FR-MIG-008 and EP-MIG.
- **S3 adapter:** with deployment.
- **Reservations:** Milestone 4.
- **Draft deletion without history:** SM-01 permits it; there is no endpoint.
- **Transfers between several locations:** a conflict, needing a requirements decision.

## 12. Frontend Handoff (for Task 15B)

### 12.1 Conventions

- **Paths and authentication:**
  - Staff endpoints are under `/api/v1/admin` and need a full staff session with the dashboard CSRF header (as in Milestone 1).
  - Public endpoints are under `/api/v1/public` and need no session.
- **Lists:**
  - Pages use `?page=0&size=20`; `size` must be 1 to 100, and anything outside that answers 400.
  - Responses have the form `{"items":[…],"page":{"number":0,"size":20,"totalElements":3,"totalPages":1}}`.
  - Movement history is a cursor page: `{"items":[…],"nextCursor":"…"}`. Send `cursor` back; `null` means the end.
- **Versions:**
  - Edits and lifecycle actions require `If-Match: "v<version>"`. Use the `ETag` from the last GET or response, or `"v" + version` from the body.
  - A missing header answers 428 `PRECONDITION_REQUIRED`; a stale version answers 412 `VERSION_CONFLICT`.
- **Idempotency:**
  - Receipt creation, adjustment requests, count creation, and transfers require `Idempotency-Key`: 16 to 100 characters from `A-Z a-z 0-9 . _ : -`.
  - Keep the key while retrying the same request.
  - Reusing a key with a different body answers 422 `IDEMPOTENCY_KEY_REUSED`.
- **Problems:**
  - Errors follow RFC 9457 with a `code`.
  - Validation errors answer 400 `VALIDATION_FAILED` with `errors: [{ "field": "translations.en.name", "code": "REQUIRED" }]`.
  - Unknown JSON members are refused.
- **Money:**
  - Responses use `{ "amount": "12.50", "currency": "USD" }`.
  - Inputs are decimal strings: up to 10 digits, at most 2 decimals, no sign, no exponent.
- **Times:** ISO-8601 instants in UTC.

### 12.2 Localization

- **Staff APIs** return both languages:
  - `translations: { "km": {…} | null, "en": {…} | null }`.
  - Option labels and values: `{ "km": "…", "en": "…" }`. Both languages are required for labels.
  - Image alternative text: optional per language.
- **Public APIs** return one language:
  - The language comes from `?locale=km|en`, else `Accept-Language`, else `km`.
  - A missing product or category translation gives `name: null` with `translationMissing: true`. Show a "not available in this language" treatment; never substitute the other language.
- **Slugs:** lower-case Latin letters, digits, and single hyphens; at most 100 characters for categories and 120 for products. For Khmer-only names, staff enter a slug, or the server makes one from the English name.

### 12.3 Product Editor Data (EP-PRD-06)

```json
{
  "id": "0193…", "slug": "cotton-shirt", "state": "DRAFT", "publishedAt": null, "archivedAt": null,
  "createdAt": "2026-12-08T03:00:00Z", "updatedAt": "2026-12-08T03:05:00Z", "version": 4,
  "translations": {
    "km": { "name": "អាវយឺត", "description": "អាវកប្បាស", "attributes": [{ "name": "សម្ភារៈ", "value": "កប្បាស" }] },
    "en": { "name": "Cotton shirt", "description": null, "attributes": [] }
  },
  "missingContent": ["DESCRIPTION_EN"],
  "categories": [{ "id": "0193…", "slug": "shirts", "active": true, "names": { "km": "អាវ", "en": "Shirts" } }],
  "options": [{ "id": "0193…", "position": 0, "name": { "km": "ទំហំ", "en": "Size" },
                "values": [{ "id": "0193…", "position": 0, "value": { "km": "តូច", "en": "S" } }] }],
  "skus": [{ "id": "0193…", "skuCode": "TSH-S", "optionValueIds": ["0193…"],
             "price": { "amount": "12.50", "currency": "USD" }, "active": true, "lowStockLevel": 3,
             "updatedAt": "…", "version": 1 }],
  "media": [{ "id": "0193…", "skuId": null, "contentType": "image/png", "byteSize": 48211, "width": 1200,
              "height": 1200, "position": 0, "primary": true, "altText": { "en": "Front view" }, "createdAt": "…" }],
  "publication": { "ready": false, "missing": ["DESCRIPTION_EN"] }
}
```

`publication.missing` uses these codes, in this order: `NAME_KM`, `NAME_EN`, `DESCRIPTION_KM`, `DESCRIPTION_EN`, `CATEGORY`, `IMAGE`, `ACTIVE_SKU`, `SKU_PRICE`. `missingContent` lists only the first four.

### 12.4 Requests

```http
POST /api/v1/admin/products
{ "slug": "cotton-shirt",                    // optional; derived from the English name when omitted
  "categoryIds": ["0193…"],                  // at most 20; retired categories refused for new links
  "translations": {
    "km": { "name": "អាវយឺត", "description": "…", "attributes": [{ "name": "សម្ភារៈ", "value": "កប្បាស" }] },
    "en": { "name": "Cotton shirt" } } }       // a locale present needs a name (1–200); description ≤ 5000;
                                              // attributes ≤ 50, name ≤ 100, value ≤ 500
→ 201, ETag "v0"

PUT /api/v1/admin/products/{id}              If-Match: "v4"   (same body; replaces translations and categories)
PUT /api/v1/admin/products/{id}/options      If-Match: "v4"
{ "options": [{ "id": "keep-or-omit", "name": { "km": "ទំហំ", "en": "Size" },
                "values": [{ "id": "keep-or-omit", "value": { "km": "តូច", "en": "S" } }] }] }
POST /api/v1/admin/products/{id}/publication If-Match: "v5"   → 200, or 422 PUBLICATION_REQUIREMENTS_NOT_MET {missing}
POST /api/v1/admin/products/{id}/withdrawal  If-Match: "v6"   { "reason": "optional" }
POST /api/v1/admin/products/{id}/archival    If-Match: "v7"   { "reason": "optional" }

POST /api/v1/admin/products/{id}/skus
{ "skuCode": "TSH-S" | omitted, "generateCode": true | omitted, "optionValueIds": ["…"],
  "price": "12.50" (needs PRICE_CHANGE), "lowStockLevel": 3, "active": true }
PATCH /api/v1/admin/skus/{id}                If-Match: "v1"   Content-Type: application/merge-patch+json
{ "active": false, "lowStockLevel": null }
POST /api/v1/admin/skus/{id}/price-changes   If-Match: "v2"   { "amount": "13.00", "reason": "optional" }
POST /api/v1/admin/skus/{id}/code-corrections If-Match: "v3"  { "newCode": "TSH-SM", "reason": "required" }

POST /api/v1/admin/products/{id}/media       multipart/form-data: file, skuId?, altTextKm?, altTextEn?
PATCH /api/v1/admin/media/{id}               { "position": 0, "altText": { "km": "…", "en": null }, "skuId": null }
DELETE /api/v1/admin/media/{id}              → 204
GET /api/v1/admin/media/{id}/content         → the image (use as <img src>; same-origin cookie)

POST /api/v1/admin/categories                { "slug": "shirts", "parentId": null, "position": 0, "visible": true,
                                              "translations": { "km": { "name": "អាវ" }, "en": { "name": "Shirts" } } }
PUT  /api/v1/admin/categories/{id}           If-Match: "v0"; send parentId always (null = top level);
                                              omitted slug/position/visible/active keep their values
```

```http
POST /api/v1/admin/goods-receipts            Idempotency-Key: …
{ "sourceDescription": "Supplier delivery 12 Dec", "receivedAt": "2026-12-08T02:00:00Z", "note": null,
  "lines": [{ "skuId": "…", "statedQuantity": 12, "countedQuantity": 10, "damagedQuantity": 2, "note": null }] }
→ 201 { "id", "receiptNumber": "GR-2026-000001", "state": "DRAFT", "lines": [{ …, "sellableQuantity": 8,
        "difference": -2 }], "totalCounted": 10, "totalDamaged": 2, "version": 0 }
POST /api/v1/admin/goods-receipts/{id}/confirmation  If-Match: "v0"   → state CONFIRMED; stock +8 sellable, +2 damaged

POST /api/v1/admin/allocation-transfers      Idempotency-Key: …
{ "skuId": "…", "direction": "TO_ONLINE" | "FROM_ONLINE", "quantity": 5, "reason": "required" }
→ 201 { "id", "state": "COMPLETED", "sellableAfter": 13, "availableAfter": 13, … }

POST /api/v1/admin/stock-adjustments         Idempotency-Key: …
{ "skuId": "…", "bucket": "SELLABLE" | "DAMAGED", "quantityDelta": -3, "reason": "required",
  "evidenceNote": null, "stockCountId": null }
→ 201 { "id", "state": "PENDING_APPROVAL", "approvalRequestId": "…", … }

POST /api/v1/admin/stock-counts              Idempotency-Key: …   { "skuId": "…", "countedQuantity": 6, "note": null }
→ 201 { "discrepancyState": "OPEN" | "NONE", "recordedSellable": 7, "difference": -1, "version": 0, … }
POST /api/v1/admin/stock-counts/{id}/resolution  If-Match: "v0"   { "reason": "required" }

POST /api/v1/admin/sales-holds               { "skuId": "…", "reason": "required", "stockCountId": null }
POST /api/v1/admin/sales-holds/{id}/lift     { "reason": "required" }
```

Stock overview item (EP-INV-01):

```json
{ "skuId", "skuCode", "productId", "productState", "nameKm", "nameEn", "skuActive",
  "sellable", "reserved", "available", "damaged", "returnedPending", "onSalesHold",
  "lowStockLevel", "lowStock", "updatedAt" }
```

Always show `sellable`, `reserved`, and `available` separately.

Public product page (EP-PRD-02):

```json
{ "id", "slug", "locale": "km", "name", "description", "translationMissing": false,
  "attributes": [{ "name", "value" }], "categories": [{ "slug", "name", "translationMissing" }],
  "options": [{ "id", "name", "values": [{ "id", "value" }] }],
  "skus": [{ "id", "optionValueIds": [], "price": { "amount", "currency" }, "availability": "IN_STOCK" }],
  "images": [{ "id", "width", "height", "altText" }], "priceFrom", "priceTo", "availability", "publishedAt" }
```

Public image URLs come from the storefront image optimizer, which uses EP-MED-04 with the image `id`. Re-check availability before checkout with EP-PRD-03: `GET /api/v1/public/availability?skuIds=a,b` returns `[{ "skuId", "availability" }]`.

### 12.5 Lifecycle States

| Record | States | Actions |
|---|---|---|
| Product | `DRAFT`, `PUBLISHED`, `WITHDRAWN`, `ARCHIVED` | Publish from Draft or Withdrawn. Withdraw from Published. Archive from Published or Withdrawn. Archived is final: no edits, no uploads, no new SKUs |
| Goods receipt | `DRAFT`, `CONFIRMED` | Edit and confirm only Draft |
| Adjustment | `PENDING_APPROVAL`, `APPROVED`, `REJECTED`, `WITHDRAWN`, `EXECUTED` | The state follows the approval request |
| Count | `NONE`, `OPEN`, `RESOLVED` | Resolve only Open |
| Transfer | `COMPLETED` | — |
| Sales hold | Open (`liftedAt` null) or lifted | Lift once |

### 12.6 Approval Behaviour (Adjustments)

1. An Inventory Manager requests the adjustment and gets `approvalRequestId`.
2. Someone else with `ADJUSTMENT_APPROVE` (Business Owner) decides it through the Milestone 1 approval screens (EP-APR-03). Self-approval answers 403 `SELF_APPROVAL_NOT_ALLOWED`.
3. A person other than the approver, holding `ADJUSTMENT_EXECUTE`, executes it (EP-APR-04). The approver answers 403. The response carries `result` with `sellable`, `damaged`, and `available`.
4. A refused execution keeps the request `APPROVED`. The codes are 409 `BLOCKED_BY_RESERVATIONS`, 409 `INSUFFICIENT_STOCK`, and 409 `APPROVAL_STALE`.

### 12.7 Media Upload Requirements

- Send `multipart/form-data` with field `file`.
- Accepted formats are JPEG, PNG, and WebP, detected from the content. Other formats answer 415 `UNSUPPORTED_IMAGE`; that includes SVG and GIF, and files renamed to look like images.
- The size limit is 10 MB; larger files answer 413.
- Images may be at most 10,000 pixels on a side and 40 megapixels; larger images answer 422 `IMAGE_TOO_LARGE`.
- With no storage configured, uploads answer 503 `STORAGE_NOT_CONFIGURED`.
- The first image by position is the primary image. A PATCH with `position` reorders the images.
- The last image of a published product cannot be removed (409 `LAST_IMAGE`).

### 12.8 Error Codes

| Code | Status | Meaning |
|---|---|---|
| `SLUG_IN_USE` | 409 | Category or product slug taken |
| `CATEGORY_CYCLE` | 409 | Parent would be the category itself or a descendant |
| `CATEGORY_NOT_ACTIVE` | 409 | Retired category used as a parent or for a new product link |
| `CATEGORY_IN_USE` | 409 | Deleting a category with children or products, or retiring one that a published product needs |
| `SKU_CODE_IN_USE` | 409 | Code used by any SKU, including archived ones |
| `DUPLICATE_VARIANT` | 409 | Combination of option values already has a SKU |
| `INVALID_OPTION_COMBINATION` | 422 | Not exactly one value per option of the product |
| `OPTIONS_IN_USE` | 409 | Adding or removing options after SKUs exist, or removing a used value |
| `PUBLICATION_REQUIREMENTS_NOT_MET` | 422 | `missing` lists the conditions |
| `PRICE_REQUIRED` | 422 | Active SKU of a published product without a price |
| `LAST_ACTIVE_SKU` | 409 | Deactivating the only active SKU of a published product |
| `LAST_IMAGE` | 409 | Removing the only image of a published product |
| `ARCHIVAL_BLOCKED` | 409 | `blockers`, for example `ACTIVE_RESERVATIONS` |
| `UNSUPPORTED_IMAGE` | 415 | Not a decodable JPEG, PNG, or WebP |
| `IMAGE_TOO_LARGE` | 422 | Dimensions over the limit |
| `STORAGE_NOT_CONFIGURED` | 503 | No media storage |
| `INVENTORY_LOCATION_NOT_CONFIGURED` | 409 | Location not set up yet (EP-INV-05) |
| `LOCATION_ALREADY_CONFIGURED` | 409 | A location exists already |
| `INSUFFICIENT_STOCK` | 409 | Change would make a quantity negative; carries `available` |
| `BLOCKED_BY_RESERVATIONS` | 409 | Would remove reserved stock |
| `SKU_ARCHIVED` | 409 | Adding stock to a SKU of an archived product |
| `ALREADY_ON_HOLD` | 409 | SKU already on hold |
| `INVALID_STATE` | 409 | Action not allowed in the current state; `currentState` |
| `POLICY_NOT_CONFIGURED`, `OPERATION_NOT_AVAILABLE` | 422, 409 | Transfer policy undecided or set to require approval |

Field codes in `errors[]`: `REQUIRED`, `TOO_LONG`, `TOO_MANY`, `OUT_OF_RANGE`, `INVALID_SLUG`, `INVALID_SKU_CODE`, `INVALID_AMOUNT`, `INVALID_CODE`, `UNSUPPORTED_LOCALE`, `DUPLICATE`, `DUPLICATE_LABEL`, `UNKNOWN`, `UNKNOWN_FIELD`, `INVALID_TYPE`, `CONFLICTING_INPUT`, `UNCHANGED`, `EXCEEDS_COUNTED`, `IN_FUTURE`, `INVALID_FILTER`, `UNSUPPORTED_SORT`, `INVALID_CURSOR`, `UNREADABLE`.

### 12.9 Permissions for Navigation

| Screen | Needs |
|---|---|
| Categories, products, SKUs, images | `CATALOG_MANAGE` |
| Price changes | `PRICE_CHANGE`; hide the price input otherwise, including on SKU creation |
| Inventory overview, movements, receipts list, adjustments list, counts list, holds list | `INVENTORY_VIEW` |
| Receive goods | `INVENTORY_RECEIVE` |
| Counts and resolutions | `INVENTORY_COUNT` |
| Request adjustment | `ADJUSTMENT_REQUEST` |
| Approve or execute an adjustment | `ADJUSTMENT_APPROVE`, `ADJUSTMENT_EXECUTE` (approval screens) |
| Transfers | `TRANSFER_REQUEST` or `TRANSFER_RECORD` |
| Sales holds | `SALES_HOLD_MANAGE` |
| Location set-up | `SETTINGS_MANAGE` |

The server checks every action again; the navigation only hides what the user cannot do.

## 13. CI/CD and Payment Deferral

The project owner deferred CI/CD changes and payment integration. Task 15A:

- changed no GitHub Actions workflow and no payment documentation or configuration;
- does not depend on remote CI for acceptance.

The local verification in Section 9 is the evidence.

## Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-08 | Created for Task 15A. |
