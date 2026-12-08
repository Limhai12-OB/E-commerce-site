package app.commerce.aftersales.internal;

import java.util.List;

import app.commerce.ordering.OrderQuery;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** After-sales history of one order (FR-RET-012): EP-ORD-05 for the customer, EP-ASL-01 for staff. */
@Service
class AftersalesQueryService {

    private final ReturnPeriod period;
    private final OrderQuery orders;
    private final CancellationService cancellations;
    private final ReturnService returns;
    private final ReturnedGoodsService returnedGoods;

    AftersalesQueryService(OrderQuery orders, CancellationService cancellations, ReturnService returns,
            ReturnedGoodsService returnedGoods, ReturnPeriod period) {
        this.period = period;
        this.orders = orders;
        this.cancellations = cancellations;
        this.returns = returns;
        this.returnedGoods = returnedGoods;
    }

    /**
     * @param returnEligibility Task 19A: the return period for a completed order (null before completion); a request
     *                          is accepted only while {@code open}
     */
    record CustomerView(String orderReference, List<CancellationService.CustomerView> cancellationRequests,
            List<ReturnService.CustomerView> returns, ReturnPeriod.Eligibility returnEligibility) {
    }

    /**
     * @param recovery failed-delivery recovery status, null unless a failed delivery was cancelled. Refunds do not
     *                 exist yet (UBD-21), so none is listed.
     */
    record StaffView(String orderReference, String orderState, String paymentState,
            List<CancellationService.StaffView> cancellations, List<ReturnService.StaffView> returns,
            List<ReturnedGoodsService.ItemView> returnedGoods, ReturnedGoodsService.Recovery recovery) {
    }

    @Transactional(readOnly = true)
    public CustomerView forCustomer(String reference) {
        OrderQuery.OrderSummary order = AftersalesSupport.ownOrder(orders, reference);
        return new CustomerView(order.reference(), cancellations.forCustomer(order.id()),
                returns.forCustomer(order.id()),
                "COMPLETED".equals(order.state()) ? period.eligibility(order.completedAt()) : null);
    }

    @PreAuthorize("hasAuthority('ORDER_VIEW')")
    @Transactional(readOnly = true)
    public StaffView forStaff(String reference) {
        OrderQuery.OrderSummary order = AftersalesSupport.order(orders, reference);
        return new StaffView(order.reference(), order.state(), order.paymentState(), cancellations.forOrder(order.id()),
                returns.forOrder(order.id()), returnedGoods.forOrder(order.id()), returnedGoods.recovery(order.id()));
    }

    /** The customer's view of one request just created on their order. */
    CancellationService.CustomerView customerCancellation(String reference, java.util.UUID id) {
        return forCustomer(reference).cancellationRequests().stream().filter(c -> c.id().equals(id)).findFirst()
            .orElseThrow();
    }

    ReturnService.CustomerView customerReturn(String reference, java.util.UUID id) {
        return forCustomer(reference).returns().stream().filter(r -> r.id().equals(id)).findFirst().orElseThrow();
    }
}
