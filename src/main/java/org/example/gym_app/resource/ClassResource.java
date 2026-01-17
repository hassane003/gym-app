package org.example.gym_app.resource;

import org.example.gym_app.model.ClassSession;
import org.example.gym_app.service.ClassService;
import org.example.gym_app.util.CdiUtils;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/classes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ClassResource {

    private ClassService getClassService() {
        return CdiUtils.getBean(ClassService.class);
    }

    @GET
    public List<ClassSession> list() { return getClassService().listAll(); }

    @GET
    @Path("{id}")
    public Response get(@PathParam("id") Long id) { return getClassService().findById(id).map(Response::ok).orElse(Response.status(Response.Status.NOT_FOUND)).build(); }

    @POST
    public Response create(ClassSession cs) { ClassSession created = getClassService().create(cs); return Response.status(Response.Status.CREATED).entity(created).build(); }

    @PUT
    @Path("{id}")
    public Response update(@PathParam("id") Long id, ClassSession cs) { ClassSession updated = getClassService().update(id, cs); if (updated == null) return Response.status(Response.Status.NOT_FOUND).build(); return Response.ok(updated).build(); }

    @DELETE
    @Path("{id}")
    public Response delete(@PathParam("id") Long id) { boolean ok = getClassService().delete(id); if (!ok) return Response.status(Response.Status.NOT_FOUND).build(); return Response.noContent().build(); }
}
