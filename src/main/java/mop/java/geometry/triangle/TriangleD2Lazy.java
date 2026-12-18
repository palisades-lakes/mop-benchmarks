package mop.java.geometry.triangle;

import java.util.Map;

import mop.java.cmplx.TwoSimplex;
import mop.java.cmplx.ZeroSimplex;
import mop.java.geometry.euclidean.VectorD2;

/** Minimal triangle with VectorD2 vertices, caching reusable values.
 *
 * @author palisades dot lakes at gmail dot com,
 * @version 2026-12-18
 */

public class TriangleD2Lazy extends TriangleD2 {

  // cache vector result of translating p0 to origin,
  // and related quantities

  private VectorD2 _v10;
  public final VectorD2 v10 () {
    if (null == _v10) { _v10 = p1().subtract(p0()); }
    return _v10; }

  // TODO: test performance with Double, null instead of double, NaN
  private double _v10Norm2 = Double.NaN;
  public final double v10Norm2 () {
    // TODO: what if computed norm is NaN?
    if (Double.isNaN(_v10Norm2)) { _v10Norm2 = v10().l2norm2(); }
    return _v10Norm2; }

  private VectorD2 _v20;
  public final VectorD2 v20 () {
    if (null == _v20) { _v20 = p2().subtract(p0()); }
    return _v20; }

  private double _v20Norm2 = Double.NaN;
  public final double v20Norm2 () {
    // TODO: what if computed norm is NaN?
    if (Double.isNaN(_v20Norm2)) { _v20Norm2 = v20().l2norm2(); }
    return _v20Norm2; }

  private double _V20xV10 = Double.NaN;
  public final double v20Xv10 () {
    // TODO: what if computed corss product is NaN?
    if (Double.isNaN(_V20xV10)) { _V20xV10 = v20().wedge(v10()); }
    return _V20xV10; }

  private Double _areaBound = null;

  public final double twiceSignedAreaBound () {
    if (null == _areaBound) {
      _areaBound = super.twiceSignedAreaBound(); }
    return _areaBound; }

  public final boolean signedAreaExact () { return false; }

  public final double twiceSignedArea () { return -v20Xv10(); }

  //--------------------------------------------------------------------

  private static final double dot (final double x0,
                                   final double y0,
                                   final double z0,
                                   final double x1,
                                   final double y1,
                                   final double z1) {
    return x0*x1 + y0*y1 + z0*z1; }

  //--------------------------------------------------------------------

  public final boolean inCircleDistanceExact () { return false; }

  public double inCircleDistance (final VectorD2 p) {

    final VectorD2 vp0 = p.subtract(p0());

    final double bxp = v10().wedge(vp0);
    final double bxc = v20Xv10();
    final double pxc = vp0.wedge(v20());

    final double p2 = vp0.l2norm2();
    final double b2 = v10Norm2();
    final double c2 = v20Norm2();

    return dot(p2,b2,c2,bxc,pxc,bxp); }

  //--------------------------------------------------------------------
  // construction
  //--------------------------------------------------------------------

  public TriangleD2Lazy (final VectorD2 p0,
                         final VectorD2 p1,
                         final VectorD2 p2)  {
    super(p0,p1,p2); }

  public static TriangleR2 of (final VectorD2 p0,
                               final VectorD2 p1,
                               final VectorD2 p2) {
    return new TriangleD2Lazy(p0,p1,p2); }

  /** Convert other triangle classes. */

  public static TriangleR2 from (final TriangleR2 t) {
    return of(t.p0(), t.p1(), t.p2()); }

  public static final TriangleR2 from (final TwoSimplex f,
                                       final Map<ZeroSimplex,VectorD2> e) {
    return of(e.get(f.z0()), e.get(f.z1()), e.get(f.z2())); }

  //-------------------------------------------------------------------
} // end class
//-------------------------------------------------------------------
