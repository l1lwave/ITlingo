#!/usr/bin/env bash
# Creates a branch and a git worktree for one subtask, based on develop.
# Usage: scripts/new-task.sh <id> <role> <slug>
#   id    short task id, for example T1
#   role  junior-backend | junior-frontend | senior-dev
#   slug  short name, for example add-sql-questions
# Prints WORKTREE and BRANCH for the tech lead to paste into the task message.
set -euo pipefail

if [ "$#" -ne 3 ]; then
  echo "usage: $0 <id> <role> <slug>" >&2
  exit 2
fi

id=$1
role=$2
slug=$3

case "$role" in
  junior-backend|junior-frontend|senior-dev) ;;
  *) echo "unknown role: $role (expected junior-backend, junior-frontend or senior-dev)" >&2; exit 2 ;;
esac

if ! [[ "$id" =~ ^[A-Za-z0-9._-]+$ && "$slug" =~ ^[A-Za-z0-9._-]+$ ]]; then
  echo "id and slug may contain only letters, digits, '.', '_' and '-'" >&2
  exit 2
fi

root=$(git rev-parse --show-toplevel)

if ! git -C "$root" rev-parse --verify --quiet develop >/dev/null; then
  echo "branch 'develop' not found; run the one-time git setup from CLAUDE.md" >&2
  exit 1
fi

branch="task/${id}-${slug}"
worktrees_dir="$(dirname "$root")/$(basename "$root")-worktrees"
path="${worktrees_dir}/${id}-${slug}"

if git -C "$root" rev-parse --verify --quiet "$branch" >/dev/null; then
  echo "branch already exists: $branch" >&2
  exit 1
fi

mkdir -p "$worktrees_dir"
git -C "$root" worktree add --quiet -b "$branch" "$path" develop

echo "WORKTREE: $path"
echo "BRANCH: $branch"
echo "ROLE: $role"
