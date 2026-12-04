#!/bin/sh
# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
# Run myna-values' integration tests under Miri on the pinned test nightly,
# checking the crate's unsafe code (builder byte appends, borrowed regions,
# raw-view readers) for undefined behavior. simdutf is foreign C++ and cannot be
# interpreted: tests that must reach it are ignored under cfg(miri), and the
# arbitrary-tape harness keeps text below simdutf's 64-byte threshold. Isolation
# is disabled only so proptest can resolve its working directory.
set -eu
cd "$(dirname "$0")/.."
# Miri and sanitizer instrumentation require nightly independently of production bitcode.
export RUSTUP_TOOLCHAIN=nightly-2026-10-09
rustup toolchain install "$RUSTUP_TOOLCHAIN" --profile minimal
PATH="$(dirname "$(rustup which rustc)"):$PATH"
export PATH
rustup component add miri rust-src
cargo miri setup
MIRIFLAGS="-Zmiri-disable-isolation" PROPTEST_CASES=8 \
  cargo miri test -p myna-values --locked --test values --test tape
