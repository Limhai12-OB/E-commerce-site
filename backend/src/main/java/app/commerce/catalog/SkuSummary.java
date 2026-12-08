package app.commerce.catalog;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * What other modules may know about a SKU (MODULE_DESIGN.md Section 4.7, {@code CatalogQuery}).
 *
 * @param productState DRAFT, PUBLISHED, WITHDRAWN, or ARCHIVED (SM-01)
 * @param priceAmount  current USD price; {@code null} until set
 */
public record SkuSummary(UUID id, UUID productId, String skuCode, String productState, boolean active,
        BigDecimal priceAmount, String currency, Integer lowStockLevel, String nameKm, String nameEn) {

    public boolean archived() {
        return "ARCHIVED".equals(productState);
    }

    /** Offered for sale apart from stock: published, active, and priced (FR-CAT-010). */
    public boolean offered() {
        return "PUBLISHED".equals(productState) && active && priceAmount != null;
    }
}
