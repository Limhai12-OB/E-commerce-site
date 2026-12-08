package app.commerce.fulfillment.internal;

/** Problem codes of delivery and pickup (API_SPECIFICATION.md Section 7D). */
final class FulfillmentCodes {

    static final String FULFILLMENT_NOT_FOUND = "FULFILLMENT_NOT_FOUND";
    static final String FULFILLMENT_METHOD_MISMATCH = "FULFILLMENT_METHOD_MISMATCH";
    static final String PREPARATION_INCOMPLETE = "PREPARATION_INCOMPLETE";
    static final String LINE_NOT_FOUND = "LINE_NOT_FOUND";
    static final String DELIVERY_PARTY_NOT_FOUND = "DELIVERY_PARTY_NOT_FOUND";
    static final String DELIVERY_PARTY_EXISTS = "DELIVERY_PARTY_EXISTS";
    static final String PICKUP_CODE_INVALID = "PICKUP_CODE_INVALID";
    static final String PICKUP_CODE_LOCKED = "PICKUP_CODE_LOCKED";
    static final String PICKUP_ALREADY_COLLECTED = "PICKUP_ALREADY_COLLECTED";
    static final String VERIFICATION_REQUIRED = "VERIFICATION_REQUIRED";
    static final String PICKUP_CODE_NOT_AVAILABLE = "PICKUP_CODE_NOT_AVAILABLE";
    static final String NOT_FLAGGED = "NOT_FLAGGED";

    private FulfillmentCodes() {
    }
}
