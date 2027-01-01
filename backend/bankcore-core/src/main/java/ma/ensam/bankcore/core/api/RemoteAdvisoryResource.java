package ma.ensam.bankcore.core.api;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;
import ma.ensam.bankcore.core.application.AdvisorQueueService;
import ma.ensam.bankcore.core.application.AdvisorQueueService.ChatMessageDto;
import ma.ensam.bankcore.core.application.AdvisorQueueService.QueueStatusDto;

@Path("/advisory")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RemoteAdvisoryResource {

    @EJB
    private AdvisorQueueService advisorQueueService;

    @POST
    @Path("/queue/join")
    @RolesAllowed({"CLIENT", "CONSEILLER", "DIRECTEUR_AGENCE"})
    public Response joinQueue(@QueryParam("clientId") Long clientId, @QueryParam("advisor") String advisor) {
        QueueStatusDto status = advisorQueueService.joinQueue(clientId, advisor);
        return Response.status(Response.Status.CREATED).entity(status).build();
    }

    @GET
    @Path("/queue/status")
    @RolesAllowed({"CLIENT", "CONSEILLER", "DIRECTEUR_AGENCE"})
    public QueueStatusDto queueStatus(@QueryParam("clientId") Long clientId, @QueryParam("advisor") String advisor) {
        return advisorQueueService.getQueueStatus(clientId, advisor);
    }

    @DELETE
    @Path("/queue/leave")
    @RolesAllowed({"CLIENT", "CONSEILLER", "DIRECTEUR_AGENCE"})
    public Map<String, Object> leaveQueue(@QueryParam("clientId") Long clientId, @QueryParam("advisor") String advisor) {
        boolean removed = advisorQueueService.leaveQueue(clientId, advisor);
        return Map.of("clientId", clientId, "advisor", advisor == null ? "" : advisor, "removed", removed);
    }

    @GET
    @Path("/chat/client/{clientId}")
    @RolesAllowed({"CLIENT", "CONSEILLER", "DIRECTEUR_AGENCE"})
    public List<ChatMessageDto> chatHistory(@PathParam("clientId") Long clientId) {
        return advisorQueueService.getClientChatHistory(clientId);
    }

    @POST
    @Path("/chat/client/{clientId}")
    @RolesAllowed({"CLIENT", "CONSEILLER", "DIRECTEUR_AGENCE"})
    public Response postMessage(
            @PathParam("clientId") Long clientId,
            @QueryParam("advisor") String advisor,
            @QueryParam("sender") String sender,
            Map<String, String> body
    ) {
        String content = body == null ? null : body.get("content");
        ChatMessageDto msg = advisorQueueService.recordChatMessage(clientId, advisor, sender, content);
        return Response.status(Response.Status.CREATED).entity(msg).build();
    }
}
