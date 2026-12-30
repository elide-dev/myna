// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
#include <errno.h>
#include <stdint.h>
extern int64_t myna_bench_leaf(int64_t);
// Fixed bounded batches preserve every noinline scalar call. No algebraic fusion.
#define BATCH(N) \
__attribute__((noinline,visibility("default"))) int64_t myna_bench_batch##N(int64_t x) { \
  for (int i=0; i<N; i++) x=myna_bench_leaf(x); return x; \
}
BATCH(4)
BATCH(16)
BATCH(64)
BATCH(256)

int64_t (*myna_leaf_address(void))(int64_t) { return myna_bench_leaf; }
__attribute__((noinline,visibility("default"))) int64_t myna_bench_identity(int64_t x) { return x; }
int64_t (*myna_bench_identity_address(void))(int64_t) { return myna_bench_identity; }

// Both capture and control call this function. Keep the error recurrence defined even
// when a control enters with an arbitrary thread-local errno.
__attribute__((noinline,visibility("default")))
int64_t myna_bench_errno(int64_t x) {
  errno = (int)(((uint32_t)errno + 1u) & INT32_MAX);
  return (int64_t)((uint64_t)x * UINT64_C(1664525) + UINT64_C(1013904223));
}
uintptr_t myna_bench_errno_address(void) { return (uintptr_t)&myna_bench_errno; }

// Nine integer parameters force at least one real stack argument on every floor target.
__attribute__((noinline,visibility("default")))
int64_t myna_bench_spill(int64_t a, int64_t b, int64_t c, int64_t d, int64_t e, int64_t f,
                         int64_t g, int64_t h, int64_t x) {
  uint64_t input = (uint64_t)x ^ a ^ b ^ c ^ d ^ e ^ f ^ g ^ h;
  return (int64_t)(input * UINT64_C(1664525) + UINT64_C(1013904223));
}
uintptr_t myna_bench_spill_address(void) { return (uintptr_t)&myna_bench_spill; }

typedef struct { uint64_t value, check; } Pair;
typedef Pair (*PairFn)(Pair);
__attribute__((noinline,visibility("default")))
Pair myna_bench_pair(Pair x) {
  uint64_t next = (x.value ^ x.check) * UINT64_C(1664525) + UINT64_C(1013904223);
  return (Pair){next ^ UINT64_C(42), UINT64_C(42)};
}
uintptr_t myna_bench_pair_address(void) { return (uintptr_t)&myna_bench_pair; }
void myna_bench_pair_manual(uintptr_t address, uint64_t value, uint64_t check, Pair *result) {
  *result = ((PairFn)address)((Pair){value, check});
}
