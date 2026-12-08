-- AWS-01 — One-time provisioning of the commerce database on Amazon RDS for PostgreSQL 18.
-- Run ONCE by the RDS master user (member of rds_superuser), from a host that can reach the instance (the EC2
-- instance), with psql variables instead of literal passwords so that nothing lands in shell history:
--
--   read -rs OWNER_PW; read -rs APP_PW
--   psql "host=<rds-endpoint> port=5432 dbname=postgres user=<master-user> sslmode=verify-full \
--         sslrootcert=/opt/commerce/rds-ca/global-bundle.pem" \
--        -v owner_password="$OWNER_PW" -v app_password="$APP_PW" -v master_user=<master-user> \
--        -f 01-create-roles-and-database.sql
--   unset OWNER_PW APP_PW
--
-- Mirrors infrastructure/local/postgres/initdb/10-commerce-roles.sh (local development), with two RDS differences:
--   * the master user is not a true superuser: to create a database owned by commerce_owner it must be able to
--     SET ROLE commerce_owner (PostgreSQL 16+), granted below. The master keeps that membership (it already holds
--     ADMIN on roles it created, which it needs later to rotate their passwords); it is the administrative account
--     and is never used by the application;
--   * extensions citext and pg_trgm are created by the first Flyway migration as commerce_owner; both are
--     "trusted" extensions available on RDS, so no master privilege is needed for them.
-- The schema "commerce", tables, and the runtime grants are created by Flyway (the migration task), not here.

\set ON_ERROR_STOP on

CREATE ROLE commerce_owner LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION NOBYPASSRLS
  PASSWORD :'owner_password';
CREATE ROLE commerce_app LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION NOBYPASSRLS
  PASSWORD :'app_password';

GRANT commerce_owner TO :"master_user" WITH SET TRUE;
CREATE DATABASE commerce OWNER commerce_owner ENCODING 'UTF8' TEMPLATE template0;

REVOKE ALL ON DATABASE commerce FROM PUBLIC;
GRANT CONNECT, TEMPORARY ON DATABASE commerce TO commerce_app;
ALTER DATABASE commerce SET timezone TO 'UTC';
ALTER ROLE commerce_owner IN DATABASE commerce SET search_path TO commerce;
ALTER ROLE commerce_app IN DATABASE commerce SET search_path TO commerce;

\connect commerce
REVOKE CREATE ON SCHEMA public FROM PUBLIC;
