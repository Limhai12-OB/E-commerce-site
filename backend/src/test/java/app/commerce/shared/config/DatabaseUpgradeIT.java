package app.commerce.shared.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import app.commerce.FreshDatabase;

import org.junit.jupiter.api.Test;

/**
 * A database created by Task 13 upgrades to the current schema in place, keeping its data (MIGRATION_STRATEGY.md
 * Section 2): no previously applied migration changed, none is re-run, and existing sessions survive.
 */
class DatabaseUpgradeIT {

    static final String TASK_13_LAST_VERSION = "202612070910";
    static final String MILESTONE_1_LAST_VERSION = "202612071070";
    static final String TASK_15A_LAST_VERSION = "202612081030";
    static final String TASK_16A_LAST_VERSION = "202612081140";
    static final String TASK_17A_LAST_VERSION = "202612081220";
    static final String TASK_18A_LAST_VERSION = "202612081330";
    static final String TASK_20A_LAST_VERSION = "202612081500";

    @Test
    void aTask13DatabaseUpgradesInPlace() throws Exception {
        String database = FreshDatabase.create();
        FreshDatabase.migrate(database, TASK_13_LAST_VERSION);
        try (Connection c = FreshDatabase.asOwner(database); Statement s = c.createStatement()) {
            s.execute("""
                    insert into commerce.spring_session (primary_id, session_id, creation_time, last_access_time,
                        max_inactive_interval, expiry_time, principal_name)
                    values ('upgrade-primary', 'upgrade-session', 0, 0, 1800, 9999999999999, null)""");
        }

        FreshDatabase.migrate(database, "latest");

        try (Connection c = FreshDatabase.asOwner(database); Statement s = c.createStatement()) {
            ResultSet kept = s.executeQuery("select count(*) from commerce.spring_session where session_id = 'upgrade-session'");
            kept.next();
            assertThat(kept.getInt(1)).isEqualTo(1);
            ResultSet history = s.executeQuery(
                "select version, success from commerce.flyway_schema_history where version is not null order by installed_rank");
            List<String> versions = new ArrayList<>();
            while (history.next()) {
                assertThat(history.getBoolean(2)).isTrue();
                versions.add(history.getString(1));
            }
            assertThat(versions).hasSize(40).startsWith("202612070900", TASK_13_LAST_VERSION);
            ResultSet settings = s.executeQuery("select count(*) from commerce.business_setting where value is not null");
            settings.next();
            assertThat(settings.getInt(1)).isZero();
            ResultSet staff = s.executeQuery("select count(*) from commerce.staff_account");
            staff.next();
            assertThat(staff.getInt(1)).as("no account is created by a migration").isZero();
        }
        // A second run has nothing to do.
        FreshDatabase.migrate(database, "latest");
    }

    /** A Milestone 1 database gains the catalog and inventory schema, and keeps its roles and approval policies. */
    @Test
    void aMilestone1DatabaseUpgradesInPlace() throws Exception {
        String database = FreshDatabase.create();
        FreshDatabase.migrate(database, MILESTONE_1_LAST_VERSION);
        int policiesBefore;
        try (Connection c = FreshDatabase.asOwner(database); Statement s = c.createStatement()) {
            ResultSet policies = s.executeQuery("select count(*) from commerce.approval_policy");
            policies.next();
            policiesBefore = policies.getInt(1);
        }

        FreshDatabase.migrate(database, "latest");

        try (Connection c = FreshDatabase.asOwner(database); Statement s = c.createStatement()) {
            ResultSet grant = s.executeQuery("""
                    select count(*) from commerce.role_permission rp join commerce.role r on r.id = rp.role_id
                    where r.code = 'INVENTORY_MANAGER' and rp.permission_code = 'SALES_HOLD_MANAGE'""");
            grant.next();
            assertThat(grant.getInt(1)).as("BA-A05 grant").isEqualTo(1);
            ResultSet policies = s.executeQuery("""
                    select operation_type, requires_approval from commerce.approval_policy
                    where operation_type in ('STOCK_ADJUSTMENT', 'ALLOCATION_TRANSFER') order by 1""");
            List<String> rows = new ArrayList<>();
            while (policies.next()) {
                rows.add(policies.getString(1) + "=" + policies.getBoolean(2));
            }
            assertThat(rows).containsExactly("ALLOCATION_TRANSFER=false", "STOCK_ADJUSTMENT=true");
            ResultSet count = s.executeQuery("select count(*) from commerce.approval_policy");
            count.next();
            assertThat(count.getInt(1)).isGreaterThanOrEqualTo(policiesBefore);
            ResultSet products = s.executeQuery("select count(*) from commerce.product");
            products.next();
            assertThat(products.getInt(1)).as("no catalog data is created by a migration").isZero();
        }
        FreshDatabase.migrate(database, "latest");
    }

    /**
     * A Task 15A database (catalog and inventory with stock) gains carts, orders, and reservations without losing
     * stock; every existing balance starts with no active reservation, so the reservation ledger check holds.
     */
    @Test
    void aTask15ADatabaseUpgradesInPlace() throws Exception {
        String database = FreshDatabase.create();
        FreshDatabase.migrate(database, TASK_15A_LAST_VERSION);
        try (Connection c = FreshDatabase.asOwner(database); Statement s = c.createStatement()) {
            s.execute("""
                    insert into commerce.customer_account (email, password_hash, full_name, status)
                    values ('upgrade@example.test', 'x', 'Upgrade Customer', 'ACTIVE')""");
        }

        FreshDatabase.migrate(database, "latest");

        try (Connection c = FreshDatabase.asOwner(database); Statement s = c.createStatement()) {
            ResultSet customers = s.executeQuery("select count(*) from commerce.customer_account");
            customers.next();
            assertThat(customers.getInt(1)).isEqualTo(1);
            for (String table : List.of("cart", "cart_item", "customer_address", "customer_order", "order_line",
                    "order_payment", "inventory_reservation", "service_area", "pickup_location")) {
                ResultSet rows = s.executeQuery("select count(*) from commerce." + table);
                rows.next();
                assertThat(rows.getInt(1)).as(table + " starts empty").isZero();
            }
            ResultSet scopes = s.executeQuery("""
                    select pg_get_constraintdef(oid) from pg_constraint where conname = 'request_throttle_scope_check'""");
            scopes.next();
            assertThat(scopes.getString(1)).contains("ORDER_PLACEMENT_SOURCE", "CART_CHANGE_SOURCE",
                    "SIGN_IN_SOURCE");
            ResultSet history = s.executeQuery(
                "select count(*) from commerce.flyway_schema_history where version is not null and success");
            history.next();
            assertThat(history.getInt(1)).isEqualTo(40);
        }
        FreshDatabase.migrate(database, "latest");
    }

    /**
     * A Task 16A database with a placed and a confirmed order gains fulfillment (Task 17A). The confirmed order gets
     * the fulfillment record confirmation would have created, noted in its history as a migration; the placed order
     * gets none; no pickup snapshot is invented for the existing pickup order; the Order Manager gains PAYMENT_RECORD.
     */
    @Test
    void aTask16ADatabaseUpgradesInPlace() throws Exception {
        String database = FreshDatabase.create();
        FreshDatabase.migrate(database, TASK_16A_LAST_VERSION);
        try (Connection c = FreshDatabase.asOwner(database); Statement s = c.createStatement()) {
            s.execute("""
                    insert into commerce.staff_account (id, email, full_name)
                    values ('01900000-0000-7000-8000-000000000001', 'upgrade-staff@example.test', 'Upgrade Staff');
                    insert into commerce.product (id, slug, created_by)
                    values ('01900000-0000-7000-8000-000000000002', 'upgrade-product',
                            '01900000-0000-7000-8000-000000000001');
                    insert into commerce.sku (id, product_id, sku_code, option_signature)
                    values ('01900000-0000-7000-8000-000000000003', '01900000-0000-7000-8000-000000000002',
                            'UPG-1', '');
                    insert into commerce.pickup_location (id, name, address, is_active)
                    values ('01900000-0000-7000-8000-000000000004', '{"km":"ហាង","en":"Shop"}',
                            '{"km":"ភ្នំពេញ","en":"Phnom Penh"}', true);
                    insert into commerce.customer_order (id, order_reference, state, fulfillment_method, locale,
                        contact_name, contact_phone, currency, subtotal_amount, total_amount, pickup_location_id,
                        confirmed_at, confirmed_by)
                    values ('01900000-0000-7000-8000-000000000010', '0000000001', 'CONFIRMED', 'PICKUP', 'en', 'A',
                            '+85512345678', 'USD', 10.00, 10.00, '01900000-0000-7000-8000-000000000004', now(),
                            '01900000-0000-7000-8000-000000000001'),
                           ('01900000-0000-7000-8000-000000000011', '0000000002', 'PLACED', 'PICKUP', 'en', 'B',
                            '+85512345678', 'USD', 10.00, 10.00, '01900000-0000-7000-8000-000000000004', null, null);
                    insert into commerce.order_line (order_id, line_number, product_id, sku_id, sku_code, product_name,
                        option_summary, unit_price_amount, quantity, line_total_amount)
                    values ('01900000-0000-7000-8000-000000000010', 1, '01900000-0000-7000-8000-000000000002',
                            '01900000-0000-7000-8000-000000000003', 'UPG-1', '{"en":"P"}', '[]', 5.00, 2, 10.00),
                           ('01900000-0000-7000-8000-000000000011', 1, '01900000-0000-7000-8000-000000000002',
                            '01900000-0000-7000-8000-000000000003', 'UPG-1', '{"en":"P"}', '[]', 5.00, 2, 10.00);
                    insert into commerce.order_payment (order_id, method_code, state, amount_due, currency)
                    values ('01900000-0000-7000-8000-000000000010', 'PAY_AT_PICKUP', 'AWAITING_PAYMENT', 10.00, 'USD'),
                           ('01900000-0000-7000-8000-000000000011', 'PAY_AT_PICKUP', 'AWAITING_PAYMENT', 10.00, 'USD')""");
        }

        FreshDatabase.migrate(database, "latest");

        try (Connection c = FreshDatabase.asOwner(database); Statement s = c.createStatement()) {
            ResultSet f = s.executeQuery("""
                    select o.order_reference, f.state, f.method, l.quantity, l.prepared_quantity
                    from commerce.customer_order o
                    left join commerce.fulfillment f on f.order_id = o.id
                    left join commerce.fulfillment_line l on l.fulfillment_id = f.id order by 1""");
            List<String> rows = new ArrayList<>();
            while (f.next()) {
                rows.add(f.getString(1) + "=" + f.getString(2) + "/" + f.getString(3) + "/" + f.getObject(4) + "/"
                        + f.getObject(5));
            }
            assertThat(rows).containsExactly("0000000001=AWAITING_PREPARATION/PICKUP/2/0", "0000000002=null/null/null/null");
            ResultSet history = s.executeQuery("""
                    select to_state, actor_type, reason from commerce.order_lifecycle_event
                    where lifecycle = 'FULFILLMENT'""");
            history.next();
            assertThat(history.getString(1)).isEqualTo("AWAITING_PREPARATION");
            assertThat(history.getString(2)).isEqualTo("SYSTEM");
            assertThat(history.getString(3)).contains("migration");
            assertThat(history.next()).isFalse();
            ResultSet snapshots = s.executeQuery("select count(*) from commerce.order_pickup_location");
            snapshots.next();
            assertThat(snapshots.getInt(1)).as("no historical snapshot is invented").isZero();
            ResultSet grant = s.executeQuery("""
                    select count(*) from commerce.role_permission rp join commerce.role r on r.id = rp.role_id
                    where r.code = 'ORDER_MANAGER' and rp.permission_code = 'PAYMENT_RECORD'""");
            grant.next();
            assertThat(grant.getInt(1)).isEqualTo(1);
            ResultSet payments = s.executeQuery("select count(*) from commerce.order_payment where paid_at is null");
            payments.next();
            assertThat(payments.getInt(1)).isEqualTo(2);
        }
        FreshDatabase.migrate(database, "latest");
    }

    /**
     * A Task 17A database with a placed order gains after-sales and support (Task 18A): the new tables start empty, the
     * order is untouched, the Order Manager gains RETURN_DECIDE (owner decision of 2026-12-08), the contact form scope
     * exists, and an uncollected pickup review may now record CANCEL_ORDER.
     */
    @Test
    void aTask17ADatabaseUpgradesInPlace() throws Exception {
        String database = FreshDatabase.create();
        FreshDatabase.migrate(database, TASK_17A_LAST_VERSION);
        try (Connection c = FreshDatabase.asOwner(database); Statement s = c.createStatement()) {
            s.execute("""
                    insert into commerce.customer_order (id, order_reference, state, fulfillment_method, locale,
                        contact_name, contact_phone, currency, subtotal_amount, delivery_charge_amount, total_amount)
                    values ('01900000-0000-7000-8000-000000000020', '0000000003', 'PLACED', 'DELIVERY', 'en', 'C',
                            '+85512345678', 'USD', 10.00, 0.00, 10.00)""");
        }

        FreshDatabase.migrate(database, "latest");

        try (Connection c = FreshDatabase.asOwner(database); Statement s = c.createStatement()) {
            for (String table : List.of("cancellation_request", "return_request", "return_line", "returned_goods_item",
                    "customer_inquiry", "inquiry_note")) {
                ResultSet rows = s.executeQuery("select count(*) from commerce." + table);
                rows.next();
                assertThat(rows.getInt(1)).as(table + " starts empty").isZero();
            }
            ResultSet order = s.executeQuery("select state from commerce.customer_order where order_reference = '0000000003'");
            order.next();
            assertThat(order.getString(1)).isEqualTo("PLACED");
            ResultSet grant = s.executeQuery("""
                    select r.code from commerce.role_permission rp join commerce.role r on r.id = rp.role_id
                    where rp.permission_code = 'RETURN_DECIDE'""");
            List<String> holders = new ArrayList<>();
            while (grant.next()) {
                holders.add(grant.getString(1));
            }
            assertThat(holders).as("granted to the Order Manager only").containsExactly("ORDER_MANAGER");
            ResultSet scopes = s.executeQuery("""
                    select pg_get_constraintdef(oid) from pg_constraint where conname = 'request_throttle_scope_check'""");
            scopes.next();
            assertThat(scopes.getString(1)).contains("INQUIRY_SOURCE", "PICKUP_CODE_STAFF");
            ResultSet review = s.executeQuery("""
                    select pg_get_constraintdef(oid) from pg_constraint where conname = 'pickup_follow_up_decision_check'""");
            review.next();
            assertThat(review.getString(1)).contains("KEEP_WAITING", "CANCEL_ORDER");
        }
        FreshDatabase.migrate(database, "latest");
    }

    /**
     * Task 19A: a Task 18A database with a failed message upgrades in place. The message keeps its state and gains an
     * empty resend history; the reporting views exist and are read-only for the runtime role; the return period exists
     * without a value (owner decision of 2026-12-08); REPORT_SALES and REPORT_EXPORT reach only the approved roles.
     */
    @Test
    void aTask18ADatabaseUpgradesInPlace() throws Exception {
        String database = FreshDatabase.create();
        FreshDatabase.migrate(database, TASK_18A_LAST_VERSION);
        try (Connection c = FreshDatabase.asOwner(database); Statement s = c.createStatement()) {
            s.execute("""
                    insert into commerce.notification (id, dedup_key, recipient_type, event_type, channel, locale,
                        destination, payload, state, attempts, last_error_category)
                    values ('01900000-0000-7000-8000-000000000030', 'ORDER_PLACED:x', 'GUEST', 'ORDER_PLACED', 'EMAIL',
                            'en', 'a@example.test', '{}', 'FAILED', 3, 'TRANSPORT')""");
        }

        FreshDatabase.migrate(database, "latest");

        try (Connection c = FreshDatabase.asOwner(database); Statement s = c.createStatement()) {
            ResultSet message = s.executeQuery("""
                    select state, attempts, attempt_base, resend_count from commerce.notification
                    where dedup_key = 'ORDER_PLACED:x'""");
            message.next();
            assertThat(message.getString(1)).isEqualTo("FAILED");
            assertThat(message.getInt(2)).isEqualTo(3);
            assertThat(message.getInt(3)).isZero();
            assertThat(message.getInt(4)).isZero();
            for (String table : List.of("notification_attempt", "inventory_low_stock_signal", "scheduled_job_status")) {
                ResultSet rows = s.executeQuery("select count(*) from commerce." + table);
                rows.next();
                assertThat(rows.getInt(1)).as(table + " starts empty").isZero();
            }
            ResultSet period = s.executeQuery(
                    "select value is null from commerce.business_setting where setting_key = 'returns.period_days'");
            assertThat(period.next()).isTrue();
            assertThat(period.getBoolean(1)).as("no default return period").isTrue();
            ResultSet views = s.executeQuery("""
                    select count(*), bool_or(has_table_privilege('commerce_app', 'commerce.' || viewname,
                        'INSERT, UPDATE, DELETE')), bool_and(has_table_privilege('commerce_app',
                        'commerce.' || viewname, 'SELECT'))
                    from pg_views where schemaname = 'commerce' and viewname like 'report\\_%'""");
            views.next();
            assertThat(views.getInt(1)).isGreaterThanOrEqualTo(20);
            assertThat(views.getBoolean(2)).as("no write through a reporting view").isFalse();
            assertThat(views.getBoolean(3)).as("all reporting views readable").isTrue();
            ResultSet grants = s.executeQuery("""
                    select rp.permission_code || ':' || r.code from commerce.role_permission rp
                    join commerce.role r on r.id = rp.role_id
                    where rp.permission_code in ('REPORT_SALES', 'REPORT_EXPORT') order by 1""");
            List<String> holders = new ArrayList<>();
            while (grants.next()) {
                holders.add(grants.getString(1));
            }
            assertThat(holders).containsExactly("REPORT_EXPORT:BUSINESS_OWNER", "REPORT_SALES:ACCOUNTANT",
                    "REPORT_SALES:BUSINESS_OWNER");
        }
        FreshDatabase.migrate(database, "latest");
    }

    /**
     * AWS-01: a Task 20A database with existing order exceptions gains the INVENTORY source and the adjustment link
     * (FR-INV-011) without changing them; an INVENTORY exception needs its adjustment, and one per order and
     * adjustment is allowed.
     */
    @Test
    void aTask20ADatabaseUpgradesInPlace() throws Exception {
        String database = FreshDatabase.create();
        FreshDatabase.migrate(database, TASK_20A_LAST_VERSION);
        try (Connection c = FreshDatabase.asOwner(database); Statement s = c.createStatement()) {
            s.execute("""
                    insert into commerce.customer_order (id, order_reference, state, fulfillment_method, locale,
                        contact_name, contact_phone, currency, subtotal_amount, delivery_charge_amount, total_amount)
                    values ('01900000-0000-7000-8000-000000000040', 'ABCD1234XY', 'PLACED', 'DELIVERY', 'en',
                            'Upgrade Buyer', '+85512345678', 'USD', 10.00, 0.00, 10.00)""");
            s.execute("""
                    insert into commerce.order_exception (order_id, source, description)
                    values ('01900000-0000-7000-8000-000000000040', 'DELIVERY', 'Customer not at home')""");
        }

        FreshDatabase.migrate(database, "latest");

        try (Connection c = FreshDatabase.asOwner(database); Statement s = c.createStatement()) {
            ResultSet kept = s.executeQuery(
                    "select source, state, stock_adjustment_id is null from commerce.order_exception");
            kept.next();
            assertThat(kept.getString(1)).isEqualTo("DELIVERY");
            assertThat(kept.getString(2)).isEqualTo("OPEN");
            assertThat(kept.getBoolean(3)).isTrue();
            assertThat(kept.next()).isFalse();
            org.assertj.core.api.Assertions.assertThatThrownBy(() -> s.execute("""
                    insert into commerce.order_exception (order_id, source, description)
                    values ('01900000-0000-7000-8000-000000000040', 'INVENTORY', 'No adjustment')"""))
                .hasMessageContaining("order_exception_inventory_check");
            ResultSet history = s.executeQuery(
                "select count(*) from commerce.flyway_schema_history where version is not null and success");
            history.next();
            assertThat(history.getInt(1)).isEqualTo(40);
        }
        FreshDatabase.migrate(database, "latest");
    }
}
