package mop.java.geometry.circle;

import java.util.Objects;

import mop.java.geometry.euclidean.VectorD2;
import mop.java.geometry.euclidean.VectorRF2;
import mop.java.numbers.RationalFloat;

/** Class representing circles in <code>R<sup>2</sup></code> that have
 * <code>RationalFLoat</code> coordinates.
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-30
 */

public final record CircleRF2 (VectorRF2 center, RationalFloat radius2)
  implements CircleR2<RationalFloat,VectorRF2> {

  //--------------------------------------------------------------------
  // CircleR2<Double>
  //--------------------------------------------------------------------

  @Override
  public final VectorD2 centerD2 () { return center.round(); }

  @Override
  public final double radius2D () { return radius2.doubleValue(); }

  @Override
  public final boolean outside (final VectorRF2 p) {
    return 0 < center.l2dist2(p).compareTo(radius2); }

  @Override
  public final CircleD2 round () {
    return new CircleD2(centerD2(),radius2D()); }

  @Override
  public final String toHexString () {
    return "(" +
      center.toHexString() + "," +
      radius2.toHexString() + ")"; }

  //--------------------------------------------------------------------
  // Object
  //--------------------------------------------------------------------

  @Override
  public final int hashCode () {
    return Objects.hash(center, radius2); }

  public final boolean equals (final CircleRF2 that) {
    // Use compareTo() to handle NaN
    return (center.equals(that.center) &&
      (0 == radius2.compareTo(that.radius2))); }

  @Override
  public final boolean equals (final Object that) {
    return this.equals((CircleRF2) that); }

  @Override
  public final String toString () { return toHexString(); }

  /** Compute the circumcircle of the triangle, starting
   * from points specified with <code>double</code> coordinates
   * and returning a circle also specified with <code>deouble</code>
   * coordinates.
   * Intermediate calculation may be done with more accurate numbers.
   * <p>
   * See <a href="https://people.eecs.berkeley.edu/~jrs/meshpapers/robnotes.pdf">
   *   Jonathan Richard Shewchuk, 2026,
   *   <i>Lecture Notes on Geometric Robustness</i></a>
   */

  public static final VectorRF2 circumcenter (final VectorD2 p0,
                                              final VectorD2 p1,
                                              final VectorD2 p2) {
    final VectorRF2 v10 = VectorRF2.dif(p1, p0);
    final VectorRF2 v20 = VectorRF2.dif(p2, p0);
    // multiply by 2.
    final RationalFloat d = v10.wedge(v20).shift(1);

    final RationalFloat l210 = v10.l2norm2();
    final RationalFloat l220 = v20.l2norm2();

    final VectorRF2 x10 = new VectorRF2(l210,v10.y());
    final VectorRF2 x20 = new VectorRF2(l220,v20.y());
    final RationalFloat nx = x10.wedge(x20);

    final VectorRF2 y10 = new VectorRF2(l210,v10.x());
    final VectorRF2 y20 = new VectorRF2(l220,v20.x());
    final RationalFloat ny = y20.wedge(y10);

    final VectorRF2 dc = new VectorRF2(nx.divide(d), ny.divide(d));
    return dc.add(p0); }

  /** Squared distance from center <code>c</code> to
   * vertices at <code>p0,p1,p2</code>.
   * Used to compute circumradius and circumcircle
   * given the circumcenter.
   * In that case, the 3 distances should be the same.
   */

  private static final RationalFloat circumradius2 (final VectorD2 p0,
                                                    final VectorD2 p1,
                                                    final VectorD2 p2,
                                                    final VectorRF2 c) {
    // reduce should happen in equals testing, if not before
//    final RationalFloat d20 = c.l2dist2(p0).reduce();
//    final RationalFloat d21 = c.l2dist2(p1).reduce();
//    final RationalFloat d22 = c.l2dist2(p2).reduce();
    final RationalFloat d20 = c.l2dist2(p0);
    final RationalFloat d21 = c.l2dist2(p1);
    final RationalFloat d22 = c.l2dist2(p2);
    assert
      d20.equals(d21) :
      "\n20: " + d20.toHexString()
        + "\n21: " + d21.toHexString();
    assert
      d20.equals(d22) :
      "\nd20: " + d20.toHexString()
        + "\nd22: " + d22.toHexString();
    return d20; }

  /** Compute the circumcircle of the triangle, starting
   * from points specified with <code>double</code> coordinates
   * and returning a circle also specified with <code>deouble</code>
   * coordinates.
   * <br>
   * Intermediate calculation may be done with more accurate numbers.
   * <br>
   * Compute circumradius as median rounded squared distance to
   * vertices.
   * <p>
   * See <a href="https://people.eecs.berkeley.edu/~jrs/meshpapers/robnotes.pdf">
   *   Jonathan Richard Shewchuk, 1999,
   *   <i>Lecture Notes on Geometric Robustness</i></a>
   */

  public static final CircleRF2 circumcircle (final VectorD2 p0,
                                              final VectorD2 p1,
                                              final VectorD2 p2) {
    final VectorRF2 c = circumcenter(p0,p1,p2);
    final RationalFloat r2 = circumradius2(p0,p1,p2,c);
    return new CircleRF2(c, r2); }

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

  public static final RationalFloat circumradius2 (final VectorD2 p0,
                                                   final VectorD2 p1,
                                                   final VectorD2 p2) {
    return circumradius2(p0,p1,p2,circumcenter(p0,p1,p2)); }

  //-------------------------------------------------------------------
} // end class
//-------------------------------------------------------------------
