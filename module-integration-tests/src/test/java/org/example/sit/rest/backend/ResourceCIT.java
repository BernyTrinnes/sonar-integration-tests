package org.example.sit.rest.backend;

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
import java.util.Objects;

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
 * Tests for the backend REST resource {@code ResourceC}.
 */
class ResourceCIT extends RestResourceTestFactory {
   private static final String PATH_REST_BACKEND_AVAILABILITY = PATH_REST_BACKEND_RESOURCE_C + "/availability";
   
   private static RequestSpecification requestSpecification;
   
   @BeforeAll
   static void initRequestSpecification() {
      initRequestSpecifications(PATH_REST_BACKEND_BASE);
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
            .delete(PATH_REST_BACKEND_RESOURCE_C)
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
            .get(PATH_REST_BACKEND_AVAILABILITY)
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
   void createResourceC_MalformedJson_ReturnsBadRequest() {
      final Map<String, Object> responseData = given()
            .spec(requestSpecification)
            .body("invalid-json")
      .when()
            .post(PATH_REST_BACKEND_RESOURCE_C)
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_BAD_REQUEST))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assert400Response(responseData);
      assertNoResourceCAvailable();
   }
   
   private void assertNoResourceCAvailable() {
      final Map<String, Object> responseData = given()
            .spec(requestSpecification)
      .when()
            .get(PATH_REST_BACKEND_RESOURCE_C)
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_NOT_FOUND))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assert404Response(responseData);
   }
   
   @Test
   void createResourceC_EmptyRequest_ReturnsBadRequest() {
      final Map<String, Object> responseData = given()
            .spec(requestSpecification)
            .contentType(ContentType.JSON)
      .when()
            .post(PATH_REST_BACKEND_RESOURCE_C)
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_BAD_REQUEST))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assert400Response(responseData);
      assertNoResourceCAvailable();
   }
   
   @Test
   void createResourceC_ExistingId_ReturnsConflict() {
      final Map<String, Object> data = createAndPostRandomResourceCData();
      
      given()
            .spec(requestSpecification)
            .body(data)
      .when()
            .post(PATH_REST_BACKEND_RESOURCE_C)
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_CONFLICT))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .body("id", withMessage("Conflict response should identify the existing resource",
                  allOf(instanceOf(Long.class), equalTo(data.get("id")))));
      
      assertOneResourceCAvailable(data);
   }
   
   private Map<String, Object> createAndPostRandomResourceCData() {
      final Map<String, Object> data = createRandomResourceCData();
      
      final Map<String, Object> responseData = given()
            .spec(requestSpecification)
            .body(data)
      .when()
            .post(PATH_REST_BACKEND_RESOURCE_C)
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_CREATED))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceCDataIsCorrect(data, responseData);
      assertOneResourceCAvailable(data);
      return data;
   }
   
   private Map<String, Object> createRandomResourceCData() {
      final Map<String, Object> data = new LinkedHashMap<>();
      data.put("id", RandomUtils.secure().randomLong());
      data.put("param1", RandomStringUtils.secure().nextAlphanumeric(15));
      data.put("param2", RandomUtils.secure().randomInt());
      data.put("param3", RandomStringUtils.secure().nextAlphanumeric(16));
      data.put("param4", RandomStringUtils.secure().nextAlphanumeric(17));
      data.put("param5", RandomUtils.secure().randomBoolean());
      data.put("param6", RandomUtils.secure().randomLong());
      data.put("param7", Collections.singletonList(RandomStringUtils.secure().nextAlphanumeric(7)));
      return data;
   }
   
   private void assertResourceCDataIsCorrect(final Map<String, Object> pData, final Map<String, Object> pResponseData) {
      assertResourceCDataIsCorrect(pData, null, pResponseData);
   }
   
   private void assertResourceCDataIsCorrect(final Map<String, Object> pOrigData,
         final Map<String, Object> pUpdatedData, final Map<String, Object> pResponseData) {
      assertThat(pResponseData)
            .as("Resource response should contain only the supported fields")
            .containsOnlyKeys("id", "param1", "param2", "param3", "param4", "param5", "param6", "param7");
      assertThat(pResponseData)
            .as("Resource response should preserve the resource id")
            .extractingByKey("id").isInstanceOf(Long.class).isEqualTo(pOrigData.get("id"));
      
      if (Objects.isNull(pUpdatedData) || pUpdatedData.isEmpty()) {
         assertThat(pResponseData).as("Resource response should preserve param1")
               .extractingByKey("param1").isInstanceOf(String.class)
               .isEqualTo(pOrigData.get("param1"));
         assertThat(pResponseData).as("Resource response should preserve param2")
               .extractingByKey("param2").isInstanceOf(Integer.class)
               .isEqualTo(pOrigData.get("param2"));
         assertThat(pResponseData).as("Resource response should preserve param3")
               .extractingByKey("param3").isInstanceOf(String.class)
               .isEqualTo(pOrigData.get("param3"));
         assertThat(pResponseData).as("Resource response should preserve param4")
               .extractingByKey("param4").isInstanceOf(String.class)
               .isEqualTo(pOrigData.get("param4"));
         assertThat(pResponseData).as("Resource response should preserve param5")
               .extractingByKey("param5").isInstanceOf(Boolean.class)
               .isEqualTo(pOrigData.get("param5"));
         assertThat(pResponseData).as("Resource response should preserve param6")
               .extractingByKey("param6").isInstanceOf(Long.class)
               .isEqualTo(pOrigData.get("param6"));
         assertThat(pResponseData).as("Resource response should preserve the single-item param7 list")
               .extractingByKey("param7").isInstanceOf(List.class)
               .asInstanceOf(InstanceOfAssertFactories.LIST)
               .hasSize(1)
               .isEqualTo(pOrigData.get("param7"));
         return;
      }
      
      if (pUpdatedData.containsKey("param1")) {
         assertThat(pResponseData).as("Updated resource response should contain the new param1")
               .extractingByKey("param1").isInstanceOf(String.class)
               .isEqualTo(pUpdatedData.get("param1")).isNotEqualTo(pOrigData.get("param1"));
      } else {
         assertThat(pUpdatedData).as("Unchanged resource should not include param1 in the update")
               .doesNotContainKey("param1");
      }
      if (pUpdatedData.containsKey("param2")) {
         assertThat(pResponseData).as("Updated resource response should contain the new param2")
               .extractingByKey("param2").isInstanceOf(Integer.class)
               .isEqualTo(pUpdatedData.get("param2")).isNotEqualTo(pOrigData.get("param2"));
      } else {
         assertThat(pUpdatedData).as("Unchanged resource should not include param2 in the update")
               .doesNotContainKey("param2");
      }
      if (pUpdatedData.containsKey("param3")) {
         assertThat(pResponseData).as("Updated resource response should contain the new param3")
               .extractingByKey("param3").isInstanceOf(String.class)
               .isEqualTo(pUpdatedData.get("param3")).isNotEqualTo(pOrigData.get("param3"));
      } else {
         assertThat(pUpdatedData).as("Unchanged resource should not include param3 in the update")
               .doesNotContainKey("param3");
      }
      if (pUpdatedData.containsKey("param4")) {
         assertThat(pResponseData).as("Updated resource response should contain the new param4")
               .extractingByKey("param4").isInstanceOf(String.class)
               .isEqualTo(pUpdatedData.get("param4")).isNotEqualTo(pOrigData.get("param4"));
      } else {
         assertThat(pUpdatedData).as("Unchanged resource should not include param4 in the update")
               .doesNotContainKey("param4");
      }
      if (pUpdatedData.containsKey("param5")) {
         assertThat(pResponseData).as("Updated resource response should contain the new param5")
               .extractingByKey("param5").isInstanceOf(Boolean.class)
               .isEqualTo(pUpdatedData.get("param5")).isNotEqualTo(pOrigData.get("param5"));
      } else {
         assertThat(pUpdatedData).as("Unchanged resource should not include param5 in the update")
               .doesNotContainKey("param5");
      }
      if (pUpdatedData.containsKey("param6")) {
         assertThat(pResponseData).as("Updated resource response should contain the new param6")
               .extractingByKey("param6").isInstanceOf(Long.class)
               .isEqualTo(pUpdatedData.get("param6")).isNotEqualTo(pOrigData.get("param6"));
      } else {
         assertThat(pUpdatedData).as("Unchanged resource should not include param6 in the update")
               .doesNotContainKey("param6");
      }
      if (pUpdatedData.containsKey("param7")) {
         assertThat(pResponseData).as("Updated resource response should contain the new param7 list")
               .extractingByKey("param7").isInstanceOf(List.class)
               .asInstanceOf(InstanceOfAssertFactories.LIST)
               .hasSize(1)
               .isEqualTo(pUpdatedData.get("param7")).isNotEqualTo(pOrigData.get("param7"));
      } else {
         assertThat(pUpdatedData).as("Unchanged resource should not include param7 in the update")
               .doesNotContainKey("param7");
      }
   }
   
   private void assertOneResourceCAvailable(final Map<String, Object> pResourceCData) {
      final List<Map<String, Object>> responseData = given()
            .spec(requestSpecification)
      .when()
            .get(PATH_REST_BACKEND_RESOURCE_C)
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_OK))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertThat(responseData)
            .as("The resource collection should contain exactly one resource")
            .hasSize(1);
      assertResourceCDataIsCorrect(pResourceCData, responseData.getFirst());
   }
   
   @Test
   void createResourceC_ValidResource_ReturnsCreated() {
      final Map<String, Object> data = createRandomResourceCData();
      
      final Map<String, Object> responseData = given()
            .spec(requestSpecification)
            .body(data)
      .when()
            .post(PATH_REST_BACKEND_RESOURCE_C)
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_CREATED))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceCDataIsCorrect(data, responseData);
      assertOneResourceCAvailable(data);
   }
   
   @Test
   void updateResourceC_NonNumericId_ReturnsNotFound() {
      assertNoResourceCAvailable();
      
      given()
            .spec(requestSpecification)
            .pathParam("id", "no-id")
            .body(createRandomResourceCData())
      .when()
            .put(PATH_REST_BACKEND_RESOURCE_C + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_NOT_FOUND))
            .body(responseBodyIsEmpty());
      
      assertNoResourceCAvailable();
   }
   
   @Test
   void updateResourceC_UnknownId_ReturnsNotFound() {
      assertNoResourceCAvailable();
      
      final Long id = RandomUtils.secure().randomLong();
      given()
            .spec(requestSpecification)
            .pathParam("id", id)
            .body(createRandomResourceCData())
      .when()
            .put(PATH_REST_BACKEND_RESOURCE_C + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_NOT_FOUND))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .body("id", withMessage("Not-found response should identify the requested resource",
                  allOf(instanceOf(Long.class), equalTo(id))));
      
      assertNoResourceCAvailable();
   }
   
   @Test
   void updateResourceC_EmptyRequest_ReturnsBadRequest() {
      final Map<String, Object> data = createAndPostRandomResourceCData();
      
      given()
            .spec(requestSpecification)
            .pathParam("id", data.get("id"))
      .when()
            .put(PATH_REST_BACKEND_RESOURCE_C + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_BAD_REQUEST))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .body("id", withMessage("Bad-request response should identify the unchanged resource",
                  allOf(instanceOf(Long.class), equalTo(data.get("id")))));
      
      assertOneResourceCAvailable(data);
   }
   
   @Test
   void updateResourceC_AllFieldsValid_ReturnsAccepted() {
      final Map<String, Object> dataOrig = createAndPostRandomResourceCData();
      
      final Map<String, Object> dataUpdated = new LinkedHashMap<>();
      dataUpdated.put("id", dataOrig.get("id"));
      dataUpdated.put("param1", RandomStringUtils.secure().nextAlphanumeric(20));
      dataUpdated.put("param2", RandomUtils.secure().randomInt());
      dataUpdated.put("param3", RandomStringUtils.secure().nextAlphanumeric(21));
      dataUpdated.put("param4", RandomStringUtils.secure().nextAlphanumeric(22));
      dataUpdated.put("param5", !((Boolean) dataOrig.get("param5")));
      dataUpdated.put("param6", RandomUtils.secure().randomLong());
      dataUpdated.put("param7", Collections.singletonList(RandomStringUtils.secure().nextAlphanumeric(7)));
      
      final Map<String, Object> responseData = given()
            .spec(requestSpecification)
            .pathParam("id", dataUpdated.get("id"))
            .body(dataUpdated)
      .when()
            .put(PATH_REST_BACKEND_RESOURCE_C + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_ACCEPTED))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceCDataIsCorrect(dataOrig, dataUpdated, responseData);
      assertOneResourceCAvailable(dataUpdated);
   }
   
   @Test
   void updateResourceC_Param1Only_ReturnsAccepted() {
      final Map<String, Object> dataOrig = createAndPostRandomResourceCData();
      
      final Map<String, Object> dataUpdated = new LinkedHashMap<>();
      dataUpdated.put("id", dataOrig.get("id"));
      dataUpdated.put("param1", RandomStringUtils.secure().nextAlphanumeric(20));
      
      final Map<String, Object> dataResponse = given()
            .spec(requestSpecification)
            .pathParam("id", dataUpdated.get("id"))
            .body(dataUpdated)
      .when()
            .put(PATH_REST_BACKEND_RESOURCE_C + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_ACCEPTED))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceCDataIsCorrect(dataOrig, dataUpdated, dataResponse);
      
      dataUpdated.put("param2", dataOrig.get("param2"));
      dataUpdated.put("param3", dataOrig.get("param3"));
      dataUpdated.put("param4", dataOrig.get("param4"));
      dataUpdated.put("param5", dataOrig.get("param5"));
      dataUpdated.put("param6", dataOrig.get("param6"));
      dataUpdated.put("param7", dataOrig.get("param7"));
      assertOneResourceCAvailable(dataUpdated);
   }
   
   @Test
   void updateResourceC_Param2Only_ReturnsAccepted() {
      final Map<String, Object> dataOrig = createAndPostRandomResourceCData();
      
      final Map<String, Object> dataUpdated = new LinkedHashMap<>();
      dataUpdated.put("id", dataOrig.get("id"));
      dataUpdated.put("param2", RandomUtils.secure().randomInt());
      
      final Map<String, Object> dataResponse = given()
            .spec(requestSpecification)
            .pathParam("id", dataUpdated.get("id"))
            .body(dataUpdated)
      .when()
            .put(PATH_REST_BACKEND_RESOURCE_C + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_ACCEPTED))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceCDataIsCorrect(dataOrig, dataUpdated, dataResponse);
      
      dataUpdated.put("param1", dataOrig.get("param1"));
      dataUpdated.put("param3", dataOrig.get("param3"));
      dataUpdated.put("param4", dataOrig.get("param4"));
      dataUpdated.put("param5", dataOrig.get("param5"));
      dataUpdated.put("param6", dataOrig.get("param6"));
      dataUpdated.put("param7", dataOrig.get("param7"));
      assertOneResourceCAvailable(dataUpdated);
   }
   
   @Test
   void updateResourceC_Param3Only_ReturnsAccepted() {
      final Map<String, Object> dataOrig = createAndPostRandomResourceCData();
      
      final Map<String, Object> dataUpdated = new LinkedHashMap<>();
      dataUpdated.put("id", dataOrig.get("id"));
      dataUpdated.put("param3", RandomStringUtils.secure().nextAlphanumeric(21));
      
      final Map<String, Object> dataResponse = given()
            .spec(requestSpecification)
            .pathParam("id", dataUpdated.get("id"))
            .body(dataUpdated)
      .when()
            .put(PATH_REST_BACKEND_RESOURCE_C + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_ACCEPTED))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceCDataIsCorrect(dataOrig, dataUpdated, dataResponse);
      
      dataUpdated.put("param1", dataOrig.get("param1"));
      dataUpdated.put("param2", dataOrig.get("param2"));
      dataUpdated.put("param4", dataOrig.get("param4"));
      dataUpdated.put("param5", dataOrig.get("param5"));
      dataUpdated.put("param6", dataOrig.get("param6"));
      dataUpdated.put("param7", dataOrig.get("param7"));
      assertOneResourceCAvailable(dataUpdated);
   }
   
   @Test
   void updateResourceC_Param4Only_ReturnsAccepted() {
      final Map<String, Object> dataOrig = createAndPostRandomResourceCData();
      
      final Map<String, Object> dataUpdated = new LinkedHashMap<>();
      dataUpdated.put("id", dataOrig.get("id"));
      dataUpdated.put("param4", RandomStringUtils.secure().nextAlphanumeric(22));
      
      final Map<String, Object> dataResponse = given()
            .spec(requestSpecification)
            .pathParam("id", dataUpdated.get("id"))
            .body(dataUpdated)
      .when()
            .put(PATH_REST_BACKEND_RESOURCE_C + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_ACCEPTED))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceCDataIsCorrect(dataOrig, dataUpdated, dataResponse);
      
      dataUpdated.put("param1", dataOrig.get("param1"));
      dataUpdated.put("param2", dataOrig.get("param2"));
      dataUpdated.put("param3", dataOrig.get("param3"));
      dataUpdated.put("param5", dataOrig.get("param5"));
      dataUpdated.put("param6", dataOrig.get("param6"));
      dataUpdated.put("param7", dataOrig.get("param7"));
      assertOneResourceCAvailable(dataUpdated);
   }
   
   @Test
   void updateResourceC_Param5Only_ReturnsAccepted() {
      final Map<String, Object> dataOrig = createAndPostRandomResourceCData();
      
      final Map<String, Object> dataUpdated = new LinkedHashMap<>();
      dataUpdated.put("id", dataOrig.get("id"));
      dataUpdated.put("param5", !((Boolean) dataOrig.get("param5")));
      
      final Map<String, Object> dataResponse = given()
            .spec(requestSpecification)
            .pathParam("id", dataUpdated.get("id"))
            .body(dataUpdated)
      .when()
            .put(PATH_REST_BACKEND_RESOURCE_C + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_ACCEPTED))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceCDataIsCorrect(dataOrig, dataUpdated, dataResponse);
      
      dataUpdated.put("param1", dataOrig.get("param1"));
      dataUpdated.put("param2", dataOrig.get("param2"));
      dataUpdated.put("param3", dataOrig.get("param3"));
      dataUpdated.put("param4", dataOrig.get("param4"));
      dataUpdated.put("param6", dataOrig.get("param6"));
      dataUpdated.put("param7", dataOrig.get("param7"));
      assertOneResourceCAvailable(dataUpdated);
   }
   
   @Test
   void updateResourceC_Param6Only_ReturnsAccepted() {
      final Map<String, Object> dataOrig = createAndPostRandomResourceCData();
      
      final Map<String, Object> dataUpdated = new LinkedHashMap<>();
      dataUpdated.put("id", dataOrig.get("id"));
      dataUpdated.put("param6", RandomUtils.secure().randomLong());
      
      final Map<String, Object> dataResponse = given()
            .spec(requestSpecification)
            .pathParam("id", dataUpdated.get("id"))
            .body(dataUpdated)
      .when()
            .put(PATH_REST_BACKEND_RESOURCE_C + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_ACCEPTED))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceCDataIsCorrect(dataOrig, dataUpdated, dataResponse);
      
      dataUpdated.put("param1", dataOrig.get("param1"));
      dataUpdated.put("param2", dataOrig.get("param2"));
      dataUpdated.put("param3", dataOrig.get("param3"));
      dataUpdated.put("param4", dataOrig.get("param4"));
      dataUpdated.put("param5", dataOrig.get("param5"));
      dataUpdated.put("param7", dataOrig.get("param7"));
      assertOneResourceCAvailable(dataUpdated);
   }
   
   @Test
   void updateResourceC_Param7Only_ReturnsAccepted() {
      final Map<String, Object> dataOrig = createAndPostRandomResourceCData();
      
      final Map<String, Object> dataUpdated = new LinkedHashMap<>();
      dataUpdated.put("id", dataOrig.get("id"));
      dataUpdated.put("param7", Collections.singletonList(RandomStringUtils.secure().nextAlphanumeric(7)));
      
      final Map<String, Object> dataResponse = given()
            .spec(requestSpecification)
            .pathParam("id", dataUpdated.get("id"))
            .body(dataUpdated)
            .when()
            .put(PATH_REST_BACKEND_RESOURCE_C + "/{id}")
            .then()
            .statusCode(statusCodeIs(HttpStatus.SC_ACCEPTED))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceCDataIsCorrect(dataOrig, dataUpdated, dataResponse);
      
      dataUpdated.put("param1", dataOrig.get("param1"));
      dataUpdated.put("param2", dataOrig.get("param2"));
      dataUpdated.put("param3", dataOrig.get("param3"));
      dataUpdated.put("param4", dataOrig.get("param4"));
      dataUpdated.put("param5", dataOrig.get("param5"));
      dataUpdated.put("param6", dataOrig.get("param6"));
      assertOneResourceCAvailable(dataUpdated);
   }
}
