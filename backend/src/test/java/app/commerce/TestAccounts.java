package app.commerce;

import java.security.InvalidKeyException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import javax.crypto.spec.SecretKeySpec;

import app.commerce.shared.crypto.SecretBox;
import app.commerce.shared.crypto.SecureTokens;

import org.springframework.boot.test.context.TestComponent;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.eatthepath.otp.TimeBasedOneTimePasswordGenerator;

/**
 * Test fixtures for accounts. Staff roles are assigned directly in the database here, which the application never
 * does outside the operator bootstrap: tests of the approval flow itself go through the API.
 */
@TestComponent
public class TestAccounts {

    public static final String PASSWORD = "correct horse battery staple 42";

    private final JdbcClient jdbc;
    private final PasswordEncoder encoder;
    private final SecretBox secretBox;
    private final TestClock clock;
    private final TimeBasedOneTimePasswordGenerator totp = new TimeBasedOneTimePasswordGenerator(Duration.ofSeconds(30), 6);
    private String passwordHash;

    public TestAccounts(JdbcClient jdbc, PasswordEncoder encoder, SecretBox secretBox, TestClock clock) {
        this.jdbc = jdbc;
        this.encoder = encoder;
        this.secretBox = secretBox;
        this.clock = clock;
    }

    public record Staff(UUID id, String email, String name) {
    }

    public record Customer(UUID id, String email, String name) {
    }

    public static String uniqueEmail(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8) + "@example.test";
    }

    private String hash() {
        if (passwordHash == null) {
            passwordHash = encoder.encode(PASSWORD);
        }
        return passwordHash;
    }

    public Customer customer() {
        return customer("ACTIVE");
    }

    public Customer customer(String status) {
        String email = uniqueEmail("customer");
        UUID id = jdbc.sql("""
                insert into customer_account (email, password_hash, full_name, status, closed_at)
                values (:email, :hash, 'Test Customer', :status, case when :status = 'CLOSED' then now() end)
                returning id""")
            .param("email", email).param("hash", hash()).param("status", status).query(UUID.class).single();
        return new Customer(id, email, "Test Customer");
    }

    /** A staff member with a password and the given roles (by code). */
    public Staff staff(String... roles) {
        String email = uniqueEmail("staff");
        String name = "Staff " + email.substring(6, 14);
        UUID id = jdbc.sql("""
                insert into staff_account (email, full_name, password_hash, password_set_at)
                values (:email, :name, :hash, now()) returning id""")
            .param("email", email).param("name", name).param("hash", hash()).query(UUID.class).single();
        for (String role : roles) {
            grant(id, role);
        }
        return new Staff(id, email, name);
    }

    public void grant(UUID staffId, String roleCode) {
        jdbc.sql("""
                insert into staff_role_assignment (staff_id, role_id)
                select :staff, id from role where code = :code""")
            .param("staff", staffId).param("code", roleCode).update();
    }

    public UUID roleId(String code) {
        return jdbc.sql("select id from role where code = :code").param("code", code).query(UUID.class).single();
    }

    /** Creates a role with exactly these permissions, for tests that need a precise permission set. */
    /**
     * Staff whose permissions are all non-sensitive, so they sign in with the password alone (NFR-SEC-008). Until
     * Task 17A this was the Order Manager role; the owner-approved PAYMENT_RECORD grant (UBD-19, 2026-12-08) made it a
     * second-factor role, so tests of password-only staff use a role with its former, non-sensitive permissions.
     */
    public Staff staffWithoutSensitivePermissions() {
        Staff staff = staff();
        assignRole(staff.id(), role("INVENTORY_VIEW", "ORDER_VIEW", "ORDER_MANAGE", "FULFILLMENT_MANAGE",
                "PICKUP_HANDOVER", "CANCELLATION_DECIDE", "REPORT_OPERATIONS"));
        return staff;
    }

    public UUID role(String... permissions) {
        String code = "T_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase(Locale.ROOT);
        UUID id = jdbc.sql("insert into role (code, name) values (:code, :code) returning id").param("code", code)
            .query(UUID.class).single();
        for (String p : permissions) {
            jdbc.sql("insert into role_permission (role_id, permission_code) values (:r, :p)").param("r", id)
                .param("p", p).update();
        }
        return id;
    }

    public void assignRole(UUID staffId, UUID roleId) {
        jdbc.sql("insert into staff_role_assignment (staff_id, role_id) values (:s, :r)").param("s", staffId)
            .param("r", roleId).update();
    }

    /** Sets up a TOTP second factor directly and returns the secret. */
    public byte[] enrollSecondFactor(UUID staffId) {
        byte[] secret = SecureTokens.bytes(20);
        jdbc.sql("update staff_account set mfa_secret_ciphertext = :box, mfa_enrolled_at = now() where id = :id")
            .param("box", secretBox.encrypt(secret, "staff-mfa:" + staffId)).param("id", staffId).update();
        return secret;
    }

    /** The current authenticator code; advances the clock by one step first so each call yields a fresh, unused step. */
    public String nextCode(byte[] secret) {
        clock.advance(Duration.ofSeconds(30));
        return code(secret, clock.instant());
    }

    public String code(byte[] secret, Instant at) {
        try {
            return totp.generateOneTimePasswordString(new SecretKeySpec(secret, "HmacSHA1"), at, Locale.ROOT);
        } catch (InvalidKeyException e) {
            throw new IllegalStateException(e);
        }
    }

    public static byte[] base32Decode(String value) {
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        int buffer = 0;
        int bits = 0;
        for (char c : value.toCharArray()) {
            buffer = (buffer << 5) | alphabet.indexOf(c);
            bits += 5;
            if (bits >= 8) {
                out.write((buffer >> (bits - 8)) & 0xFF);
                bits -= 8;
            }
        }
        return out.toByteArray();
    }

    public List<String> auditActions(UUID resourceId) {
        return jdbc.sql("select action from audit_record where resource_id = :id order by sequence_number")
            .param("id", resourceId.toString()).query(String.class).list();
    }
}
