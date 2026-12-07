package app.commerce.configuration.internal;

import java.time.Duration;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import app.commerce.audit.AuditRecordView;
import app.commerce.shared.web.Versions;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import tools.jackson.databind.JsonNode;

/** EP-CFG-01, EP-CFG-02, EP-CFG-08, and the Task 14 amendments GET one setting and its history. */
@RestController
class SettingsController {

    private final SettingsService settings;

    SettingsController(SettingsService settings) {
        this.settings = settings;
    }

    /** {@code value} may be null to clear the setting; the member itself is required. */
    record SettingUpdate(@NotNull JsonNode value) {
    }

    @GetMapping("/api/v1/admin/settings")
    List<SettingsService.SettingView> list() {
        return settings.list();
    }

    @GetMapping("/api/v1/admin/settings/{key}")
    ResponseEntity<SettingsService.SettingView> get(@PathVariable String key) {
        var view = settings.get(key);
        return ResponseEntity.ok().eTag(Versions.etag(view.version())).body(view);
    }

    @PutMapping("/api/v1/admin/settings/{key}")
    ResponseEntity<SettingsService.SettingView> update(@PathVariable String key,
            @RequestHeader(value = "If-Match", required = false) String ifMatch, @Valid @RequestBody SettingUpdate body) {
        var view = settings.update(key, Versions.required(ifMatch), body.value());
        return ResponseEntity.ok().eTag(Versions.etag(view.version())).body(view);
    }

    @GetMapping("/api/v1/admin/settings/{key}/history")
    List<AuditRecordView> history(@PathVariable String key) {
        return settings.history(key);
    }

    /** Public and cacheable for a short time; changes appear within the cache period. */
    @GetMapping("/api/v1/public/storefront-settings")
    ResponseEntity<SettingsService.PublicSettings> publicSettings() {
        return ResponseEntity.ok().cacheControl(CacheControl.maxAge(Duration.ofMinutes(5)).cachePublic())
            .body(settings.publicSettings());
    }
}
