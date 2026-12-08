package app.commerce.notification.internal;

import java.util.Map;
import java.util.UUID;

import app.commerce.aftersales.AfterSalesEvent;
import app.commerce.identity.CustomerDirectory;
import app.commerce.notification.Notifications;
import app.commerce.notification.OutboundMessage;
import app.commerce.support.InquiryReceived;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * After-sales and support messages (Task 19A, owner decision of 2026-12-08): cancellation request received or
 * rejected; return requested, approved, rejected, received, and inspected; inquiry received. Same rules as
 * {@link OrderMessages}: registered customers only, by email, inside the business transaction, one message per event
 * ({@code eventType:subjectId}). Payloads hold the order reference only: never the customer's reason, the staff
 * decision text, notes, or contact details. Khmer texts are drafts awaiting review (F-07).
 */
@Component
class AfterSalesMessages {

    private final Notifications notifications;
    private final CustomerDirectory customers;

    AfterSalesMessages(Notifications notifications, CustomerDirectory customers) {
        this.notifications = notifications;
        this.customers = customers;
    }

    static String eventType(AfterSalesEvent event) {
        return switch (event) {
            case AfterSalesEvent.CancellationRequested e -> "CANCELLATION_REQUESTED";
            case AfterSalesEvent.CancellationRejected e -> "CANCELLATION_REJECTED";
            case AfterSalesEvent.ReturnRequested e -> "RETURN_REQUESTED";
            case AfterSalesEvent.ReturnApproved e -> "RETURN_APPROVED";
            case AfterSalesEvent.ReturnRejected e -> "RETURN_REJECTED";
            case AfterSalesEvent.ReturnReceived e -> "RETURN_RECEIVED";
            case AfterSalesEvent.ReturnInspected e -> "RETURN_INSPECTED";
        };
    }

    @EventListener
    void afterSales(AfterSalesEvent event) {
        queue(eventType(event), event.subjectId(), event.customerId(), event.locale(),
                Map.of("reference", event.reference()));
    }

    @EventListener
    void inquiry(InquiryReceived event) {
        queue("INQUIRY_RECEIVED", event.inquiryId(), event.customerId(), event.locale(), Map.of());
    }

    private void queue(String eventType, UUID subjectId, UUID customerId, String locale, Map<String, Object> payload) {
        if (customerId == null || !notifications.available(Notifications.Channel.EMAIL)) {
            return;
        }
        customers.contact(customerId).ifPresent(contact -> notifications.enqueue(new OutboundMessage(
                eventType + ":" + subjectId, OutboundMessage.Recipient.CUSTOMER, customerId, eventType,
                Notifications.Channel.EMAIL, locale == null ? contact.locale() : locale, contact.email(), payload,
                null, null)));
    }
}
