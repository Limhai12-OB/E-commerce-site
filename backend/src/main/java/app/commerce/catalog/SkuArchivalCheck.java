package app.commerce.catalog;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Conditions owned by other modules that prevent archiving a product (FR-CAT-009: no SKU with active reservations or
 * open orders). Implemented by the inventory module (reservations) and later by ordering (open orders).
 */
public interface SkuArchivalCheck {

    /** Reasons, as stable codes, why these SKUs cannot be archived now; empty when nothing prevents it. */
    List<String> blockers(Collection<UUID> skuIds);
}
