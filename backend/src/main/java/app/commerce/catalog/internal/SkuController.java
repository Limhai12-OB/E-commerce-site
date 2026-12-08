package app.commerce.catalog.internal;

import java.net.URI;
import java.util.UUID;

import app.commerce.shared.web.PageRequests;
import app.commerce.shared.web.PageResponse;
import app.commerce.shared.web.Versions;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import tools.jackson.databind.JsonNode;

/** SKUs and prices, EP-SKU-02 to EP-SKU-05, plus the price history (Task 15A addition). */
@RestController
class SkuController {

    private final SkuService skus;

    SkuController(SkuService skus) {
        this.skus = skus;
    }

    @PostMapping("/api/v1/admin/products/{productId}/skus")
    ResponseEntity<ProductViews.SkuView> create(@PathVariable UUID productId, @RequestBody SkuService.SkuInput body) {
        var sku = skus.create(productId, body);
        return ResponseEntity.created(URI.create("/api/v1/admin/skus/" + sku.id())).eTag(Versions.etag(sku.version()))
            .body(sku);
    }

    @PatchMapping(path = "/api/v1/admin/skus/{id}", consumes = {"application/merge-patch+json", "application/json"})
    ResponseEntity<ProductViews.SkuView> patch(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch, @RequestBody JsonNode body) {
        var sku = skus.patch(id, Versions.required(ifMatch), body);
        return ResponseEntity.ok().eTag(Versions.etag(sku.version())).body(sku);
    }

    @PostMapping("/api/v1/admin/skus/{id}/price-changes")
    ResponseEntity<ProductViews.SkuView> changePrice(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @RequestBody SkuService.PriceInput body) {
        var sku = skus.changePrice(id, Versions.required(ifMatch), body);
        return ResponseEntity.ok().eTag(Versions.etag(sku.version())).body(sku);
    }

    @GetMapping("/api/v1/admin/skus/{id}/price-changes")
    PageResponse<SkuService.PriceChangeView> priceHistory(@PathVariable UUID id,
            @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        return skus.priceHistory(id, PageRequests.page(page), PageRequests.size(size));
    }

    @PostMapping("/api/v1/admin/skus/{id}/code-corrections")
    ResponseEntity<ProductViews.SkuView> correctCode(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @RequestBody SkuService.CodeCorrection body) {
        var sku = skus.correctCode(id, Versions.required(ifMatch), body);
        return ResponseEntity.ok().eTag(Versions.etag(sku.version())).body(sku);
    }
}
