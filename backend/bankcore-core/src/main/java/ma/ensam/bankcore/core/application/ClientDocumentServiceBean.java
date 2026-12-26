package ma.ensam.bankcore.core.application;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import ma.ensam.bankcore.core.application.exception.ClientDocumentNotFoundException;
import ma.ensam.bankcore.core.application.exception.ClientNotActiveException;
import ma.ensam.bankcore.core.application.exception.ClientNotFoundException;
import ma.ensam.bankcore.core.application.exception.DocumentStorageException;
import ma.ensam.bankcore.core.application.storage.DocumentStorage;
import ma.ensam.bankcore.core.application.storage.StoredDocumentFile;
import ma.ensam.bankcore.core.domain.entity.Client;
import ma.ensam.bankcore.core.domain.entity.ClientDocument;
import ma.ensam.bankcore.core.domain.entity.ClientStatus;
import ma.ensam.bankcore.core.dto.client.ClientDocumentResponseDto;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.List;

@Stateless
public class ClientDocumentServiceBean {
    @PersistenceContext(unitName = "bankcore")
    private EntityManager entityManager;

    private DocumentStorage documentStorage;

    public ClientDocumentServiceBean() {
    }

    ClientDocumentServiceBean(EntityManager entityManager, DocumentStorage documentStorage) {
        this.entityManager = entityManager;
        this.documentStorage = documentStorage;
    }

    public ClientDocumentResponseDto upload(long clientId, String filename, InputStream content) {
        Client client = entityManager.find(Client.class, clientId);
        if (client == null) {
            throw new ClientNotFoundException(clientId);
        }
        if (client.getStatus() != ClientStatus.ACTIVE) {
            throw new ClientNotActiveException(clientId);
        }

        DocumentStorage storage = getStorage();
        StoredDocumentFile storedFile = storage.store(filename, content);
        ClientDocument document = new ClientDocument(
                client,
                storedFile.storageKey(),
                storedFile.originalFilename(),
                storedFile.mediaType(),
                storedFile.sizeBytes()
        );
        try {
            entityManager.persist(document);
            entityManager.flush();
        } catch (PersistenceException exception) {
            try {
                storage.delete(storedFile.storageKey());
            } catch (DocumentStorageException cleanupFailure) {
                exception.addSuppressed(cleanupFailure);
            }
            throw exception;
        }
        return ClientDocumentResponseDto.from(document);
    }

    public ClientDocumentResponseDto findMetadata(long clientId, long documentId) {
        if (entityManager.find(Client.class, clientId) == null) {
            throw new ClientNotFoundException(clientId);
        }
        List<ClientDocument> documents = entityManager.createQuery(
                        "SELECT d FROM ClientDocument d WHERE d.id = :documentId AND d.client.id = :clientId",
                        ClientDocument.class
                )
                .setParameter("documentId", documentId)
                .setParameter("clientId", clientId)
                .setMaxResults(1)
                .getResultList();
        if (documents.isEmpty()) {
            throw new ClientDocumentNotFoundException(documentId);
        }
        return ClientDocumentResponseDto.from(documents.get(0));
    }

    private DocumentStorage getStorage() {
        if (documentStorage != null) {
            return documentStorage;
        }
        String configuredDirectory = System.getenv("BANKCORE_DOCUMENT_STORAGE");
        if (configuredDirectory == null || configuredDirectory.isBlank()) {
            throw new DocumentStorageException(
                    "BANKCORE_DOCUMENT_STORAGE must point to an absolute directory outside the web root"
            );
        }
        try {
            documentStorage = new DocumentStorage(Path.of(configuredDirectory));
        } catch (IllegalArgumentException exception) {
            throw new DocumentStorageException(
                    "BANKCORE_DOCUMENT_STORAGE must be a valid absolute non-root directory",
                    exception
            );
        }
        return documentStorage;
    }
}
