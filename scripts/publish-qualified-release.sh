#!/usr/bin/env bash
# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
set -euo pipefail
: "${GH_REPO:?}" "${TAG:?}" "${RELEASE_SHA:?}" "${RELEASE_RUN_ID:?}"
[[ $TAG =~ ^v[0-9]+\.[0-9]+\.[0-9]+$ && $RELEASE_SHA =~ ^[0-9a-f]{40}$ && $RELEASE_RUN_ID =~ ^[0-9]+$ ]]
keys=$(cd "$(dirname "$0")/../docs/releases/keys" && pwd)
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
cd "$work"

# CI runs on the branch. Container qualification runs on the annotated tag.
for spec in "on.push.yml main" "on.release.yml $TAG"; do
  read -r workflow branch <<< "$spec"
  for ((attempt=0; attempt<180; attempt++)); do
    run=$(gh run list --repo "$GH_REPO" --workflow "$workflow" --commit "$RELEASE_SHA" --event push \
      --branch "$branch" --limit 1 --json status,conclusion,url)
    if [[ $(jq -r '.[0].status' <<< "$run") == completed ]]; then
      jq -e '.[0].conclusion == "success"' <<< "$run" >/dev/null || { echo "$run" >&2; exit 1; }
      break
    fi
    sleep 30
  done
  (( attempt < 180 )) || { echo "Timed out waiting for $workflow at $RELEASE_SHA" >&2; exit 1; }
done

gh run download "$RELEASE_RUN_ID" --repo "$GH_REPO" --name release-artifacts --dir originals
gh release download "$TAG" --repo "$GH_REPO" --dir downloads
gpg --batch --dearmor --output asset.gpg "$keys/default-asset.asc"
cmp "$keys/default-asset.asc" downloads/release-key.asc || {
  # GnuPG exports can differ in armor formatting. Compare the certificates.
  gpg --batch --dearmor --output attached.gpg downloads/release-key.asc
  cmp asset.gpg attached.gpg
}
shopt -s nullglob
files=(originals/*)
(( ${#files[@]} > 0 ))
for original in "${files[@]}"; do
  file=downloads/${original##*/}
  cmp "$original" "$file"
  gpgv --keyring "$PWD/asset.gpg" "$file.asc" "$file"
  cosign verify-blob "$file" --bundle "$file.sigstore.json" \
    --certificate-identity 'https://github.com/elide-dev/build-infra/.github/workflows/sign-release-assets.yml@b92090c2407487ab5571c1bf8a6e4993fa4efb12' \
    --certificate-github-workflow-repository "$GH_REPO" --certificate-github-workflow-sha "$RELEASE_SHA" \
    --certificate-oidc-issuer https://token.actions.githubusercontent.com
done
(cd downloads && sha256sum --check SHA256SUMS)
test "$(gh api "repos/$GH_REPO/commits/$TAG" --jq .sha)" = "$RELEASE_SHA"
obj=$(gh api "repos/$GH_REPO/git/ref/tags/$TAG" --jq 'select(.object.type=="tag")|.object.sha')
gh api "repos/$GH_REPO/git/tags/$obj" | jq -e --arg tag "$TAG" --arg sha "$RELEASE_SHA" \
  '.verification.verified and .tag==$tag and .object.sha==$sha and .tagger.email=="elidebot@elide.dev"' >/dev/null
gh release view "$TAG" --repo "$GH_REPO" --json assets,isDraft > remote.json
python3 - <<'PY'
import hashlib, json
from pathlib import Path
remote = json.loads(Path("remote.json").read_text())
expected = {"release-key.asc"}
for p in Path("originals").iterdir():
    expected.update([p.name, p.name + ".asc", p.name + ".sigstore.json"])
digests = {a["name"]: a["digest"] for a in remote["assets"]}
if set(digests) != expected:
    raise SystemExit("Unexpected release asset inventory")
for name in expected:
    with (Path("downloads") / name).open("rb") as stream:
        if digests[name] != "sha256:" + hashlib.file_digest(stream, "sha256").hexdigest():
            raise SystemExit(f"Release asset changed: {name}")
PY
if jq -e .isDraft remote.json >/dev/null; then
  gh release edit "$TAG" --repo "$GH_REPO" --draft=false
fi
