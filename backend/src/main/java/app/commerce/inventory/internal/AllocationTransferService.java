package app.commerce.inventory.internal;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import app.commerce.approval.ApprovalCodes;
import app.commerce.approval.Approvals;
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

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

/**
 * Allocation transfers (FR-INV-007, FR-INV-008): stock moved between the physical store, which the platform does not
 * track (SEL-04), and the online allocation at the one active location. TO_ONLINE adds sellable stock; FROM_ONLINE
 * removes available stock only. UBD-61 (owner decision 2026-12-08): no second approval, so a transfer completes when
 * it is recorded by staff with TRANSFER_REQUEST or TRANSFER_RECORD. The policy is still read from the approval
 * policy table, so the operation refuses if the policy is undecided or is changed to require approval.
 */
@Service
class AllocationTransferService {

    static final String OPERATION = "ALLOCATION_TRANSFER";

    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final AuditLog audit;
    private final Clock clock;
    private final IdempotencyService idempotency;
    private final Approvals approvals;
    private final CatalogQuery catalog;
    private final InventoryLocations locations;
    private final StockLedger ledger;

    AllocationTransferService(JdbcClient jdbc, JsonMapper json, AuditLog audit, Clock clock,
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

    record TransferInput(UUID skuId, String direction, Integer quantity, String reason) {
    }

    record TransferView(UUID id, UUID skuId, String skuCode, String direction, int quantity, String reason,
            String state, UUID performedBy, Instant completedAt, int sellableAfter, int availableAfter) {
    }

    record TransferSummary(UUID id, UUID skuId, String skuCode, String direction, int quantity, String reason,
            String state, UUID performedBy, Instant completedAt) {
    }

    @PreAuthorize("hasAnyAuthority('TRANSFER_REQUEST', 'TRANSFER_RECORD')")
    @Transactional
    public TransferView record(String key, TransferInput input) {
        UUID actor = CurrentPrincipal.staffId();
        Boolean requiresApproval = approvals.requiresApproval(OPERATION).orElseThrow(() -> new ProblemException(
                HttpStatus.UNPROCESSABLE_CONTENT, ProblemCodes.POLICY_NOT_CONFIGURED,
                "The business has not decided whether transfers need approval (UBD-61)."));
        if (requiresApproval) {
            // Only the no-approval path of UBD-61 was approved; an approval path would need its own design.
            throw new ProblemException(HttpStatus.CONFLICT, ApprovalCodes.OPERATION_NOT_AVAILABLE,
                    "Transfers are configured to need approval, which this release does not support.");
        }
        if (input.skuId() == null) {
            throw FieldErrors.invalid("skuId", "REQUIRED", "A SKU is required.");
        }
        String direction = input.direction();
        if (!"TO_ONLINE".equals(direction) && !"FROM_ONLINE".equals(direction)) {
            throw FieldErrors.invalid("direction", "UNKNOWN", "The direction is TO_ONLINE or FROM_ONLINE.");
        }
        int quantity = GoodsReceiptService.quantity("quantity", input.quantity(), false);
        String reason = InventoryText.reason("reason", input.reason());
        SkuSummary sku = catalog.sku(input.skuId())
            .orElseThrow(() -> FieldErrors.invalid("skuId", "UNKNOWN", "The SKU does not exist."));
        if ("TO_ONLINE".equals(direction) && sku.archived()) {
            throw GoodsReceiptService.archived(sku.id());
        }
        UUID location = locations.active();
        StockLedger.Balance[] after = {null};
        IdempotencyService.Outcome outcome = idempotency.execute("ALLOCATION_TRANSFER:" + actor, key,
                json.writeValueAsString(input), "ALLOCATION_TRANSFER", 201, () -> {
                    Timestamp now = Timestamp.from(clock.instant());
                    UUID id = jdbc.sql("""
                            insert into allocation_transfer (sku_id, location_id, direction, quantity, reason, state,
                                requested_by, performed_by, completed_at)
                            values (:sku, :location, :direction, :quantity, :reason, 'COMPLETED', :actor, :actor, :now)
                            returning id""")
                        .param("sku", sku.id()).param("location", location).param("direction", direction)
                        .param("quantity", quantity).param("reason", reason).param("actor", actor).param("now", now)
                        .query(UUID.class).single();
                    boolean in = "TO_ONLINE".equals(direction);
                    after[0] = ledger.apply(location, reason, actor, List.of(new StockLedger.Change(sku.id(),
                            in ? "TRANSFER_IN" : "TRANSFER_OUT", "ALLOCATION_TRANSFER", id,
                            StockLedger.Delta.sellable(in ? quantity : -quantity)))).getFirst();
                    Map<String, Object> next = new LinkedHashMap<>();
                    next.put("skuId", sku.id().toString());
                    next.put("direction", direction);
                    next.put("quantity", quantity);
                    next.put("state", "COMPLETED");
                    next.put("sellableAfter", after[0].sellable());
                    audit.record(AuditEntry.staff(actor, "ALLOCATION_TRANSFER_RECORDED")
                        .resource("ALLOCATION_TRANSFER", id).next(next).reason(reason).build());
                    return id;
                });
        StockLedger.Balance balance = after[0] != null ? after[0]
                : jdbc.sql("select b.* from inventory_balance b join allocation_transfer t on t.sku_id = b.sku_id"
                        + " and t.location_id = b.location_id where t.id = :id").param("id", outcome.resourceId())
                    .query(StockLedger::balance).single();
        TransferSummary saved = find(outcome.resourceId());
        return new TransferView(saved.id(), saved.skuId(), saved.skuCode(), saved.direction(), saved.quantity(),
                saved.reason(), saved.state(), saved.performedBy(), saved.completedAt(), balance.sellable(),
                balance.available());
    }

    @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
    @Transactional(readOnly = true)
    public PageResponse<TransferSummary> list(UUID skuId, int page, int size) {
        Map<String, Object> params = new HashMap<>();
        String where = "true";
        if (skuId != null) {
            where = "t.sku_id = :sku";
            params.put("sku", skuId);
        }
        long total = jdbc.sql("select count(*) from allocation_transfer t where " + where).params(params)
            .query(Long.class).single();
        params.put("limit", size);
        params.put("offset", (long) page * size);
        List<TransferSummary> items = jdbc.sql("select t.*, s.sku_code from allocation_transfer t"
                + " join sku s on s.id = t.sku_id where " + where
                + " order by t.created_at desc, t.id desc limit :limit offset :offset").params(params)
            .query(AllocationTransferService::summary).list();
        return PageResponse.of(items, page, size, total);
    }

    private TransferSummary find(UUID id) {
        return jdbc.sql("select t.*, s.sku_code from allocation_transfer t join sku s on s.id = t.sku_id"
                + " where t.id = :id").param("id", id).query(AllocationTransferService::summary).single();
    }

    private static TransferSummary summary(java.sql.ResultSet rs, int n) throws java.sql.SQLException {
        return new TransferSummary(rs.getObject("id", UUID.class), rs.getObject("sku_id", UUID.class),
                rs.getString("sku_code"), rs.getString("direction"), rs.getInt("quantity"), rs.getString("reason"),
                rs.getString("state"), rs.getObject("performed_by", UUID.class),
                GoodsReceiptService.instant(rs.getTimestamp("completed_at")));
    }
}
