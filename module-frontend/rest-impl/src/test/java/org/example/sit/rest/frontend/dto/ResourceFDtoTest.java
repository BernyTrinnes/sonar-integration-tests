package org.example.sit.rest.frontend.dto;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@code ResourceFDto}.
 */
class ResourceFDtoTest {
   @Test
   void toJson_ResourceFDto_ReturnsSerializedJson() {
      final ResourceFDto resourceDto = DtoHelper.createResourceFDto();
      final String expectedJson = getJsonRepresentation(resourceDto);
      final String actualJson = assertDoesNotThrow(() -> new ObjectMapper().writeValueAsString(resourceDto),
            "Serializing ResourceFDto should not throw an exception");
      assertEquals(expectedJson, actualJson, "Serialized ResourceFDto should match the expected JSON");
   }
   
   private String getJsonRepresentation(final ResourceFDto pResourceFDto) {
      return String.format("{\"id\":%d,\"param1\":\"%s\",\"param2\":%d,\"param3\":\"%s\",\"param4\":\"%s\"," +
                  "\"param5\":%b,\"param6\":%d,\"param7\":\"%s\",\"param8\":[\"%s\"]}", pResourceFDto.getIdF(),
            pResourceFDto.getParamF1(), pResourceFDto.getParamF2(), pResourceFDto.getParamF3(),
            pResourceFDto.getParamF4(), pResourceFDto.getParamF5(), pResourceFDto.getParamF6(),
            pResourceFDto.getParamF7(), StringUtils.join(pResourceFDto.getParamF8(), "\",\""));
   }
   
   @Test
   void fromJson_ValidResourceFDtoJson_ReturnsResourceFDto() {
      final ResourceFDto resourceDtoExpected = DtoHelper.createResourceFDto();
      final String json = getJsonRepresentation(resourceDtoExpected);
      final ResourceFDto resourceDto = assertDoesNotThrow(() -> new ObjectMapper().readValue(json, ResourceFDto.class),
            "Deserializing valid ResourceFDto JSON should not throw an exception");
      assertEquals(resourceDtoExpected, resourceDto, "Deserialized JSON should match the original ResourceFDto");
   }
}
