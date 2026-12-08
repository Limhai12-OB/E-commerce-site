package app.commerce.reporting.internal;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.commerce.shared.web.FieldErrors;

/**
 * A reporting period: whole days {@code from} to {@code to} (inclusive) in the reporting zone, read as the half-open
 * interval [from 00:00, to + 1 day 00:00) and compared with UTC timestamps. Without dates: the last 30 days up to today.
 * Grouping by day, ISO week (Monday start), or calendar month; buckets are labelled by their first day and the first
 * and last buckets may be partial. The grouping unit is passed to SQL as a bound parameter chosen from this enum,
 * never as text from the request.
 */
record ReportPeriod(LocalDate from, LocalDate to, GroupBy groupBy, ZoneId zone, Instant start, Instant end) {

    static final int DEFAULT_DAYS = 30;

    enum GroupBy {
        DAY("day"), WEEK("week"), MONTH("month");

        final String unit;

        GroupBy(String unit) {
            this.unit = unit;
        }
    }

    static ReportPeriod of(LocalDate from, LocalDate to, String groupBy, ZoneId zone, Clock clock, int maxRangeDays) {
        LocalDate today = LocalDate.now(clock.withZone(zone));
        LocalDate t = to != null ? to : today;
        LocalDate f = from != null ? from : t.minusDays(DEFAULT_DAYS - 1L);
        if (t.isBefore(f)) {
            throw FieldErrors.invalid("to", "INVALID_RANGE", "The end date is before the start date.");
        }
        if (ChronoUnit.DAYS.between(f, t) + 1 > maxRangeDays) {
            throw FieldErrors.invalid("to", "RANGE_TOO_LONG", "Choose at most " + maxRangeDays + " days.");
        }
        GroupBy g;
        if (groupBy == null || groupBy.isBlank()) {
            g = GroupBy.DAY;
        } else {
            try {
                g = GroupBy.valueOf(groupBy);
            } catch (IllegalArgumentException e) {
                throw FieldErrors.invalid("groupBy", "INVALID_FILTER", "Use DAY, WEEK, or MONTH.");
            }
        }
        return new ReportPeriod(f, t, g, zone, f.atStartOfDay(zone).toInstant(),
                t.plusDays(1).atStartOfDay(zone).toInstant());
    }

    /** The period of the same length that ends the day before this one starts (period-over-period comparison). */
    ReportPeriod previous() {
        long days = ChronoUnit.DAYS.between(from, to) + 1;
        LocalDate t = from.minusDays(1);
        LocalDate f = t.minusDays(days - 1);
        return new ReportPeriod(f, t, groupBy, zone, f.atStartOfDay(zone).toInstant(),
                t.plusDays(1).atStartOfDay(zone).toInstant());
    }

    /** First day of the bucket that holds a date. */
    LocalDate bucketOf(LocalDate date) {
        return switch (groupBy) {
            case DAY -> date;
            case WEEK -> date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case MONTH -> date.withDayOfMonth(1);
        };
    }

    /** Every bucket of the period, in order, so a series has a row for each bucket even without data. */
    List<LocalDate> buckets() {
        List<LocalDate> buckets = new ArrayList<>();
        for (LocalDate b = bucketOf(from); !b.isAfter(to); b = switch (groupBy) {
            case DAY -> b.plusDays(1);
            case WEEK -> b.plusWeeks(1);
            case MONTH -> b.plusMonths(1);
        }) {
            buckets.add(b);
        }
        return buckets;
    }

    /** Bound parameters every report query may use. */
    Map<String, Object> params() {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("start", java.sql.Timestamp.from(start));
        params.put("end", java.sql.Timestamp.from(end));
        params.put("zone", zone.getId());
        params.put("unit", groupBy.unit);
        return params;
    }

    /** SQL expression for the bucket of a timestamp column (a fixed column name from this module, never input). */
    static String bucket(String column) {
        return "(date_trunc(:unit, " + column + " at time zone :zone))::date";
    }

    Report.PeriodView view() {
        return new Report.PeriodView(from, to, groupBy.name(), zone.getId());
    }
}
