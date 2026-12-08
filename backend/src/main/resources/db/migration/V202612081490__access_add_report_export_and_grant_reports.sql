-- Task 19A. Owner decisions of 2026-12-08:
-- - REPORT_EXPORT (new, sensitive): exporting a report needs the report's own permission and this one; Business Owner.
-- - REPORT_SALES: operational, non-accounting sales figures (UBD-59 still deferred); Business Owner and Accountant.
-- Both are sensitive, so holders must enroll the second factor.
SET lock_timeout = '5s';

INSERT INTO permission (code, permission_group, description) VALUES
    ('REPORT_EXPORT', 'PG-RPT', 'Export reports as CSV (with the report''s own permission); every export is audited');

INSERT INTO role_permission (role_id, permission_code)
SELECT r.id, p.code FROM role r CROSS JOIN (VALUES ('REPORT_SALES'), ('REPORT_EXPORT')) AS p(code)
WHERE r.code = 'BUSINESS_OWNER'
ON CONFLICT DO NOTHING;

INSERT INTO role_permission (role_id, permission_code)
SELECT r.id, 'REPORT_SALES' FROM role r WHERE r.code = 'ACCOUNTANT'
ON CONFLICT DO NOTHING;
