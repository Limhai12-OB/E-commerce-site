package app.commerce.shared.money;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import app.commerce.shared.ProblemException;

import org.junit.jupiter.api.Test;

class MoneyTest {

    @Test
    void amountsAreDecimalStringsWithTwoPlaces() {
        assertThat(Money.usd(new BigDecimal("12.5"))).isEqualTo(new Money("12.50", "USD"));
        assertThat(Money.usd(new BigDecimal("0"))).isEqualTo(new Money("0.00", "USD"));
        assertThat(Money.usd(null)).isNull();
    }

    @Test
    void parsingAcceptsOnlyPlainNonNegativeAmounts() {
        assertThat(Money.parse("amount", "12.50")).isEqualByComparingTo("12.50");
        assertThat(Money.parse("amount", "7")).isEqualByComparingTo("7");
        assertThat(Money.parse("amount", "0.1")).isEqualByComparingTo("0.10");
        for (String bad : new String[] {"-1", "1.234", "1e3", "01", " 1", "", "abc", "12345678901", "NaN"}) {
            assertThatThrownBy(() -> Money.parse("amount", bad)).as(bad).isInstanceOf(ProblemException.class);
        }
        assertThatThrownBy(() -> Money.parse("amount", null)).isInstanceOf(ProblemException.class);
    }
}
