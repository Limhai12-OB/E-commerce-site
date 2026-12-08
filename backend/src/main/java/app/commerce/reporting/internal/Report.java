package app.commerce.reporting.internal;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * The common shape of every report (Task 19A): a summary of named figures, an optional time series (one row per
 * bucket, every bucket present), an optional detail table, and notes that state definitions and limits. Column types
 * tell the client how to format a value and tell the CSV writer which cells are numbers.
 */
record Report(String code, PeriodView period, Instant generatedAt, Map<String, Object> summary, Table series,
        Table detail, List<String> notes) {

    record PeriodView(LocalDate from, LocalDate to, String groupBy, String zone) {
    }

    enum Type {
        TEXT, INTEGER, DECIMAL, MONEY, PERCENT, DATE, TIMESTAMP, BOOLEAN, ID
    }

    record Column(String key, Type type) {
    }

    record Table(List<Column> columns, List<Map<String, Object>> rows, Integer page, Integer size, Long total) {

        static Table of(List<Column> columns, List<Map<String, Object>> rows) {
            return new Table(columns, rows, null, null, (long) rows.size());
        }
    }

    static Column col(String key, Type type) {
        return new Column(key, type);
    }
}
