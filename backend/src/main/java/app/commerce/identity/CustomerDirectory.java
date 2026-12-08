package app.commerce.identity;

import java.util.Optional;
import java.util.UUID;

import app.commerce.shared.text.CambodianAddress;

/**
 * What other modules may read about a registered customer: a saved address chosen at checkout (FR-CHK-006) and the
 * contact used for order messages (FR-NOT-001). Nothing else of the account leaves the identity module.
 */
public interface CustomerDirectory {

    /** The customer's own saved address; empty when it does not exist or belongs to someone else. */
    Optional<CambodianAddress> savedAddress(UUID customerId, UUID addressId);

    /** Email address and preferred language of an active customer, for messages. */
    Optional<Contact> contact(UUID customerId);

    record Contact(String email, String locale) {
    }
}
