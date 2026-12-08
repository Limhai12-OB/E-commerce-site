package app.commerce.inventory.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import app.commerce.audit.ActorType;
import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.inventory.InventoryReservations;
import app.commerce.inventory.ReturnedStock;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * {@link ReturnedStock}: the ledger side of returns and failed-delivery recovery (Task 18A). All quantities change
 * through {@link StockLedger}, at the active location (one location in Release 1).
 */
@Service
class ReturnedStockService implements ReturnedStock {

    private final StockLedger ledger;
    private final InventoryLocations locations;
    private final AuditLog audit;

    ReturnedStockService(StockLedger ledger, InventoryLocations locations, AuditLog audit) {
        this.ledger = ledger;
        this.locations = locations;
        this.audit = audit;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void receive(UUID itemId, UUID skuId, int quantity, String reason, InventoryReservations.Actor actor) {
        if (quantity < 1) {
            throw new IllegalArgumentException("A receipt needs a positive quantity");
        }
        ledger.apply(locations.active(), reason, staffId(actor), List.of(new StockLedger.Change(skuId,
                "RETURN_RECEIVED", REFERENCE_TYPE, itemId, new StockLedger.Delta(0, 0, 0, quantity))));
        audit.record(entry(actor, "INVENTORY_RETURN_RECEIVED").resource("RETURNED_GOODS", itemId).reason(reason)
            .next(Map.of("skuId", skuId.toString(), "units", quantity)).build());
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void classify(UUID itemId, UUID skuId, int sellable, int damaged, String reason,
            InventoryReservations.Actor actor) {
        if (sellable < 0 || damaged < 0 || sellable + damaged < 1) {
            throw new IllegalArgumentException("A classification needs non-negative quantities and at least one unit");
        }
        UUID location = locations.active();
        List<StockLedger.Change> changes = new ArrayList<>();
        if (sellable > 0) {
            changes.add(new StockLedger.Change(skuId, "INSPECTED_SELLABLE", REFERENCE_TYPE, itemId,
                    new StockLedger.Delta(sellable, 0, 0, -sellable)));
        }
        if (damaged > 0) {
            changes.add(new StockLedger.Change(skuId, "INSPECTED_DAMAGED", REFERENCE_TYPE, itemId,
                    new StockLedger.Delta(0, 0, damaged, -damaged)));
        }
        ledger.apply(location, reason, staffId(actor), changes);
        audit.record(entry(actor, "INVENTORY_RETURN_CLASSIFIED").resource("RETURNED_GOODS", itemId).reason(reason)
            .next(Map.of("skuId", skuId.toString(), "sellable", sellable, "damaged", damaged)).build());
    }

    private static UUID staffId(InventoryReservations.Actor actor) {
        return actor != null && actor.type() == ActorType.STAFF ? actor.id() : null;
    }

    private static AuditEntry.Builder entry(InventoryReservations.Actor actor, String action) {
        return actor != null && actor.type() == ActorType.STAFF ? AuditEntry.staff(actor.id(), action)
                : AuditEntry.system(action);
    }
}
