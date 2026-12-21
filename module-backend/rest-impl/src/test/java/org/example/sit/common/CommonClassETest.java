package org.example.sit.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.apache.commons.lang3.RandomUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@code CommonClassE} from {@code module-common}.
 */
class CommonClassETest {
   private CommonClassE classInstance;
   
   @BeforeEach
   void setUp() {
      this.classInstance = new CommonClassE();
      assertNotNull(this.classInstance, "CommonClassE instance should be initialized");
   }
   
   @Test
   void maxFloat_FloatingPointValues_ReturnsMaximumValue() {
      assertThat(this.classInstance.max(0.0f, 0.0f))
            .as("Maximum of two positive zero values")
            .isEqualTo(0.0f);
      assertThat(this.classInstance.max(0.0f, -0.0f))
            .as("Maximum of positive and negative zero")
            .isEqualTo(0.0f);
      assertThat(this.classInstance.max(-0.0f, 0.0f))
            .as("Maximum of negative and positive zero")
            .isEqualTo(-0.0f);
      assertThat(this.classInstance.max(-0.0f, -0.0f))
            .as("Maximum of two negative zero values")
            .isEqualTo(-0.0f);
      
      final float arg1 = RandomUtils.secure().randomFloat(0.0f, Float.MAX_VALUE / 2.0f);
      assertThat(this.classInstance.max(Float.NaN, arg1))
            .as("Maximum with NaN as the first value should be NaN")
            .isNaN();
      assertThat(this.classInstance.max(arg1, Float.NaN))
            .as("Maximum with NaN as the second value should be NaN")
            .isNaN();
      assertThat(this.classInstance.max(arg1, arg1))
            .as("Maximum of equal finite float values")
            .isEqualTo(arg1);
      
      final float arg2 = RandomUtils.secure().randomFloat(arg1 + 1, Float.MAX_VALUE);
      assertThat(this.classInstance.max(arg1, arg2))
            .as("Maximum when the larger float is second")
            .isEqualTo(arg2);
      assertThat(this.classInstance.max(arg2, arg1))
            .as("Maximum when the larger float is first")
            .isEqualTo(arg2);
      assertThat(this.classInstance.max(arg1, -1 * arg2))
            .as("Maximum of a positive and negative float")
            .isEqualTo(arg1);
   }
   
   @Test
   void maxDouble_FloatingPointValues_ReturnsMaximumValue() {
      assertThat(this.classInstance.max(0.0d, 0.0d))
            .as("Maximum of two positive zero values")
            .isEqualTo(0.0d);
      assertThat(this.classInstance.max(0.0d, -0.0d))
            .as("Maximum of positive and negative zero")
            .isEqualTo(0.0d);
      assertThat(this.classInstance.max(-0.0d, 0.0d))
            .as("Maximum of negative and positive zero")
            .isEqualTo(-0.0d);
      assertThat(this.classInstance.max(-0.0d, -0.0d))
            .as("Maximum of two negative zero values")
            .isEqualTo(-0.0d);
      
      final double arg1 = RandomUtils.secure().randomDouble(0.0d, Double.MAX_VALUE / 2.0d);
      assertThat(this.classInstance.max(Double.NaN, arg1))
            .as("Maximum with NaN as the first value should be NaN")
            .isNaN();
      assertThat(this.classInstance.max(arg1, Double.NaN))
            .as("Maximum with NaN as the second value should be NaN")
            .isNaN();
      assertThat(this.classInstance.max(arg1, arg1))
            .as("Maximum of equal finite double values")
            .isEqualTo(arg1);
      
      final double arg2 = RandomUtils.secure().randomDouble(arg1 + 1, Double.MAX_VALUE);
      assertThat(this.classInstance.max(arg1, arg2))
            .as("Maximum when the larger double is second")
            .isEqualTo(arg2);
      assertThat(this.classInstance.max(arg2, arg1))
            .as("Maximum when the larger double is first")
            .isEqualTo(arg2);
      assertThat(this.classInstance.max(arg1, -1 * arg2))
            .as("Maximum of a positive and negative double")
            .isEqualTo(arg1);
   }
}
