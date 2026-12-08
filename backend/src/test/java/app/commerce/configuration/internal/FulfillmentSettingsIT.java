package app.commerce.configuration.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import app.commerce.CatalogFixture;
import app.commerce.PostgresIntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;
import app.commerce.configuration.FulfillmentConfiguration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

/** Service areas and the pickup location (EP-CFG-03 to EP-CFG-07, Task 16A). */
class FulfillmentSettingsIT extends PostgresIntegrationTest {

    static final String AREAS = "/api/v1/admin/service-areas";
    static final String PICKUPS = "/api/v1/admin/pickup-locations";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    @Autowired
    FulfillmentConfiguration fulfillment;

    StaffLogin.Signed admin;

    @BeforeEach
    void setUp() throws Exception {
        admin = StaffLogin.signedIn(mvc, accounts, "ADMINISTRATOR");
    }

    static String code() {
        return "AREA_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    @Test
    void serviceAreasMatchProvincesAndOptionallyDistricts() throws Exception {
        String province = "Kandal " + UUID.randomUUID().toString().substring(0, 6);
        String code = code();
        String body = admin.browser().post(AREAS, """
                {"code":"%s","name":{"km":"កណ្ដាល","en":"Kandal"},
                 "definition":{"provinces":["%s"],"districts":["Ta Khmau"]}}""".formatted(code, province))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.active").value(true))
            .andReturn().getResponse().getContentAsString();
        String id = CatalogFixture.id(body);
        assertThat(fulfillment.areaFor(province, "Ta Khmau")).map(FulfillmentConfiguration.ServiceArea::code)
            .contains(code);
        assertThat(fulfillment.areaFor("  " + province.toUpperCase() + " ", "ta khmau")).isPresent();
        assertThat(fulfillment.areaFor(province, "Elsewhere")).isEmpty();
        assertThat(fulfillment.areaFor(province, null)).isEmpty();
        assertThat(accounts.auditActions(UUID.fromString(id))).contains("SERVICE_AREA_CREATED");

        admin.browser().put(AREAS + "/" + id, "\"v0\"", """
                {"name":{"km":"កណ្ដាល","en":"Kandal"},"definition":{"provinces":["%s"]},"active":false}"""
            .formatted(province)).andExpect(status().isOk()).andExpect(jsonPath("$.active").value(false));
        assertThat(fulfillment.areaFor(province, "Ta Khmau")).isEmpty();
        admin.browser().put(AREAS + "/" + id, "\"v0\"", """
                {"name":{"km":"ក","en":"K"},"definition":{"provinces":["%s"]}}""".formatted(province))
            .andExpect(status().isPreconditionFailed());
        admin.browser().put(AREAS + "/" + id, null, """
                {"name":{"km":"ក","en":"K"},"definition":{"provinces":["%s"]}}""".formatted(province))
            .andExpect(status().isPreconditionRequired());
        admin.browser().put(AREAS + "/" + id, "\"v1\"", """
                {"code":"OTHER","name":{"km":"ក","en":"K"},"definition":{"provinces":["%s"]}}""".formatted(province))
            .andExpect(status().isBadRequest());
        admin.browser().get(AREAS).andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.code=='%s')].active".formatted(code)).value(false));
    }

    @Test
    void serviceAreaInputIsValidated() throws Exception {
        String code = code();
        admin.browser().post(AREAS, """
                {"code":"%s","name":{"km":"ក","en":"K"},"definition":{"provinces":["P"]}}""".formatted(code))
            .andExpect(status().isCreated());
        admin.browser().post(AREAS, """
                {"code":"%s","name":{"km":"ក","en":"K"},"definition":{"provinces":["P"]}}""".formatted(code))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors[0].code").value("DUPLICATE"));
        admin.browser().post(AREAS, """
                {"code":"bad code","name":{"km":"ក","en":"K"},"definition":{"provinces":["P"]}}""")
            .andExpect(status().isBadRequest());
        admin.browser().post(AREAS, """
                {"code":"%s","name":{"en":"K"},"definition":{"provinces":["P"]}}""".formatted(code()))
            .andExpect(status().isBadRequest());
        admin.browser().post(AREAS, """
                {"code":"%s","name":{"km":"ក","en":"K"},"definition":{"provinces":[]}}""".formatted(code()))
            .andExpect(status().isBadRequest());
        // Delivery charges are not part of an area: delivery is free (UBD-14), and unknown fields are refused.
        admin.browser().post(AREAS, """
                {"code":"%s","name":{"km":"ក","en":"K"},"definition":{"provinces":["P"]},"fee":"2.00"}"""
            .formatted(code())).andExpect(status().isBadRequest());
    }

    @Test
    void thereIsAtMostOneActivePickupLocation() throws Exception {
        if (jdbc.sql("select count(*) from pickup_location where is_active").query(Long.class).single() == 0) {
            admin.browser().post(PICKUPS, """
                    {"name":{"km":"ហាង","en":"Shop"},"address":{"km":"ភ្នំពេញ","en":"Phnom Penh"},"active":true}""")
                .andExpect(status().isCreated());
        }
        admin.browser().post(PICKUPS, """
                {"name":{"km":"ហាងទី២","en":"Second shop"},"address":{"km":"ភ្នំពេញ","en":"Phnom Penh"},"active":true}""")
            .andExpect(status().isConflict());
        String id = CatalogFixture.id(admin.browser().post(PICKUPS, """
                {"name":{"km":"ហាងទី២","en":"Second shop"},"address":{"km":"ភ្នំពេញ","en":"Phnom Penh"},
                 "collectionHours":{"km":"៨ព្រឹក-៥ល្ងាច","en":"8:00-17:00"},"active":false}""")
            .andExpect(status().isCreated()).andExpect(jsonPath("$.active").value(false))
            .andReturn().getResponse().getContentAsString());
        admin.browser().put(PICKUPS + "/" + id, "\"v0\"", """
                {"name":{"km":"ហាងទី២","en":"Second shop"},"address":{"km":"ភ្នំពេញ","en":"Phnom Penh"},"active":true}""")
            .andExpect(status().isConflict());
        assertThat(jdbc.sql("select count(*) from pickup_location where is_active").query(Long.class).single())
            .isEqualTo(1);
        assertThat(fulfillment.activePickupLocation()).isPresent();
        admin.browser().get(PICKUPS).andExpect(status().isOk());
    }

    @Test
    void fulfillmentSettingsNeedSettingsManage() throws Exception {
        StaffLogin.Signed orders = StaffLogin.signedIn(mvc, accounts, "ORDER_MANAGER");
        orders.browser().get(AREAS).andExpect(status().isForbidden());
        orders.browser().post(AREAS, """
                {"code":"%s","name":{"km":"ក","en":"K"},"definition":{"provinces":["P"]}}""".formatted(code()))
            .andExpect(status().isForbidden());
        orders.browser().get(PICKUPS).andExpect(status().isForbidden());
    }
}
