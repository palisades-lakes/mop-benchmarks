package mop.java.geometry.delaunay.cdsbw;

import java.util.Deque;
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
 * @version 2026-12-18
 */

public final class Face {

  private final TwoSimplex simplex;
  public final TwoSimplex simplex () { return simplex; }

  public final ZeroSimplex z0 () { return simplex.z0(); }
  public final ZeroSimplex z1 () { return simplex.z1(); }
  public final ZeroSimplex z2 () { return simplex.z2(); }

  private final TriangleR2 predicate;
  public final TriangleR2 predicate () { return predicate; }

  private final DirectedOneSimplex e01;
  public final DirectedOneSimplex e01 () { return e01; }

  private final DirectedOneSimplex e12;
  public final DirectedOneSimplex e12 () { return e12; }

  private final DirectedOneSimplex e20;
  public final DirectedOneSimplex e20 () { return e20; }

  private Face f10;
//  public final Face f10 () { return f10; }
  private Face f21;
//  public final Face f21 () { return f21; }
  private Face f02;
//  public final Face f02 () { return f02; }

  //--------------------------------------------------------------------

  public final void addNeighbor (final Face f) {
    if (null!=f) {
      final ZeroSimplex f0 = f.z0();
      final ZeroSimplex f1 = f.z1();
      final ZeroSimplex f2 = f.z2();
      final ZeroSimplex z0 = z0();
      final ZeroSimplex z1 = z1();
      final ZeroSimplex z2 = z2();
      // TODO: assert null==f10,etc.
      if (((z0==f1) && (z1 == f0))
        || ((z0==f2) && (z1 == f1))
        || ((z0==f0) && (z1 == f2))) { f10 = f; return; }
      if (((z1==f1) && (z2 == f0))
        || ((z1==f2) && (z2 == f1))
        || ((z1==f0) && (z2 == f2))) { f21 = f; return; }
      if (((z2==f1) && (z0 == f0))
        || ((z2==f2) && (z0 == f1))
        || ((z2==f0) && (z0 == f2))) { f02 = f; return; }
      throw new UnsupportedOperationException(
        f + " is not a neighbor of " + this); } }

  public final void f10 (final Face f) {
    f10 = f;
    if (null!=f) { f.addNeighbor(this); } }

  public final void f21 (final Face f) {
    f21 = f;
    if (null!=f) { f.addNeighbor(this); } }

  public final void f02 (final Face f) {
    f02 = f;
    if (null!=f) { f.addNeighbor(this); } }

  //--------------------------------------------------------------------

  public final void removeNeighbor (final Face f) {
    if (null!=f) {
      if (f==f10) { f10 = null; return; }
      if (f==f21) { f21 = null; return; }
      if (f==f02) { f02 = null; return; }
      throw new UnsupportedOperationException(
        f + " is not a neighbor of " + this); } }

  public final void removeFromNeighbors () {
    if (null!=f10) { f10.removeNeighbor(this); }
    if (null!=f21) { f21.removeNeighbor(this); }
    if (null!=f02) { f02.removeNeighbor(this); } }

  //--------------------------------------------------------------------

  public final void addFirstNeighbors (final Deque<Face> toVisit) {
    if (null!=f10) { toVisit.addFirst(f10); }
    if (null!=f21) { toVisit.addFirst(f21); }
    if (null!=f02) { toVisit.addFirst(f02); } }

  public final void addLastNeighbors (final Deque<Face> toVisit) {
    if (null!=f21) { toVisit.addLast(f21); }
    if (null!=f02) { toVisit.addLast(f02); }
    if (null!=f10) { toVisit.addLast(f10); } }

  //--------------------------------------------------------------------
  /** map a directed edge to the other vertex of its face,
   * if there is one.
   * <br>
   * could be in TwoSimplex.
   */

  public final ZeroSimplex
  oppositeVertex (final ZeroSimplex e0,
                  final ZeroSimplex e1) {
    // assuming e0->e1 is one of the edges of f,
    // so if e0 == f0, then e1 must == f1, and f2 is opposite, etc.
    final ZeroSimplex f0 = z0();
    final ZeroSimplex f1 = z1();
    final ZeroSimplex f2 = z2();
    if (e0 == f0) { return f2; }
    if (e0 == f1) { return f0; }
    if (e0 == f2) { return f1; }
    throw new UnsupportedOperationException(
      e0 + "->" + e1 + " not an edge of " + this); }

  //--------------------------------------------------------------------

  public final Face directionalNeighbor (final VectorD2 p) {
    final VectorD2 p1 = predicate.p1();
    final VectorD2 p2 = predicate.p2();
    if ((null!=f21) && (0 < predicate.orientation(p1, p, p2))) {
      return f21; }
    final VectorD2 p0 = predicate.p0();
    if ((null!=f02) && (0 < predicate.orientation(p2, p, p0))) {
      return f02; }
    if ((null!=f10) && (0 < predicate.orientation(p0, p, p1))) {
      return f10; }
    // possible face has no neighbor in direction of face,
    // and no neighbors at all
    // Frame-based methods produce non-convex results
    // Divide and conquer methods might produce unconnected partial
    // triangulations.
    throw new UnsupportedOperationException(
      this + " has no neighbors in the direction of " + p); }
//    return null; }

  //--------------------------------------------------------------------

  public final boolean inCircle (final VectorD2 p) {
    return (0 < predicate.inCircle(p)); }

  //--------------------------------------------------------------------
  // Object
  //--------------------------------------------------------------------

  @Override
  public final String toString () { return simplex().toString(); }

  @Override
  public final int hashCode () { return simplex().hashCode(); }

  public final boolean equals (final Face that) {
    return (this == that) || (simplex == that.simplex); }

  @Override
  public final boolean equals (final Object that) {
    return equals((Face) that); }

  //--------------------------------------------------------------------
  // construction
  //--------------------------------------------------------------------

  private Face (final TwoSimplex simplex,
                final TriangleR2 predicate) {
    this.simplex = simplex;
    this.predicate = predicate;
    final ZeroSimplex z0 = simplex.z0();
    final ZeroSimplex z1 = simplex.z1();
    final ZeroSimplex z2 = simplex.z2();
    this.e01 = DirectedOneSimplex.make(z0,z1);
    this.e12 = DirectedOneSimplex.make(z1,z2);
    this.e20 = DirectedOneSimplex.make(z2,z0);
  }

  public static final Face
  make (final TwoSimplex simplex,
        final BiFunction<
          TwoSimplex,
          Map<ZeroSimplex,VectorD2>,
          TriangleR2>
          predicateBuilder,
        final Map<ZeroSimplex,VectorD2> embedding) {

    final TriangleR2 predicate = predicateBuilder.apply(simplex, embedding);
    return new Face(simplex,predicate); }

  public static final Face
  make (final ZeroSimplex z0, final ZeroSimplex z1, final ZeroSimplex z2,
        final BiFunction<
          TwoSimplex,
          Map<ZeroSimplex,VectorD2>,
          TriangleR2>
          predicateBuilder,
        final Map<ZeroSimplex,VectorD2> embedding) {

    final TwoSimplex ts = TwoSimplex.make(z0,z1,z2);
    return make(ts,predicateBuilder,embedding); }

//--------------------------------------------------------------------
} // end class

//--------------------------------------------------------------------
