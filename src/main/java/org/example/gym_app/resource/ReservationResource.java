package org.example.gym_app.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.gym_app.model.Reservation;
import org.example.gym_app.service.ReservationService;
import org.example.gym_app.util.CdiUtils;

import java.util.List;

@Path("/reservations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReservationResource {

    private ReservationService getReservationService() {
        return CdiUtils.getBean(ReservationService.class);
    }

    @GET
    public List<Reservation> list() { return getReservationService().listAll(); }

    @GET
    @Path("{id}")
    public Response get(@PathParam("id") Long id) {
        return getReservationService().findById(id).map(r -> Response.ok(r).build()).orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    public Response reserve(ReserveRequest req) {
        try {
            return getReservationService().reserve(req.courseId, req.memberId)
                    .map(r -> Response.status(Response.Status.CREATED).entity(r).build())
                    .orElse(Response.status(Response.Status.OK).entity("Added to waitlist or course full").build());
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error: " + e.getMessage()).build();
        }
    }

    @DELETE
    @Path("{id}")
    public Response delete(@PathParam("id") Long id) {
        try {
            return getReservationService().cancel(id)
                    .map(r -> Response.noContent().build())
                    .orElse(Response.status(Response.Status.NOT_FOUND).entity("Reservation not found").build());
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error: " + e.getMessage()).build();
        }
    }

    @POST
    @Path("{id}/cancel")
    public Response cancel(@PathParam("id") Long id) {
        try {
            return getReservationService().cancel(id)
                    .map(r -> Response.ok(r).build())
                    .orElse(Response.status(Response.Status.NOT_FOUND).entity("Reservation not found").build());
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error: " + e.getMessage()).build();
        }
    }

    public static class ReserveRequest {
        public Long courseId;
        public Long memberId;
    }
}
