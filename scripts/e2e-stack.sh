#!/usr/bin/env bash
# Full-stack end-to-end tests (Task 14 brief Section 28): real PostgreSQL, the real backend, Mailpit as the local
# notification channel, production builds of both Next.js applications, and Playwright.
#
#   scripts/e2e-stack.sh            (also: scripts/dev.sh e2e)
#   E2E_HOLD=1 scripts/e2e-stack.sh (prepare and serve the stack without running the tests, for debugging)
#
# Isolation and determinism:
# - A dedicated database, commerce_e2e, is created fresh in the local PostgreSQL container for every run. Only this
#   database is dropped and recreated; the development database and the Docker volumes are never touched.
# - Dedicated ports (backend 18080, storefront 13000, dashboard 13001) so running development servers are neither
#   reused nor stopped; the run refuses to start if one of these ports is taken.
# - The Business Owner and the first Administrator are created with the real bootstrap command, with random passwords
#   generated for this run. They are passed to Playwright through the environment only and never printed.
# Nothing is skipped when a service is missing: the run fails instead (Task 14 finding F-03).
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

info() { printf '\033[1;34m==>\033[0m %s\n' "$*"; }
fail() { printf '\033[1;31mError:\033[0m %s\n' "$*" >&2; exit 1; }

[[ -f .env ]] || fail ".env not found. Run: scripts/dev.sh setup"
set -a
# shellcheck disable=SC1091
. ./.env
set +a
[[ -n "${APP_DATA_KEY:-}" && -n "${APP_LOOKUP_KEY:-}" ]] || fail ".env lacks APP_DATA_KEY/APP_LOOKUP_KEY. Run: scripts/dev.sh setup (adds missing keys)"

E2E_DB=commerce_e2e
BACKEND_PORT="${E2E_BACKEND_PORT:-18080}"
STORE_PORT="${E2E_STOREFRONT_PORT:-13000}"
ADMIN_PORT_E2E="${E2E_ADMIN_PORT:-13001}"
MAILPIT_UI="${MAILPIT_UI_PORT:-8025}"
# Service logs; not under test-results, which Playwright empties when it starts.
RESULTS="$ROOT/frontend/e2e/stack-logs"
mkdir -p "$RESULTS"

for port in "$BACKEND_PORT" "$STORE_PORT" "$ADMIN_PORT_E2E"; do
  if lsof -nP -iTCP:"$port" -sTCP:LISTEN >/dev/null 2>&1; then
    fail "port $port is in use. Stop the process using it (this script stops nothing it did not start), or set E2E_BACKEND_PORT / E2E_STOREFRONT_PORT / E2E_ADMIN_PORT."
  fi
done

info "Starting PostgreSQL and Mailpit"
docker compose --profile mail up -d --wait postgres mailpit

info "Creating a fresh $E2E_DB database"
docker compose exec -T postgres psql -v ON_ERROR_STOP=1 --no-psqlrc --quiet -U postgres -d postgres -v db="$E2E_DB" <<'SQL'
SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname = :'db' AND pid <> pg_backend_pid();
DROP DATABASE IF EXISTS :"db";
CREATE DATABASE :"db" OWNER commerce_owner ENCODING 'UTF8' TEMPLATE template0;
REVOKE ALL ON DATABASE :"db" FROM PUBLIC;
GRANT CONNECT, TEMPORARY ON DATABASE :"db" TO commerce_app;
ALTER DATABASE :"db" SET timezone TO 'UTC';
ALTER ROLE commerce_owner IN DATABASE :"db" SET search_path TO commerce;
ALTER ROLE commerce_app IN DATABASE :"db" SET search_path TO commerce;
\connect :"db"
REVOKE CREATE ON SCHEMA public FROM PUBLIC;
SQL

info "Building the backend"
(cd backend && ./mvnw -B -ntp -q -DskipTests package)
JAR="$ROOT/backend/target/commerce-backend.jar"

export APP_DB_URL="jdbc:postgresql://localhost:${POSTGRES_HOST_PORT:-5432}/$E2E_DB"
export APP_ALLOWED_ORIGINS="http://localhost:$STORE_PORT,http://localhost:$ADMIN_PORT_E2E"
export APP_STORE_BASE_URL="http://localhost:$STORE_PORT"
export APP_ADMIN_BASE_URL="http://localhost:$ADMIN_PORT_E2E/admin"
export APP_COOKIE_SECURE=false

BACKEND_PID=""
HOLD_PIDS=()
stop_tree() {
  local pid="$1" child
  for child in $(pgrep -P "$pid" 2>/dev/null); do stop_tree "$child"; done
  kill "$pid" 2>/dev/null || true
}
cleanup() {
  local pid
  for pid in ${HOLD_PIDS[@]+"${HOLD_PIDS[@]}"}; do stop_tree "$pid"; done
  if [[ -n "$BACKEND_PID" ]] && kill -0 "$BACKEND_PID" 2>/dev/null; then
    info "Stopping the end-to-end backend"
    kill "$BACKEND_PID" 2>/dev/null || true
    wait "$BACKEND_PID" 2>/dev/null || true
  fi
}
trap cleanup EXIT INT TERM

info "Starting the backend on port $BACKEND_PORT (profiles local, dev-notifications)"
SERVER_PORT="$BACKEND_PORT" SPRING_PROFILES_ACTIVE=local,dev-notifications \
  java -jar "$JAR" --app.security.staff-second-factor=SENSITIVE_PERMISSIONS --app.notifications.poll-interval=1s \
  >"$RESULTS/backend.log" 2>&1 &
BACKEND_PID=$!
for _ in $(seq 1 90); do
  if curl -fsS "http://localhost:$BACKEND_PORT/actuator/health/readiness" >/dev/null 2>&1; then
    break
  fi
  kill -0 "$BACKEND_PID" 2>/dev/null || fail "the backend stopped during start-up (see $RESULTS/backend.log)"
  sleep 1
done
curl -fsS "http://localhost:$BACKEND_PORT/actuator/health/readiness" >/dev/null || fail "the backend did not become ready"

password() { printf 'e2e %s %s' "$(openssl rand -hex 12)" "$(openssl rand -hex 12)"; }
E2E_OWNER_EMAIL="owner@e2e.example.test"
E2E_OWNER_PASSWORD="$(password)"
E2E_ADMIN_EMAIL="administrator@e2e.example.test"
E2E_ADMIN_PASSWORD="$(password)"

bootstrap() {
  # The password goes to standard input, never into the command line or the log.
  printf '%s\n' "$4" | SPRING_PROFILES_ACTIVE=local,bootstrap java -jar "$JAR" \
    --step="$1" --email="$2" --name="$3" >>"$RESULTS/bootstrap.log" 2>&1 \
    || fail "bootstrap step $1 failed (see $RESULTS/bootstrap.log)"
}
info "Creating the Business Owner and the first Administrator with the bootstrap command"
: >"$RESULTS/bootstrap.log"
bootstrap owner "$E2E_OWNER_EMAIL" "Sophea Owner" "$E2E_OWNER_PASSWORD"
bootstrap administrator "$E2E_ADMIN_EMAIL" "Dara Administrator" "$E2E_ADMIN_PASSWORD"

info "Building both applications against the end-to-end backend"
export BACKEND_INTERNAL_URL="http://localhost:$BACKEND_PORT"
(cd frontend && pnpm build)

if [[ "${E2E_HOLD:-}" == "1" ]]; then
  # Debugging aid: serve the prepared stack without running the tests, until interrupted.
  info "Holding the stack (E2E_HOLD=1): backend http://localhost:$BACKEND_PORT; press Ctrl-C to stop"
  (cd frontend && STOREFRONT_PORT="$STORE_PORT" exec pnpm --filter @commerce/storefront start) &
  HOLD_PIDS+=($!)
  (cd frontend && ADMIN_PORT="$ADMIN_PORT_E2E" exec pnpm --filter @commerce/admin start) &
  HOLD_PIDS+=($!)
  wait "${HOLD_PIDS[@]}"
fi

info "Running Playwright"
export E2E_OWNER_EMAIL E2E_OWNER_PASSWORD E2E_ADMIN_EMAIL E2E_ADMIN_PASSWORD
export E2E_DB STOREFRONT_PORT="$STORE_PORT" ADMIN_PORT="$ADMIN_PORT_E2E"
export STOREFRONT_URL="http://localhost:$STORE_PORT" ADMIN_URL="http://localhost:$ADMIN_PORT_E2E"
export MAILPIT_URL="http://localhost:$MAILPIT_UI" E2E_FULL_STACK=1
(cd frontend && pnpm e2e "$@")
info "End-to-end tests passed"
