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
            assertThat(versions).hasSize(10).startsWith("202612070900", TASK_13_LAST_VERSION);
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
}
