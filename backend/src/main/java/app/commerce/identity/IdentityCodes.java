package app.commerce.identity;

/** Problem and field error codes of the identity module. */
public final class IdentityCodes {

    /** Field error: shorter than the minimum length. */
    public static final String PASSWORD_TOO_SHORT = "PASSWORD_TOO_SHORT";
    /** Field error: longer than the maximum length (never truncated). */
    public static final String PASSWORD_TOO_LONG = "PASSWORD_TOO_LONG";
    /** Field error: on the list of common passwords or trivially predictable. */
    public static final String PASSWORD_TOO_COMMON = "PASSWORD_TOO_COMMON";
    /** Field error: contains the email address or the name. */
    public static final String PASSWORD_CONTAINS_ACCOUNT_DETAILS = "PASSWORD_CONTAINS_ACCOUNT_DETAILS";
    /** Field error: the new password equals the current one. */
    public static final String PASSWORD_UNCHANGED = "PASSWORD_UNCHANGED";
    /** Second factor needed before this request (step-up after gaining a sensitive permission). */
    public static final String SECOND_FACTOR_REQUIRED = "SECOND_FACTOR_REQUIRED";

    private IdentityCodes() {
    }
}
