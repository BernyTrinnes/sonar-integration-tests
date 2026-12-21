package org.example.sit.rest.backend;

import java.util.AbstractMap;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.sit.common.resources.ResourceHandler;
import org.example.sit.common.rest.BaseResource;
import org.example.sit.rest.backend.dto.ResourceADto;

/**
 * The REST resource which will be tested using unit tests in {@code module-backend/rest-impl}.
 */
@Path("resource-a")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ResourceA implements BaseResource {
   private final ResourceHandler<ResourceADto> resourceHandler;
   
   /**
    * Initialize this resource. <br>
    * This initialization is needed by the test mocks.
    *
    * @param pResourceHandler The {@link ResourceHandler} for this resource.
    */
   @SuppressWarnings("unused")
   public ResourceA(final ResourceHandler<ResourceADto> pResourceHandler) {
      this.resourceHandler = pResourceHandler;
   }
   
   /**
    * Return the data of all resources.
    *
    * @return <ul>
    *    <li>A response with HTTP status code {@code 200} containing the data of all resources.</li>
    *    <li>A response with HTTP status code {@code 404} if there are no resources available.</li>
    * </ul>
    */
   @GET
   public Response getAllResourceA() {
      if (!this.resourceHandler.hasResources()) {
         return Response.status(Response.Status.NOT_FOUND).build();
      }
      return Response.ok().entity(this.resourceHandler.getAllResources()).build();
   }
   
   /**
    * Remove the data of all resources.
    *
    * @return A response with HTTP status code {@code 200} containing the result of the deletion.
    */
   @DELETE
   public Response deleteAllResourceA() {
      this.resourceHandler.removeAllResources();
      return Response.ok().entity(new AbstractMap.SimpleEntry<>("cleared", Boolean.TRUE)).build();
   }
   
   /**
    * Store the data of the given resource.
    *
    * @param pResourceA The data of the resource.
    * @return <ul>
    *    <li>A response with HTTP status code {@code 200} containing the data of the resource itself if it could be
    *    stored successfully.</li>
    *    <li>A response with HTTP status code {@code 400} if the given resource is invalid.</li>
    *    <li>A response with HTTP status code {@code 409} if the given resource is already stored.</li>
    * </ul>
    */
   @POST
   public Response createResourceA(final ResourceADto pResourceA) {
      if (null == pResourceA) {
         return Response.status(Response.Status.BAD_REQUEST).build();
      }
      if (this.resourceHandler.hasResource(pResourceA.getIdA())) {
         return Response.status(Response.Status.CONFLICT).entity(getEntityForId(pResourceA.getIdA())).build();
      }
      
      this.resourceHandler.addResource(pResourceA.getIdA(), pResourceA);
      return Response.status(Response.Status.CREATED).entity(pResourceA).build();
   }
   
   /**
    * Retrieve the data of the resource with the given ID.
    *
    * @param pIdA The ID of the resource.
    * @return <ul>
    *    <li>A response with HTTP status code {@code 200} containing the data of the requested ressource.</li>
    *    <li>A response with HTTP status code {@code 404} if the resource with the given ID is not available.</li>
    * </ul>
    */
   @GET
   @Path("/{id}")
   public Response getResourceA(@PathParam("id") final long pIdA) {
      if (!this.resourceHandler.hasResource(pIdA)) {
         return Response.status(Response.Status.NOT_FOUND).entity(getEntityForId(pIdA)).build();
      }
      
      return Response.ok().entity(this.resourceHandler.getResource(pIdA)).build();
   }
   
   /**
    * Remove the resource with the given ID.
    *
    * @param pIdA The ID of the resource.
    * @return <ul>
    *    <li>A response with HTTP status code {@code 200} containing the ID of the deleted ressource.</li>
    *    <li>A response with HTTP status code {@code 404} if the resource with the given ID is not available.</li>
    * </ul>
    */
   @DELETE
   @Path("/{id}")
   public Response deleteResourceA(@PathParam("id") final long pIdA) {
      if (!this.resourceHandler.hasResource(pIdA)) {
         return Response.status(Response.Status.NOT_FOUND).entity(getEntityForId(pIdA)).build();
      }
      
      this.resourceHandler.removeResource(pIdA);
      return Response.ok().entity(new AbstractMap.SimpleEntry<>("deleted", pIdA)).build();
   }
   
   /**
    * Update the data of the resource with the given ID.
    *
    * @param pIdA The ID of the resource.
    * @param pResourceADtoNew The updated data of the resource.
    * @return <ul>
    *    <li>A response with HTTP status code {@code 202} containing the data of the updated resource if it could be
    *    updated successfully.</li>
    *    <li>A response with HTTP status code {@code 400} if the given resource is invalid.</li>
    *    <li>A response with HTTP status code {@code 409} if the given resource is not available.</li>
    * </ul>
    */
   @PUT
   @Path("/{id}")
   public Response updateResourceA(@PathParam("id") final long pIdA, final ResourceADto pResourceADtoNew) {
      if (null == pResourceADtoNew) {
         return Response.status(Response.Status.BAD_REQUEST).entity(getEntityForId(pIdA)).build();
      }
      if (!this.resourceHandler.hasResource(pIdA)) {
         return Response.status(Response.Status.NOT_FOUND).entity(getEntityForId(pIdA)).build();
      }
      
      final var resourceADtoExisting = this.resourceHandler.getResource(pIdA);
      if (null != pResourceADtoNew.getParamA1()) {
         resourceADtoExisting.setParamA1(pResourceADtoNew.getParamA1());
      }
      if (null != pResourceADtoNew.getParamA2()) {
         resourceADtoExisting.setParamA2(pResourceADtoNew.getParamA2());
      }
      if (null != pResourceADtoNew.getParamA3()) {
         resourceADtoExisting.setParamA3(pResourceADtoNew.getParamA3());
      }
      this.resourceHandler.replaceResource(pIdA, resourceADtoExisting);
      return Response.status(Response.Status.ACCEPTED).entity(resourceADtoExisting).build();
   }
}
