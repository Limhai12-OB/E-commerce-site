package app.commerce.approval;

/** Lifecycle of an approval request (WF-16). */
public enum ApprovalState {
    PENDING,
    APPROVED,
    REJECTED,
    WITHDRAWN,
    EXECUTED
}
