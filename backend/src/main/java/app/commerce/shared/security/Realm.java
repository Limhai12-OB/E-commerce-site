package app.commerce.shared.security;

/**
 * The two authentication audiences (SECURITY_ARCHITECTURE.md Section 3). A session belongs to exactly one realm; a
 * session of one realm presented to the other realm's API is treated as unauthenticated.
 */
public enum Realm {
    CUSTOMER,
    STAFF;

    /** Authority held by every principal of the realm, whatever its stage. */
    public String authority() {
        return "REALM_" + name();
    }
}
