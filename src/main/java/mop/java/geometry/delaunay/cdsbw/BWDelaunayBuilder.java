package mop.java.geometry.delaunay.cdsbw;

import java.util.List;
import java.util.Map;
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
 * @version 2026-12-05
 */

public interface BWDelaunayBuilder extends DelaunayBuilder {

  // TODO: add directed edges to TwoSimplex?
  public Map<TwoSimplex,List<DirectedOneSimplex>> faceEdges ();
  public default List<DirectedOneSimplex>
  faceEdges (final TwoSimplex t) { return faceEdges().get(t); }

  /** map a directed edge to the other vertex of its face,
   * if there is one.
   */
  public Map<DirectedOneSimplex,ZeroSimplex> adjacentVertexes ();
  public default ZeroSimplex
  adjacentVertex (final DirectedOneSimplex e) {
    return adjacentVertexes().get(e); }
  public default void putAdjacentVertex (final DirectedOneSimplex e,
                                         final ZeroSimplex z) {
    adjacentVertexes().put(e,z); }

  public default void
  updateCaches (final TwoSimplex t) {
    final ZeroSimplex z0 = t.z0();
    final ZeroSimplex z1 = t.z1();
    final ZeroSimplex z2 = t.z2();
    final DirectedOneSimplex e01 = DirectedOneSimplex.make(z0,z1);
    final DirectedOneSimplex e12 = DirectedOneSimplex.make(z1,z2);
    final DirectedOneSimplex e20 = DirectedOneSimplex.make(z2,z0);
    putAdjacentVertex(e01,z2);
    putAdjacentVertex(e12,z0);
    putAdjacentVertex(e20,z1);
    faceEdges().put(t,List.of(e01,e12,e20)); }

  public default void
  clearCaches (final TwoSimplex t) {
    for (final DirectedOneSimplex e : faceEdges().get(t)) {
      adjacentVertexes().remove(e); }
    faceEdges().remove(t); }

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

  public default void addTriangle (final TwoSimplex t) {
    // TODO: check orientation?
    assert ! faces().contains(t);
    // TODO: self hash to de-dupe multiple insertions?
    vertices().add(t.z0());
    vertices().add(t.z1());
    vertices().add(t.z2());
    updateCaches(t);
    faces().add(t); }

  public default void addTriangle (final ZeroSimplex z0,
                                   final ZeroSimplex z1,
                                   final ZeroSimplex z2) {
    // TODO: check orientation?
    addTriangle(TwoSimplex.make(z0,z1,z2)); }

  /** CDS: Delete positively oriented triangle. */
  public default void deleteTriangle (final TwoSimplex t) {
    assert faces().contains(t);
    // TODO: is this necessary?
    clearCaches(t);
    faces().remove(t); }

  /** CDS: Delete positively oriented triangle. */
  public default void deleteTriangle (final ZeroSimplex z0,
                                      final ZeroSimplex z1,
                                      final ZeroSimplex z2) {
    // TODO: eliminate ephemeral instance?
    // NOTE: only one face in set for any even permutation of vertices
    deleteTriangle(TwoSimplex.make(z0,z1,z2)); }

  //--------------------------------------------------------------------
  // TODO: is 'opposite' a better name than 'adjacent'?
  // TODO: memoize?
  /** CDS: Return a vertex <code>z2</code>
   * such that <code>(z0,z1,z2)</code>
   * is a positively oriented triangle.
   * <br>
   * Throw an exception if no such face.
   */

  public default ZeroSimplex adjacent (final ZeroSimplex z0,
                                       final ZeroSimplex z1) {
    // TODO: should be unique --- unit test to check
    for (final TwoSimplex t : faces()) {
      if (z0.equals(t.z0()) && z1.equals(t.z1())) { return t.z2(); }
      if (z0.equals(t.z1()) && z1.equals(t.z2())) { return t.z0(); }
      if (z0.equals(t.z2()) && z1.equals(t.z0())) { return t.z1(); } }
    return null; }

  //--------------------------------------------------------------------

  public default void digCavity (final ZeroSimplex u,
                                 final ZeroSimplex z0,
                                 final ZeroSimplex z1) {
    final ZeroSimplex x = adjacent(z1,z0);
    if (null != x) {
      if (Util.inCircle(u, z0, z1, x, embedding())) {
        deleteTriangle(z1,z0,x);
        digCavity(u,z0,x);
        digCavity(u,x,z1); }
      else { addTriangle(u,z0,z1); } }
    else { addTriangle(u,z0,z1); } }

  //--------------------------------------------------------------------
  // TODO: reorder args to match (face, site) convention

  public default void insertVertex (final ZeroSimplex u,
                                    final TwoSimplex t) {
    deleteTriangle(t);
    digCavity(u,t.z0(),t.z1());
    digCavity(u,t.z1(),t.z2());
    digCavity(u,t.z2(),t.z0()); }

  //--------------------------------------------------------------------
  /** Find a face whose circumcircle contains the embedding of
   * <code>z</code>.
   */

  public default TwoSimplex locate (final ZeroSimplex z) {
    // Brute force
    for (final TwoSimplex t : faces()) {
      if (Util.inCircle(t, z, embedding())) { return t; } }
    throw new UnsupportedOperationException(
      z + " -> " + embedding(z) +
        "\noutside all the circumcircles of the mesh:\n"
        + this); }

  //--------------------------------------------------------------------

  public default void insert (final ZeroSimplex z) {
    if (vertices().contains(z)) { return; }
    final TwoSimplex t = locate(z);
    insertVertex(z,t); }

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
    for (final TwoSimplex f : c.faces()) { addTriangle(f); } }

  //--------------------------------------------------------------------
} // end interface
//--------------------------------------------------------------------

