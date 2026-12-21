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
import org.example.sit.rest.frontend.dto.ResourceFDto;

/**
 * The REST resource which will be tested using unit tests in {@code module-frontend/rest-impl} and
 * integration tests in {@code module-integration-test}.
 *
 * <ul>
 *    <li>
 *       Unit tests in module {@code module-backend/rest-impl}:
 *       <ul>
 *          <li>{@code getAvailability()}</li>
 *          <li>{@code createResourceF(ResourceFDto)}</li>
 *          <li>{@code deleteResourceF(long)}</li>
 *          <li>{@code updateResourceF(long, ResourceFDto)}</li>
 *       </ul>
 *    </li>
 *    <li>
 *       Integration tests in module {@code module-integration-tests}:
 *       <ul>
 *          <li>{@code getAvailability()}</li>
 *          <li>{@code deleteAllResourceF()}</li>
 *          <li>{@code getAllResourceF()}</li>
 *          <li>{@code getResourceF(long)}</li>
 *       </ul>
 *    </li>
 * </ul>
 */
@Path("resource-f")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ResourceF implements BaseResource {
   private final ResourceHandler<ResourceFDto> resourceHandler;
   
   /**
    * Initialize this resource. <br>
    * This initialization is needed by Jersey.
    */
   @SuppressWarnings("unused")
   public ResourceF() {
      this.resourceHandler = new ResourceHandler<>();
   }
   
   /**
    * Initialize this resource. <br>
    * This initialization is needed by the test mocks.
    *
    * @param pResourceHandler The {@link ResourceHandler} for this resource.
    */
   @SuppressWarnings("unused")
   public ResourceF(final ResourceHandler<ResourceFDto> pResourceHandler) {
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
   public Response getAllResourceF() {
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
   public Response deleteAllResourceF() {
      this.resourceHandler.removeAllResources();
      return Response.ok().entity(new AbstractMap.SimpleEntry<>("cleared", Boolean.TRUE)).build();
   }
   
   /**
    * Store the data of the given resource.
    *
    * @param pResourceF The data of the resource.
    * @return <ul>
    *    <li>A response with HTTP status code {@code 200} containing the data of the resource itself if it could be
    *    stored successfully.</li>
    *    <li>A response with HTTP status code {@code 400} if the given resource is invalid.</li>
    *    <li>A response with HTTP status code {@code 409} if the given resource is already stored.</li>
    * </ul>
    */
   @POST
   public Response createResourceF(final ResourceFDto pResourceF) {
      if (null == pResourceF) {
         return Response.status(Response.Status.BAD_REQUEST).build();
      }
      if (this.resourceHandler.hasResource(pResourceF.getIdF())) {
         return Response.status(Response.Status.CONFLICT).entity(getEntityForId(pResourceF.getIdF())).build();
      }
      
      this.resourceHandler.addResource(pResourceF.getIdF(), pResourceF);
      return Response.status(Response.Status.CREATED).entity(pResourceF).build();
   }
   
   /**
    * Retrieve the data of the resource with the given ID.
    *
    * @param pIdF The ID of the resource.
    * @return <ul>
    *    <li>A response with HTTP status code {@code 200} containing the data of the requested ressource.</li>
    *    <li>A response with HTTP status code {@code 404} if the resource with the given ID is not available.</li>
    * </ul>
    */
   @GET
   @Path("/{id}")
   public Response getResourceF(@PathParam("id") final long pIdF) {
      if (!this.resourceHandler.hasResource(pIdF)) {
         return Response.status(Response.Status.NOT_FOUND).entity(getEntityForId(pIdF)).build();
      }
      
      return Response.ok().entity(this.resourceHandler.getResource(pIdF)).build();
   }
   
   /**
    * Remove the resource with the given ID.
    *
    * @param pIdF The ID of the resource.
    * @return <ul>
    *    <li>A response with HTTP status code {@code 200} containing the ID of the deleted ressource.</li>
    *    <li>A response with HTTP status code {@code 404} if the resource with the given ID is not available.</li>
    * </ul>
    */
   @DELETE
   @Path("/{id}")
   public Response deleteResourceF(@PathParam("id") final long pIdF) {
      if (!this.resourceHandler.hasResource(pIdF)) {
         return Response.status(Response.Status.NOT_FOUND).entity(getEntityForId(pIdF)).build();
      }
      
      this.resourceHandler.removeResource(pIdF);
      return Response.ok().entity(new AbstractMap.SimpleEntry<>("deleted", pIdF)).build();
   }
   
   /**
    * Update the data of the resource with the given ID.
    *
    * @param pId The ID of the resource.
    * @param pResourceFDtoNew The updated data of the resource.
    * @return <ul>
    *    <li>A response with HTTP status code {@code 202} containing the data of the updated resource if it could be
    *    updated successfully.</li>
    *    <li>A response with HTTP status code {@code 400} if the given resource is invalid.</li>
    *    <li>A response with HTTP status code {@code 409} if the given resource is not available.</li>
    * </ul>
    */
   @PUT
   @Path("/{id}")
   @SuppressWarnings("java:S1541")
   public Response updateResourceF(@PathParam("id") final long pId, final ResourceFDto pResourceFDtoNew) {
      if (null == pResourceFDtoNew) {
         return Response.status(Response.Status.BAD_REQUEST).entity(getEntityForId(pId)).build();
      }
      if (!this.resourceHandler.hasResource(pId)) {
         return Response.status(Response.Status.NOT_FOUND).entity(getEntityForId(pId)).build();
      }
      
      final var resourceFDtoExisting = this.resourceHandler.getResource(pId);
      if (null != pResourceFDtoNew.getParamF1()) {
         resourceFDtoExisting.setParamF1(pResourceFDtoNew.getParamF1());
      }
      if (null != pResourceFDtoNew.getParamF2()) {
         resourceFDtoExisting.setParamF2(pResourceFDtoNew.getParamF2());
      }
      if (null != pResourceFDtoNew.getParamF3()) {
         resourceFDtoExisting.setParamF3(pResourceFDtoNew.getParamF3());
      }
      if (null != pResourceFDtoNew.getParamF4()) {
         resourceFDtoExisting.setParamF4(pResourceFDtoNew.getParamF4());
      }
      if (null != pResourceFDtoNew.getParamF5()) {
         resourceFDtoExisting.setParamF5(pResourceFDtoNew.getParamF5());
      }
      if (null != pResourceFDtoNew.getParamF6()) {
         resourceFDtoExisting.setParamF6(pResourceFDtoNew.getParamF6());
      }
      if (null != pResourceFDtoNew.getParamF7()) {
         resourceFDtoExisting.setParamF7(pResourceFDtoNew.getParamF7());
      }
      if (null != pResourceFDtoNew.getParamF8()) {
         resourceFDtoExisting.setParamF8(pResourceFDtoNew.getParamF8());
      }
      this.resourceHandler.replaceResource(pId, resourceFDtoExisting);
      return Response.status(Response.Status.ACCEPTED).entity(resourceFDtoExisting).build();
   }
}
