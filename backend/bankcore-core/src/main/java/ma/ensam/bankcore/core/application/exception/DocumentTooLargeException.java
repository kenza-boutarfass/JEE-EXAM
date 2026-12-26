package ma.ensam.bankcore.core.application.exception;

public class DocumentTooLargeException extends InvalidDocumentException {
    public DocumentTooLargeException() {
        super("Document exceeds the 10 MB limit");
    }
}
