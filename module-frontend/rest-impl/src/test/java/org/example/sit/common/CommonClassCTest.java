package org.example.sit.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@code CommonClassC} from {@code module-common}.
 */
class CommonClassCTest {
   private CommonClassC classInstance;
   
   @BeforeEach
   void setUp() {
      this.classInstance = new CommonClassC();
      assertNotNull(this.classInstance, "CommonClassC instance should be initialized");
   }
   
   @Test
   void isStringEmpty_NullOrEmptyAndWhitespace_ReturnsExpectedResult() {
      assertThat(this.classInstance.isStringEmpty(null))
            .as("A null string should be considered empty")
            .isTrue();
      assertThat(this.classInstance.isStringEmpty(""))
            .as("An empty string should be considered empty")
            .isTrue();
      assertThat(this.classInstance.isStringEmpty(" "))
            .as("A whitespace-only string should not be considered empty")
            .isFalse();
      assertThat(this.classInstance.isStringEmpty(" \t\r\n"))
            .as("A string containing whitespace characters should not be considered empty")
            .isFalse();
      assertThat(this.classInstance.isStringEmpty("test"))
            .as("A non-empty string should not be considered empty")
            .isFalse();
      assertThat(this.classInstance.isStringEmpty(" test "))
            .as("A string with surrounding whitespace should not be considered empty")
            .isFalse();
   }
   
   @Test
   void isStringNotEmpty_NullOrEmptyAndWhitespace_ReturnsExpectedResult() {
      assertThat(this.classInstance.isStringNotEmpty(null))
            .as("A null string should not be considered non-empty")
            .isFalse();
      assertThat(this.classInstance.isStringNotEmpty(""))
            .as("An empty string should not be considered non-empty")
            .isFalse();
      assertThat(this.classInstance.isStringNotEmpty(" "))
            .as("A whitespace-only string should be considered non-empty")
            .isTrue();
      assertThat(this.classInstance.isStringNotEmpty(" \t\r\n"))
            .as("A string containing whitespace characters should be considered non-empty")
            .isTrue();
      assertThat(this.classInstance.isStringNotEmpty("test"))
            .as("A non-empty string should be considered non-empty")
            .isTrue();
      assertThat(this.classInstance.isStringNotEmpty(" test "))
            .as("A string with surrounding whitespace should be considered non-empty")
            .isTrue();
   }
   
   @Test
   void isStringBlank_NullWhitespaceAndText_ReturnsExpectedResult() {
      assertThat(this.classInstance.isStringBlank(null))
            .as("A null string should be considered blank")
            .isTrue();
      assertThat(this.classInstance.isStringBlank(""))
            .as("An empty string should be considered blank")
            .isTrue();
      assertThat(this.classInstance.isStringBlank(" "))
            .as("A whitespace-only string should be considered blank")
            .isTrue();
      assertThat(this.classInstance.isStringBlank(" \t\r\n"))
            .as("A string containing whitespace characters should be considered blank")
            .isTrue();
      assertThat(this.classInstance.isStringBlank("test"))
            .as("A non-blank string should not be considered blank")
            .isFalse();
      assertThat(this.classInstance.isStringBlank(" test "))
            .as("A string containing non-whitespace characters should not be considered blank")
            .isFalse();
   }
   
   @Test
   void isStringNotBlank_NullWhitespaceAndText_ReturnsExpectedResult() {
      assertThat(this.classInstance.isStringNotBlank(null))
            .as("A null string should not be considered non-blank")
            .isFalse();
      assertThat(this.classInstance.isStringNotBlank(""))
            .as("An empty string should not be considered non-blank")
            .isFalse();
      assertThat(this.classInstance.isStringNotBlank(" "))
            .as("A whitespace-only string should not be considered non-blank")
            .isFalse();
      assertThat(this.classInstance.isStringNotBlank(" \t\r\n"))
            .as("A string containing whitespace characters should not be considered non-blank")
            .isFalse();
      assertThat(this.classInstance.isStringNotBlank("test"))
            .as("A non-blank string should be considered non-blank")
            .isTrue();
      assertThat(this.classInstance.isStringNotBlank(" test "))
            .as("A string containing non-whitespace characters should be considered non-blank")
            .isTrue();
   }
}
