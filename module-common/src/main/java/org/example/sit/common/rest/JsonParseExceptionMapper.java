package org.example.sit.common.rest;

import java.util.Map;

import com.fasterxml.jackson.core.JsonParseException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Maps malformed JSON requests to a bad-request response.
 */
@Provider
public class JsonParseExceptionMapper implements ExceptionMapper<JsonParseException> {
   @Override
   public Response toResponse(final JsonParseException pException) {
      final var status = Response.Status.BAD_REQUEST;
      final Map<String, String> responseEntity = Map.of(
            "status", String.valueOf(status.getStatusCode()),
            "message", status.getReasonPhrase());

      return Response.status(status).type(MediaType.APPLICATION_JSON_TYPE).entity(responseEntity).build();
   }
}
