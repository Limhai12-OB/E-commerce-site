package app.commerce.ordering.internal;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import app.commerce.catalog.SkuDisplay;
import app.commerce.inventory.InventoryReservations;
import app.commerce.ordering.OrderQuery;
import app.commerce.shared.money.Money;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Order views built from the order's own snapshots (FR-ORD-002), never from the current catalog. The customer view
 * shows the order, payment, and fulfillment states separately (FR-ORD-006) and their history without staff
 * identities; the staff view adds SKU codes, actors, and reservations.
 */
@Component
class OrderReader implements OrderQuery {

    private static final TypeReference<Map<String, String>> LABEL = new TypeReference<>() {
    };
    private static final TypeReference<List<SkuDisplay.OptionLabel>> OPTIONS = new TypeReference<>() {
    };

    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final InventoryReservations reservations;

    OrderReader(JdbcClient jdbc, JsonMapper json, InventoryReservations reservations) {
        this.jdbc = jdbc;
        this.json = json;
        this.reservations = reservations;
    }

    record Row(UUID id, String reference, UUID customerId, String state, String fulfillmentMethod, String locale,
            String contactName, String contactPhone, BigDecimal subtotal, BigDecimal deliveryCharge, BigDecimal total,
            UUID pickupLocationId, Instant termsAcceptedAt, UUID cartId, Instant placedAt, Instant confirmedAt,
            UUID confirmedBy, Instant completedAt, Instant closedAt, String closeReason, Instant updatedAt,
            long version, String paymentMethod, String paymentState) {
    }

    record LineView(int lineNumber, UUID skuId, Map<String, String> productName, List<SkuDisplay.OptionLabel> options,
            int quantity, Money unitPrice, Money lineTotal) {
    }

    record StaffLineView(UUID id, int lineNumber, UUID productId, UUID skuId, String skuCode,
            Map<String, String> productName, List<SkuDisplay.OptionLabel> options, int quantity, Money unitPrice,
            Money lineTotal) {
    }

    record AddressView(String recipientName, String recipientPhone, String addressLine, String commune,
            String district, String province, String landmark) {
    }

    record PickupView(Map<String, String> name, Map<String, String> address, Map<String, String> collectionHours) {
    }

    record FulfillmentView(String method, String state, AddressView address, PickupView pickupLocation,
            Map<String, String> estimate) {
    }

    record PaymentView(String method, String state, Money amountDue) {
    }

    record HistoryEntry(String lifecycle, String fromState, String toState, Instant occurredAt) {
    }

    record StaffHistoryEntry(String lifecycle, String fromState, String toState, String actorType, UUID actorId,
            String reason, Instant occurredAt) {
    }

    record CustomerOrderView(String reference, String state, Instant placedAt, Instant confirmedAt, String locale,
            Map<String, String> contact, FulfillmentView fulfillment, PaymentView payment, List<LineView> lines,
            Money subtotal, Money deliveryCharge, Money total, String currency, List<HistoryEntry> history) {
    }

    record StaffOrderView(UUID id, String reference, String state, UUID customerId, boolean guest, Instant placedAt,
            Instant confirmedAt, UUID confirmedBy, Instant completedAt, Instant closedAt, String closeReason,
            String locale, Map<String, String> contact, FulfillmentView fulfillment, PaymentView payment,
            List<StaffLineView> lines, Money subtotal, Money deliveryCharge, Money total, String currency,
            Instant termsAcceptedAt, List<InventoryReservations.Reservation> reservations,
            List<StaffHistoryEntry> history, Instant updatedAt, long version) {
    }

    record Summary(String reference, String state, String fulfillmentMethod, String paymentState, Money total,
            int itemCount, Instant placedAt) {
    }

    record StaffSummary(UUID id, String reference, String state, String fulfillmentMethod, String paymentMethod,
            String paymentState, Money total, String contactName, String contactPhone, UUID customerId,
            int itemCount, Instant placedAt) {
    }

    static final String SELECT = """
            select o.*, p.method_code as payment_method, p.state as payment_state,
                   (select coalesce(sum(l.quantity), 0) from order_line l where l.order_id = o.id) as item_count
            from customer_order o join order_payment p on p.order_id = o.id""";

    Optional<Row> byReference(String reference) {
        return jdbc.sql(SELECT + " where o.order_reference = :r").param("r", reference).query(OrderReader::row)
            .optional();
    }

    Optional<Row> byId(UUID id) {
        return jdbc.sql(SELECT + " where o.id = :id").param("id", id).query(OrderReader::row).optional();
    }

    @Transactional(readOnly = true)
    public CustomerOrderView customerView(UUID orderId) {
        return customerView(byId(orderId).orElseThrow());
    }

    CustomerOrderView customerView(Row o) {
        List<LineView> lines = jdbc.sql("select * from order_line where order_id = :id order by line_number")
            .param("id", o.id())
            .query((rs, n) -> new LineView(rs.getInt("line_number"), rs.getObject("sku_id", UUID.class),
                    json.readValue(rs.getString("product_name"), LABEL),
                    json.readValue(rs.getString("option_summary"), OPTIONS), rs.getInt("quantity"),
                    Money.usd(rs.getBigDecimal("unit_price_amount")), Money.usd(rs.getBigDecimal("line_total_amount"))))
            .list();
        List<HistoryEntry> history = jdbc.sql("""
                select lifecycle, from_state, to_state, occurred_at from order_lifecycle_event
                where order_id = :id and lifecycle in ('ORDER', 'PAYMENT', 'FULFILLMENT')
                order by occurred_at, id""").param("id", o.id())
            .query((rs, n) -> new HistoryEntry(rs.getString("lifecycle"), rs.getString("from_state"),
                    rs.getString("to_state"), rs.getTimestamp("occurred_at").toInstant()))
            .list();
        return new CustomerOrderView(OrderReferences.display(o.reference()), o.state(), o.placedAt(), o.confirmedAt(),
                o.locale(), Map.of("name", o.contactName(), "phone", o.contactPhone()), fulfillment(o),
                new PaymentView(o.paymentMethod(), o.paymentState(), Money.usd(o.total())), lines,
                Money.usd(o.subtotal()), o.deliveryCharge() == null ? null : Money.usd(o.deliveryCharge()),
                Money.usd(o.total()), Money.USD, history);
    }

    StaffOrderView staffView(Row o) {
        List<StaffLineView> lines = jdbc.sql("select * from order_line where order_id = :id order by line_number")
            .param("id", o.id())
            .query((rs, n) -> new StaffLineView(rs.getObject("id", UUID.class), rs.getInt("line_number"),
                    rs.getObject("product_id", UUID.class), rs.getObject("sku_id", UUID.class),
                    rs.getString("sku_code"), json.readValue(rs.getString("product_name"), LABEL),
                    json.readValue(rs.getString("option_summary"), OPTIONS), rs.getInt("quantity"),
                    Money.usd(rs.getBigDecimal("unit_price_amount")), Money.usd(rs.getBigDecimal("line_total_amount"))))
            .list();
        return new StaffOrderView(o.id(), OrderReferences.display(o.reference()), o.state(), o.customerId(),
                o.customerId() == null, o.placedAt(), o.confirmedAt(), o.confirmedBy(), o.completedAt(), o.closedAt(),
                o.closeReason(), o.locale(), Map.of("name", o.contactName(), "phone", o.contactPhone()),
                fulfillment(o), new PaymentView(o.paymentMethod(), o.paymentState(), Money.usd(o.total())), lines,
                Money.usd(o.subtotal()), o.deliveryCharge() == null ? null : Money.usd(o.deliveryCharge()),
                Money.usd(o.total()), Money.USD, o.termsAcceptedAt(), reservations.forOrder(o.id()),
                staffHistory(o.id()), o.updatedAt(), o.version());
    }

    List<StaffHistoryEntry> staffHistory(UUID orderId) {
        return jdbc.sql("select * from order_lifecycle_event where order_id = :id order by occurred_at, id")
            .param("id", orderId)
            .query((rs, n) -> new StaffHistoryEntry(rs.getString("lifecycle"), rs.getString("from_state"),
                    rs.getString("to_state"), rs.getString("actor_type"), rs.getObject("actor_id", UUID.class),
                    rs.getString("reason"), rs.getTimestamp("occurred_at").toInstant()))
            .list();
    }

    private FulfillmentView fulfillment(Row o) {
        AddressView address = null;
        PickupView pickup = null;
        if (CheckoutRules.DELIVERY.equals(o.fulfillmentMethod())) {
            address = jdbc.sql("select * from order_address where order_id = :id").param("id", o.id())
                .query((rs, n) -> new AddressView(rs.getString("recipient_name"), rs.getString("recipient_phone"),
                        rs.getString("address_line"), rs.getString("commune"), rs.getString("district"),
                        rs.getString("province"), rs.getString("landmark")))
                .optional().orElse(null);
        } else if (o.pickupLocationId() != null) {
            pickup = jdbc.sql("select name, address, collection_hours from pickup_location where id = :id")
                .param("id", o.pickupLocationId())
                .query((rs, n) -> new PickupView(json.readValue(rs.getString("name"), LABEL),
                        json.readValue(rs.getString("address"), LABEL),
                        rs.getString("collection_hours") == null ? null
                                : json.readValue(rs.getString("collection_hours"), LABEL)))
                .optional().orElse(null);
        }
        // The fulfillment lifecycle (SM-05, SM-06) starts with the fulfillment module; until then it has no state.
        return new FulfillmentView(o.fulfillmentMethod(), null, address, pickup, null);
    }

    static Summary summary(ResultSet rs) throws SQLException {
        return new Summary(OrderReferences.display(rs.getString("order_reference")), rs.getString("state"),
                rs.getString("fulfillment_method"), rs.getString("payment_state"),
                Money.usd(rs.getBigDecimal("total_amount")), rs.getInt("item_count"),
                rs.getTimestamp("placed_at").toInstant());
    }

    static StaffSummary staffSummary(ResultSet rs) throws SQLException {
        return new StaffSummary(rs.getObject("id", UUID.class),
                OrderReferences.display(rs.getString("order_reference")), rs.getString("state"),
                rs.getString("fulfillment_method"), rs.getString("payment_method"), rs.getString("payment_state"),
                Money.usd(rs.getBigDecimal("total_amount")), rs.getString("contact_name"),
                rs.getString("contact_phone"), rs.getObject("customer_id", UUID.class), rs.getInt("item_count"),
                rs.getTimestamp("placed_at").toInstant());
    }

    // ---- OrderQuery --------------------------------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public Optional<OrderSummary> summary(UUID orderId) {
        return byId(orderId).map(o -> new OrderSummary(o.id(), OrderReferences.display(o.reference()),
                o.customerId(), o.state(), o.fulfillmentMethod(), o.paymentState(),
                jdbc.sql("select id, sku_id, quantity from order_line where order_id = :id order by line_number")
                    .param("id", o.id())
                    .query((rs, n) -> new Line(rs.getObject("id", UUID.class), rs.getObject("sku_id", UUID.class),
                            rs.getInt("quantity")))
                    .list(),
                o.version()));
    }

    static Row row(ResultSet rs, int n) throws SQLException {
        return new Row(rs.getObject("id", UUID.class), rs.getString("order_reference"),
                rs.getObject("customer_id", UUID.class), rs.getString("state"), rs.getString("fulfillment_method"),
                rs.getString("locale"), rs.getString("contact_name"), rs.getString("contact_phone"),
                rs.getBigDecimal("subtotal_amount"), rs.getBigDecimal("delivery_charge_amount"),
                rs.getBigDecimal("total_amount"), rs.getObject("pickup_location_id", UUID.class),
                instant(rs.getTimestamp("terms_accepted_at")), rs.getObject("cart_id", UUID.class),
                instant(rs.getTimestamp("placed_at")), instant(rs.getTimestamp("confirmed_at")),
                rs.getObject("confirmed_by", UUID.class), instant(rs.getTimestamp("completed_at")),
                instant(rs.getTimestamp("closed_at")), rs.getString("close_reason"),
                instant(rs.getTimestamp("updated_at")), rs.getLong("version"), rs.getString("payment_method"),
                rs.getString("payment_state"));
    }

    private static Instant instant(Timestamp t) {
        return t == null ? null : t.toInstant();
    }
}
