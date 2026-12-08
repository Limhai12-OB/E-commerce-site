package app.commerce.catalog.internal;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import app.commerce.catalog.StockIndicator;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.money.Money;
import app.commerce.shared.web.FieldErrors;
import app.commerce.shared.web.PageResponse;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

/**
 * The storefront's view of the catalog (EP-CAT-01, EP-PRD-01, EP-PRD-02; FR-STO-001 to FR-STO-004). Only published
 * products, active and visible categories, and active priced SKUs are shown. Staff-only data never appears: no SKU
 * codes, no stock quantities, no audit or internal identifiers beyond what the storefront needs. A missing translation
 * is reported as {@code null} with {@code translationMissing: true}, never replaced by the other language (FR-LOC-004).
 */
@Service
class PublicCatalogService {

    static final int MAX_ATTRIBUTE_FILTERS = 5;
    static final int MAX_QUERY_LENGTH = 100;

    private final JdbcClient jdbc;
    private final ProductViews views;
    private final ObjectProvider<StockIndicator> stock;
    private final JsonMapper json;

    PublicCatalogService(JdbcClient jdbc, ProductViews views, ObjectProvider<StockIndicator> stock, JsonMapper json) {
        this.jdbc = jdbc;
        this.json = json;
        this.views = views;
        this.stock = stock;
    }

    enum Availability {
        IN_STOCK, OUT_OF_STOCK
    }

    record PublicCategory(UUID id, String slug, String name, boolean translationMissing, List<PublicCategory> children) {
    }

    record ImageRef(UUID id, int width, int height, String altText) {
    }

    record ProductCard(UUID id, String slug, String name, boolean translationMissing, ImageRef image, Money priceFrom,
            Money priceTo, Availability availability) {
    }

    record OptionValue(UUID id, String value) {
    }

    record Option(UUID id, String name, List<OptionValue> values) {
    }

    record PublicSku(UUID id, List<UUID> optionValueIds, Money price, Availability availability) {
    }

    record CategoryRef(String slug, String name, boolean translationMissing) {
    }

    record Attribute(String name, String value) {
    }

    record ProductPage(UUID id, String slug, String locale, String name, String description, boolean translationMissing,
            List<Attribute> attributes, List<CategoryRef> categories, List<Option> options, List<PublicSku> skus,
            List<ImageRef> images, Money priceFrom, Money priceTo, Availability availability, Instant publishedAt) {
    }

    static String locale(String value) {
        if (value == null || value.isBlank()) {
            return "km";
        }
        if (!CatalogText.LOCALES.contains(value)) {
            throw FieldErrors.invalid("locale", "UNSUPPORTED_LOCALE", "The locale is km or en.");
        }
        return value;
    }

    // ---- categories (EP-CAT-01) --------------------------------------------------------------------------------

    /** Active, visible categories whose ancestors are all active and visible, in display order. */
    @Transactional(readOnly = true)
    public List<PublicCategory> categories(String localeInput) {
        String locale = locale(localeInput);
        record Row(UUID id, UUID parentId, String slug, String name) {
        }
        List<Row> rows = jdbc.sql("""
                with recursive shown as (
                    select c.id, c.parent_id, c.slug, c.position from category c
                    where c.parent_id is null and c.is_active and c.is_visible
                    union all
                    select c.id, c.parent_id, c.slug, c.position from category c join shown s on c.parent_id = s.id
                    where c.is_active and c.is_visible)
                select s.id, s.parent_id, s.slug, t.name from shown s
                left join category_translation t on t.category_id = s.id and t.locale = :locale
                order by s.position, s.slug""").param("locale", locale)
            .query((rs, n) -> new Row(rs.getObject("id", UUID.class), rs.getObject("parent_id", UUID.class),
                    rs.getString("slug"), rs.getString("name")))
            .list();
        Map<UUID, List<Row>> byParent = new HashMap<>();
        rows.forEach(r -> byParent.computeIfAbsent(r.parentId(), k -> new ArrayList<>()).add(r));
        return tree(byParent, null, Row::id, Row::slug, Row::name);
    }

    private static <R> List<PublicCategory> tree(Map<UUID, List<R>> byParent, UUID parent,
            java.util.function.Function<R, UUID> id, java.util.function.Function<R, String> slug,
            java.util.function.Function<R, String> name) {
        List<PublicCategory> result = new ArrayList<>();
        for (R row : byParent.getOrDefault(parent, List.of())) {
            result.add(new PublicCategory(id.apply(row), slug.apply(row), name.apply(row), name.apply(row) == null,
                    tree(byParent, id.apply(row), id, slug, name)));
        }
        return result;
    }

    // ---- listing and search (EP-PRD-01) ------------------------------------------------------------------------

    enum Sort {
        RELEVANCE, NEWEST, PRICE_ASC, PRICE_DESC, NAME_ASC;

        static Sort parse(String value, boolean hasQuery) {
            if (value == null || value.isBlank()) {
                return hasQuery ? RELEVANCE : NEWEST;
            }
            return switch (value.replace(" ", "")) {
                case "relevance" -> RELEVANCE;
                case "newest" -> NEWEST;
                case "price,asc" -> PRICE_ASC;
                case "price,desc" -> PRICE_DESC;
                case "name,asc" -> NAME_ASC;
                default -> throw FieldErrors.invalid("sort", "UNSUPPORTED_SORT",
                        "Sort by relevance, newest, price,asc, price,desc, or name,asc.");
            };
        }
    }

    record ListingQuery(String locale, String q, String category, String minPrice, String maxPrice,
            List<String> attributes, String sort, int page, int size) {
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductCard> products(ListingQuery input) {
        String locale = locale(input.locale());
        String q = input.q() == null ? null : CatalogText.optional("q", input.q(), MAX_QUERY_LENGTH);
        Sort sort = Sort.parse(input.sort(), q != null);
        if (sort == Sort.RELEVANCE && q == null) {
            sort = Sort.NEWEST;
        }
        Map<String, Object> params = new HashMap<>();
        params.put("locale", locale);
        StringBuilder joins = new StringBuilder();
        StringBuilder where = new StringBuilder("p.state = 'PUBLISHED' and price.price_from is not null");
        if (q != null) {
            // ADR-011: full-text on name and description with the 'simple' configuration, plus trigram similarity on
            // names for misspellings and partial words; both languages are searched.
            joins.append("""
                     join lateral (
                        select max(ts_rank(x.search_text, plainto_tsquery('simple', :q)) + similarity(x.name, :q))
                            as rank
                        from product_translation x where x.product_id = p.id
                        and (x.search_text @@ plainto_tsquery('simple', :q) or x.name % :q or x.name ilike :like)
                    ) r on r.rank is not null""");
            params.put("q", q);
            params.put("like", "%" + CategoryService.like(q) + "%");
        }
        if (input.category() != null && !input.category().isBlank()) {
            where.append(" ").append("""
                    and exists (
                        with recursive tree as (
                            select id from category where slug = :category and is_active and is_visible
                            union all
                            select c.id from category c join tree t on c.parent_id = t.id
                            where c.is_active and c.is_visible)
                        select 1 from product_category pc join tree t on t.id = pc.category_id
                        where pc.product_id = p.id)""");
            params.put("category", input.category().strip().toLowerCase(java.util.Locale.ROOT));
        }
        if (input.minPrice() != null && !input.minPrice().isBlank()) {
            where.append(" and price.price_to >= :min");
            params.put("min", Money.parse("minPrice", input.minPrice()));
        }
        if (input.maxPrice() != null && !input.maxPrice().isBlank()) {
            where.append(" and price.price_from <= :max");
            params.put("max", Money.parse("maxPrice", input.maxPrice()));
        }
        List<String> attributes = input.attributes() == null ? List.of() : input.attributes();
        if (attributes.size() > MAX_ATTRIBUTE_FILTERS) {
            throw FieldErrors.invalid("attribute", "TOO_MANY", "At most " + MAX_ATTRIBUTE_FILTERS + " filters.");
        }
        for (int i = 0; i < attributes.size(); i++) {
            String filter = attributes.get(i);
            int colon = filter == null ? -1 : filter.indexOf(':');
            if (colon <= 0 || colon == filter.length() - 1) {
                throw FieldErrors.invalid("attribute", "INVALID_FILTER", "Attribute filters are name:value.");
            }
            String name = CatalogText.required("attribute", filter.substring(0, colon), CatalogText.LABEL_MAX);
            String value = CatalogText.required("attribute", filter.substring(colon + 1), 500);
            // Characteristics are matched exactly (containment uses the jsonb_path_ops index).
            where.append(" and t.attributes @> cast(:attr").append(i).append(" as jsonb)");
            params.put("attr" + i, json.writeValueAsString(List.of(Map.of("name", name, "value", value))));
        }
        if (!attributes.isEmpty()) {
            where.append(" and t.product_id is not null");
        }
        String from = """
                 from product p
                left join product_translation t on t.product_id = p.id and t.locale = :locale
                join lateral (
                    select min(price_amount) as price_from, max(price_amount) as price_to from sku s
                    where s.product_id = p.id and s.is_active and s.price_amount is not null) price on true
                """ + joins + " where " + where;
        long total = jdbc.sql("select count(*)" + from).params(params).query(Long.class).single();
        String order = switch (sort) {
            case RELEVANCE -> "r.rank desc, p.published_at desc, p.id";
            case NEWEST -> "p.published_at desc, p.id";
            case PRICE_ASC -> "price.price_from asc, p.id";
            case PRICE_DESC -> "price.price_from desc, p.id";
            case NAME_ASC -> "t.name asc nulls last, p.id";
        };
        params.put("limit", input.size());
        params.put("offset", (long) input.page() * input.size());
        record Row(UUID id, String slug, String name, BigDecimal from, BigDecimal to) {
        }
        List<Row> rows = jdbc.sql("select p.id, p.slug, t.name, price.price_from, price.price_to" + from + " order by "
                + order + " limit :limit offset :offset").params(params)
            .query((rs, n) -> new Row(rs.getObject("id", UUID.class), rs.getString("slug"), rs.getString("name"),
                    rs.getBigDecimal("price_from"), rs.getBigDecimal("price_to")))
            .list();
        List<UUID> ids = rows.stream().map(Row::id).toList();
        Map<UUID, ImageRef> images = primaryImages(ids, locale);
        Map<UUID, Availability> availability = productAvailability(ids);
        List<ProductCard> items = rows.stream()
            .map(r -> new ProductCard(r.id(), r.slug(), r.name(), r.name() == null, images.get(r.id()),
                    Money.usd(r.from()), Money.usd(r.to()), availability.getOrDefault(r.id(), Availability.OUT_OF_STOCK)))
            .toList();
        return PageResponse.of(items, input.page(), input.size(), total);
    }

    // ---- product page (EP-PRD-02) ------------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public ProductPage product(String slug, String localeInput) {
        String locale = locale(localeInput);
        record Row(UUID id, String slug, Instant publishedAt) {
        }
        Row product = jdbc.sql("select id, slug, published_at from product where slug = :slug and state = 'PUBLISHED'")
            .param("slug", slug == null ? "" : slug.toLowerCase(java.util.Locale.ROOT))
            .query((rs, n) -> new Row(rs.getObject("id", UUID.class), rs.getString("slug"),
                    rs.getTimestamp("published_at").toInstant()))
            .optional()
            .orElseThrow(() -> new ProblemException(HttpStatus.NOT_FOUND, ProblemCodes.NOT_FOUND,
                    "The product does not exist."));
        ProductViews.TranslationView text = views.translations(product.id()).get(locale);
        List<CategoryRef> categories = jdbc.sql("""
                select c.slug, t.name from product_category pc join category c on c.id = pc.category_id
                left join category_translation t on t.category_id = c.id and t.locale = :locale
                where pc.product_id = :id and c.is_active and c.is_visible order by c.position, c.slug""")
            .param("locale", locale).param("id", product.id())
            .query((rs, n) -> new CategoryRef(rs.getString("slug"), rs.getString("name"), rs.getString("name") == null))
            .list();
        List<Option> options = views.options(product.id()).stream()
            .map(o -> new Option(o.id(), o.name().get(locale),
                    o.values().stream().map(v -> new OptionValue(v.id(), v.value().get(locale))).toList()))
            .toList();
        List<ProductViews.SkuView> offered = views.skus(product.id()).stream()
            .filter(s -> s.active() && s.price() != null).toList();
        Set<UUID> inStock = available(offered.stream().map(ProductViews.SkuView::id).toList());
        List<PublicSku> skus = offered.stream()
            .map(s -> new PublicSku(s.id(), s.optionValueIds(), s.price(),
                    inStock.contains(s.id()) ? Availability.IN_STOCK : Availability.OUT_OF_STOCK))
            .toList();
        List<ImageRef> images = views.media(product.id()).stream()
            .map(m -> new ImageRef(m.id(), m.width(), m.height(), m.altText().get(locale))).toList();
        BigDecimal from = offered.stream().map(s -> new BigDecimal(s.price().amount())).min(BigDecimal::compareTo)
            .orElse(null);
        BigDecimal to = offered.stream().map(s -> new BigDecimal(s.price().amount())).max(BigDecimal::compareTo)
            .orElse(null);
        List<Attribute> attributes = text == null ? List.of()
                : text.attributes().stream().map(a -> new Attribute(a.name(), a.value())).toList();
        return new ProductPage(product.id(), product.slug(), locale, text == null ? null : text.name(),
                text == null ? null : text.description(), text == null, attributes, categories, options, skus, images,
                Money.usd(from), Money.usd(to), inStock.isEmpty() ? Availability.OUT_OF_STOCK : Availability.IN_STOCK,
                product.publishedAt());
    }

    // ---- helpers -----------------------------------------------------------------------------------------------

    private Map<UUID, ImageRef> primaryImages(List<UUID> productIds, String locale) {
        Map<UUID, ImageRef> result = new HashMap<>();
        if (productIds.isEmpty()) {
            return result;
        }
        jdbc.sql("""
                select distinct on (product_id) product_id, id, width, height, alt_text ->> :locale as alt
                from product_media where product_id = any(:ids) order by product_id, position, created_at, id""")
            .param("locale", locale).param("ids", productIds.toArray(UUID[]::new))
            .query((rs, n) -> result.put(rs.getObject("product_id", UUID.class), new ImageRef(rs.getObject("id",
                    UUID.class), rs.getInt("width"), rs.getInt("height"), rs.getString("alt"))))
            .list();
        return result;
    }

    private Map<UUID, Availability> productAvailability(List<UUID> productIds) {
        Map<UUID, Availability> result = new HashMap<>();
        if (productIds.isEmpty()) {
            return result;
        }
        Map<UUID, UUID> productOfSku = new LinkedHashMap<>();
        jdbc.sql("""
                select id, product_id from sku where product_id = any(:ids) and is_active and price_amount is not null""")
            .param("ids", productIds.toArray(UUID[]::new))
            .query((rs, n) -> productOfSku.put(rs.getObject("id", UUID.class), rs.getObject("product_id", UUID.class)))
            .list();
        for (UUID sku : available(productOfSku.keySet())) {
            result.put(productOfSku.get(sku), Availability.IN_STOCK);
        }
        return result;
    }

    private Set<UUID> available(Collection<UUID> skuIds) {
        StockIndicator indicator = stock.getIfAvailable();
        return indicator == null || skuIds.isEmpty() ? Set.of() : indicator.available(skuIds);
    }
}
