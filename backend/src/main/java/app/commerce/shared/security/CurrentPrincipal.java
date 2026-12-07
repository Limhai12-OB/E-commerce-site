package app.commerce.shared.security;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Access to the principal of the current request. Application services take the acting person from here, never from
 * a request parameter (API_SPECIFICATION.md Section 4, object-level access).
 */
public final class CurrentPrincipal {

    private CurrentPrincipal() {
    }

    public static Optional<PrincipalAuthentication> authentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication instanceof PrincipalAuthentication p ? Optional.of(p) : Optional.empty();
    }

    /** The fully signed-in staff member, or 401. */
    public static StaffPrincipal staff() {
        return authentication()
            .map(PrincipalAuthentication::getPrincipal)
            .filter(StaffPrincipal.class::isInstance)
            .map(StaffPrincipal.class::cast)
            .orElseThrow(CurrentPrincipal::unauthenticated);
    }

    public static UUID staffId() {
        return staff().id();
    }

    /** The signed-in customer, or 401. */
    public static CustomerPrincipal customer() {
        return authentication()
            .map(PrincipalAuthentication::getPrincipal)
            .filter(CustomerPrincipal.class::isInstance)
            .map(CustomerPrincipal.class::cast)
            .orElseThrow(CurrentPrincipal::unauthenticated);
    }

    /** The current permissions of the acting staff member, as refreshed from the database for this request. */
    public static Set<Permission> permissions() {
        Set<Permission> result = EnumSet.noneOf(Permission.class);
        authentication().ifPresent(a -> a.getAuthorities()
            .forEach(g -> Permission.fromCode(g.getAuthority()).ifPresent(result::add)));
        return result;
    }

    public static boolean has(Permission permission) {
        return authentication().map(a -> a.has(permission)).orElse(false);
    }

    /** Checks a permission inside an application operation, in addition to the method-level rule. */
    public static void require(Permission permission) {
        if (!has(permission)) {
            throw new ProblemException(HttpStatus.FORBIDDEN, ProblemCodes.FORBIDDEN, "The request is not permitted.");
        }
    }

    private static ProblemException unauthenticated() {
        return new ProblemException(HttpStatus.UNAUTHORIZED, ProblemCodes.UNAUTHENTICATED,
                "Authentication is required.");
    }
}
