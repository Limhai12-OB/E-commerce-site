package app.commerce.notification.internal;

import java.util.LinkedHashMap;
import java.util.Map;

import app.commerce.fulfillment.FulfillmentEvent;
import app.commerce.identity.CustomerDirectory;
import app.commerce.notification.Notifications;
import app.commerce.notification.OutboundMessage;
import app.commerce.ordering.OrderCancelled;
import app.commerce.ordering.OrderConfirmed;
import app.commerce.ordering.OrderPaymentRecorded;
import app.commerce.ordering.OrderPlaced;
import app.commerce.ordering.OrderQuery;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Order messages (FR-NOT-001 to FR-NOT-005, FR-PUP-011). Task 17A adds payment recorded (FR-NOT-002), out for
 * delivery and delivered (FR-NOT-004), ready for pickup with location, hours, and how to show the code but never the
 * code itself (FR-NOT-005), and staff pickup reminders (FR-PUP-011). No message is approved for a failed delivery or a
 * collection, so none is sent. The listeners run inside the order's transaction, so a message exists in
 * the outbox exactly when the order change does, and is delivered later by the worker.
 *
 * <p>Only registered customers are messaged, by email, the one channel that exists. Guests gave a phone number only
 * (owner decision of 2026-12-08) and the SMS or messaging channel is undecided (UBD-25), so a guest receives the
 * reference on the confirmation page only. Messages carry the reference and state, never contact details. Task 18A
 * adds the cancellation message (FR-NOT-003); no message is approved for cancellation requests, returns, or inquiries.
 */
@Component
class OrderMessages {

    private final Notifications notifications;
    private final CustomerDirectory customers;
    private final OrderQuery orders;

    OrderMessages(Notifications notifications, CustomerDirectory customers, OrderQuery orders) {
        this.notifications = notifications;
        this.customers = customers;
        this.orders = orders;
    }

    @EventListener
    void placed(OrderPlaced event) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("reference", event.reference());
        payload.put("total", event.totalAmount().toPlainString());
        payload.put("currency", event.currency());
        payload.put("fulfillmentMethod", event.fulfillmentMethod());
        queue("ORDER_PLACED", event.orderId().toString(), event.customerId(), event.locale(), payload);
    }

    /** Task 18A (FR-NOT-003): one message per cancelled order, with the reason staff gave. */
    @EventListener
    void cancelled(OrderCancelled event) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("reference", event.reference());
        payload.put("reason", event.reason());
        queue("ORDER_CANCELLED", event.orderId().toString(), event.customerId(), event.locale(), payload);
    }

    @EventListener
    void confirmed(OrderConfirmed event) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("reference", event.reference());
        payload.put("fulfillmentMethod", event.fulfillmentMethod());
        queue("ORDER_CONFIRMED", event.orderId().toString(), event.customerId(), event.locale(), payload);
    }

    @EventListener
    void paymentRecorded(OrderPaymentRecorded event) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("reference", event.reference());
        payload.put("amount", event.amount().toPlainString());
        payload.put("currency", event.currency());
        queue("PAYMENT_RECORDED", event.orderId().toString(), event.customerId(), event.locale(), payload);
    }

    @EventListener
    void dispatched(FulfillmentEvent.OrderDispatched event) {
        // One message per delivery attempt: a rescheduled delivery is announced again.
        queue("ORDER_DISPATCHED", event.orderId() + ":" + event.attemptNumber(), event.customerId(), event.locale(),
                Map.of("reference", event.reference()));
    }

    @EventListener
    void delivered(FulfillmentEvent.OrderDelivered event) {
        queue("ORDER_DELIVERED", event.orderId().toString(), event.customerId(), event.locale(),
                Map.of("reference", event.reference()));
    }

    @EventListener
    void readyForPickup(FulfillmentEvent.OrderReadyForPickup event) {
        queue("ORDER_READY_FOR_PICKUP", event.orderId().toString(), event.customerId(), event.locale(),
                pickupPayload(event.orderId(), event.reference(), event.locale()));
    }

    @EventListener
    void pickupReminder(FulfillmentEvent.PickupReminderRequested event) {
        queue("PICKUP_REMINDER", event.followUpId().toString(), event.customerId(), event.locale(),
                pickupPayload(event.orderId(), event.reference(), event.locale()));
    }

    /** Location and hours from the order's own snapshot, in the order's language; never the pickup code. */
    private Map<String, Object> pickupPayload(java.util.UUID orderId, String reference, String locale) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("reference", reference);
        String language = "km".equals(locale) ? "km" : "en";
        orders.details(orderId).map(OrderQuery.OrderDetails::pickupLocation).ifPresent(location -> {
            payload.put("location", location.name().getOrDefault(language, ""));
            payload.put("address", location.address().getOrDefault(language, ""));
            if (location.collectionHours() != null) {
                payload.put("hours", location.collectionHours().getOrDefault(language, ""));
            }
        });
        return payload;
    }

    private void queue(String eventType, String orderId, java.util.UUID customerId, String locale,
            Map<String, Object> payload) {
        if (customerId == null || !notifications.available(Notifications.Channel.EMAIL)) {
            return;
        }
        customers.contact(customerId).ifPresent(contact -> notifications.enqueue(new OutboundMessage(
                eventType + ":" + orderId, OutboundMessage.Recipient.CUSTOMER, customerId, eventType,
                Notifications.Channel.EMAIL, locale == null ? contact.locale() : locale, contact.email(), payload,
                null, null)));
    }
}
