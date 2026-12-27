package ma.ensam.bankcore.core.application.exception;

import java.time.Instant;

public class TransferBlockedException extends RuntimeException {
    private final Instant blockedUntil;

    public TransferBlockedException(Instant blockedUntil) {
        super("Online transfers are blocked until " + blockedUntil + " after more than three wrong codes");
        this.blockedUntil = blockedUntil;
    }

    public Instant getBlockedUntil() {
        return blockedUntil;
    }
}
