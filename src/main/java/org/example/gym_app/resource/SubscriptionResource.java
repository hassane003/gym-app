package org.example.gym_app.resource;

import org.example.gym_app.model.Subscription;
import org.example.gym_app.service.SubscriptionService;
import org.example.gym_app.util.CdiUtils;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.LocalDate;
import java.util.List;

@Path("/subscriptions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SubscriptionResource {

    private SubscriptionService getSubscriptionService() {
        return CdiUtils.getBean(SubscriptionService.class);
    }

    @GET
    public List<Subscription> list() {
        return getSubscriptionService().listAll();
    }

    @GET
    @Path("{id}")
    public Response get(@PathParam("id") Long id) {
        return getSubscriptionService().findById(id)
                .map(s -> Response.ok(s).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    public Response create(CreateSubscriptionRequest req) {
        try {
            LocalDate start = req.startDate != null ? req.startDate : LocalDate.now();
            return getSubscriptionService().create(req.memberId, req.planId, start, req.autoRenew)
                    .map(s -> Response.status(Response.Status.CREATED).entity(s).build())
                    .orElse(Response.status(Response.Status.BAD_REQUEST).entity("Member or Plan not found").build());
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error: " + e.getMessage()).build();
        }
    }

    @POST
    @Path("{id}/cancel")
    public Response cancel(@PathParam("id") Long id) {
        try {
            return getSubscriptionService().cancel(id)
                    .map(s -> Response.ok(s).build())
                    .orElse(Response.status(Response.Status.NOT_FOUND).entity("Subscription not found").build());
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error: " + e.getMessage()).build();
        }
    }

    public static class CreateSubscriptionRequest {
        public Long memberId;
        public Long planId;
        public LocalDate startDate;
        public boolean autoRenew = false;
    }
}
