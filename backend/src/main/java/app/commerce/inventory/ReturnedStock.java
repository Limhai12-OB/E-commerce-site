package app.commerce.inventory;

import java.util.UUID;

/**
 * Returned goods in the stock ledger (FR-INV-013, FR-INV-014, FR-RET-009, FR-RET-010, FR-DLV-010), used by
 * after-sales (Task 18A). Every method joins the caller's transaction (MANDATORY).
 *
 * <p>Each call writes its movements under the balance row lock. The ledger's unique source key (movement type,
 * reference, SKU) means one returned goods item is received once and classified once: a repeated call fails and
 * changes nothing. Units are never sellable before inspection (OP-07): receipt adds to {@code returned_pending} only.
 */
public interface ReturnedStock {

    /** Reference type of the movements: the returned goods item of the after-sales module. */
    String REFERENCE_TYPE = "RETURNED_GOODS";

    /** Receipt: {@code RETURN_RECEIVED} movement, returned awaiting inspection plus {@code quantity}. */
    void receive(UUID itemId, UUID skuId, int quantity, String reason, InventoryReservations.Actor actor);

    /**
     * Inspection: {@code INSPECTED_SELLABLE} (returned minus, sellable plus) and {@code INSPECTED_DAMAGED} (returned
     * minus, damaged plus) movements, each written only for a non-zero quantity. Refused with 409
     * {@code INSUFFICIENT_STOCK} if fewer units await inspection than are classified.
     */
    void classify(UUID itemId, UUID skuId, int sellable, int damaged, String reason, InventoryReservations.Actor actor);
}
