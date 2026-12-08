package app.commerce.aftersales.internal;

/** Problem codes of the after-sales module (API_SPECIFICATION.md Section 7E). */
final class AftersalesCodes {

    static final String ORDER_NOT_FOUND = "ORDER_NOT_FOUND";
    static final String CANCELLATION_REQUEST_NOT_FOUND = "CANCELLATION_REQUEST_NOT_FOUND";
    /** One open request per order (DATA_DICTIONARY.md Section 5.12). */
    static final String CANCELLATION_REQUEST_EXISTS = "CANCELLATION_REQUEST_EXISTS";
    /** The order is cancelled, expired, or completed. */
    static final String CANCELLATION_NOT_ALLOWED = "CANCELLATION_NOT_ALLOWED";
    /** The staff cancellation source does not match the fulfillment state. */
    static final String CANCELLATION_SOURCE_MISMATCH = "CANCELLATION_SOURCE_MISMATCH";
    static final String RETURN_NOT_FOUND = "RETURN_NOT_FOUND";
    /** Returns are for delivered or collected orders only (FR-RET-007). */
    static final String RETURN_NOT_ALLOWED = "RETURN_NOT_ALLOWED";
    static final String QUANTITY_EXCEEDS_RETURNABLE = "QUANTITY_EXCEEDS_RETURNABLE";
    static final String RETURNED_GOODS_NOT_FOUND = "RETURNED_GOODS_NOT_FOUND";
    /** No goods are expected back for this order (no cancelled failed delivery). */
    static final String RECOVERY_NOT_EXPECTED = "RECOVERY_NOT_EXPECTED";
    static final String ALREADY_INSPECTED = "ALREADY_INSPECTED";

    private AftersalesCodes() {
    }

    /** Task 19A (UBD-20): no return period is set, so no return may be requested. */
    static final String RETURN_PERIOD_NOT_CONFIGURED = "RETURN_PERIOD_NOT_CONFIGURED";

    /** Task 19A (UBD-20): the order was completed longer ago than the return period. */
    static final String RETURN_PERIOD_ENDED = "RETURN_PERIOD_ENDED";
}
