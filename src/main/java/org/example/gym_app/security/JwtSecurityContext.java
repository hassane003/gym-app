package org.example.gym_app.security;

import jakarta.ws.rs.core.SecurityContext;

import java.security.Principal;

public class JwtSecurityContext implements SecurityContext {

    private final AppPrincipal principal;
    private final boolean isSecure;

    public JwtSecurityContext(AppPrincipal principal, boolean isSecure) {
        this.principal = principal;
        this.isSecure = isSecure;
    }

    @Override
    public Principal getUserPrincipal() {
        return principal;
    }

    @Override
    public boolean isUserInRole(String role) {
        if (principal == null || principal.getRole() == null) return false;
        return principal.getRole().equals(role);
    }

    @Override
    public boolean isSecure() {
        return isSecure;
    }

    @Override
    public String getAuthenticationScheme() {
        return "Bearer";
    }
}

