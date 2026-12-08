package app.commerce.identity.internal;

import java.util.List;
import java.util.UUID;

import app.commerce.shared.web.Versions;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/** Saved addresses of the signed-in customer (EP-ACC-04 to EP-ACC-07). */
@RestController
class CustomerAddressController {

    private static final String PATH = "/api/v1/store/account/addresses";

    private final CustomerAddressService addresses;

    CustomerAddressController(CustomerAddressService addresses) {
        this.addresses = addresses;
    }

    @GetMapping(PATH)
    ResponseEntity<List<CustomerAddressService.AddressView>> list() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(addresses.list());
    }

    @PostMapping(PATH)
    ResponseEntity<CustomerAddressService.AddressView> create(
            @RequestBody CustomerAddressService.AddressInput input) {
        var view = addresses.create(input);
        return ResponseEntity.status(HttpStatus.CREATED).header(HttpHeaders.ETAG, Versions.etag(view.version()))
            .body(view);
    }

    @PutMapping(PATH + "/{id}")
    ResponseEntity<CustomerAddressService.AddressView> update(@PathVariable UUID id,
            @RequestHeader(name = HttpHeaders.IF_MATCH, required = false) String ifMatch,
            @RequestBody CustomerAddressService.AddressInput input) {
        var view = addresses.update(id, ifMatch, input);
        return ResponseEntity.ok().header(HttpHeaders.ETAG, Versions.etag(view.version())).body(view);
    }

    @DeleteMapping(PATH + "/{id}")
    ResponseEntity<Void> delete(@PathVariable UUID id) {
        addresses.delete(id);
        return ResponseEntity.noContent().build();
    }
}
