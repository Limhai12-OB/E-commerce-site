package app.commerce.catalog.internal;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * Row access shared by the product, SKU, and media services. Lock order inside the catalog: the product row first, then
 * its SKUs or media, so that concurrent edits of one product serialize on the product row (MODULE_DESIGN.md
 * Section 4.7: "one transaction with optimistic locking on the product version").
 */
@Component
class ProductStore {

    static final String DRAFT = "DRAFT";
    static final String PUBLISHED = "PUBLISHED";
    static final String WITHDRAWN = "WITHDRAWN";
    static final String ARCHIVED = "ARCHIVED";

    private final JdbcClient jdbc;
    private final Clock clock;

    ProductStore(JdbcClient jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    record ProductRow(UUID id, String slug, String state, Instant publishedAt, Instant archivedAt, UUID createdBy,
            Instant createdAt, Instant updatedAt, long version) {

        static ProductRow map(ResultSet rs, int n) throws SQLException {
            return new ProductRow(rs.getObject("id", UUID.class), rs.getString("slug"), rs.getString("state"),
                    instant(rs, "published_at"), instant(rs, "archived_at"), rs.getObject("created_by", UUID.class),
                    rs.getTimestamp("created_at").toInstant(), rs.getTimestamp("updated_at").toInstant(),
                    rs.getLong("version"));
        }

        boolean published() {
            return PUBLISHED.equals(state);
        }
    }

    ProductRow find(UUID id) {
        return jdbc.sql("select * from product where id = :id").param("id", id).query(ProductRow::map).optional()
            .orElseThrow(ProductStore::notFound);
    }

    ProductRow lock(UUID id) {
        return jdbc.sql("select * from product where id = :id for update").param("id", id).query(ProductRow::map)
            .optional().orElseThrow(ProductStore::notFound);
    }

    /** Archived is final (SM-01): nothing about the product may change any more. */
    static void requireNotArchived(ProductRow row) {
        if (ARCHIVED.equals(row.state())) {
            throw invalidState(row.state(), "An archived product cannot be changed.");
        }
    }

    /** Records that the product aggregate changed: its version and update time move on. */
    void touch(UUID id) {
        jdbc.sql("update product set version = version + 1, updated_at = :now where id = :id")
            .param("now", Timestamp.from(clock.instant())).param("id", id).update();
    }

    PublicationRules.Facts facts(UUID id) {
        return jdbc.sql("""
                select
                    exists (select 1 from product_translation where product_id = :id and locale = 'km') as name_km,
                    exists (select 1 from product_translation where product_id = :id and locale = 'en') as name_en,
                    exists (select 1 from product_translation where product_id = :id and locale = 'km'
                            and description is not null and btrim(description) <> '') as description_km,
                    exists (select 1 from product_translation where product_id = :id and locale = 'en'
                            and description is not null and btrim(description) <> '') as description_en,
                    (select count(*) from product_category pc join category c on c.id = pc.category_id
                     where pc.product_id = :id and c.is_active) as categories,
                    (select count(*) from product_media where product_id = :id) as images,
                    (select count(*) from sku where product_id = :id and is_active) as active_skus,
                    (select count(*) from sku where product_id = :id and is_active and price_amount is null) as unpriced
                """).param("id", id)
            .query((rs, n) -> new PublicationRules.Facts(rs.getBoolean("name_km"), rs.getBoolean("name_en"),
                    rs.getBoolean("description_km"), rs.getBoolean("description_en"), rs.getInt("categories"),
                    rs.getInt("images"), rs.getInt("active_skus"), rs.getInt("unpriced")))
            .single();
    }

    /** A published product must keep meeting the publication conditions after any change (FR-CAT-006). */
    void requireStillPublishable(ProductRow row) {
        if (row.published()) {
            List<String> missing = PublicationRules.missing(facts(row.id()));
            if (!missing.isEmpty()) {
                throw notPublishable(missing, "The change would leave the published product incomplete.");
            }
        }
    }

    static ProblemException notPublishable(List<String> missing, String detail) {
        return new ProblemException(HttpStatus.UNPROCESSABLE_CONTENT,
                app.commerce.catalog.CatalogCodes.PUBLICATION_REQUIREMENTS_NOT_MET, detail, Map.of("missing", missing));
    }

    static ProblemException invalidState(String state, String detail) {
        return new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE, detail,
                Map.of("currentState", state));
    }

    static ProblemException notFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, ProblemCodes.NOT_FOUND, "The product does not exist.");
    }

    static String lower(String state) {
        return state.toLowerCase(Locale.ROOT);
    }

    static Instant instant(ResultSet rs, String column) throws SQLException {
        Timestamp value = rs.getTimestamp(column);
        return value == null ? null : value.toInstant();
    }
}
