package app.commerce.notification.internal;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.identity.CustomerDirectory;
import app.commerce.shared.ProblemException;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.web.FieldErrors;
import app.commerce.shared.web.PageRequests;
import app.commerce.shared.web.PageResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Task 19A: notification administration (EP-NOT-01 log, detail, and statistics; EP-NOT-02 resend), FR-NOT-013.
 *
 * <p>Privacy: only customer and guest messages are shown (staff account messages stay out of the support view); the
 * destination is masked; neither the payload nor the secret is ever returned, except the order reference. Attempts
 * show only the failure category.
 *
 * <p>Resend: only a FAILED message, at most {@link #MAX_RESENDS} times, and never one that carried a one-time secret
 * (a code or link): that secret was erased when the message failed, and the person must ask for a new one. The resend
 * is a conditional update of the same row (same deduplication key), so two concurrent resends queue it once and the
 * second gets 409. It gives the message a new budget of automatic attempts.
 */
@Service
class NotificationAdminService {

    static final int MAX_RESENDS = 5;
    static final int MAX_RANGE_DAYS = 366;
    static final Set<String> STATES = Set.of("PENDING", "SENDING", "SENT", "FAILED", "EXPIRED");
    private static final Pattern EVENT_TYPE = Pattern.compile("^[A-Z][A-Z0-9_]{0,63}$");
    private static final String VISIBLE = " recipient_type in ('CUSTOMER', 'GUEST')";

    private final JdbcClient jdbc;
    private final AuditLog audit;
    private final CustomerDirectory customers;
    private final Clock clock;
    private final ZoneId zone;

    NotificationAdminService(JdbcClient jdbc, AuditLog audit, CustomerDirectory customers, Clock clock,
            @Value("${app.reporting.zone:Asia/Phnom_Penh}") ZoneId zone) {
        this.jdbc = jdbc;
        this.audit = audit;
        this.customers = customers;
        this.clock = clock;
        this.zone = zone;
    }

    record Summary(UUID id, String eventType, String recipientType, String channel, String locale,
            String maskedDestination, String orderReference, String state, int attempts, String lastErrorCategory,
            int resendCount, boolean resendable, Instant createdAt, Instant nextAttemptAt, Instant sentAt) {
    }

    record Attempt(int attemptNumber, Instant attemptedAt, String outcome, String errorCategory) {
    }

    record Detail(Summary notification, boolean carriedSecret, Instant expiresAt, List<Attempt> attempts) {
    }

    record Statistics(LocalDate from, LocalDate to, String zone, Map<String, Long> byState,
            List<EventCount> byEventType, Map<String, Long> failuresByCategory, long retryScheduled,
            Instant oldestPendingCreatedAt, long attemptsRecorded) {
    }

    record EventCount(String eventType, long total, long sent, long failed, long pending, long expired) {
    }

    record Window(LocalDate from, LocalDate to, Instant start, Instant end) {
    }

    /** Dates in the reporting zone, half-open [from 00:00, to + 1 day 00:00); both optional for the log. */
    Window window(LocalDate from, LocalDate to, boolean required) {
        LocalDate today = LocalDate.now(clock.withZone(zone));
        if (from == null && to == null && !required) {
            return null;
        }
        LocalDate f = from == null ? (to == null ? today.minusDays(29) : to.minusDays(29)) : from;
        LocalDate t = to == null ? today : to;
        if (t.isBefore(f)) {
            throw FieldErrors.invalid("to", "INVALID_RANGE", "The end date is before the start date.");
        }
        if (f.plusDays(MAX_RANGE_DAYS).isBefore(t)) {
            throw FieldErrors.invalid("to", "RANGE_TOO_LONG", "Choose at most " + MAX_RANGE_DAYS + " days.");
        }
        return new Window(f, t, f.atStartOfDay(zone).toInstant(), t.plusDays(1).atStartOfDay(zone).toInstant());
    }

    @PreAuthorize("hasAuthority('SUPPORT_HANDLE')")
    @Transactional(readOnly = true)
    public PageResponse<Summary> list(String state, String eventType, String recipientType, LocalDate from,
            LocalDate to, Integer page, Integer size) {
        if (state != null && !STATES.contains(state)) {
            throw FieldErrors.invalid("state", "INVALID_FILTER", "Use PENDING, SENDING, SENT, FAILED, or EXPIRED.");
        }
        if (eventType != null && !EVENT_TYPE.matcher(eventType).matches()) {
            throw FieldErrors.invalid("eventType", "INVALID_FILTER", "Use an event type such as ORDER_PLACED.");
        }
        if (recipientType != null && !Set.of("CUSTOMER", "GUEST").contains(recipientType)) {
            throw FieldErrors.invalid("recipientType", "INVALID_FILTER", "Use CUSTOMER or GUEST.");
        }
        Window window = window(from, to, false);
        int p = PageRequests.page(page);
        int s = PageRequests.size(size);
        StringBuilder where = new StringBuilder(" where" + VISIBLE);
        Map<String, Object> params = new LinkedHashMap<>();
        if (state != null) {
            where.append(" and state = :state");
            params.put("state", state);
        }
        if (eventType != null) {
            where.append(" and event_type = :eventType");
            params.put("eventType", eventType);
        }
        if (recipientType != null) {
            where.append(" and recipient_type = :recipientType");
            params.put("recipientType", recipientType);
        }
        if (window != null) {
            where.append(" and created_at >= :start and created_at < :end");
            params.put("start", Timestamp.from(window.start()));
            params.put("end", Timestamp.from(window.end()));
        }
        var count = jdbc.sql("select count(*) from notification" + where);
        var list = jdbc.sql(SELECT + where + " order by created_at desc, id desc limit :limit offset :offset");
        for (Map.Entry<String, Object> e : params.entrySet()) {
            count = count.param(e.getKey(), e.getValue());
            list = list.param(e.getKey(), e.getValue());
        }
        long total = count.query(Long.class).single();
        List<Summary> items = list.param("limit", s).param("offset", (long) p * s).query(this::summary).list();
        return PageResponse.of(items, p, s, total);
    }

    @PreAuthorize("hasAuthority('SUPPORT_HANDLE')")
    @Transactional(readOnly = true)
    public Detail get(UUID id) {
        return detail(id);
    }

    @PreAuthorize("hasAuthority('SUPPORT_HANDLE')")
    @Transactional(readOnly = true)
    public Statistics statistics(LocalDate from, LocalDate to) {
        Window w = window(from, to, true);
        Map<String, Object> range = Map.of("start", Timestamp.from(w.start()), "end", Timestamp.from(w.end()));
        String inRange = " where" + VISIBLE + " and created_at >= :start and created_at < :end";
        Map<String, Long> byState = new LinkedHashMap<>();
        for (String st : List.of("PENDING", "SENDING", "SENT", "FAILED", "EXPIRED")) {
            byState.put(st, 0L);
        }
        jdbc.sql("select state, count(*) from notification" + inRange + " group by state").params(range)
            .query(rs -> {
                byState.put(rs.getString(1), rs.getLong(2));
            });
        List<EventCount> byEvent = jdbc.sql("""
                select event_type, count(*), count(*) filter (where state = 'SENT'),
                    count(*) filter (where state = 'FAILED'), count(*) filter (where state in ('PENDING', 'SENDING')),
                    count(*) filter (where state = 'EXPIRED')
                from notification""" + inRange + " group by event_type order by event_type").params(range)
            .query((rs, n) -> new EventCount(rs.getString(1), rs.getLong(2), rs.getLong(3), rs.getLong(4),
                    rs.getLong(5), rs.getLong(6)))
            .list();
        Map<String, Long> failures = new LinkedHashMap<>();
        jdbc.sql("select last_error_category, count(*) from notification" + inRange
                + " and state = 'FAILED' group by last_error_category order by 2 desc, 1").params(range)
            .query(rs -> {
                failures.put(rs.getString(1) == null ? "UNKNOWN" : rs.getString(1), rs.getLong(2));
            });
        long retryScheduled = jdbc.sql("select count(*) from notification" + inRange
                + " and state = 'PENDING' and attempts > attempt_base").params(range).query(Long.class).single();
        Timestamp oldest = jdbc.sql("select min(created_at) from notification where" + VISIBLE
                + " and state in ('PENDING', 'SENDING')").query(Timestamp.class).optional().orElse(null);
        long attempts = jdbc.sql("""
                select count(*) from notification_attempt a join notification n on n.id = a.notification_id
                where n.recipient_type in ('CUSTOMER', 'GUEST') and a.attempted_at >= :start and a.attempted_at < :end""")
            .params(range).query(Long.class).single();
        return new Statistics(w.from(), w.to(), zone.getId(), byState, byEvent, failures, retryScheduled,
                oldest == null ? null : oldest.toInstant(), attempts);
    }

    @PreAuthorize("hasAuthority('SUPPORT_HANDLE')")
    @Transactional
    public Detail resend(UUID id) {
        CurrentPrincipal.require(app.commerce.shared.security.Permission.SUPPORT_HANDLE);
        Row row = jdbc.sql("""
                select id, state, recipient_type, customer_id, expires_at, resend_count from notification
                where id = :id and""" + VISIBLE + " for update")
            .param("id", id)
            .query((rs, n) -> new Row(rs.getObject(1, UUID.class), rs.getString(2), rs.getString(3),
                    rs.getObject(4, UUID.class), rs.getTimestamp(5) != null, rs.getInt(6)))
            .optional()
            .orElseThrow(NotificationAdminService::notFound);
        if (!"FAILED".equals(row.state())) {
            throw new ProblemException(HttpStatus.CONFLICT, "NOTIFICATION_NOT_FAILED",
                    "Only a failed message can be sent again.", Map.of("state", row.state()));
        }
        if (row.carriedSecret()) {
            throw new ProblemException(HttpStatus.CONFLICT, "NOTIFICATION_NOT_RESENDABLE",
                    "This message carried a one-time code or link that was erased. Ask the person to request a new one.");
        }
        if (row.resendCount() >= MAX_RESENDS) {
            throw new ProblemException(HttpStatus.CONFLICT, "RESEND_LIMIT_REACHED",
                    "This message was already sent again " + MAX_RESENDS + " times.");
        }
        if ("CUSTOMER".equals(row.recipientType())
                && (row.customerId() == null || customers.contact(row.customerId()).isEmpty())) {
            throw new ProblemException(HttpStatus.CONFLICT, "RECIPIENT_UNAVAILABLE",
                    "The customer account no longer receives messages.");
        }
        int updated = jdbc.sql("""
                update notification set state = 'PENDING', next_attempt_at = :now, attempt_base = attempts,
                    resend_count = resend_count + 1, claimed_until = null
                where id = :id and state = 'FAILED'""")
            .param("now", Timestamp.from(clock.instant())).param("id", id).update();
        if (updated != 1) {
            throw new ProblemException(HttpStatus.CONFLICT, "NOTIFICATION_NOT_FAILED",
                    "Only a failed message can be sent again.");
        }
        audit.record(AuditEntry.staff(CurrentPrincipal.staffId(), "NOTIFICATION_RESENT").resource("NOTIFICATION", id)
            .previous(Map.of("state", "FAILED")).next(Map.of("state", "PENDING", "resendCount", row.resendCount() + 1))
            .build());
        return detail(id);
    }

    private record Row(UUID id, String state, String recipientType, UUID customerId, boolean carriedSecret,
            int resendCount) {
    }

    private static final String SELECT = """
            select id, event_type, recipient_type, channel, locale, destination, payload ->> 'reference' as reference,
                state, attempts, last_error_category, resend_count, expires_at, created_at, next_attempt_at, sent_at
            from notification""";

    private Summary summary(java.sql.ResultSet rs, int n) throws java.sql.SQLException {
        String state = rs.getString("state");
        boolean secret = rs.getTimestamp("expires_at") != null;
        int resends = rs.getInt("resend_count");
        return new Summary(rs.getObject("id", UUID.class), rs.getString("event_type"), rs.getString("recipient_type"),
                rs.getString("channel"), rs.getString("locale"), mask(rs.getString("destination")),
                rs.getString("reference"), state, rs.getInt("attempts"), rs.getString("last_error_category"), resends,
                "FAILED".equals(state) && !secret && resends < MAX_RESENDS, instant(rs, "created_at"),
                instant(rs, "next_attempt_at"), instant(rs, "sent_at"));
    }

    private Detail detail(UUID id) {
        record Head(Summary summary, Instant expiresAt) {
        }
        Head head = jdbc.sql(SELECT + " where id = :id and" + VISIBLE).param("id", id)
            .query((rs, n) -> new Head(summary(rs, n), instant(rs, "expires_at")))
            .optional()
            .orElseThrow(NotificationAdminService::notFound);
        List<Attempt> attempts = jdbc.sql("""
                select attempt_number, attempted_at, outcome, error_category from notification_attempt
                where notification_id = :id order by attempt_number""")
            .param("id", id)
            .query((rs, n) -> new Attempt(rs.getInt(1), rs.getTimestamp(2).toInstant(), rs.getString(3),
                    rs.getString(4)))
            .list();
        return new Detail(head.summary(), head.expiresAt() != null, head.expiresAt(), attempts);
    }

    /** Masks an email address (first character and domain) or any other destination (last two characters). */
    static String mask(String destination) {
        if (destination == null || destination.isEmpty()) {
            return null;
        }
        int at = destination.indexOf('@');
        if (at > 0) {
            return destination.charAt(0) + "***" + destination.substring(at);
        }
        return destination.length() <= 2 ? "**" : "***" + destination.substring(destination.length() - 2);
    }

    private static Instant instant(java.sql.ResultSet rs, String column) throws java.sql.SQLException {
        Timestamp t = rs.getTimestamp(column);
        return t == null ? null : t.toInstant();
    }

    private static ProblemException notFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, "NOTIFICATION_NOT_FOUND", "No such notification.");
    }
}
