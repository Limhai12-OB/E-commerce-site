package app.commerce.configuration.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.List;

import app.commerce.Browser;
import app.commerce.PostgresIntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

/** Typed business settings (FR-ADM-005, NFR-CFG-002, SCR-A-028): validated, versioned, audited, and never invented. */
class ConfigurationIT extends PostgresIntegrationTest {

    static final String NAME = "/api/v1/admin/settings/business.display_name";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    Browser manager;

    @BeforeEach
    void signIn() throws Exception {
        manager = StaffLogin.full(mvc, accounts, accounts.staff(), null);
        accounts.assignRole(jdbc.sql("select id from staff_account order by created_at desc limit 1").query(java.util.UUID.class)
            .single(), accounts.role("SETTINGS_MANAGE"));
    }

    @AfterEach
    void clear() {
        jdbc.sql("update business_setting set value = null").update();
    }

    String etag(String path) throws Exception {
        return manager.get(path).andExpect(status().isOk()).andReturn().getResponse().getHeader("ETag");
    }

    @Test
    void theCodeAndTheDatabaseListTheSameKeysAndNoValueIsSeeded() {
        List<String> stored = jdbc.sql("select setting_key from business_setting order by 1").query(String.class).list();
        assertThat(stored).containsExactlyInAnyOrderElementsOf(Arrays.stream(SettingDefinition.values())
            .map(SettingDefinition::key).toList());
        assertThat(jdbc.sql("select count(*) from business_setting where value is not null").query(Integer.class).single())
            .isZero();
    }

    @Test
    void aValidValueIsSavedVersionedAndAudited() throws Exception {
        manager.get(NAME).andExpect(jsonPath("$.status").value("NOT_SET"));
        manager.put(NAME, etag(NAME), "{\"value\":{\"km\":\"ហាង\",\"en\":\"The Shop\"}}").andExpect(status().isOk())
            .andExpect(jsonPath("$.value.en").value("The Shop")).andExpect(jsonPath("$.status").value("SET"));
        manager.get(NAME + "/history").andExpect(status().isOk())
            .andExpect(jsonPath("$[0].action").value("SETTING_CHANGED"))
            .andExpect(jsonPath("$[0].newValues.value.en").value("The Shop"));
        Browser.storefront(mvc).get("/api/v1/public/storefront-settings").andExpect(status().isOk())
            .andExpect(jsonPath("$.businessName.en").value("The Shop"))
            .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("max-age=300")));
    }

    @Test
    void invalidValuesAreRefusedWithFieldErrors() throws Exception {
        manager.put(NAME, etag(NAME), "{\"value\":{\"en\":\"Only English\"}}").andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        String links = "/api/v1/admin/settings/customer.policy_links";
        manager.put(links, etag(links), "{\"value\":{\"terms\":{\"km\":\"http://plain.example\",\"en\":\"javascript:alert(1)\"}}}")
            .andExpect(status().isBadRequest());
        String contacts = "/api/v1/admin/settings/business.contact_channels";
        manager.put(contacts, etag(contacts), "{\"value\":[{\"type\":\"FAX\",\"value\":\"1\"}]}")
            .andExpect(status().isBadRequest());
        manager.put(NAME, etag(NAME), "{\"value\":{\"km\":\"ក\",\"en\":\"x\",\"extra\":\"no\"}}")
            .andExpect(status().isBadRequest());
    }

    @Test
    void settingsThatNeedABusinessDecisionCannotBeEdited() throws Exception {
        String pickup = "/api/v1/admin/settings/pickup.waiting_level_hours";
        manager.get(pickup).andExpect(jsonPath("$.editable").value(false));
        manager.put(pickup, etag(pickup), "{\"value\":48}").andExpect(status().isUnprocessableContent())
            .andExpect(jsonPath("$.code").value("POLICY_NOT_CONFIGURED"));
        String delivery = "/api/v1/admin/settings/delivery.pricing";
        manager.put(delivery, etag(delivery), "{\"value\":{\"fee\":1}}").andExpect(status().isUnprocessableContent());
    }

    @Test
    void arbitraryKeysDoNotExist() throws Exception {
        manager.get("/api/v1/admin/settings/spring.datasource.url").andExpect(status().isNotFound());
        manager.put("/api/v1/admin/settings/app.security.allowed-origins", "\"v0\"", "{\"value\":\"*\"}")
            .andExpect(status().isNotFound());
    }

    @Test
    void aStaleVersionIsRefused() throws Exception {
        String first = etag(NAME);
        manager.put(NAME, first, "{\"value\":{\"km\":\"ក\",\"en\":\"A\"}}").andExpect(status().isOk());
        manager.put(NAME, first, "{\"value\":{\"km\":\"ខ\",\"en\":\"B\"}}").andExpect(status().isPreconditionFailed());
        manager.put(NAME, null, "{\"value\":{\"km\":\"ខ\",\"en\":\"B\"}}").andExpect(status().isPreconditionRequired());
    }

    @Test
    void staffWithoutThePermissionCannotReadOrChangeSettings() throws Exception {
        Browser other = StaffLogin.full(mvc, accounts, accounts.staffWithoutSensitivePermissions(), null);
        other.get("/api/v1/admin/settings").andExpect(status().isForbidden());
        other.put(NAME, "\"v0\"", "{\"value\":{\"km\":\"ក\",\"en\":\"x\"}}").andExpect(status().isForbidden());
    }

    @Test
    void thePublicViewShowsUnsetValuesAsMissing() throws Exception {
        Browser.storefront(mvc).get("/api/v1/public/storefront-settings").andExpect(status().isOk())
            .andExpect(jsonPath("$.businessName").doesNotExist());
    }
}
