package app.commerce.audit;

/**
 * Writes audit records (MODULE_DESIGN.md Section 4.2).
 *
 * <ul>
 * <li>{@link #record} joins the caller's transaction, which must exist: an audited change cannot commit without its
 * record, and a failed audit insert rolls the change back.</li>
 * <li>{@link #recordIndependently} commits in its own transaction, for failures and refusals whose main transaction
 * rolls back or does not exist (failed sign-ins, denied requests). It must not be called inside a transaction that
 * has already written an audit record, because the hash chain lock is held until that transaction ends.</li>
 * </ul>
 */
public interface AuditLog {

    void record(AuditEntry entry);

    void recordIndependently(AuditEntry entry);
}
