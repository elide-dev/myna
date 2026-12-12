#!/bin/sh
# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
# Run rustc or cargo on the opt-in hardened Rust profile's nightly (tools/rust-nightly.json).
# Rust's control-flow protection flags (-Zcf-protection, -Zbranch-protection, -Zsanitizer=kcfi)
# and -Zbuild-std need nightly; Myna's default build stays on the pinned beta. Opt in with
# MYNA_RUST_HARDENED=1. The `rustc` that PATH resolves under the pinned channel must report the
# pinned commit, or nothing compiles: a library built by another nightly is not aligned.
#   MYNA_RUST_HARDENED=1 scripts/rust-hardened.sh <rustc|cargo> args...
set -eu
if [ "${MYNA_RUST_HARDENED-}" != 1 ]; then
  echo "Rust hardening not enabled (set MYNA_RUST_HARDENED=1)" >&2
  exit 3
fi
case "${1-}" in
  rustc | cargo) ;;
  *)
    echo "usage: MYNA_RUST_HARDENED=1 $0 <rustc|cargo> args..." >&2
    exit 2
    ;;
esac
pin="$(dirname "$0")/../tools/rust-nightly.json"
field() {
  sed -n "s/^ *\"$1\": *\"\([^\"]*\)\",\{0,1\}$/\1/p" "$pin"
}
channel=$(field channel)
expected=$(field commit)
if [ -z "$channel" ] || [ -z "$expected" ]; then
  echo "rust-hardened: cannot read channel and commit from $pin" >&2
  exit 1
fi
RUSTUP_TOOLCHAIN=$channel
export RUSTUP_TOOLCHAIN
rustc=$(command -v rustc || true)
found=$(rustc -vV 2>/dev/null | sed -n 's/^commit-hash: //p' || true)
if [ "$found" != "$expected" ]; then
  echo "rust-hardened: rustc (${rustc:-not found}) is not the pinned $channel: expected $expected, found ${found:-no commit}" >&2
  exit 1
fi
# cargo compiles with exactly the rustc checked above.
RUSTC=$rustc
export RUSTC
exec "$@"
