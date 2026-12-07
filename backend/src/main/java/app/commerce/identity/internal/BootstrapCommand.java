package app.commerce.identity.internal;

import java.io.BufferedReader;
import java.io.Console;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import app.commerce.access.StaffBootstrap;
import app.commerce.shared.ProblemException;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Operator command creating the initial access holders (Task 14 brief Section 10, First Owner Bootstrap). Runs only
 * with the {@code bootstrap} profile, which starts no web server; there is no HTTP route to it. Usage:
 *
 * <pre>
 * java -jar commerce-backend.jar --spring.profiles.active=production,bootstrap \
 *     --step=owner --email=owner@example.test --name="Full Name"
 * </pre>
 *
 * The password is never an argument (it would stay in shell history and process lists): it is read twice from the
 * terminal without echo, or once from standard input when no terminal is attached (for example piped from a password
 * manager). It must meet the password rules. Each step succeeds only once (see {@link StaffBootstrap}); concurrent runs
 * are serialized by an advisory lock and the second is refused.
 */
@Component
@Profile("bootstrap")
class BootstrapCommand implements ApplicationRunner {

    private final StaffBootstrap bootstrap;
    private final PasswordPolicy policy;
    private final PasswordEncoder encoder;

    BootstrapCommand(StaffBootstrap bootstrap, PasswordPolicy policy, PasswordEncoder encoder) {
        this.bootstrap = bootstrap;
        this.policy = policy;
        this.encoder = encoder;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        StaffBootstrap.Step step = StaffBootstrap.Step.valueOf(single(args, "step").toUpperCase(Locale.ROOT));
        String email = app.commerce.shared.text.Texts.email(single(args, "email"));
        String name = app.commerce.shared.text.Texts.cleanOrNull(single(args, "name"));
        if (email == null || !email.matches("[^@\\s]+@[^@\\s]+") || name == null) {
            throw new IllegalArgumentException("--email and --name are required");
        }
        String password = PasswordPolicy.normalize(readPassword());
        String violation = policy.violation(password, email, name);
        if (violation != null) {
            throw new IllegalArgumentException("The password is refused: " + violation + " (minimum "
                    + policy.minLength() + " characters; no common or predictable passwords; not containing the"
                    + " email address or name)");
        }
        try {
            UUID id = bootstrap.bootstrap(step, email, name, encoder.encode(password));
            System.out.println("Created " + step.roleCode() + " staff account " + id + " for " + email + ".");
            if (step == StaffBootstrap.Step.OWNER) {
                System.out.println("Next: create the first Administrator with --step=administrator.");
            }
        } catch (ProblemException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    private static String single(ApplicationArguments args, String name) {
        List<String> values = args.getOptionValues(name);
        if (values == null || values.size() != 1 || values.getFirst().isBlank()) {
            throw new IllegalArgumentException("--" + name + " is required exactly once");
        }
        return values.getFirst();
    }

    private static String readPassword() throws IOException {
        Console console = System.console();
        if (console != null) {
            char[] first = console.readPassword("Password: ");
            char[] second = console.readPassword("Repeat password: ");
            try {
                if (first == null || second == null || !Arrays.equals(first, second)) {
                    throw new IllegalArgumentException("The passwords do not match");
                }
                return new String(first);
            } finally {
                if (first != null) {
                    Arrays.fill(first, '\0');
                }
                if (second != null) {
                    Arrays.fill(second, '\0');
                }
            }
        }
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        String line = reader.readLine();
        if (line == null || line.isEmpty()) {
            throw new IllegalArgumentException("No password on standard input");
        }
        return line;
    }
}
