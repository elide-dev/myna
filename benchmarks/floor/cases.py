# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Matched SVM errno cases for both the standalone floor and dedicated hosts."""

# Controls do less work. Keep them adjacent without applying the direct-call parity gate.
ERRNO_PAIRS = tuple(
    (("svm", name), ("svm", name + "-control"))
    for name in ("dyncall-errno", "dyncall-errno-leaf", "words-errno", "words-errno-leaf")
)
ERRNO_CASES = tuple(name for pair in ERRNO_PAIRS for _, name in pair)
