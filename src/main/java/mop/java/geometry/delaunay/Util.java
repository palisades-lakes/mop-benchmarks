package mop.java.geometry.delaunay;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import clojure.lang.IFn;
import mop.java.cmplx.SimplicialComplex2D;
import mop.java.cmplx.TwoSimplex;
import mop.java.cmplx.UndirectedOneSimplex;
import mop.java.cmplx.ZeroSimplex;
import mop.java.geom.mesh.TriangleMesh;
import mop.java.geometry.euclidean.BoundingBoxD2;
import mop.java.geometry.euclidean.VectorD2;
import mop.java.util.IFnWrapper;

/**
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-04
 */

public final class Util {

  public static final Map<ZeroSimplex,VectorD2>
  siteMap (final Set<VectorD2> pts) {
    final Map<ZeroSimplex,VectorD2> sites = new HashMap<>(pts.size());
    for (final VectorD2 p : pts) {
      sites.put(ZeroSimplex.make("s"),p); }
    return sites; }

  //--------------------------------------------------------------------
  // TODO: move to mop TriangleMesh instance methods
  //--------------------------------------------------------------------

  public static final Set<UndirectedOneSimplex>
  edges (final SimplicialComplex2D cmplx,
         final Collection exclude) {
    final Set<UndirectedOneSimplex> uedges = new HashSet<>();
    for (final TwoSimplex f : cmplx.faces()) {
      final ZeroSimplex z0 = f.z0();
      final ZeroSimplex z1 = f.z1();
      final ZeroSimplex z2 = f.z2();
      final boolean ok0 = ! exclude.contains(z0);
      final boolean ok1 = ! exclude.contains(z1);
      final boolean ok2 = ! exclude.contains(z2);
      if (ok0) {
        if (ok1) { uedges.add(UndirectedOneSimplex.make(z0,z1)); }
        if (ok2) { uedges.add(UndirectedOneSimplex.make(z2,z0)); } }
      if (ok1 && ok2) { uedges.add(UndirectedOneSimplex.make(z1,z2)); } }
    return uedges; }

  public static final Set<VectorD2[]>
  edgeCoordinates (final TriangleMesh mesh,
                   final Collection exclude) {
    final SimplicialComplex2D c = (SimplicialComplex2D) mesh.cmplx();
    final Set<UndirectedOneSimplex> uedges = edges(c,exclude);
    final IFn p = mesh.embedding();
    final Set<VectorD2[]> pairs = new HashSet<>();
    for (final UndirectedOneSimplex e : uedges) {
      final VectorD2 p0 = (VectorD2) p.invoke(e.z0());
      final VectorD2 p1 = (VectorD2) p.invoke(e.z1());
      pairs.add(new VectorD2[] { p0, p1, }); }
    return pairs; }

//  public static final Set<VectorD2[]>
//  edgeCoordinates (final TriangleMesh mesh) {
//    return edgeCoordinates(mesh,Collections.EMPTY_SET); }

  //--------------------------------------------------------------------
  // geometric predicates
  //--------------------------------------------------------------------
  // orientation
  //--------------------------------------------------------------------
  /** Lischinski: <br>
   * Returns twice the signed area of the oriented triangle (a, b, c),
   * i.e., the area is positive if the triangle is counterclockwise.
   */

  public static final double signedArea (final VectorD2 a,
                                         final VectorD2 b,
                                         final VectorD2 c) {

    return
      (b.x() - a.x())*(c.y() - a.y())
        -
        (b.y() - a.y())*(c.x() - a.x()); }

  public static final boolean ccw (final VectorD2 a,
                                   final VectorD2 b,
                                   final VectorD2 c) {
    return (signedArea(a, b, c) > 0); }


  //--------------------------------------------------------------------
  // inCircle
  //--------------------------------------------------------------------

  private static double inCircleDistance (final VectorD2 p0,
                                          final VectorD2 p1,
                                          final VectorD2 p2,
                                          final VectorD2 p) {

    final VectorD2 v0 = p0.subtract(p);
    final VectorD2 v1 = p1.subtract(p);
    final VectorD2 v2 = p2.subtract(p);

    final double v0xv1 = v0.wedge(v1);
    final double v1xv2 = v1.wedge(v2);
    final double v2xv0 = v2.wedge(v0);

    final double v02 = v0.l2norm2();
    final double v12 = v1.l2norm2();
    final double v22 = v2.l2norm2();

    return v22*v0xv1 + v02*v1xv2 + v12*v2xv0; }

// --Commented out by Inspection START (11/2/2026 15:20):
//  public static double inCircleDistance (final ZeroSimplex z0,
//                                         final ZeroSimplex z1,
//                                         final ZeroSimplex z2,
//                                         final ZeroSimplex z,
//                                         final Map<ZeroSimplex,VectorD2> embedding) {
//    final VectorD2 p0 = embedding.get(z0);
//    final VectorD2 p1 = embedding.get(z1);
//    final VectorD2 p2 = embedding.get(z2);
//    final VectorD2 p = embedding.get(z);
//    return inCircleDistance(p0, p1, p2, p); }
// --Commented out by Inspection STOP (11/2/2026 15:20)

// --Commented out by Inspection START (11/2/2026 15:00):
//  public static double inCircleDistance (final TwoSimplex t,
//                                         final ZeroSimplex z,
//                                         final Map<ZeroSimplex,VectorD2> embedding) {
//    return inCircleDistance(t.z0(), t.z1(), t.z2(), z, embedding); }
// --Commented out by Inspection STOP (11/2/2026 15:00)

  public static boolean inCircle (final VectorD2 p0,
                                  final VectorD2 p1,
                                  final VectorD2 p2,
                                  final VectorD2 p) {
    return 0.0 < inCircleDistance(p0,p1,p2,p); }

  /** Is the embedding of <code>z</code> in the circumcircle
   * of the embedding of <code>z0,z1,z2</code>?
   */
  public static boolean inCircle (final ZeroSimplex z0,
                                  final ZeroSimplex z1,
                                  final ZeroSimplex z2,
                                  final ZeroSimplex z,
                                  final Map<ZeroSimplex,VectorD2> embedding) {
    final VectorD2 p0 = embedding.get(z0);
    final VectorD2 p1 = embedding.get(z1);
    final VectorD2 p2 = embedding.get(z2);
    final VectorD2 p = embedding.get(z);
    return inCircle(p0,p1,p2,p); }

// --Commented out by Inspection START (11/2/2026 15:00):
//  public static boolean inCircle (final TwoSimplex t,
//                                  final ZeroSimplex z,
//                                  final Map<ZeroSimplex,VectorD2> embedding) {
//    return inCircle(t.z0(), t.z1(), t.z2(), z, embedding); }
// --Commented out by Inspection STOP (11/2/2026 15:00)

  //--------------------------------------------------------------------
  // Delaunay frame meshes
  //--------------------------------------------------------------------

  public static final TriangleMesh triangleFrame (final VectorD2 p0,
                                                  final VectorD2 p1,
                                                  final VectorD2 p2) {
    final ZeroSimplex z0 = ZeroSimplex.make();
    final ZeroSimplex z1 = ZeroSimplex.make();
    final ZeroSimplex z2 = ZeroSimplex.make();
    final TwoSimplex t012 = TwoSimplex.make(z0, z1, z2);
    final SimplicialComplex2D c =
      SimplicialComplex2D.make(List.of(t012));
    final IFn e = IFnWrapper.make(Map.of(z0, p0, z1, p1, z2, p2));
    return TriangleMesh.make(c,e); }

  public static final TriangleMesh
  triangleFrame (final BoundingBoxD2 bb) {
    final double ymin = bb.ymin();
    final double hdx = 0.5*bb.dx();
    final double dy = bb.dy();
    final VectorD2 p0 = new VectorD2(bb.xmin()-hdx,ymin);
    final VectorD2 p1 = new VectorD2(bb.xmax()+hdx,ymin);
    final VectorD2 p2 = new VectorD2(bb.xmid(),bb.ymax()+dy);
    return triangleFrame(p0,p1,p2); }

  public static final TriangleMesh
  triangleFrame (final Iterable<VectorD2> points) {
    return triangleFrame(
      BoundingBoxD2.bounds(points).nextLarger()); }
//      BoundingBoxD2.bounds(points).expand(EXPANSION)); }

  //--------------------------------------------------------------------
  /** Rectangle <code>[xmin,xmax] X [ymin,ymax]</code>
   * frame made of 2 triangles,
   * to initialize a <code>DelaunayBuilder</code>
   */

  public static final TriangleMesh rectangleFrame (final BoundingBoxD2 bb) {

    final double xmin = bb.xmin();
    final double xmax = bb.xmax();
    final double ymin = bb.ymin();
    final double ymax = bb.ymax();
    // Construct a rectangle as 2 triangles:
    final ZeroSimplex z0 = ZeroSimplex.make("f");
    final ZeroSimplex z1 = ZeroSimplex.make("f");
    final ZeroSimplex z2 = ZeroSimplex.make("f");
    final ZeroSimplex z3 = ZeroSimplex.make("f");
    final TwoSimplex t012 = TwoSimplex.make(z0, z1, z2);
    final TwoSimplex t023 = TwoSimplex.make(z0, z2, z3);
    final SimplicialComplex2D c =
      SimplicialComplex2D.make(List.of(t012,t023));

    final VectorD2 p0 = new VectorD2(xmin,ymin);
    final VectorD2 p1 = new VectorD2(xmax,ymin);
    final VectorD2 p2 = new VectorD2(xmax,ymax);
    final VectorD2 p3 = new VectorD2(xmin,ymax);

    final IFn e = IFnWrapper.make(
      Map.of(z0, p0, z1, p1, z2, p2, z3, p3));

    return TriangleMesh.make(c,e); }

  public static final TriangleMesh
  rectangleFrame (final Iterable<VectorD2> points) {
    return rectangleFrame(
      BoundingBoxD2.bounds(points).nextLarger()); }
//      BoundingBoxD2.bounds(points).expand(EXPANSION)); }

  //--------------------------------------------------------------------
  /** Hexagon enclosing <code>[xmin,xmax] X [ymin,ymax]</code>,
   * made of 4 triangles,
   * to initialize a <code>DelaunayBuilder</code>
   */

  public static final TriangleMesh hexagonFrame (final BoundingBoxD2 bb) {
    // Construct a hexagon as 4 triangles:
    final ZeroSimplex z0 = ZeroSimplex.make("f");
    final ZeroSimplex z1 = ZeroSimplex.make("f");
    final ZeroSimplex z2 = ZeroSimplex.make("f");
    final ZeroSimplex z3 = ZeroSimplex.make("f");
    final ZeroSimplex z4 = ZeroSimplex.make("f");
    final ZeroSimplex z5 = ZeroSimplex.make("f");
    final TwoSimplex t012 = TwoSimplex.make(z0, z1, z2);
    final TwoSimplex t234 = TwoSimplex.make(z2, z3, z4);
    final TwoSimplex t450 = TwoSimplex.make(z4, z5, z0);
    final TwoSimplex t024 = TwoSimplex.make(z0, z2, z4);
    final SimplicialComplex2D c =
      SimplicialComplex2D.make(List.of(t012,t234,t450,t024));

    final double xmin = bb.xmin();
    final double xmax = bb.xmax();
    final double ymin = bb.ymin();
    final double ymax = bb.ymax();
    final double xmid = bb.xmid();
    final double hdy = bb.dy()*0.5;
    final VectorD2 p0 = new VectorD2(xmid,ymin-hdy);
    final VectorD2 p1 = new VectorD2(xmax,ymin);
    final VectorD2 p2 = new VectorD2(xmax,ymax);
    final VectorD2 p3 = new VectorD2(xmid,ymax+hdy);
    final VectorD2 p4 = new VectorD2(xmin,ymax);
    final VectorD2 p5 = new VectorD2(xmin,ymin);

    final IFn e = IFnWrapper.make(
      Map.of(z0,p0, z1,p1, z2,p2, z3,p3, z4,p4, z5,p5));

    return TriangleMesh.make(c,e); }

  public static final TriangleMesh
  hexagonFrame (final Iterable<VectorD2> points) {
    return hexagonFrame(
      BoundingBoxD2.bounds(points).nextLarger()); }
//      BoundingBoxD2.bounds(points).expand(EXPANSION)); }

  //--------------------------------------------------------------------
  // construction
  //--------------------------------------------------------------------
  /** disabled constructor, class methods only. */

  private Util () {
    throw new UnsupportedOperationException(
      getClass().getSimpleName() + ": construction not allowed."); }

//--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------

