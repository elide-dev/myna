#!/bin/sh
# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
set -eu
cd "$(dirname "$0")/.."
mise run check:style
mise run check:java
mise run check:native
python3 -m unittest discover -s tests -p test_build_policy.py
python3 -m unittest discover -s tests -p test_generated_code_rules.py
mise run test:rust
mise run test:cpp
mise run test:rust-coverage
mise run test:asan
mise run test:tsan
# Miri adds the miri/rust-src components and the fuzz lane builds cargo-fuzz on
# first use, then each runs for minutes; CI always runs both.
if [ "${MYNA_SKIP_MIRI_FUZZ:-0}" != 1 ]; then
  mise run test:miri
  mise run test:rust-fuzz
else
  echo "MYNA_SKIP_MIRI_FUZZ=1: skipping Miri and Rust fuzzing (CI still runs them)" >&2
fi
scripts/test-jvm.sh
scripts/build.sh --llvm
scripts/python.sh tests/e2e.py
scripts/python.sh tests/formats_integration.py
scripts/python.sh tests/snapshots_integration.py
mise run test:llvm-coverage
scripts/python.sh tests/native_image_integration.py
scripts/python.sh tests/truffle_integration.py
mise run test:dyncall
mise run test:hardening
