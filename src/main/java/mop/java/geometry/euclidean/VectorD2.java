package mop.java.geometry.euclidean;

import java.util.Objects;

import mop.java.numbers.Doubles;

/** Class representing the subset of the elements of
 * <code>R<sup>2</sup></code> that have <code>double</code> coordinates.
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-20
 */

public final record VectorD2 (double x, double y)
  implements VectorR2<Double>, Comparable<VectorD2> {

  //--------------------------------------------------------------------

  public final VectorD2 add (final VectorD2 v) {
    return new VectorD2(x+v.x,y+v.y); }

  public final VectorD2 subtract (final VectorD2 v) {
    return new VectorD2(x-v.x,y-v.y); }

  public final double dL2norm2 () { return x*x + y*y; }

  public final double dL2dist2 (final VectorD2 p) {
    final double dx = x - p.x;
    final double dy = y - p.y;
    return dx*dx + dy*dy; }

  public final double wedge (final VectorD2 v) {
    return x*v.y - y*v.x; }

  /** Project <code>p</code> onto (the boundary of) <code>c</code>. */
  public final VectorD2 project (final VectorD2 c,
                                 final double r) {
    final VectorD2 v = subtract(c);
    final double l2 = Math.sqrt(dL2norm2());
    return v.scale(r/l2).add(c); }

  public final boolean withinUlp (final VectorD2 p,
                                  final double s) {
    return Doubles.withinUlp(x, p.x, s) && Doubles.withinUlp(y, p.y, s); }

  //--------------------------------------------------------------------
  // VectorR2<Double>
  //--------------------------------------------------------------------

  @Override
  public final Double getX () { return x; }
  @Override
  public final Double getY () { return y; }

  @Override
  public final VectorD2 add (final VectorR2<Double> v) {
    return new VectorD2(x+v.getX(),y+v.getY()); }

  @Override
  public final VectorD2 subtract (final VectorR2<Double> v) {
    return new VectorD2(x-v.getX(),y-v.getY()); }

  @Override
  public VectorD2 scale (final Double a) {
    return new VectorD2(a*x,a*y); }

  // TODO: more accurate fma version?
  @Override
  public final Double l2norm2 () { return dL2norm2(); }

  @Override
  public Double l2dist2 (final VectorR2<Double> p) {
    return dL2dist2((VectorD2) p); }

  // TODO: more accurate fma version?
  @Override
  public final Double wedge (final VectorR2<Double> v) {
    return x*v.getY() - y*v.getX(); }

  @Override
  public final VectorD2 round () { return this; }

  @Override
  public final String toHexString () {
    return "[" +
      Double.toHexString(x) + "," +
      Double.toHexString(y) + "]"; }

  //--------------------------------------------------------------------
  // Comparable
  //--------------------------------------------------------------------
  /** Lexicographic x,y */

  @Override
  public final int compareTo (final VectorD2 v) {
    final int c = Double.compare(x(),v.x());
    if (0 == c) { return Double.compare(y(),v.y()); }
    return c;  }

  //--------------------------------------------------------------------
  // Object
  //--------------------------------------------------------------------

  @Override
  public final int hashCode () {
    return Objects.hash(x(), y()); }

  @Override
  public final boolean equals (final Object that) {
    assert that instanceof VectorD2;
    final VectorD2 v = (VectorD2) that;
    // Use compare() to handle NaN
    return
      (0 == Double.compare(x(),v.x()))
        &&
        (0 == Double.compare(y(),v.y())); }

  @Override
  public final String toString () { return toHexString(); }

  //-------------------------------------------------------------------
} // end class
//-------------------------------------------------------------------
