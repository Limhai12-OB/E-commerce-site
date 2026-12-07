package app.commerce.audit;

/** Result of an audited action. */
public enum AuditOutcome {
    SUCCESS,
    /** The action was attempted and failed, for example wrong credentials. */
    FAILURE,
    /** The action was refused by an authorization or separation rule. */
    DENIED
}
