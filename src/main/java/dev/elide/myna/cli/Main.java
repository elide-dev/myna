// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.cli;

import dev.elide.myna.Generator;
import dev.elide.myna.backend.DynamicCalls;
import dev.elide.myna.backend.JavaConstants;
import dev.elide.myna.backend.StaticJni;
import dev.elide.myna.frontend.Dsl;
import dev.elide.myna.model.Persisted;
import dev.elide.myna.model.PersistedLayout;
import dev.elide.myna.model.Seam;
import dev.elide.myna.model.Seam.Module;
import dev.elide.myna.model.SnapshotLayout;
import dev.elide.myna.serialize.Fingerprint;
import dev.elide.myna.validate.Validator;
import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.*;

public final class Main {
  private Main() {}

  private static final String HELP =
      """
      myna 0.30.0 — Native Image / Rust ABI generator
      Usage:
        myna generate INPUT.seam --out DIRECTORY [--target TRIPLE] [--relaxed] [--check] [--jni | --rust-only | --constants-only PACKAGE]
        myna validate INPUT.seam [--target TRIPLE | --targets TRIPLE,...] [--relaxed]
        myna apply --contracts seam.ll --input caller.o --output caller.seam.o [--llvm-tool PATH]
        myna verify-hardening [--require MARKS] [--manifest PATH] [--bitcode-timeout MS] [--llvm-tool PATH] INPUT...
        myna --help | --version
      apply rewrites LLVM 23 bitcode objects or archive members using myna-llvm.
      verify-hardening checks every member of ELF objects, archives and bitcode for MARKS
      (cet=shstk+ibt, cet=ibt, cet=shstk, pac-ret, bti or pac-ret+bti) using myna-llvm:
      exit 1 names each member lacking one, exit 2 means unsupported or malformed input,
      including a bitcode module that takes longer than MS to read (default 120000).
      --relaxed omits unapproved optimizer facts; unknown/contradictory contracts still fail.
      --check verifies generated files without modifying them.
      --targets fails unless every listed target shares one ABI fingerprint.
      --jni adds static JNI adapters for Substrate VM (link lib<module>_jni.a).
      """;

  public static void main(String[] args) {
    System.exit(run(args, System.out, System.err));
  }

  @FunctionalInterface
  public interface CommandRunner {
    /** Runs {@code command}; its stderr goes to {@code err}, merged into stdout when the same. */
    int run(List<String> command, PrintStream out, PrintStream err)
        throws IOException, InterruptedException;
  }

  public static int run(String[] args, PrintStream out, PrintStream err) {
    return run(args, out, err, Main::execute);
  }

  /**
   * Validates the seam for every target and requires one fingerprint, so a published
   * platform-neutral binding accepts each target's native library.
   */
  private static int validateTargets(
      Module module, List<String> targets, boolean strict, PrintStream out) {
    var byFingerprint = new TreeMap<String, List<String>>();
    for (String target : targets) {
      if (targets.indexOf(target) != targets.lastIndexOf(target))
        throw new IllegalArgumentException("duplicate target: " + target);
      Module retargeted = module.withTarget(target);
      var abi = new Fingerprint(retargeted);
      Validator.validate(retargeted, strict, abi);
      byFingerprint
          .computeIfAbsent(abi.value(), k -> new ArrayList<>())
          .add(target + " (" + Seam.targetAbi(target) + ")");
    }
    out.println("valid " + module.name() + " " + sharedFingerprint(byFingerprint));
    return 0;
  }

  /** The one fingerprint of {@code byFingerprint}, or a diagnostic naming each group. */
  public static String sharedFingerprint(SortedMap<String, List<String>> byFingerprint) {
    if (byFingerprint.size() != 1)
      throw new IllegalArgumentException(
          "targets have different ABI fingerprints: "
              + String.join(
                  "; ",
                  byFingerprint.entrySet().stream()
                      .map(e -> e.getKey() + " for " + String.join(", ", e.getValue()))
                      .toList()));
    return byFingerprint.firstKey();
  }

  public static int run(String[] args, PrintStream out, PrintStream err, CommandRunner runner) {
    try {
      if (args.length == 1 && args[0].equals("--version")) {
        out.println(Seam.VERSION);
        return 0;
      }
      if (args.length == 0 || (args.length == 1 && args[0].equals("--help"))) {
        out.print(HELP);
        return 0;
      }
      if (args[0].equals("apply")) return apply(args, out, err, runner);
      if (args[0].equals("verify-hardening")) return verifyHardening(args, out, err, runner);
      if (!args[0].equals("generate") && !args[0].equals("validate"))
        throw new IllegalArgumentException("unknown command: " + args[0]);
      if (args.length < 2) throw new IllegalArgumentException("missing INPUT.seam");
      Path input = Path.of(args[1]), destination = null;
      String target = null, constantsPackage = null;
      List<String> targets = null;
      boolean strict = true, check = false, jni = false, rustOnly = false;
      Set<String> seen = new HashSet<>();
      for (int i = 2; i < args.length; i++) {
        if (!seen.add(args[i])) throw new IllegalArgumentException("duplicate option: " + args[i]);
        switch (args[i]) {
          case "--out" -> {
            requireValue(args, i);
            destination = Path.of(args[++i]);
          }
          case "--target" -> {
            requireValue(args, i);
            target = args[++i];
          }
          case "--targets" -> {
            requireValue(args, i);
            targets = List.of(args[++i].split(",", -1));
          }
          case "--relaxed" -> strict = false;
          case "--check" -> check = true;
          case "--constants-only" -> {
            requireValue(args, i);
            constantsPackage = args[++i];
            if (!javax.lang.model.SourceVersion.isName(constantsPackage))
              throw new IllegalArgumentException("invalid Java package: " + constantsPackage);
          }
          case "--rust-only" -> rustOnly = true;
          case "--jni" -> jni = true;
          default -> throw new IllegalArgumentException("unknown option: " + args[i]);
        }
      }
      if (rustOnly && (jni || !args[0].equals("generate")))
        throw new IllegalArgumentException(
            "--rust-only requires generate and is incompatible with --jni");
      if (constantsPackage != null && (rustOnly || jni || !args[0].equals("generate")))
        throw new IllegalArgumentException(
            "--constants-only requires generate without --jni or --rust-only");
      String source = Files.readString(input);
      var dynamic = DynamicCalls.read(source, Optional.ofNullable(target));
      if (dynamic.isPresent()) {
        var calls = dynamic.get();
        if (rustOnly || constantsPackage != null || jni || targets != null)
          throw new IllegalArgumentException("dyncall requires a single target and Java output");
        if (args[0].equals("validate")) {
          if (check || destination != null)
            throw new IllegalArgumentException("validate does not accept --out/--check");
          out.println("valid " + calls.name() + " " + calls.fingerprint());
          return 0;
        }
        if (destination == null)
          throw new IllegalArgumentException("generate requires --out DIRECTORY");
        return emit(
            calls.generate(), destination, check, calls.name(), calls.fingerprint(), out, err);
      }
      Module module = Dsl.parse(input, source);
      if (args[0].equals("validate") && (destination != null || check || jni))
        throw new IllegalArgumentException("validate does not accept --out/--check/--jni");
      if (targets != null) {
        if (!args[0].equals("validate") || target != null)
          throw new IllegalArgumentException("--targets is a validate option without --target");
        return validateTargets(module, targets, strict, out);
      }
      if (target != null) module = module.withTarget(target);
      // One fingerprint and one validation per command: generate validates inside the generator,
      // except without --out, where the validation error still comes first.
      var abi = new Fingerprint(module);
      if (args[0].equals("validate")) {
        Validator.validate(module, strict, abi);
        out.println("valid " + module.name() + " " + abi.value());
        drafts(module, out);
        return 0;
      }
      if (destination == null) {
        Validator.validate(module, strict, abi);
        throw new IllegalArgumentException("generate requires --out DIRECTORY");
      }
      Map<String, String> outputs;
      if (constantsPackage != null) {
        Validator.validate(module, strict, abi);
        if (!JavaConstants.applies(module))
          throw new IllegalArgumentException("module declares no constants");
        var constants = new JavaConstants();
        outputs =
            Map.of(
                constantsPackage.replace('.', '/') + "/" + constants.filename(module),
                constants.generate(module, constantsPackage));
      } else {
        outputs = new TreeMap<>(Generator.generate(module, strict, abi, rustOnly));
      }
      String fingerprint = abi.value();
      if (jni) outputs.putAll(StaticJni.generate(module, abi));
      int status = emit(outputs, destination, check, module.name(), fingerprint, out, err);
      if (status != 0) return status;
      drafts(module, out);
      return 0;
    } catch (IllegalArgumentException | IOException e) {
      err.println("myna: " + e.getMessage());
      return 2;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      err.println("myna: interrupted");
      return 130;
    }
  }

  private static int emit(
      Map<String, String> outputs,
      Path destination,
      boolean check,
      String name,
      String fingerprint,
      PrintStream out,
      PrintStream err)
      throws IOException {
    if (check) {
      for (var item : outputs.entrySet()) {
        Path file = destination.resolve(item.getKey());
        if (!Files.isRegularFile(file) || !Files.readString(file).equals(item.getValue())) {
          err.println("generated artifact differs: " + file);
          return 1;
        }
      }
    } else write(outputs, destination);
    out.println((check ? "verified " : "generated ") + name + " " + fingerprint);
    return 0;
  }

  /**
   * Reports each {@code draft=true} format's layout fingerprint after the module line: the value
   * its {@code pinned=} takes once the layout is final.
   */
  static void drafts(Module module, PrintStream out) {
    for (PersistedLayout layout : PersistedLayout.of(module))
      for (Persisted.Format f : layout.formats)
        if (f.draft()) out.println("draft format " + f.name() + " pinned=" + layout.fingerprint(f));
    for (SnapshotLayout layout : SnapshotLayout.of(module))
      if (layout.snapshot.draft())
        out.println("draft snapshot " + layout.snapshot.name() + " pinned=" + layout.fingerprint());
  }

  public static void write(Map<String, String> outputs, Path destination) throws IOException {
    Files.createDirectories(destination);
    // Complete parsing and validation happens before entering this method. Replace files
    // atomically.
    for (var item : outputs.entrySet()) {
      Path target = destination.toAbsolutePath().resolve(item.getKey()).normalize();
      if (!target.startsWith(destination.toAbsolutePath().normalize()))
        throw new IllegalArgumentException("generated path escapes destination: " + item.getKey());
      Files.createDirectories(target.getParent());
      boolean posix = target.getFileSystem().supportedFileAttributeViews().contains("posix");
      Set<PosixFilePermission> existing = null;
      if (posix && Files.isRegularFile(target, LinkOption.NOFOLLOW_LINKS))
        existing = Files.getPosixFilePermissions(target);
      Path temporary =
          posix && existing == null
              ? Files.createTempFile(
                  target.getParent(),
                  ".myna-",
                  ".tmp",
                  PosixFilePermissions.asFileAttribute(
                      PosixFilePermissions.fromString("rw-rw-rw-")))
              : Files.createTempFile(target.getParent(), ".myna-", ".tmp");
      try {
        if (existing != null) {
          // Keep filesystem-specific access controls (including POSIX ACL entries) and the
          // owning group together with the mode. Give the writer access while staging content.
          Files.copy(
              target,
              temporary,
              StandardCopyOption.COPY_ATTRIBUTES,
              StandardCopyOption.REPLACE_EXISTING);
          Files.setPosixFilePermissions(temporary, PosixFilePermissions.fromString("rw-------"));
        }
        Files.writeString(temporary, item.getValue());
        if (existing != null) Files.setPosixFilePermissions(temporary, existing);
        try {
          Files.move(
              temporary,
              target,
              StandardCopyOption.ATOMIC_MOVE,
              StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
          Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
        }
      } finally {
        Files.deleteIfExists(temporary);
      }
    }
  }

  private static int apply(String[] args, PrintStream out, PrintStream err, CommandRunner runner)
      throws IOException, InterruptedException {
    Map<String, String> options = new HashMap<>();
    for (int i = 1; i < args.length; i += 2) {
      if (!Set.of("--contracts", "--input", "--output", "--llvm-tool").contains(args[i]))
        throw new IllegalArgumentException("unknown apply option: " + args[i]);
      requireValue(args, i);
      if (options.putIfAbsent(args[i], args[i + 1]) != null)
        throw new IllegalArgumentException("duplicate option: " + args[i]);
    }
    for (String required : List.of("--contracts", "--input", "--output"))
      if (!options.containsKey(required))
        throw new IllegalArgumentException("apply requires " + required);
    var command = new ArrayList<String>();
    command.add(options.getOrDefault("--llvm-tool", "myna-llvm"));
    for (String key : List.of("--contracts", "--input", "--output")) {
      command.add(key);
      command.add(options.get(key));
    }
    int code = runner.run(List.copyOf(command), out, out);
    if (code != 0) err.println("myna: LLVM contract application failed");
    return code;
  }

  /**
   * Forwards to {@code myna-llvm verify-hardening}, which prints one {@code myna:
   * <input>(<member>): missing <mark>} line per offending member on stderr and whose exit code (0,
   * 1 for a missing mark, 2 for unsupported or malformed input) is the command's. A helper that
   * dies by signal or ends with any other status exits 2.
   */
  private static int verifyHardening(
      String[] args, PrintStream out, PrintStream err, CommandRunner runner)
      throws IOException, InterruptedException {
    Map<String, String> options = new HashMap<>();
    var inputs = new ArrayList<String>();
    for (int i = 1; i < args.length; i++) {
      if (!args[i].startsWith("--")) {
        inputs.add(args[i]);
        continue;
      }
      if (!Set.of("--require", "--manifest", "--bitcode-timeout", "--llvm-tool").contains(args[i]))
        throw new IllegalArgumentException("unknown verify-hardening option: " + args[i]);
      requireValue(args, i);
      if (options.putIfAbsent(args[i], args[++i]) != null)
        throw new IllegalArgumentException("duplicate option: " + args[i - 1]);
    }
    if (inputs.isEmpty()) throw new IllegalArgumentException("verify-hardening requires an INPUT");
    var command = new ArrayList<String>();
    command.add(options.getOrDefault("--llvm-tool", "myna-llvm"));
    command.add("verify-hardening");
    for (String key : List.of("--require", "--manifest", "--bitcode-timeout")) {
      if (!options.containsKey(key)) continue;
      command.add(key);
      command.add(options.get(key));
    }
    // Inputs follow "--" so a file name never parses as a helper option.
    command.add("--");
    command.addAll(inputs);
    int code = runner.run(List.copyOf(command), out, err);
    if (code >= 0 && code <= 2) return code;
    // The helper recovers from a crash of LLVM's bitcode reader itself; anything that still kills
    // it, or any status outside its contract, is input it could not read: never a pass.
    err.println(
        "myna: verify-hardening helper "
            + command.get(0)
            + " ended with status "
            + code
            + (code > 128 && code < 160 ? " (killed by signal " + (code - 128) + ")" : "")
            + "; the inputs are treated as malformed");
    return 2;
  }

  private static int execute(List<String> command, PrintStream out, PrintStream err)
      throws IOException, InterruptedException {
    boolean merged = out == err;
    Process process = new ProcessBuilder(command).redirectErrorStream(merged).start();
    try {
      var failure = new IOException[1];
      // Drain stderr concurrently so a full pipe never blocks the helper while stdout is read.
      Thread errors =
          new Thread(() -> {
            try {
              process.getErrorStream().transferTo(err);
            } catch (IOException e) {
              failure[0] = e;
            }
          });
      if (!merged) errors.start();
      process.getInputStream().transferTo(out);
      if (!merged) errors.join();
      if (failure[0] != null) throw failure[0];
      return process.waitFor();
    } finally {
      if (process.isAlive()) process.destroyForcibly();
    }
  }

  private static void requireValue(String[] args, int i) {
    if (i + 1 == args.length || args[i + 1].startsWith("--"))
      throw new IllegalArgumentException("missing value for " + args[i]);
  }
}
