package app.commerce.fulfillment.internal;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

/** SM-05, SM-06 (CORE_WORKFLOWS_AND_STATE_MACHINES.md) and the pickup code format. */
class FulfillmentRulesTest {

    @Test
    void deliveryFollowsSm05() {
        assertThat(FulfillmentStates.allowed("DELIVERY", "AWAITING_PREPARATION", "PREPARED")).isTrue();
        assertThat(FulfillmentStates.allowed("DELIVERY", "PREPARED", "ASSIGNED")).isTrue();
        assertThat(FulfillmentStates.allowed("DELIVERY", "ASSIGNED", "OUT_FOR_DELIVERY")).isTrue();
        assertThat(FulfillmentStates.allowed("DELIVERY", "OUT_FOR_DELIVERY", "DELIVERED")).isTrue();
        assertThat(FulfillmentStates.allowed("DELIVERY", "OUT_FOR_DELIVERY", "FAILED")).isTrue();
        assertThat(FulfillmentStates.allowed("DELIVERY", "FAILED", "OUT_FOR_DELIVERY")).isTrue();
        // No skipping, no going back, nothing after a terminal state, no cancellation after dispatch.
        assertThat(FulfillmentStates.allowed("DELIVERY", "AWAITING_PREPARATION", "OUT_FOR_DELIVERY")).isFalse();
        assertThat(FulfillmentStates.allowed("DELIVERY", "PREPARED", "AWAITING_PREPARATION")).isFalse();
        assertThat(FulfillmentStates.allowed("DELIVERY", "OUT_FOR_DELIVERY", "CANCELLED")).isFalse();
        assertThat(FulfillmentStates.allowed("DELIVERY", "DELIVERED", "FAILED")).isFalse();
        assertThat(FulfillmentStates.allowed("DELIVERY", "AWAITING_PREPARATION", "READY_FOR_PICKUP")).isFalse();
        assertThat(FulfillmentStates.terminal("DELIVERY", "DELIVERED")).isTrue();
        assertThat(FulfillmentStates.terminal("DELIVERY", "FAILED")).isFalse();
    }

    @Test
    void pickupFollowsSm06() {
        assertThat(FulfillmentStates.allowed("PICKUP", "AWAITING_PREPARATION", "READY_FOR_PICKUP")).isTrue();
        assertThat(FulfillmentStates.allowed("PICKUP", "READY_FOR_PICKUP", "COLLECTED")).isTrue();
        assertThat(FulfillmentStates.allowed("PICKUP", "READY_FOR_PICKUP", "UNCOLLECTED")).isTrue();
        assertThat(FulfillmentStates.allowed("PICKUP", "UNCOLLECTED", "COLLECTED")).isTrue();
        assertThat(FulfillmentStates.allowed("PICKUP", "AWAITING_PREPARATION", "COLLECTED")).isFalse();
        assertThat(FulfillmentStates.allowed("PICKUP", "COLLECTED", "UNCOLLECTED")).isFalse();
        assertThat(FulfillmentStates.allowed("PICKUP", "READY_FOR_PICKUP", "OUT_FOR_DELIVERY")).isFalse();
        assertThat(FulfillmentStates.allowed("SHIPPING", "AWAITING_PREPARATION", "PREPARED")).isFalse();
        assertThat(FulfillmentStates.terminal("PICKUP", "COLLECTED")).isTrue();
        assertThat(FulfillmentStates.COLLECTABLE).containsExactlyInAnyOrder("READY_FOR_PICKUP", "UNCOLLECTED");
    }

    @Test
    void preparationIsCompleteOnlyWhenEveryLineIsPreparedInFull() {
        assertThat(FulfillmentStates.fullyPrepared(List.of(new int[] {2, 2}, new int[] {1, 1}))).isTrue();
        assertThat(FulfillmentStates.fullyPrepared(List.of(new int[] {2, 2}, new int[] {1, 0}))).isFalse();
        assertThat(FulfillmentStates.fullyPrepared(List.of())).isFalse();
    }

    @Test
    void allowedActionsFollowTheState() {
        assertThat(FulfillmentStates.actions("DELIVERY", "AWAITING_PREPARATION", false, false, false))
            .containsExactly("START_PREPARATION", "RECORD_PREPARED_QUANTITY");
        assertThat(FulfillmentStates.actions("PICKUP", "AWAITING_PREPARATION", true, true, false))
            .containsExactly("RECORD_PREPARED_QUANTITY", "MARK_READY_FOR_PICKUP");
        assertThat(FulfillmentStates.actions("DELIVERY", "FAILED", true, true, true)).isEmpty();
        assertThat(FulfillmentStates.actions("DELIVERY", "DELIVERED", true, true, false)).isEmpty();
        assertThat(FulfillmentStates.actions("PICKUP", "UNCOLLECTED", true, true, false)).contains("RECORD_REVIEW");
    }

    @Test
    void pickupCodesAreEightRandomDigitsShownInTwoGroups() {
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            String code = PickupCodeFormat.generate();
            assertThat(code).matches("[0-9]{8}");
            seen.add(code);
        }
        assertThat(seen).as("no repetition in a small sample of 10^8 values").hasSizeGreaterThan(990);
        assertThat(PickupCodeFormat.display("01234567")).isEqualTo("0123 4567");
        assertThat(PickupCodeFormat.normalize("0123 4567")).contains("01234567");
        assertThat(PickupCodeFormat.normalize("0123-4567")).contains("01234567");
        assertThat(PickupCodeFormat.normalize("1234567")).isEmpty();
        assertThat(PickupCodeFormat.normalize("1234 567a")).isEmpty();
        assertThat(PickupCodeFormat.normalize("１２３４５６７８")).as("ASCII digits only").isEmpty();
        assertThat(PickupCodeFormat.normalize(null)).isEmpty();
    }
}
