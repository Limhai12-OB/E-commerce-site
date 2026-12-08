package app.commerce.catalog;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Read access to SKUs for other modules (MODULE_DESIGN.md Section 4.7). */
public interface CatalogQuery {

    Optional<SkuSummary> sku(UUID skuId);

    /** The SKUs that exist among {@code skuIds}, by identifier, in one query. */
    Map<UUID, SkuSummary> skus(Collection<UUID> skuIds);

    /**
     * Locks the SKU rows and their product rows with {@code FOR SHARE}, in ascending SKU order, until the caller's
     * transaction ends (MANDATORY). Order placement calls it before pricing (Task 17A): price changes, publication
     * changes, and SKU activation changes update these rows, so they wait for the placement or are seen by it.
     */
    void lockForSale(Collection<UUID> skuIds);

    /** Display facts of the SKUs among {@code skuIds} that exist, in a fixed number of queries. */
    Map<UUID, SkuDisplay> display(Collection<UUID> skuIds);
}
