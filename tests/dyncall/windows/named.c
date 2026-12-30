// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
#include <errno.h>
#include <stdarg.h>
#include <stdint.h>
#include <winsock2.h>
#include <windows.h>
#pragma comment(lib, "Ws2_32.lib")

double dc_fixed(double x) { return x + 1.0; }
double dc_variadic(double x, ...) {
  SetLastError(321);
  return x + 2.0;
}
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

static uint64_t dc_errno(void) {
  int previous = errno;
  errno = 34;
  return (uint32_t)previous;
}
uintptr_t dc_errno_address(void) { return (uintptr_t)&dc_errno; }

static uint64_t dc_socket(void) {
  int previous = WSAGetLastError();
  WSASetLastError(WSAECONNRESET);
  return (uint32_t)previous;
}
uintptr_t dc_socket_address(void) { return (uintptr_t)&dc_socket; }

// Mix all the supplied words into the restored error, including the last stack slot.
static uint64_t dc_words(uint64_t count, ...) {
  uint64_t result = GetLastError();
  va_list args;
  va_start(args, count);
  for (uint64_t i = 1; i < count && i < 36; i++)
    result = result * 31 + va_arg(args, uint64_t);
  va_end(args);
  SetLastError(0xdeadbeefU);
  return result;
}
uintptr_t dc_words_address(void) { return (uintptr_t)&dc_words; }
