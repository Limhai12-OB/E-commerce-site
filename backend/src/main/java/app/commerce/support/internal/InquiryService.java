package app.commerce.support.internal;

import app.commerce.shared.crypto.KeyedHash;
import java.util.HexFormat;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import app.commerce.access.StaffDirectory;
import app.commerce.audit.AuditEntry;
import app.commerce.support.InquiryReceived;
import app.commerce.audit.AuditLog;
import app.commerce.ordering.OrderQuery;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.idempotency.IdempotencyService;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.security.CustomerPrincipal;
import app.commerce.shared.security.Permission;
import app.commerce.shared.text.CambodianPhones;
import app.commerce.shared.web.FieldErrors;
import app.commerce.shared.web.PageRequests;
import app.commerce.shared.web.PageResponse;
import app.commerce.shared.web.Versions;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

/**
 * Customer inquiries (Task 18A; FR-SPT-001, FR-SPT-003). Owner decision of 2026-12-08: the approved contact form only.
 * Anyone may send an inquiry, optionally typing an order reference, which links nothing and discloses nothing
 * (FR-SPT-001). Support staff (SUPPORT_HANDLE) find inquiries, assign them, link the order after checking it, record
 * internal notes and records of replies given through the business's own channels, and close each one with its outcome.
 * There is no customer conversation, attachment, priority, escalation, or service-level target.
 *
 * <p>The sender's name, contact, and message are personal data: never logged and never copied into audit records.
 */
@Service
class InquiryService {

    static final Set<String> STATES = Set.of("OPEN", "IN_PROGRESS", "CLOSED");
    static final Set<String> NOTE_KINDS = Set.of("NOTE", "REPLY_RECORD");

    private final JdbcClient jdbc;
    private final ApplicationEventPublisher events;
    private final OrderQuery orders;
    private final StaffDirectory staffDirectory;
    private final IdempotencyService idempotency;
    private final JsonMapper json;
    private final AuditLog audit;
    private final Clock clock;

    private final KeyedHash keyedHash;

    InquiryService(JdbcClient jdbc, OrderQuery orders, StaffDirectory staffDirectory, IdempotencyService idempotency,
            JsonMapper json, AuditLog audit, Clock clock, ApplicationEventPublisher events, KeyedHash keyedHash) {
        this.keyedHash = keyedHash;
        this.events = events;
        this.jdbc = jdbc;
        this.orders = orders;
        this.staffDirectory = staffDirectory;
        this.idempotency = idempotency;
        this.json = json;
        this.audit = audit;
        this.clock = clock;
    }

    // ---- views --------------------------------------------------------------------------------------------------

    record InquiryInput(String name, String contact, String orderReference, String message, String locale) {
    }

    /** What the sender is told: received, nothing else (the inquiry is not readable by the sender). */
    record Receipt(boolean received, Instant receivedAt) {
    }

    record NoteInput(String kind, String note) {
    }

    /** PATCH: every field optional; {@code linkedOrderReference} "" unlinks, {@code assignedTo} null keeps. */
    record UpdateInput(String state, UUID assignedTo, Boolean unassign, String linkedOrderReference, String outcome) {
    }

    record Summary(UUID id, String senderName, String state, boolean signedInSender, String orderReferenceText,
            String linkedOrderReference, UUID assignedTo, Instant createdAt, Instant updatedAt) {
    }

    record NoteView(UUID id, String kind, UUID staffId, String note, Instant createdAt) {
    }

    record LinkedOrder(String reference, String state, String fulfillmentMethod, String paymentState) {
    }

    record Detail(UUID id, UUID customerId, String senderName, String senderContact, String orderReferenceText,
            String message, String locale, String state, LinkedOrder linkedOrder, UUID assignedTo, String outcome,
            UUID closedBy, Instant closedAt, Instant createdAt, Instant updatedAt, List<NoteView> notes,
            long version) {
    }

    private record Row(UUID id, UUID customerId, String senderName, String senderContact, String orderReferenceText,
            String message, String locale, String state, UUID linkedOrderId, UUID assignedTo, String outcome,
            UUID closedBy, Instant closedAt, Instant createdAt, Instant updatedAt, long version) {
    }

    // ---- contact form (EP-SPT-01) -------------------------------------------------------------------------------

    /** EP-SPT-01: the public contact form. The caller counts the attempt against the abuse limit first. */
    @Transactional
    public Receipt submit(String key, String sourceAddress, InquiryInput input) {
        String name = text("name", input == null ? null : input.name(), 100, true);
        String contact = contact(input.contact());
        String reference = text("orderReference", input.orderReference(), 40, false);
        String message = text("message", input.message(), 2000, true);
        String locale = input.locale() == null ? "km" : input.locale();
        if (!"km".equals(locale) && !"en".equals(locale)) {
            throw FieldErrors.invalid("locale", "INVALID", "Use km or en.");
        }
        UUID customer = CurrentPrincipal.authentication()
            .filter(a -> a.getPrincipal() instanceof CustomerPrincipal)
            .map(a -> ((CustomerPrincipal) a.getPrincipal()).id()).orElse(null);
        Map<String, Object> canonical = new LinkedHashMap<>();
        canonical.put("name", name);
        canonical.put("contact", contact);
        canonical.put("orderReference", String.valueOf(reference));
        canonical.put("message", message);
        canonical.put("locale", locale);
        // Task 20A (SR-09): a guest's network address is never stored, only its keyed hash (ClientAddress).
        String scope = "INQUIRY:" + (customer != null ? customer.toString()
                : HexFormat.of().formatHex(keyedHash.of("inquiry-source", sourceAddress)));
        IdempotencyService.Outcome outcome = idempotency.execute(scope, key, json.writeValueAsString(canonical),
                "CUSTOMER_INQUIRY", 201, () -> {
                    Timestamp now = Timestamp.from(clock.instant());
                    UUID id = jdbc.sql("""
                            insert into customer_inquiry (customer_id, sender_name, sender_contact, order_reference_text,
                                message, locale, created_at, updated_at)
                            values (:c, :name, :contact, :ref, :message, :locale, :now, :now) returning id""")
                        .param("c", customer).param("name", name).param("contact", contact).param("ref", reference)
                        .param("message", message).param("locale", locale).param("now", now).query(UUID.class)
                        .single();
                    audit.record((customer != null ? AuditEntry.customer(customer, "INQUIRY_RECEIVED")
                            : AuditEntry.guest("INQUIRY_RECEIVED")).resource("CUSTOMER_INQUIRY", id).build());
                    if (customer != null) {
                        events.publishEvent(new InquiryReceived(id, customer, locale));
                    }
                    return id;
                });
        Instant receivedAt = jdbc.sql("select created_at from customer_inquiry where id = :id")
            .param("id", outcome.resourceId()).query(Timestamp.class).single().toInstant();
        return new Receipt(true, receivedAt);
    }

    /** An email address (lower-cased) or a Cambodian phone number (E.164). */
    static String contact(String value) {
        String contact = text("contact", value, 254, true);
        if (contact.contains("@")) {
            if (!contact.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
                throw FieldErrors.invalid("contact", "CONTACT_INVALID", "Enter an email address or a phone number.");
            }
            return contact.toLowerCase(java.util.Locale.ROOT);
        }
        return CambodianPhones.normalize("contact", contact);
    }

    // ---- staff (EP-SPT-02 to EP-SPT-05) -------------------------------------------------------------------------

    @PreAuthorize("hasAuthority('SUPPORT_HANDLE')")
    @Transactional(readOnly = true)
    public PageResponse<Summary> list(String state, UUID assignedTo, Boolean mine, Integer page, Integer size) {
        if (state != null && !STATES.contains(state)) {
            throw FieldErrors.invalid("state", "INVALID_FILTER", "Use OPEN, IN_PROGRESS, or CLOSED.");
        }
        UUID assignee = Boolean.TRUE.equals(mine) ? CurrentPrincipal.staffId() : assignedTo;
        int p = PageRequests.page(page);
        int s = PageRequests.size(size);
        StringBuilder where = new StringBuilder(" where true");
        Map<String, Object> params = new LinkedHashMap<>();
        if (state != null) {
            where.append(" and state = :state");
            params.put("state", state);
        }
        if (assignee != null) {
            where.append(" and assigned_to = :assignee");
            params.put("assignee", assignee);
        }
        var count = jdbc.sql("select count(*) from customer_inquiry" + where);
        var list = jdbc.sql("select * from customer_inquiry" + where
                + " order by created_at, id limit :limit offset :offset");
        for (Map.Entry<String, Object> e : params.entrySet()) {
            count = count.param(e.getKey(), e.getValue());
            list = list.param(e.getKey(), e.getValue());
        }
        long total = count.query(Long.class).single();
        List<Summary> items = list.param("limit", s).param("offset", (long) p * s).query(InquiryService::row).list()
            .stream().map(r -> new Summary(r.id(), r.senderName(), r.state(), r.customerId() != null,
                    r.orderReferenceText(), reference(r.linkedOrderId()), r.assignedTo(), r.createdAt(),
                    r.updatedAt()))
            .toList();
        return PageResponse.of(items, p, s, total);
    }

    @PreAuthorize("hasAuthority('SUPPORT_HANDLE')")
    @Transactional(readOnly = true)
    public Detail get(UUID id) {
        return detail(find(id));
    }

    /**
     * EP-SPT-04: an internal note or a record of a reply given outside the platform. Notes are append-only. An open
     * inquiry moves to IN_PROGRESS with its first note; a closed one takes no more notes.
     */
    @PreAuthorize("hasAuthority('SUPPORT_HANDLE')")
    @Transactional
    public Detail addNote(UUID id, NoteInput input) {
        String kind = input == null || input.kind() == null ? "NOTE" : input.kind();
        if (!NOTE_KINDS.contains(kind)) {
            throw FieldErrors.invalid("kind", "INVALID", "Use NOTE or REPLY_RECORD.");
        }
        String note = text("note", input == null ? null : input.note(), 2000, true);
        UUID staff = CurrentPrincipal.staffId();
        Row r = lock(id);
        if ("CLOSED".equals(r.state())) {
            throw closed();
        }
        Timestamp now = Timestamp.from(clock.instant());
        UUID noteId = jdbc.sql("""
                insert into inquiry_note (inquiry_id, kind, staff_id, note, created_at)
                values (:i, :kind, :staff, :note, :now) returning id""")
            .param("i", id).param("kind", kind).param("staff", staff).param("note", note).param("now", now)
            .query(UUID.class).single();
        jdbc.sql("""
                update customer_inquiry set state = case when state = 'OPEN' then 'IN_PROGRESS' else state end,
                    updated_at = :now, version = version + 1 where id = :id""")
            .param("now", now).param("id", id).update();
        audit.record(AuditEntry.staff(staff, "INQUIRY_NOTE_ADDED").resource("CUSTOMER_INQUIRY", id)
            .next(Map.of("noteId", noteId.toString(), "kind", kind)).build());
        return detail(find(id));
    }

    /**
     * EP-SPT-05 (If-Match): state, assignment, and linked order. Closing needs an outcome (FR-SPT-003); a closed
     * inquiry is not reopened (a follow-up is a new inquiry). The assignee must be active staff holding SUPPORT_HANDLE.
     * The linked order is found by reference after staff check it; the typed reference is never linked automatically.
     */
    @PreAuthorize("hasAuthority('SUPPORT_HANDLE')")
    @Transactional
    public Detail update(UUID id, String ifMatch, UpdateInput input) {
        long expected = Versions.required(ifMatch);
        if (input == null) {
            throw FieldErrors.invalid("state", "REQUIRED", "Nothing to change.");
        }
        UUID staff = CurrentPrincipal.staffId();
        Row r = lock(id);
        Versions.check(expected, r.version());
        if ("CLOSED".equals(r.state())) {
            throw closed();
        }
        String state = input.state() == null ? r.state() : input.state();
        if (!STATES.contains(state)) {
            throw FieldErrors.invalid("state", "INVALID", "Use OPEN, IN_PROGRESS, or CLOSED.");
        }
        if ("OPEN".equals(state) && !"OPEN".equals(r.state())) {
            throw FieldErrors.invalid("state", "INVALID_TRANSITION", "An inquiry in progress does not go back to open.");
        }
        String outcome = text("outcome", input.outcome(), 1000, false);
        if ("CLOSED".equals(state) && outcome == null) {
            throw FieldErrors.invalid("outcome", "REQUIRED", "Record the outcome to close the inquiry.");
        }
        if (!"CLOSED".equals(state) && outcome != null) {
            throw FieldErrors.invalid("outcome", "CONFLICTING_INPUT", "An outcome is recorded when closing.");
        }
        UUID assignee = r.assignedTo();
        if (Boolean.TRUE.equals(input.unassign())) {
            if (input.assignedTo() != null) {
                throw FieldErrors.invalid("assignedTo", "CONFLICTING_INPUT", "Assign or unassign, not both.");
            }
            assignee = null;
        } else if (input.assignedTo() != null) {
            StaffDirectory.StaffSnapshot target = staffDirectory.find(input.assignedTo())
                .filter(StaffDirectory.StaffSnapshot::active)
                .filter(t -> t.permissions().contains(Permission.SUPPORT_HANDLE))
                .orElseThrow(() -> FieldErrors.invalid("assignedTo", "NOT_ASSIGNABLE",
                        "Assign to an active staff member who handles inquiries."));
            assignee = target.id();
        }
        UUID linked = r.linkedOrderId();
        if (input.linkedOrderReference() != null) {
            linked = input.linkedOrderReference().isBlank() ? null
                    : orders.findByReference(input.linkedOrderReference()).map(OrderQuery.OrderSummary::id)
                        .orElseThrow(() -> FieldErrors.invalid("linkedOrderReference", "ORDER_NOT_FOUND",
                                "No order has this reference."));
        }
        Timestamp now = Timestamp.from(clock.instant());
        boolean closing = "CLOSED".equals(state);
        jdbc.sql("""
                update customer_inquiry set state = :state, assigned_to = :assignee, linked_order_id = :linked,
                    outcome = :outcome, closed_by = :closedBy, closed_at = :closedAt, updated_at = :now,
                    version = version + 1
                where id = :id and version = :version""")
            .param("state", state).param("assignee", assignee).param("linked", linked).param("outcome", outcome)
            .param("closedBy", closing ? staff : null).param("closedAt", closing ? now : null).param("now", now)
            .param("id", id).param("version", r.version()).update();
        Map<String, Object> previous = new LinkedHashMap<>();
        previous.put("state", r.state());
        previous.put("assignedTo", String.valueOf(r.assignedTo()));
        previous.put("linkedOrderId", String.valueOf(r.linkedOrderId()));
        Map<String, Object> next = new LinkedHashMap<>();
        next.put("state", state);
        next.put("assignedTo", String.valueOf(assignee));
        next.put("linkedOrderId", String.valueOf(linked));
        audit.record(AuditEntry.staff(staff, closing ? "INQUIRY_CLOSED" : "INQUIRY_UPDATED")
            .resource("CUSTOMER_INQUIRY", id).previous(previous).next(next).build());
        return detail(find(id));
    }

    // ---- helpers ------------------------------------------------------------------------------------------------

    private Row lock(UUID id) {
        return jdbc.sql("select * from customer_inquiry where id = :id for update").param("id", id)
            .query(InquiryService::row).optional().orElseThrow(InquiryService::notFound);
    }

    private Row find(UUID id) {
        return jdbc.sql("select * from customer_inquiry where id = :id").param("id", id).query(InquiryService::row)
            .optional().orElseThrow(InquiryService::notFound);
    }

    private Detail detail(Row r) {
        LinkedOrder linked = r.linkedOrderId() == null ? null : orders.summary(r.linkedOrderId())
            .map(o -> new LinkedOrder(o.reference(), o.state(), o.fulfillmentMethod(), o.paymentState())).orElse(null);
        List<NoteView> notes = jdbc.sql("select * from inquiry_note where inquiry_id = :i order by created_at, id")
            .param("i", r.id())
            .query((rs, n) -> new NoteView(rs.getObject("id", UUID.class), rs.getString("kind"),
                    rs.getObject("staff_id", UUID.class), rs.getString("note"), instant(rs, "created_at")))
            .list();
        return new Detail(r.id(), r.customerId(), r.senderName(), r.senderContact(), r.orderReferenceText(),
                r.message(), r.locale(), r.state(), linked, r.assignedTo(), r.outcome(), r.closedBy(), r.closedAt(),
                r.createdAt(), r.updatedAt(), notes, r.version());
    }

    private String reference(UUID orderId) {
        return orderId == null ? null : orders.summary(orderId).map(OrderQuery.OrderSummary::reference).orElse(null);
    }

    static String text(String field, String value, int max, boolean required) {
        if (value == null || value.isBlank()) {
            if (required) {
                throw FieldErrors.invalid(field, "REQUIRED", "This text is required.");
            }
            return null;
        }
        String trimmed = value.strip();
        if (trimmed.length() > max) {
            throw FieldErrors.invalid(field, "TOO_LONG", "At most " + max + " characters.");
        }
        return trimmed;
    }

    private static ProblemException closed() {
        return new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                "This inquiry is closed. A follow-up is sent as a new inquiry.", Map.of("currentState", "CLOSED"));
    }

    static ProblemException notFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, "INQUIRY_NOT_FOUND", "The inquiry does not exist.");
    }

    private static Instant instant(ResultSet rs, String column) throws SQLException {
        Timestamp t = rs.getTimestamp(column);
        return t == null ? null : t.toInstant();
    }

    private static Row row(ResultSet rs, int n) throws SQLException {
        return new Row(rs.getObject("id", UUID.class), rs.getObject("customer_id", UUID.class),
                rs.getString("sender_name"), rs.getString("sender_contact"), rs.getString("order_reference_text"),
                rs.getString("message"), rs.getString("locale"), rs.getString("state"),
                rs.getObject("linked_order_id", UUID.class), rs.getObject("assigned_to", UUID.class),
                rs.getString("outcome"), rs.getObject("closed_by", UUID.class), instant(rs, "closed_at"),
                instant(rs, "created_at"), instant(rs, "updated_at"), rs.getLong("version"));
    }
}
