package app.commerce.fulfillment;

import java.util.UUID;

/**
 * Fulfillment events (MODULE_DESIGN.md Section 4.12), published inside the transaction of the change, so listeners
 * (the notification outbox) write their rows exactly when the change commits. They carry no contact details and never
 * a pickup code.
 */
public sealed interface FulfillmentEvent {

    UUID orderId();

    String reference();

    /** Null for guest orders. */
    UUID customerId();

    String locale();

    /** The goods left with the delivery party; {@code attemptNumber} counts rescheduled deliveries (FR-NOT-004). */
    record OrderDispatched(UUID orderId, String reference, UUID customerId, String locale, int attemptNumber)
            implements FulfillmentEvent {
    }

    /** Delivery confirmed by staff (FR-NOT-004). */
    record OrderDelivered(UUID orderId, String reference, UUID customerId, String locale) implements FulfillmentEvent {
    }

    /** A failed delivery attempt was recorded; staff review it (FR-DLV-008). No customer message is approved. */
    record DeliveryFailed(UUID orderId, String reference, UUID customerId, String locale, int attemptNumber)
            implements FulfillmentEvent {
    }

    /** Ready for pickup; the message gives location, hours, and how to show the code, never the code (FR-NOT-005). */
    record OrderReadyForPickup(UUID orderId, String reference, UUID customerId, String locale)
            implements FulfillmentEvent {
    }

    /** A staff reminder for an uncollected order (FR-PUP-011); {@code followUpId} keeps each reminder distinct. */
    record PickupReminderRequested(UUID orderId, String reference, UUID customerId, String locale, UUID followUpId)
            implements FulfillmentEvent {
    }

    /** The goods were collected. No customer message is approved for this event. */
    record OrderCollected(UUID orderId, String reference, UUID customerId, String locale) implements FulfillmentEvent {
    }
}
