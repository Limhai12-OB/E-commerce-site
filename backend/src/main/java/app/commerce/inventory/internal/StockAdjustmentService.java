package app.commerce.inventory.internal;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import app.commerce.approval.ApprovalState;
import app.commerce.approval.ApprovalStateChanged;
import app.commerce.approval.ApprovalView;
import app.commerce.approval.Approvals;
import app.commerce.approval.NewApprovalRequest;
import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.catalog.CatalogQuery;
import app.commerce.catalog.SkuSummary;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.idempotency.IdempotencyService;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.web.FieldErrors;
import app.commerce.shared.web.PageResponse;

import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

/**
 * Stock adjustments (FR-INV-009 to FR-INV-011, WF-16, UBD-45): requested with a reason, approved by someone else
 * (ADJUSTMENT_APPROVE; the approval engine refuses self-approval), and executed through the engine, which calls
 * {@link StockAdjustmentExecutor}. The adjustment row mirrors the request's state, kept in step by {@link #onApprovalChanged}.
 * Execution re-checks the row against the approved proposal and refuses to remove reserved stock (409
 * {@code BLOCKED_BY_RESERVATIONS}); the request then stays approved.
 */
@Service
class StockAdjustmentService {

    static final String OPERATION = "STOCK_ADJUSTMENT";

    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final AuditLog audit;
    private final Clock clock;
    private final IdempotencyService idempotency;
    private final Approvals approvals;
    private final CatalogQuery catalog;
    private final InventoryLocations locations;
    private final StockLedger ledger;

    StockAdjustmentService(JdbcClient jdbc, JsonMapper json, AuditLog audit, Clock clock,
            IdempotencyService idempotency, Approvals approvals, CatalogQuery catalog, InventoryLocations locations,
            StockLedger ledger) {
        this.jdbc = jdbc;
        this.json = json;
        this.audit = audit;
        this.clock = clock;
        this.idempotency = idempotency;
        this.approvals = approvals;
        this.catalog = catalog;
        this.locations = locations;
        this.ledger = ledger;
    }

    record AdjustmentInput(UUID skuId, String bucket, Integer quantityDelta, String reason, String evidenceNote,
            UUID stockCountId) {
    }

    /** The approved proposal: exactly what the executor applies (NewApprovalRequest contract). */
    record Proposal(UUID adjustmentId, UUID skuId, UUID locationId, String bucket, int quantityDelta) {
    }

    record AdjustmentView(UUID id, UUID skuId, String skuCode, String bucket, int quantityDelta, String reason,
            String evidenceNote, String state, UUID stockCountId, UUID approvalRequestId, UUID requestedBy,
            UUID executedBy, Instant executedAt, Instant createdAt, Instant updatedAt, long version) {
    }

    // ---- request (EP-ADJ-02) -----------------------------------------------------------------------------------

    @PreAuthorize("hasAuthority('ADJUSTMENT_REQUEST')")
    @Transactional
    public AdjustmentView request(String key, AdjustmentInput input) {
        UUID actor = CurrentPrincipal.staffId();
        if (input.skuId() == null) {
            throw FieldErrors.invalid("skuId", "REQUIRED", "A SKU is required.");
        }
        String bucket = input.bucket() == null ? "SELLABLE" : input.bucket();
        if (!bucket.equals("SELLABLE") && !bucket.equals("DAMAGED")) {
            throw FieldErrors.invalid("bucket", "UNKNOWN", "The bucket is SELLABLE or DAMAGED.");
        }
        Integer delta = input.quantityDelta();
        if (delta == null || delta == 0 || Math.abs((long) delta) > GoodsReceiptService.MAX_QUANTITY) {
            throw FieldErrors.invalid("quantityDelta", "OUT_OF_RANGE",
                    "The change is a non-zero whole number of at most " + GoodsReceiptService.MAX_QUANTITY + ".");
        }
        String reason = InventoryText.reason("reason", input.reason());
        String evidence = GoodsReceiptService.note("evidenceNote", input.evidenceNote());
        SkuSummary sku = catalog.sku(input.skuId())
            .orElseThrow(() -> FieldErrors.invalid("skuId", "UNKNOWN", "The SKU does not exist."));
        if (delta > 0 && sku.archived()) {
            throw GoodsReceiptService.archived(sku.id());
        }
        if (input.stockCountId() != null && !jdbc.sql(
                "select exists (select 1 from stock_count where id = :id and sku_id = :sku)")
            .param("id", input.stockCountId()).param("sku", sku.id()).query(Boolean.class).single()) {
            throw FieldErrors.invalid("stockCountId", "UNKNOWN", "The count does not exist for this SKU.");
        }
        UUID location = locations.active();
        IdempotencyService.Outcome outcome = idempotency.execute("STOCK_ADJUSTMENT:" + actor, key,
                json.writeValueAsString(input), "STOCK_ADJUSTMENT", 201, () -> {
                    UUID id = UUID.randomUUID();
                    Proposal proposal = new Proposal(id, sku.id(), location, bucket, delta);
                    ApprovalView approval = approvals.request(new NewApprovalRequest(OPERATION, OPERATION, id,
                            proposal, reason));
                    jdbc.sql("""
                            insert into stock_adjustment (id, sku_id, location_id, bucket, quantity_delta, reason,
                                evidence_note, state, stock_count_id, approval_request_id, requested_by)
                            values (:id, :sku, :location, :bucket, :delta, :reason, :evidence, :state, :count,
                                :approval, :actor)""")
                        .param("id", id).param("sku", sku.id()).param("location", location).param("bucket", bucket)
                        .param("delta", delta).param("reason", reason).param("evidence", evidence)
                        .param("state", state(approval.state())).param("count", input.stockCountId())
                        .param("approval", approval.id()).param("actor", actor).update();
                    Map<String, Object> next = new LinkedHashMap<>();
                    next.put("skuId", sku.id().toString());
                    next.put("bucket", bucket);
                    next.put("quantityDelta", delta);
                    next.put("state", state(approval.state()));
                    audit.record(AuditEntry.staff(actor, "STOCK_ADJUSTMENT_REQUESTED").resource("STOCK_ADJUSTMENT", id)
                        .next(next).reason(reason).approval(approval.id()).build());
                    return id;
                });
        return view(outcome.resourceId());
    }

    /** Keeps the adjustment's state in step with its approval request; execution itself is recorded above. */
    @EventListener
    public void onApprovalChanged(ApprovalStateChanged event) {
        if (!OPERATION.equals(event.operationType()) || event.state() == ApprovalState.EXECUTED) {
            return;
        }
        jdbc.sql("""
                update stock_adjustment set state = :state, updated_at = :now, version = version + 1
                where approval_request_id = :approval and state not in ('EXECUTED', :state)""")
            .param("state", state(event.state())).param("now", Timestamp.from(clock.instant()))
            .param("approval", event.approvalRequestId()).update();
    }

    /** The adjustment's name for its approval request's state (SM: PENDING is PENDING_APPROVAL here). */
    static String state(ApprovalState state) {
        return state == ApprovalState.PENDING ? "PENDING_APPROVAL" : state.name();
    }

    // ---- queries (EP-ADJ-01, EP-ADJ-03) ------------------------------------------------------------------------

    @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
    @Transactional(readOnly = true)
    public AdjustmentView get(UUID id) {
        return view(id);
    }

    @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
    @Transactional(readOnly = true)
    public PageResponse<AdjustmentView> list(String state, UUID skuId, int page, int size) {
        StringBuilder where = new StringBuilder("true");
        Map<String, Object> params = new HashMap<>();
        if (state != null) {
            if (!List.of("PENDING_APPROVAL", "APPROVED", "REJECTED", "WITHDRAWN", "EXECUTED").contains(state)) {
                throw FieldErrors.invalid("state", "UNKNOWN", "Unknown state.");
            }
            where.append(" and a.state = :state");
            params.put("state", state);
        }
        if (skuId != null) {
            where.append(" and a.sku_id = :sku");
            params.put("sku", skuId);
        }
        long total = jdbc.sql("select count(*) from stock_adjustment a where " + where).params(params)
            .query(Long.class).single();
        params.put("limit", size);
        params.put("offset", (long) page * size);
        List<AdjustmentView> items = jdbc.sql("select a.*, s.sku_code from stock_adjustment a join sku s on"
                + " s.id = a.sku_id where " + where + " order by a.created_at desc, a.id desc limit :limit offset :offset")
            .params(params).query(StockAdjustmentService::row).list();
        return PageResponse.of(items, page, size, total);
    }

    private AdjustmentView view(UUID id) {
        return jdbc.sql("select a.*, s.sku_code from stock_adjustment a join sku s on s.id = a.sku_id where a.id = :id")
            .param("id", id).query(StockAdjustmentService::row).optional()
            .orElseThrow(() -> new ProblemException(HttpStatus.NOT_FOUND, ProblemCodes.NOT_FOUND,
                    "The adjustment does not exist."));
    }

    private static AdjustmentView row(java.sql.ResultSet rs, int n) throws java.sql.SQLException {
        return new AdjustmentView(rs.getObject("id", UUID.class), rs.getObject("sku_id", UUID.class),
                rs.getString("sku_code"), rs.getString("bucket"), rs.getInt("quantity_delta"), rs.getString("reason"),
                rs.getString("evidence_note"), rs.getString("state"), rs.getObject("stock_count_id", UUID.class),
                rs.getObject("approval_request_id", UUID.class), rs.getObject("requested_by", UUID.class),
                rs.getObject("executed_by", UUID.class), GoodsReceiptService.instant(rs.getTimestamp("executed_at")),
                rs.getTimestamp("created_at").toInstant(), rs.getTimestamp("updated_at").toInstant(),
                rs.getLong("version"));
    }

}
