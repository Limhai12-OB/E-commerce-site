package app.commerce.ordering.internal;

import java.util.Map;
import java.util.Set;

/**
 * The order lifecycle SM-02 (CORE_WORKFLOWS.md Section 3.1, FR-ORD-004). Only these transitions exist; Completed,
 * Cancelled, and Expired are final (RULE-ORD-014). Task 16A performs placement and PLACED to CONFIRMED; the other
 * transitions belong to fulfillment and after-sales and are checked here for them.
 */
final class OrderStates {

    static final String PLACED = "PLACED";
    static final String CONFIRMED = "CONFIRMED";
    static final String IN_FULFILLMENT = "IN_FULFILLMENT";
    static final String COMPLETED = "COMPLETED";
    static final String CANCELLED = "CANCELLED";
    static final String EXPIRED = "EXPIRED";

    private static final Map<String, Set<String>> NEXT = Map.of(
            PLACED, Set.of(CONFIRMED, EXPIRED, CANCELLED),
            CONFIRMED, Set.of(IN_FULFILLMENT, CANCELLED),
            IN_FULFILLMENT, Set.of(COMPLETED, CANCELLED),
            COMPLETED, Set.of(),
            CANCELLED, Set.of(),
            EXPIRED, Set.of());

    private OrderStates() {
    }

    static boolean allowed(String from, String to) {
        return NEXT.getOrDefault(from, Set.of()).contains(to);
    }

    static boolean terminal(String state) {
        return NEXT.containsKey(state) && NEXT.get(state).isEmpty();
    }
}
