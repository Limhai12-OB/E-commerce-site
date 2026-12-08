package app.commerce.identity.internal;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import app.commerce.access.StaffCredentialIssuer;
import app.commerce.access.StaffDirectory;
import app.commerce.access.StaffDirectory.StaffCredentials;
import app.commerce.access.StaffDirectory.StaffSnapshot;
import app.commerce.access.StaffSecondFactor;
import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.audit.AuditOutcome;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.config.AppProperties;
import app.commerce.shared.security.AuthStage;
import app.commerce.shared.security.AuthenticatedSessions;
import app.commerce.shared.security.ClientAddress;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.security.PrincipalAuthentication;
import app.commerce.shared.security.Realm;
import app.commerce.shared.security.StaffPrincipal;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Staff sign-in (FR-STA-001, NFR-SEC-008), separate from customer sign-in: its own endpoint, cookie, and realm. A
 * correct password alone never gives a full session to someone who must use the second factor: the session stays at
 * stage {@code SECOND_FACTOR} (or {@code ENROLLMENT} when no factor is set up yet), which carries no permission, until
 * the second step succeeds, and that stage expires after a short window. Each stage change issues a new session
 * identifier and CSRF token.
 */
@Service
class StaffAuthenticationService implements StaffCredentialIssuer {

    static final String SETUP = "STAFF_CREDENTIAL_SETUP";
    /** Time to finish setting up the second factor after a correct password. */
    static final Duration ENROLLMENT_WINDOW = Duration.ofMinutes(30);

    private final StaffDirectory directory;
    private final StaffSecondFactor secondFactor;
    private final PasswordEncoder encoder;
    private final PasswordPolicy policy;
    private final Throttle throttle;
    private final TimingEqualizer timing;
    private final Challenges challenges;
    private final SessionRegistry registry;
    private final AuthenticatedSessions sessions;
    private final AuditLog audit;
    private final TransactionTemplate transactions;
    private final AppProperties properties;
    private final Clock clock;

    StaffAuthenticationService(StaffDirectory directory, StaffSecondFactor secondFactor, PasswordEncoder encoder,
            PasswordPolicy policy, Throttle throttle, TimingEqualizer timing, Challenges challenges,
            SessionRegistry registry, AuthenticatedSessions sessions, AuditLog audit, TransactionTemplate transactions,
            AppProperties properties, Clock clock) {
        this.directory = directory;
        this.secondFactor = secondFactor;
        this.encoder = encoder;
        this.policy = policy;
        this.throttle = throttle;
        this.timing = timing;
        this.challenges = challenges;
        this.registry = registry;
        this.sessions = sessions;
        this.audit = audit;
        this.transactions = transactions;
        this.properties = properties;
        this.clock = clock;
    }

    record SessionView(boolean authenticated, AuthStage stage, Instant absoluteExpiresAt, long idleTimeoutSeconds) {

        static SessionView anonymous() {
            return new SessionView(false, null, null, 0);
        }
    }

    record Enrollment(String secret, String otpauthUri, int digits, int periodSeconds) {
    }

    record Me(UUID id, String email, String fullName, List<StaffDirectory.RoleRef> roles, List<String> permissions,
            SecondFactorState secondFactor, SessionView session) {
    }

    record SecondFactorState(boolean enrolled, boolean required, int remainingRecoveryCodes) {
    }

    // ---- sign-in ---------------------------------------------------------------------------------------------

    SessionView signIn(String emailInput, String passwordInput, HttpServletRequest request,
            HttpServletResponse response) {
        String source = ClientAddress.of(request);
        String email = app.commerce.shared.text.Texts.email(emailInput);
        // Task 20A (SR-03): attempts are reserved before verification, so a burst cannot exceed the limits.
        throttle.begin(Throttle.Scope.SIGN_IN_SOURCE, source);
        throttle.begin(Throttle.Scope.STAFF_SIGN_IN_ACCOUNT, email);
        String password = PasswordPolicy.normalize(passwordInput);
        Optional<StaffCredentials> credentials = policy.exceedsMaximum(password) ? Optional.empty()
                : directory.findCredentials(email);
        boolean verified;
        if (credentials.isPresent() && credentials.get().passwordHash() != null) {
            verified = encoder.matches(password, credentials.get().passwordHash()) && credentials.get().active();
        } else {
            timing.compare(password);
            verified = false;
        }
        if (!verified) {
            // TGT-17: staff failures are security events.
            audit.recordIndependently((credentials.isPresent()
                    ? AuditEntry.staff(credentials.get().id(), "STAFF_SIGN_IN_FAILED")
                        .resource("STAFF_ACCOUNT", credentials.get().id())
                    : AuditEntry.guest("STAFF_SIGN_IN_FAILED").resource("STAFF_ACCOUNT", null)).outcome(AuditOutcome.FAILURE).build());
            throw CustomerAccountService.notVerified();
        }
        StaffCredentials staff = credentials.get();
        throttle.succeeded(Throttle.Scope.SIGN_IN_SOURCE, source);
        throttle.succeeded(Throttle.Scope.STAFF_SIGN_IN_ACCOUNT, email);
        Instant now = clock.instant();
        if (encoder.upgradeEncoding(staff.passwordHash())) {
            directory.updatePasswordHash(staff.id(), encoder.encode(password), now);
        }
        StaffSnapshot snapshot = directory.find(staff.id()).orElseThrow();
        var timeouts = properties.security().sessions();
        StaffPrincipal principal;
        Duration idle;
        if (snapshot.secondFactorEnrolled()) {
            // An enrolled factor is always used, even where the policy would not require it.
            principal = new StaffPrincipal(staff.id(), AuthStage.SECOND_FACTOR, now, now.plus(timeouts.secondFactorWindow()),
                    false);
            idle = timeouts.secondFactorWindow();
        } else if (directory.secondFactorRequired(snapshot)) {
            principal = new StaffPrincipal(staff.id(), AuthStage.ENROLLMENT, now, now.plus(ENROLLMENT_WINDOW), false);
            idle = timeouts.staffIdle();
        } else {
            principal = new StaffPrincipal(staff.id(), AuthStage.FULL, now, now.plus(timeouts.staffAbsolute()), false);
            idle = timeouts.staffIdle();
            directory.recordSignIn(staff.id(), now);
        }
        sessions.start(request, response, principal, snapshot.permissions(), idle);
        audit.recordIndependently(AuditEntry.staff(staff.id(), principal.stage() == AuthStage.FULL
                ? "STAFF_SIGNED_IN" : "STAFF_PASSWORD_ACCEPTED").resource("STAFF_ACCOUNT", staff.id())
            .next(Map.of("stage", principal.stage().name())).build());
        return view(principal, idle);
    }

    /** EP-AUT-09: completes sign-in (or a step-up) with an authenticator or recovery code. */
    SessionView verifySecondFactor(String code, HttpServletRequest request, HttpServletResponse response) {
        StaffPrincipal principal = currentStaff();
        String subject = principal.id().toString();
        throttle.begin(Throttle.Scope.SECOND_FACTOR_ACCOUNT, subject);
        StaffSecondFactor.Verification result = secondFactor.verify(principal.id(), code);
        if (result == StaffSecondFactor.Verification.REJECTED) {
            audit.recordIndependently(AuditEntry.staff(principal.id(), "STAFF_SECOND_FACTOR_FAILED")
                .outcome(AuditOutcome.FAILURE).resource("STAFF_ACCOUNT", principal.id()).build());
            throw new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.NOT_VERIFIED, "The code is not valid.");
        }
        throttle.succeeded(Throttle.Scope.SECOND_FACTOR_ACCOUNT, subject);
        return completeFullSignIn(principal, result.name(), request, response);
    }

    // ---- enrollment ------------------------------------------------------------------------------------------

    Enrollment beginEnrollment() {
        StaffPrincipal principal = currentStaff();
        StaffSnapshot snapshot = directory.find(principal.id()).orElseThrow();
        if (snapshot.secondFactorEnrolled()) {
            throw new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                    "A second factor is already set up. A replacement needs an approved reset.",
                    Map.of("currentState", "ENROLLED"));
        }
        StaffSecondFactor.Enrollment enrollment = secondFactor.beginEnrollment(principal.id());
        return new Enrollment(enrollment.secret(), enrollment.otpauthUri(), enrollment.digits(),
                enrollment.periodSeconds());
    }

    record EnrollmentResult(List<String> recoveryCodes, SessionView session) {
    }

    EnrollmentResult confirmEnrollment(String code, HttpServletRequest request, HttpServletResponse response) {
        StaffPrincipal principal = currentStaff();
        String subject = principal.id().toString();
        throttle.begin(Throttle.Scope.SECOND_FACTOR_ACCOUNT, subject);
        List<String> codes = secondFactor.confirmEnrollment(principal.id(), code);
        throttle.succeeded(Throttle.Scope.SECOND_FACTOR_ACCOUNT, subject);
        SessionView session = completeFullSignIn(principal, "ENROLLMENT", request, response);
        return new EnrollmentResult(codes, session);
    }

    List<String> regenerateRecoveryCodes(String code) {
        StaffPrincipal principal = currentStaff();
        String subject = principal.id().toString();
        throttle.begin(Throttle.Scope.SECOND_FACTOR_ACCOUNT, subject);
        List<String> codes = secondFactor.regenerateRecoveryCodes(principal.id(), code);
        throttle.succeeded(Throttle.Scope.SECOND_FACTOR_ACCOUNT, subject);
        return codes;
    }

    // ---- profile, password, sign-out -------------------------------------------------------------------------

    Me me() {
        PrincipalAuthentication authentication = CurrentPrincipal.authentication().orElseThrow();
        StaffPrincipal principal = (StaffPrincipal) authentication.getPrincipal();
        StaffSnapshot snapshot = directory.find(principal.id()).orElseThrow();
        boolean full = principal.stage() == AuthStage.FULL;
        return new Me(snapshot.id(), snapshot.email(), snapshot.fullName(), snapshot.roles(),
                full ? CurrentPrincipal.permissions().stream().map(Enum::name).sorted().toList() : List.of(),
                new SecondFactorState(snapshot.secondFactorEnrolled(), directory.secondFactorRequired(snapshot),
                        snapshot.secondFactorEnrolled() ? secondFactor.remainingRecoveryCodes(snapshot.id()) : 0),
                view(principal, idleFor(principal)));
    }

    SessionView session() {
        return CurrentPrincipal.authentication()
            .filter(a -> a.getPrincipal() instanceof StaffPrincipal)
            .map(a -> view((StaffPrincipal) a.getPrincipal(), idleFor((StaffPrincipal) a.getPrincipal())))
            .orElseGet(SessionView::anonymous);
    }

    /** EP-AUT-13: requires the current password; ends the staff member's other sessions and rotates this one. */
    void changePassword(String currentInput, String newInput, HttpServletRequest request,
            HttpServletResponse response) {
        StaffPrincipal principal = currentStaff();
        StaffCredentials credentials = directory.findCredentials(principal.id()).orElseThrow();
        StaffSnapshot snapshot = directory.find(principal.id()).orElseThrow();
        String current = PasswordPolicy.normalize(currentInput);
        // Task 20A (SR-08): guesses of the current password count against the same account limit as sign-in.
        throttle.begin(Throttle.Scope.STAFF_SIGN_IN_ACCOUNT, snapshot.email());
        if (policy.exceedsMaximum(current) || credentials.passwordHash() == null
                || !encoder.matches(current, credentials.passwordHash())) {
            audit.recordIndependently(AuditEntry.staff(principal.id(), "STAFF_PASSWORD_CHANGE_FAILED")
                .outcome(AuditOutcome.FAILURE).resource("STAFF_ACCOUNT", principal.id()).build());
            throw new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.NOT_VERIFIED,
                    "The current password is not correct.",
                    Map.of("errors", List.of(Map.of("field", "currentPassword", "code", ProblemCodes.NOT_VERIFIED))));
        }
        throttle.succeeded(Throttle.Scope.STAFF_SIGN_IN_ACCOUNT, snapshot.email());
        String password = PasswordPolicy.normalize(newInput);
        policy.check("newPassword", password, snapshot.email(), snapshot.fullName());
        if (encoder.matches(password, credentials.passwordHash())) {
            throw CustomerAccountService.field("newPassword", app.commerce.identity.IdentityCodes.PASSWORD_UNCHANGED);
        }
        String hash = encoder.encode(password);
        HttpSession session = request.getSession(false);
        String keep = session == null ? null : session.getId();
        transactions.executeWithoutResult(status -> {
            directory.updatePasswordHash(principal.id(), hash, clock.instant());
            int ended = registry.revoke(Realm.STAFF, principal.id(), keep);
            audit.record(AuditEntry.staff(principal.id(), "STAFF_PASSWORD_CHANGED").resource("STAFF_ACCOUNT",
                    principal.id()).next(Map.of("otherSessionsEnded", ended)).build());
        });
        sessions.upgrade(request, response, principal, snapshot.permissions(), idleFor(principal));
    }

    void signOut(HttpServletRequest request, HttpServletResponse response) {
        StaffPrincipal principal = (StaffPrincipal) CurrentPrincipal.authentication().orElseThrow().getPrincipal();
        sessions.end(request, response);
        audit.recordIndependently(AuditEntry.staff(principal.id(), "STAFF_SIGNED_OUT")
            .resource("STAFF_ACCOUNT", principal.id()).build());
    }

    // ---- credential setup ------------------------------------------------------------------------------------

    @Override
    public SetupLink issue(UUID staffId) {
        Challenges.Issued issued = challenges.issue(SETUP, "STAFF", staffId,
                properties.credentials().credentialSetupValidity());
        return new SetupLink(properties.links().adminBaseUrl() + "/credential-setup#token=" + issued.token(),
                issued.expiresAt());
    }

    /** Sets a staff password from a single-use setup link; ends all sessions of the account. Does not sign in. */
    void completeCredentialSetup(String token, String passwordInput, HttpServletRequest request) {
        String source = ClientAddress.of(request);
        throttle.begin(Throttle.Scope.CREDENTIAL_SETUP_SOURCE, source);
        String password = PasswordPolicy.normalize(passwordInput);
        boolean done;
        try {
            done = Boolean.TRUE.equals(transactions.execute(status -> {
            Optional<Challenges.Open> open = challenges.lockOpen(SETUP, token);
            if (open.isEmpty()) {
                return false;
            }
            StaffSnapshot staff = directory.find(open.get().subjectId()).filter(StaffSnapshot::active).orElse(null);
            if (staff == null) {
                return false;
            }
            policy.check("password", password, staff.email(), staff.fullName());
            directory.updatePasswordHash(staff.id(), encoder.encode(password), clock.instant());
            challenges.consume(open.get().id());
            int ended = registry.revoke(Realm.STAFF, staff.id(), null);
            audit.record(AuditEntry.staff(staff.id(), "STAFF_CREDENTIAL_SET").resource("STAFF_ACCOUNT", staff.id())
                .next(Map.of("sessionsEnded", ended)).build());
            return true;
            }));
        } catch (RuntimeException notAGuess) {
            // A refused password (policy) is not a wrong link: give the reserved attempt back.
            throttle.succeeded(Throttle.Scope.CREDENTIAL_SETUP_SOURCE, source);
            throw notAGuess;
        }
        if (done) {
            throttle.succeeded(Throttle.Scope.CREDENTIAL_SETUP_SOURCE, source);
        } else {
            audit.recordIndependently(AuditEntry.guest("STAFF_CREDENTIAL_SETUP_FAILED")
                .resource("VERIFICATION_CHALLENGE", null).outcome(AuditOutcome.FAILURE).build());
            throw new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.NOT_VERIFIED,
                    "The link is not valid. It may have expired or been used already. Ask an administrator for a new one.");
        }
    }

    // ---- helpers ---------------------------------------------------------------------------------------------

    private SessionView completeFullSignIn(StaffPrincipal principal, String method, HttpServletRequest request,
            HttpServletResponse response) {
        var timeouts = properties.security().sessions();
        Instant absolute = principal.authenticatedAt().plus(timeouts.staffAbsolute());
        StaffPrincipal full = principal.withStage(AuthStage.FULL, absolute, true);
        StaffSnapshot snapshot = directory.find(principal.id()).orElseThrow();
        sessions.upgrade(request, response, full, snapshot.permissions(), timeouts.staffIdle());
        directory.recordSignIn(principal.id(), clock.instant());
        audit.recordIndependently(AuditEntry.staff(principal.id(), "STAFF_SIGNED_IN").resource("STAFF_ACCOUNT",
                principal.id()).next(Map.of("secondFactor", method)).build());
        return view(full, timeouts.staffIdle());
    }

    private Duration idleFor(StaffPrincipal principal) {
        var timeouts = properties.security().sessions();
        return principal.stage() == AuthStage.SECOND_FACTOR ? timeouts.secondFactorWindow() : timeouts.staffIdle();
    }

    private static StaffPrincipal currentStaff() {
        return (StaffPrincipal) CurrentPrincipal.authentication()
            .filter(a -> a.getPrincipal() instanceof StaffPrincipal)
            .orElseThrow(() -> new ProblemException(HttpStatus.UNAUTHORIZED, ProblemCodes.UNAUTHENTICATED,
                    "Authentication is required."))
            .getPrincipal();
    }

    private static SessionView view(StaffPrincipal principal, Duration idle) {
        return new SessionView(true, principal.stage(), principal.absoluteExpiresAt(), idle.toSeconds());
    }
}
