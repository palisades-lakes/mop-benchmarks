package mop.java.test.accumulators;

import mop.java.accumulators.BigFloatAccumulator;
import mop.java.benchmarks.accumulate.Util;
import org.junit.jupiter.api.Test;

import static mop.java.test.accumulators.Shared.accumulators;

//----------------------------------------------------------------
/** Test summation algorithms.
 * <p>
 * <pre>
 * mvn -q test -Dtest=mop/jmh/test/accumulators/SumTest test > SumTest.txt
 * </pre>
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-09-19
 */

public final class TestSumJMH {

  @SuppressWarnings("static-method")
  @Test
  public final void infiniteSum () {
    //Debug.DEBUG=false;
    //Debug.println();
    //Debug.println("infinite");
    Common.infinityTests(
      Util.makeAccumulators(accumulators())); }

  @SuppressWarnings("static-method")
  @Test
  public final void overflowSum () {
    //Debug.DEBUG=false;
    //Debug.println();
    //Debug.println("overflow");
    Common.overflowTests(
      Util.makeAccumulators(accumulators())); }

  @SuppressWarnings("static-method")
  @Test
  public final void zeroSum () {
    //Debug.DEBUG=false;
    //Debug.println();
    //Debug.println("zeroSum");
    Common.zeroSumTests(
      Common.zeroSumGenerators(Shared.TEST_DIM),
      Util.makeAccumulators(accumulators())); }

  @SuppressWarnings("static-method")
  @Test
  public final void sum () {
    //Debug.DEBUG=false;
    //Debug.println();
    //Debug.println("sum");
    Common.sumTests(
      Common.generators(Shared.TEST_DIM),
      Util.makeAccumulators(accumulators()),
      BigFloatAccumulator.make()); }

  @SuppressWarnings("static-method")
  @Test
  public final void l2 () {
    //Debug.DEBUG=false;
    //Debug.println();
    //Debug.println("l2");
    Common.l2Tests(
      Common.generators(Shared.TEST_DIM),
      Util.makeAccumulators(accumulators()),
      BigFloatAccumulator.make()); }

  @SuppressWarnings("static-method")
  @Test
  public final void dot () {
    //Debug.DEBUG=false;
    //Debug.println();
    //Debug.println("dot");
    Common.dotTests(
      Common.generators(Shared.TEST_DIM),
      Util.makeAccumulators(accumulators()),
      BigFloatAccumulator.make()); }

  // TODO: pick expected behavior for non-finite input
  //  @SuppressWarnings("static-method")
  //  @Test
  //  public final void nanSum () {
  //    //Debug.DEBUG=false;
  //    //Debug.println();
  //    //Debug.println("infinite");
  //    Util.nonFiniteTests(
  //      Util.makeAccumulators(accumulators())); }

  //--------------------------------------------------------------
}
//--------------------------------------------------------------
