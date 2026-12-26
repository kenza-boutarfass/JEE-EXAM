package ma.ensam.bankcore.core.application.storage;

public record StoredDocumentFile(
        String storageKey,
        String originalFilename,
        String mediaType,
        long sizeBytes
) {
}
