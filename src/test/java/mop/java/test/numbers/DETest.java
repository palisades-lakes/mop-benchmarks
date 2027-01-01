package mop.java.test.numbers;

import java.util.List;

import mop.java.numbers.BigFloat;
import mop.java.numbers.DE;
import mop.java.numbers.Doubles;
import mop.java.numbers.RationalFloat;
import mop.java.prng.Generator;
import mop.java.prng.PRNG;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

//----------------------------------------------------------------
/** Test desired properties of DE.
 * <p>
 * <pre>
 * mvn -q -Dtest=mop/java/test/numbers/DETest test > DETest.txt
 * </pre>
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2027-01-01
 */

@SuppressWarnings("unused")
public final class DETest {

  //--------------------------------------------------------------

  private static final int TRYS = 16;

  public static final Generator finiteDoubles () {
    return
      Doubles.finiteGenerator(
        PRNG.well44497b("seeds/Well44497b-2019-01-05.txt")); }

  public static final Generator subnormalDoubles () {
    return
      Doubles.subnormalGenerator(
        PRNG.well44497b("seeds/Well44497b-2019-01-07.txt")); }

  /** 'normal' as opposed to 'subnormal', not gaussian! */

  private static final Generator normalDoubles () {
    return
      Doubles.normalGenerator(
        PRNG.well44497b("seeds/Well44497b-2019-01-09.txt")); }

  private static final List<Generator> GENERATORS =
    List.of(finiteDoubles(),subnormalDoubles(), normalDoubles());

  private static final List<Double> EDGE_CASES =
    List.of(
      Double.NaN,
      Double.POSITIVE_INFINITY,
      Double.NEGATIVE_INFINITY,
      0.0,
      1.0,
      -1.0,
      Double.MAX_VALUE,
      Double.MIN_VALUE,
      Double.MIN_NORMAL,
      Math.E,
      Math.PI,
      -Double.MAX_VALUE,
      -Double.MIN_VALUE,
      -Double.MIN_NORMAL,
      -Math.E,
      -Math.PI);

  //--------------------------------------------------------------
  // TODO: round BigFloat answer to double, or compare as BigFloats?

  @Test
  public final void addFinite () {
    for (final Generator g0 : GENERATORS) {
      for (final Generator g1 : GENERATORS) {
        for (int i=0;i<TRYS;i++) {
          final double d0 = g0.nextDouble();
          for (int j=0;j<TRYS;j++) {
            final double d1 = g1.nextDouble();
            final DE d01 = DE.add(d0,d1);
            final double b01 = BigFloat.add(d0, d1).doubleValue();
            // TODO: handle NaN difference, ie, within method in DE
            Assertions.assertTrue(
              d01.contains(b01),
              "\nd0: " + Double.toHexString(d0) +
                "\nd1: " + Double.toHexString(d1) +
                "\nd01: " + d01.toHexString() +
                "\nb01: " + Double.toHexString(b01)); } } } } }

  @Test
  public final void addEdgeCases () {
    for (final double d0 : EDGE_CASES) {
      for (final double d1 : EDGE_CASES) {
        final DE d01 = DE.add(d0,d1);
        final double b01 = BigFloat.add(d0, d1).doubleValue();
        // TODO: handle NaN difference, ie, within method in DE
        Assertions.assertTrue(
          d01.contains(b01),
          "\nd0: " + Double.toHexString(d0) +
            "\nd1: " + Double.toHexString(d1) +
            "\nd01: " + d01.toHexString() +
            "\nb01: " + Double.toHexString(b01)); } } }

  //--------------------------------------------------------------

  @Test
  public final void subtractFinite () {
    for (final Generator g0 : GENERATORS) {
      for (final Generator g1 : GENERATORS) {
        for (int i=0;i<TRYS;i++) {
          final double d0 = g0.nextDouble();
          for (int j=0;j<TRYS;j++) {
            final double d1 = g1.nextDouble();
            final DE d01 = DE.subtract(d0,d1);
            final double b01 = BigFloat.subtract(d0, d1).doubleValue();
            // TODO: handle NaN difference, ie, within method in DE
            Assertions.assertTrue(
              d01.contains(b01),
              "\nd0: " + Double.toHexString(d0) +
                "\nd1: " + Double.toHexString(d1) +
                "\nd01: " + d01.toHexString() +
                "\nb01: " + Double.toHexString(b01)); } } } } }

  @Test
  public final void subtractEdgeCases () {
    for (final double d0 : EDGE_CASES) {
      for (final double d1 : EDGE_CASES) {
        final DE d01 = DE.subtract(d0,d1);
        final double b01 = BigFloat.subtract(d0, d1).doubleValue();
        // TODO: handle NaN difference, ie, within method in DE
        Assertions.assertTrue(
          d01.contains(b01),
          "\nd0: " + Double.toHexString(d0) +
            "\nd1: " + Double.toHexString(d1) +
            "\nd01: " + d01.toHexString() +
            "\nb01: " + Double.toHexString(b01)); } } }

  //--------------------------------------------------------------

  @Test
  public final void multiplyFinite () {
    for (final Generator g0 : GENERATORS) {
      for (final Generator g1 : GENERATORS) {
        for (int i=0;i<TRYS;i++) {
          final double d0 = g0.nextDouble();
          for (int j=0;j<TRYS;j++) {
            final double d1 = g1.nextDouble();
            final DE d01 = DE.multiply(d0,d1);
            final double b01 = BigFloat.multiply(d0, d1).doubleValue();
            // TODO: handle NaN difference, ie, within method in DE
            Assertions.assertTrue(
              d01.contains(b01),
              "\nd0: " + Double.toHexString(d0) +
                "\nd1: " + Double.toHexString(d1) +
                "\nd01: " + d01.toHexString() +
                "\nb01: " + Double.toHexString(b01)); } } } } }

  @Test
  public final void multiplyEdgeCases () {
    for (final double d0 : EDGE_CASES) {
      for (final double d1 : EDGE_CASES) {
        final DE d01 = DE.multiply(d0,d1);
        final double b01 = BigFloat.multiply(d0, d1).doubleValue();
        // TODO: handle NaN difference, ie, within method in DE
        Assertions.assertTrue(
          d01.contains(b01),
          "\nd0: " + Double.toHexString(d0) +
            "\nd1: " + Double.toHexString(d1) +
            "\nd01: " + d01.toHexString() +
            "\nb01: " + Double.toHexString(b01)); } } }

  //--------------------------------------------------------------

  @Test
  public final void squareFinite () {
    for (final Generator g : GENERATORS) {
      for (int i=0;i<TRYS;i++) {
        final double d = g.nextDouble();
        final DE d2 = DE.square(d);
        final double b2 = BigFloat.square(d).doubleValue();
        // TODO: handle NaN difference, ie, within method in DE
        Assertions.assertTrue(
          d2.contains(b2),
          "\nd: " + Double.toHexString(d) +
            "\nd2: " + d2.toHexString() +
            "\nb2: " + Double.toHexString(b2)); } } }

  @Test
  public final void squareEdgeCases () {
    for (final double d : EDGE_CASES) {
      final DE d2 = DE.square(d);
      final double b2 = BigFloat.square(d).doubleValue();
      // TODO: handle NaN difference, ie, within method in DE
      Assertions.assertTrue(
        d2.contains(b2),
        "\nd: " + Double.toHexString(d) +
          "\nd2: " + d2.toHexString() +
          "\nb2: " + Double.toHexString(b2)); } }

  //--------------------------------------------------------------

  @Test
  public final void divideFinite () {
    for (final Generator g0 : GENERATORS) {
      for (final Generator g1 : GENERATORS) {
        for (int i=0;i<TRYS;i++) {
          final double d0 = g0.nextDouble();
          for (int j=0;j<TRYS;j++) {
            final double d1 = g1.nextDouble();
            final DE d01 = DE.divide(d0,d1);
            final double b01 = RationalFloat.divide(d0, d1).doubleValue();
            // TODO: handle NaN difference, ie, within method in DE
            Assertions.assertTrue(
              d01.contains(b01),
              "\nd0: " + Double.toHexString(d0) +
                "\nd1: " + Double.toHexString(d1) +
                "\nd01: " + d01.toHexString() +
                "\nb01: " + Double.toHexString(b01)); } } } } }

  @Test
  public final void divideEdgeCases () {
    for (final double d0 : EDGE_CASES) {
      for (final double d1 : EDGE_CASES) {
        final DE d01 = DE.divide(d0,d1);
        final double r01 = RationalFloat.divide(d0, d1).doubleValue();
        // TODO: handle NaN difference, ie, within method in DE
        Assertions.assertTrue(
          d01.contains(r01),
          "\nd0: " + Double.toHexString(d0) +
            "\nd1: " + Double.toHexString(d1) +
            "\nd01: " + d01.toHexString() +
            "\nr01: " + RationalFloat.divide(d0, d1).toHexString() +
            "\nr01: " + Double.toHexString(r01)); } } }

//--------------------------------------------------------------
}
//--------------------------------------------------------------
