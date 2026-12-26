// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
import java.lang.classfile.ClassFile;
import java.lang.classfile.Instruction;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;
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
