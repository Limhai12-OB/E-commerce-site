package app.commerce.catalog;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

/**
 * Customer-facing availability, derived only from available online stock (FR-STO-005, FR-CAT-010). Implemented by the
 * inventory module, which depends on the catalog; the catalog only declares what it needs, so it never depends on
 * inventory. Exact quantities are not exposed.
 */
public interface StockIndicator {

    /** The SKUs among {@code skuIds} that have available online stock and are not on sales hold. */
    Set<UUID> available(Collection<UUID> skuIds);
}
