package mop.java.geometry.circle;

import java.util.Objects;

import mop.java.geometry.euclidean.VectorD2;
import mop.java.geometry.triangle.TriangleD2;
import mop.java.numbers.Doubles;

/** Class representing circles in
 * <code>R<sup>2</sup></code> that have <code>double</code> coordinates.
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-26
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

  // TODO: replace by calls to class methods in TriangleD2?
  private static final TriangleD2 TRIANGLE =
    new TriangleD2(new VectorD2(0,0),
                   new VectorD2(1,0),
                   new VectorD2(1,1));

  /** According to Shewchuk, the following is a
   * "a slightly more accurate formula" than looking at the distances
   * from the circumcenter to the vertices.
   * <p>
   * See <a href="https://people.eecs.berkeley.edu/~jrs/meshpapers/robnotes.pdf">
   * Section 3.11
   * <em>Circumcenters and Circumradii of Triangles and Tetrahedra</em>
   * in Jonathan Richard Shewchuk, 2026,
   * <b>Lecture Notes on Geometric Robustness</b></a>
   * <p>
   *   TODO: that Shewchuk uses un-squared distances and area,
   *    requiring sqrt, so this version might not be more accurate.
   * </p>
   */

  public static final double circumradius2 (final VectorD2 p0,
                                            final VectorD2 p1,
                                            final VectorD2 p2) {
    final double d012 = p0.l2dist2(p1);
    final double d122 = p1.l2dist2(p2);
    final double d202 = p2.l2dist2(p0);
    final double sa = TRIANGLE.twiceSignedArea(p0, p1, p2);
    final double a2 = sa*sa;
    return (d012*d122*d202) / (4*a2); }

  public static final CircleD2 circumcircle (final VectorD2 p0,
                                             final VectorD2 p1,
                                             final VectorD2 p2) {
    final VectorD2 c = circumcenter(p0,p1,p2);
    final double r2 = circumradius2(p0,p1,p2);
    return new CircleD2(c,r2); }

//  public static final double circumradius2 (final VectorD2 p0,
//                                            final VectorD2 p1,
//                                            final VectorD2 p2) {
//    final VectorD2 c = circumcenter(p0,p1,p2);
//    final double d20 = c.l2dist2(p0);
//    final double d21 = c.l2dist2(p1);
//    final double d22 = c.l2dist2(p2);
//    final double r2 = (d20+d21+d22)/3.0;
//    return r2; }

//  public static final CircleD2 circumcircle (final VectorD2 p0,
//                                             final VectorD2 p1,
//                                             final VectorD2 p2) {
//    final VectorD2 c = circumcenter(p0,p1,p2);
//    final double d20 = c.l2dist2(p0);
//    final double d21 = c.l2dist2(p1);
//    final double d22 = c.l2dist2(p2);
//    final double r2 = (d20+d21+d22)/3.0;
//    return new CircleD2(c,r2); }

  //-------------------------------------------------------------------
  } // end class
//-------------------------------------------------------------------
