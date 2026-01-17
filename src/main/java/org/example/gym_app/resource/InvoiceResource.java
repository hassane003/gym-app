package org.example.gym_app.resource;

import org.example.gym_app.model.Invoice;
import org.example.gym_app.service.InvoiceService;
import org.example.gym_app.util.CdiUtils;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.nio.file.Files;

@Path("/invoices")
public class InvoiceResource {

    private InvoiceService getInvoiceService() {
        return CdiUtils.getBean(InvoiceService.class);
    }

    @POST
    @Path("create")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response create(InvoiceRequest req) {
        Invoice inv = getInvoiceService().createInvoice(req.memberId, req.amountCents);
        return Response.status(Response.Status.CREATED).entity(inv).build();
    }

    @GET
    @Path("{id}/pdf")
    @Produces("application/pdf")
    public Response getPdf(@PathParam("id") Long id) throws Exception {
        Invoice inv = getInvoiceService().findById(id).orElseThrow();
        java.nio.file.Path p = java.nio.file.Path.of(inv.getInvoicePdfPath());
        if (!Files.exists(p)) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(Files.readAllBytes(p)).header("Content-Disposition", "attachment; filename=invoice-"+id+".pdf").build();
    }

    public static class InvoiceRequest {
        public Long memberId;
        public Long amountCents;
    }
}
