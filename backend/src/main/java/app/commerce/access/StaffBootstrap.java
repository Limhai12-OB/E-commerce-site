package app.commerce.access;

import java.util.UUID;

/**
 * Operator-only creation of the initial access holders (BootstrapCommand in the identity module). Never reachable
 * through HTTP. Two steps, each allowed exactly once:
 *
 * <ol>
 * <li>{@link Step#OWNER}: only while no staff account exists; creates the first Business Owner.</li>
 * <li>{@link Step#ADMINISTRATOR}: only while the Business Owner is the only staff account; creates the first
 * Administrator.</li>
 * </ol>
 *
 * Two people are needed because every later grant of access needs a requester and a different approver
 * (FR-STA-003, NFR-SEC-016): the Administrator requests, the Business Owner approves. Both assignments are recorded
 * without an approval request, the only such assignments.
 */
public interface StaffBootstrap {

    UUID bootstrap(Step step, String email, String fullName, String passwordHash);

    enum Step {
        OWNER("BUSINESS_OWNER"),
        ADMINISTRATOR("ADMINISTRATOR");

        private final String roleCode;

        Step(String roleCode) {
            this.roleCode = roleCode;
        }

        public String roleCode() {
            return roleCode;
        }
    }
}
