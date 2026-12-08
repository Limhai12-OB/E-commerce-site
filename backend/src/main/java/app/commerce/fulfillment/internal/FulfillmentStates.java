package app.commerce.fulfillment.internal;

import java.util.Map;
import java.util.Set;

/**
 * The delivery (SM-05) and pickup (SM-06) lifecycles of CORE_WORKFLOWS.md Sections 3.4 and 3.5. Only these transitions
 * exist. Task 17A performs every transition except those into CANCELLED, RETURNED_TO_BUSINESS, and RETURNED_TO_STOCK,
 * which belong to cancellation (Task 18A); they are listed here so that one table describes the lifecycle.
 */
final class FulfillmentStates {

    static final String DELIVERY = "DELIVERY";
    static final String PICKUP = "PICKUP";

    static final String AWAITING_PREPARATION = "AWAITING_PREPARATION";
    static final String PREPARED = "PREPARED";
    static final String ASSIGNED = "ASSIGNED";
    static final String OUT_FOR_DELIVERY = "OUT_FOR_DELIVERY";
    static final String DELIVERED = "DELIVERED";
    static final String FAILED = "FAILED";
    static final String RETURNED_TO_BUSINESS = "RETURNED_TO_BUSINESS";
    static final String READY_FOR_PICKUP = "READY_FOR_PICKUP";
    static final String UNCOLLECTED = "UNCOLLECTED";
    static final String COLLECTED = "COLLECTED";
    static final String RETURNED_TO_STOCK = "RETURNED_TO_STOCK";
    static final String CANCELLED = "CANCELLED";

    private static final Map<String, Set<String>> DELIVERY_NEXT = Map.of(
            AWAITING_PREPARATION, Set.of(PREPARED, CANCELLED),
            PREPARED, Set.of(ASSIGNED, CANCELLED),
            ASSIGNED, Set.of(OUT_FOR_DELIVERY, CANCELLED),
            OUT_FOR_DELIVERY, Set.of(DELIVERED, FAILED),
            FAILED, Set.of(OUT_FOR_DELIVERY, RETURNED_TO_BUSINESS),
            DELIVERED, Set.of(),
            RETURNED_TO_BUSINESS, Set.of(),
            CANCELLED, Set.of());

    private static final Map<String, Set<String>> PICKUP_NEXT = Map.of(
            AWAITING_PREPARATION, Set.of(READY_FOR_PICKUP, CANCELLED),
            READY_FOR_PICKUP, Set.of(COLLECTED, UNCOLLECTED, CANCELLED),
            UNCOLLECTED, Set.of(COLLECTED, RETURNED_TO_STOCK),
            COLLECTED, Set.of(),
            RETURNED_TO_STOCK, Set.of(),
            CANCELLED, Set.of());

    /** States after the stock was deducted (FR-INV-021): a further handover never deducts again. */
    static final Set<String> DEDUCTED = Set.of(OUT_FOR_DELIVERY, DELIVERED, FAILED, RETURNED_TO_BUSINESS, COLLECTED);

    /** Pickup states in which the code can be verified and the goods collected. */
    static final Set<String> COLLECTABLE = Set.of(READY_FOR_PICKUP, UNCOLLECTED);

    private FulfillmentStates() {
    }

    static boolean allowed(String method, String from, String to) {
        Map<String, Set<String>> next = DELIVERY.equals(method) ? DELIVERY_NEXT
                : PICKUP.equals(method) ? PICKUP_NEXT : Map.of();
        return next.getOrDefault(from, Set.of()).contains(to);
    }

    static boolean terminal(String method, String state) {
        Map<String, Set<String>> next = DELIVERY.equals(method) ? DELIVERY_NEXT : PICKUP_NEXT;
        return next.containsKey(state) && next.get(state).isEmpty();
    }

    static Set<String> states(String method) {
        return DELIVERY.equals(method) ? DELIVERY_NEXT.keySet() : PICKUP.equals(method) ? PICKUP_NEXT.keySet() : Set.of();
    }

    /**
     * Preparation is complete when every line is prepared in full (FR-DLV-002, FR-PUP-003, FR-PUP-004). There is no
     * partial fulfillment and no substitution (FR-ORD-009).
     */
    static boolean fullyPrepared(java.util.List<int[]> quantities) {
        return !quantities.isEmpty() && quantities.stream().allMatch(q -> q[1] == q[0]);
    }

    /** Operations staff may take next, for the dashboard; the server checks each operation again. */
    static java.util.List<String> actions(String method, String state, boolean preparationStarted, boolean prepared,
            boolean failureReviewed) {
        java.util.List<String> actions = new java.util.ArrayList<>();
        if (AWAITING_PREPARATION.equals(state)) {
            if (!preparationStarted) {
                actions.add("START_PREPARATION");
            }
            actions.add("RECORD_PREPARED_QUANTITY");
            if (prepared) {
                actions.add(DELIVERY.equals(method) ? "MARK_PREPARED" : "MARK_READY_FOR_PICKUP");
            }
        } else if (PREPARED.equals(state)) {
            actions.add("ASSIGN");
        } else if (ASSIGNED.equals(state)) {
            actions.add("REASSIGN");
            actions.add("DISPATCH");
        } else if (OUT_FOR_DELIVERY.equals(state)) {
            actions.add("RECORD_DELIVERY_OUTCOME");
        } else if (FAILED.equals(state) && !failureReviewed) {
            actions.add("RESCHEDULE");
        } else if (READY_FOR_PICKUP.equals(state) || UNCOLLECTED.equals(state)) {
            actions.add("VERIFY_CODE");
            actions.add("SEND_REMINDER");
            if (UNCOLLECTED.equals(state)) {
                actions.add("RECORD_REVIEW");
            }
        }
        return actions;
    }
}
