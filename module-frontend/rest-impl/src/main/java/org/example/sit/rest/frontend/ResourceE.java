package org.example.sit.rest.frontend;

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
import org.example.sit.rest.frontend.dto.ResourceEDto;

/**
 * The REST resource which will be tested using integration tests in {@code module-integration-tests}.
 */
@Path("resource-e")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ResourceE implements BaseResource {
   private final ResourceHandler<ResourceEDto> resourceHandler;
   
   /**
    * Initialize this resource. <br>
    * This initialization is needed by Jersey.
    */
   public ResourceE() {
      this.resourceHandler = new ResourceHandler<>();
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
   public Response getAllResourceE() {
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
   public Response deleteAllResourceE() {
      this.resourceHandler.removeAllResources();
      return Response.ok().entity(new AbstractMap.SimpleEntry<>("cleared", Boolean.TRUE)).build();
   }
   
   /**
    * Store the data of the given resource.
    *
    * @param pResourceE The data of the resource.
    * @return <ul>
    *    <li>A response with HTTP status code {@code 200} containing the data of the resource itself if it could be
    *    stored successfully.</li>
    *    <li>A response with HTTP status code {@code 400} if the given resource is invalid.</li>
    *    <li>A response with HTTP status code {@code 409} if the given resource is already stored.</li>
    * </ul>
    */
   @POST
   public Response createResourceE(final ResourceEDto pResourceE) {
      if (null == pResourceE) {
         return Response.status(Response.Status.BAD_REQUEST).build();
      }
      if (this.resourceHandler.hasResource(pResourceE.getIdE())) {
         return Response.status(Response.Status.CONFLICT).entity(getEntityForId(pResourceE.getIdE())).build();
      }
      
      this.resourceHandler.addResource(pResourceE.getIdE(), pResourceE);
      return Response.status(Response.Status.CREATED).entity(pResourceE).build();
   }
   
   /**
    * Retrieve the data of the resource with the given ID.
    *
    * @param pIdE The ID of the resource.
    * @return <ul>
    *    <li>A response with HTTP status code {@code 200} containing the data of the requested ressource.</li>
    *    <li>A response with HTTP status code {@code 404} if the resource with the given ID is not available.</li>
    * </ul>
    */
   @GET
   @Path("/{id}")
   public Response getResourceE(@PathParam("id") final long pIdE) {
      if (!this.resourceHandler.hasResource(pIdE)) {
         return Response.status(Response.Status.NOT_FOUND).entity(getEntityForId(pIdE)).build();
      }
      
      return Response.ok().entity(this.resourceHandler.getResource(pIdE)).build();
   }
   
   /**
    * Remove the resource with the given ID.
    *
    * @param pIdE The ID of the resource.
    * @return <ul>
    *    <li>A response with HTTP status code {@code 200} containing the ID of the deleted ressource.</li>
    *    <li>A response with HTTP status code {@code 404} if the resource with the given ID is not available.</li>
    * </ul>
    */
   @DELETE
   @Path("/{id}")
   public Response deleteResourceE(@PathParam("id") final long pIdE) {
      if (!this.resourceHandler.hasResource(pIdE)) {
         return Response.status(Response.Status.NOT_FOUND).entity(getEntityForId(pIdE)).build();
      }
      
      this.resourceHandler.removeResource(pIdE);
      return Response.ok().entity(new AbstractMap.SimpleEntry<>("deleted", pIdE)).build();
   }
   
   /**
    * Update the data of the resource with the given ID.
    *
    * @param pIdE The ID of the resource.
    * @param pResourceEDtoNew The updated data of the resource.
    * @return <ul>
    *    <li>A response with HTTP status code {@code 202} containing the data of the updated resource if it could be
    *    updated successfully.</li>
    *    <li>A response with HTTP status code {@code 400} if the given resource is invalid.</li>
    *    <li>A response with HTTP status code {@code 409} if the given resource is not available.</li>
    * </ul>
    */
   @PUT
   @Path("/{id}")
   public Response updateResourceE(@PathParam("id") final long pIdE, final ResourceEDto pResourceEDtoNew) {
      if (null == pResourceEDtoNew) {
         return Response.status(Response.Status.BAD_REQUEST).entity(getEntityForId(pIdE)).build();
      }
      if (!this.resourceHandler.hasResource(pIdE)) {
         return Response.status(Response.Status.NOT_FOUND).entity(getEntityForId(pIdE)).build();
      }
      
      final var resourceEDtoExisting = this.resourceHandler.getResource(pIdE);
      if (null != pResourceEDtoNew.getParamE1()) {
         resourceEDtoExisting.setParamE1(pResourceEDtoNew.getParamE1());
      }
      if (null != pResourceEDtoNew.getParamE2()) {
         resourceEDtoExisting.setParamE2(pResourceEDtoNew.getParamE2());
      }
      if (null != pResourceEDtoNew.getParamE3()) {
         resourceEDtoExisting.setParamE3(pResourceEDtoNew.getParamE3());
      }
      if (null != pResourceEDtoNew.getParamE4()) {
         resourceEDtoExisting.setParamE4(pResourceEDtoNew.getParamE4());
      }
      if (null != pResourceEDtoNew.getParamE5()) {
         resourceEDtoExisting.setParamE5(pResourceEDtoNew.getParamE5());
      }
      if (null != pResourceEDtoNew.getParamE6()) {
         resourceEDtoExisting.setParamE6(pResourceEDtoNew.getParamE6());
      }
      this.resourceHandler.replaceResource(pIdE, resourceEDtoExisting);
      return Response.status(Response.Status.ACCEPTED).entity(resourceEDtoExisting).build();
   }
}
