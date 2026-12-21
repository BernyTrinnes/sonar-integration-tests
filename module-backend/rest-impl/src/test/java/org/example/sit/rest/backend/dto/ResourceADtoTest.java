package org.example.sit.rest.backend.dto;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@code ResourceADto}.
 */
class ResourceADtoTest {
   @Test
   void toJson_ResourceADto_ReturnsSerializedJson() {
      final ResourceADto resourceDto = DtoHelper.createResourceADto();
      final String expectedJson = getJsonRepresentation(resourceDto);
      
      assertDoesNotThrow(() -> {
         final ObjectMapper mapper = new ObjectMapper();
         final String actualJson = mapper.writeValueAsString(resourceDto);
         assertEquals(expectedJson, actualJson, "Serialized ResourceADto should match the expected JSON");
      }, "Serializing ResourceADto should not throw an exception");
   }
   
   private String getJsonRepresentation(final ResourceADto pResourceADto) {
      return String.format("{\"id\":%d,\"param1\":\"%s\",\"param2\":%b,\"param3\":[%s]}",
            pResourceADto.getIdA(), pResourceADto.getParamA1(), pResourceADto.getParamA2(),
            StringUtils.join(pResourceADto.getParamA3(), ","));
   }
   
   @Test
   void fromJson_ValidResourceADtoJson_ReturnsResourceADto() {
      final ResourceADto resourceDtoExpected = DtoHelper.createResourceADto();
      final String json = getJsonRepresentation(resourceDtoExpected);
      
      assertDoesNotThrow(() -> {
         final ObjectMapper mapper = new ObjectMapper();
         final ResourceADto resourceDto = mapper.readValue(json, ResourceADto.class);
         assertEquals(resourceDtoExpected, resourceDto, "Deserialized JSON should match the original ResourceADto");
      }, "Deserializing valid ResourceADto JSON should not throw an exception");
   }
}
