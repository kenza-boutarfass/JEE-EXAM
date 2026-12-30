package ma.ensam.bankcore.core.api.rest.security;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.ext.Provider;
import ma.ensam.bankcore.core.application.audit.AuditContext;
import ma.ensam.bankcore.core.domain.entity.BankRole;

/**
 * Filtre JAX-RS appliquant les en-têtes de sécurité S-12 sur toutes les réponses API
 * et alimentant {@link AuditContext} pour l'intercepteur RM-08.
 */
@Provider
public class ApiSecurityHeadersFilter implements ContainerRequestFilter, ContainerResponseFilter {
    public static final String CSP_HEADER_VALUE =
            "default-src 'self'; script-src 'self'; style-src 'self'; frame-ancestors 'none'; object-src 'none'";

    @Override
    public void filter(ContainerRequestContext requestContext) {
        SecurityContext sc = requestContext.getSecurityContext();
        String actor = (sc != null && sc.getUserPrincipal() != null)
                ? sc.getUserPrincipal().getName()
                : "anonymous";
        BankRole role = resolveRole(sc);
        String forwarded = requestContext.getHeaderString("X-Forwarded-For");
        String ip = (forwarded != null && !forwarded.isBlank())
                ? forwarded.split(",")[0].trim()
                : "127.0.0.1";
        AuditContext.set(actor, role, ip);
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
        try {
            MultivaluedMap<String, Object> headers = responseContext.getHeaders();
            headers.putSingle("Content-Security-Policy", CSP_HEADER_VALUE);
            headers.putSingle("X-Content-Type-Options", "nosniff");
            headers.putSingle("X-Frame-Options", "DENY");
            headers.putSingle("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
            headers.putSingle("Referrer-Policy", "no-referrer");
        } finally {
            AuditContext.clear();
        }
    }

    private static BankRole resolveRole(SecurityContext sc) {
        if (sc == null) {
            return null;
        }
        for (BankRole role : BankRole.values()) {
            if (sc.isUserInRole(role.name())) {
                return role;
            }
        }
        return null;
    }
}
