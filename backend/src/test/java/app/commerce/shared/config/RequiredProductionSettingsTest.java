package app.commerce.shared.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

class RequiredProductionSettingsTest {

    @Test
    void namesEveryMissingDatabaseSettingInProduction() {
        MockEnvironment environment = new MockEnvironment().withProperty("APP_DB_URL", "jdbc:postgresql://db/commerce");
        environment.setActiveProfiles("production");
        assertThat(RequiredProductionSettings.missing(environment)).containsExactly("APP_DB_USER", "APP_DB_PASSWORD");
    }

    @Test
    void migrationTaskAlsoNeedsMigrationCredentials() {
        MockEnvironment environment = new MockEnvironment()
            .withProperty("APP_DB_URL", "u").withProperty("APP_DB_USER", "a").withProperty("APP_DB_PASSWORD", "p");
        environment.setActiveProfiles("production", "migrate");
        assertThat(RequiredProductionSettings.missing(environment))
            .containsExactly("APP_DB_MIGRATION_USER", "APP_DB_MIGRATION_PASSWORD");
    }

    @Test
    void blankValuesCountAsMissing() {
        MockEnvironment environment = new MockEnvironment()
            .withProperty("APP_DB_URL", " ").withProperty("APP_DB_USER", "a").withProperty("APP_DB_PASSWORD", "p");
        environment.setActiveProfiles("production");
        assertThat(RequiredProductionSettings.missing(environment)).containsExactly("APP_DB_URL");
    }

    @Test
    void otherProfilesAreNotChecked() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("local");
        assertThat(RequiredProductionSettings.missing(environment)).isEmpty();
    }
}
