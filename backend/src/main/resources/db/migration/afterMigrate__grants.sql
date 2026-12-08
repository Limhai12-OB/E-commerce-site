-- Re-applied after every migration run (docs/05-database/MIGRATION_STRATEGY.md Section 2.2).
-- The runtime role commerce_app gets data access only: no DDL, no ownership, no TRUNCATE.
GRANT USAGE ON SCHEMA commerce TO commerce_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA commerce TO commerce_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA commerce TO commerce_app;

-- The application may read the migration history (for start-up validation) but never change it.
REVOKE INSERT, UPDATE, DELETE, TRUNCATE ON commerce.flyway_schema_history FROM commerce_app;

-- The statements below name tables by version; each applies only once its table exists, so that a migration run
-- with an earlier target (an upgrade test, or a partial roll-forward) does not fail here.
DO $$
DECLARE
    v record;
BEGIN
    -- Append-only audit record (DATABASE_DESIGN.md Section 13, NFR-OBS-010): SELECT and INSERT only.
    -- The table's trigger refuses UPDATE, DELETE, and TRUNCATE as well.
    IF to_regclass('commerce.audit_record') IS NOT NULL THEN
        REVOKE UPDATE, DELETE, TRUNCATE ON commerce.audit_record FROM commerce_app;
    END IF;
    -- The stock ledger and the price history are append-only (DATABASE_DESIGN.md Sections 9.2 and 13, FR-CAT-011).
    IF to_regclass('commerce.inventory_movement') IS NOT NULL THEN
        REVOKE UPDATE, DELETE, TRUNCATE ON commerce.inventory_movement FROM commerce_app;
    END IF;
    IF to_regclass('commerce.sku_price_change') IS NOT NULL THEN
        REVOKE UPDATE, DELETE, TRUNCATE ON commerce.sku_price_change FROM commerce_app;
    END IF;
    -- Order snapshots never change (FR-ORD-002, NFR-INT-011) and the order history is append-only (FR-ORD-007).
    IF to_regclass('commerce.order_line') IS NOT NULL THEN
        REVOKE UPDATE, DELETE, TRUNCATE ON commerce.order_line FROM commerce_app;
        REVOKE UPDATE, DELETE, TRUNCATE ON commerce.order_address FROM commerce_app;
        REVOKE UPDATE, DELETE, TRUNCATE ON commerce.order_lifecycle_event FROM commerce_app;
        -- Orders are kept in every state (FR-ORD-010): never deleted.
        REVOKE DELETE, TRUNCATE ON commerce.customer_order FROM commerce_app;
        REVOKE DELETE, TRUNCATE ON commerce.order_payment FROM commerce_app;
    END IF;
    -- Reservations end by a state change and are kept (SM-04).
    IF to_regclass('commerce.inventory_reservation') IS NOT NULL THEN
        REVOKE DELETE, TRUNCATE ON commerce.inventory_reservation FROM commerce_app;
    END IF;
    -- Task 17A: the pickup location snapshot never changes; payments and exceptions are kept.
    IF to_regclass('commerce.order_pickup_location') IS NOT NULL THEN
        REVOKE UPDATE, DELETE, TRUNCATE ON commerce.order_pickup_location FROM commerce_app;
        REVOKE DELETE, TRUNCATE ON commerce.order_exception FROM commerce_app;
    END IF;
    -- Task 17A: fulfillment records are kept in every state; follow-ups are append-only; attempts and assignments
    -- change only by recording an outcome or replacing the current assignment; parties are deactivated, not deleted.
    IF to_regclass('commerce.fulfillment') IS NOT NULL THEN
        REVOKE DELETE, TRUNCATE ON commerce.fulfillment FROM commerce_app;
        REVOKE DELETE, TRUNCATE ON commerce.fulfillment_line FROM commerce_app;
        REVOKE DELETE, TRUNCATE ON commerce.delivery_party FROM commerce_app;
        REVOKE DELETE, TRUNCATE ON commerce.delivery_assignment FROM commerce_app;
        REVOKE DELETE, TRUNCATE ON commerce.delivery_attempt FROM commerce_app;
        REVOKE DELETE, TRUNCATE ON commerce.pickup_authorization FROM commerce_app;
        REVOKE UPDATE, DELETE, TRUNCATE ON commerce.pickup_follow_up FROM commerce_app;
    END IF;
    -- Task 18A: cancellation requests, returns, and returned goods are kept in every state; return lines never
    -- change after the request (FR-RET-012). Received goods change only by their single inspection.
    IF to_regclass('commerce.cancellation_request') IS NOT NULL THEN
        REVOKE DELETE, TRUNCATE ON commerce.cancellation_request FROM commerce_app;
        REVOKE DELETE, TRUNCATE ON commerce.return_request FROM commerce_app;
        REVOKE UPDATE, DELETE, TRUNCATE ON commerce.return_line FROM commerce_app;
        REVOKE DELETE, TRUNCATE ON commerce.returned_goods_item FROM commerce_app;
    END IF;
    -- Task 18A: inquiry notes are append-only. Inquiries keep DELETE for a later retention purge (personal data,
    -- NFR-PRV); notes then go with their inquiry through the cascade, which runs with the table owner's rights
    -- (SupportIT.deletingAnInquiryRemovesItsNotesThroughTheForeignKey).
    IF to_regclass('commerce.customer_inquiry') IS NOT NULL THEN
        REVOKE TRUNCATE ON commerce.customer_inquiry FROM commerce_app;
        REVOKE UPDATE, DELETE, TRUNCATE ON commerce.inquiry_note FROM commerce_app;
    END IF;
    -- Task 19A: delivery attempts are append-only history; low-stock signals are kept (closed, never deleted).
    IF to_regclass('commerce.notification_attempt') IS NOT NULL THEN
        REVOKE UPDATE, DELETE, TRUNCATE ON commerce.notification_attempt FROM commerce_app;
    END IF;
    IF to_regclass('commerce.inventory_low_stock_signal') IS NOT NULL THEN
        REVOKE DELETE, TRUNCATE ON commerce.inventory_low_stock_signal FROM commerce_app;
    END IF;
    -- Task 19A: reporting views are read-only. Simple views are automatically updatable in PostgreSQL and the grant
    -- above covers views, so writing through them is revoked explicitly (MODULE_DESIGN.md Section 3, rule 6).
    FOR v IN SELECT viewname FROM pg_views WHERE schemaname = 'commerce' AND viewname LIKE 'report\_%' LOOP
        EXECUTE format('REVOKE INSERT, UPDATE, DELETE, TRUNCATE ON commerce.%I FROM commerce_app', v.viewname);
    END LOOP;
    -- The permission catalogue is fixed in code and changed only by migrations (FR-STA-006).
    IF to_regclass('commerce.permission') IS NOT NULL THEN
        REVOKE INSERT, UPDATE, DELETE, TRUNCATE ON commerce.permission FROM commerce_app;
    END IF;
END
$$;
