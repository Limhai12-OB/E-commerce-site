package app.commerce.inventory.internal;

import java.sql.Timestamp;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import app.commerce.approval.ApprovalCodes;
import app.commerce.approval.ApprovedOperation;
import app.commerce.approval.ApprovedOperationExecutor;
import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.inventory.internal.StockAdjustmentService.Proposal;
import app.commerce.shared.ProblemException;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

/**
 * Executes an approved stock adjustment for the approval engine, inside its transaction (after it has checked state,
 * permissions, separation of duties, and the proposal hash). Re-checks the adjustment against the stored proposal,
 * applies one ADJUSTMENT movement, and marks the adjustment executed. A refusal rolls everything back and the request
 * stays approved.
 */
@Component
class StockAdjustmentExecutor implements ApprovedOperationExecutor {

    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final AuditLog audit;
    private final Clock clock;
    private final StockLedger ledger;

    StockAdjustmentExecutor(JdbcClient jdbc, JsonMapper json, AuditLog audit, Clock clock, StockLedger ledger) {
        this.jdbc = jdbc;
        this.json = json;
        this.audit = audit;
        this.clock = clock;
        this.ledger = ledger;
    }

    @Override
    public String operationType() {
        return StockAdjustmentService.OPERATION;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Map<String, Object> execute(ApprovedOperation operation) {
        Proposal proposal = json.treeToValue(operation.proposal(), Proposal.class);
        record Row(UUID id, UUID skuId, UUID locationId, String bucket, int delta, String state, String reason,
                UUID approvalId) {
        }
        // The adjustment row first (its own request), then the balance (DATABASE_DESIGN.md Section 9.3).
        Row row = jdbc.sql("select * from stock_adjustment where id = :id for update")
            .param("id", operation.subjectId())
            .query((rs, n) -> new Row(rs.getObject("id", UUID.class), rs.getObject("sku_id", UUID.class),
                    rs.getObject("location_id", UUID.class), rs.getString("bucket"), rs.getInt("quantity_delta"),
                    rs.getString("state"), rs.getString("reason"), rs.getObject("approval_request_id", UUID.class)))
            .optional().orElseThrow(StockAdjustmentExecutor::stale);
        boolean matches = Objects.equals(row.id(), proposal.adjustmentId())
                && Objects.equals(row.skuId(), proposal.skuId()) && Objects.equals(row.locationId(), proposal.locationId())
                && Objects.equals(row.bucket(), proposal.bucket()) && row.delta() == proposal.quantityDelta()
                && Objects.equals(row.approvalId(), operation.approvalRequestId());
        if (!matches || !"APPROVED".equals(row.state())) {
            throw stale();
        }
        StockLedger.Delta delta = "SELLABLE".equals(row.bucket()) ? StockLedger.Delta.sellable(row.delta())
                : StockLedger.Delta.damaged(row.delta());
        StockLedger.Balance after = ledger.apply(row.locationId(), row.reason(), operation.executedBy(),
                List.of(new StockLedger.Change(row.skuId(), "ADJUSTMENT", "STOCK_ADJUSTMENT", row.id(), delta)))
            .getFirst();
        Timestamp now = Timestamp.from(clock.instant());
        jdbc.sql("""
                update stock_adjustment set state = 'EXECUTED', executed_by = :actor, executed_at = :now,
                    updated_at = :now, version = version + 1 where id = :id""")
            .param("actor", operation.executedBy()).param("now", now).param("id", row.id()).update();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("adjustmentId", row.id().toString());
        result.put("skuId", row.skuId().toString());
        result.put("bucket", row.bucket());
        result.put("quantityDelta", row.delta());
        result.put("sellable", after.sellable());
        result.put("damaged", after.damaged());
        result.put("available", after.available());
        audit.record(AuditEntry.staff(operation.executedBy(), "STOCK_ADJUSTED").resource("STOCK_ADJUSTMENT", row.id())
            .previous(Map.of("state", "APPROVED")).next(result).reason(row.reason())
            .approval(operation.approvalRequestId()).build());
        return result;
    }

    private static ProblemException stale() {
        return new ProblemException(HttpStatus.CONFLICT, ApprovalCodes.APPROVAL_STALE,
                "The adjustment no longer matches what was approved.");
    }
}
