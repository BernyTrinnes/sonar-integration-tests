package org.example.sit.rest.backend.dto;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@code ResourceBDto}.
 */
class ResourceBDtoTest {
   @Test
   void toJson_ResourceBDto_ReturnsSerializedJson() {
      final ResourceBDto resourceDto = DtoHelper.createResourceBDto();
      final String expectedJson = getJsonRepresentation(resourceDto);
      
      assertDoesNotThrow(() -> {
         final ObjectMapper mapper = new ObjectMapper();
         final String actualJson = mapper.writeValueAsString(resourceDto);
         assertEquals(expectedJson, actualJson, "Serialized ResourceBDto should match the expected JSON");
      }, "Serializing ResourceBDto should not throw an exception");
   }
   
   private String getJsonRepresentation(final ResourceBDto pResourceBDto) {
      return String.format("{\"id\":%d,\"param1\":%d,\"param2\":\"%s\",\"param3\":\"%s\",\"param4\":%b," +
                  "\"param5\":[%s]}", pResourceBDto.getIdB(), pResourceBDto.getParamB1(), pResourceBDto.getParamB2(),
            pResourceBDto.getParamB3(), pResourceBDto.getParamB4(), StringUtils.join(pResourceBDto.getParamB5(), ","));
   }
   
   @Test
   void fromJson_ValidResourceBDtoJson_ReturnsResourceBDto() {
      final ResourceBDto resourceDtoExpected = DtoHelper.createResourceBDto();
      final String json = getJsonRepresentation(resourceDtoExpected);
      
      assertDoesNotThrow(() -> {
         final ObjectMapper mapper = new ObjectMapper();
         final ResourceBDto resourceDto = mapper.readValue(json, ResourceBDto.class);
         assertEquals(resourceDtoExpected, resourceDto, "Deserialized JSON should match the original ResourceBDto");
      }, "Deserializing valid ResourceBDto JSON should not throw an exception");
   }
}
