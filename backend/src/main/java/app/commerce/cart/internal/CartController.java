package app.commerce.cart.internal;

import java.util.UUID;

import app.commerce.cart.CartOwner;
import app.commerce.identity.RequestLimits;
import app.commerce.shared.security.ClientAddress;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * The caller's cart (EP-CRT-01 to EP-CRT-04, and clearing it, added in Task 16A). The cart is found from the session or
 * the guest cookie, never from a client-supplied cart identifier. Responses are never cached.
 */
@RestController
class CartController {

    private static final String PATH = "/api/v1/store/cart";

    private final CartService carts;
    private final RequestLimits limits;

    CartController(CartService carts, RequestLimits limits) {
        this.carts = carts;
        this.limits = limits;
    }

    @GetMapping(PATH)
    ResponseEntity<CartService.CartView> current(HttpServletRequest request, HttpServletResponse response) {
        CartOwner owner = carts.resolve(request, response);
        return ok(carts.view(owner));
    }

    @PostMapping(PATH + "/items")
    ResponseEntity<CartService.CartView> add(@RequestBody CartService.AddInput input, HttpServletRequest request,
            HttpServletResponse response) {
        CartOwner owner = changing(request, response);
        return ok(carts.add(owner, response, input));
    }

    @PatchMapping(path = PATH + "/items/{id}", consumes = {"application/merge-patch+json", "application/json"})
    ResponseEntity<CartService.CartView> change(@PathVariable UUID id, @RequestBody CartService.QuantityInput input,
            HttpServletRequest request, HttpServletResponse response) {
        CartOwner owner = changing(request, response);
        return ok(carts.changeQuantity(owner, id, input));
    }

    @DeleteMapping(PATH + "/items/{id}")
    ResponseEntity<CartService.CartView> remove(@PathVariable UUID id, HttpServletRequest request,
            HttpServletResponse response) {
        CartOwner owner = changing(request, response);
        return ok(carts.remove(owner, id));
    }

    @DeleteMapping(PATH)
    ResponseEntity<Void> clear(HttpServletRequest request, HttpServletResponse response) {
        CartOwner owner = changing(request, response);
        carts.clear(owner);
        return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
    }

    private CartOwner changing(HttpServletRequest request, HttpServletResponse response) {
        limits.countCartChange(ClientAddress.of(request));
        CartOwner owner = carts.resolve(request, response);
        if (!owner.isCustomer()) {
            // Written before any new cookie, so a replacement token issued by the operation wins.
            carts.refreshCookie(request, response);
        }
        return owner;
    }

    private static <T> ResponseEntity<T> ok(T body) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(body);
    }
}
