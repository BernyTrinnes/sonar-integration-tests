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
import org.example.sit.rest.frontend.dto.ResourceDDto;

/**
 * The REST resource which will be tested using unit tests in {@code module-frontend/rest-impl}.
 */
@Path("resource-d")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ResourceD implements BaseResource {
   private final ResourceHandler<ResourceDDto> resourceHandler;
   
   /**
    * Initialize this resource. <br>
    * This initialization is needed by the test mocks.
    *
    * @param pResourceHandler The {@link ResourceHandler} for this resource.
    */
   @SuppressWarnings("unused")
   public ResourceD(final ResourceHandler<ResourceDDto> pResourceHandler) {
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
   public Response getAllResourceD() {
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
   public Response deleteAllResourceD() {
      this.resourceHandler.removeAllResources();
      return Response.ok().entity(new AbstractMap.SimpleEntry<>("cleared", Boolean.TRUE)).build();
   }
   
   /**
    * Store the data of the given resource.
    *
    * @param pResourceD The data of the resource.
    * @return <ul>
    *    <li>A response with HTTP status code {@code 200} containing the data of the resource itself if it could be
    *    stored successfully.</li>
    *    <li>A response with HTTP status code {@code 400} if the given resource is invalid.</li>
    *    <li>A response with HTTP status code {@code 409} if the given resource is already stored.</li>
    * </ul>
    */
   @POST
   public Response createResourceD(final ResourceDDto pResourceD) {
      if (null == pResourceD) {
         return Response.status(Response.Status.BAD_REQUEST).build();
      }
      if (this.resourceHandler.hasResource(pResourceD.getIdD())) {
         return Response.status(Response.Status.CONFLICT).entity(getEntityForId(pResourceD.getIdD())).build();
      }
      
      this.resourceHandler.addResource(pResourceD.getIdD(), pResourceD);
      return Response.status(Response.Status.CREATED).entity(pResourceD).build();
   }
   
   /**
    * Retrieve the data of the resource with the given ID.
    *
    * @param pIdD The ID of the resource.
    * @return <ul>
    *    <li>A response with HTTP status code {@code 200} containing the data of the requested ressource.</li>
    *    <li>A response with HTTP status code {@code 404} if the resource with the given ID is not available.</li>
    * </ul>
    */
   @GET
   @Path("/{id}")
   public Response getResourceD(@PathParam("id") final long pIdD) {
      if (!this.resourceHandler.hasResource(pIdD)) {
         return Response.status(Response.Status.NOT_FOUND).entity(getEntityForId(pIdD)).build();
      }
      
      return Response.ok().entity(this.resourceHandler.getResource(pIdD)).build();
   }
   
   /**
    * Remove the resource with the given ID.
    *
    * @param pIdD The ID of the resource.
    * @return <ul>
    *    <li>A response with HTTP status code {@code 200} containing the ID of the deleted ressource.</li>
    *    <li>A response with HTTP status code {@code 404} if the resource with the given ID is not available.</li>
    * </ul>
    */
   @DELETE
   @Path("/{id}")
   public Response deleteResourceD(@PathParam("id") final long pIdD) {
      if (!this.resourceHandler.hasResource(pIdD)) {
         return Response.status(Response.Status.NOT_FOUND).entity(getEntityForId(pIdD)).build();
      }
      
      this.resourceHandler.removeResource(pIdD);
      return Response.ok().entity(new AbstractMap.SimpleEntry<>("deleted", pIdD)).build();
   }
   
   /**
    * Update the data of the resource with the given ID.
    *
    * @param pIdD The ID of the resource.
    * @param pResourceDDtoNew The updated data of the resource.
    * @return <ul>
    *    <li>A response with HTTP status code {@code 202} containing the data of the updated resource if it could be
    *    updated successfully.</li>
    *    <li>A response with HTTP status code {@code 400} if the given resource is invalid.</li>
    *    <li>A response with HTTP status code {@code 409} if the given resource is not available.</li>
    * </ul>
    */
   @PUT
   @Path("/{id}")
   public Response updateResourceD(@PathParam("id") final long pIdD, final ResourceDDto pResourceDDtoNew) {
      if (null == pResourceDDtoNew) {
         return Response.status(Response.Status.BAD_REQUEST).entity(getEntityForId(pIdD)).build();
      }
      if (!this.resourceHandler.hasResource(pIdD)) {
         return Response.status(Response.Status.NOT_FOUND).entity(getEntityForId(pIdD)).build();
      }
      
      final var resourceDDtoExisting = this.resourceHandler.getResource(pIdD);
      if (null != pResourceDDtoNew.getParamD1()) {
         resourceDDtoExisting.setParamD1(pResourceDDtoNew.getParamD1());
      }
      if (null != pResourceDDtoNew.getParamD2()) {
         resourceDDtoExisting.setParamD2(pResourceDDtoNew.getParamD2());
      }
      if (null != pResourceDDtoNew.getParamD3()) {
         resourceDDtoExisting.setParamD3(pResourceDDtoNew.getParamD3());
      }
      if (null != pResourceDDtoNew.getParamD4()) {
         resourceDDtoExisting.setParamD4(pResourceDDtoNew.getParamD4());
      }
      this.resourceHandler.replaceResource(pIdD, resourceDDtoExisting);
      return Response.status(Response.Status.ACCEPTED).entity(resourceDDtoExisting).build();
   }
}
