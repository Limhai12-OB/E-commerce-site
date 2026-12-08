package app.commerce.aftersales.internal;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import app.commerce.shared.web.PageResponse;
import app.commerce.shared.web.Versions;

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
 * After-sales API (API_SPECIFICATION.md Section 7E): EP-ORD-03 to EP-ORD-05 for customers; EP-CAN-01 to EP-CAN-04,
 * EP-RET-01 to EP-RET-07, and EP-ASL-01 for staff. Permissions are checked on the service methods; customer endpoints
 * check ownership. Responses are never cached.
 */
@RestController
class AftersalesController {

    private static final String STORE_ORDERS = "/api/v1/store/orders";
    private static final String ADMIN = "/api/v1/admin";

    private final CancellationService cancellations;
    private final ReturnService returns;
    private final ReturnedGoodsService returnedGoods;
    private final AftersalesQueryService queries;

    AftersalesController(CancellationService cancellations, ReturnService returns, ReturnedGoodsService returnedGoods,
            AftersalesQueryService queries) {
        this.cancellations = cancellations;
        this.returns = returns;
        this.returnedGoods = returnedGoods;
        this.queries = queries;
    }

    // ---- customer -----------------------------------------------------------------------------------------------

    @PostMapping(STORE_ORDERS + "/{reference}/cancellation-requests")
    ResponseEntity<CancellationService.CustomerView> requestCancellation(@PathVariable String reference,
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @RequestBody(required = false) CancellationService.RequestInput input) {
        CancellationService.Created created = cancellations.requestByCustomer(reference, key, input);
        return created(created.replayed(), queries.customerCancellation(reference, created.id()));
    }

    @PostMapping(STORE_ORDERS + "/{reference}/return-requests")
    ResponseEntity<ReturnService.CustomerView> requestReturn(@PathVariable String reference,
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @RequestBody(required = false) ReturnService.RequestInput input) {
        ReturnService.Created created = returns.requestByCustomer(reference, key, input);
        return created(created.replayed(), queries.customerReturn(reference, created.id()));
    }

    @GetMapping(STORE_ORDERS + "/{reference}/after-sales")
    ResponseEntity<AftersalesQueryService.CustomerView> customerAftersales(@PathVariable String reference) {
        return ok(queries.forCustomer(reference));
    }

    // ---- cancellation -------------------------------------------------------------------------------------------

    @GetMapping(ADMIN + "/cancellation-requests")
    ResponseEntity<PageResponse<CancellationService.StaffView>> cancellationRequests(
            @RequestParam(required = false) String state, @RequestParam(required = false) String orderReference,
            @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        return ok(cancellations.list(state, orderReference, page, size));
    }

    @GetMapping(ADMIN + "/cancellation-requests/{id}")
    ResponseEntity<CancellationService.StaffView> cancellationRequest(@PathVariable UUID id) {
        return ok(cancellations.get(id));
    }

    @PostMapping(ADMIN + "/cancellation-requests/{id}/decision")
    ResponseEntity<CancellationService.StaffView> decideCancellation(@PathVariable UUID id,
            @RequestBody(required = false) CancellationService.DecisionInput input) {
        return ok(cancellations.decide(id, input));
    }

    @PostMapping(ADMIN + "/orders/{reference}/cancellation")
    ResponseEntity<CancellationService.StaffView> cancelOrder(@PathVariable String reference,
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @RequestBody(required = false) CancellationService.StaffCancellationInput input) {
        CancellationService.Created created = cancellations.cancelByStaff(reference, key, input);
        return created(created.replayed(), cancellations.written(created.id()),
                ADMIN + "/cancellation-requests/" + created.id());
    }

    @PostMapping(ADMIN + "/orders/{reference}/cancellation-requests")
    ResponseEntity<CancellationService.StaffView> requestCancellationOnBehalf(@PathVariable String reference,
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @RequestBody(required = false) CancellationService.RequestInput input) {
        CancellationService.Created created = cancellations.requestOnBehalf(reference, key, input);
        return created(created.replayed(), cancellations.written(created.id()),
                ADMIN + "/cancellation-requests/" + created.id());
    }

    // ---- returns ------------------------------------------------------------------------------------------------

    @GetMapping(ADMIN + "/returns")
    ResponseEntity<PageResponse<ReturnService.StaffView>> returnRequests(@RequestParam(required = false) String state,
            @RequestParam(required = false) String orderReference, @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return ok(returns.list(state, orderReference, page, size));
    }

    @GetMapping(ADMIN + "/returns/{id}")
    ResponseEntity<ReturnService.StaffView> returnRequest(@PathVariable UUID id) {
        ReturnService.StaffView view = returns.get(id);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).eTag(Versions.etag(view.version())).body(view);
    }

    @PostMapping(ADMIN + "/orders/{reference}/return-requests")
    ResponseEntity<ReturnService.StaffView> requestReturnOnBehalf(@PathVariable String reference,
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @RequestBody(required = false) ReturnService.RequestInput input) {
        ReturnService.Created created = returns.requestOnBehalf(reference, key, input);
        return created(created.replayed(), returns.written(created.id()), ADMIN + "/returns/" + created.id());
    }

    @PostMapping(ADMIN + "/returns/{id}/decision")
    ResponseEntity<ReturnService.StaffView> decideReturn(@PathVariable UUID id,
            @RequestBody(required = false) ReturnService.DecisionInput input) {
        return ok(returns.decide(id, input));
    }

    @PostMapping(ADMIN + "/returns/{id}/goods-receipt")
    ResponseEntity<ReturnService.StaffView> receiveReturn(@PathVariable UUID id,
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @RequestBody(required = false) ReturnService.ReceiptInput input) {
        return ok(returns.receive(id, key, input));
    }

    // ---- returned goods -----------------------------------------------------------------------------------------

    @PostMapping(ADMIN + "/returned-goods")
    ResponseEntity<List<ReturnedGoodsService.ItemView>> receiveRecovery(
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @RequestBody(required = false) ReturnedGoodsService.RecoveryInput input) {
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore())
            .body(returnedGoods.receiveRecovery(key, input));
    }

    @GetMapping(ADMIN + "/returned-goods")
    ResponseEntity<PageResponse<ReturnedGoodsService.ItemView>> returnedGoods(
            @RequestParam(required = false) String status, @RequestParam(required = false) String sourceType,
            @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        return ok(returnedGoods.list(status, sourceType, page, size));
    }

    @GetMapping(ADMIN + "/returned-goods/expected")
    ResponseEntity<List<ReturnedGoodsService.Expected>> expectedGoods() {
        return ok(returnedGoods.expected());
    }

    @GetMapping(ADMIN + "/returned-goods/{id}")
    ResponseEntity<ReturnedGoodsService.ItemView> returnedGoodsItem(@PathVariable UUID id) {
        return ok(returnedGoods.get(id));
    }

    @PostMapping(ADMIN + "/returned-goods/{id}/inspection")
    ResponseEntity<ReturnedGoodsService.ItemView> inspect(@PathVariable UUID id,
            @RequestBody(required = false) ReturnedGoodsService.InspectionInput input) {
        return ok(returnedGoods.inspect(id, input));
    }

    // ---- order view ---------------------------------------------------------------------------------------------

    @GetMapping(ADMIN + "/orders/{reference}/after-sales")
    ResponseEntity<AftersalesQueryService.StaffView> staffAftersales(@PathVariable String reference) {
        return ok(queries.forStaff(reference));
    }

    private static <T> ResponseEntity<T> ok(T body) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(body);
    }

    private static <T> ResponseEntity<T> created(boolean replayed, T body) {
        return created(replayed, body, null);
    }

    private static <T> ResponseEntity<T> created(boolean replayed, T body, String location) {
        ResponseEntity.BodyBuilder builder = ResponseEntity.status(HttpStatus.CREATED)
            .cacheControl(CacheControl.noStore());
        if (location != null) {
            builder.location(URI.create(location));
        }
        if (replayed) {
            builder.header("Idempotent-Replayed", "true");
        }
        return builder.body(body);
    }
}
