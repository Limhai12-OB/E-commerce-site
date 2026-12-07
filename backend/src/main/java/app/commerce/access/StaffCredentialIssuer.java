package app.commerce.access;

import java.time.Instant;
import java.util.UUID;

/**
 * Issues the single-use link with which a staff member sets a password: after the account is created, or after an
 * administrator resets the credentials. Implemented by the identity module, which owns verification challenges. The
 * token is stored only as a keyed hash; the link is returned once to the administrator, who hands it to the person.
 * No administrator can read or choose another person's password.
 */
public interface StaffCredentialIssuer {

    SetupLink issue(UUID staffId);

    record SetupLink(String url, Instant expiresAt) {
    }
}
