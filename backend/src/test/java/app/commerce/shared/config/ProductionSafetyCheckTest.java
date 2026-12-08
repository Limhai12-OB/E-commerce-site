package app.commerce.shared.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

class ProductionSafetyCheckTest {

    private static final AppProperties SECURE = properties(true);

    @Test
    void acceptsSafeProductionConfiguration() {
        assertThat(ProductionSafetyCheck.violations(production(), SECURE)).isEmpty();
    }

    @Test
    void refusesDevelopmentProfilesAlongsideProduction() {
        MockEnvironment environment = production();
        environment.setActiveProfiles("production", "local");
        assertThat(ProductionSafetyCheck.violations(environment, SECURE)).singleElement().asString().contains("local");
    }

    @Test
    void refusesInsecureCookies() {
        assertThat(ProductionSafetyCheck.violations(production(), properties(false)))
            .singleElement().asString().contains("cookie-secure");
    }

    @Test
    void refusesPublishedApiDocumentation() {
        MockEnvironment environment = production().withProperty("springdoc.swagger-ui.enabled", "true");
        assertThat(ProductionSafetyCheck.violations(environment, SECURE)).singleElement().asString()
            .contains("documentation");
    }

    @Test
    void refusesTheDevelopmentMediaStorage() {
        MockEnvironment environment = production().withProperty("app.media.storage", "filesystem");
        assertThat(ProductionSafetyCheck.violations(environment, SECURE)).singleElement().asString()
            .contains("app.media.storage");
    }

    /** Task 20A (G-02, G-06, G-09). */
    @Test
    void refusesUnknownStorageSharedKeysAndTheMigrationRoleAtRuntime() {
        assertThat(ProductionSafetyCheck.violations(production().withProperty("app.media.storage", "s3"), SECURE))
            .singleElement().asString().contains("not a known adapter");
        assertThat(ProductionSafetyCheck.violations(production().withProperty("app.crypto.data-key", "same")
                .withProperty("app.crypto.lookup-key", "same"), SECURE)).singleElement().asString()
            .contains("different keys");
        assertThat(ProductionSafetyCheck.violations(production().withProperty("spring.flyway.user", "owner")
                .withProperty("spring.datasource.username", "owner"), SECURE)).singleElement().asString()
            .contains("runtime role");
        assertThat(ProductionSafetyCheck.violations(production().withProperty("APP_DB_MIGRATION_USER", "owner")
                .withProperty("spring.datasource.username", "owner"), SECURE)).singleElement().asString()
            .contains("runtime role");
        MockEnvironment task = production().withProperty("spring.flyway.user", "owner")
            .withProperty("spring.datasource.username", "owner");
        task.setActiveProfiles("production", "migrate");
        assertThat(ProductionSafetyCheck.violations(task, SECURE)).isEmpty();
    }

    @Test
    void migrationRunsOnlyInTheMigrationTask() {
        MockEnvironment running = production().withProperty("spring.flyway.enabled", "true");
        assertThat(ProductionSafetyCheck.violations(running, SECURE)).singleElement().asString().contains("migrate");

        MockEnvironment task = production().withProperty("spring.flyway.enabled", "true");
        task.setActiveProfiles("production", "migrate");
        assertThat(ProductionSafetyCheck.violations(task, SECURE)).isEmpty();
    }

    @Test
    void failsStartUpWhenAnyViolationExists() {
        ProductionSafetyCheck check = new ProductionSafetyCheck(production(), properties(false));
        assertThatThrownBy(check::afterPropertiesSet).isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("Unsafe production configuration");
    }

    @Test
    void refusesTheDevelopmentMailProfile() {
        MockEnvironment environment = production();
        environment.setActiveProfiles("production", "dev-notifications");
        assertThat(ProductionSafetyCheck.violations(environment, SECURE)).singleElement().asString()
            .contains("dev-notifications");
    }

    @Test
    void requiresHttpsOriginsAndLinks() {
        AppProperties plain = properties(true, List.of(URI.create("http://shop.example.test")),
                URI.create("http://shop.example.test"));
        assertThat(ProductionSafetyCheck.violations(production(), plain))
            .anySatisfy(v -> assertThat(v).contains("must use https"))
            .anySatisfy(v -> assertThat(v).contains("app.links"));
        AppProperties none = properties(true, List.of(), URI.create("https://shop.example.test"));
        assertThat(ProductionSafetyCheck.violations(production(), none)).singleElement().asString()
            .contains("allowed-origins");
    }

    @Test
    void requiresAnExplicitStaffSecondFactorPolicy() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("production");
        assertThat(ProductionSafetyCheck.violations(environment, SECURE)).singleElement().asString()
            .contains("staff-second-factor");
    }

    @Test
    void migrationTaskNeedsNoApplicationSettings() {
        MockEnvironment task = new MockEnvironment();
        task.setActiveProfiles("production", "migrate");
        assertThat(ProductionSafetyCheck.violations(task, properties(true, List.of(), null))).isEmpty();
    }

    private static MockEnvironment production() {
        MockEnvironment environment = new MockEnvironment()
            .withProperty("app.security.staff-second-factor", "SENSITIVE_PERMISSIONS");
        environment.setActiveProfiles("production");
        return environment;
    }

    private static AppProperties properties(boolean cookieSecure) {
        return properties(cookieSecure, List.of(URI.create("https://shop.example.test")),
                URI.create("https://shop.example.test"));
    }

    private static AppProperties properties(boolean cookieSecure, List<URI> origins, URI links) {
        return new AppProperties(
            new AppProperties.Security(cookieSecure, origins,
                new AppProperties.Sessions(Duration.ofMinutes(60), Duration.ofHours(24), Duration.ofMinutes(15),
                    Duration.ofHours(8), Duration.ofMinutes(5)),
                AppProperties.StaffSecondFactorPolicy.SENSITIVE_PERMISSIONS),
            new AppProperties.Problem(URI.create("urn:commerce:problem:")),
            new AppProperties.Crypto(null, 1, Map.of(), null),
            new AppProperties.Credentials(15, 256, Duration.ofMinutes(30), Duration.ofHours(24)),
            new AppProperties.Links(links, links));
    }
}
