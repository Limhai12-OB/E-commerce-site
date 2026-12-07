package app.commerce.access;

/** Problem codes of the access module. */
public final class AccessCodes {

    public static final String EMAIL_IN_USE = "EMAIL_IN_USE";
    public static final String SELF_ACCESS_CHANGE_NOT_ALLOWED = "SELF_ACCESS_CHANGE_NOT_ALLOWED";
    public static final String LAST_PRIVILEGED_ACCESS = "LAST_PRIVILEGED_ACCESS";
    public static final String REQUEST_ALREADY_OPEN = "REQUEST_ALREADY_OPEN";
    public static final String SECOND_FACTOR_NOT_ENROLLED = "SECOND_FACTOR_NOT_ENROLLED";
    public static final String BOOTSTRAP_NOT_ALLOWED = "BOOTSTRAP_NOT_ALLOWED";

    private AccessCodes() {
    }
}
