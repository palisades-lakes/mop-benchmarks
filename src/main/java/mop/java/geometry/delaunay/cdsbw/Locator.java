package mop.java.geometry.delaunay.cdsbw;

import javafx.scene.paint.Color;
import mop.java.geometry.euclidean.VectorD2;

/** Find a face whose circumcircle contains a site.
 * </p>
 * This starts from the last face added to the triangulation and
 * does a breadth first search, using an <code>ArraytDeque</code>
 * as a <code>Queue</code>
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-18
 */

public interface Locator {

  //--------------------------------------------------------------------
  /** Adapt to a new face added to the current triangulation. */

  public default void addFace (final Face f) { /* do nothing */ }

  //--------------------------------------------------------------------
  /** Adapt to deleting a face from the current triangulation. */

  public default void deleteFace (final Face f) { /* do nothing */ }

  //--------------------------------------------------------------------
  /** Find a face whose circumcircle contains the embedding of
   * <code>z</code>.<br>
   * Last face, iterative breadth first search.<br>
   * Assuming <code>p</code> is the embedding of <code>site</code>.
   */

  public Face locate (final VectorD2 p,
                      final Face start);

  //--------------------------------------------------------------------

  public Color color ();

  //--------------------------------------------------------------------
  // Object
  //--------------------------------------------------------------------

  public default String name () {
    return getClass().getSimpleName(); }

 //--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------
