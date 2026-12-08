package app.commerce.inventory.internal;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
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
import app.commerce.catalog.CatalogQuery;
import app.commerce.catalog.SkuSummary;
import app.commerce.inventory.InventoryCodes;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.idempotency.IdempotencyService;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.text.Texts;
import app.commerce.shared.web.FieldErrors;
import app.commerce.shared.web.PageResponse;
import app.commerce.shared.web.Versions;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

/**
 * Goods receiving (FR-SUP-001 to FR-SUP-005, WF-14): a draft records what arrived; confirmation adds the counted
 * sellable units to online sellable stock and the damaged units to damaged stock, exactly once (one RECEIPT movement
 * per line, unique per line). A confirmed receipt is never edited: corrections are adjustments.
 */
@Service
class GoodsReceiptService {

    /** Receipt numbers follow the business calendar (Cambodia, UTC+7). */
    static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Phnom_Penh");
    static final int MAX_LINES = 200;
    static final int MAX_QUANTITY = 1_000_000;

    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final AuditLog audit;
    private final Clock clock;
    private final IdempotencyService idempotency;
    private final CatalogQuery catalog;
    private final InventoryLocations locations;
    private final StockLedger ledger;

    GoodsReceiptService(JdbcClient jdbc, JsonMapper json, AuditLog audit, Clock clock, IdempotencyService idempotency,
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

    record LineInput(UUID skuId, Integer statedQuantity, Integer countedQuantity, Integer damagedQuantity, String note) {
    }

    record ReceiptInput(String sourceDescription, Instant receivedAt, String note, List<LineInput> lines) {
    }

    record LineView(UUID id, UUID skuId, String skuCode, String nameKm, String nameEn, Integer statedQuantity,
            int countedQuantity, int damagedQuantity, int sellableQuantity, Integer difference, String note) {
    }

    record ReceiptView(UUID id, String receiptNumber, String sourceDescription, String state, Instant receivedAt,
            UUID receivedBy, Instant confirmedAt, UUID confirmedBy, String note, List<LineView> lines, int totalCounted,
            int totalDamaged, Instant createdAt, Instant updatedAt, long version) {
    }

    record ReceiptSummary(UUID id, String receiptNumber, String sourceDescription, String state, Instant receivedAt,
            int lineCount, int totalCounted, int totalDamaged, Instant confirmedAt, long version) {
    }

    private record Line(UUID skuId, Integer stated, int counted, int damaged, String note) {
    }

    private record Row(UUID id, String number, String source, String state, Instant receivedAt, UUID receivedBy,
            Instant confirmedAt, UUID confirmedBy, String note, Instant createdAt, Instant updatedAt, long version) {
    }

    // ---- create (EP-RCV-02) ------------------------------------------------------------------------------------

    @PreAuthorize("hasAuthority('INVENTORY_RECEIVE')")
    @Transactional
    public ReceiptView create(String key, ReceiptInput input) {
        UUID actor = CurrentPrincipal.staffId();
        String source = source(input.sourceDescription());
        String note = note("note", input.note());
        Instant receivedAt = receivedAt(input.receivedAt());
        List<Line> lines = lines(input.lines());
        IdempotencyService.Outcome outcome = idempotency.execute("GOODS_RECEIPT_CREATE:" + actor, key,
                json.writeValueAsString(input), "GOODS_RECEIPT", 201, () -> {
                    int year = receivedAt.atZone(BUSINESS_ZONE).getYear();
                    int sequence = jdbc.sql("""
                            insert into goods_receipt_number (year, last_value) values (:year, 1)
                            on conflict (year) do update set last_value = goods_receipt_number.last_value + 1
                            returning last_value""").param("year", year).query(Integer.class).single();
                    String number = "GR-%d-%06d".formatted(year, sequence);
                    UUID id = jdbc.sql("""
                            insert into goods_receipt (receipt_number, source_description, received_at, received_by,
                                note)
                            values (:number, :source, :received, :actor, :note) returning id""")
                        .param("number", number).param("source", source).param("received", Timestamp.from(receivedAt))
                        .param("actor", actor).param("note", note).query(UUID.class).single();
                    writeLines(id, lines);
                    audit.record(AuditEntry.staff(actor, "GOODS_RECEIPT_CREATED").resource("GOODS_RECEIPT", id)
                        .next(summary(number, source, lines)).build());
                    return id;
                });
        return view(outcome.resourceId());
    }

    // ---- edit draft (EP-RCV-04) --------------------------------------------------------------------------------

    @PreAuthorize("hasAuthority('INVENTORY_RECEIVE')")
    @Transactional
    public ReceiptView update(UUID id, long expectedVersion, ReceiptInput input) {
        UUID actor = CurrentPrincipal.staffId();
        String source = source(input.sourceDescription());
        String note = note("note", input.note());
        Instant receivedAt = receivedAt(input.receivedAt());
        List<Line> lines = lines(input.lines());
        Row row = lock(id);
        Versions.check(expectedVersion, row.version());
        requireDraft(row);
        ReceiptView before = view(id);
        jdbc.sql("""
                update goods_receipt set source_description = :source, received_at = :received, note = :note,
                    updated_at = :now, version = version + 1 where id = :id""")
            .param("source", source).param("received", Timestamp.from(receivedAt)).param("note", note)
            .param("now", Timestamp.from(clock.instant())).param("id", id).update();
        jdbc.sql("delete from goods_receipt_line where receipt_id = :id").param("id", id).update();
        writeLines(id, lines);
        List<Line> previousLines = before.lines().stream()
            .map(l -> new Line(l.skuId(), l.statedQuantity(), l.countedQuantity(), l.damagedQuantity(), l.note()))
            .toList();
        audit.record(AuditEntry.staff(actor, "GOODS_RECEIPT_UPDATED").resource("GOODS_RECEIPT", id)
            .previous(summary(row.number(), row.source(), previousLines)).next(summary(row.number(), source, lines))
            .build());
        return view(id);
    }

    // ---- confirm (EP-RCV-05) -----------------------------------------------------------------------------------

    @PreAuthorize("hasAuthority('INVENTORY_RECEIVE')")
    @Transactional
    public ReceiptView confirm(UUID id, long expectedVersion) {
        UUID actor = CurrentPrincipal.staffId();
        UUID location = locations.active();
        // Lock order (DATABASE_DESIGN.md Section 9.3): the receipt first, then balances in SKU order.
        Row row = lock(id);
        Versions.check(expectedVersion, row.version());
        requireDraft(row);
        record Stored(UUID lineId, UUID skuId, int counted, int damaged) {
        }
        List<Stored> lines = jdbc.sql("select id, sku_id, counted_quantity, damaged_quantity from goods_receipt_line"
                + " where receipt_id = :id").param("id", id)
            .query((rs, n) -> new Stored(rs.getObject("id", UUID.class), rs.getObject("sku_id", UUID.class),
                    rs.getInt("counted_quantity"), rs.getInt("damaged_quantity")))
            .list();
        if (lines.stream().mapToInt(Stored::counted).sum() == 0) {
            throw new ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, ProblemCodes.VALIDATION_FAILED,
                    "A receipt needs at least one counted unit before it is confirmed.");
        }
        Map<UUID, SkuSummary> skus = catalog.skus(lines.stream().map(Stored::skuId).toList());
        for (Stored line : lines) {
            if (skus.get(line.skuId()).archived()) {
                throw archived(line.skuId());
            }
        }
        List<StockLedger.Change> changes = new ArrayList<>();
        for (Stored line : lines) {
            changes.add(new StockLedger.Change(line.skuId(), "RECEIPT", "GOODS_RECEIPT_LINE", line.lineId(),
                    new StockLedger.Delta(line.counted() - line.damaged(), 0, line.damaged(), 0)));
        }
        ledger.apply(location, "Goods receipt " + row.number(), actor, changes);
        int updated = jdbc.sql("""
                update goods_receipt set state = 'CONFIRMED', confirmed_at = :now, confirmed_by = :actor,
                    updated_at = :now, version = version + 1 where id = :id and state = 'DRAFT'""")
            .param("now", Timestamp.from(clock.instant())).param("actor", actor).param("id", id).update();
        if (updated != 1) {
            throw new IllegalStateException("Receipt changed under its lock");
        }
        Map<String, Object> next = new LinkedHashMap<>();
        next.put("state", "CONFIRMED");
        next.put("receiptNumber", row.number());
        next.put("sellableAdded", lines.stream().mapToInt(l -> l.counted() - l.damaged()).sum());
        next.put("damagedAdded", lines.stream().mapToInt(Stored::damaged).sum());
        audit.record(AuditEntry.staff(actor, "GOODS_RECEIPT_CONFIRMED").resource("GOODS_RECEIPT", id)
            .previous(Map.of("state", "DRAFT")).next(next).build());
        return view(id);
    }

    // ---- queries (EP-RCV-01, EP-RCV-03) ------------------------------------------------------------------------

    @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
    @Transactional(readOnly = true)
    public ReceiptView get(UUID id) {
        return view(id);
    }

    @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
    @Transactional(readOnly = true)
    public PageResponse<ReceiptSummary> list(String state, UUID skuId, String q, int page, int size) {
        StringBuilder where = new StringBuilder("true");
        Map<String, Object> params = new HashMap<>();
        if (state != null) {
            if (!state.equals("DRAFT") && !state.equals("CONFIRMED")) {
                throw FieldErrors.invalid("state", "UNKNOWN", "The state is DRAFT or CONFIRMED.");
            }
            where.append(" and r.state = :state");
            params.put("state", state);
        }
        if (skuId != null) {
            where.append(" and exists (select 1 from goods_receipt_line l where l.receipt_id = r.id"
                    + " and l.sku_id = :sku)");
            params.put("sku", skuId);
        }
        if (q != null && !q.isBlank()) {
            where.append(" and (r.receipt_number ilike :q or r.source_description ilike :q)");
            params.put("q", "%" + like(q.strip()) + "%");
        }
        long total = jdbc.sql("select count(*) from goods_receipt r where " + where).params(params).query(Long.class)
            .single();
        params.put("limit", size);
        params.put("offset", (long) page * size);
        List<ReceiptSummary> items = jdbc.sql("""
                select r.*, coalesce(t.lines, 0) as lines, coalesce(t.counted, 0) as counted,
                       coalesce(t.damaged, 0) as damaged
                from goods_receipt r
                left join (select receipt_id, count(*) as lines, sum(counted_quantity) as counted,
                                  sum(damaged_quantity) as damaged
                           from goods_receipt_line group by receipt_id) t on t.receipt_id = r.id
                where """ + where + " order by r.received_at desc, r.id desc limit :limit offset :offset")
            .params(params)
            .query((rs, n) -> new ReceiptSummary(rs.getObject("id", UUID.class), rs.getString("receipt_number"),
                    rs.getString("source_description"), rs.getString("state"),
                    rs.getTimestamp("received_at").toInstant(), rs.getInt("lines"), rs.getInt("counted"),
                    rs.getInt("damaged"), instant(rs.getTimestamp("confirmed_at")), rs.getLong("version")))
            .list();
        return PageResponse.of(items, page, size, total);
    }

    // ---- helpers -----------------------------------------------------------------------------------------------

    private ReceiptView view(UUID id) {
        Row row = jdbc.sql("select * from goods_receipt where id = :id").param("id", id).query(GoodsReceiptService::row)
            .optional().orElseThrow(GoodsReceiptService::notFound);
        record Raw(UUID id, UUID skuId, Integer stated, int counted, int damaged, String note) {
        }
        List<Raw> raw = jdbc.sql("select * from goods_receipt_line where receipt_id = :id order by id").param("id", id)
            .query((rs, n) -> new Raw(rs.getObject("id", UUID.class), rs.getObject("sku_id", UUID.class),
                    (Integer) rs.getObject("stated_quantity"), rs.getInt("counted_quantity"),
                    rs.getInt("damaged_quantity"), rs.getString("note")))
            .list();
        Map<UUID, SkuSummary> skus = catalog.skus(raw.stream().map(Raw::skuId).toList());
        List<LineView> lines = raw.stream().map(l -> {
            SkuSummary sku = skus.get(l.skuId());
            return new LineView(l.id(), l.skuId(), sku.skuCode(), sku.nameKm(), sku.nameEn(), l.stated(), l.counted(),
                    l.damaged(), l.counted() - l.damaged(), l.stated() == null ? null : l.counted() - l.stated(),
                    l.note());
        }).toList();
        return new ReceiptView(row.id(), row.number(), row.source(), row.state(), row.receivedAt(), row.receivedBy(),
                row.confirmedAt(), row.confirmedBy(), row.note(), lines, raw.stream().mapToInt(Raw::counted).sum(),
                raw.stream().mapToInt(Raw::damaged).sum(), row.createdAt(), row.updatedAt(), row.version());
    }

    private List<Line> lines(List<LineInput> input) {
        if (input == null || input.isEmpty()) {
            throw FieldErrors.invalid("lines", "REQUIRED", "A receipt has at least one line.");
        }
        if (input.size() > MAX_LINES) {
            throw FieldErrors.invalid("lines", "TOO_MANY", "At most " + MAX_LINES + " lines per receipt.");
        }
        Set<UUID> seen = new HashSet<>();
        List<Line> lines = new ArrayList<>();
        for (int i = 0; i < input.size(); i++) {
            LineInput l = input.get(i);
            String field = "lines[" + i + "]";
            if (l == null || l.skuId() == null) {
                throw FieldErrors.invalid(field + ".skuId", "REQUIRED", "A SKU is required.");
            }
            if (!seen.add(l.skuId())) {
                throw FieldErrors.invalid(field + ".skuId", "DUPLICATE", "Each SKU appears once per receipt.");
            }
            int counted = quantity(field + ".countedQuantity", l.countedQuantity(), true);
            int damaged = l.damagedQuantity() == null ? 0 : quantity(field + ".damagedQuantity", l.damagedQuantity(),
                    true);
            if (damaged > counted) {
                throw FieldErrors.invalid(field + ".damagedQuantity", "EXCEEDS_COUNTED",
                        "Damaged units are part of the counted units.");
            }
            Integer stated = l.statedQuantity() == null ? null
                    : quantity(field + ".statedQuantity", l.statedQuantity(), true);
            lines.add(new Line(l.skuId(), stated, counted, damaged, note(field + ".note", l.note())));
        }
        Map<UUID, SkuSummary> skus = catalog.skus(seen);
        for (int i = 0; i < lines.size(); i++) {
            SkuSummary sku = skus.get(lines.get(i).skuId());
            if (sku == null) {
                throw FieldErrors.invalid("lines[" + i + "].skuId", "UNKNOWN", "The SKU does not exist.");
            }
            if (sku.archived()) {
                throw archived(sku.id());
            }
        }
        return lines;
    }

    private void writeLines(UUID receiptId, List<Line> lines) {
        for (Line l : lines) {
            jdbc.sql("""
                    insert into goods_receipt_line (receipt_id, sku_id, stated_quantity, counted_quantity,
                        damaged_quantity, note)
                    values (:receipt, :sku, :stated, :counted, :damaged, :note)""")
                .param("receipt", receiptId).param("sku", l.skuId()).param("stated", l.stated())
                .param("counted", l.counted()).param("damaged", l.damaged()).param("note", l.note()).update();
        }
    }

    private static Map<String, Object> summary(String number, String source, List<Line> lines) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("receiptNumber", number);
        map.put("sourceDescription", source);
        List<Map<String, Object>> items = new ArrayList<>();
        for (Line l : lines) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("skuId", l.skuId().toString());
            item.put("stated", l.stated());
            item.put("counted", l.counted());
            item.put("damaged", l.damaged());
            items.add(item);
        }
        map.put("lines", items);
        return map;
    }

    static int quantity(String field, Integer value, boolean zeroAllowed) {
        if (value == null) {
            throw FieldErrors.invalid(field, "REQUIRED", "A quantity is required.");
        }
        if (value < (zeroAllowed ? 0 : 1) || value > MAX_QUANTITY) {
            throw FieldErrors.invalid(field, "OUT_OF_RANGE",
                    "The quantity is between " + (zeroAllowed ? 0 : 1) + " and " + MAX_QUANTITY + ".");
        }
        return value;
    }

    private static String source(String value) {
        String text = value == null ? null : Texts.cleanOrNull(value);
        if (text == null || text.isEmpty() || Texts.codePoints(text) > 500) {
            throw FieldErrors.invalid("sourceDescription", "REQUIRED",
                    "Describe where the goods came from, up to 500 characters.");
        }
        return text;
    }

    static String note(String field, String value) {
        String text = value == null ? null : Texts.cleanOrNull(value);
        if (text != null && Texts.codePoints(text) > 1000) {
            throw FieldErrors.invalid(field, "TOO_LONG", "At most 1000 characters.");
        }
        return text == null || text.isEmpty() ? null : text;
    }

    private Instant receivedAt(Instant value) {
        Instant now = clock.instant();
        if (value == null) {
            return now;
        }
        if (value.isAfter(now.plusSeconds(300))) {
            throw FieldErrors.invalid("receivedAt", "IN_FUTURE", "Goods cannot be received in the future.");
        }
        return value;
    }

    private Row lock(UUID id) {
        return jdbc.sql("select * from goods_receipt where id = :id for update").param("id", id)
            .query(GoodsReceiptService::row).optional().orElseThrow(GoodsReceiptService::notFound);
    }

    private static void requireDraft(Row row) {
        if (!"DRAFT".equals(row.state())) {
            throw new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                    "A confirmed receipt cannot change; record an adjustment instead.",
                    Map.of("currentState", row.state()));
        }
    }

    static ProblemException archived(UUID skuId) {
        return new ProblemException(HttpStatus.CONFLICT, InventoryCodes.SKU_ARCHIVED,
                "The SKU belongs to an archived product and cannot receive stock.", Map.of("skuId", skuId.toString()));
    }

    private static Row row(java.sql.ResultSet rs, int n) throws java.sql.SQLException {
        return new Row(rs.getObject("id", UUID.class), rs.getString("receipt_number"),
                rs.getString("source_description"), rs.getString("state"), rs.getTimestamp("received_at").toInstant(),
                rs.getObject("received_by", UUID.class), instant(rs.getTimestamp("confirmed_at")),
                rs.getObject("confirmed_by", UUID.class), rs.getString("note"),
                rs.getTimestamp("created_at").toInstant(), rs.getTimestamp("updated_at").toInstant(),
                rs.getLong("version"));
    }

    static Instant instant(Timestamp value) {
        return value == null ? null : value.toInstant();
    }

    static String like(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    static ProblemException notFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, ProblemCodes.NOT_FOUND, "The goods receipt does not exist.");
    }
}
