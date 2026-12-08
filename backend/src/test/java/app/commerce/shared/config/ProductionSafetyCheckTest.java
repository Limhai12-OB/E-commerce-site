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

    private static final AppProperties.ApiDocs DOCS_DISABLED = new AppProperties.ApiDocs(
            AppProperties.ApiDocsMode.DISABLED, List.of(), null, null, null);
    private static final AppProperties SECURE = properties(true);
    /** Test value only, generated for nothing real. */
    private static final String DOCS_PASSWORD = "test-only-documentation-password-0123456789";

    private static AppProperties.ApiDocs restricted(List<String> cidrs) {
        return new AppProperties.ApiDocs(AppProperties.ApiDocsMode.RESTRICTED, cidrs, "api-docs", DOCS_PASSWORD,
                URI.create("https://api.example.test"));
    }

    private static MockEnvironment documentationOn() {
        return production().withProperty("springdoc.api-docs.enabled", "true")
            .withProperty("springdoc.swagger-ui.enabled", "true");
    }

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
        assertThat(ProductionSafetyCheck.violations(production().withProperty("app.media.storage", "minio"), SECURE))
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
        MockEnvironment without = new MockEnvironment().withProperty("app.media.storage", "s3")
            .withProperty("app.notifications.email.transport", "disabled");
        without.setActiveProfiles("production");
        assertThat(ProductionSafetyCheck.violations(without, SECURE)).singleElement().asString()
            .contains("staff-second-factor");
    }

    /** AWS-01: object storage is required and emulator settings are refused. */
    @Test
    void requiresS3StorageWithoutEmulatorSettings() {
        MockEnvironment none = production().withProperty("app.media.storage", "");
        assertThat(ProductionSafetyCheck.violations(none, SECURE)).singleElement().asString()
            .contains("must be s3");
        assertThat(ProductionSafetyCheck.violations(production().withProperty("app.media.s3.test-credentials", "true"),
                SECURE)).singleElement().asString().contains("test-credentials");
        assertThat(ProductionSafetyCheck.violations(production().withProperty("app.media.s3.endpoint",
                "http://localhost:9090"), SECURE)).singleElement().asString().contains("endpoint");
        assertThat(ProductionSafetyCheck.violations(production().withProperty("app.media.s3.endpoint",
                "https://s3.ap-southeast-1.amazonaws.com"), SECURE)).isEmpty();
    }

    /** AWS-01: the email transport is explicit; SMTP needs credentials, a sender, and TLS. */
    @Test
    void requiresAnExplicitAndEncryptedEmailTransport() {
        assertThat(ProductionSafetyCheck.violations(production().withProperty("app.notifications.email.transport", ""),
                SECURE)).singleElement().asString().contains("smtp or disabled");
        MockEnvironment smtp = production().withProperty("app.notifications.email.transport", "smtp")
            .withProperty("spring.mail.host", "email-smtp.ap-southeast-1.amazonaws.com")
            .withProperty("spring.mail.username", "smtp-user").withProperty("spring.mail.password", "smtp-secret")
            .withProperty("app.notifications.from", "no-reply@shop.example.test")
            .withProperty("spring.mail.properties.mail.smtp.starttls.required", "true");
        assertThat(ProductionSafetyCheck.violations(smtp, SECURE)).isEmpty();
        smtp.setProperty("spring.mail.properties.mail.smtp.starttls.required", "false");
        assertThat(ProductionSafetyCheck.violations(smtp, SECURE)).singleElement().asString().contains("TLS");
        smtp.setProperty("spring.mail.protocol", "smtps");
        assertThat(ProductionSafetyCheck.violations(smtp, SECURE)).isEmpty();
        smtp.setProperty("spring.mail.password", "");
        assertThat(ProductionSafetyCheck.violations(smtp, SECURE)).singleElement().asString()
            .contains("spring.mail.password");
    }

    @Test
    void migrationTaskNeedsNoApplicationSettings() {
        MockEnvironment task = new MockEnvironment();
        task.setActiveProfiles("production", "migrate");
        assertThat(ProductionSafetyCheck.violations(task, properties(true, List.of(), null))).isEmpty();
    }

    /** AWS-07.1 (tests 1, 2, 14): documentation stays off unless restricted mode is configured explicitly. */
    @Test
    void openDocumentationIsRefusedAndRestrictedModeIsTheOnlyWayToPublishIt() {
        assertThat(ProductionSafetyCheck.violations(production(), SECURE)).isEmpty();
        assertThat(ProductionSafetyCheck.violations(documentationOn(), SECURE)).singleElement().asString()
            .contains("API documentation endpoints must be disabled");
        assertThat(ProductionSafetyCheck.violations(documentationOn(),
                properties(restricted(List.of("203.0.113.10/32", "2001:db8:1234::/48"))))).isEmpty();
        // Restricted settings left behind while the mode is disabled change nothing.
        AppProperties.ApiDocs leftBehind = new AppProperties.ApiDocs(AppProperties.ApiDocsMode.DISABLED,
                List.of("0.0.0.0/0"), null, null, null);
        assertThat(ProductionSafetyCheck.violations(production(), properties(leftBehind))).isEmpty();
        assertThat(ProductionSafetyCheck.violations(documentationOn(), properties(leftBehind))).singleElement()
            .asString().contains("API documentation endpoints must be disabled");
    }

    /** AWS-07.1 (test 3): restricted mode needs an allowlist and the dedicated credentials. */
    @Test
    void restrictedModeRequiresAnAllowlistAndDedicatedCredentials() {
        AppProperties.ApiDocs nothing = new AppProperties.ApiDocs(AppProperties.ApiDocsMode.RESTRICTED, List.of(),
                null, null, null);
        assertThat(ProductionSafetyCheck.violations(documentationOn(), properties(nothing)))
            .anySatisfy(v -> assertThat(v).contains("APP_API_DOCS_ALLOWED_CIDRS"))
            .anySatisfy(v -> assertThat(v).contains("APP_API_DOCS_USERNAME"))
            .anySatisfy(v -> assertThat(v).contains("APP_API_DOCS_PASSWORD"))
            .hasSize(3);
        AppProperties.ApiDocs weak = new AppProperties.ApiDocs(AppProperties.ApiDocsMode.RESTRICTED,
                List.of("203.0.113.10/32"), "api:docs", "short", URI.create("http://api.example.test"));
        assertThat(ProductionSafetyCheck.violations(documentationOn(), properties(weak)))
            .anySatisfy(v -> assertThat(v).contains("without ':'"))
            .anySatisfy(v -> assertThat(v).contains("at least 32 characters"))
            .anySatisfy(v -> assertThat(v).contains("APP_API_DOCS_ORIGIN"))
            .hasSize(3);
    }

    /** AWS-07.1 (test 4): unrestricted, too broad, malformed, and (in production) internal networks are refused. */
    @Test
    void restrictedModeRefusesUnrestrictedMalformedAndInternalNetworks() {
        for (String cidr : List.of("0.0.0.0/0", "::/0", "203.0.0.0/8", "2001:db8::/32")) {
            assertThat(ProductionSafetyCheck.violations(documentationOn(), properties(restricted(List.of(cidr)))))
                .as(cidr).singleElement().asString().contains("too broad");
        }
        for (String cidr : List.of("203.0.113.10", "api.example.test/32", "300.1.1.1/32", "203.0.113.10/33",
                "2001:db8::/129", "203.0.113.10/32/1", "203.0.113.10/x", "*")) {
            assertThat(ProductionSafetyCheck.violations(documentationOn(), properties(restricted(List.of(cidr)))))
                .as(cidr).singleElement().asString().contains("app.api-docs.allowed-cidrs entry");
        }
        for (String cidr : List.of("10.1.2.0/24", "172.30.0.10/32", "192.168.1.0/24", "127.0.0.1/32",
                "169.254.169.254/32", "fd00:1:2::/48", "::1/128", "100.64.1.0/24")) {
            assertThat(ProductionSafetyCheck.violations(documentationOn(), properties(restricted(List.of(cidr)))))
                .as(cidr).singleElement().asString().contains("private, loopback or link-local");
        }
        // One bad entry spoils the list.
        assertThat(ProductionSafetyCheck.violations(documentationOn(),
                properties(restricted(List.of("203.0.113.10/32", "0.0.0.0/0"))))).singleElement().asString()
            .contains("0.0.0.0/0");
    }

    /** AWS-07.1 (test 12): restricted documentation does not relax any other production rule. */
    @Test
    void restrictedModeKeepsEveryOtherProductionRule() {
        AppProperties.ApiDocs docs = restricted(List.of("203.0.113.10/32"));
        MockEnvironment local = documentationOn();
        local.setActiveProfiles("production", "local");
        assertThat(ProductionSafetyCheck.violations(local, properties(docs))).singleElement().asString()
            .contains("local");
        assertThat(ProductionSafetyCheck.violations(documentationOn(), properties(false,
                List.of(URI.create("https://shop.example.test")), URI.create("https://shop.example.test"), docs)))
            .singleElement().asString().contains("cookie-secure");
        assertThat(ProductionSafetyCheck.violations(documentationOn().withProperty("app.media.storage", "filesystem"),
                properties(docs))).singleElement().asString().contains("app.media.storage");
        assertThat(ProductionSafetyCheck.violations(documentationOn().withProperty("app.crypto.data-key", "same")
                .withProperty("app.crypto.lookup-key", "same"), properties(docs))).singleElement().asString()
            .contains("different keys");
        assertThat(ProductionSafetyCheck.violations(documentationOn().withProperty("app.security.staff-second-factor",
                ""), properties(docs))).singleElement().asString().contains("staff-second-factor");
    }

    private static MockEnvironment production() {
        MockEnvironment environment = new MockEnvironment()
            .withProperty("app.security.staff-second-factor", "SENSITIVE_PERMISSIONS")
            .withProperty("app.media.storage", "s3").withProperty("app.notifications.email.transport", "disabled");
        environment.setActiveProfiles("production");
        return environment;
    }

    private static AppProperties properties(boolean cookieSecure) {
        return properties(cookieSecure, List.of(URI.create("https://shop.example.test")),
                URI.create("https://shop.example.test"));
    }

    private static AppProperties properties(boolean cookieSecure, List<URI> origins, URI links) {
        return properties(cookieSecure, origins, links, DOCS_DISABLED);
    }

    private static AppProperties properties(AppProperties.ApiDocs docs) {
        return properties(true, List.of(URI.create("https://shop.example.test")), URI.create("https://shop.example.test"),
                docs);
    }

    private static AppProperties properties(boolean cookieSecure, List<URI> origins, URI links,
            AppProperties.ApiDocs docs) {
        return new AppProperties(
            new AppProperties.Security(cookieSecure, origins,
                new AppProperties.Sessions(Duration.ofMinutes(60), Duration.ofHours(24), Duration.ofMinutes(15),
                    Duration.ofHours(8), Duration.ofMinutes(5)),
                AppProperties.StaffSecondFactorPolicy.SENSITIVE_PERMISSIONS),
            new AppProperties.Problem(URI.create("urn:commerce:problem:")),
            new AppProperties.Crypto(null, 1, Map.of(), null),
            new AppProperties.Credentials(15, 256, Duration.ofMinutes(30), Duration.ofHours(24)),
            new AppProperties.Links(links, links), docs);
    }
}
