package ma.ensam.bankcore.core.application.exception;

public class AuditImmutableException extends RuntimeException {
    public AuditImmutableException(String message) {
        super(message);
    }
}
