// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
#include "seam.h"
#include <winsock2.h>
#include <windows.h>

int32_t capturedWin(int16_t x) {
    SetLastError(0xdeadbeefU);
    return x;
}

void capturedSocket(void) {
    WSASetLastError(WSAECONNRESET);
}

int main(void) {
    uint32_t first = 0, second = 0;
    int32_t result = capturedWin_myna_capture(-42, &first);
    capturedSocket_myna_capture(&second);
    return result != -42 || first != 0xdeadbeefU || second != WSAECONNRESET;
}
