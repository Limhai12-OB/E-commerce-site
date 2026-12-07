package app.commerce.identity.internal;

import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Staff authentication endpoints: EP-AUT-08 to EP-AUT-13 (API_SPECIFICATION.md Section 6.1) and the Task 14
 * amendments: session summary, credential setup completion, enrollment confirmation, recovery code regeneration.
 * There is no staff registration and no staff self-service recovery; an administrator issues a new setup link.
 */
@RestController
@RequestMapping("/api/v1/admin")
class StaffAuthController {

    private final StaffAuthenticationService staff;

    StaffAuthController(StaffAuthenticationService staff) {
        this.staff = staff;
    }

    record SignIn(@NotBlank @Size(max = 254) String email, @NotNull @Size(max = 2048) String password) {

        @Override
        public String toString() {
            return "SignIn[password hidden]";
        }
    }

    record Code(@NotBlank @Size(max = 20) String code) {

        @Override
        public String toString() {
            return "Code[hidden]";
        }
    }

    record CredentialSetup(@NotBlank @Size(max = 100) String token, @NotNull String password) {

        @Override
        public String toString() {
            return "CredentialSetup[hidden]";
        }
    }

    record PasswordChange(@NotNull @Size(max = 2048) String currentPassword, @NotNull String newPassword) {

        @Override
        public String toString() {
            return "PasswordChange[hidden]";
        }
    }

    @PostMapping("/auth/sessions")
    StaffAuthenticationService.SessionView signIn(@Valid @RequestBody SignIn body, HttpServletRequest request,
            HttpServletResponse response) {
        return staff.signIn(body.email(), body.password(), request, response);
    }

    @PostMapping("/auth/sessions/current/second-factor")
    StaffAuthenticationService.SessionView secondFactor(@Valid @RequestBody Code body, HttpServletRequest request,
            HttpServletResponse response) {
        return staff.verifySecondFactor(body.code(), request, response);
    }

    @DeleteMapping("/auth/sessions/current")
    ResponseEntity<Void> signOut(HttpServletRequest request, HttpServletResponse response) {
        staff.signOut(request, response);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/auth/session")
    StaffAuthenticationService.SessionView session() {
        return staff.session();
    }

    @PostMapping("/auth/credential-setups")
    ResponseEntity<Void> completeCredentialSetup(@Valid @RequestBody CredentialSetup body,
            HttpServletRequest request) {
        staff.completeCredentialSetup(body.token(), body.password(), request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    StaffAuthenticationService.Me me() {
        return staff.me();
    }

    /** EP-AUT-12. The secret is shown once and is never logged; the dashboard draws the QR code itself. */
    @PostMapping("/me/second-factor-enrollment")
    ResponseEntity<StaffAuthenticationService.Enrollment> beginEnrollment() {
        return ResponseEntity.status(HttpStatus.CREATED).body(staff.beginEnrollment());
    }

    @PostMapping("/me/second-factor-enrollment/confirmation")
    StaffAuthenticationService.EnrollmentResult confirmEnrollment(@Valid @RequestBody Code body,
            HttpServletRequest request, HttpServletResponse response) {
        return staff.confirmEnrollment(body.code(), request, response);
    }

    @PostMapping("/me/recovery-codes")
    Map<String, List<String>> regenerateRecoveryCodes(@Valid @RequestBody Code body) {
        return Map.of("recoveryCodes", staff.regenerateRecoveryCodes(body.code()));
    }

    @PostMapping("/me/password")
    ResponseEntity<Void> changePassword(@Valid @RequestBody PasswordChange body, HttpServletRequest request,
            HttpServletResponse response) {
        staff.changePassword(body.currentPassword(), body.newPassword(), request, response);
        return ResponseEntity.noContent().build();
    }
}
