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
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Staff order management: EP-ORD-05 (search), EP-ORD-06 (detail and history), EP-ORD-07 (confirm). Permissions are
 * enforced on the service methods (ORDER_VIEW, ORDER_MANAGE).
 */
@RestController
class AdminOrderController {

    private static final String ADMIN = "/api/v1/admin/orders";

    private final OrderService orders;

    AdminOrderController(OrderService orders) {
        this.orders = orders;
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
}
