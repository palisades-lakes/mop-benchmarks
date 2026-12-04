package mop.java.geometry.delaunay.jts;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import javafx.scene.paint.Color;
import mop.java.cmplx.ZeroSimplex;
import mop.java.geom.mesh.TriangleMesh;
import mop.java.geometry.delaunay.DelaunayBuilder;
import mop.java.geometry.euclidean.VectorD2;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.CoordinateArrays;
import org.locationtech.jts.geom.CoordinateList;
import org.locationtech.jts.geom.Envelope;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryCollection;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.MultiLineString;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.triangulate.quadedge.Vertex;

/** Customize
 * <a href="https://github.com/locationtech/jts/blob/master/modules/core/src/main/java/org/locationtech/jts/triangulate/DelaunayTriangulationBuilder.java">
 * JTSDelaunayBuilder</a>
 * for mop test framework, etc.
 */
public final class JTSDelaunayBuilder
	implements DelaunayBuilder {

	private Collection siteCoords;
	private double tolerance = 0.0;
	private QuadEdgeSubdivision subdiv = null;
	private IncrementalDelaunayTriangulator triangulator = null;

	/**
	 * Creates a new triangulation builder.
	 *
	 */
	public JTSDelaunayBuilder ()
	{
	}

	//--------------------------------------------------------------------
	// DelaunayBuilder
	//--------------------------------------------------------------------

	@Override
	public final Color color () {
		return Color.web("#88FF8888"); }

	//--------------------------------------------------------------------

	private final Map<ZeroSimplex, VectorD2> _embedding =
    new HashMap<>();

	@Override
	public final Map<ZeroSimplex, VectorD2> embedding () {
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
	public final void
	prepareSites (final Map<ZeroSimplex,VectorD2> sites) {
    for (final ZeroSimplex z : sites.keySet()) {
			final VectorD2 p = sites.get(z);
			embed(z,p);
			final Vertex v = QuadEdgeTranslator.toVertex(p);
			vertexes().add(v);
			z2v().put(z,v); } }

	@Override
	public final void insertPreparedSites () {
		triangulator.insertSites(vertexes()); }

	@Override
	public final void initialize (final TriangleMesh mesh) {
		assert null == subdiv;
		assert null == triangulator;
		embed(mesh);
		subdiv = new QuadEdgeSubdivision(mesh,0.0);
		z2v().putAll(subdiv.z2v());
		triangulator = new IncrementalDelaunayTriangulator(subdiv); }

	public static final JTSDelaunayBuilder
	make (final TriangleMesh mesh) {
		final JTSDelaunayBuilder dtb = new JTSDelaunayBuilder();
		dtb.initialize(mesh);
		return dtb; }

	//--------------------------------------------------------------------
	/**
	 * Extracts the unique {@link Coordinate}s from the given {@link Geometry}.
   * Has the side effect of sorting the coordinates in XY order.
   * This significantly improves the robustness of Delaunay triangulation construction.
   *
	 * @param geom the geometry to extract from
	 * @return a sorted list of the unique Coordinates
	 */
	static final CoordinateList
	extractUniqueCoordinates (final Geometry geom) {
		if (geom == null)
			return new CoordinateList();

		Coordinate[] coords = geom.getCoordinates();
		return unique(coords);
	}

	/**
	 * Copies a list of coordinates and ensures they are unique.
	 * Has the side effect of sorting the coordinates in XY order.
	 * This significantly improves the robustness of Delaunay triangulation construction.
	 *
	 * @param coords a list of coordinates
	 * @return a sorted list of unique coordinates
	 */
	 static CoordinateList unique(Coordinate[] coords)
	{
	  Coordinate[] coordsCopy = CoordinateArrays.copyDeep(coords);
		Arrays.sort(coordsCopy);
		CoordinateList coordList = new CoordinateList(coordsCopy, false);
		return coordList;
	}

	/**
	 * Converts all {@link Coordinate}s in a collection to {@link Vertex}es.
	 * @param coords the coordinates to convert
	 * @return a List of Vertex objects
	 */
	public static final List toVertices(Collection coords)
	{
		List<Vertex> verts = new ArrayList<>();
    for (final Object o : coords) {
      Coordinate coord = (Coordinate) o;
      verts.add(new Vertex(coord));
    }
		return verts;
	}

	/**
	 * Computes the {@link Envelope} of a collection of {@link Coordinate}s.
	 *
	 * @param coords a List of Coordinates
	 * @return the envelope of the set of coordinates
	 */
	public static final Envelope envelope(Collection coords)
	{
		Envelope env = new Envelope();
		for (Iterator i = coords.iterator(); i.hasNext(); ) {
			Coordinate coord = (Coordinate) i.next();
			env.expandToInclude(coord);
		}
		return env;
	}

	/**
	 * Sets the sites (vertices) which will be triangulated.
	 * All vertices of the given geometry will be used as sites.
	 *
	 * @param geom the geometry from which the sites will be extracted.
	 */
	public void setSites(Geometry geom)
	{
		// remove any duplicate points (they will cause the triangulation to fail)
		siteCoords = extractUniqueCoordinates(geom);
	}

	/**
	 * Sets the sites (vertices) which will be triangulated
	 * from a collection of {@link Coordinate}s.
	 *
	 * @param coords a collection of Coordinates.
	 */
	public void setSites(Collection coords)
	{
		// remove any duplicate points (they will cause the triangulation to fail)
		siteCoords = unique(CoordinateArrays.toCoordinateArray(coords));
	}

	/**
	 * Sets the snapping tolerance which will be used
	 * to improved the robustness of the triangulation computation.
	 * A tolerance of 0.0 specifies that no snapping will take place.
	 *
	 * @param tolerance the tolerance distance to use
	 */
	public void setTolerance(double tolerance)
	{
		this.tolerance = tolerance;
	}

	private void create()
	{
		if (subdiv != null) return;

		Envelope siteEnv = envelope(siteCoords);
		List vertices = toVertices(siteCoords);
		subdiv = new QuadEdgeSubdivision(siteEnv, tolerance);
		IncrementalDelaunayTriangulator
      triangulator = new IncrementalDelaunayTriangulator(subdiv);
		triangulator.insertSites(vertices);
	}

	/**
	 * Gets the {@link QuadEdgeSubdivision} which models the computed triangulation.
	 *
	 * @return the subdivision containing the triangulation
	 */
	public QuadEdgeSubdivision getSubdivision()
	{
		create();
		return subdiv;
	}

	/**
	 * Gets the edges of the computed triangulation as a {@link MultiLineString}.
	 *
	 * @param geomFact the geometry factory to use to create the output
	 * @return the edges of the triangulation
	 */
	public Geometry getEdges(GeometryFactory geomFact)
	{
		create();
		return subdiv.getEdges(geomFact);
	}

	/**
	 * Gets the faces of the computed triangulation as a {@link GeometryCollection}
	 * of {@link Polygon}.
	 *
	 * @param geomFact the geometry factory to use to create the output
	 * @return the faces of the triangulation
	 */
	public Geometry getTriangles(GeometryFactory geomFact)
	{
		create();
		return subdiv.getTriangles(geomFact);
	}
}
