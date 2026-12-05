package mop.java.test.geometry.delaunay;

import java.util.List;
import java.util.Set;
import java.util.function.Function;

import mop.java.geom.mesh.TriangleMesh;
import mop.java.geometry.delaunay.Edge;
import mop.java.geometry.delaunay.MeshTranslator;
import mop.java.geometry.delaunay.Util;
import mop.java.geometry.delaunay.gg4.LEdgeTranslator;
import mop.java.geometry.delaunay.hedge.HEdgeTranslator;
import mop.java.geometry.delaunay.jts.QuadEdgeTranslator;
import mop.java.geometry.delaunay.qedge.QEdgeTranslator;
import mop.java.geometry.euclidean.BoundingBoxD2;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/** <pre>
 * mvn -Dtest=mop.java.test.geometry.delaunay.BuilderTests test
 * </pre>
 *
 * @author palisades dot lakes at gmail dot com
 * @version 202-12-04
 */

@SuppressWarnings("unchecked")
public final class BuilderTests {

  //--------------------------------------------------------------------

  private static final BoundingBoxD2 UNIT_BOX =
    new BoundingBoxD2(0.0,1.0,0.0,1.0);

  private final void triangleFrame
    (final Function<TriangleMesh, MeshTranslator> maker) {

    final TriangleMesh mesh = Util.triangleFrame(UNIT_BOX);
    final MeshTranslator t = maker.apply(mesh);
    final Set<Edge> primal = t.translate();
    Assertions.assertEquals(3, primal.size());
    Assertions.assertEquals(1, t.index().nFaces());
    Assertions.assertEquals(6, t.index().nDEdges());
    Assertions.assertEquals(3, t.index().nBoundary());
    Assertions.assertEquals(3, t.index().nInterior()); }

  //--------------------------------------------------------------------

private final void rectangleFrame
  (final Function<TriangleMesh, MeshTranslator> maker) {

    final TriangleMesh mesh = Util.rectangleFrame(UNIT_BOX);
    final MeshTranslator t = maker.apply(mesh);
    final Set<Edge> primal = t.translate();
    Assertions.assertEquals(5, primal.size());
    Assertions.assertEquals(2, t.index().nFaces());
    Assertions.assertEquals(10, t.index().nDEdges());
    Assertions.assertEquals(6, t.index().nInterior());
    Assertions.assertEquals(4, t.index().nBoundary()); }

  //--------------------------------------------------------------------

  private final void hexagonFrame
    (final Function<TriangleMesh, MeshTranslator> maker) {

    final TriangleMesh mesh = Util.hexagonFrame(UNIT_BOX);
    final MeshTranslator t = maker.apply(mesh);
    final Set<Edge> primal = t.translate();
    Assertions.assertEquals(9, primal.size());
    Assertions.assertEquals(4, t.index().nFaces());
    Assertions.assertEquals(18, t.index().nDEdges());
    Assertions.assertEquals(12, t.index().nInterior());
    Assertions.assertEquals(6, t.index().nBoundary()); }

  //--------------------------------------------------------------------

  private static final List<Function<TriangleMesh, MeshTranslator>>
    delaunayMakers =
    List.of(
      QuadEdgeTranslator::make,
      LEdgeTranslator::make,
      HEdgeTranslator::make,
      QEdgeTranslator::make);

  @Test
  public final void runTests () {
    for (Function<TriangleMesh, MeshTranslator> maker :
      delaunayMakers) {
      triangleFrame(maker);
      rectangleFrame(maker);
      hexagonFrame(maker); } }

  //--------------------------------------------------------------
} // end class
//--------------------------------------------------------------
