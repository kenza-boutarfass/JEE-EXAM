package ma.ensam.bankcore.core.domain.exception;

public class InsufficientFundsException extends IllegalStateException {
    public InsufficientFundsException() {
        super("Debit refused: it would exceed the authorized overdraft");
    }
}
