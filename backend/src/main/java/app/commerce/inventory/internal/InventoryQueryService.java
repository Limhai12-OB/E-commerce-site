package app.commerce.inventory.internal;

import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.catalog.SkuArchivalCheck;
import app.commerce.catalog.StockIndicator;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.web.FieldErrors;
import app.commerce.shared.web.PageResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Stock reads (EP-INV-01 to EP-INV-04, EP-PRD-03), the ledger check, and the two catalog ports the inventory module
 * implements: customer availability ({@link StockIndicator}) and archival blockers ({@link SkuArchivalCheck}).
 * Customer-facing answers never contain quantities.
 */
@Service
class InventoryQueryService implements StockIndicator, SkuArchivalCheck {

    private static final Logger log = LoggerFactory.getLogger(InventoryQueryService.class);
    static final int MAX_PUBLIC_SKUS = 50;
    static final int MAX_MISMATCHES = 100;

    private final JdbcClient jdbc;
    private final AuditLog audit;
    private final Clock clock;

    InventoryQueryService(JdbcClient jdbc, AuditLog audit, Clock clock) {
        this.jdbc = jdbc;
        this.audit = audit;
        this.clock = clock;
    }

    record StockRow(UUID skuId, String skuCode, UUID productId, String productState, String nameKm, String nameEn,
            boolean skuActive, int sellable, int reserved, int available, int damaged, int returnedPending,
            boolean onSalesHold, Integer lowStockLevel, boolean lowStock, Instant updatedAt) {
    }

    record Hold(UUID id, UUID placedBy, String reason, Instant placedAt) {
    }

    record StockDetail(StockRow stock, Hold openHold, List<Object> reservations, long version) {
    }

    record Movement(UUID id, String movementType, int sellableDelta, int reservedDelta, int damagedDelta,
            int returnedDelta, String referenceType, UUID referenceId, String reason, UUID actorStaffId,
            String correlationId, Instant occurredAt) {
    }

    record MovementPage(List<Movement> items, String nextCursor) {
    }

    record Mismatch(UUID skuId, UUID locationId, String quantity, long balance, long ledger) {
    }

    record LedgerCheck(Instant checkedAt, long balancesChecked, boolean consistent, List<Mismatch> mismatches) {
    }

    record PublicAvailability(UUID skuId, String availability) {
    }

    private static final String STOCK_SELECT = """
            select s.id as sku_id, s.sku_code, s.product_id, p.state, s.is_active, s.low_stock_level,
                   km.name as name_km, en.name as name_en,
                   coalesce(b.sellable, 0) as sellable, coalesce(b.reserved, 0) as reserved,
                   coalesce(b.damaged, 0) as damaged, coalesce(b.returned_pending, 0) as returned_pending,
                   coalesce(b.on_sales_hold, false) as on_sales_hold, coalesce(b.version, 0) as version,
                   coalesce(b.updated_at, s.updated_at) as updated_at
            from sku s join product p on p.id = s.product_id
            left join inventory_location l on l.is_active
            left join inventory_balance b on b.sku_id = s.id and b.location_id = l.id
            left join product_translation km on km.product_id = p.id and km.locale = 'km'
            left join product_translation en on en.product_id = p.id and en.locale = 'en'
            """;

    // ---- staff reads -------------------------------------------------------------------------------------------

    /** EP-INV-01: every SKU with its stock at the active location (zero when nothing was ever recorded). */
    @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
    @Transactional(readOnly = true)
    public PageResponse<StockRow> overview(String q, Boolean lowStock, Boolean onHold, Boolean includeArchived,
            int page, int size) {
        StringBuilder where = new StringBuilder("true");
        Map<String, Object> params = new HashMap<>();
        if (!Boolean.TRUE.equals(includeArchived)) {
            where.append(" and p.state <> 'ARCHIVED'");
        }
        if (q != null && !q.isBlank()) {
            where.append(" and (s.sku_code ilike :q or km.name ilike :q or en.name ilike :q)");
            params.put("q", "%" + GoodsReceiptService.like(q.strip()) + "%");
        }
        if (Boolean.TRUE.equals(lowStock)) {
            where.append(" and s.low_stock_level is not null"
                    + " and coalesce(b.sellable, 0) - coalesce(b.reserved, 0) <= s.low_stock_level");
        }
        if (onHold != null) {
            where.append(onHold ? " and coalesce(b.on_sales_hold, false)" : " and not coalesce(b.on_sales_hold, false)");
        }
        long total = jdbc.sql("select count(*) from (" + STOCK_SELECT + " where " + where + ") x").params(params)
            .query(Long.class).single();
        params.put("limit", size);
        params.put("offset", (long) page * size);
        List<StockRow> items = jdbc.sql(STOCK_SELECT + " where " + where
                + " order by s.sku_code limit :limit offset :offset").params(params)
            .query(InventoryQueryService::stockRow).list();
        return PageResponse.of(items, page, size, total);
    }

    /** EP-INV-02. Reservations are recorded from Milestone 4 (ordering); the list is empty until then. */
    @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
    @Transactional(readOnly = true)
    public StockDetail detail(UUID skuId) {
        record Both(StockRow row, long version) {
        }
        Both both = jdbc.sql(STOCK_SELECT + " where s.id = :id").param("id", skuId)
            .query((rs, n) -> new Both(stockRow(rs, n), rs.getLong("version"))).optional()
            .orElseThrow(InventoryQueryService::skuNotFound);
        Hold hold = jdbc.sql("""
                select id, placed_by, placed_reason, placed_at from sales_hold
                where sku_id = :id and lifted_at is null""").param("id", skuId)
            .query((rs, n) -> new Hold(rs.getObject("id", UUID.class), rs.getObject("placed_by", UUID.class),
                    rs.getString("placed_reason"), rs.getTimestamp("placed_at").toInstant()))
            .optional().orElse(null);
        return new StockDetail(both.row(), hold, List.of(), both.version());
    }

    /** EP-INV-03: newest first; the cursor is opaque to clients. */
    @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
    @Transactional(readOnly = true)
    public MovementPage movements(UUID skuId, String cursor, int size) {
        if (!jdbc.sql("select exists (select 1 from sku where id = :id)").param("id", skuId).query(Boolean.class)
            .single()) {
            throw skuNotFound();
        }
        Map<String, Object> params = new HashMap<>();
        params.put("sku", skuId);
        params.put("limit", size + 1);
        String after = "";
        if (cursor != null && !cursor.isBlank()) {
            String[] parts = decode(cursor);
            after = " and (occurred_at, id) < (:at, :id)";
            params.put("at", Timestamp.from(Instant.parse(parts[0])));
            params.put("id", UUID.fromString(parts[1]));
        }
        List<Movement> rows = new ArrayList<>(jdbc.sql("select * from inventory_movement where sku_id = :sku" + after
                + " order by occurred_at desc, id desc limit :limit").params(params)
            .query((rs, n) -> new Movement(rs.getObject("id", UUID.class), rs.getString("movement_type"),
                    rs.getInt("sellable_delta"), rs.getInt("reserved_delta"), rs.getInt("damaged_delta"),
                    rs.getInt("returned_delta"), rs.getString("reference_type"), rs.getObject("reference_id", UUID.class),
                    rs.getString("reason"), rs.getObject("actor_staff_id", UUID.class), rs.getString("correlation_id"),
                    rs.getTimestamp("occurred_at").toInstant()))
            .list());
        String next = null;
        if (rows.size() > size) {
            rows.remove(size);
            Movement last = rows.getLast();
            next = Base64.getUrlEncoder().withoutPadding()
                .encodeToString((last.occurredAt() + "|" + last.id()).getBytes(StandardCharsets.UTF_8));
        }
        return new MovementPage(rows, next);
    }

    /** EP-INV-04 (FR-INV-004): every balance must equal the sum of its movements. Read only. */
    @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
    @Transactional(readOnly = true)
    public LedgerCheck ledgerCheck() {
        return check();
    }

    /** Daily ledger check; a mismatch is recorded in the audit log and logged for operators. */
    @Scheduled(cron = "${app.inventory.ledger-check-cron:0 30 2 * * *}", zone = "Asia/Phnom_Penh")
    @Transactional
    public LedgerCheck scheduledLedgerCheck() {
        LedgerCheck result = check();
        if (!result.consistent()) {
            log.error("Inventory ledger check found {} mismatching quantities", result.mismatches().size());
            audit.record(AuditEntry.system("INVENTORY_LEDGER_MISMATCH").resource("INVENTORY", "ledger")
                .next(Map.of("mismatches", result.mismatches().size(), "balancesChecked", result.balancesChecked()))
                .build());
        }
        return result;
    }

    private LedgerCheck check() {
        long checked = jdbc.sql("select count(*) from inventory_balance").query(Long.class).single();
        List<Mismatch> mismatches = new ArrayList<>();
        jdbc.sql("""
                with sums as (
                    select sku_id, location_id, sum(sellable_delta) as sellable, sum(reserved_delta) as reserved,
                           sum(damaged_delta) as damaged, sum(returned_delta) as returned
                    from inventory_movement group by sku_id, location_id)
                select coalesce(b.sku_id, m.sku_id) as sku_id, coalesce(b.location_id, m.location_id) as location_id,
                       coalesce(b.sellable, 0) as b_sellable, coalesce(m.sellable, 0) as m_sellable,
                       coalesce(b.reserved, 0) as b_reserved, coalesce(m.reserved, 0) as m_reserved,
                       coalesce(b.damaged, 0) as b_damaged, coalesce(m.damaged, 0) as m_damaged,
                       coalesce(b.returned_pending, 0) as b_returned, coalesce(m.returned, 0) as m_returned
                from inventory_balance b full join sums m on m.sku_id = b.sku_id and m.location_id = b.location_id
                where coalesce(b.sellable, 0) <> coalesce(m.sellable, 0)
                   or coalesce(b.reserved, 0) <> coalesce(m.reserved, 0)
                   or coalesce(b.damaged, 0) <> coalesce(m.damaged, 0)
                   or coalesce(b.returned_pending, 0) <> coalesce(m.returned, 0)
                order by 1, 2 limit :limit""").param("limit", MAX_MISMATCHES)
            .query((rs, n) -> {
                UUID sku = rs.getObject("sku_id", UUID.class);
                UUID location = rs.getObject("location_id", UUID.class);
                for (String q : List.of("sellable", "reserved", "damaged", "returned")) {
                    long b = rs.getLong("b_" + q);
                    long m = rs.getLong("m_" + q);
                    if (b != m && mismatches.size() < MAX_MISMATCHES) {
                        mismatches.add(new Mismatch(sku, location, q, b, m));
                    }
                }
                return sku;
            }).list();
        // The reserved quantity of each balance equals the sum of its active reservations (SM-04, Task 16A).
        jdbc.sql("""
                with active as (
                    select sku_id, location_id, sum(quantity) as reserved from inventory_reservation
                    where state = 'ACTIVE' group by sku_id, location_id)
                select coalesce(b.sku_id, a.sku_id) as sku_id, coalesce(b.location_id, a.location_id) as location_id,
                       coalesce(b.reserved, 0) as b_reserved, coalesce(a.reserved, 0) as a_reserved
                from inventory_balance b full join active a on a.sku_id = b.sku_id and a.location_id = b.location_id
                where coalesce(b.reserved, 0) <> coalesce(a.reserved, 0)
                order by 1, 2 limit :limit""").param("limit", MAX_MISMATCHES)
            .query((rs, n) -> {
                if (mismatches.size() < MAX_MISMATCHES) {
                    mismatches.add(new Mismatch(rs.getObject("sku_id", UUID.class),
                            rs.getObject("location_id", UUID.class), "activeReservations", rs.getLong("b_reserved"),
                            rs.getLong("a_reserved")));
                }
                return 0;
            }).list();
        return new LedgerCheck(clock.instant(), checked, mismatches.isEmpty(), mismatches);
    }

    // ---- customer availability (EP-PRD-03, StockIndicator) -----------------------------------------------------

    /** Offered SKUs only (published, active, priced); unknown or hidden SKUs are left out, never explained. */
    @Transactional(readOnly = true)
    public List<PublicAvailability> publicAvailability(List<UUID> skuIds) {
        if (skuIds == null || skuIds.isEmpty()) {
            throw FieldErrors.invalid("skuIds", "REQUIRED", "Give at least one SKU.");
        }
        Set<UUID> unique = new HashSet<>(skuIds);
        if (unique.size() > MAX_PUBLIC_SKUS) {
            throw FieldErrors.invalid("skuIds", "TOO_MANY", "At most " + MAX_PUBLIC_SKUS + " SKUs per request.");
        }
        List<UUID> offered = jdbc.sql("""
                select s.id from sku s join product p on p.id = s.product_id
                where s.id = any(:ids) and p.state = 'PUBLISHED' and s.is_active and s.price_amount is not null
                order by s.id""").param("ids", unique.toArray(UUID[]::new)).query(UUID.class).list();
        Set<UUID> inStock = available(offered);
        return offered.stream()
            .map(id -> new PublicAvailability(id, inStock.contains(id) ? "IN_STOCK" : "OUT_OF_STOCK")).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Set<UUID> available(Collection<UUID> skuIds) {
        if (skuIds.isEmpty()) {
            return Set.of();
        }
        return new HashSet<>(jdbc.sql("""
                select b.sku_id from inventory_balance b join inventory_location l on l.id = b.location_id and l.is_active
                where b.sku_id = any(:ids) and b.sellable - b.reserved > 0 and not b.on_sales_hold""")
            .param("ids", skuIds.toArray(UUID[]::new)).query(UUID.class).list());
    }

    // ---- archival blockers (SkuArchivalCheck) ------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<String> blockers(Collection<UUID> skuIds) {
        if (skuIds.isEmpty()) {
            return List.of();
        }
        boolean reserved = jdbc.sql("select exists (select 1 from inventory_balance where sku_id = any(:ids)"
                + " and reserved > 0)").param("ids", skuIds.toArray(UUID[]::new)).query(Boolean.class).single();
        return reserved ? List.of("ACTIVE_RESERVATIONS") : List.of();
    }

    // ---- helpers -----------------------------------------------------------------------------------------------

    private static StockRow stockRow(java.sql.ResultSet rs, int n) throws java.sql.SQLException {
        int sellable = rs.getInt("sellable");
        int reserved = rs.getInt("reserved");
        Integer low = (Integer) rs.getObject("low_stock_level");
        return new StockRow(rs.getObject("sku_id", UUID.class), rs.getString("sku_code"),
                rs.getObject("product_id", UUID.class), rs.getString("state"), rs.getString("name_km"),
                rs.getString("name_en"), rs.getBoolean("is_active"), sellable, reserved, sellable - reserved,
                rs.getInt("damaged"), rs.getInt("returned_pending"), rs.getBoolean("on_sales_hold"), low,
                low != null && sellable - reserved <= low, rs.getTimestamp("updated_at").toInstant());
    }

    private static String[] decode(String cursor) {
        try {
            String[] parts = new String(Base64.getUrlDecoder().decode(cursor), StandardCharsets.UTF_8).split("\\|");
            if (parts.length != 2) {
                throw new IllegalArgumentException();
            }
            Instant.parse(parts[0]);
            UUID.fromString(parts[1]);
            return parts;
        } catch (RuntimeException e) {
            throw FieldErrors.invalid("cursor", "INVALID_CURSOR", "The cursor is not valid.");
        }
    }

    private static ProblemException skuNotFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, ProblemCodes.NOT_FOUND, "The SKU does not exist.");
    }
}
