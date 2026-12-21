package org.example.sit.rest.backend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.AbstractMap;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import jakarta.ws.rs.core.Response;
import org.apache.commons.lang3.RandomUtils;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.example.sit.common.resources.ResourceHandler;
import org.example.sit.rest.backend.dto.DtoHelper;
import org.example.sit.rest.backend.dto.ResourceCDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@code ResourceC}.
 */
@ExtendWith(MockitoExtension.class)
class ResourceCTest {
   @Mock
   private ResourceHandler<ResourceCDto> resourceHandler;
   
   @InjectMocks
   private ResourceC resourceC;
   
   @Test
   @SuppressWarnings("unchecked")
   void getAvailability_ResourceAvailable_ReturnsAvailableStatus() {
      final Response response = this.resourceC.getAvailability();
      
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
   void getAllResourceC_NoResources_ReturnsNotFound() {
      when(this.resourceHandler.hasResources()).thenReturn(Boolean.FALSE);
      
      final Response response = this.resourceC.getAllResourceC();
      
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
   void getAllResourceC_ResourcesExist_ReturnsAllResources() {
      when(this.resourceHandler.hasResources()).thenReturn(Boolean.TRUE);
      final ResourceCDto resourceCDto1 = DtoHelper.createResourceCDto();
      final ResourceCDto resourceCDto2 = DtoHelper.createResourceCDto();
      final ResourceCDto resourceCDto3 = DtoHelper.createResourceCDto();
      when(this.resourceHandler.getAllResources())
            .thenReturn(Arrays.asList(resourceCDto1, resourceCDto2, resourceCDto3));
      
      final Response response = this.resourceC.getAllResourceC();
      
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
            .containsExactly(resourceCDto1, resourceCDto2, resourceCDto3);
   }
   
   @Test
   void getResourceC_ResourceDoesNotExist_ReturnsNotFound() {
      final long id = RandomUtils.secure().randomLong();
      when(this.resourceHandler.hasResource(id)).thenReturn(Boolean.FALSE);
      
      final Response response = this.resourceC.getResourceC(id);
      
      verify(this.resourceHandler).hasResource(id);
      verify(this.resourceHandler, never()).getResource(anyLong());
      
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
   void getResourceC_ResourceExists_ReturnsResource() {
      final ResourceCDto resourceCDto = DtoHelper.createResourceCDto();
      when(this.resourceHandler.hasResource(resourceCDto.getIdC())).thenReturn(Boolean.TRUE);
      when(this.resourceHandler.getResource(resourceCDto.getIdC()))
            .thenReturn(DtoHelper.cloneResourceCDto(resourceCDto));
      
      final Response response = this.resourceC.getResourceC(resourceCDto.getIdC());
      
      verify(this.resourceHandler).hasResource(resourceCDto.getIdC());
      verify(this.resourceHandler).getResource(resourceCDto.getIdC());
      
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
            .isInstanceOf(ResourceCDto.class)
            .isEqualTo(resourceCDto);
   }
   
   @Test
   void deleteResourceC_ResourceDoesNotExist_ReturnsNotFound() {
      final long id = RandomUtils.secure().randomLong();
      when(this.resourceHandler.hasResource(id)).thenReturn(Boolean.FALSE);
      
      final Response response = this.resourceC.deleteResourceC(id);
      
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
   void deleteResourceC_ResourceExists_ReturnsDeletedIdentifier() {
      final long id = RandomUtils.secure().randomLong();
      when(this.resourceHandler.hasResource(id)).thenReturn(Boolean.TRUE);
      
      final Response response = this.resourceC.deleteResourceC(id);
      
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
}
