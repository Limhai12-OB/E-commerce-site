package app.commerce;

import static org.assertj.core.api.Assertions.assertThat;

import javax.sql.DataSource;

import app.commerce.shared.config.AppProperties;

import com.zaxxer.hikari.HikariDataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.web.SecurityFilterChain;

/** The full application context starts against PostgreSQL with the test profile. */
class CommerceApplicationIT extends PostgresIntegrationTest {

    @Autowired
    ApplicationContext context;

    @Test
    void contextStartsWithSecureDefaults() {
        assertThat(context.getEnvironment().getActiveProfiles()).containsExactly("test");
        assertThat(context.getBean(AppProperties.class).security().cookieSecure()).isTrue();
        // The administrative, storefront, and default chains, plus the test-only fixture chain.
        assertThat(context.getBeansOfType(SecurityFilterChain.class))
            .containsOnlyKeys("adminSecurity", "storeSecurity", "applicationSecurity", "testFixtureSecurity");
    }

    @Test
    void applicationDataSourceUsesRuntimeRole() {
        HikariDataSource dataSource = (HikariDataSource) context.getBean(DataSource.class);
        assertThat(dataSource.getUsername()).isEqualTo(APP_ROLE);
        assertThat(dataSource.getPoolName()).isEqualTo("commerce-app");
    }
}
