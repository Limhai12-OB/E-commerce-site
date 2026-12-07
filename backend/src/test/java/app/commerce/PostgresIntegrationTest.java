package app.commerce;

import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

import app.commerce.shared.web.ProblemTestFixtures;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

/**
 * Base class for integration tests (*IT). One PostgreSQL 18 container is started per test run and shared by all
 * integration test classes; Spring caches one application context for them. The container runs the same role
 * initialization script as local development, so tests exercise the real migration and runtime privileges. Passwords
 * are random per run. Container reuse is not enabled here; CI never reuses containers.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({ProblemTestFixtures.class, TestClock.Configuration.class, TestAccounts.class})
public abstract class PostgresIntegrationTest {

    /** Same image as docker-compose.yml. */
    public static final String POSTGRES_IMAGE = "postgres:18.7-alpine3.24";

    protected static final String DATABASE = "commerce";
    protected static final String OWNER_ROLE = "commerce_owner";
    protected static final String APP_ROLE = "commerce_app";
    protected static final String OWNER_PASSWORD = "owner-" + UUID.randomUUID();
    protected static final String APP_PASSWORD = "app-" + UUID.randomUUID();

    protected static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer(POSTGRES_IMAGE)
            .withEnv("COMMERCE_DB", DATABASE)
            .withEnv("COMMERCE_OWNER_PASSWORD", OWNER_PASSWORD)
            .withEnv("COMMERCE_APP_PASSWORD", APP_PASSWORD)
            .withCopyFileToContainer(
                    MountableFile.forHostPath(
                            Path.of("..", "infrastructure", "local", "postgres", "initdb", "10-commerce-roles.sh"), 0755),
                    "/docker-entrypoint-initdb.d/10-commerce-roles.sh");

    static {
        POSTGRES.start();
    }

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        String url = "jdbc:postgresql://%s:%d/%s".formatted(
                POSTGRES.getHost(), POSTGRES.getMappedPort(PostgreSQLContainer.POSTGRESQL_PORT), DATABASE);
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> APP_ROLE);
        registry.add("spring.datasource.password", () -> APP_PASSWORD);
        registry.add("spring.flyway.url", () -> url);
        registry.add("spring.flyway.user", () -> OWNER_ROLE);
        registry.add("spring.flyway.password", () -> OWNER_PASSWORD);
        // Random keys per run; nothing is stored in the repository.
        registry.add("app.crypto.data-key", () -> KEYS.dataKey());
        registry.add("app.crypto.lookup-key", () -> KEYS.lookupKey());
        registry.add("app.security.allowed-origins", () -> STOREFRONT_ORIGIN + "," + ADMIN_ORIGIN);
        registry.add("app.links.store-base-url", () -> STOREFRONT_ORIGIN);
        registry.add("app.links.admin-base-url", () -> ADMIN_ORIGIN + "/admin");
        // Tests run background jobs explicitly instead of on a timer.
        registry.add("app.scheduling.enabled", () -> "false");
    }

    public static final String STOREFRONT_ORIGIN = "https://shop.example.test";
    public static final String ADMIN_ORIGIN = "https://admin.example.test";

    record Keys(String dataKey, String lookupKey) {
    }

    private static final Keys KEYS = newKeys();

    private static Keys newKeys() {
        SecureRandom random = new SecureRandom();
        byte[] data = new byte[32];
        byte[] lookup = new byte[32];
        random.nextBytes(data);
        random.nextBytes(lookup);
        return new Keys(Base64.getEncoder().encodeToString(data), Base64.getEncoder().encodeToString(lookup));
    }
}
