// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.graalpy;

import com.oracle.svm.core.annotate.AnnotateOriginal;
import com.oracle.svm.core.annotate.TargetClass;
import com.oracle.truffle.api.CompilerDirectives.TruffleBoundary;
import java.math.BigDecimal;
import java.math.BigInteger;

/** GraalPy .7's fcntl calls Number.intValue(), making both slow paths reachable during analysis. */
final class FcntlBoundary {
  @TargetClass(BigInteger.class)
  static final class IntegerConversion {
    @AnnotateOriginal
    @TruffleBoundary
    public native int intValue();
  }

  @TargetClass(BigDecimal.class)
  static final class DecimalConversion {
    @AnnotateOriginal
    @TruffleBoundary
    public native int intValue();
  }
}
