// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package com.oracle.graal.python.builtins.modules.cext;

import java.lang.invoke.MethodHandleInfo;
import java.lang.invoke.MethodHandles;

/** Build tool only. Read the same ID lookup and direct targets as GraalPy's FFM implementation. */
public final class RegistryProbe {
  public static void main(String[] args) {
    var registry = PythonCextBuiltinRegistry.builtins;
    var lookup = MethodHandles.lookup();
    for (int id = 0; id < registry.length; id++) {
      var target = lookup.revealDirect(PythonCextBuiltinRegistry.getMethodHandle(id));
      if (target.getReferenceKind() != MethodHandleInfo.REF_invokeStatic)
        throw new IllegalArgumentException("expected static builtin " + id);
      System.out.printf(
          "%d %s %s %s %s%n",
          id,
          registry[id].name(),
          target.getDeclaringClass().getName(),
          target.getName(),
          target.getMethodType().descriptorString());
    }
    if (PythonCextBuiltinRegistry.getMethodHandle(registry.length) != null)
      throw new IllegalArgumentException("builtin registry size mismatch");
  }
}
