// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
#include <stdint.h>
#include <string.h>
// Optional diagnostics around a complete sample, never in a measured loop.
#ifdef __APPLE__
#include <libproc.h>
#include <sys/resource.h>
#include <unistd.h>
static struct rusage_info_v4 snapshot;
int64_t myna_bench_instructions(void) {
  if (proc_pid_rusage(getpid(), RUSAGE_INFO_V4, (rusage_info_t *)&snapshot)) return -1;
  return snapshot.ri_instructions;
}
int64_t myna_bench_cycles(void) { return snapshot.ri_cycles; }
#elif defined(__linux__) && __has_include(<linux/perf_event.h>)
#include <linux/perf_event.h>
#include <sys/syscall.h>
#include <unistd.h>
// A pinned group counts both events over the same interval on the current thread.
static int counter(uint64_t event, int leader) {
  struct perf_event_attr attr = {
      .type = PERF_TYPE_HARDWARE, .size = sizeof(attr), .config = event,
      .read_format = PERF_FORMAT_GROUP, .pinned = leader == -1,
      .exclude_kernel = 1, .exclude_hv = 1
  };
  return syscall(SYS_perf_event_open, &attr, 0, -1, leader, PERF_FLAG_FD_CLOEXEC);
}
static int leader = -1;
static uint64_t counts[3];
int64_t myna_bench_instructions(void) {
  if (leader == -1) {
    leader = counter(PERF_COUNT_HW_INSTRUCTIONS, -1);
    if (leader < 0 || counter(PERF_COUNT_HW_CPU_CYCLES, leader) < 0) return -1;
  }
  if (read(leader, counts, sizeof(counts)) != sizeof(counts) || counts[0] != 2) return -1;
  return counts[1];
}
int64_t myna_bench_cycles(void) { return counts[2]; }
#else
int64_t myna_bench_instructions(void) { return -1; }
int64_t myna_bench_cycles(void) { return -1; }
#endif
