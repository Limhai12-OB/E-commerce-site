package app.commerce.shared.security;

import java.util.Arrays;
import java.util.Optional;

/**
 * The fixed permission catalogue of docs/04-system-architecture/SECURITY_ARCHITECTURE.md Section 6.2. The same codes
 * are inserted into the {@code permission} table by migration ({@code PermissionCatalogueIT} keeps both identical).
 * Roles are configurable; permissions are not. "Sensitive" permissions trigger the staff second factor (NFR-SEC-008).
 */
public enum Permission {

    CATALOG_MANAGE("PG-CAT", false),
    PRICE_CHANGE("PG-PRC", true),
    INVENTORY_VIEW("PG-INV", false),
    INVENTORY_RECEIVE("PG-INV", false),
    INVENTORY_COUNT("PG-INV", false),
    INVENTORY_INSPECT("PG-INV", false),
    ADJUSTMENT_REQUEST("PG-ADJ", true),
    ADJUSTMENT_APPROVE("PG-ADJ", true),
    ADJUSTMENT_EXECUTE("PG-ADJ", true),
    SALES_HOLD_MANAGE("PG-ADJ", true),
    TRANSFER_REQUEST("PG-TRF", false),
    TRANSFER_RECORD("PG-TRF", true),
    TRANSFER_APPROVE("PG-TRF", true),
    ORDER_VIEW("PG-ORD", false),
    ORDER_MANAGE("PG-ORD", false),
    FULFILLMENT_MANAGE("PG-FUL", false),
    PICKUP_HANDOVER("PG-PUP", false),
    CANCELLATION_DECIDE("PG-CAN", false),
    RETURN_DECIDE("PG-RET", false),
    SUPPORT_HANDLE("PG-SUP", false),
    CUSTOMER_VIEW("PG-CUS", true),
    CUSTOMER_EDIT("PG-CUS", true),
    STAFF_MANAGE("PG-STF", true),
    ACCESS_APPROVE("PG-ACC", true),
    OVERSIGHT_CONFIGURE("PG-ACC", true),
    SETTINGS_MANAGE("PG-SET", false),
    REPORT_OPERATIONS("PG-RPT", false),
    REPORT_PERFORMANCE("PG-RPT", false),
    REPORT_SALES("PG-RPT", true),
    /** Task 19A (owner decision of 2026-12-08): CSV export, always together with the report's own permission. */
    REPORT_EXPORT("PG-RPT", true),
    AUDIT_VIEW("PG-AUD", true),
    MIGRATION_IMPORT("PG-MIG", true),
    MIGRATION_APPROVE("PG-MIG", true),
    PAYMENT_VIEW("PG-PAY", true),
    PAYMENT_RECORD("PG-PAY", true),
    REFUND_REQUEST("PG-REF", true),
    REFUND_APPROVE("PG-REF", true),
    REFUND_EXECUTE("PG-REF", true),
    FINANCE_RECONCILE("PG-FIN", true);

    private final String group;
    private final boolean sensitive;

    Permission(String group, boolean sensitive) {
        this.group = group;
        this.sensitive = sensitive;
    }

    public String group() {
        return group;
    }

    public boolean sensitive() {
        return sensitive;
    }

    /** The Spring Security authority name, identical to the code. */
    public String authority() {
        return name();
    }

    public static Optional<Permission> fromCode(String code) {
        return Arrays.stream(values()).filter(p -> p.name().equals(code)).findFirst();
    }
}
