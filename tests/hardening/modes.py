# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""The hardening mode table: the checked-in statement of what the hardening suite enforces.

A mode is a named set of Native Image options, C compiler options, linker options and Rust options
for one or more targets (values of `support.TARGET`). Its status says what the suite does with the
outcome: `required` fails the gate, `advisory` is recorded only, and `expected-failure` must fail in
the recorded way (an unexpected pass fails the suite so the row gets updated). Its claim is the
strongest level the mode can earn: `compatible` (builds, and every call shape runs) or `enforcing`
(compatible, and a canary proved the protection traps with Myna's code in the path). A mode that
claims `enforcing` is only reported so after its canaries trapped against the `baseline` control.

`proven` is what has actually been established for the row: a short, human-maintained record of the
local and CI runs so far, with platform and date, or "Not yet run". The suite does not write it;
update it by hand from a run's results (per-run evidence is a CI artifact or a local file under
build/reports/hardening/, never committed). docs/hardening.md shows it beside the status and claim,
because a status states intent and a claim states the most a mode can earn, not a result.

Linker options are written as compiler-driver arguments (`-Wl,...`) because they reach Native
Image's link through `LDFLAGS` and `-H:NativeLinkerOption`, the path a consumer's build takes.
"""
from dataclasses import dataclass
import platform

AMD64 = "x86_64-unknown-linux-gnu"
LINUX_AARCH64 = "aarch64-unknown-linux-gnu"
MACOS_ARM64 = "aarch64-apple-darwin"
PLATFORMS = (AMD64, LINUX_AARCH64, MACOS_ARM64)
LINUX = (AMD64, LINUX_AARCH64)
STATUSES = ("required", "advisory", "expected-failure")
CLAIMS = ("compatible", "enforcing")


@dataclass(frozen=True)
class Mode:
    name: str
    platforms: tuple[str, ...]
    native_image: tuple[str, ...]
    cflags: tuple[str, ...]
    ldflags: tuple[str, ...]
    rustflags: tuple[str, ...]
    status: str
    claim: str
    issue: str | None
    marks: str | None
    proven: str = "Not yet run."


CET_REPORT = ("-Wl,-z,cet-report=warning",)
CI = "CI, PR #250 (2026-12-12)"
MODES = (
    # The control must be unprotected wherever the compiler or SDK protects by default: Darwin clang
    # turns the stack protector on unless told otherwise, so the overrun canaries say so explicitly.
    Mode("baseline", PLATFORMS, ("-H:CFI=NONE",), ("-fno-stack-protector", "-U_FORTIFY_SOURCE", "-D_FORTIFY_SOURCE=0"),
         (), (), "required", "compatible", None, None,
         proven=(f"Linux amd64, Linux aarch64 and macOS arm64, {CI}: compatible; every shape runs and every "
                 "canary and overrun control reaches `hijacked` or returns normally (the control). On macOS this "
                 "needs the explicit flags: Darwin's default stack protector stopped the first run's control.")),
    Mode("cfi-hw", (LINUX_AARCH64,), ("-H:CFI=HW",), ("-mbranch-protection=pac-ret",), (),
         ("-Zbranch-protection=pac-ret",), "required", "enforcing", None, "pac-ret",
         proven=(f"Linux aarch64, {CI}: enforcing. Every call shape runs, no function saves a return address "
                 "without signing it, the fixture objects carry `pac-ret`, and both return canaries (native and "
                 "Java frame) die with SIGILL on authentication. The opt-in nightly Rust archive, cross-compiled "
                 "on amd64, has `pac-ret` on 67 of 67 members.")),
    Mode("cfi-hw-bti", (LINUX_AARCH64,), ("-H:CFI=HW",), ("-mbranch-protection=standard",), (),
         ("-Zbranch-protection=bti,pac-ret",), "advisory", "enforcing", None, "pac-ret+bti",
         proven=(f"Linux aarch64, {CI}: compatible. Every shape runs and both return canaries trap, but the "
                 "forward-edge canary is not stopped: the executable carries no BTI property, because objects "
                 "not built by Myna lack it, so the kernel does not guard its pages.")),
    Mode("cfi-sw-nonative", (AMD64,), ("-H:CFI=SW_NONATIVE",), ("-fcf-protection=full",), CET_REPORT,
         ("-Zcf-protection=full",), "required", "compatible", None, "cet=shstk+ibt",
         proven=(f"Linux amd64, {CI} and local: compatible. The forward-edge canary is not stopped: the"
                 " executable carries no CET property note. The opt-in nightly Rust callback links and runs.")),
    Mode("cfi-sw", (AMD64,), ("-H:CFI=SW",), ("-fcf-protection=full",), CET_REPORT,
         ("-Zcf-protection=full",), "expected-failure", "enforcing", "elide-dev/graal#336", "cet=shstk+ibt",
         proven=(f"Linux amd64, {CI} and local: fails as recorded; every image traps with SIGTRAP at "
                 "startup.")),
    # Advisory on aarch64 until the fork side confirms what the software modes need there.
    Mode("cfi-sw-nonative", (LINUX_AARCH64,), ("-H:CFI=SW_NONATIVE",), ("-mbranch-protection=standard",), (),
         ("-Zbranch-protection=bti,pac-ret",), "advisory", "compatible", None, "pac-ret+bti",
         proven=f"Linux aarch64, {CI}: the image does not build; Native Image rejects `SW_NONATIVE` on aarch64."),
    Mode("cfi-sw", (LINUX_AARCH64,), ("-H:CFI=SW",), ("-mbranch-protection=standard",), (),
         ("-Zbranch-protection=bti,pac-ret",), "advisory", "enforcing", None, "pac-ret+bti",
         proven=f"Linux aarch64, {CI}: the image does not build; Native Image rejects `SW` on aarch64."),
    # kcfi hashes each function type. C and Rust hash `extern "C"` integer types differently unless
    # both normalize them (measured: C 0xF605F60D, Rust 0xAB75D14C, both 0xEEDB7C1A normalized), and
    # a C caller then traps calling a Rust callback; so both sides normalize.
    Mode("kcfi", LINUX, ("-H:CFI=NONE",), ("-fsanitize=kcfi", "-fsanitize-cfi-icall-experimental-normalize-integers"),
         (), ("-Zsanitizer=kcfi", "-Zsanitizer-cfi-normalize-integers"), "advisory", "enforcing", None, None,
         proven=(f"Linux amd64 and Linux aarch64, {CI}: no claim. Java-to-native shapes run and the forward-"
                 "edge canary traps; all four native-to-Java shapes fail (elide-dev/graal#347). The opt-in "
                 "nightly Rust callback links and runs on amd64.")),
    Mode("safe-stack", (AMD64,), ("-H:CFI=NONE",), ("-fsanitize=safe-stack",), ("-fsanitize=safe-stack",), (),
         "advisory", "compatible", None, None,
         proven=(f"Linux amd64, {CI} and local: the image does not build; the toolchain package has no "
                 "`libclang_rt.safestack.a` (elide-dev/toolchain#77).")),
    # clang requires x18 reserved for the shadow stack pointer. Nothing in Linux userspace allocates the
    # shadow stack or sets x18 (only Android, Fuchsia and the kernel do), so this row records what happens.
    Mode("shadow-call-stack", (LINUX_AARCH64,), ("-H:CFI=NONE",), ("-ffixed-x18", "-fsanitize=shadow-call-stack"),
         (), (), "advisory", "enforcing", None, None,
         proven=(f"Linux aarch64, {CI}: the image does not build. Native Image compiles its query programs with "
                 "these CFLAGS and runs them; they report nothing (`Missing CAP cache value`), consistent with no "
                 "shadow call stack being set up in Linux userspace.")),
    # _FORTIFY_SOURCE needs optimization. CFLAGS also reach Native Image's own query compilation, which
    # passes no -O and builds with -Werror, so without -O2 here the image build fails at its first query.
    Mode("stack-fortify-relro", LINUX, ("-H:CFI=NONE",),
         ("-O2", "-fstack-protector-strong", "-D_FORTIFY_SOURCE=3"),
         ("-Wl,-z,relro", "-Wl,-z,now"), (), "required", "enforcing", None, None,
         proven=(f"Linux amd64 and Linux aarch64, {CI}: enforcing; both overrun canaries, called through the "
                 "generated bindings, abort and the executable has `GNU_RELRO` and `BIND_NOW`.")),
    # verify-hardening reports Mach-O as unsupported, so this row asks for no marks.
    # Observed: returns are signed yet the canaries are not stopped, so authentication is not enforced for
    # this plain arm64 (not arm64e) process.
    Mode("cfi-hw", (MACOS_ARM64,), ("-H:CFI=HW",), ("-mbranch-protection=pac-ret",), (), (),
         "advisory", "enforcing", None, None,
         proven=(f"macOS arm64, {CI}: compatible. Every shape runs and every return is signed, but neither "
                 "return canary is stopped, so authentication is not enforced for this plain arm64 (not "
                 "arm64e) process.")),
)


def host_target():
    return {("Darwin", "arm64"): MACOS_ARM64, ("Linux", "aarch64"): LINUX_AARCH64,
            ("Linux", "x86_64"): AMD64}.get((platform.system(), platform.machine()))


def find(name, target=None):
    """The row for `name` on `target` (default: this host); a KeyError names unknown pairs."""
    target = target or host_target()
    for mode in MODES:
        if mode.name == name and target in mode.platforms:
            return mode
    raise KeyError(f"no hardening mode {name!r} for {target}")


def for_host():
    """The modes that apply to this host, in table order."""
    target = host_target()
    return [mode for mode in MODES if target in mode.platforms]
