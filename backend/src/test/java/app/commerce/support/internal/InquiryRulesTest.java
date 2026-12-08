package app.commerce.support.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import app.commerce.shared.ProblemException;

import org.junit.jupiter.api.Test;

/** Task 18A: the contact form accepts an email address or a Cambodian phone number. */
class InquiryRulesTest {

    @Test
    void anEmailIsLowerCasedAndAPhoneIsStoredInInternationalForm() {
        assertThat(InquiryService.contact(" Dara@Example.TEST ")).isEqualTo("dara@example.test");
        assertThat(InquiryService.contact("012 345 678")).isEqualTo("+85512345678");
        assertThat(InquiryService.contact("+855 97 123 4567")).isEqualTo("+855971234567");
    }

    @Test
    void anythingElseIsRefused() {
        for (String bad : new String[] {"", "  ", "dara@", "@example.test", "dara@example", "hello", "123",
            "a b@example.test"}) {
            assertThatThrownBy(() -> InquiryService.contact(bad)).as(bad).isInstanceOf(ProblemException.class);
        }
        assertThatThrownBy(() -> InquiryService.contact("x".repeat(250) + "@a.test"))
            .isInstanceOf(ProblemException.class);
    }

    @Test
    void inquiryStatesAndNoteKindsAreTheApprovedOnes() {
        assertThat(InquiryService.STATES).containsExactlyInAnyOrder("OPEN", "IN_PROGRESS", "CLOSED");
        assertThat(InquiryService.NOTE_KINDS).containsExactlyInAnyOrder("NOTE", "REPLY_RECORD");
    }
}
