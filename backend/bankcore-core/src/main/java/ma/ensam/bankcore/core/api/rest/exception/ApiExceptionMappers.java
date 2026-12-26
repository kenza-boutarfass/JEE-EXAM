package ma.ensam.bankcore.core.api.rest.exception;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import ma.ensam.bankcore.core.application.exception.BankAccountNotFoundException;
import ma.ensam.bankcore.core.application.exception.BeneficiaryNotFoundException;
import ma.ensam.bankcore.core.application.exception.ClientDocumentNotFoundException;
import ma.ensam.bankcore.core.application.exception.ClientNotActiveException;
import ma.ensam.bankcore.core.application.exception.ClientNotFoundException;
import ma.ensam.bankcore.core.application.exception.DuplicateClientCinException;
import ma.ensam.bankcore.core.application.exception.DocumentStorageException;
import ma.ensam.bankcore.core.application.exception.DocumentTooLargeException;
import ma.ensam.bankcore.core.application.exception.DuplicateBeneficiaryException;
import ma.ensam.bankcore.core.application.exception.InvalidDocumentException;
import ma.ensam.bankcore.core.application.exception.InvalidClientSearchException;
import ma.ensam.bankcore.core.application.exception.InvalidAccountRequestException;
import ma.ensam.bankcore.core.application.exception.UnsupportedDocumentTypeException;
import ma.ensam.bankcore.core.domain.exception.InsufficientFundsException;
import ma.ensam.bankcore.core.dto.ApiErrorDto;

public final class ApiExceptionMappers {
    private ApiExceptionMappers() {
    }

    @Provider
    public static class ClientNotFoundMapper implements ExceptionMapper<ClientNotFoundException> {
        @Override
        public Response toResponse(ClientNotFoundException exception) {
            return error(Response.Status.NOT_FOUND, "CLIENT_NOT_FOUND", exception.getMessage());
        }
    }

    @Provider
    public static class ClientNotActiveMapper implements ExceptionMapper<ClientNotActiveException> {
        @Override
        public Response toResponse(ClientNotActiveException exception) {
            return error(Response.Status.CONFLICT, "CLIENT_NOT_ACTIVE", exception.getMessage());
        }
    }

    @Provider
    public static class BankAccountNotFoundMapper implements ExceptionMapper<BankAccountNotFoundException> {
        @Override
        public Response toResponse(BankAccountNotFoundException exception) {
            return error(Response.Status.NOT_FOUND, "ACCOUNT_NOT_FOUND", exception.getMessage());
        }
    }

    @Provider
    public static class InsufficientFundsMapper implements ExceptionMapper<InsufficientFundsException> {
        @Override
        public Response toResponse(InsufficientFundsException exception) {
            return error(Response.Status.CONFLICT, "INSUFFICIENT_FUNDS", exception.getMessage());
        }
    }

    @Provider
    public static class InvalidAccountRequestMapper implements ExceptionMapper<InvalidAccountRequestException> {
        @Override
        public Response toResponse(InvalidAccountRequestException exception) {
            return error(Response.Status.BAD_REQUEST, "INVALID_ACCOUNT_REQUEST", exception.getMessage());
        }
    }

    @Provider
    public static class InvalidClientSearchMapper implements ExceptionMapper<InvalidClientSearchException> {
        @Override
        public Response toResponse(InvalidClientSearchException exception) {
            return error(Response.Status.BAD_REQUEST, "INVALID_CLIENT_SEARCH", exception.getMessage());
        }
    }

    @Provider
    public static class ClientDocumentNotFoundMapper implements ExceptionMapper<ClientDocumentNotFoundException> {
        @Override
        public Response toResponse(ClientDocumentNotFoundException exception) {
            return error(Response.Status.NOT_FOUND, "DOCUMENT_NOT_FOUND", exception.getMessage());
        }
    }

    @Provider
    public static class BeneficiaryNotFoundMapper implements ExceptionMapper<BeneficiaryNotFoundException> {
        @Override
        public Response toResponse(BeneficiaryNotFoundException exception) {
            return error(Response.Status.NOT_FOUND, "BENEFICIARY_NOT_FOUND", exception.getMessage());
        }
    }

    @Provider
    public static class DuplicateBeneficiaryMapper implements ExceptionMapper<DuplicateBeneficiaryException> {
        @Override
        public Response toResponse(DuplicateBeneficiaryException exception) {
            return error(Response.Status.CONFLICT, "DUPLICATE_BENEFICIARY", exception.getMessage());
        }
    }

    @Provider
    public static class DocumentTooLargeMapper implements ExceptionMapper<DocumentTooLargeException> {
        @Override
        public Response toResponse(DocumentTooLargeException exception) {
            return error(Response.Status.REQUEST_ENTITY_TOO_LARGE, "DOCUMENT_TOO_LARGE", exception.getMessage());
        }
    }

    @Provider
    public static class UnsupportedDocumentTypeMapper implements ExceptionMapper<UnsupportedDocumentTypeException> {
        @Override
        public Response toResponse(UnsupportedDocumentTypeException exception) {
            return error(Response.Status.UNSUPPORTED_MEDIA_TYPE, "UNSUPPORTED_DOCUMENT_TYPE", exception.getMessage());
        }
    }

    @Provider
    public static class InvalidDocumentMapper implements ExceptionMapper<InvalidDocumentException> {
        @Override
        public Response toResponse(InvalidDocumentException exception) {
            return error(Response.Status.BAD_REQUEST, "INVALID_DOCUMENT", exception.getMessage());
        }
    }

    @Provider
    public static class DocumentStorageMapper implements ExceptionMapper<DocumentStorageException> {
        @Override
        public Response toResponse(DocumentStorageException exception) {
            return error(
                    Response.Status.INTERNAL_SERVER_ERROR,
                    "DOCUMENT_STORAGE_FAILED",
                    "Document could not be stored"
            );
        }
    }

    @Provider
    public static class DuplicateClientCinMapper implements ExceptionMapper<DuplicateClientCinException> {
        @Override
        public Response toResponse(DuplicateClientCinException exception) {
            return error(Response.Status.CONFLICT, "DUPLICATE_CIN", exception.getMessage());
        }
    }

    @Provider
    public static class ConstraintViolationMapper implements ExceptionMapper<ConstraintViolationException> {
        @Override
        public Response toResponse(ConstraintViolationException exception) {
            return error(Response.Status.BAD_REQUEST, "VALIDATION_FAILED", "Request validation failed");
        }
    }

    private static Response error(Response.Status status, String code, String message) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(new ApiErrorDto(code, message))
                .build();
    }
}
