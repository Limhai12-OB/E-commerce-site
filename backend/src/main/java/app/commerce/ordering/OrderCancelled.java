package app.commerce.ordering;

import java.util.UUID;

/**
 * Published in the transaction that cancels an order (SM-02 to CANCELLED, Task 18A). The customer is told with the
 * reason staff gave (FR-NOT-003); the event carries no contact details.
 */
public record OrderCancelled(UUID orderId, String reference, UUID customerId, String locale, String reason) {
}
