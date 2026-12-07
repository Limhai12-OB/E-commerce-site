package app.commerce.access.internal;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import app.commerce.access.StaffDirectory;
import app.commerce.shared.config.AppProperties;
import app.commerce.shared.config.AppProperties.StaffSecondFactorPolicy;
import app.commerce.shared.security.Permission;
import app.commerce.shared.security.StaffNameDirectory;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class StaffDirectoryService implements StaffDirectory, StaffNameDirectory {

    private final JdbcClient jdbc;
    private final StaffQueries queries;
    private final StaffSecondFactorPolicy secondFactorPolicy;

    StaffDirectoryService(JdbcClient jdbc, StaffQueries queries, AppProperties properties) {
        this.jdbc = jdbc;
        this.queries = queries;
        this.secondFactorPolicy = properties.security().staffSecondFactor();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<StaffCredentials> findCredentials(String email) {
        return jdbc.sql("select id, email, password_hash, status from staff_account where email = :email")
            .param("email", email).query((rs, n) -> new StaffCredentials(rs.getObject("id", UUID.class),
                    rs.getString("email"), rs.getString("password_hash"), "ACTIVE".equals(rs.getString("status"))))
            .optional();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<StaffCredentials> findCredentials(UUID staffId) {
        return jdbc.sql("select id, email, password_hash, status from staff_account where id = :id")
            .param("id", staffId).query((rs, n) -> new StaffCredentials(rs.getObject("id", UUID.class),
                    rs.getString("email"), rs.getString("password_hash"), "ACTIVE".equals(rs.getString("status"))))
            .optional();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<StaffSnapshot> find(UUID staffId) {
        return queries.find(staffId).map(row -> new StaffSnapshot(row.id(), row.email(), row.fullName(), row.active(),
                row.passwordSet(), row.mfaEnrolledAt() != null, row.lastSignInAt(), queries.roles(staffId),
                queries.permissions(staffId)));
    }

    @Override
    public boolean secondFactorRequired(StaffSnapshot staff) {
        return switch (secondFactorPolicy) {
            case ALL_STAFF -> true;
            case SENSITIVE_PERMISSIONS -> staff.permissions().stream().anyMatch(Permission::sensitive);
        };
    }

    @Override
    @Transactional
    public void recordSignIn(UUID staffId, Instant at) {
        jdbc.sql("update staff_account set last_sign_in_at = :at where id = :id")
            .param("at", Timestamp.from(at)).param("id", staffId).update();
    }

    @Override
    @Transactional
    public void updatePasswordHash(UUID staffId, String passwordHash, Instant at) {
        jdbc.sql("""
                update staff_account set password_hash = :hash, password_set_at = :at, updated_at = :at,
                    version = version + 1 where id = :id""")
            .param("hash", passwordHash).param("at", Timestamp.from(at)).param("id", staffId).update();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<UUID, String> namesOf(Collection<UUID> staffIds) {
        if (staffIds.isEmpty()) {
            return Map.of();
        }
        Map<UUID, String> names = new HashMap<>();
        jdbc.sql("select id, full_name from staff_account where id in (:ids)").param("ids", List.copyOf(staffIds))
            .query((rs, n) -> names.put(rs.getObject("id", UUID.class), rs.getString("full_name"))).list();
        return names;
    }
}
