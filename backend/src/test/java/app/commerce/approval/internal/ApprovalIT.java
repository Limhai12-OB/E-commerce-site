package app.commerce.approval.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.jayway.jsonpath.JsonPath;

import app.commerce.Browser;
import app.commerce.PostgresIntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Independent approval (WF-16, FR-STA-003, FR-STA-007, NFR-SEC-016, NFR-SEC-017): requests, decisions, and executions
 * through the API, with the separation rules compared by person, not by role.
 */
class ApprovalIT extends PostgresIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    StaffLogin.Signed admin;
    StaffLogin.Signed owner;
    StaffLogin.Signed secondAdmin;
    TestAccounts.Staff target;
    UUID orderManagerRole;

    @BeforeEach
    void people() throws Exception {
        admin = StaffLogin.signedIn(mvc, accounts, "ADMINISTRATOR");
        owner = StaffLogin.signedIn(mvc, accounts, "BUSINESS_OWNER");
        secondAdmin = StaffLogin.signedIn(mvc, accounts, "ADMINISTRATOR");
        target = accounts.staff();
        orderManagerRole = accounts.roleId("ORDER_MANAGER");
    }

    String requestGrant(Browser by, UUID staffId, UUID roleId) throws Exception {
        String body = by.post("/api/v1/admin/staff/" + staffId + "/role-change-requests",
                "{\"grant\":[\"" + roleId + "\"],\"reason\":\"Needs to handle orders\"}")
            .andExpect(status().isAccepted())
            .andExpect(jsonPath("$.grantRequests[0].state").value("PENDING"))
            .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.grantRequests[0].id");
    }

    org.springframework.test.web.servlet.ResultActions decide(Browser by, String id, String decision, String reason)
            throws Exception {
        String etag = by.get("/api/v1/admin/approvals/" + id).andReturn().getResponse().getHeader("ETag");
        return by.postWithIfMatch("/api/v1/admin/approvals/" + id + "/decision", etag == null ? "\"v0\"" : etag,
                reason == null ? "{\"decision\":\"" + decision + "\"}"
                        : "{\"decision\":\"" + decision + "\",\"reason\":\"" + reason + "\"}");
    }

    org.springframework.test.web.servlet.ResultActions execute(Browser by, String id) throws Exception {
        String version = "\"v" + jdbc.sql("select version from approval_request where id = :id")
            .param("id", UUID.fromString(id)).query(Long.class).single() + "\"";
        return by.postWithIfMatch("/api/v1/admin/approvals/" + id + "/execution", version, null);
    }

    boolean holds(UUID staffId, UUID roleId) {
        return jdbc.sql("select exists (select 1 from staff_role_assignment where staff_id = :s and role_id = :r)")
            .param("s", staffId).param("r", roleId).query(Boolean.class).single();
    }

    @Test
    void aGrantTakesEffectOnlyAfterAnIndependentApprovalAndExecution() throws Exception {
        String id = requestGrant(admin.browser(), target.id(), orderManagerRole);
        assertThat(holds(target.id(), orderManagerRole)).isFalse();
        execute(admin.browser(), id).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("INVALID_STATE"));

        decide(owner.browser(), id, "APPROVE", null).andExpect(status().isOk())
            .andExpect(jsonPath("$.state").value("APPROVED"))
            .andExpect(jsonPath("$.decidedBy.id").value(owner.staff().id().toString()));
        assertThat(holds(target.id(), orderManagerRole)).isFalse();

        execute(admin.browser(), id).andExpect(status().isOk()).andExpect(jsonPath("$.state").value("EXECUTED"))
            .andExpect(jsonPath("$.result.grantedRole").value("ORDER_MANAGER"));
        assertThat(holds(target.id(), orderManagerRole)).isTrue();
        assertThat(jdbc.sql("select approval_request_id::text from staff_role_assignment where staff_id = :s")
            .param("s", target.id()).query(String.class).single()).isEqualTo(id);
        assertThat(jdbc.sql("select action from audit_record where approval_request_id = :id order by sequence_number")
            .param("id", UUID.fromString(id)).query(String.class).list())
            .containsExactly("APPROVAL_REQUESTED", "APPROVAL_APPROVED", "ROLE_GRANTED", "APPROVAL_EXECUTED");

        // Duplicate execution.
        execute(admin.browser(), id).andExpect(status().isConflict()).andExpect(jsonPath("$.currentState").value("EXECUTED"));
    }

    @Test
    void holdingSeveralRolesDoesNotLetAPersonApproveTheirOwnRequestOrExecuteTheirOwnApproval() throws Exception {
        StaffLogin.Signed both = StaffLogin.signedIn(mvc, accounts, "ADMINISTRATOR", "BUSINESS_OWNER");
        String id = requestGrant(both.browser(), target.id(), orderManagerRole);
        decide(both.browser(), id, "APPROVE", null).andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("SELF_APPROVAL_NOT_ALLOWED"));

        String other = requestGrant(admin.browser(), accounts.staff().id(), orderManagerRole);
        decide(both.browser(), other, "APPROVE", null).andExpect(status().isOk());
        execute(both.browser(), other).andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("APPROVER_CANNOT_EXECUTE"));
        execute(admin.browser(), other).andExpect(status().isOk());
        assertThat(jdbc.sql("select count(*) from audit_record where approval_request_id = :id and outcome = 'DENIED'")
            .param("id", UUID.fromString(id)).query(Integer.class).single()).isEqualTo(1);
    }

    @Test
    void nobodyDecidesOrExecutesAChangeToTheirOwnAccess() throws Exception {
        StaffLogin.Signed approverTarget = StaffLogin.signedIn(mvc, accounts, "BUSINESS_OWNER");
        String id = requestGrant(admin.browser(), approverTarget.staff().id(), orderManagerRole);
        decide(approverTarget.browser(), id, "APPROVE", null).andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("SELF_APPROVAL_NOT_ALLOWED"));
        // Nor change their own roles directly.
        admin.browser().post("/api/v1/admin/staff/" + admin.staff().id() + "/role-change-requests",
                "{\"grant\":[\"" + accounts.roleId("BUSINESS_OWNER") + "\"],\"reason\":\"x\"}")
            .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("SELF_ACCESS_CHANGE_NOT_ALLOWED"));
    }

    @Test
    void decisionsNeedTheApprovePermission() throws Exception {
        String id = requestGrant(admin.browser(), target.id(), orderManagerRole);
        // The second administrator may see and later execute the request, but not decide it.
        secondAdmin.browser().get("/api/v1/admin/approvals/" + id).andExpect(status().isOk())
            .andExpect(jsonPath("$.allowedActions.approve").value(false));
        decide(secondAdmin.browser(), id, "APPROVE", null).andExpect(status().isForbidden());
        // Staff without any related permission cannot even see it.
        Browser orders = StaffLogin.full(mvc, accounts, accounts.staffWithoutSensitivePermissions(), null);
        orders.get("/api/v1/admin/approvals/" + id).andExpect(status().isNotFound());
        orders.post("/api/v1/admin/staff/" + target.id() + "/role-change-requests",
                "{\"grant\":[\"" + orderManagerRole + "\"],\"reason\":\"x\"}").andExpect(status().isForbidden());
    }

    @Test
    void aRejectionNeedsAReasonAndCannotBeExecuted() throws Exception {
        String id = requestGrant(admin.browser(), target.id(), orderManagerRole);
        decide(owner.browser(), id, "REJECT", null).andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors[0].field").value("reason"));
        decide(owner.browser(), id, "REJECT", "Not needed for this role").andExpect(status().isOk())
            .andExpect(jsonPath("$.state").value("REJECTED"));
        execute(admin.browser(), id).andExpect(status().isConflict());
        decide(owner.browser(), id, "APPROVE", null).andExpect(status().isConflict());
        assertThat(holds(target.id(), orderManagerRole)).isFalse();
    }

    @Test
    void decisionsRequireTheCurrentVersion() throws Exception {
        String id = requestGrant(admin.browser(), target.id(), orderManagerRole);
        owner.browser().postWithIfMatch("/api/v1/admin/approvals/" + id + "/decision", null, "{\"decision\":\"APPROVE\"}")
            .andExpect(status().isPreconditionRequired());
        owner.browser().postWithIfMatch("/api/v1/admin/approvals/" + id + "/decision", "\"v7\"",
                "{\"decision\":\"APPROVE\"}").andExpect(status().isPreconditionFailed());
    }

    @Test
    void aTamperedProposalIsNotExecuted() throws Exception {
        String id = requestGrant(admin.browser(), target.id(), orderManagerRole);
        decide(owner.browser(), id, "APPROVE", null).andExpect(status().isOk());
        jdbc.sql("update approval_request set proposal = jsonb_set(proposal, '{roleCode}', '\"BUSINESS_OWNER\"')"
                + " where id = :id").param("id", UUID.fromString(id)).update();
        execute(admin.browser(), id).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("PROPOSAL_INTEGRITY_FAILED"));
        assertThat(jdbc.sql("select state from approval_request where id = :id").param("id", UUID.fromString(id))
            .query(String.class).single()).isEqualTo("APPROVED");
        assertThat(holds(target.id(), orderManagerRole)).isFalse();
        assertThat(jdbc.sql("select count(*) from audit_record where approval_request_id = :id"
                + " and action = 'APPROVAL_INTEGRITY_FAILED'").param("id", UUID.fromString(id)).query(Integer.class)
            .single()).isEqualTo(1);
    }

    @Test
    void aRoleChangedAfterTheRequestMakesTheApprovalStaleAndNothingIsWritten() throws Exception {
        UUID role = accounts.role("ORDER_VIEW");
        String id = requestGrant(admin.browser(), target.id(), role);
        decide(owner.browser(), id, "APPROVE", null).andExpect(status().isOk());
        jdbc.sql("update role set version = version + 1 where id = :id").param("id", role).update();
        execute(admin.browser(), id).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("APPROVAL_STALE"));
        assertThat(holds(target.id(), role)).isFalse();
        assertThat(jdbc.sql("select state from approval_request where id = :id").param("id", UUID.fromString(id))
            .query(String.class).single()).isEqualTo("APPROVED");
        assertThat(jdbc.sql("select count(*) from audit_record where approval_request_id = :id and action = 'APPROVAL_EXECUTED'")
            .param("id", UUID.fromString(id)).query(Integer.class).single()).isZero();
    }

    @Test
    void losingThePermissionBeforeExecutionPreventsExecution() throws Exception {
        String id = requestGrant(admin.browser(), target.id(), orderManagerRole);
        decide(owner.browser(), id, "APPROVE", null).andExpect(status().isOk());
        jdbc.sql("delete from staff_role_assignment where staff_id = :s").param("s", secondAdmin.staff().id()).update();
        execute(secondAdmin.browser(), id).andExpect(status().isNotFound());
        assertThat(holds(target.id(), orderManagerRole)).isFalse();
    }

    @Test
    void concurrentExecutionsExecuteOnce() throws Exception {
        String id = requestGrant(admin.browser(), target.id(), orderManagerRole);
        decide(owner.browser(), id, "APPROVE", null).andExpect(status().isOk());
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        List<Integer> statuses = new ArrayList<>();
        try {
            List<Future<Integer>> futures = new ArrayList<>();
            for (Browser executor : List.of(admin.browser(), secondAdmin.browser())) {
                futures.add(pool.submit(() -> {
                    start.await();
                    return execute(executor, id).andReturn().getResponse().getStatus();
                }));
            }
            start.countDown();
            for (Future<Integer> f : futures) {
                statuses.add(f.get());
            }
        } finally {
            pool.shutdownNow();
        }
        assertThat(statuses).containsExactlyInAnyOrder(200, 409);
        assertThat(jdbc.sql("select count(*) from audit_record where approval_request_id = :id and action = 'ROLE_GRANTED'")
            .param("id", UUID.fromString(id)).query(Integer.class).single()).isEqualTo(1);
    }

    @Test
    void onlyTheRequesterWithdrawsAndAWithdrawnRequestIsClosed() throws Exception {
        String id = requestGrant(admin.browser(), target.id(), orderManagerRole);
        secondAdmin.browser().postWithIfMatch("/api/v1/admin/approvals/" + id + "/withdrawal", "\"v0\"", null)
            .andExpect(status().isForbidden());
        admin.browser().postWithIfMatch("/api/v1/admin/approvals/" + id + "/withdrawal", "\"v0\"", null)
            .andExpect(status().isOk()).andExpect(jsonPath("$.state").value("WITHDRAWN"));
        decide(owner.browser(), id, "APPROVE", null).andExpect(status().isConflict());
    }

    @Test
    void aSecondOpenRequestForTheSameGrantIsRefused() throws Exception {
        requestGrant(admin.browser(), target.id(), orderManagerRole);
        secondAdmin.browser().post("/api/v1/admin/staff/" + target.id() + "/role-change-requests",
                "{\"grant\":[\"" + orderManagerRole + "\"],\"reason\":\"again\"}")
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("REQUEST_ALREADY_OPEN"));
    }

    @Test
    void thereIsNoEndpointThatExecutesAnArbitraryOperation() throws Exception {
        int created = admin.browser().post("/api/v1/admin/approvals",
                "{\"operationType\":\"ACCESS_GRANT\",\"proposal\":{}}").andReturn().getResponse().getStatus();
        assertThat(created).isIn(404, 405);
    }

    @Test
    void secondFactorResetNeedsApprovalAndEndsTheSessions() throws Exception {
        StaffLogin.Signed member = StaffLogin.signedIn(mvc, accounts, "INVENTORY_MANAGER");
        member.browser().get("/api/v1/admin/me").andExpect(status().isOk());
        // Not by oneself, and not by staff without STAFF_MANAGE.
        admin.browser().post("/api/v1/admin/staff/" + admin.staff().id() + "/second-factor-reset-requests",
                "{\"reason\":\"x\"}").andExpect(status().isForbidden());
        Browser support = StaffLogin.signedIn(mvc, accounts, "CUSTOMER_SUPPORT").browser();
        support.post("/api/v1/admin/staff/" + member.staff().id() + "/second-factor-reset-requests",
                "{\"reason\":\"Lost phone\"}").andExpect(status().isForbidden());

        String id = JsonPath.read(admin.browser().post("/api/v1/admin/staff/" + member.staff().id()
                + "/second-factor-reset-requests", "{\"reason\":\"Lost phone, identity checked in person\"}")
            .andExpect(status().isAccepted()).andReturn().getResponse().getContentAsString(), "$.id");
        assertThat(jdbc.sql("select mfa_enrolled_at is not null from staff_account where id = :id")
            .param("id", member.staff().id()).query(Boolean.class).single()).isTrue();
        decide(owner.browser(), id, "APPROVE", null).andExpect(status().isOk());
        execute(admin.browser(), id).andExpect(status().isOk()).andExpect(jsonPath("$.result.secondFactorEnrolled").value(false));
        assertThat(jdbc.sql("select mfa_enrolled_at is null and mfa_secret_ciphertext is null from staff_account where id = :id")
            .param("id", member.staff().id()).query(Boolean.class).single()).isTrue();
        member.browser().get("/api/v1/admin/me").andExpect(status().isUnauthorized());
        Browser.dashboard(mvc).post("/api/v1/admin/auth/sessions",
                StaffLogin.credentials(member.staff().email(), TestAccounts.PASSWORD))
            .andExpect(jsonPath("$.stage").value("ENROLLMENT"));
    }

    @Test
    void wideningARoleIsAnApprovalRequestWhileNarrowingAppliesAtOnce() throws Exception {
        UUID role = accounts.role("ORDER_VIEW", "INVENTORY_VIEW");
        String etag = admin.browser().get("/api/v1/admin/roles/" + role).andReturn().getResponse().getHeader("ETag");
        String body = admin.browser().put("/api/v1/admin/roles/" + role + "/permissions", etag,
                "{\"permissions\":[\"ORDER_VIEW\",\"REPORT_OPERATIONS\"],\"reason\":\"Adjust duties\"}")
            .andExpect(status().isAccepted())
            .andExpect(jsonPath("$.removed[0]").value("INVENTORY_VIEW"))
            .andExpect(jsonPath("$.role.permissions").value(org.hamcrest.Matchers.contains("ORDER_VIEW")))
            .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(body, "$.grantRequest.id");
        decide(owner.browser(), id, "APPROVE", null).andExpect(status().isOk());
        execute(admin.browser(), id).andExpect(status().isOk());
        admin.browser().get("/api/v1/admin/roles/" + role)
            .andExpect(jsonPath("$.permissions").value(org.hamcrest.Matchers.contains("ORDER_VIEW", "REPORT_OPERATIONS")));
        // A permission whose business decision is open cannot be granted at all.
        String current = admin.browser().get("/api/v1/admin/roles/" + role).andReturn().getResponse().getHeader("ETag");
        admin.browser().put("/api/v1/admin/roles/" + role + "/permissions", current,
                "{\"permissions\":[\"ORDER_VIEW\",\"REPORT_OPERATIONS\",\"REFUND_APPROVE\"],\"reason\":\"x\"}")
            .andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.code").value("POLICY_NOT_CONFIGURED"));
    }

    /** Task 20A, SR-02: an approver holding the role cannot approve widening it, nor can the change run later. */
    @Test
    void nobodyApprovesTheWideningOfARoleTheyHold() throws Exception {
        UUID role = accounts.role("ORDER_VIEW");
        jdbc.sql("insert into staff_role_assignment (staff_id, role_id) values (:s, :r)")
            .param("s", owner.staff().id()).param("r", role).update();
        String etag = admin.browser().get("/api/v1/admin/roles/" + role).andReturn().getResponse().getHeader("ETag");
        String body = admin.browser().put("/api/v1/admin/roles/" + role + "/permissions", etag,
                "{\"permissions\":[\"ORDER_VIEW\",\"ACCESS_APPROVE\"],\"reason\":\"Widen\"}")
            .andExpect(status().isAccepted()).andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(body, "$.grantRequest.id");
        decide(owner.browser(), id, "APPROVE", null).andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("SELF_APPROVAL_NOT_ALLOWED"));
        assertThat(jdbc.sql("select state from approval_request where id = :id").param("id", UUID.fromString(id))
            .query(String.class).single()).isEqualTo("PENDING");
        assertThat(jdbc.sql("select count(*) from audit_record where approval_request_id = :id and outcome = 'FAILURE'")
            .param("id", UUID.fromString(id)).query(Long.class).single()).isEqualTo(1);

        // Approved while not holding the role, then given the role before execution: the change does not run.
        jdbc.sql("delete from staff_role_assignment where staff_id = :s and role_id = :r")
            .param("s", owner.staff().id()).param("r", role).update();
        decide(owner.browser(), id, "APPROVE", null).andExpect(status().isOk());
        jdbc.sql("insert into staff_role_assignment (staff_id, role_id) values (:s, :r)")
            .param("s", owner.staff().id()).param("r", role).update();
        execute(secondAdmin.browser(), id).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("SELF_APPROVAL_NOT_ALLOWED"));
        secondAdmin.browser().get("/api/v1/admin/roles/" + role)
            .andExpect(jsonPath("$.permissions").value(org.hamcrest.Matchers.contains("ORDER_VIEW")));
    }

    String etagOf(UUID staffId) throws Exception {
        return admin.browser().get("/api/v1/admin/staff/" + staffId).andReturn().getResponse().getHeader("ETag");
    }

    /**
     * Task 20A (SR-01, owner decision of 2026-12-08): for an account holding sensitive permissions, a setup link, an
     * email change and a reactivation each wait for an independent ACCESS_APPROVE approval; nothing changes before.
     */
    @Test
    void sensitiveAccountTakeoverPathsNeedIndependentApproval() throws Exception {
        TestAccounts.Staff target = accounts.staff("ORDER_MANAGER");
        String base = "/api/v1/admin/staff/" + target.id();

        // Setup link: a request, no link; the executor receives the link once, the audit trail never holds it.
        String body = admin.browser().post(base + "/credential-setups", "{\"reason\":\"Forgot password\"}")
            .andExpect(status().isAccepted()).andExpect(jsonPath("$.state").value("PENDING"))
            .andExpect(jsonPath("$.url").doesNotExist()).andReturn().getResponse().getContentAsString();
        String setup = JsonPath.read(body, "$.id");
        admin.browser().post(base + "/credential-setups", "{\"reason\":\"Again\"}").andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("REQUEST_ALREADY_OPEN"));
        decide(secondAdmin.browser(), setup, "APPROVE", null).andExpect(status().isForbidden());
        decide(owner.browser(), setup, "APPROVE", null).andExpect(status().isOk());
        String executed = execute(admin.browser(), setup).andExpect(status().isOk())
            .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")))
            .andExpect(jsonPath("$.result.setupToken.url").isNotEmpty()).andReturn().getResponse().getContentAsString();
        String url = JsonPath.read(executed, "$.result.setupToken.url");
        assertThat(jdbc.sql("select count(*) from audit_record where coalesce(new_values::text, '') like :u")
            .param("u", "%" + url.substring(url.length() - 16) + "%").query(Long.class).single()).isZero();

        // Email change: the name changes at once, the address only after approval and execution.
        String email = TestAccounts.uniqueEmail("moved");
        admin.browser().patch(base, etagOf(target.id()), "{\"email\":\"" + email + "\",\"fullName\":\"Chan Sophea\"}")
            .andExpect(status().isAccepted()).andExpect(jsonPath("$.staff.email").value(target.email()))
            .andExpect(jsonPath("$.staff.fullName").value("Chan Sophea"))
            .andExpect(jsonPath("$.approvalRequest.state").value("PENDING"));
        String change = jdbc.sql("""
                select id::text from approval_request where subject_id = :s and proposal ->> 'kind' = 'STAFF_EMAIL_CHANGE'""")
            .param("s", target.id()).query(String.class).single();
        decide(owner.browser(), change, "APPROVE", null).andExpect(status().isOk());
        execute(admin.browser(), change).andExpect(status().isOk()).andExpect(jsonPath("$.result.email").value(email));
        admin.browser().get(base).andExpect(jsonPath("$.email").value(email));

        // Reactivation: deactivation applies at once; reactivation restores sensitive roles only after approval.
        admin.browser().postWithIfMatch(base + "/deactivation", etagOf(target.id()), "{\"reason\":\"Leave\"}")
            .andExpect(status().isOk());
        String reactivation = JsonPath.read(admin.browser().postWithIfMatch(base + "/reactivation", etagOf(target.id()),
                "{\"reason\":\"Back\"}").andExpect(status().isAccepted()).andReturn().getResponse()
            .getContentAsString(), "$.id");
        admin.browser().get(base).andExpect(jsonPath("$.status").value("DISABLED"));
        decide(owner.browser(), reactivation, "APPROVE", null).andExpect(status().isOk());
        execute(admin.browser(), reactivation).andExpect(status().isOk());
        admin.browser().get(base).andExpect(jsonPath("$.status").value("ACTIVE"));

        // Nobody approves a change to their own account.
        String own = JsonPath.read(admin.browser().post("/api/v1/admin/staff/" + owner.staff().id() + "/credential-setups",
                "{\"reason\":\"Reset\"}").andExpect(status().isAccepted()).andReturn().getResponse()
            .getContentAsString(), "$.id");
        decide(owner.browser(), own, "APPROVE", null).andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("SELF_APPROVAL_NOT_ALLOWED"));

        // An account without sensitive permissions keeps the direct path.
        TestAccounts.Staff plain = accounts.staffWithoutSensitivePermissions();
        admin.browser().post("/api/v1/admin/staff/" + plain.id() + "/credential-setups", "{\"reason\":\"New\"}")
            .andExpect(status().isCreated()).andExpect(jsonPath("$.url").isNotEmpty());
    }
}
