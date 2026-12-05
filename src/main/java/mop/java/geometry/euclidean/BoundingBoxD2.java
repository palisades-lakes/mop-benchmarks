package mop.java.geometry.euclidean;

import java.util.Objects;

/** Axis parallel rectangle in <code>R<sup>2</sup></code> defined
 * by <code>double</code> coordinates.
 * A 2D interval closed on both ends.
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-04
 */

@SuppressWarnings("unused")
public final record BoundingBoxD2 (double xmin, double xmax,
                                   double ymin, double ymax) {

  // TODO: assert xmin<xmax? in constructor? or interpret as empty?

  public final double xmid () { return (xmax+xmin)*0.5; }
  public final double ymid () { return (ymax+ymin)*0.5; }
  public final double dx () { return xmax-xmin; }
  public final double dy () { return ymax-ymin; }

  //--------------------------------------------------------------------

  public final boolean contains (final VectorD2 p) {
    final double x = p.x();
    final double y = p.y();
    return (x >= xmin) && (x <= xmax) &&
           (y >= ymin) && (y <= ymax); }

  //--------------------------------------------------------------------
  /** Return a larger bounding box resulting by moving the bounds
   * outward by the given <code>fraction</code> of <code>dx</code>
   * and <code>dy</code>.
   */

  public final BoundingBoxD2 expand (final double fraction) {
    final double fdx = fraction*dx();
    final double fdy = fraction*dy();
    return new BoundingBoxD2(xmin-fdx,xmax+fdx,
                             ymin-fdy,ymax+fdy); }

  /** Move the bounds out using <code>Double.nextDown</code>
   * and <code>Double.nextUp</code>
   */
  public final BoundingBoxD2 nextLarger () {
     return new BoundingBoxD2(
       Math.nextDown(xmin), Math.nextUp(xmax),
       Math.nextDown(ymin), Math.nextUp(ymax)); }

  //--------------------------------------------------------------------
  // Object
  //--------------------------------------------------------------------

  @Override
  public final int hashCode () {
    return Objects.hash(xmin, xmax, ymin, ymax); }

  @Override
  public final boolean equals (final Object that) {
    assert that instanceof BoundingBoxD2;
    final BoundingBoxD2 v = (BoundingBoxD2) that;
    // Use compare() to handle NaN
    return
      (0 == Double.compare(xmin(),v.xmin())) &&
      (0 == Double.compare(xmax(),v.xmax())) &&
      (0 == Double.compare(ymin(),v.ymin())) &&
      (0 == Double.compare(ymax(),v.ymax())); }

  public final String toHexString () {
    return "[" +
      Double.toHexString(xmin) + "," + Double.toHexString(xmax)
      + "]x[" +
      Double.toHexString(ymin) + "," + Double.toHexString(ymax) + "]"; }

  @Override
  public final String toString () {
//    return toHexString(); }
    return "[" + xmin + "," + xmax
    + "]x[" + ymin + "," + ymax + "]"; }

  //-------------------------------------------------------------------
  // construction
  //-------------------------------------------------------------------

  public static final BoundingBoxD2
  bounds (final Iterable<VectorD2> points) {
    double xmin = Double.POSITIVE_INFINITY;
    double xmax = Double.NEGATIVE_INFINITY;
    double ymin = Double.POSITIVE_INFINITY;
    double ymax = Double.NEGATIVE_INFINITY;
    for (final VectorD2 p : points) {
      final double x = p.x();
      final double y = p.y();
      if (x < xmin)  { xmin = x; }
      if (x > xmax)  { xmax = x; }
      if (y < ymin)  { ymin = y; }
      if (y > ymax)  { ymax = y; } }
    return new BoundingBoxD2(xmin,xmax,ymin,ymax); }

  //-------------------------------------------------------------------
} // end class
//-------------------------------------------------------------------

