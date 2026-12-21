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
import org.example.sit.rest.backend.dto.ResourceBDto;

/**
 * The REST resource which will be tested using integration tests in {@code module-integration-tests}.
 */
@Path("resource-b")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ResourceB implements BaseResource {
   private final ResourceHandler<ResourceBDto> resourceHandler;
   
   /**
    * Initialize this resource. <br>
    * This initialization is needed by Jersey.
    */
   public ResourceB() {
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
   public Response getAllResourceB() {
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
   public Response deleteAllResourceB() {
      this.resourceHandler.removeAllResources();
      return Response.ok().entity(new AbstractMap.SimpleEntry<>("cleared", Boolean.TRUE)).build();
   }
   
   /**
    * Store the data of the given resource.
    *
    * @param pResourceB The data of the resource.
    * @return <ul>
    *    <li>A response with HTTP status code {@code 200} containing the data of the resource itself if it could be
    *    stored successfully.</li>
    *    <li>A response with HTTP status code {@code 400} if the given resource is invalid.</li>
    *    <li>A response with HTTP status code {@code 409} if the given resource is already stored.</li>
    * </ul>
    */
   @POST
   public Response createResourceB(final ResourceBDto pResourceB) {
      if (null == pResourceB) {
         return Response.status(Response.Status.BAD_REQUEST).build();
      }
      if (this.resourceHandler.hasResource(pResourceB.getIdB())) {
         return Response.status(Response.Status.CONFLICT).entity(getEntityForId(pResourceB.getIdB())).build();
      }
      
      this.resourceHandler.addResource(pResourceB.getIdB(), pResourceB);
      return Response.status(Response.Status.CREATED).entity(pResourceB).build();
   }
   
   /**
    * Retrieve the data of the resource with the given ID.
    *
    * @param pIdB The ID of the resource.
    * @return <ul>
    *    <li>A response with HTTP status code {@code 200} containing the data of the requested ressource.</li>
    *    <li>A response with HTTP status code {@code 404} if the resource with the given ID is not available.</li>
    * </ul>
    */
   @GET
   @Path("/{id}")
   public Response getResourceB(@PathParam("id") final long pIdB) {
      if (!this.resourceHandler.hasResource(pIdB)) {
         return Response.status(Response.Status.NOT_FOUND).entity(getEntityForId(pIdB)).build();
      }
      
      return Response.ok().entity(this.resourceHandler.getResource(pIdB)).build();
   }
   
   /**
    * Remove the resource with the given ID.
    *
    * @param pIdB The ID of the resource.
    * @return <ul>
    *    <li>A response with HTTP status code {@code 200} containing the ID of the deleted ressource.</li>
    *    <li>A response with HTTP status code {@code 404} if the resource with the given ID is not available.</li>
    * </ul>
    */
   @DELETE
   @Path("/{id}")
   public Response deleteResourceB(@PathParam("id") final long pIdB) {
      if (!this.resourceHandler.hasResource(pIdB)) {
         return Response.status(Response.Status.NOT_FOUND).entity(getEntityForId(pIdB)).build();
      }
      
      this.resourceHandler.removeResource(pIdB);
      return Response.ok().entity(new AbstractMap.SimpleEntry<>("deleted", pIdB)).build();
   }
   
   /**
    * Update the data of the resource with the given ID.
    *
    * @param pIdB The ID of the resource.
    * @param pResourceBDtoNew The updated data of the resource.
    * @return <ul>
    *    <li>A response with HTTP status code {@code 202} containing the data of the updated resource if it could be
    *    updated successfully.</li>
    *    <li>A response with HTTP status code {@code 400} if the given resource is invalid.</li>
    *    <li>A response with HTTP status code {@code 409} if the given resource is not available.</li>
    * </ul>
    */
   @PUT
   @Path("/{id}")
   public Response updateResourceB(@PathParam("id") final long pIdB, final ResourceBDto pResourceBDtoNew) {
      if (null == pResourceBDtoNew) {
         return Response.status(Response.Status.BAD_REQUEST).entity(getEntityForId(pIdB)).build();
      }
      if (!this.resourceHandler.hasResource(pIdB)) {
         return Response.status(Response.Status.NOT_FOUND).entity(getEntityForId(pIdB)).build();
      }
      
      final var resourceBDtoExisting = this.resourceHandler.getResource(pIdB);
      if (null != pResourceBDtoNew.getParamB1()) {
         resourceBDtoExisting.setParamB1(pResourceBDtoNew.getParamB1());
      }
      if (null != pResourceBDtoNew.getParamB2()) {
         resourceBDtoExisting.setParamB2(pResourceBDtoNew.getParamB2());
      }
      if (null != pResourceBDtoNew.getParamB3()) {
         resourceBDtoExisting.setParamB3(pResourceBDtoNew.getParamB3());
      }
      if (null != pResourceBDtoNew.getParamB4()) {
         resourceBDtoExisting.setParamB4(pResourceBDtoNew.getParamB4());
      }
      if (null != pResourceBDtoNew.getParamB5()) {
         resourceBDtoExisting.setParamB5(pResourceBDtoNew.getParamB5());
      }
      this.resourceHandler.replaceResource(pIdB, resourceBDtoExisting);
      return Response.status(Response.Status.ACCEPTED).entity(resourceBDtoExisting).build();
   }
}
