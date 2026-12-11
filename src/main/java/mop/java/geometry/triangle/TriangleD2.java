package mop.java.geometry.triangle;

import java.util.Map;

import mop.java.cmplx.TwoSimplex;
import mop.java.cmplx.ZeroSimplex;
import mop.java.geometry.euclidean.VectorD2;

/** Minimal triangle with VectorD2 vertices, nothing cached.
 *
 * @author palisades dot lakes at gmail dot com,
 * @version 2026-10-14
 */

public class TriangleD2 implements TriangleR2 {

  private final VectorD2 p0;
  private final VectorD2 p1;
  private final VectorD2 p2;

  @Override
  public final VectorD2 p0 () { return p0; }
  @Override
  public final VectorD2 p1 () { return p1; }
  @Override
  public final VectorD2 p2 () { return p2; }

  public VectorD2 v10 () { return p1().subtract(p0()); }
  public double v10Norm2 () { return v10().l2norm2(); }
  public VectorD2 v20 () { return p1().subtract(p0()); }
  public double v20Norm2 () { return v20().l2norm2(); }
  public double v20Xv10 () {  return v20().wedge(v10()); }

  public static final double EPSILON = 0x1.0p-53;

  //--------------------------------------------------------------------
  // orientation, etc.
  //--------------------------------------------------------------------

  private static double triArea (final VectorD2 a,
                                 final VectorD2 b,
                                 final VectorD2 c) {
    // TODO: cache difference vectors
    return b.subtract(a).wedge(c.subtract(a)); }

  //--------------------------------------------------------------------

  public static final double AREA_FACTOR =
    16 * 8 * (EPSILON * (3.0 + 16.0 * EPSILON));

  /** Shewchuk error bound A for twiceSignedArea. */
  public double twiceSignedAreaBound () {
    final double xy21 = Math.abs(v10().x() * v20().getY());
    final double xy12 = Math.abs(v20().x() * v10().getY());
    return AREA_FACTOR * (xy21 + xy12); }

  //--------------------------------------------------------------------

  public final boolean isOrientationRobust () {
    return Math.abs(twiceSignedArea()) > twiceSignedAreaBound(); }

  //--------------------------------------------------------------------

  @Override
  public double twiceSignedArea () {
    return triArea(p0(), p1(), p2()); }

  //--------------------------------------------------------------------
  // inCircle
  //--------------------------------------------------------------------

  public static final double INCIRCLE_FACTOR =
    (10.0 + 96.0 * EPSILON) * EPSILON;

  public final double inCircleBound (final VectorD2 p) {

    final VectorD2 p0 = p.subtract(p0());

    final double p2 = p0.l2norm2();
    final double b2 = v10Norm2();
    final double c2 = v20Norm2();

    final double xy21 = Math.abs(v10().x() * v20().y());
    final double xy12 = Math.abs(v20().x() * v10().y());
    final double xyp2 = Math.abs(p0.x() * v20().y());
    final double xy2p = Math.abs(v20().x() * p0.y());
    final double xy1p = Math.abs(v10().x() * p0.y());
    final double xyp1 = Math.abs(p0.x() * v10().y());
    return INCIRCLE_FACTOR *
      ((p2 * (xy21+xy12)) + (b2 * (xyp2+xy2p)) + (c2 * (xy1p+xyp1))); }

  //--------------------------------------------------------------------
  // TODO: bound above is incorrect for this calculation
  //  needs translation to p0 origin
  @Override
  public double inCircleDistance (final VectorD2 p) {

    final VectorD2 a = p0();
    final VectorD2 b = p1();
    final VectorD2 c = p2();

    return
      a.l2norm2()*triArea(b,c,p) - b.l2norm2()*triArea(a,c,p)
        + c.l2norm2()*triArea(a,b,p) - p.l2norm2()*triArea(a,b,c); }

  public final boolean inCircleRobust (final VectorD2 p) {
    return Math.abs(inCircleDistance(p)) > inCircleBound(p); }

  //--------------------------------------------------------------------
  // Object methods
  //--------------------------------------------------------------------
  // TODO: hashcode, equals

  @Override
  public final String toHexString () {
    return getClass().getSimpleName() + "[" +
      p0.toHexString() + ", " +
      p1.toHexString() + ", " +
      p2.toHexString() + "]"; }

  @Override
  public String toString () { return toHexString(); }

  @Override
  public String description () { return toString(); }

  //--------------------------------------------------------------------
  // construction
  //--------------------------------------------------------------------

  public TriangleD2 (final VectorD2 a,
                      final VectorD2 b,
                      final VectorD2 c)  {
    super();
    this.p0 = a; this.p1 = b; this.p2 = c; }

  public static TriangleR2 of (final VectorD2 a,
                               final VectorD2 b,
                               final VectorD2 c) {
    return new TriangleD2(a, b, c); }

  /** Convert other triangle classes. */

  public static TriangleR2 from (final TriangleR2 t) {
    return of(t.p0(), t.p1(), t.p2()); }

  public static TriangleR2 from (final TwoSimplex f,
                                       final Map<ZeroSimplex,VectorD2> e) {
    return of(e.get(f.z0()), e.get(f.z1()), e.get(f.z2())); }

//-------------------------------------------------------------------
} // end class
//-------------------------------------------------------------------
