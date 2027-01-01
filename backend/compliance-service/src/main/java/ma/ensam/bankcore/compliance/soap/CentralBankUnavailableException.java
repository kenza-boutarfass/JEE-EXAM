package ma.ensam.bankcore.compliance.soap;

public class CentralBankUnavailableException extends RuntimeException {

    public CentralBankUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }

    public CentralBankUnavailableException(String message) {
        super(message);
    }
}
