package app.commerce.identity.internal;

import java.net.URI;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.audit.AuditOutcome;
import app.commerce.identity.AccountMessages;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.config.AppProperties;
import app.commerce.shared.security.AuthenticatedSessions;
import app.commerce.shared.security.ClientAddress;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.security.CustomerPrincipal;
import app.commerce.shared.security.Realm;
import app.commerce.shared.text.Texts;
import app.commerce.shared.web.Versions;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Customer accounts (FR-ACC-001 to FR-ACC-005): registration, sign-in, sign-out, profile, password change, and
 * recovery. Responses that could reveal whether an address has an account are neutral (NFR-SEC-004): registration
 * always answers 202, sign-in failures are always {@code NOT_VERIFIED}, recovery requests always 202.
 */
@Service
class CustomerAccountService {

    static final String RECOVERY = "CUSTOMER_RECOVERY";

    private final JdbcClient jdbc;
    private final PasswordEncoder encoder;
    private final PasswordPolicy policy;
    private final Throttle throttle;
    private final TimingEqualizer timing;
    private final Challenges challenges;
    private final SessionRegistry registry;
    private final AuthenticatedSessions sessions;
    private final AuditLog audit;
    private final AccountMessages messages;
    private final TransactionTemplate transactions;
    private final AppProperties properties;
    private final Clock clock;

    CustomerAccountService(JdbcClient jdbc, PasswordEncoder encoder, PasswordPolicy policy, Throttle throttle,
            TimingEqualizer timing, Challenges challenges, SessionRegistry registry, AuthenticatedSessions sessions,
            AuditLog audit, AccountMessages messages, TransactionTemplate transactions, AppProperties properties,
            Clock clock) {
        this.jdbc = jdbc;
        this.encoder = encoder;
        this.policy = policy;
        this.throttle = throttle;
        this.timing = timing;
        this.challenges = challenges;
        this.registry = registry;
        this.sessions = sessions;
        this.audit = audit;
        this.messages = messages;
        this.transactions = transactions;
        this.properties = properties;
        this.clock = clock;
    }

    record CustomerRow(UUID id, String email, String passwordHash, String fullName, String phone,
            String preferredLocale, String status, Instant contactVerifiedAt, Instant createdAt, long version) {

        boolean active() {
            return "ACTIVE".equals(status);
        }
    }

    record AccountView(UUID id, String email, String fullName, String phone, String preferredLocale,
            boolean contactVerified, Instant createdAt, long version) {
    }

    // ---- registration ----------------------------------------------------------------------------------------

    void register(String emailInput, String password, String fullNameInput, String phoneInput, String locale,
            HttpServletRequest request) {
        throttle.count(Throttle.Scope.REGISTRATION_SOURCE, ClientAddress.of(request));
        String email = Texts.email(emailInput);
        String fullName = Texts.cleanOrNull(fullNameInput);
        String phone = Phones.normalize("phone", phoneInput);
        String normalized = PasswordPolicy.normalize(password);
        policy.check("password", normalized, email, fullName);
        // Hashed on both paths, so a held address costs the same work as a new one.
        String hash = encoder.encode(normalized);
        transactions.executeWithoutResult(status -> {
            Optional<UUID> created = jdbc.sql("""
                    insert into customer_account (email, password_hash, full_name, phone, preferred_locale)
                    values (:email, :hash, :name, :phone, :locale) on conflict (email) do nothing returning id""")
                .param("email", email).param("hash", hash).param("name", fullName).param("phone", phone)
                .param("locale", locale).query(UUID.class).optional();
            if (created.isPresent()) {
                audit.record(AuditEntry.customer(created.get(), "CUSTOMER_REGISTERED")
                    .resource("CUSTOMER_ACCOUNT", created.get())
                    .next(Map.of("preferredLocale", locale, "phoneGiven", phone != null)).build());
            } else {
                UUID holder = jdbc.sql("select id from customer_account where email = :email").param("email", email)
                    .query(UUID.class).single();
                audit.record(AuditEntry.guest("CUSTOMER_REGISTRATION_DUPLICATE").outcome(AuditOutcome.FAILURE)
                    .resource("CUSTOMER_ACCOUNT", holder).build());
                // FR-ACC-001 (proposed): a notice to the address holder; only where a channel exists (UBD-25).
                if (messages.emailAvailable()) {
                    messages.queueEmail(new AccountMessages.Message("registration-attempt:" + holder + ":"
                            + clock.instant().getEpochSecond() / 3600, AccountMessages.Recipient.CUSTOMER, holder,
                            "CUSTOMER_REGISTRATION_ATTEMPT", localeOf(holder), email,
                            Map.of("signInUrl", properties.links().storeBaseUrl() + "/" + localeOf(holder)
                                    + "/account/sign-in"), null, null));
                }
            }
        });
    }

    // ---- sign-in and sign-out --------------------------------------------------------------------------------

    void signIn(String emailInput, String passwordInput, HttpServletRequest request, HttpServletResponse response) {
        String source = ClientAddress.of(request);
        String email = Texts.email(emailInput);
        // Task 20A (SR-03): attempts are reserved before verification, so a burst cannot exceed the limits.
        throttle.begin(Throttle.Scope.SIGN_IN_SOURCE, source);
        throttle.begin(Throttle.Scope.CUSTOMER_SIGN_IN_ACCOUNT, email);
        String password = PasswordPolicy.normalize(passwordInput);
        Optional<CustomerRow> row = policy.exceedsMaximum(password) ? Optional.empty() : findByEmail(email);
        boolean verified;
        if (row.isPresent()) {
            verified = encoder.matches(password, row.get().passwordHash()) && row.get().active();
        } else {
            timing.compare(password);
            verified = false;
        }
        if (!verified) {
            audit.recordIndependently((row.isPresent()
                    ? AuditEntry.customer(row.get().id(), "CUSTOMER_SIGN_IN_FAILED").resource("CUSTOMER_ACCOUNT",
                            row.get().id())
                    : AuditEntry.guest("CUSTOMER_SIGN_IN_FAILED").resource("CUSTOMER_ACCOUNT", null)).outcome(AuditOutcome.FAILURE).build());
            throw notVerified();
        }
        CustomerRow customer = row.get();
        throttle.succeeded(Throttle.Scope.SIGN_IN_SOURCE, source);
        throttle.succeeded(Throttle.Scope.CUSTOMER_SIGN_IN_ACCOUNT, email);
        if (encoder.upgradeEncoding(customer.passwordHash())) {
            updateHash(customer.id(), encoder.encode(password));
        }
        Instant now = clock.instant();
        var timeouts = properties.security().sessions();
        sessions.start(request, response, new CustomerPrincipal(customer.id(), now, now.plus(timeouts.customerAbsolute())),
                Set.of(), timeouts.customerIdle());
        audit.recordIndependently(AuditEntry.customer(customer.id(), "CUSTOMER_SIGNED_IN")
            .resource("CUSTOMER_ACCOUNT", customer.id()).build());
    }

    void signOut(HttpServletRequest request, HttpServletResponse response) {
        UUID id = CurrentPrincipal.customer().id();
        sessions.end(request, response);
        audit.recordIndependently(AuditEntry.customer(id, "CUSTOMER_SIGNED_OUT").resource("CUSTOMER_ACCOUNT", id)
            .build());
    }

    // ---- profile ---------------------------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public AccountView account() {
        return view(findById(CurrentPrincipal.customer().id()).orElseThrow(CustomerAccountService::notFound));
    }

    @Transactional
    public AccountView update(long expectedVersion, Map<String, Object> changes) {
        UUID id = CurrentPrincipal.customer().id();
        CustomerRow row = lock(id);
        Versions.check(expectedVersion, row.version());
        String fullName = row.fullName();
        String phone = row.phone();
        String locale = row.preferredLocale();
        Map<String, Object> previous = new LinkedHashMap<>();
        Map<String, Object> next = new LinkedHashMap<>();
        if (changes.containsKey("fullName")) {
            fullName = Texts.cleanOrNull((String) changes.get("fullName"));
            if (fullName == null || fullName.length() > 200) {
                throw field("fullName", fullName == null ? "REQUIRED" : "TOO_LONG");
            }
        }
        if (changes.containsKey("phone")) {
            phone = Phones.normalize("phone", (String) changes.get("phone"));
        }
        if (changes.containsKey("preferredLocale")) {
            locale = (String) changes.get("preferredLocale");
            if (!"km".equals(locale) && !"en".equals(locale)) {
                throw field("preferredLocale", "INVALID");
            }
        }
        if (!java.util.Objects.equals(fullName, row.fullName())) {
            previous.put("fullName", row.fullName());
            next.put("fullName", fullName);
        }
        if (!java.util.Objects.equals(phone, row.phone())) {
            previous.put("phone", row.phone() == null ? "" : row.phone());
            next.put("phone", phone == null ? "" : phone);
        }
        if (!locale.equals(row.preferredLocale())) {
            previous.put("preferredLocale", row.preferredLocale());
            next.put("preferredLocale", locale);
        }
        if (!next.isEmpty()) {
            jdbc.sql("""
                    update customer_account set full_name = :name, phone = :phone, preferred_locale = :locale,
                        updated_at = :now, version = version + 1 where id = :id""")
                .param("name", fullName).param("phone", phone).param("locale", locale)
                .param("now", Timestamp.from(clock.instant())).param("id", id).update();
            audit.record(AuditEntry.customer(id, "CUSTOMER_PROFILE_UPDATED").resource("CUSTOMER_ACCOUNT", id)
                .previous(previous).next(next).build());
        }
        return view(findById(id).orElseThrow());
    }

    /** EP-ACC-03: requires the current password; ends the customer's other sessions and rotates this one. */
    void changePassword(String currentInput, String newInput, HttpServletRequest request,
            HttpServletResponse response) {
        CustomerPrincipal principal = CurrentPrincipal.customer();
        CustomerRow row = findById(principal.id()).orElseThrow(CustomerAccountService::notFound);
        String current = PasswordPolicy.normalize(currentInput);
        // Task 20A (SR-08): guesses of the current password count against the same account limit as sign-in.
        throttle.begin(Throttle.Scope.CUSTOMER_SIGN_IN_ACCOUNT, row.email());
        if (policy.exceedsMaximum(current) || !encoder.matches(current, row.passwordHash())) {
            audit.recordIndependently(AuditEntry.customer(row.id(), "CUSTOMER_PASSWORD_CHANGE_FAILED")
                .outcome(AuditOutcome.FAILURE).resource("CUSTOMER_ACCOUNT", row.id()).build());
            throw new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.NOT_VERIFIED,
                    "The current password is not correct.",
                    Map.of("errors", List.of(Map.of("field", "currentPassword", "code", ProblemCodes.NOT_VERIFIED))));
        }
        throttle.succeeded(Throttle.Scope.CUSTOMER_SIGN_IN_ACCOUNT, row.email());
        String password = PasswordPolicy.normalize(newInput);
        policy.check("newPassword", password, row.email(), row.fullName());
        if (encoder.matches(password, row.passwordHash())) {
            throw field("newPassword", app.commerce.identity.IdentityCodes.PASSWORD_UNCHANGED);
        }
        String hash = encoder.encode(password);
        HttpSession session = request.getSession(false);
        String keep = session == null ? null : session.getId();
        transactions.executeWithoutResult(status -> {
            updateHash(row.id(), hash);
            int ended = registry.revoke(Realm.CUSTOMER, row.id(), keep);
            audit.record(AuditEntry.customer(row.id(), "CUSTOMER_PASSWORD_CHANGED").resource("CUSTOMER_ACCOUNT", row.id())
                .next(Map.of("otherSessionsEnded", ended)).build());
            notifyPasswordChanged(row);
        });
        sessions.upgrade(request, response, principal, Set.of(), properties.security().sessions().customerIdle());
    }

    // ---- recovery --------------------------------------------------------------------------------------------

    /** EP-AUT-04: always 202 when accepted; 503 while no delivery channel exists (nothing is pretended). */
    void requestRecovery(String emailInput, HttpServletRequest request) {
        if (!messages.emailAvailable()) {
            throw new ProblemException(HttpStatus.SERVICE_UNAVAILABLE, ProblemCodes.CHANNEL_NOT_CONFIGURED,
                    "Account recovery is not available yet. Contact the shop for help.");
        }
        String email = Texts.email(emailInput);
        throttle.count(Throttle.Scope.RECOVERY_SOURCE, ClientAddress.of(request));
        throttle.count(Throttle.Scope.RECOVERY_ACCOUNT, email);
        transactions.executeWithoutResult(status -> {
            Optional<CustomerRow> row = findByEmail(email).filter(CustomerRow::active);
            if (row.isEmpty()) {
                challenges.hashOnly(email);
                audit.record(AuditEntry.guest("CUSTOMER_RECOVERY_REQUESTED").resource("CUSTOMER_ACCOUNT", null)
                    .outcome(AuditOutcome.FAILURE).build());
                return;
            }
            CustomerRow customer = row.get();
            var validity = properties.credentials().recoveryValidity();
            Challenges.Issued issued = challenges.issue(RECOVERY, "CUSTOMER", customer.id(), validity);
            URI base = properties.links().storeBaseUrl();
            messages.queueEmail(new AccountMessages.Message("recovery:" + issued.id(), AccountMessages.Recipient.CUSTOMER,
                    customer.id(), RECOVERY, customer.preferredLocale(), customer.email(),
                    Map.of("linkBase", base + "/" + customer.preferredLocale() + "/account-recovery#token=",
                        "validMinutes", validity.toMinutes()),
                    issued.token(), issued.expiresAt()));
            audit.record(AuditEntry.customer(customer.id(), "CUSTOMER_RECOVERY_REQUESTED")
                .resource("CUSTOMER_ACCOUNT", customer.id()).next(Map.of("expiresAt", issued.expiresAt().toString()))
                .build());
        });
    }

    /** EP-AUT-05: sets a new password with a valid link token; ends every session of the account. */
    void completeRecovery(String token, String newInput, HttpServletRequest request) {
        String source = ClientAddress.of(request);
        throttle.begin(Throttle.Scope.RECOVERY_SOURCE, source);
        String password = PasswordPolicy.normalize(newInput);
        boolean done;
        try {
            done = Boolean.TRUE.equals(transactions.execute(status -> {
            Optional<Challenges.Open> open = challenges.lockOpen(RECOVERY, token);
            if (open.isEmpty()) {
                return false;
            }
            CustomerRow customer = lock(open.get().subjectId());
            if (!customer.active()) {
                return false;
            }
            policy.check("newPassword", password, customer.email(), customer.fullName());
            updateHash(customer.id(), encoder.encode(password));
            challenges.consume(open.get().id());
            int ended = registry.revoke(Realm.CUSTOMER, customer.id(), null);
            audit.record(AuditEntry.customer(customer.id(), "CUSTOMER_RECOVERY_COMPLETED")
                .resource("CUSTOMER_ACCOUNT", customer.id()).next(Map.of("sessionsEnded", ended)).build());
            notifyPasswordChanged(customer);
            return true;
            }));
        } catch (RuntimeException notAGuess) {
            // A refused new password (policy) is not a wrong link: give the reserved attempt back.
            throttle.succeeded(Throttle.Scope.RECOVERY_SOURCE, source);
            throw notAGuess;
        }
        if (done) {
            throttle.succeeded(Throttle.Scope.RECOVERY_SOURCE, source);
        } else {
            audit.recordIndependently(AuditEntry.guest("CUSTOMER_RECOVERY_FAILED").resource("VERIFICATION_CHALLENGE", null)
                .outcome(AuditOutcome.FAILURE).build());
            throw new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.NOT_VERIFIED,
                    "The link is not valid. It may have expired or been used already. Request a new one.");
        }
    }

    // ---- helpers ---------------------------------------------------------------------------------------------

    private void notifyPasswordChanged(CustomerRow customer) {
        if (messages.emailAvailable()) {
            messages.queueEmail(new AccountMessages.Message("password-changed:" + customer.id() + ":" + UUID.randomUUID(),
                    AccountMessages.Recipient.CUSTOMER, customer.id(), "CUSTOMER_PASSWORD_CHANGED",
                    customer.preferredLocale(), customer.email(), Map.of(), null, null));
        }
    }

    private String localeOf(UUID customerId) {
        return jdbc.sql("select preferred_locale from customer_account where id = :id").param("id", customerId)
            .query(String.class).single();
    }

    private void updateHash(UUID id, String hash) {
        jdbc.sql("update customer_account set password_hash = :hash, updated_at = :now, version = version + 1 where id = :id")
            .param("hash", hash).param("now", Timestamp.from(clock.instant())).param("id", id).update();
    }

    private Optional<CustomerRow> findByEmail(String email) {
        return jdbc.sql("select * from customer_account where email = :email").param("email", email)
            .query(CustomerAccountService::map).optional();
    }

    private Optional<CustomerRow> findById(UUID id) {
        return jdbc.sql("select * from customer_account where id = :id").param("id", id)
            .query(CustomerAccountService::map).optional();
    }

    private CustomerRow lock(UUID id) {
        return jdbc.sql("select * from customer_account where id = :id for update").param("id", id)
            .query(CustomerAccountService::map).optional().orElseThrow(CustomerAccountService::notFound);
    }

    private static CustomerRow map(java.sql.ResultSet rs, int n) throws java.sql.SQLException {
        Timestamp verified = rs.getTimestamp("contact_verified_at");
        return new CustomerRow(rs.getObject("id", UUID.class), rs.getString("email"), rs.getString("password_hash"),
                rs.getString("full_name"), rs.getString("phone"), rs.getString("preferred_locale"),
                rs.getString("status"), verified == null ? null : verified.toInstant(),
                rs.getTimestamp("created_at").toInstant(), rs.getLong("version"));
    }

    private static AccountView view(CustomerRow row) {
        return new AccountView(row.id(), row.email(), row.fullName(), row.phone(), row.preferredLocale(),
                row.contactVerifiedAt() != null, row.createdAt(), row.version());
    }

    static ProblemException notVerified() {
        return new ProblemException(HttpStatus.UNAUTHORIZED, ProblemCodes.NOT_VERIFIED,
                "The email address or password is not correct.");
    }

    static ProblemException field(String field, String code) {
        return new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.VALIDATION_FAILED,
                "The request contains invalid values.", Map.of("errors", List.of(Map.of("field", field, "code", code))));
    }

    private static ProblemException notFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, ProblemCodes.NOT_FOUND, "The account does not exist.");
    }
}
