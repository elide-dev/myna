// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.backend;

import dev.elide.myna.model.Seam;
import dev.elide.myna.model.Seam.Module;
import java.util.stream.Collectors;

/** Automatically consumed when the generated META-INF tree accompanies compiled bindings. */
public final class NativeImageProperties implements Backend {
  public String filename(Module module) {
    return "META-INF/native-image/dev.elide.myna/"
        + module.javaPackageName()
        + "."
        + module.nativeClass()
        + "/native-image.properties";
  }

  // Keep this image-wide default identical across platforms sharing a binding JAR.
  // An explicit driver option after the class path can override it.
  static final String CODE_ALIGNMENT =
      "-H:+UnlockExperimentalVMOptions -H:CodeAlignment=64 -H:-UnlockExperimentalVMOptions";

  public String generate(Module module) {
    String args = "Args = " + CODE_ALIGNMENT + " ";
    String type = module.javaPackageName() + "." + module.nativeClass();
    var leaves =
        module.functions().stream().filter(f -> Seam.nativeLeaf(f) && !Seam.directCall(f)).toList();
    boolean hasLiterals = module.functions().stream().anyMatch(f -> f.callback() != null);
    String result =
        "# Myna binding ABI 2: preserve symbolic metadata / runtime-address separation.\n";
    String heapExports =
        module.functions().stream().anyMatch(f -> f.facts().containsKey("truffle_heap_max"))
            ? " --add-exports=org.graalvm.word/org.graalvm.word.impl=ALL-UNNAMED"
                  + " --add-exports=org.graalvm.nativeimage.guest.staging/com.oracle.svm.guest.staging.core.hub=ALL-UNNAMED"
            : "";
    boolean imports =
        module.functions().stream().anyMatch(f -> f.direction() == Seam.Direction.IMPORT);
    if (leaves.isEmpty() && imports)
      // The import addresses are CGlobalData symbols, as the leaves' are.
      return result
          + "JavaArgs ="
          + heapExports
          + " --add-exports=org.graalvm.nativeimage.guest.staging/com.oracle.svm.guest.staging.c=ALL-UNNAMED\n"
          + args
          + "--initialize-at-build-time="
          + type
          + ","
          + type
          + "$MynaSymbols"
          + (hasLiterals ? "," + type + "$Literals" : "")
          + truffle(module, " ")
          + "\n";
    if (leaves.isEmpty()) {
      if (!hasLiterals) {
        if (module.truffleConfig() != null) return result + truffle(module, args);
        if (module.functions().isEmpty() && module.callbacks().isEmpty()) return result;
        return result + "Args = " + CODE_ALIGNMENT + "\n";
      }
      return result
          + args
          + "--initialize-at-build-time="
          + type
          + "$Literals"
          + truffle(module, " ")
          + "\n";
    }
    return result
        + "JavaArgs ="
        + heapExports
        + " --add-exports=org.graalvm.nativeimage.guest.staging/com.oracle.svm.guest.staging.c=ALL-UNNAMED\n"
        + args
        + "--initialize-at-build-time="
        + type
        + ","
        + type
        + "$MynaSymbols"
        + (hasLiterals ? "," + type + "$Literals" : "")
        // Function-pointer interfaces declare only the invocation signature. Their runtime
        // implementations can be compiled by Truffle without initializing an address holder.
        + leaves.stream()
            .map(f -> "," + type + "$" + f.name() + "_Leaf")
            .collect(Collectors.joining())
        + " --initialize-at-run-time="
        + leaves.stream()
            .map(f -> type + "$" + f.name() + "_Binding")
            .collect(Collectors.joining(","))
        + truffle(module, " ")
        + "\n";
  }

  /**
   * Partial evaluation inlines only methods of build-time-initialized classes, so the cells (which
   * hold no addresses: the bindings they call keep theirs in run-time classes) initialize at build
   * time, like every Truffle node class. So do the enum name classes: their {@code TruffleString}s
   * are image-heap constants holding only text.
   */
  private static String truffle(Module module, String prefix) {
    if (module.truffleConfig() == null) return "";
    String type = module.javaPackageName() + "." + module.truffleClass();
    var cells = module.functions().stream().filter(f -> Seam.truffleCell(module, f)).toList();
    return prefix
        + "--initialize-at-build-time="
        + type
        + cells.stream()
            .map(f -> "," + type + "$" + f.name() + "_Cell")
            .collect(Collectors.joining())
        + module.callbacks().stream()
            .filter(Seam.Signature::truffleUpcall)
            .map(c ->
                "," + type + "$" + c.name() + "Upcall," + type + "$" + c.name() + "Upcall$Direct")
            .collect(Collectors.joining())
        + module.enums().stream()
            .map(e -> "," + type + "$" + e.name() + "Names")
            .collect(Collectors.joining())
        + (prefix.equals(" ") ? "" : "\n");
  }
}
