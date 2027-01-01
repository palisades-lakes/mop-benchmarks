package mop.java.geometry.delaunay.cdsbw;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Supplier;

import clojure.lang.IFn;
import javafx.scene.paint.Color;
import mop.java.cmplx.DirectedOneSimplex;
import mop.java.cmplx.SimplicialComplex2D;
import mop.java.cmplx.TwoSimplex;
import mop.java.cmplx.ZeroSimplex;
import mop.java.geom.mesh.TriangleMesh;
import mop.java.geometry.delaunay.DelaunayBuilder;
import mop.java.geometry.delaunay.Site;
import mop.java.geometry.euclidean.VectorD2;
import mop.java.geometry.triangle.TriangleD2;
import mop.java.geometry.triangle.TriangleD2BF2;
import mop.java.geometry.triangle.TriangleD2Eager;
import mop.java.geometry.triangle.TriangleR2;
import mop.java.jfx.JFX;
import mop.java.util.IFnBiFunction;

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
 * <a href="https://www.cs.cmu.edu/~quake/triangle.html">
 *   Shewchuk's Triangle website</a>
 * </li>
 * </ul>
 * </p>
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-18
 */

public final class CDSBWDelaunayBuilder implements DelaunayBuilder {

  // not final to make construction easier....
  // also makes it possible to change strategies partway
  private Locator _locator;
  private final void locator (final Locator locator) {
    _locator = locator; }
  private final Locator locator () { return _locator; }

  //--------------------------------------------------------------------
  // caches
  //--------------------------------------------------------------------

  private final
  BiFunction<TwoSimplex, Map<ZeroSimplex,VectorD2>, TriangleR2>
    _predicateBuilder;

  private final
  BiFunction<TwoSimplex, Map<ZeroSimplex,VectorD2>, TriangleR2>
  predicateBuilder () { return _predicateBuilder; }

  //--------------------------------------------------------------------

  private final Map<DirectedOneSimplex,Face> _edgeFace =
    new HashMap<>();

  private final Map<DirectedOneSimplex,Face> edgeFace () {
    return _edgeFace; }

  private final Face edgeFace (final DirectedOneSimplex e) {
    return edgeFace().get(e); }

  private final Face edgeFace (final ZeroSimplex e0,
                               final ZeroSimplex e1) {
    return edgeFace(DirectedOneSimplex.make(e0,e1)); }

  //--------------------------------------------------------------------
  /** CDS: Add positively oriented triangle.
   * <br>
   * Throw an exception if triangle already present.
   */

  private final void addFace (final Face f) {
    lastFace(f);
    edgeFace().put(f.e01(),f);
    edgeFace().put(f.e12(),f);
    edgeFace().put(f.e20(),f);
    f.f10(edgeFace(f.z1(),f.z0()));
    f.f21(edgeFace(f.z2(),f.z1()));
    f.f02(edgeFace(f.z0(),f.z2()));
    locator().addFace(f);
    faces().add(f); }

  //--------------------------------------------------------------------
  /** CDS: Delete positively oriented triangle. */

  private final void deleteFace (final Face f) {
    locator().deleteFace(f);
    f.removeFromNeighbors();
    edgeFace().remove(f.e01());
    edgeFace().remove(f.e12());
    edgeFace().remove(f.e20());
    faces().remove(f); }

  //--------------------------------------------------------------------
  // algorithm
  //--------------------------------------------------------------------
  /** Assuming <code>p</code> is the embedding of <code>site</code>. */

  private final void digCavity (final ZeroSimplex z0,
                                final ZeroSimplex z1,
                                final ZeroSimplex site,
                                final VectorD2 p) {

    final Face rf = edgeFace(DirectedOneSimplex.make(z0,z1));
    if (null != rf) {
      final TriangleR2 pr = rf.predicate();
      if (0 < pr.inCircle(p)) {
        final ZeroSimplex x = rf.oppositeVertex(z0,z1);
        deleteFace(rf);
        // TODO: are these the edges of the adjacent face?
        digCavity(x,z1,site,p);
        digCavity(z0,x,site,p); }
      else {
        zeroSimplexes().add(site);
        addFace(Face.make(z0,site,z1,predicateBuilder(),embedding())); } }
    else {
      zeroSimplexes().add(site);
      addFace(Face.make(z0,site,z1,predicateBuilder(),embedding())); } }

  //--------------------------------------------------------------------
  /** Assuming <code>p</code> is the embedding of <code>site</code>. */

  private final void insertSite (final Face f,
                                 final ZeroSimplex site,
                                 final VectorD2 p) {
    final ZeroSimplex z0 = f.z0();
    final ZeroSimplex z1 = f.z1();
    final ZeroSimplex z2 = f.z2();
    deleteFace(f);
    digCavity(z1,z0,site,p);
    digCavity(z2,z1,site,p);
    digCavity(z0,z2,site,p); }

  //--------------------------------------------------------------------
  // DelaunayBuilder
  //--------------------------------------------------------------------

  @Override
  public final Color color () {
    final TriangleR2 pred = faces().iterator().next().predicate();
    return JFX.colorbrewer((pred instanceof TriangleD2) ? 3 : 4); }

  //--------------------------------------------------------------------
  // The current mesh
  //--------------------------------------------------------------------
  // TODO: Is Set/Map a good idea?
  //  Begin with that to enable some simple tests.
  // TODO: use sets/maps with soft references?
  // TODO: extract embedding keys when needed?

  private final Set<ZeroSimplex> _zeroSimplexes = new HashSet<>();
  @Override
  public final Set<ZeroSimplex> zeroSimplexes () { return _zeroSimplexes; }

  //--------------------------------------------------------------------

  private final Set<Face> _faces = new HashSet<>();

  public final Set<Face> faces () { return _faces; }

  private Face _lastFace;
  private final Face lastFace () {return _lastFace; }
  private final void lastFace (final Face f) { _lastFace = f; }

  @Override
  public final Set<TwoSimplex> twoSimplexes () {
    final Set<TwoSimplex> s2 = new HashSet<>(faces().size());
    for (final Face f : faces()) { s2.add(f.simplex()); }
    return s2; }

  //--------------------------------------------------------------------
  // TODO: abstract IncrementalEdgeBuilder parent class?

  private final Map<ZeroSimplex,VectorD2> _embedding
    = new HashMap<>();

  @Override
  public final Map<ZeroSimplex,VectorD2> embedding () {
    return _embedding; }

  //--------------------------------------------------------------------

  private List<Site> _sites;
  // TODO: returning mutable map!!!!
  @Override
  public final List<Site> sites () { return _sites; }
  @Override
  public final void sites (final List<Site> sites) { _sites = sites; }

  //--------------------------------------------------------------------

  @Override
  public final void initialize (final TriangleMesh mesh) {
    // check for any previous initialization
    assert embedding().isEmpty();
    assert zeroSimplexes().isEmpty();
    assert twoSimplexes().isEmpty();
    embed(mesh);
    final var c = (SimplicialComplex2D) mesh.cmplx();
    zeroSimplexes().addAll(c.vertices());
    for (final TwoSimplex f : c.faces()) {
      addFace(Face.make(f,predicateBuilder(),embedding())); } }

  //--------------------------------------------------------------------

  @Override
  public final void insert (final ZeroSimplex site) {

    if (zeroSimplexes().contains(site)) { return; }

    final VectorD2 p = embedding(site);
    final Face f = locator().locate(p,lastFace());
    if (null!=f) { insertSite(f, site, p); return; }
      for (final Face f0 : faces()) {
        final Face f1 = locator().locate(p,f0);
        if (null!=f1) { insertSite(f1, site, p); return; } }

    throw new UnsupportedOperationException(
      p + " outside all the circumcircles of the mesh:\n" + this); }

  //--------------------------------------------------------------------

  @Override
  public final String name () {
    final Face f = faces().iterator().next();
    final TriangleR2 p = f.predicate();
    return DelaunayBuilder.super.name()
      + ":" + p.name()
      + ":" + locator().name(); }

  //--------------------------------------------------------------------
  // Object
  //--------------------------------------------------------------------

  @Override
  public String toString () { return name(); }

  //--------------------------------------------------------------------
  // construction
  //--------------------------------------------------------------------

  private CDSBWDelaunayBuilder
    (final BiFunction<TwoSimplex, Map<ZeroSimplex,VectorD2>, TriangleR2>predicateBuilder) {
    _predicateBuilder = predicateBuilder;  }

  /** Use <code>mesh</code> as the initial frame for the builder.
   * TODO: check that it's delaunay.
   */
  public static final CDSBWDelaunayBuilder
  make (final BiFunction<TwoSimplex, Map<ZeroSimplex,VectorD2>, TriangleR2> predicateBuilder,
        final Supplier<Locator> locatorBuilder) {
    final CDSBWDelaunayBuilder b = new CDSBWDelaunayBuilder(predicateBuilder);
    b.locator(locatorBuilder.get());
    return b; }

  /** Use <code>mesh</code> as the initial frame for the builder.
   * TODO: check that it's delaunay.
   */
  @SuppressWarnings("unchecked")
  public static final CDSBWDelaunayBuilder
  make (final IFn predicateBuilder,
        final IFn locatorBuilder) {
    // TODO: replace java functions by IFn?
    final CDSBWDelaunayBuilder b =
      new CDSBWDelaunayBuilder(IFnBiFunction.wrap(predicateBuilder));
    b.locator((Locator) locatorBuilder.invoke());
    return b; }

  public static final List<BiFunction<TwoSimplex, Map<ZeroSimplex,VectorD2>, TriangleR2>>
    PREDICATE_BUILDERS = List.of(
    TriangleD2Eager::from
    // ,
    //TriangleBF2::from
     ,
    TriangleD2BF2::from
                                );

  public static final List<Supplier<Locator>>
    LOCATOR_BUILDERS =
    List.of(
      LFDirLocator::make
      ,
      StackLocator::make
      ,
      LFDSLocator::make
//      ,
//      LFDQLocator::make
           );
  public static final List<Supplier<Locator>>
    SORTED_LOCATOR_BUILDERS =
    List.of(
      LFDirLocator::make
      ,
      StackLocator::make
      ,
      LFDSLocator::make
//      ,
//      LFDQLocator::make
           );
  public static final List<Supplier<Locator>>
    UNSORTED_LOCATOR_BUILDERS =
    List.of(
      LFDirLocator::make
//      ,
//      StackLocator::make
//       ,
//      LFDSLocator::make
      // ,
      // LFDQLocator::make
           );

//--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------
