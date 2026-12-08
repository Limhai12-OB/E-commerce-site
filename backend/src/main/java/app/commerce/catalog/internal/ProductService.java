package app.commerce.catalog.internal;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.catalog.CatalogCodes;
import app.commerce.catalog.SkuArchivalCheck;
import app.commerce.shared.ProblemException;
import app.commerce.shared.money.Money;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.web.FieldErrors;
import app.commerce.shared.web.PageResponse;
import app.commerce.shared.web.Versions;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

/**
 * Products and their lifecycle (FR-CAT-001, FR-CAT-003, FR-CAT-006, FR-CAT-007, FR-CAT-009, SM-01): Draft, Published,
 * Withdrawn, Archived. Publication requires the conditions of {@link PublicationRules}; a published product must keep
 * meeting them. Archived is final. A product is never deleted once it has history (no deletion endpoint exists).
 */
@Service
class ProductService {

    static final int SLUG_MAX = 120;
    static final int MAX_CATEGORIES = 20;
    static final int MAX_ATTRIBUTES = 50;
    static final int MAX_OPTIONS = 5;
    static final int MAX_VALUES = 100;

    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final AuditLog audit;
    private final Clock clock;
    private final ProductStore store;
    private final ProductViews views;
    private final List<SkuArchivalCheck> archivalChecks;

    ProductService(JdbcClient jdbc, JsonMapper json, AuditLog audit, Clock clock, ProductStore store,
            ProductViews views, List<SkuArchivalCheck> archivalChecks) {
        this.jdbc = jdbc;
        this.json = json;
        this.audit = audit;
        this.clock = clock;
        this.store = store;
        this.views = views;
        this.archivalChecks = archivalChecks;
    }

    record AttributeInput(String name, String value) {
    }

    record TranslationInput(String name, String description, List<AttributeInput> attributes) {
    }

    record ProductInput(String slug, Map<String, TranslationInput> translations, List<UUID> categoryIds) {
    }

    record ValueInput(UUID id, Map<String, String> value) {
    }

    record OptionInput(UUID id, Map<String, String> name, List<ValueInput> values) {
    }

    record OptionsInput(List<OptionInput> options) {
    }

    record ProductSummary(UUID id, String slug, String state, Map<String, String> names, UUID primaryMediaId,
            int skuCount, int activeSkuCount, Money priceFrom, List<String> missingContent, Instant updatedAt,
            long version) {
    }

    private record Content(String name, String description, List<ProductViews.Attribute> attributes) {
    }

    // ---- create and edit ---------------------------------------------------------------------------------------

    @PreAuthorize("hasAuthority('CATALOG_MANAGE')")
    @Transactional
    public ProductViews.ProductDetail create(ProductInput input) {
        UUID actor = CurrentPrincipal.staffId();
        Map<String, Content> content = content(input.translations());
        if (content.isEmpty()) {
            throw FieldErrors.invalid("translations", "REQUIRED", "A name in Khmer or English is required.");
        }
        List<UUID> categories = categoryIds(input.categoryIds());
        requireActiveCategories(categories);
        UUID id;
        if (input.slug() != null) {
            String slug = CatalogText.slug("slug", input.slug(), SLUG_MAX);
            id = insert(slug, actor);
        } else {
            id = insertWithDerivedSlug(content, actor);
        }
        writeContent(id, content);
        writeCategories(id, categories);
        Map<String, Object> next = new LinkedHashMap<>();
        next.put("slug", jdbc.sql("select slug from product where id = :id").param("id", id).query(String.class).single());
        next.put("state", ProductStore.DRAFT);
        next.put("names", names(content));
        next.put("categoryIds", categories.stream().map(UUID::toString).toList());
        audit.record(AuditEntry.staff(actor, "PRODUCT_CREATED").resource("PRODUCT", id).next(next).build());
        return views.detail(id);
    }

    @PreAuthorize("hasAuthority('CATALOG_MANAGE')")
    @Transactional
    public ProductViews.ProductDetail update(UUID id, long expectedVersion, ProductInput input) {
        UUID actor = CurrentPrincipal.staffId();
        Map<String, Content> content = content(input.translations());
        if (content.isEmpty()) {
            throw FieldErrors.invalid("translations", "REQUIRED", "A name in Khmer or English is required.");
        }
        List<UUID> categories = categoryIds(input.categoryIds());
        ProductStore.ProductRow row = store.lock(id);
        Versions.check(expectedVersion, row.version());
        ProductStore.requireNotArchived(row);
        String slug = input.slug() == null ? row.slug() : CatalogText.slug("slug", input.slug(), SLUG_MAX);
        Map<String, ProductViews.TranslationView> before = views.translations(id);
        Set<UUID> previousCategories = new LinkedHashSet<>(jdbc.sql(
                "select category_id from product_category where product_id = :id order by category_id")
            .param("id", id).query(UUID.class).list());
        // A retired category cannot receive new products (FR-CAT-002); existing links may stay.
        requireActiveCategories(categories.stream().filter(c -> !previousCategories.contains(c)).toList());
        try {
            jdbc.sql("update product set slug = :slug, updated_at = :now, version = version + 1 where id = :id")
                .param("slug", slug).param("now", Timestamp.from(clock.instant())).param("id", id).update();
        } catch (DuplicateKeyException e) {
            throw slugInUse();
        }
        jdbc.sql("delete from product_translation where product_id = :id").param("id", id).update();
        writeContent(id, content);
        jdbc.sql("delete from product_category where product_id = :id").param("id", id).update();
        writeCategories(id, categories);
        store.requireStillPublishable(row);

        Map<String, Object> previous = new LinkedHashMap<>();
        Map<String, Object> next = new LinkedHashMap<>();
        previous.put("slug", row.slug());
        next.put("slug", slug);
        Map<String, String> beforeNames = new LinkedHashMap<>();
        before.forEach((locale, t) -> {
            if (t != null) {
                beforeNames.put(locale, t.name());
            }
        });
        previous.put("names", beforeNames);
        next.put("names", names(content));
        previous.put("categoryIds", previousCategories.stream().map(UUID::toString).sorted().toList());
        next.put("categoryIds", categories.stream().map(UUID::toString).sorted().toList());
        List<String> changedText = new ArrayList<>();
        for (String locale : CatalogText.LOCALES) {
            ProductViews.TranslationView old = before.get(locale);
            Content now = content.get(locale);
            if (!Objects.equals(old == null ? null : old.description(), now == null ? null : now.description())) {
                changedText.add("description." + locale);
            }
            if (!Objects.equals(old == null ? List.of() : old.attributes(), now == null ? List.of() : now.attributes())) {
                changedText.add("attributes." + locale);
            }
        }
        CategoryService.changedOnly(previous, next);
        if (!changedText.isEmpty()) {
            next.put("changedText", changedText);
        }
        if (!next.isEmpty()) {
            audit.record(AuditEntry.staff(actor, "PRODUCT_UPDATED").resource("PRODUCT", id).previous(previous)
                .next(next).build());
        }
        return views.detail(id);
    }

    // ---- lifecycle (SM-01) -------------------------------------------------------------------------------------

    @PreAuthorize("hasAuthority('CATALOG_MANAGE')")
    @Transactional
    public ProductViews.ProductDetail publish(UUID id, long expectedVersion) {
        UUID actor = CurrentPrincipal.staffId();
        ProductStore.ProductRow row = store.lock(id);
        Versions.check(expectedVersion, row.version());
        if (!ProductStore.DRAFT.equals(row.state()) && !ProductStore.WITHDRAWN.equals(row.state())) {
            throw ProductStore.invalidState(row.state(),
                    "A " + ProductStore.lower(row.state()) + " product cannot be published.");
        }
        List<String> missing = PublicationRules.missing(store.facts(id));
        if (!missing.isEmpty()) {
            throw ProductStore.notPublishable(missing, "The product does not meet the publication conditions yet.");
        }
        jdbc.sql("""
                update product set state = 'PUBLISHED', published_at = coalesce(published_at, :now), updated_at = :now,
                    version = version + 1 where id = :id""")
            .param("now", Timestamp.from(clock.instant())).param("id", id).update();
        audit.record(AuditEntry.staff(actor, "PRODUCT_PUBLISHED").resource("PRODUCT", id)
            .previous(Map.of("state", row.state())).next(Map.of("state", ProductStore.PUBLISHED)).build());
        return views.detail(id);
    }

    @PreAuthorize("hasAuthority('CATALOG_MANAGE')")
    @Transactional
    public ProductViews.ProductDetail withdraw(UUID id, long expectedVersion, String reasonInput) {
        UUID actor = CurrentPrincipal.staffId();
        String reason = CatalogText.optional("reason", reasonInput, CatalogText.REASON_MAX);
        ProductStore.ProductRow row = store.lock(id);
        Versions.check(expectedVersion, row.version());
        if (!row.published()) {
            throw ProductStore.invalidState(row.state(), "Only a published product can be withdrawn from sale.");
        }
        transition(id, ProductStore.WITHDRAWN, null);
        audit.record(AuditEntry.staff(actor, "PRODUCT_WITHDRAWN").resource("PRODUCT", id)
            .previous(Map.of("state", row.state())).next(Map.of("state", ProductStore.WITHDRAWN)).reason(reason)
            .build());
        return views.detail(id);
    }

    @PreAuthorize("hasAuthority('CATALOG_MANAGE')")
    @Transactional
    public ProductViews.ProductDetail archive(UUID id, long expectedVersion, String reasonInput) {
        UUID actor = CurrentPrincipal.staffId();
        String reason = CatalogText.optional("reason", reasonInput, CatalogText.REASON_MAX);
        ProductStore.ProductRow row = store.lock(id);
        Versions.check(expectedVersion, row.version());
        if (!row.published() && !ProductStore.WITHDRAWN.equals(row.state())) {
            // SM-01: a Draft is deleted, not archived, and Archived is final.
            throw ProductStore.invalidState(row.state(),
                    "Only a published or withdrawn product can be archived.");
        }
        List<UUID> skus = jdbc.sql("select id from sku where product_id = :id").param("id", id).query(UUID.class)
            .list();
        List<String> blockers = new ArrayList<>();
        archivalChecks.forEach(check -> blockers.addAll(check.blockers(skus)));
        if (!blockers.isEmpty()) {
            throw new ProblemException(HttpStatus.CONFLICT, CatalogCodes.ARCHIVAL_BLOCKED,
                    "The product cannot be archived while its SKUs are committed to customers.",
                    Map.of("blockers", List.copyOf(new LinkedHashSet<>(blockers))));
        }
        transition(id, ProductStore.ARCHIVED, Timestamp.from(clock.instant()));
        audit.record(AuditEntry.staff(actor, "PRODUCT_ARCHIVED").resource("PRODUCT", id)
            .previous(Map.of("state", row.state())).next(Map.of("state", ProductStore.ARCHIVED)).reason(reason).build());
        return views.detail(id);
    }

    private void transition(UUID id, String state, Timestamp archivedAt) {
        jdbc.sql("""
                update product set state = :state, archived_at = :archived, updated_at = :now, version = version + 1
                where id = :id""")
            .param("state", state).param("archived", archivedAt).param("now", Timestamp.from(clock.instant()))
            .param("id", id).update();
    }

    // ---- variant options (EP-SKU-01) ---------------------------------------------------------------------------

    /**
     * Replaces the product's options and values. Labels may always change. Once SKUs exist, options can be neither
     * added nor removed (existing SKUs would no longer describe one value per option), and a value that a SKU uses
     * cannot be removed (FR-CAT-004).
     */
    @PreAuthorize("hasAuthority('CATALOG_MANAGE')")
    @Transactional
    public ProductViews.ProductDetail replaceOptions(UUID id, long expectedVersion, OptionsInput input) {
        UUID actor = CurrentPrincipal.staffId();
        List<OptionInput> options = input == null || input.options() == null ? List.of() : input.options();
        if (options.size() > MAX_OPTIONS) {
            throw FieldErrors.invalid("options", "TOO_MANY", "At most " + MAX_OPTIONS + " options are allowed.");
        }
        ProductStore.ProductRow row = store.lock(id);
        Versions.check(expectedVersion, row.version());
        ProductStore.requireNotArchived(row);
        List<ProductViews.OptionView> current = views.options(id);
        Map<UUID, ProductViews.OptionView> currentById = new HashMap<>();
        current.forEach(o -> currentById.put(o.id(), o));
        boolean hasSkus = jdbc.sql("select exists (select 1 from sku where product_id = :id)").param("id", id)
            .query(Boolean.class).single();

        Set<String> optionNames = new HashSet<>();
        Set<UUID> keptOptions = new HashSet<>();
        for (int i = 0; i < options.size(); i++) {
            OptionInput option = options.get(i);
            String field = "options[" + i + "]";
            Map<String, String> name = CatalogText.label(field + ".name", option.name());
            if (!optionNames.add(name.get("en").toLowerCase(Locale.ROOT)) | !optionNames.add("km:" + name.get("km"))) {
                throw FieldErrors.invalid(field + ".name", "DUPLICATE_LABEL", "Option names must be different.");
            }
            if (option.id() != null) {
                if (!currentById.containsKey(option.id())) {
                    throw FieldErrors.invalid(field + ".id", "UNKNOWN", "The option does not belong to this product.");
                }
                keptOptions.add(option.id());
            } else if (hasSkus) {
                throw optionsInUse("Options cannot be added once the product has SKUs.");
            }
            List<ValueInput> values = option.values() == null ? List.of() : option.values();
            if (values.isEmpty() || values.size() > MAX_VALUES) {
                throw FieldErrors.invalid(field + ".values", "OUT_OF_RANGE",
                        "Each option has between 1 and " + MAX_VALUES + " values.");
            }
            Set<String> valueNames = new HashSet<>();
            Set<UUID> knownValues = new HashSet<>();
            if (option.id() != null) {
                currentById.get(option.id()).values().forEach(v -> knownValues.add(v.id()));
            }
            for (int j = 0; j < values.size(); j++) {
                Map<String, String> value = CatalogText.label(field + ".values[" + j + "].value", values.get(j).value());
                if (!valueNames.add(value.get("en").toLowerCase(Locale.ROOT)) | !valueNames.add("km:" + value.get("km"))) {
                    throw FieldErrors.invalid(field + ".values[" + j + "].value", "DUPLICATE_LABEL",
                            "Values of one option must be different.");
                }
                UUID valueId = values.get(j).id();
                if (valueId != null && !knownValues.contains(valueId)) {
                    throw FieldErrors.invalid(field + ".values[" + j + "].id", "UNKNOWN",
                            "The value does not belong to this option.");
                }
            }
        }
        if (hasSkus && keptOptions.size() != current.size()) {
            throw optionsInUse("Options cannot be removed once the product has SKUs.");
        }
        // Values that are removed must not be used by a SKU.
        Set<UUID> keptValues = new HashSet<>();
        options.forEach(o -> (o.values() == null ? List.<ValueInput>of() : o.values()).stream()
            .map(ValueInput::id).filter(Objects::nonNull).forEach(keptValues::add));
        List<UUID> removedValues = current.stream().flatMap(o -> o.values().stream()).map(ProductViews.ValueView::id)
            .filter(v -> !keptValues.contains(v)).toList();
        if (!removedValues.isEmpty() && jdbc.sql("select exists (select 1 from sku_option_value"
                + " where option_value_id = any(:ids))").param("ids", removedValues.toArray(UUID[]::new))
            .query(Boolean.class).single()) {
            throw optionsInUse("A value that a SKU uses cannot be removed.");
        }
        if (!removedValues.isEmpty()) {
            jdbc.sql("delete from product_option_value where id = any(:ids)")
                .param("ids", removedValues.toArray(UUID[]::new)).update();
        }
        List<UUID> removedOptions = current.stream().map(ProductViews.OptionView::id)
            .filter(o -> !keptOptions.contains(o)).toList();
        if (!removedOptions.isEmpty()) {
            jdbc.sql("delete from product_option where id = any(:ids)").param("ids", removedOptions.toArray(UUID[]::new))
                .update();
        }
        for (int i = 0; i < options.size(); i++) {
            OptionInput option = options.get(i);
            String name = json.writeValueAsString(CatalogText.label("options[" + i + "].name", option.name()));
            UUID optionId = option.id();
            if (optionId == null) {
                optionId = jdbc.sql("insert into product_option (product_id, position, name)"
                        + " values (:product, :position, cast(:name as jsonb)) returning id")
                    .param("product", id).param("position", i).param("name", name).query(UUID.class).single();
            } else {
                jdbc.sql("update product_option set position = :position, name = cast(:name as jsonb) where id = :id")
                    .param("position", i).param("name", name).param("id", optionId).update();
            }
            List<ValueInput> values = option.values();
            for (int j = 0; j < values.size(); j++) {
                String value = json.writeValueAsString(CatalogText.label("value", values.get(j).value()));
                if (values.get(j).id() == null) {
                    jdbc.sql("insert into product_option_value (option_id, position, value)"
                            + " values (:option, :position, cast(:value as jsonb))")
                        .param("option", optionId).param("position", j).param("value", value).update();
                } else {
                    jdbc.sql("update product_option_value set position = :position, value = cast(:value as jsonb)"
                            + " where id = :id").param("position", j).param("value", value)
                        .param("id", values.get(j).id()).update();
                }
            }
        }
        store.touch(id);
        List<Map<String, Object>> summary = new ArrayList<>();
        options.forEach(o -> summary.add(Map.of("name", o.name().get("en"), "values",
                o.values().stream().map(v -> v.value().get("en")).toList())));
        audit.record(AuditEntry.staff(actor, "PRODUCT_OPTIONS_CHANGED").resource("PRODUCT", id)
            .next(Map.of("options", summary)).build());
        return views.detail(id);
    }

    // ---- queries -----------------------------------------------------------------------------------------------

    @PreAuthorize("hasAuthority('CATALOG_MANAGE')")
    @Transactional(readOnly = true)
    public ProductViews.ProductDetail get(UUID id) {
        return views.detail(id);
    }

    enum Sort {
        UPDATED_DESC("p.updated_at desc, p.id desc"),
        CREATED_DESC("p.created_at desc, p.id desc"),
        NAME_ASC("coalesce(en.name, km.name) asc, p.id"),
        NAME_DESC("coalesce(en.name, km.name) desc, p.id");

        final String sql;

        Sort(String sql) {
            this.sql = sql;
        }

        static Sort parse(String value) {
            if (value == null || value.isBlank()) {
                return UPDATED_DESC;
            }
            return switch (value.replace(" ", "")) {
                case "updatedAt,desc" -> UPDATED_DESC;
                case "createdAt,desc" -> CREATED_DESC;
                case "name,asc" -> NAME_ASC;
                case "name,desc" -> NAME_DESC;
                default -> throw FieldErrors.invalid("sort", "UNSUPPORTED_SORT",
                        "Sort by updatedAt,desc, createdAt,desc, name,asc, or name,desc.");
            };
        }
    }

    /** Product list (EP-PRD-04): filters by state, category, and text (names in either language or SKU code). */
    @PreAuthorize("hasAuthority('CATALOG_MANAGE')")
    @Transactional(readOnly = true)
    public PageResponse<ProductSummary> list(String state, UUID categoryId, String query, String sortInput, int page,
            int size) {
        Sort sort = Sort.parse(sortInput);
        StringBuilder where = new StringBuilder("true");
        Map<String, Object> params = new HashMap<>();
        if (state != null) {
            if (!List.of("DRAFT", "PUBLISHED", "WITHDRAWN", "ARCHIVED").contains(state)) {
                throw FieldErrors.invalid("state", "UNKNOWN", "Unknown state.");
            }
            where.append(" and p.state = :state");
            params.put("state", state);
        }
        if (categoryId != null) {
            where.append(" and exists (select 1 from product_category pc where pc.product_id = p.id"
                    + " and pc.category_id = :category)");
            params.put("category", categoryId);
        }
        if (query != null && !query.isBlank()) {
            where.append(" and (exists (select 1 from product_translation t where t.product_id = p.id"
                    + " and t.name ilike :q) or exists (select 1 from sku s where s.product_id = p.id"
                    + " and s.sku_code ilike :q) or p.slug ilike :q)");
            params.put("q", "%" + CategoryService.like(query.strip()) + "%");
        }
        String from = " from product p left join product_translation en on en.product_id = p.id and en.locale = 'en'"
                + " left join product_translation km on km.product_id = p.id and km.locale = 'km' where " + where;
        long total = jdbc.sql("select count(*)" + from).params(params).query(Long.class).single();
        params.put("limit", size);
        params.put("offset", (long) page * size);
        record Row(UUID id, String slug, String state, String nameEn, String nameKm, String descriptionEn,
                String descriptionKm, Instant updatedAt, long version) {
        }
        List<Row> rows = jdbc.sql("select p.id, p.slug, p.state, p.updated_at, p.version, en.name as name_en,"
                + " km.name as name_km, en.description as description_en, km.description as description_km" + from
                + " order by " + sort.sql + " limit :limit offset :offset").params(params)
            .query((rs, n) -> new Row(rs.getObject("id", UUID.class), rs.getString("slug"), rs.getString("state"),
                    rs.getString("name_en"), rs.getString("name_km"), rs.getString("description_en"),
                    rs.getString("description_km"), rs.getTimestamp("updated_at").toInstant(), rs.getLong("version")))
            .list();
        UUID[] ids = rows.stream().map(Row::id).toArray(UUID[]::new);
        record SkuStats(int count, int active, BigDecimal priceFrom) {
        }
        Map<UUID, SkuStats> stats = new HashMap<>();
        Map<UUID, UUID> primary = new HashMap<>();
        if (ids.length > 0) {
            jdbc.sql("""
                    select product_id, count(*) as n, count(*) filter (where is_active) as active,
                           min(price_amount) filter (where is_active) as price_from
                    from sku where product_id = any(:ids) group by product_id""").param("ids", ids)
                .query((rs, n) -> stats.put(rs.getObject("product_id", UUID.class),
                        new SkuStats(rs.getInt("n"), rs.getInt("active"), rs.getBigDecimal("price_from"))))
                .list();
            jdbc.sql("""
                    select distinct on (product_id) product_id, id from product_media where product_id = any(:ids)
                    order by product_id, position, created_at, id""").param("ids", ids)
                .query((rs, n) -> primary.put(rs.getObject("product_id", UUID.class), rs.getObject("id", UUID.class)))
                .list();
        }
        List<ProductSummary> items = rows.stream().map(r -> {
            SkuStats s = stats.getOrDefault(r.id(), new SkuStats(0, 0, null));
            Map<String, String> names = new LinkedHashMap<>();
            names.put("km", r.nameKm());
            names.put("en", r.nameEn());
            List<String> missing = PublicationRules.missingContent(new PublicationRules.Facts(r.nameKm() != null,
                    r.nameEn() != null, hasText(r.descriptionKm()), hasText(r.descriptionEn()), 1, 1, 1, 0));
            return new ProductSummary(r.id(), r.slug(), r.state(), names, primary.get(r.id()), s.count(), s.active(),
                    Money.usd(s.priceFrom()), missing, r.updatedAt(), r.version());
        }).toList();
        return PageResponse.of(items, page, size, total);
    }

    // ---- helpers -----------------------------------------------------------------------------------------------

    private UUID insert(String slug, UUID actor) {
        try {
            return jdbc.sql("insert into product (slug, created_by) values (:slug, :actor) returning id")
                .param("slug", slug).param("actor", actor).query(UUID.class).single();
        } catch (DuplicateKeyException e) {
            throw slugInUse();
        }
    }

    /**
     * A slug from the English name, else the Khmer name's Latin characters, made unique with a suffix when taken; a
     * failed insert would abort the transaction, so free slugs are found first.
     */
    private UUID insertWithDerivedSlug(Map<String, Content> content, UUID actor) {
        String base = CatalogText.deriveSlug(content.containsKey("en") ? content.get("en").name() : null, SLUG_MAX - 9);
        if (base.isEmpty()) {
            base = CatalogText.deriveSlug(content.containsKey("km") ? content.get("km").name() : null, SLUG_MAX - 9);
        }
        if (base.isEmpty()) {
            base = "product";
        }
        String slug = base;
        for (int attempt = 0; slugTaken(slug); attempt++) {
            if (attempt == 5) {
                throw slugInUse();
            }
            slug = base + "-" + SkuCodes.generate().substring(0, 5).toLowerCase(Locale.ROOT);
        }
        return insert(slug, actor);
    }

    private boolean slugTaken(String slug) {
        return jdbc.sql("select exists (select 1 from product where slug = :slug)").param("slug", slug)
            .query(Boolean.class).single();
    }

    private Map<String, Content> content(Map<String, TranslationInput> input) {
        Map<String, Content> result = new LinkedHashMap<>();
        if (input == null) {
            return result;
        }
        input.keySet().forEach(locale -> CatalogText.requireLocale("translations." + locale, locale));
        for (String locale : CatalogText.LOCALES) {
            TranslationInput t = input.get(locale);
            if (t == null) {
                continue;
            }
            String field = "translations." + locale;
            String name = CatalogText.required(field + ".name", t.name(), CatalogText.NAME_MAX);
            String description = CatalogText.optional(field + ".description", t.description(),
                    CatalogText.DESCRIPTION_MAX);
            List<AttributeInput> attributes = t.attributes() == null ? List.of() : t.attributes();
            if (attributes.size() > MAX_ATTRIBUTES) {
                throw FieldErrors.invalid(field + ".attributes", "TOO_MANY",
                        "At most " + MAX_ATTRIBUTES + " characteristics are allowed.");
            }
            List<ProductViews.Attribute> cleaned = new ArrayList<>();
            Set<String> seen = new HashSet<>();
            for (int i = 0; i < attributes.size(); i++) {
                String f = field + ".attributes[" + i + "]";
                String attributeName = CatalogText.required(f + ".name", attributes.get(i).name(), CatalogText.LABEL_MAX);
                if (!seen.add(attributeName.toLowerCase(Locale.ROOT))) {
                    throw FieldErrors.invalid(f + ".name", "DUPLICATE_LABEL", "Characteristic names must be different.");
                }
                cleaned.add(new ProductViews.Attribute(attributeName,
                        CatalogText.required(f + ".value", attributes.get(i).value(), 500)));
            }
            result.put(locale, new Content(name, description, List.copyOf(cleaned)));
        }
        return result;
    }

    private void writeContent(UUID id, Map<String, Content> content) {
        content.forEach((locale, c) -> jdbc.sql("""
                insert into product_translation (product_id, locale, name, description, attributes)
                values (:id, :locale, :name, :description, cast(:attributes as jsonb))""")
            .param("id", id).param("locale", locale).param("name", c.name()).param("description", c.description())
            .param("attributes", c.attributes().isEmpty() ? null : json.writeValueAsString(c.attributes())).update());
    }

    private static List<UUID> categoryIds(List<UUID> input) {
        List<UUID> ids = input == null ? List.of() : List.copyOf(new LinkedHashSet<>(input));
        if (ids.size() > MAX_CATEGORIES) {
            throw FieldErrors.invalid("categoryIds", "TOO_MANY", "At most " + MAX_CATEGORIES + " categories.");
        }
        return ids;
    }

    private void requireActiveCategories(List<UUID> ids) {
        if (ids.isEmpty()) {
            return;
        }
        Map<UUID, Boolean> found = new HashMap<>();
        jdbc.sql("select id, is_active from category where id = any(:ids)").param("ids", ids.toArray(UUID[]::new))
            .query((rs, n) -> found.put(rs.getObject("id", UUID.class), rs.getBoolean("is_active"))).list();
        for (UUID id : ids) {
            if (!found.containsKey(id)) {
                throw FieldErrors.invalid("categoryIds", "UNKNOWN", "A category does not exist.");
            }
            if (!found.get(id)) {
                throw new ProblemException(HttpStatus.CONFLICT, CatalogCodes.CATEGORY_NOT_ACTIVE,
                        "A retired category cannot receive new products.", Map.of("categoryId", id.toString()));
            }
        }
    }

    private void writeCategories(UUID id, List<UUID> categories) {
        categories.forEach(c -> jdbc.sql("insert into product_category (product_id, category_id) values (:p, :c)")
            .param("p", id).param("c", c).update());
    }

    private static Map<String, String> names(Map<String, Content> content) {
        Map<String, String> names = new LinkedHashMap<>();
        content.forEach((locale, c) -> names.put(locale, c.name()));
        return names;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static ProblemException optionsInUse(String detail) {
        return new ProblemException(HttpStatus.CONFLICT, CatalogCodes.OPTIONS_IN_USE, detail);
    }

    private static ProblemException slugInUse() {
        return new ProblemException(HttpStatus.CONFLICT, CatalogCodes.SLUG_IN_USE, "The slug is already in use.");
    }
}
