package app.commerce.inventory;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

/**
 * Available online stock for other modules (FR-INV-002): sellable minus reserved at the active location, and zero for
 * a SKU on sales hold (FR-INV-024) or without stock. Read without locks: an early check for carts and quotes
 * (RULE-CART-006); only {@link InventoryReservations#reserve} decides, under lock.
 */
public interface StockAvailability {

    /** Available quantity for each of {@code skuIds}; SKUs without a balance map to zero. */
    Map<UUID, Integer> available(Collection<UUID> skuIds);
}
