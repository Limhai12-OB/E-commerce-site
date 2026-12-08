package app.commerce.configuration.internal;

import java.util.List;
import java.util.UUID;

import app.commerce.shared.web.Versions;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/** Service areas and pickup location (EP-CFG-03 to EP-CFG-07; the pickup list is added in Task 16A). */
@RestController
class FulfillmentSettingsController {

    private static final String ADMIN = "/api/v1/admin";

    private final FulfillmentSettingsService service;

    FulfillmentSettingsController(FulfillmentSettingsService service) {
        this.service = service;
    }

    @GetMapping(ADMIN + "/service-areas")
    List<FulfillmentSettingsService.AreaView> areas() {
        return service.areas();
    }

    @PostMapping(ADMIN + "/service-areas")
    ResponseEntity<FulfillmentSettingsService.AreaView> createArea(
            @RequestBody FulfillmentSettingsService.AreaInput input) {
        var view = service.createArea(input);
        return ResponseEntity.status(HttpStatus.CREATED).header(HttpHeaders.ETAG, Versions.etag(view.version()))
            .body(view);
    }

    @PutMapping(ADMIN + "/service-areas/{id}")
    ResponseEntity<FulfillmentSettingsService.AreaView> updateArea(@PathVariable UUID id,
            @RequestHeader(name = HttpHeaders.IF_MATCH, required = false) String ifMatch,
            @RequestBody FulfillmentSettingsService.AreaInput input) {
        var view = service.updateArea(id, ifMatch, input);
        return ResponseEntity.ok().header(HttpHeaders.ETAG, Versions.etag(view.version())).body(view);
    }

    @GetMapping(ADMIN + "/pickup-locations")
    List<FulfillmentSettingsService.PickupView> pickupLocations() {
        return service.pickupLocations();
    }

    @PostMapping(ADMIN + "/pickup-locations")
    ResponseEntity<FulfillmentSettingsService.PickupView> createPickup(
            @RequestBody FulfillmentSettingsService.PickupInput input) {
        var view = service.createPickup(input);
        return ResponseEntity.status(HttpStatus.CREATED).header(HttpHeaders.ETAG, Versions.etag(view.version()))
            .body(view);
    }

    @PutMapping(ADMIN + "/pickup-locations/{id}")
    ResponseEntity<FulfillmentSettingsService.PickupView> updatePickup(@PathVariable UUID id,
            @RequestHeader(name = HttpHeaders.IF_MATCH, required = false) String ifMatch,
            @RequestBody FulfillmentSettingsService.PickupInput input) {
        var view = service.updatePickup(id, ifMatch, input);
        return ResponseEntity.ok().header(HttpHeaders.ETAG, Versions.etag(view.version())).body(view);
    }
}
