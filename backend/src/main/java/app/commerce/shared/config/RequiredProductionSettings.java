package app.commerce.shared.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.env.ConfigurableEnvironment;

/**
 * Stops a production start before any bean is created when a required setting is missing, with a message that names
 * the missing variables (otherwise the first symptom is an obscure data source error). Registered in
 * {@code META-INF/spring.factories}.
 */
public class RequiredProductionSettings implements ApplicationListener<ApplicationEnvironmentPreparedEvent> {

    static final List<String> REQUIRED_ALWAYS = List.of("APP_DB_URL", "APP_DB_USER", "APP_DB_PASSWORD");
    /** Needed by the running application, not by the migration task. */
    static final List<String> REQUIRED_FOR_APPLICATION = List.of("APP_DATA_KEY", "APP_LOOKUP_KEY",
            "APP_ALLOWED_ORIGINS", "APP_STORE_BASE_URL", "APP_ADMIN_BASE_URL", "APP_STAFF_SECOND_FACTOR");
    static final List<String> REQUIRED_FOR_MIGRATION = List.of("APP_DB_MIGRATION_USER", "APP_DB_MIGRATION_PASSWORD");

    @Override
    public void onApplicationEvent(ApplicationEnvironmentPreparedEvent event) {
        List<String> missing = missing(event.getEnvironment());
        if (!missing.isEmpty()) {
            throw new IllegalStateException("Missing required production settings: " + String.join(", ", missing));
        }
    }

    static List<String> missing(ConfigurableEnvironment environment) {
        List<String> profiles = Arrays.asList(environment.getActiveProfiles());
        if (!profiles.contains("production")) {
            return List.of();
        }
        List<String> names = profiles.contains("migrate")
                ? concat(REQUIRED_ALWAYS, REQUIRED_FOR_MIGRATION)
                : concat(REQUIRED_ALWAYS, REQUIRED_FOR_APPLICATION);
        return names.stream().filter(name -> {
            String value = environment.getProperty(name);
            return value == null || value.isBlank();
        }).toList();
    }

    private static List<String> concat(List<String> first, List<String> second) {
        return java.util.stream.Stream.concat(first.stream(), second.stream()).toList();
    }
}
