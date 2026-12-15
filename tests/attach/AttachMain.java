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
    return Integer.compare(left.read(), right.read());
  }

  public static long checkArg(long value) {
    if (value < 0) throw new IllegalArgumentException();
    return value + 1;
  }

  public static void main(String[] args) {
    Isolate isolate = CurrentIsolate.getIsolate();
    if (check(1) != -1
        || Attached.bindMynaIsolate(isolate) != 1
        || Attached.bindMynaIsolate(isolate) != 0) throw new AssertionError("bind");
    int result = test(isolate);
    if (result != 0) throw new AssertionError(result);
    if (Attached.unbindMynaIsolate(isolate) != 1 || check(1) != -1)
      throw new AssertionError("unbind");
    System.out.println("attach OK");
  }
}
