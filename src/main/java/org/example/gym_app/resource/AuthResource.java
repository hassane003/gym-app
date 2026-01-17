package org.example.gym_app.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.gym_app.model.Member;
import org.example.gym_app.service.AuthService;
import org.example.gym_app.util.CdiUtils;

@Path("/auth")
public class AuthResource {

    private AuthService getAuthService() {
        return CdiUtils.getBean(AuthService.class);
    }

    @POST
    @Path("register")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response register(RegisterRequest req) {
        return getAuthService().registerForMember(req.memberId, req.username, req.password)
                .map(token -> Response.status(Response.Status.CREATED).entity(new TokenResponse(token)).build())
                .orElse(Response.status(Response.Status.BAD_REQUEST).entity("Cannot register").build());
    }

    @POST
    @Path("signup")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response signup(MemberSignupRequest req) {
        Member m = new Member();
        m.setFirstName(req.firstName);
        m.setLastName(req.lastName);
        m.setEmail(req.email);
        m.setPhone(req.phone);
        m.setDateOfBirth(req.dateOfBirth);
        // other fields optional

        return getAuthService().signup(m, req.username, req.password)
                .map(token -> Response.status(Response.Status.CREATED).entity(new TokenResponse(token)).build())
                .orElse(Response.status(Response.Status.BAD_REQUEST).entity("Cannot signup").build());
    }

    @POST
    @Path("login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(LoginRequest req) {
        return getAuthService().login(req.username, req.password)
                .map(token -> Response.ok(new TokenResponse(token)).build())
                .orElse(Response.status(Response.Status.UNAUTHORIZED).entity("Invalid credentials").build());
    }

    public static class RegisterRequest {
        public Long memberId;
        public String username;
        public String password;
    }

    public static class MemberSignupRequest {
        public String firstName;
        public String lastName;
        public String email;
        public String phone;
        public java.time.LocalDate dateOfBirth;
        public String username;
        public String password;
    }

    public static class LoginRequest {
        public String username;
        public String password;
    }

    public static class TokenResponse {
        public String token;

        public TokenResponse(String token) {
            this.token = token;
        }
    }
}
