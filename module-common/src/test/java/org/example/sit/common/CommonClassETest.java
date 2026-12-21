package org.example.sit.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.apache.commons.lang3.RandomUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@code CommonClassE}.
 */
class CommonClassETest {
   private CommonClassE classInstance;
   
   @BeforeEach
   void setUp() {
      this.classInstance = new CommonClassE();
      assertNotNull(this.classInstance, "CommonClassE instance should be initialized");
   }
   
   @Test
   void max_IntValues_ReturnsMaximumValue() {
      final int arg1 = RandomUtils.secure().randomInt(0, Integer.MAX_VALUE / 2);
      assertThat(this.classInstance.max(arg1, arg1))
            .as("Maximum of equal integer values")
            .isEqualTo(arg1);
      
      final int arg2 = RandomUtils.secure().randomInt(arg1 + 1, Integer.MAX_VALUE);
      assertThat(this.classInstance.max(arg1, arg2))
            .as("Maximum when the larger integer is second")
            .isEqualTo(arg2);
      assertThat(this.classInstance.max(arg2, arg1))
            .as("Maximum when the larger integer is first")
            .isEqualTo(arg2);
      assertThat(this.classInstance.max(arg1, -1 * arg2))
            .as("Maximum of a positive and negative integer")
            .isEqualTo(arg1);
   }
   
   @Test
   void max_LongValues_ReturnsMaximumValue() {
      final long arg1 = RandomUtils.secure().randomLong(0, Long.MAX_VALUE / 2);
      assertThat(this.classInstance.max(arg1, arg1))
            .as("Maximum of equal long values")
            .isEqualTo(arg1);
      
      final long arg2 = RandomUtils.secure().randomLong(arg1 + 1, Long.MAX_VALUE);
      assertThat(this.classInstance.max(arg1, arg2))
            .as("Maximum when the larger long is second")
            .isEqualTo(arg2);
      assertThat(this.classInstance.max(arg2, arg1))
            .as("Maximum when the larger long is first")
            .isEqualTo(arg2);
      assertThat(this.classInstance.max(arg1, -1 * arg2))
            .as("Maximum of a positive and negative long")
            .isEqualTo(arg1);
   }
}
