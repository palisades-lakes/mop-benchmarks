package mop.java.test.geometry.delaunay;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import mop.java.cmplx.ZeroSimplex;
import mop.java.geom.mesh.TriangleMesh;
import mop.java.geometry.Generators;
import mop.java.geometry.delaunay.DelaunayBuilder;
import mop.java.geometry.delaunay.Util;
import mop.java.geometry.delaunay.cdsbw.CDSBWDelaunayBuilder;
import mop.java.geometry.delaunay.cdsbw.RobustCDSBWDelaunayBuilder;
import mop.java.geometry.delaunay.gg4.GG4SubdivisionBuilder;
import mop.java.geometry.delaunay.hedge.HLischinskiIncrementalBuilder;
import mop.java.geometry.delaunay.jts.JTSDelaunayBuilder;
import mop.java.geometry.delaunay.qedge.QLischinskiIncrementalBuilder;
import mop.java.geometry.euclidean.VectorD2;
import mop.java.numbers.Doubles;
import mop.java.prng.Generator;
import mop.java.prng.PRNG;
import org.junit.jupiter.api.Test;

/** <pre>
 * mvn -Dtest=mop.java.test.geometry.delaunay.BuilderInsertTests test
 * </pre>
 *
 * @author palisades dot lakes at gmail dot com
 * @version 202-12-03
 */

public final class BuilderInsertTests {

  private final void triangleFrame
    (final Function<TriangleMesh, DelaunayBuilder> maker,
     final Map<ZeroSimplex,VectorD2> sites) {

    // TODO: triangle frame enclosing sites
    // Construct a triangle containing the unit square:
    final VectorD2 p0 = new VectorD2(-1.0, -1.0);
    final VectorD2 p1 = new VectorD2(2.0, -1.0);
    final VectorD2 p2 = new VectorD2(0.5,  3.0);

    final TriangleMesh frame = Util.triangleFrame(p0, p1, p2);
    final DelaunayBuilder builder = maker.apply(frame);
    builder.prepareSites(sites);
    builder.insertPreparedSites(); }

  //--------------------------------------------------------------------

  private final void rectangleFrame
    (final Function<TriangleMesh, DelaunayBuilder> maker,
     final Map<ZeroSimplex,VectorD2> sites) {

    // TODO: bounding rectangle for sites
    final TriangleMesh frame =
      Util.rectangleFrame(0.0,1.0,0.0,1.0);
    final DelaunayBuilder builder = maker.apply(frame);
    builder.prepareSites(sites);
    builder.insertPreparedSites(); }

  //--------------------------------------------------------------------

  private final void hexagonFrame
    (final Function<TriangleMesh, DelaunayBuilder> maker,
     final Map<ZeroSimplex,VectorD2> sites) {

    // TODO: bounding hexagon for sites
    final TriangleMesh frame =
      Util.hexagonFrame(0.0,1.0,0.0,1.0);
    final DelaunayBuilder builder = maker.apply(frame);
    builder.prepareSites(sites);
    builder.insertPreparedSites(); }

//--------------------------------------------------------------------

  private final void onePoint
    (final Function<TriangleMesh, DelaunayBuilder> maker) {

    final ZeroSimplex z = ZeroSimplex.make("s");
    final VectorD2 p = new VectorD2(0.5, 0.5);
    final Map<ZeroSimplex,VectorD2> sites = Map.of(z,p);
    triangleFrame(maker,sites);
    rectangleFrame(maker,sites);
    hexagonFrame(maker,sites); }

  //--------------------------------------------------------------------

  private final void uniform01
    (final Function<TriangleMesh, DelaunayBuilder> maker) {

    final Generator pointGenerator = Generators.vectorD2Generator(
      Doubles.uniformGenerator(
        PRNG.well44497b("seeds/Well44497b-2019-01-11.txt"),
        0.0, 1.0));

    final int nsites = 16;
    final Map<ZeroSimplex,VectorD2> sites = new HashMap<>(nsites);
    for (int i=0;i<nsites;i++) {
      sites.put(ZeroSimplex.make("s"),
                (VectorD2) pointGenerator.next()); }
    triangleFrame(maker,sites);
    rectangleFrame(maker,sites);
    hexagonFrame(maker,sites); }

  //--------------------------------------------------------------------

  private static final List<Function<TriangleMesh, DelaunayBuilder>>
    delaunayMakers =
    List.of(
      JTSDelaunayBuilder::make,
      CDSBWDelaunayBuilder::make,
      RobustCDSBWDelaunayBuilder::make,
      GG4SubdivisionBuilder::make,
      HLischinskiIncrementalBuilder::make,
      QLischinskiIncrementalBuilder::make);

  @Test
  public final void runTests () {
    for (final Function<TriangleMesh,DelaunayBuilder> maker :
      delaunayMakers) {
      onePoint(maker);
      uniform01(maker); } }

  //--------------------------------------------------------------------
}
//--------------------------------------------------------------------
