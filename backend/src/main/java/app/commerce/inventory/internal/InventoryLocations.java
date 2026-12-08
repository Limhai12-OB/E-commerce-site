package app.commerce.inventory.internal;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.inventory.InventoryCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.text.Texts;
import app.commerce.shared.web.FieldErrors;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The inventory location (FR-INV-001): exactly one active location in Release 1, created at setup. Every stock
 * operation works on it; until it exists, they answer 409 {@code INVENTORY_LOCATION_NOT_CONFIGURED}.
 */
@Service
class InventoryLocations {

    private static final Pattern CODE = Pattern.compile("[A-Z0-9]+([_-][A-Z0-9]+)*");

    private final JdbcClient jdbc;
    private final AuditLog audit;

    InventoryLocations(JdbcClient jdbc, AuditLog audit) {
        this.jdbc = jdbc;
        this.audit = audit;
    }

    record LocationView(UUID id, String code, String name, boolean active, Instant createdAt) {
    }

    /** The active location; the unique partial index guarantees there is at most one. */
    UUID active() {
        return jdbc.sql("select id from inventory_location where is_active").query(UUID.class).optional()
            .orElseThrow(() -> new ProblemException(HttpStatus.CONFLICT,
                    InventoryCodes.INVENTORY_LOCATION_NOT_CONFIGURED,
                    "The inventory location has not been set up yet."));
    }

    @PreAuthorize("hasAnyAuthority('INVENTORY_VIEW', 'SETTINGS_MANAGE')")
    @Transactional(readOnly = true)
    public List<LocationView> list() {
        return jdbc.sql("select * from inventory_location order by created_at, id")
            .query((rs, n) -> new LocationView(rs.getObject("id", UUID.class), rs.getString("code"),
                    rs.getString("name"), rs.getBoolean("is_active"), rs.getTimestamp("created_at").toInstant()))
            .list();
    }

    @PreAuthorize("hasAuthority('SETTINGS_MANAGE')")
    @Transactional
    public LocationView create(String codeInput, String nameInput) {
        UUID actor = CurrentPrincipal.staffId();
        String code = codeInput == null ? "" : codeInput.strip().toUpperCase(java.util.Locale.ROOT);
        if (code.isEmpty() || code.length() > 40 || !CODE.matcher(code).matches()) {
            throw FieldErrors.invalid("code", "INVALID_CODE",
                    "Use capital letters and digits, separated by single - or _, up to 40 characters.");
        }
        String name = nameInput == null ? null : Texts.cleanOrNull(nameInput);
        if (name == null || name.isEmpty() || Texts.codePoints(name) > 200) {
            throw FieldErrors.invalid("name", "REQUIRED", "A name of up to 200 characters is required.");
        }
        UUID id;
        try {
            id = jdbc.sql("insert into inventory_location (code, name) values (:code, :name) returning id")
                .param("code", code).param("name", name).query(UUID.class).single();
        } catch (DuplicateKeyException e) {
            throw new ProblemException(HttpStatus.CONFLICT, InventoryCodes.LOCATION_ALREADY_CONFIGURED,
                    "The inventory location already exists; Release 1 has exactly one.");
        }
        audit.record(AuditEntry.staff(actor, "INVENTORY_LOCATION_CREATED").resource("INVENTORY_LOCATION", id)
            .next(Map.of("code", code, "name", name)).build());
        return list().stream().filter(l -> l.id().equals(id)).findFirst().orElseThrow();
    }
}
