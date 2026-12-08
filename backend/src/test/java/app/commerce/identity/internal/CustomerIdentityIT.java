package app.commerce.identity.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import app.commerce.Browser;
import app.commerce.PostgresIntegrationTest;
import app.commerce.TestAccounts;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

/** Customer registration, sign-in, sign-out, profile, and password change (FR-ACC-001 to FR-ACC-005). */
class CustomerIdentityIT extends PostgresIntegrationTest {

    static final String PASSWORD = "a long and unusual passphrase 7";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    static String registration(String email, String password) {
        return """
                {"email":"%s","password":"%s","fullName":"Sok Dara","phone":"012 345 678","preferredLocale":"km"}"""
            .formatted(email, password);
    }

    static String credentials(String email, String password) {
        return """
                {"email":"%s","password":"%s"}""".formatted(email, password);
    }

    @Test
    void registrationCreatesAnAccountWithAnArgon2idHashAndNoSession() throws Exception {
        String email = TestAccounts.uniqueEmail("New.Customer").replace("new", "New");
        Browser browser = Browser.storefront(mvc);
        browser.post("/api/v1/store/auth/registrations", registration(email, PASSWORD))
            .andExpect(status().isAccepted());

        var row = jdbc.sql("select email::text, password_hash, phone, status, preferred_locale from customer_account"
                + " where email = cast(:email as citext)").param("email", email).query((rs, n) -> List.of(rs.getString(1),
                    rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5))).single();
        assertThat(row.get(0)).isEqualTo(email.toLowerCase(java.util.Locale.ROOT));
        assertThat(row.get(1)).startsWith("{argon2}$argon2id$v=19$m=19456,t=2,p=1$").doesNotContain(PASSWORD);
        assertThat(row.get(2)).isEqualTo("+85512345678");
        assertThat(row.get(3)).isEqualTo("ACTIVE");
        assertThat(row.get(4)).isEqualTo("km");
        assertThat(browser.cookie(Browser.STORE_SESSION)).isNull();
        assertThat(jdbc.sql("select count(*) from audit_record where action = 'CUSTOMER_REGISTERED'"
                + " and resource_id = (select id::text from customer_account where email = cast(:email as citext))")
            .param("email", email).query(Integer.class).single()).isEqualTo(1);
    }

    @Test
    void duplicateRegistrationAnswersExactlyLikeANewOneAndCreatesNothing() throws Exception {
        TestAccounts.Customer existing = accounts.customer();
        String first = Browser.storefront(mvc)
            .post("/api/v1/store/auth/registrations", registration(existing.email().toUpperCase(), PASSWORD))
            .andExpect(status().isAccepted()).andReturn().getResponse().getContentAsString();
        String fresh = Browser.storefront(mvc)
            .post("/api/v1/store/auth/registrations", registration(TestAccounts.uniqueEmail("fresh"), PASSWORD))
            .andExpect(status().isAccepted()).andReturn().getResponse().getContentAsString();
        assertThat(first).isEqualTo(fresh).isEmpty();
        assertThat(jdbc.sql("select count(*) from customer_account where email = :email").param("email",
                existing.email()).query(Integer.class).single()).isEqualTo(1);
        // The existing password still works: nothing about the account changed.
        Browser.storefront(mvc).post("/api/v1/store/auth/sessions",
                credentials(existing.email(), TestAccounts.PASSWORD)).andExpect(status().isNoContent());
    }

    @Test
    void concurrentRegistrationsOfOneAddressCreateOneAccount() throws Exception {
        String email = TestAccounts.uniqueEmail("race");
        int attempts = 6;
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(attempts);
        try {
            List<Future<Integer>> results = new ArrayList<>();
            for (int i = 0; i < attempts; i++) {
                Callable<Integer> task = () -> {
                    start.await();
                    return Browser.storefront(mvc).post("/api/v1/store/auth/registrations",
                            registration(email, PASSWORD)).andReturn().getResponse().getStatus();
                };
                results.add(pool.submit(task));
            }
            start.countDown();
            for (Future<Integer> result : results) {
                assertThat(result.get()).isEqualTo(202);
            }
        } finally {
            pool.shutdownNow();
        }
        assertThat(jdbc.sql("select count(*) from customer_account where email = :email").param("email", email)
            .query(Integer.class).single()).isEqualTo(1);
    }

    @Test
    void invalidRegistrationsAreRefusedWithFieldErrors() throws Exception {
        Browser browser = Browser.storefront(mvc);
        browser.post("/api/v1/store/auth/registrations", registration("not-an-email", PASSWORD))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
            .andExpect(jsonPath("$.errors[0].field").value("email"));
        browser.post("/api/v1/store/auth/registrations", """
                {"email":"%s","password":"%s","fullName":"A","preferredLocale":"fr"}"""
                .formatted(TestAccounts.uniqueEmail("x"), PASSWORD))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors[0].field").value("preferredLocale"));
        browser.post("/api/v1/store/auth/registrations", """
                {"email":"%s","password":"%s","fullName":"A","preferredLocale":"km","isAdmin":true}"""
                .formatted(TestAccounts.uniqueEmail("x"), PASSWORD))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
        browser.post("/api/v1/store/auth/registrations", """
                {"email":"%s","password":"%s","fullName":"A","phone":"+1 555 0100","preferredLocale":"km"}"""
                .formatted(TestAccounts.uniqueEmail("x"), PASSWORD))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors[0].code").value("PHONE_INVALID"));
    }

    @Test
    void passwordRulesAreEnforcedWithoutCompositionRulesOrTruncation() throws Exception {
        Browser browser = Browser.storefront(mvc);
        String email = TestAccounts.uniqueEmail("rules");
        expectPasswordError(browser, email, "short phrase 1", "PASSWORD_TOO_SHORT");
        expectPasswordError(browser, email, "x".repeat(10) + "y".repeat(247), "PASSWORD_TOO_LONG");
        expectPasswordError(browser, email, "passwordpassword", "PASSWORD_TOO_COMMON");
        expectPasswordError(browser, email, "Password Password", "PASSWORD_TOO_COMMON");
        expectPasswordError(browser, email, "aaaaaaaaaaaaaaaaaaaa", "PASSWORD_TOO_COMMON");
        expectPasswordError(browser, email, "123456789012345678", "PASSWORD_TOO_COMMON");
        expectPasswordError(browser, email, email + "1", "PASSWORD_CONTAINS_ACCOUNT_DETAILS");
        // No composition rules: lower-case words only, and Khmer text, are accepted; 256 code points is the maximum.
        browser.post("/api/v1/store/auth/registrations", registration(TestAccounts.uniqueEmail("ok"),
                "river lantern cobalt meadow")).andExpect(status().isAccepted());
        browser.post("/api/v1/store/auth/registrations", registration(TestAccounts.uniqueEmail("km"),
                "ពាក្យសម្ងាត់វែងណាស់សម្រាប់តេស្ត")).andExpect(status().isAccepted());
        String longest = "z".repeat(128) + "q".repeat(127) + "!";
        String email256 = TestAccounts.uniqueEmail("long");
        browser.post("/api/v1/store/auth/registrations", registration(email256, longest))
            .andExpect(status().isAccepted());
        Browser.storefront(mvc).post("/api/v1/store/auth/sessions", credentials(email256, longest))
            .andExpect(status().isNoContent());
        Browser.storefront(mvc).post("/api/v1/store/auth/sessions", credentials(email256, longest.substring(0, 255)))
            .andExpect(status().isUnauthorized());
    }

    private void expectPasswordError(Browser browser, String email, String password, String code) throws Exception {
        browser.post("/api/v1/store/auth/registrations", registration(email, password))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors[0].field").value("password"))
            .andExpect(jsonPath("$.errors[0].code").value(code));
    }

    @Test
    void signInStartsANewServerSessionAndRotatesTheCsrfToken() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        Browser browser = Browser.storefront(mvc);
        browser.get("/api/v1/store/session").andExpect(jsonPath("$.authenticated").value(false));
        String csrfBefore = browser.cookie(Browser.STORE_CSRF);
        // A session identifier planted by an attacker is never adopted (session fixation, NFR-SEC-009).
        browser.setCookie(Browser.STORE_SESSION, "planted-session-identifier");
        browser.post("/api/v1/store/auth/sessions", credentials(customer.email(), TestAccounts.PASSWORD))
            .andExpect(status().isNoContent());
        assertThat(browser.cookie(Browser.STORE_SESSION)).isNotNull().isNotEqualTo("planted-session-identifier");
        assertThat(browser.cookie(Browser.STORE_CSRF)).isNotNull().isNotEqualTo(csrfBefore);
        browser.get("/api/v1/store/session").andExpect(jsonPath("$.authenticated").value(true))
            .andExpect(jsonPath("$.customer.id").value(customer.id().toString()))
            .andExpect(jsonPath("$.idleTimeoutSeconds").value(3600));
        browser.get("/api/v1/store/account").andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value(customer.email()))
            .andExpect(jsonPath("$.passwordHash").doesNotExist())
            .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")));
        assertThat(jdbc.sql("select principal_name from spring_session where principal_name = :name")
            .param("name", "customer:" + customer.id()).query(String.class).list()).hasSize(1);
    }

    @Test
    void wrongPasswordAndUnknownAddressFailIdentically() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        String wrong = Browser.storefront(mvc)
            .post("/api/v1/store/auth/sessions", credentials(customer.email(), "not the right password"))
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("NOT_VERIFIED"))
            .andReturn().getResponse().getContentAsString();
        String unknown = Browser.storefront(mvc)
            .post("/api/v1/store/auth/sessions", credentials(TestAccounts.uniqueEmail("nobody"), "whatever it is"))
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("NOT_VERIFIED"))
            .andReturn().getResponse().getContentAsString();
        assertThat(strip(wrong)).isEqualTo(strip(unknown));
    }

    /** Removes the per-request members (instance and correlation identifier). */
    static String strip(String problem) {
        return problem.replaceAll("\"(instance|correlationId)\":\"[^\"]*\"", "");
    }

    @Test
    void disabledAndClosedAccountsCannotSignIn() throws Exception {
        for (String state : List.of("DISABLED", "CLOSED")) {
            TestAccounts.Customer customer = accounts.customer(state);
            Browser browser = Browser.storefront(mvc);
            browser.post("/api/v1/store/auth/sessions", credentials(customer.email(), TestAccounts.PASSWORD))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("NOT_VERIFIED"));
            assertThat(browser.cookie(Browser.STORE_SESSION)).isNull();
        }
    }

    @Test
    void disablingAnAccountEndsItsSessionAtTheNextRequest() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        Browser browser = signedIn(customer);
        browser.get("/api/v1/store/account").andExpect(status().isOk());
        jdbc.sql("update customer_account set status = 'DISABLED' where id = :id").param("id", customer.id()).update();
        browser.get("/api/v1/store/account").andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("SESSION_EXPIRED"));
    }

    @Test
    void signOutDeletesTheServerSessionSoTheOldCookieNoLongerWorks() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        Browser browser = signedIn(customer);
        String sessionCookie = browser.cookie(Browser.STORE_SESSION);
        browser.delete("/api/v1/store/auth/sessions/current").andExpect(status().isNoContent());
        assertThat(browser.cookie(Browser.STORE_SESSION)).isNull();
        Browser replay = Browser.storefront(mvc);
        replay.setCookie(Browser.STORE_SESSION, sessionCookie);
        replay.get("/api/v1/store/account").andExpect(status().isUnauthorized());
        assertThat(jdbc.sql("select count(*) from spring_session where principal_name = :n")
            .param("n", "customer:" + customer.id()).query(Integer.class).single()).isZero();
    }

    @Test
    void profileUpdateIsVersionedValidatedAndAudited() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        Browser browser = signedIn(customer);
        String etag = browser.get("/api/v1/store/account").andReturn().getResponse().getHeader("ETag");
        browser.patch("/api/v1/store/account", null, "{\"fullName\":\"Chan Sopheap\"}")
            .andExpect(status().isPreconditionRequired());
        browser.patch("/api/v1/store/account", etag, "{\"email\":\"other@example.test\"}")
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors[0].code").value("NOT_EDITABLE"));
        browser.patch("/api/v1/store/account", etag,
                "{\"fullName\":\" Chan Sopheap \",\"phone\":\"+855 97 123 4567\",\"preferredLocale\":\"en\"}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.fullName").value("Chan Sopheap"))
            .andExpect(jsonPath("$.phone").value("+855971234567")).andExpect(jsonPath("$.preferredLocale").value("en"));
        browser.patch("/api/v1/store/account", etag, "{\"fullName\":\"Stale\"}")
            .andExpect(status().isPreconditionFailed()).andExpect(jsonPath("$.code").value("VERSION_CONFLICT"));
        assertThat(accounts.auditActions(customer.id())).contains("CUSTOMER_PROFILE_UPDATED");
    }

    @Test
    void passwordChangeNeedsTheCurrentPasswordAndEndsOtherSessions() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        Browser phone = signedIn(customer);
        Browser laptop = signedIn(customer);
        String laptopSession = laptop.cookie(Browser.STORE_SESSION);
        laptop.post("/api/v1/store/account/password", """
                {"currentPassword":"wrong current password","newPassword":"%s"}""".formatted(PASSWORD))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("NOT_VERIFIED"));
        laptop.post("/api/v1/store/account/password", """
                {"currentPassword":"%s","newPassword":"%s"}""".formatted(TestAccounts.PASSWORD, TestAccounts.PASSWORD))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors[0].code").value("PASSWORD_UNCHANGED"));
        laptop.post("/api/v1/store/account/password", """
                {"currentPassword":"%s","newPassword":"%s"}""".formatted(TestAccounts.PASSWORD, PASSWORD))
            .andExpect(status().isNoContent());
        assertThat(laptop.cookie(Browser.STORE_SESSION)).isNotEqualTo(laptopSession);
        laptop.get("/api/v1/store/account").andExpect(status().isOk());
        phone.get("/api/v1/store/account").andExpect(status().isUnauthorized());
        Browser.storefront(mvc).post("/api/v1/store/auth/sessions", credentials(customer.email(), TestAccounts.PASSWORD))
            .andExpect(status().isUnauthorized());
        Browser.storefront(mvc).post("/api/v1/store/auth/sessions", credentials(customer.email(), PASSWORD))
            .andExpect(status().isNoContent());
        assertThat(jdbc.sql("select count(*) from audit_record where action = 'CUSTOMER_PASSWORD_CHANGED'"
                + " and resource_id = :id and new_values::text not like :pw").param("id", customer.id().toString())
            .param("pw", "%" + PASSWORD + "%").query(Integer.class).single()).isEqualTo(1);
    }

    @Test
    void recoveryIsUnavailableWithoutADeliveryChannel() throws Exception {
        Browser.storefront(mvc).post("/api/v1/store/auth/recovery-requests",
                "{\"email\":\"" + accounts.customer().email() + "\"}")
            .andExpect(status().isServiceUnavailable()).andExpect(jsonPath("$.code").value("CHANNEL_NOT_CONFIGURED"));
    }

    @Test
    void repeatedSignInFailuresAreDelayedPerAccountAndPerSource() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        for (int i = 0; i < 5; i++) {
            Browser.storefront(mvc).post("/api/v1/store/auth/sessions", credentials(customer.email(), "wrong " + i))
                .andExpect(status().isUnauthorized());
        }
        // TGT-17: the sixth attempt, even with the right password and from another source, waits.
        Browser.storefront(mvc).post("/api/v1/store/auth/sessions", credentials(customer.email(), TestAccounts.PASSWORD))
            .andExpect(status().isTooManyRequests()).andExpect(jsonPath("$.code").value("RATE_LIMITED"))
            .andExpect(header().exists("Retry-After"));
        // An unknown address is treated the same way, so the delay does not reveal whether an account exists.
        String unknown = TestAccounts.uniqueEmail("unknown");
        for (int i = 0; i < 5; i++) {
            Browser.storefront(mvc).post("/api/v1/store/auth/sessions", credentials(unknown, "wrong " + i));
        }
        Browser.storefront(mvc).post("/api/v1/store/auth/sessions", credentials(unknown, "wrong"))
            .andExpect(status().isTooManyRequests());
        // Per source: 20 failures in 10 minutes from one address, across accounts.
        Browser source = Browser.storefront(mvc);
        for (int i = 0; i < 20; i++) {
            source.post("/api/v1/store/auth/sessions", credentials(TestAccounts.uniqueEmail("s"), "wrong"));
        }
        source.post("/api/v1/store/auth/sessions", credentials(accounts.customer().email(), TestAccounts.PASSWORD))
            .andExpect(status().isTooManyRequests());
    }

    /**
     * Task 20A (SR-03): attempts are reserved before the password is checked, so a burst of concurrent guesses cannot
     * all pass the limit check before the first failures are counted. Each request comes from its own address.
     */
    @Test
    void concurrentWrongPasswordsCannotExceedTheAccountLimit() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        int attempts = 12;
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(attempts);
        List<Integer> statuses = new ArrayList<>();
        try {
            List<Future<Integer>> results = new ArrayList<>();
            for (int i = 0; i < attempts; i++) {
                String guess = "wrong guess " + i;
                Callable<Integer> task = () -> {
                    Browser browser = Browser.storefront(mvc);
                    start.await();
                    return browser.post("/api/v1/store/auth/sessions", credentials(customer.email(), guess))
                        .andReturn().getResponse().getStatus();
                };
                results.add(pool.submit(task));
            }
            start.countDown();
            for (Future<Integer> result : results) {
                statuses.add(result.get());
            }
        } finally {
            pool.shutdownNow();
        }
        assertThat(statuses).containsOnly(401, 429);
        assertThat(statuses.stream().filter(s -> s == 401).count()).isLessThanOrEqualTo(5);
        // The account stays blocked: the right password now waits as well.
        Browser.storefront(mvc).post("/api/v1/store/auth/sessions", credentials(customer.email(), TestAccounts.PASSWORD))
            .andExpect(status().isTooManyRequests());
    }

    Browser signedIn(TestAccounts.Customer customer) throws Exception {
        Browser browser = Browser.storefront(mvc);
        browser.post("/api/v1/store/auth/sessions", credentials(customer.email(), TestAccounts.PASSWORD))
            .andExpect(status().isNoContent());
        return browser;
    }
}
