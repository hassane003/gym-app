package org.example.gym_app.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.gym_app.model.MemberProgram;
import org.example.gym_app.service.MemberProgramService;
import org.example.gym_app.util.CdiUtils;

import java.util.List;

@Path("/member-programs")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MemberProgramResource {

    private MemberProgramService getMemberProgramService() {
        return CdiUtils.getBean(MemberProgramService.class);
    }

    @GET
    public List<MemberProgram> list() { return getMemberProgramService().listAll(); }

    @GET
    @Path("{id}")
    public Response get(@PathParam("id") Long id) {
        return getMemberProgramService().findById(id).map(mp -> Response.ok(mp).build()).orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    public Response assign(AssignRequest req) {
        return getMemberProgramService().assignProgram(req.memberId, req.programId, req.coachId)
                .map(mp -> Response.status(Response.Status.CREATED).entity(mp).build())
                .orElse(Response.status(Response.Status.BAD_REQUEST).entity("Member or Program not found").build());
    }

    @POST
    @Path("{id}/progress")
    public Response updateProgress(@PathParam("id") Long id, ProgressRequest req) {
        return getMemberProgramService().updateProgress(id, req.notes)
                .map(mp -> Response.ok(mp).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).entity("Member program not found").build());
    }

    public static class AssignRequest {
        public Long memberId;
        public Long programId;
        public Long coachId; // optional
    }

    public static class ProgressRequest {
        public String notes;
    }
}
