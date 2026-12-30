package ma.ensam.bankcore.core.application.exception;

public class InvalidAdminRequestException extends RuntimeException {
    public InvalidAdminRequestException(String message) {
        super(message);
    }
}
