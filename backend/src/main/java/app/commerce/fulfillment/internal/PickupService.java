package app.commerce.fulfillment.internal;

import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.audit.AuditOutcome;
import app.commerce.fulfillment.FulfillmentEvent;
import app.commerce.identity.RequestLimits;
import app.commerce.ordering.OrderLifecycle;
import app.commerce.ordering.OrderQuery;
import app.commerce.shared.ProblemException;
import app.commerce.shared.crypto.KeyedHash;
import app.commerce.shared.crypto.SecretBox;
import app.commerce.shared.crypto.SecureTokens;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.web.FieldErrors;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Pickup code verification and collection (OP-05, WF-13, FR-PUP-005 to FR-PUP-007, NFR-SEC-034), and the customer's
 * view of their own code.
 *
 * <p>Verification and collection are two requests: staff verify the presented code (EP-PUP-02) and receive a
 * short-lived verification token bound to themselves and to the order; collection (EP-PUP-03) requires that token, so
 * it cannot be confirmed for another order or by another person. A failed verification is counted per order (after
 * the configured limit the order is flagged and further verification refused until a manager clears it) and per staff
 * member (a window limit in {@code request_throttle}). Failures are committed: the verification transaction returns a
 * result instead of throwing, and the controller answers the error after commit.
 */
@Service
class PickupService {

    static final String CODE_PURPOSE = "pickup-code";
    static final String TOKEN_PURPOSE = "pickup-verification";

    private final JdbcClient jdbc;
    private final FulfillmentStore store;
    private final OrderQuery orderQuery;
    private final OrderLifecycle orders;
    private final KeyedHash keyedHash;
    private final SecretBox secretBox;
    private final RequestLimits limits;
    private final PickupProperties properties;
    private final AuditLog audit;
    private final ApplicationEventPublisher events;
    private final FulfillmentService fulfillment;
    private final Clock clock;

    PickupService(JdbcClient jdbc, FulfillmentStore store, OrderQuery orderQuery, OrderLifecycle orders,
            KeyedHash keyedHash, SecretBox secretBox, RequestLimits limits, PickupProperties properties,
            AuditLog audit, ApplicationEventPublisher events, FulfillmentService fulfillment, Clock clock) {
        this.fulfillment = fulfillment;
        this.jdbc = jdbc;
        this.store = store;
        this.orderQuery = orderQuery;
        this.orders = orders;
        this.keyedHash = keyedHash;
        this.secretBox = secretBox;
        this.limits = limits;
        this.properties = properties;
        this.audit = audit;
        this.events = events;
        this.clock = clock;
    }

    /** Associated data of the code ciphertext: a ciphertext copied to another order does not decrypt. */
    static String aad(UUID fulfillmentId) {
        return "pickup-code:" + fulfillmentId;
    }

    // ---- EP-PUP-02 verification ---------------------------------------------------------------------------------

    record VerifyInput(String code, UUID fulfillmentId) {
    }

    record VerifiedLine(int lineNumber, String skuCode, Map<String, String> productName, int quantity) {
    }

    /** What the staff member needs at the counter; no code, no address. */
    record Verified(UUID fulfillmentId, String orderReference, String contactName, String paymentMethod,
            String paymentState, app.commerce.shared.money.Money amountDue, List<VerifiedLine> lines,
            String verificationToken, Instant verificationExpiresAt, long version) {
    }

    /** Either {@code verified} or a refusal to answer after the transaction committed. */
    record Result(Verified verified, ProblemException refusal) {
    }

    private record Authorization(UUID fulfillmentId, byte[] hmac, int failedAttempts, Instant flaggedAt,
            Instant consumedAt, Instant invalidatedAt) {
    }

    @PreAuthorize("hasAuthority('PICKUP_HANDOVER')")
    @Transactional
    public Result verify(VerifyInput input) {
        UUID staff = CurrentPrincipal.staffId();
        // 429 while this staff member is blocked; nothing is written.
        limits.checkPickupCodeVerification(staff.toString());
        Optional<String> code = PickupCodeFormat.normalize(input == null ? null : input.code());
        UUID fulfillmentId = input == null ? null : input.fulfillmentId();
        if (fulfillmentId == null) {
            // Lookup path: the code alone. A code that matches no live order counts against the staff member only.
            Optional<UUID> found = code.flatMap(c -> jdbc.sql("""
                    select fulfillment_id from pickup_authorization
                    where code_lookup_hmac = :h and consumed_at is null and invalidated_at is null""")
                .param("h", keyedHash.of(CODE_PURPOSE, c)).query(UUID.class).optional());
            if (found.isEmpty()) {
                return failure(staff, null, false);
            }
            fulfillmentId = found.get();
        }
        // Order-scoped path (or the order found above): fulfillment row, then its authorization (lock order 2, 3).
        FulfillmentStore.Row row = jdbc.sql("select * from fulfillment where id = :id for no key update")
            .param("id", fulfillmentId).query(FulfillmentStore::row).optional()
            .orElseThrow(FulfillmentStore::notFound);
        FulfillmentStore.requireMethod(row, FulfillmentStates.PICKUP);
        Authorization auth = lockAuthorization(row.id()).orElse(null);
        if (FulfillmentStates.COLLECTED.equals(row.state()) || auth != null && auth.consumedAt() != null) {
            throw alreadyCollected();
        }
        if (auth == null || !FulfillmentStates.COLLECTABLE.contains(row.state()) || auth.invalidatedAt() != null) {
            throw FulfillmentStore.invalidState(row.state());
        }
        if (auth.flaggedAt() != null) {
            audit.record(AuditEntry.staff(staff, "PICKUP_CODE_VERIFICATION_REFUSED").resource("FULFILLMENT", row.id())
                .outcome(AuditOutcome.DENIED).next(Map.of("reason", "FLAGGED")).build());
            return new Result(null, locked());
        }
        boolean matches = code.map(c -> KeyedHash.equal(keyedHash.of(CODE_PURPOSE, c), auth.hmac())).orElse(false);
        if (!matches) {
            return failure(staff, auth, true);
        }
        String token = SecureTokens.urlToken();
        Instant expires = clock.instant().plus(properties.verificationValidity());
        jdbc.sql("""
                update pickup_authorization set verification_token_hmac = :t, verified_by = :staff,
                    verification_expires_at = :expires where fulfillment_id = :f""")
            .param("t", keyedHash.of(TOKEN_PURPOSE, token)).param("staff", staff)
            .param("expires", Timestamp.from(expires)).param("f", row.id()).update();
        audit.record(AuditEntry.staff(staff, "PICKUP_CODE_VERIFIED").resource("FULFILLMENT", row.id()).build());
        OrderQuery.OrderDetails o = orderQuery.details(row.orderId()).orElseThrow();
        return new Result(new Verified(row.id(), o.reference(), o.contactName(), o.paymentMethod(), o.paymentState(),
                app.commerce.shared.money.Money.usd(o.amountDue()),
                o.lines().stream().map(l -> new VerifiedLine(l.lineNumber(), l.skuCode(), l.productName(),
                        l.quantity())).toList(),
                token, expires, row.version()), null);
    }

    /**
     * Counts a wrong code: per order when the order is known (flagged at the limit, with an order exception raised
     * for review), and per staff member always. The audit record never contains the code.
     */
    private Result failure(UUID staff, Authorization auth, boolean orderScoped) {
        boolean flagged = false;
        if (orderScoped && auth != null) {
            int attempts = jdbc.sql("""
                    update pickup_authorization set failed_attempts = failed_attempts + 1
                    where fulfillment_id = :f returning failed_attempts""")
                .param("f", auth.fulfillmentId()).query(Integer.class).single();
            if (attempts >= properties.maxFailedAttempts()) {
                flagged = true;
                jdbc.sql("update pickup_authorization set flagged_at = :now where fulfillment_id = :f and flagged_at is null")
                    .param("now", Timestamp.from(clock.instant())).param("f", auth.fulfillmentId()).update();
                UUID orderId = jdbc.sql("select order_id from fulfillment where id = :f")
                    .param("f", auth.fulfillmentId()).query(UUID.class).single();
                orders.raiseException(orderId, "PICKUP_CODE",
                        "Pickup code verification failed " + attempts + " times; verification is locked for review.");
                audit.record(AuditEntry.staff(staff, "PICKUP_CODE_FLAGGED").resource("FULFILLMENT", auth.fulfillmentId())
                    .outcome(AuditOutcome.DENIED).next(Map.of("failedAttempts", attempts)).build());
            }
        }
        audit.record(AuditEntry.staff(staff, "PICKUP_CODE_VERIFICATION_FAILED")
            .resource(auth == null ? "STAFF" : "FULFILLMENT", auth == null ? staff : auth.fulfillmentId())
            .outcome(AuditOutcome.DENIED)
            .next(Map.of("orderScoped", orderScoped)).build());
        // Counted in its own transaction, so the staff limit holds even though this request is refused.
        limits.countPickupCodeFailure(staff.toString());
        return new Result(null, flagged ? locked()
                : new ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, FulfillmentCodes.PICKUP_CODE_INVALID,
                        "The pickup code does not match."));
    }

    private Optional<Authorization> lockAuthorization(UUID fulfillmentId) {
        return jdbc.sql("select * from pickup_authorization where fulfillment_id = :f for update")
            .param("f", fulfillmentId)
            .query((rs, n) -> new Authorization(rs.getObject("fulfillment_id", UUID.class),
                    rs.getBytes("code_lookup_hmac"), rs.getInt("failed_attempts"),
                    FulfillmentStore.instant(rs, "flagged_at"), FulfillmentStore.instant(rs, "consumed_at"),
                    FulfillmentStore.instant(rs, "invalidated_at")))
            .optional();
    }

    // ---- EP-PUP-03 collection -----------------------------------------------------------------------------------

    record CollectInput(String verificationToken, String collectorName) {
    }

    /**
     * Collection (OP-05): READY_FOR_PICKUP or UNCOLLECTED to COLLECTED, consuming the reservations and deducting the
     * units once (FR-INV-021), invalidating the code (single use), and completing the order, in one transaction. Needs
     * this staff member's unexpired verification token and the recorded payment (FR-PUP-007; owner decision of
     * 2026-12-08: payment at pickup is recorded through EP-ORD-11 first). Owner decision of 2026-12-08 (BA-A06):
     * anyone presenting the code may collect; staff record the collector's name.
     */
    @PreAuthorize("hasAuthority('PICKUP_HANDOVER')")
    @Transactional
    public FulfillmentService.DetailView collect(UUID fulfillmentId, CollectInput input) {
        String token = input == null ? null : input.verificationToken();
        if (token == null || token.isBlank()) {
            throw FieldErrors.invalid("verificationToken", "REQUIRED", "Verify the pickup code first.");
        }
        String collector = FulfillmentService.text("collectorName", input.collectorName(), 100, true);
        UUID staff = CurrentPrincipal.staffId();
        FulfillmentStore.Locked lockedRows = store.lock(fulfillmentId);
        FulfillmentStore.Row r = lockedRows.fulfillment();
        FulfillmentStore.requireMethod(r, FulfillmentStates.PICKUP);
        record Token(byte[] hmac, UUID verifiedBy, Instant expires, Instant flagged, Instant consumed,
                Instant invalidated) {
        }
        Token t = jdbc.sql("select * from pickup_authorization where fulfillment_id = :f for update")
            .param("f", r.id())
            .query((rs, n) -> new Token(rs.getBytes("verification_token_hmac"), rs.getObject("verified_by", UUID.class),
                    FulfillmentStore.instant(rs, "verification_expires_at"), FulfillmentStore.instant(rs, "flagged_at"),
                    FulfillmentStore.instant(rs, "consumed_at"), FulfillmentStore.instant(rs, "invalidated_at")))
            .optional().orElse(null);
        if (FulfillmentStates.COLLECTED.equals(r.state()) || t != null && t.consumed() != null) {
            throw alreadyCollected();
        }
        FulfillmentStore.requireActiveOrder(lockedRows.order());
        if (t == null || !FulfillmentStates.COLLECTABLE.contains(r.state()) || t.invalidated() != null) {
            throw FulfillmentStore.invalidState(r.state());
        }
        if (t.flagged() != null) {
            throw locked();
        }
        boolean valid = t.hmac() != null && staff.equals(t.verifiedBy()) && t.expires() != null
                && t.expires().isAfter(clock.instant()) && KeyedHash.equal(keyedHash.of(TOKEN_PURPOSE, token), t.hmac());
        if (!valid) {
            audit.record(AuditEntry.staff(staff, "PICKUP_COLLECTION_REFUSED").resource("FULFILLMENT", r.id())
                .outcome(AuditOutcome.DENIED).next(Map.of("reason", "VERIFICATION_REQUIRED")).build());
            throw new ProblemException(HttpStatus.CONFLICT, FulfillmentCodes.VERIFICATION_REQUIRED,
                    "Verify the pickup code again before confirming collection.");
        }
        if (!"PAID".equals(lockedRows.order().paymentState())) {
            throw new ProblemException(HttpStatus.CONFLICT, OrderLifecycle.PAYMENT_NOT_RECORDED,
                    "Record the payment before handing over the goods.",
                    Map.of("paymentState", lockedRows.order().paymentState()));
        }
        Timestamp now = Timestamp.from(clock.instant());
        store.consumeReservations(lockedRows.order(), "COLLECTED", staff);
        int consumed = jdbc.sql("""
                update pickup_authorization set consumed_at = :now, verification_token_hmac = null, verified_by = null,
                    verification_expires_at = null where fulfillment_id = :f and consumed_at is null""")
            .param("now", now).param("f", r.id()).update();
        if (consumed != 1) {
            throw alreadyCollected();
        }
        store.transition(r, FulfillmentStates.COLLECTED, staff, null,
                ", stock_deducted_at = :now, handover_by = :staff, completed_at = :now, collector_name = :collector",
                Map.of("staff", staff, "collector", collector), now);
        orders.complete(r.orderId(), staff);
        // The collector's name is personal data: kept on the fulfillment, not copied into the audit record.
        audit.record(AuditEntry.staff(staff, "PICKUP_COLLECTED").resource("FULFILLMENT", r.id())
            .previous(Map.of("state", r.state())).next(Map.of("state", FulfillmentStates.COLLECTED)).build());
        OrderQuery.OrderDetails o = orderQuery.details(r.orderId()).orElseThrow();
        events.publishEvent(new FulfillmentEvent.OrderCollected(o.id(), o.reference(), o.customerId(), o.locale()));
        return fulfillment.detail(store.byId(fulfillmentId).orElseThrow());
    }

    // ---- flag clearance -----------------------------------------------------------------------------------------

    record ClearInput(String reason) {
    }

    /**
     * Ends the lock after repeated wrong codes, once a manager has reviewed the order (TGT-20 "flagged for staff
     * review"). The failure count restarts; the code itself is unchanged (no regeneration rule is approved).
     */
    @PreAuthorize("hasAuthority('ORDER_MANAGE')")
    @Transactional
    public void clearFlag(UUID fulfillmentId, ClearInput input) {
        String reason = FulfillmentService.text("reason", input == null ? null : input.reason(), 500, true);
        UUID staff = CurrentPrincipal.staffId();
        FulfillmentStore.Row r = store.byId(fulfillmentId).orElseThrow(FulfillmentStore::notFound);
        FulfillmentStore.requireMethod(r, FulfillmentStates.PICKUP);
        int updated = jdbc.sql("""
                update pickup_authorization set failed_attempts = 0, flagged_at = null
                where fulfillment_id = :f and flagged_at is not null and consumed_at is null and invalidated_at is null""")
            .param("f", fulfillmentId).update();
        if (updated != 1) {
            throw new ProblemException(HttpStatus.CONFLICT, FulfillmentCodes.NOT_FLAGGED,
                    "This pickup code is not locked.");
        }
        audit.record(AuditEntry.staff(staff, "PICKUP_CODE_FLAG_CLEARED").resource("FULFILLMENT", fulfillmentId)
            .reason(reason).build());
    }

    // ---- customer: own pickup code ------------------------------------------------------------------------------

    record CodeView(String orderReference, String code, Instant issuedAt, Map<String, String> pickupLocationName) {
    }

    /**
     * The pickup code of the signed-in customer's own ready order (FR-PUP-005, PD-004): decrypted only for its owner.
     * Another customer's order answers 404, as an unknown one does.
     */
    @Transactional(readOnly = true)
    public CodeView reveal(String reference) {
        UUID customer = CurrentPrincipal.customer().id();
        OrderQuery.OrderSummary order = orderQuery.findByReference(reference)
            .filter(o -> customer.equals(o.customerId()))
            .orElseThrow(() -> new ProblemException(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND",
                    "The order does not exist."));
        FulfillmentStore.Row r = store.byOrder(order.id()).filter(f -> FulfillmentStates.PICKUP.equals(f.method()))
            .orElseThrow(PickupService::notAvailable);
        record Sealed(byte[] ciphertext, Instant issued, Instant consumed, Instant invalidated) {
        }
        Sealed s = jdbc.sql("select * from pickup_authorization where fulfillment_id = :f").param("f", r.id())
            .query((rs, n) -> new Sealed(rs.getBytes("code_ciphertext"), FulfillmentStore.instant(rs, "issued_at"),
                    FulfillmentStore.instant(rs, "consumed_at"), FulfillmentStore.instant(rs, "invalidated_at")))
            .optional().orElseThrow(PickupService::notAvailable);
        if (!FulfillmentStates.COLLECTABLE.contains(r.state()) || s.consumed() != null || s.invalidated() != null) {
            throw notAvailable();
        }
        String code = new String(secretBox.decrypt(s.ciphertext(), aad(r.id())), StandardCharsets.US_ASCII);
        OrderQuery.OrderDetails details = orderQuery.details(order.id()).orElseThrow();
        return new CodeView(order.reference(), PickupCodeFormat.display(code), s.issued(),
                details.pickupLocation() == null ? null : details.pickupLocation().name());
    }

    private static ProblemException notAvailable() {
        return new ProblemException(HttpStatus.CONFLICT, FulfillmentCodes.PICKUP_CODE_NOT_AVAILABLE,
                "A pickup code is shown once the order is ready for pickup, until it is collected.");
    }

    private static ProblemException alreadyCollected() {
        return new ProblemException(HttpStatus.CONFLICT, FulfillmentCodes.PICKUP_ALREADY_COLLECTED,
                "This order has already been collected.");
    }

    private static ProblemException locked() {
        return new ProblemException(HttpStatus.CONFLICT, FulfillmentCodes.PICKUP_CODE_LOCKED,
                "Too many wrong codes for this order. A manager must review it before the code can be checked again.");
    }
}
