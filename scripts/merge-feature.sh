#!/usr/bin/env bash
# Merges an approved task branch into develop, then removes its worktree and branch.
# Usage: scripts/merge-feature.sh <branch>
# Run from the main checkout, which must be on develop with no uncommitted changes.
# Exit codes: 0 merged, 1 precondition failed, 2 bad usage, 3 merge conflict (merge aborted).
set -euo pipefail

if [ "$#" -ne 1 ]; then
  echo "usage: $0 <branch>" >&2
  exit 2
fi

branch=$1
root=$(git rev-parse --show-toplevel)
cd "$root"

current=$(git branch --show-current)
if [ "$current" != "develop" ]; then
  echo "the main checkout must be on develop (currently: ${current:-detached})" >&2
  exit 1
fi

if [ -n "$(git status --porcelain)" ]; then
  echo "the main checkout has uncommitted changes; commit or stash them first" >&2
  exit 1
fi

if ! git rev-parse --verify --quiet "refs/heads/$branch" >/dev/null; then
  echo "branch not found: $branch" >&2
  exit 1
fi

if ! git merge --no-ff --quiet -m "Merge $branch into develop" "$branch"; then
  git merge --abort
  echo "CONFLICT: merging $branch into develop failed and was aborted; send it to senior-dev" >&2
  exit 3
fi

# Remove the task's worktree (ignored files such as node_modules and target go with it).
worktree=$(git worktree list --porcelain | awk -v ref="refs/heads/$branch" '
  $1 == "worktree" { path = substr($0, 10) }
  $1 == "branch" && $2 == ref { print path }')
if [ -n "$worktree" ]; then
  git worktree remove --force "$worktree"
  echo "removed worktree: $worktree"
fi

git branch -d "$branch" >/dev/null
echo "MERGED: $branch into develop"
