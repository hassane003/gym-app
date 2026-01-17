package org.example.gym_app.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.gym_app.model.WaitlistEntry;
import org.example.gym_app.repository.WaitlistRepository;
import org.example.gym_app.util.CdiUtils;

import java.util.List;

@Path("/waitlist")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class WaitlistResource {

    private WaitlistRepository getWaitlistRepository() {
        return CdiUtils.getBean(WaitlistRepository.class);
    }

    @GET
    @Path("course/{courseId}")
    public List<WaitlistEntry> listForCourse(@PathParam("courseId") Long courseId) {
        return getWaitlistRepository().findByCourseId(courseId);
    }

    @DELETE
    @Path("{id}")
    public Response remove(@PathParam("id") Long id) {
        return getWaitlistRepository().findById(id)
                .map(w -> { getWaitlistRepository().delete(w); return Response.noContent().build(); })
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }
}
