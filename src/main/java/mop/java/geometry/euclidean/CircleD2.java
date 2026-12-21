package mop.java.geometry.euclidean;

import java.util.Objects;

/** Class representing circles in
 * <code>R<sup>2</sup></code> that have <code>double</code> coordinates.
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-20
 */

public final record CircleD2 (VectorD2 centerD2, double radius2D)
  implements CircleR2<Double,VectorD2> {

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

  //-------------------------------------------------------------------
} // end class
//-------------------------------------------------------------------
