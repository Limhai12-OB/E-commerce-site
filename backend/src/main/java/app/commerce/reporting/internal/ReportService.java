package app.commerce.reporting.internal;

import java.time.Clock;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.shared.ProblemException;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.security.Permission;
import app.commerce.shared.web.FieldErrors;
import app.commerce.shared.web.PageRequests;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

/**
 * Reporting API operations (Task 19A, EP-RPT-01 to EP-RPT-05 and CSV export). Permissions follow the owner decisions
 * of 2026-12-08: operational reports REPORT_OPERATIONS (CUSTOMERS: REPORT_PERFORMANCE), performance
 * REPORT_PERFORMANCE, sales REPORT_SALES; an export also needs REPORT_EXPORT and is always audited. Reports never
 * change data.
 */
@Service
class ReportService {

    /** What can be exported: a report kind and, for operational reports, its code. */
    enum Kind {
        OPERATIONS, PERFORMANCE, SALES
    }

    record Query(LocalDate from, LocalDate to, String groupBy, Integer page, Integer size, String sort) {
    }

    record CsvFile(String filename, byte[] content, int rows) {
    }

    private final ReportReader reader;
    private final OperationsReports operations;
    private final BusinessReports business;
    private final DashboardService dashboard;
    private final AuditLog audit;
    private final Clock clock;

    ReportService(ReportReader reader, OperationsReports operations, BusinessReports business,
            DashboardService dashboard, AuditLog audit, Clock clock) {
        this.reader = reader;
        this.operations = operations;
        this.business = business;
        this.dashboard = dashboard;
        this.audit = audit;
        this.clock = clock;
    }

    ReportPeriod period(Query q) {
        return ReportPeriod.of(q.from(), q.to(), q.groupBy(), reader.zone, clock, reader.maxRangeDays);
    }

    @PreAuthorize("hasAuthority('REPORT_OPERATIONS')")
    public DashboardService.Overview overview(Query q) {
        return dashboard.overview(period(q));
    }

    @PreAuthorize("hasAnyAuthority('REPORT_OPERATIONS', 'REPORT_PERFORMANCE')")
    public Report operations(String codeText, Query q) {
        OperationsReports.Code code = OperationsReports.Code.parse(codeText);
        CurrentPrincipal.require(permission(code));
        ReportPeriod period = period(q);
        OperationsReports.Request request = new OperationsReports.Request(period, PageRequests.page(q.page()),
                PageRequests.size(q.size()), q.sort(), CurrentPrincipal.has(Permission.REPORT_SALES));
        return reader.read(() -> operations.run(code, request));
    }

    @PreAuthorize("hasAuthority('REPORT_PERFORMANCE')")
    public Report performance(Query q) {
        ReportPeriod period = period(q);
        return reader.read(() -> business.performance(period));
    }

    @PreAuthorize("hasAuthority('REPORT_SALES')")
    public Report sales(Query q) {
        ReportPeriod period = period(q);
        return reader.read(() -> business.sales(period, PageRequests.page(q.page()), PageRequests.size(q.size())));
    }

    /** EP-RPT-05: any signed-in staff member; each alert needs the permission to act on it. */
    public List<DashboardService.Alert> alerts() {
        CurrentPrincipal.staffId();
        return dashboard.alerts();
    }

    /**
     * CSV export of a report's detail table (or its series with {@code table=series}). Needs REPORT_EXPORT and the
     * report's own permission. All rows up to the configured limit are exported; above it the export is refused
     * (422 EXPORT_TOO_LARGE) rather than cut short. The export, its period, and the row count are audited.
     */
    @PreAuthorize("hasAuthority('REPORT_EXPORT')")
    public CsvFile export(Kind kind, String codeText, String table, Query q) {
        CurrentPrincipal.require(Permission.REPORT_EXPORT);
        boolean series = "series".equals(table);
        if (table != null && !series && !"detail".equals(table)) {
            throw FieldErrors.invalid("table", "INVALID_FILTER", "Use detail or series.");
        }
        ReportPeriod period = period(q);
        int limit = reader.exportMaxRows;
        String code;
        Report report;
        switch (kind) {
            case OPERATIONS -> {
                OperationsReports.Code c = OperationsReports.Code.parse(codeText);
                CurrentPrincipal.require(permission(c));
                code = c.name();
                OperationsReports.Request request = new OperationsReports.Request(period, 0, limit + 1, q.sort(),
                        CurrentPrincipal.has(Permission.REPORT_SALES));
                report = reader.read(() -> operations.run(c, request));
            }
            case PERFORMANCE -> {
                CurrentPrincipal.require(Permission.REPORT_PERFORMANCE);
                code = "PERFORMANCE";
                report = reader.read(() -> business.performance(period));
            }
            case SALES -> {
                CurrentPrincipal.require(Permission.REPORT_SALES);
                code = "SALES";
                report = reader.read(() -> business.sales(period, 0, limit + 1));
            }
            default -> throw new IllegalStateException();
        }
        Report.Table chosen = series || report.detail() == null ? report.series() : report.detail();
        if (chosen == null) {
            throw FieldErrors.invalid("table", "NOT_AVAILABLE", "This report has no such table.");
        }
        if (chosen.rows().size() > limit) {
            throw new ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, "EXPORT_TOO_LARGE",
                    "The export has more than " + limit + " rows. Choose a shorter period.", Map.of("maxRows", limit));
        }
        byte[] content = Csv.write(chosen);
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("report", code);
        details.put("table", chosen == report.series() ? "series" : "detail");
        details.put("from", period.from().toString());
        details.put("to", period.to().toString());
        details.put("groupBy", period.groupBy().name());
        details.put("rows", chosen.rows().size());
        audit.recordIndependently(AuditEntry.staff(CurrentPrincipal.staffId(), "REPORT_EXPORTED")
            .resource("REPORT", code).next(details).build());
        String filename = "report-" + code.toLowerCase().replace('_', '-') + "-" + period.from() + "-to-"
                + period.to() + ".csv";
        return new CsvFile(filename, content, chosen.rows().size());
    }

    static Permission permission(OperationsReports.Code code) {
        return code == OperationsReports.Code.CUSTOMERS ? Permission.REPORT_PERFORMANCE : Permission.REPORT_OPERATIONS;
    }
}
