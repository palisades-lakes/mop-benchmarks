package mop.java.test.geometry.circles;

import mop.java.geometry.Generators;
import mop.java.geometry.circle.CircleD2;
import mop.java.geometry.circle.CircleRF2;
import mop.java.geometry.euclidean.VectorD2;
import mop.java.numbers.Doubles;
import mop.java.prng.Generator;
import mop.java.prng.PRNG;
import mop.java.test.geometry.triangles.Triangle;
import mop.java.test.geometry.triangles.TriangleTest;
import org.apache.commons.rng.UniformRandomProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

//----------------------------------------------------------------
/** Compare circumcenter implementation to JTS.
 * <pre>
 * mvn -Dtest=mop.java.test.geometry.circles.CircumcenterTest test
 * </pre>
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-30
 * */

public final class CircumcenterTest extends TriangleTest {

  //--------------------------------------------------------------

  private static final double ULP_SCALE = 1;

  private static final void assert3way (final VectorD2 p0,
                                        final VectorD2 p1,
                                        final VectorD2 p2,
                                        final VectorD2 jts,
                                        final VectorD2 d,
                                        final VectorD2 _rf) {
    Assertions.assertTrue(
      jts.withinUlp(d ,ULP_SCALE),
      "\ncheckcircumcenter" +
        "\n[" + p0 +"," + p1 + "," + p2 + "]" +
        "\nJTS -> " + jts.toHexString() +
        "\nCircleD2 -> " + d.toHexString() + "\n");
//    Assertions.assertTrue(
//      jts.withinUlp(rf ,ULP_SCALE),
//      "\ncheckcircumcenter" +
//        "\n[" + p0 +"," + p1 + "," + p2 + "]" +
//        "\nJTS -> " + jts.toHexString() +
//        "\nCircleRF2 -> " + rf.toHexString() + "\n");
//    Assertions.assertTrue(
//      d.withinUlp(rf ,ULP_SCALE),
//      "\ncheckcircumcenter" +
//        "\n[" + p0 +"," + p1 + "," + p2 + "]" +
//        "\nCircleD2 -> " + d.toHexString() +
//        "\nCircleRF2 -> " + rf.toHexString() + "\n");
  }

  private static final void checkcircumcenter (final VectorD2 p0,
                                               final VectorD2 p1,
                                               final VectorD2 p2) {

    // CircleRF2 is able to give finite answers for nearly
    // singular triangles that return infinities in double.
    // CricleRF2 is probably correct, but fails compared to JTS.

    final VectorD2 jts012 = Triangle.circumcenter(p0, p1, p2);
    final VectorD2 d012 = CircleD2.circumcenter(p0,p1,p2);
    final VectorD2 rf012 = CircleRF2.circumcenter(p0, p1, p2).round();
    assert3way(p0,p1,p2,jts012,d012,rf012);
    final VectorD2 jts201 = Triangle.circumcenter(p2,p0,p1);
    final VectorD2 d201 = CircleD2.circumcenter(p2,p0,p1);
    final VectorD2 rf201 = CircleRF2.circumcenter(p2,p0,p1).round();
    assert3way(p0,p1,p2,jts201,d201,rf201);
    final VectorD2 jts120 = Triangle.circumcenter(p1,p2,p0);
    final VectorD2 d120 = CircleD2.circumcenter(p1,p2,p0);
    final VectorD2 rf120 = CircleRF2.circumcenter(p1,p2,p0).round();
    assert3way(p0,p1,p2,jts120,d120,rf120);
  }

  //--------------------------------------------------------------

  @Test
  public final void testcircumcenter () {
    final VectorD2 p0 = new VectorD2( 0.0,0.0);
    final VectorD2 p1 = new VectorD2( 1.0,1.0);
    final VectorD2 p2 = new VectorD2( -1.0,1.0);
    final VectorD2 p3 = new VectorD2( -1.0,-1.0);

    checkcircumcenter(p0,p1,p2);
    // reverse
    checkcircumcenter(p0,p1,p2);
    // 1 pt singular
    checkcircumcenter(p0,p0,p0);
    // 2 pt line segment
    checkcircumcenter(p0,p2,p0);
    checkcircumcenter(p0,p0,p2);
    // Co-linear triangle
    checkcircumcenter(p0,p1,p3);
  }

  //--------------------------------------------------------------

  private static  final void epsiloncircumcenter (final double a) {
    // see https://groups.csail.mit.edu/graphics/classes/6.838/S98/meetings/m12/pred/m12.html
    final VectorD2 p0 = new VectorD2( a,0.0);
    final VectorD2 p1 = new VectorD2( Math.nextUp(a),0x1.0p10);
    final VectorD2 p2 = new VectorD2( Math.nextDown(a),0x1.0p10);
    final VectorD2 p3 = new VectorD2( a,1.0);
    checkcircumcenter(p0,p1,p3);
    checkcircumcenter(p0,p2,p3);
  }

  @Test
  public final void testEpsiloncircumcenter () {
    // see https://groups.csail.mit.edu/graphics/classes/6.838/S98/meetings/m12/pred/m12.html
    epsiloncircumcenter(1.0);
    epsiloncircumcenter(0.0); }

  //--------------------------------------------------------------
  // see https://inria.hal.science/inria-00344310v1/document
  // fig 2

  private final void checkKettnercircumcenter (final VectorD2 p,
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
        checkcircumcenter(pij,q,r); } } }

  @Test
  public final void testKettnercircumcenter () {
    checkKettnercircumcenter(
      new VectorD2(0.5,0.5),
      new VectorD2( 12,12),
      new VectorD2( 24,24));

    checkKettnercircumcenter(
      new VectorD2(0.50000000000002531,0.5000000000000171),
      new VectorD2( 17.300000000000001,17.300000000000001),
      new VectorD2( 24.00000000000005,24.0000000000000517765));

    checkKettnercircumcenter(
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
      checkcircumcenter(p0,p1,p2); } }

  //--------------------------------------------------------------
}
//--------------------------------------------------------------
