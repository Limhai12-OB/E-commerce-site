package app.commerce.shared.config;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.ValidateResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * In production the running application does not migrate the schema (docs/05-database/MIGRATION_STRATEGY.md Section
 * 2.1). It validates instead, with its own restricted credentials, and refuses to start if migrations are pending or
 * the applied migrations differ from those in this build.
 */
@Component
@Profile("production & !migrate")
class FlywaySchemaValidator implements InitializingBean {

    private static final Logger log = LoggerFactory.getLogger(FlywaySchemaValidator.class);

    private final DataSource dataSource;

    FlywaySchemaValidator(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void afterPropertiesSet() {
        ValidateResult result = Flyway.configure()
                .dataSource(dataSource)
                .schemas(DatabaseSchema.NAME)
                .defaultSchema(DatabaseSchema.NAME)
                .createSchemas(false)
                .locations(DatabaseSchema.MIGRATION_LOCATION)
                .load()
                .validateWithResult();
        if (!result.validationSuccessful) {
            throw new IllegalStateException(
                    "Database schema does not match this build's migrations: " + result.getAllErrorMessages());
        }
        log.info("Database schema validated against {} migrations", result.validateCount);
    }
}
