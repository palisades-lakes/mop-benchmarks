package mop.java.test.geometry.delaunay;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

import mop.java.cmplx.TwoSimplex;
import mop.java.cmplx.ZeroSimplex;
import mop.java.geom.mesh.TriangleMesh;
import mop.java.geometry.Generators;
import mop.java.geometry.delaunay.DelaunayBuilder;
import mop.java.geometry.delaunay.Util;
import mop.java.geometry.delaunay.cdsbw.CDSBWDelaunayBuilder;
import mop.java.geometry.delaunay.cdsbw.Locator;
import mop.java.geometry.euclidean.BoundingBoxD2;
import mop.java.geometry.euclidean.VectorD2;
import mop.java.geometry.triangle.TriangleR2;
import mop.java.numbers.Doubles;
import mop.java.prng.Generator;
import mop.java.prng.PRNG;
import org.junit.jupiter.api.Test;

/** <pre>
 * mvn -Dtest=mop.java.test.geometry.delaunay.BuilderInsertTests test
 * </pre>
 *
 * @author palisades dot lakes at gmail dot com
 * @version 202-12-15
 */

public final class CDSBWInsertTests {

  private final void triangleFrame
    (final BiFunction<TwoSimplex, Map<ZeroSimplex,VectorD2>, TriangleR2> predicateBuilder,
     final Function<CDSBWDelaunayBuilder, Locator> locatorBuilder,
     final Map<ZeroSimplex,VectorD2> sites,
     final BoundingBoxD2 b) {
    final DelaunayBuilder builder =
      CDSBWDelaunayBuilder.make(predicateBuilder,locatorBuilder);
    final TriangleMesh frame = Util.triangleFrame(b);
    builder.initialize(frame);
    builder.prepareSites(sites);
    builder.insertPreparedSites(); }

  //--------------------------------------------------------------------

  private final void rectangleFrame
    (final BiFunction<TwoSimplex, Map<ZeroSimplex,VectorD2>, TriangleR2> predicateBuilder,
     final Function<CDSBWDelaunayBuilder, Locator> locatorBuilder,
     final Map<ZeroSimplex,VectorD2> sites,
     final BoundingBoxD2 b) {
    final DelaunayBuilder builder =
      CDSBWDelaunayBuilder.make(predicateBuilder,locatorBuilder);
    final TriangleMesh frame = Util.rectangleFrame(b);
    builder.initialize(frame);
    builder.prepareSites(sites);
    builder.insertPreparedSites(); }

  //--------------------------------------------------------------------

  private final void hexagonFrame
    (final BiFunction<TwoSimplex, Map<ZeroSimplex,VectorD2>, TriangleR2> predicateBuilder,
     final Function<CDSBWDelaunayBuilder, Locator> locatorBuilder,
     final Map<ZeroSimplex,VectorD2> sites,
     final BoundingBoxD2 b) {
    final DelaunayBuilder builder =
      CDSBWDelaunayBuilder.make(predicateBuilder,locatorBuilder);
    final TriangleMesh frame = Util.hexagonFrame(b);
    builder.initialize(frame);
    builder.prepareSites(sites);
    builder.insertPreparedSites(); }

//--------------------------------------------------------------------

  private final void onePoint
    (final BiFunction<TwoSimplex, Map<ZeroSimplex,VectorD2>, TriangleR2> predicateBuilder,
     final Function<CDSBWDelaunayBuilder, Locator> locatorBuilder) {

    final ZeroSimplex z = ZeroSimplex.make("s");
    final VectorD2 p = new VectorD2(0.5, 0.5);
    final Map<ZeroSimplex,VectorD2> sites = Map.of(z,p);
    final BoundingBoxD2 b =
      new BoundingBoxD2(0,1,0,1);
    triangleFrame(predicateBuilder,locatorBuilder,sites,b);
    rectangleFrame(predicateBuilder,locatorBuilder,sites,b);
    hexagonFrame(predicateBuilder,locatorBuilder,sites,b); }

  //--------------------------------------------------------------------

  private final void uniform01
    (final BiFunction<TwoSimplex, Map<ZeroSimplex,VectorD2>, TriangleR2> predicateBuilder,
     final Function<CDSBWDelaunayBuilder, Locator> locatorBuilder) {

    final Generator pointGenerator = Generators.vectorD2Generator(
      Doubles.uniformGenerator(
        PRNG.well44497b("seeds/Well44497b-2019-01-11.txt"),
        0.0, 1.0));

    final int nsites = 16;
    final Map<ZeroSimplex,VectorD2> sites = new HashMap<>(nsites);
    for (int i=0;i<nsites;i++) {
      sites.put(ZeroSimplex.make("s"),
                (VectorD2) pointGenerator.next()); }
    // TODO: CDSBW builder handles exact bounding box
    //  Others hang on points on the frame boundary.
    final BoundingBoxD2 b =
    // BoundingBoxD2.bounds(sites.values()).nextLarger();
    // BoundingBoxD2.bounds(sites.values()).expand(0.001);
    BoundingBoxD2.bounds(sites.values());
    triangleFrame(predicateBuilder,locatorBuilder,sites,b);
    rectangleFrame(predicateBuilder,locatorBuilder,sites,b);
    hexagonFrame(predicateBuilder,locatorBuilder,sites,b); }

  //--------------------------------------------------------------------

  @Test
  public final void runTests () {
    for (final BiFunction<TwoSimplex, Map<ZeroSimplex,VectorD2>, TriangleR2>
      predicateBuilder : CDSBWDelaunayBuilder.PREDICATE_BUILDERS) {
      for (final Function<CDSBWDelaunayBuilder,Locator>
        locatorBuilder : CDSBWDelaunayBuilder.LOCATOR_BUILDERS) {
        onePoint(predicateBuilder,locatorBuilder);
        uniform01(predicateBuilder,locatorBuilder); } } }

  //--------------------------------------------------------------------
}
//--------------------------------------------------------------------
