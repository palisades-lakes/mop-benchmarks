package mop.java.geometry.delaunay.jts;

/** Convert the two-simplexes (faces)
 * of a <code>SimpllcialComplex2D</code>
 * into a <code>QuadEdge</code> structure.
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
 * @version 2026-11-28
 */
public final class QuadEdgeTranslator<QuadEdge>
//  implements MeshTranslator
{
//
//  //--------------------------------------------------------------------
//
//  private final MeshIndex _index;
//  public final MeshIndex index () { return _index; }
//
//  //--------------------------------------------------------------------
//  // map DirectedOneSimplex's to corresponding primal QuadEdges
//
//  private final Map<DirectedOneSimplex,QuadEdge> _quadedge = new HashMap<>();
//  private final Map<DirectedOneSimplex,QuadEdge> quadedge () {
//    return _quadedge; }
//  private final QuadEdge getQuadEdge (final DirectedOneSimplex e) {
//    return quadedge().get(e); }
//  private final void putQuadEdge (final DirectedOneSimplex e,
//                               final QuadEdge q) {
//    if (! quadedge().containsKey(e)) { quadedge().put(e,q); } }
//
//  //--------------------------------------------------------------------
//  /** create the <code>QuadEdge</code> quartet corresponding to the
//   * <code>DirectedOneSimplex</code>;
//   * return the primal <code>QuadEdge</code>,
//   * which links to the other 3.
//   */
//
//  private final QuadEdge makeQuartet (final DirectedOneSimplex e) {
//    return QuadEdge.makeEdge(e.z0(),e.z1()); }
//
//  /** Return the primal <code>QuadEdges</code>s representing a completed
//   * version of the input <code>SimplicialComplex2D</code>.
//   * <br>
//   * Usually one <code>QuadEdge</code> is enough to link into the mesh,
//   * but multiple may be necessary if the corresponding manifold is
//   * not connected.
//   */
//  public final Set<QuadEdge> build () {
//    index().indexFaces();
//    index().linkVertexNeighbors();
//    final Set<QuadEdge> qEdges = new HashSet<>();
//    // initial QuadEdge's only carry the origin and sym links
//    for (final DirectedOneSimplex e : index().dedges()) {
//      // create quartets for interior edges only
//      // necessary for LischinskiIncrementalBuilder to correclty
//      // distinguish 'inside' vs 'outside' initial frame.
//      // TODO: modify LischinskiIncrementalBuilder to work without
//      //  an initial frame enclosing all future site insertions!
//      if (index().isInterior(e)) {
//        final DirectedOneSimplex r  = index().getReverse(e);
//        if (! (quadedge().containsKey(e) || quadedge().containsKey(r))) {
//          final QuadEdge q = makeQuartet(e);
//          putQuadEdge(e, q);
//          putQuadEdge(r, q.sym());
//          qEdges.add(q); } } }
//    // Stitch QuadEdges together via next links
//    for (final DirectedOneSimplex e : index().dedges()) {
//      final QuadEdge q = getQuadEdge(e);
//      final QuadEdge qn = getQuadEdge(index().getNext(e));
//      assert null != qn;
//      q.setNext(qn);
//      final QuadEdge r = q.rot();
//      final QuadEdge p = getQuadEdge(index().getPrev(e));
//      assert null != p;
//      final QuadEdge rn = p.rot().sym();
//      r.setNext(rn); }
//    return qEdges; }
//
////--------------------------------------------------------------------
//// construction
////--------------------------------------------------------------------
//
//  private QuadEdgeTranslator (final MeshIndex index) {
//    this._index = index; }
//
//  public static final QuadEdgeTranslator
//  make (final SimplicialComplex2D cmplx) {
//    return new QuadEdgeTranslator(MeshIndex.make(cmplx)); }

  //--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------
