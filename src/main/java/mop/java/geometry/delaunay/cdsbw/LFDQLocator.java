package mop.java.geometry.delaunay.cdsbw;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

import javafx.scene.paint.Color;
import mop.java.geometry.euclidean.VectorD2;
import mop.java.geometry.triangle.TriangleR2;
import mop.java.jfx.JFX;

/** Find a face whose circumcircle contains a site.
 * <br>
 * This starts from the last face added to the triangulation and
 * does a breadth first search, using an <code>ArraytDeque</code>
 * as a queue.
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-16
 */

public final class LFDQLocator implements Locator {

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
   * Last face, iterative breadth first search.<br>
   */

  public final Face locate (final VectorD2 p) {
    final Set<Face> visited = new HashSet<>(128);
    final Deque<Face> toVisit = new ArrayDeque<>(128);
    toVisit.addLast(lastFace());
    while (! toVisit.isEmpty()) {
      final Face f = toVisit.removeFirst();
      if (visited.add(f)) {

        final TriangleR2 pr = f.predicate();
        if (0 < pr.inCircle(p)) { return f; }

        // TODO: move to a Face method?
        final Face rf10 = f.f10();
        if (null != rf10) { toVisit.addLast(rf10); }
        final Face rf21 = f.f21();
        if (null != rf21) { toVisit.addLast(rf21); }
        final Face rf02 = f.f02();
        if (null != rf02) { toVisit.addLast(rf02); }

//        final Face rf10 = f.f10();
//        final Face rf21 = f.f21();
//        final Face rf02 = f.f02();
//        if (! ((null == rf10) || visited.contains(rf10))) {
//          toVisit.addLast(rf10); }
//        if (! ((null == rf21) || visited.contains(rf21))) {
//          toVisit.addLast(rf21); }
//        if (! ((null == rf02) || visited.contains(rf02))) {
//          toVisit.addLast(rf02); }
      } }

    throw new UnsupportedOperationException(
      p + " outside all the circumcircles of the mesh:\n" + this); }


  //--------------------------------------------------------------------
  // debugging
  //--------------------------------------------------------------------

  @Override
  public final Color color () { return JFX.colorbrewer(4); }

  //--------------------------------------------------------------------
  // Object
  //--------------------------------------------------------------------

  @Override
  public String toString () { return name(); }

  //--------------------------------------------------------------------
  // construction
  //--------------------------------------------------------------------

  private LFDQLocator () { }

  public static final LFDQLocator
  make () { return new LFDQLocator(); }


//--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------
