// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package fixture.attach;

import org.graalvm.nativeimage.CurrentIsolate;
import org.graalvm.nativeimage.Isolate;
import org.graalvm.nativeimage.c.function.CFunction;
import org.graalvm.nativeimage.c.type.CIntPointer;

public final class AttachMain {
  @CFunction("test_attach")
  static native int test(Isolate isolate);

  @CFunction("check_arg")
  static native long check(long value);

  public static int compareInts(CIntPointer left, CIntPointer right) {
    // Re-enter through a second C export. Its return must leave the outer callback attached.
    var thread = CurrentIsolate.getCurrentThread();
    if (check(41) != 42 || !thread.equal(CurrentIsolate.getCurrentThread()))
      throw new AssertionError("nested attach");
    return Integer.compare(left.read(), right.read());
  }

  public static long checkArg(long value) {
    if (value < 0) throw new IllegalArgumentException();
    return value + 1;
  }

  public static byte narrow(double factor, byte delta) {
    return (byte) (factor * 2 + delta);
  }

  public static void main(String[] args) {
    Isolate isolate = CurrentIsolate.getIsolate();
    if (check(1) != Long.MIN_VALUE
        || Attached.bindMynaIsolate(isolate) != 1
        || Attached.bindMynaIsolate(isolate) != 0) throw new AssertionError("bind");
    int result = test(isolate);
    if (result != 0) throw new AssertionError(result);
    if (Attached.unbindMynaIsolate(isolate) != 1 || check(1) != Long.MIN_VALUE)
      throw new AssertionError("unbind");
    if (Attached.unbindMynaIsolate(isolate) != 0
        || Attached.bindMynaIsolate(isolate) != 1
        || check(2) != 3
        || Attached.unbindMynaIsolate(isolate) != 1) throw new AssertionError("rebind");
    System.out.println("attach OK");
  }
}
