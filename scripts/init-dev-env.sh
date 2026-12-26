#!/usr/bin/env bash
# Creates backend/.env (git-ignored, readable only by you) with the settings the backend needs to start locally:
# a random JWT_SECRET, the database user and password, and SESSION_COOKIE_SECURE=false for http://localhost.
#
# The database user and password come from SPRING_DATASOURCE_USERNAME / SPRING_DATASOURCE_PASSWORD if they are
# set, otherwise the script asks for them. It never overwrites an existing file and never prints a value.
#
# Usage: scripts/init-dev-env.sh
# Exit codes: 0 created, 1 not created.
set -euo pipefail

file="$(cd "$(dirname "$0")/.." && pwd)/backend/.env"

fail() {
  echo "init-dev-env: $1" >&2
  exit 1
}

if [ -e "$file" ] || [ -L "$file" ]; then
  fail "$file already exists; it was not changed"
fi

db_user="${SPRING_DATASOURCE_USERNAME:-}"
db_password="${SPRING_DATASOURCE_PASSWORD:-}"
if [ -z "$db_user" ] || [ -z "$db_password" ]; then
  [ -t 0 ] || fail "set SPRING_DATASOURCE_USERNAME and SPRING_DATASOURCE_PASSWORD, or run this in a terminal"
fi
if [ -z "$db_user" ]; then
  IFS= read -r -p "MySQL user: " db_user
fi
if [ -z "$db_password" ]; then
  IFS= read -r -s -p "MySQL password (not shown): " db_password
  echo
fi

# The file is read by Spring (as Java properties), docker compose --env-file and the check scripts. They treat these
# characters differently, so such a value could work in one place and be wrong in another.
check_value() {
  local LC_ALL=C
  [ -n "$2" ] || fail "$1 is empty"
  case "$2" in
    [[:space:]]* | *[[:space:]] | *[\\\$\#\"\'\`]* | *[![:print:]]*)
      fail "$1 has a character that this file cannot hold safely: \$, #, a quote, a backslash, a non-ASCII character, or a space at the start or end. Export it as an environment variable instead, or choose another one" ;;
  esac
}
check_value "The MySQL user" "$db_user"
check_value "The MySQL password" "$db_password"

jwt_secret="$(head -c 48 /dev/urandom | base64 | tr -d '\n')"
[ "${#jwt_secret}" -eq 64 ] || fail "could not generate a random secret"

umask 077 # the file is created with mode 600
set -o noclobber # fails instead of overwriting if the file appeared in the meantime
{
  echo "# Local settings for the backend, created by scripts/init-dev-env.sh. Never commit this file."
  echo "# Environment variables with the same names win over it. All settings: .env.example"
  printf 'JWT_SECRET=%s\n' "$jwt_secret"
  printf 'SPRING_DATASOURCE_USERNAME=%s\n' "$db_user"
  printf 'SPRING_DATASOURCE_PASSWORD=%s\n' "$db_password"
  echo "SESSION_COOKIE_SECURE=false"
} >"$file"

echo "Created $file. Start the backend with: cd backend && mvn spring-boot:run"
