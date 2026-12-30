package ma.ensam.bankcore.core.application.exception;

public class InvalidCreditStateException extends RuntimeException {
    public InvalidCreditStateException(String message) {
        super(message);
    }
}
