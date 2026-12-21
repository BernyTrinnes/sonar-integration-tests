package org.example.sit.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.assertj.core.data.Offset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@code CommonClassD}.
 */
class CommonClassDIT {
   private static final Offset<Double> OFFSET = Offset.offset(0.01);
   
   private CommonClassD classInstance;
   
   @BeforeEach
   void setUp() {
      this.classInstance = new CommonClassD();
      
      assertNotNull(this.classInstance, "CommonClassD instance should be initialized");
   }
   
   @Test
   void getCubeSurface_SideLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A cube side below the minimum should be rejected")
            .isThrownBy(() -> this.classInstance.getCubeSurface(CommonClassesConstants.SIDE_VALUE_MIN - 1));
   }
   
   @Test
   void getCubeSurface_SideGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A cube side above the maximum should be rejected")
            .isThrownBy(() -> this.classInstance.getCubeSurface(CommonClassesConstants.SIDE_VALUE_MAX + 1));
   }
   
   @Test
   void getCubeSurface_ValidSide_ReturnsSurfaceArea() {
      assertThat(this.classInstance.getCubeSurface(10.0))
            .as("A cube with side 10 should have a surface area of 600")
            .isEqualTo(600.0);
   }
   
   @Test
   void getCubeVolume_SideLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A cube side below the minimum should be rejected")
            .isThrownBy(() -> this.classInstance.getCubeVolume(CommonClassesConstants.SIDE_VALUE_MIN - 1));
   }
   
   @Test
   void getCubeVolume_SideGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A cube side above the maximum should be rejected")
            .isThrownBy(() -> this.classInstance.getCubeVolume(CommonClassesConstants.SIDE_VALUE_MAX + 1));
   }
   
   @Test
   void getCubeVolume_ValidSide_ReturnsVolume() {
      assertThat(this.classInstance.getCubeVolume(20.0))
            .as("A cube with side 20 should have a volume of 8,000")
            .isEqualTo(8_000.0);
   }
   
   @Test
   void getCuboidSurface_SideALessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A cuboid side A below the minimum should be rejected")
            .isThrownBy(() -> this.classInstance.getCuboidSurface(CommonClassesConstants.SIDE_VALUE_MIN - 1,
                  CommonClassesConstants.SIDE_VALUE_MIN, CommonClassesConstants.SIDE_VALUE_MIN));
   }
   
   @Test
   void getCuboidSurface_SideBLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A cuboid side B below the minimum should be rejected")
            .isThrownBy(() -> this.classInstance.getCuboidSurface(CommonClassesConstants.SIDE_VALUE_MIN,
                  CommonClassesConstants.SIDE_VALUE_MIN - 1, CommonClassesConstants.SIDE_VALUE_MIN));
   }
   
   @Test
   void getCuboidSurface_SideCLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A cuboid side C below the minimum should be rejected")
            .isThrownBy(() -> this.classInstance.getCuboidSurface(CommonClassesConstants.SIDE_VALUE_MIN,
                  CommonClassesConstants.SIDE_VALUE_MIN, CommonClassesConstants.SIDE_VALUE_MIN - 1));
   }
   
   @Test
   void getCuboidSurface_SideAGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A cuboid side A above the maximum should be rejected")
            .isThrownBy(() -> this.classInstance.getCuboidSurface(CommonClassesConstants.SIDE_VALUE_MAX + 1,
                  CommonClassesConstants.SIDE_VALUE_MAX, CommonClassesConstants.SIDE_VALUE_MAX));
   }
   
   @Test
   void getCuboidSurface_SideBGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A cuboid side B above the maximum should be rejected")
            .isThrownBy(() -> this.classInstance.getCuboidSurface(CommonClassesConstants.SIDE_VALUE_MAX,
                  CommonClassesConstants.SIDE_VALUE_MAX + 1, CommonClassesConstants.SIDE_VALUE_MAX));
   }
   
   @Test
   void getCuboidSurface_SideCGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A cuboid side C above the maximum should be rejected")
            .isThrownBy(() -> this.classInstance.getCuboidSurface(CommonClassesConstants.SIDE_VALUE_MAX,
                  CommonClassesConstants.SIDE_VALUE_MAX, CommonClassesConstants.SIDE_VALUE_MAX + 1));
   }
   
   @Test
   void getCuboidSurface_ValidSides_ReturnsSurfaceArea() {
      assertThat(this.classInstance.getCuboidSurface(30.0, 40.0, 50.0))
            .as("A cuboid with sides 30, 40, and 50 should have a surface area of 9,400")
            .isEqualTo(9_400.0);
   }
   
   @Test
   void getCuboidVolume_SideALessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A cuboid side A below the minimum should be rejected")
            .isThrownBy(() -> this.classInstance.getCuboidVolume(CommonClassesConstants.SIDE_VALUE_MIN - 1,
                  CommonClassesConstants.SIDE_VALUE_MIN, CommonClassesConstants.SIDE_VALUE_MIN));
   }
   
   @Test
   void getCuboidVolume_SideBLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A cuboid side B below the minimum should be rejected")
            .isThrownBy(() -> this.classInstance.getCuboidVolume(CommonClassesConstants.SIDE_VALUE_MIN,
                  CommonClassesConstants.SIDE_VALUE_MIN - 1, CommonClassesConstants.SIDE_VALUE_MIN));
   }
   
   @Test
   void getCuboidVolume_SideCLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A cuboid side C below the minimum should be rejected")
            .isThrownBy(() -> this.classInstance.getCuboidVolume(CommonClassesConstants.SIDE_VALUE_MIN,
                  CommonClassesConstants.SIDE_VALUE_MIN, CommonClassesConstants.SIDE_VALUE_MIN - 1));
   }
   
   @Test
   void getCuboidVolume_SideAGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A cuboid side A above the maximum should be rejected")
            .isThrownBy(() -> this.classInstance.getCuboidVolume(CommonClassesConstants.SIDE_VALUE_MAX + 1,
                  CommonClassesConstants.SIDE_VALUE_MAX, CommonClassesConstants.SIDE_VALUE_MAX));
   }
   
   @Test
   void getCuboidVolume_SideBGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A cuboid side B above the maximum should be rejected")
            .isThrownBy(() -> this.classInstance.getCuboidVolume(CommonClassesConstants.SIDE_VALUE_MAX,
                  CommonClassesConstants.SIDE_VALUE_MAX + 1, CommonClassesConstants.SIDE_VALUE_MAX));
   }
   
   @Test
   void getCuboidVolume_SideCGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A cuboid side C above the maximum should be rejected")
            .isThrownBy(() -> this.classInstance.getCuboidVolume(CommonClassesConstants.SIDE_VALUE_MAX,
                  CommonClassesConstants.SIDE_VALUE_MAX, CommonClassesConstants.SIDE_VALUE_MAX + 1));
   }
   
   @Test
   void getCuboidVolume_ValidSides_ReturnsVolume() {
      assertThat(this.classInstance.getCuboidVolume(60.0, 70.0, 80.0))
            .as("A cuboid with sides 60, 70, and 80 should have a volume of 336,000")
            .isEqualTo(336_000.0);
   }
   
   @Test
   void getPyramidSurface_SideLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A pyramid side below the minimum should be rejected")
            .isThrownBy(() -> this.classInstance.getPyramidSurface(CommonClassesConstants.SIDE_VALUE_MIN - 1,
                  CommonClassesConstants.SIDE_VALUE_MIN));
   }
   
   @Test
   void getPyramidSurface_HeightLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A pyramid height below the minimum should be rejected")
            .isThrownBy(() -> this.classInstance.getPyramidSurface(CommonClassesConstants.SIDE_VALUE_MIN,
                  CommonClassesConstants.SIDE_VALUE_MIN - 1));
   }
   
   @Test
   void getPyramidSurface_SideGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A pyramid side above the maximum should be rejected")
            .isThrownBy(() -> this.classInstance.getPyramidSurface(CommonClassesConstants.SIDE_VALUE_MAX + 1,
                  CommonClassesConstants.SIDE_VALUE_MAX));
   }
   
   @Test
   void getPyramidSurface_HeightGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A pyramid height above the maximum should be rejected")
            .isThrownBy(() -> this.classInstance.getPyramidSurface(CommonClassesConstants.SIDE_VALUE_MAX,
                  CommonClassesConstants.SIDE_VALUE_MAX + 1));
   }
   
   @Test
   void getPyramidSurface_ValidDimensions_ReturnsSurfaceArea() {
      assertThat(this.classInstance.getPyramidSurface(90.0, 100.0))
            .as("A pyramid with side 90 and height 100 should have the expected surface area")
            .isCloseTo(27_838.54, OFFSET);
   }
   
   @Test
   void getPyramidVolume_SideLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A pyramid side below the minimum should be rejected")
            .isThrownBy(() -> this.classInstance.getPyramidVolume(CommonClassesConstants.SIDE_VALUE_MIN - 1,
                  CommonClassesConstants.SIDE_VALUE_MIN));
   }
   
   @Test
   void getPyramidVolume_HeightLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A pyramid height below the minimum should be rejected")
            .isThrownBy(() -> this.classInstance.getPyramidVolume(CommonClassesConstants.SIDE_VALUE_MIN,
                  CommonClassesConstants.SIDE_VALUE_MIN - 1));
   }
   
   @Test
   void getPyramidVolume_SideGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A pyramid side above the maximum should be rejected")
            .isThrownBy(() -> this.classInstance.getPyramidVolume(CommonClassesConstants.SIDE_VALUE_MAX + 1,
                  CommonClassesConstants.SIDE_VALUE_MAX));
   }
   
   @Test
   void getPyramidVolume_HeightGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A pyramid height above the maximum should be rejected")
            .isThrownBy(() -> this.classInstance.getPyramidVolume(CommonClassesConstants.SIDE_VALUE_MAX,
                  CommonClassesConstants.SIDE_VALUE_MAX + 1));
   }
   
   @Test
   void getPyramidVolume_ValidDimensions_ReturnsVolume() {
      assertThat(this.classInstance.getPyramidVolume(110.0, 120.0))
            .as("A pyramid with side 110 and height 120 should have a volume of 484,000")
            .isEqualTo(484_000.0);
   }
   
   @Test
   void getSphereSurface_RadiusLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A sphere radius below the minimum should be rejected")
            .isThrownBy(() -> this.classInstance.getSphereSurface(CommonClassesConstants.RADIUS_VALUE_MIN - 1));
   }
   
   @Test
   void getSphereSurface_RadiusGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A sphere radius above the maximum should be rejected")
            .isThrownBy(() -> this.classInstance.getSphereSurface(CommonClassesConstants.RADIUS_VALUE_MAX + 1));
   }
   
   @Test
   void getSphereSurface_ValidRadius_ReturnsSurfaceArea() {
      assertThat(this.classInstance.getSphereSurface(45.0))
            .as("A sphere with radius 45 should have the expected surface area")
            .isCloseTo(25_446.90, OFFSET);
   }
   
   @Test
   void getSphereVolume_RadiusLessThanMinimum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A sphere radius below the minimum should be rejected")
            .isThrownBy(() -> this.classInstance.getSphereVolume(CommonClassesConstants.RADIUS_VALUE_MIN - 1));
   }
   
   @Test
   void getSphereVolume_RadiusGreaterThanMaximum_ThrowsIllegalArgumentException() {
      assertThatIllegalArgumentException()
            .as("A sphere radius above the maximum should be rejected")
            .isThrownBy(() -> this.classInstance.getSphereVolume(CommonClassesConstants.RADIUS_VALUE_MAX + 1));
   }
   
   @Test
   void getSphereVolume_ValidRadius_ReturnsVolume() {
      assertThat(this.classInstance.getSphereVolume(55.0))
            .as("A sphere with radius 55 should have the expected volume")
            .isCloseTo(696_909.97, OFFSET);
   }
}
