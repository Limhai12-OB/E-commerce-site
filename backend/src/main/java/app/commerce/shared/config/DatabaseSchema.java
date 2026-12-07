package app.commerce.shared.config;

/** The single application schema (docs/05-database/DATABASE_DESIGN.md Section 4). */
final class DatabaseSchema {

    static final String NAME = "commerce";
    static final String MIGRATION_LOCATION = "classpath:db/migration";

    private DatabaseSchema() {
    }
}
