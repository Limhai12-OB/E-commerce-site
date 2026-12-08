package app.commerce.catalog.internal;

import java.net.URI;
import java.util.UUID;

import app.commerce.shared.web.PageRequests;
import app.commerce.shared.web.PageResponse;
import app.commerce.shared.web.Versions;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Product administration, EP-PRD-04 to EP-PRD-10 and EP-SKU-01 (API_SPECIFICATION.md Section 6.4). */
@RestController
@RequestMapping("/api/v1/admin/products")
class ProductController {

    private final ProductService products;

    ProductController(ProductService products) {
        this.products = products;
    }

    record Reason(String reason) {
    }

    @GetMapping
    PageResponse<ProductService.ProductSummary> list(@RequestParam(required = false) String state,
            @RequestParam(required = false) UUID categoryId, @RequestParam(required = false) String q,
            @RequestParam(required = false) String sort, @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return products.list(state, categoryId, q, sort, PageRequests.page(page), PageRequests.size(size));
    }

    @PostMapping
    ResponseEntity<ProductViews.ProductDetail> create(@RequestBody ProductService.ProductInput body) {
        var detail = products.create(body);
        return ResponseEntity.created(URI.create("/api/v1/admin/products/" + detail.id()))
            .eTag(Versions.etag(detail.version())).body(detail);
    }

    @GetMapping("/{id}")
    ResponseEntity<ProductViews.ProductDetail> get(@PathVariable UUID id) {
        return withTag(products.get(id));
    }

    @PutMapping("/{id}")
    ResponseEntity<ProductViews.ProductDetail> update(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @RequestBody ProductService.ProductInput body) {
        return withTag(products.update(id, Versions.required(ifMatch), body));
    }

    @PutMapping("/{id}/options")
    ResponseEntity<ProductViews.ProductDetail> options(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @RequestBody ProductService.OptionsInput body) {
        return withTag(products.replaceOptions(id, Versions.required(ifMatch), body));
    }

    @PostMapping("/{id}/publication")
    ResponseEntity<ProductViews.ProductDetail> publish(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch) {
        return withTag(products.publish(id, Versions.required(ifMatch)));
    }

    @PostMapping("/{id}/withdrawal")
    ResponseEntity<ProductViews.ProductDetail> withdraw(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @RequestBody(required = false) Reason body) {
        return withTag(products.withdraw(id, Versions.required(ifMatch), body == null ? null : body.reason()));
    }

    @PostMapping("/{id}/archival")
    ResponseEntity<ProductViews.ProductDetail> archive(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @RequestBody(required = false) Reason body) {
        return withTag(products.archive(id, Versions.required(ifMatch), body == null ? null : body.reason()));
    }

    private static ResponseEntity<ProductViews.ProductDetail> withTag(ProductViews.ProductDetail detail) {
        return ResponseEntity.ok().eTag(Versions.etag(detail.version())).body(detail);
    }
}
