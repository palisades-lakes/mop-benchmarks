package mop.java.geometry.delaunay.cdsbw;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

import javafx.scene.paint.Color;
import mop.java.geometry.euclidean.VectorD2;
import mop.java.jfx.JFX;

/** Find a face whose circumcircle contains a site.
 * <br>
 * This starts from the last face added to the triangulation and
 * does a depth first search, using an <code>ArraytDeque</code>
 * as a stack.
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-18
 */

public final class LFDSLocator implements Locator {

  //--------------------------------------------------------------------

  private Face _lastFace;
  private final Face lastFace () {return _lastFace; }
  private final void lastFace (final Face f) { _lastFace = f; }

  //--------------------------------------------------------------------

  public final void addFace (final Face f) { lastFace(f); }

  public final void deleteFace (final Face f) { }

  //--------------------------------------------------------------------
  /** Find a face whose circumcircle contains the embedding of
   * <code>p</code>.<br>
   * Last face, iterative depth first search.<br>
   */

  public final Face locate (final VectorD2 p) {
    final Set<Face> visited = new HashSet<>(128);
    final Deque<Face> toVisit = new ArrayDeque<>(128);
    toVisit.addFirst(lastFace());
    while (! toVisit.isEmpty()) {
      final Face f = toVisit.removeFirst();
      if (visited.add(f)) {
        if (f.inCircle(p)) { return f; }
        f.addFirstNeighbors(toVisit); } }
    throw new UnsupportedOperationException(
      p + " outside all the circumcircles of the mesh:\n" + this); }

  //--------------------------------------------------------------------
  // debugging
  //--------------------------------------------------------------------

  @Override
  public final Color color () { return JFX.colorbrewer(3); }

  //--------------------------------------------------------------------
  // Object
  //--------------------------------------------------------------------

  @Override
  public String toString () { return name(); }

  //--------------------------------------------------------------------
  // construction
  //--------------------------------------------------------------------

  private LFDSLocator () { }

  public static final LFDSLocator
  make () { return new LFDSLocator(); }


//--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------
