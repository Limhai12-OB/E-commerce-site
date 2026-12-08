package app.commerce.notification.internal;

import java.util.LinkedHashMap;
import java.util.Map;

import app.commerce.identity.CustomerDirectory;
import app.commerce.notification.Notifications;
import app.commerce.notification.OutboundMessage;
import app.commerce.ordering.OrderConfirmed;
import app.commerce.ordering.OrderPlaced;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Order messages (FR-NOT-001, FR-NOT-002). The listeners run inside the order's transaction, so a message exists in
 * the outbox exactly when the order change does, and is delivered later by the worker.
 *
 * <p>Only registered customers are messaged, by email, the one channel that exists. Guests gave a phone number only
 * (owner decision of 2026-12-08) and the SMS or messaging channel is undecided (UBD-25), so a guest receives the
 * reference on the confirmation page only. Messages carry the reference and state, never contact details.
 */
@Component
class OrderMessages {

    private final Notifications notifications;
    private final CustomerDirectory customers;

    OrderMessages(Notifications notifications, CustomerDirectory customers) {
        this.notifications = notifications;
        this.customers = customers;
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

    @EventListener
    void confirmed(OrderConfirmed event) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("reference", event.reference());
        payload.put("fulfillmentMethod", event.fulfillmentMethod());
        queue("ORDER_CONFIRMED", event.orderId().toString(), event.customerId(), event.locale(), payload);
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
