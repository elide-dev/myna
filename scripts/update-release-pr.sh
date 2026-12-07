#!/usr/bin/env bash
# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
set -euo pipefail

branch=release-please--branches--main--components--myna
pr=$(gh pr view "$branch" --json state,author,baseRefName,headRefName,isCrossRepository,headRefOid)
head=$(jq -er --arg branch "$branch" '
  select(.state == "OPEN" and .author.login == "app/roboelide" and
         .baseRefName == "main" and .headRefName == $branch and (.isCrossRepository | not))
  | .headRefOid' <<<"$pr")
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
if [[ $tree == "$(git rev-parse "$head^{tree}")" ]]; then exit 0; fi
git config user.name 'github-actions[bot]'
git config user.email '41898282+github-actions[bot]@users.noreply.github.com'
commit=$(git commit-tree "$tree" -p "$head" -m "chore: prepare release $version" \
  -m "Signed-off-by: github-actions[bot] <41898282+github-actions[bot]@users.noreply.github.com>")
git push origin "$commit:refs/heads/$branch"
