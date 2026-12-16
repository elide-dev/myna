# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Regression checks for native flag preservation and deterministic SDK packaging."""
import hashlib
import importlib.util
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tarfile
import tempfile
import unittest
import unittest.mock
import tomllib
import xml.etree.ElementTree as ET
import zipfile

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location("native_image_build", ROOT / "scripts/native-image-build.py")
native_image = importlib.util.module_from_spec(spec)
spec.loader.exec_module(native_image)


class BuildPolicyTest(unittest.TestCase):
    def test_jspecify_compile_only_matches_analyzer(self):
        pin = json.loads((ROOT / "tools/trufflecheck.json").read_text())["analyzers"]["jspecify"]
        version = Path(pin["url"]).parent.name
        compile_only = (ROOT / "elide.pkl").read_text().split("compileOnly {", 1)[1].split("}", 1)[0]
        self.assertIn(f'"org.jspecify:jspecify:{version}"', compile_only)
        for path in ("pom.xml", "benchmarks/pom.xml"):
            pom = ET.parse(ROOT / path)
            dep = pom.find("./{*}dependencies/{*}dependency[{*}groupId='org.jspecify'][{*}artifactId='jspecify']")
            self.assertIsNotNone(dep)
            self.assertEqual(version, dep.findtext("{*}version"))
            self.assertEqual("provided", dep.findtext("{*}scope"))

    def test_release_preparation_retries_existing_pr(self):
        workflow = (ROOT / ".github/workflows/release.yml").read_text()
        job = workflow.split("  prepare-release-pr:", 1)[1].split("  artifacts:", 1)[0]
        self.assertNotIn("prs_created", job)
        self.assertIn("needs.release.outputs.release_created != 'true'", job)
        self.assertIn("github.ref_protected", job)
        self.assertIn("bash scripts/update-release-pr.sh", job)

        # Stop at the fetch so this test cannot touch a real remote.
        def prepare(prs, checkout="a" * 40):
            return subprocess.run(["bash", "-c", """
            gh() { [[ $1 == pr && $2 == list ]] || return 98; echo "$PRS"; }
            git() {
              case "$1" in
                merge-base) [[ $2 == --is-ancestor && $4 == HEAD && ( $3 == "$CHECKOUT" || $3 == "$OLDER" ) ]] ;;
                fetch) return 99 ;;
                *) return 97 ;;
              esac
            }
            source scripts/update-release-pr.sh
            """], cwd=ROOT, env=dict(os.environ, PRS=json.dumps(prs), CHECKOUT=checkout, OLDER="d" * 40),
                capture_output=True, text=True)

        pr = dict(state="OPEN", author={"login": "app/roboelide"}, baseRefName="main",
                  baseRefOid="a" * 40, headRefName="release-please--branches--main--components--myna",
                  headRefOid="c" * 40, isCrossRepository=False)
        self.assertEqual(prepare([]).returncode, 0)
        self.assertEqual(prepare([pr]).returncode, 99)
        self.assertEqual(prepare([dict(pr, baseRefOid="d" * 40)]).returncode, 99)
        for invalid in ([pr, pr], [dict(pr, isCrossRepository=True)],
                        [dict(pr, author={"login": "someone-else"})]):
            self.assertNotIn(prepare(invalid).returncode, (0, 99))
        result = prepare([dict(pr, baseRefOid="b" * 40)])
        self.assertEqual(result.returncode, 1, result.stderr)
        self.assertIn("refusing to overlay stale files", result.stderr)

    def test_container_apt_retries_indexes_and_fails_closed(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            for tool, body in {
                "sleep": "exit 0",
                "apt-get": """echo "$*" >> calls
if [ "$3" = update ]; then
  test "$(wc -l < calls)" -gt "$FAILURES"
else
  exit "$INSTALL_STATUS"
fi""",
            }.items():
                path = root / tool
                path.write_text("#!/bin/sh\n" + body + "\n")
                path.chmod(0o755)
            for failures, install, status, attempts in [(1, 0, 0, 2), (4, 0, 1, 4), (0, 100, 100, 1)]:
                (root / "calls").write_text("")
                env = dict(os.environ, PATH=tmp + os.pathsep + os.environ["PATH"],
                           FAILURES=str(failures), INSTALL_STATUS=str(install))
                result = subprocess.run(["sh", ROOT / "scripts/container-apt.sh", "curl", "xz-utils"],
                                        cwd=root, env=env)
                self.assertEqual(result.returncode, status)
                calls = (root / "calls").read_text().splitlines()
                expected = ["-o APT::Update::Error-Mode=any update"] * attempts
                if failures < attempts:
                    expected.append("-o Acquire::Retries=3 install -y --no-install-recommends curl xz-utils")
                self.assertEqual(calls, expected)

    def test_container_toolchain_checksums_match_locked_release(self):
        config = tomllib.loads((ROOT / "mise.toml").read_text())
        version = config["tools"]["github:elide-dev/toolchain"]["version"]
        lock = tomllib.loads((ROOT / "mise.lock").read_text())
        docker = (ROOT / "Dockerfile").read_text()
        self.assertIn(f"/releases/download/v{version}/elide-toolchain-{version}-linux-", docker)
        seen = set()
        for entry in lock["tools"]["github:elide-dev/toolchain"]:
            self.assertEqual(entry["version"], version)
            for platform, artifact in entry.items():
                if platform in ("platforms.linux-x64", "platforms.linux-arm64"):
                    self.assertIn(artifact["checksum"].removeprefix("sha256:"), docker)
                    seen.add(platform)
        self.assertEqual(seen, {"platforms.linux-x64", "platforms.linux-arm64"})

    def test_elide_wrapper_forwards_build_flags_and_source_epoch(self):
        with tempfile.TemporaryDirectory() as temporary:
            tool = Path(temporary) / "elide"
            tool.write_text(f"#!{sys.executable}\nimport json, sys\nprint(json.dumps(sys.argv[1:]))\n")
            tool.chmod(0o755)
            flags = {"CPPFLAGS": '-I"/include path"', "CFLAGS": "-g -O1",
                     "CXXFLAGS": "-g -O2", "LDFLAGS": "-Wl,-z,relro", "SOURCE_DATE_EPOCH": "1234"}
            result = subprocess.run(["bash", str(ROOT / "scripts/python.sh"), "unused.py"],
                                    env=dict(os.environ, **flags, PATH=temporary + os.pathsep + os.environ["PATH"]),
                                    text=True, capture_output=True, check=True)
            args = json.loads(result.stdout)
            forwarded = {args[i + 1]: args[i + 2] for i, arg in enumerate(args) if arg == "--env"}
            for key, value in flags.items():
                self.assertEqual(forwarded[key], value)

    def test_native_flags_preserve_quoting_and_order_without_shell_execution(self):
        flags = native_image.native_flags({"CPPFLAGS": '-I"/path with spaces"',
                                          "CFLAGS": '-g -DNAME="$(echo unsafe)"',
                                          "LDFLAGS": '-Wl,-z,relro -L"/lib path"'})
        self.assertEqual(flags, ["-H:CCompilerOption=-I/path with spaces", "-H:CCompilerOption=-g",
                                 "-H:CCompilerOption=-DNAME=$(echo unsafe)",
                                 "-H:NativeLinkerOption=-Wl,-z,relro",
                                 "-H:NativeLinkerOption=-L/lib path"])

    def test_archive_ignores_mtimes_permissions_and_umask_but_tracks_content(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            script = root / "scripts/package-values.py"
            script.parent.mkdir()
            shutil.copyfile(ROOT / "scripts/package-values.py", script)
            shutil.copyfile(ROOT / "scripts/reproducible_zip.py", script.parent / "reproducible_zip.py")
            (root / "Cargo.toml").write_text('[workspace.package]\nversion="1.2.3"\n')
            inputs = ["LICENSE", "LICENSE-APACHE", "LICENSE-MIT", "THIRD_PARTY.md",
                      ".dev/artifacts/jar/myna-values/myna-values.jar",
                      "target/package/myna-values-1.2.3.crate", "docs/values.md",
                      "examples/values.seam", "include/myna/values.h", "include/myna/values.hpp"]
            for name in inputs:
                path = root / name
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_bytes(name.encode())
            jar = root / ".dev/artifacts/jar/myna-values/myna-values.jar"
            with zipfile.ZipFile(jar, "w") as archive:
                archive.writestr(zipfile.ZipInfo("Example.class", (2020, 1, 1, 0, 0, 0)), b"class bytes")
            env = dict(os.environ, SOURCE_DATE_EPOCH="1234567890")
            def package():
                subprocess.run([sys.executable, str(script)], env=env, check=True, capture_output=True)
                return (root / "build/dist/myna-values-1.2.3.tar.gz").read_bytes()
            first = package()
            with zipfile.ZipFile(jar, "w") as archive:
                archive.writestr(zipfile.ZipInfo("Example.class", (2026, 1, 1, 0, 0, 0)), b"class bytes")
            for name in inputs:
                os.utime(root / name, (1700000000, 1700000000))
                (root / name).chmod(0o600)
            old_mask = os.umask(0o077)
            try:
                self.assertEqual(first, package())
            finally:
                os.umask(old_mask)
            archive = root / "build/dist/myna-values-1.2.3.tar.gz"
            with tarfile.open(archive) as tar:
                for member in tar:
                    self.assertEqual(member.mtime, 1234567890)
                    self.assertEqual((member.uid, member.gid), (0, 0))
                    self.assertEqual(member.mode, 0o755 if member.isdir() else 0o644)
            (root / "include/myna/values.h").write_text("changed ABI")
            self.assertNotEqual(hashlib.sha256(first).digest(), hashlib.sha256(package()).digest())


class RustNightlyPinTest(unittest.TestCase):
    """The opt-in hardened Rust profile: one nightly pin, checked before anything compiles."""
    PIN = ROOT / "tools/rust-nightly.json"
    SCRIPT = ROOT / "scripts/rust-hardened.sh"
    OTHER = "0123456789abcdef0123456789abcdef01234567"

    def pin(self):
        return json.loads(self.PIN.read_text())

    def test_rust_nightly_pin_shape(self):
        pin = self.pin()
        self.assertEqual(set(pin), {"channel", "release", "commit", "llvm", "source"})
        self.assertRegex(pin["channel"], r"^nightly-\d{4}-\d{2}-\d{2}$")
        self.assertRegex(pin["release"], r"^\d+\.\d+\.\d+-nightly$")
        self.assertRegex(pin["commit"], r"^[0-9a-f]{40}$")
        self.assertRegex(pin["llvm"], r"^\d+\.\d+\.\d+$")
        self.assertTrue(pin["source"].strip())
        # One pin: the other nightly-only tasks (Miri, cargo-fuzz) use the same channel.
        for script in ("scripts/rust-fuzz.sh", "scripts/rust-miri.sh"):
            self.assertIn(f"RUSTUP_TOOLCHAIN={pin['channel']}\n", (ROOT / script).read_text(), script)
        # Nightly is opt-in: the default toolchain stays the pinned beta.
        self.assertNotIn("nightly", tomllib.loads((ROOT / "mise.toml").read_text())["tools"]["rust"])

    def test_rust_nightly_llvm_major_matches_pinned_llvm(self):
        # AGENTS.md: Rust bitcode stays readable by the pinned LLVM reader, which myna-llvm's build pins.
        pinned = re.search(r"LLVM_VERSION_MAJOR EQUAL (\d+)", (ROOT / "llvm/CMakeLists.txt").read_text())
        self.assertIsNotNone(pinned)
        self.assertEqual(self.pin()["llvm"].split(".")[0], pinned.group(1))

    def hardened(self, *args, rustc_commit=None, enabled=True):
        """Run rust-hardened.sh with a fake rustc (reporting `rustc_commit`) and a fake cargo first
        on PATH; the fake cargo records that it ran and under which toolchain."""
        scratch = tempfile.TemporaryDirectory(prefix="myna-rust-hardened-")
        self.addCleanup(scratch.cleanup)
        tools = Path(scratch.name)
        marker = tools / "cargo-ran"
        (tools / "rustc").write_text(
            "#!/bin/sh\nprintf 'rustc 1.0.0-nightly\\nbinary: rustc\\ncommit-hash: %s\\nLLVM version: 23.1.3\\n' "
            f"'{rustc_commit}'\n")
        (tools / "cargo").write_text(f"#!/bin/sh\nprintf '%s %s\\n' \"$RUSTUP_TOOLCHAIN\" \"$*\" > '{marker}'\n")
        for tool in ("rustc", "cargo"):
            (tools / tool).chmod(0o755)
        env = {key: value for key, value in os.environ.items() if key != "MYNA_RUST_HARDENED"}
        env["PATH"] = f"{tools}{os.pathsep}{env['PATH']}"
        if enabled:
            env["MYNA_RUST_HARDENED"] = "1"
        result = subprocess.run(["sh", str(self.SCRIPT), *args], env=env, text=True, capture_output=True)
        return result, marker.read_text() if marker.exists() else None

    def test_rust_hardened_rejects_mismatched_rustc(self):
        result, ran = self.hardened("cargo", "build", rustc_commit=self.OTHER)
        self.assertEqual(result.returncode, 1, result.stderr)
        self.assertIn(f"expected {self.pin()['commit']}, found {self.OTHER}", result.stderr)
        self.assertIsNone(ran, "the tool ran although rustc does not match the pin")

    def test_rust_hardened_runs_the_tool_on_the_pinned_nightly(self):
        result, ran = self.hardened("cargo", "build", "--release", rustc_commit=self.pin()["commit"])
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertEqual(ran, f"{self.pin()['channel']} build --release\n")

    def test_rust_hardened_is_opt_in(self):
        result, ran = self.hardened("cargo", "build", rustc_commit=self.pin()["commit"], enabled=False)
        self.assertEqual(result.returncode, 3)
        self.assertIn("Rust hardening not enabled (set MYNA_RUST_HARDENED=1)", result.stderr)
        self.assertIsNone(ran)


class HardeningModeSwitchTest(unittest.TestCase):
    """MYNA_HARDENING_MODE (advisory `test:hardening-full`) adds one mode's options to every image."""

    def arguments(self, **environment):
        spec = importlib.util.spec_from_file_location("support_under_test", ROOT / "tests/support.py")
        support = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(support)
        env = {key: value for key, value in os.environ.items() if key != "MYNA_HARDENING_MODE"}
        env.update(GRAALVM_HOME="/graalvm", CC="/toolchain/clang", **environment)
        with unittest.mock.patch.dict(os.environ, env, clear=True), \
                unittest.mock.patch.object(support, "TARGET", "x86_64-unknown-linux-gnu"), \
                unittest.mock.patch.object(support, "run") as run:
            support.native_image("-O1", "-cp", "classes", "Main", "-o", "app")
        return [str(argument) for argument in run.call_args.args]

    def test_hardening_mode_env_adds_native_image_options(self):
        unset = self.arguments()
        self.assertEqual(unset, ["/graalvm/bin/native-image", "-J--enable-native-access=ALL-UNNAMED",
                                 "-H:+UnlockExperimentalVMOptions", "-H:-CheckToolchain",
                                 "-H:CCompilerPath=/toolchain/clang", "-H:-UnlockExperimentalVMOptions",
                                 "-O1", "-cp", "classes", "Main", "-o", "app"])
        selected = self.arguments(MYNA_HARDENING_MODE="cfi-sw-nonative")
        self.assertEqual(selected[:len(unset)], unset, "the mode's options are appended, never interleaved")
        self.assertEqual(selected[len(unset):], ["-H:CFI=SW_NONATIVE", "-H:CCompilerOption=-fcf-protection=full",
                                                 "-H:NativeLinkerOption=-Wl,-z,cet-report=warning"])
        self.assertEqual(self.arguments(MYNA_HARDENING_MODE=""), unset)
        with self.assertRaisesRegex(KeyError, "no-such-mode"):
            self.arguments(MYNA_HARDENING_MODE="no-such-mode")

    def test_python_launcher_forwards_the_hardening_mode(self):
        # Elide does not expose the host environment to Python: the switch must be on the allowlist.
        self.assertRegex((ROOT / "scripts/python.sh").read_text(), r"\bMYNA_HARDENING_MODE\b")


if __name__ == "__main__":
    unittest.main()
