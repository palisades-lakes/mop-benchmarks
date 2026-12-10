package mop.java.geometry.delaunay.cdsbw;

import java.util.Map;
import java.util.function.BiFunction;

import mop.java.cmplx.DirectedOneSimplex;
import mop.java.cmplx.TwoSimplex;
import mop.java.cmplx.ZeroSimplex;
import mop.java.geometry.euclidean.VectorD2;
import mop.java.geometry.triangle.TriangleR2;

/** Wrapper for <code>TwoSimplex</code>, replacing various
 * <code>Map<TwoSimplex,X</code> caches.
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-10
 */

public final class Face {

  private final TwoSimplex _simplex;
  public final TwoSimplex simplex () { return _simplex; }

  public final ZeroSimplex z0 () { return simplex().z0(); }
  public final ZeroSimplex z1 () { return simplex().z1(); }
  public final ZeroSimplex z2 () { return simplex().z2(); }

  // edges
  private final DirectedOneSimplex _e01;
  public final DirectedOneSimplex e01 () { return _e01; }
  private final DirectedOneSimplex _e12;
  public final DirectedOneSimplex e12 () { return _e12; }
  private final DirectedOneSimplex _e20;
  public final DirectedOneSimplex e20 () { return _e20; }

  // reversed edges
  private final DirectedOneSimplex _e10;
  public final DirectedOneSimplex e10 () { return _e10; }
  private final DirectedOneSimplex _e21;
  public final DirectedOneSimplex e21 () { return _e21; }
  private final DirectedOneSimplex _e02;
  public final DirectedOneSimplex e02 () { return _e02; }

  // lazy slot
  private TriangleR2 _predicate;
  public final TriangleR2 predicate (
    final BiFunction<TwoSimplex, Map<ZeroSimplex, VectorD2>, TriangleR2>
      builder,
    final Map<ZeroSimplex, VectorD2> embedding) {
    if (null == _predicate) {
      _predicate = builder.apply(simplex(),embedding); }
    return _predicate; }

  //--------------------------------------------------------------------
  // construction
  //--------------------------------------------------------------------

  private Face (final TwoSimplex simplex) {
    _simplex = simplex;
    final ZeroSimplex z0 = simplex.z0();
    final ZeroSimplex z1 = simplex.z1();
    final ZeroSimplex z2 = simplex.z2();
    _e01 = DirectedOneSimplex.make(z0,z1);
    _e12 = DirectedOneSimplex.make(z1,z2);
    _e20 = DirectedOneSimplex.make(z2,z0);
    _e10 = DirectedOneSimplex.make(z1,z0);
    _e21 = DirectedOneSimplex.make(z2,z1);
    _e02 = DirectedOneSimplex.make(z0,z2);
  }

  public static final Face make (final TwoSimplex simplex) {
    return new Face(simplex); }

//--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------
