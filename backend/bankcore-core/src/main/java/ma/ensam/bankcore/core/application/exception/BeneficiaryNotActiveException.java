package ma.ensam.bankcore.core.application.exception;

public class BeneficiaryNotActiveException extends RuntimeException {
    public BeneficiaryNotActiveException(String message) {
        super(message);
    }
}
