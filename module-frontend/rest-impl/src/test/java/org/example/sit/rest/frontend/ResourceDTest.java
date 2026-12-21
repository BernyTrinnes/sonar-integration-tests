package org.example.sit.rest.frontend;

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
import org.example.sit.rest.frontend.dto.DtoHelper;
import org.example.sit.rest.frontend.dto.ResourceDDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@code ResourceD}.
 */
@ExtendWith(MockitoExtension.class)
class ResourceDTest {
   @Mock
   private ResourceHandler<ResourceDDto> resourceHandler;
   
   @InjectMocks
   private ResourceD resourceD;
   
   @Test
   @SuppressWarnings("unchecked")
   void getAvailability_ResourceAvailable_ReturnsAvailableStatus() {
      final Response response = this.resourceD.getAvailability();
      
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
   void getAllResourceD_NoResources_ReturnsNotFound() {
      when(this.resourceHandler.hasResources()).thenReturn(Boolean.FALSE);
      
      final Response response = this.resourceD.getAllResourceD();
      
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
   void getAllResourceD_ResourcesExist_ReturnsResources() {
      when(this.resourceHandler.hasResources()).thenReturn(Boolean.TRUE);
      final ResourceDDto resourceDDto1 = DtoHelper.createResourceDDto();
      final ResourceDDto resourceDDto2 = DtoHelper.createResourceDDto();
      final ResourceDDto resourceDDto3 = DtoHelper.createResourceDDto();
      when(this.resourceHandler.getAllResources())
            .thenReturn(Arrays.asList(resourceDDto1, resourceDDto2, resourceDDto3));
      
      final Response response = this.resourceD.getAllResourceD();
      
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
            .containsExactly(resourceDDto1, resourceDDto2, resourceDDto3);
   }
   
   @Test
   void deleteAllResourceD_ResourcesExist_ReturnsOk() {
      final Response response = this.resourceD.deleteAllResourceD();
      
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
   void createResourceD_NullResource_ReturnsBadRequest() {
      final Response response = this.resourceD.createResourceD(null);
      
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
   void createResourceD_ExistingResource_ReturnsConflict() {
      final ResourceDDto resourceDDto = DtoHelper.createResourceDDto();
      when(this.resourceHandler.hasResource(resourceDDto.getIdD())).thenReturn(Boolean.TRUE);
      
      final Response response = this.resourceD.createResourceD(resourceDDto);
      
      verify(this.resourceHandler).hasResource(resourceDDto.getIdD());
      verify(this.resourceHandler, never()).addResource(anyLong(), any(ResourceDDto.class));
      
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
            .isEqualTo(new AbstractMap.SimpleEntry<>("id", resourceDDto.getIdD()));
   }
   
   @Test
   void createResourceD_ResourceDoesNotExist_ReturnsCreated() {
      final ResourceDDto resourceDDto = DtoHelper.createResourceDDto();
      when(this.resourceHandler.hasResource(resourceDDto.getIdD())).thenReturn(Boolean.FALSE);
      
      final Response response = this.resourceD.createResourceD(resourceDDto);
      
      verify(this.resourceHandler).hasResource(resourceDDto.getIdD());
      verify(this.resourceHandler).addResource(resourceDDto.getIdD(), resourceDDto);
      
      assertThat(response)
            .as("Creating a resource with an available identifier should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Successful resource creation should return CREATED status")
            .isNotNull()
            .isEqualTo(Response.Status.CREATED);
      assertThat(response.hasEntity())
            .as("Successful resource creation should include the created resource")
            .isTrue();
      assertThat(response.getEntity())
            .as("Successful resource creation should return the created resource")
            .isNotNull()
            .isInstanceOf(ResourceDDto.class)
            .isEqualTo(resourceDDto);
   }
   
   @Test
   void getResourceD_ResourceDoesNotExist_ReturnsNotFound() {
      final long id = RandomUtils.secure().randomLong();
      when(this.resourceHandler.hasResource(id)).thenReturn(Boolean.FALSE);
      
      final Response response = this.resourceD.getResourceD(id);
      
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
   void getResourceD_ResourceExists_ReturnsResource() {
      final ResourceDDto resourceDDto = DtoHelper.createResourceDDto();
      when(this.resourceHandler.hasResource(resourceDDto.getIdD())).thenReturn(Boolean.TRUE);
      when(this.resourceHandler.getResource(resourceDDto.getIdD()))
            .thenReturn(DtoHelper.cloneResourceDDto(resourceDDto));
      
      final Response response = this.resourceD.getResourceD(resourceDDto.getIdD());
      
      verify(this.resourceHandler).hasResource(resourceDDto.getIdD());
      verify(this.resourceHandler).getResource(resourceDDto.getIdD());
      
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
            .isInstanceOf(ResourceDDto.class)
            .isEqualTo(resourceDDto);
   }
   
   @Test
   void deleteResourceD_ResourceDoesNotExist_ReturnsNotFound() {
      final long id = RandomUtils.secure().randomLong();
      when(this.resourceHandler.hasResource(id)).thenReturn(Boolean.FALSE);
      
      final Response response = this.resourceD.deleteResourceD(id);
      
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
   void deleteResourceD_ResourceExists_ReturnsDeleted() {
      final long id = RandomUtils.secure().randomLong();
      when(this.resourceHandler.hasResource(id)).thenReturn(Boolean.TRUE);
      
      final Response response = this.resourceD.deleteResourceD(id);
      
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
   void updateResourceD_ResourceDoesNotExist_ReturnsNotFound() {
      final long id = RandomUtils.secure().randomLong();
      when(this.resourceHandler.hasResource(id)).thenReturn(Boolean.FALSE);
      
      final Response response = this.resourceD.updateResourceD(id, ResourceDDto.builder().build());
      
      verify(this.resourceHandler).hasResource(id);
      verify(this.resourceHandler, never()).getResource(id);
      verify(this.resourceHandler, never()).replaceResource(eq(id), any(ResourceDDto.class));
      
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
   void updateResourceD_NullResource_ReturnsBadRequest() {
      final long id = RandomUtils.secure().randomLong();
      
      final Response response = this.resourceD.updateResourceD(id, null);
      
      verify(this.resourceHandler, never()).hasResource(id);
      verify(this.resourceHandler, never()).getResource(id);
      verify(this.resourceHandler, never()).replaceResource(eq(id), any(ResourceDDto.class));
      
      assertThat(response)
            .as("Updating a resource with a null body should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Updating a resource with a null body should return BAD_REQUEST status")
            .isNotNull()
            .isEqualTo(Response.Status.BAD_REQUEST);
      assertThat(response.hasEntity())
            .as("Bad-request update response should include the resource identifier")
            .isTrue();
      assertThat(response.getEntity())
            .as("Bad-request update response should identify the resource")
            .isNotNull()
            .isInstanceOf(AbstractMap.SimpleEntry.class)
            .isEqualTo(new AbstractMap.SimpleEntry<>("id", id));
   }
   
   @Test
   void updateResourceD_ValidResource_ReturnsUpdatedResource() {
      final ResourceDDto resourceDDto = DtoHelper.createResourceDDto();
      when(this.resourceHandler.hasResource(resourceDDto.getIdD())).thenReturn(Boolean.TRUE);
      when(this.resourceHandler.getResource(resourceDDto.getIdD()))
            .thenReturn(DtoHelper.cloneResourceDDto(resourceDDto));
      
      final ResourceDDto resourceDDtoToUpdate = DtoHelper.createResourceDDto();
      final Response response = this.resourceD.updateResourceD(resourceDDto.getIdD(), resourceDDtoToUpdate);
      
      verify(this.resourceHandler).hasResource(resourceDDto.getIdD());
      verify(this.resourceHandler).getResource(resourceDDto.getIdD());
      verify(this.resourceHandler).replaceResource(eq(resourceDDto.getIdD()), any(ResourceDDto.class));
      
      assertThat(response)
            .as("Updating an existing resource should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Successful resource update should return ACCEPTED status")
            .isNotNull()
            .isEqualTo(Response.Status.ACCEPTED);
      assertThat(response.hasEntity())
            .as("Successful resource update should include the updated resource")
            .isTrue();
      assertThat(response.getEntity())
            .as("Updated resource should contain the requested field values")
            .isNotNull()
            .isInstanceOf(ResourceDDto.class)
            .hasFieldOrPropertyWithValue("idD", resourceDDto.getIdD())
            .hasFieldOrPropertyWithValue("paramD1", resourceDDtoToUpdate.getParamD1())
            .hasFieldOrPropertyWithValue("paramD2", resourceDDtoToUpdate.getParamD2())
            .hasFieldOrPropertyWithValue("paramD3", resourceDDtoToUpdate.getParamD3())
            .hasFieldOrPropertyWithValue("paramD4", resourceDDtoToUpdate.getParamD4());
   }
   
   @Test
   void updateResourceD_OnlyParam1Provided_UpdatesOnlyParam1() {
      final ResourceDDto resourceDDto = DtoHelper.createResourceDDto();
      when(this.resourceHandler.hasResource(resourceDDto.getIdD())).thenReturn(Boolean.TRUE);
      when(this.resourceHandler.getResource(resourceDDto.getIdD()))
            .thenReturn(DtoHelper.cloneResourceDDto(resourceDDto));
      
      final ResourceDDto resourceDDtoToUpdate = ResourceDDto.builder()
            .idD(resourceDDto.getIdD())
            .paramD1(RandomStringUtils.secure().nextAlphanumeric(12))
            .build();
      final Response response = this.resourceD.updateResourceD(resourceDDto.getIdD(), resourceDDtoToUpdate);
      
      verify(this.resourceHandler).hasResource(resourceDDto.getIdD());
      verify(this.resourceHandler).getResource(resourceDDto.getIdD());
      verify(this.resourceHandler).replaceResource(eq(resourceDDto.getIdD()), any(ResourceDDto.class));
      
      assertThat(response)
            .as("Updating an existing resource should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Successful resource update should return ACCEPTED status")
            .isNotNull()
            .isEqualTo(Response.Status.ACCEPTED);
      assertThat(response.hasEntity())
            .as("Successful resource update should include the updated resource")
            .isTrue();
      assertThat(response.getEntity())
            .as("Updating only paramD1 should preserve other fields and apply the new value")
            .isNotNull()
            .isInstanceOf(ResourceDDto.class)
            .hasFieldOrPropertyWithValue("idD", resourceDDto.getIdD())
            .hasFieldOrPropertyWithValue("paramD1", resourceDDtoToUpdate.getParamD1())
            .hasFieldOrPropertyWithValue("paramD2", resourceDDto.getParamD2())
            .hasFieldOrPropertyWithValue("paramD3", resourceDDto.getParamD3())
            .hasFieldOrPropertyWithValue("paramD4", resourceDDto.getParamD4());
   }
   
   @Test
   void updateResourceD_OnlyParam2Provided_UpdatesOnlyParam2() {
      final ResourceDDto resourceDDto = DtoHelper.createResourceDDto();
      when(this.resourceHandler.hasResource(resourceDDto.getIdD())).thenReturn(Boolean.TRUE);
      when(this.resourceHandler.getResource(resourceDDto.getIdD()))
            .thenReturn(DtoHelper.cloneResourceDDto(resourceDDto));
      
      final ResourceDDto resourceDDtoToUpdate = ResourceDDto.builder()
            .idD(resourceDDto.getIdD())
            .paramD2(RandomUtils.secure().randomInt())
            .build();
      final Response response = this.resourceD.updateResourceD(resourceDDto.getIdD(), resourceDDtoToUpdate);
      
      verify(this.resourceHandler).hasResource(resourceDDto.getIdD());
      verify(this.resourceHandler).getResource(resourceDDto.getIdD());
      verify(this.resourceHandler).replaceResource(eq(resourceDDto.getIdD()), any(ResourceDDto.class));
      
      assertThat(response)
            .as("Updating an existing resource should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Successful resource update should return ACCEPTED status")
            .isNotNull()
            .isEqualTo(Response.Status.ACCEPTED);
      assertThat(response.hasEntity())
            .as("Successful resource update should include the updated resource")
            .isTrue();
      assertThat(response.getEntity())
            .as("Updating only paramD2 should preserve other fields and apply the new value")
            .isNotNull()
            .isInstanceOf(ResourceDDto.class)
            .hasFieldOrPropertyWithValue("idD", resourceDDto.getIdD())
            .hasFieldOrPropertyWithValue("paramD1", resourceDDto.getParamD1())
            .hasFieldOrPropertyWithValue("paramD2", resourceDDtoToUpdate.getParamD2())
            .hasFieldOrPropertyWithValue("paramD3", resourceDDto.getParamD3())
            .hasFieldOrPropertyWithValue("paramD4", resourceDDto.getParamD4());
   }
   
   @Test
   void updateResourceD_OnlyParam3Provided_UpdatesOnlyParam3() {
      final ResourceDDto resourceDDto = DtoHelper.createResourceDDto();
      when(this.resourceHandler.hasResource(resourceDDto.getIdD())).thenReturn(Boolean.TRUE);
      when(this.resourceHandler.getResource(resourceDDto.getIdD()))
            .thenReturn(DtoHelper.cloneResourceDDto(resourceDDto));
      
      final ResourceDDto resourceDDtoToUpdate = ResourceDDto.builder()
            .idD(resourceDDto.getIdD())
            .paramD3(!resourceDDto.getParamD3())
            .build();
      final Response response = this.resourceD.updateResourceD(resourceDDto.getIdD(), resourceDDtoToUpdate);
      
      verify(this.resourceHandler).hasResource(resourceDDto.getIdD());
      verify(this.resourceHandler).getResource(resourceDDto.getIdD());
      verify(this.resourceHandler).replaceResource(eq(resourceDDto.getIdD()), any(ResourceDDto.class));
      
      assertThat(response)
            .as("Updating an existing resource should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Successful resource update should return ACCEPTED status")
            .isNotNull()
            .isEqualTo(Response.Status.ACCEPTED);
      assertThat(response.hasEntity())
            .as("Successful resource update should include the updated resource")
            .isTrue();
      assertThat(response.getEntity())
            .as("Updating only paramD3 should preserve other fields and apply the new value")
            .isNotNull()
            .isInstanceOf(ResourceDDto.class)
            .hasFieldOrPropertyWithValue("idD", resourceDDto.getIdD())
            .hasFieldOrPropertyWithValue("paramD1", resourceDDto.getParamD1())
            .hasFieldOrPropertyWithValue("paramD2", resourceDDto.getParamD2())
            .hasFieldOrPropertyWithValue("paramD3", resourceDDtoToUpdate.getParamD3())
            .hasFieldOrPropertyWithValue("paramD4", resourceDDto.getParamD4());
   }
   
   @Test
   void updateResourceD_OnlyParam4Provided_UpdatesOnlyParam4() {
      final ResourceDDto resourceDDto = DtoHelper.createResourceDDto();
      when(this.resourceHandler.hasResource(resourceDDto.getIdD())).thenReturn(Boolean.TRUE);
      when(this.resourceHandler.getResource(resourceDDto.getIdD()))
            .thenReturn(DtoHelper.cloneResourceDDto(resourceDDto));
      
      final ResourceDDto resourceDDtoToUpdate = ResourceDDto.builder()
            .idD(resourceDDto.getIdD())
            .paramD4(DtoHelper.createResourceDDtoParam4List())
            .build();
      final Response response = this.resourceD.updateResourceD(resourceDDto.getIdD(), resourceDDtoToUpdate);
      
      verify(this.resourceHandler).hasResource(resourceDDto.getIdD());
      verify(this.resourceHandler).getResource(resourceDDto.getIdD());
      verify(this.resourceHandler).replaceResource(eq(resourceDDto.getIdD()), any(ResourceDDto.class));
      
      assertThat(response)
            .as("Updating an existing resource should return a response")
            .isNotNull();
      assertThat(response.getStatusInfo())
            .as("Successful resource update should return ACCEPTED status")
            .isNotNull()
            .isEqualTo(Response.Status.ACCEPTED);
      assertThat(response.hasEntity())
            .as("Successful resource update should include the updated resource")
            .isTrue();
      assertThat(response.getEntity())
            .as("Updating only paramD4 should preserve other fields and apply the new value")
            .isNotNull()
            .isInstanceOf(ResourceDDto.class)
            .hasFieldOrPropertyWithValue("idD", resourceDDto.getIdD())
            .hasFieldOrPropertyWithValue("paramD1", resourceDDto.getParamD1())
            .hasFieldOrPropertyWithValue("paramD2", resourceDDto.getParamD2())
            .hasFieldOrPropertyWithValue("paramD3", resourceDDto.getParamD3())
            .hasFieldOrPropertyWithValue("paramD4", resourceDDtoToUpdate.getParamD4());
   }
}
