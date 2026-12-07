#!/bin/sh
# Creates the application database and its two roles on the first start of an empty PostgreSQL
# data directory (official image: /docker-entrypoint-initdb.d). Used by docker-compose.yml for
# local development and by the backend's Testcontainers tests, so both see the same privileges.
#
#   commerce_owner  owns the database and the schema; used only by Flyway (migration role)
#   commerce_app    runtime role: data access granted by Flyway's afterMigrate callback; no DDL
#
# Passwords come from the environment and are never printed.
set -eu

: "${COMMERCE_DB:=commerce}"
: "${COMMERCE_OWNER_PASSWORD:?COMMERCE_OWNER_PASSWORD must be set}"
: "${COMMERCE_APP_PASSWORD:?COMMERCE_APP_PASSWORD must be set}"

psql -v ON_ERROR_STOP=1 --no-psqlrc --quiet \
  --username "$POSTGRES_USER" --dbname "${POSTGRES_DB:-postgres}" \
  -v db="$COMMERCE_DB" \
  -v owner_password="$COMMERCE_OWNER_PASSWORD" \
  -v app_password="$COMMERCE_APP_PASSWORD" <<'SQL'
CREATE ROLE commerce_owner LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION NOBYPASSRLS
  PASSWORD :'owner_password';
CREATE ROLE commerce_app LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION NOBYPASSRLS
  PASSWORD :'app_password';

CREATE DATABASE :"db" OWNER commerce_owner ENCODING 'UTF8' TEMPLATE template0;
REVOKE ALL ON DATABASE :"db" FROM PUBLIC;
GRANT CONNECT, TEMPORARY ON DATABASE :"db" TO commerce_app;
ALTER DATABASE :"db" SET timezone TO 'UTC';
ALTER ROLE commerce_owner IN DATABASE :"db" SET search_path TO commerce;
ALTER ROLE commerce_app IN DATABASE :"db" SET search_path TO commerce;

\connect :"db"
-- Nobody but the owner may create objects in the public schema (already the default since PostgreSQL 15).
REVOKE CREATE ON SCHEMA public FROM PUBLIC;
SQL

echo "commerce database and roles created"
