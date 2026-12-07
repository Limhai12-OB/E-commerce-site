package app.commerce.approval;

/** Problem codes of the approval module (API_SPECIFICATION.md Section 5.8). */
public final class ApprovalCodes {

    public static final String SELF_APPROVAL_NOT_ALLOWED = "SELF_APPROVAL_NOT_ALLOWED";
    public static final String APPROVER_CANNOT_EXECUTE = "APPROVER_CANNOT_EXECUTE";
    public static final String REQUESTER_CANNOT_EXECUTE = "REQUESTER_CANNOT_EXECUTE";
    public static final String OPERATION_NOT_AVAILABLE = "OPERATION_NOT_AVAILABLE";
    public static final String PROPOSAL_INTEGRITY_FAILED = "PROPOSAL_INTEGRITY_FAILED";
    /** The target changed since the request; a new request is needed. */
    public static final String APPROVAL_STALE = "APPROVAL_STALE";

    private ApprovalCodes() {
    }
}
