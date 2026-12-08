package app.commerce.configuration;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Fulfillment configuration for checkout (FR-CHK-009 to FR-CHK-011, FR-CHK-014): the delivery service areas and the
 * pickup location set up by staff, and the delivery charge. Nothing is assumed: with no active area, delivery is not
 * offered; with no active pickup location, pickup is not offered (POLICY_NOT_CONFIGURED at placement).
 */
public interface FulfillmentConfiguration {

    /** Active delivery service areas. */
    List<ServiceArea> activeServiceAreas();

    /**
     * The active area that serves this address, matched on province and, where the area lists districts, district
     * (case and spacing ignored). Empty when the address is outside every area (FR-CHK-009).
     */
    Optional<ServiceArea> areaFor(String province, String district);

    /** The pickup location offered at checkout: one in Release 1. */
    Optional<PickupLocation> activePickupLocation();

    /**
     * The delivery charge for a delivery order. Owner decision of 2026-12-08 (UBD-14): delivery is free, USD 0.00.
     * Never a placeholder for an undecided value (FR-CHK-014).
     */
    DeliveryCharge deliveryCharge();

    record ServiceArea(UUID id, String code, Map<String, String> name) {
    }

    record PickupLocation(UUID id, Map<String, String> name, Map<String, String> address,
            Map<String, String> collectionHours) {
    }

    /** @param basis why this amount applies, for example {@code FREE_DELIVERY} */
    record DeliveryCharge(BigDecimal amount, String currency, String basis) {
    }
}
