package org.example.sit.rest.frontend;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.lessThan;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.restassured.common.mapper.TypeRef;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.RandomUtils;
import org.apache.hc.core5.http.HttpStatus;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.example.sit.rest.RequestSpecificationType;
import org.example.sit.rest.RestResourceTestFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for the frontend REST resource {@code ResourceF}.
 */
class ResourceFIT extends RestResourceTestFactory {
   private static final String PATH_REST_FRONTEND_AVAILABILITY = PATH_REST_FRONTEND_RESOURCE_F + "/availability";
   
   private static RequestSpecification requestSpecification;
   
   @BeforeAll
   static void initRequestSpecification() {
      initRequestSpecifications(PATH_REST_FRONTEND_BASE);
      requestSpecification = requestSpecifications.get(RequestSpecificationType.JSON_SECURED);
   }
   
   /**
    * Reset the data before each test.
    */
   @BeforeEach
   void setUp() {
      given()
            .spec(requestSpecification)
      .when()
            .delete(PATH_REST_FRONTEND_RESOURCE_F)
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_OK))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .body("cleared", withMessage("Clearing resources should report cleared=true",
                  allOf(instanceOf(Boolean.class), equalTo(Boolean.TRUE))));
   }
   
   @Test
   void getAvailability_ServiceAvailable_ReturnsAvailability() {
      final long timestampBeforeRequest = System.currentTimeMillis();
      
      given()
            .spec(requestSpecification)
      .when()
            .get(PATH_REST_FRONTEND_AVAILABILITY)
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_OK))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .body("available", withMessage("Availability response should report available=true",
                  allOf(instanceOf(Boolean.class), equalTo(Boolean.TRUE))))
            .body("timestamp", withMessage("Availability timestamp should be current",
                  allOf(instanceOf(Long.class), greaterThanOrEqualTo(timestampBeforeRequest),
                        lessThan(System.currentTimeMillis()))));
   }
   
   @Test
   void getAllResourceF_NoResources_ReturnsNotFound() {
      assertNoResourceFAvailable();
   }
   
   private void assertNoResourceFAvailable() {
      final Map<String, Object> responseData = given()
            .spec(requestSpecification)
      .when()
            .get(PATH_REST_FRONTEND_RESOURCE_F)
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_NOT_FOUND))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assert404Response(responseData);
   }
   
   @Test
   void getAllResourceF_ResourcesExist_ReturnsResources() {
      createAndPostRandomResourceFData();
   }
   
   private Map<String, Object> createAndPostRandomResourceFData() {
      final Map<String, Object> data = createRandomResourceFData();
      
      final Map<String, Object> responseData = given()
            .spec(requestSpecification)
            .body(data)
      .when()
            .post(PATH_REST_FRONTEND_RESOURCE_F)
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_CREATED))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceFDataIsCorrect(data, responseData);
      assertOneResourceFAvailable(data);
   
      return data;
   }
   
   private Map<String, Object> createRandomResourceFData() {
      final Map<String, Object> data = new LinkedHashMap<>();
      data.put("id", RandomUtils.secure().randomLong());
      data.put("param1", RandomStringUtils.secure().nextAlphanumeric(10));
      data.put("param2", RandomUtils.secure().randomInt());
      data.put("param3", RandomStringUtils.secure().nextAlphanumeric(11));
      data.put("param4", RandomStringUtils.secure().nextAlphanumeric(12));
      data.put("param5", RandomUtils.secure().randomBoolean());
      data.put("param6", RandomUtils.secure().randomLong());
      data.put("param7", RandomStringUtils.secure().nextAlphanumeric(13));
      data.put("param8", Collections.singletonList(RandomStringUtils.secure().nextAlphanumeric(5)));
      return data;
   }
   
   private void assertResourceFDataIsCorrect(final Map<String, Object> pData, final Map<String, Object> pResponseData) {
      assertThat(pResponseData).as("Resource response should preserve param1")
            .extractingByKey("param1").isInstanceOf(String.class).isEqualTo(pData.get("param1"));
      assertThat(pResponseData).as("Resource response should preserve param2")
            .extractingByKey("param2").isInstanceOf(Integer.class).isEqualTo(pData.get("param2"));
      assertThat(pResponseData).as("Resource response should preserve param3")
            .extractingByKey("param3").isInstanceOf(String.class).isEqualTo(pData.get("param3"));
      assertThat(pResponseData).as("Resource response should preserve param4")
            .extractingByKey("param4").isInstanceOf(String.class).isEqualTo(pData.get("param4"));
      assertThat(pResponseData).as("Resource response should preserve param5")
            .extractingByKey("param5").isInstanceOf(Boolean.class).isEqualTo(pData.get("param5"));
      assertThat(pResponseData).as("Resource response should preserve param6")
            .extractingByKey("param6").isInstanceOf(Long.class).isEqualTo(pData.get("param6"));
      assertThat(pResponseData).as("Resource response should preserve param7")
            .extractingByKey("param7").isInstanceOf(String.class).isEqualTo(pData.get("param7"));
      assertThat(pResponseData).as("Resource response should preserve the single-item param8 list")
            .extractingByKey("param8").isInstanceOf(List.class)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .hasSize(1)
            .isEqualTo(pData.get("param8"));
   }
   
   private void assertOneResourceFAvailable(final Map<String, Object> pResourceFData) {
      final List<Map<String, Object>> responseData = given()
            .spec(requestSpecification)
      .when()
            .get(PATH_REST_FRONTEND_RESOURCE_F)
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_OK))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertThat(responseData)
            .as("The resource collection should contain exactly one resource")
            .hasSize(1);
      assertResourceFDataIsCorrect(pResourceFData, responseData.getFirst());
   }
   
   @Test
   void getResourceF_NonNumericId_ReturnsNotFound() {
      assertNoResourceFAvailable();
      
      final Map<String, Object> responseData = given()
            .spec(requestSpecification)
            .pathParam("id", "no-id")
      .when()
            .get(PATH_REST_FRONTEND_RESOURCE_F + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_NOT_FOUND))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assert404Response(responseData);
      assertNoResourceFAvailable();
   }
   
   @Test
   void getResourceF_UnknownId_ReturnsNotFound() {
      assertNoResourceFAvailable();
      
      final Long id = RandomUtils.secure().randomLong();
      given()
            .spec(requestSpecification)
            .pathParam("id", id)
      .when()
            .get(PATH_REST_FRONTEND_RESOURCE_F + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_NOT_FOUND))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .body("id", withMessage("Not-found response should identify the requested resource",
                  allOf(instanceOf(Long.class), equalTo(id))));
      
      assertNoResourceFAvailable();
   }
   
   @Test
   void getResourceF_ExistingId_ReturnsResource() {
      final Map<String, Object> data = createAndPostRandomResourceFData();
      
      final Map<String, Object> responseData = given()
            .spec(requestSpecification)
            .pathParam("id", data.get("id"))
      .when()
            .get(PATH_REST_FRONTEND_RESOURCE_F + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_OK))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceFDataIsCorrect(data, responseData);
      assertOneResourceFAvailable(data);
   }
}
