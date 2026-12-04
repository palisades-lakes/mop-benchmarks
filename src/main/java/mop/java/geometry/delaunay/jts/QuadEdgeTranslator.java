package mop.java.geometry.delaunay.jts;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import clojure.lang.IFn;
import com.google.common.collect.ImmutableBiMap;
import mop.java.cmplx.DirectedOneSimplex;
import mop.java.cmplx.SimplicialComplex2D;
import mop.java.cmplx.ZeroSimplex;
import mop.java.geom.mesh.TriangleMesh;
import mop.java.geometry.delaunay.IndexSimplicialComplex2D;
import mop.java.geometry.delaunay.MeshTranslator;
import mop.java.geometry.euclidean.VectorD2;
import org.locationtech.jts.geom.CoordinateXY;
import org.locationtech.jts.triangulate.quadedge.QuadEdge;
import org.locationtech.jts.triangulate.quadedge.Vertex;

/** Convert the two-simplexes (faces)
 * of a <code>SimpllcialComplex2D</code>
 * into a JTS <code>Quaddge</code> structure.
 * Dangling one and zero simplexes are ignored.
 * The faces must form an oriented manifold with boundary.
 * The resulting <code>QuadEdge</code> structure will be a connected,
 * oriented manifold <em>without</em> boundary, with triangular faces
 * corresponding to the simplicial complex's faces,
 * and possibly non-triangular 'exterior' faces closing boundary
 * loops.
 * <br>
 * TODO: is it really true that the resulting <code>QuadEdge</code>
 *  will always be connected, and so can be represented by one
 *  <code>QuadEdge</code>?
 * <br>
 * Essentially constructing a half-edge mesh,
 * via <code>Map</code>s rather than direct references.
 * <br>
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-03
 */
public final class QuadEdgeTranslator implements MeshTranslator<QuadEdge> {

  //--------------------------------------------------------------------

  private final IndexSimplicialComplex2D _index;
  public final IndexSimplicialComplex2D index () { return _index; }

  //--------------------------------------------------------------------
  // TODO: move to JTS utility class

  private static final CoordinateXY toCoordinate (final VectorD2 p) {
    return new CoordinateXY(p.x(), p.y()); }

  public static final Vertex toVertex (final VectorD2 p) {
    return new Vertex(toCoordinate(p)); }

  //--------------------------------------------------------------------

  private final ImmutableBiMap<ZeroSimplex,Vertex> _z2v;
  public final ImmutableBiMap<ZeroSimplex,Vertex> z2v () {
    return _z2v; }

  private final Vertex z2v (final ZeroSimplex z) {
    return z2v().get(z); }

  //--------------------------------------------------------------------
  // map DirectedOneSimplex's to corresponding primal QuadEdges

  private final Map<DirectedOneSimplex,QuadEdge> _quadedge
    = new HashMap<>();
  private final Map<DirectedOneSimplex,QuadEdge> quadedge () {
    return _quadedge; }
  private final QuadEdge getQuadEdge (final DirectedOneSimplex e) {
    return quadedge().get(e); }
  private final void putQuadEdge (final DirectedOneSimplex e,
                                  final QuadEdge q) {
    if (! quadedge().containsKey(e)) { quadedge().put(e,q); } }

  //--------------------------------------------------------------------
  /** create the <code>QuadEdge</code> quartet corresponding to the
   * <code>DirectedOneSimplex</code>;
   * return the primal <code>QuadEdge</code>,
   * which links to the other 3.
   */

  private final QuadEdge makeQuartet (final DirectedOneSimplex e) {
    return QuadEdge.makeEdge(z2v(e.z0()),z2v(e.z1())); }

  /** Return the primal <code>QuadEdges</code>s representing a completed
   * version of the input <code>SimplicialComplex2D</code>.
   * <br>
   * Usually one <code>QuadEdge</code> is enough to link into the mesh,
   * but multiple may be necessary if the corresponding manifold is
   * not connected.
   */
  public final Set<QuadEdge> translate () {
    index().indexFaces();
    index().linkVertexNeighbors();
    final Set<QuadEdge> qEdges = new HashSet<>();
    // initial QuadEdge's only carry the origin and sym links
    for (final DirectedOneSimplex e : index().dedges()) {
      // create quartets for interior edges only
      // necessary for HLischinskiIncrementalBuilder to correclty
      // distinguish 'inside' vs 'outside' initial frame.
      // TODO: modify HLischinskiIncrementalBuilder to work without
      //  an initial frame enclosing all future site insertions!
      if (index().isInterior(e)) {
        final DirectedOneSimplex r  = index().getReverse(e);
        if (! (quadedge().containsKey(e) || quadedge().containsKey(r))) {
          final QuadEdge q = makeQuartet(e);
          putQuadEdge(e, q);
          putQuadEdge(r, q.sym());
          qEdges.add(q); } } }
    // Stitch QuadEdges together via next links
    for (final DirectedOneSimplex e : index().dedges()) {
      final QuadEdge q = getQuadEdge(e);
      final QuadEdge qn = getQuadEdge(index().getNext(e));
      assert null != qn;
      q.setNext(qn);
      final QuadEdge r = q.rot();
      final QuadEdge p = getQuadEdge(index().getPrev(e));
      assert null != p;
      final QuadEdge rn = p.rot().sym();
      r.setNext(rn); }
    return qEdges; }

//--------------------------------------------------------------------
// construction
//--------------------------------------------------------------------

  private
  QuadEdgeTranslator (final IndexSimplicialComplex2D index,
                      final ImmutableBiMap<ZeroSimplex,Vertex> z2v) {
    _index = index;
    _z2v = z2v; }

  public static final QuadEdgeTranslator
  make (final TriangleMesh mesh) {

    final SimplicialComplex2D c = (SimplicialComplex2D) mesh.cmplx();
    final Set<ZeroSimplex> zs = c.vertices();

    final IFn e = mesh.embedding();
    final ImmutableBiMap.Builder<ZeroSimplex,Vertex> b =
      ImmutableBiMap.builderWithExpectedSize(zs.size());
    for (final ZeroSimplex z : zs) {
      b.put(z,toVertex((VectorD2) e.invoke(z))); }

    final IndexSimplicialComplex2D index =
      IndexSimplicialComplex2D.make(c);

    return new QuadEdgeTranslator(index,b.build()); }

  //--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------
