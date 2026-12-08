package app.commerce.fulfillment.internal;

import java.time.Duration;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Technical security values for pickup codes (SECURITY_ARCHITECTURE.md Section 8). They are engineering defaults, not
 * business decisions: the attempt limit follows the proposed TGT-20; the verification token lifetime only bounds the
 * time between verifying a code and confirming the handover. There is no code expiry: the business chose no
 * collection deadline (SEL-17, FR-PUP-010).
 *
 * @param maxFailedAttempts  failed verifications of one order before it is flagged for review (TGT-20, proposed: 5)
 * @param verificationValidity lifetime of the verification token returned by EP-PUP-02
 */
@Validated
@ConfigurationProperties("app.pickup")
record PickupProperties(@Min(1) @Max(20) @DefaultValue("5") int maxFailedAttempts,
        @NotNull @DefaultValue("10m") Duration verificationValidity) {
}
