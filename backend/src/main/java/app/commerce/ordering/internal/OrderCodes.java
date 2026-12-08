package app.commerce.ordering.internal;

/** Problem and issue codes of checkout and orders (API_SPECIFICATION.md Section 5.4). */
final class OrderCodes {

    static final String CART_NOT_FOUND = "CART_NOT_FOUND";
    static final String PRICE_CHANGED = "PRICE_CHANGED";
    static final String AREA_NOT_SERVED = "AREA_NOT_SERVED";
    static final String PAYMENT_METHOD_NOT_ALLOWED = "PAYMENT_METHOD_NOT_ALLOWED";
    static final String ORDER_NOT_FOUND = "ORDER_NOT_FOUND";

    private OrderCodes() {
    }
}
