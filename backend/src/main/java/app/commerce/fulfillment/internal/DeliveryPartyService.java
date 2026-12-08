package app.commerce.fulfillment.internal;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.shared.ProblemException;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.text.CambodianPhones;
import app.commerce.shared.web.FieldErrors;
import app.commerce.shared.web.PageRequests;
import app.commerce.shared.web.PageResponse;
import app.commerce.shared.web.Versions;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Delivery parties (FR-DLV-004, EP-DLV-05 to EP-DLV-08): the business's own delivery staff and third-party providers
 * (SEL-11), without platform accounts. No provider is selected (UBD-12) and there is no provider integration
 * (FR-DLV-013, Release 2). Parties are deactivated, never deleted, because assignments and attempts refer to them.
 */
@Service
class DeliveryPartyService {

    static final Set<String> KINDS = Set.of("OWN_STAFF", "THIRD_PARTY");

    private final JdbcClient jdbc;
    private final AuditLog audit;
    private final Clock clock;

    DeliveryPartyService(JdbcClient jdbc, AuditLog audit, Clock clock) {
        this.jdbc = jdbc;
        this.audit = audit;
        this.clock = clock;
    }

    record PartyView(UUID id, String name, String kind, String contactPhone, boolean active, Instant createdAt,
            Instant updatedAt, long version) {
    }

    record PartyInput(String name, String kind, String contactPhone, Boolean active) {
    }

    /** Counts of delivery attempts by outcome; cash columns wait for UBD-19 (FR-DLV-011). */
    record ReportView(UUID deliveryPartyId, String name, long attempts, long delivered, long failed,
            long outForDelivery) {
    }

    @PreAuthorize("hasAuthority('FULFILLMENT_MANAGE')")
    @Transactional(readOnly = true)
    public PageResponse<PartyView> list(Boolean active, Integer page, Integer size) {
        int p = PageRequests.page(page);
        int s = PageRequests.size(size);
        String where = active == null ? "" : " where is_active = :active";
        var count = jdbc.sql("select count(*) from delivery_party" + where);
        var list = jdbc.sql("select * from delivery_party" + where + " order by lower(name), id limit :l offset :o")
            .param("l", s).param("o", (long) p * s);
        if (active != null) {
            count = count.param("active", active);
            list = list.param("active", active);
        }
        long total = count.query(Long.class).single();
        return PageResponse.of(list.query((rs, n) -> party(rs)).list(), p, s, total);
    }

    @PreAuthorize("hasAuthority('FULFILLMENT_MANAGE')")
    @Transactional(readOnly = true)
    public PartyView get(UUID id) {
        return byId(id);
    }

    @PreAuthorize("hasAuthority('FULFILLMENT_MANAGE')")
    @Transactional
    public PartyView create(PartyInput input) {
        Valid v = validate(input, true);
        refuseDuplicate(v.name(), null);
        UUID staff = CurrentPrincipal.staffId();
        Timestamp now = Timestamp.from(clock.instant());
        UUID id = jdbc.sql("""
                insert into delivery_party (name, kind, contact_phone, is_active, created_at, updated_at)
                values (:name, :kind, :phone, :active, :now, :now) returning id""")
            .param("name", v.name()).param("kind", v.kind()).param("phone", v.phone()).param("active", v.active())
            .param("now", now).query(UUID.class).single();
        // The name and phone of a person are personal data and are not copied into the audit record.
        audit.record(AuditEntry.staff(staff, "DELIVERY_PARTY_CREATED").resource("DELIVERY_PARTY", id)
            .next(Map.of("kind", v.kind(), "active", v.active())).build());
        return byId(id);
    }

    @PreAuthorize("hasAuthority('FULFILLMENT_MANAGE')")
    @Transactional
    public PartyView update(UUID id, String ifMatch, PartyInput input) {
        long expected = Versions.required(ifMatch);
        Valid v = validate(input, false);
        PartyView current = jdbc.sql("select * from delivery_party where id = :id for update").param("id", id)
            .query((rs, n) -> party(rs)).optional().orElseThrow(DeliveryPartyService::notFound);
        Versions.check(expected, current.version());
        refuseDuplicate(v.name(), id);
        UUID staff = CurrentPrincipal.staffId();
        jdbc.sql("""
                update delivery_party set name = :name, kind = :kind, contact_phone = :phone, is_active = :active,
                    updated_at = :now, version = version + 1 where id = :id""")
            .param("name", v.name()).param("kind", v.kind()).param("phone", v.phone()).param("active", v.active())
            .param("now", Timestamp.from(clock.instant())).param("id", id).update();
        Map<String, Object> previous = new LinkedHashMap<>();
        previous.put("kind", current.kind());
        previous.put("active", current.active());
        audit.record(AuditEntry.staff(staff, "DELIVERY_PARTY_UPDATED").resource("DELIVERY_PARTY", id)
            .previous(previous).next(Map.of("kind", v.kind(), "active", v.active())).build());
        return byId(id);
    }

    @PreAuthorize("hasAuthority('FULFILLMENT_MANAGE')")
    @Transactional(readOnly = true)
    public ReportView report(UUID id, String from, String to) {
        PartyView party = byId(id);
        Instant start = instant("from", from);
        Instant end = instant("to", to);
        return jdbc.sql("""
                select count(*) as attempts,
                       count(*) filter (where outcome = 'DELIVERED') as delivered,
                       count(*) filter (where outcome = 'FAILED') as failed,
                       count(*) filter (where outcome is null) as out
                from delivery_attempt where delivery_party_id = :id
                  and (cast(:from as timestamptz) is null or started_at >= :from)
                  and (cast(:to as timestamptz) is null or started_at < :to)""")
            .param("id", id).param("from", start == null ? null : Timestamp.from(start))
            .param("to", end == null ? null : Timestamp.from(end))
            .query((rs, n) -> new ReportView(id, party.name(), rs.getLong("attempts"), rs.getLong("delivered"),
                    rs.getLong("failed"), rs.getLong("out")))
            .single();
    }

    private record Valid(String name, String kind, String phone, boolean active) {
    }

    private static Valid validate(PartyInput input, boolean creating) {
        if (input == null) {
            throw FieldErrors.invalid("", "REQUIRED", "The delivery party details are required.");
        }
        String name = FulfillmentService.text("name", input.name(), 100, true);
        if (input.kind() == null || !KINDS.contains(input.kind())) {
            throw FieldErrors.invalid("kind", input.kind() == null ? "REQUIRED" : "INVALID",
                    "Use OWN_STAFF or THIRD_PARTY.");
        }
        String phone = input.contactPhone() == null || input.contactPhone().isBlank() ? null
                : CambodianPhones.normalize("contactPhone", input.contactPhone());
        if (!creating && input.active() == null) {
            throw FieldErrors.invalid("active", "REQUIRED", "State whether the party is active.");
        }
        return new Valid(name, input.kind(), phone, input.active() == null || input.active());
    }

    private void refuseDuplicate(String name, UUID except) {
        boolean exists = jdbc.sql("""
                select exists (select 1 from delivery_party where lower(name) = lower(:name)
                    and (cast(:except as uuid) is null or id <> :except))""")
            .param("name", name).param("except", except).query(Boolean.class).single();
        if (exists) {
            throw new ProblemException(HttpStatus.CONFLICT, FulfillmentCodes.DELIVERY_PARTY_EXISTS,
                    "A delivery party with this name exists.");
        }
    }

    private PartyView byId(UUID id) {
        return jdbc.sql("select * from delivery_party where id = :id").param("id", id).query((rs, n) -> party(rs))
            .optional().orElseThrow(DeliveryPartyService::notFound);
    }

    private static PartyView party(ResultSet rs) throws SQLException {
        return new PartyView(rs.getObject("id", UUID.class), rs.getString("name"), rs.getString("kind"),
                rs.getString("contact_phone"), rs.getBoolean("is_active"), FulfillmentStore.instant(rs, "created_at"),
                FulfillmentStore.instant(rs, "updated_at"), rs.getLong("version"));
    }

    private static Instant instant(String field, String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Instant.parse(value);
        } catch (java.time.format.DateTimeParseException e) {
            throw FieldErrors.invalid(field, "INVALID_FILTER", "Use an ISO-8601 instant.");
        }
    }

    private static ProblemException notFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, FulfillmentCodes.DELIVERY_PARTY_NOT_FOUND,
                "The delivery party does not exist.");
    }
}
