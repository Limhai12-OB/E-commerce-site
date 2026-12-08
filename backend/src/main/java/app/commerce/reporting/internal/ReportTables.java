package app.commerce.reporting.internal;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import app.commerce.reporting.internal.Report.Column;
import app.commerce.reporting.internal.Report.Table;
import app.commerce.reporting.internal.Report.Type;

/** Builds series and detail tables from fixed SQL, inside {@link ReportReader#read}. */
final class ReportTables {

    private ReportTables() {
    }

    /**
     * A time series: each query selects {@code bucket} (from {@link ReportPeriod#bucket}) and some of the metric
     * columns; buckets without data get zero, so every bucket of the period has a row.
     */
    static Table series(ReportReader reader, ReportPeriod period, List<Column> metrics, String... queries) {
        Map<LocalDate, Map<String, Object>> byBucket = new TreeMap<>();
        for (LocalDate bucket : period.buckets()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("bucket", bucket);
            for (Column metric : metrics) {
                row.put(metric.key(), zero(metric.type()));
            }
            byBucket.put(bucket, row);
        }
        for (String sql : queries) {
            for (Map<String, Object> row : reader.rows(sql, period.params())) {
                Map<String, Object> target = byBucket.get((LocalDate) row.get("bucket"));
                if (target != null) {
                    row.forEach((k, v) -> {
                        if (!"bucket".equals(k) && v != null) {
                            target.put(k, v);
                        }
                    });
                }
            }
        }
        List<Column> columns = new ArrayList<>();
        columns.add(Report.col("bucket", Type.DATE));
        columns.addAll(metrics);
        return Table.of(columns, new ArrayList<>(byBucket.values()));
    }

    /** A page of a detail query (which carries its own ORDER BY, with a unique tie-breaker). */
    static Table page(ReportReader reader, List<Column> columns, String sql, Map<String, ?> params, int page,
            int size) {
        long total = reader.count("select count(*) from (" + sql + ") q", params);
        Map<String, Object> paged = new LinkedHashMap<>(params);
        paged.put("limit", size);
        paged.put("offset", (long) page * size);
        return new Table(columns, reader.rows(sql + " limit :limit offset :offset", paged), page, size, total);
    }

    static Object zero(Type type) {
        return switch (type) {
            case MONEY, DECIMAL, PERCENT -> BigDecimal.ZERO;
            case INTEGER -> 0L;
            default -> null;
        };
    }

    /** {@code part} of {@code whole} as a percentage with one decimal, or null when the whole is zero. */
    static BigDecimal percent(Object part, Object whole) {
        BigDecimal w = number(whole);
        if (w.signum() == 0) {
            return null;
        }
        return number(part).multiply(BigDecimal.valueOf(100)).divide(w, 1, java.math.RoundingMode.HALF_UP);
    }

    static BigDecimal number(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal b) {
            return b;
        }
        if (value instanceof Number n) {
            return new BigDecimal(n.toString());
        }
        throw new IllegalArgumentException("Not a number: " + value.getClass().getSimpleName());
    }
}
