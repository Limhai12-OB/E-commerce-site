package app.commerce.shared.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.List;

import app.commerce.PostgresIntegrationTest;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationState;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Baseline migration, schema ownership, and runtime privileges (docs/05-database/DATABASE_DESIGN.md Section 13). The
 * {@link JdbcTemplate} uses the application's own data source, which connects as the restricted runtime role.
 */
class FlywayMigrationIT extends PostgresIntegrationTest {

    @Autowired
    Flyway flyway;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    Environment environment;

    @Test
    void baselineMigrationsAreAppliedAndValid() {
        List<String> applied = Arrays.stream(flyway.info().applied())
            .filter(info -> info.getVersion() != null)
            .map(info -> info.getVersion().getVersion())
            .toList();
        assertThat(applied).containsExactly("202612070900", "202612070910", "202612071000", "202612071010",
            "202612071020", "202612071030", "202612071040", "202612071050", "202612071060", "202612071070",
            "202612081000", "202612081010", "202612081020", "202612081030", "202612081100", "202612081110",
            "202612081115", "202612081120", "202612081130", "202612081140", "202612081200", "202612081210",
            "202612081220", "202612081300", "202612081310", "202612081320", "202612081330", "202612081400", "202612081410", "202612081420",
            "202612081430", "202612081440", "202612081450", "202612081460", "202612081470", "202612081480",
            "202612081490", "202612081495", "202612081500", "202612081510");
        assertThat(Arrays.stream(flyway.info().all()).map(MigrationInfo::getState))
            .allMatch(state -> state == MigrationState.SUCCESS);
        assertThat(flyway.info().pending()).isEmpty();
        assertThat(flyway.validateWithResult().validationSuccessful).isTrue();
    }

    @Test
    void migratingAgainChangesNothing() {
        assertThat(flyway.migrate().migrationsExecuted).isZero();
    }

    @Test
    void migrationRoleOwnsSchemaAndTables() {
        assertThat(jdbc.queryForObject(
            "select pg_get_userbyid(nspowner) from pg_namespace where nspname = 'commerce'", String.class))
            .isEqualTo(OWNER_ROLE);
        assertThat(jdbc.queryForList("select distinct tableowner from pg_tables where schemaname = 'commerce'",
            String.class)).containsExactly(OWNER_ROLE);
        assertThat(jdbc.queryForList("select tablename from pg_tables where schemaname = 'commerce' order by 1",
            String.class)).containsExactly("allocation_transfer", "approval_policy", "approval_request", "audit_record",
                "business_setting", "cancellation_request", "cart", "cart_item", "category", "category_translation",
                "customer_account", "customer_address", "customer_inquiry", "customer_order", "delivery_assignment",
                "delivery_attempt", "delivery_party",
                "flyway_schema_history", "fulfillment", "fulfillment_line", "goods_receipt", "goods_receipt_line",
                "goods_receipt_number", "idempotency_record", "inquiry_note", "inventory_balance", "inventory_location",
                "inventory_low_stock_signal", "inventory_movement", "inventory_reservation", "notification",
                "notification_attempt", "order_address", "order_exception",
                "order_lifecycle_event", "order_line", "order_payment", "order_pickup_location", "permission",
                "pickup_authorization", "pickup_follow_up", "pickup_location", "product", "product_category",
                "product_media", "product_option", "product_option_value", "product_translation", "request_throttle",
                "return_line", "return_request", "returned_goods_item", "role", "role_permission", "sales_hold",
                "scheduled_job_status", "service_area", "sku", "sku_option_value",
                "sku_price_change", "spring_session", "spring_session_attributes", "staff_account",
                "staff_recovery_code", "staff_role_assignment", "stock_adjustment", "stock_count",
                "verification_challenge");
    }

    @Test
    void applicationConnectsAsRestrictedRuntimeRole() {
        assertThat(jdbc.queryForObject("select current_user", String.class)).isEqualTo(APP_ROLE);
        assertThat(jdbc.queryForObject(
            "select rolsuper or rolcreatedb or rolcreaterole or rolbypassrls from pg_roles where rolname = current_user",
            Boolean.class)).isFalse();
        assertThat(jdbc.queryForObject("select has_schema_privilege('commerce', 'CREATE')", Boolean.class)).isFalse();
        assertThat(jdbc.queryForObject("select has_database_privilege(current_database(), 'CREATE')", Boolean.class))
            .isFalse();
    }

    @Test
    void runtimeRoleCannotChangeTheSchema() {
        assertThatThrownBy(() -> jdbc.execute("create table commerce.not_allowed (id int)"))
            .isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("permission denied");
        assertThatThrownBy(() -> jdbc.execute("drop table commerce.spring_session_attributes"))
            .isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("must be owner");
        assertThatThrownBy(() -> jdbc.execute("alter table commerce.spring_session add column x int"))
            .isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("must be owner");
    }

    @Test
    void runtimeRoleCanReadButNotRewriteMigrationHistory() {
        assertThat(jdbc.queryForObject("select count(*) from flyway_schema_history", Integer.class)).isPositive();
        assertThatThrownBy(() -> jdbc.update("delete from flyway_schema_history"))
            .isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("permission denied");
    }

    @Test
    void runtimeRoleHasDataAccessToApplicationTables() {
        assertThat(jdbc.queryForObject("select has_table_privilege('commerce.spring_session', 'SELECT, INSERT, UPDATE, DELETE')",
            Boolean.class)).isTrue();
        assertThat(jdbc.queryForObject("select has_table_privilege('commerce.spring_session', 'TRUNCATE')",
            Boolean.class)).isFalse();
    }

    @Test
    void auditRecordIsAppendOnlyForTheRuntimeRole() {
        assertThat(jdbc.queryForObject("select has_table_privilege('commerce.audit_record', 'SELECT, INSERT')",
            Boolean.class)).isTrue();
        assertThat(jdbc.queryForObject(
            "select has_table_privilege('commerce.audit_record', 'UPDATE') or has_table_privilege('commerce.audit_record', 'DELETE')"
                + " or has_table_privilege('commerce.audit_record', 'TRUNCATE')", Boolean.class)).isFalse();
    }

    @Test
    void inventoryLedgerAndPriceHistoryAreAppendOnlyForTheRuntimeRole() {
        for (String table : List.of("inventory_movement", "sku_price_change")) {
            assertThat(jdbc.queryForObject("select has_table_privilege('commerce." + table + "', 'SELECT, INSERT')",
                Boolean.class)).as(table).isTrue();
            assertThat(jdbc.queryForObject("select has_table_privilege('commerce." + table + "', 'UPDATE')"
                + " or has_table_privilege('commerce." + table + "', 'DELETE')"
                + " or has_table_privilege('commerce." + table + "', 'TRUNCATE')", Boolean.class)).as(table).isFalse();
        }
    }

    /** Task 16A: order snapshots and history are never rewritten; orders and reservations are never deleted. */
    @Test
    void orderSnapshotsAreAppendOnlyAndOrdersAreNeverDeletedByTheRuntimeRole() {
        for (String table : List.of("order_line", "order_address", "order_lifecycle_event")) {
            assertThat(jdbc.queryForObject("select has_table_privilege('commerce." + table + "', 'SELECT, INSERT')",
                Boolean.class)).as(table).isTrue();
            assertThat(jdbc.queryForObject("select has_table_privilege('commerce." + table + "', 'UPDATE')"
                + " or has_table_privilege('commerce." + table + "', 'DELETE')"
                + " or has_table_privilege('commerce." + table + "', 'TRUNCATE')", Boolean.class)).as(table).isFalse();
        }
        for (String table : List.of("customer_order", "order_payment", "inventory_reservation")) {
            assertThat(jdbc.queryForObject("select has_table_privilege('commerce." + table
                + "', 'SELECT, INSERT, UPDATE')", Boolean.class)).as(table).isTrue();
            assertThat(jdbc.queryForObject("select has_table_privilege('commerce." + table + "', 'DELETE')"
                + " or has_table_privilege('commerce." + table + "', 'TRUNCATE')", Boolean.class)).as(table).isFalse();
        }
    }

    @Test
    void permissionCatalogueIsReadOnlyForTheRuntimeRole() {
        assertThat(jdbc.queryForObject("select has_table_privilege('commerce.permission', 'SELECT')", Boolean.class))
            .isTrue();
        assertThatThrownBy(() -> jdbc.update("insert into permission (code, permission_group, description) values ('X', 'PG-X', 'x')"))
            .isInstanceOf(DataAccessException.class).rootCause().hasMessageContaining("permission denied");
    }

    @Test
    void extensionsAndTimeZoneAreConfigured() {
        assertThat(jdbc.queryForList(
            "select extname from pg_extension e join pg_namespace n on n.oid = e.extnamespace "
                + "where n.nspname = 'commerce' order by 1", String.class))
            .containsExactly("citext", "pg_trgm");
        assertThat(jdbc.queryForObject("show timezone", String.class)).isEqualTo("UTC");
        assertThat(jdbc.queryForObject("select current_setting('server_version_num')::int", Integer.class))
            .isGreaterThanOrEqualTo(180000);
    }

    @Test
    void hibernateNeverModifiesTheSchema() {
        assertThat(environment.getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("validate");
        assertThat(environment.getProperty("spring.flyway.baseline-on-migrate", Boolean.class)).isFalse();
        assertThat(environment.getProperty("spring.flyway.clean-disabled", Boolean.class)).isTrue();
    }
}
