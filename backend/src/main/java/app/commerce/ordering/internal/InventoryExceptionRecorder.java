package app.commerce.ordering.internal;

import java.sql.Timestamp;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.inventory.AdjustmentBlockedByReservations;

import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * FR-INV-011 (AC-INV-008, AC-INV-009): records one order exception (source {@code INVENTORY}) for every order whose
 * reservation blocks an approved stock reduction. The unique index on (adjustment, order) makes a repeated execution
 * attempt record nothing new. Nothing else changes: no cancellation, no reservation change, no ordering between
 * customers; authorized staff resolve each exception through the existing order exception endpoints (EP-ORD-A08/A09),
 * and the open exceptions appear in the operational alerts (Task 19A).
 */
@Component
class InventoryExceptionRecorder {

    private final JdbcClient jdbc;
    private final AuditLog audit;
    private final Clock clock;

    InventoryExceptionRecorder(JdbcClient jdbc, AuditLog audit, Clock clock) {
        this.jdbc = jdbc;
        this.audit = audit;
        this.clock = clock;
    }

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    void on(AdjustmentBlockedByReservations event) {
        String description = ("An approved stock reduction of %d unit(s) for SKU %s cannot be applied: sellable %d, "
                + "reserved for customers %d. This order holds part of the reservation that the reduction would "
                + "break. Decide with the customer how the order continues (for example by cancellation), then "
                + "resolve this exception; the adjustment can be executed once no longer blocked.")
            .formatted(-event.quantityDelta(), event.skuId(), event.sellable(), event.reserved());
        Timestamp now = Timestamp.from(clock.instant());
        for (UUID orderId : event.orderIds()) {
            // Only real orders; ON CONFLICT keeps one exception per order and adjustment.
            UUID id = jdbc.sql("""
                    insert into order_exception (order_id, source, description, stock_adjustment_id, raised_at)
                    select id, 'INVENTORY', :d, :adjustment, :now from customer_order where id = :o
                    on conflict (stock_adjustment_id, order_id) where stock_adjustment_id is not null do nothing
                    returning id""")
                .param("o", orderId).param("d", description).param("adjustment", event.adjustmentId())
                .param("now", now).query(UUID.class).optional().orElse(null);
            if (id != null) {
                Map<String, Object> next = new LinkedHashMap<>();
                next.put("orderId", orderId.toString());
                next.put("source", "INVENTORY");
                next.put("stockAdjustmentId", event.adjustmentId().toString());
                next.put("skuId", event.skuId().toString());
                audit.record(AuditEntry.system("ORDER_EXCEPTION_RAISED").resource("ORDER_EXCEPTION", id).next(next)
                    .approval(event.approvalRequestId()).build());
            }
        }
    }
}
