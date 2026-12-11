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

public final record Face (TwoSimplex simplex,
                          DirectedOneSimplex e01,
                          DirectedOneSimplex e12,
                          DirectedOneSimplex e20,
                          DirectedOneSimplex e10,
                          DirectedOneSimplex e21,
                          DirectedOneSimplex e02,
                          TriangleR2 predicate) {

  public final ZeroSimplex z0 () { return simplex.z0(); }
  public final ZeroSimplex z1 () { return simplex.z1(); }
  public final ZeroSimplex z2 () { return simplex.z2(); }

  //--------------------------------------------------------------------
  // Object
  //--------------------------------------------------------------------

  @Override
  public final String toString () { return simplex().toString(); }

  @Override
  public final int hashCode () { return simplex().hashCode(); }

  public final boolean equals (final Face that) {
    return (this == that) || (simplex().equals(that.simplex())); }

  @Override
  public final boolean equals (final Object that) {
    return (this == that)
      || ((that instanceof Face)
      &&
      simplex().equals(((Face) that).simplex())); }

  //--------------------------------------------------------------------
  // construction
  //--------------------------------------------------------------------

  public static final Face make (final TwoSimplex simplex,
                                 final TriangleR2 predicate) {
    final ZeroSimplex z0 = simplex.z0();
    final ZeroSimplex z1 = simplex.z1();
    final ZeroSimplex z2 = simplex.z2();
    return new Face(simplex,
                    DirectedOneSimplex.make(z0,z1),
                    DirectedOneSimplex.make(z1,z2),
                    DirectedOneSimplex.make(z2,z0),
                    DirectedOneSimplex.make(z1,z0),
                    DirectedOneSimplex.make(z2,z1),
                    DirectedOneSimplex.make(z0,z2),
                    predicate); }

  public static final Face make (final TwoSimplex simplex,
                                 final BiFunction<TwoSimplex, Map<ZeroSimplex, VectorD2>,TriangleR2> builder,
                                 final Map<ZeroSimplex, VectorD2> embedding) {
    final TriangleR2 predicate = builder.apply(simplex, embedding);
    return make(simplex,predicate); }

  public static final Face make (final TwoSimplex simplex) {
    return make(simplex,null); }

//--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------
