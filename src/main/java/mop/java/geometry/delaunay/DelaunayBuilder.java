package mop.java.geometry.delaunay;

import clojure.lang.IFn;
import mop.java.cmplx.SimplicialComplex2D;
import mop.java.cmplx.TwoSimplex;
import mop.java.cmplx.ZeroSimplex;
import mop.java.geom.mesh.TriangleMesh;
import mop.java.geometry.euclidean.VectorD2;
import mop.java.util.IFnWrapper;

import java.util.Map;
import java.util.Set;

/** A minimal Delaunay triangulation interface,
 * supporting output as embedded 2D simplicial complex.
 *
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-11-24
 */

public interface DelaunayBuilder {

  public default Set<ZeroSimplex> vertices () {
    throw new UnsupportedOperationException(); }

  public default Set<TwoSimplex> faces (){
    throw new UnsupportedOperationException(); }

  public default int nFaces () { return faces().size(); }

  /** Add an embedding for <code>z</code>. <br>
   * Throw an exception if embedding already exists.<br>
   * TODO: no exception if matches existing embedding?
   */
  public void embed (final ZeroSimplex z,
                     final VectorD2 p);

  /** Get the embedding for <code>z</code>. <br>
   * Throw an exception if no embedding exists.<br>
   */
  public VectorD2 embedding (final ZeroSimplex z);
  // TODO: remove this? Guarantee immutable map?
  public Map<ZeroSimplex, VectorD2> embedding ();

  //--------------------------------------------------------------------
  /** Assumes <code>embedding(z)</code> not null. */
  public void insert (final ZeroSimplex z);

  // TODO: insert point set, embedding map?
  /** Assumes all the zero simplexes have embeddings. */
  public default void insert (final Set<ZeroSimplex> zs) {
    for (final ZeroSimplex z : zs) { insert(z); } }

  //--------------------------------------------------------------------

  public default void insertPoint (final VectorD2 p) {
    final ZeroSimplex z = ZeroSimplex.make("p");
    embed(z,p);
    insert(z); }

  //--------------------------------------------------------------------
  // emit mesh
  //--------------------------------------------------------------------
  /** Emit the triangle mesh corresponding to the current state of the
   * builder.
   * <br>
   * TODO: cache last value and stateChanged to avoid rebuilding
   *  rebuilding the same mesh? Not really a likely scenario.
   */

  public default TriangleMesh build () {
    final SimplicialComplex2D cmplx = SimplicialComplex2D.make(faces());
    final IFn z2p = IFnWrapper.make(embedding());
    return TriangleMesh.make(cmplx,z2p); }

  //--------------------------------------------------------------------
  // Object
  //--------------------------------------------------------------------

  public static String toString (final DelaunayBuilder builder) {
    return
      builder.getClass().getSimpleName() + ":\n"
        + "faces: " + builder.faces() + "\n"
        + "vertices: " + builder.vertices() + "\n"
        + "embedding:" + builder.embedding(); }

  //--------------------------------------------------------------------
} // end interface
//--------------------------------------------------------------------

