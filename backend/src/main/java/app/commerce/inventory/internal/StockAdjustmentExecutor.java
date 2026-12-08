package app.commerce.inventory.internal;

import app.commerce.inventory.AdjustmentBlockedByReservations;
import app.commerce.inventory.InventoryCodes;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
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
 *
 * <p>FR-INV-011 (AC-INV-008): a reduction that would leave sellable stock below the units reserved for customers is not
 * applied (409 {@code BLOCKED_BY_RESERVATIONS}). After the refused execution has rolled back and released its locks,
 * a separate transaction publishes {@link AdjustmentBlockedByReservations} for every order still holding an active
 * reservation for the SKU, and the ordering module records each as an order exception (once per order and adjustment).
 * Nothing is cancelled, no reservation is reduced, and no order is preferred over another: staff resolve the exceptions,
 * then execute the still-approved adjustment again.
 */
@Component
class StockAdjustmentExecutor implements ApprovedOperationExecutor {

    private static final Logger log = LoggerFactory.getLogger(StockAdjustmentExecutor.class);

    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final AuditLog audit;
    private final Clock clock;
    private final StockLedger ledger;
    private final TransactionTemplate separate;
    private final ApplicationEventPublisher events;

    StockAdjustmentExecutor(JdbcClient jdbc, JsonMapper json, AuditLog audit, Clock clock, StockLedger ledger,
            PlatformTransactionManager transactions, ApplicationEventPublisher events) {
        this.jdbc = jdbc;
        this.json = json;
        this.audit = audit;
        this.clock = clock;
        this.ledger = ledger;
        this.separate = new TransactionTemplate(transactions);
        this.separate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        this.events = events;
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
        StockLedger.Balance after;
        try {
            after = ledger.apply(row.locationId(), row.reason(), operation.executedBy(),
                    List.of(new StockLedger.Change(row.skuId(), "ADJUSTMENT", "STOCK_ADJUSTMENT", row.id(), delta)))
                .getFirst();
        } catch (ProblemException refused) {
            if (!InventoryCodes.BLOCKED_BY_RESERVATIONS.equals(refused.code())) {
                throw refused;
            }
            List<UUID> orders = affectedOrders(row.skuId(), row.locationId());
            UUID adjustmentId = row.id();
            afterRollback(() -> recordBlocked(adjustmentId, operation.approvalRequestId(), operation.executedBy()));
            Map<String, Object> details = new LinkedHashMap<>(refused.properties());
            details.put("affectedOrders", orders.size());
            throw new ProblemException(refused.status(), refused.code(),
                    "Stock reserved for customers cannot be removed. The affected orders are recorded as order "
                            + "exceptions; resolve them, then execute the adjustment again.", details);
        }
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

    /** Orders holding an active reservation for the SKU at the location, oldest reservation first. */
    private List<UUID> affectedOrders(UUID skuId, UUID locationId) {
        return jdbc.sql("""
                select order_id from inventory_reservation
                where sku_id = :sku and location_id = :location and state = 'ACTIVE'
                group by order_id order by min(created_at), order_id""")
            .param("sku", skuId).param("location", locationId).query(UUID.class).list();
    }

    /**
     * Runs after the refused execution rolled back, in a new transaction, holding no lock of the refused one. Re-reads
     * the adjustment and balance: if the adjustment is no longer approved or no longer blocked (orders were resolved
     * meanwhile), nothing is recorded. Otherwise audits the refusal and publishes the event for the affected orders.
     * A failure here is logged and does not change the refusal already returned.
     */
    private void recordBlocked(UUID adjustmentId, UUID approvalRequestId, UUID executedBy) {
        try {
            separate.executeWithoutResult(status -> {
                record Blocked(UUID skuId, UUID locationId, String bucket, int delta, String state) {
                }
                Blocked adjustment = jdbc.sql("""
                        select sku_id, location_id, bucket, quantity_delta, state from stock_adjustment where id = :id""")
                    .param("id", adjustmentId)
                    .query((rs, n) -> new Blocked(rs.getObject("sku_id", UUID.class),
                            rs.getObject("location_id", UUID.class), rs.getString("bucket"),
                            rs.getInt("quantity_delta"), rs.getString("state")))
                    .single();
                if (!"APPROVED".equals(adjustment.state()) || !"SELLABLE".equals(adjustment.bucket())) {
                    return;
                }
                record Quantities(int sellable, int reserved) {
                }
                Quantities balance = jdbc.sql("""
                        select sellable, reserved from inventory_balance where sku_id = :sku and location_id = :location""")
                    .param("sku", adjustment.skuId()).param("location", adjustment.locationId())
                    .query((rs, n) -> new Quantities(rs.getInt("sellable"), rs.getInt("reserved"))).single();
                if (balance.sellable() + adjustment.delta() >= balance.reserved()) {
                    return;
                }
                List<UUID> orders = affectedOrders(adjustment.skuId(), adjustment.locationId());
                Map<String, Object> next = new LinkedHashMap<>();
                next.put("skuId", adjustment.skuId().toString());
                next.put("quantityDelta", adjustment.delta());
                next.put("sellable", balance.sellable());
                next.put("reserved", balance.reserved());
                next.put("affectedOrders", orders.size());
                audit.record(AuditEntry.staff(executedBy, "STOCK_ADJUSTMENT_BLOCKED")
                    .resource("STOCK_ADJUSTMENT", adjustmentId).next(next).approval(approvalRequestId).build());
                events.publishEvent(new AdjustmentBlockedByReservations(adjustmentId, approvalRequestId,
                        adjustment.skuId(), adjustment.locationId(), adjustment.delta(), balance.sellable(),
                        balance.reserved(), orders));
            });
        } catch (RuntimeException e) {
            log.error("Blocked stock adjustment {} could not be recorded as order exceptions", adjustmentId, e);
        }
    }

    private static void afterRollback(Runnable action) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    action.run();
                }
            }
        });
    }

    private static ProblemException stale() {
        return new ProblemException(HttpStatus.CONFLICT, ApprovalCodes.APPROVAL_STALE,
                "The adjustment no longer matches what was approved.");
    }
}
