package app.commerce.catalog;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * How a SKU is shown in a cart and recorded in an order snapshot (FR-CHK-003, FR-ORD-002): the product's address, its
 * variant values in both languages in option order, and the image to show (the variant's own, else the product's
 * first), if any.
 */
public record SkuDisplay(UUID skuId, String productSlug, List<OptionLabel> options, UUID imageId) {

    public record OptionLabel(Map<String, String> name, Map<String, String> value) {
    }
}
