package web;

import dto.CoordinatesData;
import dto.CoordinatesRequest;
import jakarta.ejb.EJB;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.UriInfo;
import service.auth.JwtService;
import service.coordinates.CoordinatesService;

@Path("/coordinates")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CoordinatesController {
    @EJB
    private CoordinatesService coordinatesService;

    @GET
    public Response list(@BeanParam PageParameters page) {
        return ApiResponses.ok(coordinatesService.list(page.toRequest()));
    }

    @POST
    public Response create(CoordinatesRequest request, @Context UriInfo uriInfo, @Context SecurityContext securityContext) {
        CoordinatesData coordinates = coordinatesService.create(request, (JwtService.Identity) securityContext.getUserPrincipal());
        return ApiResponses.created(coordinates,
                uriInfo.getAbsolutePathBuilder().path(coordinates.id.toString()).build());
    }

    @GET
    @Path("/{id}")
    public Response find(@PathParam("id") long id) {
        return ApiResponses.ok(coordinatesService.find(id));
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") long id, CoordinatesRequest request, @Context SecurityContext securityContext) {
        return ApiResponses.ok(coordinatesService.update(id, request, (JwtService.Identity) securityContext.getUserPrincipal()));
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") long id, @Context SecurityContext securityContext) {
        return ApiResponses.ok(coordinatesService.delete(id, (JwtService.Identity) securityContext.getUserPrincipal()));
    }
}
