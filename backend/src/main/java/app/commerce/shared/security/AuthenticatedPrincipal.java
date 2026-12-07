package app.commerce.shared.security;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * The signed-in person, as stored in the server-side session. Only identifiers and times are stored; names,
 * permissions, and account state are read from the database on every request ({@link PrincipalRefresher}), so a
 * change of roles or a deactivation applies from the next request (NFR-SEC-012).
 */
public sealed interface AuthenticatedPrincipal extends Serializable permits CustomerPrincipal, StaffPrincipal {

    UUID id();

    Realm realm();

    AuthStage stage();

    /** When the password was verified for this session. */
    Instant authenticatedAt();

    /** The absolute end of the session, whatever the activity (TGT-15, TGT-16, proposed). */
    Instant absoluteExpiresAt();

    /**
     * The name under which Spring Session indexes the session ({@code spring_session.principal_name}), used to end all
     * sessions of an account. The realm prefix keeps customer and staff identifiers apart.
     */
    default String sessionIndexName() {
        return indexName(realm(), id());
    }

    static String indexName(Realm realm, UUID id) {
        return realm.name().toLowerCase(java.util.Locale.ROOT) + ":" + id;
    }
}
