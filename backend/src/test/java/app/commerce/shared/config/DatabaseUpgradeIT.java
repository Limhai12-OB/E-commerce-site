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
            assertThat(versions).hasSize(20).startsWith("202612070900", TASK_13_LAST_VERSION);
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
            assertThat(history.getInt(1)).isEqualTo(20);
        }
        FreshDatabase.migrate(database, "latest");
    }
}
