package app.commerce.access.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Base64;

import app.commerce.CommerceApplication;
import app.commerce.FreshDatabase;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * The first-account command line (Task 14 brief Section 10.4): run as a separate process profile against an empty
 * database, with the password on standard input; refused once any staff account exists, and never reachable over
 * HTTP (the bootstrap profile starts no web server).
 */
class BootstrapCommandIT {

    static final String PASSWORD = "quiet river lantern 2026";
    private final InputStream originalIn = System.in;

    @AfterEach
    void restore() {
        System.setIn(originalIn);
    }

    static void run(String database, String password, String... args) {
        System.setIn(new ByteArrayInputStream((password + "\n").getBytes(StandardCharsets.UTF_8)));
        String key = Base64.getEncoder().encodeToString(new byte[32]);
        // Command-line arguments, like an operator's, so that they take precedence over the profile files.
        String[] all = java.util.stream.Stream.concat(java.util.Arrays.stream(args), java.util.stream.Stream.of(
                "--spring.datasource.url=" + FreshDatabase.url(database),
                "--spring.datasource.username=commerce_app",
                "--spring.datasource.password=" + FreshDatabase.appPassword(),
                "--spring.flyway.enabled=false",
                "--app.crypto.data-key=" + key, "--app.crypto.lookup-key=" + key,
                "--app.scheduling.enabled=false")).toArray(String[]::new);
        try (ConfigurableApplicationContext context = new SpringApplicationBuilder(CommerceApplication.class)
            .web(WebApplicationType.NONE)
            .profiles("test", "bootstrap")
            .run(all)) {
            assertThat(context.isActive()).isTrue();
        }
    }

    static String query(String database, String sql) throws Exception {
        try (Connection c = FreshDatabase.asOwner(database); Statement s = c.createStatement()) {
            ResultSet rs = s.executeQuery(sql);
            rs.next();
            return rs.getString(1);
        }
    }

    @Test
    void createsTheOwnerThenTheAdministratorAndThenRefuses() throws Exception {
        String database = FreshDatabase.create();
        FreshDatabase.migrate(database, "latest");

        assertThatThrownBy(() -> run(database, PASSWORD, "--step=administrator", "--email=admin@example.test",
            "--name=First Admin")).hasStackTraceContaining("can be created only");
        assertThatThrownBy(() -> run(database, "short", "--step=owner", "--email=owner@example.test",
            "--name=First Owner")).hasStackTraceContaining("The password is refused");

        run(database, PASSWORD, "--step=owner", "--email=Owner@Example.test", "--name=First Owner");
        assertThat(query(database, "select email || ' ' || status || ' ' || (password_hash like '{argon2}%')"
            + " from commerce.staff_account")).isEqualTo("owner@example.test ACTIVE true");
        assertThat(query(database, "select string_agg(r.code, ',') from commerce.staff_role_assignment a"
            + " join commerce.role r on r.id = a.role_id")).isEqualTo("BUSINESS_OWNER");
        assertThat(query(database, "select count(*) from commerce.audit_record where action like 'STAFF_BOOTSTRAP%'"))
            .isEqualTo("1");
        assertThat(query(database, "select count(*) from commerce.audit_record where new_values::text like '%"
            + PASSWORD + "%'")).isEqualTo("0");

        assertThatThrownBy(() -> run(database, PASSWORD, "--step=owner", "--email=second@example.test",
            "--name=Second Owner")).hasStackTraceContaining("can be created only");

        run(database, "copper meadow sunrise 77", "--step=administrator", "--email=admin@example.test",
            "--name=First Admin");
        assertThat(query(database, "select count(*) from commerce.staff_account")).isEqualTo("2");
        assertThatThrownBy(() -> run(database, "velvet harbor compass 31", "--step=administrator",
            "--email=admin2@example.test", "--name=Second Admin")).hasStackTraceContaining("can be created only");
        assertThat(query(database, "select count(*) from commerce.staff_account")).isEqualTo("2");
    }
}
