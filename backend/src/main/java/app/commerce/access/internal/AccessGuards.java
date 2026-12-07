package app.commerce.access.internal;

import java.util.List;
import java.util.Map;
import java.util.Set;

import app.commerce.access.AccessCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.security.Permission;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * Safeguards against losing administrative access (Task 14 brief Section 12): a change that would leave no active
 * staff member able to approve access ({@code ACCESS_APPROVE}) or to administer staff ({@code STAFF_MANAGE}) is
 * refused. Without them no further access could ever be granted, and there is deliberately no emergency bypass. Changes
 * that can reduce access take a transaction-level advisory lock first, so two concurrent changes cannot each pass the
 * check and together remove the last holder.
 */
@Component
class AccessGuards {

    static final List<Permission> ESSENTIAL = List.of(Permission.ACCESS_APPROVE, Permission.STAFF_MANAGE);
    /** Advisory lock key for access-reducing changes ("ACCS"). */
    static final long ACCESS_LOCK = 0x41434353L;

    private final JdbcClient jdbc;
    private final StaffQueries queries;

    AccessGuards(JdbcClient jdbc, StaffQueries queries) {
        this.jdbc = jdbc;
        this.queries = queries;
    }

    void lock() {
        jdbc.sql("select pg_advisory_xact_lock(:key)").param("key", ACCESS_LOCK).query(Object.class).single();
    }

    /** Checks, after the change has been written in this transaction, that the essential permissions still have holders. */
    void requireEssentialHolders(Set<Permission> affected) {
        for (Permission permission : ESSENTIAL) {
            if (affected.contains(permission) && queries.activeHolders(permission) == 0) {
                throw new ProblemException(HttpStatus.CONFLICT, AccessCodes.LAST_PRIVILEGED_ACCESS,
                        "This change would leave no active staff member with " + permission.name() + ".",
                        Map.of("permission", permission.name()));
            }
        }
    }
}
