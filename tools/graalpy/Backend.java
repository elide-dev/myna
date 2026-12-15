// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.graalpy;

import com.oracle.graal.python.builtins.modules.cext.MynaCApi;
import org.graalvm.nativeimage.CurrentIsolate;
import org.graalvm.nativeimage.ImageInfo;

final class Backend {
  static void bind() {
    if (ImageInfo.inImageRuntimeCode()
        && MynaCApi.bindMynaIsolate(CurrentIsolate.getIsolate()) != 1)
      throw new IllegalStateException("GraalPy isolate already bound");
  }

  static void verify() {
    if (ImageInfo.inImageRuntimeCode() != LinkedTable.used)
      throw new AssertionError("wrong upcall backend");
  }

  static void unbind() {
    if (ImageInfo.inImageRuntimeCode()
        && MynaCApi.unbindMynaIsolate(CurrentIsolate.getIsolate()) != 1)
      throw new IllegalStateException("GraalPy isolate no longer bound");
  }
}
