package org.example.gym_app.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.gym_app.model.Program;
import org.example.gym_app.service.ProgramService;
import org.example.gym_app.util.CdiUtils;

import java.util.List;

@Path("/programs")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProgramResource {

    private ProgramService getProgramService() {
        return CdiUtils.getBean(ProgramService.class);
    }

    @GET
    public List<Program> list() { return getProgramService().listAll(); }

    @GET
    @Path("{id}")
    public Response get(@PathParam("id") Long id) {
        return getProgramService().findById(id).map(p -> Response.ok(p).build()).orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    public Response create(Program p) {
        try {
            Program created = getProgramService().create(p);
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error: " + e.getMessage()).build();
        }
    }

    @PUT
    @Path("{id}")
    public Response update(@PathParam("id") Long id, Program p) {
        try {
            Program updated = getProgramService().update(id, p);
            if (updated == null) return Response.status(Response.Status.NOT_FOUND).build();
            return Response.ok(updated).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error: " + e.getMessage()).build();
        }
    }

    @DELETE
    @Path("{id}")
    public Response delete(@PathParam("id") Long id) {
        try {
            boolean ok = getProgramService().delete(id);
            if (!ok) return Response.status(Response.Status.NOT_FOUND).build();
            return Response.noContent().build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error: " + e.getMessage()).build();
        }
    }
}
