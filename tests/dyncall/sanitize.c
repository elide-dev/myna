// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

extern uintptr_t dc_record_address(int index);
extern int dc_record_reference(int index, void *out);

struct example {
  const char *signature;
  unsigned k, shape, x87;
  unsigned char expected[64];
  uint64_t words[24 + 32]; // Linux AArch64 register bank plus largest declared K.
};

#include "cases.inc"

int main(void) {
  int count = sizeof(cases) / sizeof(cases[0]);
  for (int i = 0; i < count; i++) {
    const struct example *row = &cases[i];
    size_t size = (row->shape >> 16) & 255;
    // Allocate exactly the advertised extent so ASan catches even a one-byte overrun.
    unsigned char *actual = malloc(size);
    unsigned char *reference = malloc(size);
    if (!actual || !reference)
      abort();
    memset(actual, 0xa5, size);
    memset(reference, 0x5a, size);
    int direct = dc_record_reference(i, reference);
    uint64_t captured = invoke(row, dc_record_address(i), actual);
    if (direct != 42 || captured != 42) {
      fprintf(stderr, "case %d (%s) arguments or errno mismatch\n", i, row->signature);
      return 1;
    }
    for (size_t j = 0; j < size; j++) {
      if (row->x87 && j % 16 >= 10) // Padding in each x87 long double.
        continue;
      if (reference[j] != row->expected[j] || actual[j] != reference[j]) {
        fprintf(stderr, "case %d (%s) result mismatch at byte %zu\n", i, row->signature, j);
        return 1;
      }
    }
    free(reference);
    free(actual);
  }
  printf("ASan and UBSan canaries and %d MDA1 calls passed\n", count);
  return 0;
}
