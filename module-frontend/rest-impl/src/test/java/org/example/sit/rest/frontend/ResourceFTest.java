package org.example.sit.rest.frontend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.AbstractMap;
import java.util.Map;

import jakarta.ws.rs.core.Response;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.RandomUtils;
import org.example.sit.common.resources.ResourceHandler;
import org.example.sit.rest.frontend.dto.DtoHelper;
import org.example.sit.rest.frontend.dto.ResourceFDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@code ResourceF}.
 */
@ExtendWith(MockitoExtension.class)
class ResourceFTest {
   @Mock
   private ResourceHandler<ResourceFDto> resourceHandler;
   
   @InjectMocks
   private ResourceF resourceF;
   
   @Test
   @SuppressWarnings("unchecked")
   void getAvailability_ResourceAvailable_ReturnsAvailableStatus() {
      final Response response = this.resourceF.getAvailability();
      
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
   void createResourceF_NullResource_ReturnsBadRequest() {
      final Response response = this.resourceF.createResourceF(null);
      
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
   void createResourceF_ExistingResource_ReturnsConflict() {
      final ResourceFDto resourceFDto = DtoHelper.createResourceFDto();
      when(this.resourceHandler.hasResource(resourceFDto.getIdF())).thenReturn(Boolean.TRUE);
      
      final Response response = this.resourceF.createResourceF(resourceFDto);
      
      verify(this.resourceHandler).hasResource(resourceFDto.getIdF());
      verify(this.resourceHandler, never()).addResource(anyLong(), any(ResourceFDto.class));
      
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
            .isEqualTo(new AbstractMap.SimpleEntry<>("id", resourceFDto.getIdF()));
   }
   
   @Test
   void createResourceF_ResourceDoesNotExist_ReturnsCreated() {
      final ResourceFDto resourceFDto = DtoHelper.createResourceFDto();
      when(this.resourceHandler.hasResource(resourceFDto.getIdF())).thenReturn(Boolean.FALSE);
      
      final Response response = this.resourceF.createResourceF(resourceFDto);
      
      verify(this.resourceHandler).hasResource(resourceFDto.getIdF());
      verify(this.resourceHandler).addResource(resourceFDto.getIdF(), resourceFDto);
      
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
            .isInstanceOf(ResourceFDto.class)
            .isEqualTo(resourceFDto);
   }
   
   @Test
   void deleteResourceF_ResourceDoesNotExist_ReturnsNotFound() {
      final long id = RandomUtils.secure().randomLong();
      when(this.resourceHandler.hasResource(id)).thenReturn(Boolean.FALSE);
      
      final Response response = this.resourceF.deleteResourceF(id);
      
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
   void deleteResourceF_ResourceExists_ReturnsDeleted() {
      final long id = RandomUtils.secure().randomLong();
      when(this.resourceHandler.hasResource(id)).thenReturn(Boolean.TRUE);
      
      final Response response = this.resourceF.deleteResourceF(id);
      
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
   void updateResourceF_ResourceDoesNotExist_ReturnsNotFound() {
      final long id = RandomUtils.secure().randomLong();
      when(this.resourceHandler.hasResource(id)).thenReturn(Boolean.FALSE);
      
      final Response response = this.resourceF.updateResourceF(id, ResourceFDto.builder().build());
      
      verify(this.resourceHandler).hasResource(id);
      verify(this.resourceHandler, never()).getResource(id);
      verify(this.resourceHandler, never()).replaceResource(eq(id), any(ResourceFDto.class));
      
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
   void updateResourceF_NullResource_ReturnsBadRequest() {
      final long id = RandomUtils.secure().randomLong();
      
      final Response response = this.resourceF.updateResourceF(id, null);
      
      verify(this.resourceHandler, never()).hasResource(id);
      verify(this.resourceHandler, never()).getResource(id);
      verify(this.resourceHandler, never()).replaceResource(eq(id), any(ResourceFDto.class));
      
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
   void updateResourceF_ValidResource_ReturnsUpdatedResource() {
      final ResourceFDto resourceFDto = DtoHelper.createResourceFDto();
      when(this.resourceHandler.hasResource(resourceFDto.getIdF())).thenReturn(Boolean.TRUE);
      when(this.resourceHandler.getResource(resourceFDto.getIdF()))
            .thenReturn(DtoHelper.cloneResourceFDto(resourceFDto));
      
      final ResourceFDto resourceFDtoToUpdate = DtoHelper.createResourceFDto();
      final Response response = this.resourceF.updateResourceF(resourceFDto.getIdF(), resourceFDtoToUpdate);
      
      verify(this.resourceHandler).hasResource(resourceFDto.getIdF());
      verify(this.resourceHandler).getResource(resourceFDto.getIdF());
      verify(this.resourceHandler).replaceResource(eq(resourceFDto.getIdF()), any(ResourceFDto.class));
      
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
            .isInstanceOf(ResourceFDto.class)
            .hasFieldOrPropertyWithValue("idF", resourceFDto.getIdF())
            .hasFieldOrPropertyWithValue("paramF1", resourceFDtoToUpdate.getParamF1())
            .hasFieldOrPropertyWithValue("paramF2", resourceFDtoToUpdate.getParamF2())
            .hasFieldOrPropertyWithValue("paramF3", resourceFDtoToUpdate.getParamF3())
            .hasFieldOrPropertyWithValue("paramF4", resourceFDtoToUpdate.getParamF4())
            .hasFieldOrPropertyWithValue("paramF5", resourceFDtoToUpdate.getParamF5())
            .hasFieldOrPropertyWithValue("paramF6", resourceFDtoToUpdate.getParamF6())
            .hasFieldOrPropertyWithValue("paramF7", resourceFDtoToUpdate.getParamF7())
            .hasFieldOrPropertyWithValue("paramF8", resourceFDtoToUpdate.getParamF8());
   }
   
   @Test
   void updateResourceF_OnlyParam1Provided_UpdatesOnlyParam1() {
      final ResourceFDto resourceFDto = DtoHelper.createResourceFDto();
      when(this.resourceHandler.hasResource(resourceFDto.getIdF())).thenReturn(Boolean.TRUE);
      when(this.resourceHandler.getResource(resourceFDto.getIdF()))
            .thenReturn(DtoHelper.cloneResourceFDto(resourceFDto));
      
      final ResourceFDto resourceFDtoToUpdate = ResourceFDto.builder()
            .idF(resourceFDto.getIdF())
            .paramF1(RandomStringUtils.secure().nextAlphanumeric(20))
            .build();
      final Response response = this.resourceF.updateResourceF(resourceFDto.getIdF(), resourceFDtoToUpdate);
      
      verify(this.resourceHandler).hasResource(resourceFDto.getIdF());
      verify(this.resourceHandler).getResource(resourceFDto.getIdF());
      verify(this.resourceHandler).replaceResource(eq(resourceFDto.getIdF()), any(ResourceFDto.class));
      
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
            .as("Updating only paramF1 should preserve other fields and apply the new value")
            .isNotNull()
            .isInstanceOf(ResourceFDto.class)
            .hasFieldOrPropertyWithValue("idF", resourceFDto.getIdF())
            .hasFieldOrPropertyWithValue("paramF1", resourceFDtoToUpdate.getParamF1())
            .hasFieldOrPropertyWithValue("paramF2", resourceFDto.getParamF2())
            .hasFieldOrPropertyWithValue("paramF3", resourceFDto.getParamF3())
            .hasFieldOrPropertyWithValue("paramF4", resourceFDto.getParamF4())
            .hasFieldOrPropertyWithValue("paramF5", resourceFDto.getParamF5())
            .hasFieldOrPropertyWithValue("paramF6", resourceFDto.getParamF6())
            .hasFieldOrPropertyWithValue("paramF7", resourceFDto.getParamF7())
            .hasFieldOrPropertyWithValue("paramF8", resourceFDto.getParamF8());
   }
   
   @Test
   void updateResourceF_OnlyParam2Provided_UpdatesOnlyParam2() {
      final ResourceFDto resourceFDto = DtoHelper.createResourceFDto();
      when(this.resourceHandler.hasResource(resourceFDto.getIdF())).thenReturn(Boolean.TRUE);
      when(this.resourceHandler.getResource(resourceFDto.getIdF()))
            .thenReturn(DtoHelper.cloneResourceFDto(resourceFDto));
      
      final ResourceFDto resourceFDtoToUpdate = ResourceFDto.builder()
            .idF(resourceFDto.getIdF())
            .paramF2(RandomUtils.secure().randomInt())
            .build();
      final Response response = this.resourceF.updateResourceF(resourceFDto.getIdF(), resourceFDtoToUpdate);
      
      verify(this.resourceHandler).hasResource(resourceFDto.getIdF());
      verify(this.resourceHandler).getResource(resourceFDto.getIdF());
      verify(this.resourceHandler).replaceResource(eq(resourceFDto.getIdF()), any(ResourceFDto.class));
      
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
            .as("Updating only paramF2 should preserve other fields and apply the new value")
            .isNotNull()
            .isInstanceOf(ResourceFDto.class)
            .hasFieldOrPropertyWithValue("idF", resourceFDto.getIdF())
            .hasFieldOrPropertyWithValue("paramF1", resourceFDto.getParamF1())
            .hasFieldOrPropertyWithValue("paramF2", resourceFDtoToUpdate.getParamF2())
            .hasFieldOrPropertyWithValue("paramF3", resourceFDto.getParamF3())
            .hasFieldOrPropertyWithValue("paramF4", resourceFDto.getParamF4())
            .hasFieldOrPropertyWithValue("paramF5", resourceFDto.getParamF5())
            .hasFieldOrPropertyWithValue("paramF6", resourceFDto.getParamF6())
            .hasFieldOrPropertyWithValue("paramF7", resourceFDto.getParamF7())
            .hasFieldOrPropertyWithValue("paramF8", resourceFDto.getParamF8());
   }
   
   @Test
   void updateResourceF_OnlyParam3Provided_UpdatesOnlyParam3() {
      final ResourceFDto resourceFDto = DtoHelper.createResourceFDto();
      when(this.resourceHandler.hasResource(resourceFDto.getIdF())).thenReturn(Boolean.TRUE);
      when(this.resourceHandler.getResource(resourceFDto.getIdF()))
            .thenReturn(DtoHelper.cloneResourceFDto(resourceFDto));
      
      final ResourceFDto resourceFDtoToUpdate = ResourceFDto.builder()
            .idF(resourceFDto.getIdF())
            .paramF3(RandomStringUtils.secure().nextAlphanumeric(21))
            .build();
      final Response response = this.resourceF.updateResourceF(resourceFDto.getIdF(), resourceFDtoToUpdate);
      
      verify(this.resourceHandler).hasResource(resourceFDto.getIdF());
      verify(this.resourceHandler).getResource(resourceFDto.getIdF());
      verify(this.resourceHandler).replaceResource(eq(resourceFDto.getIdF()), any(ResourceFDto.class));
      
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
            .as("Updating only paramF3 should preserve other fields and apply the new value")
            .isNotNull()
            .isInstanceOf(ResourceFDto.class)
            .hasFieldOrPropertyWithValue("idF", resourceFDto.getIdF())
            .hasFieldOrPropertyWithValue("paramF1", resourceFDto.getParamF1())
            .hasFieldOrPropertyWithValue("paramF2", resourceFDto.getParamF2())
            .hasFieldOrPropertyWithValue("paramF3", resourceFDtoToUpdate.getParamF3())
            .hasFieldOrPropertyWithValue("paramF4", resourceFDto.getParamF4())
            .hasFieldOrPropertyWithValue("paramF5", resourceFDto.getParamF5())
            .hasFieldOrPropertyWithValue("paramF6", resourceFDto.getParamF6())
            .hasFieldOrPropertyWithValue("paramF7", resourceFDto.getParamF7())
            .hasFieldOrPropertyWithValue("paramF8", resourceFDto.getParamF8());
   }
   
   @Test
   void updateResourceF_OnlyParam4Provided_UpdatesOnlyParam4() {
      final ResourceFDto resourceFDto = DtoHelper.createResourceFDto();
      when(this.resourceHandler.hasResource(resourceFDto.getIdF())).thenReturn(Boolean.TRUE);
      when(this.resourceHandler.getResource(resourceFDto.getIdF()))
            .thenReturn(DtoHelper.cloneResourceFDto(resourceFDto));
      
      final ResourceFDto resourceFDtoToUpdate = ResourceFDto.builder()
            .idF(resourceFDto.getIdF())
            .paramF4(RandomStringUtils.secure().nextAlphanumeric(22))
            .build();
      final Response response = this.resourceF.updateResourceF(resourceFDto.getIdF(), resourceFDtoToUpdate);
      
      verify(this.resourceHandler).hasResource(resourceFDto.getIdF());
      verify(this.resourceHandler).getResource(resourceFDto.getIdF());
      verify(this.resourceHandler).replaceResource(eq(resourceFDto.getIdF()), any(ResourceFDto.class));
      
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
            .as("Updating only paramF4 should preserve other fields and apply the new value")
            .isNotNull()
            .isInstanceOf(ResourceFDto.class)
            .hasFieldOrPropertyWithValue("idF", resourceFDto.getIdF())
            .hasFieldOrPropertyWithValue("paramF1", resourceFDto.getParamF1())
            .hasFieldOrPropertyWithValue("paramF2", resourceFDto.getParamF2())
            .hasFieldOrPropertyWithValue("paramF3", resourceFDto.getParamF3())
            .hasFieldOrPropertyWithValue("paramF4", resourceFDtoToUpdate.getParamF4())
            .hasFieldOrPropertyWithValue("paramF5", resourceFDto.getParamF5())
            .hasFieldOrPropertyWithValue("paramF6", resourceFDto.getParamF6())
            .hasFieldOrPropertyWithValue("paramF7", resourceFDto.getParamF7())
            .hasFieldOrPropertyWithValue("paramF8", resourceFDto.getParamF8());
   }
   
   @Test
   void updateResourceF_OnlyParam5Provided_UpdatesOnlyParam5() {
      final ResourceFDto resourceFDto = DtoHelper.createResourceFDto();
      when(this.resourceHandler.hasResource(resourceFDto.getIdF())).thenReturn(Boolean.TRUE);
      when(this.resourceHandler.getResource(resourceFDto.getIdF()))
            .thenReturn(DtoHelper.cloneResourceFDto(resourceFDto));
      
      final ResourceFDto resourceFDtoToUpdate = ResourceFDto.builder()
            .idF(resourceFDto.getIdF())
            .paramF5(!resourceFDto.getParamF5())
            .build();
      final Response response = this.resourceF.updateResourceF(resourceFDto.getIdF(), resourceFDtoToUpdate);
      
      verify(this.resourceHandler).hasResource(resourceFDto.getIdF());
      verify(this.resourceHandler).getResource(resourceFDto.getIdF());
      verify(this.resourceHandler).replaceResource(eq(resourceFDto.getIdF()), any(ResourceFDto.class));
      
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
            .as("Updating only paramF5 should preserve other fields and apply the new value")
            .isNotNull()
            .isInstanceOf(ResourceFDto.class)
            .hasFieldOrPropertyWithValue("idF", resourceFDto.getIdF())
            .hasFieldOrPropertyWithValue("paramF1", resourceFDto.getParamF1())
            .hasFieldOrPropertyWithValue("paramF2", resourceFDto.getParamF2())
            .hasFieldOrPropertyWithValue("paramF3", resourceFDto.getParamF3())
            .hasFieldOrPropertyWithValue("paramF4", resourceFDto.getParamF4())
            .hasFieldOrPropertyWithValue("paramF5", resourceFDtoToUpdate.getParamF5())
            .hasFieldOrPropertyWithValue("paramF6", resourceFDto.getParamF6())
            .hasFieldOrPropertyWithValue("paramF7", resourceFDto.getParamF7())
            .hasFieldOrPropertyWithValue("paramF8", resourceFDto.getParamF8());
   }
   
   @Test
   void updateResourceF_OnlyParam6Provided_UpdatesOnlyParam6() {
      final ResourceFDto resourceFDto = DtoHelper.createResourceFDto();
      when(this.resourceHandler.hasResource(resourceFDto.getIdF())).thenReturn(Boolean.TRUE);
      when(this.resourceHandler.getResource(resourceFDto.getIdF()))
            .thenReturn(DtoHelper.cloneResourceFDto(resourceFDto));
      
      final ResourceFDto resourceFDtoToUpdate = ResourceFDto.builder()
            .idF(resourceFDto.getIdF())
            .paramF6(RandomUtils.secure().randomLong())
            .build();
      final Response response = this.resourceF.updateResourceF(resourceFDto.getIdF(), resourceFDtoToUpdate);
      
      verify(this.resourceHandler).hasResource(resourceFDto.getIdF());
      verify(this.resourceHandler).getResource(resourceFDto.getIdF());
      verify(this.resourceHandler).replaceResource(eq(resourceFDto.getIdF()), any(ResourceFDto.class));
      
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
            .as("Updating only paramF6 should preserve other fields and apply the new value")
            .isNotNull()
            .isInstanceOf(ResourceFDto.class)
            .hasFieldOrPropertyWithValue("idF", resourceFDto.getIdF())
            .hasFieldOrPropertyWithValue("paramF1", resourceFDto.getParamF1())
            .hasFieldOrPropertyWithValue("paramF2", resourceFDto.getParamF2())
            .hasFieldOrPropertyWithValue("paramF3", resourceFDto.getParamF3())
            .hasFieldOrPropertyWithValue("paramF4", resourceFDto.getParamF4())
            .hasFieldOrPropertyWithValue("paramF5", resourceFDto.getParamF5())
            .hasFieldOrPropertyWithValue("paramF6", resourceFDtoToUpdate.getParamF6())
            .hasFieldOrPropertyWithValue("paramF7", resourceFDto.getParamF7())
            .hasFieldOrPropertyWithValue("paramF8", resourceFDto.getParamF8());
   }
   
   @Test
   void updateResourceF_OnlyParam7Provided_UpdatesOnlyParam7() {
      final ResourceFDto resourceFDto = DtoHelper.createResourceFDto();
      when(this.resourceHandler.hasResource(resourceFDto.getIdF())).thenReturn(Boolean.TRUE);
      when(this.resourceHandler.getResource(resourceFDto.getIdF()))
            .thenReturn(DtoHelper.cloneResourceFDto(resourceFDto));
      
      final ResourceFDto resourceFDtoToUpdate = ResourceFDto.builder()
            .idF(resourceFDto.getIdF())
            .paramF7(RandomStringUtils.secure().nextAlphanumeric(23))
            .build();
      final Response response = this.resourceF.updateResourceF(resourceFDto.getIdF(), resourceFDtoToUpdate);
      
      verify(this.resourceHandler).hasResource(resourceFDto.getIdF());
      verify(this.resourceHandler).getResource(resourceFDto.getIdF());
      verify(this.resourceHandler).replaceResource(eq(resourceFDto.getIdF()), any(ResourceFDto.class));
      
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
            .as("Updating only paramF7 should preserve other fields and apply the new value")
            .isNotNull()
            .isInstanceOf(ResourceFDto.class)
            .hasFieldOrPropertyWithValue("idF", resourceFDto.getIdF())
            .hasFieldOrPropertyWithValue("paramF1", resourceFDto.getParamF1())
            .hasFieldOrPropertyWithValue("paramF2", resourceFDto.getParamF2())
            .hasFieldOrPropertyWithValue("paramF3", resourceFDto.getParamF3())
            .hasFieldOrPropertyWithValue("paramF4", resourceFDto.getParamF4())
            .hasFieldOrPropertyWithValue("paramF5", resourceFDto.getParamF5())
            .hasFieldOrPropertyWithValue("paramF6", resourceFDto.getParamF6())
            .hasFieldOrPropertyWithValue("paramF7", resourceFDtoToUpdate.getParamF7())
            .hasFieldOrPropertyWithValue("paramF8", resourceFDto.getParamF8());
   }
   
   @Test
   void updateResourceF_OnlyParam8Provided_UpdatesOnlyParam8() {
      final ResourceFDto resourceFDto = DtoHelper.createResourceFDto();
      when(this.resourceHandler.hasResource(resourceFDto.getIdF())).thenReturn(Boolean.TRUE);
      when(this.resourceHandler.getResource(resourceFDto.getIdF()))
            .thenReturn(DtoHelper.cloneResourceFDto(resourceFDto));
      
      final ResourceFDto resourceFDtoToUpdate = ResourceFDto.builder()
            .idF(resourceFDto.getIdF())
            .paramF8(DtoHelper.createResourceFDtoParam8List())
            .build();
      final Response response = this.resourceF.updateResourceF(resourceFDtoToUpdate.getIdF(), resourceFDtoToUpdate);
      
      verify(this.resourceHandler).hasResource(resourceFDto.getIdF());
      verify(this.resourceHandler).getResource(resourceFDto.getIdF());
      verify(this.resourceHandler).replaceResource(eq(resourceFDto.getIdF()), any(ResourceFDto.class));
      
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
            .as("Updating only paramF8 should preserve other fields and apply the new value")
            .isNotNull()
            .isInstanceOf(ResourceFDto.class)
            .hasFieldOrPropertyWithValue("idF", resourceFDto.getIdF())
            .hasFieldOrPropertyWithValue("paramF1", resourceFDto.getParamF1())
            .hasFieldOrPropertyWithValue("paramF2", resourceFDto.getParamF2())
            .hasFieldOrPropertyWithValue("paramF3", resourceFDto.getParamF3())
            .hasFieldOrPropertyWithValue("paramF4", resourceFDto.getParamF4())
            .hasFieldOrPropertyWithValue("paramF5", resourceFDto.getParamF5())
            .hasFieldOrPropertyWithValue("paramF6", resourceFDto.getParamF6())
            .hasFieldOrPropertyWithValue("paramF7", resourceFDto.getParamF7())
            .hasFieldOrPropertyWithValue("paramF8", resourceFDtoToUpdate.getParamF8());
   }
}
