/*
 * Copyright (c) 2016 Vivid Solutions.
 *
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * and Eclipse Distribution License v. 1.0 which accompanies this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v20.html
 * and the Eclipse Distribution License is available at
 *
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */
package mop.java.test.geometry.triangles;

//import org.locationtech.jts.algorithm.Angle;
//import org.locationtech.jts.algorithm.HCoordinate;
//import org.locationtech.jts.algorithm.Orientation;
import mop.java.geometry.circle.CircleD2;
import mop.java.geometry.euclidean.VectorD2;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.CoordinateXY;
//import org.locationtech.jts.math.DD;

/**
 * Represents a planar triangle, and provides methods for calculating various
 * properties of triangles.
 *
 * @version 1.7
 */
public class Triangle
{

  /**
   * Computes the radius of the circumcircle of a triangle.
   * <p>
   * Formula is as per
   * <a href="https://math.stackexchange.com/a/3610959">
   *   stackexchange</a>
   *
   * @param a a vertex of the triangle
   * @param b a vertex of the triangle
   * @param c a vertex of the triangle
   * @return the circumradius of the triangle
   */
  public static double circumradius(Coordinate a, Coordinate b, Coordinate c) {
    double lenAB = a.distance(b);
    double lenBC = b.distance(c);
    double lenCA = c.distance(a);
    double area = area(a, b, c);
    // jam 2026-12-26
    // this is incorrect. if any length are NaN, result should be NaN.
    // double arithmetic should handle divide by zero.
//    if (area == 0.0)
//      return Double.POSITIVE_INFINITY;
    return (lenAB * lenBC * lenCA) / (4 * area);
  }

  /**
   * Computes the circumcentre of a triangle. The circumcentre is the centre of
   * the circumcircle, the smallest circle which encloses the triangle. It is
   * also the common intersection point of the perpendicular bisectors of the
   * sides of the triangle, and is the only point which has equal distance to
   * all three vertices of the triangle.
   * <p>
   * The circumcentre does not necessarily lie within the triangle. For example,
   * the circumcentre of an obtuse isosceles triangle lies outside the triangle.
   * <p>
   * This method uses an algorithm due to J.R.Shewchuk which uses normalization
   * to the origin to improve the accuracy of computation. (See <i>Lecture Notes
   * on Geometric Robustness</i>, Jonathan Richard Shewchuk, 1999).
   *
   * @param a
   *          a vertex of the triangle
   * @param b
   *          a vertex of the triangle
   * @param c
   *          a vertex of the triangle
   * @return the circumcentre of the triangle
   */
  public static Coordinate circumcentre(Coordinate a, Coordinate b, Coordinate c)
  {
    double cx = c.x;
    double cy = c.y;
    double ax = a.x - cx;
    double ay = a.y - cy;
    double bx = b.x - cx;
    double by = b.y - cy;

    double denom = 2 * det(ax, ay, bx, by);
    double numx = det(ay, ax * ax + ay * ay, by, bx * bx + by * by);
    double numy = det(ax, ax * ax + ay * ay, bx, bx * bx + by * by);

    double ccx = cx - numx / denom;
    double ccy = cy + numy / denom;
//    if (! (Double.isFinite(ccx) && Double.isFinite(ccy))) {
//      System.out.println(
//          "[" + toHexString(a) + ", " + toHexString(b) + ", " + toHexString(c) + "]\n" +
//          Double.toHexString(ax) + ", " + Double.toHexString(ay) + "\n" +
//          bx + ", " + by + "\n" +
//          "num " + numx + ", " + numy + "\n" +
//          "denom: " + denom + "\n");
//  }
    return new Coordinate(ccx, ccy);
  }

  /**
   * Computes the determinant of a 2x2 matrix. Uses standard double-precision
   * arithmetic, so is susceptible to round-off error.
   *
   * @param m00
   *          the [0,0] entry of the matrix
   * @param m01
   *          the [0,1] entry of the matrix
   * @param m10
   *          the [1,0] entry of the matrix
   * @param m11
   *          the [1,1] entry of the matrix
   * @return the determinant
   */
  private static double det(double m00, double m01, double m10, double m11)
  {
    return m00 * m11 - m01 * m10;
  }

  /**
   * Computes the 2D area of a triangle. The area value is always non-negative.
   *
   * @param a
   *          a vertex of the triangle
   * @param b
   *          a vertex of the triangle
   * @param c
   *          a vertex of the triangle
   * @return the area of the triangle
   *
   * See signedArea(Coordinate, Coordinate, Coordinate)
   */
  public static double area(Coordinate a, Coordinate b, Coordinate c)
  {
    return Math.abs(((c.x - a.x) * (b.y - a.y)
      - (b.x - a.x) * (c.y - a.y)) / 2);
  }

 /**
   * The coordinates of the vertices of the triangle
   */
  public Coordinate p0, p1, p2;

  /**
   * Creates a new triangle with the given vertices.
   *
   * @param p0
   *          a vertex
   * @param p1
   *          a vertex
   * @param p2
   *          a vertex
   */
  public Triangle (Coordinate p0, Coordinate p1, Coordinate p2)
  {
    this.p0 = p0;
    this.p1 = p1;
    this.p2 = p2;
  }

  //--------------------------------------------------------------
  // mop interface for testing
  //--------------------------------------------------------------

  private static final Coordinate coordinate (final VectorD2 p) {
    return new CoordinateXY(p.x(), p.y()); }

  private static final VectorD2 vectorD2 (final Coordinate p) {
    return new VectorD2(p.getX(),p.getY()); }

  //--------------------------------------------------------------

  public static final double circumradius2 (final VectorD2 p0,
                                            final VectorD2 p1,
                                            final VectorD2 p2) {
    final Coordinate c0 = coordinate(p0);
    final Coordinate c1 = coordinate(p1);
    final Coordinate c2 = coordinate(p2);
    final double r = circumradius(c0,c1,c2);
    // JTS returns radius,not radius^2
    // uses https://math.stackexchange.com/a/3610959
    // no explanation for not just doing l2 distance to center
    // maybe cheaper to skip center computation?
    // maybe more accurate?
    // TODO: consider more accurate calculations,possibly
    //  averaging 3 squared distances.
    //  compare performance and accuracy with RationalFloat
    //  implementation
    return r*r; }

  //--------------------------------------------------------------

  public static final VectorD2 circumcenter (final VectorD2 p0,
                                             final VectorD2 p1,
                                             final VectorD2 p2) {
    // JTS uses p2 as origin in circumcentre and p0 in circumradius.
    // shuffle here to make them consistent.
    // I use p0.
    // The difference results in
    // infinite vs very large finite coordinates of the circumcenter.
    final Coordinate c0 = coordinate(p0);
    final Coordinate c1 = coordinate(p1);
    final Coordinate c2 = coordinate(p2);
    return vectorD2(Triangle.circumcentre(c1,c2,c0)); }

  public static final CircleD2 circumcircle (final VectorD2 p0,
                                              final VectorD2 p1,
                                              final VectorD2 p2) {
    final VectorD2 c = circumcenter(p0,p1,p2);
    // JTS returns radius, not radius^2
    // uses https://math.stackexchange.com/a/3610959
    // no explanation for not just doing l2 distance to center
    // maybe cheaper to skip center computation?
    // maybe more accurate?
    // TODO: consider more accurate calculations, possibly
    //  averaging 3 squared distances.
    //  compare performance and accuracy with RationalFloat
    //  implementation
    final double r2 = circumradius2(p0,p1,p2);
    return new CircleD2(c,r2); }

  //--------------------------------------------------------------
}
