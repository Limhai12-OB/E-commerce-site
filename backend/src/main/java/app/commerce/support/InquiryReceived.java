package app.commerce.support;

import java.util.UUID;

/**
 * Task 19A: a contact form inquiry was received from a signed-in customer (guests are not messaged, UBD-25). Carries
 * no message text, name, or contact detail.
 */
public record InquiryReceived(UUID inquiryId, UUID customerId, String locale) {
}
