package app.commerce.catalog;

/** Problem codes of the catalog module (API_SPECIFICATION.md Section 7B). */
public final class CatalogCodes {

    public static final String SLUG_IN_USE = "SLUG_IN_USE";
    public static final String CATEGORY_CYCLE = "CATEGORY_CYCLE";
    public static final String CATEGORY_NOT_ACTIVE = "CATEGORY_NOT_ACTIVE";
    /** The category still has child categories or products, or retiring it would leave a published product without one. */
    public static final String CATEGORY_IN_USE = "CATEGORY_IN_USE";
    public static final String SKU_CODE_IN_USE = "SKU_CODE_IN_USE";
    public static final String DUPLICATE_VARIANT = "DUPLICATE_VARIANT";
    public static final String INVALID_OPTION_COMBINATION = "INVALID_OPTION_COMBINATION";
    /** Options cannot be added or removed once SKUs exist; values used by a SKU cannot be removed. */
    public static final String OPTIONS_IN_USE = "OPTIONS_IN_USE";
    public static final String PUBLICATION_REQUIREMENTS_NOT_MET = "PUBLICATION_REQUIREMENTS_NOT_MET";
    public static final String PRICE_REQUIRED = "PRICE_REQUIRED";
    public static final String LAST_ACTIVE_SKU = "LAST_ACTIVE_SKU";
    public static final String LAST_IMAGE = "LAST_IMAGE";
    public static final String ARCHIVAL_BLOCKED = "ARCHIVAL_BLOCKED";
    public static final String UNSUPPORTED_IMAGE = "UNSUPPORTED_IMAGE";
    public static final String IMAGE_TOO_LARGE = "IMAGE_TOO_LARGE";
    public static final String STORAGE_NOT_CONFIGURED = "STORAGE_NOT_CONFIGURED";
    /** AWS-01: the configured object store failed (timeout, access denied, unavailable). */
    public static final String STORAGE_UNAVAILABLE = "STORAGE_UNAVAILABLE";

    private CatalogCodes() {
    }
}
