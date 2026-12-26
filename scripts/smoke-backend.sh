#!/usr/bin/env bash
# Smoke-starts the backend of a checkout (a task worktree or the repo root), checks that it serves
# the API, then stops it. Catches failures that unit tests cannot see: bean wiring, configuration,
# schema update, seeding.
#
# It never touches the developer's running app or data: it uses its own port (default 8090) and its
# own database `itlingo_smoke` on the local MySQL (created automatically, reused between runs).
#
# Database user and password: SPRING_DATASOURCE_USERNAME / SPRING_DATASOURCE_PASSWORD from the environment, else
# from backend/.env of the repository holding this script, else from backend/.env of the checkout.
#
# Usage: scripts/smoke-backend.sh <checkout-path>
# Exit codes: 0 started and answered, 1 failed, 2 bad usage.
set -euo pipefail

if [ "$#" -ne 1 ]; then
  echo "usage: $0 <checkout-path>" >&2
  exit 2
fi

backend="$1/backend"
if [ ! -f "$backend/pom.xml" ]; then
  echo "no backend/pom.xml under $1" >&2
  exit 2
fi

# Prints the value of $1 from the first backend/.env that has it (the KEY=value lines of init-dev-env.sh).
from_env_file() {
  local file line
  for file in "$(cd "$(dirname "$0")/.." && pwd)/backend/.env" "$backend/.env"; do
    [ -f "$file" ] || continue
    while IFS= read -r line || [ -n "$line" ]; do
      if [[ "$line" == "$1="* ]]; then printf '%s' "${line#*=}"; return; fi
    done <"$file"
  done
}

db_user="${SPRING_DATASOURCE_USERNAME:-$(from_env_file SPRING_DATASOURCE_USERNAME)}"
db_password="${SPRING_DATASOURCE_PASSWORD:-$(from_env_file SPRING_DATASOURCE_PASSWORD)}"
if [ -z "$db_user" ] || [ -z "$db_password" ]; then
  echo "SMOKE FAIL: no database credentials: run scripts/init-dev-env.sh, or export" \
    "SPRING_DATASOURCE_USERNAME and SPRING_DATASOURCE_PASSWORD" >&2
  exit 1
fi
# The backend needs a JWT secret; this one is random and lives only for this run.
jwt_secret="$(head -c 48 /dev/urandom | base64 | tr -d '\n')"

port="${SMOKE_PORT:-8090}"
timeout_s="${SMOKE_TIMEOUT:-150}"
db_url="jdbc:mysql://localhost:3306/itlingo_smoke?createDatabaseIfNotExist=true"
log="$(mktemp "${TMPDIR:-/tmp}/itlingo-smoke.XXXXXX")"

if lsof -ti "tcp:$port" -sTCP:LISTEN >/dev/null 2>&1; then
  echo "SMOKE FAIL: port $port is already in use" >&2
  exit 1
fi

set -m # the job gets its own process group, whose id is its pid
(cd "$backend" && JWT_SECRET="$jwt_secret" SPRING_DATASOURCE_URL="$db_url" SPRING_DATASOURCE_USERNAME="$db_user" \
  SPRING_DATASOURCE_PASSWORD="$db_password" SERVER_PORT="$port" exec mvn -B spring-boot:run </dev/null >"$log" 2>&1) &
mvn_pid=$!
set +m

stop_app() {
  # The group holds Maven and the app JVM it forks. Never kill by port: the listener may belong to another run.
  kill -TERM -- "-$mvn_pid" 2>/dev/null || true
  wait "$mvn_pid" 2>/dev/null || true
  # The JVM may need a moment more; the port is free when the whole group is gone.
  for _ in $(seq 1 20); do
    kill -0 -- "-$mvn_pid" 2>/dev/null || return 0
    sleep 0.5
  done
}
trap stop_app EXIT

started=no
reason="did not start within ${timeout_s}s"
for _ in $(seq 1 "$timeout_s"); do
  # Failures first: command-line runners (the content seeder) run AFTER Spring logs "Started", so a
  # seeder crash appears after that line.
  if grep -q -E "APPLICATION FAILED|Application run failed|BUILD FAILURE" "$log"; then
    reason="failed during startup"; break
  fi
  # Ready only when the app has started AND the seeder has finished (it always logs one summary line).
  if grep -q "Started .* in .* seconds" "$log" && grep -q "Content seeder:" "$log"; then started=yes; break; fi
  if ! kill -0 "$mvn_pid" 2>/dev/null; then reason="Maven exited before the application started"; break; fi
  sleep 1
done

show_failure() {
  echo "--- key lines from $log"
  sed 's/\x1b\[[0-9;]*m//g' "$log" | grep -E "ERROR|Caused by|APPLICATION FAILED|BUILD FAILURE|Exception" | head -20
}

if [ "$started" != yes ]; then
  echo "SMOKE FAIL: the application $reason"
  show_failure
  exit 1
fi

body="$(curl -fsS "http://localhost:$port/api/topics?lang=ru" || true)"
if [[ "$body" != \[\{* ]]; then
  echo "SMOKE FAIL: GET /api/topics?lang=ru did not return a non-empty list"
  echo "response: ${body:0:200}"
  show_failure
  exit 1
fi

# F5: Hibernate must not put CHECK constraints on columns (an enum check is never updated by ddl-auto update,
# so a new enum value breaks inserts later). Read-only query; skipped when the mysql client is missing.
if command -v mysql >/dev/null 2>&1; then
  checks="$(MYSQL_PWD="$db_password" mysql -u"$db_user" -N -B -e \
    "SELECT CONSTRAINT_NAME FROM information_schema.CHECK_CONSTRAINTS WHERE CONSTRAINT_SCHEMA='itlingo_smoke'" \
    2>/dev/null || true)"
  if [ -n "$checks" ]; then
    echo "SMOKE FAIL: database itlingo_smoke has CHECK constraints: $(echo $checks)"
    exit 1
  fi
fi

seed_line="$(sed 's/\x1b\[[0-9;]*m//g' "$log" | grep -o "Content seeder:.*" | head -1 || true)"
echo "SMOKE OK: started on port $port with database itlingo_smoke; /api/topics answered"
[ -n "$seed_line" ] && echo "$seed_line"
rm -f "$log"
