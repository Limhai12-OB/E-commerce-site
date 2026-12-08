package app.commerce.identity;

/**
 * Abuse limits shared by all application instances (PostgreSQL counters, ADR-004), for storefront operations outside
 * the identity module. Each call counts one attempt from the network address and refuses with 429
 * {@code RATE_LIMITED} once the limit is reached; the count survives the rollback of the request.
 */
public interface RequestLimits {

    /** Order placements: 20 per 10 minutes per network address (engineering value). */
    void countOrderPlacement(String sourceAddress);

    /** Cart changes: 300 per 10 minutes per network address (engineering value). */
    void countCartChange(String sourceAddress);
}
