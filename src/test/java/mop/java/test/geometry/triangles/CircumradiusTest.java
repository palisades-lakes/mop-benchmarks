package mop.java.test.geometry.triangles;

import mop.java.geometry.Generators;
import mop.java.geometry.circle.CircleD2;
import mop.java.geometry.euclidean.VectorD2;
import mop.java.numbers.Doubles;
import mop.java.prng.Generator;
import mop.java.prng.PRNG;
import org.apache.commons.rng.UniformRandomProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

//----------------------------------------------------------------
/** Compare circumcirle implementation to JTS.
 * <pre>
 * mvn -Dtest=mop.java.test.geometry.triangles.CircumradiusTest test
 * </pre>
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-26
 * */

public final class CircumradiusTest extends TriangleTest {

  //--------------------------------------------------------------

  // TODO: radii differ too much?
  private static final double ULP_SCALE = 4;

  private static final void checkCircumradius2 (final VectorD2 p0,
                                                final VectorD2 p1,
                                                final VectorD2 p2) {

    // JTS uses p2 as origin. I use p0. The difference results in
    // infinite vs very large finite coordinates of the circumcenter.
    // CircleRF2 is able to give finite answers for nearly
    // singular triangles that return infinities in double.
    // CricleRF2 is probably correct, but fails compared to JTS.

    final double jts012 = Triangle.circumradius2(p0,p1,p2);
    final double mop012 = CircleD2.circumradius2(p0,p1,p2);
//    final double mop012 = CircleRF2.circumradius2(p0,p1,p2).doubleValue();
    Assertions.assertTrue(
      Doubles.withinUlp(jts012,mop012,ULP_SCALE),
      "\ncheckCircumradius2" +
        "\n[" + p0 +"," + p1 + "," + p2 + "]" +
        "\nJTS -> " + Double.toHexString(jts012) +
        "\nmop -> " + Double.toHexString(mop012) + "\n");
    final double jts201 = Triangle.circumradius2(p2,p0,p1);
    final double mop201 = CircleD2.circumradius2(p2,p0,p1);
//    final double mop201 = CircleRF2.circumradius2(p2,p0,p1).doubleValue();
    Assertions.assertTrue(
      Doubles.withinUlp(jts201,mop201,ULP_SCALE),
      "\ncheckCircumradius2" +
        "\n[" + p2 +"," + p0 + "," + p1 + "]" +
        "\nJTS -> " + Double.toHexString(jts201) +
        "\nmop -> " + Double.toHexString(mop201) + "\n");
    final double jts120 = Triangle.circumradius2(p1,p2,p0);
    final double mop120= CircleD2.circumradius2(p1,p2,p0);
//    final double mop120= CircleRF2.circumradius2(p1,p2,p0).doubleValue();
    Assertions.assertTrue(
      Doubles.withinUlp(jts120,mop120,ULP_SCALE),
      "\ncheckCircumradius2" +
        "\n[" + p1 + "," + p2 + "," + p0 + "]" +
        "\nJTS -> " + Double.toHexString(jts120) +
        "\nmop -> " + Double.toHexString(mop120) + "\n");
  }


  //--------------------------------------------------------------

  @Test
  public final void testCircumradius2 () {
    final VectorD2 p0 = new VectorD2( 0.0,0.0);
    final VectorD2 p1 = new VectorD2( 1.0,1.0);
    final VectorD2 p2 = new VectorD2( -1.0,1.0);
    final VectorD2 p3 = new VectorD2( -1.0,-1.0);

    checkCircumradius2(p0,p1,p2);
    // reverse
    checkCircumradius2(p0,p1,p2);
    // 1 pt singular
    checkCircumradius2(p0,p0,p0);
    // 2 pt line segment
    checkCircumradius2(p0,p2,p0);
    checkCircumradius2(p0,p0,p2);
    // Co-linear triangle
    checkCircumradius2(p0,p1,p3);
  }

  //--------------------------------------------------------------

  private static  final void epsiloncircumradius2 (final double a) {
    // see https://groups.csail.mit.edu/graphics/classes/6.838/S98/meetings/m12/pred/m12.html
    final VectorD2 p0 = new VectorD2( a,0.0);
    final VectorD2 p1 = new VectorD2( Math.nextUp(a),0x1.0p10);
    final VectorD2 p2 = new VectorD2( Math.nextDown(a),0x1.0p10);
    final VectorD2 p3 = new VectorD2( a,1.0);
    checkCircumradius2(p0,p1,p3);
    checkCircumradius2(p0,p2,p3);
  }

  @Test
  public final void testEpsiloncircumradius2 () {
    // see https://groups.csail.mit.edu/graphics/classes/6.838/S98/meetings/m12/pred/m12.html
    epsiloncircumradius2(1.0);
    epsiloncircumradius2(0.0); }

  //--------------------------------------------------------------
  // see https://inria.hal.science/inria-00344310v1/document
  // fig 2

  private final void checkKettnercircumradius2 (final VectorD2 p,
                                                final VectorD2 q,
                                                final VectorD2 r) {
    double px = p.getX();
    double py = p.getY();
    final double ux = 0x1.0p-53; //Math.ulp(px);
    final double uy = 0x1.0p-53; //Math.ulp(py);
    final int n = 33;
    for (int i=0;i<n;i++) {
      final double pxi = px + i*ux;
      for (int j=0;j<n;j++) {
        final double pyj = py + j*uy;
        final VectorD2 pij = new VectorD2(pxi,pyj);
        checkCircumradius2(pij,q,r); } } }

  @Test
  public final void testKettnercircumradius2 () {
    checkKettnercircumradius2(
      new VectorD2(0.5,0.5),
      new VectorD2( 12,12),
      new VectorD2( 24,24));

    checkKettnercircumradius2(
      new VectorD2(0.50000000000002531,0.5000000000000171),
      new VectorD2( 17.300000000000001,17.300000000000001),
      new VectorD2( 24.00000000000005,24.0000000000000517765));

    checkKettnercircumradius2(
      new VectorD2(0.5,0.5),
      new VectorD2( 8.8000000000000007,8.8000000000000007),
      new VectorD2( 12.1,12.1));
  }

  //--------------------------------------------------------------

  @Test
  public final void laplaceTest () {
    final int n = 32;
    final UniformRandomProvider urp =
      PRNG.well44497b("seeds/Well44497b-2019-01-05.txt");
    final Generator laplaceGenerator =
      Doubles.laplaceGenerator(urp,0.0,1.0);
    final Generator vGenerator =
      Generators.vectorD2Generator(laplaceGenerator);
    for (int i = 0; i < n; i++) {
      final VectorD2 p0 = (VectorD2) vGenerator.next();
      final VectorD2 p1 = (VectorD2) vGenerator.next();
      final VectorD2 p2 = (VectorD2) vGenerator.next();
      checkCircumradius2(p0,p1,p2); } }

  //--------------------------------------------------------------
}
//--------------------------------------------------------------
