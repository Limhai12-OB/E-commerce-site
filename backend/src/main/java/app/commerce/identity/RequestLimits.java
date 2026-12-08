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

    /** Task 18A: contact form inquiries, 10 per hour per network address (engineering value, AC-SPT-003). */
    void countInquiry(String sourceAddress);

    /**
     * Task 17A: refuses with 429 while a staff member is blocked after too many wrong pickup codes
     * (SECURITY_ARCHITECTURE.md Section 8: failures counted per order and per staff member).
     */
    void checkPickupCodeVerification(String staffId);

    /** Counts one wrong pickup code entered by the staff member: 10 per 10 minutes (engineering value). */
    void countPickupCodeFailure(String staffId);
}
