package org.example.sit.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.apache.commons.lang3.RandomUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@code CommonClassE}.
 */
class CommonClassEIT {
   private CommonClassE classInstance;
   
   @BeforeEach
   void setUp() {
      this.classInstance = new CommonClassE();
      assertNotNull(this.classInstance, "CommonClassE instance should be initialized");
   }
   
   @Test
   void minFloat_ZeroNaNAndOrderedValues_ReturnsExpectedMinimum() {
      assertThat(this.classInstance.min(0.0f, 0.0f))
            .as("The minimum of two positive float zeros should be positive zero")
            .isEqualTo(0.0f);
      assertThat(this.classInstance.min(0.0f, -0.0f))
            .as("The minimum of positive and negative float zero should be positive zero")
            .isEqualTo(0.0f);
      assertThat(this.classInstance.min(-0.0f, 0.0f))
            .as("The minimum of negative and positive float zero should be negative zero")
            .isEqualTo(-0.0f);
      assertThat(this.classInstance.min(-0.0f, -0.0f))
            .as("The minimum of two negative float zeros should be negative zero")
            .isEqualTo(-0.0f);
      
      final float arg1 = RandomUtils.secure().randomFloat(0.0f, Float.MAX_VALUE / 2.0f);
      assertThat(this.classInstance.min(Float.NaN, arg1))
            .as("A NaN first operand should produce NaN")
            .isNaN();
      assertThat(this.classInstance.min(arg1, Float.NaN))
            .as("A NaN second operand should produce NaN")
            .isNaN();
      assertThat(this.classInstance.min(arg1, arg1))
            .as("The minimum of equal floats should be that value")
            .isEqualTo(arg1);
      
      final float arg2 = RandomUtils.secure().randomFloat(arg1 + 1, Float.MAX_VALUE);
      assertThat(this.classInstance.min(arg1, arg2))
            .as("The smaller first float should be returned")
            .isEqualTo(arg1);
      assertThat(this.classInstance.min(arg2, arg1))
            .as("The smaller second float should be returned")
            .isEqualTo(arg1);
      assertThat(this.classInstance.min(arg1, -1 * arg2))
            .as("The negative float should be returned as the minimum")
            .isEqualTo(-1 * arg2);
   }
   
   @Test
   void minDouble_ZeroNaNAndOrderedValues_ReturnsExpectedMinimum() {
      assertThat(this.classInstance.min(0.0d, 0.0d))
            .as("The minimum of two positive double zeros should be positive zero")
            .isEqualTo(0.0d);
      assertThat(this.classInstance.min(0.0d, -0.0d))
            .as("The minimum of positive and negative double zero should be positive zero")
            .isEqualTo(0.0d);
      assertThat(this.classInstance.min(-0.0d, 0.0d))
            .as("The minimum of negative and positive double zero should be negative zero")
            .isEqualTo(-0.0d);
      assertThat(this.classInstance.min(-0.0d, -0.0d))
            .as("The minimum of two negative double zeros should be negative zero")
            .isEqualTo(-0.0d);
      
      final double arg1 = RandomUtils.secure().randomDouble(0.0d, Double.MAX_VALUE / 2.0d);
      assertThat(this.classInstance.min(Double.NaN, arg1))
            .as("A NaN first operand should produce NaN")
            .isNaN();
      assertThat(this.classInstance.min(arg1, Double.NaN))
            .as("A NaN second operand should produce NaN")
            .isNaN();
      assertThat(this.classInstance.min(arg1, arg1))
            .as("The minimum of equal doubles should be that value")
            .isEqualTo(arg1);
      
      final double arg2 = RandomUtils.secure().randomDouble(arg1 + 1, Double.MAX_VALUE);
      assertThat(this.classInstance.min(arg1, arg2))
            .as("The smaller first double should be returned")
            .isEqualTo(arg1);
      assertThat(this.classInstance.min(arg2, arg1))
            .as("The smaller second double should be returned")
            .isEqualTo(arg1);
      assertThat(this.classInstance.min(arg1, -1 * arg2))
            .as("The negative double should be returned as the minimum")
            .isEqualTo(-1 * arg2);
   }
}
