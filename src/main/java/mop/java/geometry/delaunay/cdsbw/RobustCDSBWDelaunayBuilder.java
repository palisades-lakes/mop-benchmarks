package mop.java.geometry.delaunay.cdsbw;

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
import mop.java.geometry.delaunay.DelaunayBuilder;
import mop.java.geometry.delaunay.Util;
import mop.java.geometry.euclidean.VectorD2;
import mop.java.geometry.triangle.TriangleD2BF2;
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
 * <a href="https://www.cs.cmu.edu/~quake/triangle.html">Shewchuk's Triangle website</a>
 * </li>
 * </ul>
 * </p>
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-07
 */

public final class RobustCDSBWDelaunayBuilder
  implements BWDelaunayBuilder {

  @Override
  public final Color color () {
    return Color.web("#00880088"); }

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

  private List<ZeroSimplex> _sortedSiteKeys;
  @Override
  public final List<ZeroSimplex> sortedSiteKeys () {
    return _sortedSiteKeys; }

  public final void
  prepareSites (final Map<ZeroSimplex,VectorD2> sites) {
    BWDelaunayBuilder.super.prepareSites(sites);
    final List<ZeroSimplex> keys =
      new ArrayList<>(preparedSites().keySet());
    keys.sort(
      (z0, z1) -> embedding(z0).compareTo(embedding(z1)));
    _sortedSiteKeys = keys; }

  //--------------------------------------------------------------------

  private final Set<TwoSimplex> _faces = new HashSet<>();
  @Override
  public final Set<TwoSimplex> faces () { return _faces; }

  @Override
  public final void addFace (final TwoSimplex f) {
    BWDelaunayBuilder.super.addFace(f);
    lastFace(f); }

  //--------------------------------------------------------------------
  // indexes
  //--------------------------------------------------------------------

  private final Map<DirectedOneSimplex,TwoSimplex> _edgeFace =
    new HashMap<>();

  @Override
  public final Map<DirectedOneSimplex,TwoSimplex> edgeFace () {
    return _edgeFace; }

  //--------------------------------------------------------------------

  private final Map<TwoSimplex, List<DirectedOneSimplex>> _faceEdges =
    new HashMap<>();

  @Override
  public final Map<TwoSimplex,List<DirectedOneSimplex>> faceEdges () {
    return _faceEdges; }

  //--------------------------------------------------------------------

  private final Map<DirectedOneSimplex,ZeroSimplex> _adjacent =
    new HashMap<>();

  @Override
  public final Map<DirectedOneSimplex,ZeroSimplex> oppositeVertexes () {
    return _adjacent; }

  //--------------------------------------------------------------------

  private static final
  BiFunction<TwoSimplex, Map<ZeroSimplex,VectorD2>, TriangleR2>
    PREDICATE_BUILDER = TriangleD2BF2::from;

  public final
  BiFunction<TwoSimplex, Map<ZeroSimplex,VectorD2>, TriangleR2>
  predicateBuilder () { return PREDICATE_BUILDER; }

  // predicate cache
  private final Map<TwoSimplex,TriangleR2> _predicates = new HashMap<>();
  private final Map<TwoSimplex,TriangleR2> predicates () {
    return _predicates; }
  public final TriangleR2 predicate (final TwoSimplex f) {
    if (predicates().containsKey(f)) { return predicates().get(f); }
    final TriangleR2 p = predicateBuilder().apply(f,embedding());
    predicates().put(f,p);
    return p; }

  //--------------------------------------------------------------------

  private TwoSimplex _lastFace;
  private final TwoSimplex lastFace () {return _lastFace; }
  private final void lastFace (final TwoSimplex f) { _lastFace = f; }

  /** Find a face whose circumcircle contains the embedding of
   * <code>z</code>.
   */

  public final TwoSimplex locate (final ZeroSimplex site) {
    final Set<TwoSimplex> visited = new HashSet<>();
    final Stack<TwoSimplex> toVisit = new Stack<>();
    toVisit.push(lastFace());
    while (! toVisit.isEmpty()) {
      final TwoSimplex f = toVisit.pop();
      if (faces().contains(f) && (! visited.contains(f))) {
        visited.add(f);
        if (Util.inCircle(f, site, embedding())) {
          return f; }
        for (final DirectedOneSimplex e : faceEdges(f)) {
          final TwoSimplex rf = edgeFace(reverse(e));
          if (! ((null == rf) || visited.contains(rf))) {
            toVisit.push(rf); } } } }
    throw new UnsupportedOperationException(
      site + " -> " + embedding(site) +
        "\noutside all the circumcircles of the mesh:\n"
        + this); }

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
    for (final TwoSimplex f : c.faces()) {
      lastFace(f);
      addFace(f); } }

  //--------------------------------------------------------------------
  // Object
  //--------------------------------------------------------------------

  public String toString () {
    return DelaunayBuilder.toString(this); }

  //--------------------------------------------------------------------
  // construction
  //--------------------------------------------------------------------

  private RobustCDSBWDelaunayBuilder () { }

  /** Use <code>mesh</code> as the initial frame for the builder.
   * TODO: check that it's delaunay.
   */
  public static final BWDelaunayBuilder make (final TriangleMesh mesh) {
    final BWDelaunayBuilder b = new RobustCDSBWDelaunayBuilder();
    b.initialize(mesh);
    return b; }

//--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------

