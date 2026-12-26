package ma.ensam.bankcore.core.application.exception;

public class BeneficiaryNotFoundException extends RuntimeException {
    public BeneficiaryNotFoundException(long id) {
        super("Beneficiary " + id + " was not found");
    }
}
