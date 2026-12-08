package app.commerce.notification.internal;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * Task 19A: after-sales and inquiry messages exist in English and draft Khmer, name the order, and carry nothing but
 * the reference (no reason, decision text, or notes, which are never put in the payload).
 */
class AfterSalesTemplatesTest {

    static final List<String> EVENTS = List.of("CANCELLATION_REQUESTED", "CANCELLATION_REJECTED", "RETURN_REQUESTED",
            "RETURN_APPROVED", "RETURN_REJECTED", "RETURN_RECEIVED", "RETURN_INSPECTED");

    @Test
    void everyAfterSalesMessageNamesTheOrderInBothLanguages() {
        Map<String, Object> payload = Map.of("reference", "ABCD-EFGH-JK");
        for (String event : EVENTS) {
            for (String locale : List.of("en", "km")) {
                MessageTemplates.Rendered r = MessageTemplates.render(event, locale, payload, null);
                assertThat(r.subject()).as(event + " " + locale).endsWith("ABCD-EFGH-JK");
                assertThat(r.body()).as(event + " " + locale).contains("ABCD-EFGH-JK").doesNotContain("null");
            }
            assertThat(MessageTemplates.render(event, "km", payload, null).subject())
                .as(event + " is Khmer").matches(".*[\\u1780-\\u17FF].*");
        }
    }

    @Test
    void theInquiryMessageNeedsNoPayload() {
        assertThat(MessageTemplates.render("INQUIRY_RECEIVED", "en", Map.of(), null).subject())
            .isEqualTo("We received your message");
        assertThat(MessageTemplates.render("INQUIRY_RECEIVED", "km", Map.of(), null).body()).isNotBlank();
    }

    @Test
    void destinationsAreMasked() {
        assertThat(NotificationAdminService.mask("dara.sok@example.com")).isEqualTo("d***@example.com");
        assertThat(NotificationAdminService.mask("+85512345678")).isEqualTo("***78");
        assertThat(NotificationAdminService.mask(null)).isNull();
    }
}
