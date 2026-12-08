package app.commerce.notification.internal;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;

/** Task 18A (FR-NOT-003): the cancellation message names the order and the reason, in both languages. */
class CancellationTemplateTest {

    @Test
    void theCancellationMessageCarriesTheReferenceAndTheReason() {
        Map<String, Object> payload = Map.of("reference", "ABCD-EFGH-JK", "reason", "Out of stock at the supplier");
        MessageTemplates.Rendered en = MessageTemplates.render("ORDER_CANCELLED", "en", payload, null);
        assertThat(en.subject()).isEqualTo("Order ABCD-EFGH-JK was cancelled");
        assertThat(en.body()).contains("ABCD-EFGH-JK").contains("Reason: Out of stock at the supplier");
        MessageTemplates.Rendered km = MessageTemplates.render("ORDER_CANCELLED", "km", payload, null);
        assertThat(km.subject()).contains("ABCD-EFGH-JK").contains("លុបចោល");
        assertThat(km.body()).contains("Out of stock at the supplier");
    }
}
