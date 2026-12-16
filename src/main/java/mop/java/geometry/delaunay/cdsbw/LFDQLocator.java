package mop.java.geometry.delaunay.cdsbw;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

import mop.java.geometry.euclidean.VectorD2;
import mop.java.geometry.triangle.TriangleR2;

/** Find a face whose circumcircle contains a site.
 * <br>
 * This starts from the last face added to the triangulation and
 * does a breadth first search, using an <code>ArraytDeque</code>
 * as a <code>Queue</code>
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-15
 */

public final class LFDQLocator implements Locator {

  //--------------------------------------------------------------------

  private final CDSBWDelaunayBuilder _builder;
  private final CDSBWDelaunayBuilder builder () { return _builder; }

  private Face _lastFace;
  private final Face lastFace () {return _lastFace; }
  private final void lastFace (final Face f) { _lastFace = f; }

  //--------------------------------------------------------------------

  public final void addFace (final Face f) {
    lastFace(f); }

  //--------------------------------------------------------------------
  /** CDS: Delete positively oriented triangle. */

  public final void deleteFace (final Face f) { }

  //--------------------------------------------------------------------
  /** Find a face whose circumcircle contains the embedding of
   * <code>z</code>.<br>
   * Last face, iterative breadth first search.<br>
   * Assuming <code>p</code> is the embedding of <code>site</code>.
   */

  public final Face locate (final VectorD2 p) {
    final Set<Face> visited = new HashSet<>(16);
    final Queue<Face> toVisit = new ArrayDeque<>(32);
    // reverse stack
    toVisit.add(lastFace());
    while (! toVisit.isEmpty()) {
      final Face f = toVisit.remove();
      if (visited.add(f)) {
        final TriangleR2 pr = f.predicate();
        if (0 < pr.inCircle(p)) { return f; }

        final Face rf10 = builder().edgeFace(f.e10());
        if (! ((null == rf10) || visited.contains(rf10))) {
          toVisit.add(rf10); }
        final Face rf21 = builder().edgeFace(f.e21());
        if (! (null == rf21) || visited.contains(rf21)) {
          toVisit.add(rf21); }
        final Face rf02 = builder().edgeFace(f.e02());
        if (! ((null == rf02) || visited.contains(rf02))) {
          toVisit.add(rf02); }
      } }

    throw new UnsupportedOperationException(
      p + " outside all the circumcircles of the mesh:\n"
        + this); }

  //--------------------------------------------------------------------
  // Object
  //--------------------------------------------------------------------

  @Override
  public String toString () { return name(); }

  //--------------------------------------------------------------------
  // construction
  //--------------------------------------------------------------------

  private LFDQLocator (final CDSBWDelaunayBuilder builder) {
    _builder = builder; }

  public static final LFDQLocator
  make (final CDSBWDelaunayBuilder builder) {
    return new LFDQLocator(builder); }


//--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------
