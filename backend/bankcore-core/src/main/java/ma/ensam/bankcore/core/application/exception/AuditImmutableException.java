package ma.ensam.bankcore.core.application.exception;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = false)
public class AuditImmutableException extends RuntimeException {
    public AuditImmutableException(String message) {
        super(message);
    }
}
