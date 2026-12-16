// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
#include <stdint.h>

double dc_fixed(double x) { return x + 1.0; }
double dc_variadic(double x, ...) { return x + 2.0; }
uintptr_t dc_fixed_address(void) { return (uintptr_t)&dc_fixed; }
