package app.commerce.catalog.internal;

import java.net.URI;
import java.util.UUID;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import tools.jackson.databind.JsonNode;

/** Product images, EP-MED-01 to EP-MED-04, plus the staff preview (Task 15A addition). */
@RestController
class MediaController {

    private final MediaService media;

    MediaController(MediaService media) {
        this.media = media;
    }

    @PostMapping(path = "/api/v1/admin/products/{productId}/media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<ProductViews.MediaView> upload(@PathVariable UUID productId,
            @RequestPart(name = "file", required = false) MultipartFile file,
            @RequestParam(name = "skuId", required = false) UUID skuId,
            @RequestParam(name = "altTextKm", required = false) String altKm,
            @RequestParam(name = "altTextEn", required = false) String altEn) {
        var view = media.upload(productId, file, skuId, altKm, altEn);
        return ResponseEntity.created(URI.create("/api/v1/admin/media/" + view.id())).body(view);
    }

    @PatchMapping(path = "/api/v1/admin/media/{id}", consumes = {"application/merge-patch+json", "application/json"})
    ProductViews.MediaView update(@PathVariable UUID id, @RequestBody JsonNode body) {
        return media.update(id, body);
    }

    @DeleteMapping("/api/v1/admin/media/{id}")
    ResponseEntity<Void> remove(@PathVariable UUID id) {
        media.remove(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/v1/admin/media/{id}/content")
    ResponseEntity<byte[]> content(@PathVariable UUID id) {
        return image(media.content(id), CacheControl.noStore());
    }

    /** Not routed publicly: the load balancer sends /api/v1/internal only from the private network (EP-MED-04). */
    @GetMapping("/api/v1/internal/media/{id}/original")
    ResponseEntity<byte[]> original(@PathVariable UUID id) {
        return image(media.publishedOriginal(id), CacheControl.noCache());
    }

    /**
     * Served as an image only: the verified type, no sniffing, and a sandboxing policy, so a crafted file cannot run
     * as a page even when opened directly.
     */
    private static ResponseEntity<byte[]> image(MediaService.StoredImage image, CacheControl cache) {
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(image.contentType())).cacheControl(cache)
            .header("X-Content-Type-Options", "nosniff")
            .header("Content-Security-Policy", "default-src 'none'; sandbox")
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"image." + image.extension() + "\"")
            .body(image.content());
    }
}
