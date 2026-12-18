package mop.java.test.geometry.delaunay;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import mop.java.geom.mesh.TriangleMesh;
import mop.java.geometry.Generators;
import mop.java.geometry.delaunay.DelaunayBuilder;
import mop.java.geometry.delaunay.Site;
import mop.java.geometry.delaunay.Util;
import mop.java.geometry.delaunay.gg4.GG4SubdivisionBuilder;
import mop.java.geometry.delaunay.hedge.HLischinskiIncrementalBuilder;
import mop.java.geometry.delaunay.jts.JTSDelaunayBuilder;
import mop.java.geometry.delaunay.qedge.QLischinskiIncrementalBuilder;
import mop.java.geometry.euclidean.BoundingBoxD2;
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
 * @version 202-12-17
 */

public final class BuilderInsertTests {

  private final void triangleFrame
    (final Function<TriangleMesh, DelaunayBuilder> maker,
     final List<Site> sites,
     final BoundingBoxD2 b) {
    final TriangleMesh frame = Util.triangleFrame(b);
    final DelaunayBuilder builder = maker.apply(frame);
    builder.prepareSites(sites);
    builder.insertPreparedSites(); }

  //--------------------------------------------------------------------

  private final void rectangleFrame
    (final Function<TriangleMesh, DelaunayBuilder> maker,
     final List<Site> sites,
     final BoundingBoxD2 b) {
    final TriangleMesh frame = Util.rectangleFrame(b);
    final DelaunayBuilder builder = maker.apply(frame);
    builder.prepareSites(sites);
    builder.insertPreparedSites(); }

  //--------------------------------------------------------------------

  private final void hexagonFrame
    (final Function<TriangleMesh, DelaunayBuilder> maker,
     final List<Site> sites,
     final BoundingBoxD2 b) {
    final TriangleMesh frame = Util.hexagonFrame(b);
    final DelaunayBuilder builder = maker.apply(frame);
    builder.prepareSites(sites);
    builder.insertPreparedSites(); }

//--------------------------------------------------------------------

  private final void onePoint
    (final Function<TriangleMesh, DelaunayBuilder> maker) {

    final VectorD2 p = new VectorD2(0.5, 0.5);
    final List<Site> sites = List.of(Site.make(p));
    final BoundingBoxD2 b = new BoundingBoxD2(0,1,0,1);
    triangleFrame(maker,sites,b);
    rectangleFrame(maker,sites,b);
    hexagonFrame(maker,sites,b); }

  //--------------------------------------------------------------------

  private final void uniform01
    (final Function<TriangleMesh, DelaunayBuilder> maker) {

    final Generator pointGenerator = Generators.vectorD2Generator(
      Doubles.uniformGenerator(
        PRNG.well44497b("seeds/Well44497b-2019-01-11.txt"),
        0.0, 1.0));

    final int nsites = 16;
    final List<VectorD2> points = new ArrayList<>(nsites);
    for (int i=0;i<nsites;i++) {
      points.add((VectorD2) pointGenerator.next()); }
    final List<Site> sites = Site.make(points);
    // TODO: CDSBW builder handles exact bounding box
    //  Others hang on points on the frame boundary.
    final BoundingBoxD2 b =
      BoundingBoxD2.bounds(points).nextLarger();
//    BoundingBoxD2.bounds(points).expand(0.001);
//    BoundingBoxD2.bounds(points);
    triangleFrame(maker,sites,b);
    rectangleFrame(maker,sites,b);
    hexagonFrame(maker,sites,b); }

  //--------------------------------------------------------------------

  private static final List<Function<TriangleMesh, DelaunayBuilder>>
    delaunayMakers =
    List.of(
      HLischinskiIncrementalBuilder::make,
      QLischinskiIncrementalBuilder::make,
      GG4SubdivisionBuilder::make,
      JTSDelaunayBuilder::make
           );

  @Test
  public final void runTests () {
    for (final Function<TriangleMesh,DelaunayBuilder> delaunayMaker :
      delaunayMakers) {
      onePoint(delaunayMaker);
      uniform01(delaunayMaker); } }

  //--------------------------------------------------------------------
}
//--------------------------------------------------------------------
