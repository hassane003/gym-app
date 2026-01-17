package org.example.gym_app.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.gym_app.model.Coach;
import org.example.gym_app.service.CoachService;
import org.example.gym_app.util.CdiUtils;

import java.util.List;

@Path("/coaches")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CoachResource {

    private CoachService getCoachService() {
        return CdiUtils.getBean(CoachService.class);
    }

    @GET
    public List<Coach> list() { return getCoachService().listAll(); }

    @GET
    @Path("{id}")
    public Response get(@PathParam("id") Long id) {
        return getCoachService().findById(id).map(c -> Response.ok(c).build()).orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    public Response create(Coach coach) {
        try {
            Coach created = getCoachService().create(coach, coach.getUsername(), coach.getPassword());
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (IllegalArgumentException iae) {
            return Response.status(Response.Status.BAD_REQUEST).entity(iae.getMessage()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error: " + e.getMessage()).build();
        }
    }

    @PUT
    @Path("{id}")
    public Response update(@PathParam("id") Long id, Coach coach) {
        try {
            Coach updated = getCoachService().update(id, coach, coach.getUsername(), coach.getPassword());
            if (updated == null) return Response.status(Response.Status.NOT_FOUND).build();
            return Response.ok(updated).build();
        } catch (IllegalArgumentException iae) {
            return Response.status(Response.Status.BAD_REQUEST).entity(iae.getMessage()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error: " + e.getMessage()).build();
        }
    }

    @DELETE
    @Path("{id}")
    public Response delete(@PathParam("id") Long id) {
        try {
            boolean ok = getCoachService().delete(id);
            if (!ok) return Response.status(Response.Status.NOT_FOUND).build();
            return Response.noContent().build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error: " + e.getMessage()).build();
        }
    }
}
