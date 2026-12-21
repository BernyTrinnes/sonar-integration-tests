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
   void minInt_ValidOperands_ReturnsMinimumValue() {
      final int arg1 = RandomUtils.secure().randomInt(0, Integer.MAX_VALUE / 2);
      assertThat(this.classInstance.min(arg1, arg1))
            .as("The minimum of equal integers should be that value")
            .isEqualTo(arg1);
      
      final int arg2 = RandomUtils.secure().randomInt(arg1 + 1, Integer.MAX_VALUE);
      assertThat(this.classInstance.min(arg1, arg2))
            .as("The smaller first integer should be returned")
            .isEqualTo(arg1);
      assertThat(this.classInstance.min(arg2, arg1))
            .as("The smaller second integer should be returned")
            .isEqualTo(arg1);
      assertThat(this.classInstance.min(arg1, -1 * arg2))
            .as("The negative integer should be the minimum")
            .isEqualTo(-1 * arg2);
   }
   
   @Test
   void minLong_ValidOperands_ReturnsMinimumValue() {
      final long arg1 = RandomUtils.secure().randomLong(0, Long.MAX_VALUE / 2);
      assertThat(this.classInstance.min(arg1, arg1))
            .as("The minimum of equal longs should be that value")
            .isEqualTo(arg1);
      
      final long arg2 = RandomUtils.secure().randomLong(arg1 + 1, Long.MAX_VALUE);
      assertThat(this.classInstance.min(arg1, arg2))
            .as("The smaller first long should be returned")
            .isEqualTo(arg1);
      assertThat(this.classInstance.min(arg2, arg1))
            .as("The smaller second long should be returned")
            .isEqualTo(arg1);
      assertThat(this.classInstance.min(arg1, -1 * arg2))
            .as("The negative long should be the minimum")
            .isEqualTo(-1 * arg2);
   }
}
