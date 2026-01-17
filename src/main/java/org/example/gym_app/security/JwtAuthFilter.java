package org.example.gym_app.security;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import org.example.gym_app.util.AuthUtil;

import java.io.IOException;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class JwtAuthFilter implements ContainerRequestFilter {

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String path = requestContext.getUriInfo().getPath();
        String method = requestContext.getMethod();

        // Skip auth endpoints
        if (path.startsWith("auth/") || path.equals("auth")) {
            return;
        }

        // Allow GET requests without authentication for now (reading data)
        // This makes the UI work without strict auth
        if ("GET".equalsIgnoreCase(method)) {
            // Still try to parse token if present to set security context
            String auth = requestContext.getHeaderString("Authorization");
            if (auth != null && auth.startsWith("Bearer ")) {
                String token = auth.substring("Bearer ".length());
                AuthUtil.ParsedToken pt = AuthUtil.parseToken(token);
                if (pt != null) {
                    AppPrincipal principal = new AppPrincipal(pt.username, pt.role);
                    boolean isSecure = requestContext.getSecurityContext() != null && requestContext.getSecurityContext().isSecure();
                    JwtSecurityContext jsc = new JwtSecurityContext(principal, isSecure);
                    requestContext.setSecurityContext(jsc);
                    requestContext.setProperty("username", pt.username);
                    requestContext.setProperty("role", pt.role);
                }
            }
            return; // Allow GET without auth
        }

        // For POST/PUT/DELETE, require valid token
        String auth = requestContext.getHeaderString("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED).entity("Missing Authorization header").build());
            return;
        }
        String token = auth.substring("Bearer ".length());
        AuthUtil.ParsedToken pt = AuthUtil.parseToken(token);
        if (pt == null) {
            requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED).entity("Invalid token").build());
            return;
        }

        // Create principal & security context
        AppPrincipal principal = new AppPrincipal(pt.username, pt.role);
        boolean isSecure = requestContext.getSecurityContext() != null && requestContext.getSecurityContext().isSecure();
        JwtSecurityContext jsc = new JwtSecurityContext(principal, isSecure);
        requestContext.setSecurityContext(jsc);

        requestContext.setProperty("username", pt.username);
        requestContext.setProperty("role", pt.role);
    }
}
