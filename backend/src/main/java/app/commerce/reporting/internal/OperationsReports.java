package app.commerce.reporting.internal;

import static app.commerce.reporting.internal.Report.col;
import static app.commerce.reporting.internal.ReportPeriod.bucket;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.commerce.reporting.internal.Report.Column;
import app.commerce.reporting.internal.Report.Table;
import app.commerce.reporting.internal.Report.Type;
import app.commerce.shared.web.FieldErrors;

import org.springframework.stereotype.Component;

/**
 * The operational reports of EP-RPT-02 (Task 19A). Every figure is computed from recorded data through the
 * {@code report_*} views; nothing is estimated or filled in. The basis of each period figure (which timestamp places a
 * record in the period) is stated in the metric catalogue (TASK_19A_BACKEND_IMPLEMENTATION_REPORT.md) and in the
 * report notes. Inventory figures are a snapshot at generation time.
 */
@Component
class OperationsReports {

    /** Report codes and the permission each needs; PRODUCTS, CATEGORIES, SUPPORT, CUSTOMERS are owner-approved additions. */
    enum Code {
        ORDERS, FULFILLMENT, INVENTORY, LOW_STOCK, OUT_OF_STOCK, STOCK_MOVEMENTS, CANCELLATIONS_RETURNS, PRODUCTS,
        CATEGORIES, SUPPORT, CUSTOMERS;

        static Code parse(String value) {
            try {
                return Code.valueOf(value);
            } catch (IllegalArgumentException | NullPointerException e) {
                throw FieldErrors.invalid("code", "UNKNOWN_REPORT", "Unknown report code.");
            }
        }
    }

    static final String OPEN_ORDER = "('PLACED', 'CONFIRMED', 'IN_FULFILLMENT')";

    /** Active SKUs of products that are not archived, with stock at the active location (as InventoryQueryService). */
    static final String SKU_STOCK = """
            select s.sku_id, s.product_id, s.sku_code, s.low_stock_level, s.product_state, p.name_en, p.name_km,
                coalesce(b.sellable, 0) as sellable, coalesce(b.reserved, 0) as reserved,
                coalesce(b.available, 0) as available, coalesce(b.damaged, 0) as damaged,
                coalesce(b.returned_pending, 0) as returned_pending, coalesce(b.on_sales_hold, false) as on_sales_hold
            from report_sku s
            join report_product p on p.product_id = s.product_id
            left join (select sku_id, sum(sellable) as sellable, sum(reserved) as reserved, sum(available) as available,
                           sum(damaged) as damaged, sum(returned_pending) as returned_pending,
                           bool_or(on_sales_hold) as on_sales_hold
                       from report_inventory_balance group by sku_id) b on b.sku_id = s.sku_id
            where s.sku_active and s.product_state <> 'ARCHIVED'""";

    static final List<Column> SKU_COLUMNS = List.of(col("skuCode", Type.TEXT), col("productNameEn", Type.TEXT),
            col("productNameKm", Type.TEXT), col("productState", Type.TEXT), col("sellable", Type.INTEGER),
            col("reserved", Type.INTEGER), col("available", Type.INTEGER), col("damaged", Type.INTEGER),
            col("returnedPending", Type.INTEGER), col("onSalesHold", Type.BOOLEAN), col("lowStockLevel", Type.INTEGER));

    static final String SKU_SELECT = """
            select sku_code as "skuCode", name_en as "productNameEn", name_km as "productNameKm",
                product_state as "productState", sellable, reserved, available, damaged,
                returned_pending as "returnedPending", on_sales_hold as "onSalesHold",
                low_stock_level as "lowStockLevel"
            from (""" + SKU_STOCK + ") k";

    private final ReportReader reader;
    private final java.time.Clock clock;

    OperationsReports(ReportReader reader, java.time.Clock clock) {
        this.reader = reader;
        this.clock = clock;
    }

    record Request(ReportPeriod period, int page, int size, String sort, boolean withValues) {
    }

    Report run(Code code, Request r) {
        return switch (code) {
            case ORDERS -> orders(r);
            case FULFILLMENT -> fulfillment(r);
            case INVENTORY -> inventory(r);
            case LOW_STOCK -> lowStock(r);
            case OUT_OF_STOCK -> outOfStock(r);
            case STOCK_MOVEMENTS -> stockMovements(r);
            case CANCELLATIONS_RETURNS -> cancellationsReturns(r);
            case PRODUCTS -> products(r);
            case CATEGORIES -> categories(r);
            case SUPPORT -> support(r);
            case CUSTOMERS -> customers(r);
        };
    }

    private Report report(Code code, Request r, Map<String, Object> summary, Table series, Table detail,
            String... notes) {
        return new Report(code.name(), r.period().view(), clock.instant(), summary, series, detail,
                List.of(notes));
    }

    // ---- ORDERS ---------------------------------------------------------------------------------------------------

    Report orders(Request r) {
        Map<String, Object> p = r.period().params();
        Map<String, Object> summary = reader.row("""
                select count(*) as "placed",
                    count(*) filter (where state = 'PLACED') as "stillPlaced",
                    count(*) filter (where state = 'CONFIRMED') as "confirmed",
                    count(*) filter (where state = 'IN_FULFILLMENT') as "inFulfillment",
                    count(*) filter (where state = 'COMPLETED') as "completed",
                    count(*) filter (where state = 'CANCELLED') as "cancelled",
                    count(*) filter (where state = 'EXPIRED') as "expired",
                    count(*) filter (where fulfillment_method = 'DELIVERY') as "delivery",
                    count(*) filter (where fulfillment_method = 'PICKUP') as "pickup",
                    count(*) filter (where guest) as "guestOrders",
                    count(*) filter (where not guest) as "registeredOrders"
                from report_order where placed_at >= :start and placed_at < :end""", p);
        summary.put("completedInPeriod", reader.count(
                "select count(*) from report_order where completed_at >= :start and completed_at < :end", p));
        summary.put("cancelledInPeriod", reader.count("""
                select count(*) from report_order where state = 'CANCELLED' and closed_at >= :start and closed_at < :end""",
                p));
        summary.put("openNow", reader.count("select count(*) from report_order where state in " + OPEN_ORDER, Map.of()));
        Table series = ReportTables.series(reader, r.period(),
                List.of(col("placed", Type.INTEGER), col("completed", Type.INTEGER), col("cancelled", Type.INTEGER)),
                "select " + bucket("placed_at") + """
                         as bucket, count(*) as "placed" from report_order
                        where placed_at >= :start and placed_at < :end group by 1""",
                "select " + bucket("completed_at") + """
                         as bucket, count(*) as "completed" from report_order
                        where completed_at >= :start and completed_at < :end group by 1""",
                "select " + bucket("closed_at") + """
                         as bucket, count(*) as "cancelled" from report_order
                        where state = 'CANCELLED' and closed_at >= :start and closed_at < :end group by 1""");
        Table detail = ReportTables.page(reader, List.of(col("state", Type.TEXT), col("fulfillmentMethod", Type.TEXT),
                col("customerType", Type.TEXT), col("orders", Type.INTEGER)), """
                select state, fulfillment_method as "fulfillmentMethod",
                    case when guest then 'GUEST' else 'REGISTERED' end as "customerType", count(*) as "orders"
                from report_order where placed_at >= :start and placed_at < :end
                group by 1, 2, 3 order by 1, 2, 3""", p, r.page(), r.size());
        return report(Code.ORDERS, r, summary, series, detail,
                "placed and the state counts: orders placed in the period, by their current state.",
                "completedInPeriod: orders completed in the period; cancelledInPeriod: orders cancelled in the period.",
                "openNow: orders placed, confirmed, or in fulfillment at generation time.");
    }

    // ---- FULFILLMENT ----------------------------------------------------------------------------------------------

    Report fulfillment(Request r) {
        Map<String, Object> p = r.period().params();
        Map<String, Object> summary = reader.row("""
                select count(*) filter (where state = 'AWAITING_PREPARATION') as "awaitingPreparation",
                    count(*) filter (where state = 'PREPARED') as "prepared",
                    count(*) filter (where state = 'ASSIGNED') as "assigned",
                    count(*) filter (where state = 'OUT_FOR_DELIVERY') as "outForDelivery",
                    count(*) filter (where state = 'READY_FOR_PICKUP') as "readyForPickup",
                    count(*) filter (where state = 'UNCOLLECTED') as "uncollected",
                    count(*) filter (where state = 'FAILED') as "deliveryFailed"
                from report_fulfillment""", Map.of());
        summary.putAll(reader.row("""
                select count(*) filter (where f.method = 'DELIVERY') as "deliveredInPeriod",
                    count(*) filter (where f.method = 'PICKUP') as "collectedInPeriod",
                    round((percentile_cont(0.5) within group (
                        order by extract(epoch from f.completed_at - o.placed_at) / 3600))::numeric, 1)
                        as "medianHoursPlacedToCompleted"
                from report_fulfillment f join report_order o on o.order_id = f.order_id
                where f.completed_at >= :start and f.completed_at < :end""", p));
        Map<String, Object> attempts = reader.row("""
                select count(*) filter (where outcome = 'DELIVERED') as "attemptsDelivered",
                    count(*) filter (where outcome = 'FAILED') as "attemptsFailed",
                    count(*) filter (where attempt_number = 1) as "firstAttempts",
                    count(*) filter (where attempt_number = 1 and outcome = 'DELIVERED') as "firstAttemptsDelivered"
                from report_delivery_attempt
                where outcome is not null and outcome_recorded_at >= :start and outcome_recorded_at < :end""", p);
        summary.putAll(attempts);
        summary.put("firstAttemptDeliveryRatePercent",
                ReportTables.percent(attempts.get("firstAttemptsDelivered"), attempts.get("firstAttempts")));
        summary.put("failedAttemptsAwaitingReview", reader.count("""
                select count(*) from report_delivery_attempt where outcome = 'FAILED' and review_decision is null""",
                Map.of()));
        Table series = ReportTables.series(reader, r.period(), List.of(col("delivered", Type.INTEGER),
                col("collected", Type.INTEGER), col("failedAttempts", Type.INTEGER)),
                "select " + bucket("completed_at") + """
                         as bucket, count(*) filter (where method = 'DELIVERY') as "delivered",
                            count(*) filter (where method = 'PICKUP') as "collected"
                        from report_fulfillment where completed_at >= :start and completed_at < :end group by 1""",
                "select " + bucket("outcome_recorded_at") + """
                         as bucket, count(*) as "failedAttempts" from report_delivery_attempt
                        where outcome = 'FAILED' and outcome_recorded_at >= :start and outcome_recorded_at < :end
                        group by 1""");
        Table detail = ReportTables.page(reader, List.of(col("method", Type.TEXT), col("state", Type.TEXT),
                col("fulfillments", Type.INTEGER)), """
                select method, state, count(*) as "fulfillments" from report_fulfillment
                where created_at >= :start and created_at < :end group by 1, 2 order by 1, 2""", p, r.page(),
                r.size());
        return report(Code.FULFILLMENT, r, summary, series, detail,
                "Queue counts (awaitingPreparation to deliveryFailed, failedAttemptsAwaitingReview): at generation time.",
                "deliveredInPeriod, collectedInPeriod, medianHoursPlacedToCompleted: fulfillments completed in the period.",
                "Attempt figures: delivery attempts whose outcome was recorded in the period; firstAttemptDeliveryRatePercent"
                        + " = first attempts delivered / first attempts with an outcome.",
                "Detail: fulfillments created in the period, by their current state.");
    }

    // ---- INVENTORY ------------------------------------------------------------------------------------------------

    Report inventory(Request r) {
        Map<String, Object> summary = reader.row("""
                select count(*) as "activeSkus", coalesce(sum(sellable), 0) as "sellable",
                    coalesce(sum(reserved), 0) as "reserved", coalesce(sum(available), 0) as "available",
                    coalesce(sum(damaged), 0) as "damaged", coalesce(sum(returned_pending), 0) as "returnedPending",
                    count(*) filter (where on_sales_hold) as "onSalesHold",
                    count(*) filter (where available <= 0) as "outOfStock",
                    count(*) filter (where low_stock_level is not null and available <= low_stock_level) as "lowStock",
                    count(*) filter (where low_stock_level is null) as "withoutLowStockLevel"
                from (""" + SKU_STOCK + ") k", Map.of());
        Table detail = ReportTables.page(reader, SKU_COLUMNS, SKU_SELECT + " order by sku_code, sku_id", Map.of(),
                r.page(), r.size());
        return report(Code.INVENTORY, r, summary, null, detail,
                "Snapshot at generation time; the period does not apply. Active SKUs of products that are not archived.",
                "available = sellable - reserved at the active location. lowStock: SKUs with a level whose available"
                        + " stock is at or below it; SKUs without a level are never low (withoutLowStockLevel).");
    }

    Report lowStock(Request r) {
        Map<String, Object> p = r.period().params();
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("lowStock", reader.count("select count(*) from (" + SKU_STOCK
                + ") k where low_stock_level is not null and available <= low_stock_level", Map.of()));
        summary.put("signalsOpenedInPeriod", reader.count(
                "select count(*) from report_low_stock_signal where opened_at >= :start and opened_at < :end", p));
        summary.put("openSignals", reader.count(
                "select count(*) from report_low_stock_signal where closed_at is null", Map.of()));
        Table series = ReportTables.series(reader, r.period(), List.of(col("signalsOpened", Type.INTEGER)),
                "select " + bucket("opened_at") + """
                         as bucket, count(*) as "signalsOpened" from report_low_stock_signal
                        where opened_at >= :start and opened_at < :end group by 1""");
        Table detail = ReportTables.page(reader, SKU_COLUMNS, SKU_SELECT
                + " where low_stock_level is not null and available <= low_stock_level"
                + " order by available - low_stock_level, sku_code, sku_id", Map.of(), r.page(), r.size());
        return report(Code.LOW_STOCK, r, summary, series, detail,
                "Detail and lowStock: snapshot at generation time, most urgent first.",
                "signalsOpenedInPeriod: times a SKU fell to or below its level in the period, recorded by the"
                        + " low-stock monitor (every 15 minutes by default), each fall once.");
    }

    Report outOfStock(Request r) {
        Map<String, Object> summary = new LinkedHashMap<>();
        String where = " where available <= 0 and product_state = 'PUBLISHED'";
        summary.put("outOfStockPublished", reader.count("select count(*) from (" + SKU_STOCK + ") k" + where,
                Map.of()));
        Table detail = ReportTables.page(reader, SKU_COLUMNS, SKU_SELECT + where + " order by sku_code, sku_id",
                Map.of(), r.page(), r.size());
        return report(Code.OUT_OF_STOCK, r, summary, null, detail,
                "Snapshot at generation time: active SKUs of published products with no available stock.");
    }

    Report stockMovements(Request r) {
        Map<String, Object> p = r.period().params();
        Map<String, Object> summary = reader.row("""
                select count(*) as "movements",
                    coalesce(sum(sellable_delta) filter (where movement_type = 'RECEIPT'), 0) as "receivedUnits",
                    coalesce(-sum(sellable_delta) filter (where movement_type = 'DEDUCT'), 0) as "deductedUnits",
                    coalesce(sum(sellable_delta) filter (where movement_type = 'INSPECTED_SELLABLE'), 0)
                        as "restoredFromReturnsUnits",
                    count(*) filter (where movement_type = 'ADJUSTMENT') as "adjustments"
                from report_inventory_movement where occurred_at >= :start and occurred_at < :end""", p);
        Table series = ReportTables.series(reader, r.period(), List.of(col("receivedUnits", Type.INTEGER),
                col("deductedUnits", Type.INTEGER), col("adjustments", Type.INTEGER)),
                "select " + bucket("occurred_at") + """
                         as bucket,
                            coalesce(sum(sellable_delta) filter (where movement_type = 'RECEIPT'), 0) as "receivedUnits",
                            coalesce(-sum(sellable_delta) filter (where movement_type = 'DEDUCT'), 0) as "deductedUnits",
                            count(*) filter (where movement_type = 'ADJUSTMENT') as "adjustments"
                        from report_inventory_movement where occurred_at >= :start and occurred_at < :end group by 1""");
        Table detail = ReportTables.page(reader, List.of(col("movementType", Type.TEXT), col("movements", Type.INTEGER),
                col("sellableDelta", Type.INTEGER), col("reservedDelta", Type.INTEGER),
                col("damagedDelta", Type.INTEGER), col("returnedDelta", Type.INTEGER)), """
                select movement_type as "movementType", count(*) as "movements",
                    sum(sellable_delta) as "sellableDelta", sum(reserved_delta) as "reservedDelta",
                    sum(damaged_delta) as "damagedDelta", sum(returned_delta) as "returnedDelta"
                from report_inventory_movement where occurred_at >= :start and occurred_at < :end
                group by 1 order by 1""", p, r.page(), r.size());
        return report(Code.STOCK_MOVEMENTS, r, summary, series, detail,
                "Ledger movements that occurred in the period, by type; deltas are signed quantities.");
    }

    // ---- CANCELLATIONS_RETURNS ------------------------------------------------------------------------------------

    Report cancellationsReturns(Request r) {
        Map<String, Object> p = r.period().params();
        Map<String, Object> summary = reader.row("""
                select count(*) as "ordersPlaced", count(*) filter (where state = 'CANCELLED') as "placedThenCancelled"
                from report_order where placed_at >= :start and placed_at < :end""", p);
        summary.put("cancellationRatePercent",
                ReportTables.percent(summary.get("placedThenCancelled"), summary.get("ordersPlaced")));
        summary.putAll(reader.row("""
                select count(*) as "cancellationRequests",
                    count(*) filter (where source = 'CUSTOMER_REQUEST') as "customerRequests",
                    count(*) filter (where source <> 'CUSTOMER_REQUEST') as "staffCancellations",
                    count(*) filter (where state = 'REQUESTED') as "cancellationsPending",
                    count(*) filter (where state = 'APPROVED') as "cancellationsApproved",
                    count(*) filter (where state = 'REJECTED') as "cancellationsRejected"
                from report_cancellation where created_at >= :start and created_at < :end""", p));
        summary.putAll(reader.row("""
                select count(*) as "returnRequests",
                    count(*) filter (where state = 'REQUESTED') as "returnsPending",
                    count(*) filter (where state in ('APPROVED', 'GOODS_RECEIVED', 'ASSESSED')) as "returnsApproved",
                    count(*) filter (where state = 'REJECTED') as "returnsRejected",
                    coalesce((select sum(l.quantity) from report_return_line l join report_return x
                              on x.return_id = l.return_id
                              where x.created_at >= :start and x.created_at < :end), 0) as "returnUnitsRequested"
                from report_return where created_at >= :start and created_at < :end""", p));
        summary.putAll(reader.row("""
                select coalesce(sum(quantity) filter (where received_at >= :start and received_at < :end), 0)
                        as "unitsReceivedBack",
                    coalesce(sum(quantity) filter (where source_type = 'FAILED_DELIVERY'
                        and received_at >= :start and received_at < :end), 0) as "unitsRecoveredFromFailedDelivery",
                    coalesce(sum(sellable_quantity) filter (where inspected_at >= :start and inspected_at < :end), 0)
                        as "unitsInspectedSellable",
                    coalesce(sum(damaged_quantity) filter (where inspected_at >= :start and inspected_at < :end), 0)
                        as "unitsInspectedDamaged",
                    count(*) filter (where inspected_at is null) as "itemsAwaitingInspection"
                from report_returned_goods""", p));
        Table series = ReportTables.series(reader, r.period(), List.of(col("cancellationRequests", Type.INTEGER),
                col("returnRequests", Type.INTEGER), col("unitsReceivedBack", Type.INTEGER)),
                "select " + bucket("created_at") + """
                         as bucket, count(*) as "cancellationRequests" from report_cancellation
                        where created_at >= :start and created_at < :end group by 1""",
                "select " + bucket("created_at") + """
                         as bucket, count(*) as "returnRequests" from report_return
                        where created_at >= :start and created_at < :end group by 1""",
                "select " + bucket("received_at") + """
                         as bucket, sum(quantity) as "unitsReceivedBack" from report_returned_goods
                        where received_at >= :start and received_at < :end group by 1""");
        Table detail = ReportTables.page(reader, List.of(col("kind", Type.TEXT), col("source", Type.TEXT),
                col("state", Type.TEXT), col("requests", Type.INTEGER)), """
                select * from (
                    select 'CANCELLATION' as "kind", source as "source", state as "state", count(*) as "requests"
                    from report_cancellation where created_at >= :start and created_at < :end group by 2, 3
                    union all
                    select 'RETURN', requested_by_type, state, count(*)
                    from report_return where created_at >= :start and created_at < :end group by 2, 3) t
                order by 1, 2, 3""", p, r.page(), r.size());
        return report(Code.CANCELLATIONS_RETURNS, r, summary, series, detail,
                "cancellationRatePercent: orders placed in the period that are now cancelled / orders placed in the period.",
                "Requests: created in the period, by current state. Received and inspected units: by the time of receipt"
                        + " or inspection. Reasons are free text and are not aggregated.",
                "No refund figures: refunds are deferred (UBD-21).");
    }

    // ---- PRODUCTS and CATEGORIES (owner-approved additions) --------------------------------------------------------

    static final String PRODUCT_ACTIVITY = """
            with ordered as (
                select l.product_id, sum(l.quantity) as units, count(distinct l.order_id) as orders
                from report_order_line l join report_order o on o.order_id = l.order_id
                where o.placed_at >= :start and o.placed_at < :end and o.state not in ('CANCELLED', 'EXPIRED')
                group by 1),
            completed as (
                select l.product_id, sum(l.quantity) as units, sum(l.line_total_amount) as value
                from report_order_line l join report_order o on o.order_id = l.order_id
                where o.completed_at >= :start and o.completed_at < :end
                group by 1),
            returned as (
                select ol.product_id, sum(rl.quantity) as units
                from report_return_line rl join report_return x on x.return_id = rl.return_id
                join report_order_line ol on ol.order_line_id = rl.order_line_id
                where x.created_at >= :start and x.created_at < :end and x.state <> 'REJECTED'
                group by 1),
            activity as (
                select a.product_id, coalesce(ordered.units, 0) as units_ordered, coalesce(ordered.orders, 0) as orders,
                    coalesce(completed.units, 0) as units_completed, coalesce(completed.value, 0) as completed_value,
                    coalesce(returned.units, 0) as units_returned
                from (select product_id from ordered union select product_id from completed
                      union select product_id from returned) a
                left join ordered on ordered.product_id = a.product_id
                left join completed on completed.product_id = a.product_id
                left join returned on returned.product_id = a.product_id)
            """;

    static String productOrder(String sort) {
        return switch (sort == null ? "unitsCompleted" : sort) {
            case "unitsCompleted" -> "units_completed desc";
            case "unitsOrdered" -> "units_ordered desc";
            case "orders" -> "orders desc";
            case "unitsReturnRequested" -> "units_returned desc";
            default -> throw FieldErrors.invalid("sort", "INVALID_SORT",
                    "Use unitsCompleted, unitsOrdered, orders, or unitsReturnRequested.");
        };
    }

    Report products(Request r) {
        Map<String, Object> p = r.period().params();
        String value = r.withValues() ? ", completed_value as \"completedLineValue\"" : "";
        List<Column> columns = new ArrayList<>(List.of(col("productId", Type.ID), col("productNameEn", Type.TEXT),
                col("productNameKm", Type.TEXT), col("productState", Type.TEXT), col("unitsOrdered", Type.INTEGER),
                col("orders", Type.INTEGER), col("unitsCompleted", Type.INTEGER),
                col("unitsReturnRequested", Type.INTEGER)));
        if (r.withValues()) {
            columns.add(col("completedLineValue", Type.MONEY));
        }
        Map<String, Object> summary = reader.row(PRODUCT_ACTIVITY + """
                select count(*) as "productsWithActivity", coalesce(sum(units_ordered), 0) as "unitsOrdered",
                    coalesce(sum(units_completed), 0) as "unitsCompleted",
                    coalesce(sum(units_returned), 0) as "unitsReturnRequested"
                from activity""", p);
        Table detail = ReportTables.page(reader, columns, PRODUCT_ACTIVITY + """
                select x.product_id as "productId", pr.name_en as "productNameEn", pr.name_km as "productNameKm",
                    pr.state as "productState", units_ordered as "unitsOrdered", orders as "orders",
                    units_completed as "unitsCompleted", units_returned as "unitsReturnRequested"
                """ + value + """
                 from activity x join report_product pr on pr.product_id = x.product_id
                order by """ + " " + productOrder(r.sort()) + ", x.product_id", p, r.page(), r.size());
        return report(Code.PRODUCTS, r, summary, null, detail,
                "Addition approved by the owner on 2026-12-08 (not a numbered requirement).",
                "unitsOrdered and orders: orders placed in the period that are not cancelled or expired;"
                        + " unitsCompleted: orders completed in the period; unitsReturnRequested: return requests created"
                        + " in the period and not rejected.",
                "Names are the current catalogue names; order lines keep the name at the time of sale.",
                r.withValues() ? "completedLineValue: line totals at order prices of orders completed in the period"
                        + " (operational, not accounting revenue)." : "Values are shown only with REPORT_SALES.");
    }

    Report categories(Request r) {
        Map<String, Object> p = r.period().params();
        Table detail = ReportTables.page(reader, List.of(col("categoryId", Type.ID), col("categoryNameEn", Type.TEXT),
                col("categoryNameKm", Type.TEXT), col("products", Type.INTEGER), col("unitsOrdered", Type.INTEGER),
                col("unitsCompleted", Type.INTEGER), col("unitsReturnRequested", Type.INTEGER)), PRODUCT_ACTIVITY + """
                select c.category_id as "categoryId", min(c.category_name_en) as "categoryNameEn",
                    min(c.category_name_km) as "categoryNameKm", count(distinct x.product_id) as "products",
                    sum(units_ordered) as "unitsOrdered", sum(units_completed) as "unitsCompleted",
                    sum(units_returned) as "unitsReturnRequested"
                from activity x join report_product_category c on c.product_id = x.product_id
                group by c.category_id
                order by "unitsCompleted" desc, c.category_id""", p, r.page(), r.size());
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("categoriesWithActivity", detail.total());
        return report(Code.CATEGORIES, r, summary, null, detail,
                "Addition approved by the owner on 2026-12-08. Uses the current classification: a product in several"
                        + " categories counts in each, so category totals may exceed product totals.");
    }

    // ---- SUPPORT (owner-approved addition) ------------------------------------------------------------------------

    Report support(Request r) {
        Map<String, Object> p = r.period().params();
        Map<String, Object> summary = reader.row("""
                select count(*) as "received", count(*) filter (where signed_in) as "fromSignedInCustomers",
                    count(*) filter (where not signed_in) as "fromGuests",
                    count(*) filter (where linked_order) as "linkedToOrder",
                    count(*) filter (where state <> 'CLOSED') as "stillOpen"
                from report_inquiry where created_at >= :start and created_at < :end""", p);
        summary.putAll(reader.row("""
                select count(*) as "closedInPeriod",
                    round((percentile_cont(0.5) within group (
                        order by extract(epoch from closed_at - created_at) / 3600))::numeric, 1) as "medianHoursToClose"
                from report_inquiry where closed_at >= :start and closed_at < :end""", p));
        summary.putAll(reader.row("""
                select count(*) filter (where state <> 'CLOSED') as "openNow",
                    count(*) filter (where state <> 'CLOSED' and not assigned) as "openUnassigned",
                    count(*) filter (where state <> 'CLOSED' and created_at < now() - interval '3 days')
                        as "openOlderThan3Days"
                from report_inquiry""", Map.of()));
        Table series = ReportTables.series(reader, r.period(), List.of(col("received", Type.INTEGER),
                col("closed", Type.INTEGER)),
                "select " + bucket("created_at") + """
                         as bucket, count(*) as "received" from report_inquiry
                        where created_at >= :start and created_at < :end group by 1""",
                "select " + bucket("closed_at") + """
                         as bucket, count(*) as "closed" from report_inquiry
                        where closed_at >= :start and closed_at < :end group by 1""");
        return report(Code.SUPPORT, r, summary, series, null,
                "Addition approved by the owner on 2026-12-08. Contact form inquiries only (support threads deferred).",
                "received: created in the period; closedInPeriod and medianHoursToClose: closed in the period;"
                        + " openNow, openUnassigned, openOlderThan3Days: at generation time. No message text or contact.");
    }

    // ---- CUSTOMERS (owner-approved addition, REPORT_PERFORMANCE) --------------------------------------------------

    Report customers(Request r) {
        Map<String, Object> p = r.period().params();
        Map<String, Object> summary = reader.row("""
                select count(*) filter (where created_at >= :start and created_at < :end) as "newAccounts",
                    count(*) filter (where status = 'ACTIVE') as "activeAccountsNow",
                    count(*) filter (where closed_at >= :start and closed_at < :end) as "closedInPeriod"
                from report_customer""", p);
        summary.putAll(reader.row("""
                with buyers as (
                    select customer_id, count(*) as orders from report_order
                    where not guest and placed_at >= :start and placed_at < :end group by 1),
                firsts as (
                    select customer_id, min(placed_at) as first_at from report_order where not guest group by 1)
                select count(*) as "buyingCustomers",
                    count(*) filter (where f.first_at >= :start) as "firstTimeBuyers",
                    count(*) filter (where f.first_at < :start) as "returningBuyers",
                    count(*) filter (where b.orders > 1) as "customersWithSeveralOrders"
                from buyers b join firsts f on f.customer_id = b.customer_id""", p));
        summary.putAll(reader.row("""
                select count(*) filter (where guest) as "guestOrders", count(*) filter (where not guest) as "registeredOrders"
                from report_order where placed_at >= :start and placed_at < :end""", p));
        Table series = ReportTables.series(reader, r.period(), List.of(col("newAccounts", Type.INTEGER),
                col("registeredOrders", Type.INTEGER), col("guestOrders", Type.INTEGER)),
                "select " + bucket("created_at") + """
                         as bucket, count(*) as "newAccounts" from report_customer
                        where created_at >= :start and created_at < :end group by 1""",
                "select " + bucket("placed_at") + """
                         as bucket, count(*) filter (where not guest) as "registeredOrders",
                            count(*) filter (where guest) as "guestOrders"
                        from report_order where placed_at >= :start and placed_at < :end group by 1""");
        Table detail = ReportTables.page(reader, List.of(col("ordersInPeriod", Type.TEXT),
                col("customers", Type.INTEGER)), """
                select band as "ordersInPeriod", count(*) as "customers" from (
                    select case when count(*) = 1 then '1' when count(*) = 2 then '2'
                                when count(*) <= 5 then '3-5' else '6+' end as band,
                           case when count(*) = 1 then 1 when count(*) = 2 then 2 when count(*) <= 5 then 3 else 4 end
                               as position
                    from report_order where not guest and placed_at >= :start and placed_at < :end
                    group by customer_id) t
                group by band, position order by position""", p, r.page(), r.size());
        return report(Code.CUSTOMERS, r, summary, series, detail,
                "Addition approved by the owner on 2026-12-08: aggregates only, never names, contacts, or lists of people.",
                "firstTimeBuyers: registered customers whose first order ever was placed in the period;"
                        + " returningBuyers: those who had ordered before it. Guest orders cannot be linked to people.");
    }
}
