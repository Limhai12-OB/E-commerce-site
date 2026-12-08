package app.commerce.fulfillment.internal;

import java.net.URI;
import java.util.UUID;

import app.commerce.shared.web.PageResponse;
import app.commerce.shared.web.Versions;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Staff fulfillment API (API_SPECIFICATION.md Section 7D): EP-FUL-01 to EP-FUL-03, EP-DLV-01 to EP-DLV-08, EP-PUP-01
 * to EP-PUP-05, and the customer's pickup code. Permissions are checked on the service methods. Responses carry
 * personal data and are never cached; mutations return the fulfillment with its new {@code ETag}.
 */
@RestController
class FulfillmentController {

    private static final String FULFILLMENTS = "/api/v1/admin/fulfillments";
    private static final String PICKUPS = "/api/v1/admin/pickups";
    private static final String PARTIES = "/api/v1/admin/delivery-parties";

    private final FulfillmentService fulfillment;
    private final PickupService pickups;
    private final DeliveryPartyService parties;

    FulfillmentController(FulfillmentService fulfillment, PickupService pickups, DeliveryPartyService parties) {
        this.fulfillment = fulfillment;
        this.pickups = pickups;
        this.parties = parties;
    }

    // ---- fulfillment queues and details -------------------------------------------------------------------------

    @GetMapping(FULFILLMENTS)
    ResponseEntity<PageResponse<FulfillmentService.Summary>> list(@RequestParam(required = false) String method,
            @RequestParam(required = false) String state, @RequestParam(required = false) String reference,
            @RequestParam(required = false) String sort, @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(fulfillment.list(method, state, reference, sort, page, size));
    }

    @PostMapping(FULFILLMENTS)
    ResponseEntity<FulfillmentService.DetailView> initialize(
            @RequestBody(required = false) FulfillmentService.InitializeInput input) {
        FulfillmentService.Initialized result = fulfillment.initializeFor(input);
        ResponseEntity.BodyBuilder builder = result.created()
                ? ResponseEntity.created(URI.create(FULFILLMENTS + "/" + result.view().id()))
                : ResponseEntity.status(HttpStatus.OK);
        return builder.cacheControl(CacheControl.noStore()).eTag(Versions.etag(result.view().version()))
            .body(result.view());
    }

    @GetMapping(FULFILLMENTS + "/{id}")
    ResponseEntity<FulfillmentService.DetailView> get(@PathVariable UUID id) {
        return view(fulfillment.get(id));
    }

    @GetMapping(FULFILLMENTS + "/{id}/history")
    ResponseEntity<FulfillmentService.HistoryView> history(@PathVariable UUID id) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(fulfillment.history(id));
    }

    // ---- preparation --------------------------------------------------------------------------------------------

    @PostMapping(FULFILLMENTS + "/{id}/preparation-start")
    ResponseEntity<FulfillmentService.DetailView> start(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch) {
        return view(fulfillment.startPreparation(id, ifMatch));
    }

    @PutMapping(FULFILLMENTS + "/{id}/lines/{orderLineId}")
    ResponseEntity<FulfillmentService.DetailView> line(@PathVariable UUID id, @PathVariable UUID orderLineId,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @RequestBody(required = false) FulfillmentService.LineInput input) {
        return view(fulfillment.recordLine(id, orderLineId, ifMatch, input));
    }

    @PostMapping(FULFILLMENTS + "/{id}/preparation")
    ResponseEntity<FulfillmentService.DetailView> prepared(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch) {
        return view(fulfillment.markPrepared(id, ifMatch));
    }

    // ---- delivery -----------------------------------------------------------------------------------------------

    @PostMapping(FULFILLMENTS + "/{id}/assignment")
    ResponseEntity<FulfillmentService.DetailView> assign(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @RequestBody(required = false) FulfillmentService.AssignInput input) {
        return view(fulfillment.assign(id, ifMatch, input));
    }

    @PostMapping(FULFILLMENTS + "/{id}/dispatch")
    ResponseEntity<FulfillmentService.DetailView> dispatch(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch) {
        return view(fulfillment.dispatch(id, ifMatch));
    }

    @PostMapping(FULFILLMENTS + "/{id}/delivery-outcome")
    ResponseEntity<FulfillmentService.DetailView> outcome(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @RequestBody(required = false) FulfillmentService.OutcomeInput input) {
        return view(fulfillment.recordOutcome(id, ifMatch, input));
    }

    @PostMapping(FULFILLMENTS + "/{id}/reschedule")
    ResponseEntity<FulfillmentService.DetailView> reschedule(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @RequestBody(required = false) FulfillmentService.RescheduleInput input) {
        return view(fulfillment.reschedule(id, ifMatch, input));
    }

    @GetMapping(PARTIES)
    ResponseEntity<PageResponse<DeliveryPartyService.PartyView>> parties(
            @RequestParam(required = false) Boolean active, @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(parties.list(active, page, size));
    }

    @PostMapping(PARTIES)
    ResponseEntity<DeliveryPartyService.PartyView> createParty(
            @RequestBody(required = false) DeliveryPartyService.PartyInput input) {
        DeliveryPartyService.PartyView view = parties.create(input);
        return ResponseEntity.created(URI.create(PARTIES + "/" + view.id())).cacheControl(CacheControl.noStore())
            .eTag(Versions.etag(view.version())).body(view);
    }

    @GetMapping(PARTIES + "/{id}")
    ResponseEntity<DeliveryPartyService.PartyView> party(@PathVariable UUID id) {
        DeliveryPartyService.PartyView view = parties.get(id);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).eTag(Versions.etag(view.version())).body(view);
    }

    @PutMapping(PARTIES + "/{id}")
    ResponseEntity<DeliveryPartyService.PartyView> updateParty(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @RequestBody(required = false) DeliveryPartyService.PartyInput input) {
        DeliveryPartyService.PartyView view = parties.update(id, ifMatch, input);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).eTag(Versions.etag(view.version())).body(view);
    }

    @GetMapping(PARTIES + "/{id}/report")
    ResponseEntity<DeliveryPartyService.ReportView> report(@PathVariable UUID id,
            @RequestParam(required = false) String from, @RequestParam(required = false) String to) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(parties.report(id, from, to));
    }

    // ---- pickup -------------------------------------------------------------------------------------------------

    @PostMapping(FULFILLMENTS + "/{id}/ready")
    ResponseEntity<FulfillmentService.DetailView> ready(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch) {
        return view(fulfillment.markReady(id, ifMatch));
    }

    @PostMapping(PICKUPS + "/code-verifications")
    ResponseEntity<PickupService.Verified> verify(@RequestBody(required = false) PickupService.VerifyInput input) {
        PickupService.Result result = pickups.verify(input);
        if (result.refusal() != null) {
            // Thrown after the verification transaction committed, so failed attempts stay counted.
            throw result.refusal();
        }
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(result.verified());
    }

    @PostMapping(PICKUPS + "/{id}/collection")
    ResponseEntity<FulfillmentService.DetailView> collect(@PathVariable UUID id,
            @RequestBody(required = false) PickupService.CollectInput input) {
        return view(pickups.collect(id, input));
    }

    @PostMapping(PICKUPS + "/{id}/reminders")
    ResponseEntity<FulfillmentService.DetailView> remind(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @RequestBody(required = false) FulfillmentService.FollowUpInput input) {
        return view(fulfillment.remind(id, ifMatch, input));
    }

    @PostMapping(PICKUPS + "/{id}/reviews")
    ResponseEntity<FulfillmentService.DetailView> review(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @RequestBody(required = false) FulfillmentService.ReviewInput input) {
        return view(fulfillment.review(id, ifMatch, input));
    }

    @PostMapping(PICKUPS + "/{id}/code-flag-clearance")
    ResponseEntity<FulfillmentService.DetailView> clearFlag(@PathVariable UUID id,
            @RequestBody(required = false) PickupService.ClearInput input) {
        pickups.clearFlag(id, input);
        return view(fulfillment.get(id));
    }

    // ---- customer -----------------------------------------------------------------------------------------------

    @GetMapping("/api/v1/store/orders/{reference}/pickup-code")
    ResponseEntity<PickupService.CodeView> pickupCode(@PathVariable String reference) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(pickups.reveal(reference));
    }

    private static ResponseEntity<FulfillmentService.DetailView> view(FulfillmentService.DetailView view) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).eTag(Versions.etag(view.version())).body(view);
    }
}
