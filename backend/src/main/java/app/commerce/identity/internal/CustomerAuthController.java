package app.commerce.identity.internal;

import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.config.AppProperties;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.security.CustomerPrincipal;
import app.commerce.shared.web.Versions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Customer authentication and account endpoints: EP-AUT-01 to EP-AUT-05, EP-AUT-07, EP-ACC-01 to EP-ACC-03
 * (API_SPECIFICATION.md Sections 5.1, 6.1, 6.2). EP-AUT-06 (contact verification) is Conditional on UBD-25 and not
 * implemented; accounts are usable without verification until the policy is approved (FR-ACC-002).
 */
@RestController
@RequestMapping("/api/v1/store")
class CustomerAuthController {

    private final CustomerAccountService accounts;
    private final JdbcClient jdbc;
    private final AppProperties properties;

    CustomerAuthController(CustomerAccountService accounts, JdbcClient jdbc, AppProperties properties) {
        this.accounts = accounts;
        this.jdbc = jdbc;
        this.properties = properties;
    }

    record Registration(@NotBlank @Email @Size(max = 254) String email, @NotNull String password,
            @NotBlank @Size(max = 200) String fullName, @Size(max = 30) String phone,
            @NotNull @Pattern(regexp = "km|en") String preferredLocale) {

        @Override
        public String toString() {
            return "Registration[password hidden]";
        }
    }

    record SignIn(@NotBlank @Size(max = 254) String email, @NotNull @Size(max = 2048) String password) {

        @Override
        public String toString() {
            return "SignIn[password hidden]";
        }
    }

    record RecoveryRequest(@NotBlank @Email @Size(max = 254) String email) {
    }

    record RecoveryCompletion(@NotBlank @Size(max = 100) String token, @NotNull String newPassword) {

        @Override
        public String toString() {
            return "RecoveryCompletion[hidden]";
        }
    }

    record PasswordChange(@NotNull @Size(max = 2048) String currentPassword, @NotNull String newPassword) {

        @Override
        public String toString() {
            return "PasswordChange[hidden]";
        }
    }

    record SessionSummary(boolean authenticated, Customer customer, Instant absoluteExpiresAt,
            long idleTimeoutSeconds) {
    }

    record Customer(UUID id, String fullName, String preferredLocale) {
    }

    @PostMapping("/auth/registrations")
    ResponseEntity<Void> register(@Valid @RequestBody Registration body, HttpServletRequest request) {
        accounts.register(body.email(), body.password(), body.fullName(), body.phone(), body.preferredLocale(), request);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/auth/sessions")
    ResponseEntity<Void> signIn(@Valid @RequestBody SignIn body, HttpServletRequest request,
            HttpServletResponse response) {
        accounts.signIn(body.email(), body.password(), request, response);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/auth/sessions/current")
    ResponseEntity<Void> signOut(HttpServletRequest request, HttpServletResponse response) {
        accounts.signOut(request, response);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/auth/recovery-requests")
    ResponseEntity<Void> requestRecovery(@Valid @RequestBody RecoveryRequest body, HttpServletRequest request) {
        accounts.requestRecovery(body.email(), request);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/auth/recovery-completions")
    ResponseEntity<Void> completeRecovery(@Valid @RequestBody RecoveryCompletion body, HttpServletRequest request) {
        accounts.completeRecovery(body.token(), body.newPassword(), request);
        return ResponseEntity.noContent().build();
    }

    /** EP-AUT-07: whether a customer is signed in; also issues the CSRF cookie for later requests. */
    @GetMapping("/session")
    SessionSummary session() {
        return CurrentPrincipal.authentication()
            .filter(a -> a.getPrincipal() instanceof CustomerPrincipal)
            .map(a -> (CustomerPrincipal) a.getPrincipal())
            .map(p -> jdbc.sql("select full_name, preferred_locale from customer_account where id = :id")
                .param("id", p.id())
                .query((rs, n) -> new SessionSummary(true, new Customer(p.id(), rs.getString(1), rs.getString(2)),
                        p.absoluteExpiresAt(), properties.security().sessions().customerIdle().toSeconds()))
                .single())
            .orElseGet(() -> new SessionSummary(false, null, null, 0));
    }

    @GetMapping("/account")
    ResponseEntity<CustomerAccountService.AccountView> account() {
        var view = accounts.account();
        return ResponseEntity.ok().eTag(Versions.etag(view.version())).body(view);
    }

    /** EP-ACC-02, JSON merge patch of fullName, phone, and preferredLocale. The email address is not changed here. */
    @PatchMapping(path = "/account", consumes = {"application/merge-patch+json", "application/json"})
    ResponseEntity<CustomerAccountService.AccountView> update(
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @RequestBody Map<String, Object> body) {
        Set<String> allowed = Set.of("fullName", "phone", "preferredLocale");
        for (var entry : body.entrySet()) {
            if (!allowed.contains(entry.getKey())) {
                throw CustomerAccountService.field(entry.getKey(), "NOT_EDITABLE");
            }
            if (entry.getValue() != null && !(entry.getValue() instanceof String)) {
                throw CustomerAccountService.field(entry.getKey(), "INVALID_TYPE");
            }
        }
        if (body.isEmpty()) {
            throw new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.VALIDATION_FAILED, "Nothing to change.");
        }
        var view = accounts.update(Versions.required(ifMatch), body);
        return ResponseEntity.ok().eTag(Versions.etag(view.version())).body(view);
    }

    @PostMapping("/account/password")
    ResponseEntity<Void> changePassword(@Valid @RequestBody PasswordChange body, HttpServletRequest request,
            HttpServletResponse response) {
        accounts.changePassword(body.currentPassword(), body.newPassword(), request, response);
        return ResponseEntity.noContent().build();
    }
}
