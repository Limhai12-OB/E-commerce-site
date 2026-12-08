package app.commerce.identity.internal;

import app.commerce.identity.RequestLimits;

import org.springframework.stereotype.Component;

/** {@link RequestLimits} on the identity module's throttle. */
@Component
class RequestLimitsService implements RequestLimits {

    private final Throttle throttle;

    RequestLimitsService(Throttle throttle) {
        this.throttle = throttle;
    }

    @Override
    public void countOrderPlacement(String sourceAddress) {
        throttle.count(Throttle.Scope.ORDER_PLACEMENT_SOURCE, sourceAddress);
    }

    @Override
    public void countCartChange(String sourceAddress) {
        throttle.count(Throttle.Scope.CART_CHANGE_SOURCE, sourceAddress);
    }

    @Override
    public void countInquiry(String sourceAddress) {
        throttle.count(Throttle.Scope.INQUIRY_SOURCE, sourceAddress);
    }

    @Override
    public void checkPickupCodeVerification(String staffId) {
        throttle.check(Throttle.Scope.PICKUP_CODE_STAFF, staffId);
    }

    @Override
    public void countPickupCodeFailure(String staffId) {
        throttle.failure(Throttle.Scope.PICKUP_CODE_STAFF, staffId);
    }
}
