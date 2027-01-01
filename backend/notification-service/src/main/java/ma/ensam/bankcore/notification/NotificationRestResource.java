package ma.ensam.bankcore.notification;

import jakarta.ejb.EJB;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;

@Path("/notifications")
@Produces(MediaType.APPLICATION_JSON)
public class NotificationRestResource {

    @EJB
    private NotificationProcessor processor;

    @GET
    @Path("/client/{clientId}")
    public List<NotificationRecord> listClientNotifications(
            @PathParam("clientId") String clientId,
            @QueryParam("unreadOnly") @DefaultValue("false") boolean unreadOnly
    ) {
        return processor.findByClient(clientId, unreadOnly);
    }

    @PATCH
    @Path("/{eventId}/read")
    public Response markNotificationRead(@PathParam("eventId") String eventId) {
        return processor.markAsRead(eventId)
                .map(rec -> Response.ok(rec).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of("error", "Notification not found: " + eventId))
                        .build());
    }
}
