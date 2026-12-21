package org.example.sit.rest.backend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.AbstractMap;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import jakarta.ws.rs.core.Response;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.RandomUtils;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.example.sit.common.resources.ResourceHandler;
import org.example.sit.rest.backend.dto.DtoHelper;
import org.example.sit.rest.backend.dto.ResourceADto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@code ResourceA}.
 */
@ExtendWith(MockitoExtension.class)
class ResourceATest {
   @Mock
   private ResourceHandler<ResourceADto> resourceHandler;
   
   @InjectMocks
   private ResourceA resourceA;
   
   @Test
   @SuppressWarnings("unchecked")
   void getAvailability_ResourceAvailable_ReturnsAvailableStatus() {
      final Response response = this.resourceA.getAvailability();
      
      assertThat(response)
            .as("Availability request should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Availability response should have OK status")
            .isNotNull()
            .isEqualTo(Response.Status.OK);
      assertThat(response.hasEntity())
            .as("Availability response should include an entity")
            .isTrue();
      assertThat(response.getEntity())
            .as("Availability response entity should be a map")
            .isNotNull()
            .isInstanceOf(Map.class);
      final Map<Object, Object> entity = (Map<Object, Object>) response.getEntity();
      assertThat(entity)
            .as("Availability entity should contain the availability flag and timestamp")
            .hasSize(2)
            .containsOnlyKeys("available", "timestamp")
            .containsEntry("available", Boolean.TRUE);
   }
   
   @Test
   void getAllResourceA_NoResources_ReturnsNotFound() {
      when(this.resourceHandler.hasResources()).thenReturn(Boolean.FALSE);
      
      final Response response = this.resourceA.getAllResourceA();
      
      verify(this.resourceHandler).hasResources();
      verify(this.resourceHandler, never()).getAllResources();
      
      assertThat(response)
            .as("Listing resources should return a response when none exist")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Listing no resources should return NOT_FOUND status")
            .isNotNull()
            .isEqualTo(Response.Status.NOT_FOUND);
      assertThat(response.hasEntity())
            .as("Not-found list response should not have an entity")
            .isFalse();
      assertThat(response.getEntity())
            .as("Not-found list response entity should be null")
            .isNull();
   }
   
   @Test
   void getAllResourceA_ResourcesExist_ReturnsAllResources() {
      when(this.resourceHandler.hasResources()).thenReturn(Boolean.TRUE);
      final ResourceADto resourceADto1 = DtoHelper.createResourceADto();
      final ResourceADto resourceADto2 = DtoHelper.createResourceADto();
      final ResourceADto resourceADto3 = DtoHelper.createResourceADto();
      when(this.resourceHandler.getAllResources())
            .thenReturn(Arrays.asList(resourceADto1, resourceADto2, resourceADto3));
      
      final Response response = this.resourceA.getAllResourceA();
      
      verify(this.resourceHandler).hasResources();
      verify(this.resourceHandler).getAllResources();
      
      assertThat(response)
            .as("Listing existing resources should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Listing existing resources should return OK status")
            .isNotNull()
            .isEqualTo(Response.Status.OK);
      assertThat(response.hasEntity())
            .as("Successful list response should include an entity")
            .isTrue();
      assertThat(response.getEntity())
            .as("Successful list response should contain the requested resources")
            .isNotNull()
            .isInstanceOf(List.class)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .containsExactly(resourceADto1, resourceADto2, resourceADto3);
   }
   
   @Test
   void deleteAllResourceA_ResourcesCleared_ReturnsOkResponse() {
      final Response response = this.resourceA.deleteAllResourceA();
      
      verify(this.resourceHandler).removeAllResources();
      
      assertThat(response)
            .as("Clearing resources should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Clearing resources should return OK status")
            .isNotNull()
            .isEqualTo(Response.Status.OK);
      assertThat(response.hasEntity())
            .as("Clear response should include its status entity")
            .isTrue();
      assertThat(response.getEntity())
            .as("Clear response should confirm that resources were cleared")
            .isNotNull()
            .isInstanceOf(AbstractMap.SimpleEntry.class)
            .isEqualTo(new AbstractMap.SimpleEntry<>("cleared", Boolean.TRUE));
   }
   
   @Test
   void createResourceA_NullResource_ReturnsBadRequest() {
      final Response response = this.resourceA.createResourceA(null);
      
      assertThat(response)
            .as("Creating a null resource should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Creating a null resource should return BAD_REQUEST status")
            .isNotNull()
            .isEqualTo(Response.Status.BAD_REQUEST);
      assertThat(response.hasEntity())
            .as("Bad-request response should not contain an entity")
            .isFalse();
      assertThat(response.getEntity())
            .as("Bad-request response entity should be null")
            .isNull();
   }
   
   @Test
   void createResourceA_IdentifierAlreadyExists_ReturnsConflict() {
      final ResourceADto resourceADto = DtoHelper.createResourceADto();
      when(this.resourceHandler.hasResource(resourceADto.getIdA())).thenReturn(Boolean.TRUE);
      
      final Response response = this.resourceA.createResourceA(resourceADto);
      
      verify(this.resourceHandler).hasResource(resourceADto.getIdA());
      verify(this.resourceHandler, never()).addResource(anyLong(), any(ResourceADto.class));
      
      assertThat(response)
            .as("Creating a resource with an existing identifier should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Duplicate resource creation should return CONFLICT status")
            .isNotNull()
            .isEqualTo(Response.Status.CONFLICT);
      assertThat(response.hasEntity())
            .as("Conflict response should include the duplicate identifier")
            .isTrue();
      assertThat(response.getEntity())
            .as("Conflict response should identify the existing resource")
            .isNotNull()
            .isInstanceOf(AbstractMap.SimpleEntry.class)
            .isEqualTo(new AbstractMap.SimpleEntry<>("id", resourceADto.getIdA()));
   }
   
   @Test
   void createResourceA_IdentifierIsAvailable_ReturnsCreatedResource() {
      final ResourceADto resourceADto = DtoHelper.createResourceADto();
      when(this.resourceHandler.hasResource(resourceADto.getIdA())).thenReturn(Boolean.FALSE);
      
      final Response response = this.resourceA.createResourceA(resourceADto);
      
      verify(this.resourceHandler).hasResource(resourceADto.getIdA());
      verify(this.resourceHandler).addResource(resourceADto.getIdA(), resourceADto);
      
      assertThat(response)
            .as("Creating a resource with an available identifier should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Successful resource creation should return CREATED status")
            .isNotNull()
            .isEqualTo(Response.Status.CREATED);
      assertThat(response.hasEntity())
            .as("Created resource response should include an entity")
            .isTrue();
      assertThat(response.getEntity())
            .as("Created resource response should contain the new resource")
            .isNotNull()
            .isInstanceOf(ResourceADto.class)
            .isEqualTo(resourceADto);
   }
   
   @Test
   void getResourceA_ResourceDoesNotExist_ReturnsNotFound() {
      final long id = RandomUtils.secure().randomLong();
      when(this.resourceHandler.hasResource(id)).thenReturn(Boolean.FALSE);
      
      final Response response = this.resourceA.getResourceA(id);
      
      verify(this.resourceHandler).hasResource(id);
      verify(this.resourceHandler, never()).getResource(id);
      
      assertThat(response)
            .as("Requesting a missing resource should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Requesting a missing resource should return NOT_FOUND status")
            .isNotNull()
            .isEqualTo(Response.Status.NOT_FOUND);
      assertThat(response.hasEntity())
            .as("Not-found resource response should include the missing identifier")
            .isTrue();
      assertThat(response.getEntity())
            .as("Not-found resource response should identify the missing resource")
            .isNotNull()
            .isInstanceOf(AbstractMap.SimpleEntry.class)
            .isEqualTo(new AbstractMap.SimpleEntry<>("id", id));
   }
   
   @Test
   void getResourceA_ResourceExists_ReturnsResource() {
      final ResourceADto resourceADto = DtoHelper.createResourceADto();
      when(this.resourceHandler.hasResource(resourceADto.getIdA())).thenReturn(Boolean.TRUE);
      when(this.resourceHandler.getResource(resourceADto.getIdA()))
            .thenReturn(DtoHelper.cloneResourceADto(resourceADto));
      
      final Response response = this.resourceA.getResourceA(resourceADto.getIdA());
      
      verify(this.resourceHandler).hasResource(resourceADto.getIdA());
      verify(this.resourceHandler).getResource(resourceADto.getIdA());
      
      assertThat(response)
            .as("Requesting an existing resource should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Existing resource response should return OK status")
            .isNotNull()
            .isEqualTo(Response.Status.OK);
      assertThat(response.hasEntity())
            .as("Existing resource response should include an entity")
            .isTrue();
      assertThat(response.getEntity())
            .as("Existing resource response should contain the requested resource")
            .isNotNull()
            .isInstanceOf(ResourceADto.class)
            .isEqualTo(resourceADto);
   }
   
   @Test
   void deleteResourceA_ResourceDoesNotExist_ReturnsNotFound() {
      final long id = RandomUtils.secure().randomLong();
      when(this.resourceHandler.hasResource(id)).thenReturn(Boolean.FALSE);
      
      final Response response = this.resourceA.deleteResourceA(id);
      
      verify(this.resourceHandler).hasResource(id);
      verify(this.resourceHandler, never()).removeResource(id);
      
      assertThat(response)
            .as("Deleting a missing resource should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Deleting a missing resource should return NOT_FOUND status")
            .isNotNull()
            .isEqualTo(Response.Status.NOT_FOUND);
      assertThat(response.hasEntity())
            .as("Not-found delete response should include the missing identifier")
            .isTrue();
      assertThat(response.getEntity())
            .as("Not-found delete response should identify the missing resource")
            .isNotNull()
            .isInstanceOf(AbstractMap.SimpleEntry.class)
            .isEqualTo(new AbstractMap.SimpleEntry<>("id", id));
   }
   
   @Test
   void deleteResourceA_ResourceExists_ReturnsDeletedIdentifier() {
      final long id = RandomUtils.secure().randomLong();
      when(this.resourceHandler.hasResource(id)).thenReturn(Boolean.TRUE);
      
      final Response response = this.resourceA.deleteResourceA(id);
      
      verify(this.resourceHandler).hasResource(id);
      verify(this.resourceHandler).removeResource(id);
      
      assertThat(response)
            .as("Deleting an existing resource should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Successful delete should return OK status")
            .isNotNull()
            .isEqualTo(Response.Status.OK);
      assertThat(response.hasEntity())
            .as("Successful delete response should include the deleted identifier")
            .isTrue();
      assertThat(response.getEntity())
            .as("Successful delete response should identify the deleted resource")
            .isNotNull()
            .isInstanceOf(AbstractMap.SimpleEntry.class)
            .isEqualTo(new AbstractMap.SimpleEntry<>("deleted", id));
   }
   
   @Test
   void updateResourceA_ResourceDoesNotExist_ReturnsNotFound() {
      final long id = RandomUtils.secure().randomLong();
      when(this.resourceHandler.hasResource(id)).thenReturn(Boolean.FALSE);
      
      final Response response = this.resourceA.updateResourceA(id, ResourceADto.builder().build());
      
      verify(this.resourceHandler).hasResource(id);
      verify(this.resourceHandler, never()).getResource(id);
      verify(this.resourceHandler, never()).replaceResource(eq(id), any(ResourceADto.class));
      
      assertThat(response)
            .as("Updating a missing resource should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Updating a missing resource should return NOT_FOUND status")
            .isNotNull()
            .isEqualTo(Response.Status.NOT_FOUND);
      assertThat(response.hasEntity())
            .as("Not-found update response should include the missing identifier")
            .isTrue();
      assertThat(response.getEntity())
            .as("Not-found update response should identify the missing resource")
            .isNotNull()
            .isInstanceOf(AbstractMap.SimpleEntry.class)
            .isEqualTo(new AbstractMap.SimpleEntry<>("id", id));
   }
   
   @Test
   void updateResourceA_NullResource_ReturnsBadRequest() {
      final long id = RandomUtils.secure().randomLong();
      
      final Response response = this.resourceA.updateResourceA(id, null);
      
      verify(this.resourceHandler, never()).hasResource(id);
      verify(this.resourceHandler, never()).getResource(id);
      verify(this.resourceHandler, never()).replaceResource(eq(id), any(ResourceADto.class));
      
      assertThat(response)
            .as("Updating with a null resource should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Updating with a null resource should return BAD_REQUEST status")
            .isNotNull()
            .isEqualTo(Response.Status.BAD_REQUEST);
      assertThat(response.hasEntity())
            .as("Bad-request update response should include the resource identifier")
            .isTrue();
      assertThat(response.getEntity())
            .as("Bad-request update response should identify the requested resource")
            .isNotNull()
            .isInstanceOf(AbstractMap.SimpleEntry.class)
            .isEqualTo(new AbstractMap.SimpleEntry<>("id", id));
   }
   
   @Test
   void updateResourceA_ValidResource_ReturnsAcceptedResource() {
      final ResourceADto resourceADto = DtoHelper.createResourceADto();
      when(this.resourceHandler.hasResource(resourceADto.getIdA())).thenReturn(Boolean.TRUE);
      when(this.resourceHandler.getResource(resourceADto.getIdA()))
            .thenReturn(DtoHelper.cloneResourceADto(resourceADto));
      
      final ResourceADto resourceADtoToUpdate = DtoHelper.createResourceADto();
      final Response response = this.resourceA.updateResourceA(resourceADto.getIdA(), resourceADtoToUpdate);
      
      verify(this.resourceHandler).hasResource(resourceADto.getIdA());
      verify(this.resourceHandler).getResource(resourceADto.getIdA());
      verify(this.resourceHandler).replaceResource(eq(resourceADto.getIdA()), any(ResourceADto.class));
      
      assertThat(response)
            .as("Updating an existing resource should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Successful resource update should return ACCEPTED status")
            .isNotNull()
            .isEqualTo(Response.Status.ACCEPTED);
      assertThat(response.hasEntity())
            .as("Successful update response should include the updated resource")
            .isTrue();
      assertThat(response.getEntity())
            .as("Update response should contain the supplied resource values")
            .isNotNull()
            .isInstanceOf(ResourceADto.class)
            .hasFieldOrPropertyWithValue("idA", resourceADto.getIdA())
            .hasFieldOrPropertyWithValue("paramA1", resourceADtoToUpdate.getParamA1())
            .hasFieldOrPropertyWithValue("paramA2", resourceADtoToUpdate.getParamA2())
            .hasFieldOrPropertyWithValue("paramA3", resourceADtoToUpdate.getParamA3());
   }
   
   @Test
   void updateResourceA_OnlyParam1Provided_PreservesOtherParameters() {
      final ResourceADto resourceADto = DtoHelper.createResourceADto();
      when(this.resourceHandler.hasResource(resourceADto.getIdA())).thenReturn(Boolean.TRUE);
      when(this.resourceHandler.getResource(resourceADto.getIdA()))
            .thenReturn(DtoHelper.cloneResourceADto(resourceADto));
      
      final ResourceADto resourceADtoToUpdate = ResourceADto.builder()
            .idA(resourceADto.getIdA())
            .paramA1(RandomStringUtils.secure().nextAlphanumeric(12))
            .build();
      final Response response = this.resourceA.updateResourceA(resourceADto.getIdA(), resourceADtoToUpdate);
      
      verify(this.resourceHandler).hasResource(resourceADto.getIdA());
      verify(this.resourceHandler).getResource(resourceADto.getIdA());
      verify(this.resourceHandler).replaceResource(eq(resourceADto.getIdA()), any(ResourceADto.class));
      
      assertThat(response)
            .as("Partial resource update should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Partial resource update should return ACCEPTED status")
            .isNotNull()
            .isEqualTo(Response.Status.ACCEPTED);
      assertThat(response.hasEntity())
            .as("Partial update response should include the merged resource")
            .isTrue();
      assertThat(response.getEntity())
            .as("Updating only parameter 1 should preserve the other resource values")
            .isNotNull()
            .isInstanceOf(ResourceADto.class)
            .hasFieldOrPropertyWithValue("idA", resourceADto.getIdA())
            .hasFieldOrPropertyWithValue("paramA1", resourceADtoToUpdate.getParamA1())
            .hasFieldOrPropertyWithValue("paramA2", resourceADto.getParamA2())
            .hasFieldOrPropertyWithValue("paramA3", resourceADto.getParamA3());
   }
   
   @Test
   void updateResourceA_OnlyParam2Provided_PreservesOtherParameters() {
      final ResourceADto resourceADto = DtoHelper.createResourceADto();
      when(this.resourceHandler.hasResource(resourceADto.getIdA())).thenReturn(Boolean.TRUE);
      when(this.resourceHandler.getResource(resourceADto.getIdA()))
            .thenReturn(DtoHelper.cloneResourceADto(resourceADto));
      
      final ResourceADto resourceADtoToUpdate = ResourceADto.builder()
            .idA(resourceADto.getIdA())
            .paramA2(!resourceADto.getParamA2())
            .build();
      final Response response = this.resourceA.updateResourceA(resourceADto.getIdA(), resourceADtoToUpdate);
      
      verify(this.resourceHandler).hasResource(resourceADto.getIdA());
      verify(this.resourceHandler).getResource(resourceADto.getIdA());
      verify(this.resourceHandler).replaceResource(eq(resourceADto.getIdA()), any(ResourceADto.class));
      
      assertThat(response)
            .as("Partial resource update should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Partial resource update should return ACCEPTED status")
            .isNotNull()
            .isEqualTo(Response.Status.ACCEPTED);
      assertThat(response.hasEntity())
            .as("Partial update response should include the merged resource")
            .isTrue();
      assertThat(response.getEntity())
            .as("Updating only parameter 2 should preserve the other resource values")
            .isNotNull()
            .isInstanceOf(ResourceADto.class)
            .hasFieldOrPropertyWithValue("idA", resourceADto.getIdA())
            .hasFieldOrPropertyWithValue("paramA1", resourceADto.getParamA1())
            .hasFieldOrPropertyWithValue("paramA2", resourceADtoToUpdate.getParamA2())
            .hasFieldOrPropertyWithValue("paramA3", resourceADto.getParamA3());
   }
   
   @Test
   void updateResourceA_OnlyParam3Provided_PreservesOtherParameters() {
      final ResourceADto resourceADto = DtoHelper.createResourceADto();
      when(this.resourceHandler.hasResource(resourceADto.getIdA())).thenReturn(Boolean.TRUE);
      when(this.resourceHandler.getResource(resourceADto.getIdA()))
            .thenReturn(DtoHelper.cloneResourceADto(resourceADto));
      
      final ResourceADto resourceADtoToUpdate = ResourceADto.builder()
            .idA(resourceADto.getIdA())
            .paramA3(DtoHelper.createResourceADtoParam3List())
            .build();
      final Response response = this.resourceA.updateResourceA(resourceADto.getIdA(), resourceADtoToUpdate);
      
      verify(this.resourceHandler).hasResource(resourceADto.getIdA());
      verify(this.resourceHandler).getResource(resourceADto.getIdA());
      verify(this.resourceHandler).replaceResource(eq(resourceADto.getIdA()), any(ResourceADto.class));
      
      assertThat(response)
            .as("Partial resource update should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Partial resource update should return ACCEPTED status")
            .isNotNull()
            .isEqualTo(Response.Status.ACCEPTED);
      assertThat(response.hasEntity())
            .as("Partial update response should include the merged resource")
            .isTrue();
      assertThat(response.getEntity())
            .as("Updating only parameter 3 should preserve the other resource values")
            .isNotNull()
            .isInstanceOf(ResourceADto.class)
            .hasFieldOrPropertyWithValue("idA", resourceADto.getIdA())
            .hasFieldOrPropertyWithValue("paramA1", resourceADto.getParamA1())
            .hasFieldOrPropertyWithValue("paramA2", resourceADto.getParamA2())
            .hasFieldOrPropertyWithValue("paramA3", resourceADtoToUpdate.getParamA3());
   }
}
