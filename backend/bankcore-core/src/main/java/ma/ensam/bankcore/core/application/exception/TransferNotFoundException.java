package ma.ensam.bankcore.core.application.exception;

public class TransferNotFoundException extends RuntimeException {
    public TransferNotFoundException(long id) {
        super("Transfer draft not found: " + id);
    }
}
