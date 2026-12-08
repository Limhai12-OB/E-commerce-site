package app.commerce.identity.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.util.List;

import com.jayway.jsonpath.JsonPath;

import app.commerce.Browser;
import app.commerce.PostgresIntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;
import app.commerce.TestClock;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

/** Staff sign-in, second factor, credential setup, and realm separation (FR-STA-001, NFR-SEC-008, NFR-SEC-012). */
class StaffIdentityIT extends PostgresIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    @Autowired
    TestClock clock;

    static String code(String value) {
        return "{\"code\":\"" + value + "\"}";
    }

    Browser signIn(TestAccounts.Staff staff, String expectedStage) throws Exception {
        Browser browser = Browser.dashboard(mvc);
        browser.post("/api/v1/admin/auth/sessions", StaffLogin.credentials(staff.email(), TestAccounts.PASSWORD))
            .andExpect(status().isOk()).andExpect(jsonPath("$.stage").value(expectedStage));
        return browser;
    }

    @Test
    void staffWithoutSensitivePermissionsSignInWithThePasswordAlone() throws Exception {
        TestAccounts.Staff staff = accounts.staffWithoutSensitivePermissions();
        Browser browser = signIn(staff, "FULL");
        browser.get("/api/v1/admin/me").andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value(staff.email()))
            .andExpect(jsonPath("$.permissions").value(org.hamcrest.Matchers.hasItem("ORDER_VIEW")))
            .andExpect(jsonPath("$.secondFactor.required").value(false))
            .andExpect(jsonPath("$.session.idleTimeoutSeconds").value(900));
        browser.get("/api/v1/admin/staff").andExpect(status().isForbidden());
    }

    @Test
    void sensitiveStaffWithoutAFactorMustEnrolBeforeAnyPermissionApplies() throws Exception {
        TestAccounts.Staff admin = accounts.staff("ADMINISTRATOR");
        Browser browser = signIn(admin, "ENROLLMENT");
        browser.get("/api/v1/admin/staff").andExpect(status().isForbidden());
        browser.get("/api/v1/admin/me").andExpect(status().isOk()).andExpect(jsonPath("$.permissions").isEmpty())
            .andExpect(jsonPath("$.secondFactor.required").value(true));

        String enrollment = browser.post("/api/v1/admin/me/second-factor-enrollment").andExpect(status().isCreated())
            .andExpect(jsonPath("$.digits").value(6)).andExpect(jsonPath("$.periodSeconds").value(30))
            .andReturn().getResponse().getContentAsString();
        String uri = JsonPath.read(enrollment, "$.otpauthUri");
        assertThat(uri).startsWith("otpauth://totp/").contains("issuer=").contains("algorithm=SHA1");
        byte[] secret = TestAccounts.base32Decode(JsonPath.read(enrollment, "$.secret"));
        // Not active before confirmation.
        assertThat(jdbc.sql("select mfa_enrolled_at is null and mfa_secret_ciphertext is null from staff_account"
                + " where id = :id").param("id", admin.id()).query(Boolean.class).single()).isTrue();

        browser.post("/api/v1/admin/me/second-factor-enrollment/confirmation", code("000000"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("NOT_VERIFIED"));
        String before = browser.cookie(Browser.ADMIN_SESSION);
        String confirmed = browser.post("/api/v1/admin/me/second-factor-enrollment/confirmation",
                code(accounts.code(secret, clock.instant()))).andExpect(status().isOk())
            .andExpect(jsonPath("$.session.stage").value("FULL"))
            .andReturn().getResponse().getContentAsString();
        List<String> recoveryCodes = JsonPath.read(confirmed, "$.recoveryCodes");
        assertThat(recoveryCodes).hasSize(10).allMatch(c -> c.matches("[0-9A-Z]{5}-[0-9A-Z]{5}"));
        assertThat(browser.cookie(Browser.ADMIN_SESSION)).isNotEqualTo(before);
        browser.get("/api/v1/admin/staff").andExpect(status().isOk());
        // Replacing an active factor needs an approved reset.
        browser.post("/api/v1/admin/me/second-factor-enrollment").andExpect(status().isConflict());
        assertThat(accounts.auditActions(admin.id())).contains("SECOND_FACTOR_ENROLLMENT_STARTED",
            "SECOND_FACTOR_ENROLLED");
        // The secret is not in the audit record.
        assertThat(jdbc.sql("select count(*) from audit_record where new_values::text like :s")
            .param("s", "%" + JsonPath.read(enrollment, "$.secret") + "%").query(Integer.class).single()).isZero();
        // At rest the secret is encrypted (AES-256-GCM: nonce, ciphertext, tag), so neither its bytes nor its text
        // appear in the row; the recovery codes are stored only as Argon2id hashes.
        byte[] stored = jdbc.sql("select mfa_secret_ciphertext from staff_account where id = :id")
            .param("id", admin.id()).query(byte[].class).single();
        assertThat(stored.length).isGreaterThan(secret.length + 16);
        assertThat(java.util.HexFormat.of().formatHex(stored)).doesNotContain(java.util.HexFormat.of().formatHex(secret));
        assertThat(new String(stored, java.nio.charset.StandardCharsets.ISO_8859_1))
            .doesNotContain((String) JsonPath.read(enrollment, "$.secret"));
        List<String> hashes = jdbc.sql("select code_hash from staff_recovery_code where staff_id = :id")
            .param("id", admin.id()).query(String.class).list();
        assertThat(hashes).hasSize(10).allMatch(h -> h.contains("argon2id"))
            .noneMatch(h -> recoveryCodes.stream().anyMatch(c -> h.contains(c) || h.contains(c.replace("-", ""))));
    }

    @Test
    void enrolledStaffReceiveNoPermissionUntilTheSecondFactorSucceeds() throws Exception {
        TestAccounts.Staff admin = accounts.staff("ADMINISTRATOR");
        byte[] secret = accounts.enrollSecondFactor(admin.id());
        Browser browser = signIn(admin, "SECOND_FACTOR");
        browser.get("/api/v1/admin/staff").andExpect(status().isForbidden());
        browser.get("/api/v1/admin/me").andExpect(status().isForbidden());
        browser.get("/api/v1/admin/auth/session").andExpect(jsonPath("$.stage").value("SECOND_FACTOR"));
        browser.post("/api/v1/admin/auth/sessions/current/second-factor", code("123456"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("NOT_VERIFIED"));
        String before = browser.cookie(Browser.ADMIN_SESSION);
        browser.post("/api/v1/admin/auth/sessions/current/second-factor", code(accounts.nextCode(secret)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.stage").value("FULL"));
        assertThat(browser.cookie(Browser.ADMIN_SESSION)).isNotEqualTo(before);
        browser.get("/api/v1/admin/staff").andExpect(status().isOk());
    }

    @Test
    void aCodeIsAcceptedOnlyOnce() throws Exception {
        TestAccounts.Staff admin = accounts.staff("ADMINISTRATOR");
        byte[] secret = accounts.enrollSecondFactor(admin.id());
        String used = accounts.nextCode(secret);
        Browser first = signIn(admin, "SECOND_FACTOR");
        first.post("/api/v1/admin/auth/sessions/current/second-factor", code(used)).andExpect(status().isOk());
        Browser second = signIn(admin, "SECOND_FACTOR");
        second.post("/api/v1/admin/auth/sessions/current/second-factor", code(used))
            .andExpect(status().isBadRequest());
        second.post("/api/v1/admin/auth/sessions/current/second-factor", code(accounts.nextCode(secret)))
            .andExpect(status().isOk());
    }

    @Test
    void secondFactorAttemptsAreLimited() throws Exception {
        TestAccounts.Staff admin = accounts.staff("ADMINISTRATOR");
        byte[] secret = accounts.enrollSecondFactor(admin.id());
        Browser browser = signIn(admin, "SECOND_FACTOR");
        for (int i = 0; i < 5; i++) {
            browser.post("/api/v1/admin/auth/sessions/current/second-factor", code("00000" + i))
                .andExpect(status().isBadRequest());
        }
        browser.post("/api/v1/admin/auth/sessions/current/second-factor", code(accounts.code(secret, clock.instant())))
            .andExpect(status().isTooManyRequests());
    }

    @Test
    void thePendingSecondFactorStageExpires() throws Exception {
        TestAccounts.Staff admin = accounts.staff("ADMINISTRATOR");
        byte[] secret = accounts.enrollSecondFactor(admin.id());
        Browser browser = signIn(admin, "SECOND_FACTOR");
        clock.advance(Duration.ofMinutes(6));
        browser.post("/api/v1/admin/auth/sessions/current/second-factor", code(accounts.code(secret, clock.instant())))
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("SESSION_EXPIRED"));
    }

    @Test
    void recoveryCodesWorkOnceAndRegenerationReplacesThem() throws Exception {
        TestAccounts.Staff admin = accounts.staff("ADMINISTRATOR");
        Browser browser = signIn(admin, "ENROLLMENT");
        byte[] secret = TestAccounts.base32Decode(JsonPath.read(browser.post("/api/v1/admin/me/second-factor-enrollment")
            .andReturn().getResponse().getContentAsString(), "$.secret"));
        List<String> codes = JsonPath.read(browser.post("/api/v1/admin/me/second-factor-enrollment/confirmation",
                code(accounts.code(secret, clock.instant()))).andReturn().getResponse().getContentAsString(),
            "$.recoveryCodes");

        Browser withCode = signIn(admin, "SECOND_FACTOR");
        withCode.post("/api/v1/admin/auth/sessions/current/second-factor", code(codes.getFirst().toLowerCase()))
            .andExpect(status().isOk()).andExpect(jsonPath("$.stage").value("FULL"));
        withCode.get("/api/v1/admin/me").andExpect(jsonPath("$.secondFactor.remainingRecoveryCodes").value(9));
        signIn(admin, "SECOND_FACTOR").post("/api/v1/admin/auth/sessions/current/second-factor",
                code(codes.getFirst())).andExpect(status().isBadRequest());

        List<String> fresh = JsonPath.read(withCode.post("/api/v1/admin/me/recovery-codes",
                code(accounts.nextCode(secret))).andExpect(status().isOk()).andReturn().getResponse()
            .getContentAsString(), "$.recoveryCodes");
        assertThat(fresh).hasSize(10).doesNotContainAnyElementsOf(codes);
        signIn(admin, "SECOND_FACTOR").post("/api/v1/admin/auth/sessions/current/second-factor", code(codes.get(1)))
            .andExpect(status().isBadRequest());
        signIn(admin, "SECOND_FACTOR").post("/api/v1/admin/auth/sessions/current/second-factor", code(fresh.get(1)))
            .andExpect(status().isOk());
        assertThat(jdbc.sql("select count(*) from staff_recovery_code where staff_id = :id and code_hash like :c")
            .param("id", admin.id()).param("c", "%" + fresh.get(2).replace("-", "") + "%").query(Integer.class).single())
            .isZero();
    }

    @Test
    void gainingASensitivePermissionMidSessionRequiresTheSecondFactorFirst() throws Exception {
        TestAccounts.Staff staff = accounts.staffWithoutSensitivePermissions();
        Browser browser = signIn(staff, "FULL");
        browser.get("/api/v1/admin/me").andExpect(status().isOk());
        accounts.grant(staff.id(), "ADMINISTRATOR");
        browser.get("/api/v1/admin/staff").andExpect(status().isForbidden());
        browser.get("/api/v1/admin/auth/session").andExpect(jsonPath("$.stage").value("ENROLLMENT"));
    }

    @Test
    void disabledStaffCannotSignIn() throws Exception {
        TestAccounts.Staff staff = accounts.staff("ORDER_MANAGER");
        jdbc.sql("update staff_account set status = 'DISABLED' where id = :id").param("id", staff.id()).update();
        Browser.dashboard(mvc).post("/api/v1/admin/auth/sessions",
                StaffLogin.credentials(staff.email(), TestAccounts.PASSWORD))
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("NOT_VERIFIED"));
    }

    @Test
    void staffSignInFailuresRevealNothingAndAreDelayedPerAccountAndPerSource() throws Exception {
        TestAccounts.Staff staff = accounts.staff("ORDER_MANAGER");
        // A wrong password and an unknown address get the same answer (no account enumeration).
        String wrong = Browser.dashboard(mvc).post("/api/v1/admin/auth/sessions",
                StaffLogin.credentials(staff.email(), "not the right password"))
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("NOT_VERIFIED"))
            .andReturn().getResponse().getContentAsString();
        String unknown = Browser.dashboard(mvc).post("/api/v1/admin/auth/sessions",
                StaffLogin.credentials(TestAccounts.uniqueEmail("nobody"), "not the right password"))
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("NOT_VERIFIED"))
            .andReturn().getResponse().getContentAsString();
        assertThat(CustomerIdentityIT.strip(wrong)).isEqualTo(CustomerIdentityIT.strip(unknown));

        long blocksBefore = blockEvents("STAFF_SIGN_IN_ACCOUNT");
        // TGT-17 (proposed): after 5 consecutive failures the account waits, even with the right password and from
        // another source address.
        for (int i = 1; i < 5; i++) {
            Browser.dashboard(mvc).post("/api/v1/admin/auth/sessions",
                    StaffLogin.credentials(staff.email(), "wrong " + i)).andExpect(status().isUnauthorized());
        }
        Browser.dashboard(mvc).post("/api/v1/admin/auth/sessions",
                StaffLogin.credentials(staff.email(), TestAccounts.PASSWORD))
            .andExpect(status().isTooManyRequests()).andExpect(jsonPath("$.code").value("RATE_LIMITED"))
            .andExpect(header().exists("Retry-After"));
        // NFR-SEC-005: the block is recorded once as a security event, without the email address.
        assertThat(blockEvents("STAFF_SIGN_IN_ACCOUNT")).isEqualTo(blocksBefore + 1);
        assertThat(jdbc.sql("""
                select count(*) from audit_record where action = 'REQUEST_THROTTLE_BLOCKED'
                and (new_values::text ilike :email or coalesce(resource_id, '') ilike :email)""")
            .param("email", "%" + staff.email() + "%").query(Long.class).single()).isZero();

        // Per source: 20 failures in 10 minutes from one address, across accounts, delay that address.
        TestAccounts.Staff other = accounts.staff("ORDER_MANAGER");
        Browser source = Browser.dashboard(mvc);
        for (int i = 0; i < 20; i++) {
            source.post("/api/v1/admin/auth/sessions", StaffLogin.credentials(TestAccounts.uniqueEmail("s"), "wrong"));
        }
        source.post("/api/v1/admin/auth/sessions", StaffLogin.credentials(other.email(), TestAccounts.PASSWORD))
            .andExpect(status().isTooManyRequests());
    }

    long blockEvents(String scope) {
        return jdbc.sql("""
                select count(*) from audit_record where action = 'REQUEST_THROTTLE_BLOCKED' and resource_id = :scope
                and outcome = 'DENIED' and actor_type = 'SYSTEM'""")
            .param("scope", scope).query(Long.class).single();
    }

    @Test
    void customerAndStaffCredentialsBelongToSeparateRealms() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        Browser.dashboard(mvc).post("/api/v1/admin/auth/sessions",
                StaffLogin.credentials(customer.email(), TestAccounts.PASSWORD)).andExpect(status().isUnauthorized());
        TestAccounts.Staff staff = accounts.staff("ORDER_MANAGER");
        Browser.storefront(mvc).post("/api/v1/store/auth/sessions",
                StaffLogin.credentials(staff.email(), TestAccounts.PASSWORD)).andExpect(status().isUnauthorized());
        // The same address may hold an independent customer account.
        jdbc.sql("insert into customer_account (email, password_hash, full_name) values (:e,"
                + " (select password_hash from staff_account where id = :id), 'Also a customer')")
            .param("e", staff.email()).param("id", staff.id()).update();
        Browser.storefront(mvc).post("/api/v1/store/auth/sessions",
                StaffLogin.credentials(staff.email(), TestAccounts.PASSWORD)).andExpect(status().isNoContent());
    }

    @Test
    void oneBrowserKeepsSeparateCustomerAndStaffSessions() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        TestAccounts.Staff staff = accounts.staff("ORDER_MANAGER");
        Browser browser = Browser.storefront(mvc);
        browser.post("/api/v1/store/auth/sessions", StaffLogin.credentials(customer.email(), TestAccounts.PASSWORD))
            .andExpect(status().isNoContent());
        browser.origin(ADMIN_ORIGIN).post("/api/v1/admin/auth/sessions",
                StaffLogin.credentials(staff.email(), TestAccounts.PASSWORD)).andExpect(status().isOk());
        assertThat(browser.cookie(Browser.STORE_SESSION)).isNotEqualTo(browser.cookie(Browser.ADMIN_SESSION));
        browser.delete("/api/v1/admin/auth/sessions/current").andExpect(status().isNoContent());
        browser.get("/api/v1/admin/me").andExpect(status().isUnauthorized());
        browser.get("/api/v1/store/account").andExpect(status().isOk());

        // A customer session presented to the staff API is not a staff session.
        Browser forged = Browser.dashboard(mvc);
        forged.setCookie(Browser.ADMIN_SESSION, browser.cookie(Browser.STORE_SESSION));
        forged.get("/api/v1/admin/me").andExpect(status().isUnauthorized());
    }

    @Test
    void credentialSetupLinksAreSingleUseAndReplacedByNewOnes() throws Exception {
        StaffLogin.Signed admin = StaffLogin.signedIn(mvc, accounts, "ADMINISTRATOR");
        String email = TestAccounts.uniqueEmail("new-staff");
        String created = admin.browser().perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .post("/api/v1/admin/staff").header("Idempotency-Key", java.util.UUID.randomUUID().toString())
                .contentType("application/json").content("{\"email\":\"" + email + "\",\"fullName\":\"Keo Malis\"}"))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(created, "$.staff.id");
        String url = JsonPath.read(created, "$.setupLink.url");
        assertThat(url).startsWith(ADMIN_ORIGIN + "/admin/credential-setup#token=");
        String token = url.substring(url.indexOf("#token=") + 7);

        Browser.dashboard(mvc).post("/api/v1/admin/auth/sessions", StaffLogin.credentials(email, "anything at all 1"))
            .andExpect(status().isUnauthorized());
        Browser.dashboard(mvc).post("/api/v1/admin/auth/credential-setups",
                "{\"token\":\"" + token + "\",\"password\":\"short\"}")
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors[0].code").value("PASSWORD_TOO_SHORT"));

        // An administrator-issued replacement retires the first link.
        String reissued = JsonPath.read(admin.browser().post("/api/v1/admin/staff/" + id + "/credential-setups",
                "{\"reason\":\"Lost the first link\"}").andExpect(status().isCreated()).andReturn().getResponse()
            .getContentAsString(), "$.url");
        String newToken = reissued.substring(reissued.indexOf("#token=") + 7);
        Browser.dashboard(mvc).post("/api/v1/admin/auth/credential-setups",
                "{\"token\":\"" + token + "\",\"password\":\"" + TestAccounts.PASSWORD + "\"}")
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("NOT_VERIFIED"));
        Browser.dashboard(mvc).post("/api/v1/admin/auth/credential-setups",
                "{\"token\":\"" + newToken + "\",\"password\":\"" + TestAccounts.PASSWORD + "\"}")
            .andExpect(status().isNoContent());
        Browser.dashboard(mvc).post("/api/v1/admin/auth/credential-setups",
                "{\"token\":\"" + newToken + "\",\"password\":\"another password entirely\"}")
            .andExpect(status().isBadRequest());
        Browser.dashboard(mvc).post("/api/v1/admin/auth/sessions", StaffLogin.credentials(email, TestAccounts.PASSWORD))
            .andExpect(status().isOk()).andExpect(jsonPath("$.stage").value("FULL"));
        assertThat(jdbc.sql("select count(*) from audit_record where new_values::text like :t or reason like :t")
            .param("t", "%" + newToken + "%").query(Integer.class).single()).isZero();
    }

    @Test
    void staffPasswordChangeEndsOtherSessions() throws Exception {
        TestAccounts.Staff staff = accounts.staffWithoutSensitivePermissions();
        Browser one = signIn(staff, "FULL");
        Browser two = signIn(staff, "FULL");
        one.post("/api/v1/admin/me/password", """
                {"currentPassword":"%s","newPassword":"a completely different passphrase"}"""
                .formatted(TestAccounts.PASSWORD)).andExpect(status().isNoContent());
        one.get("/api/v1/admin/me").andExpect(status().isOk());
        two.get("/api/v1/admin/me").andExpect(status().isUnauthorized());
    }
}
