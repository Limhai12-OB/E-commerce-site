package app.commerce.catalog.internal;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.catalog.CatalogCodes;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.web.FieldErrors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Product images (FR-CAT-008, NFR-SEC-021, AC-SEC-020). The object is stored before its database row; if the
 * transaction then rolls back, the object is deleted again, and anything left over (a crash between the two) is
 * removed by the orphan clean-up after a grace period (MODULE_DESIGN.md Section 4.7). The first image by position is
 * the primary image. Removing the last image of a published product is refused.
 */
@Service
class MediaService {

    private static final Logger log = LoggerFactory.getLogger(MediaService.class);

    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final AuditLog audit;
    private final Clock clock;
    private final ProductStore store;
    private final ProductViews views;
    private final ObjectProvider<MediaStorage> storage;
    private final MediaProperties properties;
    private final ImageInspector inspector;

    MediaService(JdbcClient jdbc, JsonMapper json, AuditLog audit, Clock clock, ProductStore store, ProductViews views,
            ObjectProvider<MediaStorage> storage, MediaProperties properties) {
        this.jdbc = jdbc;
        this.json = json;
        this.audit = audit;
        this.clock = clock;
        this.store = store;
        this.views = views;
        this.storage = storage;
        this.properties = properties;
        this.inspector = new ImageInspector(properties.maxDimension(), properties.maxPixels());
    }

    record StoredImage(byte[] content, String contentType, String extension) {
    }

    private record MediaRow(UUID id, UUID productId, UUID skuId, String storageKey, String contentType, int position,
            Map<String, String> altText) {
    }

    // ---- upload (EP-MED-01) ------------------------------------------------------------------------------------

    @PreAuthorize("hasAuthority('CATALOG_MANAGE')")
    @Transactional
    public ProductViews.MediaView upload(UUID productId, MultipartFile file, UUID skuId, String altKm, String altEn) {
        UUID actor = CurrentPrincipal.staffId();
        MediaStorage target = storage();
        if (file == null || file.isEmpty()) {
            throw FieldErrors.invalid("file", "REQUIRED", "An image file is required.");
        }
        if (file.getSize() > properties.maxUploadSize().toBytes()) {
            throw new ProblemException(HttpStatus.CONTENT_TOO_LARGE, ProblemCodes.PAYLOAD_TOO_LARGE,
                    "The image is larger than " + properties.maxUploadSize().toMegabytes() + " MB.");
        }
        Map<String, String> alt = new LinkedHashMap<>();
        if (altKm != null) {
            alt.put("km", altKm);
        }
        if (altEn != null) {
            alt.put("en", altEn);
        }
        alt = CatalogText.altText("altText", alt);
        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException e) {
            throw FieldErrors.invalid("file", "UNREADABLE", "The file could not be read.");
        }
        ImageInspector.Inspected image = inspector.inspect(content);

        ProductStore.ProductRow product = store.lock(productId);
        ProductStore.requireNotArchived(product);
        requireSkuOfProduct(skuId, productId);
        int position = jdbc.sql("select coalesce(max(position) + 1, 0) from product_media where product_id = :p")
            .param("p", productId).query(Integer.class).single();
        UUID mediaId = UUID.randomUUID();
        String key = "products/" + productId + "/" + mediaId + "." + image.extension();
        target.put(key, content);
        afterRollback(() -> target.delete(key));
        jdbc.sql("""
                insert into product_media (id, product_id, sku_id, storage_key, content_type, byte_size, width, height,
                    position, alt_text, created_by)
                values (:id, :product, :sku, :key, :type, :size, :width, :height, :position, cast(:alt as jsonb), :actor)""")
            .param("id", mediaId).param("product", productId).param("sku", skuId).param("key", key)
            .param("type", image.contentType()).param("size", content.length).param("width", image.width())
            .param("height", image.height()).param("position", position).param("alt", json.writeValueAsString(alt))
            .param("actor", actor).update();
        store.touch(productId);
        Map<String, Object> next = new LinkedHashMap<>();
        next.put("productId", productId.toString());
        next.put("contentType", image.contentType());
        next.put("byteSize", content.length);
        next.put("width", image.width());
        next.put("height", image.height());
        next.put("position", position);
        next.put("skuId", skuId == null ? null : skuId.toString());
        audit.record(AuditEntry.staff(actor, "MEDIA_UPLOADED").resource("PRODUCT_MEDIA", mediaId).next(next).build());
        return view(productId, mediaId);
    }

    // ---- update (EP-MED-02, JSON merge patch) ------------------------------------------------------------------

    @PreAuthorize("hasAuthority('CATALOG_MANAGE')")
    @Transactional
    public ProductViews.MediaView update(UUID mediaId, JsonNode body) {
        UUID actor = CurrentPrincipal.staffId();
        if (body == null || !body.isObject()) {
            throw FieldErrors.invalid("", "INVALID", "A JSON object is expected.");
        }
        for (String name : body.propertyNames()) {
            if (!List.of("altText", "position", "skuId").contains(name)) {
                throw FieldErrors.invalid(name, "UNKNOWN_FIELD", "Only altText, position, and skuId can be changed.");
            }
        }
        MediaRow before = find(mediaId);
        ProductStore.ProductRow product = store.lock(before.productId());
        ProductStore.requireNotArchived(product);
        MediaRow media = find(mediaId);
        Map<String, Object> previous = new LinkedHashMap<>();
        Map<String, Object> next = new LinkedHashMap<>();
        if (body.has("altText")) {
            Map<String, String> input = new LinkedHashMap<>();
            JsonNode alt = body.get("altText");
            if (!alt.isObject()) {
                throw FieldErrors.invalid("altText", "INVALID_TYPE", "altText is an object with km and en.");
            }
            for (String locale : alt.propertyNames()) {
                if (!alt.get(locale).isString() && !alt.get(locale).isNull()) {
                    throw FieldErrors.invalid("altText." + locale, "INVALID_TYPE", "Text is expected.");
                }
                input.put(locale, alt.get(locale).isNull() ? null : alt.get(locale).asString());
            }
            Map<String, String> merged = new LinkedHashMap<>(media.altText());
            Map<String, String> cleaned = CatalogText.altText("altText", input);
            input.keySet().forEach(merged::remove);
            merged.putAll(cleaned);
            jdbc.sql("update product_media set alt_text = cast(:alt as jsonb) where id = :id")
                .param("alt", json.writeValueAsString(merged)).param("id", mediaId).update();
            previous.put("altText", media.altText());
            next.put("altText", merged);
        }
        if (body.has("skuId")) {
            JsonNode value = body.get("skuId");
            UUID skuId;
            try {
                skuId = value.isNull() ? null : UUID.fromString(value.asString());
            } catch (IllegalArgumentException e) {
                throw FieldErrors.invalid("skuId", "INVALID_TYPE", "skuId is an identifier or null.");
            }
            requireSkuOfProduct(skuId, media.productId());
            jdbc.sql("update product_media set sku_id = :sku where id = :id").param("sku", skuId).param("id", mediaId)
                .update();
            previous.put("skuId", media.skuId() == null ? null : media.skuId().toString());
            next.put("skuId", skuId == null ? null : skuId.toString());
        }
        if (body.has("position")) {
            if (!body.get("position").isInt() || body.get("position").asInt() < 0) {
                throw FieldErrors.invalid("position", "OUT_OF_RANGE", "position is a whole number from 0.");
            }
            List<UUID> order = new ArrayList<>(jdbc.sql(
                    "select id from product_media where product_id = :p order by position, created_at, id")
                .param("p", media.productId()).query(UUID.class).list());
            int from = order.indexOf(mediaId);
            order.remove(mediaId);
            int to = Math.min(body.get("position").asInt(), order.size());
            order.add(to, mediaId);
            for (int i = 0; i < order.size(); i++) {
                jdbc.sql("update product_media set position = :position where id = :id").param("position", i)
                    .param("id", order.get(i)).update();
            }
            previous.put("position", from);
            next.put("position", to);
        }
        CategoryService.changedOnly(previous, next);
        if (!next.isEmpty()) {
            store.touch(media.productId());
            audit.record(AuditEntry.staff(actor, "MEDIA_UPDATED").resource("PRODUCT_MEDIA", mediaId)
                .previous(previous).next(next).build());
        }
        return view(media.productId(), mediaId);
    }

    // ---- removal (EP-MED-03) -----------------------------------------------------------------------------------

    @PreAuthorize("hasAuthority('CATALOG_MANAGE')")
    @Transactional
    public void remove(UUID mediaId) {
        UUID actor = CurrentPrincipal.staffId();
        MediaRow before = find(mediaId);
        ProductStore.ProductRow product = store.lock(before.productId());
        ProductStore.requireNotArchived(product);
        MediaRow media = find(mediaId);
        long images = jdbc.sql("select count(*) from product_media where product_id = :p")
            .param("p", media.productId()).query(Long.class).single();
        if (product.published() && images <= 1) {
            throw new ProblemException(HttpStatus.CONFLICT, CatalogCodes.LAST_IMAGE,
                    "The last image of a published product cannot be removed.");
        }
        jdbc.sql("delete from product_media where id = :id").param("id", mediaId).update();
        jdbc.sql("""
                update product_media m set position = o.n from (
                    select id, row_number() over (order by position, created_at, id) - 1 as n
                    from product_media where product_id = :p) o
                where m.id = o.id and m.position <> o.n""").param("p", media.productId()).update();
        store.touch(media.productId());
        audit.record(AuditEntry.staff(actor, "MEDIA_REMOVED").resource("PRODUCT_MEDIA", mediaId)
            .previous(Map.of("productId", media.productId().toString(), "position", media.position())).build());
        MediaStorage target = storage.getIfAvailable();
        if (target != null) {
            afterCommit(() -> target.delete(media.storageKey()));
        }
    }

    // ---- content -----------------------------------------------------------------------------------------------

    /** Staff preview of any image (Task 15A addition). */
    @PreAuthorize("hasAuthority('CATALOG_MANAGE')")
    @Transactional(readOnly = true)
    public StoredImage content(UUID mediaId) {
        return load(find(mediaId));
    }

    /**
     * EP-MED-04: the original for the storefront image optimizer, which re-encodes it (metadata removed) before anyone
     * sees it. Only images of published products are served, so the endpoint reveals nothing the storefront does not
     * show even if it were reached from outside the private network.
     */
    @Transactional(readOnly = true)
    public StoredImage publishedOriginal(UUID mediaId) {
        MediaRow media = jdbc.sql("""
                select m.* from product_media m join product p on p.id = m.product_id
                where m.id = :id and p.state = 'PUBLISHED'""").param("id", mediaId).query(this::row).optional()
            .orElseThrow(MediaService::notFound);
        return load(media);
    }

    private StoredImage load(MediaRow media) {
        byte[] content = storage().read(media.storageKey()).orElseThrow(() -> {
            log.error("Stored image is missing for media {}", media.id());
            return notFound();
        });
        String extension = media.storageKey().substring(media.storageKey().lastIndexOf('.') + 1);
        return new StoredImage(content, media.contentType(), extension);
    }

    // ---- orphan clean-up ---------------------------------------------------------------------------------------

    /** Deletes stored objects that no row refers to, once they are older than the grace period. */
    @Scheduled(fixedDelayString = "${app.media.orphan-cleanup-interval:PT6H}", initialDelayString = "PT10M")
    public int purgeOrphans() {
        MediaStorage target = storage.getIfAvailable();
        if (target == null) {
            return 0;
        }
        List<String> candidates = target.keysOlderThan(clock.instant().minus(properties.orphanGrace()));
        if (candidates.isEmpty()) {
            return 0;
        }
        List<String> referenced = jdbc.sql("select storage_key from product_media where storage_key = any(:keys)")
            .param("keys", candidates.toArray(String[]::new)).query(String.class).list();
        int deleted = 0;
        for (String key : candidates) {
            if (!referenced.contains(key)) {
                target.delete(key);
                deleted++;
            }
        }
        if (deleted > 0) {
            log.info("Removed {} orphaned media objects", deleted);
        }
        return deleted;
    }

    // ---- helpers -----------------------------------------------------------------------------------------------

    private MediaStorage storage() {
        MediaStorage target = storage.getIfAvailable();
        if (target == null) {
            throw new ProblemException(HttpStatus.SERVICE_UNAVAILABLE, CatalogCodes.STORAGE_NOT_CONFIGURED,
                    "Image storage is not configured.");
        }
        return target;
    }

    private void requireSkuOfProduct(UUID skuId, UUID productId) {
        if (skuId != null && !jdbc.sql("select exists (select 1 from sku where id = :s and product_id = :p)")
            .param("s", skuId).param("p", productId).query(Boolean.class).single()) {
            throw FieldErrors.invalid("skuId", "UNKNOWN", "The SKU does not belong to this product.");
        }
    }

    private ProductViews.MediaView view(UUID productId, UUID mediaId) {
        return views.media(productId).stream().filter(m -> m.id().equals(mediaId)).findFirst()
            .orElseThrow(MediaService::notFound);
    }

    private MediaRow find(UUID id) {
        return jdbc.sql("select * from product_media where id = :id").param("id", id).query(this::row).optional()
            .orElseThrow(MediaService::notFound);
    }

    private MediaRow row(java.sql.ResultSet rs, int n) throws java.sql.SQLException {
        return new MediaRow(rs.getObject("id", UUID.class), rs.getObject("product_id", UUID.class),
                rs.getObject("sku_id", UUID.class), rs.getString("storage_key"), rs.getString("content_type"),
                rs.getInt("position"), views.label(rs.getString("alt_text")));
    }

    private static void afterRollback(Runnable action) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != STATUS_COMMITTED) {
                    try {
                        action.run();
                    } catch (RuntimeException e) {
                        log.warn("Stored image could not be removed after a failed upload; the clean-up will retry");
                    }
                }
            }
        });
    }

    private static void afterCommit(Runnable action) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    action.run();
                } catch (RuntimeException e) {
                    log.warn("Removed image could not be deleted from storage; the clean-up will retry");
                }
            }
        });
    }

    static ProblemException notFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, ProblemCodes.NOT_FOUND, "The image does not exist.");
    }

    Instant now() {
        return clock.instant();
    }
}
