package mop.java.util;

import java.util.function.Function;

import clojure.lang.IFn;

/** Wrapper to allow Clojure <code>IFn</code>s to be used as
 * Java <code>Function</code>.
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-16
 */

@SuppressWarnings("unused")
public final class IFnFunction implements Function {

  private final IFn _f;

  /** Clojure <code>IFn</code> as a <code>java.util.Functionm</code>. */

  public final IFn f () { return _f; }

  //--------------------------------------------------------------------
  // Function
  //--------------------------------------------------------------------

  @Override
  public final Object apply (final Object x) { return f().invoke(x); }

  //--------------------------------------------------------------------
  // construction
  //--------------------------------------------------------------------

  private IFnFunction (final IFn f) { _f = f; }

  public static final IFnFunction wrap (final IFn f) {
    return new IFnFunction(f); }

  //--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------
