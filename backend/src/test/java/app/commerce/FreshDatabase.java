package app.commerce;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * An empty database in the shared test container, prepared exactly like infrastructure/local/postgres/initdb: owned by
 * the migration role, with CONNECT for the runtime role. Used where a test needs a database nobody else writes to.
 */
public final class FreshDatabase extends PostgresIntegrationTest {

    private FreshDatabase() {
    }

    public static String create() throws SQLException {
        String name = "fresh_" + UUID.randomUUID().toString().replace("-", "");
        try (Connection c = DriverManager.getConnection(url("postgres"), POSTGRES.getUsername(), POSTGRES.getPassword());
                Statement s = c.createStatement()) {
            s.execute("CREATE DATABASE " + name + " OWNER " + OWNER_ROLE + " ENCODING 'UTF8' TEMPLATE template0");
            s.execute("REVOKE ALL ON DATABASE " + name + " FROM PUBLIC");
            s.execute("GRANT CONNECT, TEMPORARY ON DATABASE " + name + " TO " + APP_ROLE);
            s.execute("ALTER DATABASE " + name + " SET timezone TO 'UTC'");
            s.execute("ALTER ROLE " + OWNER_ROLE + " IN DATABASE " + name + " SET search_path TO commerce");
            s.execute("ALTER ROLE " + APP_ROLE + " IN DATABASE " + name + " SET search_path TO commerce");
        }
        return name;
    }

    public static String url(String database) {
        return "jdbc:postgresql://%s:%d/%s".formatted(POSTGRES.getHost(),
                POSTGRES.getMappedPort(PostgreSQLContainer.POSTGRESQL_PORT), database);
    }

    /** Migrates as the migration role, up to {@code target} ("latest" for all). */
    public static void migrate(String database, String target) {
        Flyway.configure().dataSource(url(database), OWNER_ROLE, OWNER_PASSWORD).schemas("commerce")
            .defaultSchema("commerce").createSchemas(true).cleanDisabled(true)
            .target(MigrationVersion.fromVersion(target)).load().migrate();
    }

    public static Connection asOwner(String database) throws SQLException {
        return DriverManager.getConnection(url(database), OWNER_ROLE, OWNER_PASSWORD);
    }

    public static String appPassword() {
        return APP_PASSWORD;
    }
}
