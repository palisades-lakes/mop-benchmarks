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
/** Compare circumcirle implementation to JTS.
 * <pre>
 * mvn -Dtest=mop.java.test.geometry.triangles.CircumcircleTest test
 * </pre>
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-23
 * */

public final class CircumcircleTest extends TriangleTest {

  //--------------------------------------------------------------

  private static final Coordinate coordinate (final VectorD2 p) {
    return new CoordinateXY(p.x(),p.y()); }

  private static final VectorD2 vectorD2 (final Coordinate p) {
    return new VectorD2(p.getX(),p.getY()); }

  private static final CircleD2 JTSCircumcircle (final VectorD2 p0,
                                                 final VectorD2 p1,
                                                 final VectorD2 p2) {
    final Coordinate c0 = coordinate(p0);
    final Coordinate c1 = coordinate(p1);
    final Coordinate c2 = coordinate(p2);
    final VectorD2 c = vectorD2(Triangle.circumcentre(c0,c1,c2));
    // JTS returns radius, not radius^2
    // uses https://math.stackexchange.com/a/3610959
    // no explanation for not just doing l2 distance to center
    // maybe cheaper to skip center computation?
    // maybe more accurate?
    // TODO: consider more accurate calculations, possibly
    //  averaging 3 squared distances.
    //  compare performance and accuracy with RationalFloat
    //  implementation
    final double r2 = c.l2dist2(p0);
    return new CircleD2(c,r2); }

  //--------------------------------------------------------------

  private static final void checkCircumcircle (final VectorD2 p0,
                                               final VectorD2 p1,
                                               final VectorD2 p2) {
    final CircleD2 jts012 = JTSCircumcircle(p1,p2,p0);
    final CircleD2 c012= CircleD2.circumcircle(p0, p1, p2);
//    final VectorD2 c = CircleRF2.circumcircle(p0, p1, p2).round();
    // TODO: centers are identical, but radii differ
    Assertions.assertTrue(
      jts012.withinUlp(c012,2.0),
      "\ncheckCircumcircle" +
        "\n[" + p0 +"," + p1 + "," + p2 + "]" +
        "\nJTS -> " + jts012.toHexString() +
        "\nmop -> " + c012.toHexString() + "\n");
    final CircleD2 jts201 = JTSCircumcircle(p0,p1,p2);
    final CircleD2 c201 = CircleD2.circumcircle(p2,p0,p1);
    Assertions.assertTrue(
      jts201.withinUlp(c201,2.0),
      "\ncheckCircumcircle" +
        "\n[" + p2 +"," + p0 + "," + p1 + "]" +
        "\nJTS -> " + jts201.toHexString() +
        "\nmop -> " + c201.toHexString() + "\n");
    final CircleD2 jts120 = JTSCircumcircle(p2,p0,p1);
    final CircleD2 c120= CircleD2.circumcircle(p1,p2,p0);
    Assertions.assertTrue(
      jts120.withinUlp(c120,2.0),
      "\ncheckCircumcircle" +
        "\n[" + p1 + "," + p2 + "," + p0 + "]" +
        "\nJTS -> " + jts120.toHexString() +
        "\nmop -> " + c120.toHexString() + "\n");
  }


  //--------------------------------------------------------------

  @Test
  public final void testCircumcircle () {
    final VectorD2 p0 = new VectorD2( 0.0, 0.0);
    final VectorD2 p1 = new VectorD2( 1.0, 1.0);
    final VectorD2 p2 = new VectorD2( -1.0, 1.0);
    final VectorD2 p3 = new VectorD2( -1.0, -1.0);

    checkCircumcircle(p0,p1,p2);
    // reverse
    checkCircumcircle(p0,p1,p2);
    // 1 pt singular
    checkCircumcircle(p0, p0, p0);
    // 2 pt line segment
    checkCircumcircle(p0, p2, p0);
    checkCircumcircle(p0, p0, p2);
    // Co-linear triangle
    checkCircumcircle(p0, p1, p3);
  }

  //--------------------------------------------------------------

  private static  final void epsiloncircumcircle (final double a) {
    // see https://groups.csail.mit.edu/graphics/classes/6.838/S98/meetings/m12/pred/m12.html
    final VectorD2 p0 = new VectorD2( a, 0.0);
    final VectorD2 p1 = new VectorD2( Math.nextUp(a), 0x1.0p10);
    final VectorD2 p2 = new VectorD2( Math.nextDown(a), 0x1.0p10);
    final VectorD2 p3 = new VectorD2( a, 1.0);
    checkCircumcircle(p0, p1, p3);
    checkCircumcircle(p0, p2, p3);
  }

  @Test
  public final void testEpsiloncircumcircle () {
    // see https://groups.csail.mit.edu/graphics/classes/6.838/S98/meetings/m12/pred/m12.html
    epsiloncircumcircle(1.0);
    epsiloncircumcircle(0.0); }

  //--------------------------------------------------------------
  // see https://inria.hal.science/inria-00344310v1/document
  // fig 2

  private final void checkKettnercircumcircle (final VectorD2 p,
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
        checkCircumcircle(pij, q, r); } } }

  @Test
  public final void testKettnercircumcircle () {
    checkKettnercircumcircle(
      new VectorD2(0.5,0.5),
      new VectorD2( 12, 12),
      new VectorD2( 24, 24));

    checkKettnercircumcircle(
      new VectorD2(0.50000000000002531,0.5000000000000171),
      new VectorD2( 17.300000000000001,17.300000000000001),
      new VectorD2( 24.00000000000005, 24.0000000000000517765));

    checkKettnercircumcircle(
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
      checkCircumcircle(p0,p1,p2); } }

  //--------------------------------------------------------------
}
//--------------------------------------------------------------
