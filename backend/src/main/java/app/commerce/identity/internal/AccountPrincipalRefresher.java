package app.commerce.identity.internal;

import java.util.Optional;
import java.util.Set;

import app.commerce.access.StaffDirectory;
import app.commerce.access.StaffDirectory.StaffSnapshot;
import app.commerce.shared.security.AuthStage;
import app.commerce.shared.security.AuthenticatedPrincipal;
import app.commerce.shared.security.CustomerPrincipal;
import app.commerce.shared.security.PrincipalAuthentication;
import app.commerce.shared.security.PrincipalRefresher;
import app.commerce.shared.security.StaffPrincipal;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * Re-reads account state and permissions on every request (authorization freshness, NFR-SEC-012): a disabled or
 * closed account loses access at its next request, a removed role at once, and a staff member who gained a permission
 * that needs the second factor must pass it (step-up) before any permission applies.
 */
@Component
class AccountPrincipalRefresher implements PrincipalRefresher {

    private final JdbcClient jdbc;
    private final StaffDirectory staff;

    AccountPrincipalRefresher(JdbcClient jdbc, StaffDirectory staff) {
        this.jdbc = jdbc;
        this.staff = staff;
    }

    @Override
    public Optional<PrincipalAuthentication> refresh(AuthenticatedPrincipal principal) {
        return switch (principal) {
            case CustomerPrincipal customer -> customerActive(customer)
                    ? Optional.of(PrincipalAuthentication.of(customer, Set.of()))
                    : Optional.empty();
            case StaffPrincipal member -> staff.find(member.id()).filter(StaffSnapshot::active)
                .flatMap(snapshot -> refreshStaff(member, snapshot));
        };
    }

    private boolean customerActive(CustomerPrincipal customer) {
        return jdbc.sql("select status = 'ACTIVE' from customer_account where id = :id").param("id", customer.id())
            .query(Boolean.class).optional().orElse(false);
    }

    private Optional<PrincipalAuthentication> refreshStaff(StaffPrincipal member, StaffSnapshot snapshot) {
        return switch (member.stage()) {
            case FULL -> {
                if (staff.secondFactorRequired(snapshot) && !member.secondFactorVerified()) {
                    AuthStage step = snapshot.secondFactorEnrolled() ? AuthStage.SECOND_FACTOR : AuthStage.ENROLLMENT;
                    yield Optional.of(PrincipalAuthentication.of(
                            member.withStage(step, member.absoluteExpiresAt(), false), Set.of()));
                }
                yield Optional.of(PrincipalAuthentication.of(member, snapshot.permissions()));
            }
            // The factor this stage waits for was removed (reset): the session cannot continue.
            case SECOND_FACTOR -> snapshot.secondFactorEnrolled()
                    ? Optional.of(PrincipalAuthentication.of(member, Set.of()))
                    : Optional.empty();
            case ENROLLMENT -> Optional.of(PrincipalAuthentication.of(member, Set.of()));
        };
    }
}
