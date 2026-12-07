package app.commerce.identity.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import app.commerce.shared.ProblemException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Cambodian phone numbers in E.164 (DATA_DICTIONARY.md Section 5.6). */
class PhonesTest {

    @ParameterizedTest
    @ValueSource(strings = {"012 345 678", "+855 12 345 678", "00855-12-345-678", "+855 012 345 678", "(012) 345.678"})
    void localAndInternationalFormsNormalizeToTheSameNumber(String input) {
        assertThat(Phones.normalize("phone", input)).isEqualTo("+85512345678");
    }

    @Test
    void blankIsNoNumber() {
        assertThat(Phones.normalize("phone", "  ")).isNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345678", "+1 202 555 0100", "012 34", "012 345 678 901 23", "phone number"})
    void otherInputIsRefused(String input) {
        assertThatThrownBy(() -> Phones.normalize("phone", input)).isInstanceOf(ProblemException.class);
    }
}
