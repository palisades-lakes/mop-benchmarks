package mop.java.geometry.delaunay.cdsbw;

import javafx.scene.paint.Color;
import mop.java.geometry.euclidean.VectorD2;
import mop.java.jfx.JFX;

/** Find a face whose circumcircle contains a site.
 * <br>
 * This starts from the last face added to the triangulation and
 * does a directional search, similar to
 * <a href="https://www.researchgate.net/publication/262235495_Incremental_Delaunay_Triangulation">
 * Dani Lischinski
 * <i>Incremental Delaunay triangulation</i>
 * <b>Graphics Gems IV</b> Academic Press 1994 </a>.
 * <br>
 * If last face has no neighbor in the right direction,
 * fall back to the nextr face on the stack.
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-18
 */

public final class LFDirLocator implements Locator {

  //--------------------------------------------------------------------

  private Face _lastFace;
  private final Face lastFace () {return _lastFace; }
  public final void addFace (final Face f) { _lastFace = f; }
  public final void deleteFace (final Face f) { }

  //--------------------------------------------------------------------

//  private final Deque<Face> _faceStack = new ArrayDeque<>(128);
//  private final Deque<Face> faceStack () { return _faceStack; }
//
//  public final void addFace (final Face f) {
//    faceStack().push(f); }
//
//  public final void deleteFace (final Face f) {
//    faceStack().remove(f); }

  //--------------------------------------------------------------------
  /** Find a face whose circumcircle contains the embedding of
   * <code>p</code>.
   * <br>
   * Consider the directed edges of the <code>lastFace()</code>,
   * in arbitrary order.
   * If <code>p</code> is 'right' of the oriented line thru that edge,
   * go to that neighbor, and repeat until an enclosing circumcircle
   * is found.
   */

  public final Face locate (final VectorD2 p) {

    // TODO: keep track of visited faces?

    // TODO: this is not robust!
    //  f might not have a neighbor in the direction of p,
    //  or any neighbors at all.
    Face f = lastFace();
    while (null!=f) {
      if (f.inCircle(p)) { return f; }
      f = f.directionalNeighbor(p); }
   throw new UnsupportedOperationException(
      lastFace() +
        " -> face with no neighbors in the direction of " + p
        + "\n" + this); }

//    for (final Face f0 : faceStack()) {
//      Face f = f0;
//      while (null != f) {
//        if (f.inCircle(p)) { return f; }
//        // f might not have a neighbor in the direction of p,
//        // or any neighbors at all, so try again from the stack
//        // of added faces.
//        f = f.directionalNeighbor(p); } }
//   throw new UnsupportedOperationException(
//      p + " outside all the circumcircles of the mesh:\n" + this); }


  //--------------------------------------------------------------------
  // debugging
  //--------------------------------------------------------------------

  @Override
  public final Color color () { return JFX.colorbrewer(6); }

  //--------------------------------------------------------------------
  // Object
  //--------------------------------------------------------------------

  @Override
  public String toString () { return name(); }

  //--------------------------------------------------------------------
  // construction
  //--------------------------------------------------------------------

  private LFDirLocator () { }

  public static final LFDirLocator
  make () { return new LFDirLocator(); }


//--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------
