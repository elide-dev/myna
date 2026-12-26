// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package fixture.capture;

import org.graalvm.nativeimage.StackValue;
import org.graalvm.nativeimage.c.type.CIntPointer;

public final class CaptureMain {
  public static void main(String[] args) {
    CIntPointer first = StackValue.get(CIntPointer.class);
    CIntPointer second = StackValue.get(CIntPointer.class);
    if (Probe.plusCaptured(41, (byte) 255, first) != 296) throw new AssertionError("leaf result");
    if (Probe.ratioCaptured(9.0, second) != 4.5) throw new AssertionError("transition result");
    if (Probe.plus(0, (byte) 1) != 1) throw new AssertionError("original binding");
    if (first.read() != 41 || second.read() != 891) throw new AssertionError("captured errno");
    Probe.signalErrorCaptured(first);
    if (first.read() != 1234 || second.read() != 891) throw new AssertionError("void result");
    System.out.println("capture OK");
  }
}
