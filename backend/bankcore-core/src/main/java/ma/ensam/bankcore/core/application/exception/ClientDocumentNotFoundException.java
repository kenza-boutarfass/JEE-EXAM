package ma.ensam.bankcore.core.application.exception;

public class ClientDocumentNotFoundException extends RuntimeException {
    public ClientDocumentNotFoundException(long id) {
        super("Client document " + id + " was not found");
    }
}
