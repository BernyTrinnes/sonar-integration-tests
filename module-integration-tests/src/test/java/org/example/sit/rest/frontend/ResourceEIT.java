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
 * Tests for the frontend REST resource {@code ResourceE}.
 */
class ResourceEIT extends RestResourceTestFactory {
   private static final String PATH_REST_FRONTEND_AVAILABILITY = PATH_REST_FRONTEND_RESOURCE_E + "/availability";
   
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
            .delete(PATH_REST_FRONTEND_RESOURCE_E)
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
   void getAllResourceE_NoResources_ReturnsNotFound() {
      assertNoResourceEAvailable();
   }
   
   private void assertNoResourceEAvailable() {
      final Map<String, Object> responseData = given()
            .spec(requestSpecification)
      .when()
            .get(PATH_REST_FRONTEND_RESOURCE_E)
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_NOT_FOUND))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assert404Response(responseData);
   }
   
   @Test
   void getAllResourceE_ResourcesExist_ReturnsResources() {
      createAndPostRandomResourceEData();
   }
   
   private Map<String, Object> createAndPostRandomResourceEData() {
      final Map<String, Object> data = createRandomResourceEData();
      
      final Map<String, Object> responseData = given()
            .spec(requestSpecification)
            .body(data)
            .when()
            .post(PATH_REST_FRONTEND_RESOURCE_E)
            .then()
            .statusCode(statusCodeIs(HttpStatus.SC_CREATED))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceEDataIsCorrect(data, responseData);
      assertOneResourceEAvailable(data);
      
      return data;
   }
   
   private Map<String, Object> createRandomResourceEData() {
      final Map<String, Object> data = new LinkedHashMap<>();
      data.put("id", RandomUtils.secure().randomLong());
      data.put("param1", RandomUtils.secure().randomInt());
      data.put("param2", RandomStringUtils.secure().nextAlphanumeric(10));
      data.put("param3", RandomStringUtils.secure().nextAlphanumeric(11));
      data.put("param4", RandomUtils.secure().randomLong());
      data.put("param5", RandomUtils.secure().randomBoolean());
      data.put("param6", Collections.singletonList(RandomUtils.secure().randomInt()));
      return data;
   }
   
   private void assertResourceEDataIsCorrect(final Map<String, Object> pData, final Map<String, Object> pResponseData) {
      assertResourceEDataIsCorrect(pData, null, pResponseData);
   }
   
   private void assertResourceEDataIsCorrect(final Map<String, Object> pOrigData,
         final Map<String, Object> pUpdatedData, final Map<String, Object> pResponseData) {
      assertThat(pResponseData)
            .as("Resource response should contain only the supported fields")
            .containsOnlyKeys("id", "param1", "param2", "param3", "param4", "param5", "param6");
      assertThat(pResponseData)
            .as("Resource response should preserve the resource id")
            .extractingByKey("id").isInstanceOf(Long.class).isEqualTo(pOrigData.get("id"));
      
      if (Objects.isNull(pUpdatedData) || pUpdatedData.isEmpty()) {
         assertThat(pResponseData).as("Resource response should preserve param1")
               .extractingByKey("param1").isInstanceOf(Integer.class)
               .isEqualTo(pOrigData.get("param1"));
         assertThat(pResponseData).as("Resource response should preserve param2")
               .extractingByKey("param2").isInstanceOf(String.class)
               .isEqualTo(pOrigData.get("param2"));
         assertThat(pResponseData).as("Resource response should preserve param3")
               .extractingByKey("param3").isInstanceOf(String.class)
               .isEqualTo(pOrigData.get("param3"));
         assertThat(pResponseData).as("Resource response should preserve param4")
               .extractingByKey("param4").isInstanceOf(Long.class)
               .isEqualTo(pOrigData.get("param4"));
         assertThat(pResponseData).as("Resource response should preserve param5")
               .extractingByKey("param5").isInstanceOf(Boolean.class)
               .isEqualTo(pOrigData.get("param5"));
         assertThat(pResponseData).as("Resource response should preserve the single-item param6 list")
               .extractingByKey("param6").isInstanceOf(List.class)
               .asInstanceOf(InstanceOfAssertFactories.LIST)
               .hasSize(1)
               .isEqualTo(pOrigData.get("param6"));
         return;
      }
      
      if (pUpdatedData.containsKey("param1")) {
         assertThat(pResponseData).as("Updated resource response should contain the new param1")
               .extractingByKey("param1").isInstanceOf(Integer.class)
               .isEqualTo(pUpdatedData.get("param1")).isNotEqualTo(pOrigData.get("param1"));
      } else {
         assertThat(pUpdatedData).as("Unchanged resource should not include param1 in the update")
               .doesNotContainKey("param1");
      }
      if (pUpdatedData.containsKey("param2")) {
         assertThat(pResponseData).as("Updated resource response should contain the new param2")
               .extractingByKey("param2").isInstanceOf(String.class)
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
               .extractingByKey("param4").isInstanceOf(Long.class)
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
         assertThat(pResponseData).as("Updated resource response should contain the new param6 list")
               .extractingByKey("param6").isInstanceOf(List.class)
               .asInstanceOf(InstanceOfAssertFactories.LIST)
               .hasSize(1)
               .isEqualTo(pUpdatedData.get("param6")).isNotEqualTo(pOrigData.get("param6"));
      } else {
         assertThat(pUpdatedData).as("Unchanged resource should not include param6 in the update")
               .doesNotContainKey("param6");
      }
   }
   
   private void assertOneResourceEAvailable(final Map<String, Object> pResourceEData) {
      final List<Map<String, Object>> responseData = given()
            .spec(requestSpecification)
      .when()
            .get(PATH_REST_FRONTEND_RESOURCE_E)
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_OK))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertThat(responseData)
            .as("The resource collection should contain exactly one resource")
            .hasSize(1);
      assertResourceEDataIsCorrect(pResourceEData, responseData.getFirst());
   }
   
   @Test
   void createResourceE_MalformedJson_ReturnsBadRequest() {
      final Map<String, Object> responseData = given()
            .spec(requestSpecification)
            .body("invalid-json")
      .when()
            .post(PATH_REST_FRONTEND_RESOURCE_E)
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_BAD_REQUEST))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assert400Response(responseData);
      assertNoResourceEAvailable();
   }
   
   @Test
   void createResourceE_EmptyRequest_ReturnsBadRequest() {
      final Map<String, Object> responseData = given()
            .spec(requestSpecification)
      .when()
            .post(PATH_REST_FRONTEND_RESOURCE_E)
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_BAD_REQUEST))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assert400Response(responseData);
      assertNoResourceEAvailable();
   }
   
   @Test
   void createResourceE_ExistingId_ReturnsConflict() {
      final Map<String, Object> data = createAndPostRandomResourceEData();
      
      given()
            .spec(requestSpecification)
            .body(data)
      .when()
            .post(PATH_REST_FRONTEND_RESOURCE_E)
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_CONFLICT))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .body("id", withMessage("Conflict response should identify the existing resource",
                  allOf(instanceOf(Long.class), equalTo(data.get("id")))));
      
      assertOneResourceEAvailable(data);
   }
   
   @Test
   void createResourceE_ValidResource_ReturnsCreated() {
      final Map<String, Object> data = createRandomResourceEData();
      
      final Map<String, Object> responseData = given()
            .spec(requestSpecification)
            .body(data)
      .when()
            .post(PATH_REST_FRONTEND_RESOURCE_E)
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_CREATED))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceEDataIsCorrect(data, responseData);
      assertOneResourceEAvailable(data);
   }
   
   @Test
   void getResourceE_NonNumericId_ReturnsNotFound() {
      assertNoResourceEAvailable();
      
      final Map<String, Object> responseData = given()
            .spec(requestSpecification)
            .pathParam("id", "no-id")
      .when()
            .get(PATH_REST_FRONTEND_RESOURCE_E + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_NOT_FOUND))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assert404Response(responseData);
      assertNoResourceEAvailable();
   }
   
   @Test
   void getResourceE_UnknownId_ReturnsNotFound() {
      assertNoResourceEAvailable();
      
      final Long id = RandomUtils.secure().randomLong();
      given()
            .spec(requestSpecification)
            .pathParam("id", id)
      .when()
            .get(PATH_REST_FRONTEND_RESOURCE_E + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_NOT_FOUND))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .body("id", withMessage("Not-found response should identify the requested resource",
                  allOf(instanceOf(Long.class), equalTo(id))));
      
      assertNoResourceEAvailable();
   }
   
   @Test
   void getResourceE_ExistingId_ReturnsResource() {
      final Map<String, Object> data = createAndPostRandomResourceEData();
      
      final Map<String, Object> responseData = given()
            .spec(requestSpecification)
            .pathParam("id", data.get("id"))
      .when()
            .get(PATH_REST_FRONTEND_RESOURCE_E + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_OK))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceEDataIsCorrect(data, responseData);
      assertOneResourceEAvailable(data);
   }
   
   @Test
   void deleteResourceE_NonNumericId_ReturnsNotFound() {
      assertNoResourceEAvailable();
      
      given()
            .spec(requestSpecification)
            .pathParam("id", "no-id")
      .when()
            .delete(PATH_REST_FRONTEND_RESOURCE_E + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_NOT_FOUND))
            .body(responseBodyIsEmpty());
   }
   
   @Test
   void deleteResourceE_UnknownId_ReturnsNotFound() {
      assertNoResourceEAvailable();
   
      final Long id = RandomUtils.secure().randomLong();
      given()
            .spec(requestSpecification)
            .pathParam("id", id)
      .when()
            .delete(PATH_REST_FRONTEND_RESOURCE_E + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_NOT_FOUND))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .body("id", withMessage("Not-found response should identify the requested resource",
                  allOf(instanceOf(Long.class), equalTo(id))));
   }
   
   @Test
   void deleteResourceE_ExistingId_ReturnsOk() {
      final Map<String, Object> data = createAndPostRandomResourceEData();
      
      given()
            .spec(requestSpecification)
            .pathParam("id", data.get("id"))
      .when()
            .delete(PATH_REST_FRONTEND_RESOURCE_E + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_OK))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .body("deleted", withMessage("Delete response should identify the deleted resource",
                  allOf(instanceOf(Long.class), equalTo(data.get("id")))));
      
      assertNoResourceEAvailable();
   }
   
   @Test
   void updateResourceE_NonNumericId_ReturnsNotFound() {
      assertNoResourceEAvailable();
      
      given()
            .spec(requestSpecification)
            .pathParam("id", "no-id")
            .body(createRandomResourceEData())
      .when()
            .put(PATH_REST_FRONTEND_RESOURCE_E + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_NOT_FOUND))
            .body(responseBodyIsEmpty());
      
      assertNoResourceEAvailable();
   }
   
   @Test
   void updateResourceE_UnknownId_ReturnsNotFound() {
      assertNoResourceEAvailable();
      
      final Long id = RandomUtils.secure().randomLong();
      given()
            .spec(requestSpecification)
            .pathParam("id", id)
            .body(createRandomResourceEData())
      .when()
            .put(PATH_REST_FRONTEND_RESOURCE_E + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_NOT_FOUND))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .body("id", withMessage("Not-found response should identify the requested resource",
                  allOf(instanceOf(Long.class), equalTo(id))));
      
      assertNoResourceEAvailable();
   }
   
   @Test
   void updateResourceE_EmptyRequest_ReturnsBadRequest() {
      final Map<String, Object> data = createAndPostRandomResourceEData();
      
      given()
            .spec(requestSpecification)
            .pathParam("id", data.get("id"))
      .when()
            .put(PATH_REST_FRONTEND_RESOURCE_E + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_BAD_REQUEST))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .body("id", withMessage("Bad-request response should identify the unchanged resource",
                  allOf(instanceOf(Long.class), equalTo(data.get("id")))));
      
      assertOneResourceEAvailable(data);
   }
   
   @Test
   void updateResourceE_AllFieldsValid_ReturnsAccepted() {
      final Map<String, Object> dataOrig = createAndPostRandomResourceEData();
      
      final Map<String, Object> dataUpdated = new LinkedHashMap<>();
      dataUpdated.put("id", dataOrig.get("id"));
      dataUpdated.put("param1", RandomUtils.secure().randomInt());
      dataUpdated.put("param2", RandomStringUtils.secure().nextAlphanumeric(12));
      dataUpdated.put("param3", RandomStringUtils.secure().nextAlphanumeric(13));
      dataUpdated.put("param4", RandomUtils.secure().randomLong());
      dataUpdated.put("param5", !((Boolean) dataOrig.get("param5")));
      dataUpdated.put("param6", Collections.singletonList(RandomUtils.secure().randomInt()));
      
      final Map<String, Object> responseData = given()
            .spec(requestSpecification)
            .pathParam("id", dataUpdated.get("id"))
            .body(dataUpdated)
      .when()
            .put(PATH_REST_FRONTEND_RESOURCE_E + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_ACCEPTED))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceEDataIsCorrect(dataOrig, dataUpdated, responseData);
      assertOneResourceEAvailable(dataUpdated);
   }
   
   @Test
   void updateResourceE_Param1Only_ReturnsAccepted() {
      final Map<String, Object> dataOrig = createAndPostRandomResourceEData();
      
      final Map<String, Object> dataUpdated = new LinkedHashMap<>();
      dataUpdated.put("id", dataOrig.get("id"));
      dataUpdated.put("param1", RandomUtils.secure().randomInt());
      
      final Map<String, Object> dataResponse = given()
            .spec(requestSpecification)
            .pathParam("id", dataUpdated.get("id"))
            .body(dataUpdated)
      .when()
            .put(PATH_REST_FRONTEND_RESOURCE_E + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_ACCEPTED))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceEDataIsCorrect(dataOrig, dataUpdated, dataResponse);
      
      dataUpdated.put("param2", dataOrig.get("param2"));
      dataUpdated.put("param3", dataOrig.get("param3"));
      dataUpdated.put("param4", dataOrig.get("param4"));
      dataUpdated.put("param5", dataOrig.get("param5"));
      dataUpdated.put("param6", dataOrig.get("param6"));
      assertOneResourceEAvailable(dataUpdated);
   }
   
   @Test
   void updateResourceE_Param2Only_ReturnsAccepted() {
      final Map<String, Object> dataOrig = createAndPostRandomResourceEData();
      
      final Map<String, Object> dataUpdated = new LinkedHashMap<>();
      dataUpdated.put("id", dataOrig.get("id"));
      dataUpdated.put("param2", RandomStringUtils.secure().nextAlphanumeric(12));
      
      final Map<String, Object> dataResponse = given()
            .spec(requestSpecification)
            .pathParam("id", dataUpdated.get("id"))
            .body(dataUpdated)
      .when()
            .put(PATH_REST_FRONTEND_RESOURCE_E + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_ACCEPTED))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceEDataIsCorrect(dataOrig, dataUpdated, dataResponse);
      
      dataUpdated.put("param1", dataOrig.get("param1"));
      dataUpdated.put("param3", dataOrig.get("param3"));
      dataUpdated.put("param4", dataOrig.get("param4"));
      dataUpdated.put("param5", dataOrig.get("param5"));
      dataUpdated.put("param6", dataOrig.get("param6"));
      assertOneResourceEAvailable(dataUpdated);
   }
   
   @Test
   void updateResourceE_Param3Only_ReturnsAccepted() {
      final Map<String, Object> dataOrig = createAndPostRandomResourceEData();
      
      final Map<String, Object> dataUpdated = new LinkedHashMap<>();
      dataUpdated.put("id", dataOrig.get("id"));
      dataUpdated.put("param3", RandomStringUtils.secure().nextAlphanumeric(13));
      
      final Map<String, Object> dataResponse = given()
            .spec(requestSpecification)
            .pathParam("id", dataUpdated.get("id"))
            .body(dataUpdated)
      .when()
            .put(PATH_REST_FRONTEND_RESOURCE_E + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_ACCEPTED))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceEDataIsCorrect(dataOrig, dataUpdated, dataResponse);
      
      dataUpdated.put("param1", dataOrig.get("param1"));
      dataUpdated.put("param2", dataOrig.get("param2"));
      dataUpdated.put("param4", dataOrig.get("param4"));
      dataUpdated.put("param5", dataOrig.get("param5"));
      dataUpdated.put("param6", dataOrig.get("param6"));
      assertOneResourceEAvailable(dataUpdated);
   }
   
   @Test
   void updateResourceE_Param4Only_ReturnsAccepted() {
      final Map<String, Object> dataOrig = createAndPostRandomResourceEData();
      
      final Map<String, Object> dataUpdated = new LinkedHashMap<>();
      dataUpdated.put("id", dataOrig.get("id"));
      dataUpdated.put("param4", RandomUtils.secure().randomLong());
      
      final Map<String, Object> dataResponse = given()
            .spec(requestSpecification)
            .pathParam("id", dataUpdated.get("id"))
            .body(dataUpdated)
      .when()
            .put(PATH_REST_FRONTEND_RESOURCE_E + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_ACCEPTED))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceEDataIsCorrect(dataOrig, dataUpdated, dataResponse);
      
      dataUpdated.put("param1", dataOrig.get("param1"));
      dataUpdated.put("param2", dataOrig.get("param2"));
      dataUpdated.put("param3", dataOrig.get("param3"));
      dataUpdated.put("param5", dataOrig.get("param5"));
      dataUpdated.put("param6", dataOrig.get("param6"));
      assertOneResourceEAvailable(dataUpdated);
   }
   
   @Test
   void updateResourceE_Param5Only_ReturnsAccepted() {
      final Map<String, Object> dataOrig = createAndPostRandomResourceEData();
      
      final Map<String, Object> dataUpdated = new LinkedHashMap<>();
      dataUpdated.put("id", dataOrig.get("id"));
      dataUpdated.put("param5", !((Boolean) dataOrig.get("param5")));
      
      final Map<String, Object> dataResponse = given()
            .spec(requestSpecification)
            .pathParam("id", dataUpdated.get("id"))
            .body(dataUpdated)
      .when()
            .put(PATH_REST_FRONTEND_RESOURCE_E + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_ACCEPTED))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceEDataIsCorrect(dataOrig, dataUpdated, dataResponse);
      
      dataUpdated.put("param1", dataOrig.get("param1"));
      dataUpdated.put("param2", dataOrig.get("param2"));
      dataUpdated.put("param3", dataOrig.get("param3"));
      dataUpdated.put("param4", dataOrig.get("param4"));
      dataUpdated.put("param6", dataOrig.get("param6"));
      assertOneResourceEAvailable(dataUpdated);
   }
   
   @Test
   void updateResourceE_Param6Only_ReturnsAccepted() {
      final Map<String, Object> dataOrig = createAndPostRandomResourceEData();
      
      final Map<String, Object> dataUpdated = new LinkedHashMap<>();
      dataUpdated.put("id", dataOrig.get("id"));
      dataUpdated.put("param6", Collections.singletonList(RandomUtils.secure().randomInt()));
      
      final Map<String, Object> dataResponse = given()
            .spec(requestSpecification)
            .pathParam("id", dataUpdated.get("id"))
            .body(dataUpdated)
      .when()
            .put(PATH_REST_FRONTEND_RESOURCE_E + "/{id}")
      .then()
            .statusCode(statusCodeIs(HttpStatus.SC_ACCEPTED))
            .contentType(ContentType.JSON)
            .body(responseBodyIsNotEmpty())
            .extract().as(new TypeRef<>() {});
      
      assertResourceEDataIsCorrect(dataOrig, dataUpdated, dataResponse);
      
      dataUpdated.put("param1", dataOrig.get("param1"));
      dataUpdated.put("param2", dataOrig.get("param2"));
      dataUpdated.put("param3", dataOrig.get("param3"));
      dataUpdated.put("param4", dataOrig.get("param4"));
      dataUpdated.put("param5", dataOrig.get("param5"));
      assertOneResourceEAvailable(dataUpdated);
   }
}
