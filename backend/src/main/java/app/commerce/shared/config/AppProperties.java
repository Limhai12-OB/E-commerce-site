package app.commerce.shared.config;

import java.net.URI;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Technical application settings under {@code app.*}. Business settings are not configured here; they live in the
 * database and are managed through the dashboard (NFR-CFG-004).
 */
@Validated
@ConfigurationProperties("app")
public record AppProperties(@Valid @NotNull @DefaultValue Security security, @Valid @NotNull @DefaultValue Problem problem) {

    /**
     * @param cookieSecure whether session and CSRF cookies carry the {@code Secure} attribute. When true, session
     *                     cookies also use the {@code __Host-} prefix. Only the local profile may set this to false,
     *                     because local development runs over plain HTTP; production refuses to start without it.
     */
    public record Security(@DefaultValue("true") boolean cookieSecure) {
    }

    /**
     * @param typeBaseUri prefix of the problem {@code type} URI; the business domain is pending (UBD-37), so a URN is
     *                    used until it is known.
     */
    public record Problem(@NotNull @DefaultValue("urn:commerce:problem:") URI typeBaseUri) {
    }
}
