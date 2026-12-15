package app.commerce.shared.config;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Technical application settings under {@code app.*}. Business settings are not configured here; they live in the
 * database and are managed through the dashboard (NFR-CFG-004). Secrets (keys) come from the environment, never from
 * files in the repository.
 */
@Validated
@ConfigurationProperties("app")
public record AppProperties(@Valid @NotNull @DefaultValue Security security, @Valid @NotNull @DefaultValue Problem problem,
        @Valid @NotNull @DefaultValue Crypto crypto, @Valid @NotNull @DefaultValue Credentials credentials,
        @Valid @NotNull @DefaultValue Links links, @Valid @NotNull @DefaultValue ApiDocs apiDocs) {

    /**
     * Optional API documentation (Swagger UI and OpenAPI) for authorized developers on a deployed server. Off unless
     * {@code mode} is {@code restricted} (AWS-07.1) or {@code private-tunnel} (AWS-07.2); the local profile publishes
     * documentation without restriction instead (springdoc properties), which production refuses.
     *
     * @param mode                  {@code disabled} (default), {@code restricted} or {@code private-tunnel}
     * @param allowedCidrs          restricted mode only: client networks allowed to reach the documentation, with an
     *                              explicit prefix length ({@code 203.0.113.10/32}); the client address is the
     *                              connection's address, or the trusted proxy's forwarded address where the server
     *                              trusts that proxy
     * @param tunnelClientAddresses private-tunnel mode only: the private host addresses (IPv4 {@code /32} or IPv6
     *                              {@code /128}) from which the private listener forwards tunnelled requests, in
     *                              practice the Docker network gateway ({@code 172.30.0.1/32})
     * @param tunnelPort            private-tunnel mode only: the port of the private HTTPS listener, as the trusted
     *                              proxy reports it ({@code X-Forwarded-Port}); requests forwarded from any other
     *                              listener never reach the documentation
     * @param username              dedicated documentation user (never a customer or staff account)
     * @param password              dedicated documentation password, at least
     *                              {@value ApiDocsAccess#MIN_PASSWORD_LENGTH} characters, supplied at run time only
     * @param origin                origin serving Swagger UI ({@code https://api.example.test}, or
     *                              {@code https://api.example.test:8443} through the tunnel); while documentation is
     *                              published, state-changing requests from it pass the origin check so that "Try it
     *                              out" works. Optional in restricted mode, required in private-tunnel mode
     */
    public record ApiDocs(@NotNull @DefaultValue("DISABLED") ApiDocsMode mode, @DefaultValue List<String> allowedCidrs,
            @DefaultValue List<String> tunnelClientAddresses, @DefaultValue("8443") int tunnelPort, String username,
            String password, URI origin) {

        public static final int DEFAULT_TUNNEL_PORT = 8443;

        public boolean restricted() {
            return mode == ApiDocsMode.RESTRICTED;
        }

        public boolean privateTunnel() {
            return mode == ApiDocsMode.PRIVATE_TUNNEL;
        }

        /** Whether one of the protected modes publishes the documentation. */
        public boolean published() {
            return restricted() || privateTunnel();
        }

        /** Never prints the password. */
        @Override
        public String toString() {
            return "ApiDocs[mode=" + mode + ", allowedCidrs=" + allowedCidrs + ", tunnelClientAddresses="
                    + tunnelClientAddresses + ", tunnelPort=" + tunnelPort + ", username=" + username
                    + ", password=" + (password == null || password.isEmpty() ? "<none>" : "<set>") + ", origin="
                    + origin + "]";
        }
    }

    public enum ApiDocsMode {
        DISABLED, RESTRICTED,
        /** AWS-07.2: only through the private HTTPS listener reached by AWS Session Manager port forwarding. */
        PRIVATE_TUNNEL
    }

    /**
     * Password and single-use link rules (NFR-SEC-002, TGT-19, TGT-21; all proposed, not approved).
     *
     * @param passwordMinLength       minimum length in Unicode code points. 15 follows NIST SP 800-63B for passwords
     *                                used as the only factor, which customer passwords are; TGT-21 offers 15 as an
     *                                option for customers and proposes it for staff.
     * @param passwordMaxLength       longer input is refused, never truncated
     * @param recoveryValidity        customer recovery link lifetime (TGT-19: 30 minutes, single use)
     * @param credentialSetupValidity staff credential setup link lifetime (engineering choice: the link is handed over
     *                                by an administrator in person or by an internal channel, which can take a day)
     */
    public record Credentials(@Min(8) @Max(64) @DefaultValue("15") int passwordMinLength,
            @Min(64) @Max(1024) @DefaultValue("256") int passwordMaxLength,
            @NotNull @DefaultValue("30m") Duration recoveryValidity,
            @NotNull @DefaultValue("24h") Duration credentialSetupValidity) {
    }

    /**
     * Public base addresses used in links that leave the system (recovery and credential setup). Required in
     * production; links carry their secret in the URL fragment, which browsers do not send to servers.
     */
    public record Links(URI storeBaseUrl, URI adminBaseUrl) {
    }

    /**
     * @param cookieSecure    whether session and CSRF cookies carry the {@code Secure} attribute. When true, session
     *                        cookies also use the {@code __Host-} prefix. Only the local profile may set this to false,
     *                        because local development runs over plain HTTP; production refuses to start without it.
     * @param allowedOrigins  origins of the storefront and dashboard; state-changing requests from other origins are
     *                        refused (OriginCheckFilter).
     * @param sessions        session lifetimes (proposed targets TGT-15 and TGT-16, not approved).
     * @param staffSecondFactor which staff members must use the second factor (NFR-SEC-008, proposed). There is no
     *                        value that turns it off.
     */
    public record Security(@DefaultValue("true") boolean cookieSecure, @DefaultValue List<URI> allowedOrigins,
            @Valid @NotNull @DefaultValue Sessions sessions,
            @NotNull @DefaultValue("SENSITIVE_PERMISSIONS") StaffSecondFactorPolicy staffSecondFactor) {
    }

    /**
     * @param customerIdle      TGT-15 (proposed): 60 minutes of inactivity
     * @param customerAbsolute  TGT-15 (proposed): 24 hours
     * @param staffIdle         TGT-16 (proposed): 15 minutes of inactivity
     * @param staffAbsolute     TGT-16 (proposed): 8 hours
     * @param secondFactorWindow time allowed between the password and the second factor
     */
    public record Sessions(@NotNull @DefaultValue("60m") Duration customerIdle,
            @NotNull @DefaultValue("24h") Duration customerAbsolute,
            @NotNull @DefaultValue("15m") Duration staffIdle,
            @NotNull @DefaultValue("8h") Duration staffAbsolute,
            @NotNull @DefaultValue("5m") Duration secondFactorWindow) {
    }

    public enum StaffSecondFactorPolicy {
        /** Staff holding any sensitive permission (SECURITY_ARCHITECTURE.md Section 6.2) must use the second factor. */
        SENSITIVE_PERMISSIONS,
        /** Every staff member must use the second factor. */
        ALL_STAFF
    }

    /**
     * @param typeBaseUri prefix of the problem {@code type} URI; the business domain is pending (UBD-37), so a URN is
     *                    used until it is known.
     */
    public record Problem(@NotNull @DefaultValue("urn:commerce:problem:") URI typeBaseUri) {
    }

    /**
     * Keys for data that must be protected even if the database leaks. None is stored in the database.
     *
     * @param dataKey        current AES-256 key (Base64, 32 bytes) encrypting retrievable secrets: TOTP secrets and
     *                       queued recovery links
     * @param dataKeyId      identifier written with each ciphertext so the key can be rotated (1 to 255)
     * @param retiredDataKeys earlier keys by identifier, still accepted for decryption during rotation
     * @param lookupKey      HMAC-SHA-256 key (Base64, at least 32 bytes) for one-way lookups: recovery and setup
     *                       tokens, abuse-counter keys
     */
    public record Crypto(String dataKey, @Min(1) @Max(255) @DefaultValue("1") int dataKeyId,
            @DefaultValue Map<Integer, String> retiredDataKeys, String lookupKey) {
    }
}
