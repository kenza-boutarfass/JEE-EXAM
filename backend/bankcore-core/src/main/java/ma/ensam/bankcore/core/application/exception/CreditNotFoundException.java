package ma.ensam.bankcore.core.application.exception;

public class CreditNotFoundException extends RuntimeException {
    public CreditNotFoundException(long creditId) {
        super("Credit application " + creditId + " was not found");
    }
}
