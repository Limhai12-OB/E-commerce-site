package app.commerce.inventory;

import java.util.List;
import java.util.UUID;

/**
 * Published when an approved stock reduction is refused because it would leave sellable stock below the units reserved
 * for customers (FR-INV-011, AC-INV-008). The reduction is not applied and its approval stays APPROVED, so it can be
 * executed once the affected reservations are resolved (for example by cancellation).
 *
 * <p>Published in its own transaction after the refused execution has rolled back and released its locks; listeners
 * run in that transaction (the ordering module records one order exception per affected order).
 *
 * @param orderIds orders holding an active reservation for the SKU at the location, oldest reservation first
 */
public record AdjustmentBlockedByReservations(UUID adjustmentId, UUID approvalRequestId, UUID skuId, UUID locationId,
        int quantityDelta, int sellable, int reserved, List<UUID> orderIds) {
}
