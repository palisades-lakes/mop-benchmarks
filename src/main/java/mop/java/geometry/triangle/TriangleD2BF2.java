package mop.java.geometry.triangle;

import java.util.Map;

import mop.java.cmplx.TwoSimplex;
import mop.java.cmplx.ZeroSimplex;
import mop.java.geometry.euclidean.VectorD2;

/** Two delegate triangles, one fast and approximate,
 * one slow and exact.
 *
 * @author palisades dot lakes at gmail dot com,
 * @version 2026-12-18
 */

public final class TriangleD2BF2 implements TriangleR2 {

  // eager
  private final TriangleD2Eager _triangleD2;
  // fast and approximate
  private final TriangleD2Eager getTriangleD2 () { return _triangleD2; }

  public final VectorD2 p0 () { return _triangleD2.p0(); }
  public final VectorD2 p1 () { return _triangleD2.p1(); }
  public final VectorD2 p2 () { return _triangleD2.p2(); }

  // TODO: maybe not worth caching, since need is rare?
  //  but maybe repeated uses with near singular triangles?
  // lazy
  private TriangleBF2 _triangleBF2 = null;
  // slow and exact
  private final TriangleBF2 getTriangleBF2 () {
    if (null == _triangleBF2) {
      _triangleBF2 = (TriangleBF2) TriangleBF2.from(this); }
    return _triangleBF2; }

  //--------------------------------------------------------------------

  @Override
  public final double twiceSignedArea (final VectorD2 p0,
                                       final VectorD2 p1,
                                       final VectorD2 p2) {
    if (getTriangleD2().isOrientationRobust(p0,p1,p2)) {
      return getTriangleD2().twiceSignedArea(p0,p1,p2); }
    return getTriangleBF2().twiceSignedArea(p0,p1,p2); }

  @Override
  public final double twiceSignedArea () {
    if (getTriangleD2().isOrientationRobust()) {
      return getTriangleD2().twiceSignedArea(); }
    return getTriangleBF2().twiceSignedArea(); }

  //--------------------------------------------------------------------

  @Override
  public final double inCircleDistance (final VectorD2 p) {
    final double icd = getTriangleD2().inCircleDistance(p);
    if (getTriangleD2().inCircleRobust(p,icd)) { return icd; }
    return getTriangleBF2().inCircleDistance(p); }

  //--------------------------------------------------------------------

  @Override
  public final String toString () { return toHexString(); }

  //--------------------------------------------------------------------
  // construction
  //--------------------------------------------------------------------

  public TriangleD2BF2 (final VectorD2 p0,
                        final VectorD2 p1,
                        final VectorD2 p2)  {
    super();
   _triangleD2 = (TriangleD2Eager) TriangleD2Eager.of(p0,p1,p2); }

  public static final TriangleR2 of (final VectorD2 p0,
                                     final VectorD2 p1,
                                     final VectorD2 p2) {
    return new TriangleD2BF2(p0,p1,p2); }

  /** Convert other triangle classes. */

  public static final TriangleR2 from (final TriangleR2 t) {
    return of(t.p0(), t.p1(), t.p2()); }

  public static final TriangleR2 from (final TwoSimplex f,
                                       final Map<ZeroSimplex,VectorD2> e) {
    return of(e.get(f.z0()), e.get(f.z1()), e.get(f.z2())); }

  //-------------------------------------------------------------------
} // end class
//-------------------------------------------------------------------
