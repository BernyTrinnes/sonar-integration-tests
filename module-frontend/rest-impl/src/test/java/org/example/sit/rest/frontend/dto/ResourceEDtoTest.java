package org.example.sit.rest.frontend.dto;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@code ResourceEDto}.
 */
class ResourceEDtoTest {
   @Test
   void toJson_ResourceEDto_ReturnsSerializedJson() {
      final ResourceEDto resourceDto = DtoHelper.createResourceEDto();
      final String expectedJson = getJsonRepresentation(resourceDto);
      final String actualJson = assertDoesNotThrow(() -> new ObjectMapper().writeValueAsString(resourceDto),
            "Serializing ResourceEDto should not throw an exception");
      assertEquals(expectedJson, actualJson, "Serialized ResourceEDto should match the expected JSON");
   }
   
   private String getJsonRepresentation(final ResourceEDto pResourceEDto) {
      return String.format("{\"id\":%d,\"param1\":%d,\"param2\":\"%s\",\"param3\":\"%s\",\"param4\":%d," +
                  "\"param5\":%b,\"param6\":[%s]}", pResourceEDto.getIdE(), pResourceEDto.getParamE1(),
            pResourceEDto.getParamE2(), pResourceEDto.getParamE3(), pResourceEDto.getParamE4(),
            pResourceEDto.getParamE5(), StringUtils.join(pResourceEDto.getParamE6(), ","));
   }
   
   @Test
   void fromJson_ValidResourceEDtoJson_ReturnsResourceEDto() {
      final ResourceEDto resourceDtoExpected = DtoHelper.createResourceEDto();
      final String json = getJsonRepresentation(resourceDtoExpected);
      final ResourceEDto resourceDto = assertDoesNotThrow(() -> new ObjectMapper().readValue(json, ResourceEDto.class),
            "Deserializing valid ResourceEDto JSON should not throw an exception");
      assertEquals(resourceDtoExpected, resourceDto, "Deserialized JSON should match the original ResourceEDto");
   }
}
