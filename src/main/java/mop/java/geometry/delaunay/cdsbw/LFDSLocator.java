package mop.java.geometry.delaunay.cdsbw;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

import mop.java.geometry.euclidean.VectorD2;
import mop.java.geometry.triangle.TriangleR2;

/** Find a face whose circumcircle contains a site.
 * <br>
 * This starts from the last face added to the triangulation and
 * does a depth first search, using an <code>ArraytDeque</code>
 * as a stack.
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-16
 */

public final class LFDSLocator implements Locator {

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

  private int _maxVisited = 0;
  @Override
  public final int maxVisited () { return _maxVisited; }
  private final void maxVisited (final int n) {
    _maxVisited = Math.max(n,_maxVisited); }

  private int _maxToVisit = 0;
  @Override
  public final int maxToVisit () { return _maxToVisit; }
  private final void maxToVisit (final int n) {
    _maxToVisit = Math.max(n,_maxToVisit); }

  /** Find a face whose circumcircle contains the embedding of
   * <code>p</code>.<br>
   * Last face, iterative depth first search.<br>
   */

  public final Face locate (final VectorD2 p) {
    final Set<Face> visited = new HashSet<>(128);
    final Deque<Face> toVisit = new ArrayDeque<>(128);
    toVisit.addFirst(lastFace());
    while (! toVisit.isEmpty()) {
      maxToVisit(toVisit.size());
      final Face f = toVisit.removeFirst();
      if (visited.add(f)) {
        maxVisited(visited.size());

        final TriangleR2 pr = f.predicate();
        if (0 < pr.inCircle(p)) { return f; }

        final Face rf10 = builder().edgeFace(f.e10());
        final Face rf21 = builder().edgeFace(f.e21());
        final Face rf02 = builder().edgeFace(f.e02());

        if (! ((null == rf10) || visited.contains(rf10))) {
          toVisit.addFirst(rf10); }
        if (! ((null == rf21) || visited.contains(rf21))) {
          toVisit.addFirst(rf21); }
        if (! ((null == rf02) || visited.contains(rf02))) {
          toVisit.addFirst(rf02); }
      } }

    throw new UnsupportedOperationException(
      p + " outside all the circumcircles of the mesh:\n" + this); }

  //--------------------------------------------------------------------
  // Object
  //--------------------------------------------------------------------

  @Override
  public String toString () { return name(); }

  //--------------------------------------------------------------------
  // construction
  //--------------------------------------------------------------------

  private LFDSLocator (final CDSBWDelaunayBuilder builder) {
    _builder = builder; }

  public static final LFDSLocator
  make (final CDSBWDelaunayBuilder builder) {
    return new LFDSLocator(builder); }


//--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------
