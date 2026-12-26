package ma.ensam.bankcore.core.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(
        name = "client_documents",
        uniqueConstraints = @UniqueConstraint(name = "uk_client_documents_storage_key", columnNames = "storage_key")
)
public class ClientDocument {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @NotBlank
    @Size(max = 50)
    @Column(name = "storage_key", nullable = false, length = 50)
    private String storageKey;

    @NotBlank
    @Size(max = 255)
    @Column(name = "original_filename", nullable = false, length = 255)
    private String originalFilename;

    @NotBlank
    @Size(max = 32)
    @Column(name = "media_type", nullable = false, length = 32)
    private String mediaType;

    @Positive
    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;

    @NotNull
    @Column(name = "uploaded_at", nullable = false, updatable = false)
    private Instant uploadedAt;

    protected ClientDocument() {
    }

    public ClientDocument(
            Client client,
            String storageKey,
            String originalFilename,
            String mediaType,
            long sizeBytes
    ) {
        this.client = Objects.requireNonNull(client, "client is required");
        this.storageKey = requiredText(storageKey, "storageKey");
        this.originalFilename = requiredText(originalFilename, "originalFilename");
        this.mediaType = requiredText(mediaType, "mediaType");
        if (this.storageKey.length() > 50 || this.originalFilename.length() > 255
                || this.mediaType.length() > 32 || sizeBytes < 1) {
            throw new IllegalArgumentException("Document metadata is outside the supported limits");
        }
        this.sizeBytes = sizeBytes;
    }

    public Long getId() {
        return id;
    }

    public Client getClient() {
        return client;
    }

    public String getStorageKey() {
        return storageKey;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public String getMediaType() {
        return mediaType;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public Instant getUploadedAt() {
        return uploadedAt;
    }

    @PrePersist
    private void beforeInsert() {
        uploadedAt = Instant.now();
    }

    private static String requiredText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " is required");
        String normalized = value.trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank");
        }
        return normalized;
    }
}
