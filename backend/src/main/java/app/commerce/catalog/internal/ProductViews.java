package app.commerce.catalog.internal;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import app.commerce.shared.money.Money;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * The staff view of a product (EP-PRD-06): one query per part, never one per row. Callers check permissions; this
 * component only reads.
 */
@Component
class ProductViews {

    private static final TypeReference<Map<String, String>> LABEL = new TypeReference<>() {
    };
    private static final TypeReference<List<Attribute>> ATTRIBUTES = new TypeReference<>() {
    };

    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final ProductStore store;

    ProductViews(JdbcClient jdbc, JsonMapper json, ProductStore store) {
        this.jdbc = jdbc;
        this.json = json;
        this.store = store;
    }

    record Attribute(String name, String value) {
    }

    record TranslationView(String name, String description, List<Attribute> attributes) {
    }

    record CategoryRef(UUID id, String slug, boolean active, Map<String, String> names) {
    }

    record ValueView(UUID id, int position, Map<String, String> value) {
    }

    record OptionView(UUID id, int position, Map<String, String> name, List<ValueView> values) {
    }

    record SkuView(UUID id, String skuCode, List<UUID> optionValueIds, Money price, boolean active,
            Integer lowStockLevel, Instant updatedAt, long version) {
    }

    record MediaView(UUID id, UUID skuId, String contentType, int byteSize, int width, int height, int position,
            boolean primary, Map<String, String> altText, Instant createdAt) {
    }

    record Publication(boolean ready, List<String> missing) {
    }

    record ProductDetail(UUID id, String slug, String state, Instant publishedAt, Instant archivedAt, Instant createdAt,
            Instant updatedAt, long version, Map<String, TranslationView> translations, List<String> missingContent,
            List<CategoryRef> categories, List<OptionView> options, List<SkuView> skus, List<MediaView> media,
            Publication publication) {
    }

    @Transactional(readOnly = true)
    public ProductDetail detail(UUID id) {
        ProductStore.ProductRow row = store.find(id);
        PublicationRules.Facts facts = store.facts(id);
        List<String> missing = PublicationRules.missing(facts);
        boolean ready = missing.isEmpty() && !row.published() && !ProductStore.ARCHIVED.equals(row.state());
        return new ProductDetail(row.id(), row.slug(), row.state(), row.publishedAt(), row.archivedAt(),
                row.createdAt(), row.updatedAt(), row.version(), translations(id),
                PublicationRules.missingContent(facts), categories(id), options(id), skus(id), media(id),
                new Publication(ready, missing));
    }

    Map<String, TranslationView> translations(UUID productId) {
        Map<String, TranslationView> result = new LinkedHashMap<>();
        CatalogText.LOCALES.forEach(locale -> result.put(locale, null));
        jdbc.sql("select locale, name, description, attributes::text as attributes from product_translation"
                + " where product_id = :id").param("id", productId)
            .query((rs, n) -> result.put(rs.getString("locale"), new TranslationView(rs.getString("name"),
                    rs.getString("description"), attributes(rs.getString("attributes")))))
            .list();
        return result;
    }

    List<Attribute> attributes(String text) {
        return text == null ? List.of() : json.readValue(text, ATTRIBUTES);
    }

    Map<String, String> label(String text) {
        return text == null ? Map.of() : json.readValue(text, LABEL);
    }

    private List<CategoryRef> categories(UUID productId) {
        record Line(UUID id, String slug, boolean active, String locale, String name) {
        }
        List<Line> lines = jdbc.sql("""
                select c.id, c.slug, c.is_active, t.locale, t.name
                from product_category pc join category c on c.id = pc.category_id
                left join category_translation t on t.category_id = c.id
                where pc.product_id = :id order by c.slug, t.locale""").param("id", productId)
            .query((rs, n) -> new Line(rs.getObject("id", UUID.class), rs.getString("slug"), rs.getBoolean("is_active"),
                    rs.getString("locale"), rs.getString("name")))
            .list();
        Map<UUID, CategoryRef> result = new LinkedHashMap<>();
        for (Line line : lines) {
            CategoryRef ref = result.computeIfAbsent(line.id(),
                    k -> new CategoryRef(line.id(), line.slug(), line.active(), new LinkedHashMap<>()));
            if (line.locale() != null) {
                ref.names().put(line.locale(), line.name());
            }
        }
        return List.copyOf(result.values());
    }

    List<OptionView> options(UUID productId) {
        Map<UUID, List<ValueView>> values = new HashMap<>();
        jdbc.sql("""
                select v.id, v.option_id, v.position, v.value::text as value from product_option_value v
                join product_option o on o.id = v.option_id where o.product_id = :id order by v.position, v.id""")
            .param("id", productId)
            .query((rs, n) -> values.computeIfAbsent(rs.getObject("option_id", UUID.class), k -> new ArrayList<>())
                .add(new ValueView(rs.getObject("id", UUID.class), rs.getInt("position"), label(rs.getString("value")))))
            .list();
        return jdbc.sql("select id, position, name::text as name from product_option where product_id = :id"
                + " order by position, id").param("id", productId)
            .query((rs, n) -> {
                UUID oid = rs.getObject("id", UUID.class);
                return new OptionView(oid, rs.getInt("position"), label(rs.getString("name")),
                        values.getOrDefault(oid, List.of()));
            }).list();
    }

    List<SkuView> skus(UUID productId) {
        Map<UUID, List<UUID>> values = new HashMap<>();
        jdbc.sql("""
                select sv.sku_id, sv.option_value_id from sku_option_value sv join sku s on s.id = sv.sku_id
                join product_option_value v on v.id = sv.option_value_id join product_option o on o.id = v.option_id
                where s.product_id = :id order by o.position, o.id""").param("id", productId)
            .query((rs, n) -> values.computeIfAbsent(rs.getObject("sku_id", UUID.class), k -> new ArrayList<>())
                .add(rs.getObject("option_value_id", UUID.class)))
            .list();
        return jdbc.sql("select * from sku where product_id = :id order by created_at, id").param("id", productId)
            .query((rs, n) -> {
                UUID sid = rs.getObject("id", UUID.class);
                BigDecimal price = rs.getBigDecimal("price_amount");
                Integer low = (Integer) rs.getObject("low_stock_level");
                return new SkuView(sid, rs.getString("sku_code"), values.getOrDefault(sid, List.of()),
                        Money.of(price, rs.getString("price_currency")), rs.getBoolean("is_active"), low,
                        rs.getTimestamp("updated_at").toInstant(), rs.getLong("version"));
            }).list();
    }

    List<MediaView> media(UUID productId) {
        List<MediaView> rows = jdbc.sql("""
                select id, sku_id, content_type, byte_size, width, height, position, alt_text::text as alt_text,
                       created_at
                from product_media where product_id = :id order by position, created_at, id""").param("id", productId)
            .query((rs, n) -> new MediaView(rs.getObject("id", UUID.class), rs.getObject("sku_id", UUID.class),
                    rs.getString("content_type"), rs.getInt("byte_size"), rs.getInt("width"), rs.getInt("height"),
                    rs.getInt("position"), n == 0, label(rs.getString("alt_text")),
                    rs.getTimestamp("created_at").toInstant()))
            .list();
        return rows;
    }
}
