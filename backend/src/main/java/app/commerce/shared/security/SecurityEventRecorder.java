package app.commerce.shared.security;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Records refused requests as security events in the audit record (FR-STA-006, AC-SEC-008). Implemented by the audit
 * module; shared only defines the contract.
 */
public interface SecurityEventRecorder {

    void accessDenied(HttpServletRequest request, PrincipalAuthentication authentication);
}
