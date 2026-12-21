package org.example.sit.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.assertj.core.data.Offset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@code CommonClassA}.
 */
class CommonClassATest {
   private static final Offset<Double> OFFSET = Offset.offset(0.01);
   
   private CommonClassA classInstance;
   
   @BeforeEach
   void setUp() {
      this.classInstance = new CommonClassA();
      assertNotNull(this.classInstance, "CommonClassA instance should be initialized");
   }
   
   @Test
   void getSquareArea_SideLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Square area calculation should reject a side below the minimum")
            .isThrownBy(() -> this.classInstance.getSquareArea(CommonClassesConstants.SIDE_VALUE_MIN - 1));
   }
   
   @Test
   void getSquareArea_SideGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Square area calculation should reject a side above the maximum")
            .isThrownBy(() -> this.classInstance.getSquareArea(CommonClassesConstants.SIDE_VALUE_MAX + 1));
   }
   
   @Test
   void getSquareArea_ValidSide_ReturnsArea() {
      assertThat(this.classInstance.getSquareArea(10.0))
            .as("Square area calculation for a side of 10.0 should return 100.0")
            .isEqualTo(100.0);
   }
   
   @Test
   void getSquareCircumference_SideLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Square circumference calculation should reject a side below the minimum")
            .isThrownBy(
                  () -> this.classInstance.getSquareCircumference(CommonClassesConstants.SIDE_VALUE_MIN - 1));
   }
   
   @Test
   void getSquareCircumference_SideGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Square circumference calculation should reject a side above the maximum")
            .isThrownBy(
                  () -> this.classInstance.getSquareCircumference(CommonClassesConstants.SIDE_VALUE_MAX + 1));
   }
   
   @Test
   void getSquareCircumference_ValidSide_ReturnsCircumference() {
      assertThat(this.classInstance.getSquareCircumference(20.0))
            .as("Square circumference calculation for a side of 20.0 should return 80.0")
            .isEqualTo(80.0);
   }
   
   @Test
   void getRectangleArea_SideALessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Rectangle area calculation should reject side A below the minimum")
            .isThrownBy(
                  () -> this.classInstance.getRectangleArea(CommonClassesConstants.SIDE_VALUE_MIN - 1,
                        CommonClassesConstants.SIDE_VALUE_MIN));
   }
   
   @Test
   void getRectangleArea_SideBLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Rectangle area calculation should reject side B below the minimum")
            .isThrownBy(
                  () -> this.classInstance.getRectangleArea(CommonClassesConstants.SIDE_VALUE_MIN,
                        CommonClassesConstants.SIDE_VALUE_MIN - 1));
   }
   
   @Test
   void getRectangleArea_SideAGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Rectangle area calculation should reject side A above the maximum")
            .isThrownBy(
                  () -> this.classInstance.getRectangleArea(CommonClassesConstants.SIDE_VALUE_MAX + 1,
                        CommonClassesConstants.SIDE_VALUE_MAX));
   }
   
   @Test
   void getRectangleArea_SideBGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Rectangle area calculation should reject side B above the maximum")
            .isThrownBy(
                  () -> this.classInstance.getRectangleArea(CommonClassesConstants.SIDE_VALUE_MAX,
                        CommonClassesConstants.SIDE_VALUE_MAX + 1));
   }
   
   @Test
   void getRectangleArea_ValidSides_ReturnsArea() {
      assertThat(this.classInstance.getRectangleArea(30.0, 40.0))
            .as("Rectangle area calculation for sides 30.0 and 40.0 should return 1200.0")
            .isEqualTo(1_200.0);
   }
   
   @Test
   void getRectangleCircumference_SideALessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Rectangle circumference calculation should reject side A below the minimum")
            .isThrownBy(
                  () -> this.classInstance.getRectangleCircumference(CommonClassesConstants.SIDE_VALUE_MIN - 1,
                        CommonClassesConstants.SIDE_VALUE_MIN));
   }
   
   @Test
   void getRectangleCircumference_SideBLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Rectangle circumference calculation should reject side B below the minimum")
            .isThrownBy(
                  () -> this.classInstance.getRectangleCircumference(CommonClassesConstants.SIDE_VALUE_MIN,
                        CommonClassesConstants.SIDE_VALUE_MIN - 1));
   }
   
   @Test
   void getRectangleCircumference_SideAGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Rectangle circumference calculation should reject side A above the maximum")
            .isThrownBy(
                  () -> this.classInstance.getRectangleCircumference(CommonClassesConstants.SIDE_VALUE_MAX + 1,
                        CommonClassesConstants.SIDE_VALUE_MAX));
   }
   
   @Test
   void getRectangleCircumference_SideBGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Rectangle circumference calculation should reject side B above the maximum")
            .isThrownBy(
                  () -> this.classInstance.getRectangleCircumference(CommonClassesConstants.SIDE_VALUE_MAX,
                        CommonClassesConstants.SIDE_VALUE_MAX + 1));
   }
   
   @Test
   void getRectangleCircumference_ValidSides_ReturnsCircumference() {
      assertThat(this.classInstance.getRectangleCircumference(50.0, 60.0))
            .as("Rectangle circumference calculation for sides 50.0 and 60.0 should return 220.0")
            .isEqualTo(220.0);
   }
   
   @Test
   void getTriangleArea_SideALessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Triangle area calculation should reject side A below the minimum")
            .isThrownBy(
                  () -> this.classInstance.getTriangleArea(CommonClassesConstants.SIDE_VALUE_MIN - 1,
                        CommonClassesConstants.SIDE_VALUE_MIN, CommonClassesConstants.SIDE_VALUE_MIN));
   }
   
   @Test
   void getTriangleArea_SideBLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Triangle area calculation should reject side B below the minimum")
            .isThrownBy(
                  () -> this.classInstance.getTriangleArea(CommonClassesConstants.SIDE_VALUE_MIN,
                        CommonClassesConstants.SIDE_VALUE_MIN - 1,
                        CommonClassesConstants.SIDE_VALUE_MIN));
   }
   
   @Test
   void getTriangleArea_SideCLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Triangle area calculation should reject side C below the minimum")
            .isThrownBy(
                  () -> this.classInstance.getTriangleArea(CommonClassesConstants.SIDE_VALUE_MIN,
                        CommonClassesConstants.SIDE_VALUE_MIN,
                        CommonClassesConstants.SIDE_VALUE_MIN - 1));
   }
   
   @Test
   void getTriangleArea_SideAGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Triangle area calculation should reject side A above the maximum")
            .isThrownBy(
                  () -> this.classInstance.getTriangleArea(CommonClassesConstants.SIDE_VALUE_MAX + 1,
                        CommonClassesConstants.SIDE_VALUE_MAX, CommonClassesConstants.SIDE_VALUE_MAX));
   }
   
   @Test
   void getTriangleArea_SideBGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Triangle area calculation should reject side B above the maximum")
            .isThrownBy(
                  () -> this.classInstance.getTriangleArea(CommonClassesConstants.SIDE_VALUE_MAX,
                        CommonClassesConstants.SIDE_VALUE_MAX + 1,
                        CommonClassesConstants.SIDE_VALUE_MAX));
   }
   
   @Test
   void getTriangleArea_SideCGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Triangle area calculation should reject side C above the maximum")
            .isThrownBy(
                  () -> this.classInstance.getTriangleArea(CommonClassesConstants.SIDE_VALUE_MAX,
                        CommonClassesConstants.SIDE_VALUE_MAX,
                        CommonClassesConstants.SIDE_VALUE_MAX + 1));
   }
   
   @Test
   void getTriangleArea_ValidSides_ReturnsArea() {
      assertThat(this.classInstance.getTriangleArea(70.0, 80.0, 50.0))
            .as("Triangle area calculation for sides 70.0, 80.0, and 50.0 should return 1732.05")
            .isCloseTo(1_732.05, OFFSET);
   }
   
   @Test
   void getTriangleCircumference_SideALessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Triangle circumference calculation should reject side A below the minimum")
            .isThrownBy(
                  () -> this.classInstance.getTriangleCircumference(CommonClassesConstants.SIDE_VALUE_MIN - 1,
                        CommonClassesConstants.SIDE_VALUE_MIN, CommonClassesConstants.SIDE_VALUE_MIN));
   }
   
   @Test
   void getTriangleCircumference_SideBLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Triangle circumference calculation should reject side B below the minimum")
            .isThrownBy(
                  () -> this.classInstance.getTriangleCircumference(CommonClassesConstants.SIDE_VALUE_MIN,
                        CommonClassesConstants.SIDE_VALUE_MIN - 1,
                        CommonClassesConstants.SIDE_VALUE_MIN));
   }
   
   @Test
   void getTriangleCircumference_SideCLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Triangle circumference calculation should reject side C below the minimum")
            .isThrownBy(
                  () -> this.classInstance.getTriangleCircumference(CommonClassesConstants.SIDE_VALUE_MIN,
                        CommonClassesConstants.SIDE_VALUE_MIN,
                        CommonClassesConstants.SIDE_VALUE_MIN - 1));
   }
   
   @Test
   void getTriangleCircumference_SideAGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Triangle circumference calculation should reject side A above the maximum")
            .isThrownBy(
                  () -> this.classInstance.getTriangleCircumference(CommonClassesConstants.SIDE_VALUE_MAX + 1,
                        CommonClassesConstants.SIDE_VALUE_MAX, CommonClassesConstants.SIDE_VALUE_MAX));
   }
   
   @Test
   void getTriangleCircumference_SideBGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Triangle circumference calculation should reject side B above the maximum")
            .isThrownBy(
                  () -> this.classInstance.getTriangleCircumference(CommonClassesConstants.SIDE_VALUE_MAX,
                        CommonClassesConstants.SIDE_VALUE_MAX + 1,
                        CommonClassesConstants.SIDE_VALUE_MAX));
   }
   
   @Test
   void getTriangleCircumference_SideCGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Triangle circumference calculation should reject side C above the maximum")
            .isThrownBy(
                  () -> this.classInstance.getTriangleCircumference(CommonClassesConstants.SIDE_VALUE_MAX,
                        CommonClassesConstants.SIDE_VALUE_MAX,
                        CommonClassesConstants.SIDE_VALUE_MAX + 1));
   }
   
   @Test
   void getTriangleCircumference_ValidSides_ReturnsCircumference() {
      assertThat(this.classInstance.getTriangleCircumference(90.0, 100.0, 70.0))
            .as("Triangle circumference calculation for sides 90.0, 100.0, and 70.0 should return 260.0")
            .isEqualTo(260.0);
   }
   
   @Test
   void getCircleArea_RadiusLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Circle area calculation should reject a radius below the minimum")
            .isThrownBy(
                  () -> this.classInstance.getCircleArea(CommonClassesConstants.RADIUS_VALUE_MIN - 1));
   }
   
   @Test
   void getCircleArea_RadiusGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Circle area calculation should reject a radius above the maximum")
            .isThrownBy(
                  () -> this.classInstance.getCircleArea(CommonClassesConstants.RADIUS_VALUE_MAX + 1));
   }
   
   @Test
   void getCircleArea_ValidRadius_ReturnsArea() {
      assertThat(this.classInstance.getCircleArea(25.0))
            .as("Circle area calculation for a radius of 25.0 should return 1963.49")
            .isCloseTo(1_963.49, OFFSET);
   }
   
   @Test
   void getCircleCircumference_RadiusLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Circle circumference calculation should reject a radius below the minimum")
            .isThrownBy(
                  () -> this.classInstance.getCircleCircumference(CommonClassesConstants.RADIUS_VALUE_MIN - 1));
   }
   
   @Test
   void getCircleCircumference_RadiusGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("Circle circumference calculation should reject a radius above the maximum")
            .isThrownBy(
                  () -> this.classInstance.getCircleCircumference(CommonClassesConstants.RADIUS_VALUE_MAX + 1));
   }
   
   @Test
   void getCircleCircumference_ValidRadius_ReturnsCircumference() {
      assertThat(this.classInstance.getCircleCircumference(35.0))
            .as("Circle circumference calculation for a radius of 35.0 should return 219.91")
            .isCloseTo(219.91, OFFSET);
   }
}
