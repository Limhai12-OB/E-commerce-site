package app.commerce.shared.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.URI;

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

    private static MockEnvironment production() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("production");
        return environment;
    }

    private static AppProperties properties(boolean cookieSecure) {
        return new AppProperties(new AppProperties.Security(cookieSecure),
            new AppProperties.Problem(URI.create("urn:commerce:problem:")));
    }
}
