package app.commerce.aftersales.internal;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import app.commerce.audit.ActorType;
import app.commerce.inventory.InventoryReservations;
import app.commerce.ordering.OrderQuery;
import app.commerce.shared.ProblemException;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.web.FieldErrors;

import org.springframework.http.HttpStatus;

/** Small helpers shared by the after-sales services. */
final class AftersalesSupport {

    private AftersalesSupport() {
    }

    /** Trimmed text, or null when blank and optional. */
    static String text(String field, String value, int max, boolean required) {
        if (value == null || value.isBlank()) {
            if (required) {
                throw FieldErrors.invalid(field, "REQUIRED", "This text is required.");
            }
            return null;
        }
        String trimmed = value.strip();
        if (trimmed.length() > max) {
            throw FieldErrors.invalid(field, "TOO_LONG", "At most " + max + " characters.");
        }
        return trimmed;
    }

    /** APPROVE or REJECT. */
    static String decision(String value) {
        if (!"APPROVE".equals(value) && !"REJECT".equals(value)) {
            throw FieldErrors.invalid("decision", value == null ? "REQUIRED" : "INVALID", "Use APPROVE or REJECT.");
        }
        return value;
    }

    /** The signed-in customer's own order; 404 otherwise, so another customer's order is not disclosed. */
    static OrderQuery.OrderSummary ownOrder(OrderQuery orders, String reference) {
        UUID customer = CurrentPrincipal.customer().id();
        return orders.findByReference(reference).filter(o -> customer.equals(o.customerId()))
            .orElseThrow(AftersalesSupport::orderNotFound);
    }

    static OrderQuery.OrderSummary order(OrderQuery orders, String reference) {
        return orders.findByReference(reference).orElseThrow(AftersalesSupport::orderNotFound);
    }

    static ProblemException orderNotFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, AftersalesCodes.ORDER_NOT_FOUND, "The order does not exist.");
    }

    static InventoryReservations.Actor staff(UUID staffId) {
        return new InventoryReservations.Actor(ActorType.STAFF, staffId);
    }

    static Instant instant(ResultSet rs, String column) throws SQLException {
        Timestamp t = rs.getTimestamp(column);
        return t == null ? null : t.toInstant();
    }
}
