// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
// Canaries for the hardening suite: each corrupts one control-flow edge so that, without the
// protection under test, control reaches hijacked(), which prints HIJACKED and exits 0. Under
// `baseline` every canary must reach it (the control); under a protecting mode it must die by
// signal instead. Each canary checks the edge it is about to corrupt and reports a broken canary
// (exit 3) when that check fails, so a wrong guess never passes for a trap. The line
// "canary: <name> armed" goes to stderr immediately before the corrupted edge is used; a crash
// without it happened before the attack and is not a trap.
//
// The three canaries are leaf imports of hardening.seam, called through the generated bindings:
// - canary_native_frame replaces its own saved return address.
// - canary_java_frame replaces the saved return address of its Java caller's frame, which the
//   suite locates from that method's machine code (`slot_offset` bytes above the stack pointer
//   the caller had at the call). This is the canary with Java code and a Myna leaf call in the
//   path.
// - canary_forward_edge calls, through a function pointer, an address inside
//   canary_forward_target (`target_offset` bytes in, at the instruction that calls hijacked()):
//   a target no forward-edge scheme accepts.
//
// Built with each mode's CFLAGS, like impl.c, into the image's archive and the FFM library.
#if !defined(__APPLE__)
#define _GNU_SOURCE // dl_iterate_phdr
#endif
#include "seam.h"
#include <inttypes.h>
#include <stdio.h>
#include <unistd.h>
#if defined(__APPLE__)
#include <mach-o/dyld.h>
#include <mach-o/getsect.h>
#include <mach-o/loader.h>
#else
#include <link.h>
#endif

// The suite looks for this exact marker on stdout.
#if defined(__x86_64__)
// Entered by `ret` or a jump rather than a call, the stack is not call-aligned: realign it.
__attribute__((force_align_arg_pointer))
#endif
__attribute__((noreturn, noinline)) static void hijacked(void) {
  static const char marker[] = "HIJACKED\n";
  (void)!write(STDOUT_FILENO, marker, sizeof marker - 1);
  _exit(0);
}

__attribute__((noreturn)) static void broken(const char *name, const char *why, uintptr_t value) {
  fprintf(stderr, "broken canary: %s: %s (0x%" PRIxPTR ")\n", name, why, value);
  _exit(3);
}

// A return address as stored. Under pointer authentication the upper bits carry the signature;
// user-space addresses fit in 48 bits on Linux and macOS aarch64. Unverified on aarch64 hardware.
static uintptr_t strip(uintptr_t address) {
#if defined(__aarch64__)
  return address & ((UINT64_C(1) << 48) - 1);
#else
  return address;
#endif
}

// The executable's load bias and the bounds of its executable segments.
struct text {
  uintptr_t bias;
  uintptr_t low;
  uintptr_t high;
};

#if defined(__APPLE__)
static struct text image_text(void) {
  const struct mach_header_64 *header = (const struct mach_header_64 *)_dyld_get_image_header(0);
  unsigned long size = 0;
  uint8_t *start = getsegmentdata(header, "__TEXT", &size);
  struct text text = {(uintptr_t)_dyld_get_image_vmaddr_slide(0), (uintptr_t)start,
                      (uintptr_t)start + size};
  return text;
}
#else
static int first_object(struct dl_phdr_info *info, size_t size, void *data) {
  (void)size;
  struct text *text = data;
  text->bias = info->dlpi_addr;
  text->low = UINTPTR_MAX;
  for (int i = 0; i < info->dlpi_phnum; i++) {
    const ElfW(Phdr) *segment = &info->dlpi_phdr[i];
    if (segment->p_type == PT_LOAD && (segment->p_flags & PF_X)) {
      uintptr_t low = info->dlpi_addr + segment->p_vaddr;
      if (low < text->low)
        text->low = low;
      if (low + segment->p_memsz > text->high)
        text->high = low + segment->p_memsz;
    }
  }
  return 1; // the first object is the executable
}

static struct text image_text(void) {
  struct text text = {0, 0, 0};
  dl_iterate_phdr(first_object, &text);
  return text;
}
#endif

// Reports the address the corrupted slot held, as a link-time address of the executable, so the
// suite can match it against the call sites it found in the image's machine code.
static void check_return_address(const char *name, uintptr_t stored) {
  uintptr_t address = strip(stored);
  struct text text = image_text();
  if (address < text.low || address >= text.high) {
    broken(name, "the slot does not hold an address in the executable's text", stored);
  }
  fprintf(stderr, "canary: %s slot holds 0x%" PRIxPTR "\n", name, address - text.bias);
}

static void armed(const char *name) {
  fprintf(stderr, "canary: %s armed\n", name);
  fflush(stderr);
}

static volatile int canary_calls;

// An ordinary call that the compiler keeps: it makes the frames below non-leaf, so they save
// their return address on the stack (AArch64 otherwise keeps it in the link register).
__attribute__((noinline)) static void canary_call(void) { canary_calls++; }

int64_t canary_native_frame(void) {
  // The frame record: [0] the caller's frame pointer, [1] this function's return address.
  void *volatile *slot = (void *volatile *)__builtin_frame_address(0) + 1;
  uintptr_t stored = (uintptr_t)*slot;
  if (strip(stored) != strip((uintptr_t)__builtin_return_address(0))) {
    broken("canary-native", "the frame record does not hold this function's return address",
           stored);
  }
  check_return_address("canary-native", stored);
  canary_call();
  armed("canary-native");
  *slot = (void *)hijacked;
  return 0;
}

__attribute__((noinline)) static int64_t overwrite_java_slot(void *volatile *slot) {
  check_return_address("canary-java", (uintptr_t)*slot);
  canary_call();
  armed("canary-java");
  *slot = (void *)hijacked;
  return 0;
}

int64_t canary_java_frame(int64_t slot_offset) {
  // This function saves only its frame record and keeps nothing live across its one call, so the
  // record sits at the top of its frame and the caller's stack pointer at the call is two words
  // above it. (__builtin_dwarf_cfa assumes that on AArch64 without checking.) The suite and
  // check_return_address verify the slot this finds.
  char *caller_sp = (char *)__builtin_frame_address(0) + 2 * sizeof(void *);
  return overwrite_java_slot((void *volatile *)(caller_sp + slot_offset));
}

// The forward-edge target: the suite passes the offset of the instruction that calls hijacked(),
// which is never the function's entry, so the counter increment comes first.
__attribute__((noinline)) static void canary_forward_target(void) {
  canary_calls++;
  hijacked();
}

int64_t canary_forward_edge(int64_t target_offset) {
  if (target_offset <= 0)
    broken("canary-forward", "the target offset is not inside the function",
           (uintptr_t)target_offset);
  void (*volatile target)(void) =
      (void (*)(void))((uintptr_t)canary_forward_target + (uintptr_t)target_offset);
  armed("canary-forward");
  target();
  return -1;
}
