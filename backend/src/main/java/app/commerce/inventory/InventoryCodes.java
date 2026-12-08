package app.commerce.inventory;

/** Problem codes of the inventory module (API_SPECIFICATION.md Section 3.4). */
public final class InventoryCodes {

    public static final String INVENTORY_LOCATION_NOT_CONFIGURED = "INVENTORY_LOCATION_NOT_CONFIGURED";
    public static final String LOCATION_ALREADY_CONFIGURED = "LOCATION_ALREADY_CONFIGURED";
    public static final String INSUFFICIENT_STOCK = "INSUFFICIENT_STOCK";
    public static final String BLOCKED_BY_RESERVATIONS = "BLOCKED_BY_RESERVATIONS";
    public static final String SKU_ARCHIVED = "SKU_ARCHIVED";
    public static final String ALREADY_ON_HOLD = "ALREADY_ON_HOLD";
    public static final String RESERVATION_ENDED = "RESERVATION_ENDED";

    private InventoryCodes() {
    }
}
