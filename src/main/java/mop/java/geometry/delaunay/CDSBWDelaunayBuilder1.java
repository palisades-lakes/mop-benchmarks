package mop.java.geometry.delaunay;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Stack;
import java.util.function.BiFunction;

import javafx.scene.paint.Color;
import mop.java.cmplx.DirectedOneSimplex;
import mop.java.cmplx.SimplicialComplex2D;
import mop.java.cmplx.TwoSimplex;
import mop.java.cmplx.ZeroSimplex;
import mop.java.geom.mesh.TriangleMesh;
import mop.java.geometry.euclidean.VectorD2;
import mop.java.geometry.triangle.TriangleD2BF2;
import mop.java.geometry.triangle.TriangleD2Eager;
import mop.java.geometry.triangle.TriangleR2;

/** Delaunay triangulation, after
 * Cheng, Dey, Shewchuk discussion of Boyer-Watson, <br>
 * in Ch 3 of<br>
 * <a href="https://www.routledge.com/Delaunay-Mesh-Generation/Cheng-Dey-Shewchuk/p/book/9781584887300">
 * Siu-wing Cheng,
 * Tamal Krishna Dey,
 * Jonathan Richard Shewchuk,
 * <b>Delaunay Mesh Generation</b>, 2013.
 * </a>
 * <p>
 * See also
 * <ul>
 * <li><a href="https://people.eecs.berkeley.edu/~jrs/meshpapers/delnotes.pdf">
 * Shewchuk's <i>Lecture notes on Delaunay Mesh Generation</i>,
 * 2012</a>
 * <br> Has a very similar version of Ch 3.
 * </li>
 * <li><a"href=https://cse.hkust.edu.hk/~scheng/meshbook.html">
 * S. Cheng website, with a few PDF chapters from the book,
 * unfortunately not Ch 3.</a>
 * </li>
 * <li>
 * <a href="https://www.wias-berlin.de/people/si/course/files/Shewchuk96-Triangle.pdf">
 * Jonathan Richard Shewchuk. 1996.
 * <i>Triangle: Engineering a 2D Quality Mesh Generator
 * and Delaunay Triangulator.</i>
 * In <b>Selected papers from the
 * Workshop on Applied Computational Geometry,
 * Towards Geometric Engineering (FCRC '96/WACG '96).</b>
 * Springer-Verlag, 203–222.
 * </a>
 * </li>
 * <li>
 * <a href="https://www.cs.cmu.edu/~quake/triangle.html">
 *   Shewchuk's Triangle website</a>
 * </li>
 * </ul>
 * </p>
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-08
 */

public final class CDSBWDelaunayBuilder1 implements DelaunayBuilder {


  /** CDS: Add positively oriented triangle.
   * <br>
   * Throw an exception if triangle already present.
   * TODO: Ignore repeated additions of the same triangle?
   */

  private final void addFace (final TwoSimplex f) {
    // TODO: check orientation?
    assert ! faces().contains(f);
    // TODO: self hash to de-dupe multiple insertions?
    vertices().add(f.z0());
    vertices().add(f.z1());
    vertices().add(f.z2());
    updateCaches(f);
    faces().add(f);
    lastFace(f); }

  //--------------------------------------------------------------------
  // caches
  //--------------------------------------------------------------------

  private final DirectedOneSimplex reverse (final DirectedOneSimplex e) {
    // TODO: memoize
    return DirectedOneSimplex.make(e.z1(),e.z0()); }

  //--------------------------------------------------------------------

  private final Map<DirectedOneSimplex,TwoSimplex> _edgeFace =
    new HashMap<>();

  private final Map<DirectedOneSimplex,TwoSimplex> edgeFace () {
    return _edgeFace; }

  private final TwoSimplex edgeFace (final DirectedOneSimplex e) {
    return edgeFace().get(e); }

  //--------------------------------------------------------------------

//  private final Map<TwoSimplex, List<DirectedOneSimplex>> _faceEdges =
//    new HashMap<>();
//
//  private final Map<TwoSimplex,List<DirectedOneSimplex>> faceEdges () {
//    return _faceEdges; }
//
//  private final List<DirectedOneSimplex>
//  faceEdges (final TwoSimplex f) { return faceEdges().get(f); }

  // reverse the face's edges
  private final DirectedOneSimplex e10 (final TwoSimplex f) {
    return DirectedOneSimplex.make(f.z1(),f.z0()); }

  private final DirectedOneSimplex e21 (final TwoSimplex f) {
    return DirectedOneSimplex.make(f.z2(),f.z1()); }

  private final DirectedOneSimplex e02 (final TwoSimplex f) {
    return DirectedOneSimplex.make(f.z0(),f.z2()); }

  //--------------------------------------------------------------------
  /** map a directed edge to the other vertex of its face,
   * if there is one.
   */

  private final ZeroSimplex
  oppositeVertex (final TwoSimplex f,
                  final DirectedOneSimplex e) {
    // assuming e is one of the edges of f,
    // so if e0 == f0, then e1 must == f1, and f2 is opposite, etc.
    final ZeroSimplex e0 = e.z0();
    final ZeroSimplex f0 = f.z0();
    final ZeroSimplex f1 = f.z1();
    final ZeroSimplex f2 = f.z2();
    if (e0 == f0) { return f2; }
    if (e0 == f1) { return f0; }
    if (e0 == f2) { return f1; }
    throw new UnsupportedOperationException("shouldn't get here!"); }

  //--------------------------------------------------------------------

  private final void
  updateCaches (final TwoSimplex f) {
    final ZeroSimplex z0 = f.z0();
    final ZeroSimplex z1 = f.z1();
    final ZeroSimplex z2 = f.z2();
    final DirectedOneSimplex e01 = DirectedOneSimplex.make(z0,z1);
    final DirectedOneSimplex e12 = DirectedOneSimplex.make(z1,z2);
    final DirectedOneSimplex e20 = DirectedOneSimplex.make(z2,z0);
    edgeFace().put(e01,f);
    edgeFace().put(e12,f);
    edgeFace().put(e20,f);
    //faceEdges().put(f,List.of(e01,e12,e20));
  }

  private final void
  clearCaches (final TwoSimplex f) {
    final ZeroSimplex z0 = f.z0();
    final ZeroSimplex z1 = f.z1();
    final ZeroSimplex z2 = f.z2();
    final DirectedOneSimplex e01 = DirectedOneSimplex.make(z0,z1);
    final DirectedOneSimplex e12 = DirectedOneSimplex.make(z1,z2);
    final DirectedOneSimplex e20 = DirectedOneSimplex.make(z2,z0);
    edgeFace().remove(e01);
    edgeFace().remove(e12);
    edgeFace().remove(e20);
    //faceEdges().remove(f);
  }

  //--------------------------------------------------------------------

  private TwoSimplex _lastFace;
  private final TwoSimplex lastFace () {return _lastFace; }
  private final void lastFace (final TwoSimplex f) { _lastFace = f; }

  //--------------------------------------------------------------------
  /** CDS: Delete positively oriented triangle. */

  private final void deleteFace (final TwoSimplex f) {
    assert faces().contains(f) : f + "\n" + faces();
    // TODO: is this necessary?
    clearCaches(f);
    faces().remove(f); }

  //--------------------------------------------------------------------
  // algorithm
  //--------------------------------------------------------------------

  private final
  BiFunction<TwoSimplex, Map<ZeroSimplex,VectorD2>, TriangleR2>
    _predicateBuilder;

  private final
  BiFunction<TwoSimplex, Map<ZeroSimplex,VectorD2>, TriangleR2>
  predicateBuilder () { return _predicateBuilder; }

  // predicate cache
  private final Map<TwoSimplex,TriangleR2> _predicates =
    new HashMap<>();
  private final Map<TwoSimplex,TriangleR2> predicates () {
    return _predicates; }

  private final TriangleR2 predicate (final TwoSimplex f) {
    TriangleR2 p =  predicates().get(f);
    if (null==p) {
      p = predicateBuilder().apply(f,embedding());
      predicates().put(f,p); }
    return p; }

  //--------------------------------------------------------------------
  // TODO: move to TwoSimplex
  private static TwoSimplex makeFace (final DirectedOneSimplex re,
                                      final ZeroSimplex z) {
    return TwoSimplex.make(re.z0(),z,re.z1()); }
  //--------------------------------------------------------------------

  private final void digCavity (final DirectedOneSimplex re,
                               final ZeroSimplex site) {
    final TwoSimplex rf = edgeFace(re);
    if (null != rf) {
      if (Util.inCircle(rf, site, embedding())) {
        final ZeroSimplex x = oppositeVertex(rf,re);
        deleteFace(rf);
        // TODO: are these the edges of the adjacent face?
        digCavity(DirectedOneSimplex.make(x,re.z1()), site);
        digCavity(DirectedOneSimplex.make(re.z0(),x), site); }
      else { addFace(makeFace(re, site)); } }
    else { addFace(makeFace(re, site)); } }

  //--------------------------------------------------------------------
  // TODO: reorder args to match (face, site) convention

  private final void insertSite (final TwoSimplex f,
                                final ZeroSimplex site) {
    final DirectedOneSimplex e10 = e10(f);
    final DirectedOneSimplex e21 = e21(f);
    final DirectedOneSimplex e02 = e02(f);
    deleteFace(f);
    digCavity(e10,site);
    digCavity(e21,site);
    digCavity(e02,site);
  }

  /** Find a face whose circumcircle contains the embedding of
   * <code>z</code>.
   */

  private final TwoSimplex locate (final ZeroSimplex site) {
    final Set<TwoSimplex> visited = new HashSet<>();
    final Stack<TwoSimplex> toVisit = new Stack<>();
    toVisit.push(lastFace());
    while (! toVisit.isEmpty()) {
      final TwoSimplex f = toVisit.pop();
      if (faces().contains(f) && (! visited.contains(f))) {
        visited.add(f);
        final TriangleR2 pred = predicate(f);
        if (0 < pred.inCircle(embedding(site))) { return f; }
        final TwoSimplex rf10 = edgeFace(e10(f));
        if (null != rf10)  { toVisit.push(rf10); }
        final TwoSimplex rf21 = edgeFace(e21(f));
        if (null != rf21)  { toVisit.push(rf21); }
        final TwoSimplex rf02 = edgeFace(e02(f));
        if (null != rf02)  { toVisit.push(rf02); }
      } }
    throw new UnsupportedOperationException(
      site + " -> " + embedding(site) +
        "\noutside all the circumcircles of the mesh:\n"
        + this); }

//  private final TwoSimplex locate (final ZeroSimplex site) {
//    TwoSimplex.clearVisits(faces());
//    final Stack<TwoSimplex> toVisit = new Stack<>();
//    toVisit.push(lastFace());
//    while (! toVisit.isEmpty()) {
//      final TwoSimplex f = toVisit.pop();
//      if (faces().contains(f) && f.notVisited()) {
//        f.visit();
//        final TriangleR2 pred = predicate(f);
//        if (0 < pred.inCircle(embedding(site))) { return f; }
//        final TwoSimplex rf10 = edgeFace(e10(f));
//        if (null != rf10)  { toVisit.push(rf10); }
//        final TwoSimplex rf21 = edgeFace(e21(f));
//        if (null != rf21)  { toVisit.push(rf21); }
//        final TwoSimplex rf02 = edgeFace(e02(f));
//        if (null != rf02)  { toVisit.push(rf02); }
//      } }
//    throw new UnsupportedOperationException(
//      site + " -> " + embedding(site) +
//        "\noutside all the circumcircles of the mesh:\n"
//        + this); }

  //--------------------------------------------------------------------
  // DelaunayBuilder
  //--------------------------------------------------------------------

  @Override
  public final Color color () {
    return Color.web("#00008888"); }

  //--------------------------------------------------------------------
  // The current mesh
  //--------------------------------------------------------------------
  // TODO: Is Set/Map a good idea?
  //  Begin with that to enable some simple tests.
  // TODO: use sets/maps with soft references?
  // TODO: extract embedding keys when needed?

  private final Set<ZeroSimplex> _vertices = new HashSet<>();
  @Override
  public final Set<ZeroSimplex> vertices () { return _vertices; }

  //--------------------------------------------------------------------

  private final Set<TwoSimplex> _faces = new HashSet<>();

  @Override
  public final Set<TwoSimplex> faces () { return _faces; }

  //--------------------------------------------------------------------

  private final Map<ZeroSimplex, VectorD2> _embedding
    = new HashMap<>();
  @Override
  public final Map<ZeroSimplex, VectorD2> embedding () {
    return _embedding; }

  //--------------------------------------------------------------------

  private final Map<ZeroSimplex, VectorD2> _preparedSites
    = new HashMap<>();
  // TODO: returning mutable map!!!!
  @Override
  public final Map<ZeroSimplex, VectorD2> preparedSites () {
    return _preparedSites; }

  //--------------------------------------------------------------------

  private List<ZeroSimplex> _sortedSiteKeys;
  @Override
  public final List<ZeroSimplex> sortedSiteKeys () {
    return _sortedSiteKeys; }

  //--------------------------------------------------------------------

  @Override
  public final void
  prepareSites (final Map<ZeroSimplex,VectorD2> sites) {
    DelaunayBuilder.super.prepareSites(sites);
    final List<ZeroSimplex> keys =
      new ArrayList<>(preparedSites().keySet());
    keys.sort(
      (z0, z1) -> embedding(z0).compareTo(embedding(z1)));
    _sortedSiteKeys = keys; }

  //--------------------------------------------------------------------

  @Override
  public final void insert (final ZeroSimplex z) {
    if (vertices().contains(z)) { return; }
    final TwoSimplex f = locate(z);
    insertSite(f, z); }

  //--------------------------------------------------------------------

  @Override
  public final void initialize (final TriangleMesh mesh) {
    // check for any previous initialization
    assert embedding().isEmpty();
    assert vertices().isEmpty();
    assert faces().isEmpty();
    embed(mesh);
    final var c = (SimplicialComplex2D) mesh.cmplx();
    vertices().addAll(c.vertices());
    for (final TwoSimplex f : c.faces()) { addFace(f); } }

  @Override
  public final String name () {
    final TwoSimplex f = faces().iterator().next();
    return DelaunayBuilder.super.name() + ":" + predicate(f).name(); }

  //--------------------------------------------------------------------
  // Object
  //--------------------------------------------------------------------

  @Override
  public String toString () {
    return DelaunayBuilder.toString(this); }

  //--------------------------------------------------------------------
  // construction
  //--------------------------------------------------------------------

  private CDSBWDelaunayBuilder1
    (final
     BiFunction<TwoSimplex, Map<ZeroSimplex,VectorD2>, TriangleR2>
       predicateBuilder) {
    _predicateBuilder = predicateBuilder; }

  /** Use <code>mesh</code> as the initial frame for the builder.
   * TODO: check that it's delaunay.
   */
  public static final CDSBWDelaunayBuilder1
  eagerD2 (final TriangleMesh mesh) {
    final CDSBWDelaunayBuilder1 b =
      new CDSBWDelaunayBuilder1(TriangleD2Eager::from);
    b.initialize(mesh);
    return b; }

  /** Use <code>mesh</code> as the initial frame for the builder.
   * TODO: check that it's delaunay.
   */
  public static final CDSBWDelaunayBuilder1
  robust (final TriangleMesh mesh) {
    final CDSBWDelaunayBuilder1 b =
      new CDSBWDelaunayBuilder1(TriangleD2BF2::from);
    b.initialize(mesh);
    return b; }

//--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------

