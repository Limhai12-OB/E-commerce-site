package app.commerce.shared.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * Refuses to start the application in the production profile when a development-only or unsafe setting is active.
 * Missing required values (database URL and credentials) already fail start-up because the production configuration
 * has no defaults for them.
 */
@Component
@Profile("production")
class ProductionSafetyCheck implements InitializingBean {

    static final List<String> DEVELOPMENT_PROFILES = List.of("local", "test");

    private final Environment environment;
    private final AppProperties properties;

    ProductionSafetyCheck(Environment environment, AppProperties properties) {
        this.environment = environment;
        this.properties = properties;
    }

    @Override
    public void afterPropertiesSet() {
        List<String> violations = violations(environment, properties);
        if (!violations.isEmpty()) {
            throw new IllegalStateException("Unsafe production configuration: " + String.join("; ", violations));
        }
    }

    static List<String> violations(Environment environment, AppProperties properties) {
        List<String> violations = new ArrayList<>();
        List<String> active = Arrays.asList(environment.getActiveProfiles());
        for (String profile : DEVELOPMENT_PROFILES) {
            if (active.contains(profile)) {
                violations.add("profile '" + profile + "' must not be active together with 'production'");
            }
        }
        if (!properties.security().cookieSecure()) {
            violations.add("app.security.cookie-secure must be true");
        }
        if (environment.getProperty("springdoc.api-docs.enabled", Boolean.class, false)
                || environment.getProperty("springdoc.swagger-ui.enabled", Boolean.class, false)) {
            violations.add("API documentation endpoints must be disabled");
        }
        if (environment.getProperty("spring.flyway.enabled", Boolean.class, false) && !active.contains("migrate")) {
            violations.add("schema migration runs only in the separate 'migrate' task, not in the running application");
        }
        return violations;
    }
}
