package app.commerce.shared.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * The one-off migration task (profile {@code migrate}): Flyway runs during start-up with the schema owner's
 * credentials, then the process exits. A failed migration fails start-up, so the process exits with a non-zero code
 * and the deployment stops before new application versions start.
 */
@Component
@Profile("migrate")
class MigrationTaskRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(MigrationTaskRunner.class);

    private final ConfigurableApplicationContext context;

    MigrationTaskRunner(ConfigurableApplicationContext context) {
        this.context = context;
    }

    @Override
    public void run(ApplicationArguments args) {
        log.info("Schema migration finished; exiting migration task");
        System.exit(SpringApplication.exit(context, () -> 0));
    }
}
