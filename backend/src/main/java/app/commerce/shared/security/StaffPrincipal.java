package app.commerce.shared.security;

import java.io.Serial;
import java.time.Instant;
import java.util.UUID;

/**
 * A staff member at some stage of signing in (admin realm). {@code secondFactorVerified} records whether this session
 * passed the second factor: if the staff member later gains a permission that requires one (NFR-SEC-008), the next
 * request asks for it before any permission applies.
 */
public record StaffPrincipal(UUID id, AuthStage stage, Instant authenticatedAt, Instant absoluteExpiresAt,
        boolean secondFactorVerified) implements AuthenticatedPrincipal {

    @Serial
    private static final long serialVersionUID = 1L;

    @Override
    public Realm realm() {
        return Realm.STAFF;
    }

    public StaffPrincipal withStage(AuthStage newStage, Instant newAbsoluteExpiry, boolean verified) {
        return new StaffPrincipal(id, newStage, authenticatedAt, newAbsoluteExpiry, verified);
    }
}
