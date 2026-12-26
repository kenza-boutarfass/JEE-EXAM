package ma.ensam.bankcore.core.api.rest;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import ma.ensam.bankcore.core.application.AccountServiceBean;
import ma.ensam.bankcore.core.dto.account.AccountOpeningRequestDto;
import ma.ensam.bankcore.core.dto.account.BankAccountResponseDto;

import java.net.URI;
import java.util.List;

@Path("/clients/{clientId}/accounts")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("BANKCORE_API_USER")
public class ClientAccountResource {
    @EJB
    private AccountServiceBean accountService;

    @POST
    public Response open(
            @PathParam("clientId") @Positive long clientId,
            @Valid AccountOpeningRequestDto request,
            @Context UriInfo uriInfo
    ) {
        BankAccountResponseDto created = accountService.openAccount(clientId, request);
        URI location = uriInfo.getAbsolutePathBuilder().path(created.id().toString()).build();
        return Response.created(location).entity(created).build();
    }

    @GET
    public List<BankAccountResponseDto> findByClient(
            @PathParam("clientId") @Positive long clientId
    ) {
        return accountService.findByClientId(clientId);
    }

    @GET
    @Path("/{accountId}")
    public BankAccountResponseDto findById(
            @PathParam("clientId") @Positive long clientId,
            @PathParam("accountId") @Positive long accountId
    ) {
        return accountService.findByClientIdAndAccountId(clientId, accountId);
    }
}
