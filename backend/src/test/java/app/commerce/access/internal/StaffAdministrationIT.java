package app.commerce.access.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import app.commerce.Browser;
import app.commerce.PostgresIntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/**
 * Staff administration and authorization (FR-STA-001 to FR-STA-007, NFR-SEC-013): permissions are checked on every
 * operation, nobody widens their own access, and no change removes the last holder of essential access.
 */
class StaffAdministrationIT extends PostgresIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    StaffLogin.Signed admin;

    @BeforeEach
    void signIn() throws Exception {
        admin = StaffLogin.signedIn(mvc, accounts, "ADMINISTRATOR");
    }

    String etag(Browser browser, UUID id) throws Exception {
        return browser.get("/api/v1/admin/staff/" + id).andExpect(status().isOk()).andReturn().getResponse()
            .getHeader("ETag");
    }

    org.springframework.test.web.servlet.ResultActions create(Browser browser, String key, String email)
            throws Exception {
        var request = MockMvcRequestBuilders.post("/api/v1/admin/staff").contentType("application/json")
            .content("{\"email\":\"" + email + "\",\"fullName\":\"Sok Dara\"}");
        return browser.perform(key == null ? request : request.header("Idempotency-Key", key));
    }

    @Test
    void creatingStaffIsIdempotentAndGrantsNoRole() throws Exception {
        String key = UUID.randomUUID().toString();
        String email = TestAccounts.uniqueEmail("created");
        String first = create(admin.browser(), key, email).andExpect(status().isCreated())
            .andExpect(jsonPath("$.staff.roles").isEmpty()).andReturn().getResponse().getContentAsString();
        String id = com.jayway.jsonpath.JsonPath.read(first, "$.staff.id");
        create(admin.browser(), key, email).andExpect(status().isCreated()).andExpect(jsonPath("$.staff.id").value(id));
        create(admin.browser(), UUID.randomUUID().toString(), email.toUpperCase()).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("EMAIL_IN_USE"));
        create(admin.browser(), null, TestAccounts.uniqueEmail("nokey")).andExpect(status().isPreconditionRequired());
        assertThat(jdbc.sql("select password_hash is null from staff_account where id = :id")
            .param("id", UUID.fromString(id)).query(Boolean.class).single()).isTrue();
    }

    @Test
    void permissionsAreTheUnionOfAllRoles() throws Exception {
        TestAccounts.Staff staff = accounts.staff("ORDER_MANAGER", "CUSTOMER_SUPPORT");
        byte[] secret = accounts.enrollSecondFactor(staff.id());
        Browser browser = StaffLogin.full(mvc, accounts, staff, secret);
        browser.get("/api/v1/admin/me").andExpect(jsonPath("$.permissions").value(
            org.hamcrest.Matchers.hasItems("ORDER_VIEW", "SUPPORT_HANDLE")));
    }

    @Test
    void operationsWithoutThePermissionAreRefused() throws Exception {
        Browser orders = StaffLogin.full(mvc, accounts, accounts.staffWithoutSensitivePermissions(), null);
        UUID other = accounts.staff().id();
        orders.get("/api/v1/admin/staff").andExpect(status().isForbidden());
        orders.get("/api/v1/admin/staff/" + other).andExpect(status().isForbidden());
        orders.get("/api/v1/admin/roles").andExpect(status().isForbidden());
        orders.post("/api/v1/admin/staff/" + other + "/session-revocations", "{\"reason\":\"x\"}")
            .andExpect(status().isForbidden());
        create(orders, UUID.randomUUID().toString(), TestAccounts.uniqueEmail("x")).andExpect(status().isForbidden());
        orders.get("/api/v1/admin/audit-records").andExpect(status().isForbidden());
    }

    @Test
    void aPermissionRemovedMidSessionStopsApplyingAtTheNextRequest() throws Exception {
        TestAccounts.Staff staff = accounts.staff();
        UUID role = accounts.role("SETTINGS_MANAGE");
        accounts.assignRole(staff.id(), role);
        Browser browser = StaffLogin.full(mvc, accounts, staff, null);
        browser.get("/api/v1/admin/settings").andExpect(status().isOk());
        jdbc.sql("delete from staff_role_assignment where staff_id = :s").param("s", staff.id()).update();
        browser.get("/api/v1/admin/settings").andExpect(status().isForbidden());
    }

    @Test
    void deactivationEndsSessionsAndBlocksSignIn() throws Exception {
        TestAccounts.Staff staff = accounts.staffWithoutSensitivePermissions();
        Browser theirs = StaffLogin.full(mvc, accounts, staff, null);
        admin.browser().postWithIfMatch("/api/v1/admin/staff/" + staff.id() + "/deactivation",
                etag(admin.browser(), staff.id()), "{}").andExpect(status().isBadRequest());
        admin.browser().postWithIfMatch("/api/v1/admin/staff/" + staff.id() + "/deactivation",
                etag(admin.browser(), staff.id()), "{\"reason\":\"Left the business\"}").andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("DISABLED"));
        theirs.get("/api/v1/admin/me").andExpect(status().isUnauthorized());
        Browser.dashboard(mvc).post("/api/v1/admin/auth/sessions",
                StaffLogin.credentials(staff.email(), TestAccounts.PASSWORD)).andExpect(status().isUnauthorized());
        admin.browser().postWithIfMatch("/api/v1/admin/staff/" + staff.id() + "/reactivation",
                etag(admin.browser(), staff.id()), "{\"reason\":\"Returned\"}").andExpect(status().isOk());
        StaffLogin.full(mvc, accounts, staff, null).get("/api/v1/admin/me").andExpect(status().isOk());
        assertThat(accounts.auditActions(staff.id())).contains("STAFF_DEACTIVATED", "STAFF_REACTIVATED");
    }

    @Test
    void nobodyDisablesOrChangesTheirOwnAccess() throws Exception {
        UUID self = admin.staff().id();
        admin.browser().postWithIfMatch("/api/v1/admin/staff/" + self + "/deactivation", etag(admin.browser(), self),
                "{\"reason\":\"x\"}").andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("SELF_ACCESS_CHANGE_NOT_ALLOWED"));
        admin.browser().post("/api/v1/admin/staff/" + self + "/role-change-requests",
                "{\"remove\":[\"" + accounts.roleId("ADMINISTRATOR") + "\"],\"reason\":\"x\"}")
            .andExpect(status().isForbidden());
        UUID ownRole = accounts.roleId("ADMINISTRATOR");
        String roleEtag = admin.browser().get("/api/v1/admin/roles/" + ownRole).andReturn().getResponse().getHeader("ETag");
        admin.browser().put("/api/v1/admin/roles/" + ownRole + "/permissions", roleEtag,
                "{\"permissions\":[\"STAFF_MANAGE\",\"ACCESS_APPROVE\"],\"reason\":\"x\"}")
            .andExpect(status().isForbidden());
    }

    @Test
    void theLastActiveHolderOfAccessApprovalCannotBeDisabled() throws Exception {
        StaffLogin.Signed owner = StaffLogin.signedIn(mvc, accounts, "BUSINESS_OWNER");
        // Make this owner the only active holder of ACCESS_APPROVE in the shared test database.
        jdbc.sql("""
                update staff_account set status = 'DISABLED' where id <> :keep and status = 'ACTIVE' and id in (
                    select a.staff_id from staff_role_assignment a join role_permission p on p.role_id = a.role_id
                    where p.permission_code = 'ACCESS_APPROVE')""").param("keep", owner.staff().id()).update();
        admin.browser().postWithIfMatch("/api/v1/admin/staff/" + owner.staff().id() + "/deactivation",
                etag(admin.browser(), owner.staff().id()), "{\"reason\":\"x\"}").andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("LAST_PRIVILEGED_ACCESS"))
            .andExpect(jsonPath("$.permission").value("ACCESS_APPROVE"));
        admin.browser().post("/api/v1/admin/staff/" + owner.staff().id() + "/role-change-requests",
                "{\"remove\":[\"" + accounts.roleId("BUSINESS_OWNER") + "\"],\"reason\":\"x\"}")
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("LAST_PRIVILEGED_ACCESS"));
        assertThat(jdbc.sql("select status from staff_account where id = :id").param("id", owner.staff().id())
            .query(String.class).single()).isEqualTo("ACTIVE");
    }

    @Test
    void removingARoleAppliesAtOnceAndIsAudited() throws Exception {
        TestAccounts.Staff staff = accounts.staff("ORDER_MANAGER", "CUSTOMER_SUPPORT");
        admin.browser().post("/api/v1/admin/staff/" + staff.id() + "/role-change-requests",
                "{\"remove\":[\"" + accounts.roleId("CUSTOMER_SUPPORT") + "\"],\"reason\":\"Changed duties\"}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.removedRoles[0]").value("CUSTOMER_SUPPORT"));
        assertThat(accounts.auditActions(staff.id())).contains("ROLE_REMOVED");
    }

    @Test
    void concurrentEditsDoNotOverwriteEachOther() throws Exception {
        TestAccounts.Staff staff = accounts.staff("ORDER_MANAGER");
        String etag = etag(admin.browser(), staff.id());
        Browser second = StaffLogin.signedIn(mvc, accounts, "ADMINISTRATOR").browser();
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        List<Integer> statuses = new ArrayList<>();
        try {
            List<Future<Integer>> futures = new ArrayList<>();
            int n = 0;
            for (Browser browser : List.of(admin.browser(), second)) {
                String name = "Edited " + (n++);
                futures.add(pool.submit(() -> {
                    start.await();
                    return browser.patch("/api/v1/admin/staff/" + staff.id(), etag,
                        "{\"fullName\":\"" + name + "\"}").andReturn().getResponse().getStatus();
                }));
            }
            start.countDown();
            for (Future<Integer> f : futures) {
                statuses.add(f.get());
            }
        } finally {
            pool.shutdownNow();
        }
        assertThat(statuses).containsExactlyInAnyOrder(200, 412);
    }

    @Test
    void revokingSessionsEndsThemAll() throws Exception {
        TestAccounts.Staff staff = accounts.staffWithoutSensitivePermissions();
        Browser one = StaffLogin.full(mvc, accounts, staff, null);
        Browser two = StaffLogin.full(mvc, accounts, staff, null);
        admin.browser().post("/api/v1/admin/staff/" + staff.id() + "/session-revocations",
                "{\"reason\":\"Lost device\"}").andExpect(status().isOk()).andExpect(jsonPath("$.sessionsEnded").value(2));
        one.get("/api/v1/admin/me").andExpect(status().isUnauthorized());
        two.get("/api/v1/admin/me").andExpect(status().isUnauthorized());
    }

    @Test
    void permissionsAwaitingABusinessDecisionAreShownAsNotAssignable() throws Exception {
        admin.browser().get("/api/v1/admin/permissions").andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.code == 'REFUND_APPROVE')].assignable").value(org.hamcrest.Matchers.contains(false)))
            .andExpect(jsonPath("$[?(@.code == 'ORDER_VIEW')].assignable").value(org.hamcrest.Matchers.contains(true)))
            // Task 20A (owner decision of 2026-12-08): decided permissions are assignable; TRANSFER_APPROVE is reserved.
            .andExpect(jsonPath("$[?(@.code == 'RETURN_DECIDE')].assignable").value(org.hamcrest.Matchers.contains(true)))
            .andExpect(jsonPath("$[?(@.code == 'SALES_HOLD_MANAGE')].assignable").value(org.hamcrest.Matchers.contains(true)))
            .andExpect(jsonPath("$[?(@.code == 'PAYMENT_RECORD')].assignable").value(org.hamcrest.Matchers.contains(true)))
            .andExpect(jsonPath("$[?(@.code == 'TRANSFER_APPROVE')].assignable").value(org.hamcrest.Matchers.contains(false)));
    }
}
