package org.example.sit.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.describedAs;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

import java.util.EnumMap;
import java.util.Map;
import java.util.logging.Filter;
import java.util.logging.Handler;
import java.util.logging.Logger;

import io.restassured.RestAssured;
import io.restassured.authentication.BasicAuthScheme;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.HttpClientType;
import io.restassured.filter.log.ErrorLoggingFilter;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.hamcrest.Matcher;

/**
 * Base class for all tests of the REST resources.
 */
public abstract class RestResourceTestFactory {
   static final String REST_ASSURED_HTTP_CLIENT_PROVIDERS =
         "io.restassured.internal.http.client.HttpClientProviders";

   static {
      for (final Handler handler : Logger.getLogger("").getHandlers()) {
         handler.setFilter(filterOutRestAssuredHttpClientMessages(handler.getFilter()));
      }
   }

   protected static Map<RequestSpecificationType, RequestSpecification> requestSpecifications =
         new EnumMap<>(RequestSpecificationType.class);
   protected static final String BASIC_AUTH_USERNAME = "rest";
   protected static final String BASIC_AUTH_PASSWORD = "rest";
   protected static final String BASIC_AUTH_USERNAME_NO_ROLE = "rest-no-role";
   protected static final String BASIC_AUTH_PASSWORD_NO_ROLE = "rest-no-role";
   protected static final String PATH_REST_BACKEND_BASE = "/backend-rest";
   protected static final String PATH_REST_BACKEND_RESOURCE_B = "/resource-b";
   protected static final String PATH_REST_BACKEND_RESOURCE_C = "/resource-c";
   protected static final String PATH_REST_FRONTEND_BASE = "/frontend-rest";
   protected static final String PATH_REST_FRONTEND_RESOURCE_E = "/resource-e";
   protected static final String PATH_REST_FRONTEND_RESOURCE_F = "/resource-f";
   
   private static final int DEFAULT_PORT_HTTP = 8080;
   private static final int DEFAULT_PORT_HTTPS = 8081;
   private static final String PROPERTY_TEST_PORT_HTTP = "test.port.http";
   private static final String PROPERTY_TEST_PORT_HTTPS = "test.port.https";
   private static final String PROPERTY_TEST_SERVER_ADDRESS = "test.address";
   private static final String PROPERTY_TEST_RESPONSE_DEBUG = "test.response.debug";
   private static final String HTTP_BAD_REQUEST_CODE = "400";
   private static final String HTTP_BAD_REQUEST_MESSAGE = "Bad Request";
   private static final String HTTP_UNAUTHORIZED_CODE = "401";
   private static final String HTTP_UNAUTHORIZED_MESSAGE = "Unauthorized";
   private static final String HTTP_FORBIDDEN_CODE = "403";
   private static final String HTTP_FORBIDDEN_MESSAGE = "Forbidden";
   private static final String HTTP_NOT_FOUND_CODE = "404";
   private static final String HTTP_NOT_FOUND_MESSAGE = "Not Found";
   private static final String HTTP_NOT_ACCEPTABLE_CODE = "406";
   private static final String HTTP_NOT_ACCEPTABLE_MESSAGE = "Not Acceptable";

   static Filter filterOutRestAssuredHttpClientMessages(final Filter pExistingFilter) {
      return pLogRecord -> !REST_ASSURED_HTTP_CLIENT_PROVIDERS.equals(pLogRecord.getSourceClassName())
            && (pExistingFilter == null || pExistingFilter.isLoggable(pLogRecord));
   }
   
   protected static void initRequestSpecifications(final String pBasePath) {
      final String testServerAddress = System.getProperty(PROPERTY_TEST_SERVER_ADDRESS, "localhost");
      RestAssured.config = RestAssured.config().httpClient(HttpClientConfig.httpClientConfig().client(HttpClientType.APACHE5));
      RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
      
      for (final RequestSpecificationType requestSpecificationType : RequestSpecificationType.values()) {
         final RequestSpecBuilder reqSpecBuilder = new RequestSpecBuilder();
         reqSpecBuilder.setAccept(requestSpecificationType.getContentType());
         reqSpecBuilder.setContentType(ContentType.JSON);
         if (requestSpecificationType.isSecuredConnection()) {
            reqSpecBuilder.setBaseUri("https://" + testServerAddress);
            reqSpecBuilder.setPort(Integer.parseInt(System.getProperty(PROPERTY_TEST_PORT_HTTPS,
                  String.valueOf(DEFAULT_PORT_HTTPS))));
            reqSpecBuilder.setRelaxedHTTPSValidation();
            final BasicAuthScheme basicAuthScheme = new BasicAuthScheme();
            basicAuthScheme.setUserName(BASIC_AUTH_USERNAME);
            basicAuthScheme.setPassword(BASIC_AUTH_PASSWORD);
            reqSpecBuilder.setAuth(basicAuthScheme);
         } else {
            reqSpecBuilder.setBaseUri("http://" + testServerAddress);
            reqSpecBuilder.setPort(
                  Integer.parseInt(System.getProperty(PROPERTY_TEST_PORT_HTTP, String.valueOf(DEFAULT_PORT_HTTP))));
         }
         reqSpecBuilder.setBasePath(pBasePath);
         // Add filter to log request/response/errors - used for debugging
         if (Boolean.parseBoolean(System.getProperty(PROPERTY_TEST_RESPONSE_DEBUG, Boolean.FALSE.toString()))) {
            reqSpecBuilder.addFilter(new RequestLoggingFilter());
            reqSpecBuilder.addFilter(new ResponseLoggingFilter());
            reqSpecBuilder.addFilter(new ErrorLoggingFilter());
         }
         
         requestSpecifications.put(requestSpecificationType, reqSpecBuilder.build());
      }
   }
   
   protected static <T> Matcher<T> withMessage(final String pMessage, final Matcher<T> pMatcher) {
      return describedAs(pMessage, pMatcher);
   }

   protected static Matcher<Integer> statusCodeIs(final int pStatusCode) {
      return withMessage("Response should have HTTP status code " + pStatusCode, is(pStatusCode));
   }

   protected static Matcher<String> responseBodyIsNotEmpty() {
      return withMessage("Response body should not be empty", not(is(emptyOrNullString())));
   }

   protected static Matcher<String> responseBodyIsEmpty() {
      return withMessage("Response body should be empty", is(emptyOrNullString()));
   }

   protected void assert400Response(final Map<String, Object> pResponseData) {
      assertThat(pResponseData)
            .as("Bad-request response should contain its status and message")
            .isNotNull()
            .containsKeys("status", "message");
      assertThat(pResponseData).as("Bad-request response status should be 400")
            .extractingByKey("status").isInstanceOf(String.class).isEqualTo(HTTP_BAD_REQUEST_CODE);
      assertThat(pResponseData).as("Bad-request response should report the expected message")
            .extractingByKey("message").isInstanceOf(String.class)
            .isEqualTo(HTTP_BAD_REQUEST_MESSAGE);
   }
   
   protected void assert401Response(final Map<String, Object> pResponseData) {
      assertThat(pResponseData)
            .as("Unauthorized response should contain its status and message")
            .isNotNull()
            .containsKeys("status", "message");
      assertThat(pResponseData).as("Unauthorized response status should be 401")
            .extractingByKey("status").isInstanceOf(String.class).isEqualTo(HTTP_UNAUTHORIZED_CODE);
      assertThat(pResponseData).as("Unauthorized response should report the expected message")
            .extractingByKey("message").isInstanceOf(String.class)
            .isEqualTo(HTTP_UNAUTHORIZED_MESSAGE);
   }
   
   protected void assert403Response(final Map<String, Object> pResponseData) {
      assertThat(pResponseData)
            .as("Forbidden response should contain its status and message")
            .isNotNull()
            .containsKeys("status", "message");
      assertThat(pResponseData).as("Forbidden response status should be 403")
            .extractingByKey("status").isInstanceOf(String.class).isEqualTo(HTTP_FORBIDDEN_CODE);
      assertThat(pResponseData).as("Forbidden response should report the expected message")
            .extractingByKey("message").isInstanceOf(String.class)
            .isEqualTo(HTTP_FORBIDDEN_MESSAGE);
   }
   
   protected void assert404Response(final Map<String, Object> pResponseData) {
      assertThat(pResponseData)
            .as("Not-found response should contain its status and message")
            .isNotNull()
            .containsKeys("status", "message");
      assertThat(pResponseData).as("Not-found response status should be 404")
            .extractingByKey("status").isInstanceOf(String.class).isEqualTo(HTTP_NOT_FOUND_CODE);
      assertThat(pResponseData).as("Not-found response should report the expected message")
            .extractingByKey("message").isInstanceOf(String.class)
            .isEqualTo(HTTP_NOT_FOUND_MESSAGE);
   }
   
   protected void assert406Response(final String pResponseData) {
      assertThat(pResponseData)
            .as("Not-acceptable response should have a body")
            .isNotNull();
      assertThat(pResponseData)
            .as("Not-acceptable response should report its status and message")
            .contains(HTTP_NOT_ACCEPTABLE_CODE, HTTP_NOT_ACCEPTABLE_MESSAGE);
   }
}
