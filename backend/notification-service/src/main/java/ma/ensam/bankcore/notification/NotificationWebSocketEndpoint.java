package ma.ensam.bankcore.notification;

import jakarta.websocket.CloseReason;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

/**
 * Canal WebSocket authentifié de notifications temps réel par client (F-26).
 */
@ServerEndpoint("/ws/notifications/{clientId}")
public class NotificationWebSocketEndpoint {

    private static final Logger LOGGER = Logger.getLogger(NotificationWebSocketEndpoint.class.getName());
    private static final ConcurrentHashMap<String, Set<Session>> SESSIONS = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session, @PathParam("clientId") String clientId) throws IOException {
        String query = session.getQueryString();
        if (query == null || !query.contains("token=")) {
            session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Authentication token required"));
            return;
        }
        SESSIONS.computeIfAbsent(clientId, k -> ConcurrentHashMap.newKeySet()).add(session);
        LOGGER.info("WebSocket notifications subscribed for clientId=" + clientId);
    }

    @OnClose
    public void onClose(Session session, @PathParam("clientId") String clientId) {
        Set<Session> userSessions = SESSIONS.get(clientId);
        if (userSessions != null) {
            userSessions.remove(session);
        }
    }

    public static void pushToClient(String clientId, NotificationRecord record) {
        if (clientId == null) {
            return;
        }
        Set<Session> userSessions = SESSIONS.get(clientId);
        if (userSessions == null || userSessions.isEmpty()) {
            return;
        }
        String payload = "{\"eventId\":\"" + escape(record.eventId())
                + "\",\"eventType\":\"" + escape(record.eventType())
                + "\",\"summary\":\"" + escape(record.summary())
                + "\",\"read\":" + record.read() + "}";
        for (Session s : userSessions) {
            if (s.isOpen()) {
                s.getAsyncRemote().sendText(payload);
            }
        }
    }

    private static String escape(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
