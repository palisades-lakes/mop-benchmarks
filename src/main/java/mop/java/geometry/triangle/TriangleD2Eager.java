package mop.java.geometry.triangle;

import java.util.Map;

import mop.java.cmplx.TwoSimplex;
import mop.java.cmplx.ZeroSimplex;
import mop.java.geometry.euclidean.VectorD2;

/** Triangle with VectorD2 vertices, precomputing reusable values.
 *
 * @author palisades dot lakes at gmail dot com,
 * @version 2026-12-18
 */

public final record TriangleD2Eager (VectorD2 p0,
                                     VectorD2 p1,
                                     VectorD2 p2,
                                     // precomputed vector result
                                     // of translating vertices to origin,
                                     // and related quantities
                                     VectorD2 v10,
                                     VectorD2 v20,
                                     double v10Norm2,
                                     double v20Norm2,
                                     double v20Xv10)
  implements TriangleR2 {

  //--------------------------------------------------------------------
  private static final double EPSILON = 0x1.0p-53;

  private static final double AREA_FACTOR =
    16 * 8 * (EPSILON * (3.0 + 16.0 * EPSILON));

  /** Shewchuk error bound A for twiceSignedArea. */
  public double twiceSignedAreaBound (final VectorD2 p0,
                                      final VectorD2 p1,
                                      final VectorD2 p2) {
    final VectorD2 v10 = p1.subtract(p0);
    final VectorD2 v20 = p2.subtract(p0);
    final double xy21 = Math.abs(v10.x() * v20.getY());
    final double xy12 = Math.abs(v20.x() * v10.getY());
    return AREA_FACTOR * (xy21 + xy12); }

  /** Shewchuk error bound A for twiceSignedArea. */
  public double twiceSignedAreaBound () {
    final double xy21 = Math.abs(v10().x() * v20().getY());
    final double xy12 = Math.abs(v20().x() * v10().getY());
    return AREA_FACTOR * (xy21 + xy12); }

  //--------------------------------------------------------------------

  @Override
  public final boolean signedAreaExact () { return false; }

  @Override
  public double twiceSignedArea (final VectorD2 p0,
                                 final VectorD2 p1,
                                 final VectorD2 p2) {
    return p1.subtract(p0).wedge(p2.subtract(p0)); }

  @Override
  public final double twiceSignedArea () { return -v20Xv10; }

  @Override
  public final boolean isOrientationRobust (final VectorD2 p0,
                                            final VectorD2 p1,
                                            final VectorD2 p2) {
    return Math.abs(twiceSignedArea(p0,p1,p2))
      > twiceSignedAreaBound(p0,p1,p2); }

  @Override
  public final boolean isOrientationRobust () {
    return Math.abs(twiceSignedArea()) > twiceSignedAreaBound(); }

  //--------------------------------------------------------------------

  private static final double dot (final double x0,
                                   final double y0,
                                   final double z0,
                                   final double x1,
                                   final double y1,
                                   final double z1) {
    return x0*x1 + y0*y1 + z0*z1; }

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

  @Override
  public final boolean inCircleRobust (final VectorD2 p,
                                      final double icd) {
    return Math.abs(icd) > inCircleBound(p); }

  //--------------------------------------------------------------------

  @Override
  public final boolean inCircleDistanceExact () { return false; }

  @Override
  public final double inCircleDistance (final VectorD2 p) {

    final VectorD2 vp0 = p.subtract(p0);

    return dot(vp0.dL2norm2(), v10Norm2, v20Norm2,
               v20Xv10, vp0.wedge(v20), v10.wedge(vp0)); }

  //--------------------------------------------------------------------
  // construction
  //--------------------------------------------------------------------

  public static final TriangleR2 of (final VectorD2 p0,
                                     final VectorD2 p1,
                                     final VectorD2 p2) {
    final VectorD2 v10 = p1.subtract(p0);
    final VectorD2 v20 = p2.subtract(p0);
    return new TriangleD2Eager(
      p0, p1, p2, v10, v20,
      v10.dL2norm2(), v20.dL2norm2(), v20.wedge(v10)); }

  /** Convert other triangle classes. */

  public static final TriangleR2 from (final TriangleR2 t) {
    return of(t.p0(), t.p1(), t.p2()); }

  public static final TriangleR2 from (final TwoSimplex f,
                                       final Map<ZeroSimplex,VectorD2> e) {
    return of(e.get(f.z0()), e.get(f.z1()), e.get(f.z2())); }

  //-------------------------------------------------------------------
} // end class
//-------------------------------------------------------------------
