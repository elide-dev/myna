// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.graalpy;

import com.oracle.graal.python.runtime.PythonContext;
import com.oracle.svm.core.annotate.Alias;
import com.oracle.svm.core.annotate.Substitute;
import com.oracle.svm.core.annotate.TargetClass;
import com.oracle.truffle.api.CompilerDirectives.TruffleBoundary;
import org.graalvm.nativeimage.c.function.CFunction;

/** Opt-in Native Image adapter. Keep GraalPy's context-local reverse pointer mapping. */
@TargetClass(
    className =
        "com.oracle.graal.python.builtins.modules.cext.PythonCextBuiltins$CApiBuiltinExecutable")
final class StaticBuiltins {
  @Alias private int id;

  @Substitute
  @TruffleBoundary
  public long getNativePointer() {
    var context = PythonContext.get(null);
    var api = context.getCApiContext();
    long address = api.getClosurePointer(this);
    if (address == -1) {
      context.ensureNativeContext();
      address = LinkedTable.address(id);
      if (address == 0) throw new IllegalStateException("Unknown GraalPy builtin ID " + id);
      api.setClosurePointer(null, this, address);
      LinkedTable.used = true;
    }
    return address;
  }
}

final class LinkedTable {
  static volatile boolean used;

  @CFunction("myna_capi_address")
  static native long address(int id);
}
