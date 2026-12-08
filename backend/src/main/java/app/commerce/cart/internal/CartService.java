package app.commerce.cart.internal;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import app.commerce.cart.CartOwner;
import app.commerce.cart.Carts;
import app.commerce.catalog.CatalogQuery;
import app.commerce.catalog.SkuDisplay;
import app.commerce.catalog.SkuSummary;
import app.commerce.inventory.StockAvailability;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.config.AppProperties;
import app.commerce.shared.crypto.KeyedHash;
import app.commerce.shared.crypto.SecureTokens;
import app.commerce.shared.money.Money;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.security.CustomerPrincipal;
import app.commerce.shared.web.FieldErrors;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Shopping carts (FR-CHK-001 to FR-CHK-005, OP-11). A cart holds SKUs and quantities only: no reservation and no
 * price commitment (RULE-CART-007). Every view is rechecked against the current catalog and available stock; lines that
 * can no longer be bought are shown and flagged, never removed silently (FR-CHK-003).
 *
 * <p>Owner decisions of 2026-12-08 (UBD-58): a cart is kept for 30 days after its last change; a guest's cart is
 * merged into the customer's cart at sign-in (same SKU: quantities added), then the guest cart is deleted.
 */
@Service
class CartService implements Carts {

    static final Duration RETENTION = Duration.ofDays(30);
    /** Technical limits (overflow and abuse), not business rules. */
    static final int MAX_QUANTITY = 999;
    static final int MAX_LINES = 100;
    static final String COOKIE_SECURE = "__Host-sf_cart";
    static final String COOKIE_LOCAL = "sf_cart";
    private static final String HASH_PURPOSE = "cart";

    private final JdbcClient jdbc;
    private final CatalogQuery catalog;
    private final StockAvailability stock;
    private final KeyedHash keyedHash;
    private final Clock clock;
    private final boolean secureCookie;

    CartService(JdbcClient jdbc, CatalogQuery catalog, StockAvailability stock, KeyedHash keyedHash, Clock clock,
            AppProperties properties) {
        this.jdbc = jdbc;
        this.catalog = catalog;
        this.stock = stock;
        this.keyedHash = keyedHash;
        this.clock = clock;
        this.secureCookie = properties.security().cookieSecure();
    }

    // ---- views -------------------------------------------------------------------------------------------------

    record LineView(UUID id, UUID skuId, String productSlug, Map<String, String> productName,
            List<SkuDisplay.OptionLabel> options, UUID imageId, int quantity, Money unitPrice,
            Money previousUnitPrice, Money lineTotal, String availability, Integer availableQuantity,
            boolean purchasable, List<String> issues) {
    }

    record CartView(UUID id, List<LineView> lines, int itemCount, Money subtotal, boolean checkoutReady,
            String currency) {

        static CartView empty() {
            return new CartView(null, List.of(), 0, Money.usd(BigDecimal.ZERO.setScale(2)), false, Money.USD);
        }
    }

    record AddInput(UUID skuId, Integer quantity) {
    }

    record QuantityInput(Integer quantity) {
    }

    // ---- Carts -------------------------------------------------------------------------------------------------

    @Override
    @Transactional
    public CartOwner resolve(HttpServletRequest request, HttpServletResponse response) {
        Optional<CustomerPrincipal> customer = CurrentPrincipal.authentication()
            .map(a -> a.getPrincipal()).filter(CustomerPrincipal.class::isInstance).map(CustomerPrincipal.class::cast);
        byte[] guest = guestHash(request);
        if (customer.isEmpty()) {
            return guest == null ? CartOwner.none() : CartOwner.guest(guest);
        }
        UUID customerId = customer.get().id();
        if (guest != null) {
            mergeGuestCart(guest, customerId);
            clearCookie(response);
        }
        return CartOwner.customer(customerId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CheckoutCart> read(CartOwner owner) {
        return find(owner, false).map(this::checkoutCart);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<CheckoutCart> lockForCheckout(CartOwner owner) {
        return find(owner, true).map(this::checkoutCart);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void removeOrderedLines(UUID cartId, Collection<UUID> skuIds) {
        jdbc.sql("delete from cart_item where cart_id = :cart and sku_id = any(:skus)").param("cart", cartId)
            .param("skus", skuIds.toArray(UUID[]::new)).update();
        touch(cartId);
    }

    // ---- operations (EP-CRT-01 to EP-CRT-04, clear) ------------------------------------------------------------

    @Transactional(readOnly = true)
    public CartView view(CartOwner owner) {
        return find(owner, false).map(this::view).orElseGet(CartView::empty);
    }

    @Transactional
    public CartView add(CartOwner owner, HttpServletResponse response, AddInput input) {
        if (input == null || input.skuId() == null) {
            throw FieldErrors.invalid("skuId", "REQUIRED", "Choose a product variant.");
        }
        int quantity = quantity(input.quantity(), 1);
        SkuSummary sku = catalog.sku(input.skuId()).filter(SkuSummary::offered)
            .orElseThrow(CartService::notPurchasable);
        Cart cart = find(owner, true).orElseGet(() -> create(owner, response));
        Integer existing = jdbc.sql("select quantity from cart_item where cart_id = :cart and sku_id = :sku")
            .param("cart", cart.id()).param("sku", sku.id()).query(Integer.class).optional().orElse(null);
        if (existing == null) {
            long lines = jdbc.sql("select count(*) from cart_item where cart_id = :cart").param("cart", cart.id())
                .query(Long.class).single();
            if (lines >= MAX_LINES) {
                throw FieldErrors.invalid("skuId", "TOO_MANY", "A cart holds at most " + MAX_LINES + " lines.");
            }
        }
        // Adding the same SKU increases its line (RULE-CART-004); long arithmetic cannot overflow here.
        long total = (existing == null ? 0L : existing) + quantity;
        if (total > MAX_QUANTITY) {
            throw FieldErrors.invalid("quantity", "OUT_OF_RANGE", "At most " + MAX_QUANTITY + " of one item.");
        }
        requireAvailable(sku.id(), (int) total);
        Timestamp now = Timestamp.from(clock.instant());
        jdbc.sql("""
                insert into cart_item (cart_id, sku_id, quantity, price_seen_amount, added_at, updated_at)
                values (:cart, :sku, :quantity, :price, :now, :now)
                on conflict (cart_id, sku_id) do update set quantity = excluded.quantity,
                    price_seen_amount = excluded.price_seen_amount, updated_at = excluded.updated_at""")
            .param("cart", cart.id()).param("sku", sku.id()).param("quantity", (int) total)
            .param("price", sku.priceAmount()).param("now", now).update();
        touch(cart.id());
        return view(cart);
    }

    @Transactional
    public CartView changeQuantity(CartOwner owner, UUID itemId, QuantityInput input) {
        Cart cart = find(owner, true).orElseThrow(CartService::lineNotFound);
        UUID skuId = itemSku(cart.id(), itemId);
        int quantity = quantity(input == null ? null : input.quantity(), 0);
        if (quantity == 0) {
            // Zero removes the line (RULE-CART-005).
            jdbc.sql("delete from cart_item where id = :id and cart_id = :cart").param("id", itemId)
                .param("cart", cart.id()).update();
        } else {
            SkuSummary sku = catalog.sku(skuId).filter(SkuSummary::offered).orElseThrow(CartService::notPurchasable);
            requireAvailable(skuId, quantity);
            jdbc.sql("""
                    update cart_item set quantity = :quantity, price_seen_amount = :price, updated_at = :now
                    where id = :id and cart_id = :cart""")
                .param("quantity", quantity).param("price", sku.priceAmount())
                .param("now", Timestamp.from(clock.instant())).param("id", itemId).param("cart", cart.id()).update();
        }
        touch(cart.id());
        return view(cart);
    }

    @Transactional
    public CartView remove(CartOwner owner, UUID itemId) {
        Cart cart = find(owner, true).orElseThrow(CartService::lineNotFound);
        int deleted = jdbc.sql("delete from cart_item where id = :id and cart_id = :cart").param("id", itemId)
            .param("cart", cart.id()).update();
        if (deleted == 0) {
            throw lineNotFound();
        }
        touch(cart.id());
        return view(cart);
    }

    @Transactional
    public void clear(CartOwner owner) {
        find(owner, true).ifPresent(cart -> {
            jdbc.sql("delete from cart_item where cart_id = :cart").param("cart", cart.id()).update();
            touch(cart.id());
        });
    }

    /** Removes carts unchanged for 30 days (UBD-58). A plain delete: safe when several instances run it. */
    @Scheduled(cron = "${app.cart.purge-cron:0 15 3 * * *}", zone = "Asia/Phnom_Penh")
    @Transactional
    public int purgeExpired() {
        return jdbc.sql("delete from cart where last_activity_at < :limit")
            .param("limit", Timestamp.from(clock.instant().minus(RETENTION))).update();
    }

    // ---- internals ---------------------------------------------------------------------------------------------

    record Cart(UUID id, String locale) {
    }

    private Optional<Cart> find(CartOwner owner, boolean lock) {
        if (owner == null || !owner.known()) {
            return Optional.empty();
        }
        String suffix = lock ? " for update" : "";
        var query = owner.isCustomer()
                ? jdbc.sql("select id, locale from cart where customer_id = :owner" + suffix)
                    .param("owner", owner.customerId())
                : jdbc.sql("select id, locale from cart where guest_token_hmac = :owner" + suffix)
                    .param("owner", owner.guestTokenHmac());
        return query.query((rs, n) -> new Cart(rs.getObject("id", UUID.class), rs.getString("locale"))).optional();
    }

    private Cart create(CartOwner owner, HttpServletResponse response) {
        if (owner.isCustomer()) {
            jdbc.sql("insert into cart (customer_id) values (:c) on conflict (customer_id) do nothing")
                .param("c", owner.customerId()).update();
            return find(owner, true).orElseThrow();
        }
        // A new guest cart always gets a new random token, whatever cookie the browser sent.
        String token = SecureTokens.urlToken();
        byte[] hmac = keyedHash.of(HASH_PURPOSE, token);
        UUID id = jdbc.sql("insert into cart (guest_token_hmac) values (:h) returning id").param("h", hmac)
            .query(UUID.class).single();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie(token, RETENTION).toString());
        return new Cart(id, "km");
    }

    private void mergeGuestCart(byte[] guest, UUID customerId) {
        Optional<UUID> guestCart = jdbc.sql("select id from cart where guest_token_hmac = :h for update")
            .param("h", guest).query(UUID.class).optional();
        if (guestCart.isEmpty()) {
            return;
        }
        Optional<UUID> own = jdbc.sql("select id from cart where customer_id = :c for update").param("c", customerId)
            .query(UUID.class).optional();
        Timestamp now = Timestamp.from(clock.instant());
        if (own.isEmpty()) {
            jdbc.sql("""
                    update cart set customer_id = :c, guest_token_hmac = null, last_activity_at = :now
                    where id = :id""").param("c", customerId).param("now", now).param("id", guestCart.get()).update();
            return;
        }
        // Same SKU: quantities added, within the technical limit; lines beyond the line limit are not copied.
        jdbc.sql("""
                insert into cart_item (cart_id, sku_id, quantity, price_seen_amount, added_at, updated_at)
                select :own, g.sku_id, least(g.quantity, :max), g.price_seen_amount, g.added_at, :now
                from cart_item g where g.cart_id = :guest
                on conflict (cart_id, sku_id) do update
                    set quantity = least(cart_item.quantity + excluded.quantity, :max), updated_at = :now""")
            .param("own", own.get()).param("guest", guestCart.get()).param("max", MAX_QUANTITY).param("now", now)
            .update();
        jdbc.sql("delete from cart where id = :id").param("id", guestCart.get()).update();
        jdbc.sql("""
                delete from cart_item where cart_id = :own and id not in (
                    select id from cart_item where cart_id = :own order by added_at, id limit :limit)""")
            .param("own", own.get()).param("limit", MAX_LINES).update();
        touch(own.get());
    }

    private CheckoutCart checkoutCart(Cart cart) {
        List<Line> lines = jdbc.sql("""
                select id, sku_id, quantity from cart_item where cart_id = :cart order by added_at, id""")
            .param("cart", cart.id())
            .query((rs, n) -> new Line(rs.getObject("id", UUID.class), rs.getObject("sku_id", UUID.class),
                    rs.getInt("quantity")))
            .list();
        return new CheckoutCart(cart.id(), cart.locale(), lines);
    }

    private CartView view(Cart cart) {
        record Item(UUID id, UUID skuId, int quantity, BigDecimal priceSeen) {
        }
        List<Item> items = jdbc.sql("""
                select id, sku_id, quantity, price_seen_amount from cart_item where cart_id = :cart
                order by added_at, id""").param("cart", cart.id())
            .query((rs, n) -> new Item(rs.getObject("id", UUID.class), rs.getObject("sku_id", UUID.class),
                    rs.getInt("quantity"), rs.getBigDecimal("price_seen_amount")))
            .list();
        List<UUID> skuIds = items.stream().map(Item::skuId).toList();
        Map<UUID, SkuSummary> skus = catalog.skus(skuIds);
        Map<UUID, SkuDisplay> display = catalog.display(skuIds);
        Map<UUID, Integer> available = stock.available(skuIds);
        List<LineView> lines = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO.setScale(2);
        boolean ready = false;
        boolean blocked = false;
        int count = 0;
        for (Item item : items) {
            SkuSummary sku = skus.get(item.skuId());
            SkuDisplay shown = display.get(item.skuId());
            List<String> issues = new ArrayList<>();
            boolean purchasable = sku != null && sku.offered();
            int free = available.getOrDefault(item.skuId(), 0);
            String availability;
            Integer availableQuantity = null;
            if (!purchasable) {
                issues.add("NOT_PURCHASABLE");
                availability = "UNAVAILABLE";
            } else if (free <= 0) {
                issues.add("OUT_OF_STOCK");
                availability = "UNAVAILABLE";
            } else if (free < item.quantity()) {
                issues.add("QUANTITY_EXCEEDS_AVAILABLE");
                availability = "LIMITED";
                availableQuantity = free;
            } else {
                availability = "AVAILABLE";
            }
            BigDecimal price = purchasable ? sku.priceAmount() : null;
            Money previous = null;
            if (price != null && item.priceSeen() != null && item.priceSeen().compareTo(price) != 0) {
                issues.add("PRICE_CHANGED");
                previous = Money.usd(item.priceSeen());
            }
            BigDecimal lineTotal = price == null ? null : price.multiply(BigDecimal.valueOf(item.quantity()));
            if (purchasable) {
                subtotal = subtotal.add(lineTotal);
                count += item.quantity();
                ready = true;
                blocked |= !"AVAILABLE".equals(availability);
            }
            Map<String, String> name = new LinkedHashMap<>();
            if (sku != null) {
                name.put("km", sku.nameKm());
                name.put("en", sku.nameEn());
            }
            lines.add(new LineView(item.id(), item.skuId(), shown == null ? null : shown.productSlug(), name,
                    shown == null ? List.of() : shown.options(), shown == null ? null : shown.imageId(),
                    item.quantity(), price == null ? null : Money.usd(price), previous,
                    lineTotal == null ? null : Money.usd(lineTotal), availability, availableQuantity, purchasable,
                    List.copyOf(issues)));
        }
        return new CartView(cart.id(), List.copyOf(lines), count, Money.usd(subtotal), ready && !blocked, Money.USD);
    }

    private void requireAvailable(UUID skuId, int quantity) {
        int free = stock.available(List.of(skuId)).getOrDefault(skuId, 0);
        if (free < quantity) {
            // The exact quantity is disclosed only when the customer asks for more than is available (API 5.2).
            throw new ProblemException(HttpStatus.CONFLICT, CartCodes.QUANTITY_UNAVAILABLE,
                    free <= 0 ? "This item is out of stock." : "Only part of this quantity is available.",
                    Map.of("availableQuantity", Math.max(0, free)));
        }
    }

    private UUID itemSku(UUID cartId, UUID itemId) {
        return jdbc.sql("select sku_id from cart_item where id = :id and cart_id = :cart").param("id", itemId)
            .param("cart", cartId).query(UUID.class).optional().orElseThrow(CartService::lineNotFound);
    }

    private void touch(UUID cartId) {
        jdbc.sql("update cart set last_activity_at = :now where id = :id")
            .param("now", Timestamp.from(clock.instant())).param("id", cartId).update();
    }

    static int quantity(Integer value, int min) {
        if (value == null) {
            throw FieldErrors.invalid("quantity", "REQUIRED", "A quantity is required.");
        }
        if (value < min || value > MAX_QUANTITY) {
            throw FieldErrors.invalid("quantity", "OUT_OF_RANGE",
                    "The quantity must be " + min + " to " + MAX_QUANTITY + ".");
        }
        return value;
    }

    private byte[] guestHash(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        String name = cookieName();
        for (Cookie c : cookies) {
            if (name.equals(c.getName()) && c.getValue() != null && c.getValue().matches("[A-Za-z0-9_-]{43}")) {
                return keyedHash.of(HASH_PURPOSE, c.getValue());
            }
        }
        return null;
    }

    private String cookieName() {
        return secureCookie ? COOKIE_SECURE : COOKIE_LOCAL;
    }

    private ResponseCookie cookie(String value, Duration maxAge) {
        return ResponseCookie.from(cookieName(), value).httpOnly(true).secure(secureCookie).path("/")
            .sameSite("Lax").maxAge(maxAge).build();
    }

    private void clearCookie(HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO).toString());
    }

    /** The guest cookie's lifetime follows the cart's retention: refreshed on each change. */
    public void refreshCookie(HttpServletRequest request, HttpServletResponse response) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return;
        }
        for (Cookie c : cookies) {
            if (cookieName().equals(c.getName()) && c.getValue() != null && c.getValue().matches("[A-Za-z0-9_-]{43}")) {
                response.addHeader(HttpHeaders.SET_COOKIE, cookie(c.getValue(), RETENTION).toString());
            }
        }
    }

    private static ProblemException notPurchasable() {
        return new ProblemException(HttpStatus.NOT_FOUND, CartCodes.SKU_NOT_PURCHASABLE,
                "This item cannot be bought now.");
    }

    private static ProblemException lineNotFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, ProblemCodes.NOT_FOUND, "The cart line does not exist.");
    }
}
