package mop.java.geometry.delaunay;

import java.util.Map;
import java.util.function.BiFunction;

import clojure.lang.IFn;
import mop.java.cmplx.SimplicialComplex2D;
import mop.java.cmplx.TwoSimplex;
import mop.java.cmplx.ZeroSimplex;
import mop.java.geom.mesh.TriangleMesh;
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
 * @version 2026-12-01
 */

public interface BWDelaunayBuilder extends DelaunayBuilder {

  //--------------------------------------------------------------------
  /** Function that maps an abstract face and its embedding to a
   * triangle predicate.
   */

  public default
  BiFunction<TwoSimplex,Map<ZeroSimplex,VectorD2>,TriangleR2>
  predicateBuilder () { throw new UnsupportedOperationException(); }

// --Commented out by Inspection START (10/25/2026 14:09):
//  public default TriangleR2 predicate (final TwoSimplex f) {
//    throw new UnsupportedOperationException(); }
// --Commented out by Inspection STOP (10/25/2026 14:09)

  //--------------------------------------------------------------------
  /**
   * CDS: Add positively oriented triangle.
   * <br>
   * Throw an exception if triangle already present.
   * TODO: Ignore repeated additions of the same triangle?
   */

  public default void addTriangle (final ZeroSimplex z0,
                                   final ZeroSimplex z1,
                                   final ZeroSimplex z2) {
    // TODO: check orientation?
    final TwoSimplex t = TwoSimplex.make(z0,z1,z2);
    //System.out.println("add: " + t);
    // TODO: self hash to de-dupe multiple insertions?
    assert ! faces().contains(t);
    vertices().add(z0);
    vertices().add(z1);
    vertices().add(z2);
    faces().add(t); }

// --Commented out by Inspection START (10/25/2026 14:08):
//  public default void addTriangle (final TwoSimplex f) {
//    // TODO: self hash to de-dupe multiple insertions?
//    assert ! faces().contains(f);
//    vertices().add(f.z0());
//    vertices().add(f.z1());
//    vertices().add(f.z2());
//    faces().add(f); }
// --Commented out by Inspection STOP (10/25/2026 14:08)

  /** CDS: Delete positively oriented triangle. */
  public default void deleteTriangle (final TwoSimplex t) {
    assert faces().contains(t);
    //System.out.println("delete: " + t);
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
  // TODO: memoize vertex to edge?
  // TODO: soft cache edge objects independent of faces?
  /** CDS: Return an edge <code>z1,z2</code>
   * such that <code>(z0,z1,z2)</code>
   * is a positively oriented triangle.
   * <br>
   * Throw an exception if no such face.
   */

//  public default DirectedOneSimplex adjacent (final ZeroSimplex z) {
//    for (final TwoSimplex t : faces()) {
//      if (t.z0().equals(z)) { return DirectedOneSimplex.make(t.z1(),t.z2()); }
//      if (t.z1().equals(z)) { return DirectedOneSimplex.make(t.z2(),t.z0()); }
//      if (t.z2().equals(z)) { return DirectedOneSimplex.make(t.z0(),t.z1()); } }
//    throw new UnsupportedOperationException(
//      "no face with vertex:" + z); }

  //--------------------------------------------------------------------

  public default void digCavity (final ZeroSimplex u,
                                 final ZeroSimplex v,
                                 final ZeroSimplex w) {
    //System.out.println("digCavity: " + u + ", " + v + ", " + w);
      //System.out.println("faces: " + faces());
    final ZeroSimplex x = adjacent(w,v);
    //System.out.println("adjacent(" + w + "," + v + ") -> " + x);
    if (null != x) {
      if (Util.inCircle(u, v, w, x, embedding())) {
        deleteTriangle(w,v,x);
        digCavity(u,v,x);
        digCavity(u,x,w); }
      else { addTriangle(u,v,w); } }
    else { addTriangle(u,v,w); } }

  //--------------------------------------------------------------------
  // TODO: reorder args to match (face, site) convention
//  /** <code>z</code> is the vertex to insert.
//   * <code>z0,z1,z2</code> the vertices of a (positively)
//   * oriented face whose circumcircle includes <code>z</code>
//   * (using the current embedding of the vertices).
//   */
//
//  public default void insertVertex (final ZeroSimplex u,
//                                    final ZeroSimplex v,
//                                    final ZeroSimplex w,
//                                    final ZeroSimplex x) {
//    deleteTriangle(v,w,x);
//    digCavity(u,v,w);
//    digCavity(u,w,x);
//    digCavity(u,x,v); }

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
      if (Util.inCircle(t.z0(), t.z1(), t.z2(), z, embedding())) {
        return t; } }
    throw new UnsupportedOperationException(
      z + " -> " + embedding(z) +
        "\noutside all the circumcircles of the mesh:\n"
    + this); }

  //--------------------------------------------------------------------

  public default void insert (final ZeroSimplex z) {
    if (vertices().contains(z)) {
      //System.out.println(this + "\n" + z + " already in mesh");
      //new Throwable().printStackTrace();
      return; }
    final TwoSimplex t = locate(z);
    //System.out.println("locate(" + z + ") -> " + t);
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
    final var c = (SimplicialComplex2D) mesh.cmplx();
    final IFn e = mesh.embedding();
    for (final ZeroSimplex z : c.vertices()) {
      embed(z,(VectorD2) e.invoke(z)); }
    vertices().addAll(c.vertices());
    faces().addAll(c.faces()); }

  //--------------------------------------------------------------------
} // end interface
//--------------------------------------------------------------------

