// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
// Native side of the hardening call-shape fixture (hardening.seam), built with each mode's CFLAGS.
// It is compiled twice from this one source: into the static archive the Native Image binding
// links, and, with HARDENING_FFM_LIBRARY defined, into the shared library the FFM binding loads.
// The shared library leaves out the export shape: only the image defines hardening_reduce.
#include "seam.h"
#include <stdatomic.h>
#include <stdlib.h>

int64_t hardening_leaf(int64_t value) { return value + 1; }

int64_t hardening_transition(int64_t value) { return value + 1; }

int64_t hardening_invoke(Reducer target, void *thread, int64_t left, int64_t right) {
  return target(thread, left, right);
}

#ifndef HARDENING_FFM_LIBRARY
// The export shape: native code takes the entry point's address itself and calls through it. The
// volatile pointer keeps the call indirect.
int64_t hardening_call_export(void *thread, int64_t left, int64_t right) {
  Reducer volatile target = hardening_reduce;
  return target(thread, left, right);
}
#endif

int64_t hardening_combine(Combine target, int64_t left, int64_t right) { return target(left, right); }

struct Token {
  int64_t value;
};

static atomic_int_fast64_t tokens_live;

int32_t hardening_token_open(int64_t seed, struct Token **out) {
  struct Token *token = malloc(sizeof *token);
  if (token == NULL) {
    return 1;
  }
  token->value = seed + 1;
  atomic_fetch_add(&tokens_live, 1);
  *out = token;
  return 0;
}

void hardening_token_close(struct Token *token) {
  atomic_fetch_sub(&tokens_live, 1);
  free(token);
}

int64_t hardening_token_value(struct Token const *token) { return token->value; }

int64_t hardening_tokens_live(void) { return atomic_load(&tokens_live); }
