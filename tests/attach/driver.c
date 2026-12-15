// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
#include "seam.h"
#include <errno.h>
#include <pthread.h>
#include <stdlib.h>

extern void *graal_get_current_thread(void *);

static int compare(const void *a, const void *b) {
    return compare_ints(a, b);
}

static void *foreign(void *isolate) {
    if (graal_get_current_thread(isolate)) return isolate;
    int32_t data[] = {5, 0, -1, 2};
    qsort(data, 4, sizeof(*data), compare);
    if (data[0] != -1 || data[1] != 0 || data[2] != 2 || data[3] != 5) return isolate;
    errno = EDOM;
    if (check_arg(-2) != -1 || errno != EDOM) return isolate;
    return graal_get_current_thread(isolate);
}

int test_attach(void *isolate) {
    void *thread = graal_get_current_thread(isolate);
    if (!thread) return 1;
    errno = ERANGE;
    if (check_arg(41) != 42 || errno != ERANGE) return 2;
    if (graal_get_current_thread(isolate) != thread) return 3;
    pthread_t worker;
    if (pthread_create(&worker, NULL, foreign, isolate)) return 4;
    void *result;
    if (pthread_join(worker, &result) || result) return 5;
    return 0;
}
