package ma.ensam.bankcore.core.application.exception;

public class ApprovalRequiredException extends RuntimeException {
    public ApprovalRequiredException(String message) {
        super(message);
    }
}
