package ma.ensam.bankcore.core.application.exception;

public class DuplicateClientCinException extends RuntimeException {
    public DuplicateClientCinException() {
        super("A client with this CIN already exists");
    }
}
