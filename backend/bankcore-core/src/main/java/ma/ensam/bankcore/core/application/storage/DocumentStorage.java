package ma.ensam.bankcore.core.application.storage;

import ma.ensam.bankcore.core.application.exception.DocumentStorageException;
import ma.ensam.bankcore.core.application.exception.DocumentTooLargeException;
import ma.ensam.bankcore.core.application.exception.InvalidDocumentException;
import ma.ensam.bankcore.core.application.exception.UnsupportedDocumentTypeException;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

public final class DocumentStorage {
    public static final long MAX_FILE_BYTES = 10_000_000L;

    private static final byte[] PNG_SIGNATURE = {
            (byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a
    };

    private final Path directory;

    public DocumentStorage(Path directory) {
        if (directory == null || !directory.isAbsolute() || directory.normalize().getParent() == null) {
            throw new IllegalArgumentException("Document storage must be an absolute non-root directory");
        }
        this.directory = directory.normalize();
    }

    public StoredDocumentFile store(String submittedFilename, InputStream content) {
        String originalFilename = safeFilename(submittedFilename);
        String extension = extensionOf(originalFilename);
        if (content == null) {
            throw new InvalidDocumentException("Document content is required");
        }

        Path temporaryFile;
        try {
            Files.createDirectories(directory);
            temporaryFile = Files.createTempFile(directory, ".bankcore-", ".upload");
        } catch (IOException exception) {
            throw new DocumentStorageException("Unable to prepare document storage", exception);
        }

        try {
            long size = copyBounded(content, temporaryFile);
            if (size == 0) {
                throw new InvalidDocumentException("Document content cannot be empty");
            }
            String detectedMediaType = detectMediaType(temporaryFile);
            if (!mediaTypeFor(extension).equals(detectedMediaType)) {
                throw new UnsupportedDocumentTypeException();
            }

            String storageKey = UUID.randomUUID() + "." + extension;
            Path destination = directory.resolve(storageKey);
            try {
                Files.move(temporaryFile, destination, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile, destination);
            }
            return new StoredDocumentFile(storageKey, originalFilename, detectedMediaType, size);
        } catch (InvalidDocumentException exception) {
            deleteTemporaryFile(temporaryFile, exception);
            throw exception;
        } catch (IOException exception) {
            deleteTemporaryFile(temporaryFile, exception);
            throw new DocumentStorageException("Unable to store document", exception);
        }
    }

    public void delete(String storageKey) {
        if (storageKey == null || !storageKey.matches("[0-9a-fA-F-]{36}\\.(pdf|jpg|jpeg|png)")) {
            throw new IllegalArgumentException("Invalid document storage key");
        }
        Path file = directory.resolve(storageKey).normalize();
        if (!directory.equals(file.getParent())) {
            throw new IllegalArgumentException("Invalid document storage key");
        }
        try {
            Files.deleteIfExists(file);
        } catch (IOException exception) {
            throw new DocumentStorageException("Unable to remove incomplete document", exception);
        }
    }

    private static long copyBounded(InputStream content, Path destination) throws IOException {
        long size = 0;
        byte[] buffer = new byte[8192];
        try (InputStream source = content;
             OutputStream output = Files.newOutputStream(destination)) {
            int count;
            while ((count = source.read(buffer)) != -1) {
                if (size + count > MAX_FILE_BYTES) {
                    throw new DocumentTooLargeException();
                }
                output.write(buffer, 0, count);
                size += count;
            }
        }
        return size;
    }

    private static String safeFilename(String submittedFilename) {
        if (submittedFilename == null || submittedFilename.isBlank()) {
            throw new InvalidDocumentException("A filename is required");
        }
        String pathLeaf = submittedFilename.replace('\\', '/');
        pathLeaf = pathLeaf.substring(pathLeaf.lastIndexOf('/') + 1).trim();
        if (pathLeaf.isEmpty() || pathLeaf.length() > 255
                || pathLeaf.codePoints().anyMatch(Character::isISOControl)) {
            throw new InvalidDocumentException("Filename is invalid");
        }
        return pathLeaf;
    }

    private static String extensionOf(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot <= 0 || dot == filename.length() - 1) {
            throw new UnsupportedDocumentTypeException();
        }
        String extension = filename.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!extension.equals("pdf") && !extension.equals("jpg")
                && !extension.equals("jpeg") && !extension.equals("png")) {
            throw new UnsupportedDocumentTypeException();
        }
        return extension;
    }

    private static String mediaTypeFor(String extension) {
        return switch (extension) {
            case "pdf" -> "application/pdf";
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            default -> throw new UnsupportedDocumentTypeException();
        };
    }

    private static String detectMediaType(Path file) throws IOException {
        byte[] signature;
        try (InputStream input = Files.newInputStream(file)) {
            signature = input.readNBytes(PNG_SIGNATURE.length);
        }
        if (startsWith(signature, new byte[]{'%', 'P', 'D', 'F', '-'})) {
            return "application/pdf";
        }
        if (startsWith(signature, PNG_SIGNATURE)) {
            return "image/png";
        }
        if (startsWith(signature, new byte[]{(byte) 0xff, (byte) 0xd8, (byte) 0xff})) {
            return "image/jpeg";
        }
        throw new UnsupportedDocumentTypeException();
    }

    private static boolean startsWith(byte[] value, byte[] prefix) {
        if (value.length < prefix.length) {
            return false;
        }
        for (int index = 0; index < prefix.length; index++) {
            if (value[index] != prefix[index]) {
                return false;
            }
        }
        return true;
    }

    private static void deleteTemporaryFile(Path file, Throwable originalFailure) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException cleanupFailure) {
            originalFailure.addSuppressed(cleanupFailure);
        }
    }
}
