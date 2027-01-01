package ma.ensam.bankcore.notification;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;
import org.bson.Document;

/**
 * Historique des notifications utilisateur (lu / non lu) persisté dans MongoDB (F-27),
 * avec repli mémoire transparent lorsque MONGODB_URI n'est pas configuré en test unitaire.
 */
public class MongoNotificationStore {

    private static final Logger LOGGER = Logger.getLogger(MongoNotificationStore.class.getName());

    private final ConcurrentHashMap<String, NotificationRecord> memoryStore = new ConcurrentHashMap<>();
    private final String mongoUri;
    private final String databaseName;
    private volatile MongoClient mongoClient;

    public MongoNotificationStore() {
        this(
                System.getenv().getOrDefault("MONGODB_URI", ""),
                System.getenv().getOrDefault("MONGODB_DATABASE", "bankcore_notifications")
        );
    }

    public MongoNotificationStore(String mongoUri, String databaseName) {
        this.mongoUri = mongoUri == null ? "" : mongoUri.trim();
        this.databaseName = databaseName;
    }

    public boolean saveIfAbsent(NotificationRecord record) {
        if (memoryStore.putIfAbsent(record.eventId(), record) != null) {
            return false;
        }
        MongoCollection<Document> collection = getCollectionOrNull();
        if (collection != null) {
            try {
                if (collection.find(Filters.eq("eventId", record.eventId())).first() == null) {
                    Document doc = new Document("eventId", record.eventId())
                            .append("correlationId", record.correlationId())
                            .append("eventType", record.eventType())
                            .append("clientId", record.clientId())
                            .append("transferId", record.transferId())
                            .append("summary", record.summary())
                            .append("processedAt", record.processedAt().toString())
                            .append("channel", record.channel())
                            .append("read", record.read())
                            .append("readAt", record.readAt() == null ? null : record.readAt().toString());
                    collection.insertOne(doc);
                }
            } catch (Exception ex) {
                LOGGER.warning("MongoDB insert fallback (kept in memory): " + ex.getMessage());
            }
        }
        return true;
    }

    public Optional<NotificationRecord> markAsRead(String eventId, Instant when) {
        NotificationRecord updated = memoryStore.computeIfPresent(eventId, (k, existing) -> existing.markAsRead(when));
        MongoCollection<Document> collection = getCollectionOrNull();
        if (collection != null) {
            try {
                collection.updateOne(
                        Filters.eq("eventId", eventId),
                        Updates.combine(Updates.set("read", true), Updates.set("readAt", when.toString()))
                );
            } catch (Exception ex) {
                LOGGER.warning("MongoDB markAsRead fallback: " + ex.getMessage());
            }
        }
        return Optional.ofNullable(updated);
    }

    public List<NotificationRecord> findByClientId(String clientId, boolean unreadOnly) {
        List<NotificationRecord> result = new ArrayList<>();
        for (NotificationRecord record : memoryStore.values()) {
            if (clientId != null && !clientId.equals(record.clientId())) {
                continue;
            }
            if (unreadOnly && record.read()) {
                continue;
            }
            result.add(record);
        }
        return result;
    }

    public boolean exists(String eventId) {
        return memoryStore.containsKey(eventId);
    }

    public List<NotificationRecord> findAll() {
        return new ArrayList<>(memoryStore.values());
    }

    private MongoCollection<Document> getCollectionOrNull() {
        if (mongoUri.isEmpty()) {
            return null;
        }
        try {
            if (mongoClient == null) {
                synchronized (this) {
                    if (mongoClient == null) {
                        mongoClient = MongoClients.create(mongoUri);
                    }
                }
            }
            MongoDatabase db = mongoClient.getDatabase(databaseName);
            return db.getCollection("notifications");
        } catch (Exception ex) {
            LOGGER.warning("MongoDB unavailable, using in-memory store: " + ex.getMessage());
            return null;
        }
    }
}
