package mop.java.geometry.delaunay.cdsbw;

import mop.java.geometry.euclidean.VectorD2;

/** Find a face whose circumcircle contains a site.
 * </p>
 * This starts from the last face added to the triangulation and
 * does a breadth first search, using an <code>ArraytDeque</code>
 * as a <code>Queue</code>
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-15
 */

public interface Locator {

  //--------------------------------------------------------------------
  /** Adapt to a new face added to the current triangulation. */

  public void addFace (final Face f);

  //--------------------------------------------------------------------
  /** Adapt to deleting a face from the current triangulation. */

  public void deleteFace (final Face f);

  //--------------------------------------------------------------------
  /** Find a face whose circumcircle contains the embedding of
   * <code>z</code>.<br>
   * Last face, iterative breadth first search.<br>
   * Assuming <code>p</code> is the embedding of <code>site</code>.
   */

  public Face locate (final VectorD2 p);

  //--------------------------------------------------------------------
  // temp for debugging

  public default int maxVisited () { return 0; }
  public default int maxToVisit () { return 0; }

  //--------------------------------------------------------------------
  // Object
  //--------------------------------------------------------------------

  public default String name () {
    return getClass().getSimpleName(); }

 //--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------
