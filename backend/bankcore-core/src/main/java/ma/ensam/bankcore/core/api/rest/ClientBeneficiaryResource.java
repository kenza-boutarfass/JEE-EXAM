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
import ma.ensam.bankcore.core.application.BeneficiaryServiceBean;
import ma.ensam.bankcore.core.dto.beneficiary.BeneficiaryRequestDto;
import ma.ensam.bankcore.core.dto.beneficiary.BeneficiaryResponseDto;

import java.net.URI;
import java.util.List;

@Path("/clients/{clientId}/beneficiaries")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("BANKCORE_API_USER")
public class ClientBeneficiaryResource {
    @EJB
    private BeneficiaryServiceBean beneficiaryService;

    @POST
    public Response create(
            @PathParam("clientId") @Positive long clientId,
            @NotNull @Valid BeneficiaryRequestDto request,
            @Context UriInfo uriInfo
    ) {
        BeneficiaryResponseDto created = beneficiaryService.create(clientId, request);
        URI location = uriInfo.getAbsolutePathBuilder().path(created.id().toString()).build();
        return Response.created(location).entity(created).build();
    }

    @GET
    public List<BeneficiaryResponseDto> findByClient(
            @PathParam("clientId") @Positive long clientId
    ) {
        return beneficiaryService.findByClientId(clientId);
    }

    @GET
    @Path("/{beneficiaryId}")
    public BeneficiaryResponseDto findById(
            @PathParam("clientId") @Positive long clientId,
            @PathParam("beneficiaryId") @Positive long beneficiaryId
    ) {
        return beneficiaryService.findByClientIdAndId(clientId, beneficiaryId);
    }
}
