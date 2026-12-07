package app.commerce.identity.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.commerce.Browser;
import app.commerce.MailpitIntegrationTest;
import app.commerce.TestAccounts;
import app.commerce.TestClock;
import app.commerce.notification.internal.OutboxTestAccess;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Account recovery end to end with the local delivery adapter and a real Mailpit (FR-ACC-004, TGT-19): the link
 * arrives by email, works once, expires, and ends every session.
 */
class CustomerRecoveryIT extends MailpitIntegrationTest {

    static final Pattern LINK = Pattern.compile("https://shop\\.example\\.test/(km|en)/account-recovery#token=([A-Za-z0-9_-]{43})");
    static final String NEW_PASSWORD = "freshly chosen recovery phrase";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    @Autowired
    TestClock clock;

    @Autowired
    ApplicationContext context;

    String requestAndReceiveToken(TestAccounts.Customer customer) throws Exception {
        Browser.storefront(mvc).post("/api/v1/store/auth/recovery-requests", "{\"email\":\"" + customer.email() + "\"}")
            .andExpect(status().isAccepted());
        OutboxTestAccess.deliverNow(context);
        List<String> messages = messagesTo(customer.email());
        assertThat(messages).isNotEmpty();
        Matcher matcher = LINK.matcher(messages.getFirst());
        assertThat(matcher.find()).as("recovery link in %s", messages.getFirst()).isTrue();
        return matcher.group(2);
    }

    static String completion(String token, String password) {
        return """
                {"token":"%s","newPassword":"%s"}""".formatted(token, password);
    }

    @Test
    void recoveryLinkArrivesWorksOnceAndEndsAllSessions() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        Browser signedIn = Browser.storefront(mvc);
        signedIn.post("/api/v1/store/auth/sessions", CustomerIdentityIT.credentials(customer.email(), TestAccounts.PASSWORD))
            .andExpect(status().isNoContent());

        String token = requestAndReceiveToken(customer);
        // The token is stored only as a keyed hash, and the queued secret is erased once sent.
        assertThat(jdbc.sql("select count(*) from verification_challenge where encode(secret_hmac, 'escape') like :t")
            .param("t", "%" + token + "%").query(Integer.class).single()).isZero();
        assertThat(jdbc.sql("select count(*) from notification where customer_id = :id and secret_ciphertext is not null")
            .param("id", customer.id()).query(Integer.class).single()).isZero();

        Browser.storefront(mvc).post("/api/v1/store/auth/recovery-completions", completion(token, NEW_PASSWORD))
            .andExpect(status().isNoContent());
        signedIn.get("/api/v1/store/account").andExpect(status().isUnauthorized());
        Browser.storefront(mvc).post("/api/v1/store/auth/sessions",
                CustomerIdentityIT.credentials(customer.email(), TestAccounts.PASSWORD)).andExpect(status().isUnauthorized());
        Browser.storefront(mvc).post("/api/v1/store/auth/sessions",
                CustomerIdentityIT.credentials(customer.email(), NEW_PASSWORD)).andExpect(status().isNoContent());

        // Replay of a used link.
        Browser.storefront(mvc).post("/api/v1/store/auth/recovery-completions", completion(token, "another new phrase 99"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("NOT_VERIFIED"));
        assertThat(accounts.auditActions(customer.id())).contains("CUSTOMER_RECOVERY_REQUESTED",
            "CUSTOMER_RECOVERY_COMPLETED");
    }

    @Test
    void anExpiredLinkIsRefused() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        String token = requestAndReceiveToken(customer);
        clock.advance(Duration.ofMinutes(31));
        Browser.storefront(mvc).post("/api/v1/store/auth/recovery-completions", completion(token, NEW_PASSWORD))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("NOT_VERIFIED"));
    }

    @Test
    void aNewRequestRetiresTheEarlierLink() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        String first = requestAndReceiveToken(customer);
        String second = requestAndReceiveToken(customer);
        assertThat(second).isNotEqualTo(first);
        Browser.storefront(mvc).post("/api/v1/store/auth/recovery-completions", completion(first, NEW_PASSWORD))
            .andExpect(status().isBadRequest());
        Browser.storefront(mvc).post("/api/v1/store/auth/recovery-completions", completion(second, NEW_PASSWORD))
            .andExpect(status().isNoContent());
    }

    @Test
    void aRefusedPasswordDoesNotUseUpTheLink() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        String token = requestAndReceiveToken(customer);
        Browser.storefront(mvc).post("/api/v1/store/auth/recovery-completions", completion(token, "too short"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors[0].code").value("PASSWORD_TOO_SHORT"));
        Browser.storefront(mvc).post("/api/v1/store/auth/recovery-completions", completion(token, NEW_PASSWORD))
            .andExpect(status().isNoContent());
    }

    @Test
    void requestsForUnknownAddressesLookTheSameAndSendNothing() throws Exception {
        String unknown = TestAccounts.uniqueEmail("unknown");
        Browser.storefront(mvc).post("/api/v1/store/auth/recovery-requests", "{\"email\":\"" + unknown + "\"}")
            .andExpect(status().isAccepted());
        OutboxTestAccess.deliverNow(context);
        assertThat(messagesTo(unknown)).isEmpty();
        TestAccounts.Customer disabled = accounts.customer("DISABLED");
        Browser.storefront(mvc).post("/api/v1/store/auth/recovery-requests", "{\"email\":\"" + disabled.email() + "\"}")
            .andExpect(status().isAccepted());
        OutboxTestAccess.deliverNow(context);
        assertThat(messagesTo(disabled.email())).isEmpty();
    }

    @Test
    void recoveryRequestsAreLimitedPerAddress() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        for (int i = 0; i < 3; i++) {
            Browser.storefront(mvc).post("/api/v1/store/auth/recovery-requests",
                    "{\"email\":\"" + customer.email() + "\"}").andExpect(status().isAccepted());
        }
        Browser.storefront(mvc).post("/api/v1/store/auth/recovery-requests", "{\"email\":\"" + customer.email() + "\"}")
            .andExpect(status().isTooManyRequests());
    }

    @Test
    void guessedOrMalformedTokensAreRefusedNeutrally() throws Exception {
        Browser browser = Browser.storefront(mvc);
        browser.post("/api/v1/store/auth/recovery-completions", completion("A".repeat(43), NEW_PASSWORD))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("NOT_VERIFIED"));
        browser.post("/api/v1/store/auth/recovery-completions", completion("short", NEW_PASSWORD))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("NOT_VERIFIED"));
    }

    @Test
    void duplicateRegistrationNotifiesTheAddressHolderInTheirLanguage() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        jdbc.sql("update customer_account set preferred_locale = 'en' where id = :id").param("id", customer.id()).update();
        Browser.storefront(mvc).post("/api/v1/store/auth/registrations",
                CustomerIdentityIT.registration(customer.email(), "a perfectly fine passphrase"))
            .andExpect(status().isAccepted());
        OutboxTestAccess.deliverNow(context);
        assertThat(messagesTo(customer.email())).singleElement().asString().contains("already has an account");
    }
}
