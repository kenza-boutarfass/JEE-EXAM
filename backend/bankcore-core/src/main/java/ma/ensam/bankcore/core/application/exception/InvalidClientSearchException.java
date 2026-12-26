package ma.ensam.bankcore.core.application.exception;

public class InvalidClientSearchException extends RuntimeException {
    public InvalidClientSearchException(String message) {
        super(message);
    }
}
