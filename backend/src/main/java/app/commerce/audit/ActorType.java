package app.commerce.audit;

/** Who performed an audited action. GUEST covers unauthenticated callers, for example a failed sign-in. */
public enum ActorType {
    STAFF,
    CUSTOMER,
    GUEST,
    SYSTEM
}
