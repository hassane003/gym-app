package org.example.gym_app.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.gym_app.model.Payment;
import org.example.gym_app.service.PaymentService;
import org.example.gym_app.util.CdiUtils;
import org.example.gym_app.util.InvoicePdfGenerator;

import java.util.List;

@Path("/payments")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PaymentResource {

    private PaymentService getPaymentService() {
        return CdiUtils.getBean(PaymentService.class);
    }

    @GET
    public List<Payment> list() {
        return getPaymentService().listAll();
    }

    @GET
    @Path("{id}")
    public Response get(@PathParam("id") Long id) {
        return getPaymentService().findById(id)
                .map(p -> Response.ok(p).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    public Response create(CreatePaymentRequest req) {
        try {
            return getPaymentService().create(req.subscriptionId, req.amount, req.paymentMethod, req.reference)
                    .map(p -> Response.status(Response.Status.CREATED).entity(p).build())
                    .orElse(Response.status(Response.Status.BAD_REQUEST).entity("Subscription not found").build());
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error: " + e.getMessage()).build();
        }
    }

    @GET
    @Path("{id}/invoice")
    @Produces("application/pdf")
    public Response invoice(@PathParam("id") Long id) {
        try {
            return getPaymentService().findById(id)
                    .map(p -> {
                        byte[] pdf = InvoicePdfGenerator.generateInvoice(p);
                        return Response.ok(pdf).type("application/pdf").header("Content-Disposition", "attachment; filename=invoice-" + id + ".pdf").build();
                    })
                    .orElse(Response.status(Response.Status.NOT_FOUND).build());
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error generating PDF: " + e.getMessage()).build();
        }
    }

    public static class CreatePaymentRequest {
        public Long subscriptionId;
        public double amount;
        public String paymentMethod;
        public String reference;
    }
}
