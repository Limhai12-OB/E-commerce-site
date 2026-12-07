package app.commerce.audit;

import java.util.List;

/**
 * The change history of one resource, newest first, for the module that owns the resource (for example a business
 * setting's history on its settings page, SCR-A-028). The calling module decides who may see it; general audit review
 * with its own-record exclusion is EP-AUD-01.
 */
public interface AuditHistory {

    List<AuditRecordView> of(String resourceType, String resourceId, int limit);
}
