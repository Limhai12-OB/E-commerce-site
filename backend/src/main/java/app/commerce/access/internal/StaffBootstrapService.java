package app.commerce.access.internal;

import java.util.Map;
import java.util.UUID;

import app.commerce.access.AccessCodes;
import app.commerce.access.StaffBootstrap;
import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.shared.ProblemException;
import app.commerce.shared.text.Texts;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class StaffBootstrapService implements StaffBootstrap {

    /** Advisory lock key of the bootstrap ("BOOT"), so two operators cannot bootstrap at the same time. */
    static final long BOOTSTRAP_LOCK = 0x424F4F54L;

    private final JdbcClient jdbc;
    private final AuditLog audit;

    StaffBootstrapService(JdbcClient jdbc, AuditLog audit) {
        this.jdbc = jdbc;
        this.audit = audit;
    }

    @Override
    @Transactional
    public UUID bootstrap(Step step, String emailInput, String fullNameInput, String passwordHash) {
        jdbc.sql("select pg_advisory_xact_lock(:key)").param("key", BOOTSTRAP_LOCK).query(Object.class).single();
        long staffCount = jdbc.sql("select count(*) from staff_account").query(Long.class).single();
        switch (step) {
            case OWNER -> {
                if (staffCount != 0) {
                    throw refused("The first Business Owner can be created only while no staff account exists.");
                }
            }
            case ADMINISTRATOR -> {
                boolean onlyOwner = staffCount == 1 && jdbc.sql("""
                        select exists (select 1 from staff_account s join staff_role_assignment a on a.staff_id = s.id
                            join role r on r.id = a.role_id
                            where r.code = 'BUSINESS_OWNER' and a.approval_request_id is null and s.status = 'ACTIVE')""")
                    .query(Boolean.class).single();
                if (!onlyOwner) {
                    throw refused("The first Administrator can be created only while the bootstrapped Business Owner"
                            + " is the only staff account.");
                }
            }
        }
        String email = Texts.email(emailInput);
        UUID roleId = jdbc.sql("select id from role where code = :code").param("code", step.roleCode())
            .query(UUID.class).optional()
            .orElseThrow(() -> refused("Role " + step.roleCode() + " does not exist; it was changed after migration."));
        UUID id = jdbc.sql("""
                insert into staff_account (email, full_name, password_hash, password_set_at)
                values (:email, :name, :hash, now()) returning id""")
            .param("email", email).param("name", Texts.clean(fullNameInput)).param("hash", passwordHash)
            .query(UUID.class).single();
        jdbc.sql("insert into staff_role_assignment (staff_id, role_id) values (:s, :r)")
            .param("s", id).param("r", roleId).update();
        audit.record(AuditEntry.system("STAFF_BOOTSTRAPPED").resource("STAFF_ACCOUNT", id)
            .next(Map.of("email", email, "roleCode", step.roleCode(), "step", step.name()))
            .reason("Operator bootstrap command").build());
        return id;
    }

    private static ProblemException refused(String detail) {
        return new ProblemException(HttpStatus.CONFLICT, AccessCodes.BOOTSTRAP_NOT_ALLOWED, detail);
    }
}
