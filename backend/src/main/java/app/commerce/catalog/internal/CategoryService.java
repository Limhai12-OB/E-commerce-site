package app.commerce.catalog.internal;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.catalog.CatalogCodes;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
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

/**
 * Category maintenance (FR-CAT-002, SCR-A-005): a configurable tree with no fixed list, names in Khmer and English,
 * slugs, display order, visibility, and retirement. Changes to the tree are serialized by one transaction-level
 * advisory lock so that two concurrent moves cannot form a cycle. A category is deleted only while it has no child
 * categories and no products (EP-CAT-05); otherwise it is retired, which no policy beyond FR-CAT-002 governs.
 */
@Service
class CategoryService {

    static final int SLUG_MAX = 100;
    static final int CATEGORY_DESCRIPTION_MAX = 2000;
    private static final String TREE_LOCK =
            "select 1 from (select pg_advisory_xact_lock(hashtext('catalog.category-tree'))) l";

    private final JdbcClient jdbc;
    private final AuditLog audit;
    private final Clock clock;

    CategoryService(JdbcClient jdbc, AuditLog audit, Clock clock) {
        this.jdbc = jdbc;
        this.audit = audit;
        this.clock = clock;
    }

    record TranslationInput(String name, String description) {
    }

    record CategoryInput(UUID parentId, String slug, Integer position, Boolean visible, Boolean active,
            Map<String, TranslationInput> translations) {
    }

    record Translation(String name, String description) {
    }

    record CategoryView(UUID id, UUID parentId, String slug, int position, boolean visible, boolean active,
            Map<String, Translation> translations, int childCount, int productCount, Instant createdAt,
            Instant updatedAt, long version) {
    }

    record TreeNode(UUID id, String slug, int position, boolean visible, boolean active,
            Map<String, Translation> translations, List<TreeNode> children) {
    }

    private record Row(UUID id, UUID parentId, String slug, int position, boolean visible, boolean active,
            Instant createdAt, Instant updatedAt, long version) {

        static Row map(ResultSet rs, int n) throws SQLException {
            return new Row(rs.getObject("id", UUID.class), rs.getObject("parent_id", UUID.class), rs.getString("slug"),
                    rs.getInt("position"), rs.getBoolean("is_visible"), rs.getBoolean("is_active"),
                    rs.getTimestamp("created_at").toInstant(), rs.getTimestamp("updated_at").toInstant(),
                    rs.getLong("version"));
        }
    }

    // ---- commands ----------------------------------------------------------------------------------------------

    @PreAuthorize("hasAuthority('CATALOG_MANAGE')")
    @Transactional
    public CategoryView create(CategoryInput input) {
        UUID actor = CurrentPrincipal.staffId();
        String slug = CatalogText.slug("slug", input.slug(), SLUG_MAX);
        Map<String, Translation> translations = translations(input.translations());
        int position = position(input.position());
        boolean visible = input.visible() == null || input.visible();
        jdbc.sql(TREE_LOCK).query(Integer.class).single();
        if (input.parentId() != null) {
            requireActiveParent(input.parentId());
        }
        UUID id;
        try {
            id = jdbc.sql("""
                    insert into category (parent_id, slug, position, is_visible) values (:parent, :slug, :position, :visible)
                    returning id""")
                .param("parent", input.parentId()).param("slug", slug).param("position", position)
                .param("visible", visible).query(UUID.class).single();
        } catch (DuplicateKeyException e) {
            throw slugInUse();
        }
        writeTranslations(id, translations);
        audit.record(AuditEntry.staff(actor, "CATEGORY_CREATED").resource("CATEGORY", id)
            .next(snapshot(input.parentId(), slug, position, visible, true, translations)).build());
        return get(id);
    }

    @PreAuthorize("hasAuthority('CATALOG_MANAGE')")
    @Transactional
    public CategoryView update(UUID id, long expectedVersion, CategoryInput input) {
        UUID actor = CurrentPrincipal.staffId();
        String requestedSlug = input.slug() == null ? null : CatalogText.slug("slug", input.slug(), SLUG_MAX);
        Map<String, Translation> translations = translations(input.translations());
        Integer requestedPosition = input.position() == null ? null : position(input.position());
        jdbc.sql(TREE_LOCK).query(Integer.class).single();
        Row row = lock(id);
        Versions.check(expectedVersion, row.version());
        // Omitted slug, position, visibility, and activation keep their current values.
        String slug = requestedSlug == null ? row.slug() : requestedSlug;
        int position = requestedPosition == null ? row.position() : requestedPosition;
        boolean visible = input.visible() == null ? row.visible() : input.visible();
        boolean active = input.active() == null ? row.active() : input.active();
        if (!Objects.equals(input.parentId(), row.parentId()) && input.parentId() != null) {
            if (input.parentId().equals(id) || descendants(id).contains(input.parentId())) {
                throw new ProblemException(HttpStatus.CONFLICT, CatalogCodes.CATEGORY_CYCLE,
                        "A category cannot be placed under itself or one of its own subcategories.");
            }
            requireActiveParent(input.parentId());
        }
        if (row.active() && !active) {
            long stranded = jdbc.sql("""
                    select count(*) from product p
                    where p.state = 'PUBLISHED'
                      and exists (select 1 from product_category pc where pc.product_id = p.id and pc.category_id = :id)
                      and not exists (select 1 from product_category pc join category c on c.id = pc.category_id
                                      where pc.product_id = p.id and c.id <> :id and c.is_active)""")
                .param("id", id).query(Long.class).single();
            if (stranded > 0) {
                // FR-CAT-002: a product must keep at least one active category to stay published.
                throw new ProblemException(HttpStatus.CONFLICT, CatalogCodes.CATEGORY_IN_USE,
                        "Retiring this category would leave published products without an active category.",
                        Map.of("publishedProducts", stranded));
            }
        }
        Map<String, Translation> previousTranslations = loadTranslations(List.of(id)).getOrDefault(id, Map.of());
        try {
            jdbc.sql("""
                    update category set parent_id = :parent, slug = :slug, position = :position, is_visible = :visible,
                        is_active = :active, updated_at = :now, version = version + 1
                    where id = :id""")
                .param("parent", input.parentId()).param("slug", slug).param("position", position)
                .param("visible", visible).param("active", active).param("now", Timestamp.from(clock.instant()))
                .param("id", id).update();
        } catch (DuplicateKeyException e) {
            throw slugInUse();
        }
        jdbc.sql("delete from category_translation where category_id = :id").param("id", id).update();
        writeTranslations(id, translations);
        Map<String, Object> previous = snapshot(row.parentId(), row.slug(), row.position(), row.visible(),
                row.active(), previousTranslations);
        Map<String, Object> next = snapshot(input.parentId(), slug, position, visible, active, translations);
        changedOnly(previous, next);
        if (!next.isEmpty()) {
            String action = row.active() != active ? (active ? "CATEGORY_ACTIVATED" : "CATEGORY_RETIRED")
                    : "CATEGORY_UPDATED";
            audit.record(AuditEntry.staff(actor, action).resource("CATEGORY", id).previous(previous).next(next)
                .build());
        }
        return get(id);
    }

    @PreAuthorize("hasAuthority('CATALOG_MANAGE')")
    @Transactional
    public void delete(UUID id) {
        UUID actor = CurrentPrincipal.staffId();
        jdbc.sql(TREE_LOCK).query(Integer.class).single();
        Row row = lock(id);
        long children = jdbc.sql("select count(*) from category where parent_id = :id").param("id", id)
            .query(Long.class).single();
        long products = jdbc.sql("select count(*) from product_category where category_id = :id").param("id", id)
            .query(Long.class).single();
        if (children > 0 || products > 0) {
            throw new ProblemException(HttpStatus.CONFLICT, CatalogCodes.CATEGORY_IN_USE,
                    "Only a category without subcategories and products can be deleted; retire it instead.",
                    Map.of("childCategories", children, "products", products));
        }
        Map<String, Translation> translations = loadTranslations(List.of(id)).getOrDefault(id, Map.of());
        jdbc.sql("delete from category where id = :id").param("id", id).update();
        audit.record(AuditEntry.staff(actor, "CATEGORY_DELETED").resource("CATEGORY", id)
            .previous(snapshot(row.parentId(), row.slug(), row.position(), row.visible(), row.active(), translations))
            .build());
    }

    // ---- queries -----------------------------------------------------------------------------------------------

    @PreAuthorize("hasAuthority('CATALOG_MANAGE')")
    @Transactional(readOnly = true)
    public CategoryView get(UUID id) {
        Row row = jdbc.sql("select * from category where id = :id").param("id", id).query(Row::map).optional()
            .orElseThrow(CategoryService::notFound);
        return views(List.of(row)).getFirst();
    }

    /** The whole tree for editing, retired and hidden categories included (EP-CAT-02). */
    @PreAuthorize("hasAuthority('CATALOG_MANAGE')")
    @Transactional(readOnly = true)
    public List<TreeNode> tree() {
        List<Row> rows = jdbc.sql("select * from category").query(Row::map).list();
        Map<UUID, Map<String, Translation>> translations = loadTranslations(rows.stream().map(Row::id).toList());
        Map<UUID, List<Row>> byParent = new HashMap<>();
        rows.forEach(r -> byParent.computeIfAbsent(r.parentId(), k -> new ArrayList<>()).add(r));
        return children(null, byParent, translations);
    }

    private List<TreeNode> children(UUID parent, Map<UUID, List<Row>> byParent,
            Map<UUID, Map<String, Translation>> translations) {
        return byParent.getOrDefault(parent, List.of()).stream()
            .sorted(Comparator.comparingInt(Row::position).thenComparing(Row::slug))
            .map(r -> new TreeNode(r.id(), r.slug(), r.position(), r.visible(), r.active(),
                    translations.getOrDefault(r.id(), Map.of()), children(r.id(), byParent, translations)))
            .toList();
    }

    /** Paginated, filtered list (Task 15A addition for large catalogs). */
    @PreAuthorize("hasAuthority('CATALOG_MANAGE')")
    @Transactional(readOnly = true)
    public PageResponse<CategoryView> search(String query, Boolean active, UUID parentId, boolean rootsOnly, int page,
            int size) {
        StringBuilder where = new StringBuilder("true");
        Map<String, Object> params = new HashMap<>();
        if (query != null && !query.isBlank()) {
            where.append(" and (c.slug ilike :q or exists (select 1 from category_translation t"
                    + " where t.category_id = c.id and t.name ilike :q))");
            params.put("q", "%" + like(query.strip()) + "%");
        }
        if (active != null) {
            where.append(" and c.is_active = :active");
            params.put("active", active);
        }
        if (rootsOnly) {
            where.append(" and c.parent_id is null");
        } else if (parentId != null) {
            where.append(" and c.parent_id = :parent");
            params.put("parent", parentId);
        }
        long total = jdbc.sql("select count(*) from category c where " + where).params(params).query(Long.class)
            .single();
        params.put("limit", size);
        params.put("offset", (long) page * size);
        List<Row> rows = jdbc.sql("select c.* from category c where " + where
                + " order by c.position, c.slug limit :limit offset :offset").params(params).query(Row::map).list();
        return PageResponse.of(views(rows), page, size, total);
    }

    // ---- helpers -----------------------------------------------------------------------------------------------

    private List<CategoryView> views(List<Row> rows) {
        if (rows.isEmpty()) {
            return List.of();
        }
        List<UUID> ids = rows.stream().map(Row::id).toList();
        Map<UUID, Map<String, Translation>> translations = loadTranslations(ids);
        Map<UUID, Integer> children = counts("select parent_id as id, count(*) as n from category"
                + " where parent_id = any(:ids) group by parent_id", ids);
        Map<UUID, Integer> products = counts("select category_id as id, count(*) as n from product_category"
                + " where category_id = any(:ids) group by category_id", ids);
        return rows.stream().map(r -> new CategoryView(r.id(), r.parentId(), r.slug(), r.position(), r.visible(),
                r.active(), translations.getOrDefault(r.id(), Map.of()), children.getOrDefault(r.id(), 0),
                products.getOrDefault(r.id(), 0), r.createdAt(), r.updatedAt(), r.version())).toList();
    }

    private Map<UUID, Integer> counts(String sql, List<UUID> ids) {
        Map<UUID, Integer> result = new HashMap<>();
        jdbc.sql(sql).param("ids", ids.toArray(UUID[]::new))
            .query((rs, n) -> result.put(rs.getObject("id", UUID.class), rs.getInt("n"))).list();
        return result;
    }

    Map<UUID, Map<String, Translation>> loadTranslations(List<UUID> ids) {
        Map<UUID, Map<String, Translation>> result = new HashMap<>();
        if (ids.isEmpty()) {
            return result;
        }
        jdbc.sql("select * from category_translation where category_id = any(:ids) order by locale")
            .param("ids", ids.toArray(UUID[]::new))
            .query((rs, n) -> result.computeIfAbsent(rs.getObject("category_id", UUID.class), k -> new LinkedHashMap<>())
                .put(rs.getString("locale"), new Translation(rs.getString("name"), rs.getString("description"))))
            .list();
        return result;
    }

    private List<UUID> descendants(UUID id) {
        return jdbc.sql("""
                with recursive tree(id) as (
                    select id from category where parent_id = :id
                    union all
                    select c.id from category c join tree t on c.parent_id = t.id)
                select id from tree""").param("id", id).query(UUID.class).list();
    }

    private void requireActiveParent(UUID parentId) {
        Boolean active = jdbc.sql("select is_active from category where id = :id").param("id", parentId)
            .query(Boolean.class).optional()
            .orElseThrow(() -> FieldErrors.invalid("parentId", "UNKNOWN", "The parent category does not exist."));
        if (!active) {
            throw new ProblemException(HttpStatus.CONFLICT, CatalogCodes.CATEGORY_NOT_ACTIVE,
                    "A retired category cannot receive subcategories.");
        }
    }

    private Row lock(UUID id) {
        return jdbc.sql("select * from category where id = :id for update").param("id", id).query(Row::map).optional()
            .orElseThrow(CategoryService::notFound);
    }

    private void writeTranslations(UUID id, Map<String, Translation> translations) {
        translations.forEach((locale, t) -> jdbc.sql("""
                insert into category_translation (category_id, locale, name, description)
                values (:id, :locale, :name, :description)""")
            .param("id", id).param("locale", locale).param("name", t.name()).param("description", t.description())
            .update());
    }

    /** Category names are shown to customers, so both languages are required (FR-LOC-003, FR-LOC-004). */
    private static Map<String, Translation> translations(Map<String, TranslationInput> input) {
        if (input == null) {
            throw FieldErrors.invalid("translations", "REQUIRED", "Names in Khmer and English are required.");
        }
        input.keySet().forEach(locale -> CatalogText.requireLocale("translations." + locale, locale));
        Map<String, Translation> result = new LinkedHashMap<>();
        for (String locale : CatalogText.LOCALES) {
            TranslationInput t = input.get(locale);
            String field = "translations." + locale;
            if (t == null) {
                throw FieldErrors.invalid(field + ".name", "REQUIRED", "Names in Khmer and English are required.");
            }
            result.put(locale, new Translation(CatalogText.required(field + ".name", t.name(), CatalogText.NAME_MAX),
                    CatalogText.optional(field + ".description", t.description(), CATEGORY_DESCRIPTION_MAX)));
        }
        return result;
    }

    private static int position(Integer value) {
        if (value == null) {
            return 0;
        }
        if (value < 0 || value > 100_000) {
            throw FieldErrors.invalid("position", "OUT_OF_RANGE", "The position must be between 0 and 100000.");
        }
        return value;
    }

    private static Map<String, Object> snapshot(UUID parentId, String slug, int position, boolean visible,
            boolean active, Map<String, Translation> translations) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("parentId", parentId == null ? null : parentId.toString());
        values.put("slug", slug);
        values.put("position", position);
        values.put("visible", visible);
        values.put("active", active);
        Map<String, Object> names = new LinkedHashMap<>();
        translations.forEach((locale, t) -> names.put(locale, t.name()));
        values.put("names", names);
        return values;
    }

    static void changedOnly(Map<String, Object> previous, Map<String, Object> next) {
        for (String key : List.copyOf(next.keySet())) {
            if (Objects.equals(previous.get(key), next.get(key))) {
                previous.remove(key);
                next.remove(key);
            }
        }
    }

    static String like(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private static ProblemException slugInUse() {
        return new ProblemException(HttpStatus.CONFLICT, CatalogCodes.SLUG_IN_USE, "The slug is already in use.");
    }

    static ProblemException notFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, ProblemCodes.NOT_FOUND, "The category does not exist.");
    }
}
