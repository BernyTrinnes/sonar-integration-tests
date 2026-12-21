package org.example.sit.rest.frontend;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.describedAs;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;

import java.util.Map;

import io.restassured.common.mapper.TypeRef;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.HttpStatus;
import org.example.sit.rest.RequestSpecificationType;
import org.example.sit.rest.RestResourceTestFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Tests for the common behavior of the frontend REST resource {@code ResourceF}.
 */
class ResourceFCommonIT extends RestResourceTestFactory {
   @BeforeAll
   static void initRequestSpecification() {
      initRequestSpecifications(PATH_REST_FRONTEND_BASE + PATH_REST_FRONTEND_RESOURCE_F);
   }
   
   @Test
   void redirectFromHttpToHttps_HttpRequest_ReturnsHttpsRedirect() {
      final RequestSpecification requestSpecification =
            requestSpecifications.get(RequestSpecificationType.JSON_UNSECURED);
      
      given()
            .spec(requestSpecification)
      .when()
            .redirects().follow(false)
            .get()
      .then()
            .statusCode(describedAs("HTTP requests should be redirected", equalTo(HttpStatus.SC_MOVED_TEMPORARILY)))
            .assertThat().header(HttpHeaders.LOCATION,
                  describedAs("Redirect location should use HTTPS", startsWith("https")))
            .body(describedAs("Redirect response should have an empty body", is(emptyOrNullString())));
   }
   
   @Test
   void accessWithoutBasicAuth_SecuredHttpsResource_ReturnsUnauthorized() {
      final RequestSpecification requestSpecification =
            requestSpecifications.get(RequestSpecificationType.JSON_SECURED);
      
      final Map<String, Object> responseData = given()
            .spec(requestSpecification)
      .when()
            .auth().none()
            .get()
      .then()
            .statusCode(describedAs("A request without credentials should be unauthorized",
                  equalTo(HttpStatus.SC_UNAUTHORIZED)))
            .contentType(ContentType.JSON)
            .body(describedAs("Unauthorized response should include an error body", not(is(emptyOrNullString()))))
            .extract().as(new TypeRef<>() {});
      
      assert401Response(responseData);
   }
   
   @Test
   void accessWithInvalidBasicAuthCredentials_SecuredHttpsResource_ReturnsUnauthorized() {
      final RequestSpecification requestSpecification =
            requestSpecifications.get(RequestSpecificationType.JSON_SECURED);
      
      final Map<String, Object> responseData = given()
            .spec(requestSpecification)
      .when()
            .auth().basic(BASIC_AUTH_USERNAME, BASIC_AUTH_PASSWORD + BASIC_AUTH_PASSWORD)
            .get()
      .then()
            .statusCode(describedAs("Invalid credentials should be unauthorized",
                  equalTo(HttpStatus.SC_UNAUTHORIZED)))
            .contentType(ContentType.JSON)
            .body(describedAs("Unauthorized response should include an error body", not(is(emptyOrNullString()))))
            .extract().as(new TypeRef<>() {});
      
      assert401Response(responseData);
   }
   
   @Test
   void accessWithoutRequiredRole_SecuredHttpsResource_ReturnsForbidden() {
      final RequestSpecification requestSpecification =
            requestSpecifications.get(RequestSpecificationType.JSON_SECURED);
      
      final Map<String, Object> responseData = given()
            .spec(requestSpecification)
      .when()
            .auth().basic(BASIC_AUTH_USERNAME_NO_ROLE, BASIC_AUTH_PASSWORD_NO_ROLE)
            .get()
      .then()
            .statusCode(describedAs("A user without the required role should be forbidden",
                  equalTo(HttpStatus.SC_FORBIDDEN)))
            .contentType(ContentType.JSON)
            .body(describedAs("Forbidden response should include an error body", not(is(emptyOrNullString()))))
            .extract().as(new TypeRef<>() {});
      
      assert403Response(responseData);
   }
   
   @Test
   void requestWithUnsupportedContentType_ResourceEndpoint_ReturnsNotAcceptable() {
      final RequestSpecification requestSpecification =
            requestSpecifications.get(RequestSpecificationType.UNSUPPORTED_TYPE_SECURED);
      
      final String responseData = given()
            .spec(requestSpecification)
      .when()
            .get()
      .then()
            .statusCode(describedAs("Unsupported content type should be rejected",
                  equalTo(HttpStatus.SC_NOT_ACCEPTABLE)))
            .body(describedAs("Not-acceptable response should include an error body", not(is(emptyOrNullString()))))
            .extract().body().asString();
      
      assert406Response(responseData);
   }
}
