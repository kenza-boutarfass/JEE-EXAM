package ma.ensam.bankcore.core.api.rest;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import ma.ensam.bankcore.core.application.ClockProvider;
import ma.ensam.bankcore.core.application.TransferServiceBean;
import ma.ensam.bankcore.core.application.TransferWorkflowBean;
import ma.ensam.bankcore.core.application.exception.InvalidTransferStateException;
import ma.ensam.bankcore.core.dto.transfer.TransferAmountDto;
import ma.ensam.bankcore.core.dto.transfer.TransferApprovalDto;
import ma.ensam.bankcore.core.dto.transfer.TransferBeneficiaryDto;
import ma.ensam.bankcore.core.dto.transfer.TransferConfirmDto;
import ma.ensam.bankcore.core.dto.transfer.TransferDraftCreateDto;
import ma.ensam.bankcore.core.dto.transfer.TransferDraftResponseDto;
import ma.ensam.bankcore.core.dto.transfer.TransferSecurityBlockDto;

import java.net.URI;

/**
 * Parcours F-07 : l'instance @Stateful est conservée dans la session HTTP afin
 * que les étapes successives s'exécutent sur la même conversation EJB.
 */
@Path("/transfers")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("BANKCORE_API_USER")
public class TransferResource {
    private static final String WORKFLOW_SESSION_KEY = "BANKCORE_TRANSFER_WORKFLOW";

    @EJB
    private TransferWorkflowBean workflow;

    @EJB
    private TransferServiceBean transferService;

    private final ClockProvider clock = new ClockProvider();

    @POST
    @Path("/drafts")
    public Response createDraft(
            @NotNull @Valid TransferDraftCreateDto request,
            @Context HttpServletRequest servletRequest,
            @Context UriInfo uriInfo
    ) {
        HttpSession session = servletRequest.getSession(true);
        TransferWorkflowBean conversation = (TransferWorkflowBean) session.getAttribute(WORKFLOW_SESSION_KEY);
        if (conversation == null) {
            conversation = workflow;
            session.setAttribute(WORKFLOW_SESSION_KEY, conversation);
        }
        TransferDraftResponseDto created = conversation.start(request);
        URI location = uriInfo.getAbsolutePathBuilder().path(created.id().toString()).build();
        return Response.created(location).entity(created).build();
    }

    @PUT
    @Path("/drafts/{id}/beneficiary")
    public TransferDraftResponseDto chooseBeneficiary(
            @PathParam("id") @Positive long id,
            @NotNull @Valid TransferBeneficiaryDto request,
            @Context HttpServletRequest servletRequest
    ) {
        return requireConversation(servletRequest, id).chooseBeneficiary(request.beneficiaryId());
    }

    @PUT
    @Path("/drafts/{id}/amount")
    public TransferDraftResponseDto defineAmount(
            @PathParam("id") @Positive long id,
            @NotNull @Valid TransferAmountDto request,
            @Context HttpServletRequest servletRequest
    ) {
        return requireConversation(servletRequest, id).defineAmount(request);
    }

    @GET
    @Path("/drafts/{id}")
    public TransferDraftResponseDto summary(
            @PathParam("id") @Positive long id,
            @Context HttpServletRequest servletRequest
    ) {
        return requireConversation(servletRequest, id).summary();
    }

    @POST
    @Path("/drafts/{id}/confirm")
    public TransferDraftResponseDto confirm(
            @PathParam("id") @Positive long id,
            @NotNull @Valid TransferConfirmDto request,
            @Context HttpServletRequest servletRequest
    ) {
        return requireConversation(servletRequest, id).confirm(request.code());
    }

    @DELETE
    @Path("/drafts/{id}")
    public TransferDraftResponseDto cancel(
            @PathParam("id") @Positive long id,
            @Context HttpServletRequest servletRequest
    ) {
        TransferWorkflowBean conversation = requireConversation(servletRequest, id);
        TransferDraftResponseDto cancelled = conversation.cancel();
        servletRequest.getSession(false).removeAttribute(WORKFLOW_SESSION_KEY);
        return cancelled;
    }

    @POST
    @Path("/{id}/approvals")
    public TransferDraftResponseDto approve(
            @PathParam("id") @Positive long id,
            @NotNull @Valid TransferApprovalDto request,
            @Context HttpServletRequest servletRequest
    ) {
        return requireConversation(servletRequest, id).approve(request.approver());
    }

    @GET
    @Path("/clients/{clientId}/security-block")
    public TransferSecurityBlockDto securityBlock(@PathParam("clientId") @Positive long clientId) {
        return TransferSecurityBlockDto.from(
                transferService.getSecurityBlock(clientId),
                clock.now()
        );
    }

    private TransferWorkflowBean requireConversation(HttpServletRequest servletRequest, long draftId) {
        HttpSession session = servletRequest.getSession(false);
        TransferWorkflowBean conversation = session == null
                ? null
                : (TransferWorkflowBean) session.getAttribute(WORKFLOW_SESSION_KEY);
        if (conversation == null) {
            throw new InvalidTransferStateException("No active transfer conversation in this HTTP session");
        }
        Long activeDraftId = conversation.currentDraftId();
        if (activeDraftId == null || activeDraftId != draftId) {
            throw new InvalidTransferStateException("The active conversation does not own transfer " + draftId);
        }
        return conversation;
    }
}
