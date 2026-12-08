package app.commerce.ordering.internal;

/** Problem and issue codes of checkout and orders (API_SPECIFICATION.md Section 5.4). */
final class OrderCodes {

    static final String CART_NOT_FOUND = "CART_NOT_FOUND";
    static final String PRICE_CHANGED = "PRICE_CHANGED";
    static final String AREA_NOT_SERVED = "AREA_NOT_SERVED";
    static final String PAYMENT_METHOD_NOT_ALLOWED = "PAYMENT_METHOD_NOT_ALLOWED";
    static final String ORDER_NOT_FOUND = "ORDER_NOT_FOUND";
    /** Task 17A: payment must be recorded before delivery confirmation or collection (FR-DLV-007, FR-PUP-007). */
    static final String PAYMENT_NOT_RECORDED = app.commerce.ordering.OrderLifecycle.PAYMENT_NOT_RECORDED;
    /** Task 17A: the recorded amount must be the full amount due (owner decision of 2026-12-08). */
    static final String AMOUNT_MISMATCH = "AMOUNT_MISMATCH";
    /** Task 17A: pickup is offered to signed-in customers only until UBD-25 (owner decision of 2026-12-08). */
    static final String PICKUP_REQUIRES_SIGN_IN = "PICKUP_REQUIRES_SIGN_IN";
    static final String EXCEPTION_NOT_FOUND = "EXCEPTION_NOT_FOUND";

    private OrderCodes() {
    }
}
