package mop.java.util;

import java.util.function.BiFunction;

import clojure.lang.IFn;

/** Wrapper to allow Clojure <code>IFn</code>s to be used as
 * Java <code>Function</code>.
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-16
 */

public final class IFnBiFunction implements BiFunction {

  private final IFn _f;

  /** Clojure <code>IFn</code> as a <code>java.util.Functionm</code>. */

  public final IFn f () { return _f; }

  //--------------------------------------------------------------------
  // Function
  //--------------------------------------------------------------------

  @Override
  public final Object apply (final Object x,
                             final Object y) {
    return f().invoke(x,y); }

  //--------------------------------------------------------------------
  // construction
  //--------------------------------------------------------------------

  private IFnBiFunction (final IFn f) { _f = f; }

  public static final IFnBiFunction wrap (final IFn f) {
    return new IFnBiFunction(f); }

  //--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------
