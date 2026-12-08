package app.commerce.reporting.internal;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import app.commerce.shared.ProblemException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * How reports read (Task 19A, MODULE_DESIGN.md Section 3 rule 6): only through the {@code report_*} views, in a
 * read-only REPEATABLE READ transaction (every figure of one report comes from the same snapshot), with a statement
 * timeout of its own so a heavy report cannot hold the database. A timeout answers 503 REPORT_TIMEOUT. SQL text is
 * fixed in this module; request values are only ever bound parameters.
 */
@Component
class ReportReader {

    private final JdbcClient jdbc;
    private final TransactionTemplate readOnly;
    private final long timeoutMillis;
    final ZoneId zone;
    final int maxRangeDays;
    final int exportMaxRows;

    ReportReader(JdbcClient jdbc, PlatformTransactionManager transactions,
            @Value("${app.reporting.zone:Asia/Phnom_Penh}") ZoneId zone,
            @Value("${app.reporting.statement-timeout:15s}") Duration timeout,
            @Value("${app.reporting.max-range-days:366}") int maxRangeDays,
            @Value("${app.reporting.export-max-rows:50000}") int exportMaxRows) {
        this.jdbc = jdbc;
        this.readOnly = new TransactionTemplate(transactions);
        this.readOnly.setReadOnly(true);
        this.readOnly.setIsolationLevel(TransactionDefinition.ISOLATION_REPEATABLE_READ);
        this.timeoutMillis = timeout.toMillis();
        this.zone = zone;
        this.maxRangeDays = maxRangeDays;
        this.exportMaxRows = exportMaxRows;
    }

    <T> T read(Supplier<T> work) {
        try {
            return readOnly.execute(status -> {
                jdbc.sql("select set_config('statement_timeout', :value, true)")
                    .param("value", timeoutMillis + "ms").query().singleValue();
                return work.get();
            });
        } catch (QueryTimeoutException e) {
            throw timeout();
        } catch (DataAccessException e) {
            if (e.getMostSpecificCause() instanceof SQLException sql && "57014".equals(sql.getSQLState())) {
                throw timeout();
            }
            throw e;
        }
    }

    private static ProblemException timeout() {
        return new ProblemException(HttpStatus.SERVICE_UNAVAILABLE, "REPORT_TIMEOUT",
                "The report took too long. Choose a shorter period and try again.");
    }

    /** Rows of a query, with JDBC values turned into JSON-friendly ones. */
    List<Map<String, Object>> rows(String sql, Map<String, ?> params) {
        List<Map<String, Object>> raw = jdbc.sql(sql).params(params).query().listOfRows();
        List<Map<String, Object>> rows = new ArrayList<>(raw.size());
        for (Map<String, Object> row : raw) {
            Map<String, Object> clean = new LinkedHashMap<>();
            row.forEach((k, v) -> clean.put(k, value(v)));
            rows.add(clean);
        }
        return rows;
    }

    Map<String, Object> row(String sql, Map<String, ?> params) {
        List<Map<String, Object>> rows = rows(sql, params);
        return rows.isEmpty() ? new LinkedHashMap<>() : rows.getFirst();
    }

    long count(String sql, Map<String, ?> params) {
        Long n = jdbc.sql(sql).params(params).query(Long.class).single();
        return n == null ? 0 : n;
    }

    static Object value(Object v) {
        if (v instanceof Timestamp t) {
            return t.toInstant();
        }
        if (v instanceof java.sql.Date d) {
            return d.toLocalDate();
        }
        if (v instanceof Integer i) {
            return i.longValue();
        }
        return v;
    }
}
