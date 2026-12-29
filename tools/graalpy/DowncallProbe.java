// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
import java.lang.classfile.ClassFile;
import java.lang.classfile.Instruction;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;
import java.lang.classfile.instruction.BranchInstruction;
import java.lang.classfile.instruction.ConstantInstruction;
import java.lang.classfile.instruction.FieldInstruction;
import java.lang.classfile.instruction.InvokeInstruction;
import java.lang.classfile.instruction.LoadInstruction;
import java.lang.classfile.instruction.StoreInstruction;
import java.lang.reflect.AccessFlag;
import java.util.List;
import java.util.jar.JarFile;

/** Check the exact primitive bridge emitted by GraalPy before substituting it in Native Image. */
final class DowncallProbe {
  private static void check(boolean expected, MethodModel method) {
    if (!expected) throw new IllegalArgumentException("Unexpected GraalPy downcall " + method);
  }

  private static void call(Instruction op, String owner, String name, MethodModel method) {
    check(
        op instanceof InvokeInstruction invoke
            && invoke.owner().asInternalName().equals(owner)
            && invoke.name().equalsString(name),
        method);
  }

  // The .19 primitive extension bridge has a virtual-thread affinity branch before invokeExact.
  private static int affinity(List<Instruction> ops, MethodModel method) {
    String context = "com/oracle/graal/python/runtime/PythonContext";
    call(ops.get(0), "java/lang/Thread", "currentThread", method);
    call(ops.get(1), "java/lang/Thread", "isVirtual", method);
    check(ops.get(2).opcode() == Opcode.IFEQ, method);
    check(ops.get(3).opcode() == Opcode.ACONST_NULL, method);
    call(ops.get(4), context, "get", method);
    call(ops.get(5), context, "hasNativeThreadAffinity", method);
    check(ops.get(6).opcode() == Opcode.IFEQ, method);
    check(ops.get(7).opcode() == Opcode.ACONST_NULL, method);
    call(ops.get(8), context, "get", method);
    int i = 9;
    int slot = 0;
    for (var param : method.methodTypeSymbol().parameterList()) {
      check(ops.get(i++) instanceof LoadInstruction load && load.slot() == slot, method);
      slot += List.of("J", "D").contains(param.descriptorString()) ? 2 : 1;
    }
    check(ops.get(i++).opcode() == Opcode.INVOKEDYNAMIC, method);
    call(ops.get(i++), context, "callOnNativeThread", method);
    String result = method.methodTypeSymbol().returnType().descriptorString();
    if (result.equals("V")) {
      check(ops.get(i++).opcode() == Opcode.POP, method);
      check(ops.get(i++).opcode() == Opcode.RETURN, method);
    } else {
      check(result.equals("J") || result.equals("I"), method);
      check(ops.get(i++).opcode() == Opcode.CHECKCAST, method);
      if (result.equals("J")) call(ops.get(i++), "java/lang/Long", "longValue", method);
      else call(ops.get(i++), "java/lang/Integer", "intValue", method);
      check(ops.get(i++).opcode() == (result.equals("J") ? Opcode.LRETURN : Opcode.IRETURN), method);
    }
    int direct = ops.subList(0, i).stream().mapToInt(Instruction::sizeInBytes).sum();
    for (int branch : List.of(2, 6)) {
      var target = ((BranchInstruction) ops.get(branch)).target();
      check(((java.lang.classfile.attribute.CodeAttribute) method.code().orElseThrow()).labelToBci(target) == direct, method);
    }
    return i;
  }

  private static boolean inspect(String owner, MethodModel method, int index, boolean extension) {
    if (method.code().isEmpty()) return false;
    var ops =
        method
            .code()
            .get()
            .elementStream()
            .filter(Instruction.class::isInstance)
            .map(Instruction.class::cast)
            .toList();
    if (ops.stream()
        .noneMatch(
            op -> op instanceof InvokeInstruction call && call.name().equalsString("invokeExact")))
      return false;

    String name = method.methodName().stringValue();
    String descriptor = method.methodType().stringValue();
    check(method.flags().has(AccessFlag.STATIC) == extension, method);
    check(descriptor.matches("\\([IJDF]*\\)[IJDFV]"), method);
    int i = 0;
    int slot = 0;
    int address = -1;
    if (extension) {
      check(descriptor.startsWith("(J") && name.startsWith("invoke"), method);
      i = affinity(ops, method);
    } else {
      // Keep the context-specific cache and the generated symbol's exact slot.
      check(ops.get(i++).opcode() == Opcode.ALOAD_0, method);
      check(
          ops.get(i++) instanceof ConstantInstruction c && c.constantValue().equals(index), method);
      check(
          ops.get(i++) instanceof ConstantInstruction c && c.constantValue().equals(name), method);
      check(
          ops.get(i++) instanceof InvokeInstruction lookup
              && lookup.name().equalsString("lookup")
              && lookup.type().equalsString("(ILjava/lang/String;)J"),
          method);
      address = ((StoreInstruction) ops.get(i++)).slot();
      slot = 1;
    }
    check(
        ops.get(i++) instanceof FieldInstruction f
            && f.opcode() == Opcode.GETSTATIC
            && f.name().stringValue().startsWith("NATIVE_METHOD_HANDLE_"),
        method);
    if (!extension) check(((LoadInstruction) ops.get(i++)).slot() == address, method);
    for (var param : method.methodTypeSymbol().parameterList()) {
      check(((LoadInstruction) ops.get(i++)).slot() == slot, method);
      slot += List.of("J", "D").contains(param.descriptorString()) ? 2 : 1;
    }
    String exact = extension ? descriptor : "(J" + descriptor.substring(1);
    check(
        ops.get(i++) instanceof InvokeInstruction call
            && call.name().equalsString("invokeExact")
            && call.owner().asInternalName().equals("java/lang/invoke/MethodHandle")
            && call.type().equalsString(exact),
        method);
    if (extension) {
      check(ops.size() == i + 1, method);
    } else {
      // The generated native library invokers catch Throwable only around invokeExact.
      if (descriptor.endsWith("V")) check(ops.get(i++).opcode() == Opcode.GOTO, method);
      else check(ops.get(i++).opcode().name().endsWith("RETURN"), method);
      check(
          ops.get(i++) instanceof StoreInstruction && ops.get(i++) instanceof LoadInstruction,
          method);
      check(
          ops.get(i++) instanceof InvokeInstruction call
              && call.name().equalsString("shouldNotReachHere"),
          method);
      check(ops.get(i++).opcode() == Opcode.ATHROW, method);
      if (descriptor.endsWith("V")) check(ops.get(i++).opcode() == Opcode.RETURN, method);
      check(ops.size() == i, method);
    }
    System.out.printf("%s %d %s %s%n", owner, extension ? -1 : index, name, descriptor);
    return true;
  }

  public static void main(String[] args) throws Exception {
    try (var jar = new JarFile(args[0])) {
      for (String owner :
          List.of(
              "builtins.objects.cext.capi.ExternalFunctionInvoker",
              "runtime.PosixNativeFunctionInvokerGen",
              "runtime.LZMANativeFunctionsGen",
              "runtime.ZlibNativeFunctionsGen",
              "runtime.Bz2NativeFunctionsGen")) {
        String path = "com/oracle/graal/python/" + owner.replace('.', '/') + ".class";
        var model = ClassFile.of().parse(jar.getInputStream(jar.getJarEntry(path)).readAllBytes());
        int count = 0;
        for (var method : model.methods()) {
          if (inspect(owner, method, count, owner.endsWith("ExternalFunctionInvoker"))) count++;
        }
        if (count == 0
            || count
                != model.fields().stream()
                    .filter(f -> f.fieldName().stringValue().startsWith("NATIVE_METHOD_HANDLE_"))
                    .count())
          throw new IllegalArgumentException("Unmatched GraalPy handles in " + owner);
      }
    }
  }
}
