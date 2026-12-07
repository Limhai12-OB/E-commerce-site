package app.commerce.shared.security;

import java.io.Serial;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

/**
 * The authentication placed in the security context. Its name is the session index name ({@code staff:<id>} or
 * {@code customer:<id>}), which Spring Session JDBC stores in {@code spring_session.principal_name}.
 */
public final class PrincipalAuthentication extends AbstractAuthenticationToken {

    @Serial
    private static final long serialVersionUID = 1L;

    private final AuthenticatedPrincipal principal;

    private PrincipalAuthentication(AuthenticatedPrincipal principal, Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.principal = principal;
        setAuthenticated(true);
    }

    /** Authorities: the realm, the stage, and (only at stage FULL) the permission codes. */
    public static PrincipalAuthentication of(AuthenticatedPrincipal principal, Set<Permission> permissions) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority(principal.realm().authority()));
        authorities.add(new SimpleGrantedAuthority(principal.stage().authority()));
        if (principal.stage() == AuthStage.FULL) {
            permissions.stream().sorted().forEach(p -> authorities.add(new SimpleGrantedAuthority(p.authority())));
        }
        return new PrincipalAuthentication(principal, authorities);
    }

    @Override
    public AuthenticatedPrincipal getPrincipal() {
        return principal;
    }

    @Override
    public Object getCredentials() {
        return null;
    }

    @Override
    public String getName() {
        return principal.sessionIndexName();
    }

    public boolean has(Permission permission) {
        return getAuthorities().stream().anyMatch(a -> permission.authority().equals(a.getAuthority()));
    }
}
