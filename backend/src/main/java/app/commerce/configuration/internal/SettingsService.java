package app.commerce.configuration.internal;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditHistory;
import app.commerce.audit.AuditLog;
import app.commerce.audit.AuditRecordView;
import app.commerce.configuration.BusinessSettings;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.security.Permission;
import app.commerce.shared.security.StaffNameDirectory;
import app.commerce.shared.web.Versions;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Business settings (FR-ADM-005, NFR-CFG-002, NFR-CFG-003; EP-CFG-01, EP-CFG-02, EP-CFG-08). Values are read from the
 * database on each use, so a change applies at once on every instance. Each change is validated, version-checked, and
 * audited with its previous and new value; the audit record is the setting's history.
 */
@Service
class SettingsService implements BusinessSettings {

    static final String RESOURCE = "BUSINESS_SETTING";

    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final AuditLog audit;
    private final AuditHistory history;
    private final ObjectProvider<StaffNameDirectory> names;
    private final Clock clock;

    SettingsService(JdbcClient jdbc, JsonMapper json, AuditLog audit, AuditHistory history,
            ObjectProvider<StaffNameDirectory> names, Clock clock) {
        this.jdbc = jdbc;
        this.json = json;
        this.audit = audit;
        this.history = history;
        this.names = names;
        this.clock = clock;
    }

    record Row(String key, JsonNode value, String schema, UUID updatedBy, Instant updatedAt, long version) {
    }

    record SettingView(String key, JsonNode value, String status, String schema, String visibility, boolean editable,
            boolean approvalRequired, String dependency, String requirement, String description, Person updatedBy,
            Instant updatedAt, long version) {
    }

    record Person(UUID id, String name) {
    }

    record PublicSettings(JsonNode businessName, JsonNode contactChannels, JsonNode policyLinks) {
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<JsonNode> value(String key) {
        return load(key).map(Row::value);
    }

    @PreAuthorize("hasAuthority('SETTINGS_MANAGE')")
    @Transactional(readOnly = true)
    public List<SettingView> list() {
        CurrentPrincipal.require(Permission.SETTINGS_MANAGE);
        List<Row> rows = jdbc.sql("select * from business_setting order by setting_key").query(this::row).list();
        return views(rows);
    }

    @PreAuthorize("hasAuthority('SETTINGS_MANAGE')")
    @Transactional(readOnly = true)
    public SettingView get(String key) {
        CurrentPrincipal.require(Permission.SETTINGS_MANAGE);
        definition(key);
        return views(List.of(load(key).orElseThrow(SettingsService::notFound))).getFirst();
    }

    /** EP-CFG-02: sets or clears ({@code null}) a value. */
    @PreAuthorize("hasAuthority('SETTINGS_MANAGE')")
    @Transactional
    public SettingView update(String key, long expectedVersion, JsonNode input) {
        SettingDefinition definition = definition(key);
        CurrentPrincipal.require(definition.permission());
        UUID actor = CurrentPrincipal.staffId();
        if (!definition.editable()) {
            throw new ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, ProblemCodes.POLICY_NOT_CONFIGURED,
                    definition.description(), Map.of("dependency", Optional.ofNullable(definition.dependency()).orElse("")));
        }
        Row current = jdbc.sql("select * from business_setting where setting_key = :key for update").param("key", key)
            .query(this::row).optional().orElseThrow(SettingsService::notFound);
        Versions.check(expectedVersion, current.version());
        JsonNode value = null;
        if (input != null && !input.isNull()) {
            SettingValidator.Result result = SettingValidator.validate(json, definition, input);
            if (!result.valid()) {
                throw new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.VALIDATION_FAILED,
                        "The value does not match the setting's format.", Map.of("errors", result.errors()));
            }
            value = result.value();
        }
        if (java.util.Objects.equals(value, current.value())) {
            return views(List.of(current)).getFirst();
        }
        jdbc.sql("""
                update business_setting set value = cast(:value as jsonb), updated_by = :actor, updated_at = :now,
                    version = version + 1 where setting_key = :key""")
            .param("value", value == null ? null : json.writeValueAsString(value)).param("actor", actor)
            .param("now", Timestamp.from(clock.instant())).param("key", key).update();
        Map<String, Object> previous = new LinkedHashMap<>();
        previous.put("value", current.value() == null ? null : json.convertValue(current.value(), Object.class));
        Map<String, Object> next = new LinkedHashMap<>();
        next.put("value", value == null ? null : json.convertValue(value, Object.class));
        audit.record(AuditEntry.staff(actor, value == null ? "SETTING_CLEARED" : "SETTING_CHANGED")
            .resource(RESOURCE, key).previous(previous).next(next).build());
        return views(List.of(load(key).orElseThrow())).getFirst();
    }

    @PreAuthorize("hasAuthority('SETTINGS_MANAGE')")
    @Transactional(readOnly = true)
    public List<AuditRecordView> history(String key) {
        CurrentPrincipal.require(Permission.SETTINGS_MANAGE);
        definition(key);
        return history.of(RESOURCE, key, 50);
    }

    /** EP-CFG-08: public values only; unset values are null. */
    @Transactional(readOnly = true)
    public PublicSettings publicSettings() {
        Map<String, JsonNode> values = new HashMap<>();
        jdbc.sql("select setting_key, value from business_setting where setting_key in (:keys)")
            .param("keys", List.of(SettingDefinition.BUSINESS_DISPLAY_NAME.key(),
                    SettingDefinition.BUSINESS_CONTACT_CHANNELS.key(), SettingDefinition.CUSTOMER_POLICY_LINKS.key()))
            .query((rs, n) -> {
                String v = rs.getString(2);
                values.put(rs.getString(1), v == null ? null : json.readTree(v));
                return null;
            }).list();
        return new PublicSettings(values.get(SettingDefinition.BUSINESS_DISPLAY_NAME.key()),
                values.get(SettingDefinition.BUSINESS_CONTACT_CHANNELS.key()),
                values.get(SettingDefinition.CUSTOMER_POLICY_LINKS.key()));
    }

    private Optional<Row> load(String key) {
        return jdbc.sql("select * from business_setting where setting_key = :key").param("key", key).query(this::row)
            .optional();
    }

    private Row row(java.sql.ResultSet rs, int n) throws java.sql.SQLException {
        String value = rs.getString("value");
        return new Row(rs.getString("setting_key"), value == null ? null : json.readTree(value),
                rs.getString("value_schema"), rs.getObject("updated_by", UUID.class),
                rs.getTimestamp("updated_at").toInstant(), rs.getLong("version"));
    }

    private List<SettingView> views(List<Row> rows) {
        Set<UUID> people = new java.util.HashSet<>();
        rows.stream().map(Row::updatedBy).filter(java.util.Objects::nonNull).forEach(people::add);
        Map<UUID, String> resolved = people.isEmpty() ? Map.of()
                : names.getIfAvailable(() -> ids -> Map.of()).namesOf(people);
        List<SettingView> result = new ArrayList<>();
        for (Row row : rows) {
            Optional<SettingDefinition> definition = SettingDefinition.of(row.key());
            if (definition.isEmpty()) {
                continue;
            }
            SettingDefinition d = definition.get();
            String status = !d.editable() ? "UNDECIDED" : row.value() == null ? "NOT_SET" : "SET";
            result.add(new SettingView(row.key(), row.value(), status, row.schema(), d.visibility().name(),
                    d.editable(), d.approvalRequired(), d.dependency(), d.requirement(), d.description(),
                    row.updatedBy() == null ? null : new Person(row.updatedBy(), resolved.get(row.updatedBy())),
                    row.updatedAt(), row.version()));
        }
        return result;
    }

    private static SettingDefinition definition(String key) {
        return SettingDefinition.of(key).orElseThrow(SettingsService::notFound);
    }

    private static ProblemException notFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, ProblemCodes.NOT_FOUND, "There is no such setting.");
    }
}
