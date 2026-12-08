#!/usr/bin/env bash
# Developer commands for local work on macOS (Apple Silicon) and Linux.
# Usage: scripts/dev.sh <command>   (scripts/dev.sh help lists the commands)
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

info() { printf '\033[1;34m==>\033[0m %s\n' "$*"; }
fail() { printf '\033[1;31mError:\033[0m %s\n' "$*" >&2; exit 1; }

load_env() {
  [[ -f .env ]] || fail ".env not found. Run: scripts/dev.sh setup"
  set -a
  # shellcheck disable=SC1091
  . ./.env
  set +a
  # Task 17A: Spring converts a relative path such as ../var/media through its resource loader, which refuses it
  # ("normalized to [null]"). Default the local media root to an absolute path; a value from the environment or
  # .env is kept as given.
  export APP_MEDIA_ROOT="${APP_MEDIA_ROOT:-$ROOT/var/media}"
}

require() {
  command -v "$1" >/dev/null 2>&1 || fail "$1 is not installed. $2"
}

secret() { openssl rand -hex "${1:-24}"; }

key() { openssl rand -base64 32; }

# Keys added after .env was first created (Task 14): appended with generated values when missing.
# Existing lines are never changed; obsolete keys from earlier versions are left in place and ignored.
add_missing_keys() {
  local name value added=0
  for name in APP_DATA_KEY APP_LOOKUP_KEY APP_STAFF_SECOND_FACTOR APP_ALLOWED_ORIGINS APP_STORE_BASE_URL APP_ADMIN_BASE_URL; do
    grep -q "^${name}=" .env && continue
    case "$name" in
      APP_DATA_KEY|APP_LOOKUP_KEY) value="$(key)" ;;
      *) value="$(grep "^${name}=" .env.example | cut -d= -f2-)" ;;
    esac
    printf '%s=%s\n' "$name" "$value" >> .env
    added=$((added + 1))
  done
  if (( added > 0 )); then
    info "Added $added missing setting(s) to .env (generated values are not printed)."
  fi
}

cmd_setup() {
  require openssl "Install with: brew install openssl"
  if [[ -f .env ]]; then
    info ".env already exists; existing values are left unchanged."
    add_missing_keys
    return 0
  fi
  local owner app superuser
  owner="$(secret)"; app="$(secret)"; superuser="$(secret)"
  # Each placeholder is replaced by a value generated on this computer; values are never printed.
  sed -e "s|^POSTGRES_SUPERUSER_PASSWORD=<generated>|POSTGRES_SUPERUSER_PASSWORD=${superuser}|" \
      -e "s|^COMMERCE_OWNER_PASSWORD=<generated>|COMMERCE_OWNER_PASSWORD=${owner}|" \
      -e "s|^APP_DB_MIGRATION_PASSWORD=<generated>|APP_DB_MIGRATION_PASSWORD=${owner}|" \
      -e "s|^COMMERCE_APP_PASSWORD=<generated>|COMMERCE_APP_PASSWORD=${app}|" \
      -e "s|^APP_DB_PASSWORD=<generated>|APP_DB_PASSWORD=${app}|" \
      -e "s|^APP_DATA_KEY=<generated-key>|APP_DATA_KEY=$(key)|" \
      -e "s|^APP_LOOKUP_KEY=<generated-key>|APP_LOOKUP_KEY=$(key)|" \
      .env.example > .env
  chmod 600 .env
  grep -q '=<generated' .env && fail "a placeholder in .env was not replaced"
  info "Created .env with local-only secrets (file mode 600). These values are for this computer only."
}

cmd_doctor() {
  info "Prerequisites"
  printf '  %-16s %s\n' "java" "$(java -version 2>&1 | head -1)"
  printf '  %-16s %s\n' "JAVA_HOME" "${JAVA_HOME:-<not set>}"
  printf '  %-16s %s\n' "node" "$(node -v 2>/dev/null || echo missing)"
  printf '  %-16s %s\n' "pnpm" "$(pnpm -v 2>/dev/null || echo 'missing (npm install -g pnpm@12.16.1)')"
  printf '  %-16s %s\n' "docker" "$(docker version --format '{{.Server.Version}} ({{.Server.Arch}})' 2>/dev/null || echo 'not running')"
  printf '  %-16s %s\n' "docker compose" "$(docker compose version --short 2>/dev/null || echo missing)"
  printf '  %-16s %s\n' "architecture" "$(uname -m)"
  info "Ports"
  local port
  for port in "${POSTGRES_HOST_PORT:-5432}" "${SERVER_PORT:-8080}" "${STOREFRONT_PORT:-3000}" "${ADMIN_PORT:-3001}"; do
    if lsof -nP -iTCP:"$port" -sTCP:LISTEN >/dev/null 2>&1; then
      printf '  %-6s in use\n' "$port"
    else
      printf '  %-6s free\n' "$port"
    fi
  done
}

cmd_db_up() {
  load_env
  local profiles=()
  for arg in "$@"; do
    case "$arg" in
      --mail) profiles+=(--profile mail) ;;
      --storage) profiles+=(--profile storage) ;;
      *) fail "unknown option $arg (use --mail, --storage)" ;;
    esac
  done
  info "Starting local infrastructure"
  docker compose ${profiles[@]+"${profiles[@]}"} up -d --wait
  docker compose ps
}

cmd_db_stop() {
  info "Stopping local infrastructure (data volumes are kept)"
  docker compose --profile mail --profile storage stop
}

cmd_db_psql() {
  load_env
  docker compose exec -e PGPASSWORD="$COMMERCE_OWNER_PASSWORD" postgres \
    psql -h 127.0.0.1 -U commerce_owner -d "${COMMERCE_DB:-commerce}"
}

cmd_db_reset() {
  # Deletes the LOCAL development database volume only, after explicit confirmation.
  local volume="commerce_postgres-data"
  [[ "${SPRING_PROFILES_ACTIVE:-local}" == "local" ]] || fail "refusing: SPRING_PROFILES_ACTIVE is not 'local'"
  docker volume inspect "$volume" >/dev/null 2>&1 || { info "No local database volume to reset."; return 0; }
  printf 'This permanently deletes the local development database volume %s.\n' "$volume"
  printf 'Type "reset-local-database" to continue: '
  local answer; read -r answer
  [[ "$answer" == "reset-local-database" ]] || fail "not confirmed; nothing was deleted"
  docker compose stop postgres
  docker compose rm -f postgres
  docker volume rm "$volume"
  info "Local database volume deleted. Run scripts/dev.sh db-up to recreate it."
}

backend_jar() {
  info "Building the backend jar"
  (cd backend && ./mvnw -B -ntp -q -DskipTests package)
}

cmd_backend() {
  load_env
  local profiles=local
  for arg in "$@"; do
    case "$arg" in
      --mail) profiles=local,dev-notifications ;;
      *) fail "unknown option $arg (use --mail)" ;;
    esac
  done
  info "Starting backend on port ${SERVER_PORT:-8080} (profiles $profiles); migrations run on start"
  cd backend && exec ./mvnw -q spring-boot:run -Dspring-boot.run.profiles="$profiles"
}

cmd_migrate() {
  load_env
  backend_jar
  info "Applying database migrations (schema owner; the process exits when done)"
  SPRING_PROFILES_ACTIVE=local,migrate java -jar backend/target/commerce-backend.jar
}

cmd_bootstrap_owner() {
  # Creates the first Business Owner (--step=owner) or the first Administrator (--step=administrator).
  # Each step succeeds once per database. The password is asked twice on the terminal, without echo.
  load_env
  local step="" email="" name=""
  for arg in "$@"; do
    case "$arg" in
      --step=*) step="${arg#--step=}" ;;
      --email=*) email="${arg#--email=}" ;;
      --name=*) name="${arg#--name=}" ;;
      *) fail "unknown option $arg (use --step=owner|administrator --email=... --name=...)" ;;
    esac
  done
  [[ -n "$step" && -n "$email" && -n "$name" ]] || fail "usage: scripts/dev.sh bootstrap-owner --step=owner|administrator --email=ADDRESS --name=\"Full Name\""
  [[ -t 0 ]] || fail "run this in a terminal: the password is read without echo"
  backend_jar
  SPRING_PROFILES_ACTIVE=local,bootstrap java -jar backend/target/commerce-backend.jar \
    --step="$step" --email="$email" --name="$name"
}

frontend_install() {
  require pnpm "Install with: npm install -g pnpm@12.16.1"
  (cd frontend && pnpm install --frozen-lockfile)
}

cmd_storefront() {
  load_env
  cd frontend && exec pnpm --filter @commerce/storefront dev
}

cmd_admin() {
  load_env
  cd frontend && exec pnpm --filter @commerce/admin dev
}

cmd_test_backend() {
  info "Backend: build, unit tests, PostgreSQL integration tests, module verification"
  (cd backend && ./mvnw -B -ntp verify)
}

cmd_test_frontend() {
  frontend_install
  info "Frontend: formatting, lint, type check, unit and component tests"
  (cd frontend && pnpm format:check && pnpm lint && pnpm typecheck && pnpm test)
}

cmd_e2e() {
  frontend_install
  (cd frontend && pnpm --filter @commerce/e2e exec playwright install chromium >/dev/null)
  exec scripts/e2e-stack.sh "$@"
}

cmd_verify() {
  info "Docker Compose configuration"
  [[ -f .env ]] && docker compose --profile mail --profile storage config --quiet
  cmd_test_backend
  cmd_test_frontend
  frontend_install
  scripts/e2e-stack.sh
  info "All local verification checks passed"
}

cmd_help() {
  cat <<'EOF'
Usage: scripts/dev.sh <command>

  setup            Create .env with local-only generated secrets (never overwrites)
  doctor           Show tool versions and port availability
  db-up [--mail] [--storage]
                   Start PostgreSQL (and optional mail catcher / S3 emulator) and wait until healthy
  db-stop          Stop local containers; data is kept
  db-psql          Open psql as the schema owner
  db-reset         Delete the local database volume (asks for typed confirmation)
  migrate          Apply database migrations only (Flyway, as the schema owner)
  backend [--mail] Run the Spring Boot backend on the host (migrations run on start);
                   --mail delivers notifications to Mailpit (start it with db-up --mail)
  bootstrap-owner --step=owner|administrator --email=ADDRESS --name="Full Name"
                   Create the first Business Owner, then the first Administrator (once each;
                   password asked on the terminal, never an argument)
  storefront       Run the storefront development server (http://localhost:3000)
  admin            Run the dashboard development server (http://localhost:3001/admin)
  test-backend     Backend build and all backend tests
  test-frontend    Frontend formatting, lint, type checks, and unit tests
  e2e              Full-stack end-to-end tests: fresh commerce_e2e database, backend, Mailpit,
                   production builds, Playwright (scripts/e2e-stack.sh)
  verify           Everything above that can run unattended
EOF
}

command="${1:-help}"
shift || true
case "$command" in
  setup) cmd_setup ;;
  doctor) cmd_doctor ;;
  db-up) cmd_db_up "$@" ;;
  db-stop|stop) cmd_db_stop ;;
  db-psql) cmd_db_psql ;;
  db-reset) cmd_db_reset ;;
  migrate) cmd_migrate ;;
  backend) cmd_backend "$@" ;;
  bootstrap-owner) cmd_bootstrap_owner "$@" ;;
  storefront) cmd_storefront ;;
  admin) cmd_admin ;;
  test-backend) cmd_test_backend ;;
  test-frontend) cmd_test_frontend ;;
  e2e) cmd_e2e "$@" ;;
  verify) cmd_verify ;;
  help|-h|--help) cmd_help ;;
  *) cmd_help; exit 1 ;;
esac
