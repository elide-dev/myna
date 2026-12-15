// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna;

import static org.junit.jupiter.api.Assertions.*;

import dev.elide.myna.cli.Main;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CliTest {
  @TempDir Path temp;

  @Test
  void generatedFilesFollowUmaskAndPreserveExistingPermissions() throws IOException {
    org.junit.jupiter.api.Assumptions.assumeTrue(
        temp.getFileSystem().supportedFileAttributeViews().contains("posix"));
    Path ordinary = Files.createFile(temp.resolve("ordinary"));
    Path generated = temp.resolve("result");
    Main.write(Map.of("result", "first"), temp);
    assertEquals(Files.getPosixFilePermissions(ordinary), Files.getPosixFilePermissions(generated));
    var restricted = java.nio.file.attribute.PosixFilePermissions.fromString("r--r-----");
    Files.setPosixFilePermissions(generated, restricted);
    Main.write(Map.of("result", "second"), temp);
    assertEquals(restricted, Files.getPosixFilePermissions(generated));
    assertEquals("second", Files.readString(generated));
  }

  @Test
  void generatesOnFileSystemsWithoutPosixPermissions() throws IOException {
    try (var zip = FileSystems.newFileSystem(temp.resolve("files.zip"), Map.of("create", "true"))) {
      var root = zip.getPath("/");
      Main.write(Map.of("nested/result", "first"), root);
      Main.write(Map.of("nested/result", "second"), root);
      assertEquals("second", Files.readString(root.resolve("nested/result")));
    }
  }

  @Test
  void standaloneConstantsCompileWithoutBindings() throws Exception {
    String[] args = {
      "generate",
      "examples/constants.seam",
      "--out",
      temp.toString(),
      "--constants-only",
      "shared.tape"
    };
    assertEquals(0, run(args).code());
    try (var files = Files.walk(temp).filter(Files::isRegularFile)) {
      assertEquals(
          List.of("ConstsConstants.java"), files.map(p -> p.getFileName().toString()).toList());
    }
    compileAndRun(
        temp,
        temp.resolve("shared/tape/ConstsConstants.java"),
        "if (!shared.tape.ConstsConstants.Kind.name((byte) 0).equals(\"plain\")) throw new"
            + " AssertionError();");
  }

  /** Compiles a constants class with a plain JDK beside a consumer whose main runs {@code body}. */
  static void compileAndRun(Path root, Path constants, String body) throws Exception {
    Files.writeString(
        root.resolve("Consumer.java"),
        "class Consumer { public static void main(String[] args) { " + body + " } }");
    assertEquals(
        0,
        javax.tools.ToolProvider.getSystemJavaCompiler()
            .run(
                null,
                null,
                null,
                "-classpath",
                root.toString(),
                "-d",
                root.toString(),
                constants.toString(),
                root.resolve("Consumer.java").toString()));
    assertEquals(
        0,
        new ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp",
                root.toString(),
                "Consumer")
            .inheritIO()
            .start()
            .waitFor());
  }

  void writeIncludingSeams() throws IOException {
    Files.writeString(temp.resolve("tape.seam"), IncludeTest.TAPE);
    Files.writeString(
        temp.resolve("json.seam"), IncludeTest.HEAD + "include tape.seam\n" + IncludeTest.STRUCT);
  }

  @Test
  void includeThroughGenerateAndValidate() throws IOException {
    writeIncludingSeams();
    String seam = temp.resolve("json.seam").toString();
    Path out = temp.resolve("out");
    assertEquals(0, run("validate", seam).code());
    assertEquals(0, run("generate", seam, "--out", out.toString()).code());
    assertTrue(Files.readString(out.resolve("seam.json")).contains("\"TAPE_VERSION\""));
    try (var files = Files.walk(out).filter(Files::isRegularFile)) {
      for (Path file : files.toList())
        assertFalse(Files.readString(file).contains("tape.seam"), file.toString());
    }
  }

  @Test
  void checkFailsWhenTheSharedSeamChanges() throws IOException {
    writeIncludingSeams();
    String seam = temp.resolve("json.seam").toString(), out = temp.resolve("out").toString();
    assertEquals(0, run("generate", seam, "--out", out).code());
    assertEquals(0, run("generate", seam, "--out", out, "--check").code());
    Path tape = temp.resolve("tape.seam");
    Files.writeString(tape, Files.readString(tape).replace("value retry = 2", "value retry = 3"));
    assertNotEquals(0, run("generate", seam, "--out", out, "--check").code());
  }

  @Test
  void sharedSeamGeneratesStandaloneConstants() throws Exception {
    writeIncludingSeams();
    Path out = temp.resolve("c");
    assertEquals(
        0,
        run(
                "generate",
                temp.resolve("tape.seam").toString(),
                "--out",
                out.toString(),
                "--constants-only",
                "shared.tape")
            .code());
    try (var files = Files.walk(out).filter(Files::isRegularFile)) {
      Path constants = files.findFirst().orElseThrow();
      compileAndRun(
          out,
          constants,
          "if (!shared.tape."
              + constants.getFileName().toString().replace(".java", "")
              + ".Status.name((byte) 2).equals(\"retry\")) throw new AssertionError();");
    }
  }

  @Test
  void standaloneConstantsCheckAndRejectIncompatibleModes() throws IOException {
    String fixture = "examples/constants.seam";
    String[] args = {
      "generate",
      fixture,
      "--constants-only",
      "internal.struct",
      "--out",
      temp.toString(),
      "--check"
    };
    assertEquals(1, run(args).code());
    assertEquals(0, run(Arrays.copyOf(args, args.length - 1)).code());
    assertEquals(0, run(args).code());
    assertEquals(2, run("generate", fixture, "--constants-only", "invalid..pkg").code());
    assertEquals(2, run("validate", fixture, "--constants-only", "internal.struct").code());
    for (String incompatible : List.of("--rust-only", "--jni"))
      assertEquals(
          2, run("generate", fixture, "--constants-only", "internal.struct", incompatible).code());
    Path empty =
        Files.writeString(
            temp.resolve("empty.seam"), "module empty target=x86_64-unknown-linux-gnu\n");
    assertTrue(
        run(
                "generate",
                empty.toString(),
                "--out",
                temp.toString(),
                "--constants-only",
                "internal.struct")
            .err()
            .contains("module declares no constants"));
  }

  record Result(int code, String out, String err) {}

  Result run(String... args) {
    var out = new ByteArrayOutputStream();
    var err = new ByteArrayOutputStream();
    int code = Main.run(args, new PrintStream(out), new PrintStream(err));
    return new Result(code, out.toString(), err.toString());
  }

  @Test
  void helpVersionAndBadUsage() {
    assertEquals(0, run().code());
    assertTrue(run("--help").out().contains("myna apply"));
    assertTrue(run("--help").out().contains("myna verify-hardening"));
    assertEquals("0.26.0\n", run("--version").out());
    for (String[] args :
        List.of(
            new String[] {"bad"},
            new String[] {"validate", "examples/buffer.seam", "--rust-only"},
            new String[] {"generate", "examples/buffer.seam", "--rust-only", "--jni"},
            new String[] {"generate"},
            new String[] {"generate", "missing"},
            new String[] {"generate", "examples/buffer.seam", "--out"},
            new String[] {"generate", "examples/buffer.seam", "--out", "--check"},
            new String[] {"generate", "examples/buffer.seam", "--unknown"},
            new String[] {"generate", "examples/buffer.seam", "--check", "--check"},
            new String[] {"validate", "examples/buffer.seam", "--check"},
            new String[] {"validate", "examples/buffer.seam", "--targets"},
            new String[] {"generate", "examples/buffer.seam", "--targets", "x86_64-apple-darwin"},
            new String[] {
              "validate",
              "examples/buffer.seam",
              "--target",
              "x86_64-apple-darwin",
              "--targets",
              "x86_64-apple-darwin"
            },
            new String[] {
              "validate", "examples/buffer.seam", "--targets", "x86_64-apple-darwin", "--check"
            },
            new String[] {
              "validate",
              "examples/buffer.seam",
              "--targets",
              "x86_64-apple-darwin,x86_64-apple-darwin"
            },
            new String[] {
              "validate", "examples/buffer.seam", "--targets", "x86_64-apple-darwin,riscv64-linux"
            },
            new String[] {"validate", "examples/buffer.seam", "--targets", "x86_64-apple-darwin,"},
            new String[] {"generate", "examples/buffer.seam"},
            new String[] {"apply"},
            new String[] {"apply", "--wrong", "x"},
            new String[] {"apply", "--contracts"},
            new String[] {"apply", "--input", "x", "--input", "y"},
            new String[] {"verify-hardening"},
            new String[] {"verify-hardening", "--require"},
            new String[] {"verify-hardening", "--require", "--manifest", "m.json", "a.o"},
            new String[] {"verify-hardening", "--manifest", "m.json"},
            new String[] {"verify-hardening", "--wrong", "x", "a.o"},
            new String[] {"verify-hardening", "--", "a.o"},
            new String[] {"verify-hardening", "--require", "bti", "--require", "bti", "a.o"})) {
      var result = run(args);
      assertEquals(2, result.code(), Arrays.toString(args));
      assertTrue(result.err().startsWith("myna:"));
    }
  }

  @Test
  void rustOnlyIncludesPersistedReaders() {
    Result result =
        run("generate", "tests/formats/shapes.seam", "--rust-only", "--out", temp.toString());
    assertEquals(0, result.code(), result.err());
    assertTrue(Files.isRegularFile(temp.resolve("formats.rs")));
    assertFalse(Files.exists(temp.resolve("seam.h")));
  }

  @Test
  void draftFormatsReportTheFingerprintToPin() throws Exception {
    // shapes.seam declares two draft formats; doc.seam pins all of its formats.
    Result validate = run("validate", "tests/formats/shapes.seam");
    assertEquals(0, validate.code(), validate.err());
    var lines = validate.out().lines().toList();
    assertEquals(3, lines.size(), validate.out());
    assertTrue(lines.get(0).startsWith("valid shapes "), lines.get(0));
    assertTrue(lines.get(1).matches("draft format Only pinned=[0-9a-f]{16}"), lines.get(1));
    assertTrue(lines.get(2).matches("draft format Other pinned=[0-9a-f]{16}"), lines.get(2));
    Result generate =
        run("generate", "tests/formats/shapes.seam", "--out", temp.resolve("s").toString());
    assertTrue(generate.out().contains(lines.get(1) + "\n"), generate.out());
    assertEquals(1, run("validate", "tests/formats/doc.seam").out().lines().count());
  }

  @Test
  void generateValidateCheckAndOverwrite() throws Exception {
    Path out = temp.resolve("generated");
    assertEquals(0, run("validate", "examples/buffer.seam").code());
    assertEquals(0, run("generate", "examples/buffer.seam", "--out", out.toString()).code());
    assertEquals(
        0, run("generate", "examples/buffer.seam", "--out", out.toString(), "--check").code());
    Files.writeString(out.resolve("seam.h"), "drift");
    assertEquals(
        1, run("generate", "examples/buffer.seam", "--out", out.toString(), "--check").code());
    assertEquals("drift", Files.readString(out.resolve("seam.h")));
    assertEquals(
        0,
        run(
                "generate",
                "examples/buffer.seam",
                "--out",
                out.toString(),
                "--target",
                "x86_64-unknown-linux-gnu")
            .code());
    assertTrue(Files.readString(out.resolve("seam.ll")).contains("x86_64-unknown-linux-gnu"));
    Files.delete(out.resolve("seam.abi"));
    assertEquals(
        1, run("generate", "examples/buffer.seam", "--out", out.toString(), "--check").code());
  }

  @Test
  void validateTargetsRequiresOneFingerprint() {
    // The three signed-char targets (x86-64 Linux, Apple arm64, x86-64 Apple) share one ABI
    // fingerprint; aarch64-unknown-linux-gnu (AAPCS64 Linux, unsigned char) is its own ABI
    // class and now shares no fingerprint with the signed-char targets.
    var signed =
        run(
            "validate",
            "examples/buffer.seam",
            "--targets",
            "x86_64-unknown-linux-gnu,aarch64-apple-darwin,x86_64-apple-darwin");
    assertEquals(0, signed.code(), signed.err());
    for (String target :
        List.of("x86_64-unknown-linux-gnu", "aarch64-apple-darwin", "x86_64-apple-darwin"))
      assertEquals(
          signed.out(), run("validate", "examples/buffer.seam", "--target", target).out(), target);
    assertTrue(signed.out().matches("valid buffer [0-9a-f]{64}\n"), signed.out());
    var crossClass =
        run(
            "validate",
            "examples/buffer.seam",
            "--targets",
            "x86_64-unknown-linux-gnu,aarch64-unknown-linux-gnu");
    assertEquals(2, crossClass.code(), crossClass.err());
    assertTrue(crossClass.err().startsWith("myna:"), crossClass.err());
    assertTrue(crossClass.err().contains("different ABI fingerprints"), crossClass.err());
    var diverged =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                Main.sharedFingerprint(
                    new TreeMap<>(
                        Map.of(
                            "aa", List.of("x86_64-unknown-linux-gnu (LP64, little-endian)"),
                            "bb",
                                List.of(
                                    "aarch64-unknown-linux-gnu (LP64, little-endian,"
                                        + " unsigned char)")))));
    assertEquals(
        "targets have different ABI fingerprints: aa for x86_64-unknown-linux-gnu (LP64,"
            + " little-endian); bb for aarch64-unknown-linux-gnu (LP64, little-endian,"
            + " unsigned char)",
        diverged.getMessage());
  }

  @Test
  void wasm32GeneratesRustOnly() throws Exception {
    String wasm = "wasm32-unknown-unknown";
    Path out = temp.resolve("wasm32");
    var full = run("generate", "examples/buffer.seam", "--out", out.toString(), "--target", wasm);
    assertEquals(2, full.code(), full.err());
    assertEquals(
        "myna: target wasm32-unknown-unknown requires generate --rust-only: the C header, Java,"
            + " Native Image and LLVM outputs support 64-bit targets only\n",
        full.err());
    assertFalse(Files.exists(out));
    var rust =
        run(
            "generate",
            "examples/buffer.seam",
            "--rust-only",
            "--out",
            out.toString(),
            "--target",
            wasm);
    assertEquals(0, rust.code(), rust.err());
    assertTrue(
        Files.readString(out.resolve("seam.rs"))
            .contains("assert!(core::mem::size_of::<*const ()>() == 4);"));
    assertFalse(Files.exists(out.resolve("seam.h")));
    assertFalse(Files.exists(out.resolve("seam.ll")));
    var valid = run("validate", "examples/buffer.seam", "--target", wasm);
    assertEquals(0, valid.code(), valid.err());
    assertEquals(rust.out().replace("generated ", "valid "), valid.out());
    // A 32-bit class never shares a fingerprint with a 64-bit one.
    var crossClass =
        run("validate", "examples/buffer.seam", "--targets", "x86_64-unknown-linux-gnu," + wasm);
    assertEquals(2, crossClass.code(), crossClass.err());
    assertTrue(crossClass.err().contains("different ABI fingerprints"), crossClass.err());
    assertTrue(
        crossClass.err().contains("wasm32-unknown-unknown (ILP32, little-endian)"),
        crossClass.err());
  }

  @Test
  void validationFailureDoesNotWrite() throws Exception {
    Path input = temp.resolve("bad.seam"), out = temp.resolve("out");
    Files.writeString(
        input, GeneratorTest.VALID.replace("access=read", "access=read readonly=true@heuristic"));
    assertEquals(2, run("generate", input.toString(), "--out", out.toString()).code());
    assertFalse(Files.exists(out));
    assertEquals(0, run("generate", input.toString(), "--out", out.toString(), "--relaxed").code());
    assertFalse(Files.readString(out.resolve("seam.ll")).contains("readonly"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"box", "become", "override", "priv", "typeof", "unsized", "gen"})
  void reservedRustKeywordsAreRejectedBeforeAnyOutput(String keyword) throws Exception {
    Path input = temp.resolve("reserved-" + keyword + ".seam");
    Path out = temp.resolve("out-" + keyword);
    Files.writeString(
        input,
        "module demo target=aarch64-apple-darwin\n"
            + "import "
            + keyword
            + " return=i64 error=no_failure\n"
            + "  param become type=u64\n"
            + "end\n");
    var validate = run("validate", input.toString());
    assertEquals(2, validate.code(), keyword);
    assertFalse(validate.out().contains("valid demo"), keyword);
    assertTrue(validate.err().contains("invalid or reserved identifier: " + keyword), keyword);
    assertEquals(2, run("generate", input.toString(), "--out", out.toString()).code(), keyword);
    assertFalse(Files.exists(out), keyword);
  }

  @Test
  void generatedMetadataIsNestedAndCannotEscapeTheOutputDirectory() throws Exception {
    Main.write(
        Map.of("META-INF/native-image/example/native-image.properties", "Args = test\n"), temp);
    assertEquals(
        "Args = test\n",
        Files.readString(temp.resolve("META-INF/native-image/example/native-image.properties")));
    assertThrows(
        IllegalArgumentException.class, () -> Main.write(Map.of("../escaped", "bad"), temp));
  }

  @Test
  void applyForwardsArgumentsWithoutShellExpansion() {
    var args =
        new String[] {
          "apply",
          "--contracts",
          "$(echo bad)",
          "--input",
          "input space.o",
          "--output",
          "out.o",
          "--llvm-tool",
          "fake tool"
        };
    var out = new PrintStream(new ByteArrayOutputStream());
    Main.CommandRunner success =
        (command, stream, errors) -> {
          assertEquals(
              List.of(
                  "fake tool",
                  "--contracts",
                  "$(echo bad)",
                  "--input",
                  "input space.o",
                  "--output",
                  "out.o"),
              command);
          return 0;
        };
    assertEquals(0, Main.run(args, out, out, success));
    assertEquals(2, Main.run(args, out, out, (c, o, e) -> 2));
    assertEquals(
        2,
        Main.run(
            args,
            out,
            out,
            (c, o, e) -> {
              throw new IOException("missing tool");
            }));
    try {
      assertEquals(
          130,
          Main.run(
              args,
              out,
              out,
              (c, o, e) -> {
                throw new InterruptedException();
              }));
      assertTrue(Thread.currentThread().isInterrupted());
    } finally {
      Thread.interrupted();
    }
  }

  @Test
  void verifyHardeningForwardsArgumentsAndExitCodes() {
    var args =
        new String[] {
          "verify-hardening",
          "--manifest",
          "out dir/lib.hardening.json",
          "lib one.a",
          "--require",
          "cet=shstk+ibt",
          "-starts-with-dash.o",
          "--bitcode-timeout",
          "5000",
          "--llvm-tool",
          "fake tool"
        };
    var out = new PrintStream(new ByteArrayOutputStream());
    var err = new PrintStream(new ByteArrayOutputStream());
    for (int code : new int[] {0, 1, 2}) {
      Main.CommandRunner runner =
          (command, stream, errors) -> {
            assertEquals(
                List.of(
                    "fake tool",
                    "verify-hardening",
                    "--require",
                    "cet=shstk+ibt",
                    "--manifest",
                    "out dir/lib.hardening.json",
                    "--bitcode-timeout",
                    "5000",
                    "--",
                    "lib one.a",
                    "-starts-with-dash.o"),
                command);
            // Failure lines stay on stderr, apart from the report.
            assertSame(out, stream);
            assertSame(err, errors);
            return code;
          };
      assertEquals(code, Main.run(args, out, err, runner));
    }
    Main.CommandRunner reportOnly =
        (command, stream, errors) -> {
          assertEquals(List.of("myna-llvm", "verify-hardening", "--", "a.o"), command);
          return 0;
        };
    assertEquals(0, Main.run(new String[] {"verify-hardening", "a.o"}, out, err, reportOnly));
  }

  @Test
  void helperStderrIsSeparateForVerifyHardeningAndMergedForApply() throws IOException {
    org.junit.jupiter.api.Assumptions.assumeTrue(Files.isExecutable(Path.of("/bin/sh")));
    Path tool = temp.resolve("tool");
    Files.writeString(tool, "#!/bin/sh\necho \"out $*\"\necho \"err $1\" >&2\nexit 1\n");
    assertTrue(tool.toFile().setExecutable(true));
    Result verify = run("verify-hardening", "--llvm-tool", tool.toString(), "lib.a");
    assertEquals(1, verify.code());
    assertEquals("out verify-hardening -- lib.a\n", verify.out());
    assertEquals("err verify-hardening\n", verify.err());
    Result apply =
        run(
            "apply",
            "--contracts",
            "seam.ll",
            "--input",
            "in.o",
            "--output",
            "out.o",
            "--llvm-tool",
            tool.toString());
    assertEquals(1, apply.code());
    assertTrue(apply.out().contains("out --contracts seam.ll"), apply.out());
    assertTrue(apply.out().contains("err --contracts"), apply.out());
    assertEquals("myna: LLVM contract application failed\n", apply.err());
  }

  @Test
  void verifyHardeningReportsAHelperDeathAsMalformedInput() throws IOException {
    org.junit.jupiter.api.Assumptions.assumeTrue(Files.isExecutable(Path.of("/bin/sh")));
    // A stand-in for a helper that crashes on hostile input: it dies by SIGILL after reporting.
    Path tool = temp.resolve("dying-tool");
    Files.writeString(tool, "#!/bin/sh\necho \"lib.a: partial\"\nkill -ILL $$\n");
    assertTrue(tool.toFile().setExecutable(true));
    Result verify = run("verify-hardening", "--llvm-tool", tool.toString(), "lib.a");
    assertEquals(2, verify.code());
    assertEquals("lib.a: partial\n", verify.out());
    assertEquals(
        "myna: verify-hardening helper "
            + tool
            + " ended with status 132 (killed by signal 4); the inputs are treated as malformed\n",
        verify.err());
    // Any status outside the helper's contract is malformed input, never a pass or a missing mark.
    var out = new PrintStream(new ByteArrayOutputStream());
    var err = new ByteArrayOutputStream();
    for (int code : new int[] {3, 127, 255, -1}) {
      Main.CommandRunner runner = (command, stream, errors) -> code;
      assertEquals(
          2, Main.run(new String[] {"verify-hardening", "a.o"}, out, new PrintStream(err), runner));
    }
    assertTrue(
        err.toString().contains("myna-llvm ended with status 3; the inputs"), err.toString());
    // apply keeps the helper's status as it is.
    Result apply =
        run(
            "apply",
            "--contracts",
            "seam.ll",
            "--input",
            "in.o",
            "--output",
            "out.o",
            "--llvm-tool",
            tool.toString());
    assertEquals(132, apply.code());
  }
}
