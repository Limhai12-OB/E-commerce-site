package app.commerce.catalog.internal;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.catalog.CatalogCodes;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.money.Money;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.security.Permission;
import app.commerce.shared.web.FieldErrors;
import app.commerce.shared.web.PageResponse;
import app.commerce.shared.web.Versions;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.JsonNode;

/**
 * SKUs (FR-CAT-004, FR-CAT-005, FR-CAT-010, FR-CAT-011): one SKU per combination of option values, one SKU for a
 * product without options; unique codes in the approved format (UBD-06); USD prices with history; code corrections
 * only with a reason. SKUs are never deleted: a SKU may already have stock movements or, later, orders.
 */
@Service
class SkuService {

    private final JdbcClient jdbc;
    private final AuditLog audit;
    private final Clock clock;
    private final ProductStore store;

    SkuService(JdbcClient jdbc, AuditLog audit, Clock clock, ProductStore store) {
        this.jdbc = jdbc;
        this.audit = audit;
        this.clock = clock;
        this.store = store;
    }

    record SkuInput(String skuCode, Boolean generateCode, List<UUID> optionValueIds, String price,
            Integer lowStockLevel, Boolean active) {
    }

    record PriceInput(String amount, String reason) {
    }

    record CodeCorrection(String newCode, String reason) {
    }

    record PriceChangeView(UUID id, Money previous, Money price, UUID changedBy, String reason, Instant changedAt) {
    }

    private record SkuRow(UUID id, UUID productId, String code, BigDecimal price, boolean active, Integer lowStock,
            long version) {
    }

    // ---- create (EP-SKU-02) ------------------------------------------------------------------------------------

    @PreAuthorize("hasAuthority('CATALOG_MANAGE')")
    @Transactional
    public ProductViews.SkuView create(UUID productId, SkuInput input) {
        UUID actor = CurrentPrincipal.staffId();
        BigDecimal price = input.price() == null ? null : Money.parse("price", input.price());
        if (price != null) {
            // Setting a price is a price change (FR-CAT-011): it needs PRICE_CHANGE as well.
            CurrentPrincipal.require(Permission.PRICE_CHANGE);
        }
        Integer lowStock = lowStock(input.lowStockLevel());
        boolean active = input.active() == null || input.active();
        boolean generate = Boolean.TRUE.equals(input.generateCode());
        if (generate && input.skuCode() != null) {
            throw FieldErrors.invalid("skuCode", "CONFLICTING_INPUT", "Give a code or ask for one, not both.");
        }
        String code = generate ? null : SkuCodes.normalize("skuCode", input.skuCode());

        ProductStore.ProductRow product = store.lock(productId);
        ProductStore.requireNotArchived(product);
        String signature = signature(productId, input.optionValueIds());
        if (jdbc.sql("select exists (select 1 from sku where product_id = :p and option_signature = :s)")
            .param("p", productId).param("s", signature).query(Boolean.class).single()) {
            throw new ProblemException(HttpStatus.CONFLICT, CatalogCodes.DUPLICATE_VARIANT,
                    "A SKU with these option values already exists for the product.");
        }
        if (product.published() && active && price == null) {
            throw new ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, CatalogCodes.PRICE_REQUIRED,
                    "An active SKU of a published product needs a price.");
        }
        if (generate) {
            code = freeGeneratedCode();
        } else if (codeTaken(code)) {
            throw codeInUse();
        }
        UUID id;
        try {
            id = jdbc.sql("""
                    insert into sku (product_id, sku_code, option_signature, price_amount, is_active, low_stock_level)
                    values (:product, :code, :signature, :price, :active, :low) returning id""")
                .param("product", productId).param("code", code).param("signature", signature).param("price", price)
                .param("active", active).param("low", lowStock).query(UUID.class).single();
        } catch (DuplicateKeyException e) {
            // A concurrent request took the code or the combination between the check and the insert.
            throw codeInUse();
        }
        for (UUID value : valueIds(input.optionValueIds())) {
            jdbc.sql("insert into sku_option_value (sku_id, option_value_id) values (:s, :v)").param("s", id)
                .param("v", value).update();
        }
        Map<String, Object> next = new LinkedHashMap<>();
        next.put("productId", productId.toString());
        next.put("skuCode", code);
        next.put("optionValueIds", valueIds(input.optionValueIds()).stream().map(UUID::toString).toList());
        next.put("active", active);
        next.put("lowStockLevel", lowStock);
        audit.record(AuditEntry.staff(actor, "SKU_CREATED").resource("SKU", id).next(next).build());
        if (price != null) {
            recordPrice(id, null, price, actor, null);
        }
        store.touch(productId);
        return view(id);
    }

    // ---- activation and low-stock level (EP-SKU-03, JSON merge patch) ------------------------------------------

    @PreAuthorize("hasAuthority('CATALOG_MANAGE')")
    @Transactional
    public ProductViews.SkuView patch(UUID skuId, long expectedVersion, JsonNode body) {
        UUID actor = CurrentPrincipal.staffId();
        if (body == null || !body.isObject()) {
            throw FieldErrors.invalid("", "INVALID", "A JSON object is expected.");
        }
        for (String name : body.propertyNames()) {
            if (!name.equals("active") && !name.equals("lowStockLevel")) {
                throw FieldErrors.invalid(name, "UNKNOWN_FIELD", "Only active and lowStockLevel can be changed here.");
            }
        }
        SkuRow before = find(skuId);
        ProductStore.ProductRow product = store.lock(before.productId());
        SkuRow sku = lock(skuId);
        Versions.check(expectedVersion, sku.version());
        ProductStore.requireNotArchived(product);
        boolean active = sku.active();
        if (body.has("active")) {
            if (!body.get("active").isBoolean()) {
                throw FieldErrors.invalid("active", "INVALID_TYPE", "active is true or false.");
            }
            active = body.get("active").asBoolean();
        }
        Integer lowStock = sku.lowStock();
        if (body.has("lowStockLevel")) {
            JsonNode value = body.get("lowStockLevel");
            if (!value.isNull() && !value.isInt()) {
                throw FieldErrors.invalid("lowStockLevel", "INVALID_TYPE", "lowStockLevel is a whole number or null.");
            }
            lowStock = lowStock(value.isNull() ? null : value.asInt());
        }
        if (product.published() && active && !sku.active() && sku.price() == null) {
            throw new ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, CatalogCodes.PRICE_REQUIRED,
                    "Set a price before offering this SKU on a published product.");
        }
        if (product.published() && !active && sku.active()) {
            long otherActive = jdbc.sql("select count(*) from sku where product_id = :p and is_active and id <> :id")
                .param("p", product.id()).param("id", skuId).query(Long.class).single();
            if (otherActive == 0) {
                throw new ProblemException(HttpStatus.CONFLICT, CatalogCodes.LAST_ACTIVE_SKU,
                        "A published product needs at least one active SKU; withdraw the product instead.");
            }
        }
        jdbc.sql("""
                update sku set is_active = :active, low_stock_level = :low, updated_at = :now, version = version + 1
                where id = :id""")
            .param("active", active).param("low", lowStock).param("now", Timestamp.from(clock.instant()))
            .param("id", skuId).update();
        Map<String, Object> previous = new LinkedHashMap<>();
        previous.put("active", sku.active());
        previous.put("lowStockLevel", sku.lowStock());
        Map<String, Object> next = new LinkedHashMap<>();
        next.put("active", active);
        next.put("lowStockLevel", lowStock);
        CategoryService.changedOnly(previous, next);
        if (!next.isEmpty()) {
            String action = previous.containsKey("active") ? (active ? "SKU_ACTIVATED" : "SKU_DEACTIVATED")
                    : "SKU_UPDATED";
            audit.record(AuditEntry.staff(actor, action).resource("SKU", skuId).previous(previous).next(next).build());
            store.touch(product.id());
        }
        return view(skuId);
    }

    // ---- price (EP-SKU-04) -------------------------------------------------------------------------------------

    @PreAuthorize("hasAuthority('PRICE_CHANGE')")
    @Transactional
    public ProductViews.SkuView changePrice(UUID skuId, long expectedVersion, PriceInput input) {
        UUID actor = CurrentPrincipal.staffId();
        BigDecimal amount = Money.parse("amount", input.amount());
        String reason = CatalogText.optional("reason", input.reason(), CatalogText.REASON_MAX);
        SkuRow before = find(skuId);
        ProductStore.ProductRow product = store.lock(before.productId());
        SkuRow sku = lock(skuId);
        Versions.check(expectedVersion, sku.version());
        ProductStore.requireNotArchived(product);
        if (sku.price() != null && sku.price().compareTo(amount) == 0) {
            return view(skuId);
        }
        jdbc.sql("update sku set price_amount = :price, updated_at = :now, version = version + 1 where id = :id")
            .param("price", amount).param("now", Timestamp.from(clock.instant())).param("id", skuId).update();
        recordPrice(skuId, sku.price(), amount, actor, reason);
        store.touch(product.id());
        return view(skuId);
    }

    /** Price history (FR-CAT-011), newest first. */
    @PreAuthorize("hasAnyAuthority('CATALOG_MANAGE', 'PRICE_CHANGE')")
    @Transactional(readOnly = true)
    public PageResponse<PriceChangeView> priceHistory(UUID skuId, int page, int size) {
        find(skuId);
        long total = jdbc.sql("select count(*) from sku_price_change where sku_id = :id").param("id", skuId)
            .query(Long.class).single();
        List<PriceChangeView> items = jdbc.sql("""
                select * from sku_price_change where sku_id = :id order by changed_at desc, id desc
                limit :limit offset :offset""").param("id", skuId).param("limit", size).param("offset", (long) page * size)
            .query((rs, n) -> new PriceChangeView(rs.getObject("id", UUID.class),
                    Money.of(rs.getBigDecimal("previous_amount"), rs.getString("currency")),
                    Money.of(rs.getBigDecimal("new_amount"), rs.getString("currency")),
                    rs.getObject("changed_by", UUID.class), rs.getString("reason"),
                    rs.getTimestamp("changed_at").toInstant()))
            .list();
        return PageResponse.of(items, page, size, total);
    }

    // ---- code correction (EP-SKU-05) ---------------------------------------------------------------------------

    /**
     * The only way to change a SKU code (FR-CAT-005): a reason is required and the previous code is kept in the audit
     * record. Placed orders keep the code they were placed with, because order lines copy it (FR-ORD-002).
     */
    @PreAuthorize("hasAuthority('CATALOG_MANAGE')")
    @Transactional
    public ProductViews.SkuView correctCode(UUID skuId, long expectedVersion, CodeCorrection input) {
        UUID actor = CurrentPrincipal.staffId();
        String code = SkuCodes.normalize("newCode", input.newCode());
        String reason = CatalogText.required("reason", input.reason(), CatalogText.REASON_MAX);
        SkuRow before = find(skuId);
        ProductStore.ProductRow product = store.lock(before.productId());
        SkuRow sku = lock(skuId);
        Versions.check(expectedVersion, sku.version());
        ProductStore.requireNotArchived(product);
        if (code.equals(sku.code())) {
            throw FieldErrors.invalid("newCode", "UNCHANGED", "The new code is the current code.");
        }
        if (codeTaken(code)) {
            throw codeInUse();
        }
        try {
            jdbc.sql("update sku set sku_code = :code, updated_at = :now, version = version + 1 where id = :id")
                .param("code", code).param("now", Timestamp.from(clock.instant())).param("id", skuId).update();
        } catch (DuplicateKeyException e) {
            throw codeInUse();
        }
        audit.record(AuditEntry.staff(actor, "SKU_CODE_CORRECTED").resource("SKU", skuId)
            .previous(Map.of("skuCode", sku.code())).next(Map.of("skuCode", code)).reason(reason).build());
        store.touch(product.id());
        return view(skuId);
    }

    // ---- helpers -----------------------------------------------------------------------------------------------

    private void recordPrice(UUID skuId, BigDecimal previous, BigDecimal amount, UUID actor, String reason) {
        jdbc.sql("""
                insert into sku_price_change (sku_id, previous_amount, new_amount, changed_by, reason, changed_at)
                values (:sku, :previous, :amount, :actor, :reason, :now)""")
            .param("sku", skuId).param("previous", previous).param("amount", amount).param("actor", actor)
            .param("reason", reason).param("now", Timestamp.from(clock.instant())).update();
        Map<String, Object> before = new LinkedHashMap<>();
        before.put("price", previous == null ? null : Money.usd(previous).amount());
        audit.record(AuditEntry.staff(actor, "SKU_PRICE_CHANGED").resource("SKU", skuId).previous(before)
            .next(Map.of("price", Money.usd(amount).amount(), "currency", Money.USD)).reason(reason).build());
    }

    /**
     * The option-value signature that makes a variant unique (FR-CAT-004): exactly one value of every option of the
     * product, as sorted identifiers; empty for a product without options, which therefore has at most one SKU.
     */
    private String signature(UUID productId, List<UUID> input) {
        List<UUID> values = valueIds(input);
        Map<UUID, UUID> optionOfValue = new HashMap<>();
        jdbc.sql("""
                select v.id, v.option_id from product_option_value v join product_option o on o.id = v.option_id
                where o.product_id = :p""").param("p", productId)
            .query((rs, n) -> optionOfValue.put(rs.getObject("id", UUID.class), rs.getObject("option_id", UUID.class)))
            .list();
        Set<UUID> options = new HashSet<>(optionOfValue.values());
        Set<UUID> covered = new HashSet<>();
        for (UUID value : values) {
            UUID option = optionOfValue.get(value);
            if (option == null || !covered.add(option)) {
                throw invalidCombination();
            }
        }
        if (!covered.equals(options)) {
            throw invalidCombination();
        }
        return String.join(",", values.stream().map(UUID::toString).sorted().toList());
    }

    private static List<UUID> valueIds(List<UUID> input) {
        return input == null ? List.of() : List.copyOf(new java.util.LinkedHashSet<>(input));
    }

    private static ProblemException invalidCombination() {
        return new ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, CatalogCodes.INVALID_OPTION_COMBINATION,
                "A SKU takes exactly one value of each option of its product.");
    }

    private String freeGeneratedCode() {
        for (int attempt = 0; attempt < 5; attempt++) {
            String code = SkuCodes.generate();
            if (!codeTaken(code)) {
                return code;
            }
        }
        throw new ProblemException(HttpStatus.SERVICE_UNAVAILABLE, ProblemCodes.TRY_AGAIN,
                "No free SKU code was found. Try again.");
    }

    private boolean codeTaken(String code) {
        return jdbc.sql("select exists (select 1 from sku where sku_code = :code)").param("code", code)
            .query(Boolean.class).single();
    }

    private static Integer lowStock(Integer value) {
        if (value != null && (value < 0 || value > 1_000_000)) {
            throw FieldErrors.invalid("lowStockLevel", "OUT_OF_RANGE", "The level is between 0 and 1000000.");
        }
        return value;
    }

    private SkuRow find(UUID id) {
        return jdbc.sql("select * from sku where id = :id").param("id", id).query(this::row).optional()
            .orElseThrow(SkuService::notFound);
    }

    private SkuRow lock(UUID id) {
        return jdbc.sql("select * from sku where id = :id for update").param("id", id).query(this::row).optional()
            .orElseThrow(SkuService::notFound);
    }

    private SkuRow row(java.sql.ResultSet rs, int n) throws java.sql.SQLException {
        return new SkuRow(rs.getObject("id", UUID.class), rs.getObject("product_id", UUID.class),
                rs.getString("sku_code"), rs.getBigDecimal("price_amount"), rs.getBoolean("is_active"),
                (Integer) rs.getObject("low_stock_level"), rs.getLong("version"));
    }

    private ProductViews.SkuView view(UUID id) {
        SkuRow sku = find(id);
        List<UUID> values = new ArrayList<>(jdbc.sql("""
                select sv.option_value_id from sku_option_value sv join product_option_value v on v.id = sv.option_value_id
                join product_option o on o.id = v.option_id where sv.sku_id = :id order by o.position, o.id""")
            .param("id", id).query(UUID.class).list());
        Instant updated = jdbc.sql("select updated_at from sku where id = :id").param("id", id)
            .query(Timestamp.class).single().toInstant();
        return new ProductViews.SkuView(sku.id(), sku.code(), values, Money.usd(sku.price()), sku.active(),
                sku.lowStock(), updated, sku.version());
    }

    private static ProblemException codeInUse() {
        return new ProblemException(HttpStatus.CONFLICT, CatalogCodes.SKU_CODE_IN_USE,
                "The SKU code is already used by another item, possibly an archived one.");
    }

    static ProblemException notFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, ProblemCodes.NOT_FOUND, "The SKU does not exist.");
    }
}
