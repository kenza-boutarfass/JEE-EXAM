package ma.ensam.bankcore.core.application.storage;

import ma.ensam.bankcore.core.application.exception.DocumentTooLargeException;
import ma.ensam.bankcore.core.application.exception.UnsupportedDocumentTypeException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocumentStorageTest {
    @TempDir
    Path storageDirectory;

    @Test
    void acceptsSupportedSignaturesAndUsesAnUnpredictableStorageKey() throws Exception {
        DocumentStorage storage = new DocumentStorage(storageDirectory);
        List<UploadCase> cases = List.of(
                new UploadCase("identity.pdf", "%PDF-1.7\ncontent".getBytes(), "application/pdf"),
                new UploadCase(
                        "portrait.jpg",
                        new byte[]{(byte) 0xff, (byte) 0xd8, (byte) 0xff, 0x01},
                        "image/jpeg"
                ),
                new UploadCase(
                        "proof.png",
                        new byte[]{(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a},
                        "image/png"
                )
        );

        for (UploadCase uploadCase : cases) {
            StoredDocumentFile stored = storage.store(
                    "..\\private\\" + uploadCase.filename(),
                    new ByteArrayInputStream(uploadCase.content())
            );
            assertEquals(uploadCase.mediaType(), stored.mediaType());
            assertEquals(uploadCase.filename(), stored.originalFilename());
            assertTrue(Files.exists(storageDirectory.resolve(stored.storageKey())));
            assertFalse(stored.storageKey().contains("private"));
            assertFalse(stored.storageKey().contains("identity"));
        }
    }

    @Test
    void rejectsExtensionThatDoesNotMatchTheFileSignatureAndRemovesTemporaryFile() throws Exception {
        DocumentStorage storage = new DocumentStorage(storageDirectory);

        assertThrows(
                UnsupportedDocumentTypeException.class,
                () -> storage.store("proof.jpg", new ByteArrayInputStream("%PDF-1.7".getBytes()))
        );

        try (var files = Files.list(storageDirectory)) {
            assertEquals(0, files.count());
        }
    }

    @Test
    void acceptsAFileAtTheExactTenMegabyteLimit() {
        DocumentStorage storage = new DocumentStorage(storageDirectory);
        byte[] content = new byte[(int) DocumentStorage.MAX_FILE_BYTES];
        byte[] signature = "%PDF-".getBytes();
        System.arraycopy(signature, 0, content, 0, signature.length);

        StoredDocumentFile stored = storage.store("exact-limit.pdf", new ByteArrayInputStream(content));

        assertEquals(DocumentStorage.MAX_FILE_BYTES, stored.sizeBytes());
    }

    @Test
    void enforcesTheTenMegabyteLimitWhileStreaming() throws Exception {
        DocumentStorage storage = new DocumentStorage(storageDirectory);

        assertThrows(
                DocumentTooLargeException.class,
                () -> storage.store("large.pdf", oversizedStream())
        );

        try (var files = Files.list(storageDirectory)) {
            assertEquals(0, files.count());
        }
    }

    private static InputStream oversizedStream() {
        return new InputStream() {
            private long remaining = DocumentStorage.MAX_FILE_BYTES + 1;

            @Override
            public int read() {
                if (remaining == 0) {
                    return -1;
                }
                remaining--;
                return 0x41;
            }

            @Override
            public int read(byte[] buffer, int offset, int length) {
                if (remaining == 0) {
                    return -1;
                }
                int count = (int) Math.min(length, remaining);
                Arrays.fill(buffer, offset, offset + count, (byte) 0x41);
                remaining -= count;
                return count;
            }
        };
    }

    private record UploadCase(String filename, byte[] content, String mediaType) {
    }
}
