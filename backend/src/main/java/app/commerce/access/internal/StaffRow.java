package app.commerce.access.internal;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

/** A row of {@code staff_account}. Secrets are not part of it; they are read only where they are used. */
record StaffRow(UUID id, String email, String fullName, String status, boolean passwordSet, Instant mfaEnrolledAt,
        Instant lastSignInAt, Instant createdAt, Instant updatedAt, long version) {

    static final String COLUMNS = "id, email, full_name, status, password_hash is not null as password_set, "
            + "mfa_enrolled_at, last_sign_in_at, created_at, updated_at, version";

    boolean active() {
        return "ACTIVE".equals(status);
    }

    static StaffRow map(ResultSet rs, int n) throws SQLException {
        return new StaffRow(rs.getObject("id", UUID.class), rs.getString("email"), rs.getString("full_name"),
                rs.getString("status"), rs.getBoolean("password_set"), instant(rs, "mfa_enrolled_at"),
                instant(rs, "last_sign_in_at"), instant(rs, "created_at"), instant(rs, "updated_at"),
                rs.getLong("version"));
    }

    static Instant instant(ResultSet rs, String column) throws SQLException {
        Timestamp value = rs.getTimestamp(column);
        return value == null ? null : value.toInstant();
    }
}
