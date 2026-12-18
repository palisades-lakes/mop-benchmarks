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
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-16
 */

public final class LFDirLocator implements Locator {

  //--------------------------------------------------------------------

  private Face _lastFace;
  private final Face lastFace () {return _lastFace; }
  private final void lastFace (final Face f) { _lastFace = f; }

  //--------------------------------------------------------------------

  public final void addFace (final Face f) { lastFace(f); }

  public final void deleteFace (final Face f) {
    if (f == lastFace()) { lastFace(null); } }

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
    Face f = lastFace();
    // TODO: prevent infinite loop?
    while (true) {
        if (f.inCircle(p)) { return f; }
        f = f.directionalNeighbor(p);
      } }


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

  private LFDirLocator () { }

  public static final LFDirLocator
  make () { return new LFDirLocator(); }


//--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------
