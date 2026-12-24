package mop.java.geometry.circle;

import java.util.Objects;

import mop.java.geometry.euclidean.VectorD2;
import mop.java.numbers.Doubles;

/** Class representing circles in
 * <code>R<sup>2</sup></code> that have <code>double</code> coordinates.
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-23
 */

public final record CircleD2 (VectorD2 centerD2, double radius2D)
  implements CircleR2<Double,VectorD2> {

  public final boolean withinUlp (final CircleD2 c,
                                  final double s) {
    return centerD2.withinUlp(c.centerD2,s) &&
      Doubles.withinUlp(radius2D, c.radius2D, s); }

  //--------------------------------------------------------------------
  // CircleR2<Double>
  //--------------------------------------------------------------------

  @Override
  public final VectorD2 center () { return centerD2; }

  @Override
  public final Double radius2 () { return radius2D; }

  @Override
  public final boolean outside (final VectorD2 p) {
    return centerD2.l2dist2(p) > radius2D; }

  @Override
  public final CircleD2 round () { return this; }

  @Override
  public final String toHexString () {
    return "(" +
      centerD2.toHexString() + "," +
      Double.toHexString(radius2D) + ")"; }

  //--------------------------------------------------------------------
  // Object
  //--------------------------------------------------------------------

  @Override
  public final int hashCode () {
    return Objects.hash(centerD2, radius2D); }

  public final boolean equals (final CircleD2 that) {
    // Use Double.compare() to handle NaN
    return (centerD2.equals(that.centerD2) &&
      (0 == Double.compare(radius2D,that.radius2D))); }

  @Override
  public final boolean equals (final Object that) {
    return this.equals((CircleD2) that); }

  @Override
  public final String toString () { return toHexString(); }

  /** Compute the circumcenter of the triangle, starting
   * from points specified with <code>double</code> coordinates
   * and returning a circle also specified with <code>deouble</code>
   * coordinates.
   * Intermediate calculation may be done with more accurate numbers.
   * <p>
   * See <a href="https://people.eecs.berkeley.edu/~jrs/meshpapers/robnotes.pdf">
   *   Jonathan Richard Shewchuk, 1999,
   *   <i>Lecture Notes on Geometric Robustness</i></a>
   */
  public static final VectorD2 circumcenter (final VectorD2 p0,
                                             final VectorD2 p1,
                                             final VectorD2 p2) {
//    System.out.println(p0 + ", " + p1 + ", " + p2);
    final VectorD2 v10 = p1.subtract(p0);
    final VectorD2 v20 = p2.subtract(p0);
//    System.out.println(v10 + ", " + v20);

    final double d = 2*v10.wedge(v20);
//    System.out.println("d: " + d);

    final double l210 = v10.l2norm2();
    final double l220 = v20.l2norm2();
    final VectorD2 x10 = new VectorD2(l210,v10.y());
    final VectorD2 x20 = new VectorD2(l220,v20.y());
    final double nx = x10.wedge(x20);
    final VectorD2 y10 = new VectorD2(l210,v10.x());
    final VectorD2 y20 = new VectorD2(l220,v20.x());
    final double ny = y20.wedge(y10);
    final VectorD2 dc = new VectorD2(nx/d,ny/d);
    return p0.add(dc); }

  /** Compute the circumcircle of the triangle, starting
   * from points specified with <code>double</code> coordinates
   * and returning a circle also specified with <code>deouble</code>
   * coordinates.
   * Intermediate calculation may be done with more accurate numbers.
   * <p>
   * See <a href="https://people.eecs.berkeley.edu/~jrs/meshpapers/robnotes.pdf">
   *   Jonathan Richard Shewchuk, 1999,
   *   <i>Lecture Notes on Geometric Robustness</i></a>
   */
  public static final CircleD2 circumcircle (final VectorD2 p0,
                                             final VectorD2 p1,
                                             final VectorD2 p2) {

    final VectorD2 c = circumcenter(p0,p1,p2);
    // Averaged radius is within 2 ulp of JTS,
    // individual vertex distance 3 ulp
    // for the cases in CircumcircleTest.
    final double r2 = (c.l2dist2(p0) + c.l2dist2(p1) + c.l2dist2(p2))/3;
    return new CircleD2(c,r2); }

  //-------------------------------------------------------------------
} // end class
//-------------------------------------------------------------------
