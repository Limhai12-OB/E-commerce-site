package app.commerce.reporting.internal;

import static app.commerce.reporting.internal.Report.col;
import static app.commerce.reporting.internal.ReportPeriod.bucket;

import java.time.Clock;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.commerce.reporting.internal.Report.Table;
import app.commerce.reporting.internal.Report.Type;

import org.springframework.stereotype.Component;

/**
 * EP-RPT-03 performance (period over period) and EP-RPT-04 sales (Task 19A).
 *
 * <p>Sales follows the owner decision of 2026-12-08: operational, non-accounting figures in the order currency (USD
 * only today). It reports order value, completed order value, cash payments recorded by staff, and amounts still
 * awaiting payment. It never calls anything revenue and has no refund or net figures (UBD-59, UBD-21 unresolved).
 */
@Component
class BusinessReports {

    private final ReportReader reader;
    private final Clock clock;

    BusinessReports(ReportReader reader, Clock clock) {
        this.reader = reader;
        this.clock = clock;
    }

    // ---- EP-RPT-03 ------------------------------------------------------------------------------------------------

    /** Performance indicators; each keeps its own basis (see the notes). */
    Map<String, Object> indicators(ReportPeriod period) {
        Map<String, Object> p = period.params();
        Map<String, Object> k = new LinkedHashMap<>();
        Map<String, Object> orders = reader.row("""
                select count(*) as placed, count(*) filter (where state = 'CANCELLED') as cancelled
                from report_order where placed_at >= :start and placed_at < :end""", p);
        k.put("ordersPlaced", orders.get("placed"));
        k.put("ordersCompleted", reader.count(
                "select count(*) from report_order where completed_at >= :start and completed_at < :end", p));
        k.put("cancellationRatePercent", ReportTables.percent(orders.get("cancelled"), orders.get("placed")));
        k.put("medianHoursPlacedToCompleted", reader.row("""
                select round((percentile_cont(0.5) within group (
                    order by extract(epoch from f.completed_at - o.placed_at) / 3600))::numeric, 1) as v
                from report_fulfillment f join report_order o on o.order_id = f.order_id
                where f.completed_at >= :start and f.completed_at < :end""", p).get("v"));
        Map<String, Object> first = reader.row("""
                select count(*) as attempts, count(*) filter (where outcome = 'DELIVERED') as delivered
                from report_delivery_attempt where attempt_number = 1 and outcome is not null
                  and outcome_recorded_at >= :start and outcome_recorded_at < :end""", p);
        k.put("firstAttemptDeliveryRatePercent", ReportTables.percent(first.get("delivered"), first.get("attempts")));
        k.put("returnRequests", reader.count(
                "select count(*) from report_return where created_at >= :start and created_at < :end", p));
        k.put("newCustomerAccounts", reader.count(
                "select count(*) from report_customer where created_at >= :start and created_at < :end", p));
        k.put("inquiriesReceived", reader.count(
                "select count(*) from report_inquiry where created_at >= :start and created_at < :end", p));
        k.put("medianHoursToCloseInquiry", reader.row("""
                select round((percentile_cont(0.5) within group (
                    order by extract(epoch from closed_at - created_at) / 3600))::numeric, 1) as v
                from report_inquiry where closed_at >= :start and closed_at < :end""", p).get("v"));
        return k;
    }

    Report performance(ReportPeriod period) {
        Map<String, Object> current = indicators(period);
        ReportPeriod before = period.previous();
        Map<String, Object> previous = indicators(before);
        List<Map<String, Object>> rows = new ArrayList<>();
        current.forEach((key, value) -> {
            Object old = previous.get(key);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("indicator", key);
            row.put("current", value);
            row.put("previous", old);
            row.put("change", value == null || old == null ? null
                    : ReportTables.number(value).subtract(ReportTables.number(old)));
            row.put("changePercent", value == null || old == null ? null
                    : ReportTables.percent(ReportTables.number(value).subtract(ReportTables.number(old)), old));
            rows.add(row);
        });
        Table detail = Table.of(List.of(col("indicator", Type.TEXT), col("current", Type.DECIMAL),
                col("previous", Type.DECIMAL), col("change", Type.DECIMAL), col("changePercent", Type.PERCENT)), rows);
        Table series = ReportTables.series(reader, period, List.of(col("placed", Type.INTEGER),
                col("completed", Type.INTEGER)),
                "select " + bucket("placed_at") + """
                         as bucket, count(*) as "placed" from report_order
                        where placed_at >= :start and placed_at < :end group by 1""",
                "select " + bucket("completed_at") + """
                         as bucket, count(*) as "completed" from report_order
                        where completed_at >= :start and completed_at < :end group by 1""");
        Map<String, Object> summary = new LinkedHashMap<>(current);
        summary.put("previousFrom", before.from());
        summary.put("previousTo", before.to());
        return new Report("PERFORMANCE", period.view(), clock.instant(), summary, series, detail, List.of(
                "Compared with the period of the same length just before (previousFrom to previousTo).",
                "ordersPlaced, cancellationRatePercent: orders placed in the period; ordersCompleted and"
                        + " medianHoursPlacedToCompleted: completed in the period; firstAttemptDeliveryRatePercent:"
                        + " first attempts whose outcome was recorded in the period.",
                "changePercent is empty when the previous value is zero or missing; a missing median means no data."));
    }

    // ---- EP-RPT-04 ------------------------------------------------------------------------------------------------

    Report sales(ReportPeriod period, int page, int size) {
        Map<String, Object> p = period.params();
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("currency", "USD");
        summary.putAll(reader.row("""
                select count(*) filter (where state not in ('CANCELLED', 'EXPIRED')) as "ordersPlaced",
                    coalesce(sum(total_amount) filter (where state not in ('CANCELLED', 'EXPIRED')), 0)
                        as "orderValuePlaced"
                from report_order where currency = 'USD' and placed_at >= :start and placed_at < :end""", p));
        summary.putAll(reader.row("""
                select count(*) as "ordersCompleted", coalesce(sum(total_amount), 0) as "completedOrderValue",
                    coalesce(sum(subtotal_amount), 0) as "completedItemsValue",
                    coalesce(sum(delivery_charge_amount), 0) as "completedDeliveryCharges"
                from report_order where currency = 'USD' and completed_at >= :start and completed_at < :end""", p));
        summary.putAll(reader.row("""
                select count(*) as "paymentsRecorded", coalesce(sum(paid_amount), 0) as "recordedPaymentAmount"
                from report_order where currency = 'USD' and paid_at >= :start and paid_at < :end""", p));
        summary.putAll(reader.row("""
                select count(*) as "ordersAwaitingPayment", coalesce(sum(amount_due), 0) as "amountAwaitingPayment"
                from report_order where currency = 'USD'
                  and state in ('PLACED', 'CONFIRMED', 'IN_FULFILLMENT', 'COMPLETED')
                  and payment_state in ('AWAITING_PAYMENT', 'PENDING_VERIFICATION')""", Map.of()));
        summary.put("ordersInOtherCurrencies", reader.count("""
                select count(*) from report_order where currency <> 'USD' and placed_at >= :start and placed_at < :end""",
                p));
        Table series = ReportTables.series(reader, period, List.of(col("orderValuePlaced", Type.MONEY),
                col("completedOrderValue", Type.MONEY), col("recordedPaymentAmount", Type.MONEY)),
                "select " + bucket("placed_at") + """
                         as bucket, sum(total_amount) as "orderValuePlaced" from report_order
                        where currency = 'USD' and state not in ('CANCELLED', 'EXPIRED')
                          and placed_at >= :start and placed_at < :end group by 1""",
                "select " + bucket("completed_at") + """
                         as bucket, sum(total_amount) as "completedOrderValue" from report_order
                        where currency = 'USD' and completed_at >= :start and completed_at < :end group by 1""",
                "select " + bucket("paid_at") + """
                         as bucket, sum(paid_amount) as "recordedPaymentAmount" from report_order
                        where currency = 'USD' and paid_at >= :start and paid_at < :end group by 1""");
        Table detail = ReportTables.page(reader, List.of(col("breakdown", Type.TEXT), col("key", Type.TEXT),
                col("currency", Type.TEXT), col("orders", Type.INTEGER), col("amount", Type.MONEY)), """
                select * from (
                    select 'ORDER_STATE' as "breakdown", state as "key", currency as "currency", count(*) as "orders",
                        sum(total_amount) as "amount"
                    from report_order where placed_at >= :start and placed_at < :end group by 2, 3
                    union all
                    select 'PAYMENT_RECORDED', payment_method, currency, count(*), sum(paid_amount)
                    from report_order where paid_at >= :start and paid_at < :end group by 2, 3) t
                order by 1, 3, 2""", p, page, size);
        return new Report("SALES", period.view(), clock.instant(), summary, series, detail, List.of(
                "Operational figures from orders and recorded cash payments; not accounting revenue. No refunds,"
                        + " discounts, taxes, or net amounts (UBD-59 and UBD-21 unresolved). Amounts in USD.",
                "orderValuePlaced: totals of orders placed in the period that are not cancelled or expired;"
                        + " completedOrderValue: orders completed in the period; recordedPaymentAmount: cash payments"
                        + " recorded by staff in the period (PAY_AT_PICKUP or CASH_ON_DELIVERY).",
                "amountAwaitingPayment: at generation time, open or completed orders whose payment is not yet recorded.",
                "Detail ORDER_STATE: orders placed in the period by current state, including cancelled and expired."));
    }
}
