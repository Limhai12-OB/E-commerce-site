package app.commerce.shared.security;

import java.io.Serial;
import java.time.Instant;
import java.util.UUID;

/** A signed-in customer (store realm). */
public record CustomerPrincipal(UUID id, Instant authenticatedAt, Instant absoluteExpiresAt)
        implements AuthenticatedPrincipal {

    @Serial
    private static final long serialVersionUID = 1L;

    @Override
    public Realm realm() {
        return Realm.CUSTOMER;
    }

    @Override
    public AuthStage stage() {
        return AuthStage.FULL;
    }
}
