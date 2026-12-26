package ma.ensam.bankcore.core.application.exception;

public class ClientNotFoundException extends RuntimeException {
    public ClientNotFoundException(long id) {
        super("Client " + id + " was not found");
    }
}
