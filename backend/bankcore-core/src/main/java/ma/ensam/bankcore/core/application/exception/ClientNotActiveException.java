package ma.ensam.bankcore.core.application.exception;

public class ClientNotActiveException extends RuntimeException {
    public ClientNotActiveException(long id) {
        super("Client " + id + " is not active");
    }
}
