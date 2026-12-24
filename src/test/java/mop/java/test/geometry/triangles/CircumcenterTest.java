package mop.java.test.geometry.triangles;

import mop.java.geometry.Generators;
import mop.java.geometry.circle.CircleD2;
import mop.java.geometry.delaunay.jts.Triangle;
import mop.java.geometry.euclidean.VectorD2;
import mop.java.numbers.Doubles;
import mop.java.prng.Generator;
import mop.java.prng.PRNG;
import org.apache.commons.rng.UniformRandomProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.CoordinateXY;

//----------------------------------------------------------------
/** Compare circumcenter implementation to JTS.
 * <pre>
 * mvn -Dtest=mop.java.test.geometry.triangles.CircumcenterTest test
 * </pre>
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-22
 * */

public final class CircumcenterTest extends TriangleTest {

  //--------------------------------------------------------------

  private static final Coordinate coordinate (final VectorD2 p) {
    return new CoordinateXY(p.x(),p.y()); }

  private static final VectorD2 vectorD2 (final Coordinate p) {
    return new VectorD2(p.getX(),p.getY()); }

  private static final VectorD2 JTScircumcenter (final VectorD2 p0,
                                                 final VectorD2 p1,
                                                 final VectorD2 p2) {
    final Coordinate c0 = coordinate(p0);
    final Coordinate c1 = coordinate(p1);
    final Coordinate c2 = coordinate(p2);
    return vectorD2(Triangle.circumcentre(c0,c1,c2)); }

  //--------------------------------------------------------------

  private static final void checkcircumcenter (final VectorD2 p0,
                                               final VectorD2 p1,
                                               final VectorD2 p2) {
    // JTS uses p2 as origin. I use p0. THe difference results in
    // infinite vs very large finite coordinates of the circumcenter.

    final VectorD2 jts012 = JTScircumcenter(p1,p2,p0);
    final VectorD2 c012= CircleD2.circumcenter(p0, p1, p2);
//    final VectorD2 c = CircleRF2.circumcenter(p0, p1, p2).round();
    Assertions.assertTrue(
      jts012.withinUlp(c012,1.0),
      "\ncheckcircumcenter" +
        "\n[" + p0 +"," + p1 + "," + p2 + "]" +
        "\nJTS -> " + jts012.toHexString() +
        "\nmop -> " + c012.toHexString() + "\n");
    final VectorD2 jts201 = JTScircumcenter(p0,p1,p2);
    final VectorD2 c201 = CircleD2.circumcenter(p2,p0,p1);
    Assertions.assertTrue(
      jts201.withinUlp(c201,1.0),
      "\ncheckcircumcenter" +
        "\n[" + p0 +"," + p1 + "," + p2 + "]" +
        "\nJTS -> " + jts201.toHexString() +
        "\nmop -> " + c201.toHexString() + "\n");
    final VectorD2 jts120 = JTScircumcenter(p2,p0,p1);
    final VectorD2 c120= CircleD2.circumcenter(p1,p2,p0);
    Assertions.assertTrue(
      jts120.withinUlp(c120,1.0),
      "\ncheckcircumcenter" +
        "\n[" + p0 +"," + p1 + "," + p2 + "]" +
        "\nJTS -> " + jts120.toHexString() +
        "\nmop -> " + c120.toHexString() + "\n");
  }

  //--------------------------------------------------------------

  @Test
  public final void testcircumcenter () {
    final VectorD2 p0 = new VectorD2( 0.0, 0.0);
    final VectorD2 p1 = new VectorD2( 1.0, 1.0);
    final VectorD2 p2 = new VectorD2( -1.0, 1.0);
    final VectorD2 p3 = new VectorD2( -1.0, -1.0);

    checkcircumcenter(p0,p1,p2);
    // reverse
    checkcircumcenter(p0,p1,p2);
    // 1 pt singular
    checkcircumcenter(p0, p0, p0);
    // 2 pt line segment
    checkcircumcenter(p0, p2, p0);
    checkcircumcenter(p0, p0, p2);
    // Co-linear triangle
    checkcircumcenter(p0, p1, p3);
  }

  //--------------------------------------------------------------

  private static  final void epsiloncircumcenter (final double a) {
    // see https://groups.csail.mit.edu/graphics/classes/6.838/S98/meetings/m12/pred/m12.html
    final VectorD2 p0 = new VectorD2( a, 0.0);
    final VectorD2 p1 = new VectorD2( Math.nextUp(a), 0x1.0p10);
    final VectorD2 p2 = new VectorD2( Math.nextDown(a), 0x1.0p10);
    final VectorD2 p3 = new VectorD2( a, 1.0);
    checkcircumcenter(p0, p1, p3);
    checkcircumcenter(p0, p2, p3);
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
        final VectorD2 pij = new VectorD2(pxi, pyj);
        checkcircumcenter(pij, q, r); } } }

  @Test
  public final void testKettnercircumcenter () {
    checkKettnercircumcenter(
      new VectorD2(0.5,0.5),
      new VectorD2( 12, 12),
      new VectorD2( 24, 24));

    checkKettnercircumcenter(
      new VectorD2(0.50000000000002531,0.5000000000000171),
      new VectorD2( 17.300000000000001,17.300000000000001),
      new VectorD2( 24.00000000000005, 24.0000000000000517765));

    checkKettnercircumcenter(
      new VectorD2(0.5,0.5),
      new VectorD2( 8.8000000000000007, 8.8000000000000007),
      new VectorD2( 12.1, 12.1));
  }

  //--------------------------------------------------------------

  @Test
  public final void laplaceTest () {
    final int n = 32;
    final UniformRandomProvider urp =
      PRNG.well44497b("seeds/Well44497b-2019-01-05.txt");
    final Generator laplaceGenerator =
      Doubles.laplaceGenerator(urp, 0.0, 1.0);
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
