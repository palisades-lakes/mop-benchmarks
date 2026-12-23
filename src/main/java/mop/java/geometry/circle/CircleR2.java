package mop.java.geometry.circle;

import mop.java.geometry.euclidean.VectorD2;
import mop.java.geometry.euclidean.VectorR2;

/** Interface for classes representing circles in
 * <code>R<sup>2</sup></code>, allowing coordinate representations
 * that are more precise than <code>double/Double</code>.
 *<br>
 * Ambiguous, for now, whether this is the closed circular disk,
 * or the boundary.
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-20
 */

public interface CircleR2<C, V extends VectorR2<C>> {

  /** The exact value of the center of the circle. */
  public VectorR2<C> center ();

  /** The center of the circle rounded to the nearest point
   * with <code>double</code> coordinates. */
  public VectorD2 centerD2 ();

  /** Exact squared radius of the circle.
   * Squared to allow no roots, when possible,
   */
  public C radius2 ();

  /** Squared radius of the circle, rounded to <code>double</code>.
   * Squared to allow no roots, when possible,
   */
  public double radius2D ();

  /** Not on the circle (boundary) or in the interior. */
  public boolean outside (final V p);

  /** Round coordinates to nearest <code>double</code>. */
  public CircleD2 round ();


  /** Use hex strings for coordinates. */
  public String toHexString ();

  //-------------------------------------------------------------------
} // end interface
//-------------------------------------------------------------------
