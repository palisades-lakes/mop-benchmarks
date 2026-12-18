package mop.java.geometry.delaunay;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import mop.java.cmplx.ZeroSimplex;
import mop.java.geometry.euclidean.VectorD2;

/** A pair of <code>ZeroSimplex</code> and <code>VectorD2</code>,
 * representing a particular embedding of the simplex.
 * <p>
 *   The output of the Delaunay algorithms here is a
 *   <code>TriangleMesh</code>, which is a
 *   <code>SimplicialComplex</code> embedded in some space,
 *   usually euclidean.
 * <p>
 *   The input has a similar form: a collection of embedded
 *   abstract <code>ZeroSimplex</code>es.
 *   Most Delaunay libraries just take bare points as input.
 *   Pairing points and simplexes makes it easier to compare
 *   the <code>SimplicialComplex</code>es output by variations
 *   on algorithms and implementations.
 * <p>
 *   This pairing could be done with an embedding <code>Map</code>,
 *   without this pair class.
 *   The advantage of reifying the <code>ZeroSimplex, VectorD2</code>
 *   pairs makes it easier experiment with the order of site
 *   insertion, eg, by xy lexicographic sorting by point,
 *   or perhaps some more complicated divide and conquer strategy.
 *   A disadvantage is that it makes it harder to ensure that
 *   the simplex and point are each unique within any <code>Site</code>
 *   collection.
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-17
 */

public final record Site (ZeroSimplex z, VectorD2 p)
implements Comparable<Site> {

  //--------------------------------------------------------------------
  // Comparable
  //--------------------------------------------------------------------

  @Override
  public final int compareTo (final Site that) {
    return p.compareTo(that.p); }

  //--------------------------------------------------------------------
  // Object
  //--------------------------------------------------------------------

  @Override
  public final String toString () { return z + "->" + p; }

  @Override
  public final int hashCode () { return z.hashCode(); }

  public final boolean equals (final Site that) {
    return (this == that) || ((z == that.z) && p.equals(that.p)); }

  @Override
  public final boolean equals (final Object that) {
    return equals((Site) that); }

  //--------------------------------------------------------------------
  // construction
  //--------------------------------------------------------------------

  public static final Site make (final VectorD2 p) {
    return new Site(ZeroSimplex.make("s"), p); }

  public static final List<Site> make (final Collection<VectorD2> points) {
    final List<Site> sites = new ArrayList<>(points.size());
    for (final VectorD2 p : points) { sites.add(make(p)); }
    return sites; }


  //--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------
