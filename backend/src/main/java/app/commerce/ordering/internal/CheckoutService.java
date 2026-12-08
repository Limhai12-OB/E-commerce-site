package app.commerce.ordering.internal;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Clock;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import app.commerce.audit.ActorType;
import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.cart.CartOwner;
import app.commerce.cart.Carts;
import app.commerce.catalog.CatalogQuery;
import app.commerce.catalog.SkuDisplay;
import app.commerce.catalog.SkuSummary;
import app.commerce.configuration.FulfillmentConfiguration;
import app.commerce.identity.CustomerDirectory;
import app.commerce.inventory.InventoryReservations;
import app.commerce.inventory.StockAvailability;
import app.commerce.ordering.OrderPlaced;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.idempotency.IdempotencyService;
import app.commerce.shared.money.Money;
import app.commerce.shared.text.CambodianAddress;
import app.commerce.shared.web.FieldErrors;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

/**
 * Checkout and order placement (EP-CHK-01 to EP-CHK-03, OP-01, WF-07). Prices, charges, and totals come only from
 * recorded values; amounts sent by the client are compared, never used (FR-CHK-015). Placement is one transaction:
 * the order, its snapshots, its payment record, its history, and its reservations are created together or not at all
 * (NFR-REL-001), and one purchase attempt (idempotency key) creates at most one order (FR-CHK-018).
 *
 * <p>Owner decisions of 2026-12-08: delivery is free (UBD-14); orders stay PLACED until staff confirm them (UBD-56);
 * contact details are a name and a phone number (FR-CHK-007). Payment methods are the offline methods of FR-PAY-001;
 * nothing is charged or processed here.
 */
@Service
class CheckoutService {

    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final Carts carts;
    private final CatalogQuery catalog;
    private final StockAvailability stock;
    private final InventoryReservations reservations;
    private final FulfillmentConfiguration fulfillment;
    private final CustomerDirectory customers;
    private final IdempotencyService idempotency;
    private final AuditLog audit;
    private final ApplicationEventPublisher events;
    private final OrderReader reader;
    private final Clock clock;

    CheckoutService(JdbcClient jdbc, JsonMapper json, Carts carts, CatalogQuery catalog, StockAvailability stock,
            InventoryReservations reservations, FulfillmentConfiguration fulfillment, CustomerDirectory customers,
            IdempotencyService idempotency, AuditLog audit, ApplicationEventPublisher events, OrderReader reader,
            Clock clock) {
        this.jdbc = jdbc;
        this.json = json;
        this.carts = carts;
        this.catalog = catalog;
        this.stock = stock;
        this.reservations = reservations;
        this.fulfillment = fulfillment;
        this.customers = customers;
        this.idempotency = idempotency;
        this.audit = audit;
        this.events = events;
        this.reader = reader;
        this.clock = clock;
    }

    // ---- input and views ---------------------------------------------------------------------------------------

    record AddressInput(String recipientName, String recipientPhone, String addressLine, String commune,
            String district, String province, String landmark) {
    }

    record FulfillmentInput(String method, AddressInput address, UUID savedAddressId, UUID pickupLocationId) {
    }

    record ContactInput(String name, String phone) {
    }

    record QuoteInput(FulfillmentInput fulfillment, String paymentMethod) {
    }

    record PlaceInput(UUID cartId, Money expectedTotal, ContactInput contact, FulfillmentInput fulfillment,
            String paymentMethod, Boolean termsAccepted, String locale) {
    }

    record QuoteLine(UUID itemId, UUID skuId, Map<String, String> productName, List<SkuDisplay.OptionLabel> options,
            UUID imageId, int quantity, Money unitPrice, Money lineTotal, String availability, Integer availableQuantity,
            List<String> issues) {
    }

    record Issue(String code, String field, UUID skuId) {
    }

    record AreaRef(String code, Map<String, String> name) {
    }

    record QuoteView(UUID cartId, String fulfillmentMethod, List<QuoteLine> lines, List<QuoteLine> excludedLines,
            Money subtotal, Money deliveryCharge, Money total, String currency, AreaRef serviceArea,
            FulfillmentConfiguration.PickupLocation pickupLocation, List<String> paymentMethods,
            Map<String, String> estimate, boolean termsRequired, List<Issue> issues, boolean placeable) {
    }

    record MethodOption(String method, boolean available, List<String> paymentMethods, Money deliveryCharge,
            List<AreaRef> serviceAreas, FulfillmentConfiguration.PickupLocation pickupLocation,
            Map<String, String> estimate, String unavailableReason) {
    }

    record OptionsView(List<MethodOption> methods, List<String> requiredContactFields, boolean termsRequired,
            String currency) {
    }

    /** The resolved fulfillment of a quote, kept for placement. */
    record Resolved(String method, CambodianAddress address, FulfillmentConfiguration.ServiceArea area,
            FulfillmentConfiguration.PickupLocation pickup, BigDecimal deliveryCharge) {
    }

    record Priced(QuoteView view, List<PricedLine> lines, Resolved resolved, CheckoutRules.Totals totals) {
    }

    record PricedLine(UUID skuId, SkuSummary sku, SkuDisplay display, int quantity, BigDecimal lineTotal) {
    }

    // ---- EP-CHK-01 ---------------------------------------------------------------------------------------------

    /**
     * @param customer whether a customer is signed in. Owner decision of 2026-12-08 (UBD-25 open): guests have no
     *                 channel that can carry a pickup code, so pickup is offered to signed-in customers only.
     */
    @Transactional(readOnly = true)
    public OptionsView options(boolean customer) {
        List<FulfillmentConfiguration.ServiceArea> areas = fulfillment.activeServiceAreas();
        Optional<FulfillmentConfiguration.PickupLocation> pickup = fulfillment.activePickupLocation();
        FulfillmentConfiguration.DeliveryCharge charge = fulfillment.deliveryCharge();
        List<MethodOption> methods = List.of(
                new MethodOption(CheckoutRules.DELIVERY, !areas.isEmpty(),
                        List.of(CheckoutRules.CASH_ON_DELIVERY), Money.of(charge.amount(), charge.currency()),
                        areas.stream().map(a -> new AreaRef(a.code(), a.name())).toList(), null, null,
                        areas.isEmpty() ? "NOT_CONFIGURED" : null),
                new MethodOption(CheckoutRules.PICKUP, pickup.isPresent() && customer,
                        List.of(CheckoutRules.PAY_AT_PICKUP), null, List.of(), pickup.orElse(null), null,
                        pickup.isEmpty() ? "NOT_CONFIGURED" : customer ? null : "SIGN_IN_REQUIRED"));
        return new OptionsView(methods, List.of("name", "phone"), false, Money.USD);
    }

    // ---- EP-CHK-02 ---------------------------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public QuoteView quote(CartOwner owner, QuoteInput input) {
        Carts.CheckoutCart cart = carts.read(owner).orElse(null);
        return price(cart, owner, input == null ? null : input.fulfillment(),
                input == null ? null : input.paymentMethod()).view();
    }

    // ---- EP-CHK-03 ---------------------------------------------------------------------------------------------

    record Placement(UUID orderId, boolean replayed) {
    }

    @Transactional
    public Placement place(CartOwner owner, String key, PlaceInput input) {
        // Lock waits are bounded; a timeout answers 503 TRY_AGAIN and the client resubmits with the same key.
        jdbc.sql("set local lock_timeout = '5s'").update();
        if (input == null) {
            throw FieldErrors.invalid("", "REQUIRED", "The order details are required.");
        }
        if (input.cartId() == null) {
            throw FieldErrors.invalid("cartId", "REQUIRED", "The cart is required.");
        }
        if (input.expectedTotal() == null) {
            throw FieldErrors.invalid("expectedTotal", "REQUIRED", "Confirm the total shown.");
        }
        Money.parse("expectedTotal.amount", input.expectedTotal().amount());
        if (!Money.USD.equals(input.expectedTotal().currency())) {
            throw FieldErrors.invalid("expectedTotal.currency", "UNSUPPORTED_CURRENCY", "Prices are in USD.");
        }
        ContactInput contact = contact(input.contact());
        String locale = locale(input.locale());
        if (!owner.known()) {
            throw cartNotFound();
        }
        IdempotencyService.Outcome outcome = idempotency.execute("ORDER_PLACEMENT:" + owner.scopeKey(), key,
                json.writeValueAsString(input), "ORDER", 201,
                () -> create(owner, input, contact, locale));
        return new Placement(outcome.resourceId(), outcome.replayed());
    }

    private UUID create(CartOwner owner, PlaceInput input, ContactInput contact, String locale) {
        Carts.CheckoutCart cart = carts.lockForCheckout(owner)
            .filter(c -> c.id().equals(input.cartId()))
            .orElseThrow(CheckoutService::cartNotFound);
        if (input.fulfillment() == null || input.fulfillment().method() == null) {
            throw FieldErrors.invalid("fulfillment.method", "REQUIRED", "Choose delivery or pickup.");
        }
        // Task 17A (finding F-16A-03): lock the SKU and product rows before pricing. A concurrent price change,
        // unpublication, or SKU deactivation either commits first, and this placement sees it, or waits until this
        // placement commits; the order never records a price or availability that was already replaced.
        catalog.lockForSale(cart.lines().stream().map(Carts.Line::skuId).toList());
        Priced priced = price(cart, owner, input.fulfillment(), input.paymentMethod());
        refuseBlockingIssues(priced);
        if (!CheckoutRules.paymentMethodAllowed(priced.resolved().method(), input.paymentMethod())) {
            throw new ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, OrderCodes.PAYMENT_METHOD_NOT_ALLOWED,
                    "This payment method is not available for the chosen fulfillment method.",
                    Map.of("allowed", CheckoutRules.paymentMethodFor(priced.resolved().method()).stream().toList()));
        }
        if (!CheckoutRules.confirmedTotalMatches(input.expectedTotal(), priced.totals().total())) {
            throw new ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, OrderCodes.PRICE_CHANGED,
                    "The total has changed. Review the new total and confirm again.",
                    Map.of("quote", priced.view()));
        }
        Timestamp now = Timestamp.from(clock.instant());
        Resolved r = priced.resolved();
        UUID orderId = insertOrder(owner, input, contact, locale, priced, now);
        List<InventoryReservations.Line> toReserve = new ArrayList<>();
        int number = 1;
        for (PricedLine line : priced.lines()) {
            UUID lineId = jdbc.sql("""
                    insert into order_line (order_id, line_number, product_id, sku_id, sku_code, product_name,
                        option_summary, unit_price_amount, quantity, line_total_amount)
                    values (:order, :number, :product, :sku, :code, cast(:name as jsonb), cast(:options as jsonb),
                        :price, :quantity, :total) returning id""")
                .param("order", orderId).param("number", number++).param("product", line.sku().productId())
                .param("sku", line.skuId()).param("code", line.sku().skuCode())
                .param("name", json.writeValueAsString(names(line.sku())))
                .param("options", json.writeValueAsString(line.display() == null ? List.of() : line.display().options()))
                .param("price", line.sku().priceAmount()).param("quantity", line.quantity())
                .param("total", line.lineTotal()).query(UUID.class).single();
            toReserve.add(new InventoryReservations.Line(lineId, line.skuId(), line.quantity()));
        }
        if (CheckoutRules.DELIVERY.equals(r.method())) {
            CambodianAddress a = r.address();
            jdbc.sql("""
                    insert into order_address (order_id, recipient_name, recipient_phone, address_line, commune,
                        district, province, landmark, service_area_id)
                    values (:order, :name, :phone, :line, :commune, :district, :province, :landmark, :area)""")
                .param("order", orderId).param("name", a.recipientName()).param("phone", a.recipientPhone())
                .param("line", a.addressLine()).param("commune", a.commune()).param("district", a.district())
                .param("province", a.province()).param("landmark", a.landmark()).param("area", r.area().id())
                .update();
        }
        if (CheckoutRules.PICKUP.equals(r.method())) {
            // Task 17A (finding F-16A-02): the pickup location as it is now, kept with the order (FR-ORD-002).
            FulfillmentConfiguration.PickupLocation p = r.pickup();
            jdbc.sql("""
                    insert into order_pickup_location (order_id, pickup_location_id, name, address, collection_hours,
                        captured_at)
                    values (:order, :location, cast(:name as jsonb), cast(:address as jsonb), cast(:hours as jsonb),
                        :now)""")
                .param("order", orderId).param("location", p.id()).param("name", json.writeValueAsString(p.name()))
                .param("address", json.writeValueAsString(p.address()))
                .param("hours", p.collectionHours() == null ? null : json.writeValueAsString(p.collectionHours()))
                .param("now", now).update();
        }
        jdbc.sql("""
                insert into order_payment (order_id, method_code, state, amount_due, currency, created_at, updated_at)
                values (:order, :method, 'AWAITING_PAYMENT', :due, 'USD', :now, :now)""")
            .param("order", orderId).param("method", input.paymentMethod()).param("due", priced.totals().total())
            .param("now", now).update();
        // Reserve every line in full, or fail the whole placement (FR-INV-015); the ledger serializes competitors.
        InventoryReservations.Actor actor = owner.isCustomer()
                ? new InventoryReservations.Actor(ActorType.CUSTOMER, owner.customerId())
                : new InventoryReservations.Actor(ActorType.GUEST, null);
        reservations.reserve(orderId, toReserve, actor);
        String actorType = owner.isCustomer() ? "CUSTOMER" : "GUEST";
        UUID actorId = owner.customerId();
        history(orderId, "ORDER", null, OrderStates.PLACED, actorType, actorId, now);
        history(orderId, "PAYMENT", null, "AWAITING_PAYMENT", actorType, actorId, now);
        history(orderId, "RESERVATION", null, "ACTIVE", actorType, actorId, now);
        String reference = jdbc.sql("select order_reference from customer_order where id = :id").param("id", orderId)
            .query(String.class).single();
        Map<String, Object> auditValues = new LinkedHashMap<>();
        auditValues.put("reference", OrderReferences.display(reference));
        auditValues.put("state", OrderStates.PLACED);
        auditValues.put("fulfillmentMethod", r.method());
        auditValues.put("paymentMethod", input.paymentMethod());
        auditValues.put("lines", priced.lines().size());
        auditValues.put("total", priced.totals().total().toPlainString());
        auditValues.put("currency", Money.USD);
        audit.record((owner.isCustomer() ? AuditEntry.customer(owner.customerId(), "ORDER_PLACED")
                : AuditEntry.guest("ORDER_PLACED")).resource("ORDER", orderId).next(auditValues).build());
        carts.removeOrderedLines(cart.id(), priced.lines().stream().map(PricedLine::skuId).toList());
        events.publishEvent(new OrderPlaced(orderId, OrderReferences.display(reference), owner.customerId(), locale,
                r.method(), priced.totals().total(), Money.USD));
        return orderId;
    }

    private UUID insertOrder(CartOwner owner, PlaceInput input, ContactInput contact, String locale, Priced priced,
            Timestamp now) {
        Resolved r = priced.resolved();
        // A reference collision (about 1 in 10^15 per pair) inserts nothing and is retried with a new reference;
        // ON CONFLICT keeps the transaction usable, which a failed insert would not in PostgreSQL.
        for (int attempt = 0; attempt < 5; attempt++) {
            Optional<UUID> id = jdbc.sql("""
                    insert into customer_order (order_reference, customer_id, state, fulfillment_method, locale,
                        contact_name, contact_phone, currency, subtotal_amount, delivery_charge_amount,
                        total_amount, pickup_location_id, terms_accepted_at, cart_id, placed_at, created_at,
                        updated_at)
                    values (:reference, :customer, 'PLACED', :method, :locale, :name, :phone, 'USD', :subtotal,
                        :delivery, :total, :pickup, :terms, :cart, :now, :now, :now)
                    on conflict (order_reference) do nothing returning id""")
                .param("reference", OrderReferences.generate()).param("customer", owner.customerId())
                .param("method", r.method()).param("locale", locale).param("name", contact.name())
                .param("phone", contact.phone()).param("subtotal", priced.totals().subtotal())
                .param("delivery", priced.totals().deliveryCharge()).param("total", priced.totals().total())
                .param("pickup", r.pickup() == null ? null : r.pickup().id())
                .param("terms", Boolean.TRUE.equals(input.termsAccepted()) ? now : null)
                .param("cart", input.cartId()).param("now", now).query(UUID.class).optional();
            if (id.isPresent()) {
                return id.get();
            }
        }
        throw new ProblemException(HttpStatus.SERVICE_UNAVAILABLE, ProblemCodes.TRY_AGAIN,
                "The order could not be placed. Submit it again.", Map.of(ProblemException.RETRY_AFTER, 1));
    }

    private void history(UUID orderId, String lifecycle, String from, String to, String actorType, UUID actorId,
            Timestamp now) {
        jdbc.sql("""
                insert into order_lifecycle_event (order_id, lifecycle, from_state, to_state, actor_type, actor_id,
                    occurred_at)
                values (:order, :lifecycle, :from, :to, :type, :actor, :now)""")
            .param("order", orderId).param("lifecycle", lifecycle).param("from", from).param("to", to)
            .param("type", actorType).param("actor", actorId).param("now", now).update();
    }

    /** The order view returned for a placement and for its replays. */
    @Transactional(readOnly = true)
    public OrderReader.CustomerOrderView placed(UUID orderId) {
        return reader.customerView(orderId);
    }

    // ---- pricing (shared by quote and placement) ---------------------------------------------------------------

    Priced price(Carts.CheckoutCart cart, CartOwner owner, FulfillmentInput fulfillmentInput, String paymentMethod) {
        List<Issue> issues = new ArrayList<>();
        List<QuoteLine> lines = new ArrayList<>();
        List<QuoteLine> excluded = new ArrayList<>();
        List<PricedLine> priced = new ArrayList<>();
        if (cart == null || cart.lines().isEmpty()) {
            issues.add(new Issue("CART_EMPTY", null, null));
        } else {
            List<UUID> skuIds = cart.lines().stream().map(Carts.Line::skuId).toList();
            Map<UUID, SkuSummary> skus = catalog.skus(skuIds);
            Map<UUID, SkuDisplay> display = catalog.display(skuIds);
            Map<UUID, Integer> available = stock.available(skuIds);
            for (Carts.Line line : cart.lines()) {
                SkuSummary sku = skus.get(line.skuId());
                SkuDisplay shown = display.get(line.skuId());
                Map<String, String> name = sku == null ? Map.of() : names(sku);
                if (sku == null || !sku.offered()) {
                    // Lines that can no longer be bought are excluded from checkout (FR-CHK-003).
                    excluded.add(new QuoteLine(line.itemId(), line.skuId(), name,
                            shown == null ? List.of() : shown.options(), shown == null ? null : shown.imageId(),
                            line.quantity(), null, null, "UNAVAILABLE", null, List.of("NOT_PURCHASABLE")));
                    issues.add(new Issue("LINE_EXCLUDED", null, line.skuId()));
                    continue;
                }
                BigDecimal total = CheckoutRules.lineTotal(sku.priceAmount(), line.quantity());
                int free = available.getOrDefault(line.skuId(), 0);
                String availability = free <= 0 ? "UNAVAILABLE" : free < line.quantity() ? "LIMITED" : "AVAILABLE";
                List<String> lineIssues = new ArrayList<>();
                if (!"AVAILABLE".equals(availability)) {
                    lineIssues.add(free <= 0 ? "OUT_OF_STOCK" : "QUANTITY_EXCEEDS_AVAILABLE");
                    issues.add(new Issue("INSUFFICIENT_STOCK", null, line.skuId()));
                }
                lines.add(new QuoteLine(line.itemId(), line.skuId(), name, shown == null ? List.of() : shown.options(),
                        shown == null ? null : shown.imageId(), line.quantity(), Money.usd(sku.priceAmount()),
                        Money.usd(total), availability, "LIMITED".equals(availability) ? free : null,
                        List.copyOf(lineIssues)));
                priced.add(new PricedLine(line.skuId(), sku, shown, line.quantity(), total));
            }
            if (priced.isEmpty() && !cart.lines().isEmpty()) {
                issues.add(new Issue("CART_EMPTY", null, null));
            }
        }
        Resolved resolved = resolve(fulfillmentInput, owner, issues);
        if (resolved != null && paymentMethod != null
                && !CheckoutRules.paymentMethodAllowed(resolved.method(), paymentMethod)) {
            issues.add(new Issue("PAYMENT_METHOD_NOT_ALLOWED", "paymentMethod", null));
        }
        CheckoutRules.Totals totals = CheckoutRules.totals(priced.stream().map(PricedLine::lineTotal).toList(),
                resolved == null ? null : resolved.deliveryCharge());
        boolean placeable = issues.stream().noneMatch(i -> !"LINE_EXCLUDED".equals(i.code())) && resolved != null;
        QuoteView view = new QuoteView(cart == null ? null : cart.id(), resolved == null ? null : resolved.method(),
                List.copyOf(lines), List.copyOf(excluded), Money.usd(totals.subtotal()),
                totals.deliveryCharge() == null ? null : Money.usd(totals.deliveryCharge()),
                Money.usd(totals.total()), Money.USD,
                resolved == null || resolved.area() == null ? null
                        : new AreaRef(resolved.area().code(), resolved.area().name()),
                resolved == null ? null : resolved.pickup(),
                resolved == null ? List.of()
                        : CheckoutRules.paymentMethodFor(resolved.method()).stream().toList(),
                null, false, List.copyOf(issues), placeable);
        return new Priced(view, priced, resolved, totals);
    }

    private Resolved resolve(FulfillmentInput input, CartOwner owner, List<Issue> issues) {
        if (input == null || input.method() == null) {
            issues.add(new Issue("FULFILLMENT_METHOD_REQUIRED", "fulfillment.method", null));
            return null;
        }
        String method = input.method();
        if (CheckoutRules.PICKUP.equals(method)) {
            if (input.address() != null || input.savedAddressId() != null) {
                throw FieldErrors.invalid("fulfillment.address", "CONFLICTING_INPUT",
                        "A pickup order has no delivery address.");
            }
            Optional<FulfillmentConfiguration.PickupLocation> pickup = fulfillment.activePickupLocation();
            if (pickup.isEmpty()) {
                issues.add(new Issue("PICKUP_NOT_CONFIGURED", "fulfillment.method", null));
                return null;
            }
            if (!owner.isCustomer()) {
                // Owner decision of 2026-12-08: pickup for signed-in customers only until UBD-25 is decided.
                issues.add(new Issue(OrderCodes.PICKUP_REQUIRES_SIGN_IN, "fulfillment.method", null));
                return null;
            }
            if (input.pickupLocationId() != null && !input.pickupLocationId().equals(pickup.get().id())) {
                throw FieldErrors.invalid("fulfillment.pickupLocationId", "UNKNOWN", "Unknown pickup location.");
            }
            return new Resolved(method, null, null, pickup.get(), null);
        }
        if (!CheckoutRules.DELIVERY.equals(method)) {
            throw FieldErrors.invalid("fulfillment.method", "INVALID", "Use DELIVERY or PICKUP.");
        }
        if (input.pickupLocationId() != null) {
            throw FieldErrors.invalid("fulfillment.pickupLocationId", "CONFLICTING_INPUT",
                    "A delivery order has no pickup location.");
        }
        if (fulfillment.activeServiceAreas().isEmpty()) {
            issues.add(new Issue("DELIVERY_NOT_CONFIGURED", "fulfillment.method", null));
            return null;
        }
        CambodianAddress address;
        if (input.savedAddressId() != null) {
            if (input.address() != null) {
                throw FieldErrors.invalid("fulfillment.address", "CONFLICTING_INPUT",
                        "Give either a saved address or a new address.");
            }
            if (!owner.isCustomer()) {
                throw FieldErrors.invalid("fulfillment.savedAddressId", "UNKNOWN", "Unknown address.");
            }
            address = customers.savedAddress(owner.customerId(), input.savedAddressId())
                .orElseThrow(() -> FieldErrors.invalid("fulfillment.savedAddressId", "UNKNOWN", "Unknown address."));
        } else if (input.address() != null) {
            AddressInput a = input.address();
            address = CambodianAddress.validated("fulfillment.address", new CambodianAddress(a.recipientName(),
                    a.recipientPhone(), a.addressLine(), a.commune(), a.district(), a.province(), a.landmark()));
        } else {
            issues.add(new Issue("ADDRESS_REQUIRED", "fulfillment.address", null));
            return null;
        }
        Optional<FulfillmentConfiguration.ServiceArea> area = fulfillment.areaFor(address.province(),
                address.district());
        if (area.isEmpty()) {
            // Outside the service area: pickup is offered instead (FR-CHK-009).
            issues.add(new Issue("AREA_NOT_SERVED", "fulfillment.address.province", null));
            return null;
        }
        return new Resolved(method, address, area.get(), null, fulfillment.deliveryCharge().amount());
    }

    private static void refuseBlockingIssues(Priced priced) {
        for (Issue issue : priced.view().issues()) {
            switch (issue.code()) {
                case "CART_EMPTY" -> throw cartNotFound();
                case "FULFILLMENT_METHOD_REQUIRED", "ADDRESS_REQUIRED" ->
                    throw FieldErrors.invalid(issue.field(), "REQUIRED", "This information is required.");
                case "DELIVERY_NOT_CONFIGURED", "PICKUP_NOT_CONFIGURED" ->
                    throw new ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, ProblemCodes.POLICY_NOT_CONFIGURED,
                            "This fulfillment method is not available yet.", Map.of("reason", issue.code()));
                case OrderCodes.PICKUP_REQUIRES_SIGN_IN -> throw new ProblemException(
                        HttpStatus.UNPROCESSABLE_CONTENT, OrderCodes.PICKUP_REQUIRES_SIGN_IN,
                        "Sign in to choose pickup. Guests can choose delivery.");
                case "AREA_NOT_SERVED" -> throw new ProblemException(HttpStatus.UNPROCESSABLE_CONTENT,
                        OrderCodes.AREA_NOT_SERVED, "We do not deliver to this address. Pickup is available instead.");
                default -> {
                    // Stock is decided by the reservation under lock; excluded lines are not ordered.
                }
            }
        }
    }

    static ContactInput contact(ContactInput input) {
        if (input == null) {
            throw FieldErrors.invalid("contact", "REQUIRED", "A name and phone number are required.");
        }
        return new ContactInput(CambodianAddress.required("contact.name", input.name(), 100),
                CambodianAddress.phone("contact.phone", input.phone()));
    }

    static String locale(String value) {
        if (value == null) {
            return "km";
        }
        if (!Set.of("km", "en").contains(value)) {
            throw FieldErrors.invalid("locale", "UNSUPPORTED_LOCALE", "Use km or en.");
        }
        return value;
    }

    static Map<String, String> names(SkuSummary sku) {
        Map<String, String> name = new LinkedHashMap<>();
        if (sku.nameKm() != null) {
            name.put("km", sku.nameKm());
        }
        if (sku.nameEn() != null) {
            name.put("en", sku.nameEn());
        }
        return name;
    }

    static ProblemException cartNotFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, OrderCodes.CART_NOT_FOUND,
                "There is no cart with items to order.");
    }
}
