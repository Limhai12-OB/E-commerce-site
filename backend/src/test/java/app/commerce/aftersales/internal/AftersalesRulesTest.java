package app.commerce.aftersales.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import app.commerce.shared.ProblemException;

import org.junit.jupiter.api.Test;

/** Task 18A: input rules of after-sales that need no database. */
class AftersalesRulesTest {

    static ReturnService.LineInput line(UUID id, Integer quantity) {
        return new ReturnService.LineInput(id, quantity);
    }

    static String field(Runnable action) {
        try {
            action.run();
        } catch (ProblemException e) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> errors = (List<Map<String, Object>>) e.properties().get("errors");
            return errors.getFirst().get("field") + ":" + errors.getFirst().get("code");
        }
        throw new AssertionError("no problem raised");
    }

    @Test
    void returnLinesNeedEachOrderLineOnceWithAPositiveQuantity() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        assertThat(ReturnService.lines(List.of(line(a, 1), line(b, 2)), false)).containsExactly(Map.entry(a, 1),
                Map.entry(b, 2));
        assertThat(field(() -> ReturnService.lines(null, false))).isEqualTo("lines:REQUIRED");
        assertThat(field(() -> ReturnService.lines(List.of(), false))).isEqualTo("lines:REQUIRED");
        assertThat(field(() -> ReturnService.lines(List.of(line(null, 1)), false)))
            .isEqualTo("lines[0].orderLineId:REQUIRED");
        assertThat(field(() -> ReturnService.lines(List.of(line(a, 0)), false))).isEqualTo("lines[0].quantity:INVALID");
        assertThat(field(() -> ReturnService.lines(List.of(line(a, null)), false)))
            .isEqualTo("lines[0].quantity:REQUIRED");
        assertThat(field(() -> ReturnService.lines(List.of(line(a, 1), line(a, 1)), false)))
            .isEqualTo("lines[1].orderLineId:DUPLICATE");
        assertThat(field(() -> ReturnService.lines(List.of(line(a, 10000)), false)))
            .isEqualTo("lines[0].quantity:INVALID");
        ReturnService.LineInput[] many = new ReturnService.LineInput[101];
        Arrays.setAll(many, i -> line(UUID.randomUUID(), 1));
        assertThat(field(() -> ReturnService.lines(List.of(many), false))).isEqualTo("lines:TOO_MANY");
    }

    @Test
    void receiptsMayCountZeroForALine() {
        UUID a = UUID.randomUUID();
        assertThat(ReturnService.lines(List.of(line(a, 0)), true)).containsEntry(a, 0);
        assertThat(field(() -> ReturnService.lines(List.of(line(a, -1)), true))).isEqualTo("lines[0].quantity:INVALID");
    }

    @Test
    void decisionsAreApproveOrRejectAndTextIsTrimmedAndBounded() {
        assertThat(AftersalesSupport.decision("APPROVE")).isEqualTo("APPROVE");
        assertThat(AftersalesSupport.decision("REJECT")).isEqualTo("REJECT");
        assertThat(field(() -> AftersalesSupport.decision("approve"))).isEqualTo("decision:INVALID");
        assertThat(field(() -> AftersalesSupport.decision(null))).isEqualTo("decision:REQUIRED");
        assertThat(AftersalesSupport.text("reason", "  why  ", 10, true)).isEqualTo("why");
        assertThat(AftersalesSupport.text("reason", "   ", 10, false)).isNull();
        assertThat(field(() -> AftersalesSupport.text("reason", " ", 10, true))).isEqualTo("reason:REQUIRED");
        assertThat(field(() -> AftersalesSupport.text("reason", "x".repeat(11), 10, true))).isEqualTo("reason:TOO_LONG");
    }

    @Test
    void staffCancellationSourcesAreTheThreeApprovedOnes() {
        assertThat(CancellationService.SOURCES).containsExactlyInAnyOrder("STAFF_DECISION", "FAILED_DELIVERY",
                "UNCOLLECTED_PICKUP");
        assertThat(CancellationService.OPEN_ORDER_STATES).containsExactlyInAnyOrder("PLACED", "CONFIRMED",
                "IN_FULFILLMENT");
        assertThatThrownBy(() -> AftersalesSupport.decision("CANCEL")).isInstanceOf(ProblemException.class);
    }
}
