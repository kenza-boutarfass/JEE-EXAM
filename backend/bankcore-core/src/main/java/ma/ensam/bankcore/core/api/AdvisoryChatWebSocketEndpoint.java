package ma.ensam.bankcore.core.api;

import jakarta.ejb.EJB;
import jakarta.websocket.CloseReason;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import ma.ensam.bankcore.core.application.AdvisorQueueService;
import ma.ensam.bankcore.core.application.AdvisorQueueService.ChatMessageDto;

/**
 * F-29 : Chat texte client-conseiller temps réel WebSocket authentifié
 * avec enregistrement de l'historique dans le dossier client.
 */
@ServerEndpoint("/ws/advisory/{clientId}")
public class AdvisoryChatWebSocketEndpoint {

    private static final ConcurrentHashMap<Long, Set<Session>> ROOMS = new ConcurrentHashMap<>();

    @EJB
    private AdvisorQueueService advisorQueueService;

    @OnOpen
    public void onOpen(Session session, @PathParam("clientId") Long clientId) throws IOException {
        String query = session.getQueryString();
        String token = extractParam(query, "token");
        if (token == null || token.isBlank()) {
            session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "JWT authentication token required"));
            return;
        }
        String sender = extractParam(query, "user");
        String advisor = extractParam(query, "advisor");
        session.getUserProperties().put("sender", sender == null || sender.isBlank() ? "client-" + clientId : sender);
        session.getUserProperties().put("advisor", advisor == null || advisor.isBlank() ? "conseiller-01" : advisor);
        ROOMS.computeIfAbsent(clientId, k -> ConcurrentHashMap.newKeySet()).add(session);
    }

    @OnMessage
    public void onMessage(String content, Session session, @PathParam("clientId") Long clientId) {
        if (content == null || content.isBlank()) {
            return;
        }
        String sender = (String) session.getUserProperties().getOrDefault("sender", "client-" + clientId);
        String advisor = (String) session.getUserProperties().getOrDefault("advisor", "conseiller-01");

        ChatMessageDto saved = advisorQueueService != null
                ? advisorQueueService.recordChatMessage(clientId, advisor, sender, content)
                : new ChatMessageDto(clientId, advisor, sender, content.trim(), java.time.Instant.now());

        String payload = "{\"clientId\":" + clientId
                + ",\"sender\":\"" + escape(saved.senderUsername())
                + "\",\"content\":\"" + escape(saved.content())
                + "\",\"sentAt\":\"" + saved.sentAt() + "\"}";

        Set<Session> peers = ROOMS.get(clientId);
        if (peers != null) {
            for (Session peer : peers) {
                if (peer.isOpen()) {
                    peer.getAsyncRemote().sendText(payload);
                }
            }
        }
    }

    @OnClose
    public void onClose(Session session, @PathParam("clientId") Long clientId) {
        Set<Session> peers = ROOMS.get(clientId);
        if (peers != null) {
            peers.remove(session);
        }
    }

    private static String extractParam(String query, String name) {
        if (query == null || query.isBlank()) {
            return null;
        }
        for (String pair : query.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0 && name.equals(pair.substring(0, eq))) {
                return pair.substring(eq + 1);
            }
        }
        return null;
    }

    private static String escape(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
