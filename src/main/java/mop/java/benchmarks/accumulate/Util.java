package mop.java.benchmarks.accumulate;

import mop.java.accumulators.Accumulator;
import mop.java.numbers.Doubles;
import mop.java.numbers.Numbers;
import mop.java.prng.Generator;
import mop.java.prng.PRNG;
import org.apache.commons.rng.UniformRandomProvider;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

/** Utilities
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-11-26
 */
@SuppressWarnings({"unchecked", "unused"})
public final class Util {

  public static final int TRYS = 63;

  //--------------------------------------------------------------

  public static final List<String> inexactAccumulators () {
    return
      Arrays.asList(
        "mop.java.accumulators.DoubleAccumulator",
        "mop.java.accumulators.DDAccumulator",
        "mop.java.accumulators.KahanAccumulator"); }

  public static final List<String> accumulators () {
    return
      Arrays.asList(
        "mop.java.accumulators.DistilledAccumulator",
        "mop.java.accumulators.ZhuHayesAccumulator",
        "mop.java.accumulators.BigFloatAccumulator",
        "mop.java.accumulators.RationalFloatAccumulator"); }

  //--------------------------------------------------------------

  public static final Accumulator
  makeAccumulator (final String className) {
    try {

      final Class c = Class.forName(className);
      final Method m = c.getMethod("make");
      return (Accumulator) m.invoke(null); }

    catch (final
      ClassNotFoundException
      | NoSuchMethodException
      | SecurityException
      | IllegalAccessException
      | IllegalArgumentException
      | InvocationTargetException e) {
      // e.printStackTrace();
      throw new RuntimeException(className,e); } }

  //--------------------------------------------------------------

  public static final List<Accumulator>
  makeAccumulators (final List<String> classNames) {
    return
      classNames
      .stream()
      .map(Util::makeAccumulator)
      .toList(); }

  //--------------------------------------------------------------

  private static final List<BigInteger>
  reduceBigInteger (final BigInteger n0,
                    final BigInteger d0) {
    final int shift =
      Math.min(Numbers.loBit(n0), Numbers.loBit(d0));
    final BigInteger n =
      ((shift != 0) ? n0.shiftRight(shift) : n0);
    final BigInteger d =
      ((shift != 0) ? d0.shiftRight(shift) : d0);
    if (n.equals(d)) {
      return List.of(BigInteger.ONE,BigInteger.ONE); }
    if (d.equals(BigInteger.ONE)) {
      return List.of(n,BigInteger.ONE); }
    if (n.equals(BigInteger.ONE)) {
      return List.of(BigInteger.ONE,d); }
    final BigInteger g = n.gcd(d);
    if (g.compareTo(BigInteger.ONE) > 0) {
      final BigInteger ng = n.divide(g);
      final BigInteger dg = d.divide(g);
      return List.of(ng,dg); }
    return List.of(n,d); }




  //--------------------------------------------------------------

  private static final List<Generator> baseGenerators (final int dim) {
    final UniformRandomProvider urp0 =
      PRNG.well44497b("seeds/Well44497b-2019-01-05.txt");
    final UniformRandomProvider urp1 =
      PRNG.well44497b("seeds/Well44497b-2019-01-07.txt");
    final UniformRandomProvider urp2 =
      PRNG.well44497b("seeds/Well44497b-2019-01-09.txt");
    final UniformRandomProvider urp3 =
      PRNG.well44497b("seeds/Well44497b-2019-01-11.txt");
    final UniformRandomProvider urp4 =
      PRNG.well44497b("seeds/Well44497b-2019-04-01.txt");

    // TODO: this doesn't seem correct....
    // as large as will still have finite float l2 norm squared
    final int emax = Doubles.deMax(dim)/2;
    final double dmax = Math.abs((double) (1<<emax));
    assert (0.0<dmax) : "\n0>= " + dmax + "\nemax=" + emax;
    return Arrays.asList(
      Doubles.gaussianGenerator(dim,urp1,0.0,dmax),
      Doubles.exponentialGenerator(dim,urp2,0.0,dmax),
      Doubles.laplaceGenerator(dim,urp3,0.0,dmax),
      Doubles.uniformGenerator(dim,urp4,-dmax,dmax),
      Doubles.finiteGenerator(dim,urp0,emax)); }

  private static final List<Generator>
  zeroSumGenerators (final List<Generator> gs0) {

    final List<Generator> gs1 =
      gs0.stream().map(Doubles::zeroSumGenerator)
      .toList();
    final UniformRandomProvider urp =
      PRNG.well44497b("seeds/Well44497b-2019-04-09.txt");
    final List<Generator> gs2 =
      gs1.stream().map((g) -> Doubles.shuffledGenerator(g,urp))
      .toList();
    return
      Stream
      .concat(gs1.stream(),gs2.stream())
      .toList(); }

  //--------------------------------------------------------------
  /** Generate <code>double[dim]</code> such that the sum of the
   * squares (and the sum of the elements) is very likely to be
   * finite.
   */

  public static final List<Generator>
  zeroSumGenerators (final int dim) {
    return zeroSumGenerators(baseGenerators(dim)); }

  //--------------------------------------------------------------
  /** Generate <code>double[dim]</code> such that the sum of the
   * squares (and the sum of the elements) is very likely to be
   * finite.
   */

  public static final List<Generator> generators (final int dim) {
    final List<Generator> gs0 = baseGenerators(dim);
    final List<Generator> gs1 = zeroSumGenerators(gs0);
    return Stream.concat(gs0.stream(),gs1.stream()).toList(); }

}
//--------------------------------------------------------------
