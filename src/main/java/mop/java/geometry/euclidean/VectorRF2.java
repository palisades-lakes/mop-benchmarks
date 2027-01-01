package mop.java.geometry.euclidean;

import mop.java.numbers.RationalFloat;

/** Subset of <code>R<sup>2</sup></code>, with <code>RationalFloat</code>.
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-26
 */

public final record VectorRF2(RationalFloat x, RationalFloat y)
  implements VectorR2<RationalFloat> {

  public final RationalFloat getX () { return x; }
  public final RationalFloat getY () { return y; }

  @Override
  public final VectorRF2 add (final VectorR2<RationalFloat> v) {
    return new VectorRF2(x.add(v.getX()), y.add(v.getY())); }

  public final VectorRF2 add (final VectorD2 v) {
    return new VectorRF2(x.add(v.x()), y.add(v.y())); }

  @Override
  public final VectorRF2 subtract (final VectorR2<RationalFloat> v) {
    return new VectorRF2(x.subtract(v.getX()), y.subtract(v.getY())); }

  public final VectorRF2 subtract (final VectorD2 v) {
    return new VectorRF2(x.subtract(v.x()), y.subtract(v.y())); }

  public static final VectorRF2 dif (final VectorD2 v0,
                                     final VectorD2 v1) {
    return new VectorRF2(RationalFloat.subtract(v0.x(), v1.x()).reduce(),
                         RationalFloat.subtract(v0.y(), v1.y()).reduce()); }

  @Override
  public VectorRF2 scale (final RationalFloat a) {
    return new VectorRF2(a.multiply(x), a.multiply(y)); }

  @Override
  public final RationalFloat l2norm2 () {
    return RationalFloat.l2norm2(x,y); }

  @Override
  public final RationalFloat l2dist2 (final VectorR2<RationalFloat> p) {
    return subtract(p).l2norm2(); }

  public final RationalFloat l2dist2 (final VectorD2 p) {
    return subtract(p).l2norm2(); }

  @Override
  public final RationalFloat wedge (final VectorR2<RationalFloat> v) {
    return RationalFloat.wedge(x, y, v.getX(), v.getY()); }

  @Override
  public final VectorD2 round () {
    try {
      return new VectorD2(x.doubleValue(), y.doubleValue());
    }
    catch (final Throwable t) { System.err.println(this); throw t; }
  }

  @Override
  public final String toHexString () {
    return "(" + x.toHexString() + "," + y.toHexString() + ")"; }

  public static final VectorRF2 make (final VectorD2 p) {
    return new VectorRF2(RationalFloat.valueOf(p.x()),
                         RationalFloat.valueOf(p.y())); }

  //--------------------------------------------------------------------

  @Override
  public final String toString () { return toHexString(); }

  //--------------------------------------------------------------------
} // end class
//-------------------------------------------------------------------
