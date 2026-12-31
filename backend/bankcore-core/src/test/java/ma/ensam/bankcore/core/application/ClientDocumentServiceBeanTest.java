package ma.ensam.bankcore.core.application;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import ma.ensam.bankcore.core.application.storage.DocumentStorage;
import ma.ensam.bankcore.core.domain.entity.Client;
import ma.ensam.bankcore.core.domain.entity.ClientDocument;
import ma.ensam.bankcore.core.domain.entity.FamilyStatus;
import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;
import org.h2.tools.RunScript;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Map;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientDocumentServiceBeanTest {
    private static final String JDBC_URL =
            "jdbc:h2:mem:client-document-service-test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL";

    private static EntityManagerFactory entityManagerFactory;

    @TempDir
    Path storageDirectory;

    @BeforeAll
    static void createEntityManagerFactory() throws Exception {
        try (Connection connection = DriverManager.getConnection(JDBC_URL, "sa", "");
             InputStreamReader initialMigration = migrationReader("/db/migration/V1__client_account_model.sql");
             InputStreamReader documentsMigration = migrationReader("/db/migration/V2__client_documents.sql");
             InputStreamReader beneficiariesMigration = migrationReader("/db/migration/V3__beneficiaries.sql");
             InputStreamReader transfersMigration = migrationReader("/db/migration/V4__transfers.sql");
             InputStreamReader scheduledMigration = migrationReader("/db/migration/V5__scheduled_transfers_and_rm01.sql");
             InputStreamReader creditsMigration = migrationReader("/db/migration/V6__credits_and_rm02.sql");
             InputStreamReader adminAuditMigration = migrationReader("/db/migration/V7__admin_delegations_and_audit_rm08.sql");
             InputStreamReader agencyProductsMigration = migrationReader("/db/migration/V8__agency_products_many_to_many.sql")) {
            RunScript.execute(connection, initialMigration);
            RunScript.execute(connection, documentsMigration);
            RunScript.execute(connection, beneficiariesMigration);
            RunScript.execute(connection, transfersMigration);
            RunScript.execute(connection, scheduledMigration);
            RunScript.execute(connection, creditsMigration);
            RunScript.execute(connection, adminAuditMigration);
            RunScript.execute(connection, agencyProductsMigration);
        }
        entityManagerFactory = Persistence.createEntityManagerFactory(
                "bankcore-test",
                Map.of("jakarta.persistence.jdbc.url", JDBC_URL)
        );
    }

    @AfterAll
    static void closeEntityManagerFactory() {
        if (entityManagerFactory != null) {
            entityManagerFactory.close();
        }
    }

    @Test
    void storesDocumentOutsideDatabaseAndPersistsOnlyItsMetadata() throws Exception {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            Client client = new Client(
                    "Mary",
                    "Jackson",
                    "MJ987654",
                    new Money(new BigDecimal("11000.00"), MonetaryCurrency.MAD),
                    FamilyStatus.OTHER,
                    "STANDARD"
            );
            entityManager.persist(client);
            entityManager.flush();

            ClientDocumentServiceBean service = new ClientDocumentServiceBean(
                    entityManager,
                    new DocumentStorage(storageDirectory)
            );
            byte[] pdf = "%PDF-1.7\nproof".getBytes(StandardCharsets.US_ASCII);
            var uploaded = service.upload(
                    client.getId(),
                    "..\\private\\proof.pdf",
                    new ByteArrayInputStream(pdf)
            );

            ClientDocument metadata = entityManager.find(ClientDocument.class, uploaded.id());
            assertEquals("proof.pdf", uploaded.originalFilename());
            assertEquals("application/pdf", uploaded.mediaType());
            assertEquals(pdf.length, uploaded.sizeBytes());
            assertTrue(Files.exists(storageDirectory.resolve(metadata.getStorageKey())));
            assertEquals(uploaded.id(), service.findMetadata(client.getId(), uploaded.id()).id());

            entityManager.getTransaction().commit();
        } finally {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            entityManager.close();
        }
    }

    private static InputStreamReader migrationReader(String resource) {
        return new InputStreamReader(
                Objects.requireNonNull(ClientDocumentServiceBeanTest.class.getResourceAsStream(resource)),
                StandardCharsets.UTF_8
        );
    }
}
