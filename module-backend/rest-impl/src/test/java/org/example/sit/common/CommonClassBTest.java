package org.example.sit.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


/**
 * Tests for {@code CommonClassB} from {@code module-common}.
 */
class CommonClassBTest {
   private CommonClassB classInstance;
   
   @BeforeEach
   void setUp() {
      this.classInstance = new CommonClassB();
      assertNotNull(this.classInstance, "CommonClassB instance should be initialized");
   }
   
   @Test
   void addInt_IntegerOverflow_ThrowsArithmeticException() {
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Adding two large positive integers should overflow")
            .isThrownBy(() -> this.classInstance.add(Integer.MAX_VALUE, 2));
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Adding two large negative integers should overflow")
            .isThrownBy(() -> this.classInstance.add(Integer.MIN_VALUE, -2));
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Adding a large positive second operand should overflow")
            .isThrownBy(() -> this.classInstance.add(2, Integer.MAX_VALUE));
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Adding a large negative second operand should overflow")
            .isThrownBy(() -> this.classInstance.add(-2, Integer.MIN_VALUE));
   }
   
   @Test
   void addInt_ValidOperands_ReturnsSum() {
      assertThat(this.classInstance.add(1, 2))
            .as("Adding two positive integers should return their sum")
            .isEqualTo(3);
      assertThat(this.classInstance.add(1, -2))
            .as("Adding a positive and negative integer should return their sum")
            .isEqualTo(-1);
      assertThat(this.classInstance.add(-1, 2))
            .as("Adding a negative and positive integer should return their sum")
            .isEqualTo(1);
      assertThat(this.classInstance.add(-1, -2))
            .as("Adding two negative integers should return their sum")
            .isEqualTo(-3);
      assertThat(this.classInstance.add(2, 1))
            .as("Adding integers in reversed order should return their sum")
            .isEqualTo(3);
      assertThat(this.classInstance.add(2, -1))
            .as("Adding a positive integer to a smaller negative should sum correctly")
            .isEqualTo(1);
      assertThat(this.classInstance.add(-2, 1))
            .as("Adding a negative integer to a smaller positive should sum correctly")
            .isEqualTo(-1);
      assertThat(this.classInstance.add(-2, -1))
            .as("Adding negative integers in reversed order should return their sum")
            .isEqualTo(-3);
   }
   
   @Test
   void addLong_LongOverflow_ThrowsArithmeticException() {
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Adding two large positive longs should overflow")
            .isThrownBy(() -> this.classInstance.add(Long.MAX_VALUE, 2L));
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Adding two large negative longs should overflow")
            .isThrownBy(() -> this.classInstance.add(Long.MIN_VALUE, -2L));
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Adding a large positive second long should overflow")
            .isThrownBy(() -> this.classInstance.add(2L, Long.MAX_VALUE));
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Adding a large negative second long should overflow")
            .isThrownBy(() -> this.classInstance.add(-2L, Long.MIN_VALUE));
   }
   
   @Test
   void addLong_ValidOperands_ReturnsSum() {
      assertThat(this.classInstance.add(3L, 4L))
            .as("Adding two positive longs should return their sum")
            .isEqualTo(7L);
      assertThat(this.classInstance.add(3L, -4L))
            .as("Adding a positive and negative long should return their sum")
            .isEqualTo(-1L);
      assertThat(this.classInstance.add(-3L, 4L))
            .as("Adding a negative and positive long should return their sum")
            .isEqualTo(1L);
      assertThat(this.classInstance.add(-3L, -4L))
            .as("Adding two negative longs should return their sum")
            .isEqualTo(-7L);
      assertThat(this.classInstance.add(4L, 3L))
            .as("Adding longs in reversed order should return their sum")
            .isEqualTo(7L);
      assertThat(this.classInstance.add(4L, -3L))
            .as("Adding a positive long to a smaller negative should sum correctly")
            .isEqualTo(1L);
      assertThat(this.classInstance.add(-4L, 3L))
            .as("Adding a negative long to a smaller positive should sum correctly")
            .isEqualTo(-1L);
      assertThat(this.classInstance.add(-4L, -3L))
            .as("Adding negative longs in reversed order should return their sum")
            .isEqualTo(-7L);
   }
   
   @Test
   void subtractInt_IntegerOverflow_ThrowsArithmeticException() {
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Subtracting a positive integer from the minimum should overflow")
            .isThrownBy(() -> this.classInstance.subtract(Integer.MIN_VALUE, 2));
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Subtracting the maximum integer from a negative should overflow")
            .isThrownBy(() -> this.classInstance.subtract(-2, Integer.MAX_VALUE));
   }
   
   @Test
   void subtractInt_ValidOperands_ReturnsDifference() {
      assertThat(this.classInstance.subtract(5, 6))
            .as("Subtracting a larger positive integer returns a negative difference")
            .isEqualTo(-1);
      assertThat(this.classInstance.subtract(5, -6))
            .as("Subtracting a negative integer increases the result")
            .isEqualTo(11);
      assertThat(this.classInstance.subtract(-5, 6))
            .as("Subtracting a positive integer from a negative returns a negative result")
            .isEqualTo(-11);
      assertThat(this.classInstance.subtract(-5, -6))
            .as("Subtracting a smaller negative integer returns a positive result")
            .isEqualTo(1);
      assertThat(this.classInstance.subtract(6, 5))
            .as("Subtracting a smaller positive integer returns a positive difference")
            .isEqualTo(1);
      assertThat(this.classInstance.subtract(6, -5))
            .as("Subtracting a negative integer from a positive increases the result")
            .isEqualTo(11);
      assertThat(this.classInstance.subtract(-6, 5))
            .as("Subtracting a positive integer from a negative decreases the result")
            .isEqualTo(-11);
      assertThat(this.classInstance.subtract(-6, -5))
            .as("Subtracting a larger negative integer returns a negative difference")
            .isEqualTo(-1);
   }
   
   @Test
   void subtractLong_LongOverflow_ThrowsArithmeticException() {
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Subtracting a positive long from the minimum should overflow")
            .isThrownBy(() -> this.classInstance.subtract(Long.MIN_VALUE, 2L));
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Subtracting the maximum long from a negative should overflow")
            .isThrownBy(() -> this.classInstance.subtract(-2L, Long.MAX_VALUE));
   }
   
   @Test
   void subtractLong_ValidOperands_ReturnsDifference() {
      assertThat(this.classInstance.subtract(7L, 8L))
            .as("Subtracting a larger positive long returns a negative difference")
            .isEqualTo(-1L);
      assertThat(this.classInstance.subtract(7L, -8L)).as("Subtracting a negative long increases the result")
            .isEqualTo(15L);
      assertThat(this.classInstance.subtract(-7L, 8L))
            .as("Subtracting a positive long from a negative returns a negative result")
            .isEqualTo(-15L);
      assertThat(this.classInstance.subtract(-7L, -8L))
            .as("Subtracting a smaller negative long returns a positive result")
            .isEqualTo(1L);
      assertThat(this.classInstance.subtract(8L, 7L))
            .as("Subtracting a smaller positive long returns a positive difference")
            .isEqualTo(1L);
      assertThat(this.classInstance.subtract(8L, -7L))
            .as("Subtracting a negative long from a positive increases the result")
            .isEqualTo(15L);
      assertThat(this.classInstance.subtract(-8L, 7L))
            .as("Subtracting a positive long from a negative decreases the result")
            .isEqualTo(-15L);
      assertThat(this.classInstance.subtract(-8L, -7L))
            .as("Subtracting a larger negative long returns a negative difference")
            .isEqualTo(-1L);
   }
   
   @Test
   void multiplyInt_IntegerOverflow_ThrowsArithmeticException() {
      assertThatExceptionOfType(ArithmeticException.class).as("Multiplying the maximum integer by two should overflow")
            .isThrownBy(() -> this.classInstance.multiply(Integer.MAX_VALUE, 2));
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Multiplying the minimum integer by negative two should overflow")
            .isThrownBy(() -> this.classInstance.multiply(Integer.MIN_VALUE, -2));
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Multiplying two with the maximum integer should overflow")
            .isThrownBy(() -> this.classInstance.multiply(2, Integer.MAX_VALUE));
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Multiplying negative two with the minimum integer should overflow")
            .isThrownBy(() -> this.classInstance.multiply(-2, Integer.MIN_VALUE));
   }
   
   @Test
   void multiplyInt_ValidOperands_ReturnsProduct() {
      assertThat(this.classInstance.multiply(9, 10))
            .as("Multiplying two positive integers should return their product")
            .isEqualTo(90);
      assertThat(this.classInstance.multiply(9, -10))
            .as("Multiplying a positive and negative integer should return a negative product")
            .isEqualTo(-90);
      assertThat(this.classInstance.multiply(-9, 10))
            .as("Multiplying a negative and positive integer should return a negative product")
            .isEqualTo(-90);
      assertThat(this.classInstance.multiply(-9, -10))
            .as("Multiplying two negative integers should return a positive product")
            .isEqualTo(90);
      assertThat(this.classInstance.multiply(10, 9))
            .as("Multiplying integers in reversed order should return their product")
            .isEqualTo(90);
      assertThat(this.classInstance.multiply(10, -9))
            .as("Multiplying a positive integer by a negative should return a negative product")
            .isEqualTo(-90);
      assertThat(this.classInstance.multiply(-10, 9))
            .as("Multiplying a negative integer by a positive should return a negative product")
            .isEqualTo(-90);
      assertThat(this.classInstance.multiply(-10, -9))
            .as("Multiplying negative integers in reversed order should return a positive product")
            .isEqualTo(90);
   }
   
   @Test
   void multiplyLong_LongOverflow_ThrowsArithmeticException() {
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Multiplying the maximum long by two should overflow")
            .isThrownBy(() -> this.classInstance.multiply(Long.MAX_VALUE, 2L));
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Multiplying the minimum long by negative two should overflow")
            .isThrownBy(() -> this.classInstance.multiply(Long.MIN_VALUE, -2L));
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Multiplying the minimum long by negative one should overflow")
            .isThrownBy(() -> this.classInstance.multiply(Long.MIN_VALUE, -1L));
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Multiplying two with the maximum long should overflow")
            .isThrownBy(() -> this.classInstance.multiply(2L, Long.MAX_VALUE));
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Multiplying negative two with the minimum long should overflow")
            .isThrownBy(() -> this.classInstance.multiply(-2L, Long.MIN_VALUE));
   }
   
   @Test
   void multiplyLong_ValidOperands_ReturnsProduct() {
      assertThat(this.classInstance.multiply(11L, 12L))
            .as("Multiplying two positive longs should return their product")
            .isEqualTo(132L);
      assertThat(this.classInstance.multiply(11L, -12L))
            .as("Multiplying a positive and negative long should return a negative product")
            .isEqualTo(-132L);
      assertThat(this.classInstance.multiply(-11L, 12L))
            .as("Multiplying a negative and positive long should return a negative product")
            .isEqualTo(-132L);
      assertThat(this.classInstance.multiply(-11L, -12L))
            .as("Multiplying two negative longs should return a positive product")
            .isEqualTo(132L);
      assertThat(this.classInstance.multiply(12L, 11L))
            .as("Multiplying longs in reversed order should return their product")
            .isEqualTo(132L);
      assertThat(this.classInstance.multiply(12L, -11L))
            .as("Multiplying a positive long by a negative should return a negative product")
            .isEqualTo(-132L);
      assertThat(this.classInstance.multiply(-12L, 11L))
            .as("Multiplying a negative long by a positive should return a negative product")
            .isEqualTo(-132L);
      assertThat(this.classInstance.multiply(-12L, -11L))
            .as("Multiplying negative longs in reversed order should return a positive product")
            .isEqualTo(132L);
      assertThat(this.classInstance.multiply(0L, 1L))
            .as("Multiplying by zero should return zero")
            .isZero();
   }
   
   @Test
   void divideInt_ZeroDivisor_ThrowsArithmeticException() {
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Dividing an integer by zero should throw")
            .isThrownBy(() -> this.classInstance.divide(Integer.MAX_VALUE, 0));
   }
   
   @Test
   void divideInt_NonZeroDivisor_ReturnsQuotient() {
      assertThat(this.classInstance.divide(13, 14))
            .as("Dividing a smaller positive integer should truncate to zero")
            .isZero();
      assertThat(this.classInstance.divide(13, -14))
            .as("Dividing a smaller positive integer by a negative should truncate to zero")
            .isZero();
      assertThat(this.classInstance.divide(-13, 14))
            .as("Dividing a smaller negative integer should truncate to zero")
            .isZero();
      assertThat(this.classInstance.divide(-13, -14))
            .as("Dividing a smaller negative integer by a negative should truncate to zero")
            .isZero();
      assertThat(this.classInstance.divide(26, 13))
            .as("Dividing positive integers should return their quotient").isEqualTo(2);
      assertThat(this.classInstance.divide(26, -13))
            .as("Dividing a positive integer by a negative returns a negative quotient")
            .isEqualTo(-2);
      assertThat(this.classInstance.divide(-26, 13))
            .as("Dividing a negative integer by a positive returns a negative quotient")
            .isEqualTo(-2);
      assertThat(this.classInstance.divide(-26, -13))
            .as("Dividing two negative integers returns a positive quotient")
            .isEqualTo(2);
   }
   
   @Test
   void divideLong_ZeroDivisor_ThrowsArithmeticException() {
      assertThatExceptionOfType(ArithmeticException.class)
            .as("Dividing a long by zero should throw")
            .isThrownBy(() -> this.classInstance.divide(Long.MAX_VALUE, 0L));
   }
   
   @Test
   void divideLong_NonZeroDivisor_ReturnsQuotient() {
      assertThat(this.classInstance.divide(11L, 12L))
            .as("Dividing a smaller positive long should truncate to zero")
            .isZero();
      assertThat(this.classInstance.divide(11L, -12L))
            .as("Dividing a smaller positive long by a negative should truncate to zero")
            .isZero();
      assertThat(this.classInstance.divide(-11L, 12L))
            .as("Dividing a smaller negative long should truncate to zero")
            .isZero();
      assertThat(this.classInstance.divide(-11L, -12L))
            .as("Dividing a smaller negative long by a negative should truncate to zero")
            .isZero();
      assertThat(this.classInstance.divide(30L, 15L))
            .as("Dividing positive longs should return their quotient")
            .isEqualTo(2L);
      assertThat(this.classInstance.divide(30L, -15L))
            .as("Dividing a positive long by a negative returns a negative quotient")
            .isEqualTo(-2L);
      assertThat(this.classInstance.divide(-30L, 15L))
            .as("Dividing a negative long by a positive returns a negative quotient")
            .isEqualTo(-2L);
      assertThat(this.classInstance.divide(-30L, -15L))
            .as("Dividing two negative longs returns a positive quotient")
            .isEqualTo(2L);
   }
}
