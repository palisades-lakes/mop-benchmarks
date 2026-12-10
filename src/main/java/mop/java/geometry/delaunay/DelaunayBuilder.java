package mop.java.geometry.delaunay;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import clojure.lang.IFn;
import javafx.scene.paint.Color;
import mop.java.cmplx.SimplicialComplex2D;
import mop.java.cmplx.TwoSimplex;
import mop.java.cmplx.ZeroSimplex;
import mop.java.geom.mesh.TriangleMesh;
import mop.java.geometry.euclidean.VectorD2;
import mop.java.jfx.JFX;
import mop.java.util.IFnWrapper;

/** A minimal Delaunay triangulation interface,
 * supporting output as embedded 2D simplicial complex.
 *
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-07
 */

public interface DelaunayBuilder {

  /** Color to distinguish implementations when displayed together.
   */
  public default Color color () { return JFX.MESH_COLOR; }

  //--------------------------------------------------------------------

  public default Set<ZeroSimplex> zeroSimplexes () {
    throw new UnsupportedOperationException(); }

  public default Set<TwoSimplex> twoSimplexes () {
    throw new UnsupportedOperationException(); }

  //public default int nFaces () { return faces().size(); }

  //--------------------------------------------------------------------

  // TODO: remove this? Guarantee return immutable map?

  /** Embedding in <code>VectorD2</code> 'space' of both
   * frame and inserted vertices.
   */
  public Map<ZeroSimplex, VectorD2> embedding ();

  /** Get the embedding for <code>z</code>. <br>
   * Throw an exception if no embedding exists.<br>
   */
  public default VectorD2 embedding (final ZeroSimplex z) {
    return embedding().get(z); }

  /** Add an embedding for <code>z</code>. <br>
   * Throw an exception if embedding already exists.<br>
   * TODO: no exception if matches existing embedding?
   */
  public default void embed (final ZeroSimplex z, final VectorD2 p) {
    // TODO: Map implementation that allows adding.
    //  but not modifying entries?
    final Object previous = embedding().putIfAbsent(z,p);
    assert (null == previous); }

  public default void embed (final TriangleMesh mesh) {
    final Set<ZeroSimplex> zs = mesh.cmplx().vertices();
    final IFn ef = mesh.embedding();
    for (final ZeroSimplex z : zs) {
      embed(z,(VectorD2) ef.invoke(z)); }  }

  //--------------------------------------------------------------------
  /** Partial representation of a set of sites
   * (embedded <code>ZeroSimplex</code>'s) to be inserted into the
   * Delaunay mesh.
   * <code>prepareSites()</code>  clears this map and overwrites it.
   * <br>
   * TODO: Allow incremental updates? Prevent 2nd call?
   * TODO: remove this? Guarantee immutable map?
   */
  public default Map<ZeroSimplex, VectorD2> preparedSites () {
    // TODO: doesn't work for JTS code. will revert to single insertion
    //   at some point.
    throw new UnsupportedOperationException(); }

  //--------------------------------------------------------------------

  public default List<ZeroSimplex> sortedSiteKeys () {
    final ArrayList<ZeroSimplex> keys =
      new ArrayList<>(preparedSites().keySet());
    Collections.sort(keys);
    return keys; }

  //--------------------------------------------------------------------
  /** Discard existing state.
   * Copy embedding from the <code>mesh</code>.
   * Create a new (quadedge, halfedge, etc.) mesh data structure
   * equivalent to the <code>mesh</code>.
   */

  public void initialize (final TriangleMesh mesh);

  //--------------------------------------------------------------------
  /** Assumes <code>embedding(z)</code> not null.
   * Some builders do not permit inserting single unprepared sites.
   */

  public default void insert (final ZeroSimplex z) {
    throw new UnsupportedOperationException(); }

//  // TODO: insert point set, embedding map?
//  /** Assumes all the zero simplexes have embeddings. */
//  public default void insert (final Set<ZeroSimplex> zs) {
//    for (final ZeroSimplex z : zs) { insert(z); } }
//
//  //--------------------------------------------------------------------
//
//  public default void insertPoint (final VectorD2 p) {
//    final ZeroSimplex z = ZeroSimplex.make("p");
//    embed(z,p);
//    insert(z); }
//
  //--------------------------------------------------------------------
  /** Convert the <code>sites</code> into whatever form the builder
   * uses internally, creating whatever data structures might be needed
   * to convert the end result into a <code>TriangleMesh</code>,
   * that is, a <code>SimplicialComplex2D</code> embedded in
   * <code>VectorD2</code> 'space'.
   * <br>
   * A site is input as a pair of
   * <code>ZeroSimplex</code> and location <code>VectorD2</code>.
   * Requiring the sites to be passed in as embedded
   * <code>ZeroSimplex</code>'s makes it easier to compare the
   * resulting <code>TriangleMesh</code>'s across different
   * Delaunay algorithms/implementations.
   * <br>
   * This will be followed with a call to
   * <code>insertPreparedSites()</code>, which will update the internal
   * representation of the Delaunay triangulation of all those sites.
   * <br>
   * This is not a natural way to break up the triangulation process.
   * I am doing it so that I can time triangulation separately from
   * the conversion between whatever representation is optimal
   * for each builder and my preferred input/output as
   * <code>VectorD2</code>, <code>SimplicialCompllex2D</code>,
   * and <code>TriangleMesh</code>.
   * <br>
   * At present, this is only necessary for the JTS builder.
   * Unless that has clear speed advantages, I expect to revert to
   * single <code>VectorD2</code> site insert.
   * <br>
   * WARNING: should only be called once. Implementors should
   * have some state allowing an exception to the thrown on a 2nd call.
   */

  public default void
  prepareSites (final Map<ZeroSimplex,VectorD2> sites) {
    assert preparedSites().isEmpty();
    preparedSites().putAll(sites);
    embedding().putAll(sites); }

  /** Insert all the prepared sites.
   * <br>
   * This is not a natural way to break up the triangulation process.
   * I am doing it so that I can time triangulation separately from
   * the conversion between whatever representation is optimal
   * for each builder and my preferred input/output as
   * <code>VectorD2</code>, <code>SimplicialCompllex2D</code>,
   * and <code>TriangleMesh</code>.
   * <br>
   * At present, this is only necessary for the JTS builder.
   * Unless that has clear speed advantages, I expect to revert to
   * single <code>VectorD2</code> site insert.
   * <br>
   * WARNING: should only be called once. Implementors should
   * have some state allowing an exception to the thrown on a 2nd call.
   */

  public default void insertPreparedSites () {
    // assumes preparedSites have been added to the embedding()
    for (final ZeroSimplex z : sortedSiteKeys()) { insert(z); } }

  //--------------------------------------------------------------------
  // emit mesh
  //--------------------------------------------------------------------
  /** Emit the triangle mesh corresponding to the current state of the
   * builder.
   * <br>
   * TODO: cache last value and stateChanged to avoid rebuilding
   *  rebuilding the same mesh? Not really a likely scenario.
   */

  public default TriangleMesh emitMesh () {
    final SimplicialComplex2D cmplx = SimplicialComplex2D.make(
      twoSimplexes());
    final IFn z2p = IFnWrapper.make(embedding());
    return TriangleMesh.make(cmplx,z2p); }

  //--------------------------------------------------------------------
  // Object
  //--------------------------------------------------------------------

  public default String name () {
    return getClass().getSimpleName(); }

  public static String toString (final DelaunayBuilder builder) {
    return
      builder.name() + ":\n"
        + "faces: " + builder.twoSimplexes() + "\n"
        + "vertices: " + builder.zeroSimplexes() + "\n"
        + "embedding:" + builder.embedding(); }

  //--------------------------------------------------------------------
} // end interface
//--------------------------------------------------------------------

