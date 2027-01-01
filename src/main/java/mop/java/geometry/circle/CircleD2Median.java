package mop.java.geometry.circle;

import java.util.Objects;

import mop.java.geometry.euclidean.VectorD2;
import mop.java.numbers.Doubles;

/** Class representing circles in
 * <code>R<sup>2</sup></code> that have <code>double</code> coordinates.
 * <br>
 * Circumradius is the median squared distance
 * from circumcenter to the vertices.
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2027-01-01
 */

public final record CircleD2Median(VectorD2 centerD2, double radius2D)
  implements CircleR2<Double,VectorD2> {

  public final boolean withinUlp (final CircleD2Median c,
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
  public final CircleD2 round () {
    // TODO: extend non-final CircleD2 and just return this?
    return new CircleD2(centerD2,radius2D); }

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

  public final boolean equals (final CircleD2Median that) {
    // Use Double.compare() to handle NaN
    return (centerD2.equals(that.centerD2) &&
      (0 == Double.compare(radius2D,that.radius2D))); }

  @Override
  public final boolean equals (final Object that) {
    return this.equals((CircleD2Median) that); }

  @Override
  public final String toString () { return toHexString(); }

  //--------------------------------------------------------------------
  // Class methods, avoid instantiating a circle...
  //--------------------------------------------------------------------

  public static final VectorD2 circumcenter (final VectorD2 p0,
                                             final VectorD2 p1,
                                             final VectorD2 p2) {
    final VectorD2 v10 = p1.subtract(p0);
    final VectorD2 v20 = p2.subtract(p0);

    final double d = 2*v10.wedge(v20);

    final double l210 = v10.l2norm2();
    final double l220 = v20.l2norm2();

    final VectorD2 x10 = new VectorD2(l210,v10.y());
    final VectorD2 x20 = new VectorD2(l220,v20.y());
    final double nx = x10.wedge(x20);

    final VectorD2 y10 = new VectorD2(l210,v10.x());
    final VectorD2 y20 = new VectorD2(l220,v20.x());
    final double ny = y20.wedge(y10);

    final VectorD2 dc = new VectorD2(nx/d,ny/d);
    return dc.add(p0); }

  //--------------------------------------------------------------------
  /** Median distance from center <code>c</code> to
   * vertices at <code>p0,p1,p2</code>.
   * Used to compute circumradius and circumcircle
   * given the circumcenter.
   * In that case, the 3 distances should be the same.
   */

  private static final double medianL2Dist2 (final VectorD2 p0,
                                             final VectorD2 p1,
                                             final VectorD2 p2,
                                             final VectorD2 c) {

    final double d20 = c.l2dist2(p0);
    if (Double.isNaN(d20)) { return Double.NaN; }
    final double d21 = c.l2dist2(p1);
    if (Double.isNaN(d21)) { return Double.NaN; }
    final double d22 = c.l2dist2(p2);
    if (Double.isNaN(d22)) { return Double.NaN; }

    if (d21<=d20) {
      if (d20<=d22) { return d20; }
      if (d22<=d21) { return d21; } }
    else {
      if (d21<=d22) { return d21; }
      if (d22<=d20) { return d20; } }
    return d22; }

  public static final double circumradius2 (final VectorD2 p0,
                                            final VectorD2 p1,
                                            final VectorD2 p2) {
    return medianL2Dist2(p0,p1,p2,circumcenter(p0,p1,p2)); }

  //--------------------------------------------------------------------

  public static final CircleD2Median circumcircle (final VectorD2 p0,
                                                   final VectorD2 p1,
                                                   final VectorD2 p2) {
    final VectorD2 c = circumcenter(p0,p1,p2);
    final double r2 = medianL2Dist2(p0,p1,p2,c);
    return new CircleD2Median(c, r2); }

  //--------------------------------------------------------------------
} // end class
//-------------------------------------------------------------------
