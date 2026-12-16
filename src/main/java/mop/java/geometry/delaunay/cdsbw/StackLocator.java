package mop.java.geometry.delaunay.cdsbw;

import java.util.ArrayDeque;
import java.util.Deque;

import mop.java.geometry.euclidean.VectorD2;
import mop.java.geometry.triangle.TriangleR2;

/** Find a face whose circumcircle contains a site.
 * <br>
 * This starts from the last face added to the triangulation and
 * does a breadth first search, using an <code>ArraytDeque</code>
 * as a queue.
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-16
 */

public final class StackLocator implements Locator {

  //--------------------------------------------------------------------

  private final CDSBWDelaunayBuilder _builder;
  private final CDSBWDelaunayBuilder builder () { return _builder; }

  private final Deque<Face> _faceStack = new ArrayDeque<>(128);
  private final Deque<Face> faceStack () { return _faceStack; }

  //--------------------------------------------------------------------

  public final void addFace (final Face f) {
    // assuming stack cannot contain face.
    faceStack().push(f); }

  public final void deleteFace (final Face f) {
    faceStack().remove(f); }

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
   * Last face, iterative breadth first search.<br>
   */

  public final Face locate (final VectorD2 p) {
    maxToVisit(faceStack().size());
    int n = 0;
    for (final Face f : faceStack())  {
      maxVisited(++n);
      final TriangleR2 pr = f.predicate();
      if (0 < pr.inCircle(p)) { return f; } }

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

  private StackLocator (final CDSBWDelaunayBuilder builder) {
    _builder = builder; }

  public static final StackLocator
  make (final CDSBWDelaunayBuilder builder) {
    return new StackLocator(builder); }


//--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------
