package app.commerce.identity.internal;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import app.commerce.identity.CustomerDirectory;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.text.CambodianAddress;
import app.commerce.shared.web.FieldErrors;
import app.commerce.shared.web.Versions;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Saved delivery addresses of the signed-in customer (EP-ACC-04 to EP-ACC-07, FR-ACC-006). Every query is limited to
 * the caller's own rows, so another customer's address answers 404 (no enumeration). Orders keep their own copy.
 */
@Service
class CustomerAddressService implements CustomerDirectory {

    /** Technical limit per customer (abuse and page size), not a business rule. */
    static final int MAX_ADDRESSES = 20;

    private final JdbcClient jdbc;
    private final Clock clock;

    CustomerAddressService(JdbcClient jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    record AddressInput(String label, String recipientName, String recipientPhone, String addressLine, String commune,
            String district, String province, String landmark, Boolean isDefault) {
    }

    record AddressView(UUID id, String label, String recipientName, String recipientPhone, String addressLine,
            String commune, String district, String province, String landmark, boolean isDefault, Instant updatedAt,
            long version) {
    }

    @Transactional(readOnly = true)
    public List<AddressView> list() {
        return jdbc.sql("select * from customer_address where customer_id = :c order by is_default desc, created_at, id")
            .param("c", CurrentPrincipal.customer().id()).query(CustomerAddressService::row).list();
    }

    @Transactional
    public AddressView create(AddressInput input) {
        UUID customer = CurrentPrincipal.customer().id();
        // Serializes this customer's address changes (count limit and single default).
        jdbc.sql("select id from customer_account where id = :c for update").param("c", customer).query(UUID.class)
            .single();
        long count = jdbc.sql("select count(*) from customer_address where customer_id = :c").param("c", customer)
            .query(Long.class).single();
        if (count >= MAX_ADDRESSES) {
            throw FieldErrors.invalid("addresses", "TOO_MANY", "At most " + MAX_ADDRESSES + " saved addresses.");
        }
        CambodianAddress a = validated(input);
        String label = CambodianAddress.optional("label", input.label(), 50);
        boolean makeDefault = Boolean.TRUE.equals(input.isDefault()) || count == 0;
        if (makeDefault) {
            clearDefault(customer);
        }
        UUID id = jdbc.sql("""
                insert into customer_address (customer_id, label, recipient_name, recipient_phone, address_line, commune,
                    district, province, landmark, is_default)
                values (:c, :label, :name, :phone, :line, :commune, :district, :province, :landmark, :def)
                returning id""")
            .param("c", customer).param("label", label).param("name", a.recipientName())
            .param("phone", a.recipientPhone()).param("line", a.addressLine()).param("commune", a.commune())
            .param("district", a.district()).param("province", a.province()).param("landmark", a.landmark())
            .param("def", makeDefault).query(UUID.class).single();
        return load(customer, id).orElseThrow();
    }

    @Transactional
    public AddressView update(UUID id, String ifMatch, AddressInput input) {
        long expected = Versions.required(ifMatch);
        UUID customer = CurrentPrincipal.customer().id();
        jdbc.sql("select id from customer_account where id = :c for update").param("c", customer).query(UUID.class)
            .single();
        AddressView before = load(customer, id).orElseThrow(CustomerAddressService::notFound);
        Versions.check(expected, before.version());
        CambodianAddress a = validated(input);
        String label = CambodianAddress.optional("label", input.label(), 50);
        boolean makeDefault = input.isDefault() == null ? before.isDefault() : input.isDefault();
        if (makeDefault && !before.isDefault()) {
            clearDefault(customer);
        }
        jdbc.sql("""
                update customer_address set label = :label, recipient_name = :name, recipient_phone = :phone,
                    address_line = :line, commune = :commune, district = :district, province = :province,
                    landmark = :landmark, is_default = :def, updated_at = :now, version = version + 1
                where id = :id and customer_id = :c""")
            .param("label", label).param("name", a.recipientName()).param("phone", a.recipientPhone())
            .param("line", a.addressLine()).param("commune", a.commune()).param("district", a.district())
            .param("province", a.province()).param("landmark", a.landmark()).param("def", makeDefault)
            .param("now", Timestamp.from(clock.instant())).param("id", id).param("c", customer).update();
        return load(customer, id).orElseThrow();
    }

    @Transactional
    public void delete(UUID id) {
        UUID customer = CurrentPrincipal.customer().id();
        int deleted = jdbc.sql("delete from customer_address where id = :id and customer_id = :c").param("id", id)
            .param("c", customer).update();
        if (deleted == 0) {
            throw notFound();
        }
    }

    // ---- CustomerDirectory ------------------------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public Optional<CambodianAddress> savedAddress(UUID customerId, UUID addressId) {
        return load(customerId, addressId).map(v -> new CambodianAddress(v.recipientName(), v.recipientPhone(),
                v.addressLine(), v.commune(), v.district(), v.province(), v.landmark()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Contact> contact(UUID customerId) {
        return jdbc.sql("select email, preferred_locale from customer_account where id = :c and status = 'ACTIVE'")
            .param("c", customerId)
            .query((rs, n) -> new Contact(rs.getString("email"), rs.getString("preferred_locale"))).optional();
    }

    private static CambodianAddress validated(AddressInput input) {
        if (input == null) {
            throw FieldErrors.invalid("address", "REQUIRED", "An address is required.");
        }
        CambodianAddress a = CambodianAddress.validated("address", new CambodianAddress(input.recipientName(),
                input.recipientPhone(), input.addressLine(), input.commune(), input.district(), input.province(),
                input.landmark()));
        return a;
    }

    private void clearDefault(UUID customer) {
        jdbc.sql("update customer_address set is_default = false, version = version + 1 where customer_id = :c"
                + " and is_default").param("c", customer).update();
    }

    private Optional<AddressView> load(UUID customer, UUID id) {
        return jdbc.sql("select * from customer_address where id = :id and customer_id = :c").param("id", id)
            .param("c", customer).query(CustomerAddressService::row).optional();
    }

    private static AddressView row(ResultSet rs, int n) throws SQLException {
        return new AddressView(rs.getObject("id", UUID.class), rs.getString("label"), rs.getString("recipient_name"),
                rs.getString("recipient_phone"), rs.getString("address_line"), rs.getString("commune"),
                rs.getString("district"), rs.getString("province"), rs.getString("landmark"),
                rs.getBoolean("is_default"), rs.getTimestamp("updated_at").toInstant(), rs.getLong("version"));
    }

    private static ProblemException notFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, ProblemCodes.NOT_FOUND, "The address does not exist.");
    }
}
