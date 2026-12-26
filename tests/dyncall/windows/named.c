// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
#include <stdint.h>
#include <winsock2.h>
#include <windows.h>
#pragma comment(lib, "Ws2_32.lib")

double dc_fixed(double x) { return x + 1.0; }
double dc_variadic(double x, ...) { return x + 2.0; }
uintptr_t dc_fixed_address(void) { return (uintptr_t)&dc_fixed; }
uintptr_t dc_variadic_address(void) { return (uintptr_t)&dc_variadic; }
extern int probe_duplicate(double x, ...);
uintptr_t dc_probe_address(void) { return (uintptr_t)&probe_duplicate; }
static uint64_t dc_signal(uint64_t code) {
  if (code == WSAEINTR)
    WSASetLastError((int)code);
  else
    SetLastError((DWORD)code);
  return code + 1;
}
uintptr_t dc_signal_address(void) { return (uintptr_t)&dc_signal; }
