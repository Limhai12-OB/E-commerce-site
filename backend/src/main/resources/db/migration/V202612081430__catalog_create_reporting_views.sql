-- Task 19A. Read-only reporting views published by the catalog module. Category reporting uses the current
-- classification: order lines keep the product, not its categories at the time of sale.
SET lock_timeout = '5s';

CREATE VIEW report_product AS
SELECT p.id AS product_id, p.state, p.published_at, p.created_at,
       en.name AS name_en, km.name AS name_km
FROM product p
LEFT JOIN product_translation en ON en.product_id = p.id AND en.locale = 'en'
LEFT JOIN product_translation km ON km.product_id = p.id AND km.locale = 'km';

CREATE VIEW report_sku AS
SELECT s.id AS sku_id, s.product_id, s.sku_code, s.is_active AS sku_active, s.low_stock_level, p.state AS product_state
FROM sku s
JOIN product p ON p.id = s.product_id;

CREATE VIEW report_product_category AS
SELECT pc.product_id, c.id AS category_id, c.is_active AS category_active,
       en.name AS category_name_en, km.name AS category_name_km
FROM product_category pc
JOIN category c ON c.id = pc.category_id
LEFT JOIN category_translation en ON en.category_id = c.id AND en.locale = 'en'
LEFT JOIN category_translation km ON km.category_id = c.id AND km.locale = 'km';
