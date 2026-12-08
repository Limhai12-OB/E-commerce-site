package app.commerce.catalog.internal;

import java.time.Duration;
import java.util.List;

import app.commerce.shared.web.PageRequests;
import app.commerce.shared.web.PageResponse;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public catalog, EP-CAT-01, EP-PRD-01, EP-PRD-02. The language comes from {@code locale}, else from
 * {@code Accept-Language} when it is exactly {@code km} or {@code en}, else Khmer.
 *
 * <p>"Cacheable" (API_SPECIFICATION.md Section 6.4) is implemented as {@code private}: responses to anonymous requests
 * can carry the CSRF cookie, which a shared cache must never store and hand to someone else.
 */
@RestController
class PublicCatalogController {

    private final PublicCatalogService catalog;

    PublicCatalogController(PublicCatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/api/v1/public/categories")
    ResponseEntity<List<PublicCatalogService.PublicCategory>> categories(
            @RequestParam(required = false) String locale,
            @RequestHeader(value = "Accept-Language", required = false) String language) {
        return ResponseEntity.ok().cacheControl(CacheControl.maxAge(Duration.ofMinutes(5)).cachePrivate())
            .header("Vary", "Accept-Language").body(catalog.categories(choose(locale, language)));
    }

    @GetMapping("/api/v1/public/products")
    ResponseEntity<PageResponse<PublicCatalogService.ProductCard>> products(
            @RequestParam(required = false) String locale,
            @RequestHeader(value = "Accept-Language", required = false) String language,
            @RequestParam(required = false) String q, @RequestParam(required = false) String category,
            @RequestParam(required = false) String minPrice, @RequestParam(required = false) String maxPrice,
            @RequestParam(name = "attribute", required = false) List<String> attributes,
            @RequestParam(required = false) String sort, @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        var result = catalog.products(new PublicCatalogService.ListingQuery(choose(locale, language), q, category,
                minPrice, maxPrice, attributes, sort, PageRequests.page(page), PageRequests.size(size)));
        return ResponseEntity.ok().cacheControl(CacheControl.maxAge(Duration.ofSeconds(60)).cachePrivate())
            .header("Vary", "Accept-Language").body(result);
    }

    @GetMapping("/api/v1/public/products/{slug}")
    ResponseEntity<PublicCatalogService.ProductPage> product(@PathVariable String slug,
            @RequestParam(required = false) String locale,
            @RequestHeader(value = "Accept-Language", required = false) String language) {
        return ResponseEntity.ok().cacheControl(CacheControl.noCache()).header("Vary", "Accept-Language")
            .body(catalog.product(slug, choose(locale, language)));
    }

    static String choose(String locale, String acceptLanguage) {
        if (locale != null) {
            return locale;
        }
        if (acceptLanguage != null) {
            String first = acceptLanguage.split(",")[0].split(";")[0].strip();
            if (first.equals("km") || first.equals("en")) {
                return first;
            }
        }
        return null;
    }
}
