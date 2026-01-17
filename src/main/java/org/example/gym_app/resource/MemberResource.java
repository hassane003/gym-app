package org.example.gym_app.resource;

import org.example.gym_app.dto.MemberCreateDTO;
import org.example.gym_app.dto.MemberDTO;
import org.example.gym_app.mapper.MemberMapper;
import org.example.gym_app.model.Member;
import org.example.gym_app.service.MemberService;
import org.example.gym_app.util.CdiUtils;

import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Path("/members")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MemberResource {

    private MemberService getMemberService() {
        return CdiUtils.getBean(MemberService.class);
    }

    @GET
    public List<MemberDTO> list() {
        return getMemberService().listAll().stream().map(MemberMapper::toDto).collect(Collectors.toList());
    }

    @GET
    @Path("{id}")
    public Response get(@PathParam("id") Long id) {
        return getMemberService().findById(id)
                .map(m -> Response.ok(MemberMapper.toDto(m)).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    public Response create(MemberCreateDTO dto) {
        try {
            Member m = MemberMapper.toEntity(dto);
            Member created = getMemberService().create(m, dto.username, dto.password);
            return Response.status(Response.Status.CREATED).entity(MemberMapper.toDto(created)).build();
        } catch (IllegalArgumentException iae) {
            return Response.status(Response.Status.BAD_REQUEST).entity(iae.getMessage()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error: " + e.getMessage()).build();
        }
    }

    @PUT
    @Path("{id}")
    public Response update(@PathParam("id") Long id, MemberCreateDTO dto) {
        try {
            Member m = MemberMapper.toEntity(dto);
            Member updated = getMemberService().update(id, m, dto.username, dto.password);
            if (updated == null) return Response.status(Response.Status.NOT_FOUND).build();
            return Response.ok(MemberMapper.toDto(updated)).build();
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
            boolean ok = getMemberService().delete(id);
            if (!ok) return Response.status(Response.Status.NOT_FOUND).build();
            return Response.noContent().build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error: " + e.getMessage()).build();
        }
    }

    @GET
    @Path("current")
    public Response getCurrent(@Context SecurityContext securityContext,
                               @Context ContainerRequestContext requestContext) {
        try {
            String usernameFromContext = null;

            // Try to get from security context first
            if (securityContext != null && securityContext.getUserPrincipal() != null) {
                usernameFromContext = securityContext.getUserPrincipal().getName();
            }

            // Fallback to request property
            if (usernameFromContext == null && requestContext != null) {
                Object usernameProp = requestContext.getProperty("username");
                if (usernameProp != null) {
                    usernameFromContext = usernameProp.toString();
                }
            }

            if (usernameFromContext == null) {
                return Response.status(Response.Status.UNAUTHORIZED).entity("Not authenticated").build();
            }

            final String username = usernameFromContext; // Make it final for lambda

            List<Member> members = getMemberService().listAll();
            Optional<Member> current = members.stream()
                .filter(m -> m.getUserAccount() != null && m.getUserAccount().getUsername().equals(username))
                .findFirst();

            if (current.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND).entity("Member not found for current user").build();
            }

            return Response.ok(MemberMapper.toDto(current.get())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error: " + e.getMessage()).build();
        }
    }
}
