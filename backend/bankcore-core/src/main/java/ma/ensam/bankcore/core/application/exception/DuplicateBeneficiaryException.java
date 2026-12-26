package ma.ensam.bankcore.core.application.exception;

public class DuplicateBeneficiaryException extends RuntimeException {
    public DuplicateBeneficiaryException() {
        super("This beneficiary account is already registered for the client");
    }
}
