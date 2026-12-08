package mop.java.geometry.delaunay.cdsbw;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Stack;
import java.util.function.BiFunction;

import mop.java.cmplx.DirectedOneSimplex;
import mop.java.cmplx.SimplicialComplex2D;
import mop.java.cmplx.TwoSimplex;
import mop.java.cmplx.ZeroSimplex;
import mop.java.geom.mesh.TriangleMesh;
import mop.java.geometry.delaunay.DelaunayBuilder;
import mop.java.geometry.delaunay.Util;
import mop.java.geometry.euclidean.VectorD2;
import mop.java.geometry.triangle.TriangleR2;

/** Delaunay triangulation,
 * after Cheng, Dey, Shewchuk discussion of Boyer-Watson, <br>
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

public interface BWDelaunayBuilder extends DelaunayBuilder {

  //--------------------------------------------------------------------
  // caches
  //--------------------------------------------------------------------

  public default DirectedOneSimplex reverse (final DirectedOneSimplex e) {
    // TODO: memoize
    return DirectedOneSimplex.make(e.z1(),e.z0()); }

  //--------------------------------------------------------------------
  // TODO: add directed edges to TwoSimplex?
  public Map<DirectedOneSimplex,TwoSimplex> edgeFace ();

  public default TwoSimplex edgeFace (final DirectedOneSimplex e) {
    return edgeFace().get(e); }

  //--------------------------------------------------------------------
  // TODO: add directed edges to TwoSimplex?
  public Map<TwoSimplex,List<DirectedOneSimplex>> faceEdges ();

  public default List<DirectedOneSimplex>
  faceEdges (final TwoSimplex f) { return faceEdges().get(f); }

  //--------------------------------------------------------------------
  /** map a directed edge to the other vertex of its face,
   * if there is one.
   */
  public Map<DirectedOneSimplex,ZeroSimplex> oppositeVertexes ();

  public default ZeroSimplex
  oppositeVertex (final DirectedOneSimplex e) {
    return oppositeVertexes().get(e); }

  //--------------------------------------------------------------------
  public default void
  updateCaches (final TwoSimplex f) {
    final ZeroSimplex z0 = f.z0();
    final ZeroSimplex z1 = f.z1();
    final ZeroSimplex z2 = f.z2();
    final DirectedOneSimplex e01 = DirectedOneSimplex.make(z0,z1);
    final DirectedOneSimplex e12 = DirectedOneSimplex.make(z1,z2);
    final DirectedOneSimplex e20 = DirectedOneSimplex.make(z2,z0);
    oppositeVertexes().put(e01, z2);
    oppositeVertexes().put(e12, z0);
    oppositeVertexes().put(e20, z1);
    edgeFace().put(e01,f);
    edgeFace().put(e12,f);
    edgeFace().put(e20,f);
    faceEdges().put(f,List.of(e01,e12,e20)); }

  public default void
  clearCaches (final TwoSimplex f) {
    for (final DirectedOneSimplex e : faceEdges(f)) {
      oppositeVertexes().remove(e);
      edgeFace().remove(e); }
    faceEdges().remove(f); }

  //--------------------------------------------------------------------
  /** Function that maps an abstract face and its embedding to a
   * triangle predicate.
   */

  public default
  BiFunction<TwoSimplex,Map<ZeroSimplex,VectorD2>,TriangleR2>
  predicateBuilder () { throw new UnsupportedOperationException(); }

  //--------------------------------------------------------------------
  /** CDS: Add positively oriented triangle.
   * <br>
   * Throw an exception if triangle already present.
   * TODO: Ignore repeated additions of the same triangle?
   */

  public default void addFace (final TwoSimplex f) {
    // TODO: check orientation?
    assert ! faces().contains(f);
    // TODO: self hash to de-dupe multiple insertions?
    vertices().add(f.z0());
    vertices().add(f.z1());
    vertices().add(f.z2());
    updateCaches(f);
    faces().add(f); }

  //--------------------------------------------------------------------
  /** CDS: Delete positively oriented triangle. */

  public default void deleteFace (final TwoSimplex f) {
    assert faces().contains(f) : f + "\n" + faces();
    // TODO: is this necessary?
    clearCaches(f);
    faces().remove(f); }

  //--------------------------------------------------------------------
  // TODO: move to TwoSimplex
  private static TwoSimplex makeFace (final DirectedOneSimplex re,
                                      final ZeroSimplex z) {
    return TwoSimplex.make(re.z0(),z,re.z1()); }
  //--------------------------------------------------------------------

  public default void digCavity (final DirectedOneSimplex re,
                                 final ZeroSimplex site) {
    final TwoSimplex rf = edgeFace(re);
    if (null != rf) {
      if (Util.inCircle(rf, site, embedding())) {
        final ZeroSimplex x = oppositeVertex(re);
        deleteFace(rf);
        // TODO: are these the edges of the adjacent face?
        digCavity(DirectedOneSimplex.make(x,re.z1()), site);
        digCavity(DirectedOneSimplex.make(re.z0(),x), site); }
      else { addFace(makeFace(re, site)); } }
    else { addFace(makeFace(re, site)); } }

  //--------------------------------------------------------------------
  // TODO: reorder args to match (face, site) convention

  public default void insertSite (final TwoSimplex f,
                                  final ZeroSimplex site) {
    final List<DirectedOneSimplex> edges = faceEdges(f);
    deleteFace(f);
    for (final DirectedOneSimplex e : edges) {
      digCavity(reverse(e),site); }  }

  //--------------------------------------------------------------------

  public TwoSimplex lastFace ();
  public void lastFace (final TwoSimplex f);

  public Map<TwoSimplex,TriangleR2> predicates ();
  public default TriangleR2 predicate (final TwoSimplex f) {
    TriangleR2 p =  predicates().get(f);
    if (null==p) {
      p = predicateBuilder().apply(f,embedding());
      predicates().put(f,p); }
    return p; }

  /** Find a face whose circumcircle contains the embedding of
   * <code>z</code>.
   */

  public default TwoSimplex locate (final ZeroSimplex site) {
    final Set<TwoSimplex> visited = new HashSet<>();
    final Stack<TwoSimplex> toVisit = new Stack<>();
    toVisit.push(lastFace());
    while (! toVisit.isEmpty()) {
      final TwoSimplex f = toVisit.pop();
      if (faces().contains(f) && (! visited.contains(f))) {
        visited.add(f);
        final TriangleR2 pred = predicate(f);
        if (0 < pred.inCircle(embedding(site))) { return f; }
        for (final DirectedOneSimplex e : faceEdges(f)) {
          final TwoSimplex rf = edgeFace(reverse(e));
          if (! ((null == rf) || visited.contains(rf))) {
            toVisit.push(rf); } } } }
    throw new UnsupportedOperationException(
      site + " -> " + embedding(site) +
        "\noutside all the circumcircles of the mesh:\n"
        + this); }

  //--------------------------------------------------------------------

  public default void insert (final ZeroSimplex z) {
    if (vertices().contains(z)) { return; }
    final TwoSimplex f = locate(z);
    insertSite(f, z); }

  //--------------------------------------------------------------------
  // DelaunayBuilder
  //--------------------------------------------------------------------

  @Override
  public default void initialize (final TriangleMesh mesh) {
    // check for any previous initialization
    assert embedding().isEmpty();
    assert vertices().isEmpty();
    assert faces().isEmpty();
    embed(mesh);
    final var c = (SimplicialComplex2D) mesh.cmplx();
    vertices().addAll(c.vertices());
    for (final TwoSimplex f : c.faces()) { addFace(f); } }

  @Override
  public default String name () {
    final TwoSimplex f = faces().iterator().next();
    return DelaunayBuilder.super.name() + ":" + predicate(f).name(); }
  //--------------------------------------------------------------------
} // end interface
//--------------------------------------------------------------------

