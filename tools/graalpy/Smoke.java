// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.graalpy;

import com.oracle.graal.python.builtins.objects.cext.capi.CApiContext;
import com.oracle.graal.python.runtime.GilNode;
import com.oracle.graal.python.runtime.PythonContext;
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

  public static void main(String[] args) throws Exception {
    Backend.bind();
    try (var context =
        Context.newBuilder("python")
            .allowExperimentalOptions(true)
            .option("python.EnableDebuggingBuiltins", "true")
            .allowAllAccess(true)
            .arguments("python", args)
            .build()) {
      context.initialize("python");
      boolean measure = args.length == 1 && args[0].equals("--measure");
      if (measure) System.out.println("C API initialization (ns) " + initializeCApi(context));
      context.eval("python", "import _testcapi");
      Backend.verify();
      context.eval(
          "python",
          """
          assert _testcapi.getargs_i(123) == 123
          _testcapi.test_list_api()
          _testcapi.test_dict_iteration()
          print("GraalPy C API smoke passed")
          """);
      if (!measure && args.length > 0) context.eval("python", Files.readString(Path.of(args[0])));
    } finally {
      Backend.unbind();
    }
  }
}
