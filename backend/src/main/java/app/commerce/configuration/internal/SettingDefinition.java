package app.commerce.configuration.internal;

import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import app.commerce.shared.security.Permission;

import tools.jackson.databind.JsonNode;

/**
 * The registry of business settings (Task 14 brief Section 16). Only settings whose meaning is established by the
 * requirements exist; there is no free key-value editor and no technical property can be changed through it. Every
 * key starts unset (null): no business value is invented. Each definition states its schema, visibility, the
 * permission needed to change it, whether a change needs approval, and the open business dependency if any.
 */
enum SettingDefinition {

    BUSINESS_DISPLAY_NAME("business.display_name", "localized-text-v1", Visibility.PUBLIC, true, null,
            "FR-ADM-005", "The business name is decided by the business; until set, the storefront shows no name."),
    BUSINESS_CONTACT_CHANNELS("business.contact_channels", "contact-channels-v1", Visibility.PUBLIC, true, null,
            "FR-SPT-002", "Contact channels shown to customers; none is shown until set."),
    CUSTOMER_POLICY_LINKS("customer.policy_links", "policy-links-v1", Visibility.PUBLIC, true, null,
            "FR-STO-007", "Links to customer policy pages. Link only pages the business has approved and published."),
    PICKUP_WAITING_LEVEL_HOURS("pickup.waiting_level_hours", "positive-hours-v1", Visibility.RESTRICTED, false,
            "BA-A04", "FR-PUP-009", "Optional waiting level for uncollected pickups. Its value needs Business Owner"
                    + " approval and has effect only with pickup orders (later milestone); not editable yet."),
    RETURN_PERIOD_DAYS("returns.period_days", "positive-days-v1", Visibility.RESTRICTED, true, "UBD-20",
            "FR-RET-007", "Return period in days from order completion (owner decision of 2026-12-08). No default:"
                    + " until set, return requests are refused (RETURN_PERIOD_NOT_CONFIGURED)."),
    DELIVERY_PRICING("delivery.pricing", "undecided", Visibility.RESTRICTED, false, "UBD-14",
            "FR-ADM-005", "Owner decision of 2026-12-08 (UBD-14): delivery is free (USD 0.00) for now, applied in"
                    + " code. A charged pricing model needs a new decision before this setting can be edited.");

    enum Visibility {
        /** Shown on the storefront without sign-in (EP-CFG-08). */
        PUBLIC,
        /** Staff with SETTINGS_MANAGE only. */
        RESTRICTED
    }

    private final String key;
    private final String schema;
    private final Visibility visibility;
    private final boolean editable;
    private final String dependency;
    private final String requirement;
    private final String description;

    SettingDefinition(String key, String schema, Visibility visibility, boolean editable, String dependency,
            String requirement, String description) {
        this.key = key;
        this.schema = schema;
        this.visibility = visibility;
        this.editable = editable;
        this.dependency = dependency;
        this.requirement = requirement;
        this.description = description;
    }

    String key() {
        return key;
    }

    String schema() {
        return schema;
    }

    Visibility visibility() {
        return visibility;
    }

    boolean editable() {
        return editable;
    }

    String dependency() {
        return dependency;
    }

    String requirement() {
        return requirement;
    }

    String description() {
        return description;
    }

    Permission permission() {
        return Permission.SETTINGS_MANAGE;
    }

    /** No setting of this milestone needs independent approval to change (the one that would is not editable). */
    boolean approvalRequired() {
        return false;
    }

    static Optional<SettingDefinition> of(String key) {
        return Arrays.stream(values()).filter(d -> d.key.equals(key)).findFirst();
    }

    static List<String> keys() {
        return Arrays.stream(values()).map(SettingDefinition::key).toList();
    }

    static final Set<String> HTTPS = Set.of("https");

    static boolean httpsUrl(JsonNode node) {
        if (node == null || !node.isString() || node.asString().length() > 500) {
            return false;
        }
        try {
            URI uri = URI.create(node.asString());
            return HTTPS.contains(uri.getScheme()) && uri.getHost() != null && uri.getUserInfo() == null;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
