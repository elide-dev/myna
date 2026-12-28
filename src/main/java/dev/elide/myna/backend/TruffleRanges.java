// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.backend;

import dev.elide.myna.model.Seam;
import java.util.ArrayList;
import java.util.List;

/** Heap input overloads for Native Image cells. The existing invoke retains the raw ABI. */
final class TruffleRanges {
  private TruffleRanges() {}

  static void generate(
      CallBorrows call, String bindings, List<String> raw, String result, StringBuilder out) {
    var f = call.function();
    var inputs =
        call.borrows().stream()
            .filter(b -> !b.held() && !b.batch() && !call.writable(b) && call.align(b) <= 1)
            .toList();
    if (inputs.isEmpty() || inputs.size() > 2 || call.batched()) return;
    var bound = f.facts().get("truffle_heap_max");
    var params = new ArrayList<String>();
    var paramNames = new ArrayList<String>();
    var ranges = new ArrayList<String>();
    var forwarded = new ArrayList<String>();
    var args = new ArrayList<String>();
    for (int i = 0; i < raw.size(); i++) {
      var p = f.parameters().get(i);
      // Keep heap arguments out of the namespace used by fully qualified SDK names.
      String n = (bound == null ? "" : "$") + p.name();
      var buffer = call.buffer(p);
      var length = call.length(p);
      if (buffer != null && inputs.contains(buffer)) {
        params.add("byte[] " + n + ", int " + n + "$offset, int " + n + "$length");
        paramNames.add(n);
        paramNames.add(n + "$offset");
        paramNames.add(n + "$length");
        ranges.add(n);
        forwarded.add(n + ", " + n + "$offset, " + n + "$length");
        args.add(
            bound == null
                ? n + "$borrow.address()"
                : "WordFactory.pointer(org.graalvm.word.impl.Word.objectToUntrackedPointer("
                    + n
                    + ").add($$base).add("
                    + n
                    + "$offset).rawValue())");
      } else if (length != null && inputs.contains(length)) {
        args.add((bound == null ? "" : "$") + length.parameter() + "$length");
      } else {
        String parameter = raw.get(i);
        params.add(parameter.substring(0, parameter.lastIndexOf(' ') + 1) + n);
        forwarded.add(n);
        paramNames.add(n);
        args.add(n);
      }
    }
    String signature = String.join(", ", params);
    out.append("        /** Checked read-only ranges, valid only for this call.");
    for (String pn : paramNames)
      out.append("\n         * @param ").append(pn).append(" the call or range argument");
    if (!result.equals("void")) out.append("\n         * @return the converted result");
    out.append("\n         */\n")
        .append(
            bound == null
                ? ""
                : "        @com.oracle.truffle.api.CompilerDirectives.TruffleBoundary\n")
        .append("        public static ")
        .append(result)
        .append(" invoke(")
        .append(signature)
        .append(") {\n");
    if (bound == null) {
      String indent = "            ";
      for (String n : ranges) {
        out.append(indent)
            .append("Borrow ")
            .append(n)
            .append("$borrow = Borrow.ofRange(")
            .append(n)
            .append(", ")
            .append(n)
            .append("$offset, ")
            .append(n)
            .append("$length);\n")
            .append(indent)
            .append("try {\n");
        indent += "    ";
      }
      out.append(indent)
          .append(result.equals("void") ? "" : "return ")
          .append("invoke(")
          .append(String.join(", ", args))
          .append(");\n");
      for (String n : ranges.reversed()) {
        indent = indent.substring(4);
        out.append(indent)
            .append("} finally {\n")
            .append(indent)
            .append("    ")
            .append(n)
            .append("$borrow.release();\n")
            .append(indent)
            .append("}\n");
      }
    } else {
      // No address exists until after both checks and all linkage. The AOT helper cannot be
      // inlined into interruptible code or be partially evaluated into a safepointing caller.
      for (String n : ranges)
        out.append("            java.util.Objects.checkFromIndexSize(")
            .append(n)
            .append("$offset, ")
            .append(n)
            .append("$length, ")
            .append(n)
            .append(".length);\n")
            .append("            java.util.Objects.checkIndex(")
            .append(n)
            .append("$length, ")
            .append(Long.parseLong(bound.value()) + 1)
            .append("L);\n");
      boolean direct = Seam.directCall(f);
      out.append("            return invokeHeap(")
          .append(direct ? "" : bindings + "." + f.name() + "LeafPointer(), ")
          .append(String.join(", ", forwarded))
          .append(");\n        }\n")
          .append(
              "        @com.oracle.svm.shared.Uninterruptible(reason = \"Borrow heap addresses for"
                  + " one bounded leaf\")\n")
          .append("        private static ")
          .append(result)
          .append(" invokeHeap(")
          .append(direct ? "" : bindings + "." + f.name() + "_Leaf $$leaf, ")
          .append(signature)
          .append(") {\n")
          .append(
              "            int $$base ="
                  + " com.oracle.svm.guest.staging.core.hub.LayoutEncoding.getArrayBaseOffsetAsInt(com.oracle.svm.guest.staging.core.hub.DynamicHub.fromClass(byte[].class).getLayoutEncoding());\n")
          .append("            return ")
          .append(direct ? bindings + "." + f.name() : "$$leaf.invoke")
          .append("(")
          .append(String.join(", ", args))
          .append(");\n");
    }
    out.append("        }\n");
  }
}
