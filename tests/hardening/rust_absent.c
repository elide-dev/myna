// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
// Stands in for callback.rs when the image is built without the opt-in Rust profile, so the
// `rust-callback` shape links either way. It never passes: it hands out no callback and reports
// -1 calls, which the image rejects before calling anything.
#include <stddef.h>
#include <stdint.h>

typedef int64_t (*Reducer)(void *thread, int64_t left, int64_t right);

Reducer hardening_rust_reducer(void);
int64_t hardening_rust_calls(void);

Reducer hardening_rust_reducer(void) { return NULL; }

int64_t hardening_rust_calls(void) { return -1; }
