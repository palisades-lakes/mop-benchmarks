package mop.java.geometry.delaunay.cdsbw;

import java.util.ArrayDeque;
import java.util.Deque;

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

public final class StackLocator implements Locator {

  //--------------------------------------------------------------------

  private final Deque<Face> _faceStack = new ArrayDeque<>(128);
  private final Deque<Face> faceStack () { return _faceStack; }

  //--------------------------------------------------------------------

  public final void addFace (final Face f) {
    // assuming stack cannot contain face.
    faceStack().push(f); }

  public final void deleteFace (final Face f) {
    faceStack().remove(f); }

  //--------------------------------------------------------------------

  @Override
  public final Color color () { return JFX.colorbrewer(5); }

  /** Find a face whose circumcircle contains the embedding of
   * <code>p</code>.<br>
   * Last face, iterative breadth first search.<br>
   */

  public final Face locate (final VectorD2 p) {
    for (final Face f : faceStack())  {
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

  private StackLocator () { }

  public static final StackLocator
  make () { return new StackLocator(); }


//--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------
