package app.commerce.shared.config;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

/**
 * AWS-07.1 and AWS-07.2: {@code app.api-docs.mode=restricted} or {@code app.api-docs.mode=private-tunnel}
 * (APP_API_DOCS_MODE) is the single opt-in that turns the API documentation on outside local development; this
 * listener switches springdoc on for it, so no springdoc variable is ever set by hand on a server. The one-off {@code migrate} and {@code bootstrap} tasks start no web server and get no
 * documentation. Registered in {@code META-INF/spring.factories}; it runs after the configuration files are loaded.
 *
 * <p>Access control is not here: SecurityConfiguration requires the allowlist and the documentation credentials, and
 * ProductionSafetyCheck refuses to start with unsafe settings.
 */
public class RestrictedApiDocumentation implements ApplicationListener<ApplicationEnvironmentPreparedEvent> {

    static final String SOURCE = "restrictedApiDocumentation";
    static final List<String> TASK_PROFILES = List.of("migrate", "bootstrap");
    /** Mode names as the enum binder reads them: case and separators ignored ("private-tunnel", "PRIVATE_TUNNEL"). */
    static final List<String> PUBLISHING_MODES = List.of("restricted", "privatetunnel");

    @Override
    public void onApplicationEvent(ApplicationEnvironmentPreparedEvent event) {
        apply(event.getEnvironment());
    }

    static void apply(ConfigurableEnvironment environment) {
        String mode = environment.getProperty("app.api-docs.mode", "disabled").toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9]", "");
        boolean task = Arrays.stream(environment.getActiveProfiles()).anyMatch(TASK_PROFILES::contains);
        if (!PUBLISHING_MODES.contains(mode) || task) {
            return;
        }
        environment.getPropertySources().addFirst(new MapPropertySource(SOURCE, Map.of(
                "springdoc.api-docs.enabled", "true",
                "springdoc.swagger-ui.enabled", "true")));
    }
}
