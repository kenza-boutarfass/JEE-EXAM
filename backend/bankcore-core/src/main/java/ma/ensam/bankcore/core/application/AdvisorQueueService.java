package ma.ensam.bankcore.core.application;

import jakarta.ejb.ConcurrencyManagement;
import jakarta.ejb.ConcurrencyManagementType;
import jakarta.ejb.Singleton;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Module 5.8 — Conseil à distance :
 * - F-28 : file d'attente virtuelle par conseiller (position & temps d'attente estimé)
 * - F-29 : historique des messages de chat rattaché au dossier client
 */
@Singleton
@ConcurrencyManagement(ConcurrencyManagementType.BEAN)
public class AdvisorQueueService {

    public static final int ESTIMATED_MINUTES_PER_CLIENT = 5;

    public record QueueStatusDto(
            Long clientId,
            String advisorUsername,
            int position,
            int estimatedWaitMinutes,
            int queueSize,
            String status
    ) {
    }

    public record ChatMessageDto(
            Long clientId,
            String advisorUsername,
            String senderUsername,
            String content,
            Instant sentAt
    ) {
    }

    private final ConcurrentHashMap<String, CopyOnWriteArrayList<Long>> advisorQueues = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, CopyOnWriteArrayList<ChatMessageDto>> clientChatHistories = new ConcurrentHashMap<>();

    public QueueStatusDto joinQueue(Long clientId, String advisorUsername) {
        if (clientId == null || advisorUsername == null || advisorUsername.isBlank()) {
            throw new IllegalArgumentException("clientId and advisorUsername are required");
        }
        String advisorKey = advisorUsername.trim().toLowerCase();
        CopyOnWriteArrayList<Long> queue = advisorQueues.computeIfAbsent(advisorKey, k -> new CopyOnWriteArrayList<>());
        synchronized (queue) {
            if (!queue.contains(clientId)) {
                queue.add(clientId);
            }
            return buildStatus(clientId, advisorKey, queue);
        }
    }

    public QueueStatusDto getQueueStatus(Long clientId, String advisorUsername) {
        String advisorKey = advisorUsername == null ? "" : advisorUsername.trim().toLowerCase();
        CopyOnWriteArrayList<Long> queue = advisorQueues.getOrDefault(advisorKey, new CopyOnWriteArrayList<>());
        return buildStatus(clientId, advisorKey, queue);
    }

    public boolean leaveQueue(Long clientId, String advisorUsername) {
        String advisorKey = advisorUsername == null ? "" : advisorUsername.trim().toLowerCase();
        CopyOnWriteArrayList<Long> queue = advisorQueues.get(advisorKey);
        return queue != null && queue.remove(clientId);
    }

    public ChatMessageDto recordChatMessage(Long clientId, String advisorUsername, String senderUsername, String content) {
        if (clientId == null || senderUsername == null || senderUsername.isBlank()
                || content == null || content.isBlank()) {
            throw new IllegalArgumentException("clientId, senderUsername and content are required");
        }
        ChatMessageDto message = new ChatMessageDto(
                clientId,
                advisorUsername == null ? "conseiller" : advisorUsername.trim(),
                senderUsername.trim(),
                content.trim(),
                Instant.now()
        );
        clientChatHistories.computeIfAbsent(clientId, k -> new CopyOnWriteArrayList<>()).add(message);
        return message;
    }

    public List<ChatMessageDto> getClientChatHistory(Long clientId) {
        CopyOnWriteArrayList<ChatMessageDto> messages = clientChatHistories.get(clientId);
        if (messages == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(messages);
    }

    private QueueStatusDto buildStatus(Long clientId, String advisorKey, List<Long> queue) {
        int idx = queue.indexOf(clientId);
        if (idx < 0) {
            return new QueueStatusDto(clientId, advisorKey, 0, 0, queue.size(), "NOT_IN_QUEUE");
        }
        int position = idx + 1;
        int waitMinutes = idx * ESTIMATED_MINUTES_PER_CLIENT;
        String status = position == 1 ? "READY_FOR_ADVISOR" : "WAITING";
        return new QueueStatusDto(clientId, advisorKey, position, waitMinutes, queue.size(), status);
    }
}
