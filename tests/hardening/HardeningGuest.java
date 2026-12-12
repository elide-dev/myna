// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package fixture.hardening;

import com.oracle.truffle.api.CallTarget;
import com.oracle.truffle.api.TruffleLanguage;
import com.oracle.truffle.api.frame.VirtualFrame;
import com.oracle.truffle.api.nodes.RootNode;
import java.lang.foreign.Arena;
import org.graalvm.polyglot.Context;

/** A minimal guest language whose one root is the target of the truffle-upcall shape. */
@TruffleLanguage.Registration(id = HardeningGuest.ID, name = "Hardening guest", version = "1")
public final class HardeningGuest extends TruffleLanguage<HardeningGuest.State> {
  static final String ID = "hardeningguest";
  static final ContextReference<State> CURRENT = ContextReference.create(HardeningGuest.class);
  private static final long SENTINEL = -1L;

  static final class State {
    final Env env;
    final CallTarget add;
    int calls;

    State(HardeningGuest language, Env env) {
      this.env = env;
      this.add = new AddRoot(language).getCallTarget();
    }
  }

  /** Guest code: counts its deliveries and returns the sum of its two arguments. */
  static final class AddRoot extends RootNode {
    AddRoot(HardeningGuest language) {
      super(language);
    }

    @Override
    public Object execute(VirtualFrame frame) {
      State state = CURRENT.get(this);
      state.calls++;
      Object[] arguments = frame.getArguments();
      return (Long) arguments[0] + (Long) arguments[1];
    }
  }

  @Override
  protected State createContext(Env env) {
    return new State(this, env);
  }

  /** Binds the guest root through the generated factory and lets native code call it once. */
  static long upcall(HardeningApiFFM.LibraryBinding binding, Arena arena) throws Throwable {
    try (Context context = Context.create(ID)) {
      context.initialize(ID);
      State state;
      context.enter();
      try {
        state = CURRENT.get(null);
      } finally {
        context.leave();
      }
      var target = HardeningApiTruffle.CombineUpcall.bind(state.env.getContext(), state.add, SENTINEL, arena);
      long result = binding.combine(target, 20, 22);
      if (state.calls != 1) throw new AssertionError("guest target ran " + state.calls + " times");
      return result;
    }
  }
}
