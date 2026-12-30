// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
#include <errno.h>
#include <pthread.h>
#include <stdarg.h>
#include <stdint.h>
#include <stdlib.h>

typedef struct { uint64_t a, b; } dc_pair_result;
dc_pair_result dc_pair(uint64_t a, uint64_t b) {
  return (dc_pair_result){a + 1, b - 1};
}
uintptr_t dc_pair_address(void) { return (uintptr_t)&dc_pair; }

int64_t dc_inc(int64_t n) { return n + 1; }
int64_t dc_dec(int64_t n) { return n - 1; }

double dc_mixed(int8_t a, uint8_t b, int16_t c, uint16_t d, int32_t e, uint32_t f, double g,
                float h) {
  if (a != -1)
    return -1;
  if (b != 255)
    return -2;
  if (c != -2)
    return -3;
  if (d != 65535)
    return -4;
  if (e != -3)
    return -5;
  if (f != UINT32_MAX)
    return -6;
  return g + h;
}

// Report the errno observed on entry independently of the value captured on return.
int64_t dc_swap_errno(int64_t next) {
  int previous = errno;
  errno = (int)next;
  return previous;
}

double dc_mixed_errno(int8_t a, uint8_t b, int16_t c, uint16_t d, int32_t e, uint32_t f,
                      double g, float h) {
  int previous = errno;
  double result = dc_mixed(a, b, c, d, e, f, g, h);
  errno = 0x10203;
  return result + previous;
}

float dc_single(float x) { return -x; }
void *dc_echo(void *x) { return x; }
void dc_nothing(void) {}

int64_t dc_packed(int64_t a, int64_t b, int64_t c, int64_t d, int64_t e, int64_t f, int64_t g,
                  int64_t h, int8_t i, uint8_t j, int16_t k, int32_t l) {
  return a + b + c + d + e + f + g + h + i + j + k + l;
}

int64_t dc_wide(int64_t a, int64_t b, int64_t c, int64_t d, int64_t e, int64_t f, int64_t g,
                int64_t h, int64_t i, int64_t j, int64_t k, int64_t l, int64_t m, int64_t n,
                int64_t o, int64_t p, int64_t q, int64_t r) {
  return a + b + c + d + e + f + g + h + i + j + k + l + m + n + o + p + q + r;
}

double dc_variadic(double x, ...) {
  va_list ap;
  va_start(ap, x);
  int64_t y = va_arg(ap, int64_t);
  double z = va_arg(ap, double);
  int w = va_arg(ap, int);
  va_end(ap);
  return x + y + z + w;
}

int64_t dc_spill(int64_t a, int64_t b, int64_t c, int64_t d, int64_t e, int64_t f, int64_t g,
                 int64_t h, int64_t i) {
  return a + b + c + d + e + f + g + h + i;
}

double dc_asdouble(int64_t n) { return n + 0.5; }

int64_t dc_varword(int64_t first, ...) {
  va_list ap;
  va_start(ap, first);
  int64_t second = va_arg(ap, int64_t);
  va_end(ap);
  return first + second;
}

// The nested invocation has a null callback. Use the spilled arguments again after it returns.
int64_t dc_reenter(int64_t (*callback)(void *, int64_t), void *thread, int64_t c, int64_t d,
                   int64_t e, int64_t f, int64_t g, int64_t h, int8_t i, uint8_t j, int16_t k,
                   int32_t l) {
  int64_t nested = callback ? callback(thread, l) : 0;
  return dc_packed(nested, 0, c, d, e, f, g, h, i, j, k, l);
}

double dc_fixed_double(double x) { return x + 1; }
double dc_empty_tail(double x, ...) { return x + 2; }

typedef int64_t (*handler)(void *, int64_t);
struct job {
  handler callback;
  int64_t result;
};

static void *worker(void *arg) {
  struct job *job = arg;
  errno = EDOM;
  job->result = job->callback(NULL, 41);
  if (errno != EDOM)
    job->result = -2;
  return NULL;
}

// Negative count selects a foreign thread. Join before returning ownership.
int64_t dc_dispatch(handler callback, int64_t count) {
  if (count < 0) {
    struct job job = {callback, 0};
    pthread_t thread;
    if (pthread_create(&thread, NULL, worker, &job) != 0)
      return -1;
    if (pthread_join(thread, NULL) != 0)
      abort();
    return job.result;
  }
  int64_t sum = 0;
  for (int64_t i = 0; i < count; i++)
    sum += callback(NULL, i);
  return sum;
}

struct triple {
  int64_t a, b, c;
};

int64_t dc_conformance(int (*compare)(const void *, const void *), struct triple (*produce)(void)) {
  int64_t values[] = {5, -1, 9, 5, -3};
  qsort(values, 5, sizeof(values[0]), compare);
  if (values[0] != -3 || values[1] != -1 || values[2] != 5 || values[3] != 5 || values[4] != 9)
    return -1;
  struct triple result = produce();
  if (result.a != 9 || result.b != 11 || result.c != 22)
    return -2;
  return result.a + result.b + result.c;
}

// The executable and shared library use identical C callees. Resolve only at runtime.
uintptr_t dc_address(int index) {
  switch (index) {
  // Additional targets sharing descriptors with the numbered cases.
  case -1:
    return (uintptr_t)&dc_swap_errno;
  case -2:
    return (uintptr_t)&dc_mixed_errno;
  case 0:
    return (uintptr_t)&dc_inc;
  case 1:
    return (uintptr_t)&dc_dec;
  case 2:
    return (uintptr_t)&dc_mixed;
  case 3:
    return (uintptr_t)&dc_single;
  case 4:
    return (uintptr_t)&dc_echo;
  case 5:
    return (uintptr_t)&dc_nothing;
  case 6:
    return (uintptr_t)&dc_packed;
  case 7:
    return (uintptr_t)&dc_wide;
  case 8:
    return (uintptr_t)&dc_variadic;
  case 9:
    return (uintptr_t)&dc_spill;
  case 10:
    return (uintptr_t)&dc_asdouble;
  case 11:
    return (uintptr_t)&dc_varword;
  case 12:
    return (uintptr_t)&dc_reenter;
  case 13:
    return (uintptr_t)&dc_fixed_double;
  case 14:
    return (uintptr_t)&dc_empty_tail;
  case 15:
    return (uintptr_t)&dc_dispatch;
  case 16:
    return (uintptr_t)&dc_conformance;
  default:
    return 0;
  }
}
