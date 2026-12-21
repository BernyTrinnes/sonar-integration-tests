package org.example.sit.rest.frontend.dto;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@code ResourceDDto}.
 */
class ResourceDDtoTest {
   @Test
   void toJson_ResourceDDto_ReturnsSerializedJson() {
      final ResourceDDto resourceDto = DtoHelper.createResourceDDto();
      final String expectedJson = getJsonRepresentation(resourceDto);
      final String actualJson = assertDoesNotThrow(() -> new ObjectMapper().writeValueAsString(resourceDto),
            "Serializing ResourceDDto should not throw an exception");
      assertEquals(expectedJson, actualJson, "Serialized ResourceDDto should match the expected JSON");
   }
   
   private String getJsonRepresentation(final ResourceDDto pResourceDDto) {
      return String.format("{\"id\":%d,\"param1\":\"%s\",\"param2\":%d,\"param3\":%b,\"param4\":[%s]}",
            pResourceDDto.getIdD(), pResourceDDto.getParamD1(), pResourceDDto.getParamD2(), pResourceDDto.getParamD3(),
            StringUtils.join(pResourceDDto.getParamD4(), ","));
   }
   
   @Test
   void fromJson_ValidResourceDDtoJson_ReturnsResourceDDto() {
      final ResourceDDto resourceDtoExpected = DtoHelper.createResourceDDto();
      final String json = getJsonRepresentation(resourceDtoExpected);
      final ResourceDDto resourceDto = assertDoesNotThrow(() -> new ObjectMapper().readValue(json, ResourceDDto.class),
            "Deserializing valid ResourceDDto JSON should not throw an exception");
      assertEquals(resourceDtoExpected, resourceDto, "Deserialized JSON should match the original ResourceDDto");
   }
}
