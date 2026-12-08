package app.commerce.reporting.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import app.commerce.shared.ProblemException;

import org.junit.jupiter.api.Test;

/** Task 19A: reporting periods are whole days in the reporting zone, half-open, with Monday weeks. */
class ReportPeriodTest {

    static final ZoneId ZONE = ZoneId.of("Asia/Phnom_Penh");
    static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-07T18:30:00Z"), ZoneId.of("UTC"));

    @Test
    void daysAreReadInTheReportingZoneAsAHalfOpenInterval() {
        ReportPeriod p = ReportPeriod.of(LocalDate.of(2021, 3, 1), LocalDate.of(2021, 3, 7), null, ZONE, CLOCK, 366);
        assertThat(p.start()).isEqualTo(Instant.parse("2021-02-28T17:00:00Z"));
        assertThat(p.end()).isEqualTo(Instant.parse("2021-03-07T17:00:00Z"));
        assertThat(p.groupBy()).isEqualTo(ReportPeriod.GroupBy.DAY);
        assertThat(p.buckets()).hasSize(7);
        assertThat(p.previous().from()).isEqualTo(LocalDate.of(2021, 2, 22));
        assertThat(p.previous().to()).isEqualTo(LocalDate.of(2021, 2, 28));
    }

    @Test
    void withoutDatesTheLast30DaysUpToTodayInTheZone() {
        // 18:30 UTC on 7 December is 01:30 on 8 December in Phnom Penh.
        ReportPeriod p = ReportPeriod.of(null, null, null, ZONE, CLOCK, 366);
        assertThat(p.to()).isEqualTo(LocalDate.of(2026, 12, 8));
        assertThat(p.from()).isEqualTo(LocalDate.of(2026, 11, 9));
    }

    @Test
    void weeksStartOnMondayAndMonthsOnTheFirst() {
        ReportPeriod weeks = ReportPeriod.of(LocalDate.of(2021, 3, 3), LocalDate.of(2021, 3, 16), "WEEK", ZONE, CLOCK,
                366);
        assertThat(weeks.buckets()).containsExactly(LocalDate.of(2021, 3, 1), LocalDate.of(2021, 3, 8),
                LocalDate.of(2021, 3, 15));
        ReportPeriod months = ReportPeriod.of(LocalDate.of(2021, 1, 31), LocalDate.of(2021, 3, 1), "MONTH", ZONE, CLOCK,
                366);
        assertThat(months.buckets()).containsExactly(LocalDate.of(2021, 1, 1), LocalDate.of(2021, 2, 1),
                LocalDate.of(2021, 3, 1));
    }

    @Test
    void invalidPeriodsAreRefused() {
        assertThatThrownBy(() -> ReportPeriod.of(LocalDate.of(2021, 3, 2), LocalDate.of(2021, 3, 1), null, ZONE, CLOCK,
                366)).isInstanceOf(ProblemException.class);
        assertThatThrownBy(() -> ReportPeriod.of(LocalDate.of(2020, 1, 1), LocalDate.of(2021, 1, 1), null, ZONE, CLOCK,
                366)).isInstanceOf(ProblemException.class);
        assertThatThrownBy(() -> ReportPeriod.of(null, null, "hour", ZONE, CLOCK, 366))
            .isInstanceOf(ProblemException.class);
        assertThat(ReportPeriod.of(LocalDate.of(2020, 1, 1), LocalDate.of(2020, 12, 31), null, ZONE, CLOCK, 366)
            .buckets()).hasSize(366);
    }
}
