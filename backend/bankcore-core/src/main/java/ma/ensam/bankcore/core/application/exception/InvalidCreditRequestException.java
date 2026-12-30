package ma.ensam.bankcore.core.application.exception;

public class InvalidCreditRequestException extends RuntimeException {
    public InvalidCreditRequestException(String message) {
        super(message);
    }
}
