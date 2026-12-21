package org.example.sit.common.dto;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Base class containing helper methods.
 */
public abstract class AbstractDtoHelper {
   /**
    * Assert that the JSON transformed DTO is equal to the given JSON representation.
    *
    * @param pDto The DTO to transform to JSON.
    * @param pExpectedJson The expected JSON representation.
    */
   public static void assertDtoToJson(final Object pDto, final String pExpectedJson) {
      assertDoesNotThrow(() -> {
         final ObjectMapper mapper = new ObjectMapper();
         final String json = mapper.writeValueAsString(pDto);
         assertEquals(pExpectedJson, json, "JSON representation should not differ");
      }, "JSON serialization should not throw an exception");
   }
}
