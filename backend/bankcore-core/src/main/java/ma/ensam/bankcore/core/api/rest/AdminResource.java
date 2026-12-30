package ma.ensam.bankcore.core.api.rest;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ma.ensam.bankcore.core.application.AdminServiceBean;
import ma.ensam.bankcore.core.domain.entity.Agency;
import ma.ensam.bankcore.core.domain.entity.BankProduct;
import ma.ensam.bankcore.core.domain.entity.BankProductType;
import ma.ensam.bankcore.core.domain.entity.BankRole;
import ma.ensam.bankcore.core.domain.entity.BankUser;
import ma.ensam.bankcore.core.dto.admin.DelegationCreateDto;

import java.math.BigDecimal;
import java.util.List;

@Path("/admin")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADMIN", "DIRECTEUR_AGENCE", "BANKCORE_API_USER"})
public class AdminResource {

    @EJB
    private AdminServiceBean adminService;

    public record AgencyCreateRequest(@NotBlank String code, @NotBlank String name, @NotBlank String city) {
    }

    public record ProductCreateRequest(
            @NotBlank String code,
            @NotBlank String name,
            @NotNull BankProductType productType,
            BigDecimal baseRatePercent
    ) {
    }

    public record UserCreateRequest(
            @NotBlank String username,
            @NotBlank String fullName,
            @NotBlank String email,
            @NotNull BankRole role,
            Long agencyId
    ) {
    }

    public record PortfolioAssignRequest(@NotBlank String advisorUsername) {
    }

    @POST
    @Path("/agencies")
    @RolesAllowed({"ADMIN", "BANKCORE_API_USER"})
    public Response createAgency(@NotNull @Valid AgencyCreateRequest req, @Context HttpServletRequest http) {
        Agency created = adminService.createAgency(req.code(), req.name(), req.city(), actor(http), ip(http));
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @GET
    @Path("/agencies")
    public List<Agency> listAgencies() {
        return adminService.listAgencies();
    }

    @POST
    @Path("/products")
    @RolesAllowed({"ADMIN", "BANKCORE_API_USER"})
    public Response createProduct(@NotNull @Valid ProductCreateRequest req, @Context HttpServletRequest http) {
        BankProduct created = adminService.createProduct(
                req.code(), req.name(), req.productType(), req.baseRatePercent(), actor(http), ip(http)
        );
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @GET
    @Path("/products")
    public List<BankProduct> listProducts() {
        return adminService.listProducts();
    }

    @POST
    @Path("/users")
    @RolesAllowed({"ADMIN", "BANKCORE_API_USER"})
    public Response createUser(@NotNull @Valid UserCreateRequest req, @Context HttpServletRequest http) {
        BankUser created = adminService.createUser(
                req.username(), req.fullName(), req.email(), req.role(), req.agencyId(), actor(http), ip(http)
        );
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @GET
    @Path("/users")
    @RolesAllowed({"ADMIN", "BANKCORE_API_USER"})
    public List<BankUser> listUsers() {
        return adminService.listUsers();
    }

    @POST
    @Path("/clients/{clientId}/advisor")
    @RolesAllowed({"ADMIN", "DIRECTEUR_AGENCE", "BANKCORE_API_USER"})
    public Response assignAdvisor(
            @PathParam("clientId") @Positive long clientId,
            @NotNull @Valid PortfolioAssignRequest req,
            @Context HttpServletRequest http
    ) {
        adminService.assignClientToAdvisor(clientId, req.advisorUsername(), actor(http), ip(http));
        return Response.noContent().build();
    }

    @POST
    @Path("/delegations")
    @RolesAllowed({"ADMIN", "DIRECTEUR_AGENCE", "CONSEILLER", "BANKCORE_API_USER"})
    public Response createDelegation(
            @NotNull @Valid DelegationCreateDto request,
            @Context HttpServletRequest http
    ) {
        DelegationCreateDto.Response created = adminService.createDelegation(
                request, actor(http), BankRole.DIRECTEUR_AGENCE, ip(http)
        );
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @DELETE
    @Path("/delegations/{id}")
    @RolesAllowed({"ADMIN", "DIRECTEUR_AGENCE", "BANKCORE_API_USER"})
    public DelegationCreateDto.Response revokeDelegation(
            @PathParam("id") @Positive long id,
            @Context HttpServletRequest http
    ) {
        return adminService.revokeDelegation(id, actor(http), BankRole.DIRECTEUR_AGENCE, ip(http));
    }

    private static String actor(HttpServletRequest http) {
        return http != null && http.getUserPrincipal() != null ? http.getUserPrincipal().getName() : "admin";
    }

    private static String ip(HttpServletRequest http) {
        return http != null && http.getRemoteAddr() != null ? http.getRemoteAddr() : "127.0.0.1";
    }
}
