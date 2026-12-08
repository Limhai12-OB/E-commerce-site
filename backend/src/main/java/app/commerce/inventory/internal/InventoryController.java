package app.commerce.inventory.internal;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import app.commerce.shared.web.PageRequests;
import app.commerce.shared.web.PageResponse;
import app.commerce.shared.web.Versions;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Inventory administration (API_SPECIFICATION.md Section 6.5): EP-INV-01 to EP-INV-07, EP-RCV-01 to EP-RCV-05,
 * EP-ADJ-01 to EP-ADJ-03, EP-REC-01 to EP-REC-06, and the public availability EP-PRD-03. Adjustments are approved and
 * executed through the approval endpoints (EP-APR-*).
 */
@RestController
class InventoryController {

    private static final String ADMIN = "/api/v1/admin";

    private final InventoryQueryService queries;
    private final InventoryLocations locations;
    private final GoodsReceiptService receipts;
    private final AllocationTransferService transfers;
    private final StockAdjustmentService adjustments;
    private final StockControlService control;
    private final ReservationService reservations;

    InventoryController(InventoryQueryService queries, InventoryLocations locations, GoodsReceiptService receipts,
            AllocationTransferService transfers, StockAdjustmentService adjustments, StockControlService control,
            ReservationService reservations) {
        this.queries = queries;
        this.locations = locations;
        this.receipts = receipts;
        this.transfers = transfers;
        this.adjustments = adjustments;
        this.control = control;
        this.reservations = reservations;
    }

    record LocationInput(String code, String name) {
    }

    record Reason(String reason) {
    }

    // ---- stock -------------------------------------------------------------------------------------------------

    @GetMapping(ADMIN + "/inventory")
    PageResponse<InventoryQueryService.StockRow> overview(@RequestParam(required = false) String q,
            @RequestParam(required = false) Boolean lowStock, @RequestParam(required = false) Boolean onHold,
            @RequestParam(required = false) Boolean includeArchived, @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return queries.overview(q, lowStock, onHold, includeArchived, PageRequests.page(page), PageRequests.size(size));
    }

    @GetMapping(ADMIN + "/inventory/ledger-check")
    InventoryQueryService.LedgerCheck ledgerCheck() {
        return queries.ledgerCheck();
    }

    @GetMapping(ADMIN + "/inventory/{skuId}")
    InventoryQueryService.StockDetail detail(@PathVariable UUID skuId) {
        return queries.detail(skuId);
    }

    @GetMapping(ADMIN + "/inventory/{skuId}/movements")
    InventoryQueryService.MovementPage movements(@PathVariable UUID skuId,
            @RequestParam(required = false) String cursor, @RequestParam(required = false) Integer size) {
        return queries.movements(skuId, cursor, PageRequests.size(size));
    }

    @GetMapping(ADMIN + "/inventory/{skuId}/reservations")
    app.commerce.shared.web.PageResponse<app.commerce.inventory.InventoryReservations.Reservation> reservations(
            @PathVariable UUID skuId, @RequestParam(required = false) String state,
            @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        return reservations.forSku(skuId, state, page, size);
    }

    @GetMapping("/api/v1/public/availability")
    ResponseEntity<List<InventoryQueryService.PublicAvailability>> availability(
            @RequestParam(name = "skuIds", required = false) List<UUID> skuIds) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(queries.publicAvailability(skuIds));
    }

    // ---- location ----------------------------------------------------------------------------------------------

    @GetMapping(ADMIN + "/inventory-locations")
    List<InventoryLocations.LocationView> locations() {
        return locations.list();
    }

    @PostMapping(ADMIN + "/inventory-locations")
    ResponseEntity<InventoryLocations.LocationView> createLocation(@RequestBody LocationInput body) {
        var location = locations.create(body.code(), body.name());
        return ResponseEntity.created(URI.create(ADMIN + "/inventory-locations/" + location.id())).body(location);
    }

    // ---- transfers ---------------------------------------------------------------------------------------------

    @GetMapping(ADMIN + "/allocation-transfers")
    PageResponse<AllocationTransferService.TransferSummary> transfers(@RequestParam(required = false) UUID skuId,
            @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        return transfers.list(skuId, PageRequests.page(page), PageRequests.size(size));
    }

    @PostMapping(ADMIN + "/allocation-transfers")
    ResponseEntity<AllocationTransferService.TransferView> transfer(
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @RequestBody AllocationTransferService.TransferInput body) {
        var transfer = transfers.record(key, body);
        return ResponseEntity.created(URI.create(ADMIN + "/allocation-transfers/" + transfer.id())).body(transfer);
    }

    // ---- goods receipts ----------------------------------------------------------------------------------------

    @GetMapping(ADMIN + "/goods-receipts")
    PageResponse<GoodsReceiptService.ReceiptSummary> receipts(@RequestParam(required = false) String state,
            @RequestParam(required = false) UUID skuId, @RequestParam(required = false) String q,
            @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        return receipts.list(state, skuId, q, PageRequests.page(page), PageRequests.size(size));
    }

    @PostMapping(ADMIN + "/goods-receipts")
    ResponseEntity<GoodsReceiptService.ReceiptView> createReceipt(
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @RequestBody GoodsReceiptService.ReceiptInput body) {
        var receipt = receipts.create(key, body);
        return ResponseEntity.created(URI.create(ADMIN + "/goods-receipts/" + receipt.id()))
            .eTag(Versions.etag(receipt.version())).body(receipt);
    }

    @GetMapping(ADMIN + "/goods-receipts/{id}")
    ResponseEntity<GoodsReceiptService.ReceiptView> receipt(@PathVariable UUID id) {
        var receipt = receipts.get(id);
        return ResponseEntity.ok().eTag(Versions.etag(receipt.version())).body(receipt);
    }

    @PutMapping(ADMIN + "/goods-receipts/{id}")
    ResponseEntity<GoodsReceiptService.ReceiptView> updateReceipt(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @RequestBody GoodsReceiptService.ReceiptInput body) {
        var receipt = receipts.update(id, Versions.required(ifMatch), body);
        return ResponseEntity.ok().eTag(Versions.etag(receipt.version())).body(receipt);
    }

    @PostMapping(ADMIN + "/goods-receipts/{id}/confirmation")
    ResponseEntity<GoodsReceiptService.ReceiptView> confirmReceipt(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch) {
        var receipt = receipts.confirm(id, Versions.required(ifMatch));
        return ResponseEntity.ok().eTag(Versions.etag(receipt.version())).body(receipt);
    }

    // ---- adjustments -------------------------------------------------------------------------------------------

    @GetMapping(ADMIN + "/stock-adjustments")
    PageResponse<StockAdjustmentService.AdjustmentView> adjustments(@RequestParam(required = false) String state,
            @RequestParam(required = false) UUID skuId, @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return adjustments.list(state, skuId, PageRequests.page(page), PageRequests.size(size));
    }

    @PostMapping(ADMIN + "/stock-adjustments")
    ResponseEntity<StockAdjustmentService.AdjustmentView> requestAdjustment(
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @RequestBody StockAdjustmentService.AdjustmentInput body) {
        var adjustment = adjustments.request(key, body);
        return ResponseEntity.created(URI.create(ADMIN + "/stock-adjustments/" + adjustment.id())).body(adjustment);
    }

    @GetMapping(ADMIN + "/stock-adjustments/{id}")
    StockAdjustmentService.AdjustmentView adjustment(@PathVariable UUID id) {
        return adjustments.get(id);
    }

    // ---- counts and holds --------------------------------------------------------------------------------------

    @PostMapping(ADMIN + "/stock-counts")
    ResponseEntity<StockControlService.CountView> recordCount(
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @RequestBody StockControlService.CountInput body) {
        var count = control.recordCount(key, body);
        return ResponseEntity.created(URI.create(ADMIN + "/stock-counts/" + count.id()))
            .eTag(Versions.etag(count.version())).body(count);
    }

    @GetMapping(ADMIN + "/stock-counts")
    PageResponse<StockControlService.CountView> counts(@RequestParam(required = false) String discrepancyState,
            @RequestParam(required = false) UUID skuId, @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return control.counts(discrepancyState, skuId, PageRequests.page(page), PageRequests.size(size));
    }

    @GetMapping(ADMIN + "/stock-counts/{id}")
    ResponseEntity<StockControlService.CountView> count(@PathVariable UUID id) {
        var count = control.getCount(id);
        return ResponseEntity.ok().eTag(Versions.etag(count.version())).body(count);
    }

    @PostMapping(ADMIN + "/stock-counts/{id}/resolution")
    ResponseEntity<StockControlService.CountView> resolveCount(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch, @RequestBody Reason body) {
        var count = control.resolveCount(id, Versions.required(ifMatch), body == null ? null : body.reason());
        return ResponseEntity.ok().eTag(Versions.etag(count.version())).body(count);
    }

    @GetMapping(ADMIN + "/sales-holds")
    PageResponse<StockControlService.HoldView> holds(@RequestParam(required = false) Boolean open,
            @RequestParam(required = false) UUID skuId, @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return control.holds(open, skuId, PageRequests.page(page), PageRequests.size(size));
    }

    @PostMapping(ADMIN + "/sales-holds")
    ResponseEntity<StockControlService.HoldView> placeHold(@RequestBody StockControlService.HoldInput body) {
        var hold = control.placeHold(body);
        return ResponseEntity.created(URI.create(ADMIN + "/sales-holds/" + hold.id())).body(hold);
    }

    @PostMapping(ADMIN + "/sales-holds/{id}/lift")
    StockControlService.HoldView liftHold(@PathVariable UUID id, @RequestBody Reason body) {
        return control.liftHold(id, body == null ? null : body.reason());
    }
}
