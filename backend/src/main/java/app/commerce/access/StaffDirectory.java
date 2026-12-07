package app.commerce.access;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import app.commerce.shared.security.Permission;

/**
 * Staff accounts as seen by the identity module (MODULE_DESIGN.md Section 4.4): credentials for sign-in, the current
 * state and effective permissions for every request, and password changes.
 */
public interface StaffDirectory {

    /** Credentials for sign-in, looked up by email (case-insensitive). */
    Optional<StaffCredentials> findCredentials(String email);

    /** Credentials for re-authentication of a signed-in staff member. */
    Optional<StaffCredentials> findCredentials(UUID staffId);

    /** Current state, roles, and effective permissions (union of all roles, FR-STA-004). */
    Optional<StaffSnapshot> find(UUID staffId);

    /** Whether the staff member must use a second factor under the configured policy (NFR-SEC-008). */
    boolean secondFactorRequired(StaffSnapshot staff);

    void recordSignIn(UUID staffId, Instant at);

    /** Stores a new password hash (credential setup, password change, rehash on sign-in). */
    void updatePasswordHash(UUID staffId, String passwordHash, Instant at);

    record StaffCredentials(UUID id, String email, String passwordHash, boolean active) {
    }

    record StaffSnapshot(UUID id, String email, String fullName, boolean active, boolean passwordSet,
            boolean secondFactorEnrolled, Instant lastSignInAt, List<RoleRef> roles, Set<Permission> permissions) {
    }

    record RoleRef(UUID id, String code, String name) {
    }
}
