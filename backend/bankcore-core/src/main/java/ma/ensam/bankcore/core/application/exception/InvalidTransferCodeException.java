package ma.ensam.bankcore.core.application.exception;

public class InvalidTransferCodeException extends RuntimeException {
    private final int remainingAttempts;

    public InvalidTransferCodeException(int remainingAttempts) {
        super("Invalid confirmation code; " + Math.max(remainingAttempts, 0)
                + " attempt(s) remaining before a 24-hour block");
        this.remainingAttempts = remainingAttempts;
    }

    public int getRemainingAttempts() {
        return remainingAttempts;
    }
}
