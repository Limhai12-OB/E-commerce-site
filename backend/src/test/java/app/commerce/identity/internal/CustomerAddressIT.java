package app.commerce.identity.internal;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import app.commerce.Browser;
import app.commerce.CatalogFixture;
import app.commerce.PostgresIntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

/** Saved delivery addresses of registered customers (FR-CHK-006, Task 16A). */
class CustomerAddressIT extends PostgresIntegrationTest {

    static final String PATH = "/api/v1/store/account/addresses";

    @Autowired
    MockMvc mvc;

    @Autowired
    TestAccounts accounts;

    Browser signedIn() throws Exception {
        TestAccounts.Customer c = accounts.customer();
        Browser b = Browser.storefront(mvc);
        b.post("/api/v1/store/auth/sessions", StaffLogin.credentials(c.email(), TestAccounts.PASSWORD))
            .andExpect(status().is2xxSuccessful());
        return b;
    }

    static String address(String line) {
        return """
                {"label":"Home","recipientName":"Sok Dara","recipientPhone":"012 345 678","addressLine":"%s",
                 "district":"Tuol Kouk","province":"Phnom Penh"}""".formatted(line);
    }

    @Test
    void customersManageTheirOwnAddresses() throws Exception {
        Browser b = signedIn();
        String first = CatalogFixture.id(b.post(PATH, address("Street 1")).andExpect(status().isCreated())
            .andExpect(jsonPath("$.isDefault").value(true))
            .andExpect(jsonPath("$.recipientPhone").value("+85512345678"))
            .andReturn().getResponse().getContentAsString());
        String second = CatalogFixture.id(b.post(PATH, address("Street 2")).andExpect(status().isCreated())
            .andExpect(jsonPath("$.isDefault").value(false)).andReturn().getResponse().getContentAsString());
        b.put(PATH + "/" + second, "\"v0\"", address("Street 2b").replace("}", ",\"isDefault\":true}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.isDefault").value(true));
        b.get(PATH).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].id").value(second)).andExpect(jsonPath("$[1].isDefault").value(false));
        b.put(PATH + "/" + second, "\"v0\"", address("Stale")).andExpect(status().isPreconditionFailed());
        b.delete(PATH + "/" + first).andExpect(status().isNoContent());
        b.get(PATH).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void addressesAreValidatedAndPrivate() throws Exception {
        Browser b = signedIn();
        b.post(PATH, address("Street").replace("012 345 678", "+14155550100")).andExpect(status().isBadRequest());
        b.post(PATH, address(" ")).andExpect(status().isBadRequest());
        b.post(PATH, address("x".repeat(301))).andExpect(status().isBadRequest());
        String id = CatalogFixture.id(b.post(PATH, address("Mine")).andExpect(status().isCreated()).andReturn()
            .getResponse().getContentAsString());
        Browser other = signedIn();
        other.get(PATH).andExpect(jsonPath("$.length()").value(0));
        other.put(PATH + "/" + id, "\"v0\"", address("Taken")).andExpect(status().isNotFound());
        other.delete(PATH + "/" + id).andExpect(status().isNotFound());
        Browser.storefront(mvc).get(PATH).andExpect(status().isUnauthorized());
        b.get(PATH).andExpect(jsonPath("$[0].addressLine").value("Mine"));
    }
}
