package app.commerce.catalog.internal;

import java.util.ArrayList;
import java.util.List;

/**
 * Publication eligibility (FR-CAT-006, FR-CAT-007, SM-01). The fixed conditions of the design apply always: at least
 * one active category, at least one image, at least one active SKU, and a USD price for every active SKU. The minimum
 * information in both languages (UBD-41, approved by the project owner on 2026-12-08) is a name and a description in
 * Khmer and in English.
 */
final class PublicationRules {

    static final String CATEGORY = "CATEGORY";
    static final String IMAGE = "IMAGE";
    static final String ACTIVE_SKU = "ACTIVE_SKU";
    static final String SKU_PRICE = "SKU_PRICE";

    private PublicationRules() {
    }

    /** What the product has, as counted in the database. */
    record Facts(boolean nameKm, boolean nameEn, boolean descriptionKm, boolean descriptionEn, int activeCategories,
            int images, int activeSkus, int activeSkusWithoutPrice) {
    }

    /** The unmet conditions as stable codes, in a fixed order; empty when the product may be published. */
    static List<String> missing(Facts facts) {
        List<String> missing = new ArrayList<>(missingContent(facts));
        if (facts.activeCategories() < 1) {
            missing.add(CATEGORY);
        }
        if (facts.images() < 1) {
            missing.add(IMAGE);
        }
        if (facts.activeSkus() < 1) {
            missing.add(ACTIVE_SKU);
        }
        if (facts.activeSkusWithoutPrice() > 0) {
            missing.add(SKU_PRICE);
        }
        return missing;
    }

    /** Missing content in either language (FR-LOC-006): shown to staff in every state. */
    static List<String> missingContent(Facts facts) {
        List<String> missing = new ArrayList<>();
        if (!facts.nameKm()) {
            missing.add("NAME_KM");
        }
        if (!facts.nameEn()) {
            missing.add("NAME_EN");
        }
        if (!facts.descriptionKm()) {
            missing.add("DESCRIPTION_KM");
        }
        if (!facts.descriptionEn()) {
            missing.add("DESCRIPTION_EN");
        }
        return missing;
    }
}
