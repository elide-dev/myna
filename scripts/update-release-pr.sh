#!/usr/bin/env bash
# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
set -euo pipefail

branch=release-please--branches--main--components--myna
prs=$(gh pr list --state open --base main --head "$branch" --limit 2 \
  --json state,author,baseRefName,baseRefOid,headRefName,isCrossRepository,headRefOid)
if [[ $prs == '[]' ]]; then
  echo "No open release PR to prepare"
  exit 0
fi
pr=$(jq -ce 'select(type == "array" and length == 1) | .[0]' <<<"$prs")
head=$(jq -er --arg branch "$branch" '
  select(.state == "OPEN" and .author.login == "app/roboelide" and
         .baseRefName == "main" and .headRefName == $branch and (.isCrossRepository | not))
  | .headRefOid' <<<"$pr")
# A previous main run can observe a newer release PR. An ancestor check alone
# would let it overwrite the newer base's sources with old versioned files.
if [[ $(git rev-parse HEAD) != "$(jq -er '.baseRefOid' <<<"$pr")" ]]; then
  echo "Release PR base differs from checkout; refusing to overlay stale files" >&2
  exit 1
fi
git fetch --no-tags origin "refs/heads/$branch"
test "$(git rev-parse FETCH_HEAD)" = "$head"
git merge-base --is-ancestor HEAD "$head"
version=$(git show "$head:.release-please-manifest.json" | jq -er '.["."]')
python3 scripts/prepare-release.py "$version"

# Overlay only files changed by the generator on the bot's commit. Never
# check out or run PR code. A concurrent branch update rejects the push.
paths=$(mktemp)
git diff --name-only -z > "$paths"
export GIT_INDEX_FILE="$RUNNER_TEMP/release-index"
git read-tree "$head"
git add --pathspec-from-file="$paths" --pathspec-file-nul
tree=$(git write-tree)
if [[ $tree == "$(git rev-parse "$head^{tree}")" ]]; then
  gh api "repos/$GITHUB_REPOSITORY/commits/$head" --jq '.commit.verification.verified' | grep -qx true
  exit 0
fi

# GitHub signs commits created by this mutation for the authenticated bot.
# expectedHeadOid also prevents replacing a concurrent release PR update.
python3 scripts/release-commit-input.py "$branch" "$head" "$version" |
  gh api graphql --input - |
  jq -e --arg tree "$tree" '
    .data.createCommitOnBranch.commit |
    select(.tree.oid == $tree and .signature.isValid == true and .signature.state == "VALID") |
    .url'
