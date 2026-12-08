package app.commerce.audit.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import java.util.UUID;

import app.commerce.Browser;
import app.commerce.PostgresIntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;
import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.audit.AuditOutcome;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.support.TransactionTemplate;

/** Append-only audit (NFR-OBS-010, FR-ADM-009, NFR-PRV-004): redaction, correlation, rollback, and review. */
class AuditIT extends PostgresIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    @Autowired
    AuditLog audit;

    @Autowired
    TransactionTemplate transactions;

    @Test
    void secretLookingValuesAreRedacted() {
        String marker = "visible-" + UUID.randomUUID();
        transactions.executeWithoutResult(s -> audit.record(AuditEntry.system("TEST_REDACTION")
            .resource("TEST", marker).next(Map.of("password", "hunter2", "nested", Map.of("recoveryCode", "ABCDE-FGHIJ"),
                "visible", marker)).outcome(AuditOutcome.SUCCESS).build()));
        String stored = jdbc.sql("select new_values::text from audit_record where resource_id = :m").param("m", marker)
            .query(String.class).single();
        assertThat(stored).contains(marker).contains("[REDACTED]").doesNotContain("hunter2").doesNotContain("ABCDE-FGHIJ");
    }

    @Test
    void aRolledBackActionLeavesNoAuditRecordButAnIndependentDenialStays() {
        String marker = "rollback-" + UUID.randomUUID();
        transactions.executeWithoutResult(s -> {
            audit.record(AuditEntry.system("TEST_ROLLED_BACK").resource("TEST", marker).outcome(AuditOutcome.SUCCESS).build());
            audit.recordIndependently(AuditEntry.system("TEST_DENIED").resource("TEST", marker)
                .outcome(AuditOutcome.DENIED).build());
            s.setRollbackOnly();
        });
        assertThat(jdbc.sql("select action from audit_record where resource_id = :m").param("m", marker)
            .query(String.class).list()).containsExactly("TEST_DENIED");
    }

    @Test
    void theApplicationRoleCannotChangeOrRemoveRecords() {
        assertThatThrownBy(() -> jdbc.sql("update audit_record set action = 'X' where sequence_number = "
                + "(select max(sequence_number) from audit_record)").update()).rootCause()
            .hasMessageContaining("permission denied");
        assertThatThrownBy(() -> jdbc.sql("delete from audit_record").update()).rootCause()
            .hasMessageContaining("permission denied");
    }

    @Test
    void recordsCarryTheRequestCorrelationIdentifier() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        String correlation = UUID.randomUUID().toString();
        Browser.storefront(mvc).perform(MockMvcRequestBuilders.post("/api/v1/store/auth/sessions")
            .contentType("application/json").header("X-Request-Id", correlation)
            .content(StaffLogin.credentials(customer.email(), TestAccounts.PASSWORD))).andExpect(status().isNoContent());
        assertThat(jdbc.sql("select correlation_id from audit_record where actor_id = :id and action = 'CUSTOMER_SIGNED_IN'")
            .param("id", customer.id()).query(String.class).single()).isEqualTo(correlation);
    }

    @Test
    void reviewersSeeOthersRecordsButNeverTheirOwn() throws Exception {
        StaffLogin.Signed auditor = StaffLogin.signedIn(mvc, accounts, "BUSINESS_OWNER");
        StaffLogin.Signed other = StaffLogin.signedIn(mvc, accounts, "ADMINISTRATOR");
        auditor.browser().get("/api/v1/admin/audit-records?actorId=" + other.staff().id()).andExpect(status().isOk())
            .andExpect(jsonPath("$.items").isNotEmpty());
        auditor.browser().get("/api/v1/admin/audit-records?actorId=" + auditor.staff().id()).andExpect(status().isOk())
            .andExpect(jsonPath("$.items").isEmpty());
        other.browser().get("/api/v1/admin/audit-records").andExpect(status().isForbidden());
    }

    /**
     * AC-SEC-008: refused requests are audited as ACCESS_DENIED with the actor and the request. Task 20A (SR-05): at
     * most AccessDeniedAuditRecorder.LIMIT records per principal per window; every request is still refused.
     */
    @Test
    void refusedRequestsAreAuditedWithinABoundPerPrincipal() throws Exception {
        StaffLogin.Signed admin = StaffLogin.signedIn(mvc, accounts, "ADMINISTRATOR");
        for (int i = 0; i < AccessDeniedAuditRecorder.LIMIT + 5; i++) {
            admin.browser().get("/api/v1/admin/audit-records").andExpect(status().isForbidden());
        }
        assertThat(jdbc.sql("""
                select count(*) from audit_record where action = 'ACCESS_DENIED' and actor_id = :id
                and outcome = 'DENIED' and resource_id = 'GET /api/v1/admin/audit-records'""")
            .param("id", admin.staff().id()).query(Long.class).single()).isEqualTo(AccessDeniedAuditRecorder.LIMIT);
    }
}
