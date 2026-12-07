package app.commerce.identity.internal;

import java.util.UUID;

import app.commerce.access.StaffSessionRevoker;
import app.commerce.shared.security.AuthenticatedPrincipal;
import app.commerce.shared.security.Realm;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * Server-side session revocation (NFR-SEC-012). Spring Session JDBC indexes each session by the authentication name
 * ({@code staff:<id>} or {@code customer:<id>}); deleting those rows ends the sessions at once, on every instance,
 * because no session state is held in memory. Attributes are deleted by the foreign key's cascade.
 */
@Component
class SessionRegistry implements StaffSessionRevoker {

    private final JdbcClient jdbc;

    SessionRegistry(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public int revokeAll(UUID staffId) {
        return revoke(Realm.STAFF, staffId, null);
    }

    @Override
    public int activeSessions(UUID staffId) {
        return jdbc.sql("""
                select count(*) from spring_session where principal_name = :name
                and expiry_time > (extract(epoch from clock_timestamp()) * 1000)::bigint""")
            .param("name", AuthenticatedPrincipal.indexName(Realm.STAFF, staffId)).query(Integer.class).single();
    }

    /** Ends the sessions of an account, except the one with {@code keepSessionId} if given. */
    int revoke(Realm realm, UUID accountId, String keepSessionId) {
        return jdbc.sql("delete from spring_session where principal_name = :name and session_id is distinct from :keep")
            .param("name", AuthenticatedPrincipal.indexName(realm, accountId)).param("keep", keepSessionId).update();
    }
}
