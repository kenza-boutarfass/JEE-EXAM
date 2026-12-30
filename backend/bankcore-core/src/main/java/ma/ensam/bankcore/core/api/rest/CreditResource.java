package ma.ensam.bankcore.core.api.rest;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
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
import ma.ensam.bankcore.core.application.CreditServiceBean;
import ma.ensam.bankcore.core.dto.credit.AmortizationLineDto;
import ma.ensam.bankcore.core.dto.credit.CreditApplicationCreateDto;
import ma.ensam.bankcore.core.dto.credit.CreditApplicationResponseDto;
import ma.ensam.bankcore.core.dto.credit.CreditDecisionRequestDto;
import ma.ensam.bankcore.core.dto.credit.CreditOverrideRequestDto;
import ma.ensam.bankcore.core.dto.credit.CreditSimulationRequestDto;
import ma.ensam.bankcore.core.dto.credit.CreditSimulationResponseDto;

import java.net.URI;
import java.util.List;

@Path("/credits")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("BANKCORE_API_USER")
public class CreditResource {

    @EJB
    private CreditServiceBean creditService;

    @POST
    @Path("/simulations")
    public CreditSimulationResponseDto simulate(@NotNull @Valid CreditSimulationRequestDto request) {
        return creditService.simulate(request);
    }

    @POST
    @Path("/applications")
    public Response submit(
            @NotNull @Valid CreditApplicationCreateDto request,
            @Context UriInfo uriInfo
    ) {
        CreditApplicationResponseDto created = creditService.submitApplication(request);
        URI location = uriInfo.getAbsolutePathBuilder().path(created.id().toString()).build();
        return Response.created(location).entity(created).build();
    }

    @GET
    @Path("/applications/{id}")
    public CreditApplicationResponseDto get(@PathParam("id") @Positive long id) {
        return creditService.get(id);
    }

    @GET
    @Path("/clients/{clientId}/applications")
    public List<CreditApplicationResponseDto> listForClient(@PathParam("clientId") @Positive long clientId) {
        return creditService.listForClient(clientId);
    }

    @POST
    @Path("/applications/{id}/advisor-decision")
    public CreditApplicationResponseDto advisorDecision(
            @PathParam("id") @Positive long id,
            @NotNull @Valid CreditDecisionRequestDto request
    ) {
        return creditService.advisorDecision(id, request);
    }

    @POST
    @Path("/applications/{id}/director-decision")
    public CreditApplicationResponseDto directorDecision(
            @PathParam("id") @Positive long id,
            @NotNull @Valid CreditDecisionRequestDto request
    ) {
        return creditService.directorDecision(id, request);
    }

    @POST
    @Path("/applications/{id}/director-override")
    public CreditApplicationResponseDto directorOverride(
            @PathParam("id") @Positive long id,
            @NotNull @Valid CreditOverrideRequestDto request
    ) {
        return creditService.directorOverride(id, request.director(), request.justification());
    }

    @POST
    @Path("/applications/{id}/analyst-decision")
    public CreditApplicationResponseDto analystDecision(
            @PathParam("id") @Positive long id,
            @NotNull @Valid CreditDecisionRequestDto request
    ) {
        return creditService.analystDecision(id, request);
    }

    @GET
    @Path("/applications/{id}/amortization")
    public List<AmortizationLineDto> amortization(@PathParam("id") @Positive long id) {
        return creditService.amortizationSchedule(id);
    }

    @GET
    @Path("/applications/{id}/contract.pdf")
    @Produces("application/pdf")
    public Response contractPdf(@PathParam("id") @Positive long id) {
        byte[] pdf = creditService.generateContractPdf(id);
        return Response.ok(pdf, "application/pdf")
                .header("Content-Disposition", "inline; filename=\"credit-contract-" + id + ".pdf\"")
                .build();
    }
}
