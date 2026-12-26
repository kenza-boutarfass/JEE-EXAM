package ma.ensam.bankcore.core.application.exception;

public class UnsupportedDocumentTypeException extends InvalidDocumentException {
    public UnsupportedDocumentTypeException() {
        super("Only matching PDF, JPEG and PNG files are accepted");
    }
}
