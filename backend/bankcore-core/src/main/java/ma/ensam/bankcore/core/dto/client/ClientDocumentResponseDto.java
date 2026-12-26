package ma.ensam.bankcore.core.dto.client;

import ma.ensam.bankcore.core.domain.entity.ClientDocument;

import java.time.Instant;

public record ClientDocumentResponseDto(
        Long id,
        Long clientId,
        String originalFilename,
        String mediaType,
        long sizeBytes,
        Instant uploadedAt
) {
    public static ClientDocumentResponseDto from(ClientDocument document) {
        return new ClientDocumentResponseDto(
                document.getId(),
                document.getClient().getId(),
                document.getOriginalFilename(),
                document.getMediaType(),
                document.getSizeBytes(),
                document.getUploadedAt()
        );
    }
}
