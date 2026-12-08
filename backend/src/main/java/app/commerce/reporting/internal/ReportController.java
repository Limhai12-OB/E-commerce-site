package app.commerce.reporting.internal;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Reporting API (API_SPECIFICATION.md Section 7: EP-RPT-01 to EP-RPT-05, plus the Task 19A export endpoints).
 * Dates are ISO days in the reporting zone ({@code from}, {@code to}, both inclusive); {@code groupBy} DAY, WEEK, or
 * MONTH. Responses are never cached.
 */
@RestController
class ReportController {

    private static final String BASE = "/api/v1/admin/reports";
    private static final MediaType CSV = new MediaType("text", "csv", java.nio.charset.StandardCharsets.UTF_8);

    private final ReportService reports;

    ReportController(ReportService reports) {
        this.reports = reports;
    }

    @GetMapping(BASE + "/overview")
    ResponseEntity<DashboardService.Overview> overview(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ok(reports.overview(new ReportService.Query(from, to, null, null, null, null)));
    }

    @GetMapping(BASE + "/operations/{code}")
    ResponseEntity<Report> operations(@PathVariable String code,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String groupBy, @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size, @RequestParam(required = false) String sort) {
        return ok(reports.operations(code, new ReportService.Query(from, to, groupBy, page, size, sort)));
    }

    @GetMapping(BASE + "/performance")
    ResponseEntity<Report> performance(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String groupBy) {
        return ok(reports.performance(new ReportService.Query(from, to, groupBy, null, null, null)));
    }

    @GetMapping(BASE + "/sales")
    ResponseEntity<Report> sales(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String groupBy, @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return ok(reports.sales(new ReportService.Query(from, to, groupBy, page, size, null)));
    }

    @GetMapping("/api/v1/admin/alerts")
    ResponseEntity<List<DashboardService.Alert>> alerts() {
        return ok(reports.alerts());
    }

    @GetMapping(BASE + "/operations/{code}/export")
    ResponseEntity<byte[]> exportOperations(@PathVariable String code,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String groupBy, @RequestParam(required = false) String table,
            @RequestParam(required = false) String sort) {
        return csv(reports.export(ReportService.Kind.OPERATIONS, code, table,
                new ReportService.Query(from, to, groupBy, null, null, sort)));
    }

    @GetMapping(BASE + "/performance/export")
    ResponseEntity<byte[]> exportPerformance(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String groupBy, @RequestParam(required = false) String table) {
        return csv(reports.export(ReportService.Kind.PERFORMANCE, null, table,
                new ReportService.Query(from, to, groupBy, null, null, null)));
    }

    @GetMapping(BASE + "/sales/export")
    ResponseEntity<byte[]> exportSales(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String groupBy, @RequestParam(required = false) String table) {
        return csv(reports.export(ReportService.Kind.SALES, null, table,
                new ReportService.Query(from, to, groupBy, null, null, null)));
    }

    private static <T> ResponseEntity<T> ok(T body) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(body);
    }

    private static ResponseEntity<byte[]> csv(ReportService.CsvFile file) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(CSV)
            .header(HttpHeaders.CONTENT_DISPOSITION,
                    ContentDisposition.attachment().filename(file.filename()).build().toString())
            .header("X-Content-Type-Options", "nosniff")
            .body(file.content());
    }
}
