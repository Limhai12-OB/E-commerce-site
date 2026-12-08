package app.commerce.aftersales.internal;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.util.OptionalInt;

import org.junit.jupiter.api.Test;

/** Task 19A: the return period rule (owner decision of 2026-12-08), measured from order completion. */
class ReturnPeriodTest {

    static final Instant COMPLETED = Instant.parse("2026-12-01T03:00:00Z");

    @Test
    void withoutAPeriodNoReturnIsOpen() {
        ReturnPeriod.Eligibility e = ReturnPeriod.evaluate(OptionalInt.empty(), COMPLETED, COMPLETED);
        assertThat(e.configured()).isFalse();
        assertThat(e.open()).isFalse();
        assertThat(e.endsAt()).isNull();
    }

    @Test
    void thePeriodIncludesItsLastInstantAndNothingAfter() {
        Instant end = COMPLETED.plus(Duration.ofDays(7));
        assertThat(ReturnPeriod.evaluate(OptionalInt.of(7), COMPLETED, COMPLETED).open()).isTrue();
        assertThat(ReturnPeriod.evaluate(OptionalInt.of(7), COMPLETED, end).open()).isTrue();
        assertThat(ReturnPeriod.evaluate(OptionalInt.of(7), COMPLETED, end.plusMillis(1)).open()).isFalse();
        assertThat(ReturnPeriod.evaluate(OptionalInt.of(7), COMPLETED, end).endsAt()).isEqualTo(end);
        assertThat(ReturnPeriod.evaluate(OptionalInt.of(7), COMPLETED, end).periodDays()).isEqualTo(7);
    }
}
