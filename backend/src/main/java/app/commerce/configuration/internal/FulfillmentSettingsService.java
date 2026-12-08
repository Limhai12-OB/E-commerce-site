package app.commerce.configuration.internal;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.configuration.FulfillmentConfiguration;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.text.Texts;
import app.commerce.shared.web.FieldErrors;
import app.commerce.shared.web.Versions;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Delivery service areas and the pickup location (EP-CFG-03 to EP-CFG-07), entered by staff with
 * {@code SETTINGS_MANAGE}. No area, location, address, or hours is invented (UBD-13, UBD-32, UBD-33); checkout offers
 * a method only once it is configured. Every change is audited with its previous and new values.
 */
@Service
class FulfillmentSettingsService implements FulfillmentConfiguration {

    static final int MAX_PROVINCES = 30;
    static final int MAX_DISTRICTS = 200;

    private static final TypeReference<Map<String, String>> LABEL = new TypeReference<>() {
    };
    private static final TypeReference<Map<String, List<String>>> DEFINITION = new TypeReference<>() {
    };

    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final AuditLog audit;
    private final Clock clock;

    FulfillmentSettingsService(JdbcClient jdbc, JsonMapper json, AuditLog audit, Clock clock) {
        this.jdbc = jdbc;
        this.json = json;
        this.audit = audit;
        this.clock = clock;
    }

    record AreaInput(String code, Map<String, String> name, Definition definition, Boolean active) {
    }

    /** Provinces (at least one) and, optionally, the districts within them that are served. */
    record Definition(List<String> provinces, List<String> districts) {
    }

    record AreaView(UUID id, String code, Map<String, String> name, Definition definition, boolean active,
            Instant updatedAt, long version) {
    }

    record PickupInput(Map<String, String> name, Map<String, String> address, Map<String, String> collectionHours,
            Boolean active) {
    }

    record PickupView(UUID id, Map<String, String> name, Map<String, String> address,
            Map<String, String> collectionHours, boolean active, Instant updatedAt, long version) {
    }

    // ---- FulfillmentConfiguration ------------------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<ServiceArea> activeServiceAreas() {
        return jdbc.sql("select * from service_area where is_active order by code").query(this::areaRow).list().stream()
            .map(a -> new ServiceArea(a.id(), a.code(), a.name())).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ServiceArea> areaFor(String province, String district) {
        String p = norm(province);
        String d = norm(district);
        if (p == null) {
            return Optional.empty();
        }
        for (AreaView area : jdbc.sql("select * from service_area where is_active order by code").query(this::areaRow)
            .list()) {
            boolean provinceMatches = area.definition().provinces().stream().map(FulfillmentSettingsService::norm)
                .anyMatch(p::equals);
            List<String> districts = area.definition().districts();
            boolean districtMatches = districts == null || districts.isEmpty()
                    || (d != null && districts.stream().map(FulfillmentSettingsService::norm).anyMatch(d::equals));
            if (provinceMatches && districtMatches) {
                return Optional.of(new ServiceArea(area.id(), area.code(), area.name()));
            }
        }
        return Optional.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PickupLocation> activePickupLocation() {
        return jdbc.sql("select * from pickup_location where is_active").query(this::pickupRow).optional()
            .map(p -> new PickupLocation(p.id(), p.name(), p.address(), p.collectionHours()));
    }

    @Override
    public DeliveryCharge deliveryCharge() {
        return new DeliveryCharge(new BigDecimal("0.00"), "USD", "FREE_DELIVERY");
    }

    // ---- service areas -----------------------------------------------------------------------------------------

    @PreAuthorize("hasAuthority('SETTINGS_MANAGE')")
    @Transactional(readOnly = true)
    public List<AreaView> areas() {
        return jdbc.sql("select * from service_area order by code").query(this::areaRow).list();
    }

    @PreAuthorize("hasAuthority('SETTINGS_MANAGE')")
    @Transactional
    public AreaView createArea(AreaInput input) {
        String code = code(input.code());
        Map<String, String> name = label("name", input.name(), 100);
        Definition definition = definition(input.definition());
        boolean active = input.active() == null || input.active();
        if (jdbc.sql("select count(*) from service_area where code = :code").param("code", code).query(Long.class)
            .single() > 0) {
            throw FieldErrors.invalid("code", "DUPLICATE", "Another service area has this code.");
        }
        UUID id = jdbc.sql("""
                insert into service_area (code, name, definition, is_active)
                values (:code, cast(:name as jsonb), cast(:definition as jsonb), :active) returning id""")
            .param("code", code).param("name", json.writeValueAsString(name))
            .param("definition", json.writeValueAsString(definition)).param("active", active)
            .query(UUID.class).single();
        AreaView created = area(id);
        audit.record(AuditEntry.staff(CurrentPrincipal.staffId(), "SERVICE_AREA_CREATED").resource("SERVICE_AREA", id)
            .next(areaValues(created)).build());
        return created;
    }

    @PreAuthorize("hasAuthority('SETTINGS_MANAGE')")
    @Transactional
    public AreaView updateArea(UUID id, String ifMatch, AreaInput input) {
        long expected = Versions.required(ifMatch);
        AreaView before = jdbc.sql("select * from service_area where id = :id for update").param("id", id)
            .query(this::areaRow).optional().orElseThrow(FulfillmentSettingsService::notFound);
        Versions.check(expected, before.version());
        if (input.code() != null && !code(input.code()).equals(before.code())) {
            throw FieldErrors.invalid("code", "NOT_EDITABLE", "The code of a service area cannot change.");
        }
        Map<String, String> name = label("name", input.name(), 100);
        Definition definition = definition(input.definition());
        boolean active = input.active() == null ? before.active() : input.active();
        jdbc.sql("""
                update service_area set name = cast(:name as jsonb), definition = cast(:definition as jsonb),
                    is_active = :active, updated_at = :now, version = version + 1 where id = :id""")
            .param("name", json.writeValueAsString(name)).param("definition", json.writeValueAsString(definition))
            .param("active", active).param("now", Timestamp.from(clock.instant())).param("id", id).update();
        AreaView after = area(id);
        audit.record(AuditEntry.staff(CurrentPrincipal.staffId(), "SERVICE_AREA_UPDATED").resource("SERVICE_AREA", id)
            .previous(areaValues(before)).next(areaValues(after)).build());
        return after;
    }

    // ---- pickup location ---------------------------------------------------------------------------------------

    @PreAuthorize("hasAuthority('SETTINGS_MANAGE')")
    @Transactional(readOnly = true)
    public List<PickupView> pickupLocations() {
        return jdbc.sql("select * from pickup_location order by created_at, id").query(this::pickupRow).list();
    }

    @PreAuthorize("hasAuthority('SETTINGS_MANAGE')")
    @Transactional
    public PickupView createPickup(PickupInput input) {
        Map<String, String> name = label("name", input.name(), 100);
        Map<String, String> address = label("address", input.address(), 500);
        Map<String, String> hours = input.collectionHours() == null ? null
                : label("collectionHours", input.collectionHours(), 300);
        boolean active = Boolean.TRUE.equals(input.active());
        lockPickup();
        requireNoOtherActive(active, null);
        UUID id = jdbc.sql("""
                insert into pickup_location (name, address, collection_hours, is_active)
                values (cast(:name as jsonb), cast(:address as jsonb), cast(:hours as jsonb), :active) returning id""")
            .param("name", json.writeValueAsString(name)).param("address", json.writeValueAsString(address))
            .param("hours", hours == null ? null : json.writeValueAsString(hours)).param("active", active)
            .query(UUID.class).single();
        PickupView created = pickup(id);
        audit.record(AuditEntry.staff(CurrentPrincipal.staffId(), "PICKUP_LOCATION_CREATED")
            .resource("PICKUP_LOCATION", id).next(pickupValues(created)).build());
        return created;
    }

    @PreAuthorize("hasAuthority('SETTINGS_MANAGE')")
    @Transactional
    public PickupView updatePickup(UUID id, String ifMatch, PickupInput input) {
        long expected = Versions.required(ifMatch);
        lockPickup();
        PickupView before = jdbc.sql("select * from pickup_location where id = :id for update").param("id", id)
            .query(this::pickupRow).optional().orElseThrow(FulfillmentSettingsService::notFound);
        Versions.check(expected, before.version());
        Map<String, String> name = label("name", input.name(), 100);
        Map<String, String> address = label("address", input.address(), 500);
        Map<String, String> hours = input.collectionHours() == null ? null
                : label("collectionHours", input.collectionHours(), 300);
        boolean active = input.active() == null ? before.active() : input.active();
        requireNoOtherActive(active, id);
        jdbc.sql("""
                update pickup_location set name = cast(:name as jsonb), address = cast(:address as jsonb),
                    collection_hours = cast(:hours as jsonb), is_active = :active, updated_at = :now,
                    version = version + 1 where id = :id""")
            .param("name", json.writeValueAsString(name)).param("address", json.writeValueAsString(address))
            .param("hours", hours == null ? null : json.writeValueAsString(hours)).param("active", active)
            .param("now", Timestamp.from(clock.instant())).param("id", id).update();
        PickupView after = pickup(id);
        audit.record(AuditEntry.staff(CurrentPrincipal.staffId(), "PICKUP_LOCATION_UPDATED")
            .resource("PICKUP_LOCATION", id).previous(pickupValues(before)).next(pickupValues(after)).build());
        return after;
    }

    // ---- helpers -----------------------------------------------------------------------------------------------

    /** Serializes changes to the active pickup location, so two activations cannot both pass the check. */
    private void lockPickup() {
        jdbc.sql("select 1 from (select pg_advisory_xact_lock(hashtext('configuration.pickup-location'))) l")
            .query(Integer.class).single();
    }

    private void requireNoOtherActive(boolean active, UUID self) {
        if (!active) {
            return;
        }
        long others = jdbc.sql("select count(*) from pickup_location where is_active and id is distinct from :id")
            .param("id", self).query(Long.class).single();
        if (others > 0) {
            throw new ProblemException(HttpStatus.CONFLICT, ProblemCodes.CONFLICT,
                    "Release 1 has one pickup location. Deactivate the active one first.");
        }
    }

    static String code(String value) {
        String code = Texts.cleanOrNull(value);
        if (code == null) {
            throw FieldErrors.invalid("code", "REQUIRED", "A code is required.");
        }
        code = code.toUpperCase(Locale.ROOT);
        if (code.length() > 40 || !code.matches("[A-Z0-9]+(_[A-Z0-9]+)*")) {
            throw FieldErrors.invalid("code", "INVALID_CODE", "Use letters, digits, and single underscores.");
        }
        return code;
    }

    static Map<String, String> label(String field, Map<String, String> value, int max) {
        if (value == null) {
            throw FieldErrors.invalid(field, "REQUIRED", "Khmer and English text are required.");
        }
        for (String key : value.keySet()) {
            if (!"km".equals(key) && !"en".equals(key)) {
                throw FieldErrors.invalid(field + "." + key, "UNSUPPORTED_LOCALE", "Use km and en.");
            }
        }
        Map<String, String> result = new LinkedHashMap<>();
        for (String locale : List.of("km", "en")) {
            String text = Texts.cleanOrNull(value.get(locale));
            if (text == null) {
                throw FieldErrors.invalid(field + "." + locale, "REQUIRED", "Text in both languages is required.");
            }
            if (Texts.codePoints(text) > max) {
                throw FieldErrors.invalid(field + "." + locale, "TOO_LONG", "At most " + max + " characters.");
            }
            result.put(locale, text);
        }
        return result;
    }

    static Definition definition(Definition value) {
        if (value == null || value.provinces() == null || value.provinces().isEmpty()) {
            throw FieldErrors.invalid("definition.provinces", "REQUIRED", "Name at least one province.");
        }
        List<String> provinces = names("definition.provinces", value.provinces(), MAX_PROVINCES);
        List<String> districts = value.districts() == null ? List.of()
                : names("definition.districts", value.districts(), MAX_DISTRICTS);
        return new Definition(provinces, districts);
    }

    private static List<String> names(String field, List<String> values, int max) {
        if (values.size() > max) {
            throw FieldErrors.invalid(field, "TOO_MANY", "At most " + max + " entries.");
        }
        List<String> result = new ArrayList<>();
        for (String v : values) {
            String text = Texts.cleanOrNull(v);
            if (text == null || Texts.codePoints(text) > 100) {
                throw FieldErrors.invalid(field, "INVALID", "Each entry needs 1 to 100 characters.");
            }
            if (result.stream().noneMatch(r -> norm(r).equals(norm(text)))) {
                result.add(text);
            }
        }
        return result;
    }

    /** Comparison form of a place name: trimmed, single spaces, lower case. */
    static String norm(String value) {
        String text = Texts.cleanOrNull(value);
        return text == null ? null : text.replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    private AreaView area(UUID id) {
        return jdbc.sql("select * from service_area where id = :id").param("id", id).query(this::areaRow).single();
    }

    private PickupView pickup(UUID id) {
        return jdbc.sql("select * from pickup_location where id = :id").param("id", id).query(this::pickupRow).single();
    }

    private AreaView areaRow(ResultSet rs, int n) throws SQLException {
        Map<String, List<String>> d = json.readValue(rs.getString("definition"), DEFINITION);
        return new AreaView(rs.getObject("id", UUID.class), rs.getString("code"),
                json.readValue(rs.getString("name"), LABEL),
                new Definition(d.getOrDefault("provinces", List.of()), d.getOrDefault("districts", List.of())),
                rs.getBoolean("is_active"), rs.getTimestamp("updated_at").toInstant(), rs.getLong("version"));
    }

    private PickupView pickupRow(ResultSet rs, int n) throws SQLException {
        String hours = rs.getString("collection_hours");
        return new PickupView(rs.getObject("id", UUID.class), json.readValue(rs.getString("name"), LABEL),
                json.readValue(rs.getString("address"), LABEL), hours == null ? null : json.readValue(hours, LABEL),
                rs.getBoolean("is_active"), rs.getTimestamp("updated_at").toInstant(), rs.getLong("version"));
    }

    private static Map<String, Object> areaValues(AreaView a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("code", a.code());
        m.put("name", a.name());
        m.put("provinces", a.definition().provinces());
        m.put("districts", a.definition().districts());
        m.put("active", a.active());
        return m;
    }

    private static Map<String, Object> pickupValues(PickupView p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", p.name());
        m.put("address", p.address());
        m.put("collectionHours", p.collectionHours());
        m.put("active", p.active());
        return m;
    }

    private static ProblemException notFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, ProblemCodes.NOT_FOUND, "Not found.");
    }
}
