package app.commerce;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.modulith.Modulithic;

/**
 * Commerce platform backend: a modular monolith. Each direct sub-package of {@code app.commerce} is an application
 * module (docs/04-system-architecture/MODULE_DESIGN.md). The root package name is neutral because the business name
 * is pending (UBD-37).
 */
@SpringBootApplication
@ConfigurationPropertiesScan
@Modulithic(systemName = "Commerce Platform", sharedModules = "shared")
public class CommerceApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(CommerceApplication.class, args);
        if (context.getEnvironment().matchesProfiles("bootstrap | migrate")) {
            // One-off tasks end when their work is done, even if a library started a background thread (for example
            // the session cleanup scheduler); a failure has already ended the run with a non-zero status.
            System.exit(SpringApplication.exit(context));
        }
    }
}
