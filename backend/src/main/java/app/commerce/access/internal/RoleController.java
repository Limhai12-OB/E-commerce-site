package app.commerce.access.internal;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import app.commerce.shared.web.Versions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Roles and the permission catalogue, EP-ROL-01 to EP-ROL-04 (API_SPECIFICATION.md Section 6.3). */
@RestController
@RequestMapping("/api/v1/admin")
class RoleController {

    private final RoleService roles;

    RoleController(RoleService roles) {
        this.roles = roles;
    }

    record CreateRole(@NotBlank @Pattern(regexp = "[A-Z][A-Z0-9_]{1,49}") String code,
            @NotBlank @Size(max = 100) String name, @Size(max = 500) String description) {
    }

    record SetPermissions(@NotNull List<String> permissions, @NotBlank @Size(max = 1000) String reason) {
    }

    @GetMapping("/roles")
    List<RoleService.RoleView> list() {
        return roles.list();
    }

    @PostMapping("/roles")
    ResponseEntity<RoleService.RoleView> create(@Valid @RequestBody CreateRole body) {
        var role = roles.create(body.code(), body.name(), body.description());
        return ResponseEntity.created(URI.create("/api/v1/admin/roles/" + role.id()))
            .eTag(Versions.etag(role.version())).body(role);
    }

    @GetMapping("/roles/{id}")
    ResponseEntity<RoleService.RoleView> get(@PathVariable UUID id) {
        var role = roles.get(id);
        return ResponseEntity.ok().eTag(Versions.etag(role.version())).body(role);
    }

    @PutMapping("/roles/{id}/permissions")
    ResponseEntity<RoleService.PermissionChangeResult> setPermissions(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @Valid @RequestBody SetPermissions body) {
        var result = roles.setPermissions(id, Versions.required(ifMatch), body.permissions(), body.reason());
        return ResponseEntity.status(result.grantRequest() == null ? HttpStatus.OK : HttpStatus.ACCEPTED)
            .eTag(Versions.etag(result.role().version())).body(result);
    }

    @GetMapping("/permissions")
    List<RoleService.PermissionView> permissions() {
        return roles.permissions();
    }
}
