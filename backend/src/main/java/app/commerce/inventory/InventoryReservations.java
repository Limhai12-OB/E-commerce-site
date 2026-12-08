package app.commerce.inventory;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import app.commerce.audit.ActorType;

/**
 * Inventory reservations (SM-04, FR-INV-015 to FR-INV-018, FR-INV-021), owned by the inventory module and used by
 * ordering now and by fulfillment and after-sales later. Every method joins the caller's transaction (MANDATORY), so a
 * reservation is created, released, or consumed together with the order change that caused it, or not at all.
 *
 * <p>Each change writes one ledger movement ({@code RESERVE}, {@code RELEASE}, {@code DEDUCT}) under the balance row
 * lock, in ascending SKU order, so concurrent placements cannot oversell and cannot deadlock on each other.
 */
public interface InventoryReservations {

    /**
     * Reserves every line in full or nothing (FR-INV-015, RULE-RSV-004). A line whose SKU is not offered, is on sales
     * hold, or has less available online stock than requested makes the whole call fail with 409
     * {@code INSUFFICIENT_STOCK}, naming every short line in {@code lines}.
     */
    List<Reservation> reserve(UUID orderId, List<Line> lines, Actor actor);

    /**
     * Releases the order's active reservations (FR-INV-018, FR-INV-019). Reservations already ended are left as they
     * are (FR-INV-017): a second release changes nothing and returns an empty list.
     *
     * @param reason {@code CANCELLED}, {@code EXPIRED}, or {@code UNCOLLECTED_CANCELLED}
     */
    List<Reservation> release(UUID orderId, String reason, Actor actor);

    /**
     * Consumes the reservation of one order line at handover and deducts its units from sellable stock in the same
     * movement (FR-INV-021). A reservation that has already ended is refused with 409 {@code RESERVATION_ENDED}.
     *
     * @param reason {@code DISPATCHED} or {@code COLLECTED}
     */
    Reservation consume(UUID orderLineId, String reason, Actor actor);

    /** The order's reservations, by order line. */
    List<Reservation> forOrder(UUID orderId);

    record Line(UUID orderLineId, UUID skuId, int quantity) {
    }

    /** Who caused the change, for the movement and the audit record; {@code id} is null for guests and the system. */
    record Actor(ActorType type, UUID id) {

        public static Actor system() {
            return new Actor(ActorType.SYSTEM, null);
        }
    }

    record Reservation(UUID id, UUID orderId, UUID orderLineId, UUID skuId, int quantity, String state,
            Instant createdAt, Instant endedAt, String endReason) {
    }
}
