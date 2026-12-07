package app.commerce.shared.security;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

/**
 * Display names of staff members, for modules below {@code access} (audit, approval, configuration) that store staff
 * identifiers but may not depend on the access module. Implemented by the access module.
 */
public interface StaffNameDirectory {

    Map<UUID, String> namesOf(Collection<UUID> staffIds);
}
