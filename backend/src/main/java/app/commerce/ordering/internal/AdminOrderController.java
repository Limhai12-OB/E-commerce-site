package app.commerce.ordering.internal;

import java.util.List;
import java.util.UUID;

import app.commerce.shared.web.PageResponse;
import app.commerce.shared.web.Versions;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Staff order management: EP-ORD-05 (search), EP-ORD-06 (detail and history), EP-ORD-07 (confirm), and from Task 17A
 * EP-ORD-08 to EP-ORD-10 (order exceptions) and EP-ORD-11 (offline payment). Permissions are enforced on the service
 * methods (ORDER_VIEW, ORDER_MANAGE, PAYMENT_RECORD).
 */
@RestController
class AdminOrderController {

    private static final String ADMIN = "/api/v1/admin/orders";

    private static final String EXCEPTIONS = "/api/v1/admin/order-exceptions";

    private final OrderService orders;
    private final OrderAdminService admin;

    AdminOrderController(OrderService orders, OrderAdminService admin) {
        this.orders = orders;
        this.admin = admin;
    }

    @GetMapping(ADMIN)
    ResponseEntity<PageResponse<OrderReader.StaffSummary>> search(@RequestParam(required = false) String reference,
            @RequestParam(required = false) String state, @RequestParam(required = false) UUID customerId,
            @RequestParam(required = false) String fulfillmentMethod, @RequestParam(required = false) String phone,
            @RequestParam(required = false) String placedFrom, @RequestParam(required = false) String placedTo,
            @RequestParam(required = false) String sort, @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(orders.search(new OrderService.Filter(
                reference, state, customerId, fulfillmentMethod, phone, placedFrom, placedTo, sort), page, size));
    }

    @GetMapping(ADMIN + "/{reference}")
    ResponseEntity<OrderReader.StaffOrderView> order(@PathVariable String reference) {
        OrderReader.StaffOrderView view = orders.staffOrder(reference);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).eTag(Versions.etag(view.version())).body(view);
    }

    @GetMapping(ADMIN + "/{reference}/history")
    ResponseEntity<List<OrderReader.StaffHistoryEntry>> history(@PathVariable String reference) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(orders.staffHistory(reference));
    }

    @PostMapping(ADMIN + "/{reference}/confirmation")
    ResponseEntity<OrderReader.StaffOrderView> confirm(@PathVariable String reference,
            @RequestHeader(value = "If-Match", required = false) String ifMatch) {
        OrderReader.StaffOrderView view = orders.confirm(reference, ifMatch);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).eTag(Versions.etag(view.version())).body(view);
    }

    @PostMapping(ADMIN + "/{reference}/offline-payments")
    ResponseEntity<OrderReader.StaffOrderView> recordPayment(@PathVariable String reference,
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @RequestBody(required = false) OrderAdminService.PaymentInput input) {
        OrderAdminService.Recorded recorded = admin.recordPayment(reference, key, input);
        OrderReader.StaffOrderView view = orders.staffOrder(reference);
        ResponseEntity.BodyBuilder builder = ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .eTag(Versions.etag(view.version()));
        if (recorded.replayed()) {
            builder.header("Idempotent-Replayed", "true");
        }
        return builder.body(view);
    }

    @GetMapping(EXCEPTIONS)
    ResponseEntity<PageResponse<OrderAdminService.ExceptionView>> exceptions(
            @RequestParam(required = false) String state, @RequestParam(required = false) String orderReference,
            @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(admin.exceptions(state, orderReference, page, size));
    }

    @PostMapping(EXCEPTIONS)
    ResponseEntity<OrderAdminService.ExceptionView> raise(
            @RequestBody(required = false) OrderAdminService.RaiseInput input) {
        OrderAdminService.ExceptionView view = admin.raise(input);
        return ResponseEntity.created(java.net.URI.create(EXCEPTIONS + "/" + view.id()))
            .cacheControl(CacheControl.noStore()).body(view);
    }

    @PostMapping(EXCEPTIONS + "/{id}/resolution")
    ResponseEntity<OrderAdminService.ExceptionView> resolve(@PathVariable UUID id,
            @RequestBody(required = false) OrderAdminService.ResolveInput input) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(admin.resolve(id, input));
    }
}
