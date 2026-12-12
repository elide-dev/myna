// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
// Native side of the hardening smoke image. Built with each mode's CFLAGS and linked into the image
// and the FFM library. smoke_answer is called through a hand-written @CFunction (SmokeMain). The two
// overruns are imports of hardening.seam, called through the generated bindings, and canaries for the
// stack protector and _FORTIFY_SOURCE: each is sized so that, built without those flags, it lands in
// slack the C library or the frame leaves unused and the call returns normally (the baseline
// control). Built with them, the protection must abort the process.
#include "seam.h"
#include <stdlib.h>
#include <string.h>

int smoke_answer(int seed) { return seed + 41; }

static void smoke_touch(char *buffer) { buffer[0] = 'C'; }
// Called through a volatile pointer so the overrun's frame really calls out and is not a leaf.
static void (*volatile smoke_sink)(char *) = smoke_touch;

// A 16-byte buffer in a frame that also calls out keeps 8 bytes of alignment slack below the return
// address; the stack protector puts its guard exactly there. `extra` bytes past the end hit it.
__attribute__((noinline)) int32_t smoke_stack_overrun(int32_t extra) {
  char buffer[16];
  volatile char *cursor = buffer;
  for (int i = 0; i < 16 + extra; i++) {
    cursor[i] = 'A';
  }
  smoke_sink(buffer);
  return cursor[0];
}

// glibc's malloc(16) has 24 usable bytes, so an 8-byte overrun stays inside the chunk; the
// fortified memcpy compares the copy with the 16 bytes requested and must abort first.
__attribute__((noinline)) int32_t smoke_memcpy_overrun(int32_t extra) {
  char source[32];
  memset(source, 'B', sizeof source);
  char *target = malloc(16);
  if (target == NULL) {
    return -1;
  }
  memcpy(target, source, (size_t)(16 + extra));
  int first = target[0];
  free(target);
  return first;
}
