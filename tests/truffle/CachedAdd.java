// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package fixture.cells;

import com.oracle.truffle.api.dsl.Cached;
import com.oracle.truffle.api.dsl.Specialization;
import com.oracle.truffle.api.nodes.Node;

/** Consumer DSL node. Both specializations share one adopted cell per node. */
@com.oracle.truffle.api.dsl.GenerateInline(false)
abstract class CachedAdd extends Node {
  abstract int execute(Object value);

  @Specialization
  static int add(int value, @Cached.Shared("add") @Cached(neverDefault = true) CellApiTruffle.add_Cell cell) {
    return cell.executeInt(new Object[]{value, 1});
  }

  @Specialization
  static int add(long value, @Cached.Shared("add") @Cached(neverDefault = true) CellApiTruffle.add_Cell cell) {
    return cell.executeInt(new Object[]{value, 2});
  }
}
