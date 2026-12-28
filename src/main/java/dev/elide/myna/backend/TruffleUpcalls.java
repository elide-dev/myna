// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.backend;

import dev.elide.myna.model.Seam.*;
import dev.elide.myna.model.Seam.Module;
import java.util.*;

/** A receiver bound to a typed guest target, reached through FFM or an isolate-thread entry. */
final class TruffleUpcalls {
  private TruffleUpcalls() {}

  static void generate(Module m, Signature s, Set<String> imports, StringBuilder out) {
    imports.addAll(
        List.of(
            "dev.elide.myna.truffle.UpcallTarget",
            "com.oracle.truffle.api.CallTarget",
            "com.oracle.truffle.api.TruffleContext",
            "java.lang.foreign.Arena",
            "java.lang.foreign.MemorySegment",
            "org.graalvm.nativeimage.IsolateThread",
            "org.graalvm.nativeimage.ObjectHandle",
            "org.graalvm.nativeimage.ObjectHandles",
            "org.graalvm.nativeimage.c.function.CEntryPoint",
            "org.graalvm.nativeimage.c.function.CEntryPointLiteral",
            "org.graalvm.nativeimage.c.function.CFunctionPointer",
            "org.graalvm.polyglot.HostAccess"));
    boolean returns = s.returns() != Scalar.VOID;
    String carrier = Types.ffmCarrier(s.returns());
    String sentinel = returns ? ", " + carrier + " sentinel" : "";
    String passing = returns ? ", sentinel" : "";
    String ret = returns ? "return " : "";
    var ffi = new ArrayList<String>();
    var raw = new ArrayList<String>();
    var nativeTypes = new ArrayList<String>();
    var nativeParams = new ArrayList<String>();
    var nativeArgs = new ArrayList<String>();
    var guest = new ArrayList<String>();
    var names = new ArrayList<String>();
    var converted = new ArrayList<String>();
    var arguments = new HashMap<String, String>();
    var lengths = new HashSet<String>();
    for (int i = 0; i < s.parameters().size(); i++) {
      var p = s.parameters().get(i);
      arguments.put(
          p.name(), p.type() == Scalar.U32 ? "Integer.toUnsignedLong(a" + i + ")" : "a" + i);
      p.facts()
          .forEach((kind, fact) -> {
            if (!kind.equals("truffle_result") && !kind.equals("truffle_value"))
              lengths.add(fact.value());
          });
    }
    String output = "";
    boolean scoped = false;
    for (int i = 0; i < s.parameters().size(); i++) {
      var p = s.parameters().get(i);
      String arg = "a" + i;
      boolean pointer = p.type() instanceof Pointer;
      String type = pointer ? "long" : Types.ffmCarrier(p.type());
      String nativeType = pointer ? "org.graalvm.nativeimage.c.type.VoidPointer" : type;
      ffi.add(arg + (pointer ? ".address()" : ""));
      raw.add(type + " " + arg);
      nativeTypes.add(", " + nativeType + ".class");
      nativeParams.add(", " + nativeType + " " + arg);
      nativeArgs.add(arg + (pointer ? ".rawValue()" : ""));
      if (lengths.contains(p.name())) continue;
      String expression = Objects.requireNonNull(arguments.get(p.name()));
      if (p.type() == Scalar.U32) type = "long";
      if (!p.facts().isEmpty()) {
        imports.add("dev.elide.myna.truffle.UpcallValues");
        var fact = p.facts().entrySet().iterator().next();
        String kind = fact.getKey();
        if (kind.equals("truffle_result")) {
          output = arg;
          continue;
        }
        type =
            switch (kind) {
              case "truffle_text" -> "com.oracle.truffle.api.strings.TruffleString";
              case "truffle_bytes" -> "dev.elide.myna.truffle.UpcallBytes";
              case "truffle_values" -> "Object[]";
              default -> "Object";
            };
        boolean text = kind.equals("truffle_text");
        scoped |= !text;
        String extent =
            kind.equals("truffle_value") ? "" : ", " + arguments.get(fact.getValue().value());
        expression =
            "UpcallValues."
                + kind.substring("truffle_".length())
                + "("
                + arg
                + extent
                + (text ? "" : ", scope")
                + ")";
      }
      guest.add(type + " " + arg);
      names.add(arg);
      converted.add(expression);
    }
    String targetType = output.isEmpty() ? carrier : "Object";
    String args = String.join(", ", names);
    String invoke = "target.invoke(" + String.join(", ", converted) + ")";
    String expression =
        output.isEmpty()
            ? ret + invoke
            : "UpcallValues.write(" + output + ", " + invoke + ", arena)";
    String cast = returns ? "(" + carrier + ") " : "";
    String all = String.join(", ", argumentsFor(s));
    // A single array is one argument, never the backing array of the varargs call.
    String dispatch =
        guest.size() == 1 && guest.getFirst().startsWith("Object[] ") ? "(Object) " + args : args;
    var targetDoc = new StringBuilder();
    for (String n : names)
      targetDoc
          .append("\n             * @param ")
          .append(n)
          .append(" the coerced callback argument");
    if (!targetType.equals("void"))
      targetDoc.append("\n             * @return the callback result");
    targetDoc.append("\n             * @throws Throwable if the callback fails");
    String sentinelDoc =
        returns ? "\n         * @param sentinel the value returned when the callback throws" : "";
    var entryDoc = new StringBuilder();
    for (int i = 0; i < s.parameters().size(); i++)
      entryDoc
          .append("\n             * @param a")
          .append(i)
          .append(" the native callback argument");
    if (returns) entryDoc.append("\n             * @return the callback return value");
    out.append(
        """
            /** Truffle guest upcall adapter for callback {@code %1$s}. */
            public static final class %1$sUpcall {
                /** Guest callback target for {@code %1$s}. */
                @HostAccess.Optimized
                @FunctionalInterface
                public interface Target {
                    /** Invokes the guest callback.%4$s
                     */
                    %2$s invoke(%3$s) throws Throwable;
                }
                private final Target target;
                private final Arena arena;
                private final java.util.concurrent.atomic.AtomicReference<Throwable> failure = new java.util.concurrent.atomic.AtomicReference<>();
        """
            .formatted(s.name(), targetType, String.join(", ", guest), targetDoc));
    if (returns) out.append("        private final " + carrier + " sentinel;\n");
    out.append(
        """
                /** The caller owns the arena through the last callback and result copy.
                 * @param target the guest callback target%3$s
                 * @param arena the arena owning the upcall stub and result copies
                 */
                public %1$sUpcall(Target target%2$s, Arena arena) {
                    this.target = java.util.Objects.requireNonNull(target);
                    this.arena = java.util.Objects.requireNonNull(arena);
        """
            .formatted(s.name(), sentinel, sentinelDoc));
    if (returns) out.append("            this.sentinel = sentinel;\n");
    out.append(
        """
                }
                /** First failure since the last take, or null on success.
                 * @return the recorded failure, or {@code null}
                 */
                public Throwable takeFailure() { return failure.getAndSet(null); }
                private static %1$sUpcall adapt(UpcallTarget target%2$s, Arena arena) {
                    return new %1$sUpcall((%3$s) -> %4$starget.call(%13$s)%5$s, arena);
                }
                /** Creates an upcall receiver that enters {@code context} around each call.
                 * @param context the guest context to enter
                 * @param target the guest call target%14$s
                 * @param arena the arena owning the upcall stub
                 * @return the bound upcall receiver
                 */
                public static %1$sUpcall entering(TruffleContext context, CallTarget target%2$s, Arena arena) {
                    return adapt(UpcallTarget.entering(context, target)%5$s, arena);
                }
                /** Creates an upcall receiver for threads already entered in the guest context.
                 * @param target the guest call target%14$s
                 * @param arena the arena owning the upcall stub
                 * @return the bound upcall receiver
                 */
                public static %1$sUpcall entered(CallTarget target%2$s, Arena arena) {
                    return adapt(UpcallTarget.entered(target)%5$s, arena);
                }
                /** Creates an FFM upcall stub that enters {@code context} around each call.
                 * @param context the guest context to enter
                 * @param target the guest call target%14$s
                 * @param arena the arena owning the upcall stub
                 * @return the native upcall stub segment
                 */
                public static MemorySegment bind(TruffleContext context, CallTarget target%2$s, Arena arena) {
                    return entering(context, target%5$s, arena).stub();
                }
                /** Creates an FFM upcall stub for threads already entered in the guest context.
                 * @param target the guest call target%14$s
                 * @param arena the arena owning the upcall stub
                 * @return the native upcall stub segment
                 */
                public static MemorySegment bindEntered(CallTarget target%2$s, Arena arena) {
                    return entered(target%5$s, arena).stub();
                }
                /** Allocates an FFM upcall stub dispatching to this receiver.
                 * @return the native upcall stub segment
                 */
                public MemorySegment stub() {
                    return %6$s.%1$sUpcalls.createDirect((%7$s) -> invoke(%8$s)%5$s, arena);
                }
                private %9$s invoke(%10$s) {
                    try%11$s {
                        %12$s;
                    } catch (Throwable thrown) {
                        failure.compareAndSet(null, thrown);
        """
            .formatted(
                s.name(),
                sentinel,
                args,
                cast,
                passing,
                m.ffmClass(),
                all,
                String.join(", ", ffi),
                carrier,
                String.join(", ", raw),
                scoped ? " (Arena scope = Arena.ofConfined())" : "",
                expression,
                dispatch,
                sentinelDoc));
    if (returns) out.append("                return sentinel;\n");
    out.append(
        """
                    }
                }
                /** Native Image only. The producer passes its current thread and this registration's global handle. */
                public static final class Direct {
                    private Direct() {}
                    /** Hosted entry-point literal for direct Native Image callback dispatch. */
                    public static final CEntryPointLiteral<CFunctionPointer> ENTRY = CEntryPointLiteral.create(
                        Direct.class, "entry", IsolateThread.class, ObjectHandle.class%1$s);
                    /** Dispatches a Native Image callback entry to the registered upcall handle.
                     * @param thread the current isolate thread
                     * @param handle the global object handle of the {@link %4$sUpcall}%7$s
                     */
                    @CEntryPoint(include = CEntryPoint.NotIncludedAutomatically.class, publishAs = CEntryPoint.Publish.NotPublished)
                    public static %2$s entry(IsolateThread thread, ObjectHandle handle%3$s) {
                        %4$sUpcall receiver = ObjectHandles.getGlobal().get(handle);
                        %5$sreceiver.invoke(%6$s);
                    }
                }
            }
        """
            .formatted(
                String.join("", nativeTypes),
                carrier,
                String.join("", nativeParams),
                s.name(),
                ret,
                String.join(", ", nativeArgs),
                entryDoc));
  }

  private static List<String> argumentsFor(Signature s) {
    var names = new ArrayList<String>();
    for (int i = 0; i < s.parameters().size(); i++) names.add("a" + i);
    return names;
  }
}
