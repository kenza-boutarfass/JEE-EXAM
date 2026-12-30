package ma.ensam.bankcore.core.api.rest;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ma.ensam.bankcore.core.application.AuditServiceBean;
import ma.ensam.bankcore.core.dto.admin.AuditLogResponseDto;

import java.time.Instant;
import java.util.List;

/**
 * Consultation et export du journal d'audit append-only (F-34, RM-08).
 * PUT et DELETE sont explicitement refusés (403) même pour le rôle ADMIN.
 */
@Path("/audit")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADMIN", "ANALYSTE_RISQUE", "DIRECTEUR_AGENCE", "BANKCORE_API_USER"})
public class AuditResource {

    @EJB
    private AuditServiceBean auditService;

    @GET
    public List<AuditLogResponseDto> search(
            @QueryParam("actor") String actor,
            @QueryParam("entityType") String entityType,
            @QueryParam("from") String from,
            @QueryParam("to") String to
    ) {
        return auditService.search(
                actor,
                entityType,
                from == null || from.isBlank() ? null : Instant.parse(from),
                to == null || to.isBlank() ? null : Instant.parse(to)
        );
    }

    @GET
    @Path("/export.csv")
    @Produces("text/csv")
    public Response exportCsv(
            @QueryParam("actor") String actor,
            @QueryParam("entityType") String entityType,
            @QueryParam("from") String from,
            @QueryParam("to") String to
    ) {
        String csv = auditService.exportCsv(
                actor,
                entityType,
                from == null || from.isBlank() ? null : Instant.parse(from),
                to == null || to.isBlank() ? null : Instant.parse(to)
        );
        return Response.ok(csv, "text/csv")
                .header("Content-Disposition", "attachment; filename=\"bankcore-audit.csv\"")
                .build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed({"ADMIN", "BANKCORE_API_USER"})
    public Response attemptUpdate(
            @PathParam("id") @Positive long id,
            @Context HttpServletRequest http
    ) {
        auditService.attemptModify(id, actor(http), "ADMIN", ip(http));
        return Response.status(Response.Status.FORBIDDEN).build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed({"ADMIN", "BANKCORE_API_USER"})
    public Response attemptDelete(
            @PathParam("id") @Positive long id,
            @Context HttpServletRequest http
    ) {
        auditService.attemptDelete(id, actor(http), "ADMIN", ip(http));
        return Response.status(Response.Status.FORBIDDEN).build();
    }

    private static String actor(HttpServletRequest http) {
        return http != null && http.getUserPrincipal() != null ? http.getUserPrincipal().getName() : "admin";
    }

    private static String ip(HttpServletRequest http) {
        return http != null && http.getRemoteAddr() != null ? http.getRemoteAddr() : "127.0.0.1";
    }
}
