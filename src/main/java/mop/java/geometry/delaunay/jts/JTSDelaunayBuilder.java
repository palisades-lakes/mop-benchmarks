package mop.java.geometry.delaunay.jts;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import javafx.scene.paint.Color;
import mop.java.cmplx.TwoSimplex;
import mop.java.cmplx.ZeroSimplex;
import mop.java.geom.mesh.TriangleMesh;
import mop.java.geometry.delaunay.DelaunayBuilder;
import mop.java.geometry.delaunay.Site;
import mop.java.geometry.euclidean.VectorD2;
import org.locationtech.jts.triangulate.quadedge.Vertex;

/** Customize
 * <a href="https://github.com/locationtech/jts/blob/master/modules/core/src/main/java/org/locationtech/jts/triangulate/DelaunayTriangulationBuilder.java">
 * JTSDelaunayBuilder</a>
 * for mop test framework, etc.
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-17
 */
public final class JTSDelaunayBuilder implements DelaunayBuilder {

	private QuadEdgeSubdivision qes = null;
	private IncrementalDelaunayTriangulator idt = null;

	//--------------------------------------------------------------------
	// DelaunayBuilder
	//--------------------------------------------------------------------

	@Override
	public final Color color () { return Color.web("#88888888"); }

	//--------------------------------------------------------------------

	private final Map<ZeroSimplex,VectorD2> _embedding =
    new HashMap<>();

	@Override
	public final Map<ZeroSimplex,VectorD2> embedding () {
		return _embedding; }

	/** Map between abstract zero simplexes and JTS vertexes.
	 * Needs to be consistent with <code>embedding</code>.
	 */
	private final BiMap<ZeroSimplex,Vertex> _z2v =
		HashBiMap.create();
	private final BiMap<ZeroSimplex,Vertex> z2v () {
		return _z2v; }

	private final List<Vertex> _vertexes = new ArrayList<>();
	private final List<Vertex> vertexes () { return _vertexes; }

	@Override
	public final void prepareSites (final List<Site> sites) {
    for (final Site s : sites) {
			embed(s.z(),s.p());
			final Vertex v = QuadEdgeTranslator.toVertex(s.p());
			vertexes().add(v);
			z2v().put(s.z(),v); } }

	@Override
	public final void insertPreparedSites () {
		idt.insertSites(vertexes()); }

	@Override
	public final void initialize (final TriangleMesh mesh) {
		assert null == qes;
		assert null == idt;
		embed(mesh);
		qes = new QuadEdgeSubdivision(mesh, 0.0);
		z2v().putAll(qes.z2v());
		idt = new IncrementalDelaunayTriangulator(qes); }

	//--------------------------------------------------------------------
	// construction
	//--------------------------------------------------------------------

	public JTSDelaunayBuilder () { }

	public static final JTSDelaunayBuilder
	make (final TriangleMesh mesh) {
		final JTSDelaunayBuilder dtb = new JTSDelaunayBuilder();
		dtb.initialize(mesh);
		return dtb; }

	public final Set<TwoSimplex> twoSimplexes () {
		qes.z2v().putAll(z2v());
		return qes.twoSimplexes(); }

	//--------------------------------------------------------------------
}
