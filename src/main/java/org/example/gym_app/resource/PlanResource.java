package org.example.gym_app.resource;

import org.example.gym_app.model.Plan;
import org.example.gym_app.service.PlanService;
import org.example.gym_app.util.CdiUtils;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/plans")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PlanResource {

    private PlanService getPlanService() {
        return CdiUtils.getBean(PlanService.class);
    }

    @GET
    public List<Plan> list() {
        return getPlanService().listAll();
    }

    @GET
    @Path("{id}")
    public Response get(@PathParam("id") Long id) {
        return getPlanService().findById(id)
                .map(p -> Response.ok(p).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    public Response create(Plan plan) {
        try {
            Plan created = getPlanService().create(plan);
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error: " + e.getMessage()).build();
        }
    }

    @PUT
    @Path("{id}")
    public Response update(@PathParam("id") Long id, Plan p) {
        try {
            Plan updated = getPlanService().update(id, p);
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
            boolean ok = getPlanService().delete(id);
            if (!ok) return Response.status(Response.Status.NOT_FOUND).build();
            return Response.noContent().build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error: " + e.getMessage()).build();
        }
    }
}
