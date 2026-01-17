package org.example.gym_app.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.gym_app.model.Course;
import org.example.gym_app.service.CourseService;
import org.example.gym_app.util.CdiUtils;

import java.util.List;

@Path("/courses")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CourseResource {

    private CourseService getCourseService() {
        return CdiUtils.getBean(CourseService.class);
    }

    @GET
    public List<Course> list() { return getCourseService().listAll(); }

    @GET
    @Path("{id}")
    public Response get(@PathParam("id") Long id) {
        return getCourseService().findById(id).map(c -> Response.ok(c).build()).orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    public Response create(Course c) {
        try {
            Course created = getCourseService().create(c);
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error: " + e.getMessage()).build();
        }
    }

    @PUT
    @Path("{id}")
    public Response update(@PathParam("id") Long id, Course c) {
        try {
            Course updated = getCourseService().update(id, c);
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
            boolean ok = getCourseService().delete(id);
            if (!ok) return Response.status(Response.Status.NOT_FOUND).build();
            return Response.noContent().build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error: " + e.getMessage()).build();
        }
    }
}
