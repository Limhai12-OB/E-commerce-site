package app.commerce.shared.security;

/**
 * How far a staff sign-in has progressed. Only {@link #FULL} carries permissions; the other stages allow just the
 * endpoints that complete the sign-in (NFR-SEC-008). Customer sessions are always {@link #FULL}.
 */
public enum AuthStage {
    /** Password verified; the second factor must be entered before anything else is allowed. */
    SECOND_FACTOR,
    /** Password verified; a second factor is required but not yet enrolled, so only enrollment is allowed. */
    ENROLLMENT,
    /** Fully signed in. */
    FULL;

    public String authority() {
        return "STAGE_" + name();
    }
}
