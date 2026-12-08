package app.commerce.ordering.internal;

import java.net.URI;
import java.util.List;

import app.commerce.cart.CartOwner;
import app.commerce.cart.Carts;
import app.commerce.identity.RequestLimits;
import app.commerce.shared.security.ClientAddress;
import app.commerce.shared.web.PageResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Storefront checkout and the customer's orders: EP-CHK-01 (options), EP-CHK-02 (quote), EP-CHK-03 (place order),
 * EP-ORD-01 and EP-ORD-02 (own orders). Responses carry personal data and are never cached.
 */
@RestController
class CheckoutController {

    private static final String STORE = "/api/v1/store";

    private final CheckoutService checkout;
    private final OrderService orders;
    private final Carts carts;
    private final RequestLimits limits;

    CheckoutController(CheckoutService checkout, OrderService orders, Carts carts, RequestLimits limits) {
        this.checkout = checkout;
        this.orders = orders;
        this.carts = carts;
        this.limits = limits;
    }

    @GetMapping(STORE + "/checkout/options")
    ResponseEntity<CheckoutService.OptionsView> options() {
        boolean customer = app.commerce.shared.security.CurrentPrincipal.authentication()
            .map(a -> a.getPrincipal() instanceof app.commerce.shared.security.CustomerPrincipal).orElse(false);
        return ok(checkout.options(customer));
    }

    @PostMapping(STORE + "/checkout/quotes")
    ResponseEntity<CheckoutService.QuoteView> quote(@RequestBody(required = false) CheckoutService.QuoteInput input,
            HttpServletRequest request, HttpServletResponse response) {
        CartOwner owner = carts.resolve(request, response);
        return ok(checkout.quote(owner, input));
    }

    @PostMapping(STORE + "/orders")
    ResponseEntity<OrderReader.CustomerOrderView> place(
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @RequestBody CheckoutService.PlaceInput input, HttpServletRequest request, HttpServletResponse response) {
        limits.countOrderPlacement(ClientAddress.of(request));
        CartOwner owner = carts.resolve(request, response);
        CheckoutService.Placement placement = checkout.place(owner, key, input);
        OrderReader.CustomerOrderView view = checkout.placed(placement.orderId());
        ResponseEntity.BodyBuilder builder = ResponseEntity.status(HttpStatus.CREATED)
            .cacheControl(CacheControl.noStore());
        if (owner.isCustomer()) {
            builder.location(URI.create(STORE + "/orders/" + view.reference()));
        }
        if (placement.replayed()) {
            builder.header("Idempotent-Replayed", "true");
        }
        return builder.body(view);
    }

    @GetMapping(STORE + "/orders")
    ResponseEntity<PageResponse<OrderReader.Summary>> myOrders(@RequestParam(required = false) String state,
            @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        return ok(orders.myOrders(state, page, size));
    }

    @GetMapping(STORE + "/orders/{reference}")
    ResponseEntity<OrderReader.CustomerOrderView> myOrder(@PathVariable String reference) {
        return ok(orders.myOrder(reference));
    }

    @GetMapping(STORE + "/orders/{reference}/history")
    ResponseEntity<List<OrderReader.HistoryEntry>> myOrderHistory(@PathVariable String reference) {
        return ok(orders.myOrderHistory(reference));
    }

    private static <T> ResponseEntity<T> ok(T body) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(body);
    }
}
