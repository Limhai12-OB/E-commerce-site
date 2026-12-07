package app.commerce.access;

import java.util.UUID;

/**
 * Ends server-side sessions of a staff member (NFR-SEC-012). Defined here because deactivation, role removal, and
 * second-factor reset happen in this module; implemented by the identity module, which owns the session store.
 */
public interface StaffSessionRevoker {

    /** Deletes every session of the staff member and returns how many there were. */
    int revokeAll(UUID staffId);

    /** Number of unexpired sessions. */
    int activeSessions(UUID staffId);
}
