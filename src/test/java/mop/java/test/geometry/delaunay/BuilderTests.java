package mop.java.test.geometry.delaunay;

import java.util.List;
import java.util.Set;
import java.util.function.Function;

import mop.java.cmplx.SimplicialComplex2D;
import mop.java.geom.mesh.TriangleMesh;
import mop.java.geometry.delaunay.Edge;
import mop.java.geometry.delaunay.MeshTranslator;
import mop.java.geometry.delaunay.Util;
import mop.java.geometry.delaunay.hedge.HEdgeTranslator;
import mop.java.geometry.delaunay.qedge.QEdgeTranslator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/** <pre>
 * mvn -Dtest=mop.java.test.geometry.delaunay.hedge.BuilderTests test
 * </pre>
 *
 * @author palisades dot lakes at gmail dot com
 * @version 202-12-01
 */

@SuppressWarnings("unchecked")
public final class BuilderTests {

  //--------------------------------------------------------------------

  private final void triangleFrame
    (final Function<SimplicialComplex2D, MeshTranslator> maker) {

    final TriangleMesh mesh = Util.triangleFrame01();
    final SimplicialComplex2D cmplx =
      (SimplicialComplex2D) mesh.cmplx();
    final MeshTranslator t = maker.apply(cmplx);
    final Set<Edge> primal = t.translate();
    Assertions.assertEquals(3, primal.size());
    Assertions.assertEquals(1, t.index().nFaces());
    Assertions.assertEquals(6, t.index().nDEdges());
    Assertions.assertEquals(3, t.index().nBoundary());
    Assertions.assertEquals(3, t.index().nInterior()); }

  //--------------------------------------------------------------------

private final void rectangleFrame
  (final Function<SimplicialComplex2D, MeshTranslator> maker) {

    final TriangleMesh mesh =
      Util.rectangleFrame(0.0,1.0,0.0,1.0);
    final SimplicialComplex2D cmplx =
      (SimplicialComplex2D) mesh.cmplx();
    final MeshTranslator t = maker.apply(cmplx);
    final Set<Edge> primal = t.translate();
    Assertions.assertEquals(5, primal.size());
    Assertions.assertEquals(2, t.index().nFaces());
    Assertions.assertEquals(10, t.index().nDEdges());
    Assertions.assertEquals(6, t.index().nInterior());
    Assertions.assertEquals(4, t.index().nBoundary());
//    for (final HEdge q : primal) { System.out.println(q); }
  }

  //--------------------------------------------------------------------

  private final void hexagonFrame
    (final Function<SimplicialComplex2D, MeshTranslator> maker) {

    final TriangleMesh mesh =
      Util.hexagonFrame(0.0,1.0,0.0,1.0);
    final SimplicialComplex2D cmplx =
      (SimplicialComplex2D) mesh.cmplx();
    final MeshTranslator t = maker.apply(cmplx);
    final Set<Edge> primal = t.translate();
    Assertions.assertEquals(9, primal.size());
    Assertions.assertEquals(4, t.index().nFaces());
    Assertions.assertEquals(18, t.index().nDEdges());
    Assertions.assertEquals(12, t.index().nInterior());
    Assertions.assertEquals(6, t.index().nBoundary());
//    for (final HEdge q : primal) { System.out.println(q); }
  }

  //--------------------------------------------------------------------

  private static final List<Function<SimplicialComplex2D, MeshTranslator>>
    delaunayMakers =
    List.of(
      HEdgeTranslator::make,
      QEdgeTranslator::make);

  @Test
  public final void runTests () {
    for (Function<SimplicialComplex2D, MeshTranslator> maker :
      delaunayMakers) {
      triangleFrame(maker);
      rectangleFrame(maker);
      hexagonFrame(maker); } }

  //--------------------------------------------------------------
} // end class
//--------------------------------------------------------------
