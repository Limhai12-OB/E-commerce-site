package app.commerce.reporting.internal;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.security.Permission;

import org.springframework.stereotype.Component;

/**
 * EP-RPT-01 operational overview and EP-RPT-05 alerts (Task 19A). Live counts at generation time, plus the figures
 * of a period. Sections a caller may not see are left out (null), never shown as zero; a zero means no records.
 */
@Component
class DashboardService {

    private final ReportReader reader;
    private final Clock clock;

    DashboardService(ReportReader reader, Clock clock) {
        this.reader = reader;
        this.clock = clock;
    }

    record Overview(Instant generatedAt, String zone, LocalDate today, Report.PeriodView period,
            Map<String, Object> operations, Map<String, Object> periodFigures, Map<String, Object> payments,
            Map<String, Object> customers) {
    }

    record Alert(String code, String severity, long count) {
    }

    Overview overview(ReportPeriod period) {
        return reader.read(() -> {
            LocalDate today = LocalDate.now(clock.withZone(reader.zone));
            ReportPeriod day = new ReportPeriod(today, today, ReportPeriod.GroupBy.DAY, reader.zone,
                    today.atStartOfDay(reader.zone).toInstant(),
                    today.plusDays(1).atStartOfDay(reader.zone).toInstant());
            Map<String, Object> ops = new LinkedHashMap<>();
            ops.put("ordersPlacedToday", reader.count(
                    "select count(*) from report_order where placed_at >= :start and placed_at < :end", day.params()));
            ops.putAll(reader.row("""
                    select count(*) filter (where state = 'PLACED') as "awaitingConfirmation",
                        count(*) filter (where state in ('CONFIRMED', 'IN_FULFILLMENT')) as "inFulfillment"
                    from report_order""", Map.of()));
            ops.putAll(reader.row("""
                    select count(*) filter (where state = 'READY_FOR_PICKUP') as "readyForPickup",
                        count(*) filter (where state = 'OUT_FOR_DELIVERY') as "outForDelivery",
                        count(*) filter (where state = 'UNCOLLECTED') as "uncollectedPickups"
                    from report_fulfillment""", Map.of()));
            ops.putAll(live());
            Map<String, Object> figures = reader.row("""
                    select count(*) as "ordersPlaced", count(*) filter (where state = 'CANCELLED') as "placedThenCancelled"
                    from report_order where placed_at >= :start and placed_at < :end""", period.params());
            figures.put("ordersCompleted", reader.count(
                    "select count(*) from report_order where completed_at >= :start and completed_at < :end",
                    period.params()));
            Map<String, Object> payments = null;
            if (CurrentPrincipal.has(Permission.REPORT_SALES)) {
                payments = reader.row("""
                        select count(*) as "paymentsRecordedToday", coalesce(sum(paid_amount), 0) as "amountRecordedToday"
                        from report_order where currency = 'USD' and paid_at >= :start and paid_at < :end""",
                        day.params());
                payments.putAll(reader.row("""
                        select count(*) as "ordersAwaitingPayment", coalesce(sum(amount_due), 0) as "amountAwaitingPayment"
                        from report_order where currency = 'USD'
                          and state in ('PLACED', 'CONFIRMED', 'IN_FULFILLMENT', 'COMPLETED')
                          and payment_state in ('AWAITING_PAYMENT', 'PENDING_VERIFICATION')""", Map.of()));
                payments.put("currency", "USD");
            }
            Map<String, Object> customers = null;
            if (CurrentPrincipal.has(Permission.REPORT_PERFORMANCE)) {
                customers = new LinkedHashMap<>();
                customers.put("newAccountsToday", reader.count(
                        "select count(*) from report_customer where created_at >= :start and created_at < :end",
                        day.params()));
                customers.put("newAccountsInPeriod", reader.count(
                        "select count(*) from report_customer where created_at >= :start and created_at < :end",
                        period.params()));
            }
            return new Overview(clock.instant(), reader.zone.getId(), today, period.view(), ops, figures, payments,
                    customers);
        });
    }

    /** Counts of work waiting, shared by the overview and the alerts. */
    private Map<String, Object> live() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("failedDeliveriesAwaitingReview", reader.count(
                "select count(*) from report_delivery_attempt where outcome = 'FAILED' and review_decision is null",
                Map.of()));
        m.put("openOrderExceptions", reader.count("select count(*) from report_order_exception where state = 'OPEN'",
                Map.of()));
        m.put("pendingCancellationRequests", reader.count(
                "select count(*) from report_cancellation where state = 'REQUESTED'", Map.of()));
        m.put("pendingReturnRequests", reader.count("select count(*) from report_return where state = 'REQUESTED'",
                Map.of()));
        m.put("returnedGoodsAwaitingInspection", reader.count(
                "select count(*) from report_returned_goods where inspected_at is null", Map.of()));
        m.put("lowStockSkus", reader.count("select count(*) from (" + OperationsReports.SKU_STOCK
                + ") k where low_stock_level is not null and available <= low_stock_level", Map.of()));
        m.put("outOfStockPublishedSkus", reader.count("select count(*) from (" + OperationsReports.SKU_STOCK
                + ") k where available <= 0 and product_state = 'PUBLISHED'", Map.of()));
        m.put("openInquiries", reader.count("select count(*) from report_inquiry where state <> 'CLOSED'", Map.of()));
        m.put("pendingApprovals", reader.count("select count(*) from report_approval_request where state = 'PENDING'",
                Map.of()));
        return m;
    }

    /** One alert per kind of waiting work the caller can act on, only when there is some (FR-ADM-003). */
    List<Alert> alerts() {
        Set<Permission> held = CurrentPrincipal.permissions();
        return reader.read(() -> {
            List<Alert> alerts = new ArrayList<>();
            boolean inventory = held.contains(Permission.INVENTORY_VIEW) || held.contains(Permission.REPORT_OPERATIONS);
            if (held.contains(Permission.ORDER_VIEW)) {
                add(alerts, "ORDERS_AWAITING_CONFIRMATION", "WARNING",
                        "select count(*) from report_order where state = 'PLACED'");
                add(alerts, "ORDER_EXCEPTIONS_OPEN", "ACTION_NEEDED",
                        "select count(*) from report_order_exception where state = 'OPEN'");
            }
            if (held.contains(Permission.FULFILLMENT_MANAGE)) {
                add(alerts, "FAILED_DELIVERIES_AWAITING_REVIEW", "ACTION_NEEDED",
                        "select count(*) from report_delivery_attempt where outcome = 'FAILED' and review_decision is null");
                add(alerts, "PICKUPS_UNCOLLECTED", "WARNING",
                        "select count(*) from report_fulfillment where state = 'UNCOLLECTED'");
            }
            if (held.contains(Permission.CANCELLATION_DECIDE)) {
                add(alerts, "CANCELLATION_REQUESTS_PENDING", "ACTION_NEEDED",
                        "select count(*) from report_cancellation where state = 'REQUESTED'");
            }
            if (held.contains(Permission.RETURN_DECIDE)) {
                add(alerts, "RETURN_REQUESTS_PENDING", "ACTION_NEEDED",
                        "select count(*) from report_return where state = 'REQUESTED'");
            }
            if (held.contains(Permission.INVENTORY_INSPECT)) {
                add(alerts, "RETURNED_GOODS_AWAITING_INSPECTION", "WARNING",
                        "select count(*) from report_returned_goods where inspected_at is null");
            }
            if (inventory) {
                add(alerts, "OUT_OF_STOCK", "ACTION_NEEDED", "select count(*) from (" + OperationsReports.SKU_STOCK
                        + ") k where available <= 0 and product_state = 'PUBLISHED'");
                add(alerts, "LOW_STOCK", "WARNING", "select count(*) from (" + OperationsReports.SKU_STOCK
                        + ") k where low_stock_level is not null and available <= low_stock_level and available > 0");
            }
            if (held.contains(Permission.SUPPORT_HANDLE)) {
                add(alerts, "INQUIRIES_OPEN", "WARNING", "select count(*) from report_inquiry where state <> 'CLOSED'");
                add(alerts, "NOTIFICATIONS_FAILED", "WARNING", """
                        select count(*) from report_notification where state = 'FAILED'
                          and recipient_type in ('CUSTOMER', 'GUEST') and created_at > now() - interval '7 days'""");
            }
            if (held.contains(Permission.ADJUSTMENT_APPROVE) || held.contains(Permission.TRANSFER_APPROVE)
                    || held.contains(Permission.ACCESS_APPROVE)) {
                add(alerts, "APPROVALS_PENDING", "ACTION_NEEDED",
                        "select count(*) from report_approval_request where state = 'PENDING'");
            }
            if (held.contains(Permission.AUDIT_VIEW)) {
                add(alerts, "SCHEDULED_JOBS_FAILING", "ACTION_NEEDED",
                        "select count(*) from report_scheduled_job where consecutive_failures > 0");
            }
            return alerts;
        });
    }

    private void add(List<Alert> alerts, String code, String severity, String sql) {
        long count = reader.count(sql, Map.of());
        if (count > 0) {
            alerts.add(new Alert(code, severity, count));
        }
    }
}
