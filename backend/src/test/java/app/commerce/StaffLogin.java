package app.commerce;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;

import org.springframework.test.web.servlet.MockMvc;

/** Signs staff in through the real endpoints, including the second factor. */
public final class StaffLogin {

    private StaffLogin() {
    }

    public static String credentials(String email, String password) {
        return """
                {"email":"%s","password":"%s"}""".formatted(email, password);
    }

    /** A dashboard browser with a full staff session; {@code secret} is the TOTP secret, or null when not enrolled. */
    public static Browser full(MockMvc mvc, TestAccounts accounts, TestAccounts.Staff staff, byte[] secret)
            throws Exception {
        Browser browser = Browser.dashboard(mvc);
        String stage = JsonPath.read(browser.post("/api/v1/admin/auth/sessions",
                credentials(staff.email(), TestAccounts.PASSWORD)).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString(), "$.stage");
        if ("SECOND_FACTOR".equals(stage)) {
            browser.post("/api/v1/admin/auth/sessions/current/second-factor",
                    "{\"code\":\"" + accounts.nextCode(secret) + "\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.stage").value("FULL"));
        } else if (!"FULL".equals(stage)) {
            throw new IllegalStateException("Unexpected stage " + stage);
        }
        return browser;
    }

    /** A staff member with the given roles and an enrolled second factor, signed in fully. */
    public static Signed signedIn(MockMvc mvc, TestAccounts accounts, String... roles) throws Exception {
        TestAccounts.Staff staff = accounts.staff(roles);
        byte[] secret = accounts.enrollSecondFactor(staff.id());
        return new Signed(staff, secret, full(mvc, accounts, staff, secret));
    }

    public record Signed(TestAccounts.Staff staff, byte[] secret, Browser browser) {
    }
}
