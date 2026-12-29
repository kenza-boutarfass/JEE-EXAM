package ma.ensam.bankcore.core.api.rest;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.validation.Valid;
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
import jakarta.ws.rs.core.UriInfo;
import ma.ensam.bankcore.core.application.ScheduledTransferServiceBean;
import ma.ensam.bankcore.core.dto.transfer.ScheduledTransferCreateDto;
import ma.ensam.bankcore.core.dto.transfer.ScheduledTransferResponseDto;

import java.net.URI;
import java.util.List;

@Path("/transfers/scheduled")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("BANKCORE_API_USER")
public class ScheduledTransferResource {

    @EJB
    private ScheduledTransferServiceBean scheduledTransferService;

    @POST
    public Response schedule(
            @NotNull @Valid ScheduledTransferCreateDto request,
            @Context UriInfo uriInfo
    ) {
        ScheduledTransferResponseDto created = scheduledTransferService.schedule(request);
        URI location = uriInfo.getAbsolutePathBuilder().path(created.id().toString()).build();
        return Response.created(location).entity(created).build();
    }

    @GET
    @Path("/{id}")
    public ScheduledTransferResponseDto get(@PathParam("id") @Positive long id) {
        return scheduledTransferService.get(id);
    }

    @GET
    @Path("/clients/{clientId}")
    public List<ScheduledTransferResponseDto> listForClient(@PathParam("clientId") @Positive long clientId) {
        return scheduledTransferService.listForClient(clientId);
    }

    @DELETE
    @Path("/{id}")
    public ScheduledTransferResponseDto cancel(@PathParam("id") @Positive long id) {
        return scheduledTransferService.cancel(id);
    }
}
