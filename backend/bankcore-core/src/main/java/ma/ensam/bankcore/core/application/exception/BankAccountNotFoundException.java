package ma.ensam.bankcore.core.application.exception;

public class BankAccountNotFoundException extends RuntimeException {
    public BankAccountNotFoundException(long id) {
        super("Bank account " + id + " was not found");
    }
}
