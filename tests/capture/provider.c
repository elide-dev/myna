// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
#include "seam.h"
#include <errno.h>

int32_t myna_capture_plus(int32_t input, uint8_t increment) {
    errno = input;
    return input + increment;
}

double myna_capture_ratio(double numerator) {
    errno = 891;
    return numerator / 2.0;
}

void myna_capture_signal(void) {
    errno = 1234;
}
