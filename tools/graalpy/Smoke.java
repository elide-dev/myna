// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.graalpy;

import com.oracle.graal.python.builtins.modules.cext.PythonCextBuiltinRegistry;
import com.oracle.graal.python.builtins.objects.cext.capi.CApiContext;
import com.oracle.graal.python.runtime.GilNode;
import com.oracle.graal.python.runtime.PythonContext;
import com.oracle.graal.python.test.interop.ElideNativeAffinity;
import java.nio.file.Files;
import java.nio.file.Path;
import org.graalvm.polyglot.Context;

/** Host for the C extension tests. Only pass trusted test scripts. */
public final class Smoke {
  private static long initializeCApi(Context context) {
    context.enter();
    try (var gil = GilNode.uncachedAcquire()) {
      var python = PythonContext.get(null);
      if (python.getCApiState() != PythonContext.CApiState.UNINITIALIZED)
        throw new AssertionError("C API already active");
      long start = System.nanoTime();
      CApiContext.ensureCapiWasLoaded("C API startup measurement");
      long elapsed = System.nanoTime() - start;
      if (python.getCApiState() != PythonContext.CApiState.INITIALIZED)
        throw new AssertionError("C API initialization failed");
      return elapsed;
    } finally {
      context.leave();
    }
  }

  private static CApiContext checkMappings(Context context, CApiContext previous) {
    context.enter();
    try (var gil = GilNode.uncachedAcquire()) {
      var api = PythonContext.get(null).getCApiContext();
      if (api == null || api == previous)
        throw new AssertionError("expected a fresh C API context");
      var registry = PythonCextBuiltinRegistry.builtins;
      for (int id = 0; id < registry.length; id++) {
        var builtin = registry[id];
        // The registry objects are shared. Require the active context's own forward and
        // reverse entries before a fresh lookup could populate a missing entry.
        long address = api.getClosurePointer(builtin);
        if (address == 0
            || address == -1
            || api.getClosureExecutable(address) != builtin
            || builtin.getNativePointer() != address
            || builtin.getNativePointer() != address
            || api.getClosureExecutable(address) != builtin)
          throw new AssertionError("incorrect C API mapping for " + id + " " + builtin.name());
        Backend.verifyAddress(id, address);
      }
      System.out.println("Checked " + registry.length + " builtin mappings");
      return api;
    } finally {
      context.leave();
    }
  }

  private static CApiContext exercise(String[] args, boolean isolated, CApiContext previous)
      throws Exception {
    Backend.bind();
    CApiContext checked;
    try (var context =
        Context.newBuilder("python")
            .allowExperimentalOptions(true)
            .option("python.EnableDebuggingBuiltins", "true")
            .option("python.IsolateNativeModules", Boolean.toString(isolated))
            .allowAllAccess(true)
            .arguments("python", args)
            .build()) {
      context.initialize("python");
      boolean measure = args.length == 1 && args[0].equals("--measure");
      if (measure) System.out.println("C API initialization (ns) " + initializeCApi(context));
      context.eval("python", "import _testcapi");
      Backend.verify();
      checked = checkMappings(context, previous);
      context.eval(
          "python",
          """
          assert _testcapi.getargs_i(123) == 123
          _testcapi.test_list_api()
          _testcapi.test_dict_iteration()
          import fcntl, os
          with open(os.devnull, 'rb') as stream:
              fd = stream.fileno()
              for arg in (fcntl.FD_CLOEXEC, (1 << 40) | fcntl.FD_CLOEXEC, (1 << 80) | fcntl.FD_CLOEXEC):
                  assert fcntl.fcntl(fd, fcntl.F_SETFD, arg) == 0
                  assert fcntl.fcntl(fd, fcntl.F_GETFD) & fcntl.FD_CLOEXEC
          print("GraalPy C API smoke passed")
          """);
      if (!measure && !isolated && args.length > 0)
        context.eval("python", Files.readString(Path.of(args[0])));
    }
    // Only a successful script and context close establish quiescence in this one-shot host.
    // On failure terminate the process without unbinding or attempting a second context.
    Backend.unbind();
    return checked;
  }

  public static void main(String[] args) throws Exception {
    if (args.length == 2 && args[0].equals("--affinity")) {
      Backend.bind();
      ElideNativeAffinity.main(new String[] {args[1]});
      Backend.verify();
      Backend.unbind();
      return;
    }
    boolean isolated = args.length == 1 && args[0].equals("--isolated-contexts");
    var first = exercise(args, isolated, null);
    if (isolated) exercise(args, true, first);
  }
}
