package app.commerce.inventory.internal;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.catalog.CatalogQuery;
import app.commerce.catalog.SkuSummary;
import app.commerce.inventory.InventoryCodes;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.idempotency.IdempotencyService;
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
 * Physical counts and sales holds (FR-INV-012, FR-INV-024, NFR-INT-009). A count records what was found against the
 * recorded sellable stock; a difference opens a discrepancy, which is resolved with a reason. A count never changes
 * stock: a correction is a separate, approved adjustment. A sales hold stops a SKU from being offered while a problem
 * is investigated (BA-A05: SALES_HOLD_MANAGE, granted to the Inventory Manager role on 2026-12-08); it changes no
 * quantity, so it writes no movement, but it is audited.
 */
@Service
class StockControlService {

    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final AuditLog audit;
    private final Clock clock;
    private final IdempotencyService idempotency;
    private final CatalogQuery catalog;
    private final InventoryLocations locations;
    private final StockLedger ledger;

    StockControlService(JdbcClient jdbc, JsonMapper json, AuditLog audit, Clock clock, IdempotencyService idempotency,
            CatalogQuery catalog, InventoryLocations locations, StockLedger ledger) {
        this.jdbc = jdbc;
        this.json = json;
        this.audit = audit;
        this.clock = clock;
        this.idempotency = idempotency;
        this.catalog = catalog;
        this.locations = locations;
        this.ledger = ledger;
    }

    record CountInput(UUID skuId, Integer countedQuantity, String note) {
    }

    record CountView(UUID id, UUID skuId, String skuCode, int recordedSellable, int recordedReserved,
            int countedQuantity, int difference, String discrepancyState, UUID countedBy, Instant countedAt,
            String note, UUID resolvedBy, Instant resolvedAt, String resolutionReason, long version) {
    }

    record HoldInput(UUID skuId, String reason, UUID stockCountId) {
    }

    record HoldView(UUID id, UUID skuId, String skuCode, UUID stockCountId, UUID placedBy, String placedReason,
            Instant placedAt, UUID liftedBy, String liftedReason, Instant liftedAt) {
    }

    // ---- counts (EP-REC-01 to EP-REC-04) -----------------------------------------------------------------------

    @PreAuthorize("hasAuthority('INVENTORY_COUNT')")
    @Transactional
    public CountView recordCount(String key, CountInput input) {
        UUID actor = CurrentPrincipal.staffId();
        SkuSummary sku = sku(input.skuId());
        int counted = GoodsReceiptService.quantity("countedQuantity", input.countedQuantity(), true);
        String note = GoodsReceiptService.note("note", input.note());
        UUID location = locations.active();
        IdempotencyService.Outcome outcome = idempotency.execute("STOCK_COUNT:" + actor, key,
                json.writeValueAsString(input), "STOCK_COUNT", 201, () -> {
                    // The balance is locked so the snapshot is exact at the moment of the count.
                    StockLedger.Balance balance = ledger.lock(sku.id(), location);
                    String state = counted == balance.sellable() ? "NONE" : "OPEN";
                    Timestamp now = Timestamp.from(clock.instant());
                    UUID id = jdbc.sql("""
                            insert into stock_count (sku_id, location_id, recorded_sellable, recorded_reserved,
                                counted_quantity, discrepancy_state, counted_by, counted_at, note)
                            values (:sku, :location, :sellable, :reserved, :counted, :state, :actor, :now, :note)
                            returning id""")
                        .param("sku", sku.id()).param("location", location).param("sellable", balance.sellable())
                        .param("reserved", balance.reserved()).param("counted", counted).param("state", state)
                        .param("actor", actor).param("now", now).param("note", note).query(UUID.class).single();
                    Map<String, Object> next = new LinkedHashMap<>();
                    next.put("skuId", sku.id().toString());
                    next.put("recordedSellable", balance.sellable());
                    next.put("countedQuantity", counted);
                    next.put("discrepancyState", state);
                    audit.record(AuditEntry.staff(actor, "STOCK_COUNT_RECORDED").resource("STOCK_COUNT", id).next(next)
                        .build());
                    return id;
                });
        return count(outcome.resourceId());
    }

    @PreAuthorize("hasAuthority('INVENTORY_COUNT')")
    @Transactional
    public CountView resolveCount(UUID id, long expectedVersion, String reasonInput) {
        UUID actor = CurrentPrincipal.staffId();
        String reason = InventoryText.reason("reason", reasonInput);
        CountView current = jdbc.sql("select c.*, s.sku_code from stock_count c join sku s on s.id = c.sku_id"
                + " where c.id = :id for update of c").param("id", id).query(StockControlService::countRow).optional()
            .orElseThrow(() -> notFound("count"));
        Versions.check(expectedVersion, current.version());
        if (!"OPEN".equals(current.discrepancyState())) {
            throw new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                    "Only an open discrepancy can be resolved.", Map.of("currentState", current.discrepancyState()));
        }
        Timestamp now = Timestamp.from(clock.instant());
        jdbc.sql("""
                update stock_count set discrepancy_state = 'RESOLVED', resolved_by = :actor, resolved_at = :now,
                    resolution_reason = :reason, updated_at = :now, version = version + 1 where id = :id""")
            .param("actor", actor).param("now", now).param("reason", reason).param("id", id).update();
        audit.record(AuditEntry.staff(actor, "STOCK_COUNT_RESOLVED").resource("STOCK_COUNT", id)
            .previous(Map.of("discrepancyState", "OPEN")).next(Map.of("discrepancyState", "RESOLVED")).reason(reason)
            .build());
        return count(id);
    }

    @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
    @Transactional(readOnly = true)
    public CountView getCount(UUID id) {
        return count(id);
    }

    @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
    @Transactional(readOnly = true)
    public PageResponse<CountView> counts(String state, UUID skuId, int page, int size) {
        StringBuilder where = new StringBuilder("true");
        Map<String, Object> params = new HashMap<>();
        if (state != null) {
            if (!List.of("NONE", "OPEN", "RESOLVED").contains(state)) {
                throw FieldErrors.invalid("discrepancyState", "UNKNOWN", "The state is NONE, OPEN, or RESOLVED.");
            }
            where.append(" and c.discrepancy_state = :state");
            params.put("state", state);
        }
        if (skuId != null) {
            where.append(" and c.sku_id = :sku");
            params.put("sku", skuId);
        }
        long total = jdbc.sql("select count(*) from stock_count c where " + where).params(params).query(Long.class)
            .single();
        params.put("limit", size);
        params.put("offset", (long) page * size);
        List<CountView> items = jdbc.sql("select c.*, s.sku_code from stock_count c join sku s on s.id = c.sku_id"
                + " where " + where + " order by c.counted_at desc, c.id desc limit :limit offset :offset")
            .params(params).query(StockControlService::countRow).list();
        return PageResponse.of(items, page, size, total);
    }

    private CountView count(UUID id) {
        return jdbc.sql("select c.*, s.sku_code from stock_count c join sku s on s.id = c.sku_id where c.id = :id")
            .param("id", id).query(StockControlService::countRow).optional().orElseThrow(() -> notFound("count"));
    }

    private static CountView countRow(java.sql.ResultSet rs, int n) throws java.sql.SQLException {
        int counted = rs.getInt("counted_quantity");
        int sellable = rs.getInt("recorded_sellable");
        return new CountView(rs.getObject("id", UUID.class), rs.getObject("sku_id", UUID.class),
                rs.getString("sku_code"), sellable, rs.getInt("recorded_reserved"), counted, counted - sellable,
                rs.getString("discrepancy_state"), rs.getObject("counted_by", UUID.class),
                rs.getTimestamp("counted_at").toInstant(), rs.getString("note"),
                rs.getObject("resolved_by", UUID.class), GoodsReceiptService.instant(rs.getTimestamp("resolved_at")),
                rs.getString("resolution_reason"), rs.getLong("version"));
    }

    // ---- sales holds (EP-REC-05, EP-REC-06) --------------------------------------------------------------------

    @PreAuthorize("hasAuthority('SALES_HOLD_MANAGE')")
    @Transactional
    public HoldView placeHold(HoldInput input) {
        UUID actor = CurrentPrincipal.staffId();
        SkuSummary sku = sku(input.skuId());
        String reason = InventoryText.reason("reason", input.reason());
        if (input.stockCountId() != null && !jdbc.sql(
                "select exists (select 1 from stock_count where id = :id and sku_id = :sku)")
            .param("id", input.stockCountId()).param("sku", sku.id()).query(Boolean.class).single()) {
            throw FieldErrors.invalid("stockCountId", "UNKNOWN", "The count does not exist for this SKU.");
        }
        UUID location = locations.active();
        StockLedger.Balance balance = ledger.lock(sku.id(), location);
        if (balance.onSalesHold()) {
            throw alreadyOnHold();
        }
        Timestamp now = Timestamp.from(clock.instant());
        UUID id;
        try {
            id = jdbc.sql("""
                    insert into sales_hold (sku_id, location_id, stock_count_id, placed_by, placed_reason, placed_at)
                    values (:sku, :location, :count, :actor, :reason, :now) returning id""")
                .param("sku", sku.id()).param("location", location).param("count", input.stockCountId())
                .param("actor", actor).param("reason", reason).param("now", now).query(UUID.class).single();
        } catch (DuplicateKeyException e) {
            throw alreadyOnHold();
        }
        setHold(sku.id(), location, true, now);
        audit.record(AuditEntry.staff(actor, "SALES_HOLD_PLACED").resource("SALES_HOLD", id)
            .next(Map.of("skuId", sku.id().toString(), "onSalesHold", true)).reason(reason).build());
        return hold(id);
    }

    @PreAuthorize("hasAuthority('SALES_HOLD_MANAGE')")
    @Transactional
    public HoldView liftHold(UUID id, String reasonInput) {
        UUID actor = CurrentPrincipal.staffId();
        String reason = InventoryText.reason("reason", reasonInput);
        record Row(UUID skuId, UUID locationId, Timestamp liftedAt) {
        }
        Row row = jdbc.sql("select sku_id, location_id, lifted_at from sales_hold where id = :id for update")
            .param("id", id).query((rs, n) -> new Row(rs.getObject("sku_id", UUID.class),
                    rs.getObject("location_id", UUID.class), rs.getTimestamp("lifted_at")))
            .optional().orElseThrow(() -> notFound("sales hold"));
        if (row.liftedAt() != null) {
            throw new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                    "The sales hold was already lifted.", Map.of("currentState", "LIFTED"));
        }
        ledger.lock(row.skuId(), row.locationId());
        Timestamp now = Timestamp.from(clock.instant());
        jdbc.sql("update sales_hold set lifted_by = :actor, lifted_reason = :reason, lifted_at = :now where id = :id")
            .param("actor", actor).param("reason", reason).param("now", now).param("id", id).update();
        setHold(row.skuId(), row.locationId(), false, now);
        audit.record(AuditEntry.staff(actor, "SALES_HOLD_LIFTED").resource("SALES_HOLD", id)
            .previous(Map.of("onSalesHold", true)).next(Map.of("skuId", row.skuId().toString(), "onSalesHold", false))
            .reason(reason).build());
        return hold(id);
    }

    @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
    @Transactional(readOnly = true)
    public PageResponse<HoldView> holds(Boolean open, UUID skuId, int page, int size) {
        StringBuilder where = new StringBuilder("true");
        Map<String, Object> params = new HashMap<>();
        if (open != null) {
            where.append(open ? " and h.lifted_at is null" : " and h.lifted_at is not null");
        }
        if (skuId != null) {
            where.append(" and h.sku_id = :sku");
            params.put("sku", skuId);
        }
        long total = jdbc.sql("select count(*) from sales_hold h where " + where).params(params).query(Long.class)
            .single();
        params.put("limit", size);
        params.put("offset", (long) page * size);
        List<HoldView> items = jdbc.sql("select h.*, s.sku_code from sales_hold h join sku s on s.id = h.sku_id where "
                + where + " order by h.placed_at desc, h.id desc limit :limit offset :offset").params(params)
            .query(StockControlService::holdRow).list();
        return PageResponse.of(items, page, size, total);
    }

    private void setHold(UUID skuId, UUID location, boolean onHold, Timestamp now) {
        jdbc.sql("""
                update inventory_balance set on_sales_hold = :hold, version = version + 1, updated_at = :now
                where sku_id = :sku and location_id = :location""")
            .param("hold", onHold).param("now", now).param("sku", skuId).param("location", location).update();
    }

    private HoldView hold(UUID id) {
        return jdbc.sql("select h.*, s.sku_code from sales_hold h join sku s on s.id = h.sku_id where h.id = :id")
            .param("id", id).query(StockControlService::holdRow).single();
    }

    private static HoldView holdRow(java.sql.ResultSet rs, int n) throws java.sql.SQLException {
        return new HoldView(rs.getObject("id", UUID.class), rs.getObject("sku_id", UUID.class), rs.getString("sku_code"),
                rs.getObject("stock_count_id", UUID.class), rs.getObject("placed_by", UUID.class),
                rs.getString("placed_reason"), rs.getTimestamp("placed_at").toInstant(),
                rs.getObject("lifted_by", UUID.class), rs.getString("lifted_reason"),
                GoodsReceiptService.instant(rs.getTimestamp("lifted_at")));
    }

    private SkuSummary sku(UUID skuId) {
        if (skuId == null) {
            throw FieldErrors.invalid("skuId", "REQUIRED", "A SKU is required.");
        }
        return catalog.sku(skuId).orElseThrow(() -> FieldErrors.invalid("skuId", "UNKNOWN", "The SKU does not exist."));
    }

    private static ProblemException alreadyOnHold() {
        return new ProblemException(HttpStatus.CONFLICT, InventoryCodes.ALREADY_ON_HOLD,
                "The SKU is already on sales hold.");
    }

    private static ProblemException notFound(String what) {
        return new ProblemException(HttpStatus.NOT_FOUND, ProblemCodes.NOT_FOUND, "The " + what + " does not exist.");
    }
}
