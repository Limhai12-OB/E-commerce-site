package app.commerce.ordering;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Published in the placement transaction after the order and its reservations exist (MODULE_DESIGN.md Section 4.11).
 * Listeners run in the same transaction: the notification module queues the confirmation message in the outbox, so
 * it exists exactly when the order does (FR-NOT-001). Carries no contact details.
 *
 * @param customerId null for a guest order
 */
public record OrderPlaced(UUID orderId, String reference, UUID customerId, String locale, String fulfillmentMethod,
        BigDecimal totalAmount, String currency) {
}
