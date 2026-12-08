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

    static final List<String> DEVELOPMENT_PROFILES = List.of("local", "test", "dev-notifications");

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
        String storage = environment.getProperty("app.media.storage", "").trim();
        if ("filesystem".equalsIgnoreCase(storage)) {
            violations.add("app.media.storage=filesystem is a development adapter; production needs object storage");
        } else if ("s3".equals(storage)) {
            // AWS-01: the emulator conveniences never reach production.
            if (environment.getProperty("app.media.s3.test-credentials", Boolean.class, false)) {
                violations.add("app.media.s3.test-credentials is for a local emulator; production uses the AWS"
                        + " default credentials chain (EC2 instance profile)");
            }
            String endpoint = environment.getProperty("app.media.s3.endpoint", "").trim();
            if (!endpoint.isEmpty() && !endpoint.startsWith("https://")) {
                violations.add("app.media.s3.endpoint must be empty (AWS) or an https address");
            }
        } else if (!storage.isEmpty()) {
            violations.add("app.media.storage='" + storage + "' is not a known adapter (use s3)");
        } else if (!active.contains("migrate")) {
            // AWS-01: no silent "no storage" in production; product images need the S3 adapter.
            violations.add("app.media.storage must be s3 in production (APP_STORAGE_MODE=s3)");
        }
        // Task 20A (G-09): the two keys protect different things; one key for both removes that separation.
        String dataKey = environment.getProperty("app.crypto.data-key", "");
        if (!dataKey.isBlank() && dataKey.equals(environment.getProperty("app.crypto.lookup-key", ""))) {
            violations.add("app.crypto.data-key and app.crypto.lookup-key must be different keys");
        }
        // Task 20A (G-06): the running application uses the runtime role, never the schema owner.
        // The running service rarely sets spring.flyway.user, so the deployment's migration-user variable counts too.
        String migrationUser = environment.getProperty("spring.flyway.user", "");
        if (migrationUser.isBlank()) {
            migrationUser = environment.getProperty("APP_DB_MIGRATION_USER", "");
        }
        if (!active.contains("migrate") && !migrationUser.isBlank()
                && migrationUser.equals(environment.getProperty("spring.datasource.username", ""))) {
            violations.add("spring.datasource.username must be the runtime role, not the migration role");
        }
        if (!properties.security().cookieSecure()) {
            violations.add("app.security.cookie-secure must be true");
        }
        // AWS-07.1: documentation is published only in the explicitly configured restricted mode (network allowlist and
        // dedicated credentials); never openly, as the local profile does.
        boolean documentation = environment.getProperty("springdoc.api-docs.enabled", Boolean.class, false)
                || environment.getProperty("springdoc.swagger-ui.enabled", Boolean.class, false);
        if (documentation && !properties.apiDocs().restricted()) {
            violations.add("API documentation endpoints must be disabled (or published only with"
                    + " APP_API_DOCS_MODE=restricted)");
        }
        ApiDocsAccess.problems(properties.apiDocs(), true).forEach(violations::add);
        if (environment.getProperty("spring.flyway.enabled", Boolean.class, false) && !active.contains("migrate")) {
            violations.add("schema migration runs only in the separate 'migrate' task, not in the running application");
        }
        if (!active.contains("migrate")) {
            if (properties.security().allowedOrigins().isEmpty()) {
                violations.add("app.security.allowed-origins must list the storefront and dashboard origins");
            }
            properties.security().allowedOrigins().stream().filter(origin -> !"https".equals(origin.getScheme()))
                .forEach(origin -> violations.add("allowed origin " + origin + " must use https"));            for (var link : java.util.Arrays.asList(properties.links().storeBaseUrl(), properties.links().adminBaseUrl())) {
                if (link == null || !"https".equals(link.getScheme())) {
                    violations.add("app.links.store-base-url and app.links.admin-base-url must be https addresses");
                    break;
                }
            }
            mailViolations(environment, violations);
            // NFR-SEC-008 is proposed, not approved: production must state the policy explicitly rather than inherit
            // a default nobody decided on.
            String policy = environment.getProperty("app.security.staff-second-factor");
            if (policy == null || policy.isBlank()) {
                violations.add("app.security.staff-second-factor (APP_STAFF_SECOND_FACTOR) must be set explicitly");
            }
        }
        return violations;
    }

    /**
     * AWS-01: the email transport is stated explicitly ({@code smtp} or {@code disabled}); SMTP needs a host, SMTP
     * credentials, a sender, and TLS (STARTTLS required, or implicit TLS with protocol {@code smtps}).
     */
    private static void mailViolations(Environment environment, List<String> violations) {
        String transport = environment.getProperty("app.notifications.email.transport", "").trim();
        if ("disabled".equals(transport)) {
            return;
        }
        if (!"smtp".equals(transport)) {
            violations.add("app.notifications.email.transport (APP_MAIL_TRANSPORT) must be smtp or disabled");
            return;
        }
        for (String required : List.of("spring.mail.host", "spring.mail.username", "spring.mail.password",
                "app.notifications.from")) {
            if (environment.getProperty(required, "").isBlank()) {
                violations.add(required + " is required for the SMTP transport");
            }
        }
        boolean implicitTls = "smtps".equals(environment.getProperty("spring.mail.protocol", "smtp"));
        boolean startTls = environment.getProperty("spring.mail.properties.mail.smtp.starttls.required", Boolean.class,
                false);
        if (!implicitTls && !startTls) {
            violations.add("SMTP must use TLS: STARTTLS required (port 587) or protocol smtps (port 465)");
        }
    }
}
