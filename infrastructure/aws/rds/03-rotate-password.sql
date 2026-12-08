-- AWS-01 — Rotate a database role password (run as the master user). Use one role per run.
--   read -rs NEW_PW && psql "<master connection>" -v role=commerce_app -v new_password="$NEW_PW" \
--        -f 03-rotate-password.sql && unset NEW_PW
-- For commerce_app: update APP_DB_PASSWORD in /opt/commerce/backend.env, then
--   docker compose -f docker-compose.aws.yml up -d --force-recreate backend
-- Existing pooled connections keep working until the restart (PostgreSQL checks passwords only at login).
-- For commerce_owner: only the next migration run needs the new password.
\set ON_ERROR_STOP on
ALTER ROLE :"role" PASSWORD :'new_password';
