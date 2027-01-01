package mop.java.numbers;

import java.math.BigInteger;
import java.util.Objects;

import mop.java.Exceptions;

/** Representing a rational number as a sign times a ratio of
 * {@link BoundedNatural} numbers times 2
 * to a <code>int</code> exponent.
 * <br>
 * The idea is that most data will start as <code>double</code>;
 * extracting the resulting powers of 2 from the numerator and
 * denominator should keep the RationalFLoats smaller, and make
 * arithmetic on them faster.
 * <br>
 * Implementation:
 * (compare with
 * <a href="https://en.wikipedia.org/wiki/Double-precision_floating-point_format">
 *   IEEE 754 binary64</a>)
 *
 * <dl>
 *   <dt>isNaN()</dt>  <dd><code>boolean</code></dd>
 *   <dt>isInfinite()</dt> <dd><code>boolean</code> If <code>true</code>
 *   positive or negative infinity depending on
 *   <code>nonnegative()</code>. Ignored if <code>isNaN()</code>.</dd>
 * <dt>nonNegative()</dt> <dd><code>boolean</code></dd>
 * <dt>exponent()</dt> <dd>signed 32bit <code>int</code>.
 * Values in [<code>Integer.MIN_VALUE</code>,
 * <code>Integer.MAX_VALUE]</code>.</dd>
 * <dt>significand()</dt> <dd>unsigned integer as
 * <code>BoundedNatural</code>,
 * an non-negative integer in [0,<code>BoundedNatural.maxValue()</code>].
 * Ignored if <code>isNaN()</code> or <code>isInfinite()</code>,
 * and then should <code>null</code>.</dd>
 * </dl>
 * Finite values are
 * <code>(nonNegative()?1:-1) * significand() * 2^exponent()</code>
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2027-01-01
 */

public final class RationalFloat implements Ringlike<RationalFloat> {

  // TODO: experiment with reduce() to optimize performance
  //--------------------------------------------------------------
  // instance fields and methods
  //--------------------------------------------------------------

  private final Classification _classification;
  private final Classification classification () {
    return _classification; }

  public final boolean isNaN () {
    return Classification.NAN == classification(); }

  /** Positive or negative infinity if <code>true</code>. */
  public final boolean isInfinite () {
    return Classification.INFINITE == classification(); }

  public final boolean isFinite () {
    return Classification.FINITE == classification(); }

  private final boolean _nonNegative;
  public final boolean nonNegative () { return _nonNegative; }

  public final boolean isPositiveInfinity () {
    return isInfinite() && nonNegative(); }

  public final boolean isNegativeInfinity () {
    return isInfinite() && (! nonNegative()); }

  // TODO: long exponent?
  private final int _exponent;
  public final int exponent () { return _exponent; }

  private final BoundedNatural _numerator;
  public final BoundedNatural numerator () { return _numerator; }

  private final BoundedNatural _denominator;
  public final BoundedNatural denominator () { return _denominator; }

  //--------------------------------------------------------------
  // Constants
  //--------------------------------------------------------------

  public static final RationalFloat ZERO =
    makeFinite(true, BoundedNatural.ZERO, BoundedNatural.ONE,0);

  public static final RationalFloat POSITIVE_ZERO = ZERO;

  public static final RationalFloat NEGATIVE_ZERO =
    makeFinite(false, BoundedNatural.ZERO, BoundedNatural.ONE,0);

  public static final RationalFloat ONE =
    makeFinite(true, BoundedNatural.ONE, BoundedNatural.ONE,0);

  public static final RationalFloat NaN = makeNaN();

  public static final RationalFloat POSITIVE_INFINITY = makeInfinity(true);

  public static final RationalFloat NEGATIVE_INFINITY = makeInfinity(false);

  //--------------------------------------------------------------
  // Value classification
  //--------------------------------------------------------------

  @Override
  public final boolean isZero () {
    return isFinite() && numerator().isZero(); }

  @Override
  public final boolean isOne () {
    return isFinite()
      && nonNegative()
      && (0 == exponent())
      && numerator().equals(denominator()); }

  //--------------------------------------------------------------

  @Override
  public final RationalFloat negate () {
    switch (classification()) {
      case Classification.FINITE :
        // positive and negative zeros!
        return valueOf(! nonNegative(),numerator(),denominator(),exponent());
      case Classification.NAN :
        return this;
      case Classification.INFINITE :
        // TODO: is saving a few new instances worth this?
        if (isPositiveInfinity()) { return NEGATIVE_INFINITY; }
        if (isNegativeInfinity()) { return POSITIVE_INFINITY; } }
    throw new UnsupportedOperationException(); }

  @Override
  public final RationalFloat abs () {
    return switch (classification()) {
      case Classification.FINITE -> {
        if (nonNegative()) { yield this; }
        yield valueOf(true, numerator(),denominator(), exponent()); }
      case Classification.NAN -> this;
      case Classification.INFINITE -> POSITIVE_INFINITY; }; }

  //--------------------------------------------------------------

  public final RationalFloat reciprocal () {
    if (isFinite()) {
      if (isZero()) { // +/- zeros
        return nonNegative() ? POSITIVE_INFINITY : NEGATIVE_INFINITY; }
      return valueOf(
        nonNegative(),
        denominator(),
        numerator(),
        -exponent()); }
    if (isNaN()) { return NaN; }
    // not finite or NaN
    return nonNegative() ? POSITIVE_ZERO : NEGATIVE_ZERO; }

  //--------------------------------------------------------------

  private static final RationalFloat add6 (final boolean p0,
                                           final BoundedNatural t0,
                                           final int e0,
                                           final boolean p1,
                                           final BoundedNatural t1,
                                           final int e1) {
    if (e0<e1) { return add6(p1,t1,e1,p0,t0,e0); }
    final int de = e0-e1;
    if (p0!=p1) {
      // different signs
      final BoundedNatural t0s = (de>0) ? t0.shiftUp(de) : t0;
      final int c01 = t0s.compareTo(t1);
      // t1 > t0s
      if (0>c01) { return valueOf(p1,t1.subtract(t0s),e1); }
      // t0s > t1
      if (0<c01) { return valueOf(p0,t0s.subtract(t1),e1); }
      return ZERO; }
    // same signs
    if (0<de) { return valueOf(p0,t1.add(t0,de),e1);}
    return valueOf(p0,t0.add(t1),e1); }

  //--------------------------------------------------------------

  private static final RationalFloat add7 (final boolean p0,
                                           final BoundedNatural n0,
                                           final BoundedNatural d0,
                                           final int e0,
                                           final boolean p1,
                                           final BoundedNatural n1,
                                           final int e1) {
    final BoundedNatural n0d1 = n0;
    final BoundedNatural n1d0 = n1.multiply(d0);

    final BoundedNatural a;
    final BoundedNatural b;
    final int e;
    if (e0 == e1) {
      a = n0d1;
      b = n1d0;
      e = e0; }
    else if (e0 > e1) {
      a = n0d1.shiftUp(e0-e1);
      b = n1d0;
      e = e1; }
    else {
      a = n0d1;
      b = n1d0.shiftUp(e1-e0);
      e = e0; }

    final boolean p;
    final BoundedNatural n;
    if (p0) {
      if (p1) { n = a.add(b); p = true; }
      else {
        final int c = a.compareTo(b);
        if (0 <= c) { n = a.subtract(b); p = true; }
        else { n = b.subtract(a); p = false; } } }
    else {
      if (p1) {
        final int c = b.compareTo(a);
        if (0 <= c) { n = b.subtract(a); p = true; }
        else { n = a.subtract(b); p = false; } }
      else { n = a.add(b); p = false; } }

    final BoundedNatural d = d0;
    return valueOf(p,n,d,e); }

  private static final RationalFloat add8 (final boolean p0,
                                           final BoundedNatural n0,
                                           final BoundedNatural d0,
                                           final int e0,
                                           final boolean p1,
                                           final BoundedNatural n1,
                                           final BoundedNatural d1,
                                           final int e1) {
    final BoundedNatural n0d1 = n0.multiply(d1);
    final BoundedNatural n1d0 = n1.multiply(d0);

    final BoundedNatural a;
    final BoundedNatural b;
    final int e;
    if (e0 == e1) {
      a = n0d1;
      b = n1d0;
      e = e0; }
    else if (e0 > e1) {
      a = n0d1.shiftUp(e0-e1);
      b = n1d0;
      e = e1; }
    else {
      a = n0d1;
      b = n1d0.shiftUp(e1-e0);
      e = e0; }

    final boolean p;
    final BoundedNatural n;
    if (p0) {
      if (p1) { n = a.add(b); p = true; }
      else {
        final int c = a.compareTo(b);
        if (0 <= c) { n = a.subtract(b); p = true; }
        else { n = b.subtract(a); p = false; } } }
    else {
      if (p1) {
        final int c = b.compareTo(a);
        if (0 <= c) { n = b.subtract(a); p = true; }
        else { n = a.subtract(b); p = false; } }
      else { n = a.add(b); p = false; } }

    final BoundedNatural d = d0.multiply(d1);
    return valueOf(p,n,d,e); }

  //--------------------------------------------------------------

  private final RationalFloat add4 (final boolean p1,
                                    final BoundedNatural n1,
                                    final BoundedNatural d1,
                                    final int e1) {
    final boolean p0 = nonNegative();
    final BoundedNatural n0 = numerator();
    final BoundedNatural d0 = denominator();
    final int e0 = exponent();
    if (d0.isOne()) {
      if (d1.isOne()) { return add6(p0,n0,e0,p1,n1,e1); }
      return add7(p1,n1,d1,e1,p0,n0,e0); }
    if (d1.isOne()) { return add7(p0,n0,d0,e0,p1,n1,e1); }
    return add8(p0,n0,d0,e0,p1,n1,d1,e1); }

  //--------------------------------------------------------------

  @Override
  public final RationalFloat add (final RationalFloat that) {
    if (isNaN() || that.isNaN()) { return NaN; }
    if (isPositiveInfinity()) {
      if (that.isFinite() || that.isPositiveInfinity()) {
        return POSITIVE_INFINITY; }
      // else must be NEGATIVE_INFINITY
      return NaN; }
    if (isNegativeInfinity()) {
      if (that.isFinite() || that.isNegativeInfinity()) {
        return NEGATIVE_INFINITY; }
      // else must be POSITIVE_INFINITY
      return NaN; }
    if (isZero()) { return that; }
    if (that.isZero()) { return this; }
    final boolean p0 = nonNegative();
    final BoundedNatural n0 = numerator();
    final BoundedNatural d0 = denominator();
    final int e0 = exponent();
    final boolean p1 = that.nonNegative();
    final BoundedNatural n1 = that.numerator();
    final BoundedNatural d1 = that.denominator();
    final int e1 = that.exponent();
    if (d0.isOne()) {
      if (d1.isOne()) { return add6(p0,n0,e0,p1,n1,e1); }
      return add7(p1,n1,d1,e1,p0,n0,e0); }
    if (d1.isOne()) { return add7(p0,n0,d0,e0,p1,n1,e1); }
    return add8(p0,n0,d0,e0,p1,n1,d1,e1); }

  //--------------------------------------------------------------

  private static final RationalFloat add7 (final boolean p0,
                                           final BoundedNatural n0,
                                           final BoundedNatural d0,
                                           final int e0,
                                           final boolean p1,
                                           final long n1,
                                           final int e1) {
    //if (d0.isOne()) { return add6(p0,n0,e0,p1,n1,e1); }
    final BoundedNatural n1d0 = NaturalMultiply.multiply(d0,n1);

    final BoundedNatural a;
    final BoundedNatural b;
    final int e;
    if (e0 == e1) {
      a = n0;
      b = n1d0;
      e = e0; }
    else if (e0 > e1) {
      a = n0.shiftUp(e0-e1);
      b = n1d0;
      e = e1; }
    else {
      a = n0;
      b = n1d0.shiftUp(e1-e0);
      e = e0; }

    final boolean p;
    final BoundedNatural n;
    if (p0) {
      if (p1) { n = a.add(b); p = true; }
      else {
        final int c = a.compareTo(b);
        if (0 <= c) { n = a.subtract(b); p = true; }
        else { n = b.subtract(a); p = false; } } }
    else {
      if (p1) {
        final int c = b.compareTo(a);
        if (0 <= c) { n = b.subtract(a); p = true; }
        else { n = a.subtract(b); p = false; } }
      else { n = a.add(b); p = false; } }

    return valueOf(p,n,d0,e); }

  //--------------------------------------------------------------
  // 0 upShift

  private static final RationalFloat add5 (final boolean p0,
                                           final BoundedNatural t0,
                                           final boolean p1,
                                           final long t1,
                                           final int e) {
    //assert 0L<=t1;
    if (p0==p1) { return valueOf(p0,t0.add(t1),e); }
    // different signs
    final int c = t0.compareTo(t1);
    // t0>t1
    if (0<c) { return valueOf(p0,t0.subtract(t1),e); }
    // t1>t0
    if (0>c) { return valueOf(p1,t0.subtractFrom(t1),e); }
    return ZERO; }

  //--------------------------------------------------------------
  /** both denominators 1.
   * significands adjusted to the same exponent.
   * 2nd arg starts as <code>double</code>.
   */

  private static final RationalFloat add6 (final boolean p0,
                                           final BoundedNatural t0,
                                           final boolean p1,
                                           final long t1,
                                           final int upShift,
                                           final int e) {
    //assert 0L<t1;
    //assert 0<=upShift
    if (p0==p1) { return valueOf(p0,t0.add(t1,upShift),e); }
    final int c = t0.compareTo(t1,upShift);
    if (0<c) { return valueOf(p0,t0.subtract(t1,upShift),e); }
    if (0>c) { return valueOf(p1,t0.subtractFrom(t1,upShift),e); }
    return ZERO; }

  //--------------------------------------------------------------

  private final RationalFloat add3 (final boolean p1,
                                    final long t11,
                                    final int e11) {
    //if (0 == t11) { return this; }
    //assert 0L<t11;
    //if (isZero()) { return valueOf(p1,t11,e11); }

    final boolean p0 = nonNegative();
    final BoundedNatural n0 = numerator();
    final BoundedNatural d0 = denominator();
    assert null != d0 : toString();
    final int e0 = exponent();

    // minimize long bits
    final int shift = Numbers.loBit(t11);
    final long t1 = (t11>>>shift);
    final int e1 = e11+shift;

    if (d0.isOne()) {
      if (e0<e1) { return add6(p0,n0,p1,t1,e1-e0,e0); }
      if (e0==e1) { return add5(p0,n0,p1,t1,e0); }
      return add5(p0,n0.shiftUp(e0-e1),p1,t1,e1); }

    return add7(p0,n0,d0,e0,p1,t1,e1); }

  //--------------------------------------------------------------

  public final RationalFloat add (final double z) {
    assert Double.isFinite(z);
    // escape on zero needed for add()
    if (0.0==z) { return this; }
    if (isPositiveInfinity() || isNegativeInfinity() || isNaN()) {
      return  this; }
    return add3(
      Doubles.nonNegative(z),
      Doubles.significand(z),
      Doubles.exponent(z));}

  public final RationalFloat
  addAll (final double[] z) {
    //assert Double.isFinite(z);
    RationalFloat s = this;
    for (final double zi : z) { s = s.add(zi); }
    return s; }

  //--------------------------------------------------------------

  public final RationalFloat addAbs (final double z) {
    //assert Double.isFinite(z);
    if (0.0==z) { return this; }
    return add3(
      true,
      Doubles.significand(z),
      Doubles.exponent(z));}

  public final RationalFloat
  addAbsAll (final double[] z) {
    //assert Double.isFinite(z);
    RationalFloat s = this;
    for (final double zi : z) { s = s.addAbs(zi); }
    return s; }

  //--------------------------------------------------------------

  @Override
  public final RationalFloat subtract (final RationalFloat q) {
    if (isZero()) { return q.negate(); }
    if (q.isZero()) { return this; }
    return add4(
      ! q.nonNegative(),
      q.numerator(),
      q.denominator(),
      q.exponent()); }

  public final RationalFloat subtract (final double z) {
    return add(-z); }

  //--------------------------------------------------------------
  /** Return the "exact" value of <code>z0+z1</code>,
   * without intermediate <code>BigFloat</code> instances.
   */

  public static final RationalFloat add (final double z0,
                                         final double z1) {
    // TODO: optimize away BigFloat instance?
    final BigFloat bf = BigFloat.add(z0, z1);
    return valueOf(bf).reduce(); }

  /** Return the "exact" value of <code>z0-z1</code>,
   * without intermediate <code>BigFloat</code> instances.
   */

  public static final RationalFloat subtract (final double z0,
                                              final double z1) {
    // TODO: expand this? probably not worth while
    return add(z0, -z1); }

  //--------------------------------------------------------------

  private final RationalFloat multiply (final boolean p,
                                        final BoundedNatural n,
                                        final BoundedNatural d,
                                        final int e) {
    return valueOf(
      nonNegative() == p,
      numerator().multiply(n),
      denominator().multiply(d),
      exponent() + e); }

  @Override
  public final RationalFloat multiply (final RationalFloat that) {
    // need to check special cases to avoid null pointer errors in
    // multiply(boolean,BoundedNatural,BoundedNatural,e)
    if (isNaN() || that.isNaN()) { return NaN; }
    if (isPositiveInfinity()) {
      if (that.isZero()) { return NaN; }
      if (that.nonNegative()) { return POSITIVE_INFINITY; }
      return NEGATIVE_INFINITY; }
    if (isNegativeInfinity()) {
      if (that.isZero()) { return NaN; }
      if (that.nonNegative()) { return NEGATIVE_INFINITY; }
      return POSITIVE_INFINITY; }
    if (isZero() || that.isZero()) { return ZERO; }
    // TODO: these not necessary?
    if (that.isOne()) { return this; }
    if (isOne()) { return that; }
    return multiply(
      that.nonNegative(),
      that.numerator(),
      that.denominator(),
      that.exponent()); }

  @Override
  public final RationalFloat divide (final RationalFloat q) {
    if (isNaN() || q.isNaN()) { return NaN; }
    if (isZero()) {
      if (q.isZero()) { return NaN; }
      return ZERO; }
    if (q.isZero()) {
      if (nonNegative()) { return POSITIVE_INFINITY; }
      return NEGATIVE_INFINITY; }
    if (q.isOne()) { return this; }
    if (isOne()) { return q.reciprocal(); }
    return multiply(q.reciprocal()); }

  // TODO: optimize
  public static final RationalFloat divide (final double z0,
                                            final double z1) {
    return valueOf(z0).divide(valueOf(z1)); }

  //--------------------------------------------------------------

  private final RationalFloat
  multiply (final boolean p1,
            final long t11,
            final int e11) {

    // minimize long bits
    final int shift = Numbers.loBit(t11);
    final long t1 = (t11>>>shift);
    final int e1 = e11+shift;

    final BoundedNatural d = denominator();

    if (d.isOne()) {
      return valueOf(
        (nonNegative()==p1),
        NaturalMultiply.multiply(numerator(),t1),
        exponent()+e1); }

    return valueOf(
      (nonNegative()==p1),
      NaturalMultiply.multiply(numerator(),t1),
      d,
      exponent()+e1); }

  public final RationalFloat
  multiply (final double z) {
    //assert Double.isFinite(z);
    // escape on zero needed for add()
    if (isFinite() && Double.isFinite(z)) {
      return multiply(
        Doubles.nonNegative(z),
        Doubles.significand(z),
        Doubles.exponent(z)); }
    if (isNaN() || Double.isNaN(z)) { return NaN; }
    final boolean sameSigns = (nonNegative() == Doubles.nonNegative(z));
    if (isFinite()) { // z must be +/- infinity, this non NaN
      if (isZero()) { return NaN; }
      if (sameSigns) { return POSITIVE_INFINITY; }
      return NEGATIVE_INFINITY; }
    // this must be +/- infinity, z anything but NaN
    if (0.0==z) { return NaN; }
    if (sameSigns) { return POSITIVE_INFINITY; }
    return NEGATIVE_INFINITY; }


  public static final RationalFloat
  multiply (final double z0, final double z1) {
    // TODO: optimize
    return RationalFloat.valueOf(z0).multiply(z1); }

  //--------------------------------------------------------------
  /** Fast multiply by power of 2. */

  public final RationalFloat shift (final int n) {
    if (isFinite()) {
      return valueOf(nonNegative(),
                     numerator(),
                     denominator(),
                     exponent()+n); }
    // Todo: Could force to singletons
    return this; }

  //--------------------------------------------------------------

  @Override
  public final RationalFloat square () {
    if (isFinite()) {
      if (isZero() ) { return ZERO; }
      return multiply(
        nonNegative(),numerator(),denominator(),exponent()); }
    if (isNaN()) { return NaN; }
    if (isPositiveInfinity()) { return POSITIVE_INFINITY; }
    if (isNegativeInfinity()) { return POSITIVE_INFINITY; }
    throw new UnsupportedOperationException("shouldn't get here"); }

  //--------------------------------------------------------------
  // geometry
  //--------------------------------------------------------------
  // TODO: optimize intermediate instances

  public static final RationalFloat l2norm2 (final RationalFloat x,
                                             final RationalFloat y) {
    if (x.isFinite() && y.isFinite()) {
      return x.square().add(y.square()).reduce(); }
    if (x.isNaN() || y.isNaN()) { return NaN; }
    // at least one arg not finite, and neither NaN
    return POSITIVE_INFINITY; }

  //--------------------------------------------------------------
  // TODO: optimize intermediate instances

  public static final RationalFloat
  wedge (final RationalFloat x0,
         final RationalFloat y0,
         final RationalFloat x1,
         final RationalFloat y1) {

    final RationalFloat x0y1 = x0.multiply(y1);
    final RationalFloat x1y0 = x1.multiply(y0);
    final RationalFloat w = x0y1.subtract(x1y0);
    return w; }

  //--------------------------------------------------------------
  // TODO: optimize intermediate instances

  public static final RationalFloat
  dot (final RationalFloat x0,
       final RationalFloat y0,
       final RationalFloat z0,
       final RationalFloat x1,
       final RationalFloat y1,
       final RationalFloat z1) {

    return
      x0.multiply(x1)
        .add(y0.multiply(y1))
        .add(z0.multiply(z1)); }

  //--------------------------------------------------------------

  public final RationalFloat add2 (final double z) {
    //assert Double.isFinite(z);
    if (0.0==z) { return this; }
    final long tz = Doubles.significand(z);
    final int ez = Doubles.exponent(z);
    final int s = Numbers.loBit(tz);
    final long t;
    final int e;
    if ((0==s) || (64==s)) { t=tz; e=ez; }
    else { t=(tz>>>s); e=ez+s; }
    final BoundedNatural t2 = BoundedNatural.fromSquare(t);
    final int e2 = (e<<1);

    final boolean p0 = nonNegative();
    final BoundedNatural n0 = numerator();
    final BoundedNatural d0 = denominator();
    final int e0 = exponent();
    if (d0.isOne()) { return add6(p0,n0,e0,true,t2,e2); }
    return add7(p0,n0,d0,e0,true,t2,e2); }

  public final RationalFloat
  add2All (final double[] z) {
    RationalFloat s = this;
    for (final double zi : z) { s = s.add2(zi); }
    return s; }

  //--------------------------------------------------------------

  public final RationalFloat addProduct (final double z0,
                                         final double z1) {
    if (BoundedNatural.ONE.equals(denominator())) {
      final BigFloat sum =
        BigFloat.valueOf(
                  nonNegative(),
                  numerator(),
                  exponent())
                .addProduct(z0,z1);
      return valueOf(
        sum.nonNegative(),sum.significand(),sum.exponent()); }

    //assert Double.isFinite(z0);
    //assert Double.isFinite(z1);
    final boolean p =
      Doubles.nonNegative(z0) == Doubles.nonNegative(z1);
    final BoundedNatural n = BoundedNatural.valueOf(
                                             Doubles.significand(z0))
                                           .multiply(BoundedNatural.valueOf(Doubles.significand(z1)));
    final int e = Doubles.exponent(z0) + Doubles.exponent(z1);

    final boolean p0 = nonNegative();
    final BoundedNatural n0 = numerator();
    final BoundedNatural d0 = denominator();
    final int e0 = exponent();

    if (d0.isOne()) { return add6(p0,n0,e0,p,n,e); }
    return add7(p0,n0,d0,e0,p,n,e); }

  public final RationalFloat
  addProducts (final double[] z0,
               final double[] z1)  {
    final int n = z0.length;
    //assert n==z1.length;
    RationalFloat s = this;
    for (int i=0;i<n;i++) { s = s.addProduct(z0[i],z1[i]); }
    return s; }

  //--------------------------------------------------------------
  /** Exact <code>a*x+y</code> (aka fma). */

  public static final RationalFloat
  axpy (final double a,
        final double x,
        final double y) {
    if ((0.0==a) || (0.0==x)) { return valueOf(y); }
    final long t01 = Doubles.significand(a);
    final int e01 = Doubles.exponent(a);
    final int shift0 = Numbers.loBit(t01);
    final long t0 = (t01>>>shift0);
    final int e0 = e01+shift0;

    final long t11 = Doubles.significand(x);
    final int e11 = Doubles.exponent(x);
    final int shift1 = Numbers.loBit(t11);
    final long t1 = (t11>>>shift1);
    final int e1 = e11+shift1;

    return
      valueOf(
        Doubles.nonNegative(a)==Doubles.nonNegative(x),
        BoundedNatural.multiply(t0, t1),
        e0+e1)
        .add(y); }

  //    return valueOf(y).addProduct(a,x); }

  /** Exact <code>a*x+y</code> (aka fma). */

  @SuppressWarnings("unused")
  public static final RationalFloat[]
  axpy (final double[] a,
        final double[] x,
        final double[] y) {
    final int n = a.length;
    //assert n==x.length;
    //assert n==y.length;
    final RationalFloat[] bf = new RationalFloat[n];
    for (int i=0;i<n;i++) { bf[i] = axpy(a[i],x[i],y[i]); }
    return bf; }

  /** Exact <code>this*x+y</code> (aka fma). */

  public static final RationalFloat
  axpy (final double a,
        final RationalFloat x,
        final double y) {
    return x.multiply(a).add(y); }

  /** Exact <code>a*this+y</code> (aka fma). */

  @SuppressWarnings("unused")
  public static final RationalFloat[] axpy (final double[] a,
                                            final RationalFloat[] x,
                                            final double[] y) {
    final int n = x.length;
    //assert n==x.length;
    //assert n==y.length;
    final RationalFloat[] bf = new RationalFloat[n];
    for (int i=0;i<n;i++) { bf[i] = axpy(a[i],x[i],y[i]); }
    return bf; }

  //--------------------------------------------------------------

  public RationalFloat addL1 (final double z0,
                              final double z1) {
    if (z0>z1) { return add(z0).add(-z1); }
    if (z0<z1) { return add(-z0).add(z1); }
    return this; }

  public final RationalFloat
  addL1Distance (final double[] z0,
                 final double[] z1) {
    final int n = z0.length;
    //assert n==z1.length;
    RationalFloat s = this;
    for (int i=0;i<n;i++) { s = s.addL1(z0[i],z1[i]); }
    return s; }

  //--------------------------------------------------------------
  // internal special case: add 2*z0*z1

  private final RationalFloat
  addProductTwice (final double z0,
                   final double z1) {
    //assert Double.isFinite(z0);
    //assert Double.isFinite(z1);
    if ((0.0==z0) || (0.0==z1)) { return this; }

    final long t01 = Doubles.significand(z0);
    final int e01 = Doubles.exponent(z0);
    final int shift0 = Numbers.loBit(t01);
    final long t0 = (t01>>>shift0);
    final int e0 = e01+shift0;

    final long t11 = Doubles.significand(z1);
    final int e11 = Doubles.exponent(z1);
    final int shift1 = Numbers.loBit(t11);
    final long t1 = (t11>>>shift1);
    final int e1 = e11+shift1;

    final boolean p = nonNegative();
    final BoundedNatural n = numerator();
    final BoundedNatural d = denominator();
    final int e = exponent();

    final boolean p3 =
      Doubles.nonNegative(z0)==Doubles.nonNegative(z1);
    final BoundedNatural n3 = BoundedNatural.multiply(t0, t1);
    final int e3 = e0+e1+1;

    if (d.isOne()) { return add6(p,n,e,p3,n3,e3); }
    return add7(p,n,d,e,p3,n3,e3); }

  //--------------------------------------------------------------

  public final RationalFloat
  addL2 (final double z0,
         final double z1) {
    return
      add2(z0).add2(z1).addProductTwice(z0,-z1); }

  public final RationalFloat
  addL2Distance (final double[] z0,
                 final double[] z1) {
    final int n = z0.length;
    //assert n==z1.length;
    RationalFloat s = this;
    for (int i=0;i<n;i++) { s = s.addL2(z0[i],z1[i]); }
    return s; }

  //--------------------------------------------------------------
  // Number methods
  //--------------------------------------------------------------
//  /** Returns the low order bits of the truncated quotient.
//   * <br>>
//   * TODO: should it really truncate or round instead? Or
//   * should there be more explicit round, floor, ceil, etc.?
//   */

  //  @Override
  //  public final int intValue () {
  //    return bigIntegerValue().intValue(); }

//  /** Returns the low order bits of the truncated quotient.
//   * <br>
//   * TODO: should it really truncate or round instead? Or
//   * should there be more explicit round, floor, ceil, etc.?
//   */

  //  @Override
  //  public final long longValue () {
  //    return bigIntegerValue().longValue(); }

//  /** Returns the truncated quotient.
//   * <br>
//   * TODO: should it round instead? Or
//   * should there be more explicit round, floor, ceil, etc.?
//   */

  //  public final BigInteger bigIntegerValue () {
  //    final BoundedNatural nd = numerator().divide(denominator());
  //    final BigInteger x = nd.bigIntegerValue();
  //    return (nonNegative() ? x : x.negate()); }

  //--------------------------------------------------------------
  /** Half-even rounding from {@link BoundedNatural} ratio to
   * <code>float</code>.
   * @return closest half-even rounded <code>float</code>.
   */

  @Override
  public final float floatValue () {
    final boolean p0 = nonNegative();
    final BoundedNatural n0 = numerator();
    final BoundedNatural d0 = denominator();
    final int e0 = exponent();

    if (d0.isOne()) { return BigFloat.floatValue(p0,n0,e0); }
    if (n0.isZero()) { return (p0 ? 0.0F : -0.0F); }

    // TODO: fix this hack or call Rational
    final boolean large = (e0 >= 0);
    final BoundedNatural n00 = (large ? n0.shiftUp(e0) : n0);
    final BoundedNatural d00 = (large ? d0 : d0.shiftUp(-e0));

    // choose exponent, and shift numerator and denominator so
    // quotient has the right number of bits.
    final int e1 = n00.hiBit() - d00.hiBit() - 1;
    final boolean small = (e1 > 0);
    final BoundedNatural n1 = (small ? n00 : n00.shiftUp(-e1));
    final BoundedNatural d1 = (small ? d00.shiftUp(e1) : d00);

    // ensure numerator is less than 2x denominator
    final BoundedNatural d11 = d1.shiftUp(1);
    final BoundedNatural d2;
    final int e2;
    if (n1.compareTo(d11) < 0) { d2 = d1; e2 = e1;}
    else { d2 = d11; e2 = e1 + 1; }

    // check for out of range
    if (e2 > Float.MAX_EXPONENT) {
      return (p0 ? Float.POSITIVE_INFINITY : Float.NEGATIVE_INFINITY); }
    if (e2 < Floats.MINIMUM_SUBNORMAL_EXPONENT) {
      return (p0 ? 0.0F : -0.0F); }

    // subnormal numbers need slightly different handling
    final boolean sub = (e2 < Float.MIN_EXPONENT);
    final int e3 = sub ? Float.MIN_EXPONENT : e2;
    final BoundedNatural d3 = (sub ? d2.shiftUp(e3-e2) : d2);
    final BoundedNatural n3 =
      n1.shiftUp(Floats.STORED_SIGNIFICAND_BITS);

    final int e4 = e3 - Floats.STORED_SIGNIFICAND_BITS;

    final BoundedNatural[] qr = n3.divideAndRemainder(d3);

    // round down or up?
    // want to know if remainder/denominator is more or less than 1/2
    // comparing 2*remainder to denominator
    // TODO: faster way to do this?
    final int c = qr[1].shiftUp(1).compareTo(d3);
    final int q4 = qr[0].intValue();
    final boolean even = (0x0 == (q4 & 0x1));
    final boolean down = (c < 0) || ((c == 0) && even);
    final int q;
    final int e;
    if (down) {
      q = q4;
      e = (sub ? e4 - 1 : e4); }
    else {
      final int q5 = q4 + 1;
      // handle carry if needed after round up
      final boolean carry = (Numbers.hiBit(q5) > Floats.SIGNIFICAND_BITS);
      q = carry ? q5 >>> 1 : q5;
      e = (sub ? (carry ? e4 : e4 - 1) : (carry ? e4 + 1 : e4)); }
    return Floats.makeFloat(!p0,e,q); }

  //--------------------------------------------------------------

  public static final double doubleValue  (final boolean p0,
                                           final BoundedNatural n0,
                                           final BoundedNatural d0,
                                           final int e0) {
    if (n0.isZero()) { return (p0 ? 0.0 : -0.0); }

    final boolean neg = !p0;

    // TODO: fix this hack
    final boolean large = (e0 >= 0);
    final BoundedNatural n00 = (large ? n0.shiftUp(e0) : n0);
    final BoundedNatural d00 = (large ? d0 : d0.shiftUp(-e0));

    // choose exponent, and shift numerator and denominator so
    // quotient has the right number of bits.
    final int e1 = n00.hiBit()-d00.hiBit()-1;
    final boolean small = (e1 > 0);
    final BoundedNatural n1 = small ? n00 : n00.shiftUp(-e1);
    final BoundedNatural d1 = small ? d00.shiftUp(e1) : d00;

    // ensure numerator is less than 2x denominator
    final BoundedNatural d11 = d1.shiftUp(1);
    final BoundedNatural d2;
    final int e2;
    if (n1.compareTo(d11) < 0) { d2 = d1; e2 = e1;}
    else { d2 = d11; e2 = e1 + 1; }

    // check for out of range
    if (e2 > Double.MAX_EXPONENT) {
      return (neg
              ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY); }
    if (e2 < Doubles.MINIMUM_SUBNORMAL_EXPONENT) {
      return (neg ? -0.0 : 0.0); }

    // subnormal numbers need slightly different handling
    final boolean sub = (e2 < Double.MIN_EXPONENT);
    final int e3 = (sub ? Double.MIN_EXPONENT : e2);
    final BoundedNatural d3 = sub ? d2.shiftUp(e3-e2) : d2;
    final BoundedNatural n3 =
      n1.shiftUp(Doubles.STORED_SIGNIFICAND_BITS);

    final int e4 = e3 - Doubles.STORED_SIGNIFICAND_BITS;

    final BoundedNatural[] qr = n3.divideAndRemainder(d3);
    final BoundedNatural qr0 = qr[0];
    final BoundedNatural qr1 = qr[1];

    // round down or up?
    // want to know if remainder/denominator is
    // more or less than 1/2
    // comparing 2*remainder to denominator
    // TODO: faster way to do this?
    final int c = - d3.compareTo(qr1.shiftUp(1));
    final long q4 = qr0.longValue();
    final boolean even = (0x0L == (q4 & 0x1L));
    final boolean down = (c < 0) || ((c == 0) && even);
    final long q;
    final int e;
    if (down) {
      q = q4;
      e = (sub ? e4-1 : e4); }
    else {
      final long q5 = q4+1;
      // handle carry if needed after round up
      final boolean carry = (Numbers.hiBit(q5) > Doubles.SIGNIFICAND_BITS);
      q = (carry ? q5 >>> 1 : q5);
      e = (sub ? (carry ? e4 : e4 - 1) : (carry ? e4 + 1 : e4)); }
    return Doubles.makeDouble(neg,q,e); }

  /** Half-even rounding to <code>double</code>.
   */

  @Override
  public final double doubleValue () {
    if (isNaN()) { return Double.NaN; }
    if (isInfinite()) {
      return nonNegative()
             ? Double.POSITIVE_INFINITY
             : Double.NEGATIVE_INFINITY; }
    if (isZero()) { return nonNegative() ? 0.0 : -0.0; }
    final BoundedNatural d0 = denominator();
    if (d0.isOne()) {
      return BigFloat.doubleValue(
        nonNegative(), numerator(), exponent()); }
    try {
      return doubleValue(
        nonNegative(), numerator(), denominator(), exponent());
    }
    catch (final Throwable t) { System.err.println(this); throw t; } }

  //--------------------------------------------------------------
  // Comparable methods
  //--------------------------------------------------------------

  @Override
  public final int compareTo (final RationalFloat q) {
    if (nonNegative() && (! q.nonNegative())) { return 1; }
    if ((! nonNegative()) && q.nonNegative()) { return -1; }
    // same signs
    final BoundedNatural n0d1 = numerator().multiply(q.denominator());
    final BoundedNatural n1d0 = q.numerator().multiply(denominator());
    final int e0 = exponent();
    final int e1 = q.exponent();
    final int c;
    if (e0 <= e1) {
      c = n0d1.compareTo(n1d0.shiftUp(e1-e0)); }
    else {
      c = n0d1.shiftUp(e0-e1).compareTo(n1d0); }
    return (nonNegative() ? c : -c); }

  //--------------------------------------------------------------
  // Object methods
  //--------------------------------------------------------------

  public final boolean equals (final RationalFloat q) {
    if (this == q) { return true; }
    if (null == q) { return false; }
    // need to handle zero separately because +0 == -0
    if (isZero()) { return q.isZero(); }
    final RationalFloat rf0 = reduce();
    final RationalFloat rf1 = q.reduce();
    // assuming reduced
    // split tests for debugging
    if (rf0.nonNegative() != rf1.nonNegative()) {
      //System.out.println("nonnegative");
      return false; }
    if (rf0.exponent() != rf1.exponent()) {
//      System.out.println("exponent: " + rf0.exponent() + " <> "
//                        + rf1.exponent());
      return false; }
    if (! rf0.numerator().equals(rf1.numerator())) {
//      System.out.println("numerator");
      return false; }
    if (! rf0.denominator().equals(rf1.denominator())) {
//      System.out.println("denominator");
      return false; }
    return true;  }

  @Override
  public boolean equals (final Object o) {
    if (!(o instanceof RationalFloat)) { return false; }
    return equals((RationalFloat) o); }

  @Override
  public int hashCode () {
    final RationalFloat r = reduce();
    int h = 17;
    h = (31*h) + (r.nonNegative() ? 1 : 0);
    h = (31*h) + r.exponent();
    h = (31*h) + Objects.hash(r.numerator(),r.denominator());
    return h; }

  public final String toHexString () {
    if (isNaN()) { return "NaN"; }
    if (isInfinite()) {
      return
        nonNegative() ? "POSITIVE_INFINITY" : "NEGATIVE_INFINITY"; }
    return
      (nonNegative() ? "" : "-")
        + "0x" + numerator().toHexString()
        + " / 0x" + denominator().toHexString()
        // TODO: hex exponent? Double.toHexString() prints decimal
        + " ^p" + exponent(); }

  @Override
  public final String toString () { return toHexString(); }

  //--------------------------------------------------------------
  // construction
  //--------------------------------------------------------------

  /** Finite values */
  private RationalFloat (final boolean p,
                         final BoundedNatural n,
                         final BoundedNatural d,
                         final int e) {
    assert null!=n : "null numerator!";
    assert null!=d : "null denominator!";
    _classification = Classification.FINITE;
    _nonNegative = p;
    _numerator = n;
    _denominator = d;
    _exponent = e; }

  /** Nonfinite values. */
  private RationalFloat (final Classification classification,
                         final boolean p) {
    _classification = classification;
    _nonNegative = p;
    _numerator = null;
    _denominator = null;
    _exponent = 0; }

  private static final RationalFloat makeFinite (final boolean p,
                                                 final BoundedNatural n,
                                                 final BoundedNatural d,
                                                 final int e) {
    return new RationalFloat(p, n, d, e); }

  private static final RationalFloat makeNaN () {
    return new RationalFloat(Classification.NAN, true); }

  private static final RationalFloat makeInfinity (final boolean p) {
    return new RationalFloat(Classification.INFINITE, p); }

  //--------------------------------------------------------------
  /** optimize denominator == 1 case. */

  private static final RationalFloat
  reduce (final boolean p,
          final BoundedNatural n,
          final int e) {

    if (n.isZero()) { return ZERO; }
    if (n.isOne()) {
      return makeFinite(p,BoundedNatural.ONE,BoundedNatural.ONE,e); }
    final int en = n.loBit();
    final BoundedNatural n0 = (en != 0) ? n.shiftDown(en) : n;
    final int e0 = (e + en);
    return makeFinite(p,n0,BoundedNatural.ONE,e0); }

  private static final RationalFloat
  reduce (final boolean p,
          final BoundedNatural n,
          final BoundedNatural d,
          final int e) {

    if (n.isZero()) { return ZERO; }
    if (d.isOne()) { return reduce(p,n,e); }
    // TODO: is numerator 1 case worth optimizing?
    if (n.isOne()) {
      final int ed = d.loBit();
      final BoundedNatural d0 = (ed != 0) ? d.shiftDown(ed) : d;
      final int e0 = e - ed;
      return makeFinite(p,BoundedNatural.ONE,d0,e0); }

    // general case
    final int en = n.loBit();
    final int ed = d.loBit();
    final BoundedNatural n0 = (en != 0) ? n.shiftDown(en) : n;
    final BoundedNatural d0 = (ed != 0) ? d.shiftDown(ed) : d;
    final int e0 = (e + en) - ed;

    // might have numerator or denominator 1 after shift
    if (d0.isOne()) {
      if (n0.isOne()) {
        return makeFinite(p,BoundedNatural.ONE,BoundedNatural.ONE,e0); }
      return makeFinite(p,n0,BoundedNatural.ONE,e0); }
    if (n0.isOne()) { return makeFinite(p,BoundedNatural.ONE,d0,e0); }

    final BoundedNatural gcd = n0.gcd(d0);
    final BoundedNatural n1 = n0.divide(gcd);
    final BoundedNatural d1 = d0.divide(gcd);
    // possibly more shifting to do, if n1 or d1 contains a power of 2
    final int en1 = n1.loBit();
    final int ed1 = d1.loBit();
    final BoundedNatural n2 = (en1 != 0) ? n1.shiftDown(en1) : n1;
    final BoundedNatural d2 = (ed1 != 0) ? d1.shiftDown(ed1) : d1;
    final int e2 = (e0 + en1) - ed1;
    return makeFinite(p,n2,d2,e2); }

  public final RationalFloat reduce () {
    if (isNaN()) { return NaN; }
    if (isInfinite()) {
      return nonNegative() ? POSITIVE_INFINITY : NEGATIVE_INFINITY; }
    if (isZero()) {
      return nonNegative() ? POSITIVE_ZERO : NEGATIVE_ZERO; }
    return reduce(nonNegative(),numerator(),denominator(),exponent()); }

  //--------------------------------------------------------------

  public static final RationalFloat valueOf (final boolean p,
                                             final BoundedNatural n,
                                             final BoundedNatural d,
                                             final int e) {
    //    return reduce(nonNegative,n,d,e); }
    return makeFinite(p,n,d,e); }

  public static final RationalFloat valueOf (final BigFloat bf) {
    //return reduce(p,n,e); }
    return makeFinite(
      bf.nonNegative(),
      bf.significand(),
      BoundedNatural.ONE,
      bf.exponent()); }

  public static final RationalFloat valueOf (final boolean p,
                                             final BoundedNatural n,
                                             final int e) {
    //return reduce(p,n,e); }
    return makeFinite(p,n,BoundedNatural.ONE,e); }

  public static final RationalFloat valueOf (final BigInteger n,
                                             final BigInteger d) {
    return valueOf(
      0 <= (n.signum()*d.signum()),
      BoundedNatural.valueOf(n.abs()),
      BoundedNatural.valueOf(d.abs()),
      0); }

  //--------------------------------------------------------------

  private static final RationalFloat valueOf (final boolean p0,
                                              final long t0,
                                              final int e0)  {
    if (0L==t0) { return ZERO; }
    //assert 0L < t0;
    final int shift = Numbers.loBit(t0);
    final long t1;
    final int e1;
    if ((0==shift)||(64==shift)) { t1=t0; e1=e0; }
    else { t1 = (t0 >>> shift); e1 = e0 + shift; }
    return valueOf(p0,BoundedNatural.valueOf(t1),e1); }

  public static final RationalFloat valueOf (final double z)  {
    if (Double.isFinite(z)) {
      return valueOf(
        Doubles.nonNegative(z),
        Doubles.significand(z),
        Doubles.exponent(z)); }
    if (Double.isNaN(z)) { return NaN; }
    if (Double.POSITIVE_INFINITY == z) { return POSITIVE_INFINITY; }
    if (Double.NEGATIVE_INFINITY == z) { return NEGATIVE_INFINITY; }

    throw new UnsupportedOperationException("shouldn't get here"); }

  //--------------------------------------------------------------

  private static final RationalFloat valueOf (final boolean p,
                                              final int t,
                                              final int e)  {
    if (0 == t) { return ZERO; }
    //assert 0 < t;
    return valueOf(p,BoundedNatural.valueOf(t),e); }

  public static final RationalFloat valueOf (final float z)  {
    if (Float.isFinite(z)) {
      return valueOf(
        Floats.nonNegative(z),
        Floats.significand(z),
        Floats.exponent(z)); }
    if (Float.isNaN(z)) { return NaN; }
    if (Float.POSITIVE_INFINITY == z) { return POSITIVE_INFINITY; }
    if (Float.NEGATIVE_INFINITY == z) { return NEGATIVE_INFINITY; }

    throw new UnsupportedOperationException("shouldn't get here"); }

  //--------------------------------------------------------------

  //  public static final RationalFloat valueOf (final byte x)  {
  //    final boolean nonNegative = (0 <= x);
  //    return valueOf(
  //      nonNegative,
  //      BoundedNatural.valueOf(nonNegative ? x : -x)); }
  //
  //  public static final RationalFloat valueOf (final short x)  {
  //    final boolean nonNegative = (0 <= x);
  //    return valueOf(
  //      nonNegative,
  //      BoundedNatural.valueOf(nonNegative ? x : -x)); }
  //
  //  public static final RationalFloat valueOf (final int x)  {
  //    final boolean nonNegative = (0 <= x);
  //    return valueOf(
  //      nonNegative,
  //      BoundedNatural.valueOf(nonNegative ? x : -x)); }
  //
  //  public static final RationalFloat valueOf (final long x)  {
  //    final boolean nonNegative = (0L <= x);
  //    return
  //      valueOf(nonNegative,BoundedNatural.valueOf(nonNegative ? x : -x)); }

  //--------------------------------------------------------------

  public static final RationalFloat valueOf (final Double x)  {
    return valueOf(x.doubleValue()); }

  public static final RationalFloat valueOf (final Float x)  {
    return valueOf(x.floatValue()); }

  public static final RationalFloat valueOf (final Byte x)  {
    return valueOf(x.byteValue()); }

  public static final RationalFloat valueOf (final Short x)  {
    return valueOf(x.shortValue()); }

  public static final RationalFloat valueOf (final Integer x)  {
    return valueOf(x.intValue()); }

  public static final RationalFloat valueOf (final BigInteger x)  {
    return valueOf(0<=x.signum(),BoundedNatural.valueOf(x.abs()),0); }

  public static final RationalFloat valueOf (final Long x)  {
    return valueOf(x.longValue()); }

  ////  public static final RationalFloat valueOf (final BigDecimal x)  {
  ////    throw Exceptions.unsupportedOperation(null,"valueOf",x); }

  public static final RationalFloat valueOf (final Object x)  {
    if (x instanceof RationalFloat) { return (RationalFloat) x; }
    if (x instanceof BigFloat) { return valueOf((BigFloat) x); }
    if (x instanceof BigInteger) { return valueOf((BigInteger) x); }
    if (x instanceof Double) { return valueOf((Double) x); }
    if (x instanceof Float) { return valueOf((Float) x); }
    if (x instanceof Byte) { return valueOf((Byte) x); }
    if (x instanceof Short) { return valueOf((Short) x); }
    if (x instanceof Integer) { return valueOf((Integer) x); }
    if (x instanceof Long) { return valueOf((Long) x); }
    if (x instanceof BoundedNatural) { return valueOf(x); }
    //    if (x instanceof BigDecimal) { return valueOf((BigDecimal) x); }
    throw Exceptions.unsupportedOperation(
      RationalFloat.class,"valueOf",x); }

  //--------------------------------------------------------------
}
//--------------------------------------------------------------
