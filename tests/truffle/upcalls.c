// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
#include "seam.h"
#include <string.h>

int32_t myna_check_query(Query target) {
  uint8_t data[] = {65, 0, 66};
  struct SqlValue values[] = {{0, 0, NULL, 0}, {1, 42, NULL, 0}, {3, 0, data, 3}, {4, 0, data, 3}};
  struct SqlValue result = {0};
  target(values, data, 3, data, 3, &values[1], values, 4, &result);
  return result.tag == 4 && result.length == 3 && result.data != data &&
         memcmp(result.data, data, 3) == 0;
}
